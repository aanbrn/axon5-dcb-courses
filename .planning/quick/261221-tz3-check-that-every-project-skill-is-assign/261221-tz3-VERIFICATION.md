---
phase: quick-261221-tz3
verified: 2026-12-21T00:00:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - .planning/config.json
  - .planning/quick/261221-tz3-check-that-every-project-skill-is-assign/261221-tz3-PLAN.md
  - .planning/quick/261221-tz3-check-that-every-project-skill-is-assign/261221-tz3-SUMMARY.md
  - docs/adr/0004-gsd-configuration.md
  - governance/gsd-config-policy.json
  - governance/unmapped-skills.txt
  - scripts/lint.sh
  - scripts/test-lint.sh
covered_digest: "v4:sha256:9c799e5ba785450f86bfc0527b9a1ebc32056b4ccaa5c94e93802fef6b473f2a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261221-tz3: Skill assignment check, verification report

**Goal:** every tracked project skill is mapped to a GSD agent or listed with a reason; a check fails otherwise; the
mapping is reviewed; one owner per rule (ADR-0029); the todo is closed.
**Verified:** 2026-12-21 against the tree at `431ec2a4` (branch `gsd/phase-4-skill-assignment-check`)
**Status:** passed
**Re-verification:** No, initial verification

## Observable truths

| #   | Truth                                                                                                                                                                                          | Status     | Evidence                                                                                                                                                                                                                                                                                                                                                                                                       |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | One governed list holds every tracked skill that no agent loads, each with its own reason, including `complete-hand-made-pull-request` (D-04 of 261219-gtp) and `add-project-skill` (q5e note) | VERIFIED   | `governance/unmapped-skills.txt` has 10 entries (git tracks 15 `SKILL.md`, `agent_skills` maps 5: spike findings, DCB, verify-before-commit, writing-for-readers, codebase-map-citations). Each entry sits under its own comment block; the two vendored Kotlin skills share one. D-04 and q5e are cited in the first two reasons. The file is under `governance/**`.                                       |
| 2   | The `skill-mapping` lint step fails on an unmapped, unlisted tracked skill; on a stale entry; on an entry naming a mapped skill; on an entry without a reason; and on unreadable inputs; and it passes on the tree, with tests | VERIFIED   | `scripts/lint.sh` `step_skill_mapping` reads git index, jq output and the list into files first, so a failure fails the step. `mise x -- scripts/lint.sh skill-mapping ...` gives 6 of 6 passed. `mise x -- bash scripts/test-lint.sh` gives `530 passed, 0 failed` (11 skill-mapping fixtures under `env -i`). My own live probe in a scratch clone (outside the repo) failed correctly in every case, see below. |
| 3   | The mapping is reviewed once with each keep or change and its reason in the SUMMARY; the one change (`verify-before-commit` for `gsd-debugger`) is in both files; `checkGsdConfigPolicy` passes; ADR-0004's agent table gives its reason | VERIFIED   | The SUMMARY review table covers every agent and every unmapped skill. The diff of `.planning/config.json` and `governance/gsd-config-policy.json` is exactly the one `gsd-debugger` key in each, with no runtime key leaked. `.claude/agents/gsd-debugger.md` really has `archive_session` with `git commit` and a Fix-Acceptance Guardrail, so the reason is factual. `./gradlew checkGsdConfigPolicy checkAdrs` gives BUILD SUCCESSFUL. |
| 4   | ADR-0004 owns the rule; ADR-0014, ADR-0043, `docs/tooling.md` cite it instead of restating which skills are unmapped or why                                                                    | VERIFIED   | ADR-0004 holds the rule paragraph, the debugger row and a consequence. A repo-wide grep for the reason text ("forcing them into every spawn") finds it only in `governance/unmapped-skills.txt` (plus historical `.planning/quick/*` records). ADR-0014 (Controls), ADR-0043 (Controls), `docs/tooling.md` (Steps, Loading) and `add-project-skill` only point to the list or ADR-0004. ADR-0004 line 220 still says the two vendored skills "are mapped to no agent", which is a fact, with the reason moved to the list. |
| 5   | `add-project-skill` has a step that names the choice and both files, or the list                                                                                                               | VERIFIED   | Step 5 of `.claude/skills/add-project-skill/SKILL.md`: map in `agent_skills` of `.planning/config.json` and the same key of `governance/gsd-config-policy.json` with the reason in the ADR-0004 table, or list in `governance/unmapped-skills.txt`; names the label and the failing step. Front matter unchanged. `claude-md`, `claude-md-citations` and `link-cycles` pass. |
| 6   | The todo is closed with an Outcome; gates pass                                                                                                                                                 | VERIFIED   | The todo exists in `.planning/todos/completed/` with `## Outcome`, and no copy is left in `pending/`. Gates I re-ran: see below. No Kotlin or Gradle file changed (diff against `98c30039` touches only docs, scripts, governance, `.claude`, `.planning`), so no Qodana run is required. |

**Score:** 6/6 truths verified

## Proofs I re-ran

| Command                                                                                                       | Result                                                                  |
| ------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------- |
| `mise x -- bash scripts/test-lint.sh`                                                                         | `530 passed, 0 failed`                                                  |
| `mise x -- scripts/lint.sh skill-mapping claude-tracking link-cycles claude-md claude-md-citations shellcheck` | 6 steps, 6 passed, 0 failed, 0 skipped, 0 partial                       |
| `mise x -- ./gradlew checkGsdConfigPolicy checkAdrs --console=plain`                                          | BUILD SUCCESSFUL                                                        |

The full 17-step `scripts/lint.sh` and the `spotlessCheck`, `checkToolingInventory`, `checkClaudeAskRules` and
architecture-suite runs were not repeated here. They rest on the SUMMARY claim, and the touched documents and
configurations they cover were exercised by the runs above.

## Live negative probe (scratch clone in the session scratchpad, repo untouched)

Run with `LINT_ROOT` pointing at a clone of `431ec2a4`:

| Case                                           | Result                                                                                                  |
| ---------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| Unmodified clone                               | `ok skill-mapping`                                                                                      |
| Staged new skill `planted`, not mapped, not listed | fail: `.claude/skills/planted is mapped to no agent and not listed in governance/unmapped-skills.txt`, with the fix line |
| Entry `ghost-skill` under a comment            | fail: `governance/unmapped-skills.txt:59: ghost-skill is not a tracked skill`                           |
| Entry `verify-before-commit` (a mapped skill)  | fail: `... is mapped in agent_skills of .planning/config.json`                                          |
| Entry after a blank line, no comment           | fail: `has no reason` (plus not-tracked for the made-up name)                                           |
| Entry `reconcile-knowledge` removed            | fail: `.claude/skills/reconcile-knowledge is mapped to no agent and not listed`                         |

## ADR-0029 one-owner check

- Reasons: only in `governance/unmapped-skills.txt`. Not restated in ADR-0004, ADR-0014, ADR-0043,
  `docs/tooling.md` or `add-project-skill`.
- Rule: only in ADR-0004 (rule paragraph and consequence). The other four cite ADR-0004 or the list.
  `scripts/lint.sh` and the list's header cite ADR-0004 as the owner.
- The skill step in `add-project-skill` owns the procedure (the choice and the files), not the rule or the reasons,
  which is its role (ADR-0048).

## Requirements coverage

| Requirement | Status    | Evidence                                                              |
| ----------- | --------- | --------------------------------------------------------------------- |
| AIDEV-02    | SATISFIED | Project skills reach agents through `agent_skills`, now enforced      |
| AIDEV-05    | SATISFIED | Configuration pinned as policy, both files changed together          |

## Anti-patterns

No TBD, FIXME or XXX markers introduced in the touched files (spot check of `scripts/lint.sh` diff, list and
documents). No stubs.

## Notes (not gaps)

- The wording "the author added" for the `gsd-debugger` mapping in ADR-0004 (dated addition, update note) is true only
  once the author confirms the governed change at merge (the `governance-approved` label). I found nothing else in it
  that misstates a fact, so this is not a human-verification item by your rule. The orchestrator should keep that
  confirmation step.
- `261221-tz3-SUMMARY.md` is still untracked (git status at start); the orchestrator commits it with this report.
- A planted `skill-mapping` input with a skill listed under `global:` or an untracked directory changes nothing, as the
  plan intends (`claude-tracking` owns untracked directories).

## Gaps Summary

None. The goal is achieved: a skill added without a mapping or a listed reason fails the lint step, every one of the
15 tracked skills is mapped or listed today, and the one owner per rule holds.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
