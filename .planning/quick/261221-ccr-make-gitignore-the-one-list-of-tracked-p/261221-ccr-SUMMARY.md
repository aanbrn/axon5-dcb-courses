---
phase: quick-261221-ccr
plan: 01
subsystem: tooling
tags: [lint, gitignore, claude-code-skills, doctor, shell-tests]

requires: []
provides:
  - the claude-tracking step of scripts/lint.sh, with ten fixture cases and one hostile-name case in scripts/test-lint.sh
  - .gitignore as the one list of tracked .claude/ files
  - a doctor script that checks the environment only
affects: [rename of verify-touched-modules (unit C2), split of scripts/lint.sh (unit D2), adding a project skill]

actuals:
  tokens: 17000
  tasks: 3
  commits: 4
plan_head_before: c910c1f1f60ca2f97555e3b3fbab96bcbf237f65
plan_head_after: a353621f29b21bf3e975cd0636c3e6b46e2b4c18

tech-stack:
  added: []
  patterns:
    - a lint step that judges the index with git ls-files and the repository's own .gitignore files only
    - one readonly constant for the prefix of GSD's skill directories, read by two steps

key-files:
  created: []
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - .gitignore
    - docs/tooling.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/adr/0034-doctor-diagnoses-the-environment.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .claude/skills/reconcile-knowledge/SKILL.md
    - .planning/REQUIREMENTS.md
    - .planning/STATE.md

key-decisions:
  - "A lint step, not a build-logic task: git's view of untracked files cannot be a cacheable Gradle input, and the step needs no JVM or GSD installation"
  - "The step passes --exclude-per-directory=.gitignore and never --exclude-standard, so the verdict does not depend on the machine"
  - "GSD's skill prefix is one constant of scripts/lint.sh that the claude-md and claude-tracking steps both read"

requirements-completed: [AIDEV-03, TOOL-03]

duration: 12min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-ccr Plan 01: Make .gitignore the one list of tracked project skills Summary

**A `claude-tracking` step in `scripts/lint.sh` checks the index against the exceptions of `.gitignore`, so that list is the only place that names a tracked skill, and `scripts/doctor.sh` no longer carries the check.**

## Performance

- **Duration:** about 12 min of commits (09:22 to 09:31 +0700), plus checks
- **Tasks:** 3
- **Files modified:** 13 (one deleted-and-recreated as a completed todo)

## Accomplishments

- `scripts/lint.sh` has a fifteenth step, `claude-tracking`, placed directly before `claude-md`. It fails on a file under
  `.claude/skills/` that git does not track (directories with GSD's `gsd-` prefix aside), on a tracked skill directory
  without a tracked `SKILL.md`, and on a `.claude/` file that is tracked although `.gitignore` ignores it. Each finding
  names the path and the fix. The Lint job picks it up through its `--ci --skip zizmor` run, with no workflow change.
- The step reads only the repository's `.gitignore` files (`git ls-files ... --exclude-per-directory=.gitignore`), so
  `.git/info/exclude` and a `core.excludesFile` change nothing. Paths are read NUL-separated, and a control character in
  a printed path becomes a question mark.
- `scripts/doctor.sh` and `scripts/test-doctor.sh` lost the old check, its cases and the fixture lines only it used.
  The git-failure case now asserts the `upstream-removal` skip, so it still proves that a later check runs.
- `.gitignore` keeps every pattern; its comments name no project skill and cite the lint step.
- The tooling page, ADR-0014, ADR-0043, ADR-0034, step 4 of Adding a project skill and the AIDEV-03 line cite the new
  owner. The three ADRs carry the date 2026-12-21 and a dated update note.
- The todo of 2026-12-20 is in `.planning/todos/completed/` with an Outcome section, and STATE.md no longer lists it.

## Task Commits

1. **Task 1: claude-tracking step and its cases** - `ebba6d50` (feat)
2. **Task 2: drop the check from doctor, reword the .gitignore comments** - `ae9c6868` (refactor)
3. **Task 3: repoint the documents** - `5a56a3aa` (docs), and **close the todo** - `a353621f` (docs)

**Plan metadata:** not committed by the executor; the orchestrator commits this SUMMARY and the PLAN.

## Files Created/Modified

- `scripts/lint.sh` - the step, `GSD_SKILL_PREFIX`, `CLAUDE_SKILLS_DIR`, header text, `STEP_IDS`
- `scripts/test-lint.sh` - the claude-tracking section, the counts raised to 15 steps
- `scripts/doctor.sh`, `scripts/test-doctor.sh` - the old check removed
- `.gitignore` - comments only
- `docs/tooling.md`, three ADRs, `.claude/skills/reconcile-knowledge/SKILL.md`, `.planning/REQUIREMENTS.md` - repointed
- `.planning/todos/...`, `.planning/STATE.md` - todo closed

## Decisions Made

Those of the plan (planning decisions 1 to 10) stand. One implementation choice: `scripts/test-doctor.sh` still stages
`.claude/settings.json` in `make_local_state`, because the linked-worktree case needs a commit and the claude-plugins
check reads that file from the worktree. The `CLAUDE.md` staging went, since only the old check read it.

## Deviations from Plan

None - plan executed exactly as written. Small choices inside the plan: a file directly under `.claude/skills/` is reported
by its own path in the same "holds files that git does not track" form, and an extra case proves that a file name with a
newline cannot forge a finding line (threat T-261221-ccr-04).

**Total deviations:** 0.

## Result lines

claude-tracking cases of `scripts/test-lint.sh` (all 474 assertions pass, 32 of them on this step):

- clean fixture with an untracked `gsd-installed/SKILL.md`: `exit 0`, `ok    claude-tracking`, no finding, no tool called
- unadmitted skill: `claude-tracking: .claude/skills/new-skill holds files that git does not track: SKILL.md`, exit 1,
  also under `--ci`
- `agents/openai.yaml` beside `only/SKILL.md`: `.claude/skills/only holds files ...: agents/openai.yaml`, exit 1
- unadded `whole/notes.md`; lookalike `whole-copy/`: each named, exit 1
- admitted directory with only `notes.md`: `.claude/skills/half has tracked files but no tracked SKILL.md`, exit 1
- `git add -f` of `.claude/agents/x.md` and of `forced/SKILL.md`: `... is tracked, but .gitignore ignores it`, exit 1
- `.git/info/exclude` plus a repository-local `core.excludesFile`: the finding stays, and a tracked file those lists
  ignore is no finding
- three kinds of finding in one fixture: all three named in one run

A mutation check (`--exclude-standard` in a copy of the script) made 14 of these assertions fail, so the machine-independence
cases bite.

Planted probe on the real tree: `.claude/skills/zz-planted-probe/SKILL.md` gave
`claude-tracking: .claude/skills/zz-planted-probe holds files that git does not track: SKILL.md`, exit 1; the probe was
removed and `git status --porcelain -- .claude` was empty.

## ADR-0029 review questions

| Artifact | Owner of its rule | Coupling and cohesion |
| --- | --- | --- |
| `claude-tracking` step | ADR-0036 (every Lint job check lives in `scripts/lint.sh`) | One reason to change: the list of tracked `.claude/` files, which it reads from `.gitignore`. It names no skill. |
| `GSD_SKILL_PREFIX` | GSD | Stated once and read by `claude-md` and `claude-tracking`. |
| `.gitignore` | ADR-0014 and ADR-0043 | The one list of tracked paths; comments name no skill. |
| `scripts/doctor.sh` | ADR-0034 | Checks the environment only; the repository-content check left. |
| docs, ADRs, reconcile-knowledge step 4, AIDEV-03 | each cites the step instead of restating it | Rename of a skill now edits `.gitignore`, ADR-0043 and the AIDEV-02 line. |

`scripts/lint.sh` as a whole is owned by the todo of unit D2, which splits it into one script per step.

## Pending todos that still name scripts/test-doctor.sh

For the orchestrator, with the new owner in mind (not edited here): the rename todos of 2026-12-20
(`rename-the-verify-touched-modules-skill-...`, `rename-the-codebase-map-citations-skill-...`,
`rename-the-complete-hand-made-pull-request-skill-...`), `move-the-steps-of-adding-a-project-skill-into-add-project-sk...`,
`reduce-scripts-doctor-sh-to-environment-checks-...`, `drop-the-copied-spike-sources-...`,
`make-checkupstreamrecords-the-one-owner-...`, `share-gsd-installation-facts-...`,
`split-shipping-ci-triage-...`, and the 2026-12-15 todo about shellcheck disable comments. A skill rename now needs no
doctor change: `scripts/test-lint.sh` and `scripts/lint.sh claude-tracking` are the check.

## Governance

The pull request touches the governed `scripts/lint.sh` and `scripts/doctor.sh`, so it needs the governance approval of
ADR-0015.

Admitting a skill used to edit the governed `scripts/doctor.sh`; it now edits `.gitignore`, which is not governed (threat
T-261221-ccr-06). The author left the choice to the orchestrator on 2026-12-21, and it was kept that way: governance
guards against an edit that switches a CI gate off or makes one pass, and a skill can do neither; it changes agent
behaviour, which shows in the reviewed diff, and every admission still needs the author's decision in ADR-0043.
Governing `.claude/skills/` would put a label on every small skill edit without guarding a gate.

## Known Stubs

None.

## Threat Flags

None. The threat register of the plan is mitigated as written (T-01 to T-04, T-07, T-08 by the step and its cases).

## Verification

- `mise x -- bash scripts/test-lint.sh`: 474 passed, 0 failed
- `mise x -- scripts/lint.sh` (all 15 steps, including `shell-tests`): 15 passed, 0 failed
- `bash scripts/test-doctor.sh`: 435 passed, 0 failed
- `bash scripts/doctor.sh --ci`: no failure, no line of the removed check (the warnings are the pre-existing
  upstream-removal reminders)
- `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest`: BUILD SUCCESSFUL
- `mise x -- scripts/lint.sh --list`: `claude-tracking` directly before `claude-md`
- Qodana not run: no Kotlin changed
- The grep gates of Tasks 2 and 3 return the expected values

## Self-Check: PASSED

Commits `ebba6d50`, `ae9c6868`, `5a56a3aa` and `a353621f` are ancestors of HEAD, and the completed todo exists at
`.planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md`.
