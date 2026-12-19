---
phase: quick-261219-gtl
plan: 01
subsystem: documentation
tags: [skills, docs, renovate, gsd, adr-0048]
requires: []
provides:
  - "project skill update-dependencies with the manual Renovate merge, mise lock file maintenance, GSD pin and vendored skill procedures"
  - "docs/tooling.md GSD updates, Knowledge reconciliation, Claude Code skills and Notes without agent procedures"
affects: [docs/tooling.md, renovate.json5, orchestrate-gsd, verify-touched-modules]
commits: 3
plan_head_before: 21b2e7d6f303cc32981fd59261b00eae0805c308
plan_head_after: f05a5cdc1da1eff1ab72106bc46a3cfa6110098d
key-files:
  created: [.claude/skills/update-dependencies/SKILL.md]
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/REQUIREMENTS.md
    - .claude/CLAUDE.md
    - docs/tooling.md
    - renovate.json5
    - scripts/governance/check-pr.sh
    - config/agent-skills/kotlin-backend-agent-skills.properties
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/skills/verify-touched-modules/SKILL.md
key-decisions:
  - "One new project skill update-dependencies for the four procedures no skill covered (D-02)"
  - "The wrapper re-run joins orchestrate-gsd CI failures; the Renovate dry run joins verify-touched-modules section 2"
status: complete
---

# Phase quick-261219-gtl Plan 01: Agent procedures of the tooling page moved into skills Summary

**The Renovate merge, mise lock file check, GSD release adoption and vendored re-pin procedures now live in the new
`update-dependencies` skill, the wrapper re-run and the Renovate dry run in two existing skills, and `docs/tooling.md`
keeps one plain-words start line for each.**

## Performance

- **Tasks:** 3 (the SUMMARY is written but, as the dispatch says, not committed by the executor)
- **Files modified:** 16 (15 modified or created by the commits, plus this SUMMARY)

## Accomplishments

- `update-dependencies` created, admitted in `.gitignore`, the `claude-tracking` allow-list, `scripts/test-doctor.sh`,
  ADR-0043 (with update note) and AIDEV-02; its row came from one plain `generate-claude-md` run.
- The four sections of `docs/tooling.md` hold no numbered agent procedure any more.
- Every reference to the moved text names its new owner.

## Task Commits

1. **Task 1: update-dependencies with the manual Renovate merge and its admission** - `4405c9b4` (docs)
2. **Task 2: GSD, lock file and vendored steps moved, references repointed** - `8da229c1` (docs)
3. **Task 3: wrapper re-run and Renovate dry run moved, reconciliation start line** - `f05a5cdc` (docs)

## Classification

D-01 as executed. "Stays" rows were unchanged except where listed.

GSD updates:

| Paragraph | Disposition as executed |
|---|---|
| Pin, doctor `gsd` step | Stayed |
| Renovate is the signal | Stayed; the last clause now reads "its body says how to start the review" |
| `governance-approved` label | Stayed |
| Seven numbered steps | Moved to the skill section "The GSD pin"; one start line left |
| After merging, doctor fails | Stayed |
| No vulnerability alert reaches the pin | Stayed |

Knowledge reconciliation: every paragraph stayed except "The procedure.", which became the start line "How it starts."
(runs at `ship:pre`, ask Claude Code to reconcile knowledge, approve one table).

Claude Code skills: How skills are installed, Vendored skills (all bullets but Updates), Review criteria and Survey
stayed. Vendored skills, Updates kept its first sentence and gained one start line; the DCB pointer, four steps and
cadence moved to the skill. The Kotlin backend skills intro says "how an update starts".

Notes: the lock file maintenance check moved (cooldown facts and the Gradle switch-off stayed); the Docker digest bullet
lost its last sentence; the two sentences on merging a Renovate pull request by hand moved; the local dry run moved
(validator and engine facts and the hosted-run sentence stayed); the wrapper re-run sentence moved.

Deviations from the plan, all from the earlier item 261219-gtk or from the tree:

- ADR-0043 already had `date: "2026-12-19"` and the seven-skill list of 261219-gtk. I changed the list to eight, added
  the bullet, the Considered Options mention and a second update note; the date needed no change.
- The AIDEV-02 line, `.gitignore` comment, doctor comment and message already listed `independent-reviews`; I added
  `update-dependencies` after it.
- Line numbers differed: ADR-0004 now has its four citations at lines 416, 553, 559 and 567-568.
- The `reconcile-knowledge` start paragraph already pointed at the skill; I only rewrote it as the start line.
- The planned SUMMARY commit is not made, because the dispatch forbids committing docs artifacts.

Deviation rules: no Rule 1-3 fixes were needed. Total deviations: 0 auto-fixed.

## Decisions for the author

- D-02 admission: one new project skill, `update-dependencies`, on the authority of item 261219-gtl of batch
  261219-gtj. ADR-0043 records it with the reason (no skill covered these updates; `orchestrate-gsd` would get a second
  reason to change).
- D-04a: the rebase check was confirmed read-only on Renovate pull requests 208, 207 and 201: the body carries the line
  `- [ ] <!-- rebase-check -->If you want to rebase/retry this PR, check this box`. The skill tells the agent to flip
  `[ ]` to `[x]` on that line with `gh pr edit --body-file`, to record the head commit first, to wait (bounded) for the
  head to change and never to merge on the checks of the old head.
- D-04b: Renovate's documentation (docs.renovatebot.com, Updating and rebasing branches) confirms that a commit of your
  own stops Renovate's updates and that a manual rebase regenerates its commit. The skill therefore puts any rebase
  before the install step and updates the branch with `gh pr update-branch <N>` afterwards. The page speaks of the
  rebase label for the regeneration of a modified branch and of the checkbox for the manual request in general; I wrote
  "a later rebase request", which covers both.
- D-04c: step 7 of the GSD pin finds the ADR passages with `git grep -n -i 'GSD update' -- docs/adr`.
- Start lines (all plain words, no code span of a skill name):
  - GSD pin: "To adopt a GSD update, ask Claude Code to adopt the update of that pull request. The update-dependencies
    skill holds the steps: ..."
  - Vendored: "To update the vendored skills, ask Claude Code to do it: the update-dependencies skill holds the steps and
    the cadence of both sources, and you approve the new commit in the pull request."
  - Manual Renovate merge: "name it and ask Claude Code to merge it: the update-dependencies skill holds the steps,
    which let Renovate rebase the branch first."
  - Lock file maintenance: "Claude Code checks `mise.lock` before it merges that pull request, as the
    update-dependencies skill says."
  - Renovate dry run: "Claude Code proves a Renovate change with local dry runs, as the verify-touched-modules skill
    says."
  - Wrapper validation: "Claude Code handles a failed validation run on `main` as the orchestrate-gsd skill says."
  - Reconciliation: "It runs by itself at `ship:pre` of `/gsd-ship`. To run it at another time, ask Claude Code to
    reconcile knowledge. ..."
- The cadence of the DCB skill stays in its README; the skill cites it and spells out the Kotlin backend cadence only.

## ADR-0029 review

Questions: one reason to change, one owner per rule, no cycle. All answers yes.

- `update-dependencies`: yes; it changes only when a dependency update procedure changes, and it cites `orchestrate-gsd`,
  `verify-touched-modules`, `docs/tooling.md` and the pin file instead of restating them.
- `docs/tooling.md`: yes; reference and person steps remain, and the skill names appear only in plain words.
- `orchestrate-gsd`: yes; one CI-failure bullet, the same reason to change as its neighbours.
- `verify-touched-modules`: yes; one bullet for a file type, like the bullets around it.
- ADR-0043: yes; it records the admission and nothing else.
- ADR-0004, ADR-0014, ADR-0032: yes; citation-only edits, no date change.
- `renovate.json5`, `check-pr.sh`, the pin file: yes; comments and PR notes point at the owner; no key, value or code
  line changed.
- `.gitignore`, `scripts/doctor.sh`, `scripts/test-doctor.sh`, AIDEV-02: yes; each lists the skill once, as ADR-0043
  asks.
- Link graph: `link-cycles` reports no cycle (the skill cites the page; the page does not link back).

## Notes for the orchestrator

- The pull request touches governed paths (`renovate.json5`, `scripts/doctor.sh`, `scripts/governance/check-pr.sh`) and
  needs `governance-approved`.
- Out of this item (D-09): the agent procedures in MCP servers, the "Adding a project skill" paragraph of Tracked Claude
  Code files, Upstream test suites, the `prBodyNotes` of the other Renovate rules (CodeRabbit CLI, MCP server), the
  Updates paragraph of Upstream pull request review, and the Update section of the DCB skill README.
- Sibling files shared with 261219-gtk, -gtm, -gto and -gtp: `docs/tooling.md`, ADR-0043, `.gitignore`,
  `scripts/doctor.sh`, `scripts/test-doctor.sh`, `.planning/REQUIREMENTS.md`, `.claude/CLAUDE.md` (generated row) and
  both existing skills; later siblings must keep the eight-skill list and re-run `generate-claude-md`.
- This SUMMARY is untracked in the worktree: commit it from the orchestrator.

## Verification

All commands ran on the final commit `f05a5cdc`.

- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed, 0 skipped. The `renovate` step printed the known RE2
  warning with a stack trace and exited 0, config validated.
- `mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL.
- `bash scripts/test-doctor.sh`: 478 passed, 0 failed.
- `bash scripts/governance/test-check-pr.sh`: 176 passed, 0 failed (also run on `8da229c1`, the commit that touched
  `scripts/governance/check-pr.sh`; the diff guard confirmed only comment lines changed).
- Qodana: not required; no Kotlin or Gradle file changed.
