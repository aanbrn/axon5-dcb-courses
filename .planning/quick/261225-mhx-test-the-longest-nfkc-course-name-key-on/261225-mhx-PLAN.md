---
phase: quick-261225-mhx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt
  - docs/catalogues/rejection-codes.md
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
autonomous: true
requirements: [COURSE-02]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "On a real Axon Server, CreateCourse with a name of MAX_LENGTH copies of U+FDFA, whose key has 1800 code points, answers with a typed CreateCourseResult and never with a technical error"
    - "The CourseCreated event of that name is stored exactly once under the course-name tag of 1800 code points, is found by that tag, and a second course with the name is rejected as course-name-taken"
    - "The test holds on a fresh server and on one that outlives the run, although the longest name cannot be made unique"
    - "One internal function of contracts-kernel, requireValidName, owns the validity rule of a display name; CourseName and StudentName state only their own MAX_LENGTH and label"
    - "In the kernel's production sources, KDoc included, only isIgnorableCodePoint lists the ignorable code points, only ValidName.kt says what a name refuses, and IgnorableCodePoints.kt names neither a name type nor normalizeCourseName (ADR-0029 questions 2 and 3)"
    - "Behaviour is unchanged: both types refuse the same texts with the same messages, each under its own label"
  artifacts:
    - path: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt"
      provides: "The integration test of the longest course name key"
      contains: "MOST_EXPANDED.repeat(CourseName.MAX_LENGTH)"
    - path: "docs/catalogues/rejection-codes.md"
      provides: "The generated catalogue, which lists the new test under course-name-taken"
      contains: "the longest key a valid course name can have"
    - path: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt"
      provides: "The one validity rule of a display name"
      contains: "internal fun requireValidName("
  key_links:
    - from: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt"
      to: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt"
      via: "init block calls requireValidName with its MAX_LENGTH and the label"
      pattern: "requireValidName\\(value, MAX_LENGTH, \"course name\"\\)"
    - from: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt"
      to: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt"
      via: "init block calls requireValidName with its MAX_LENGTH and the label"
      pattern: "requireValidName\\(value, MAX_LENGTH, \"student name\"\\)"
    - from: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt"
      to: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt"
      via: "normalizeCourseName drops what isIgnorableCodePoint holds for, and its KDoc links there instead of listing it"
      pattern: "\\[isIgnorableCodePoint\\]"
    - from: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt"
      to: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt"
      via: "isRefusedInName calls isIgnorableCodePoint"
      pattern: "isIgnorableCodePoint\\(codePoint\\)"
---

<objective>
Prove on a real Axon Server that the longest uniqueness key a valid course name can have ends in a typed result, and
give the validity rule of a display name one owner in the kernel.

Purpose: success criterion SC1 of phase 3 promises a typed result for every valid name, and no test covered the name
whose key grows the most. The validity rule is written twice, in `CourseName` and in `StudentName`, against question 2
of ADR-0029.

Output: one integration test, the regenerated rejection-code catalogue, and `ValidName.kt` with the rule that both name
types call.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md
@.planning/todos/pending/2026-12-20-share-one-validity-rule-between-coursename-and-studentname.md
@.claude/skills/verify-before-commit/SKILL.md

No CONTEXT.md exists for a quick item, so the plan cites no decision of its own phase. Every fact below was measured at
planning on a scratch clone of HEAD 245e3001, on JDK 25 and the Axon Server image of the catalog (2026.1.9).
</context>

<planning_facts>
1. **U+FDFA is the true worst case.** A scan of every code point that a name may hold, through the whole of
   `normalizeCourseName` (NFKC, lower case, NFKC, white space collapse, trim), gives 18 code points and 33 UTF-8 bytes
   for U+FDFA. The next ones are U+FDFB with 8 code points and U+3316 with 18 bytes. The order is the same when nothing
   composes, so no mix of code points beats 100 copies of U+FDFA. The key has 1800 code points and 3300 UTF-8 bytes; the
   name itself has 100 code points and 300 bytes.
2. **The store gives a typed result, so no bound and no other key form is needed, and ADR-0039 stays as it is.** On the
   Testcontainers Axon Server, through the production wiring:

   | Command                                                              | Result                                            |
   | -------------------------------------------------------------------- | ------------------------------------------------- |
   | First course with the longest name                                   | `Created`, in 122 ms                              |
   | Sourcing by the `course-name` tag                                    | exactly one event, equal to what was written      |
   | Second course with the longest name                                  | `Rejected(course-name-taken)`                     |
   | Course with 99 copies of U+FDFA                                      | `Created`; each key finds only its own event      |
   | Ten concurrent courses with one name of 98 copies, U+3316 and U+33AF | one `Created`, nine `Rejected(course-name-taken)` |

   This agrees with the "No hash" paragraph of ADR-0039, whose probe had accepted tag values of 70 019 bytes.
3. **The longest name cannot be unique.** All 100 code points are U+FDFA, so a server that outlives a run
   (Testcontainers reuse, or `-Pcourses.axonserver.external`) already holds the course. The first command
   therefore answers `Created` or `Rejected(course-name-taken)`, and the test accepts exactly these two. What follows
   holds either way: one event under the key, and a second course rejected as `course-name-taken`. Only a server that
   does not hold the name yet exercises the append under the longest key. CI always starts such a server.
4. **The new test changes a generated page.** `docs/catalogues/rejection-codes.md` lists every test that references a
   rejection constant, and `CatalogueArchitectureTest` fails until the page is regenerated.
5. **The whole change was tried at planning.** On a scratch clone the code of both tasks, every KDoc edit and the
   regenerated catalogue included, passed the Gradle checks of Task 2, step 8. Dokka accepts a KDoc link from a public
   declaration to an internal function. An earlier wording of the KDoc passed 17 of the 18 lint steps; the 18th,
   `claude-md`, needs the untracked GSD installation that a clone lacks. Qodana did not finish at planning, so Task 2 is
   its first run on this change. The profile limits `SameParameterValue` to private functions, so an internal
   `requireValidName` whose two callers both pass 100 is no finding of that inspection.
</planning_facts>

<ownership>
The answers to the review questions of ADR-0029, for each whole artifact:

- `ValidName.kt` (new): one purpose, the validity rule of a display name. It holds `requireValidName` and
  `isRefusedInName`, which moves here from `IgnorableCodePoints.kt`, because which code points a name refuses is part of
  the rule. It names no caller. ADR-0022 owns the decision, and the KDoc cites it.
- `CourseName.kt`: the course name, its limit and its uniqueness key (ADR-0039). The KDoc of the type stops listing
  the rule. The KDoc of `normalizeCourseName` stops listing the ignorable code points, which `isIgnorableCodePoint`
  owns, and stops restating that a name refuses control characters, which `ValidName.kt` owns. It keeps what the
  function itself does, and it gains the warning that a change of the code points it drops changes the persisted keys.
- `StudentName.kt`: the student name and its limit. Its KDoc stops listing the rule and stops comparing itself with
  `CourseName`. The two limits stay two constants, because they are independent decisions, and each KDoc says why.
- `IgnorableCodePoints.kt`: after the move it holds only what the file name says. The KDoc of `isIgnorableCodePoint`
  stops saying what a name refuses and what `normalizeCourseName` drops, so nothing in the file points back to a user.
  The two reasons that leave it have their owners already: ADR-0022 holds the PRECIS reason for the refusal, and ADR-0039
  holds that the rule and the key agree and what a JDK upgrade may change in a key.
- `AxonServerSerializationIntegrationTest.kt`: its purpose, that the contracts survive storage and are found by their
  tags, covers the longest tag value. It already holds the helpers `createCourse` and `source`, which a new class would
  copy.
- `CourseNameTest.kt`, `StudentNameTest.kt`: the tests of the two types. The KDoc of `StudentNameTest` lists the rule
  too and stops doing so.
- `docs/catalogues/rejection-codes.md`: generated, never edited by hand.

Places outside the task that cite or restate the rule, all still true and left alone: ADR-0022 (owner of the decision;
its Confirmation names the tests, whose names stay), ADR-0039 (cites ADR-0022), `IgnorableSamples.kt` (restates the
refused code points on purpose, independently of the production predicate), `IgnorableCodePointsTest.kt` (calls
`isRefusedInName`, same package, no import), `JsonRoundTripTest.kt` (pins the end of the message, which does not
change). The kernel file lists of `.planning/codebase/ARCHITECTURE.md` and `STRUCTURE.md`, and the copy of the first in
`.claude/CLAUDE.md`, do not name the new file. They are hot files, so the next map refresh adds it.
</ownership>

<detector_outcomes>
- API coverage: the detector ran on the task description and returned `detected: false`, so no COVERAGE.md is needed.
- Assumption delta: `skipped`, reason `phase_unresolved` (a quick task has no roadmap section), so no checkpoint.
- Schema push: no schema file of a listed ORM is in scope, so no push task.
- Security (ASVS level 1, block on `high`): see `<threat_model>`. No threat is high without a mitigation.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "a course with the longest key is created and its name is taken" on a real Axon Server</name>
  <files>backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt, docs/catalogues/rejection-codes.md</files>
  <precondition>Docker runs (`docker info` exits 0), because the integration suite starts Axon Server through Testcontainers.</precondition>
  <read_first>
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt (whole)
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt (whole)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 4, 5 and 6
    - planning facts 1 to 4 above
  </read_first>
  <action>
1. In the private companion of the class add two constants with a one-line KDoc each. `MOST_EXPANDED` is the string with
   the Kotlin Unicode escape of U+FDFA (backslash, `u`, `FDFA`), never the character itself; its KDoc names U+FDFA as
   the code point that the normalisation of a course name expands the most, into 18 code points. `LONGEST_KEY` is
   1_800, the code points of the longest key: 18 for each of the 100 code points of the longest name.
2. After the test of the sealed command result add the test
   `the longest key a valid course name can have is stored once, found by its tag and taken for a second course`:
   - build the name with `CourseName.of(MOST_EXPANDED.repeat(CourseName.MAX_LENGTH))` and assert that its `normalized`
     form has `LONGEST_KEY` code points (`codePointCount`), so the test cannot silently stop testing the longest key;
   - create a course with a fresh ID and this name through `createCourse` and assert with the Kotest matcher
     `shouldBeIn` that the result is `CreateCourseResult.Created` or
     `CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)`; a technical error throws here;
   - source by `Tag.of(Tags.COURSE_NAME, <the normalized form>)`, take the `single()` event, read it as `CourseCreated`
     with `application.messageConverter` and assert that its `normalizedName` equals the normalized form;
   - create a second course with another fresh ID and the same name and assert the same rejection.
   Give the test a short KDoc that states planning fact 3: this name is the only one that is not fresh; only a server
   that does not hold it yet, as in CI, exercises the append under the longest key; one that outlives a run rejects the
   first creation too, and the one stored event and the rejection of the second course hold either way.
3. In the first paragraph of the class KDoc replace `are found by their TypeID tags and by nothing else` with `are found
   by their tags, the longest course name key included, and by nothing else`. Change nothing else in the class, and let
   `mise x -- ./gradlew spotlessApply --console=plain` rewrap the paragraph.
4. Regenerate the catalogue with `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`. Only
   `docs/catalogues/rejection-codes.md` changes: the new test in the row `course-name-taken`, and the column padding of
   the other rows.
5. Run the checks of `verify-before-commit`, section 2, for this change:
   `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`.
   Then commit both files as `test(command-service): prove the longest course name key on Axon Server`.

If the test fails because the store does not give a typed result, stop and report it as a checkpoint with the raw error.
Do not bound the key and do not change its form: that choice amends ADR-0039 and belongs to the author.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:integrationTest --tests '*AxonServerSerializationIntegrationTest.the longest key a valid course name can have*' :architecture-rules:architectureTest --console=plain</automated>
  </verify>
  <done>The new test passes against the Testcontainers Axon Server (at HEAD the command fails, because no test matches the filter), the catalogue lists it under `course-name-taken`, every check of step 5 passes, and the two files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Give the validity rule of a display name one owner, requireValidName</name>
  <files>backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt</files>
  <read_first>
    - the four main files and the two test files above that exist (whole main files; in the tests, the test `an ignorable code point outside the format category is rejected alone, inside a name and at its end`)
    - docs/adr/0022-valid-by-construction-command-values.md, Decision Outcome
    - the ownership block of this plan
    - .claude/skills/verify-before-commit/SKILL.md, sections 2 to 6
  </read_first>
  <action>
This is a refactoring: which texts a name refuses, every message and every key stay as they are.

1. Pin the labels first, because no test does and the label becomes a parameter. In both test files, in the test named in
   read_first, extend the expected text to the whole message: `A course name must not contain control, invisible,
   unassigned or malformed characters` in `CourseNameTest`, and the same with `A student name` in `StudentNameTest`. Run
   `mise x -- ./gradlew :contracts-kernel:test --console=plain`; it passes on the old code.
2. Create `ValidName.kt` in the kernel package with the SPDX line and two internal functions:
   - `requireValidName(value: String, maxLength: Int, label: String)`, a block body with the three `require` checks of
     today in today's order (trimmed, 1 to `maxLength` code points, no code point that `isRefusedInName` refuses) and
     today's three messages, with `$label` for the name of the type and `$maxLength` for the limit. Its KDoc states the
     rule once, cites ADR-0022 as the owner of the decision, says that the function refuses and never repairs, so a
     caller trims raw text first, and documents the three parameters and the exception.
   - `isRefusedInName(codePoint: Int)`, moved from `IgnorableCodePoints.kt` with an unchanged body and removed there. Its
     KDoc loses the sentence that names the two callers.
3. In `CourseName` and `StudentName` replace the body of `init` with one call of `requireValidName` with `value`,
   `MAX_LENGTH` and the label, `course name` or `student name`. Keep the constructor property, `of`, `toString` and
   `normalized`.
4. Shorten the KDoc of both types: a name is valid by construction (ADR-0022), it keeps the rule of `requireValidName`
   with `MAX_LENGTH` as its limit; the `@throws` tag says that the value breaks the rule of a valid name. Drop the lists
   of refused code points. Keep in `CourseName` that the display form is kept as written and that two names are the same
   when their `normalized` forms are equal, and in both that `of` trims and the constructor refuses.
5. State each rule only at its owner in the two KDoc blocks that still copy one (ownership block):
   - `normalizeCourseName` in `CourseName.kt`: replace the list of the ignorable code points in the first sentence of the
     second paragraph with a link: the code points for which `isIgnorableCodePoint` holds are dropped first, so that a
     name with an invisible character is the same name as the one without it. Keep the reason for dropping them before
     the NFKC step and everything about NFKC, lower case, collapse and trim. Replace the sentence about control
     characters with what the function does: it does not check that the text is a valid name (`requireValidName`), it
     keeps a control character, and a white space control such as the tab collapses into one space like any other white
     space. In the one-way paragraph say that changing this function, or the code points it drops, silently breaks the
     uniqueness.
   - `isIgnorableCodePoint` in `IgnorableCodePoints.kt`: drop `of a name` from the first sentence and the whole sentence
     that a name must not hold one and that `normalizeCourseName` drops it. In the bullet of the format characters write
     `count with` for `are refused with`. Reduce the last paragraph to the fact about the code points: neither `trim` nor
     a white space pattern treats any of them as white space, and NFKC keeps all of them but two Hangul fillers, which it
     turns into a third one, so an invisible one survives all three, and a text that holds it can look like the text
     without it, or look blank. The PRECIS sentence and the sentences on the JDK upgrade go, because ADR-0022 and
     ADR-0039 own them. The list of the four kinds stays, because this predicate owns it.
6. Say in the KDoc of each `MAX_LENGTH` why it is a limit of its own: the one of a course name also bounds the length of
   the uniqueness key that `normalizeCourseName` makes, and a student name is not unique, so its limit bounds no key.
7. In the class KDoc of `StudentNameTest` replace the list of the rule with: it keeps the rule of a valid name (ADR-0022)
   and refuses exactly the code points that a course name refuses. Run `spotlessApply` before the checks.
8. Run the checks of `verify-before-commit`, section 2:
   `mise x -- ./gradlew :contracts-kernel:check :serialization-jackson:check :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`.
   Commit the six files as `refactor(contracts-kernel): give the validity rule of a display name one owner`.
9. After this last code commit run `scripts/qodana.sh` once, as section 3 of the skill says, with a `QODANA_WORK_DIR` of
   your own under `$HOME` when another agent may run Qodana. Then run `mise x -- scripts/lint.sh`. Add no suppression
   and no baseline for any finding.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :contracts-kernel:check :serialization-jackson:check :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>owners="$(git grep -l 'must not start or end with whitespace' -- backend/contracts/kernel/src/main)" && test "$(printf '%s\n' "$owners" | wc -l)" -eq 1 # [HEAD=2 EXPECT==1 @245e3001]</automated>
    <automated>test "$(grep -cE 'CourseName|StudentName' backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt)" -eq 0 # [HEAD=2 EXPECT==0 @245e3001]</automated>
    <automated>test "$(grep -cE 'Default_Ignorable_Code_Point|variation selector' backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt)" -eq 0 # [HEAD=2 EXPECT==0 @245e3001]</automated>
    <automated>scripts/qodana.sh</automated>
  </verify>
  <done>`ValidName.kt` is the only production source of the kernel that states the rule and its messages, KDoc included, `isIgnorableCodePoint` alone lists the ignorable code points and its file names no user, `CourseName` and `StudentName` pass only their limit and label, the property tests, the golden files of `:serialization-jackson`, both architecture suites and `scripts/lint.sh` pass, Qodana exits 0 with zero problems, and the six files are committed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| caller to command contract | An untrusted name becomes a `CourseName` or a `StudentName`; only the constructors stand between the text and the domain |
| command service to Axon Server | The normalised name leaves the service as a tag value, in the sourcing criteria and in the append condition |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-quick-mhx-01 | Denial of service | `normalizeCourseName` as the `course-name` tag | medium | mitigate | `CourseName.MAX_LENGTH` bounds the key to 1800 code points (3300 bytes), and Task 1 proves that the store takes the longest one with a typed result |
| T-quick-mhx-02 | Tampering | `requireValidName` | high | mitigate | A refactoring that let a refused code point through would admit a blank-looking or misleading display name into an event. The uniqueness key stays safe, because no code of `normalizeCourseName` or `isIgnorableCodePoint` changes, only their KDoc. `IgnorableCodePointsTest`, `CourseNameTest` and `StudentNameTest` compare the refused set over every code point, and the bounds and trimming tests of both types stay unchanged |
| T-quick-mhx-03 | Information disclosure | the messages of `requireValidName` | low | accept | The messages hold the label and the limit and never the value, as today |
| T-quick-mhx-SC | Tampering | npm/pip/cargo installs | high | mitigate | The plan installs no package and changes no dependency, so nothing reaches the gate |
</threat_model>

<verification>
- Every command of step 5 of Task 1 and of steps 8 and 9 of Task 2 passed on the committed content. The SUMMARY.md lists
  each one verbatim with its result and commit, as section 7 of `verify-before-commit` says.
- `git diff --name-only` against the start of the task names only the files of `files_modified` and the files of this
  quick task's directory.
- Both todos stay in `.planning/todos/pending/`. The orchestrator moves them after the merge.
</verification>

<success_criteria>
- A course with the longest possible key ends in a typed result on a real Axon Server, and a test proves it.
- The validity rule of a display name is written in one function, and the two name types state only their limit and
  label. No KDoc of the kernel's production sources copies that rule or the list of the ignorable code points.
- No behaviour, message, golden file, dependency or ADR changed.
</success_criteria>

<output>
Create `.planning/quick/261225-mhx-test-the-longest-nfkc-course-name-key-on/261225-mhx-SUMMARY.md` when done
</output>
