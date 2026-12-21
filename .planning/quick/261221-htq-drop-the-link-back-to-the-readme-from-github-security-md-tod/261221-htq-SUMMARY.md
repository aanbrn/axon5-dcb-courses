---
phase: quick-261221-htq
plan: 01
subsystem: docs
tags: [security-policy, adr-0029, link-direction, todo]

requires: []
provides:
  - The security policy opens with its description of the repository and no pointer back to the README
  - The todo "Drop the link back to the README from .github/SECURITY.md" closed with an Outcome section
affects: [docs, governance]

actuals:
  tokens: 1500
  tasks: 2
  commits: 1
plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: 7ab227472b7477ef6890dc674fc8bbe474a5b9f2

tech-stack:
  added: []
  patterns: ["a link points from the user to the owner, never back (ADR-0029, rule 3)"]

key-files:
  created: []
  modified:
    - .github/SECURITY.md
    - .planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md

key-decisions:
  - "The pointer to the README goes whole, words and link together, so no plain-text two-way mention is left (D-A)"

requirements-completed: [GH-03]

duration: 25min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-htq Plan 01: Drop the link back to the README from the security policy Summary

**The opening paragraph of `.github/SECURITY.md` keeps its whole description of the repository and no longer points to the README, so README and policy link one way, from the user to the owner.**

## Performance

- **Duration:** about 25 min
- **Completed:** 2026-12-21T06:53:03Z
- **Tasks:** 2
- **Files modified:** 2 in the item commit (the policy, and the todo moved to `completed/`), plus this SUMMARY

## Accomplishments

- Lines 3-6 of the policy are refilled to the 120-column fill with "Framework 5." on one line, and "(see the README)" with its
  link is gone. Every other line of the policy is byte-identical to 21dac406, the link to the private reporting form
  included.
- `README.md` is untouched and keeps its link to the policy at line 29.
- The todo is in `.planning/todos/completed/` with `status: completed` and an Outcome section, in the same commit as the
  policy edit.

## Task Commits

1. **Task 1: Drop the pointer to the README and close the todo** - `7ab22747` (docs)
2. **Task 2: Check the citers, review the policy, verify** - no commit; this SUMMARY is left uncommitted for the batch
   coordinator.

**Plan metadata:** not committed here (the coordinator commits the SUMMARY).

## Files Created/Modified

- `.github/SECURITY.md` - opening paragraph without the pointer to the README
- `.planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md` - the closed todo
  with its Outcome section (moved from `pending/`)

## Citers of the security policy

Search: `git grep -n -i -e 'SECURITY\.md' -e 'security policy' -- ':!.github/SECURITY.md'` on `7ab22747`.

Live texts, each read against the committed policy:

| Citer | Reads | Answer |
| ----- | ----- | ------ |
| `README.md:29` | "report them privately, as the security policy describes" | True as written. This is the one direction of the link and stays. |
| `.github/CONTRIBUTING.md:33-35` | reports go "privately, as the security policy describes, through GitHub private vulnerability reporting. The policy also says what a report should contain and what to expect." | True as written: the Reporting and What to expect sections are unchanged. |
| `docs/tooling.md:1020-1026`, bullet Security policy | "the policy keeps its link to the private reporting form" | True as written: line 20 of the policy is unchanged. |
| `docs/tooling.md:1038-1046`, bullet Contributing guide | "Its links are absolute `blob/main` URLs, as in the security policy" | True as written: the policy keeps four such links (`compose/infra.yaml`, ADR-0045, ADR-0013, ADR-0030). |
| `governance/governed-paths.txt:160-164` | the policy is governed so a pull request cannot change where reports go without the label | True as written. |
| `.planning/REQUIREMENTS.md:184` (GH-03) | SECURITY.md states supported versions, the private channel, timelines, scope and a safe harbour | True as written: the new opening paragraph and the Scope section still state the scope. |
| `.planning/STATE.md:130` | quick task 261202-ar2 decision, "absolute blob/main links like the security policy" | True as written. |
| `.planning/STATE.md:175` | lists this todo at its pending path | Stale by design, the coordinator refreshes it (see the notes below). |
| `.github/CONTRIBUTING.md:3-4` | points back to the README in the same way | Not edited: it belongs to todo T-29 (D-C). |

Records, which keep their text (ADR-0029, rule 4): this todo, `.planning/notes/2026-12-20-adr-0029-audit-decisions.md`,
`.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, the batch files `.planning/quick-batches/261216-nec/BATCH.json`
and `261221-htk/BATCH.json`, the pending todo about `docs/tooling.md`, and the planning history of quick tasks and
phases (`.planning/quick/**`, `.planning/phases/**`, `.planning/debug/**`). The `03-SECURITY.md` hits are the phase 3
threat register, not this policy.

No live citer reads false and none was edited.

## ADR-0029 review

Purpose in one sentence: the policy tells a person who found a vulnerability in this repository which versions are
supported, how to report it privately, what to expect, what is in scope, where an upstream vulnerability goes and under
which safe harbour, and it has one reason to change: how the repository handles vulnerability reports.

1. **Purpose in one sentence and one reason to change:** yes, as above.
2. **Every rule written only here:** yes. The policy owns its reporting channel, targets, scope and safe harbour. It
   cites ADR-0045 for what the dependency alerts leave out, and ADR-0013 and ADR-0030 for upstream records and their
   publication, with a one-clause gloss each.
3. **Every link points to the owner of something it uses:** yes after the edit. The links go to the private reporting
   form and GitHub's guide, `compose/infra.yaml` for the loopback ports, ADR-0045, ADR-0013 and ADR-0030 for the rules it
   cites, and the policies and contacts of upstream projects. None points back to an artifact that uses the policy, and
   `grep -c -i readme .github/SECURITY.md` prints `0`, so no plain-text mention is left. The `link-cycles` step reports
   no cycle.
4. **The name states its one purpose:** yes. `SECURITY.md` is the name GitHub and Scorecard look for, and the heading is
   "Security policy".

Reader check of the opening paragraph (writing-for-readers): the paragraph still tells a reporter first what the
repository is and that it is a teaching reference with no releases or deployment, so the reporter knows how far the
policy concerns them. Finding: none. This is no verdict on clarity, which the author alone gives (ADR-0044).

## Decisions Made

- D-A: the pointer goes whole, words and link together, because a plain-text "(see the README)" would keep a two-way
  mention in plain text, which the same audit counts against question 3 (T-07, T-29).

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None. The Vale step prints three `Google.FirstPerson` warnings in `docs/agent-skills-survey.md` (lines 537-538); they are
warnings that exist at the base, are outside this item's files, and do not fail the step.

## Notes for the orchestrator

1. `.planning/STATE.md` line 175 still lists this todo at its pending path, for the coordinator to refresh.
2. `.github/SECURITY.md` is a governed path, so the batch pull request needs the author's `governance-approved` label.
   The Edit tool was not declined.
3. Reading of the todo's "Keep the words, drop the link" (D-A): the words are the description of the repository and all
   stay; the link is the parenthetical pointer to the README and goes whole, words and markup together. A plain-text
   "(see the README)" would keep the two-way mention, which the audit counts against question 3 (T-07: "a plain-text
   two-way link"), and its sibling T-29 for `.github/CONTRIBUTING.md` asks to "drop the README mention link".
4. `.github/CONTRIBUTING.md` lines 3-4 carry the same kind of back link. Todo T-29 owns it, and the D-A form fits it.
5. No `.claude/` source changed, so `.claude/CLAUDE.md` needs no regeneration.

## Verification

Item commit: `7ab22747` (HEAD `7ab227472b7477ef6890dc674fc8bbe474a5b9f2`, one commit on top of `f3886c02`). Work tree clean
for tracked files, and only this SUMMARY untracked.

- Task 1 gate (exact-file comparison with 21dac406 plus the four planned lines, no `readme` in the policy, `README.md`
  unchanged and still linking the policy, todo moved with `status: completed` and an Outcome section, HEAD commit is
  exactly the policy plus the todo move, no uncommitted changes under `.github`, `.planning/todos`, `README.md`), then
  `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles eol`: exit 0, 7 steps passed, 0
  failed, 0 skipped, 0 partial; link-cycles: "149 dependencies from 264 links between 91 artifacts, no cycle". Ran on
  `7ab22747`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL`. Ran on `7ab22747`.
- `mise x -- scripts/lint.sh`: exit 0, "15 steps, 15 passed, 0 failed, 0 skipped, 0 partial" (`shell-tests` 70 passed, 315 s).
  It printed one notice: "claude-md: no GSD installation in this checkout, using the GSD of the main checkout". Ran on
  `7ab22747`.
- The commit hook (format, gitleaks, reuse, typos, vale, editorconfig) passed at commit time.
- Task 2 SUMMARY-structure checks (the four sections, `status: complete`, HEAD is the item commit, no uncommitted changes
  to tracked files) were run as listed in the plan after this file was written.
- No Kotlin or Gradle file changed, so Qodana and the architecture suites did not run.

## Self-Check: PASSED

- `.github/SECURITY.md`: FOUND; `.planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md`: FOUND
- Commit `7ab22747`: FOUND in the history of HEAD

---
*Phase: quick-261221-htq*
*Completed: 2026-12-21*
