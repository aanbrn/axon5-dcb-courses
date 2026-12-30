---
created: 2026-12-30T14:15:00.000Z
title: Give the colima settings of Testcontainers one owner
area: tooling
severity: minor
files:
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
  - scripts/doctor.sh
  - docs/tooling.md
---

## Problem

Three places tell a colima user how to make Testcontainers find the engine:

- the failure message of the probe (`TestcontainersProbe.kt`, `describeFailure`);
- the `testcontainers-config` check of `scripts/doctor.sh`;
- the container engine part of `docs/tooling.md`, which also holds the reasons.

They already differ: the script gives a value for `DOCKER_HOST`, the probe only names the variable, and only the page
names `TESTCONTAINERS_HOST_OVERRIDE` and `--network-address`. A change of the setup has to reach all three, and nothing
notices when one is left behind (ADR-0029, question 2).

The probe also depends on the script that runs it: its KDoc points to `scripts/doctor.sh` for the format of a line, and
the script starts the probe through `./gradlew doctor` (question 3).

Found by the verifier of quick task 261230-pv6. It is older than that task.

## Solution

End state: one place owns the colima settings of Testcontainers. The other two name it or say only what they found, and
a developer whose probe fails still gets a fix that works from the terminal, without a search. The KDoc of the probe
describes its output by itself.

Decide first which place it is. ADR-0034 owns what `doctor` diagnoses, and the page explains the setup to people. Do it
after the trim of `docs/tooling.md`, which may move that part of the page. Proof: `./gradlew :doctor:check`,
`bash scripts/test-doctor.sh`, `mise x -- scripts/lint.sh` and Qodana.
