plugins {
    kotlin("jvm")
    kotlin("plugin.serialization") version "2.1.0"
    application
}

val ktorVersion = "3.0.3"
val flexmarkVersion = "0.64.8"

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    implementation("com.vladsch.flexmark:flexmark-all:$flexmarkVersion")
    implementation("org.slf4j:slf4j-simple:2.0.16")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("net.spicule.morel.ServerKt")
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

tasks.register<JavaExec>("buildSite") {
    group = "build"
    description = "Render recipes/*.md to public/*.html"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("net.spicule.morel.SiteKt")
    // Work relative to repo root, not server/
    workingDir = rootProject.projectDir
}
