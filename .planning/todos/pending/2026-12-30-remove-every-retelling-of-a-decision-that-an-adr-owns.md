---
created: 2026-12-30T12:32:02.379Z
title: Remove every retelling of a decision that an ADR owns
area: docs
severity: minor
files:
  - .github/workflows/ci.yml
  - compose.yaml
  - qodana.yaml
  - renovate.json5
  - docs/build-performance.md
  - .planning/PROJECT.md
---

## Problem

A decision has one owner, its ADR (question 2 of ADR-0029). Other artifacts still tell some decisions again, so a change
of the ADR leaves them wrong unnoticed. The author decided on 2026-12-30 that all of these retellings go.

Quick task 270101-ofy, the first slice, settled every place that was known until then. Its SUMMARY has the table, which
also says which places keep their text and why. What is left is the comparison of the rest of the repository with the
ADRs, which nobody has made yet. The planning of that slice met these places, which are not checked against their
owners:

- ADR-0011: the header of `compose.yaml` and the comment of the `compose-smoke` job in `.github/workflows/ci.yml`
- ADR-0016: the headers of `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh`,
  which the ADR itself says carry the same reasoning
- ADR-0018: the comments of `qodana.yaml` and of the `qodana` job in `ci.yml`
- ADR-0031, ADR-0057, ADR-0058 and ADR-0059: the comments of the `upstream-records`, `dependency-review`, `build` and
  `integration-test` jobs in `ci.yml`
- ADR-0033 and ADR-0016: the KDoc of the class `GradleFixture`
- ADR-0046: the number of days in the descriptions and pull request notes of `renovate.json5` and in ADR-0014, ADR-0045
  and ADR-0050. ADR-0027 and ADR-0051 name it in dated records
- UP-0012: the Docker Engine version in ADR-0008 and in the image store line of `docs/tooling.md`
- the version catalog: the image tag of Axon Server in
  `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md`, which is out of date
- `gradle.properties`: the section on speed-ups in `docs/build-performance.md`
- the Key Decision rows of `.planning/PROJECT.md` on INFRA-11, on the test suffixes (ADR-0010), on the exemption of the
  sidecar lock files (ADR-0041) and on the TypeIDs (ADR-0007)
- ADR-0041: the header of `governance/governed-paths.txt`
- the "Why" lines of the `update-dependencies` skill

One value has two homes, too: `18628`, the Marketplace number of the Axon plugin, stands in `renovate.json5` and in
`.qodana/axon-plugin.properties`.

## Solution

End state: no tracked live artifact retells a decision that an ADR owns. It names the ADR, and it keeps only what is its
own, such as a setting, an instruction or a record of delivery. Nothing is lost: a reason or a fact that no ADR holds
moves into the owning ADR before its copy goes. Records of finished work stay as they are.

How: go through the ADRs one by one and search the live artifacts for each decision, those above included: the other
sections of `.planning/PROJECT.md`, `docs/`, the skills, the comments of configuration files and scripts, and the other
ADRs. Proof: a table of every place found with its owner and what happened to it, and `mise x -- scripts/lint.sh` passes.
