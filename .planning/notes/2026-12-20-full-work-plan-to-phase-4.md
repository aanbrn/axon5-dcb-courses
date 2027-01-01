---
title: Full work plan from 2026-12-20 to the start of Phase 4
date: 2026-12-20
context: approved by the author on 2026-12-20; built from every pending todo and the audit decisions
---

# Full work plan from 2026-12-20 to the start of Phase 4

## Changes the author approved with the plan

- Stages ran one after another until 2026-12-22. From then on, the author asked to run them as parallel lanes while
  the usage limits are doubled (until 2027-01-03), following the Parallel work section of the orchestrate-gsd skill.
- Unit G0 (Spring Boot 4.2.0, Renovate PR 27) is dropped: the author held Spring Boot until 4.2.1 (`renovate.json5`), so it is a wait whose trigger is the release of 4.2.1 past the cooldown, which ends on 2026-12-25 at 02:21 UTC. Stage G starts with G1.
- H2 (the UP-0015 reproduction) has a budget of about 1M tokens; a reproduction not found within it is recorded as the result.
- G1 may need an ADR-0024 amendment, which the author decides during the unit.
- G1 and G2 wait for the final Axon Framework 5.5.0 (agreed on 2026-12-25): no earlier release but its candidate
  5.5.0-RC1 has the fixes of UP-0018 and UP-0026, and the workaround of UP-0021 goes only together with that of UP-0026.
  The item of G3 on the DCB conflict test waits with them, because its todo asks for G1 first. G6 ran ahead of them,
  because it shares no file with them.
- The licence question to the maintainers of feature-sliced/skills joins stage A as a draft with the reviews of `independent-reviews`, beside A2.
- Unit A0 (Renovate PR 229) is done; PR 232 (renovate 45.32.1) was merged as well.

Read-only plan, built from the 132 pending todos in `.planning/todos/pending/`, the 19 decisions of
`.planning/notes/2026-12-20-adr-0029-audit-decisions.md`, `.planning/ROADMAP.md`, `.planning/STATE.md`, the Working Rules
of `.claude/CLAUDE.md`, `.claude/skills/orchestrate-gsd/SKILL.md` and `.claude/commands/gsd-quick-batch.md`.

Conventions of this plan:

- **Quick** = `/gsd-quick --validate` (one M/L todo, or two to four S todos that edit the same files, justified per
  unit). **Batch** = `/gsd-quick-batch --validate` of 4-8 items whose files are disjoint. Every unit is shipped as
  `orchestrate-gsd` "Shipping a quick-task or docs branch" says (PR, squash auto-merge, main CI checked after merge).
- **Hot files** that no two items of one batch may share: `docs/tooling.md`, `.claude/CLAUDE.md` and
  `.planning/codebase/*.md` (an item that edits a map document regenerates CLAUDE.md, marked **[map]**),
  `governance/governed-paths.txt`, `scripts/lint.sh`, `scripts/doctor.sh`, `.planning/config.json`, `renovate.json5`,
  `.github/workflows/ci.yml`, `CommandServiceConfigurationEnhancer.kt`, `RuleTagArchitectureTest.kt`, any ADR file, and
  new ADR numbers (an ADR-creating todo is always its own quick task, so two never race for the next number).
- **Label** = the PR touches a governed path and needs the author's `governance-approved` label.
  **Qodana** = Kotlin changes, `scripts/qodana.sh` before the push. **Regen** = `generate-claude-md` and the claude-md
  lint step.
- **Token estimates are rough**: ~0.6M per validated quick task (Opus planner, Sonnet executor and verifier), ~0.7-0.9M
  for one with several todos or an L todo, ~0.3M per batch plus ~0.25M per batch item. They do not include the extra
  cost of the growing `STATE.md` (see Risks).

## Summary

- Todos: 132 pending. **120 scheduled** in units, **4 waits on outside people**, **8 phase-triggered** (their trigger
  comes after the start of Phase 4; listed under "Todos not placed").
- Agreed items without a todo, scheduled: PR 229 (done, merged), the `--validate` rule bundle, the GSD upstream feature
  request draft, Renovate PR 27, the per-phase skill re-selection, the codebase-map refresh before Phase 4.
- **Units: 79** (A0-A2, B1, C1-C9, C4a, D1-D7, E1-E13, F1-F11, G0-G12, G7a, H1-H3, I1-I4, U1-U4, UG1-UG9): 65 quick
  tasks (B1 included), 6 batches, 8 other runs (PR 229 check, upstream draft, Renovate PR 27, UP-0015 debug session,
  `/gsd-phase`, skill re-selection, map refresh, Phase 4 planning).
- **Total estimate: ~66M tokens** (rough).

| Stage | Units | Todos | Estimate |
| --- | --- | --- | --- |
| A. Process rules for every later quick task | A1-A2 | 0 (agreed items 3, 4) | 1.1M |
| B. Agent skills survey | B1 | 1 | 2.5M |
| C. Skill set and agent rule owners | C1-C9, C4a | 19 | 7.2M |
| D. Lint, hook and repository scripts | D1-D7 | 15 | 6.0M |
| E. Build logic | E1-E13 | 29 | 11.2M |
| F. ADRs and pages for people | F1-F11 | 23 | 9.5M |
| G. Spring Boot update and command-service code | G0-G12, G7a | 23 | 10.5M |
| H. CI cache, investigations | H1-H3 | 4 | 2.1M |
| I. Before Phase 4 | I1-I4 | 3 | 4.0M |
| U. Upstream units for Axon Framework | U1-U4 | 0 | 4.1M |
| UG. Upstream units for GSD | UG1-UG9 | 4 | 7.9M |
| **Total** | **79** | **120** | **~66M** |

Order rationale in one paragraph: first the process rules that every later quick task runs under (A1); then the skills
survey before any todo that renames, splits or creates a project skill, because a community skill may replace or
reshape ours (B1 before C); then the rule owners that later todos cite (the one skill list, the skill names, the
verification and waiting rules: C); then the shell scripts, starting with the CLAUDE.md section map that the lint and
hook splits need (D); then build-logic, starting with the flaky TestKit tests and the package split that the other
build-logic todos name (E); then the ADR splits and pages, after the code whose citations they move (F); then the
command-service code, starting with the Spring Boot update and the UP-0018/0021/0026 workaround removal that may change
the retry types (G); then CI and open investigations (H); and last the obligations before Phase 4 planning (I), with
the codebase map refreshed after all refactors so Phase 4 reads the final names.

Stages D, E and G touch disjoint areas apart from map documents and CLAUDE.md; they can run as parallel lanes if the
author wants speed over a single queue (the "Parallel work" memory), as long as two lanes never regenerate CLAUDE.md at
the same time.

## Stages and units

### Stage A. Process rules for every later quick task

**A0. Merge Renovate PR 229 (renovate 45.31.0)** — done: `gh pr view 229` reports `MERGED`. Remaining step: check the
main CI run after that merge is green (memory "Check main CI after merge"). ~0.02M.

**A1. Quick: `--validate` as the rule, plan checker on Sonnet, Renovate notes say "Ask Claude Code"** (agreed item 3) —
done on 2026-12-20: quick task 261220-ovo

- Todos: none (agreed item). Three parts: (a) a Working Rule in `.claude/CLAUDE.md` (outside the GSD markers) and a step
  in `orchestrate-gsd` that every quick task and batch runs with `--validate` and that its description names the end
  state; (b) `model_overrides` for `gsd-plan-checker` = `sonnet` in `.planning/config.json` and
  `governance/gsd-config-policy.json`, a `### Decision:` in ADR-0004, reset of runtime keys, as orchestrate-gsd
  "Changing the GSD configuration" says; (c) a permanent check in the renovate step of `scripts/lint.sh` (with a case
  in `scripts/test-lint.sh`) that every `prBodyNote` of `renovate.json5` says "Ask Claude Code" and names no command,
  plus fixing any note that fails it.
- Files: `.claude/CLAUDE.md`, `.claude/skills/orchestrate-gsd/SKILL.md`, `.planning/config.json`,
  `governance/gsd-config-policy.json`, `docs/adr/0004-gsd-configuration.md`, `scripts/lint.sh`, `scripts/test-lint.sh`,
  `renovate.json5` (only if a note fails).
- Depends on: A0. Size M. Label (config, policy, lint.sh, renovate.json5). `effort sync` not needed (model, not effort).
- Why before the survey: the orchestrate-gsd step refines a GSD workflow, which no community skill replaces (GSD is the
  workflow, ADR-0004), and the C8 split keeps GSD refinements in orchestrate-gsd, so the step survives any survey
  outcome; the survey's own quick task then runs under the new rule and the cheaper checker.
- ~0.7M.

**A2. Draft the GSD upstream feature request for a `quick --validate` config default** (agreed item 4) — done on
2026-12-20: published as open-gsd/gsd-core#7297 and recorded as UP-0036; the pull request is unit UG7

- Steps: search open-gsd/gsd-core first, draft through `upstream-contribution` and `writing-for-readers`, fact pass,
  Codex second opinion and cold reader through `independent-reviews` (Opus), author approval before publishing. After
  publication it becomes a wait (see Waits).
- Files: a UP record under `docs/upstream/` if the skill asks for one; nothing else. Runs in parallel with everything,
  blocks nothing. ~0.4M.

### Stage B. Agent skills survey

**B1. Quick (with author checkpoint): Survey agent skills with an architecture track and A/B trials** — done on
2026-12-21: quick tasks 261220-rqq and 261221-9zi

- Todo: "Survey agent skills with an architecture track and A/B trials".
- Scope additions from this plan: compare every project skill that stage C renames, splits or creates
  (`verify-touched-modules`, `orchestrate-gsd` and its three planned splits, `reconcile-knowledge` /
  `add-project-skill`, `complete-hand-made-pull-request`, `codebase-map-citations`, `writing-for-readers`,
  `independent-reviews`) with community alternatives, and record per skill keep / replace / reshape. Build the
  per-phase re-selection into planning (its owner decided here; I3 then runs it once for Phase 4).
- Files: `docs/tooling.md` (review criteria), `.planning/config.json` + `governance/gsd-config-policy.json`
  (`agent_skills`), `.claude/skills/` (adoptions), ADR-0014 records.
- Depends on: A1. Size L. Label (config). Checkpoints: shortlist to the author before the A/B trials (todo rule).
- Gate after B1: re-read stage C against the survey verdicts; a replaced skill drops or reshapes its C unit.
- ~2.5M (the A/B trials dominate).

### Stage C. Skill set and agent rule owners

**C1. Quick: Make .gitignore the one list of tracked project skills** — done on 2026-12-21: quick task 261221-ccr

- Files: `.gitignore`, `scripts/doctor.sh`, `scripts/test-doctor.sh`, a new check (a lint step in `scripts/lint.sh` with
  `scripts/test-lint.sh`, or a build-logic governance task). Depends on B1. Size M. Label (doctor.sh, lint.sh or
  build-logic governance). Qodana if build-logic. ~0.6M.
- Why before C2: the rename's own todo depends on it ("it shrinks the ripple"); renaming first would edit the doctor
  regex that C1 then deletes.

**C2. Quick: Rename the verify-touched-modules skill to verify-before-commit** (agreed item 2) — done on 2026-12-21:
quick task 261221-f3l

- Files: `.claude/skills/verify-touched-modules/` → `verify-before-commit/`, `.gitignore`, ADR-0043,
  `.planning/REQUIREMENTS.md` (AIDEV-02/03), `.planning/config.json` + policy (`agent_skills`), every citing skill and
  plan template, `.planning/codebase/*.md` **[map]**, regen. Depends on C1, B1. Size M. Label (config). ~0.6M.

**C3. Batch (6 items, 7 todos): skill texts and back links** — done on 2026-12-21: quick batch 261221-htk (quick tasks
261221-htl to 261221-htq)

- Items:
  1. "Stop restating the scope of each admitted skill in ADR-0043" — `docs/adr/0043-...md` (before C5, C7, C8 add
     entries, so new entries follow the reduced form).
  2. "Limit the triage sentence of writing-for-readers to the reader pass" — `.claude/skills/writing-for-readers/SKILL.md`.
  3. "Drop the copied spike sources from the spike-findings skill" — `.claude/skills/spike-findings-axon5-dcb-courses/`
     (`sources/`, `SKILL.md`), `.gitignore` if it lists `sources/`; stop and report if spike-wrap-up regenerates it.
  4. "Drop the back-mention and stale CLI stamps from independent-reviews" + "Make .planning/config.json the one owner
     of the Codex model settings" (one item, the todo says do them together) — `.claude/skills/independent-reviews/SKILL.md`,
     `docs/adr/0004-gsd-configuration.md:425,441-449`, `docs/tooling.md:31,649-653`.
  5. "Leave the merge-time check list of ADR-0046 to update-dependencies" — `docs/adr/0046-...md:78-80`.
  6. "Drop the link back to the README from .github/SECURITY.md" — `.github/SECURITY.md`.
- Depends on C2 (B1 for items 2-4: the survey may replace those skills). Size 6×S. Label (`.github/`). ~1.8M.

**C4. Quick (3 todos, same four files): verification, waiting and suppression rule owners** — done on 2026-12-21: quick
task 261221-k4z

- Todos: "Make the pre-commit verification skill the one owner of its rules", "Make .claude/CLAUDE.md the one owner of
  the waiting rule", "Make ADR-0035 the cited owner of the suppression rule".
- Files: `.claude/CLAUDE.md` Working Rules (outside markers), `.claude/skills/verify-before-commit/SKILL.md` (sections
  4, evidence rule), `.claude/skills/update-dependencies/SKILL.md:32`, `.planning/codebase/TESTING.md`,
  `CONVENTIONS.md`, `ARCHITECTURE.md:263` **[map]**, regen.
- Why one quick: all three rewrite the same CLAUDE.md rules, the same skill and the same map lines.
- Depends on C2. Size 3×S. No label. ~0.7M.

**C4a. Quick: a skill never cites a rule of .claude/CLAUDE.md** (added 2026-12-21 by the author's decision) — done on
2026-12-21: quick task 261221-nx7

- Todo: "A skill never cites a rule of .claude/CLAUDE.md". The rule in its owner ADR, the rule citations in
  `orchestrate-gsd` and `reconcile-knowledge` reworded, and a lint step that fails on a new one.
- Depends on C4 (261221-k4z drops its own planned citation in `update-dependencies`). Before C5 and C8, which then
  start from skills without back references. Size M. No label unless `scripts/lint.sh` is governed.

**C5. Quick: Move the steps of adding a project skill into add-project-skill** — done on 2026-12-21: quick task
261221-q5e

- Files: `.claude/skills/reconcile-knowledge/SKILL.md`, new `.claude/skills/add-project-skill/`, `.gitignore`,
  ADR-0043, `.planning/config.json` + policy, regen. Depends on C1, C3. Size M. Label. ~0.6M.

**C6. Quick: Check that every project skill is assigned to agents or kept for the main session** — done on 2026-12-21:
quick task 261221-tz3

- Files: a new check (build-logic governance task or lint step) with its test, the main-session-only list with reasons,
  `.claude/skills/add-project-skill/SKILL.md` (assignment step, both files of ADR-0004), `.planning/config.json` +
  policy (review of current assignments), `docs/tooling.md` (skill-adding note), ADR-0014/0043 citations.
- Depends on C5, B1. Before C7/C8, so every renamed or new skill is checked. Size M. Label. Qodana if build-logic. ~0.6M.

**C7. Quick (2 todos, same procedure and files): two skill renames** — done on 2026-12-21: quick task 261221-vds

- Todos: "Rename the complete-hand-made-pull-request skill to handle-outside-pull-request", "Rename the
  codebase-map-citations skill to write-codebase-map".
- Files: both skill directories, `.gitignore`, ADR-0043, `.planning/config.json` + policy (`gsd-codebase-mapper`),
  every citing skill and map document **[map]**, regen. Depends on C5, C6. Size 2×M. Label. ~0.7M.

**C8. Quick: Split shipping, CI triage and outside changes out of orchestrate-gsd** — done on 2026-12-22: quick task
261222-d53

- Files: `orchestrate-gsd/SKILL.md`, three new skills, `handle-outside-pull-request/SKILL.md`,
  `update-dependencies/SKILL.md:17-19`, `.gitignore`, ADR-0043, `.planning/config.json` + policy, regen.
- Depends on C5, C6, C7, A1 (A1's step stays in orchestrate-gsd). Size L. Label. ~0.9M.

**C9. Quick (2 todos, both rewrite map documents and regenerate CLAUDE.md)** — done on 2026-12-22: quick task 261222-gpi

- Todos: "Drop the routing line and restated decisions from .claude/CLAUDE.md", "Name catalog keys and pin files
  instead of versions in map documents".
- Files: `.claude/CLAUDE.md` (Decision Precedence, Worktree procedures bullet), `.planning/codebase/ARCHITECTURE.md`,
  `STACK.md`, `INTEGRATIONS.md`, `TESTING.md` **[map]**, `.claude/skills/write-codebase-map/SKILL.md`, regen.
- Depends on C8 (routing line), C7 (skill name). Size S+M. No label. ~0.7M.

### Stage D. Lint, hook and repository scripts

**D1. Quick: Write the CLAUDE.md section map and marker grammar in one sourced file** — done on 2026-12-22: quick task
261222-jvr

- Files: new `scripts/lib/claude-md-sections.sh`, `scripts/lint.sh`, `scripts/governance/deny-claude-md-managed-edit.sh`,
  their tests. Depends on C9 (last CLAUDE.md layout change of stage C). Size M. Label. ~0.6M.

**D2. Quick: Reduce scripts/lint.sh to a launcher of separate check scripts** — done on 2026-12-22: quick task
261222-n01

- Files: `scripts/lint.sh`, new `scripts/lint/latin-script.sh`, `claude-md.sh`, `link-cycles.sh` with tests,
  `scripts/test-lint.sh`, `.github/workflows/ci.yml:457-458` (Lint job reads `--print-tools`). Depends on D1. Size L.
  Label. CI Lint job must be green on the branch. ~0.9M.

**D3. Quick (3 todos, all lint steps plus the lint part of docs/tooling.md)** — done on 2026-12-23 in quick task
261222-x36: the anchor check became its own `link-anchors` step on a Markdown library,
`scripts/lib/markdown-links.awk`, shared with `link-cycles`, and the shell-test step is now `shell-tests-and-isolation`

- Todos: "Give the latin-script lint step one owner for its allowlist rules", "Give the shell-test isolation rule one
  owner and a named step", "Check Markdown anchor links".
- Files: `scripts/lint/latin-script.sh`, `governance/latin-script-allowlist.txt`, an ADR-0019 or ADR-0036 amendment,
  `.claude/CLAUDE.md` Build Rules (outside markers), the shell-tests step of `scripts/lint.sh`,
  `scripts/lint/link-cycles.sh` (anchor resolution with a planted broken anchor), `scripts/test-lint.sh`,
  `docs/tooling.md:346-394`.
- Why one quick: all three edit the same lint layout and the same section of `docs/tooling.md`.
- Depends on D2. Size 3×S. Label. ~0.7M.

**D4. Batch (6 items): independent script cohesion fixes** — done on 2026-12-23: quick batch 261223-cbb (quick tasks
261223-cbc to 261223-cbg) and quick task 261223-ksh

- Items:
  1. "Share GSD installation facts and the main-checkout root in one helper" — new `scripts/lib/gsd.sh`, `scripts/lint.sh`
     launcher and `scripts/lint/claude-md.sh`, `scripts/doctor.sh`, `scripts/governance/ask-governed-edit.sh:185-189`.
  2. "Share one poll helper between the two CI wait scripts" — `scripts/ci/wait-for-*.sh`, new `github-api-poll.sh`.
  3. "Rename scripts/adr/shape-check.sh to check-coming-from-aggregates.sh" — `scripts/adr/`, `docs/templates/adr.md`,
     ADR-0044 citation.
  4. "Rename apply-github-settings.sh to github-settings.sh with one usage and section list" — the script and test,
     `.github/workflows/settings-drift.yml`, `.claude/settings.json`, `governance/governed-paths.txt`,
     `docs/tooling.md`, ADR-0037.
  5. "Move the branch-name rule out of check-pr.sh into its own script" (M) — `scripts/governance/check-pr.sh`, new
     `check-branch-name.sh` with test, `.github/workflows/governance.yml`.
  6. "Write the formatting-tools package list of renovate.json5 once" — `renovate.json5`.
- Disjointness: only item 4 edits `docs/tooling.md` and `governed-paths.txt`; only item 1 edits lint and doctor.
- Depends on D3. Label (scripts/governance, `.github/`, `.claude/settings.json`, renovate.json5, doctor.sh). ~1.8M.

**D5. Quick: Split hook-common.sh into a hook protocol and the governed-path part** — done on 2026-12-23: quick tasks
261223-ksx and 261223-mxv

- Files: `scripts/governance/hook-common.sh` → `hook-protocol.sh` + governed part, `deny-claude-md-managed-edit.sh`,
  `ask-governed-merge.sh`, `ask-governed-edit.sh`, hook tests. Depends on D1, D4. Size M. Label. ~0.6M.

**D6. Quick (2 todos, both governed hooks on the new protocol)** — done on 2026-12-24: quick task 261224-uyu

- Todos: "Move the shell lexer out of ask-governed-merge.sh", "Wrap the worktree discovery of ask-governed-edit.sh in a
  function".
- Files: `scripts/governance/ask-governed-merge.sh`, new `shell-lexer.sh` with tests, `ask-governed-edit.sh`, hook tests.
- Depends on D5. Size M+S. Label. ~0.7M.

**D7. Quick: Give the pull request title rule one owner and a check** (added 2026-12-23 by the author's decision) — done on 2026-12-25: quick task 261225-9th put the rule in ADR-0049 and checks the title in the governance job

- Todo: "Give the pull request title rule one owner and a check" (seven quick-task pull requests, #271 to #279, merged
  without a Conventional Commits type).
- Files: the owning ADR, `.claude/skills/ship-pull-request/SKILL.md`, `scripts/governance/check-pr.sh` or a lint step
  with its shell test, `.github/workflows/governance.yml` if the check reads the title there.
- Depends on: nothing. Size M. Label. ~0.7M.

### Stage E. Build logic

**E1. Quick: Fix the flaky GeneratedFileCheck and ClaudeSettingsGovernanceCheckHooks functional tests** — done on 2026-12-22: quick task 261222-nt3 did not reproduce the failures and runs every fixture build with `--no-watch-fs` as an unproven mitigation

- Files: `build-logic/src/functionalTest/.../GeneratedFileCheckFunctionalTest.kt`,
  `ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt`, possibly fixtures. First, because every later build-logic unit
  runs `functionalTest` and a flaky gate hides failures.
- Depends on D6 (stage order only). Size M (investigation). Qodana. ~0.7M.

**E2. Quick: Split the build-logic packages by concern** — done on 2026-12-23: quick task 261223-axb moved the task
classes into one package per concern (`buildscripts`, `coverage`, `daemonjvm`, `detekt`, `diagrams`, `documents`,
`formatting`, `generatedfiles`, `governance`, `images`, `licences`, `qodana`, `testfixtures`), with the shared helpers
in the root package.

- Files: `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/**` (new `detekt`, `qodana`, `licences`,
  `documents`, `compose`, `formatting`), the convention plugins' imports, functional tests. Depends on E1. Size M.
  Label (buildlogic/governance, coverage, plugins). Qodana. ~0.6M.

**E3. Quick (2 todos, probe first): Kotlin compiler front end and the stale-suppression manifest** — done on 2026-12-25: quick task 261223-nj3 reads suppressions through the compiler front end in build-logic and `:code-rules`, and gives the manifest, the sites and the rule catalogue one owner each

- Todos: "Replace the hand-written Kotlin lexers with the Kotlin compiler front end", "Share one manifest type between
  the stale-suppression tasks" (its todo says coordinate; both change the variants task).
- Task 1 is the probe of the audit decision (isolated worker with configuration cache and isolated projects,
  `compileOnly` beside `kotlin-dsl`, start-up cost per module), with a checkpoint: on failure the plan switches to the
  shared included build on `KotlinLexer`.
- Files: `tooling/code-rules/.../KotlinCodeView.kt`, `SuppressAnnotation.kt`, `build-logic/.../detekt/`
  (`DetektSuppressionSites.kt`, `StaleSuppressionVariants.kt`, `StaleSuppressionCheck.kt`, new
  `DetektRuleCatalogue.kt`, manifest type), the four suppression architecture tests, `gradle/libs.versions.toml`,
  `build-logic/build.gradle.kts`.
- Depends on E2. Size L+S, major. Label. Qodana. ~1.2M.

**E4. Batch (7 items): small build-logic owners** — done on 2026-12-25: quick batch 261225-ky6 (quick tasks
261225-ky7 to 261225-kyd)

- Items: "Move parseSecurely into a shared secure-XML helper" (`QodanaXml.kt` → `SecureXml.kt`, imports in
  `StaleSuppressionCheck.kt`, `CoverageTiers.kt`); "Make PrTemplateCheck read headings through MarkdownOutline";
  "Make LicencePolicy the one reader of the licence policy" (`LicencePolicy.kt`, `NoticeCheck.kt`,
  `DependencyLicenceCheck.kt`); "Share one major-version rule and one binary-version probe in build-logic"
  (`JavaVersionFile.kt`, `DaemonJvmConsistencyCheck.kt`, `VerifyNodeVersion.kt`, `VerifyFormatterBinary.kt`); "Make
  DiagramVariant own its file-name form in its own file"; "Guard the container-image property contract between
  build-logic and test-support" (`ContainerImageArguments.kt`, `ContainerImages.kt`, `libs.versions.toml` comment);
  "Write the test source globs of config/detekt/detekt.yml once" (probe of YAML anchors first).
- Depends on E3 (StaleSuppressionCheck, catalog). Label. Qodana. ~2.05M.

**E5. Batch (4 items)** — done on 2026-12-26: quick batch 261225-usu (quick tasks 261225-usv, 261225-usw and
261225-usx) and quick task 261226-05f, which did the rename and corrected the texts that the batch and G3 made stale

- Items: "Reduce CoverageTiers.kt to the coverage policy" (`coverage/`, `courses.coverage.gradle.kts`); the ADR check
  and the upstream record check share the rule set in `NumberedRecordRules.kt`; the check of `.claude/settings.json` is
  `checkClaudeGovernanceSettings` (`ClaudeSettingsGovernanceCheck.kt`), and the KDoc of `GovernanceHooks.kt` leaves the
  hook behaviour to ADR-0015; the convention plugins take the repository root from `layout.settingsDirectory`
  (`courses.licences`, `courses.kotlin-library`, `courses.architecture-tests`,
  `backend/architecture-rules/build.gradle.kts`).
- Depends on E4 (parseSecurely), E1 (ClaudeSettingsGovernanceCheckHooks test). Label. Qodana. ~1.3M.

**E6. Quick: Derive the Qodana module directories from the settings project list** — done on 2026-12-26: quick task
261226-isz

- Files: `qodana.yaml`, `courses.governance.gradle.kts`, `QodanaConfigurationCheck.kt`, its functional test, callers of
  the task name. Depends on E5 (same plugin file). The check takes the directories from the build, so the module split
  of G12 edits only `qodana.yaml`. Size M. Label. Qodana. ~0.6M.

**E7. Quick: Make checkUpstreamRecords the one owner of the upstream marker rule** — done on 2026-12-26: quick task
261226-q85

- Files: `RemindUpstreamRemoval.kt` (the reminder), `ExportUpstreamRecords.kt` (the export),
  `UpstreamRecordRules.kt` (reads the front matter), `courses.governance.gradle.kts`, `scripts/doctor.sh`,
  `scripts/upstream/changed-dependencies.sh` and tests, the `upstream-records` job of `ci.yml`. Depends on E5
  (numbered-record rules). Size M. Label. Qodana. ~0.6M.

**E8. Quick (2 todos, same plugin lines): Split courses.root and give the excluded-directory list one owner** — done on
2026-12-27: quick task 261227-q0j

- Todos: "Split courses.root into one convention plugin per concern", "Give the excluded-directory list of the build one
  owner".
- Files: `courses.formatting`, `courses.diagrams`, `courses.compose-versions` (the split of the root plugin),
  `courses.governance`, `courses.architecture-tests`, `build.gradle.kts`, `ExcludedDirectories.kt`,
  `KotlinScriptArguments.kt`, `ArchitectureScopes.kt`, `backend/architecture-rules/build.gradle.kts`. Depends on E2, E6.
  Size M+S. Label. Qodana. ~0.7M.

**E9. Quick (2 todos): Rename courses.kotlin-library to courses.kotlin-jvm and guard the detekt wiring copy** — done on
2026-12-29: quick task 261229-knc

- Todos: "Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out", "Guard the detekt wiring that
  build-logic/build.gradle.kts copies".
- Files: the plugin and new `courses.detekt`, `courses.test-suites` (gains `checkTestFixtures`), every module
  `plugins {}` block (`tooling/doctor/build.gradle.kts` included), `build-logic/build.gradle.kts`,
  `QualityGatesFunctionalTest`, `governance/governed-paths.txt:229`, ADR-0041, map documents **[map]**, regen.
- Depends on E3, E5, E8. Size M+S. Label. Qodana. ~0.7M.

**E10. Quick (3 todos, all `governance/governed-paths.txt`): one grammar, one boundary citation, one mise list** — done
on 2026-12-29: quick task 261229-qay

- Todos: "Make the shell governed-paths grammar the only implementation", "Cite ADR-0041 in governance/governed-paths.txt
  and drop its consumer list", "Give the list of mise config locations one owner".
- Files: `scripts/governance/governed-paths.sh`, `governance/governed-paths.txt`, `ClaudeSettingsGovernanceCheck.kt`
  (runs the shell grammar through `ExecutableOnPath`), `GovernedPaths.kt` and twin tests (deleted),
  `scripts/ci/functional-test-inputs.sh` and its test.
- Depends on E5 (task rename), E9 (plugin entry), D4 (github-settings entry). Size M+2×S. Label. Qodana. ~0.7M.

**E11. Quick (2 todos, formatting configuration owners)** — done on 2026-12-29: quick task 261229-kne

- Todos: "Make maxLineWidth the one owner of the line width", "Give the typos and Vale invocations and the format glob
  one owner".
- Files: `courses.formatting.gradle.kts` (from E8), `.editorconfig`, `.prettierrc.yaml`, `.taplo.toml`, `lefthook.yml`,
  `_typos.toml`, `.vale.ini`, `scripts/format-staged.sh`. Why one quick: both derive formatter settings from the
  Spotless plugin that E8 creates. Depends on E8, D2. Size 2×S. Label. Qodana. ~0.6M.

**E12. Quick: Share one helper file for build-logic task reports and file reads** — done on 2026-12-30: quick task
261229-x4w

- Files: new `ProblemReport.kt` and `InputFiles.kt` and 19 classes across the build-logic packages; last among
  build-logic code because it touches most checks. The outcome of the todo names the tasks that keep their own write.
  Depends on E4-E11. Size S (wide). Label. Qodana. ~0.6M.

**E13. Quick (2 todos, same scripts): Reduce scripts/doctor.sh and remove the shellcheck disables** — done on
2026-12-26: quick task 261226-v8e

- Todos: "Reduce scripts/doctor.sh to environment checks without internal copies", "Remove the shellcheck disable
  comments from the repository scripts".
- Files: `scripts/doctor.sh`, `scripts/lib/sha256.sh`, `scripts/lib/usage.sed`, `scripts/qodana.sh`, `scripts/lint.sh`,
  `scripts/github-settings.sh`, `scripts/lint/harness.sh`, `scripts/test-doctor.sh`, `scripts/test-qodana.sh`,
  `governance/governed-paths.txt`. Ask the author about a lint check that rejects new `shellcheck disable`.
- Depends on C1 (skill tracking), E7 (upstream reminder), D4 (GSD helper). Size M+S. Label. ~0.7M.

### Stage F. ADRs and pages for people

**F1. Quick: Split ADR-0018 by decision, the settings schema into its own record** — done on 2026-12-29: quick task
261229-kng

- New ADR(s), `RejectionCode` decision next to ADR-0022/0038, citations in `scripts/qodana.sh`, `update-dependencies`,
  `config/json-schemas/claude-code-settings.properties`.
- Depends on E13 (qodana.sh). Size L. Label (qodana.sh, config/json-schemas). ~0.9M.

**F2. Quick (2 todos, same pin): settings-schema pin check and its pointer** — done on 2026-12-29: quick task 261229-sju

- Todos: "Move the settings-schema pin check out of scripts/qodana.sh", "Drop the skill pointer from the Claude Code
  settings schema pin".
- Files: `scripts/qodana.sh` (named functions), a new lint step or build-logic task, `config/json-schemas/claude-code-settings.properties`.
  Depends on F1. Size M+S. Label. Qodana if build-logic. ~0.7M.

**F3. Quick: Split ADR-0004 into agent wiring, gates and review tooling** — done on 2026-12-29: quick task
261229-o5l

- ADR-0004 and new records, every `ADR-0004` citation (orchestrate-gsd, the C8 skills, config policy notes),
  update-review steps into `update-dependencies`.
- Depends on C3 (Codex owner), C8, A1. Size L. ~0.9M.

**F4. Quick: Split the tag and entity workarounds out of ADR-0007** — done on 2026-12-29: quick task 261229-smw

New ADR tied to UP-0004/UP-0005. Depends on F3 (ADR numbers). Size M. ~0.6M.

**F5. Quick: Split the pull request review out of ADR-0045 or rename its file** — done on 2026-12-30: quick task
261229-x4u

New ADR, citations in `ci.yml`, `scripts/ci/wait-for-dependency-snapshots.sh` header, map documents **[map]**. Depends
on D4 (poll helper), F4. Size M. Label (ci.yml, scripts/ci). ~0.6M.

**F6. Quick (2 todos, both write ADR-0033): ADR-0010 amendments and ADR-0033 scope** — done on 2026-12-30: quick task
261230-ctg

- Todos: "Retitle or split ADR-0033 to the scope it decides", "Move the two amendments of ADR-0010 to their owners".
- Files: ADR-0033 (retitle, file rename), ADR-0010, a new ADR for the test-fixtures content rule (ADR-0058) and one for
  the `--rerun` amendment (ADR-0059, because ADR-0033 decides another suite), `.claude/CLAUDE.md` Build Rules citation,
  the KDoc of `TestFixturesCheck`, citations of ADR-0033.
- Depends on E9 (where `checkTestFixtures` now lives), F5. Size 2×M. Label (buildlogic/testfixtures). Qodana. ~0.8M.

**F7. Quick (4 todos, all edit README or the same docs/tooling.md sections)** — done on 2026-12-30: quick task
261230-8si

- Todos: "Make ADR-0029 Confirmation the only text of the review trigger", "Make docs/tooling.md the one owner of the
  install-and-build steps", "Rename docs/quick-start.md to docs/local-runtime.md", "Make an ADR-0046 amendment the owner
  of the Renovate rebase rule".
- Files: `README.md`, `docs/tooling.md`, `docs/templates/doc-page.md`, `docs/quick-start.md` → `docs/local-runtime.md`,
  ADR-0050 (the owner of the rebase rule, not ADR-0046 as the todo said), `.planning/PROJECT.md:149`,
  `renovate.json5:468-469`.
- Depends on C3 (ADR-0046 merge-time edit), D3. Size 4×S. Label (renovate.json5). ~0.7M.

**F8. Batch (8 items): small owners and renames** — done on 2026-12-30: quick batch 261230-puy

- Items: "Rename the file of ADR-0011 to its title" (no live link outside `.planning`, checked); "Make ADR-0046 the one
  owner of the seven-day cooldown" (`mise.toml`, `renovate.json5:16,159`, `update-dependencies/SKILL.md`, a new
  agreement check with a planted-mismatch test); "Rename docs/performance.md to docs/build-performance.md"
  (+ `performance.scenarios`); "Make .github/CONTRIBUTING.md cite owners instead of restating them" (M); "Drop the
  pointer to docs/tooling.md from the Qodana profile" (`.qodana/profiles/courses.xml`); "Drop the page and skill
  pointers from the Kotlin backend skills pin" (`config/agent-skills/`); "Make update-dependencies the one owner of the
  Axon plugin checksum steps" (`.qodana/axon-plugin.properties`); "Rename Doctor.kt to TestcontainersProbe.kt"
  (`tooling/doctor/`, map line **[map]**).
- Disjointness: only the cooldown item edits renovate.json5 and the skill; only the Doctor item touches maps. Planner
  must confirm the performance rename touches no map line (CONCERNS.md cites it) or move it after the Doctor item.
- Depends on F7 (renovate.json5, ADR-0046), E9 (`tooling/doctor/build.gradle.kts`). Label. Qodana. ~2.3M.

**F9. Quick: Reduce the Key Decision rows of .planning/PROJECT.md to decision and ADR** — done on 2026-12-30: quick task
261230-pud

- Files: `.planning/PROJECT.md`. The generated sections of `.claude/CLAUDE.md` did not change.
- Depends on F7. Size M. ~0.6M.

**F10. Quick: Trim docs/tooling.md to tool reference and person how-tos** — done on 2026-12-31: quick task 261231-dwo

- Files: `docs/tooling.md`, ADR-0014 (review criteria, survey tables), ADR-0035 (compiler-error gate), the skills and
  records that took a text or cited the page, and six governed files.
- Depends on the six todos it names (C3, D3, F7) plus B1 and C6 (their tooling edits) and F8. Size L. Label
  (.github, `renovate.json5`, build-logic, `scripts/lint`). ~0.9M.

**F11. Quick: Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018** — done on 2026-12-31: quick task
261231-iig

- Files: the three ADRs and the `update-dependencies` skill. No reference page was needed.
- Depends on F1, F6 (the split records), F10. Size M. ~0.5M.

### Stage G. Spring Boot update and command-service code

**G0. Renovate PR 27 (Spring Boot 4.2.0)** through `update-dependencies` — done on 2026-12-25: PR 27 was closed, because
PR 231 skipped 4.2.0, and Renovate PR 307 took Spring Boot 4.2.1 together with the removal of the skip rule.

**G1. Quick: Remove the workarounds of UP-0018, UP-0021 and UP-0026** — `retry/`, `CommandServiceConfigurationEnhancer.kt`,
the three UP records, ADR-0024 amendment (author approval checkpoint if Axon's retry chain returns). Waits for Axon
Framework 5.5.0 (see Waits). The workaround of UP-0002 in `capture/` waits for the same release and goes in the same
pull request as a second quick task.
Size L. Qodana. ~0.9M.

**G2. Quick (3 todos, retry package):** "Move ConflictRetryExecutor into the command.retry package", "Rename
retry/ConflictRetry.kt after its main declaration", "Make FullJitterRetryPolicy the one owner of the back-off validity
rule". Files: `retry/`, enhancer, tests, ADR-0024 links, map citations **[map]**. Depends on G1. Size 3×S. Qodana.
~0.7M.

**G3. Quick (3 todos, capture package):** two of the three done on 2026-12-25: quick task 261225-usm did "Move
AttemptCounter out of DecisionCaptureEngine.kt and type the failed outcome" and "Specify in one test class that a
rejection code reaches the record". "Give the DCB conflict test of a failure one owner" waits with G1 for Axon Framework
5.5.0. Files: `capture/DecisionCaptureEngine.kt`, the retry sites of the conflict test and its tests.
Size S. Qodana. ~0.25M.

**G4. Batch (4 items)** — done on 2026-12-26 with quick batch 261226-q9y: the capture decoration order is one constant,
one function registers the decision recorder, `STATE_CHANGING_COMMANDS` has a file of its own, and the rule on backticked
production functions stands in `:code-rules` and covers the Kotlin files of every module.

**G5. Quick: Split the idempotency tag out of KotlinTagResolver** — done on 2026-12-26: quick task 261226-uou. A
decorator in `command.idempotency` adds the key and `KotlinTagResolver` keeps the payload tags.

**G6. Quick (2 todos, CourseName):** — done on 2026-12-25: quick task 261225-mhx proved on a real Axon Server that the
longest course name key (1800 code points) ends in a typed result, so ADR-0039 stays unchanged, and moved the validity
rule of a display name to `ValidName.kt`.

**G7a. Quick: Publish the upstream issue on the compile-scoped axoniq-testcontainer dependency** (added 2026-12-21 by
the author's decision: runs right after quick task 261221-x4s, ahead of stage order, as soon as possible) —
done on 2026-12-22: [AxonIQ/axoniq-framework#889](https://github.com/AxonIQ/axoniq-framework/issues/889), recorded as
UP-0037 (`docs/upstream/0037-axoniq-testcontainer-compile-scope.md`)

- Todo: "Keep axoniq-testcontainer off the runtime classpath", its step 3.
- Steps: read the POM of `io.axoniq.framework:axoniq-spring-boot-autoconfigure` at 5.4.3, the catalog version, and
  confirm that it declares `io.axoniq.framework:axoniq-testcontainer` with scope `compile` and without `optional`;
  search the Axon Framework and Axoniq Framework trackers and the forum first (ADR-0030); write the new UP record with
  the next free number, with `workaround: false` until G7 lands the exclusion, because ADR-0013 lets a record with a
  workaround exist only with its marker; draft the issue through `upstream-contribution` and `writing-for-readers`; run
  the reviews of `independent-reviews`; publish only after the author's approval, then wait.
- Files: the new record under `docs/upstream/`. Depends on: nothing. Size M. No label. ~0.6M.

**G7. Quick: Keep axoniq-testcontainer off the runtime classpath** — done on 2026-12-30: quick task 261230-cte excluded
the module from the starter dependency of `:command-service`, and `RuntimeClasspathArchitectureTest` fails when a test
library returns to the runtime classpath of a backend module that ships. UP-0037 says what removes the exclusion.

- `backend/command-service/build.gradle.kts` (exclusion with `UPSTREAM:` marker), a classpath test, ADR-0045, UP-0037.
  Depends on G7a, F5. Size M, major. No label. Qodana. ~0.6M.

**G8. Quick (2 todos):** — done on 2026-12-29: quick task 261229-asq renamed the results, the rejection tables and the
slice packages, and proved on a real Axon Server that the stored and sent names stay as they were.

- Todos: "Rename the subscribe and unsubscribe results after their commands", "Rename the subscribe and
  unsubscribe slice packages after their commands" (stop if a stored or wire name changes). Files: contracts-commands,
  `slice/subscribe` → `slice/subscribestudent`, `slice/unsubscribe` → `slice/unsubscribestudent`, tests, ADR-0026,
  event-model pages, catalogues, map documents **[map]**. Depends on G4. Size M+S. Qodana. ~0.7M.

**G9. Quick (2 todos, resolvers):** — done on 2026-12-29: quick task 261229-o5h named the key `SubscriptionKey` and
moved the cases of each resolver into the test class of its slice.

- Todos: "Rename SubscriptionId to SubscriptionKey", "Move each entity ID resolver test into its slice". Files: the
  three slice files and their test classes, `EntityIdResolversTest.kt` (deleted), `RuleTagArchitectureTest.kt`
  KDoc/rule, ADR-0026, CONVENTIONS line **[map]**, catalogue. Depends on G8. Size 2×S. Qodana. ~0.6M.

**G10. Quick: Link the generated catalogues from the Event Model pages** — done on 2026-12-29: quick task 261229-smu
linked both catalogues from the four pages and the template, and the page test checks the links, the requirement IDs,
the codes and types in code spans and the commands and events of the diagrams.

- `docs/templates/event-model-slice.md`, the four `docs/event-model/*.md` pages, `EventModelPageArchitectureTest.kt`.
  Depends on G9 (final names), before G12 (the test moves). Size M. Qodana. ~0.6M.

**G11. Quick (2 todos):** — done on 2026-12-30: quick task 261229-x4y gave the contracts scopes, the test suites of the
backend and the relative paths one owner in `ArchitectureScopes`, and each shared piece of the catalogue package one
owner; the rules find the same violations, and the generated catalogues did not change.

- Todos: "Make ArchitectureScopes the owner of the backend suites and relative paths", "Give each shared piece of the
  catalogue package one owner". Files: `ArchitectureScopes.kt`, `BackendScopes`, catalogue files,
  `RuleTagArchitectureTest.kt`, `EventModelPageArchitectureTest.kt`. Depends on G10, E3 (mask API). Size S+M. Qodana.
  ~0.7M.

**G12. Quick: Split :architecture-rules into :backend-rules and :catalogues** — done on 2026-12-31: quick task
261230-tgn moved the rules to `:backend-rules`, which has only an `architectureTest` suite, and the generator with its
tests to `:catalogues`; every test runs as before, and the generated catalogues did not change.

- `settings.gradle.kts`, module build scripts, `qodana.yaml`, coverage rules, CI commands, ADRs, map documents
  **[map]**, skills. Depends on G4, G11, E5 (repository root), E6 (Qodana list). Size L. Label (settings.gradle.kts,
  qodana.yaml, ci.yml). Qodana. ~0.9M.

### Stage H. CI cache and investigations

**H1. Quick (2 todos, ci.yml cache setup)** — done on 2026-12-30: quick task 261230-oqs

- Todos: "Move the mise and Gradle cache setup of ci.yml into composite actions", "Keep the TestKit dependency cache
  from growing" (measure first).
- Files: `.github/workflows/ci.yml`, new `.github/actions/setup-mise` and `setup-gradle-ci`, three scripts that read the
  workflow, ADR-0033 (amendment), notes in ADR-0016, ADR-0031 and ADR-0040. Depends on D2, F5, F6. Size 2×M. Label. A
  green CI run on the branch is part of verification. ~0.7M.

**H2. `/gsd-debug` session: Find a minimal reproduction for UP-0015** — done on 2026-12-22: the debug session
`.planning/debug/resolved/up0015-standalone-repro.md` found it, and quick task 261222-qan recorded it in UP-0015
(`docs/upstream/0015-conflict-read-before-visibility.md`) with the reviewed forum post, published on 2026-12-22 as topic 6872 in the Axon Server category of the Axoniq forum;
it waits for Axoniq's answer (Waits).

**H3. Quick (report only, throwaway branch): Try the GSD knowledge graph against git grep** — done on 2027-01-01: quick
task 270101-dc7 tried it on the citation tables of quick tasks 261216-k8y and 261216-l5e. Its SUMMARY holds the
report and the recommendation; the author decides. ~0.4M.

### Stage I. Before Phase 4

**I1. `/gsd-phase`: Decide the Mode line of phases 4-13 before planning phase 4** — per phase with the author; removes
the 02-LEARNINGS item. Todo "Decide the Mode line of phases 4-13 before planning phase 4". ~0.3M.

**I2. Skill re-selection for Phase 4** — the per-phase step that B1 builds into planning, run once for Phase 4 (no
todo; obligation created by B1). Includes the `update-dependencies` check "before a phase that designs DCB decisions"
if discuss shows Phase 4 designs any (read side, probably not). ~0.2M.

**I3. `/gsd-map-codebase` (Refresh) on the Phase 4 branch, then regen CLAUDE.md and review the map diff** —
obligation of orchestrate-gsd "Next-step suggestions" and ADR-0004 (map at the start of every phase, before
discuss-phase), with `write-codebase-map`. After every refactor above, so the planner reads final names. ~0.5M.

**I4. Plan Phase 4 and review its plans with Codex** — todos "Plan Phase 4 and review its plans with Codex" and "Choose
the documentation-site tool and record it in an ADR" (decided in the Phase 4 discuss step, per its todo). Steps: author
decides `context_window`; `/gsd-discuss-phase 4` (docs-site tool, and the JSON key form if a read model introduces an
ID-keyed map); `/gsd-plan-phase 4`; `/gsd-review --phase 4`; `/gsd-plan-phase 4 --reviews`. ~3.0M.

### Upstream units for Axon Framework

These units answer the Axon Framework maintainers and run beside the stages, as A2 does, once their dependency is met.

**U1. Quick: Docs and tests for the @EventTag behaviour that stays, and one issue per fix** — done on 2026-12-28: the
issues #5432 to #5436 and the pull request
[AxonIQ/AxonFramework#5437](https://github.com/AxonIQ/AxonFramework/pull/5437), merged on 2026-12-29, recorded in
UP-0032 (`docs/upstream/0032-tag-resolver-contract.md`)

- Todo: "Propose an explicit contract for AnnotationBasedTagResolver from an analysis of its gray zones", its remaining
  work.
- Scope: what post 5 of topic 6865 promised, as `docs/upstream/0032-tag-resolver-contract.md` records it: one upstream
  pull request with docs and tests for the behaviour that stays, and five issues, one per fix, each naming the release
  note line its fix needs. Search first, drafts through `upstream-contribution` and `writing-for-readers`, the reviews of
  `independent-reviews`, a local CodeRabbit review of the pull request, and the author's approval before each
  publication.
- Files: a fork of AxonIQ/AxonFramework outside the repository, UP-0032 and any record that `upstream-contribution` asks
  for. Depends on: #5392, merged on 2026-12-28. Size L. No label. ~1.5M.

**U2. Quick: Move #5387 to the protected hook in core** — done on 2026-12-29: `50420a8bbf` of
[AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387) with the answers to the review of
`smcvb`, recorded in UP-0004 (`docs/upstream/0004-tag-resolver-value-classes.md`)

- Scope: step 2 of the Next steps of 2026-12-21 in `docs/upstream/0004-tag-resolver-value-classes.md`, starting with the
  open point recorded there (enum entries and `@JvmExposeBoxed` getters tagged as core tags them, against one tag `id`
  for a `@JvmExposeBoxed` property). The rework takes in the findings of two sections of that record, "Review of
  AxonIQ/AxonFramework#5387 before its rework" and "New description of AxonIQ/AxonFramework#5387".
- Files: the fork, UP-0004. Depends on: U1, because post 5 promised the issues first and the hook then. Size L. No
  label. ~1.0M.

**U3. Quick: Open the opt-in issue for tagging a value class with its underlying value** — done on 2026-12-22:
[AxonIQ/AxonFramework#5421](https://github.com/AxonIQ/AxonFramework/issues/5421) and the
[reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5010200101) in the review thread, recorded in
UP-0004 (`docs/upstream/0004-tag-resolver-value-classes.md`)

- Scope: the issue that MateuszNaKodach asked for on 2026-12-18, with a reply in that review thread that links it, as
  `docs/upstream/0004-tag-resolver-value-classes.md` records it.
- Files: UP-0004 and any record that `upstream-contribution` asks for. Depends on: nothing. The request is open since
  2026-12-18, so when it runs is the author's decision, and ADR-0030 asks for a short acknowledgment soon when the answer
  takes time. Size M. No label. ~0.6M.

**U4. Quick: Learn how the Axon maintainers write and add it to the skill `contribute-to-axoniq`** — done on 2026-12-26:
quick task 261226-g0y wrote into `writing-for-readers` how deep the detail tree goes, made the body of an upstream pull
request follow the form of the target in `upstream-contribution`, and added to `contribute-to-axoniq` how an issue for
Axon starts

- Scope: approved by the author on 2026-12-25, after the "Observing appends" section of AxonIQ/AxonFramework#5338 had to
  be rewritten because it did not read like the rest of its page. `writing-for-readers` teaches clear writing in general
  and `upstream-contribution` the steps of publication; neither holds the voice of Axon.
- Sources, in order of value: the edits of the maintainers to texts of others, their review comments on texts, the guide
  pages and Javadoc that they wrote, and their own issues and pull request bodies. Texts that an AI agent wrote are left
  out, because the skill would learn from a model again.
- Result: a part of that skill per kind of text (guide page, Javadoc, issue, pull request body, reply), each with a few
  rules and real before and after examples with links. A rule enters only when the maintainers follow it regularly and
  it would change our text. The method is written down so that it can be repeated for another project, such as GSD.
- Proof: pairs of texts written with and without the skill for the same task, which the author judges without knowing
  which is which. No model judges readability (ADR-0044).
- Outcome: the author judged three rounds of such pairs on 2026-12-26 (`blind/` beside the study). What lost or made no
  difference is dropped, so do not add it again, in other words either:
  - for an issue, the current and the wanted behaviour in one sentence each: the author preferred the request with its
    material spread over the sections of the template;
  - for every pull request body, no headings, and the tests in half a sentence instead of a verification section: for a
    complex change the author preferred the body with a heading for every part;
  - every rule for guide pages and Javadoc: the author preferred the texts written without them or saw no difference.

  Rules for a review reply were not compared, so none was added. The method, to repeat for another project, is written
  down in section 10 of `FINDINGS.md`, outside this repository.
- Starts from: the study, done on 2026-12-26. Its sources and its rules per kind of text are in
  `~/.cache/axon5-dcb-courses/axon-style/FINDINGS.md`, outside this repository.
- Takes in, besides the voice:
  - the sentence of `contribute-to-axoniq` that puts the rules of the target above the plugin only: it points to the
    decision of ADR-0030 (part Pull requests);
  - the release-notes item of that skill: it gets its evidence from the practice of the maintainers and is weighed
    against that decision;
  - `upstream-contribution`, which prescribes one pull request body of five parts for every project: the body follows
    the form of the target (author decision of 2026-12-26: for Axon a simple change in a few sentences of prose, a
    complex one in sections);
  - issues for Axon: they start from the skill of AxonIQ/AxonFramework, `.claude/skills/issue-from-notes`, and the
    findings only add to it (author decision of 2026-12-26: the published issues stay as they are).
- Files: `.claude/skills/contribute-to-axoniq/SKILL.md` and `.claude/skills/upstream-contribution/SKILL.md`, with a
  regenerated `.claude/CLAUDE.md` only when a description changes; no new skill, no admission and no label. Depends on:
  quick task 261225-umz, which creates the skill, and the rewrite of the texts of #5338. Runs before the lanes of E5, G3
  and UG7. Size M. No label. ~1.0M.

### Upstream units for GSD

These units answer the GSD maintainers and run beside the stages, as the Axon Framework units do, once their dependency
is met. Each patch is prepared on `next` in a clone of open-gsd/gsd-core outside the repository, with Search first,
`upstream-contribution`, `writing-for-readers`, the reviews of `independent-reviews`, a local CodeRabbit review and the
author's approval before anything is published.

**UG1. Quick: Answer the review of 2026-12-23 on open-gsd/gsd-core#7127** — done on 2026-12-25: quick task 261223-nja
published the answer, and UP-0022 records it. The import is now written from the real directory of the instruction file.
The reviews of 2026-12-30 and 2026-12-31 are answered since 2026-12-31, and the pull request waits for trek-e's next
review.

**UG2. Quick: Implement the section fingerprint of open-gsd/gsd-core#7206** — prepared on 2026-12-27: quick task 261226-ump
made the change on a branch of the local clone, and UP-0034 holds its contract, the reviews and the draft of the
pull request. The maintainer's answer on one exception, the rebase, the author's approval and the push come next

- Todo: "Implement the GSD section fingerprint after PR 7103 merges" (condition met on 2026-12-16).
- Scope: the pull request that the ruling of 2026-12-15 approved, as
  `docs/upstream/0034-gsd-claude-md-section-fingerprint.md` records it, built on the fixes of #7040 and #7119 now in
  `next` (#7119 by the maintainer's #7367, merged on 2026-12-23, which changes the shared write).
- Files: the clone, UP-0034. Depends on: UG9. Size L. No label. ~1.5M.

**UG3. Quick: Send the fix pull request for open-gsd/gsd-core#7119** — done by the maintainer on 2026-12-23: trek-e
opened [open-gsd/gsd-core#7367](https://github.com/open-gsd/gsd-core/pull/7367) for #7119 and merged it into `next` the
same day, so our pull request is not needed and its todo is closed; recorded in UP-0028
(`docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md`), which waits for a GSD release that contains it

- Todo: "Send the GSD fix PR for 7119 fenced-block blank lines".
- Scope: the Agent Brief behavior as `docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md` records it, with
  its regression tests.
- Files: the clone, UP-0028. Depends on: UG2 published, because both change the shared write and
  `src/profile-output.cts`. Size M. No label. ~0.8M.

**UG4. Quick: Send the fix pull request for open-gsd/gsd-core#7129** — done by the maintainer on 2026-12-23: trek-e
opened [open-gsd/gsd-core#7353](https://github.com/open-gsd/gsd-core/pull/7353) for #7129, so our pull request is not
needed and its todo is closed; recorded in UP-0029 (`docs/upstream/0029-gsd-claude-md-special-output-target.md`), which
waits for a GSD release that contains #7353, merged on 2026-12-24

- Todo: "Send the GSD fix PR for 7129 special output targets".
- Scope: as `docs/upstream/0029-gsd-claude-md-special-output-target.md` records it, proven on macOS and Linux.
- Files: the clone, UP-0029. Depends on: UG3 published, the order of the todos. Size M. No label. ~0.8M.

**UG5. Quick: Send the fix pull request for open-gsd/gsd-core#7107** — done by the maintainer on 2026-12-23: trek-e
opened [open-gsd/gsd-core#7379](https://github.com/open-gsd/gsd-core/pull/7379) for #7107, so our pull request is not
needed and its todo is closed; recorded in UP-0027 (`docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md`),
which waits for #7379 to merge and ship

- Todo: "Send the GSD fix PR for 7107 map-codebase CLAUDE.md refresh".
- Scope: the ruling of 2026-12-12 as `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md` records it.
- Files: the clone, UP-0027. Depends on: UG3 published, the order of the todos, because the maintainer did UG4 with
  #7353 (and #7103 merged, met on 2026-12-16). Size M. No label. ~0.8M.

**UG6. Quick: Resume the embed-mode fix pull request for open-gsd/gsd-core#7038**

- Todo: "Resume the GSD embed-mode fix PR after 7103 and 7127 merge".
- Scope: the contract first, then the paused branch, as `docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md`
  records it. The maintainer chose option (ii), the full block-aware summary, on 2026-12-23, and the fix of #7119 that
  lets fenced blocks be kept whole is in `next` (#7367).
- Files: the clone, UP-0023. Depends on: UG9 and #7127 merged (Waits). Size L. No label. ~1.2M.

**UG7. Quick: Send the pull request for open-gsd/gsd-core#7297, a boolean default for --validate** — done on 2026-12-26:
quick task 261226-ise published [open-gsd/gsd-core#7675](https://github.com/open-gsd/gsd-core/pull/7675), and UP-0036
records it. The review of 2026-12-30 covered a merge conflict alone, and the full review of 2026-12-31 is answered since
2027-01-01. The pull request waits for the next review of trek-e.

- Scope: the maintainer decision of 2026-12-22 as `docs/upstream/0036-gsd-quick-validate-default.md` records it: one
  boolean key (the example name is `workflow.quick_validate`), default off, for `/gsd-quick` and `/gsd-quick-batch`, a
  per-run flag that removes only the validation the setting adds, explicit mode flags adding to the default, resume and
  projects without the key unchanged. Before publication, check the overlap with the open pull requests #6653 and
  #7070, which change `src/init.cts`.
- Starts from: `contribute-to-gsd-core`, refreshed first (step 1 of the pull request steps of `upstream-contribution`),
  and a fresh clone of `next` prepared outside this repository on 2026-12-26. #7297 carries `approved-enhancement`, so
  the code may start.
- Files: the clone, UP-0036. Depends on: UG9, met on 2026-12-26. Size M. No label. ~0.9M.

**UG8. Quick: Send the fix pull request for open-gsd/gsd-core#7219** — done by the maintainer on 2026-12-24: trek-e
opened [open-gsd/gsd-core#7451](https://github.com/open-gsd/gsd-core/pull/7451) for #7219 and merged it into `next` the
same day, so our pull request is not needed; recorded in UP-0034
(`docs/upstream/0034-gsd-claude-md-section-fingerprint.md`), which waits for a GSD release that contains it

- Scope: the triage decision and the acceptance criteria of 2026-12-22 as
  `docs/upstream/0034-gsd-claude-md-section-fingerprint.md` records them; the decision makes it independent of #7206.
  Before publication, check the overlap with the UG2 branch and with #7127 in the generator's section text.
- Files: the clone, UP-0034. Depends on: nothing. Size M. No label. ~0.7M.

**UG9. Quick: Create the skill for contributing to open-gsd/gsd-core** (added 2026-12-25 by the author's decision) —
done on 2026-12-26: quick task 261226-c7m created `contribute-to-gsd-core`, and ADR-0030 now asks for a refresh of the
skill of a project before every new pull request to it

- Scope: ADR-0030 asks for the skill before the next pull request to gsd-core. Its content follows the list of
  `upstream-contribution`, section "The skill of an upstream project", and the gsd-core paragraph on `GSD_EMITTED_BASE`
  moves into it from there.
- Scope, added 2026-12-26 by the author's decision: before every new upstream pull request the skill of the project is
  refreshed first. ADR-0030 says only that an existing skill is "kept current", so it gets the rule, and step 1 of the
  pull request steps in `upstream-contribution` gets the procedure: read what changed since the last refresh in the
  rules of the target (`AGENTS.md`, `CONTRIBUTING.md`, its skills and style files) and in the reviews of the maintainers,
  update the skill, and note the date and the upstream commit it was checked against. `contribute-to-axoniq` gets its
  first such note.
- Files: a new project skill (`add-project-skill`) after the author's admission, `upstream-contribution`, ADR-0030,
  `contribute-to-axoniq`, `.gitignore`, ADR-0043, `governance/unmapped-skills.txt`, the regenerated `.claude/CLAUDE.md`. Depends on: nothing. Runs first among
  the open units of this group. Size M. Label. Regen. ~0.6M.

## Waits on outside people

| Todo or item | Condition that brings it back |
| --- | --- |
| G1 Remove the workarounds of UP-0018, UP-0021 and UP-0026, then G2 and the conflict test item of G3 | Axon Framework 5.5.0 is released (the milestone "Release 5.5.0" is due on 2027-01-14) and Renovate proposes it |
| The workaround of UP-0002, removed next to G1 | The same release: AxonIQ/AxonFramework#5423 is merged and in the milestone Release 5.5.0, by the Removal criteria of UP-0002 |
| #5338, the append observer of UP-0001 | Reworked and pushed on 2026-12-29, in the milestone Release 5.6.0 since 2026-12-30 (UP-0001): the maintainers' review of #5338 |
| #5446, the lost append rejection of UP-0039 | Fixed by AxonIQ/AxonFramework#5450, merged on 2026-12-30 and in the milestone Release 5.5.0: an Axon Framework release that contains it, by the Removal criteria of UP-0039 |
| UP-0032, the docs of U1 and the fixes of #5432 to #5436 | AxonIQ/AxonFramework#5437 and #5439 were merged on 2026-12-29: an Axon Framework release that contains them, by the Removal criteria of UP-0032 |
| U2 Move #5387 to the protected hook in core | In the milestone Release 5.6.0, with the review of `smcvb` of 2026-12-31 answered on the same day (UP-0004): the new review of `smcvb`, the answer of MateuszNaKodach on the changed hook, and the reviews of `schananas` and `hatzlj` |
| U3 Opt-in issue for tagging a value class with its underlying value | Published as AxonIQ/AxonFramework#5421 on 2026-12-22 and answered on 2026-12-26 ([comment 8087164645](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8087164645)): #5387 merged and #3761 settled, then decide between a pull request and a proposal to close it |
| Check a pull request for AxonFramework 3761 against stored tags | AxonIQ/AxonFramework#3761 has a pull request, or a maintainer has started a design for it (UP-0004) |
| The comment on the Javadoc of `EntityCreator` on AxonIQ/AxonFramework#5422 (UP-0014) | An answer of its author, or #5422 is merged or closed without a correction: then ask the author whether a documentation issue follows |
| Offer detekt a fix for the hidden CLI argument error | detekt/detekt#9993 is merged or closed |
| UG6 Resume the GSD embed-mode fix PR after 7103 and 7127 merge | open-gsd/gsd-core PR 7127 merged into `next` (PR 7103 merged on 2026-12-16): its reviews up to 2026-12-31 are answered (UG1), and trek-e's next review is awaited |
| Adopt the Feature-Sliced Design skill and the frontend agent skills | The frontend phase starts; the licence is there since 2026-12-27 |
| A2 GSD feature request for a `quick --validate` default | The pull request open-gsd/gsd-core#7675 of unit UG7 is published since 2026-12-26, and the full review of 2026-12-31 is answered since 2027-01-01 (UP-0036): the next review of trek-e, then a GSD release that contains it |
| The keep-on-mismatch proposal of UP-0034 (without `--auto`, keep a section whose fingerprint does not match) | The maintainers' review of the fingerprint pull request of UG2 |
| UP-0042, the graph commands of the GSD planner | Published as open-gsd/gsd-core#8167 on 2027-01-01: the triage of trek-e, then a GSD release that contains a fix, by the Removal criteria of UP-0042 |
| UP-0043, the verify gates that pass without their files | Published as open-gsd/gsd-core#8168 on 2027-01-01: the triage of trek-e, then a GSD release that contains a fix, by the Removal criteria of UP-0043 |
| G7a axoniq-testcontainer upstream issue | Published as AxonIQ/axoniq-framework#889 on 2026-12-22 and triaged on 2026-12-23 for Release 5.6.0 with no question to answer (UP-0037): an Axoniq Framework release that contains the fix, by the Removal criteria of UP-0037 |
| H2 UP-0015 forum topic | Published as Axoniq forum topic 6872 on 2026-12-22: Axoniq's answer on topic 6872 |
| Check the GSD records whose fixes wait for a GSD release | Renovate proposes a GSD release in `governance/gsd-version` that contains the fix of UP-0025, UP-0027, UP-0028, UP-0029, UP-0031, UP-0033, UP-0041 or the #7219 part of UP-0034 |

The GSD pull requests are the units of the section "Upstream units for GSD", and once one is published its maintainers'
review becomes a row here.

## Todos not placed

None is unplaced without a reason. These eight have a trigger that comes after the start of Phase 4, so they are not
scheduled before it; each stays pending with its trigger:

| Todo | Trigger |
| --- | --- |
| Choose frontend state management by weighing all alternatives | discuss-phase of the frontend phase (Phase 5) |
| Check the CICD-02 image build on the containerd image store | CICD-02 planning (Phase 6) |
| Re-enable Gradle lock file maintenance with a seven-day cooldown when Gradle lockfiles land | Gradle locking lands (Phase 6) |
| Check the spike-wrap-up output path when adopting the skills plugin | AIDEV-02 (Phase 8) |
| Link slice pages to the aggregate comparison in DOC-07 | DOC-07 (Phase 13) |
| Decide the JSON key form of ID-keyed maps | The first ID-keyed map in a contract (checked in I4's discuss step) |
| Rename the interim milestone audit to v1.0 at the v1 audit | `/gsd-audit-milestone` for v1 |
| Close the milestone with archive-quick | Closing the current milestone |

## Checked for completeness

| Checked | Where it sits |
| --- | --- |
| All 132 files of `.planning/todos/pending/` read; titles matched one by one to units | 120 in units, 4 waits, 8 phase-triggered |
| The 19 audit decisions and the "Order" section of the audit note (gitignore before skill renames, section map before lint and hook splits, package split before build-logic, workaround removal before retry todos) | C1→C2/C7/C8, D1→D2/D5, E2→E3-E12, G1→G2/G3 |
| Agreed item 1, PR 229 | A0, merged; main CI check remains |
| Agreed item 2, rename verify-touched-modules | C2, moved after B1 and C1 (reasons in C1, B1) |
| Agreed item 3, `--validate` rule, plan checker on Sonnet, prBodyNote check | A1, before the survey (reason in A1) |
| Agreed item 4, GSD feature request draft | A2, parallel; then a wait |
| Agent skills survey, before every skill rename, split or creation | B1, before all of stage C; gate re-reads C after it |
| Per-phase skill re-selection (survey todo asks to build it into planning) | Built in B1, run in I2 |
| Renovate PR 27 (Spring Boot 4.2.0) | G0 |
| Phase 4 planning todo, its `context_window` decision and Codex review | I4 |
| Mode line todo (stated "before planning phase 4") | I1 |
| Documentation-site tool (stated "Phase 4 discuss step") | I4 |
| Codebase-map refresh at the start of every phase (orchestrate-gsd "Next-step suggestions", ADR-0004) | I3, after all refactors |
| Phase 3 learnings extraction (named by the Phase 4 todo) | Done: `03-LEARNINGS.md` exists; nothing to schedule |
| Knowledge reconciliation (`reconcile-knowledge`) | Runs at `ship:pre` of a phase; not due before Phase 4 planning; C5 moves part of it |
| Vendored DCB skill refresh "before a phase that designs DCB decisions" (update-dependencies) | Checked in I2; Phase 4 is the read side, probably not due |
| Main CI after every merge, lint and Qodana before every push (Working Rules) | Part of every unit's shipping |
| Governed paths needing the label | Marked "Label" per unit |
| Upstream follow-ups created by this plan (A2, G7a, H2, U1-U3, UG1-UG8) | Listed under Waits after publication |

## Risks and open questions for the author

1. **Order changes against the brief's head.** The rename of `verify-touched-modules` moves from step 2 to C2, after the
   survey and after "Make .gitignore the one list of tracked project skills", which its own todo names as a
   dependency; A1 stays before the survey. Confirm.
2. **The survey can change stage C.** If a community skill replaces or reshapes one of ours, its C unit is dropped or
   rewritten. Proposed: a short re-plan of stage C right after B1, with the author.
3. **UP-0015 reproduction (H2) is open-ended** ("Solution: TBD"; 2,000 losing appends produced no miss). Under "No half
   measures" it cannot be deferred as own work; it needs a bound the author sets: a time or token budget, and what
   counts as done if no reproduction appears (for example, recording the negative result in UP-0015).
4. **ADR-0024 amendment in G1.** If removing the UP-0021/UP-0026 workarounds brings back Axon's retry chain, the retry
   design changes; G1 stops for the author's approval of the amendment.
5. **Cost.** ~66M tokens over ~79 units. Every GSD agent reads `STATE.md` (87 KB on 2026-12-19, ~22k tokens), which
   grows by one row per quick task; the archive mechanism runs only at milestone close, so the estimate understates
   the real cost. If budget matters, the author may prefer to run stages D, E and G as parallel lanes or to accept
   fewer, larger units.
6. **FSD licence question.** That todo's first step (ask the feature-sliced/skills maintainers about a licence "early")
   is own work; the plan lists the todo as a wait, which holds only if the question was already posted. If it was
   not, it needs a small unit (draft, reviews, approval) before the frontend phase.
