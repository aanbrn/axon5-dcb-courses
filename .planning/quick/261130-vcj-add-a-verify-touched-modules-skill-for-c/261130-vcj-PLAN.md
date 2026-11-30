---
phase: quick-261130-vcj
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/verify-touched-modules/SKILL.md
  - .gitignore
  - scripts/doctor.sh
  - .planning/config.json
  - governance/gsd-config-policy.json
  - scripts/test-doctor.sh
  - .claude/CLAUDE.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/tooling.md
autonomous: true
requirements: [AIDEV-02, AIDEV-03, AIDEV-05, TEST-13, DOC-03]

estimate:
  tokens: 90000
  raw_tokens: 90000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "`.claude/skills/verify-touched-modules/SKILL.md` exists, is tracked (git no longer ignores it) and is Markdown only, with front matter `name: verify-touched-modules` and a `description`; it tells a code-changing agent to run `mise x -- ./gradlew :<module>:check --console=plain` for every touched module (the `check` that runs type-resolved detekt on every compilation, `testFixtures` included), `:build-logic:check` for build-logic, the architecture suite `:tooling:architecture:architectureTest` when docs/event-model, docs/catalogues, docs/adr or tooling change (and whenever a file the suite scans changes), `spotlessCheck`, and `scripts/qodana.sh` once per unit of work after its last code commit and before its final commit; to fix every finding without suppressions or baselines before committing; never to mark a review finding fixed or a task done on narrower evidence; and to report every command with its result"
    - "GSD injects the skill: `gsd_run query agent-skills gsd-code-fixer --skills-only` lists `@.claude/skills/verify-touched-modules/SKILL.md` (at 8d5a71a it prints nothing), and `gsd_run query agent-skills gsd-executor --skills-only` lists it after the spike findings and DCB skills and before the two plugin skills, which stay; no other agent's list and no other key changes, and `.planning/config.json` and `governance/gsd-config-policy.json` agree, so checkGsdConfigPolicy passes"
    - "doctor's `claude-tracking` check accepts the new directory (61 tracked files under `.claude`) and still fails for the lookalike `.claude/skills/verify-touched-modules-x/`; `bash scripts/test-doctor.sh` reports 375 passed, 0 failed"
    - "ADR-0004 records the extended mapping (executor row, new code-fixer row, reason and revisit trigger); ADR-0014 records the author decision of 2026-11-30 that tracks this project skill in `.claude/skills/` until the AIDEV-02 plugin exists, amending AIDEV-02 and AIDEV-03, with its controls and exit; docs/tooling.md lists the directory among the tracked Claude Code files; `.claude/CLAUDE.md` lists the skill"
    - "Every CI lint step, the shell tests, spotlessCheck, checkGsdConfigPolicy, checkAdrs, checkClaudeAskRules, checkToolingInventory, checkNotice and the architecture suite pass; no Kotlin or Gradle script changes, so the new skill itself requires neither a module check nor a Qodana run for this task"
  artifacts:
    - path: ".claude/skills/verify-touched-modules/SKILL.md"
      provides: "Project skill: per-module verification before each commit, evidence and reporting rules"
      contains: "name: verify-touched-modules"
    - path: ".planning/config.json"
      provides: "agent_skills mapping of the skill to gsd-executor and gsd-code-fixer"
      contains: ".claude/skills/verify-touched-modules"
    - path: "governance/gsd-config-policy.json"
      provides: "Policy copy of the extended mapping"
      contains: ".claude/skills/verify-touched-modules"
    - path: "scripts/doctor.sh"
      provides: "claude-tracking allow-list extended by exactly the new directory"
      contains: "skills/verify-touched-modules/"
    - path: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      provides: "Author decision of 2026-11-30 amending AIDEV-02 and AIDEV-03"
      contains: "amending AIDEV-02 and AIDEV-03"
  key_links:
    - from: ".planning/config.json"
      to: ".claude/skills/verify-touched-modules/SKILL.md"
      via: "agent_skills project path; GSD resolves <path>/SKILL.md inside the project root and skips a missing one"
      pattern: ".claude/skills/verify-touched-modules"
    - from: ".gitignore"
      to: "scripts/doctor.sh"
      via: "the negated directory in .gitignore and the claude-tracking allow-list name the same directory"
      pattern: "verify-touched-modules"
    - from: ".claude/skills/verify-touched-modules/SKILL.md"
      to: "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
      via: "the skill's architecture-suite trigger list mirrors the scannedKotlinFiles and scannedDataFiles inputs of the architectureTest task"
      pattern: "architectureTest"
---

<objective>
Add the project skill `verify-touched-modules`, which makes every code-changing GSD agent verify the Gradle modules it
touched (the module `check`, the architecture suite, the coverage rules, Spotless and, once per unit of work, Qodana)
before it commits, and wire it into GSD through `agent_skills` for `gsd-executor` and the new key `gsd-code-fixer`,
together with the tracking, doctor, policy and documentation changes the repository requires for a tracked skill.

Purpose: on 2026-11-30 the phase 03 regression gate failed twice on
`backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`
(detekt on the `testFixtures` source set of `:contracts-kernel`, then Qodana; fixes 36e25a6 and ef2810a), because the
fixers had verified only targeted tests and Spotless. The `gsd-code-fixer` agent's Tier 2 table has no Kotlin row and
GSD has no configuration key for the fixer's verification command, so the skill supplies that evidence rule.

Output: the skill, the `.gitignore` exception, the doctor allow-list and its tests, the mapping in the configuration and
its policy copy, and the records in ADR-0004, ADR-0014, docs/tooling.md and `.claude/CLAUDE.md`.

Author decision surfaced at planning time (reversible; confirm before execution if in doubt): the task names the path
`.claude/skills/verify-touched-modules/SKILL.md`. AIDEV-02 and ADR-0014 place the project's own skills in a
repository-local plugin outside `.claude/` (Phase 8), and ADR-0014 rejected "tracking all own skills in
`.claude/skills`". This plan treats the explicit path as the author's decision for this one skill and records it in
ADR-0014 as a third narrow exception, amending AIDEV-02 and AIDEV-03, with the exit "moves into the plugin when AIDEV-02
lands", the way 261125-pep recorded the vendored DCB skill. The alternative (a directory outside `.claude/` that only
`agent_skills` reads) would need a re-plan.

Planning-time facts (verified at 8d5a71a on 2026-11-30; do not re-derive unless a gate fails):
- `checkGsdConfigPolicy` (`ConfigPolicyCheck`) pins the whole file: `governance/gsd-config-policy.json` must stay
  semantically equal to `.planning/config.json` (ADR-0004, "the policy pins the whole file"). A new key
  `agent_skills.gsd-code-fixer` and a new value in `agent_skills.gsd-executor` therefore go into both files; nothing in
  the check's code changes.
- Governed paths touched (governance/governed-paths.txt): `.planning/config.json`, `governance/gsd-config-policy.json`
  and `scripts/doctor.sh`. `.claude/skills/**`, `.gitignore`, `.claude/CLAUDE.md`, `docs/**` and `scripts/test-doctor.sh`
  are not governed, by the boundary rule in that file (the existing skills are not governed either), so no governed-path
  entry and no ask rule changes. Edit the governed files with the Edit or Write tool, never with shell writes or
  `config-set`. In the agent worktree the edit hook does not ask; the merge hook of ADR-0015 asks the author once at
  merge, listing those three files. That is expected: if the author declines, stop and report. Do not push.
- `.gitignore` ignores everything under `.claude/` except named exceptions (lines 3-12), and doctor's `claude-tracking`
  check (scripts/doctor.sh 792-811, also run by `doctor --ci` in CI) fails on any other tracked `.claude` file. At HEAD
  60 files are tracked there, and `git check-ignore` reports the new SKILL.md as ignored.
- REUSE: the aggregate `**` annotation of REUSE.toml (MIT, the author) covers a project-owned file; no REUSE or NOTICE
  change. A provenance README is the convention for vendored copies only, so the project-owned skill has none.
- `.claude/` is excluded from Spotless (Prettier), editorconfig-checker (`.editorconfig-checker.json`) and the Vale
  scope (`.vale.ini` section header), but not from typos. The SKILL.md is therefore formatted by hand (lines of at most
  120 characters) and linted with widened temporary configurations in Task 1; both commands were tried on the existing
  spike findings skill and do lint the file.
- Gradle facts the skill relies on, checked with `--dry-run`: `:command-service:check` runs `detektMain`, `detektTest`,
  `detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`, `checkStaleSuppressions*`, `test`,
  `componentTest`, `integrationTest`, `koverVerify` and `checkDependencyLicences`; `:build-logic:check` runs
  `:build-logic:functionalTest`; `:tooling:architecture:architectureTest`, `:koverVerify` and `:checkCoverageTiers`
  exist. The root `check` runs the governance checks (courses.governance.gradle.kts 244-259), `checkDiagrams`,
  Spotless, the merged coverage rules over every module's suites and `:build-logic:check`, so it is not a light command.
- The architecture suite's task inputs (courses.architecture-tests.gradle.kts 47-69) are every `.kt` file below a `src`
  directory, every `.kts` script, `backend/**/src/test/resources/golden/**`, `docs/event-model/**`,
  `docs/catalogues/**` and `.planning/REQUIREMENTS.md`. The skill adds these to the author's trigger list
  (docs/event-model, docs/catalogues, docs/adr, tooling), which it keeps whole: a widening, never a narrowing.
- `scripts/qodana.sh` with no argument exports the committed HEAD (`git archive HEAD`) and analyses that, so uncommitted
  edits are invisible to it; it needs Docker, empties `$QODANA_WORK_DIR/project` on every run, and exits 0 when clean.
- The pre-commit hook (lefthook.yml) runs format, gitleaks, reuse, typos, Vale, actionlint, zizmor and shellcheck on
  staged files, but not editorconfig-checker and not the shell tests, which the CI lint job runs.
- Shell rule for the worktree: the sandbox refuses compound commands that mix git with loops, `&&` chains, redirects or
  `cd`. If it refuses a verify command below, run its parts one by one and record each result.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md

Read only the parts named (line numbers at 8d5a71a):
- .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md 1-5 and .claude/skills/dynamic-consistency-boundaries/SKILL.md
  1-12 (front matter format: `name` and `description` only; the DCB skill folds a long description).
- .gitignore 1-12; scripts/doctor.sh 792-811 (`check_claude_tracking`); scripts/test-doctor.sh 189-235 (helpers) and
  988-1015 (the tracked-skill cases).
- .planning/config.json and governance/gsd-config-policy.json, key `agent_skills` (lines 90-124 in both).
- settings.gradle.kts 1-37 (project list and `projectDir` mappings).
- build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts 1-75 (suite inputs);
  build-logic/src/main/kotlin/courses.governance.gradle.kts 244-259 (root `check` wiring); scripts/qodana.sh 1-60.
- .claude/agents/gsd-code-fixer.md 100-145 (verification tiers; an untracked GSD install file: read it in the main
  checkout, not in the worktree).
- docs/adr/0004-gsd-configuration.md 138-183 (the `agent_skills` decision, table and caveats) and 323-345 (revisit).
- docs/adr/0014-claude-code-skills-and-mcp-servers.md whole file (194 lines; amended in Task 3).
- docs/tooling.md 472-486 (Tracked Claude Code files); .claude/CLAUDE.md 276-282 (the GSD-managed Project Skills block).
- .github/workflows/ci.yml 299-380 (the lint job steps).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "GSD injects the verification skill into the executor and the code fixer" (skill, tracking, doctor, mapping)</name>
  <files>.claude/skills/verify-touched-modules/SKILL.md, .gitignore, scripts/doctor.sh, .planning/config.json, governance/gsd-config-policy.json</files>
  <read_first>.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md (1-5), .claude/skills/dynamic-consistency-boundaries/SKILL.md (1-12), .gitignore (1-12), scripts/doctor.sh (792-811), .planning/config.json (agent_skills), governance/gsd-config-policy.json (90-124), settings.gradle.kts, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts (1-75), scripts/qodana.sh (1-60), .claude/agents/gsd-code-fixer.md (100-145, main checkout)</read_first>
  <reversibility rating="reversible">The skill directory can later move into the AIDEV-02 plugin with a path change in two files; the author named the path in the task.</reversibility>
  <action>
1. Write `.claude/skills/verify-touched-modules/SKILL.md` (new directory; Write tool). Front matter only `name` and
   `description`, as the existing skills: `name: verify-touched-modules`; `description` folded with `>` like the DCB
   skill, saying: verification that every code-changing agent of this repository runs before it commits; use after
   editing Kotlin sources, Gradle scripts, build-logic or the documents the architecture rules read, before every commit,
   before marking a review finding fixed and before marking a task or plan done; it maps the touched files to the Gradle
   check of each touched module, the architecture suite, the coverage rules and the Qodana gate, forbids suppressions
   and baselines, and says what to report. Body in English, British spelling as in docs/, every line at most 120
   characters (no formatter touches `.claude/`), headings and bullets, no fenced code blocks needed. Sections, in order:

   - Title `# Verify touched modules`, then one paragraph: who (every agent that changes files here: GSD executors,
     code fixers, quick tasks, debug fixes) and when (before every commit that changes a file named below, before
     marking a review finding fixed, before marking a task or plan done). Every command runs from the repository root
     through `mise x --`, which uses the tools pinned in `mise.toml`, with `--console=plain`.
   - `## Why`: the regression gate (`workflow.test_command` in `.planning/config.json`) runs the whole build and
     Qodana. On 2026-11-30 it failed twice on a test fixture of `:contracts-kernel`, first in detekt on the
     `testFixtures` source set and then in Qodana, because the fixers had verified only targeted tests and Spotless. A
     targeted test run, a compile task or `spotlessCheck` is no evidence that a module passes its gates.
   - `## 1. Find the touched modules`: list the changed files (`git status --porcelain` and `git diff --name-only` against
     the base of the work). Map each file to its Gradle project through `settings.gradle.kts`: the `include(...)` list
     names the projects; `project(":x").projectDir = file("...")` maps the flat backend names to their directories
     (`backend/contracts/kernel` is `:contracts-kernel`, `backend/command-service` is `:command-service`); any other
     project lives at the directory its path names (`:tooling:architecture` is `tooling/architecture`); `build-logic/` is
     the included build `:build-logic`. Read the file rather than trusting these examples: phases add modules. A module
     that uses a declaration you changed (public API, test fixtures) is touched too. A change to a file every module
     reads (`build-logic/src/main/kotlin/**` convention plugins, `platform/**`, `gradle/libs.versions.toml`,
     `config/detekt/**`, the root `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`), or doubt about the
     reach of a change, means the regression-gate build `mise x -- ./gradlew build -x :build-logic:functionalTest
     --console=plain` instead of the per-module checks.
   - `## 2. Run the checks before each commit`: a bullet per trigger, each with its exact command and what it covers:
     (a) a Kotlin source, Gradle script or resource of module `:m`: `mise x -- ./gradlew :m:check --console=plain`, one
     invocation naming every touched module (for example `:contracts-kernel:check :command-service:check`); `check`
     compiles with warnings as errors, runs the type-resolved detekt task of every compilation (`detektMain`,
     `detektTest`, `detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`), the stale-suppression check,
     every test suite of the module, its coverage rule and its licence check; `:command-service:check` starts Axon
     Server through Testcontainers and needs Docker; (b) anything under `build-logic/`:
     `mise x -- ./gradlew :build-logic:check --console=plain`, which includes the slow TestKit suite
     `:build-logic:functionalTest` (CI runs it in its own job); (c) the architecture suite
     `mise x -- ./gradlew :tooling:architecture:architectureTest --console=plain` when anything under `docs/event-model/`,
     `docs/catalogues/`, `docs/adr/` or `tooling/` changes, and also when any `.kt` file below a `src` directory, any
     `.kts` script, golden JSON under `backend/**/src/test/resources/golden/` or `.planning/REQUIREMENTS.md` changes,
     because its Konsist rules scan those files across the whole repository and no other module's check runs them; a
     stale catalogue page is fixed by `mise x -- ./gradlew :tooling:architecture:generateCatalogues --console=plain`
     and committing the regenerated pages, never by hand; (d) main or test Kotlin sources of a backend module:
     `mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain`, the root project's coverage rules over the
     merged suites of every module, which no module check enforces; (e) every change:
     `mise x -- ./gradlew spotlessCheck --console=plain` (fix with `spotlessApply`); (f) a file outside every module
     (`docs/`, `governance/`, `scripts/`, `.github/`, root configuration): the root task that reads it, wired into
     `check` in `build-logic/src/main/kotlin/courses.governance.gradle.kts` (for example `checkAdrs` for `docs/adr/`,
     `checkGsdConfigPolicy` for `.planning/config.json`, `checkToolingInventory` for `docs/tooling.md`), plus the CI lint
     steps the pre-commit hook does not run: `mise x -- editorconfig-checker` and, for a changed shell script, its test
     script `scripts/test-<name>.sh` or `scripts/<dir>/test-<name>.sh`. A check counts for a commit only if it ran on
     exactly the content being committed.
   - `## 3. Run Qodana once per unit of work`: when the unit of work (a plan, a quick task or a code-review fix run)
     changed any Kotlin or Gradle file, run `scripts/qodana.sh` with no argument once, after the last commit that
     changes code and before the final commit of the unit (the SUMMARY.md or REVIEW-FIX.md commit). It analyses the
     committed HEAD, never the working tree, so it sees only committed changes. It needs Docker. Exit 0 means zero
     problems; any other exit means findings: fix them, commit, and run it again until it exits 0. The launcher empties
     `$QODANA_WORK_DIR/project` on every run, so when another agent may run Qodana at the same time (parallel plans of a
     wave), set `QODANA_WORK_DIR` to a directory of your own under `$HOME` (colima shares only `$HOME`).
   - `## 4. Fix every finding`: fix each finding at its cause before committing. Never add a suppression annotation of
     any kind, a detekt or Qodana baseline, an inspection-disabling comment, an exclude entry, a `-x` that skips a
     failing task, a disabled test or a relaxed threshold, and never edit the gate configuration (`config/detekt/**`,
     `qodana.yaml`, `.qodana/**`, all governed) to make a finding go away. A finding in a module you touched blocks your
     commit even when your change did not introduce it; if fixing it needs a decision outside your task, stop and report
     it as a blocker. After a fix, run the failing command again together with the other commands of section 2.
   - `## 5. Evidence and status`: mark a review finding `fixed` in REVIEW-FIX.md, or a task or plan done in SUMMARY.md,
     only after every command that sections 2 and 3 require passed on the committed content. Targeted test runs
     (`--tests`), compile tasks, `spotlessCheck` alone and the code fixer's Tier 1 and Tier 2 checks are narrower
     evidence and never enough; for Kotlin files and Gradle Kotlin DSL scripts, which the code fixer's Tier 2 table does
     not cover, the module `check` of section 2 is the Tier 2 check. A fix that fails its checks and cannot be completed
     within the finding is rolled back as the code fixer's rollback strategy says and reported with the failing command,
     never committed as fixed. When a required command cannot run (no Docker, a timeout, a missing tool), the status is
     `blocked` with the command and the reason, not fixed or done.
   - `## 6. Report`: in SUMMARY.md or REVIEW-FIX.md, a Verification list with every command verbatim, its result
     (`BUILD SUCCESSFUL`, or the failing task and finding; for Qodana the exit status, the problem count and the HEAD it
     printed) and the commit it ran on.

2. `.gitignore`: directly after the line that negates `/.claude/skills/dynamic-consistency-boundaries/`, add the comment
   line `# ADR-0014: the project's verify-touched-modules skill is a third narrow exception until the AIDEV-02 plugin`
   and the line `!/.claude/skills/verify-touched-modules/`.

3. `scripts/doctor.sh` (governed; Edit tool), `check_claude_tracking`: extend the allow-list regular expression by the
   alternative `skills/verify-touched-modules/.*` (keep the trailing slash in the pattern, so a lookalike directory
   still fails); in the comment above the function name the project's verification skill (ADR-0014) next to the other
   tracked skills; the fail message becomes `"$path is tracked, but only settings.json, CLAUDE.md,
   skills/spike-findings-*, skills/dynamic-consistency-boundaries and skills/verify-touched-modules may be (AIDEV-03)"`.

4. `.planning/config.json` and `governance/gsd-config-policy.json` (both governed; Edit tool; never `config-set`) per the
   author's instruction: in `agent_skills.gsd-executor` insert `.claude/skills/verify-touched-modules` as the third
   entry, after `.claude/skills/dynamic-consistency-boundaries` and before the two `global:` entries, keeping all four
   existing entries; add the key `gsd-code-fixer` directly after `gsd-code-reviewer` with the one-element list
   `[".claude/skills/verify-touched-modules"]`. Configured "the same way as gsd-code-reviewer" is read as the same
   shape (a list of skill references); the fixer gets only this skill because the author approved only this mapping and
   ADR-0004 treats every mapped skill as a trust decision. Change nothing else and leave no transient underscore key.
   Keep `.planning/config.json` in GSD's expanded two-space JSON form; for the policy run
   `mise x -- ./gradlew spotlessApply --console=plain`, which lets Prettier collapse the one-element list.

5. Stage the new SKILL.md (`git add .claude/skills/verify-touched-modules/SKILL.md`, a plain git command on its own),
   then run the checks below through the GSD launcher (define `gsd_run` with the block of
   `.claude/gsd-core/references/gsd-run-resolver.md` in the same shell; in the worktree it finds gsd-tools in the main
   checkout) and record the outputs in the summary. Commit the task.
  </action>
  <verify>
    <automated>git check-ignore -q .claude/skills/verify-touched-modules/SKILL.md; test $? -eq 1  # exit status; the path is ignored at HEAD [HEAD=error:1 EXPECT==0]</automated>
    <automated>gsd_run query agent-skills gsd-code-fixer --skills-only | grep -c '^- @.claude/skills/verify-touched-modules/SKILL.md$'  # [HEAD=0 EXPECT==1]</automated>
    <automated>gsd_run query agent-skills gsd-executor --skills-only | grep -cE '^- @.claude/skills/(spike-findings-axon5-dcb-courses|dynamic-consistency-boundaries|verify-touched-modules)/SKILL.md$|axoniq-app-dev|gradle-best-practices'  # [HEAD=4 EXPECT==5]</automated>
    <automated>test "$(jq -c '.agent_skills["gsd-executor"]' .planning/config.json)" = '[".claude/skills/spike-findings-axon5-dcb-courses",".claude/skills/dynamic-consistency-boundaries",".claude/skills/verify-touched-modules","global:axoniq-app-development:axoniq-app-dev","global:gradle-skills:gradle-best-practices"]'  # exit status [HEAD=error:1 EXPECT==0]</automated>
    <automated>test "$(jq -c '.agent_skills["gsd-code-fixer"]' .planning/config.json)" = '[".claude/skills/verify-touched-modules"]'  # exit status; the key is absent at HEAD [HEAD=error:1 EXPECT==0]</automated>
    <automated>test "$(jq -c '.agent_skills | del(.["gsd-executor"], .["gsd-code-fixer"])' .planning/config.json)" = "$(git show 8d5a71a:.planning/config.json | jq -c '.agent_skills | del(.["gsd-executor"], .["gsd-code-fixer"])')"  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: another agent's list changed]</automated>
    <automated>test "$(jq -c 'del(.agent_skills)' .planning/config.json)" = "$(git show 8d5a71a:.planning/config.json | jq -c 'del(.agent_skills)')"  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a key outside agent_skills changed]</automated>
    <automated>bash scripts/doctor.sh --ci 2>&1 | grep -c '^ok  claude-tracking: only project-owned files are tracked under .claude (61 files)$'  # counts staged or committed files; HEAD tracks 60 [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'skills/verify-touched-modules/' scripts/doctor.sh  # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c '^!/.claude/skills/verify-touched-modules/$' .gitignore  # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c '^name: verify-touched-modules$' .claude/skills/verify-touched-modules/SKILL.md  # [HEAD=absent EXPECT==1]</automated>
    <automated>grep -cE ':tooling:architecture:architectureTest|scripts/qodana.sh|:build-logic:check|:koverVerify :checkCoverageTiers|spotlessCheck|:check --console=plain|detektTestFixtures' .claude/skills/verify-touched-modules/SKILL.md  # [HEAD=absent EXPECT>=7]</automated>
    <automated>test "$(awk 'length > 120' .claude/skills/verify-touched-modules/SKILL.md | wc -l | tr -d ' ')" -eq 0  # [HEAD=absent EXPECT==0]</automated>
    <automated>mise x -- ./gradlew :contracts-kernel:check :command-service:check :build-logic:check :tooling:architecture:architectureTest :tooling:architecture:generateCatalogues :koverVerify :checkCoverageTiers spotlessCheck checkAdrs checkGsdConfigPolicy checkToolingInventory --dry-run --console=plain -q  # every task path the skill names resolves</automated>
    <automated>mise x -- ./gradlew checkGsdConfigPolicy spotlessCheck --console=plain</automated>
    <automated>mise x -- shellcheck scripts/doctor.sh</automated>
    <automated>mise x -- typos --isolated --config _typos.toml --force-exclude .claude/skills/verify-touched-modules/SKILL.md</automated>
    <automated>tmp="$(mktemp -d)"; sed -e "s|^StylesPath = .*|StylesPath = $PWD/config/vale/styles|" -e 's|^\[{README.md,docs/\*\*/\*.md,.github/\*\*/\*.md}\]$|[*.md]|' .vale.ini > "$tmp/vale.ini"; mise x -- vale --no-global --config "$tmp/vale.ini" .claude/skills/verify-touched-modules/SKILL.md  # Vale with the repository rules, scope widened to the skill; 0 errors required, warnings reviewed and fixed where they apply</automated>
    <automated>tmp="$(mktemp -d)"; printf '{"Disable":{"MaxLineLength":true}}\n' > "$tmp/ec.json"; mise x -- editorconfig-checker -config "$tmp/ec.json" .claude/skills/verify-touched-modules/SKILL.md  # the repository config excludes .claude/; this one checks the file (verified: "1 files checked")</automated>
  </verify>
  <done>The skill exists with the six sections and exact commands, is tracked, passes typos, the widened Vale and
  editorconfig-checker runs and the 120-column bound; GSD lists it for the code fixer and the executor (after the two
  project skills, before the plugins) and for no other agent; the configuration and its policy agree; doctor accepts
  61 tracked files; every Gradle task path the skill names resolves; the task is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Pin the doctor allow-list with tests and record the mapping (test-doctor, ADR-0004, CLAUDE.md)</name>
  <files>scripts/test-doctor.sh, docs/adr/0004-gsd-configuration.md, .claude/CLAUDE.md</files>
  <read_first>scripts/test-doctor.sh (189-235, 988-1015), docs/adr/0004-gsd-configuration.md (138-183, 323-345), .claude/CLAUDE.md (276-282)</read_first>
  <action>
1. `scripts/test-doctor.sh`: after the "tracked lookalike skill" case (ends at line 1015), add two cases in the same
   style (`fresh`, `mkdir -p`, `echo`, `git -C "$ENV/repo" add -f`, `run_doctor "$ENV"`): (a) "tracked verification
   skill": a tracked `.claude/skills/verify-touched-modules/SKILL.md` gives exit 0 and a line matching
   `^ok  claude-tracking: `; (b) "tracked lookalike verification skill": a tracked
   `.claude/skills/verify-touched-modules-x/SKILL.md` gives exit 1, the line
   `^fail  claude-tracking: .claude/skills/verify-touched-modules-x/SKILL\.md is tracked` and the fix line
   `^      fix: git rm --cached .claude/skills/verify-touched-modules-x/SKILL\.md` (escape the dots as the existing
   cases do). Five new assertions: 370 becomes 375.

2. `docs/adr/0004-gsd-configuration.md`, section "Decision: GSD agents load skills through `agent_skills`" (the front
   matter date is already 2026-11-30; keep it):
   - Extend the approval paragraph with the sentence: "On 2026-11-30 the author added the project's
     `verify-touched-modules` skill for the executor and the code fixer."
   - Table: the `gsd-executor` row's Skills cell becomes "spike findings, DCB, verify touched modules, `axoniq-app-dev`,
     `gradle-best-practices`", and its Reason gains "It verifies every module it touched before each commit." Add a row
     after `gsd-code-reviewer`: Agent `gsd-code-fixer`, Skills "verify touched modules", Reason "It fixes review findings
     in Kotlin and Gradle files, and its own syntax check has no Kotlin row, so the skill supplies its evidence: the
     module `check`, the architecture suite and Qodana." Prettier re-pads this table; that is expected.
   - After the paragraph on the DCB skill, add a paragraph: the verification skill is the project's own
     `verify-touched-modules` in `.claude/skills/`. On 2026-11-30 the phase 03 regression gate failed twice on a test
     fixture of `:contracts-kernel`, first in detekt on the `testFixtures` source set and then in Qodana, because the
     code fixers had verified only targeted tests and Spotless. GSD has no configuration key for the code fixer's
     verification command, so the skill gives the executor and the code fixer the gate commands scoped to the modules
     they touch, and forbids marking work fixed or done on narrower evidence. It is tracked as a narrow exception until
     the repository-local plugin of AIDEV-02 exists ([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)).
   - Caveats: in the plugin-skills bullet, the sentence on what is tracked and always resolves becomes "The project
     skills and the vendored DCB skill are tracked in the repository and always resolve."; in the trust-boundary bullet,
     the list of what the mapping is limited to becomes "the project skills, the vendored DCB skill and the approved
     plugins".
   - "When to revisit": add a bullet "The verification skill: revisit when a GSD release adds a verification-command
     key or a Kotlin check for the code fixer, and when the repository-local plugin of AIDEV-02 lands in Phase 8, which
     takes the skill over."
   - Keep every heading and section checkAdrs requires.

3. `.claude/CLAUDE.md`: inside the GSD-managed block between `<!-- GSD:skills-start source:skills/ -->` and
   `<!-- GSD:skills-end -->`, add a bullet after the DCB bullet, built like the others: bold name "Verify touched
   modules", then in parentheses "the Gradle checks, architecture suite, coverage rules and Qodana run an agent makes
   before it commits; no suppressions, no narrower evidence", then the arrow and the code span
   Skill("verify-touched-modules") in backticks.

4. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the checks below, and commit the task.
  </action>
  <verify>
    <automated>bash scripts/test-doctor.sh | tail -n 1 | awk '{exit !($1 == 375 && $3 == 0)}'  # exit status; HEAD prints 370 passed, 0 failed [HEAD=error:1 EXPECT==0]</automated>
    <automated>mise x -- shellcheck scripts/test-doctor.sh</automated>
    <automated>grep -c 'verify-touched-modules' docs/adr/0004-gsd-configuration.md  # [HEAD=0 EXPECT>=2]</automated>
    <automated>grep -c '`gsd-code-fixer`' docs/adr/0004-gsd-configuration.md  # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c 'The project skill and the vendored' docs/adr/0004-gsd-configuration.md  # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -c 'limited to the project skill,' docs/adr/0004-gsd-configuration.md  # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -c 'Skill("verify-touched-modules")' .claude/CLAUDE.md  # [HEAD=0 EXPECT==1]</automated>
    <automated>mise x -- vale --no-global --config .vale.ini docs/adr/0004-gsd-configuration.md</automated>
    <automated>mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0004-gsd-configuration.md .claude/CLAUDE.md scripts/test-doctor.sh</automated>
    <automated>mise x -- ./gradlew checkAdrs checkGsdConfigPolicy spotlessCheck --console=plain</automated>
  </verify>
  <done>test-doctor passes 375 assertions with the accepted directory and the rejected lookalike; ADR-0004 records the
  executor row, the code-fixer row, the reason paragraph, the plural caveats and the revisit trigger, and passes
  checkAdrs, Vale and typos; `.claude/CLAUDE.md` lists the skill; the task is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Record the tracked project skill (ADR-0014, docs/tooling.md) and replay every gate the changed files need</name>
  <files>docs/adr/0014-claude-code-skills-and-mcp-servers.md, docs/tooling.md</files>
  <read_first>docs/adr/0014-claude-code-skills-and-mcp-servers.md (whole), docs/tooling.md (472-486), .github/workflows/ci.yml (299-380)</read_first>
  <action>
1. `docs/adr/0014-claude-code-skills-and-mcp-servers.md` (keep every section checkAdrs requires):
   - Front matter `date` becomes "2026-11-30".
   - Considered Options: add a bullet after the vendoring bullet: tracking the project's `verify-touched-modules` skill
     in `.claude/skills/` until the repository-local plugin of AIDEV-02 exists (chosen on 2026-11-30), versus building
     that plugin now, ahead of Phase 8, versus a directory outside `.claude/` that only GSD's `agent_skills` reads.
   - "Tracked files (D-39, amending AIDEV-03)": the list of ignore exceptions also names
     `.claude/skills/verify-touched-modules/` (see the project skill below), and the spike-findings skill becomes one of
     three narrow exceptions.
   - New section after "Vendored skill" and before "MCP servers":
     `### Project skill before the plugin (author decision of 2026-11-30, amending AIDEV-02 and AIDEV-03)` with bullets:
     **What** (`verify-touched-modules`, a single project-owned `SKILL.md` in `.claude/skills/verify-touched-modules/`:
     the Gradle checks, architecture suite, coverage rules and Qodana run an agent makes before it commits, and the rule
     that nothing is marked fixed or done on narrower evidence; `agent_skills` maps it to `gsd-executor` and
     `gsd-code-fixer`, ADR-0004); **Why** (on 2026-11-30 the phase 03 regression gate failed twice on a test fixture of
     `:contracts-kernel`, in detekt on the `testFixtures` source set and then in Qodana, because the code fixers had
     verified only targeted tests and Spotless; GSD has no configuration key for the code fixer's verification command
     and its syntax check has no Kotlin row; the plugin of AIDEV-02 arrives in Phase 8, and Claude Code loads project
     skills only from `.claude/skills/`); **Amendment** (AIDEV-02 places the project's own skills in a
     repository-local plugin outside `.claude/`, and AIDEV-03 limits the tracked `.claude/` files; both now allow this
     one project skill until the plugin exists; the author named the path in the task of 2026-11-30); **Controls**
     (Markdown only and project-owned, so the aggregate MIT annotation of `REUSE.toml` covers it; the `.gitignore`
     exception and the `claude-tracking` allow-list of `scripts/doctor.sh` name exactly this directory; the
     `agent_skills` mapping is pinned by the whole-file policy of ADR-0004; the skill only tells agents to run the gates
     CI runs anyway, so a weakened skill cannot make CI pass); **Exit** (when the plugin of AIDEV-02 lands, the skill
     moves into it, the mapping changes to the plugin reference and the exception goes).
   - Consequences: add "Good, because the executor and the code fixer run the gate commands, scoped to what they
     touched, before they commit." In the Bad bullet about the tracked exceptions, the rule now has three holes: the
     spike-findings skill, the vendored skill and the project's verification skill.
   - Confirmation: the sentence on doctor's tracked-file check names the vendored directory and the verification
     skill's directory.
   - Pros and Cons: add `### Tracking a project skill in `.claude/skills/` before the plugin` with: Good, because GSD
     agents and ordinary sessions get it now with no install step; Bad, because it is a third exception and moves again
     when the plugin arrives; building the plugin now would pull Phase 8 work (a marketplace file and a per-clone
     install) forward for one skill, and a directory outside `.claude/` would reach the GSD agents only.
   - More Information: add the author decision of 2026-11-30 that tracks the `verify-touched-modules` project skill to
     the decisions line, and the revisit trigger "When the repository-local plugin of AIDEV-02 lands, move the
     `verify-touched-modules` skill into it."

2. `docs/tooling.md`, section "Tracked Claude Code files": after the DCB bullet add "- `.claude/skills/verify-touched-modules/`,
   the project's verification skill for GSD executors and code fixers
   ([ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md)), a third narrow exception until the repository-local
   plugin exists." (wrap like the neighbouring bullets); the closing sentence on the repository-local plugin gains
   "The `verify-touched-modules` skill moves there then." No table changes, so no row is re-padded.

3. Run `mise x -- ./gradlew spotlessApply --console=plain`, then every gate below. The lint gates replay the CI lint job
   step by step (zizmor offline, because no job token exists locally). Per the new skill: `docs/adr/` changed, so the
   architecture suite runs; no Kotlin or Gradle file changed, so no module check and no Qodana run is required. Commit
   the task; do not push.
  </action>
  <verify>
    <automated>grep -c '^date: "2026-11-30"$' docs/adr/0014-claude-code-skills-and-mcp-servers.md  # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'amending AIDEV-02 and AIDEV-03' docs/adr/0014-claude-code-skills-and-mcp-servers.md  # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c 'verify-touched-modules' docs/adr/0014-claude-code-skills-and-mcp-servers.md  # [HEAD=0 EXPECT>=4]</automated>
    <automated>grep -c 'two holes' docs/adr/0014-claude-code-skills-and-mcp-servers.md  # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -c 'verify-touched-modules' docs/tooling.md  # [HEAD=0 EXPECT>=2]</automated>
    <automated>git cat-file -e '8d5a71a^{commit}' && test "$(git diff -U0 8d5a71a -- docs/tooling.md | grep -c '^-| ')" -eq 0  # [HEAD=0 EXPECT==0 GUARD MUTATION: a table row re-padded]</automated>
    <automated>git cat-file -e '8d5a71a^{commit}' && test "$(git diff --name-only 8d5a71a -- '*.kt' '*.kts' | wc -l | tr -d ' ')" -eq 0  # [HEAD=0 EXPECT==0 GUARD MUTATION: a Kotlin or Gradle script change, which would require module checks and Qodana]</automated>
    <automated>mise x -- actionlint</automated>
    <automated>mise x -- zizmor --offline --no-progress .github/workflows .github/actions</automated>
    <automated>git ls-files -z '*.sh' | xargs -0 -r mise x -- shellcheck</automated>
    <automated>mise x -- editorconfig-checker</automated>
    <automated>mise x -- reuse lint</automated>
    <automated>git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude</automated>
    <automated>git ls-files -z -- '*.md' | xargs -0 -r mise x -- vale --no-global --config .vale.ini</automated>
    <automated>temp_index="$(mktemp)"; cp "$(git rev-parse --git-path index)" "$temp_index"; GIT_INDEX_FILE="$temp_index" git add --renormalize .; GIT_INDEX_FILE="$temp_index" git diff --cached --exit-code --stat; status=$?; rm -f "$temp_index"; test "$status" -eq 0</automated>
    <automated>mise x -- renovate-config-validator --strict renovate.json5</automated>
    <automated>docker compose config --quiet</automated>
    <automated>git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkGsdConfigPolicy checkAdrs checkClaudeAskRules checkToolingInventory checkNotice :tooling:architecture:architectureTest --console=plain</automated>
  </verify>
  <done>ADR-0014 records the 2026-11-30 decision amending AIDEV-02 and AIDEV-03 with what, why, controls and exit, the
  three-hole consequence, the confirmation, the pros and cons and the revisit trigger; docs/tooling.md lists the tracked
  directory without re-padding any row; every CI lint step, the shell tests, the governance checks and the architecture
  suite pass; no Kotlin or Gradle script changed; the task is committed and nothing is pushed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| tracked skill text → GSD agent behaviour | `agent_skills` injects the skill into every `gsd-executor` and `gsd-code-fixer` spawn, so its text steers what those agents run and when they claim work is done |
| governed configuration → GSD workflows | `.planning/config.json` (pinned by `governance/gsd-config-policy.json`) decides which skills each agent loads |
| pull request content → governance gate | The governance gate runs from the pull request's own tree; the `governance-approved` label and the maintainer's reading of the diff are the control (ADR-0003) |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-vcj-01 | Tampering | `agent_skills` in `.planning/config.json` and `governance/gsd-config-policy.json` | medium | mitigate | Task 1 jq gates prove that only `gsd-executor` (one entry inserted, four kept) and the new `gsd-code-fixer` key change and every other key equals 8d5a71a; `checkGsdConfigPolicy` keeps both files equal; governed paths, so the merge hook asks the author (ADR-0015) and the pull request needs `governance-approved` (ADR-0001) |
| T-vcj-02 | Elevation of privilege | Skill text injected into executor and code-fixer spawns | medium | mitigate | Markdown only, project-owned, no hooks, scripts, MCP or downloads; it directs agents only to the repository's own pinned gates (`mise x -- ./gradlew`, `scripts/qodana.sh`) and forbids suppressions, baselines and edits of the governed gate configuration; CI runs every gate independently of the skill, so a weakened skill cannot make CI pass; the diff is reviewed in the pull request |
| T-vcj-03 | Tampering | `.gitignore` exception and doctor's `claude-tracking` allow-list | low | mitigate | Both name exactly `.claude/skills/verify-touched-modules/`; Task 2 pins acceptance of the directory and rejection of the lookalike `verify-touched-modules-x`; `doctor --ci` runs in CI |
| T-vcj-04 | Repudiation | "fixed" in REVIEW-FIX.md and "done" in SUMMARY.md | low | mitigate | The skill requires the verbatim commands, their results and the commit they ran on, and a `blocked` status when a required command cannot run |
| T-vcj-05 | Denial of service | Parallel Qodana runs sharing one work directory | low | mitigate | The skill tells agents that may run Qodana concurrently to set their own `QODANA_WORK_DIR` under `$HOME`, because the launcher empties `project/` on every run |
| T-vcj-06 | Information disclosure | Command output copied into SUMMARY.md and REVIEW-FIX.md | low | accept | Gradle, detekt and Qodana output carries no secrets, the Qodana launcher uploads nothing, and the skill asks for commands and results, not environment dumps |
| T-vcj-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install in scope; every check uses tools pinned in `mise.toml` and `mise.lock` and the installed, pinned GSD |
</threat_model>

<verification>
- GSD resolves the skill for `gsd-code-fixer` and `gsd-executor` only (Task 1 `gsd_run query agent-skills` gates).
- `.planning/config.json` and `governance/gsd-config-policy.json` agree and differ from 8d5a71a only in the two planned
  `agent_skills` lists (`checkGsdConfigPolicy` and the jq guards).
- The skill is tracked, accepted by doctor (61 files) and pinned by test-doctor (375 passed, 0 failed).
- ADR-0004, ADR-0014, docs/tooling.md and `.claude/CLAUDE.md` record the mapping and the exception; checkAdrs passes.
- Every CI lint step, the shell tests, spotlessCheck, the governance checks and the architecture suite pass; no Kotlin
  or Gradle script changed.
- At merge the ADR-0015 merge hook asks the author once for `.planning/config.json`,
  `governance/gsd-config-policy.json` and `scripts/doctor.sh`; that prompt is expected and is not worked around.
</verification>

<success_criteria>
- A `gsd-executor` or `gsd-code-fixer` spawned after the merge receives `@.claude/skills/verify-touched-modules/SKILL.md`
  in its `<agent_skills>` block, and the skill tells it to run `:<module>:check` for every touched module, the
  architecture suite on the named triggers, the coverage rules, Spotless and Qodana once per unit of work, to fix every
  finding without suppressions or baselines, never to claim fixed or done on narrower evidence, and to report the
  commands and results.
- The repository's tracking, doctor, policy and documentation rules all accept the new skill, and every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261130-vcj-add-a-verify-touched-modules-skill-for-c/261130-vcj-SUMMARY.md` when done, with a
Verification list of every command run and its result (the format the new skill prescribes).
</output>
