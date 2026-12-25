---
phase: quick-261224-uh3
verified: 2026-12-24T16:38:25Z
status: human_needed
score: 10/10 must-haves verified
covered_files:
  - ".github/workflows/ci.yml"
  - ".planning/quick/261224-uh3-point-the-renovate-maven-lookups-at-the-/261224-uh3-PLAN.md"
  - ".planning/quick/261224-uh3-point-the-renovate-maven-lookups-at-the-/261224-uh3-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "renovate.json5"
  - "scripts/ci/maven-central-mirror.init.gradle.kts"
covered_digest: "v4:sha256:fba830c6bdefc10a334830d635ad65d304758ad02678f9fd68713a7450334bb5"
behavior_unverified: 0
overrides_applied: 0
human_verification:
  - test: "After the merge and the main CI run, read the Mend job log of the next hosted Renovate run"
    expected: "Maven lookups name the mirror, no line 'A dependency lookup failed in this run - leaving the group branch unchanged', and pull request 276 is rebased onto the new main"
    why_human: "Only the hosted service runs on the throttled addresses, and it reads the new configuration only after the merge; the log is on the Mend portal. This check cannot happen before the merge and does not block it."
---

# Quick task 261224-uh3: Renovate Maven lookups through the mirror, Verification Report

**Goal:** Renovate's lookups of Maven artifacts go through the Maven Central mirror of ADR-0016 first, with Maven Central
and the Gradle Plugin Portal behind it, so that the HTTP 429 throttling no longer fails a lookup and no longer freezes
every group branch.

**Verified:** 2026-12-24T16:38:25Z at HEAD `ea05b211` (its tree equals the tree of `49245c7e`)
**Status:** human_needed (every local check passes; one hosted check remains for after the merge)
**Re-verification:** No

## Goal Achievement

The verifier ran its own lookup dry runs (Renovate 45.38.0, `--platform=local --dry-run=lookup`, managers `gradle` and
`custom.regex`, no token, fresh base directory per run) on scratch copies of `451c51fb` (before) and `ea05b211` (after).

It also added a run that the task did not have: a Node preload that answers every request to Maven Central, the Plugin
Portal's redirects included, with HTTP 429 from a local server.

| Run | Intercepted requests | Dependencies with a failed lookup or warning | First registry asked | Updates proposed |
| --- | --- | --- | --- | --- |
| Before, simulated 429 | 129 | 16 (all `lookupFailed: true`) | Maven Central 22, Plugin Portal 5 | 1 (Spring Boot plugin only) |
| After, simulated 429 | 111 | 0 | mirror 27 | 4, the same as the normal run |
| After, normal | 0 | 0 | mirror 27 | 4 |
| After, Maven Central disabled | 0 | 0 | mirror 27 | 4, the same as the normal run |

This reproduces the failure that the task describes and shows that the change removes it.

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | The mirror is asked first for every Maven dependency, Maven Central and the Portal follow | VERIFIED | Own run: 28 entries, 27 packages, first "Looking up" line names the mirror for 27; releases found in mirror 26, Central 21, Portal 27 |
| 2 | With Maven Central disabled, no warning or failed lookup, same proposals, no answer from Central | VERIFIED | Own run: 0 failures, identical update set, no "Found" line from `repo.maven.apache.org` |
| 3 | Every plugin marker resolves | VERIFIED | 5 markers, 5 "skipping Maven Central" messages, 0 failures |
| 4 | Every dependency is served by the mirror or by the Portal itself | VERIFIED | Mirror 26 of 27. `foojay-resolver`: mirror 404, Portal 200 without redirect; it also resolves in the simulated 429 run |
| 5 | The npm cooldown rule stays the first package rule | VERIFIED | First `description` under `packageRules` is the npm rule (line 151); the two comments and ADR-0046 line 58 stay true |
| 6 | The renovate lint step exits 0 | VERIFIED | Rerun: 1 passed. `renovate-config-validator --strict --no-global` (as repository config) also passes |
| 7 | ADR-0016 carries the amendment and no sentence says Renovate reads only declared repositories | VERIFIED | Diff read: driver, chosen option, amendment block, consequences, confirmation, pros and cons, More Information. The POM timestamp pairs it quotes match `curl -I` on both hosts |
| 8 | Init script, ci.yml and KDoc no longer say that Renovate never sees the mirror | VERIFIED | Diff read; init script and ci.yml name `renovate.json5`; `git grep` shows no other stale statement outside planning history |
| 9 | The gates pass on the committed content | VERIFIED | Rerun on HEAD: `checkAdrs`, `spotlessCheck`, both architecture suites, `:build-logic:check`, full `scripts/lint.sh` (18 of 18). Qodana not rerun: its report on disk holds 0 results. `./gradlew build` not rerun (see below) |
| 10 | The todo is completed with an Outcome and no longer listed | VERIFIED | File under `completed/` with `status: completed` and `## Outcome`; `query init.todos` does not list it |

**Score:** 10/10 truths verified (0 present, behavior-unverified)

The regression-gate build (`./gradlew build`) was excluded from this verification by instruction. Its pass rests on the
executor's record; the pull request's CI runs it again.

### Executor Notes Checked

1. **ADR claim on own lookups.** The original todo says "even the `github-actions` group, whose own lookups all
   succeeded" and only calls the other three groups frozen. The ADR matches the todo. The deviation is correct.
2. **Init script in the dry run.** It is the only package file that differs between before and after (33 to 34 files of
   the gradle manager), with 0 dependencies, so nothing is proposed for it. The gradle manager adding the mirror to the
   extracted lists is harmless, because the rule's `registryUrls` replaces them at lookup time.
3. **npm cooldown rule.** Still first (truth 5).
4. **Mirror URL.** Identical in `renovate.json5` and `scripts/ci/maven-central-mirror.init.gradle.kts`, once in each.

### Required Artifacts and Key Links

`query verify.artifacts`: 5 of 5 pass. `query verify.key-links`: 3 of 3 verified. The dry runs show that the rule takes
effect, so the wiring is behavioural and not only textual.

### Scope of the Rule

An extract-only run with all managers shows `maven` datasource dependencies from the `gradle` and `regex` managers only.
The settings files declare no repository other than `mavenCentral()` and `gradlePluginPortal()`, so the rule's
`registryUrls` drops none.

### Hosted Renovate Version

The footer of pull request 276 shows that the hosted Renovate last updated it with version 45.47.1. That is newer than
44.50.0, which the change relies on (upstream pull request 45299, "keep merged releases when a registry is
rate-limited", merged 2026-08-18, confirmed through the GitHub API).

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| CICD-04 (grouping and minimum release age) | SATISFIED locally | Lookups no longer fail under a simulated 429; the hosted run confirms it after the merge |

### Anti-Patterns Found

No `TBD`, `FIXME` or `XXX` in the changed implementation files.

| File | Line | Finding | Severity |
| ---- | ---- | ------- | -------- |
| `docs/adr/0016-ci-dependency-downloads.md` | 181 | "a package that the mirror does not hold yet still fails its lookup" is slightly broad: a package that the Plugin Portal itself hosts, such as `foojay-resolver`, does not fail | Info |

Under the simulated 429, Renovate still logs "Maven Central rate limiting detected" warnings. The ADR states this.

### Human Verification Required

#### 1. First hosted Renovate run after the merge

**Test:** After the merge and the main CI run, read the Mend job log of the next hosted run.
**Expected:** Maven lookups name the mirror, no group branch is left unchanged for a failed lookup, and pull request 276
is rebased.
**Why human:** The hosted service reads the configuration only after the merge, and its log is on the Mend portal. This
check does not block the merge.

### Gaps Summary

No gaps. The task's stated proof, a local lookup dry run, holds and was reproduced independently, including under a
simulated throttle. The only open item is the confirmation on the hosted service.

---

_Verified: 2026-12-24T16:38:25Z_
_Verifier: Claude (gsd-verifier)_
