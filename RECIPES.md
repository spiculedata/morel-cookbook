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

### [ ] 01 — First query
Define a tiny inline dataset (a dozen rows of fictional orders). Run a
`from…where…yield`. Print the result. The first 30 seconds of the reader's
Morel experience. Sets tone for everything else. Must be short, must feel
like a real result, not a "hello world."

*Note: stub already written at `recipes/01-first-query.md` — refine rather
than replace.*

### [ ] 02 — Values, records, and lists
Quick reference: what is a value, a record, a list. How to construct each.
How destructuring works. Not a tutorial — a lookup page the reader will
bounce back to.

### [ ] 03 — Reading the REPL and fixing your first error
Pastoral recipe. Show a common type error, explain what it is trying to say,
fix it. Morel's type errors are acknowledged rough edges; this recipe helps
readers over the hump.

---

## Getting data in (04–06)

### [ ] 04 — Load a CSV
Bread-and-butter. Header-driven typing, quoting, preview. The most-Googled
recipe.

### [-] 05 — Load JSON — **deferred to stretch (Morel 0.8 has no JSON support)**
Morel 0.8 has no `Json` structure and the file reader doesn't parse
`.json`. Revisit after 0.9. See `OPEN_QUESTIONS.md` resolved Q2.

### [-] 06 — Load Parquet or JDBC — **dropped from v1 (neither available in 0.8)**
No Parquet reader, no JDBC module in 0.8. Move to stretch or drop. See
`OPEN_QUESTIONS.md` resolved Q1/Q3.

---

## Core relational verbs (07–11)

### [ ] 07 — Filter rows
`from…where…yield` in earnest. Multiple conditions. `andalso`/`orelse`,
negation. End with a brief SQL equivalent.

### [ ] 08 — Select and rename columns
Projection. Record construction. Drop, rename, and compute in one place.

### [ ] 09 — Sort, take, skip
Ordering and pagination. Multi-key sort. Include the "top 10 per group"
variant, which is unreasonably painful in SQL and neat in Morel.

### [ ] 10 — Group and aggregate
The single most important recipe in the cookbook. Sum, count, mean, min/max
grouped by one or more keys. Syntax verified on 0.8: `group <key>
[compute {name = f over e.field, ...}]`. Multi-key grouping via record
key (`group {e.a, e.b}`). Note that multi-aggregate `compute` requires
named bindings — bare `count over ()` is shorthand for single-aggregate
only.

### [ ] 11 — Join two tables
Inner, left, the awkward cases. Joins a `products` table onto the `orders`
table introduced in recipe 01.

---

## Real-world mess (12–16)

### [ ] 12 — Derive columns with pattern matching
Classify rows by rule. Pattern matching replacing nested if/else. The recipe
where pattern matching becomes obviously useful.

### [ ] 13 — Handle missing values
`option` types, defaults, counting missing, filtering. Contrast with pandas's
NaN mess where useful. Do not over-score-point.

### [ ] 14 — Clean and normalise strings
Lowercase, trim, split, replace. No regex in 0.8; use `String.tokens`,
`String.fields`, `String.map`, `String.translate`, `String.isSubstring`.
Don't promise regex features.

### [-] 15 — Dates and times — **moved to stretch (no Date/Time library in 0.8)**
Morel 0.8 basis has no `Date` or `Time` structure. Per AGENTS.md, don't
paper over it with JVM interop. Revisit post-v1.

### [ ] 16 — Pivot wide to long (and back)
Reshape operations. Rarely taught well anywhere. Show both directions.

---

## Composition (17–19)

### [ ] 17 — Define a metric once
A named function — `profitMargin` — reused across three queries. The recipe
that makes the reader feel what types and composition buy you over SQL.

### [ ] 18 — Higher-order functions on data
`map`, `filter`, `fold` over lists and over query results. Show the two-way
relationship between relational and functional pipelines. Morel's killer
demo.

### [ ] 19 — Compose queries from small pieces
Three named query functions composed into a larger analysis. Show how types
prevent you from wiring them up wrong.

---

## Capstone (20)

### [ ] 20 — Model a domain with ADTs and test it
Small worked example: orders, payments, refunds as an algebraic data type.
A handful of queries, a couple of assertions checking invariants. Closes the
cookbook on a strong note and hints at why typed modelling matters for
correctness.

---

## Stretch recipes (post-v1, if momentum)

Not commitments. Only attempt after v1 is shipped and there's demand.

- Recursive functions — factorial, tree traversal, a tiny parser.
- Writing a small ETL script with `main`.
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
- Web apps, CLI frameworks, modules, exception handling (Morel 0.8
  limitations — don't paper over them).
- A "From zero to Morel developer in 30 days" curriculum. That is a different
  project. This is a cookbook.
