---
phase: quick-261231-rat
plan: 01
subsystem: tooling
tags: [doctor, colima, upstream-records, shell-tests]

requires:
  - phase: quick-261231-iik
    provides: the colima settings of Testcontainers, which `./gradlew doctor` prints
provides:
  - "`scripts/doctor.sh` without the check of colima's DNS servers and without its advice"
  - "UP-0011 closed as `workaround-removed`, with the cause and the reason against the advice"
  - "Live texts that ask nobody to set or replace DNS servers"
affects: [doctor, docs/tooling.md, ADR-0008, ADR-0034]

estimate:
  tokens: 20000
actuals:
  tokens: 10372
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - docs/upstream/0011-colima-aaaa-dns.md
    - docs/upstream/0012-docker-containerd-platform-export.md
    - docs/adr/0008-container-images-with-buildpacks.md
    - docs/adr/0034-doctor-diagnoses-the-environment.md
    - docs/tooling.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
    - .planning/spikes/CONVENTIONS.md
    - .planning/spikes/MANIFEST.md
    - .github/workflows/ci.yml

key-decisions:
  - "UP-0011 takes the status workaround-removed: the check is gone from the code and both removal criteria hold"
  - "Recognising colima through DOCKER_HOST stays, because the docker check needs it for its text and its fix"

patterns-established: []

requirements-completed: [TOOL-03, UPS-01, UPS-02]

coverage:
  - id: D1
    description: "On colima, doctor prints no `colima` check and no advice about DNS servers"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh, with the plan's two greps"
        status: pass
    human_judgment: false
  - id: D2
    description: "Doctor still says that it reached colima, through the context and through DOCKER_HOST on any socket of colima, and still prints `colima start` for a stopped one"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "bash scripts/test-doctor.sh (433 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "UP-0011 is closed as `workaround-removed`, says that colima had no defect, and no marker of it is left"
    requirement: UPS-02
    verification:
      - kind: other
        ref: "./gradlew checkUpstreamRecords"
        status: pass
      - kind: other
        ref: "git grep -c 'no defect of colima' -- docs/upstream/0011-colima-aaaa-dns.md"
        status: pass
    human_judgment: false
  - id: D4
    description: "The tooling page, the ADRs, the skill, the spike conventions and the spike manifest ask nobody to set or replace DNS servers"
    verification:
      - kind: other
        ref: "the three git grep gates of Task 2"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-12-31
status: complete
commits: 2
plan_head_before: 425405a711b2a4c5c3e6197090a4ae0f2274d4e1
plan_head_after: 7c068e01a99dfbc8b7810d05e598ff46a20b4bd0
---

# Quick Task 261231-rat: The end of the DNS advice for colima

**`scripts/doctor.sh` no longer checks the DNS servers of colima or advises to set them, and UP-0011 is closed as a
temporary local problem and no defect of colima.**

## Performance

- **Duration:** 19 min
- **Started:** 2026-12-31T13:04:27Z
- **Completed:** 2026-12-31T13:23Z
- **Tasks:** 2
- **Files modified:** 11

## Accomplishments

- The `colima` check, its awk program and its `UPSTREAM` marker are gone from doctor. The doctor suite went from 448
  (as the plan measured it) to 433 assertions.
- Doctor still recognises colima, now also on the socket of a profile `work` in the loop of `DOCKER_HOST` cases.
- UP-0011 has the status `workaround-removed`, and the other live texts follow it.

## Task Commits

1. **Task 1: doctor neither checks nor advises DNS servers, and UP-0011 is closed** - `14e669c2` (fix)
2. **Task 2: every live text follows, and the gates pass** - `7c068e01` (docs)

All eleven files have the hashes of the plan's table.

## Verification

| Command | Result | Ran on |
| ------- | ------ | ------ |
| `bash scripts/test-doctor.sh` | `433 passed, 0 failed` | the content of `14e669c2`, before and after the commit |
| `mise x -- ./gradlew --no-watch-fs checkUpstreamRecords spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | the content of `14e669c2`, before the commit |
| `mise x -- ./gradlew --no-watch-fs checkUpstreamRecords --console=plain` | `BUILD SUCCESSFUL` | `14e669c2` |
| `out=$(DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh \|\| true); grep -q '^ok  docker: colima reachable' <<<"$out" && ! grep -qE '^(ok\|warn\|fail\|skip)  colima:' <<<"$out"` | exit 0 | `14e669c2`, before and after the commit |
| `mise x -- scripts/lint.sh shellcheck editorconfig typos vale` | 4 steps passed | `14e669c2`, before and after the commit |
| `mise x -- ./gradlew --no-watch-fs checkAdrs checkUpstreamRecords checkToolingInventory architectureTest spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | the content of `7c068e01`, before the commit |
| `rc=0; git grep -nE 'DNS\|--dns\|network\.dns\|UP-0011' -- scripts/doctor.sh docs/tooling.md .claude/skills .github .planning/spikes/CONVENTIONS.md \|\| rc=$?; test "$rc" -eq 1` | exit 0, no line | the content of `7c068e01`, before the commit |
| `rc=0; git grep -nE 'colima. check\|colima DNS workaround\|<resolver>\|Platform token, colima\|colima and image-store\|tc\.host\|network\.dns' -- docs/adr/0008-container-images-with-buildpacks.md docs/adr/0034-doctor-diagnoses-the-environment.md .github/workflows/ci.yml .planning/spikes/CONVENTIONS.md .planning/spikes/MANIFEST.md \|\| rc=$?; test "$rc" -eq 1` | exit 0, no line | the content of `7c068e01`, before the commit |
| `rc=0; git grep -n 'network\.dns' -- docs/upstream/0012-docker-containerd-platform-export.md \|\| rc=$?; test "$rc" -eq 1` | exit 0, no line | the content of `7c068e01`, before the commit |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed, 0 failed | `7c068e01` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step passed, 0 failed | `7c068e01` |

No Qodana run: no Kotlin or Gradle file changed.

## Governed files

`scripts/doctor.sh` and `.github/workflows/ci.yml`, both changed with the Edit tool only. No edit was refused. The pull
request needs the label `governance-approved`.

## Decisions Made

None beyond the plan.

## Deviations from Plan

None in the changed texts. The plan's last verify command, the whole lint, ran as two halves side by side, as the
dispatch asked. Task 1 also ran `spotlessCheck`, as `verify-before-commit` requires for every change.

## Issues Encountered

- One line outside the patches still names the removed check: the section How to verify removal of
  `docs/upstream/0012-docker-containerd-platform-export.md` says to relax the `image-store` and `colima` checks of
  `scripts/doctor.sh`. It is a step of a closed record that was carried out on 2026-11-24. It was left as it is.
- In the executor worktree doctor reports `fail  gsd`, because the worktree has no GSD installation. The gates of the
  plan do not depend on it.

## Next Phase Readiness

Ready for the orchestrator. `.planning/STATE.md` and `ROADMAP.md` were not touched.

## Self-Check: PASSED

All eleven files exist, and `14e669c2` and `7c068e01` are ancestors of HEAD.
