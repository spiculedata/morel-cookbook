# Transcript — Day 3 (Q1 Parquet, Q3 JDBC, Q5 regex) + dataset smoke test

Date: 2026-04-18
Morel: `morel-0.8.0`
Java: Temurin 21.0.5

## Q1 Parquet — RESOLVED: not available

```morel
Parquet.read;
File.parquet;
```

```
stdIn:1.1-1.8 Error: unbound variable or constructor: Parquet
stdIn:1.1-1.5 Error: unbound variable or constructor: File
```

No `Parquet` structure and no `File` module in the 0.8 basis. The
built-in directory/file reader (a special `file` binding, not a module)
recognises `.csv` only.

## Q3 JDBC — RESOLVED: not available

```morel
Jdbc.connect;
JDBC.connect;
```

```
stdIn:1.1-1.5 Error: unbound variable or constructor: Jdbc
stdIn:1.1-1.5 Error: unbound variable or constructor: JDBC
```

No JDBC. Morel's README mentions that Calcite sits underneath but
user-level JDBC access to external databases is not surfaced in 0.8.

## Q5 Regex — RESOLVED: not available, string functions sufficient

No `Regex` or `RegExp` structure. `String.regex` also absent. The
available string operations in 0.8 are:

```
compare, collate, concat, concatWith, explode, extract, fields, implode,
isPrefix, isSubstring, isSuffix, map, maxSize, size, str, sub, substring,
tokens, translate
```

Verified that these are enough for recipe 14's typical cases:

```morel
String.tokens (fn c => c = #",") "hello,world,foo";
val it = ["hello","world","foo"] : string list

String.map Char.toLower "Hello World";
val it = "hello world" : string

String.translate (fn c => if c = #" " then "_" else str c) "hello world";
val it = "hello_world" : string
```

Recipe 14 stays in scope but must be written without regex — split /
lowercase / replace only.

## Dataset smoke test

Loaded the `orders` and `products` val-bindings from
`recipes/_data/sample.md` and ran a representative join + group-by:

```morel
from ord in orders,
     p in products
  where ord.productId = p.id
  group p.category
    compute {orderCount = count over (), totalQty = sum over ord.quantity};
```

```
val it =
  [{category="coffee",orderCount=5,totalQty=156},
   {category="tea",orderCount=7,totalQty=96}]
  : {category:string, orderCount:int, totalQty:int} list
```

Dataset is runnable on 0.8 as-is.

Incidental finding: when a `group … compute` clause has more than one
aggregate, each needs a field name — `count over ()` is shorthand that
only works as the sole expression. Multiple aggregates require the
`name = expr over source` form. Worth noting in recipe 10.
