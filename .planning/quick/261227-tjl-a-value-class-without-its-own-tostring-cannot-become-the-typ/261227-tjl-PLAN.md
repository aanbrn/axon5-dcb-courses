---
phase: quick-261227-tjl
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt
  - .planning/todos/completed/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md
files_deleted:
  - .planning/todos/pending/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md
autonomous: true
requirements: [IDEM-04]

must_haves:
  truths:
    - "`:architecture-rules:check` fails when a value class without its own `toString()` is the type of an `@EventTag` property in any source set of the backend, and the report names the file, the line and the property"
    - "The same holds for a nullable type and for an element of a tagged collection, at any depth"
    - "A `toString()` of a companion object, an overload with a parameter and the own text of a wrapped value do not count as the value class's own `toString()`"
    - "A tagged property without a written type is reported, so an inferred type cannot hide a value class"
    - "The rule passes on the current contracts, and it fails when it finds no tagged property at all"
    - "A permanent test plants value classes without their own `toString()` and expects each property that carries one to be reported; another expects value classes with their own `toString()` and an untagged property to be accepted"
    - "The KDoc of the rule names IDEM-04, ADR-0026 and ADR-0007 for the tag contract, and UP-0004 for the resolver"
    - "The todo lies in .planning/todos/completed with its outcome"
  artifacts:
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt"
      provides: "The rule on the text of a tag value, and its planted cases"
      contains: "class EventTagValueArchitectureTest"
    - path: ".planning/todos/completed/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links:
    - from: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt"
      to: "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt"
      via: "the scope of every source set of every backend module, the same as the rule on tag keys"
      pattern: "ArchitectureScopes\\.backend\\(\\)"
    - from: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "the KDoc names the record of the resolver that turns a value into a tag"
      pattern: "UP-0004"
---

<objective>
An event finds its way back to a decision through its tags. The tag of a `CourseId` is the text that its `toString()`
returns, `course_01h...`, and a slice builds its criteria with the same `toString()`. Kotlin also accepts an ID class
without a `toString()` of its own. The compiler then generates one, which returns `XId(raw=...)`. The event and the
criteria still agree on that text, so nothing looks wrong. But once the class or its property is renamed, or criteria
are built from the canonical text, the criteria miss the events already stored, without an error. Today only discipline
prevents this.

Purpose: a new ID class cannot weaken a DCB invariant without a failing build (IDEM-04).

Output: one architecture rule in a test class of its own, with its planted cases, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md
@.claude/skills/verify-before-commit/SKILL.md

Planning built the rule on a scratch copy of 312d6b83:

- `:architecture-rules:check` and `:code-rules:architectureTest` passed with the new class, detekt included.
- With `toString()` removed from `CourseId`, the rule failed and named the `courseId` property of `CourseEvents.kt`.
- With a file planted in the production sources of `:contracts-events`, the first command of Task 1 passed.
- Konsist 1.0.0-beta.1 returns 16 tagged properties for the backend. `KoScope.properties()` includes constructor
  properties, private ones and those of nested classes, and reads the use sites `@field:` and `@get:`.
- Kotlin 2.5.0 rejects an interface that implements `toString()` ("interfaces cannot implement a method of 'Any'"). A
  value class over a value that writes its own text still prints `WrapsOwn(o=own-a)`.
</context>

<planning_decisions>

**The rule gets a class of its own, `EventTagValueArchitectureTest`.** Two existing classes are near.
`MessageArchitectureTest` holds the rule on tag keys, but its purpose is that a message names itself.
`EventsPackageArchitectureTest` says which types an event may hold, so that a stored event stays readable. The text of a
tag value is a third reason to change, with planted cases of its own (ADR-0029, questions 1 and 4).

**The rule compares names in the written type.** It collects the names of the value classes without their own
`toString()` and reports a tagged property whose written type names one of them. That covers `XId`, `XId?`, `List<XId>`
and `Set<List<XId?>>?` with one line and no special case per collection. `EventsPackageArchitectureTest` reads types in
the same way. Resolving each type through Konsist would need a walk over type arguments, and a type it cannot resolve
would pass silently.

**The scope is every source set of the backend**, as in the rule on tag keys, so an event of a test obeys it too. No
test declares a value class today.

**What the resolver does with each type, and what the rule does**

| Type of the tagged property | `KotlinTagResolver` today | The rule |
|---|---|---|
| `XId` | one tag with `toString()` | reports `XId` when it has no own text |
| `XId?` | no tag for null, otherwise the same | the same |
| `List<XId>`, `Set<XId>`, nested | one tag for the whole collection, its text `[a, b]` (probed) | the same, because the text of each element is in it, and the resolver prepared upstream (UP-0004) tags each element |
| `Map<K, V>` | one tag with the text of the map | an event cannot hold one (D-20); in a test event the names are found like any other |

**What stays out, and why**

- An alias (`typealias`, `import ... as`), an interface, a type parameter and `Any` as the property type:
  `EventsPackageArchitectureTest` rejects them in an event (D-20), so no contract can hold one.
- A regular or data class as the property type: the end state speaks of value classes, and no event tags one.
- An annotation written on the accessor (`val x: XId @EventTag(...) get() = ...`): `KoGetterDeclaration` of Konsist has
  no annotations, the two existing `@EventTag` rules do not see it either, and no source writes it.
- What an own `toString()` returns: `TypedIdTest` and `KotlinTagResolverTest` test the text of the IDs.
- A value class that delegates to an interface which declares `toString()` prints the text of its delegate. It is
  reported all the same, because the todo asks for a declaration of its own. No value class delegates.
- A namesake: the rule compares simple names, so a tagged type that shares its name with a value class without its own
  `toString()` is reported too. That is a false report that everyone sees, never a silent pass. The names of the six
  value classes of the backend are unique today.
- An explicit container, `@EventTags(value = [EventTag(...), EventTag(...)])`: Axon Framework 5.4.3 has it, Kotlin
  compiles it and `getAnnotationsByType`, with which `KotlinTagResolver` reads a field, unwraps it (probed). The rule
  does not read it, nor do the two existing `@EventTag` rules, and no source uses it. Two tags on one property are
  written as two `@EventTag`, which the rule reads.

**The questions of ADR-0029 about the whole artifact `EventTagValueArchitectureTest.kt`**

| 1 purpose | 2 one owner | 3 direction | 4 name |
|---|---|---|---|
| yes: the text of a tag value | yes: IDEM-04 and the ADRs own the contract, the KDoc cites them; the permitted types stay in `EventsPackageArchitectureTest` | yes: to the scopes of `:code-rules` and to the owners | yes |

**GSD detectors of plan:pre.** API coverage: ran on the task text and on this plan, `detected: false`. Assumption delta:
the phase query answered `skipped: true, phase_unresolved`, because a quick task has no roadmap phase. Its detector, run
on the same two texts, answered `detected: true` for words in plain prose, such as "another" in "another task edits them
now". The decision below records that. Schema gate: no path of the plan matches an ORM pattern. Security: the
threat model below, ASVS level 1, blocking on high.

<assumption_delta_decision>
Noun: the tag of an event, a key and the text of one value. Decision: `no-change`. The rule guards the text that a tag
has today. It adds no second kind of tag, identity or resolver, and it makes nothing optional or configurable.
</assumption_delta_decision>

**Untouched files.** The rule needs no build script: `backend/architecture-rules/build.gradle.kts` already gives the
suite Konsist, `:code-rules` and Kotest. No ADR, no map document, not `docs/tooling.md`, `RuleTagArchitectureTest.kt` or
`.claude/CLAUDE.md` changes. If the work turns out to need one of them, stop and report it. No path of this plan is
governed.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Fail the build on a tag whose value class has no text of its own</name>
  <files>backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt</files>
  <precondition>Docker runs, because the coverage rules read the suites of every module, those on a real Axon Server included.</precondition>
  <read_first>
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt, `probeFunctions` and its two probes, for the way a suite plants a source in a `@TempDir` (read only)
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventsPackageArchitectureTest.kt, for the KDoc, the clues and the reading of type text
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt, for what becomes a tag
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt
  </read_first>
  <behavior>
    - The backend sources: at least one tagged property is found, and none is reported.
    - A planted event is reported for each tagged property whose type is, in turn: a value class without `toString()`; the same class as nullable; as the element of a `List`; as the nullable element of a `List` inside a nullable `Set`; a value class that wraps another one with its own `toString()`; a value class whose only `toString` functions are an overload with a parameter and the one of its companion object. It is also reported for a property tagged with `@get:EventTag`, and for one of these without a written type. The expected list of names is exact.
    - A planted event is not reported for a tagged value class with its own `toString()`, directly and as the element of a `List`, for a tagged `String`, and for an untagged property of a value class without one.
  </behavior>
  <action>
1. Create `EventTagValueArchitectureTest` in the package `io.github.aanbrn.courses.architecture` with three tests, one
   per line of the behavior block, block-bodied and with prose names. Suggested names: "every value class in the type
   of a tagged property declares its own toString", "a value class with only the text of the compiler is reported" and
   "a value class with its own toString and an untagged property are accepted".
2. Give the class two private readers over a `KoScope`, and let the backend test and both planted tests call the same
   ones, so the planted cases prove the rule that guards the backend:
   - the tagged properties: `scope.properties()` whose annotations hold `EventTag`;
   - the violations: first the names of the value classes of the scope (`hasValueModifier`) without their own
     `toString()`; then the tagged properties whose `type` is null, or whose type text holds one of those names as a
     whole name.
   A value class has its own `toString()` when `functions(includeNested = false, includeLocal = false)` holds a function
   of that name with the override modifier and without parameters. Without `includeNested = false` the one of a
   companion object would count.
3. In the backend test read `ArchitectureScopes.backend()`. First assert that the tagged properties are not empty, with
   a clue that the scope or the annotation lookup is wrong otherwise. Then assert that the violations are empty, each
   shown as the `location` and the `text` of the property, with a clue that says what to do: write the type of the
   tagged property, and a `toString()` in every value class it names (UP-0004).
4. In the planted tests write one `Probe.kt` to a `@TempDir` and read it with `Konsist.scopeFromExternalDirectory`, as
   the neighbours do. Assert the names of the reported properties. In the accepting test assert the names of the tagged
   properties too, so it cannot pass on an empty scope. Write no string template in the planted source, because detekt
   rejects an escaped dollar sign there; `raw.toString()` is enough.
5. In the KDoc of the class say, in this order:
   - the rule: every value class in the type of an `@EventTag` property declares its own `toString()`;
   - its owners, cited without retelling what they decide: IDEM-04 and ADR-0007 for the text of an ID, ADR-0026 for the
     slices whose criteria read the tag, UP-0004 for the resolver that writes it;
   - the failure, in one sentence that is true of today's slices: the event and the criteria agree on the generated
     text, such as `XId(raw=0190...)`, only until the class or its property is renamed or criteria are built from the
     canonical text, and then the criteria miss the events already stored, without an error;
   - why only a `toString()` in the body of the value class counts: an interface cannot implement one, and the generated
     text names the class even when the wrapped value has a text of its own;
   - how the type is read: by the names in the written type, so nullable types and collection elements at any depth are
     seen, and an inferred type is reported. Which other types an event may hold is the rule of
     `EventsPackageArchitectureTest`; link it and do not repeat its list.
   Do not write that the elements of a collection get tags of their own: `KotlinTagResolver` makes one tag of the whole
   collection. Do not start a comment line with the marker word of a workaround: this class is none.
6. Run `mise x -- ./gradlew spotlessApply --console=plain`, stage the file by name and run every command of the verify
   block on exactly that content, one Gradle build at a time, with a tool timeout of 1800000 ms. The first command
   plants a file in the production sources of `:contracts-events`, expects the rule to name it and removes it again;
   look at `git status` after it. Fix a finding at its cause, as section 5 of `verify-before-commit` says, with no
   suppression and no baseline.
7. Commit the file with the subject `test(architecture-rules): guard the text of value classes in event tags`. Do not
   run Qodana: the orchestrator runs it once on the merged branch.
  </action>
  <verify>
    <automated>bash -c 'f=backend/contracts/events/src/main/kotlin/PlantedTag.kt; trap "rm -f $f" EXIT; printf "%s\n" "import org.axonframework.eventsourcing.annotation.EventTag" "@JvmInline value class PlantedId(val raw: String)" "class PlantedEvent(@EventTag(key = \"planted\") val planted: PlantedId?)" >"$f"; ! mise x -- ./gradlew :architecture-rules:architectureTest --tests "*EventTagValueArchitectureTest" --console=plain >/dev/null 2>&1 && grep -q "PlantedTag.kt:3:" backend/architecture-rules/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.EventTagValueArchitectureTest.xml'</automated>
    <fails_when>non-zero exit: Gradle passed although the file is planted, or the test report is missing or does not hold "PlantedTag.kt:3:"</fails_when>
    [VALIDATED: bash -n exit 0, over the line and over the script inside bash -c]
    <!-- fails at 312d6b83, where the class and its report do not exist. Planning ran it on the scratch copy with ./gradlew directly instead of through mise: exit 0 with the rule in place -->
    <automated>mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
    <!-- the three tests of the new class, both architecture suites, detekt and the coverage rules, on the tree without the planted file. Planning ran the first two Gradle tasks on the scratch copy, but neither the coverage rules nor spotlessCheck -->
  </verify>
  <done>One commit holds the new class. Its three tests pass, a value class without its own `toString()` planted in the production sources of the events fails the suite with its file and line, no planted file is left, and both commands of the verify block passed on the committed content.</done>
</task>

<task type="auto">
  <name>Task 2: Close the todo and name the passages that the rule makes incomplete</name>
  <files>.planning/todos/pending/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md, .planning/todos/completed/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md</files>
  <read_first>
    - .planning/todos/completed/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md, for the form of a closed todo
  </read_first>
  <action>
1. `git mv` the todo from `.planning/todos/pending/` to `.planning/todos/completed/`. Add `completed:` with the date of
   the day and `status: completed` at the end of its front matter, and leave Problem and Solution as they are. Add a
   section `## Outcome` that starts "Closed in quick task 261227-tjl on" with the date, and says in a few bullets: the
   rule is `EventTagValueArchitectureTest` of `:architecture-rules`; which properties it reports; that its planted cases
   stay in the class; that it passes on the current contracts and failed on a value class planted in the events module;
   and one correction to the Problem section: the criteria of today's slices call the same `toString()`, so the default
   text would match until the class or its property is renamed, or until criteria are built from the canonical text.
2. Leave `.planning/STATE.md`, which lists the todo as pending, to the orchestrator.
3. In the SUMMARY list these passages for the orchestrator, because another task edits their files now. Check each one
   with `grep` first and give its current line:
   - `.planning/codebase/ARCHITECTURE.md`, the bullet "Architecture rules fail the build", which lists every suite of
     `:architecture-rules`: the new class is missing. `.claude/CLAUDE.md` repeats the bullet and is regenerated from it;
   - `.planning/codebase/CONVENTIONS.md`, the bullet on declaring entity IDs, which asks for the canonical `toString()`,
     and the bullet on `@EventTag` keys: neither names the check;
   - ADR-0007, section Confirmation, which lists the guards of the tag text;
   - for completeness, two places that stay right: ADR-0009 lists the rules that the module got on its split, and
     `docs/tooling.md` names some rules of the module as examples.
4. In the SUMMARY report one finding outside this item: `KotlinTagResolver` gives a tagged collection one tag with the
   text of the whole list, while the resolver of Axon tags each element, and D-20 permits `List<CourseId>` in an event.
   Criteria for one course would not find such an event. No event tags a collection today. The orchestrator decides with
   the author whether it becomes a todo; change nothing for it here.
5. Stage both paths by name, run the commands of the verify block and commit with the subject
   `docs(todos): close the todo on the text of tagged value classes`.
  </action>
  <verify>
    <automated>t=2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md; test ! -e ".planning/todos/pending/$t" && grep -q '^status: completed$' ".planning/todos/completed/$t" && grep -q '^## Outcome$' ".planning/todos/completed/$t"</automated>
    <fails_when>non-zero exit: the todo is still pending, is not marked completed or has no Outcome section</fails_when>
    [VALIDATED: bash -n exit 0]
    <!-- fails at 312d6b83: the todo is pending -->
    <automated>mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles link-anchors</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>One commit moves the todo to `completed/` with its outcome, the SUMMARY names the incomplete passages with their lines and the finding on collections, and every command of the verify block passed on the committed content.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| source files to the architecture suite | the rule reads the Kotlin sources of the repository as text; no input from outside the repository is involved |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-tjl-01 | Tampering | the rule, passing without having read anything | medium | mitigate | The backend test fails when it finds no tagged property, the planted cases run the same readers as the rule, and a file planted in the production sources of the events must fail the suite |
| T-tjl-02 | Tampering | a planted file that stays in the tree | low | mitigate | The command removes the file in an exit trap, each commit stages its paths by name, and the full check that follows fails on a planted event |
| T-tjl-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every command of the verify blocks passes on exactly the content that is committed.
- `git status --porcelain` is empty after the last commit except for the planning files of the batch.
- The orchestrator runs `scripts/qodana.sh` once on the merged branch and `mise x -- scripts/lint.sh` before the push.
</verification>

<success_criteria>
- A value class without its own `toString()` in the type of an `@EventTag` property fails the build, directly, as
  nullable and as an element of a collection.
- The rule stands once, in a class named after it, with permanent planted cases for both outcomes.
- No contract, resolver, dependency, suppression, ADR or map document changes.
- The todo is closed, and the SUMMARY names what the documents do not say yet.
</success_criteria>

<output>
Create
`.planning/quick/261227-tjl-a-value-class-without-its-own-tostring-cannot-become-the-typ/261227-tjl-SUMMARY.md` when
done, with the Verification list of the `verify-before-commit` skill, the passages of Task 2 step 3 and the finding of
Task 2 step 4.
</output>
