---
phase: quick-261201-hgj
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md
autonomous: true
requirements: [DOC-05, DOC-01]

estimate:
  tokens: 60000
  raw_tokens: 60000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Each of the 16 explanatory sections in the Sections table (overview lead, Board and Slices; Command, Examples and Consistency boundary of the four slice pages; the README lead paragraph) was read by three fresh reader agents and checked by three fresh judge agents, in one round, with prompts, schemas, agent flags and verdict program byte-identical to `scripts/adr/reader-test.sh`: the run used a temporary copy outside the repository that differs from the script in exactly one line, the text extraction, and read its points from the `points-90NN` blocks of this committed plan"
    - "The audit report `.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md` gives, for every tested section, the unexplained terms and outside references counted by the AD-5 majority rule, how many of three readers found it clear, how many of three judges found Scenario, With aggregates and With DCB conveyed, the points the judges missed, the reports of one reader only, the AD-5 verdict as computed and on the headings with page content, and the section outcome; every clear count and computed verdict equals the section's `verdict-NNNN.json`"
    - "For each of the six pages the report gives a short points checklist taken from the page's own content (the plan's blocks), the classification of every `##` section as tested or exempt with its reason, whether the page contains an aggregate contrast, and one recommendation, keep as is, light edit or scenario-first rewrite, derived by the decision rule of this plan and citing its evidence"
    - "The report names the reference material that the rule exempts: README.md is reference apart from its lead paragraph (Quick start and Licence), and on the other pages the Checks, Diagram, Rejection codes and Related tests and decisions sections and the front matter"
    - "No documentation, script or test changes: `git diff --name-only` from the planning-time HEAD d1cfa67 to the final commit lists only files under `.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/` (and `.planning/STATE.md` only if the quick orchestrator committed it), and the harness, section files and raw agent answers stay in the temporary directory outside the repository"
  artifacts:
    - path: ".planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md"
      provides: "Reader-first audit of docs/event-model/ and README.md: per-section reader-test results and per-page recommendations"
      contains: "## Page: docs/event-model/subscribe-student.md"
  key_links:
    - from: ".planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "the temporary copy of the script reads the points-90NN blocks of this plan; only its text-extraction line differs"
      pattern: "points-90[1-6][1-3]"
    - from: ".planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md"
      to: "docs/event-model/subscribe-student.md"
      via: "per-section results of the sections extracted from each audited page"
      pattern: "^## Page: docs/event-model/"
---

<objective>
Audit the existing explanatory documentation against the reader-first rule of UAT gap G-03-116, without rewriting
anything. Run the reader test of `scripts/adr/reader-test.sh` (the same isolated `claude -p` reader and judge prompts,
three runs, the AD-5 majority rule) over each explanatory section of `docs/event-model/overview.md`,
`create-course.md`, `register-student.md`, `subscribe-student.md`, `unsubscribe-student.md` and `README.md`, with the
reader "a developer who knows Axon Framework 4 aggregates and has not met DCB terms". Write one audit report in the
quick task directory with the per-section results and a recommendation per page. Change no documentation, script or
test.

Purpose: the G-03-116 rewrite of the ADR `Coming from aggregates` subsections (plans 03-30 to 03-32) showed that
correct but technical explanations miss a reader from aggregates. Seed SEED-261201-dw3 plans the rule for the Phase 13
site and records that "a follow-up audit of the existing explanatory texts (README, `docs/event-model/` slice pages) is
planned after Phase 03 closes". This is that audit. Its report tells the author which pages reach the reader and what a
fix would take, before the reader gate is generalised (todo 2026-12-01 "Generalize the reader gate beyond ADRs").

Output: `.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md` and the SUMMARY.

The rule (G-03-116 `missing`, seed SEED-261201-dw3): an explicit reader; a concrete courses-domain moment before any
mechanism; the visible consequence of the aggregate design; then the DCB answer with every DCB term avoided or
explained where it appears. Reference and generated pages are exempt, because they need accuracy and completeness, not
a story. AD-5 (author decision of 2026-12-01, plan 03-30): a term or outside reference counts only when the text contains
it and at least two of three readers report it. A report of one reader only is listed and fails nothing.

Facts established at planning time (HEAD d1cfa67; the documentation last changed in that commit):

- `scripts/adr/reader-test.sh` (218 lines) writes the reader system prompt, reader task, reader schema, judge system
  prompt, judge task, judge schema and `verdict.jq` from heredocs. It reads the points from the block between
  `<!-- points-NNNN:begin -->` and `<!-- points-NNNN:end -->` of any file, with NNNN being the first four characters of
  the text file's name. It runs `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet --output-format
  json` from the output directory, checks each answer against its schema with jq and asks once more on a mismatch. It
  exits 0 on pass, 1 on fail, and 2 on a usage error or two unusable answers. The only ADR-specific step is line 152, the
  `awk` that extracts the `### Coming from aggregates` subsection.
- A copy made by replacing line 152 with `cp "$adr" "$out/text-$n.md"` differs in exactly that line. `diff` prints
  `152c152` and two changed lines. This was checked at planning time with an `awk` that matches the line by its leading
  `awk ` and the words `Coming from aggregates`.
- The reader task is kept byte-identical, so it calls the text "one subsection of an architecture decision record" and
  asks for `scenario`, `with_aggregates` and `with_dcb`. The audit measures the rule's shape that way, and the report
  states the genre line as a limitation (see the Report contract).
- No audited page mentions aggregates, except the README lead paragraph. It names aggregates only as what the project
  replaces (`grep -i aggregate` at HEAD). The With aggregates heading of every points block is therefore the
  nothing-to-convey marker (see Points).
- The section extraction rule in the Sections table was run at planning time. Its line counts are recorded there.
- `claude --version` printed `2.1.333 (Claude Code)`, and `mise x -- jq --version` printed `jq-1.8.2`. The 03-30 to 03-32
  executors ran `claude -p` with these flags from a worktree.
- `.planning/` is outside Spotless, editorconfig-checker, Vale and typos, and `REUSE.toml` annotates `.planning/**`. No
  Kotlin, Gradle, `docs/` or `scripts/` file changes. By the verify-touched-modules skill, only `spotlessCheck` (every
  change) applies, together with `reuse lint` and `editorconfig-checker` as cheap guards. No module check, architecture
  suite, coverage rule or Qodana run is needed.
- The Bash tool shell is zsh. The report consistency check in Task 3 was dry-run in zsh on fake verdicts at planning
  time.
- Worktree shell rule: the sandbox refuses compound commands that mix git with loops, `&&` chains, redirects or `cd`.
  So every git check below is one plain git command.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@scripts/adr/reader-test.sh

Read only the parts named:
- .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md, sections "Why This Matters" and
  "When to Surface" (the rule and the exemption of reference pages).
- .planning/phases/03-command-walking-skeleton/03-UAT.md lines 773-803 (gap G-03-116, its root cause and `missing`).
- .planning/phases/03-command-walking-skeleton/03-30-PLAN.md lines 88-108 (AD-1 to AD-5 and the reader definition).
- The six audited pages, whole, in Task 3 only (Task 1 reads overview.md): docs/event-model/overview.md,
  docs/event-model/create-course.md, docs/event-model/register-student.md, docs/event-model/subscribe-student.md,
  docs/event-model/unsubscribe-student.md, README.md.
</context>

## Sections

Every Bash call that touches the harness first sets `H="${TMPDIR:-/tmp}/261201-hgj-reader-audit"` (outside the
repository) and runs from the checkout root. The report path is
`R=.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md`. The points file is
`.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-PLAN.md`.

Extraction rule, implemented by `$H/extract.sh <page> <section>`, where `<section>` is an exact heading line or the word
`lead`:

- Skip the YAML front matter: a first line `---` and everything up to and including the next `---` line.
- A named section runs from its exact heading line, included, up to the line before the next line that starts with
  `## `, or to the end of the file. Its `###` subsections are included.
- `lead` runs from the first line that starts with `# `, included, up to the line before the first line that starts with
  `## `.
- The Markdown stays raw and unchanged, including HTML `<picture>` elements, link targets and the trailing blank line.

Line counts are the output of `wc -l` on the extracted file at HEAD d1cfa67. They are tested in Task 1:

| No.  | Page                                    | Section                  | Section file under `$H/sections/`          | Lines |
| ---- | --------------------------------------- | ------------------------ | ------------------------------------------ | ----- |
| 9011 | docs/event-model/overview.md            | lead                     | 9011-overview-lead.md                      | 6     |
| 9012 | docs/event-model/overview.md            | `## Board`               | 9012-overview-board.md                     | 14    |
| 9013 | docs/event-model/overview.md            | `## Slices`              | 9013-overview-slices.md                    | 9     |
| 9021 | docs/event-model/create-course.md       | `## Command`             | 9021-create-course-command.md              | 13    |
| 9022 | docs/event-model/create-course.md       | `## Examples`            | 9022-create-course-examples.md             | 71    |
| 9023 | docs/event-model/create-course.md       | `## Consistency boundary` | 9023-create-course-consistency-boundary.md | 13    |
| 9031 | docs/event-model/register-student.md    | `## Command`             | 9031-register-student-command.md           | 7     |
| 9032 | docs/event-model/register-student.md    | `## Examples`            | 9032-register-student-examples.md          | 33    |
| 9033 | docs/event-model/register-student.md    | `## Consistency boundary` | 9033-register-student-consistency-boundary.md | 11 |
| 9041 | docs/event-model/subscribe-student.md   | `## Command`             | 9041-subscribe-student-command.md          | 21    |
| 9042 | docs/event-model/subscribe-student.md   | `## Examples`            | 9042-subscribe-student-examples.md         | 193   |
| 9043 | docs/event-model/subscribe-student.md   | `## Consistency boundary` | 9043-subscribe-student-consistency-boundary.md | 18 |
| 9051 | docs/event-model/unsubscribe-student.md | `## Command`             | 9051-unsubscribe-student-command.md        | 11    |
| 9052 | docs/event-model/unsubscribe-student.md | `## Examples`            | 9052-unsubscribe-student-examples.md       | 73    |
| 9053 | docs/event-model/unsubscribe-student.md | `## Consistency boundary` | 9053-unsubscribe-student-consistency-boundary.md | 12 |
| 9061 | README.md                               | lead                     | 9061-readme-lead.md                        | 6     |

Exempt, not tested (reference material under the rule; the report lists each with its reason):

- docs/event-model/overview.md `## Checks`: maintainer reference, the build checks that guard the pages.
- Each slice page's `## Diagram`: an image with its alt text and a source link. A text-only reader cannot see the image.
- Each slice page's `## Rejection codes`: a lookup table.
- Each slice page's `## Related tests and decisions`: links to tests and ADRs.
- README.md `## Quick start` and `## Licence`: setup steps and licence terms. The README lead paragraph, the one prose
  passage a reader meets first, is tested as 9061 and the report says so (planner's choice: six agent calls buy evidence
  on the first text every visitor reads).
- The YAML front matter of every page: metadata.

## Report contract

The report is plain Markdown in English. Prose lines wrap at 120 characters, and table rows may be longer. Headings, in
this order:

1. `# Reader-first audit of the explanatory documentation`
2. `## Summary`: a table with the columns Page, Type (explanatory, or reference apart from the lead), Tested sections,
   Outcomes (the count of each outcome), Aggregate contrast (present or absent) and Recommendation. Below it, one paragraph
   with the totals. Add one sentence saying that the rule asks an explanatory page for the visible consequence of an
   aggregate design, that no event-model page carries one, and that whether the slice pages should carry it or leave it
   to the per-scenario comparison of DOC-07 (the AD-3 boundary) is the author's decision.
3. `## Method`: the date, the audited HEAD and the commit that last changed the pages, the `claude --version` output and
   the model alias `sonnet`. Give the model id too if the answer JSON names one, for example under `modelUsage`. Add the
   reader definition as a fenced copy of `$H/out/9011/reader-system.txt`. Give the harness as the fenced `diff` output
   between the script and the copy, the extraction rule, the section numbering, and the points convention (three
   headings, the nothing-to-convey marker). Restate AD-5. Say that each section got exactly one round of three runs, with
   three sections running in parallel.
4. `## Limitations`. Cover at least these: the byte-identical reader task calls every section an ADR subsection. Its
   `clear_after_one_reading` asks whether the reader could also explain what happens with aggregates. Readers see raw
   Markdown, including `<picture>` HTML and alt text, not rendered diagrams. Each section is read without the rest of its
   page. The points were written by the planner from the page content. A single round carries run-to-run variance. The
   front matter descriptions were not tested.
5. Six page sections, in this order: `## Page: docs/event-model/overview.md`, `## Page: docs/event-model/create-course.md`,
   `## Page: docs/event-model/register-student.md`, `## Page: docs/event-model/subscribe-student.md`,
   `## Page: docs/event-model/unsubscribe-student.md` and `## Page: README.md`. Each has these subsections, in order:
   - `### Sections`: a table of every `##` section of the page (plus `lead` where the page has prose before its first
     `##`), each marked "tested as NNNN" or "exempt: <reason>".
   - `### Points checklist`: the page's points blocks from this plan, copied without the comment markers, under
     `NNNN <section>` labels.
   - `### Results`: one block per tested section (format below).
   - `### Recommendation`: one line that starts `Recommendation: <keep as is|light edit|scenario-first rewrite>.`
     followed by the reason. Then a line `Aggregate contrast: <present|absent>`, and the evidence list the decision rule
     asks for.
6. `## Exempt reference material`: a table with the columns Page, Section and Reason, covering the exempt list above.
7. `## Raw output`: the value of `$H`, the statement that it is temporary and not committed, and the attempts per
   section. That is 1 for every section, unless an exit status 2 or a tool timeout forced a second attempt, which you name.

Per-section block. Every value comes from `$H/out/NNNN/verdict-NNNN.json` and the three `retelling-NNNN-*.json` files,
read with jq, never from the stdout prose. The heading is `#### NNNN <page title>, <section>`, for example
`#### 9011 Event model overview, lead`. The bullets follow in this order, each with its exact prefix:

- `- Counted unexplained terms (AD-5): ` the verdict's `unexplained_terms`, quoted, or `none`.
- `- Counted outside references (AD-5): ` the verdict's `outside_references`, quoted, or `none`.
- `- Clear after one reading: N of 3 readers` (N is `clear_runs`; nothing follows on the line).
- `- Judges: Scenario N of 3, With aggregates N of 3 (n/a: nothing to convey), With DCB N of 3`.
- `- Missed points: ` each distinct missed point from `missed_points`, as "k of 3 judges: <point, shortened to its first
  clause>". Merge the quotes that name the same point, or write `none`.
- `- Reported by one reader only: ` the verdict's `reported_by_one_reader_only`, or `none`.
- `- Reported but not in the text (not counted): ` the verdict's `reported_but_not_in_the_text`, or `none`.
- `- AD-5 verdict as computed: <pass|fail>; on the headings with page content: <pass|fail>`. The first value is the
  verdict's `pass`. The second applies the same rule with the With aggregates count left out: no counted term, no counted
  reference, `clear_runs` at least 2, and Scenario and With DCB each conveyed by at least two judges.
- `- Why readers were not clear: ` only when `clear_runs` is below 2. For each reader who answered false, read
  `with_aggregates` and `open_questions`. Then classify the reason as "missing aggregate contrast only", "section content"
  or "both", and quote one open question as evidence.
- `- Outcome: <reaches the reader|local gaps|content does not get across>`, by this rule:
  - reaches the reader: no counted term, no counted reference, `clear_runs` at least 2, and Scenario and With DCB each
    conveyed by at least two judges.
  - local gaps: Scenario and With DCB each conveyed by at least two judges, but at least one counted term or reference,
    or `clear_runs` below 2.
  - content does not get across: Scenario or With DCB conveyed by fewer than two judges.

Page decision rule (Task 3):

- keep as is: every tested section of the page reaches the reader.
- light edit: no tested section is "content does not get across", and at least one has local gaps. The evidence list
  names each counted term to explain where it first appears and each counted outside reference whose fact to state in
  place. For a section that is not clear for a "section content" reason, it also names the open questions to answer.
- scenario-first rewrite: at least one tested section is "content does not get across". The evidence list names the
  missed points and the section, and states what the rule's shape would add: a concrete courses-domain moment first,
  the visible consequence of an aggregate design, and then the DCB answer with every DCB term explained where it
  appears.
- A section without a verdict (exit status 2 on both attempts) counts as "content does not get across", and the report
  says so.
- For README.md, add that the page is otherwise reference material and that DOC-01 (Phase 13) plans its "why DCB"
  pitch.

<!-- plan-criteria-allow: R1 - every counted pattern is anchored at the start of a line and matches a whole marker (a heading, a bullet prefix, a diff marker or a points-block marker), so the line count equals the match count and the exact number is the contract -->

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "one documentation section through the reader test into the audit report" (harness, all extractions, section 9011)</name>
  <files>.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md</files>
  <read_first>scripts/adr/reader-test.sh (whole, 218 lines); this plan's Sections, Report contract and Points sections; docs/event-model/overview.md (whole, 40 lines)</read_first>
  <precondition>`claude --version` exits 0, and the print-mode call `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the single word OK."`, run from the checkout root, answers OK. At planning time `claude --version` printed `2.1.333 (Claude Code)`, and the 03-30 executors ran the same call from a worktree.</precondition>
  <reversibility rating="reversible">The only repository change is a new report file in the quick task directory. The harness lives in a temporary directory.</reversibility>
  <action>
1. Check the precondition. If the print-mode call does not answer OK, stop and report `blocked` with its output. Do not
   change the agent flags.
2. Set `H` as the Sections section says, then print it. Create `$H/sections` and `$H/out`. If `$H/out/NNNN/exit.txt`
   already exists from an earlier attempt of this plan, keep that output and do not run that section again (T-hgj-01).
3. Build the harness copy `$H/reader-test-section.sh` from `scripts/adr/reader-test.sh` with a program, awk or sed,
   never by hand. Replace only the line that starts with `awk '/^### Coming from aggregates$/` (line 152 at HEAD) with
   the line `cp "$adr" "$out/text-$n.md"`, and change nothing else. The prompts, schemas, agent flags, retry, majority
   rule and `verdict.jq` must stay byte-identical, as the task description requires. Never edit anything under
   `scripts/adr/`. Run `diff scripts/adr/reader-test.sh "$H/reader-test-section.sh"`: it must print `152c152` and exactly
   one `<` and one `>` line. Keep that output for the report's Method section.
4. Write `$H/extract.sh` to implement the extraction rule of the Sections section. Generate all 16 section files under
   `$H/sections/` with the names in the table. Check that each file's first line is the expected heading (`# Event model
   overview` for 9011, `# Axon 5 DCB Courses` for 9061, otherwise the `##` heading of its row). Check also that `wc -l`
   equals the table's Lines value. A mismatch means the documentation or the rule drifted: stop and report it, and do not
   adjust the table.
5. Write `$H/run-section.sh`. It takes one section number, runs from the checkout root and starts
   `mise x -- bash "$H/reader-test-section.sh" "$H/sections/<file>" .planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-PLAN.md "$H/out/<NNNN>"`.
   It sends stdout to `$H/out/<NNNN>/stdout.txt` and stderr to `$H/out/<NNNN>/stderr.txt`, and writes the exit status to
   `$H/out/<NNNN>/exit.txt`. Exit status 1 is a result, a failed verdict, and is never retried. On exit status 2, move
   the output to `$H/out/<NNNN>.attempt1` and run the section once more. If the second attempt also ends with 2, the
   section has no verdict, and the report says so.
6. Run section 9011 with `$H/run-section.sh 9011` in one foreground Bash call with the tool timeout at its maximum
   (600000 ms). Then check that `$H/out/9011/verdict-9011.json` exists.
7. Create the report at `R` with the Write tool, following the Report contract. Write `# Reader-first audit of the
   explanatory documentation`, `## Method` and `## Limitations` in full. Then write the six `## Page:` sections, each with
   its `### Sections` table and its `### Points checklist` copied from this plan, and a `### Results` heading. Under the
   overview page's Results, add the `#### 9011 Event model overview, lead` block, every value taken from the 9011 files
   with jq. `## Summary`, the `### Recommendation` subsections, `## Exempt reference material` and `## Raw output` come
   in Task 3. Do not edit this PLAN.md. If a points block looks wrong, record that under Limitations and keep the run
   (T-hgj-01).
8. Commit only the report, with the message `docs(quick-261201-hgj): audit the overview lead with the reader test`.
  </action>
  <verify>
    <automated>H="${TMPDIR:-/tmp}/261201-hgj-reader-audit"; R=.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md; test "$(diff scripts/adr/reader-test.sh "$H/reader-test-section.sh" | grep -c '^[<>] ')" -eq 2 && test "$(diff scripts/adr/reader-test.sh "$H/reader-test-section.sh" | head -n 1)" = 152c152 && test "$(ls "$H"/sections/90*.md | wc -l | tr -d ' ')" -eq 16 && mise x -- jq -e 'has("pass") and has("clear_runs") and has("reported_by_one_reader_only")' "$H/out/9011/verdict-9011.json" && test "$(grep -c '^## Page: ' "$R")" -eq 6 && test "$(grep -c '^#### 9011 ' "$R")" -eq 1 && test "$(grep -c '^<!-- points-90[1-6][1-3]:begin -->$' .planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-PLAN.md)" -eq 16  # harness diff marker lines [HEAD=error:2 EXPECT==2 @d1cfa67]; first diff line 152c152 [HEAD=error:2 EXPECT==present @d1cfa67]; section files [HEAD=error:1 EXPECT==16 @d1cfa67]; 9011 verdict keys [HEAD=error:2 EXPECT==present @d1cfa67]; page headings [HEAD=error:2 EXPECT==6 @d1cfa67]; 9011 block [HEAD=error:2 EXPECT==1 @d1cfa67]; points blocks in this plan [HEAD=16 EXPECT==16 GUARD MUTATION: deleting or renaming a points block of this plan UNPINNED]</automated>
    <automated>git status --porcelain --untracked-files=all -- scripts docs README.md  # prints nothing [HEAD=absent EXPECT==absent @d1cfa67 GUARD MUTATION: any edit under scripts/ or docs/ or of README.md]</automated>
  </verify>
  <done>The temporary harness differs from `scripts/adr/reader-test.sh` in line 152 only, and all 16 section files match the Sections table. Section 9011 has a verdict from one round of three readers and three judges. The report exists with Method, Limitations, the six page sections with their classification tables and points checklists, and the 9011 block, and only the report was committed.</done>
</task>

<task type="auto">
  <name>Task 2: Run the other fifteen sections and record their result blocks</name>
  <files>.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md</files>
  <read_first>this plan's Report contract; the report as Task 1 left it (only the Results subsections of the six pages); `$H/out/9011/verdict-9011.json` as the shape of a verdict</read_first>
  <reversibility rating="reversible">The task appends result blocks to the report file. The agent runs leave files in the temporary directory only.</reversibility>
  <action>
1. Run the 15 remaining sections in five batches of three, one foreground Bash call per batch, with the tool timeout
   at 600000 ms: (9012, 9013, 9061), (9021, 9022, 9023), (9031, 9032, 9033), (9041, 9042, 9043) and (9051, 9052, 9053).
   In each call, start `$H/run-section.sh` for the three numbers as background jobs of that shell and wait for all
   three. Three parallel sections mean six agent calls each, run in sequence, so a batch takes a few minutes.
2. One round per section (T-hgj-01). Never run a section again once it has written `verdict-NNNN.json`, whatever its
   verdict. If a batch call ends at the tool timeout, first check with `pgrep -fl '[r]eader-test-section.sh'` whether
   runs are still alive. If they are, wait for them as the verify-touched-modules skill section 4 says: a bounded
   foreground wait that ends in `blocked` at its bound. Then run each section that has neither `exit.txt` nor a live
   run on its own, in its own foreground call, after moving its partial output to `$H/out/<NNNN>.partial`. A partial run
   wrote no verdict, so this is not a second round. Record every second attempt for the Raw output section.
3. For each section, read the verdict with jq. Where `clear_runs` is below 2, also read the
   `clear_after_one_reading`, `with_aggregates` and `open_questions` fields of the three
   `$H/out/<NNNN>/retelling-<NNNN>-<i>.json` files. Do not read the full stdout. Add the section's block under the
   Results of its page, in the format and with the Outcome rule of the Report contract, in table order.
4. Commit only the report, with the message `docs(quick-261201-hgj): record the reader-test results of every
   explanatory section`.
  </action>
  <verify>
    <automated>H="${TMPDIR:-/tmp}/261201-hgj-reader-audit"; R=.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md; test "$(ls "$H"/out/90*/verdict-90*.json | wc -l | tr -d ' ')" -eq 16 && test "$(grep -c '^#### 90[1-6][1-3] ' "$R")" -eq 16 && test "$(grep -c '^- Clear after one reading: [0-3] of 3 readers$' "$R")" -eq 16 && test "$(grep -cE '^- Outcome: (reaches the reader|local gaps|content does not get across)$' "$R")" -eq 16  # verdict files [HEAD=error:1 EXPECT==16 @d1cfa67]; result blocks [HEAD=error:2 EXPECT==16 @d1cfa67]; clear lines [HEAD=error:2 EXPECT==16 @d1cfa67]; outcome lines [HEAD=error:2 EXPECT==16 @d1cfa67]</automated>
    <automated>git status --porcelain --untracked-files=all -- scripts docs README.md  # prints nothing [HEAD=absent EXPECT==absent @d1cfa67 GUARD MUTATION: any edit under scripts/ or docs/ or of README.md]</automated>
  </verify>
  <done>Every one of the 16 sections has exactly one verdict (or, after two exit-2 attempts, a recorded "no verdict"). The report holds 16 result blocks in the contract's format, with values taken from the verdict and retelling JSON, and only the report was committed.</done>
</task>

<task type="auto">
  <name>Task 3: Per-page recommendations, summary, exempt material and the consistency and scope checks</name>
  <files>.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md</files>
  <read_first>this plan's Report contract and Sections; the report; the six audited pages, whole (docs/event-model/overview.md, create-course.md, register-student.md, subscribe-student.md, unsubscribe-student.md, README.md)</read_first>
  <reversibility rating="reversible">Report text only.</reversibility>
  <action>
1. For each page, add `### Recommendation` after its Results, following the page decision rule of the Report
   contract. Write the `Recommendation:` line, the `Aggregate contrast:` line, and the evidence list the rule asks for,
   citing the section numbers. Read the page to name where a counted term first appears. Do not draft replacement text
   for any page, because the audit rewrites nothing.
2. Add `## Summary` directly after the title, following the Report contract: the table, the totals paragraph and the
   sentence on the aggregate contrast and the DOC-07 boundary. README.md's type is "reference apart from the lead".
3. Add `## Exempt reference material` and `## Raw output` at the end, following the Report contract.
4. Run the report consistency check (first automated command below). It compares every block's clear count and
   computed AD-5 verdict with the verdict JSON. Correct the report wherever it disagrees, because the JSON is the source.
5. Run `mise x -- reuse lint`, `mise x -- editorconfig-checker` and `mise x -- ./gradlew spotlessCheck --console=plain`.
   Commit only the report, with the message `docs(quick-261201-hgj): recommend per page from the reader-first audit`.
   Then run the scope check (third automated command), a single git command against d1cfa67, the planning-time HEAD
   on which the plan commit sits. It must print nothing. The only exception is `.planning/STATE.md`, if the quick
   workflow's orchestrator committed it before this executor ran; name it in the SUMMARY. If the plan commit's parent
   is no longer d1cfa67 (`git log -1 --format=%P` on the plan commit), use that parent in place of d1cfa67 and record
   the substitution in the SUMMARY.
  </action>
  <verify>
    <automated>H="${TMPDIR:-/tmp}/261201-hgj-reader-audit"; R=.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-AUDIT.md; bad=0; for v in "$H"/out/90*/verdict-90*.json; do n=$(basename "$v" .json | cut -d- -f2); c=$(mise x -- jq -r .clear_runs "$v"); p=$(mise x -- jq -r 'if .pass then "pass" else "fail" end' "$v"); b=$(awk -v n="$n" '$1 == "####" && $2 == n { f = 1; next } f && /^#/ { exit } f' "$R"); printf '%s\n' "$b" | grep -q "^- Clear after one reading: $c of 3 readers$" || { echo "clear mismatch $n"; bad=1; }; printf '%s\n' "$b" | grep -q "^- AD-5 verdict as computed: $p" || { echo "verdict mismatch $n"; bad=1; }; done; test "$bad" -eq 0 && test "$(grep -cE '^Recommendation: (keep as is|light edit|scenario-first rewrite)\.' "$R")" -eq 6 && test "$(grep -cE '^Aggregate contrast: (present|absent)' "$R")" -eq 6 && grep -q '^## Summary$' "$R" && grep -q '^## Exempt reference material$' "$R" && grep -q '^## Raw output$' "$R"  # the loop was dry-run in zsh on fake verdicts at planning time and must print no mismatch; recommendation lines [HEAD=error:2 EXPECT==6 @d1cfa67]; contrast lines [HEAD=error:2 EXPECT==6 @d1cfa67]; Summary, Exempt reference material and Raw output headings [HEAD=error:2 EXPECT==present @d1cfa67]</automated>
    <automated>mise x -- reuse lint && mise x -- editorconfig-checker && mise x -- ./gradlew spotlessCheck --console=plain  # regression guards; all three exited 0 at d1cfa67 with this plan in the tree</automated>
    <automated>git diff --name-only d1cfa67 HEAD -- . ':(exclude).planning/quick/261201-hgj-audit-the-explanatory-documentation-agai'  # prints nothing; only .planning/STATE.md may appear, see action step 5 [HEAD=absent EXPECT==absent @d1cfa67 GUARD MUTATION: a commit that touches a file outside the quick task directory]</automated>
  </verify>
  <done>Each page has a recommendation (keep as is, light edit or scenario-first rewrite), its aggregate-contrast line and evidence that cites section numbers. The Summary, Exempt reference material and Raw output sections exist. Every clear count and computed verdict in the report equals its verdict JSON. reuse lint, editorconfig-checker and spotlessCheck pass, and the commits from the plan commit on touch only the quick task directory.</done>
</task>

</tasks>

## Points

The judges' checklists, one block per tested section, written at planning time from each section's own content. A
block's position in the committed plan fixes it before any run. The executor never edits it (T-hgj-01). Each block has
the three headings the judge task expects. Under a heading on which the section says nothing, the block holds one point
that starts `Nothing to convey:`, and the report marks that heading n/a.

```text
<!-- points-9011:begin -->
Scenario
- In the order a user meets them: a student is registered, a course is created, the student subscribes to the course,
  and the student gives the seat up again.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Each of the four commands is a separate slice with its own decision model and its own consistency boundary, and the
  page lays them out on one timeline.
<!-- points-9011:end -->

<!-- points-9012:begin -->
Scenario
- One timeline shows each of the four commands followed by the event it records: RegisterStudent then
  StudentRegistered, CreateCourse then CourseCreated, SubscribeStudent then StudentSubscribed, UnsubscribeStudent then
  StudentUnsubscribed.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A command decides from events that other commands appended: SubscribeStudent reads the earlier StudentRegistered and
  CourseCreated, and UnsubscribeStudent reads the subscription of the student to the course.
- An event that other slices read appears once on the board, where it is first appended, and keeps one type name on
  every page.
<!-- points-9012:end -->

<!-- points-9013:begin -->
Scenario
- Four commands, each with its own page: register a student, create a course, subscribe a student to a course and
  unsubscribe a student from a course.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Each command's decision covers only a narrow part of the history: the registrations of one student; the creations of
  one course ID and of one normalised name; the seats of one course and the courses of one student; the subscriptions
  of one pair of course and student.
- So only commands on the same student, course ID, name, course or pair conflict, and commands on different ones never
  do.
<!-- points-9013:end -->

<!-- points-9021:begin -->
Scenario
- An admin creates a course with a client-generated ID, a name and a capacity between 1 and 1000, and gets Created or a
  rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Two rules guard the creation, checked in a fixed order: an existing course ID is reported before a taken name, so a
  repeated command always gets the same code.
- Names are compared in one normalised form (NFKC, white space collapsed, trimmed, lower case), so "Event Modeling",
  "event MODELING" and the same words in full-width letters are one name.
<!-- points-9021:end -->

<!-- points-9022:begin -->
Scenario
- Admins create courses: with a new name, with a name another course holds in another spelling, with an ID that
  exists, by repeating the same command, and twelve admins creating one name at the same time.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A creation with an existing ID is rejected with course-already-exists and one with a taken normalised name with
  course-name-taken; the ID rule is reported first, and a rejection appends no event.
- A course of another name does not affect the decision, because the decision reads only the creations of its own ID
  and its own normalised name.
- When twelve admins create one name at once, exactly one course is created: the other attempts conflict, are retried
  transparently, see the winner and are rejected with course-name-taken.
<!-- points-9022:end -->

<!-- points-9023:begin -->
Scenario
- Two creations at the same time, with the same course ID or with names that normalise to the same name, or with a
  different ID and a different name.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the course creations that carry this ID or this normalised name, so two creations with
  different IDs and different names never conflict, while a concurrent creation of the same ID or name does.
- Even the very first creation of an ID or a name is written on a condition that rejects a concurrent creation of the
  same ID or name.
<!-- points-9023:end -->

<!-- points-9031:begin -->
Scenario
- An admin registers a student with an ID and a name, and gets Registered or a rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The name is trimmed and limited to 100 characters before the command exists, so the decision never sees a blank
  name.
<!-- points-9031:end -->

<!-- points-9032:begin -->
Scenario
- An admin registers a new student, a student whose ID is already registered, and a student while another student is
  registered.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A second registration of the same ID is rejected with student-already-registered and appends no event.
- Another student's registration does not affect the decision, because the decision reads only the registrations of
  this one student ID.
<!-- points-9032:end -->

<!-- points-9033:begin -->
Scenario
- Two registrations at the same time, of the same student ID or of different students.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the registrations of this one student, so registrations of different students never
  conflict, while a concurrent registration of the same ID does.
- Even the very first registration is written on a condition that rejects a concurrent registration of the same ID.
<!-- points-9033:end -->

<!-- points-9041:begin -->
Scenario
- A student subscribes to a course, and gets Subscribed or a rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- One decision spans one course and one student, because it protects two rules at once: a course never holds more
  students than its capacity, and a student never holds more than three courses at the same time.
- The rules are checked in a fixed order (unknown student, unknown course, already subscribed, three-course limit,
  full course), and a command that breaks several gets the first.
- A command that runs out of conflict retries gets a typed overload, a failure of the infrastructure and not a
  business rejection.
<!-- points-9041:end -->

<!-- points-9042:begin -->
Scenario
- Students subscribe to courses: with a free seat, for the last seat, to a full course, to a fourth course, as unknown
  students or to unknown courses, and in races such as forty students for ten seats and one student for four courses
  at the same time.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A rejection appends nothing, and when several rules are broken the first in a fixed order is reported.
- Subscriptions of other students to other courses do not affect the decision and never conflict with it.
- In a race, conflicting attempts are retried without the caller noticing: forty students for ten seats end with
  exactly ten subscribed and thirty rejected as course-full, and one student racing for four courses ends with exactly
  three, with no technical error for any caller.
<!-- points-9042:end -->

<!-- points-9043:begin -->
Scenario
- Two subscriptions at the same time compete for the last seat of a course, or for the third course of one student,
  while other students subscribe to other courses.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads the events of one course (its creation, the subscriptions to it and the seats given up) and of
  one student (the registration, the student's subscriptions and the seats given up).
- A subscription conflicts only with a concurrent change of the seats taken in this course or of the courses held by
  this student; subscriptions of other students to other courses never cause a retry.
- A course rename that a coming phase adds is not among the event types the decision reads, so it never conflicts with
  a subscription.
<!-- points-9043:end -->

<!-- points-9051:begin -->
Scenario
- A student gives up a seat in a course, and gets Unsubscribed or the rejection not-subscribed.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The only rule is that this pair of course and student holds a seat now, which means its last subscription event is a
  subscription.
- An unknown student or an unknown course gets the same answer, not-subscribed, on purpose, because the decision
  checks no existence; the existence rules belong to subscribing.
<!-- points-9051:end -->

<!-- points-9052:begin -->
Scenario
- A student unsubscribes after subscribing, without ever having subscribed, a second time, after subscribing again,
  and at the same moment as another pair subscribes and a course is created.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Only the last subscription event of the pair counts: when it is a subscription the result is Unsubscribed;
  otherwise, including for an unknown student or course, the result is not-subscribed and nothing is appended.
- The decision does not read the student's other courses or the course's other students, and an unsubscribe, a
  subscription of another pair and a course creation at the same moment conflict with nothing.
<!-- points-9052:end -->

<!-- points-9053:begin -->
Scenario
- One student unsubscribes from one course while other changes happen at the same time, to the same pair or to other
  students and courses.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the subscription and unsubscription events of exactly this pair, so it conflicts only with a
  concurrent change of the same pair, never with the student's other courses or the course's other students.
- It never reads the course or the student themselves, and even with no events yet the write carries the condition
  that rejects a concurrent change of the pair.
<!-- points-9053:end -->

<!-- points-9061:begin -->
Scenario
- The project is a reference implementation of the domain where students subscribe to courses, built on Axon
  Framework 5 to production-grade standards and aimed at developers moving from Axon 4 aggregates.

With aggregates
- Nothing to convey: the section names aggregates only as what the project replaces and says nothing about what
  happens with them.

With DCB
- The project uses Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article "Killing the
  Aggregate".
<!-- points-9061:end -->
```

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository docs → reader agents (`claude -p`) | The page text is sent to fresh print-mode agents. The text is the project's own public documentation |
| agent answers → audit report | Model output is data. It reaches the report only through jq over schema-checked JSON |
| temporary harness → repository | The copy of the script, the section files and the raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-hgj-01 | Tampering | Points, prompts and rounds | medium | mitigate | The points are fixed in this committed plan before any run, and the executor never edits them. The prompts, schemas, flags and `verdict.jq` come from a copy that `diff` shows differs only in line 152 (Task 1 gate). Each section gets one round, and a section that wrote a verdict is never run again (Tasks 1 and 2) |
| T-hgj-02 | Repudiation | Report figures | medium | mitigate | Every value comes from the verdict and retelling JSON through jq. The Task 3 check compares every block's clear count and computed verdict with its JSON. The report records the harness diff, HEAD, Claude Code version, the model alias and the attempts per section |
| T-hgj-03 | Elevation of privilege | Reader and judge agents | low | mitigate | The copy keeps `--tools ""`, `--safe-mode` and `--no-session-persistence`. It runs each agent from its own output directory under `$TMPDIR` and checks each answer against its schema before reading a field |
| T-hgj-04 | Tampering | Repository scope | medium | mitigate | The harness writes only under `$TMPDIR`. The `git status` guard runs in Tasks 1 and 2, and the `git diff --name-only` scope check from the plan commit runs in Task 3. `scripts/adr/` is read, never written |
| T-hgj-05 | Information disclosure | Page text sent to the model provider | low | accept | The text is the public documentation of this public repository, and no secret, credential or personal data beyond the published author line is sent |
| T-hgj-06 | Denial of service | Long agent runs and tool timeouts | low | mitigate | Each batch runs in the foreground under the maximum tool timeout. A timed-out batch is waited for with a bounded wait (verify-touched-modules section 4), and only sections without a verdict run again (Task 2) |
| T-hgj-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope. The work uses Claude Code, jq through `mise x --` and tools already pinned in `mise.toml` and `mise.lock` |
</threat_model>

<verification>
- The temporary harness differs from `scripts/adr/reader-test.sh` in exactly line 152, and nothing under `scripts/adr/`
  changes.
- All 16 sections have exactly one verdict from one round of three readers and three judges.
- The report follows the Report contract: six page sections, 16 result blocks, six recommendations, Summary, Exempt
  reference material and Raw output. Every clear count and computed AD-5 verdict equals its JSON.
- `git diff --name-only d1cfa67 HEAD` lists only files in the quick task directory (and `.planning/STATE.md` only if
  the quick orchestrator committed it).
- `mise x -- reuse lint`, `mise x -- editorconfig-checker` and `mise x -- ./gradlew spotlessCheck --console=plain` pass.
</verification>

<success_criteria>
- The author can read, per page and section, which terms and references a reader from aggregates could not follow
  (counted by AD-5, plus the one-reader-only hints), how many readers found the text clear, and which points of the page's
  own content did not get across.
- Each page carries one evidence-backed recommendation (keep as is, light edit or scenario-first rewrite), and the
  reference material the rule exempts is named.
- No documentation, script or test changed.
</success_criteria>

<output>
Create `.planning/quick/261201-hgj-audit-the-explanatory-documentation-agai/261201-hgj-SUMMARY.md` when done. It names the
report, the recommendation per page, the section outcome counts, the attempts per section and the value of `$H`.
</output>
