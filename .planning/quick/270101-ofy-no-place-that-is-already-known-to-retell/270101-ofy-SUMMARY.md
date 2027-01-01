---
phase: quick-270101-ofy
plan: 01
subsystem: docs
tags: [adr, comments, renovate, ci, build-logic, compose]

requires: []
provides:
  - The places known to retell a decision cite its owner and keep only their own setting, instruction or short reason
  - Seven facts that stood only in comments stand in ADR-0016, ADR-0033 and ADR-0046
  - The retelling todo holds only the sweep and the places nobody has compared yet
affects: [the pending todo on retellings]

actuals:
  tokens: 22751
  tasks: 3
  commits: 3
plan_head_before: 58298927cd8aa46ed2a38a131ee0385a3002af8e
plan_head_after: a71fd273cfa516e8cf9f7e3eb2adff589e97145f

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - renovate.json5
    - .github/workflows/ci.yml
    - build-logic/build.gradle.kts
    - scripts/ci/functional-test-inputs.sh
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
    - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md

key-decisions:
  - "None beyond the plan: its texts went in as they stand"

requirements-completed: [CICD-04, DOC-03, UPS-01]

coverage:
  - id: D1
    description: "The cut copies are gone from their places and the covered facts stand at their owners"
    verification:
      - kind: other
        ref: "places.py origin/main facts.txt all <five patches>: 328 cut lines and 43 facts checked, 0 failed"
        status: pass
    human_judgment: false
  - id: D2
    description: "The configuration files, workflows, scripts and Kotlin files mean what they meant before, and comments that a program reads are unchanged"
    verification:
      - kind: other
        ref: "comments-only.py origin/main over the ten files"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build"
        status: pass
      - kind: other
        ref: "scripts/qodana.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "Renovate finds and proposes the same"
    verification:
      - kind: other
        ref: "Renovate extract and lookup dry runs, merge base against the branch"
        status: pass
    human_judgment: false
  - id: D4
    description: "The wrong statements are corrected at their owners (ADR-0009, ADR-0011, ADR-0034, UP-0030 and the CodeQL marker)"
    verification: []
    human_judgment: true
    rationale: "No check reads whether an ADR or upstream record statement is true."
  - id: D5
    description: "Each place keeps only what is its own, and the todo holds only what is left"
    verification: []
    human_judgment: true
    rationale: "Whether a remaining line is a reason the reader needs or still a retelling is a judgment."

duration: 30min
completed: 2027-01-01
status: complete
---

# Quick task 270101-ofy: known retellings cite their owners

**The places known to retell a decision now cite its owner in 25 files, with no behavior changed, and the todo holds
only the sweep over the rest of the repository.**

## Performance

- **Duration:** about 30 min
- **Started:** 2027-01-01T11:20:50Z
- **Completed:** 2027-01-01T11:51:18Z
- **Tasks:** 3
- **Files modified:** 25

## Task Commits

1. **Task 1 (documents, skills, planning files)** - `755ebaa6`
2. **Task 2 (configuration files, compose stack)** - `e9f62881`
3. **Task 3 (CI, build-logic, todo)** - `a71fd273`

## The places

| Place | Owner | What it says now | Where each fact that left it stands, or why the text stays |
| --- | --- | --- | --- |
| `.planning/PROJECT.md`, Validated line and the Gradle 9.9.3 row | ADR-0046 | "the cooldown of ADR-0046", "an exception to the Renovate cooldown" | The number of days: ADR-0046 |
| `.planning/PROJECT.md`, `Coming from aggregates` row | ADR-0044, `docs/templates/adr.md` | The shape of the template, DOC-03, ADR-0044 | Shape check: the template. Author's reading and removed reader test: ADR-0044. Stays: the reason from UAT gap G-03-116, which no ADR holds |
| ADR-0009, two sentences on `:doctor` | ADR-0034 | The path appears in ADR-0034 | Corrected: they named ADR-0011 |
| ADR-0034, lists of the checks | `docs/tooling.md`, `scripts/doctor.sh` | A link to Environment check; the skipped checks call `local_only` | The lists: `docs/tooling.md` and the script. Corrected: the container engine is not pinned |
| `ci.yml`, `doctor` job comment | `docs/tooling.md`, `scripts/doctor.sh` | Where each list stands | Same as above |
| `docs/build-performance.md`, scenario table | `build-performance.scenarios` | The comment above each scenario says what it measures | The scenarios file |
| `.planning/spikes/CONVENTIONS.md`, versions | version catalog | No version | The catalog. Both versions were out of date |
| `CONVENTIONS.md` and `MANIFEST.md`, Docker Engine version | UP-0012 | Point to UP-0012 | UP-0012. The spike table of `MANIFEST.md` stays, a record of finished work |
| `update-dependencies`, number of days | ADR-0046 | "the cooldown", "today minus the cooldown", the `minimum_release_age` of `mise.toml` | ADR-0046. Stays: the `7` in the command of the container step, an instruction that needs its number |
| `update-dependencies`, `18628` | `.qodana/axon-plugin.properties` | `<marketplaceId>` of that file | The properties file. `renovate.json5` keeps its setting; the todo names the two homes |
| `update-dependencies`, why `mise.upstream.lock` is left alone | `renovate.json5` custom manager comment | Renovate does not update it | The custom manager comment |
| `update-dependencies`, mise lock file maintenance | ADR-0046 | Steps and why they matter, safe mode | How the hold works: ADR-0046 |
| `update-dependencies`, `select-agent-skills`, survey tables as records | ADR-0014, Survey | Where to read and write a verdict | ADR-0014 |
| `compose/infra.yaml`, header, hostname, DCB, probe | ADR-0011 | One line each | ADR-0011. Dropped: gRPC clients of Phase 3, wrong today |
| `01-service-databases.sh`, header | ADR-0011, mount comment in `compose/infra.yaml` | What it creates, where it is said when it runs | ADR-0011 and the mount comment. Stays: how passwords reach psql |
| `INTEGRATIONS.md`, no init container | ADR-0011 | Cites ADR-0011 | ADR-0011 |
| ADR-0011, gRPC clients | `ROADMAP.md`, Phase 6 | Service containers of Phase 6 | Corrected: Phase 3 ended without a service container |
| `mise.toml`, Vale and typos | ADR-0019 | The ADR and what the registry names resolve to | What each tool lints: ADR-0019 |
| `mise.toml`, libzip | UP-0009 | The one-line reason of a marker | UP-0009 |
| `mise.toml`, MCP servers | ADR-0014 | Cites ADR-0014 | Approval and missing automerge: ADR-0014 |
| `.qodana/profiles/courses.xml` | ADR-0018 | Renovate alone keeps the wrapper current | Cooldown: ADR-0018 and ADR-0046. Stays: why the inspection is off |
| `codeql.yml`, matrix marker | UP-0010 | CodeQL cannot extract the Kotlin sources of this build | Corrected: it named Kotlin 2.4.21 and suspected Isolated Projects. Details: UP-0010 |
| `codeql.yml`, Initialize marker | UP-0010 | Unchanged | Right today, names no version, and UP-0010 lists both markers |
| `renovate.json5`, cooldown, npm, mise, Gradle, digest, JDK comments | ADR-0046, UP-0030 | One or two lines each | ADR-0046 and UP-0030. Moved to ADR-0046: what the npm rule covers, the Renovate page on its check for lock file maintenance, that Renovate does not read the setting of mise |
| `renovate.json5`, security PRs, Maven, MCP servers | ADR-0045, ADR-0050, ADR-0016, ADR-0014 | Cite the ADR; keep the order a rule needs and the two lists to keep equal | Those ADRs |
| `renovate.json5`, note on the Qodana image | ADR-0018 | Unchanged | A pull request shows it to a person (ADR-0048) and it says what to do with their IDE |
| UP-0030, removal criteria | `renovate.json5` | The rule, its comment and the words in the ordering comment go | Corrected: they named a sentence that is gone |
| `REUSE.toml`, `NOTICE`, Kotlin backend skills | their license | Unchanged | The annotation and notice that the license of the changed copy asks for |
| `ci.yml`, header on downloads | ADR-0016 | What a Gradle job calls, and the ADR | ADR-0016. Moved there: why `qodana` has no retry. Stays: why the local actions need a zizmor ignore |
| `ci.yml`, `functional-test` job and steps | ADR-0033, ADR-0016 | What each step needs at its line | Those ADRs. Moved to ADR-0033: Gradle writes the XML of a lane at its end. Stays: only main saves, the two path lists are equal, results stay 30 days |
| `build-logic/build.gradle.kts`, suite, caches, TestKit home, lanes | ADR-0033 | What each task is for and when to rebalance | ADR-0033. Moved there: several processes can share a TestKit home |
| `build-logic/build.gradle.kts`, test logging and mirror switch | ADR-0016 | A short reason each | ADR-0016 |
| `build-logic/build.gradle.kts`, three constructs | ADR-0035 | detekt is the gate here, because of the language version | Which constructs and versions: ADR-0035 |
| `functional-test-inputs.sh`, header | ADR-0033 | The decision's owner, the base, the three input groups, how to add one | ADR-0033. Moved there: the other Gradle jobs configure the build scripts that are no inputs |
| `GradleFixture.kt`, KDoc of `FIXTURE_DAEMON_JVM_ARGUMENTS` | ADR-0033 | Why the two heap arguments are listed | The other two arguments and the heap dump: ADR-0033 |

Corrections at the owners: ADR-0009 (`:doctor` stands in ADR-0034), ADR-0011 (gRPC clients come with Phase 6),
ADR-0034 (no second list of the checks, the engine is not pinned), UP-0030 (removal criteria). One correction to the
task text, as the plan says: only the first of the two comments in `codeql.yml` was stale.

## Decisions Made

None - followed the plan as specified. The change adds no class, no state field and no helper, so the lines that
question 5 of ADR-0029 asks for code are not due. What it moved went from a comment to the ADR the comment already
cited.

## Deviations from Plan

**1. The SUMMARY is not committed.** Task 3, step 6 of the plan commits it alone; the dispatch instruction says to
leave it uncommitted, and that was followed.

**2. A refused command.** Before the compose start, a check that included `test -e .env` was refused by the secret read
guard hook. No part of it ran. The file was not looked for another way; the project, volume and port checks ran alone.
`docker compose` would load a `.env` of the worktree root if one existed, which was therefore not checked.

**3. Renovate lookup repeated on the merge base.** On the final commit the lookup differed from the record of Task 2
in `@upstash/context7-mcp` only (4.9.20 proposed, where the record showed 4.9.22 pending). As the plan says for the age
of a release, the lookup ran again on a clone of the merge base, and it equals the final one. Why the runs of 11:23
still showed 4.9.22 pending, although 4.9.20 had passed seven days at 11:03, was not investigated.

No auto-fixed issues. No text or count of the plan had to change.

## Issues Encountered

- One detail of the old header of `functional-test-inputs.sh` is not spelled out in ADR-0033: that an entry of the
  governed list, like a file name, is printed only inside the `::stop-commands::` block. The ADR states it for the file
  listing. The code shows it (`print_files "$entry"` and the comment of `print_files`). The plan cut the paragraph as it
  stands, so the text was applied unchanged.
- The `renovate` lint step printed that RE2 is not usable and passed. No regular expression changed.
- No new retelling was added to the todo: none was met beyond those the patch already lists.

## After the verification

The verifier found one cut fact without an owner: that Yarn's lead maintainer published `@yarnpkg/libzip@3.2.2` by hand.
It stood only in the comment of `mise.toml`, and UP-0009 said "a person". UP-0009 names the publisher now, checked
against the npm registry. The update note of ADR-0034 no longer says that each of the lists of checks had gaps, because
one of them was complete. Commit `402d24a3`; `checkAdrs`, `checkUpstreamRecords`, `spotlessCheck` and the lint without the
shell tests (19 of 19) pass on it.

## Verification

Commits: `755ebaa6` (task 1), `e9f62881` (task 2), `a71fd273` (task 3, the last commit). Checks named for an earlier
commit ran on the staged content that became it, unless they say otherwise.

| Command | Result | Commit |
| --- | --- | --- |
| `places.py origin/main facts.txt 1 docs.diff` | 49 cut lines, 11 facts, 0 failed | `755ebaa6`, again on `a71fd273` |
| `gsd-tools.cjs generate-claude-md`, then `git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md` | 6/6 sections, no diff | `755ebaa6`, `e9f62881`, again on `a71fd273` |
| `./gradlew checkAdrs architectureTest spotlessCheck` | BUILD SUCCESSFUL | `755ebaa6` |
| `lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations skill-mapping` | 9 of 9 passed | `755ebaa6` |
| `git apply -R --check config.diff`, then `ci.diff` | both pass | `e9f62881`, `a71fd273` |
| `comments-only.py origin/main` (six files of task 2) | comments only | `e9f62881`, again on `a71fd273` |
| `places.py origin/main facts.txt 2 config-owners.diff config.diff` | 107 cut lines, 17 facts, 0 failed | `e9f62881`, again on `a71fd273` |
| Renovate `--dry-run=extract` against the record before the change | no difference, 185 dependencies | `e9f62881`, again on `a71fd273` |
| Renovate `--dry-run=lookup` against the record, later against the merge base clone | no difference, 9 proposed updates | `e9f62881`; `a71fd273` against `57f935ed` |
| `./gradlew checkAdrs checkUpstreamRecords checkQodanaConfiguration architectureTest spotlessCheck` | BUILD SUCCESSFUL | `e9f62881`, again on `a71fd273` |
| `lint.sh renovate cooldown compose actionlint zizmor shellcheck typos vale editorconfig link-anchors link-cycles claude-md` | 12 of 12 passed | `e9f62881` |
| `docker compose up -d --wait`, `down -v` (project `courses-ofy`) | both services healthy, removed | `e9f62881`, again on `a71fd273` |
| `comments-only.py origin/main` (four files of task 3) | comments only | `a71fd273` |
| `places.py origin/main facts.txt all <five patches>` | 328 cut lines, 43 facts, 0 failed | `a71fd273` |
| `git diff --exit-code --merge-base origin/main --` the five files that stay | no diff | `a71fd273` |
| `scripts/ci/test-functional-test-inputs.sh` | 186 passed, 0 failed | `a71fd273` |
| `./gradlew :build-logic:check` | BUILD SUCCESSFUL, the four lanes executed | `a71fd273` |
| `./gradlew build` | BUILD SUCCESSFUL | `a71fd273` |
| `mise x -- scripts/qodana.sh` | exit 0, 0 problems, HEAD `a71fd273` | `a71fd273` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 of 19 passed, 0 skipped | `a71fd273` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 of 1 passed | `a71fd273` |

Every Gradle call ran with `--console=plain --no-watch-fs`.

## User Setup Required

None. For the orchestrator, as the plan says: the row in `.planning/STATE.md`, and the label `governance-approved` from
the author, because seven changed files are governed.

## Next Phase Readiness

The todo stays pending with the sweep and the places nobody has compared yet.

## Self-Check: PASSED

The three commits are ancestors of HEAD and this file exists.
