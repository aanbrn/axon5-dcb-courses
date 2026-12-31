---
phase: quick-261231-rat
verified: 2026-12-31T13:33:14Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md"
  - ".github/workflows/ci.yml"
  - ".planning/quick/261231-rat-the-repository-no-longer-checks-or-advis/261231-rat-PLAN.md"
  - ".planning/quick/261231-rat-the-repository-no-longer-checks-or-advis/261231-rat-SUMMARY.md"
  - ".planning/spikes/CONVENTIONS.md"
  - ".planning/spikes/MANIFEST.md"
  - "docs/adr/0008-container-images-with-buildpacks.md"
  - "docs/adr/0034-doctor-diagnoses-the-environment.md"
  - "docs/tooling.md"
  - "docs/upstream/0011-colima-aaaa-dns.md"
  - "docs/upstream/0012-docker-containerd-platform-export.md"
  - "scripts/doctor.sh"
  - "scripts/test-doctor.sh"
covered_digest: "v4:sha256:d16e651117b3fd9e51a82b106d82a0362f2403d0d002c8851ab298f481f9946d"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261231-rat: verification report

**Goal:** the repository no longer checks the DNS servers of colima and never advises anybody to set or replace them.
UP-0011 is closed as no defect of colima in a way that ADR-0013 allows. `scripts/doctor.sh` still recognises colima
through the context and through `DOCKER_HOST`. The live spike texts name no wrong `tc.host` setting.

**Status:** passed. No blocker and no item for a person. Three warnings below; one comes from this task.

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | On colima doctor prints no `colima` check and no DNS advice | VERIFIED | `check_colima`, its awk program and the marker are gone; nothing in `scripts/doctor.sh` reads `colima.yaml`. A real run prints no `colima` line |
| 2 | Doctor still says that it reached colima, and prints `colima start` for a stopped one | VERIFIED | Real run: `ok  docker: colima reachable through context colima`. Tests: the three sockets `default/`, direct and `work/` give the same line; `docker stopped` and `DOCKER_HOST of a stopped colima` print `colima start`; another socket gives `engine` |
| 3 | No live text asks anybody to set or replace DNS servers | VERIFIED | Repository-wide search (DNS, `--dns`, `network.dns`, `dnsHosts`, resolvers, UP-0011) finds only the new texts, finished records and a made-up id in a test. See "What still names the old advice" |
| 4 | The spike conventions name `./gradlew doctor`, and no `tc.host` setting | VERIFIED | `CONVENTIONS.md` line 25. `TestcontainersProbe` prints the command it names. No `tc.host` setting left in the spike texts |
| 5 | Conventions and manifest accept the containerd store from 29.9.0 on | VERIFIED | Both say it and cite UP-0012; same threshold as ADR-0008 and `doctor.sh` |
| 6 | UP-0011 is `workaround-removed` and says colima had no defect | VERIFIED | Title and Symptom say it. ADR-0013 defines the status as "the workaround is gone from the code and the Removal criteria are met"; both hold. All required sections, Prior reports included |
| 7 | `checkUpstreamRecords` passes, no UP-0011 marker left | VERIFIED | `checkUpstreamRecords checkAdrs`: BUILD SUCCESSFUL (both tasks from the build cache, so keyed on the current inputs) |

**Who decided:** UP-0011, ADR-0008 and ADR-0034 each say that the agent proposed and the author approved. UP-0011 also
says that the author confirmed the cause on 2026-12-31. The repository cannot prove that; the plan states it, and
`02-27-SUMMARY.md` records the same view of the author from 2026-11-25.

**History behind the record:** the searches of 2026-11-23 and 2026-11-25 match `02-17-SUMMARY.md` and
`02-27-SUMMARY.md`; the timings match the table of the deleted issue draft; the symptom matches spike 005.

## Commands run

| Command | Result |
|---------|--------|
| `bash scripts/test-doctor.sh` | 433 passed, 0 failed |
| the three searches of the plan | no line |
| `./gradlew --no-watch-fs checkUpstreamRecords checkAdrs` | BUILD SUCCESSFUL |
| `DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh` | 13 ok, 1 warn, 1 fail (`gsd`, known in the lane), 1 skip |
| `verify.artifacts`, `verify.key-links` on the plan | 3/3 and 2/2 |
| `git hash-object` of the eleven files | equal to the table of the plan |
| debt markers in the changed files; DNS addresses and home paths in the commit messages | none |

The whole lint and Qodana were not run here, as the task says.

## Requirements

| Requirement | Status | Evidence |
|-------------|--------|----------|
| TOOL-03 | SATISFIED | Doctor still checks tools, Docker and Testcontainers and prints fixes |
| UPS-01, UPS-02 | SATISFIED | The record is complete and `checkUpstreamRecords` passes |

## Findings

No blocker.

| # | Severity | Finding |
|---|----------|---------|
| W1 | Warning, from this task | ADR-0029 question 2. The threshold 29.9.0 is now also written in `.planning/spikes/CONVENTIONS.md` line 27 and `MANIFEST.md` line 15, two more copies. `CONVENTIONS.md` line 25 also repeats the Testcontainers sentence of `docs/tooling.md`. Citing ADR-0008 (section Local prerequisites) without the number would do, as the spike skill does |
| W2 | Warning, older than this task | `.planning/spikes/CONVENTIONS.md`, a changed file, has two false values: Axon Server `2026.1.8` (line 10; the catalog has `2026.2.0`) and `java-uuid-generator` `5.2.0` (line 24; the catalog has `5.2.1`). New spikes are told to follow them |
| W3 | Warning, older than this task | The lists of checks in ADR-0034 (Entry point and `--ci` mode) and in the comment of the `doctor` job in `ci.yml` are incomplete copies of `doctor.sh`: they leave out the Codex CLI and git, and ADR-0034 also the project capabilities and plugins. `docs/tooling.md` has them all. No pending todo names this |
| I1 | Info | UP-0012, How to verify removal, still says to relax the `colima` check. **Judged acceptable:** it is the procedure carried out on 2026-11-24, its Result follows, it gives no DNS advice, and the Workaround section of the same record says that the check was removed. The same sentence already named markers that were gone before this task. No change needed |
| I2 | Info | The file name `0011-colima-aaaa-dns.md` still reads like a DNS defect of colima. The title corrects it, and the plan keeps the name for the links of the planning history |
| I3 | Info | UP-0011 says "seen once and never again". The machine of the spike got explicit DNS servers right after, so the silence there proves little; the support is the run of 2026-11-25 and the confirmation of the author |
| I4 | Info, older than this task | The comment of `make_env` in `scripts/test-doctor.sh` says "an empty fake HOME", while `make_local_state` then fills it |

## What still names the old advice

All of these are records of finished work, which the task leaves alone:

- the README of spike 005, which holds the command with the servers of that day;
- `.planning/spikes/WRAP-UP-SUMMARY.md` line 32;
- the verdict cell of spike 005 in the table of `.planning/spikes/MANIFEST.md` ("colima DNS + classic image store").
  GSD reads this file before a new spike, but the cell reports a past verdict, and the requirements above it no longer
  ask for DNS servers.

## Review questions of ADR-0029

Asked about each whole changed artifact.

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
|----------|-----------|-------------|---------|--------|---------|
| `scripts/doctor.sh` | yes | yes for the change; the 29.9.0 constant is also in prose (older) | yes | yes | yes |
| `scripts/test-doctor.sh` | yes | yes | yes | yes, the new section heading fits its cases | yes |
| `docs/upstream/0011-colima-aaaa-dns.md` | yes | yes, owns the cause and the reason | yes | yes, see I2 | yes |
| `docs/upstream/0012-docker-containerd-platform-export.md` | yes | yes | yes | yes | yes, see I1 |
| `docs/adr/0008-container-images-with-buildpacks.md` | yes | yes, one sentence and a citation | yes | yes | yes |
| `docs/adr/0034-doctor-diagnoses-the-environment.md` | yes | no, W3 (older) | yes | yes | yes |
| `docs/tooling.md` | yes | no, W3: the list of checks has copies (older) | yes | yes | yes |
| `references/container-images.md` | yes | yes, apart from the build snippet that it declares second to ADR-0008 (older) | yes | yes | yes |
| `.planning/spikes/CONVENTIONS.md` | yes | no, W1 and W2 | yes | yes | yes |
| `.planning/spikes/MANIFEST.md` | yes | no, W1 | yes | yes | yes |
| `.github/workflows/ci.yml` | yes | no, W3 (older) | yes | yes | yes |

**Question 5, what the change adds or moves:**

- The `work` socket moved from a case of its own into the loop of `DOCKER_HOST` cases. Both stood in the same section,
  run by the same suite; the loop already holds the two sockets of the profile `default` with the same assertions.
- UP-0011 gets the section Prior reports, where ADR-0013 puts the search. Its text comes from the deleted issue draft.
- The dated notes of ADR-0008 and ADR-0034 stand in More Information, where ADR-0034 and ADR-0013 keep such notes.
- The two added clauses in the spike texts stand beside the statement they limit.

**Written lines for new code:** none are due. The task adds no class, no field that holds state and no helper.

---

_Verified: 2026-12-31T13:33:14Z_
_Verifier: Claude (gsd-verifier)_
