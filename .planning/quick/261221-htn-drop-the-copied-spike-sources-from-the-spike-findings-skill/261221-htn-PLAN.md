---
phase: quick-261221-htn
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
  - renovate.json5
  - _typos.toml
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
  - docs/agent-skills-survey.md
  - .planning/todos/completed/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md
files_deleted:
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/README.md
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/Domain.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/Harness.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/capture/DecisionRecord.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/capture/Draft.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/capture/EngineCapture.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/main/kotlin/spike/capture/StoreCapture.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/test/kotlin/spike/DecisionCaptureTest.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/src/test/resources/logback-test.xml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/README.md
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/EntityPath.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/Harness.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/KotlinTagResolver.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/contracts/Messages.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/json/CoursesJsonModule.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/kernel/Ids.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/typeid/TypeId.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/test/kotlin/spike/SerializationRoundTripTest.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/test/kotlin/spike/SpringWiringTest.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/test/kotlin/spike/TypeIdVectorsTest.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/test/kotlin/spike/ValueClassEntityPathTest.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/test/resources/logback-test.xml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/003-axon-server-compose-dcb-hostname/README.md
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/003-axon-server-compose-dcb-hostname/compose.yaml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/003-axon-server-compose-dcb-hostname/probe/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/003-axon-server-compose-dcb-hostname/probe/src/main/kotlin/spike/ProbeApplication.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/003-axon-server-compose-dcb-hostname/probe/src/main/resources/application.yml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/004-axon-server-licence-restart-token/README.md
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/README.md
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/api/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/api/src/main/kotlin/spike/ApiApplication.kt
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/api/src/main/resources/application.yml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/compose.yaml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-build/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-custom/dist/assets/app-3f9a1c.js
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-custom/dist/healthz
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-custom/dist/index.html
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-custom/nginx.conf
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-generated/dist/assets/app-3f9a1c.js
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-generated/dist/healthz
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-generated/dist/index.html
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-generated/project.toml
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/005-paketo-web-and-boot-images/web-generated/proxy.conf
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/settings.gradle.kts
  - .planning/todos/pending/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md
autonomous: true
requirements: [AIDEV-03]

must_haves:
  truths:
    - "The spike-findings skill directory holds only SKILL.md and references/: none of the 47 files of its former copy directory is present or tracked, and each of them had a byte-identical tracked original under .planning/spikes/ when it was removed"
    - "The Source Files section of SKILL.md and every pointer of the four reference files that named the copy now name the tracked spike record under .planning/spikes/, each path written in full and present in the tree"
    - "The Processed Spikes list of SKILL.md still names exactly the spike directories under .planning/spikes/, so the installed spike-wrap-up workflow finds no unprocessed spike and copies nothing back"
    - "No live file outside the planning records names the removed copy: the docker-compose ignorePaths of renovate.json5 holds only .planning/spikes/**, _typos.toml keeps no pattern that only the removed README copy needed, the KDoc of ArchitectureScopes places the spike sources only under .planning/spikes, CompilerSuppressionArchitectureTest no longer restates that scope fact, and the survey row reports the dropped copy in the past tense"
    - ".gitignore is unchanged and agrees with the new tree: `mise x -- scripts/lint.sh` passes every step, claude-tracking, reuse (`reuse lint`), typos, link-cycles, renovate and shell-tests among them"
    - "`:code-rules:check`, both architecture suites, spotlessCheck and scripts/qodana.sh pass on the committed KDoc change, and a Renovate extract dry run extracts no package file under .planning/spikes/ or .claude/"
    - "The todo of 2026-12-20 is in .planning/todos/completed/ with an Outcome section that records the spike-wrap-up evidence, and .planning/STATE.md is not edited by this task"
  artifacts:
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/SKILL.md"
      provides: "The Source Files section that points at the spike record and tells a wrap-up to copy nothing into the skill; the Processed Spikes list unchanged"
      contains: ".planning/spikes/"
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md"
      provides: "The TypeID codec pointer and the Origin line, both naming the tracked spike 002 record"
      contains: ".planning/spikes/002-kotlin-tags-jackson-typeid/"
    - path: "renovate.json5"
      provides: "The docker-compose manager scope that skips only the spike record"
      contains: "ignorePaths: [\".planning/spikes/**\"]"
    - path: ".planning/todos/completed/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md"
      provides: "The closed todo with the evidence of the stop condition"
      contains: "## Outcome"
  key_links:
    - from: ".claude/gsd-core/workflows/spike-wrap-up.md"
      to: ".claude/skills/spike-findings-axon5-dcb-courses/SKILL.md"
      via: "the gather step reads the processed_spikes list from the skill's metadata section and filters those spikes out, so copy_sources runs only for a spike that the list does not name"
      pattern: "## Processed Spikes"
    - from: ".claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md"
      to: ".planning/spikes/005-paketo-web-and-boot-images/web-custom/nginx.conf"
      via: "the nginx.conf pointer of the Custom nginx.conf step names the tracked spike file"
      pattern: "\\.planning/spikes/005-paketo-web-and-boot-images/web-custom/nginx\\.conf"
    - from: "scripts/lint.sh"
      to: ".gitignore"
      via: "step_claude_tracking judges the index against the exceptions of .gitignore, whose spike-findings exception admits the whole directory, now SKILL.md and references/ only"
      pattern: "exclude-per-directory=\\.gitignore"
    - from: "renovate.json5"
      to: ".planning/spikes/"
      via: "the manager-scope ignorePaths of docker-compose keeps the spike compose files out of Renovate"
      pattern: "\"docker-compose\": \\{ ignorePaths: \\[\"\\.planning/spikes/\\*\\*\"\\] \\}"
---

<objective>
Drop the 47 copied spike source files from `.claude/skills/spike-findings-axon5-dcb-courses/`, so the tracked spike
record in `.planning/spikes/` is the one home of the spike sources, and leave no live text that names the copy.

Purpose: every copy is byte-identical to its original in `.planning/spikes/`, and the skill names both homes, which is
a "no" to question 2 of ADR-0029 (audit finding T-09). The author decided on 2026-12-20 to keep `.planning/spikes/`
and drop the copy, after a check that no GSD workflow regenerates it (the todo, and item 18 of
`.planning/notes/2026-12-20-adr-0029-audit-decisions.md`). Planning made that check (planning decision 1): the
installed spike-wrap-up workflow would not regenerate the copies, so this plan deletes them. Task 1 repeats the check
as its precondition, because a GSD update can land between planning and execution; if it fails there, the task stops
before any change and reports the evidence, which is the item's stop-and-report outcome.

Output: the copy directory removed; the Source Files section of `SKILL.md` and the pointers of the four reference
files naming `.planning/spikes/`; the leftovers that named the copy (a Renovate ignore glob, a typos pattern, two KDoc
passages, a forward note of the skills survey) removed or updated; the todo closed with an Outcome.

Owners of the rules this plan touches (ADR-0029, "A plan names the owner of each rule it touches"):

- One home per fact: ADR-0029, question 2 of Confirmation. The decision to keep `.planning/spikes/`: the author,
  2026-12-20 (the todo and the audit note above).
- Which `.claude/` files are tracked: ADR-0014 (section Tracked files) decides, the exceptions of `.gitignore` are the
  one list, and the claude-tracking step of `scripts/lint.sh` checks the tree against it. None of the three changes.
- Where a spike-wrap-up writes and what it copies: the GSD workflow `.claude/gsd-core/workflows/spike-wrap-up.md`
  (upstream, not edited). The skill's Source Files section states the project's rule for a later wrap-up.
- Which files the Konsist scopes read: the KDoc of `ArchitectureScopes` in `:code-rules`.
- Which typos findings a pattern silences: `_typos.toml`, by its own header rule (one finding per pattern).
- Which files the docker-compose manager of Renovate reads: the manager-scope `ignorePaths` of `renovate.json5`.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md
@.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
</context>

<!-- planner-discipline-allow: sources/ -->
<!-- planner-discipline-allow: claude/skills -->

<planning_decisions>
1. **The stop condition does not fire.** GSD 1.25.0 is installed (`.claude/gsd-core/VERSION`, equal to
   `governance/gsd-version`). In `.claude/gsd-core/workflows/spike-wrap-up.md` only the step copy_sources writes
   spike sources: "For each included spike" (line 89) it copies files into `sources/NNN-spike-name/` (line 95). The
   included spikes are the unprocessed ones: the gather step reads the skill's `processed_spikes` list "from the
   metadata section and filter[s] those out" (line 32), and with no unprocessed spike it prints "No unprocessed spikes
   found" and exits (lines 35-40) before any copy. The `<metadata>` section of `SKILL.md` (lines 45-53) lists
   001-005, exactly the five spike directories under `.planning/spikes/`. No other installed GSD file writes spike
   sources: `grep -rn 'sources/' .claude/gsd-core .claude/commands .claude/agents | grep -i spike` prints only lines
   95, 130, 176 and 312 of spike-wrap-up.md, and the GSD readers of the skill (spike.md lines 56 and 133,
   plan-phase.md line 614, discuss-phase.md line 260) read `SKILL.md` and `references/*.md` only. So a rerun of the
   wrap-up writes nothing, and the deleted copies never come back. This plan therefore keeps the Processed Spikes list
   unchanged (a gate of Task 1 proves it).
2. **A later spike would get a new copy, and the skill says not to make one.** A wrap-up of a new spike (006 or later)
   would copy that spike's own sources into the skill and its template would write the "preserved in `sources/`"
   sentence again (spike-wrap-up.md lines 95, 130, 176). That is a new copy, not a regeneration of these, so it does
   not trigger the stop. The guard is one sentence in the Source Files section, the section the wrap-up rewrites, so
   the wrap-up agent reads it at the moment it would copy, and the project's rule "No deviation from GSD" then makes it
   ask the author. The claude-tracking step already fails on any such file left untracked. The roadmap plans no
   further spike.
3. **`.gitignore` stays as it is.** Its exception `!/.claude/skills/spike-findings-*/` (line 12) names the directory,
   not `sources/`, so the todo's condition for adjusting it ("if it lists `sources/`") is false. ADR-0014 admits the
   whole directory because the GSD wrap-up appends there; narrowing it to `SKILL.md` and `references/` would amend
   that decision for a spike the roadmap does not plan, and decision 2 already covers that case (Simplest first). The
   claude-tracking step judges the index against `.gitignore` and passes on the new tree.
4. **Leftovers outside the skill that name the copy.** `git grep` over every tracked file outside the planning records
   finds five, each fixed in Task 2:
   - `renovate.json5` line 29: the docker-compose `ignorePaths` glob for the copy; the `.planning/spikes/**` element
     and the comment of lines 26-28 stay true.
   - `_typos.toml` lines 46-48: an `extend-ignore-re` entry whose only finding sits in the README of spike 004 inside
     the copy. The original README is under `.planning/`, which `extend-exclude` already skips, so after the deletion
     the entry silences nothing and the file's own rule (each pattern silences exactly one finding) removes it.
   - `ArchitectureScopes.kt` lines 55-57 and 68 (KDoc): they place spike sources under `.claude/skills` and call
     them a vendored copy. The sources under `.planning/spikes` stay below a dot directory, so the rest of each
     sentence stays true.
   - `CompilerSuppressionArchitectureTest.kt` lines 27-28 (KDoc): a sentence that restates the scope fact that
     `ArchitectureScopes` owns. Removing it resolves the ADR-0029 question 2 finding in the same edit, and the sentence
     before it already names `ArchitectureScopes.kotlinScripts`.
   - `docs/agent-skills-survey.md` line 84: the forward note that unit C3 drops the copy. The survey is a page for
     people that states the current state, as the C2 rename row shows ("renamed from verify-touched-modules").
   Records stay as written: `.planning/quick/`, `.planning/phases/`, `.planning/notes/`, `.planning/todos/completed/`,
   `.planning/quick-batches/`, `.planning/debug/` and the Pending Todos bullet of `.planning/STATE.md`, which the
   batch coordinator owns.
5. **Checks of the changed files.** REUSE: the aggregate `**` annotation of `REUSE.toml` covers every remaining file
   and no annotation names the copy, so `REUSE.toml` does not change and `reuse lint` proves it. The KDoc change makes
   `:code-rules:check`, both architecture suites, `spotlessCheck` and one Qodana run due (verify-before-commit
   sections 2 and 3). The `renovate.json5` change makes the renovate lint step and an extract dry run due; a lookup
   dry run is not, because the change touches only which files the docker-compose manager reads, never an update
   rule or a group. `docs/agent-skills-survey.md` is formatted by Prettier through Spotless and read by Vale.
   Spotless skips `.planning/` and `.claude/`, so the edited skill files are wrapped by hand at 120 columns and never
   passed to Prettier.
6. **Copies hold nothing the record lacks.** `cmp` of each of the 47 copies against `.planning/spikes/<same path>`
   found no difference, and every original is tracked. Task 1 repeats this before the deletion.
7. **Governed paths.** `renovate.json5` and `_typos.toml` are governed (`governance/governed-paths.txt`): edit them
   with the Edit tool only, and the pull request needs the author's `governance-approved` label, which the
   orchestrator asks for. No other file of this plan is governed.
8. **Worktree.** The executor may run in an agent worktree, where the untracked `.claude/gsd-core` is absent. `G` is
   `.claude` when `.claude/gsd-core/workflows/spike-wrap-up.md` exists in the checkout, else `<main>/.claude`, where
   `<main>` is the path on the `gitdir:` line of the worktree's `.git` file cut before `/.git/worktrees/` (read the
   file, no git command). `T` is `$G/gsd-core/bin/gsd-tools.cjs`. Each git command runs on its own, never inside a
   loop, an `&&` chain or a redirect (Working Rule "Git in a worktree"). The GSD commit helper drops deletions
   (UP-0033), so every commit of this plan uses plain `git add`, `git rm` and `git commit`.
9. **ADR-0029 review.** The executor asks the four questions of ADR-0029 Confirmation about the whole of each touched
   artifact. A "no" that this change causes is fixed here. A "no" that a pending todo covers is reported with that
   todo. A "no" that no todo covers and this change did not cause goes into the SUMMARY with the artifact, the
   question and the evidence; it is not fixed and no todo is filed here.
</planning_decisions>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate`): the detector of `bin/lib/api-coverage.cjs` returned `detected: false`
  (exit 1, no signals) over the item description and over this plan text, so no `COVERAGE.md` is written. The plan
  integrates no external service.
- Assumption delta: `assumption-delta scan 261221-htn` returned `skipped: true, reason: phase_unresolved`, because a
  quick task has no ROADMAP section, so the checkpoint does not fire. The change removes a second home rather than
  adding one, so there is no identity decision to record.
- Schema push gate: no schema-relevant file (Payload, Prisma, Drizzle, Supabase or TypeORM pattern) is in scope;
  skipped.
- Security (`workflow.security_enforcement`, ASVS level 1, block on `high`): the `<threat_model>` below; it holds no
  high threat, and every medium threat is mitigated.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "the skill has one home for the spike sources": re-check the stop condition, delete the copy, repoint the skill</name>
  <files>.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md, .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md, .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md, .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md, .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md, .claude/skills/spike-findings-axon5-dcb-courses/sources/ (deleted)</files>
  <precondition>The installed spike-wrap-up workflow still copies sources only for spikes missing from the skill's Processed Spikes list, no other installed GSD file writes spike sources into the skill, the list names exactly the spike directories under `.planning/spikes/`, and each of the 47 copies equals its tracked original (step 2); otherwise stop before any change and report.</precondition>
  <reversibility rating="reversible">Git history keeps every removed file and the tracked originals stay in `.planning/spikes/`; the author settled the decision on 2026-12-20, so no checkpoint is added.</reversibility>
  <read_first>
    - .planning/todos/pending/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md
    - $G/gsd-core/workflows/spike-wrap-up.md lines 22-40, 86-96, 127-131 and 167-187 ($G of planning decision 8)
    - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md (whole file, 53 lines)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md lines 70-73
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md lines 30-35 and 62-65
    - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md lines 6-12 and 71-74
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md lines 9-15 and 94-97
  </read_first>
  <action>
1. Resolve `G` and `T` as planning decision 8 says, and set `S` to `.claude/skills/spike-findings-axon5-dcb-courses`
   and `W` to `$G/gsd-core/workflows/spike-wrap-up.md`.
2. Re-check the stop condition of planning decision 1, each command on its own, and keep every output for the
   SUMMARY and the todo Outcome:
   (a) `grep -n 'processed_spikes' "$W"` prints the gather line that reads the skill's processed_spikes list and
   filters those spikes out;
   (b) `grep -n '^For each included spike:' "$W"` prints the first line of the copy_sources step;
   (c) `grep -n 'No unprocessed spikes found' "$W"` prints the message of the gather step's exit;
   (d) `grep -rn 'sources/' "$G/gsd-core" "$G/commands" "$G/agents" | grep -i spike` prints lines of
   `workflows/spike-wrap-up.md` only;
   (e) the Processed Spikes command of the verify below prints nothing (the list equals the spike directories);
   (f) `find "$S/sources" -type f | wc -l` prints 47, and the loop
   `find "$S/sources" -type f | while read -r f; do r=${f#"$S/sources/"}; cmp -s "$f" ".planning/spikes/$r" || echo "DIFF $r"; done`
   prints nothing.
   If (a), (b) or (c) prints nothing, (d) prints a line of any other file, (e) prints a difference, or (f) prints
   another count or a DIFF line: stop here with no change and no commit, and report the outputs as the evidence that
   the workflow would regenerate the copies or that a copy holds content the record lacks.
3. Delete the copy directory with one git command on its own: `git rm -r -q -- .claude/skills/spike-findings-axon5-dcb-courses/sources`.
4. `SKILL.md`, with the Edit tool and no formatter: replace the paragraph under `## Source Files` (lines 41-42) with
   two sentences, wrapped at 120 columns: the source files of every processed spike stay in `.planning/spikes/`, one
   directory per spike; a wrap-up copies none of them into this skill, so each file keeps one home (ADR-0029,
   question 2). Keep the heading, which the wrap-up template writes. Change no other line: above all the Processed
   Spikes list of `<metadata>` (lines 45-53), which is what keeps the wrap-up from copying the five spikes again
   (planning decision 1), and the requirement on line 26.
5. The four reference files, with the Edit tool: point every mention of the copy at the tracked record. Write each
   path in full with its spike directory name (no ellipsis), so the verify can test that it exists, and keep every
   changed line within 120 columns, rewrapping its paragraph or list item by hand. Keep the template wording "Source
   files available in:" of each Origin section.
   - `axon-server-runtime.md` line 73: the Origin line names `.planning/spikes/003-axon-server-compose-dcb-hostname/`
     and `.planning/spikes/004-axon-server-licence-restart-token/`, with a line break after the comma.
   - `container-images.md` line 34: the verified file is
     `.planning/spikes/005-paketo-web-and-boot-images/web-custom/nginx.conf`; line 65: the Origin line names
     `.planning/spikes/005-paketo-web-and-boot-images/`.
   - `decision-capture-and-retries.md` line 10: the full code is in
     `.planning/spikes/001-decision-record-capture/src/main/kotlin/spike/capture/`; line 74: the Origin line names
     `.planning/spikes/001-decision-record-capture/`.
   - `kotlin-ids-tags-serialization.md` line 12: the codec is in
     `.planning/spikes/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/typeid/TypeId.kt` (rewrap list item 1,
     lines 10-14); line 97: the Origin line names `.planning/spikes/002-kotlin-tags-jackson-typeid/`.
6. Run the verify below and `git ls-files -- .claude/skills/spike-findings-axon5-dcb-courses/sources` (on its own; it
   must print nothing). Fix every finding at its root, with no suppression or baseline.
7. Stage the five edited files with one `git add` on their paths, then commit with `git commit` (each command on its
   own): `docs(quick-261221-htn): drop the copied spike sources from the spike-findings skill`. The pre-commit hook
   screens the staged files; fix any finding at its root and commit again.
  </action>
  <verify>
    <automated>S=.claude/skills/spike-findings-axon5-dcb-courses; test ! -e "$S/sources" && test "$(cat "$S/SKILL.md" "$S"/references/*.md | grep -c 'sources/')" -eq 0 && test "$(sed -n '/^## Source Files/,/^## Processed Spikes/p' "$S/SKILL.md" | grep -c '\.planning/spikes/')" -ge 1 && test "$(ls -d .planning/spikes/[0-9][0-9][0-9]-*/ | xargs -n1 basename | tr '\n' ' ')" = "$(sed -n '/^## Processed Spikes/,$s/^- //p' "$S/SKILL.md" | tr '\n' ' ')" && test -z "$(grep -ho '\.planning/spikes/[^` ,)]*' "$S/SKILL.md" "$S"/references/*.md | sort -u | while read -r p; do test -e "$p" || echo "$p"; done)" && test "$(grep -ho '\.planning/spikes/0[0-9][0-9]-[^` ,)]*' "$S"/references/*.md | sort -u | wc -l)" -ge 8 && mise x -- scripts/lint.sh claude-tracking reuse latin-script link-cycles typos</automated>
    Baselines at planning (HEAD 21dac406): copy files on disk [HEAD=47 EXPECT==0]; `sources/` lines in SKILL.md and
    references [HEAD=9 EXPECT==0]; `.planning/spikes/` in the Source Files section [HEAD=0 EXPECT>=1]; differences
    between the Processed Spikes list and the spike directories, a guard
    [HEAD=0 EXPECT==0 @21dac406 GUARD MUTATION: delete one line of the Processed Spikes list of SKILL.md]; named paths
    that do not exist, a guard
    [HEAD=0 EXPECT==0 @21dac406 GUARD MUTATION: write a pointer with an ellipsis or a wrong spike directory name];
    distinct spike paths in the references [HEAD=0 EXPECT>=8]; tracked copy files that `git ls-files` lists
    [HEAD=47 EXPECT==0].
  </verify>
  <done>The copy directory is gone from the tree and the index; SKILL.md's Source Files section and the eight pointers
  of the four reference files name existing paths under `.planning/spikes/`; the Processed Spikes list is unchanged
  and still names every spike directory; the claude-tracking, reuse, latin-script, link-cycles and typos lint steps
  pass; one commit holds the deletion and the five edits. Or, when the precondition failed: no change, no commit, and
  a report with the evidence.</done>
</task>

<task type="auto">
  <name>Task 2: Remove the leftovers that named the copy: Renovate glob, typos pattern, Konsist scope KDoc, survey note</name>
  <files>renovate.json5, _typos.toml, tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt, docs/agent-skills-survey.md</files>
  <read_first>
    - renovate.json5 lines 18-30
    - _typos.toml (whole file, 56 lines)
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt lines 50-75
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt lines 15-30
    - docs/agent-skills-survey.md lines 78-90
    - .claude/skills/verify-before-commit/SKILL.md sections 2, 3 and 4
  </read_first>
  <action>
1. `renovate.json5` (governed, Edit tool only, planning decision 7): the docker-compose entry on line 29 keeps only
   the spike record, `"docker-compose": { ignorePaths: [".planning/spikes/**"] },`. The comment of lines 26-28 stays.
2. `_typos.toml` (governed, Edit tool only): remove the `extend-ignore-re` entry of lines 46-48, its two comment
   lines that name the README of spike 004 inside the removed copy and its pattern line (planning decision 4). Leave
   every other entry as it is.
3. `ArchitectureScopes.kt`, KDoc only: in the KDoc of `kotlinSources()` (lines 55-58) the first sentence reads
   "Konsist skips every directory whose name starts with a dot, so the spike sources under `.planning/spikes`, which
   are not project code, and the agent worktrees under `.claude/worktrees` are not scanned." In the KDoc of
   `kotlinScripts()` (line 68) the parenthesis reads "(the spike sources and the agent worktrees)". Neither place
   keeps `.claude/skills` or the adjective that called the spike sources a vendored copy. No code changes.
4. `CompilerSuppressionArchitectureTest.kt`, KDoc only: delete the last sentence of the scope paragraph (lines 27-28,
   the one that says which hidden directories both scopes skip and that they are not project code). It restates a
   fact that the KDoc of `ArchitectureScopes` owns (ADR-0029, question 2), and the sentence before it already names
   `ArchitectureScopes.kotlinScripts`. No code changes.
5. `docs/agent-skills-survey.md` line 84: in the Evidence cell of the `spike-findings-axon5-dcb-courses` row, the
   second sentence becomes "C3 dropped its copied sources." Then run
   `mise x -- ./gradlew spotlessApply --console=plain`, which realigns the table with Prettier and lets ktfmt rewrap
   the KDoc. Spotless skips `.planning/` and `.claude/`, so it touches no file of Task 1.
6. Run the verify below, fix every finding at its root with no suppression, baseline or skipped task, then stage the
   five files with one `git add` and commit with `git commit`, each on its own:
   `chore(quick-261221-htn): drop the leftovers that named the spike source copy`.
7. After that commit (Renovate on the local platform reads only files that `git ls-files` lists), run the extract
   dry run with no token: create a log directory with `mktemp -d`, run
   `LOG_LEVEL=debug mise x -- renovate --platform=local --dry-run=extract` from the repository root with its output in
   `renovate.log` there and its exit status appended as the last line, then apply the log gates of the verify. A
   positive count of 0 means the run printed no extraction: read the log tail, fix the invocation, not the gate, and
   run it again.
8. Run Qodana once, in the foreground with a tool timeout that covers the run, after the code commit:
   `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261221-htn" scripts/qodana.sh`. Exit 0 passes. Exit 255
   means findings: fix them at their cause, commit, and run it again. Any other exit means no analysis ran: report the
   task as blocked with the output (verify-before-commit sections 3 and 6).
  </action>
  <verify>
    <automated>A=tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt; C=tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt; test "$(grep -c 'ignorePaths: \[".planning/spikes/\*\*"\]' renovate.json5)" -eq 1 && test "$(grep -c 'mis-set' _typos.toml)" -eq 0 && test "$(cat "$A" "$C" | grep -c 'vendored spike')" -eq 0 && test "$(grep -c 'claude/skills' "$A")" -eq 0 && test "$(grep -c 'C3 drops its copied sources' docs/agent-skills-survey.md)" -eq 0 && test "$(grep -c 'C3 dropped its copied sources' docs/agent-skills-survey.md)" -eq 1 && mise x -- scripts/lint.sh renovate typos vale && mise x -- ./gradlew :code-rules:check :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain</automated>
    After the commit: the last line of `renovate.log` is `exit 0`;
    `grep -cE '"packageFile": ?"' "$d/renovate.log"` is at least 1 (the run extracted package files); and
    `grep -cE '"packageFile": ?"(\.planning/spikes|\.claude/)' "$d/renovate.log"` is 0. Then `scripts/qodana.sh`
    exits 0.
    Baselines at planning (HEAD 21dac406): the spike-only `ignorePaths` [HEAD=0 EXPECT==1]; the removed pattern word
    in `_typos.toml` [HEAD=2 EXPECT==0]; vendored-copy wording in the two KDoc files [HEAD=3 EXPECT==0];
    `claude/skills` in ArchitectureScopes.kt [HEAD=1 EXPECT==0]; the forward note [HEAD=1 EXPECT==0]; the past-tense
    note [HEAD=0 EXPECT==1]; spike or `.claude/` package files in the extract, a guard kept by the remaining glob
    [HEAD=0 EXPECT==0 @21dac406 GUARD MUTATION: drop the .planning/spikes element from the docker-compose ignorePaths].
  </verify>
  <done>No live file outside the planning records names the removed copy; the renovate, typos and vale lint steps,
  `:code-rules:check`, both architecture suites and spotlessCheck pass on the committed change; the Renovate extract
  dry run exits 0 and extracts no package file under `.planning/spikes/` or `.claude/`; Qodana exits 0 on the
  committed HEAD.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo with the evidence and run every gate over the whole tree</name>
  <files>.planning/todos/completed/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md, .planning/todos/pending/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md (removed by the todo verb)</files>
  <read_first>
    - .planning/todos/pending/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md
    - .planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md (the Outcome form)
  </read_first>
  <action>
1. Close the todo through GSD: `node "$T" todo complete 2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md`
   ($T of planning decision 8).
2. Append a section `## Outcome` to the completed file with the Edit tool, in the form of the completed rename todo
   named in read_first: done in quick task 261221-htn (2026-12-21). It says, in plain sentences: the stop condition
   was checked and does not fire (the gather step filters out the spikes of the Processed Spikes list, which names
   001-005, the only spike directories; copy_sources runs only for the others; no other installed GSD file writes spike
   sources; GSD 1.25.0, or the version Task 1 found), and all 47 copies equalled their tracked originals; the copy
   directory is gone, and the Source Files section and the reference pointers name `.planning/spikes/`; the Renovate
   glob, the typos pattern, the two KDoc passages and the survey note that named the copy were removed or updated;
   `.gitignore` is unchanged because its exception names the directory and no copy path; a wrap-up of a new spike
   would copy that spike's sources into the skill again, and the Source Files section now tells it not to; and the plan
   directory `.planning/quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/` in a code span.
3. Stage with plain `git add` on the completed path, then `git add` on the pending path, which stages its removal
   (UP-0033), and commit with `git commit`, each command on its own:
   `docs(quick-261221-htn): close the spike sources todo`. Do not edit `.planning/STATE.md`: the batch coordinator
   owns it.
4. Run every gate over the whole tree (Working Rules "Lint before every push" and "Verify after every fix round"): the
   verify below, whose full lint run includes the shell-tests step and with it `scripts/test-doctor.sh`, which the todo
   names. Then `git diff --name-status origin/main...HEAD` on its own: outside `.planning/quick/` it must list exactly
   the paths of `files_modified` and `files_deleted` of this plan. Fix any finding at its root and commit the fix.
  </action>
  <verify>
    <automated>F=2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md; test -f ".planning/todos/completed/$F" && test ! -e ".planning/todos/pending/$F" && test "$(grep -c '^## Outcome' ".planning/todos/completed/$F")" -eq 1 && mise x -- scripts/lint.sh && mise x -- reuse lint</automated>
    Baselines at planning (HEAD 21dac406): completed todo files [HEAD=0 EXPECT==1]; pending todo files
    [HEAD=1 EXPECT==0]; Outcome headings in the completed file [HEAD=0 EXPECT==1].
  </verify>
  <done>The todo is in `.planning/todos/completed/` with an Outcome that records the evidence; `.planning/STATE.md` is
  untouched; the full `mise x -- scripts/lint.sh` and `reuse lint` pass on the committed tree; the branch diff outside
  `.planning/quick/` matches the plan's file lists.</done>
</task>

</tasks>

<source_audit>
| Source item | Covered by |
|-------------|------------|
| GOAL: the skill holds no copied spike sources | Task 1 steps 3-5, truth 1 |
| GOAL: the SKILL.md lines that pointed at the copy point at the owner the todo names | Task 1 step 4, truth 2 |
| GOAL: `.gitignore` exceptions and the claude-tracking step agree with the new tree | Planning decision 3, Task 1 and Task 3 verify, truth 5 |
| GOAL: REUSE annotations still cover every tracked file | Planning decision 5, Task 1 verify (reuse step), Task 3 verify (`reuse lint`) |
| GOAL: stop and report if spike-wrap-up would regenerate the copies | Planning decision 1 (checked: it would not), Task 1 precondition and step 2 |
| GOAL: `mise x -- scripts/lint.sh` and `reuse lint` pass | Task 3 verify |
| GOAL: the todo is closed with an Outcome | Task 3 steps 1-3 |
| Todo: point `SKILL.md:41` to `.planning/spikes/` | Task 1 step 4 |
| Todo: adjust the `.gitignore` exception if it lists the copy | Planning decision 3 (it does not) |
| Todo: verification link-cycles, REUSE, `scripts/test-doctor.sh` | Task 1 verify, Task 3 verify (shell-tests step) |
| Constraint: STATE.md not edited by the item | Task 3 step 3, truth 7 |
| Constraint: governed paths with the file tools; no Prettier on `.planning/` or `.claude/` | Planning decisions 5 and 7, Task 2 steps 1, 2 and 5 |
| REQ AIDEV-03: `.claude/` tracked selectively, the claude-tracking step checks the tree | Planning decision 3, truth 5 |
| Verification skill: module checks, architecture suites, Qodana for the KDoc change; Renovate dry run | Task 2 steps 6-8 |
| ADR-0029 review of every touched artifact | Planning decision 9, output section |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| GSD spike-wrap-up to the tracked skill | An upstream workflow writes into `.claude/skills/spike-findings-*/` and could put copies back |
| tracked spike record to every reader of the skill | Agents follow the skill's pointers; a pointer to a missing path sends them nowhere |
| governed configuration to every gate | `renovate.json5` and `_typos.toml` decide what Renovate reads and what typos reports |
| repository to Renovate and Qodana runs | Local dry runs read the tracked tree; their logs hold repository paths only |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-htn-01 | Tampering | spike-wrap-up regenerating the removed copies, so the deletion does not last | medium | mitigate | Task 1 precondition and step 2 re-check the gather filter, the copy step and every other GSD writer before any change; the Task 1 verify proves the Processed Spikes list still names every spike directory |
| T-261221-htn-02 | Repudiation | a copy that held content the spike record lacks, lost by the deletion | medium | mitigate | Task 1 step 2 (f) compares each of the 47 copies with its tracked original by `cmp` and stops on any difference; git history keeps every removed file |
| T-261221-htn-03 | Denial of service | a skill pointer to a path that does not exist | medium | mitigate | Paths written in full; the Task 1 verify tests that every named `.planning/spikes/` path exists and that the references name at least eight |
| T-261221-htn-04 | Tampering | governed `renovate.json5` and `_typos.toml` | medium | mitigate | Edit tool only, so the hooks of ADR-0015 ask; the pull request needs the author's `governance-approved` label; the renovate and typos lint steps pass |
| T-261221-htn-05 | Denial of service | Renovate reading spike compose files after the glob change, opening noise pull requests | low | mitigate | The `.planning/spikes/**` element stays; the extract dry run of Task 2 must extract no package file under `.planning/spikes/` or `.claude/` |
| T-261221-htn-06 | Tampering | a new copy written by a wrap-up of a future spike | low | mitigate | The Source Files section tells the wrap-up to copy nothing; the claude-tracking step fails on any file it leaves untracked |
| T-261221-htn-07 | Information disclosure | paths printed in the Renovate and Qodana logs | low | accept | No token is passed to Renovate; the logs hold repository paths of public tracked files and stay in a temporary directory |
| T-261221-htn-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; every tool is the one pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree, and Task 2's Renovate extract gates and Qodana run
  pass after its commit.
- `git diff --name-status origin/main...HEAD`, outside `.planning/quick/`, lists the 47 removed copy files, the moved
  todo and the ten modified files of `files_modified`, and nothing else.
- `git ls-files -- .claude/skills/spike-findings-axon5-dcb-courses` lists `SKILL.md` and the four files of
  `references/` only.
</verification>

<success_criteria>
The spike sources have one home, `.planning/spikes/`; the skill points there and tells a later wrap-up to copy nothing;
the installed spike-wrap-up would copy nothing back, because the Processed Spikes list is intact; no live file names
the removed copy; `.gitignore` and REUSE need no change and their checks pass; the todo is closed with the evidence;
the full lint run, `reuse lint`, the `:code-rules` gates and Qodana pass.
</success_criteria>

<output>
Create `.planning/quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/261221-htn-SUMMARY.md`
when done. Besides the usual sections it holds:

- the outputs of the stop-condition check of Task 1 step 2, (a) to (f), with the GSD version found;
- the answers to the four review questions of ADR-0029 for the whole of every touched artifact, each "no" with its
  fix in this task, its covering pending todo, or the evidence for the orchestrator (planning decision 9);
- the owner of each rule the change touches, as the objective lists them;
- the note that the pull request touches the governed `renovate.json5` and `_typos.toml` and needs the author's
  `governance-approved` label;
- a Verification list as the verification skill prescribes: each command verbatim, its result and the commit.
</output>
