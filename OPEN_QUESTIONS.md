# Open questions

Things to verify about Morel (currently pinned to 0.9.0) before
committing to specific recipe designs or architectural choices. The state of each question should be
answered by actually running Morel, not by inference from the README.

When you resolve a question, edit this file: move the question to the
"Resolved" section at the bottom with the answer and a link to whatever
evidence (commit, transcript, PR) confirmed it.

## Blocking questions (resolve in Phase 0)

*All resolved — see Resolved section.*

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

### Q4 Date/Time — now available in 0.9 — 2026-08-25

Morel 0.9.0 adds the `Date` and `Time` structures (issues
[#278](https://github.com/hydromatic/morel/issues/278),
[#351](https://github.com/hydromatic/morel/issues/351)), plus `now` and
`timeZone` properties for deterministic output
([#352](https://github.com/hydromatic/morel/issues/352)). Recipe 15 is
written and verified: `recipes/15-dates-and-times.md`.

Rough edge to keep in mind: `Date.fromString` follows Standard ML and
expects `"Tue Sep 02 00:00:00 2025"`, not ISO 8601. Parsing
`"2025-09-02"` returns `NONE`. The recipe splits on `#"-"` and calls
`Date.date` instead, and says so plainly.

Always `Sys.set ("timeZone", "UTC")` before building dates in a recipe —
`offset = NONE` otherwise picks up the machine's local zone.

### Q12 Headless REPL — fixed in 0.9 — 2026-08-25

0.8.0's launcher couldn't bootstrap jline from a non-terminal stdin. In
0.9.0 both `./morel -e 'val x = 1 + 1;'`
([#333](https://github.com/hydromatic/morel/issues/333)) and
`echo 'val y = 2 * 21;' | ./morel` work. `--enable-preview` is no longer
required for `net.hydromatic.morel.Script` either.

**Affects:** Track C `/run` can now shell out to `-e` rather than writing
temp files for Script mode.

### Output formatting changed in 0.9 — 2026-08-25

0.9 replaced the value printer with a new `PP` structure
([#398](https://github.com/hydromatic/morel/issues/398)). Two changes
invalidated recipe output blocks that were correct on 0.8:

- Whole `real` values print without the trailing `.0` — `840`, not
  `840.0` ([#358](https://github.com/hydromatic/morel/issues/358)).
- `group` and `distinct` now preserve arrival order, rather than the
  order 0.8 happened to produce.

Also, compile errors now carry a source span (`stdIn:1.1-1.18`) where
0.8 printed `0.0-0.0`
([#380](https://github.com/hydromatic/morel/issues/380), whose title is
"report a source position for *more* type errors"). Deliberately not
universal — a duplicate record field still reports `0.0-0.0`.

All 18 recipes were re-run against `morel-0.9.0` and their output blocks
reconciled. Re-run them after any Morel upgrade; the drift is silent.

### `group v = e` binds a variable, it is not SQL's `AS` — 2026-08-25

0.9 made `yield`/`yieldAll`/`group` steps of the form `v = e` bind `v`
([#387](https://github.com/hydromatic/morel/issues/387)). It is easy to
read that as a column alias. It isn't. `group r = ord.region compute
{...}` binds `r` for use in later steps, but the *output field* is
still called `region`, derived from the expression. When no name can be
derived — `group half = ord.quantity div 10` — you get "cannot derive
label for group expression". To name the output column, use braces:
`group { half = ord.quantity div 10 }`. Recipes 10 and 15 both depend
on this; recipe 10 documents the trap.

### Multi-aggregate `compute` no longer needs names — 2026-08-25

The 0.8 gotcha recorded at the end of Q11 below is fixed. In 0.9,
`compute { count over (), sum over ord.quantity }` auto-names the fields
`count` and `sum`. Names are derived from the aggregate function, so two
of the same kind still collide: `{ sum over a, sum over b }` fails with
"duplicate field 'sum' in record". Recipe 10 documents this.

### Q1 Parquet, Q3 JDBC — not available in 0.8, still absent in 0.9 — 2026-04-18

No `Parquet` structure, no `Jdbc` module. The built-in file reader
recognises `.csv` only. Recipe 06 ("Load Parquet or JDBC") is blocked
entirely for v1 — neither backing option exists. Move to stretch goals
or drop from the cookbook. Track as a recipe-plan update after Phase 0
closes. Transcript: `docs/transcripts/2026-04-18-day3-io-and-dataset.md`.

Re-checked on 0.9.0 (2026-08-25): no `Parquet`, no `Jdbc`. Recipe 06
stays dropped.

### Q5 Regex — not available in 0.8 or 0.9, but not a blocker — 2026-04-18

No regex library in the 0.8 basis. Recipe 14 ("Clean and normalise
strings") stays in scope using the available `String` functions
(`tokens`, `fields`, `map`, `translate`, `isSubstring`, etc.), which
are sufficient for split / lowercase / replace. Don't promise regex
in the recipe. Transcript: `docs/transcripts/2026-04-18-day3-io-and-dataset.md`.

Re-checked on 0.9.0 (2026-08-25): still no regex structure. 0.9 does add
`StringCvt` (`padLeft`, `padRight`, `splitl`, `takel`), which is useful
for formatting but is not pattern matching.

### Q11 Shared dataset — validated on 0.8 — 2026-04-18

`recipes/_data/sample.md` parses cleanly as-is. Twelve orders, six
products, with `SOME`/`NONE` status for the missing-value recipe. A
join + group-by smoke test returns `{category="tea", orderCount=7,
totalQty=96}` and the coffee equivalent, matching what recipes 10 and
11 will want. Transcript: `docs/transcripts/2026-04-18-day3-io-and-dataset.md`.

Incidental gotcha for recipe 10: with more than one `compute`
expression, each needs an explicit `name = ...` — the bare `count over
()` shorthand only works when it's the sole aggregate.

### Q6 group-by — works — 2026-04-18

Syntax: `from e in xs group <key> [compute {name = f over e.field, ...}]`.
Single-key, multi-key (via record key), and aggregate-free grouping all
work on `morel-0.8.0`. Recipe 10 is viable as originally planned.
Transcript: `docs/transcripts/2026-04-18-day2-blockers.md`.

### Q2 JSON — not available in 0.8, still absent in 0.9 — 2026-04-18

Morel 0.8 has no `Json` structure and the built-in file reader
recognises `.csv` but not `.json`. Recipe 05 as originally scoped is
blocked. Plan: move to stretch goals, or rewrite as "hand-translate a
known JSON schema into an inline record list."
Transcript: `docs/transcripts/2026-04-18-day2-blockers.md`.

Re-checked on 0.9.0 (2026-08-25): no `Json` structure; the file reader
still recognises `.csv` only. 0.9's new `Variant.parse : string ->
variant` looked like a candidate, but it parses *Morel* syntax, not
JSON — `Variant.parse "{\"a\": 1}"` throws
`IllegalArgumentException: Expected identifier at position 1`. Recipe
05 stays deferred. Revisit after 1.0.

### Q4 Date/Time — not available in 0.8 — 2026-04-18 *(superseded — see the 0.9 entry above)*

No `Date` or `Time` structure in the 0.8 basis. Recipe 15 moves to
stretch goals per the plan in AGENTS.md ("don't paper over rough
edges"). Do not introduce JVM interop in the main cookbook.
Transcript: `docs/transcripts/2026-04-18-day2-blockers.md`.

Side finding: the CSV file reader types every column as `string`. No
numeric inference from header or content. Worth noting in recipe 04
when we write it.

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
