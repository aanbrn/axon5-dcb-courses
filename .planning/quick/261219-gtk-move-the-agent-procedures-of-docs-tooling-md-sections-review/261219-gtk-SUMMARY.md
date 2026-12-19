---
phase: quick-261219-gtk
plan: 01
subsystem: docs
tags: [skills, documentation, reviews, codex, coderabbit, adr-0048]
requires: []
provides:
  - the project skill independent-reviews (fresh-agent fact pass, Codex second opinion, reader-pass commands, model of the fresh agent)
  - the section Local CodeRabbit review of upstream-contribution
  - the review-lane timeout of /gsd-review in orchestrate-gsd
  - the sections Reviews and Upstream pull request review of docs/tooling.md reduced to what a person needs
affects: [261219-gtn, 261219-gtl, 261219-gtp]
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
plan_head_before: 6e7463c90f3dd4a83d13b9dc1352d55ceb3e4790
plan_head_after: 83c03a72fb1eacc4b7e5796a07c7ffef99df4a13
key-files:
  created:
    - .claude/skills/independent-reviews/SKILL.md
  modified:
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - docs/tooling.md
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - docs/adr/0004-gsd-configuration.md
    - .planning/REQUIREMENTS.md
    - .claude/CLAUDE.md
key-decisions:
  - "independent-reviews is a new project skill (admitted by ADR-0043 on 2026-12-19); the author confirms or reverses it"
  - "the by-hand steps of Updates left the page without a skill copy, because the Renovate pull request body lists them"
requirements-completed: [AIDEV-02]
duration: 40 min
completed: 2026-12-19
status: complete
---

# Phase quick-261219-gtk Plan 01: Move the agent procedures of the Reviews and Upstream pull request review sections Summary

**The fresh-agent and Codex review commands live in a new project skill `independent-reviews`, the local CodeRabbit run in `upstream-contribution` and the review-lane timeout in `orchestrate-gsd`, while both page sections keep only what a person needs.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3
- **Files modified:** 11 (one created)

## Accomplishments

- `independent-reviews` holds the model of the fresh agent with its reason, the fact pass, the Codex second opinion
  and the reader-pass commands. Both command blocks of the page moved byte for byte, and the brief and triage of the
  reader pass stay in `writing-for-readers`, which the skill cites.
- `upstream-contribution` has a section Local CodeRabbit review with the command block byte for byte, the version
  check around each run, the options, the hourly limit, the mode line and the findings bullet.
- `orchestrate-gsd` has a section Cross-AI plan review with the 1800000 ms timeout, and its description names
  `/gsd-review`.
- `docs/tooling.md` keeps both headings. Reviews gains the paragraph "How these reviews start and what to expect" and
  Upstream pull request review gains "How it runs and what to expect"; both name a skill in plain words only.
- The skill is admitted in `.gitignore`, the claude-tracking allow-list of `scripts/doctor.sh` and its test in
  `scripts/test-doctor.sh`, ADR-0043 and AIDEV-02, and the generated table of `.claude/CLAUDE.md` lists it.
  ADR-0004 repoints its Codex CLI bullet with a dated note.

## Task Commits

1. **Task 1 (tracer): independent-reviews, admission, trimmed Reviews section** - `14abc40e` (feat)
2. **Task 2: CodeRabbit run, review-lane timeout, trimmed page, ADR-0004 pointer** - `702d3d13` (docs)
3. **Task 3 fix: cite ADR-0030 in the two skills instead of restating its rules** - `83c03a72` (fix, from the ADR-0029 review)

The SUMMARY is not committed here; the orchestrator commits it with the PLAN.

## Files Created/Modified

- `.claude/skills/independent-reviews/SKILL.md` - the new skill (created)
- `.claude/skills/upstream-contribution/SKILL.md` - Local CodeRabbit review section, two pointers repointed
- `.claude/skills/orchestrate-gsd/SKILL.md` - Cross-AI plan review section, description
- `docs/tooling.md` - the two sections
- `.gitignore`, `scripts/doctor.sh` (governed path), `scripts/test-doctor.sh` - admission
- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md`, `docs/adr/0004-gsd-configuration.md`,
  `.planning/REQUIREMENTS.md` - records
- `.claude/CLAUDE.md` - regenerated Project Skills table (plain run of the pinned generator, one row added and one
  description changed)

## Sorting of the two sections

Section "Reviews":

| Paragraph | Kind of text | Owner of its rules | Destination |
|---|---|---|---|
| Intro sentence | explanation for people | the page | stays, unchanged |
| Bullets Phase plans, Quick tasks | how to start, what to expect | ADR-0004, GSD | stay, unchanged |
| Bullet Texts that GSD does not review | overview | ADR-0030, ADR-0044 | stays, rewritten in plain words with the ADR-0044 link; names no skill, says nothing "below" |
| Bullet on the ADR-0029 questions | pointer | ADR-0029 | stays, unchanged |
| (new) How these reviews start and what to expect | how to start, what to expect | ADR-0030, ADR-0044 | added; the plain words "skill for independent reviews" |
| Why Codex | pointer | ADR-0004 | stays, unchanged |
| Which Claude model | decision of 2026-12-14 with its reason and the dispatch instruction | the page before; now the skill | moved to `independent-reviews` (section The reviewers) |
| Setup | how-to for a person | the page; pins in ADR-0004 | stays, unchanged |
| Running /gsd-review in Claude Code | reference plus one instruction for the session | limits: page and ADR-0004; timeout: ADR-0004 | label changed to "What to expect from `/gsd-review`", limits kept, the Bash timeout instruction moved to `orchestrate-gsd` |
| AGENTS.md | pointer | ADR-0004 | stays, unchanged |
| The second opinion | agent procedure | ADR-0030, ADR-0044, ADR-0004 | moved whole to `independent-reviews` (command block byte for byte) |
| The reader pass | agent procedure | brief: `writing-for-readers`; clarity: ADR-0044 | commands moved to `independent-reviews` (byte for byte); the brief stays where it was |
| What leaves the machine | explanation for people | ADR-0004 | stays, unchanged |

Section "Upstream pull request review":

| Paragraph | Kind of text | Owner of its rules | Destination |
|---|---|---|---|
| Intro | explanation and reference | ADR-0030, the page | stays, unchanged |
| Plan and limits | reference | the page | stays, unchanged |
| Install | how-to for a person | ADR-0030, the page | stays; one clause changed (every CLI command on this page runs through the `MISE_ENV=upstream mise x --` prefix) |
| Login | how-to for a person | the page | stays, unchanged |
| Review (block, version check, options, limit) | agent procedure | ADR-0030 | moved to `upstream-contribution`; the data sentence with the privacy and terms links stays in the new paragraph |
| Record | agent procedure | ADR-0030, `docs/templates/upstream-record.md` | moved to `upstream-contribution`, citing the template |
| Updates | reference plus by-hand steps | body of the CodeRabbit rule in `renovate.json5` | first sentence stays, the copied steps are gone |
| (new) How it runs and what to expect | how to start, what to expect | ADR-0030 | added; the plain words "skill for upstream contributions" |
| Scope paragraph | reference | ADR-0030 | stays, unchanged |

The planner's sorting held as executed, with one addition that the plan did not list: the data sentence of the Review
paragraph (privacy and terms links) was kept for people in the new paragraph, as the plan said.

## Decisions for the author

- **D-01 (choice the author may reverse): new skill `independent-reviews`.** No admitted skill covers the reviews of
  decision documents and patches together. ADR-0043 records the admission as a decision of 2026-12-19. Confirm or
  reverse it.
- **D-02:** `writing-for-readers` unchanged. Done.
- **D-03:** the CodeRabbit run is in a new section of `upstream-contribution`; its description is unchanged. Done.
- **D-04:** the timeout instruction is in `orchestrate-gsd`, whose description now names `/gsd-review`. Done.
- **D-05:** the model rule of the fresh agent (Opus by default, Fable on request) is in `independent-reviews` with its
  reason; the page names no model of the fresh agent. Done.
- **D-06 (choice the author may reverse): the by-hand steps of Updates are gone** from the page, with no skill copy.
  Every Renovate pull request for the CodeRabbit CLI lists them in its body. `renovate.json5` and
  `mise.upstream.toml` are untouched.
- **D-07:** both headings and every paragraph for people stay except the named sentences. Checked by the byte-for-byte
  gates.
- **D-08:** the page names a skill in plain words only ("skill for independent reviews", "skill for upstream
  contributions"). Checked by a grep gate.
- **D-09:** only `upstream-contribution` (two lines) and the Codex CLI bullet of ADR-0004 pointed at moved text, and both
  were repointed. The sweep found no other stale pointer.
- **D-10:** the pending todo "Move agent procedures from the docs into skills" stays pending.

Two small points the plan left open:

- The count in ADR-0043 ("AIDEV-02 names the ... skills below") counts skills, not bullets (it said six for six skills
  in four bullets), so it is now seven.
- The commit trailer is `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, as the project rules of this run
  say, not the Opus trailer the plan text names.

## ADR-0029 review

Purposes and answers (1 one reason to change, 2 each rule written only at its owner, 3 links point to owners and none
back). No verdict on whether any text is clear (ADR-0044).

| Artifact | Purpose | 1 | 2 | 3 |
|---|---|---|---|---|
| `independent-reviews` skill | How the author's agent runs the fresh-agent, Codex and reader-pass reviews | yes | yes after the fix of `83c03a72`; the first version restated the fresh-agent bullet of ADR-0030 and the second-opinion rules now cite ADR-0030 and ADR-0044 | yes: links `writing-for-readers` and `docs/tooling.md` only; neither links back |
| Local CodeRabbit review section | How an agent runs and records the local CodeRabbit review | yes | yes after the fix of `83c03a72`; the update ban and the record fields now stay with ADR-0030 and the template | yes: links `docs/tooling.md`, the template, ADR-0030 |
| Cross-AI plan review section | The Bash timeout of the review lane | yes | yes: the cap is ADR-0004's, cited | yes |
| Edited parts of `upstream-contribution`, `orchestrate-gsd` | Pointers to the new homes | yes | yes | yes: `upstream-contribution` links `independent-reviews`, which does not link back (`link-cycles`: no cycle) |
| Reviews and Upstream pull request review sections | What a person needs about the reviews | yes | yes: rules cited to ADR-0030, ADR-0044, ADR-0004 | yes: no skill in a link form |
| ADR-0004 and ADR-0043 edits | Dated notes and the admission | yes | yes | yes: records, no outgoing links |
| `.gitignore` block, claude-tracking edit and test | Admit the skill by name | yes | yes | yes |
| AIDEV-02 line, generated table | List of interim skills; copies of descriptions | yes | yes: the table is generated from the descriptions | yes |

Search for copies of the moved rules, `git grep -n -e 'Fable' -e 'coderabbit.baseBranch' -e 'Review limit reached' -e
'reader-prompt-codex'` outside `.planning/` and `docs/upstream/`: the hits are only the new owners (`independent-reviews`,
`upstream-contribution`) and `config/json-schemas/claude-code-settings.json`, which names the Fable model for another
reason.

Findings outside this item, with a one-line proposal and the owner:

1. The model and effort of Codex (`gpt-6.2-sol`, `model_reasoning_effort=high`) are written in the two Codex commands
   of `independent-reviews`, in ADR-0004 and in `.planning/config.json`. The commands were moved byte for byte as the
   plan says. Proposal: a later item lets the skill name the keys and tell the agent to read the values from the
   configuration. Owner: ADR-0004.
2. The never-update rule of the CodeRabbit CLI stays in ADR-0030 and in the Install paragraph of the page (the plan
   keeps that paragraph byte for byte). Proposal: the page keeps the sign-in and install steps and cites ADR-0030 for
   the rule. Owner: ADR-0030.
3. ADR-0043 and AIDEV-02 each list the interim skills by name (this was so before). Proposal: AIDEV-02 names the group
   and cites ADR-0043 for the list. Owner: ADR-0043.

## Notes for the orchestrator

- STATE.md: add the quick-task row for 261219-gtk (move the agent procedures of the Reviews and Upstream pull request
  review sections into skills) with the head `83c03a72`; this summary does not touch STATE.md.
- `scripts/doctor.sh` is a governed path (ADR-0015, ADR-0003): the merge prompt asks the author once, and the pull
  request needs the `governance-approved` label.
- The author reads `.claude/skills/independent-reviews/SKILL.md`, the new section of `upstream-contribution` and the
  two edited sections of `docs/tooling.md` with the review questions of ADR-0029 and confirms that they are clear
  (ADR-0043, Confirmation; ADR-0044), and confirms or reverses the admission of `independent-reviews` and the dropped
  update steps.
- The pending todo "Move agent procedures from the docs into skills" stays pending until every item of batch
  261219-gtj has landed.
- For item 261219-gtn: the steps of the fresh-agent and Codex reviews now live in `independent-reviews` and the
  CodeRabbit run in `upstream-contribution`, both citing ADR-0030 part Reviews.
- For items 261219-gtl and 261219-gtp: this item changed the same admission files (`.gitignore`, the claude-tracking
  allow-list of `scripts/doctor.sh`, its test, ADR-0043, AIDEV-02) and the Project Skills table of
  `.claude/CLAUDE.md`. A sibling that admits a skill will meet the list of seven names and must regenerate the table.
- The auto-memory "Fresh-agent reviews on Opus" is now owned by `independent-reviews`, for the next knowledge
  reconciliation.
- Findings outside the item: the three of the ADR-0029 review above.

## Verification

Commit ids: C1 = `14abc40e`, C2 = `702d3d13`, C3 = `83c03a72` (final).

- Task 1 verify lines (tracked files, four-line front matter, both command blocks byte for byte, key phrases, no moved
  text left in Reviews, no skill in a link form, plain words, byte-for-byte paragraphs, rest of the page, admission
  greps): all PASS on C1; re-run after C3: all PASS.
- `DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh --ci`: `ok  claude-tracking: only project-owned files are tracked under .claude (69 files)` on C1.
- `mise x -- bash scripts/test-doctor.sh`: `478 passed, 0 failed` on C1 and on C3.
- Task 2 verify lines (CodeRabbit block byte for byte, key phrases, pointers, trimmed section, byte-for-byte paragraphs,
  Updates sentence, rest of the page, review-lane limits, orchestrate-gsd, ADR-0004): all PASS on C2; re-run after C3:
  all PASS.
- `mise x -- scripts/lint.sh claude-md link-cycles`: `claude-md: 7 sections equal what generate-claude-md writes (GSD 1.24.0)` and
  `link-cycles: 117 dependencies from 209 links between 83 artifacts, no cycle` on C1; passed on C2.
- `mise x -- ./gradlew checkAdrs spotlessCheck checkToolingInventory --console=plain`: `BUILD SUCCESSFUL` on C1 and C2.
- `git grep` for stale pointers outside `.planning` and `docs/upstream`: exit status 1 (no hit) on C3.
- `rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain`: `BUILD SUCCESSFUL`, report
  has 0 lines, on C3.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` on C3.
- `mise x -- scripts/lint.sh` on C3: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0
  (`shell-tests`: 70 passed, 0 failed). No Kotlin or Gradle file changed, so Qodana did not run.

## Self-Check: PASSED

- The created file `.claude/skills/independent-reviews/SKILL.md` exists, and the three commits `14abc40e`, `702d3d13`
  and `83c03a72` are ancestors of HEAD.
- `commits: 3` is measured with `git rev-list --count 6e7463c9..HEAD` from the base of the worktree.
