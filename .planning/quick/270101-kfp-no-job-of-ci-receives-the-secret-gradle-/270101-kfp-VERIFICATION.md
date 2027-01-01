---
phase: quick-270101-kfp
verified: 2027-01-01T08:35:09Z
status: passed
score: 5/5 must-haves verified (1 more is proven by CI at the pull request)
covered_files:
  - ".github/actions/setup-gradle-ci/action.yml"
  - ".github/workflows/ci.yml"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/quick/270101-kfp-no-job-of-ci-receives-the-secret-gradle-/270101-kfp-PLAN.md"
  - ".planning/quick/270101-kfp-no-job-of-ci-receives-the-secret-gradle-/270101-kfp-SUMMARY.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0040-workflow-hardening-rules.md"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/tooling.md"
covered_digest: "v4:sha256:a68c0e070db44021bbf3053f07821e164959c4039db14f4b0f3c17c4359db591"
behavior_unverified: 0
overrides_applied: 0
deferred:
  - truth: "The five jobs that had the key (build, integration-test, functional-test, compose-smoke, doctor) pass in the CI run of the pull request without it, and Gradle stores an encrypted configuration cache in each of them"
    addressed_in: "CI run of the pull request (block verification of the plan, run by the orchestrator)"
    evidence: "The plan's automated command with RUN_ID set to the ci.yml run of the pull request, plus all required checks green and functional-test running its suite"
---

# Quick Task 270101-kfp: Verification Report

**Goal:** No job of CI receives the secret `GRADLE_ENCRYPTION_KEY`, and the records agree with that.
**Verified:** 2027-01-01T08:30:21Z on HEAD `5d19d10a` (tree equal to `b6b75b86`, `450251d5`); renewed at 08:34:36Z on
`22b4121f` and at 08:35:09Z on `bcb883cf`.
**Status:** passed
**Re-verification:** Renewal. After the first report, `0a9a2ec9` corrected three sentences of ADR-0040 and `22b4121f`
merged `origin/main` (`1fd75301`). Only those sentences, their agreement with the record and the SUMMARY note on them
were checked again; of the implementation files the branch changes, only ADR-0040 differs from the first report.
`bcb883cf` then corrected the count of runs, and that sentence and the SUMMARY note were read again.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | No job that runs pull-request code receives a repository secret; the auditor persona reports one secret | VERIFIED | All 8 workflows and 3 local actions read. The only `secrets.` reference is `SETTINGS_READ_TOKEN` in `settings-drift.yml` (schedule, `workflow_dispatch`, push to `main`). No `secrets: inherit`, `pull_request_target`, `workflow_run` or `environment`. zizmor 1.33.1 offline: default none, pedantic none, auditor one (that token) |
| 2 | The five jobs pass without the key and store an encrypted cache | Deferred to CI | Not provable before the pull request, see below. Supporting: Gradle 9.9.4 `EncryptionKind.select` falls back to `KEYSTORE`, which encrypts; `qodana`, `upstream-records` and `generate` stored entries in real runs without the key |
| 3 | `setup-gradle-ci` has no input for the key, so a job that passes one fails actionlint | VERIFIED | `action.yml` has the one input `cache-read-only`; no `with:` key in `ci.yml`; `actionlint` exit 0 |
| 4 | ADR-0040 decides the rule; options, consequences, review duty and note agree; the note is true before and after the merge | VERIFIED | Whole record read. Rule "Secrets", seven rules, three automated checks (personas, log text, pins), review duty and revisit criterion name the secret. The note says the merge is the author's approval. The three corrected sentences agree with the rule, the revisit criterion and the note. Finding 1 below |
| 5 | No live text says the workflows read a second secret, or reasons with a restored configuration-cache entry | VERIFIED | `git grep` over tracked files outside planning records: only dated notes. `.planning/STATE.md:118` is the orchestrator's record-commit correction |
| 6 | The secret still exists when the task ends; its removal is a named step after the merge | VERIFIED | No command of the task touches GitHub secrets; the plan (block verification) and the SUMMARY (open step 3) name the removal with the author's approval. The GitHub settings were not read |

**Score:** 5/5 verified, 1 deferred to CI.

Truth 2 is not a human item: the plan gives it to one automated command, and it is no state-transition or cleanup
invariant. It is recorded under `deferred` and is not counted as verified.

### Deferred: the command the orchestrator runs

The `<automated>` command under "On the pull request" in `270101-kfp-PLAN.md`, with `RUN_ID` set to the `ci.yml` run of
the pull request. It fails when a job still receives the key or one of the five jobs has no stored entry.

### Facts checked at their sources

| Claim | Result |
|-------|--------|
| `basic` provider saves only `caches` and `wrapper` | True, `cache-service-basic.ts` at `e8fca55a` (tag v6.5.0); the link in ADR-0040 resolves |
| The key is exported as `GRADLE_ENCRYPTION_KEY` for later steps | True, `gradle-user-home.ts` at the same commit |
| The key encrypts the configuration cache and nothing else | True: in the 9.9.4 distribution only configuration-cache classes use the encryption service |
| Gradle's own key lies under `caches/<version>/cc-keystore` | True, `KeyStoreKeySource.kt` at v9.9.4 |
| `basic` since phase 1, so no run ever restored an entry | True: the first three CI commits of pull request 2 already have `basic`; GitHub's cache list holds only Gradle home, TestKit modules, Qodana and mise entries |
| New entries in every run, none reused | True for all 48 successful `ci.yml` runs of 2026-12-31 and 2027-01-01 at 08:32Z (279 stored, 0 reused). The record now says "48 successful runs", which is true |
| `qodana`, `upstream-records`, `generate` never had the key | True by history and by logs |
| Five jobs had the key | True, history of `ci.yml` |

### Required Artifacts and Key Links

`verify.artifacts` 3/3 passed, `verify.key-links` 2/2 verified.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-10 | SATISFIED | Configuration cache stays on and is encrypted with Gradle's own key; cache writes from `main` only |
| DOC-03 | SATISFIED | ADR-0040 records the changed decision; ADR-0016 and ADR-0045 carry dated notes |

### ADRs, Pages and Governance

- ADR-0040, ADR-0016 and ADR-0045 read whole: each agrees with itself, with the workflows and with the others. The
  statements of the three new notes are true. Front-matter dates match the notes.
- `docs/tooling.md`, "CI secrets": reads well for one secret; it is the last `##` section, no heading changed, and
  `settings-drift.yml` still names it.
- `.planning/codebase/INTEGRATIONS.md`: true.
- ADR-0041: both changed files under `.github/**` are governed, so the pull request needs `governance-approved`.
- ADR-0048: the removed procedure is one no person performs any more.

### ADR-0029 review questions (whole artifacts)

| Artifact | 1 one purpose | 2 rules written once | 3 links to owners | 4 name | 5 place |
|----------|---------------|----------------------|-------------------|--------|---------|
| `ci.yml` | yes | yes | yes | yes | nothing added |
| `setup-gradle-ci/action.yml` | yes | yes | yes | yes | nothing added |
| ADR-0040 | yes | yes, owner of the secret rule | yes, no link back to 0016 or 0045 | yes | yes |
| ADR-0016 | yes | yes, cites ADR-0040 | yes | yes | yes |
| ADR-0045 | yes | yes | yes | yes | yes |
| `docs/tooling.md` | yes | yes | yes | yes | nothing added |
| `INTEGRATIONS.md` | yes | yes | yes | yes | nothing added |

Places for question 5: the rule stands in ADR-0040's Decision Outcome with the other rules for all workflows, where the
narrower rule on secrets stood (ADR-0016 owns the cache, ADR-0045 one workflow); its evidence and the three notes stand
under More Information, where earlier dated notes stand. No code was added.

### Behavioral Spot-Checks

| Check | Result |
|-------|--------|
| `mise x -- actionlint` | exit 0 |
| zizmor offline, default / pedantic / auditor | no findings / no findings / one (`settings-drift.yml:48`) |

The executor's lint, shell tests and Gradle checks ran on the same tree and were not repeated. Probes: none declared.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or placeholder in added lines.

### Findings (no blocker)

| # | Severity | File | Finding |
|---|----------|------|---------|
| 1 | Info | `docs/adr/0040-workflow-hardening-rules.md`, Pros of the chosen option | "each rule names one failure that the phases met" lists past failures and does not name the new rule on secrets. Left as it is by the orchestrating session |
| 2 | Info | `.github/workflows/settings-drift.yml` (unchanged) | A manual dispatch on a branch runs that branch's script with `SETTINGS_READ_TOKEN`. It needs write access and is no pull-request job |
| 3 | Info | `docs/adr/0045-...md` (unchanged lines) | Two source links point at `gradle/actions` `8da46b53`, while the pin is `e8fca55a` |

The first report's findings on the consequence about the configuration cache, on the absolute claim about secrets and on
the unnamed ten runs are closed by `0a9a2ec9`, and the count of runs by `bcb883cf`.

### Human Verification Required

None.

---

_Verified: 2027-01-01T08:35:09Z_
_Verifier: Claude (gsd-verifier)_
