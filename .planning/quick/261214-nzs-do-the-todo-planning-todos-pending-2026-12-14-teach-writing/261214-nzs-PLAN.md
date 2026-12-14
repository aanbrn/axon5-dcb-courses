---
phase: quick-261214-nzs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/templates/doc-page.md
  - .planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
files_deleted:
  - .planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
autonomous: true
requirements: [AIDEV-02, UPS-03]

must_haves:
  truths:
    - "The pattern of `.claude/skills/writing-for-readers/SKILL.md` holds a sixth point, the detail tree, as a rule for every text a person reads: the text and every section of it open with their top level of about 5-7 points, then descend one level at a time with about 5-7 points per step, and a longer list splits into labelled groups; the count is a measure of attention that limits the points at one level and never the length of a text"
    - "The section Before drafting tells the writer to sketch the detail tree from the list of facts before the first sentence"
    - "The section Why cites the Solution, Behavior change and Verification sections of the UP-0035 pull request draft as the reason: flat lists of implementation details that no review round flagged, much clearer by the author's reading once rewritten top level first"
    - "Check before showing a draft has a seventh yes-or-no question on the detail tree, and the reader-pass brief has a fifth question in plain words that the reader can answer from the brief alone (where a section or a list gave more parts at once than the reader could keep in mind, before telling what its main parts are), uses no term of the skill, names no count and no size, and its closing sentence asks for these five kinds of finding"
    - "The skill still says that no check lets a model decide whether a text is clear, its No length norms bullet says that the detail-tree count is per level and never a length, and its triage accepts a regrouping that puts the top level before the details"
    - "The pull request body bullet of `upstream-contribution` points to the detail tree of `writing-for-readers` with UP-0035 as the reason, `docs/templates/doc-page.md` lays out a page as a detail tree instead of allowing any number of second-level headings (the page's own second-level headings replace `## Content` as the top level, third-level headings are the next level, one heading level per step, and the comment's keep-a-section sentence says the same), and `docs/templates/upstream-issue.md` is unchanged, with the reason in the todo outcome"
    - "The front matter description of both skills is unchanged, so the generated sections of `.claude/CLAUDE.md` still match their sources and the `claude-md` lint step passes without a regeneration"
    - "The todo sits under `.planning/todos/completed/` with `status: completed`, a `completed:` date and an `## Outcome (<date>)` section whose first sentence says what was done, and the commit that closes it records the pending file as deleted"
    - "`mise x -- ./gradlew spotlessCheck --console=plain` and `mise x -- scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "The detail-tree rule (pattern point 6), its sketch step, its UP-0035 reason, the check question 7, the reader-pass question 5 and the triage of a regrouping"
      contains: "detail tree"
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The pull request body bullet that points to the detail tree"
      contains: "detail tree"
    - path: "docs/templates/doc-page.md"
      provides: "A page shape laid out as a detail tree, with a pointer to the writing-for-readers skill"
      contains: "writing-for-readers"
    - path: ".planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md"
      provides: "The closed todo with its outcome"
      contains: "## Outcome ("
  key_links:
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/upstream/0035-detekt-plugin-default-language-version.md"
      via: "the UP-0035 bullet of the section Why names the record and its section Pull request draft as the reason"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the pull request body bullet names the detail tree of `writing-for-readers` instead of repeating the rule"
    - from: "docs/templates/doc-page.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the template comment points to the skill for the detail tree of a page"
    - from: ".planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the Outcome section names what changed in the skill, the two shapes and the template left unchanged"
---

<objective>
Do the todo `2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md`: teach the `writing-for-readers`
skill the author's rule of 2026-12-14 that every text a person reads, and every section of it, goes from general to
specific as a tree of detail, about 5-7 points per level; add the matching question to the check before a draft is shown
and to the reader-pass brief; check the pull request body shape of `upstream-contribution` and the two templates
`docs/templates/upstream-issue.md` and `docs/templates/doc-page.md`; and close the todo with its outcome.

Purpose: the Solution, Behavior change and Verification sections of the UP-0035 detekt pull request draft were long flat
lists of implementation details, and no review round, fact pass or reader pass, flagged them. Rewritten top level first,
they became much clearer by the author's reading. The skill says where a text enters and how new ideas arrive, but not
how its detail is laid out, and neither its check nor the reader pass asks about it.

Output: the updated skill, the pointer in `upstream-contribution`, the updated page template, the unchanged issue
template with its reason, and the closed todo under `.planning/todos/completed/`.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@docs/templates/upstream-issue.md
@docs/templates/doc-page.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (2026-12-14, batch base `c78062c3`, the `base_revision` of
`.planning/quick-batches/261214-nzq/BATCH.json`):

- The todo is the whole brief. Its rule: a person can focus on only about 5-7 details at once, so a text gives the 5-7
  points of its top level first, then goes one level down, again about 5-7 at a time, and so on down the tree; a longer
  list splits into labelled groups. The count limits the items per level, never the length of the text.
- The reason lives in `docs/upstream/0035-detekt-plugin-default-language-version.md`, section "Pull request draft"
  (lines 531 to 663 at the base). Its current shape is the good example: Solution opens with "The idea is to do what the
  Kotlin compiler does", then the three guard conditions as bold bullets, then how the range gets into the plugin and the
  precedence in detail; Behavior change opens with "In short:", then two labelled groups ("Versions set on the compile
  task:", "Versions set on the detekt task itself:"), then "Everything else stays" and "Limits."; Verification opens with
  "The change is checked in three ways", then the labelled lists "The spec:", "The build:" and "By hand:". The record is
  read-only for this plan: agent edits of upstream records are denied (quick task 261213-v8a), and nothing here needs
  one.
- `writing-for-readers` at the base: The pattern has 5 numbered points; point 5 says length is not the measure. "Check
  before showing a draft" has 6 numbered yes-or-no questions. The reader-pass brief (the `text` block that starts with
  "Read the text below once") has 4 numbered questions and a closing sentence that names how many kinds of finding to
  report. The triage under "Reader pass in the reviews" has 3 bullets, and the section's paragraph that says when the
  pass runs is followed by the rule "Never add a remark about the size of the text or a target size to either request."
  The section Why has 2 bullets (UP-0026 and UP-0031), each ending with a `Reason:` sentence. "Not this skill" opens
  with the bullet "No length norms". "Start here" holds the sentence "No check lets a model decide whether a text is
  clear." The triage bullet "Point 4 keeps those in the record." refers to pattern point 4 by number.
- `upstream-contribution` defers every writing rule to `writing-for-readers` ("This skill adds the upstream rules on top
  of it", "It never repeats them"). Its section "Size and scope of a fix pull request" holds the body bullet ("The body
  holds the problem, the solution, the migration, one paragraph on the alternative and the verification, ..."), and
  every rule of that skill names its reason as `Reason: <record> on <date>`.
- `docs/templates/doc-page.md`: the Content section's placeholder lets a page use any number of second-level headings,
  which contradicts a top level of about 5-7 points. `docs/templates/upstream-issue.md` has six short fixed sections (Where
  a user hits this, Environment and versions, Steps to reproduce, Expected behavior, Actual behavior, Likely place),
  each held to a few sentences, a numbered list of steps or one output.
- No check reads the content of either template or of either skill beyond the lint steps; the two skill files are hand
  wrapped at 120 columns (Spotless and editorconfig-checker skip `.claude/`), typos and latin-script check them, and Vale
  does not. `docs/templates/*.md` are formatted by Prettier in `spotlessCheck` (`proseWrap: preserve`, width 120) and
  linted by Vale, typos and latin-script. No line after the front matter of the three files is longer than 120 columns.
- Each skill's front matter `description` feeds the generated Project Skills section of `.claude/CLAUDE.md` (ADR-0028);
  the `claude-md` step of `scripts/lint.sh` fails when a generated section differs from its source.
- Sibling items of batch 261214-nzq: 261214-nzr may edit `writing-for-readers` only to state the review model, in the
  first paragraph of "Reader pass in the reviews" (the one that says the fresh agent and Codex each run the pass) or the
  paragraph after the brief that says what a Codex request appends; it owns `docs/tooling.md`. 261214-nzt owns
  `.planning/STATE.md` and the `orchestrate-gsd` skill. This item touches neither of those paragraphs nor those files;
  the batch coordinator updates `.planning/STATE.md`.
- `gsd_run query commit` can leave a staged deletion out of a scoped commit (UP-0033), so the todo move is committed
  with plain git. In an agent worktree the GSD install is absent (`/.claude/*` is git-ignored); its tools live in the
  main checkout, the parent directory of `git rev-parse --path-format=absolute --git-common-dir`.
- A completed todo carries `completed: <date>`, `status: completed` and an `## Outcome (<date>)` section, as
  `.planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md` shows.
  `node <main checkout>/.claude/gsd-core/bin/gsd-tools.cjs todo complete <filename>` sets both fields and moves the
  file; it does not touch git.
</context>

<tasks>

<!-- planner-discipline-allow: top level -->

<task type="tracer">
  <name>Task 1: Teach writing-for-readers the detail tree, from the pattern to its check and the reader-pass brief</name>
  <files>.claude/skills/writing-for-readers/SKILL.md</files>
  <precondition>The batch base `c78062c3` is an ancestor of HEAD (`git merge-base --is-ancestor c78062c3 HEAD` exits 0), because the gates below compare against it.</precondition>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md (the whole file, once)
    - .planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
    - docs/upstream/0035-detekt-plugin-default-language-version.md lines 531 to 663 (the pull request draft, read-only)
  </read_first>
  <action>
Wire the one rule through every place of the skill that a writer or a reviewer uses, as the todo asks. Name the rule
"the detail tree" everywhere, write the count as `about 5-7` with an ASCII hyphen, hand-wrap at 120 columns, and leave
the front matter (`name`, `description`) unchanged: the description says when to load the skill, which this rule does
not change, so `.claude/CLAUDE.md` needs no regeneration.

1. The pattern: append point 6, after point 5, so that the numbers of points 1 to 5 and the triage's reference to point 4
   stay valid. Content: lay out the detail as a tree, from general to specific, the detail tree. A reader holds about 5-7
   details at once, so the text, and every section of it, opens with its top level of about 5-7 points, then goes one
   level down, again about 5-7 points per step, and so on down the tree. A longer list splits into labelled groups, each
   label a point of the level above. The count measures attention: it limits the points at one level, never the length
   of the text, which point 5 leaves to the meaning.
2. Before drafting: right after the sentence that tells the writer to list the facts the reader needs and to write from
   that list, add one sentence that sketches the detail tree from that list before the first sentence of the text: the
   top level, and under each point its next level (point 6).
3. Why: add a third bullet after the UP-0031 bullet, in the form of the two existing ones, as the reason for point 6. It
   says that the Solution, Behavior change and Verification sections of the UP-0035 detekt pull request draft were long
   flat lists of implementation details that no review round, fact pass or reader pass, flagged; that rewritten top
   level first they read much clearer to the author; and how: Solution gives the idea of the fix, then its three guard
   conditions, then the mechanism; Behavior change a one-sentence summary, then the cases grouped by where a version is
   set; Verification the three ways of checking, then one labelled list for each. End it with
   `Reason: UP-0035, section Pull request draft, 2026-12-14.` Name no quick task id in it; the record is the reason.
4. Check before showing a draft: append question 7, a yes-or-no question on the draft like the others: "Does the text,
   and every section of it, give its top level before any detail, with about 5-7 points per level, and does every
   longer list come in labelled groups (the detail tree)?"
5. Reader pass in the reviews, the brief: add question 5 after question 4. The reader of the brief has nothing but the
   brief and the text, so the question uses plain words that need no term of this skill. It must not say "top level" or
   "detail tree", which the brief never defines. Write it exactly: "5. Where did a section or a list give you more parts
   at once than you could keep in mind, before telling you what its main parts are? Quote where it starts." Change
   the closing sentence of the brief that tells the reader how many kinds of finding to report so that it reads
   "Report only these five kinds of finding." and keep the rest of that line. The brief names no number of points and
   says nothing about the size of the text, because the section forbids a remark about size or a target size in either
   request; the reader reports where it lost hold, and the author's agent maps that to point 6.
6. Triage, in the same section: add a fourth bullet after "Accept a cut that the reader would not miss.", opening with
   "Accept a regrouping" like its neighbours open with "Accept" or "Decline". Content: accept a regrouping that gives the
   reader the top level before the details (point 6), because it moves and groups what is there and adds no analysis.
7. Not this skill: keep the bullet "No length norms" and its first sentence, and add one sentence to it: the about 5-7 of
   the detail tree counts the points at one level of the tree, never words, sentences, paragraphs or the length of a
   text.

Leave untouched: "Start here" (its sentence that no check lets a model decide whether a text is clear stays as it is),
"By kind of text", "Sources", the first paragraph of "Reader pass in the reviews" and the paragraph after the brief
about a Codex request (sibling 261214-nzr may state the review model there), and every other line. Add no script, gate
or verdict: the new question gives findings only, like the rest of the check and the pass.

Commit the file with plain git: `docs(quick-261214-nzs): teach writing-for-readers the detail tree`.
  </action>
  <verify>
    <automated>
set -e; F=.claude/skills/writing-for-readers/SKILL.md
sec() { awk -v h="$1" '$0==h{f=1;next} /^## /{f=0} f' "$F"; }; brief() { awk '/^Read the text below once/{f=1} f{print} /^The text: /{f=0}' "$F"; }; joined() { tr '\n' ' ' < "$F" | tr -s ' ' | grep -o "$1" | wc -l | tr -d ' '; }
test "$(sec '## The pattern' | grep -c '^6\. ')" -ge 1 # [HEAD=0 EXPECT>=1] pattern point 6 added
test "$(sec '## Check before showing a draft' | grep -c '^7\. ')" -ge 1 # [HEAD=0 EXPECT>=1] check question 7 added
test "$(brief | grep -c '^5\. ')" -ge 1 # [HEAD=0 EXPECT>=1] brief question 5 added
test "$(brief | grep -c -E '[0-9]+ ?(-|to) ?[0-9]+|seven' || true)" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: a count of points written into the brief] the brief names no count
test "$(brief | tr '\n' ' ' | tr -s ' ' | grep -o 'before telling you what its main parts are' | wc -l | tr -d ' ')" -ge 1 # [HEAD=0 EXPECT>=1] question 5 in plain words
test "$(brief | tr '\n' ' ' | tr -s ' ' | grep -c 'top level' || true)" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: the undefined term written into the brief] the brief uses no term of the skill
test "$(joined 'these five kinds of finding')" -ge 1 # [HEAD=0 EXPECT>=1]
test "$(joined 'these four kinds of finding')" -eq 0 # [HEAD=1 EXPECT==0]
test "$(joined 'detail tree')" -ge 3 # [HEAD=0 EXPECT>=3] pattern, Before drafting, check and Not this skill name the rule
test "$(joined 'Reason: UP-0035')" -ge 1 # [HEAD=0 EXPECT>=1] the reason bullet in Why
test "$(joined 'Accept a regrouping')" -ge 1 # [HEAD=0 EXPECT>=1] the regrouping triage bullet
test "$(joined 'No check lets a model decide whether a text is clear')" -ge 1 # [HEAD=1 EXPECT>=1 GUARD MUTATION: the Start here sentence on model verdicts deleted or reworded]
test "$(joined 'Never add a remark about the size of the text')" -ge 1 # [HEAD=1 EXPECT>=1 GUARD MUTATION: the size-remark rule of the reader pass deleted or reworded]
test "$(joined 'No length norms')" -ge 1 # [HEAD=1 EXPECT>=1 GUARD MUTATION: the No length norms bullet deleted or reworded]
test "$(awk 'NR>4 && length > 120' "$F" | wc -l | tr -d ' ')" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: a new line longer than 120 columns]
d=$(git diff c78062c3 -- "$F") && test "$(printf '%s\n' "$d" | grep -c '^[-+]description:' || true)" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of the description line]
mise x -- scripts/lint.sh typos latin-script claude-md
    </automated>
  </verify>
  <done>The skill holds the detail tree as pattern point 6, the sketch step in Before drafting, the UP-0035 reason in Why, check question 7, brief question 5 in plain words that use no term of the skill, with the closing sentence naming five kinds, the regrouping triage bullet and the per-level clarification of No length norms; the brief names no count or size; the sentence that no check lets a model decide clarity is unchanged; the description is unchanged; every gate above passes and the commit exists.</done>
</task>

<task type="auto">
  <name>Task 2: Point the pull request body shape and the page template at the detail tree, and check the issue template</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, docs/templates/doc-page.md</files>
  <read_first>
    - .claude/skills/upstream-contribution/SKILL.md (Start here, and the section "Size and scope of a fix pull request")
    - docs/templates/doc-page.md
    - docs/templates/upstream-issue.md
    - .claude/skills/writing-for-readers/SKILL.md (pattern point 6 as Task 1 wrote it)
  </read_first>
  <action>
Apply the rule where a shape would otherwise contradict it or where the UP-0035 failure happened, as pointers to the
skill and never as a copy of it, because `upstream-contribution` never repeats a rule of `writing-for-readers`.

1. `.claude/skills/upstream-contribution/SKILL.md`, section "Size and scope of a fix pull request", the body bullet:
   append one sentence and its reason in the form the skill uses. Content: each part of the body opens with its top
   level before its details, the detail tree of `writing-for-readers`; `Reason: UP-0035 on 2026-12-14`, whose Solution,
   Behavior change and Verification sections read clearly only after that rewrite. Do not restate the count or the
   other parts of the rule. Leave the front matter and every other line unchanged. Hand-wrap at 120 columns.
2. `docs/templates/doc-page.md`: replace the placeholder text under `## Content` (the sentence that lets a page use any
   number of second-level headings). The template's `## Content` heading is itself a placeholder: a page drops it and
   puts its own second-level headings in its place, beside Purpose and audience, Related decisions and Related tests,
   so no second-level heading ever sits under `## Content`. The replacement must say that, and must name one heading
   level per step of the tree. It opens with the exact words "Replace this heading with" and then says: the
   second-level headings that take its place are the top level of the page's detail tree, about 5-7 of them, each
   answering one question; the next level down is third-level headings under one of them, one heading level per step,
   for a topic that needs more; a long list splits into labelled groups; the count is per level, not a length for the
   page. Keep the words "third-level headings" in it, because the gate below checks them. In the HTML comment, change
   the sentence that keeps a section only when it has something to say and names its two exceptions, so that it agrees
   with the placeholder: Purpose and audience is kept on every page, and Content is never kept as a heading because the
   page's own second-level headings always take its place. Write the second exception with the exact words "take the
   place of Content", for example "Keep a section only when it has something to say, except Purpose and audience, which
   every page keeps; the page's own second-level headings always take the place of Content." Then, after the sentence
   about one named audience per page, add one sentence that points
   to the detail tree of the `writing-for-readers` skill by its path `.claude/skills/writing-for-readers/SKILL.md`. Keep
   the front matter, the headings and the other text. Run `mise x -- ./gradlew spotlessApply --console=plain` if
   Prettier reformats anything.
3. `docs/templates/upstream-issue.md`: read it and leave it unchanged. Reason, for the todo outcome in Task 3: its
   sections are already the fixed top level of a user report, the template and `upstream-contribution` hold each one to
   a few sentences, a numbered list of steps or one output, and pattern point 6 of `writing-for-readers`, which
   `upstream-contribution` loads first for every upstream text, covers a section that grows.

Commit both files with plain git:
`docs(quick-261214-nzs): point the pull request body and the page template at the detail tree`.
  </action>
  <verify>
    <automated>
set -e; U=.claude/skills/upstream-contribution/SKILL.md; D=docs/templates/doc-page.md
joined() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -o "$1" | wc -l | tr -d ' '; }
test "$(joined 'detail tree' "$U")" -ge 1 # [HEAD=0 EXPECT>=1]
test "$(joined 'UP-0035' "$U")" -ge 1 # [HEAD=0 EXPECT>=1]
test "$(joined 'as many second-level headings as the topic needs' "$D")" -eq 0 # [HEAD=1 EXPECT==0]
test "$(joined 'writing-for-readers' "$D")" -ge 1 # [HEAD=0 EXPECT>=1]
test "$(joined 'detail tree' "$D")" -ge 1 # [HEAD=0 EXPECT>=1]
test "$(awk '/^## Content$/{f=1;next} /^## /{f=0} f' "$D" | tr '\n' ' ' | tr -s ' ' | grep -o 'Replace this heading with' | wc -l | tr -d ' ')" -ge 1 # [HEAD=0 EXPECT>=1] the placeholder under ## Content says the page replaces that heading
test "$(joined 'third-level headings' "$D")" -ge 1 # [HEAD=0 EXPECT>=1] the next level of the tree is one heading level down
test "$(joined 'take the place of Content' "$D")" -ge 1 # [HEAD=0 EXPECT>=1] the comment's keep-a-section sentence agrees with the placeholder
test "$(joined 'except Purpose and audience and Content' "$D")" -eq 0 # [HEAD=1 EXPECT==0] the comment no longer keeps Content as a heading
n=$(git diff --numstat c78062c3 -- docs/templates/upstream-issue.md) && test -z "$n" # [HEAD=absent EXPECT==absent GUARD MUTATION: any edit of the issue template] the issue template is unchanged
test "$(awk 'NR>4 && length > 120' "$U" | wc -l | tr -d ' ')" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: a new line longer than 120 columns]
d=$(git diff c78062c3 -- "$U") && test "$(printf '%s\n' "$d" | grep -c '^[-+]description:' || true)" -eq 0 # [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of the description line]
mise x -- ./gradlew spotlessCheck --console=plain
mise x -- scripts/lint.sh vale typos latin-script claude-md
    </automated>
  </verify>
  <done>The body bullet of `upstream-contribution` points to the detail tree with UP-0035 as its reason and restates no count; the page template says that a page replaces `## Content` with its own second-level headings as the top level of its detail tree and goes down with third-level headings, one heading level per step, and points to the skill; the issue template is unchanged; spotlessCheck and the lint steps pass and the commit exists.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo with its outcome and pass the full lint on the committed tree</name>
  <files>.planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md (removed), .planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
    - .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md (the outcome form)
    - .claude/skills/verify-touched-modules/SKILL.md (sections 2 and 6: what to run and what to report)
  </read_first>
  <action>
Close the todo: from the worktree root run `node <main checkout>/.claude/gsd-core/bin/gsd-tools.cjs todo complete
2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md`, with the main checkout taken from
`git rev-parse --path-format=absolute --git-common-dir`; it moves the file to `.planning/todos/completed/` and sets
`completed` and `status`. Append an `## Outcome (<date>)` section with the execution date, ASCII only, that names no
language preference of the author. Its first sentence says that quick task 261214-nzs did it. Then short bullets:

- The skill `writing-for-readers` holds the detail tree as point 6 of its pattern, a sketch step in Before drafting, the
  UP-0035 pull request sections as the reason in Why, question 7 of the check, question 5 of the reader-pass brief and a
  triage bullet that accepts a regrouping; No length norms says that the count is per level, never a length, and no
  check lets a model decide clarity.
- `upstream-contribution` points its pull request body bullet to the detail tree (reason UP-0035), and
  `docs/templates/doc-page.md` lays out a page as a detail tree with a pointer to the skill.
- `docs/templates/upstream-issue.md` stays unchanged, with the reason from Task 2.
- The skill descriptions are unchanged, so `.claude/CLAUDE.md` needed no regeneration.

Do not edit `.planning/STATE.md`; the batch coordinator and sibling 261214-nzt own it.

Commit the move as one change with plain git, not through `gsd_run query commit` (UP-0033): stage both paths explicitly
with `git add -A -- <pending path> <completed path>`, commit
`docs(quick-261214-nzs): close the todo on the detail tree of writing-for-readers`, and check that the commit records
the deletion of the pending path. Then run the full `mise x -- scripts/lint.sh` on the committed tree, as the Working
Rules require before a push, and report every command with its exit status per `verify-touched-modules`.
  </action>
  <verify>
    <automated>
set -e; P=.planning/todos/pending/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md; C=.planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md
test -f "$C" && ! test -e "$P" # [HEAD=0 EXPECT==1] the todo sits under completed only
test "$(grep -c '^status: completed$' "$C")" -ge 1 # [HEAD=error:2 EXPECT>=1]
test "$(grep -c -E '^completed: [0-9]{4}-[0-9]{2}-[0-9]{2}$' "$C")" -ge 1 # [HEAD=error:2 EXPECT>=1]
test "$(grep -c '^## Outcome (' "$C")" -ge 1 # [HEAD=error:2 EXPECT>=1]
l=$(git log --no-renames --name-status --format= c78062c3..HEAD -- "$P") && test "$(printf '%s\n' "$l" | grep -c '^D' || true)" -ge 1 # [HEAD=0 EXPECT>=1] the deletion is committed
s=$(git status --short -- .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md docs/templates/doc-page.md docs/templates/upstream-issue.md .planning/todos/pending .planning/todos/completed) && test -z "$s" # run from the executor's own worktree root; scoped to this item's paths, because the main checkout holds untracked sibling quick directories
mise x -- scripts/lint.sh
    </automated>
  </verify>
  <done>The todo is under `.planning/todos/completed/` with `status: completed`, a `completed:` date and an Outcome section whose first sentence says what was done; the pending file's deletion is in the commit; this item's paths have no uncommitted change in the executor's worktree; the full lint passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository text to the public | The skills, the template and the todo outcome become public when the batch pull request merges |
| skill text to every later agent | Every agent that writes or reviews a text for people loads `writing-for-readers`; a wrong rule spreads to every draft |
| plan commit to git history | The todo move deletes a tracked file, which a scoped GSD commit can leave out |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261214-nzs-01 | Tampering | `writing-for-readers` check and reader-pass brief | medium | mitigate | The new check question and brief question give findings only; Task 1 adds no script, gate or verdict, keeps the sentence that no check lets a model decide clarity (invariant gate), keeps the rule against a size remark in a request (invariant gate) and keeps the brief free of any count (invariant gate), so ADR-0013's second amendment of 2026-12-12 stays intact |
| T-261214-nzs-02 | Tampering | the count of the detail tree | medium | mitigate | Point 6 and No length norms state that the count limits points per level and never the length of a text; the brief carries no number; the `upstream-contribution` pointer restates no count |
| T-261214-nzs-03 | Repudiation | the commit that closes the todo | medium | mitigate | Both paths are staged with `git add -A --` and committed with plain git, not through `gsd_run query commit` (UP-0033); Task 3 checks that the log since `c78062c3` records `D` for the pending path |
| T-261214-nzs-04 | Information disclosure | todo outcome and skill text | low | mitigate | ASCII only, no local paths, user names, e-mail addresses or language preferences of the author; the `latin-script` lint step runs on the committed tree |
| T-261214-nzs-05 | Tampering | generated `.claude/CLAUDE.md` sections | low | mitigate | Both skill descriptions stay unchanged (diff gate against `c78062c3`), and the `claude-md` lint step proves the generated sections still match their sources |
| T-261214-nzs-06 | Tampering | concurrent edit of `writing-for-readers` by sibling 261214-nzr | low | mitigate | This plan leaves the two paragraphs where the sibling states the review model untouched; the batch splits the two items into separate waves by their shared file |
| T-261214-nzs-SC | Tampering | npm/pip/cargo installs | low | accept | This plan installs no package; it uses the installed GSD, git, mise and the pinned lint tools |
</threat_model>

<verification>
- Every automated gate of Tasks 1 to 3 passes on the committed tree.
- `mise x -- ./gradlew spotlessCheck --console=plain` and `mise x -- scripts/lint.sh` exit 0 (no Kotlin or Gradle file
  changes, so no Qodana run is needed, per `verify-touched-modules` section 3).
- `git log --oneline c78062c3..HEAD` in the executor's worktree shows the three commits of this plan, and
  `git status --short` scoped to this item's paths (as in the Task 3 gate) is empty there.
</verification>

<success_criteria>
- A writer who loads `writing-for-readers` finds the detail tree in the pattern, sketches it before drafting, and checks
  it before showing a draft; a reader-pass run reports where a section or list gave more parts at once than the reader
  could keep in mind before telling what its main parts are.
- The page template gives one consistent instruction: a page replaces `## Content` with its own second-level headings.
- The skill keeps every existing guarantee: no length norm, no size remark in a request, no model verdict on clarity.
- The pull request body shape and the page template agree with the rule; the issue template is unchanged with a stated
  reason.
- The todo is closed with an outcome and its deletion is committed.
</success_criteria>

<output>
Create `.planning/quick/261214-nzs-do-the-todo-planning-todos-pending-2026-12-14-teach-writing/261214-nzs-SUMMARY.md` when done
</output>
