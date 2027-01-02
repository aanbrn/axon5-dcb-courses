---
phase: quick-270102-cdi
plan: 01
subsystem: docs
tags: [adr, comments, governed-paths, ci, renovate, compose, gradle-testkit]

requires:
  - phase: quick-270101-ofy
    provides: the first slice of the retellings and the todo that listed the places left
provides:
  - every place that the todo listed as not compared cites its owner or records why it keeps its text
  - the facts that stood only in a copy, now in ADR-0007, ADR-0010, ADR-0016 and ADR-0041
affects: [retelling todo, phase-4]

actuals:
  tokens: 16800
  tasks: 3
  commits: 3

commits: 3
plan_head_before: 1474c9ce578abf83801735c5d0a0bc87ae8ee2f8
plan_head_after: adc9147b02208826869a71ede138848b5b1d70e7

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .github/workflows/ci.yml
    - governance/governed-paths.txt
    - qodana.yaml
    - renovate.json5
    - compose.yaml
    - scripts/ci/maven-central-mirror.init.gradle.kts
    - scripts/ci/retry-on-rate-limit.sh
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
    - docs/build-performance.md
    - .planning/PROJECT.md
    - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md

key-decisions:
  - "A copy goes only when its owner holds the fact and the fact is true today; a setting, an instruction, a short reason or a dated record stays"

patterns-established: []

requirements-completed: [DOC-03, INFRA-09, CICD-04]

coverage:
  - id: D1
    description: "No cut line is back in its place, and every fact that left a place stands at its owner"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "places.py origin/main facts.txt all <the five patches>: 221 cut lines and 47 facts, 0 failed"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every changed configuration file, workflow, script and Kotlin file means what it meant before, and the comments that a program reads are unchanged"
    requirement: "CICD-04"
    verification:
      - kind: other
        ref: "unchanged.py origin/main <eight files>: every file means the same"
        status: pass
    human_judgment: false
  - id: D3
    description: "Renovate finds and proposes the same"
    requirement: "INFRA-09"
    verification:
      - kind: other
        ref: "renovate --platform=local --dry-run=extract and --dry-run=lookup, diffed with the baseline"
        status: pass
    human_judgment: false
  - id: D4
    description: "The build, the Qodana gate and the whole lint pass on the last commit"
    verification:
      - kind: other
        ref: "./gradlew :build-logic:check, ./gradlew build, scripts/qodana.sh, both halves of scripts/lint.sh"
        status: pass
    human_judgment: false
  - id: D5
    description: "The statements that were wrong are corrected (the label of a sidecar move, the image tag of the runtime blueprint)"
    verification:
      - kind: manual_procedural
        ref: "compared with scripts/governance/check-governed-files.sh, gradle.properties and gradle/libs.versions.toml"
        status: pass
    human_judgment: true
    rationale: "No check asserts that a sentence is true"
  - id: D6
    description: "Each place keeps only what is its own, and the todo holds only what nobody has compared"
    verification: []
    human_judgment: true
    rationale: "Whether a remaining text is enough for its reader is a judgment that no check makes"

duration: 26min
completed: 2027-01-02
status: complete
---

# Quick task 270102-cdi: The second slice of the retellings Summary

**The places that the todo listed as not compared now cite their ADR, upstream record or version catalog, two wrong statements are corrected, and no setting or behaviour changed.**

## Performance

- **Duration:** 26 min
- **Started:** 2027-01-02T02:45:51Z
- **Completed:** 2027-01-02T03:11:22Z
- **Tasks:** 3
- **Files modified:** 21

## Task Commits

1. **Task 1: The documents and the planning files cite their owners** - `78894a2c` (docs)
2. **Task 2: The configuration files cite their owners** - `0eeeefdc` (docs)
3. **Task 3: CI, its scripts and the test fixture cite their owners** - `adc9147b` (docs)

## The places

| Place | Owner | What it says now | Where the fact that left it stands, or why the text stays |
| --- | --- | --- | --- |
| `compose.yaml`, header | ADR-0011, ADR-0005 | How to start, the link to ADR-0011, never to list `.env` as an `env_file` | The split, profiles, image source and fresh clone are in ADR-0011. The instruction stays with its reasons |
| `ci.yml`, `compose-smoke` job | ADR-0011, ADR-0005, ADR-0059 | Proves the two scenarios of ADR-0011, cites ADR-0005 for no token and ADR-0059 for the re-run | ADR-0011, ADR-0005, ADR-0059 |
| `maven-central-mirror.init.gradle.kts`, header | ADR-0016 | What it does, that a new URL goes into both files, `beforeSettings`, the Plugin Portal, what it never does | Who applies it, why the mirror is first and how far it is trusted are in ADR-0016 |
| `retry-on-rate-limit.sh`, header | ADR-0016 | What it does, a pointer to ADR-0016 for why, what it never does | The three attempts and their length, the Gradle classes, the disabled-repository message and the insecure option moved to ADR-0016 |
| ADR-0016, bullet on the two headers | itself | The two scripts are governed | Corrected: the headers do not carry its reasoning any more |
| `qodana.yaml`, comments | ADR-0018 | The profile of ADR-0018 and why `qodana.recommended` is no substitute | That the gate and the IDE agree is in ADR-0018. The other comments stay because each explains its own line |
| `ci.yml`, `qodana` job | ADR-0018 | The gate of ADR-0018, what the cache holds and leaves out | ADR-0018. The cache note is the job's own |
| `ci.yml`, `upstream-records` job | ADR-0031, ADR-0040, ADR-0016 | The advisory of ADR-0031, why Java and Gradle are set up, ADR-0016 for the cache | ADR-0031, ADR-0040, ADR-0016. The empty base is in the header of `changed-dependencies.sh` |
| `ci.yml`, `dependency-review` job | ADR-0057 | The review of ADR-0057, why the steps carry the conditions, why a fork skips the wait | ADR-0057 |
| `ci.yml`, `build` job | ADR-0010, ADR-0058, ADR-0012 | What the step runs, ADR-0010 for the parallel jobs, ADR-0058 for the named checks, why coverage verification is not in it | ADR-0010, ADR-0058, ADR-0012, and `docs/build-performance.md` for Build Scans |
| `ci.yml`, `integration-test` job | ADR-0010, ADR-0059, TEST-17 | Why the coverage belongs here, the order of the tasks, ADR-0059 for the re-run | ADR-0010, ADR-0059, TEST-17, and `.planning/codebase/INTEGRATIONS.md` for the anonymous pull |
| `GradleFixture.kt`, KDoc of the class | ADR-0033, ADR-0016 | When a test picks the included mode, the home outside Gradle, why no fixture build watches the file system, what an HTTP 429 does to a test | Loading modes, caches, daemon arguments are in ADR-0033, the mirror and the 429 path in ADR-0016. The file-system watching stays because no ADR says it |
| `renovate.json5`, three descriptions and one note | ADR-0046 | "the cooldown" instead of the number of days | ADR-0046. The setting `minimumReleaseAge` and the file name of a todo keep their number |
| ADR-0014, ADR-0045, ADR-0050 | ADR-0046 | The live sentences name the cooldown, not its days | ADR-0046. The sentence of 2026-11-23 and the survey table in ADR-0014 and the paragraph on quick task 261217-cas in ADR-0045 stay as dated records |
| ADR-0027, ADR-0051 | ADR-0046 | Unchanged | Dated records |
| ADR-0008, Docker Engine version | UP-0012 | Both image stores are accepted, CICD-02 needs a fixed engine, UP-0012 holds the rest | UP-0012 |
| `docs/tooling.md`, image store line | UP-0012 | Unchanged | An instruction for people, and UP-0012 and `scripts/doctor.sh` send the reader to it |
| `axon-server-runtime.md` of the spike skill | version catalog | The image is the variable of the compose files, from the catalog entry `image-axonserver` | Corrected: the tag was out of date. The release of the spike run stays as a record |
| `docs/build-performance.md`, speed-ups | `gradle.properties`, `courses.kotlin-jvm`, ADR-0010 | Each bullet gives the reason, and names the place of the setting when it is not `gradle.properties` | Values are in those files. The parallel collector of the Kotlin daemon is a default of Kotlin and stands nowhere now. The reasons stay because `gradle.properties` has no comments |
| `PROJECT.md`, row on INFRA-11 | the row itself | Unchanged | No ADR says that a dependency may move ahead of its BOM and that one release train moves together |
| `PROJECT.md`, row on the test suffixes | ADR-0010 | Cites ADR-0010 | The reasons and the conventions of the other runners moved to ADR-0010 |
| `PROJECT.md`, row on the sidecar lock files | ADR-0041 | Cites ADR-0041 | What the exemption covers and why moved to ADR-0041 |
| `PROJECT.md`, row on the TypeIDs | ADR-0007 | Cites ADR-0007, keeps the record of delivery | Why TypeID and why so early moved to ADR-0007 |
| `ROADMAP.md`, row TEST-11, TEST-12, TEST-14 | ADR-0010 | Cites ADR-0010 for the suffix rule and the runners | It cited the `PROJECT.md` row for a rule of ADR-0010 |
| `governed-paths.txt`, header | ADR-0041, ADR-0019, ADR-0058 | Points to ADR-0041 and ADR-0019 for module plugins, module build scripts, the residual and the vocabulary | Those ADRs. Corrected: a sidecar move can be exempt from the label. The other reasons stay because ADR-0041 leaves them to this file |
| `update-dependencies` skill, the "Why" lines | the skill, ADR-0046 | Unchanged | Each is the short reason of its own step or cites its ADR, and the steps refer to them |
| `18628` in `renovate.json5` and `.qodana/axon-plugin.properties` | each file for its tool | Unchanged | A constant Marketplace number that does not change with a release, so the copies cannot drift |

## The other comments inside the listed jobs of `ci.yml`

| Comment | Job | What happened |
| --- | --- | --- |
| "Spotless runs shfmt and taplo from PATH, ..." | `build` | Stays: why the step installs these tools, which no ADR says |
| "See docs/adr/0016-ci-dependency-downloads.md." | `build`, `integration-test`, `compose-smoke`, `upstream-records` | Stays: it cites the owner only |
| "On a failure and on a cancellation, which is how a job ends that hits its timeout, ..." | `build` | Stays: the reason for the `if` below it |
| "On a failure and on a cancellation (a timeout), like the build reports." | `integration-test`, `qodana` | Stays: the same reason in one line |
| "The JDK comes from .java-version; ... no mise tools." | `integration-test`, `compose-smoke` | Stays: why the job has no mise step |
| "Through the rate-limit wrapper like every Gradle step, see the header of this file." | `compose-smoke` | Stays: it points to the header of `ci.yml`, which cites ADR-0016 |
| "Only the wait script and the helper it sources, ..." | `dependency-review` | Stays: why the job checks the code out |
| "The wait of up to 30 minutes is at least the timeouts of the two submission jobs." | `dependency-review` | Cut: ADR-0057 holds the bound and its reason, and the setting is in the script |
| "The runner image provides gh and jq, and the runner sets GITHUB_REPOSITORY." | `dependency-review` | Stays: why the step installs and sets nothing |
| "Every advisory, because Dependabot raises an alert for every one of them ..." | `dependency-review` | Stays: the reason for `fail-on-severity`, citing ADR-0045 |
| "The Gradle version is submitted in the scope `development`, ..." | `dependency-review` | Stays: the reason for `fail-on-scopes` |
| "ADR-0012 owns the licence policy, ..." | `dependency-review` | Stays: it cites the owner |
| "A lookup of a third-party service on every run, ..." | `dependency-review` | Stays: the reason for `show-openssf-scorecard` |

## Corrections

- `governance/governed-paths.txt` denied that a sidecar move can be exempt from the label. It now points to ADR-0041,
  which states the exemption as `check-governed-files.sh` applies it.
- The runtime blueprint of the spike skill named an outdated Axon Server image tag.

The plan also called the parallel collector of the Kotlin daemon a wrong statement. The verifier showed from the logs of
the daemon that it was true. Nothing false stands in `docs/build-performance.md`, because the sentence went with the values.

After the verification, the orchestrator corrected four texts that it had named: two sentences of ADR-0008, the two places
that sent the reader to `GradleFixture` for a reason that only ADR-0033 holds now, and the line of
`.planning/codebase/CONCERNS.md` that quoted the old comment of `ci.yml`.

## Decisions Made

None beyond the plan. The five patches were applied as they stand: `docs.diff`, `compose.diff` and `ci-owners.diff`
with `git apply --index`, `config.diff` and `ci.diff` through the Edit tool, each proven with `git apply -R --check`.
No prompt was declined and no edit refused.

## Deviations from Plan

The executor needed no fix, and no text of its commits differs from the plan. The way of running some checks differs:

- **Compose stack:** started with `COMPOSE_DISABLE_ENV_FILE=1` in addition to the variables of the verify line, so that
  Compose reads no `.env`.
- **Gradle:** every call had `--no-watch-fs`, as the executor prompt asks.
- **Lint of task 3:** the two halves ran side by side, as the executor prompt asks, not one after the other as the plan
  says.
- **Final commit:** the verify commands of tasks 1 and 2 that the task 3 runs do not contain ran again on `adc9147b`, as
  the plan's verification asks.

## Review questions of ADR-0029

No "no" found. The change adds no code, class, state field or helper. Each moved fact stands in the ADR that already
decides its subject.

## Issues Encountered

None. Vale warns with `Google.Ranges` at `docs/adr/0050-...md` line 111, a sentence that this task did not touch.

The todo got no new entry: no further retelling was compared with an owner during the work. It stays in `pending/`.

## Known Stubs

None.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `places.py origin/main facts.txt all docs.diff compose.diff config.diff ci-owners.diff ci.diff` | 221 cut lines and 47 facts checked, 0 failed | content of `adc9147b` |
| `unchanged.py origin/main` with the eight files of task 3 | every file means the same | content of `adc9147b` |
| `git diff --exit-code --merge-base origin/main --` with the paths of task 3 | no diff | content of `adc9147b` |
| `generate-claude-md`, then `git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md` | Generated 6/6 sections, no diff | `adc9147b` |
| `mise x -- ./gradlew checkAdrs architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | `78894a2c`, and again inside `build` |
| `mise x -- ./gradlew checkQodanaConfiguration checkImageReferences checkClaudeGovernanceSettings spotlessCheck --console=plain` | BUILD SUCCESSFUL | content of `0eeeefdc`, and again inside `build` |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL in 5m 48s, the four TestKit lanes executed | content of `adc9147b` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL | content of `adc9147b` |
| `scripts/qodana.sh` | exit 0, 0 problems, "analysing the committed HEAD adc9147b" | `adc9147b` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps, 19 passed | `adc9147b` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed | `adc9147b` |
| `mise x -- scripts/ci/test-retry-on-rate-limit.sh` | 57 passed, 0 failed | content of `adc9147b` |
| `mise x -- scripts/ci/test-wait-for-dependency-snapshots.sh` | 167 passed, 0 failed | content of `adc9147b` |
| `mise x -- scripts/governance/test-governed-paths.sh` | 2 passed, 0 failed | `adc9147b` |
| `mise x -- scripts/governance/test-check-governed-files.sh` | 172 passed, 0 failed | `adc9147b` |
| Renovate `--dry-run=extract` and `--dry-run=lookup`, without a token, diffed with the run before task 2 | no difference (185 dependencies, 9 proposed updates) | `adc9147b` |
| `docker compose up -d --wait` under `courses-cdi`, then `down -v` | both services healthy, then removed with their volumes | `adc9147b` |

"Content of" means that the command ran on the staged tree that the commit holds.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The pull request needs the label `governance-approved`, because six changed files are governed:
  `.github/workflows/ci.yml`, `governance/governed-paths.txt`, `qodana.yaml`, `renovate.json5` and the two scripts
  under `scripts/ci/`. Nothing was pushed.
- The row in `.planning/STATE.md` is left to the orchestrator.

## Self-Check: PASSED

The three commits `78894a2c`, `0eeeefdc` and `adc9147b` are ancestors of `HEAD`, and the tree held no other change
before this file was written.

---
*Quick task: 270102-cdi*
*Completed: 2027-01-02*
