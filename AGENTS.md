# Instructions for agents

If you are Claude Code or another agent picking up this repository, read this
file first, then `ROADMAP.md`, then `RECIPES.md`, then `CONVENTIONS.md`,
before writing any code or content.

## Mission

Build a small, opinionated, finishable cookbook for Morel — 20 recipe pages
plus a browser-embedded playground — and stop there.

This repository is explicitly NOT a product. It is not a learning management
system. It is not a community platform. It is not trying to become a
commercial venture. It is a focused OSS gift to the Morel community.

The bar for success is: 20 well-written recipes, a working in-browser
playground, a searchable static site, shipped and shareable on Hacker News /
Lobsters / FP communities. When those exist, you are done.

## Principles

### Finish over expand

Every decision should favour shipping a smaller thing over adding a nicer
thing. A finished cookbook with 20 recipes beats a half-finished one with 50.
If you find yourself proposing a new section, a plugin system, user accounts,
progress tracking, or gamification: stop. Those are out of scope — see the
explicit list below.

### Reference, not tutorial

Recipes are reference pages. A reader arrives because they have a specific
question. Answer it in 400 words or fewer. Do not teach the language for its
own sake — teach it in service of the question at hand.

### Respect the reader

The audience is working data people, not beginners and not PL theorists.
Assume they know what a CSV is, what a join is, and what `null` is. Do not
explain concepts they already have. Where a Morel approach beats a SQL or
pandas approach, show the comparison succinctly. Where it doesn't, don't
manufacture one.

### Honesty about rough edges

Morel is at 0.9. Some things don't work well yet. When a recipe hits a
limitation, say so in the prose and move on — don't paper over it. See
`OPEN_QUESTIONS.md` for the current list of unknowns; update that file when
you learn something new.

## Working style

Before writing code or prose, verify assumptions. If a recipe's approach
depends on Morel supporting Parquet / dates / regex / JDBC, check the Morel
source or run a REPL test first. `OPEN_QUESTIONS.md` is the source of truth
for what's verified versus assumed.

When you finish a recipe:

1. Update `RECIPES.md` to mark it `[x]`.
2. Link the page from the "see also" sections of sibling recipes where
   relevant.
3. Run the embedded code blocks against the actual Morel runtime before
   declaring the recipe done. Broken snippets are worse than missing recipes.

When scope creep is tempting, push back in a PR comment rather than silently
expanding. The repo owner decides.

## What's out of scope

Don't do these things even if they sound nice:

- User accounts, authentication, progress tracking
- A content management system or editorial workflow
- Translations (may come post-v1, not before)
- Conversion funnels to any commercial product
- Theory-heavy pages on functors, monads, category theory
- Benchmarks against Python / SQL / anything
- Tutorials that require more than one recipe to make sense
- Anything you find yourself labelling "v2" or "future"
- Web apps, CLI frameworks, modules, exception handling (Morel 0.9 gaps —
  don't try to work around them)

## If you get stuck

Ambiguities should surface as a PR comment or an entry in `OPEN_QUESTIONS.md`,
not as invented content. It is better to leave a recipe unwritten than to
guess at Morel's behaviour and publish something wrong.

When the right answer requires a product decision (pricing, branding,
positioning, expanding scope), stop and ask the repo owner. Those are not
agent decisions.
