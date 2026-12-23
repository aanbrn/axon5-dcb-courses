---
phase: quick-261223-cbe
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/check-coming-from-aggregates.sh
  - scripts/adr/test-check-coming-from-aggregates.sh
  - docs/templates/adr.md
  - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
  - .planning/PROJECT.md
  - .planning/ROADMAP.md
  - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
  - .planning/todos/completed/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md
files_deleted:
  - scripts/adr/shape-check.sh
  - scripts/adr/test-shape-check.sh
  - .planning/todos/pending/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 25000
  raw_tokens: 50000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "A writer who follows docs/templates/adr.md runs `scripts/adr/check-coming-from-aggregates.sh <ADR file>` from the repository root and gets the same checks, output lines, last line (`shape: PASS` or `shape: FAIL (<count>)`) and exit codes as before the rename; the six ADRs that hold a `### Coming from aggregates` subsection (0020, 0021, 0023, 0024, 0026, 0039) pass"
    - "The script and its shell test carry the new name as git renames with mode 100755; the test runs the script by its new name, proves that the usage line names it, still starts it with `env -i` and BASE_ENV, and passes all 72 cases under /bin/bash"
    - "docs/templates/adr.md (the date bullet and the Coming from aggregates paragraph), ADR-0044, the Key Decisions row of .planning/PROJECT.md, the Cross-Cutting Conventions row of .planning/ROADMAP.md and the breadcrumb of seed SEED-261201-dw3 cite `scripts/adr/check-coming-from-aggregates.sh`, and nothing else in those files changes apart from the line breaks of the edited paragraphs and, in ADR-0044, the front matter date and one dated note"
    - "ADR-0044 carries the commit day as its front matter date and one note under More Information, right before the Decisions line, that says no decision changed and names the script by its new name only"
    - "No current tracked file names the old script; only the planning history keeps it (phases, quick, quick-batches, debug, notes, completed todos, the Phase 3 plan list of .planning/ROADMAP.md and .planning/STATE.md, which the batch coordinator owns)"
    - "The todo is in .planning/todos/completed/ with an Outcome, closed through the GSD todo verb, and .planning/STATE.md is not edited"
    - "The full `mise x -- scripts/lint.sh`, checkAdrs, spotlessCheck and both architecture suites pass; no Kotlin or Gradle file changes, so Qodana does not run"
  artifacts:
    - path: "scripts/adr/check-coming-from-aggregates.sh"
      provides: "The check of the `### Coming from aggregates` subsection of an ADR, under a name that states its one purpose"
      contains: "usage: check-coming-from-aggregates.sh <ADR file> [<base commit>]"
    - path: "scripts/adr/test-check-coming-from-aggregates.sh"
      provides: "The 72 self-contained cases of the check, next to it under the shell-test naming convention"
      contains: "SCRIPT=\"$SCRIPT_DIR/check-coming-from-aggregates.sh\""
    - path: "docs/templates/adr.md"
      provides: "The ADR template that tells a writer how to run the check"
      contains: "`scripts/adr/check-coming-from-aggregates.sh <ADR file>`, run from the repository root"
    - path: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      provides: "The clarity decision that keeps the check because it judges by fixed rules, with the dated note of the rename"
      contains: "(quick task 261223-cbe): no decision changed."
    - path: ".planning/todos/completed/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "docs/templates/adr.md"
      to: "scripts/adr/check-coming-from-aggregates.sh"
      via: "the Coming from aggregates paragraph of the template comment tells the writer to run the check on the ADR file from the repository root"
      pattern: "scripts/adr/check-coming-from-aggregates.sh <ADR file>"
    - from: "scripts/adr/test-check-coming-from-aggregates.sh"
      to: "scripts/adr/check-coming-from-aggregates.sh"
      via: "SCRIPT is the check next to the test, which every case starts with env -i and BASE_ENV"
      pattern: "SCRIPT_DIR/check-coming-from-aggregates.sh"
    - from: "scripts/lint/shell-tests-and-isolation.sh"
      to: "scripts/adr/test-check-coming-from-aggregates.sh"
      via: "the step lists the tests with git ls-files over the pattern scripts/*/test-*.sh, so the renamed test joins the Lint job with no edit of scripts/lint.sh or a workflow"
      pattern: "scripts/\\*/test-\\*.sh"
    - from: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      to: "scripts/adr/check-coming-from-aggregates.sh"
      via: "the clarity decision names the check that stays because it judges by fixed rules"
      pattern: "check-coming-from-aggregates.sh` stays"
---

<objective>
Give the ADR subsection check a name that states its one purpose. `scripts/adr/shape-check.sh` checks one subsection,
`### Coming from aggregates`, but its name promises a check of the whole shape of an ADR (ADR-0029, question 4 of
Confirmation; audit finding T-52). The script and its shell test become `scripts/adr/check-coming-from-aggregates.sh`
and `scripts/adr/test-check-coming-from-aggregates.sh`, every current text that cites the script cites the new name,
and only the planning history keeps the old one.

Purpose: a writer of an ADR, a reviewer and an agent find the check by what it checks, and the template's instruction
keeps working. The behaviour, the output and the exit codes do not change.
Output: the renamed script and test, the repointed citations in the template, ADR-0044 and three planning texts, and the
completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md
@.claude/skills/verify-before-commit/SKILL.md

No CONTEXT.md exists for a quick item. The planning decisions below are the decisions of this plan, measured at HEAD
7428d255 of the branch `gsd/phase-4-script-cohesion` (quick batch 261223-cbb). The planner was asked to load no domain
skill; this item touches no Kotlin, Axon or DCB code.
</context>

<!-- planner-discipline-allow: shape-check -->
<!-- planner-discipline-allow: .planning/STATE.md -->

<planning_decisions>
1. **A pure rename.** Only names change. The checks, their order and names, every output line, the last line
   `shape: PASS` or `shape: FAIL (<count>)` and the exit codes 0, 1 and 2 stay, so a writer who runs the check sees what
   the template describes. The first header line of the script ("Shape check for an ADR with a
   `### Coming from aggregates` subsection") stays: it describes a check of an ADR that holds the subsection and names
   no file. In the script exactly two lines change, the `# Usage:` line of the header (line 5) and the `echo "usage:`
   line (line 22). In the test the header comment (lines 3-11) is reflowed around the new name with its words unchanged,
   the `SCRIPT=` line (line 15) and the usage assertion (line 313) change, and every case stays byte-identical. The test
   still starts the script with `env -i` and its BASE_ENV allowlist, as the Build Rules of `.claude/CLAUDE.md` require
   (the owner of the isolation rule).
2. **Rename with git.** `scripts/adr/**` is not a governed path, so `git mv` renames both files and keeps mode 100755;
   the content edits then use the Edit tool. The `shell-tests-and-isolation` step of `scripts/lint.sh` lists the tests
   with `git ls-files -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'`, so the renamed test joins the Lint job with no edit
   of `scripts/lint.sh` or of a workflow. This item does not touch `scripts/lint.sh`, so it needs no ordering with
   sibling 261223-cbc, and `depends_on` is empty.
3. **Current texts and history.** At planning, `git grep -l -F` for the old name outside the planning history found
   seven files: the script, its test, `docs/templates/adr.md` (lines 19 and 43), ADR-0044 (line 61),
   `.planning/PROJECT.md` (line 117, a Key Decisions row), the breadcrumb of seed SEED-261201-dw3 (line 46) and this
   item's pending todo. `.planning/ROADMAP.md` holds it twice: line 387 (the DOC-03 row of Cross-Cutting Conventions, a
   current convention) changes; line 187 (the completed plan list of Phase 3) is history and stays. A seed is acted on
   later, like a pending todo, so its breadcrumb takes the new name, as quick task 261222-x36 renamed a step in its
   pending todos. The planning history keeps the old name: `.planning/phases/`, `.planning/quick/`,
   `.planning/quick-batches/`, `.planning/debug/`, `.planning/notes/`, `.planning/todos/completed/` (this todo
   included, once closed), the Phase 3 plan list of ROADMAP.md, and `.planning/STATE.md` (line 133 is the Phase 3
   decision log; line 218 is the Pending Todos entry that the batch coordinator refreshes). `scripts/doctor.sh` line
   626 says "The shape check" about the MCP server configuration and is unrelated.
4. **Line width.** Every edited line stays at most 120 columns, with the indentation of its paragraph. A plain
   replacement would leave four lines over 120 (template lines 19 and 43, ADR-0044 line 61 and test line 3), so the
   target_text block below gives the reflowed lines. The reflow also ends two older overruns in the edited paragraphs
   (ADR-0044 line 61 at 121 columns, test line 7 at 132). Lines that this plan does not edit keep their widths. Prettier
   runs with `proseWrap: preserve` and shfmt does not reflow comments, so no formatter changes these lines.
5. **ADR-0044 gets a dated note.** The date bullet of `docs/templates/adr.md` owns the rule that an update note under
   More Information and a new date go together. As quick task 261222-x36 did for a renamed lint step (ADR-0028), the
   front matter `date` becomes the local date of the commit (2026-12-23 when run today) and one note goes right before
   the `- Decisions:` bullet. It says no decision changed and names the script by its new name only, so the old name
   stays only in history. Vale and typos passed on a copy of the edited ADR and template at planning.
6. **Rule owners (ADR-0029).** The template's Coming from aggregates paragraph owns the subsection rule that the script
   checks, and its date bullet owns the update note. ADR-0044 owns the decision that the author alone confirms clarity
   and records why the check stays. The Build Rules of `.claude/CLAUDE.md` own the `env -i` allowlist of a shell test.
   The Naming Patterns of the conventions map own the `test-<script>.sh` name next to the script. ADR-0029 question 4
   is the reason for the item. No rule moves, so no copy of a rule is left behind.
7. **Hot file.** ADR-0044 is an ADR file, which the Parallel work section of the `orchestrate-gsd` skill lists as hot:
   no sibling of batch 261223-cbb may edit it. The coordinator checks this in `planned_files`.
8. **Worktree and records.** Run each git command on its own, never inside a loop, an `&&` chain or a redirect. `$T` is
   `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists; it is git-ignored, so in an executor worktree it
   is the same path under the main checkout, the parent directory of the output of
   `git rev-parse --path-format=absolute --git-common-dir`. Commit with plain `git add` and `git commit`, because the
   GSD commit helper drops a staged deletion (UP-0033), and a rename and the todo move both stage one. Do not edit
   `.planning/STATE.md`: the coordinator of the batch owns it, Pending Todos included. Run no Prettier `--write` on
   `.planning/`. No governed path changes, so this item needs no `governance-approved` label.
9. **Bash.** Run the shell test with `/bin/bash`, and run `scripts/lint.sh` from a shell whose `command -v bash` is
   `/bin/bash` 3.2 (a zsh verify file runs as `zsh -f`), because the pending todo
   `2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md` records crashes of other tests under Homebrew bash 5.3.
10. **Checks.** Task 1: the renamed test, the renamed check over the six ADRs, the lint steps `shellcheck`,
    `editorconfig`, `reuse`, `typos`, `vale` and `latin-script`, and `spotlessCheck` (Prettier formats the template).
    Task 2: the full `mise x -- scripts/lint.sh` (its `shell-tests-and-isolation` step runs the renamed test with the
    runner decoys), `checkAdrs` for `docs/adr/`, `spotlessCheck`, and both architecture suites, which the
    verify-before-commit skill requires when `docs/adr/` changes. No Kotlin or Gradle file changes, so Qodana does not
    run.
11. **ADR-0029 review.** In Task 2 the executor asks the four questions of ADR-0029 Confirmation about the renamed
    script, its test, the template paragraph and ADR-0044. A "no" that this change causes is fixed here. Any other "no"
    goes into the SUMMARY with the artifact, the question, the evidence and the pending todo that covers it, if one
    does; it is not fixed here, and no todo is filed.
12. **Verify blocks fail closed.** Each `<automated>` block runs as one bash script. Every gate is one line that ends
    with `|| { echo 'FAIL <gate>: <reason>'; rc=1; }`, so a failing gate names itself and the next gates still run,
    and the last line `test "$rc" = 0` gives the block its exit status after the line `Task N verify: rc=<rc>`. A git
    command stands alone on its line, as the assignment `var=$(git ...)` with no `&&`, loop, redirect or `cd`
    (Working Rules of `.claude/CLAUDE.md`, git in a worktree), and the next line tests the variable. The item's commits
    are found by the scope of their subjects, `<type>(quick-261223-cbe): `, so the gates on them do not depend on the
    dispatch base or on what the coordinator commits to `.planning/STATE.md`.
</planning_decisions>

<target_text>
Every block below gives the exact lines after the edit. "Line N" is the line number at HEAD 7428d255.

A. `scripts/adr/check-coming-from-aggregates.sh`, line 5 and line 22 (indented by two spaces):

    # Usage: check-coming-from-aggregates.sh <ADR file> [<base commit>]
      echo "usage: check-coming-from-aggregates.sh <ADR file> [<base commit>]" >&2

B. `scripts/adr/test-check-coming-from-aggregates.sh`, the header comment that replaces lines 3-11 (still nine lines),
then line 15 and line 313:

    # Self-contained tests for check-coming-from-aggregates.sh. Every case runs the real script inside a scratch git
    # repository whose one commit, the base, holds a small ADR in the old shape: the Context first, then a
    # `### Coming from aggregates` subsection at its end that points elsewhere. The cases prove that the old shape fails and
    # the new one passes against the base: the subsection opens the Context and is the only one there, `### In this project`
    # follows it, it has two to four paragraphs, it reads on its own and no Considered Option is an aggregate design, while
    # the front matter (its date aside), the title, the rest of the Context and everything from Decision Drivers on equal
    # the base apart from lines appended at the end. They also prove that each kind of pointer fails reads-on-its-own while
    # plain words of place and time do not, and that a usage error, a missing file or a base commit without the file
    # exits 2. A base that is already in the new shape passes after a change of the subsection alone.

    SCRIPT="$SCRIPT_DIR/check-coming-from-aggregates.sh"
    expect "no argument: prints the usage" contains 'usage: check-coming-from-aggregates.sh'

C. `docs/templates/adr.md`, line 19 becomes two lines (the date bullet), and lines 43-45 become four lines (the end of
the Coming from aggregates paragraph):

      together. `scripts/adr/check-coming-from-aggregates.sh` leaves this line out when it compares the front matter with a
      base commit.

    comparison across scenarios belong to the documentation (DOC-07, DOC-08).
    `scripts/adr/check-coming-from-aggregates.sh <ADR file>`, run from the repository root, checks the placement, the room
    and that the subsection reads on its own. The author alone confirms that the subsection is clear for its reader by
    reading it before the ADR is accepted (ADR-0044).

D. `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`: the front matter line `date: "2026-12-16"` becomes
`date: "<commit day>"`; lines 61-62 become the two lines below; and the note goes between the bullet that starts
`- Until 2026-12-16 these rules` and the bullet that starts `- Decisions:`, with `<commit day>` the same local date
(2026-12-23 when run today):

      whose readers and judges also decided clarity. `scripts/adr/check-coming-from-aggregates.sh` stays, because it checks
      by fixed rules and no model judges anything there.

    - Updated on <commit day> (quick task 261223-cbe): no decision changed. The script that checks the
      `Coming from aggregates` subsection of an ADR is named `scripts/adr/check-coming-from-aggregates.sh`, after the one
      subsection that it checks.

E. `.planning/PROJECT.md` line 117, `.planning/ROADMAP.md` line 387 and
`.planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md` line 46: the code span of the
old path becomes `scripts/adr/check-coming-from-aggregates.sh`, and nothing else on the line or in the file changes.
The two table rows keep their single line.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false`. The item integrates no external API, so no `COVERAGE.md` is written.
- Assumption delta: `query assumption-delta scan 261223-cbe --json` returned `skipped: true, reason:
  phase_unresolved`, because a quick item has no ROADMAP section. The checkpoint does not fire, and no decision is
  recorded.
- Schema push gate: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so it is skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. It has
  no high threat.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "a writer runs the subsection check by its new name": rename the script and its test, repoint the template, prove it on the six ADRs and commit</name>
  <files>scripts/adr/check-coming-from-aggregates.sh, scripts/adr/test-check-coming-from-aggregates.sh, scripts/adr/shape-check.sh, scripts/adr/test-shape-check.sh, docs/templates/adr.md</files>
  <read_first>
    - scripts/adr/shape-check.sh (whole; lines 3-22 hold the header and the usage line)
    - scripts/adr/test-shape-check.sh (lines 1-20 and 305-320)
    - docs/templates/adr.md (lines 12-46)
    - scripts/lint/shell-tests-and-isolation.sh (lines 1-30: how the step finds and starts the tests)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. Rename with git, each command on its own (planning decisions 2 and 8): `git mv scripts/adr/shape-check.sh
   scripts/adr/check-coming-from-aggregates.sh`, then `git mv scripts/adr/test-shape-check.sh
   scripts/adr/test-check-coming-from-aggregates.sh`.
2. With the Edit tool, change the two lines of the script that name it to block A of target_text. Change nothing else in
   the script (planning decision 1).
3. With the Edit tool, replace the header comment of the test (lines 3-11) with the nine lines of block B, and change
   the `SCRIPT=` line and the usage assertion as block B shows. Every case and helper of the test stays as it is, the
   `env -i` start with BASE_ENV included.
4. With the Edit tool, change `docs/templates/adr.md` as block C shows: the continuation line of the date bullet
   becomes two lines, and the last three lines of the Coming from aggregates paragraph become four. Keep every word;
   only the path and the line breaks change (planning decision 4).
5. Run the verify block as one script (planning decision 12). It reads the index, so it passes before the commit. Fix
   every gate that prints `FAIL` at its root, with no suppression, baseline, skipped step or Vale or typos exception, as
   section 5 of the verify-before-commit skill orders, until the last line is `Task 1 verify: rc=0`. Then stage the two
   renamed files and the template with plain `git add` on the three paths and commit with plain `git commit`:
   `refactor(quick-261223-cbe): name the ADR subsection check after the subsection it checks`. The pre-commit hook runs
   on the staged files; when it reformats or rejects a file, fix the file, run the verify block again and commit again,
   never bypassing the hook.
  </action>
  <verify>
    <automated>rc=0
out=$(/bin/bash scripts/adr/test-check-coming-from-aggregates.sh 2>&1); t=$?; last=$(printf '%s\n' "$out" | tail -n 1); { test "$t" = 0 && test "$last" = '72 passed, 0 failed'; } || { printf 'FAIL renamed test: exit %s, last line [%s]\n' "$t" "$last"; rc=1; }
n=0; for f in docs/adr/0020-decision-records-as-diagnostic-events.md docs/adr/0021-idempotency-keys-inside-the-decision.md docs/adr/0023-event-catalogue-and-versioning.md docs/adr/0024-bounded-conflict-retry-and-typed-overload.md docs/adr/0026-one-narrow-decision-model-per-slice.md docs/adr/0039-one-normalisation-for-course-names.md; do if test "$(scripts/adr/check-coming-from-aggregates.sh "$f" | tail -n 1)" = 'shape: PASS'; then n=$((n + 1)); else printf 'FAIL six ADRs: %s does not end with shape: PASS\n' "$f"; fi; done; test "$n" = 6 || rc=1
test "$(cksum < scripts/adr/check-coming-from-aggregates.sh)" = '2849396451 6178' || { echo 'FAIL script cksum: the script differs from block A'; rc=1; }
test "$(cksum < scripts/adr/test-check-coming-from-aggregates.sh)" = '4202977464 13666' || { echo 'FAIL test cksum: the test differs from block B'; rc=1; }
test "$(cksum < docs/templates/adr.md)" = '928163088 5609' || { echo 'FAIL template cksum: the template differs from block C'; rc=1; }
{ test ! -e scripts/adr/shape-check.sh && test ! -e scripts/adr/test-shape-check.sh; } || { echo 'FAIL old files: an old file still exists'; rc=1; }
{ test -x scripts/adr/check-coming-from-aggregates.sh && test -x scripts/adr/test-check-coming-from-aggregates.sh; } || { echo 'FAIL mode: a renamed file is not executable'; rc=1; }
test "$(awk 'length > 120' docs/templates/adr.md | grep -c .)" = 0 || { echo 'FAIL template width: a line is over 120 columns'; rc=1; }
test "$(awk 'NR <= 11 && length > 120' scripts/adr/test-check-coming-from-aggregates.sh | grep -c .)" = 0 || { echo 'FAIL test header width: a line is over 120 columns'; rc=1; }
tracked=$(git ls-files -s -- scripts/adr)
printf '%s\n' "$tracked"
test "$(printf '%s\n' "$tracked" | grep -c -E '^100755 [0-9a-f]+ 0[[:space:]]scripts/adr/(test-)?check-coming-from-aggregates\.sh$')" -ge 2 || { echo 'FAIL tracked: the two renamed files are not both in the index with mode 100755'; rc=1; }
test "$(printf '%s\n' "$tracked" | grep -c -F 'shape-check')" = 0 || { echo 'FAIL tracked: an old name is still in the index'; rc=1; }
mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script || { echo 'FAIL lint steps'; rc=1; }
mise x -- ./gradlew spotlessCheck --console=plain || { echo 'FAIL spotlessCheck'; rc=1; }
echo "Task 1 verify: rc=$rc"
test "$rc" = 0</automated>
    <!-- cases passed by the test under the new path (the old test passes 72 at HEAD; the new path is absent there): [HEAD=0 EXPECT==72 @7428d255] -->
    <!-- ADRs of the six whose last line from the new path is `shape: PASS` (the old script gives 6 at HEAD): [HEAD=0 EXPECT==6 @7428d255] -->
    <!-- renamed script equal to cksum '2849396451 6178' (the old file is '3270106747 6144'): [HEAD=absent EXPECT==present @7428d255] -->
    <!-- renamed test equal to cksum '4202977464 13666', which keeps every case and the env -i start: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- template equal to cksum '928163088 5609' (HEAD is '1208361726 5573'): [HEAD=absent EXPECT==present @7428d255] -->
    <!-- template lines over 120 columns: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: the plain replacement without the reflow of block C gives 2] -->
    <!-- test header lines over 120 columns: [HEAD=1 EXPECT==0 @7428d255] -->
    <!-- index entries under the new names with mode 100755: [HEAD=0 EXPECT>=2 @7428d255] -->
    <!-- index entries under the old names: [HEAD=2 EXPECT==0 @7428d255] -->
    <!-- every expected cksum was measured at planning on copies built from HEAD 7428d255 with the target text applied; the copy of the test passed 72/0 under /bin/bash and shellcheck, and the template copy passed Vale and typos -->
  </verify>
  <done>The script and its test exist only under their new names, as git renames with mode 100755. The test passes all
  72 cases under /bin/bash, the renamed check passes the six ADRs that hold the subsection, and the template tells the
  writer to run `scripts/adr/check-coming-from-aggregates.sh <ADR file>`. The listed lint steps and `spotlessCheck` pass,
  and the change is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Repoint ADR-0044 and the planning texts, prove that no current file names the old script, close the todo and run the full gates</name>
  <files>docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md, .planning/PROJECT.md, .planning/ROADMAP.md, .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md, .planning/todos/completed/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md, .planning/todos/pending/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (front matter, lines 50-62 and More Information)
    - .planning/PROJECT.md line 117, .planning/ROADMAP.md lines 187 and 387, .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md lines 40-50
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (lines 279-309)
    - .planning/todos/completed/2026-12-22-correct-what-up-0006-and-up-0013-say-about-an-axon-server-tr.md, section Outcome (the form)
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. With the Edit tool, change ADR-0044 as block D of target_text shows: the front matter date becomes the local date of
   the commit, lines 61-62 become the two reflowed lines, and the dated note, with the same date, goes right before the
   `- Decisions:` bullet. Change nothing else in the ADR (planning decision 5).
2. With the Edit tool, change the one line of `.planning/PROJECT.md`, `.planning/ROADMAP.md` (line 387, the DOC-03 row
   of Cross-Cutting Conventions, not the Phase 3 plan list at line 187) and the seed as block E shows (planning
   decision 3).
3. Run the verify block as one script (planning decision 12). Before the commits of steps 3 and 4 only the gates
   `todo`, `current files` (the pending todo still names the old script) and `uncommitted` may print `FAIL`; fix every
   other `FAIL` at its root as in Task 1. Stage the four files with plain `git add` and commit with plain `git commit`:
   `docs(quick-261223-cbe): cite check-coming-from-aggregates.sh in ADR-0044 and the planning texts`.
4. Close the todo through GSD. Resolve `$T` as planning decision 8 says, then run
   `node "$T" todo complete 2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says: done in quick task
   261223-cbe (with its date) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`; the check and its
   shell test are `scripts/adr/check-coming-from-aggregates.sh` and `scripts/adr/test-check-coming-from-aggregates.sh`,
   with unchanged behaviour and output; the template, ADR-0044 (with a dated note), the Key Decisions row of
   PROJECT.md, the conventions row of ROADMAP.md and the seed breadcrumb cite the new name; and the plan and summary
   directory `.planning/quick/261223-cbe-rename-scripts-adr-shape-check-sh-to-scripts-adr-check-comin/` in a code span.
   Do not edit `.planning/STATE.md`. Stage the removed pending file and the new completed file with plain `git add` on
   the two paths, each git command on its own (UP-0033), and commit with plain `git commit`:
   `docs(quick-261223-cbe): close the todo on the name of the ADR subsection check`.
5. Run the whole verify block again. Its last line must be `Task 2 verify: rc=0`. Fix each `FAIL` at its root, with no
   suppression, baseline or skipped step, commit each fix with a `docs(quick-261223-cbe):` or `fix(quick-261223-cbe):`
   subject, and run the block again. Qodana does not run, because no Kotlin or Gradle file changed.
6. ADR-0029 review (planning decision 11): ask the four questions about the renamed script, its test, the template
   paragraph and ADR-0044, and record every answer for the SUMMARY.
7. In the SUMMARY, name the measured gate values, the item's commits with their paths as the verify block printed them,
   and the ADR-0029 answers.
  </action>
  <verify>
    <automated>rc=0
A=docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md; D=$(sed -n 's/^date: "\([0-9-]*\)"$/\1/p' "$A"); { test -n "$D" && test "$D" != 2026-12-16 && test "$(grep -c -F -- "- Updated on $D (quick task 261223-cbe): no decision changed." "$A")" -ge 1; } || { printf 'FAIL ADR-0044 date and note: front matter date [%s] without a note of that date\n' "$D"; rc=1; }
test "$(sed -E 's/^- Updated on [0-9]{4}-[0-9]{2}-[0-9]{2} \(quick task 261223-cbe\)/- Updated on DAY (quick task 261223-cbe)/; s/^date: "[0-9]{4}-[0-9]{2}-[0-9]{2}"$/date: DAY/' "$A" | cksum)" = '2647867633 5971' || { echo 'FAIL ADR-0044 cksum: the ADR differs from block D'; rc=1; }
test "$(awk 'length > 120' "$A" | grep -c .)" = 0 || { echo 'FAIL ADR-0044 width: a line is over 120 columns'; rc=1; }
test "$(sed 's#scripts/adr/check-coming-from-aggregates\.sh#scripts/adr/shape-check.sh#g' .planning/PROJECT.md | cksum)" = '3637335917 19222' || { echo 'FAIL PROJECT.md: a change beyond the path of block E'; rc=1; }
test "$(sed 's#scripts/adr/check-coming-from-aggregates\.sh#scripts/adr/shape-check.sh#g' .planning/ROADMAP.md | cksum)" = '3744366997 49130' || { echo 'FAIL ROADMAP.md: a change beyond the path of block E'; rc=1; }
test "$(sed 's#scripts/adr/check-coming-from-aggregates\.sh#scripts/adr/shape-check.sh#g' .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md | cksum)" = '354380421 2786' || { echo 'FAIL seed: a change beyond the path of block E'; rc=1; }
test "$(grep -c -F 'scripts/adr/check-coming-from-aggregates.sh' .planning/PROJECT.md)" -ge 1 || { echo 'FAIL PROJECT.md: the new path is missing'; rc=1; }
test "$(grep -c -F 'scripts/adr/check-coming-from-aggregates.sh' .planning/ROADMAP.md)" -ge 1 || { echo 'FAIL ROADMAP.md: the new path is missing'; rc=1; }
test "$(grep -F 'shape-check' .planning/ROADMAP.md | grep -c -v -F '03-30-PLAN.md')" = 0 || { echo 'FAIL ROADMAP.md: the old name outside the Phase 3 plan list'; rc=1; }
TODO=2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md; C=.planning/todos/completed/$TODO; { test -f "$C" && test ! -e ".planning/todos/pending/$TODO" && test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -c -F '261223-cbe')" -ge 1; } || { echo 'FAIL todo: not moved to completed with an Outcome that names 261223-cbe'; rc=1; }
hits=$(git grep -l -F 'shape-check' -- . ':!.planning/phases' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/debug' ':!.planning/notes' ':!.planning/todos/completed' ':!.planning/STATE.md' ':!.planning/ROADMAP.md')
test -z "$hits" || { printf 'FAIL current files: these still name the old script:\n%s\n' "$hits"; rc=1; }
changed=$(git log --format= --name-status -M -E --grep='^[a-z]+\(quick-261223-cbe\): ' HEAD)
printf 'paths of the commits of quick-261223-cbe:\n%s\n' "$changed"
test -n "$changed" || { echo 'FAIL item commits: no commit with the scope quick-261223-cbe'; rc=1; }
test "$(printf '%s\n' "$changed" | grep -c -F '.planning/STATE.md')" = 0 || { echo 'FAIL STATE.md: a commit of the item touches it, and the coordinator owns it'; rc=1; }
bad=$(printf '%s\n' "$changed" | awk -F '\t' 'NF > 1 { for (i = 2; i <= NF; i++) print $i }' | grep -v -E '^(scripts/adr/(test-)?(check-coming-from-aggregates|shape-check)\.sh|docs/templates/adr\.md|docs/adr/0044-findings-by-meaning-and-clarity-by-the-author\.md|\.planning/(PROJECT|ROADMAP)\.md|\.planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site\.md|\.planning/todos/(pending|completed)/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre\.md|\.planning/quick/261223-cbe-[^/]+/.+)$')
test -z "$bad" || { printf 'FAIL item paths: the commits of the item touch paths outside the plan:\n%s\n' "$bad"; rc=1; }
dirty=$(git status --porcelain -- scripts docs .planning/PROJECT.md .planning/ROADMAP.md .planning/STATE.md .planning/seeds .planning/todos)
test -z "$dirty" || { printf 'FAIL uncommitted: these changes are not committed:\n%s\n' "$dirty"; rc=1; }
mise x -- scripts/lint.sh || { echo 'FAIL full lint'; rc=1; }
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain || { echo 'FAIL Gradle checks'; rc=1; }
echo "Task 2 verify: rc=$rc"
test "$rc" = 0</automated>
    <!-- ADR-0044 notes of 261223-cbe dated like the front matter, whose date is no longer 2026-12-16: [HEAD=0 EXPECT>=1 @7428d255] -->
    <!-- ADR-0044 with both dates normalised equal to cksum '2647867633 5971' (HEAD normalised is '1631478790 5717'), so the note is the only one and sits in its place: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- ADR-0044 lines over 120 columns: [HEAD=1 EXPECT==0 @7428d255] -->
    <!-- PROJECT.md, ROADMAP.md and the seed whose cksum with the new path mapped back equals HEAD ('3637335917 19222', '3744366997 49130', '354380421 2786'): [HEAD=3 EXPECT==3 @7428d255 GUARD MUTATION: any edit beyond the path] -->
    <!-- lines with the new path in PROJECT.md: [HEAD=0 EXPECT>=1 @7428d255] -->
    <!-- lines with the new path in ROADMAP.md: [HEAD=0 EXPECT>=1 @7428d255] -->
    <!-- ROADMAP.md lines with the old name outside the Phase 3 plan list: [HEAD=1 EXPECT==0 @7428d255] -->
    <!-- completed todo with an Outcome that names 261223-cbe: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- pending copy of the todo: [HEAD=present EXPECT==absent @7428d255] -->
    <!-- current files that name the old script (PROJECT.md, the seed, the pending todo, ADR-0044, the template, the script and its test at HEAD): [HEAD=7 EXPECT==0 @7428d255] -->
    <!-- commits whose subject has the scope quick-261223-cbe: [HEAD=0 EXPECT>=2 @7428d255] -->
    <!-- paths of .planning/STATE.md in the commits of the item, which the coordinator owns: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an item commit that touches STATE.md] -->
    <!-- paths outside files_modified, files_deleted and the item's quick directory in the commits of the item: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an item commit that touches another path] -->
    <!-- uncommitted changes in the item's areas: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edit left out of the commits] -->
    <!-- the ADR-0044 cksum was measured at planning on a copy built from HEAD 7428d255 with block D applied; Vale and typos passed on it; the git log, awk and grep pipeline of the item paths was tried at planning on the commits of quick task 261222-x36 -->
  </verify>
  <done>ADR-0044, the Key Decisions row of PROJECT.md, the conventions row of ROADMAP.md and the seed breadcrumb cite the
  new name, and ADR-0044 carries the commit day and its dated note. No current tracked file names the old script, and
  only the planning history does. The todo is completed with an Outcome, STATE.md is untouched, the full lint and the
  Gradle checks pass on the committed tree, and the ADR-0029 answers are recorded for the SUMMARY.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261223-cbe, its todo, the constraints of the batch) | Plan coverage |
|---|---|
| The script and its test carry the new name | Task 1 steps 1-3, block A and B; Task 1 gates (renamed files, mode, cksums, 72/0) |
| docs/templates/adr.md cites the new name | Task 1 step 4, block C; template cksum and width gates |
| ADR-0044 cites the new name | Task 2 step 1, block D, planning decision 5; ADR-0044 gates |
| Every caller cites it | Planning decision 2 (the lint step finds the test by pattern, so no caller edit is needed) and decision 3 (every citing text); Task 2 step 2, block E |
| No current file names the old one, history records excepted | Planning decision 3; the git grep listings of Task 2 |
| The renamed shell test (env -i) passes | Task 1 verify under /bin/bash; the `shell-tests-and-isolation` step of the full lint in Task 2 |
| `mise x -- scripts/lint.sh` passes | Task 2 verify (full run); Task 1 runs the prose and shell steps |
| Todo Solution: rename the script and its test, update the template lines 19 and 43 and every caller | Tasks 1 and 2 |
| Todo reason: ADR-0029 question 4, audit T-52 | Objective; planning decision 11 and Task 2 step 6 |
| Constraint: rename with git mv, declared in files_deleted | Planning decision 2; frontmatter files_deleted |
| Constraint: a governed caller is edited with the Edit tool; scripts/lint.sh declared when touched | No governed path changes, and scripts/lint.sh is not touched (planning decision 2) |
| Constraint: keep off governance/governed-paths.txt, .claude/settings.json, .gitignore and build-logic | None of them is in files_modified |
| Constraint: anchor links in planning text sit in code spans | The plan quotes no anchor link |
| Constraint: shell tests run with /bin/bash and start scripts with env -i and an explicit allowlist | Planning decisions 1 and 9; the test's BASE_ENV start is unchanged |
| REQ DOC-03 | The ADR template and ADR-0044 cite the check of the ADR subsection; the requirement text does not change |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| docs/templates/adr.md to the writer of an ADR | The writer runs the command the template names; a stale path fails with "No such file" and the subsection goes unchecked |
| the shell test to the check | The test starts the check in a cleared environment; a lost `env -i` would let runner variables reach it |
| live citers to the check | The template, ADR-0044, PROJECT.md, ROADMAP.md and the seed name the check; a stale one misleads an agent or a person |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. No threat here is high.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-cbe-01 | Tampering | a citer left on the old path | medium | mitigate | Task 2 runs `git grep -l -F` over every current file and expects no hit; planning decision 3 lists the history that keeps the name |
| T-261223-cbe-02 | Tampering | the check's behaviour or output changed during the rename | medium | mitigate | Task 1 cksum gates allow only the lines of blocks A and B; the 72 cases pass; the six ADRs still end with `shape: PASS` |
| T-261223-cbe-03 | Elevation of privilege | the renamed test starting the check with an inherited environment | low | mitigate | The cases stay byte-identical (cksum), and the `shell-tests-and-isolation` step of the full lint fails on an inherited start |
| T-261223-cbe-04 | Tampering | `.planning/STATE.md` edited by the item while the coordinator owns it | low | mitigate | Planning decision 8; the Task 2 gate `STATE.md` fails when a commit with the scope `quick-261223-cbe` touches it, and the gate `uncommitted` fails on an uncommitted edit |
| T-261223-cbe-05 | Repudiation | the rename of a cited script in an ADR without a record | low | mitigate | ADR-0044 gets the commit day and a dated note that says no decision changed |
| T-261223-cbe-06 | Information disclosure | text printed by the gates | low | accept | Only public tracked text, checksums and test names are printed |
| T-261223-cbe-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Both verify blocks fail closed (planning decision 12): each gate prints `FAIL <gate>: <reason>` when it fails, and
  the block ends with `Task N verify: rc=<rc>` and the exit status of `test "$rc" = 0`.
- Task 1 verify: the renamed test (72/0 under /bin/bash), the renamed check over the six ADRs, the cksums of the
  script, the test and the template, the widths, the index entries of `scripts/adr`, the lint steps shellcheck,
  editorconfig, reuse, typos, vale and latin-script, and `spotlessCheck`.
- Task 2 verify: the ADR-0044 date, note, cksum and widths, the path-only guards of PROJECT.md, ROADMAP.md and the seed,
  the todo move with its Outcome, no current file that names the old script, commits of the item that touch no
  `.planning/STATE.md` and no path outside the plan, no uncommitted change, the full `mise x -- scripts/lint.sh`,
  `checkAdrs`, `spotlessCheck` and both architecture suites.
</verification>

<success_criteria>
- A writer who follows the ADR template runs `scripts/adr/check-coming-from-aggregates.sh <ADR file>` and gets the same
  result as before; the name says that it checks the `Coming from aggregates` subsection.
- Every current text that cites the check names it by the new name; only the planning history keeps the old one.
- The renamed test passes, the full lint and the Gradle checks pass, and the todo is completed with an Outcome.
</success_criteria>

<output>
Create `.planning/quick/261223-cbe-rename-scripts-adr-shape-check-sh-to-scripts-adr-check-comin/261223-cbe-SUMMARY.md` when done
</output>
