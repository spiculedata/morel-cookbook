# Transcript — Day 2 blockers (Q6 group-by, Q2 JSON, Q4 dates)

Date: 2026-04-18
Morel: `morel-0.8.0` tag
Java: Temurin 21.0.5
Invocation: `net.hydromatic.morel.Script` (see `docs/dev-setup.md`)

## Q6 — group-by syntax — RESOLVED: works

Syntax: `group <keyExpr> [compute <aggExpr>]`, where aggregation
expressions use the form `name over e.field`.

### Single-key with multiple aggregates

```morel
from ord in orders
  group ord.region
    compute {count over (), totalQty = sum over ord.quantity};
```

```
val it =
  [{count=1,region="east",totalQty=6},{count=1,region="south",totalQty=30},
   {count=2,region="north",totalQty=20},{count=1,region="west",totalQty=50}]
  : {count:int, region:string, totalQty:int} list
```

### Single-key without aggregation (distinct key values)

```morel
from ord in orders
  group ord.region;
```

```
val it = ["east","south","north","west"] : string list
```

### Multi-key via record key

```morel
from ord in orders
  group {ord.region, ord.product}
    compute {totalQty = sum over ord.quantity};
```

```
val it =
  [{product="Earl Grey",region="north",totalQty=12},
   {product="Darjeeling",region="north",totalQty=8},
   {product="Espresso",region="south",totalQty=30},
   {product="Earl Grey",region="east",totalQty=6},
   {product="Espresso",region="west",totalQty=50}]
  : {product:string, region:string, totalQty:int} list
```

Recipe 10 is viable. The cookbook's spine holds.

## Q2 — JSON support — RESOLVED: NOT available in 0.8

### No `Json` structure in the basis

```morel
Json.parse;
```

```
stdIn:1.1-1.5 Error: unbound variable or constructor: Json
```

Full basis inventory (from `reference.md`): Bag, Bool, Char, Either, Fn,
General, Int, Interact, List, ListPair, Math, Option, Real, Relational,
String, Sys, Vector. No `Json`, no `File`, no `Http`.

### File reader sees `.json` files but can't parse them

The CSV file reader strips the `.csv` extension and parses to a typed
record list:

```morel
from b in file.mdata.books yield b;
```

```
val it = [{pages="322",title="Mythical Man Month"},{pages="657",title="SICP"}]
  : {pages:string, title:string} list
```

(Note: columns arrive as `string`, not inferred as `int` — useful to
flag in recipe 04.)

A `.json` file in the same directory gets exposed as a literal
field name including the extension, with no parsing:

```
java.lang.IllegalArgumentException: no field 'users' in type
  '{books:{...} list, users.json:{...}, ...}'
```

Accessing it with backticks (`` `users.json` ``) yields "no valid
overloads" — the content cannot be deduced into any Morel type.

### Implication

Recipe 05 ("Load JSON") cannot be written against Morel 0.8.0 as
planned. Options: move to stretch goals, rewrite as "inline records
from a known JSON schema" (the reader hand-translates), or wait for
0.9 and revisit.

## Q4 — Date/Time support — RESOLVED: NOT available in 0.8

```morel
Date.year;
Time.now;
```

```
stdIn:1.1-1.5 Error: unbound variable or constructor: Date
stdIn:1.1-1.5 Error: unbound variable or constructor: Time
```

Neither the standard SML `Date` structure nor any Morel equivalent is
in the 0.8 basis. Consistent with reference.md's built-in functions
table.

### Implication

Recipe 15 ("Dates and times") is blocked. Per AGENTS.md / OPEN_QUESTIONS
plan, move to stretch goals — do not paper over the gap with JVM
interop in the main cookbook.
