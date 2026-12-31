---
created: 2026-12-30T14:15:00.000Z
title: Give the colima settings of Testcontainers one owner
area: tooling
severity: minor
files:
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
  - scripts/doctor.sh
  - docs/tooling.md
completed: 2026-12-31
status: completed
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

## Outcome

Closed in quick task 261231-iik on 2026-12-31.

- The probe owns the settings, because its message is the only text that a developer sees in every way of starting the
  check: `scripts/doctor.sh`, `./gradlew doctor` and `./gradlew :doctor:testcontainersProbe`. The tooling page names the
  command, and the `testcontainers-config` check of the script says only what is set. The KDoc of the probe describes its
  output by itself.
- The settings were wrong, which this todo did not know. `tc.host=unix:///var/run/docker.sock` works only where a link
  leads from that path to the socket of colima, and colima does not create one. Without the link the setting changes
  nothing, and with a link that something else created Testcontainers needs no setting. The probe now prints the two
  variables that work without a link. `--network-address` and `TESTCONTAINERS_HOST_OVERRIDE` are not needed.
- The printed variables had no effect in the next run, because Gradle reused the environment of the first one. UP-0040
  records the defect of Gradle, and the probe and the container suites work around it.
- With `DOCKER_HOST` set, `scripts/doctor.sh` took colima for another engine and skipped its DNS check. It now
  recognises colima by its socket, and says that it reached the engine through `DOCKER_HOST`.
- The tooling page no longer retells UP-0011 and UP-0012.
