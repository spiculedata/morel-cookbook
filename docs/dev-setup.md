# Development setup

How to get a working Morel interpreter on your machine for writing and
verifying recipes.

## Prerequisites

- Java 21 (Temurin 21.0.5 is what we test with).
- Maven is bundled via `./mvnw` — no system install required.
- Git.

## Build Morel 0.8.0

We pin to the `morel-0.8.0` release tag. HEAD (`0.9.0-SNAPSHOT`) works too
but output and syntax may drift between now and the 0.9 release.

```bash
# Clone somewhere outside this repo — we don't vendor it.
git clone https://github.com/hydromatic/morel.git ~/Projects/morel-build/morel
cd ~/Projects/morel-build/morel
git checkout morel-0.8.0
./mvnw install -DskipTests
# Pre-build the classpath file the launcher uses:
./mvnw -DskipTests dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt compile test-compile
```

## Running a recipe snippet

The 0.8.0 `./morel` shell wrapper requires an interactive terminal (jline
on Java 21 can't bootstrap from piped stdin). Two ways around that:

### Script mode — preferred for recipe verification

`net.hydromatic.morel.Script` reads a file of Morel source and writes
interleaved input + output to `<file>.out`. This is what Morel's own test
suite uses and it's what our site renderer will invoke for each recipe's
code block.

```bash
cd ~/Projects/morel-build/morel
CP="target/classes:target/test-classes:$(cat target/classpath.txt)"
java --enable-preview -cp "$CP" \
  -Djavax.xml.parsers.DocumentBuilderFactory=com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl \
  net.hydromatic.morel.Script \
  --directory="$(pwd)" /path/to/snippet.sml
cat /path/to/snippet.sml.out
```

`--enable-preview` is required: 0.8.0's jline dependency was compiled
against Java 21 preview APIs.

### Interactive REPL

For live exploration, run `./morel` from a real terminal. Piped stdin does
not work on Java 21 in 0.8.0.

## Gotchas already found

- **Don't use `o` as an iteration variable.** It's SML's function-
  composition operator (`f o g`), so `from o in xs …` parses as an
  operator expression, not as a `from`-generator. Use `ord`, `row`, or
  any multi-character identifier.
- **Records print alphabetically.** `{ product = "x", bulk = true }`
  renders as `{bulk=true,product="x"}`. Factor this into expected-output
  blocks in recipes.
- **Morel's print format is tight.** No spaces around `=`, no padding
  inside braces. Copy the real REPL output verbatim into recipes rather
  than pretty-printing by hand.
