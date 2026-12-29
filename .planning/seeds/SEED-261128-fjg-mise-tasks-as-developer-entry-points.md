---
id: SEED-261128-fjg
status: dormant
planted: 2026-11-28
planted_during: Phase 3 (Command Walking Skeleton), wave 8 done
trigger_when: Phase 6 (Containerised System) planning, when running the full stack takes several steps (buildpack images, then compose)
scope: small
---

# SEED-261128-fjg: Mise tasks as short developer entry points instead of a Makefile

Add mise tasks (`[tasks]` in `mise.toml`) as short, documented entry points for multi-step developer commands, for
example `up` (`docker compose up -d --wait`), `smoke`, `qodana` (`scripts/qodana.sh`), `doctor` and `gate` (the GSD gate
commands). Do not add a Makefile.

## Why This Matters

Today the commands are few and documented in `docs/tooling.md`, so a task runner removes no real friction. Phase 6
makes the full stack a multi-step run (build the buildpack images, then compose), and that is when one short, pinned
entry point pays off.

A Makefile was considered and rejected on 2026-11-28:

- make is an unpinned extra dependency; macOS ships GNU make 3.81, Linux 4.x, with syntax differences. Every other tool
  here is pinned through `mise.toml` and `mise.lock`.
- It duplicates Gradle (losing build cache, configuration cache and task completion when it wraps Gradle) and the
  commands in `docs/tooling.md` and CI.
- Its syntax (tabs, `.PHONY`, escaping) would need its own lint, editorconfig and REUSE coverage.
- GSD auto-detects a Makefile when it resolves build and test commands (ADR-0054); the gate keys are set explicitly
  today, but a Makefile is one more thing that detection could pick up.

mise is already installed and pinned, runs a task with the right tool environment (JDK, Node), and `mise tasks` lists
the tasks with their descriptions.

## When to Surface

**Trigger:** Phase 6 (Containerised System) planning, when running the full stack takes several steps.

This seed will surface during `/gsd-new-milestone` when the milestone scope matches; raise it when planning Phase 6.

## Scope Estimate

**Small** — a quick task: a handful of `[tasks]` entries, a `docs/tooling.md` section, and the matching lint coverage.
Only add tasks that remove real friction; Gradle stays the build entry point.

`scripts/lint.sh` (quick task 261210-jq8) is a candidate `lint` task; until the seed is taken up the documented command
stays `mise x -- scripts/lint.sh`.

## Breadcrumbs

- `mise.toml` — `[settings]` and `[tools]` only, no `[tasks]` yet
- `scripts/` — `doctor.sh`, `qodana.sh`, `github-settings.sh` (each with a test script)
- `docs/tooling.md` — the developer command reference
- `docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md` — GSD build/test command detection (Makefile, Justfile,
  never Gradle)
- `.planning/ROADMAP.md` — Phase 6: Containerised System

## Notes

Captured from a discussion with the author on 2026-11-28 ("Does it make sense to add make to the project?").
