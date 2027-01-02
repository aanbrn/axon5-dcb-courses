---
phase: quick-270102-hno
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/PROJECT.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/TESTING.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePointsTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
  - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt
  - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt
  - build-logic/src/functionalTest/resources/junit-platform.properties
  - build-logic/src/main/kotlin/courses.detekt.gradle.kts
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
  - scripts/ci/dump-java-processes.sh
  - settings.gradle.kts
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt
files_deleted: []
autonomous: true
requirements: [DOC-03, TEST-11, TEST-14]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "No tracked live artifact retells a decision of ADR-0009, 0010, 0033, 0035, 0038, 0042, 0052, 0058 or 0059: each place names its owner and keeps only what is its own, and the SUMMARY has the table of every place"
    - "Each reason or fact that left a place stands at its owner. Three had none before: why JUnit 6 with Kotest is in ADR-0010 now, why run 282 left no trace is in ADR-0033, and what a stale compiler suppression can hide is in ADR-0035"
    - "The texts that contradicted an owner agree with it: TESTING.md names the one test class that still includes the real build-logic"
    - "The build scripts, the Kotlin sources, the shell script and the JUnit settings differ in their comments only"
    - "The todo names this part as done, still says truly what is left, and no longer holds the suspect of ADR-0035"
  artifacts:
    - path: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      provides: "Why JUnit 6 is the runner and what Kotest adds"
      contains: "JUnit 6 is the runner, because"
    - path: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      provides: "Why the hanging CI run 282 left nothing to read"
      contains: "the test workers and the fixture daemons without a trace"
    - path: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      provides: "What a stale suppression of a compiler diagnostic can hide"
      contains: "So it can outlive its cause"
    - path: ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
      provides: "What is left"
      contains: "Quick task 270102-hno did it for"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
      to: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      via: "the comment above the suites"
      pattern: "ADR-0010 decides what each level may use"
    - from: "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
      to: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      via: "the comment above checkStaleSuppressions"
      pattern: "ADR-0035 says why it works by mutation"
    - from: "build-logic/src/functionalTest/resources/junit-platform.properties"
      to: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      via: "the comment of the default timeout"
      pattern: "ADR-0033 derives the value"
    - from: ".planning/PROJECT.md"
      to: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      via: "the Key Decision row on JUnit 6"
      pattern: "Kotest Assertions/Property .TEST-14. . ADR-0010"
---

<objective>
The repository is compared with the nine ADRs on the build and the tests, and no live text retells one of their
decisions any more.

Purpose: a copy of a decision goes wrong unnoticed when its owner changes.
Output: 35 changed files, no behaviour changed, and a todo without these nine ADRs.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
**Base.** This plan stands on main with the first part of the comparison, quick task 270102-hd5, because the todo is
edited in the form which that part gives it. The branches of 270102-hd5 and 270102-hko merge first and change some of
the same files. **The orchestrator merges main into this branch before the executor starts.** The checks compare with
the merge base of `origin/main`, so they hold then too.

**Owners of the rules this plan touches.** ADR-0029 owns one owner per rule and the review questions, ADR-0048 where a
text belongs, ADR-0041 the governed paths, ADR-0013 the `UPSTREAM` markers, ADR-0028 the generated `.claude/CLAUDE.md`,
and the skill `write-codebase-map` the form of the codebase map.

**How each place was decided.** Each was read with its owner open. A copy goes only when the owner holds the fact and
the fact is true today. What a reader needs at that line stays: what it does, an instruction, or a short reason.

**The places that change.** The SUMMARY repeats this table with what each place says now.

| Place | Owner | What happens |
| --- | --- | --- |
| `settings.gradle.kts`, comment on the flat names | ADR-0009 | Cut: why no intermediate project appears. Stays: the mapping, which the ADR leaves to this comment |
| `courses.test-suites.gradle.kts`, comment above the suites | ADR-0010 | Cut: what each level uses, the libraries, the forks and that `check` runs all three. Stays: why the order needs `mustRunAfter` |
| Same file, coverage | ADR-0010 | Cut: which tasks feed the report. Also cut, without a new home: that Kover adds no dependency to a suite, which is no decision and which the script shows. Stays: why the source sets of the suites are left out |
| Same file, comment above `checkTestFixtures` | ADR-0058 | Cut: which configurations count, which spellings it catches, the configuration cache and the CI command. Stays: that it reads only `main` |
| `courses.detekt.gradle.kts`, comment above `checkStaleSuppressions` | ADR-0035, ADR-0058 | Cut: why nothing else catches a stale suppression, and why CI names the task. Stays: how the three tasks work together |
| Same file, comment on the Kotlin version | ADR-0035, UP-0035 | Cut: the cause and its effect. Stays: which versions the lines set, and the `UPSTREAM` marker |
| `StaleSuppressionVariants.kt`, `DetektRuleCatalogue.kt`, KDoc | ADR-0035 | Cut: why detekt cannot see such a suppression, and why an id that IntelliJ shares counts. Stays: how the variants and the catalogue work |
| `TestFixturesCheck.kt`, KDoc | ADR-0058 | Cut: the spellings, and why test configurations are free. Stays: what trips the check |
| `dump-java-processes.sh`, header | ADR-0033 | Cut: when it fires and what it is for. Moved to ADR-0033: why run 282 left nothing to read, which is the late XML results and the processes killed without a trace. Stays: the contract of the script |
| `junit-platform.properties`, comments | ADR-0033 | Cut: the measurements behind the 8 minutes and the probe. Stays: what each setting does |
| `TestNamingArchitectureTest.kt`, KDoc | ADR-0010 | Cut: why the suffixes and why a block body. Stays: what the rule checks |
| `CompilerSuppressionArchitectureTest.kt`, KDoc | ADR-0035 | Cut: the measurement. Moved to ADR-0035: that a stale suppression can hide the next real diagnostic |
| `BuildLogicDetektSuppressionArchitectureTest.kt`, KDoc, three places | ADR-0035 | Cut: why the rule forbids instead of detecting, why a shared id counts, and why the module scripts stay outside |
| ADR-0035, "Which ids count" | KDoc of `DetektRuleCatalogue` | Cut: how the catalogue file is read. The ADR uses nothing of it, and the class owns it and says it in full |
| `ContractsArchitectureTest.kt`, KDoc, and the clause of ADR-0038 on its wording | ADR-0038, ADR-0009 | Cut: the scope of the rules. Stays: what the class checks. The clause named the copy, so it goes with it |
| `Rejection.kt`, KDoc of `RejectionCode` | ADR-0052 | Cut: the Qodana finding. Stays: that it is a regular class, and what equality and `toString` promise |
| KDoc of eleven test classes, and `ConflictRetryTest.kt` | ADR-0010 | Cut: "Every test has a block body", because `TestNamingArchitectureTest` enforces it and the ADR says why |
| `AxonServerEnvironment.kt`, `PostgresEnvironment.kt`, KDoc | ADR-0010 | Cut: that reuse is local only, and why a shared server is safe. Stays: how to switch reuse on, and how a test keeps its tables apart |
| `PROJECT.md`, row on JUnit 6 with Kotest | ADR-0010 | Cut. Moved to ADR-0010: the whole reason |
| `TESTING.md`, block bodies | ADR-0010 | Cut: what JUnit does with a test that returns a value |
| `TESTING.md`, `includeBuildLogic` | ADR-0033 | Corrected: `DiagramsFunctionalTest` no longer uses it, only `CiMavenMirrorFunctionalTest` does |
| `CONCERNS.md`, five line references | the files themselves | Corrected: three that this change shifts, and two that were wrong before, to `settings.gradle.kts` and `ConflictRetryTest.kt` |

The eleven test classes are `CapacityTest`, `CourseNameTest`, `IdempotencyKeyTest`, `IgnorableCodePointsTest`,
`InParallelTest`, `StudentNameTest`, `TypeIdPropertyTest`, `UuidGeneratorTest`, `Version7UuidGeneratorTest`,
`JsonRoundTripTest` and `UuidGeneratorIdentifierFactoryTest`.

**The places that keep their text.**

| Place | Owner | Why it stays |
| --- | --- | --- |
| `backend/catalogues/build.gradle.kts`, `backend/contracts/{commands,events,queries}/build.gradle.kts` | ADR-0009, ADR-0038 | One short reason at the lines it explains |
| `STRUCTURE.md`, `ARCHITECTURE.md` and the rest of `TESTING.md` in the codebase map | ADR-0009, ADR-0010, ADR-0038, ADR-0058, ADR-0059 | Instructions and a map of the files, with the ADR where a rule stands behind them |
| `courses.test-suites.gradle.kts`, "opt-in", `@Incubating`, "D-19" | ADR-0010 | The plugin's own choice, the reason that `@Suppress` must carry, and a label |
| `AxonServerEnvironment.kt`, `UPSTREAM: UP-0007`; the integration tests, "fresh IDs and the store is never purged" | ADR-0010, UP-0007 | The marker needs its reason (ADR-0013), and each test says how it isolates its own data |
| `dump-java-processes.sh`, "What it never does"; `DaemonJvmCheckFunctionalTest.kt` | ADR-0033 | The contract of the script, and the set-up of one test |
| `courses.detekt.gradle.kts`, "Strict analysis without a baseline" and "The copies repeat the declarations"; `DetektCompilerErrorGate.kt`; `build-logic/build.gradle.kts`; `config/detekt/detekt.yml` | ADR-0035 | How the wiring works, and the reasons that the ADR leaves to the comments |
| `SuppressReasonArchitectureTest.kt`, `MessageNamespace.kt`, `MessageArchitectureTest.kt`, `EventNames.kt` | ADR-0035, ADR-0042 | Why each one exists. No retelling of ADR-0042 was found |
| The skills `verify-before-commit` and `update-dependencies` | ADR-0033, ADR-0035 | The cost of a command, and a procedure |
| ADR-0009, ADR-0018 and ADR-0054, where they name ADR-0058, ADR-0052 and ADR-0059 | those ADRs | A decision used as a reason, with its citation |
| `.claude/CLAUDE.md`, Build Rules | ADR-0058 | A rule that every session needs, with its citation |
| `ROADMAP.md`, row on TEST-11, TEST-12 and TEST-14 | ADR-0010 | A record of delivery, and the ADR does say it |
| `STATE.md`, the dated log lines | ADR-0033, ADR-0035 | Records of finished work |

**Open place, which stays unchanged.** ADR-0058 says that Gradle stops when a task that the command names exists in no
module. `CONCERNS.md`, "CI guards gates by task name", shows a case where it may not: Gradle also matches abbreviations,
and `checkStaleSuppressions` is a prefix of the tasks per compilation. Making the sentence true needs a change of the
build, and the concern names two ways. It stays tracked there.

**Governed files** (`governance/governed-paths.txt`): the seven of `governed.diff`, which are `settings.gradle.kts`, two
convention plugins, three classes of build-logic and `scripts/ci/dump-java-processes.sh`. The pull request needs the
label `governance-approved` from the author.

**Edited by text, not by patch:** `PROJECT.md`, `CONCERNS.md`, the todo and `IgnorableCodePointsTest.kt`. The branches
of the other parts change lines next to these or the same paragraph, so a patch would not apply after their merge.
`.planning/STATE.md` stays with the orchestrator.

**Notes in the owners.** ADR-0010, ADR-0033, ADR-0035 and ADR-0038 get an update note, because their text changes. The
others held every fact already and do not change.

**What proves what.** `git apply -R --check` proves once, right after the edits by hand, that they equal the patch. The
lasting check is `check.py`: every changed Kotlin, Gradle, shell and properties file differs from the base in its
comments only, no cut line is back, and each fact of `facts.txt` stands at its owner. detekt and Dokka read the KDoc.

**The long checks run once, at the end, on the commit.** Qodana, because Kotlin and Gradle files change. The step
`shell-tests-and-isolation`, because a shell script changes. The other lint steps, because `eol` needs a tree without
changes.

**Detectors.** API coverage: nothing detected. Assumption delta: skipped with `phase_unresolved`, because a quick task
has no roadmap section. Schema gate: no schema or migration file changes. Security: the threat model is below.

**What ran while planning**, in a scratch clone of main with the patches of 270102-hd5:

- both patches and the four edits by text apply there, and also with the patches of 270102-hko and then of 270102-hnp on
  top, as they stood then. `check.py` passes each time: 27 files compared, 155 cut lines, 13 facts
- `check.py` failed at the base, for a changed line of code or a changed setting in each of the four kinds of file, for a
  lost region marker, for a cut line put back, for a fact taken from ADR-0010, ADR-0033 and `PROJECT.md`, and for a todo
  that lacks this part or holds the suspect of ADR-0035 again
- `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, `architectureTest`, every `checkStaleSuppressions` and
  `checkTestFixtures`, Dokka of every module, the `check` of `:contracts-kernel`, `:serialization-jackson`,
  `:test-support`, `:backend-rules`, `:code-rules` and `:catalogues`, the unit tests and detekt of `:command-service`,
  and detekt of build-logic pass. The module checks ran before the last edits, which changed three ADRs and the todo
  only. The first four ran again after them
- `test-dump-java-processes.sh` (37) and ten lint steps pass, and `generate-claude-md` leaves `.claude/CLAUDE.md`
  unchanged
- a probe with the pinned JUnit 6.1.3 confirms ADR-0010: a test that returns a value does not run, and neither the build
  nor the report says so
- not run: the TestKit suite, the whole build, Qodana and the lint step of the shell tests. They wait for the executor
</planning_decisions>

<texts>
The first two blocks are checks for this task only. They live in the scratch directory and are not committed.

`````python check.py
"""Fails when a changed file does more than before, a cut text is back, or a fact is missing at its owner.

Usage: check.py <main> <facts> <patch>...

Everything is compared with the merge base with <main>. Each Kotlin, Gradle, shell or properties file that changed may
differ in its comments only. A line that a patch removes may stand in its file only as often as before, less the
removals and plus the additions of the patch. A row of <facts> holds a file and a regular expression for its text
without comment markers and line breaks, separated by " | ".
"""
import collections
import pathlib
import re
import subprocess
import sys

# A string, which is kept, or a comment. Strings come first, so "https://" starts no comment.
KOTLIN = re.compile(r'("""[\s\S]*?"""+|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\')|//[^\n]*|/\*[\s\S]*?\*/')
# Comments that a program or a test reads.
READ_BY_PROGRAMS = re.compile(r"UPSTREAM: UP-\d{4}|SPDX-\S+ \S+|shellcheck \S+=\S+|^#!.*|// (?:end)?region.*", re.M)


def run(text, *command):
    return subprocess.run(command, input=text, capture_output=True, text=True, check=True).stdout


def kotlin(text):
    code = KOTLIN.sub(lambda token: token[1] or "", text)
    return [line.rstrip() for line in code.splitlines() if line.strip()]


# What is left of a file without its comments.
MEANING = {
    ".kt": kotlin,
    ".kts": kotlin,
    ".sh": lambda text: run(text, "shfmt", "-mn"),
    ".properties": lambda text: [line for line in text.splitlines() if not line.startswith("#")],
    ".md": None,
}


def patched(path):
    """Yields each file of a patch with its removed and its added lines."""
    for part in re.split(r"^diff --git .*\n", pathlib.Path(path).read_text(), flags=re.M)[1:]:
        header, *hunks = re.split(r"^@@ .*\n", part, flags=re.M)
        lines = [line for hunk in hunks for line in hunk.splitlines()]
        sides = (collections.Counter(line[1:] for line in lines if line.startswith(sign)) for sign in "-+")
        yield re.search(r"^\+\+\+ b/(.*)$", header, re.M)[1], *sides


main, facts, *patches = sys.argv[1:]
base = run(None, "git", "merge-base", main, "HEAD").strip()
problems = []
compared = cut = stands = 0
for path in run(None, "git", "diff", "--diff-filter=M", "--name-only", base).splitlines():
    before, after = run(None, "git", "show", f"{base}:{path}"), pathlib.Path(path).read_text()
    meaning = MEANING[pathlib.Path(path).suffix]
    if meaning:
        compared += 1
        if meaning(before) != meaning(after):
            problems.append(f"changed in more than its comments: {path}")
        if sorted(READ_BY_PROGRAMS.findall(before)) != sorted(READ_BY_PROGRAMS.findall(after)):
            problems.append(f"a comment that a program reads changed: {path}")
for path, removed, added in (entry for patch in patches for entry in patched(patch)):
    was, now = (
        collections.Counter(text.splitlines())
        for text in (run(None, "git", "show", f"{base}:{path}"), pathlib.Path(path).read_text())
    )
    for line in filter(re.compile("[A-Za-z]").search, removed):
        cut += 1
        if now[line] > was[line] - removed[line] + added[line]:
            problems.append(f"back: {path}: {line.strip()}")
for row in pathlib.Path(facts).read_text().splitlines():
    stands += 1
    owner, pattern = row.split(" | ", 1)
    text = re.sub(r"\s+", " ", re.sub(r"^\s*(#|//|\*)(\s|$)", "", pathlib.Path(owner).read_text(), flags=re.M))
    if not re.search(pattern, text):
        problems.append(f"missing: {owner}: {pattern}")
print(*problems, f"{compared} files compared, {cut} cut lines, {stands} facts, {len(problems)} problems", sep="\n")
sys.exit(bool(problems) or not (compared and cut and stands))
`````

`````text facts.txt
docs/adr/0009-repository-layout-and-project-naming.md | leaves no empty intermediate `:tooling`
docs/adr/0010-test-levels-as-jvm-test-suites.md | `test` is unit level: no Spring and no containers.*Reuse across JVMs is opt-in and local only.*never purge the store.*use one fork per module.*JUnit 6 is the runner, because .* support it natively and it runs suspend test functions\. Kotest adds idiomatic Kotlin assertions and property testing.*Gradle selects tests by their suite.*is not run by JUnit and is skipped without a signal.*no test task excluded and no class filter
docs/adr/0033-execution-of-the-build-logic-testkit-suite.md | Gradle writes the XML results only when a Test task ends, and the cleanup after the job killed the test workers and the fixture daemons without a trace.*After 18 minutes a watchdog dumps every JVM once.*took 152\.6 seconds .* and 161 seconds locally.*ends inside the 22-minute step timeout.*A probe with a 5-second default.*XML results of a lane only when the lane ends
docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md | `RedundantSuppression` ignores them, detekt has no rule for an unused suppression.*So it can outlive its cause and hide the next real diagnostic at the same place.*no extension hook sees a suppressed finding.*build-logic cannot apply its own task classes.*counts as a detekt id and must silence a detekt finding where it stands.*never takes effect and no gate reports it.*only when the compile task sets one.*name-based destructuring, came back
docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md | Spring is banned in every source set, while Axon and Jackson imports are banned in `src/main` only.*`compileOnly`, `testImplementation` or `testRuntimeOnly`.*the test classpath does not reach a consumer.*vector test reads
docs/adr/0052-rejection-code-as-a-regular-class.md | the two `Rejected\(code\)` constructors stayed reported
docs/adr/0058-test-fixtures-hold-only-test-helpers.md | freely.*exists in no module.*covers every spelling of the dependency and fixtures that reach `main` through another module's `api`.*configuration cache and isolated projects
build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt | `standard-library`\. The keys `config` and `console-reports` are no rule sets
docs/upstream/0035-detekt-plugin-default-language-version.md | no opt-in at API version 2\.5
backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePointsTest.kt | ^(?!.*silently skipped by JUnit)
.planning/PROJECT.md | \| JUnit 6 runner \+ Kotest Assertions/Property \(TEST-14\) \| ADR-0010 \|
.planning/codebase/CONCERNS.md | `settings\.gradle\.kts:24,40`.*`ConflictRetryTest\.kt:218,229`.*courses\.detekt\.gradle\.kts:77-83,165`.*courses\.test-suites\.gradle\.kts:130-162`.*AxonServerEnvironment\.kt:18-32`
.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md | ^(?!.*courses\.detekt)(?!.*against (?:its|their) owners?: (?!- )).*Quick task 270102-hd5 did it for .*\. Quick task 270102-hno did it for ADR-0009, ADR-0010, ADR-0033, ADR-0035, ADR-0038, ADR-0042, ADR-0052, ADR-0058 and ADR-0059\. The SUMMARY files .* What is left is the comparison with the other ADRs\.
`````

The files that are not governed:

`````diff texts.diff
diff --git a/.planning/codebase/TESTING.md b/.planning/codebase/TESTING.md
index 97cdbffd..b4561bf2 100644
--- a/.planning/codebase/TESTING.md
+++ b/.planning/codebase/TESTING.md
@@ -91,8 +91,7 @@ scripts/qodana.sh                                              # Zero-problem ga
   `*FunctionalTest`
   (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`).
 - Name test functions with backticked prose in business language, and always give them a block body, never an
-  expression body. JUnit silently skips a test that returns a value (`TestNamingArchitectureTest.kt`, rule
-  `a test function has a block body`).
+  expression body (ADR-0010; `TestNamingArchitectureTest.kt`, rule `a test function has a block body`).
 - Name helper classes and files that are not tests without a suite suffix (`IgnorableSamples.kt`, `UuidV7Bits.kt` in
   `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/`).
 
@@ -353,8 +352,8 @@ class NoticeCheckFunctionalTest {
   fixture that needs another catalog edits a copy of the real one through `changeCatalog`, which fails when the edit
   changes nothing. A fixture that must prove a source set is analysed adds it to detekt in the fixture build file.
 - Use the default injected-classpath mode. Opt into `includeBuildLogic = true` only when the test asserts something
-  about the included build itself (`DiagramsFunctionalTest`, `CiMavenMirrorFunctionalTest`). Such runs hold a
-  cross-fork lock (`GradleFixture.exclusively`).
+  about the included build itself (`CiMavenMirrorFunctionalTest`). Such runs hold a cross-fork lock
+  (`GradleFixture.exclusively`).
 - Prove every quality gate three ways: it fails on a violation, its fix (`spotlessApply` for formatting) repairs the
   file and the gate then passes, and a second apply changes nothing (`FormattingFunctionalTest`).
 - Assert configuration-cache reuse text only in the test that proves the reuse (`ConventionsFunctionalTest`). Gradle can
diff --git a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt
index cc99f44c..35e34666 100644
--- a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt
+++ b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt
@@ -11,15 +11,8 @@ import kotlin.io.path.name
 import org.junit.jupiter.api.Test
 
 /**
- * The contracts modules carry metadata only (D-04, D-44, INFRA-02): no Spring, no Jackson runtime, and from Axon and
- * Jackson only the annotation packages, declared as `compileOnly` dependencies.
- *
- * The import rules for Axon, Jackson and `tools.jackson` look at the production sources (`src/main`) of the contracts,
- * because that is what a consumer receives. Test and fixture sources of a module may use test-only libraries, for
- * example the kernel's vector test reads YAML with `jackson-dataformat-yaml`; Spring is rejected in every source set.
- * For the same reason a build script may declare Axon and Jackson libraries as `compileOnly`, or as a
- * `testImplementation` or `testRuntimeOnly` dependency, which no consumer receives; any other configuration would ship
- * the framework.
+ * Checks the scope that ADR-0038 sets for the frameworks in the contracts modules: the imports of their sources and the
+ * configurations of their build scripts. It also checks that exactly the four modules of ADR-0009 have a build script.
  */
 class ContractsArchitectureTest {
     private val contractsProduction = ArchitectureScopes.contractsProduction()
diff --git a/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt b/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
index 866e0c6c..d6d06c47 100644
--- a/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
+++ b/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
@@ -15,8 +15,6 @@ import org.junit.jupiter.api.Test
 /**
  * Specification of what the service hands to Axon as its identifier factory: exactly one registration, the project
  * factory, no variant of the generator behind it, and identifiers that are time-ordered UUIDv7 in their canonical text.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
  */
 @Tag("IDEM-04")
 class UuidGeneratorIdentifierFactoryTest {
diff --git a/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt b/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
index bf1da992..8e90458f 100644
--- a/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
+++ b/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
@@ -51,8 +51,7 @@ import org.junit.jupiter.api.Test
  * The retry of conflicting commands, driven through a [ConflictRetryingCommandBus] over a bus that fails on demand.
  *
  * The jitter source is seeded and the delays are 1 ms at most, so no test depends on timing: the assertions count
- * dispatches and read the failure, never a clock. Every test has a block body, because JUnit silently skips a test that
- * returns a value other than `Unit`.
+ * dispatches and read the failure, never a clock.
  */
 class ConflictRetryTest {
     private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
diff --git a/backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt b/backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
index e4b3b04f..a8e92a57 100644
--- a/backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
+++ b/backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
@@ -19,9 +19,8 @@ interface Rejection {
  *
  * A code never changes meaning once it has been released, because API clients and decision records match on it.
  *
- * It is a regular immutable class, not a value class, because the Qodana gate reported public `Rejected(code)`
- * constructors of command results while it was one (ADR-0052). Equality is by [value], and [toString] returns [value],
- * which the JSON form depends on.
+ * It is a regular immutable class and not a value class; ADR-0052 says why. Equality is by [value], and [toString]
+ * returns [value], which the JSON form depends on.
  *
  * @property value the code text
  * @throws IllegalArgumentException if [value] is not lower-case kebab-case
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
index 40670fdb..2200eb2b 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
@@ -11,11 +11,7 @@ import io.kotest.property.checkAll
 import kotlinx.coroutines.runBlocking
 import org.junit.jupiter.api.Test
 
-/**
- * Tests of the capacity bounds (D-15).
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
- */
+/** Tests of the capacity bounds (D-15). */
 class CapacityTest {
 
     @Test
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
index 1119dc77..d5ab4e5b 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
@@ -21,11 +21,7 @@ import java.util.Locale
 import kotlinx.coroutines.runBlocking
 import org.junit.jupiter.api.Test
 
-/**
- * Tests of the course name and of the one function that defines the uniqueness key (ADR-0022, ADR-0039).
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
- */
+/** Tests of the course name and of the one function that defines the uniqueness key (ADR-0022, ADR-0039). */
 class CourseNameTest {
 
     @Test
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
index bba68d98..a0054273 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
@@ -14,11 +14,7 @@ import kotlinx.coroutines.runBlocking
 import org.junit.jupiter.api.Tag
 import org.junit.jupiter.api.Test
 
-/**
- * Property tests of the idempotency key: its text is the canonical lower-case UUID, and only that text parses.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
- */
+/** Property tests of the idempotency key: its text is the canonical lower-case UUID, and only that text parses. */
 class IdempotencyKeyTest {
 
     @Test
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
index 1430b8d4..8a86f866 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
@@ -26,8 +26,6 @@ import org.junit.jupiter.api.Test
  * A test addresses a task by its index, which is the order of submission. The pool of `inParallel` starts one thread
  * per task, and the factory of the pool numbers its threads in the order they are created, so the name of a thread
  * carries the index of the task it runs first.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
  */
 class InParallelTest {
 
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
index 7d4ebd6d..15226693 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
@@ -24,8 +24,6 @@ import org.junit.jupiter.api.Test
 /**
  * Property tests of the student name: it keeps the rule of a valid name (ADR-0022) and refuses exactly the code points
  * that a course name refuses.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
  */
 class StudentNameTest {
 
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
index dfa27e6f..f7c18519 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
@@ -20,11 +20,7 @@ import kotlinx.coroutines.runBlocking
 import org.junit.jupiter.api.Tag
 import org.junit.jupiter.api.Test
 
-/**
- * Property tests of the entity ID codec, driven by the kernel's `testFixtures`.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
- */
+/** Property tests of the entity ID codec, driven by the kernel's `testFixtures`. */
 class TypeIdPropertyTest {
 
     @Test
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
index 153aed70..a05d1040 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
@@ -11,8 +11,6 @@ import org.junit.jupiter.api.Test
 /**
  * Specification of how a process selects its UUID generator: the UUIDv7 default, one registered variant that replaces
  * it, and the refusal of two.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
  */
 @Tag("IDEM-04")
 class UuidGeneratorTest {
diff --git a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
index 9bd81994..45fc5370 100644
--- a/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
+++ b/backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
@@ -15,8 +15,6 @@ import org.junit.jupiter.api.Test
 /**
  * Specification of the default UUID generator: both operations return RFC 9562 version 7 UUIDs, the time-ordered one
  * increases strictly and is derivable from its predecessor, the unguessable one is not.
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
  */
 @Tag("IDEM-04")
 class Version7UuidGeneratorTest {
diff --git a/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt b/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
index 27187db4..aeb975c3 100644
--- a/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
+++ b/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
@@ -33,11 +33,7 @@ import tools.jackson.databind.exc.InvalidFormatException
 import tools.jackson.databind.exc.MismatchedInputException
 import tools.jackson.module.kotlin.readValue
 
-/**
- * Round trips of the contract messages through the shared Jackson mapper (INFRA-06).
- *
- * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
- */
+/** Round trips of the contract messages through the shared Jackson mapper (INFRA-06). */
 class JsonRoundTripTest {
     private val mapper = coursesJsonMapper()
 
diff --git a/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt b/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt
index acadda0b..92d4ff76 100644
--- a/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt
+++ b/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt
@@ -15,10 +15,9 @@ import org.testcontainers.utility.DockerImageName
  * UPSTREAM: UP-0007 The shared container holder of `axoniq-testcontainer` hard-codes the floating `:latest` image,
  * which would bypass the digest pin of the catalog (INFRA-09), so this object keeps its own singleton.
  *
- * Reuse across JVMs is opt-in and local only: with `testcontainers.reuse.enable=true` in `~/.testcontainers.properties`
- * the container survives the JVM and the next test run, even in another module, attaches to it. CI never enables it, so
- * every CI run starts a fresh server. Sharing a server is safe because no test purges the store and every test follows
- * the isolation rule of ADR-0010, so the events of one test never change the outcome of another.
+ * ADR-0010 decides when the container is reused across JVMs and how a test keeps its data apart on the shared server.
+ * With `testcontainers.reuse.enable=true` in `~/.testcontainers.properties` the container survives the JVM, and the
+ * next test run, even in another module, attaches to it.
  */
 object AxonServerEnvironment {
     private const val IMAGE_FAMILY = "docker.axoniq.io/axoniq/axonserver"
diff --git a/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt b/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt
index 4f6e6784..ff18c19a 100644
--- a/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt
+++ b/backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt
@@ -8,10 +8,9 @@ import org.testcontainers.utility.DockerImageName
  * The PostgreSQL every component test of the JVM talks to: one per JVM, started on first use from the catalog image,
  * and stopped when the JVM ends, when Testcontainers' Ryuk reaper removes it.
  *
- * Reuse across JVMs is opt-in and local only, exactly as for [AxonServerEnvironment]: with
- * `testcontainers.reuse.enable=true` in `~/.testcontainers.properties` the container survives the JVM, and CI never
- * enables it. The database is shared by every test of the JVM, so a test creates its own tables or schemas under unique
- * names instead of assuming an empty database.
+ * The container is reused across JVMs exactly as the one of [AxonServerEnvironment]. The database is shared by every
+ * test of the JVM, so a test creates its own tables or schemas under unique names instead of assuming an empty
+ * database.
  *
  * Nothing here knows Spring: the Spring wiring of a datasource (`@ServiceConnection`) belongs to the service that needs
  * it (Phase 4), and reads the same singleton.
diff --git a/build-logic/src/functionalTest/resources/junit-platform.properties b/build-logic/src/functionalTest/resources/junit-platform.properties
index ca6ee2eb..4e942581 100644
--- a/build-logic/src/functionalTest/resources/junit-platform.properties
+++ b/build-logic/src/functionalTest/resources/junit-platform.properties
@@ -3,14 +3,11 @@
 # (docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, The hang diagnostics).
 
 # A test that runs longer than this fails with a timeout that names it, so a hung fixture build ends the run instead of
-# the CI step timeout. The largest single test seen took 152.6 s in six CI runs on the slowest runner and 161 s locally
-# with a cold TestKit home; 8 minutes is about three times that, and one hung test plus the slowest normal CI step,
-# about 12.5 minutes, still ends inside the 22-minute timeout of the `Functional tests` step.
+# the CI step timeout. ADR-0033 derives the value, so a change goes there first.
 junit.jupiter.execution.timeout.default = 8 m
 
 # The test runs in a thread of its own, so it fails at the timeout even when the TestKit call it waits in ignores the
-# interrupt, and the failure carries that thread's stack. A probe with a 5-second default ended the four tests of
-# CiMavenMirrorFunctionalTest with timeout failures in 22 seconds, each with the stack of the blocked GradleRunner call.
+# interrupt, and the failure carries that thread's stack.
 junit.jupiter.execution.timeout.thread.mode.default = SEPARATE_THREAD
 
 # Before JUnit interrupts a test that timed out, it prints a dump of every thread to standard output, which Gradle
diff --git a/docs/adr/0010-test-levels-as-jvm-test-suites.md b/docs/adr/0010-test-levels-as-jvm-test-suites.md
index 5c3b9420..1e33c9b9 100644
--- a/docs/adr/0010-test-levels-as-jvm-test-suites.md
+++ b/docs/adr/0010-test-levels-as-jvm-test-suites.md
@@ -79,10 +79,12 @@ settle the details:
 - **Fork settings per level (D-22).** Unit tests keep several forks. `componentTest` and `integrationTest` use one fork
   per module, so the container singletons and the Spring context cache are reused. In-fork JUnit parallelism waits for
   measurements.
-- **Libraries (D-21).** Only what a suite uses is added: `kotest-property` and the assertion library of Kotest under the
-  JUnit runner (the Kotest runner is not used, so JUnit and `AxonTestFixture` stay the one style), Testcontainers and
-  Awaitility. Awaitility joined every suite in Phase 3 with the first eventually consistent test, the publication of
-  decision records. MockK and `AxonTestFixture` arrive in Phase 3 with the first decisions.
+- **Libraries (D-21).** JUnit 6 is the runner, because Spring Boot 4, Testcontainers and the Gradle test suites support
+  it natively and it runs suspend test functions. Kotest adds idiomatic Kotlin assertions and property testing. Only
+  what a suite uses is added: `kotest-property` and the assertion library of Kotest under the JUnit runner (the Kotest
+  runner is not used, so JUnit and `AxonTestFixture` stay the one style), Testcontainers and Awaitility. Awaitility
+  joined every suite in Phase 3 with the first eventually consistent test, the publication of decision records. MockK
+  and `AxonTestFixture` arrive in Phase 3 with the first decisions.
 - **Naming and style.** A test class ends with the suffix of its suite: `*Test`, `*ComponentTest`, `*IntegrationTest`,
   `*ArchitectureTest`, `*FunctionalTest`. One subject is tested at several levels, so the suffix keeps the class names
   unique across the suites and shows the level in the IDE, the CI reports, Kover and stack traces. It is a full word,
@@ -185,3 +187,5 @@ settle the details:
 - The update of 2027-01-02 (quick task 270102-cdi) changed no decision. The reasons for the suffixes and the conventions
   of the other test runners stood only in a Key Decision row of `.planning/PROJECT.md`, and they stand in the bullet on
   naming now.
+- The update of 2027-01-02 (quick task 270102-hno) changed no decision. The reason for JUnit 6 with Kotest stood only in
+  another row there, and it stands in the bullet on the libraries now.
diff --git a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index 3a1f27a6..27227131 100644
--- a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2027-01-01"
+date: "2027-01-02"
 decision-makers:
   ["repository author (decisions of 2026-12-01, 2026-12-02, 2026-12-17 and 2026-12-24, restated by 261216-anq)"]
 ---
@@ -40,8 +40,9 @@ The problems, in the order of the parts of the decision that answer them:
    1.3 to 1.8 times the balanced time. The decision is how the classes are split into lanes.
 4. Every fixture build downloaded its dependencies again on the runner. The decision is which dependency caches the
    fixture builds read.
-5. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where. The
-   decision is which diagnostics a hanging run leaves behind.
+5. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where: Gradle
+   writes the XML results only when a Test task ends, and the cleanup after the job killed the test workers and the
+   fixture daemons without a trace. The decision is which diagnostics a hanging run leaves behind.
 
 ## Decision Drivers
 
@@ -640,3 +641,6 @@ logs only then.
   no longer repeat it. Three facts that stood only there are above now: the other Gradle jobs configure the build
   scripts that are no inputs, several processes can share a TestKit home, and Gradle writes the XML results of a lane at
   its end.
+- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The comments of `junit-platform.properties` and of
+  `scripts/ci/dump-java-processes.sh` cite this record and no longer repeat it. Why run 282 left nothing stood only in
+  the script and is in the Context now.
diff --git a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
index 0a932659..e99ce342 100644
--- a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
+++ b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-02"
 decision-makers:
   [
     "repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)",
@@ -265,8 +265,8 @@ D-27 says that a suppression exists only while it is needed, and nothing enforce
 
 A suppression of a Kotlin compiler diagnostic is forbidden outright, because once it silences nothing no tool reports
 it: Qodana, the Kotlin compiler with warnings as errors and detekt all stay silent (measured by quick task 261127-va6).
-`CompilerSuppressionArchitectureTest` therefore bans it, and a real exception goes into the allowlist of that rule with a
-reason.
+So it can outlive its cause and hide the next real diagnostic at the same place. `CompilerSuppressionArchitectureTest`
+therefore bans it, and a real exception goes into the allowlist of that rule with a reason.
 
 Two mechanisms close the gap for detekt ids.
 
@@ -278,12 +278,10 @@ Two mechanisms close the gap for detekt ids.
 - build-logic cannot apply its own task classes in its build script, so `BuildLogicDetektSuppressionArchitectureTest`
   forbids any detekt-id suppression below `build-logic/`, with an empty allowlist.
 
-Which ids count comes from the `default-detekt-config.yml` of `detekt-core`. The parser reads rule ids from every
-top-level key except `config` and `console-reports`, so it also reads `standard-library`, whose name contains a hyphen.
-An id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id and
-must silence a detekt finding where it stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed
-by detekt, so a detekt id there never takes effect and no gate reports it. That gap is not gated: do not write one
-there.
+Which ids count comes from the `default-detekt-config.yml` of `detekt-core`. An id that IntelliJ and detekt both honour
+(`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id and must silence a detekt finding where it
+stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed by detekt, so a detekt id there never
+takes effect and no gate reports it. That gap is not gated: do not write one there.
 
 The gate costs little. On 2026-11-28 a forced rerun of the two copies in the command service took about 8 seconds, and
 an unchanged rerun over the whole build about 2 seconds.
@@ -444,6 +442,10 @@ the stale-suppression copies. The comment at each one gives the reason.
   longer runs again for every new release of detekt or Qodana. Both gates keep every rule, so a changed verdict changes
   no configuration, and a contradiction between the two tools that bites in the code fails one of the gates. The corpus
   last ran on 2026-12-07, and its tables stay as the evidence of the decision.
+- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The comments of the detekt gates cite this record
+  and no longer repeat it. That a stale suppression of a compiler diagnostic can hide the next one stood only in the
+  KDoc of `CompilerSuppressionArchitectureTest` and is in section Stale suppressions now. How the code reads the rule
+  catalogue is not repeated here any more.
 
 ### Duplicates: the same defect in both tools (51 rules)
 
diff --git a/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md b/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
index 4e5585d9..91a3f106 100644
--- a/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
+++ b/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-16"
+date: "2027-01-02"
 decision-makers: ["repository author"]
 ---
 
@@ -63,6 +63,7 @@ version and tags on its own type while the contracts carry no framework at runti
   it supersedes that part of ADR-0009, the rules are stated in their current form and no decision changed.
 - Decisions: D-04 and D-44 of Phase 2. Requirement: INFRA-02.
 - The author accepted the looser scope of the contracts rules (imports banned in `src/main` only, test-scope
-  declarations allowed) on 2026-11-23, when the Konsist suite of plan 02-11 was reviewed; the header comment of
-  `ContractsArchitectureTest` carries the same wording.
+  declarations allowed) on 2026-11-23, when the Konsist suite of plan 02-11 was reviewed.
 - Tighten the test-scope allowance if a contracts module ever needs a test library beyond the one the vector test uses.
+- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The KDoc of `ContractsArchitectureTest` cites this
+  record and no longer repeats it, so the clause that named its wording is gone.
diff --git a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt
index 89cbd65d..349fcac1 100644
--- a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt
+++ b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt
@@ -15,16 +15,12 @@ import kotlin.io.path.readText
 import org.junit.jupiter.api.Test
 
 /**
- * No source or script under `build-logic/` suppresses a detekt rule (quick task 261128-j6u).
+ * No source or script under `build-logic/` suppresses a detekt rule; ADR-0035 says why.
  *
- * Every Kotlin module checks its detekt suppressions with `checkStaleSuppressions`, which applies the task classes of
- * build-logic. build-logic's own build script cannot apply task classes from build-logic's `main`, so that gate cannot
- * run on build-logic itself, and a suppression of a detekt rule there could go stale without any gate noticing. The
- * project therefore forbids such suppressions under `build-logic/` instead of trying to detect their staleness. The
- * rule scans two scopes below `build-logic/`: every Kotlin source (`main` and `functionalTest`) and every Kotlin script
- * (the build and settings scripts and the precompiled script plugins), which Konsist does not collect and the build
- * hands over to `ArchitectureScopes.kotlinScripts`. Both scopes must be non-empty, so a moved directory cannot turn the
- * rule into a pass over nothing.
+ * The rule scans two scopes below `build-logic/`: every Kotlin source (`main` and `functionalTest`) and every Kotlin
+ * script (the build and settings scripts and the precompiled script plugins), which Konsist does not collect and the
+ * build hands over to `ArchitectureScopes.kotlinScripts`. Both scopes must be non-empty, so a moved directory cannot
+ * turn the rule into a pass over nothing.
  *
  * Which ids count is decided by detekt's own catalogue, `default-detekt-config.yml` of the `detekt-core` jar on the
  * runtime classpath of this suite (see the build script of `:code-rules`): a rule id, an alias of a rule, a rule-set
@@ -32,16 +28,14 @@ import org.junit.jupiter.api.Test
  * `detekt:` prefix in any letter case, and the catch-all ids `ALL`, `all` and `All`. The matching follows
  * `dev/detekt/core/suppressors/Suppressions.kt` of detekt-core; the rule also reads a trimmed id, a qualified
  * annotation name and a named array, which detekt does not honour, because build-logic has no use for them either. An
- * id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) is a detekt id: it has to
- * silence a detekt finding where it stands, so a finding that only IntelliJ reports is fixed in the code. An id that
- * only IntelliJ knows (`UnstableApiUsage`, `ConvertCallChainIntoSequence`) is none of this rule's business. The
- * catalogue reader fails closed: a missing resource, fewer than 100 rules or no `exceptions.TooGenericExceptionCaught`
- * fails the rule. It is the twin of `DetektRuleCatalogue` in build-logic, which this module cannot depend on.
+ * id that IntelliJ honours too counts as well (ADR-0035). An id that only IntelliJ knows (`UnstableApiUsage`,
+ * `ConvertCallChainIntoSequence`) is none of this rule's business. The catalogue reader fails closed: a missing
+ * resource, fewer than 100 rules or no `exceptions.TooGenericExceptionCaught` fails the rule. It is the twin of
+ * `DetektRuleCatalogue` in build-logic, which this module cannot depend on.
  *
  * The rule recognises `@Suppress`, `@kotlin.Suppress`, `@SuppressWarnings` and `@java.lang.SuppressWarnings`, with any
  * use-site target and in an array form. The build scripts of the backend and tooling modules and the scripts below
- * `scripts/` are not analysed by detekt at all, so a detekt id there never takes effect; they stay outside both this
- * rule and the module gate, and nobody should write such an id there.
+ * `scripts/` stay outside this rule and the module gate (ADR-0035).
  *
  * A real exception goes into [ALLOWED] as an entry of one path and one id with a reason. The entry admits only that
  * suppression, and an entry that no longer matches a suppression fails the rule. The annotations are read through
diff --git a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
index 0d4684aa..abdacf8e 100644
--- a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
+++ b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
@@ -14,16 +14,13 @@ import kotlin.io.path.readText
 import org.junit.jupiter.api.Test
 
 /**
- * No source suppresses a Kotlin compiler diagnostic (quick task 261127-vvk).
+ * No source suppresses a Kotlin compiler diagnostic; ADR-0035 says why.
  *
- * Quick task 261127-va6 measured that no gate reports a compiler-diagnostic suppression that has gone stale: Qodana,
- * the compiler with `allWarningsAsErrors` and detekt all stay silent. Such a suppression can therefore outlive its
- * cause and hide the next real diagnostic at the same spot, so the project forbids them instead of trying to detect
- * redundancy. The rule fails on any `@Suppress`, `@file:Suppress` or `@kotlin.Suppress`, with any use-site target,
- * whose string-literal id names a compiler diagnostic. It scans two scopes: every Kotlin source below a `src` directory
- * of the repository (the backend, tooling and build-logic modules, every test suite and the functional tests), and
- * every Kotlin script (the root and module build scripts, the settings scripts, the precompiled script plugins of
- * build-logic and the CI init scripts), which Konsist does not collect and the build hands over to
+ * The rule fails on any `@Suppress`, `@file:Suppress` or `@kotlin.Suppress`, with any use-site target, whose
+ * string-literal id names a compiler diagnostic. It scans two scopes: every Kotlin source below a `src` directory of
+ * the repository (the backend, tooling and build-logic modules, every test suite and the functional tests), and every
+ * Kotlin script (the root and module build scripts, the settings scripts, the precompiled script plugins of build-logic
+ * and the CI init scripts), which Konsist does not collect and the build hands over to
  * `ArchitectureScopes.kotlinScripts`.
  *
  * Which ids count follows the K2 frontend of Kotlin 2.5.0, which reads only string-literal arguments of
diff --git a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt
index 85825b69..9ef09060 100644
--- a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt
+++ b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt
@@ -7,13 +7,11 @@ import com.lemonappdev.konsist.api.verify.assertTrue
 import org.junit.jupiter.api.Test
 
 /**
- * A test class carries the suffix of the suite it runs in (D-17, TEST-11), so a reader and the build tell the levels
- * apart by name, and no test function hides its return type behind an expression body (RESEARCH Pitfall 3).
+ * A test class carries the suffix of the suite it runs in, and a test function has a block body (ADR-0010).
  *
  * A class with `@Test` or `@ParameterizedTest` functions under `src/<suite>/kotlin` ends with the suffix of that suite
  * and with the suffix of no other suite. Helper classes without test functions are not subject to the rule, and nested
- * test classes follow their enclosing class. An expression-bodied test whose expression returns a value is not run by
- * JUnit and is skipped without a signal, which is why the body of a test is always a block.
+ * test classes follow their enclosing class.
  */
 class TestNamingArchitectureTest {
     private val testClasses: List<KoClassDeclaration> =
`````

The governed files, which the executor edits by hand:

`````diff governed.diff
diff --git a/build-logic/src/main/kotlin/courses.detekt.gradle.kts b/build-logic/src/main/kotlin/courses.detekt.gradle.kts
index 2d2d2c55..e2ba0d1e 100644
--- a/build-logic/src/main/kotlin/courses.detekt.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.detekt.gradle.kts
@@ -66,16 +66,14 @@ fun Detekt.takeTypeResolutionFrom(typeResolved: Provider<Detekt>) {
 
 // endregion
 
-// A suppression of a detekt rule that no longer silences a finding is caught by nothing else: Qodana ignores detekt
-// ids, detekt has no unused-suppression rule, and detekt drops suppressed findings before any extension can see them.
-// So detekt itself decides, by mutation. Per Kotlin compilation, `staleSuppressionVariants<Name>` writes one copy of a
-// file per detekt suppression id with only that id switched off, the stock `detektStaleSuppression<Name>` analyses
-// the copies with the compilation's own classpath, type resolution and the shared config, and
-// `checkStaleSuppressions<Name>` requires a finding of the named rule in each copy. Every compilation gets its own
-// set, because the shared config excludes rules per source set. A module without such a suppression has no copies, so
-// the analysis task reports NO-SOURCE and costs nothing; an unchanged rerun comes from the build cache. The module
-// task `checkStaleSuppressions` bundles the compilations, is part of `check`, and is named on the CI command so that a
-// build in which no module registers it fails with task-not-found instead of skipping the gate.
+// The stale-suppression check; ADR-0035 says why it works by mutation. Per Kotlin compilation,
+// `staleSuppressionVariants<Name>` writes one copy of a file per detekt suppression id with only that id switched off,
+// the stock `detektStaleSuppression<Name>` analyses the copies with the compilation's own classpath, type resolution
+// and the shared config, and `checkStaleSuppressions<Name>` requires a finding of the named rule in each copy. Every
+// compilation gets its own set, because the shared config excludes rules per source set. A module without such a
+// suppression has no copies, so the analysis task reports NO-SOURCE and costs nothing; an unchanged rerun comes from
+// the build cache. The module task `checkStaleSuppressions` bundles the compilations. CI names it for the reason that
+// ADR-0058 gives.
 val checkStaleSuppressions =
     tasks.register("checkStaleSuppressions") {
         group = LifecycleBasePlugin.VERIFICATION_GROUP
@@ -106,12 +104,8 @@ kotlin.target.compilations.configureEach {
     val suffix = compilationName.replaceFirstChar { it.uppercase() }
     val typeResolvedDetekt = tasks.named<Detekt>("detekt$suffix")
 
-    // The detekt plugin hands detekt a Kotlin language and API version only when the compile task sets one, and the
-    // modules set none, so detekt's own compiler analyses the code at its own version, which can be older than the
-    // module compiler's. Code written for the newer language (name-based destructuring, the Uuid factories that need no
-    // opt-in at API 2.5) then comes back as compiler errors in detekt's analysis. So detekt gets the versions the
-    // compile task uses: the explicit ones, or the plugin default, and an API version that follows the language
-    // version as the compiler defaults it.
+    // detekt analyses a compilation with the versions its compile task uses (ADR-0035): the explicit ones, or the
+    // plugin default, and an API version that follows the language version as the compiler defaults it.
     val compileOptions = compilation.compileTaskProvider.map { it.compilerOptions }
     val effectiveLanguageVersion: Provider<KotlinVersion> =
         compileOptions.flatMap { it.languageVersion }.orElse(KotlinVersion.DEFAULT)
diff --git a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
index d5c4d07c..0a527c68 100644
--- a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
@@ -9,30 +9,23 @@ plugins {
     id("org.jetbrains.kotlinx.kover")
 }
 
-// The three JVM test levels of a module (D-15), as Gradle JVM Test Suites:
-//   test            unit tests: no Spring context, no containers
-//   componentTest   one service: Spring context, a PostgreSQL container, Axon in memory
-//   integrationTest the real Axon Server (and whatever else the scenario needs)
-// Gradle wires only `test` into `check`; this convention wires all three, so that `check` is the one command that
-// runs every level (D-19). Every suite sees its module and the same assertion and polling libraries (Kotest, and
-// Awaitility for results that arrive eventually, D-21); the two infrastructure suites run on a single fork (D-22) and
-// after the preceding suite. The order uses `mustRunAfter`: `shouldRunAfter` is only a hint, and Gradle ran
-// `integrationTest` before `test` in a `check` build (TestSuitesFunctionalTest). `mustRunAfter` adds no dependency, so
-// running one suite alone still runs only that suite.
+// The three JVM test levels of a module, as Gradle JVM Test Suites. ADR-0010 decides what each level may use, its
+// libraries and its forks, and that `check` runs all three; Gradle itself wires only `test` into `check`. Each
+// infrastructure suite runs after the preceding suite. The order uses `mustRunAfter`: `shouldRunAfter` is only a hint,
+// and Gradle ran `integrationTest` before `test` in a `check` build (TestSuitesFunctionalTest). `mustRunAfter` adds no
+// dependency, so running one suite alone still runs only that suite.
 
 // Test fixtures are opt-in. A module that has fixtures applies `java-test-fixtures` in its own plugins block, and then
 // every suite of the module, including `architectureTest`, sees them. A module without fixtures gets no empty
 // `testFixtures` source set: a suite dependency on it would be a dependency nobody uses (D-21), and the IDE would
 // import it as an unused module dependency.
 
-// Coverage (TEST-11): Kover instruments every `Test` task of the module, so `test`, `componentTest` and
-// `integrationTest` all feed the module's report (`koverXmlReport`, `koverHtmlReport`). No test task is excluded and no
-// class filter is set here. Kover is a Gradle plugin, not a test library: it adds nothing to any suite's dependencies.
-// The cross-module aggregation, the thresholds, the class exclusions and the CI reporting are TEST-08 and live in
-// `courses.coverage`. One thing is decided here, because only the module that registers a suite knows its source set:
-// the source set of every suite is left out of the report. Kover treats only the built-in `test` source set as test
-// code, so without this the classes of `componentTest` and `integrationTest` would count as production code and the
-// tests would measure themselves. The set is derived from the suites, not listed, so a new suite is covered too.
+// Coverage: ADR-0010 decides which suites feed the module's report. The cross-module aggregation, the thresholds, the
+// class exclusions and the CI reporting live in `courses.coverage`. One thing is decided here, because only the module
+// that registers a suite knows its source set: the source set of every suite is left out of the report. Kover treats
+// only the built-in `test` source set as test code, so without this the classes of `componentTest` and
+// `integrationTest` would count as production code and the tests would measure themselves. The set is derived from the
+// suites, not listed, so a new suite is covered too.
 
 // Container images (INFRA-09, TOOL-04): the two infrastructure suites receive the images of the version catalog as
 // system properties through `ContainerImageArguments`, whose values are task inputs, so a new image re-runs the tests.
@@ -132,13 +125,7 @@ tasks.named("check") {
     dependsOn(testing.suites.withType<JvmTestSuite>().map { suite -> suite.targets.map { target -> target.testTask } })
 }
 
-// Test fixtures hold only test helpers that several test suites share (ADR-0058). Every production configuration
-// (`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds the compile or the runtime classpath
-// of `main`, so reading the resolved graph of those two classpaths catches a test-fixtures variant whatever spelling
-// declared it: the `testFixtures(...)` helper, `requireCapability`, a variable, a bundle, a convention, or fixtures
-// that reach `main` through the `api` of another module. The task takes the graph as sorted strings from lazy
-// providers, so registering the check resolves nothing, and it runs per module, so it is safe under the configuration
-// cache and isolated projects. It is part of `check` and named on the CI command. It reads only `main`: a second
+// The check of ADR-0058, which says why it reads the resolved classpaths of `main`. It reads only `main`: a second
 // production source set must be added here when one appears.
 val checkTestFixtures =
     tasks.register<TestFixturesCheck>("checkTestFixtures") {
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt
index bf14f53b..8425b3ed 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt
@@ -8,8 +8,7 @@ import org.gradle.api.GradleException
  * `detekt-core` ships.
  *
  * Which ids count is decided by detekt's own catalogue, so a detekt upgrade needs no list maintained here. An id is a
- * detekt id when [accepts] returns a non-empty set. An id that IntelliJ and detekt both honour (`unused`,
- * `RedundantVisibilityModifier`, `ALL`) is a detekt id by design: it must silence a detekt finding where it stands.
+ * detekt id when [accepts] returns a non-empty set, also when IntelliJ honours it (ADR-0035).
  *
  * The matching follows `dev/detekt/core/suppressors/Suppressions.kt` of detekt-core. The gate reads more than detekt on
  * purpose: [accepts] trims an id, and [SuppressionSites] also reads a qualified annotation name, such as
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
index 7f5c4be7..93aaf5d0 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
@@ -33,13 +33,12 @@ import org.gradle.workers.WorkerExecutor
  * Writes one mutated copy of a Kotlin file for every detekt suppression id in a compilation, so that detekt itself can
  * decide whether the suppression is still needed.
  *
- * A suppression that no longer silences anything is invisible to detekt, which drops suppressed findings before any
- * extension can see them. Each variant is the file with exactly one id literal prefixed by `-`, which names no rule or
- * alias; a finding that detekt reports in the variant is a finding the suppression was hiding. The task writes variant
- * `<n>` below the [variantsDirectory] at the module-relative path of the file, so `src/<set>/kotlin/...` is kept and
- * the `excludes` globs of the shared detekt configuration match the variant as they match the original. Which ids count
- * is decided by the catalogue of `default-detekt-config.yml`, which the task finds in the jar of [detektClasspath] that
- * holds it (see [DetektRuleCatalogue]).
+ * ADR-0035 says why the check works by mutation. Each variant is the file with exactly one id literal prefixed by `-`,
+ * which names no rule or alias; a finding that detekt reports in the variant is a finding the suppression was hiding.
+ * The task writes variant `<n>` below the [variantsDirectory] at the module-relative path of the file, so
+ * `src/<set>/kotlin/...` is kept and the `excludes` globs of the shared detekt configuration match the variant as they
+ * match the original. Which ids count is decided by the catalogue of `default-detekt-config.yml`, which the task finds
+ * in the jar of [detektClasspath] that holds it (see [DetektRuleCatalogue]).
  *
  * The suppressions are found with the parser of the Kotlin compiler, so the work runs in a class loader of its own that
  * holds [compilerClasspath]; the task itself never touches a class of the compiler.
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
index 409ba7e7..2900833c 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
@@ -67,10 +67,8 @@ fun testFixturesConsumers(classpath: String, root: ResolvedComponentResult): Lis
  * code (ADR-0058).
  *
  * Two things trip it. The first is a finding in [productionConsumers]: the compile or runtime classpath of `main`
- * reaches a variant with a test-fixtures capability, whichever way the dependency was declared (the `testFixtures(...)`
- * helper, `requireCapability`, a bundle, a convention, or another module's `api`). The second is a module whose
- * `testFixtures` source set holds code while `main` holds none. Test configurations never reach those classpaths, so
- * they consume test fixtures freely.
+ * reaches a variant with a test-fixtures capability, whichever way the dependency was declared. The second is a module
+ * whose `testFixtures` source set holds code while `main` holds none.
  *
  * The task reads no `Project`, and its inputs are plain strings and file collections, so it is cacheable and safe under
  * the configuration cache and isolated projects.
diff --git a/scripts/ci/dump-java-processes.sh b/scripts/ci/dump-java-processes.sh
index 5531cd2f..d6d27da5 100755
--- a/scripts/ci/dump-java-processes.sh
+++ b/scripts/ci/dump-java-processes.sh
@@ -2,14 +2,10 @@
 # SPDX-License-Identifier: MIT
 # Writes a snapshot of every JVM of the current user into a directory: the thread dump with lock information, the
 # command line, the Metaspace and the heap summary of each, the process table of those JVMs, and, when a TestKit home is
-# given, the TestKit daemon logs and fatal error logs. The `functional-test` job of .github/workflows/ci.yml runs it 18
-# minutes into the build-logic TestKit suite as a watchdog and again after a failed or cancelled suite, and uploads the
-# directory as the `functional-test-diagnostics` artifact.
-#
-# Why. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where:
-# Gradle writes the XML results only when a Test task ends, and the post-job cleanup killed the test workers and the
-# fixture daemons without a trace. A thread dump of every live JVM while the hang lasts shows which test waits on what;
-# docs/adr/0033-execution-of-the-build-logic-testkit-suite.md (The hang diagnostics) records the decision.
+# given, the TestKit daemon logs and fatal error logs. The `functional-test` job of .github/workflows/ci.yml runs it as
+# a watchdog beside the build-logic TestKit suite and again after a failed or cancelled suite, and uploads the directory
+# as the `functional-test-diagnostics` artifact. docs/adr/0033-execution-of-the-build-logic-testkit-suite.md (The hang
+# diagnostics) says why and when.
 #
 # What it never does: print the content of a dump or a log (standard output gets only fixed progress lines), ask a JVM
 # for its system properties or environment, copy a heap dump (`*.hprof`), let a failing or hanging jcmd call end the
diff --git a/settings.gradle.kts b/settings.gradle.kts
index 4dae09ea..8e5a448f 100644
--- a/settings.gradle.kts
+++ b/settings.gradle.kts
@@ -14,7 +14,7 @@ rootProject.name = "axon5-dcb-courses"
 //   tooling/{code-rules,doctor}                                         flat projects named like their directories
 // `platform/`, `build-logic/`, `frontend/`, `docs-site/` and `tooling/` stay at the top level. Each phase adds the
 // modules it needs. Every project gets a flat name, and a project in a nested directory is mapped to its directory
-// through `projectDir`, so Gradle synthesizes no empty intermediate project such as `:tooling`.
+// through `projectDir` (ADR-0009).
 
 include(
     ":platform",
`````

Four files are edited by text:

- `.planning/PROJECT.md`, the row "JUnit 6 runner + Kotest Assertions/Property (TEST-14)": the second cell becomes
  `ADR-0010`. The third stays.
- `.planning/codebase/CONCERNS.md`, the line numbers after five file names: `settings.gradle.kts:23,38` becomes `24,40`,
  `ConflictRetryTest.kt:174,185` becomes `218,229`, `courses.detekt.gradle.kts:79-85,171` becomes `77-83,165`,
  `courses.test-suites.gradle.kts:139-171` becomes `130-162`, and `AxonServerEnvironment.kt:18-33` becomes `18-32`.
- `IgnorableCodePointsTest.kt`, the KDoc of the class: delete the sentence "Every test has a block body: a test that
  returns a value other than `Unit` is silently skipped by JUnit." and the empty KDoc line above it.
- The todo `2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md`. After "and ADR-0053 and for UP-0012."
  in the paragraph on the groups of ADRs, add "Quick task 270102-hno did it for ADR-0009, ADR-0010, ADR-0033, ADR-0035,
  ADR-0038, ADR-0042, ADR-0052, ADR-0058 and ADR-0059." and wrap the paragraph again. "What is left is the comparison
  with the other ADRs." stays, because ADR-0003 and others are not compared yet. Delete the bullet on ADR-0035 and the
  entry `build-logic/src/main/kotlin/courses.detekt.gradle.kts` under `files`. When no bullet of
  that list is left, as after 270102-hko, delete the sentence in front of it too, which starts with "The planning of the
  second slice met".
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Each place cites its owner, and each fact stands there</name>
  <files>.planning/PROJECT.md, .planning/codebase/CONCERNS.md, .planning/codebase/TESTING.md, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md, backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePointsTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt, backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt, backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt, backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt, build-logic/src/functionalTest/resources/junit-platform.properties, build-logic/src/main/kotlin/courses.detekt.gradle.kts, build-logic/src/main/kotlin/courses.test-suites.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt, docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md, scripts/ci/dump-java-processes.sh, settings.gradle.kts, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt</files>
  <precondition>The branch holds the first part of the comparison: the todo of 2026-12-30 names quick task 270102-hd5. When it does not, the orchestrator has not merged main yet: stop and report.</precondition>
  <read_first>
The tables above, the patches `texts.diff` and `governed.diff`, and the four edits by text.
  </read_first>
  <action>
Work from the root of the lane worktree, and run each git command alone, because the sandbox refuses git in a pipe, a
chain, a loop or with a redirect. `D` in this plan is `/private/tmp/claude-501/s/981678287455/scratchpad/hno-run`.

1. Run the first verify line, which writes the four blocks of this plan into `D`.
2. Run `git apply --index` on `texts.diff`, which brings the owners first. When it does not apply, stop and report, and
   do not retype it.
3. Make the four edits by text, and stage the files. Read each of the five line references of `CONCERNS.md` against its
   file after step 4, because a merge before this task may have moved one. Then the right number goes into `CONCERNS.md`
   and into its row of `facts.txt` in `D`.
4. Make the changes of `governed.diff` with the Edit tool only, because these seven files are governed. When a prompt is
   declined, stop and report. Then run `git apply -R --check` on `governed.diff`, which passes only when the edits equal
   the patch. It proves the typing, so do not repeat it after a later fix. Stage the seven files by name.
5. When you met another retelling while you worked, add it to the list of the todo and change nothing else for it. The
   todo stays in `pending/`.
6. Ask the review questions of ADR-0029 (section Confirmation) about the changed files and run the verify commands up to
   the build. Commit as `docs: cite the owner of each decision on the build and the tests (quick task 270102-hno)`.
7. On the commit, run Qodana and the last two lint commands, each into a log in `D`, as section 4 of
   `verify-before-commit` says. When one of them asks for a fix in a comment or a text, make it, run the verify commands
   up to the build again and commit it. Then repeat the lint, and Qodana too when it failed or when the fix changed a
   Kotlin or Gradle file.
8. Write the SUMMARY with the two tables of this plan (for a place that changed also what it says now), the open place
   and the Verification list that `verify-before-commit` asks for. Leave it uncommitted, because the orchestrator
   commits it. Delete the directory `D`.

Change comments and texts only. When a check asks for more than that, stop and report.
  </action>
  <verify>
    <automated>P=.planning/quick/270102-hno-no-tracked-live-artifact-retells-a-decis/270102-hno-PLAN.md; D=/private/tmp/claude-501/s/981678287455/scratchpad/hno-run; mkdir -p "$D"; rc=0; for n in check.py facts.txt texts.diff governed.diff; do awk -v n="$n" '/^`````/ { p = ($2 == n); next } p' "$P" > "$D/$n"; test -s "$D/$n" || { echo "empty: $n"; rc=1; }; done; (exit $rc)</automated>
    <fails_when>non-zero exit, with the name of a block that is missing from the plan</fails_when>
    [VALIDATED: exit 0, and the four files equal the ones that the scratch clone proved; exit 1 with a name that the plan lacks]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/hno-run; mise x -- python3 -I "$D/check.py" origin/main "$D/facts.txt" "$D/texts.diff" "$D/governed.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a changed file differs in more than its comments, a comment that a program reads changed, a cut line is back, or a fact is missing at its owner</fails_when>
    [VALIDATED: 27 files compared, 155 cut lines, 13 facts, 0 problems; exit 1 at the base and for each planted change]
    <automated>node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md</automated>
    <fails_when>non-zero exit, or the message is not "Generated 6/6 sections."</fails_when>
    [VALIDATED: six sections in the scratch clone]
    <automated>git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a changed line of the file gives 1]</automated>
    <fails_when>non-zero exit, with a diff: a changed line of PROJECT.md or of the codebase map reached a generated section after all. Then stop and report</fails_when>
    [VALIDATED: no diff in the scratch clone after generate-claude-md]
    <automated>mise x -- bash scripts/ci/test-dump-java-processes.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed"</fails_when>
    [VALIDATED: 37 passed, 0 failed]
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations skill-mapping shellcheck reuse</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: every step but claude-md passes in the scratch clone; claude-md needs the GSD installation of the main checkout, which a clone does not find]
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    [VALIDATED: its compilation and its detekt tasks pass in the scratch clone; the TestKit suite was not run while planning. The region that `QualityGatesFunctionalTest` compares did not change]
    <automated>mise x -- ./gradlew build :koverVerify :checkCoverageTiers --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    [VALIDATED: the module checks, the architecture suites, Dokka, checkAdrs and spotlessCheck, which it includes, pass in the scratch clone; the containers and the coverage were not run while planning]
    <automated>scripts/qodana.sh</automated>
    <fails_when>non-zero exit: 255 means findings, any other status means that no analysis ran</fails_when>
    Not run while planning: it reads the commit of this task.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or the last line names failed steps or a PARTIAL run</fails_when>
    [VALIDATED: the ten steps above that read the changed files pass in the scratch clone; the rest was not run while planning]
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    Not run while planning: it runs every shell test, once, on the commit of this task.
  </verify>
  <done>
Each of the 35 files cites its owners or holds the fact that moved there, the code and configuration files differ in
their comments only, `.claude/CLAUDE.md` is unchanged, the todo is pending without the nine ADRs, the build, Qodana and
the whole lint pass on the commit, and the SUMMARY holds the tables.
  </done>
</task>

</tasks>

<after_the_merge>
For the orchestrator:

- Add the row of this task to `.planning/STATE.md`.
- The author sets the label `governance-approved` on the pull request, because seven changed files are governed.
- Show the author the three texts that ADR-0010, ADR-0033 and ADR-0035 gain, because they had no owner before.
</after_the_merge>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| --- | --- |
| Comments into the programs that read them | shellcheck, REUSE, `checkUpstreamRecords`, the catalogue generator and `QualityGatesFunctionalTest` read comments of the changed files |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --- | --- | --- | --- | --- | --- |
| T-hno-01 | Tampering | The code of a gate changes together with its comment, such as the stale-suppression check, the test fixtures check or an architecture rule | high | mitigate | `check.py` compares every changed file without its comments with the base, the gates and their tests run in the build, and the author's label covers the seven governed files |
| T-hno-02 | Tampering | A comment that a program reads gets lost, such as an `UPSTREAM` marker or a region marker | medium | mitigate | `check.py` compares these comments too, and the programs that read them run |
| T-hno-03 | Repudiation | The reason of a gate goes with its copy | medium | mitigate | `check.py` checks each fact at its owner |
| T-hno-04 | Information disclosure | Private data in a new text | low | mitigate | The new texts name files, records and decisions only |
| T-hno-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |

ASVS level 1, block on high. No high threat is open.
</threat_model>

<verification>
- Every verify command passes on the final commit.
- `git diff --name-status --merge-base origin/main` lists the 35 files of `files_modified` with `M`, the files of this
  directory once the orchestrator has committed them, and nothing else.
- Qodana reports zero problems on the last commit that changes a Kotlin or Gradle file.
</verification>

<success_criteria>
- Whoever changes one of these decisions changes one text.
- Whoever reads a comment learns at its line what the line does and where its reason stands.
- No setting, script, test or task behaves differently.
- The todo is pending and says what is left.
</success_criteria>

<output>
Create `.planning/quick/270102-hno-no-tracked-live-artifact-retells-a-decis/270102-hno-SUMMARY.md` when done, and leave
it uncommitted.
</output>
