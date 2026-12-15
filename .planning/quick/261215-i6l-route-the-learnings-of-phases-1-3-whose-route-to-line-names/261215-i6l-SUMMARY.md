---
phase: quick-261215-i6l
plan: 01
subsystem: project-rules
tags: [learnings, claude-md, orchestrate-gsd, verify-touched-modules, upstream-contribution, spike-findings]

requires:
  - phase: 01-repository-build-ci-foundation
    provides: 01-LEARNINGS.md items routed to skills and CLAUDE.md
  - phase: 02-runtime-infrastructure-dcb-spikes
    provides: 02-LEARNINGS.md items routed to skills and CLAUDE.md
  - phase: 03-command-walking-skeleton
    provides: 03-LEARNINGS.md items routed to skills
provides:
  - 24 learnings of phases 1-3 written once at their owner skill or CLAUDE.md rule
  - the four author decisions of 2026-12-14 in the owners
  - routing table of all 29 headings for the orchestrator
affects: [orchestrate-gsd, verify-touched-modules, upstream-contribution, CLAUDE.md, spike-findings]

actuals:
  tokens: 9000
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns: ["one owner per rule (ADR-0029)", "generated Project Skills row follows the skill description (ADR-0028)"]

key-files:
  created: []
  modified:
    - .claude/CLAUDE.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/skills/verify-touched-modules/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md

key-decisions:
  - "Going past a refusing GSD guard is a deviation: stop and ask (CLAUDE.md, orchestrate-gsd Ground rule)"
  - "An external wait is the one exception of No half measures, allowed only as a todo with its condition"
  - "After approval the agent applies a change to GitHub or a third-party service; the author types only secret values"
  - "Line 90 of the spike reference corrected in place to checkNotNull or requireNotNull with a message"

requirements-completed: []

coverage:
  - id: D1
    description: "24 in-scope learnings written once at their owners, merged where the map merges them"
    verification:
      - kind: other
        ref: "Task 1, 2 and 3 verify blocks of 261215-i6l-PLAN.md (section presence, untouched-section hashes)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Four author decisions of 2026-12-14 hold in the owners"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh, 14 steps passed; Task 1 verify block"
        status: pass
    human_judgment: true
    rationale: "The wording of a rule for the author is confirmed by the author alone"

duration: 25min
completed: 2026-12-15
status: complete
plan_head_before: c1edc0e9e6a8ae3b8e12f9252c33f9bf3c4d8f29
plan_head_after: 86559b7f1c7763fc06b3bd3b6d9a80c4851b72ff
---

# Phase quick-261215-i6l Plan 01: Route the learnings of phases 1-3 to skills and CLAUDE.md Summary

**24 learnings of phases 1-3 written once at their owner (four skills, one spike reference and the hand-written rules of CLAUDE.md), with the four author decisions of 2026-12-14 applied and the Project Skills row regenerated**

## Performance

- **Duration:** about 25 min
- **Completed:** 2026-12-15
- **Tasks:** 3
- **Files modified:** 5 (plus this SUMMARY)

## Accomplishments

- `.claude/CLAUDE.md`: a refusing guard is a deviation, the external-wait exception of No half measures, the new Acceptance criteria rule and the zsh `status` note. No skill is named and no link is added in the hand-written part.
- `orchestrate-gsd`: MVP guard paragraph, three executor dispatch bullets, sections External waits, Changes to GitHub or a third-party service, CI failures and Code review dispositions, the UAT live-state bullet and the re-verification evidence bullet, each with a Reason line.
- `verify-touched-modules`: one compose verification bullet (section 2) and one private log bullet (section 4).
- `upstream-contribution`: search pacing with both limits, plain reproduction, throwaway-resource experiments and the published forum post check.
- Spike reference line 90 corrected in place.

## Task Commits

1. **Task 1: CLAUDE.md rules, spike-findings correction, new orchestrate-gsd description with regeneration** - `3031d93e` (docs)
2. **Task 2: fourteen orchestrate-gsd items into the skill body** - `2950d6db` (docs)
3. **Task 3: verify-touched-modules and upstream-contribution items** - `86559b7f` (docs)

**Plan metadata:** the orchestrator commits this SUMMARY.

## Routing table

| Source LEARNINGS.md file | Heading | Owner and section | Outcome |
| --- | --- | --- | --- |
| 01-LEARNINGS.md | Hook is not installed during phase execution | orchestrate-gsd, Executor dispatch context | added (dispatch bullet; `docs/tooling.md` owns the tool behaviour, see overlap below) |
| 01-LEARNINGS.md | Verify against the roadmap goal although the MVP guard would refuse | `.claude/CLAUDE.md` No deviation from GSD, and orchestrate-gsd Ground rule | sharpened (CLAUDE.md guard sentence) and added (Ground rule MVP guard paragraph) |
| 01-LEARNINGS.md | Governing a path has a friction cost that must be named in advance | `governance/governed-paths.txt` header | left for the orchestrator (`governance/governed-paths.txt`) |
| 01-LEARNINGS.md | Approval-gated outward actions | orchestrate-gsd, Changes to GitHub or a third-party service | added (new section; agent applies the approved change, author types only secrets) |
| 02-LEARNINGS.md | A name forbidden by a grep must not appear even in KDoc | `.claude/CLAUDE.md` Working Rules, Acceptance criteria | added (merged with Some acceptance greps were satisfiable only through naming choices) |
| 02-LEARNINGS.md | Kotlin strict jspecify nullability breaks `MessageStream.reduce` and `executeWithResult` inference | spike reference, Constraints | sharpened (line 90 corrected in place to `checkNotNull`/`requireNotNull`) |
| 02-LEARNINGS.md | Local port clashes and parallel worktrees need compose overrides | verify-touched-modules, section 2 | added (one compose bullet, merged with Docker Compose verification with a unique project name and teardown) |
| 02-LEARNINGS.md | Renovate custom-regex `matchStrings` anchored with `^` found no dependencies | `renovate.json5` comment above the image regex manager | left for the orchestrator (`renovate.json5`) |
| 02-LEARNINGS.md | Renovate's built-in docker-compose manager also picks up spike compose files | `renovate.json5` | left for the orchestrator (`renovate.json5`) |
| 02-LEARNINGS.md | GitHub code search allows 30 requests per minute | upstream-contribution, Before drafting | merged into existing rule (the Search first bullet; limits corrected, see below) |
| 02-LEARNINGS.md | Raw GitHub step logs show a step's command, not its name | orchestrate-gsd, CI failures | added (new section) |
| 02-LEARNINGS.md | `status` is read-only in zsh | `.claude/CLAUDE.md` Working Rules, Captured output | sharpened (existing rule extended) |
| 02-LEARNINGS.md | A verifier can rely on CI evidence when the local engine is down | orchestrate-gsd, Verification before the merge | added (one bullet, merged with Re-verification by byte identity) |
| 02-LEARNINGS.md | The MVP mode guard does not fit a non-story phase goal | `.planning/ROADMAP.md` Mode lines through `/gsd-phase` | left for the orchestrator (`.planning/ROADMAP.md`); its stop-and-ask decision is in the sharpened CLAUDE.md rule and the Ground rule paragraph |
| 02-LEARNINGS.md | Review finding IDs are reused across review rounds | orchestrate-gsd, Code review dispositions | added (new section) |
| 02-LEARNINGS.md | Docker Compose verification with a unique project name and teardown | verify-touched-modules, section 2 | added (merged with Local port clashes and parallel worktrees need compose overrides) |
| 02-LEARNINGS.md | Prove the mechanism in a plain reproduction | upstream-contribution, Verification | added (new bullet) |
| 02-LEARNINGS.md | Throwaway-resource measurement with a cleanup trap and a profile-name guard | upstream-contribution, Verification | added (new bullet) |
| 02-LEARNINGS.md | Verify a published forum post against its draft | upstream-contribution, After publication | added (new bullet) |
| 02-LEARNINGS.md | Same-SHA re-run as flake evidence | orchestrate-gsd, CI failures | added (second bullet of the new section) |
| 02-LEARNINGS.md | Treat every UAT gap as a failed item and verify its closure from the code | orchestrate-gsd, UAT in /gsd-verify-work | added (live-state bullet); the failed-item and override parts are merged into existing rule: gsd-verifier (overrides with accepted_by and accepted_at) and verify-work |
| 02-LEARNINGS.md | Diagnose each UAT issue to a root cause with artifacts and missing steps | orchestrate-gsd, External waits, and `.claude/CLAUDE.md` No half measures | added (the wait part, merged with Plans 02-28 and 02-29 were halted, then resumed); the gap fields are merged into existing rule: GSD verify-work's own gap format |
| 02-LEARNINGS.md | Some acceptance greps were satisfiable only through naming choices | `.claude/CLAUDE.md` Working Rules, Acceptance criteria | added (merged with A name forbidden by a grep must not appear even in KDoc) |
| 02-LEARNINGS.md | Plans 02-28 and 02-29 were halted, then resumed | orchestrate-gsd, External waits, and `.claude/CLAUDE.md` No half measures | added (new section) and sharpened (the exception sentence, author decision) |
| 03-LEARNINGS.md | Phase ADRs get fixed numbers and are written after the mechanisms exist | `.planning/ROADMAP.md` Cross-Cutting Conventions, DOC-03 row | left for the orchestrator (`.planning/ROADMAP.md`) |
| 03-LEARNINGS.md | Keep tool output out of the executor's context | verify-touched-modules, section 4 | added (one bullet, with the log part of Parallel executors share more than expected) |
| 03-LEARNINGS.md | Re-verification by byte identity | orchestrate-gsd, Verification before the merge | added (merged with A verifier can rely on CI evidence when the local engine is down) |
| 03-LEARNINGS.md | Parallel executors share more than expected | verify-touched-modules, section 4 (log names), and orchestrate-gsd, Executor dispatch context (plan ledger) | added (split between the two owners) |
| 03-LEARNINGS.md | Many UAT items could not be auto-passed | orchestrate-gsd, Executor dispatch context (coverage kinds) | added (prevention at dispatch; the UAT section already runs the tests behind them) |

Rows left for the orchestrator (five): Governing a path has a friction cost that must be named in advance
(`governance/governed-paths.txt`), Renovate custom-regex `matchStrings` anchored with `^` found no dependencies and
Renovate's built-in docker-compose manager also picks up spike compose files (`renovate.json5`), The MVP mode guard does
not fit a non-story phase goal and Phase ADRs get fixed numbers and are written after the mechanisms exist
(`.planning/ROADMAP.md`).

## Merges and splits

- Merged into one entry each: acceptance greps (rows 5 and 23), compose verification (rows 7 and 16), re-verification
  evidence (rows 13 and 27), private logs (Keep tool output out of the executor's context with the log part of Parallel
  executors share more than expected), external waits (rows 22 and 24).
- Split: Verify against the roadmap goal although the MVP guard would refuse between `.claude/CLAUDE.md` and the Ground
  rule; Parallel executors share more than expected between verify-touched-modules and orchestrate-gsd.
- Parts GSD itself already prescribes, so not repeated: failed items and overrides with who and when
  (gsd-verifier), and the gap fields root cause, artifacts and missing steps (verify-work).

## Corrections and overlaps

- **GitHub search limits corrected.** The learning says code search allows 30 requests a minute. GitHub's REST search
  allows 30 requests a minute for issue and pull request search, which plan 02-16 used, and 10 requests a minute for code
  search. The rule states both.
- **Items of 261215-i6i.** The two 01-LEARNINGS.md items routed to TESTING.md (`boundary_case <path> <governed|ungoverned>`
  against the real commented list, and Pin every recorded exclusion with an ungoverned boundary case) belong to
  261215-i6i and are not written here.
- **Overlap with 261215-i6k.** The item "lefthook auto-installs hooks on `run`" goes to `docs/tooling.md`, which owns that
  tool behaviour. The dispatch bullet here states only the instruction to the executor.

## New description and regenerated row

The `description` of `orchestrate-gsd` now reads: "How the orchestrating session of this repository runs GSD workflows
where the project refines them. Use it when dispatching gsd-executor agents in /gsd-execute-phase or /gsd-quick, when an
executor returns at a checkpoint, when a plan waits on someone outside the repository, when a change to GitHub or a
third-party service needs the author's approval, when a CI check or the post-merge gate fails, when recording the
dispositions of a code review, when running /gsd-verify-work, when shipping a phase or a quick-task or docs branch, or
when a workflow suggests the next step." `generate-claude-md` (run with the isolation of the `claude-md` lint step)
changed only the `orchestrate-gsd` row of the Project Skills table and nothing else between the GSD markers.

## Verification

Baselines of `.claude/CLAUDE.md`, the spike Constraints section and the untouched sections of the three skills were
re-measured at the worktree base `c1edc0e9` before the first edit; every hash equalled the plan's.

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 verify block: the five hand-written CLAUDE.md rules present (`miss=0`), hand part names one skill and no link, no new long line, Decision Precedence, Build Rules and Agent Git Workflow keep their base hash, `prettier@3.10.2` on the hand-written part finds nothing | pass | `3031d93e` |
| Spike reference gate: no non-null assertion operator, `checkNotNull`, `requireNotNull`, `executeWithResult`, `orEmpty` present; Constraints-outside hash unchanged; no line over 120; Prettier reports only the base's one blank line | pass | `3031d93e` |
| New orchestrate-gsd description equals the planned line and the front matter keeps its shape | pass | `3031d93e` |
| `mise x -- scripts/lint.sh claude-md link-cycles vale typos latin-script editorconfig` | 6 steps passed | `3031d93e` |
| Task 2 verify block: 15 section and key pairs present, at least 19 Reason lines, the six untouched sections keep hash `5108b16f...`, 2 long lines (as at the base), no local path | pass | `2950d6db` |
| `npx prettier@3.10.2 --check .claude/skills/orchestrate-gsd/SKILL.md` and the same six lint steps | pass | `2950d6db` |
| Task 3 verify block: 10 section and key pairs present, at least 17 Reason lines in upstream-contribution, both front matters and all untouched sections keep their base hash, 1 long line in verify-touched-modules (as at the base), none in upstream-contribution, no local path | pass | `86559b7f` |
| `npx prettier@3.10.2 --check` on the three changed SKILL.md files | pass | `86559b7f` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | exit 0 | `86559b7f` |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial | `86559b7f` |
| `git diff --quiet c1edc0e9 HEAD -- . ':(exclude)<five owner files>' ':(exclude)<this task directory>'` | exit 0 (nothing else changed) | `86559b7f` |
| `git status --porcelain --untracked-files=all -- .claude <this task directory>` before this SUMMARY was written | 0 lines | `86559b7f` |

No Kotlin or Gradle file changed, so Qodana did not run (verify-touched-modules section 3). The lint run after the
SUMMARY commit is the orchestrator's: this SUMMARY is the only file it adds.

## Deviations from Plan

None - plan executed exactly as written. Two small notes, neither a deviation:

- The plan ledger of the plan's commit protocol was not written to the shared `.git`; `plan_head_before` is the base SHA
  of the worktree branch check, as the plan's own dispatch rule for a refused ledger says.
- Task 2 wrapped one over-long line of the new CI failures section, so the file keeps its base count of two long lines.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None. The routed rule on outward actions keeps the blocking dry-run decision and the secret-value handling by the author
(T-261215-i6l-01 and T-261215-i6l-02).

## Left for the orchestrator

- The five items above for `renovate.json5`, `governance/governed-paths.txt` and `.planning/ROADMAP.md`.
- Removal of the routed items from the three `LEARNINGS.md` files after all four batch items merge, from the routing
  table.
- Commit of this SUMMARY, `STATE.md` and the lint run on the committed tree.

## Self-Check: PASSED

- Files modified exist and are committed: `.claude/CLAUDE.md`, the three SKILL.md files and the spike reference.
- Commits `3031d93e`, `2950d6db` and `86559b7f` are ancestors of HEAD (`git rev-list --count c1edc0e9..HEAD` is 3).
