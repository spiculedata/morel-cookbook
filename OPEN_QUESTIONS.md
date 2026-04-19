# Open questions

Things to verify about Morel 0.8 before committing to specific recipe
designs or architectural choices. The state of each question should be
answered by actually running Morel, not by inference from the README.

When you resolve a question, edit this file: move the question to the
"Resolved" section at the bottom with the answer and a link to whatever
evidence (commit, transcript, PR) confirmed it.

## Blocking questions (resolve in Phase 0)

### 1. Does Morel read Parquet?
If no: recipe 06 becomes "JDBC against SQLite." If yes, at what level
(single file, directory, predicate pushdown)? What's the syntax?

**Affects:** recipe 06.

### 2. Does Morel read JSON into typed records?
Or does JSON arrive as untyped strings requiring manual parsing? Is there a
schema-inference step?

**Affects:** recipe 05.

### 3. JDBC support — which drivers?
SQLite is the minimum useful. Postgres is a plus. Does Morel ship with a
default driver set or do you need to add one to the classpath?

**Affects:** recipe 06.

### 4. Date and time library
What's in Morel's basis at 0.8? The plain SML `Date` structure? A custom
extension? Nothing? If dates are missing or broken, recipe 15 is blocked
— either rewrite as JVM interop or defer to stretch goals.

**Affects:** recipe 15.

### 5. Regex support
Is there a regex library in Morel's basis, or does recipe 14 need JVM
interop? What's the syntax?

**Affects:** recipe 14.

### 6. Group-by syntax in relational extensions
The README documents `from…where…yield`. What's the current syntax for
grouping and aggregation? Is there a `group` keyword, or is it expressed via
fold? Recipe 10 depends on the answer being reasonable.

**Affects:** recipe 10 — the most important recipe in the cookbook.

## Technical questions for the playground

### 7. Can Morel be compiled via TeaVM?
Run a spike. If Calcite's reflection-heavy paths can't compile, the answer
is no and we need the hosted sandbox (Path B in `ARCHITECTURE.md`).

**Affects:** Phase 0 decision, whole project architecture.

### 8. What's the smallest embeddable Morel runtime?
Morel's jar plus its transitive dependencies — what's the final artifact
size? Relevant for in-browser performance, not blocking.

### 9. How do we feed data into an in-browser Morel session?
File upload? Hard-coded strings in the snippet? A `fetch` equivalent? The
playground UX depends on this.

### 12. Headless REPL on Java 21

Morel 0.8.0's `./morel` launcher uses jline's `Shell` class, which fails
to bootstrap when stdin is not a terminal ("Unable to create a terminal"
with all jline providers erroring). This matters for the playground's
`/run` endpoint — we can't just pipe source into the shell.

Confirmed workaround: invoke `net.hydromatic.morel.Script` directly with
`--enable-preview` and a file path, which writes interleaved I/O to
`<file>.out`. Still TBD whether there's a cleaner streaming API or
whether we should adopt the HEAD launcher's `HEADLESS_OPTS` treatment.

**Affects:** Track C `/run` implementation. Not a blocker — Script mode
is sufficient for v1.

## Editorial questions (answer as we write)

### 10. Browser-only, or CLI fallback allowed?
Default: every recipe must be runnable in the browser playground. Fall back
to "here's a CLI command" only when the browser genuinely can't support it
(e.g., JDBC recipes), and flag the fall-back clearly.

### 11. Shared dataset — final shape
Proposed: tea-and-coffee importer with `orders` and `products`. Needs to be
fleshed out to a concrete 10–20-row dataset and written up in
`recipes/_data/sample.md` in a way that every recipe can reuse verbatim.
Recipe 01 introduces the dataset inline; later recipes reference it.

---

## Resolved

### Recipe 01 is runnable on Morel 0.8.0 — 2026-04-18

After renaming the iteration variable `o` → `ord`, the main example and
both variations in `recipes/01-first-query.md` execute successfully on
`morel-0.8.0` built with Java 21 Temurin. Output was captured verbatim
from `net.hydromatic.morel.Script` and reconciled against the recipe.
Transcript lives at `docs/transcripts/2026-04-18-recipe-01.md`.

Notable findings embedded in the recipe and `docs/dev-setup.md`:
- `o` is a reserved operator (function composition) and must not be used
  as a `from`-generator name.
- Records print with alphabetised fields and no whitespace padding.
