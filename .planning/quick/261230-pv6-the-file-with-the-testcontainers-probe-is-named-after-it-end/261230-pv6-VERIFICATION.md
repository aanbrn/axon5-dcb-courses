---
phase: quick-261230-pv6
verified: 2026-12-30T13:41:53Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - .claude/CLAUDE.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/STRUCTURE.md
  - .planning/quick/261230-pv6-the-file-with-the-testcontainers-probe-is-named-after-it-end/261230-pv6-PLAN.md
  - .planning/quick/261230-pv6-the-file-with-the-testcontainers-probe-is-named-after-it-end/261230-pv6-SUMMARY.md
  - .planning/todos/completed/2026-12-20-rename-doctor-kt-to-testcontainersprobe-kt.md
  - scripts/governance/test-check-pr.sh
  - tooling/doctor/build.gradle.kts
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
covered_digest: "v4:sha256:8a030891284bedbfd15f9d6835d8cd73c0d611c64f1616792abdbd829896023b"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-pv6: Verification Report

**Goal:** the file with the Testcontainers probe is named after it, `TestcontainersProbe.kt`, and nothing live names the
old file or its main class.
**Verified:** 2026-12-30T13:41:53Z, lane HEAD 8d1a4c1d, change `164a562e..d14cfe00`
**Status:** passed, with two warnings from the review questions of ADR-0029 on text that the change did not touch
**Re-verification:** of the later changes to the covered files only, see the sections below; the rest was verified at
09a4af7b

## Merge of `main` at 6f6b4752

- In the covered files the merge changed one line, in `.planning/codebase/STRUCTURE.md`: "composite action" became
  "composite actions". It does not touch the probe or its names.
- `git grep -i` for `Doctor.kt` and `DoctorKt` on 6f6b4752, history records left out: no hit.
- The Gradle run, the governance test and the `claude-md` step were not repeated: the merge changed none of their
  covered inputs.

## Commit 8d1a4c1d

- In the covered files it changed only `.claude/CLAUDE.md`: two working rules and the generated description of the
  `ship-pull-request` skill. None names the probe.
- `scripts/lint.sh claude-md` on 8d1a4c1d: 7 sections equal what `generate-claude-md` writes. `git grep -i` for
  `Doctor.kt` and `DoctorKt`, history records left out: no hit.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `./gradlew doctor` still runs the probe, which prints its `ok  testcontainers:` line and exits 0 | VERIFIED | `:doctor:doctor :doctor:check` exit 0; `:doctor:testcontainersProbe` executed and printed `ok  testcontainers: unix:///var/run/docker.sock, server 29.10.0, ryuk enabled` |
| 2 | The probe is in `TestcontainersProbe.kt`, its main class is `TestcontainersProbeKt`, the source is unchanged | VERIFIED | Blob 504e83c7 equals `164a562e:.../Doctor.kt`; git shows a 100% rename; the java command line of the task ends with `io.github.aanbrn.courses.doctor.TestcontainersProbeKt`; the only class in `build/classes` is `TestcontainersProbeKt.class` |
| 3 | `:doctor:check` and both architecture suites pass, Qodana reports no problem | VERIFIED | Both `architectureTest` tasks and `spotlessCheck`: BUILD SUCCESSFUL (the two suites FROM-CACHE). Qodana was not run again: its 0 problems on 43e2aee2 are taken as reported, and `git diff --stat 43e2aee2 HEAD` is empty for `tooling`, `backend`, `build-logic`, `platform`, `gradle`, the root build files, `qodana.yaml`, `.qodana` and `config` |
| 4 | The governance test proves that the probe file is governed under its new name | VERIFIED | `scripts/governance/test-check-pr.sh`: 172 passed, 0 failed, with the boundary case on `TestcontainersProbe.kt` |
| 5 | Map documents and `.claude/CLAUDE.md` name the new file, and the generated sections equal their sources | VERIFIED | Diff read; `scripts/lint.sh claude-md`: 7 sections equal what `generate-claude-md` writes (GSD 1.25.0) |
| 6 | `Doctor.kt` and `DoctorKt` are named only by history | VERIFIED | `git grep` over all tracked files finds them only in `.planning/phases`, `quick`, `notes`, `todos/completed` and `STATE.md:171`; no hit in code, build, scripts, `docs/`, ADRs, map, `.claude/`, governed paths or `.qodana/` |

**Score:** 6/6

### Required Artifacts and Key Links

`verify.artifacts`: 3/3 passed. `verify.key-links`: 2/2 verified.

Wiring that names no file, so the rename cannot break it: `governance/governed-paths.txt:274` covers `tooling/doctor/**`,
`qodana.yaml` names only `tooling/doctor/build`, and `.qodana/entry-points.xml` lists annotations only.

### Behavioral Spot-Checks

| Behavior | Command | Result |
|----------|---------|--------|
| Probe runs under the new main class | `mise x -- ./gradlew :doctor:doctor :doctor:check --console=plain --no-watch-fs --info` | exit 0 |
| Architecture suites and formatting | `mise x -- ./gradlew :code-rules:architectureTest :architecture-rules:architectureTest spotlessCheck --console=plain --no-watch-fs` | exit 0 |
| Governed path under the new name | `scripts/governance/test-check-pr.sh` | 172 passed, 0 failed |
| Generated sections | `mise x -- scripts/lint.sh claude-md` | 1 passed |

### Requirements Coverage

TOOL-03 (a `doctor` command verifies the environment, Testcontainers connectivity included): SATISFIED, truth 1.

### Debt markers

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` in the changed files or added lines.

## Review questions of ADR-0029, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
|----------|-----------|-------------|---------|--------|---------|
| `TestcontainersProbe.kt` | yes | no (W1) | no (W2) | yes | yes |
| `tooling/doctor/build.gradle.kts` | yes | yes | yes | yes | yes |
| `test-check-pr.sh` (changed line, header and boundary block read) | yes | yes | yes | yes | yes |
| Closed todo (record) | yes | yes | yes | yes | yes |
| Four map documents (changed sections read) | yes | not judged whole | not judged whole | yes | yes |
| `.claude/CLAUDE.md` (generated) | owned by its sources, equal to them | | | | |

Question 5: the change adds no file and moves none between places. The probe stays in its directory, and the todo moved
from `pending/` to `completed/`, where closed todos stand.

## Findings

Neither warning was introduced by this change (the source is byte for byte the old one). They matter because the PLAN
states that the other four answers of ADR-0029 "were yes and stay", and for questions 2 and 3 that does not hold.

| # | Severity | Place | Finding |
|---|----------|-------|---------|
| W1 | Warning | `TestcontainersProbe.kt:49-51`, `:39` | The colima fix values (`tc.host=unix:///var/run/docker.sock`, `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`) are also written in `scripts/doctor.sh:363-365` and `docs/tooling.md:487-499`. The `ok`/`fail`/`fix:` line shape is implemented again beside `report()` at `scripts/doctor.sh:55-61`. No pending todo covers this; the retelling todo of 2026-12-30 covers only decisions that an ADR owns |
| W2 | Warning | `TestcontainersProbe.kt:16` | The KDoc points to `scripts/doctor.sh` as owner of the line format, while `scripts/doctor.sh:929-936` uses the probe through `./gradlew doctor` (and names the check at `:335-336`). Both directions are uses, which ADR-0029 reads as a rule in the wrong artifact |
| I1 | Info | `TestcontainersProbe.kt:25-26` | Two comments give the same reason for the suppression |
| I2 | Info | `.planning/STATE.md:171` | The pending row links a todo file that no longer exists; it is the orchestrator's |

## Human Verification Required

None.

## Not checked

- Qodana (not run again, see truth 3).
- The whole lint of this HEAD, which another process runs; only the `claude-md` step and the one governance test ran here.
- `scripts/doctor.sh`, which the Solution of the todo lists: it reads `.env`. The probe ran through `./gradlew doctor`.
- The four map documents and `test-check-pr.sh` line by line for questions 2 and 3.
- The probe's failure path: the source is unchanged and no Docker outage was simulated.
- GitHub: no calls, so neither the CI job Doctor nor the `governance-approved` label.

---

_Verified: 2026-12-30T13:41:53Z_
_Verifier: Claude (gsd-verifier)_
