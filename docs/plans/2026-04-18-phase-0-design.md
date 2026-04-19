# Phase 0 design — verify and scaffold

Date: 2026-04-18
Status: accepted
Supersedes parts of: `ARCHITECTURE.md` (Astro + GitHub Pages → JVM server on Scaleway)

## Goal

Prove the hard technical assumptions and get a deployable site live before writing content. Exit Phase 0 with: Morel 0.8's real capabilities documented, the playground path committed, and `morel.concepttocloud.com` serving recipe 01 end-to-end.

## Decisions locked in this design

1. **Playground: server-side execution.** Morel runs on an existing Scaleway VPS, colocated with the site. Replaces the TeaVM-or-sandbox dilemma in `ARCHITECTURE.md`. The TeaVM spike is retained as a 1-day future-proofing poke, not a gate.
2. **Stack: JVM all the way down.** Site server is a small Kotlin app (Ktor). Markdown → HTML rendered at build time with flexmark. Pagefind for search. No Astro, no Node.
3. **Domain:** `morel.concepttocloud.com`.
4. **Sandbox: per-request child JVM with OS-level limits.** `firejail`/`bwrap`, `ulimit`, dedicated unprivileged user, no network namespace. Docker-per-request is the known upgrade path if abuse appears post-launch.

## Week shape

Three tracks, sequenced by existential risk first.

### Track B — REPL verification (days 1–3)

The content-viability work. Highest priority.

- **Day 1 — bootstrap.** Clone `hydromatic/morel`, build from source, run the REPL. Paste recipe 01 verbatim and confirm its output. Document invocation in `docs/dev-setup.md`.
- **Day 2 — syntax and core features.** Answer Q6 (group-by), Q2 (JSON), Q4 (dates), in that order. If Q6 is unworkable, stop and escalate — the cookbook spine may need rethinking.
- **Day 3 — I/O.** Answer Q1 (Parquet), Q3 (JDBC), Q5 (regex). None are project-killers; worst case a recipe gets rewritten or deferred.

Method: open REPL, try the obvious thing, then the ugly thing. Paste verbatim transcripts into `OPEN_QUESTIONS.md`. No paraphrasing, no speculation about why something failed.

Also in Track B: flesh out `recipes/_data/sample.md` into Morel `val` bindings that actually parse.

### Track C — Server and site (days 4–6)

- **Server.** Ktor app on JVM. Serves static HTML from `public/` and exposes `POST /run` for the playground.
- **Build.** A short Kotlin program walks `recipes/`, renders each `.md` to HTML via flexmark-java, writes to `public/`. Runs Pagefind over the output.
- **Playground execution.** `POST /run` spawns a child `java` process per request, pipes Morel source to stdin, captures stdout/stderr, returns JSON.
- **Sandbox.** Child JVM runs as `morel-sandbox` user, wrapped in `firejail --net=none --read-only=/` with writable `/tmp/$request-id`. Limits: `-Xmx256m`, `ulimit -t 5`, 64KB stdout cap, 5s wall-clock kill. Server-level: 10 req/min per IP, global concurrency cap of 4, queue depth 8, fail-fast past that.
- **Deploy.** `deploy.sh` on the Scaleway box: `git pull`, `./gradlew build`, systemd restart. Triggered manually or via webhook from GitHub push to main.

### Track A — TeaVM poke (day 7)

1 day, non-blocking, notes-only.

Attempt to compile Morel via TeaVM. Goal: learn whether fully-client-side is ever viable, so we know whether to keep the server forever or plan to delete it later. Outcome is a writeup in `docs/spikes/teavm-notes.md`, not a decision.

## Repo layout changes

```
morel-starter/
├── recipes/                  (unchanged — Markdown source)
├── server/                   (new — Ktor app, /run endpoint, static serving)
│   ├── build.gradle.kts
│   └── src/main/kotlin/...
├── build-site/               (new — Markdown → HTML renderer)
│   └── src/main/kotlin/...
├── public/                   (generated, git-ignored)
├── deploy/
│   ├── systemd/morel-cookbook.service
│   └── deploy.sh
├── docs/
│   ├── plans/                (design docs — this file lives here)
│   ├── spikes/               (TeaVM notes etc.)
│   └── dev-setup.md          (how to build Morel locally)
```

`ARCHITECTURE.md` will be updated after Phase 0 closes, not preemptively — we want the decisions to survive contact with the REPL first.

## Definition of done

- All 6 blocker questions in `OPEN_QUESTIONS.md` moved to "Resolved" with verbatim transcripts.
- `recipes/_data/sample.md` contains runnable Morel `val` bindings.
- `morel.concepttocloud.com` serves recipe 01 as HTML.
- `POST /run` executes a trivial snippet under sandbox limits and returns output.
- `deploy.sh` works end-to-end via SSH.
- TeaVM feasibility noted in `docs/spikes/teavm-notes.md` and Q7 resolved.

## Risks and mitigations

- **Q6 group-by is unworkable.** Escalate to repo owner on day 2. The cookbook may need to be restructured around a different core verb, or accept that recipe 10 is a "here's what's awkward in 0.8" piece. Do not paper over it.
- **Sandbox escape.** Start with layered OS-level isolation. Plan B is Docker-per-request; Plan C is pulling the endpoint and going read-only with copy-pasteable snippets. Do not deploy `/run` publicly until the sandbox is tested against obvious attacks (fork bomb, `System.exit`, filesystem writes, network calls).
- **Deploy-on-push is rough.** Acceptable for pre-v1. Replace with a proper CI job only if it becomes a bottleneck.

## Out of scope for Phase 0

Content beyond recipe 01. Pretty styling. Analytics. Monitoring. CI. Staging environment. Anything in the "What we're not doing" list in `ARCHITECTURE.md` still applies.
