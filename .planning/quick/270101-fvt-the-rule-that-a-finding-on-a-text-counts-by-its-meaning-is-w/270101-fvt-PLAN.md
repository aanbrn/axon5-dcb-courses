---
phase: quick-270101-fvt
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/independent-reviews/SKILL.md
  - .claude/skills/writing-for-readers/SKILL.md
  - .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md
  - .planning/todos/pending/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md
files_deleted:
  - .planning/todos/pending/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md
autonomous: true
requirements: [AIDEV-02]

estimate:
  tokens: 5000
  raw_tokens: 10000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "An agent that writes the brief of a fact pass on an issue draft still gives the reviewer the words of the rule, and takes them from ADR-0044, so a change of the ADR reaches the next brief without an edit of a skill"
    - "An agent that triages a finding of the reader pass declines every addition that the pattern keeps out of a text, including one that explains what the reader knows and one that repeats what follows from the rest"
    - "A writer who opens writing-for-readers finds there what belongs in a text and what does not, without opening an ADR on reviews"
    - "Each place that the todo lists is a citation of ADR-0044, a case of the triage, or an instruction or a question of the skill, and the SUMMARY says which"
    - "The description of no skill changes"
  artifacts:
    - path: ".claude/skills/independent-reviews/SKILL.md"
      provides: "The brief of the fact pass, which quotes ADR-0044 instead of a copy in the skill"
      contains: "add only what counts under ADR-0044"
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "The triage case of a declined addition, which names the points of the pattern"
      contains: "Decline an addition that points 4 and 5 of the pattern keep out of the text."
    - path: ".planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md"
      provides: "The closed todo with its outcome"
      contains: "## Outcome"
  key_links:
    - from: ".claude/skills/independent-reviews/SKILL.md"
      to: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      via: "the two sentences of the bullet Findings judged by their meaning that the brief quotes"
      pattern: "bullet Findings judged by their meaning"
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      via: "the sentence above the triage bullets, unchanged"
      pattern: "by the meaning rule of ADR-0044"
---

<objective>
ADR-0044 alone says when a finding on a text counts. `independent-reviews` and `writing-for-readers` cite it there and
keep what is their own: what a writer puts into a text, the question a writer checks a draft with, and the cases of the
triage.

Purpose: when the author changes the rule, no skill goes on with the old one.
Output: one changed passage in each skill and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/independent-reviews/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
@.planning/todos/pending/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md

Every path is relative to the root of the checkout, and every command runs from there. None of the files is a governed
path. The only removed path is the pending todo, which moves to `completed/`.

## The places, each judged on its own

ADR-0044 says which finding of a review counts. The test for a place: does it tell somebody how to judge a finding in
the words of the ADR (a copy), or does it tell a writer what to write, or a reviewer which case is which (its own)?

| Place, as it stands today | Verdict | What happens |
|---|---|---|
| `independent-reviews`, Fact pass, the brief for an issue draft | Copy: the words of the ADR on what counts and what stays out, and its reason told again | Cites the ADR, and the brief quotes it |
| `writing-for-readers`, point 5 of the pattern | Own, an instruction to the writer. It applies before any finding exists, names kinds of addition that the ADR does not name, and point 6 and check question 5 build on it | Stays |
| `writing-for-readers`, check question 5 | Own, a question that the writer answers on the draft. It also asks whether a cut took something away | Stays |
| `writing-for-readers`, triage, the sentence above the bullets | Citation | Stays |
| The same, bullet on a declined addition | Copy of the ADR (the evidence chains and the history stay in the record) and of points 4 and 5 of the pattern | Names points 4 and 5 of the pattern, because the reader brief above the bullet has items 4 and 5 too |
| The same, the bullets on an accepted addition, a cut and a regrouping | Own, one case each: an open question of the reader, a cut that nobody misses, and the detail tree | Stay |

Found besides the places of the todo:

| Place | Verdict |
|---|---|
| `writing-for-readers`, point 4 | Own: it tells the writer where the analysis goes and allows one pointer to it. `upstream-contribution` cites it |
| `writing-for-readers`, "Never add a remark about the size of the text" and "No length norms (ADR-0044)" | An instruction for the request of the reader pass, and a citation |
| `independent-reviews`, the owner list at the top, the last sentence of Fact pass, and the triage sentences of the Codex and reader passes | Citations that name the rule in a few words, as quick task 261218-ts9 decided for the same form |
| `upstream-contribution` (three places), ADR-0029, ADR-0030, `docs/tooling.md`, `docs/templates/adr.md`, `select-agent-skills` | Citations, or the other rule of the ADR, on clarity |
| `.planning/notes/explain-from-simple-to-complex.md`, `.planning/RETROSPECTIVE.md` | Records of their day |
| `.planning/PROJECT.md`, the row on the `Coming from aggregates` sections | Retells the rule on clarity, not this one. The todo of 2026-12-30 on retellings owns it |

## Corrected in the todo

- The line numbers of `writing-for-readers` are old. Point 5 is at 59-64, check question 5 at 97 and the triage at
  125-133. Lines 57-58, close to the old number, are point 4 today.
- The todo asks whether a brief for a reviewer who cannot read the repository needs the words. No such reviewer gets
  this brief: the fresh agent is an Agent call in this repository, and for a draft Codex runs in its root. Only the
  cold reader has no repository, and that brief asks five questions and holds none of these words. What decides the
  case is who reads the skill. It is the agent that writes the brief, and that agent can open the ADR. So the words
  belong in the brief that goes out, and the skill says where they come from.
- The bullet on a declined addition has already drifted. On 2026-12-30 (quick task 261230-oee) point 5 gained "explains
  what the reader knows" and "repeats what follows from the rest", and the bullet did not.
- The work plan has no row for this todo.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| The brief quotes two sentences of the ADR | The reviewer needs the rule while reading, because two rounds without it turned a draft into an analysis. A quote made on the day of the review cannot be old | The path of the ADR would do, as for ADR-0029. But ADR-0044 is long, and its larger half is the rule on clarity, which gives a reviewer nothing to do |
| The reason stays, in one sentence | It says why the rule goes into the brief and not only into the triage afterwards. A reason is no dependency (ADR-0029, rule 4) | The ADR tells the same event, and in more words, which is why the second half of the old sentence goes |
| Point 5 gets no citation | It is no rule on findings, and the same file cites the ADR twice already, so a search for the ADR finds the file | Its words are close to those of the ADR, and a changed rule should change them too. The search above leads to them |

## The new texts

In `.claude/skills/independent-reviews/SKILL.md`, section Fact pass:

```diff
 The brief of the fact pass, and of the Codex request, for an upstream issue draft asks the reviewer to check the facts,
-to cut what a user who hit the problem would not write, and to add only what makes the meaning fuller or clearer for
-the reader, never analysis or evidence chains. Reason: on 2026-12-11 the issue draft of UP-0031 grew into a source
-analysis through two review rounds whose brief asked for evidence, and the author asked for a plain problem description.
+to cut what a user who hit the problem would not write, and to add only what counts under ADR-0044. The brief quotes the
+two sentences of that ADR (bullet Findings judged by their meaning) that say when a finding counts and what stays in the
+record. Reason: on 2026-12-11 two review rounds whose brief asked for evidence turned the issue draft of UP-0031 into a
+source analysis.
```

In `.claude/skills/writing-for-readers/SKILL.md`, section Reader pass in the reviews:

```diff
-- Decline an addition that only proves what the reader already accepts, adds an evidence chain or retells the work.
-  Point 4 keeps those in the record.
+- Decline an addition that points 4 and 5 of the pattern keep out of the text.
```

In the todo, after its move, the last lines of the front matter and the end of the file:

```diff
   - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:41-48
+completed: 2027-01-01
+status: completed
 ---
```

```markdown

## Outcome

Done in quick task 270101-fvt. ADR-0044 did not change, and no `description` of a skill did. The line numbers above are
those of 2026-12-23; the places are named here by what they are.

- The brief of the fact pass (`independent-reviews`) was a copy. The skill now cites the ADR and has the brief quote it.
  The agent that writes the brief can read the ADR, so the words belong in the brief and not in the skill.
- Of the triage bullets (`writing-for-readers`) one was a copy, the one on a declined addition. It now names points 4
  and 5 of the pattern. It had already drifted: on 2026-12-30 point 5 gained two kinds of addition that do not belong,
  and the bullet did not. The other three bullets are cases of their own and stay.
- Point 5 of the pattern and check question 5 stay. They tell the writer what to put into a text before any finding
  exists, while the ADR judges findings. The same holds for point 4, which this todo did not list.
```

These texts were made in a scratch clone at 64e53b54. There the lint steps `typos`, `editorconfig`, `reuse`,
`latin-script`, `claude-tracking`, `skill-mapping`, `claude-md-citations`, `link-cycles` and `link-anchors` passed, and
`generate-claude-md` changed nothing. Vale and Spotless read neither `.claude/skills/` nor `.planning/`.

## The review questions of ADR-0029

| Artifact | 1 One purpose | 2 One owner | 3 Links to owners | 4 Name | 5 Place |
|---|---|---|---|---|---|
| `independent-reviews` | Yes: how the reviews outside GSD run | Yes after this change: it cites ADR-0030, ADR-0044 and ADR-0055 for their rules | Yes: to the ADR, no link back | Yes | Yes: an instruction for the agent that writes the brief, the only reader of this section |
| `writing-for-readers` | Yes: how a text reads for its reader, when it is written and when it is reviewed | Yes after this change: the bullet names the points of its own file | Yes: unchanged | Yes | Yes: no part is added or moved |
| The todo | Yes | Yes: a record | Yes: a record | Yes | Yes: `completed/`, as its neighbours |

Owners: ADR-0044 for the rule on findings, `writing-for-readers` for what a writer puts into a text,
`independent-reviews` for the brief of the fact pass (ADR-0030, update of 2026-12-19).

## Dry read

The executor reads the changed skills and decides each case from their text alone. The SUMMARY gives the answer and the
words that decided it.

| # | Case | Expected | Decided by |
|---|---|---|---|
| 1 | An agent writes the brief of a fact pass on an issue draft | The brief holds two quoted sentences: "A finding counts when ..." and "The analysis, the evidence chains ... stay in the record." | `independent-reviews`, Fact pass, and the bullet of ADR-0044 |
| 2 | A reviewer with that brief wants the chain of calls in the draft as proof | Not proposed | The second quoted sentence |
| 3 | A finding of the reader pass on a text for maintainers: "say how the bean is registered", which they know | Declined. The old bullet had no word for it | The new bullet, with point 5 |
| 4 | A finding of the reader pass: "the text does not prove that the call hangs", while the reader believes it | Declined | The new bullet, with points 4 and 5 |
| 5 | A finding of the reader pass: "does this happen in every version?", which the text leaves open | Accepted | The first bullet |
| 6 | A writer without any finding asks whether the full scope may make the text longer | It may | Point 5, unchanged |
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Cite ADR-0044 in the brief and name the points in the triage, then close the todo</name>
  <files>.claude/skills/independent-reviews/SKILL.md, .claude/skills/writing-for-readers/SKILL.md, .planning/todos/pending/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md, .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md</files>
  <read_first>The four files of the context above, both skills whole, and the section "The new texts".</read_first>
  <action>
Change the two skills with the Edit tool, exactly as "The new texts" gives it. Touch nothing else in them: points 4
and 5 of the pattern, check question 5, the other three triage bullets and both descriptions stay as they are, for the
reasons in "The places, each judged on its own".

Move the todo with git mv from pending to completed under the same file name, then add the two front matter lines and
the section Outcome.

Do the dry read on the changed files. When a case comes out differently, stop and report it instead of changing the
texts.

Write the SUMMARY. It holds the table of the places with what happened to each, and the answer to the question of the
todo on the brief: the skill does not keep the words, because its reader is the agent that writes the brief and can open
the ADR, while the brief that goes out does keep them, as a quote. It also holds the six cases of the dry read, the
review questions of ADR-0029 for the changed files and the verification list. Leave .planning/STATE.md to the
orchestrator.
  </action>
  <verify>
    Each command runs on its own from the root, and none of them calls git. Exit 0 is a pass. They were validated on
    2027-01-01 in a scratch clone at 64e53b54, in bash and zsh: at HEAD, with each planned change left out in turn, and
    with all of them made.

    <automated>test "$(grep -rlF 'meaning fuller' .claude/skills)" = ".claude/skills/writing-for-readers/SKILL.md" && grep -qF 'An addition that makes the meaning fuller or' .claude/skills/writing-for-readers/SKILL.md && grep -qF 'Does every addition make the meaning fuller or clearer' .claude/skills/writing-for-readers/SKILL.md # skill files with the words [HEAD=2 EXPECT==1]</automated>
    The words of the rule stand only in point 5 and check question 5, the two instructions to the writer. Failure: exit
    1 without output, because another skill holds the words or one of the two instructions is gone. Validated: fails at
    HEAD, without the change of the brief and with either instruction removed, passes with the change.

    <automated>grep -qF 'add only what counts under ADR-0044. The brief quotes the' .claude/skills/independent-reviews/SKILL.md && grep -qF 'two sentences of that ADR (bullet Findings judged by their meaning)' .claude/skills/independent-reviews/SKILL.md && grep -qF 'turned the issue draft of UP-0031 into a' .claude/skills/independent-reviews/SKILL.md # lines with each text [HEAD=0 EXPECT>=1]</automated>
    The brief cites the ADR, names the sentences to quote and keeps its reason. Failure: exit 1 without output, because
    one of the three is missing. Validated: fails at HEAD and without the change of the brief, passes with it.

    <automated>grep -A1 -xF -e '  scope of a problem (forum topic 6865 of UP-0032).' .claude/skills/writing-for-readers/SKILL.md | grep -qxF -e '- Decline an addition that points 4 and 5 of the pattern keep out of the text.' && grep -A1 -xF -e '- Decline an addition that points 4 and 5 of the pattern keep out of the text.' .claude/skills/writing-for-readers/SKILL.md | grep -qxF -e '- Accept a cut that the reader would not miss.' # lines with the new bullet [HEAD=0 EXPECT>=1]</automated>
    The new bullet stands between its two old neighbours, so the old one is gone. Failure: exit 1 without output,
    because the bullet is unchanged, or a line of the old one is left beside it. Validated: fails at HEAD, without the
    change of the bullet and with the second line of the old bullet left behind, passes with the change.

    <automated>test ! -e .planning/todos/pending/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md && grep -qxF 'completed: 2027-01-01' .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md && grep -qxF 'status: completed' .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md && grep -qxF '## Outcome' .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md # lines with each text [HEAD=0 EXPECT>=1]</automated>
    The todo is closed and moved. Failure: exit 1 without output while the file is still in pending/ or a line of the
    outcome is missing, and exit 2 with "No such file or directory" when it is in neither directory. Validated:
    fails at HEAD, without the move, with the move alone and with the file gone, passes with the move and the outcome.

    <automated>mise x -- scripts/lint.sh typos editorconfig claude-md claude-md-citations link-cycles link-anchors</automated>
    Failure: exit 1, a "fail" line for the step and the line "lint: failed steps:" at the end. The step claude-md fails
    when a description changed. These steps pass at HEAD too: they guard what must not break.
    Validated: all six pass with every change made, and claude-md fails with a planted change of a description.

    The behaviour is proven by the dry read.
  </verify>
  <done>
The passages read as "The new texts" gives them, and nothing else in the two skills changed. All six cases of the dry
read come out as expected. The todo stands in completed/ with its outcome and no longer in pending/.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high. No high threat is open.

## Trust Boundaries

| Boundary | Description |
|---|---|
| Skills to agents | Agents follow the text of a skill as an instruction |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-270101-fvt-01 | Tampering | The brief of the fact pass | low | mitigate | The brief could lose the limit on analysis. The skill names the ADR, the bullet and the two sentences to quote, and cases 1 and 2 of the dry read check it |
| T-270101-fvt-SC | Tampering | Package installs | low | accept | The change installs nothing |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. The change integrates no API, so there is no coverage matrix.
- assumption-delta: skipped with `phase_unresolved`, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- security: the threat model above.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| Item | The rule is written in ADR-0044 alone, and the skills cite it where they mean it | Task 1, both edits |
| Item | The skills keep an instruction, a check question and the triage cases | The table of the places |
| Item | The case of a reviewer who cannot read the repository, with the reason in the SUMMARY | "Corrected in the todo", and the SUMMARY of Task 1 |
| Item | No description changes | The claude-md step of Task 1 |
| Item | Each place is read, and `scripts/lint.sh` passes | The dry read and the verification |
| Todo | Moves to completed | Task 1 |
</source_audit>

<verification>
Before the commit, as `verify-before-commit` says for a change without Kotlin, Gradle or shell files:

- `mise x -- scripts/lint.sh` passes, every step;
- `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs` passes;
- `git status --porcelain` lists the two skills, the moved todo and the files of this quick task, and nothing else.

No Qodana run, no architecture suite and no shell test of a single script is needed, because no file they read changes.
</verification>

<success_criteria>
- ADR-0044 is the only text that says when a finding counts.
- The brief of a fact pass still carries the rule, quoted from the ADR.
- No instruction of a writer, no check question and no case of the triage is lost.
- The full lint passes.
</success_criteria>

<output>
Create `.planning/quick/270101-fvt-the-rule-that-a-finding-on-a-text-counts-by-its-meaning-is-w/270101-fvt-SUMMARY.md`
when done.
</output>
