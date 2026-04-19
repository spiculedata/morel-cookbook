# Conventions

Editorial discipline for the cookbook. Follow these. Disagreements surface as
PR discussions, not silent deviations.

## Recipe structure

Every recipe page follows the same structure. See
[`recipes/_template.md`](./recipes/_template.md) for the literal template.

1. **Frontmatter.** Title, one-line description, ordering number, estimated
   read time, tags, see-also, status.
2. **Problem statement.** One sentence. "I want to X."
3. **Minimal example.** One runnable code block. No placeholders. No `…` or
   `// TODO`. The reader copies it, runs it, gets output.
4. **What's happening.** Three to six sentences of prose. Not more. Explain
   the novel part; skip the obvious part.
5. **Variations.** One or two small variations: a different predicate, a
   different dataset slice, a slightly harder case. Keep tight.
6. **See also.** Links to two or three related recipes with a short note on
   why each is relevant.

## Word budget

400 words of prose per recipe, hard cap. Code blocks don't count. If a
recipe wants to be longer, that's a signal to split it, not to stretch the
limit.

## Tone

Direct, not chirpy. Assume competence. Do not use "simply", "just", or
"easy" — all three are lies most of the time. Compare to SQL or pandas only
when the comparison is genuinely illuminating, never to score points.

No exclamation marks. No emoji. No "Congratulations, you just wrote your
first Morel query!" cheerleading.

## Shared dataset

Every recipe uses the same fictional dataset where possible: a small
tea-and-coffee importer with two tables, `orders` and `products`. The
dataset lives at [`recipes/_data/sample.md`](./recipes/_data/sample.md) and
is defined inline as a Morel `val` binding in recipe 01. Reusing it means
the reader doesn't re-orient on every page.

Variations from the shared dataset are allowed when a recipe really needs
different data (e.g., time-series for recipe 15), but prefer reuse where
plausible.

## Code style

- 2-space indentation in Morel snippets.
- Match the style of the Morel repo's own examples where they exist.
- Prefer named functions over deeply-nested anonymous ones.
- Show the inferred type signature for any function introduced — types are a
  selling point; surface them, don't hide them.
- Every code block should be runnable as shown. No elision.

## What a recipe must not do

- Teach the whole language. Each recipe is one idea.
- Reference unwritten recipes as if they exist. Leave the cross-link out
  until the sibling exists.
- Assume capabilities that aren't verified in `OPEN_QUESTIONS.md`.
- End with a "call to action" or an upsell. This is a cookbook, not a
  marketing page.
- Apologise for Morel's rough edges by hiding them. Note them plainly and
  move on.

## Filenames

`NN-kebab-case-title.md` under `recipes/`. Keep the `NN` zero-padded (`01`,
not `1`) for clean sorting.

## Commit discipline

One recipe per PR where possible. Commit messages like `recipe 07: filter
rows`. Small PRs land faster and are easier to review.
