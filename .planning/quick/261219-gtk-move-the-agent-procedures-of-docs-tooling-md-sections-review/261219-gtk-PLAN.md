---
phase: quick-261219-gtk
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/independent-reviews/SKILL.md
  - docs/tooling.md
  - .gitignore
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - .planning/REQUIREMENTS.md
  - .claude/CLAUDE.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - docs/adr/0004-gsd-configuration.md
  - .planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review/261219-gtk-SUMMARY.md
autonomous: true
requirements: [AIDEV-02]

must_haves:
  truths:
    - "An agent that reviews an upstream text or patch, or a decision document for the author, finds the steps of the fresh-agent fact pass, the Codex second opinion and the cold reader pass, and the model of the fresh agent, in the new project skill `independent-reviews`; both command blocks of the page reach it byte for byte, and the brief and triage of the reader pass stay in `writing-for-readers`, which the skill cites (D-01, D-02, D-05)"
    - "An agent that prepares an upstream pull request finds the local CodeRabbit run (the command block byte for byte, the version check around each run, the options, the hourly limit and the record entry) in a section of `upstream-contribution` that cites ADR-0030 for the rules and the upstream-record template for the fields (D-03)"
    - "An agent that runs `/gsd-review` meets the Bash timeout rule of the review lane through `orchestrate-gsd`, whose description now names `/gsd-review` (D-04)"
    - "The sections Reviews and Upstream pull request review of `docs/tooling.md` keep, under their unchanged headings, only what a person needs: what each review is, how it starts and what to expect, the setup and sign-in of Codex and CodeRabbit, the limits, how the CodeRabbit pin moves and what leaves the machine; they name the skills in plain words and in none of the link forms of ADR-0029, and the page outside the two sections is unchanged (D-06, D-07, D-08)"
    - "`independent-reviews` is admitted like every project skill: `.gitignore` tracks only its SKILL.md, the claude-tracking step of `scripts/doctor.sh` accepts it with a case in `scripts/test-doctor.sh`, ADR-0043 and AIDEV-02 record it, and the generated Project Skills table of `.claude/CLAUDE.md` lists it (D-01)"
    - "Every pointer at the moved text names its new home (the two lines of `upstream-contribution`, the Codex CLI bullet of ADR-0004 with a dated note); every other pointer at the two sections still names text that stays; records under `docs/upstream/` and planning history are untouched (D-09)"
    - "No link cycle; `checkAdrs`, `spotlessCheck`, `checkToolingInventory`, both architecture suites, `scripts/test-doctor.sh` and the full `scripts/lint.sh` pass on the final commit"
  artifacts:
    - path: ".claude/skills/independent-reviews/SKILL.md"
      provides: "The steps and commands of the fresh-agent and Codex reviews of texts and patches that GSD does not review"
      contains: "name: independent-reviews"
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The local CodeRabbit run of an upstream patch"
      contains: "## Local CodeRabbit review"
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The Bash timeout of the `/gsd-review` lane"
      contains: "/gsd-review"
    - path: "docs/tooling.md"
      provides: "What a person needs about the reviews: what they are, how they start, what to expect, setup and sign-in"
      contains: "skill for independent reviews"
    - path: "scripts/doctor.sh"
      provides: "The claude-tracking allow-list entry of the new skill"
      contains: "independent-reviews"
    - path: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      provides: "The recorded admission of the new project skill"
      contains: "independent-reviews"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/independent-reviews/SKILL.md"
      via: "the code span `independent-reviews` in Start here and in Approval and publication (a use; the new skill never points back)"
    - from: ".claude/skills/independent-reviews/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the code span `writing-for-readers` for the brief, the reader line and the triage of the reader pass (writing-for-readers links nowhere)"
    - from: ".claude/skills/independent-reviews/SKILL.md"
      to: "docs/tooling.md"
      via: "the code span path for the setup of the Codex CLI (the page names the skill only in plain words, so no cycle)"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/tooling.md"
      via: "the code span path for the install and sign-in of the CodeRabbit CLI"
    - from: ".claude/CLAUDE.md"
      to: ".claude/skills/independent-reviews/SKILL.md"
      via: "generate-claude-md copies the description into the generated Project Skills table (ADR-0028), which link-cycles skips"
---

<objective>
Move the agent procedures of the `docs/tooling.md` sections "Reviews" and "Upstream pull request review" into project
skills, as ADR-0048 decides, and leave on the page what a person needs.

Today an agent that reviews an upstream draft or a decision document, runs the local CodeRabbit review or runs
`/gsd-review` finds the commands only when it knows to open a page written for people (ADR-0048, Context). This plan:

1. creates the project skill `independent-reviews` for the fresh-agent fact pass, the Codex second opinion, the reader
   pass and the model of the fresh agent, admits it as ADR-0043 requires, and trims the Reviews section to the overview,
   how the reviews start, what to expect, the setup and what leaves the machine (D-01, D-02, D-05, D-07, D-08);
2. moves the local CodeRabbit run into `upstream-contribution` and the review-lane timeout into `orchestrate-gsd`, trims
   the Upstream pull request review section, and repoints the two lines of `upstream-contribution` and the Codex CLI
   bullet of ADR-0004 (D-03, D-04, D-06, D-09);
3. sweeps the repository for pointers, applies the ADR-0029 review to every touched artifact, writes the SUMMARY and
   runs every gate.

Purpose: every procedure reaches the agent through the description of a skill when its task needs it, in one form.
Output: one new skill, two edited skills, two trimmed page sections, the admission files, two amended ADRs, a regenerated
`.claude/CLAUDE.md` and the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.planning/notes/documentation-boundary-between-people-and-agents.md
@docs/tooling.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/orchestrate-gsd/SKILL.md

## Sorting of the two sections (planner, at c89330e9; the executor confirms it in the SUMMARY)

Section "Reviews" (`docs/tooling.md` lines 632-738):

| Paragraph | Kind of text | Owner of its rules | Destination |
|---|---|---|---|
| Intro sentence (the reviews cover different kinds of work) | explanation for people | the page | stays |
| Which review covers what, bullet Phase plans | how to start, what to expect | ADR-0004 (Codex reviewer), GSD | stays |
| Which review covers what, bullet Quick tasks | how to start, what to expect | GSD | stays |
| Which review covers what, bullet Texts that GSD does not review | overview; names `writing-for-readers` as a code span and points "below" | ADR-0030 (Reviews), ADR-0044 | stays, rewritten in plain words (Task 1) |
| Which review covers what, bullet on the ADR-0029 questions | pointer | ADR-0029 | stays |
| Why Codex | pointer | ADR-0004 | stays |
| Which Claude model | decision of 2026-12-14 with its reason, and the instruction how a fresh agent is dispatched | the page today (quick task 261214-nzr; no ADR) | moves to `independent-reviews` with its reason (Task 1) |
| Setup | how-to for a person: install, sign in, local Codex settings | the page; pins in ADR-0004 | stays |
| Running /gsd-review in Claude Code | reference (lane length, GSD and CLI limits) plus one instruction for the session (the Bash timeout) | limits: the page and ADR-0004; timeout cap: ADR-0004 | limits stay as what to expect; the instruction moves to `orchestrate-gsd` (Task 2) |
| AGENTS.md | pointer | ADR-0004 | stays |
| The second opinion (command, options, request, triage, listing) | agent procedure | rules: ADR-0030, ADR-0044; model pin: ADR-0004 | moves to `independent-reviews` (Task 1) |
| The reader pass (commands, isolation, verified versions, judging) | agent procedure | brief and triage: `writing-for-readers`; clarity: ADR-0044 | commands move to `independent-reviews`; the brief stays where it is (Task 1) |
| What leaves the machine | explanation for people | ADR-0004 | stays |

Section "Upstream pull request review" (`docs/tooling.md` lines 979-1057):

| Paragraph | Kind of text | Owner of its rules | Destination |
|---|---|---|---|
| Intro (what the review is, the opt-in mise environment) | explanation and reference | ADR-0030, the page | stays |
| Plan and limits | reference | the page (vendor documentation) | stays |
| Install | how-to for a person, with the never-update rule and the self-replacement fact | ADR-0030 (version), the page | stays; one clause that points at the Review block changes (Task 2) |
| Login | how-to for a person (signing in) | the page | stays |
| Review (command block, version check, options, limit) | agent procedure, plus one sentence on what goes to CodeRabbit | ADR-0030 (part Reviews) | the procedure moves to `upstream-contribution`; the data sentence stays in a new paragraph on how it runs (Task 2) |
| Record | agent procedure | ADR-0030; fields: `docs/templates/upstream-record.md` | moves to `upstream-contribution`, citing the template (Task 2) |
| Updates | reference (how the pin moves) plus by-hand steps that copy the body of the Renovate pull request | the body of the CodeRabbit package rule in `renovate.json5` | the first sentence stays; the copied steps go (Task 2, D-06) |
| Scope (upstream pull requests only) | reference | ADR-0030 | stays |

## Owners of the rules this plan touches (ADR-0029 applied to the plan)

| Rule or fact | Owner | What this plan does there |
|---|---|---|
| Procedures for agents live in skills, pages for people hold overview, reference, how-to for people and how to start; a page names a skill in plain words only | ADR-0048 | Followed, cited |
| Where project skills live and how one is admitted | ADR-0043 (third-party skills: ADR-0014) | Amended with the new admission (Task 1) |
| The steps of admitting a project skill | `docs/tooling.md`, paragraph "Adding a project skill" | Followed, unchanged |
| When the upstream reviews run, their rounds, the brief of an issue draft, the CodeRabbit version rule, the triage of local findings | ADR-0030, part Reviews | Cited by both skills, unchanged |
| How a finding on a text counts; the author alone confirms clarity | ADR-0044 | Cited, unchanged |
| Codex as the default reviewer, its pinned model and effort, the approval of what goes to OpenAI, `AGENTS.md` | ADR-0004 | One bullet repointed and a dated note (Task 2) |
| The brief, the reader line and the triage of the reader pass | `writing-for-readers`, section "Reader pass in the reviews" | Cited, unchanged |
| The fields of a local CodeRabbit run in a record | `docs/templates/upstream-record.md`, section "Local CodeRabbit review" | Cited, unchanged |
| The steps that refresh `mise.upstream.lock` on an update | the body of the CodeRabbit package rule in `renovate.json5` | Cited by the page, unchanged |
| Link forms, records, cycles; the review questions | ADR-0029 | Applied in Task 3 |
| The generated sections of `.claude/CLAUDE.md` | ADR-0028 | Regenerated with the pinned generator only |
| Verification before a commit; writing for readers | `verify-touched-modules`; `writing-for-readers` | Followed |

`scripts/doctor.sh` is a governed path (`governance/governed-paths.txt`): edit it with the Edit tool only, never through
a shell write. In an agent worktree no prompt appears; the merge back asks the author once (ADR-0015) and the pull
request needs the `governance-approved` label (ADR-0003). No other file of this plan is governed; edit them with the file
tools too.

## Decisions (made by the planner from the item, ADR-0048 and the measurements below; the author approves them at the end)

- D-01: One new project skill, `independent-reviews`, takes the fresh-agent fact pass, the Codex second opinion, the
  reader-pass commands and the model of the fresh agent. No admitted skill covers them: `upstream-contribution` covers
  upstream texts and patches only, while decision documents for the author get the same reviews (ADR-0044 lists them);
  `writing-for-readers` holds how to write only and is self-contained by the author's direction (quick tasks 261214-nzs
  and 261215-vhm), so CLI commands would give it a second reason to change (ADR-0029, rule 1); `orchestrate-gsd` covers
  GSD workflows, and these reviews are not one. The quick-batch item allows one new skill in exactly this case, and
  ADR-0043 records the admission as a decision of the author of 2026-12-19, the day the author approved the batch; the
  author confirms or reverses it at the final approval (ADR-0043, Confirmation).
- D-02: `writing-for-readers` stays unchanged. Its section "Reader pass in the reviews" keeps the brief and the triage,
  which change with the writing rules; the new skill cites it.
- D-03: The local CodeRabbit run and its record go into a new section of `upstream-contribution`, the one skill about
  upstream patches. Its description stays as it is: it already names reviewing an upstream pull request and triaging
  local CodeRabbit findings.
- D-04: The instruction to give the Bash call of the `/gsd-review` lane its long timeout goes into `orchestrate-gsd`,
  which covers the GSD workflows of the orchestrating session; its description gains `/gsd-review`, without which the
  rule would not reach the session that runs the review.
- D-05: The model rule of the fresh agent (Opus by default, Fable on the author's request) moves into the new skill with
  its reason, because the agent applies it when it dispatches a review; the page names no model of the fresh agent.
- D-06: The by-hand steps of "Updates" go from the page without a skill copy. The body of every Renovate pull request
  for the CodeRabbit CLI already lists them (the package rule in `renovate.json5`), and that is where whoever handles the
  update meets them; a skill copy would be a third copy (ADR-0029, rule 2). `renovate.json5` and `mise.upstream.toml`
  stay untouched: their pointers name the section that keeps the install, the sign-in and how the pin moves.
- D-07: Both headings and every paragraph for people stay as they are, except the sentences this plan names, because
  the page itself (Getting started step 8, the Codex CLI row, the settings bullet of Tracked Claude Code files, the scope
  paragraph), ADR-0004, the codex step comment of `scripts/doctor.sh`, `renovate.json5` and `mise.upstream.toml` point at
  them.
- D-08: The page names a skill in plain words, in none of the link forms of ADR-0029 (ADR-0048, The order of the moves):
  "skill for independent reviews" and "skill for upstream contributions". The two code-span mentions of
  `writing-for-readers` in Reviews go.
- D-09: References measured at c89330e9: only `upstream-contribution` (two lines) and ADR-0004 (the Codex CLI bullet)
  point at moved text. `.github/CONTRIBUTING.md`, `AGENTS.md`, the hand-written part of `.claude/CLAUDE.md`, ADR-0030,
  ADR-0044, ADR-0048 and `writing-for-readers` point at neither moved paragraph, so they stay unchanged. The other
  pointers at the two sections name text that stays.
- D-10: The pending todo "Move agent procedures from the docs into skills" stays pending: every item of the batch works
  on it, and the orchestrator closes it when the last one has landed.

## Facts measured at planning time (HEAD c89330e9, 2026-12-19)

- `docs/tooling.md` has 1165 lines; Reviews spans lines 632-738 and holds two fenced bash blocks (9 command lines
  outside comments); Upstream pull request review spans lines 979-1057 and holds one fenced bash block (6 command lines).
- No tracked file names `independent-reviews`.
- `.gitignore` lines 23-39 hold the ADR-0043 comment and one three-line block per project skill; `scripts/doctor.sh`
  lines 933-955 hold the claude-tracking comment, the allow-list expression and the fail message; `scripts/test-doctor.sh`
  line 1379 holds the loop of tracked project skills. AIDEV-02 is line 213 of `.planning/REQUIREMENTS.md`; AIDEV-03 names
  the project skills as a group.
- ADR-0043 says "AIDEV-02 names the six skills below"; its More Information has dated "Updated on" entries and a
  Decisions line. ADR-0004 and ADR-0043 carry the day of their last update as `date`.
- ADR-0004 line 478 says that the Reviews section of the page has the setup and the second-opinion command; lines
  435-436 (the overview), 472 (the setup) and 514 (a dated entry) name text that stays.
- `.claude/skills/upstream-contribution/SKILL.md` line 20 sends to both sections for the commands, line 97 names the
  Reviews section for the reviews; line 87 is the Verification bullet on local CodeRabbit findings.
- `.claude/skills/orchestrate-gsd/SKILL.md` line 3 (description) names `/gsd-verify-work` and not `/gsd-review`; the
  skill links `docs/tooling.md` already.
- The Renovate package rule of the CodeRabbit CLI (`renovate.json5` around line 455) lists in the pull request body the
  lock refresh, the signature check of `SHA256SUMS`, the checksum comparison, the commit of `mise.upstream.lock`, the
  install and the version print.
- `writing-for-readers` holds no link; `upstream-contribution` and `orchestrate-gsd` link `docs/tooling.md`;
  `docs/tooling.md` names `writing-for-readers` twice in Reviews (a code span and a path) and no other project skill.
- `.planning/config.json`: `workflow.human_verify_mode` is `end-of-phase`; `agent_skills` maps no GSD agent to
  `upstream-contribution`, and the new skill serves the orchestrating session the same way, so no mapping changes.

## Constraints for the executor

- The executor runs in an agent worktree. Re-read every file before editing it: line numbers here are those of
  c89330e9, and a sibling item of batch 261219-gtj may have changed a file of this plan first (the batch serialises items
  that share a file). Where a sibling already moved a rule of ADR-0030 into `upstream-contribution`, cite the current
  owner of each rule.
- Every commit of this item has a subject of the form `<type>(261219-gtk): ...`. The guards find the item's base as the
  parent of the commit that adds `.claude/skills/independent-reviews/SKILL.md`, so Task 1 makes that commit first.
- Keep every moved command block a top-level fenced block at column 0, never inside a list item, so its lines stay
  byte for byte and the verbatim gates can find them.
- Do not commit the SUMMARY; the orchestrator commits it with the PLAN.
- Invoke the `writing-for-readers` skill before drafting any text of the page or a skill, and follow it. Wrap Markdown
  by hand at 120 columns; Prettier keeps prose as written. Plain present tense, British spelling, "for example" instead
  of the Latin abbreviation.
- Texts cite ADR numbers, requirement IDs, UP records and quick task IDs, never the D-numbers of this plan.
- Move a command block byte for byte; change moved prose only where it points at the page ("below", "this section") or
  must cite an owner instead.
- `mise.upstream.toml` and the CodeRabbit rule of `renovate.json5` stay untouched: their pointers reach the first sentence
  of Updates, which names the pull request body as the place of the steps.
- No suppression, exclusion, baseline, Vale or typos rule change; fix every finding in the text.
- Run each git command on its own, never `git stash`, never `git add -f`.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` true): `api-coverage.cjs --json` over this plan returned
  `detected: false` with no signals. The plan integrates no external API: the Codex and CodeRabbit CLIs keep the
  commands they run today and only move between files, so there is no API surface to cover.
- Assumption delta: `workflow.assumption_delta` is unset, so the contribution is inactive; a quick item has no ROADMAP
  phase section, and `assumption-delta scan 261219-gtk` returned `skipped` (`phase_unresolved`). Read by hand, the plan gives the noun "procedure
  for an agent" one primary home (a skill) instead of the page, and leaves no copy beside it. Decision: promote.
- Schema push detection: `workflow.schema_push_detection` is unset, and no file of any ORM schema pattern is in scope.
  Detected: false, so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat is high.
</checkpoint_detectors>

<assumption_delta_decision>
Primary noun: the project skill as the home of every agent procedure of the two sections. Decision: promote. Rationale:
the page keeps only the person's side and a plain-words pointer, and no procedure stays in two forms (ADR-0048).
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Move the review procedures of Reviews into the new skill independent-reviews, admit it and trim the section, end to end</name>
  <files>.claude/skills/independent-reviews/SKILL.md, docs/tooling.md, .gitignore, scripts/doctor.sh, scripts/test-doctor.sh, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, .planning/REQUIREMENTS.md, .claude/CLAUDE.md</files>
  <read_first>docs/tooling.md (section Reviews whole, and the paragraph "Adding a project skill" of Tracked Claude Code files), .claude/skills/writing-for-readers/SKILL.md (section "Reader pass in the reviews"), docs/adr/0030-upstream-publication-after-reviews-and-approval.md (part Reviews), docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (Decision Outcome), docs/adr/0004-gsd-configuration.md (section "Decision: Codex is the default cross-AI reviewer"), docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md (whole), docs/adr/0048-documentation-for-people-and-skills-for-agents.md (The order of the moves), .gitignore (lines 1-45), scripts/doctor.sh (function check_claude_tracking), scripts/test-doctor.sh (the claude-tracking cases), .planning/REQUIREMENTS.md (AIDEV-02), .claude/skills/codebase-map-citations/SKILL.md (the form of a short project skill)</read_first>
  <action>
Tracer: the fresh-agent and Codex review procedures reach an agent through one new project skill, the skill is admitted
and listed, and the Reviews section keeps what a person needs (D-01, D-02, D-05, D-07, D-08).

1. Re-read the files of this task at the current HEAD and invoke the writing-for-readers skill.

2. Create `.claude/skills/independent-reviews/SKILL.md`, a single file in this order:
   a. Front matter of exactly four lines: the opening fence, `name: independent-reviews`, the description below as one
      plain line (never a folded scalar, UP-0024; it holds no colon followed by a space), the closing fence. The
      description: How the author's agent runs the independent reviews of a text or patch that GSD does not review,
      the fact pass of a fresh Claude agent, the Codex second opinion and the cold reader pass of both. Use it when an
      upstream issue, comment, forum post or pull request draft, an upstream patch or a decision document that puts
      options to the author is reviewed before the author sees it, when choosing the model of the fresh review agent,
      and when listing the findings of these reviews.
   b. Heading `# Independent reviews` and an opening paragraph: the skill holds the steps and commands of these reviews,
      and their rules stay with their owners, which it cites and does not restate: ADR-0030 (part Reviews) for an
      upstream text or patch, ADR-0044 for how a finding counts and who confirms that a text is clear, ADR-0004 for the
      pinned Codex model and effort and for the approval of what goes to OpenAI, the `writing-for-readers` skill for the
      brief, the reader line and the triage of the reader pass, and `docs/tooling.md`, section "Reviews", for the setup
      of the Codex CLI. When the Codex CLI is missing or not signed in, stop and ask the author to set it up as that
      section says.
   c. `## The reviewers`: the content of the page paragraph "Which Claude model", with its reason (the review stage of
      UP-0035, quick task 261214-ad2, 2026-12-14): the fresh agent runs on Claude Opus, a fact pass as an Agent call
      with the opus model and a reader pass with the opus model option of the Claude print-mode command; on Claude Fable
      only when the author asks; independence comes from Codex, a model of another family (ADR-0004). Its last sentence,
      which says the model is changed on the page, becomes: this skill is the one place that names the model of the
      fresh agent. Add that Codex runs with the model and effort that `review.models.codex` and `review.effort.codex` of
      `.planning/config.json` pin (ADR-0004); the commands of this skill name both, so they change together with those
      keys.
   d. `## Fact pass`: the fresh agent gets the text or the diff and what it rests on, but no earlier conclusions, works
      read-only and verifies its findings with probes, as ADR-0030 (part Reviews, bullet Fresh agent) decides for an
      upstream text or patch, and the same way for a decision document. It answers the review questions of ADR-0029
      (Confirmation). Its findings go into the summary of the task that applies the reviews.
   e. `## Codex second opinion`: move the page paragraph "The second opinion" here whole: where to run it, the note on
      the codex-cli help it was verified against, the command block byte for byte, the paragraph on the options and the
      ban on any option that widens or bypasses the sandbox, the approvals or the project trust, the list of what the
      request holds (with its two fixed sentences), why both sentences are needed, the triage (ADR-0030 and ADR-0044),
      the listing next to the fresh-agent findings and that the author sees the draft only after both reviews
      (ADR-0030).
   f. `## Reader pass`: move the page paragraph "The reader pass" here whole, its command block byte for byte and the
      paragraph after it (print mode without tools in safe mode, no session persistence, the empty directories, the
      verified versions, judging by meaning, listing, the author alone confirms clarity). Replace its sentence that names
      the path of the writing skill and says that the section holds the commands by one citation of the
      `writing-for-readers` skill, section "Reader pass in the reviews", for the brief, the reader line and the triage.
   g. The skill links to no other skill than `writing-for-readers`, because skills that use it point at it and a link
      back would close a cycle (ADR-0029, rule 3), and it says nothing about where the text stood before.

3. `docs/tooling.md`, section Reviews:
   a. Delete the paragraphs "Which Claude model", "The second opinion" (its command block, the options paragraph, the
      request list and the triage paragraph included) and "The reader pass" (its command block and the paragraph after
      it included).
   b. Rewrite the third bullet of "Which review covers what" in plain words: texts and patches that GSD does not review
      (upstream issue, comment and pull request drafts, upstream patches, and decision documents that put options to the
      author) get a fact pass by a fresh Claude agent, a second opinion by Codex and a cold reader pass by both. Keep the
      ADR-0030 link that owns the rules of these reviews and the brief for an upstream issue draft, and add that ADR-0044
      decides how their findings count. The bullet names no skill as a code span or a path and says nothing "below".
   c. After the bullet list, add one paragraph with the bold label "How these reviews start and what to expect." for a
      person: ask Claude Code to review a draft, for example in a `/gsd-quick` task, or let the task that writes such a
      text or patch run the reviews; the agent follows its skill for independent reviews by itself (use exactly the
      plain words "skill for independent reviews"). Expect the findings of every pass side by side in the summary of the
      task, each fixed or answered with a reason (ADR-0030), and the draft only after both reviews (ADR-0030); the
      author alone confirms that a text is clear (ADR-0044). Codex needs the setup below.
   d. Leave the intro sentence, the other three bullets, "Why Codex", "Setup", the paragraph on running `/gsd-review`
      (Task 2 edits it), the `AGENTS.md` paragraph and "What leaves the machine" byte for byte, and keep the heading
      `## Reviews`.

4. Admit the skill as the paragraph "Adding a project skill" of the page and ADR-0043 say:
   a. `.gitignore`: add `independent-reviews` to the ADR-0043 comment of the project skills, and its three-line block
      (the directory, everything in it, its SKILL.md) after the last project skill.
   b. `scripts/doctor.sh` (governed: Edit tool only): add the name to the claude-tracking comment, to the alternation of
      the single-SKILL.md skills in the allow-list expression and to the list in the fail message. Change nothing else.
   c. `scripts/test-doctor.sh`: add the name to the loop of the tracked project skills.
   d. ADR-0043: add "and on 2026-12-19 for `independent-reviews`" to the admission dates of the first Considered
      Options bullet; raise the count of "AIDEV-02 names the ... skills below" to the number of admitted-skill bullets
      after this edit; add an admitted-skills bullet whose bold lead is the skill name in a code span followed by
      "(2026-12-19)": a single SKILL.md with the steps and commands of the fresh-agent and Codex reviews of texts and
      patches that GSD does not review; the commands sat on a page for people, where an agent finds them only when it
      knows to open it (ADR-0048); no admitted skill covers them, for the reasons of D-01 written as prose; the author
      allowed one new project skill for a procedure that no admitted skill covers when approving quick batch 261219-gtj
      on 2026-12-19. In More Information add 2026-12-19 to the Decisions line and the entry "Updated on (execution day)
      (recorded by quick task 261219-gtk): the author admitted `independent-reviews` on 2026-12-19 on the terms above.
      The rule, the controls and the exit did not change." Set `date` to the execution day.
   e. `.planning/REQUIREMENTS.md`, AIDEV-02: add `independent-reviews` to the list of interim project skills. AIDEV-03
      stays.

5. Regenerate `.claude/CLAUDE.md` from the worktree root with a plain run of the pinned generator, never `--auto` and
   never a file-tool edit of a managed section (ADR-0028). Use `.claude/gsd-core/bin/gsd-tools.cjs` when it exists in
   the worktree, otherwise the same path under the main checkout root derived from
   `git rev-parse --path-format=absolute --git-common-dir`. Run node as the lint step does, under `env -i` with only
   `PATH`, `HOME` and `GSD_HOME` set to a fresh empty directory from mktemp, with the argument `generate-claude-md`.
   Afterwards `git status --short` shows only the expected files; revert and report anything else the generator wrote.

6. Run `mise x -- ./gradlew spotlessApply --console=plain`, add each file by its path, and commit with the subject
   `feat(261219-gtk): move the independent review procedures into a project skill` and the trailer exactly
   `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. Then run the verify lines, each on its own; a fix is a new
   commit.
  </action>
  <verify>
    <automated>L=$(git ls-files -- .claude/skills/independent-reviews) && test "$(printf '%s\n' "$L" | grep -c -v -x -F '.claude/skills/independent-reviews/SKILL.md')" -eq 0  # only the SKILL.md is tracked; an empty listing counts as one line [HEAD=1 EXPECT==0 @c89330e9]</automated>
    <automated>test "$(awk 'NR==1 && $0=="---"{n++} NR==2 && $0=="name: independent-reviews"{n++} NR==3 && /^description: [^>|]/{n++} NR==4 && $0=="---"{n++} END{print n+0}' .claude/skills/independent-reviews/SKILL.md)" -eq 4  # four-line front matter with a plain one-line description [HEAD=absent EXPECT==4 @c89330e9]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && C=$(printf '%s\n' "$B" | awk '/^## Reviews$/{s=1; next} /^## /{s=0} s' | awk '/^```bash$/{f=1; next} /^```$/{f=0} f' | grep -v '^#') && test "$(printf '%s\n' "$C" | grep -c .)" -ge 9 && test "$(printf '%s\n' "$C" | while IFS= read -r l; do grep -q -x -F -- "$l" .claude/skills/independent-reviews/SKILL.md || echo "missing: $l"; done | wc -l | tr -d ' ')" -eq 0  # both command blocks of Reviews, byte for byte [HEAD=9 EXPECT==0 @c89330e9]</automated>
    <automated>S=.claude/skills/independent-reviews/SKILL.md; test "$(for k in 'model: "opus"' '--model opus' 'Fable' 'review.models.codex' 'Write the review in English: it is stored as a file of a repository.' 'git-ignored file that can hold secrets' '`writing-for-readers`' 'Reader pass in the reviews' 'docs/tooling.md' 'ADR-0030' 'ADR-0044' 'ADR-0029'; do grep -q -F -- "$k" "$S" 2>/dev/null || echo "missing: $k"; done | wc -l | tr -d ' ')" -eq 0  # [HEAD=12 EXPECT==0 @c89330e9]</automated>
    <automated>R=$(awk '/^## Reviews$/{s=1; next} /^## /{s=0} s' docs/tooling.md) && test "$(for k in 'codex exec' 'claude -p' '**Which Claude model.**' '**The second opinion.**' '**The reader pass.**'; do printf '%s\n' "$R" | grep -q -F -- "$k" && echo "still in Reviews: $k"; done | wc -l | tr -d ' ')" -eq 0  # [HEAD=5 EXPECT==0 @c89330e9]</automated>
    <automated>test "$(grep -c -E '`(independent-reviews|upstream-contribution|orchestrate-gsd|writing-for-readers)`|skills/(independent-reviews|upstream-contribution|orchestrate-gsd|writing-for-readers)' docs/tooling.md)" -eq 0  # no skill named in a link form of ADR-0029 [HEAD=2 EXPECT==0 @c89330e9]</automated>
    <automated>test "$(awk '/^## Reviews$/{s=1; next} /^## /{s=0} s' docs/tooling.md | grep -c -F 'skill for independent reviews')" -ge 1  # how these reviews start, in plain words [HEAD=0 EXPECT>=1 @c89330e9]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && test "$(for h in 'The reviews of this repository cover' '**Why Codex.**' '**Setup.**' '**`AGENTS.md`.**' '**What leaves the machine.**'; do diff <(printf '%s\n' "$B" | awk -v h="$h" 'index($0,h)==1{f=1} f&&/^$/{exit} f') <(awk -v h="$h" 'index($0,h)==1{f=1} f&&/^$/{exit} f' docs/tooling.md) >/dev/null || echo "changed: $h"; done | wc -l | tr -d ' ')" -eq 0  # paragraphs for people that stay [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: rewrite one of these paragraphs]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && test "$(diff <(printf '%s\n' "$B" | awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s') <(awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s' docs/tooling.md) | wc -l | tr -d ' ')" -eq 0  # the page outside the two sections, headings included [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: edit the page outside the two sections or rename one of their headings]</automated>
    <automated>test "$(grep -c -x -F '!/.claude/skills/independent-reviews/SKILL.md' .gitignore)" -eq 1  # [HEAD=0 EXPECT==1 @c89330e9]</automated>
    <automated>test "$(grep -c 'independent-reviews' scripts/doctor.sh)" -ge 3  # comment, allow-list and fail message [HEAD=0 EXPECT>=3 @c89330e9]</automated>
    <automated>test "$(grep -c 'independent-reviews' scripts/test-doctor.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @c89330e9]</automated>
    <automated>O=$(DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh --ci 2>&1 || true); test "$(printf '%s\n' "$O" | grep -c '^ok  claude-tracking:')" -eq 1  # [HEAD=1 EXPECT==1 @c89330e9 GUARD MUTATION: track the new SKILL.md without its allow-list entry]</automated>
    <automated>mise x -- bash scripts/test-doctor.sh</automated>
    <automated>A43=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; test "$( { grep -q -F '**`independent-reviews` (2026-12-19).**' "$A43" || echo adr-bullet; grep -q -F 'recorded by quick task 261219-gtk' "$A43" || echo adr-note; grep -F '**AIDEV-02**' .planning/REQUIREMENTS.md | grep -q -F '`independent-reviews`' || echo aidev-02; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=3 EXPECT==0 @c89330e9]</automated>
    <automated>test "$(grep -c '^| independent-reviews |' .claude/CLAUDE.md)" -eq 1  # [HEAD=0 EXPECT==1 @c89330e9]</automated>
    <automated>mise x -- scripts/lint.sh claude-md link-cycles</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck checkToolingInventory --console=plain</automated>
  </verify>
  <done>`independent-reviews` is a tracked single SKILL.md with a plain one-line description that holds the model of the fresh agent, the fact pass, the Codex second opinion and the reader-pass commands, both command blocks byte for byte, and cites ADR-0030, ADR-0044, ADR-0004, ADR-0029, `writing-for-readers` and the page's setup. The Reviews section keeps its heading and its paragraphs for people byte for byte, describes these reviews and how they start in plain words, and names no skill in a link form; the page outside the two sections is unchanged. `.gitignore`, the claude-tracking allow-list and its test, ADR-0043, AIDEV-02 and the Project Skills table admit and list the skill; doctor's claude-tracking line is ok, test-doctor passes, and claude-md, link-cycles, checkAdrs, spotlessCheck and checkToolingInventory pass on the commit.</done>
</task>

<task type="auto">
  <name>Task 2: Move the local CodeRabbit run into upstream-contribution and the review-lane timeout into orchestrate-gsd, trim the page and repoint the references</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, .claude/skills/orchestrate-gsd/SKILL.md, docs/tooling.md, docs/adr/0004-gsd-configuration.md, .claude/CLAUDE.md</files>
  <read_first>docs/tooling.md (section Upstream pull request review whole, and the paragraph on running /gsd-review in section Reviews), .claude/skills/upstream-contribution/SKILL.md (whole), .claude/skills/orchestrate-gsd/SKILL.md (whole), docs/adr/0030-upstream-publication-after-reviews-and-approval.md (part Reviews: Local CodeRabbit review, The CodeRabbit CLI and its version, Local CodeRabbit findings), docs/templates/upstream-record.md (section Local CodeRabbit review), renovate.json5 (the package rule of the CodeRabbit CLI and its pull request body), docs/adr/0004-gsd-configuration.md (section "Decision: Codex is the default cross-AI reviewer" and More Information), .claude/skills/independent-reviews/SKILL.md as committed by Task 1</read_first>
  <action>
Move the two remaining agent procedures to the skills that own their kind of work, trim the page to the person's side
and repoint every reference to moved text (D-03, D-04, D-06, D-07, D-08, D-09).

1. Re-read the files of this task at the current HEAD and invoke the writing-for-readers skill.

2. `.claude/skills/upstream-contribution/SKILL.md`:
   a. Add a section `## Local CodeRabbit review` between "Verification" and "Approval and publication". Open it with:
      ADR-0030 (part Reviews) decides when the review runs, that the CLI version is checked before each run and how
      every finding is handled; the maintainer installs the CLI and signs in as `docs/tooling.md`, section "Upstream
      pull request review", says, and when the CLI is missing or not signed in, stop and ask the author. Then move from
      the Review paragraph of that page section: its lead sentence (resolve the pinned binary in this repository, run it
      in the upstream clone, because the CLI has no option for the working directory and reads the upstream
      configuration from the clone) and its command block byte for byte; the version comparison with
      `mise.upstream.toml` before each run, the forced reinstall from the checksum in `mise.upstream.lock` on a mismatch
      and the check after each run, citing ADR-0030 (bullet The CodeRabbit CLI and its version) for why; syncing with the
      upstream default branch first and passing no configuration file of this repository; why the comparison point is
      named with the base-commit option and not the base option (the Git preference it would save in the clone); the
      fresh and plain options; the Free limit of three reviews an hour, the refusal message the CLI prints when it is
      reached and the wait for the next hour (2026-12-06). From the Record paragraph: record each run in the record
      section `Local CodeRabbit review` in the shape of `docs/templates/upstream-record.md`, with the version printed
      right before the run, and read the mode line that the CLI prints and record it, never assuming OSS (reason: UP-0024
      on 2026-12-06, a clone whose origin was the fork). Add one bullet: never run the update command of the CLI and
      install none of the CodeRabbit skills it offers, because the review uses the CLI alone (ADR-0030).
   b. Move the Verification bullet on local CodeRabbit findings (ADR-0030, bullet Local CodeRabbit findings) into the new
      section, so that the section holds every step of the local review.
   c. In "Start here", rewrite the bullet that sends to the tooling page for the commands: the `independent-reviews`
      skill holds the steps of the fresh-agent and Codex reviews, and the section Local CodeRabbit review of this skill
      holds the CodeRabbit run. Keep its sentence on the two template shapes.
   d. In "Approval and publication", replace the parenthesis after "fresh agent and Codex" that names the tooling page
      by the `independent-reviews` skill.
   e. Leave the description line unchanged (D-03).

3. `docs/tooling.md`, section Upstream pull request review:
   a. Delete the Review paragraph, its command block and the paragraphs after the block up to the Record paragraph, and
      the Record paragraph.
   b. In their place, after "Login", add one paragraph with the bold label "How it runs and what to expect." for a
      person: the author's agent runs the review inside the upstream clone while it prepares an upstream pull request,
      after the review rounds of ADR-0030 have closed, as its skill for upstream contributions says (use exactly the
      plain words "skill for upstream contributions"); keep the sentence on what goes to CodeRabbit with its privacy and
      terms links; expect every finding fixed or shown with its trade-off before publication (ADR-0030), and one entry
      per run in the record section `Local CodeRabbit review`, whose presence the author confirms when approving the
      final diff and text (ADR-0030).
   c. In "Install", change only the clause that excepts the Review block, so that it says each CLI command on this page
      runs through the `MISE_ENV=upstream mise x --` prefix.
   d. In "Updates", keep the first sentence and delete the by-hand steps after it, because the body of every Renovate
      update pull request lists them (D-06).
   e. Leave the intro, "Plan and limits", "Login" and the scope paragraph at the end byte for byte, and keep the heading.

4. `docs/tooling.md`, section Reviews: give the paragraph on running `/gsd-review` in Claude Code the bold label "What
   to expect from `/gsd-review`." Keep the 20-minute lane, the raised `BASH_MAX_TIMEOUT_MS` cap and every limit sentence,
   and drop only the instruction to the session about the timeout of its Bash call, which moves to `orchestrate-gsd`.

5. `.claude/skills/orchestrate-gsd/SKILL.md`:
   a. Add a section `## Cross-AI plan review` after "Plan checker": run the review lane of `/gsd-review` in one Bash
      call whose timeout parameter is 1800000 ms, because the lane runs up to 20 minutes and the project settings let a
      Bash call run 30 minutes (`BASH_MAX_TIMEOUT_MS`, ADR-0004). When the lane refuses a prompt as too large, the
      limits are in `docs/tooling.md`, section "Reviews". Reason: quick task 261210-fuf, which made Codex the default
      reviewer on 2026-12-10.
   b. In the description, turn "when running /gsd-verify-work" into "when running /gsd-review or /gsd-verify-work".
      Change nothing else of the line.

6. `docs/adr/0004-gsd-configuration.md`: rewrite the bullet on the Codex CLI as a host tool (option 30) so that it names
   the setup of the CLI in the Reviews section of `docs/tooling.md` and the second-opinion command in the project skill
   `independent-reviews`. Add to More Information the entry "Updated on (execution day) (recorded by quick task
   261219-gtk): the second-opinion command moved from the Reviews section of `docs/tooling.md` to the project skill
   `independent-reviews`, as ADR-0048 decides; the setup of the CLI stays on the page. No decision changed." Set `date`
   to the execution day. The lines on the overview, on the read-only setup and the dated entry of 2026-12-16 stay.

7. Regenerate `.claude/CLAUDE.md` exactly as Task 1, step 5 says (the description of `orchestrate-gsd` changed). Run
   `mise x -- ./gradlew spotlessApply --console=plain`, add each file by its path, and commit with the subject
   `docs(261219-gtk): move the CodeRabbit run and the review lane timeout into their skills` and the same trailer. Then
   run the verify lines, each on its own; a fix is a new commit.
  </action>
  <verify>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && C=$(printf '%s\n' "$B" | awk '/^## Upstream pull request review$/{s=1; next} /^## /{s=0} s' | awk '/^```bash$/{f=1; next} /^```$/{f=0} f' | grep -v '^#') && test "$(printf '%s\n' "$C" | grep -c .)" -ge 6 && test "$(printf '%s\n' "$C" | while IFS= read -r l; do grep -q -x -F -- "$l" .claude/skills/upstream-contribution/SKILL.md || echo "missing: $l"; done | wc -l | tr -d ' ')" -eq 0  # the CodeRabbit command block, byte for byte [HEAD=6 EXPECT==0 @c89330e9]</automated>
    <automated>U=.claude/skills/upstream-contribution/SKILL.md; test "$( { grep -q -x '## Local CodeRabbit review' "$U" || echo section; for k in 'mise install --force http:coderabbit' 'coderabbit.baseBranch' '--fresh' '--plain' 'Review limit reached' 'docs/templates/upstream-record.md' 'mode line' 'Local CodeRabbit findings' '`independent-reviews`'; do grep -q -F -- "$k" "$U" || echo "missing: $k"; done; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=8 EXPECT==0 @c89330e9]</automated>
    <automated>U=.claude/skills/upstream-contribution/SKILL.md; test "$( { grep -q -F 'sections "Reviews" and "Upstream pull request review", hold' "$U" && echo start-here; grep -q -F '`docs/tooling.md` "Reviews")' "$U" && echo approval; } | wc -l | tr -d ' ')" -eq 0  # pointers at moved text [HEAD=2 EXPECT==0 @c89330e9]</automated>
    <automated>P=$(awk '/^## Upstream pull request review$/{s=1; next} /^## /{s=0} s' docs/tooling.md) && test "$(for k in 'review --committed' '**Review.**' '**Record.**' 'mise lock http:coderabbit' 'outside the Review block'; do printf '%s\n' "$P" | grep -q -F -- "$k" && echo "still in the section: $k"; done | wc -l | tr -d ' ')" -eq 0  # [HEAD=5 EXPECT==0 @c89330e9]</automated>
    <automated>test "$(awk '/^## Upstream pull request review$/{s=1; next} /^## /{s=0} s' docs/tooling.md | grep -c -F 'skill for upstream contributions')" -ge 1  # how the review runs, in plain words [HEAD=0 EXPECT>=1 @c89330e9]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && test "$(for h in 'Before a pull request goes to an upstream repository' '**Plan and limits.**' '**Login.**' 'The review covers upstream pull requests only.'; do diff <(printf '%s\n' "$B" | awk -v h="$h" 'index($0,h)==1{f=1} f&&/^$/{exit} f') <(awk -v h="$h" 'index($0,h)==1{f=1} f&&/^$/{exit} f' docs/tooling.md) >/dev/null || echo "changed: $h"; done | wc -l | tr -d ' ')" -eq 0  # paragraphs for people that stay [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: rewrite one of these paragraphs]</automated>
    <automated>test "$(grep -c -F '**Updates.** The pin moves only through a pull request' docs/tooling.md)" -eq 1  # [HEAD=1 EXPECT==1 @c89330e9 GUARD MUTATION: drop the first sentence of Updates]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && test "$(diff <(printf '%s\n' "$B" | awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s') <(awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s' docs/tooling.md) | wc -l | tr -d ' ')" -eq 0  # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: edit the page outside the two sections or rename one of their headings]</automated>
    <automated>R=$(awk '/^## Reviews$/{s=1; next} /^## /{s=0} s' docs/tooling.md) && test "$( { printf '%s\n' "$R" | grep -q -F 'timeout: 1800000' && echo timeout; printf '%s\n' "$R" | grep -q -F 'input_too_large' || echo limits; printf '%s\n' "$R" | grep -q -F 'What to expect from `/gsd-review`.' || echo label; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=2 EXPECT==0 @c89330e9]</automated>
    <automated>O=.claude/skills/orchestrate-gsd/SKILL.md; test "$( { grep -q -x '## Cross-AI plan review' "$O" || echo section; grep -q -F '1800000' "$O" || echo timeout; awk 'NR==3' "$O" | grep -q -F 'when running /gsd-review or /gsd-verify-work' || echo description; grep '^| orchestrate-gsd |' .claude/CLAUDE.md | grep -q -F '/gsd-review or /gsd-verify-work' || echo table; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=4 EXPECT==0 @c89330e9]</automated>
    <automated>A04=docs/adr/0004-gsd-configuration.md; test "$( { grep -q -F 'section "Reviews", has the setup and' "$A04" && echo stale; grep -q -F '`independent-reviews`' "$A04" || echo pointer; grep -q -F 'recorded by quick task 261219-gtk' "$A04" || echo note; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=3 EXPECT==0 @c89330e9]</automated>
    <automated>mise x -- scripts/lint.sh claude-md link-cycles</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck checkToolingInventory --console=plain</automated>
  </verify>
  <done>`upstream-contribution` holds the local CodeRabbit run in its own section (the command block byte for byte, the version check around each run, the options, the hourly limit, the record entry with the mode line, the findings bullet) and points at `independent-reviews` instead of the page for the review steps. `orchestrate-gsd` holds the review-lane timeout and names `/gsd-review` in its description and in the generated table. The Upstream pull request review section keeps its heading, intro, limits, install, sign-in, the first sentence of Updates and the scope paragraph, and gains a paragraph on how the review runs and what to expect; the Reviews section keeps every limit under "What to expect from `/gsd-review`". ADR-0004 names the new home of the second-opinion command with a dated note. claude-md, link-cycles, checkAdrs, spotlessCheck and checkToolingInventory pass on the commit.</done>
</task>

<task type="auto">
  <name>Task 3: Sweep the references, apply the ADR-0029 review, write the SUMMARY and run the full gates</name>
  <files>.planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review/261219-gtk-SUMMARY.md</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (Confirmation, the three questions), every artifact as committed by Tasks 1 and 2, .planning/quick/261219-f42-record-the-documentation-boundary-betwee/261219-f42-SUMMARY.md (the form of the review and of the notes for the orchestrator), the verify-touched-modules skill (sections 6 and 7)</read_first>
  <action>
Close the item: the reference sweep, the review, the SUMMARY and the full verification (D-09, D-10).

1. Reference sweep. List with `git grep -n` every pointer outside `.planning/` and `docs/upstream/` at the two sections
   and at the moved paragraphs (search the section names, the anchors `#reviews` and `#upstream-pull-request-review`,
   and the labels of the moved paragraphs). Confirm that each remaining pointer names text that stays: the overview,
   the read-only setup and the dated 2026-12-16 entry of ADR-0004; the codex step comment of `scripts/doctor.sh`; the
   CodeRabbit package rule of `renovate.json5` and the header of `mise.upstream.toml`, which name the install and how
   the pin moves; the page's own links (Getting started step 8, the Codex CLI row, the settings bullet of Tracked Claude
   Code files, the scope paragraph); the measurement in ADR-0048. Confirm that `.github/CONTRIBUTING.md`, `AGENTS.md`,
   the hand-written part of `.claude/CLAUDE.md`, ADR-0030, ADR-0044 and `writing-for-readers` point at neither moved
   paragraph. A stale pointer that this item caused is fixed in a new commit with a subject starting
   `fix(261219-gtk):`, and the verify lines of the task that wrote the file run again. Records under `docs/upstream/`
   and planning history stay untouched.

2. Review (ADR-0029, Confirmation): for the new skill, the edited parts of `upstream-contribution` and
   `orchestrate-gsd`, the two page sections, the edited parts of ADR-0004 and ADR-0043, the `.gitignore` block, the
   claude-tracking edit and its test, the AIDEV-02 line and the generated table (whose sources are the skill
   descriptions), state the purpose in one sentence and answer the three questions. Question 2 includes a search for
   copies of the moved rules outside their new owners, for example
   `git grep -n -e 'Fable' -e 'coderabbit.baseBranch' -e 'Review limit reached' -e 'reader-prompt-codex'` outside
   `.planning/` and `docs/upstream/`; the expected hits are only the new owners and the ADRs that decide the rule. A "no"
   that this item caused is fixed in a new commit with a subject starting `fix(261219-gtk):`. A "no" in text this item
   did not write (for example the never-update rule that both ADR-0030 and the Install paragraph state) is a finding
   with a one-line proposal and its owner, not a fix. Give no verdict on whether a text is clear: the author alone
   confirms that (ADR-0044).

3. SUMMARY at the output path, in the summary template's form, with these sections in this order:
   `## Sorting of the two sections` (the two tables of this plan as executed, every paragraph with its kind, owner and
   destination), `## Decisions for the author` (D-01 to D-10 with their outcomes; D-01 the admission of the new skill
   and D-06 the dropped update steps marked as choices the author may reverse), `## ADR-0029 review`,
   `## Notes for the orchestrator` and `## Verification` (every command of step 4 with its result and the commit it ran
   on, as section 7 of verify-touched-modules says). The notes hold: the quick-task row of `.planning/STATE.md`; the
   governed path `scripts/doctor.sh`, so the merge prompt and the `governance-approved` label; that the author reads the
   new skill and the edited page sections (ADR-0043, Confirmation; ADR-0044) and confirms the admission of
   `independent-reviews`; that the pending todo "Move agent procedures from the docs into skills" stays pending until
   every item of batch 261219-gtj has landed; for item 261219-gtn, that the steps of the fresh-agent and Codex reviews
   now live in `independent-reviews` and the CodeRabbit run in `upstream-contribution`, both citing ADR-0030 part
   Reviews; for items 261219-gtl and 261219-gtp, that this item changed the same admission files and the Project Skills
   table; that the auto-memory on fresh-agent reviews on Opus is now owned by `independent-reviews`, for the next
   knowledge reconciliation; every finding of step 2 outside this item.

4. Run the verify lines, each on its own. The full `scripts/lint.sh` runs after the last commit, because its `eol` step
   skips while tracked files differ from `HEAD`; record its summary line. A later edit of a committed file is a new
   commit; amend nothing. No Kotlin or Gradle file changes, so Qodana does not run.
  </action>
  <verify>
    <automated>git grep -q -i -e 'see "The reader pass"' -e 'section "Reviews", has the setup and' -e 'sections "Reviews" and "Upstream pull request review", hold' -e '`docs/tooling.md` "Reviews")' -- ':!.planning' ':!docs/upstream'; test $? -eq 1  # exit status of the search for stale pointers at moved text [HEAD=0 EXPECT==1 @c89330e9]</automated>
    <automated>S=.planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review/261219-gtk-SUMMARY.md; test "$( { for h in '## Sorting of the two sections' '## Decisions for the author' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" 2>/dev/null || echo "missing: $h"; done; for k in 'governance-approved' 'ADR-0043' 'ADR-0044' 'STATE.md' '261219-gtn'; do grep -q -F -- "$k" "$S" 2>/dev/null || echo "missing: $k"; done; } | wc -l | tr -d ' ')" -eq 0  # [HEAD=10 EXPECT==0 @c89330e9]</automated>
    <automated>S=.planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review/261219-gtk-SUMMARY.md; A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && L=$(git log --format= --name-only "$F^..HEAD") && test "$(printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -v -x -E '\.claude/skills/(independent-reviews|upstream-contribution|orchestrate-gsd)/SKILL\.md|docs/tooling\.md|\.gitignore|scripts/(test-)?doctor\.sh|docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists\.md|docs/adr/0004-gsd-configuration\.md|\.planning/REQUIREMENTS\.md|\.claude/CLAUDE\.md|\.planning/quick/261219-gtk-[^/]+/261219-gtk-(PLAN|SUMMARY)\.md' | while IFS= read -r f; do grep -q -F -- "$f" "$S" 2>/dev/null || echo "unplanned: $f"; done | wc -l | tr -d ' ')" -eq 0  # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: commit another file without naming it in the SUMMARY]</automated>
    <automated>A=$(git log --diff-filter=A --format=%H -- .claude/skills/independent-reviews/SKILL.md) && F=$(printf '%s\n' "$A" | tail -n 1) && test -n "$F" && B=$(git show "$F^:docs/tooling.md") && test "$(diff <(printf '%s\n' "$B" | awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s') <(awk '/^## /{s=($0=="## Reviews" || $0=="## Upstream pull request review")} !s' docs/tooling.md) | wc -l | tr -d ' ')" -eq 0  # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: a fix commit that edits the page outside the two sections]</automated>
    <automated>R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain && test -f "$R" && test "$(grep -c . "$R")" -eq 0  # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: break an ADR in a review fix]</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- bash scripts/test-doctor.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <human-check>The author reads `.claude/skills/independent-reviews/SKILL.md`, the new section of `upstream-contribution` and the two edited sections of `docs/tooling.md` with the review questions of ADR-0029 and confirms that they are clear (ADR-0043, Confirmation; ADR-0044), and confirms or reverses the admission of `independent-reviews` (D-01) and the dropped update steps of the page (D-06).</human-check>
  </verify>
  <done>No pointer outside planning history and upstream records names moved text, and every remaining pointer at the two sections names text that stays. The SUMMARY has the five sections, the sorting tables as executed, the decisions with their outcomes, the review of every touched artifact and the notes for the orchestrator (STATE row, governed path and label, the author's reading and the admission, the pending todo, the notes for the sibling items, the memory owner, findings outside the item). Only planned files, or files the SUMMARY names, changed since the item's base. checkAdrs reported nothing, the Gradle gates and test-doctor passed, and the full `scripts/lint.sh` exited 0 on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| the author's machine to OpenAI | The Codex commands of the new skill send review requests, and for a fact pass the files Codex reads, to OpenAI |
| the author's machine to CodeRabbit | The local review sends the diff of an upstream patch to CodeRabbit with a self-replacing CLI |
| repository text to every Claude session | The new skill and the edited skills instruct every session whose task matches their descriptions |
| governed path to `main` | `scripts/doctor.sh` is governed, so its merge asks the author and its pull request needs the label |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-gtk-01 | Information disclosure | Codex second opinion and reader pass in `independent-reviews` | medium | mitigate | Both command blocks move byte for byte, proven by the verbatim gate of Task 1: the read-only sandbox, the ephemeral session, the empty directory of the reader pass and the request sentence that forbids opening git-ignored secret files stay, and the ban on options that widen the sandbox moves with them; "What leaves the machine" stays on the page; ADR-0004 keeps the approval and the residual risk |
| T-261219-gtk-02 | Tampering | local CodeRabbit run in `upstream-contribution` | medium | mitigate | The command block moves byte for byte (Task 2 gate), and the version check before and after each run, the forced reinstall from the checksum in `mise.upstream.lock` and the ban on the update command move with it (Task 2 key-phrase gate); ADR-0030 keeps the rule |
| T-261219-gtk-03 | Elevation of privilege | claude-tracking allow-list of `scripts/doctor.sh` | low | mitigate | One exact name joins the alternation; test-doctor runs the tracked-skill loop and the existing lookalike cases; Edit tool only; the merge prompt of ADR-0015 and the `governance-approved` label of ADR-0003 put the author's eyes on the diff |
| T-261219-gtk-04 | Repudiation | admission of a new project skill | low | mitigate | ADR-0043 records the decision, its date and its source (the batch approval of 2026-12-19); the author confirms or reverses it at the final approval (human-check of Task 3) |
| T-261219-gtk-05 | Tampering | generated sections of `.claude/CLAUDE.md` | low | mitigate | Regenerated only by a plain run of the pinned generator under `env -i`; the claude-md lint step proves equality with the generator's output |
| T-261219-gtk-06 | Tampering | the signature check of a CodeRabbit update after the page drops its copy | low | accept | The steps, the signature check of `SHA256SUMS` included, stay in the body of every Renovate update pull request (`renovate.json5`, unchanged), and that pull request is never automerged |
| T-261219-gtk-SC | Tampering | npm, pip and cargo installs | low | accept | The plan installs nothing and adds no dependency |
</threat_model>

<verification>
- New skill: tracked single SKILL.md, plain one-line description, both command blocks of Reviews byte for byte, model
  rule with its reason, citations of ADR-0030, ADR-0044, ADR-0004, ADR-0029, `writing-for-readers` and the page's
  setup; admitted in `.gitignore`, the claude-tracking allow-list and its test, ADR-0043 and AIDEV-02; listed in the
  generated table.
- `upstream-contribution`: a Local CodeRabbit review section with the command block byte for byte and every step of
  the run and the record; no pointer at the page for the review steps.
- `orchestrate-gsd`: the review-lane timeout and `/gsd-review` in its description.
- Page: both headings and every paragraph for people byte for byte, except the named sentences; how the reviews start
  and what to expect, in plain words; no skill in a link form; nothing outside the two sections changed.
- ADR-0004 and ADR-0043 amended with dated notes; no stale pointer outside planning history and upstream records.
- Gates on the final commit: `mise x -- ./gradlew checkAdrs spotlessCheck checkToolingInventory
  :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` ends `BUILD SUCCESSFUL` with an
  empty ADR report, `mise x -- bash scripts/test-doctor.sh` passes, and `mise x -- scripts/lint.sh` exits 0.
</verification>

<success_criteria>
- Every agent procedure of the two sections reaches the agent through the description of a skill, in one form.
- A person reading the two sections learns what each review is, how it starts, what to expect, what to install and sign
  in to, and what leaves the machine, without meeting an agent's command.
- Every rule keeps one owner, every pointer names the current home of its text, and no link cycle forms.
- Every gate above passes on the final commit.
</success_criteria>

<output>
Create `.planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review/261219-gtk-SUMMARY.md`
with the sections `## Sorting of the two sections`, `## Decisions for the author`, `## ADR-0029 review`,
`## Notes for the orchestrator` and `## Verification`.
</output>
