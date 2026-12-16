---
phase: quick-261216-anp
plan: 01
subsystem: docs
tags: [adr, adr-0029, gsd, knowledge-reconciliation]
requires: []
provides:
  - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md
  - ADR-0004 with one purpose, the pinned GSD configuration
affects: [reconcile-knowledge skill todo, docs/tooling.md todo, scripts/doctor.sh]
actuals:
  tokens: 9500
  tasks: 3
  commits: 3
plan_head_before: 4cfa74a83a0752f078d637a60b10ce1e176dfaab
plan_head_after: 83e399f87bb64571a1143ee9f9940f602d0e54dc
tech-stack:
  added: []
  patterns: [record split by purpose, reason citation from a record]
key-files:
  created:
    - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md
  modified:
    - docs/adr/0004-gsd-configuration.md
    - .planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md
key-decisions:
  - "ADR-0032 holds the knowledge-reconciliation decision once, in template form, without the routing rule or the skill steps"
  - "ADR-0004 keeps its other decisions, because each records the reason of keys of .planning/config.json"
  - "The Codex decision of ADR-0004 cites docs/tooling.md, section Reviews, for the CLI setup"
requirements-completed: []
coverage: []
duration: 25min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-anp Plan 01: Make ADR-0004 follow ADR-0029 Summary

**The knowledge-reconciliation decision moved out of ADR-0004 into the new ADR-0032, and ADR-0004 keeps only the pinned
GSD configuration, with the Codex setup left to `docs/tooling.md`.**

## Performance

- **Duration:** about 25 min
- **Tasks:** 3
- **Files modified:** 3 (one created, two changed, the todo renamed)

## Accomplishments

- ADR-0032 states the reconciliation decision once, in its current form, following `docs/templates/adr.md`.
- ADR-0004 lost options 34-39, the decision section, three consequences and one revisit bullet. Its date is
  2026-12-16 and an update note links ADR-0032.
- The Codex decision of ADR-0004 keeps the decision, the egress approval and the residual risk, and cites the Setup
  paragraph of `docs/tooling.md` for the CLI setup.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: move the decision into ADR-0032** - `cf89346e` (docs)
2. **Task 2: leave the Codex CLI setup to docs/tooling.md** - `4267594e` (docs)
3. **Task 3: close the todo with its outcome** - `83e399f8` (docs)

## Files Created/Modified

- `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` - the moved decision.
- `docs/adr/0004-gsd-configuration.md` - the removals, the update note, the Codex edits.
- `.planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md` - the closed todo with `## Outcome`.

## Where each moved part of ADR-0004 went

| Part of ADR-0004 (HEAD 39501581)    | Place in ADR-0032                       | How                                                                                                                                                                                                                                     |
| ----------------------------------- | --------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Options 34-39 (lines 97-105)        | Considered Options                      | Word for word, without their numbers, after the new first bullet naming the chosen option                                                                                                                                               |
| What (lines 474-481)                | Decision Outcome, "What runs, and when" | Word for word up to "can change between releases.", with two glosses (the capability, `ship:pre`). The last sentence (the skill's steps) is replaced by "The skill owns the procedure, the author's approval of every change included." |
| Why (lines 483-486)                 | Context and Problem Statement           | Lines 483-484 word for word. Routing sentences (485-486) dropped: the owner is `.claude/skills/reconcile-knowledge/SKILL.md`, section 5 (lines 65-81), named in the Context                                                             |
| Install model (lines 488-491)       | "How a checkout installs it"            | Word for word                                                                                                                                                                                                                           |
| Spike of 2026-12-10 (lines 493-513) | More Information, "Spike of 2026-12-10" | Word for word                                                                                                                                                                                                                           |
| Controls 1-4 (lines 517-525)        | Confirmation                            | Word for word, with the lead-in "Four controls keep the step in place:"                                                                                                                                                                 |
| Control 5 (lines 526-528)           | "What runs, and when", second paragraph | Word for word, as prose                                                                                                                                                                                                                 |
| Record (lines 530-531)              | "The record of each run"                | First and third sentences word for word. The second (the start point of the next run) is dropped: the skill's section Log format (lines 114-118) owns it                                                                                |
| Three consequences (lines 558-561)  | Consequences                            | Word for word with the prefix "Bad, because ", plus one new Good bullet                                                                                                                                                                 |
| Revisit bullet (lines 604-606)      | More Information, "When to revisit"     | Word for word as one paragraph starting "Revisit when"                                                                                                                                                                                  |

## Codex change (Task 2)

- Sandbox bullet: the clause "so `~/.codex/config.toml` must not set a wider `sandbox_mode`" became "; the setup in
  `docs/tooling.md`, section "Reviews", keeps it read-only." The following sentence on what the sandbox stops is kept.
- Host-tool bullet: now "The Codex CLI is a host tool, like Claude Code (option 30). `docs/tooling.md`, section
  "Reviews", has the setup and the second-opinion command." The Homebrew cask, `codex login`, the no-mise and never-in-CI
  facts and the doctor sentence went.
- Owner evidence: `docs/tooling.md`, section Reviews, paragraph Setup, lines 683-689, states the install, the sign-in,
  that mise does not pin the CLI and CI never runs it, that doctor checks it, and that `sandbox_mode` stays unset or
  `read-only`. Option 30 of ADR-0004 keeps the reason the CLI is not in mise.
- The update note under More Information names this change (ADR-0029, rule 2).

## Citations of ADR-0004 for the moved rule (Task 3, step 1)

Nothing in these files was edited.

**Ordinary artifacts, to be repointed to ADR-0032 by a later task:**

| File and line                                    | Cites ADR-0004 for                      | Owning todo                                                                                |
| ------------------------------------------------ | --------------------------------------- | ------------------------------------------------------------------------------------------ |
| `.claude/skills/reconcile-knowledge/SKILL.md:10` | the decision of the reconciliation      | `.planning/todos/pending/2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md` |
| `.claude/skills/reconcile-knowledge/SKILL.md:19` | `features.global_learnings` staying off | the same todo                                                                              |
| `docs/tooling.md:781`                            | the reconciliation before each ship     | `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`               |
| `scripts/doctor.sh:514`                          | the `gsd-capabilities` step comment     | **No pending todo covers it. Flag for the orchestrator.**                                  |

**Records, whose reason citations stay and resolve through the update note:**

- `docs/adr/0014-claude-code-skills-and-mcp-servers.md:173` (`reconcile-knowledge`, "the knowledge reconciliation of
  ADR-0004").
- `.planning/todos/completed/2026-12-10-extract-the-learnings-of-phases-1-2-and-3-before-planning-ph.md` lines 13 and 21.
- `.planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md:95` (line references to
  ADR-0004:483-486).
- Line references to the moved text in the pending todos: the skill's (lines 20, 23, 32, 37-40), `docs/tooling.md`'s
  (lines 19, 52 and 56), the hand-written `.claude/CLAUDE.md`'s (line 16) and ADR-0014's (lines 51-55, whose fix names
  ADR-0004 as the owner of the frequency rule; per the planning decision that owner is now the skill, so that pointer is
  outdated).

The grep found no further hit that cites ADR-0004 for the moved rule. `.claude/CLAUDE.md` has none. The other hits cite
decisions that stay (gates, `agent_skills`, whole-file pin, Codex reviewer).

## ADR-0029 review question

1. One purpose. ADR-0032 records how knowledge is reconciled before a phase ships and changes when that delivery
   changes: yes. ADR-0004 records how `.planning/config.json` is pinned and the reason of each non-obvious key, and
   changes when the file or its pin changes: yes. Each remaining decision records the reason of keys of that file. The
   `.claude/settings.json` Bash cap and the root `AGENTS.md` exist only because `review.default_reviewers` names codex.
2. One owner per rule. ADR-0032 copies no routing rule and no step list of the skill: yes. The decisions it keeps with
   their reasons (memory edits after the merge, unchanged configuration and graduation, advisory step) are decisions, not
   copies. Earlier "no" answers that predate this task, each left unfixed:
   - `docs/tooling.md` copying the install model, the doctor step or the residual risk:
     `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`.
   - the skill restating decisions of ADR-0032 (graduation, memory edits after the merge, the unset learnings key):
     `.planning/todos/pending/2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md`.
3. Links out. Both are records, so their links out are reason citations. No ordinary artifact gained a link back, and the
   `link-cycles` step reports no cycle: yes. ADR-0032 names ADR-0004 as plain text, so the two records form no cycle.

No answer was a finding caused by this change.

Writing check (`writing-for-readers`) on the sentences added to ADR-0032, read as a contributor who uses GSD but has not
seen the decision: the Context opens with the memory problem and the author decision; the capability and `ship:pre` are
glossed where they first appear; the chosen option sits in the first bullet; the new sentences add no analysis or
history of the work. All seven questions answered yes on the draft. The author alone confirms that the text is clear.

## Decisions Made

None beyond the planning decisions (the further split of the Codex reviewer and the gate commands was not taken, since
each remaining decision records the reason of keys of `.planning/config.json`).

## Deviations from Plan

None - plan executed exactly as written.

## `checkAdrs` report in this worktree

```text
docs/adr: ADR-0030 is missing; numbering runs from 0001 without gaps
docs/adr: ADR-0031 is missing; numbering runs from 0001 without gaps
```

Those two lines are expected: item 261216-ano creates ADR-0030 and ADR-0031. The merged batch passes `checkAdrs` only
when both exist, which the orchestrator checks after the merge.

## Verification

- `npx --yes prettier@3.10.2 --check docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md docs/adr/0004-gsd-configuration.md`
  - all files use Prettier code style, on the content of `cf89346e` and `4267594e`.
- `npx --yes prettier@3.10.2 --check .planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md` - passes, on
  `83e399f8`.
- `mise x -- scripts/lint.sh` - 14 steps passed, 0 failed, on `83e399f8`.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` -
  BUILD SUCCESSFUL, on `83e399f8`.
- `mise x -- ./gradlew checkAdrs --console=plain` - fails only with the two sibling gap lines above, on `83e399f8`.
- `git diff --quiet 4cfa74a8 -- docs/tooling.md .claude scripts docs/adr/0014-claude-code-skills-and-mcp-servers.md` -
  no difference. `git diff --name-status 4cfa74a8..HEAD` lists the todo rename, ADR-0004 and ADR-0032 only.
- No Kotlin, Gradle or `.planning/config.json` change, so no Qodana run and no `checkGsdConfigPolicy`.

## Known Stubs

None.

## Self-Check: PASSED

- `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` exists.
- `.planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md` exists and the pending copy is gone.
- Commits `cf89346e`, `4267594e` and `83e399f8` are ancestors of HEAD.
