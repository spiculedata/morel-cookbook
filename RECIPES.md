# Recipe list

Twenty recipes, in order. Each recipe is one short page, roughly 300–500
words of prose plus one or two code blocks. The ordering is pedagogical in
the sense that concepts accumulate, but each page stands alone as a
reference — a reader should be able to land on any single recipe from Google
or a cross-link and get useful output.

Status key: `[ ]` not started · `[~]` in progress · `[x]` written and
published · `[-]` deferred or dropped (see note).

---

## Warm-up (01–03)

### [x] 01 — First query
Define a tiny inline dataset (a dozen rows of fictional orders). Run a
`from…where…yield`. Print the result. The first 30 seconds of the reader's
Morel experience. Sets tone for everything else. Must be short, must feel
like a real result, not a "hello world."

*Note: stub already written at `recipes/01-first-query.md` — refine rather
than replace.*

### [x] 02 — Values, records, and lists
Quick reference: what is a value, a record, a list. How to construct each.
How destructuring works. Not a tutorial — a lookup page the reader will
bounce back to.

### [x] 03 — Reading the REPL and fixing your first error
Pastoral recipe. Show a common type error, explain what it is trying to say,
fix it. Morel's type errors are acknowledged rough edges; this recipe helps
readers over the hump.

---

## Getting data in (04–06)

### [x] 04 — Load a CSV
Bread-and-butter. Header-driven typing, quoting, preview. The most-Googled
recipe.

### [-] 05 — Load JSON — **deferred to stretch (still no JSON support in 0.9)**
No `Json` structure and the file reader doesn't parse `.json`, re-checked
on 0.9.0. Revisit after 1.0. See `OPEN_QUESTIONS.md` resolved Q2.

### [-] 06 — Load Parquet or JDBC — **dropped from v1 (neither available in 0.9)**
No Parquet reader, no JDBC module, re-checked on 0.9.0. See
`OPEN_QUESTIONS.md` resolved Q1/Q3.

---

## Core relational verbs (07–11)

### [x] 07 — Filter rows
`from…where…yield` in earnest. Multiple conditions. `andalso`/`orelse`,
negation. End with a brief SQL equivalent.

### [x] 08 — Select and rename columns
Projection. Record construction. Drop, rename, and compute in one place.

### [x] 09 — Sort, take, skip
Ordering and pagination. Multi-key sort. Include the "top 10 per group"
variant, which is unreasonably painful in SQL and neat in Morel.

### [x] 10 — Group and aggregate
The single most important recipe in the cookbook. Sum, count, mean, min/max
grouped by one or more keys. Syntax verified on 0.9: `group <key>
[compute {name = f over e.field, ...}]`. Multi-key grouping via record
key (`group {e.a, e.b}`). On 0.9, `compute { count over (), sum over
e.qty }` auto-names its fields; two aggregates of the same kind collide
and still need explicit `name = …` bindings.

### [x] 11 — Join two tables
Inner and outer. 0.9 added `left`/`right`/`full join`, which make the
other side's fields `option` — read them with the safe navigation
operator `?.`. Joins a `products` table onto the `orders` table
introduced in recipe 01.

---

## Real-world mess (12–16)

### [x] 12 — Derive columns with pattern matching
Classify rows by rule. Pattern matching replacing nested if/else. The recipe
where pattern matching becomes obviously useful.

### [x] 13 — Handle missing values
`option` types, defaults, counting missing, filtering. Contrast with pandas's
NaN mess where useful. Do not over-score-point.

### [x] 14 — Clean and normalise strings
Lowercase, trim, split, replace. Still no regex in 0.9; use `String.tokens`,
`String.fields`, `String.map`, `String.translate`, `String.isSubstring`.
Don't promise regex features.

### [x] 15 — Dates and times
Morel 0.9 added the `Date` and `Time` structures, so this is back in
scope and written. Parse ISO strings by splitting and calling
`Date.date` — `Date.fromString` wants SML's `"Tue Sep 02 00:00:00 2025"`
format and returns `NONE` for `"2025-09-02"`. `month` and `weekday` are
real datatypes, so `Date.month d = Otc` is a compile error rather than
an empty result. Set `Sys.set ("timeZone", "UTC")` first for
reproducible output.

### [x] 16 — Pivot wide to long (and back)
Reshape operations. Rarely taught well anywhere. Show both directions.

---

## Composition (17–19)

### [x] 17 — Define a metric once
A named function — `profitMargin` — reused across three queries. The recipe
that makes the reader feel what types and composition buy you over SQL.

### [x] 18 — Higher-order functions on data
`map`, `filter`, `fold` over lists and over query results. Show the two-way
relationship between relational and functional pipelines. Morel's killer
demo.

### [x] 19 — Compose queries from small pieces
Three named query functions composed into a larger analysis. Show how types
prevent you from wiring them up wrong.

---

## Capstone (20)

### [x] 20 — Model a domain with ADTs and test it
Small worked example: orders, payments, refunds as an algebraic data type.
A handful of queries, a couple of assertions checking invariants. Closes the
cookbook on a strong note and hints at why typed modelling matters for
correctness.

---

## Stretch recipes (post-v1, if momentum)

Not commitments. Only attempt after v1 is shipped and there's demand.

- Recursive functions — factorial, tree traversal, a tiny parser.
- Writing a small ETL script with `main`.
- Datalog. 0.9 added a Datalog sub-language with stratified negation
  (`Datalog.execute`), whose relations a `from` query can consume. Novel
  and well-documented upstream, but it's a second language to teach and
  the cookbook is a Morel cookbook. Stretch at best.
- Queries over unbounded variables. 0.9 can invert predicates and solve
  for the rows itself, SAT solver and all. Genuinely striking, and
  genuinely not a "how do I do my job" recipe.
- Peek at the query plan. 0.9 adds `Sys.plan`, `Sys.planEx phase` and
  `Sys.parseTree`, which makes the long-standing stretch idea above
  actually buildable.

## 0.9 features deliberately left out

Reviewed against the 0.9.0 release notes and skipped on purpose, so a
future pass doesn't mistake these for oversights:

- `Word`, `word` type — unsigned-integer work isn't a data-cookbook need.
- `Variant` / `variant` — dynamically-typed values, which cuts against
  the "types are the selling point" thesis, and `Variant.parse` reads
  Morel syntax rather than JSON so it doesn't rescue recipe 05 either.
- Tabular output mode improvements (nested collections, `option` and
  enum rendering, string folding) — the cookbook quotes `classic`
  output throughout; switching would invalidate every output block.
- List-constructor ranges (`[0..^10, 20, 100..]`) and the `Range`
  structure — neat, but cookbook data comes from lists and CSVs, not
  generated ranges.
- Attributes and doc comments, nested block comments, `type_string`,
  qualified types for overloaded identifiers — authoring and type-system
  detail, not recipe material.
- Tail-call optimization, dependent joins, FBBT/SAT bound tightening,
  stack-based evaluation — engine internals; they make things work, they
  aren't things a reader does.
- Shell syntax highlighting and history — noted in `docs/dev-setup.md`
  rather than in a recipe.
- JVM interop for things Morel doesn't cover natively.
- Writing your own higher-order function — a generic `summarise`.
- Peek at the query plan — unusually cool for Morel because Calcite sits
  underneath.
- From pandas to Morel — a one-page crossover cheat sheet.

---

## Explicit non-goals

Not in scope, ever, in this cookbook:

- Benchmarks vs. Python / SQL / anything.
- Theory on functors, monads, category theory.
- Tutorials that require more than one recipe to make sense.
- Web apps, CLI frameworks, modules, exception handling (Morel 0.9
  limitations — don't paper over them).
- A "From zero to Morel developer in 30 days" curriculum. That is a different
  project. This is a cookbook.
