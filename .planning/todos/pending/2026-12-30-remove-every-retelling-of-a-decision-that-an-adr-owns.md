---
created: 2026-12-30T12:32:02.379Z
title: Remove every retelling of a decision that an ADR owns
area: docs
severity: minor
files:
  - .planning/REQUIREMENTS.md
  - build-logic/src/main/kotlin/courses.detekt.gradle.kts
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - docs/tooling.md
  - scripts/ci/wait-for-dependency-snapshots.sh
  - scripts/upstream/changed-dependencies.sh
---

## Problem

A decision has one owner, its ADR (question 2 of ADR-0029). Other artifacts still tell some decisions again, so a change
of the ADR leaves them wrong unnoticed. The author decided on 2026-12-30 that all of these retellings go.

Two quick tasks settled every place that was known until then: 270101-ofy, the first slice, and 270102-cdi, the second.
After them the repository is compared with one group of ADRs after the other. Quick task 270102-hd5 did it for ADR-0005,
ADR-0008, ADR-0011, ADR-0018, ADR-0034, ADR-0051 and ADR-0053 and for UP-0012. The SUMMARY files have the tables, which
also say which places keep their text and why. What is left is the comparison with the other ADRs. The planning of the
second slice met these places, which are not checked against their owners:

- ADR-0031 and ADR-0040: the header of `scripts/upstream/changed-dependencies.sh`
- ADR-0035: the comment above `checkStaleSuppressions` in `build-logic/src/main/kotlin/courses.detekt.gradle.kts`
- ADR-0046: the number of days in ADR-0019
- ADR-0057: the header of `scripts/ci/wait-for-dependency-snapshots.sh`

Two places contradict ADR-0008. An approved requirement stands behind each, so the author decides about them:

- The row `pack` of the planned tools in `docs/tooling.md`, which TOOL-01 names. ADR-0008 builds the images without it.
- The last clause of INFRA-17, which leaves open whether the environment of a buildpack can appear in `Config.Env`.
  ADR-0008 says that it never does.

## Solution

End state: no tracked live artifact retells a decision that an ADR owns. It names the ADR, and it keeps only what is its
own, such as a setting, an instruction or a record of delivery. Nothing is lost: a reason or a fact that no ADR holds
moves into the owning ADR before its copy goes. Records of finished work stay as they are.

How: go through the ADRs one by one and search the live artifacts for each decision, those above included: the other
sections of `.planning/PROJECT.md`, `docs/`, the skills, the comments of configuration files and scripts, and the other
ADRs. Proof: a table of every place found with its owner and what happened to it, and `mise x -- scripts/lint.sh` passes.
