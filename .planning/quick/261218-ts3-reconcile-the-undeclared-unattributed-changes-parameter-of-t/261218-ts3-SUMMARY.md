---
phase: quick-261218-ts3
plan: 01
subsystem: governance
tags: [github-rulesets, drift-check, jq, adr-0037, shell-tests]

requires: []
provides:
  - "A drift check that compares every parameter of every rule of the main ruleset"
  - "A complete declaration of the main ruleset in .github/rulesets/main.json"
  - "ADR-0037 as the owner of the unattributed-changes approval and of the complete-declaration rule"
affects: [settings-drift workflow, ADR-0037, .github/rulesets/main.json]

actuals:
  tokens: 9000
  tasks: 3
  commits: 4

plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: a842f64655a0c13a3204d8f70e6b2a327203177f

tech-stack:
  added: []
  patterns:
    - "Project the live document to the declared top-level fields only; compare everything below in full"

key-files:
  created: []
  modified:
    - .github/rulesets/main.json
    - scripts/apply-github-settings.sh
    - scripts/test-apply-github-settings.sh
    - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
    - .planning/todos/completed/2026-12-16-reconcile-the-unattributed-changes-approval-of-the-live-ruleset.md

key-decisions:
  - "require_extra_approval_for_unattributed_changes stays true, GitHub's default: no effect at zero approvals, equals the live value, protective once approvals are required"
  - "The file declares every parameter GitHub returns for its rules (required_reviewers [] and do_not_enforce_on_create false too)"
  - "The drift check ignores only top-level server fields; the repository section keeps its per-key comparison"

requirements-completed: []

coverage:
  - id: D1
    description: "An undeclared rule parameter on the live ruleset is reported as drift, and a new top-level server field is not"
    verification:
      - kind: unit
        ref: "scripts/test-apply-github-settings.sh#an undeclared rule parameter on the live ruleset is drift"
        status: pass
      - kind: unit
        ref: "scripts/test-apply-github-settings.sh#a top-level field the server adds is not drift"
        status: pass
    human_judgment: false
  - id: D2
    description: "main.json declares the three parameters with their live values and the live check reports no drift"
    verification:
      - kind: other
        ref: "scripts/apply-github-settings.sh --check --only ruleset --repo aanbrn/axon5-dcb-courses"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0037 records the parameter, its value, the reason and the complete-declaration rule"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest"
        status: pass
    human_judgment: true
    rationale: "Whether the ADR text reads clearly is for the author alone to confirm"
  - id: D4
    description: "The todo is closed with an Outcome note"
    verification: []
    human_judgment: false

duration: 25min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts3 Plan 01: Reconcile the undeclared unattributed-changes parameter Summary

**The Settings drift check now compares every parameter of every ruleset rule, `main.json` declares the three parameters GitHub added with their live values, and ADR-0037 records why the unattributed-changes approval stays on**

## Performance

- **Duration:** about 25 min (the full lint took 350 s of it)
- **Started:** 2026-12-18T14:50Z (approximate)
- **Completed:** 2026-12-18T15:10Z (approximate)
- **Tasks:** 3
- **Files modified:** 5, plus this SUMMARY

## Accomplishments

- The drift check reports a rule parameter that only the live ruleset carries; before, the live ruleset's
  `require_extra_approval_for_unattributed_changes` passed with `no drift`.
- `.github/rulesets/main.json` declares `required_reviewers`, `require_extra_approval_for_unattributed_changes` and
  `do_not_enforce_on_create` with the live values, so the live `--check --only ruleset` prints `no drift`.
- ADR-0037 owns the new decision and the rule that the file declares every parameter GitHub returns.
- The todo is in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1 RED: the failing cases** - `71831b87` (test)
2. **Task 1 GREEN: the fix, the fixture change and the declaration** - `618f5828` (fix)
3. **Task 2: ADR-0037** - `b7520463` (docs)
4. **Task 3: the todo move** - `a842f646` (docs)

**Plan metadata:** this SUMMARY is left uncommitted for the orchestrator to commit.

## Files Created/Modified

- `scripts/apply-github-settings.sh` - `proj` keeps only the top-level fields the file declares; `norm` only sorts
- `scripts/test-apply-github-settings.sh` - two new cases; `make_state` no longer injects an extra parameter
- `.github/rulesets/main.json` - the three declared parameters
- `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md` - decision, options, consequences, Confirmation, update note
- `.planning/todos/completed/2026-12-16-reconcile-the-unattributed-changes-approval-of-the-live-ruleset.md` - moved from pending, Outcome added

## Decision

`require_extra_approval_for_unattributed_changes` is declared as `true`, GitHub's default.

- GitHub documents it on "Available rules for rulesets", section "Require a pull request before merging", subsection
  "Additional approval for unattributed Copilot pull requests"
  (https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/available-rules-for-rulesets#additional-approval-for-unattributed-copilot-pull-requests).
  It is on by default, has no effect while the ruleset requires zero approvals, and is a public preview. The REST
  reference (https://docs.github.com/en/rest/repos/rules) lists it as an optional boolean of the `pull_request` rule.
- Why `true`: with zero required approvals `main` still requires no approval of any kind, as ADR-0037 decides; it is
  the live value, so nothing is applied to GitHub; like `dismiss_stale_reviews_on_push` it changes no merge now and
  becomes the protective setting once approvals are required (ADR-0037's revisit condition).
- Rejected: `false` (changes no merge today, rewrites the live ruleset and needs an apply with the author's approval for
  no change of behaviour) and leaving it undeclared with a note (the fixed check reports an undeclared parameter as
  drift).
- `required_reviewers: []` and `do_not_enforce_on_create: false` are declared with their live values, which are
  GitHub's defaults; without them the fixed check reports drift.

## Live ruleset

`gh api --method GET repos/aanbrn/axon5-dcb-courses/rulesets/27821915` at execution matched the planning measurement:
`pull_request` parameters carry `required_reviewers: []` and `require_extra_approval_for_unattributed_changes: true`
besides the declared ones, `required_status_checks` carries `do_not_enforce_on_create: false`, and `bypass_actors` is
empty. No value differed, so no checkpoint was needed.

- Final tree: `scripts/apply-github-settings.sh --check --only ruleset --repo aanbrn/axon5-dcb-courses` printed
  `no drift`.
- Fixed script with the base file (`git show f6adeb97:.github/rulesets/main.json`, in a scratch directory): printed
  `ruleset main: update` with exactly the three parameters in the diff and exited 1.

Only the `--check` mode and one `gh api --method GET` ran against the live repository. Nothing was written to GitHub.

## Drift check

- **Why it missed the parameter:** `proj` was recursive and kept, at every level, only the keys the file declares, so a
  parameter that only the live rule carried was dropped before the comparison. `make_state` even injected
  `required_reviewers: []` into the live fixture to prove the extra parameter was ignored.
- **What changed:** `proj` now keeps only the top-level fields the file declares (identifiers, links, timestamps and
  the caller's bypass ability are the server's own, and a field GitHub adds there later must not turn the run red or
  make `--apply` fail on a delta it cannot remove). Below the top level nothing is dropped. The `del(...)` list in
  `norm` was top-level only, so it went and `norm` only sorts.
- **New cases:** "an undeclared rule parameter on the live ruleset is drift" (failed at base with exit 0 and `no drift`,
  RED commit `71831b87`) and "a top-level field the server adds is not drift" (pins the boundary).
- **Repository section:** it keeps its per-key comparison. The repository document is a large record of facts (counts,
  URLs, owner) besides the few settings the file declares, and its hidden fields are already handled.

## ADR-0029 review

- ADR-0037, one reason to change: yes. The ruleset settings and the rule that the file declares them all.
- ADR-0037, no restated copy of another owner: yes. It links ADR-0001 for the required contexts only and links GitHub's
  page for the parameter.
- ADR-0037, the Confirmation names the check that proves each claim: yes. The shell test and the drift workflow.
- Script comment above `JQ_LIB`: one reason to change (what the two helpers do), cites ADR-0037 for why the file
  declares every parameter and does not restate it; no copy elsewhere (`docs/tooling.md` describes the modes, not the
  comparison): yes on all three.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None. The plan skills of the prompt that are unrelated to this change (spike findings, DCB, the Axoniq and Gradle
plugin skills) were not loaded; no Kotlin, Gradle or Axon file changed.

## Notes for the orchestrator

- The pull request touches the governed `.github/rulesets/main.json` and `scripts/apply-github-settings.sh`, so it
  needs the author's `governance-approved` label.
- No ruleset apply is needed: the declared values equal the live ones.
- The push to `main` that merges it starts the Settings drift workflow, which must pass with the read-only token. A
  dispatch on the pushed branch before the merge (`gh workflow run settings-drift.yml --ref <branch>`, a read-only job)
  gives the same proof earlier.
- The next `--apply` of the ruleset sends the three parameters, which the REST reference lists as accepted body
  parameters.
- This SUMMARY is uncommitted; the orchestrator commits it.
- Processes: nothing started by this run is still running. The `lint.sh` and `shellcheck` processes visible on the
  machine belong to other worktrees.

## Verification

Commit `a842f646` (HEAD) unless noted.

- `bash scripts/test-apply-github-settings.sh`: 130 passed, 0 failed. Before the fix (`71831b87`): 127 passed, 3 failed,
  all three in the new undeclared-parameter case. Counts: `FAIL` lines 0, `ok` lines 130, undeclared-parameter `ok`
  lines 3, top-level `ok` lines 2.
- `jq` over `.github/rulesets/main.json`: the `pull_request` parameters with the extra approval true and
  `required_reviewers` empty: 1; the `required_status_checks` parameters with `do_not_enforce_on_create` false: 1.
- `scripts/apply-github-settings.sh --check --only ruleset --repo aanbrn/axon5-dcb-courses` (read-only, on `618f5828`
  content): `no drift`.
- Fixed script with the base file: `ruleset main: update`, the three parameters in the diff, exit 1; the pattern count
  of the plan's check: 4 (expected 4).
- ADR-0037 greps: `require_extra_approval_for_unattributed_changes` 3, `261218-ts3` 2, the GitHub fragment 1,
  `status: "accepted"` 1, the `bypass_actors` decision line 1.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL, on the ADR content of `b7520463`.
- `mise x -- scripts/lint.sh` on `a842f646`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`
  (shell tests 70 passed in the step output; step `shell-tests` 350 s). Qodana did not run: no Kotlin or Gradle file
  changed.
- Scope gate (plan, Task 3): only the planned files changed between the parent of `71831b87` and HEAD.

## Self-Check: PASSED

Files exist, all four commits are ancestors of HEAD, and `git rev-list --count d6284c29..HEAD` is 4.
