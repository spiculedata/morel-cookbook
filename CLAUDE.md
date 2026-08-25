# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Read order

Before writing code or content, read in this order: `AGENTS.md` → `ROADMAP.md` → `RECIPES.md` → `CONVENTIONS.md`. `OPEN_QUESTIONS.md` is the source of truth for what's verified vs. assumed about Morel 0.9.

## Repo status

Pre-v1. **There is no `site/` directory yet** — there is a Kotlin/Ktor preview server under `server/` (`./gradlew buildSite` renders `recipes/*.md` into `public/`), but no Astro project. 18 of the 20 recipes are written; 05 (JSON) and 06 (Parquet/JDBC) are deferred because Morel still lacks the backing libraries. The Astro site lands in Phase 0 (see `ROADMAP.md`).

## What this repo is

A finite cookbook for [Morel](https://github.com/hydromatic/morel): 20 recipe pages + an in-browser playground, then stop. Not a tutorial, not a product, not a platform. The "finish over expand" principle in `AGENTS.md` overrides the instinct to add features.

## Architecture (planned)

- **Content lives at the repo root** under `recipes/` as plain Markdown — deliberately separated from the `site/` Astro project that will consume it. This keeps content PRs free of site-code churn.
- **Stack** (per `ARCHITECTURE.md`): Astro + MDX, CodeMirror 6 for the playground editor, Pagefind for search. Static hosting (GitHub Pages or Cloudflare Pages). No server, no DB, no auth.
- **Morel-in-browser** is the one hard decision. Path A is TeaVM → Wasm with a one-week budget; Path B is a hosted sandbox as fallback. Do not spend more than a week on this.

## Recipe authoring rules that matter

From `CONVENTIONS.md` — these are enforced, not suggestions:

- Recipe structure is fixed: frontmatter → problem statement (one sentence) → one runnable example (no placeholders, no `…`, no `// TODO`) → 3–6 sentences of "what's happening" → 1–2 variations → 2–3 "see also" links. Follow `recipes/_template.md`.
- **400-word prose cap per recipe.** Code doesn't count. If it wants to be longer, split it.
- Tone: direct, no "simply/just/easy", no exclamation marks, no emoji, no cheerleading, no upsells.
- Filenames: `NN-kebab-case.md`, zero-padded.
- Shared dataset (tea/coffee importer, `orders` + `products`) defined in recipe 01 and reused across recipes where plausible. Dataset reference: `recipes/_data/sample.md`.
- Show inferred type signatures for introduced functions — types are a selling point.
- Do not cross-link to unwritten recipes.
- Do not paper over Morel 0.9 rough edges; note them plainly. Record new unknowns in `OPEN_QUESTIONS.md`.

## Finishing a recipe

1. Mark it `[x]` in `RECIPES.md`.
2. Add "see also" links from sibling recipes where relevant.
3. Run every embedded code block against a real Morel runtime before declaring done. Broken snippets are worse than missing recipes.

## Explicitly out of scope

Accounts, CMS, translations, commercial funnels, theory-heavy pages, benchmarks, multi-recipe tutorials, anything labelled "v2". Also: web apps, CLI frameworks, modules, exception handling (Morel 0.9 gaps — `raise` exists but `handle` and user-defined exceptions do not — don't work around them). See `AGENTS.md` for the full list. When tempted to expand scope, push back in PR comment rather than silently adding.

## When stuck

Record ambiguity in `OPEN_QUESTIONS.md` or as a PR comment. Do not invent Morel behaviour. Product decisions (pricing, branding, scope expansion) go to the repo owner.
