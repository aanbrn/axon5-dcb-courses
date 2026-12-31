---
phase: quick-261231-sgs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/codebase/CONVENTIONS.md
  - .claude/CLAUDE.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
autonomous: true
requirements: [TEST-10, DOC-03]

estimate:
  tokens: 10000
  raw_tokens: 20000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The KDoc conventions say that the KDoc of a class tells why the class exists when its name does not tell, by what would go wrong or be missing without it"
    - "The rule names the kinds of classes it concerns above all, and says that a simple class needs no such sentence"
    - "Every session reads the rule, because its first line stands in the generated Conventions section of .claude/CLAUDE.md and is complete by itself"
    - "The KDoc of RecorderGuard says what happens without it, and an application without a decision recorder still does not start"
    - "The JSON tests of a course name and a capacity use the real CreateCourse command, and the sample class that nobody could explain is gone"
    - "ADR-0030 says that a habit of this repository may be used in an upstream project when it contradicts neither the rules nor the style there, and the rules of the target still win"
    - "Each of the two rules is written in one place, and no other live text contradicts it"
  artifacts:
    - path: ".planning/codebase/CONVENTIONS.md"
      provides: "The KDoc rule, in the list KDoc of the section Comments"
      contains: "Say in the KDoc of a class why it exists when its name does not tell"
    - path: ".claude/CLAUDE.md"
      provides: "The first line of the rule, written by generate-claude-md"
      contains: "Say in the KDoc of a class why it exists when its name does not tell"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      provides: "The reason of RecorderGuard in its KDoc"
      contains: "Without it an application that has no"
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The sentence on our own habits in an upstream project, and the update note"
      contains: "A habit of this repository may still"
  key_links:
    - from: ".planning/codebase/CONVENTIONS.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies the first line of each bullet"
      pattern: "Say in the KDoc of a class why it exists"
---

<objective>
Whoever opens a class whose name does not tell why it exists finds the reason in its KDoc. In an upstream project we
may use a habit like this one too, when nothing there speaks against it.

Purpose: on 2026-12-31, in a patch for AxonIQ/AxonFramework (pull request 5387), the comment of the Java test fixture
`WithoutBoxMethod` first said only what the class is. The author asked whether a maintainer would see why it exists at
all, and the comment was rewritten to say that it is a precaution. The author then proposed to make a rule of it. The
narrow form and the wording come from the agent, and the author agreed to do the task. On upstream projects the author
said that we may use some of our own rules in other projects when they do not contradict the rules there.

Output: one rule in the KDoc conventions, the two classes that broke it, and one sentence with its note in ADR-0030.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
@.planning/codebase/CONVENTIONS.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
</context>

<planning_decisions>

**Owner of the KDoc rule: `.planning/codebase/CONVENTIONS.md`.** What else speaks about KDoc, and why it is not the
owner:

| Artifact                                              | What it owns                                                      |
| ----------------------------------------------------- | ----------------------------------------------------------------- |
| ADR-0035 and `config/detekt/detekt.yml`, TEST-10      | that KDoc is there and well formed, which a tool can check        |
| ADR-0029, question 1 of the review questions          | that each artifact has one purpose; KDoc is one place to state it |
| ADR-0028                                              | how the sections of `.claude/CLAUDE.md` are generated             |
| ADR-0048                                              | where pages for people and skills for agents stand                |
| `.github/CONTRIBUTING.md`                             | one line: public Kotlin declarations carry KDoc                   |
| skill `write-codebase-map`                            | how the map is written; a rule that only the map states stays there as written |

None of them says what the KDoc of a class has to tell. The list "KDoc" of CONVENTIONS.md already does for a test class
and for a decision model, so the new bullet stands between these two.

**The first line carries the whole rule.** `generate-claude-md` copies only the first line of each bullet (UP-0023).

**Owner of the upstream sentence: ADR-0030**, in the paragraph that already says whose rules apply. The skills
`upstream-contribution`, `contribute-to-axoniq`, `contribute-to-detekt` and `contribute-to-gsd-core` say only that the
rules of the target win on the terms of ADR-0030. That stays true, so none of them changes.

**The classes.** All 584 classes, objects and interfaces of `backend/`, `tooling/` and `build-logic/` were read with
their KDoc, test suites and fixtures included, and the five classes inside build scripts too. Two break the rule:

| Class                                     | What is wrong                                                                              | Fix                                                                                       |
| ----------------------------------------- | ------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------- |
| `RecorderGuard`                           | The KDoc says what it carries. The reason stands only in a comment where it is registered. | The reason moves into the KDoc, and the comment goes, so it stands once. The KDoc of `enhance()` lists the guard with the rest. |
| `CourseDraft`, private in `JsonRoundTripTest` | A copy of `CreateCourse` without the course ID. Nothing says why it exists.                 | It goes, and its three tests use `CreateCourse`.                                          |

The reason of `RecorderGuard` is recorded in
`.planning/phases/02-runtime-infrastructure-dcb-spikes/02-09-SUMMARY.md`, Deviations, item 1: an application without a
recorder "started normally and failed at its first command".

`CourseDraft` came with plan 03-03, and `CreateCourse` only with plan 03-08. Nobody wrote down a reason for it, and none
is left today, so a KDoc could only invent one. The three tests keep their names and what they check.

These were doubtful and stay as they are, because the reason can be read:

| Class                                                                      | Where the reason stands                                                                      |
| -------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| `KotlinScriptArguments`                                                    | its KDoc: the files are resolved when the task runs, "never at configuration time"           |
| `Both`, `JournalAndMemory`                                                 | the KDoc of the class around each says why a test needs both recorders                       |
| `MonotonicVersion7Source`                                                  | its KDoc, and `Version7UuidGenerator` in the same file                                       |
| `PostgresEnvironment`                                                      | its KDoc: one container for the whole JVM                                                    |
| `WriteStaleSuppressionVariants`                                            | its KDoc: it runs in a class loader that holds the compiler                                  |
| `CollectingDecisionRecorder`, `ClosingRecorder`, `CapturingTransaction`, `InMemoryStore` | the name and one sentence of KDoc                                              |
| `CapacityToNumber`, `FileView`, `Forward`                                  | the name and one sentence of KDoc                                                            |
| `ResultShape`, private in `CommandOutcomes`                                | the KDoc of `CommandOutcomes`: the shape is found by reflection once per command class and then kept |
| the probes in `identifierprobes`                                           | the comment at the head of each file                                                         |
| `StartAction`, `VerifyAction` in `DetektCompilerErrorGate`                 | the KDoc of the class around them, which says that one gate is shared by its two actions     |
| private payloads such as `TaggedOnGetter` and `OptionallyTagged`           | the name and the tests that use them                                                         |

**No check.** Whether a name tells the reason is a judgment, so no detekt rule and no script joins the rule.

**No governed file.** `governance/governed-paths.txt` lists none of the five files. `.claude/CLAUDE.md` is written by the
generator only.

**Start of the work.** The executor starts on the lane after pull request 405 (branch
`gsd/phase-4-colima-settings-one-owner`) is merged into `main` and `main` into the lane. That pull request changes none
of the five files, and none of its classes breaks the rule.

**Tested in scratch copies of the lane** with the patches below. On the lane after that merge: `generate-claude-md` adds
exactly one line; the lint steps `typos`, `vale`, `claude-md`, `claude-md-citations`, `link-cycles`, `link-anchors`,
`editorconfig`, `latin-script` and `eol` pass; `spotlessCheck`, `checkAdrs` and `:command-service:detektMain` pass. On
the lane before it, with the same code and a KDoc of `enhance()` that did not name the guard yet:
`:serialization-jackson:test`, `:serialization-jackson:detektTest`, `DecisionCaptureTest` and the architecture suites
pass. Not run: Qodana, the coverage rules and every suite that needs Docker.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the
threat model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Write the KDoc rule and bring the two classes in line with it</name>
  <files>.planning/codebase/CONVENTIONS.md, .claude/CLAUDE.md, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt, backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt</files>
  <read_first>
    - .planning/codebase/CONVENTIONS.md, the list "KDoc" in the section Comments
    - CommandServiceConfigurationEnhancer.kt, the registration of RecorderGuard and its KDoc
    - JsonRoundTripTest.kt, the three tests that use CourseDraft
  </read_first>
  <action>
1. Change the three files exactly as the section patch_rule below shows.
2. Run `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` from
   the root of the lane, without `--auto`. Its only change to `.claude/CLAUDE.md` is the first line of the new bullet.
   When it changes anything else, stop and report.
3. Commit the four files as one commit, with the message
   `docs(conventions): ask the KDoc of a class why it exists (quick task 261231-sgs)`.
  </action>
  <verify>
    <automated>test "$(git grep -lF 'Say in the KDoc of a class why it exists when its name does not tell' -- . ':!.planning/quick')" = "$(printf '%s\n' .claude/CLAUDE.md .planning/codebase/CONVENTIONS.md)" # the rule stands in its owner and in the generated copy only [HEAD=absent EXPECT==present]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh claude-md claude-md-citations # the generated file equals what the generator writes</automated>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew :serialization-jackson:check :command-service:check --console=plain # needs Docker; DecisionCaptureTest proves that the start still fails without a recorder, JsonRoundTripTest reads and writes CreateCourse</automated>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The rule stands in the conventions and its first line in `.claude/CLAUDE.md`, the KDoc of RecorderGuard says what
  happens without it, CourseDraft is gone, and every command above ends with 0 on the commit.</done>
</task>

<task type="auto">
  <name>Task 2: Allow our own habits in an upstream project where they contradict nothing</name>
  <files>docs/adr/0030-upstream-publication-after-reviews-and-approval.md</files>
  <read_first>
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md, the front matter, the paragraph "In the repository of an upstream project, the rules of that project apply" and More Information
  </read_first>
  <action>
1. Change the ADR exactly as the section patch_adr below shows: the date, the sentence in the paragraph, and the note at
   the end of More Information.
2. Read the paragraph as a whole, then search the skills `upstream-contribution` and `contribute-to-*` for a text that
   forbids what the new sentence allows. Write the result into the SUMMARY. When you find one, stop and report.
3. Commit the file with the message
   `docs(adr): allow our own habits upstream where they contradict nothing (quick task 261231-sgs)`.
4. Run the commands of the section verification below on this commit. Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>awk '/^```diff$/{f=1;next} /^```$/{f=0} f' .planning/quick/261231-sgs-the-kdoc-of-a-class-whose-name-does-not-/261231-sgs-PLAN.md | git apply --reverse --check # every text stands word for word as the two patches give it; fails on the lane before Task 1</automated>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs --console=plain</automated>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh typos vale editorconfig latin-script link-cycles link-anchors</automated>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The paragraph allows such a habit and still puts the rules of the target first, the approval gate is still the only
  thing above them, the note names who said what, and every command above ends with 0 on the commit.</done>
</task>

</tasks>

<patch_rule>

```diff
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -352,6 +352,10 @@ the root level (`backend/command-service/src/componentTest/resources/logback-tes
 - Document every public class, function and property in production and `testFixtures` code with KDoc written in full
   sentences (detekt `UndocumentedPublic*`, `EndOfSentenceFormat`, `OutdatedDocumentation`). Test sources are exempt,
   but every test class still begins with KDoc that states the behaviour it specifies and the requirements it covers.
+- Say in the KDoc of a class why it exists when its name does not tell: what would go wrong or be missing without it.
+  This concerns above all a workaround, a precaution, an adapter, a wrapper and a test fixture, such as `RecorderGuard`
+  and `AppendBarrier`. A simple class, such as `Created` ("The course was created."), needs no such sentence: it would
+  add only empty words.
 - Document a decision model's consistency boundary in its class KDoc: which tags, restricted to which event types, and
   what stays outside (`SubscriptionDecision`, `CourseCreationDecision`, `StudentRegistrationDecision`).
 - Never write a slash-star sequence inside a comment, such as a glob of Markdown files in a path, because Kotlin
--- a/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
+++ b/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
@@ -79,8 +79,8 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper

     /**
      * Registers the converter, the tag resolver, the idempotency tag decorator, metadata provider and interceptor, the
-     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the retry
-     * executor and the retry decorator.
+     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the guard
+     * that requires a decision recorder at start, the retry executor and the retry decorator.
      *
      * @param registry the registry of the Axon configuration being built
      */
@@ -125,9 +125,6 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper
                 config.getComponent(AttemptCounter::class.java),
             )
         }
-        // The decorator above resolves the recorder only when the storage engine is first built, which can be long
-        // after the application started. This guard resolves it at start, so that a missing recorder stops the
-        // application at once instead of at the first command.
         registry.registerComponent(
             ComponentDefinition.ofType(RecorderGuard::class.java)
                 .withBuilder { RecorderGuard() }
@@ -164,7 +161,9 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper
 }

 /**
- * Exists only to carry the start handler that requires a [DecisionRecorder], see [CommandServiceConfigurationEnhancer].
+ * Exists only to carry the start handler that requires a [DecisionRecorder]. Without it an application that has no
+ * recorder would start normally and fail only at its first command, because the decision capture asks for the recorder
+ * when the storage engine is first built.
  */
 internal class RecorderGuard

--- a/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
+++ b/backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
@@ -1,6 +1,7 @@
 // SPDX-License-Identifier: MIT
 package io.github.aanbrn.courses.serialization

+import io.github.aanbrn.courses.contracts.commands.CreateCourse
 import io.github.aanbrn.courses.contracts.commands.RegisterStudent
 import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
 import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
@@ -280,37 +281,39 @@ class JsonRoundTripTest {
     @Test
     fun `a number or a boolean in the place of a name inside a message is not read as the name`() {
         val studentId = TestIds.studentId(1)
+        val courseId = TestIds.courseId(1)

         listOf("5", "true", "{}").forEach { token ->
             shouldThrow<MismatchedInputException> {
                 mapper.readValue("""{"studentId":"$studentId","name":$token}""", RegisterStudent::class.java)
             }
             shouldThrow<MismatchedInputException> {
-                mapper.readValue("""{"name":$token,"capacity":$CAPACITY}""", CourseDraft::class.java)
+                mapper.readValue(
+                    """{"courseId":"$courseId","name":$token,"capacity":$CAPACITY}""",
+                    CreateCourse::class.java,
+                )
             }
         }
     }

     @Test
     fun `a null capacity in a message fails deserialisation`() {
-        shouldThrow<JacksonException> {
-            mapper.readValue("""{"name":"Event Modeling","capacity":null}""", CourseDraft::class.java)
-        }
+        val json = """{"courseId":"${TestIds.courseId(1)}","name":"Event Modeling","capacity":null}"""
+
+        shouldThrow<JacksonException> { mapper.readValue(json, CreateCourse::class.java) }
     }

     @Test
     fun `a course name and a capacity inside a message are validated through their constructors`() {
-        val draft = CourseDraft(CourseName.of("Event Modeling"), Capacity(CAPACITY))
+        val command = CreateCourse(TestIds.courseId(1), CourseName.of("Event Modeling"), Capacity(CAPACITY))

-        val json = mapper.writeValueAsString(draft)
+        val json = mapper.writeValueAsString(command)

-        json shouldBe """{"name":"Event Modeling","capacity":$CAPACITY}"""
-        mapper.readValue(json, CourseDraft::class.java) shouldBe draft
+        json shouldBe """{"courseId":"${command.courseId}","name":"Event Modeling","capacity":$CAPACITY}"""
+        mapper.readValue(json, CreateCourse::class.java) shouldBe command

-        val failure =
-            shouldThrow<JacksonException> {
-                mapper.readValue("""{"name":"Event Modeling","capacity":0}""", CourseDraft::class.java)
-            }
+        val noSeats = """{"courseId":"${command.courseId}","name":"Event Modeling","capacity":0}"""
+        val failure = shouldThrow<JacksonException> { mapper.readValue(noSeats, CreateCourse::class.java) }
         failure.invalidFormat().targetType shouldBe Capacity::class.java
     }

@@ -387,8 +390,6 @@ class JsonRoundTripTest {
     private fun Throwable.invalidFormat(): InvalidFormatException =
         generateSequence(this) { it.cause }.filterIsInstance<InvalidFormatException>().first()

-    private data class CourseDraft(val name: CourseName, val capacity: Capacity)
-
     private companion object {
         const val SUBSCRIBED_JSON = """{"@type":"Subscribed"}"""
         const val CAPACITY = 30
```

</patch_rule>

<patch_adr>

```diff
--- a/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
+++ b/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-31"
 decision-makers:
   [
     "repository author (decisions of 2026-11-25 to 2026-12-12 in the section Publication (UPS-03) of ADR-0013 and its amendments, moved by quick task 261216-ano, 2026-12-16)",
@@ -213,7 +213,8 @@ Why: the reviews of `schananas` and `hatzlj` are requested on AxonIQ/AxonFramewo
 and until 2026-12-28 the skill of the project held nothing about either.

 **In the repository of an upstream project, the rules of that project apply.** The working rules of this repository,
-those of `.claude/CLAUDE.md` on branches and formatting included, stop at its border. Only the approval gate stands
+those of `.claude/CLAUDE.md` on branches and formatting included, stop at its border. A habit of this repository may
+still be used there when it contradicts neither the rules nor the style of the target. Only the approval gate stands
 above the rules of the target, because it is about who approves what is published under the author's name (author
 decision of 2026-12-26).

@@ -372,3 +373,8 @@ reports once a record leaves `open` ([ADR-0013](0013-upstream-records-and-workar
   turned off, and the version check stays. The command is in the upstream-contribution skill.
 - Update of 2026-12-29 (quick task 261229-wde): the author decided on 2026-12-29 that a thought that comes after the
   answer to a maintainer may follow in a further reply. How such a reply reads is in the upstream-contribution skill.
+- Update of 2026-12-31 (quick task 261231-sgs): the author said on 2026-12-31 that some rules of this repository may be
+  used in other projects when they do not contradict the rules there. That the style of the target counts too comes from
+  the agent. The occasion was the comment of the Java test fixture `WithoutBoxMethod` in the patch for
+  AxonIQ/AxonFramework#5387 (UP-0004). It first said only what the class is, and the author asked whether a maintainer
+  would see why it exists at all. The comment was then rewritten to say that the class is a precaution.
```

</patch_adr>

## Steps of the orchestrator

1. Start the executor only after pull request 405 is merged into `main` and `main` into the lane, so that the checks run
   on the content that ships.
2. Show the author the new bullet, the KDoc of `RecorderGuard`, and the sentence and the note of ADR-0030 before the
   merge. The author agreed to the task on 2026-12-31 and has not seen these exact words.

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Conventions, CLAUDE.md and ADR text -> every agent of this repository | Agents follow these texts as instructions |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261231-sgs-01 | Tampering | Another instruction in `.claude/CLAUDE.md` changes unseen when the file is generated | low | mitigate | Step 2 of Task 1 stops when the generator changes more than one line, and the `claude-md` lint step compares the file with the generator |
| T-261231-sgs-02 | Elevation of Privilege | An agent reads the new sentence of ADR-0030 as leave to put our rules above those of the target | low | mitigate | The sentence holds only where neither the rules nor the style of the target speak against it, and it stands in the paragraph that puts the target first |
| T-261231-sgs-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
On the last commit that changes a file outside `.planning/quick`, in this order:

1. `mise x -- ./gradlew architectureTest :koverVerify :checkCoverageTiers --console=plain`, because Kotlin sources and an
   ADR changed.
2. `scripts/qodana.sh` once, because Kotlin sources changed. It needs Docker and analyses the committed HEAD.
3. `git diff --name-only $(git merge-base origin/main HEAD) -- . ':!.planning/quick' ':!.planning/STATE.md'` lists exactly
   the five files of `files_modified`.
4. The whole `mise x -- scripts/lint.sh` after the last commit and before the push, as verify-before-commit says.

Every command ends with 0. Never restart or reconfigure colima or Docker: when a check cannot reach it, stop and report.
</verification>

<success_criteria>
- Whoever writes a class finds in the KDoc conventions when its reason must be said and when nothing is needed.
- No class of the repository breaks the rule on the day it is written.
- Whoever works in an upstream project finds in ADR-0030 that a habit of ours is allowed there, and on which condition.
</success_criteria>

<output>
Create `.planning/quick/261231-sgs-the-kdoc-of-a-class-whose-name-does-not-/261231-sgs-SUMMARY.md` when done.
</output>
