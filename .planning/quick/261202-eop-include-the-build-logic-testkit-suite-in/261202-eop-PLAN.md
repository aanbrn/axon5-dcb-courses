---
phase: quick-261202-eop
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/config.json
  - governance/gsd-config-policy.json
  - docs/adr/0004-gsd-configuration.md
  - .claude/skills/verify-touched-modules/SKILL.md
autonomous: true
requirements: [AIDEV-05, AIDEV-06, DOC-03, INFRA-12]

estimate:
  tokens: 90000
  raw_tokens: 90000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "`gsd_run query config-get workflow.test_command --raw` prints `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`, and `normalize-test-command` returns it unchanged, so the post-merge test gate and the end-of-phase regression gate both run the build-logic TestKit suite; `workflow.build_command` stays `mise x -- ./gradlew assemble --console=plain` and `workflow.test_gate_timeout` stays `2700`"
    - "`.planning/config.json` and `governance/gsd-config-policy.json` are equal as parsed documents, `.planning/config.json` keeps the form the GSD config writer produces, and each differs from `fedc2c2` in exactly one line (`git diff --numstat` prints `1 1` per file); `checkGsdConfigPolicy` passes"
    - "The configured command, run as post-merge gate Step B runs it (config-get, normalize-test-command, run-with-timeout with the configured limit, `bash -c`), exits 0 in under 2700 seconds; its log lists `:build-logic:functionalTest` as a task of the gate and `:command-service:integrationTest` as executed"
    - "The cost of the suite in the gate's Gradle part is measured on one tree four ways (without the suite, with it up to date, with it loaded from the build cache, with it executed) and recorded in `build/gsd-gate/cost.txt`, the SUMMARY and ADR-0004"
    - "ADR-0004 records the author decision of 2026-12-02: the new command, why now, the measured cost, why the replay is the checkout's own, why `--rerun` is not extended to the suite, that CI's `functional-test` job and its skip rule are unchanged, that the gate now covers CI's `functional-test` job, the rewritten option 6, new options 23 and 24, a dated gate measurement, a Consequences bullet and the new revisit trigger (the suite proves flaky in a gate or slows waves)"
    - "The verify-touched-modules skill names `mise x -- ./gradlew build --console=plain` as its regression-gate build and says that it runs the TestKit suite like the gate (ADR-0004); its section 2 is unchanged"
    - "Only the four files above (plus this quick-task directory) differ from `fedc2c2`: `docs/tooling.md`, ADR-0010 and `.github/workflows/ci.yml` stay unchanged, because none of them states the old exclusion"
    - "`checkGsdConfigPolicy`, `checkAdrs`, `:tooling:architecture:architectureTest` and `spotlessCheck` pass; Vale reports 0 errors and 0 warnings on ADR-0004; typos, editorconfig-checker and `reuse lint` pass"
  artifacts:
    - path: ".planning/config.json"
      provides: "GSD gate test command that runs the whole build, the build-logic TestKit suite included"
      contains: "mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh"
    - path: "governance/gsd-config-policy.json"
      provides: "Policy copy with the same test command, so checkGsdConfigPolicy passes"
      contains: "mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "Recorded decision, measured cost, rationale, unchanged CI job and the new revisit trigger"
      contains: "The build-logic TestKit suite joins the test gate (quick task 261202-eop"
    - path: ".claude/skills/verify-touched-modules/SKILL.md"
      provides: "Regression-gate build that matches the Gradle build of the gate"
      contains: "mise x -- ./gradlew build --console=plain"
  key_links:
    - from: ".planning/config.json"
      to: "governance/gsd-config-policy.json"
      via: "checkGsdConfigPolicy (ConfigPolicyCheck) compares the two parsed documents key by key"
    - from: ".planning/config.json"
      to: "build-logic/src/main/kotlin/courses.root.gradle.kts"
      via: "root `check` depends on gradle.includedBuild(\"build-logic\").task(\":check\") (line 279), and build-logic's `check` depends on `functionalTest` (build-logic/build.gradle.kts line 166), so `build` reaches the suite once the exclusion is gone"
    - from: "docs/adr/0004-gsd-configuration.md"
      to: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      via: "Relative Markdown link: ADR-0004 owns the gate command, ADR-0010 owns the CI `functional-test` job and its skip rule, which stay unchanged"
    - from: ".claude/skills/verify-touched-modules/SKILL.md"
      to: ".planning/config.json"
      via: "The skill's regression-gate build is the Gradle build of `workflow.test_command`, so an executor runs the TestKit suite before the gate does"
---

<objective>
Carry out the author decision of 2026-12-02 on the ADR-0004 revisit trigger about the build-logic TestKit suite: the
execute-phase post-merge test gate and the end-of-phase regression gate now run `:build-logic:functionalTest`. The
`workflow.test_command` loses only its exclusion of the suite; `--rerun` stays scoped to the command service's
integration suite. Prove the new command end to end as the gates run it, measure what the suite costs a gate (replayed
and executed), record the decision in ADR-0004 and bring the verify-touched-modules skill in line with the gate.

Purpose: since the ADR-0010 amendment of 2026-12-02 the suite runs in four forks (about four minutes locally when it
executes) and stays cacheable on its declared inputs, so a wave that does not touch its inputs replays it in seconds,
while a wave that breaks a convention plugin end to end now fails the gate after the merge instead of CI's
`functional-test` job after the push.

Output: one changed value in `.planning/config.json` and its policy copy, a gate run and four cost measurements, an
amended ADR-0004 and an amended verify-touched-modules skill, all committed on the executor branch (never pushed).
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md

Planning base: `fedc2c2` (main; branch `gsd/phase-4-testkit-in-gate`). Facts observed at planning time (2026-12-02,
Gradle 9.9.3 per `gradle/wrapper/gradle-wrapper.properties`):

- **The change.** Current `workflow.test_command` (line 55 of both JSON files) excludes the TestKit suite with `-x`. The
  new value is exactly `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`.
  `gsd_run query normalize-test-command` returns it unchanged (checked). `build_command` and `test_gate_timeout` stay.
- **How this project changes GSD config.** ADR-0004 "Changing the configuration deliberately" step 1 allows the change
  "through GSD or by hand"; quick tasks 261128-fk7 and 261130-irc changed the file with the Edit tool. The GSD writer
  verb is caught by the `Bash(*config-set*)` ask rule in `.claude/settings.json` (line 95), which would stop an isolated
  executor, so no shell command of this plan contains that text. `.planning/config.json` is in the form the GSD config
  writer produces (`JSON.stringify(doc, null, 2) + "\n"` equals the file); `governance/gsd-config-policy.json` is
  Prettier-formatted (Spotless covers it, not `.planning/**`). Both are governed (`governance/governed-paths.txt`), so
  the merge hook of ADR-0015 asks the author and the pull request needs `governance-approved` (ADR-0001).
- **Why `build` reaches the suite.** `build-logic/src/main/kotlin/courses.root.gradle.kts` line 279 makes root `check`
  depend on the `check` of the included `build-logic`, and `build-logic/build.gradle.kts` line 166 makes that `check`
  depend on `functionalTest`. Dropping the exclusion adds the suite and the tasks only it needs (`syncPluginUnderTest`).
- **The suite** (`build-logic/build.gradle.kts` lines 92-166): four forks, 308 tests; locally 3 min 41 s with a cold
  TestKit home and 3 min 51 s with a warm one (ADR-0010 amendment of 2026-12-02). It declares its repository inputs
  (lines 116-140) and passes absolute paths of the checkout as system properties (`buildLogic`, `repoRoot`, `catalog`,
  lines 141-149). Gradle's guide "Caching Java projects"
  (https://docs.gradle.org/current/userguide/caching_java_projects.html) states that an absolute path passed through
  `systemProperty` breaks the relocatability of a test task, so the suite's build-cache entries belong to one checkout
  path: the gate in the main checkout can replay only its own earlier pass, never one from an executor worktree (each
  worktree has its own path). The executor's first run in its fresh worktree therefore most likely executes the suite.
- **Why `--rerun` is not extended to the suite.** ADR-0004 re-runs `:command-service:integrationTest` because it races a
  real Axon Server whose timing is no task input (UP-0015). The TestKit fixtures race no server; their builds run over
  the declared inputs, and a forced run would cost every gate a real run of the suite.
- **CI stays as it is.** The `functional-test` job runs `./gradlew :build-logic:functionalTest` behind the skip rule of
  `scripts/ci/functional-test-inputs.sh`; the `build` job keeps its exclusion of the suite (ADR-0010 D-20, amendments
  of 2026-12-01 and 2026-12-02). ADR-0010 never says the gate excludes the suite (its gate mentions, lines 55, 103-104
  and 273, stay true), so ADR-0010 needs no edit; quick task 261202-dsd edits it concurrently.
- **docs/tooling.md stays as it is.** It never names the gate's exclusion: lines 81-86 say `check` and `build` run the
  TestKit suite, and lines 167-168 say the gates run `scripts/qodana.sh` after the Gradle build; both stay true. The
  concurrent quick tasks edit next to both places (261202-dsd inserts after line 86, 261202-edw rewrites the Qodana
  bullet at line 169), so leaving the file alone also avoids a merge conflict. The SUMMARY records this.
- **The skill is stale in section 1 only.** Lines 35-40 give the regression-gate build with the exclusion and say the
  build leaves out the TestKit suite. Section 2's build-logic bullet (lines 51-54: `:build-logic:check` first, then the
  regression-gate build) stays correct; its second build then finds the suite up to date. Line 21 ("runs the whole
  build and Qodana") becomes exact. `.claude/skills/**` is not a governed path, but the skill enters every executor and
  code-fixer spawn (ADR-0004 `agent_skills`), so its diff is reviewed in the pull request.
- **Concurrency.** Quick tasks 261202-dsd (TestKit runs, Qodana) and 261202-edw (Qodana) run at the same time in other
  worktrees. The skill (section 3) asks for an own `QODANA_WORK_DIR` under `$HOME` in that case; colima shares only
  `$HOME`. Load from other agents can lengthen the measurements; the SUMMARY says so when it happened.
- **Worktree specifics.** The untracked GSD install is absent in the agent worktree; the standard `gsd_run` resolver of
  the execution context falls back to the main checkout's install, while `config-get` still reads the worktree's
  `.planning/config.json` (cwd = worktree root). The sandbox refuses compound commands that mix git with chains,
  loops, redirects or `cd`, so every git command of this plan runs on its own; the automated verify chains contain none.
- **Baselines at HEAD.** ADR-0004: front matter date `2026-11-30`, 22 Considered Options, two non-table lines over 120
  columns (line 200, the command, 139 columns; line 266, 121 columns), Vale clean, no `https://` link. Skill: no line
  over 120 columns. Commit types follow 261128-fk7: `chore` for the configuration, `docs` for the ADR and the skill.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: End to end, the GSD test gate runs the build-logic TestKit suite (config, policy, gate run, cost)</name>
  <files>.planning/config.json, governance/gsd-config-policy.json</files>
  <precondition>`docker info` exits 0 (the integration suites use Testcontainers and Qodana runs in a container) and the worktree is clean at the plan commit on top of `fedc2c2`; halt and report if either is not true.</precondition>
  <read_first>
    - .planning/config.json (the `workflow` object, lines 18-58)
    - governance/gsd-config-policy.json (the `workflow` object)
    - build-logic/build.gradle.kts (lines 92-166: the `functionalTest` suite, its inputs and system properties)
    - build-logic/src/main/kotlin/courses.root.gradle.kts (lines 275-280: root `check` reaches build-logic's `check`)
    - the post-merge gate step of the GSD install, `workflows/execute-phase/steps/post-merge-gate.md` Step B (lines 90-150), read only
  </read_first>
  <action>
Implements the author decision of 2026-12-02 (AIDEV-05: a deliberate two-file configuration change).

1. In `.planning/config.json` and `governance/gsd-config-policy.json`, change only `workflow.test_command` to exactly
   `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`.
   The only difference from the current value is the removed exclusion of `:build-logic:functionalTest`; the
   `--rerun` option stays on the qualified `:command-service:integrationTest` selector. Use the Edit tool on the single
   `"test_command"` line of each file and touch no other byte. Do not use the GSD configuration writer verb: ADR-0004
   step 1 allows the change by hand, quick tasks 261128-fk7 and 261130-irc did it this way, and the writer verb would
   hit the ask rule for it in `.claude/settings.json`.
2. Run the file checks of `<verify>` up to and including `normalize-test-command`, plus
   `mise x -- ./gradlew checkGsdConfigPolicy --console=plain`. Then run, as a command of its own,
   `git diff --numstat fedc2c2 -- .planning/config.json governance/gsd-config-policy.json`: it must print one line per
   file, each starting with `1` and `1` (one line added, one removed). Commit both files together:
   `chore(quick-261202-eop): run the build-logic TestKit suite in the GSD test gate`. Commit before step 4, because
   `scripts/qodana.sh` analyses the committed HEAD.
3. Prepare: `rm -rf build/gsd-gate && mkdir -p build/gsd-gate`. Use an own Qodana work directory, because quick tasks
   261202-dsd and 261202-edw may run Qodana at the same time (skill section 3): export
   `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/quick-261202-eop/qodana"` and create it with `mkdir -p`.
4. Run the gate exactly as post-merge gate Step B does, in one shell that defines `gsd_run` with the standard resolver
   and exports `QODANA_WORK_DIR`: resolve `TEST_CMD` with `gsd_run query config-get workflow.test_command --raw`, pass
   it through `gsd_run query normalize-test-command "$TEST_CMD" --cwd .`, resolve the limit with
   `gsd_run query config-get workflow.test_gate_timeout --raw`, take `date +%s`, run
   `gsd_run run-with-timeout "<limit>" -- bash -c "$TEST_CMD"` with all output in `build/gsd-gate/test-gate.log`, then
   write `exit=<status>`, `seconds=<elapsed whole seconds>` and `date=<date +%F>` into
   `build/gsd-gate/test-gate-result.txt`. Start it with the Bash tool's `run_in_background: true` and wait for the
   completion notification (skill section 4; no wait loop next to it). Print only the outcome lines of the two tasks
   `:build-logic:functionalTest` and `:command-service:integrationTest`, the `BUILD SUCCESSFUL in` and
   `actionable tasks` lines and the last 20 log lines.
5. Measure the Gradle part of the gate on the same tree. Run each command from the worktree root with
   `--console=plain`, take `date +%s` before and after, write all output to the named log under `build/gsd-gate/`,
   require exit 0, and append `<name>_seconds=<whole seconds>` to `build/gsd-gate/cost.txt`:
   a. `replay`: `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain` into
      `replay.log`. The suite must report UP-TO-DATE.
   b. `old`: the previous Gradle part, written with the exclusion first,
      `mise x -- ./gradlew -x :build-logic:functionalTest build :command-service:integrationTest --rerun --console=plain`.
      Run it once untimed (it fills the configuration cache entry for that command line), then timed into `old.log`.
   c. `cache`: delete the suite's outputs, `rm -rf build-logic/build/test-results/functionalTest build-logic/build/reports/tests/functionalTest`,
      then run the command of (a) into `cache.log`. The suite must report FROM-CACHE.
   d. `real`: the command of (a) with `:build-logic:functionalTest --rerun` appended before `--console=plain`, into
      `real.log`. The suite must execute (its outcome line has no suffix). It takes several minutes; run it in the
      foreground with a 600000 ms tool timeout, or in the background as skill section 4 says if it can outlast that.
6. Failure handling. Never change product code, tests or a configured value to make a run pass, and never raise the
   2700-second limit. If a test of the TestKit suite or the integration suite fails, run the same command once more and
   record both outcomes; a pass on the second run is a flake sample, which is the new revisit trigger, so the SUMMARY
   names the test. If it fails twice, if Qodana reports a finding (exit 255) or if the gate times out (exit 124), stop
   and report the plan as blocked with the failing task, test or finding as the deviation.
7. In the SUMMARY, record: the gate exit, seconds and the outcome lines of both tasks; the `BUILD SUCCESSFUL in` and
   `actionable tasks` lines of the gate and of every measurement; the four `*_seconds` values with the differences
   real minus old, replay minus old and cache minus old; and whether other agents' Gradle or Qodana work ran at the same
   time.
  </action>
  <verify>
    <automated>NEW='mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh' && node -e 'const fs=require("fs"),{isDeepStrictEqual:eq}=require("util");const want=process.argv[1],c=".planning/config.json",p="governance/gsd-config-policy.json";const raw=fs.readFileSync(c,"utf8"),cfg=JSON.parse(raw),pol=JSON.parse(fs.readFileSync(p,"utf8"));if(JSON.stringify(cfg,null,2)+"\n"!==raw)throw new Error(c+": not in the form the GSD config writer produces");for(const [f,d] of [[c,cfg],[p,pol]])if(d.workflow.test_command!==want)throw new Error(f+": workflow.test_command");if(Object.keys(cfg.workflow).join()!==Object.keys(pol.workflow).join())throw new Error("workflow key order differs");if(!eq(cfg,pol))throw new Error("config and policy differ");console.log("ok")' "$NEW" && test "$(gsd_run query config-get workflow.test_command --raw)" = "$NEW" && test "$(gsd_run query config-get workflow.build_command --raw)" = 'mise x -- ./gradlew assemble --console=plain' && test "$(gsd_run query config-get workflow.test_gate_timeout --raw)" = '2700' && test "$(gsd_run query normalize-test-command "$NEW" --cwd .)" = "$NEW" && grep -qx 'exit=0' build/gsd-gate/test-gate-result.txt && test "$(sed -n 's/^seconds=//p' build/gsd-gate/test-gate-result.txt)" -lt 2700 && grep -Eqx '> Task :build-logic:functionalTest( UP-TO-DATE| FROM-CACHE)?' build/gsd-gate/test-gate.log && grep -qx '> Task :command-service:integrationTest' build/gsd-gate/test-gate.log && grep -qx '> Task :build-logic:functionalTest UP-TO-DATE' build/gsd-gate/replay.log && grep -qx '> Task :build-logic:functionalTest FROM-CACHE' build/gsd-gate/cache.log && grep -qx '> Task :build-logic:functionalTest' build/gsd-gate/real.log && grep -q 'BUILD SUCCESSFUL' build/gsd-gate/old.log && test "$(grep -Ec '^(old|replay|cache|real)_seconds=[0-9]+$' build/gsd-gate/cost.txt)" -ge 4 && mise x -- ./gradlew checkGsdConfigPolicy --console=plain  # chain exit status; at fedc2c2 the node check throws ".planning/config.json: workflow.test_command" and build/gsd-gate/ does not exist [HEAD=1 EXPECT==0]</automated>
  </verify>
  <done>Both JSON files carry the new `workflow.test_command`, are equal as parsed documents and differ from `fedc2c2` in one line each; `config-get` and `normalize-test-command` return the new command, the build command and the 2700-second limit are unchanged; the gate run through `run-with-timeout` exits 0 in under 2700 seconds with `:build-logic:functionalTest` in its task list and `:command-service:integrationTest` executed; the suite reports UP-TO-DATE, FROM-CACHE and executed in the three measurement logs; the four cost values are in `build/gsd-gate/cost.txt` and the SUMMARY; `checkGsdConfigPolicy` passes; both files are committed together.</done>
</task>

<task type="auto">
  <name>Task 2: Record the decision, its measured cost and the new revisit trigger in ADR-0004</name>
  <files>docs/adr/0004-gsd-configuration.md</files>
  <precondition>Task 1 is committed and `build/gsd-gate/test-gate-result.txt` and `build/gsd-gate/cost.txt` hold the values its verify requires.</precondition>
  <read_first>
    - docs/adr/0004-gsd-configuration.md (the whole file)
    - build/gsd-gate/test-gate-result.txt, build/gsd-gate/cost.txt, build/gsd-gate/test-gate.log (the `:build-logic:functionalTest` outcome line)
    - docs/adr/0010-test-levels-as-jvm-test-suites.md (lines 106-192: the amendments of 2026-12-01 and 2026-12-02), read only
  </read_first>
  <action>
Records the author decision of 2026-12-02 (DOC-03; AIDEV-05 asks for the reason of a non-obvious key in this ADR).

Writing rules: hard-wrap prose at 120 columns or fewer (Prettier runs with `proseWrap: preserve`); plain declarative
English in the file's tone; fix any Vale error or warning by rewording, never by disabling a rule. Prettier aligns the
continuation lines of two-digit list items to the four-column marker; if `spotlessCheck` reports the ADR, run
`mise x -- ./gradlew spotlessApply --console=plain` and check the wrap again. Values: from
`build/gsd-gate/test-gate-result.txt` take S (`seconds=`) and D (`date=`); from `build/gsd-gate/cost.txt` take O
(`old_seconds`), P (`replay_seconds`), C (`cache_seconds`) and R (`real_seconds`); from `test-gate.log` take the
outcome of `:build-logic:functionalTest` (no suffix: "executed"; FROM-CACHE: "loaded from the build cache";
UP-TO-DATE: "up to date"). Where a difference is zero or negative, write "no measurable time" instead of a number.

1. Front matter: `date` becomes D; `status` and `decision-makers` stay.
2. Considered Options:
   a. Rewrite item 6 in place and keep its number, so the existing reference to options 14 to 18 stays valid. It now
      rejects the old exclusion. Open it with exactly "6. Keeping `:build-logic:functionalTest` out of the test
      command," and say: that was the decision until 2026-12-02, taken while the serial suite took about nine minutes
      (quick task 261125-bha); the gate excluded the suite with `-x :build-logic:functionalTest` and left it to CI's
      `functional-test` job, so a wave that breaks a convention plugin end to end merged and showed only after the push.
   b. Append item 23: `:build-logic:functionalTest --rerun` in the test command. Every gate would pay a real run of the
      suite (R instead of P seconds for the Gradle part), although its fixtures race no server and its cache entries
      belong to one checkout.
   c. Append item 24: a path filter in the gate, such as CI's `scripts/ci/functional-test-inputs.sh`. Gradle's
      up-to-date check and build cache already skip an unchanged suite, from the inputs the task declares, and GSD runs
      one command string per gate.
3. Section "Decision: the execute-phase gates run the Gradle build":
   a. The `workflow.test_command` bullet gets the new command on its own line (break after "is").
   b. After the sentence saying that CI makes the same change in its `integration-test` and `compose-smoke` jobs, add a
      paragraph (or two) opening exactly "The build-logic TestKit suite joins the test gate (quick task 261202-eop,
      author decision of 2026-12-02)." It states:
      - the command drops only the exclusion of the suite, and `build` reaches the suite because `courses.root` makes
        the root `check` depend on the `check` of the included `build-logic`; `--rerun` stays on
        `:command-service:integrationTest` alone;
      - why now: the revisit trigger about the suite's speed fired. Since the
        [ADR-0010](0010-test-levels-as-jvm-test-suites.md) amendment of 2026-12-02 the suite runs in four forks,
        locally 3 minutes 41 seconds with a cold TestKit home and 3 minutes 51 seconds with a warm one, and a wave that
        breaks a convention plugin end to end now fails the gate after the merge instead of CI's `functional-test` job
        after the push;
      - the cost, as one sentence of exactly this shape: "Measured on D with unchanged inputs, the Gradle part of the
        gate took O seconds without the suite, P seconds with it up to date, C seconds with it loaded from the build
        cache and R seconds with it executed." Then: a gate pays the real run only after a wave that changes an input
        of the suite (the `build-logic` sources, the version catalog, the Gradle version, or a repository file that
        `functionalTest` declares as an input); every other gate replays it;
      - the replay is the checkout's own: the Test task passes absolute paths of the checkout as the system properties
        `buildLogic`, `repoRoot` and `catalog`, and Gradle's guide
        [Caching Java projects](https://docs.gradle.org/current/userguide/caching_java_projects.html) states that an
        absolute path in a system property breaks the relocatability of a test task. The suite's cache entries
        therefore belong to one checkout path, and the gate in the main checkout replays only its own earlier pass for
        the same inputs, never a pass from an executor worktree;
      - why `--rerun` is not extended to the suite (option 23): unlike the command service's suite, the fixtures race
        no server whose timing lies outside the task inputs, and a forced run would add R minus P seconds to every gate;
      - CI is unchanged: the `functional-test` job, its four forks, its skip rule in `scripts/ci/functional-test-inputs.sh`
        and the `build` job's exclusion of the suite stay as ADR-0010 records them; the gate checks the merged tree
        locally and the CI job checks the pull request.
   c. The "What the test gate covers" paragraph: say that root `check` also reaches the `check` of the included
      `build-logic` with its TestKit suite, and make its coverage sentence read "The test gate therefore covers CI's
      `build`, `integration-test`, `functional-test` and `qodana` jobs together, except `checkDependencyLicences`,
      which CI's `build` job names explicitly and `check` does not include." Remove the two-item list that follows it
      (its first item now sits in that sentence; its second item, the TestKit suite, no longer applies). Keep the
      Docker sentence after it.
   d. Timeouts: after the item measured on 2026-11-28, add an item: "Measured on D, the configured command ran through
      `run-with-timeout` as the gates run it and exited 0 in S seconds, with `:build-logic:functionalTest` <outcome>
      and Qodana included, so the 2700-second limit still fits."
4. Consequences: add a bullet that a gate after a wave that changes an input of the build-logic TestKit suite runs the
   suite, about R minus O seconds more for the Gradle part, that every other gate replays it (P minus O and C minus O
   seconds), and that the gate now also covers CI's `functional-test` job.
5. "When to revisit", the gate-commands bullet: replace the trigger about the suite's speed, together with its
   parenthesis about the four forks of the ADR-0010 amendment, by "when the build-logic TestKit suite proves flaky in
   a gate or slows waves noticeably (it joined the gate on 2026-12-02, quick task 261202-eop)". Keep every other
   trigger of that bullet.
6. Change nothing else. Run the checks of `<verify>`, then commit:
   `docs(quick-261202-eop): record the TestKit suite in the GSD test gate in ADR-0004`.
  </action>
  <verify>
    <automated>a=docs/adr/0004-gsd-configuration.md && NEW='mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh' && S="$(sed -n 's/^seconds=//p' build/gsd-gate/test-gate-result.txt)" && D="$(sed -n 's/^date=//p' build/gsd-gate/test-gate-result.txt)" && O="$(sed -n 's/^old_seconds=//p' build/gsd-gate/cost.txt)" && P="$(sed -n 's/^replay_seconds=//p' build/gsd-gate/cost.txt)" && C="$(sed -n 's/^cache_seconds=//p' build/gsd-gate/cost.txt)" && R="$(sed -n 's/^real_seconds=//p' build/gsd-gate/cost.txt)" && test -n "$S" && test -n "$D" && test -n "$O" && test -n "$P" && test -n "$C" && test -n "$R" && J="$(tr '\n' ' ' < "$a" | tr -s ' ')" && test "$(grep -c -F -- "$NEW" "$a")" -ge 1 && test "$(grep -c -F 'gradlew build -x :build-logic:functionalTest' "$a")" -eq 0 && test "$(grep -c -F '6. Including `:build-logic:functionalTest` in the test command' "$a")" -eq 0 && test "$(grep -c -F '6. Keeping `:build-logic:functionalTest` out of the test command' "$a")" -ge 1 && test "$(grep -c -F 'which CI runs in its `functional-test` job' "$a")" -eq 0 && test "$(grep -c -F 'becomes fast enough to join the test gate' "$a")" -eq 0 && test "$(awk '/^## Considered Options/{f=1;next} /^## Decision Outcome/{f=0} f && /^[0-9]+\. /' "$a" | wc -l)" -ge 24 && test "$(grep -c -F '261202-eop' "$a")" -ge 1 && test "$(grep -c -F ':build-logic:functionalTest --rerun' "$a")" -ge 1 && test "$(grep -c -F 'scripts/ci/functional-test-inputs.sh' "$a")" -ge 1 && test "$(grep -c -F 'https://docs.gradle.org/current/userguide/caching_java_projects.html' "$a")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F 'The build-logic TestKit suite joins the test gate (quick task 261202-eop')" -ge 1 && test "$(printf '%s' "$J" | grep -c -F '`integration-test`, `functional-test` and `qodana` jobs')" -ge 1 && test "$(printf '%s' "$J" | grep -c -F 'proves flaky in a gate')" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "Measured on $D with unchanged inputs")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "took $O seconds without the suite")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "$P seconds with it up to date")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "$C seconds with it loaded from the build cache")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "$R seconds with it executed")" -ge 1 && test "$(printf '%s' "$J" | grep -c -F "exited 0 in $S seconds")" -ge 1 && test "$(sed -n 's/^date: "\(.*\)"$/\1/p' "$a")" = "$(date +%F)" && test "$(awk 'length>120 && !/^\|/' "$a" | wc -l)" -le 1 && mise x -- vale --no-global --config .vale.ini "$a" | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude "$a" && mise x -- editorconfig-checker "$a" && mise x -- ./gradlew checkAdrs checkGsdConfigPolicy :tooling:architecture:architectureTest spotlessCheck --console=plain  # chain exit status; at fedc2c2: new command 0, old command 1, old option 6 1, new option 6 0, old coverage list item 1, old revisit trigger 1, options 22, 261202-eop 0, functionalTest --rerun 0, skip-script name 0, Gradle guide URL 0, every joined-text phrase 0, date 2026-11-30, long non-table lines 2 (line 200 shrinks to about 110 columns with the new command, line 266 stays), Vale clean [HEAD=1 EXPECT==0]</automated>
  </verify>
  <done>ADR-0004 carries the new gate command, the dated decision paragraph (why now, cost in the prescribed sentence, per-checkout cache entries with the Gradle guide link, why no `--rerun`, CI unchanged), the one-exception coverage sentence that now includes CI's `functional-test` job, the rewritten option 6, options 23 and 24, a dated gate measurement under Timeouts, a Consequences bullet and the new revisit trigger; the front matter date is today; Vale shows 0 errors and 0 warnings; typos, editorconfig-checker, `checkAdrs`, `checkGsdConfigPolicy`, the architecture suite and `spotlessCheck` pass; the ADR is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Align the verify-touched-modules regression-gate build with the gate and run the final gates</name>
  <files>.claude/skills/verify-touched-modules/SKILL.md</files>
  <read_first>
    - .claude/skills/verify-touched-modules/SKILL.md (sections 1 and 2, lines 26-72)
  </read_first>
  <action>
Keeps the executors' pre-commit evidence in line with the gate of the author decision of 2026-12-02 (AIDEV-05; the
skill is mapped to `gsd-executor` and `gsd-code-fixer` in `agent_skills`).

1. Section 1, the bullet that begins "A change to a file that every module reads": replace its command with
   `mise x -- ./gradlew build --console=plain`, so the skill's regression-gate build stays the Gradle build of
   `workflow.test_command` (without the gate's integration re-run, as before).
2. In the same bullet, replace its last sentence (the one about the TestKit suite, section 2 and Docker) with:
   "Like the gate since 2026-12-02 (ADR-0004), the build runs the TestKit suite `:build-logic:functionalTest` through
   `:build-logic:check`: the suite executes, about four minutes in four forks, when one of its inputs changed, and is
   up to date or comes from the build cache otherwise. The build needs Docker, because `:command-service:check` runs
   inside it." Keep the list of files every module reads and the sentence about doubting the reach of a change.
3. Leave section 2 and every other section unchanged. The build-logic bullet of section 2 stays correct: its
   `:build-logic:check` runs first and the regression-gate build then finds the suite up to date.
4. Wrap at 120 columns or fewer with the bullet's two-space continuation indent.
5. Run the final gates, which are the CI lint steps for the touched files and the root tasks the skill names for them:
   the checks of `<verify>`. Then run, as a command of its own, `git diff --stat fedc2c2`: it must list exactly
   `.planning/config.json`, `governance/gsd-config-policy.json`, `docs/adr/0004-gsd-configuration.md`,
   `.claude/skills/verify-touched-modules/SKILL.md` and files under `.planning/quick/261202-eop-include-the-build-logic-testkit-suite-in/`.
   Commit: `docs(quick-261202-eop): run the TestKit suite in the regression-gate build of verify-touched-modules`.
   Do not push.
6. In the SUMMARY: a Verification list as skill section 7 asks (command verbatim, result, commit), and a note that
   `docs/tooling.md` and ADR-0010 needed no change, with the reason from the plan context.
  </action>
  <verify>
    <automated>s=.claude/skills/verify-touched-modules/SKILL.md && test "$(grep -c -F 'build -x :build-logic:functionalTest' "$s")" -eq 0 && test "$(grep -c -F 'mise x -- ./gradlew build --console=plain' "$s")" -ge 1 && test "$(grep -c -F 'The build excludes the slow TestKit suite' "$s")" -eq 0 && test "$(awk '/^## 1\./,/^## 2\./' "$s" | grep -c -F 'ADR-0004')" -ge 1 && test "$(grep -c -F 'Run the regression-gate build second' "$s")" -ge 1 && test "$(awk 'length>120' "$s" | wc -l)" -eq 0 && mise x -- typos --isolated --config _typos.toml --force-exclude "$s" docs/adr/0004-gsd-configuration.md .planning/config.json governance/gsd-config-policy.json && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- vale --no-global --config .vale.ini docs/adr/0004-gsd-configuration.md | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- ./gradlew checkAdrs checkGsdConfigPolicy :tooling:architecture:architectureTest spotlessCheck --console=plain  # chain exit status; at fedc2c2: old regression-gate command 1, new command 0, old exclusion sentence 1, ADR-0004 in section 1 0, section 2 ordering sentence 1 (stays 1), lines over 120 columns 0 [HEAD=1 EXPECT==0]</automated>
  </verify>
  <done>The skill's regression-gate build is `mise x -- ./gradlew build --console=plain`, section 1 says it runs the TestKit suite like the gate (ADR-0004), section 2 is unchanged and no line exceeds 120 columns; typos, editorconfig-checker, `reuse lint`, Vale on ADR-0004, `checkAdrs`, `checkGsdConfigPolicy`, the architecture suite and `spotlessCheck` pass; `git diff --stat fedc2c2` lists only the four files and the quick-task directory; the skill is committed; nothing is pushed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| governed configuration → gate shell | GSD runs `workflow.test_command` with `bash -c` after every wave merge and before the verifier, so the string is code executed on the author's machine |
| shared build cache → gate verdict | Checkouts and executor worktrees share one local build cache in the Gradle user home; a cached task result reaches the gate verdict as a pass |
| agent skill → executor behaviour | The verify-touched-modules skill enters every executor and code-fixer spawn and decides what evidence they gather |
| web documentation → ADR facts | The Gradle guide on caching Java projects shapes the per-checkout cache claim |

## STRIDE Threat Register

ASVS level 1, blocking threshold `high` (`workflow.security_asvs_level`, `workflow.security_block_on`).

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-eop-01 | Tampering | `workflow.test_command` in `.planning/config.json` and `governance/gsd-config-policy.json` | medium | mitigate | Task 1 node check pins the exact literal in both files, the writer form of the config file, the key order and parsed equality; `git diff --numstat fedc2c2` proves one changed line per file; `checkGsdConfigPolicy` keeps the files equal; governed paths, so the merge hook asks the author (ADR-0015) and the pull request needs `governance-approved` (ADR-0001) |
| T-eop-02 | Repudiation | Gate verdict replayed from the build cache for the TestKit suite | medium | mitigate | The suite's cache key carries absolute checkout paths (system properties `buildLogic`, `repoRoot`, `catalog`), so the main checkout replays only its own pass for identical inputs; Task 1 records the UP-TO-DATE, FROM-CACHE and executed outcomes; ADR-0004 states the reasoning, keeps `--rerun` for the race-prone integration suite and adds the revisit trigger for a flaky suite |
| T-eop-03 | Denial of service | Regression gate limit (2700 s, a timeout halts the phase) and wave duration | low | mitigate | Task 1 runs the configured command through `run-with-timeout` with the configured limit and measures a forced real run of the suite; the limit is never raised; ADR-0004 records the measurement and the revisit trigger "slows waves noticeably" |
| T-eop-04 | Elevation of privilege | `.claude/skills/verify-touched-modules/SKILL.md` (not a governed path, injected into executor spawns) | low | mitigate | Task 3 changes one command and one sentence of section 1 only, a positive guard proves section 2 unchanged, and `git diff --stat fedc2c2` limits the change set; the author reviews the skill diff in the pull request (ADR-0003) |
| T-eop-05 | Denial of service | Concurrent quick tasks 261202-dsd and 261202-edw running TestKit and Qodana at the same time | low | mitigate | Own `QODANA_WORK_DIR` under `$HOME` (skill section 3); one re-run of a failing command with both outcomes recorded; no configuration or test change on failure; the SUMMARY reports concurrent load |
| T-eop-06 | Spoofing | Web-sourced Gradle relocatability fact | low | mitigate | The claim cites the official Gradle guide URL in the ADR; the absolute-path system properties are read directly from `build-logic/build.gradle.kts`; the executor's fresh-worktree outcome is recorded |
| T-eop-07 | Information disclosure | Gate and measurement logs | low | accept | Logs stay under the git-ignored `build/gsd-gate/`, the Qodana work directory under `$HOME/.cache`; the ADR names task outcomes, dates and timings only |
| T-eop-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install in scope; the gate and checks use the tools pinned in `mise.toml` and the digest-pinned Qodana image |
</threat_model>

<verification>
- Task 1, Task 2 and Task 3 automated commands pass in the executor worktree, in order, plus the two standalone git
  commands (`git diff --numstat fedc2c2 -- .planning/config.json governance/gsd-config-policy.json` after Task 1 and
  `git diff --stat fedc2c2` after Task 3).
- No file under `build-logic/`, `scripts/`, `backend/`, `.github/` or `docs/tooling.md` changes, and ADR-0010 is
  untouched.
- Three commits on the executor branch (`chore`, `docs`, `docs`, scope `quick-261202-eop`) plus the SUMMARY; nothing is
  pushed.
</verification>

<success_criteria>
- The post-merge test gate and the regression gate run
  `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`, which
  includes `:build-logic:functionalTest`; proven by one end-to-end run as the gates run it, exit 0 under 2700 seconds.
- The suite's cost in the gate is measured as a replay (up to date and from the build cache) and as a real run, against
  the previous command, and recorded in the SUMMARY and ADR-0004.
- ADR-0004 records the decision, the cost, the per-checkout cache entries, why `--rerun` is not extended, the unchanged
  CI job and skip rule, the wider coverage and the new revisit trigger; the skill's regression-gate build matches the
  gate.
- `checkGsdConfigPolicy`, `checkAdrs`, the architecture suite, `spotlessCheck`, Vale (0 errors, 0 warnings), typos,
  editorconfig-checker and `reuse lint` pass.
</success_criteria>

<output>
Create `.planning/quick/261202-eop-include-the-build-logic-testkit-suite-in/261202-eop-SUMMARY.md` when done
</output>
