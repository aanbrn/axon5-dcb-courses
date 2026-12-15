---
phase: quick-261215-vhm
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
autonomous: true
requirements: [AIDEV-02, UPS-03]

estimate:
  tokens: 28000
  raw_tokens: 56000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`.claude/skills/writing-for-readers/SKILL.md` keeps its own rules word for word: the reader line of Before drafting with its reason (quick task 261212-e7v), the six points of the pattern with the detail tree, the seven questions of the check before a draft is shown, the reader-pass brief with its five questions and its no-verdict sentence, the sentence against a size remark, the triage paragraph with its ADR-0013 amendment citation and its four accept/decline bullets, the section Why with UP-0026, UP-0031, UP-0035 and the two texts that work (the README lead and forum topic 6865), Not this skill without its clarity-gate bullet, and Sources without the bug-writing-guidelines entry"
    - "The four shapes that other documents own are gone from By kind of text (upstream issue, forum topic, pull request body, ADR section for readers); the reply-in-a-running-thread bullet, the README-or-documentation-page bullet and the closing paragraph on texts read in order versus skimmed stay, as writing rules that no other document states"
    - "Every removed shape is stated by its owner: the upstream issue by ADR-0013 (amendment of 2026-12-11, Plain issue texts) and `docs/templates/upstream-issue.md`, the ADR section by `docs/templates/adr.md` (Coming from aggregates), and the forum topic shape and the first paragraph of a pull request body by `.claude/skills/upstream-contribution/SKILL.md`, which gains them in this plan"
    - "The rule that a model gives findings only and the author alone confirms clarity, and the process of the reader pass (who runs it, apart from the fact check, with the text and one reader line only), appear nowhere in the skill; ADR-0013 (second amendment of 2026-12-12) and `docs/tooling.md` section Reviews (The reader pass, Findings, not verdicts) still state them, unchanged"
    - "The skill links to no other document: it has no Markdown link, no `docs/` path span and no skill path, and the `link-cycles` lint step passes"
    - "The front-matter description of both skills is unchanged, so `.claude/CLAUDE.md` needs no regeneration and the `claude-md` lint step passes; `docs/tooling.md`, ADR-0013, ADR-0014 and `docs/templates/` are unchanged and still describe the skill correctly"
    - "`mise x -- scripts/lint.sh` and `mise x -- ./gradlew spotlessCheck --console=plain` pass on the committed tree"
  artifacts:
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "The writing discipline only: reader line, pattern with detail tree, check, reader-pass brief, triage, and the two kept writing rules of By kind of text"
      contains: "Paste this brief and fill"
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The forum topic shape and the first paragraph of a pull request body, as working details of upstream texts"
      contains: "one clear question"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the existing Start here bullet and the detail-tree pointer of the body bullet stay; the link points one way, to the owner of the writing discipline"
    - from: "docs/tooling.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "The reader pass names the section Reader pass in the reviews as the place of the brief and the triage rule; the section keeps that name and both contents"
---

<objective>
Do the todo `.planning/todos/pending/2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md` (read it in
full) by its Solution: remove from `.claude/skills/writing-for-readers/SKILL.md` every copy of a rule that another
document owns, after checking that the owner states it and adding the rule to the owner first where it does not. Keep the
skill's own rules and their reason citations word for word. Simplest first: remove, do not reword what stays.

Purpose: ADR-0029 rule 2 (one owner per rule). The copies drifted from their owners, and the author decided on
2026-12-14 that the skill links to no other document and holds no rule of another document.

Output: two changed skill files. The executor does not edit the todo or `.planning/STATE.md`; the orchestrator closes
the todo with an Outcome note from the SUMMARY table described under Output.
</objective>

<planning_decisions>
Decisions taken at planning time (report them at the final approval; do not reopen them during execution):

- By kind of text, decided per bullet. Upstream issue, pull request body, forum topic and ADR section for readers are
  shapes that other documents own, and go. Reply in a running thread (the order of a reply and what to cut) and README
  or documentation page (choosing the kind of page for the reader) are writing rules that no other document states, so
  they stay; `docs/templates/doc-page.md` has no kind-of-page rule. The closing paragraph (texts read in order versus
  skimmed, and when headings are needed) is a writing rule and stays.
- Owners. The forum topic shape is stated by no document (a repository-wide search finds it only in the skill and in
  planning records), so it goes to `upstream-contribution`, section Writing the text, which holds the working details of
  upstream texts. The pull request body parts are in `upstream-contribution` already; only the first-paragraph sentence
  is missing, so it is added there.
- The findings-only rule appears four times in the skill: lines 11-12, line 100 (the bridge to the reader pass, which
  also repeats that this check gives no verdict), lines 105-106 and line 143. All four go. The brief's own sentence that
  asks the reader for no overall verdict is part of the brief and stays.
- One wording change is forced by a removal: the sentence after the brief says "to either request", whose antecedent
  (the two runs of lines 104-105) leaves. It becomes "to the request". No other kept sentence changes.
- The bug-writing-guidelines entry of Sources goes, because its ideas (steps, expected and actual results) are the
  upstream issue shape that leaves the skill. The Simon Tatham entry stays (pattern points 1-2), and the Diataxis entry
  stays (the kept documentation page bullet).
- The front-matter description stays accurate: every kind of text it names is still served by the pattern, the check
  and the reader-pass brief. So no regeneration of `.claude/CLAUDE.md`.
- Pointing documents. `docs/tooling.md` section Reviews, ADR-0013 (lines 348, 353, 456 and 459) and ADR-0014 (section
  Project skill for texts people read) describe the skill by what stays (the writing discipline, the check, the
  reader pass, the triage criterion), so they need no edit.
</planning_decisions>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): the detector over this plan body returned `detected: false` with no
  signals, so no coverage matrix.
- Assumption delta: the scan returned `skipped: phase_unresolved`, because a quick task has no ROADMAP phase section;
  the checkpoint does not fire.
- Schema push detection (`workflow.schema_push_detection` not set): no schema file is in scope (two Markdown skill
  files only), so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below.
</checkpoint_detectors>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Line numbers below are those of HEAD 84985292; re-locate each passage with grep before editing.

Owner passages to read (only these ranges):

- `docs/adr/0013-upstream-records-and-workaround-markers.md` lines 325-329 (bullet Plain issue texts of the amendment
  of 2026-12-11), 337-365 (amendment and second amendment of 2026-12-12) and 454-459 (More Information).
- `docs/templates/upstream-issue.md` lines 13-17 (the issue shape and the issue-form sentence).
- `docs/templates/adr.md` lines 31-46 (the Coming from aggregates paragraph).
- `docs/tooling.md` lines 659-668 (which review covers what), 737-765 (The reader pass, Findings, not verdicts).
- `docs/adr/0014-claude-code-skills-and-mcp-servers.md` lines 187-201.
- `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` lines 80-87 (the four rules) and 165-179
  (Confirmation, the review question).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Move the forum topic shape to its owner and out of the skill, end to end</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, .claude/skills/writing-for-readers/SKILL.md</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md (the whole file, once)
    - .claude/skills/upstream-contribution/SKILL.md (the whole file, once)
  </read_first>
  <action>
One copy goes the whole way: owner check, addition to the owner, removal from the skill, gates.

1. Owner check. Run `git grep -n -i 'one clear question' -- '*.md'`. At HEAD it finds the skill (the example of topic
   6865 in Why and the forum-topic bullet of By kind of text) and planning records only, so no owner states the shape.
2. Add the shape to `.claude/skills/upstream-contribution/SKILL.md`, section Writing the text, as a new bullet directly
   after the issue bullet (the bullet that ends "The analysis stays in the UP record."). Wording: "A forum topic says why
   the answer is needed, gives the problem underneath in one paragraph, groups the cases by meaning with the mechanism
   first and then the effect, and ends with one clear question. Reason: forum topic 6865 of UP-0032 on 2026-12-11, a
   text the author holds as good." Wrap at 120 columns with the two-space continuation indent the file uses. No other
   line of the file changes.
3. Remove the forum-topic bullet (lines 73-74 at HEAD) from section By kind of text of
   `.claude/skills/writing-for-readers/SKILL.md`. Keep the paragraph "Two texts that work" in Why (lines 32-35), which
   cites topic 6865 as a reason, word for word.
4. Leave the front matter of both files untouched. Never run Prettier with `--write`, or `spotlessApply`, on files under
   `.claude/`; fix a format finding by hand.
5. Commit both files: `docs(261215-vhm): move the forum topic shape to upstream-contribution`.
  </action>
  <verify>
    <automated>! grep -q '^- Forum topic:' .claude/skills/writing-for-readers/SKILL.md && test "$(grep -c 'one clear question' .claude/skills/writing-for-readers/SKILL.md)" = 1 && grep -q 'one clear question' .claude/skills/upstream-contribution/SKILL.md && npx --yes prettier@3.10.2 --check .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md && mise x -- scripts/lint.sh link-cycles claude-md typos latin-script</automated>
    <!-- forum-topic bullet in the skill: [HEAD=present EXPECT==absent @84985292] -->
    <!-- 'one clear question' lines in the skill, the 6865 example left: [HEAD=2 EXPECT==1 @84985292] -->
    <!-- 'one clear question' in upstream-contribution: [HEAD=absent EXPECT==present @84985292] -->
    <!-- The Prettier check and the four lint steps pass at HEAD; they guard the edit. -->
  </verify>
  <done>The forum topic shape is stated once, in upstream-contribution with its reason; the skill keeps the topic 6865
  example as a reason; the four lint steps and the Prettier check pass; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 2: Remove the other three shapes, adding the missing pull request sentence to its owner first</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, .claude/skills/writing-for-readers/SKILL.md</files>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md lines 325-329
    - docs/templates/upstream-issue.md lines 13-17
    - docs/templates/adr.md lines 31-46
  </read_first>
  <action>
1. Owner checks; note each result for the SUMMARY table (file and line):
   a. Upstream issue: ADR-0013, amendment of 2026-12-11, bullet Plain issue texts (lines 325-329) states the command or
      API, what happened, what was expected, the steps and the output and at most one pointer; the comment of
      `docs/templates/upstream-issue.md` (lines 13-17) states the same and that the layout of an issue form wins and the
      scenario opens its first free-text field. Stated, so no owner edit.
   b. ADR section for readers: the Coming from aggregates paragraph of `docs/templates/adr.md` (lines 31-46) says the
      subsection tells one concrete moment of the courses domain and reads on its own, and `scripts/adr/shape-check.sh`
      checks its placement. Stated, so no owner edit.
   c. Pull request body: the body bullet of `.claude/skills/upstream-contribution/SKILL.md`, section Size and scope of a
      fix pull request (lines 78-81), names the parts of the body but not what its first paragraph says. Add the
      sentence "Its first paragraph says what a user of the project gains." right after the bullet's first sentence,
      which ends "(ADR-0013, amendment of 2026-12-12).", and before "Each part opens with its top level". Rewrap the
      bullet to 120 columns; no other word of it changes.
2. Remove from section By kind of text of `.claude/skills/writing-for-readers/SKILL.md`: the upstream-issue bullet
   (lines 70-72), the pull-request-body bullet (line 75) and the ADR-section bullet (line 80). Keep word for word, per
   the planning decisions: the reply-in-a-running-thread bullet, the README-or-documentation-page bullet, the closing
   paragraph on texts read in order versus skimmed, and the section heading.
3. Remove from section Sources the bug-writing-guidelines entry (line 152), whose ideas were the upstream issue shape.
   Keep every other entry.
4. Leave the front matter of both files untouched. No `--write` and no `spotlessApply` on `.claude/` files.
5. Commit both files: `docs(261215-vhm): leave the upstream and ADR shapes to their owners`.
  </action>
  <verify>
    <automated>! grep -q -e '^- Upstream issue:' -e '^- Pull request body:' -e '^- ADR section for readers:' -e 'Mozilla' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- Reply in a running thread:' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- README or documentation page:' .claude/skills/writing-for-readers/SKILL.md && grep -q 'read in order' .claude/skills/writing-for-readers/SKILL.md && grep -q 'Simon Tatham' .claude/skills/writing-for-readers/SKILL.md && grep -q 'Diataxis (diataxis.fr)' .claude/skills/writing-for-readers/SKILL.md && grep -q 'what a user of the project gains' .claude/skills/upstream-contribution/SKILL.md && npx --yes prettier@3.10.2 --check .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md && mise x -- scripts/lint.sh link-cycles claude-md typos latin-script</automated>
    <!-- the three removed shape bullets and the removed source in the skill: [HEAD=present EXPECT==absent @84985292] -->
    <!-- the kept bullets, closing paragraph and sources in the skill: [HEAD=present EXPECT==present @84985292 GUARD MUTATION: deleting either kept bullet, the closing paragraph, the Tatham source or the Diataxis source turns the gate red] -->
    <!-- the first-paragraph sentence in upstream-contribution: [HEAD=absent EXPECT==present @84985292] -->
  </verify>
  <done>By kind of text holds only the two writing rules and the closing paragraph; the pull request body bullet of
  upstream-contribution carries the first-paragraph sentence; owner evidence for the upstream issue and ADR section is
  noted with file and line; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 3: Remove the copies of the review rules, confirm the pointing documents and answer the ADR-0029 question</name>
  <files>.claude/skills/writing-for-readers/SKILL.md</files>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md lines 337-365 and 454-459
    - docs/tooling.md lines 659-668 and 737-765
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md lines 187-201
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-87 and 165-179
  </read_first>
  <action>
1. Owner checks; note each result for the SUMMARY table (file and line):
   a. The findings-only rule (a model gives findings, never a verdict, and the author confirms clarity): ADR-0013,
      second amendment of 2026-12-12 (lines 351-357), and `docs/tooling.md` Reviews, paragraph Findings, not verdicts
      (lines 760-765). Stated, so no owner edit.
   b. The process of the reader pass (the fresh agent and Codex each run it apart from the fact check, with the text and
      one reader line and nothing else): `docs/tooling.md` Reviews, paragraph The reader pass and its commands (lines
      737-758). Stated, so no owner edit.
2. Remove from `.claude/skills/writing-for-readers/SKILL.md`:
   a. the second paragraph of the introduction (lines 11-12, with its ADR-0013 citation);
   b. the last line of section Check before showing a draft (line 100, the bridge sentence to the reader pass);
   c. in section Reader pass in the reviews, the sentences of lines 104-106 before "Paste this brief and fill
      `<reader>` and `<text>`:", so that the section opens with that sentence;
   d. the last bullet of section Not this skill (line 143).
3. In the sentence after the brief (line 123), change "to either request" to "to the request", because its antecedent
   left with step 2c. This is the only wording change of the plan.
4. Keep the brief word for word (its no-verdict sentence included) and the triage paragraph with its ADR-0013
   citation and its four bullets.
5. Commit: `docs(261215-vhm): leave the review rules to ADR-0013 and docs/tooling.md`.
6. Confirm, read only, that each pointing document still describes the skill correctly, and note the result per
   document: `docs/tooling.md` Reviews (the bullet that gives these texts the reader pass, and The reader pass, which
   names the section Reader pass in the reviews as the place of the brief and the triage rule); ADR-0013 lines 348, 353,
   456 and 459; ADR-0014 section Project skill for texts people read; the Start here bullet and the reader-pass bullet of
   `upstream-contribution`. The planned result is no edit. If one of them is wrong, stop and report it instead of
   editing, because ADR-0013 and ADR-0014 are records amended only by an author decision.
7. Confirm that the front-matter description of both skills is unchanged and still accurate (planning decision), so
   `.claude/CLAUDE.md` stays as it is; do not run `generate-claude-md`.
8. Answer the three questions of the review question in ADR-0029 Confirmation for both changed skills. A "no" caused
   by this plan (a new copy or a new link) is fixed here. A "no" that predates it goes into the SUMMARY with the pending
   todo that owns it, unfixed: copies in `upstream-contribution` belong to
   `.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`, and copies of the
   triage criterion in `docs/tooling.md` to `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`.
   The description of topic 6865 in Why is an example kept as a reason, not a copy of the new forum topic rule. A "no"
   is a finding, never a verdict on clarity.
9. On the committed tree run `mise x -- scripts/lint.sh` and `mise x -- ./gradlew spotlessCheck --console=plain` (the
   eol step needs a clean tree). No Kotlin or Gradle file and no ADR changes, so no Qodana run and no `checkAdrs`, per
   `verify-touched-modules`. Fix a failure at its cause in a new commit, with no suppression or relaxed check.
  </action>
  <verify>
    <automated>! grep -q -e 'author alone' -e 'separate run' -e 'clarity gate' -e 'finds more in a text that matters' .claude/skills/writing-for-readers/SKILL.md && grep -q 'target size to the request\.' .claude/skills/writing-for-readers/SKILL.md && grep -q '^Paste this brief and fill' .claude/skills/writing-for-readers/SKILL.md && grep -q 'Give no overall verdict' .claude/skills/writing-for-readers/SKILL.md && grep -q 'Triage is one rule' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- Accept an addition' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- Decline an addition' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- Accept a cut' .claude/skills/writing-for-readers/SKILL.md && grep -q '^- Accept a regrouping' .claude/skills/writing-for-readers/SKILL.md && ! grep -q -e '](' -e '`docs/' -e '\.claude/skills/' .claude/skills/writing-for-readers/SKILL.md && test "$(grep '^description:' .claude/skills/writing-for-readers/SKILL.md)" = "$(git grep -h '^description:' 84985292 -- .claude/skills/writing-for-readers/SKILL.md)" && test "$(grep '^description:' .claude/skills/upstream-contribution/SKILL.md)" = "$(git grep -h '^description:' 84985292 -- .claude/skills/upstream-contribution/SKILL.md)" && git diff --quiet 84985292 -- .claude/CLAUDE.md docs/ && npx --yes prettier@3.10.2 --check .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md && mise x -- scripts/lint.sh && mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <!-- the removed passages of the review rules in the skill: [HEAD=present EXPECT==absent @84985292] -->
    <!-- the size sentence that names the request: [HEAD=absent EXPECT==present @84985292] -->
    <!-- the reader-pass section opening with the paste sentence: [HEAD=absent EXPECT==present @84985292] -->
    <!-- the brief's no-verdict sentence and the triage with its four bullets: [HEAD=present EXPECT==present @84985292 GUARD MUTATION: deleting the no-verdict sentence of the brief or any triage bullet turns the gate red] -->
    <!-- links out of the skill: [HEAD=absent EXPECT==absent @84985292 GUARD MUTATION: adding a Markdown link, a docs/ path span or a skill path to the skill turns the gate red] -->
    <!-- The description equality, the diff of .claude/CLAUDE.md and docs/, the Prettier check, the full lint and spotlessCheck pass at HEAD; they guard the edit. -->
  </verify>
  <done>The skill holds no copy of the findings-only rule or of the reader-pass process; the brief, the size sentence
  and the triage stay; the pointing documents, the descriptions and `.claude/CLAUDE.md` are unchanged and confirmed
  accurate; the ADR-0029 answers are recorded; the full lint and spotlessCheck pass on the committed tree.</done>
</task>

</tasks>

<source_audit>
| Source item (quick task description and todo Solution) | Plan coverage |
|---|---|
| Keep the reader line, the pattern with the detail tree, the check, the reader-pass brief, the triage with its bullets and their reason citations | Tasks 1-3 change none of them; positive gates of Tasks 2 and 3 |
| Remove the upstream issue, forum topic, pull request body and ADR section shapes, deciding per bullet | Task 1 (forum topic), Task 2 (the other three); per-bullet decisions under planning_decisions |
| Remove the findings-only rule (lines 11-12, 105-106, 143) | Task 3, step 2 (also line 100, the same rule) |
| Remove the process of the fresh agent and Codex runs (lines 104-105) | Task 3, step 2c |
| Check each owner first, add to the owner when it does not state the rule | Task 1 step 1-2, Task 2 step 1, Task 3 step 1 |
| The skill links to no other document | Task 3 gate and the `link-cycles` step |
| Check `docs/tooling.md` Reviews, ADR-0013 and ADR-0014; keep the description accurate, regenerate if it changes | Task 3, steps 6-7 (description unchanged, no regeneration) |
| Apply the ADR-0029 review question to the changed documents | Task 3, step 8 |
| Close the todo with an Outcome note | The orchestrator, from the SUMMARY table (Output) |
| No Prettier `--write` on `.planning/` or `.claude/`; simplest first | Every task (check only; one forced wording change) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| skill text to every later agent | Every agent that writes or reviews a text for people loads `writing-for-readers`; a lost rule disappears from every later draft |
| upstream-contribution to maintainers | The forum topic shape and the pull request sentence shape texts that leave the repository |
| repository text to the public | Both skills become public when the branch merges |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261215-vhm-01 | Tampering | a removed rule | medium | mitigate | Each removal follows an owner check with file and line; the two rules no owner stated are added to `upstream-contribution` first (positive gates in Tasks 1 and 2); the SUMMARY lists every removed copy with its owner |
| T-261215-vhm-02 | Tampering | the findings-only rule | medium | mitigate | Its owners stay unchanged (`git diff --quiet` on `docs/`), and the brief keeps its no-verdict sentence (Task 3 positive gate) |
| T-261215-vhm-03 | Tampering | generated `.claude/CLAUDE.md` sections | low | mitigate | Both descriptions stay byte-equal to HEAD (Task 3 gate) and the `claude-md` lint step runs in every task |
| T-261215-vhm-04 | Tampering | link graph of ADR-0029 | low | mitigate | No link is added to the skill (Task 3 gate) and the `link-cycles` step runs in every task |
| T-261215-vhm-05 | Information disclosure | added text | low | mitigate | ASCII prose with no local paths, names or e-mail addresses; `typos` and `latin-script` run in every task |
| T-261215-vhm-SC | Tampering | npm package fetched by `npx` | low | accept | `prettier@3.10.2` is the exact version pinned in `gradle/libs.versions.toml` and already run by Spotless; no new package is installed |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree.
- `mise x -- scripts/lint.sh` and `mise x -- ./gradlew spotlessCheck --console=plain` exit 0.
- `git diff --stat 84985292..HEAD` in the executor's worktree lists only the two skill files.
</verification>

<success_criteria>
The skill states only its own writing discipline and links nowhere; every rule it gave up is stated by its owner;
nothing that describes the skill became wrong; all gates pass.
</success_criteria>

<output>
Create `.planning/quick/261215-vhm-keep-only-the-skill-s-own-rules-in-writi/261215-vhm-SUMMARY.md` when done. Besides
the usual sections it holds:

- a table with one row per removed copy (the four shapes, the four findings-only passages, the reader-pass process,
  the bug-writing-guidelines source): what was removed, its owner, and where the owner states it (file and line) or what
  was added to the owner;
- the kept By kind of text bullets with the reason they stay;
- the result per pointing document (Task 3 step 6) and the description check;
- the ADR-0029 answers for both skills, with each predating finding and the todo that owns it;
- a Verification list as `verify-touched-modules` prescribes.
</output>
