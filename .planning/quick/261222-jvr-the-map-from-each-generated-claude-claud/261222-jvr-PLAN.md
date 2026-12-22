---
phase: quick-261222-jvr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lib/claude-md-sections.sh
  - scripts/lint.sh
  - scripts/governance/deny-claude-md-managed-edit.sh
  - scripts/governance/test-deny-claude-md-managed-edit.sh
  - scripts/test-lint.sh
  - governance/governed-paths.txt
  - .claude/settings.json
  - scripts/governance/test-check-pr.sh
  - docs/adr/0028-generated-claude-md-sections.md
  - .planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md
files_deleted:
  - .planning/todos/pending/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md
autonomous: true
requirements: [AIDEV-03, AIDEV-06, AIDEV-08, CICD-08, DOC-03]

estimate:
  tokens: 90000
  raw_tokens: 180000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "scripts/lint.sh and scripts/governance/deny-claude-md-managed-edit.sh take the list of sections, the source of each section, the place where its text belongs and the grammar of the GSD markers from scripts/lib/claude-md-sections.sh, and neither keeps a copy of any of them (D-02, D-03, D-04)"
    - "The place where the text of a section belongs is derived from the section's source in one table, so a change of the project row changes both the lint failure and the hook reason: mutation MUT-M makes scripts/test-lint.sh and the hook test fail (D-03)"
    - "A change of the end marker in the shared file changes how the claude-md, claude-md-citations and link-cycles steps and the hook split a CLAUDE.md: mutation MUT-G makes scripts/test-lint.sh and the hook test fail (D-04)"
    - "The hook loads the shared file only for a file named CLAUDE.md, and when the file is missing, empty or fails it asks; it never allows and never stays silent then (D-06, D-07)"
    - "The hook splits a file with the awk splitter of the shared file and keeps no jq parser of the markers, so no second parser and no agreement test exist; it asks when the current or the computed text holds a NUL byte and leaves no temporary directory behind (D-05)"
    - "A shared file that loads but yields an empty or failed splitter program never passes as a file without sections: the splitter fails, the claude-md step fails and the hook asks (D-02, D-05)"
    - "On the current .claude/CLAUDE.md and on every existing case the lint steps and the hook give the same answers and messages as before: no existing line of scripts/test-lint.sh or existing case of the hook test changes, and both pass"
    - "A pull request that changes the shared file needs the governance-approved label, and Claude Code asks before an edit of it (D-01)"
    - "The todo is completed with an Outcome"
  artifacts:
    - path: "scripts/lib/claude-md-sections.sh"
      provides: "The section table, the source and place of each section, the marker grammar and the splitter, sourced by lint.sh and the hook"
      contains: "claude_md_split"
    - path: "scripts/lint.sh"
      provides: "The claude-md, claude-md-citations and link-cycles steps, reading the shared file"
      contains: "lib/claude-md-sections.sh"
    - path: "scripts/governance/deny-claude-md-managed-edit.sh"
      provides: "The CLAUDE.md hook, loading the shared file lazily and failing closed"
      contains: "lib/claude-md-sections.sh"
    - path: "scripts/governance/test-deny-claude-md-managed-edit.sh"
      provides: "The cases of the missing and empty shared file, the empty splitter program, the NUL guard and the temporary directory"
      contains: "a copy without the shared library"
    - path: "scripts/test-lint.sh"
      provides: "The case of an empty splitter program, which fails the claude-md step"
      contains: "a splitter program that is empty"
    - path: "governance/governed-paths.txt"
      provides: "The entry that governs the shared shell libraries"
      contains: "scripts/lib/**"
    - path: ".claude/settings.json"
      provides: "The ask rule of the new entry"
      contains: "Edit(/scripts/lib/**)"
    - path: "scripts/governance/test-check-pr.sh"
      provides: "The boundary case of the shared file"
      contains: "boundary_case scripts/lib/claude-md-sections.sh governed"
    - path: "docs/adr/0028-generated-claude-md-sections.md"
      provides: "The record of the one shared file"
      contains: "quick task 261222-jvr"
    - path: ".planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md"
      provides: "The completed todo"
      contains: "## Outcome"
  key_links:
    - from: "scripts/lint.sh"
      to: "scripts/lib/claude-md-sections.sh"
      via: "sourced at start-up from the directory of lint.sh, never from LINT_ROOT"
      pattern: "lib/claude-md-sections\\.sh"
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/lib/claude-md-sections.sh"
      via: "sourced after the CLAUDE.md name check; a failed load or call asks"
      pattern: "lib/claude-md-sections\\.sh"
    - from: "scripts/lib/claude-md-sections.sh"
      to: "scripts/test-lint.sh"
      via: "the claude-md cases pin the place texts and the five marker faults, so MUT-M and MUT-G fail them"
      pattern: "where it belongs"
    - from: "governance/governed-paths.txt"
      to: ".claude/settings.json"
      via: "checkClaudeAskRules requires one Edit(/{entry}) ask rule per entry"
      pattern: "Edit\\(/scripts/lib/\\*\\*\\)"
---

<objective>
The list of generated sections of `.claude/CLAUDE.md`, the source of each section, the place where its text belongs
and the grammar of the GSD markers are written once, in the sourced file `scripts/lib/claude-md-sections.sh`, and every
reader takes them from there: the `claude-md` and `claude-md-citations` steps and the link-cycles extractor of
`scripts/lint.sh`, and the hook `scripts/governance/deny-claude-md-managed-edit.sh` (work plan unit D1; todo "Write the
CLAUDE.md section map and marker grammar in one sourced file"; ADR-0029 audit T-38, question 2). The decision IDs D-01
to D-08 below are the planning decisions of this plan; no CONTEXT.md exists for a quick task.

The end state:

- The place where the text of a section belongs is derived from the section's source in one table (D-03).
- No reader keeps its own copy of the table or of the marker grammar. The hook drops its jq parser and splits with the
  awk splitter of the shared file, so no second parser and no agreement test are needed (D-04, D-05).
- The hook loads the file only for a file named `CLAUDE.md` and asks when it cannot load or use it (D-06, D-07).
- The lint steps and the hook behave as before on the current `.claude/CLAUDE.md` and on every case of their tests.
- The file follows the shell rules of the repository and is governed by a new entry `scripts/lib/**` (D-01, D-02).
- ADR-0028 records the change and the todo is completed with an Outcome.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- Who writes the generated sections, the `claude-md` step and the hook: ADR-0028; checked by the `claude-md` step and
  the hook.
- One owner for each piece of knowledge: ADR-0029, rule 2; after this plan the owner of the section table and the
  marker grammar is `scripts/lib/claude-md-sections.sh`.
- The governed list, its boundary rule and its cost: `governance/governed-paths.txt` (ADR-0041); the ask rules:
  `.claude/settings.json`, checked by `checkClaudeAskRules`; the label: `scripts/governance/check-pr.sh`.
- The hook protocol (asks when it cannot tell, never allows): ADR-0028 and ADR-0015.
- The shell rules: the Module Design rules of the conventions and the Build Rule on `env -i` in `.claude/CLAUDE.md`;
  checked by the `shellcheck` and `shell-tests` steps of `scripts/lint.sh` and by Spotless.

Purpose: a change of the section list, of a source or of the marker form is made in one place, and both the lint step
and the hook follow it, instead of three copies that only comments keep equal.
Output: three commits on `gsd/phase-4-claude-md-sections`, one per task.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md
@docs/adr/0028-generated-claude-md-sections.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
1. **D-01 The file lives in `scripts/lib/` and a new entry `scripts/lib/**` governs it.** Both readers depend on it:
   an edit to it alone can make the `claude-md` step pass on hand-edited generated text and the hook stay silent, so the
   boundary rule of `governance/governed-paths.txt` puts it on the list. `scripts/governance/` would need no new entry,
   but `scripts/lint.sh` is no governance script, and the next units of the work plan (D2 and D4) add more shared
   libraries of the lint launcher, the doctor and the hooks under `scripts/lib/`; the directory entry governs each of
   them from its first commit, because a library that a governed launcher or hook sources is part of that check. The
   cost, named before the list widens as its header asks: every later edit of a file under `scripts/lib/` asks the
   author, and its pull request needs the `governance-approved` label. This pull request needs the label anyway,
   because `scripts/lint.sh` and the hook are governed. Task 3 adds the entry, its ask rule and a boundary case.
2. **D-02 The contract of the file.** A sourced library like `scripts/governance/governed-paths.sh`: the SPDX line,
   then `# shellcheck shell=bash`, a header comment that names its readers, no shebang, not executable (git mode
   100644), functions only and no state. It runs under bash 3.2 and the awk of macOS, is shellcheck-clean without a
   `disable` directive, and every caller captures each result before using it (`x=$(claude_md_where "$n") || ...`), so
   a failed call never looks like an empty text. Its functions:
   - `claude_md_section_names`: the generated sections, one per line, in the order of the table.
   - `claude_md_source {section}`: the source of a section, or `none` for a section without one and for an unknown name.
   - `claude_md_where {section}`: the place where the text belongs, derived as D-03 says.
   - `claude_md_marker_pattern {start|end} [{section}]`: the ERE of a whole marker line, of any section or of the named
     one; it fails for another kind and for a name outside the name class of the grammar.
   - `claude_md_split {file} {directory} {location prefix} [{outside file}]`: what `claude_md_sections` of lint.sh does
     today (one file per section in an existing directory, the lines outside the sections to the optional file). Status
     0 on success; status 1 on malformed markers, after printing exactly one line, the prefix followed by
     `{line}: {message}` with the five messages of today; status 2 or more when the file cannot be split. It writes
     nothing but the section files and the optional outside file.
   - `claude_md_split_program`: a helper of the splitter that prints its awk program. The splitter captures the
     program first; when the capture fails or yields an empty text, it prints
     `scripts/lib/claude-md-sections.sh: cannot build the splitter program` to standard error and returns 2 without
     running awk. An empty program would make awk exit 0 with no section on either side (the awk of macOS does), which
     would read as a file without managed text: the `claude-md` step would pass and the hook stay silent.
   lint.sh sources it from its own directory (`$SCRIPT_DIR/lib/`), never from `LINT_ROOT`, so a fixture repository or
   a linted tree cannot supply it.
3. **D-03 One table, and the place derived from the source.** Each row holds a section name, its source and a detail.
   The place is the source, followed by the detail in parentheses when the row has one; for a row without a source it
   is the detail; for an unknown name it is the text that `claude_md_where` of lint.sh prints today for one. The rows
   take the texts of today's `claude_md_where` and `claude_md_source` of lint.sh (lines 617-641) verbatim, so every
   place text stays byte for byte what the lint failure and the hook reason print now. One text changes: the source of
   the skills section becomes its place text, because a derived place cannot differ from its source. It shows only in
   the message of a skills section that fell back to GSD's placeholder, which no existing case covers.
4. **D-04 One marker grammar.** The pieces of a marker line (the fixed opening, the name class, the start suffix with
   its optional `source:` text, the end suffix) are each written once in the file, and the patterns, the name extraction
   and the splitter are built from them. The end suffix appears as the literal text `-end -->` exactly once outside
   comments; mutation MUT-G replaces it. A pattern holds no backslash, because `awk -v` processes escapes. The splitter
   runs awk with `LC_ALL=C`, so the lint step and the hook split byte for byte alike whatever the caller's locale. The
   profile strip of the `claude-md` step and the link-cycles extractor take their patterns from
   `claude_md_marker_pattern` through `awk -v` and match them as dynamic regular expressions.
5. **D-05 The hook splits with the shared splitter instead of a jq copy.** The task allows a jq copy only if the hook
   cannot source shell; it is a bash script and can, so the copy goes and no agreement fixture test is needed. jq keeps
   the input checks and the computation of the text the call would leave. Rules of the new flow:
   - One jq run reads the current file once and emits the current text, the computed text (or null when it is not
     computable), an input fault and whether each text holds a NUL byte. Both texts come from that one read, because jq
     replaces invalid UTF-8 with U+FFFD, and two reads could decode differently or see different files. `jq -j` writes
     each text to a file of the hook's temporary directory exactly, trailing newline included.
   - The awk of macOS cuts a line at a NUL byte, so two sections that differ only after one would compare equal. A NUL
     byte in either text therefore asks.
   - The checks keep today's order and messages: malformed current markers ask; an input fault asks; a result that is
     not computable asks when the current text holds a section and is silent otherwise; malformed result markers deny;
     changed sections deny, with the place of each section from `claude_md_where`. Sections are compared with `cmp -s`
     over the sorted union of the names on both sides; a section on one side only is changed.
   - A split that returns 2 or more asks with a reason that names the shared file, so an empty or failed splitter
     program (D-02) asks instead of looking like a file without sections.
   - The temporary directory is made with `mktemp -d "${TMPDIR:-/tmp}/claude-md-guard.XXXXXX"` after the library is
     loaded, and the EXIT trap removes it. The trap string keeps `  fi' EXIT` as its last line, because the test's
     undecided copy inserts its early exit after that line.
6. **D-06 Failing closed means asking.** When the library cannot be loaded, is empty or a call into it fails, the hook
   asks with a reason that names `scripts/lib/claude-md-sections.sh`. The brief said "deny (fail closed), not allow";
   ADR-0028 decides that the hook asks when it cannot tell what a call does and never answers allow, and ADR-0015 and
   the existing EXIT trap and fixed answer of the hook fail closed the same way. A deny would claim that a managed
   section changes when the hook does not know, and would block hand edits outside the markers that an ask lets the
   author confirm. The tests prove the ask for a missing file, an empty file, a failed call and an empty splitter
   program (D-02).
7. **D-07 The hook loads the library lazily.** The load comes right after the check that the file is named `CLAUDE.md`,
   so every other edit leaves after reading the file name, as the cost note of ADR-0028 says. A copy of the hook
   without the library still gives no decision for another file; the test proves it.
8. **D-08 Execution and scope.**
   - `scripts/lint.sh`, everything under `scripts/governance/`, `governance/governed-paths.txt` and `.claude/settings.json`
     are governed, and `scripts/lib/` is after Task 3: edit them only with the Edit and Write tools, so the hooks of
     ADR-0015 can ask the author, and prefer few, larger edits, because each one asks. If the author declines a
     prompt, stop and report. When `spotlessCheck` reports a formatting difference in one of them, apply the printed
     difference with the Edit tool, never with `spotlessApply`, which would write a governed file from a shell.
   - The mutations MUT-M and MUT-G run on a scratch copy of `scripts/`, `.github/workflows/ci.yml` and
     `.claude/settings.json` in `$TMPDIR`, so no governed path is rewritten by a shell and nothing has to be reverted.
     `scripts/test-lint.sh` reads only `ci.yml` outside `scripts/`, and the hook test only `.claude/settings.json`.
     A control run of both tests on the unmutated copy must pass first, and each mutation must fail the case it is
     meant to break, so an unrelated failure cannot satisfy the gate: MUT-M the `test-lint.sh` case
     `claude-md: the output says where the text belongs` and the hook case that checks `WHERE_PROJECT`
     (`an edit inside a section body is denied and names the section, its place and the way to regenerate`); MUT-G
     the `test-lint.sh` case `claude-md: the committed file equals the generated one` and the same hook case, which
     then asks about malformed markers instead of denying. The planner ran this harness at HEAD, mutating both of
     today's copies of the end marker and of the project row in the scratch copy: the control run passed, and each
     mutation failed the named cases (MUT-M exactly one case in each test).
   - `scripts/test-lint.sh` only gains the case of an empty splitter program in Task 2; no existing line of it changes,
     which the deletion count of `git diff --numstat` proves.
   - Every gate counts lines outside comments, takes its base from `git merge-base HEAD origin/main`, and its block
     exits 1 on the first failed check; the last line of each block exits non-zero when the branch changes a path
     outside the plan's list. Run each git command on its own; never touch `.planning/STATE.md`.
   - Out of scope: the list for people in docs/tooling.md, section Lint, which names the sources as ADR-0028 does and
     reads no shell file (ADR-0048 places pages for people there); the split of the lint launcher (D2), the shared
     `gsd.sh` (D4) and the split of `hook-common.sh` (D5); the codebase map, which `/gsd-map-codebase` refreshes at
     the next phase start.
</planning_decisions>

<detector_outcomes>
- API coverage checkpoint (`workflow.api_coverage_gate` is true): the detector ran over the plan body and returned
  `detected: false` with no signals (exit 1, the real negative); the plan integrates no external API, so no COVERAGE.md.
- Assumption-delta checkpoint (`workflow.assumption_delta` is null): `assumption-delta scan 261222-jvr` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, so it does not fire; a quick task has no ROADMAP phase section.
- Schema push gate (`schema_push_detection` is null): skipped; no ORM schema file is in scope.
- Security (`security_enforcement` true, ASVS level 1, block on high): the `<threat_model>` below; no high threat is
  left unmitigated.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: One section table, read by the claude-md step and the hook through the shared file</name>
  <files>scripts/lib/claude-md-sections.sh, scripts/lint.sh, scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh</files>
  <read_first>
    - scripts/lint.sh lines 55-90 (start-up and constants) and 610-645 (the place and source functions), 776-850 (their uses in the claude-md step)
    - scripts/governance/deny-claude-md-managed-edit.sh (whole file, 320 lines)
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 1-30, 95-175 and 300-370
    - scripts/governance/governed-paths.sh lines 1-12 (the header of a sourced library)
    - scripts/governance/ask-governed-edit.sh lines 44-56 (the load pattern)
  </read_first>
  <action>
Wire the one table from the new file through lint.sh and the hook, end to end, with the hook's lazy, fail-closed load
(D-02, D-03, D-06, D-07).

1. Create `scripts/lib/claude-md-sections.sh` with the Write tool as D-02 describes: the SPDX line, the shellcheck
   shell directive, a header comment that names its readers and says it defines functions only, the table of D-03 and
   the functions `claude_md_section_names`, `claude_md_source` and `claude_md_where`. Take the row texts verbatim from
   the case arms of the two functions in lint.sh lines 617-641; the skills source becomes its place text (D-03). The
   section order is the order of the array `CLAUDE_MD_SECTIONS` of lint.sh line 83.
2. In `scripts/lint.sh` (one Edit per region): source the file right after `ROOT` is set, from `$SCRIPT_DIR/lib/`,
   with `# shellcheck source=/dev/null` above it, and on failure print `lint: cannot load
   scripts/lib/claude-md-sections.sh` and exit 1. Delete the array `CLAUDE_MD_SECTIONS` with its comment and the two
   functions with theirs. In `claude_md_check`, capture the section names once with `|| return 1` and use them where
   the array was; capture the fallback source and each place text into a variable with `|| return 1` before printing.
   The printed lines stay byte for byte as they are.
3. In the hook: delete its copy of `claude_md_where`. Right after the line that gives no decision for a file not named
   `CLAUDE.md`, load the file from `$SCRIPT_DIR/../lib/` with the pattern of `ask-governed-edit.sh` lines 51-56
   (`SCRIPT_DIR` resolved with `cd -P`, an empty value on failure); on failure call `ask` with a reason that names
   `scripts/lib/claude-md-sections.sh` and says the hook asks. In the deny of changed sections, capture each place text
   and ask with a reason that names the file when the call fails. Update the header comment: the hook now sources the
   shared file for the section table, still not `hook-common.sh`, and asks when it cannot load or use it.
4. In the hook test: delete the block that compares the place function of the hook with the one of lint.sh, the
   variable `LINT` and the header sentence about that check. Add three cases, each running a copy of the hook through
   `env -i` with the allowlist of the undecided case (`PATH`, `HOME`, `TMPDIR="$TMP/tmp"`) and recording it with
   `check`:
   - `a copy without the shared library asks for an edit inside a section`: the hook copied alone to
     `$TMP/lonely/governance/`, an Edit of `Generated project text.` in `$MAIN`, expected ask with the reason pattern
     `scripts/lib/claude-md-sections\.sh`.
   - `a copy without the shared library gives no decision for a file not named CLAUDE.md`: the same copy, an Edit of
     `$FX/docs/readme.md`, expected none.
   - `a copy with an empty shared library asks for an edit inside a section`: the hook copied to
     `$TMP/empty-lib/governance/` beside an empty `$TMP/empty-lib/lib/claude-md-sections.sh`, the same Edit of `$MAIN`,
     expected ask with the same pattern.
   Change no existing case.
5. Stage the four paths with plain `git add`, each git command on its own, and commit:
   `refactor(quick-261222-jvr): read the CLAUDE.md section table from one sourced file`.
6. Run the verify block on the committed tree (about three minutes; `scripts/test-lint.sh` takes about one). Fix each
   finding at its root, with no suppression, `disable` directive or skipped step, and commit each fix.
  </action>
  <verify>
    <automated>set -o pipefail; L=scripts/lib/claude-md-sections.sh; H=scripts/governance/deny-claude-md-managed-edit.sh; HT=scripts/governance/test-deny-claude-md-managed-edit.sh; MAP=$(grep -hv '^[[:space:]]*#' scripts/lint.sh "$H" | grep -cE 'readonly CLAUDE_MD_SECTIONS=|^claude_md_(where|source)\(\) \{|which this repository cannot edit|What This Is, Core Value and Constraints|describes a person and stays out of the repository'); printf 'table copies in the readers: %s\n' "$MAP"; MODE=$(git ls-files -s -- "$L") || exit 1; HD=$(git diff "$(git merge-base HEAD origin/main)" HEAD -- "$HT") || exit 1; HOUT=$(mise x -- bash "$HT" </dev/null 2>&1); HRC=$?; printf '%s\n' "$HOUT" | tail -n 6; test "$MAP" = 0 && test "$(head -n 1 "$L")" = '# SPDX-License-Identifier: MIT' && test "${MODE%% *}" = 100644 && test "$HRC" = 0 && test "$(printf '%s\n' "$HOUT" | grep -cE '^ok   - a copy (without the shared library asks for an edit inside a section|without the shared library gives no decision for a file not named CLAUDE\.md|with an empty shared library asks for an edit inside a section)$')" -ge 3 && test "$(printf '%s\n' "$HD" | grep -cE '^-.*(run_case|edit_input|write_input|multi_input|WHERE_|TEACHING)')" = 0 && mise x -- bash scripts/test-lint.sh </dev/null && mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles shellcheck </dev/null && mise x -- ./gradlew spotlessCheck --console=plain </dev/null || exit 1
M=$(mktemp -d "${TMPDIR:-/tmp}/jvr-mut.XXXXXX") || exit 1; trap 'rm -rf "$M"' EXIT; mkdir -p "$M/.github/workflows" "$M/.claude" && cp -R scripts "$M/scripts" && cp .github/workflows/ci.yml "$M/.github/workflows/ci.yml" && cp .claude/settings.json "$M/.claude/settings.json" && mise x -- bash "$M/scripts/test-lint.sh" </dev/null >"$M/control-lint.log" 2>&1 && mise x -- bash "$M/scripts/governance/test-deny-claude-md-managed-edit.sh" </dev/null >"$M/control-hook.log" 2>&1 && printf 'control: both tests pass on the unmutated copy\n' || exit 1
sed 's#\.planning/PROJECT\.md#.planning/PROJECT.txt#' scripts/lib/claude-md-sections.sh >"$M/scripts/lib/claude-md-sections.sh" && ! cmp -s scripts/lib/claude-md-sections.sh "$M/scripts/lib/claude-md-sections.sh" && ! mise x -- bash "$M/scripts/test-lint.sh" </dev/null >"$M/mut-m-lint.log" 2>&1 && grep -q '^FAIL - claude-md: the output says where the text belongs' "$M/mut-m-lint.log" && ! mise x -- bash "$M/scripts/governance/test-deny-claude-md-managed-edit.sh" </dev/null >"$M/mut-m-hook.log" 2>&1 && grep -q '^FAIL - an edit inside a section body is denied and names the section, its place and the way to regenerate' "$M/mut-m-hook.log" && printf 'MUT-M fails the named case of both tests\n' || exit 1
git merge-base HEAD origin/main
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-jvr-the-map-from-each-generated-claude-claud' ':(exclude)scripts/lib/claude-md-sections.sh' ':(exclude)scripts/lint.sh' ':(exclude)scripts/governance/deny-claude-md-managed-edit.sh' ':(exclude)scripts/governance/test-deny-claude-md-managed-edit.sh'</automated>
    <!-- table copies outside comments in lint.sh and the hook: [HEAD=10 EXPECT==0 @c96b7a65 GUARD MUTATION: copy the project arm of the place function back into the hook] -->
    <!-- first line of the shared file is the SPDX line: [HEAD=absent EXPECT==present]; its git mode: [HEAD=absent EXPECT==100644 GUARD MUTATION: chmod +x the file before the commit] -->
    <!-- hook test failed cases: [HEAD=0 EXPECT==0 GUARD MUTATION: change the reason of the deny of changed sections, so an existing case fails]; its passed cases: [HEAD=57 EXPECT>=59] -->
    <!-- the three new copy cases that pass: [HEAD=0 EXPECT>=3 GUARD MUTATION: move the load above the CLAUDE.md name check, so the no-decision case fails; or answer no_decision on a failed load, so the missing-file case fails; or use the place text without checking the call, so the empty-file case denies instead of asking] -->
    <!-- removed or changed lines of existing hook cases: [HEAD=0 EXPECT==0 GUARD MUTATION: change the reason pattern of an existing deny case] -->
    <!-- scripts/test-lint.sh failed cases: [HEAD=0 EXPECT==0 GUARD MUTATION: print the place text of a section without its detail, so the project case fails]; it stays unchanged, which the allowlist line enforces -->
    <!-- exit status of the four lint steps and of spotlessCheck: [HEAD=0 EXPECT==0 GUARD MUTATION: leave an unused variable in the shared file, so the shellcheck step fails] -->
    <!-- control run, exit status of both tests on the unmutated copy: [HEAD=absent EXPECT==0 GUARD MUTATION: leave a failing case in the hook test, so the control line exits 1 before any mutation counts] -->
    <!-- MUT-M, named failing cases on the mutated copy (where it belongs in test-lint, the WHERE_PROJECT deny case in the hook test): [HEAD=absent EXPECT==2 GUARD MUTATION: keep a second copy of the project row in the hook, so its named case passes under MUT-M and the line exits 1]; a sed that changes nothing fails the cmp check -->
    <!-- allowlist, exit status of the last line: [HEAD=0 EXPECT==0 GUARD MUTATION: commit a change to scripts/test-lint.sh on the branch]; a failed gate, test, lint step, Spotless run, control run or mutation exits 1 through the first three lines -->
  </verify>
  <done>lint.sh and the hook read the section table from `scripts/lib/claude-md-sections.sh` and keep no copy of it; the
  hook loads it only for a file named `CLAUDE.md` and asks when it is missing, empty or fails; the hook test, the
  unchanged `scripts/test-lint.sh`, the four lint steps and Spotless pass; after a passing control run on a scratch
  copy, MUT-M fails the named case of both tests; the commit is on the branch.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: One marker grammar and one splitter for the lint steps, the link-cycles extractor and the hook</name>
  <files>scripts/lib/claude-md-sections.sh, scripts/lint.sh, scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh, scripts/test-lint.sh</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - scripts/lint.sh lines 645-710 (the awk splitter and its wrapper), 776-782 (the profile strip), 940-952 (the claude-md-citations split), 1220-1245 (the scan of the link-cycles extractor) and 1385-1400 (its awk call)
    - scripts/governance/deny-claude-md-managed-edit.sh lines 120-255 (the jq program) and 255-320 (the flow and the answers)
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 20-100 (the fixtures) and 280-330 (the input cases and the undecided copy)
    - scripts/test-lint.sh lines 225-252 (make_env and run_lint, which reads `$LINT` at each call) and 1079-1110 (the claude-md fault cases)
  </read_first>
  <behavior>
    - A Write that changes a line inside a section only after a NUL byte asks (without the guard the awk of macOS cuts
      both lines at the NUL byte and the hook would be silent).
    - An edit of the hand text of a CLAUDE.md whose section holds a NUL byte asks.
    - A copy of the hook whose shared file loads but prints an empty splitter program asks for an edit inside a
      section, naming the shared file (without the check, `awk ''` exits 0 with no section on either side and the hook
      is silent).
    - A copy of lint.sh whose shared file prints an empty splitter program fails the `claude-md` step with
      `cannot build the splitter program` instead of passing with no sections.
    - No case of the hook test leaves a `claude-md-guard.*` directory in its `TMPDIR`.
    - Every existing case of the hook test and of `scripts/test-lint.sh` gives the same answer and message as before.
  </behavior>
  <action>
Move the marker grammar and the splitter into the shared file and make every reader use them (D-04, D-05).

1. In `scripts/lib/claude-md-sections.sh` add `claude_md_marker_pattern` and `claude_md_split` as D-02 and D-04
   describe. Build the splitter from today's awk program of lint.sh lines 645-710: the same five faults and messages,
   printed as the location prefix followed by `{line}: {message}`; the program text comes from
   `claude_md_split_program` and is passed to awk as an argument, so the splitter writes nothing but the section files
   and the optional outside file; status 1 only from the fault path, any awk failure 2 or more. Capture the program
   before running awk and, when the capture fails or is empty, print the error line of D-02 to standard error and
   return 2.
2. In `scripts/lint.sh`: delete `claude_md_awk_program` and `claude_md_sections` with their comments. The `claude-md`
   step splits the committed file with the prefix `claude-md: $CLAUDE_MD:` and the generated copy with
   `claude-md: generate-claude-md output:`; the `claude-md-citations` step splits with the prefix
   `claude-md: $CLAUDE_MD:` and its outside file. The profile strip and the link-cycles extractor capture their
   patterns from `claude_md_marker_pattern` with `|| return 1` and pass them with `awk -v`; the extractor matches them
   as dynamic regular expressions where it matches the two literal patterns today. Every message stays byte for byte.
3. In the hook, write the new flow of D-05 (one Write of the whole file is one prompt for the author; read it first):
   the jq program loses its `parse` function and emits the texts, the input fault and the two NUL flags; the shell
   makes the temporary directory after the load, splits both texts with `claude_md_split` and the prefix `line `,
   compares the sections and answers. The trap removes the directory and keeps its last line. The ask for a NUL byte
   names the file and says that the hook cannot split a text that holds one. A failed split with status 2 or more, and
   any other failed call into the library, asks with a reason that names `scripts/lib/claude-md-sections.sh`. Every
   other reason stays byte for byte. Update the header comment: the grammar now comes from the shared file, and the
   list of cases that ask gains the NUL byte and the shared file.
4. In the tests, write the cases of `<behavior>` first and see the NUL and empty-program cases fail before steps 1
   and 3. In the hook test, record each of the first three cases below with `check`, which prints `ok   - <name>`
   with no suffix:
   - `a Write that changes a section only after a NUL byte asks`: a Write of `$MAIN` whose content is `MAIN_TEXT` with
     the line `Generated project text.` extended by a NUL byte and one more character (built with jq), expected ask
     with the reason pattern `NUL byte`.
   - `a current file with a NUL byte asks`: a fixture `$FX/nul/CLAUDE.md`, created with `printf` before
     `HASHES_BEFORE`, whose one section holds a line with a NUL byte; an Edit of its hand text; expected ask with the
     same pattern.
   - `a copy whose shared library has an empty splitter program asks for an edit inside a section`: the hook copied to
     `$TMP/empty-program/governance/` beside `$TMP/empty-program/lib/claude-md-sections.sh`, which is the real file
     `$ROOT/scripts/lib/claude-md-sections.sh` followed by the line `claude_md_split_program() { :; }`; run like the
     copies of Task 1; an Edit of `Generated project text.` in `$MAIN`; expected ask with the reason pattern
     `scripts/lib/claude-md-sections\.sh`.
   - `no case leaves a temporary directory of the hook behind`: after every other case and copy, before the fixture
     hash check, no entry named `claude-md-guard.*` exists under `$TMP/tmp`; record it with the passed and failed
     counters as the registration check does, printing `ok   - ` and the name with no suffix when it passes.
   In `scripts/test-lint.sh`, after the `claude_md_bad` cases, add one case that only adds lines: copy `$LINT` to
   `$TMP/empty-program/scripts/lint.sh` and write beside it `lib/claude-md-sections.sh`, the real
   `$SCRIPT_DIR/lib/claude-md-sections.sh` followed by the same line; make a fresh environment with `make_env`, point
   `LINT` at the copy for one `run_lint "$D" claude-md` and restore it, then
   `assert_code "claude-md: a splitter program that is empty fails the step" 1` and
   `assert_out "claude-md: a splitter program that is empty names the shared file" 'cannot build the splitter program'`.
   Change no existing case or line of either test.
5. Stage the five paths with plain `git add`, each git command on its own, and commit:
   `refactor(quick-261222-jvr): split CLAUDE.md with one marker grammar in the shared file`.
6. Run the verify block on the committed tree (about six minutes: a control run and two mutations of both tests). Fix
   each finding at its root and commit each fix.
  </action>
  <verify>
    <automated>set -o pipefail; L=scripts/lib/claude-md-sections.sh; H=scripts/governance/deny-claude-md-managed-edit.sh; HT=scripts/governance/test-deny-claude-md-managed-edit.sh; MAP=$(grep -hv '^[[:space:]]*#' scripts/lint.sh "$H" | grep -cE 'readonly CLAUDE_MD_SECTIONS=|^claude_md_(where|source)\(\) \{|which this repository cannot edit|What This Is, Core Value and Constraints|describes a person and stays out of the repository'); GRAM=$(grep -hv '^[[:space:]]*#' scripts/lint.sh "$H" | grep -cF '!-- GSD:'); PARSER=$(grep -hv '^[[:space:]]*#' scripts/lint.sh "$H" | grep -cE '^def parse:|^claude_md_awk_program\(\) \{|^claude_md_sections\(\) \{'); ENDS=$(grep -v '^[[:space:]]*#' "$L" | grep -o -- '-end -->' | wc -l | tr -d ' '); printf 'table copies %s, grammar copies %s, parsers %s, end suffixes in the shared file %s\n' "$MAP" "$GRAM" "$PARSER" "$ENDS"; HD=$(git diff "$(git merge-base HEAD origin/main)" HEAD -- "$HT") || exit 1; TNUM=$(git diff --numstat "$(git merge-base HEAD origin/main)" HEAD -- scripts/test-lint.sh) || exit 1; printf 'test-lint.sh added and deleted lines: %s\n' "$TNUM"; HOUT=$(mise x -- bash "$HT" </dev/null 2>&1); HRC=$?; printf '%s\n' "$HOUT" | tail -n 6; TOUT=$(mise x -- bash scripts/test-lint.sh </dev/null 2>&1); TRC=$?; printf '%s\n' "$TOUT" | tail -n 3; test "$MAP" = 0 && test "$GRAM" = 0 && test "$PARSER" = 0 && test "$ENDS" -eq 1 && test "$HRC" = 0 && test "$(printf '%s\n' "$HOUT" | grep -cE '^ok   - (a copy (without the shared library asks for an edit inside a section|without the shared library gives no decision for a file not named CLAUDE\.md|with an empty shared library asks for an edit inside a section|whose shared library has an empty splitter program asks for an edit inside a section)|a Write that changes a section only after a NUL byte asks|a current file with a NUL byte asks|no case leaves a temporary directory of the hook behind)$')" -ge 7 && test "$(printf '%s\n' "$HD" | grep -cE '^-.*(run_case|edit_input|write_input|multi_input|WHERE_|TEACHING)')" = 0 && test "$(printf '%s\n' "$TNUM" | cut -f2)" = 0 && test "$(printf '%s\n' "$TNUM" | cut -f1)" -ge 1 && test "$TRC" = 0 && test "$(printf '%s\n' "$TOUT" | grep -cE '^ok   - claude-md: a splitter program that is empty (fails the step: exit 1|names the shared file: output matches cannot build the splitter program)$')" -ge 2 && mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles shellcheck </dev/null && mise x -- ./gradlew spotlessCheck --console=plain </dev/null || exit 1
M=$(mktemp -d "${TMPDIR:-/tmp}/jvr-mut.XXXXXX") || exit 1; trap 'rm -rf "$M"' EXIT; mkdir -p "$M/.github/workflows" "$M/.claude" && cp -R scripts "$M/scripts" && cp .github/workflows/ci.yml "$M/.github/workflows/ci.yml" && cp .claude/settings.json "$M/.claude/settings.json" && mise x -- bash "$M/scripts/test-lint.sh" </dev/null >"$M/control-lint.log" 2>&1 && mise x -- bash "$M/scripts/governance/test-deny-claude-md-managed-edit.sh" </dev/null >"$M/control-hook.log" 2>&1 && printf 'control: both tests pass on the unmutated copy\n' || exit 1
sed 's#-end -->#-stop -->#' scripts/lib/claude-md-sections.sh >"$M/scripts/lib/claude-md-sections.sh" && ! cmp -s scripts/lib/claude-md-sections.sh "$M/scripts/lib/claude-md-sections.sh" && ! mise x -- bash "$M/scripts/test-lint.sh" </dev/null >"$M/mut-g-lint.log" 2>&1 && grep -q '^FAIL - claude-md: the committed file equals the generated one' "$M/mut-g-lint.log" && ! mise x -- bash "$M/scripts/governance/test-deny-claude-md-managed-edit.sh" </dev/null >"$M/mut-g-hook.log" 2>&1 && grep -q '^FAIL - an edit inside a section body is denied and names the section, its place and the way to regenerate' "$M/mut-g-hook.log" && printf 'MUT-G fails the named case of both tests\n' || exit 1
sed 's#\.planning/PROJECT\.md#.planning/PROJECT.txt#' scripts/lib/claude-md-sections.sh >"$M/scripts/lib/claude-md-sections.sh" && ! cmp -s scripts/lib/claude-md-sections.sh "$M/scripts/lib/claude-md-sections.sh" && ! mise x -- bash "$M/scripts/test-lint.sh" </dev/null >"$M/mut-m-lint.log" 2>&1 && grep -q '^FAIL - claude-md: the output says where the text belongs' "$M/mut-m-lint.log" && ! mise x -- bash "$M/scripts/governance/test-deny-claude-md-managed-edit.sh" </dev/null >"$M/mut-m-hook.log" 2>&1 && grep -q '^FAIL - an edit inside a section body is denied and names the section, its place and the way to regenerate' "$M/mut-m-hook.log" && printf 'MUT-M fails the named case of both tests\n' || exit 1
git merge-base HEAD origin/main
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-jvr-the-map-from-each-generated-claude-claud' ':(exclude)scripts/lib/claude-md-sections.sh' ':(exclude)scripts/lint.sh' ':(exclude)scripts/governance/deny-claude-md-managed-edit.sh' ':(exclude)scripts/governance/test-deny-claude-md-managed-edit.sh' ':(exclude)scripts/test-lint.sh'</automated>
    <!-- table copies outside comments in lint.sh and the hook: [HEAD=10 EXPECT==0 @c96b7a65] -->
    <!-- marker grammar copies outside comments in lint.sh and the hook: [HEAD=10 EXPECT==0 @c96b7a65 GUARD MUTATION: put the literal start pattern back into the profile strip] -->
    <!-- splitter and jq parser definitions in lint.sh and the hook: [HEAD=3 EXPECT==0 @c96b7a65 GUARD MUTATION: keep the jq parse function in the hook] -->
    <!-- end suffix literal outside comments in the shared file: [HEAD=absent EXPECT==1 GUARD MUTATION: write the end suffix twice, once per pattern] -->
    <!-- hook test failed cases: [HEAD=0 EXPECT==0 GUARD MUTATION: change the reason of the ask for malformed markers, so an existing case fails]; its passed cases, the 59 of Task 1 plus the four cases of this task: [HEAD=57 EXPECT>=63] -->
    <!-- the seven new hook cases that pass: [HEAD=0 EXPECT>=7 GUARD MUTATION: drop the NUL check of the computed text, so the Write case is silent with the awk of macOS; or drop the NUL check of the current text, so the fixture case is silent; or drop the empty-program check of the splitter, so the empty-program copy is silent; or drop the removal from the EXIT trap, so a directory is left] -->
    <!-- test-lint.sh deleted lines since the merge base: [HEAD=0 EXPECT==0 GUARD MUTATION: change the expected message of an existing claude_md_bad case]; its added lines: [HEAD=0 EXPECT>=1] -->
    <!-- the two new test-lint expectations that pass, matched with the suffix that pass() gets from assert_code and assert_out: [HEAD=0 EXPECT>=2 GUARD MUTATION: drop the empty-program check of the splitter, so the step passes with no sections and both expectations fail] -->
    <!-- removed or changed lines of existing hook cases: [HEAD=0 EXPECT==0 GUARD MUTATION: change the reason pattern of the malformed-markers case] -->
    <!-- scripts/test-lint.sh failed cases: [HEAD=0 EXPECT==0 GUARD MUTATION: drop the end check of the splitter, so the unterminated case fails]; exit status of the four lint steps and of spotlessCheck: [HEAD=0 EXPECT==0 GUARD MUTATION: pass the label instead of the location prefix to the splitter, so the five fault cases of test-lint fail] -->
    <!-- control run, exit status of both tests on the unmutated copy: [HEAD=absent EXPECT==0 GUARD MUTATION: leave a failing case in test-lint.sh, so the control line exits 1 before any mutation counts] -->
    <!-- MUT-G, named failing cases (the committed-file case of test-lint, the WHERE_PROJECT deny case of the hook test): [HEAD=absent EXPECT==2 GUARD MUTATION: keep the jq parser in the hook, so its named case passes under MUT-G and the line exits 1] -->
    <!-- MUT-M, named failing cases (where it belongs in test-lint, the WHERE_PROJECT deny case of the hook test): [HEAD=absent EXPECT==2 GUARD MUTATION: keep a second copy of the project row in lint.sh, so the test-lint case passes under MUT-M and the line exits 1]; a sed that changes nothing fails the cmp check -->
    <!-- allowlist, exit status of the last line: [HEAD=0 EXPECT==0 GUARD MUTATION: commit a change to .github/workflows/ci.yml on the branch]; a failed gate, test, control run or mutation exits 1 through the first four lines -->
  </verify>
  <done>The marker grammar and the splitter exist once, in `scripts/lib/claude-md-sections.sh`; the `claude-md` and
  `claude-md-citations` steps, the profile strip, the link-cycles extractor and the hook use them, and the hook has no
  jq parser; an empty or failed splitter program fails the `claude-md` step and makes the hook ask; the hook asks on a
  NUL byte and leaves no temporary directory; the hook test with its seven new cases, `scripts/test-lint.sh` with its
  one added case and no changed line, the four lint steps and Spotless pass; after a passing control run, MUT-G and
  MUT-M each fail the named case of both tests.</done>
</task>

<task type="auto">
  <name>Task 3: Govern the shared file, record the change in ADR-0028 and close the todo</name>
  <files>governance/governed-paths.txt, .claude/settings.json, scripts/governance/test-check-pr.sh, docs/adr/0028-generated-claude-md-sections.md, .planning/todos/pending/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md, .planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md</files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - governance/governed-paths.txt lines 1-35 (format, boundary rule, cost) and 270-295 (the lint launcher block)
    - .claude/settings.json lines 30-100 (permissions.ask)
    - scripts/governance/test-check-pr.sh lines 860-895 (boundary_case and its neighbours)
    - docs/adr/0028-generated-claude-md-sections.md lines 100-164
    - .planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md (an Outcome)
  </read_first>
  <action>
Govern the file (D-01), record the change and close the todo. Every file of this task but the todo is governed or
documents a decision: use the Edit tool for each.

1. `governance/governed-paths.txt`: after the block of the lint launcher (`scripts/lint.sh`), add a blank line, a
   comment of two or three lines and the entry `scripts/lib/**`. The comment says that `scripts/lint.sh` and the hooks
   under `scripts/governance/` source the shared shell libraries there, so an edit to one alone changes what those
   checks evaluate, and names `scripts/lib/claude-md-sections.sh`, which holds the section table and the marker grammar
   of the `claude-md`, `claude-md-citations` and `link-cycles` steps and of the CLAUDE.md hook (ADR-0028).
2. `.claude/settings.json`: add `"Edit(/scripts/lib/**)",` to `permissions.ask` after `"Edit(/scripts/lint.sh)",`.
3. `scripts/governance/test-check-pr.sh`: after the line `boundary_case scripts/apply-github-settings.sh governed`,
   add the comment `# The shared shell libraries that lint.sh and the hooks source are governed.` and the line
   `boundary_case scripts/lib/claude-md-sections.sh governed`.
4. `docs/adr/0028-generated-claude-md-sections.md`:
   - Replace the Good bullet of Consequences that begins `Good, because the same map of "where the text belongs"`
     (two lines) with: `Good, because one map of "where the text belongs", in scripts/lib/claude-md-sections.sh, feeds
     the lint failure and the hook reason.` (the path in backticks, wrapped at 120 columns).
   - Replace the Bad bullet of the hook option that begins `Bad, because there is one more hook to keep in step with
     the lint step` (two lines) with: `Bad, because there is one more hook to keep in step with the lint step; both read
     the section map and the marker grammar from one sourced file, which keeps them in step.`
   - Add before the Revisit bullet of More Information: `Updated on 2026-12-22 (quick task 261222-jvr): no decision
     changed. The list of sections, the place where the text of each belongs, derived from its source, and the grammar
     of the markers live in one sourced file, scripts/lib/claude-md-sections.sh, which the claude-md,
     claude-md-citations and link-cycles steps of scripts/lint.sh and the hook read (ADR-0029, rule 2). The hook splits
     a file with the awk splitter of that file instead of a jq copy, loads it only for a file named CLAUDE.md, and asks
     when it cannot load or use it or when a text holds a NUL byte. The entry scripts/lib/** of
     governance/governed-paths.txt governs it.` Put paths, step names, `awk` and `jq` in backticks, link ADR-0029 as
     `[ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md)`, and wrap at 120 columns.
5. Close the todo: resolve `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n
   's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"; test -f "$T"`, then run
   `node "$T" todo complete 2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md`. Append with
   the Edit tool, after the todo's last line, a blank line, `## Outcome`, a blank line and this paragraph, wrapped at
   120 columns: Done in quick task 261222-jvr (2026-12-22) on the branch `gsd/phase-4-claude-md-sections`.
   `scripts/lib/claude-md-sections.sh` holds the one table of the generated sections, with the place where the text of
   each belongs derived from its source, and the one grammar of the GSD markers with the splitter built on it. The
   `claude-md`, `claude-md-citations` and `link-cycles` steps of `scripts/lint.sh` and the hook
   `scripts/governance/deny-claude-md-managed-edit.sh` source it. The hook keeps no jq parser, so no agreement test of
   two parsers is needed; it loads the file only for a file named `CLAUDE.md` and asks when it cannot load or use it.
   The entry `scripts/lib/**` of `governance/governed-paths.txt` governs the file. The plan and the summary are in
   `.planning/quick/261222-jvr-the-map-from-each-generated-claude-claud/`.
6. Stage the six paths of `<files>` with plain `git add`, each git command on its own (the pending path stages its
   deletion, because the GSD commit helper drops deletions, UP-0033), never `.planning/STATE.md`. Commit:
   `chore(quick-261222-jvr): govern scripts/lib and record the shared CLAUDE.md section file`.
7. Run the verify block on the committed tree. The full `scripts/lint.sh` takes about six minutes (its `shell-tests`
   step about five): wait for it as `verify-before-commit` says. Qodana does not run, because no Kotlin or Gradle file
   changes. Fix each finding at its root and commit each fix.
8. Write the SUMMARY with the decisions D-01 to D-08, the HEAD and final values of every gate and the output of both
   mutations; do not commit it.
  </action>
  <verify>
    <automated>TD=2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md; A=docs/adr/0028-generated-claude-md-sections.md; test "$(grep -cx 'scripts/lib/\*\*' governance/governed-paths.txt)" -ge 1 && test "$(grep -c '^boundary_case scripts/lib/claude-md-sections\.sh governed$' scripts/governance/test-check-pr.sh)" -ge 1 && test "$(grep -c 'quick task 261222-jvr' "$A")" -ge 1 && test "$(grep -c 'comparing test\|compares the two copies' "$A")" = 0 && test -f ".planning/todos/completed/$TD" && test ! -e ".planning/todos/pending/$TD" && test "$(grep -c '^## Outcome$' ".planning/todos/completed/$TD")" -ge 1 && mise x -- bash scripts/governance/test-check-pr.sh </dev/null && mise x -- ./gradlew checkClaudeAskRules checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain </dev/null && mise x -- scripts/lint.sh </dev/null || exit 1
git merge-base HEAD origin/main
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-jvr-the-map-from-each-generated-claude-claud' ':(exclude)scripts/lib/claude-md-sections.sh' ':(exclude)scripts/lint.sh' ':(exclude)scripts/governance/deny-claude-md-managed-edit.sh' ':(exclude)scripts/governance/test-deny-claude-md-managed-edit.sh' ':(exclude)scripts/test-lint.sh' ':(exclude)governance/governed-paths.txt' ':(exclude).claude/settings.json' ':(exclude)scripts/governance/test-check-pr.sh' ':(exclude)docs/adr/0028-generated-claude-md-sections.md' ':(exclude).planning/todos/pending/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md' ':(exclude).planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md'</automated>
    <!-- governed entry: [HEAD=0 EXPECT>=1 @c96b7a65]; the boundary case: [HEAD=0 EXPECT>=1 @c96b7a65 GUARD MUTATION: drop the entry, so the boundary case fails in test-check-pr.sh] -->
    <!-- exit status of checkClaudeAskRules: [HEAD=0 EXPECT==0 GUARD MUTATION: drop the new ask rule, so the task fails on an entry without its rule] -->
    <!-- ADR-0028 update bullet: [HEAD=0 EXPECT>=1 @c96b7a65]; the two sentences about the old check of two copies: [HEAD=2 EXPECT==0 @c96b7a65] -->
    <!-- completed todo file: [HEAD=absent EXPECT==present]; pending todo file: [HEAD=present EXPECT==absent]; its Outcome heading: [HEAD=absent EXPECT>=1] -->
    <!-- test-check-pr.sh failed cases: [HEAD=0 EXPECT==0 GUARD MUTATION: drop the entry, so the new boundary case fails]; its passed cases: [HEAD=176 EXPECT>=177] -->
    <!-- exit status of the Gradle checks and of the full lint run: [HEAD=0 EXPECT==0 GUARD MUTATION: drop the new ask rule, so checkClaudeAskRules fails]; the shell-tests step runs every test with the decoy environment -->
    <!-- allowlist, exit status of the last line: [HEAD=0 EXPECT==0 GUARD MUTATION: commit a change to governance/gsd-version on the branch] -->
  </verify>
  <done>`scripts/lib/**` is a governed entry with its ask rule and a boundary case, ADR-0028 records the shared file and
  no longer speaks of a check of two copies, the todo is completed with its Outcome, `test-check-pr.sh`,
  `checkClaudeAskRules`, `checkAdrs`, both architecture suites, Spotless and the full `mise x -- scripts/lint.sh` pass,
  and the SUMMARY is written.</done>
</task>

</tasks>

<source_audit>
| Source item (task description, todo, work plan unit D1, orchestrator context, planner contributions) | Plan coverage |
|---|---|
| GOAL: the map and the marker grammar are written once, in one sourced shell file | D-02, D-03, D-04; Task 1 step 1, Task 2 step 1 |
| GOAL: every reader takes them from there: the claude-md step, the link-cycles extractor, the hook | Task 1 steps 2-3, Task 2 steps 2-3 (claude-md-citations and the profile strip too); the table, grammar and parser gates at 0 |
| GOAL: the "where" map is derived from the "source" map | D-03; Task 1 step 1; MUT-M |
| GOAL: no reader keeps its own copy of the map or of the marker pattern | The table and grammar gates of Tasks 1 and 2 |
| GOAL: the jq copy stays only with a shared fixture test, if the hook cannot source shell | D-05: the hook sources shell, so the jq parser goes and no agreement test is needed; the parser gate |
| GOAL: behaviour unchanged on the current CLAUDE.md and every existing case | `scripts/test-lint.sh` unchanged in Task 1 (allowlist) and only one case added in Task 2 (no deleted line, numstat gate), passing; no existing hook case changed (diff gate); the lint steps on the real file; D-03 names the one message change (skills fallback, no case) |
| GOAL: the shell rules (bash 3.2, shellcheck-clean, SPDX, no failed read that looks empty) | D-02; the SPDX and mode gates; the shellcheck step; captured calls in Task 1 step 2 and Task 2 step 2 |
| GOAL: covered by the shell tests, started with env -i | Both readers' tests exercise every function of the file through `env -i`; the new hook cases run copies with the allowlist (Task 1 step 4) |
| GOAL: the todo is completed with an Outcome | Task 3 step 5; the todo gates |
| Proof: `mise x -- scripts/lint.sh` passes every step | Task 3 verify (full run); Tasks 1 and 2 run claude-md, claude-md-citations, link-cycles and shellcheck |
| Proof: the hook's test and `scripts/test-lint.sh` pass | Every task's verify |
| Proof: a mutation of the grammar or of one map entry fails both the lint step and the hook test | MUT-G and MUT-M in Task 2 (MUT-M also in Task 1), on scratch copies after a passing control run, each required to fail the named case it targets (D-08) |
| Plan checker advisory 1: an empty or failed splitter program must not read as a file without sections | D-02 (the splitter returns 2 and names the file), D-05 (the hook asks); Task 2 step 1, the empty-program hook case and the test-lint case of step 4 |
| Plan checker advisory 2: mutation gates need a control run and named failing cases | D-08; the control and mutation lines of the Task 1 and Task 2 verify blocks |
| The hook is governed, so the pull request needs the label | D-01; the ship step of the orchestrator |
| Orchestrator: choose the location by what protects it, record it, add a governed entry if needed | D-01; Task 3 steps 1-3 |
| Orchestrator: a failure to source the file fails closed, proven by a test | D-06 (ask, per ADR-0028 and ADR-0015); Task 1 step 4, three cases |
| Orchestrator: every gate exits non-zero on failure; each guarded failure has a named mutation | The verify blocks (`|| exit 1`, allowlist last line) and their GUARD MUTATION notes |
| Orchestrator: governed paths edited with the Edit and Write tools only | D-08; the actions of every task |
| Orchestrator: one plan, 2-3 tasks, tracer first; sonnet executor in a worktree; STATE.md untouched; merge-base; rg with stdin closed | Task 1 `type="tracer"`, three tasks; D-08; no gate uses rg |
| REQ AIDEV-03, AIDEV-06, AIDEV-08, CICD-08, DOC-03 | AIDEV-03: the guards of the committed `.claude/CLAUDE.md`; AIDEV-06: the governed entry and its label; AIDEV-08: the ask rule; CICD-08: the new script is shellchecked and formatted; DOC-03: the ADR-0028 update |
| Planner contributions | `<detector_outcomes>` |
| The list for people in docs/tooling.md, section Lint | Out of scope (D-08): a page for people under ADR-0048, which names the sources as ADR-0028 does and reads no shell file |
| Work plan units D2, D4, D5 | Out of scope (D-08): later units; D-01 prepares `scripts/lib/` for D2 and D4 |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| shared file to the claude-md step and the hook | An edit to `scripts/lib/claude-md-sections.sh` alone changes what both checks evaluate |
| agent tool call to the hook | The tool input and the edited file are untrusted; the hook must not let a managed-section change through |
| hook to the Claude Code permission decision | A silent hook lets the normal permission flow decide; only ask and deny stop the call |
| lint launcher to the linted tree | `LINT_ROOT` points at a tree whose files the step reads; code must not come from it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-jvr-01 | Tampering | `scripts/lib/claude-md-sections.sh` edited so that the claude-md step passes or the hook stays silent | high | mitigate | D-01: the entry `scripts/lib/**`, its ask rule (`checkClaudeAskRules`) and a boundary case in `test-check-pr.sh`, so the change needs the label and an author prompt (Task 3) |
| T-jvr-02 | Elevation of privilege | the hook fails open when the shared file is missing, empty or broken | high | mitigate | D-06, D-07: a failed load and every failed call ask; the EXIT trap asks on any undecided exit; the three copy cases of Task 1 and the empty-program cases of Task 2 prove it; an empty or failed splitter program fails the split with status 2 (D-02), so it neither passes the `claude-md` step nor silences the hook |
| T-jvr-03 | Tampering | a NUL byte hides a change of a managed section from the awk splitter | medium | mitigate | D-05: a NUL byte in either text asks; two cases of Task 2 with guard mutations |
| T-jvr-04 | Tampering | the two texts decode differently (invalid UTF-8) or come from two reads of a changing file | low | mitigate | D-05: one jq read emits both texts |
| T-jvr-05 | Information disclosure | copies of CLAUDE.md text left in `TMPDIR` | low | mitigate | D-05: the EXIT trap removes the directory; the leftover case of Task 2 |
| T-jvr-06 | Tampering | lint.sh loads the shared file from the linted tree | low | mitigate | D-02: it sources from its own directory, never from `LINT_ROOT` |
| T-jvr-07 | Denial of service | the hook slows every file-tool edit | low | mitigate | D-07: the library loads only for a file named CLAUDE.md, after the name check |
| T-jvr-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package, so no legitimacy checkpoint is needed |
</threat_model>

<verification>
- Task 1: no table copy is left in lint.sh or the hook; the shared file has the SPDX line and mode 100644; the hook
  test passes with its three copy cases and unchanged existing cases; `scripts/test-lint.sh`, four lint steps and
  Spotless pass; after a passing control run, MUT-M fails the named case of both tests.
- Task 2: no grammar copy or parser is left in lint.sh or the hook, the end suffix is written once; an empty splitter
  program fails the split; the hook test passes with seven new cases and `scripts/test-lint.sh` with one added case and
  no changed line; four lint steps and Spotless pass; after a passing control run, MUT-G and MUT-M each fail the named
  case of both tests.
- Task 3: the entry, the boundary case, the ADR update and the completed todo exist; `test-check-pr.sh`, the Gradle
  checks and the full lint run pass; the branch changes no path outside the plan's list.
</verification>

<success_criteria>
- One file, `scripts/lib/claude-md-sections.sh`, owns the section table, the derived place texts and the marker
  grammar, and lint.sh and the hook keep no copy of them.
- A mutation of the grammar or of one table row fails the case it targets in both `scripts/test-lint.sh` and the hook
  test, and an empty splitter program fails the `claude-md` step and makes the hook ask.
- `mise x -- scripts/lint.sh` passes every step; the hook test, `scripts/test-lint.sh` and `test-check-pr.sh` pass.
- The file is governed, ADR-0028 records the change, and the todo is completed with an Outcome; `.planning/STATE.md` is
  unchanged on the branch.
</success_criteria>

<output>
Create `.planning/quick/261222-jvr-the-map-from-each-generated-claude-claud/261222-jvr-SUMMARY.md` when done
</output>
