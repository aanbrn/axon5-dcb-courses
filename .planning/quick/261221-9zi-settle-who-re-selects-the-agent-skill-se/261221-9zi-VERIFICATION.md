---
phase: quick-261221-9zi
verified: 2026-12-21T12:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .claude/CLAUDE.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/skills/select-agent-skills/SKILL.md
  - .gitignore
  - .planning/quick/261221-9zi-settle-who-re-selects-the-agent-skill-se/261221-9zi-PLAN.md
  - .planning/quick/261221-9zi-settle-who-re-selects-the-agent-skill-se/261221-9zi-SUMMARY.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - docs/agent-skills-survey.md
  - scripts/doctor.sh
  - scripts/test-doctor.sh
covered_digest: "v4:sha256:b00da523adefadd13fa6f485fde4052caf6a88b1e184811941595bb816756194"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261221-9zi: Settle who re-selects the agent skill set. Verification Report

**Goal:** a new project skill `select-agent-skills` owns the per-phase re-selection and the trial instrument; it is
admitted through the steps of adding a project skill; orchestrate-gsd cites it with one line; the survey todo is closed
and Pending Todos refreshed. Nothing is adopted.
**Verified:** 2026-12-21 against HEAD 96ac7df5 (commits 34d9a99a, 84af7637, 33d8f1d3), diff base 2a5f8a6e.
**Status:** passed
**Re-verification:** No, initial verification.

## Observable Truths

| #   | Truth                                                                                       | Status     | Evidence                                                                                                                                                                                                                                                                                                                                                                        |
| --- | ------------------------------------------------------------------------------------------- | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1   | The skill exists, is tracked, has a one-line description with the phase-start timing, and the generated table lists it | VERIFIED   | `git ls-files .claude/skills/select-agent-skills` lists only `SKILL.md`. Line 3 is a plain one-line `description:` that names "start of every phase, right after the codebase map refresh and before /gsd-discuss-phase" and the ask-to-survey and trial triggers. `.claude/CLAUDE.md` row `select-agent-skills` is present.                                                        |
| 2   | The skill owns the whole re-selection and cites the Review criteria without restating them  | VERIFIED   | Eight parts present (when, scope, survey, author's answer, how a trial runs, verdicts, record; opening owner list). Cites `docs/tooling.md` "Review criteria" and criterion 12 by number only. No criterion wording is copied (see Anti-Patterns for one minor overlap).                                                                                                          |
| 3   | The trial instrument: print mode, `--safe-mode`, `Read,Grep,Glob`, no persistence, no Agent tool, workspace outside checkout, per-run `--max-budget-usd` only, quote-scored checklist, three limits | VERIFIED   | Section 5 holds the seven points plus the fenced command (`claude -p --safe-mode --no-session-persistence --tools "Read,Grep,Glob" ... --max-budget-usd <cap>`). Point 4: "That per-run cap is the only budget control, with no total ceiling and no stop rule"; a run at its cap is recorded and the others go on. No "stops all trials" and no rerun allowance (grep 0). Point 5 requires a verbatim quote. The three limits follow, naming the missing `Agent` tool. |
| 4   | The survey page no longer holds the instrument, names the skill in plain words only, keeps its 2026-12-20 records, no link cycle | VERIFIED   | "How a trial runs" is now one three-line paragraph in plain words with no code span and no path. The diff removes the seven points and adds nothing of them. Grep of the page for `max-budget`, `rerun`, `safe-mode`, `git archive` finds no instrument text (remaining hits are trial results of 2026-12-20). `(proposed)` is gone. link-cycles lint step passes.                  |
| 5   | orchestrate-gsd gained exactly one citing line that restates nothing                         | VERIFIED   | The diff is one paragraph: "At the same phase start, re-select the agent skills with the `select-agent-skills` skill. Reason: author decision of 2026-12-20 ..." in Next-step suggestions. Description unchanged. One code-span occurrence.                                                                                                                                       |
| 6   | Admission: `.gitignore`, doctor allow-list (comment, expression, message) with test case, ADR-0043, AIDEV-02; nothing adopted | VERIFIED   | `.gitignore` three-line pattern and comment added. `scripts/doctor.sh`: comment, anchored alternation and fail message only. `scripts/test-doctor.sh`: one loop word. ADR-0043: options line, "ten skills", bullet, dated note, decisions dates. AIDEV-02 line gains the name. `bash scripts/doctor.sh --ci` prints `ok  claude-tracking`, 0 fail. `git diff 2a5f8a6e 96ac7df5` on `.planning/config.json`, `governance/`, `.claude/settings.json`, ADR-0014 and `docs/tooling.md` is empty. |
| 7   | Todo closed with Outcome pointing to both quick tasks, STATE.md Pending Todos refreshed       | VERIFIED   | The todo is under `.planning/todos/completed/` (rename, `completed:`/`status:` fields added), absent from `pending/`. `## Outcome` names `.planning/quick/261220-rqq-.../` and `.planning/quick/261221-9zi-.../`. STATE.md diff removes exactly that one bullet. `init.todos` rendering equals the body (trailing newline aside).                                                |

**Score:** 7/7 truths verified, 0 behavior-unverified.

## Required Artifacts

| Artifact                                              | Status   | Details                                                                  |
| ----------------------------------------------------- | -------- | ------------------------------------------------------------------------ |
| `.claude/skills/select-agent-skills/SKILL.md`         | VERIFIED | Substantive (124 lines), cited by orchestrate-gsd, listed in the table.  |
| `docs/agent-skills-survey.md`                         | VERIFIED | Instrument removed, records kept.                                        |
| `.claude/skills/orchestrate-gsd/SKILL.md`             | VERIFIED | One added paragraph.                                                     |
| `docs/adr/0043-...md`                                 | VERIFIED | Contains `261221-9zi`, "ten skills".                                     |
| `.claude/CLAUDE.md`                                   | VERIFIED | Differs from base by one table row only; the `claude-md` lint step (generator match) passes. |
| completed todo                                        | VERIFIED | Contains `## Outcome`.                                                   |

## Key Link Verification

| From                  | To                          | Status | Details                                                         |
| --------------------- | --------------------------- | ------ | --------------------------------------------------------------- |
| orchestrate-gsd       | select-agent-skills         | WIRED  | code span in Next-step suggestions                              |
| select-agent-skills   | `docs/tooling.md`           | WIRED  | cited as owner of Review criteria                               |
| select-agent-skills   | `docs/agent-skills-survey.md` | WIRED | record place                                                    |
| `scripts/doctor.sh`   | select-agent-skills         | WIRED  | anchored alternation; test case in `scripts/test-doctor.sh`     |

## Behavioral Spot-Checks and Gates

| Check                                                                  | Result                                                        | Status |
| ---------------------------------------------------------------------- | ------------------------------------------------------------- | ------ |
| `mise x -- scripts/lint.sh`                                            | 14 steps, 14 passed, 0 failed, 0 skipped                      | PASS   |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory`    | BUILD SUCCESSFUL                                              | PASS   |
| `bash scripts/doctor.sh --ci`                                          | exit 0, `ok  claude-tracking`, summary 8 ok, 3 warn, 0 fail (warns are pre-existing upstream-removal notices) | PASS   |
| shell-tests step (doctor allow-list case)                              | part of lint, passed                                          | PASS   |

Probe execution: not applicable (no probes declared).

## Requirements Coverage

| Requirement | Status    | Evidence                                                                              |
| ----------- | --------- | ------------------------------------------------------------------------------------- |
| AIDEV-01    | SATISFIED | Survey method and its skill; nothing adopted, consistent with decision 8              |
| AIDEV-02    | SATISFIED | Interim list in REQUIREMENTS.md and ADR-0043 names the tenth skill                    |
| AIDEV-03    | SATISFIED | `.gitignore` exception and `claude-tracking` allow-list name it                       |

## ADR-0029 Review Questions

| Artifact                | Purpose in one sentence | Each rule written once | Links point to owners | Name states purpose |
| ----------------------- | ----------------------- | ---------------------- | --------------------- | ------------------- |
| select-agent-skills     | yes                     | yes (one minor overlap, below) | yes: only `docs/tooling.md`, survey page, `reconcile-knowledge`; none back to orchestrate-gsd | yes |
| survey page             | yes                     | yes: instrument left, one plain-words line stays | yes (no link back, cycle avoided) | yes |
| orchestrate-gsd         | yes, unchanged          | yes                    | yes, user to owner    | yes                 |
| ADR-0043, AIDEV-02      | yes                     | yes: the bullet restates no step | yes             | yes                 |
| doctor.sh, .gitignore   | yes                     | yes: two lists name the same path, as ADR-0043 Controls says | yes | yes         |
| todo, STATE.md          | yes                     | yes                    | yes                   | yes                 |

## Anti-Patterns Found

| File                                          | Line  | Pattern                                                                 | Severity | Impact |
| --------------------------------------------- | ----- | ----------------------------------------------------------------------- | -------- | ------ |
| `.claude/skills/select-agent-skills/SKILL.md` | 42-48 | Survey steps 1 and 2 ("use registries and listings for names only", "read every candidate ... at its source") sit close to criterion 7 of `docs/tooling.md` ("read a candidate at its source, not from a listing"). They add the method (commands, `gh api` fields, full commit), so they are procedure rather than a copy, but the author may want the sentence trimmed to the method. | Info | None blocking; ADR-0029 rule 2 reading, for the author's PR review |
| `docs/agent-skills-survey.md`                 | 537-538 | Three Vale `Google.FirstPerson` warnings in a quoted model answer of 2026-12-20 | Info | Pre-existing, warnings only, lint passes |

No `TBD`, `FIXME` or `XXX` markers in touched files. The skill's line 3 exceeds 120 columns by design (front matter `description` must be one plain line, UP-0024).

## Human Verification

None blocking. Per ADR-0044 no model gives a verdict on the clarity of the skill or the page; the author confirms it at the pull request, as the plan's success criteria state. The pull request also needs the governance-approved label because `scripts/doctor.sh` is a governed path.

## Gaps Summary

No gaps. All seven truths hold in the repository, the diff touches only the planned files, nothing in `.planning/config.json`, `governance/`, `.claude/settings.json`, ADR-0014 or `docs/tooling.md` changed, and every gate passes.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
