# Development setup

How to get a working Morel interpreter on your machine for writing and
verifying recipes.

## Prerequisites

- Java 21 (Temurin 21.0.5 is what we test with).
- Maven is bundled via `./mvnw` — no system install required.
- Git.

## Build Morel 0.9.0

We pin to the `morel-0.9.0` release tag (released 2026-08-13). Every
recipe in this repo is verified against it. HEAD works too, but output
formatting drifts between releases and the recipes quote output verbatim.

```bash
# Clone somewhere outside this repo — we don't vendor it.
git clone https://github.com/hydromatic/morel.git ~/Projects/morel-build/morel
cd ~/Projects/morel-build/morel
git checkout morel-0.9.0
./mvnw install -DskipTests
# Pre-build the classpath file the launcher uses:
./mvnw -DskipTests dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt compile test-compile
```

## Running a recipe snippet

0.9.0 fixed the headless-shell problem that 0.8.0 had. All three of these
work now:

### Script mode — preferred for recipe verification

`net.hydromatic.morel.Script` reads a file of Morel source and writes
interleaved input + output to `<file>.out`. This is what Morel's own test
suite uses and it's what our site renderer will invoke for each recipe's
code block.

```bash
cd ~/Projects/morel-build/morel
CP="target/classes:target/test-classes:$(cat target/classpath.txt)"
java -cp "$CP" \
  -Djavax.xml.parsers.DocumentBuilderFactory=com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl \
  net.hydromatic.morel.Script \
  --directory="$(pwd)" /path/to/snippet.sml
cat /path/to/snippet.sml.out
```

`Script` resolves the snippet path relative to `--directory`, so run it
from the directory holding any CSV data the snippet reads.

`--enable-preview` is no longer required; 0.8.0 needed it because its
jline dependency was compiled against Java 21 preview APIs.

### One-liners and pipes

0.9.0 added an `-e` flag, and piped stdin now works:

```bash
./morel -e 'val x = 1 + 1;'
echo 'val y = 2 * 21;' | ./morel
```

### Interactive REPL

For live exploration, run `./morel` from a real terminal. 0.9 adds
syntax highlighting and command history.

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
- **Whole `real` values print without a trailing `.0`.** 0.9 prints
  `840`, not `840.0`, for a `real`. The type annotation is how you tell
  it apart from an `int`. This changed from 0.8 and silently invalidated
  several recipes' output blocks.
- **Group output follows first-appearance order**, not sorted key
  order. Also changed from 0.8.
- **Set `timeZone` before building dates.** `Sys.set ("timeZone", "UTC")`,
  or a `Date.date` with `offset = NONE` picks up the machine's zone and
  output stops being reproducible.
