---
created: 2026-12-20T12:00:00.000Z
title: Share GSD installation facts and the main-checkout root in one helper
area: tooling
severity: minor
files:
  - scripts/lint.sh:65-66
  - scripts/lint.sh:467
  - scripts/lint.sh:475-476
  - scripts/lint.sh:484
  - scripts/doctor.sh:394
  - scripts/doctor.sh:399
  - scripts/doctor.sh:530
  - scripts/doctor.sh:548
  - scripts/doctor.sh:554-556
  - scripts/doctor.sh:822-824
  - scripts/governance/ask-governed-edit.sh:185-189
completed: 2026-12-23
status: completed
---

## Problem

The GSD pin path and pattern, the package name, the tools path and the install command, and the lookup of the main
checkout's root, are written in `scripts/lint.sh` (`:65-66`, `:467`, `:475-476`, `:484`), in `scripts/doctor.sh`
(`:394`, `:399`, `:530`, `:548`, `:554-556`, `:822-824`) and in `scripts/governance/ask-governed-edit.sh:185-189`. This
breaks question 2 of ADR-0029. ADR-0029 audit T-46.

## Solution

Create `scripts/lib/gsd.sh` with those facts and a `main_checkout_root` helper; lint and doctor source it; the hook
keeps its copy only if it cannot source more, and then a test keeps it equal.

Verification: `scripts/test-lint.sh`, `scripts/test-doctor.sh`, the hook test; `mise x -- scripts/lint.sh`. Size S.

## Outcome

Done in quick task 261223-cbc (2026-12-23) of the quick batch 261223-cbb, on the branch `gsd/phase-4-script-cohesion`.
`scripts/lib/gsd.sh` holds the GSD installation facts and `scripts/lib/main-checkout.sh` the lookup of the main
checkout's root. They are sourced by `scripts/lint/claude-md.sh`, `scripts/doctor.sh`,
`scripts/governance/ask-governed-edit.sh`, `scripts/governance/deny-claude-md-managed-edit.sh`,
`scripts/governance/check-pr.sh` and the GSD fetch step of the Lint job. `scripts/lint.sh` needed no change, because the
claude-md step had moved to its own script. Doctor now accepts only a pin that the claude-md step and CI accept, and
`docs/tooling.md` sends the reader to the commands that doctor and the step print. The plan and the summary are in
`.planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o/`.

Copies that stay, each with its reason:

- `lefthook.yml` and `build-logic/src/main/kotlin/courses.root.gradle.kts` name the pin file in configuration that
  cannot source a shell library.
- `renovate.json5` needs the pin file and the package in its custom manager and package rule.
- `docs/tooling.md` mentions the pin file, the package, a quoted doctor message and the capability commands as reference
  for a reader.
- The project skills `update-dependencies`, `orchestrate-gsd`, `add-project-skill` and `write-codebase-map`, and the
  generated-sections rule of `.claude/CLAUDE.md`, give commands that an agent types as they are written.
- ADRs and upstream records are records of their time.
- The shell tests and `scripts/lint/harness.sh` state the expected values literally, so a changed fact fails a test.
- The archive paths that the fetch step of the Lint job unpacks describe the layout of the tarball.
