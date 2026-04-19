package net.spicule.morel

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.io.File
import java.nio.file.Paths
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

@Serializable
data class RunRequest(val source: String)

@Serializable
data class RunResponse(val output: String? = null, val error: String? = null)

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val publicDir = File(System.getenv("PUBLIC_DIR") ?: "public")
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        install(ContentNegotiation) { json() }
        routing {
            post("/run") {
                val req = call.receive<RunRequest>()
                val result = Playground.run(req.source)
                call.respond(result)
            }
            staticFiles("/", publicDir) {
                default("index.html")
            }
        }
    }.start(wait = true)
}

object Playground {
    private val morelHome: File =
        File(System.getenv("MOREL_HOME") ?: System.getProperty("user.home") + "/Projects/morel-build/morel")

    // Where Morel's `file` reader looks for datasets referenced by recipes.
    // Defaults to the repo's recipes/_data directory.
    private val dataDir: File =
        File(System.getenv("DATA_DIR") ?: "recipes/_data").absoluteFile

    private val sandboxEnabled: Boolean = System.getenv("SANDBOX") == "1"

    private val concurrency = Semaphore(4)
    private const val TIMEOUT_SECONDS = 10L
    private const val OUTPUT_CAP_BYTES = 64 * 1024

    fun run(source: String): RunResponse {
        if (!concurrency.tryAcquire(1, TimeUnit.SECONDS)) {
            return RunResponse(error = "Server is busy — try again in a moment.")
        }
        try {
            // Write the script file INSIDE dataDir — Morel's `file` reader roots at
            // the script's parent directory, not at --directory. Putting it here
            // means file.scott.products resolves correctly for recipes that read CSVs.
            dataDir.mkdirs()
            val tmp = File.createTempFile("morel-", ".sml", dataDir)
            try {
                tmp.writeText(source)
                val outFile = File(tmp.absolutePath + ".out")
                val cp = buildClasspath()
                    ?: return RunResponse(error = "Server is not configured: MOREL_HOME does not point at a built Morel tree.")

                // Write the classpath to an @argfile so we don't blow argv size limits under firejail.
                val argFile = File.createTempFile("morel-args-", ".txt")
                argFile.writeText(
                    "--enable-preview\n" +
                        "-Xmx256m\n" +
                        "-Xss256k\n" +
                        "-XX:MaxMetaspaceSize=128m\n" +
                        "-XX:ReservedCodeCacheSize=48m\n" +
                        "-XX:MaxDirectMemorySize=32m\n" +
                        "-Djavax.xml.parsers.DocumentBuilderFactory=com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl\n" +
                        "-cp\n" +
                        shellQuote(cp) + "\n"
                )
                val javaCmd = listOf(
                    "java",
                    "@" + argFile.absolutePath,
                    "net.hydromatic.morel.Script",
                    "--directory=" + dataDir.absolutePath,
                    tmp.absolutePath
                )
                val cmd = if (sandboxEnabled) {
                    // firejail isolation: no network, no capabilities, seccomp syscall filter,
                    // resource limits. Same user — drops user-switching complexity in favour
                    // of syscall/network/namespace isolation. /tmp stays shared so Script can
                    // write its .out file next to the input.
                    listOf(
                        "firejail",
                        "--quiet",
                        "--net=none",
                        "--caps.drop=all",
                        "--seccomp",
                        "--nonewprivs",
                        "--nogroups",
                        "--noroot",
                        "--rlimit-cpu=10",
                        "--rlimit-fsize=1048576",
                        "--rlimit-nproc=64",
                        "--"
                    ) + javaCmd
                } else {
                    javaCmd
                }

                val process = ProcessBuilder(cmd).redirectErrorStream(true).start()

                val finished = try {
                    process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                } finally {
                    argFile.delete()
                }
                if (!finished) {
                    process.destroyForcibly()
                    return RunResponse(error = "Execution timed out after ${TIMEOUT_SECONDS}s.")
                }

                val runnerOutput = process.inputStream.readAllBytes().decodeToString()
                val scriptOutput = if (outFile.exists()) outFile.readText() else ""
                outFile.delete()

                val combined = if (scriptOutput.isNotEmpty()) scriptOutput else runnerOutput
                val capped = if (combined.length > OUTPUT_CAP_BYTES) {
                    combined.substring(0, OUTPUT_CAP_BYTES) + "\n… (output truncated)"
                } else {
                    combined
                }
                return RunResponse(output = capped)
            } finally {
                tmp.delete()
            }
        } finally {
            concurrency.release()
        }
    }

    private fun shellQuote(s: String): String =
        if (s.any { it.isWhitespace() || it == '"' || it == '\'' }) "\"${s.replace("\"", "\\\"")}\"" else s

    private fun buildClasspath(): String? {
        val classpathFile = morelHome.resolve("target/classpath.txt")
        val classes = morelHome.resolve("target/classes")
        val testClasses = morelHome.resolve("target/test-classes")
        if (!classpathFile.exists() || !classes.exists()) return null
        val deps = classpathFile.readText().trim()
        return listOf(classes.absolutePath, testClasses.absolutePath, deps).joinToString(":")
    }
}
