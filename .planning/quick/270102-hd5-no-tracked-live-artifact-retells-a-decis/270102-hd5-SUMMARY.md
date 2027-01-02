---
phase: quick-270102-hd5
plan: 01
subsystem: docs
tags: [adr, comments, qodana, doctor, buildpacks, settings-schema]

requires:
  - phase: quick-270102-cdi
    provides: the second slice of the retellings and the todo that tracks the rest
provides:
  - every place compared with ADR-0005, 0008, 0011, 0018, 0034, 0051, 0053 and UP-0012 cites its owner
  - the reasons for the buildpacks in ADR-0008 and the image store of the first runs in UP-0012
affects: [Phase 6 container images]

actuals:
  tokens: 7101
  tasks: 1
  commits: 1
plan_head_before: d91ea189bd50e497ceb10b3c5157ba43c3d3031b
plan_head_after: bbf4dec39848afe75a69d6482f9974c7198543fa

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
    - .planning/PROJECT.md
    - .planning/ROADMAP.md
    - .planning/codebase/CONCERNS.md
    - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
    - .qodana/entry-points.xml
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - config/json-schemas/claude-code-settings.properties
    - docs/adr/0008-container-images-with-buildpacks.md
    - docs/adr/0034-doctor-diagnoses-the-environment.md
    - docs/local-runtime.md
    - docs/upstream/0012-docker-containerd-platform-export.md
    - scripts/doctor.sh
    - scripts/qodana.sh

key-decisions:
  - "A copy goes only when its owner holds the fact and the fact is true today; a reader keeps at the line what it does, an instruction or a short reason"
  - "Two places contradict ADR-0008 and stay unchanged, because an approved requirement stands behind each: the author decides"

patterns-established: []

requirements-completed: [DOC-03, TOOL-03]

coverage:
  - id: D1
    description: "The places of the plan cite their owners and no cut line is back"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- python3 -I check.py origin/main facts.txt docs.diff governed.diff (blocks of the PLAN)"
        status: pass
    human_judgment: true
    rationale: "The check proves that the cut lines are gone. That no other tracked live text retells one of these decisions rests on the comparison made while planning, which no test repeats."
  - id: D2
    description: "Each fact that left a place stands at its owner"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "check.py: 12 facts of facts.txt at their owners"
        status: pass
    human_judgment: false
  - id: D3
    description: "The texts that contradicted an owner agree with it: the PROJECT.md row, the ROADMAP line, the owner of the Axoniq terms in CONCERNS.md and the sentence of ADR-0034"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Whether two texts agree in meaning is a reading judgment."
  - id: D4
    description: "The two scripts, the Gradle plugin, the entry-point list and the schema pin differ in their comments only, and doctor.sh prints the same help text"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "check.py: 5 files compared without their comments, the help text included"
        status: pass
      - kind: other
        ref: "scripts/test-qodana.sh, scripts/test-doctor.sh, ./gradlew build, scripts/qodana.sh"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo holds the comparison with the other ADRs, four places that nobody has compared and two contradictions that wait for the author"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Whether the todo is complete is a reading judgment."

duration: 39min
completed: 2027-01-02
status: complete
---

# Quick Task 270102-hd5: Runtime and Tool Decisions Cited, Not Retold

**Fourteen files cite ADR-0005, 0008, 0011, 0018, 0034, 0051, 0053 or UP-0012 instead of retelling them, with no
change of behaviour.**

## Performance

- **Duration:** 39 min
- **Started:** 2027-01-02T05:59:26Z
- **Completed:** 2027-01-02T06:38:03Z
- **Tasks:** 1
- **Files modified:** 14

## Task Commits

1. **Task 1: Each place cites its owner, and each fact stands there** - `bbf4dec3` (docs)

The orchestrator commits this SUMMARY.

## The places that changed

| Place | Owner | What happened | What it says now |
| --- | --- | --- | --- |
| `CONCERNS.md`, "Axon Server licence window" | ADR-0005 | Cut: how the token is passed and why CI needs none. Corrected: the line numbers of `compose/infra.yaml` | A contributor can give the server a Platform token, and ADR-0005 decides how it is passed and why CI needs none. Lines 15-17. The 24 hours stay with their ADR, because the concern is about that value |
| `CONCERNS.md`, "Axon Server in dev mode" and "Default database passwords in compose" | `compose/infra.yaml` | Corrected: the line numbers | 6-30 for the service and 58-61 for the passwords |
| `CONCERNS.md`, "Axoniq commercial components" | ADR-0005, ADR-0012 | Corrected: it gave ADR-0005 for the framework modules too | ADR-0005 for the server, ADR-0012 and `governance/dependency-licences.json` for the modules, and both ADRs are revisited when the terms change |
| `docs/local-runtime.md`, "CI uses no token" | ADR-0005 | Cut | The next paragraph links the ADR |
| `PROJECT.md`, row on the images | ADR-0008 | Cut. Moved to ADR-0008: one approach for every image, the SBOM, the rebase and the memory calculator. Corrected: the open question on pnpm | The row names CICD-02, gives ADR-0008 as the reason and says that Phase 6 builds the images |
| `ROADMAP.md`, phase 6, Research | ADR-0008 | Corrected: it listed as open what ADR-0008 answers | Research whether the settings of ADR-0008 still hold for the current Paketo releases |
| `container-images.md` of the spike skill | ADR-0008 | Cut: the rule of the memory calculator and the times of the Boot image | The measured example (200 threads, 512 MB) with the ADR section, the time of the nginx image, and the ADR section for the Boot image |
| `scripts/qodana.sh`, header | ADR-0018, ADR-0051, ADR-0053 | Cut: why the list is installed, the cache, how the plugin is checked, why the schema is a copy, how the pull is bounded | What the launcher writes, mounts, refuses and pulls, the work directory and the exit codes, each with its ADR |
| `scripts/qodana.sh`, comment in `run_analysis` | ADR-0018 | Cut: the measurement | The analysis cache of an earlier run gives false findings, so it goes, and the Gradle home stays |
| `.qodana/entry-points.xml`, comment | ADR-0018 | Cut: why Spring, why no Axon, why full names | ADR-0018 decides the annotations, `checkQodanaConfiguration` pins the list, and why the file has the form of `.idea/misc.xml` |
| `courses.governance.gradle.kts`, comment above `checkQodanaConfiguration` | ADR-0018 | Cut: the deviations and their reasons | The policy that ADR-0018 decides, and that an edit the block does not mirror fails the build |
| `scripts/doctor.sh`, comment above `check_image_store` | ADR-0008, UP-0012 | Cut: the version, the defect and which store was verified. Moved to UP-0012: the last one | ADR-0008 accepts both stores, when the check passes and warns, and how it reads the version and the store |
| `scripts/doctor.sh`, comment above `check_claude_plugins` | ADR-0034 | Cut: that it runs no command of Claude Code and why, and what it prints | Which records count, and that ADR-0034 (Another tool's state file) decides the reading and the output |
| ADR-0034, "One implementation per check" | itself and the script | Corrected: without Java no delegated check ends as `skip` | The `java` check fails, and the `gradle` check ends as `warn` and says that it skipped the delegated ones |
| `claude-code-settings.properties`, comment | ADR-0051 | Cut: which tools read the schema, why it is a copy and the date of the commit | The pin of the schema of `.claude/settings.json`, and that ADR-0051 says why the repository keeps a copy |

ADR-0008 and ADR-0034 have an update note, and UP-0012 has a new `updated` date.

## The places that keep their text

| Place | Owner | Why it stays |
| --- | --- | --- |
| `docs/local-runtime.md`, the licence bullets, the ports, `compose/versions.env` and "Check your environment"; `docs/tooling.md`, "Environment check (doctor)", Qodana, the schema, the image store and the pull timeout | ADR-0005, ADR-0011, ADR-0018, ADR-0034, ADR-0051, ADR-0053, UP-0012 | Pages for people say what they meet and do (ADR-0048), and they link the ADR |
| `scripts/doctor.sh`, header, `check_codex`, the platform token and `CONTAINERD_STORE_MIN_DOCKER` | ADR-0034, ADR-0005, UP-0012 | The header is the `--help` text. The others are a fact about the tool, a short reason with the ADR, and why the line has no `UPSTREAM` marker |
| `scripts/qodana.sh`, every other comment | ADR-0018, ADR-0051, ADR-0053 | The contract of each function, and why pull request content cannot redirect a download |
| `.qodana/axon-plugin.properties`, `.qodana/profiles/courses.xml`, `qodana.yaml`, `QodanaConfigurationCheck.kt`, `QodanaEntryPointRules.kt` and the test of the check | ADR-0018 | Each explains its own setting, contract or message, and cites the ADR |
| `compose.yaml`, `compose/infra.yaml`, `.env.example`, `courses.compose-versions.gradle.kts`, `ComposeVersions.kt`, `ImageReferenceCheck.kt`, `.github/SECURITY.md` | ADR-0005, ADR-0011 | Each explains its own setting or construct. No finding for ADR-0011 |
| `ci.yml`, the jobs `qodana`, `compose-smoke` and `doctor` | ADR-0005, ADR-0011, ADR-0018, ADR-0034 | Settled by 270102-cdi |
| `INTEGRATIONS.md`, `STACK.md`, `ARCHITECTURE.md` and `STRUCTURE.md` of the codebase map, and the loopback line of `CONCERNS.md` | ADR-0005, ADR-0011, ADR-0018, ADR-0034 | They name files and settings and cite the ADR where a rule stands behind them |
| `update-dependencies`, the plugin and the schema; ADR-0020 and ADR-0054 | ADR-0005, ADR-0018, ADR-0051 | The procedure that the ADRs leave to the skill, and two ADRs that use a decision as a reason and cite it |
| `settings-schema.sh`, `courses.formatting.gradle.kts`, `_typos.toml`, `REUSE.toml`, `NOTICE`, `tooling/doctor/build.gradle.kts` | ADR-0051, ADR-0034 | The contract of the script, the short reason of an entry, and what a licence asks for |
| `test-qodana.sh`, `test-doctor.sh` | ADR-0018, ADR-0053, UP-0012 | A test holds the values that it proves |
| `container-images.md` and `axon-server-runtime.md` of the spike skill, the snippets and the other measurements | ADR-0005, ADR-0008 | Verified spike code. A line above it gives the ADRs precedence |
| `ROADMAP.md` on phase 2, the todo of 2026-11-30 on CICD-02, and `REQUIREMENTS.md`, CICD-02 and RES-07 | ADR-0008, UP-0012 | Records, a problem statement, and the source of the decision |

## Open places, which stay unchanged

The author decides, because an approved requirement stands behind each. The todo lists both.

- `docs/tooling.md`, "Planned tools", row `pack`: ADR-0008 says that no `pack` CLI is needed, but TOOL-01 names `pack`
  among the tools of the inventory.
- `REQUIREMENTS.md`, INFRA-17, "whether buildpack env can appear in `Config.Env` directly is verified in Phase 1":
  ADR-0008 has the answer, never, and it came in phase 2.

## Review questions of ADR-0029

- Asked of the changed passages, the text around them and the names of the files, not of each whole artifact. No finding.
  Copies in these files of decisions of other ADRs belong to the comparison that the todo holds.
- Place of the moved reason: a Key Decision row of `PROJECT.md` and the Context of ADR-0008 were compared. The ADR is
  read by whoever questions the choice and already states it, and rows next to this one give ADRs as their reason.
- Place of the moved fact: the comment of `check_image_store`, ADR-0008 and UP-0012 were compared. The Workaround
  section of UP-0012 tells the history of the classic store. Item 7 of the trail of spike 005 and the environment table
  of `02-RESEARCH.md` confirm the new sentence.
- No new class, state field or helper.

## Deviations from Plan

The changes are those of the plan, with no other retelling met while working. Two points differ in how the checks ran:

- Gradle ran with `--no-watch-fs`, Qodana through `mise x --`, and Qodana ran at the same time as the two lint halves.
- The plan's `generate-claude-md` line names `gsd-tools.cjs` of the main checkout, which the worktree does not hold. The
  path guard of the executor for verify commands halts on such a path. The line ran as written, as the orchestrator's
  instructions name that path, and the tool reported the `CLAUDE.md` of the worktree as the file it wrote.

## Verification

Before the commit the checks ran on the staged content, which is the content of `bbf4dec3`: the pre-commit hook passed
and left the tree clean.

| Command | Result | Ran on |
| --- | --- | --- |
| The plan's first `<automated>` line (extract the four blocks) | exit 0 | content of `bbf4dec3` |
| `git apply -R --check governed.diff` | exit 0 | the edits by hand |
| `mise x -- python3 -I check.py origin/main facts.txt docs.diff governed.diff` | 5 files compared, 71 cut lines, 12 facts, 0 problems | staged content |
| `node .../gsd-tools.cjs generate-claude-md` | "Generated 6/6 sections." | staged content |
| `git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md` | exit 0, no diff | staged content |
| `mise x -- bash scripts/test-qodana.sh` | 130 passed, 0 failed | staged content |
| `mise x -- bash scripts/test-doctor.sh` | 433 passed, 0 failed | staged content |
| `env -u GH_TOKEN mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations skill-mapping shellcheck reuse settings-schema` | 12 steps passed | staged content |
| `mise x -- ./gradlew :build-logic:check --console=plain --no-watch-fs` | BUILD SUCCESSFUL | staged content |
| `mise x -- ./gradlew build --console=plain --no-watch-fs` | BUILD SUCCESSFUL | staged content |
| `mise x -- scripts/qodana.sh` | exit 0, 0 problems, HEAD `bbf4dec3` | `bbf4dec3` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed | `bbf4dec3` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step passed | `bbf4dec3` |

## Issues Encountered

The Qodana log holds two `level=error` lines of `git rev-parse --show-toplevel`, because the exported copy that it
analyses is not a git repository. The run ended with exit 0.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The pull request needs the label `governance-approved` from the author, because five changed files are governed. The
other points for the orchestrator are in the section `after_the_merge` of the PLAN.

## Self-Check: PASSED

- The 14 files of `files_modified` show as `M` against the merge base, and the only other file is the PLAN.
- `bbf4dec3` is an ancestor of HEAD.

---
*Phase: quick-270102-hd5*
*Completed: 2027-01-02*
