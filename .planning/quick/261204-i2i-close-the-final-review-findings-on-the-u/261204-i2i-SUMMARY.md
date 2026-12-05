---
phase: quick-261204-i2i
plan: 01
subsystem: upstream-records
tags: [upstream, UP-0004, jmh, temurin-25, pull-request-draft]
requires:
  - phase: quick-261202-vo2
    provides: synced head c3ecd4a9cb on upstream main 1f080bdd91 and the vo2 helper scripts
  - phase: quick-261202-r60
    provides: the JMH harness and the cost-measurement method
provides:
  - JDK 25 measurement without axon-kotlin (base 1f080bdd91 against head c3ecd4a9cb), every verdict same
  - body text that names that configuration in the no-difference list, in its own measurement paragraph
  - dated Final review paragraph and five-row table in the UP-0004 record
affects: [UP-0004, final review of the changed text, step 7 of ADR-0013]
tech-stack:
  added: []
  patterns: [r60 JMH method on Temurin 25 without the Kotlin module classes]
key-files:
  created: []
  modified: [docs/upstream/0004-tag-resolver-value-classes.md]
key-decisions:
  - "D-01 measured JDK 25 without axon-kotlin with the unchanged r60 method (author)"
  - "D-02 OUTCOME same: the no-difference clause names every payload on JDK 21 and JDK 25 without axon-kotlin"
  - "D-03 measurement sentences in their own paragraph, body now 17 paragraphs (author)"
  - "D-06 Kotlin 2.4.21 from ~/.m2 compiled the harness; the Kotlin 2.5.0 compile of the vo2 re-check is disclosed in the record (author approved)"
requirements-completed: [UPS-01, UPS-03]
duration: about 50 min
completed: 2026-12-04
status: complete
commits: 1
plan_head_before: 9a4a7f34a779c0d67140d65ec31a75cff5cb4bde
plan_head_after: 80d99a1e33fc867114db0d6c88df720fe54552a1
actuals:
  tokens: 1200
  tasks: 2
  commits: 1
---

# Phase quick-261204-i2i Plan 01: Close the final review findings on the UP-0004 pull request draft Summary

JDK 25 without `axon-kotlin` measured with the r60 JMH method on the synced state: all five payloads show no significant difference, so the body's no-difference list now names the configuration, the measurement sentences stand in their own paragraph, and the record logs the review, the measurement table and the Kotlin 2.5.0 disclosure.

## Result

- Task 1 (tracer): state observed, both sides built, harness compiled, tags checked, eight rounds run, summary and outcome written. No repository commit (all output is outside the repository). `OUTCOME same`.
- Task 2: body and record edited, one commit `80d99a1` touching only `docs/upstream/0004-tag-resolver-value-classes.md`.

## Task 1 observations

- State before and after: `git ls-remote upstream refs/heads/main` = `1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0` both times (`cap/ls-upstream.txt`, `cap/ls-upstream-end.txt`); local `upstream/main` the same; branch head `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, seven commits equal to vo2's `shas-s.txt`, the 17 files of `changed-files.txt`; `W`, `X` and the main checkout clean; origin has no `enhancement/5328/*` head; the six non-branch refs, seven worktrees, review6-todo and changed-files checksums as at planning.
- Builds on Temurin 21: `clean package` of `extensions/kotlin/kotlin -am` in `X` (detached at base) and `W`, both `exit 0` (`build-base.log`, `build-head.log`); each `cp.txt` has 0 `~/.m2` Axon entries and 6 entries inside its worktree.
- Harness: `R/probe-r60/jmh/kt` and `java` copied unchanged; compiled with the Kotlin 2.4.21 compiler jars from `~/.m2` (`K2JVMCompiler`, `-jvm-target 21 -no-stdlib -no-reflect`); `diff -r R/probe-r60/jmh/out P/jmh/out` is empty, so the harness is byte-identical to the cost measurement's.
- vo2 harness comparison (`harness-vo2.txt`): the re-check harness `probe-vo2/jmh/out` differs from r60's in `META-INF/main.kotlin_module` and four Kotlin classes (`CourseId`, `KotlinPropertyEvent`, `KotlinValueClassEvent`, `PayloadsKt`); `javap -c -p` of all four is equal once constant-pool indexes are removed; `mv=[2,4,0]` in r60, `[2,5,0]` in vo2; `RESULT code-equal`. `kotlinc` on PATH is 2.5.0 (Homebrew, 2026-12-03 09:34).
- Tag checks on Temurin 25.0.5.1: `check-25-base-noext.log` and `check-25-sync-noext.log` print the same five PAYLOAD lines as the JDK 21 ones (all `courseId=c-1`; the Kotlin property, Java getter and Java record read through `MethodAccessedProperty`, the Kotlin value class and Java field `PROPERTY NONE`).
- Rounds (`rounds.log`, 13:43 to 13:53, background script, completion notification as the wait): r1 base, sync; r2 sync, base; r3 base, sync; r4 sync, base; all `exit 0`. Load average between 2.46 and 4.98.

Whole `jmh-summary-n25.txt`:

```
JVM 25 25.0.5.1+2-LTS
LOAD 25 min=2.46 max=4.98
SUM 25 base-noext KOTLIN_PROPERTY mean=87.5 ci99=4.2 min=85.6 max=88.8 n=4 alloc=720.0
SUM 25 base-noext KOTLIN_VALUE_CLASS mean=88.1 ci99=1.8 min=87.4 max=88.9 n=4 alloc=744.0
SUM 25 base-noext JAVA_FIELD mean=88.7 ci99=8.3 min=84.5 max=90.7 n=4 alloc=720.0
SUM 25 base-noext JAVA_GETTER mean=86.8 ci99=6.4 min=84.8 max=89.7 n=4 alloc=704.0
SUM 25 base-noext JAVA_RECORD mean=138.6 ci99=73.8 min=125.0 max=176.5 n=4 alloc=968.0
SUM 25 sync-noext KOTLIN_PROPERTY mean=89.7 ci99=4.7 min=88.7 max=92.0 n=4 alloc=752.0
SUM 25 sync-noext KOTLIN_VALUE_CLASS mean=86.7 ci99=5.0 min=84.2 max=87.9 n=4 alloc=736.0
SUM 25 sync-noext JAVA_FIELD mean=88.0 ci99=10.0 min=83.4 max=90.9 n=4 alloc=736.0
SUM 25 sync-noext JAVA_GETTER mean=86.9 ci99=5.2 min=85.7 max=89.5 n=4 alloc=696.0
SUM 25 sync-noext JAVA_RECORD mean=171.8 ci99=6.2 min=169.8 max=174.8 n=4 alloc=992.0
DIFF 25 noext KOTLIN_PROPERTY head-minus-base=2.2 ci99=4.4 ratio=1.03 verdict=same
DIFF 25 noext KOTLIN_VALUE_CLASS head-minus-base=-1.4 ci99=5.3 ratio=0.98 verdict=same
DIFF 25 noext JAVA_FIELD head-minus-base=-0.6 ci99=9.0 ratio=0.99 verdict=same
DIFF 25 noext JAVA_GETTER head-minus-base=0.1 ci99=5.7 ratio=1.00 verdict=same
DIFF 25 noext JAVA_RECORD head-minus-base=33.2 ci99=74.1 ratio=1.24 verdict=same
REGRESSION 25 NONE
```

Outcome: `OUTCOME same` (`cap/outcome.txt`). The Java record interval is wide (33.2 +/- 74.1 ns, base runs 125.0 to 176.5 ns) and contains 0; the record says so in one sentence, without a cause, and the body's statement stays "no significant difference", which is what the summary supports.

The Task 1 verify (`verify-task1.sh`, the plan's block verbatim) exited 0 before Task 2 and again after the commit.

## Body measurement paragraph

Before (it continued the "What changes" paragraph, ending):

> ... Java fields without an accessor and Java records on JDK 21, every payload on JDK 21 without `axon-kotlin`, and every payload on JDK 25 with `axon-kotlin` showed no significant difference.

After (own paragraph, 17 body paragraphs): "... Java fields without an accessor and Java records on JDK 21, every payload on JDK 25 with `axon-kotlin`, and every payload on JDK 21 and JDK 25 without `axon-kotlin` showed no significant difference." Everything else in the body is byte-identical (gate: every other paragraph equal to the record before).

## Record

`Final review on 2026-12-04:` paragraph after the Final sync paragraph (the review's minor finding and nit, the not-adopted gist suggestion and why, the author's two decisions, upstream main and branch head before and after, the measurement and its method, the verdicts and the body change, the source of the other numbers, the Kotlin 2.5.0 disclosure, and that a fresh final review of the changed text follows, step 7 only after the author approves), one introducing sentence and a five-row table (JDK 25, without the extension, all `same`). `updated:` was already `2026-12-04`. Target note, everything from `Progress on 2026-12-02:` to the Final sync paragraph, Publication note, Title and `REVIEW-BRIEF.md` (blob `d945076f`) are unchanged.

## Verification

- `bash verify-task1.sh` (the plan's Task 1 verify): exit 0, before Task 2 and after the commit.
- `bash verify-task2.sh` (the plan's Task 2 verify, including `vale --no-global --config .vale.ini` 0 errors 0 warnings, `typos --isolated`, `editorconfig-checker`, `./gradlew checkUpstreamRecords spotlessCheck --console=plain` BUILD SUCCESSFUL): exit 0, on the working tree content that was then committed unchanged.
- `mise x -- ./gradlew spotlessApply --console=plain`: BUILD SUCCESSFUL before the verify.
- Commit hook (lefthook): format, gitleaks, reuse, typos and vale passed.
- Qodana, `:koverVerify` and module checks do not apply: no Kotlin, Gradle or architecture-rule document changed.
- `git show --name-only HEAD` lists only `docs/upstream/0004-tag-resolver-value-classes.md`. Commit `80d99a1e33fc867114db0d6c88df720fe54552a1`.

## Decisions for the author

- D-01 (author): the missing configuration was measured with the unchanged r60 method.
- D-02: outcome `same`, so the body's no-difference list gained JDK 25 without `axon-kotlin`; no numbers were added to the body.
- D-03 (author): the "Measured with JMH" sentences are their own paragraph; the body has 17 paragraphs.
- D-04: the record logs the review as one dated paragraph and table, nothing earlier was edited.
- D-05: upstream main and the branch head were observed before and after; nothing moved.
- D-06 (author approved): the harness was compiled with Kotlin 2.4.21 from `~/.m2`, giving class files byte-identical to r60's; the vo2 re-check's Kotlin 2.5.0 compile is disclosed in the record with the bytecode comparison as evidence.

## Deviations from Plan

None. The plan was executed as written. One note: the Task 1 verify and Task 2 verify blocks were saved to `/private/tmp/claude-501/s/966244388832/scratchpad/i2i/` and run from there, as the plan says.

## Stub tracking and threats

No stubs. No new network, auth or file-access surface; no GitHub write, no push, no fetch, no `gh` call. Git writes were limited to `git -C scratch-wt checkout --detach 1f080bdd91` and the one commit in this repository.

## Flag for the orchestrator

A fresh final review of the changed text (ADR-0013 step 6) follows this task; step 7 only after the author approves the final diff and text. The branch `NB` and the author's other work are untouched; `X` stays detached at `1f080bdd91`.

## Self-Check: PASSED

- Evidence files under `/Users/afanasyev/.cache/af-5328/evidence/i2i/` exist (`jmh-summary-n25.txt`, `cap/outcome.txt`, `harness-vo2.txt`, `rounds.log`, `check-25-*.log`, `build-*.log`, `jmh-compile.log`, eight `jmh-n25-25-*` logs and JSON).
- Commit `80d99a1` is an ancestor of HEAD.
