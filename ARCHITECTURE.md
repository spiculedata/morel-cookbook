# Architecture

Tech stack and the handful of decisions that matter. Short, deliberately.

## Goals

- Static site, hostable on GitHub Pages or Cloudflare Pages, zero running
  infrastructure.
- Every recipe has a runnable embedded playground.
- Zero ongoing costs once shipped.
- Easy for contributors to add a recipe as a single Markdown file.

## Stack

- **Astro** — static site generator with MDX support. Chosen over Next/Nuxt
  because we don't need SSR and Astro's content collections fit this shape
  well.
- **MDX** — recipes are MDX so each can embed a `<Playground>` component
  inline at the example step.
- **CodeMirror 6** — the editor in the playground. Has a Standard ML mode
  that can be adapted for Morel's relational extensions.
- **Pagefind** — client-side search, zero infra.
- **Plain CSS or Tailwind** — no strong opinion; pick the lighter option
  once scaffolding. Do not add a component library.

## The Morel-in-browser question

This is the one genuinely hard technical decision. Two paths, and Phase 0
exists to pick between them.

### Path A: TeaVM → WebAssembly

Compile the Morel jar to WebAssembly via [TeaVM](https://teavm.org/) or an
equivalent. Fully client-side, zero infra cost, shareable as a single static
site. Risk: Morel's dependency graph (Calcite, Guava, etc.) may not compile
cleanly; TeaVM has known limitations with reflection and parts of the JDK.

**Time budget: one week.** If a trivial snippet runs in the browser at the
end of that week, commit to Path A. If not, fall back to Path B without
guilt.

### Path B: Hosted sandbox

A small Cloudflare Worker, Fly.io instance, or cheap VPS runs Morel
server-side with tight resource limits (CPU, memory, timeout, no network).
Works reliably but costs money and introduces abuse vectors. Acceptable
fallback; not the preferred outcome.

### Decision

Start on Path A. Budget one week. If it's not working, fall back to Path B
and move on. Do not spend a month on this question — the content is what
matters.

## Repo layout

```
morel-starter/
├── README.md
├── AGENTS.md
├── ROADMAP.md
├── RECIPES.md
├── CONVENTIONS.md
├── ARCHITECTURE.md
├── OPEN_QUESTIONS.md
├── .gitignore
├── recipes/
│   ├── _template.md
│   ├── _data/
│   │   └── sample.md
│   ├── 01-first-query.md
│   ├── 02-values-records-lists.md
│   └── ...
└── site/                 (Astro project, created in Phase 0)
    ├── astro.config.mjs
    ├── package.json
    ├── src/
    │   ├── components/
    │   │   └── Playground.astro
    │   ├── content/
    │   │   └── recipes/   (compiled from top-level recipes/)
    │   └── pages/
    └── public/
```

Recipes live at the repo root under `recipes/` as Markdown for easy editing
and contribution. The Astro site in `site/` is the build-only surface that
pulls them in. This separation keeps content changes out of site-code PRs
and vice versa.

## Hosting and deploy

GitHub Pages (free, simple) or Cloudflare Pages (free tier, faster edge).
Either is fine. Deploy from `main` on push. No staging environment — the
site is small enough that previewing locally with `astro dev` is adequate.

## What we're not doing

- No server. No database. No auth. No user-generated content.
- No analytics beyond a privacy-respecting page-view counter (Plausible,
  Umami, or none at all).
- No CI/CD pipeline beyond a single "build and deploy on push" workflow.
- No design system. No component library. No framework beyond Astro.
- No JavaScript bundler tuning. Astro's defaults are fine.

If you feel the urge to add any of the above, re-read `AGENTS.md`.
