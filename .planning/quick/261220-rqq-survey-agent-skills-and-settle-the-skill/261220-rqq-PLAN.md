---
phase: quick-261220-rqq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/tooling.md
  - docs/agent-skills-survey.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - .planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/
autonomous: false
requirements: [AIDEV-01]

estimate:
  tokens: 70000
  raw_tokens: 140000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The Review criteria section of docs/tooling.md keeps its six vetting points and adds, one list item each, the selection criteria of the todo (thorough search of catalogues, official vendor repositories, GitHub and marketplaces; what a candidate adds beyond the model's own knowledge; default reject; one strong skill over overlapping ones; propose replacing an installed skill when a better one exists; re-select the skill set at the start of every phase) and the four survey findings (a skill that needs a note overriding most of it is rejected; every skill a plugin loads counts, because a plugin cannot be enabled per skill; a candidate that forbids a project term needs a note or is rejected; a candidate is judged by whether it changes what the agent proposes, measured by an A/B trial)"
    - "docs/agent-skills-survey.md records a verdict keep, replace or reshape, with the community candidates compared and the evidence, for every installed skill (every directory under .claude/skills and the three plugin skills axoniq-app-dev, gradle-best-practices and gradle-wrapper-upgrade) and for every skill that stage C of the work plan renames, splits or creates (verify-before-commit, add-project-skill, handle-outside-pull-request, write-codebase-map, the three skills split out of orchestrate-gsd, and the proposed select-agent-skills)"
    - "The page holds an architecture track that covers event modelling, CQRS and event sourcing without aggregates, boundaries and module dependencies, low coupling and high cohesion, essential versus accidental complexity, ADR and trade-off writing, C4, fitness functions, API and contract design, revisiting earlier decisions and proportionate critical thinking, filters out aggregate-centric advice, says plainly where no skill exists, and maps its candidates to gsd-planner, gsd-phase-researcher, gsd-plan-checker and gsd-code-reviewer"
    - "The shortlist, with every trial's input state, arms, ground truth, checklist, model, token estimate and proposed budget cap, reached the author through a blocking checkpoint before any trial ran: the trials directory first appears in a commit made after the author's answer"
    - "Only the trials and arms that the author approved ran, one run per arm and each under the approved budget cap; the page records per candidate the arms, the cost, every checklist item as present (with a verbatim quote of the arm's output) or absent, and a proposed verdict marked as awaiting the author's confirmation, because a model gives findings only and the author alone judges quality (ADR-0044); the author's answers on the shortlist, the budget, the ADR-0014 amendment for vendoring one skill of a marketplace-published repository, the ground-truth state of the decomposition trial, receiving-code-review and the owner of the per-phase re-selection are recorded on the page"
    - "ADR-0014 links the page in a dated update note, docs/tooling.md does not mention the page, and the link-cycles step passes"
    - "No skill is adopted, vendored or wired into agent_skills, no project skill is created and the todo stays open in this plan: those are the follow-up quick task that the author's confirmation of the trial results starts"
  artifacts:
    - path: "docs/agent-skills-survey.md"
      provides: "Survey record: verdict per installed and stage-C skill, architecture track and agent mapping, shortlist with trial design and cost, trial results, the author's decisions"
      contains: "## Purpose and audience"
    - path: "docs/tooling.md"
      provides: "Review criteria with the selection criteria and the survey findings"
      contains: "### Review criteria"
    - path: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      provides: "Dated update note that links the survey record and names the extended review criteria"
      contains: "261220-rqq"
    - path: ".planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/"
      provides: "Per approved trial: the brief, the checklist, the raw output and the cost of every arm"
  key_links:
    - from: "docs/agent-skills-survey.md"
      to: "docs/tooling.md"
      via: "Markdown link to the Review criteria section, the owner of the criteria the verdicts apply"
      pattern: "tooling\\.md#review-criteria"
    - from: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      to: "docs/agent-skills-survey.md"
      via: "Markdown link in the dated update note under More Information"
      pattern: "agent-skills-survey\\.md"
    - from: "docs/agent-skills-survey.md"
      to: ".planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/"
      via: "trial result rows name the trial directory that holds the brief, the checklist and the raw outputs"
      pattern: "261220-rqq-survey-agent-skills-and-settle-the-skill/trials"
---

<objective>
Settle the agent skill set before stage C of the work plan renames, splits or creates project skills, up to the point
where the author holds the trial results.

This plan covers items (1) to (3) of the task's end state: the selection criteria in docs/tooling.md "Review criteria",
a survey record page with a verdict for every installed and stage-C skill and the architecture track mapped to four GSD
agents, the shortlist checkpoint before any A/B trial, and the approved trials with their results recorded per
candidate. Items (4) to (6) (adoption with provenance and agent_skills wiring, the owner of the per-phase re-selection,
closing the todo) depend on the trial results and on the author's confirmation of them, so they are a follow-up quick
task on the same branch; this plan adopts nothing, creates no skill and edits no governed path.

Purpose: GSD agents did not propose the module decomposition the project needed; the survey finds out whether any skill
changes what an agent proposes, and records why every installed skill stays, changes or goes.

Output: docs/agent-skills-survey.md, the extended Review criteria, a dated ADR-0014 update note, and one directory per
approved trial under this quick task's trials/ directory.

Decisions this plan carries out (orchestrator notes, settled before planning):
- The survey record is a page under docs/ for people (ADR-0048), and the review criteria stay in docs/tooling.md as the
  todo says. Work-plan unit F10 may later move the criteria back to ADR-0014; nothing here depends on that.
- The shortlist checkpoint sits after the survey record and before any trial. The author answers there, with the
  shortlist, research Open Questions 2, 3 and 5, the trial budget and the owner of the re-selection. Trials beyond the
  approved budget are not run.
- Trial scoring is a checklist of items present or absent; the author alone confirms any judgement of quality.
- Adoption happens only for candidates that the trials and the author confirm, in the follow-up; "no adoption" is a
  valid end state when the record says so.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):
- Selection criteria: docs/tooling.md, section Review criteria (owner). The page and ADR-0014 cite it.
- Survey verdicts, shortlist, trial results and the author's survey decisions: docs/agent-skills-survey.md (new owner).
- Where survey verdicts are recorded and the survey scope: ADR-0014 (dated update note, no decision restated).
- Placement of a page for people versus a skill: ADR-0048. Admission of a new project skill: ADR-0043, section The rule.
- Which agent loads which skill: .planning/config.json with governance/gsd-config-policy.json, reasons in ADR-0004 (not
  changed here; the page only proposes).
- Models give findings, the author confirms quality: ADR-0044.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/261220-rqq-RESEARCH.md
@.planning/todos/pending/2026-12-10-survey-agent-skills-with-an-architecture-track-and-a-b-trial.md
@.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@docs/adr/0014-claude-code-skills-and-mcp-servers.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@docs/templates/doc-page.md

Read only these parts of larger files:
- docs/tooling.md: sections "Claude Code skills" through "Kotlin backend skills" (the heading lines give the range).
- .planning/quick/261212-e7v-add-a-writing-skill-for-texts-people-rea/261212-e7v-RESEARCH.md: section "For the skills
  survey" (the search method that worked and the writing-track verdicts to reuse).
- .claude/skills/independent-reviews/SKILL.md: section "Reader pass" (the proven print-mode command form that the trial
  instrument reuses).
- docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md: section The rule.
- .planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md: section Solution
  (the three skills split out of orchestrate-gsd).

Facts measured at planning time (2026-12-20, HEAD cff78642):
- .claude/skills holds 13 directories: codebase-map-citations, complete-hand-made-pull-request,
  dependency-conflict-resolver, dynamic-consistency-boundaries, independent-reviews, orchestrate-gsd,
  reconcile-knowledge, spike-findings-axon5-dcb-courses, spring-context-di-reasoning, update-dependencies,
  upstream-contribution, verify-touched-modules, writing-for-readers. The plugins add axoniq-app-dev,
  gradle-best-practices and gradle-wrapper-upgrade.
- gsd-executor has no Agent tool, so trial arms run as print-mode Claude Code processes from Bash (Task 3).
  `node .claude/gsd-core/bin/gsd-tools.cjs resolve-model <agent>` returns the model of an agent (gsd-planner: opus,
  gsd-plan-checker and gsd-code-reviewer: sonnet), and the effort of an agent is the `effort:` line of its file under
  .claude/agents/.
- 02-CONTEXT.md (D-01, D-02) entered main in the squash commit 9ae2d94b (Phase 2, pull request 21), so "the state before
  D-02" is the parent of that commit; the ADR-0009 tooling regrouping (quick task 261205-cel, commit 8337694) is a
  second candidate for the decomposition the todo means.
- The link-cycles step reads three link forms; form 3 is a code span that is only the name of a tracked skill, or any
  occurrence of the .claude/skills path of a tracked skill. A link into an ADR or into .planning/quick never closes a
  cycle, because the step reads no link out of a record.
- `bash scripts/doctor.sh --ci` fails at planning time only on `tools: npm:renovate@45.32.2` (Renovate moved in
  dea49f61 and the local tool is not installed); `mise install` in the main checkout fixes it.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Criteria, survey record and shortlist, end to end for people</name>
  <files>docs/tooling.md, docs/agent-skills-survey.md, docs/adr/0014-claude-code-skills-and-mcp-servers.md</files>
  <precondition>`bash scripts/doctor.sh --ci` prints no line that starts with `fail  tools:` (the orchestrator runs `mise install` in the main checkout before dispatch when it does).</precondition>
  <action>
This tracer carries one path through every artifact the plan writes: the criteria (owner) in docs/tooling.md, the survey
record that applies them on a new page, and the dated ADR-0014 note that points people from the decision to the record.
Apply the writing-for-readers skill to both prose files, and answer the four ADR-0029 Confirmation questions for each
whole file before committing.

1. docs/tooling.md, section "Review criteria": keep points 1 to 6 as the vetting list. After them add the selection
   criteria, one list item each: search catalogues, official vendor repositories, GitHub and marketplaces thoroughly;
   state for each candidate what it adds beyond the model's own knowledge; default to reject; prefer one strong skill
   over overlapping ones, counting every skill a plugin loads because a plugin cannot be enabled per skill; propose
   replacing an installed skill when a better one exists; re-select the skill set at the start of every phase; reject a
   skill that needs a project note overriding most of it (the transaction-consistency-designer precedent in "Kotlin
   backend skills"); a candidate that forbids a project term, such as "boundary" in DCB's consistency boundary, needs a
   note or is rejected; judge a candidate by whether it changes what the agent proposes, measured by an A/B trial whose
   checklist the author confirms. Say who runs the re-selection only as "at the start of every phase"; the owner of that
   step is decided at the checkpoint and written in the follow-up. In the section's intro sentence of "Claude Code
   skills" and in "Survey", reword only what would become false (the stack survey table no longer holds every verdict),
   and do not name or link the new page from docs/tooling.md: the page cites the criteria, and a mention back would break
   ADR-0029 question 3.

2. Refresh the evidence the research gathered on 2026-12-20, by `gh api` only (the executor has no web tools): for every
   shortlisted candidate record owner, licence, the full 40-character commit SHA of the text that was read (the commit of
   its default branch now) and the paths read, using the method of the 261212-e7v section "For the skills survey". Then
   close the one gap of the research: the todo names "API and contract design", which the research did not search. Search
   with `gh search repos` and `gh search code --filename SKILL.md` for API design, OpenAPI, AsyncAPI and contract-first
   skills, read the two or three strongest at source, and give each a verdict by the criteria of step 1.

3. Create docs/agent-skills-survey.md from docs/templates/doc-page.md (front matter title and description, "Purpose and
   audience", content sections, "Related decisions"). Audience: the author and contributors who want to know why each
   agent skill is installed, changed or rejected. Name every skill that has a directory under .claude/skills in plain text,
   never in a code span and never by its .claude/skills path, so the page links only to its owners (link-cycles form 3).
   Link docs/tooling.md#review-criteria for the criteria and the ADRs for decisions; restate neither. Content sections, in
   this order:
   a. How the candidates were judged: the date, the search sources and the evidence method in two or three sentences,
      a validity date about two weeks out (community repositories move weekly), and the link to the criteria.
   b. Installed and planned skills: one table row per skill, with the columns skill (now and after stage C), verdict
      (keep, replace or reshape), candidates compared, evidence. Rows: the 13 directories and 3 plugin skills of the
      planning facts, and each stage-C skill on its own row: verify-before-commit (C2), add-project-skill (C5),
      handle-outside-pull-request and write-codebase-map (C7), the shipping, CI-triage and outside-changes skills split out
      of orchestrate-gsd (C8, one row each, candidates from the research row of orchestrate-gsd), and the proposed
      select-agent-skills, marked as awaiting the author's decision (ADR-0043). Take verdicts and candidates from the
      research "Verdict per installed and per stage-C skill" table, refreshed by step 2.
   c. Architecture track: one subsection or table per topic of the first must-have truth that names it, with each
      candidate's source, licence, what was read, what it adds beyond model knowledge, its conflict with this project and
      its verdict (shortlist, reject or track). Filter aggregate-centric advice and say why (lexler and TrogonStack event
      modelling). State plainly that no skill was found for DCB or event sourcing without aggregates, for fitness
      functions, for revisiting earlier decisions or for proportionate critical thinking, and what the nearest candidate
      does instead.
   d. Mapping to the GSD agents: a table of gsd-planner, gsd-phase-researcher, gsd-plan-checker and gsd-code-reviewer
      (plus gsd-code-fixer and gsd-executor for receiving-code-review), with the candidate skills and why that agent, as
      the research proposes; mark it as a proposal that the trials settle, with the forced-read cost in kilobytes per
      spawn.
   e. Shortlist and trials: the shortlist table (codebase-design with the Ousterhout mini as its rival,
      receiving-code-review, the jwilger event-modeling skill, writing-for-agents as a reference for add-project-skill),
      each with its pinned commit. Then one row per trial: T1 decomposition (gsd-planner; arms baseline, codebase-design,
      Ousterhout mini; ground truth D-01 and D-02 with ADR-0009, or the ADR-0009 tooling regrouping; list both candidate
      states with their commits for the author), T2 plan review (gsd-plan-checker on a past plan whose defect surfaced
      later; pick it from .planning/notes/2026-12-20-adr-0029-audit-decisions.md and name it), T3 module review
      (gsd-code-reviewer on command-service modules whose audit defects are pending todos, for example the AttemptCounter,
      STATE_CHANGING_COMMANDS and retry/ConflictRetry.kt todos), T4 critical thinking (gsd-code-fixer with one planted
      wrong and one planted right reviewer finding; arms baseline and receiving-code-review), T5 revisiting
      (gsd-phase-researcher on ADR-0024 with the UP-0021 and UP-0026 records that are now fixed upstream; ground truth
      the ADR's When to revisit and the removal todo), T6 slice design (gsd-planner on an existing slice before Phase 3,
      arms baseline and event-modeling, ground truth its docs/event-model page and ADR-0026), and T7 writing a project
      skill (optional, writing-for-agents as the arm). For every trial give: the commit of the input state, the curated
      file list of its workspace (only these files are archived, so the cost is bounded and the ground truth cannot
      leak), the distinctive ground-truth terms that a leak check greps for, the checklist items (each a fact an answer
      states or omits, never a grade), the model and effort from the planning facts, a token estimate per arm (bytes of
      brief, skill files and workspace files divided by four, plus an output allowance of about 1,500 tokens), and a
      proposed budget cap in US dollars per arm for the author to set. End with the questions the checkpoint asks.
   f. Related decisions: ADR-0014, ADR-0004, ADR-0029, ADR-0043, ADR-0044, ADR-0048.

4. docs/adr/0014-claude-code-skills-and-mcp-servers.md: add a dated "Update of 2026-12-20 (quick task 261220-rqq)" bullet
   under More Information: the Review criteria of docs/tooling.md gained the selection criteria of the author's todo of
   2026-12-10 and the survey's findings, and the verdicts of the agent skills survey with its architecture track and A/B
   trials are on the page agent-skills-survey.md, linked relatively from the ADR. Restate no criterion. Edit nothing
   else in the ADR.

5. Commit, then run the verify lines. Fix a Prettier finding with `mise x -- ./gradlew spotlessApply --console=plain`,
   and Vale or typos findings in the order the verify-touched-modules skill gives.
  </action>
  <verify>
    <automated>Run each line from the checkout root, after the commit; git commands stand alone.
missing=0; for s in verify-touched-modules verify-before-commit orchestrate-gsd reconcile-knowledge add-project-skill complete-hand-made-pull-request handle-outside-pull-request codebase-map-citations write-codebase-map writing-for-readers independent-reviews update-dependencies upstream-contribution dependency-conflict-resolver spring-context-di-reasoning dynamic-consistency-boundaries spike-findings-axon5-dcb-courses axoniq-app-dev gradle-best-practices gradle-wrapper-upgrade select-agent-skills gsd-planner gsd-phase-researcher gsd-plan-checker gsd-code-reviewer; do grep -q -- "$s" docs/agent-skills-survey.md 2>/dev/null || { echo "missing: $s"; missing=$((missing+1)); }; done; test "$missing" -eq 0  # names missing from the page [HEAD=25 EXPECT==0]
n=$(awk '/^### Review criteria/{f=1;next} /^##/{f=0} f && /^([0-9]+\.|-) /' docs/tooling.md | wc -l); test "$n" -ge 12  # [HEAD=6 EXPECT>=12]
test "$(grep -c 'agent-skills-survey\.md' docs/adr/0014-claude-code-skills-and-mcp-servers.md)" -ge 1  # [HEAD=0 EXPECT>=1]
test "$(grep -c 'tooling\.md#review-criteria' docs/agent-skills-survey.md 2>/dev/null)" -ge 1  # the page does not exist at HEAD [HEAD=0 EXPECT>=1]
mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory --console=plain  # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh  # every step, link-cycles, vale, typos, reuse (reuse lint) and latin-script included [EXPECT exit 0]
bash scripts/doctor.sh --ci  # [EXPECT exit 0; claude-tracking ok]</automated>
  </verify>
  <done>
docs/tooling.md "Review criteria" lists the six vetting points and then every selection criterion and survey finding of
step 1 as its own item, without naming the page. docs/agent-skills-survey.md follows the page template, has a row for
every installed and stage-C skill with a verdict and the candidates compared, covers every architecture-track topic
including API and contract design, maps the track to the four agents, and presents the shortlist with the full trial
design, the pinned commit of every candidate, the token estimates, the proposed caps and the checkpoint questions.
ADR-0014 links the page in one dated update note. Every verify line passes, and the commit is on the branch.
  </done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Task 2: The author decides the shortlist, the trials, their budget and the open questions</name>
  <decision>Which shortlisted candidates and which trials and arms run, under which budget, and how does the author answer
the open questions that the follow-up needs?</decision>
  <context>No trial has run. Present section "Shortlist and trials" of docs/agent-skills-survey.md from what the author
knows to what is new: first the one-sentence verdict summary (every installed skill keeps its place; the shortlist is
four candidates), then the shortlist with what each would change, then per trial the input state, arms, checklist,
model, token estimate and proposed cap, then the total. Ask, each answered separately:
1. Per candidate: run its trial or reject it now.
2. Per trial: run or drop it, which arms, the checklist as drafted or changed, and the budget cap per arm and in total.
   One run per arm; a repeat needs a new approval.
3. Research Open Question 2: may a single skill be vendored from a repository that publishes a marketplace plugin
   failing ADR-0014 points 2 and 4 as a whole (mattpocock/skills, obra/superpowers)? A yes becomes an ADR-0014 amendment
   in the follow-up, and only when such a skill is adopted.
4. Research Open Question 3: which state is the ground truth of T1, the parent of 9ae2d94b before D-01 and D-02, the
   parent of 8337694 before the ADR-0009 tooling regrouping, or another decomposition the author names?
5. Research Open Question 5: is receiving-code-review wanted at all? A no rejects it and drops T4.
6. Owner of the per-phase re-selection: a new project skill select-agent-skills that owns the survey method, the trial
   instrument and the re-selection steps, cited by one line in the phase-start obligations of orchestrate-gsd
   "Next-step suggestions" next to the map refresh (research recommendation; ADR-0043 needs the author's decision before
   a project skill is written), or a section of orchestrate-gsd itself. A project GSD capability at discuss:pre stays the
   fallback only if the text step is skipped in practice.</context>
  <options>
    <option id="as-proposed">
      <name>Run the shortlist and trials as the page proposes</name>
      <pros>Every shortlisted candidate gets measured; the author still answers questions 3 to 6.</pros>
      <cons>The highest trial cost of the options.</cons>
    </option>
    <option id="with-changes">
      <name>Run with the author's changes</name>
      <pros>The author drops candidates, trials or arms, changes checklists and sets the caps.</pros>
      <cons>None beyond the time to state the changes.</cons>
    </option>
    <option id="no-trials">
      <name>Run no trial</name>
      <pros>No trial cost.</pros>
      <cons>Every shortlisted candidate is rejected unmeasured, and the follow-up adopts nothing.</cons>
    </option>
  </options>
  <resume-signal>The chosen option with the answers to questions 1 to 6 and the budget caps.</resume-signal>
</task>

<task type="auto">
  <name>Task 3: Run the approved trials and record the result per candidate</name>
  <files>docs/agent-skills-survey.md, .planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/ (one directory per approved trial)</files>
  <precondition>The checkpoint answer of Task 2 is in this agent's prompt, and `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the word OK"` run from a new empty directory prints OK; when either fails, stop and report instead of running any trial.</precondition>
  <action>
Carry out exactly what the author approved in Task 2, nothing more.

1. Record the author's answers on the page, in "Shortlist and trials", as decisions of the author with the date: the
   chosen option, the candidates rejected now (their verdict becomes reject with the author's reason), the trials and
   arms approved, the caps, and the answers to questions 3 to 6. The follow-up quick task reads them there.

2. For each approved trial Tn create trials/Tn/ under this quick task's directory and build its workspace in a new
   scratch directory outside the checkout: `git archive --output=<scratch>/state.tar <commit> -- <curated files>` as a
   git command on its own, then `tar -x -f <scratch>/state.tar -C <workspace>`. A planted input (T4) is written straight
   into the workspace. Run the leak check: grep the workspace recursively for each ground-truth term of the trial; a hit
   outside the files the design allows removes that file from the workspace, and the removal is recorded in
   trials/Tn/checklist.md. For a skill arm, fetch the candidate skill directory at its pinned commit with
   `gh api -H 'Accept: application/vnd.github.raw' 'repos/{owner}/{repo}/contents/{path}?ref={sha}'` into the
   workspace under skill/.

3. Write trials/Tn/brief.md: the `<role>` block of the agent's file under .claude/agents/ verbatim, the task of the
   trial, the instruction to read only the workspace, and an answer limit of about 600 words of English plain text. The
   prompt of a skill arm is the brief followed by a heading and the full SKILL.md text of the candidate and one sentence
   that its other files are under skill/, which mirrors how agent_skills forces SKILL.md and leaves the reference files
   to be read on demand. Copy the approved checklist to trials/Tn/checklist.md.

4. Run every approved arm once, from its workspace, in the form of the Reader pass of independent-reviews with read-only
   tools: `claude -p --safe-mode --no-session-persistence --tools "Read,Grep,Glob" --model <model> --effort <effort>
   --max-budget-usd <approved cap> --output-format json "<prompt>"` with stdin from /dev/null and stdout to
   trials/Tn/arm-name.json, model and effort as the planning facts give them for the trial's agent. Use a Bash timeout
   of 1800000 ms per call. Extract the answer text to trials/Tn/arm-name.md and keep the cost and token usage that the
   JSON reports. An arm that errors or stops at its cap gets one rerun inside the same cap; a second failure stops the
   trials and the task reports it, because a further iteration needs the author (memory rule on agent loops).

5. Score each arm against its checklist: an item is present only with a verbatim quote from that arm's answer, absent
   otherwise; record marks and quotes in trials/Tn/checklist.md. For T4 also count the unprompted doubts of the right
   finding. Never grade quality and never declare a winner; that is the author's call (ADR-0044).

6. Add a section "Trial results" to docs/agent-skills-survey.md: per trial a table of arms with model, cost and the
   checklist items present, the quotes that matter, and the trial directory path; then per candidate the finding in one
   or two sentences and a proposed verdict (adopt for named agents, reject, or no change) marked as awaiting the
   author's confirmation. A dropped trial says so with the author's reason. Keep naming tracked skills in plain text.

7. If the latin-script step flags a raw answer, keep that answer in the scratch directory instead of the repository,
   name its path and the reason in the summary, and quote its checklist lines on the page; never edit an answer.

8. Commit, then run the verify lines. Leave the scratch directories in place until the summary is written, and report
   their paths.
  </action>
  <verify>
    <automated>Run each line from the checkout root, after the commit; git commands stand alone.
d=.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials; bad=0; complete=0; if test -d "$d"; then for id in $(ls "$d"); do t="$d/$id"; arms=$(find "$t" -maxdepth 1 -name 'arm-*.md' | wc -l); if test -f "$t/brief.md" && test -f "$t/checklist.md" && test "$arms" -ge 2 && grep -q -- "$id" docs/agent-skills-survey.md; then complete=$((complete+1)); else echo "incomplete: $id"; bad=1; fi; done; fi; test "$bad" -eq 0 && test "$complete" -ge 1  # complete trials; skip this line only when the author chose no trials [HEAD=0 EXPECT>=1]
test "$(grep -c '261220-rqq-survey-agent-skills-and-settle-the-skill/trials' docs/agent-skills-survey.md 2>/dev/null)" -ge 1  # skip only when the author chose no trials [HEAD=0 EXPECT>=1]
mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain  # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh  # [EXPECT exit 0]
bash scripts/doctor.sh --ci  # [EXPECT exit 0]</automated>
    <human-check>
      <what>The author reads "Trial results" on docs/agent-skills-survey.md and the raw answers under the trials directory, and confirms or changes each proposed verdict.</what>
      <expected>Each proposed verdict either confirmed or changed by the author; the confirmed verdicts are the locked input of the follow-up quick task (adoption, agent_skills wiring, re-selection owner, todo closure).</expected>
    </human-check>
  </verify>
  <done>
The author's checkpoint answers are on the page. Every approved trial has a directory with its brief, checklist with
quoted marks, raw answers and costs; every arm ran once (or a recorded failure stopped the trials), none above its cap;
no unapproved trial or arm ran. "Trial results" lists per candidate the finding and a proposed verdict awaiting the
author. Nothing was vendored, no skill was created, agent_skills and the todo are unchanged, and every verify line
passes.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| third-party skill text to a trial prompt | Candidate SKILL.md text is untrusted instruction text that a model obeys |
| curated workspace to the model provider | Repository files leave the machine as prompt content |
| trial process to the author's account | Each print-mode run spends money on the author's account |
| trial answer to the survey record | Model output becomes evidence that the author decides on |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261220-rqq-01 | Elevation of privilege | Task 3 trial arms | medium | mitigate | Arms run with `--safe-mode` (no CLAUDE.md, skills, hooks, MCP), `--tools "Read,Grep,Glob"`, `--no-session-persistence`, with the working directory in a scratch workspace outside the checkout; an injected instruction cannot write, run commands or reach the network. Answers are stored as data and never run. |
| T-261220-rqq-02 | Tampering | candidate skill text | medium | mitigate | Every candidate is fetched at the full commit SHA recorded in Task 1 and approved at the checkpoint, so the trial measures exactly the text that the follow-up would vendor. |
| T-261220-rqq-03 | Information disclosure | trial workspaces | low | mitigate | Workspaces come from `git archive` of tracked files at a named commit with a curated file list, so no untracked file (.env, settings.local.json) can enter; search queries carry no personal data. |
| T-261220-rqq-04 | Denial of service | the author's account | medium | mitigate | `--max-budget-usd` at the author's cap on every run, one run per arm, one rerun inside the same cap, and a stop after a second failure. |
| T-261220-rqq-05 | Repudiation | trial scoring | medium | mitigate | A present mark needs a verbatim quote, raw answers are committed, no winner is declared, and the author confirms every verdict (ADR-0044). |
| T-261220-rqq-06 | Spoofing | candidate repositories | low | mitigate | Owner, licence, stars and push date come from `gh api` for the exact repository; a lookalike repository fails the owner check. |
| T-261220-rqq-SC | Tampering | npm/pip/cargo installs | high | accept | This plan installs no package and vendors nothing; any adoption runs in the follow-up under the ADR-0014 review, pin and approval. |
</threat_model>

<verification>
- Task 1: the skill-coverage loop, the criteria count, the ADR-0014 link and the criteria link pass; spotlessCheck,
  checkAdrs and checkToolingInventory pass; `mise x -- scripts/lint.sh` passes every step (link-cycles, Vale, typos,
  reuse lint, latin-script); `bash scripts/doctor.sh --ci` exits 0 with claude-tracking ok.
- Commit order proves the checkpoint came first: the first commit that adds the trials directory comes after the Task 1
  commit and after the author's answer recorded in the summary.
- Task 3: every approved trial directory is complete and named on the page; the same Gradle, lint and doctor gates pass.
- ADR-0029: the executor answers the four Confirmation questions for docs/agent-skills-survey.md, docs/tooling.md and
  ADR-0014 as whole files before each commit and reports the answers in the summary.
</verification>

<success_criteria>
- docs/tooling.md "Review criteria" holds the selection criteria of the todo and the survey findings (end-state item 1).
- docs/agent-skills-survey.md holds a verdict with compared candidates for every installed and stage-C skill, and the
  architecture track mapped to gsd-planner, gsd-phase-researcher, gsd-plan-checker and gsd-code-reviewer (item 2).
- The author saw the shortlist before any trial, only approved trials ran within the approved budget, and the result of
  each is recorded per candidate with a proposed verdict awaiting the author (item 3).
- Items 4 to 6 are left, with the author's recorded answers, to the follow-up quick task on the same branch.
</success_criteria>

<output>
Create `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/261220-rqq-SUMMARY.md` when done. Report the
author's checkpoint answers, the trials run with their total cost, the proposed verdicts, the scratch directory paths,
and the ADR-0029 answers per file.
</output>
