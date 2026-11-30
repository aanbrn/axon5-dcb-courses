---
created: 2026-11-30T08:33:32.531Z
title: Amend the ADR-0009 rationale for flat Gradle project names
area: docs
severity: minor
files:
  - docs/adr/0009-repository-layout-and-project-naming.md:51-57
  - docs/adr/0009-repository-layout-and-project-naming.md:97-113
  - settings.gradle.kts
---

## Problem

ADR-0009 keeps the backend Gradle projects flat (`:contracts-kernel`, `:command-service`, ...) and maps each one to its
`backend/...` directory with `projectDir` in `settings.gradle.kts`. The author confirmed the decision on 2026-11-30
(option A: keep it, fix the reasoning), but its rationale in the "Flat names" bullet and the option list is weak:

1. The intermediate-project argument compares against `:contracts:kernel`, a path that does not mirror the tree. The
   fully mirrored option `:backend:contracts:kernel` maps onto the existing directories `backend/` and
   `backend/contracts/`, so it has no intermediate project without a directory. The ADR never considered it.
2. "The flat names equal the compose service names, so image names derive from them" is imprecise: a Gradle
   `project.name` is the last path segment, so `:backend:command-service` is also named `command-service`.
3. The mixed convention (`:tooling:*` nested, backend flat) is acknowledged but not justified.

The deciding arguments are not written down:

- Unique leaf project names. A mirrored tree gives generic names (`kernel`, `events`, `commands`, `queries`) that flow
  into jar names, IDE modules, publication coordinates, and Kover and Qodana reports.
- Short task paths such as `:command-service:integrationTest`. CI, the GSD gate commands
  (`workflow.test_command`) and the docs already reference them.

## Solution

After Phase 03 completes, add a dated amendment to ADR-0009. It changes only the ADR text, not the decision.

- Add the fully mirrored option (`:backend:contracts:kernel`) with its pros and cons.
- Narrow arguments 1 and 2 to what holds, or remove them.
- State the deciding arguments: unique leaf names and short, already-referenced task paths.
- Explain why `:tooling:*` stays nested, or record a decision to align it.

Run it as a GSD quick task. The amendment must pass `checkAdrs`, Vale and typos.
