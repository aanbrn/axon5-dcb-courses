---
phase: quick-261226-q85
verified: 2026-12-26T15:07:13Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".github/workflows/ci.yml"
  - ".planning/quick/261226-q85-make-checkupstreamrecords-the-one-owner-/261226-q85-PLAN.md"
  - ".planning/quick/261226-q85-make-checkupstreamrecords-the-one-owner-/261226-q85-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/ExportUpstreamRecordsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/RemindUpstreamRemovalFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordFixture.kt"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ExportUpstreamRecords.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RemindUpstreamRemoval.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt"
  - "docs/adr/0013-upstream-records-and-workaround-markers.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
  - "docs/adr/0040-workflow-hardening-rules.md"
  - "docs/tooling.md"
  - "docs/upstream/0030-renovate-digest-stability-check-pending.md"
  - "governance/governed-paths.txt"
  - "scripts/doctor.sh"
  - "scripts/test-doctor.sh"
  - "scripts/upstream/changed-dependencies.sh"
  - "scripts/upstream/test-changed-dependencies.sh"
covered_digest: "v4:sha256:55044c031a3410c5c79c91f60b15f2b92a614184a114a717b843bcde93095989"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261226-q85: One owner of the upstream marker rule, Verification Report

**Goal:** the rule that says what an UPSTREAM marker is, and the reader of the front matter of the upstream records, each
exist once, and the two reminders that depend on them still reach the developer.
**Verified:** 2026-12-26T15:07:13Z on `842fb351` (task commits `e32bc3ba..85561579`, three fix commits `3a7b6307`,
`7f907ffb` and `af62309a`, the merges of pull requests #333 and #334, and the recording commit `842fb351`,
with the uncommitted correction of the summary)
**Status:** passed
**Re-verification:** Yes, the fifth one, after the correction of the summary that closes finding 10

The goal is achieved and no finding is open.

Since the first report, comments, the text of three ADRs, one todo and the mise minimum version (`mise.toml`, from
`main`) changed; no code line of the task did. `af62309a` changes one sentence of ADR-0031, and `checkAdrs` passes on
it. On `216f0bf6` this verification ran `test-changed-dependencies.sh` (116 passed, 0 failed) and `checkAdrs
checkUpstreamRecords` (passed, the three reminders printed). The functional tests, the probes in throwaway clones and the
lint run below date from `59a3276e` and `3a7b6307` and were not repeated. Lint and Qodana were not run here since
`216f0bf6`. `842fb351` adds `STATE.md`, the summary and this report only. In `STATE.md` the pending-todo line of this
task is gone and the task has its row, whose link resolves.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The marker rule and the front matter rule each exist once, in build-logic; `scripts/doctor.sh` holds no marker pattern and reads no record; `changed-dependencies.sh` parses no Markdown and names no status | VERIFIED | `MarkerRules` in `UpstreamRecordCheck.kt` and `UpstreamRecordRules` are the only readers. `check_upstream_removal`, `front_matter_value`, `removal_criteria`, `workaround_markers` and `MARKER_PATHSPECS` are gone from the doctor. The advisory selects by `product` with `jq`. A search of `scripts`, `.github`, `tooling` and `backend/architecture-rules` found no other reader |
| 2 | Every run of `checkUpstreamRecords` names each record that is fixed upstream while its workaround remains, also when the check is up to date; other records are not named | VERIFIED | Second run in the lane: `:checkUpstreamRecords UP-TO-DATE`, `:remindUpstreamRemoval` printed UP-0018, UP-0021 and UP-0026. UP-0019 and UP-0024 (`fixed-upstream`, `workaround: false`) were not named. `RemindUpstreamRemovalFunctionalTest`, 2 of 2 passed |
| 3 | A planted fixed-upstream record with a marker is reported | VERIFIED | In a throwaway clone, planted UP-0099 with a marker was named by the reminder and listed by the advisory (24 records) |
| 4 | A changed front matter key, status or marker format fails loudly and empties neither reminder | VERIFIED | Seven planted breakages (renamed key, renamed status, marker without colon, all markers of the three records in another spelling, renamed Removal criteria heading, record moved out of the input, unreadable record): the check failed each time, and the advisory exited 1 with a 0-byte summary and no line about affected records |
| 5 | The advisory names the same records with the same removal criteria as before | VERIFIED | Old script (`e32bc3ba`) and new script on base `eff94c57`: summaries byte-identical (`cmp`), 23 records, 23 identical warning lines |
| 6 | A failed git command, a failed Gradle run, an empty export and an export without one of its six values fail the advisory, which reports no result | VERIFIED | `test-changed-dependencies.sh` under `/bin/bash` 3.2: 116 passed, 0 failed. The same test on the old script: 43 passed, 73 failed, among them all 17 failed-read cases with exit 0. System `jq` 1.7.1 also exits 5 on an empty export |
| 7 | The advisory job holds no secret, no permission beyond `contents: read`, and never writes the Gradle cache | VERIFIED | `ci.yml`: `permissions: contents: read`, no `secrets.` reference in the job, `cache-read-only: true`. Lint (actionlint, zizmor) passed 18 of 18 steps; `zizmor --persona=pedantic` reports no finding. See the note on the runner below |
| 8 | Every living text names the present place of the two reminders, and the todo is completed with its outcome | VERIFIED | ADR-0013, ADR-0031, `docs/tooling.md` and UP-0030 match the code. The todo lies in `.planning/todos/completed` with `status: completed` and an Outcome section. The only other hit for the old step is the leak term of a dated trial in `docs/agent-skills-survey.md` |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

**Note on the CI job.** Whether the `upstream-records` job works on a real runner cannot be proven locally. The plan
accepts the executor's cold local run as its stand-in, and it is treated as such here; it was not repeated, and it ran on
`0e42af17`, before the reminder task existed. This verification ran the script on `59a3276e` with `env -i`, `JAVA_HOME`
and `PATH=/usr/bin:/bin` (no mise) in a fresh clone, with a warm Gradle home, and it exited 0. This pull request changes
no version, so its own advisory job does not reach Gradle.

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `RemindUpstreamRemoval.kt` | Prints the reminder in every run | VERIFIED | Wired by `dependsOn` and `finalizedBy` in `courses.governance` |
| `ExportUpstreamRecords.kt` | Unsettled records as JSON | VERIFIED | 36 records exported from the lane |
| `RemindUpstreamRemovalFunctionalTest.kt` | Planted fixed-upstream record | VERIFIED | Runs only `checkUpstreamRecords`, so it fails without the finalizer |
| `ExportUpstreamRecordsFunctionalTest.kt` | Exact JSON, left-out statuses, changed format | VERIFIED | 3 of 3 passed |
| `scripts/upstream/test-changed-dependencies.sh` | Failed reads | VERIFIED | 116 cases |
| Completed todo | `status: completed` | VERIFIED | Outcome section present |

The `documents` paths above are under `build-logic/src/{main,functionalTest}/kotlin/io/github/aanbrn/courses/buildlogic/`.

### Key Link Verification

| From | To | Via | Status |
|------|----|-----|--------|
| `courses.governance.gradle.kts` | `RemindUpstreamRemoval` | `checkUpstreamRecords { finalizedBy(remindUpstreamRemoval) }` | WIRED |
| `changed-dependencies.sh` | `ExportUpstreamRecords` | `./gradlew exportUpstreamRecords`, `build/reports/governance/upstream-records.json` | WIRED |
| `ci.yml` job `upstream-records` | `changed-dependencies.sh` | `scripts/ci/retry-on-rate-limit.sh` | WIRED |

### Data-Flow Trace (Level 4)

| Artifact | Source | Produces Real Data | Status |
|----------|--------|--------------------|--------|
| Reminder | `docs/upstream/*.md` through `UpstreamRecordRules.readAll` | Yes, three real records | FLOWING |
| Advisory summary | The export of the same reader | Yes, 23 records for `eff94c57` | FLOWING |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Upstream functional tests | `./gradlew :build-logic:functionalTest --tests '*Upstream*'` | 35 tests (30, 3, 2), 0 failures | PASS |
| Advisory shell test (on `216f0bf6`) | `/bin/bash scripts/upstream/test-changed-dependencies.sh` | 116 passed | PASS |
| Record checks (on `216f0bf6`) | `./gradlew checkAdrs checkUpstreamRecords` | Build successful, three reminders | PASS |
| Doctor shell test | `/bin/bash scripts/test-doctor.sh` | 428 passed | PASS |
| Lint (on `59a3276e`) | `mise x -- scripts/lint.sh` | 18 steps, 18 passed | PASS |
| Record text in the Gradle log (on `3a7b6307`) | `./gradlew checkUpstreamRecords` in a throwaway clone with planted records | Front matter text stays behind a path; a file name with a newline starts its own log line, which the header now allows for Gradle output | PASS |

Qodana: the summary reports 0 problems on `3a7b6307`. The shared results directory of `scripts/qodana.sh` holds a
report with 0 results, written at 22:00:47 (+07) after that commit, but it names no revision, so this is consistent with
the claim and does not prove it. Since `3a7b6307` the only changed lines of the script are comments, and the one other
non-document change is the mise minimum version from `main`.

Not run here, as instructed: Qodana (the orchestrator runs it) and `./gradlew build` (CI repeats it). The new functional
tests were not re-run on the old code; there the two tasks they start do not exist.

### Probe Execution

No `probe-*.sh` is declared by this task.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| UPS-01 | SATISFIED | One reader of the records; the export depends on the check |
| UPS-02 | SATISFIED | One marker rule; the check still fails on a missing or surplus marker |
| UPS-04 | SATISFIED | The advisory reports the same records and now fails on a failed read |

### ADR-0029 Review Questions

Asked about each whole artifact. Q1 one purpose, Q2 one owner, Q3 links only to owners, Q4 name states the purpose.

| Artifact | Answer | Note |
|----------|--------|------|
| `ExportUpstreamRecords.kt`, `RemindUpstreamRemoval.kt` | Q2 no | Finding 5, kept |
| `UpstreamRecordRules.kt`, `MarkdownOutline.kt`, `NumberedRecordRules.kt`, `UpstreamRecordFixture.kt`, the three test classes | yes to all | |
| `courses.governance.gradle.kts` | yes to all | Finding 4 resolved |
| `changed-dependencies.sh` | yes to all | Finding 2a resolved |
| `test-changed-dependencies.sh`, `test-doctor.sh` | Q2 no, older than this task | Assertion helpers and fixtures of the shell tests, held by the pending todo on one isolation harness |
| `scripts/doctor.sh` | Q2 no, older than this task | Copies inside the script, held by the pending todo "Reduce scripts/doctor.sh" |
| `ci.yml` | Q2 no | Finding 6, kept |
| `governed-paths.txt` | Q2 and Q3 no, older than this task | Consumer list, held by the pending todo on ADR-0041 |
| `docs/tooling.md` | Q1 no, older than this task | Held by the pending todo "Trim docs/tooling.md" |
| ADR-0013, ADR-0016, ADR-0031, ADR-0040, UP-0030 | yes to all | |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or placeholder line was added by the task.

#### Findings of the earlier reports

| # | Finding | Resolution |
|---|---------|--------------------------|
| 1 | The doctor todo still named the removed skill tracking check and had stale line numbers | Resolved in `3a7b6307`. All line references were checked against `doctor.sh`, `lint.sh`, `github-settings.sh` and `qodana.sh`, and the counts hold |
| 2a | The header of `changed-dependencies.sh` promised more about the job log than holds | Resolved in `7f907ffb`. The promise now covers what the script writes, and the header says that Gradle output reaches the log unchanged and why that is accepted: the build runs code of the change, and the job has no secret and no write permission, which `ci.yml` confirms. No `::stop-commands::` block was added, by choice: a change that could plant such a line can also run code in the build and edit the script. The log-text rule of ADR-0040 does not say how it treats the output of a build that a script starts; this report reads it as not covering that output, as for every other Gradle step |
| 2b | ADR-0040 said all Gradle jobs of `ci.yml` receive the cache encryption key | Resolved. The three sentences except the advisory job |
| 3 | ADR-0016 set the advisory job apart from the "required" jobs | Resolved in `3a7b6307` |
| 4 | The header of `courses.governance.gradle.kts` called every task a check | Resolved in `3a7b6307` |
| 5 | The annotated `records` input stands in four task classes | Accepted as info. It is kept as a choice for simplicity; the earlier reason, that Gradle requires it, is dropped |
| 6 | Repeated setup steps in `ci.yml` | Accepted as info. The pending todo on composite actions records the sixth `setup-gradle` block |
| 7 | ADR-0040 named the jobs "that build and test", which left out `doctor` | Resolved in `7f907ffb`: "the Gradle jobs of `ci.yml` other than the advisory job" |
| 8 | A line of ADR-0016 had 122 columns | Resolved in `7f907ffb`, the line is wrapped |
| 9 | A sentence of ADR-0031 said without limit that record text is escaped | Resolved in `af62309a`: "In what the script writes, record text is escaped" |
| 10 | "After the merge back" of the summary said that all findings were fixed and placed stale names and line numbers in the comments | Resolved in the first sentence of that section, uncommitted at the time of this report |

#### Open

None.

Not counted, older than this task: "the Gradle jobs of `ci.yml` other than the advisory job" in ADR-0040 also takes in
`qodana`, which runs Gradle in its container and passes no cache encryption key. The five jobs that pass it are those
with a `setup-gradle` step other than the advisory job.

### Human Verification Required

None.

### Gaps Summary

No gaps and no open finding.

---

_Verified: 2026-12-26T15:07:13Z_
_Verifier: Claude (gsd-verifier)_
