---
phase: quick-261216-anq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md
  - .planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "ADR-0033 states, once and in their current form, the five parts of how the build-logic TestKit suite runs: which pull requests skip it (the mise comparison included), how a fixture loads build-logic, the dependency caches, the four lanes and the hang diagnostics, with the Confirmation bullets and revisit criteria that ADR-0010 held for them; it supersedes the 2026-12-01 amendment and both 2026-12-02 amendments of ADR-0010"
    - "ADR-0010 no longer holds those three amendments, their five Confirmation bullets or their two More Information bullets; its D-20 bullet links ADR-0033 as the owner of how the functional-test job runs the suite; a dated update note under More Information says what moved"
    - "Every other line of ADR-0010 is unchanged: no line is added outside the D-20 bullet, the date line and the update note, and no base line outside the moved regions is lost (the 2026-11-28 and 2026-12-05 amendments, D-15 to D-22, Pros and Cons included)"
    - "Every value ADR-0033 states for a running mechanism (timeouts, watchdog delay, cache path and key inputs, artifact retention, installed tools, lane and fork counts, included-mode tests) equals the current code; any difference from the moved ADR text is reported in the SUMMARY"
    - "The todo stays in .planning/todos/pending/ with a dated note that only the Rule 2 item on .claude/CLAUDE.md remains, and .claude/CLAUDE.md is untouched (D-01 of the batch item)"
    - "The SUMMARY lists every place that cites ADR-0010 for a moved rule (ordinary artifacts and ADRs by file and line, planning-history records by count), maps every moved paragraph to its ADR-0033 part, and answers the three review questions of ADR-0029 for ADR-0033 and ADR-0010"
    - "spotlessCheck, both architecture suites, the Prettier check of the todo and the full scripts/lint.sh pass; checkAdrs reports exactly the sibling numbers 0030 to 0032 that are not yet in the tree and nothing else"
  artifacts:
    - path: "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
      provides: "The one owner of the CI execution decisions of the build-logic TestKit suite"
      contains: "functionalTestLanes"
    - path: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      provides: "The test-level decision with D-20 citing ADR-0033"
      contains: "0033-ci-execution-of-the-build-logic-testkit-suite.md"
    - path: ".planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md"
      provides: "The todo, still pending, with the note that only the CLAUDE.md item remains"
      contains: "261216-anq"
    - path: ".planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md"
      provides: "Moved-rules map, citation inventory, value check, ADR-0029 review, notes for the orchestrator, Verification"
      contains: "## Places that cite ADR-0010 for a moved rule"
  key_links:
    - from: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      to: "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
      via: "the D-20 bullet says the functional-test job runs the TestKit suite as ADR-0033 decides, and the update note names the superseded amendments"
    - from: "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
      to: ".github/workflows/ci.yml"
      via: "the job values the ADR states (30-minute job, 22-minute step, 18-minute watchdog, cache path and key inputs, install_args, artifact retention) equal the functional-test job"
    - from: "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
      to: "build-logic/build.gradle.kts"
      via: "the lanes: four single-fork lane tasks under functionalTestLanes, the included-mode classes in lane 1, the last lane running every unlisted class, functionalTest in four round-robin forks for focused runs"
    - from: ".planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md"
      to: ".github/workflows/ci.yml"
      via: "the citation inventory names each line that still cites ADR-0010 for a moved rule, so a later task repoints it"
---

<objective>
Make ADR-0010 follow Rule 1 of ADR-0029 (one purpose per artifact): move the CI execution decisions of the build-logic
TestKit suite out of ADR-0010 into the new ADR-0033, stated once in their current form, superseding the 2026-12-01
amendment and both 2026-12-02 amendments that hold them today. ADR-0010 keeps the test levels and cites ADR-0033 from
D-20. Only the Rule 1 item of the todo is in scope; the Rule 2 item (the Build Rules of `.claude/CLAUDE.md`) stays open
in the todo.

Purpose: ADR-0010 is titled after the test levels, but four amendments decide how CI runs one suite, for CI-runtime and
runner reasons. A reader who asks where the lane or skip rule is written should find one answer, and a change to it
should touch one ADR (todo `.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md`).

Output: ADR-0033, the trimmed ADR-0010, the todo with its progress note, and the SUMMARY with the moved-rules map, the
inventory of places that cite ADR-0010 for a moved rule, the value check, the ADR-0029 review and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@docs/adr/0010-test-levels-as-jvm-test-suites.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Batch decisions (from the batch item text; D-NN numbers are this plan's labels):

- D-01: Rule 1 item only. `.claude/CLAUDE.md` is not edited, and the todo stays pending with a note that only the
  CLAUDE.md item remains.
- D-02: the new ADR is `docs/adr/0033-<slug>.md`, no other number, following `docs/templates/adr.md`, stating the moved
  decisions (input skip, fixture modes and caches, lanes, hang diagnostics, mise inputs) once in their current form and
  superseding those amendments.
- D-03: ADR-0010 cites ADR-0033 from D-20.
- D-04: the SUMMARY lists every place that cites ADR-0010 for a moved rule; code comments and other documents that cite
  it are not edited here (each sibling item edits only its own ADR, its new ADR and its own todo).
- D-05: the review question of ADR-0029 is applied to the result.
- D-06: simplest first: text that stays in ADR-0010 is not reworded; Prettier is never run with `--write` on
  `.planning/` or `.claude/`; `docs/` is formatted through `spotlessApply`; `mise x -- scripts/lint.sh` must pass.

Planning decisions:

- Slug and title: `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md`, title
  `# ADR-0033: CI execution of the build-logic TestKit suite`, the todo's own name for the second decision. The body
  says that the lanes and fixture modes also serve the local `check`, which D-19 of ADR-0010 keeps.
- Status: ADR-0033 is `accepted` (it restates decisions the author already made on 2026-12-01 and 2026-12-02). ADR-0010
  stays `accepted`: `checkAdrs` knows only whole-ADR supersession (`superseded by ADR-NNNN`), so the partial
  supersession is prose: ADR-0033's More Information names the superseded amendments, and ADR-0010's update note says
  where they went.
- No `### Coming from aggregates` subsection: a tooling decision that an aggregate design would decide the same way
  (template rule), so `scripts/adr/shape-check.sh` does not apply.
- What stays in ADR-0010: D-15 to D-22 (D-20 keeps the three jobs, the `build` command with its exclusion of the suite,
  the 2026-11-25 reason for the third job and "Locally, `check` still runs it (D-19)"), the 2026-11-28 amendment (the
  `--rerun` of the command service's integration suite in two CI jobs is about the integration level, not the TestKit
  suite, and the todo does not name it), the 2026-12-05 test-fixtures amendment, every remaining Confirmation bullet,
  the Pros and Cons (the bullet "One CI job, or one job per suite" is D-20's reason) and the other More Information
  bullets.
- Where a moved sentence restates something ADR-0010 keeps (the three jobs, the `build` job's exclusion of the suite,
  local `check` running the suite), ADR-0033 cites D-19 or D-20 of ADR-0010 instead of restating it (ADR-0029 Rule 2).
  Links between the two ADRs are reason citations of records (ADR-0029 Rule 4), so they form no dependency cycle.
- Line numbers below refer to ADR-0010 at the batch base `39501581`; read them with
  `git show 39501581:docs/adr/0010-test-levels-as-jvm-test-suites.md` once the file has changed.

Moved regions of ADR-0010 at base 39501581:

| Lines   | Content                                                                                                  | Goes to (ADR-0033 part)                                  |
| ------- | -------------------------------------------------------------------------------------------------------- | -------------------------------------------------------- |
| 59-67   | D-20 bullet: only the clauses on the skip and on forks and lanes (the rest stays)                        | replaced by a link to ADR-0033                           |
| 109-142 | 2026-12-01 amendment: the input skip, its three input groups, fail-safe rule, cost                       | 1 Which runs execute the suite                           |
| 144-166 | first 2026-12-02 amendment: why the suite was serial, default and included fixture modes, cross-fork lock | 2 How a fixture loads build-logic                        |
| 168-174 | the read-only dependency cache with its accepted risk, the fixed four forks                              | 4 Dependency caches (the four: 3 Lanes)                  |
| 176-182 | the plugin-load guard and the canary test                                                                | 2 How a fixture loads build-logic                        |
| 184-201 | local and CI measurements, debug session testkit-ci-speedup-gap                                           | More Information (evidence)                              |
| 203-218 | the fixtures' own TestKit home and CI dependency cache, the results artifact                              | 4 Dependency caches (artifact: 3 Lanes or 5)             |
| 220-232 | effect of the cache on CI, debug session testkit-warm-cache-no-gain, local measurements                   | 4 (why it is kept) and More Information (numbers)        |
| 234-235 | nothing else changed                                                                                     | dropped: history                                         |
| 237-239 | opener of the later 2026-12-02 amendment                                                                 | dropped: the five parts replace it                       |
| 241-262 | the lanes                                                                                                | 3 Lanes                                                  |
| 264-276 | lane measurements                                                                                        | More Information (evidence)                              |
| 278-286 | how the CI effect is read, the reference JSON, median 393 s                                              | More Information (method for the revisit criterion)      |
| 288-295 | the cache correction (one path, lock and gc files deleted before the save)                               | 4 Dependency caches, current form only                   |
| 297-324 | the four hang-diagnostics layers, dump privacy probes, fixture daemon memory limits                       | 5 Hang diagnostics                                       |
| 326-339 | the mise inputs                                                                                          | 1 Which runs execute the suite                           |
| 341     | D-19 and the 30-minute job timeout unchanged                                                             | 5 (the job timeout in the hang budget); D-19 by citation |
| 388-401 | five Confirmation bullets (input script test, canary and guard, lane check, dump script test, mise cases) | ADR-0033 Confirmation                                    |
| 464-472 | two More Information bullets with the revisit criteria of both 2026-12-02 amendments                      | ADR-0033 More Information, each criterion once           |

Superseded intermediate states that ADR-0033 does not restate as rules (they may appear once as the reason for a
current rule): every change of `mise.toml`, `mise.lock` or `.mise` counting as an input; four round-robin forks as the
way `check` and CI run the suite; the negated cache path entries; the fixture daemon on JDK 21 in the included mode.

Current code checked at planning time (the executor re-checks each value it states):

- `.github/workflows/ci.yml` job `functional-test` (lines 189-305): `timeout-minutes: 30`; checkout `fetch-depth: 2`;
  step `Decide whether the suite must run` (id `suite-inputs`), every later step `if: steps.suite-inputs.outputs.skip
  != 'true'`; mise-action `install_args: aqua:mvdan/sh aqua:tamasfe/taplo`; TestKit cache restore of the single path
  `${{ runner.temp }}/gradle-test-kit/caches/modules-2` keyed on the version catalog, the wrapper properties,
  `platform/build.gradle.kts`, `build-logic/*.gradle.kts` and `build-logic/src/**`, with a prefix restore key; the step
  `Functional tests` with `timeout-minutes: 22`, a watchdog `--after 1080` (18 minutes) and
  `./gradlew :build-logic:functionalTestLanes`; a dump step on failure or cancellation; a delete step for lock files and
  `gc.properties` and a save step, both only on main without an exact hit. The cache comment says about 430 MB, the
  moved text says about 420 MB (422 MB left by one cold run): keep the measured value with its source and report the
  difference.
- `build-logic/build.gradle.kts` lines 248-365: `functionalTest` with `maxParallelForks = 4`; shared inputs and system
  properties for `functionalTest` and the lanes; the TestKit home from the environment or
  `build/tmp/functionalTest/work/.gradle-test-kit`; three explicit lane lists, lane 1 starting with the two
  included-mode classes; the fourth lane excludes every listed class; a configuration-time check rejects a class listed
  twice; `functionalTestLanes` depends on the four lane tasks and `check` depends on it.
- `build-logic/src/functionalTest/resources/` JUnit settings: default timeout `8 m`, thread mode `SEPARATE_THREAD`,
  thread dump on timeout enabled.

Places that cite ADR-0010 at base 39501581 (from `git grep -n -E "ADR-0010|0010-test-levels"` and
`git grep -n -E "amendments? of 2026-12-0[12]"`, outside `docs/adr/0010-*`):

- Cite a moved rule, ordinary artifacts: `.github/workflows/ci.yml` lines 9, 192, 196-198, 205, 275;
  `build-logic/build.gradle.kts` lines 254, 320, 325, 346;
  `build-logic/src/functionalTest/resources/junit-platform.properties` lines 2-3; `scripts/ci/dump-java-processes.sh`
  line 12; `scripts/ci/functional-test-inputs.sh` lines 11-12; `docs/tooling.md` lines 99-102 (and lines 102-106
  restate the TestKit home and the artifacts without a citation); `.planning/PROJECT.md` line 148 (Key Decisions row
  of the input skip); `.planning/STATE.md` line 127 (decision log); `.planning/codebase/CONCERNS.md` line 69 (rebalance
  the lanes).
- Cite a moved rule, records (ADR-0029 record class, never repointed): `docs/adr/0004-gsd-configuration.md` lines 285,
  287 and 308; `.planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md` lines 23 and 27; 53
  planning-history files under `.planning/quick/`, `.planning/phases/`, `.planning/debug/` and `.planning/todos/`
  (279 lines in the first three).
- Cite a rule that stays (not listed in the SUMMARY's moved table): `.claude/CLAUDE.md` 400 and 492, `.github/CONTRIBUTING.md`
  91, `.github/workflows/ci.yml` 95 and 126, `docs/adr/0004-gsd-configuration.md` 280 and 582, the test-fixtures
  citations in `build-logic`, and the codebase map citations in ARCHITECTURE, CONVENTIONS, STACK, STRUCTURE and TESTING.

Batch coupling: `checkAdrs` requires ADR numbers without gaps. In this item's worktree ADR-0033 exists while the sibling
items' ADR-0030 to ADR-0032 do not, so `checkAdrs` reports exactly those missing numbers until the batch merges. The
gates below accept exactly the missing sibling numbers and nothing else; the full `checkAdrs` passes only on the merged
batch, which the orchestrator checks. Item 261216-ano creates ADR-0031 only conditionally: if it does not, the merged
tree has a gap at 0031 and `checkAdrs` fails there.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): the detector over this plan body returned `detected: false`, so no
  coverage matrix (see the planner's return for the raw result).
- Assumption delta: `gsd-tools query assumption-delta scan 261216-anq --json` returned `skipped: phase_unresolved`,
  because a quick item has no ROADMAP phase section; the checkpoint does not fire.
- Schema push detection (`workflow.schema_push_detection` not set): no schema file is in scope (Markdown only), so no
  push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below.
</checkpoint_detectors>

<tasks>

<task type="tracer">
  <name>Task 1: Move the input skip end to end: ADR-0033 created with every required section, ADR-0010 citing it from D-20</name>
  <files>docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md, docs/adr/0010-test-levels-as-jvm-test-suites.md</files>
  <read_first>docs/adr/0010-test-levels-as-jvm-test-suites.md (in full), docs/templates/adr.md, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, scripts/ci/functional-test-inputs.sh (header), .github/workflows/ci.yml (job functional-test), the writing-for-readers skill</read_first>
  <action>
Prove the whole move on one part before the other four: create ADR-0033 with every section the template and
`checkAdrs` require, move the first part into it, cut that part from ADR-0010, link it from D-20 (D-02, D-03) and run
every gate the two files face.

1. Invoke the `writing-for-readers` skill and follow it for ADR-0033: write the reader line for yourself first (a
   contributor or the author who sees the `Functional tests` job skip or run in lanes and wants to know why), then the
   detail tree. ADR-0033 is a long ADR that readers skim, so its headings answer the reader's questions.
2. Create `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md` from `docs/templates/adr.md`: delete the
   template comment; front matter `status: "accepted"`, `date:` the execution day (`date +%F`), `decision-makers:` one
   item naming the repository author and the author decisions of 2026-12-01 and 2026-12-02; title
   `# ADR-0033: CI execution of the build-logic TestKit suite`. No aggregates subsection and no `### In this project`
   heading (planning decisions).
3. Context and Problem Statement: what the suite is (TestKit fixture builds that prove the convention plugins), that D-20
   of ADR-0010 gives it its own CI job and D-19 keeps it in the local `check` (link ADR-0010 as the reason, do not
   restate), and the problems the parts answer, entering through what the reader sees: the suite ran serially for
   about 14 minutes and was the longest CI job, while most pull requests cannot change its result. Write the Context so
   that Task 2 only adds the remaining problems to its list.
4. Decision Drivers that apply to the skip: the required `ci-success` context counts a job skipped as a whole as a
   failure ([ADR-0001](0001-workflow-permissions-and-required-checks.md)); fail safe, so only a proven skip skips; no
   third-party action joins the supply chain and the decision is testable locally; untrusted file names never reach the
   workflow command channel.
5. Considered Options for the skip, only those the sources weighed (base lines 109-118 and 326-336): a third-party
   paths-filter action; a job-level `if:`; a repository script over plain git (chosen); for the mise files, every change
   counting, a comparison with taplo, and the Python standard-library TOML comparison under `python3 -I` (chosen).
6. Decision Outcome, first part, a `###` subsection answering "Which runs execute the suite": merge base lines 109-142
   and 326-339 into the current form. The script, the merge commit against its first parent with `fetch-depth: 2`,
   every later step's condition so the job still ends with success, the three input groups with the mise inputs counted
   only through what the job installs and reads (the two installed tools, `min_version` and every other table that can
   change an install; the sidecar lock files under `.mise/locks` are no input), every failure of the comparison counting
   the file, the rule for a fixture that reads a new repository file, the fail-safe events, the printed reasons and the
   notice annotation, the file listing inside the workflow's stop-and-resume block with a random token, and the cost (a
   skipped pull request relies on the last push run of main; `workflow_dispatch` forces a full run). State the job's
   commands as the code holds them today and cite D-19 for the local run instead of the base sentence that no Gradle
   file changed. Add a `### Consequences` list and a `### Confirmation` list holding base bullets 388-389 and 398-401
   in their current form.
7. Pros and Cons of the Options for the skip options, and More Information: quick tasks 261201-u51 and 261202-ov2, and
   the sentence that ADR-0033 supersedes the 2026-12-01 amendment of ADR-0010 (Task 2 extends it to both 2026-12-02
   amendments).
8. ADR-0010, D-20 bullet (base lines 59-67): keep the `build` and `integration-test` commands, `ci-success`, the
   2026-11-25 reason for the third job and "Locally, `check` still runs it (D-19)." Replace the functional-test command
   and its pull-request clause with: `functional-test` runs the TestKit suite of `build-logic` as
   [ADR-0033](0033-ci-execution-of-the-build-logic-testkit-suite.md) decides. Remove the sentence on the four forks and
   the four balanced lanes. Change nothing else in the bullet.
9. ADR-0010, cut: the 2026-12-01 amendment (base lines 109-142), the mise paragraph of the later 2026-12-02 amendment
   (base lines 326-339) and the Confirmation bullets of base lines 388-389 and 398-401. Leave every other line as it is
   until Task 2; the intermediate state of the later 2026-12-02 amendment is expected.
10. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify command; fix every finding in the text,
    never with a suppression or an exclusion. Commit the two files in one commit whose subject contains `261216-anq`.
  </action>
  <verify>
    <automated>A=docs/adr/0010-test-levels-as-jvm-test-suites.md; B=docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md; BASE=$(git show 39501581:"$A") || BASE='READ OF THE BASE FAILED'; for t in tomllib stop-commands test-functional-test-inputs.sh; do a=$(grep -c -F -- "$t" "$A"); b=$(grep -c -F -- "$t" "$B" 2>/dev/null); [ "$a" = 0 ] && [ "${b:-0}" -ge 1 ] || echo "not moved: $t"; done | wc -l | tr -d ' ' # [HEAD=3 EXPECT==0 @39501581]; grep -c -F '0033-ci-execution-of-the-build-logic-testkit-suite.md' "$A" # [HEAD=0 EXPECT>=1 @39501581]; grep -c '^Amendment of 2026-12-01' "$A" # [HEAD=1 EXPECT==0 @39501581]; grep -c -E '^Amendment of 2026-1(1-28|2-05)' "$A" # [HEAD=2 EXPECT==2 @39501581 GUARD MUTATION: delete the heading of the 2026-11-28 or the 2026-12-05 amendment]; grep -c -F 'checkTestFixtures' "$A" # [HEAD=5 EXPECT==5 @39501581 GUARD MUTATION: delete a checkTestFixtures sentence of the 2026-12-05 amendment]; awk 'NR==FNR {b[$0]=1; next} /^date: /{next} /^- \*\*Parallel CI jobs \(D-20\)/{d=1} /^- \*\*Shared infrastructure/{d=0} /^- The update of /{u=1} !d && !u && NF && !($0 in b) {print "new " FNR ": " $0}' <(printf '%s\n' "$BASE") "$A" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: reword a kept line of ADR-0010 outside D-20]; awk 'NR==FNR {f[$0]=1; next} /^date: /{next} /^- \*\*Parallel CI jobs \(D-20\)/{s=1} /^- \*\*Shared infrastructure/{s=0} /^Amendment of 2026-12-01/{s=1} /^Amendment of 2026-12-05/{s=0} /^- `scripts\/ci\/test-functional-test-inputs\.sh`, run by/{s=1} /^- `TestFixturesCheckFunctionalTest`/{s=0} /^- The amendment of 2026-12-02 \(quick task 261201-x4k\)/{s=1} /^- The amendment of 2026-12-05 \(quick task 261205-k9d\)/{s=0} !s && NF && !($0 in f) {print "lost " FNR ": " $0}' "$A" <(printf '%s\n' "$BASE") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: delete a kept line of ADR-0010]; rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain; for n in 0030 0031 0032; do find docs/adr -name "$n-*.md" | grep -q . || printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' "$n"; done | diff - build/reports/governance/adrs.txt && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles</automated>
  </verify>
  <done>
ADR-0033 exists with front matter, title, Context, Decision Drivers, Considered Options, Decision Outcome (first part,
Consequences, Confirmation), Pros and Cons and More Information; ADR-0010's D-20 links it and no longer holds the skip,
the mise paragraph or their two Confirmation bullets; the diff of the `checkAdrs` report against the missing sibling
numbers is empty; spotlessCheck, both architecture suites and the five lint steps passed on the committed content; the
commit holds exactly the two ADR files.
  </done>
</task>

<task type="auto">
  <name>Task 2: Move the fixture modes, dependency caches, lanes and hang diagnostics, and finish both ADRs</name>
  <files>docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md, docs/adr/0010-test-levels-as-jvm-test-suites.md</files>
  <read_first>git show 39501581:docs/adr/0010-test-levels-as-jvm-test-suites.md (lines 144-341, 388-401, 464-477), .github/workflows/ci.yml (job functional-test), build-logic/build.gradle.kts (lines 230-365), build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt (class KDoc and the failing-run helper), the JUnit settings file under build-logic/src/functionalTest/resources/, the header of the dump script in scripts/ci/</read_first>
  <action>
Move the four remaining parts into ADR-0033 in their current form, so ADR-0033 owns the whole CI execution of the suite
and ADR-0010 keeps only the test levels (D-02, D-03, D-06).

1. ADR-0033 Decision Outcome: open it with its top level, the five parts in one short list (which runs execute the suite,
   how a fixture loads build-logic, the lanes, the dependency caches, the hang diagnostics), then one `###` subsection
   per part after the first, each opening with its own top level before details (the detail tree of the
   writing-for-readers skill). Extend the Context's list of problems, the Decision Drivers (no test may pass because
   the plugin is loaded differently; diagnostics never hold system properties, the environment or a heap dump) and the
   Considered Options with the options the sources weighed: every fixture including build-logic as a build (serial)
   against the plugin classpath from a frozen jar with an included mode for the tests whose subject is the included
   build; a private copy of build-logic against the JDK mismatch through `.java-version` for the daemon-JVM test; a
   fixed number of forks against a share of the processors; four round-robin forks, one lane plus three forks, one
   lane plus four forks and four explicit longest-first lanes; keeping or dropping the CI dependency cache whose effect
   is small. Add the Pros and Cons of those options.
2. Part "How a fixture loads build-logic" from base lines 144-166 and 176-182: why the fixtures were serial, the default
   mode from the frozen jar written by the sync task before any functional-test task starts (with the `@Classpath`
   argument provider that orders it), the included mode for the tests whose subject is the included build (name them
   as the code does today and check the count), the JDK mismatch test in the default mode (author decision of
   2026-12-02, over the private copy), the exclusive cross-fork file lock of every included-mode run, the plugin-load
   guard of the fixture's failing-run helper and the canary test.
3. Part "The lanes" from base lines 241-262 and the fixed-four sentence of lines 173-174: why round-robin dealing
   leaves one fork last, the worker lease per test JVM (`--max-workers`, four on the 4-vCPU runner), the lifecycle task
   `functionalTestLanes` over four single-fork lane tasks, the longest-first lists in `build-logic/build.gradle.kts`,
   lane 1 holding the two included-mode classes, the last lane running every unlisted class, the configuration-time
   rejection of a class listed twice, `functionalTest` in four round-robin forks for focused `--tests` runs and outside
   `check`, the inputs and properties declared once for all five tasks, and the XML results artifact with one directory
   per lane. Cite D-20 for the `build` job's exclusion of the suite instead of restating it. The model predictions (374,
   416, 261 and 218 to 219 seconds) stay beside the choice as predictions.
4. Part "The dependency caches" from base lines 168-174, 203-232 and 288-295, current form only: every fixture build
   reads the outer Gradle home's caches read-only (the halved cold suite, Gradle's advice and the risk the author
   accepted, the one-line revert); the TestKit home handed to the test JVM through an `@Internal` argument provider, set
   from the environment on CI and otherwise one shared home under `build-logic/build/tmp/functionalTest/work`; on CI the
   restore of the single `caches/modules-2` path, the key inputs and the prefix restore key, the deletion of lock files
   and `gc.properties` before a save, the save only from a passing main run without an exact hit, the entry size and
   the 10 GB budget it shares, the mirror init script kept out of the TestKit home; and why the cache is kept although
   it saves the runner little (it spares Maven Central about 400 MB per run).
5. Part "Hang diagnostics" from base lines 297-324 and 341: the four layers (the default JUnit timeout of 8 minutes in a
   separate thread with a thread dump, derived from the largest single test of 152.6 and 161 seconds; the 22-minute step
   timeout inside the 30-minute job; the watchdog that runs the dump script once after 18 minutes; the dump step on a
   failure or cancellation and the diagnostics artifact kept 7 days), what the dump script writes and never writes, the
   in-progress binary results that show which lane hung, the probes that found no environment value in any dump, and
   the fixture daemon memory limits that stay with their measured 77 percent and the 85 percent revisit threshold. Keep
   every derived bound beside the values measured against it (template rule).
6. ADR-0033 Consequences, Confirmation (add base bullets 390-397 in their current form, after the two from Task 1) and
   More Information: the evidence condensed from base lines 184-201, 220-232 and 264-276 (local serial and parallel
   runs, the CI windows, debug sessions `testkit-ci-speedup-gap` and `testkit-warm-cache-no-gain`); the method of base
   lines 278-286 for reading the CI effect, with the reference JSON path and the 393-second median, and that no CI
   number for the lanes is recorded; the quick tasks 261201-x4k, 261202-dsd and 261202-ov2; the revisit criteria of
   base lines 464-472, each stated once (the cache drop criterion appears twice in the base); and the full supersession
   sentence naming the 2026-12-01 amendment and both 2026-12-02 amendments of ADR-0010. Where a revisit criterion names
   the superseded four forks, state it for the mechanism that exists now only when the base text supports it, otherwise
   keep it for the four round-robin forks of `functionalTest`, and report the choice in the SUMMARY.
7. Current form: state every value as the code holds it today (the context lists the values checked at planning time).
   Where the moved ADR text and the code differ, state the code, or a measured value with its source, and record the
   difference for the SUMMARY. Do not change any decision.
8. ADR-0010: cut what remains of the moved regions (base lines 144-324 and 341 with the opener of base lines 237-239,
   the Confirmation bullets of base lines 390-397, the More Information bullets of base lines 464-472); set the front
   matter `date:` to the execution day; append, as the last bullet of More Information, an update note in the file's
   style: "The update of <day> (quick task 261216-anq) changed no decision." followed by one or two sentences saying
   that the decisions of the 2026-12-01 amendment and both 2026-12-02 amendments on how CI runs the TestKit suite of
   `build-logic` moved to ADR-0033, which supersedes them, because they change for CI-runtime reasons and not for
   test-level reasons (ADR-0029, Rule 1). Reword nothing else (D-06).
9. Run `mise x -- ./gradlew spotlessApply --console=plain` and the verify command, fix findings in the text, and commit
   the two files in one commit whose subject contains `261216-anq`.
  </action>
  <verify>
    <automated>A=docs/adr/0010-test-levels-as-jvm-test-suites.md; B=docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md; BASE=$(git show 39501581:"$A") || BASE='READ OF THE BASE FAILED'; for t in syncPluginUnderTest runAndFail GRADLE_RO_DEP_CACHE COURSES_TESTKIT_DIR functionalTestLane1 dump-java-processes MaxMetaspaceSize junit-platform.properties functional-test-results; do a=$(grep -c -F -- "$t" "$A"); b=$(grep -c -F -- "$t" "$B" 2>/dev/null); [ "$a" = 0 ] && [ "${b:-0}" -ge 1 ] || echo "not moved: $t"; done | wc -l | tr -d ' ' # [HEAD=9 EXPECT==0 @39501581]; grep -c -E '^(Amendment of 2026-12-0[12]|Second amendment of 2026-12-02)' "$A" # [HEAD=3 EXPECT==0 @39501581]; grep -c -F 'functionalTestLanes' "$A" # [HEAD=5 EXPECT==1 @39501581]; grep -c -F '261216-anq' "$A" # [HEAD=0 EXPECT>=1 @39501581]; grep -c "^date: \"$(date +%F)\"$" "$A" # [HEAD=0 EXPECT==1 @39501581]; grep -c "^date: \"$(date +%F)\"$" "$B" # [HEAD=error:2 EXPECT==1 @39501581]; grep -c -F '261201-x4k' "$B" # [HEAD=error:2 EXPECT>=1 @39501581]; grep -c -E '^Amendment of 2026-1(1-28|2-05)' "$A" # [HEAD=2 EXPECT==2 @39501581 GUARD MUTATION: delete the heading of the 2026-11-28 or the 2026-12-05 amendment]; grep -c -F 'checkTestFixtures' "$A" # [HEAD=5 EXPECT==5 @39501581 GUARD MUTATION: delete a checkTestFixtures sentence of the 2026-12-05 amendment]; awk 'NR==FNR {b[$0]=1; next} /^date: /{next} /^- \*\*Parallel CI jobs \(D-20\)/{d=1} /^- \*\*Shared infrastructure/{d=0} /^- The update of /{u=1} !d && !u && NF && !($0 in b) {print "new " FNR ": " $0}' <(printf '%s\n' "$BASE") "$A" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: reword a kept line of ADR-0010 outside D-20 and the update note]; awk 'NR==FNR {f[$0]=1; next} /^date: /{next} /^- \*\*Parallel CI jobs \(D-20\)/{s=1} /^- \*\*Shared infrastructure/{s=0} /^Amendment of 2026-12-01/{s=1} /^Amendment of 2026-12-05/{s=0} /^- `scripts\/ci\/test-functional-test-inputs\.sh`, run by/{s=1} /^- `TestFixturesCheckFunctionalTest`/{s=0} /^- The amendment of 2026-12-02 \(quick task 261201-x4k\)/{s=1} /^- The amendment of 2026-12-05 \(quick task 261205-k9d\)/{s=0} !s && NF && !($0 in f) {print "lost " FNR ": " $0}' "$A" <(printf '%s\n' "$BASE") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: delete a kept line of ADR-0010]; rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain; for n in 0030 0031 0032; do find docs/adr -name "$n-*.md" | grep -q . || printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' "$n"; done | diff - build/reports/governance/adrs.txt && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles</automated>
  </verify>
  <done>
ADR-0033 holds all five parts, the options weighed for each, the Consequences, the seven moved Confirmation bullets,
the evidence, the revisit criteria once each and the supersession of the three amendments; ADR-0010 holds none of the
moved regions, its date is the execution day and its last More Information bullet is the update note; no other line of
ADR-0010 changed; every command above passed on the committed content; the commit holds exactly the two ADR files.
  </done>
</task>

<task type="auto">
  <name>Task 3: Keep the todo pending with its progress note and write the SUMMARY with the citation inventory and the ADR-0029 review</name>
  <files>.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md, .planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md</files>
  <read_first>.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (section Confirmation), the verify-touched-modules skill (section 7, what to report)</read_first>
  <action>
Close out the Rule 1 item without closing the todo (D-01), give a later task the exact places to repoint (D-04), and
apply the review question of ADR-0029 (D-05).

1. Todo: leave it in `.planning/todos/pending/` and leave its front matter, Problem and Solution as they are. Append a
   section `## Status` with one dated paragraph: on the execution day quick task 261216-anq did the Rule 1 item;
   [ADR-0033](../../../docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md) states the CI execution of the
   TestKit suite in its current form and supersedes the three amendments, and ADR-0010 cites it from D-20; only the
   Rule 2 item on the Build Rules of `.claude/CLAUDE.md` remains. Do not edit `.claude/CLAUDE.md`. Check the file with
   Prettier in check mode only (the verify command).
2. SUMMARY sections, in this order:
   - `## Moved rules`: one row per moved region of the context table (base lines, content, ADR-0033 part or "dropped:
     history" with the reason), so a reader can check that every rule landed once.
   - `## Places that cite ADR-0010 for a moved rule`: rerun both `git grep` commands of the context on the final tree,
     read each hit in its context, and list every ordinary artifact and every ADR that cites ADR-0010 for a moved rule
     by file and line, with the ADR-0033 part it should cite instead. Then one line for the planning-history records
     with their file count, saying that records keep their citations (ADR-0029 Rule 4). Note that `docs/tooling.md`
     lines 99-106 also restate rules ADR-0033 now owns (its own todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`).
   - `## Current-form differences`: every value where the moved ADR text and the code differed, and every revisit
     criterion restated for the lanes or kept for `functionalTest`, each with what ADR-0033 now says; "none" if none.
   - `## ADR-0029 review`: the three yes-or-no questions of ADR-0029's Confirmation answered for ADR-0033 and for the
     changed ADR-0010, one line each with its reason; a "no" is a finding to report, not to fix beyond this item. No
     verdict on whether a text is clear: the author alone confirms that.
   - `## Notes for the orchestrator`: the `checkAdrs` batch coupling of the context (the gap that remains if ADR-0031
     is not created), and any finding outside this item's scope.
   - `## Verification`: in the format of section 7 of the verify-touched-modules skill, every command run on the final
     commit with its result.
3. Run the verify command, then commit the two files in one commit whose subject contains `261216-anq`.
  </action>
  <verify>
    <automated>T=.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md; S=.planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md; test -f "$T" && test ! -e .planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md && awk '/^## Status/{f=1} f' "$T" | grep -c -F '261216-anq' # [HEAD=0 EXPECT>=1 @39501581]; awk '/^## Status/{f=1} f' "$T" | grep -c -F '.claude/CLAUDE.md' # [HEAD=0 EXPECT>=1 @39501581]; for f in .github/workflows/ci.yml build-logic/build.gradle.kts junit-platform.properties scripts/ci/dump-java-processes.sh scripts/ci/functional-test-inputs.sh docs/tooling.md docs/adr/0004-gsd-configuration.md .planning/PROJECT.md .planning/STATE.md .planning/codebase/CONCERNS.md; do grep -q -F -- "$f" "$S" || echo "missing: $f"; done | wc -l | tr -d ' ' # [HEAD=10 EXPECT==0 @39501581]; for h in '## Moved rules' '## Places that cite ADR-0010 for a moved rule' '## Current-form differences' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=6 EXPECT==0 @39501581]; D=$(git diff --name-only 39501581 HEAD -- .claude/CLAUDE.md) || D='READ OF THE DIFF FAILED'; printf '%s\n' "$D" | grep -c . # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: edit .claude/CLAUDE.md in a commit of this item]; L=$(git log --format= --name-only --grep=261216-anq 39501581..HEAD) || L='READ OF THE LOG FAILED'; printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0010-test-levels-as-jvm-test-suites\.md|docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite\.md|\.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029\.md|\.planning/quick/261216-anq-[^/]+/261216-anq-SUMMARY\.md|\.planning/quick/261216-an[o-s]-[^/]+/261216-an[o-s]-PLAN\.md|\.planning/quick-batches/261216-ann/.*' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: commit a file outside the four planned files under a 261216-anq subject]; rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain; for n in 0030 0031 0032; do find docs/adr -name "$n-*.md" | grep -q . || printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' "$n"; done | diff - build/reports/governance/adrs.txt && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$T" && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
  </verify>
  <done>
The todo is still pending, holds the dated Status note naming quick task 261216-anq and the open CLAUDE.md item, and
passes the Prettier check; the SUMMARY has the six sections, the inventory names every file of the context list that
still cites ADR-0010 for a moved rule, and the ADR-0029 review answers three questions for each of the two ADRs; only
the four planned files changed in this item's commits, `.claude/CLAUDE.md` is untouched, and the full `scripts/lint.sh`
passed on the final commit.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR-0010 text to ADR-0033 | Restating three amendments in one current form can change a decision without anyone choosing it |
| executor worktree to sibling items | Five items of batch 261216-ann edit ADRs in parallel; this item must touch only its own files |
| documentation to the public repository | Both ADRs and the SUMMARY become public on merge |
| executor shell to the npm registry | The Prettier check runs the catalog's Prettier through `npx` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-anq-01 | Tampering | ADR-0033 restatement | medium | mitigate | The moved-terms gates of Tasks 1 and 2 require each moved mechanism in ADR-0033 and none in ADR-0010; every stated value is re-checked against `ci.yml`, `build-logic/build.gradle.kts` and the JUnit settings, differences are reported in `## Current-form differences`, and `## Moved rules` maps every moved region, so a dropped or altered rule is visible to the author's review |
| T-261216-anq-02 | Tampering | ADR-0010 kept text | medium | mitigate | Two awk guards compare ADR-0010 with base 39501581: no line is added outside D-20, the date and the update note, and no base line outside the moved regions is lost; the counts of the 2026-11-28 and 2026-12-05 amendments and of `checkTestFixtures` stay as at base |
| T-261216-anq-03 | Elevation of privilege | sibling and out-of-scope files | low | mitigate | The scope gate lists the paths of every commit tagged `261216-anq` and accepts only the four planned files and the batch's PLAN and BATCH files; a guard checks that `.claude/CLAUDE.md` is unchanged; ADR-0004, code comments and `docs/tooling.md` are listed in the SUMMARY, not edited |
| T-261216-anq-04 | Repudiation | superseded amendments | low | mitigate | ADR-0033's More Information names the three superseded amendments with their quick tasks and dates, ADR-0010's update note says where they went, and git history keeps their full text |
| T-261216-anq-05 | Information disclosure | ADR-0033 diagnostics part | low | accept | The ADR names environment variable and file names only, never a value or a token; the dump privacy rule it restates is the existing one; gitleaks runs in the pre-commit hook and `scripts/lint.sh` |
| T-261216-anq-SC | Tampering | npx Prettier | low | mitigate | `npx` runs the exact Prettier version pinned in `gradle/libs.versions.toml`, the package Spotless already installs; no new dependency enters the toolchain, and no package-manager install is planned |
</threat_model>

<verification>
- Moved: the moved-terms loops of Tasks 1 and 2 print nothing (12 terms not moved at base 39501581); no amendment
  heading of 2026-12-01 or 2026-12-02 is left in ADR-0010 (3 at base).
- Kept: both awk guards print nothing, the 2026-11-28 and 2026-12-05 amendment headings count 2, `checkTestFixtures`
  counts 5, and `functionalTestLanes` counts 1 in ADR-0010 (the `build` job's exclusion).
- Linked: ADR-0010 links `0033-ci-execution-of-the-build-logic-testkit-suite.md` from D-20 and carries the update note
  with `261216-anq`; both ADRs carry the execution day as `date`.
- ADR numbering: after `checkAdrs`, the report equals the list of sibling numbers 0030 to 0032 that are not in the tree,
  and nothing else; the orchestrator runs the full `checkAdrs` on the merged batch.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, the Prettier check of the todo passes, and `mise x -- scripts/lint.sh` passes on the final
  commit with every step (a local fallback that skips a step is reported in the SUMMARY with the notice it printed).
- Scope: only the four planned files changed in this item's commits; `.claude/CLAUDE.md` is untouched.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- ADR-0033 is the one owner of the CI execution of the build-logic TestKit suite: five parts in their current form,
  their options, Confirmation and revisit criteria, superseding the 2026-12-01 and both 2026-12-02 amendments.
- ADR-0010 keeps the test levels unchanged, cites ADR-0033 from D-20 and records the move in a dated update note.
- The todo stays pending with the note that only the CLAUDE.md item remains.
- The SUMMARY lists every place that cites ADR-0010 for a moved rule, maps every moved region, reports every
  current-form difference and answers the ADR-0029 review question for both ADRs.
- Every gate above passes on the final commit, with `checkAdrs` reporting only the missing sibling numbers.
</success_criteria>

<output>
Create `.planning/quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/261216-anq-SUMMARY.md`
with the sections `## Moved rules`, `## Places that cite ADR-0010 for a moved rule`, `## Current-form differences`,
`## ADR-0029 review`, `## Notes for the orchestrator` and `## Verification`.
</output>
