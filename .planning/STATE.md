---
gsd_state_version: "1.0"
current_phase: 4
current_phase_name: Read Side & Live Queries
status: planning
stopped_at: Phase 03 complete, ready to plan Phase 4
last_updated: "2027-01-02T12:07:44.000Z"
last_activity: 2027-01-02
last_activity_desc: "Completed quick task 270102-hno: No tracked live artifact retells a decision of the ADRs on the build and the tests (third part of the comparison with the ADRs)"
state_head: 131d2e4f1fc6ea304e90ab70868540af79e5626e
progress:
  total_phases: 13
  completed_phases: 3
  total_plans: 84
  completed_plans: 84
  percent: 23
---

# Project State

## Project Reference

See: .planning/PROJECT.md (updated 2026-12-01)

**Core value:** Show convincingly, in working, tested and documented code, how DCB enforces business invariants that span multiple entities without aggregates, and why that beats the aggregate-based approach.
**Current focus:** Phase 4 — Read Side & Live Queries

## Current Position

Phase: 4 — Read Side & Live Queries
Plan: Not started
Status: Ready to plan
Last activity: 2027-01-02 - Completed quick task 270102-hno: No tracked live artifact retells a decision of the ADRs on the build and the tests (third part of the comparison with the ADRs)

Progress: [██░░░░░░░░] 23%

## Performance Metrics

**Velocity:**
- Total plans completed: 84
- Average duration: -
- Total execution time: 0.0 hours

**By Phase:**

| Phase | Plans | Total | Avg/Plan |
|-------|-------|-------|----------|
| 01 | 21 | - | - |
| 02 | 31 | - | - |
| 03 | 32 | - | - |

**Recent Trend:**
- Last 5 plans: -
- Trend: -

*Updated after each plan completion*
**Per-Plan Metrics:**

| Plan | Duration | Tasks | Files |
|------|----------|-------|-------|
| Phase 01 P01 | 7 min | 2 tasks | 17 files |
| Phase 01 P02 | 14 min | 2 tasks | 11 files |
| Phase 01 P03 | 25 min | 3 tasks | 8 files |
| Phase 01 P04 | 12min | 2 tasks | 9 files |
| Phase 01 P05 | 12 min | 2 tasks | 6 files |
| Phase 01 P06 | 14min | 2 tasks | 9 files |
| Phase 01 P07 | 20 min | 2 tasks | 10 files |
| Phase 01 P09 | 7 min | 2 tasks | 4 files |
| Phase 01 P08 | 22 min | 2 tasks | 6 files |
| Phase 01 P10 | 45 min | 3 tasks | 8 files |
| Phase 01 P11 | 8 min | 2 tasks | 2 files |
| Phase 01 P12 | 24 min | 3 tasks | 5 files |
| Phase 01 P13 | 22 min | 3 tasks | 10 files |
| Phase 01 P14 | 10 min | 3 tasks | 0 files |
| Phase 01 P15 | 5 min | 3 tasks | 6 files |
| Phase 01 P16 | 12 min | 2 tasks | 6 files |
| Phase 01 P17 | 15 min | 2 tasks | 4 files |
| Phase 01 P18 | 24 min | 2 tasks | 3 files |
| Phase 01 P19 | 6 min | 2 tasks | 4 files |
| Phase 01 P20 | 3 min | 2 tasks | 3 files |
| Phase 01 P21 | 75min | 2 tasks | 5 files |

## Accumulated Context

### Decisions

Decisions are logged in PROJECT.md Key Decisions table.
Recent decisions affecting current work:

- [Roadmap]: Foundation split into Phase 1 (repository, build, CI, governance; no runtime) and Phase 2 (runtime infrastructure, test infrastructure, DCB spikes)
- [Roadmap]: Per-student limit (SUBS-03) is in the command walking skeleton, so the first subscribe decision already spans a course and a student
- [Roadmap]: Schedules (Phase 8) come before transfer (Phase 9) and the waiting list (Phase 10); decision records are stamped from Phase 3
- [Roadmap]: Idempotency and resilience land where first needed (P3, P4, P5, P6, P7); resilience tests, load test and signed releases come in Phase 12
- [Roadmap]: Cross-cutting conventions (ROADMAP.md) carry standing obligations such as ADRs, Event Modeling per slice, test naming and UI-SPEC per UI phase
- [Phase 01]: Kotlin override is the only api constraint in :platform in Phase 1 (api(libs.kotlin.stdlib), catalog Kotlin 2.4.21 over Boot-managed 2.3.21); later non-BOM libraries and pins get their own catalog-referenced api constraints
- [Phase 01]: Gradle dependency locking and verification-metadata.xml deferred to Phase 6 (CICD-05); Jackson BOM pinned to 3.1.8 as declared by spring-boot-dependencies 4.1.3
- [Phase 01]: detekt analyses the functionalTest source set; test classes (*FunctionalTest.kt) get detekt's default test exclusions for FunctionNaming and the undocumented-function/property rules, GradleFixture stays fully checked — detekt's built-in test exclusions match **/test/** only; prose test names are the project convention; no baseline or disabled rules
- [Phase 01]: TestKit fixtures run :lib tasks, never root build/check, and use the repository's real :platform — Root check reaches build-logic check and would recurse into functionalTest; an empty platform leaves test dependencies unversioned
- [Phase 01]: npm:renovate installed with one exact-version trust-policy exception (trust_policy_excludes = [@yarnpkg/libzip@3.2.2]), approved by the author; trust policy not disabled globally — libzip 3.2.2 was published manually by the Yarn lead maintainer without provenance (3.2.0 had it); remove the exception when renovate no longer pulls it
- [Phase 01]: mise.lock enforced with locked = true; .mise/locks sidecar lockfiles are committed with it — mise.lock references the npm and pipx sidecar lockfiles; without them a fresh clone cannot verify those tools
- [Phase 01]: Markdown leaves indent_size unset in .editorconfig because Prettier aligns ordered-list continuation lines to the three-column marker
- [Phase 01]: editorconfig-checker excludes mise.lock and .mise/locks as generated lockfiles
- [Phase 01]: Missing taplo is replaced by an existing placeholder file at configuration time so the Spotless native step can be stored in the configuration cache; VerifyFormatterBinary then fails the TOML tasks with a mise install hint
- [Phase 01]: Formatter binary checks are a separate upstream task (VerifyFormatterBinary), not a doFirst, because Spotless fingerprints its step state before doFirst runs; the binary path and version output are inputs of the Spotless tasks of that type
- [Phase 01]: REUSE: .planning/** gets an override annotation because planning prose quotes SPDX header text; SPDX text in code string literals is fenced with REUSE-IgnoreStart/End
- [Phase 01]: Governance config-policy report lists key paths only, never values (config files can hold credentials) — Gradle output reaches CI logs; checkGsdConfigPolicy still names every added, removed or changed key
- [Phase 01]: Governance TestKit tests assert task outcome in {SUCCESS, FROM_CACHE} via GradleFixture.PASSED — TestKit shares the user's Gradle home, so the build cache can answer an identical fixture build
- [Phase 01]: Plan 01-09: renovate[bot] exemption classifies patch lines by position after the first hunk header (no three-dash exclusion) and collapses release asset ids in mise.lock; same-repository PR head refs must be gsd/phase-*, renovate/* or release-please--*
- [Phase 01]: Plan 01-08: gradle-user-home and profile-out* are excluded from the Spotless source filter (gradle-profiler writes them into the project); lefthook is exercised with run --no-auto-install only, because a plain run installs the hook into the shared git directory
- [Phase 01]: Label descriptions for phase:1 to phase:13 carry the real roadmap phase names; community labels stay deferred to Phase 13
- [Phase 01]: checkToolingInventory reads mise.toml and docs/tooling.md with zero-dependency line readers (no TOML library); keys are compared verbatim including backend prefix
- [Phase 01]: Renovate java rule uses minimumReleaseAgeBehaviour timestamp-optional — The java-version datasource reports no release timestamps, so the default timestamp-required behaviour leaves every JDK bump pending; only LTS majors pass allowedVersions and the PR is a manual merge.
- [Phase 01]: Renovate security PRs bypass the cooldown but never automerge — Renovate forces a zero cooldown for vulnerability alerts; vulnerabilityAlerts sets automerge false so a human always merges them, keeping the D-12 automerge set narrow.
- [Phase 01]: ktfmt version in the catalog carries a Renovate annotation; .mise/locks sidecar lockfiles are ignored — ktfmt has no library alias so no manager extracted it; the generated sidecar package.json and pyproject.toml would otherwise get PRs.
- [Phase 01]: Plan 01-12: MISE_DISABLE_TOOLS=java,node is set at job level and the build job uses plain ./gradlew build with mise-action shims on PATH — Job-level env reaches the shims Gradle and lint steps invoke later; mise x without tool arguments would install every tool in mise.toml
- [Phase 01]: Plan 01-12: CodeQL ships the actions language only; java-kotlin deferred after a negative local spike — Two extraction attempts saw no Kotlin source on macOS arm64 (and --no-configuration-cache is rejected by Isolated Projects); ADR-0002 records evidence and re-enable criteria
- [Phase 01]: Plan 01-13: ruleset equality projects the live document onto the keys declared in main.json, and the main ruleset bypass actor is RepositoryRole 5 with mode pull_request (confirm via the apply read-back in plan 01-14)
- [Phase 01]: Plan 01-14: author approved apply-without-ruleset; repository and security settings and governance-approved label are live, GRADLE_ENCRYPTION_KEY was set and no job reads it since quick task 270101-kfp, SETTINGS_DRIFT_SECTIONS=repository security, ruleset main deferred until ci-success and governance-success are green on the phase PR
- [Phase 01]: 01-15: a file list at the 3000-entry files API limit needs the governance-approved label instead of failing unconditionally, and never takes the renovate exemption
- [Phase 01]: 01-16: governed-paths grammar shared by check-pr.sh load_globs and GovernedPaths.parse; NUL bytes converted with tr so both parsers fail closed — bash read drops NUL silently while Kotlin keeps it; any input one parser keeps and the other drops must fail closed in both (WR-04)
- [Phase 01]: Governed-path list covers the enforcement surface (29 entries); version catalog, gradlew.bat, module conventions and tests stay outside, documented in the file
- [Phase 01]: 01-18: NUL strings are not rejected up front; the check-pr.sh reading fails closed through a checked jq status and an entry-count guard (WR-05)
- [Phase 01]: Plan 01-19: governed every Renovate config name and every mise config, rc and sidecar-lock location CI reads (54 entries); the renovate[bot] version-only exemption stays unchanged and its sidecar cost is a recorded follow-up
- [Phase 01]: WR-06 accepted as a residual for a one-maintainer repository and recorded in ADR-0003: governance.yml keeps pull_request and the merge-ref checkout; revisit on a second maintainer or external contributors
- [Phase 01]: 01-21: Spotless gets nodeExecutable only; node, taplo and shfmt resolved by ExecutableOnPath over the build's PATH, relative and empty entries skipped; production wiring stays lazy and the value source's cache precision is proven in fixture scripts (F-1)
- [Quick 261125-bha]: D-20 extended at the author's request: CI runs the build-logic TestKit suite in a third parallel job `functional-test` (needed by `ci-success`); the `build` job excludes it with `-x :build-logic:functionalTest` and still names `checkDependencyLicences`; local `check` is unchanged (D-19)
- [Quick 261201-u51]: The CI functional-test job skips the build-logic TestKit suite on a pull request whose merge commit changes none of its inputs (scripts/ci/functional-test-inputs.sh: build-logic and the Gradle build that runs it, the repository files functionalTest declares as inputs, the job's environment); the job always ends success, every push to main and every other event run the suite, and missing merge parents or a missing step output run it (ADR-0010 amendment of 2026-12-01; D-19 unchanged)
- [Quick 261127-8xv]: `check` runs detekt with type resolution on every Kotlin compilation (`detekt<Compilation>`, wired by name in courses.kotlin-library and build-logic/build.gradle.kts); the plain `detekt` task has no sources (NO-SOURCE); SpreadOperator gets the same test-path exclusions as the four rules of the Phase 01 decision (detekt's own default exempts tests); build-logic's detektMain analyses only `src/main/kotlin` (generated kotlin-dsl sources excluded)
- [Quick 261127-d2o]: Vale 3.28.1 (Vale core + the Google style v0.7.2 vendored under config/vale, no runtime downloads) lints README.md, docs/**/*.md and .github/**/*.md, and typos 1.52.2 checks every tracked file except planning artifacts, vendored copies, generated files, lockfiles, binaries and licence texts; both gate the pre-commit hook and the CI Lint job (`vale --no-global --config .vale.ini`, `typos --isolated --config _typos.toml --force-exclude`); errors fail, warnings are advisory, every disabled rule carries a reason; .vale.ini, the vendored Google style, project style rules (config/vale/styles/Courses) and _typos.toml are governed, the vocabulary is not; prose writes "Axoniq" (the Courses vocabulary accepts it case-insensitively and the `Courses.Axoniq` rule is its only check) (ADR-0019; Phase 3 ADRs renumbered to 0020..0024)
- [Quick 261202-ar2]: the contributing guide lives at .github/CONTRIBUTING.md (GitHub reads .github/ first, Vale lints it, governed through .github/**), with absolute blob/main links like the security policy; the README links it, the issue tracker and the security policy.
- [Phase 03]: Every DCB invariant of the walking skeleton lives in one narrow decision per command slice (ADR-0026); unique name, capacity and the per-student limit are proven under real concurrency on Axon Server
- [Phase 03]: Decision records are diagnostic events kept out of business criteria (ADR-0020); idempotency keys are tags inside the decision (ADR-0021); conflicts retry with capped full jitter and end in a typed overload (ADR-0024)
- [Phase 03]: ADRs that depart from aggregate practice open their Context with a scenario-led `Coming from aggregates` subsection, gated by `scripts/adr/reader-test.sh` and `scripts/adr/shape-check.sh` (DOC-03, G-03-116); the rule is to reach the Phase 13 site (SEED-261201-dw3)
- [2026-12-12]: No check lets a model decide whether a text is clear; reader-role reviews give findings only and the author alone confirms clarity (ADR-0013, second amendment of 2026-12-12). `scripts/adr/reader-test.sh` was removed and the narrative reader gate of 261212-qvx was dropped after its calibration failed (quick task 261212-vcw)
- [Quick 261213-wqa]: detekt analyses each module compilation at its compiler's Kotlin language and API version; a detekt task whose analysis reports compiler errors fails the build (`DetektCompilerErrorGate`); build-logic's precompiled scripts are analysed in `detektPrecompiledScripts`, the one task outside that gate (UP-0017).
- [Quick 261214-ad2]: UP-0035 records that the detekt Gradle plugin passes no Kotlin language or API version when the compile task sets none; a fix (the Kotlin Gradle plugin's default, passed only for the plugin's own CLI, inside the range that CLI accepts and with no version in the task's free compiler arguments) and the issue and pull request drafts are reviewed and stay unpublished until the author approves them

### Pending Todos

- [2026-11-27] [planning] Choose frontend state management by weighing all alternatives — [todo file](.planning/todos/pending/2026-11-27-choose-frontend-state-management-by-weighing-all-alternative.md)
- [2026-11-30] [tooling] Check the CICD-02 image build on the containerd image store — [todo file](.planning/todos/pending/2026-11-30-check-cicd-02-image-build-on-containerd-store.md)
- [2026-11-30] [tooling] Check the spike-wrap-up output path when adopting the skills plugin — [todo file](.planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md)
- [2026-11-30] [planning] Choose the documentation-site tool and record it in an ADR — [todo file](.planning/todos/pending/2026-11-30-choose-documentation-site-tool.md)
- [2026-11-30] [docs] Decide the JSON key form of ID-keyed maps — [todo file](.planning/todos/pending/2026-11-30-decide-json-key-form-of-id-keyed-maps.md)
- [2026-11-30] [docs] Link slice pages to the aggregate comparison in DOC-07 — [todo file](.planning/todos/pending/2026-11-30-link-slice-pages-to-aggregate-comparison.md)
- [2026-11-30] [planning] Rename the interim milestone audit to v1.0 at the v1 audit — [todo file](.planning/todos/pending/2026-11-30-rename-the-interim-milestone-audit-to-v1-0-at-the-v1-audit.md)
- [2026-12-07] [tooling] Re-enable Gradle lock file maintenance with a seven-day cooldown when Gradle lockfiles land — [todo file](.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md)
- [2026-12-09] [tooling] Adopt the Feature-Sliced Design skill and the frontend agent skills — [todo file](.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md)
- [2026-12-10] [planning] Plan Phase 4 and review its plans with Codex — [todo file](.planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md)
- [2026-12-15] [planning] Decide the Mode line of phases 4-13 before planning phase 4 — [todo file](.planning/todos/pending/2026-12-15-decide-the-mode-line-of-phases-4-13-before-planning-phase-4.md)
- [2026-12-15] [upstream] Offer detekt a fix for the hidden CLI argument error — [todo file](.planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md)
- [2026-12-16] [upstream] Implement the GSD section fingerprint after PR 7103 merges — [todo file](.planning/todos/pending/2026-12-16-implement-the-gsd-section-fingerprint-after-pr-7103-merges.md)
- [2026-12-16] [upstream] Resume the GSD embed-mode fix PR after 7103 and 7127 merge — [todo file](.planning/todos/pending/2026-12-16-resume-the-gsd-embed-mode-fix-pr-after-7103-and-7127-merge.md)
- [2026-12-19] [planning] Close the milestone with archive-quick — [todo file](.planning/todos/pending/2026-12-19-close-the-milestone-with-archive-quick.md)
- [2026-12-20] [backend] Give the DCB conflict test of a failure one owner — [todo file](.planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md)
- [2026-12-20] [backend] Make FullJitterRetryPolicy the one owner of the back-off validity rule — [todo file](.planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md)
- [2026-12-20] [backend] Move ConflictRetryExecutor into the command.retry package — [todo file](.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md)
- [2026-12-20] [backend] Remove the workarounds of UP-0018, UP-0021 and UP-0026 — [todo file](.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md)
- [2026-12-20] [backend] Rename retry/ConflictRetry.kt after its main declaration — [todo file](.planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md)
- [2026-12-24] [upstream] Check the GSD records whose fixes wait for a GSD release — [todo file](.planning/todos/pending/2026-12-24-check-the-gsd-records-whose-fixes-wait-for-a-gsd-release.md)
- [2026-12-26] [upstream] Check a pull request for AxonFramework 3761 against stored tags — [todo file](.planning/todos/pending/2026-12-26-check-a-pull-request-for-axonframework-3761-against-stored-t.md)
- [2026-12-30] [docs] Check the pull request path of a contributor on the first one from a fork — [todo file](.planning/todos/pending/2026-12-30-check-the-pull-request-path-of-a-contributor-on-the-first-one-from-a-fork.md)
- [2026-12-30] [docs] Remove every retelling of a decision that an ADR owns — [todo file](.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md)

### Blockers/Concerns

- [Phase 2/3]: Decision-record capture relies on an `@Internal` Axon SPI; fallback is explicit per-slice stamping plus an architecture rule. The AxonFramework maintainer (#5326, UP-0001) states `@Internal` means "may change", not experimental, and `EventStorageEngine` stays in Axon Framework 5
- [Phase 8/10]: `EventCriteria` expressiveness for schedule overlap and the waiting-list head is unverified; fallback is passing candidates in the command and re-validating in the decision
- [Phases 2, 13]: Third-party skills/MCP servers and upstream issue publication need explicit author approval at execution time (Phase 1 repository settings and the `main` ruleset are applied)
- [Optional hardening]: make `scripts/qodana.sh` refuse a `qodana.yml` (the Qodana CLI reads it before `qodana.yaml`; the path is governed since 261124-gju); once a `package.json` lands, decide on `minimumReleaseAgePackageManager` with the cooldown of ADR-0046 for the npm manager
- [Upstream]: The pull requests to AxonIQ/AxonFramework that the author decided on (2026-11-24) are open: #5338 for #5326 (UP-0001) and #5387 for #5328 (UP-0004). The table "Waits on outside people" of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` says what they wait for. The workarounds go only after a release that contains the changes
- [Tooling]: GSD hooks fail in Claude Code sessions started inside a git worktree (hooks resolve under `$CLAUDE_PROJECT_DIR`, the worktree has no `.claude/hooks/`); deferred follow-up from UAT test 3

### Quick Tasks Completed

| # | Description | Date | Commit | Directory |
|---|-------------|------|--------|-----------|
| 261121-wjt | ADR-0004 on GSD configuration and COVERAGE.md | 2026-11-21 | c06f777 | [261121-wjt-adr-0004-on-gsd-configuration-and-covera](./quick/261121-wjt-adr-0004-on-gsd-configuration-and-covera/) |
| 2 | Fix CI Lint: pin python 3.14.10 and uv 0.13.8 in mise so pipx:reuse installs from its lock (e1a038d) | 2026-11-22 | e1a038d | — |
| 3 | Settings drift: report repository fields hidden from the read-only token as warnings, not drift (945db3e) | 2026-11-22 | 945db3e | — |
| 4 | Record phase 01 post-merge UAT tests 9-11 as passed (CodeQL/Scorecard/labels, Renovate, REUSE) | 2026-11-22 | 8d3f828 | — |
| 5 | Guard .mise in .gitignore: track only the sidecar lockfiles under .mise/locks | 2026-11-22 | 1527882 | — |
| 261122-gdy | Raise the maximum line width from 100 to 120 for every formatter (detekt backstop 140) | 2026-11-22 | d1a0fb8 | [261122-gdy-raise-the-maximum-line-width-from-100-to](./quick/261122-gdy-raise-the-maximum-line-width-from-100-to/) |
| 7 | Renovate governance exemption covers version-only moves of mise sidecar lockfiles | 2026-11-22 | 7ab7f48 | — |
| 8 | Record the agent git workflow (branches, no force-push, worktree finishing) in .claude/CLAUDE.md | 2026-11-22 | 6caa5b7 | — |
| 9 | Record the test class suffix convention (suffix mirrors the Gradle test suite) | 2026-11-22 | 18dc009 | — |
| 10 | Suppress incubating-API warnings with reasons, describe environment check tasks, plan gates for suppressions and IDE-only inspections | 2026-11-22 | 90339a9 | — |
| 261122-kqn | Adopt Qodana JVM Community as a required CI gate for IDE-only inspections | 2026-11-22 | fc88954 | [261122-kqn-adopt-qodana-as-a-required-ci-gate-for-i](./quick/261122-kqn-adopt-qodana-as-a-required-ci-gate-for-i/) |
| 261123-mub | Close pre-ship debt from interim audit: govern Qodana files, derive compose image check from catalog, WR-05 assertion, requirements bookkeeping | 2026-11-23 | 6d87e5a | [261123-mub-close-pre-ship-debt-from-interim-audit-g](./quick/261123-mub-close-pre-ship-debt-from-interim-audit-g/) |
| 261123-p1u | Fix all 45 Qodana findings on the Phase 2 branch without suppressions or baseline (Qodana confirmed 0 after 261123-rzt) | 2026-11-23 | 32bf6fa | [261123-p1u-fix-all-45-qodana-findings-on-the-phase-](./quick/261123-p1u-fix-all-45-qodana-findings-on-the-phase-/) |
| 261123-rzt | Fix Phase 2 review findings WR-02/03/04/06, IN-01..04 and the 4 remaining Qodana findings (Qodana: 0 problems) | 2026-11-23 | d2fdd91 | [261123-rzt-fix-phase-2-review-findings-wr-02-wr-03-](./quick/261123-rzt-fix-phase-2-review-findings-wr-02-wr-03-/) |
| 15 | Record the open decision on governing the other gate configs in STATE.md Blockers/Concerns | 2026-11-24 | 0ee1e67 | — |
| 261124-cm1 | Record the AxonIQ maintainer responses (2026-11-23) in upstream records UP-0001, -0002, -0003, -0004 and -0007 | 2026-11-24 | 614baa7 | [261124-cm1-record-the-axoniq-maintainer-responses-2](./quick/261124-cm1-record-the-axoniq-maintainer-responses-2/) |
| 261124-c1g | Fix review findings WR-07..WR-10: merge-hook bypasses and the ComposeVersions functional test | 2026-11-24 | ecfab86 | [261124-c1g-fix-review-findings-wr-07-wr-10-merge-ho](./quick/261124-c1g-fix-review-findings-wr-07-wr-10-merge-ho/) |
| 261124-dvp | Governance edit hook stops asking inside verified agent worktrees; the merge hook asks once (ADR-0015) | 2026-11-24 | 9fb92b0 | [261124-dvp-stop-the-governance-edit-hook-from-askin](./quick/261124-dvp-stop-the-governance-edit-hook-from-askin/) |
| 261124-eum | Renovate tracks the GSD version pin; the pin is never exempt from the governance label; GSD update flow in docs/tooling.md | 2026-11-24 | 4ebefac | [261124-eum-add-a-renovate-custom-manager-that-track](./quick/261124-eum-add-a-renovate-custom-manager-that-track/) |
| 261124-gju | Govern the configs and launchers of every required CI gate (58 -> 80 entries) and restore the 7-day Renovate cooldown for npm | 2026-11-24 | 2ac6c3c | [261124-gju-govern-the-configs-of-the-other-required](./quick/261124-gju-govern-the-configs-of-the-other-required/) |
| 261124-hbh | Govern the courses.kotlin-library convention plugin (detekt, allWarningsAsErrors, licence apply line, Dokka failOnWarning); narrow the residual to per-module build scripts | 2026-11-24 | f818100 | [261124-hbh-govern-build-logic-src-main-kotlin-cours](./quick/261124-hbh-govern-build-logic-src-main-kotlin-cours/) |
| 261124-kh6 | Fix Phase 2 review findings CR-01 and WR-01..WR-06 (merge-hook bypass forms, agent-worktree ** exemption, GSD pin validation, upstream records) and deduplicate merge-hook reasons | 2026-11-24 | e34377b | [261124-kh6-fix-phase-02-review-findings-cr-01-and-w](./quick/261124-kh6-fix-phase-02-review-findings-cr-01-and-w/) |
| 261124-nlk | Close Phase 2 review findings IN-06 (false positive, guarded by tests), IN-07 (value-only KDoc) and IN-08 (doctor checks git >= 2.36) | 2026-11-24 | 54f0e53 | [261124-nlk-fix-phase-02-review-findings-in-06-and-i](./quick/261124-nlk-fix-phase-02-review-findings-in-06-and-i/) |
| 24 | Record the 2026-11-24 maintainer reply on AxonFramework#5326 in UP-0001 (package, callback with logging default, assignment, target main) | 2026-11-24 | 2ad525f | — |
| 261124-oyk | Fix Phase 2 review findings WR-01 (doctor survives a failing --version), WR-02 (KDoc states the raw-UUID map key), WR-03 (image check matches the Renovate form) and IN-01 | 2026-11-24 | b62ce4d | [261124-oyk-fix-phase-2-review-findings-wr-01-wr-02-](./quick/261124-oyk-fix-phase-2-review-findings-wr-01-wr-02-/) |
| 261124-s7w | Fix Phase 2 review findings WR-01 (doctor survives a corrupt GSD manifest and six sibling reads), IN-01 and IN-02 | 2026-11-24 | 8788e2b | [261124-s7w-fix-phase-2-review-findings-wr-01-doctor](./quick/261124-s7w-fix-phase-2-review-findings-wr-01-doctor/) |
| 261124-uwn | Fix PR #21 CI failures (edit-hook reason on Linux, 5 Qodana findings), close review findings WR-01, IN-01, IN-02 and remove the UP-0012 workaround | 2026-11-24 | 1aa0bee | [261124-uwn-fix-the-phase-2-pr-21-ci-failures-linux-](./quick/261124-uwn-fix-the-phase-2-pr-21-ci-failures-linux-/) |
| 261124-wp3 | Enable native access (JEP 472) for every test JVM of the courses.test-suites convention, pinned by a TestSuitesFunctionalTest probe | 2026-11-25 | 5379af2 | [261124-wp3-enable-native-access-for-test-jvms-in-th](./quick/261124-wp3-enable-native-access-for-test-jvms-in-th/) |
| 261125-a09 | Fix Phase 2 review findings WR-01 (doctor warns for containerd below Docker 29.9.0), IN-01 (MCP server with neither command nor url fails) and IN-03 (compose line-order test); IN-02 noted for Phase 6 | 2026-11-25 | 6028435 | [261125-a09-fix-phase-2-review-findings-wr-01-in-01-](./quick/261125-a09-fix-phase-2-review-findings-wr-01-in-01-/) |
| 261125-bha | Move the build-logic TestKit suite into its own parallel CI job (functional-test) to cut the Build job from about 13.5 to 4-5 minutes | 2026-11-25 | 7ae6619 | [261125-bha-move-build-logic-functionaltest-into-its](./quick/261125-bha-move-build-logic-functionaltest-into-its/) |
| 31 | Translate quoted author answers in Phase 1 artifacts to English and drop the conversation-language note | 2026-11-25 | e4db42e | — |
| 32 | Ignore the .build/ Swift Package Manager cache left by the pre-commit hooks | 2026-11-25 | a8e8c2e | — |
| 261125-k0a | Record the Discourse forum posting rule (TL0 typing-speed moderation) in ADR-0013 Publication (UPS-03) and the upstream issue template | 2026-11-25 | a6d0761 | [261125-k0a-record-the-discourse-forum-posting-rule-](./quick/261125-k0a-record-the-discourse-forum-posting-rule-/) |
| 34 | Disclose AI assistance in the UP-0013 forum draft (reviewed and approved by the author) | 2026-11-25 | 334f3d7 | — |
| 261125-lqw | Fix Phase 02 review findings WR-01 (locale scoped to the 429 grep) and IN-02 (host-neutral retry message) in the CI rate-limit wrapper | 2026-11-25 | 29a5ad4 | [261125-lqw-fix-phase-02-review-findings-wr-01-and-i](./quick/261125-lqw-fix-phase-02-review-findings-wr-01-and-i/) |
| 261125-mwg | Close Phase 02 follow-ups: IN-01, IN-03, IN-04, multi-line front matter lists, Spotless skips git-ignored files | 2026-11-25 | 9458367 | [261125-mwg-close-the-open-phase-02-follow-ups-in-01](./quick/261125-mwg-close-the-open-phase-02-follow-ups-in-01/) |
| 37 | Record the AxonIQ maintainer replies on UP-0006 and UP-0013 (fixes promised for the next Axon Server release) | 2026-11-25 | dd0bf7a | — |
| 261125-pep | Vendor the AxonFramework dynamic-consistency-boundaries skill (pinned f521585), map it to planner/executor/researcher/verifier, amend ADR-0014 | 2026-11-25 | da6cdc4 | [261125-pep-vendor-the-axonframework-dynamic-consist](./quick/261125-pep-vendor-the-axonframework-dynamic-consist/) |
| 39 | Record the AxonFramework#5338 draft pull request (issue #5326) in UP-0001 | 2026-11-25 | 2a6d163 | — |
| 261126-jzf | Configure the execute-phase post-merge and regression gates for Gradle (build/test commands, 1800 s timeout, pinned _auto_chain_active=false; ADR-0004) | 2026-11-26 | a7ae74b | [261126-jzf-configure-the-gsd-post-merge-gate-comman](./quick/261126-jzf-configure-the-gsd-post-merge-gate-comman/) |
| 261126-lvr | Prescribe @ForcedEntityCreator instead of the no-payload @EntityCreator in the phase 3 artifacts (D-26, research, patterns, plans 03-08/03-12/03-25); record UP-0014 | 2026-11-26 | 5b3d92c | [261126-lvr-replace-the-no-payload-entitycreator-wit](./quick/261126-lvr-replace-the-no-payload-entitycreator-wit/) |
| 42 | Record the PR #5338 triage (assignment, labels, 5.5.0) in UP-0001 and the open core-vs-extension question on #5328 in UP-0004 | 2026-11-26 | f14d517 | — |
| 43 | Prescribe @ForcedEntityCreator in .planning/research ARCHITECTURE.md and PITFALLS.md (UP-0014) | 2026-11-26 | afa6567 | — |
| 44 | Record that AxonFramework#5328 is assigned to the author in UP-0004 (waiting for the core-vs-extension answer) | 2026-11-26 | fb19fec | — |
| 261126-pf1 | Qodana gate at zero findings: committed profile, launcher-installed Spring entry point, pinned Axon Framework plugin, Qodana in the post-merge gate (ADR-0018) | 2026-11-26 | 669fdb3 | [261126-pf1-qodana-inspection-profile-and-qodana-in-](./quick/261126-pf1-qodana-inspection-profile-and-qodana-in-/) |
| 261127-8ec | Close the detekt ForbiddenVoid finding in DecisionRecordPublisherTest (Unit instead of Void, no suppression) | 2026-11-27 | 17cd8f2 | [261127-8ec-close-the-detekt-forbiddenvoid-finding-i](./quick/261127-8ec-close-the-detekt-forbiddenvoid-finding-i/) |
| 47 | Record the maintainer's choice of the core fix on AxonFramework#5328 (option 1, 5.5.0) in UP-0004 | 2026-11-27 | 1da5269 | — |
| 261127-8xv | Wire the type-resolved detekt tasks into check and resolve their 60 accumulated findings (no suppressions, no baseline) | 2026-11-27 | 90fe029 | [261127-8xv-wire-the-type-resolved-detekt-tasks-into](./quick/261127-8xv-wire-the-type-resolved-detekt-tasks-into/) |
| 261127-d2o | Add Vale (Google style, vendored) and typos as gated checks in the hook and the CI Lint job; prose normalised to Axoniq (ADR-0019) | 2026-11-27 | 00b53e3 | [261127-d2o-add-vale-prose-linting-and-typos-spell-c](./quick/261127-d2o-add-vale-prose-linting-and-typos-spell-c/) |
| 261127-iih | Record the upstream pull request process in ADR-0013 (amendment) and the AxonFramework#4995 coordination in UP-0004 | 2026-11-27 | 36031b8 | [261127-iih-record-the-upstream-pull-request-contrib](./quick/261127-iih-record-the-upstream-pull-request-contrib/) |
| 261127-txj | Add the general "No deviation from GSD" rule to .claude/CLAUDE.md | 2026-11-27 | 5d7a44d | [261127-txj-add-a-general-no-deviation-from-gsd-rule](./quick/261127-txj-add-a-general-no-deviation-from-gsd-rule/) |
| 261127-u79 | Pin null tagged properties in KotlinTagResolverTest and fix the null nullable value-class case (UP-0004) | 2026-11-27 | 3ea0e27 | [261127-u79-add-a-kotlintagresolvertest-case-a-tagge](./quick/261127-u79-add-a-kotlintagresolvertest-case-a-tagge/) |
| 261127-va6 | Experiment: which kinds of redundant suppressions the quality gates catch | 2026-11-27 | 9131973 | [261127-va6-experiment-which-kinds-of-redundant-supp](./quick/261127-va6-experiment-which-kinds-of-redundant-supp/) |
| 261127-vvk | Forbid suppressions of Kotlin compiler diagnostics with an architecture rule | 2026-11-28 | fd9a054 | [261127-vvk-forbid-suppressions-of-kotlin-compiler-d](./quick/261127-vvk-forbid-suppressions-of-kotlin-compiler-d/) |
| 261128-9ax | Experiment for UP-0003: dispatch-side RetryPolicy matching the conflict by message text | 2026-11-28 | fd1651c | [261128-9ax-experiment-for-up-0003-dispatch-side-ret](./quick/261128-9ax-experiment-for-up-0003-dispatch-side-ret/) |
| 56 | Record the reply on axoniq-framework#811 (message-validation works; AF PR offered) in UP-0003 | 2026-11-28 | 0d4abcf | — |
| 261128-cl6 | Amend ADR-0013: acknowledge and answer every maintainer response in the issue, pull request or forum topic | 2026-11-28 | be8de6d | [261128-cl6-amend-adr-0013-answer-every-maintainer-r](./quick/261128-cl6-amend-adr-0013-answer-every-maintainer-r/) |
| 261128-dm9 | Refine the ADR-0013 maintainer-answer amendment: answer only questions, requests and decisions; no obvious or unverified posts | 2026-11-28 | db42f48 | [261128-dm9-refine-the-adr-0013-maintainer-answer-am](./quick/261128-dm9-refine-the-adr-0013-maintainer-answer-am/) |
| 261128-e19 | Bring ADR-0006, ADR-0024, UP-0003 and the retry comments up to date with the conflict-read fix and the dispatch-side retry experiment | 2026-11-28 | 89a7cbf | [261128-e19-bring-adr-0006-and-adr-0024-up-to-date-w](./quick/261128-e19-bring-adr-0006-and-adr-0024-up-to-date-w/) |
| 261128-fk7 | Make the GSD gates and the CI Axon Server jobs rerun :command-service:integrationTest instead of replaying a cached result | 2026-11-28 | 3991f72 | [261128-fk7-make-the-post-merge-and-regression-gates](./quick/261128-fk7-make-the-post-merge-and-regression-gates/) |
| 261128-iov | Fix the Qodana JavaDefaultMethodsNotOverriddenByDelegation finding in DecisionCaptureEngineTest without a suppression | 2026-11-28 | 1c32ae4 | [261128-iov-fix-the-qodana-javadefaultmethodsnotover](./quick/261128-iov-fix-the-qodana-javadefaultmethodsnotover/) |
| 261128-j6u | Fail the build on a stale suppression of a detekt rule and ban detekt-rule suppressions in build-logic | 2026-11-28 | 16e4319 | [261128-j6u-fail-the-build-on-a-stale-suppression-of](./quick/261128-j6u-fail-the-build-on-a-stale-suppression-of/) |
| 261128-m4x | Audit the detekt and Qodana overlap, keep both gates and pin the qodana.yaml exclude list | 2026-11-28 | 6f0b1b6 | [261128-m4x-audit-and-remove-the-overlap-between-det](./quick/261128-m4x-audit-and-remove-the-overlap-between-det/) |
| 261128-ol9 | Treat compiler warnings as errors in build-logic and keep the four compiler-duplicate detekt rules | 2026-11-28 | 09ac4d6 | [261128-ol9-enable-allwarningsaserrors-for-build-log](./quick/261128-ol9-enable-allwarningsaserrors-for-build-log/) |
| 65 | Name the action-lambda rule in the checkBuildScripts description | 2026-11-28 | 8b838a4 | — |
| 261129-ezd | Close open Phase 3 threats T-03-10 (overload leaks store text across the hop) and T-03-33 (subscribe/unsubscribe not proven through the Spring wiring) | 2026-11-29 | 90e2e61 | [261129-ezd-close-open-phase-3-threats-t-03-10-overl](./quick/261129-ezd-close-open-phase-3-threats-t-03-10-overl/) |
| 261129-gpj | Prepare upstream reports for the Axon defects found while closing T-03-10 (UP-0018 and the Axon Server connector cause handling) | 2026-11-29 | ea112f1 | [261129-gpj-prepare-upstream-reports-for-the-axon-de](./quick/261129-gpj-prepare-upstream-reports-for-the-axon-de/) |
| 261129-hsq | Fold UP-0019 into UP-0003 and gate the UP-0018 pull request on a maintainer reply | 2026-11-29 | 93ec874 | [261129-hsq-fold-up-0019-into-up-0003-and-gate-the-u](./quick/261129-hsq-fold-up-0019-into-up-0003-and-gate-the-u/) |
| 261129-ig3 | Apply the independent review to the UP-0018 issue draft | 2026-11-29 | dd78497 | [261129-ig3-apply-the-independent-review-to-the-up-0](./quick/261129-ig3-apply-the-independent-review-to-the-up-0/) |
| 70 | Apply the second independent review to the UP-0018 issue draft | 2026-11-29 | d5496db | — |
| 71 | Record UP-0018 as reported in AxonIQ/AxonFramework#5350 | 2026-11-29 | 672cf60 | — |
| 261130-irc | Set runtime claude and resolve_model_ids false explicitly in the GSD config and its policy | 2026-11-30 | 88321a7 | [261130-irc-set-runtime-claude-and-resolve-model-ids](./quick/261130-irc-set-runtime-claude-and-resolve-model-ids/) |
| 261130-l83 | Amend plan 03-29 so ADR-0025 covers ULID and rejects KSUID among its considered options | 2026-11-30 | f3c10ed | [261130-l83-amend-plan-03-29-so-adr-0025-covers-ulid](./quick/261130-l83-amend-plan-03-29-so-adr-0025-covers-ulid/) |
| 74 | Restore the open Info findings IN-01..IN-04 of review 7904197 to the phase 03 disposition ledger as IN-06..IN-09 | 2026-11-30 | 6022e1c | — |
| 261130-pzs | Close phase 03 code review findings IN-07, IN-08 and IN-09 (old IN-02..IN-04 of review 7904197) | 2026-11-30 | c9d72fa | [261130-pzs-close-phase-03-code-review-findings-in-0](./quick/261130-pzs-close-phase-03-code-review-findings-in-0/) |
| 261130-qiz | Record the 2026-11-30 Axon maintainer replies in UP-0018 and UP-0003 and draft the #5350 reply and the #811 findings comment | 2026-11-30 | 6746816 | [261130-qiz-record-the-2026-11-30-axon-maintainer-re](./quick/261130-qiz-record-the-2026-11-30-axon-maintainer-re/) |
| 261130-rko | Write ADR-0026 for D-26: one narrow decision model per slice | 2026-11-30 | 62ed9bc | [261130-rko-write-adr-0026-for-d-26-one-narrow-decis](./quick/261130-rko-write-adr-0026-for-d-26-one-narrow-decis/) |
| 261130-rru | Apply the independent review to the #5350 and #811 comment drafts | 2026-11-30 | 10e283c | [261130-rru-apply-the-independent-review-to-the-5350](./quick/261130-rru-apply-the-independent-review-to-the-5350/) |
| 79 | Apply the final re-review wording to the #811 and #5350 comment drafts | 2026-11-30 | c8c78f7 | — |
| 80 | Record the published #5350 and #811 comments in UP-0018 and UP-0003 | 2026-11-30 | 92fbe05 | — |
| 261130-vcj | Add the verify-touched-modules skill and map it to gsd-executor and gsd-code-fixer | 2026-11-30 | 9e4151e | [261130-vcj-add-a-verify-touched-modules-skill-for-c](./quick/261130-vcj-add-a-verify-touched-modules-skill-for-c/) |
| 261130-w50 | Prove the per-student course limit under real concurrency on Axon Server (one student, four courses) | 2026-11-30 | 112e606 | [261130-w50-prove-the-per-student-course-limit-under](./quick/261130-w50-prove-the-per-student-course-limit-under/) |
| 261201-747 | Teach the verify-touched-modules skill to wait for a gate without a self-matching pgrep loop | 2026-12-01 | f40f639 | [261201-747-teach-the-verify-touched-modules-skill-h](./quick/261201-747-teach-the-verify-touched-modules-skill-h/) |
| 261201-hgj | Audit the explanatory documentation against the reader-first rule with the reader test, without rewriting | 2026-12-01 | 3671b3f | [261201-hgj-audit-the-explanatory-documentation-agai](./quick/261201-hgj-audit-the-explanatory-documentation-agai/) |
| 261201-s93 | Upgrade the Gradle wrapper from 9.9.2 to 9.9.3 as an author-approved cooldown exception | 2026-12-01 | 585821e | [261201-s93-upgrade-the-gradle-wrapper-from-9-9-2-to](./quick/261201-s93-upgrade-the-gradle-wrapper-from-9-9-2-to/) |
| 261201-u51 | Skip the build-logic TestKit suite in the CI functional-test job on pull requests that cannot affect it | 2026-12-01 | 4f2e907 | [261201-u51-skip-the-build-logic-testkit-suite-in-th](./quick/261201-u51-skip-the-build-logic-testkit-suite-in-th/) |
| 87 | Upload the CI test and Qodana reports on a cancelled (timed-out) job too | 2026-12-01 | b4c0882 | — |
| 85 | Record the 2026-12-01 maintainer comment on AxonFramework#5350 (assigned, #5208 not first) in UP-0018 | 2026-12-01 | d3fb7ab | — |
| 261201-vdf | Stop Renovate from flooding CI with rebases of pull requests it will not automerge | 2026-12-01 | 522e9fa | [261201-vdf-stop-renovate-from-flooding-ci-with-reba](./quick/261201-vdf-stop-renovate-from-flooding-ci-with-reba/) |
| 261201-vss | Prepare the upstream pull request for UP-0018 (AxonIQ/AxonFramework#5350), steps 1-5 and the draft | 2026-12-01 | 37f5220 | [261201-vss-prepare-the-upstream-pull-request-for-up](./quick/261201-vss-prepare-the-upstream-pull-request-for-up/) |
| 91 | Apply review round 1 wording nits to the UP-0018 pull request draft | 2026-12-01 | 8d288e4 | — |
| 92 | Record the published UP-0018 upstream pull request AxonIQ/AxonFramework#5359 | 2026-12-01 | 2a41c74 | — |
| 93 | Remove the Generated-with line from the UP-0018 draft and record its removal from AxonFramework #5338 and #5359 | 2026-12-01 | 3fc2903 | — |
| 261201-x8d | Raise the Scorecard Security-Policy and Binary-Artifacts checks | 2026-12-02 | fe195f1 | [261201-x8d-raise-the-scorecard-security-policy-and-](./quick/261201-x8d-raise-the-scorecard-security-policy-and-/) |
| 261202-9ls | Enforce the main ruleset for administrators and dismiss stale reviews | 2026-12-02 | 2648ce7 | [261202-9ls-enforce-the-main-ruleset-for-administrat](./quick/261202-9ls-enforce-the-main-ruleset-for-administrat/) |
| 261201-x4k | Parallelise the build-logic TestKit suite (13m25s to 3m41s locally, four forks) | 2026-12-02 | 489aec4 | [261201-x4k-parallelise-the-build-logic-testkit-suit](./quick/261201-x4k-parallelise-the-build-logic-testkit-suit/) |
| 261202-ar2 | Add a feedback and contributing section to the README and a CONTRIBUTING guide | 2026-12-02 | b8c2c6a | [261202-ar2-add-a-feedback-and-contributing-section-](./quick/261202-ar2-add-a-feedback-and-contributing-section-/) |
| 97 | Record the first CI wall time of the four-fork TestKit suite in ADR-0010 | 2026-12-02 | 6def2ea | — |
| 99 | Record the testkit-ci-speedup-gap diagnosis in the ADR-0010 amendment | 2026-12-02 | d59cdaa | — |
| 100 | Add the OpenSSF Best Practices and Scorecard badges to the README | 2026-12-02 | 90e6a1b | — |
| 261202-eop | Include the build-logic TestKit suite in the GSD test gate | 2026-12-02 | 210272a | [261202-eop-include-the-build-logic-testkit-suite-in](./quick/261202-eop-include-the-build-logic-testkit-suite-in/) |
| 261202-dsd | Warm the TestKit fixture dependency cache in CI and drop the JDK 21 fixture daemon | 2026-12-02 | 6570fa4 | [261202-dsd-warm-the-testkit-fixture-dependency-cach](./quick/261202-dsd-warm-the-testkit-fixture-dependency-cach/) |
| 261202-edw | Leave Gradle version freshness to Renovate: switch off the Qodana LatestMinorVersion inspection | 2026-12-02 | ec08369 | [261202-edw-leave-gradle-version-freshness-to-renova](./quick/261202-edw-leave-gradle-version-freshness-to-renova/) |
| 104 | Move the UP-0018 record to fixed-upstream after AxonIQ/AxonFramework#5359 was merged | 2026-12-02 | 256439f | — |
| 261202-ov2 | Balance the TestKit forks, make hangs diagnosable and narrow the mise suite inputs | 2026-12-02 | d2c3096 | [261202-ov2-balance-the-testkit-forks-make-hangs-dia](./quick/261202-ov2-balance-the-testkit-forks-make-hangs-dia/) |
| 261202-eq0 | Rewrite the README lead for a reader coming from Axon 4 aggregates (reader test not passed; finished by 261202-tld) | 2026-12-02 | 1e8c27c | [261202-eq0-rewrite-the-readme-lead-paragraph-for-a-](./quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/) |
| 261202-idv | Make the README lead pass a sound reader test (link-aware verdict norm, corrected points) | 2026-12-02 | 1e8c27c | [261202-idv-make-the-readme-lead-pass-a-sound-reader](./quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/) |
| 261202-jsj | Calibrate the reader-test persona (persona P2 rejected by calibration) | 2026-12-02 | 1e8c27c | [261202-jsj-calibrate-the-reader-test-persona-and-pa](./quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/) |
| 261202-kmv | Find what readers need to accept the DCB name (diagnostic; definition change rejected) | 2026-12-02 | 1e8c27c | [261202-kmv-find-what-readers-need-to-accept-the-dcb](./quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/) |
| 261202-p44 | Name DCB as an established approach with sourced origin in the README lead | 2026-12-02 | 1e8c27c | [261202-p44-name-dcb-as-an-established-approach-in-t](./quick/261202-p44-name-dcb-as-an-established-approach-in-t/) |
| 261202-qiy | Count an unexplained term only on a reader's own missing-definition answer (rejected by calibration) | 2026-12-02 | 1e8c27c | [261202-qiy-count-an-unexplained-term-only-when-the-](./quick/261202-qiy-count-an-unexplained-term-only-when-the-/) |
| 261202-ryw | Let a judge of the reader's follow-up words decide whether an unexplained term counts | 2026-12-02 | 1e8c27c | [261202-ryw-decide-the-missing-definition-count-by-a](./quick/261202-ryw-decide-the-missing-definition-count-by-a/) |
| 261202-tld | Reword the save condition of the README lead in plain terms and pass the reader test | 2026-12-02 | 1e8c27c | [261202-tld-reword-the-save-condition-of-the-readme-](./quick/261202-tld-reword-the-save-condition-of-the-readme-/) |
| 261202-egt | Prepare the upstream pull request for UP-0004 | 2026-12-02 | f168945 | [261202-egt-prepare-the-upstream-pull-request-for-up](./quick/261202-egt-prepare-the-upstream-pull-request-for-up/) |
| 261202-i96 | Fix the review round 1 findings on the UP-0004 upstream pull request | 2026-12-02 | aa59f75 | [261202-i96-fix-the-review-round-1-findings-on-the-u](./quick/261202-i96-fix-the-review-round-1-findings-on-the-u/) |
| 261202-jsh | Fix the review round 2 findings on the UP-0004 upstream pull request | 2026-12-02 | 366c3dc | [261202-jsh-fix-the-review-round-2-findings-on-the-u](./quick/261202-jsh-fix-the-review-round-2-findings-on-the-u/) |
| 261202-ogg | Fix the review round 3 findings on the UP-0004 upstream pull request | 2026-12-02 | 4c57f35 | [261202-ogg-fix-the-review-round-3-findings-on-the-u](./quick/261202-ogg-fix-the-review-round-3-findings-on-the-u/) |
| 261202-pwi | Fix the review round 4 findings on the UP-0004 upstream pull request | 2026-12-02 | 4f2cf17 | [261202-pwi-fix-the-review-round-4-findings-on-the-u](./quick/261202-pwi-fix-the-review-round-4-findings-on-the-u/) |
| 261202-r60 | Measure the tag resolution cost of the UP-0004 branch with JMH and remove the avoidable regression | 2026-12-02 | 924a7f6 | [261202-r60-measure-the-tag-resolution-cost-of-the-u](./quick/261202-r60-measure-the-tag-resolution-cost-of-the-u/) |
| 261202-vo2 | Fix the control review findings on the UP-0004 branch and sync it onto upstream main | 2026-12-04 | b6bcbf1 | [261202-vo2-fix-the-control-review-findings-on-the-u](./quick/261202-vo2-fix-the-control-review-findings-on-the-u/) |
| 261204-i2i | Close the final-review findings on the UP-0004 pull request draft | 2026-12-04 | fa39c3a | [261204-i2i-close-the-final-review-findings-on-the-u](./quick/261204-i2i-close-the-final-review-findings-on-the-u/) |
| 261204-jph | Investigate the Java record tag resolution cost on JDK 25 (stopped: avoidable, proposal for the author) | 2026-12-04 | 750cf62 | [261204-jph-investigate-and-re-measure-the-java-reco](./quick/261204-jph-investigate-and-re-measure-the-java-reco/) |
| 261204-lnm | Draft the upstream issue for AnnotationBasedTagResolver processing a Java record tag twice (record UP-0020) | 2026-12-04 | 3415f8a | [261204-lnm-draft-the-upstream-issue-for-annotationb](./quick/261204-lnm-draft-the-upstream-issue-for-annotationb/) |
| 261204-mdx | Close the independent review findings on the UP-0020 issue draft | 2026-12-04 | e2de6fb | [261204-mdx-close-the-independent-review-findings-on](./quick/261204-mdx-close-the-independent-review-findings-on/) |
| 261204-njn | Rewrite the Wanted Behaviour section of the UP-0020 issue draft into one coherent proposal | 2026-12-04 | 921da62 | [261204-njn-rewrite-the-wanted-behaviour-section-of-](./quick/261204-njn-rewrite-the-wanted-behaviour-section-of-/) |
| 113 | Drop the main timing from the UP-0020 issue draft | 2026-12-04 | cdc3a01 | — |
| 114 | Post UP-0020 upstream as AxonFramework#5372 and record it | 2026-12-04 | 81dc013 | — |
| 261204-oo3 | Update the #5328 pull request text: figure-free, truthful Java record statement, reference AxonFramework#5372 | 2026-12-04 | 1cdc158 | [261204-oo3-update-the-5328-pull-request-text-with-a](./quick/261204-oo3-update-the-5328-pull-request-text-with-a/) |
| 116 | Close the final review findings on the #5328 pull request text | 2026-12-04 | 284306b | — |
| 261204-q3x | Shorten the #5328 pull request body to the seven-part structure with a claim map | 2026-12-04 | 2324001 | [261204-q3x-shorten-the-5328-pull-request-body-in-do](./quick/261204-q3x-shorten-the-5328-pull-request-body-in-do/) |
| 118 | Apply the claim check wording fixes to the shortened #5328 pull request body | 2026-12-04 | 1077f07 | — |
| 119 | Publish the #5328 pull request as AxonIQ/AxonFramework#5374 and record it in UP-0004 | 2026-12-04 | ce6f2aa | — |
| 261204-t8e | Verify the CodeRabbit review findings on AxonIQ/AxonFramework#5374 with probes on head and base | 2026-12-04 | 4dd7efe | [261204-t8e-verify-the-coderabbit-review-findings-on](./quick/261204-t8e-verify-the-coderabbit-review-findings-on/) |
| 121 | Record the UP-0004 change of approach: #5374 to draft, MemberValueResolver proposal on #5328, maintainer-answer correction | 2026-12-05 | fb11d11 | — |
| 261205-cel | Amend the ADR-0009 rationale for flat Gradle project names and decide the tooling regrouping (every project flat) | 2026-12-05 | 8337694 | [261205-cel-amend-the-adr-0009-rationale-for-flat-gr](./quick/261205-cel-amend-the-adr-0009-rationale-for-flat-gr/) |
| 261205-dbi | Move the tooling modules to flat project names as decided in the ADR-0009 amendment | 2026-12-05 | b606ec1 | [261205-dbi-move-the-tooling-modules-to-flat-project](./quick/261205-dbi-move-the-tooling-modules-to-flat-project/) |
| 261205-k9d | Reject testFixtures consumed from production configurations and state the rule in ADR-0010 and CLAUDE.md | 2026-12-05 | b2e8570 | [261205-k9d-reject-testfixtures-consumed-from-produc](./quick/261205-k9d-reject-testfixtures-consumed-from-produc/) |
| 138 | Move the test-fixtures rule to a hand-written Build Rules section of CLAUDE.md | 2026-12-05 | 11c357a | — |
| 139 | Hand the Project Skills section of CLAUDE.md back to generate-claude-md | 2026-12-05 | 11dce00 | — |
| 140 | Record the codebase mapper overrides in the GSD config policy and ADR-0004 | 2026-12-05 | 193bf3b | — |
| 261206-d7h | Amend ADR-0013 with search first for every upstream publication and require a Prior reports section in UP records | 2026-12-06 | a806b70 | [261206-d7h-amend-adr-0013-with-search-first-for-eve](./quick/261206-d7h-amend-adr-0013-with-search-first-for-eve/) |
| 261206-g15 | Draft four GSD generate-claude-md bug reports as UP-0022..UP-0025 | 2026-12-06 | 97b63bb | [261206-g15-draft-four-gsd-generate-claude-md-bug-re](./quick/261206-g15-draft-four-gsd-generate-claude-md-bug-re/) |
| 261206-h9q | Apply the independent review findings to the GSD issue drafts UP-0022..UP-0025 | 2026-12-06 | f4e0ef8 | [261206-h9q-apply-the-independent-review-findings-to](./quick/261206-h9q-apply-the-independent-review-findings-to/) |
| 261206-j1h | Apply the second review and the Claude Code run to the GSD issue drafts UP-0022..UP-0025 | 2026-12-06 | 51057e4 | [261206-j1h-apply-the-second-review-and-the-claude-c](./quick/261206-j1h-apply-the-second-review-and-the-claude-c/) |
| 261206-k2x | Record the publication of UP-0022..UP-0025 in the upstream records and the todo | 2026-12-06 | 6b2844c | [261206-k2x-record-the-publication-of-up-0022-up-002](./quick/261206-k2x-record-the-publication-of-up-0022-up-002/) |
| 261206-l4k | Investigate the second Axon 5.4.2 retry defect and record it as UP-0026 | 2026-12-06 | 6de288a | [261206-l4k-investigate-the-second-axon-5-4-2-retry-](./quick/261206-l4k-investigate-the-second-axon-5-4-2-retry-/) |
| 261206-mwp | Apply the independent review to the UP-0026 issue draft | 2026-12-06 | c233da9 | [261206-mwp-apply-the-independent-review-to-the-up-0](./quick/261206-mwp-apply-the-independent-review-to-the-up-0/) |
| 148 | Record the publication of UP-0026 as AxonIQ/AxonFramework#5379 | 2026-12-06 | 0f82dec | — |
| 261206-nzv | Pin the Claude Code settings schema for the Qodana gate | 2026-12-06 | d4cb1d3 | [261206-nzv-pin-the-claude-code-settings-schema-for-](./quick/261206-nzv-pin-the-claude-code-settings-schema-for-/) |
| 261206-qr3 | Add a local CodeRabbit review to the upstream PR checklist | 2026-12-06 | 11054ec | [261206-qr3-add-a-local-coderabbit-review-to-the-ups](./quick/261206-qr3-add-a-local-coderabbit-review-to-the-ups/) |
| 151 | Close the CodeRabbit GitHub App todo without integrating (gate failed on app permissions) | 2026-12-06 | fff91d7 | — |
| 261206-tuk | Record maintainer confirmation of UP-0022 to UP-0025 | 2026-12-06 | 7ce2f74 | [261206-tuk-record-maintainer-confirmation-of-up-002](./quick/261206-tuk-record-maintainer-confirmation-of-up-002/) |
| 261207-b57 | Record the gsd-core fix pull request in UP-0024 and correct the CodeRabbit procedure | 2026-12-07 | c7c2304 | [261207-b57-record-pr-7075-in-up-0024-and-correct-th](./quick/261207-b57-record-pr-7075-in-up-0024-and-correct-th/) |
| 261207-d05 | Upgrade detekt to 2.0.0-alpha.7 | 2026-12-07 | 73c5074 | [261207-d05-upgrade-detekt-to-2-0-0-alpha-7](./quick/261207-d05-upgrade-detekt-to-2-0-0-alpha-7/) |
| 261207-hwp | Move the lock file maintenance cooldown to mise and switch Gradle lock file maintenance off | 2026-12-07 | 6029a4d | [261207-hwp-move-the-lock-file-maintenance-cooldown-](./quick/261207-hwp-move-the-lock-file-maintenance-cooldown-/) |
| 156 | Record the review response of the UP-0024 fix pull request | 2026-12-07 | efa71f5 | — |
| 157 | Record the 2026-12-07 maintainer replies on UP-0026 (narrowed retry hang, apology, rewritten issue body, competing PR) and UP-0020 (ReflectionUtils suggestion, lost-tag case, PR offer) | 2026-12-07 | fe2ec4d | — |
| 261207-l24 | Prepare and open the upstream fix pull request for UP-0025 (#7040, opened as #7103) | 2026-12-07 | f16bbc4 | [261207-l24-prepare-the-upstream-fix-pull-request-fo](./quick/261207-l24-prepare-the-upstream-fix-pull-request-fo/) |
| 261207-thx | Record UP-0027 and draft the upstream issue: map-codebase never regenerates the instruction file | 2026-12-07 | e31e6c7 | [261207-thx-record-up-0027-and-draft-the-upstream-is](./quick/261207-thx-record-up-0027-and-draft-the-upstream-is/) |
| 261207-uob | Apply independent review 1 and the author's decisions to the UP-0027 draft | 2026-12-07 | ebdedb9 | [261207-uob-apply-independent-review-1-and-the-autho](./quick/261207-uob-apply-independent-review-1-and-the-autho/) |
| 161 | Record the later-mapping limit of --auto and the #7103 body update in UP-0025 | 2026-12-07 | 20304d3 | — |
| 162 | Apply the UP-0027 control review and final check, and record the publication as #7107 | 2026-12-07 | 585eb2c | — |
| 261207-w5k | Upstream fix PR for #7038 (UP-0023): paused for a maintainer question on scope | 2026-12-08 | 95c9b2a | [261207-w5k-prepare-the-upstream-fix-pull-request-fo](./quick/261207-w5k-prepare-the-upstream-fix-pull-request-fo/) |
| 261208-9r4 | #7038 scope comment and UP-0028 issue (#7119) posted | 2026-12-08 | 2519037 | [261208-9r4-draft-review-and-present-for-approval-th](./quick/261208-9r4-draft-review-and-present-for-approval-th/) |
| 261208-br8 | Amend ADR-0013 with the upstream lessons of 2026-12-04..08; correct UP-0024 CodeRabbit versions | 2026-12-08 | 0abc25f | [261208-br8-amend-adr-0013-with-the-upstream-lessons](./quick/261208-br8-amend-adr-0013-with-the-upstream-lessons/) |
| 166 | Record the publication of the UP-0004 Kotlin tag resolver pull request #5387 and the closing of draft #5374 (2026-12-08) | 2026-12-08 | 0366820 | — |
| 261208-dao | Prepare and publish the UP-0004 Kotlin tag resolver pull request (#5387, opt-in AnnotationBasedKotlinTagResolver) and close draft #5374 | 2026-12-08 | 0366820 | [261208-dao-prepare-the-new-upstream-pull-request-fo](./quick/261208-dao-prepare-the-new-upstream-pull-request-fo/) |
| 168 | Record the publication of the #5387 CodeRabbit review response in UP-0004 (2026-12-08) | 2026-12-08 | efee3dc | — |
| 261208-p44 | Answer the CodeRabbit review of the UP-0004 pull request #5387: delegate-field fix, conflict-check note, replies, body edit | 2026-12-08 | efee3dc | [261208-p44-address-the-coderabbit-review-of-the-up-](./quick/261208-p44-address-the-coderabbit-review-of-the-up-/) |
| 170 | Reword the UP-0004 marker of KotlinTagResolver: only payload tagging is replaced upstream, the D-10 idempotency tag stays | 2026-12-08 | c6c7abb | — |
| 261208-syf | Answer the second CodeRabbit review of the UP-0004 pull request | 2026-12-08 | 0513df4 | [261208-syf-answer-the-second-coderabbit-review-of-t](./quick/261208-syf-answer-the-second-coderabbit-review-of-t/) |
| 172 | Record the publication of the second UP-0004 CodeRabbit review response | 2026-12-08 | 1915f5c | — |
| 261208-uli | Prepare and open the upstream fix pull request for UP-0022 (#7037, opened as #7127) | 2026-12-09 | 3ac35a4 | [261208-uli-prepare-the-upstream-fix-pull-request-fo](./quick/261208-uli-prepare-the-upstream-fix-pull-request-fo/) |
| 261209-bsk | Record UP-0029 and post the upstream issue for the generate-claude-md special output target hang (#7129) | 2026-12-09 | eafffa7 | [261209-bsk-record-up-and-draft-upstream-issue-gener](./quick/261209-bsk-record-up-and-draft-upstream-issue-gener/) |
| 261209-dhs | Turn off the Renovate stability status check on Docker digest updates, keeping the cooldown (UP-0030) | 2026-12-09 | 4f9583c | [261209-dhs-fix-the-renovate-cooldown-status-check-f](./quick/261209-dhs-fix-the-renovate-cooldown-status-check-f/) |
| 261209-e08 | Rework and republish the append observer pull request per the independent review (UP-0001) | 2026-12-09 | 45c03cd | [261209-e08-rework-upstream-pr-5338-per-the-independ](./quick/261209-e08-rework-upstream-pr-5338-per-the-independ/) |
| 177 | Record the rollback-side CodeRabbit finding on the append observer pull request and the extended question 4 (UP-0001) | 2026-12-09 | 338d1ab | — |
| 261209-kz2 | Update UP-0021, UP-0026 and UP-0004 after the upstream changes of 2026-12-08 | 2026-12-09 | 92b0d78 | [261209-kz2-update-up-0021-up-0026-and-up-0004-after](./quick/261209-kz2-update-up-0021-up-0026-and-up-0004-after/) |
| 261209-pov | Upgrade Kotlin to 2.5.0 and resolve the destructuring Qodana findings | 2026-12-09 | 5daaa503 | [261209-pov-upgrade-kotlin-to-2-5-0-and-resolve-the-](./quick/261209-pov-upgrade-kotlin-to-2-5-0-and-resolve-the-/) |
| 261209-sfx | Prepare the upstream fix pull request for AxonFramework issue 5372 (UP-0020) | 2026-12-10 | 08d7ba97 | [261209-sfx-prepare-the-upstream-fix-pull-request-fo](./quick/261209-sfx-prepare-the-upstream-fix-pull-request-fo/) |
| 261210-85i | Respond to the first CodeRabbit review of upstream PR 5392 (UP-0020) | 2026-12-10 | 9cc27916 | [261210-85i-respond-to-the-first-coderabbit-review-o](./quick/261210-85i-respond-to-the-first-coderabbit-review-o/) |
| 182 | Record the publication of both CodeRabbit responses on upstream PR 5392 (UP-0020) | 2026-12-10 | 96914e17 | — |
| 261210-aq6 | Adopt a vetted backend batch of agent skills from Kotlin/kotlin-backend-agent-skills (two kept after review) | 2026-12-10 | bdd5710c | [261210-aq6-adopt-a-vetted-backend-batch-of-agent-sk](./quick/261210-aq6-adopt-a-vetted-backend-batch-of-agent-sk/) |
| 261210-fuf | Make Codex the default cross-AI reviewer of GSD and document the review mechanisms | 2026-12-10 | 8bcf4534 | [261210-fuf-make-codex-the-default-cross-ai-reviewer](./quick/261210-fuf-make-codex-the-default-cross-ai-reviewer/) |
| 261210-jq8 | Audit the project memory into procedures (CLAUDE.md Working Rules, upstream-contribution and orchestrate-gsd skills, scripts/lint.sh) and add the reconcile-knowledge skill and ship:pre capability | 2026-12-10 | df27ac94 | [261210-jq8-audit-the-project-memory-into-procedures](./quick/261210-jq8-audit-the-project-memory-into-procedures/) |
| 186 | UP-0020: record the maintainer triage of upstream PR 5392 and keep only the CLA requirement in the records | 2026-12-10 | 95b33726 | — |
| 261210-sdr | Review upstream PR 5387 on its own merits and prepare the dependency comments | 2026-12-11 | 729bd1ab | [261210-sdr-review-upstream-pr-5387-on-its-own-merit](./quick/261210-sdr-review-upstream-pr-5387-on-its-own-merit/) |
| 188 | Record the dispatchTarget probe as an adaptation item of UP-0004 and the Qodana fixture acceptance | 2026-12-11 | 84587966 | — |
| 261211-axc | Record the 5387 publication and answer the third CodeRabbit review of 5387 | 2026-12-11 | a723e127 | [261211-axc-record-the-5387-publication-and-answer-t](./quick/261211-axc-record-the-5387-publication-and-answer-t/) |
| 190 | Record the publication of the answer to the third CodeRabbit review of 5387 | 2026-12-11 | ee1517e5 | — |
| 261211-fxe | Answer the fourth CodeRabbit review of 5387 (old keys of wrapped maps) | 2026-12-11 | 2b612a74 | [261211-fxe-answer-the-fourth-coderabbit-review-of-5](./quick/261211-fxe-answer-the-fourth-coderabbit-review-of-5/) |
| 192 | Record the publication of the answer to the fourth CodeRabbit review of 5387 | 2026-12-11 | f064c06b | — |
| 261211-k1a | Fix the race between the Scorecard and Gradle wrapper validation workflows on pushes to main | 2026-12-11 | 57d22842 | [261211-k1a-fix-the-race-between-the-scorecard-and-g](./quick/261211-k1a-fix-the-race-between-the-scorecard-and-g/) |
| 194 | Record the passed post-merge Scorecard check of 261211-k1a | 2026-12-11 | c358b16c | — |
| 261211-mho | Isolate the environment of the shell tests that run CI scripts and enforce it in the shell-tests lint step | 2026-12-11 | 9988813f | [261211-mho-isolate-the-environment-of-the-shell-tes](./quick/261211-mho-isolate-the-environment-of-the-shell-tes/) |
| 196 | Record UP-0031: the GSD plan checker reports a tracer task as an invalid task type | 2026-12-11 | 08b12af4 | — |
| 197 | Record the publication of UP-0031 as open-gsd/gsd-core#7162 | 2026-12-11 | cfd7ba76 | — |
| 261211-q1r | Amend the upstream and orchestration process rules: bounded contract of upstream fixes, plain upstream issue texts, re-verification after late changes and the tracer false positive | 2026-12-11 | b7c5b646 | [261211-q1r-amend-the-upstream-and-orchestration-pro](./quick/261211-q1r-amend-the-upstream-and-orchestration-pro/) |
| 199 | Close the done todos on the GSD 1.24.0 update and the generate-claude-md upstream report | 2026-12-11 | 548784e7 | — |
| 261211-slz | Probe matrix of the AnnotationBasedTagResolver gray zones and the UP-0032 record for a descriptive contract proposal | 2026-12-11 | 35015614 | [261211-slz-probe-matrix-of-the-annotationbasedtagre](./quick/261211-slz-probe-matrix-of-the-annotationbasedtagre/) |
| 201 | Record the approved forum post of UP-0032 and classify two behaviours as indirect | 2026-12-11 | 3a7cb683 | — |
| 202 | Record the publication of UP-0032 as forum topic 6865 | 2026-12-11 | ba63bcd2 | — |
| 203 | Record the smcvb reply on the review order of #5392 and #5387 (UP-0020, UP-0004) and the community reply on forum topic 6865 (UP-0032) | 2026-12-12 | 6b65016d | — |
| 261212-e7v | Add a writing skill for texts people read and a reader role in the reviews | 2026-12-12 | 1a744d1f | [261212-e7v-add-a-writing-skill-for-texts-people-rea](./quick/261212-e7v-add-a-writing-skill-for-texts-people-rea/) |
| 261212-hgg | Identifier rules as ArchUnit checks over compiled classes, and inParallel waits against one deadline | 2026-12-12 | b832a239 | .planning/quick/261212-hgg-do-the-todo-planning-todos-pending-2026-11-30-replace-identi |
| 261212-hgh | Lint step latin-script flags letters outside the Latin script, with a governed allowlist | 2026-12-12 | f30955f0 | .planning/quick/261212-hgh-do-the-todo-planning-todos-pending-2026-12-10-add-a-lint-ste |
| 261212-hgi | Reproduce gsd query commit with file deletions: holds for check-todos, recorded as UP-0033 | 2026-12-12 | 3d943a3d | .planning/quick/261212-hgi-do-the-todo-planning-todos-pending-2026-12-10-check-whether |
| 261212-sq7 | Fix the flaky InParallelTest that fails CI on main | 2026-12-12 | 66f9006e | [261212-sq7-fix-the-flaky-inparalleltest-that-fails-](./quick/261212-sq7-fix-the-flaky-inparalleltest-that-fails-/) |
| 261212-qvx | Turn the reader gate into a check of the narrative (dropped: calibration failed) | 2026-12-12 | b7b4a865 | [261212-qvx-turn-the-reader-gate-into-a-check-of-the](./quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/) |
| 261212-vcw | Remove the model-judged reader checks | 2026-12-12 | b7b4a865 | [261212-vcw-remove-the-model-judged-reader-checks](./quick/261212-vcw-remove-the-model-judged-reader-checks/) |
| 261213-dt2 | Record the upstream events of 2026-12-12 and 2026-12-13 in seven UP records | 2026-12-13 | 01f9e1b2 | [261213-dt2-record-the-upstream-events-of-2026-12-12](./quick/261213-dt2-record-the-upstream-events-of-2026-12-12/) |
| 261213-f7c | Answer the review of the #7040 fix pull request (UP-0025) | 2026-12-13 | 747754c0 | [261213-f7c-answer-the-review-of-the-7040-fix-pull-r](./quick/261213-f7c-answer-the-review-of-the-7040-fix-pull-r/) |
| 261213-prv | Research an unambiguous way to edit the GSD-managed CLAUDE.md (UP-0034, upstream #7206) | 2026-12-13 | c76e910f | [261213-prv-research-an-unambiguous-way-to-edit-the-](./quick/261213-prv-research-an-unambiguous-way-to-edit-the-/) |
| 261213-sp9 | Regenerate CLAUDE.md and gate its GSD-managed sections in lint and CI (part A) | 2026-12-13 | 3e94efb6 | [261213-sp9-add-a-local-gate-against-edits-inside-th](./quick/261213-sp9-add-a-local-gate-against-edits-inside-th/) |
| 261213-v8a | Deny agent edits inside the generated CLAUDE.md sections, ADR-0028 and the upstream records (part B) | 2026-12-13 | 5f10ec4f | [261213-v8a-claude-md-managed-section-gate-part-b-de](./quick/261213-v8a-claude-md-managed-section-gate-part-b-de/) |
| 261213-wqa | Fix the compiler errors in detekt's analysis (Kotlin version alignment) and fail detekt tasks that report compiler errors | 2026-12-14 | 2e6f5466 | [261213-wqa-fix-the-compiler-errors-in-detekt-s-anal](./quick/261213-wqa-fix-the-compiler-errors-in-detekt-s-anal/) |
| 217 | Update the label sync to ghaction-github-labeler v7 (files input, no checkout, self-triggering dry run) | 2026-12-14 | cdfd5b3b | — |
| 261214-ad2 | Prepare an upstream contribution to detekt for the missing Kotlin language/API version fallback (UP-0035), unpublished | 2026-12-14 | 014140c3 | [261214-ad2-prepare-an-upstream-contribution-to-dete](./quick/261214-ad2-prepare-an-upstream-contribution-to-dete/) |
| 261214-nzr | Run fresh-agent reviews on Opus by default: the reader-pass command uses --model opus and docs/tooling.md Reviews states the model rule | 2026-12-14 | 871c6906 | [261214-nzr-do-the-todo-planning-todos-pending-2026-12-14-run-fresh-agen](./quick/261214-nzr-do-the-todo-planning-todos-pending-2026-12-14-run-fresh-agen/) |
| 261214-nzs | Teach writing-for-readers the detail tree (about 5-7 points per level) and make the skill self-contained, with no links to other documents | 2026-12-14 | 669568f4 | [261214-nzs-do-the-todo-planning-todos-pending-2026-12-14-teach-writing](./quick/261214-nzs-do-the-todo-planning-todos-pending-2026-12-14-teach-writing/) |
| 261214-nzt | Record in orchestrate-gsd the governance rerun after the label and turning auto-merge off before a further push | 2026-12-14 | 23747daf | [261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi](./quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi/) |
| 261214-ssv | Write ADR-0029 on low coupling and high cohesion, add the link-cycles lint step, audit every skill, ADR, template and docs/tooling.md | 2026-12-15 | bcde0039 | [261214-ssv-write-adr-0029-on-low-coupling-and-high-](./quick/261214-ssv-write-adr-0029-on-low-coupling-and-high-/) |
| 223 | Add the Simplest first working rule and file the Astra 6.3 versus Sol 6.2 reviewer comparison | 2026-12-15 | 9e884e00 | — |
| 261215-8yf | Rework detekt PR 9993 (UP-0035) to the simplest fix and draft the reply to the maintainer | 2026-12-15 | 5dbfc456 | [261215-8yf-rework-detekt-pr-9993-up-0035-to-the-sim](./quick/261215-8yf-rework-detekt-pr-9993-up-0035-to-the-sim/) |
| 225 | Restore the reading order of the version conventions in the detekt PR 9993 fix | 2026-12-15 | 1ea82d95 | — |
| 226 | Rename the detekt range check to the plugin's own terms (isSupportedLanguageVersion) | 2026-12-15 | df5c3a4d | — |
| 227 | Simplify detekt PR 9993 to the plain KotlinVersion.DEFAULT fallback (author decision) and file the CLI error follow-up | 2026-12-15 | 9af536db | — |
| 261215-fy2 | Compare Astra 6.3 and Sol 6.2 as the independent Codex reviewer (keep Sol) | 2026-12-15 | 55268f40 | [261215-fy2-compare-astra-6-3-and-sol-6-2-as-the-ind](./quick/261215-fy2-compare-astra-6-3-and-sol-6-2-as-the-ind/) |
| 229 | Name the Codex CLI input limit in docs/tooling.md and close the Astra versus Sol todo | 2026-12-15 | 3b3cdf3d | — |
| 261215-i6i | Route the phase 1-3 learnings on testing into TESTING.md | 2026-12-15 | 0f195086 | .planning/quick/261215-i6i-route-the-learnings-of-phases-1-3-whose-route-to-line-names |
| 261215-i6j | Route the phase 1-3 learnings into CONVENTIONS, STACK, STRUCTURE and CONCERNS and file three todos | 2026-12-15 | e8c04eed | .planning/quick/261215-i6j-route-the-learnings-of-phases-1-3-whose-route-to-line-names |
| 261215-i6k | Route the phase 1-3 learnings into docs/tooling.md, the templates and ADR-0001, 0011 and 0020 | 2026-12-15 | cfb40b57 | .planning/quick/261215-i6k-route-the-learnings-of-phases-1-3-whose-route-to-line-names |
| 261215-i6l | Route the phase 1-3 learnings into the skills and the hand-written rules of CLAUDE.md | 2026-12-15 | 86559b7f | .planning/quick/261215-i6l-route-the-learnings-of-phases-1-3-whose-route-to-line-names |
| 234 | Name how GSD and its capabilities work in a linked worktree and forbid git stash | 2026-12-15 | ddf467ed | — |
| 235 | Remove the 120 routed learnings from the phase 1-3 LEARNINGS.md files | 2026-12-15 | de6d1c40 | — |
| 236 | Route the governed-path learnings: the cost of a governed entry, the Renovate anchors and spike compose files, and repointed boundary cases | 2026-12-15 | 8d25abfa | — |
| 237 | Route the phase ADR numbering rule into the DOC-03 row of ROADMAP.md | 2026-12-15 | a1b5017c | — |
| 238 | Remove the governed-path learnings and close the routing todo of phases 1-3 | 2026-12-15 | fe856375 | — |
| 261215-vhm | Keep only the skill's own rules in writing-for-readers | 2026-12-15 | 0242ac32 | [261215-vhm-keep-only-the-skill-s-own-rules-in-writi](./quick/261215-vhm-keep-only-the-skill-s-own-rules-in-writi/) |
| 261216-ano | Split the publication process and the dependency-update advisory out of ADR-0013 into ADR-0030 and ADR-0031 | 2026-12-16 | 25f911be | [261216-ano-make-adr-0013-follow-adr-0029](./quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-anp | Move the knowledge-reconciliation decision out of ADR-0004 into ADR-0032 | 2026-12-16 | 83e399f8 | [261216-anp-make-adr-0004-follow-adr-0029](./quick/261216-anp-make-adr-0004-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-anq | Move the CI execution of the build-logic TestKit suite out of ADR-0010 into ADR-0033 | 2026-12-16 | 4097e35e | [261216-anq-make-adr-0010-follow-adr-0029](./quick/261216-anq-make-adr-0010-follow-adr-0029-rule-1-item-only-todo-planning/) |
| 261216-anr | Split the doctor out of ADR-0011 into ADR-0034 | 2026-12-16 | a50872f3 | [261216-anr-make-adr-0011-follow-adr-0029](./quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/) |
| 261216-ans | Move the detekt rule set and the stale-suppression gate out of ADR-0018 into ADR-0035 | 2026-12-16 | 0a60b2f5 | [261216-ans-make-adr-0018-follow-adr-0029](./quick/261216-ans-make-adr-0018-follow-adr-0029-todo-planning-todos-pending-20/) |
| 240 | Record the #7206 ruling and the follow-up issue #7219 in UP-0034 | 2026-12-16 | fa4f1566 | — |
| 261216-doa | Move the lint-script parity decision out of ADR-0001 into ADR-0036 | 2026-12-16 | 5f9d5ebc | [261216-doa-make-adr-0001-follow-adr-0029](./quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-dob | Move the main ruleset settings out of ADR-0003 into ADR-0037 | 2026-12-16 | 25396e6b | [261216-dob-make-adr-0003-follow-adr-0029](./quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-doc | Move the contracts framework policy out of ADR-0009 into ADR-0038 | 2026-12-16 | 2fe39892 | [261216-doc-make-adr-0009-follow-adr-0029](./quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-dod | Split the course-name normalisation out of ADR-0022 into ADR-0039 | 2026-12-16 | 057e8d28 | [261216-dod-make-adr-0022-follow-adr-0029](./quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-gi1 | Repoint the citations made stale by the ADR-0029 batch 2 splits to ADR-0036 to ADR-0039 | 2026-12-16 | 1a4465c5 | [261216-gi1-repoint-the-citations-that-the-adr-0029-](./quick/261216-gi1-repoint-the-citations-that-the-adr-0029-/) |
| 261216-k8v | Make ADR-0006 follow ADR-0029: capture only, retries cite ADR-0024, creation-slice rule moves to ADR-0026 | 2026-12-16 | 25c937c2 | [261216-k8v-make-adr-0006-follow-adr-0029](./quick/261216-k8v-make-adr-0006-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-k8w | Move the message naming and versioning rule out of ADR-0007 into ADR-0042 | 2026-12-16 | a467e441 | [261216-k8w-make-adr-0007-follow-adr-0029](./quick/261216-k8w-make-adr-0007-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-k8x | Make ADR-0020 cite ADR-0026 for the type restriction | 2026-12-16 | ae01768a | [261216-k8x-make-adr-0020-follow-adr-0029](./quick/261216-k8x-make-adr-0020-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-k8y | Move the interim placement of the project skills out of ADR-0014 into ADR-0043 | 2026-12-16 | c28e18e1 | [261216-k8y-make-adr-0014-follow-adr-0029](./quick/261216-k8y-make-adr-0014-follow-adr-0029-todo-planning-todos-pending-20/) |
| 261216-k8z | Move the workflow hardening rules out of ADR-0001 into ADR-0040 | 2026-12-16 | 5bd1d91d | [261216-k8z-split-the-workflow-hardening-](./quick/261216-k8z-split-the-workflow-hardening-amendment-out-of-adr-0001-todo/) |
| 261216-k90 | Move the governed-list scope out of ADR-0003 into ADR-0041 | 2026-12-16 | 8caeb3b8 | [261216-k90-split-the-governed-list-scope](./quick/261216-k90-split-the-governed-list-scope-out-of-adr-0003-todo-planning/) |
| 261216-l5e | Repoint the citations made stale by the ADR-0029 batch 3 splits and add the stop-commands form to ADR-0040 | 2026-12-16 | 91f77b3a | [261216-l5e-repoint-the-citations-made-stale-by-the-](./quick/261216-l5e-repoint-the-citations-made-stale-by-the-/) |
| 261216-ned | Give the rules for every text people read their own ADR (ADR-0044) | 2026-12-16 | fcb035be | [261216-ned-give-the-rules-for-every-text](./quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/) |
| 261216-nee | Make docs/tooling.md follow ADR-0029 | 2026-12-16 | 0892e130 | [261216-nee-make-docs-tooling-md-follow-a](./quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/) |
| 261216-nef | Make the upstream-contribution skill follow ADR-0029 | 2026-12-16 | 0d717462 | [261216-nef-make-the-upstream-contributio](./quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/) |
| 261216-neg | Make the reconcile-knowledge skill follow ADR-0029 | 2026-12-16 | a4aae2ce | [261216-neg-make-the-reconcile-knowledge-](./quick/261216-neg-make-the-reconcile-knowledge-skill-follow-adr-0029-todo-plan/) |
| 261216-neh | Make the upstream-issue and upstream-record templates follow ADR-0029 | 2026-12-16 | e9b18f60 | [261216-neh-make-the-upstream-issue-and-u](./quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow/) |
| 261216-nei | Make the hand-written part of .claude/CLAUDE.md follow ADR-0029 | 2026-12-16 | 7cddfae4 | [261216-nei-make-the-hand-written-part-of](./quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/) |
| 261216-nej | Make config/vale/README.md follow ADR-0029 | 2026-12-16 | 65b178a2 | [261216-nej-make-config-vale-readme-md-fo](./quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/) |
| 261216-nek | Remove the copies of ADR-0037 and ADR-0039 rules | 2026-12-16 | 36db353a | [261216-nek-remove-the-copies-of-adr-0037](./quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/) |
| 261216-nel | Repoint the remaining ADR-0013 citations to ADR-0030, ADR-0031 and ADR-0044 | 2026-12-16 | d320f921 | [261216-nel-repoint-the-remaining-citatio](./quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/) |
| 261216-poq | Submit the Gradle dependency graph for vulnerability alerts (ADR-0045) | 2026-12-17 | 0a1977b6 | [261216-poq-submit-the-gradle-dependency-graph-for-v](./quick/261216-poq-submit-the-gradle-dependency-graph-for-v/) |
| 261217-cas | Fix the transitive Guava alert and record how transitive alerts are fixed (ADR-0045) | 2026-12-17 | 9a34d155 | [261217-cas-fix-the-first-dependabot-alert-transitiv](./quick/261217-cas-fix-the-first-dependabot-alert-transitiv/) |
| 261217-e8o | Upgrade Axon Framework and Axoniq Framework to 5.4.3 and lift the UP-0021 hold | 2026-12-17 | 5b5f699b | [261217-e8o-upgrade-axon-framework-and-axoniq-framew](./quick/261217-e8o-upgrade-axon-framework-and-axoniq-framew/) |
| 261217-hbb | Stop the build-logic functional-test job from failing for good when Maven Central answers 429 | 2026-12-17 | 70e9f302 | [261217-hbb-stop-the-build-logic-functional-test-job](./quick/261217-hbb-stop-the-build-logic-functional-test-job/) |
| 261217-kez | Make the dependency-conflict-resolver, spike-findings and spring-context-di-reasoning skills follow ADR-0029 | 2026-12-18 | a1e16ffa | .planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr |
| 261217-kf0 | Cite the owners for the leftover copies of batch 4 | 2026-12-18 | 593f3629 | .planning/quick/261217-kf0-cite-the-owners-for-the-leftover-copies-of-batch-4-todo-plan |
| 261217-kf4 | Remove the reconcile-knowledge copies outside the skill | 2026-12-18 | 74e31b48 | .planning/quick/261217-kf4-remove-the-reconcile-knowledge-copies-outside-the-skill-todo |
| 261217-kf5 | Cite ADR-0015 for the hook coverage in ADR-0003 | 2026-12-18 | 9a6e4eb6 | .planning/quick/261217-kf5-cite-adr-0015-for-the-hook-coverage-in-adr-0003-todo-plannin |
| 261217-kf6 | Add writing-for-readers to the agent-skills mapping of ADR-0004 | 2026-12-18 | 48c734a2 | .planning/quick/261217-kf6-add-writing-for-readers-to-the-agent-skills-mapping-of-adr-0 |
| 261217-kf2 | Make the Key Decisions of PROJECT.md and the ADR template cite owners | 2026-12-18 | c33362c3 | .planning/quick/261217-kf2-make-the-key-decisions-of-planning-project-md-and-the-adr-te |
| 261217-kf3 | Move the action SHA pinning rule out of ADR-0001 into ADR-0040 | 2026-12-18 | e889b7ed | .planning/quick/261217-kf3-move-the-action-sha-pinning-rule-out-of-adr-0001-todo-planni |
| 261217-key | Make the codebase map follow ADR-0029 with the codebase-map-citations mapper skill and a remap at every phase | 2026-12-18 | d7648649 | .planning/quick/261217-key-make-the-codebase-map-follow-adr-0029-todo-planning-todos-pe |
| 261217-kf1 | Give the rules that only docs/tooling.md states an owner, and state the one-run rule in ADR-0034 | 2026-12-18 | d2ccd56c | .planning/quick/261217-kf1-give-the-rules-that-only-docs-tooling-md-states-an-owner-and |
| 261218-k0p | Answer the 2026-12-17 reviews of #5392, #5387 and #4995, take the protected hook as the direction of #5387 and reply in forum topic 6865 | 2026-12-18 | 8ff34d02 | [261218-k0p-answer-the-2026-12-17-reviews-of-mateusz](./quick/261218-k0p-answer-the-2026-12-17-reviews-of-mateusz/) |
| 281 | Record the CodeRabbit round of 2026-12-18 on the Axon pull requests (UP-0004, UP-0020) and a third-party forum question (UP-0006) | 2026-12-18 | 7d26354c | — |
| 261218-ts2 | Review the dependencies a pull request brings with actions/dependency-review-action pinned by SHA, find how it sees the Gradle graph of a pull request without a write token for forks, and extend ADR-0045 with both open questions (todo .planning/todos/pending/2026-12-17-review-the-dependencies-a-pull-request-brings.md) | 2026-12-18 | 7a1f0c4c | .planning/quick/261218-ts2-review-the-dependencies-a-pull-request-brings-with-actions-d |
| 261218-ts3 | Reconcile the undeclared unattributed-changes parameter of the live main ruleset with .github/rulesets/main.json or ADR-0037, and fix the drift check if it compares only declared keys; applying a ruleset to GitHub waits for the author's approval (todo .planning/todos/pending/2026-12-16-reconcile-the-unattributed-changes-approval-of-the-live-ruleset.md) | 2026-12-18 | a842f646 | .planning/quick/261218-ts3-reconcile-the-undeclared-unattributed-changes-parameter-of-t |
| 261218-ts4 | Cite ADR-0013 for the product key in the upstream-record template (todo .planning/todos/pending/2026-12-18-cite-adr-0013-for-the-product-key-in-the-upstream-record-tem.md) | 2026-12-18 | 54a803d5 | .planning/quick/261218-ts4-cite-adr-0013-for-the-product-key-in-the-upstream-record-tem |
| 261218-ts5 | Cite ADR-0044 for the length rule in the writing-for-readers skill (todo .planning/todos/pending/2026-12-18-cite-adr-0044-for-the-length-rule-in-the-writing-for-readers.md) | 2026-12-18 | 2a945f9f | .planning/quick/261218-ts5-cite-adr-0044-for-the-length-rule-in-the-writing-for-readers |
| 261218-ts6 | Cite ADR-0036 for what lint.sh runs in the contributing guide, a governed path (todo .planning/todos/pending/2026-12-18-cite-adr-0036-for-what-lint-sh-runs-in-the-contributing-guid.md) | 2026-12-18 | 7d9f6f18 | .planning/quick/261218-ts6-cite-adr-0036-for-what-lint-sh-runs-in-the-contributing-guid |
| 261218-ts7 | Give the zizmor token rule one owner in ADR-0036 and reduce the copies in docs/tooling.md, scripts/lint.sh and ci.yml to pointers (todo .planning/todos/pending/2026-12-18-give-the-zizmor-token-rule-one-owner.md) | 2026-12-18 | f9d0e809 | .planning/quick/261218-ts7-give-the-zizmor-token-rule-one-owner-in-adr-0036-and-reduce |
| 261218-ts8 | Make the remaining Key Decisions rows of .planning/PROJECT.md cite their owners (todo .planning/todos/pending/2026-12-18-make-the-remaining-key-decisions-rows-cite-their-owners.md) | 2026-12-18 | 8ca0f213 | .planning/quick/261218-ts8-make-the-remaining-key-decisions-rows-of-planning-project-md |
| 261218-ts9 | Check the ADR-0044 glosses in the upstream-contribution skill and docs/tooling.md and keep only those that name the rule (todo .planning/todos/pending/2026-12-18-check-the-adr-0044-glosses-in-upstream-contribution-and-the.md) | 2026-12-18 | 14fbd997 | .planning/quick/261218-ts9-check-the-adr-0044-glosses-in-the-upstream-contribution-skil |
| 261218-ts1 | Name CI jobs in one style: state the job-naming rule in its owner ADR and rename the imperative job names, after checking that nothing refers to a job by its display name (todo .planning/todos/pending/2026-12-17-name-ci-jobs-in-one-style.md) | 2026-12-18 | 5f180629 | .planning/quick/261218-ts1-name-ci-jobs-in-one-style-state-the-job-naming-rule-in-its-o |
| 291 | Add the working rule on operating a tool to .claude/CLAUDE.md and drop the auto-memory it replaces | 2026-12-19 | 7e6df541 | — |
| 261219-a3b | Give the rule copies found by quick batch 6 one owner each (ADR-0029) | 2026-12-19 | 6ee84ddf | [261219-a3b-give-the-rule-copies-found-by-quick-batc](./quick/261219-a3b-give-the-rule-copies-found-by-quick-batc/) |
| 293 | Give the coupling and cohesion working rule its trigger | 2026-12-19 | 1ffeb130 | — |
| 261219-bp9 | Make low coupling and high cohesion apply to every agent in every kind of work and to program code (ADR-0029, package ring rule) | 2026-12-19 | 2962c848 | .planning/quick/261219-bp9-make-low-coupling-and-high-cohesion-apply-to-every-agent-in |
| 261219-bpa | Bound and retry the pull of the Qodana image (ADR-0018) | 2026-12-19 | d48d119d | .planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo |
| 261219-f42 | Record the documentation boundary between people and agents (ADR-0048, CONTRIBUTING) | 2026-12-19 | c30a3694 | [261219-f42-record-the-documentation-boundary-betwee](./quick/261219-f42-record-the-documentation-boundary-betwee/) |
| 261219-gtk | Move the review procedures of the tooling page into skills (independent-reviews) | 2026-12-19 | 83c03a72 | .planning/quick/261219-gtk-move-the-agent-procedures-of-docs-tooling-md-sections-review |
| 261219-gtl | Move the update procedures of the tooling page into skills (update-dependencies) | 2026-12-19 | f05a5cdc | .planning/quick/261219-gtl-move-the-agent-procedures-of-docs-tooling-md-sections-gsd-up |
| 261219-gtm | Move the GSD configuration-change steps from ADR-0004 into orchestrate-gsd | 2026-12-19 | 38245cc4 | .planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co |
| 261219-gto | Move the Agent Git Workflow from CLAUDE.md into orchestrate-gsd | 2026-12-19 | 79dcacdc | .planning/quick/261219-gto-move-the-agent-git-workflow-procedure-out-of-the-hand-writte |
| 261219-gtp | Add the skill for completing a hand-made pull request | 2026-12-19 | d29c40f1 | .planning/quick/261219-gtp-add-a-project-skill-for-completing-a-hand-made-pull-request |
| 261219-gtn | Move the publication steps of ADR-0030 into skills | 2026-12-19 | 23a02f31 | .planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre |
| 261219-kdq | Widen the untrusted-data rule of ADR-0048 to every pull request from outside | 2026-12-19 | e6f91e75 | [261219-kdq-widen-the-untrusted-data-rule-of-adr-004](./quick/261219-kdq-widen-the-untrusted-data-rule-of-adr-004/) |
| 304 | Name the outside pull request rule in ADR-0043 and the contributing guide | 2026-12-19 | 707c54c1 | — |
| 261219-p71 | Move the agent procedures of the Renovate pull request notes into the update-dependencies skill | 2026-12-19 | f138d165 | .planning/quick/261219-p71-move-the-agent-procedures-of-the-renovate-pull-request-notes |
| 261219-p72 | Move the update procedures of the vendored copies into the update-dependencies skill | 2026-12-19 | 34f3cfc2 | .planning/quick/261219-p72-move-the-update-procedures-of-the-vendored-copies-into-the-u |
| 261219-p73 | Move the last agent procedures into skills and close the ADR-0048 follow-up todo | 2026-12-19 | 06d8b464 | .planning/quick/261219-p73-move-the-last-agent-procedures-into-skills-and-close-the-tod |
| 261219-syb | Amend ADR-0029 with a naming question, whole-artifact review and a second audit | 2026-12-19 | 78df99a6 | [261219-syb-amend-adr-0029-with-a-naming-question-an](./quick/261219-syb-amend-adr-0029-with-a-naming-question-an/) |
| 261219-u5s | Let every reviewing agent answer the ADR-0029 questions about whole artifacts | 2026-12-19 | 493dd13b | [261219-u5s-let-every-reviewing-agent-answer-the-adr](./quick/261219-u5s-let-every-reviewing-agent-answer-the-adr/) |
| 261220-b9r | Fix the twenty defects found by the ADR-0029 audit | 2026-12-20 | 4f96272b | [261220-b9r-fix-the-twenty-defects-found-by-the-adr-](./quick/261220-b9r-fix-the-twenty-defects-found-by-the-adr-/) |
| 311 | ADR-0029: file a copied piece of knowledge as one todo at its owner | 2026-12-20 | 9937d605 | — |
| 312 | Skip Spring Boot 4.2.0 in Renovate and wait for 4.2.1 | 2026-12-20 | 81b96916 | — |
| 261220-ovo | Make validation, the cheaper plan checker and the Renovate note rule permanent | 2026-12-20 | e28d2bea | [261220-ovo-make-validation-the-cheaper-plan-checker](./quick/261220-ovo-make-validation-the-cheaper-plan-checker/) |
| 314 | Record UP-0036, the upstream request for a default --validate in quick tasks (open-gsd/gsd-core#7297) | 2026-12-20 | a025340e | — |
| 261220-rqq | Survey agent skills, part 1: selection criteria, survey record with the architecture track, shortlist and the approved A/B trials (all four candidates rejected) | 2026-12-21 | ba5515bc | [261220-rqq-survey-agent-skills-and-settle-the-skill](./quick/261220-rqq-survey-agent-skills-and-settle-the-skill/) |
| 261221-9zi | Survey agent skills, part 2: the select-agent-skills skill owns the per-phase re-selection; survey todo closed | 2026-12-21 | 96ac7df5 | [261221-9zi-settle-who-re-selects-the-agent-skill-se](./quick/261221-9zi-settle-who-re-selects-the-agent-skill-se/) |
| 261221-ccr | Make .gitignore the one list of tracked project skills (claude-tracking lint step replaces the doctor check) | 2026-12-21 | 87ee2c94 | [261221-ccr-make-gitignore-the-one-list-of-tracked-p](./quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/) |
| 261221-f3l | Rename the verify-touched-modules skill to verify-before-commit | 2026-12-21 | 4efd3ff4 | [261221-f3l-rename-the-verify-touched-modules-skill-](./quick/261221-f3l-rename-the-verify-touched-modules-skill-/) |
| 261221-htl | Stop restating the scope of each admitted skill in ADR-0043 | 2026-12-21 | 738b9380 | [261221-htl-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043](./quick/261221-htl-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043/) |
| 261221-htm | Limit the triage sentence of writing-for-readers to the reader pass | 2026-12-21 | 15763080 | [261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read](./quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/) |
| 261221-htn | Drop the copied spike sources from the spike-findings skill | 2026-12-21 | c4b6a2a8 | [261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill](./quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/) |
| 261221-hto | Drop the back-mention and CLI stamps from independent-reviews; .planning/config.json owns the Codex model settings | 2026-12-21 | 8c8e156e | [261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent](./quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/) |
| 261221-htp | Leave the merge-time check list of ADR-0046 to update-dependencies | 2026-12-21 | e5511779 | [261221-htp-leave-the-merge-time-check-list-of-adr-0046-to-update-depend](./quick/261221-htp-leave-the-merge-time-check-list-of-adr-0046-to-update-depend/) |
| 261221-htq | Drop the link back to the README from .github/SECURITY.md | 2026-12-21 | 7ab22747 | [261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod](./quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/) |
| 261221-k4z | Give the verification, waiting and suppression rules one owner each | 2026-12-21 | 25e7a300 | [261221-k4z-give-the-verification-waiting-and-suppre](./quick/261221-k4z-give-the-verification-waiting-and-suppre/) |
| 261221-nx7 | A skill never cites a rule of .claude/CLAUDE.md, and a lint step enforces it | 2026-12-21 | be2f22c2 | [261221-nx7-a-skill-never-cites-a-rule-of-claude-cla](./quick/261221-nx7-a-skill-never-cites-a-rule-of-claude-cla/) |
| 261221-q5e | Move the steps of adding a project skill into a new add-project-skill skill | 2026-12-21 | 68f3f112 | [261221-q5e-move-the-steps-of-adding-a-project-skill](./quick/261221-q5e-move-the-steps-of-adding-a-project-skill/) |
| 261221-tz3 | Check that every project skill is assigned to agents or listed with its reason (skill-mapping lint step) | 2026-12-21 | 431ec2a4 | [261221-tz3-check-that-every-project-skill-is-assign](./quick/261221-tz3-check-that-every-project-skill-is-assign/) |
| 261221-vds | Rename complete-hand-made-pull-request to handle-outside-pull-request and codebase-map-citations to write-codebase-map | 2026-12-21 | bdf4d51c | [261221-vds-rename-two-project-skills-work-plan-unit](./quick/261221-vds-rename-two-project-skills-work-plan-unit/) |
| 261221-x4s | Record the upstream events of 2026-12-21 in UP-0004, UP-0020 and UP-0032 and add G7a and U1-U3 to the work plan | 2026-12-22 | 22ceaefc | [261221-x4s-record-the-upstream-events-of-2026-12-21](./quick/261221-x4s-record-the-upstream-events-of-2026-12-21/) |
| 261222-b7p | Record the axoniq-testcontainer issue as UP-0037 and the opt-in issue and reply in UP-0004; mark G7a and U3 done | 2026-12-22 | 3c31c8cf | [261222-b7p-record-the-two-upstream-issues-published](./quick/261222-b7p-record-the-two-upstream-issues-published/) |
| 261222-d53 | Split ship-pull-request, merge-pull-request, triage-ci-failures and change-outside-services out of orchestrate-gsd; rename handle-outside-pull-request to handle-incoming-pull-request | 2026-12-22 | 4cb71816 | [261222-d53-orchestrate-gsd-holds-only-the-places-wh](./quick/261222-d53-orchestrate-gsd-holds-only-the-places-wh/) |
| 261222-f6g | Bound the Simplest first working rule by every other rule of the repository | 2026-12-22 | 9a863b9e | [261222-f6g-the-simplest-first-working-rule-of-claud](./quick/261222-f6g-the-simplest-first-working-rule-of-claud/) |
| 261222-gpi | Drop the routing line and restated decisions from CLAUDE.md and name the owner of every version and value in the codebase map | 2026-12-22 | 621131d0 | [261222-gpi-the-hand-written-part-of-claude-claude-m](./quick/261222-gpi-the-hand-written-part-of-claude-claude-m/) |
| 261222-jvr | Write the CLAUDE.md section map and marker grammar once, in one sourced file that lint.sh and the CLAUDE.md hook read | 2026-12-22 | 3715b93d | [261222-jvr-the-map-from-each-generated-claude-claud](./quick/261222-jvr-the-map-from-each-generated-claude-claud/) |
| 261222-njy | The orchestrate-gsd skill has a Parallel work section for quick batches, parallel lanes, the STATE.md conflict route and a second session | 2026-12-22 | 08b34c58 | [261222-njy-the-orchestrate-gsd-skill-has-a-parallel](./quick/261222-njy-the-orchestrate-gsd-skill-has-a-parallel/) |
| 261222-n01 | scripts/lint.sh is the launcher of the lint steps, and every repository check is its own script under scripts/lint/ with its own test | 2026-12-22 | 05afcf13 | [261222-n01-scripts-lint-sh-is-the-launcher-of-the-l](./quick/261222-n01-scripts-lint-sh-is-the-launcher-of-the-l/) |
| 261222-nt3 | GeneratedFileCheckFunctionalTest and AskRulesCheckHooksFunctionalTest pass reliably: TestKit fixture builds run without file-system watching, guarded by a test | 2026-12-22 | 8bc4db32 | [261222-nt3-generatedfilecheckfunctionaltest-and-ask](./quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/) |
| 261222-qan | Record the UP-0015 reproduction and publish the reviewed post as Axoniq forum topic 6872 | 2026-12-22 | 76873da6 | [261222-qan-up-0015-docs-upstream-0015-conflict-read](./quick/261222-qan-up-0015-docs-upstream-0015-conflict-read/) |
| 261222-x3o | Correct what UP-0006 and UP-0013 say about an Axon Server tracker | 2026-12-23 | d89cb60d | [261222-x3o-correct-what-up-0006-and-up-0013-say-abo](./quick/261222-x3o-correct-what-up-0006-and-up-0013-say-abo/) |
| 261222-x36 | Work plan unit D3: the lint steps own their rules once | 2026-12-23 | 8d1044f6 | [261222-x36-work-plan-unit-d3-the-lint-steps-own-the](./quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/) |
| 261223-bm5 | Record the GSD upstream events through 2026-12-23 | 2026-12-23 | ff819900 | [261223-bm5-record-the-gsd-upstream-events-through-2](./quick/261223-bm5-record-the-gsd-upstream-events-through-2/) |
| 261223-axb | Work plan unit E2: split the build-logic packages by concern | 2026-12-23 | ebd34167 | [261223-axb-work-plan-unit-e2-split-the-build-logic-](./quick/261223-axb-work-plan-unit-e2-split-the-build-logic-/) |
| 261223-cbd | Share one poll helper between the two CI wait scripts | 2026-12-23 | 3b5b6b7b | .planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script |
| 261223-cbe | Rename scripts/adr/shape-check.sh to scripts/adr/check-coming-from-aggregates.sh | 2026-12-23 | 35762c21 | .planning/quick/261223-cbe-rename-scripts-adr-shape-check-sh-to-scripts-adr-check-comin |
| 261223-cbg | Write the formatting-tools package list of renovate.json5 once | 2026-12-23 | a6580d49 | .planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on |
| 261223-cbf | Move the branch-name rule out of scripts/governance/check-pr.sh into its own script | 2026-12-23 | 296a2705 | .planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr |
| 261223-cbc | Share the GSD installation facts and the main checkout root in one library under scripts/lib | 2026-12-23 | 3f551c0a | .planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o |
| 261223-ksh | Rename apply-github-settings.sh to github-settings.sh with one usage text and one section list (work plan unit D4 item 4) | 2026-12-23 | 7e4a96f2 | [261223-ksh-rename-apply-github-settings-sh-to-githu](./quick/261223-ksh-rename-apply-github-settings-sh-to-githu/) |
| 261223-ksx | Split hook-common.sh into a shared hook protocol, one link helper and the governed-path part (work plan unit D5) | 2026-12-23 | 5adcf18e | [261223-ksx-split-hook-common-sh-into-a-hook-protoco](./quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/) |
| 261223-lxf | Record the upstream events of 2026-12-23: the review of #7127, the maintainer fix #7353 for #7129 and the triage of #889 | 2026-12-23 | bc8c5813 | [261223-lxf-record-the-gsd-upstream-events-of-2026-1](./quick/261223-lxf-record-the-gsd-upstream-events-of-2026-1/) |
| 261223-mxv | Close the three findings of the hook protocol verification | 2026-12-23 | eedde93f | [261223-mxv-close-the-three-findings-of-the-261223-k](./quick/261223-mxv-close-the-three-findings-of-the-261223-k/) |
| 261223-ojb | Answer the question of smcvb on #5421: rewrite the opt-in issue around both kinds of value-class ids and relate it to #3761 | 2026-12-24 | 9249ffbd | [261223-ojb-answer-the-maintainer-s-question-on-the-](./quick/261223-ojb-answer-the-maintainer-s-question-on-the-/) |
| 354 | Record the probes of the two faces of a value-class id and the course agreed in UP-0004 | 2026-12-24 | 1537e6f4 | — |
| 261224-k17 | Record the GSD upstream events of 2026-12-23 and 2026-12-24: maintainer fixes for 7119, 7129, 7182, 7107 and 7162, and the option (ii) ruling on 7038 | 2026-12-24 | 034826ab | [261224-k17-record-the-gsd-upstream-events-of-2026-1](./quick/261224-k17-record-the-gsd-upstream-events-of-2026-1/) |
| 261224-jk2 | Raise the class-metadata ceiling of the TestKit fixture daemons to 768m with a fast exit on exhaustion, and amend ADR-0033 | 2026-12-24 | 3fdd0d34 | [261224-jk2-raise-the-metaspace-of-the-testkit-fixtu](./quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/) |
| 261224-lj9 | Leave the heap dump out of the TestKit fixture daemons and bring TESTING.md, CONCERNS.md and ADR-0033 in line | 2026-12-24 | a0354de9 | [261224-lj9-keep-heap-dumps-of-testkit-fixture-daemo](./quick/261224-lj9-keep-heap-dumps-of-testkit-fixture-daemo/) |
| 261224-ooj | Answer the review of smcvb on AxonIQ/AxonFramework#5392 | 2026-12-24 | 743ecf3e | [261224-ooj-answer-the-review-of-smcvb-on-5392-short](./quick/261224-ooj-answer-the-review-of-smcvb-on-5392-short/) |
| 359 | Record the GSD merges for #7107 and #7162 of 2026-12-24 in UP-0027 and UP-0031 | 2026-12-24 | f684018a | — |
| 261224-uyu | Move the shell lexer out of ask-governed-merge.sh and wrap the worktree discovery of ask-governed-edit.sh (work plan unit D6) | 2026-12-24 | 08d7a30f | [261224-uyu-move-the-shell-lexer-out-of-ask-governed](./quick/261224-uyu-move-the-shell-lexer-out-of-ask-governed/) |
| 261224-uh3 | Point the Renovate Maven lookups at the Maven Central mirror of ADR-0016 | 2026-12-24 | cde864f1 | [261224-uh3-point-the-renovate-maven-lookups-at-the-](./quick/261224-uh3-point-the-renovate-maven-lookups-at-the-/) |
| 362 | Record the approval of detekt pull request 9993 by cortinico in UP-0035 | 2026-12-25 | d6af0163 | — |
| 363 | Record the maintainer's fix of GSD 7219 in UP-0034 and close work plan unit UG8 | 2026-12-25 | 283fa72b | — |
| 364 | Move between parallel lanes with cd, never EnterWorktree (orchestrate-gsd) | 2026-12-25 | 9c5c3e27 | — |
| 261225-9th | Give the pull request title rule one owner (ADR-0049) and a check in the governance job (work plan unit D7) | 2026-12-25 | 5b54aa5f | [261225-9th-pr-title-rule-one-owner-and-a-check](./quick/261225-9th-pr-title-rule-one-owner-and-a-check/) |
| 261223-nj3 | Replace the hand-written Kotlin lexers with the compiler front end and share one stale-suppression manifest (work plan unit E3) | 2026-12-25 | 0fc5a2d7 | [261223-nj3-replace-the-kotlin-lexers-with-the-compi](./quick/261223-nj3-replace-the-kotlin-lexers-with-the-compi/) |
| 367 | Record the volunteer for the fix of AxonFramework 5327 and the author's reply in UP-0002 | 2026-12-25 | fab29c86 | — |
| 368 | Mark the finished units of the work plan done and update the Spring Boot wait | 2026-12-25 | ba10b96d | — |
| 261225-mhx | Prove the longest course name key on Axon Server and give the validity rule of a display name one owner (work plan unit G6) | 2026-12-25 | 7cb79847 | [261225-mhx-test-the-longest-nfkc-course-name-key-on](./quick/261225-mhx-test-the-longest-nfkc-course-name-key-on/) |
| 261223-nja | Answer the review of 2026-12-23 on the GSD link import pull request (UP-0022, work plan unit UG1) | 2026-12-25 | 802c9125 | [261223-nja-answer-the-review-of-2026-12-23-on-the-g](./quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/) |
| 261225-ky7 | Move the hardened XML parser of build-logic into SecureXml.kt of the root package | 2026-12-25 | 93d4a560 | .planning/quick/261225-ky7-move-parsesecurely-into-a-shared-secure-xml-helper-one-harde |
| 261225-ky8 | Make PrTemplateCheck read headings through MarkdownOutline, the one heading rule of build-logic | 2026-12-25 | f6979c09 | .planning/quick/261225-ky8-make-prtemplatecheck-read-headings-through-markdownoutline-m |
| 261225-ky9 | Make LicencePolicy the one reader of the dependency licence policy | 2026-12-25 | 86224eb1 | .planning/quick/261225-ky9-make-licencepolicy-the-one-reader-of-the-licence-policy-only |
| 261225-kya | Share one major-version rule and one binary-version probe in build-logic | 2026-12-25 | 65f7a582 | .planning/quick/261225-kya-share-one-major-version-rule-and-one-binary-version-probe-in |
| 261225-kyb | Make DiagramVariant the one owner of the diagram file names | 2026-12-25 | 0e63796c | .planning/quick/261225-kyb-make-diagramvariant-own-its-file-name-form-in-its-own-file-d |
| 261225-kyc | Guard the container-image property names between build-logic and test-support with a test | 2026-12-25 | 949707cc | .planning/quick/261225-kyc-guard-the-container-image-property-contract-between-build-lo |
| 261225-kyd | Write the test source globs of the detekt configuration once | 2026-12-25 | d7eece5d | .planning/quick/261225-kyd-write-the-test-source-globs-of-config-detekt-detekt-yml-once |
| 261225-qlf | Repoint the copies and citations that build-logic batch 261225-ky6 left outside its items and strengthen two weak tests | 2026-12-25 | e98fc94d | [261225-qlf-repoint-the-copies-and-citations-that-qu](./quick/261225-qlf-repoint-the-copies-and-citations-that-qu/) |
| 261225-umz | Enable the official AxonIQ contribution plugin, add the project skill contribute-to-axoniq and ask for a skill of each upstream project before its first pull request | 2026-12-25 | 4f39fa6b | [261225-umz-enable-the-official-axoniq-contribution-](./quick/261225-umz-enable-the-official-axoniq-contribution-/) |
| 261225-usm | Give AttemptCounter its own file, type the failure of a decision record and specify its rejection code in one test class | 2026-12-25 | d46deb11 | [261225-usm-move-attemptcounter-to-its-own-file-type](./quick/261225-usm-move-attemptcounter-to-its-own-file-type/) |
| 261225-usv | Reduce CoverageTiers.kt to the coverage policy and give the report reader, the measurement and the two tasks a file each | 2026-12-25 | 11bf4388 | .planning/quick/261225-usv-reduce-coveragetiers-kt-to-the-coverage-policy-coveragetiers |
| 261225-usw | Share one set of numbered-record rules between the ADR and the upstream record checks and generate the upstream index in its own task | 2026-12-25 | bfff1b63 | .planning/quick/261225-usw-share-one-numbered-record-rule-set-between-the-adr-and-upstr |
| 261225-usx | Read the repository root through layout.settingsDirectory in the build scripts instead of four copies of an incubating expression | 2026-12-25 | d9db5bc2 | .planning/quick/261225-usx-declare-one-repositoryroot-extension-for-the-convention-plug |
| 261226-05f | Name the check of the Claude Code settings after all it checks and correct the texts that the build owner batch and the capture task made stale | 2026-12-26 | cb597ffe | [261226-05f-repoint-what-the-build-owner-batch-and-t](./quick/261226-05f-repoint-what-the-build-owner-batch-and-t/) |
| 261226-14i | Give the npm:renovate tool a branch and a nightly window of its own, let its minor updates merge themselves and record the routine updates in ADR-0050 | 2026-12-26 | b3e65651 | [261226-14i-the-npm-renovate-tool-of-mise-toml-is-up](./quick/261226-14i-the-npm-renovate-tool-of-mise-toml-is-up/) |
| 261226-c3e | Stop an interrupted write from failing the governed paths reader and four other scripts | 2026-12-26 | 8e86dfb6 | [261226-c3e-reap-the-tr-child-of-the-governed-paths-](./quick/261226-c3e-reap-the-tr-child-of-the-governed-paths-/) |
| 261226-c7m | Give the work on gsd-core its own project skill, and let the rules of an upstream project apply in its repository | 2026-12-26 | 6b1bacb2 | [261226-c7m-give-the-work-on-gsd-core-its-own-projec](./quick/261226-c7m-give-the-work-on-gsd-core-its-own-projec/) |
| 261226-ea0 | Never cancel a governance run of a pull request: every run gets a concurrency group of its own, the newest run decides, and merge-pull-request says which run counts; proven on the runs of PR 328 | 2026-12-26 | ce0fd0ee | [261226-ea0-never-cancel-a-governance-run-of-a-pull-](./quick/261226-ea0-never-cancel-a-governance-run-of-a-pull-/) |
| 261226-g0y | Let the depth of a text follow its problem: one level for a simple one, step by step under headings for a complex one; an upstream body and an Axon issue follow the form of the target | 2026-12-26 | b293ba4f | [261226-g0y-let-the-depth-of-a-text-follow-its-probl](./quick/261226-g0y-let-the-depth-of-a-text-follow-its-probl/) |
| 261226-isz | Derive the Qodana module directories from the projects of the build, and name the check for the three files it reads | 2026-12-26 | 5c84658c | [261226-isz-derive-the-qodana-module-directories-fro](./quick/261226-isz-derive-the-qodana-module-directories-fro/) |
| 261226-k9m | Record what happened in AxonIQ/AxonFramework on the value-class ids up to 2026-12-26: the new description of #5387, the answer on #5421, the held comment on #3761 with its condition, and the todo that #4995 settles | 2026-12-26 | c2b85539 | [261226-k9m-record-what-happened-upstream-on-the-val](./quick/261226-k9m-record-what-happened-upstream-on-the-val/) |
| 261226-q9z | Write the order of the capture decorator once, and let the test fixture AppendBarrier derive its own order from it | 2026-12-26 | e1308270 | .planning/quick/261226-q9z-share-the-capture-decoration-order-with-appendbarrier-as-a-c |
| 261226-qa0 | Register the decision recorder through one production function that holds its lifecycle, called by the service and the tests | 2026-12-26 | dc3e1044 | .planning/quick/261226-qa0-register-the-decision-recorder-through-one-function-one-prod |
| 261226-qa1 | Move the list of state-changing commands and its completeness test into files of their own | 2026-12-26 | 10a03472 | .planning/quick/261226-qa1-move-state-changing-commands-into-its-own-file-the-list-that |
| 395 | Bring the codebase map up to date with batch 261226-q9y: the recorder registration, moved line numbers and the internal companion object | 2026-12-26 | 293d5dc8 | — |
| 261226-qa2 | Give the rule against backticked production function names a class of its own in :code-rules, where it covers the Kotlin files of every module | 2026-12-26 | 3e3f02d5 | .planning/quick/261226-qa2-move-the-backticked-production-function-rule-to-code-rules-t |
| 261226-q85 | Make checkUpstreamRecords the one owner of the UPSTREAM marker rule and of its two reminders | 2026-12-26 | af62309a | [261226-q85-make-checkupstreamrecords-the-one-owner-](./quick/261226-q85-make-checkupstreamrecords-the-one-owner-/) |
| 261226-v8e | scripts/doctor.sh holds each rule once, shares the hash tool choice and the help printer through scripts/lib, and no script outside gradlew disables a shellcheck finding | 2026-12-26 | 253f34ae | [261226-v8e-reduce-doctor-sh-to-environment-checks-a](./quick/261226-v8e-reduce-doctor-sh-to-environment-checks-a/) |
| 261226-uou | IdempotencyTagResolver adds the idempotency tag around any tag resolver, and KotlinTagResolver, the workaround of UP-0004, resolves payload tags only | 2026-12-27 | 9d83fb3d | [261226-uou-split-the-idempotency-tag-out-of-kotlint](./quick/261226-uou-split-the-idempotency-tag-out-of-kotlint/) |
| 261227-87b | Let the patch updates of mise itself merge themselves once the required checks pass | 2026-12-27 | 334d8e35 | [261227-87b-let-patch-updates-of-mise-itself-merge-t](./quick/261227-87b-let-patch-updates-of-mise-itself-merge-t/) |
| 261227-7vp | Give the work on detekt its own project skill, contribute-to-detekt | 2026-12-27 | 7049b7d4 | [261227-7vp-give-the-work-on-detekt-its-own-project-](./quick/261227-7vp-give-the-work-on-detekt-its-own-project-/) |
| 261226-ise | Add a project default for the validation of quick tasks in GSD and publish it as a pull request | 2026-12-27 | e78319bf | [261226-ise-add-a-project-default-for-the-validation](./quick/261226-ise-add-a-project-default-for-the-validation/) |
| 261227-az9 | Read the push time of a container image tag before its pull request merges by hand, and state in ADR-0046, UP-0030 and renovate.json5 that the cooldown once let a digest through early | 2026-12-27 | 43b9341e | [261227-az9-check-the-age-of-a-container-image-befor](./quick/261227-az9-check-the-age-of-a-container-image-befor/) |
| 261226-ump | Prepare the pull request for open-gsd/gsd-core#7206, a fingerprint in the start marker of each managed CLAUDE.md section, and record its contract and publication gate in UP-0034 | 2026-12-27 | 779d28c3 | [261226-ump-record-a-fingerprint-of-each-managed-cla](./quick/261226-ump-record-a-fingerprint-of-each-managed-cla/) |
| 261227-m9k | Every upstream project skill says how texts are written there, drafts start from it, and a gap in a skill always goes to the author | 2026-12-27 | 24cfe1d9 | [261227-m9k-start-upstream-pull-request-descriptions](./quick/261227-m9k-start-upstream-pull-request-descriptions/) |
| 261227-tjk | Name the original failure in DecisionRecorded instead of the CompletionException that a composed future wraps around it | 2026-12-27 | 1ce1eca4 | .planning/quick/261227-tjk-the-diagnostics-event-decisionrecorded-names-the-failure-tha |
| 261227-tjl | Fail the build when a value class without its own toString() is the type of an @EventTag property | 2026-12-27 | ab9a8403 | .planning/quick/261227-tjl-a-value-class-without-its-own-tostring-cannot-become-the-typ |
| 261227-q0j | Split courses.root into one convention plugin per concern (formatting, diagrams, compose versions) and give the excluded-directory list of the build one owner | 2026-12-27 | 8eb94194 | [261227-q0j-split-courses-root-into-one-plugin-per-c](./quick/261227-q0j-split-courses-root-into-one-plugin-per-c/) |
| 261227-w69 | Hand a failure that is a wrapper without a cause to the caller of a command instead of a NullPointerException | 2026-12-28 | 62ddfbd5 | .planning/quick/261227-w69-a-command-that-fails-with-a-wrapper-without-a-cause-reaches |
| 261227-w6a | Give every element of a tagged collection of an event a tag of its own, as Axon's own resolver does | 2026-12-28 | 8b238d11 | .planning/quick/261227-w6a-every-element-of-a-tagged-collection-of-an-event-gets-a-tag |
| 261227-peh | UP-0035 and the detekt skill follow the published warning about a missing language version | 2026-12-28 | b8260d51 | [261227-peh-bring-up-0035-up-to-date-with-the-publis](./quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/) |
| 261228-atk | Settle the place of every upstream change, run a fixed list of checks before each push, leave the rest to the project's CI, and let the author review a patch by hand first | 2026-12-28 | f8d57bc6 | [261228-atk-upstream-place-and-checks](./quick/261228-atk-upstream-place-and-checks/) |
| 261228-v78 | Keep the pinned CodeRabbit CLI from updating itself during a local review | 2026-12-28 | ea9b3295 | [261228-v78-keep-the-pinned-coderabbit-cli-from-upda](./quick/261228-v78-keep-the-pinned-coderabbit-cli-from-upda/) |
| 261229-asq | Name the subscribe and unsubscribe results, rejection tables and slice packages after their commands | 2026-12-29 | 279191e7 | [261229-asq-name-the-subscribe-and-unsubscribe-resul](./quick/261229-asq-name-the-subscribe-and-unsubscribe-resul/) |
| 261229-ass | Make the shell tests pass under macOS bash 3.2 and Homebrew bash 5.3 | 2026-12-29 | c468f6c6 | [261229-ass-make-the-shell-tests-pass-under-homebrew](./quick/261229-ass-make-the-shell-tests-pass-under-homebrew/) |
| 261229-ap7 | Bring the upstream records and the Axoniq skill up to date with what is published and merged on 2026-12-29 | 2026-12-29 | e9dd4069 | [261229-ap7-bring-the-upstream-records-and-the-axoni](./quick/261229-ap7-bring-the-upstream-records-and-the-axoni/) |
| 417 | Record the MIT licence of the Feature-Sliced Design skill and its adoption with the frontend phase | 2026-12-29 | 4855efae | — |
| 261229-kng | Split ADR-0018 by decision: the settings schema is ADR-0051, the RejectionCode class ADR-0052 and the bounded image pull ADR-0053 | 2026-12-29 | 410bf89f | [261229-kng-split-adr-0018-by-decision-with-the-sett](./quick/261229-kng-split-adr-0018-by-decision-with-the-sett/) |
| 261229-knc | Name the Kotlin JVM convention courses.kotlin-jvm, give the detekt gates and checkTestFixtures one owner each and guard the copied detekt wiring with a test | 2026-12-29 | 3c761642 | [261229-knc-rename-courses-kotlin-library-to-courses](./quick/261229-knc-rename-courses-kotlin-library-to-courses/) |
| 261229-kne | Give the line width, the typos and Vale commands and the list of formatted files one owner each, with a guarded copy of the width in .editorconfig | 2026-12-29 | 97f7c3b3 | [261229-kne-give-the-line-width-and-the-typos-and-va](./quick/261229-kne-give-the-line-width-and-the-typos-and-va/) |
| 261229-o5l | Split ADR-0004 by decision: the agent wiring stays, the execute-phase gates are ADR-0054 and Codex as the default reviewer is ADR-0055 | 2026-12-29 | 88d32f90 | [261229-o5l-split-adr-0004-into-agent-wiring-gates-a](./quick/261229-o5l-split-adr-0004-into-agent-wiring-gates-a/) |
| 261229-o5h | The key of the subscribe slice is SubscriptionKey like the other composite keys, and the cases of each key resolver stand in the test class of their slice | 2026-12-29 | e40061ff | [261229-o5h-rename-subscriptionid-to-subscriptionkey](./quick/261229-o5h-rename-subscriptionid-to-subscriptionkey/) |
| 261229-q66 | The records of the Axon tag resolvers say that the @EventTag docs are merged, that smcvb fixes the five issues, and what the Kotlin resolver still waits for | 2026-12-29 | 16149351 | [261229-q66-record-the-merge-of-the-eventtag-docs-pu](./quick/261229-q66-record-the-merge-of-the-eventtag-docs-pu/) |
| 424 | Agents run Qodana in turn on its default work directory, which keeps the downloaded dependencies | 2026-12-29 | ab45e7d3 | — |
| 261229-smw | ADR-0056 owns the Axon workarounds for event tags and entities in Kotlin; ADR-0007 keeps the entity IDs, the tag keys and their serialization | 2026-12-29 | 9d2af8d7 | [261229-smw-split-the-tag-and-entity-workarounds-out](./quick/261229-smw-split-the-tag-and-entity-workarounds-out/) |
| 261229-sju | Check the vendored Claude Code settings schema against its pin in a lint step, let the Qodana launcher run that check, and divide the launcher into functions | 2026-12-29 | a2832731 | [261229-sju-move-the-settings-schema-pin-check-out-o](./quick/261229-sju-move-the-settings-schema-pin-check-out-o/) |
| 261229-smu | Link the generated catalogues from the Event Model pages instead of copying their rows, and let the page test check links, codes, requirement IDs, types and diagram frames | 2026-12-29 | 8f673cd1 | [261229-smu-link-the-generated-catalogues-from-the-e](./quick/261229-smu-link-the-generated-catalogues-from-the-e/) |
| 261229-qay | Give the grammar of the governed list and the matching of a path one implementation, the shell library, which the Gradle check and the functional-test inputs call | 2026-12-29 | 940de65c | [261229-qay-give-the-governed-paths-grammar-one-impl](./quick/261229-qay-give-the-governed-paths-grammar-one-impl/) |
| 261229-t45 | Move to Axon Server 2026.2.0 and bring the licence texts, the doctor check and the records UP-0006 and UP-0013 to it | 2026-12-29 | d7dca383 | [261229-t45-move-to-axon-server-2026-2-0-and-bring-t](./quick/261229-t45-move-to-axon-server-2026-2-0-and-bring-t/) |
| 427 | Read the release notes of Axon Server before its image is updated (update-dependencies) | 2026-12-29 | 30015c9a | — |
| 261229-wde | Say in upstream-contribution how to lead a dialogue in an upstream thread, and allow a later thought in a further reply in ADR-0030 | 2026-12-30 | 978fac7b | [261229-wde-say-in-upstream-contribution-how-to-lead](./quick/261229-wde-say-in-upstream-contribution-how-to-lead/) |
| 261229-x4u | Give the required dependency review of pull requests its own record, ADR-0057, and leave the vulnerability alerts in ADR-0045 | 2026-12-30 | f0b4d034 | [261229-x4u-split-the-pull-request-review-out-of-adr](./quick/261229-x4u-split-the-pull-request-review-out-of-adr/) |
| 261229-x4y | Give every architecture scope and every shared piece of the catalogues one owner, and check every scope for its modules | 2026-12-30 | 3840d8a4 | [261229-x4y-give-the-architecture-scopes-and-the-cat](./quick/261229-x4y-give-the-architecture-scopes-and-the-cat/) |
| 261230-8si | Give each subject of the README and the tooling page one owner, move the local runtime to its own page, and let ADR-0050 own the Renovate rebase rule | 2026-12-30 | 55266247 | [261230-8si-the-readme-and-the-tooling-page-each-hol](./quick/261230-8si-the-readme-and-the-tooling-page-each-hol/) |
| 261230-9bo | Let the Vale step fail when a rule or a setting cannot run, take in the Google style v0.8.0 and give each of its 14 new rules a level with a reason | 2026-12-30 | 4064b8f6 | [261230-9bo-the-vale-gate-fails-when-a-rule-cannot-r](./quick/261230-9bo-the-vale-gate-fails-when-a-rule-cannot-r/) |
| 261229-x4w | Give the reports and the input files of the build-logic checks one implementation in ProblemReport.kt and InputFiles.kt, with every failure text unchanged | 2026-12-30 | f2167523 | [261229-x4w-share-one-helper-file-for-build-logic-ta](./quick/261229-x4w-share-one-helper-file-for-build-logic-ta/) |
| 261230-kre | Bring the upstream records of the Axon pull requests and event tag issues (UP-0001, UP-0004, UP-0032) up to 2026-12-30 | 2026-12-30 | 23956bf8 | [261230-kre-bring-the-upstream-records-of-the-axon-p](./quick/261230-kre-bring-the-upstream-records-of-the-axon-p/) |
| 261230-l38 | Say what is cleaned up when a task or an upstream pull request ends, with the common checks in one Working Rule | 2026-12-30 | 21e54d24 | [261230-l38-say-what-is-cleaned-up-when-a-task-or-an](./quick/261230-l38-say-what-is-cleaned-up-when-a-task-or-an/) |
| 261230-ctg | Give ADR-0033 the title of its scope and move the two amendments of ADR-0010 to ADR-0058 and ADR-0059 | 2026-12-30 | dedcaccc | [261230-ctg-give-adr-0033-and-the-amendments-of-adr-](./quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/) |
| 261230-of1 | Record UP-0039: ConflictDiagnosingEventStorageEngine can lose the append rejection of an aggregate-based engine, with its evidence and the proof of the cause | 2026-12-30 | 22d54254 | [261230-of1-record-the-lost-append-rejection-reporte](./quick/261230-of1-record-the-lost-append-rejection-reporte/) |
| 261230-oee | Say how an issue text opens and shows its cases, drop the ban on a cause in the opening, and say when an issue offers a pull request | 2026-12-30 | b371dd5f | [261230-oee-say-how-an-issue-text-opens-and-shows-it](./quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/) |
| 261230-cte | Keep axoniq-testcontainer and the libraries it brings off the runtime classpath of the command service, guarded by a test over the shipped jars | 2026-12-30 | 0be18c35 | [261230-cte-keep-axoniq-testcontainer-off-the-runtim](./quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/) |
| 261230-pud | The Key Decision rows of PROJECT.md whose decision an ADR owns name that ADR and no longer retell its rationale | 2026-12-30 | c01e7f12 | [261230-pud-reduce-the-key-decision-rows-of-project-](./quick/261230-pud-reduce-the-key-decision-rows-of-project-/) |
| 261230-oqs | One local action each sets up Gradle and mise in CI, and the TestKit cache of main starts empty when its key changes | 2026-12-30 | a1971de3 | [261230-oqs-give-the-cache-setup-of-ci-one-owner-and](./quick/261230-oqs-give-the-cache-setup-of-ci-one-owner-and/) |
| 261230-puz | The file of ADR-0011 is named after its title | 2026-12-30 | 172fa262 | .planning/quick/261230-puz-the-file-of-adr-0011-is-named-after-its-title-end-state-the |
| 261230-pv0 | ADR-0046 is the one owner of the seven-day cooldown, and a lint step compares the numbers of mise and Renovate | 2026-12-30 | 49d9f47d | .planning/quick/261230-pv0-adr-0046-is-the-one-owner-of-the-seven-day-cooldown-end-stat |
| 261230-pv1 | The page about the performance of the build and its scenario file say so in their names | 2026-12-30 | 2d1043bf | .planning/quick/261230-pv1-the-page-about-the-performance-of-the-build-says-so-in-its-n |
| 261230-pv2 | The contributing guide says what to do and cites the owners of its rules, and a contributor asks for a pull request in one sentence | 2026-12-30 | 42b24141 | .planning/quick/261230-pv2-github-contributing-md-cites-the-owners-of-its-rules-instea |
| 261230-pv3 | The Qodana profile does not point to the page and the check that use it | 2026-12-30 | ee703c84 | .planning/quick/261230-pv3-the-qodana-profile-does-not-point-to-the-page-that-uses-it-e |
| 261230-pv4 | The pin file of the Kotlin backend skills does not point to its users | 2026-12-30 | 1ba8199b | .planning/quick/261230-pv4-the-pin-file-of-the-kotlin-backend-skills-does-not-point-to |
| 261230-pv5 | The update-dependencies skill is the one owner of the steps that renew the checksum of the Axon Framework plugin | 2026-12-30 | 4887be6c | .planning/quick/261230-pv5-the-update-dependencies-skill-is-the-one-owner-of-the-steps |
| 261230-pv6 | The file with the Testcontainers probe is named after it | 2026-12-30 | d14cfe00 | .planning/quick/261230-pv6-the-file-with-the-testcontainers-probe-is-named-after-it-end |
| 261230-tgn | Split :architecture-rules into :backend-rules (the DCB rules) and :catalogues (the generator of docs/catalogues with its tests) | 2026-12-31 | 7ee49a4c | [261230-tgn-split-architecture-rules-into-backend-ru](./quick/261230-tgn-split-architecture-rules-into-backend-ru/) |
| 261231-dwo | Trim docs/tooling.md to the tool reference and how-tos for people, with every other text at its owner, and name the install of Claude Code and gh auth login in Getting started | 2026-12-31 | 881026ce | [261231-dwo-trim-docs-tooling-md-to-tool-reference-a](./quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/) |
| 455 | Renovate ignores the finished spikes in every manager through one package rule | 2026-12-31 | 0e4815bf | — |
| 261231-ewc | Bring the upstream records and the work plan up to 2026-12-31 and give contribute-to-gsd-core the rules on the language lint and the launchers | 2026-12-31 | db796214 | [261231-ewc-upstream-records-of-the-turn-of-the-year](./quick/261231-ewc-upstream-records-of-the-turn-of-the-year/) |
| 261231-iig | ADR-0018, ADR-0033 and ADR-0035 cite the owner of their reference data instead of copying it, and the probe corpus of detekt and Qodana no longer runs on every update | 2026-12-31 | 93ad6966 | [261231-iig-reference-data-of-three-records](./quick/261231-iig-reference-data-of-three-records/) |
| 261231-j7n | An update of detekt or an MCP server never merges itself, and every update merged by hand gets the checks that the ADRs ask for | 2026-12-31 | ff0a59bc | [261231-j7n-a-dependency-update-never-skips-a-check-](./quick/261231-j7n-a-dependency-update-never-skips-a-check-/) |
| 261231-qfl | Ask in question 5 of ADR-0029 for a written answer on the place of new code | 2026-12-31 | 01bec0cc | [261231-qfl-question-5-of-adr-0029-asks-for-a-writte](./quick/261231-qfl-question-5-of-adr-0029-asks-for-a-writte/) |
| 261231-iik | The Testcontainers probe owns the colima settings, prints ones that work, and a variable exported after a failed run counts (UP-0040) | 2026-12-31 | a5f88ab7 | [261231-iik-colima-settings-of-testcontainers-have-o](./quick/261231-iik-colima-settings-of-testcontainers-have-o/) |
| 261231-rat | The repository no longer checks or advises DNS servers of colima, and UP-0011 is closed as no defect of colima | 2026-12-31 | 13c766db | [261231-rat-the-repository-no-longer-checks-or-advis](./quick/261231-rat-the-repository-no-longer-checks-or-advis/) |
| 261231-sgs | The KDoc of a class whose name does not tell why it exists says why, and ADR-0030 allows our habits in an upstream project where nothing contradicts them | 2026-12-31 | be3917be | [261231-sgs-the-kdoc-of-a-class-whose-name-does-not-](./quick/261231-sgs-the-kdoc-of-a-class-whose-name-does-not-/) |
| 270101-eyx | RecorderGuard is gone, and the command service still does not start without a decision recorder | 2027-01-01 | 40cd9bc6 | [270101-eyx-recorderguard-is-gone-from-the-command-s](./quick/270101-eyx-recorderguard-is-gone-from-the-command-s/) |
| 270101-dc7 | A trial shows that the GSD knowledge graph does not find the citations of a moved ADR rule, so git grep stays | 2027-01-01 | c8aa4305 | [270101-dc7-the-summary-of-this-task-reports-what-th](./quick/270101-dc7-the-summary-of-this-task-reports-what-th/) |
| 270101-fvr | The shared shell files say what they hold and name no script that loads them, and three shared functions are named after what they do | 2027-01-01 | 2a713e03 | ./quick/270101-fvr-the-header-comments-of-the-shared-shell-files-say-what-the-f/ |
| 270101-fvs | The renovate lint step validates renovate.json5 as a repository config, and no setting of the machine changes its verdict | 2027-01-01 | 9899e5b0 | ./quick/270101-fvs-the-renovate-step-of-scripts-lint-sh-validates-renovate-json/ |
| 270101-fvt | The rule that a finding on a text counts by its meaning is written only in ADR-0044 | 2027-01-01 | 7cef9949 | ./quick/270101-fvt-the-rule-that-a-finding-on-a-text-counts-by-its-meaning-is-w/ |
| 270101-fvu | The skill add-project-skill no longer asks for a one-line description because of a fixed defect | 2027-01-01 | 9ba9935f | ./quick/270101-fvu-step-3-of-the-skill-add-project-skill-gives-no-fixed-defect/ |
| 270101-fvw | docs/tooling.md says how to create and renew the secrets of CI | 2027-01-01 | 0c437a98 | ./quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/ |
| 468 | The DOC-03 row of the roadmap cites the ADR template for the rule on coming from aggregates | 2027-01-01 | 7b49ff9d | — |
| 270101-hyk | The upstream records state what happened up to 2027-01-01 | 2027-01-01 | 0db99c77 | [270101-hyk-the-upstream-records-state-what-happened](./quick/270101-hyk-the-upstream-records-state-what-happened/) |
| 270101-i7b | ADR-0019 decides against two features of Vale | 2027-01-01 | f2c75444 | [270101-i7b-adr-0019-holds-a-decision-with-its-reaso](./quick/270101-i7b-adr-0019-holds-a-decision-with-its-reaso/) |
| 270101-i1o | The todo on verify gates is closed without a rule, and UP-0043 records two gates of GSD that pass on a missing file | 2027-01-01 | dde17bc3 | [270101-i1o-a-planner-of-a-quick-task-or-a-batch-ite](./quick/270101-i1o-a-planner-of-a-quick-task-or-a-batch-ite/) |
| 270101-ikk | The check of the governed files is named check-governed-files.sh after its rule | 2027-01-01 | 609ab698 | [270101-ikk-the-script-that-decides-whether-a-pull-r](./quick/270101-ikk-the-script-that-decides-whether-a-pull-r/) |
| 270101-gxs | The GSD knowledge graph stays off for planning, and its failing commands are reported as UP-0042 | 2027-01-01 | e3a6aeac | [270101-gxs-a-report-says-whether-the-gsd-knowledge-](./quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/) |
| 270101-ka5 | The skill contribute-to-gsd-core says how a bug report is written | 2027-01-01 | ac94193c | [270101-ka5-the-skill-contribute-to-gsd-core-says-ho](./quick/270101-ka5-the-skill-contribute-to-gsd-core-says-ho/) |
| 270101-kfp | No CI job that runs pull-request code gets a secret, because the Gradle cache key protected nothing | 2027-01-01 | bcb883cf | [270101-kfp-no-job-of-ci-receives-the-secret-gradle-](./quick/270101-kfp-no-job-of-ci-receives-the-secret-gradle-/) |
| 270101-le3 | Two verify gates of GSD that pass without their files are reported to open-gsd/gsd-core | 2027-01-01 | 3523980d | [270101-le3-up-0043-holds-a-bug-report-for-open-gsd-](./quick/270101-le3-up-0043-holds-a-bug-report-for-open-gsd-/) |
| 270101-ikl | Shell tests start the scripts with links to named tools only, and the lint fails a test that hands its own PATH on | 2027-01-01 | fce5a453 | [270101-ikl-one-sourced-harness-owns-how-a-shell-tes](./quick/270101-ikl-one-sourced-harness-owns-how-a-shell-tes/) |
| 270101-lrg | The upstream records outside GSD say what is true after the releases of December, and UP-0019 is closed | 2027-01-01 | f2beacef | [270101-lrg-each-upstream-record-outside-gsd-that-no](./quick/270101-lrg-each-upstream-record-outside-gsd-that-no/) |
| 270101-mvx | The records of Axon defects say whether 5.4.4 or 5.5.0-RC1 holds each fix, and UP-0032 is compared with 5.4.4 | 2027-01-01 | 87470dab | [270101-mvx-the-records-of-axon-defects-say-what-axo](./quick/270101-mvx-the-records-of-axon-defects-say-what-axo/) |
| 270101-nb9 | The skill for gsd-core says how a branch takes in next, where a bug close to an epic goes and what a report says about versions | 2027-01-01 | b10665f1 | [270101-nb9-the-skill-contribute-to-gsd-core-tells-t](./quick/270101-nb9-the-skill-contribute-to-gsd-core-tells-t/) |
| 483 | The skill upstream-contribution names the token scope that a push with workflow files needs | 2027-01-01 | 46e42823 | — |
| 484 | The skill for gsd-core says which impact a report names when no real run met the problem | 2027-01-01 | 46e42823 | — |
| 485 | UP-0014 records the published comment on the Javadoc of EntityCreator, and its todo is done | 2027-01-01 | 4b6ec77d | — |
| 270101-ofy | The places known to retell a decision cite its owner, and seven facts that stood only in comments moved to their ADRs | 2027-01-01 | 402d24a3 | [270101-ofy-no-place-that-is-already-known-to-retell](./quick/270101-ofy-no-place-that-is-already-known-to-retell/) |
| 487 | Record the cause and the proposed change of AxonIQ/AxonFramework#5461 and #5462 (UP-0044), and the answers on #5422 and #5387 | 2027-01-02 | 9ac47661 | — |
| 487 | Add to the upstream skills how to read search hits, judge a trial and write a comment with a cause, and what the AxonIQ maintainers say about such changes | 2027-01-02 | bb6408d7 | — |
| 270102-cdi | The places that the retelling todo listed as not compared cite their owner: CI, compose, Qodana, Renovate, scripts, seven ADRs and the Key Decisions | 2027-01-02 | e1efee7c | [270102-cdi-every-place-that-the-problem-section-of-](./quick/270102-cdi-every-place-that-the-problem-section-of-/) |
| 490 | UP-0044: the pull request of another contributor for the lost decorator, what it does beside our change, and our comment there | 2027-01-02 | 06f1a1d5 | — |
| 270102-f2l | A quick task or batch without the plan check and the verification is refused | 2027-01-02 | 8ce41bc1 | [270102-f2l-a-quick-task-never-starts-without-the-pl](./quick/270102-f2l-a-quick-task-never-starts-without-the-pl/) |
| 270102-hd5 | Cite the owner of each decision on the runtime and its tools, part 1 of the comparison with the ADRs | 2027-01-02 | b625d5a3 | [270102-hd5-no-tracked-live-artifact-retells-a-decis](./quick/270102-hd5-no-tracked-live-artifact-retells-a-decis/) |
| 493 | Record the callback in the pull request for the lost decorator and our second comment (UP-0044) | 2027-01-02 | cfd3877b | — |
| 270102-hko | No tracked live artifact retells a decision of the ADRs on CI, linting and documents (second part of the comparison with the ADRs) | 2027-01-02 | 864eaa98 | [270102-hko-no-tracked-live-artifact-retells-a-decis](./quick/270102-hko-no-tracked-live-artifact-retells-a-decis/) |
| 270102-hno | No tracked live artifact retells a decision of the ADRs on the build and the tests (third part of the comparison with the ADRs) | 2027-01-02 | 131d2e4f | [270102-hno-no-tracked-live-artifact-retells-a-decis](./quick/270102-hno-no-tracked-live-artifact-retells-a-decis/) |

## Deferred Items

Items acknowledged and deferred at milestone close, most recent first:

| Category | Item | Status | Deferred At | Milestone |
|----------|------|--------|-------------|-----------|
| *(none)* | | | | |

## Session Continuity

Last session: 2026-12-04T12:00:00.000Z
Stopped at: Session resumed, proceeding to quick task 261202-vo2 (Task 2 step E, JMH re-check)
Resume file: None
