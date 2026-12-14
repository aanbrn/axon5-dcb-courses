---
phase: quick-261214-ad2
verified: 2026-12-14T15:45:00Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - ".planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/261214-ad2-PLAN.md"
  - ".planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/261214-ad2-SUMMARY.md"
  - ".planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/CODEX-REVIEWS.md"
  - ".planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/REVIEW-BRIEF.md"
  - ".planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/detekt-fix.diff"
  - "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
  - "docs/upstream/0035-detekt-plugin-default-language-version.md"
covered_digest: "v4:sha256:906dfa64210054b525330f3e051b80327e86424a41c6b2d4ee6d89211fbcf42e"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261214-ad2: Verification Report

**Goal:** Prepare, without publishing, an upstream contribution to detekt for the Gradle plugin's missing language/API
version fallback (UP-0035): search, reproduction, record plus marker, CLA/DCO answer, tested fix in a scratch clone with
`detekt-fix.diff`, issue and pull request drafts in the record, REVIEW-BRIEF.md, and the review stage (fresh-agent and
Codex passes, triage, CODEX-REVIEWS.md, final check of the PR text against the code).
**Verified:** 2026-12-14 (HEAD `014140c3`, base `785d9bc5`; clone commit `498025969a` on `b8e3d96962`)
**Status:** passed
**Re-verification:** Yes, the earlier report (HEAD `bef2568f`) was stale after the review rounds; every truth was
checked again against the current artifacts.

## Observable Truths

| #  | Truth | Status | Evidence |
| -- | ----- | ------ | -------- |
| 1  | Reproduction on alpha.7 and alpha.8 prints the header, the command line carries no version, the explicit control clears it | VERIFIED | Logs in `S/logs` (`repro-alpha7-base.log`, `repro-alpha7-control.log`, `repro-alpha8.log`, `repro-reverse-c1-*.log`) were read in the first verification and are untouched. In `S/logs/r7`, `e2e-reverse-base.log` (released alpha.8, KGP 2.4.21) has the header (count 1) and no version flag, `e2e-reverse.log` (patched) has `--api-version 2.4 --language-version 2.4` and no header. |
| 2  | alpha.8 still passes no version; `SharedTasks.kt` identical at the tag and `main`; timing with sources | VERIFIED | Record Symptom and Root cause sections hold the dated table with sources; `gh` calls are read only. Not re-run; unchanged since the first verification. |
| 3  | Search of existing reports with dates, queries, results; related items differentiated; no duplicate or competing PR | VERIFIED | Prior reports section covers #9293, #4465, #6198, #7471, #9410, #7638, #7399, #9948. I repeated read-only `gh search issues/prs` for `language version type resolution`, `KotlinVersion.DEFAULT`, `languageVersion convention`, `api version detekt gradle plugin`, `language version default compile task`, and `compiler errors found during analysis`: no new report and no competing PR (the only open PR near `SharedTasks.kt` is #9948, as the record says). |
| 4  | Record front matter, single-line marker, Workaround observation; `checkUpstreamRecords` passes | VERIFIED | Front matter `id UP-0035`, `product detekt`, `status open`, `workaround true`. `git diff 785d9bc5..HEAD -- build-logic` is exactly one added line, `// UPSTREAM: UP-0035 the detekt plugin forwards no language or API version when the compile task sets none.` (line 116), the other lines unchanged. I ran `mise x -- ./gradlew checkUpstreamRecords --rerun` and `spotlessCheck checkUpstreamRecords`: BUILD SUCCESSFUL. The Workaround section's line numbers (107-108, 116, 117, 118-120) match the file; the stale numbers of the first report are fixed. Vale on the record: 0/0/0; `typos --isolated --config _typos.toml --force-exclude` on the changed files: clean; `scripts/lint.sh typos vale latin-script claude-md reuse editorconfig`: passed (`eol` skipped because the tree is dirty with the orchestrator's STATE.md edit). |
| 5  | Record sections follow `docs/templates/upstream-record.md` | VERIFIED | Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal, Prior reports, Contract, Upstream issue draft, then Pull request draft, Upstream fix (CLA/DCO, PR plan), Possible follow-up. The CodeRabbit section is correctly absent, with the reason stated. |
| 6  | Clone branch: one commit on the fresh base, no remote but `upstream`; `detekt-fix.diff` equals the branch diff and reverses; red on base, green on branch | VERIFIED | `git log upstream/main..HEAD` is one commit, `498025969abb5e5a5c511a6c7d844ab895094e73`; `merge-base` and `HEAD~1` both equal `upstream/main` `b8e3d96962`; `git ls-remote upstream refs/heads/main` still returns `b8e3d96962`, so the base is current. `git remote -v` shows only `upstream`; the worktree is clean. `cmp` of `git diff upstream/main...HEAD` against `detekt-fix.diff`: identical (31728 bytes). `git apply -R --check detekt-fix.diff`: OK. Spec results in the clone (`build/test-results`, mtime 15:20:33, same as `r8/final-kdoc.log`): `DetektJvmSpec` 34 tests, 0 skipped, 0 failures. `r7/base-recount.log`: against the base sources "23 tests completed, 9 failed", exit 1, matching the PR text (23 of 34 run, 9 fail). `r8/plugin-build.log` (`-PenablePTS=false --rerun-tasks -PwarningsAsErrors=true build -x detekt`) exit 0, 22 tasks executed, 29 skipped Android cases; `r8/plugin-detekt.log` exit 0; neither has `FROM-CACHE`. Those two ran at `90a90e2ed6`; `git diff 90a90e2ed6 498025969a` is two KDoc comments in `SharedTasks.kt` and the commit message, no logic, and `r8/final-kdoc.log` (HEAD `498025969a`, `detektMain` plus `DetektJvmSpec*`) exit 0. End to end (`r7/e2e-*.log`): KGP 2.5.0 gives `2.5/2.5`, 2.4.21 gives `2.4/2.4`, 2.1.21 passes no flag, task-only language gives `2.3/2.3`, task-only API gives `api 2.3, language 2.5`, all exit 0. |
| 7  | CLA/DCO answer, AI rules, Contract (scope before fix, run-time statement citing e2e), PR plan opening with the issue-first decision | VERIFIED | The "CLA, DCO and the rules for AI-assisted pull requests" subsection states no CLA and no DCO with evidence (workflow list, checks of #9973 and #9983). The Contract states where `KotlinVersion.DEFAULT` comes from and cites the end-to-end runs; Changes of the contract lists each decision with its date. The PR plan opens with "Gate decision, first". The PR plan names base `b8e3d969625fd8c93e67593cda86578e8a1d68e2`, branch `fix/type-resolution-default-language-version` and commit `498025969abb5e5a5c511a6c7d844ab895094e73`, which are exactly the clone's. The commit message in the plan, parsed from its fence, equals `git show -s --format=%B HEAD`. |
| 8  | Issue and PR drafts in the allowed shape: only the allowed footer, no repository paths, UP ids or internal links; PR snippet equals the code | VERIFIED | I extracted the two four-backtick bodies programmatically. Both end with `_Prepared with an AI coding agent; I reviewed and approved the text before posting._` (the string of `.claude/skills/upstream-contribution/SKILL.md:50`). A scan for `UP-0`, `docs/`, `.planning`, `/Users/`, `/var/`, ADR, repository names, `claude`, `generated` found nothing besides the footer. The only URL in the issue is the detekt permalink to `SharedTasks.kt#L44-L49` at `243ae073`; the PR body has no URL. The `setKotlinVersionConventions` code block of the PR body (26 lines) is byte-identical to the function in the clone's `SharedTasks.kt` (`cmp`). The commit trailer `Co-Authored-By: Claude Opus 5.5` is in the commit message only, which the record presents as an author decision. |
| 9  | REVIEW-BRIEF.md: four briefs quoting the drafts verbatim, order, stopping rule, findings table with `Inside contract?`, publication plan, cleanup | VERIFIED | Briefs `fact-issue`, `fact-patch`, `reader-issue`, `reader-pr` present. The issue body of the record occurs 3 times in the file (fact-issue, fact-patch context, reader-issue) and the PR body 2 times (fact-patch, reader-pr), byte for byte, footer included. The PR title in the brief equals the record's. The guide holds the review order, stopping rule, findings table, steps before approval, publication plan and cleanup. |
| 10 | Review stage complete: four Codex outputs verbatim, triage with a disposition per finding, final check of the PR text | VERIFIED | `CODEX-REVIEWS.md` holds the four outputs (`fact-patch`, `fact-issue`, `reader-issue`, `reader-pr`); each equals `S/review/<name>.out.md` byte for byte (`in` check). The triage has round 1 to 3, the Codex triage (X-1 to X-8, XI-1 to XI-6, XR-1 to XR-6) and the final check (F-1 to F-7); every row has a disposition, and the only decline (XI-6, footer) gives its reason. The 5 numbered Codex patch findings, the 6 issue findings, the 7 and 9 reader items map to rows. The F-1 HIGH is fixed in the record text and KDoc (`git diff 90a90e2ed6 498025969a`). |

Nothing left the machine (part of must-have 10 of the plan): the clone has no remote but `upstream`, `gh repo view` of a
fork is not needed because no push path exists, and every `gh` call that I made was a read.

**Score:** 10/10 truths verified, 0 behavior-unverified. The behavior-dependent truths (fallback, no cycle, free-argument
check) are backed by a spec that fails on the base and passes on the branch, plus the end-to-end runs.

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `docs/upstream/0035-detekt-plugin-default-language-version.md` | VERIFIED | contains `id: "UP-0035"`; all sections substantive; lint clean |
| `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` | VERIFIED | one added marker line, contains `// UPSTREAM: UP-0035` |
| `.../detekt-fix.diff` | VERIFIED | contains `SharedTasks.kt`; equals `git diff upstream/main...HEAD`; reverses cleanly |
| `.../REVIEW-BRIEF.md` | VERIFIED | contains `Inside contract?` |
| `.../CODEX-REVIEWS.md` | VERIFIED | four verbatim outputs plus triage |

## Key Links

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| marker in `courses.kotlin-library.gradle.kts` | record UP-0035 | WIRED | `checkUpstreamRecords` passes (also with `--rerun`) |
| `detekt-fix.diff` | record PR plan | WIRED | plan names `498025969a` on `b8e3d96962`; the diff is that commit |
| REVIEW-BRIEF.md | record drafts | WIRED | bodies verbatim |
| CODEX-REVIEWS.md | `S/review/*.out.md` | WIRED | verbatim |
| record PR snippet | clone `SharedTasks.kt` | WIRED | byte-identical |

## Anti-Patterns

No debt markers, stubs or placeholders other than the intentional `Fixes #<issue number>` in the PR body. No Kotlin
source changed in this repository (one comment line in a `.gradle.kts`), so the Qodana and architecture gates are not
affected. `_typos.toml` excludes `.planning/`, so the words in `CODEX-REVIEWS.md` ("unparseable" in a triage row) do not
reach the gate; the lint step passes.

## Warnings (non-blocking)

1. The full plugin build and the self-analysis of `r8` ran at `90a90e2ed6`, one amend before the final commit. The
   amend changed two KDoc comments and the commit message only (checked with `git diff`), and `r8/final-kdoc.log`
   reruns `detektMain` and `DetektJvmSpec` at the final commit, so the claim holds, but the plugin build itself was not
   rerun on `498025969a`.
2. I did not re-run Gradle in the clone (read-only for me): the red-on-base count (9 of 23) comes from `r7/base-recount.log`
   of the Part G code, whose logic equals the final commit; the green count comes from the test result XML of the final
   run.
3. The brief `fact-patch` still names `243ae073` as the base; the commit that the briefs were run on predates the
   rebase to `b8e3d96962`. The rebase diff is byte for byte the earlier one (record, PR plan), so the reviews apply.
4. Open decisions that the SUMMARY already hands to the author: the commit trailer names Claude Opus 5.5; whether the
   reviews meet detekt's `AGENTS.md` rule that the authoring model does not review; the issue-first gate; the build-time
   read of the CLI range versus a constant; a rebase may be needed because open #9948 edits `SharedTasks.kt`.
