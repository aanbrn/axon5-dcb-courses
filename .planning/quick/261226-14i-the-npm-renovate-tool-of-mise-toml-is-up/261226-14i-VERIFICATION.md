---
phase: quick-261226-14i
verified: 2026-12-26T00:57:36Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/quick/261226-14i-the-npm-renovate-tool-of-mise-toml-is-up/261226-14i-PLAN.md"
  - ".planning/quick/261226-14i-the-npm-renovate-tool-of-mise-toml-is-up/261226-14i-SUMMARY.md"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md"
  - "docs/tooling.md"
  - "renovate.json5"
covered_digest: "v4:sha256:f0b775c12421a07997e48d95c3c9a0b468e7d4f0ba0402903ffe1adf86309528"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 5/6
  gaps_closed:
    - "The statements of ADR-0050 are true"
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-14i: nightly window and minor automerge for Renovate's own updates, Verification Report

**Task goal:** `npm:renovate` moves only in a night window on a branch of its own; its minor and patch updates automerge
after the required checks and majors stay manual; every other dependency, the cooldown and the security path are as
before; one ADR owns the decision and every other text agrees with it.

**Verified:** 2026-12-26T00:57:36Z
**Verified HEAD:** `b3e65651` (change: `dc8e061c..fc0d2197`, then `fc0d2197..b3e65651`)
**Status:** passed
**Re-verification:** Yes, after `5067725b` closed the gap and `b3e65651` made its wording precise. Both change
ADR-0050 only. Truths 1 to 5 and the checks below that do not read ADR-0050 stand from the first pass at `fc0d2197`

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| --- | --- | --- | --- |
| 1 | Patch, minor and major updates of `npm:renovate` resolve to a branch of its own with the schedule 18:00 to 22:59 UTC, and its open pull request is left alone outside it | VERIFIED | My run of the plan's script: `renovate/npm-renovate-1.x` and `-2.x`, `* 18-22 * * *`, `update-not-scheduled` at 17:59 and 23:00, due at 18:00 and 22:59. Renovate documents UTC as the default time zone of schedules |
| 2 | Patch and minor updates automerge after the required checks, majors wait for a person | VERIFIED | Patch and minor: `automerge=true`, `rebaseWhen=auto`; major: `false`, `conflicted`. The governance check is one of the required checks, so the author's decision holds; see the gap for what that means in practice |
| 3 | Every other dependency keeps its branch, group, schedule, automerge and cooldown, and `npm:renovate` keeps seven days | VERIFIED | 484 cases in the plan's script and 914 in mine (all ten update types): only `npm:renovate` differs. A live lookup at 00:50 UTC proposes 45.43.2 and not 45.53.0, which was published 11 hours earlier |
| 4 | A security pull request of `npm:renovate` has no schedule and no cooldown and never automerges | VERIFIED | All ten update types: `renovate/npm-npm-renovate-vulnerability`, no schedule, `cooldown=null`, `automerge=false`. The security map of every other dependency is unchanged |
| 5 | ADR-0050 alone lists the updates that merge without a person and gives the window; every other text cites it | VERIFIED | `git grep` outside the planning records: no other count or list. `.planning/STATE.md:113` ("three-rule") is the orchestrator's. The 71 cases that resolve to `automerge=true` all fall in the four kinds that the ADR lists |
| 6 | The statements of ADR-0050 are true | VERIFIED | Closed by `5067725b` and `b3e65651`, see below |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### The closed gap: the governance gate still holds some minor updates

The first pass found the consequence "no person merges a minor update of Renovate any more" false. The record now says
that such an update needs no person as long as it changes nothing but versions, and that one which changes the
dependencies in the lock file of the tool, not only their versions, still waits for the `governance-approved` label
(ADR-0041). Both sentences are true: they
match `scripts/governance/check-pr.sh`, and the first pass replayed that script over the history. It exits 0 for every
patch update and for 9 of the 13 minor updates, and 1 for #188, #194, #200 and #255. The configuration and the gate are
unchanged.

The first pass also said that each of these four gained or lost packages. That was wrong for #255 (`8a8ebc3c`): it
added no package and dropped none, and only two entries gained a dependency on a package that was already there. #188,
#194 and #200 did add or drop packages. The wording of `b3e65651` covers all four.

### The other statements of ADR-0050

| Statement | Result |
| --- | --- |
| 30 merged pull requests from 2026-12-16 to 2026-12-25, up to six a day, 25 for this tool alone, 13 minor | True, recounted from the history |
| D-12 let three kinds merge, `npm:renovate` patches among them | True (`01-CONTEXT.md:45`) |
| The hosted Renovate looks at an active repository at least every four hours | True, read on the linked page |
| At most four pull requests a night by the release times of December 2026 | True for hourly runs in my simulation over the npm release times (at most two with a run every four hours) |
| Schedule of a branch comes from one update; MCP servers and security pull requests wait; the window does not hold a security pull request | True |
| "Only the branches of `npm:renovate` changed, and its security branch did not" | True in effect, see Info 1 |
| "The tool only checks `renovate.json5`: in the Lint job, on a developer machine and in local dry runs" | True, as reworded |
| A minor update needs no person while it changes only versions; one that changes the lock file's dependencies waits for the label | True |

### Required Artifacts

| Artifact | Status | Details |
| --- | --- | --- |
| `renovate.json5` | VERIFIED | `verify.artifacts` passes. The new rule follows the group rule and the mise patch rule. The `conflicted` rebase rule is still the last entry of `packageRules` (line 494). No later rule matches `npm:renovate` with `groupName`, `schedule`, `updateNotScheduled` or `automerge` |
| `docs/adr/0050-...md` | VERIFIED | Exists, `checkAdrs` passes, no other branch or worktree holds the number |

### Key Link Verification

`verify.key-links`: 3 of 3 verified (`renovate.json5`, ADR-0045 and `docs/tooling.md` cite ADR-0050).

### Does the plan's proof prove the truths

It runs the code of the pinned Renovate 45.43.1 over the real repository and passes on my run. It is sensitive: in a
scratch clone it fails for each of these faults.

| Planted fault | Proof |
| --- | --- |
| `updateNotScheduled: false` removed | fails |
| `groupName: null` removed | fails |
| The rule also matches `astral-sh/uv` | fails |
| `minimumReleaseAge: null` in the rule | fails |
| `automerge: true` for every update type | fails |
| The rebase rule moved before the new rule | fails |
| A schedule on `vulnerabilityAlerts` | fails |

Its limits: it compares only five update types, only five fields and only the minor case of the security path, and never
a group of two dependencies. My extension of it covered these (truths 3 and 4). In a mixed group, `uv` patch with
`npm:renovate` minor was one manual pull request before; now it is two that both automerge, which matches the rule of
each dependency.

### Behavioral Spot-Checks

| Check | Result |
| --- | --- |
| `TZ=UTC mise x -- node proof.mjs 0c4e6d6e` | exit 0, `ok`, 484 cases |
| `mise x -- scripts/lint.sh renovate typos vale reuse link-cycles link-anchors latin-script editorconfig skill-mapping claude-tracking claude-md claude-md-citations eol` | 13 steps, 13 passed; the validator prints the known RE2 warning |
| `mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck` | `BUILD SUCCESSFUL` |
| The same `checkAdrs spotlessCheck` at `b3e65651` | `BUILD SUCCESSFUL` |
| `renovate --platform=local --dry-run=lookup`, mise manager, no token | exit 0; `npm:renovate` 45.43.2 patch on `renovate/npm-renovate-45.x` |

Not run, as dispatched: Qodana, the full build, the full lint and the architecture suites. The lint of `b3e65651` is the
orchestrator's.

### Requirements Coverage

CICD-04 (tracked updates with grouping and a minimum release age): SATISFIED (truths 3 and 4).

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in the added lines.

### Warnings

1. The opening sentence of the task description, "at most about once a day", is not met strictly. The window that its end
   state asks for allows several pull requests a night: my simulation over real release times gives 1 to 4 a night with
   hourly runs (29 in 14 nights) and 1 to 2 with a run every four hours. The ADR states the bound openly, and the author
   was told "up to four a night".

Resolved: the first pass's warning that the tool does more than validate (`5067725b`), and the second pass's warning
that the lock file sentence named one way only (`b3e65651`).

### Info

1. The resolved security branch of `npm:renovate` differs in one inert field, `updateNotScheduled` (`true` before,
   `false` after). It has no schedule, so the field has no effect.
2. The `npm:renovate 45.53.0 minor` line in the plan and the SUMMARY was a release still inside the cooldown when the
   lookup ran. It is no sign of a waived cooldown.
3. The four "no" answers to the ADR-0029 questions that the SUMMARY records are second copies in lines this task did not
   write. ADR-0050 and the changed lines add no new copy.

### Observations after the merge (no gap)

- The hosted Renovate reads the rules only from `main`. The first window should show a pull request on
  `renovate/npm-renovate-45.x` between 18:00 and 22:59 UTC that merges itself.
- A pull request that is open on `renovate/dev-tools` should lose its `npm:renovate` part.
- A minor update whose lockfile changes more than versions waits for the `governance-approved` label.

### Human Verification Required

None.

## Gaps Summary

No gap remains. The configuration does what the task asks, the proof holds up, and the statements of ADR-0050 are true
after `b3e65651`.

---

_Verified: 2026-12-26T00:57:36Z_
_Verifier: Claude (gsd-verifier)_
