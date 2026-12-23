---
phase: quick-261223-ksh
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/github-settings.sh
  - scripts/test-github-settings.sh
  - .github/workflows/settings-drift.yml
  - governance/governed-paths.txt
  - .claude/settings.json
  - scripts/governance/test-check-pr.sh
  - docs/tooling.md
  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STRUCTURE.md
  - .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md
  - .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md
  - .planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md
  - .planning/todos/completed/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md
files_deleted:
  - scripts/apply-github-settings.sh
  - scripts/test-apply-github-settings.sh
  - .planning/todos/pending/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md
autonomous: true
requirements: [GH-06, GH-07]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "A maintainer runs `scripts/github-settings.sh` in each of its three modes (`--dry-run`, the default, `--check` and `--apply`, with `--repo` and `--only`) and gets the same GitHub reads, writes, output lines and exit codes as the old script gave; only the usage text, the `github-settings:` prefix of the error messages and the tail of the unknown-section message differ"
    - "`scripts/github-settings.sh --help` prints the header of the file (the lines after the SPDX line up to `set -euo pipefail`, without the comment markers) followed by `Sections: ruleset repository security`, and a usage error prints the same text to standard error and exits 2; the script holds no second usage text"
    - "The section names are written once in the script, as `readonly SECTIONS=(ruleset repository security)`, which the `--only` validation, the default run label and the dispatch of `check_<section>` read; neither the header of the script nor `.github/workflows/settings-drift.yml` lists them"
    - "The Settings drift job runs `scripts/github-settings.sh --check --repo <repository>` with one `--only <name>` per word of `SETTINGS_DRIFT_SECTIONS` and none when the variable is empty or blank; without the `SETTINGS_READ_TOKEN` secret it prints its notice and calls nothing; a push to `main` that changes `scripts/github-settings.sh` starts it"
    - "`scripts/github-settings.sh` is a governed path (its entry in governance/governed-paths.txt, its `Edit(/...)` ask rule in .claude/settings.json and the boundary case of scripts/governance/test-check-pr.sh) and `scripts/test-github-settings.sh` is not; checkClaudeAskRules and the gate test pass"
    - "The renamed shell test passes 147 cases under /bin/bash, all 133 cases of the old test among them, starts the script with `env -i` and a PATH of the fake `gh` and a directory of linked real tools only, and covers the usage text and every mode"
    - "No current tracked file names the old script, only the planning history does; ADR-0037 carries the commit day and a dated note; the doctor todo names `scripts/github-settings.sh` as the third user of the shared usage idiom; the rename todo is completed with an Outcome; .planning/STATE.md is not edited; the full `mise x -- scripts/lint.sh` and the Gradle checks pass"
  artifacts:
    - path: "scripts/github-settings.sh"
      provides: "The only writer of the declared repository settings and the main ruleset, and their read-only drift check, under a name that covers its three modes, with one usage text and one section list"
      contains: "readonly SECTIONS=(ruleset repository security)"
    - path: "scripts/test-github-settings.sh"
      provides: "The 147 self-contained cases of the script against a fake gh, the usage text included"
      contains: "SCRIPT=\"$SCRIPT_DIR/github-settings.sh\""
    - path: ".github/workflows/settings-drift.yml"
      provides: "The weekly and on-push read-only drift check, which holds no section list"
      contains: "scripts/github-settings.sh --check --repo \"${GITHUB_REPOSITORY_NAME}\" \"${only[@]}\""
    - path: "governance/governed-paths.txt"
      provides: "The governed entry of the settings writer under its new name"
      contains: "scripts/github-settings.sh"
    - path: ".claude/settings.json"
      provides: "The ask rule that mirrors the governed entry"
      contains: "Edit(/scripts/github-settings.sh)"
    - path: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      provides: "The ruleset decision, which names the apply command and the test by their new names, with a dated note"
      contains: "(quick task 261223-ksh): no decision changed."
    - path: ".planning/todos/completed/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: ".github/workflows/settings-drift.yml"
      to: "scripts/github-settings.sh"
      via: "the drift step runs the script in --check mode and passes --only only for the recorded sections; the push trigger lists the script path"
      pattern: "scripts/github-settings.sh --check --repo"
    - from: "scripts/test-github-settings.sh"
      to: "scripts/github-settings.sh"
      via: "SCRIPT is the script next to the test, which run_script starts with env -i and the allowlist PATH"
      pattern: "SCRIPT_DIR/github-settings.sh"
    - from: "governance/governed-paths.txt"
      to: ".claude/settings.json"
      via: "checkClaudeAskRules demands exactly one Edit(/<entry>) ask rule per governed entry"
      pattern: "scripts/github-settings.sh"
    - from: "scripts/governance/test-check-pr.sh"
      to: "governance/governed-paths.txt"
      via: "the boundary cases prove that the renamed script is governed and its test is not"
      pattern: "boundary_case scripts/github-settings.sh governed"
    - from: "scripts/lint/shell-tests-and-isolation.sh"
      to: "scripts/test-github-settings.sh"
      via: "the step lists the tests with git ls-files over scripts/test-*.sh, so the renamed test joins the Lint job with no edit of scripts/lint.sh or a workflow"
      pattern: "scripts/test-\\*.sh"
---

<objective>
Give the GitHub settings script a name that covers what it does, and write its usage text and its section list once.
`scripts/apply-github-settings.sh` has three modes, but its name states one, and the drift workflow uses it as a
read-only checker (ADR-0029, question 4). Its usage text is written twice, in the header and in a heredoc, and its
section list three times in the script and once more in `.github/workflows/settings-drift.yml` (ADR-0029, question 2;
audit finding T-49). The author decided on 2026-12-20: rename the script and its test to `scripts/github-settings.sh` and
`scripts/test-github-settings.sh` with every caller, print the header as the usage text, keep one section array, and let
the workflow pass `--only` only when its variable is set.

Purpose: a maintainer finds the settings tool by what it does, reads one usage text, and adds or removes a section in
one place. The behaviour of the three modes does not change, and the script stays a governed path.
Output: the renamed script and test with the new usage and section list, the drift workflow without a section list, the
governed entry, ask rule and gate test under the new name, the repointed docs, ADR-0037, map, seed and todos, and the
completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md
@.claude/skills/verify-before-commit/SKILL.md

No CONTEXT.md exists for a quick task. The author decision of 2026-12-20 in the todo is locked. The planning decisions
below are the decisions of this plan, measured at HEAD b4303b58 of the branch `gsd/phase-4-github-settings-rename`. Every
expected checksum below was measured at planning on copies built from HEAD b4303b58 with the target text applied: the
script and test copies passed shellcheck, shfmt and the test (133 cases after Task 1, 147 after Task 2) under
/bin/bash 3.2, the workflow copy passed actionlint and zizmor, and the ADR copy passed Vale and typos. This item touches
no Kotlin, Axon or DCB code.
</context>

<!-- planner-discipline-allow: apply-github-settings -->
<!-- planner-discipline-allow: ruleset repository security -->
<!-- planner-discipline-allow: .planning/STATE.md -->

<planning_decisions>
1. **Rename with git.** `scripts/apply-github-settings.sh` is governed, its test is not. `git mv` renames both and keeps
   mode 100755; it runs as its own command, and the author approves it at the prompt (the description of this task).
   Every content edit of a governed file (the renamed script, `.github/workflows/settings-drift.yml`,
   `governance/governed-paths.txt`, `.claude/settings.json`, `scripts/governance/test-check-pr.sh`) uses the Edit tool,
   never a shell write, so the hooks of ADR-0015 can ask (Working Rules, Governed paths). When the author declines a
   prompt, stop and report; never work around it. The pull request needs the `governance-approved` label, which the
   orchestrator handles at the merge.
2. **Behaviour is unchanged.** Every GitHub read and write, every delta, warning and summary line, the run label and the
   exit codes 0, 1 and 2 of `--dry-run`, `--check` and `--apply` stay byte-identical: the 133 cases of the old test keep
   passing with only the help assertion renamed. Three things change on purpose: the usage text (now the header plus
   the `Sections:` line, block S1 and S3), the prefix of the error messages (`github-settings:`), and the tail of the
   unknown-section message (`(expected one of: ruleset repository security)`, read from the array).
3. **One usage text.** The header of the script becomes its usage text: `usage()` prints the lines after the SPDX line up
   to `set -euo pipefail` without the comment markers, with the same one-line idiom as `scripts/lint.sh` and
   `scripts/doctor.sh`, then the section names. The heredoc goes, the header gains the `# Usage:` line and the `-h,
   --help` option that `parse_args` already accepted, and the implementation note about reads and writes moves below
   `set -euo pipefail`, so the usage text shows only what a user needs. The idiom stays a line of the script and gets no
   shared helper here: the pending todo "Reduce scripts/doctor.sh to environment checks without internal copies" (audit
   T-44) already owns sharing `usage` between scripts, and a helper here would edit `scripts/lint.sh` and
   `scripts/doctor.sh`, hot governed files of other concerns. Task 3 adds one paragraph to that todo, so its shared
   `usage` covers the third user.
4. **One section list.** `readonly SECTIONS=(ruleset repository security)` holds the names in the order a run checks
   them. `add_only` validates against it, `sections_label` prints it when no `--only` is given, and `compute_deltas`
   runs `check_<section>` for each selected name in that order, which is the order of the three `if` lines it replaces.
   The header says "one of the section names that --help prints" instead of listing them. Two lines keep naming single
   sections, because they are per-section behaviour and not lists: `selected repository || selected security` (the two
   sections that read the repository document) and `selected ruleset` before `print_bypass_actors`.
5. **The workflow holds no section list.** It splits `SETTINGS_DRIFT_SECTIONS` with `read -ra` (no glob expansion), adds
   one `--only <name>` per word after `--check --repo <repository>`, and prints the existing notice only when it passes
   one. An empty or blank variable passes none, so the script checks every section with the same run label as before.
   The token check, the env-only values and the exit 2 on an unknown name stay. Its header comment names the script's
   `--help` instead of the list. Proof: a dry run of the step's `run:` body against a stub that records its arguments.
6. **The test.** Task 1 renames `APPLY` to `SCRIPT` and `run_apply` to `run_script`, because the old names state one
   mode, as the old script name did (ADR-0029, question 4). Task 2 brings the test to the isolation rule of the Build
   Rules of `.claude/CLAUDE.md` (the owner of that rule): the PATH of a case is the fake `gh` and a directory of links to
   the real tools that the script and the fake run (`bash env jq dirname sed diff tail grep cat`), not the caller's
   PATH. Task 2 adds 14 cases: the full usage text of `--help` (the synopsis, each mode and option, the exit codes, the
   `Sections:` line, no comment marker or shell line), the usage text on a usage error, the section list in the
   unknown-section message, and the run label of a default and of an `--only` run. The modes are covered by the
   existing cases: `--dry-run` (explicit and default), `--check` and `--apply`. A mutation run at planning, the Task 2
   test against the Task 1 script, failed 8 of the new cases.
7. **Governance.** `governance/governed-paths.txt` (the entry and the comment line that keeps the test outside the
   boundary), the ask rule in `.claude/settings.json` and the two boundary cases of `scripts/governance/test-check-pr.sh`
   take the new names in Task 1, together with the rename, so the writer is never ungoverned in a commit. The rest of
   both files stays, and the comment "the only writer of the repository settings and ruleset" still holds.
   `scripts/governance/test-check-pr.sh` is the test of the pull request gate, not a hook test, so it is outside the
   files of lane D5 (hook protocol).
8. **Current texts and history.** At HEAD, `git grep -l -F` for the old name outside the planning history finds 13
   files: the script and its test, `.claude/settings.json`, the workflow, `governance/governed-paths.txt`,
   `scripts/governance/test-check-pr.sh`, `docs/tooling.md` (4 lines), ADR-0037 (2 lines), `.planning/codebase/CONVENTIONS.md`
   (line 459), `.planning/codebase/STRUCTURE.md` (line 40), the breadcrumb of seed SEED-261128-fjg (line 52), the trim
   todo (line 38) and this task's own todo. A seed and a pending todo are acted on later, so they take the new name. The
   planning history keeps the old name: `.planning/phases/`, `.planning/quick/`, `.planning/quick-batches/`,
   `.planning/debug/`, `.planning/notes/`, `.planning/todos/completed/` (this todo included, once closed) and
   `.planning/STATE.md`, whose Pending Todos entry the orchestrator updates. No skill and no generated section of
   `.claude/CLAUDE.md` names the script: STRUCTURE.md is the source of no generated section, and CONVENTIONS.md line 459
   continues a bullet whose first line alone the generator copies, so `.claude/CLAUDE.md` does not change, which the
   `claude-md` step of the full lint proves. `.planning/codebase/INTEGRATIONS.md` names only the variable.
9. **ADR-0037 gets a dated note.** The date bullet of `docs/templates/adr.md` owns the rule that an update note under More
   Information and a new date go together. As quick task 261223-cbe did for a renamed script in ADR-0044, the front
   matter `date` becomes the local date of the commit (it is already 2026-12-23) and one note (block D) goes right after
   the note of quick task 261222-x36 and before the `- Revisit when` bullet. It says no decision changed and names the
   script and its test by their new names only.
10. **Line widths and formatters.** Every new line is at most 120 columns. The renames make lines shorter and keep their
    breaks; the files keep the count of older lines over 120 that they have at HEAD. shfmt (indent 2 from
    `.editorconfig`), Prettier (`proseWrap: preserve`) and the hook leave the target text as it is.
11. **No live GitHub change.** No command of this task runs the script against GitHub: the test runs it against the fake
    `gh`, and the dry run of the workflow runs a stub. The `change-outside-services` skill does not apply, and no
    repository variable or secret changes.
12. **Worktree and records.** Run each git command on its own, never in a loop, an `&&` chain or with a redirect
    (Working Rules of `.claude/CLAUDE.md`). `$T` is `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists;
    it is git-ignored, so in an executor worktree it is the same path under the main checkout, the parent directory of
    the output of `git rev-parse --path-format=absolute --git-common-dir`. Commit with plain `git add` and `git commit`,
    because the GSD commit helper drops a staged deletion (UP-0033), and the rename and the todo move both stage one. Do
    not edit `.planning/STATE.md`: the orchestrator updates it. Run no Prettier `--write` on `.planning/`.
13. **Bash.** Run the shell tests and each verify block with `/bin/bash` 3.2, the `bash` that is first on the local
    PATH, because the pending todo "Make the shell tests pass under Homebrew bash" records crashes of other tests under
    Homebrew bash 5.3.
14. **Checks.** Task 1: the renamed test, the gate test, the dry run of the workflow, the lint steps actionlint, zizmor
    and shellcheck, and checkClaudeAskRules. Task 2: the renamed test, the usage and section gates, the dry run in four
    scenarios, and the lint steps actionlint, zizmor, shellcheck and shell-tests-and-isolation. Task 3: the full
    `mise x -- scripts/lint.sh` and `checkClaudeAskRules checkAdrs checkToolingInventory spotlessCheck` with both
    architecture suites, which the verify-before-commit skill requires when `docs/adr/` changes. No Kotlin or Gradle
    file changes, so Qodana does not run.
15. **ADR-0029 review.** In Task 3 the executor asks the four questions of ADR-0029 Confirmation about the script, its
    test, the workflow and ADR-0037. Expected answers: one purpose each; the usage text and the section list are written
    once; the usage idiom is shared with `scripts/lint.sh` and `scripts/doctor.sh`, which the amended doctor todo (audit
    T-44) owns; every name states its purpose. A further "no" that this change causes is fixed here. Any other "no" goes
    into the SUMMARY with the artifact, the question, the evidence and the pending todo that covers it, if one does; it is
    not fixed here, and no todo is filed.
16. **Verify blocks fail closed.** Save each `<automated>` block to a file in a directory from `mktemp -d` and run it with
    `/bin/bash <file>` from the checkout root. Every gate is one line that ends with
    `|| { echo 'FAIL <gate>: <reason>'; rc=1; }`, so a failing gate names itself and the next gates still run, and the
    last line `test "$rc" = 0` gives the block its exit status after the line `Task N verify: rc=<rc>`. A git command
    stands alone on its line, as an assignment `var=$(git ...)`, and the next line checks its exit status as a string
    and names the gate, so a failed command never reads as an empty, passing result; `git grep` and the `grep -v` path
    filter exit 1 when nothing matches, which counts as success. The `mktemp -d` of a dry run is checked the same way.
    A partial run of a block, as in Task 3 step 4, keeps its first line `rc=0` and its last two lines. Task 3 measures the item's changes from the commit that
    last touched this PLAN.md, the plan commit that the executor starts from, so the gates do not depend on what the
    orchestrator commits later.
</planning_decisions>

<target_text>
Every block gives the exact lines after the edit. "Line N" is the line number at HEAD b4303b58. Indentation inside a
block is shown with four extra leading spaces.

S1. `scripts/github-settings.sh`, lines 1-21 (they replace old lines 1-19; the old lines 17-18 move below
`set -euo pipefail` unchanged):

    #!/usr/bin/env bash
    # SPDX-License-Identifier: MIT
    # Applies the declared GitHub repository settings and the `main` ruleset, or reports how the live
    # repository differs from them (D-15). The desired state lives in `.github/rulesets/main.json` and
    # `.github/repository-settings.json`; this script is the only tool that writes it to GitHub.
    #
    # Usage: github-settings.sh [--dry-run | --check | --apply] [--repo owner/name] [--only SECTION]...
    # Modes (exactly one; the default writes nothing):
    #   --dry-run   print every delta, exit 0 (default)
    #   --check     print every delta, exit 1 when there is any (read-only drift check)
    #   --apply     change only what differs, re-read, fail when a delta remains, print bypass actors
    # Options:
    #   --repo owner/name   target repository (default: $GITHUB_REPOSITORY, else the current checkout)
    #   --only SECTION      limit the comparison and the writes to SECTION, one of the section names that --help
    #                       prints; repeatable, default is every section
    #   -h, --help          print this text, then the section names
    # Exit codes: 0 success or no drift, 1 drift (--check) or failure, 2 usage error.
    set -euo pipefail

    # Reads use `gh api` GET calls piped to `jq`; every write sits in apply_changes, which only the
    # --apply mode reaches.

S2. `scripts/github-settings.sh`, right after the line `readonly SETTINGS_FILE=...` (old line 27): one blank line, then
these three lines (the existing blank line before `# jq helpers` stays):

    # The one list of sections, in the order in which a run checks them: --only accepts these names, the usage text and the
    # default run label print them, and compute_deltas runs check_<section> for each selected one.
    readonly SECTIONS=(ruleset repository security)

S3. `scripts/github-settings.sh`, the function `usage` (old lines 50-61) becomes:

    # Prints the header of this file, from the line after the SPDX line up to `set -euo pipefail`, as the usage text, then
    # the section names.
    usage() {
      sed -n '2,/^set -euo/p' "${BASH_SOURCE[0]}" | sed -e '$d' -e '1d' -e 's/^# \{0,1\}//'
      echo "Sections: ${SECTIONS[*]}"
    }

S4. `scripts/github-settings.sh`, the function `add_only` (old lines 78-83) becomes:

    add_only() {
      local section
      for section in "${SECTIONS[@]}"; do
        if [[ $1 == "$section" ]]; then
          ONLY="$ONLY $1"
          return 0
        fi
      done
      usage_error "unknown section for --only: $1 (expected one of: ${SECTIONS[*]})"
    }

S5. `scripts/github-settings.sh`, in `sections_label`, old line 129 becomes:

        echo "${SECTIONS[*]}"

S6. `scripts/github-settings.sh`, the function `compute_deltas` (old lines 296-310) becomes:

    compute_deltas() {
      local section
      DELTA_COUNT=0
      UNREADABLE_COUNT=0
      RULESET_ACTION=none
      RULESET_ID=''
      REPO_PATCH='{}'
      SA_PATCH='{}'
      TOGGLES=''
      if selected repository || selected security; then
        REPO_JSON=$(api_get "repos/$REPO")
      fi
      for section in "${SECTIONS[@]}"; do
        if selected "$section"; then "check_$section"; fi
      done
    }

T1. `scripts/test-github-settings.sh` (Task 2), the line `mkdir -p "$TMP/bin"` (old line 17) becomes the first line below,
and the rest goes after the blank line that follows it, so a blank line still precedes `# The fake serves`:

    mkdir -p "$TMP/bin" "$TMP/tools"

    # The real tools that the script and the fake run, linked into one directory, so the PATH of a case holds the fake `gh`
    # and these tools and nothing else (the allowlist of the Build Rules in .claude/CLAUDE.md).
    for tool in bash env jq dirname sed diff tail grep cat; do
      ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
    done

T2. `scripts/test-github-settings.sh` (Task 2), the four comment lines under `# run_script <fixture dir> args...` (old
lines 116-119) become:

    # The script starts in an environment built from nothing: `env -i` with the PATH (the fake gh first, then the linked
    # tools) and the fake's fixture directory and log is the whole environment, so neither a GITHUB_REPOSITORY nor a
    # GITHUB_ACTIONS of the caller reaches it and the output format does not depend on where the tests run. Set
    # RUN_IN_ACTIONS=true to run the script as GitHub Actions would.

T3. `scripts/test-github-settings.sh` (Task 2), in `run_script` the PATH assignment (old line 127) becomes:

        PATH="$TMP/bin:$TMP/tools" FAKE_GH_FIXTURES="$dir" FAKE_GH_LOG="$LOG" \

T4. `scripts/test-github-settings.sh` (Task 2), four insertions, each right after the existing line named first:
- after `assert_out "matching state, default mode" "0 delta\(s\); nothing written"`:

      assert_out "matching state, default mode" "sections: ruleset repository security$"

- after `assert_no_out "--apply --only repository" "ruleset main"`:

      assert_out "--apply --only repository" "sections: repository$"

- after `assert_out "unknown flag" "unknown argument: --frobnicate"`:

      assert_out "unknown flag" "^Usage: github-settings\.sh "
      assert_out "unknown flag" "^Sections: ruleset repository security$"

- after `assert_out "unknown --only value" "unknown section for --only: cluster"`:

      assert_out "unknown --only value" "expected one of: ruleset repository security\)$"

T5. `scripts/test-github-settings.sh` (Task 2), the line `assert_out "--help" "Usage: github-settings.sh"` (Task 1 state)
becomes these thirteen lines; `run_script "$FX" --help` and `assert_code "--help" 0` above it stay:

    assert_out "--help" "^Applies the declared GitHub repository settings"
    usage_line='^Usage: github-settings\.sh \[--dry-run \| --check \| --apply\] '
    usage_line+='\[--repo owner/name\] \[--only SECTION\]\.\.\.$'
    assert_out "--help" "$usage_line"
    assert_out "--help" "^  --dry-run "
    assert_out "--help" "^  --check "
    assert_out "--help" "^  --apply "
    assert_out "--help" "^  --repo owner/name "
    assert_out "--help" "^  --only SECTION "
    assert_out "--help" "^Exit codes: "
    assert_out "--help" "^Sections: ruleset repository security$"
    assert_no_out "--help" "^#|SPDX|set -euo"

W1. `.github/workflows/settings-drift.yml` (Task 2), old lines 8-11 become these five lines:

    # Until the author creates the `SETTINGS_READ_TOKEN` secret (approval gate, plan 01-14) the job
    # prints a notice and succeeds. The repository variable `SETTINGS_DRIFT_SECTIONS` records, as
    # space-separated section names, which sections the author has applied while those are only some of
    # the sections that `scripts/github-settings.sh --help` names. The job passes each recorded name as
    # an `--only` option; when the variable is unset it passes none, and the script checks every section.

W2. `.github/workflows/settings-drift.yml` (Task 2), old lines 54-66 (from `words=()` to the end of the file) become these
ten lines, indented by ten spaces in the file like the rest of the `run:` body; the blank line after the token check
(old line 53) stays and is the only blank line between the token check and `sections=()`:

    sections=()
    read -ra sections <<<"${DRIFT_SECTIONS}" || true
    only=()
    for section in "${sections[@]}"; do
      only+=(--only "${section}")
    done
    if [[ ${#only[@]} -gt 0 ]]; then
      echo "::notice::Settings drift check covers only the recorded sections: ${sections[*]}"
    fi
    scripts/github-settings.sh --check --repo "${GITHUB_REPOSITORY_NAME}" "${only[@]}"

D. `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md` (Task 3): the front matter line
`date: "2026-12-23"` becomes `date: "<commit day>"` (unchanged when run on 2026-12-23), and these three lines go right
after the line `  tests is named `shell-tests-and-isolation`, for both of its jobs.` and before `- Revisit when`, with
`<commit day>` the same local date:

    - Updated on <commit day> (quick task 261223-ksh): no decision changed. The script that applies the ruleset and reports
      its drift is named `scripts/github-settings.sh`, because it also checks and reports, not only applies, and its test
      is `scripts/test-github-settings.sh`.

E. `.planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md` (Task 3): after the
Problem paragraph that ends with `ADR-0029 audit T-44.` (line 30), one blank line and these two lines, so a blank line
still precedes `## Solution`:

    Since quick task 261223-ksh, `scripts/github-settings.sh` prints its header as its usage text with the same idiom
    (author decision of 2026-12-20), so the shared `usage` has three users.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate`): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over this
  plan, returned `detected: false`. The task renames and restructures an existing script and adds or removes no GitHub
  endpoint, so no `COVERAGE.md` is written.
- Assumption delta: `query assumption-delta scan 261223-ksh --json` returns `skipped: true, reason: phase_unresolved`,
  because a quick task has no ROADMAP section. The checkpoint does not fire, and no decision is recorded.
- Schema push gate: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so it is skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. It has
  no high threat.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "the drift check runs the settings script under its new, governed name": rename the script and its test, repoint the workflow, the governed entry, the ask rule and the gate test, prove the path and commit</name>
  <files>scripts/github-settings.sh, scripts/test-github-settings.sh, scripts/apply-github-settings.sh, scripts/test-apply-github-settings.sh, .github/workflows/settings-drift.yml, governance/governed-paths.txt, .claude/settings.json, scripts/governance/test-check-pr.sh</files>
  <read_first>
    - scripts/apply-github-settings.sh (whole; the name sits on lines 52, 64 and 70)
    - scripts/test-apply-github-settings.sh (lines 1-20, 115-130, 440-455 and 555-563)
    - .github/workflows/settings-drift.yml (whole)
    - governance/governed-paths.txt (lines 30-50 and 158-166)
    - .claude/settings.json (lines 35-45)
    - scripts/governance/test-check-pr.sh (lines 860-920)
    - scripts/lint/shell-tests-and-isolation.sh (lines 1-30: how the step finds and starts the tests)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the planning_decisions of this plan
  </read_first>
  <action>
1. Rename with git, each command on its own (planning decisions 1 and 12): `git mv scripts/apply-github-settings.sh
   scripts/github-settings.sh`, then `git mv scripts/test-apply-github-settings.sh scripts/test-github-settings.sh`.
2. In `scripts/github-settings.sh`, with the Edit tool and `replace_all`, replace `apply-github-settings` with
   `github-settings`: the usage line of the heredoc and the prefix of `usage_error` and `die` (three lines). Change
   nothing else; the heredoc goes in Task 2.
3. In `scripts/test-github-settings.sh`, with the Edit tool and `replace_all`, replace `apply-github-settings.sh` with
   `github-settings.sh` (the header line, the `SCRIPT=` line, the copy of the unknown-security-key case and the help
   assertion), then `APPLY` with `SCRIPT` (this also turns the saved copy into `REAL_SCRIPT`), then `run_apply` with
   `run_script` (planning decision 6). Change nothing else; every case keeps its arguments and assertions.
4. In `.github/workflows/settings-drift.yml`, with the Edit tool and `replace_all`, replace
   `scripts/apply-github-settings.sh` with `scripts/github-settings.sh`: the push trigger path and the command of the
   drift step. The section logic changes in Task 2.
5. With the Edit tool and `replace_all`, replace `apply-github-settings.sh` with `github-settings.sh` in
   `governance/governed-paths.txt` (the entry and the comment line that keeps the test outside the boundary),
   `.claude/settings.json` (the ask rule, at the same position) and `scripts/governance/test-check-pr.sh` (the two
   boundary cases), per planning decision 7. Nothing else changes in these files.
6. Run the verify block as planning decision 16 says. It reads the working tree and the index, so it passes before the
   commit. Fix every gate that prints `FAIL` at its root, with no suppression, baseline or skipped step, as section 5 of
   the verify-before-commit skill orders, until the last line is `Task 1 verify: rc=0`. Then stage the six paths of
   steps 2-5 with plain `git add` (`git mv` staged the renames; the edits of the pair need the second add) and commit with plain
   `git commit`: `refactor(quick-261223-ksh): rename the GitHub settings script to github-settings.sh`. The pre-commit
   hook runs on the staged files; when it reformats or rejects a file, fix the file, run the verify block again and
   commit again, never bypassing the hook.
  </action>
  <verify>
    <automated>rc=0
{ test ! -e scripts/apply-github-settings.sh && test ! -e scripts/test-apply-github-settings.sh; } || { echo 'FAIL old files: an old file still exists'; rc=1; }
{ test -x scripts/github-settings.sh && test -x scripts/test-github-settings.sh; } || { echo 'FAIL mode: a renamed file is missing or not executable'; rc=1; }
tracked=$(git ls-files -s -- scripts)
g=$?; test "$g" = 0 || { echo "FAIL tracked: git ls-files exited $g"; rc=1; }
test "$(awk '$4 ~ /^scripts\/(test-)?github-settings\.sh$/ { printf "%s ", $1 }' <<<"$tracked")" = '100755 100755 ' || { echo 'FAIL tracked: the two renamed files are not both in the index with mode 100755'; rc=1; }
test "$(grep -c -F 'apply-github-settings' <<<"$tracked")" = 0 || { echo 'FAIL tracked: an old name is still in the index'; rc=1; }
test "$(cksum < scripts/github-settings.sh)" = '1233726780 13492' || { echo 'FAIL script cksum: the script differs from HEAD with its name replaced (step 2)'; rc=1; }
test "$(cksum < scripts/test-github-settings.sh)" = '576366832 24370' || { echo 'FAIL test cksum: the test differs from HEAD with the renames of step 3'; rc=1; }
test "$(cksum < .github/workflows/settings-drift.yml)" = '1255353565 2582' || { echo 'FAIL workflow cksum: a change beyond the two paths of step 4'; rc=1; }
test "$(cksum < governance/governed-paths.txt)" = '885283950 20200' || { echo 'FAIL governed-paths cksum: a change beyond the two names of step 5'; rc=1; }
test "$(cksum < .claude/settings.json)" = '391048510 6183' || { echo 'FAIL settings.json cksum: a change beyond the ask rule of step 5'; rc=1; }
test "$(cksum < scripts/governance/test-check-pr.sh)" = '4164285562 45095' || { echo 'FAIL test-check-pr cksum: a change beyond the two boundary cases of step 5'; rc=1; }
out=$(/bin/bash scripts/test-github-settings.sh 2>&1); t=$?; last=$(tail -n 1 <<<"$out"); { test "$t" = 0 && test "$last" = '133 passed, 0 failed'; } || { printf 'FAIL renamed test: exit %s, last line [%s]\n' "$t" "$last"; rc=1; }
out=$(/bin/bash scripts/governance/test-check-pr.sh 2>&1); t=$?; last=$(tail -n 1 <<<"$out"); { test "$t" = 0 && test "$last" = '165 passed, 0 failed'; } || { printf 'FAIL gate test: exit %s, last line [%s]\n' "$t" "$last"; rc=1; }
{ grep -q -x -F 'ok   - boundary: scripts/github-settings.sh is governed and needs the label' <<<"$out" && grep -q -x -F 'ok   - boundary: scripts/test-github-settings.sh is ungoverned and passes without the label' <<<"$out"; } || { echo 'FAIL gate boundary: the renamed script is not governed or its test is governed'; rc=1; }
d=$(mktemp -d)
g=$?; { test "$g" = 0 && test -d "$d"; } || { echo "FAIL dry run: mktemp -d exited $g"; rc=1; }
mkdir "$d/scripts"; printf '%s\n' '#!/bin/bash' 'printf "%s\n" "$*" >"$CALL_LOG"' >"$d/scripts/github-settings.sh"; chmod +x "$d/scripts/github-settings.sh"
awk 'f { sub(/^          /, ""); print } /^        run: \|$/ { f = 1 }' .github/workflows/settings-drift.yml >"$d/run.sh"
(cd "$d" && env -i PATH=/usr/bin:/bin GH_TOKEN=t GITHUB_REPOSITORY_NAME=owner/repo DRIFT_SECTIONS= CALL_LOG="$d/unset" /bin/bash -e run.sh) >"$d/unset.out" 2>&1; test "$(cat "$d/unset" 2>/dev/null)" = '--check --repo owner/repo --only ruleset --only repository --only security' || { printf 'FAIL dry run: the drift step did not call the renamed script with the arguments of HEAD: [%s]\n' "$(cat "$d/unset" 2>/dev/null)"; rc=1; }
rm -rf "$d"
mise x -- scripts/lint.sh actionlint zizmor shellcheck || { echo 'FAIL lint steps actionlint, zizmor, shellcheck'; rc=1; }
mise x -- ./gradlew checkClaudeAskRules --console=plain || { echo 'FAIL checkClaudeAskRules'; rc=1; }
echo "Task 1 verify: rc=$rc"
test "$rc" = 0</automated>
    <!-- old files present: [HEAD=2 EXPECT==0 @b4303b58] -->
    <!-- index entries under the new names with mode 100755: [HEAD=0 EXPECT==2 @b4303b58] -->
    <!-- index entries under the old names in scripts/: [HEAD=2 EXPECT==0 @b4303b58] -->
    <!-- script equal to cksum '1233726780 13492', HEAD with the name replaced (HEAD is '1201607848 13510' under the old path): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- test equal to cksum '576366832 24370', HEAD with the three renames (HEAD is '1843525195 24348' under the old path): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- workflow, governed-paths, settings.json and test-check-pr equal to HEAD with only the name replaced (HEAD '2635277412 2594', '4223791256 20212', '3289283429 6189', '2686024104 45107'): [HEAD=0 EXPECT==4 @b4303b58] -->
    <!-- renamed test cases passed (the old test passes 133 at HEAD; the new path is absent there): [HEAD=0 EXPECT==133 @b4303b58] -->
    <!-- gate test cases passed: [HEAD=165 EXPECT==165 @b4303b58 GUARD MUTATION: the governed entry renamed without the boundary cases fails 1] -->
    <!-- gate boundary ok lines for the new names: [HEAD=0 EXPECT==2 @b4303b58] -->
    <!-- dry run of the drift step: a call of scripts/github-settings.sh with the arguments of HEAD: [HEAD=0 EXPECT==1 @b4303b58] -->
    <!-- non-zero exit statuses of git ls-files and mktemp -d: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: a failing git first on PATH fails the tracked gate] -->
  </verify>
  <done>The script and its test exist only under their new names, as git renames with mode 100755, and differ from HEAD
  only in their names. The workflow triggers on and runs `scripts/github-settings.sh`; the governed entry, the ask rule
  and the gate test name it, and the gate test proves it governed and its test ungoverned. The renamed test passes 133
  cases, the gate test 165, the listed lint steps and checkClaudeAskRules pass, and the change is committed.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Write the usage text and the section list once: the header is the usage, one SECTIONS array drives the script, and the workflow passes --only only for recorded sections</name>
  <files>scripts/github-settings.sh, scripts/test-github-settings.sh, .github/workflows/settings-drift.yml</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - scripts/github-settings.sh (whole)
    - scripts/test-github-settings.sh (lines 1-30, 115-135, 225-235, 280-300 and 530-563)
    - .github/workflows/settings-drift.yml (whole)
    - scripts/lint.sh (lines 1-30 and 58-60: the header layout and the usage idiom that this script follows)
    - the planning_decisions and target_text blocks S1-S6, T1-T5, W1 and W2 of this plan
  </read_first>
  <behavior>
    - `--help` prints the header lines after the SPDX line up to `set -euo pipefail` without comment markers, then `Sections: ruleset repository security`, and exits 0
    - a usage error (an unknown flag) prints `github-settings: <reason>` and then the same usage text to standard error and exits 2
    - `--only cluster` exits 2 with `unknown section for --only: cluster (expected one of: ruleset repository security)`
    - a run without `--only` labels its sections `ruleset repository security`; `--only repository` labels them `repository`
    - every case of the Task 1 test still passes: reads, writes, outputs and exit codes of `--dry-run`, `--check` and `--apply` are unchanged
    - the drift step passes no `--only` for an empty or blank variable, one `--only` per recorded name otherwise, and calls nothing without the token
  </behavior>
  <action>
1. Test first. In `scripts/test-github-settings.sh`, with the Edit tool, apply blocks T4 and T5 of target_text (the new
   usage and label cases, planning decision 6). Run `/bin/bash scripts/test-github-settings.sh`; the new usage and
   section-list cases must fail against the Task 1 script (at planning, 8 of them failed). Then apply blocks T1, T2 and
   T3 (the allowlist PATH of the Build Rules) and run the test again: the old cases still pass under the restricted PATH.
2. In `scripts/github-settings.sh`, with the Edit tool, apply blocks S1-S6 of target_text: the header that is the usage
   text (planning decision 3), the `SECTIONS` array, `usage`, `add_only`, the `sections_label` line and
   `compute_deltas` (planning decision 4). Remove the usage heredoc with its `cat` line; no other line of the script
   changes. Run the test again until its last line is `147 passed, 0 failed`.
3. In `.github/workflows/settings-drift.yml`, with the Edit tool, apply blocks W1 and W2 of target_text (planning
   decision 5). The `env:` block, the token check with its notice and everything above the step stay.
4. Run the verify block as planning decision 16 says, and fix every `FAIL` at its root until the last line is
   `Task 2 verify: rc=0`. Then stage the three paths with plain `git add` and commit with plain `git commit`:
   `refactor(quick-261223-ksh): write the usage and the section list of github-settings.sh once`. The pre-commit hook
   runs as in Task 1.
  </action>
  <verify>
    <automated>rc=0
test "$(cksum < scripts/github-settings.sh)" = '2440932407 13624' || { echo 'FAIL script cksum: the script differs from blocks S1-S6'; rc=1; }
test "$(cksum < scripts/test-github-settings.sh)" = '1622061773 25620' || { echo 'FAIL test cksum: the test differs from blocks T1-T5'; rc=1; }
test "$(cksum < .github/workflows/settings-drift.yml)" = '3808475409 2651' || { echo 'FAIL workflow cksum: the workflow differs from blocks W1 and W2'; rc=1; }
out=$(/bin/bash scripts/test-github-settings.sh 2>&1); t=$?; last=$(tail -n 1 <<<"$out"); { test "$t" = 0 && test "$last" = '147 passed, 0 failed'; } || { printf 'FAIL renamed test: exit %s, last line [%s]\n' "$t" "$last"; rc=1; }
help=$(/bin/bash scripts/github-settings.sh --help); t=$?; { test "$t" = 0 && test "$(printf '%s\n' "$help" | cksum)" = '268039504 1120'; } || { printf 'FAIL help text: exit %s, or the text differs from the header of block S1 plus the Sections line\n' "$t"; rc=1; }
err=$(/bin/bash scripts/github-settings.sh --frobnicate 2>&1 >/dev/null); t=$?; { test "$t" = 2 && test "$(printf '%s\n' "$err" | sed 1d | cksum)" = '268039504 1120'; } || { printf 'FAIL usage error: exit %s, or its usage text differs from --help\n' "$t"; rc=1; }
header=$(sed -n '3,/^set -euo/p' scripts/github-settings.sh | sed -e '$d' -e 's/^# \{0,1\}//'); test "$header" = "$(printf '%s\n' "$help" | sed '$d')" || { echo 'FAIL one usage: the usage text is not the header of the file'; rc=1; }
test "$(grep -E 'ruleset.{1,5}repository.{1,5}security' scripts/github-settings.sh)" = 'readonly SECTIONS=(ruleset repository security)' || { echo 'FAIL one section list: the SECTIONS array is not the only line of the script that lists the sections'; rc=1; }
test "$(grep -c -E 'ruleset.{1,5}repository.{1,5}security' .github/workflows/settings-drift.yml)" = 0 || { echo 'FAIL workflow section list: the workflow still lists the sections'; rc=1; }
d=$(mktemp -d)
g=$?; { test "$g" = 0 && test -d "$d"; } || { echo "FAIL dry run: mktemp -d exited $g"; rc=1; }
mkdir "$d/scripts"; printf '%s\n' '#!/bin/bash' 'printf "%s\n" "$*" >"$CALL_LOG"' >"$d/scripts/github-settings.sh"; chmod +x "$d/scripts/github-settings.sh"
awk 'f { sub(/^          /, ""); print } /^        run: \|$/ { f = 1 }' .github/workflows/settings-drift.yml >"$d/run.sh"
(cd "$d" && env -i PATH=/usr/bin:/bin GH_TOKEN=t GITHUB_REPOSITORY_NAME=owner/repo DRIFT_SECTIONS= CALL_LOG="$d/unset" /bin/bash -e run.sh) >"$d/unset.out" 2>&1; { test "$(cat "$d/unset" 2>/dev/null)" = '--check --repo owner/repo' && test ! -s "$d/unset.out"; } || { printf 'FAIL dry run, variable unset: [%s]\n' "$(cat "$d/unset" 2>/dev/null)"; rc=1; }
(cd "$d" && env -i PATH=/usr/bin:/bin GH_TOKEN=t GITHUB_REPOSITORY_NAME=owner/repo DRIFT_SECTIONS='  ' CALL_LOG="$d/blank" /bin/bash -e run.sh) >"$d/blank.out" 2>&1; test "$(cat "$d/blank" 2>/dev/null)" = '--check --repo owner/repo' || { printf 'FAIL dry run, variable blank: [%s]\n' "$(cat "$d/blank" 2>/dev/null)"; rc=1; }
(cd "$d" && env -i PATH=/usr/bin:/bin GH_TOKEN=t GITHUB_REPOSITORY_NAME=owner/repo DRIFT_SECTIONS='ruleset security' CALL_LOG="$d/set" /bin/bash -e run.sh) >"$d/set.out" 2>&1; { test "$(cat "$d/set" 2>/dev/null)" = '--check --repo owner/repo --only ruleset --only security' && grep -q -x -F '::notice::Settings drift check covers only the recorded sections: ruleset security' "$d/set.out"; } || { printf 'FAIL dry run, variable set: [%s]\n' "$(cat "$d/set" 2>/dev/null)"; rc=1; }
(cd "$d" && env -i PATH=/usr/bin:/bin GH_TOKEN= GITHUB_REPOSITORY_NAME=owner/repo DRIFT_SECTIONS= CALL_LOG="$d/none" /bin/bash -e run.sh) >"$d/none.out" 2>&1; { test ! -e "$d/none" && grep -q -F '::notice::Settings drift check skipped' "$d/none.out"; } || { echo 'FAIL dry run, no token: the step called the script or printed no notice'; rc=1; }
rm -rf "$d"
mise x -- scripts/lint.sh actionlint zizmor shellcheck shell-tests-and-isolation || { echo 'FAIL lint steps actionlint, zizmor, shellcheck, shell-tests-and-isolation'; rc=1; }
echo "Task 2 verify: rc=$rc"
test "$rc" = 0</automated>
    <!-- script equal to cksum '2440932407 13624' (Task 1 state '1233726780 13492'): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- test equal to cksum '1622061773 25620' (Task 1 state '576366832 24370'): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- workflow equal to cksum '3808475409 2651' (HEAD '2635277412 2594'): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- test cases passed: [HEAD=133 EXPECT==147 @b4303b58 GUARD MUTATION: the Task 2 test against the Task 1 script gives 139 passed, 8 failed] -->
    <!-- help text equal to cksum '268039504 1120': [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- usage text on a usage error equal to the help text: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- usage text equal to the header of the file: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- script lines that list the three sections, which must be the SECTIONS array line alone (header line 13, heredoc line 53, add_only lines 80-81, sections_label line 129 at HEAD): [HEAD=5 EXPECT==1 @b4303b58] -->
    <!-- workflow lines that list the three sections (comment line 11, array line 57 at HEAD): [HEAD=2 EXPECT==0 @b4303b58] -->
    <!-- dry runs whose call matches the expected arguments, unset, blank and set, plus the no-token run without a call: [HEAD=1 EXPECT==4 @b4303b58 GUARD MUTATION: the HEAD body passes three --only when unset, which fails the unset and blank gates] -->
    <!-- non-zero exit status of mktemp -d: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: a failing mktemp first on PATH fails the dry run gate] -->
  </verify>
  <done>`--help` prints the header of the file and the section names, and a usage error prints the same text; the script
  holds one usage text and one section list, the `SECTIONS` array, which validation, the default run label and the
  check dispatch read. The workflow passes `--only` only for recorded sections. The test passes 147 cases under a
  cleared environment with an allowlist PATH, the lint steps pass, and the change is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Repoint the docs, ADR-0037, the map, the seed and the todos, prove that no current file names the old script, close the todo and run the full gates</name>
  <files>docs/tooling.md, docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STRUCTURE.md, .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md, .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md, .planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md, .planning/todos/completed/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md, .planning/todos/pending/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md</files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - docs/tooling.md (lines 974-992)
    - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md (front matter, lines 74-77, 100-108 and More Information)
    - .planning/codebase/CONVENTIONS.md (lines 455-460), .planning/codebase/STRUCTURE.md (lines 38-42)
    - .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md (lines 48-56)
    - .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md (lines 30-42)
    - .planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md (lines 22-40)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation
    - .planning/todos/completed/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md, section Outcome (the form)
    - the planning_decisions and target_text blocks D and E of this plan
  </read_first>
  <action>
1. With the Edit tool and `replace_all`, replace `apply-github-settings.sh` with `github-settings.sh` in
   `docs/tooling.md` (four lines), `.planning/codebase/CONVENTIONS.md` (line 459), `.planning/codebase/STRUCTURE.md`
   (line 40), the seed breadcrumb (line 52) and the trim todo (line 38). The two test citations become
   `scripts/test-github-settings.sh` by the same replacement. Keep every line break (planning decisions 8 and 10).
2. With the Edit tool, change ADR-0037: the same `replace_all` turns lines 76 and 102 into the new names, then apply
   block D of target_text (the front matter date and the dated note, planning decision 9). Change nothing else.
3. With the Edit tool, add the paragraph of block E to the doctor todo (planning decision 3). Change nothing else.
4. Run a partial verify block as one bash file (planning decision 16): the first line `rc=0`, the nine checksum,
   ADR-0037 and width gates up to the line that checks the lines over 120 columns, and the last two lines
   `echo "Task 3 verify: rc=$rc"` and `test "$rc" = 0`, so the file exits non-zero when any of the nine gates fails. Fix
   every `FAIL` at its root; the later gates need the commits of steps 4 and 5, and the full lint and the Gradle checks
   run once, in step 6. Stage the seven files with
   plain `git add` and commit with plain `git commit`:
   `docs(quick-261223-ksh): cite github-settings.sh in the docs, ADR-0037, the map, the seed and the todos`.
5. Close the todo through GSD. Resolve `$T` as planning decision 12 says, then run
   `node "$T" todo complete 2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says: done in quick
   task 261223-ksh (with its date) on the branch `gsd/phase-4-github-settings-rename`; the script and its shell test
   are `scripts/github-settings.sh` and `scripts/test-github-settings.sh`; the script prints its header as its usage
   text, followed by the section names, and keeps the sections in one array, with the behaviour of its three modes
   unchanged; the Settings drift workflow holds no section list and passes `--only` only when `SETTINGS_DRIFT_SECTIONS`
   is set; the ask rule, the governed entry, the gate test, `docs/tooling.md`, ADR-0037 (with a dated note), the
   codebase map, the seed breadcrumb and the pending todos cite the new name; and the plan and summary directory
   `.planning/quick/261223-ksh-rename-apply-github-settings-sh-to-githu/` in a code span. Do not edit
   `.planning/STATE.md`. Stage the removed pending file and the new completed file with plain `git add` on the two
   paths, each git command on its own (UP-0033), and commit with plain `git commit`:
   `docs(quick-261223-ksh): close the todo on the name of github-settings.sh`.
6. Run the whole verify block again. Its last line must be `Task 3 verify: rc=0`. When the `claude-md` step of the full
   lint reports a stale generated section, regenerate with `node "$T" generate-claude-md`, commit `.claude/CLAUDE.md`
   with a `docs(quick-261223-ksh):` subject and record it in the SUMMARY (planning decision 8 expects no change). Fix
   each other `FAIL` at its root, with no suppression, baseline or skipped step, commit each fix with a
   `docs(quick-261223-ksh):` or `fix(quick-261223-ksh):` subject, and run the block again. Qodana does not run, because
   no Kotlin or Gradle file changed.
7. ADR-0029 review (planning decision 15): ask the four questions about the script, its test, the workflow and
   ADR-0037, and record every answer for the SUMMARY.
8. In the SUMMARY, name the measured gate values, the item's changed paths as the verify block printed them, and the
   ADR-0029 answers.
  </action>
  <verify>
    <automated>rc=0
test "$(cksum < docs/tooling.md)" = '225181667 123490' || { echo 'FAIL tooling.md: a change beyond the four names of step 1'; rc=1; }
test "$(cksum < .planning/codebase/CONVENTIONS.md)" = '3812295497 38745' || { echo 'FAIL CONVENTIONS.md: a change beyond the name of step 1'; rc=1; }
test "$(cksum < .planning/codebase/STRUCTURE.md)" = '651789485 24080' || { echo 'FAIL STRUCTURE.md: a change beyond the name of step 1'; rc=1; }
test "$(cksum < .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md)" = '3137826319 2871' || { echo 'FAIL seed: a change beyond the name of step 1'; rc=1; }
test "$(cksum < .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md)" = '2550706814 3145' || { echo 'FAIL trim todo: a change beyond the name of step 1'; rc=1; }
test "$(cksum < .planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md)" = '3988250993 2130' || { echo 'FAIL doctor todo: the todo differs from HEAD plus block E'; rc=1; }
A=docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md; D=$(sed -n 's/^date: "\([0-9-]*\)"$/\1/p' "$A"); { test -n "$D" && grep -q -F -- "- Updated on $D (quick task 261223-ksh): no decision changed." "$A"; } || { printf 'FAIL ADR-0037 date and note: front matter date [%s] without one note of that date\n' "$D"; rc=1; }
test "$(sed -E 's/^- Updated on [0-9]{4}-[0-9]{2}-[0-9]{2} \(quick task 261223-ksh\)/- Updated on DAY (quick task 261223-ksh)/; s/^date: "[0-9]{4}-[0-9]{2}-[0-9]{2}"$/date: DAY/' "$A" | cksum)" = '4015066891 8600' || { echo 'FAIL ADR-0037 cksum: the ADR differs from HEAD with the names of step 2 and block D'; rc=1; }
test "$(awk 'length > 120 { print NR }' "$A" | tr '\n' ' ')" = '6 7 66 103 ' || { echo 'FAIL ADR-0037 width: a line other than the older lines 6, 7, 66 and 103 is over 120 columns'; rc=1; }
TODO=2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md; C=.planning/todos/completed/$TODO; { test -f "$C" && test ! -e ".planning/todos/pending/$TODO" && test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -c -F '261223-ksh')" -ge 1; } || { echo 'FAIL todo: not moved to completed with an Outcome that names 261223-ksh'; rc=1; }
hits=$(git grep -l -F 'apply-github-settings' -- . ':!.planning/phases' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/debug' ':!.planning/notes' ':!.planning/todos/completed' ':!.planning/STATE.md')
g=$?; { test "$g" = 0 || test "$g" = 1; } || { echo "FAIL current files: git grep exited $g"; rc=1; }
test -z "$hits" || { printf 'FAIL current files: these still name the old script:\n%s\n' "$hits"; rc=1; }
plan_commit=$(git log -1 --format=%H -- .planning/quick/261223-ksh-rename-apply-github-settings-sh-to-githu/261223-ksh-PLAN.md)
g=$?; { test "$g" = 0 && test -n "$plan_commit"; } || { echo "FAIL plan commit: git log exited $g, or this PLAN.md is not committed, so the item changes cannot be measured"; rc=1; }
changed=$(git diff --name-status -M "$plan_commit" HEAD)
g=$?; test "$g" = 0 || { echo "FAIL item paths: git diff exited $g, so the STATE.md and item paths gates have no input"; rc=1; }
printf 'paths changed since the plan commit:\n%s\n' "$changed"
test "$(grep -c -F '.planning/STATE.md' <<<"$changed")" = 0 || { echo 'FAIL STATE.md: the item touches it, and the orchestrator owns it'; rc=1; }
bad=$(awk -F '\t' 'NF > 1 { for (i = 2; i <= NF; i++) print $i }' <<<"$changed" | grep -v -E '^(scripts/(test-)?(apply-)?github-settings\.sh|\.github/workflows/settings-drift\.yml|governance/governed-paths\.txt|\.claude/(settings\.json|CLAUDE\.md)|scripts/governance/test-check-pr\.sh|docs/tooling\.md|docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval\.md|\.planning/codebase/(CONVENTIONS|STRUCTURE)\.md|\.planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points\.md|\.planning/todos/pending/2026-12-20-(trim-docs-tooling-md-to-tool-reference-and-person-how-tos|reduce-scripts-doctor-sh-to-environment-checks-without-inter)\.md|\.planning/todos/(pending|completed)/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o\.md|\.planning/quick/261223-ksh-[^/]+/.+)$')
g=$?; { test "$g" = 0 || test "$g" = 1; } || { echo "FAIL item paths: the path filter exited $g"; rc=1; }
test -z "$bad" || { printf 'FAIL item paths: the item touches paths outside the plan:\n%s\n' "$bad"; rc=1; }
dirty=$(git status --porcelain -- scripts docs .github governance .claude/settings.json .claude/CLAUDE.md .planning/codebase .planning/seeds .planning/todos .planning/STATE.md)
g=$?; test "$g" = 0 || { echo "FAIL uncommitted: git status exited $g"; rc=1; }
test -z "$dirty" || { printf 'FAIL uncommitted: these changes are not committed:\n%s\n' "$dirty"; rc=1; }
mise x -- scripts/lint.sh || { echo 'FAIL full lint'; rc=1; }
mise x -- ./gradlew checkClaudeAskRules checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain || { echo 'FAIL Gradle checks'; rc=1; }
echo "Task 3 verify: rc=$rc"
test "$rc" = 0</automated>
    <!-- tooling.md, CONVENTIONS.md, STRUCTURE.md, the seed and the trim todo equal to HEAD with only the name replaced (HEAD '2924755311 123514', '3519629227 38751', '1022788782 24086', '534328205 2877', '2773324924 3151'): [HEAD=0 EXPECT==5 @b4303b58] -->
    <!-- doctor todo equal to cksum '3988250993 2130' (HEAD '326814788 1943'): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- ADR-0037 notes of 261223-ksh dated like the front matter: [HEAD=0 EXPECT==1 @b4303b58] -->
    <!-- ADR-0037 with both dates normalised equal to cksum '4015066891 8600' (HEAD normalised '3306781005 8343'): [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- ADR-0037 lines over 120 columns (front matter lines 6-7, a URL on line 66 and line 103, all older): [HEAD=4 EXPECT==4 @b4303b58 GUARD MUTATION: the note of block D on two lines gives 5] -->
    <!-- completed todo with an Outcome that names 261223-ksh: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- current files that name the old script (the 13 files of planning decision 8): [HEAD=13 EXPECT==0 @b4303b58] -->
    <!-- STATE.md among the paths changed since the plan commit: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: an executor commit that touches STATE.md] -->
    <!-- paths outside files_modified, files_deleted, .claude/CLAUDE.md and the quick directory changed since the plan commit: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: an item commit that touches another path] -->
    <!-- uncommitted changes in the item's areas: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: an edit left out of the commits] -->
    <!-- failed exit statuses of git grep (above 1), git log, git diff, the path filter (above 1) and git status: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: a failing git first on PATH fails the current files, plan commit, item paths and uncommitted gates] -->
  </verify>
  <done>`docs/tooling.md`, ADR-0037, the map, the seed breadcrumb and the trim todo cite `scripts/github-settings.sh` and
  `scripts/test-github-settings.sh`, ADR-0037 carries the commit day and its dated note, and the doctor todo names the
  third user of the usage idiom. No current tracked file names the old script, only the planning history does. The todo
  is completed with an Outcome, STATE.md is untouched, the full lint and the Gradle checks pass on the committed tree,
  and the ADR-0029 answers are recorded for the SUMMARY.</done>
</task>

</tasks>

<source_audit>
| Source item (the task description, its todo and the author decision of 2026-12-20) | Plan coverage |
|---|---|
| The script and its test become `scripts/github-settings.sh` and `scripts/test-github-settings.sh` by `git mv` of governed files, with the author's approval at the prompt | Task 1 steps 1-3; planning decision 1; Task 1 gates (old files, mode, index, cksums, 133/0) |
| The script prints its header as the usage text, so the usage is written once | Task 2 step 2, blocks S1 and S3; planning decision 3; gates help text, usage error, one usage |
| The section list is one array in the script | Task 2 step 2, blocks S2, S4, S5, S6; planning decision 4; gates one section list and section array |
| settings-drift.yml holds no section list and passes `--only` only when its variable is set | Task 1 step 4, Task 2 step 3, blocks W1 and W2; planning decision 5; the dry runs and the workflow section gate |
| Every current citation names the new script: `.claude/settings.json` ask rules, `governance/governed-paths.txt`, `docs/tooling.md`, ADR-0037, the codebase map, CLAUDE.md if a generated section cites it, skills, pending todos | Task 1 step 5; Task 3 steps 1-3; planning decision 8 (no skill and no generated section cites it; the `claude-md` step proves it); the current-files gate |
| Every caller: the drift workflow and the PR gate test | Task 1 steps 4 and 5; the gate test and the dry run |
| Behaviour of all three modes is unchanged | Planning decision 2; the 133 cases of the old test in the 147 of Task 2; the dry run of Task 1 with the arguments of HEAD |
| The todo is closed with an Outcome | Task 3 step 5; the todo gate |
| Proof: the renamed shell test under `env -i` passes and covers the usage text and every mode | Task 2 (147/0, blocks T1-T5, the `shell-tests-and-isolation` step); planning decision 6 |
| Proof: a dry run of the drift workflow's command with and without the `--only` variable | Task 1 and Task 2 dry-run gates |
| Proof: actionlint and zizmor on settings-drift.yml | Task 1 and Task 2 lint steps; the full lint of Task 3 |
| Proof: `mise x -- scripts/lint.sh` passes all steps | Task 3 verify |
| Proof: checkClaudeAskRules and checkAdrs pass | Task 1 (checkClaudeAskRules) and Task 3 (both) |
| Lane constraint: no edit of `scripts/governance/hook-common.sh`, the governance hooks or `.planning/STATE.md` | Planning decisions 7 and 12; files_modified; the STATE.md and item paths gates |
| Lane constraint: anchor links in planning text go in code spans | The plan quotes no anchor link |
| Project skill verify-before-commit | Planning decision 14 and the verify blocks; Qodana does not apply |
| Project skill change-outside-services: no live GitHub setting changes | Planning decision 11 |
| ADR-0029 review of every artifact | Planning decision 15; Task 3 step 7 |
| REQ GH-06, GH-07 | The script declares and checks the ruleset (GH-06) and the repository merge settings (GH-07); the requirement texts do not change |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to the settings writer | A change to the only writer of the repository settings and ruleset must need the `governance-approved` label; a rename that drops the governed entry would let an unlabelled change through |
| repository variable to the drift step | `SETTINGS_DRIFT_SECTIONS` reaches the shell through `env:` and becomes arguments of the script |
| the shell test to the script | The test starts the script in a cleared environment; an inherited variable such as `GITHUB_ACTIONS` would change its output |
| live citers to the script | The docs, ADR-0037, the map, the seed and the todos name the script; a stale one sends a person or an agent to a missing file |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. No threat here is high.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-ksh-01 | Elevation of privilege | the renamed settings writer outside the governed paths | medium | mitigate | Task 1 renames the entry, the ask rule and the boundary cases in the same commit as the file; the gate test proves `scripts/github-settings.sh` governed and its test ungoverned; checkClaudeAskRules passes |
| T-261223-ksh-02 | Tampering | a value of `SETTINGS_DRIFT_SECTIONS` reaching the shell | low | mitigate | The value stays in `env:`; `read -ra` splits it without glob expansion and each word is one quoted argument; an unknown name makes the script exit 2 (the case `unknown --only value`); the dry runs prove the arguments |
| T-261223-ksh-03 | Tampering | the reads, writes or outputs of the three modes changed by the refactoring | medium | mitigate | The 133 cases of the old test pass inside the 147; the cksum gates allow only the lines of the target text; the dry run of Task 1 shows the arguments of HEAD |
| T-261223-ksh-04 | Elevation of privilege | the test starting the script with an inherited environment | low | mitigate | `env -i` with a PATH of the fake and linked tools only (Build Rules); the `shell-tests-and-isolation` step runs the test with the runner decoys |
| T-261223-ksh-05 | Tampering | a live GitHub setting changed by the task | low | mitigate | Planning decision 11: no command runs the script against GitHub; the test uses the fake `gh` and the dry run a stub; no variable or secret changes |
| T-261223-ksh-06 | Repudiation | the rename of a cited script in an ADR without a record | low | mitigate | ADR-0037 gets the commit day and a dated note that says no decision changed |
| T-261223-ksh-07 | Tampering | `.planning/STATE.md` edited by the task while the orchestrator owns it | low | mitigate | Planning decision 12; the Task 3 gates `STATE.md` and `uncommitted` |
| T-261223-ksh-08 | Information disclosure | text printed by the gates | low | accept | Only public tracked text, checksums, test names and fixture output are printed; no token is read |
| T-261223-ksh-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- All three verify blocks fail closed (planning decision 16): each gate prints `FAIL <gate>: <reason>` when it fails, and
  the block ends with `Task N verify: rc=<rc>` and the exit status of `test "$rc" = 0`.
- Task 1 verify: the renamed files with mode 100755 and no old index entry, the cksums of the six files that differ
  from HEAD only in the name, the renamed test (133/0), the gate test (165/0) with the two boundary cases, the dry run
  of the drift step with the arguments of HEAD, the lint steps actionlint, zizmor and shellcheck, and
  checkClaudeAskRules.
- Task 2 verify: the cksums of the script, the test and the workflow, the test (147/0), the help text and the usage
  error text, the usage that is the header, one section list in the script and none in the workflow, the dry runs with
  the variable unset, blank and set and without the token, and the lint steps actionlint, zizmor, shellcheck and
  shell-tests-and-isolation.
- Task 3 verify: the path-only cksums of the docs, map, seed and trim todo, the doctor todo, the ADR-0037 date, note,
  cksum and widths, the todo move with its Outcome, no current file that names the old script, no change of
  `.planning/STATE.md` and no path outside the plan since the plan commit, no uncommitted change, the full
  `mise x -- scripts/lint.sh`, and `checkClaudeAskRules checkAdrs checkToolingInventory spotlessCheck` with both
  architecture suites.
</verification>

<success_criteria>
- A maintainer runs `scripts/github-settings.sh` in any of its three modes and gets the same result as before; its name
  covers what it does, `--help` prints its header and section names, and a new section means one new array word and one
  `check_<section>` function.
- The Settings drift job runs the renamed script, holds no section list and passes `--only` only for recorded sections.
- The renamed script stays governed, and every current text names it by the new name; only the planning history keeps
  the old one.
- The renamed test passes 147 cases, the full lint and the Gradle checks pass, and the todo is completed with an Outcome.
</success_criteria>

<output>
Create `.planning/quick/261223-ksh-rename-apply-github-settings-sh-to-githu/261223-ksh-SUMMARY.md` when done
</output>
