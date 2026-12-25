---
phase: quick-261225-mhx
verified: 2026-12-25T11:06:38Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261225-mhx-test-the-longest-nfkc-course-name-key-on/261225-mhx-PLAN.md"
  - ".planning/quick/261225-mhx-test-the-longest-nfkc-course-name-key-on/261225-mhx-SUMMARY.md"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt"
  - "docs/catalogues/rejection-codes.md"
covered_digest: "v4:sha256:501098ef7f904b7330d9cc03d1d8046d3f34acd1c832c6006f69da056b2fe72c"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261225-mhx: Longest course name key and one name validity rule, Verification Report

**Task goal:** a course whose valid name grows to the longest possible NFKC key ends in a typed result on a real Axon
Server, proven by an integration test, and one internal function of `contracts-kernel` owns the validity rule of a
display name.

**Verified:** 2026-12-25T11:06:38Z, HEAD `178155f5`, change `git diff 50058d16 HEAD`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | `CreateCourse` with `MAX_LENGTH` copies of U+FDFA (key of 1800 code points) answers with a typed result on a real Axon Server | VERIFIED | The verifier ran the test class: 5 tests, 0 failures, the new test among them. The test asserts the key length before it sends the command |
| 2 | The event is stored once under the `course-name` tag, is found by it, and a second course is rejected as `course-name-taken` | VERIFIED | `single()`, `normalizedName shouldBe key` and `shouldBe taken` pass against the server |
| 3 | The test holds on a fresh server and on one that outlives the run | VERIFIED | Two runs against one throwaway Axon Server through `-Pcourses.axonserver.external`. The server log shows two separate client JVMs, one after the other. Both runs pass, so the second one met a server that already held the name |
| 4 | `requireValidName` owns the rule; `CourseName` and `StudentName` state only their limit and label | VERIFIED | Each `init` is one call with `MAX_LENGTH` and the label. Each refusal message exists only in `ValidName.kt` |
| 5 | In the kernel's production sources only `isIgnorableCodePoint` lists the ignorable code points, only `ValidName.kt` says what a name refuses, and `IgnorableCodePoints.kt` names no name type | VERIFIED | Read all four files; the grep gates of the plan give one owner file, 0 and 0. One leftover sentence about untrimmed values is finding I1 |
| 6 | Behaviour is unchanged: same texts refused, same messages, each under its own label | VERIFIED | Without comments, the only code change is the three `require` calls moved into `requireValidName` in the same order, and `isRefusedInName` moved with the same body. `normalizeCourseName` has no code change. A probe of the built jar printed the three messages for both labels, with the same precedence for inputs that break two rules |
| 7 | The proof set passes: integration test, kernel property tests, golden files, both architecture suites, Qodana | VERIFIED | See Behavioral Spot-Checks. Qodana is the executor's run, not repeated |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Required Artifacts

`verify.artifacts` passed 3 of 3.

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `AxonServerSerializationIntegrationTest.kt` | Test of the longest key | VERIFIED | Substantive, runs in the `integrationTest` suite |
| `ValidName.kt` | The one validity rule | VERIFIED | Used by both name types |
| `docs/catalogues/rejection-codes.md` | Lists the new test | VERIFIED | `CatalogueArchitectureTest` passes on it |

### Key Link Verification

`verify.key-links` verified 4 of 4: `CourseName` and `StudentName` to `requireValidName`, `normalizeCourseName` and
`isRefusedInName` to `isIgnorableCodePoint`. The calls were also read in the source.

### Data-Flow Trace (Level 4)

Not applicable: nothing renders data. The test reads the event back from Axon Server.

### Reasons removed from KDoc

| Removed from KDoc | Still stands in |
| ----------------- | --------------- |
| List of refused code points (`CourseName`, `StudentName`, `normalizeCourseName`) | ADR-0022, "The bounds (D-15)" and "Invisible means default-ignorable"; the list also stays on `isIgnorableCodePoint` |
| The validity rule and the uniqueness key agree | ADR-0022, "Invisible characters are refused"; ADR-0039, "Invisible characters are dropped first" |
| The PRECIS framework (RFC 8264) | ADR-0022, "Invisible means default-ignorable" |
| A JDK upgrade, unassigned code points, lower-case mappings, U+023A | ADR-0039, "The key and the Unicode version of the JDK"; the failure message of `IgnorableCodePointsTest` asks for the same checks |
| Control characters are outside the input domain of the normalisation | ADR-0022 (refusal), ADR-0039 (the key is built from a valid `CourseName`) |

No reason was lost.

### ADR-0029 review questions, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name |
| -------- | --------- | ----------- | ------- | ------ |
| `ValidName.kt` | yes | yes | yes | yes |
| `CourseName.kt` | yes | no, W2 (older than this task) | yes, see I2 | yes |
| `StudentName.kt` | yes | yes, see I1 | yes | yes |
| `IgnorableCodePoints.kt` | yes | no, W2 (older than this task) | yes, see I2 | yes |
| `AxonServerSerializationIntegrationTest.kt` | yes | yes | yes | yes |
| `CourseNameTest.kt`, `StudentNameTest.kt` | yes | yes | yes | yes |
| `rejection-codes.md` | yes | yes (generated) | yes | yes |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Integration test on a fresh container | `mise x -- ./gradlew :command-service:integrationTest --tests '*AxonServerSerializationIntegrationTest*' --rerun --console=plain` | BUILD SUCCESSFUL, 5 tests, 0 failures, 0 skipped | PASS |
| Same server twice | the longest-key test with `-Pcourses.axonserver.external=127.0.0.1:<port>` and `--rerun`, run twice | BUILD SUCCESSFUL both times, 1 test each | PASS |
| Kernel tests | `:contracts-kernel:test --rerun` | 125 tests, 0 failures, 0 skipped | PASS |
| Golden files and JSON | `:serialization-jackson:test --rerun` | 38 tests, 0 failures, 0 skipped | PASS |
| Architecture suites | `:architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun` | 87 and 46 tests, 0 failures, 0 skipped | PASS |
| Qodana and lint | not repeated | `git diff --stat 364fc132 HEAD` prints nothing, so the executor's run at `364fc132` covers the committed content: Qodana exit 0, `scripts/lint.sh` 18 of 18. The Qodana report on disk (`qodana-261225-mhx`) holds exit code 0 and 0 results; it records no revision | PASS (relied on) |

The three kernel, serialization and architecture checks ran in one Gradle invocation. `:command-service:check`,
`:contracts-kernel:check` (detekt, Dokka, coverage) and `spotlessCheck` were not repeated; the executor reports them at
`364fc132`.

### Probe Execution

No probe is declared for this task.

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
| ----------- | ----------- | ----------- | ------ | -------- |
| COURSE-02 | 261225-mhx | Course creation is rejected if another course has the same normalised name | SATISFIED | The second course with the longest name is rejected as `course-name-taken` |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK`, `PLACEHOLDER` or `@Suppress` in the changed files.

| # | Where | Finding | Severity |
| - | ----- | ------- | -------- |
| W1 | `docs/adr/0010-test-levels-as-jvm-test-suites.md`, "Isolation by fresh data (D-16)"; `AxonServerEnvironment.kt` lines 20 and 21 | ADR-0010 says a global check such as name uniqueness uses unique data. The new test is the first exception, and neither the ADR nor the plan records it; only the test's KDoc does. On a server that outlives a run, the test's `course-name` criteria also select the event of an earlier run, against "its events never overlap another test's criteria". The test is built for this and passes (truth 3). The exception cannot be avoided: only one name gives the 1800 code point key. A sentence in ADR-0010 closes it | Warning |
| W2 | `CourseName.kt`, KDoc of `normalizeCourseName`; `IgnorableCodePoints.kt`, KDoc of `isIgnorableCodePoint` | The first restates the reasons and the one-way rule of ADR-0039. The second lists the code points that ADR-0022 lists. Both are older than this task, which shortened them, and no pending todo covers them. The project rule that a comment explains why pulls the other way, so the author may accept the copy | Warning |
| I1 | `CourseName.kt` and `StudentName.kt`, type KDoc | "the constructor refuses an untrimmed value" repeats a part of the rule that `ValidName.kt` states. Step 4 of Task 2 asked to keep it, while truth 5 says only `ValidName.kt` says what a name refuses | Info |
| I2 | `CourseName.kt`; `IgnorableCodePoints.kt` | `[requireValidName]` is linked only to say what the normalisation does not do. The KDoc of `ASSIGNED_DEFAULT_IGNORABLES` names its test, as before this task | Info |
| I3 | `IgnorableCodePointsTest.kt` | It now also tests `isRefusedInName`, which lives in `ValidName.kt` | Info |
| I4 | `CourseNameTest.kt`, `StudentNameTest.kt` | The whole third message is pinned. No test pins the messages for untrimmed text and for the length; the probe observed them for truth 6 | Info |
| I5 | `.planning/codebase/ARCHITECTURE.md`, `STRUCTURE.md`, the copy in `.claude/CLAUDE.md` | The kernel file lists do not name `ValidName.kt` yet. The plan leaves this to the next map refresh | Info |

### Human Verification Required

None.

### Gaps Summary

No gaps. The longest key ends in a typed result on a real Axon Server, on a fresh one and on one that already holds the
name, and the validity rule of a display name has one owner with unchanged behaviour. W1 and W2 do not block the goal.

---

_Verified: 2026-12-25T11:06:38Z_
_Verifier: Claude (gsd-verifier)_
