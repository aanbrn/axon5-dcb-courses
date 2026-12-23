---
phase: quick-261221-ccr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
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
  - .planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md
  - .planning/STATE.md
files_deleted:
  - .planning/todos/pending/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md
autonomous: true
requirements: [AIDEV-03, TOOL-03]

estimate:
  tokens: 85000
  raw_tokens: 170000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`mise x -- scripts/lint.sh claude-tracking` passes on the clean tree and fails, naming the path and how to fix it, when a directory under .claude/skills/ holds a file that git does not track (directories with GSD's own gsd- prefix aside), when a tracked skill directory has no tracked SKILL.md, and when a file under .claude/ is tracked although .gitignore ignores it"
    - "The verdict of the step depends only on the index and the repository's own .gitignore files: a pattern in .git/info/exclude or in a core.excludesFile changes nothing"
    - "The CI Lint job runs the new step with no workflow change, through its `--ci --skip zizmor` invocation, and `scripts/lint.sh --list` places claude-tracking directly before claude-md"
    - "scripts/doctor.sh has no claude-tracking check (no comment, no regex of skill names, no message, no call in main), scripts/test-doctor.sh has no case for it, and `bash scripts/test-doctor.sh` and `bash scripts/doctor.sh --ci` pass"
    - "The set of tracked project skills is written once, as the exceptions of .gitignore: no comment of .gitignore and no other check names a project skill, so adding or renaming a skill changes one list of tracked paths, while ADR-0043 and the AIDEV-02 line keep recording the author's admission"
    - "Every place that states a current rule and named the doctor check now cites the claude-tracking step of scripts/lint.sh: docs/tooling.md, ADR-0014, ADR-0043, ADR-0034, step 4 of the reconcile-knowledge steps of adding a project skill and the AIDEV-03 line; each edited ADR carries the date 2026-12-21 and a dated update note"
    - "The todo of 2026-12-20 is in .planning/todos/completed/ with an Outcome section, and the Pending Todos of .planning/STATE.md, rendered by init.todos, no longer list it"
  artifacts:
    - path: "scripts/lint.sh"
      provides: "The claude-tracking step of the Lint job and the one constant of GSD's skill prefix"
      contains: "claude-tracking"
    - path: "scripts/test-lint.sh"
      provides: "The cases of the claude-tracking step on fixture repositories with a .gitignore like the real one"
      contains: "claude-tracking"
    - path: ".gitignore"
      provides: "The one list of tracked .claude/ files, with comments that name no project skill"
      contains: "scripts/lint.sh"
    - path: "docs/tooling.md"
      provides: "The Lint steps bullet with the fifteenth step, and the pages that cite it"
      contains: "Fifteen, in this order"
  key_links:
    - from: ".gitignore"
      to: "scripts/lint.sh"
      via: "step_claude_tracking reads the index with git ls-files and --exclude-per-directory=.gitignore, so the exceptions of .gitignore are the list it enforces"
      pattern: "exclude-per-directory=\\.gitignore"
    - from: "scripts/lint.sh"
      to: ".github/workflows/ci.yml"
      via: "the Lint job runs scripts/lint.sh --ci --skip zizmor, which runs every step of STEP_IDS but zizmor"
      pattern: "claude-tracking"
    - from: "scripts/test-lint.sh"
      to: "scripts/lint.sh"
      via: "run_lint <case> claude-tracking under env -i against fixture repositories"
      pattern: "claude-tracking"
    - from: ".claude/skills/reconcile-knowledge/SKILL.md"
      to: ".gitignore"
      via: "step 4 of Adding a project skill names the .gitignore exception as the one list and the claude-tracking step as its check"
      pattern: "claude-tracking"
---

<objective>
Make the exceptions of `.gitignore` the one list of tracked `.claude/` files, the project skills included, and move
the check of that list out of `scripts/doctor.sh` into a new `claude-tracking` step of `scripts/lint.sh`.

The step fails when a directory under `.claude/skills/` holds a file that git does not track (GSD's own `gsd-`
directories aside), when a tracked skill directory has no tracked `SKILL.md`, and when a file under `.claude/` is
tracked although `.gitignore` ignores it. Each finding names the path and says how to fix it. `scripts/doctor.sh` and
`scripts/test-doctor.sh` lose the old check, and every place that states a current rule cites the new owner instead of
restating it (ADR-0029).

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- Which `.claude/` files are tracked: ADR-0014, section Tracked files (D-39, amending AIDEV-03). Which project skills
  are admitted: ADR-0043, an author decision per skill. The list of tracked paths: the exceptions of `.gitignore`.
- The check of that list: the `claude-tracking` step of `scripts/lint.sh`. ADR-0036 makes `scripts/lint.sh` the home
  of every check of the CI Lint job.
- What doctor checks: ADR-0034 (the environment, not repository content).
- The steps of adding a project skill: the reconcile-knowledge skill, section Adding a project skill.
- The `gsd-` prefix of skill directories: GSD, whose installer writes and prunes them. `scripts/lint.sh` states the
  fact once, in one constant that both of its skill checks read.
- How a shell test starts a script: the Build Rule of `.claude/CLAUDE.md` (`env -i` with an explicit allowlist), and
  the `shell-tests` step enforces it.

Purpose: the todo of 2026-12-20 (ADR-0029 audit T-13, work plan unit C1). Today a skill is listed in `.gitignore` and
again in a comment, a regex and a message of `scripts/doctor.sh`, and the check judges repository content, which is not
doctor's purpose. Unit C2, the rename of verify-touched-modules, comes after this task and then edits one list.

Output: the step and its cases, a doctor without the check, a `.gitignore` whose comments name no skill, the repointed
documents, and the closed todo.
</objective>

<planning_decisions>
1. **A lint step, not a build-logic task.** The steps of `scripts/lint.sh` already own the checks that read git's view
   of the tree (`typos`, `latin-script`, `link-cycles`, `eol`, and `claude-md`, which already fails on an untracked
   `SKILL.md`). A Gradle task cannot fingerprint untracked and ignored working-tree files, so it could be neither
   cacheable nor up to date. The step needs no JVM and no GSD installation, so it also runs in worktree agents that
   lack the git-ignored `.claude/gsd-core`. `scripts/lint.sh` is already a governed path, while a new file under
   `scripts/lint/` would not be. Kotlin does not change, so Qodana does not run. Unit D2 later splits
   `scripts/lint.sh` into one script per step, and this step moves with the others.
2. **Three checks, one step.**
   (a) Force-added files: the output of `git ls-files -z --cached --ignored --exclude-per-directory=.gitignore --
   .claude/` lists tracked files that the in-tree `.gitignore` ignores. This keeps the guard of AIDEV-03 that the old
   allow-list gave: a `.claude/agents/x.md` or a skill added with `git add -f` fails.
   (b) Untracked files: the output of `git ls-files -z --others -- .claude/skills/`, with no exclude option, lists every
   untracked file, ignored or not. The files are grouped by their top-level directory under `.claude/skills/`, and the
   directories whose names start with GSD's prefix are skipped.
   (c) A tracked skill directory without `SKILL.md`: every top-level directory that holds a tracked file must hold a
   tracked `<dir>/SKILL.md`.
   A probe with git 2.54.0 on 2026-12-21 confirmed these listings: an unadded file in an admitted directory, an ignored
   file in a `SKILL.md`-only directory, an unadmitted directory and a force-added `.claude/agents` file each appear in
   the list where the step expects them.
3. **Only the repository's ignore files.** `--exclude-per-directory=.gitignore` reads the `.gitignore` files of the
   tree only. `.git/info/exclude` and `core.excludesFile` are read only by `--exclude-standard`, which the step never
   passes. So a developer's machine cannot change the verdict, and a case proves it.
4. **The `gsd-` prefix stays legal.** GSD owns the skill directories with that prefix: `/gsd-profile-user` writes
   `.claude/skills/gsd-dev-preferences/`, and reconcile-knowledge step 2 forbids the prefix for project skills because
   the installer prunes it. Claude Code plugins install under the home directory, not under `.claude/skills/`. Every
   other untracked directory fails, including the sketch wrap-up skill `sketch-findings-*` of GSD: admitting it is an
   author decision, as the spike-findings exception of D-39 was. One readonly constant of `scripts/lint.sh` holds the
   prefix, and the existing skill loop of the `claude-md` step reads it too, so the fact is not written twice.
5. **The untracked-skill check of `claude-md` stays.** It guards a different rule, that the generator reads the same
   skills locally as in CI, over five skill directories. An untracked `.claude/skills/x/SKILL.md` is now reported by
   both steps. That overlap is accepted: each step stays correct when it runs alone (`scripts/lint.sh claude-md`).
6. **No special case for OS metadata.** A `.DS_Store` or an editor backup under `.claude/skills/` fails the step, which
   names the file. Finder hides the `.claude` directory, lint runs after a commit, and the fix (delete the file) is in
   the message. A filter would be a second copy of patterns that `.gitignore` already holds.
7. **"Edits only `.gitignore`" means one list of tracked paths.** The todo asks that a rename edit "one list". The
   admission of a new skill stays an author decision that ADR-0043 records, with the AIDEV-02 line, because the locked
   rule of ADR-0043 requires it. Step 4 of the reconcile-knowledge steps therefore names `.gitignore`, ADR-0043 and
   AIDEV-02, and no longer names doctor, its test or AIDEV-03 (AIDEV-03 covers the project skills as a group).
8. **The order keeps the guard.** Task 1 adds the step before Task 2 removes the doctor check, so no commit of the
   branch is without a check. The Lint job runs the new step through `--ci --skip zizmor` with no workflow edit
   (ADR-0036).
9. **Records keep their history.** The dated notes under More Information of ADR-0014 and ADR-0043 that name the
   doctor list stay as written. The planning note of the work plan and the completed todos stay. The codebase map names
   no `claude-tracking` (checked with grep on 2026-12-21), so no map document changes.
10. **Governance.** `.gitignore` is not a governed path, and `scripts/doctor.sh` was governed as the doctor gate, not
    for its list. A skill is Markdown and cannot make a CI gate pass (ADR-0043, Controls), and the admission control is
    the author's decision recorded in ADR-0043 and approved in the pull request. The pull request touches
    `scripts/lint.sh` and `scripts/doctor.sh`, so it needs the governance approval of ADR-0015.
</planning_decisions>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): the detector over this plan body returned `detected: false` with no
  signals, so no coverage matrix.
- Assumption delta (`workflow.assumption_delta` not set): `gsd_run query assumption-delta scan 261221-ccr --json`
  returned `skipped: phase_unresolved`, because a quick item has no ROADMAP phase section; the checkpoint does not
  fire.
- Schema push detection (`workflow.schema_push_detection` not set): no ORM schema file is in scope (shell scripts,
  `.gitignore` and Markdown), so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below. No threat reaches high, so
  nothing blocks.
</checkpoint_detectors>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md
@.claude/skills/verify-touched-modules/SKILL.md

Line numbers below are those of commit 962bd74b, the base of this task. Re-locate every passage with grep before
editing. Read the large scripts in ranges, never whole:

- `scripts/lint.sh` (1466 lines): header 1-41, `STEP_IDS` and constants 50-73, `binary_of` 104-118, the skill loop of
  `claude_md_check` 506-519, `step_link_cycles` 1027-1036 (the pattern of a step that runs in a subshell with a
  `mktemp` work directory and an `EXIT` trap), the main loop 1427-1462.
- `scripts/test-lint.sh` (1767 lines): header 1-47, helpers 120-130 and 186-260, `--list` 379-381, the full run
  390-420, the `--skip` usage cases 470-486, the typos failure 489-500, the claude-md skill cases 1180-1215.
- `scripts/doctor.sh` (1103 lines): header 8-21, `check_claude_tracking` 933-957, `main` 1079-1100.
- `scripts/test-doctor.sh` (1529 lines): 460-470, 1265-1415, 1500-1515.
- `.gitignore` 1-52.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Add the claude-tracking step to scripts/lint.sh with its cases in scripts/test-lint.sh</name>
  <files>scripts/lint.sh, scripts/test-lint.sh</files>
  <precondition>`git diff --quiet 962bd74b -- scripts/lint.sh scripts/test-lint.sh .gitignore` exits 0, so the line map of the context holds.</precondition>
  <read_first>
    - scripts/lint.sh, the ranges of the context
    - scripts/test-lint.sh, the ranges of the context
    - .gitignore lines 1-52
    - .claude/CLAUDE.md, section Module Design, the shell rules (bash 3.2, failed reads, temporary paths, shellcheck)
  </read_first>
  <action>
One path end to end: the step, its place in the run, its cases and a check of the real tree. `scripts/lint.sh` is a
governed path, so edit it with the Edit tool only (Working Rule "Governed paths"); when the author declines a prompt,
stop and report.

1. In `scripts/lint.sh`, add the step id `claude-tracking` to `STEP_IDS` directly before `claude-md`, and add it to the
   "Steps, in CI order" line of the header. `binary_of` needs no change, because the step needs no tool from mise
   and the default branch returns nothing. Add a short header paragraph in the form of the link-cycles one: the step
   fails on a file under `.claude/skills/` that git does not track (GSD's own skills aside), on a tracked skill
   directory without its `SKILL.md`, and on a file under `.claude/` that is tracked although `.gitignore` ignores it.
   The exceptions of `.gitignore` are the one list of tracked `.claude/` files (ADR-0014, ADR-0043). The step reads
   only the repository's own `.gitignore` files, needs no tool from mise, and points to `step_claude_tracking`.
2. Add a readonly constant next to `CLAUDE_MD_SKILL_DIRS` that holds GSD's skill prefix `gsd-`. Its comment states the
   fact once: GSD writes and prunes the skill directories with this prefix, so they are never project content. In the
   skill loop of the `claude-md` check, replace the literal pattern of the `case` with the constant followed by the glob
   star, and drop the prefix from the comment above the loop in favour of the constant's name (decision 4).
3. Add `step_claude_tracking` with the three checks of decision 2, placed before `step_claude_md`. Follow the shape of
   `step_link_cycles`: run in a subshell with a work directory from `mktemp -d "${TMPDIR:-/tmp}/claude-tracking.XXXXXX"`
   and an `EXIT` trap that removes it, plus the INT and TERM traps of that step. Write each git listing to a file in the
   work directory and fail the step when git fails (rule "Never let a failed read look like an empty result"). Read the
   NUL-separated output with `while IFS= read -r -d ''`, pass `--` before every pathspec, and use only bash builtins
   and the tools that `scripts/test-lint.sh` links into its `SYSBIN` (git, awk, sort, tr, sed, grep and the like).
   Write for bash 3.2, so no associative array: the listings of git are sorted by path, so consecutive paths of one
   directory group without one.
   - Check (a): for each force-added path under `.claude/`, print `claude-tracking: <path> is tracked, but .gitignore
     ignores it`, then an indented fix line: untrack it with `git rm --cached -- <path>`, or, when ADR-0014 or ADR-0043
     records its admission, add its exception to `.gitignore`.
   - Check (b): for each top-level directory under `.claude/skills/` whose name does not start with the prefix
     constant, print one line `claude-tracking: <dir> holds files that git does not track:` followed by those files,
     relative to the directory and separated by commas, then an indented fix line: commit them, and for a new skill first add its exception
     to `.gitignore` once the author has admitted it (ADR-0043), or delete them. A path directly under
     `.claude/skills/` is reported by its own path in the same form.
   - Check (c): for each top-level directory under `.claude/skills/` that holds a tracked file but no tracked
     `SKILL.md`, print `claude-tracking: <dir> has tracked files but no tracked SKILL.md`, then an indented fix line:
     commit its `SKILL.md`, or untrack the directory with `git rm -r --cached -- <dir>` and drop its exception from
     `.gitignore`.
   - Report every finding of the three checks in one run, print nothing on success, and return 1 when any finding was
     printed. The step never skips and has no local fallback, so it behaves the same under `--ci`.
4. In `scripts/test-lint.sh`:
   - Add `claude-tracking` to `STEPS` before `claude-md`. Raise the summary counts of the full run to 15 steps, 15
     passed, and of the typos failure to 15 steps, 14 passed, 1 failed. Add `--skip claude-tracking` to the case that
     skips every step. The `--list` case compares against `STEPS` and needs no other change.
   - Add one sentence to the header: the claude-tracking cases run the real git, because the verdict of that step is
     git's view of the tree.
   - Add a section "Claude tracking" after the claude-md skill cases. Give it a helper that writes a fixture
     `.gitignore` in the shape of the real one into `$D/repo`: ignore `/.claude/*`, admit `/.claude/CLAUDE.md` and
     `/.claude/skills/`, ignore `/.claude/skills/*`, admit one whole skill directory `whole/` and one `SKILL.md`-only
     directory `only/` (directory exception, its contents ignored, its `SKILL.md` admitted). Commit it with `whole/SKILL.md`,
     `whole/references/a.md` and `only/SKILL.md`. Every case starts from a fresh `make_env` and runs
     `run_lint "$D" claude-tracking`, so it runs under the `env -i` allowlist of `run_lint` (Build Rule).
   - Cases, each with `assert_code` and `assert_out` on the named path:
     (1) the clean fixture, plus an untracked `gsd-installed/SKILL.md` and the untracked GSD installation of
     `make_repo`: exit 0, the result line `ok` for claude-tracking, no `claude-tracking:` finding line, and no fake tool
     called;
     (2) a planted untracked `new-skill/SKILL.md` without an exception: exit 1, `.claude/skills/new-skill` named and the
     fix line names `.gitignore`;
     (3) an `agents/openai.yaml` beside `only/SKILL.md`: exit 1, `.claude/skills/only` and `agents/openai.yaml` named;
     (4) an unadded `whole/notes.md`: exit 1, `.claude/skills/whole` named;
     (5) a lookalike directory `whole-copy/SKILL.md`: exit 1, `.claude/skills/whole-copy` named;
     (6) a directory admitted in the fixture `.gitignore` and committed with only `notes.md`: exit 1, the directory
     and `SKILL.md` named;
     (7) a `.claude/agents/x.md` added with `git add -f` and committed: exit 1, the path and `git rm --cached` named;
     (8) a `forced/SKILL.md` added with `git add -f` and committed, with no exception: exit 1, the path named;
     (9) the planted directory of case 2 together with a `.git/info/exclude` that lists it and a repository-local
     `core.excludesFile` that lists it too: exit 1 still, and a `.git/info/exclude` line that ignores the tracked
     `.claude/CLAUDE.md` produces no finding;
     (10) the findings of cases 2, 3 and 7 together in one fixture: all three named in one run.
   - Keep the existing claude-md case as it is: it runs only the claude-md step.
5. Run the checks of the verify block, fix every finding at its cause with no `disable` directive, and commit both
   files: `feat(quick-261221-ccr): check the tracked .claude files in a claude-tracking lint step`.
  </action>
  <verify>
    <automated>mise x -- bash scripts/test-lint.sh && mise x -- scripts/lint.sh claude-tracking shellcheck && steps=$(mise x -- scripts/lint.sh --list) && test "$(grep -x -A1 claude-tracking <<<"$steps" | tr '\n' ' ')" = "claude-tracking claude-md " && test "$(grep -v '^ *#' scripts/lint.sh | grep -c 'gsd-\*')" = 0 && mkdir -p .claude/skills/zz-planted-probe && printf 'probe\n' >.claude/skills/zz-planted-probe/SKILL.md && { out=$(mise x -- scripts/lint.sh claude-tracking 2>&1); rc=$?; rm -rf .claude/skills/zz-planted-probe; test "$rc" = 1 && grep -q 'claude-tracking: \.claude/skills/zz-planted-probe' <<<"$out"; } && porcelain=$(git status --porcelain -- .claude) && test -z "$porcelain"</automated>
    <!-- test-lint.sh holds a claude-tracking case: [HEAD=absent EXPECT==present] -->
    <!-- scripts/lint.sh claude-tracking on the real tree, a usage error at HEAD: [HEAD=error:2 EXPECT==0] -->
    <!-- claude-tracking directly before claude-md in the list output: [HEAD=absent EXPECT==present] -->
    <!-- non-comment literal gsd- glob patterns in lint.sh: [HEAD=1 EXPECT==0] -->
    <!-- planted untracked skill directory on the real tree, then removed: [HEAD=error:2 EXPECT==error:1] -->
    <!-- untracked or changed paths under .claude after the probe: [HEAD=0 EXPECT==0 GUARD MUTATION: drop the rm -rf of the probe directory] -->
    <!-- test-lint.sh and the shellcheck step pass at HEAD too; they guard the edit. -->
  </verify>
  <done>`claude-tracking` runs before `claude-md`, passes on the real tree and fails on a planted untracked skill
  directory; the ten cases of `scripts/test-lint.sh` pass with the updated counts; the `gsd-` prefix is one constant
  that both skill checks read; shellcheck passes; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 2: Remove the claude-tracking check from doctor and its cases, and make the .gitignore comments name no skill</name>
  <files>scripts/doctor.sh, scripts/test-doctor.sh, .gitignore</files>
  <precondition>Task 1 is committed, and `git diff --quiet 962bd74b -- scripts/doctor.sh scripts/test-doctor.sh .gitignore` exits 0.</precondition>
  <read_first>
    - scripts/doctor.sh lines 1-25, 925-960 and 1075-1103
    - scripts/test-doctor.sh lines 455-475, 1260-1420 and 1495-1529
    - .gitignore lines 1-52
  </read_first>
  <action>
`scripts/doctor.sh` is governed, so edit it with the Edit tool only. `scripts/test-doctor.sh` and `.gitignore` are not
governed.

1. `scripts/doctor.sh`: delete the comment and the function `check_claude_tracking` (lines 933-957 at 962bd74b) and its
   call in `main` (line 1095). In the header list of the checks this script runs (lines 8-17), drop the tracked
   `.claude` files, so the list ends with the git version the governance hooks need and the upstream-removal reminder.
   Leave the `has` helper and every other check as they are; the upstream-removal check still uses git.
2. `scripts/test-doctor.sh`: remove every case and assertion of the removed check, and keep every other check covered.
   - In the healthy local run (around lines 465-466), drop the `ok` assertion of the check and its name from the
     `assert_no_out` alternation.
   - In the case where the git shim fails (line 1271), replace the `skip` assertion of the removed check with
     `^skip  upstream-removal: `, so the case still proves that a later check runs after git fails. Confirm by reading
     `check_upstream_removal` that it reports `skip` in that state, and keep the case's other assertions.
   - Delete the whole block of cases of the tracked `.claude` files (lines 1273-1413, from its section comment).
   - In the `--ci` run (lines 1504 and 1506), drop the assertion that `--ci` still checks the tracked files and the
     check's name from the `assert_no_out` alternation, and delete the `--ci` tracked agent file case (lines 1508-1513).
   - Then delete any fixture helper or fixture file that only the removed cases used, found with grep; keep everything
     another check reads, such as `.claude/settings.json` for the plugin check.
3. `.gitignore`: change comments only, never a pattern.
   - Under the comment of the Claude Code block (line 4), add one line saying that these exceptions are the one list of
     tracked `.claude/` files (ADR-0014, ADR-0043) and that the claude-tracking step of `scripts/lint.sh` checks the
     tree against them.
   - Reword the comment above the whole-directory project skill (line 14) so that it names no skill: ADR-0043 tracks one
     project skill as a whole directory until the AIDEV-02 plugin.
   - Reword the comment above the `SKILL.md`-only project skills (lines 23-25) so that it names no skill: the other
     project skills that ADR-0043 admits until the AIDEV-02 plugin, each directory admitting only its `SKILL.md`.
4. Run the checks of the verify block. Docker must run for `scripts/doctor.sh --ci`; if it does not, stop and report
   instead of skipping. Commit the three files:
   `refactor(quick-261221-ccr): drop the claude-tracking check from doctor`.
  </action>
  <verify>
    <automated>test "$(grep -c -E 'claude[-_]tracking' scripts/doctor.sh)" = 0 && test "$(grep -c -E 'claude[-_]tracking' scripts/test-doctor.sh)" = 0 && test "$(grep -E '^#' .gitignore | grep -c -E 'verify-touched-modules|upstream-contribution|orchestrate-gsd|reconcile-knowledge|writing-for-readers|codebase-map-citations|independent-reviews|update-dependencies|complete-hand-made-pull-request|select-agent-skills')" = 0 && base=$(git show 962bd74b:.gitignore) && test "$(grep -v '^#' <<<"$base")" = "$(grep -v '^#' .gitignore)" && grep -E '^#' .gitignore | grep -q 'scripts/lint\.sh' && bash scripts/test-doctor.sh && out=$(bash scripts/doctor.sh --ci 2>&1) && ! grep -q -E 'claude[-_]tracking' <<<"$out" && mise x -- scripts/lint.sh claude-tracking shellcheck</automated>
    <!-- check name in doctor.sh (comment, function, messages, call): [HEAD=6 EXPECT==0] -->
    <!-- check name in test-doctor.sh: [HEAD=21 EXPECT==0] -->
    <!-- .gitignore comment lines naming a project skill: [HEAD=4 EXPECT==0] -->
    <!-- .gitignore comment citing scripts/lint.sh: [HEAD=absent EXPECT==present] -->
    <!-- The equality of the non-comment lines of .gitignore with 962bd74b, test-doctor.sh and doctor.sh --ci hold at HEAD too; they guard the edit, and the output of doctor.sh --ci must show no line of the removed check. -->
  </verify>
  <done>Doctor no longer has the check, its header lists only environment checks and the upstream-removal reminder,
  `scripts/test-doctor.sh` and `scripts/doctor.sh --ci` pass, the git-failure case asserts the upstream-removal skip,
  `.gitignore` keeps every pattern and its comments name no project skill and cite the lint step; one commit holds the
  three files.</done>
</task>

<task type="auto">
  <name>Task 3: Repoint the documents to the lint step, close the todo and pass every gate</name>
  <files>docs/tooling.md, docs/adr/0014-claude-code-skills-and-mcp-servers.md, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, docs/adr/0034-doctor-diagnoses-the-environment.md, .claude/skills/reconcile-knowledge/SKILL.md, .planning/REQUIREMENTS.md, .planning/todos/pending/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md, .planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md, .planning/STATE.md</files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - docs/tooling.md lines 305-335, 531-562, 745-758 and 863-892
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md lines 1-8, 50-60, 85-128, 176-186 and More Information from line 236
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md lines 1-8, 45-53, 109-137 and More Information from line 163
    - docs/adr/0034-doctor-diagnoses-the-environment.md lines 1-8, 26-52 and More Information from line 82
    - docs/templates/adr.md (the date and update-note rule)
    - .claude/skills/reconcile-knowledge/SKILL.md lines 127-148
    - .planning/REQUIREMENTS.md line 214
    - .claude/gsd-core/workflows/check-todos.md, the update_state step
    - .claude/skills/writing-for-readers/SKILL.md (Before drafting)
  </read_first>
  <action>
<!-- planner-discipline-allow: allow-list -->
<!-- planner-discipline-allow: scripts/test-doctor.sh -->
Each current rule names its owner and cites it; no text restates what the step checks beyond one short description in
the Lint steps bullet. Keep every edit to the sentences named here. Write for readers (writing-for-readers) and keep
the 120-column wrapping of each file.

1. `docs/tooling.md`:
   - Lint, Steps bullet (line 316): "Fourteen" becomes "Fifteen". Insert `claude-tracking` before `claude-md` with a
     parenthesis: every file under `.claude/skills/` is tracked and every tracked skill directory has its `SKILL.md`,
     and no file under `.claude/` is tracked against `.gitignore`, see **Tracked Claude Code files** below. Add
     `claude-tracking` to the steps that hold no command of a former workflow step ("Each step but ...").
   - Environment check (doctor): drop the tracked `.claude/` files from the list of the script's checks (lines
     547-548), and reword the sentence of line 559 so that it names only the upstream-removal reminder, which reads only
     repository files and therefore runs in `--ci` too.
   - Vendored skills, Tracking and licence (lines 749-754): the `.gitignore` exception tracks the directory, and the
     `claude-tracking` step of `scripts/lint.sh` fails on any file there that git does not track. The sentence about
     the test of the old check becomes: `scripts/test-lint.sh` proves that an untracked `agents/openai.yaml` beside a
     `SKILL.md`-only skill and a lookalike directory fail the step.
   - Tracked Claude Code files: after the sentence that ADR-0014 owns the rule (line 887), add that the exceptions of
     `.gitignore` are the one list of these files and that the `claude-tracking` step of `[Lint](#lint)` checks the tree
     against it. The paragraph **Adding a project skill** stays.
2. ADR-0014, in the sections before More Information: line 54-55, the sentence about the doctor's list becomes: these
   exceptions are the one list of tracked `.claude/` files, and the `claude-tracking` step of `scripts/lint.sh` checks
   the tree against them. Controls of the vendored skill (line 92-93): the `.gitignore` exception names exactly this
   directory, and the `claude-tracking` step of `scripts/lint.sh` fails on any file there that git does not track.
   Controls of the Kotlin backend skills (line 122-123): the `.gitignore` exception admits only `SKILL.md` in the two
   directories, and the `claude-tracking` step of `scripts/lint.sh` fails on any other file there. Confirmation (line
   179-180): `scripts/doctor.sh` checks the MCP servers and the Claude Code release against the minimum, and the
   `claude-tracking` step of `scripts/lint.sh` checks the files under `.claude/` against the `.gitignore` exceptions in
   every run and in the CI Lint job; the rest of the bullet stays. Set the date to "2026-12-21" and add the update note
   in the form of the notes of that section: on 2026-12-21 (quick task 261221-ccr) no decision changed; the check of
   the tracked files moved from `scripts/doctor.sh` to the `claude-tracking` step of `scripts/lint.sh`, because it
   judges repository content and not the environment (ADR-0034), and `.gitignore` became the one list of the tracked
   paths (ADR-0029, rule 2).
3. ADR-0043: Controls (line 112-113): `.gitignore` admits each skill by name, the one list of the tracked skills, and
   the `claude-tracking` step of `scripts/lint.sh` fails on a skill directory that git does not track in full.
   Confirmation (line 134-135): the `claude-tracking` step of `scripts/lint.sh` fails on a file under `.claude/skills/`
   that git does not track, on a tracked skill directory without its `SKILL.md` and on a `.claude/` file tracked
   against `.gitignore`, locally and in the CI Lint job. Set the date to "2026-12-21" and add a note in the form of the
   "Updated on" notes: updated on 2026-12-21 (recorded by quick task 261221-ccr), `.gitignore` became the one list of
   the admitted skills and the check moved to the lint step; the rule, the admission by the author and the exit did
   not change.
4. ADR-0034, Entry point (line 35): drop the tracked `.claude/` files from the list of the script's checks. Set the date
   to "2026-12-21" and add an update note in the form of that section: on 2026-12-21 (quick task 261221-ccr) no
   decision changed; the check of the tracked `.claude/` files left doctor for the `claude-tracking` step of
   `scripts/lint.sh`, because it judges repository content, not the environment this ADR gives doctor.
5. `.claude/skills/reconcile-knowledge/SKILL.md`, Adding a project skill, step 4 (lines 137-139): change these places
   together: the exception in `.gitignore`, the one list of the tracked skills that the `claude-tracking` step of
   `scripts/lint.sh` checks, ADR-0043 (its admitted skills and a dated note under More Information) and the AIDEV-02
   line of `.planning/REQUIREMENTS.md`. The doctor script, its test and the AIDEV-03 line leave the step (decision 7).
   Edit only this step; `.claude/` is outside Prettier, so do not format it.
6. `.planning/REQUIREMENTS.md`, AIDEV-03 (line 214): the closing clause becomes: the `.gitignore` exceptions name each
   one, and the `claude-tracking` step of `scripts/lint.sh` checks the tree against them. The checkbox and the rest of
   the line stay. Do not run Prettier on `.planning/`.
7. Run `mise x -- ./gradlew spotlessApply --console=plain` (Spotless excludes `.planning/` and `.claude/`), check with
   `git status --short` that only the files of this task changed, and commit the six documents:
   `docs(quick-261221-ccr): cite the claude-tracking lint step as the check of the tracked .claude files`.
8. Close the todo through GSD. From the checkout root, define `gsd_run` with the resolver block of
   `.claude/gsd-core/references/gsd-run-resolver.md` and run
   `gsd_run todo complete 2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md`. Append, with the Edit
   tool, a section `## Outcome` in the form of the completed todos of 2026-12-21: done in quick task 261221-ccr
   (2026-12-21) on the branch `gsd/phase-4-skill-tracking-check`; the exceptions of `.gitignore` are the one list of
   tracked `.claude/` files, the `claude-tracking` step of `scripts/lint.sh` checks the tree against them with its
   cases in `scripts/test-lint.sh`, and doctor no longer has the check; point to
   `.planning/quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/` in a code span.
9. Refresh the Pending Todos of `.planning/STATE.md` as the update_state step of `.claude/gsd-core/workflows/check-todos.md`
   says. Run `gsd_run query init.todos`. When the JSON does not parse, `pending_read_ok` is not true or
   `pending_todos_markdown` is not a string, leave the section as it is and report it. Otherwise compare first: when
   the rendered body equals the current body of "### Pending Todos" less the bullet of the closed todo, remove that one
   bullet with the Edit tool. Touch no other section; the orchestrator records the quick task in STATE.md after the
   merge.
10. Stage the deletion, the new file and STATE.md with plain `git add` on the three paths, because the GSD commit helper
    drops deletions (UP-0033), and commit: `docs(quick-261221-ccr): close the .gitignore tracking todo`.
11. Run every gate over the whole tree, as the Working Rules "Lint before every push" and "Verify after every fix round"
    ask: the verify block below, which includes the architecture suites because `docs/adr/` and
    `.planning/REQUIREMENTS.md` changed, and `mise x -- scripts/lint.sh` with all steps. No Kotlin changed, so Qodana
    does not run. Fix each finding at its root, with no suppression, baseline or skipped step (verify-touched-modules);
    for a Vale or typos finding follow the order of its section on prose findings, and commit each fix.
  </action>
  <verify>
    <automated>A14=docs/adr/0014-claude-code-skills-and-mcp-servers.md; A43=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; A34=docs/adr/0034-doctor-diagnoses-the-environment.md; R=.claude/skills/reconcile-knowledge/SKILL.md; T=docs/tooling.md; TODO=2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md; test "$(awk '/^## More Information/{exit} {print}' "$A14" | grep -c 'allow-list')" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A14" | grep -c 'scripts/lint\.sh')" -ge 3 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c 'allow-list')" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c 'scripts/lint\.sh')" -ge 2 && test "$(awk '/^- \*\*Entry point/,/^- \*\*One implementation/' "$A34" | grep -c '\.claude/')" = 0 && test "$(cat "$A14" "$A43" "$A34" | grep -c '^date: "2026-12-21"$')" -ge 3 && test "$(grep -c '261221-ccr' "$A14")" -ge 1 && test "$(grep -c '261221-ccr' "$A43")" -ge 1 && test "$(grep -c '261221-ccr' "$A34")" -ge 1 && test "$(grep -c 'Fifteen, in this order' "$T")" -ge 1 && test "$(grep -c -E 'allow-list|mirrors it' "$T")" = 0 && test "$(grep -c 'scripts/test-doctor\.sh' "$T")" = 0 && test "$(awk '/^## Environment check/,/^## MCP servers/' "$T" | grep -c '`\.claude/`')" = 0 && test "$(awk '/^## Tracked Claude Code files/,/^## Upstream pull request review/' "$T" | grep -c 'claude-tracking')" -ge 1 && test "$(awk '/^4\. Change these places together/,/^5\. /' "$R" | grep -c -E 'doctor|allow-list|AIDEV-03')" = 0 && test "$(awk '/^4\. Change these places together/,/^5\. /' "$R" | grep -c 'scripts/lint\.sh')" -ge 1 && test "$(grep -E '\*\*AIDEV-03\*\*' .planning/REQUIREMENTS.md | grep -c -E 'allow-list|doctor. .claude-tracking')" = 0 && grep -E '\*\*AIDEV-03\*\*' .planning/REQUIREMENTS.md | grep -q 'scripts/lint\.sh' && test -f ".planning/todos/completed/$TODO" && test ! -e ".planning/todos/pending/$TODO" && grep -q '^## Outcome' ".planning/todos/completed/$TODO" && test "$(grep -c 'Make .gitignore the one list of tracked project skills' .planning/STATE.md)" = 0 && mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh && bash scripts/doctor.sh --ci</automated>
    <!-- ADR-0014 lines with allow-list before More Information: [HEAD=4 EXPECT==0] -->
    <!-- ADR-0014 citations of scripts/lint.sh before More Information: [HEAD=0 EXPECT>=3] -->
    <!-- ADR-0043 lines with allow-list before More Information: [HEAD=2 EXPECT==0] -->
    <!-- ADR-0043 citations of scripts/lint.sh before More Information: [HEAD=0 EXPECT>=2] -->
    <!-- ADR-0034 Entry point lines naming .claude/: [HEAD=1 EXPECT==0] -->
    <!-- date lines of the three ADRs equal to 2026-12-21 (2026-12-19, 2026-12-19 and 2026-12-17 at HEAD): [HEAD=0 EXPECT>=3] -->
    <!-- update notes naming 261221-ccr, per ADR: [HEAD=0 EXPECT>=1] -->
    <!-- tooling.md: Fifteen [HEAD=0 EXPECT>=1]; allow-list or mirrors it [HEAD=1 EXPECT==0]; test-doctor [HEAD=1 EXPECT==0] -->
    <!-- tooling.md doctor section lines naming .claude/ in a code span: [HEAD=2 EXPECT==0] -->
    <!-- tooling.md Tracked Claude Code files citing claude-tracking: [HEAD=0 EXPECT>=1] -->
    <!-- reconcile-knowledge step 4: doctor, allow-list or AIDEV-03 [HEAD=3 EXPECT==0]; scripts/lint.sh [HEAD=0 EXPECT>=1] -->
    <!-- AIDEV-03 naming the doctor list [HEAD=1 EXPECT==0]; citing scripts/lint.sh [HEAD=absent EXPECT==present] -->
    <!-- the todo in .planning/todos/completed/ with an Outcome section: [HEAD=absent EXPECT==present] -->
    <!-- STATE.md Pending Todos bullet of the todo: [HEAD=1 EXPECT==0] -->
    <!-- Gradle gates, the full lint run and doctor --ci pass at HEAD and guard the edits. -->
  </verify>
  <done>Every current-rule place cites the `claude-tracking` step of `scripts/lint.sh` and no longer names the doctor
  list; the three ADRs carry the date 2026-12-21 and an update note; the reconcile-knowledge steps name `.gitignore`,
  ADR-0043 and AIDEV-02 as the places that change together; the todo is completed with an Outcome section and STATE.md
  no longer lists it; spotlessCheck, checkAdrs, checkToolingInventory, both architecture suites, the full lint run and
  `scripts/doctor.sh --ci` pass.</done>
</task>

</tasks>

<source_audit>
| Source item (task description and todo) | Plan coverage |
|---|---|
| The tracked project skills are written once, as the exceptions of `.gitignore` | Task 2 step 3 (comments name no skill), Task 1 (the step reads `.gitignore`), truth 5 |
| A repository check that fails on untracked files under `.claude/skills/` and on a tracked skill directory without `SKILL.md`, naming the directory and the fix | Task 1 steps 3-4, checks (b) and (c), cases 2-6 |
| Choose a lint step or a build-logic task by who owns similar checks, and justify it | Planning decision 1 |
| Intentionally untracked skills (GSD-installed, plugin) stay legal | Planning decision 4, Task 1 step 2, case 1 |
| `scripts/doctor.sh` loses the check (comment, regex, message) and `scripts/test-doctor.sh` its tests | Task 2 steps 1-2 |
| The new check's own test fails on a planted untracked skill directory and passes on the clean tree, under `env -i` | Task 1 step 4 cases 1-2, Task 1 verify (planted probe on the real tree) |
| `mise x -- scripts/lint.sh`, `bash scripts/test-doctor.sh` and `bash scripts/doctor.sh --ci` pass; Qodana only for Kotlin | Task 2 verify, Task 3 step 11 and verify; no Kotlin changes |
| Every place that names the check is updated to cite the new owner (tooling page, ADRs, skills, map) | Task 3 steps 1-6; planning decision 9 (no map document names it; select-agent-skills does not name it) |
| ADR-0029 applied to every touched artifact, with the owner of each rule | Objective (owners), Output (answers per artifact) |
| Adding or renaming a skill edits only `.gitignore` | Planning decision 7, Task 3 step 5 |
| Close the todo with the GSD verb and refresh the Pending Todos | Task 3 steps 8-10 |
| Governed paths with file tools only; no Prettier on `.planning/` or `.claude/` | Task 1 action, Task 2 action, Task 3 steps 5-7 |
| Worktree agents lack `.claude/gsd-core` and `agents` | Planning decision 1 (the step needs only git) |
| Keep the AIDEV-03 guard against any other tracked `.claude/` file | Planning decision 2, check (a), cases 7-8 |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository tree to every contributor's Claude Code | Files tracked under `.claude/` load into every clone's sessions and agents; a file tracked past `.gitignore` changes their behaviour |
| developer machine to the verdict of the step | Global and per-clone git settings could make a local run disagree with CI |
| file names in the tree to the output of the step | The step prints paths that anyone can create, in local terminals and CI logs |
| pull request to the Lint job | A change to `scripts/lint.sh` alone could drop the check while CI stays green |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-ccr-01 | Tampering | a `.claude/` file added with `git add -f` (an agent, a hook, an unadmitted skill) | medium | mitigate | Check (a) of `step_claude_tracking` lists tracked files that `.gitignore` ignores; cases 7, 8 and 10; the step runs in the required Lint job |
| T-261221-ccr-02 | Tampering | an untracked skill that changes agents in one checkout only | low | mitigate | Check (b) fails on every untracked file under `.claude/skills/` but GSD's prefix; cases 2-5; the `claude-md` step keeps its generator parity check |
| T-261221-ccr-03 | Spoofing | the verdict under a developer's git configuration | low | mitigate | The step passes only `--exclude-per-directory=.gitignore`, never `--exclude-standard`; case 9 proves that `.git/info/exclude` and `core.excludesFile` change nothing |
| T-261221-ccr-04 | Tampering | hostile file names (newlines, leading dashes, control characters) in the output | low | mitigate | NUL-separated listings read with `read -r -d ''`, `--` before every pathspec, `printf '%s'` output of paths only |
| T-261221-ccr-05 | Information disclosure | paths printed in CI logs | low | accept | Only names under `.claude/` are printed, never contents; CI checks out tracked files only, which are already public |
| T-261221-ccr-06 | Elevation of privilege | admitting a skill by editing the ungoverned `.gitignore` instead of the governed doctor script | medium | accept | A skill is Markdown and cannot make a CI gate pass (ADR-0043, Controls); the admission is an author decision recorded in ADR-0043 and approved in the pull request; the old governed list only mirrored `.gitignore` (planning decision 10) |
| T-261221-ccr-07 | Denial of service | the check dropped from the Lint job by an edit of `scripts/lint.sh` | low | mitigate | `scripts/lint.sh` is governed (ADR-0015); the cases of `scripts/test-lint.sh` and its `--list` comparison fail when the step disappears |
| T-261221-ccr-08 | Repudiation | a commit of the branch without any check of the tracked files | low | mitigate | Task 1 adds the step before Task 2 removes the doctor check (planning decision 8) |
| T-261221-ccr-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the lint tools and Gradle run the versions pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree.
- `git diff --name-only 962bd74b HEAD`, outside `.planning/quick/`, lists exactly the files of `files_modified` and
  `files_deleted`.
- `mise x -- scripts/lint.sh` reports 15 steps with no failure, and `scripts/lint.sh --list` shows `claude-tracking`
  before `claude-md`.
</verification>

<success_criteria>
The exceptions of `.gitignore` are the one list of tracked `.claude/` files; the `claude-tracking` step of
`scripts/lint.sh` enforces it locally and in the Lint job and is proven by its cases; doctor checks only the
environment and the upstream-removal reminder; every current rule cites the new owner; the todo is closed.
</success_criteria>

<output>
Create `.planning/quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/261221-ccr-SUMMARY.md` when done. Besides
the usual sections it holds:

- the answers to the four review questions of ADR-0029 for every touched artifact (`scripts/lint.sh` as a whole is
  owned by the todo of unit D2, which splits it into one script per step);
- the owner of each rule the change touches, as the objective lists them;
- the result lines of the claude-tracking cases and of the planted probe on the real tree;
- the pending todos whose verification lines still name `scripts/test-doctor.sh` for a skill rename (the rename todos
  of 2026-12-20), so the orchestrator can read them with the new owner in mind; they are not edited here;
- the note that the pull request touches the governed `scripts/lint.sh` and `scripts/doctor.sh`;
- a Verification list as `verify-touched-modules` prescribes.
</output>
