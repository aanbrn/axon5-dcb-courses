---
phase: quick-261221-htl
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - .planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md
files_deleted:
  - .planning/todos/pending/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md
autonomous: true
requirements: [AIDEV-02, AIDEV-03]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The section The admitted skills of ADR-0043 opens with one paragraph that defines an entry as the skill, the decision of the author that admitted it and why the knowledge became a skill of its own, and names the `description` in the skill's `SKILL.md` as the owner of what the skill covers, so a later admission (units C5, C7, C8 of the work plan) adds an entry in that form"
    - "Each of the eight entries keeps its skill names and admission date in its bold heading, ends with the author's decision, and keeps every reason and citation it carried (UP-0026, UP-0031, ADR-0032, ADR-0044, the four ADR-0048 citations, 261219-gtj three times, 261219-gtl, decision 7, the regression gate story, the missed Renovate rebase procedure)"
    - "No entry restates a scope: none opens by calling the skill a one-file SKILL.md, none carries the sentence that says what the skill holds, and none says which agents load the skill"
    - "Everything of ADR-0043 outside The admitted skills and More Information is byte-identical to HEAD, every older line of More Information is byte-identical to HEAD, the front matter date stays 2026-12-21, and one dated note of quick task 261221-htl sits between the note of 261221-f3l and the Decisions line"
    - "Every artifact that cites ADR-0043 still reads true, because none of them depends on the scope text of an entry"
    - "The todo is in .planning/todos/completed/ with an Outcome section, closed through the GSD todo verb, and .planning/STATE.md is not edited"
    - "checkAdrs, spotlessCheck, both architecture suites and the full `mise x -- scripts/lint.sh` pass; no Kotlin or Gradle file changes, so Qodana does not run"
  artifacts:
    - path: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      provides: "The admitted skills in the reduced form, with the paragraph that fixes the form and the dated note"
      contains: "recorded by quick task 261221-htl"
    - path: ".planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      to: ".claude/skills/select-agent-skills/SKILL.md"
      via: "the opening paragraph of The admitted skills names the `description` of every skill's SKILL.md as the owner of its scope; the select-agent-skills entry said so for itself only, and its sentence moves into that paragraph"
      pattern: "description"
    - from: ".claude/skills/reconcile-knowledge/SKILL.md"
      to: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      via: "step 4 of Adding a project skill adds an entry under The admitted skills and a dated note; the opening paragraph of that section now fixes the form of the entry, so the step stays as it is"
      pattern: "ADR-0043 \\(its admitted skills"
---

<objective>
Make ADR-0043 stop restating the scope of each admitted project skill. Each entry of its section The admitted skills
keeps the skill's name, the author's admission decision and why the knowledge became a skill of its own, and an opening
paragraph names the `description` of the skill's `SKILL.md` as the owner of what the skill covers. A dated note records
the change, and the todo is closed with an Outcome.

Purpose: the `description` of each `SKILL.md` owns the scope of its skill (ADR-0029, rule 2, question 2 of
Confirmation; audit finding T-14). The copies in ADR-0043 needed three scope updates on 2026-12-19 alone, and units C5,
C7 and C8 of the work plan will add or rename entries next, so the reduced form has to be in place before them.
Output: the edited ADR-0043 and the completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md
@docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

The todo still cites lines 171-178 of ADR-0043. Those numbers are stale: at HEAD 21dac406 the section The admitted
skills spans lines 54-107 and More Information lines 164-197. Read the review questions in section Confirmation of
`docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` (lines 258-274) for Task 2.

The planner was asked to load the spike-findings, DCB and `axoniq-app-dev` skills. This item changes one ADR and one
todo and touches no Axon, DCB or Kotlin code, so none of them applies, and the executor does not need them.
</context>

<planning_decisions>
1. **What an entry keeps and what it drops** (the todo's Solution: name, admission date, why no existing skill fits).
   Each entry keeps the bold heading with the skill names and the admission date, the reasons why the knowledge became
   a skill of its own (among them why no admitted skill fitted), and the author's decision with the record it names.
   Each entry drops four kinds of sentence:
   - The opening phrase that calls the skill a one-file `SKILL.md`. The rule paragraph already says that each project
     skill is a `SKILL.md` under `.claude/skills/<name>/`, and `.gitignore` decides which files of a skill are tracked.
     The phrase was not even true of `verify-before-commit`, which `.gitignore` tracks as a whole directory.
   - The sentence that says what the skill holds or covers. The `description` of the skill's `SKILL.md` owns that.
   - The sentences on which agents load the skill (in the `codebase-map-citations` and
     `complete-hand-made-pull-request` entries). The `agent_skills` mapping of ADR-0004 owns loading, as the third
     bullet of Controls already says. The reason in the `codebase-map-citations` entry, that `agent_skills` is the only
     project-controlled input of a mapper, is a reason for a skill and stays.
   - The closing sentence of the `select-agent-skills` entry, which said for that one skill what the opening paragraph
     now says for all of them.
2. **Past tense for the reasons.** Each reason describes the state on the day of the admission. Where a reason
   describes another skill (the entries of `independent-reviews`, `update-dependencies` and `select-agent-skills`), it
   is written in the past tense. Then a later change to that skill leaves the entry true: sibling 261221-htm rewrites
   part of `writing-for-readers`, and units C7 and C8 rename and split skills.
3. **A decision sentence in every entry.** Two entries had none: the three skills of 2026-12-10 and
   `writing-for-readers`. Each gets "The author admitted ... on <date>". The dates come from the chosen option of
   Considered Options and from the Decisions line of More Information. No new record ID is added anywhere.
4. **No invented reasons.** The `complete-hand-made-pull-request` entry records only that ADR-0048 decides how the
   maintainer's agent handles a pull request from outside the repository, and that an agent procedure lives in a skill.
   The plan adds no further claim. The reason why no GSD agent loads this skill leaves ADR-0043, but it is not lost:
   decision D-04 of quick task 261219-gtp records it, in
   `.planning/quick/261219-gtp-add-a-project-skill-for-completing-a-hand-made-pull-request/261219-gtp-PLAN.md`. The
   SUMMARY hands this citation to the pending todo
   `2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md` (unit C6), which builds the list of
   skills that stay with the main session, with their reasons.
5. **Scope of the edit.** Only two parts of the file change: the body of The admitted skills, and one new dated note
   under More Information. That note goes right after the note of 261221-f3l and before the `- Decisions:` line. The
   rest of the file stays byte-identical, and two `cksum` guards prove it: the title, Considered Options (including the
   dates of its chosen option), The rule, Controls, Exit, Consequences, Confirmation, Pros and Cons, every older note
   and the Decisions line. The front matter `date` is already `2026-12-21`, set by 261221-f3l, and it stays.
6. **Citers checked at planning (HEAD 21dac406).** None of these depends on the scope text of an entry, so none of
   them changes: `.claude/skills/reconcile-knowledge/SKILL.md` lines 133 and 138, `.claude/skills/codebase-map-citations/SKILL.md`
   line 52, `.claude/skills/select-agent-skills/SKILL.md` lines 18 and 115, `docs/tooling.md` lines 887 and 895,
   `docs/agent-skills-survey.md` lines 58, 436, 461 and 585, ADR-0004 lines 213, 571 and 591, ADR-0014 lines 54, 170
   and 252, ADR-0048 line 74, the AIDEV-02 line of `.planning/REQUIREMENTS.md`, `.planning/PROJECT.md` line 129, and
   `.planning/codebase/STRUCTURE.md` lines 45 and 272 and `INTEGRATIONS.md` line 190. Task 2 re-reads them on the
   executor's tree.
7. **No change in reconcile-knowledge.** Its step 4 says to add an entry under the admitted skills and a dated note.
   The opening paragraph of the section now owns the form of an entry, so the step stays true, and unit C5 moves these
   steps into add-project-skill anyway. A change of a skill's scope now needs no note in ADR-0043, and no artifact asks
   for one: a search at planning for "dated note", "scope of a skill" and "widen" in the skills, `docs/tooling.md`,
   ADR-0014 and ADR-0048 found none.
8. **Checks.** `checkAdrs` reads `docs/adr/`. `spotlessCheck` runs Prettier on `docs/*.md`. The verify-before-commit
   skill requires both architecture suites when `docs/adr/` changes. The full `mise x -- scripts/lint.sh` runs before
   the end. No Kotlin or Gradle file changes, so Qodana does not run. Vale and typos pass on the target text below, as
   measured at planning on a copy of the edited file.
9. **ADR-0029 review.** In Task 2 the executor asks the four questions of ADR-0029 Confirmation about ADR-0043 as a
   whole, and about the completed todo. A "no" that this change causes is fixed here. Any other "no" goes into the
   SUMMARY with the artifact, the question, the evidence and the pending todo that covers it, if one does. It is not
   fixed here, and no todo is filed. Two candidates were seen at planning:
   - ADR-0004 lines 207-211 tell the same `verify-before-commit` failure story as its entry here. The pending todo
     `2026-12-20-split-adr-0004-into-agent-wiring-gates-and-review-tooling.md` covers ADR-0004.
   - The chosen option of Considered Options and the Decisions line of More Information list the admission dates
     again, so an admission still edits three places of this ADR. This is for unit C5 to weigh, through the pending todo
     `2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md`.
10. **Worktree and records.** `$T` below is `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists.
    Otherwise it is the same path under the main checkout, read from the `gitdir:` line of the worktree's `.git` file.
    Run each git command on its own, never inside a loop, an `&&` chain or a redirect. Stage the todo move with plain
    `git add`, because the GSD commit helper drops deletions (UP-0033). Do not edit `.planning/STATE.md`, because the
    coordinator of quick batch 261221-htk owns it, Pending Todos included. Run no Prettier `--write` on `.planning/` or
    `.claude/`. No governed path changes, so the pull request needs no `governance-approved` label for this item.
11. **Line width.** Every line of the section and of the new note is at most 120 columns, with a two-space indent for
    continuation lines, like the rest of the ADR. Lines 58 and 99 of HEAD are longer, and they belong to entries this
    plan rewrites.
</planning_decisions>

<target_text>
The body of The admitted skills after the edit. It goes between the heading line `### The admitted skills` and the
heading line `### Controls`, with one blank line after the heading and one before `### Controls`:

Each entry names a project skill, the decision of the author that admitted it, and why the knowledge became a skill of
its own, as things stood on the day of the admission. The `description` in the front matter of the skill's `SKILL.md`
owns what the skill covers, so no entry restates it, and a change of that scope leaves this section as it is.

- **`verify-before-commit` (2026-11-30).** On 2026-11-30 the phase 03 regression gate failed twice on a test fixture of
  `:contracts-kernel`, in detekt on the `testFixtures` source set and then in Qodana, because the code fixers had
  verified only targeted tests and Spotless. GSD has no configuration key for the code fixer's verification command,
  and its syntax check has no Kotlin row. The author named the path in the task of 2026-11-30.
- **`upstream-contribution`, `orchestrate-gsd` and `reconcile-knowledge` (2026-12-10).** An audit of the Claude Code
  memory of this project found procedures that lived on one machine only, and the frequency rule, which the routing of
  the `reconcile-knowledge` skill owns (ADR-0032), sent each of them to a skill. The author admitted the three skills on
  2026-12-10.
- **`writing-for-readers` (2026-12-12).** Texts for people came out as walls of correct terms and analysis, and reviews
  that asked for evidence made them longer (UP-0026 and UP-0031). No community skill covered the pattern: the closest
  covered about two of its five points and were single-author or carried no licence file, so the project wrote its own
  and credited the ideas it adapted, with no text copied. The author admitted it on 2026-12-12.
- **`codebase-map-citations` (2026-12-17).** The `gsd-codebase-mapper` agents write each document of the codebase map
  fresh and read neither the committed map nor the owners of the rules, the map is regenerated at the start of every
  phase, and `agent_skills` (ADR-0004) is the only project-controlled input of a mapper, so an instruction for the
  mappers has to be a skill. The author decided this on 2026-12-17.
- **`independent-reviews` (2026-12-19).** The commands of the fresh-agent and Codex reviews sat on a page for people,
  where an agent finds them only when it knows to open it (ADR-0048). No admitted skill covered them:
  `upstream-contribution` covered upstream texts and patches only, while decision documents for the author get the
  same reviews (ADR-0044); `writing-for-readers` held how to write only and was self-contained, so commands of two
  command line tools would have given it a second reason to change; and `orchestrate-gsd` covered GSD workflows, which
  these reviews are not. The author allowed one new project skill for a procedure that no admitted skill covers when
  approving quick batch 261219-gtj on 2026-12-19.
- **`update-dependencies` (2026-12-19).** ADR-0048 moved the agent procedures out of `docs/tooling.md`, and no admitted
  skill covered the dependency updates: `orchestrate-gsd` held refinements of GSD workflows, so Renovate behaviour
  would have given it a second reason to change (ADR-0029, rule 1). On 2026-12-18 an agent missed the Renovate rebase
  procedure that lived only on that page. The author decided this on 2026-12-19 through item 261219-gtl of quick batch
  261219-gtj.
- **`complete-hand-made-pull-request` (2026-12-19).** ADR-0048 decides how the maintainer's agent handles a pull request
  from outside the repository, and that an agent procedure lives in a skill. The author decided this on 2026-12-19
  through quick batch 261219-gtj.
- **`select-agent-skills` (2026-12-20).** No admitted skill fitted: `orchestrate-gsd` held refinements of GSD workflows,
  and a survey method with a trial instrument would have given it a second reason to change (ADR-0029, rule 1). The
  trial instrument sat on a page for people, where an agent finds it only when it knows to open it (ADR-0048). The
  author chose a skill over a section of `orchestrate-gsd` on 2026-12-20 (decision 7 of the agent skills survey).

The new note under More Information goes right after the bullet that starts `- Updated on 2026-12-21 (recorded by
quick task 261221-f3l)` and right before the `- Decisions:` line:

- Updated on 2026-12-21 (recorded by quick task 261221-htl): each entry of The admitted skills names the skill, the
  decision of the author that admitted it and why the knowledge became a skill of its own, as things stood on the day
  of the admission. The `description` in the skill's `SKILL.md` owns what the skill covers, so no entry restates it and
  a change of that scope needs no note here (ADR-0029, question 2 of Confirmation; audit finding T-14). The sentences
  on which GSD agents load a skill went as well, because the `agent_skills` mapping of ADR-0004 owns them. The rule,
  the controls and the exit did not change.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false` (exit 1, no signals). The item integrates no external API, so no `COVERAGE.md`
  is written.
- Assumption delta (`workflow.assumption_delta` true): `query assumption-delta scan 261221-htl` returned
  `skipped: true, reason: phase_unresolved`, because a quick item has no ROADMAP section. The checkpoint does not fire,
  and no decision is recorded.
- Schema push gate (`workflow.schema_push_detection` true): no Payload, Prisma, Drizzle, Supabase or TypeORM file is in
  scope, so it is skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. It
  has no high threat.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "a reader of ADR-0043 finds each skill's scope in its description": rewrite The admitted skills, add the dated note, pass the ADR gates and commit</name>
  <files>docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md</files>
  <read_first>
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md (whole; the section The admitted skills at lines 54-107 and More Information at lines 164-197 of HEAD 21dac406)
    - .planning/todos/pending/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md
    - .claude/skills/writing-for-readers/SKILL.md (an ADR section for readers)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. With the Edit tool, replace the body of the section The admitted skills of ADR-0043 with the section body in the
   target_text block. Keep the heading line `### The admitted skills` and the heading line `### Controls` as they are.
   Use the target text exactly as written, unless Vale, typos or a writing-for-readers check finds a problem in it. In
   that case change only the wording that the finding names, and still meet every gate below: every reason, citation
   and decision named in planning decisions 1 to 4 stays, and every line is at most 120 columns (planning decision 11).
   This implements the todo's Solution and the end state of the batch item: name, admission decision, the reason for a
   skill of its own, and the `description` of the skill's `SKILL.md` as the owner of its scope.
2. With the Edit tool, insert the dated note of the target_text block under More Information. It goes right after the
   bullet of quick task 261221-f3l, which ends with "The rule, the controls and the exit did not change.", and right
   before the `- Decisions:` line. Change nothing else in More Information and nothing outside the two places of
   planning decision 5, the front matter `date` included.
3. Run the verify block below. Fix every finding at its root, with no suppression, baseline, skipped step or Vale or
   typos exception, as section 5 of the verify-before-commit skill orders the fixes of a prose finding. Then commit the
   ADR on its own: `docs(quick-261221-htl): cite each skill's description for its scope in ADR-0043`. The pre-commit
   hook runs on the staged file. When the hook reformats or rejects the file, fix the file and commit again; never
   bypass the hook.
  </action>
  <verify>
    <automated>A=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; S=$(awk '/^### The admitted skills$/{p=1;next} /^### /{p=0} p' "$A"); J=$(printf '%s\n' "$S" | tr '\n' ' ' | tr -s ' '); I=$(printf '%s\n' "$S" | awk '/^- /{exit} {print}'); test "$(printf '%s\n' "$S" | grep -c -E '^- \*\*`[a-z-]+`.*\(2026-1[12]-[0-9]{2}\)\.\*\*')" -ge 8 && test "$(printf '%s' "$J" | grep -o -i 'single `SKILL.md`' | grep -c .)" = 0 && test "$(printf '%s' "$J" | grep -o -E 'loads (it|this one)' | grep -c .)" = 0 && test "$(printf '%s' "$J" | grep -o -F -e 'the checks that an agent runs before it commits' -e 'holds the working details' -e 'the writing discipline for every text' -e 'how a document of the codebase map is written' -e 'the steps and commands of the fresh-agent' -e 'the steps for the dependency updates' -e "how the maintainer's session handles" -e 'how the orchestrating session re-selects' | grep -c .)" = 0 && test "$(printf '%s' "$I" | tr '\n' ' ' | grep -c -E 'description.*SKILL\.md|SKILL\.md.*description')" -ge 1 && test "$(printf '%s\n' "$S" | awk '{ if (/^- /) { if (inb && b !~ /The author/) n++; inb=1; b=$0; next } if (inb) { sub(/^ +/, ""); b = b " " $0 } } END { if (inb && b !~ /The author/) n++; print n+0 }')" = 0 && test "$(printf '%s\n' "$S" | awk 'length > 120' | grep -c .)" = 0 && lost='' && for id in UP-0026 UP-0031 ADR-0032 ADR-0044 261219-gtl 'decision 7' 'regression gate' 'Renovate rebase'; do test "$(printf '%s' "$J" | grep -o -F "$id" | grep -c .)" -ge 1 || lost="$lost [$id]"; done && printf 'lost citations:%s\n' "$lost" && test -z "$lost" && test "$(printf '%s' "$J" | grep -o -F 'ADR-0048' | grep -c .)" -ge 4 && test "$(printf '%s' "$J" | grep -o -F '261219-gtj' | grep -c .)" -ge 3 && awk '/^- Updated on 2026-12-21 \(recorded by quick task 261221-htl\)/{h=NR} /recorded by quick task 261221-f3l/{f=NR} /^- Decisions:/{d=NR} END{exit !(f && h && d && f < h && h < d)}' "$A" && test "$(awk '/^- /{k = ($0 ~ /^- Updated on 2026-12-21 \(recorded by quick task 261221-htl\)/)} k && length > 120' "$A" | grep -c .)" = 0 && test "$(awk '/^## More Information$/{m=1} m { if (/^- /) k = ($0 ~ /^- Updated on 2026-12-21 \(recorded by quick task 261221-htl\)/); if (!k) print }' "$A" | cksum)" = '3768883166 3122' && test "$(awk '/^### The admitted skills$/{s=1;next} s && /^### /{s=0} /^## More Information$/{m=1} !s && !m' "$A" | cksum)" = '2743963632 5781' && test "$(grep -c '^date: "2026-12-21"$' "$A")" -ge 1 && mise x -- scripts/lint.sh vale typos latin-script editorconfig link-cycles && mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <!-- dated bold headings, one per line: [HEAD=8 EXPECT>=8 @21dac406 GUARD MUTATION: an entry merged away or a heading that lost its date] -->
    <!-- one-file opening phrases, matches on the joined section: [HEAD=8 EXPECT==0 @21dac406] -->
    <!-- sentences on which agents load the skill, matches: [HEAD=3 EXPECT==0 @21dac406] -->
    <!-- the eight scope sentences of HEAD, matches: [HEAD=8 EXPECT==0 @21dac406] -->
    <!-- opening paragraph that names the description of SKILL.md: [HEAD=0 EXPECT>=1 @21dac406] -->
    <!-- entries without a decision sentence of the author: [HEAD=2 EXPECT==0 @21dac406] -->
    <!-- section lines over 120 columns: [HEAD=2 EXPECT==0 @21dac406] -->
    <!-- UP-0026 matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the writing-for-readers reason dropped with its scope sentence] -->
    <!-- UP-0031 matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the writing-for-readers reason dropped with its scope sentence] -->
    <!-- ADR-0032 matches: [HEAD=2 EXPECT>=1 @21dac406 GUARD MUTATION: the frequency-rule reason of 2026-12-10 dropped; the second HEAD match is in the scope sentence that goes] -->
    <!-- ADR-0044 matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the independent-reviews reason dropped] -->
    <!-- 261219-gtl matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the update-dependencies decision dropped] -->
    <!-- decision 7 matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the select-agent-skills decision dropped] -->
    <!-- regression gate matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the verify-before-commit reason dropped with its scope sentence] -->
    <!-- Renovate rebase matches: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the update-dependencies reason dropped] -->
    <!-- ADR-0048 matches: [HEAD=4 EXPECT>=4 @21dac406 GUARD MUTATION: one of the four ADR-0048 reasons dropped] -->
    <!-- 261219-gtj matches: [HEAD=3 EXPECT>=3 @21dac406 GUARD MUTATION: one of the three batch decisions of 2026-12-19 dropped] -->
    <!-- note of 261221-htl between the 261221-f3l note and the Decisions line: [HEAD=absent EXPECT==present @21dac406] -->
    <!-- More Information without the new note, cksum CRC (3122 bytes): [HEAD=3768883166 EXPECT==3768883166 @21dac406 GUARD MUTATION: an older dated note or the Decisions line edited] -->
    <!-- the file outside The admitted skills and More Information, cksum CRC (5781 bytes): [HEAD=2743963632 EXPECT==2743963632 @21dac406 GUARD MUTATION: the rule, the controls, the exit, the options or the front matter edited] -->
    <!-- front matter date 2026-12-21: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the date reverted or removed] -->
    <!-- every gate above was run at planning on a copy of the file with the target text applied, and all passed; Vale and typos passed on that copy -->
  </verify>
  <done>The admitted skills opens with the paragraph that fixes the form of an entry and names the `description` of each
  skill's `SKILL.md` as the owner of its scope. The eight entries keep their names, dates, reasons, citations and
  decisions and restate no scope. The dated note of 261221-htl is in place, and the rest of the file is byte-identical
  to HEAD. The lint steps and the Gradle checks of the verify block pass, and the ADR is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Confirm every citer still reads true, review ADR-0043 against ADR-0029, close the todo with its Outcome and run the full lint</name>
  <files>.planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md, .planning/todos/pending/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (lines 248-274)
    - the citing lines of planning decision 6
    - .planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md, section Outcome (the form)
  </read_first>
  <action>
1. Citers: run `git grep -n 'ADR-0043\|0043-project-skills'` on its own. Every hit outside the record class of ADR-0029
   (`docs/adr/`, `docs/upstream/`, `docs/event-model/`, the planning history under `.planning/` and
   `.planning/REQUIREMENTS.md`) must still read true. The hits inside `docs/adr/` and `.planning/REQUIREMENTS.md` are
   checked too, because they are live decisions. A citer that relied on the scope text of an entry would read false
   now. Planning decision 6 lists the citers that were known at planning, and none of them relies on it. A citer that
   reads false is a "no" that this change causes: stop and report it with the file and line, because fixing it would
   widen this item beyond its files.
2. ADR-0029 review (planning decision 9): ask the four questions of Confirmation about ADR-0043 as a whole and about the
   completed todo. Record every answer for the SUMMARY.
3. Close the todo through GSD. Resolve `$T` as planning decision 10 says, then run
   `node "$T" todo complete 2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says: done in quick
   task 261221-htl (2026-12-21) in quick batch 261221-htk on the branch `gsd/phase-4-skill-texts-and-back-links`; each
   entry of The admitted skills of ADR-0043 names the skill, the author's admission decision and why the knowledge
   became a skill of its own; the `description` of the skill's `SKILL.md` owns its scope; and a dated note records the
   change. Name the plan and summary directory
   `.planning/quick/261221-htl-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043/` in a code span. Do not
   edit `.planning/STATE.md`.
4. Stage the deletion of the pending todo and the new completed todo with plain `git add` on the two paths, each git
   command on its own (UP-0033). Commit: `docs(quick-261221-htl): close the todo on the admitted-skill scopes of
   ADR-0043`.
5. Run the verify block below: the full `mise x -- scripts/lint.sh` and the Gradle checks. Fix each finding at its
   root with no suppression, baseline or skipped step, and commit each fix. Qodana does not run, because no Kotlin or
   Gradle file changed.
6. In the SUMMARY: report the result of step 1 with the number of live citers. List the ADR-0029 answers of step 2,
   with the two candidates of planning decision 9 and the pending todo that covers each one. Hand the citation of D-04
   of quick task 261219-gtp to unit C6 (planning decision 4). Name the measured gate values.
  </action>
  <verify>
    <automated>TODO=2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md; C=.planning/todos/completed/$TODO; test -f "$C" && test ! -e ".planning/todos/pending/$TODO" && test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -c -F '261221-htl')" -ge 1 && test "$(grep -c -F 'stop-restating-the-scope-of-each-admitted-skill' .planning/STATE.md)" -ge 1 && mise x -- scripts/lint.sh && mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
git status --porcelain
git diff --name-status origin/main...HEAD</automated>
    <!-- completed todo with an Outcome that names 261221-htl: [HEAD=absent EXPECT==present @21dac406] -->
    <!-- pending copy of the todo: [HEAD=present EXPECT==absent @21dac406] -->
    <!-- STATE.md still lists the todo, because the coordinator owns that edit: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the executor refreshed Pending Todos itself] -->
    <!-- git status --porcelain: [EXPECT==empty output] -->
    <!-- git diff --name-status origin/main...HEAD: [EXPECT==only docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, the todo move from pending to completed (D plus A, or one R line), and files under .planning/quick/ and .planning/quick-batches/; no .planning/STATE.md and no other path] -->
  </verify>
  <done>Every live citer of ADR-0043 still reads true. The ADR-0029 answers are recorded for the SUMMARY. The todo is
  completed with an Outcome and committed, and STATE.md is untouched. The full lint run and the Gradle checks pass on
  the committed tree.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261221-htl, its todo, work plan unit C3 item 1, constraints) | Plan coverage |
|---|---|
| The admitted-skills section names each admitted skill with its admission decision | Task 1 step 1, target_text, planning decisions 1 and 3; Task 1 gates (bold headings, a decision sentence in every entry) |
| It cites the skill's own description (its `SKILL.md`) for its scope instead of restating it | The opening paragraph of target_text; Task 1 gates (opening paragraph, scope sentences, one-file phrases) |
| A later admission (units C5, C7, C8) adds an entry in the reduced form | The opening paragraph fixes the form; planning decision 7 (reconcile-knowledge step 4 stays true) |
| The ADR carries the 2026-12-21 date | Already set by 261221-f3l; Task 1 date guard (planning decision 5) |
| A dated update note | Task 1 step 2, target_text; Task 1 order and cksum gates |
| `checkAdrs`, `spotlessCheck` and `mise x -- scripts/lint.sh` pass | Task 1 verify (lint steps and Gradle checks), Task 2 verify (full lint) |
| The todo is closed with an Outcome | Task 2 steps 3-4 and verify |
| Todo Solution: keep only the name, the admission date and why no existing skill fits | Planning decisions 1-4 |
| Todo Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` | Task 1 and Task 2 verify |
| ADR-0029 question 2 (the reason of the todo, audit T-14), review questions on every touched artifact | Planning decision 9, Task 2 step 2 |
| Work plan C3 item 1: before C5, C7, C8 add entries | The opening paragraph; depends_on is empty, because no sibling item touches ADR-0043 or the todo |
| Every text that cites ADR-0043 still reads true | Planning decision 6, Task 2 step 1 |
| Constraint: the todo is closed with the GSD todo verb and an Outcome, and STATE.md is not edited | Task 2 step 3, planning decision 10, Task 2 STATE.md guard |
| Constraint: governed paths with the file tools only; no Prettier `--write` on `.planning/` or `.claude/` | No governed path changes (planning decision 10); the Edit tool for the ADR and the Outcome |
| Constraint: shell tests follow the `env -i` Build Rule | No shell test is added or changed |
| REQ AIDEV-02, AIDEV-03 | ADR-0043 is the interim exception of AIDEV-02 and the record of AIDEV-03's project skills; the requirement text does not change |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR-0043 to the agents that admit, rename or split a skill later (units C5, C7, C8) | They copy the form of an entry from this section, so a wrong form spreads to every later entry |
| ADR-0043 to readers of the decision history | The entries and the dated notes record why each skill was admitted; a lost reason cannot be recovered from the ADR |
| live citers to ADR-0043 | Skills, `docs/tooling.md`, other ADRs and the map cite this ADR; a citer that relied on removed text would mislead an agent |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. No threat here is high.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-htl-01 | Repudiation | an admission reason or decision dropped together with the scope sentence | medium | mitigate | The Task 1 gates keep every citation of planning decisions 1-4 (each counted), a decision sentence in every entry and all eight dated headings |
| T-261221-htl-02 | Tampering | the rule, the controls, the exit or an older dated note edited by mistake | medium | mitigate | Two `cksum` guards over everything outside the section and over More Information without the new note; the front matter date guard |
| T-261221-htl-03 | Tampering | a citer of ADR-0043 that now reads false | low | mitigate | Planning decision 6 checked the citers at planning; Task 2 step 1 checks them again on the executor's tree and stops on a false one |
| T-261221-htl-04 | Tampering | a later entry restating its scope again | low | mitigate | The opening paragraph of the section fixes the form of an entry for C5, C7 and C8 |
| T-261221-htl-05 | Tampering | `.planning/STATE.md` edited by the item while the coordinator owns it | low | mitigate | Planning decision 10; the Task 2 guard that STATE.md still lists the todo; `git diff --name-status` lists no STATE.md |
| T-261221-htl-06 | Information disclosure | text printed by the gates | low | accept | Only public tracked text and checksums are printed |
| T-261221-htl-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Task 1 verify: the reduced form, the kept citations, the dated note, the two byte-identity guards, the Vale, typos,
  latin-script, editorconfig and link-cycles steps, `checkAdrs`, `spotlessCheck` and both architecture suites.
- Task 2 verify: the todo move with its Outcome, STATE.md untouched, the full `mise x -- scripts/lint.sh`, the same
  Gradle checks on the final tree, a clean working tree, and a diff limited to the ADR, the todo and the quick files.
</verification>

<success_criteria>
- A reader of ADR-0043 finds each admitted skill with its date, the author's decision and why it became a skill, and
  is sent to the skill's `description` for what it covers. No entry repeats that scope.
- The next admission (C5, C7 or C8) has one stated form to follow, and a change of a skill's scope needs no edit of
  ADR-0043.
- Nothing else in ADR-0043 changed. Every citer still reads true, the todo is completed with an Outcome, and every gate
  passes.
</success_criteria>

<output>
Create `.planning/quick/261221-htl-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043/261221-htl-SUMMARY.md` when done
</output>
