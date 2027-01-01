---
phase: quick-270101-fvw
verified: 2027-01-01T05:36:48Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".github/workflows/settings-drift.yml"
  - ".planning/quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/270101-fvw-PLAN.md"
  - ".planning/quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/270101-fvw-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md"
  - "docs/tooling.md"
covered_digest: "v4:sha256:b996f0c14086c2735f5d4bef04c2385701c9d5f7967a4585c555715b1211e3c7"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270101-fvw: CI secrets section Verification Report

**Goal:** `docs/tooling.md` has one short section on the secrets of CI that says for each one what it is for, how the
maintainer creates and renews it and what happens without it, and `settings-drift.yml` points to it.
**Verified:** 2027-01-01T05:36:48Z, commit `0c437a98` on the merged lane
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | After an HTTP 401 the maintainer finds what to choose, how to store it and how to see in a log that it works | VERIFIED | `docs/tooling.md:368-393`: scope and both read-only permissions, `gh secret set` at the prompt, start of the workflow and the log lines to look for. The step run with a made-up token printed `gh: Bad credentials (HTTP 401)` and exited 1 |
| 2 | The section names every secret that a workflow reads and no other | VERIFIED | `.github` holds `secrets.SETTINGS_READ_TOKEN` once (`settings-drift.yml:48`) and `secrets.GRADLE_ENCRYPTION_KEY` five times (`ci.yml`); no `secrets:` inherit and no `secrets[...]`. The other tokens are `github.token` and the OIDC `id-token`. The set comparison is empty, and it fails on a planted third secret |
| 3 | For each secret: which workflow reads it, what happens without it, what happens at expiry or that it never expires | VERIFIED | Both paragraphs of the section. The Gradle claims were run on Gradle 9.9.4 (see Behavioral Spot-Checks) |
| 4 | No run is taken for a proof that it is not | VERIFIED | Step 4 sends the reader to the log, and the key step claims only that Gradle accepted the key. The log of the scheduled run of 2026-12-28 shows all three sections, eight "not visible" warnings and `no drift in the visible settings`. A CI run of `main` shows `GRADLE_ENCRYPTION_KEY: ***` in all five jobs that pass it, so the key does reach Gradle |
| 5 | A run without the token succeeds and its notice names the section; a run with a refused token fails | VERIFIED | Step extracted from the YAML and run: empty `GH_TOKEN` gives the new notice and exit 0, a made-up token gives exit 1. The notice check fails on a changed notice |
| 6 | No value and no expiry date is written, and nobody read, set or listed a secret | VERIFIED | The added lines of `docs/` and `.github/` hold no date, no lifetime and no token prefix; `gitleaks` on the commit finds nothing. The second half is a process statement: it rests on the SUMMARY, and nothing read here contradicts it |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### Secrets and permissions against the code

- `SETTINGS_READ_TOKEN`: used only as `GH_TOKEN` of `scripts/github-settings.sh --check`, which issues GET requests
  only. The section names Administration and Metadata, read-only, on this repository only. That equals plan 01-14, and
  the run of 2026-12-28 compared all three sections without a failed request. The permissions of the token that is live
  now cannot be read.
- `GRADLE_ENCRYPTION_KEY`: passed by `build`, `integration-test`, `functional-test`, `compose-smoke` and `doctor` to
  `setup-gradle-ci`. `upstream-records` passes none (ADR-0040). The section says "Jobs of `ci.yml`", which holds.
- `docs/tooling.md` asks for no `permissions:` of a workflow, and the commit changes none.

### Required Artifacts

`verify.artifacts`: 3 of 3 passed.

| Artifact | Status | Details |
|----------|--------|---------|
| `docs/tooling.md` | VERIFIED | Section "CI secrets" is the last section of the page |
| `.github/workflows/settings-drift.yml` | VERIFIED | Header comment (lines 8-9) and notice (line 53) name the section; triggers, permissions and script calls unchanged |
| `.planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md` | VERIFIED | Closing note present, pending file gone. Its older line "about to expire" on 2026-12-20 is the text of the todo and names no expiry date |

### Key Link Verification

`verify.key-links`: 3 of 3 verified (workflow to section, section to `settings-drift.yml`, section to `ci.yml`). Both
workflows declare `workflow_dispatch`, so both `gh workflow run` commands can work.

### Behavioral Spot-Checks

All in a scratch directory of this verification, removed at the end.

| Behavior | How | Result | Status |
|----------|-----|--------|--------|
| Skipped drift run | Step of the workflow, empty `GH_TOKEN` | new notice, exit 0 | PASS |
| Refused token | Same step, made-up token, empty `gh` config | `HTTP 401`, exit 1 | PASS |
| No key | Gradle 9.9.4, fresh user home, `--configuration-cache` | succeeds, entry stored | PASS |
| Replaced key | Second random key | succeeds, entry stored again; with the same key it was reused | PASS |
| Unusable key | A key that is no base64, and a 3-byte key | `Error loading encryption key from GRADLE_ENCRYPTION_KEY environment variable`, exit 1 | PASS |
| Focused lint | `scripts/lint.sh actionlint typos vale editorconfig latin-script link-anchors link-cycles claude-md-citations` | 8 passed, 0 failed (Vale: 0 errors) | PASS |
| zizmor | offline, pedantic persona (ADR-0040) | No findings to report | PASS |

Not run, the orchestrator's: `scripts/lint.sh` whole and `./gradlew checkAdrs checkUpstreamRecords
checkToolingInventory architectureTest spotlessCheck`. No workflow was started and no `gh secret` command ran.

Not provable without a real token: whether GitHub offers to regenerate a token (`docs/tooling.md:384`, worded to hold
either way), and what a run prints with a token that has too few permissions (`docs/tooling.md:391-393`).

### Review questions of ADR-0029

| Question | `docs/tooling.md` | `settings-drift.yml` | Completed todo |
|----------|-------------------|----------------------|----------------|
| 1. One purpose | Yes: how a person runs the tooling of the repository | Yes: read-only drift check | Yes: record of one closed item |
| 2. Rules written only here | Yes for the steps. It also describes in a sentence what the drift job does without the secret, which the workflow's header comment says too; a description for a reader who does not open YAML | Yes: the steps are gone to their owner, only the pointer stays | Yes |
| 3. Links point to owners | Yes: token page, Gradle action docs; no cycle | Yes: the section owns the steps | Yes |
| 4. Name states the purpose | Yes: "CI secrets" | Yes, unchanged | Yes, unchanged |
| 5. Right place | Yes: compared `.github/CONTRIBUTING.md` (contributors, who cannot set a secret), ADR-0040 (decides, holds no steps) and this page, whose neighbours "Set up Codex" and the CodeRabbit "Login" are how-tos for a person; ADR-0048 puts such a procedure here | Yes: the pointer stands in the header and in the notice, where the reader meets the secret | Yes: `todos/completed/` |

No new code, function or test case.

### Places the change could have made wrong

None found. No file under `.github`, `docs` or `scripts` still cites plan 01-14. `.planning/codebase/INTEGRATIONS.md`
names both secrets consistently. `.planning/STATE.md:156` still links the pending todo, which is the orchestrator's next
step.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` added by the commit.

### Infos

- `docs/tooling.md:370`: the section opens with the failure `Bad credentials (HTTP 401)`, but the log of such a failed
  run does not name the section. Only the header comment and the notice of a skipped run point to it
  (`settings-drift.yml:8-9`, `:53`). The goal and the plan ask for no more.

### Human Verification Required

None for the must-haves. Whether the section is clear is the author's to say in the review of the pull request
(ADR-0044).

### Gaps Summary

No gaps.

---

_Verified: 2027-01-01T05:36:48Z_
_Verifier: Claude (gsd-verifier)_
