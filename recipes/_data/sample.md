# Shared sample dataset

Every recipe uses this fictional dataset where it plausibly can. It's a
small tea-and-coffee importer with two tables, `orders` and `products`.

Verified against `morel-0.8.0` on 2026-04-18 — both `val` bindings parse,
types infer as intended, and a representative join + group-by over them
produces sensible output. See
`docs/transcripts/2026-04-18-day3-io-and-dataset.md`.

Reusing the dataset across recipes means the reader doesn't re-orient on
every page. Use a different dataset only when the recipe genuinely requires
it (e.g., time-series for dates, wide-format for pivot recipes).

## `orders`

Each order is a record with fields `id`, `productId`, `quantity`, `customer`,
`region`, `date`, and `status`. Twelve rows, chosen to be interesting for
group-by, join, and filter examples. Two orders have `status = "cancelled"`;
one has `status = NONE` to exercise missing-value recipes.

```morel
val orders = [
  { id = 1,  productId = 101, quantity = 12, customer = "Bramble Cafe",      region = "north", date = "2025-09-02", status = SOME "fulfilled" },
  { id = 2,  productId = 204, quantity = 30, customer = "Granary Foods",     region = "south", date = "2025-09-03", status = SOME "fulfilled" },
  { id = 3,  productId = 103, quantity = 8,  customer = "Bramble Cafe",      region = "north", date = "2025-09-05", status = SOME "fulfilled" },
  { id = 4,  productId = 204, quantity = 50, customer = "Ironbridge Hotel",  region = "west",  date = "2025-09-07", status = SOME "fulfilled" },
  { id = 5,  productId = 101, quantity = 6,  customer = "Kiln & Crumb",      region = "east",  date = "2025-09-10", status = SOME "cancelled" },
  { id = 6,  productId = 202, quantity = 20, customer = "Granary Foods",     region = "south", date = "2025-09-12", status = SOME "fulfilled" },
  { id = 7,  productId = 103, quantity = 14, customer = "Harbour Roastery",  region = "west",  date = "2025-09-14", status = SOME "fulfilled" },
  { id = 8,  productId = 102, quantity = 25, customer = "Ironbridge Hotel",  region = "west",  date = "2025-09-18", status = SOME "fulfilled" },
  { id = 9,  productId = 201, quantity = 40, customer = "Bramble Cafe",      region = "north", date = "2025-09-21", status = SOME "cancelled" },
  { id = 10, productId = 103, quantity = 9,  customer = "Kiln & Crumb",      region = "east",  date = "2025-09-24", status = SOME "fulfilled" },
  { id = 11, productId = 202, quantity = 16, customer = "Harbour Roastery",  region = "west",  date = "2025-09-27", status = NONE },
  { id = 12, productId = 101, quantity = 22, customer = "Granary Foods",     region = "south", date = "2025-09-30", status = SOME "fulfilled" }
];
```

## `products`

Each product has `id`, `name`, `category`, `supplier`, and `price` (in GBP
per kilo). Six rows — enough variety for joins, group-by-category, and
price-derived columns.

```morel
val products = [
  { id = 101, name = "Earl Grey",   category = "tea",    supplier = "Ceylon Imports",  price = 18.50 },
  { id = 102, name = "Darjeeling",  category = "tea",    supplier = "Ceylon Imports",  price = 24.00 },
  { id = 103, name = "Assam",       category = "tea",    supplier = "Ceylon Imports",  price = 16.00 },
  { id = 201, name = "Espresso",    category = "coffee", supplier = "Andean Trade",    price = 22.00 },
  { id = 202, name = "Colombia",    category = "coffee", supplier = "Andean Trade",    price = 19.50 },
  { id = 204, name = "Ethiopia",    category = "coffee", supplier = "Horn Coffee Co",  price = 28.00 }
];
```

## Notes for recipe authors

- Leave the dataset alone unless you have a good reason. Every extra
  variation is a reorientation cost for the reader.
- If a recipe needs a subset, slice `orders` or `products` inline rather
  than redefining them.
- If a recipe genuinely needs a different dataset (e.g., time-series for
  recipe 15), define it inline in that recipe and note the deviation at the
  top of the page.
- The `status = NONE` row on order 11 is deliberately there to exercise
  `option` handling in recipe 13 — don't remove it.
