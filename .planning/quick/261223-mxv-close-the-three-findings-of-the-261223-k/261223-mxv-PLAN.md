---
phase: quick-261223-mxv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/governance/test-ask-governed-edit.sh
  - scripts/governance/test-ask-governed-merge.sh
  - scripts/governance/deny-claude-md-managed-edit.sh
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
  - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
files_deleted: []
autonomous: true
requirements: [AIDEV-08, CICD-08, DOC-03]

estimate:
  tokens: 80000
  raw_tokens: 160000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Removing the line install_fail_closed from scripts/governance/ask-governed-edit.sh or scripts/governance/ask-governed-merge.sh in a scratch copy of the tree makes that hook's test fail with exactly one failure, its new case 'a copy that exits early asks and names the status' (D-01)"
    - "Under env -i with PATH=/usr/bin:/bin the four hook tests pass with the new counts: edit 64 (its 63 earlier names unchanged), merge 170 (its 169 earlier names unchanged), CLAUDE.md 67 and test-hook-protocol.sh 43 (D-01)"
    - "Over 29 path shapes with the thirteen calls of D-02 each, 754 answer pairs, the hooks of b4303b58 and HEAD differ in 92 answers, each of the CLAUDE.md hook on a path of one of the two kinds of D-02: on a resolved form (R) HEAD answers every call as it answers the same call on CLAUDE.md itself, below a directory that cannot be entered (L) HEAD asks for every call, and the edit hook answers as at the base in every pair (D-02)"
    - "The Outcome of the completed todo states the two causes and what follows from them instead of a list of answers: at the base a path with a trailing slash did not count as a CLAUDE.md, and a path through a missing directory or a directory that cannot be entered read as a missing file judged by its new content; now the forms `CLAUDE.md/`, `CLAUDE.md//`, `CLAUDE.md/.`, `CLAUDE.md/x/..` and `nope/../CLAUDE.md`, as written or through a symbolic link, are answered as the same call on CLAUDE.md, so a call can become denied or asked, or ask or pass where the base denied it by its content; every call below a directory that cannot be entered asks; no call on these paths passes where the same call on CLAUDE.md is denied; the bullet that claimed a single stricter answer is gone (D-02)"
    - "The header of the CLAUDE.md hook says that it reads the file name from the path that physical_path resolves, and its ask for a path that physical_path cannot resolve names a directory that cannot be entered; no decision of the hook changes (D-03)"
    - "The Shared code bullet of ADR-0015 names `governed-paths.sh` as the file that lies under the same governed `scripts/governance/**` and comes from the same tree (D-04)"
    - "mise x -- scripts/lint.sh passes every step; checkAdrs, spotlessCheck and the two architecture suites pass; the item's commits touch exactly the five planned files, none of governance/governed-paths.txt, .claude/settings.json, .github/workflows or .planning/STATE.md (D-05)"
  artifacts:
    - path: "scripts/governance/test-ask-governed-edit.sh"
      provides: "The early-exit case of the edit hook, which fails when the hook no longer installs its trap"
      contains: "a copy that exits early asks and names the status"
    - path: "scripts/governance/test-ask-governed-merge.sh"
      provides: "The early-exit case of the merge hook, which fails when the hook no longer installs its trap"
      contains: "a copy that exits early asks and names the status"
    - path: "scripts/governance/deny-claude-md-managed-edit.sh"
      provides: "A header rule and an unresolvable-path reason that match what physical_path does"
      contains: "or a directory that cannot be entered"
    - path: "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
      provides: "The Shared code bullet with the gate's library named"
      contains: "self-contained: `governed-paths.sh`"
    - path: ".planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md"
      provides: "The Outcome with every changed answer of the CLAUDE.md hook, by its two causes"
      contains: "no call on these paths passes where the same call on `CLAUDE.md` is denied"
  key_links:
    - from: "scripts/governance/test-ask-governed-edit.sh"
      to: "scripts/governance/ask-governed-edit.sh"
      via: "a copy whose awk program prints exit 3 after the line install_fail_closed, run with env -i; without that line the copy runs on and stays silent"
      pattern: "install_fail_closed"
    - from: "scripts/governance/test-ask-governed-merge.sh"
      to: "scripts/governance/ask-governed-merge.sh"
      via: "the same copy, fed a merge of a branch that changes no governed file"
      pattern: "install_fail_closed"
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/governance/hook-paths.sh"
      via: "physical_path TARGET; the ask on its failure names a loop, too many links or a directory that cannot be entered"
      pattern: "physical_path TARGET"
    - from: ".planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md"
      to: "scripts/governance/deny-claude-md-managed-edit.sh"
      via: "the Outcome states the two causes whose invariants the comparison of Task 3 checks over 754 answer pairs since b4303b58"
      pattern: "nope/../CLAUDE.md"
---

<objective>
Close the three findings of the 261223-ksx verification
(`.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-VERIFICATION.md`, Warnings 1 and 2 and
the Info note) before the pull request of `gsd/phase-4-hook-protocol`. A quick task has no CONTEXT.md; D-01 to D-06
below are the planning decisions of this plan.

The end state:

- Each governance hook test has an early-exit case like the one of the CLAUDE.md hook test, so removing
  `install_fail_closed` from `scripts/governance/ask-governed-edit.sh` or `scripts/governance/ask-governed-merge.sh`
  fails a test; a planted removal in a scratch copy proves it (D-01, Warning 2).
- The todo Outcome states the two causes of every answer of a hook that changed since `b4303b58` and what follows from
  them, re-derived by running the hooks of both trees over path shapes and thirteen kinds of call. The comparison found
  more than the verifier listed: some answers are weaker, not stricter, and the Outcome says so (D-02, Warning 1).
- The CLAUDE.md hook's own header and its reason for a path it cannot resolve say what `physical_path` does, because
  both still describe the link loop of the base (D-03, found while re-deriving Warning 1).
- The "Shared code" bullet of ADR-0015 names `governed-paths.sh` (D-04, the Info note).

Warning 3 (the stale `.planning/STATE.md` link) belongs to the orchestrator and is not part of this plan.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- The hook protocol and its fail-closed trap: ADR-0015, code owner `scripts/governance/hook-protocol.sh` (unchanged).
  The cases that keep each hook on it: the hook's own test, `scripts/governance/test-ask-governed-edit.sh`,
  `scripts/governance/test-ask-governed-merge.sh` and `scripts/governance/test-deny-claude-md-managed-edit.sh`.
- What counts as a CLAUDE.md and how the CLAUDE.md hook answers: ADR-0028 and the header of
  `scripts/governance/deny-claude-md-managed-edit.sh`; how a path is read: `scripts/governance/hook-paths.sh`
  (unchanged).
- The shell test isolation: the Build Rule on `env -i` in `.claude/CLAUDE.md`, checked by the
  `shell-tests-and-isolation` step of `scripts/lint.sh`.
- The record of the work item: the Outcome of its completed todo. The shared code of the hooks: ADR-0015, checked by
  `checkAdrs`, Prettier and Vale.

Purpose: the pull request ships the hook split with a true record of every changed answer, a test for each hook's
trap, and an ADR sentence that names the file it means.
Output: three commits on `gsd/phase-4-hook-protocol`, one per task.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/STATE.md
@.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-VERIFICATION.md
@.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-PLAN.md
@.claude/skills/verify-before-commit/SKILL.md

Line numbers checked at `5a4a44a8`, the HEAD of the lane at planning:

- `scripts/governance/test-deny-claude-md-managed-edit.sh`: the early-exit case that D-01 copies `:319-326` (its awk
  program prints `exit 3` after a line that is exactly `install_fail_closed`).
- `scripts/governance/test-ask-governed-edit.sh` (305 lines): `edit_input` `:70-81`, `check` `:84-109`, `run_case`
  `:113-120`, the case "a hook without scripts/lib/main-checkout.sh asks" `:293-302`, the summary `:304-305`.
- `scripts/governance/test-ask-governed-merge.sh` (499 lines): `bash_input` `:98-102`, `check` `:105-130`, `run_raw`
  `:133-140`, the case "merging a branch that changes no governed file passes silently" `:172`, the two cases "a hook
  without its shared scripts ..." `:484-493`, "a missing governed list asks" `:495-496`, the summary `:498-499`.
- `scripts/governance/ask-governed-edit.sh`: the load guard `:56-65`, `install_fail_closed` `:66` (the only line that is
  exactly that word). `scripts/governance/ask-governed-merge.sh`: the early probe `:56-81`, the load guard `:83-91`,
  `install_fail_closed` `:92` (the only such line).
- `scripts/governance/deny-claude-md-managed-edit.sh` (224 lines): "asks the author when it cannot tell what the call
  does" `:11-14`; the sentence on when a file counts as a CLAUDE.md `:20-22`; the paragraph on `physical_path` `:24-29`;
  the ask after `physical_path TARGET "$FILE_PATH"` `:130-131`.
- `scripts/governance/hook-paths.sh`: `physical_path` `:60-85` (follows the final links, resolves the longest existing
  directory prefix with `cd -P`, applies the rest through `lexical_path`, fails when that prefix cannot be entered).
- `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md`: the "Shared code" bullet `:142-150`; line `:148` is 112
  columns and ends with the two words that stand for the gate's library.
- `.planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md`: `## Outcome`
  `:43`; the bullet that starts with `physical_path` `:51-53`; lines `:56` and `:60` are 121 columns.

Baselines at `5a4a44a8`, each test run with `/bin/bash` under `env -i` (`PATH=/usr/bin:/bin`, temporary `HOME` and
`TMPDIR`, the git isolation pair): `test-ask-governed-edit.sh` 63 passed, sorted case names `cksum` `391222192 3588`;
`test-ask-governed-merge.sh` 169 passed, `3085971332 7429`; `test-deny-claude-md-managed-edit.sh` 67 passed,
`2262488251 3966`; `test-hook-protocol.sh` 43 passed. `/usr/bin/jq` and `/usr/bin/git` exist on this machine.
</context>

<planning_decisions>
**D-01. One early-exit case per governance hook (Warning 2).** Each of the two governance hook tests gets one case
modelled on the CLAUDE.md hook test's case "a copy that exits early asks and names the status" (`:319-326`), with the
same name, the same awk program and the same reason regex `exit status 3`:

- The copy prints every line of the hook and `exit 3` after a line that is exactly `install_fail_closed`; when awk
  fails the copy is an empty file, which answers nothing and fails the case.
- The copy runs beside the shared files its load guard sources, copied from the test's own directory, so it passes the
  guard: for the edit hook `$TMP/undecided/governance/` with `hook-protocol.sh`, `governed-paths.sh`,
  `governed-hook.sh` and `hook-paths.sh`, and `$TMP/undecided/lib/main-checkout.sh` from `$SCRIPT_DIR/../lib/`; for the
  merge hook `$TMP/undecided/` with the same four files.
- The input is one the copy would answer with silence if it ran on: for the edit hook `edit_input Edit
  "$REPO/docs/readme.md"` (not governed); for the merge hook `bash_input 'git merge docs-only'` (it mentions a merge, so
  it passes the early probe, and the branch changes no governed file, as the case at `:172` shows). With the trap
  installed the copy answers the ask of the trap; with the line `install_fail_closed` removed the awk program inserts
  nothing, the copy runs to its end and prints nothing, and the case fails. A trap that answers nothing fails it too.
- Each copy starts with `env -i` and the allowlist of its neighbours, as the Build Rule asks: `PATH="$PATH"`,
  `HOME="$TMP"`, `GIT_CONFIG_NOSYSTEM=1`, `GIT_CONFIG_GLOBAL=/dev/null` (a copy that runs on runs git) and
  `CLAUDE_PROJECT_DIR="$REPO"`; neither hook reads `TMPDIR`. The answer goes to `check` as in the CLAUDE.md test.
- Place: in the edit test after the case "a hook without scripts/lib/main-checkout.sh asks", before the summary; in the
  merge test after the two cases "a hook without its shared scripts ...", before "a missing governed list asks". Each
  starts with the comment line of the CLAUDE.md test: "A copy of the hook that exits right after it installs its
  fail-closed trap: an undecided exit becomes an ask." No other line of the two tests changes, and no hook changes.
- A planning prototype in scratch trees confirmed it: with both cases added the tests pass 64 and 170, and with the
  line `install_fail_closed` removed from a hook each test fails exactly that one case. The scratch tree must be a git
  repository that holds `governance/governed-paths.txt`, because the edit test's case "without CLAUDE_PROJECT_DIR the
  hook uses the repository that contains it" reads the tree around the hook.

**D-02. The record of the changed answers (Warning 1), re-derived by comparison.** At planning, the hooks of
`b4303b58` (from `git archive`) and of HEAD ran on one fixture under `env -i`, over 29 path shapes with thirteen calls
each and both file hooks: 754 answer pairs. The fixture is a git repository `fx` with a CLAUDE.md that holds one
managed section, a governed list holding `CLAUDE.md` (for the edit hook), a directory `sub`, a file `file.txt`, links
`alias.md` to `CLAUDE.md`, `abs.md` to the absolute path of `CLAUDE.md`, `chain.md` to `alias.md`, `dotdot.md` to
`nope/../CLAUDE.md`, `subdot.md` to `sub/../CLAUDE.md`, `self` to `.`, `loop.md` to itself, and a directory `locked`
with mode 000. The thirteen calls:

- Edits: `edit-section` (changes the text of the managed section), `edit-hand` (changes hand text outside the
  markers), `edit-not-found` (an `old_string` that is not in the file), `edit-no-new` (no `new_string`) and
  `edit-empty-old` (an empty `old_string` with the whole well-formed file as `new_string`).
- MultiEdits: `multiedit-section` (changes the section) and `multiedit-empty-old` (as `edit-empty-old`).
- Writes: `write-section` (the file with the section text changed), `write-keeps-section` (the file with hand text
  changed and the section kept), `write-keeps-section-broken-current` (the well-formed file, written while the fixture
  CLAUDE.md is swapped for a copy whose section has no end marker), `write-no-section` (hand text only, which removes
  the section), `write-broken` (opens a section and never closes it) and `write-no-content` (no `content` field).

The verify block of Task 3 lists the shapes and the calls and repeats the comparison. The first version of this plan
varied the path alone, and the second used eight calls and stated an exhaustive list of changed answers; the plan
checker disproved each with calls it had left out, the second with calls that keep or create a section on a file the
base read as missing. This version records the causes and checks invariants that hold for any call, not a list.

The causes. At the base, `resolve_links` followed the final symbolic links and applied nothing else. A path with a
trailing slash had an empty base name, so it did not count as a CLAUDE.md and got no decision for any call. A path
through a missing directory (`nope/../CLAUDE.md`) or through a directory that cannot be entered (`locked/CLAUDE.md`)
failed `-e`, so the base read it as a missing file and judged the call by its new content alone: it denied new content
that holds a managed section or broken markers. At HEAD:

- R, the resolved forms (`/CLAUDE.md/`, `/CLAUDE.md//`, `/CLAUDE.md/.`, `/CLAUDE.md/x/..`, `/nope/../CLAUDE.md`,
  `nope/../CLAUDE.md` and the link `/dotdot.md`; a leading `/` marks a path below the fixture, the others are relative
  to the cwd `fx`): `physical_path` applies `.`, `..` and trailing slashes over the longest existing prefix, so the
  hook reads the real file and answers each call as the same call on `/CLAUDE.md`.
- L, below a directory that cannot be entered (`/locked/CLAUDE.md`, `/locked/other.md`): `physical_path` fails and the
  hook asks for every call.

The planning run, for orientation (the gate checks the invariants and the totals, not this breakdown): the edit hook
changed no answer; the CLAUDE.md hook changed 92. On the four trailing-slash forms 44 changed, none to deny or ask, for
every call except the two that `/CLAUDE.md` lets through (`edit-hand`, `write-keeps-section`). On the three spellings
of `nope/../CLAUDE.md` 24 changed: none to deny or ask where the base let a call through, and deny to ask
(`edit-empty-old`, `multiedit-empty-old`, `write-keeps-section-broken-current`) or deny to none
(`write-keeps-section`) where the base denied the new content and `/CLAUDE.md` asks or lets the call through. Below
`locked` 24 changed to ask: from none, and on `/locked/CLAUDE.md` from deny for six calls whose new content holds a
section or broken markers.

The record states the causes and what follows from them, and the comparison gate of Task 3 checks over all 754 pairs:

1. The edit hook answers as at the base in every pair.
2. Every changed answer of the CLAUDE.md hook is on an R or an L shape.
3. On every R shape, the CLAUDE.md hook answers each call as it answers the same call on `/CLAUDE.md`.
4. On both L shapes, the CLAUDE.md hook asks for every call.
5. 754 pairs ran and 92 answers changed, a guard against a shape or a call dropped from the loops and against a hook
   that changes after planning.

From 3 and 4, no call on these paths passes where the same call on `/CLAUDE.md` is denied, and the gate fails on any
answer that allows. Calls that the base denied by their content and that now ask or pass are recorded, not changed: on
an R shape the hook gives the answer it gives on CLAUDE.md itself, and on an L shape it cannot read the file, so it
asks, as its header says it does when it cannot tell what a call does, and the tool cannot carry out the call either.
No case pins these answers; the verifier proposed only the record, and adding cases is outside the three findings. The
merge hook takes no file path; its path reading moved verbatim and its 169 cases keep their results.

The Outcome bullet at `:51-53` becomes target text D below, which states the causes and what follows from them, with
examples and no list of answers; target text E adds the closing note of this item. The two lines at `:56` and `:60`
are rewrapped to 120 columns, a fix of the same unmerged text.

**D-03. The CLAUDE.md hook says what it does.** Re-deriving D-02 showed two texts of the hook that still describe the
base's link loop. The header sentence at `:20-22` says the name is read from the path as written or after its final
symbolic links are followed, which the rows of D-02 contradict; it becomes target text A. The ask at `:130-131` names a
link loop or too many links as the only causes, while `physical_path` also fails on a directory that cannot be entered;
its reason becomes target text B, which still matches the regex `cannot be resolved` of the cases "a symbolic link loop
asks". No other line changes, no decision changes (the comparison of Task 3 runs after this change and passes the
same invariants), and the copy of `hook_fixed_ask` stays byte-equal, which `test-hook-protocol.sh` checks. ADR-0028 says
nothing about path shapes, so it stays as it is.

**D-04. ADR-0015 names the gate's library (the Info note).** In the "Shared code" bullet, the two words at the end of
line `:148` become the code span `` `governed-paths.sh` `` (target text C). The line is then exactly 120 columns, and no
other line moves. The front matter date (2026-12-23) and the update note of 261223-ksx stay: the sentence belongs to
that update, which has not merged yet and ships in the same pull request.

**D-05. Governed paths, lanes and records.** The tests and the hook are under `scripts/governance/**`, which is governed
(ADR-0015): change them with the Edit tool only; the edit hook asks the author in a worktree that is not an agent
worktree, which is expected; when the author declines a prompt, stop and report. Never run `spotlessApply` or
`shfmt -w` (a shell write of governed files): apply the diff that `spotlessCheck` prints with the Edit tool. Not
edited: `governance/governed-paths.txt`, `.claude/settings.json`, `.github/workflows/**` and `.planning/STATE.md` (the
orchestrator owns it). Run each git command on its own, never in a loop, an `&&` chain or a redirect; stage with plain
`git add` on named paths and commit with plain `git commit`. Every commit subject carries the scope
`(quick-261223-mxv)`, and every commit ends with the attribution trailer of the session. No Kotlin or Gradle file
changes, so Qodana does not run. Each task's verify block runs after its commit; a fix goes in a follow-up commit with
the same scope, and the block runs again.

**D-06. Verify blocks.** Each `<automated>` block is a bash script for `/bin/bash` (bash 3.2), not for zsh: save the
text between the tags to a file outside the repository (the session's scratch directory) and run `/bin/bash <file>`
from the checkout root, with a shell tool timeout long enough for it (Task 3 runs the full lint and Gradle; wait as
section 4 of `verify-before-commit` says). Each block is one subshell that exits 1 at the first failed gate with
`verify FAILED gate: <name>` and prints `verify: every gate passed` otherwise. A test's output goes to a file before a
gate reads it; every compared value comes from a command substitution assigned on its own line with `|| gate_failed`
under `pipefail`; `cmp` is read by its exit status; a text is searched with `case`, never with `printf | grep -q`.
Multi-line prose is joined with `tr '\n' ' ' | tr -s ' '` before a phrase is searched, so a line break cannot hide it.
</planning_decisions>

<target_text>
Block A, the sentence at `:20-22` of `scripts/governance/deny-claude-md-managed-edit.sh` (D-03):

    # A file counts as a CLAUDE.md when the base name of the path as written, or of the path that physical_path of
    # hook-paths.sh resolves (symbolic links followed, `.` and `..` applied, trailing slashes dropped), is claude.md in any
    # ASCII case. The hook acts in every worktree. It does not see a write made from a shell; the `claude-md` lint step
    # catches that one.

Block B, the ask at `:130-131` of the same hook (D-03):

    physical_path TARGET "$FILE_PATH" || ask_author "the path $FILE_PATH cannot be resolved (a loop of symbolic links, \
    more than $MAX_LINK_HOPS links, or a directory that cannot be entered)."

Block C, line `:148` of ADR-0015 (D-04):

      [ADR-0003](0003-governance-gate-trust-boundary.md) does not require the gate to be self-contained: `governed-paths.sh`

Block D, replaces the Outcome bullet at `:51-53` of the todo (D-02; at most 120 columns without the indent):

    - `physical_path` with the only `MAX_LINK_HOPS` serves both file hooks, and it changed answers of the CLAUDE.md hook.
      At `b4303b58` a path written with a trailing slash, such as `CLAUDE.md/`, did not count as a CLAUDE.md, and a path
      through a missing directory or a directory that cannot be entered read as a missing file, so the hook judged the
      call by its new content alone. Quick task 261223-mxv ran the hooks of `b4303b58` and of this branch over 29 path
      shapes with thirteen kinds of call each: Edits, MultiEdits and Writes that change, keep, create or remove a managed
      section, calls whose result the hook cannot compute, and a Write with no content. The edit hook answered as before
      in every run; the CLAUDE.md hook changed 92 answers, each on a path of one of two kinds:
      - `physical_path` applies `.`, `..` and trailing slashes, so a path written as `CLAUDE.md/`, `CLAUDE.md//`,
        `CLAUDE.md/.`, `CLAUDE.md/x/..` or `nope/../CLAUDE.md`, with no directory `nope`, as written or as the target of a
        symbolic link, now reads the real file, and the hook answers every call on it as the same call on `CLAUDE.md`.
        Calls that the base let through can now be denied or asked, and calls that it denied by their content can now ask
        or pass, as they do on `CLAUDE.md`. For example, an Edit that changes a managed section through `CLAUDE.md/` is
        denied, an Edit with an empty `old_string` on `nope/../CLAUDE.md` asks, and a Write there that keeps the section
        and changes hand text passes.
      - `physical_path` fails on a directory that cannot be entered, so the hook asks for every call on a file of any name
        below one, as its header says it does when it cannot tell what a call changes; the tool cannot carry out such a
        call either. Calls that the base let through there now ask, and so do calls that it denied by their content, such
        as a Write that changes a managed section.
      - No answer allows, no call on these paths passes where the same call on `CLAUDE.md` is denied, and no test case
        pins these answers.

Block E, a new last bullet of the Outcome (D-01 to D-04):

    - The verification of 261223-ksx left three findings, which quick task 261223-mxv closed on the same branch: this
      record of the changed answers, with the header of the CLAUDE.md hook and its reason for a path it cannot resolve
      brought in line with `physical_path`; an early-exit case in the edit and the merge hook tests like the one of the
      CLAUDE.md hook test, so removing `install_fail_closed` from either hook fails its test (the two tests now pass 64
      and 170); and the name `governed-paths.sh` in the "Shared code" bullet of ADR-0015. Its plan and summary are in
      `.planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k/`.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate`): `api-coverage.cjs --json` of the main checkout's GSD installation, run
  over this plan, returned `detected: false` with no signal. The item integrates no external API, so no `COVERAGE.md`
  is written.
- Assumption delta: `assumption-delta scan 261223-mxv --json` returned `skipped: true, reason: phase_unresolved`,
  because a quick item has no ROADMAP section, so the checkpoint does not fire. The detector run directly over this
  plan's text (re-run after the third revision) returned `detected: true` on "also" (a further way `physical_path`
  fails, in D-03), "second" (the second version of this plan, in D-02), "fallback" (the awk fallback to an empty
  copy, as in the existing case), "another" (a guard annotation), and "plural" and "second" (this note's own words). None of them turns a singular assumption into a plural one; no
  identity, store or service gains a second form, so there is nothing to promote. API coverage, re-run, still returns
  `detected: false`.
- Schema push gate: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope; skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the `<threat_model>` below; its one
  high threat is mitigated by the gates of Task 1.
- Planning-time grounding: the three verify blocks, extracted from this file, were run at planning. At `5a4a44a8`,
  Task 1 fails at "the edit hook test runs its 63 cases and the new one" and Task 3 passes its comparison gates and
  fails at "the Outcome holds target text D word for word". In a scratch git tree with the cases of D-01 and the texts
  A and B applied, the blocks of Tasks 1 and 2 pass (their lint and Gradle lines left out, which need the real
  checkout). In a scratch copy with texts A to E applied, the comparison and Outcome gates of Task 3 pass, and copies
  of the answers with one planted drift each (an R answer unlike the call on `/CLAUDE.md`, an ask below `locked`
  dropped, an answer of the edit hook changed, a change on `/alias.md`) fail the invariant of the drift. The plan
  checker found that the first comparison varied only the path and that the second, with eight calls, missed calls
  that keep or create a section; this run has thirteen calls and checks invariants instead of a list.
</detector_outcomes>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "a governance hook that no longer installs its trap fails its test"</name>
  <files>scripts/governance/test-ask-governed-edit.sh, scripts/governance/test-ask-governed-merge.sh</files>
  <precondition>HEAD is 5a4a44a8 or a descendant that changes only `.planning/`, and under `/bin/bash` with `env -i` the four hook tests end with `63 passed, 0 failed`, `169 passed, 0 failed`, `67 passed, 0 failed` and `43 passed, 0 failed`.</precondition>
  <read_first>
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 304-337 (the early-exit case that D-01 copies, and copy_case)
    - scripts/governance/test-ask-governed-edit.sh lines 1-20, 69-120 and 276-305
    - scripts/governance/test-ask-governed-merge.sh lines 1-20, 97-145, 168-176 and 475-499
    - scripts/governance/ask-governed-edit.sh lines 44-66 and scripts/governance/ask-governed-merge.sh lines 41-92 (what each copy must load)
    - the Build Rules of .claude/CLAUDE.md and the planning decisions D-01, D-05 and D-06
  </read_first>
  <behavior>
    - test-ask-governed-edit.sh passes 64 cases: its 63 earlier ones with unchanged names and results, and "a copy that exits early asks and names the status" (ask, regex `exit status 3`).
    - test-ask-governed-merge.sh passes 170 cases: its 169 earlier ones with unchanged names and results, and "a copy that exits early asks and names the status" (ask, regex `exit status 3`).
    - In a scratch git tree whose `ask-governed-edit.sh` lacks the line `install_fail_closed`, test-ask-governed-edit.sh exits non-zero with exactly one FAIL line, the new case; the same holds for the merge hook and its test.
  </behavior>
  <action>
Add the early-exit case to each governance hook test as D-01 says (Warning 2 of the 261223-ksx verification).

1. In `scripts/governance/test-ask-governed-edit.sh`, with the Edit tool, after the case "a hook without
   scripts/lib/main-checkout.sh asks" and before the summary line, add the comment line and the case of D-01: create
   `$TMP/undecided/governance` and `$TMP/undecided/lib`, copy the four shared files of `$SCRIPT_DIR` and
   `$SCRIPT_DIR/../lib/main-checkout.sh` there, write the copy of `$HOOK` with the awk program of the CLAUDE.md test's
   case (with its fallback to an empty file), run it with `env -i` and the allowlist of D-01 on `edit_input Edit
   "$REPO/docs/readme.md"`, keep its output and exit code in `undecided_output` and `undecided_code` as the CLAUDE.md
   test does, and call `check "a copy that exits early asks and names the status" ask 'exit status 3'` with them.
2. In `scripts/governance/test-ask-governed-merge.sh`, with the Edit tool, after the two cases "a hook without its
   shared scripts ..." and before "a missing governed list asks", add the same case with `$TMP/undecided` holding the
   four shared files, the copy of `$HOOK`, and the input `bash_input 'git merge docs-only'`.
3. Keep every new line within 120 columns and in the form that `spotlessCheck` (shfmt) accepts; apply any diff it
   prints with the Edit tool, never with `spotlessApply` or `shfmt -w` (D-05). No other line of either test changes.
4. Run both tests once with `/bin/bash`, then stage the two files with one plain `git add` and commit with the subject
   `test(quick-261223-mxv): fail the governance hook tests when a hook no longer installs its fail-closed trap`.
   Then run the verify block (D-06). It plants the removal of `install_fail_closed` in a scratch copy of the tree and
   requires the new case to be the one failure (RED for the mutation, GREEN for the real tree). Fix any finding at its
   cause in a follow-up commit and run the block again.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || gate_failed "create a temporary directory"
trap 'rm -rf "$W"' EXIT
NEW='a copy that exits early asks and names the status'
mkdir -p "$W/home" "$W/tmp" || gate_failed "create the HOME and TMPDIR of the env -i runs"
test -x /usr/bin/jq && test -x /usr/bin/git || gate_failed "jq and git in /usr/bin for the env -i runs"
run_test() { env -i PATH=/usr/bin:/bin HOME="$W/home" TMPDIR="$W/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null /bin/bash "$1" >"$2" 2>&1; }
run_test scripts/governance/test-ask-governed-edit.sh "$W/e.out" || gate_failed "the edit hook test passes under env -i"
last=$(tail -n 1 "$W/e.out") || gate_failed "read the summary line of the edit hook test"
test "$last" = '64 passed, 0 failed' || gate_failed "the edit hook test runs its 63 cases and the new one ($last)"
grep -q -x -F "ok   - $NEW" "$W/e.out" || gate_failed "the early-exit case of the edit hook test passes"
sum=$(sed -n 's/^ok   - //p' "$W/e.out" | grep -v -x -F "$NEW" | LC_ALL=C sort | cksum) || gate_failed "checksum the edit case names"
test "$sum" = '391222192 3588' || gate_failed "the 63 earlier cases of the edit hook test keep their names ($sum)"
run_test scripts/governance/test-ask-governed-merge.sh "$W/m.out" || gate_failed "the merge hook test passes under env -i"
last=$(tail -n 1 "$W/m.out") || gate_failed "read the summary line of the merge hook test"
test "$last" = '170 passed, 0 failed' || gate_failed "the merge hook test runs its 169 cases and the new one ($last)"
grep -q -x -F "ok   - $NEW" "$W/m.out" || gate_failed "the early-exit case of the merge hook test passes"
sum=$(sed -n 's/^ok   - //p' "$W/m.out" | grep -v -x -F "$NEW" | LC_ALL=C sort | cksum) || gate_failed "checksum the merge case names"
test "$sum" = '3085971332 7429' || gate_failed "the 169 earlier cases of the merge hook test keep their names ($sum)"
run_test scripts/governance/test-deny-claude-md-managed-edit.sh "$W/d.out" || gate_failed "the CLAUDE.md hook test passes under env -i"
last=$(tail -n 1 "$W/d.out") || gate_failed "read the summary line of the CLAUDE.md hook test"
test "$last" = '67 passed, 0 failed' || gate_failed "the CLAUDE.md hook test runs 67 cases ($last)"
run_test scripts/governance/test-hook-protocol.sh "$W/p.out" || gate_failed "test-hook-protocol.sh passes under env -i"
last=$(tail -n 1 "$W/p.out") || gate_failed "read the summary line of test-hook-protocol.sh"
test "$last" = '43 passed, 0 failed' || gate_failed "test-hook-protocol.sh runs 43 cases ($last)"
copy_tree() {
  mkdir -p "$1/scripts/governance" "$1/scripts/lib" "$1/governance" || return
  cp scripts/governance/*.sh "$1/scripts/governance/" || return
  cp scripts/lib/*.sh "$1/scripts/lib/" || return
  cp governance/governed-paths.txt "$1/governance/" || return
  GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null git -c init.defaultBranch=main init -q "$1"
}
for kind in edit merge; do
  H=ask-governed-$kind.sh
  T=test-ask-governed-$kind.sh
  n=$(grep -c -x -F install_fail_closed "scripts/governance/$H") || gate_failed "count the lines of $H that install the trap"
  test "$n" = 1 || gate_failed "$H installs its trap on exactly one line ($n)"
  copy_tree "$W/$kind" || gate_failed "copy the tree for the planted removal in $H"
  grep -v -x -F install_fail_closed "scripts/governance/$H" >"$W/$kind/scripts/governance/$H" || gate_failed "plant the removal of install_fail_closed in the scratch $H"
  cmp -s "scripts/governance/$H" "$W/$kind/scripts/governance/$H"
  rc=$?
  test "$rc" = 1 || gate_failed "the scratch $H differs from the real one (cmp exit $rc)"
  run_test "$W/$kind/scripts/governance/$T" "$W/$kind.out"
  rc=$?
  test "$rc" != 0 || gate_failed "$T fails when $H no longer installs its trap"
  fails=$(grep -c '^FAIL - ' "$W/$kind.out") || gate_failed "count the failures of the planted run of $T"
  test "$fails" = 1 || gate_failed "the planted removal is the only failure of $T ($fails)"
  grep -q -F "FAIL - $NEW (" "$W/$kind.out" || gate_failed "the early-exit case of $T reports the planted removal"
done
mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script shell-tests-and-isolation || gate_failed "lint steps shellcheck, editorconfig, reuse, typos, latin-script, shell-tests-and-isolation"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- edit test cases passed: [HEAD=63 EXPECT==64 @5a4a44a8] -->
    <!-- edit test case "a copy that exits early asks and names the status": [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- edit earlier case names with cksum 391222192 3588: [HEAD=present EXPECT==present @5a4a44a8 GUARD MUTATION: an earlier edit case renamed, dropped or failing] -->
    <!-- merge test cases passed: [HEAD=169 EXPECT==170 @5a4a44a8] -->
    <!-- merge test case "a copy that exits early asks and names the status": [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- merge earlier case names with cksum 3085971332 7429: [HEAD=present EXPECT==present @5a4a44a8 GUARD MUTATION: an earlier merge case renamed, dropped or failing] -->
    <!-- CLAUDE.md test cases passed: [HEAD=67 EXPECT==67 @5a4a44a8 GUARD MUTATION: a test file outside this task edited] -->
    <!-- test-hook-protocol.sh cases passed: [HEAD=43 EXPECT==43 @5a4a44a8 GUARD MUTATION: a test file outside this task edited] -->
    <!-- lines that are exactly install_fail_closed in each governance hook: [HEAD=1 EXPECT==1 @5a4a44a8 GUARD MUTATION: the trap install moved into another line form, so the planted removal removes nothing] -->
    <!-- exit of the edit test in a scratch tree without install_fail_closed, one FAIL line, the new case: [HEAD=0 EXPECT==error:1 @5a4a44a8] -->
    <!-- exit of the merge test in a scratch tree without install_fail_closed, one FAIL line, the new case: [HEAD=0 EXPECT==error:1 @5a4a44a8] -->
  </verify>
  <done>Each governance hook test has the early-exit case of D-01; under `env -i` the edit test passes 64 and the merge test 170 with their earlier names unchanged, and the CLAUDE.md and protocol tests still pass 67 and 43; a scratch tree without the line `install_fail_closed` in either hook fails that hook's test on the new case alone; the lint steps and `spotlessCheck` pass; one commit.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The CLAUDE.md hook's header and its unresolvable-path reason say what physical_path does</name>
  <files>scripts/governance/deny-claude-md-managed-edit.sh</files>
  <read_first>
    - scripts/governance/deny-claude-md-managed-edit.sh lines 1-60 and 120-136
    - scripts/governance/hook-paths.sh lines 57-85 (physical_path)
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 280-292 (the link loop case and its regex)
    - the planning decisions D-02, D-03, D-05 and D-06 and target texts A and B
  </read_first>
  <behavior>
    - An Edit of a CLAUDE.md below a directory with mode 000 gets an ask whose reason names "or a directory that cannot be entered".
    - The header sentence on when a file counts as a CLAUDE.md names the path that physical_path of hook-paths.sh resolves, and no longer speaks of the final symbolic links only.
    - The CLAUDE.md hook test still passes 67 with unchanged names, and test-hook-protocol.sh still passes 43 (the copy of hook_fixed_ask is untouched).
  </behavior>
  <action>
Bring the two texts of the CLAUDE.md hook in line with `physical_path` (D-03). Change only these two places of
`scripts/governance/deny-claude-md-managed-edit.sh`, with the Edit tool (D-05):

1. Replace the header sentence at `:20-22` on when a file counts as a CLAUDE.md with target text A. It keeps the two
   sentences that follow it in the same paragraph.
2. Replace the ask at `:130-131` after `physical_path TARGET "$FILE_PATH"` with target text B: the same call and
   decision, a reason that names the three ways `physical_path` fails, wrapped inside the string with a backslash as
   now, every line within 120 columns.
3. Leave every other line as it is, the copy of `hook_fixed_ask` included. Apply any diff that `spotlessCheck` prints
   with the Edit tool.
4. Stage the file with one plain `git add` and commit with the subject `fix(quick-261223-mxv): make the CLAUDE.md hook
   say how it reads a path and why it cannot resolve one`. Then run the verify block (D-06); fix any finding at its
   cause in a follow-up commit and run it again.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || gate_failed "create a temporary directory"
trap 'chmod 700 "$W/locked" 2>/dev/null; rm -rf "$W"' EXIT
D=scripts/governance/deny-claude-md-managed-edit.sh
mkdir -p "$W/home" "$W/tmp" "$W/locked" || gate_failed "create the work directories"
test -x /usr/bin/jq && test -x /usr/bin/git || gate_failed "jq and git in /usr/bin for the env -i runs"
header=$(sed -n '2,/^set -uo pipefail$/p' "$D" | sed 's/^#//' | tr '\n' ' ' | tr -s ' ') || gate_failed "read the header of the CLAUDE.md hook"
case $header in *'or of the path after its final symbolic links are followed'*) gate_failed "the header no longer says that only the final symbolic links are followed" ;; esac
case $header in *'or of the path that physical_path of hook-paths.sh resolves'*) ;; *) gate_failed "the header says the name is read from the path that physical_path resolves" ;; esac
chmod 000 "$W/locked" || gate_failed "make a directory that cannot be entered"
input=$(jq -cn --arg p "$W/locked/CLAUDE.md" --arg c "$W" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "a", new_string: "b"}, cwd: $c}') || gate_failed "build the Edit input"
out=$(env -i PATH=/usr/bin:/bin HOME="$W/home" TMPDIR="$W/tmp" /bin/bash "$D" <<<"$input" 2>/dev/null) || gate_failed "the CLAUDE.md hook exits 0 below a directory that cannot be entered"
chmod 700 "$W/locked" || gate_failed "make the directory enterable again"
reason=$(jq -er 'select(.hookSpecificOutput.permissionDecision == "ask") | .hookSpecificOutput.permissionDecisionReason' <<<"$out") || gate_failed "the CLAUDE.md hook asks below a directory that cannot be entered"
case $reason in *'or a directory that cannot be entered'*) ;; *) gate_failed "the reason names a directory that cannot be entered ($reason)" ;; esac
run_test() { env -i PATH=/usr/bin:/bin HOME="$W/home" TMPDIR="$W/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null /bin/bash "$1" >"$2" 2>&1; }
run_test scripts/governance/test-deny-claude-md-managed-edit.sh "$W/d.out" || gate_failed "the CLAUDE.md hook test passes under env -i"
last=$(tail -n 1 "$W/d.out") || gate_failed "read the summary line of the CLAUDE.md hook test"
test "$last" = '67 passed, 0 failed' || gate_failed "the CLAUDE.md hook test runs 67 cases ($last)"
sum=$(sed -n 's/^ok   - //p' "$W/d.out" | LC_ALL=C sort | cksum) || gate_failed "checksum the CLAUDE.md case names"
test "$sum" = '2262488251 3966' || gate_failed "the CLAUDE.md hook test keeps its case names ($sum)"
run_test scripts/governance/test-hook-protocol.sh "$W/p.out" || gate_failed "test-hook-protocol.sh passes under env -i"
last=$(tail -n 1 "$W/p.out") || gate_failed "read the summary line of test-hook-protocol.sh"
test "$last" = '43 passed, 0 failed' || gate_failed "test-hook-protocol.sh runs 43 cases, the copy check of the CLAUDE.md hook included ($last)"
mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script || gate_failed "lint steps shellcheck, editorconfig, reuse, typos, latin-script"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- header phrase about the final symbolic links only: [HEAD=1 EXPECT==0 @5a4a44a8] -->
    <!-- header phrase "or of the path that physical_path of hook-paths.sh resolves": [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- ask reason below a mode 000 directory naming "or a directory that cannot be entered": [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- CLAUDE.md test 67 with cksum 2262488251 3966: [HEAD=present EXPECT==present @5a4a44a8 GUARD MUTATION: a decision or a pinned reason of the hook changed] -->
    <!-- test-hook-protocol.sh 43: [HEAD=43 EXPECT==43 @5a4a44a8 GUARD MUTATION: the copy of hook_fixed_ask edited or moved] -->
  </verify>
  <done>The header of the CLAUDE.md hook reads as target text A and its unresolvable-path ask as target text B; an Edit below a directory that cannot be entered gets an ask that names it; the CLAUDE.md test passes 67 with unchanged names and the protocol test 43; the lint steps and `spotlessCheck` pass; one commit.</done>
</task>

<task type="auto">
  <name>Task 3: Record every changed answer in the todo Outcome, name governed-paths.sh in ADR-0015, and run every gate</name>
  <files>.planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md, docs/adr/0015-governance-hooks-for-worktrees-and-merges.md</files>
  <precondition>The commits of Tasks 1 and 2 are on the branch, and the four hook tests pass 64, 170, 67 and 43 under `env -i`.</precondition>
  <read_first>
    - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md lines 43-63 (the Outcome)
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md lines 1-5 and 140-151
    - the planning decisions D-02, D-04, D-05 and D-06 and target texts C, D and E
    - this task's verify block (its first part is the comparison of D-02)
  </read_first>
  <action>
Re-derive the changed answers, record them, and fix the ADR sentence (D-02, D-04).

1. Before editing, run this task's verify block once (D-06). Its comparison extracts the hooks of `b4303b58`, builds
   the fixture of D-02 and runs both trees over the 29 shapes and the thirteen calls, 754 answer pairs. It must pass
   the comparison gates, which check the five invariants of D-02 behind target text D, and then fail at the gate "the
   Outcome holds target text D word for word". If a comparison gate fails, it prints the pairs that break a claim: stop
   and report them instead of editing the Outcome, because the record would then describe hooks the plan did not see.
2. In the todo, with the Edit tool, replace the Outcome bullet that starts with `physical_path` (`:51-53`) with target
   text D, and append target text E as the last bullet of the Outcome, both copied word for word without their
   four-space indent (the gate reads both blocks from this plan and compares them with the Outcome, whitespace
   joined). Reflow the two bullets whose lines run to 121 columns (`:56` and `:60` before the edit) to at most 120
   columns without changing a word; moving one word down can push the next line over, so reflow the whole bullet. Leave
   the rest of the todo as it is.
3. In ADR-0015, with the Edit tool, replace the words `the library` at the end of line `:148` of the "Shared code"
   bullet with the code span of target text C. Change no other line; the front matter date and the note of
   261223-ksx stay (D-04).
4. Stage the two files with one plain `git add` and commit with the subject `docs(quick-261223-mxv): record every
   changed answer of the CLAUDE.md hook and name governed-paths.sh in ADR-0015`.
5. With every change committed except the quick task's own directory, whose plan and summary the orchestrator commits,
   run the verify block again. It ends with the full `mise x -- scripts/lint.sh`, which must report `0 failed, 0
   skipped, 0 partial` (the description asks for every step; a step skipped or partial for a missing token or docker is
   a stop and report, not a pass), and with `checkAdrs`, `spotlessCheck` and the two architecture suites, which
   `verify-before-commit` asks for a change under `docs/adr/`. Fix any finding at its cause in a follow-up commit with
   the same scope and run the block again.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || gate_failed "create a temporary directory"
trap 'chmod 700 "$W/fx/locked" 2>/dev/null; rm -rf "$W"' EXIT
TODO=.planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
A=docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
PLAN=.planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k/261223-mxv-PLAN.md
test -x /usr/bin/jq && test -x /usr/bin/git || gate_failed "jq and git in /usr/bin for the env -i runs"
mkdir -p "$W/base" "$W/home" "$W/tmp" || gate_failed "create the work directories"
git archive -o "$W/base.tar" b4303b58 scripts || gate_failed "archive the scripts of b4303b58"
tar -x -f "$W/base.tar" -C "$W/base" || gate_failed "extract the hooks of b4303b58"
P=$(cd -P -- "$W" && pwd -P)/fx || gate_failed "resolve the work directory"
mkdir -p "$P/sub" "$P/locked" "$P/governance" || gate_failed "create the fixture directories"
printf '# Notes\n\nHand text.\n\n<!-- GSD:project-start source:PROJECT.md -->\n## Project\n\nGenerated project text.\n<!-- GSD:project-end -->\n\nHand text last.\n' >"$P/CLAUDE.md" || gate_failed "write the fixture CLAUDE.md"
printf 'CLAUDE.md\n' >"$P/governance/governed-paths.txt" || gate_failed "write the fixture governed list"
printf 'plain\n' >"$P/file.txt" || gate_failed "write the fixture file.txt"
ln -s CLAUDE.md "$P/alias.md" && ln -s "$P/CLAUDE.md" "$P/abs.md" && ln -s alias.md "$P/chain.md" && ln -s nope/../CLAUDE.md "$P/dotdot.md" && ln -s sub/../CLAUDE.md "$P/subdot.md" && ln -s . "$P/self" && ln -s loop.md "$P/loop.md" || gate_failed "create the fixture links"
GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null git -c init.defaultBranch=main init -q "$P" || gate_failed "make the fixture a git repository"
chmod 000 "$P/locked" || gate_failed "remove every permission of the fixture directory locked"
cp "$P/CLAUDE.md" "$W/claude.md" || gate_failed "keep a copy of the fixture CLAUDE.md"
printf '# Notes\n\n<!-- GSD:project-start source:PROJECT.md -->\n## Project\n\nGenerated project text.\n\nHand text last.\n' >"$W/broken.md" || gate_failed "write the fixture CLAUDE.md with broken markers"
ORIGINAL_TEXT=$(cat "$W/claude.md") || gate_failed "read the fixture CLAUDE.md"
SECTION_TEXT=$(sed 's/Generated project text\./Changed text./' "$W/claude.md") || gate_failed "build the Write content that changes the section"
KEEP_TEXT=$(sed 's/Hand text last\./Changed hand text./' "$W/claude.md") || gate_failed "build the Write content that keeps the section"
: >"$W/answers" || gate_failed "create the answer list"
for shape in a:CLAUDE.md a:claude.md a:./CLAUDE.md a:/CLAUDE.md a:sub/../CLAUDE.md a:nope/../CLAUDE.md a:CLAUDE.md/ a:CLAUDE.md/. a:CLAUDE.md/x/.. a:CLAUDE.md// a:CLAUDE.md/.. r:CLAUDE.md r:./CLAUDE.md r:nope/../CLAUDE.md a:alias.md a:abs.md a:chain.md a:dotdot.md a:subdot.md a:self/CLAUDE.md a:self/../fx/CLAUDE.md a:loop.md a:locked/CLAUDE.md a:locked/other.md a:missing/CLAUDE.md a:file.txt/CLAUDE.md a:new.md a:alias.md/ a:dotdot.md/.; do
  case $shape in a:*) path=$P/${shape#a:} shown=/${shape#a:} ;; *) path=${shape#r:} shown=${shape#r:} ;; esac
  for call in edit-section edit-hand edit-not-found edit-no-new edit-empty-old multiedit-section multiedit-empty-old write-section write-keeps-section write-keeps-section-broken-current write-no-section write-broken write-no-content; do
    case $call in
    edit-section) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "Generated project text.", new_string: "Changed text."}, cwd: $c}') ;;
    edit-hand) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "Hand text last.", new_string: "Changed hand text."}, cwd: $c}') ;;
    edit-not-found) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "Text that is not there.", new_string: "x"}, cwd: $c}') ;;
    edit-no-new) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "Generated project text."}, cwd: $c}') ;;
    edit-empty-old) input=$(jq -cn --arg p "$path" --arg t "$ORIGINAL_TEXT" --arg c "$P" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "", new_string: $t}, cwd: $c}') ;;
    multiedit-section) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "MultiEdit", tool_input: {file_path: $p, edits: [{old_string: "Generated project text.", new_string: "Changed text."}]}, cwd: $c}') ;;
    multiedit-empty-old) input=$(jq -cn --arg p "$path" --arg t "$ORIGINAL_TEXT" --arg c "$P" '{tool_name: "MultiEdit", tool_input: {file_path: $p, edits: [{old_string: "", new_string: $t}]}, cwd: $c}') ;;
    write-section) input=$(jq -cn --arg p "$path" --arg t "$SECTION_TEXT" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p, content: $t}, cwd: $c}') ;;
    write-keeps-section) input=$(jq -cn --arg p "$path" --arg t "$KEEP_TEXT" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p, content: $t}, cwd: $c}') ;;
    write-keeps-section-broken-current) input=$(jq -cn --arg p "$path" --arg t "$ORIGINAL_TEXT" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p, content: $t}, cwd: $c}') ;;
    write-no-section) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p, content: "# Notes\n\nHand text only.\n"}, cwd: $c}') ;;
    write-broken) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p, content: "# Notes\n\n<!-- GSD:project-start source:PROJECT.md -->\n## Project\n"}, cwd: $c}') ;;
    write-no-content) input=$(jq -cn --arg p "$path" --arg c "$P" '{tool_name: "Write", tool_input: {file_path: $p}, cwd: $c}') ;;
    esac || gate_failed "build the input of the call $call"
    case $call in write-keeps-section-broken-current) current=$W/broken.md ;; *) current=$W/claude.md ;; esac
    cp "$current" "$P/CLAUDE.md" || gate_failed "set the current CLAUDE.md of the fixture for the call $call"
    for hook in deny-claude-md-managed-edit.sh ask-governed-edit.sh; do
      answers=''
      for dir in "$W/base/scripts/governance" scripts/governance; do
        out=$(env -i PATH=/usr/bin:/bin HOME="$W/home" TMPDIR="$W/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null CLAUDE_PROJECT_DIR="$P" /bin/bash "$dir/$hook" <<<"$input" 2>/dev/null) && rc=0 || rc=$?
        case $rc:$out in
        0:) answer=none ;;
        *allow*) answer=allow ;;
        0:*'"permissionDecision":"deny"'*) answer=deny ;;
        0:*'"permissionDecision":"ask"'*) answer=ask ;;
        *) answer=exit$rc ;;
        esac
        answers="$answers $answer"
      done
      case $answers in *allow* | *exit*) gate_failed "$hook answers$answers for $call $shown" ;; esac
      printf '%s %s %s%s\n' "$hook" "$call" "$shown" "$answers" >>"$W/answers" || gate_failed "record an answer pair"
    done
  done
done
chmod 700 "$P/locked" || gate_failed "make the fixture directory locked enterable again"
pairs=$(awk 'END { print NR }' "$W/answers") || gate_failed "count the answer pairs"
test "$pairs" = 754 || gate_failed "the comparison ran 29 shapes, 13 calls and 2 hooks, 754 answer pairs ($pairs)"
awk '
NR == FNR { if ($1 == "deny-claude-md-managed-edit.sh" && $3 == "/CLAUDE.md") same[$2] = $5; next }
{
  claude = ($1 == "deny-claude-md-managed-edit.sh")
  r = ($3 == "/CLAUDE.md/" || $3 == "/CLAUDE.md//" || $3 == "/CLAUDE.md/." || $3 == "/CLAUDE.md/x/.." || $3 == "/nope/../CLAUDE.md" || $3 == "nope/../CLAUDE.md" || $3 == "/dotdot.md")
  l = ($3 == "/locked/CLAUDE.md" || $3 == "/locked/other.md")
  if ($4 != $5) changed++
  if (!claude && $4 != $5) print "1, the edit hook answers differently: " $0
  if (claude && $4 != $5 && !r && !l) print "2, a changed answer outside the two causes: " $0
  if (claude && r && $5 != same[$2]) print "3, answered unlike the same call on CLAUDE.md: " $0
  if (claude && l && $5 != "ask") print "4, no ask below the directory that cannot be entered: " $0
}
END { if (changed != 92) print "5, changed answers: " changed ", the record counts 92" }
' "$W/answers" "$W/answers" >"$W/findings" || gate_failed "check the answer pairs against the record"
if [ -s "$W/findings" ]; then cat "$W/findings" >&2; gate_failed "the answers that changed since b4303b58 follow the two causes that target text D records"; fi
outcome=$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$TODO" | tr '\n' ' ' | tr -s ' ' | sed 's/ $//') || gate_failed "read the Outcome of the todo"
text_d=$(awk '/^Block D, /{p=1;next} /^Block E, /{p=0} p' "$PLAN" | sed 's/^    //' | tr '\n' ' ' | tr -s ' ' | sed -e 's/^ //' -e 's/ $//') || gate_failed "read target text D from the plan"
text_e=$(awk '/^Block E, /{p=1;next} /^<\/target_text>$/{p=0} p' "$PLAN" | sed 's/^    //' | tr '\n' ' ' | tr -s ' ' | sed -e 's/^ //' -e 's/ $//') || gate_failed "read target text E from the plan"
test -n "$text_d" && test -n "$text_e" || gate_failed "the plan holds target texts D and E"
case $outcome in *'Done in quick task 261223-ksx'*) ;; *) gate_failed "the Outcome still opens with Done in quick task 261223-ksx" ;; esac
case $outcome in *"$text_d"*) ;; *) gate_failed "the Outcome holds target text D word for word" ;; esac
case $outcome in *"$text_e") ;; *) gate_failed "the Outcome ends with target text E word for word" ;; esac
case $outcome in *'One answer of the CLAUDE.md hook is stricter'*) gate_failed "the Outcome no longer claims a single stricter answer" ;; esac
long=$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p && length > 120' "$TODO") || gate_failed "scan the Outcome for long lines"
test -z "$long" || gate_failed "no line of the Outcome is over 120 columns"
bullet=$(awk '/^- \*\*Shared code\.\*\*/{p=1} p && /^- \*\*Protocol\.\*\*/{p=0} p' "$A" | tr '\n' ' ' | tr -s ' ') || gate_failed "read the Shared code bullet of ADR-0015"
case $bullet in *'`governed-paths.sh` lies under the same governed `scripts/governance/**`'*) ;; *) gate_failed "the Shared code bullet names governed-paths.sh as the file under scripts/governance" ;; esac
case $bullet in *'the library lies under'*) gate_failed "the Shared code bullet no longer leaves the file unnamed" ;; esac
state=$(git log --fixed-strings --grep='(quick-261223-mxv)' --format=%h -- .planning/STATE.md) || gate_failed "git log of STATE.md runs"
test -z "$state" || gate_failed "no commit of this item touches .planning/STATE.md"
dirty=$(git status --porcelain -- . ':!.planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k') || gate_failed "git status runs"
test -z "$dirty" || gate_failed "every change outside the quick task's own directory is committed"
log=$(git log --fixed-strings --grep='(quick-261223-mxv)' --no-renames --name-only --format=) || gate_failed "git log of this item's commits runs"
files=$(printf '%s\n' "$log" | sed -e '/^$/d' -e '/^\.planning\/quick\//d' | LC_ALL=C sort -u) || gate_failed "list the files of this item's commits"
expected=$(printf '%s\n' "$TODO" "$A" scripts/governance/deny-claude-md-managed-edit.sh scripts/governance/test-ask-governed-edit.sh scripts/governance/test-ask-governed-merge.sh | LC_ALL=C sort) || gate_failed "build the planned file list"
test "$files" = "$expected" || gate_failed "the commits of this item touch exactly the five planned files"
git log --fixed-strings --grep='(quick-261223-mxv)' --no-renames --format= -p -- . ':!.planning/quick' >"$W/added.diff" || gate_failed "git log of the patches of this item runs"
long=$(awk '/^\+\+\+ /{next} /^\+/ && length($0) > 121' "$W/added.diff") || gate_failed "scan the lines this item adds"
test -z "$long" || gate_failed "no line this item adds is over 120 columns"
mise x -- scripts/lint.sh >"$W/lint.out" 2>&1 || { cat "$W/lint.out" >&2; gate_failed "the full lint"; }
summary=$(grep '^lint summary: ' "$W/lint.out") || gate_failed "find the summary of the full lint"
case $summary in *', 0 failed, 0 skipped, 0 partial') ;; *) gate_failed "the full lint passes every step ($summary)" ;; esac
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain || gate_failed "checkAdrs, spotlessCheck and the architecture suites"
echo "verify: every gate passed" )</automated>
    <!-- answer pairs over 29 shapes, 13 calls and the 2 file hooks: [HEAD=754 EXPECT==754 @5a4a44a8 GUARD MUTATION: a shape or a call dropped from the loops] -->
    <!-- findings of the invariants 1-4 of D-02 over the answer pairs: [HEAD=0 EXPECT==0 @5a4a44a8 GUARD MUTATION: planted at planning in a copy of the answers, an R answer unlike the call on /CLAUDE.md, an ask dropped below locked, an edit-hook answer changed, and a change on /alias.md each gave the finding of its invariant] -->
    <!-- changed answers, all of the CLAUDE.md hook (invariant 5): [HEAD=92 EXPECT==92 @5a4a44a8 GUARD MUTATION: a hook answers differently, so the record would be stale] -->
    <!-- Outcome holds target text D, and ends with target text E, word for word with whitespace joined: [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- Outcome still opens with "Done in quick task 261223-ksx": [HEAD=present EXPECT==present @5a4a44a8 GUARD MUTATION: the ksx part of the Outcome deleted] -->
    <!-- Outcome bullet claiming a single stricter answer: [HEAD=1 EXPECT==0 @5a4a44a8] -->
    <!-- Outcome lines over 120 columns: [HEAD=2 EXPECT==0 @5a4a44a8] -->
    <!-- ADR-0015 Shared code bullet naming governed-paths.sh as the file under scripts/governance: [HEAD=absent EXPECT==present @5a4a44a8] -->
    <!-- ADR-0015 Shared code bullet with the unnamed library: [HEAD=1 EXPECT==0 @5a4a44a8] -->
    <!-- commits of this item touching .planning/STATE.md: [HEAD=0 EXPECT==0 @5a4a44a8 GUARD MUTATION: a scoped commit of STATE.md] -->
    <!-- git status porcelain lines outside the quick task's directory: [HEAD=0 EXPECT==0 @5a4a44a8 GUARD MUTATION: an uncommitted or untracked file] -->
    <!-- files of the scoped commits outside .planning/quick, equal to the planned list: [HEAD=0 EXPECT==5 @5a4a44a8 GUARD MUTATION: governed-paths.txt, settings.json, a workflow or STATE.md touched] -->
    <!-- lines added by this item over 120 columns: [HEAD=0 EXPECT==0 @5a4a44a8 GUARD MUTATION: an added line over 120 columns] -->
    <!-- full lint summary ending ", 0 failed, 0 skipped, 0 partial": [HEAD=present EXPECT==present @5adcf18e GUARD MUTATION: a lint finding in a changed file] -->
  </verify>
  <done>The comparison runs 754 answer pairs and passes the five invariants of D-02: the edit hook unchanged, every changed answer of the CLAUDE.md hook on an R or an L shape, each R answer equal to the same call on `/CLAUDE.md`, every L answer an ask, and 92 changed answers; the todo Outcome holds target text D and ends with target text E word for word, with the earlier bullets kept and no line over 120 columns; ADR-0015 line 148 names `governed-paths.sh`; the item's commits touch exactly the five planned files and none touches `.planning/STATE.md`; the full lint reports every step passed, and `checkAdrs`, `spotlessCheck` and the two architecture suites pass on the clean tree.</done>
</task>

</tasks>

<source_audit>
| Source item (description of 261223-mxv, the 261223-ksx verification, REQUIREMENTS) | Plan coverage |
|---|---|
| (1) The Outcome names every case where a hook answers more strictly than at `b4303b58`, re-derived by comparing the base and HEAD hooks over path shapes | D-02 (the planning comparison over 29 shapes and thirteen calls, 92 changed answers from two causes); Task 3 steps 1-2, target text D; the comparison gates re-run it and check the five invariants behind the record, and the Outcome gates require target text D word for word |
| (1) The forms the description names (`CLAUDE.md/`, `CLAUDE.md/.`, `CLAUDE.md/x/..`, `nope/../CLAUDE.md`, a link to the last form) | All in cause R of D-02; the comparison also found `CLAUDE.md//`, the asks for every call below a directory that cannot be entered, and weaker answers there and on `nope/../CLAUDE.md`, all stated by cause in target text D |
| (2) Removing `install_fail_closed` from the edit or the merge hook fails a test: one early-exit case per hook, like the CLAUDE.md hook's | D-01; Task 1 steps 1-2 |
| (2) Proven by planting the removal in a scratch copy | Task 1 verify: per hook, a scratch git tree without the line fails its test on the new case alone |
| (3) The "Shared code" bullet of ADR-0015 names `governed-paths.sh` | D-04; Task 3 step 3, target text C; the ADR gates |
| Proof: all four hook tests under `env -i` pass with the new counts | Task 1 verify (64, 170, 67, 43); Task 2 verify (67, 43); the `shell-tests-and-isolation` step in Task 1 and the full lint |
| Proof: the planted removals fail | Task 1 verify |
| Proof: `mise x -- scripts/lint.sh` passes all steps | Task 3 verify, summary `0 failed, 0 skipped, 0 partial` |
| Proof: `checkAdrs` and `spotlessCheck` pass | Task 3 verify; `spotlessCheck` also in Tasks 1 and 2 |
| Lane: worktree `lane-hook-protocol`, branch `gsd/phase-4-hook-protocol` | D-05; every commit on that branch |
| Governed files only through Write or Edit | D-05; Tasks 1-2 use the Edit tool, no `spotlessApply` or `shfmt -w` |
| Do not touch `governance/governed-paths.txt`, `.claude/settings.json` or `.github/workflows` | D-05; Task 3 planned-files gate |
| Found while re-deriving (1): the CLAUDE.md hook's header and unresolvable-path reason describe the base's link loop | D-03; Task 2 (no decision changes; the comparison runs after it) |
| Verification Warning 3 (stale `.planning/STATE.md` link) | Excluded: the orchestrator owns STATE.md (D-05); the STATE.md gate keeps this item off it |
| REQ AIDEV-08 (governed edits and merges ask the author) | Task 1: each governance hook's fail-closed trap is now pinned by a case |
| REQ CICD-08 (shell scripts checked in CI) | The `shellcheck` and `shell-tests-and-isolation` steps in Task 1 and the full lint |
| REQ DOC-03 (ADRs record the decisions) | Task 3 step 3 (ADR-0015) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Claude Code to a PreToolUse hook | The tool input comes from the agent and is untrusted; the hook's answer decides whether the author is asked, and silence lets the call through |
| a hook test to a copy of a hook | The test runs a copy with `env -i` and an allowlist, so the runner's environment cannot change the answer |
| a record to its reader | The todo Outcome and the hook header are what a later maintainer trusts about the hook's answers |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. The one high threat is mitigated.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-mxv-01 | Elevation of privilege | `ask-governed-edit.sh` or `ask-governed-merge.sh` loses its `install_fail_closed` line; an unexpected exit after the guard is then silent, and a governed edit or merge passes without the author, with no test failing | high | mitigate | D-01: one early-exit case per hook; Task 1 plants the removal in a scratch git tree and requires each test to fail on that case alone; CI runs both tests through `shell-tests-and-isolation` |
| T-261223-mxv-02 | Repudiation | the record says the CLAUDE.md hook's answers only became stricter while some became weaker, or lists answers for some kinds of call as if they were all, so a reviewer trusts a false claim about the guard | medium | mitigate | D-02: target text D states causes, not a list; the comparison of Task 3 runs both trees over 29 shapes and thirteen calls and checks the five invariants on all 754 pairs; the Outcome gates require target text D and E word for word |
| T-261223-mxv-03 | Elevation of privilege | an Edit addressed as `nope/../CLAUDE.md` changes a managed section with no decision from the hook, as at the base; HEAD denies it, but no test case pins that answer | medium | accept | The answer holds at HEAD (comparison gate); the `claude-md` lint step fails on any text change between the markers whatever the hook answers; pinning cases is outside the three findings, so the return to the orchestrator names it |
| T-261223-mxv-04 | Tampering | a new test case starts a hook copy with an inherited environment, so a `GITHUB_*` variable of a runner changes its answer | medium | mitigate | D-01 allowlist with `env -i`; the `shell-tests-and-isolation` step in Task 1 and in the full lint fails on a script started without `env -i` |
| T-261223-mxv-05 | Tampering | an agent changes a governed test or the hook through a shell write and skips the edit hook's ask | medium | mitigate | D-05: Edit tool only, no `spotlessApply` or `shfmt -w`; the merge hook asks at merge time and the pull request needs the `governance-approved` label; the planned-files gate |
| T-261223-mxv-06 | Spoofing | the hook's reason for a path it cannot resolve names a link loop when the cause is a directory that cannot be entered, which misleads the author's answer to the ask | low | mitigate | D-03 target text B and the reason gate of Task 2 |
| T-261223-mxv-07 | Tampering | the scratch trees of the verify blocks write into the repository | low | mitigate | Every scratch tree lies under `mktemp -d` and is removed by the block's EXIT trap; the clean-tree gate of Task 3 |
| T-261223-mxv-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the checks run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
Each verify block is a bash script for `/bin/bash` (bash 3.2), saved to a file outside the repository and run from the
checkout root; it exits 1 at the first failed gate with `verify FAILED gate: <name>` and prints
`verify: every gate passed` otherwise (D-06). Each runs after its task's commit.

- Task 1: the four hook tests under `env -i` pass 64, 170, 67 and 43, the earlier edit and merge names unchanged; per
  governance hook, a scratch git tree without the line `install_fail_closed` fails that hook's test on the new case
  alone; the lint steps shellcheck, editorconfig, reuse, typos, latin-script and shell-tests-and-isolation;
  `spotlessCheck`.
- Task 2: the CLAUDE.md hook's header names the path that `physical_path` resolves; its ask below a directory that
  cannot be entered names that cause; the CLAUDE.md test 67 with unchanged names and the protocol test 43; the lint
  steps; `spotlessCheck`.
- Task 3: the comparison of both trees over 29 shapes and thirteen calls runs 754 pairs and passes the five invariants
  of D-02 with 92 changed answers; the Outcome holds target text D and ends with target text E word for word, drops the
  single-answer claim and has no line over 120 columns; ADR-0015 names `governed-paths.sh`; no commit touches
  `.planning/STATE.md`; a clean tree; exactly the five planned files; no added line over 120 columns;
  the full lint with every step passed; `checkAdrs`, `spotlessCheck` and the two architecture suites.
</verification>

<success_criteria>
- Removing `install_fail_closed` from either governance hook fails that hook's test, proven on a scratch tree.
- The todo Outcome states the causes of the answers of the CLAUDE.md hook that changed since `b4303b58`, weaker answers
  included, and the comparison that checks its invariants over thirteen kinds of call runs in the verify block.
- The CLAUDE.md hook's header and unresolvable-path reason match `physical_path`; no decision of any hook changed.
- ADR-0015 names `governed-paths.sh` in its "Shared code" bullet.
- The four hook tests, the full lint and the Gradle checks pass.
</success_criteria>

<output>
Create `.planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k/261223-mxv-SUMMARY.md` when done
</output>
