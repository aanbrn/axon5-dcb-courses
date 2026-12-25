---
phase: quick-261224-uh3
plan: 01
subsystem: ci
tags: [renovate, maven, mirror, adr-0016]
requires:
  - phase: ADR-0016
    provides: the Maven Central mirror that CI already downloads through
provides:
  - a Renovate package rule that asks the mirror first for every Maven lookup, with Maven Central and the Plugin Portal behind it
  - the amendment of 2026-12-24 of ADR-0016
affects: [renovate.json5, settings files that declare repositories, dependency-update pull requests]
actuals:
  tokens: 5878
  tasks: 3
  commits: 4
plan_head_before: 451c51fbe97b8ee768bc6463b9ec67e0036e4342
plan_head_after: 49245c7e7061f2e1a509459570799b4387f806ec
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - renovate.json5
    - docs/adr/0016-ci-dependency-downloads.md
    - scripts/ci/maven-central-mirror.init.gradle.kts
    - .github/workflows/ci.yml
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt
    - .planning/todos/completed/2026-12-24-point-the-renovate-maven-lookups-at-a-maven-central-mirror.md
key-decisions:
  - Renovate asks the mirror, then Maven Central, then the Plugin Portal for every maven-datasource lookup; the rule sits after the cooldown rules so the npm rule stays first
requirements-completed: [CICD-04]
coverage:
  - id: D1
    description: Every Renovate Maven lookup asks the mirror first and still works with Maven Central disabled
    requirement: CICD-04
    verification:
      - kind: other
        ref: "automated gate of Task 1 (renovate lint step and two lookup dry runs)"
        status: pass
    human_judgment: false
  - id: D2
    description: ADR-0016 carries the amendment of 2026-12-24 and no old statement on what Renovate reads
    verification:
      - kind: other
        ref: "automated gate of Task 2"
        status: pass
    human_judgment: false
  - id: D3
    description: The init script, ci.yml and the KDoc say where Renovate's Maven lookups go, and the todo is closed
    verification:
      - kind: other
        ref: "automated gate of Task 3"
        status: pass
    human_judgment: false
  - id: D4
    description: The hosted Renovate run after the merge rebases pull request 276 and leaves no group branch unchanged
    verification: []
    human_judgment: true
    rationale: Only Mend's shared addresses meet the throttling, so no local run can show it
duration: 35min
completed: 2026-12-24
status: complete
---

# Quick task 261224-uh3: Renovate Maven lookups through the mirror Summary

**Renovate now asks Google's Maven Central mirror first for every Maven dependency, with Maven Central and the Gradle
Plugin Portal behind it, proven by local lookup dry runs; ADR-0016 is amended and the todo is closed.**

## Performance

- **Duration:** 35 min
- **Started:** 2026-12-24T15:46:56Z
- **Completed:** 2026-12-24T16:22:12Z
- **Tasks:** 3
- **Files changed:** 6

## Accomplishments

- One package rule in `renovate.json5` (`matchDatasources: ["maven"]`, three `registryUrls`), right after the cooldown
  rules; the npm cooldown rule is still the first package rule.
- The gradle manager's `ignorePaths` is removed and the docker-compose comment now stands alone.
- ADR-0016 amendment of 2026-12-24, and the three comments that restated the old rule are corrected.

## Task Commits

1. **Task 1: rule and dry runs** - `3bf1fb91` (chore)
2. **Task 2: ADR-0016 amendment** - `546aaa3c` (docs)
3. **Task 3: comments** - `e0128751` (docs); **todo closed** - `49245c7e` (docs)

## Dry-run proof

Renovate 45.38.0 (the `mise.toml` pin), `--platform=local --dry-run=lookup`, managers `gradle` and `custom.regex`, no
token, a fresh base directory per run. 28 dependency entries, 27 distinct Maven packages.

Distinct packages per registry:

| Registry     | Looked up, before | Found, before | Looked up, after | Found, after | Found, Maven Central disabled |
| ------------ | ----------------- | ------------- | ---------------- | ------------ | ----------------------------- |
| Mirror       | 0                 | 0             | 27               | 26           | 26                            |
| Maven Central | 22               | 21            | 22               | 21           | 0                             |
| Plugin Portal| 26                | 26            | 27               | 27           | 27                            |

- **First registry asked:** before, Maven Central for 22 packages and the Plugin Portal for 5; after, the mirror for 27.
- **Which registry served each package:** every library was served by all three, except
  `org.gradle.toolchains:foojay-resolver` (Plugin Portal only, HTTP 200 without a redirect).
- **Plugin markers:** `org.jetbrains.kotlin.jvm`, `org.jetbrains.kotlin.plugin.spring`, `org.springframework.boot`,
  `dev.detekt` and `org.jetbrains.dokka`. Before, only the Plugin Portal served them; after, the mirror and the Plugin
  Portal do, and Renovate skips Maven Central for each.
- **Maven Central disabled by a host rule:** no warning, no failed lookup, the same proposals as the normal run.
- **Extracted registry lists:** before, libraries had Maven Central and the Plugin Portal, markers the Plugin Portal and
  `ktfmt` none. After, the libraries' extracted lists also end with the mirror URL, because the gradle manager now reads
  the init script; the rule overrides the lists at lookup time.
- **Proposals, before and after:** the same (package file, name) pairs and versions. The only difference is one pending
  flag: `org.springframework.boot:spring-boot-dependencies` 4.2.1 turned pending, because the mirror's copy time is later
  than Maven Central's. It leaves the seven days about 2026-12-25 02:21 UTC. The other proposals
  (`java-uuid-generator` 5.2.1, `kotest-bom` 6.3.0 and the Spring Boot plugin 4.2.1) were pending before and after.
- **Expected warnings in every run:** "RE2 not usable" and "GitHub token is required for some dependencies".

**Difference from the task wording:** the task speaks of maven and gradle datasource lookups. The rule matches only the
`maven` datasource, because Renovate has no `gradle` datasource and the wrapper's `gradle-version` datasource does not
read Maven Central.

## Search for other statements

`git grep -n -i -E "renovate"` filtered for mirror, declare and repositor, outside `.planning/quick`,
`.planning/phases` and `.planning/debug`: no statement outside this plan's files says that Renovate reads only the
declared repositories or never sees the mirror. `.planning/codebase/INTEGRATIONS.md` names local builds only and is left
to the next map refresh.

## Verification

Each command ran from the checkout root.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- /bin/bash scripts/lint.sh renovate` | passed | working tree committed as `3bf1fb91` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | working tree committed as `3bf1fb91` |
| `mise x -- renovate --platform=local --dry-run=lookup` (before, normal, Maven Central disabled) | all exit 0 | `451c51fb` (before), then the tree of `3bf1fb91` |
| Task 1 automated gate (run twice, the second as the tracer gate) | GATE task-1 PASSED | `3bf1fb91` |
| `mise x -- ./gradlew checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain -q` | exit 0 | `546aaa3c` |
| `mise x -- /bin/bash scripts/lint.sh editorconfig typos vale latin-script link-cycles link-anchors` | 6 steps passed | `546aaa3c` |
| Task 2 automated gate | GATE task-2 PASSED | `546aaa3c` |
| `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain -q` | exit 0 | `e0128751` |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL | `e0128751` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL (mostly from cache and up to date) | `e0128751` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261224-uh3" mise x -- scripts/qodana.sh` | exit 0, 0 problems, HEAD `e0128751` | `e0128751` |
| `mise x -- /bin/bash scripts/lint.sh` (inside the Task 3 gate) | 18 steps passed, 0 failed | `49245c7e` |
| Task 3 automated gate | GATE task-3 PASSED | `49245c7e` |

## Decisions Made

None beyond the plan.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Two claims of the planned ADR text narrowed to what the evidence shows**
- **Found during:** Task 2
- **Issue:** the plan's "What happened" said the lookups of all four stopped groups had succeeded; the todo shows that
  only for `github-actions`. The plan's residual said Renovate asks Maven Central on every lookup; it skips Maven Central
  for plugin markers.
- **Fix:** the ADR claims the successful lookups for `github-actions` only and says "for every library".
- **Files modified:** `docs/adr/0016-ci-dependency-downloads.md`
- **Committed in:** `546aaa3c`

**Total deviations:** 1 auto-fixed. No scope change.

## Issues Encountered

- The plan expected that the init script adds no package file. It is now listed as a package file with no dependency, as
  other build files without versions are, so nothing is proposed for it.
- Vale flagged `BOMs` and `datasource` in the amendment, and `spotlessCheck` flagged one long comment line in the init
  script; both were fixed in the text before the commit.
- The work ran on the worktree branch `worktree-agent-a9c0d0f595d66d880`, not on the branch the plan names.

## User Setup Required

None.

## Next Steps

For the orchestrator:

- The pull request touches governed paths (`renovate.json5`, `scripts/ci/**`, `.github/**`) and needs the
  `governance-approved` label.
- After the merge and the main CI run, check the first hosted run: pull request 276 is rebased, the job log names the
  mirror and has no "A dependency lookup failed in this run - leaving the group branch unchanged".

## Self-Check: PASSED

The changed files and the SUMMARY exist, and the commits `3bf1fb91`, `546aaa3c`, `e0128751` and `49245c7e` are ancestors
of HEAD.

---
*Quick task: 261224-uh3*
*Completed: 2026-12-24*
