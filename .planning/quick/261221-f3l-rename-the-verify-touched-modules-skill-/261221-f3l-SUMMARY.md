---
phase: quick-261221-f3l
plan: 01
subsystem: tooling
tags: [claude-skills, agent_skills, gsd-config-policy, generate-claude-md, adr-0043, adr-0029]

requires:
  - phase: quick-261221-ccr
    provides: .gitignore as the one list of tracked project skills, checked by the claude-tracking lint step
provides:
  - The pre-commit verification skill under the name verify-before-commit, tracked as a git rename
  - agent_skills of gsd-executor and gsd-code-fixer, their policy and the Project Skills table pointing at it
  - Every live citation naming the new skill, and the old name only in completed records
affects: [ADR-0029 audit unit C4 todos, AIDEV-02 plugin migration, verify-before-commit rule owners]

actuals:
  tokens: 14300
  tasks: 3
  commits: 4
plan_head_before: 69935fdd2cba3c2fac61fcd28c983d129a4a886d
plan_head_after: f9928156d4f1a67aef4432cb07ca336477135c23
commits: 4

tech-stack:
  added: []
  patterns:
    - "One commit carries a skill move and everything that loads it (exception, agent_skills, policy, generated table)"
    - "A reproducible record rule decides which hits of an old name stay"

key-files:
  created:
    - .claude/skills/verify-before-commit/SKILL.md
  modified:
    - .gitignore
    - .planning/config.json
    - governance/gsd-config-policy.json
    - .claude/CLAUDE.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/REQUIREMENTS.md
  deleted:
    - .claude/skills/verify-touched-modules/SKILL.md
    - .planning/todos/pending/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md

key-decisions:
  - "The skill keeps its description and every rule, only the name and heading change (planning decision 2)"
  - "The old name stays in completed records by the R1, R2 and R3 rule of planning decision 1"
  - "The generator's plain run drops one blank line before the Anti-Patterns heading of .claude/CLAUDE.md, accepted as generator output"

requirements-completed: [AIDEV-02, AIDEV-03]

duration: 18min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-f3l Plan 01: Rename the verify-touched-modules skill Summary

**The pre-commit verification skill is now `verify-before-commit`: tracked as a git rename, loaded by the executor and the code fixer without a warning, cited by name everywhere it is live, and left under its old name only in completed records, as one command proves.**

## Performance

- **Duration:** 18 min
- **Started:** 2026-12-21T04:03:00Z (approximate; the start time was not captured at launch)
- **Completed:** 2026-12-21T04:21:03Z
- **Tasks:** 3 (one tracer, two auto)
- **Files modified:** 24 (against the plan base `69935fdd`)

## Accomplishments

- Moved `.claude/skills/verify-touched-modules/SKILL.md` to `.claude/skills/verify-before-commit/SKILL.md` with
  `git mv` (R099: only the `name` line and the heading changed), and repointed the `.gitignore` exception, both
  `agent_skills` entries of `.planning/config.json` and `governance/gsd-config-policy.json`, and the Project Skills row
  of `.claude/CLAUDE.md` in one commit.
- Repointed the four skills that cite it, ADR-0004 and ADR-0043 (both dated 2026-12-21 with an update note of quick task
  261221-f3l), AIDEV-02, `docs/tooling.md`, the survey row, the three map documents, the Working Rules line and five
  pending todos.
- Closed the rename todo through the GSD `todo complete` verb with an Outcome section and removed its bullet from the
  Pending Todos of `.planning/STATE.md`.
- Proved the record rule with one command: 0 unclassified live hits, 270 files hold the old name, all in completed
  records, dated notes or the one title citation.

## Task Commits

1. **Task 1: move, tracking, agent_skills and the skills table (tracer)** - `5e8e2d47` (docs)
2. **Task 2: skills, ADRs, AIDEV-02 and pages for people** - `8f3f9055` (docs)
3. **Task 3a: map, Working Rules and pending todos** - `de351a18` (docs)
4. **Task 3b: close the rename todo and refresh Pending Todos** - `f9928156` (docs)

**Tracer gate:** after Task 1 the agent-skills verb printed the new `SKILL.md` for `gsd-executor` and `gsd-code-fixer`
with no WARNING line, and `claude-tracking`, `claude-md`, `checkGsdConfigPolicy` and `spotlessCheck` passed, so
expansion went ahead.

## Files Created/Modified

- `.claude/skills/verify-before-commit/SKILL.md` - the renamed skill, name and heading only
- `.gitignore`, `.planning/config.json`, `governance/gsd-config-policy.json`, `.claude/CLAUDE.md` - tracking, loading, table
- four skills, `docs/adr/0004-...`, `docs/adr/0043-...`, `.planning/REQUIREMENTS.md`, `docs/tooling.md`,
  `docs/agent-skills-survey.md` - live citations and the two dated ADR notes
- `.planning/codebase/{ARCHITECTURE,CONVENTIONS,TESTING}.md`, five pending todos - citations, line numbers unchanged
- `.planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md` - closed todo
- `.planning/STATE.md` - one bullet of Pending Todos removed

## Decisions Made

- Followed the plan's planning decisions 1 to 12 as written. The one choice made during execution is how to treat the
  blank line the generator dropped, see Deviations.
- The measured baseline of live hits at the plan base `69935fdd` is 50 in 24 files by the record rule (the plan's
  figure; the plan checker's advisory said 51 in 25). Afterwards: 0.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The plain generator run drops one blank line in `.claude/CLAUDE.md`**

- **Found during:** Task 3, step 2 (regeneration of `.claude/CLAUDE.md`)
- **Issue:** The plan expected the Task 3 regeneration to change exactly two lines (the Working Rules line and the
  "No suppressions or baselines" bullet), and the whole-task numstat against the fork point to read `3 3`. The plain run
  of `generate-claude-md` also deletes the blank line between that bullet and `## Anti-Patterns`. With the committed
  `ARCHITECTURE.md` the generator reproduces the blank line, and with the changed bullet text it does not (checked by
  generating from both versions of `ARCHITECTURE.md` into scratch copies). The generator only ever joins bullets, so the
  blank line was a leftover of an earlier run.
- **Fix:** None by hand. ADR-0028 forbids a hand edit of a generated section and the generator output is the rule. The
  `claude-md` lint step passes on the result (it compares normalised sections).
- **Files modified:** `.claude/CLAUDE.md`
- **Verification:** `mise x -- scripts/lint.sh` (all 15 steps passed). `git diff --numstat origin/main...HEAD --
  .claude/CLAUDE.md` reads `3 4` instead of `3 3`: three changed lines (Project Skills row, Architecture bullet, Working
  Rules line) plus the one deleted blank line. The advisory's assertion is therefore `3 4`, not `3 3`. The orchestrator
  may want to adjust plan truth 5 accordingly.
- **Committed in:** `de351a18`

---

**Total deviations:** 1 auto-fixed (1 blocking, whitespace only)
**Impact on plan:** None on behaviour. One whitespace line differs from the plan's count.

## Classification of the remaining hits of the old name

`git grep -n -i -E 'verify[ _-]touched[ _-]modules'` at `f9928156` lists 270 files. The rule of planning decision 1 puts
every one in a class:

- **R1, history paths, 264 files:** `.planning/quick/` 235, `.planning/phases/` 6, `.planning/quick-batches/` 6,
  `.planning/debug/` 4, `.planning/notes/` 2, `.planning/todos/completed/` 8 (including the closed rename todo),
  `docs/upstream/` 2, `.planning/RETROSPECTIVE.md` 1.
- **R2, dated lines inside live files, 5 files, 6 lines:** `.planning/STATE.md:366` and `:368` (rows of Quick Tasks
  Completed), `docs/adr/0004-gsd-configuration.md:571` and `docs/adr/0043-...md:192` (the update notes of this task),
  `docs/adr/0029-...md:366` and `docs/adr/0048-...md:171` (existing dated notes, not edited).
- **R3, title citation, 1 file:** `.planning/todos/pending/2026-12-20-make-the-pre-commit-verification-skill-the-one-owner-of-its.md:36`
  names the rename todo by its title, which stays the title of the completed record.

The record rule as one command (Task 3 verify) printed `unclassified: []`. Changed record files against the fork point:
only the completed rename todo.

## ADR-0029 review (the four questions, about every touched artifact as a whole)

Q1 one purpose with one reason to change, Q2 every rule written only there, Q3 links point to owners, Q4 the name states
the purpose.

| Artifact | Q1 | Q2 | Q3 | Q4 | Finding and where it is covered |
| --- | --- | --- | --- | --- | --- |
| `.claude/skills/verify-before-commit/SKILL.md` | yes | no | yes | yes | Q2: three rules are written again elsewhere. Covered by the todos "Make the pre-commit verification skill the one owner of its rules" and "Make claude.md the one owner of the waiting rule". Q4 was the finding of this task and is fixed. |
| `.gitignore` | yes | yes | yes | yes | none |
| `.planning/config.json`, `governance/gsd-config-policy.json` | yes | yes (the policy is a pinned whole-file copy by decision of ADR-0004) | yes | yes | none |
| `.claude/CLAUDE.md` | yes | generated sections copy their sources by design (ADR-0028) | yes | yes | none caused here; the generated copies stay the subject of the C4 todos |
| complete-hand-made-pull-request, dependency-conflict-resolver, spring-context-di-reasoning, update-dependencies | yes | yes | yes, each cites the verification skill as the owner of the checks | yes | none |
| `docs/adr/0004-gsd-configuration.md` | no | yes | yes | yes | Q1: many decisions in one ADR. Covered by "Split ADR-0004 into agent wiring, gates and review tooling". |
| `docs/adr/0043-...md` | yes | no | yes | yes | Q2: it restates the scope of each admitted skill. Covered by "Stop restating the scope of each admitted skill in ADR-0043". |
| `docs/tooling.md` | no | no | yes | yes | Covered by "Trim docs/tooling.md to tool reference and person how-tos" and "Make docs/tooling.md the one owner of the install-and-build steps". |
| `.planning/codebase/*.md` (the three citing lines) | yes | yes, each line cites the owner | yes | yes | none |
| `.planning/REQUIREMENTS.md`, line AIDEV-02 | yes | **no** | **no** | yes | **Not covered by any pending todo.** The line lists the admitted skills by name, which `codebase-map-citations` section 4 calls a mention that should cite ADR-0043 instead. The rename edits one more entry of that list. Reported for the orchestrator, not fixed and no todo filed (planning decision 11). |
| `docs/agent-skills-survey.md`, row 53 | yes | yes | **no** | yes | **Not covered by any pending todo.** The cell says "renamed by C2", which points a page for people at a unit of `.planning/notes/2026-12-20-adr-0029-audit-decisions.md` without a link or an owner. The wording was already in the row before this task. Reported for the orchestrator, not fixed. |

## Owners of the rules this change touches

- Which project skills exist and under which name: ADR-0043, section The admitted skills (the interim exception: AIDEV-02).
- The list of tracked skill directories: the exceptions of `.gitignore`, checked by the `claude-tracking` lint step.
- Which GSD agents load which skill: `agent_skills` in `.planning/config.json`, pinned by `governance/gsd-config-policy.json`
  and decided in ADR-0004; the steps of a change: the orchestrate-gsd skill.
- The steps of adding or renaming a project skill: the reconcile-knowledge skill.
- The generated sections of `.claude/CLAUDE.md`: `generate-claude-md` (ADR-0028).
- How a map document is edited by hand: the codebase-map-citations skill.
- The content of the verification rules: the skill itself, unchanged here.

## Governed paths

The pull request touches the governed `.planning/config.json` and `governance/gsd-config-policy.json` (two path lines
each, checked by numstat `2 2`), so it needs the author's `governance-approved` label. Both were edited with the Edit
tool only.

## Verification

All commands ran from the worktree root. `mise x --` prefixes are as in the plan.

- Task 1 verify block (agent-skills verb for both agents, name and heading lines, old directory absent, `.gitignore`,
  config and policy greps), then `mise x -- scripts/lint.sh claude-tracking claude-md` and
  `mise x -- ./gradlew checkGsdConfigPolicy spotlessCheck --console=plain`: all passed, BUILD SUCCESSFUL. Commit
  `5e8e2d47`. After the commit: `git diff -M --name-status origin/main...HEAD -- .claude/skills/` showed
  `R099 verify-touched-modules/SKILL.md -> verify-before-commit/SKILL.md`; numstat `1 1`, `2 2`, `2 2`.
- Task 2 verify block (greps b1 to b12) and
  `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  all passed, BUILD SUCCESSFUL in 21s. Commit `8f3f9055`.
- Task 3 greps c1 to c6, the file count of the old name (270, at least 250), and the record rule: `unclassified: []`.
  Commits `de351a18` and `f9928156`.
- `mise x -- scripts/lint.sh` on `f9928156`: 15 steps, 15 passed, 0 failed (shell-tests step 70 passed, 0 failed, which
  includes `scripts/test-doctor.sh`).
- `mise x -- ./gradlew spotlessCheck checkAdrs checkGsdConfigPolicy checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  on `f9928156`: BUILD SUCCESSFUL (the tasks reported UP-TO-DATE from the runs of Tasks 1 and 2, because no Task 3 file
  is an input of them).
- `git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md`: `3 4` (see Deviations).
- `git diff --name-only origin/main...HEAD -- <record paths>`: only the completed rename todo.
- Qodana did not run: no Kotlin or Gradle file changed.

## Issues Encountered

- The first attempt to edit the front matter line of the skill with a one-line Edit was refused by auto mode, which
  requires the whole front matter in `old_string`. Re-sent with the whole block; no content difference.
- The `Monitor` tool was not available, so the long lint run was awaited with a bounded loop on the background task's
  output file.

## Known Stubs

None.

## Threat Flags

None. The change adds no endpoint, auth path or schema; the threat register of the plan is mitigated as written
(T-261221-f3l-01: the agent-skills verb printed no WARNING for either agent).

## Self-Check: PASSED

- `.claude/skills/verify-before-commit/SKILL.md` FOUND; `.claude/skills/verify-touched-modules` absent.
- Commits `5e8e2d47`, `8f3f9055`, `de351a18`, `f9928156` are ancestors of HEAD.
- The completed rename todo FOUND with an Outcome section; the pending copy is absent.

## Gap fix after verification

The verifier found no gap in the goal and confirmed that the two ADR-0029 findings above are covered by no pending todo,
so the orchestrator fixed both in this task (commit 23b3a069, merged in 4efd3ff4):

- AIDEV-02 in `.planning/REQUIREMENTS.md` cites ADR-0043 for the admitted skills instead of naming them, step 4 of
  "Adding a project skill" in `reconcile-knowledge` drops AIDEV-02 from the per-skill edits, and the amendment paragraph
  of ADR-0043 says that AIDEV-02 cites it.
- Row 53 of `docs/agent-skills-survey.md` reads "verify-before-commit (renamed from verify-touched-modules)".

Gates after the fix: `mise x -- scripts/lint.sh` 15 of 15 passed; `spotlessCheck checkAdrs checkToolingInventory` and
both architecture suites passed.
