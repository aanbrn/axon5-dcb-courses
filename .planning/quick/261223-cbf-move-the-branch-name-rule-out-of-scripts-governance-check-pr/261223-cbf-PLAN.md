---
phase: quick-261223-cbf
plan: 01
type: execute
wave: 2
depends_on: ["261223-cbg"]
files_modified:
  - scripts/governance/check-branch-name.sh
  - scripts/governance/test-check-branch-name.sh
  - scripts/governance/check-pr.sh
  - scripts/governance/test-check-pr.sh
  - scripts/governance/test-list-pr-files.sh
  - .github/workflows/governance.yml
  - renovate.json5
  - .claude/skills/update-dependencies/SKILL.md
  - docs/adr/0003-governance-gate-trust-boundary.md
  - .planning/todos/completed/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md
files_deleted:
  - .planning/todos/pending/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md
autonomous: true
requirements: [AIDEV-06, GH-07]

estimate:
  tokens: 55000
  raw_tokens: 110000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "On every pull request the governance job runs `scripts/governance/check-pr.sh` in the step `Check the governed files` with the files list, the labels and the author only, and then `scripts/governance/check-branch-name.sh` in the step `Check the branch name` with the head ref, the head repository and the base repository, which runs even after a failed earlier step; `governance-success` still needs only that one job, so its verdict for a phase branch, a Renovate or release-please branch, a fork and any other branch is what it was"
    - "`scripts/governance/check-branch-name.sh` decides the branch-name rule exactly as `check-pr.sh` did: its own test starts it with `env -i` and the allowlist of the Build Rules (a PATH that links only bash, and the variables of the case), and passes the twelve moved cases with the same names, exit codes and output under /bin/bash"
    - "`scripts/governance/check-pr.sh` keeps its file name and decides only the governed-file rule: it reads no head-ref, head-repository or base-repository input, a bad branch name no longer changes its verdict, and its 165 remaining cases pass with the same names as before"
    - "check_governed_files is a short sequence of named steps (read_records, classify_file with record_never_exempt and is_exempt_change, report_verdict), and the pull request author is compared with renovate[bot] once"
    - "Each never-exempt reason is written in one place: the rule and its printed reason in the case arm of `never_exempt_reason` in `check-pr.sh`, the rationale in ADR-0041 (which leaves the Axon Framework plugin pin to ADR-0018); the comment above the function, the test fixtures, the two comments of `renovate.json5` and the GSD pin section of the update-dependencies skill cite them instead of restating a reason"
    - "ADR-0003 names the scripts under `scripts/governance/` that the workflow runs, with the commit day as its date and one dated note; `scripts/governance/test-list-pr-files.sh` runs the gate with the gate's own inputs only"
    - "The todo is in .planning/todos/completed/ with an Outcome that says where each reason is written and names every place that cites it; no commit of this item touches .planning/STATE.md; every verify block exits non-zero and names the gate when any gate fails; the full `mise x -- scripts/lint.sh` (actionlint, zizmor and renovate included), spotlessCheck, checkAdrs and both architecture suites pass on the committed tree"
  artifacts:
    - path: "scripts/governance/check-branch-name.sh"
      provides: "The branch-name rule of the governance gate, in its own executable script"
      contains: "readonly PHASE_BRANCH_PATTERN="
    - path: "scripts/governance/test-check-branch-name.sh"
      provides: "The twelve self-contained cases of the branch-name rule, each started with env -i and an explicit allowlist"
      contains: "CHECK=\"$SCRIPT_DIR/check-branch-name.sh\""
    - path: "scripts/governance/check-pr.sh"
      provides: "The governed-file rule only, split into named steps"
      contains: "classify_file() {"
    - path: ".github/workflows/governance.yml"
      provides: "The governance job with one step per rule"
      contains: "run: scripts/governance/check-branch-name.sh"
    - path: "renovate.json5"
      provides: "The GSD and Axon Framework plugin rules, whose comments cite never_exempt_reason and ADR-0041"
      contains: "for the reason that ADR-0041 gives"
    - path: "docs/adr/0003-governance-gate-trust-boundary.md"
      provides: "The trust-boundary decision naming the gate scripts by their directory, with the dated note"
      contains: "(quick task 261223-cbf): no decision changed."
    - path: ".planning/todos/completed/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: ".github/workflows/governance.yml"
      to: "scripts/governance/check-branch-name.sh"
      via: "the step `Check the branch name`, with `if: ${{ !cancelled() }}` and the env keys PR_HEAD_REF, PR_HEAD_REPO and PR_BASE_REPO"
      pattern: "run: scripts/governance/check-branch-name.sh"
    - from: ".github/workflows/governance.yml"
      to: "scripts/governance/check-pr.sh"
      via: "the step `Check the governed files`, with the env keys PR_FILES_JSON, PR_LABELS_JSON and PR_AUTHOR only"
      pattern: "run: scripts/governance/check-pr.sh"
    - from: ".github/workflows/governance.yml"
      to: ".github/workflows/governance.yml"
      via: "the required context `governance-success` needs the governance job, which now holds both checks as steps"
      pattern: "needs: \\[governance\\]"
    - from: "scripts/governance/test-check-branch-name.sh"
      to: "scripts/governance/check-branch-name.sh"
      via: "every case starts the script with env -i, BASE_ENV and DEFAULT_ENV"
      pattern: "env -i \"\\$\\{BASE_ENV\\[@\\]\\}\""
    - from: "scripts/lint/shell-tests-and-isolation.sh"
      to: "scripts/governance/test-check-branch-name.sh"
      via: "the step lists the tests with git ls-files over scripts/*/test-*.sh, so the new test joins the Lint job with no edit of scripts/lint.sh or a workflow"
      pattern: "scripts/\\*/test-\\*.sh"
---

<objective>
Give each rule of the pull request governance gate its own script. Today `scripts/governance/check-pr.sh` holds two
unrelated rules, the governed-file label rule and the branch-name rule, under a name that states neither; its
never-exempt reasons are written twice; and `check_governed_files` does four jobs and compares the author with
renovate[bot] twice (todo of 2026-12-20, ADR-0029 questions 1, 2 and 4, audit finding T-48). After this item the
branch-name rule lives in `scripts/governance/check-branch-name.sh` with its own test, run by its own step of
`.github/workflows/governance.yml`; `check-pr.sh` keeps its file name and only the governed-file rule, split into named
steps with one author comparison; and each never-exempt reason is written in one place, the rule in `check-pr.sh` and
the rationale in ADR-0041, with every other copy (the test fixtures, `renovate.json5` and the update-dependencies skill)
citing them instead.

Purpose: a maintainer or an agent who reads either script reads one rule, and the required check `governance-success`
gives the same verdict as before on every pull request, Renovate and bot branches included.
Output: the new script and its test, the reduced and split `check-pr.sh`, its trimmed test, the workflow step, the
citing comments of `renovate.json5` and the skill, the gate call of `test-list-pr-files.sh`, a dated note in ADR-0003
and the completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md
@.claude/skills/verify-before-commit/SKILL.md
@scripts/governance/check-pr.sh
@.github/workflows/governance.yml

No CONTEXT.md exists for a quick item, so the plan cites no D-XX decision. The planning decisions below are the
decisions of this plan, measured at HEAD 7428d255 of the branch `gsd/phase-4-script-cohesion` (quick batch 261223-cbb).
Every edit was built at planning on a scratch copy of the HEAD files: both tests passed under /bin/bash 3.2, shellcheck
and shfmt (with the repository `.editorconfig`) were clean, actionlint and zizmor found nothing in the workflow, Vale and
typos passed the ADR, renovate-config-validator passed `renovate.json5`, and typos passed the skill. The three verify
blocks were run, task by task, in a scratch git repository built from the HEAD tree plus those copies, under bash and
under zsh: each passed on its task's end state and failed with a named gate at HEAD and on planted faults (a dropped
`if:` line, a branch variable in the governed-files step, an uncommitted file, a scoped commit of `.planning/STATE.md`).
</context>

<!-- planner-discipline-allow: PR_HEAD_REF -->
<!-- planner-discipline-allow: PR_HEAD_REPO -->
<!-- planner-discipline-allow: PR_BASE_REPO -->
<!-- planner-discipline-allow: _BRANCH_PATTERN -->
<!-- planner-discipline-allow: GSD_BRANCH -->
<!-- planner-discipline-allow: AXON_BRANCH -->

<planning_decisions>
1. **One job, one step per rule.** The governance job keeps its checkout and its file listing. The step that ran
   `check-pr.sh` becomes `Check the governed files` and receives only PR_FILES_JSON, PR_LABELS_JSON and PR_AUTHOR. A new
   last step, `Check the branch name`, runs `check-branch-name.sh` with PR_HEAD_REF, PR_HEAD_REPO and PR_BASE_REPO and
   `if: ${{ !cancelled() }}`, so it also runs after a failed listing or a failed governed-file check, and one run still
   reports both rules as the one script did. The verdict does not change: the job fails exactly when the listing, the
   governed-file rule or the branch-name rule fails, and `governance-success` (the required context, ADR-0037) still
   needs only `governance`. A second job would also work, but it adds a runner and a `needs` entry for no failure a
   user meets, so the simplest form is a step. Step names are outside the naming rule of ADR-0047; the two names are
   imperative like the others. The permissions and the token stay as they are: neither check step gets a token.
2. **check-pr.sh keeps its name.** The batch coordinator decided it, so that no governed file is removed; the item
   text repeats it. The todo's suggestion of a new name is therefore not taken, and the todo's Outcome says so. The
   script's header names the one rule it holds (block A of target_text).
3. **The new script, `scripts/governance/check-branch-name.sh`.** Header: block H1. Then `set -euo pipefail`; the
   `export LC_ALL=C` line with its comment, copied from `check-pr.sh`; the three readonly branch patterns moved verbatim
   (`PHASE_BRANCH_PATTERN`, `RENOVATE_BRANCH_PATTERN`, `RELEASE_BRANCH_PATTERN`); a `validate_inputs` that fails closed
   when PR_BASE_REPO is empty or unset, with `governance: PR_BASE_REPO is not set` on standard error and exit 1 (the
   message `check-pr.sh` printed); `check_branch_name` moved verbatim, every message, stream and return code included,
   without its `# Rule 2:` comment line; `main` runs `validate_inputs` and then `check_branch_name`; the last line is
   `main "$@"`. It sources nothing and reads nothing else. An unset PR_HEAD_REPO still counts as a fork, as before
   (GitHub reports no head repository for a deleted fork). Mode 100755.
4. **Its test, `scripts/governance/test-check-branch-name.sh`.** Header: block H2. It follows the layout of
   `test-check-pr.sh` lines 1-45: `set -euo pipefail`, SCRIPT_DIR, `CHECK="$SCRIPT_DIR/check-branch-name.sh"`, a TMP
   directory removed by an EXIT trap, the passed and failed counters, then block H3: the allowlist of the Build Rules
   of `.claude/CLAUDE.md` (the owner of the isolation rule, tightened in 7428d255). The script runs nothing but bash
   builtins and reads no HOME or TMPDIR, so its PATH is a directory of the test's own temporary directory that links
   only `bash`, which `env` needs to start the script; it gets no HOME, no TMPDIR, no git isolation pair (it runs no git)
   and no locale (it sets `LC_ALL=C` itself). Then a DEFAULT_ENV of the three branch variables with the values of the
   HEAD DEFAULT_ENV, and a `run_case` like the HEAD one whose start is
   `env -i "${BASE_ENV[@]}" "${DEFAULT_ENV[@]}" "$@" bash "$CHECK"`. The cases are those of HEAD lines 1029-1053 and
   1058-1059 of `test-check-pr.sh`, twelve in all, each with its name, exit code, output pattern and branch variables
   unchanged and without the PR_FILES_JSON and PR_LABELS_JSON arguments, which the new script does not read. It ends
   with the summary line `echo "$passed passed, $failed failed"` and `[[ $failed -eq 0 ]]`. Mode 100755.
5. **One case is dropped, not moved.** HEAD lines 1054-1057 ("a fork pull request touching a governed file still
   needs the label") checked that the fork exception of the branch rule did not leak into the label rule. Now
   `check-pr.sh` reads no head repository at all, so the case would only repeat "a governed change without the label
   fails and names the file" with ignored variables. The case-name checksums of Task 1 prove that every other case
   survives.
6. **test-check-pr.sh after the move (Task 1).** The section from `# --- head branch naming ---` (HEAD line 1027)
   through the blank line after the PR_BASE_REPO case (HEAD line 1060) goes. DEFAULT_ENV becomes block C. Every
   Renovate case loses its trailing head-ref argument, which `check-pr.sh` no longer reads: at HEAD each such argument
   ends its line after one space and takes one of five values (`renovate/mise` 13 times, `renovate/dev-tools` 8,
   `"$GSD_BRANCH"` 4, `"$AXON_BRANCH"` 3, `renovate/actions-checkout` 2), so five replace_all edits of the space and
   the argument do it. The two variables GSD_BRANCH and AXON_BRANCH (HEAD lines 367 and 395) then have no reader and
   go, or shellcheck reports them. Nothing else changes; the Task 1 gates check the result by its case names, its
   results and the absence of every branch variable.
7. **check-pr.sh after the move (Task 1).** The header becomes block A; the three branch patterns, `check_branch_name`
   and its comment, and the PR_BASE_REPO line of `validate_inputs` go; the `# Rule 1:` comment above
   `check_governed_files` becomes `# The label gate with the narrow Renovate exemption.`; and `main` ends with
   `check_governed_files || return 1` in place of the three-line status logic. The `||` keeps errexit suspended inside
   `check_governed_files`, which its comments and explicit status checks assume.
8. **Named steps of the governed-file rule (Task 2).** Every output line, stream and exit code stays. The steps:
   - script-level arrays `TOUCHED`, `BLOCKED`, `EXEMPT` and `NEVER_EXEMPT`, declared empty after RECORDS_FILE with one
     comment, replace the four locals of `check_governed_files`;
   - `read_records` holds the mktemp and jq block (HEAD lines 216-230) with its WR-05 comment and fails with the same
     message; the RECORDS_FILE comment then says the global is not a local of `read_records`;
   - `record_never_exempt <path>...` adds each path that `is_never_exempt` accepts to NEVER_EXEMPT and succeeds when it
     added one (it replaces the `hit` logic);
   - `is_exempt_change <filename> <previous> <status> <has_patch> <patch>` succeeds when the entry has a patch, was
     modified in place without a previous name or is a renamed sidecar version move (`is_sidecar_version_move`), and its
     patch is version-only (`is_version_only`) in the lock mode for `mise.lock` and `.mise/locks/*`, the plain mode
     otherwise;
   - `classify_file <filename> <previous> <status> <has_patch> <patch>` adds the governed paths of the entry to TOUCHED
     (the filename, then the previous name when it is set) and returns 0 when there is none; it then holds the one
     comparison of PR_AUTHOR with BOT_AUTHOR in the script: a renovate[bot] entry for which `record_never_exempt` adds
     nothing and `is_exempt_change` succeeds goes to EXEMPT, and every other touched entry goes to BLOCKED with its
     previous name when that is set;
   - `report_verdict` holds the four verdict branches (HEAD lines 289-313) unchanged, guarding each array expansion by
     its count as now (bash 3.2 rejects an empty array expansion under `set -u`);
   - `check_governed_files` keeps the count and the files API limit, calls `read_records || return 1`, runs the record
     loop with one `classify_file` call per record, keeps the completeness guard and ends with `report_verdict`. Its
     comment says that errexit is suspended in it and in every function it calls, because `main` calls it from an `||`
     list.
   Every new function gets a leading comment that says what it does, as the other functions of the file have. The
   bash dynamic scope is not used to pass the arrays between functions.
9. **Each reason in one place (batch coordinator's decision on the checker's finding).** Two owners hold the
   never-exempt pins, and nothing else states their reasons. The rule, which pins never take the exemption and the
   reason the gate prints for each, is `never_exempt_reason` in `check-pr.sh`: its two case arms stay the only place a
   reason is written in the repository outside the ADRs. The rationale is ADR-0041 (Decision Outcome, third rule), which
   leaves the rule of the Axon Framework plugin pin to ADR-0018. Every copy that restated a reason now cites them:
   - the comment above `never_exempt_reason` becomes block B, which cites ADR-0041 and ADR-0018 (the todo asks for both);
   - the two fixture comments of `test-check-pr.sh` become block D and cite `never_exempt_reason` and the ADR;
   - in `renovate.json5`, the comment above the rule whose description starts `GSD (agent commands, agents and hooks)`
     becomes block I, and the comment above the rule whose description starts `Axon Framework IntelliJ plugin` becomes
     block J; each names `never_exempt_reason` in `scripts/governance/check-pr.sh` and ADR-0041 for the reason. The
     edit is described by these descriptions and by the first words of each old comment (`A GSD release replaces the
     commands, agents and hooks` and `The Axon Framework plugin runs third-party code`), not by line numbers, because
     sibling 261223-cbg edits other rules of the same file first (hence `depends_on`); the `prBodyNotes` of both rules
     only say that the pin never takes the exemption, which is the rule's consequence for the reader, and stay;
   - in `.claude/skills/update-dependencies/SKILL.md`, the first paragraph of the section `The GSD pin` becomes block K;
     the section `The Axon Framework IntelliJ plugin` and `docs/tooling.md` already cite without restating and stay.
   ADR-0041 and ADR-0018 are the owners and do not change. The Task 2 gate checks the end state across the repository:
   outside `.planning/` and `docs/adr/`, only `check-pr.sh` contains either reason text.
10. **Readers outside the two scripts.** `scripts/governance/test-list-pr-files.sh` runs the real gate in `run_gate`
    with the branch variables; they go, and its comment names the author instead of the branch (block F, Task 3).
    The edit only removes variables: `run_gate`, like `run_case` of `test-check-pr.sh`, keeps the inherited PATH that
    24 of the 25 shell tests of the repository pass today. Bringing those existing allowlists to the PATH clause of
    the tightened Build Rule is a repository-wide change outside this item; the planner reports it to the batch
    coordinator, and the executor changes no other `env -i` line.
    ADR-0003 lists the scripts that the workflow runs from the pull request's tree; the list would now miss the new
    script, so its Context names "the scripts under `scripts/governance/` that it runs" instead, which no later split
    makes stale, with the commit day as its date and one dated note (block G). ADR-0003 is an ADR file, which the
    Parallel work section of the `orchestrate-gsd` skill counts as hot: no sibling of batch 261223-cbb may plan it.
    Every other text that cites `check-pr.sh` cites the governed-file rule, the label or the never-exempt pins, which
    stay in `check-pr.sh` (ADR-0015, ADR-0018, ADR-0041, `governance/governed-paths.txt`, `docs/tooling.md`, the
    `merge-pull-request` skill, `GovernedPathsFormatFunctionalTest.kt`, the codebase map and the generated line of
    `.claude/CLAUDE.md` on the governance workflow), so none changes beyond decision 9.
11. **Off limits and hot files.** Lane 261223-axb will edit `governance/governed-paths.txt`, `.claude/settings.json`,
    `.gitignore` and `build-logic/**`; this item touches none of them. The new script is governed already through
    `scripts/governance/**`, and its ask rule comes from the same entry, so no list changes. `renovate.json5` is a hot
    file in the Parallel work section of `orchestrate-gsd`, and sibling 261223-cbg edits it too; the batch coordinator
    decided that this item edits it after cbg, so the plan declares `depends_on: [261223-cbg]` and wave 2.
12. **Governed paths and records.** `.github/**`, `scripts/governance/**` and `renovate.json5` are governed. Edit
    those files only with the Edit and Write tools, and create the two new files with Write (ADR-0015); `chmod +x` sets
    their mode. `.claude/skills/update-dependencies/SKILL.md` is edited with the Edit tool too. Never run
    `spotlessApply` on them, because that is a shell write: when `spotlessCheck` fails, apply the diff it prints with
    the Edit tool. Run each git command on its own, never in a loop, an `&&` chain or a redirect. `$T` is
    `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists; it is git-ignored, so in an executor worktree
    it is the same path under the main checkout, the parent directory of the output of
    `git rev-parse --path-format=absolute --git-common-dir`. Stage with plain `git add` on named paths and commit with
    plain `git commit`, because the GSD commit helper drops a staged deletion (UP-0033) and the todo move stages one.
    Every commit of this item, a fix commit included, carries the scope `(quick-261223-cbf)` in its subject, because the
    Task 3 gates find the item's commits by it. Do not edit `.planning/STATE.md`; the batch coordinator owns it. The batch pull request needs the
    `governance-approved` label, and its own governance job runs the new code; the coordinator handles both.
13. **Bash.** Run every shell test with `/bin/bash` (3.2 on macOS), and run `scripts/lint.sh` from a shell whose
    `command -v bash` is `/bin/bash`, because the pending todo `2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md`
    records crashes of other tests under Homebrew bash 5.3. Write for bash 3.2: no associative arrays and no expansion
    of a possibly empty array under `set -u`.
14. **Checks.** Task 1: both tests, the case-name checksums, the behaviour of each script on its own inputs, the
    structure of the two workflow steps, the mutation of the new script, the lint steps actionlint, zizmor, shellcheck,
    editorconfig, reuse, typos, latin-script and shell-tests-and-isolation, and `spotlessCheck` (shfmt for the scripts,
    Prettier for the workflow). Stage the two new files before the lint run, because the shell-tests step lists tests
    with `git ls-files`. Task 2: the test, the structure checks, the repository-wide reason check, the mutation of
    BOT_AUTHOR, the lint steps shellcheck, editorconfig, typos, latin-script, link-anchors, renovate and
    shell-tests-and-isolation, and `spotlessCheck` (Prettier formats `renovate.json5`). Task 3: the ADR content, the
    `run_gate` cases, the todo move and its Outcome, the moved rule's single home, the item's commits and files, the
    full `mise x -- scripts/lint.sh`, `checkAdrs`, `spotlessCheck` and both architecture suites, which the
    verify-before-commit skill requires when `docs/adr/` changes. No Kotlin or Gradle file changes, so Qodana does not
    run.
15. **ADR-0029 review and SUMMARY.** In Task 3 the executor asks the four questions of ADR-0029 Confirmation about
    `check-pr.sh`, `check-branch-name.sh`, their tests and the workflow job. A "no" that this change causes is fixed
    here; any other goes into the SUMMARY with the artifact, the question, the evidence and the pending todo that covers
    it, if one does, and no todo is filed. As the Parallel work section of `orchestrate-gsd` asks of an item that moves
    a rule, the SUMMARY lists the places outside this item's files that still copy or cite the moved branch-name rule
    or a never-exempt reason. None is expected to copy one: the Task 2 and Task 3 gates prove it for the reason texts
    and the branch rule's names, and the SUMMARY lists the places that cite them (the output of
    `git grep -l never_exempt_reason -- . ':!.planning'`).
16. **Verify blocks and pins (batch coordinator's decisions on the checker's findings).** Each automated verify block is
    one subshell with `set -o pipefail` and a `gate_failed` function: every gate is a command followed by
    `|| gate_failed "<gate name>"`, which prints `verify FAILED gate: <gate name>` and makes the block exit 1, so no
    later command can replace a failed status, and the last line prints `verify: every gate passed`. A value read from
    git is captured first and asserted second (`state=$(git log ...) || gate_failed ...`, then `test -z "$state"`), so
    a failed read never looks like an empty result. The blocks run the same under bash and zsh. No gate pins the bytes
    of a file: the tests' results and case names, the structure of the workflow steps, actionlint, zizmor, the
    renovate validator and phrase checks of the ADR stand in for the earlier whole-file checksums. The case-name
    checksums pin which cases exist, which is the promise of the move; a root-cause fix never renames or drops a case,
    and if one seems to need it, the executor stops and reports. When a root-cause fix (a lint, Vale, typos or
    pre-commit finding) must change a line of a target_text block, the executor applies the fix, keeps the meaning,
    and records the deviation and its reason in the SUMMARY; a gate that such a fix breaks is reported, never edited.
</planning_decisions>

<target_text>
Every block below gives the exact lines after the edit. "Line N" is the line number at HEAD 7428d255.

A. `scripts/governance/check-pr.sh`, the header that replaces lines 3-20 (the lines from `# Pull request governance
gate. Two rules` through the GOVERNED_PATHS_FILE line); lines 21-22 (`# PR data is read with jq only ...`) stay:

    # Governed-file rule of the pull request governance gate, decided here so CI and the tests run the same code: a pull
    # request that touches a governed file needs the maintainer's `governance-approved` label. The only exemption is a
    # Renovate bump whose every governed diff changes versions, commit SHAs or digests and nothing else. A mise sidecar
    # lockfile under `.mise/locks/` whose directory name carries the tool version counts as modified, not renamed, when its
    # old and new paths differ only in that version. A list at the files API limit (3000 entries) may hide a governed file,
    # so it needs the label and is never exempt. A list that cannot be read completely fails, with or without the label.
    # The paths that never_exempt_reason names never take the exemption, each for the reason it prints.
    # All inputs arrive through environment variables, never arguments:
    #   PR_FILES_JSON        path to the JSON array returned by the pull request files API
    #   PR_LABELS_JSON       JSON array of label names on the pull request
    #   PR_AUTHOR            login of the pull request author
    #   GOVERNED_PATHS_FILE  list of governed path globs (default: governance/governed-paths.txt)

B. `scripts/governance/check-pr.sh`, the comment above `never_exempt_reason` that replaces lines 85-89 (Task 2):

    # Governed paths that never take the renovate[bot] exemption, compared byte for byte as whole paths: the patterns hold
    # no glob characters. Prints the reason of the path and succeeds; fails for any other path, an empty one included.
    # ADR-0041 gives why these pins never take the exemption, and ADR-0018 why the Axon Framework plugin is pinned.

C. `scripts/governance/test-check-pr.sh`, the comment and array that replace lines 17-24 (Task 1):

    # Defaults for a pull request from a human; a case overrides any of them by naming the variable again.
    DEFAULT_ENV=(
      PR_AUTHOR=maintainer
    )

D. `scripts/governance/test-check-pr.sh`, the two fixture comments that replace lines 355-356 and lines 385-386
(Task 2), in that order:

    # never_exempt_reason names the GSD pin (ADR-0041), so a Renovate bump of it always needs the label, even when the
    # diff is version-only (versions chosen so the fixture is clearly synthetic).

    # never_exempt_reason names the Axon Framework plugin pin (ADR-0018), so a Renovate bump of it always needs the label,
    # even when the diff is version-only (versions are synthetic).

E. `.github/workflows/governance.yml`, lines 4-5 of the header comment and the step that replaces lines 44-52 (two
steps with one blank line between them; the `governance-success` job and everything else stay):

    # branches follow the GSD or bot naming. The checks need the pull request context, so they live in
    # their own workflow; the single `governance-success` job is the stable context the ruleset requires.

          - name: Check the governed files
            env:
              PR_FILES_JSON: ${{ runner.temp }}/pr-files.json
              PR_LABELS_JSON: ${{ toJSON(github.event.pull_request.labels.*.name) }}
              PR_AUTHOR: ${{ github.event.pull_request.user.login }}
            run: scripts/governance/check-pr.sh

          # Runs after a failed step too, so one run reports the branch-name rule next to the governed-file rule.
          - name: Check the branch name
            if: ${{ !cancelled() }}
            env:
              PR_HEAD_REF: ${{ github.event.pull_request.head.ref }}
              PR_HEAD_REPO: ${{ github.event.pull_request.head.repo.full_name }}
              PR_BASE_REPO: ${{ github.repository }}
            run: scripts/governance/check-branch-name.sh

   (The four-space margin above is the margin of this block; in the file the `- name:` lines sit at six spaces, like the
   other steps.)

F. `scripts/governance/test-list-pr-files.sh`, the comment and function that replace lines 84-93 (Task 3):

    # run_gate <files json path> [VAR=value ...]: runs the real gate with the labels and author of a
    # plain maintainer pull request. Sets OUT and CODE.
    run_gate() {
      local files=$1
      shift
      CODE=0
      OUT=$(env -i PATH="$PATH" GOVERNED_PATHS_FILE="$GOVERNED" PR_FILES_JSON="$files" \
        PR_LABELS_JSON='[]' PR_AUTHOR=maintainer "$@" bash "$CHECK" 2>&1) || CODE=$?
    }

G. `docs/adr/0003-governance-gate-trust-boundary.md` (Task 3): the front matter line `date: "2026-12-17"` becomes
`date: "<commit day>"`; lines 12-14 become the three lines below; and the note goes right after the last bullet of More
Information (the `Update of 2026-12-17 (quick task 261217-kf5)` bullet, whose last line ends with `one owner
(ADR-0029).`) and before `### When to revisit`, with `<commit day>` the same local date (2026-12-23 when run today):

    merge of the pull request head into the base (`refs/pull/<number>/merge`). The workflow definition, the scripts under
    `scripts/governance/` that it runs and `governance/governed-paths.txt` therefore all come from the pull request's own
    tree.

    - Update of <commit day> (quick task 261223-cbf): no decision changed. The branch-name rule moved out of `check-pr.sh`
      into `scripts/governance/check-branch-name.sh`, so the Context names the scripts under `scripts/governance/` that the
      workflow runs instead of listing them.

H1. `scripts/governance/check-branch-name.sh`, lines 3-10, after the shebang and the SPDX line:

    # Branch-name rule of the pull request governance gate: a pull request from a branch of this repository must come from
    # a GSD phase branch (`gsd/phase-<number>-<slug>`, GH-07) or a bot branch (`renovate/*`, `release-please--*`). A pull
    # request from a fork is not subject to the rule, and an empty head ref of a same-repository pull request fails closed.
    # All inputs arrive through environment variables, never arguments:
    #   PR_HEAD_REF   head branch name
    #   PR_HEAD_REPO  full name of the repository the head branch lives in
    #   PR_BASE_REPO  full name of the repository the pull request targets
    # The values are compared and printed, never evaluated by the shell.

H2. `scripts/governance/test-check-branch-name.sh`, lines 3-4, after the shebang and the SPDX line:

    # Self-contained tests for check-branch-name.sh: every case runs the real script in an environment built from nothing
    # and asserts the exit code and a key output line.

H3. `scripts/governance/test-check-branch-name.sh`, the allowlist right after the passed and failed counters and one
blank line:

    # The environment that the script starts with, and nothing else (the allowlist of the Build Rules in .claude/CLAUDE.md):
    # `env -i` drops every inherited variable, such as the Actions variables of a runner. The script runs only bash
    # builtins and reads no HOME or TMPDIR, so PATH is a directory that links bash alone.
    TOOLS="$TMP/tools"
    mkdir "$TOOLS"
    ln -s "$(command -v bash)" "$TOOLS/bash"
    BASE_ENV=(PATH="$TOOLS")

I. `renovate.json5` (Task 2), the four comment lines right above the rule whose `description` starts
`GSD (agent commands, agents and hooks)`, which start with `// A GSD release replaces the commands, agents and hooks`
and end with `after every automerge rule because later rules win.`, become:

        // A GSD release is never automerged, and its pin never takes the governance exemption (`never_exempt_reason` in
        // scripts/governance/check-pr.sh), for the reason that ADR-0041 gives. The review steps are in the
        // update-dependencies skill. Like the rule above, it stays after every automerge rule because later rules win.

J. `renovate.json5` (Task 2), the three comment lines right above the rule whose `description` starts
`Axon Framework IntelliJ plugin`, which start with `// The Axon Framework plugin runs third-party code` and end with
`update-dependencies skill holds the checksum steps.`, become:

        // The Axon Framework plugin is never automerged, and its pin never takes the governance exemption
        // (`never_exempt_reason` in scripts/governance/check-pr.sh), for the reason that ADR-0041 gives. The
        // update-dependencies skill holds the checksum steps.

   (Blocks I and J carry a margin of four spaces for this block plus the four spaces of the file's indent.)

K. `.claude/skills/update-dependencies/SKILL.md` (Task 2), the first paragraph of the section `## The GSD pin` (three
lines, from `The pull request of a new GSD release changes only` to `the steps below review it before that.`) becomes:

    The pull request of a new GSD release changes only `governance/gsd-version`, because the GSD installation is not
    committed. The pin never takes the governance exemption (`never_exempt_reason` in `scripts/governance/check-pr.sh`, for
    the reason that ADR-0041 gives), so the steps below review the release before it is installed.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false`. The item integrates no external API, so no `COVERAGE.md` is written.
- Assumption delta: `query assumption-delta scan 261223-cbf --json` returned `skipped: true, reason:
  phase_unresolved`, because a quick item has no ROADMAP section. The checkpoint does not fire, and no decision is
  recorded.
- Schema push gate: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so it is skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. Its
  one high threat is mitigated by Task 2's gates.
</detector_outcomes>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "the governance job runs the branch-name rule from its own script": new script and test, the workflow step, and check-pr.sh without the branch rule</name>
  <files>scripts/governance/check-branch-name.sh, scripts/governance/test-check-branch-name.sh, .github/workflows/governance.yml, scripts/governance/check-pr.sh, scripts/governance/test-check-pr.sh</files>
  <precondition>Before any edit, `/bin/bash scripts/governance/test-check-pr.sh` ends with `178 passed, 0 failed`, and its `ok` case names, sorted with `LC_ALL=C sort`, give `cksum` `3881910840 11312` (the cases of HEAD 7428d255 that the case-name checksums of this plan start from; sibling 261223-cbg does not touch the test).</precondition>
  <read_first>
    - scripts/governance/check-pr.sh (whole; lines 3-33 hold the header and the constants, 70-79 `validate_inputs`, 166-187 the branch rule, 206-214 and 316-327 the label gate's start and `main`)
    - scripts/governance/test-check-pr.sh (lines 1-55, 300-410 for the Renovate cases with their head-ref arguments, 1020-1062 for the branch section)
    - .github/workflows/governance.yml (whole)
    - scripts/lint/shell-tests-and-isolation.sh (lines 1-30: how the step finds and starts the tests)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the Build Rules of .claude/CLAUDE.md (the `env -i` allowlist of a shell test)
    - the planning_decisions and target_text blocks of this plan (decisions 1-7, 12-14; blocks A, C, E, H1, H2, H3)
  </read_first>
  <behavior>
    - The twelve moved cases pass in `test-check-branch-name.sh` with the names, exit codes and output patterns they had in `test-check-pr.sh`: a phase branch with a long slug or a decimal phase, a Renovate branch and a release-please branch pass; feature/x, gsd/phase, gsd/phase-x, gsd/quick-x and a look-alike Unicode name fail; an empty head ref and an empty PR_BASE_REPO fail closed; a fork passes with the fork message.
    - `test-check-pr.sh` passes its remaining 165 cases unchanged in name and result.
    - `check-pr.sh` started with a docs-only list, a human author, no PR_BASE_REPO and the head ref feature/x prints exactly `governance: no governed file is touched` and exits 0 (at HEAD it exits 1 on the missing PR_BASE_REPO).
    - With the release-please pattern line deleted from a scratch copy of `check-branch-name.sh`, the copied test fails at the case "a release-please branch passes".
  </behavior>
  <action>
1. Run the precondition. Then create `scripts/governance/check-branch-name.sh` with the Write tool as planning
   decision 3 and block H1 say, moving the three branch patterns and `check_branch_name` from `check-pr.sh` verbatim.
2. Create `scripts/governance/test-check-branch-name.sh` with the Write tool as planning decisions 4 and 5 and blocks
   H2 and H3 say, moving the twelve cases with their names, exit codes, patterns and branch variables unchanged.
3. With the Edit tool, change `scripts/governance/check-pr.sh` as planning decision 7 and block A say: the new header,
   no branch patterns, no `check_branch_name` and no `# Rule 2:` comment, no PR_BASE_REPO check in `validate_inputs`,
   the renamed comment above `check_governed_files`, and `main` ending with `check_governed_files || return 1`. Leave
   everything else of the file for Task 2.
4. With the Edit tool, change `scripts/governance/test-check-pr.sh` as planning decision 6 and block C say: remove the
   branch section, replace DEFAULT_ENV, drop the trailing head-ref argument of every Renovate case with five
   replace_all edits of the space plus argument, and remove the GSD_BRANCH and AXON_BRANCH lines.
5. With the Edit tool, change `.github/workflows/governance.yml` as planning decision 1 and block E say.
6. Run `chmod +x` on the two new files, then stage them with plain `git add` on the two paths (one git command), so the
   shell-tests step sees the new test.
7. Run the verify block. Fix every finding at its root, with no suppression, baseline, skipped step, `spotlessApply` or
   Vale or typos exception, as section 5 of the verify-before-commit skill orders. Then stage the three edited files
   with plain `git add` and commit with plain `git commit`:
   `refactor(quick-261223-cbf): run the branch-name rule from its own script in the governance job`. The pre-commit hook
   runs on the staged files; when it reformats or rejects a file, fix the file with the Edit tool and commit again, never
   bypassing the hook.
  </action>
  <verify>
    <automated>( set -o pipefail; W=$(mktemp -d) || exit 1
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
/bin/bash scripts/governance/test-check-branch-name.sh >"$W/b.out" 2>&1 || gate_failed "test-check-branch-name.sh passes"
test "$(tail -n 1 "$W/b.out")" = '12 passed, 0 failed' || gate_failed "test-check-branch-name.sh runs 12 cases"
/bin/bash scripts/governance/test-check-pr.sh >"$W/p.out" 2>&1 || gate_failed "test-check-pr.sh passes"
test "$(tail -n 1 "$W/p.out")" = '165 passed, 0 failed' || gate_failed "test-check-pr.sh runs 165 cases"
test "$(sed -n 's/^ok   - //p' "$W/b.out" | LC_ALL=C sort | cksum)" = '3582106738 485' || gate_failed "the names of the twelve moved cases"
test "$(sed -n 's/^ok   - //p' "$W/b.out" "$W/p.out" | LC_ALL=C sort | cksum)" = '2272486246 11245' || gate_failed "every case name of HEAD but the dropped one survives"
test "$(grep -c -e PR_HEAD_REF -e PR_HEAD_REPO -e PR_BASE_REPO -e _BRANCH_PATTERN scripts/governance/check-pr.sh)" = 0 || gate_failed "check-pr.sh reads no branch input"
test "$(grep -c -e PR_HEAD_REF -e PR_HEAD_REPO -e PR_BASE_REPO -e GSD_BRANCH -e AXON_BRANCH scripts/governance/test-check-pr.sh)" = 0 || gate_failed "test-check-pr.sh passes no branch input"
printf '%s' '[{"filename": "docs/tooling.md", "status": "modified"}]' >"$W/docs.json" || gate_failed "write the docs-only fixture"
out=$(env -i PATH="$PATH" HOME="$W" TMPDIR="$W" GOVERNED_PATHS_FILE=governance/governed-paths.txt PR_FILES_JSON="$W/docs.json" PR_LABELS_JSON='[]' PR_AUTHOR=maintainer PR_HEAD_REF=feature/x bash scripts/governance/check-pr.sh 2>&1) || gate_failed "check-pr.sh passes a docs-only list from any branch"
test "$out" = 'governance: no governed file is touched' || gate_failed "check-pr.sh reports nothing about the branch"
out=$(env -i PATH="$PATH" PR_HEAD_REF=gsd/phase-4-script-cohesion PR_HEAD_REPO=owner/repo PR_BASE_REPO=owner/repo bash scripts/governance/check-branch-name.sh 2>&1) || gate_failed "check-branch-name.sh passes a phase branch"
test "$out" = "governance: head branch name 'gsd/phase-4-script-cohesion' is allowed" || gate_failed "check-branch-name.sh reports the allowed name"
entry=$(git ls-files -s -- scripts/governance/check-branch-name.sh) || gate_failed "git ls-files of check-branch-name.sh runs"
test "${entry%% *}" = 100755 || gate_failed "check-branch-name.sh is tracked at mode 100755"
entry=$(git ls-files -s -- scripts/governance/test-check-branch-name.sh) || gate_failed "git ls-files of test-check-branch-name.sh runs"
test "${entry%% *}" = 100755 || gate_failed "test-check-branch-name.sh is tracked at mode 100755"
grep -q -x -F 'BASE_ENV=(PATH="$TOOLS")' scripts/governance/test-check-branch-name.sh || gate_failed "the new test starts the script with the allowlist of block H3"
test "$(awk 'length > 120' scripts/governance/check-pr.sh scripts/governance/check-branch-name.sh scripts/governance/test-check-branch-name.sh | grep -c .)" = 0 || gate_failed "no line over 120 columns in the three scripts"
G=.github/workflows/governance.yml
awk '/^      - name: Check the governed files$/{a=NR} /^      - name: Check the branch name$/{b=NR} END{exit !(a && b && a < b)}' "$G" || gate_failed "the workflow has both check steps in this order"
files_step=$(awk '/^      - name: Check the governed files$/{p=1} p && /^$/{exit} p' "$G") || gate_failed "read the governed-files step"
branch_step=$(awk '/^      - name: Check the branch name$/{p=1} p && /^$/{exit} p' "$G") || gate_failed "read the branch-name step"
printf '%s\n' "$files_step" | grep -q -x -F '        run: scripts/governance/check-pr.sh' || gate_failed "the governed-files step runs check-pr.sh"
! printf '%s\n' "$files_step" | grep -q -e PR_HEAD -e PR_BASE_REPO || gate_failed "the governed-files step passes no branch input"
printf '%s\n' "$branch_step" | grep -q -x -F '        if: ${{ !cancelled() }}' || gate_failed "the branch-name step runs after a failed step"
printf '%s\n' "$branch_step" | grep -q -x -F '        run: scripts/governance/check-branch-name.sh' || gate_failed "the branch-name step runs check-branch-name.sh"
for key in PR_HEAD_REF PR_HEAD_REPO PR_BASE_REPO; do printf '%s\n' "$branch_step" | grep -q -E "^          $key: " || gate_failed "the branch-name step passes $key"; done
grep -q -x -F '    needs: [governance]' "$G" || gate_failed "governance-success still needs the governance job"
M=$(mktemp -d) || gate_failed "create the mutation directory"
cp scripts/governance/check-branch-name.sh scripts/governance/test-check-branch-name.sh "$M/" || gate_failed "copy the script and its test"
sed -i.bak '/^readonly RELEASE_BRANCH_PATTERN=/d' "$M/check-branch-name.sh" || gate_failed "apply the mutation"
test "$(grep -c 'RELEASE_BRANCH_PATTERN=' "$M/check-branch-name.sh")" = 0 || gate_failed "the mutation removed the release-please pattern"
/bin/bash "$M/test-check-branch-name.sh" >"$M/out" 2>&1 && gate_failed "the new test fails without the release-please pattern"
grep -q '^FAIL - a release-please branch passes' "$M/out" || gate_failed "the mutation fails the release-please case"
mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig reuse typos latin-script shell-tests-and-isolation || gate_failed "lint steps actionlint, zizmor, shellcheck, editorconfig, reuse, typos, latin-script, shell-tests-and-isolation"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- new test, cases passed: [HEAD=absent EXPECT==12 @7428d255] -->
    <!-- test-check-pr.sh, cases passed: [HEAD=178 EXPECT==165 @7428d255] -->
    <!-- sorted names of the new test, cksum '3582106738 485': [HEAD=absent EXPECT==present @7428d255] -->
    <!-- sorted names of both tests, cksum '2272486246 11245' = the 178 HEAD names (cksum '3881910840 11312') minus the dropped fork-and-governed case: [HEAD=absent EXPECT==present @7428d255 GUARD MUTATION: a case lost or renamed in the move] -->
    <!-- lines of check-pr.sh naming a branch input or pattern: [HEAD=11 EXPECT==0 @7428d255] -->
    <!-- lines of test-check-pr.sh naming a branch input or GSD_BRANCH or AXON_BRANCH: [HEAD=49 EXPECT==0 @7428d255] -->
    <!-- exit status of check-pr.sh on a docs-only list with feature/x and no PR_BASE_REPO (HEAD prints "PR_BASE_REPO is not set"; afterwards only the no-governed-file line): [HEAD=error:1 EXPECT==0 @7428d255] -->
    <!-- check-branch-name.sh on gsd/phase-4-script-cohesion prints only the allowed line: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- index entries of the two new files at mode 100755: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- allowlist line of block H3 in the new test (PATH links only bash; no HOME or TMPDIR): [HEAD=absent EXPECT==present @7428d255] -->
    <!-- lines over 120 columns in check-pr.sh and the two new files: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edited line over 120 columns] -->
    <!-- step "Check the branch name" with if, run and the three env keys, after step "Check the governed files", which has no branch input: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- needs line of governance-success: [HEAD=present EXPECT==present @7428d255 GUARD MUTATION: the required context detached from the job] -->
    <!-- exit status of the copied new test after the release-please pattern is deleted from its copied script (it fails at "a release-please branch passes"): [HEAD=absent EXPECT==error:1 @7428d255] -->
    <!-- this block, run at planning in a scratch repository with every step but the two mise lines: HEAD state fails at "test-check-branch-name.sh passes"; Task 1 end state prints "verify: every gate passed" under bash and zsh; a dropped if line and a branch variable in the governed-files step each fail with their gate name -->
  </verify>
  <done>The governance job runs `check-pr.sh` with the files, labels and author only and then `check-branch-name.sh`
  with the branch variables, even after a failed step. The new script and its test exist at mode 100755, the test passes
  its twelve moved cases under /bin/bash and fails when a pattern is lost, `check-pr.sh` no longer reads or reports the
  branch, `test-check-pr.sh` passes its 165 remaining cases, the listed lint steps and `spotlessCheck` pass, and the
  change is committed.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Split the governed-file rule of check-pr.sh into named steps with one author comparison, and write each never-exempt reason in one place</name>
  <files>scripts/governance/check-pr.sh, scripts/governance/test-check-pr.sh, renovate.json5, .claude/skills/update-dependencies/SKILL.md</files>
  <precondition>Task 1 is committed, and sibling 261223-cbg has landed on the branch: `renovate.json5` still holds the two comments that blocks I and J replace, each found by its first words.</precondition>
  <read_first>
    - scripts/governance/check-pr.sh as committed by Task 1 (whole)
    - scripts/governance/test-check-pr.sh as committed by Task 1 (the GSD pin and Axon plugin pin blocks, about lines 350-405)
    - renovate.json5 (the GSD rule and the Axon Framework IntelliJ plugin rule with the comments above them)
    - .claude/skills/update-dependencies/SKILL.md (sections `The Axon Framework IntelliJ plugin` and `The GSD pin`)
    - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md (the bullet on `never_exempt_reason` in Decision Outcome) and docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (section The Axon Framework plugin)
    - the planning_decisions and target_text blocks of this plan (decisions 8, 9, 12, 13 and 16; blocks B, D, I, J and K)
  </read_first>
  <behavior>
    - `test-check-pr.sh` passes the same 165 cases as after Task 1, with the same names: the label gate, the Renovate exemption with its version-only, sidecar and never-exempt cases, the files API limit, the WR-05 reading guards, the grammar and the boundary cases.
    - With BOT_AUTHOR changed to `maintainer` in a scratch copy, the copied test fails at the case "a human author with a version-only diff still needs the label", so the one author comparison guards the exemption.
    - Outside `.planning/` and `docs/adr/`, only `check-pr.sh` contains either never-exempt reason text, and `renovate.json5` still validates.
  </behavior>
  <action>
1. With the Edit tool, restructure `check_governed_files` of `scripts/governance/check-pr.sh` into the named steps of
   planning decision 8: the four script-level arrays, `read_records`, `record_never_exempt`, `is_exempt_change`,
   `classify_file`, `report_verdict`, and the short `check_governed_files` that calls them. Keep every output line,
   stream and exit code; keep `normalize`, `changed_lines`, `is_version_only`, `is_sidecar_version_move`,
   `check_files_api_limit` and `main` as Task 1 left them. Compare PR_AUTHOR with BOT_AUTHOR in `classify_file` only.
2. With the Edit tool, replace the comment above `never_exempt_reason` with block B, so the case arms are the only
   statement of each reason (planning decision 9).
3. With the Edit tool, replace the two fixture comments of `scripts/governance/test-check-pr.sh` with block D, so they
   cite `never_exempt_reason` and the ADR and no longer restate the reasons. Change nothing else in the test.
4. With the Edit tool, replace the two comments of `renovate.json5` with blocks I and J, finding each by the rule's
   description and the comment's first words (planning decision 9), and the first paragraph of the section
   `The GSD pin` of `.claude/skills/update-dependencies/SKILL.md` with block K. Change nothing else in either file.
5. Run the verify block. Fix every finding at its root as decision 16 says. Stage the four files with plain `git add`
   and commit with plain `git commit`:
   `refactor(quick-261223-cbf): split the governed-file rule into named steps and keep each never-exempt reason once`.
  </action>
  <verify>
    <automated>( set -o pipefail; W=$(mktemp -d) || exit 1
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
F=scripts/governance/check-pr.sh
/bin/bash scripts/governance/test-check-pr.sh >"$W/p.out" 2>&1 || gate_failed "test-check-pr.sh passes"
test "$(tail -n 1 "$W/p.out")" = '165 passed, 0 failed' || gate_failed "test-check-pr.sh runs 165 cases"
test "$(sed -n 's/^ok   - //p' "$W/p.out" | LC_ALL=C sort | cksum)" = '2957297837 10760' || gate_failed "the case names are those after Task 1"
for step in read_records record_never_exempt is_exempt_change classify_file report_verdict; do grep -q -x -F "$step() {" "$F" || gate_failed "check-pr.sh defines the step $step"; done
test "$(grep -v '^[[:space:]]*#' "$F" | grep -c PR_AUTHOR)" = 1 || gate_failed "check-pr.sh compares the author once"
test "$(grep -c "maintainer's Claude Code session" "$F")" = 1 || gate_failed "check-pr.sh states the GSD reason once, in its case arm"
test "$(grep -c 'inside the required Qodana gate' "$F")" = 1 || gate_failed "check-pr.sh states the plugin reason once, in its case arm"
grep -q 'ADR-0041' "$F" || gate_failed "check-pr.sh cites ADR-0041"
grep -q 'ADR-0018' "$F" || gate_failed "check-pr.sh cites ADR-0018"
hits=$(git grep -l -i -e "maintainer's Claude Code session" -e 'inside the required Qodana gate' -- . ':!.planning' ':!docs/adr') || gate_failed "git grep of the never-exempt reasons runs"
test "$hits" = scripts/governance/check-pr.sh || gate_failed "outside the ADRs only check-pr.sh states a never-exempt reason (found: $hits)"
test "$(grep -c 'never_exempt_reason' renovate.json5)" -ge 2 || gate_failed "both renovate.json5 comments cite never_exempt_reason"
test "$(awk 'length > 120' "$F" | grep -c .)" = 0 || gate_failed "no line of check-pr.sh over 120 columns"
test "$(awk 'length > 120' .claude/skills/update-dependencies/SKILL.md | grep -c .)" -lt 13 || gate_failed "the rewritten skill paragraph has no line over 120 columns"
M=$(mktemp -d) || gate_failed "create the mutation directory"
mkdir -p "$M/scripts/governance" "$M/governance" || gate_failed "create the mutation tree"
cp "$F" scripts/governance/governed-paths.sh scripts/governance/test-check-pr.sh "$M/scripts/governance/" || gate_failed "copy the script, its helper and its test"
cp governance/governed-paths.txt "$M/governance/" || gate_failed "copy the governed list"
sed -i.bak 's/^readonly BOT_AUTHOR="renovate\[bot\]"$/readonly BOT_AUTHOR="maintainer"/' "$M/scripts/governance/check-pr.sh" || gate_failed "apply the mutation"
test "$(grep -c '^readonly BOT_AUTHOR="maintainer"$' "$M/scripts/governance/check-pr.sh")" = 1 || gate_failed "the mutation set BOT_AUTHOR to maintainer"
/bin/bash "$M/scripts/governance/test-check-pr.sh" >"$M/out" 2>&1 && gate_failed "the test fails when a human counts as the bot"
grep -q '^FAIL - a human author with a version-only diff still needs the label' "$M/out" || gate_failed "the mutation fails the human-author case"
mise x -- scripts/lint.sh shellcheck editorconfig typos latin-script link-anchors renovate shell-tests-and-isolation || gate_failed "lint steps shellcheck, editorconfig, typos, latin-script, link-anchors, renovate, shell-tests-and-isolation"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- test-check-pr.sh, cases passed (165 after Task 1 as well): [HEAD=178 EXPECT==165 @7428d255] -->
    <!-- sorted names of test-check-pr.sh, cksum '2957297837 10760' = the names after Task 1: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- definition lines of the five named steps in check-pr.sh, each checked with grep -q -x: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- non-comment lines of check-pr.sh that name PR_AUTHOR: [HEAD=2 EXPECT==1 @7428d255] -->
    <!-- lines of check-pr.sh with the GSD reason text (the case arm only): [HEAD=2 EXPECT==1 @7428d255] -->
    <!-- lines of check-pr.sh with the Qodana reason text (the case arm only): [HEAD=2 EXPECT==1 @7428d255] -->
    <!-- lines of check-pr.sh citing ADR-0041: [HEAD=1 EXPECT>=1 @7428d255 GUARD MUTATION: the comment of block B written without the citation] -->
    <!-- lines of check-pr.sh citing ADR-0018: [HEAD=1 EXPECT>=1 @7428d255 GUARD MUTATION: the comment of block B written without the citation] -->
    <!-- tracked files outside .planning and docs/adr that state a never-exempt reason (HEAD: the skill, renovate.json5, check-pr.sh, test-check-pr.sh): [HEAD=4 EXPECT==1 @7428d255] -->
    <!-- lines of renovate.json5 naming never_exempt_reason: [HEAD=0 EXPECT>=2 @7428d255] -->
    <!-- lines of check-pr.sh over 120 columns: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edited line over 120 columns] -->
    <!-- lines of the skill over 120 columns (one of them in the paragraph that block K replaces): [HEAD=13 EXPECT<13 @7428d255] -->
    <!-- exit status of the copied test after BOT_AUTHOR is set to maintainer in the copied script (10 cases fail at HEAD and on the planning prototype, among them the human-author case): [HEAD=error:1 EXPECT==error:1 @7428d255 GUARD MUTATION: BOT_AUTHOR set to maintainer] -->
    <!-- this block, run at planning in a scratch repository with every step but the two mise lines, printed "verify: every gate passed" on the Task 2 end state under bash and zsh; renovate-config-validator passed the edited renovate.json5, and typos passed it and the skill -->
  </verify>
  <done>`check_governed_files` reads the list, sorts each entry with `classify_file` and reports with `report_verdict`;
  the author is compared with renovate[bot] once; each never-exempt reason is written in one place, the rule in the case
  arm of `never_exempt_reason` and the rationale in ADR-0041, and the comment above the function, the test fixtures, the
  two comments of `renovate.json5` and the GSD pin paragraph of the skill cite them; all 165 cases pass with unchanged
  names; the BOT_AUTHOR mutation fails the test; the listed lint steps and `spotlessCheck` pass; the change is
  committed.</done>
</task>

<task type="auto">
  <name>Task 3: Point the other readers of the gate at the split, close the todo and run the full gates</name>
  <files>scripts/governance/test-list-pr-files.sh, docs/adr/0003-governance-gate-trust-boundary.md, .planning/todos/completed/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md, .planning/todos/pending/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md</files>
  <precondition>Task 2 is committed.</precondition>
  <read_first>
    - scripts/governance/test-list-pr-files.sh (lines 80-95 and 165-185, where `run_gate` is defined and called)
    - docs/adr/0003-governance-gate-trust-boundary.md (front matter, lines 9-14 and More Information)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation
    - .planning/todos/completed/2026-12-22-correct-what-up-0006-and-up-0013-say-about-an-axon-server-tr.md, section Outcome (the form)
    - the planning_decisions and target_text blocks of this plan (decisions 2, 9, 10, 12, 14, 15 and 16; blocks F and G)
  </read_first>
  <action>
1. With the Edit tool, replace `run_gate` of `scripts/governance/test-list-pr-files.sh` and its comment with block F
   (planning decision 10). Change nothing else in the test.
2. With the Edit tool, change ADR-0003 as block G shows: the front matter date becomes the local date of the commit,
   lines 12-14 become the three lines of the block, and the dated note, with the same date, goes after the last
   More Information bullet and before `### When to revisit`. Change nothing else in the ADR.
3. Stage the two files with plain `git add` and commit with plain `git commit`:
   `docs(quick-261223-cbf): name the gate scripts of ADR-0003 by their directory and run the gate with its own inputs`.
4. Close the todo through GSD. Resolve `$T` as planning decision 12 says, then run
   `node "$T" todo complete 2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says:
   - done in quick task 261223-cbf (with its date) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`;
   - the branch-name rule is `scripts/governance/check-branch-name.sh` with `scripts/governance/test-check-branch-name.sh`,
     run by the step `Check the branch name` of `.github/workflows/governance.yml`;
   - `check-pr.sh` keeps its file name (decided by the batch coordinator so that no governed file is removed, instead of
     the new name the todo suggested) and only the governed-file rule, split into named steps with one author
     comparison;
   - where each never-exempt reason is written: the rule and the printed reason in the case arms of
     `never_exempt_reason` in `scripts/governance/check-pr.sh`, the rationale in ADR-0041, which leaves the Axon
     Framework plugin pin to ADR-0018;
   - every place that now cites them, from `git grep -l never_exempt_reason -- . ':!.planning'` and the edits of this
     item: the comment above `never_exempt_reason`, the fixture comments of `scripts/governance/test-check-pr.sh`, the
     two comments of `renovate.json5`, the sections `The GSD pin` and `The Axon Framework IntelliJ plugin` of the
     `update-dependencies` skill, `docs/tooling.md` and the comment in `governance/governed-paths.txt`;
   - ADR-0003 got a dated note; and the plan and summary directory
     `.planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/` in a code span.
   Do not edit `.planning/STATE.md`. Stage the removed pending file and the new completed file with plain `git add` on
   the two paths, each git command on its own (UP-0033), and commit with plain `git commit`:
   `docs(quick-261223-cbf): close the todo on the branch-name rule of the governance gate`.
5. Run the verify block. It also checks that every change is committed, so it runs after step 4. Fix each finding at
   its root as decision 16 says, with no suppression, baseline or skipped step, commit each fix with the scope
   `(quick-261223-cbf)`, and run the block again until it prints `verify: every gate passed`. Qodana does not run,
   because no Kotlin or Gradle file changed.
6. ADR-0029 review (planning decision 15): ask the four questions about `check-pr.sh`, `check-branch-name.sh`, their
   tests and the governance job, and record every answer for the SUMMARY.
7. In the SUMMARY, name the result of each verify block, the places that cite a never-exempt reason or the moved rule
   (planning decision 15), every deviation from a target_text block with its reason (decision 16), and the ADR-0029
   answers.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
A=docs/adr/0003-governance-gate-trust-boundary.md
D=$(sed -n 's/^date: "\([0-9-]*\)"$/\1/p' "$A") || gate_failed "read the date of ADR-0003"
test -n "$D" && test "$D" != 2026-12-17 || gate_failed "ADR-0003 carries the commit day as its date"
test "$(grep -c -F -- "- Update of $D (quick task 261223-cbf): no decision changed." "$A")" = 1 || gate_failed "ADR-0003 has one note of 261223-cbf with the same date"
! grep -q -F '`scripts/governance/list-pr-files.sh`, `scripts/governance/check-pr.sh`' "$A" || gate_failed "the Context of ADR-0003 no longer lists the gate scripts"
grep -q -F '`scripts/governance/` that it runs and `governance/governed-paths.txt`' "$A" || gate_failed "the Context of ADR-0003 names the scripts under scripts/governance/"
test "$(awk 'length > 120' "$A" | grep -c .)" = 0 || gate_failed "no line of ADR-0003 over 120 columns"
test "$(awk '/^run_gate\(\) \{/,/^\}/' scripts/governance/test-list-pr-files.sh | grep -c -e PR_HEAD -e PR_BASE_REPO)" = 0 || gate_failed "run_gate passes no branch input"
W=$(mktemp -d) || gate_failed "create a temporary directory"
/bin/bash scripts/governance/test-list-pr-files.sh >"$W/l.out" 2>&1 || gate_failed "test-list-pr-files.sh passes"
test "$(tail -n 1 "$W/l.out")" = '25 passed, 0 failed' || gate_failed "test-list-pr-files.sh runs 25 cases"
TODO=2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md
C=.planning/todos/completed/$TODO
test -f "$C" && test ! -e ".planning/todos/pending/$TODO" || gate_failed "the todo moved to completed"
outcome=$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C") || gate_failed "read the Outcome of the todo"
for word in 261223-cbf check-branch-name.sh never_exempt_reason ADR-0041 renovate.json5 update-dependencies; do printf '%s\n' "$outcome" | grep -q -F -- "$word" || gate_failed "the Outcome names $word"; done
hits=$(git grep -l -e check_branch_name -e _BRANCH_PATTERN -- . ':!.planning') || gate_failed "git grep of the moved rule runs"
test "$hits" = scripts/governance/check-branch-name.sh || gate_failed "only check-branch-name.sh holds the branch rule (found: $hits)"
state=$(git log --fixed-strings --grep='(quick-261223-cbf)' --format=%h -- .planning/STATE.md) || gate_failed "git log of STATE.md runs"
test -z "$state" || gate_failed "no commit of this item touches .planning/STATE.md"
dirty=$(git status --porcelain) || gate_failed "git status runs"
test -z "$dirty" || gate_failed "every change is committed"
log=$(git log --fixed-strings --grep='(quick-261223-cbf)' --no-renames --name-only --format=) || gate_failed "git log of this item's commits runs"
files=$(printf '%s\n' "$log" | sed -e '/^$/d' -e '/^\.planning\/quick\//d' | LC_ALL=C sort -u) || gate_failed "list the files of this item's commits"
expected=$(printf '%s\n' .claude/skills/update-dependencies/SKILL.md .github/workflows/governance.yml ".planning/todos/completed/$TODO" ".planning/todos/pending/$TODO" docs/adr/0003-governance-gate-trust-boundary.md renovate.json5 scripts/governance/check-branch-name.sh scripts/governance/check-pr.sh scripts/governance/test-check-branch-name.sh scripts/governance/test-check-pr.sh scripts/governance/test-list-pr-files.sh | LC_ALL=C sort) || gate_failed "build the planned file list"
test "$files" = "$expected" || gate_failed "the commits of this item touch exactly the planned files"
mise x -- scripts/lint.sh || gate_failed "the full lint"
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain || gate_failed "checkAdrs, spotlessCheck and both architecture suites"
echo "verify: every gate passed" )</automated>
    <!-- ADR-0003 notes of 261223-cbf dated like the front matter, whose date is no longer 2026-12-17: [HEAD=0 EXPECT==1 @7428d255] -->
    <!-- ADR-0003 Context line that lists the two gate scripts by name: [HEAD=present EXPECT==absent @7428d255] -->
    <!-- ADR-0003 Context phrase of block G that names the scripts by their directory: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- ADR-0003 lines over 120 columns: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edited line over 120 columns] -->
    <!-- lines of run_gate naming a branch input: [HEAD=2 EXPECT==0 @7428d255] -->
    <!-- test-list-pr-files.sh, cases passed: [HEAD=25 EXPECT==25 @7428d255 GUARD MUTATION: run_gate left without an input that check-pr.sh still needs] -->
    <!-- completed todo whose Outcome names the item, the new script, the rule's owner, the rationale's owner and the citing renovate.json5 and skill: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- pending copy of the todo: [HEAD=present EXPECT==absent @7428d255] -->
    <!-- tracked files outside .planning holding the branch rule's function or patterns (HEAD: check-pr.sh only): [HEAD=1 EXPECT==1 @7428d255 GUARD MUTATION: the rule left in check-pr.sh or copied elsewhere] -->
    <!-- commits of this item that touch .planning/STATE.md: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a scoped commit of STATE.md] -->
    <!-- lines of git status porcelain on a clean checkout: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an uncommitted or untracked file] -->
    <!-- this block, run at planning in a scratch repository with every step but the two mise lines, printed "verify: every gate passed" on the Task 3 end state under bash and zsh, with and without a later scoped SUMMARY commit under .planning/quick/; an untracked file, a scoped commit of STATE.md and a scoped commit of a file outside the plan each failed with their gate name; Vale and typos passed the ADR-0003 copy -->
  </verify>
  <done>`test-list-pr-files.sh` runs the gate with the gate's own inputs and passes its 25 cases; ADR-0003 names the
  scripts under `scripts/governance/` that the workflow runs and carries the commit day and its dated note; the todo is
  completed with an Outcome that says where each never-exempt reason is written and names every place that cites it;
  no commit of the item touches STATE.md; the tree is clean and the item's commits touch exactly the planned files; the
  full lint, `checkAdrs`, `spotlessCheck` and both architecture suites pass on the committed tree; the verify block
  prints `verify: every gate passed`; the ADR-0029 answers and the citing places are recorded for the SUMMARY.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261223-cbf, its todo, the constraints of the batch) | Plan coverage |
|---|---|
| Move the branch-name rule into `scripts/governance/check-branch-name.sh` | Task 1 step 1; planning decision 3; Task 1 gates (behaviour, mutation, case names); the Task 3 `git grep` of the rule's single home |
| With its own test | Task 1 step 2; planning decisions 4 and 5; the 12/0 run and the case-name checksums |
| Run by `.github/workflows/governance.yml` | Task 1 step 5; planning decision 1; block E; the step-structure gates; actionlint and zizmor |
| `check-pr.sh` keeps only the governed-file rule | Task 1 step 3; planning decision 7; the branch-input count and the feature/x behaviour gate |
| `check-pr.sh` keeps its file name | Planning decision 2; no rename anywhere; the todo's Outcome records the choice |
| Each reason stays once | Task 2 steps 2-4; planning decision 9; blocks B, D, I, J and K; the reason-count gates and the repository-wide reason gate |
| Batch coordinator: the copies of the never-exempt reasons in `renovate.json5` and the update-dependencies skill cite the owner instead (WARNING finding) | Task 2 step 4; planning decisions 9, 11 and 12; `depends_on: [261223-cbg]`; the Task 3 Outcome names where each reason is written and every citing place |
| Batch coordinator: every verify block fails non-zero and names the failed gate; the STATE.md and clean-tree checks are asserted (BLOCKER finding) | Planning decision 16; the three automated verify blocks |
| Batch coordinator: behaviour checks instead of whole-file checksums, a pin only where no behaviour check exists, and what a root-cause fix of a pinned text does (INFO finding) | Planning decision 16; no file checksum remains; the case-name checksums pin which cases exist |
| `check_governed_files` split into named steps | Task 2 step 1; planning decision 8; the five-function count and the 165 unchanged cases |
| With one bot test | Planning decision 8 (`classify_file` holds the comparison); the PR_AUTHOR count gate and the BOT_AUTHOR mutation |
| `scripts/governance/test-check-pr.sh` passes | Tasks 1 and 2 verify (165/0 with unchanged names) |
| The new test (env -i) passes | Task 1 verify under /bin/bash; planning decision 4 (BASE_ENV allowlist); the `shell-tests-and-isolation` step |
| `mise x -- scripts/lint.sh` (actionlint, zizmor) passes | Task 1 runs the actionlint and zizmor steps; Task 3 runs the full lint |
| Todo Problem: the name states neither rule, ADR-0029 questions 1, 2 and 4, audit T-48 | Objective; the header of each script states its one rule; planning decision 15 and Task 3 step 6 |
| Todo: the governed path needs the label | Planning decision 12; the coordinator handles the label of the batch pull request |
| Constraint: governed files edited only with Edit and Write, the new script created with Write | Planning decision 12; every governed step of Tasks 1-3 uses the Edit or Write tool |
| Constraint: identical behaviour on pull requests, Renovate and bot branches; the pull request's own governance job runs the new code | Planning decision 1 (verdict unchanged); Task 1 and Task 2 case gates; the batch pull request's governance run |
| Constraint: keep off `governance/governed-paths.txt`, `.claude/settings.json`, `.gitignore` and `build-logic/**` | Planning decision 11; none of them is in files_modified |
| Constraint: an anchor link quoted in planning text goes in a code span | The plan quotes no anchor link |
| Constraint: shell tests run with /bin/bash and start scripts with env -i and an explicit allowlist | Planning decisions 4 and 13; every verify runs tests with /bin/bash |
| REQ AIDEV-06 (governed files need the label) | `check-pr.sh` keeps the rule unchanged in behaviour (Tasks 1 and 2) |
| REQ GH-07 (one `gsd/phase-{N}-{slug}` branch per phase) | `check-branch-name.sh` keeps the phase-branch rule unchanged in behaviour (Task 1) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request event to the governance job | The head ref, head repository, author, labels and the files list come from the pull request and are untrusted |
| the governance job to the required context `governance-success` | The context is green only when every step of the job passed; a lost or skipped check step would turn a failing rule green |
| the pull request's own tree to the gate (ADR-0003) | The workflow and both scripts run from the pull request's merge ref, so this pull request runs the code it changes |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. The one high threat is mitigated.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-cbf-01 | Elevation of privilege | the split of `check_governed_files` lets a non-version or never-exempt Renovate change, or a human change, pass without the label | high | mitigate | Task 2 keeps all 165 cases with unchanged names (case-name checksum), among them the never-exempt pins, the sidecar moves, the human-author and look-alike-author cases and the WR-05 guards; the BOT_AUTHOR mutation must fail the test; one author comparison (count gate) |
| T-261223-cbf-02 | Tampering | the branch-name rule is no longer enforced after the move (step missing, skipped or reading the wrong variables) | medium | mitigate | Block E; the Task 1 step-structure gates (both steps in order, `if: ${{ !cancelled() }}` on the branch-name step, its `run:` and its three env keys, no branch input in the governed-files step, `needs: [governance]` kept); the twelve moved cases; the release-pattern mutation; the batch pull request's own governance run executes the new step |
| T-261223-cbf-08 | Tampering | the comment edits of `renovate.json5` change a rule's behaviour, so a never-exempt pin is automerged | medium | mitigate | Task 2 replaces only `//` comment lines, found by the rule's description; the `renovate` lint step runs `renovate-config-validator --strict` and `renovate-notes.sh`; the batch pull request touches a governed file, so the maintainer reads the diff before the label |
| T-261223-cbf-03 | Tampering | a crafted head ref or author injects shell code | low | mitigate | Values reach the scripts only through `env` (ADR-0040), never through `${{ }}` inside `run:`; the scripts compare and print them and never evaluate them; zizmor's template-injection audit runs on the workflow |
| T-261223-cbf-04 | Spoofing | a look-alike Unicode branch name passes as a phase branch | low | mitigate | `check-branch-name.sh` exports `LC_ALL=C`; the moved case "a look-alike Unicode branch name never matches" |
| T-261223-cbf-05 | Denial of service | a missing base repository or head ref makes the branch rule pass by default | low | mitigate | `validate_inputs` fails closed on an empty PR_BASE_REPO and `check_branch_name` on an empty head ref of a same-repository pull request; both cases moved |
| T-261223-cbf-06 | Information disclosure | a check step sees a token or prints secrets | low | accept | Neither check step gets a token (only the listing step has GH_TOKEN), the job permissions do not change, and the scripts print only the ref, paths and labels |
| T-261223-cbf-07 | Tampering | this pull request edits the gate that judges it | medium | accept | The residual that ADR-0003 accepts for a one-maintainer repository: the batch pull request touches governed paths, so it needs the `governance-approved` label and the maintainer reads the governed diff before merging |
| T-261223-cbf-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the checks run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
Each verify block is one subshell that exits 1 at the first failed gate and prints `verify FAILED gate: <name>`, and
prints `verify: every gate passed` otherwise (planning decision 16). No gate pins the bytes of a file.

- Task 1 verify: the new test (12/0) and `test-check-pr.sh` (165/0) under /bin/bash, the case-name checksums of both,
  no branch input left in `check-pr.sh` or `test-check-pr.sh`, each script's behaviour on its own inputs, mode 100755
  of the new files, the allowlist line of the new test, the line widths, the structure and order of the two workflow
  steps, the mutation of the release-please pattern, the lint steps actionlint, zizmor, shellcheck, editorconfig, reuse,
  typos, latin-script and shell-tests-and-isolation, and `spotlessCheck`.
- Task 2 verify: `test-check-pr.sh` (165/0, unchanged case names), the five named steps, one author comparison, each
  reason once in `check-pr.sh` and cited, no other file outside `.planning/` and `docs/adr/` stating a reason, both
  `renovate.json5` comments citing `never_exempt_reason`, the line widths, the BOT_AUTHOR mutation, the lint steps
  shellcheck, editorconfig, typos, latin-script, link-anchors, renovate and shell-tests-and-isolation, and
  `spotlessCheck`.
- Task 3 verify: the ADR-0003 date, note, Context phrase and widths, `run_gate` without branch inputs and its 25 cases,
  the todo move with an Outcome that names the owners and the citing places, the moved rule's single home, no item
  commit touching STATE.md, a clean tree, the item's commits limited to the planned files, the full
  `mise x -- scripts/lint.sh`, `checkAdrs`, `spotlessCheck` and both architecture suites.
</verification>

<success_criteria>
- On a pull request, `governance-success` gives the same verdict as before for every head branch and every files list;
  the job reports the governed-file rule and the branch-name rule in two steps, each from its own script.
- `check-branch-name.sh` and `check-pr.sh` each hold one rule; `check-pr.sh` keeps its name, its governed-file rule is a
  sequence of named steps with one author comparison.
- Each never-exempt reason is written in one place: the rule in `never_exempt_reason` of `check-pr.sh`, the rationale
  in ADR-0041; `renovate.json5`, the update-dependencies skill and the test fixtures cite them.
- Both shell tests and `test-list-pr-files.sh` pass under /bin/bash, the full lint (actionlint and zizmor included) and
  the Gradle checks pass, and the todo is completed with an Outcome.
</success_criteria>

<output>
Create `.planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/261223-cbf-SUMMARY.md` when done
</output>
