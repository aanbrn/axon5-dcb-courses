---
phase: quick-261217-cas
plan: 01
subsystem: infra
tags: [guava, grpc, dependabot, renovate, gradle-platform, adr]

requires:
  - phase: quick-261216-poq
    provides: the submitted Gradle graph (ADR-0045) that raised alert #1
provides:
  - "Guava 33.8.0-android on the runtime classpath of :command-service, selected by an api constraint of :platform"
  - "ADR-0045 rule for alerts on transitive dependencies"
affects: [dependency-alerts, renovate, platform]

plan_head_before: 5035f019e72c68407f8b578acd02464a0b57b5e8
plan_head_after: b01469a77c2218bdafdf206c652c856824c69005

actuals:
  tokens: 1500
  tasks: 3
  commits: 2

tech-stack:
  added: [com.google.guava:guava 33.8.0-android as a catalog entry and :platform constraint]
  patterns: ["api constraint in :platform on a catalog entry, with reason and removal condition, for a transitive alert"]

key-files:
  created: []
  modified:
    - gradle/libs.versions.toml
    - platform/build.gradle.kts
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md

key-decisions:
  - "Guava 33.8.0-android, the newest release past the cooldown, through an api constraint of :platform"
  - "ADR-0045 owns the rule: transitive alerts are fixed by a :platform constraint, never dismissed without the author"

requirements-completed: [INFRA-11, CICD-04]

coverage:
  - id: D1
    description: "Guava resolves to 33.8.0-android in :command-service through the :platform constraint, on the -jre jar, and no other project gains Guava"
    requirement: INFRA-11
    verification:
      - kind: other
        ref: "dependencyInsight --dependency com.google.guava:guava --configuration runtimeClasspath over all ten projects"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:check spotlessCheck checkBuildScripts --console=plain"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0045 holds the rule for alerts on transitive dependencies with its driver, option, outcome, consequences, confirmation and first case"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "checkAdrs, spotlessCheck, both architecture suites, scripts/lint.sh"
        status: pass
    human_judgment: true
    rationale: "Whether the ADR text is clear for its reader is confirmed by the author alone."

duration: 35min
completed: 2026-12-17
status: complete
---

# Phase quick-261217-cas Plan 01: Fix the first Dependabot alert (transitive Guava) Summary

**Guava lifted from 33.6.0-android to 33.8.0-android through a catalog entry and an `api` constraint in `:platform`, closing GHSA-xxph-c9ww-hj94, with ADR-0045 now holding the rule for alerts on transitive dependencies.**

## Performance

- **Duration:** 35 min
- **Started:** 2026-12-17T02:04:32Z
- **Completed:** 2026-12-17T02:39:00Z
- **Tasks:** 3
- **Files modified:** 3 (outside `.planning/`)

## Accomplishments

- `:command-service` resolves Guava 33.8.0-android on the `jreRuntimeElements` variant (the -jre jar), selected "By constraint"; no other project resolves Guava.
- The comment above `api(libs.guava)` names the alert, the gRPC 1.84.1 path, the removal condition (gRPC 1.86.0 is the first to request a patched Guava) and ADR-0045.
- ADR-0045 gained the rule, a driver, a fifth option group, consequences, a confirmation bullet and the first case.

## Task Commits

1. **Task 1: Lift Guava through a catalog entry and a :platform constraint** - `3778c899` (fix)
2. **Task 2: Write the rule for alerts on transitive dependencies into ADR-0045** - `b01469a7` (docs)
3. **Task 3: Run the full gate and write the SUMMARY** - no code commit; this SUMMARY is left uncommitted for the orchestrator, as the task constraints say.

## Files Created/Modified

- `gradle/libs.versions.toml` - `guava = "33.8.0-android"` version key and `guava` library alias
- `platform/build.gradle.kts` - `api(libs.guava)` constraint with reason and removal condition
- `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md` - rule for transitive alerts

## Decisions Made

Decisions P1 to P7 as taken in planning, none changed:

- P1: version 33.8.0-android. The fallback to 33.7.2-android was not needed.
- P2: the -android flavour that gRPC requests.
- P3: a plain `api` constraint, not `strictly` and not `enforcedPlatform`.
- P4: `renovate.json5` unchanged (`workarounds:guavaVariants` keeps the flavour).
- P5: the reason and removal condition sit above the constraint; the catalog comment only says what the entry is.
- P6: no UPSTREAM marker and no UP record.
- P7: the codebase map is left unchanged.

## Deviations from Plan

None - plan executed exactly as written. One note, not a deviation: the catalog comment line about the flavour is 123 columns, longer than 120 but shorter than several existing catalog comments (for example `konsist` at 133); `spotlessCheck` and the lint steps passed.

## Resolution of Guava, before and after

- Before (HEAD 3d5bcc20, F4): `com.google.guava:guava:33.6.0-android`, two header lines, in `:command-service` only.
- After (`insight.log` of Task 1): `com.google.guava:guava:33.8.0-android` (two header lines, selection reasons "By constraint" and "By conflict resolution: between versions 33.8.0-android and 33.6.0-android"), request line `com.google.guava:guava:33.6.0-android -> 33.8.0-android` via `io.grpc:grpc-api:1.84.1`; nine other projects print "No dependencies matching given input were found". The `:platform` project itself and the contracts and serialization projects show as consumers of the constraint in the reverse tree of `:command-service`'s graph.

## Verification

All commands ran from the worktree root. Commit column: `3778c899` is the Task 1 commit, `b01469a7` the Task 2 commit (the final code commit).

- `mise x -- ./gradlew :contracts-kernel:dependencyInsight ... :doctor:dependencyInsight --dependency com.google.guava:guava --configuration runtimeClasspath --console=plain` (all ten projects, one invocation) - BUILD SUCCESSFUL; the gate greps passed (33.8.0-android header present, no `33.6.0-android` header, 9 "No dependencies matching" lines, `Variant jreRuntimeElements` present, catalog lines present, `api(libs.guava)` non-comment, `GHSA-xxph-c9ww-hj94` and `ADR-0045` in `platform/build.gradle.kts`) - on the Task 1 working tree, committed as `3778c899`.
- `mise x -- ./gradlew :command-service:check spotlessCheck checkBuildScripts --console=plain` - BUILD SUCCESSFUL in 2m 46s (componentTest and integrationTest ran against Axon Server over gRPC on the new Guava jar) - `3778c899` content.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` - BUILD SUCCESSFUL - `b01469a7` content.
- `mise x -- scripts/lint.sh typos vale latin-script link-cycles` - 4 of 4 steps passed - `b01469a7` content.
- Task 2 ADR grep gates (9 rule bullets, `Nine rules follow.`, the new rule heading, 5 considered-option groups, 7 drivers, `261217-cas`, `GHSA-xxph-c9ww-hj94`) - all pass - `b01469a7`.
- `mise x -- ./gradlew build --console=plain` - BUILD SUCCESSFUL in 4m 44s (300 tasks) - `b01469a7`.
- `mise x -- scripts/lint.sh` - 14 of 14 steps passed, 0 failed - `b01469a7`, clean tree.
- `scripts/qodana.sh` (with `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-cas`) - exit 0, no problems reported, "analysing the committed HEAD b01469a7".
- `git diff --name-only a5e2aee8 HEAD` outside `.planning/` lists exactly the ADR-0045 file, `gradle/libs.versions.toml` and `platform/build.gradle.kts`; `renovate.json5` and every governed path are unchanged.

## ADR-0029 review question (for the ADR-0045 change)

1. Purpose in one sentence with one reason to change: yes. The ADR decides how dependency vulnerability alerts reach the repository and how they are closed; the new rule extends the same chain and shares its reason to change.
2. Every rule written only here, copied from no owner and copied by no other artifact: yes. The rule is stated once in the Decision Outcome. The comment in `platform/build.gradle.kts` states the facts of this one constraint and cites ADR-0045, and the catalog comment says what the entry is and points to the comment in `:platform`; neither restates the rule.
3. Every link points to the owner of something it uses, none points back to a user: yes. The ADR gained no link; it names quick task 261217-cas and the advisory by id, and `link-cycles` reports no cycle.

## For the pull request

The services read no Java serialization stream from outside: Axon converts payloads with Jackson, and the traffic to Axon Server is protobuf over gRPC, so the vulnerable Guava deserialization path is not reachable from attacker-controlled data today and the practical risk was low. That weighing did not decide the fix. Per ADR-0045 an alert on a transitive dependency is fixed with a `:platform` constraint, and the fix was made regardless of exploitability.

## For the orchestrator after merge

Read-only checks; the merge push runs the submission workflow.

1. The `Dependency submission` run of the merge commit succeeded in both jobs: `gh run list --workflow dependency-submission.yml --branch main --limit 1 --json conclusion,headSha,databaseId`.
2. The graph reports the lifted Guava and alert #1 is closed: `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/com.google.guava/guava@"))]'` lists `pkg:maven/com.google.guava/guava@33.8.0-android` and no 33.6.0-android, and `gh api repos/aanbrn/axon5-dcb-courses/dependabot/alerts/1 --jq '.state'` answers `fixed`.
3. The `main` CI run of the merge commit is green.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path or trust-boundary file access was introduced.

## Self-Check: PASSED

- `gradle/libs.versions.toml`, `platform/build.gradle.kts` and the ADR file exist and hold the changes.
- Commits `3778c899` and `b01469a7` are ancestors of HEAD; 2 commits measured from the ledger base `5035f019`.
