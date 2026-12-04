---
phase: quick-261204-jph
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - /Users/afanasyev/.cache/af-5328/scratch-wt
  - /Users/afanasyev/.cache/af-5328/wt
  - /Users/afanasyev/.cache/af-5328/probe-jph/
  - /Users/afanasyev/.cache/af-5328/evidence/jph/
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 160000
  raw_tokens: 160000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Before measuring, upstream main read with ls-remote (no fetch) is 1f080bdd91 and the branch head is c3ecd4a9cb with the same seven commits and 17 files, and again before the re-measurement and at the end; any move stops the plan (per D-08)"
    - "The 72 recorded Java record forks of the cost measurement and the final review are classified per fork into a fast and a slow mode at the pre-registered 155 ns boundary, reproducing the planning census: JDK 25 base 10 fast of 12, head 0 of 12; JDK 21 base 6 of 24, head 1 of 24; no fork between 145.1 and 164.9 ns (per D-02)"
    - "The cause of the base's two modes and of the head's missing fast mode is diagnosed on Temurin 25 from JIT inlining logs of single forks, an escape-analysis-off experiment and an experiment with the JVM flag of the separating inlining decision (or annotated async-profiler stacks), and recorded in cap/diagnosis.txt; an unexplained cause stops the plan with a report (per D-03)"
    - "Whether the extra cost is avoidable in the branch code is decided by a trial of the accessor-once candidate (and at most one more) as a shadow class outside every worktree: a trial faster than the head at 99% stops the plan with a written proposal for the author, the branch unchanged (per D-04)"
    - "Only when the cost is inherent: the Java record is re-measured with and without axon-kotlin, 20 interleaved single-fork rounds per side on JDK 25 and 12 on JDK 21, and the summary gives per-mode numbers with 99% intervals and the fast-mode share with its 99% interval, reproducible from the JSON (per D-05, D-06)"
    - "Only when the cost is inherent: the body takes the Java record out of the no-difference sentence and states its two tagged members, the per-mode numbers and the diagnosed cause; the record gets a dated Java record measurement paragraph with its table; every other body paragraph, the dated log and the brief are unchanged (per D-07)"
    - "Nothing is published and the author's other work is untouched: no push, no GitHub write, no fetch, no git write in the clone, no Maven install"
  artifacts:
    - path: "/Users/afanasyev/.cache/af-5328/evidence/jph/census.txt"
      provides: "Per-fork mode census of the recorded Java record forks"
      contains: "GAP fastmax=145.1 slowmin=164.9"
    - path: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/jit-diff.txt"
      provides: "Inlining decisions that separate the fast and slow forks of base and head"
      contains: "PAIR "
    - path: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/diagnosis.txt"
      provides: "The diagnosed cause of the two modes and of the head's cost"
      contains: "CAUSE explained"
    - path: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/decision.txt"
      provides: "Avoidable or inherent, from the trial"
      contains: "DECISION "
    - path: "docs/upstream/0004-tag-resolver-value-classes.md"
      provides: "Truthful Java record statement in the body and the dated measurement paragraph (inherent outcome only)"
      contains: "Java record measurement on "
  key_links:
    - from: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/jit-diff.txt"
      to: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/diagnosis.txt"
      via: "the separating inlining decision names the JVM flag of the confirming experiment"
    - from: "/Users/afanasyev/.cache/af-5328/evidence/jph/jph-summary-tr.txt"
      to: "/Users/afanasyev/.cache/af-5328/evidence/jph/cap/decision.txt"
      via: "DIFF trial-minus-sync verdict=faster makes the cost avoidable and stops the plan"
    - from: "/Users/afanasyev/.cache/af-5328/evidence/jph/jph-summary-rm.txt"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "BODY, MDIFF and ROW lines are the strings the Task 3 gates require in the body and the table"
---

<!-- planner-discipline-allow: noise -->
<!-- planner-discipline-allow: and Java records on JDK 21 -->
<!-- planner-discipline-allow: -XX: -->
<!-- planner-discipline-allow: 1f080bdd91 -->
<!-- planner-discipline-allow: c3ecd4a9cb -->
<!-- planner-discipline-allow: 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 -->
<!-- planner-discipline-allow: c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec -->
<!-- planner-discipline-allow: UP-0004 -->
<!-- planner-discipline-allow: ADR-0013 -->
<!-- planner-discipline-allow: docs/upstream -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: axon5-dcb -->
<!-- planner-discipline-allow: 261204 -->
<!-- planner-discipline-allow: /Users/ -->
<!-- planner-discipline-allow: .cache/ -->
<!-- planner-discipline-allow: KotlinTagResolver -->
<!-- planner-discipline-allow: Generated with -->
<!-- planner-discipline-allow: claude.com -->
<!-- planner-discipline-allow: Co-authored-by -->
<!-- planner-discipline-allow: Mateusz -->
<!-- planner-discipline-allow: nakodach -->
<!-- planner-discipline-allow: aanbrn -->
<!-- planner-discipline-allow: @ -->
<!-- planner-discipline-allow: /.m2/repository/org/axonframework/ -->
<!-- planner-discipline-allow: i2i -->

<objective>
Find out why a Java record payload resolves at a stable ~171 ns on the UP-0004 branch on Temurin 25 while the base is
bimodal, decide whether the extra cost is avoidable in the branch code, and then either stop with a proposal for the
author or re-measure the record with tight 99% intervals and state the truth, with numbers and cause, in the
unpublished pull request draft for AxonIQ/AxonFramework#5328 in `docs/upstream/0004-tag-resolver-value-classes.md`.

Why: the body says that Java records on JDK 25 show "no significant difference". The final-review measurement
(base `1f080bdd91` against head `c3ecd4a9cb`, without `axon-kotlin`) and the second cost measurement back that formally,
but only because their base intervals are wide (138.6 +/- 73.8 ns, 141.0 +/- 77.5 ns), while the first cost measurement
found the head significantly slower (+44.5 +/- 6.0 ns). Author decision of 2026-12-04: investigate and re-measure rather
than only reword.

Planning finding (per-fork values of the recorded runs, read at planning; Task 1 F reproduces it): every Java record
fork sits in one of two modes, chosen once per fork (the ten iterations of a fork agree within a few ns), and no fork lies
between 145.1 and 164.9 ns. On JDK 25 the base is fast (124.8 to 133.1 ns) in 10 of 12 forks and slow (176.5, 180.4 ns)
in 2; the head is slow in all 12 (168.8 to 174.8 ns), below both slow base forks. On JDK 21 the base is fast (131.2 to
145.1 ns) in 6 of 24 forks and the head in 1 of 24 (138.8 ns), the rest slow (164.9 to 197.7 ns). So the head's ~171 ns
is the base's slow mode: the +44.5 ns of the first cost measurement is the base in the fast mode in all four of its forks
and the head in none, not a fixed per-call cost of the second accessor call. Also, the record payload
`record JavaRecordEvent(@EventTag String courseId)` has two tagged members, because `@EventTag` targets `FIELD` and
`METHOD` but not `RECORD_COMPONENT`, so Java copies the component annotation to the field and to the accessor; the
branch reads the field through the accessor (`MethodAccessedProperty`) and invokes the tagged accessor, two accessor
calls where the base did `Field.get` plus one call. The body's "a payload with one tagged member" is therefore not true
of the record.

Decisions (D-01 is the author's; the rest are the planner's, recorded for the author):

- D-01 Investigate and re-measure (author, 2026-12-04), in the order of the dispatch: cause, avoidability, then either
  a proposal and a stop or the re-measurement and the text.
- D-02 Modes. A fork is `fast` when its mean (mean of its 10 measured iterations) is below 155.0 ns, else `slow`. The
  boundary is pre-registered from the 72 recorded forks (largest fast 145.1, smallest slow 164.9). A summary whose fast
  maximum and slow minimum are less than 10 ns apart (`GAP ... bad`) stops the plan: the two-mode statement would not be
  supported.
- D-03 Diagnosis on Temurin 25 with the Kotlin extension (the configuration of the significant result; the record's read
  path is the same without it, as the tag checks show). Tools available on this macOS arm64 machine: HotSpot
  `-XX:+PrintCompilation -XX:+PrintInlining` (diagnostic, product build), `-XX:-DoEscapeAnalysis`, the product inlining
  flags, `-prof gc`, and async-profiler 4.6 at `/opt/homebrew/opt/async-profiler/lib/libasyncProfiler.dylib`
  (`ann` marks inlined frames). `-prof perfasm` needs Linux perf and `-prof dtraceasm` needs root and hsdis; neither is
  available and neither is used. The cause counts as explained only with a separating inlining decision confirmed by a
  flag experiment, or by a decision with no product flag, or by annotated stacks; otherwise the plan stops.
- D-04 Avoidability by trial, never by editing the branch. Candidate A (the dispatch's example): the accessor is called
  once, by dropping a tagged field from the tagged members when its reader would invoke exactly the method of another
  tagged member with the same identifier name and the same keys, so that member already yields every tag the field
  would. Candidate B, only when the diagnosis names a frame the branch added (`AnnotationBasedTagResolver`'s readers,
  `ValueReader`, `MethodAccessedProperty.getValue` reached from a field): the smallest shape change of that frame that the
  separating decision suggests. Each candidate is a patched copy of the head's `AnnotationBasedTagResolver.java` compiled
  into `P/trial/<c>/out` and put before the head's classes on the classpath. A candidate faster than the head at 99%
  (Welch, as the cost measurement) makes the cost avoidable: the plan writes `L/proposal.txt` and stops; the author
  decides, and a later task changes the branch, re-measures and updates the text.
- D-05 Re-measurement (inherent only): the Java record alone (`-p payload=JAVA_RECORD`), four configurations per JDK
  (`base-ext`, `sync-ext`, `base-noext`, `sync-noext`), 20 interleaved single-fork rounds on JDK 25 and 12 on JDK 21,
  with the r60 settings otherwise unchanged. JDK 21 is included because the recorded JDK 21 forks show the same two
  modes, so its "no significant difference" for records rests on the same mixture; the diagnosis is made on JDK 25 only,
  and the text scopes the cause to JDK 25.
- D-06 Statistics (`jph_summary.py`, stdlib only): per configuration the mean of all forks with a 99% Student t
  interval; per mode the count, the share with a 99% Clopper-Pearson interval, and the mean with a 99% t interval
  (k >= 2); Welch 99% differences head minus base overall and per mode; t quantiles to 30 degrees of freedom, then 40, 60
  and 120, using the largest tabulated value not above the degrees of freedom (conservative). Pooling of the two
  extension configurations per JDK only when, for base and for head and each mode with at least two forks in both,
  ext minus noext is `same`.
- D-07 Text (inherent only). Body: the exact replacement of the no-difference sentence below (records leave it), then
  record sentences carrying every BODY string of the summary verbatim, the MDIFF strings that are not `same`, the two
  tagged members and the cause terms of `cap/diagnosis.txt`; the benchmark sentence stays last; 17 paragraphs. Record: a
  dated `Java record measurement on <date>:` paragraph after the final-review table and before `Publication note:`, an
  introducing sentence and an eight-row table from the ROW lines. The dated log, the Target note, the Title and
  `REVIEW-BRIEF.md` stay unchanged.
- D-08 Mutable state and long runs. Upstream main is read with `git ls-remote` (no fetch) and the branch head with
  `rev-parse` before Task 1 measures, again before the re-measurement, and at the end; a move stops the plan. Every run
  longer than the 10-minute tool limit goes through one background script launched with the Bash tool's
  `run_in_background`, whose completion notification is the wait (`.claude/skills/verify-touched-modules/SKILL.md`
  section 4); no polling loop.

Tasks: Task 1 (tracer) diagnoses the cause end to end; Task 2 tries the candidates and either stops with a proposal or
re-measures; Task 3 (inherent only) writes the body and record text and commits. After this plan: a fresh final review
of the changed text (ADR-0013 step 6), then the author's approval before step 7; neither is part of it.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/quick/261204-i2i-close-the-final-review-findings-on-the-u/261204-i2i-SUMMARY.md

Read on demand: `.planning/quick/261204-i2i-close-the-final-review-findings-on-the-u/261204-i2i-PLAN.md` Task 1 A to C
(state captures, script copies, builds) and its Task 2 verify (the body hygiene gates reused here);
`.planning/quick/261202-r60-measure-the-tag-resolution-cost-of-the-u/261202-r60-SUMMARY.md` lines 152-166 (r60's record
diagnosis); `docs/upstream/0004-tag-resolver-value-classes.md` lines 575-618 (Final review paragraph, its table,
Publication note, Title) and 664-671 (the "Measured with JMH" paragraph); `.claude/skills/verify-touched-modules/SKILL.md`
section 4. Skills loaded at planning (`axoniq-app-dev`, `gradle-best-practices`, `spike-findings-axon5-dcb-courses`):
none adds a rule; the upstream build is Maven, the harness is plain `java`, `javac` and JMH, and this repository's
Gradle build serves only `spotlessApply`, `spotlessCheck` and `checkUpstreamRecords`.

Names (absolute, outside this repository):

- Clone `C` = `/Users/afanasyev/Development/AxonFramework`. Work root `R` = `/Users/afanasyev/.cache/af-5328`. Worktrees
  `W` = `R/wt` (branch `NB` = `enhancement/5328/event-tag-property-access`), `X` = `R/scratch-wt` (detached at `UM`
  since the final review), `Q` = `R/qodana-wt` (not touched). New: `L` = `R/evidence/jph`, `K` = `L/cap`, `P` =
  `R/probe-jph` (`jmh/out`, `jmh/tmp`, `trial/<c>/src`, `trial/<c>/out`), `SC` =
  `/private/tmp/claude-501/s/966244388832/scratchpad/jph`. Read only: `LI` = `R/evidence/i2i`, `LV` = `R/evidence/vo2`,
  `L60` = `R/evidence/r60`, `R/probe-r60`, `R/probe-i2i`, and `SI` = `/private/tmp/claude-501/s/966244388832/scratchpad/i2i`
  (the i2i scripts `mvnlog.sh`, `jmh-check.sh`, `jmh-run.sh`, `jmh_summary.py`).
- `UM` = `1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0`, `NS` = `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, `CF` =
  `R/evidence/changed-files.txt`, `KM` = `extensions/kotlin/kotlin`, `SRC` =
  `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java`.
- `J21` = `/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home`, `J25` = the `temurin-25.jdk` sibling
  (25.0.5.1+2-LTS), `MR` = `/Users/afanasyev/.m2/repository`, `AP` =
  `/opt/homebrew/opt/async-profiler/lib/libasyncProfiler.dylib`.

Evidence conventions (as r60, vo2, i2i): every log under `L` starts with `HEAD=<what it ran on>`, then
`UPSTREAM=<content of K/upstream.txt>`, then the command line and output, and ends with `exit <status>`; JMH runs add
`LOAD before`/`LOAD after` (line 3 and the line before `exit`), and their command line is line 4. A capture is the exact
stdout of one command (`--output=<file>` where git supports it, otherwise saved verbatim with the Write tool; an empty
file for empty output). Every Python script runs as `python3 -I <script>`, stdlib only, and prints to stdout only.

Sandbox (observed in r60, vo2, i2i): one git command per call, `git -C <absolute path>`, with no `&&`, `;`, pipe,
redirect, loop, `cd`, `$(...)` or environment prefix around it. `for-each-ref` needs the quoted form
`'--format=%(objectname) %(refname)'`. The Edit tool refuses paths outside this repository's worktree: write files
outside it with the Write tool. BSD `awk` has no `\+`; BSD `grep` has no `-P`. Every automated verify below is git-free
bash: save it to a file in `SC` and run it with `bash <file>` from the checkout root. A refused command or write: stop and
report `blocked`; never work around it.

Hard limits:

- No GitHub write and no `gh` call. Network git commands only `git -C C ls-remote upstream refs/heads/main` and
  `git -C C ls-remote --heads origin 'refs/heads/enhancement/5328/*'`. No `fetch`, no push.
- No git write in the clone at all (`X` is already detached at `UM`). Never edit a file under `W`, `X` or `Q`; builds
  write only ignored `target/` directories; trial sources and classes live only under `P/trial`. Never touch the main
  working tree of `C`, other branches, the backup ref, `/Users/afanasyev/.cache/af-5350/*`,
  `/Users/afanasyev/.cache/af-qodana/wt`, `R/review6-todo.md`, `R/review/` or an earlier round's directory.
- Never run the Maven `install` goal. One Maven build, compile, check or JMH run at a time; builds, compiles and checks
  in the foreground (timeout up to 600000 ms); JMH runs only through the background scripts named below.
- No change to a protocol to make a run pass. A failed run is fixed at its root cause and its whole script is rerun
  after deleting that script's outputs; runs of two attempts are never combined.
- Commit in this repository (Task 3 only): `docs(quick-261204-jph): <summary>`, after
  `mise x -- ./gradlew spotlessApply --console=plain`; the message ends with the session's attribution trailer.

Facts observed at planning, 2026-12-04 14:20 +07 (mutable; the tasks re-observe what they need):

- `git ls-remote upstream refs/heads/main` = `UM`. Worktrees (7): main tree on
  `enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f5f742b6885d33d85fa000256b25927`; `W` on `NB` at
  `NS`; `X` detached at `UM`; `Q` detached at `NS`; `/Users/afanasyev/.cache/af-5350/wt` (branch
  `enhancement/5350/nullable-execution-exception-cause`) and `/Users/afanasyev/.cache/af-5350/qodana-wt` at
  `ca8f376338ea105b87e474f09fc7f23d32d50396`; `/Users/afanasyev/.cache/af-qodana/wt` detached at `02a61bbd5f`. The six
  refs other than `NB` have SHA-1 `e60080f66f917ef16950f18df4e0d4a68bb41a4e`; `R/review6-todo.md`
  `3c967e5fb986997db13cd5ead6b362e1524486d1`; `CF` `e1da92907ae3642c983db2f3dcc630f1c126e6ce`; `LI/cap/shas-s.txt`
  equals `LV/cap/shas-s.txt`. `L`, `P` and `SC` are absent.
- Harness: `R/probe-i2i/jmh/out` (28 files) is byte-identical to `R/probe-r60/jmh/out` (`diff -r` empty), so it is copied,
  not recompiled. `TagResolutionBenchmark` has `@Param payload` over five kinds; `-p payload=JAVA_RECORD` selects the
  record. JMH jars (SHA-1): jmh-core 1.37 `896f27e49105b35ea1964319c83d12082e7a79ef`, jopt-simple 5.0.4
  `4fdac2fbe92dfad86aa6e9301736f6b4342a3f5c`, commons-math3 3.6.1 `e4ba98f1d4b3c80ec46392f25e094a6a2e58fcbf`.
- `SI/jmh-run.sh <set> <jdk> <cfg> <round> <head> <tree> <ext|noext> [JMH args...]` runs one fork with
  `-f 1 -wi 5 -w 1s -i 10 -r 1s -bm avgt -tu ns -jvmArgs '-Xms512m -Xmx512m ...' -prof gc` and writes
  `L/jmh-<set>-<jdk>-<cfg>-r<round>.{log,json}`; `SI/jmh-check.sh <jdk> <cfg> <head> <tree> <ext|noext>` runs
  `r60bench.Check` into `L/check-<jdk>-<cfg>.log`. Reference tag checks: `LV/check-25-{base,sync}-ext.log`,
  `LV/check-21-{base,sync}-{ext,noext}.log`, `LI/check-25-{base,sync}-noext.log` (each five PAYLOAD lines; the record line
  `PAYLOAD JAVA_RECORD TAGS courseId=c-1 PROPERTY MethodAccessedProperty`).
- Head diff of `SRC` (`git -C W diff UM HEAD`): tagged fields get a `ValueReader` from `fieldReader(field)`, which reads
  `PropertyAccessStrategy.getProperty(declaringClass, name)` (`property::getValue`) unless no property, a resolution
  failure or a hidden field; tagged methods read `getMemberValue(method, payload)`; `TaggedMember` gained a `reader`.
  `MethodAccessedProperty` keeps its `Method` private. `EventTag` has
  `@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE})`.
- Timings: a single-payload JMH run takes about 20 s; Temurin 25 machine M1 Pro, 10 cores, load average 3.3 at planning.
- This repository: branch `gsd/phase-4-up-0004-pr` at `25fd6bf`, clean; record blob
  `91d84ef010554a71560f61ff02d10f848bf5b161` (748 lines: `updated: "2026-12-04"` line 9, draft heading 199, `Target:`
  201, `Final review on 2026-12-04:` 575-598, its table 603-609, `Publication note:` 611, Title 618,
  `<!-- prettier-ignore -->` 620, fence 621-748, the "Measured with JMH" paragraph 664-671); 17 body paragraphs; `Java
  record measurement on` 0; brief `.planning/quick/261202-egt-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md`
  blob `d945076fadaa6c6232b05bf65907840b5ee8ba24`.
- Detectors: no schema file; no roadmap phase (assumption-delta does not apply).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Diagnose the Java record modes on Temurin 25 end to end</name>
  <files>/Users/afanasyev/.cache/af-5328/scratch-wt (build output), /Users/afanasyev/.cache/af-5328/wt (build output), /Users/afanasyev/.cache/af-5328/probe-jph/, /Users/afanasyev/.cache/af-5328/evidence/jph/</files>
  <precondition>SI holds mvnlog.sh, jmh-check.sh and jmh-run.sh, R/probe-i2i/jmh/out holds 28 files and AP exists; otherwise stop and report blocked.</precondition>
  <reversibility rating="reversible">Ignored build output and new files outside every repository; no git write.</reversibility>
  <action>
A. State before measuring (per D-08). Create `L`, `K`, `SC`, `P/jmh/tmp`. Captures, one git command per call:
`git -C C ls-remote upstream refs/heads/main` into `K/ls-upstream.txt`; `git -C C rev-parse upstream/main` into
`K/upstream.txt`; `git -C W rev-parse HEAD` into `K/head.txt`; `git -C X rev-parse HEAD` into `K/x-head.txt`;
`git -C W log --format=%H --reverse --output=K/shas-s.txt 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0..HEAD`;
`git -C W diff --name-only --output=K/u-names.txt 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 HEAD`; `git -C W status
--porcelain` into `K/w-status.txt`; `git -C X status --porcelain` into `K/x-status.txt`. Stop with `blocked: state moved`
when ls-remote or local upstream main is not `UM`, `W` is not at `NS`, `X` is not at `UM`, `K/shas-s.txt` differs from
`LI/cap/shas-s.txt`, the names are not the set of `CF`, or `W` or `X` is not clean.

B. Scripts. Copy `SI/mvnlog.sh`, `SI/jmh-check.sh` and `SI/jmh-run.sh` into `SC` with every `i2i` replaced by `jph`. In
`jmh-check.sh` and `jmh-run.sh` add, right after the `if/else` that sets `cp` and `shown`, lines only (every added line
contains the word `trial`, no existing line changes): for a configuration `trial-<c>-<mode>`, put `R/probe-jph/trial/<c>/out`
right after the harness `out` entry in `cp` and in `shown`. Write `SC/census.py`: reads the `JAVA_RECORD` entries of
`L60/jmh-m1-*.json`, `L60/jmh-m2-*.json` and `LI/jmh-n25-*.json` (name `jmh-<set>-<jdk>-<cfg>-r<k>.json`); prints in
sorted file-name order `FORK <set>-<jdk>-<cfg>-r<k> <mean> <alloc> <fast|slow>` (mean of the 10 iterations, one decimal;
`gc.alloc.rate.norm` rounded to a whole byte; fast below 155.0, per D-02), then `COUNT <jdk> <side> fast=<k> slow=<m>` for
21 base, 21 head, 25 base, 25 head (side `base` for a configuration starting `base-`, else `head`), then
`GAP fastmax=<largest fast mean> slowmin=<smallest slow mean>`. Write `SC/jit_diff.py` (per D-03): for every
`L/jmh-dx-25-<base|sync>-ext-r<k>.log` with its JSON, the fork mode (D-02) puts the fork into group `BF`, `BS` (base) or
`HF`, `HS` (sync); its line set holds every log line matching `^\s*@ \d+\s+(\S+::\S+)\s+\((\d+) bytes\)\s+(.*)$`,
normalised to `<callee> (<n> bytes) <decision>` with runs of spaces squeezed, and every line matching
`^\s*\\-> TypeProfile \(\d+/\d+ counts\) = (\S+)`, normalised to `TypeProfile = <class>`; in both, every `/0x<hex>` of a
hidden class name becomes `/0x*`. It prints `FORKS BF=<n> BS=<n> HF=<n> HS=<n>`, then for the ordered pairs (BF,BS),
(BS,BF), (BF,HS), (HS,BF), (BS,HS), (HS,BS) a line `PAIR <G1> <G2> n=<count>` (or `PAIR <G1> <G2> skipped` when a group
is empty) followed by the sorted lines present in every fork of G1 and in no fork of G2, each indented by two spaces.
Write `SC/dx.sh` (the background driver of G): empties `L/dx-rounds.log`; runs dx rounds 1 to 8 (odd rounds base first,
even rounds sync first), then base-only rounds 9 onward until the base dx forks hold at least one fast and one slow fork
or 24 base forks exist, then ea0 rounds 1 to 4 (odd base first); every run is `bash SC/jmh-run.sh <set> 25 <cfg> <round>
<head> <tree> ext -p payload=JAVA_RECORD -jvmArgsAppend "<flags>"` with `base-ext` on `UM`/`X` and `sync-ext` on
`NS`/`W`, set `dx` with flags `-XX:+UnlockDiagnosticVMOptions -XX:+PrintCompilation -XX:+PrintInlining` and set `ea0`
with `-XX:-DoEscapeAnalysis`; appends `RUN <set> r<round> <cfg> start <HH:MM:SS>` and `RUN <set> r<round> <cfg> exit
<status>`; stops at the first non-zero status and ends with `exit <status>`.

C. Builds. On `J21` with `SC/mvnlog.sh`, in the foreground: in `X` `-B -V -pl extensions/kotlin/kotlin -am clean package
-DskipTests dependency:build-classpath -DincludeScope=compile -Dmdep.outputFile=target/cp.txt` into `L/build-base.log`
(`HEAD=UM`), then the same in `W` into `L/build-head.log` (`HEAD=NS`). Each `KM/target/cp.txt` has no
`/.m2/repository/org/axonframework/` entry and at least five entries inside its worktree.

D. Harness. `cp -R R/probe-i2i/jmh/out P/jmh/out`; `diff -r R/probe-r60/jmh/out P/jmh/out` must be empty.

E. Tag checks. `bash SC/jmh-check.sh 25 base-ext UM X ext` and `bash SC/jmh-check.sh 25 sync-ext NS W ext` (full
SHAs); their PAYLOAD lines equal `LV/check-25-base-ext.log` and `LV/check-25-sync-ext.log`.

F. Census (per D-02). Save the stdout of `python3 -I SC/census.py` as `L/census.txt`. It must hold 72 FORK lines,
`COUNT 21 base fast=6 slow=18`, `COUNT 21 head fast=1 slow=23`, `COUNT 25 base fast=10 slow=2`, `COUNT 25 head fast=0
slow=12` and `GAP fastmax=145.1 slowmin=164.9`; otherwise stop and report (the planning census was wrong).

G. Diagnostic runs. Launch `bash SC/dx.sh` with `run_in_background`; its completion notification is the wait (no wait
or poll loop, no other run meanwhile). `L/dx-rounds.log` must end with `exit 0`; on a failure fix the root cause, delete
every `L/jmh-dx-*`, `L/jmh-ea0-*` and `L/dx-rounds.log` and rerun the script.

H. Inlining diff. Save the stdout of `python3 -I SC/jit_diff.py` as `K/jit-diff.txt`. Read it economically: first the
FORKS and PAIR lines, then only the lines of non-empty pairs whose callee belongs to the resolution chain (`r60bench.`,
`org.axonframework.`, `java.lang.reflect.`, `jdk.internal.reflect.`, `java.lang.invoke.`, `java.util.stream.`,
`java.util.HashMap`, `java.util.HashSet`, `java.util.ImmutableCollections`, `java.util.ArrayList`, `java.util.Objects`).

I. Flag experiments (per D-03). Save `J25/bin/java -XX:+PrintFlagsFinal -version` as `K/flags-default.txt`. From the
separating chain lines of (BS,BF) and (HS,BF), map each failure reason to its product flag, at three times the default
read from `K/flags-default.txt`: `already compiled into a big method` to `InlineSmallCode`; `inlining too deep` to
`MaxInlineLevel`; `hot method too big` to `FreqInlineSize`; `too big` to `MaxInlineSize`; `recursive inlining is too
deep` to `MaxRecursiveInlineLevel`; `out of nodes` or `NodeCountInliningCutoff` to `MaxNodeLimit`; any other reason
(for example `call site not reached`, `size > DesiredMethodLimit`) has no product flag. For at most two flags, write
`SC/fl.sh` (as `dx.sh`: sets `fl1`, `fl2`, four interleaved rounds per side, extra JMH args `-p payload=JAVA_RECORD
-jvmArgsAppend "-XX:<flag>=<value>"`, log `L/fl-rounds.log`) and launch it with `run_in_background`, waiting for its
notification.

J. Fallback (only when no chain line separates BF from BS or from HS, or no flag moved at least three of four head
forks into the fast mode while a mapped flag existed). Write `SC/ap.sh`: set `ap`, one sync fork, and base forks until
one fast and one slow fork exist (at most 12), each with `-p payload=JAVA_RECORD -prof
"async:libPath=AP;output=collapsed;dir=P/prof/<cfg>-r<k>;rawCommand=ann"`; launch with `run_in_background`; compare which
chain frames are inlined (`_[i]`) in the fast fork and compiled separately (`_[j]`) in the slow ones and the head. When
the profiler or JMH rejects `ann` or `rawCommand`, use the equivalent that `AP`'s own help names and record it in
`K/diagnosis.txt`.

K. Diagnosis. Write `K/diagnosis.txt` with exactly these line kinds: `MODES <the four COUNT values of the census and
its GAP>`; `DX 25 base fast=<k> slow=<m> head fast=<k> slow=<m>` and `EA0 25 base fast=... slow=... head fast=...
slow=...` (counts of the dx and ea0 forks); one `FLAG -XX:<flag>=<value> base fast=<k> slow=<m> head fast=<k> slow=<m>`
per flag set, in fl1, fl2 order; `BIMODALITY <one sentence: which decision differs between the base's fast and slow
forks, with the evidence lines>`; `HEAD <one sentence: why the head never reaches the fast mode, and whether the second
accessor call costs anything within the slow mode, from the census>`; `CONFIRMED yes|no-flag|profile`; `CAUSE
explained`; `CAUSE-TERMS <terms joined by ;>` (two to four short ASCII terms naming the mechanism, for example the
callee and the decision, that the body and the record must carry). When none of `yes`, `no-flag`, `profile` holds,
write `CAUSE unexplained` instead, then stop and report `blocked: cause unexplained` with the PAIR counts, the EA0 and
FLAG lines (Tasks 2 and 3 are not run).
  </action>
  <verify>
    <automated>R=/Users/afanasyev/.cache/af-5328 && L=$R/evidence/jph && K=$L/cap && P=$R/probe-jph && LI=$R/evidence/i2i && LV=$R/evidence/vo2 && SI=/private/tmp/claude-501/s/966244388832/scratchpad/i2i && SC=/private/tmp/claude-501/s/966244388832/scratchpad/jph && W=$R/wt && X=$R/scratch-wt && KM=extensions/kotlin/kotlin && MR=/Users/afanasyev/.m2/repository && CF=$R/evidence/changed-files.txt && UM=1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 && NS=c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec && D=$K/diagnosis.txt && k() { awk 'END {print NR}'; } && e() { test -z "$(tr -d '[:space:]' < "$1")"; } && sh1() { shasum < "$1" | cut -c1-40; } && pl() { grep '^PAYLOAD ' "$1"; } && hd() { test "$(sed -n 1p "$L/$1.log")" = "HEAD=$2" && test "$(sed -n 2p "$L/$1.log")" = "UPSTREAM=$UM" && test "$(tail -1 "$L/$1.log")" = 'exit 0'; } && fm() { python3 -I -c 'import json,sys; d=json.load(open(sys.argv[1])); assert len(d) == 1 and d[0]["params"]["payload"] == "JAVA_RECORD"; r=d[0]["primaryMetric"]["rawData"]; assert len(r) == 1 and len(r[0]) == 10; print("%.1f" % (sum(r[0]) / 10))' "$1"; } && cnt() { for j in $L/jmh-$1-25-$2-ext-r*.json; do fm $j; done | awk -v m=$3 '(m == "fast" && $1 < 155) || (m == "slow" && $1 >= 155) {n++} END {print n + 0}'; } && sides() { echo "base fast=$(cnt $1 base fast) slow=$(cnt $1 base slow) head fast=$(cnt $1 sync fast) slow=$(cnt $1 sync slow)"; } && runs() { for j in $L/jmh-$1-25-*-ext-r*.json; do { b=$(basename $j .json); case $b in *-base-*) h=$UM ;; *) h=$NS ;; esac; hd $b $h && sed -n 4p $L/$b.log | grep -q -- '-p payload=JAVA_RECORD' && sed -n 4p $L/$b.log | grep -q -- "$2" && sed -n 4p $L/$b.log | grep -q 'temurin-25[.]jdk' && fm $j > /dev/null; } || return 1; done; } && test "$(k < $K/ls-upstream.txt)" -eq 1 && test "$(awk '{print $1, $2}' $K/ls-upstream.txt)" = "$UM refs/heads/main" && test "$(tr -d '[:space:]' < $K/upstream.txt)" = $UM && test "$(tr -d '[:space:]' < $K/head.txt)" = $NS && test "$(tr -d '[:space:]' < $K/x-head.txt)" = $UM && cmp -s $K/shas-s.txt $LI/cap/shas-s.txt && test "$(LC_ALL=C sort $K/u-names.txt)" = "$(LC_ALL=C sort $CF)" && e $K/w-status.txt && e $K/x-status.txt && for f in mvnlog.sh jmh-check.sh jmh-run.sh; do { test -s $SC/$f && ! grep -q i2i $SC/$f && test -z "$(diff <(sed 's/jph/i2i/g' $SC/$f) $SI/$f | grep -Ev '^[0-9]+(,[0-9]+)?d[0-9]+$' | grep -v '^< .*trial')"; } || exit 1; done && grep -q trial $SC/jmh-run.sh && grep -q trial $SC/jmh-check.sh && for j in org/openjdk/jmh/jmh-core/1.37/jmh-core-1.37.jar:896f27e49105b35ea1964319c83d12082e7a79ef net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar:4fdac2fbe92dfad86aa6e9301736f6b4342a3f5c org/apache/commons/commons-math3/3.6.1/commons-math3-3.6.1.jar:e4ba98f1d4b3c80ec46392f25e094a6a2e58fcbf; do test "$(sh1 $MR/${j%%:*})" = "${j#*:}" || exit 1; done && hd build-base $UM && hd build-head $NS && grep -q ' clean package ' $L/build-base.log && grep -q ' clean package ' $L/build-head.log && for t in $X $W; do { test "$(tr ':' '\n' < $t/$KM/target/cp.txt | awk '/\/\.m2\/repository\/org\/axonframework\//' | k)" -eq 0 && test "$(tr ':' '\n' < $t/$KM/target/cp.txt | awk -v p="$t/" 'index($0, p) == 1 {n++} END {print n + 0}')" -ge 5; } || exit 1; done && test -z "$(diff -r $R/probe-r60/jmh/out $P/jmh/out)" && for pr in base-ext:$UM sync-ext:$NS; do { c=${pr%%:*}; h=${pr#*:}; hd check-25-$c $h && test "$(pl $L/check-25-$c.log | k)" -eq 5 && test -z "$(diff <(pl $L/check-25-$c.log) <(pl $LV/check-25-$c.log))"; } || exit 1; done && test -z "$(diff <(python3 -I $SC/census.py) $L/census.txt)" && test "$(awk '$1 == "FORK"' $L/census.txt | k)" -eq 72 && grep -qx 'COUNT 21 base fast=6 slow=18' $L/census.txt && grep -qx 'COUNT 21 head fast=1 slow=23' $L/census.txt && grep -qx 'COUNT 25 base fast=10 slow=2' $L/census.txt && grep -qx 'COUNT 25 head fast=0 slow=12' $L/census.txt && grep -qx 'GAP fastmax=145.1 slowmin=164.9' $L/census.txt && test "$(tail -1 $L/dx-rounds.log)" = 'exit 0' && nb=$(ls $L/jmh-dx-25-base-ext-r*.json | k) && test "$(ls $L/jmh-dx-25-sync-ext-r*.json | k)" -eq 8 && test $nb -ge 8 && test $nb -le 24 && runs dx '-XX:+PrintInlining' && runs ea0 '-XX:-DoEscapeAnalysis' && test "$(ls $L/jmh-ea0-25-base-ext-r*.json | k)" -eq 4 && test "$(ls $L/jmh-ea0-25-sync-ext-r*.json | k)" -eq 4 && { { test "$(cnt dx base fast)" -ge 1 && test "$(cnt dx base slow)" -ge 1; } || test $nb -eq 24; } && test -z "$(diff <(python3 -I $SC/jit_diff.py) $K/jit-diff.txt)" && test "$(awk '$1 == "FORKS"' $K/jit-diff.txt | k)" -eq 1 && test "$(awk '$1 == "PAIR"' $K/jit-diff.txt | k)" -eq 6 && test -s $K/flags-default.txt && for p in 'MODES ' 'DX ' 'EA0 ' 'BIMODALITY ' 'HEAD ' 'CONFIRMED ' 'CAUSE ' 'CAUSE-TERMS '; do test "$(awk -v p="$p" 'index($0, p) == 1' $D | k)" -eq 1 || exit 1; done && grep -qx 'CAUSE explained' $D && grep -qxE 'CONFIRMED (yes|no-flag|profile)' $D && test "$(awk '$1 == "DX"' $D)" = "DX 25 $(sides dx)" && test "$(awk '$1 == "EA0"' $D)" = "EA0 25 $(sides ea0)" && i=0 && for fl in $(awk '$1 == "FLAG" {print $2}' $D); do i=$((i + 1)); { test "$(ls $L/jmh-fl$i-25-base-ext-r*.json | k)" -eq 4 && test "$(ls $L/jmh-fl$i-25-sync-ext-r*.json | k)" -eq 4 && runs fl$i "$fl" && test "$(awk -v f="$fl" '$1 == "FLAG" && $2 == f' $D)" = "FLAG $fl $(sides fl$i)"; } || exit 1; done && test $i -le 2 && if grep -qx 'CONFIRMED yes' $D; then test "$(awk '$1 == "FLAG" {split($7, a, "="); if (a[2] + 0 >= 3) n++} END {print n + 0}' $D)" -ge 1; fi && if grep -qx 'CONFIRMED profile' $D; then test "$(tail -1 $L/ap-rounds.log)" = 'exit 0'; fi && test -n "$(awk 'index($0, "CAUSE-TERMS ") == 1 {print substr($0, 13)}' $D | tr -d '[:space:];')"  # baselines at planning (L, P, SC absent; every evidence file [HEAD=absent EXPECT==present]): ls-remote and local upstream main UM, W at NS, X at UM, seven commits equal to i2i's, the 17 files, clean W and X (GUARD MUTATION: state moved); copied scripts differ from i2i's only by the path segment and added trial lines [EXPECT==0 other diff lines]; three JMH jar SHA-1s equal to planning; clean package builds with no ~/.m2 Axon jar [EXPECT==0] and >=5 reactor entries; harness byte-identical to r60 (GUARD MUTATION: other code timed); two Temurin 25 tag checks equal to the vo2 ones; census reproducible with 72 FORK lines and the planning counts and gap (GUARD MUTATION: a hand-edited census); dx 8 head forks, 8..24 base forks, ea0 4+4, every run on Temurin 25 with the record filter and its flag on the command line; base dx holds both modes unless 24 forks ran; jit-diff reproducible with one FORKS and six PAIR lines (GUARD MUTATION: a hand-picked diff); diagnosis has one line of each kind, CAUSE explained, a CONFIRMED value backed by a FLAG with head fast >= 3 or by the async run, DX, EA0 and FLAG counts equal to the forks (GUARD MUTATION: counts not from the runs), non-empty CAUSE-TERMS</automated>
  </verify>
  <done>State unchanged at the start; both sides built; harness byte-identical to the cost measurement's; tag checks equal;
the planning census reproduced; dx, ea0 and the flag (or async) runs complete; `K/jit-diff.txt` and `K/diagnosis.txt`
state an explained cause of the base's two modes and of the head's missing fast mode, or the plan stopped with
`blocked: cause unexplained`.</done>
</task>

<task type="auto">
  <name>Task 2: Try the accessor-once candidate, then stop with a proposal or re-measure the record</name>
  <files>/Users/afanasyev/.cache/af-5328/probe-jph/trial/, /Users/afanasyev/.cache/af-5328/evidence/jph/</files>
  <precondition>Task 1's verify passed and K/diagnosis.txt holds CAUSE explained; otherwise do not start.</precondition>
  <reversibility rating="reversible">Patched copies and classes only under P/trial, evidence files only under L; the branch and its worktree are not edited.</reversibility>
  <action>
A. Candidates (per D-04). For candidate `a` (always) and candidate `b` (only when `K/diagnosis.txt` HEAD names a frame
the branch added): copy `W/SRC` to `P/trial/<c>/src/SRC` (`cp`), edit the copy with the Write tool, and save `diff -u
W/SRC P/trial/<c>/src/SRC` as `L/trial-<c>.diff`. Candidate `a` drops, at inspection time in `taggedMembersOf`, a tagged
field whose reader would invoke exactly the method of another tagged member with the same identifier name
(`getMemberIdentifierName`) and the same keys; for the trial it may decide this for record components through
`Class.getRecordComponents()` and `RecordComponent.getAccessor()`, requiring that the accessor is tagged with equal keys,
that the declaring class has no public no-argument non-void `get<Name>()` (which the strategies would prefer), and that
the payload type carries no `kotlin.Metadata` annotation. Compile each with `J21/bin/javac --release 21 -proc:none -cp
"<cp.txt of W's KM>" -d P/trial/<c>/out P/trial/<c>/src/SRC` into `L/trial-<c>-compile.log` (`HEAD=NS`, `UPSTREAM=`,
command, output, `exit <status>`), then `bash SC/jmh-check.sh 25 trial-<c>-ext NS W ext`; its PAYLOAD lines must equal
`LV/check-25-sync-ext.log` (same tags as the head), otherwise the candidate is wrong: fix it, never the check.

B. Trial runs. Write `SC/jph_summary.py <set>` (per D-06): reads `L/jmh-<set>-<jdk>-<cfg>-r<k>.json` and `.log` for
`cfg` in `base-ext`, `sync-ext`, `base-noext`, `sync-noext`, `trial-a-ext`, `trial-b-ext`; one fork per file; fork mean
and mode as D-02; one decimal everywhere (`-0.0` printed `0.0`), `share99` in percent with one decimal. It prints, in
this order: `JVM <jdk> <versions>`; `LOAD <jdk> min=<x.xx> max=<x.xx>`; per JDK and configuration `ALL <jdk> <cfg> n=<n>
mean=<m> ci99=<h> min=<a> max=<b> alloc=<al>`, then `MODE <jdk> <cfg> fast|slow k=<k> n=<n> share99=<lo>-<hi> mean=<m|->
ci99=<h|-> min=<a|-> max=<b|->`; per JDK `GAP <jdk> fastmax=<x|-> slowmin=<y|-> ok|bad` (bad when both exist and differ
by less than 10.0); per JDK and extension mode `DIFF <jdk> <ext|noext> <x>-minus-<y>=<d> ci99=<h> ratio=<r>
verdict=slower|faster|same` for `sync-minus-base` and, when trial configurations exist, `trial-<c>-minus-base` and
`trial-<c>-minus-sync`; when all four base and sync configurations of a JDK exist: `POOL <jdk> yes|no` (D-06), then per
scope (`pooled` when yes, else `ext` and `noext`) and mode with at least two forks per side `MDIFF <jdk> <scope> <mode>
head-minus-base=<d> ci99=<h> verdict=<v>|<abs d> +/- <h> ns <more|less>`, per scope, side (`base`, `head`) and mode with
k >= 1 `BODY <jdk> <side> <mode> <scope>|<mean> +/- <h> ns|<phrase>` (`<mean> ns` when k = 1; phrase `in <k> of <n> runs`,
or `in all <n> runs` when k = n), and per JDK, extension (`with`, `without`) and side `ROW | <jdk> | <with|without> |
<base|head> | <n> | <fast cell> | <slow cell> | <mean> +/- <h> | <alloc> |` (a cell is `<k>`, `<k>: <mean>` or `<k>:
<mean> +/- <h>` by k = 0, 1, >= 2; alloc a whole byte). Write `SC/tr.sh` (as `dx.sh`): set `tr`, eight rounds on JDK 25,
`-p payload=JAVA_RECORD` and no other JMH argument, odd rounds `base-ext sync-ext trial-a-ext [trial-b-ext]`, even rounds
the reverse, log `L/tr-rounds.log`; launch with `run_in_background` and wait for its notification. Save the stdout of
`python3 -I SC/jph_summary.py tr` as `L/jph-summary-tr.txt`.

C. Decision. Write `K/decision.txt`: `DECISION avoidable <c>[,<c>]` (the candidates whose `trial-<c>-minus-sync` verdict
is `faster`, in a, b order) or `DECISION inherent`.

D. Avoidable: write `L/proposal.txt` with the sections, each starting a line, `CAUSE:` (the diagnosis in plain words),
`CANDIDATE:` (what changes and where), `CONDITION:` (when a field is dropped and why the tags stay equal, including any
observable difference such as the member named in a `TagResolutionException`), `TAGS:` (the trial check equal to the
head's), `NUMBERS:` (the tr ALL, MODE and DIFF lines), `DIFF:` (the content of `L/trial-<c>.diff`) and `BRANCH:` (that
nothing in the branch, its worktree or the record changed, and what the later task would add: the change, tests, the
re-measurement and the text). Then do F, stop, and report `stopped: avoidable, proposal for the author's decision`;
Task 3 is not run.

E. Inherent (per D-05, D-08). Re-observe: `git -C C ls-remote upstream refs/heads/main` into `K/ls-upstream-rm.txt` and
`git -C W rev-parse HEAD` into `K/head-rm.txt`; stop with `blocked: state moved` unless `UM` and `NS`. Tag checks:
`bash SC/jmh-check.sh 21 <cfg> <head> <tree> <mode>` for `base-ext`, `sync-ext`, `base-noext`, `sync-noext`, and on 25
for `base-noext`, `sync-noext` (base on `UM`/`X`, sync on `NS`/`W`); PAYLOAD lines equal `LV/check-21-<cfg>.log` and
`LI/check-25-<cfg>.log`. Write `SC/rm.sh` (as `dx.sh`): set `rm`, JDK 25 rounds 1 to 20 then JDK 21 rounds 1 to 12, odd
rounds `base-ext sync-ext base-noext sync-noext`, even rounds `sync-ext base-ext sync-noext base-noext`,
`-p payload=JAVA_RECORD` and no other JMH argument, log `L/rm-rounds.log`; launch with `run_in_background` (about 45
minutes) and wait for its notification. Save the stdout of `python3 -I SC/jph_summary.py rm` as
`L/jph-summary-rm.txt`. A `GAP ... bad` line: do F, stop and report `blocked: modes not separated` (D-02).

F. State at the end (both paths). Captures: `git -C C ls-remote upstream refs/heads/main` into `K/ls-upstream-end.txt`;
`git -C C ls-remote --heads origin 'refs/heads/enhancement/5328/*'` into `K/origin-5328.txt`; `git -C C for-each-ref
'--format=%(objectname) %(refname)' refs/heads refs/backup` into `K/refs.txt`; `git -C C worktree list --porcelain` into
`K/worktrees.txt`; `git -C C status --porcelain` into `K/main-status.txt`; `W` and `X` statuses into
`K/w-status-end.txt` and `K/x-status-end.txt`. Upstream main not `UM`: report before Task 3 (the text would describe a
stale state).
  </action>
  <verify>
    <automated>R=/Users/afanasyev/.cache/af-5328 && L=$R/evidence/jph && K=$L/cap && P=$R/probe-jph && LI=$R/evidence/i2i && LV=$R/evidence/vo2 && SC=/private/tmp/claude-501/s/966244388832/scratchpad/jph && W=$R/wt && X=$R/scratch-wt && NB=enhancement/5328/event-tag-property-access && CF=$R/evidence/changed-files.txt && UM=1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 && NS=c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec && SRC=eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java && DEC=$(cat $K/decision.txt) && k() { awk 'END {print NR}'; } && e() { test -z "$(tr -d '[:space:]' < "$1")"; } && pl() { grep '^PAYLOAD ' "$1"; } && hd() { test "$(sed -n 1p "$L/$1.log")" = "HEAD=$2" && test "$(sed -n 2p "$L/$1.log")" = "UPSTREAM=$UM" && test "$(tail -1 "$L/$1.log")" = 'exit 0'; } && fm() { python3 -I -c 'import json,sys; d=json.load(open(sys.argv[1])); assert len(d) == 1 and d[0]["params"]["payload"] == "JAVA_RECORD"; r=d[0]["primaryMetric"]["rawData"]; assert len(r) == 1 and len(r[0]) == 10' "$1"; } && runs() { for j in $L/jmh-$1-*.json; do { b=$(basename $j .json); case $b in *-base-*) h=$UM ;; *) h=$NS ;; esac; hd $b $h && sed -n 4p $L/$b.log | grep -q -- '-p payload=JAVA_RECORD' && ! sed -n 4p $L/$b.log | grep -q -- '-XX:' && fm $j; } || return 1; done; } && test "$(k < $K/decision.txt)" -eq 1 && test -d $P/trial/a && test "$(ls $P/trial | k)" -le 2 && for c in $(ls $P/trial); do { test -n "$(diff $W/$SRC $P/trial/$c/src/$SRC)" && test -z "$(diff <(diff -u $W/$SRC $P/trial/$c/src/$SRC | tail -n +3) <(tail -n +3 $L/trial-$c.diff))" && test -f $P/trial/$c/out/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.class && hd trial-$c-compile $NS && hd check-25-trial-$c-ext $NS && test -z "$(diff <(pl $L/check-25-trial-$c-ext.log) <(pl $LV/check-25-sync-ext.log))" && test "$(ls $L/jmh-tr-25-trial-$c-ext-r*.json | k)" -eq 8; } || exit 1; done && test "$(ls $L/jmh-tr-25-base-ext-r*.json | k)" -eq 8 && test "$(ls $L/jmh-tr-25-sync-ext-r*.json | k)" -eq 8 && test "$(tail -1 $L/tr-rounds.log)" = 'exit 0' && runs tr && test -z "$(diff <(python3 -I $SC/jph_summary.py tr) $L/jph-summary-tr.txt)" && FA=$(awk '$1 == "DIFF" && $3 == "ext" && $4 ~ /^trial-[ab]-minus-sync=/ && $NF == "verdict=faster" {print substr($4, 7, 1)}' $L/jph-summary-tr.txt | paste -sd, -) && if [ -n "$FA" ]; then test "$DEC" = "DECISION avoidable $FA" && for s in CAUSE: CANDIDATE: CONDITION: TAGS: NUMBERS: DIFF: BRANCH:; do grep -q "^$s" $L/proposal.txt || exit 1; done && test ! -e $L/rm-rounds.log; else test "$DEC" = 'DECISION inherent' && test "$(awk '{print $1, $2}' $K/ls-upstream-rm.txt)" = "$UM refs/heads/main" && test "$(tr -d '[:space:]' < $K/head-rm.txt)" = $NS && for c in 21-base-ext 21-sync-ext 21-base-noext 21-sync-noext 25-base-noext 25-sync-noext; do { case $c in *base*) h=$UM ;; *) h=$NS ;; esac; case $c in 25-*) ref=$LI ;; *) ref=$LV ;; esac; hd check-$c $h && test "$(pl $L/check-$c.log | k)" -eq 5 && test -z "$(diff <(pl $L/check-$c.log) <(pl $ref/check-$c.log))"; } || exit 1; done && test "$(tail -1 $L/rm-rounds.log)" = 'exit 0' && for j in 21:12 25:20; do for c in base-ext sync-ext base-noext sync-noext; do test "$(ls $L/jmh-rm-${j%%:*}-$c-r*.json | k)" -eq "${j#*:}" || exit 1; done; done && runs rm && S=$L/jph-summary-rm.txt && test -z "$(diff <(python3 -I $SC/jph_summary.py rm) $S)" && test "$(awk '$1 == "GAP" && $NF == "ok"' $S | k)" -eq 2 && test "$(awk '$1 == "ALL"' $S | k)" -eq 8 && test "$(awk '$1 == "MODE"' $S | k)" -eq 16 && test "$(awk '$1 == "DIFF"' $S | k)" -eq 4 && test "$(awk '$1 == "POOL"' $S | k)" -eq 2 && test "$(awk '$1 == "ROW"' $S | k)" -eq 8 && test "$(awk '$1 == "BODY"' $S | k)" -ge 4; fi && WT=$(awk 'BEGIN {RS = ""} {print $2, $4, ($5 == "branch" ? $6 : "detached")}' $K/worktrees.txt) && has() { printf '%s\n' "$WT" | grep -qxF -- "$1"; } && test "$(k < $K/ls-upstream-end.txt)" -eq 1 && test "$(awk '{print $1, $2}' $K/ls-upstream-end.txt)" = "$UM refs/heads/main" && e $K/origin-5328.txt && test "$(grep -v " refs/heads/$NB\$" $K/refs.txt | shasum | cut -c1-40)" = e60080f66f917ef16950f18df4e0d4a68bb41a4e && test "$(awk -v l="$NS refs/heads/$NB" '$0 == l {n++} END {print n + 0}' $K/refs.txt)" -eq 1 && has "/Users/afanasyev/Development/AxonFramework 02a61bbd5f5f742b6885d33d85fa000256b25927 refs/heads/enhancement/5328/tag-resolver-property-access-strategy" && has "$W $NS refs/heads/$NB" && has "$X $UM detached" && has "$R/qodana-wt $NS detached" && has "/Users/afanasyev/.cache/af-5350/wt ca8f376338ea105b87e474f09fc7f23d32d50396 refs/heads/enhancement/5350/nullable-execution-exception-cause" && has "/Users/afanasyev/.cache/af-5350/qodana-wt ca8f376338ea105b87e474f09fc7f23d32d50396 detached" && has "/Users/afanasyev/.cache/af-qodana/wt 02a61bbd5f5f742b6885d33d85fa000256b25927 detached" && test "$(printf '%s\n' "$WT" | k)" -eq 7 && e $K/main-status.txt && e $K/w-status-end.txt && e $K/x-status-end.txt && test "$(shasum < $R/review6-todo.md | cut -c1-40)" = 3c967e5fb986997db13cd5ead6b362e1524486d1 && test "$(shasum < $CF | cut -c1-40)" = e1da92907ae3642c983db2f3dcc630f1c126e6ce  # baselines at planning (P/trial and L absent; every evidence file [HEAD=absent EXPECT==present]): one decision line; candidate a present, at most two candidates; each trial source differs from the head's [EXPECT!=empty] and its saved diff is reproducible; trial class compiled; trial tag check equal to the head's (GUARD MUTATION: a candidate that changes tags); 8 tr rounds per configuration with the record filter and no JVM flag; summary reproducible from the JSON (GUARD MUTATION: hand-edited numbers); decision equal to the faster trial verdicts (GUARD MUTATION: a stop or a continuation the numbers do not support); avoidable: seven proposal sections and no re-measurement; inherent: state re-observed, six tag checks equal, 20 rounds on 25 and 12 on 21 per configuration, summary reproducible with 2 GAP ok, 8 ALL, 16 MODE, 4 DIFF, 2 POOL, 8 ROW, >=4 BODY; end state: upstream main UM, origin 5328 heads [HEAD=0 EXPECT==0 GUARD MUTATION: a push], six-ref checksum e60080f6, NB at NS, seven worktrees with X detached at UM (GUARD MUTATION: a branch or worktree changed), clean statuses, todo and CF checksums unchanged</automated>
  </verify>
  <done>Candidate a (and b when the diagnosis named a branch frame) was compiled outside every worktree, resolves the
head's tags, and was timed against base and head; `K/decision.txt` follows the trial verdicts. Avoidable: `L/proposal.txt`
holds the proposal and the plan stopped for the author. Inherent: the record was re-measured on JDK 25 and JDK 21 with
and without `axon-kotlin` and `L/jph-summary-rm.txt` gives per-mode numbers with separated modes. The end state shows the
branch and the author's other work unchanged.</done>
</task>

<task type="auto">
  <name>Task 3: State the Java record result with its cause in the body and log the measurement (inherent only)</name>
  <files>docs/upstream/0004-tag-resolver-value-classes.md</files>
  <precondition>K/decision.txt is DECISION inherent, L/jph-summary-rm.txt has two GAP ok lines, Task 2's verify passed, the record has git blob 91d84ef010554a71560f61ff02d10f848bf5b161 and REVIEW-BRIEF.md blob d945076fadaa6c6232b05bf65907840b5ee8ba24; otherwise do not start.</precondition>
  <reversibility rating="reversible">One unpublished docs commit in this repository.</reversibility>
  <action>
A. Copy the record to `K/record-before.md` and the brief to `K/brief-before.md` (`cp`) before any edit.

B. Body (per D-07), inside the four-backtick fence: plain ASCII, lines of at most 120 columns, the author's first person,
no internal reference, local path, record or ADR id, commit SHA, contributor name, handle, email or bare at-sign.
1. In the "Measured with JMH" paragraph replace the sentence "Java fields without an accessor and Java records on JDK 21,
   every payload on JDK 25 with `axon-kotlin`, and every payload on JDK 21 and JDK 25 without `axon-kotlin` showed no
   significant difference." by "Java fields without an accessor on JDK 21, every payload except the Java record on JDK
   25 with `axon-kotlin`, and every payload except the Java record on JDK 21 and JDK 25 without `axon-kotlin` showed no
   significant difference." The text before it stays byte-identical.
2. After that sentence and before the benchmark sentence, the record sentences: (a) that Java copies the annotation of a
   record component to both its field and its accessor, so a record with one tagged component has two tagged members,
   and the branch calls the accessor twice where the base read the field and called the accessor once; (b) for JDK 25,
   then JDK 21, the run count per side and every BODY string of `L/jph-summary-rm.txt` for that JDK, the number text and
   the phrase each verbatim, in sentences such as "the base resolved such a record in <number> <phrase> and in <number>
   <phrase>, and the branch in <number> <phrase>" (with "with and without `axon-kotlin` alike" when POOL is yes, else per
   configuration); (c) for every MDIFF line whose verdict is not `same`, its text after the bar verbatim, in a sentence
   saying that within that mode the branch took that much more or less, and for a `same` MDIFF line that within that
   mode the times showed no significant difference; (d) the cause in one sentence on JDK 25, from `K/diagnosis.txt`,
   containing every CAUSE-TERMS term verbatim. The benchmark sentence stays last; the paragraph stays one paragraph; the
   body keeps 17 paragraphs; every other body paragraph stays byte-identical.

C. Record (per D-07; record style, third person, code spans where Vale needs them, "nanoseconds" outside tables). After
the Final review table (its last row is the Java record row) and before `Publication note:`, a paragraph
`Java record measurement on <execution date>:` with: the open question (three measurements, head about 171 ns each time,
base wide or significantly faster) and the author's decision of 2026-12-04; upstream `main` read with `ls-remote` without
a fetch at `1f080bdd91` and the branch head `c3ecd4a9cb` at the start, before the re-measurement and at the end; the
census of the 72 recorded forks and the pre-registered 155 ns boundary; the two tagged members of the record payload and
the accessor called twice on the branch; the diagnosis on Temurin 25 (`PrintInlining` forks, the separating decision, the `DoEscapeAnalysis` experiment, the flag or
profile that confirmed it, the CAUSE-TERMS) and the statement on the second accessor call within the slow mode; the trial
of the accessor-once candidate as a shadow class outside the branch, its numbers and why the cost is inherent; the
re-measurement (the harness of 2026-12-02 byte-identical, same-reactor `clean package` builds, tag checks on Temurin 21
and Temurin 25, 20 and 12 interleaved single-fork JMH rounds per side and configuration, the record only, the settings
and 99% intervals of the cost measurement with the Clopper-Pearson interval for the mode shares, the load range); the
body change; that the Final review paragraph's statement on the record is superseded by this one without being edited; and that
a fresh final review of the changed text follows, and step 7 only after the author approves the final diff and text. Then
a one-sentence paragraph introducing the table that names `1f080bdd91` and `c3ecd4a9cb` and the units ("in nanoseconds
per resolution with 99% intervals, runs per mode before the colon, and bytes allocated per resolution"), then the table
with the header `| JDK | Kotlin extension | Side | Runs | Faster mode | Slower mode | All runs | Allocation (bytes) |`, a
separator line and the eight ROW lines of the summary without their `ROW ` prefix. No other line of the record changes
except `updated:`, which becomes the execution date.

D. Leave `REVIEW-BRIEF.md` unchanged.

E. `mise x -- ./gradlew spotlessApply --console=plain`, the verify below, then commit the record as
`docs(quick-261204-jph): state the Java record cost and its cause in the UP-0004 pull request draft`.
  </action>
  <verify>
    <automated>E=docs/upstream/0004-tag-resolver-value-classes.md && BR=.planning/quick/261202-egt-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md && R=/Users/afanasyev/.cache/af-5328 && L=$R/evidence/jph && K=$L/cap && B0=$K/record-before.md && BR0=$K/brief-before.md && S=$L/jph-summary-rm.txt && D=$K/diagnosis.txt && HP='### Pull request draft for AxonIQ/AxonFramework#5328 (' && FT='_Prepared with an AI coding agent; I reviewed and approved the text before posting._' && S1='Java fields without an accessor and Java records on JDK 21, every payload on JDK 25 with `axon-kotlin`, and every payload on JDK 21 and JDK 25 without `axon-kotlin` showed no significant difference.' && S2='Java fields without an accessor on JDK 21, every payload except the Java record on JDK 25 with `axon-kotlin`, and every payload except the Java record on JDK 21 and JDK 25 without `axon-kotlin` showed no significant difference.' && BS='The JMH benchmark behind these numbers is not included, because the repository has no JMH setup; it is available on request.' && TH='| JDK | Kotlin extension | Side | Runs | Faster mode | Slower mode | All runs | Allocation (bytes) |' && k() { awk 'END {print NR}'; } && c() { grep -o -F -- "$1" | k; } && x() { awk -v p="$1" '$0 == p {n++} END {print n + 0}'; } && bh() { printf 'blob %d\0' "$(wc -c < "$1" | tr -d ' ')" | cat - "$1" | shasum | cut -c1-40; } && SEC() { awk -v h="$HP" 'index($0, h) == 1 {s = 1} s' "${1:-$E}"; } && PRE() { awk -v h="$HP" 'index($0, h) == 1 {exit} 1' "$1" | sed '/^updated: /d'; } && PAR() { SEC "$1" | awk -v p="$2" 'index($0, p) == 1 {t = 1} t && /^$/ {exit} t'; } && seg() { awk -v a="$2" -v b="$3" 'index($0, a) == 1 {s = 1} index($0, b) == 1 {exit} s' "$1"; } && DR() { SEC "${1:-$E}" | awk '/^````markdown$/ {f = 1; next} f && /^````$/ {exit} f'; } && PR() { DR | awk '/^```/ {q = !q; next} !q'; } && BP() { DR "${2:-$E}" | awk -v p="$1" 'BEGIN {RS = ""} index($0, p) == 1' | tr '\n' ' ' | tr -s ' ' | sed 's/ $//'; } && NP() { DR "$1" | awk 'BEGIN {RS = ""} END {print NR}'; } && OTH() { DR "$1" | awk 'BEGIN {RS = ""} index($0, "Measured with JMH") != 1'; } && test "$(bh $B0)" = 91d84ef010554a71560f61ff02d10f848bf5b161 && test "$(bh $BR0)" = d945076fadaa6c6232b05bf65907840b5ee8ba24 && test "$(bh $BR)" = d945076fadaa6c6232b05bf65907840b5ee8ba24 && test "$(cat $K/decision.txt)" = 'DECISION inherent' && test -z "$(diff <(PRE $B0) <(PRE $E))" && test "$(x "updated: \"$(date +%F)\"" < $E)" -eq 1 && test "$(x 'status: "reported"' < $E)" -eq 1 && test "$(awk -v h="$HP" 'index($0, h) == 1 {n++} END {print n + 0}' $E)" -eq 1 && test "$(x '````markdown' < $E)" -eq 1 && test "$(x '````' < $E)" -eq 1 && test "$(SEC | awk '/^````markdown$/ {print prev; exit} {prev = $0}')" = '<!-- prettier-ignore -->' && test "$(SEC | grep '^Title: ')" = "$(SEC $B0 | grep '^Title: ')" && test "$(PAR $E 'Target: ')" = "$(PAR $B0 'Target: ')" && test "$(PAR $E 'Publication note: ')" = "$(PAR $B0 'Publication note: ')" && test -n "$(seg $B0 'Progress on 2026-12-02: ' 'Publication note: ')" && test "$(seg $E 'Progress on 2026-12-02: ' 'Java record measurement on ')" = "$(seg $B0 'Progress on 2026-12-02: ' 'Publication note: ')" && test "$(SEC | awk '/^Java record measurement on [0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]: /' | k)" -eq 1 && test "$(SEC | awk '/^Java record measurement on / {a = NR} /^Publication note: / {p = NR} /^Title: / {q = NR} END {print (a && a < p && p < q) ? "ok" : "bad"}')" = ok && SG=$(SEC | awk '/^Java record measurement on / {s = 1} /^Publication note: / {exit} s') && test "$(printf '%s\n' "$SG" | awk '/^[|] JDK /' | tr -s ' ')" = "$TH" && test "$(printf '%s\n' "$SG" | awk '/^[|] *(21|25) *[|]/' | tr -s ' ')" = "$(awk '$1 == "ROW" {sub(/^ROW /, ""); print}' $S | tr -s ' ')" && test "$(printf '%s\n' "$SG" | awk '/^[|] JDK / {exit} 1' | c 'nanoseconds')" -ge 1 && JR=$(PAR $E 'Java record measurement on ' | tr '\n' ' ' | tr -s ' ') && for w in 1f080bdd91 c3ecd4a9cb 'Temurin 25' 'Temurin 21' JMH '99%' '155' ls-remote PrintInlining DoEscapeAnalysis Clopper-Pearson trial twice 'final review' 'step 7'; do test "$(printf '%s' "$JR" | c "$w")" -ge 1 || exit 1; done && test "$(printf '%s' "$JR" | c 'noise')" -eq 0 && test "$(NP $B0)" -eq 17 && test "$(NP $E)" -eq 17 && test "$(OTH $E)" = "$(OTH $B0)" && OLDM=$(BP 'Measured with JMH' $B0) && NEWM=$(BP 'Measured with JMH') && PFX=$(printf '%s' "$OLDM" | awk -v a="$S1" '{i = index($0, a); print (i ? substr($0, 1, i - 1) : "MISSING")}') && test "$PFX" != MISSING && [[ "$NEWM" == "$PFX$S2 "* ]] && [[ "$NEWM" == *" $BS" ]] && test "$(printf '%s' "$NEWM" | c "$S1")" -eq 0 && test "$(printf '%s' "$NEWM" | c 'and Java records on JDK 21')" -eq 0 && test "$(printf '%s' "$NEWM" | c 'twice')" -ge 1 && test "$(printf '%s' "$NEWM" | c 'accessor')" -ge 2 && test "$(printf '%s' "$NEWM" | c 'noise')" -eq 0 && awk '$1 == "BODY"' $S | while IFS='|' read -r h num ph; do { printf '%s' "$NEWM" | grep -qF -- "$num" && printf '%s' "$NEWM" | grep -qF -- "$ph"; } || exit 1; done && awk '$1 == "MDIFF" && $0 !~ /verdict=same[|]/' $S | while IFS='|' read -r h txt; do printf '%s' "$NEWM" | grep -qF -- "$txt" || exit 1; done && awk 'index($0, "CAUSE-TERMS ") == 1 {print substr($0, 13)}' $D | tr ';' '\n' | sed 's/^ *//; s/ *$//' | while IFS= read -r t; do [ -z "$t" ] || { printf '%s' "$NEWM" | grep -qF -- "$t" && printf '%s' "$JR" | grep -qF -- "$t"; } || exit 1; done && test "$(DR | grep -v '^[[:space:]]*$' | head -1)" = 'Resolves #5328' && test "$(DR | grep -v '^[[:space:]]*$' | tail -1)" = "$FT" && test "$(DR | grep -E 'UP-[0-9]{4}|ADR-[0-9]|docs/upstream|[.]planning|a[a]nbrn|axon5-dcb|261204|/Users/|[.]cache/|KotlinTagResolver|Generated with|claude[.]com|Co-authored-by|Mateusz|nakodach' | k)" -eq 0 && test "$(DR | grep -E '(^|[^0-9a-zA-Z])[0-9a-f]{7,40}([^0-9a-zA-Z]|$)' | k)" -eq 0 && test "$(DR | awk 'length > 120' | k)" -eq 0 && test "$(DR | perl -ne 'chomp; $n++ if /[^\x20-\x7E]/; END { print $n + 0, "\n" }')" -eq 0 && test "$(PR | sed 's/`[^`]*`//g' | grep '@' | k)" -eq 0 && test "$(DR | c 'noise')" -eq 0 && mise x -- vale --no-global --config .vale.ini $E | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $E $BR && mise x -- editorconfig-checker $E $BR && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # baselines measured on blob 91d84ef0 at planning (record-before absent; measured on the blob): body paragraphs [HEAD=17 EXPECT==17 GUARD MUTATION: a split or merged paragraph]; old no-difference sentence in the Measured paragraph [HEAD=1 EXPECT==0 GUARD MUTATION: records left in the no-difference list]; new sentence S2 right after the unchanged prefix [HEAD=0 EXPECT==1]; benchmark sentence last [HEAD=yes EXPECT==yes]; every other body paragraph unchanged (GUARD MUTATION: unrelated text edited); every BODY number and phrase, every non-same MDIFF text and every CAUSE-TERMS term in the body (GUARD MUTATION: numbers or cause not from the evidence); twice [EXPECT>=1] and accessor [EXPECT>=2] in the paragraph; Java record measurement paragraph [HEAD=0 EXPECT==1] after the Final review table and before Publication, with its key terms [EXPECT>=1] and no noise claim [HEAD=0 EXPECT==0 GUARD MUTATION: a noise claim in the record]; old record clause in the Measured paragraph [HEAD=1 EXPECT==0]; new table header [HEAD=0 EXPECT==1] with rows equal to the ROW lines (GUARD MUTATION: a hand-typed table); Title, Target, Progress through the Final review table, Publication and the text before the draft heading unchanged (GUARD MUTATION: rewriting the dated log); brief d945076f unchanged (GUARD MUTATION: priming the final reviewer); body hygiene: internal references [HEAD=0 EXPECT==0 GUARD MUTATION: an internal reference in the posted text], SHA-like tokens [HEAD=0 EXPECT==0 GUARD MUTATION: a SHA in the posted text], lines over 120 [HEAD=0 EXPECT==0 GUARD MUTATION: an unwrapped line], non-ASCII lines [HEAD=0 EXPECT==0 GUARD MUTATION: a non-ASCII sign], bare at-signs [HEAD=0 EXPECT==0 GUARD MUTATION: mentioning a contributor], noise in the body [HEAD=0 EXPECT==0 GUARD MUTATION: a noise claim in the posted text], noise in the Measured paragraph [HEAD=0 EXPECT==0 GUARD MUTATION: a noise claim in the record sentences]; Vale, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck clean at 25fd6bf</automated>
  </verify>
  <done>The body no longer counts the Java record among the cases with no significant difference and states its two
tagged members, its per-mode numbers on JDK 25 and JDK 21 with 99% intervals and the diagnosed cause; the record carries
the dated Java record measurement paragraph and its eight-row table; every other body paragraph, the dated log, the
Target note, the Title and the brief are unchanged; one `docs(quick-261204-jph)` commit; Vale, typos,
editorconfig-checker, `checkUpstreamRecords` and `spotlessCheck` pass.</done>
</task>

</tasks>

<coverage_audit>
| Source | Item | Covered by |
|--------|------|------------|
| Dispatch goal 1 | Cause of the base's bimodality (per-fork values, JIT log or profiler) | D-02, D-03; Task 1 F to K; Task 1 verify (census, jit-diff, diagnosis) |
| Dispatch goal 1 | Cause of the head's extra cost | D-03; Task 1 H to K (HS against BF, flag experiment, slow-mode comparison); Task 2 trial |
| Dispatch goal 2 | Re-measure the Java record on JDK 25 with and without axon-kotlin, JDK 21 for comparison, enough forks for tight 99% intervals | D-05, D-06; Task 2 E; Task 2 verify (20 and 12 rounds, summary) |
| Dispatch goal 2 | r60/i2i harness compiled with Kotlin 2.4.21 | Context (the i2i harness is byte-identical to r60's); Task 1 D; verify `diff -r` |
| Dispatch goal 3 | Avoidable in the branch code: propose the fix and stop before changing the branch | D-04; Task 2 A to D; verify (decision equals verdicts, proposal sections, no re-measurement) |
| Dispatch goal 4 | Otherwise the truth with numbers and the cause in the body, and a dated record paragraph | D-07; Task 3 B, C; Task 3 verify |
| Dispatch | Performance statements only from JMH with 99% intervals, never a noise claim; bimodal base stated with per-mode numbers | D-02, D-06, D-07; Task 3 verify (BODY, MDIFF, noise gates) |
| Dispatch | Re-observe upstream main by ls-remote and the branch head before measuring; stop if moved | D-08; Task 1 A; Task 2 E, F |
| Dispatch | No push, no GitHub write, no change to the upstream branch, no Maven install; git one command per call; long runs in the background with a completion wait | Hard limits; D-08; Task 2 verify end state |
| Dispatch | REVIEW-BRIEF.md free of results | Task 3 D; verify brief blob |
| Dispatch | One docs commit after spotlessApply, Vale, typos, editorconfig-checker, checkUpstreamRecords, spotlessCheck; 17 body paragraphs guarded | Task 3 E; Task 3 verify |
| Planner finding | The record payload has two tagged members; "one tagged member" is not true of it | Objective; D-07; Task 3 B2(a); verify (twice, accessor) |
| REQ UPS-01 | The record is the dated log | Task 3 C |
| REQ UPS-03 | Publication only after the author's approval | Hard limits; T-jph-01 |
| Out of scope | The fresh final review of the changed text and the author's approval before step 7; implementing an avoidable fix in the branch | Objective; Task 2 D (later task) |
</coverage_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Local work to public upstream | A push, pull request or comment is a publication that needs the author's approval (UPS-03) |
| This plan to the author's other work in the clone | Other branches, the backup ref, the main working tree, the af-5350 and af-qodana worktrees, Q, the todo file, earlier rounds' directories |
| Trial code to the pull request branch | A patched resolver must never reach the branch, its worktree or a build of it |
| Local Maven repository and Homebrew into the measurement | JMH jars and async-profiler execute on this machine |
| Measurement into the pull request text | Numbers, modes and the cause reach a public text that maintainers will rely on |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-jph-NN` namespace.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-jph-01 | Elevation of Privilege | Publication without approval (push, pull request, comment, any GitHub write) | high | mitigate | No `gh` call; the two `ls-remote` forms are the only network git commands; no fetch; Task 2 verify requires an empty `K/origin-5328.txt` |
| T-jph-02 | Tampering | The author's branches, backup ref, main working tree, foreign worktrees, todo file | high | mitigate | No git write in the clone; six-ref checksum, worktree HEADs, statuses and todo checksum gated at the end |
| T-jph-03 | Tampering | The pull request branch through the trial | high | mitigate | Trial sources and classes only under `P/trial`, put on the JMH classpath only; `W` clean and at `NS` at the end; a proposal, never a branch edit (D-04) |
| T-jph-04 | Repudiation | Body or record numbers and cause not backed by the measurement | medium | mitigate | Census, jit-diff and summaries reproducible from the logs and JSON; DX, EA0 and FLAG counts recomputed; BODY, MDIFF, ROW strings and CAUSE-TERMS required verbatim in the text |
| T-jph-05 | Repudiation | A stop or continuation the numbers do not support | medium | mitigate | `K/decision.txt` gated against the trial verdicts; GAP bad stops before the text; unexplained cause stops before the trial |
| T-jph-06 | Repudiation | Measuring or recording a stale state | medium | mitigate | `ls-remote` and branch head before Task 1, before the re-measurement and at the end; stop on any move |
| T-jph-07 | Tampering | JMH jars from the local Maven repository | medium | mitigate | Three SHA-1s gated against the planning values; no download; async-profiler used only for the fallback, its path fixed |
| T-jph-08 | Information Disclosure | Pull request body | medium | mitigate | Task 3 gates reject internal ids, paths, names, SHA-like tokens, non-ASCII text and bare at-signs, and require the footer last |
| T-jph-09 | Denial of Service | Long JMH runs on a shared machine | low | mitigate | One sequential background script per stage with a completion notification, no polling loop, bounded fork counts (24 base dx forks, 12 async forks), load logged |
| T-jph-10 | Spoofing | Priming the next final reviewer through the brief | low | mitigate | Brief blob unchanged, gated |
| T-jph-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install and no new dependency; every jar and the profiler are already local |
</threat_model>

<verification>
- After Task 3 (inherent path), from the checkout root: `git show --name-only --format= HEAD` lists only
  `docs/upstream/0004-tag-resolver-value-classes.md`; re-run the Task 1 and Task 2 verifies once more.
- On a stop (state moved, cause unexplained, avoidable, modes not separated): no commit in this repository; the Task 1
  verify (and the Task 2 verify when Task 2 ran) passes on what exists, except the gate of the stage that stopped.
- The SUMMARY records: the state observations; the census lines; the dx, ea0 and flag (or async) fork counts; the
  non-empty PAIR lines on the resolution chain; the whole `K/diagnosis.txt`; the trial diff, its check and the whole
  `L/jph-summary-tr.txt`; the decision; on the avoidable path the whole `L/proposal.txt` and the flag for the
  orchestrator that the author decides; on the inherent path the whole `L/jph-summary-rm.txt`, the measurement paragraph
  before and after, the record paragraph in short, D-01 to D-08 for the author, and the flag that a fresh final review
  of the changed text (ADR-0013 step 6) follows, with step 7 only after the author approves the final diff and text.
</verification>

<success_criteria>
- The cause of the base's two modes and of the head's missing fast mode is diagnosed with evidence on Temurin 25.
- An avoidable cost ends in a proposal with a measured trial and no branch change; an inherent cost ends in a
  re-measurement with per-mode 99% intervals and a body text that states the record's numbers and cause truthfully.
- Nothing is published and the branch and the author's other work are unchanged.
</success_criteria>

<output>
Create `.planning/quick/261204-jph-investigate-and-re-measure-the-java-reco/261204-jph-SUMMARY.md` when done
</output>
