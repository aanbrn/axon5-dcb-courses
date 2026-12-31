---
created: 2026-12-30T12:32:02.379Z
title: Remove every retelling of a decision that an ADR owns
area: docs
severity: minor
files:
  - .planning/PROJECT.md:18
  - .planning/PROJECT.md:117
  - docs/adr/0009-repository-layout-and-project-naming.md:100
  - docs/adr/0009-repository-layout-and-project-naming.md:175-176
---

## Problem

A decision has one owner, its ADR (question 2 of ADR-0029). Other artifacts still tell some decisions again, so a change
of the ADR leaves them wrong unnoticed. The author decided on 2026-12-30 that all of these retellings go.

Known after quick task 261230-pud, which cut twelve Key Decision rows of `.planning/PROJECT.md`:

- `.planning/PROJECT.md:117`, the row on the `Coming from aggregates` sections, retells ADR-0044: the shape check, the
  author's reading and the reader test that was removed
- `.planning/PROJECT.md:18` gives the seven days of the cooldown, which ADR-0046 owns
- `docs/adr/0009-repository-layout-and-project-naming.md:100` and `:175-176` say that the project path `:doctor` appears
  in ADR-0011, but it has stood in ADR-0034 since 2026-12-16

The verifiers of quick batch 261230-puy named these places on the same day:

- ADR-0011: comments of `compose/infra.yaml` and `compose/postgres/init/01-service-databases.sh`, and
  `.planning/codebase/INTEGRATIONS.md:18-21`
- ADR-0014: `REUSE.toml` and `NOTICE` on the vendored Kotlin backend skills
- ADR-0019 and UP-0009: comments of `mise.toml`
- ADR-0046: comments of `renovate.json5`, `.qodana/profiles/courses.xml:4-5` and the `update-dependencies` skill, which
  copies the number of days four times

Quick task 261231-iig found these on 2026-12-31:

- ADR-0018: the note on the Qodana image in `renovate.json5`, which repeats the IDE parity rule
- ADR-0033: comments of `build-logic/build.gradle.kts` (the lanes and the caches) and of the `functional-test` job in
  `.github/workflows/ci.yml`, the header of `scripts/ci/functional-test-inputs.sh` and the KDoc of
  `FIXTURE_DAEMON_JVM_ARGUMENTS` in `GradleFixture.kt`
- ADR-0035: the comment in `build-logic/build.gradle.kts` on why detekt is the only gate for three constructs there

The verifiers of quick tasks 261231-iik and 261231-rat named these on the same day:

- UP-0012 and ADR-0008: the Docker Engine version in `.planning/spikes/CONVENTIONS.md:27` and `MANIFEST.md:15`
- the version catalog: the versions of Axon Server and `java-uuid-generator` in `.planning/spikes/CONVENTIONS.md`, which
  are out of date by now
- `docs/tooling.md`: the lists of the doctor checks in ADR-0034 and in the comment of the `doctor` job in
  `.github/workflows/ci.yml`, which leave out some checks

In the other direction, the scenario table of `docs/build-performance.md` repeats the task lines and the comments of
`build-performance.scenarios`.

This list is not complete: nobody has compared the rest of the repository with the ADRs yet.

## Solution

End state: no tracked live artifact retells a decision that an ADR owns. It names the ADR, and it keeps only what is its
own, such as a setting, an instruction or a record of delivery. Nothing is lost: a reason or a fact that no ADR holds
moves into the owning ADR before its copy goes. Records of finished work stay as they are.

How: go through the ADRs one by one and search the live artifacts for each decision, those above included: the other
sections of `.planning/PROJECT.md`, `docs/`, the skills, the comments of configuration files and scripts, and the other
ADRs. Proof: a table of every place found with its owner and what happened to it, and `mise x -- scripts/lint.sh` passes.

Other todos own a part of this and keep it: the trim of `docs/tooling.md`, the meaning rule of ADR-0044 in the skills
and the citation of the ADR template for the `Coming from aggregates` rule. Do this one after them.
