# Roadmap

Phased plan from empty repo to v1.0. Time estimates assume one part-time
engineer (evenings and weekends); real calendar time may stretch. The phases
matter, the dates don't.

The overriding rule: never expand the scope of a phase to include work that
belongs in a later phase. If Phase 1 is going well, resist the urge to start
Phase 2 work early — finish Phase 1 first.

## Phase 0 — verify and scaffold (≈1 week)

Goal: prove the hard technical assumptions before writing content.

- Answer the blocking questions in `OPEN_QUESTIONS.md` by actually running
  Morel 0.9, not by reading the README.
- Run a one-day TeaVM-to-WASM spike on Morel. If it compiles and runs a
  trivial snippet, commit to Path A (see `ARCHITECTURE.md`). If it's clearly
  going to be a multi-week project, drop to Path B (hosted sandbox) and move
  on without guilt.
- Scaffold the Astro site under `site/` — empty but deployable.
- Get one "hello world" Morel snippet running end-to-end (either
  browser-embedded or via the hosted fallback).
- Set up GitHub Pages or Cloudflare Pages deploy from main.
- Write up the concrete shared dataset at `recipes/_data/sample.md` (draft
  already stubbed — flesh out into proper Morel `val` bindings).

**Definition of done:** a static site is live at a public URL; clicking "run"
on one embedded snippet produces output; `OPEN_QUESTIONS.md` has blockers
resolved.

## Phase 1 — core recipes and playground UX (≈3 weeks)

Goal: the first five recipes and a reusable `<Playground>` component.

- Build the `<Playground>` Astro component: code editor (CodeMirror 6), run
  button, output pane, error display.
- Write recipes 01–05 from `RECIPES.md`.
- Wire each recipe page to the playground with a pre-filled snippet.
- Client-side routing and navigation between recipes.

**Definition of done:** five recipes live on the deployed site, each with a
runnable playground; a reader can follow 01 → 05 without getting lost or
hitting a broken example.

## Phase 2 — fill out the cookbook (≈5 weeks)

Goal: the remaining 15 recipes.

- Recipes 06–20, roughly in order (06 and 15 are the most likely to hit
  Morel limitations — if they do, flag and move on, don't delay the batch).
- Cross-linking ("see also") between related recipes as each is written.
- Client-side search via Pagefind.
- A landing page that's worth sharing.

**Definition of done:** all 20 recipes live, cross-linked, searchable,
readable end to end in sequence.

## Phase 3 — polish and launch (≈1 week)

Goal: make it presentable and ship it.

- Proofread every recipe. Every code block is run against the actual Morel
  runtime.
- Write the launch post (short — what it is, who it's for, what's next).
- Announce on Hacker News, Lobsters, r/ProgrammingLanguages, FP Discords.
  Ping Julian Hyde directly as a courtesy.
- Tag v1.0.
- Accept PRs. Do not promise features. Let it settle.

**Definition of done:** v1.0 tagged, launch post submitted, you can walk
away.

## Post-v1

Deliberately vague. Things that might happen if people care and you feel like
it: more recipes from the stretch list in `RECIPES.md`, a "from pandas to
Morel" cheat sheet, a downloadable PDF, community-contributed recipes. None
of these are commitments. The project is allowed to be finished.
