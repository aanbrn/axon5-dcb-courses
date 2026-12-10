# Review of a patch to AxonIQ/AxonFramework#5387

You review a local patch to the open pull request AxonIQ/AxonFramework#5387 ("Kotlin tag resolver for value class
properties", resolving issue #5328). Your working directory is a worktree of the upstream clone with the pull request
branch `enhancement/5328/kotlin-tag-resolver` checked out at the patched head.

- `BASE` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the merge base with upstream `main` (upstream `main` has not
  changed any file of the pull request or the core files it relies on since).
- `PUB` = `96d45932073b1af27d1d5b7207a0b668d72dbc24`, the published head of the pull request.
- The patch is the six local commits `PUB..HEAD` below, not yet pushed. They fix six findings of an independent review
  of the pull request that the author approved (section "Approved findings"). Inspect them with
  `git log PUB..HEAD`, `git diff PUB HEAD`, `git show <commit>` and `git show PUB:<path>` or `git show BASE:<path>`
  (core's `AnnotationBasedTagResolver` and `ReflectionUtils` are unchanged between `BASE` and `HEAD`).

## What to check

1. Each fix is correct and complete for its finding and the author's notes, and does no more than the finding asks.
2. Each new or changed test would fail without its fix (reason from the code: which assertion breaks on the resolver of
   `PUB`), and no former test case is lost without a replacement (the removed key test is mapped below).
3. No regression: payloads the resolver of `PUB` handled keep their tags, keys and exceptions unless a finding changes
   them on purpose; the companion object lookup, the signature match of methods, the boxing of function results and the
   key of a mangled function are right for inherited members, overloads, `@JvmStatic`, `@JvmField`, `const val`,
   nullable value classes, generic value classes and Java payloads.
4. KDoc, the reference guide page and the exception message are accurate against the code, and follow the upstream
   conventions of the module (Kotlin style, KDoc tags in fragment style, `@Nested` test grouping, 120 columns).
5. Every statement of the pull request body below that the patch makes untrue (it will be edited before the push).
6. Commit messages: accurate, the upstream subject prefix `[#5328]`, bodies wrapped at 72 columns.
7. Anything else a maintainer or CodeRabbit would comment on.

## Notes for this run

Your sandbox has no network and cannot write, so the pull request body is inlined below and no build can run; reason
from the code and mark a finding that only a build would decide as unverified. The local gates already ran on the head:
`verify` of the five Maven modules on JDK 21 (8147 tests, 0 failures, 0 Checkstyle violations), the test class on JDK
25 (37 tests), each new commit building alone, the IntelliJ formatter, Qodana with the committed inspection profile (no
new kind, none in main code) and JaCoCo (every line of the resolver covered, one branch missed: `hasSignatureOf` with a
same-named method of other parameter types).

Verify every claim against the code and cite path:line.

Rate each finding HIGH (major), MEDIUM (minor) or LOW (nit).

Write the review in English: it is stored as a file of a repository.

Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets.

## Output

A list of findings, each with its rating, the evidence (path:line and quoted code) and a proposed change, then a
one-line verdict on whether anything in the patch blocks the push.

## Author decision on the findings

> fix-selected: F-03, F-05, F-06, F-10, F-11, F-12
> 
> Details of the selection (the orchestrator's recommendation, accepted by the author):
> - F-05 is fixed with option (b), not (a): support companion object members instead of rejecting them. For a tagged field of a Kotlin class that is not a declared member property, also look it up among `companionObject?.declaredMemberProperties` (`javaField == member`), so a companion property of a value class type is boxed and keyed like any property; for a tagged method that is not a declared member function or property getter, also look it up among the companion object's functions and properties (a `@JvmStatic` function or property getter); only a member that is still unmatched is rejected as before. Payloads without a value class member then resolve exactly as with core again. Docs, KDoc and the rejection test change accordingly.
> - F-06: tagged functions returning a value class are boxed and keyed like properties.
> - F-10: drop the key test (`ResolverTest.kt:150-161`) and the class KDoc of the test (`:47-53`).
> - F-11 includes the wording of F-08 ("a supported payload type is inspected once").
> - F-03 and F-12 as in FINDINGS.md.
> All other rows stay as they are.

## Approved findings

Rows of the findings table of the independent review, then the section of each approved finding.

Paths are relative to the upstream clone and refer to `PUB` = `96d45932073b1af27d1d5b7207a0b668d72dbc24` unless marked
`BASE` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`. Short names: `Resolver.kt` is
`extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt`, `ResolverTest.kt` is
`extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt`, `Core.java` is
`eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java` at `BASE`,
and `guide.adoc` is `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc`.

| ID | Finding | Sources | Severity (fresh / Codex / triage) | Verified | Proposed change | Size effect | Behaviour or API | Body change | Adaptation | Recommendation |
|----|---------|---------|-----------------------------------|----------|-----------------|-------------|------------------|-------------|------------|----------------|
| F-03 | Read failures on the Kotlin path lose core's cause chain (`IllegalStateException("Unable to access ...")`, then `InvocationTargetException`, then the user exception) | R-04, C-03 | minor / MEDIUM / nit | confirmed by probe | read through `ReflectionUtils.getMemberValue` and `getMemberValueType` (drop the `read` closure and the two `of` overloads), keep an unwrap only for the failure of `box-impl` | main about -3 to -6, test +3 (one assertion on the immediate cause) | the cause chain equals core's; no API change | none | yes (reading code) | fix: cheap, shortens the code and makes stack traces read the same in both resolvers |
| F-05 | A tagged member that is neither a property nor a function (companion object property, `@JvmStatic` method) is rejected even in a payload with no value class property, which core tags; with event tag tracing enabled the rejection also surfaces when a stored event is handled | R-02, C-08 | minor / MEDIUM / minor | confirmed by probe | (a) keep the rejection and document the tracing path; (b) also look up `companionObject.declaredMemberProperties` for a field and treat unmatched methods as functions | (b) main about 0 to +5, test -14 +1 row, KDoc and guide -2 sentences | (b) companion value class properties get tagged with the value class text; no API change | (b) the "rejected with" bullet shrinks | no | keep (a): the rejection is the documented contract, and it is what stops a companion property of a value class type from silently getting the very bug this resolver fixes (core would tag its raw value); add the tracing path to the guide sentence (part of F-11) |
| F-06 | A tagged function that returns a value class gets the mangled key and the raw value, as with core; the pull request fixes properties only | R-01 | minor / - / minor | confirmed by probe and by the pinned test row | look the function up as a `KCallable` (the lookup `declaredMemberFunctions.any { it.javaMethod == member }` already exists) and box through `box-impl` like a property; key a mangled name by the Kotlin name | main +2, KDoc and guide -1 sentence each, test: the `TaggedFunction` row moves to the value class table (0), +1 keyless row | functions returning a value class are tagged with the value class text and a keyless one by its Kotlin name; no API change | the bullet "tagged functions and `@delegate:` tags included" loses "functions"; test count 36 to 37 | yes (`TaggedMember.of` region) | fix: closes a silent wrong output of the same bug class for little code, and removes a documented limitation |
| F-10 | The tests could be shorter: the key test (`ResolverTest.kt:150-161`) repeats exact keys of the value class table, and the class KDoc (`:47-53`) repeats the production KDoc | R-06, C-09 | nit / LOW / nit | confirmed; about 19 lines, no case lost beyond the explicit statement that core's keys are mangled (`isNotEqualTo` at `:147` still proves a difference) | drop the key test and the class KDoc; optionally nest the Java fixtures | -19 test lines, -1 test | none | test count 36 to 35 | unclear | keep: about 2 percent of the change, and the larger cut is F-07 (a); the author may take these two cuts as an optional extra |
| F-11 | Texts: the guide says the resolver "uses the property name as the default key" (only a mangled getter changes its key), the migration block omits that a rejected or failing payload also fails when a stored event is handled with tag tracing, and the section is denser than a reference page needs (a 13-line block, the standard library sentence twice) | R-07, C-07, C-08, C-09 | nit / MEDIUM / minor | confirmed (`guide.adoc:59`, `:62-67`, `:89`; `TracingEventTagsHandlerEnhancerDefinition.java:103-127` at `BASE` resolves tags before the handler runs) | state the key change as "a mangled getter is keyed by the property name"; add "when appending, and when handling with tag tracing" to the rejection sentence; drop the standard library sentence in the first paragraph and shorten the exception routing | docs and KDoc about -6 lines net | none | none | no | fix: wording only, no behaviour |
| F-12 | Upstream conventions: the test class has no `@Nested` grouping (the upstream `CLAUDE.md` test guidelines ask for it) and `KotlinTagResolutionException.kt:26-27` writes `@param message The message ...` in sentence style | R-08, C-10 | nit / LOW / nit | confirmed (`ResolverTest.kt` is flat; `KotlinTagResolutionException.kt:26-27`) | group into `@Nested inner class`es (wiring, parity, value classes, failures); KDoc fragments | test about 0 lines (indentation), KDoc 2 lines | none | none | no | fix: a maintainer comment that is certain to come, and it costs no behaviour |

### F-03 Cause chain of a read failure

- `Resolver.kt:149-151`: `val cause = (e as? InvocationTargetException)?.targetException ?: e` and
  `throw KotlinTagResolutionException("Failed to resolve tag from $kind: ${member.name}", cause)`. Core reads through
  `ReflectionUtils.getMemberValue` (`common/.../ReflectionUtils.java:428-457`), which wraps in
  `IllegalStateException("Unable to access method for invocation.")`.
- Probe, the same throwing getter in a payload with a value class property: `kotlin: KotlinTagResolutionException:
  Failed to resolve tag from method: getFailing <- java.lang.IllegalStateException: not available`, `core:
  AnnotationBasedTagResolver$TagResolutionException: Failed to resolve tag from method: getFailing <-
  java.lang.IllegalStateException: Unable to access method for invocation. <- java.lang.reflect.InvocationTargetException
  <- java.lang.IllegalStateException: not available`. Without the value class property the Kotlin resolver hands the
  payload to core and the output equals core's.
- The messages are equal, so the difference is in the chain and the type (F-04).

### F-05 Unsupported members on payloads without a value class property

- `Resolver.kt:203-211` throws for a tagged member of a Kotlin class that is not a declared property or function,
  during discovery and before `differsFromDefault` is known (`:118`).
- Probes, payloads with no value class property: `class CompanionPlain(@field:EventTag val name: String) { companion
  object { @JvmField @EventTag(key = "kind") val KIND = "k" } }`: `kotlin: THROWS KotlinTagResolutionException: ...the
  tagged member KIND of ...CompanionPlain is not one of them`, `core: [Tag[key=kind, value=k], Tag[key=name, value=n]]`.
  The same with `@JvmStatic @EventTag fun kind()` in the companion.
- Consequence for rollout (Codex C-08): `TracingEventTagsHandlerEnhancerDefinition.java:103-127` (at `BASE`) calls
  `tagResolver.resolve` for event handlers before they run when a span, event tag enrichment, a resolver and a
  converter exist, with no catch, so the rejection can surface when a stored event is handled. The guide sentence at
  `guide.adoc:66` does not name that path.
- Why keep: for a companion property of a value class type, treating the member as plain would tag its raw value, which
  is the bug of #5328, silently. The fail-loud contract was the author's decision of 2026-12-08 (UP-0004).

### F-06 Tagged functions that return a value class

- `Resolver.kt:194-213` returns `null` for a function, so `TaggedMember.of` neither boxes nor renames
  (`:166-168`). The test pins it: `ResolverTest.kt:253-256` (`TaggedFunction`) and `:428-432` expect
  `Tag.of("course", courseId().uuid.toString())`; the KDoc (`Resolver.kt:50-52`), the guide (`guide.adoc:64`) and the
  body ("tagged functions ... included") state it.
- Probe, `class FunctionNoKey(private val id: CourseId) { @EventTag fun course(): CourseId = id }`: both resolvers
  give `[Tag[key=course-27f304c, value=0190a3c4-5b6e-7f80-9a1b-2c3d4e5f6a7b]]`: a mangled key and the raw `UUID`, the
  symptom of #5328.
- The lookup of the Kotlin function exists already at `Resolver.kt:204` (`declaredMemberFunctions.any { it.javaMethod ==
  member }`); `of` reads only `name` and `returnType.classifier` from the property, both on `KCallable`.

### F-10 Test reductions

- `ResolverTest.kt:150-161` asserts `onGetterWithoutKey`, `seats` and `comment` keys that the value class table
  asserts exactly (`:537-545`, `:562-567`); its extra is that core's keys are mangled, which `isNotEqualTo` at `:147`
  proves for the same payloads. The class KDoc at `:47-53` repeats the production KDoc.
- Kept on purpose: the configurer test (`:59-73`) is the tracer of the issue's claim (criteria from the value class
  select the event), the default configuration test (`:75-90`) pins the promise "never registered automatically", and
  the `axon-messaging` test jar (`pom.xml:53-59`) follows the upstream `CLAUDE.md` rule to build sample events with
  `EventTestUtils`.
- Nesting the two Java fixtures into one file would save about 15 lines of header at the cost of the file layout of the
  existing fixtures.

### F-11 Texts

- `guide.adoc:59`: "uses the property name as the default key". `Resolver.kt:176` substitutes the property name only
  when the JVM name contains `-`; an unmangled getter keeps core's rule, and a no-key `Map` uses its entry keys.
- `guide.adoc:63` and `:89` both name `UInt` and `Duration`; `:55-67` is one 13-line block that mixes the problem, the
  rule, the support matrix and the exception routing.
- `guide.adoc:65-67` and `:85-102`: no sentence names the handling path of F-05.

### F-12 Conventions

- The upstream `CLAUDE.md` test guidelines ask for JUnit 5 `@Nested` classes to group tests; `ResolverTest.kt` has
  none (the Kotlin module's own `KotlinReflectNullabilityResolverTest` uses `@Nested inner class`). KDoc tag
  descriptions are fragments (`@param message the message ...`); `KotlinTagResolutionException.kt:26-27` has a
  sentence.
- Commit subjects follow `[#5328] Subject` and give a rationale in the body (both reviews).


## Mapping of the removed key test (F-10)


F-10 removed the test `a value class getter without a key is keyed by the property name instead of its mangled JVM
name`. Each of its assertions maps to a remaining row:

| Former assertion | Where it is asserted now |
|------------------|--------------------------|
| `AllPlacements`: the Kotlin resolver keys `onGetterWithoutKey` | value class table, row `every placement of the annotation`: exact `Tag.of("onGetterWithoutKey", course)` |
| `AllPlacements`: core keys `onGetterWithoutKey-<hash>` | same row: `assertThat(resolved.defaultTags).isNotEqualTo(resolved.tags)` proves core differs; the exact mangled key is no longer asserted |
| `NullableGetters`: keys `seats` and `comment` | value class table, row `nullable value class getters`: exact `Tag.of("seats", "seats_3")`, `Tag.of("comment", "comment_c")` |
| `NullableGetters`: core keys contain `-` | same row: `isNotEqualTo` proves core differs; the mangled form is no longer asserted |

The F-06 row `functions returning a value class, keyed as if their name were not mangled` adds an exact keyless key
(`mainCourse`). Test count of the class: 36 at `PUB`; 38 after F-05 (two companion rows; the enum entry test replaces
the companion rejection test); 38 after F-06 (the function row moves from one table to the other); 37 after F-10.


## Pull request body (live, at PUB)

````` markdown
Resolves #5328

Kotlin applications often tag events with value class identifiers, such as `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` of `course-<uuid>`. `AnnotationBasedTagResolver` reads the JVM member, which holds the underlying `UUID`, so the event is tagged `course=<uuid>`, and criteria built from the identifier, `Tag.of("course", courseId.toString())`, silently select nothing.

As suggested in #5328, this pull request adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension and changes nothing in core:

- A value class property is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name.
- Every other supported member is tagged as by `AnnotationBasedTagResolver`, tagged functions and `@delegate:` tags included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map` values. A payload type without a value class property is resolved by core as a whole.
- It supports tags on the properties and functions that a payload class and its supertypes declare. Any other tagged member of a Kotlin class, such as a property of a companion object, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself. `TagResolutionException` cannot be used, because its constructors are private.
- Tagged members are found as core finds them, bridge methods aside, and mapped to Kotlin properties through kotlin-reflect once per payload type. Per event, they are read through Java reflection, and a value is boxed through the `box-impl` method of its value class.
- It is never registered automatically, because tags are stored with the events. The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.

This replaces the draft #5374, which changed `AnnotationBasedTagResolver` itself.

**Alternatives in core.** A small `protected` hook in `AnnotationBasedTagResolver`, asking how the value of a tagged member is read and what its default key is, would let the Kotlin resolver override only that hook instead of repeating the discovery of tagged members, the key defaults and the expansion, so the two resolvers could not drift apart. Independently, a non-private constructor of `TagResolutionException` would let the Kotlin resolver throw it, making `KotlinTagResolutionException` unnecessary. I kept this pull request to the Kotlin module, as suggested in #5328, and can switch to either if you prefer.

Verification:

- `AnnotationBasedKotlinTagResolverTest` (36 tests, mostly table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class properties, the value class cases, the rejected member, the failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
- The Kotlin module gets the `axon-messaging` test jar, in test scope, for `EventTestUtils` and `UnitOfWorkTestUtils`.
- `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on JDK 21, and the new test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._


<!-- This is an auto-generated comment: release notes by coderabbit.ai -->
<!-- coderabbit-ai-generated:v1 -->

## Summary by CodeRabbit

* **New Features**
  * Added Kotlin event-tag resolution for value-class properties, using the value class’s string representation and Kotlin property names.
  * Added examples showing how to register the resolver, select events by value-class tags, and match old and new tag formats during migration.
* **Documentation**
  * Explained supported Kotlin members, resolver registration, and how changing resolvers affects tags on newly stored events and event criteria. Also clarified how Kotlin value-class tags differ from default tag resolution.
<!-- end of auto-generated comment: release notes by coderabbit.ai -->


`````

## Commits PUB..HEAD

````` text
commit 53f80627afca8ccf15df3ca6e5302af2050e3426
[#5328] Group the tag resolver tests and use fragment tag descriptions

The test guidelines of the project ask for JUnit @Nested classes that
group connected test cases, and for KDoc and Javadoc tags in fragment
style. The resolver test was one flat class, and the exception and the
resolver used sentence style in three tag descriptions.

Group the tests into registration, parity with
AnnotationBasedTagResolver, value classes and failures. The groups with
parameterized tests use the per-class test instance lifecycle, so that
their argument factories sit next to the tests as regular functions.
The tag descriptions become fragments. No test changes its assertions.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

commit 81976c24f6a157a474dca726f401ca7441538899
[#5328] Tighten the documentation of the Kotlin tag resolver

The reference guide said that the resolver uses the property name as
the default key, while only a mangled getter changes its key. It named
the value classes of the standard library twice, ran the rule, the
supported members and the routing of failures into one block, and did
not say that a rejected or failing payload also fails when an event
handler handles a stored event while event tags are added to tracing
spans, because the resolver runs there too. The class documentation
said that tagged members are inspected once, which holds for a
supported payload type only.

State the key change for a mangled getter, split the section into the
rule and the supported members with their failures, name the handling
path, drop the repeated sentence, and say that a supported payload type
is inspected once.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

commit 3a4aa5bf867a5beed03a12e2508c407aaf4e1bc6
[#5328] Drop the test that repeats the value class keys

The test of the keys of value class getters tagged without a key
asserted keys that the value class table asserts exactly, with the tag
values, and that the table proves different from the keys of
AnnotationBasedTagResolver. The class documentation of the test
repeated the documentation of the resolver.

Remove the test and keep the one-line class documentation that names
the class under test. No case is lost: every key it asserted is a row of
the value class table.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

commit f55da6da0ee21679c36d9bf74dafada5cf7ecd69
[#5328] Box tagged functions that return a value class

A tagged function that returns a value class has a mangled JVM name and
returns the underlying value, like the getter of a value class property.
The resolver boxed and renamed properties only, so such a function was
still tagged with the toString() of the underlying value and, without a
key, keyed by its mangled name, the same symptom as reported in #5328.

Treat a tagged function like a property: look it up as a Kotlin
callable, box its value through box-impl, and key a mangled function
tagged without a key as if its name were not mangled. The function row
moves from the parity table to the value class table and gains a
function without a key; both fail without the change.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

commit c1006e039338bcf39b71dc9d1a6f2192b626074f
[#5328] Support tags on companion object members

The resolver rejected every tagged member of a Kotlin class that was not
a property or function the class declares, so a payload with a tagged
companion object member, such as a @JvmField, a const val or a
@JvmStatic function, failed to resolve, even without any value class
property, while AnnotationBasedTagResolver tags it.

Look a member up in the companion object as well: a backing field by the
field of the companion property, a @JvmStatic method by its JVM name and
parameters, because the static method in the payload class is not the
method of the companion object. A companion property of a value class
type is then boxed and keyed like any other property, and a payload
without value class members resolves as with AnnotationBasedTagResolver
again. A member that is still unmatched, such as an enum entry, is
rejected as before. The tests of companion members fail without the
change.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

commit f3550b4b629f81563b9584a7f600c5d8081eb04c
[#5328] Read tagged members through ReflectionUtils

The resolver read a tagged field or getter of the payloads it resolves
itself through closures of its own and unwrapped an
InvocationTargetException, so a failing getter gave a
KotlinTagResolutionException caused directly by the getter's exception.
AnnotationBasedTagResolver reads through ReflectionUtils.getMemberValue,
whose IllegalStateException wraps the InvocationTargetException, so the
same getter failed with a different cause chain depending on the
resolver that handled the payload.

Read the member value and its JVM type through
ReflectionUtils.getMemberValue and getMemberValueType, which removes the
read closures and the two factory overloads. The cause chain of a read
failure now equals the one of AnnotationBasedTagResolver. The failure
test asserts the immediate cause and fails without the change.

Refers to #5328.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

`````

## Diff PUB..HEAD

````` diff
diff --git a/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc b/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc
index 54fa8d8ff3..7e5a5aeb91 100644
--- a/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc
+++ b/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc
@@ -56,15 +56,15 @@ A Kotlin `value class` property is usually stored on the JVM as the underlying v
 The default `AnnotationBasedTagResolver` reads that JVM value, so it tags the property with the `toString()` of the underlying value, not with the `toString()` of the value class.
 A getter annotated through `@get:EventTag` without a key also gets a key derived from its mangled JVM name, such as `courseId-<hash>`.
 
-`AnnotationBasedKotlinTagResolver` tags such a property with the `toString()` of the value class, and uses the property name as the default key.
-A value class that is an `Iterable` or a `Map` is expanded into its items, as `AnnotationBasedTagResolver` expands any such value.
-All other supported members, and supported payloads without value class properties, get the same tags as with `AnnotationBasedTagResolver`.
-A value class property whose JVM member holds `null` gives no tag, also when the `null` stands for a value of a value class over a nullable type.
-Value classes of the Kotlin standard library, such as `UInt` and `kotlin.time.Duration`, are handled the same way.
-This applies to properties only: a tagged function that returns a value class, and a tag on the delegate of a delegated property, are tagged as with `AnnotationBasedTagResolver`.
-Supported are tags on the properties and functions that a Kotlin class or one of its superclasses or interfaces declares, and on any member of a Java class.
-Any other tagged member of a Kotlin class, such as a property of a companion object, makes the resolver throw a `KotlinTagResolutionException` that names the member, whatever the type of the member.
-A failure in reading a member or in building its tags is thrown as a `KotlinTagResolutionException` as well, except for a payload that the resolver hands to `AnnotationBasedTagResolver` as a whole, such as one without value class properties or with an invalid tagged function: its failures surface as `AnnotationBasedTagResolver.TagResolutionException`.
+`AnnotationBasedKotlinTagResolver` tags such a property with the `toString()` of the value class, and keys such a getter by the property name.
+A tagged function that returns a value class is tagged the same way, and keyed as if its name were not mangled.
+A value class that is an `Iterable` or a `Map` is expanded into its items, and a value class property whose JVM member holds `null` gives no tag, also when the `null` stands for a value of a value class over a nullable type.
+All other supported members, including a tag on the delegate of a delegated property, get the same tags as with `AnnotationBasedTagResolver`.
+
+Supported are tags on the properties and functions that a Kotlin class, one of its superclasses or interfaces, or the companion object of one of them declares, and on any member of a Java class.
+Any other tagged member of a Kotlin class, such as an enum entry, makes the resolver throw a `KotlinTagResolutionException` that names the member.
+A failure in reading a member or in building its tags is thrown as a `KotlinTagResolutionException` too, unless the resolver hands the payload to `AnnotationBasedTagResolver` as a whole, as it does for a payload without value class members or with an invalid tagged function, which then fails with an `AnnotationBasedTagResolver.TagResolutionException`.
+Either exception is thrown wherever tags are resolved: when an event is appended and, while event tags are added to tracing spans, when an event handler handles a stored event.
 
 With the event below, the default resolver tags `course=<uuid>`, while `AnnotationBasedKotlinTagResolver` tags `course=course-<uuid>`, which the criteria in the example match:
 
@@ -87,7 +87,7 @@ When using Spring Boot, declare a bean of type `TagResolver` that returns an `An
 The Kotlin extension never registers this resolver automatically, because tags are stored with the events.
 Stored events keep the tags they were appended with.
 After switching, new events with value class tags, including tags of `UInt` or `Duration` properties, get the `toString()` of the value class, so criteria built from the value class do not match the events stored before the switch.
-A value class property tagged through `@get:EventTag` without a key also changes its key, from the JVM name of its getter, such as `courseId-<hash>`, to the property name, so criteria that select the events stored before the switch need the old key with the old value.
+A value class property tagged through `@get:EventTag` without a key, or a function returning a value class tagged without a key, also changes its key, from its mangled JVM name, such as `courseId-<hash>`, to that name without the hash, so criteria that select the events stored before the switch need the old key with the old value.
 
 * Register the resolver before the first event is stored, or
 * build criteria that match both tag values while stored events with the old values remain relevant:
diff --git a/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt b/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt
index dc4a87a73e..c7aaf91343 100644
--- a/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt
+++ b/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt
@@ -26,12 +26,13 @@ import org.axonframework.messaging.eventhandling.EventMessage
 import org.axonframework.messaging.eventstreaming.Tag
 import java.lang.reflect.AnnotatedElement
 import java.lang.reflect.Field
-import java.lang.reflect.InvocationTargetException
 import java.lang.reflect.Member
 import java.lang.reflect.Method
 import java.util.Locale
+import kotlin.reflect.KCallable
 import kotlin.reflect.KClass
 import kotlin.reflect.KProperty
+import kotlin.reflect.full.companionObject
 import kotlin.reflect.full.declaredMemberFunctions
 import kotlin.reflect.full.declaredMemberProperties
 import kotlin.reflect.jvm.javaField
@@ -47,11 +48,11 @@ import kotlin.reflect.jvm.javaMethod
  * property with the `toString()` of the underlying value, and keys a getter tagged without a key as `courseId-<hash>`.
  * Criteria built from the value class, such as `EventCriteria.havingTags(Tag.of("course", courseId.toString()))`, then
  * select none of these events. This resolver boxes the value into its value class first, and keys such a getter by the
- * property name. This applies to properties only, including those of standard library value classes such as `UInt`;
- * tagged functions and tags on the delegate of a delegated property (`@delegate:EventTag`) are tagged as the
- * [AnnotationBasedTagResolver] tags them. Everything else about the supported members is the same as well: the members
- * inspected, the keys, the `null` values that give no tag (also when such a `null` stands for a value of a value class
- * over a nullable type), and the expansion of `Iterable` and `Map` values.
+ * property name. A tagged function that returns a value class is boxed the same way and keyed as if its name were not
+ * mangled. This includes standard library value classes such as `UInt`; tags on the delegate of a delegated property
+ * (`@delegate:EventTag`) are tagged as the [AnnotationBasedTagResolver] tags them. Everything else about the supported
+ * members is the same as well: the members inspected, the keys, the `null` values that give no tag (also when such a
+ * `null` stands for a value of a value class over a nullable type), and the expansion of `Iterable` and `Map` values.
  *
  * Tag values are stored with the events, so this resolver is never registered automatically: switching to it changes
  * the tags of new events only. Register it explicitly, preferably before the first event is stored:
@@ -61,12 +62,12 @@ import kotlin.reflect.jvm.javaMethod
  * ```
  * When using Spring Boot, declare it as a bean of type [TagResolver] instead.
  *
- * The tagged members of a payload type are inspected once through `kotlin-reflect`; events are resolved through Java
- * reflection only. Supported are tags on the properties and functions that a Kotlin class or one of its superclasses or
- * interfaces declares, and on any member of a Java class. Any other tagged member of a Kotlin class, such as a property
- * of a companion object, is not supported, whatever its type: resolving an event of such a payload type throws a
+ * A supported payload type is inspected once through `kotlin-reflect`; events are resolved through Java reflection
+ * only. Supported are tags on the properties and functions that a Kotlin class, one of its superclasses or interfaces,
+ * or the companion object of one of them declares, and on any member of a Java class. Any other tagged member of a
+ * Kotlin class, such as an enum entry, is not supported: resolving an event of such a payload type throws a
  * [KotlinTagResolutionException] that names the member. A failure in reading a member or in building its tags is thrown
- * as a [KotlinTagResolutionException] as well, except for a supported payload type without a value class property, or
+ * as a [KotlinTagResolutionException] as well, except for a supported payload type without a value class member, or
  * with an invalid tagged method, which is resolved as a whole by an [AnnotationBasedTagResolver] and fails with its
  * [AnnotationBasedTagResolver.TagResolutionException].
  *
@@ -126,12 +127,11 @@ class AnnotationBasedKotlinTagResolver : TagResolver {
     /**
      * A field or method of an event payload type that provides tags, with the name used as the tag key when no key is
      * defined, the keys of its [EventTag] annotations, the `box-impl` method of its value class if it holds the
-     * underlying value of a value class property, and whether it is read or named differently than by the
+     * underlying value of a value class property or function, and whether it is read or named differently than by the
      * [AnnotationBasedTagResolver].
      */
     private class TaggedMember(
         private val member: Member,
-        private val read: (Any) -> Any?,
         private val name: String,
         private val keys: List<String>,
         private val boxMethod: Method?,
@@ -140,43 +140,49 @@ class AnnotationBasedKotlinTagResolver : TagResolver {
 
         /**
          * Returns the tags of this member in the given [payload], boxing the underlying value of a value class property
-         * into its value class first. A failure is thrown as a [KotlinTagResolutionException] that names the member.
+         * or function into its value class first. A failure is thrown as a [KotlinTagResolutionException] that names
+         * the member.
          */
         fun tagsFrom(payload: Any): Set<Tag> = try {
-            val value = read(payload)?.let { if (boxMethod != null) boxMethod.invoke(null, it) else it }
+            val value = boxed(ReflectionUtils.getMemberValue(member, payload))
             if (value == null) emptySet() else keys.flatMapTo(HashSet()) { key -> tagsForValue(value, name, key) }
         } catch (e: Exception) {
-            val cause = (e as? InvocationTargetException)?.targetException ?: e
             val kind = if (member is Field) "field" else "method"
-            throw KotlinTagResolutionException("Failed to resolve tag from $kind: ${member.name}", cause)
+            throw KotlinTagResolutionException("Failed to resolve tag from $kind: ${member.name}", e)
         }
 
-        companion object {
-
-            fun of(field: Field, keys: List<String>): TaggedMember =
-                of(field, field.type, keys) { ReflectionUtils.ensureAccessible(field).get(it) }
+        /**
+         * Returns the given [memberValue] boxed into its value class if this member holds the underlying value of one.
+         * The value may be `null`, although the signature of `ReflectionUtils.getMemberValue` does not say so.
+         */
+        private fun boxed(memberValue: Any?): Any? =
+            if (memberValue == null || boxMethod == null) memberValue else boxMethod.invoke(null, memberValue)
 
-            fun of(method: Method, keys: List<String>): TaggedMember =
-                of(method, method.returnType, keys) { ReflectionUtils.ensureAccessible(method).invoke(it) }
+        companion object {
 
-            private fun of(member: Member, jvmType: Class<*>, keys: List<String>, read: (Any) -> Any?): TaggedMember {
-                val defaultName = if (member is Method) memberIdentifierName(member) else member.name
-                val property = kotlinPropertyOf(member)
-                val valueClass = (property?.returnType?.classifier as? KClass<*>)?.takeIf { it.isValue }?.java
-                if (property == null || valueClass == null) {
-                    return TaggedMember(member, read, defaultName, keys, null, false)
+            fun of(member: Member, keys: List<String>): TaggedMember {
+                val defaultName = if (member is Method) memberIdentifierName(member.name) else member.name
+                val callable = kotlinCallableOf(member)
+                val valueClass = (callable?.returnType?.classifier as? KClass<*>)?.takeIf { it.isValue }?.java
+                if (callable == null || valueClass == null) {
+                    return TaggedMember(member, defaultName, keys, null, false)
                 }
                 val boxMethod = valueClass.declaredMethods.single { it.name == BOX_METHOD }
                 // The member holds the underlying value, unless it is the field of the delegate of a delegated
                 // property, which is tagged as it is, or it holds the value class itself (a nullable value class over
                 // a primitive).
-                val isDelegateField = member is Field && member.name == property.name + DELEGATE_FIELD_SUFFIX
-                val holdsUnderlyingValue = !isDelegateField && jvmType == boxMethod.parameterTypes.single()
-                // The getter of a value class property has a mangled JVM name, such as getCourseId-<hash>.
-                val name = if (member is Method && member.name.contains('-')) property.name else defaultName
+                val isDelegateField = member is Field && member.name == callable.name + DELEGATE_FIELD_SUFFIX
+                val holdsUnderlyingValue =
+                    !isDelegateField && ReflectionUtils.getMemberValueType(member) == boxMethod.parameterTypes.single()
+                // The getter of a value class property and a function returning a value class have a mangled JVM name,
+                // such as getCourseId-<hash>: a getter is named by its property, a function as if it were not mangled.
+                val name = when {
+                    member !is Method || !member.name.contains('-') -> defaultName
+                    callable is KProperty<*> -> callable.name
+                    else -> memberIdentifierName(callable.name)
+                }
                 return TaggedMember(
                     member,
-                    read,
                     name,
                     keys,
                     if (holdsUnderlyingValue) ReflectionUtils.ensureAccessible(boxMethod) else null,
@@ -185,41 +191,50 @@ class AnnotationBasedKotlinTagResolver : TagResolver {
             }
 
             /**
-             * Returns the Kotlin property whose backing field or getter the given [member] is, or `null` for a member
-             * of a Java class or a function, which are read as the [AnnotationBasedTagResolver] reads them.
+             * Returns the Kotlin property or function whose backing field, getter or method the given [member] is, or
+             * `null` for a member of a Java class, which is read as the [AnnotationBasedTagResolver] reads it. A member
+             * of a companion object counts as a member of the class that holds it as a static field or method.
              *
              * @throws KotlinTagResolutionException when the member belongs to a Kotlin class but is neither a property
-             * nor a function declared in it, such as the backing field of a companion object property.
+             * nor a function declared in it or in its companion object, such as an enum entry
              */
-            private fun kotlinPropertyOf(member: Member): KProperty<*>? {
+            private fun kotlinCallableOf(member: Member): KCallable<*>? {
                 val declaringClass = member.declaringClass
                 if (!declaringClass.isKotlinClass()) {
                     return null
                 }
                 val kotlinClass = declaringClass.kotlin
-                val property = kotlinClass.declaredMemberProperties.firstOrNull {
-                    (member is Field && it.javaField == member) || (member is Method && it.javaGetter == member)
-                }
-                if (property == null &&
-                    !(member is Method && kotlinClass.declaredMemberFunctions.any { it.javaMethod == member })
-                ) {
-                    throw KotlinTagResolutionException(
+                return kotlinClass.declaredCallableOf(member)
+                    ?: kotlinClass.companionObject?.declaredCallableOf(member)
+                    ?: throw KotlinTagResolutionException(
                         "${AnnotationBasedKotlinTagResolver::class.simpleName} supports tags on the properties and " +
-                            "functions of a payload class and its supertypes only, but the tagged member " +
-                            "${member.name} of ${declaringClass.name} is not one of them",
+                            "functions of a payload class, its supertypes and their companion objects only, but the " +
+                            "tagged member ${member.name} of ${declaringClass.name} is not one of them",
                     )
-                }
-                return property
             }
 
-            private fun memberIdentifierName(method: Method): String {
-                val name = method.name
-                return if (name.startsWith("get") && name.length >= 4 && Character.isUpperCase(name[3])) {
+            /**
+             * Returns the property or function of this class whose backing field, getter or method the given [member]
+             * is. A method is compared by its JVM name and parameters, because the static method of a `@JvmStatic`
+             * member of a companion object is not the method of the companion object.
+             */
+            private fun KClass<*>.declaredCallableOf(member: Member): KCallable<*>? =
+                if (member is Field) {
+                    declaredMemberProperties.firstOrNull { it.javaField == member }
+                } else {
+                    declaredMemberProperties.firstOrNull { it.javaGetter.hasSignatureOf(member as Method) }
+                        ?: declaredMemberFunctions.firstOrNull { it.javaMethod.hasSignatureOf(member as Method) }
+                }
+
+            private fun Method?.hasSignatureOf(method: Method): Boolean =
+                this != null && name == method.name && parameterTypes.contentEquals(method.parameterTypes)
+
+            private fun memberIdentifierName(name: String): String =
+                if (name.startsWith("get") && name.length >= 4 && Character.isUpperCase(name[3])) {
                     name.substring(3, 4).lowercase(Locale.getDefault()) + name.substring(4)
                 } else {
                     name
                 }
-            }
         }
     }
 
diff --git a/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt b/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt
index d8c2c881cf..24f015cbba 100644
--- a/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt
+++ b/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt
@@ -23,8 +23,8 @@ import org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver
  * it does not support, or a failure in reading a tagged member or in building its tags. It plays the role that the
  * [AnnotationBasedTagResolver.TagResolutionException] plays for the [AnnotationBasedTagResolver].
  *
- * @param message The message describing the failure.
- * @param cause The cause of the failure, if any.
+ * @param message the message describing the failure
+ * @param cause the cause of the failure, if any
  * @author Alexey Afanasyev
  * @since 5.5.0
  */
diff --git a/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt b/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt
index 9d00bc3152..75d9631712 100644
--- a/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt
+++ b/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt
@@ -34,7 +34,9 @@ import org.axonframework.messaging.eventhandling.EventTestUtils.asEventMessage
 import org.axonframework.messaging.eventhandling.GenericEventMessage
 import org.axonframework.messaging.eventstreaming.EventCriteria
 import org.axonframework.messaging.eventstreaming.Tag
+import org.junit.jupiter.api.Nested
 import org.junit.jupiter.api.Test
+import org.junit.jupiter.api.TestInstance
 import org.junit.jupiter.params.ParameterizedTest
 import org.junit.jupiter.params.provider.Arguments
 import org.junit.jupiter.params.provider.Arguments.argumentSet
@@ -45,271 +47,116 @@ import kotlin.time.Duration
 import kotlin.time.Duration.Companion.seconds
 
 /**
- * Test class validating the [AnnotationBasedKotlinTagResolver], which resolves the tags of the supported Kotlin event
- * payloads like the [AnnotationBasedTagResolver], except that a property of a Kotlin `value class` type is tagged with
- * the `toString()` of the value class instead of the `toString()` of its underlying value, and that its getter, tagged
- * without a key, gets the property name as its key instead of its mangled JVM name. Unsupported members and failures
- * are reported as a [KotlinTagResolutionException].
+ * Test class validating the [AnnotationBasedKotlinTagResolver].
  */
 internal class AnnotationBasedKotlinTagResolverTest {
 
     private val testSubject = AnnotationBasedKotlinTagResolver()
     private val defaultResolver = AnnotationBasedTagResolver()
 
-    @Test
-    fun `events are sourced by the text of their value class identifier when registered through the configurer`() {
-        // given
-        val configuration = EventSourcingConfigurer.create()
-            .registerTagResolver { AnnotationBasedKotlinTagResolver() }
-            .build()
-        val event = asEventMessage(CourseCreated(courseId()))
+    @Nested
+    inner class Registration {
 
-        // when
-        configuration.getComponent(EventStore::class.java).publish(null, event).join()
+        @Test
+        fun `events are sourced by the text of their value class identifier when registered through the configurer`() {
+            // given
+            val configuration = EventSourcingConfigurer.create()
+                .registerTagResolver { AnnotationBasedKotlinTagResolver() }
+                .build()
+            val event = asEventMessage(CourseCreated(courseId()))
 
-        // then
-        assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().toString())))
-            .containsExactly(event.identifier())
-    }
-
-    @Test
-    fun `the default configuration keeps the AnnotationBasedTagResolver, whose tags carry the underlying value`() {
-        // given
-        val configuration = EventSourcingConfigurer.create().build()
-        val event = asEventMessage(CourseCreated(courseId()))
-
-        // when
-        configuration.getComponent(EventStore::class.java).publish(null, event).join()
-
-        // then
-        assertThat(configuration.getComponent(TagResolver::class.java))
-            .isExactlyInstanceOf(AnnotationBasedTagResolver::class.java)
-        assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().toString()))).isEmpty()
-        assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().uuid.toString())))
-            .containsExactly(event.identifier())
-    }
-
-    @ParameterizedTest
-    @MethodSource
-    fun `same tags as the AnnotationBasedTagResolver`(payload: Any?, expected: Set<Tag>) {
-        // when
-        val resolved = resolveWithBoth(payload)
-
-        // then
-        assertThat(resolved.tags).isEqualTo(resolved.defaultTags)
-        assertThat(resolved.tags).containsExactlyInAnyOrderElementsOf(expected)
-    }
-
-    @Test
-    fun `tagged fields are read without calling their getters or initializing their delegates`() {
-        // given
-        class Payload : ResolvedByTestSubject() {
-            var getterCalls = 0
-            var initializations = 0
-
-            @field:EventTag
-            val name: String = "n"
-                get() {
-                    getterCalls++
-                    return field
-                }
+            // when
+            configuration.getComponent(EventStore::class.java).publish(null, event).join()
 
-            @delegate:EventTag
-            val lazyCourse: CourseId by lazy { courseId().also { initializations++ } }
-
-            @delegate:EventTag
-            val lazyBox: Box<String> by lazy { Box("b").also { initializations++ } }
-
-            @delegate:EventTag
-            val lazyId: LazyId by lazy { LazyId(lazy { "l" }).also { initializations++ } }
+            // then
+            assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().toString())))
+                .containsExactly(event.identifier())
         }
-        val payload = Payload()
-
-        // when
-        val resolved = resolveWithBoth(payload)
-
-        // then
-        assertThat(resolved.tags).isEqualTo(resolved.defaultTags)
-        assertThat(resolved.tags.map { it.key() })
-            .containsExactlyInAnyOrder("name", $$"lazyCourse$delegate", $$"lazyBox$delegate", $$"lazyId$delegate")
-        assertThat(payload.getterCalls).isZero()
-        assertThat(payload.initializations).isZero()
-    }
-
-    @ParameterizedTest
-    @MethodSource
-    fun `value class properties are tagged with the text of the value class`(payload: Any, expected: Set<Tag>) {
-        // when
-        val resolved = resolveWithBoth(payload)
-
-        // then
-        assertThat(resolved.tags).containsExactlyInAnyOrderElementsOf(expected)
-        assertThat(resolved.defaultTags).isNotEqualTo(resolved.tags)
-    }
-
-    @Test
-    fun `a value class getter without a key is keyed by the property name instead of its mangled JVM name`() {
-        // when
-        val placementKeys = resolveWithBoth(AllPlacements(courseId(), courseId(), courseId(), courseId(), courseId()))
-        val nullableGetterKeys = resolveWithBoth(NullableGetters(Seats(3), Comment("c")))
-
-        // then
-        assertThat(placementKeys.tags.map { it.key() }).contains("onGetterWithoutKey")
-        assertThat(placementKeys.defaultTags.map { it.key() }).anyMatch { it.startsWith("onGetterWithoutKey-") }
-        assertThat(nullableGetterKeys.tags.map { it.key() }).containsExactlyInAnyOrder("seats", "comment")
-        assertThat(nullableGetterKeys.defaultTags.map { it.key() }).hasSize(2).allMatch { it.contains('-') }
-    }
-
-    @ParameterizedTest
-    @MethodSource
-    fun `same failures as the AnnotationBasedTagResolver for invalid tagged functions`(payload: Any) {
-        // given
-        val event = asEventMessage(payload)
-
-        // when
-        val failure = catchThrowable { testSubject.resolve(event) }
-        val defaultFailure = catchThrowable { defaultResolver.resolve(event) }
-
-        // then
-        assertThat(defaultFailure).isInstanceOf(AnnotationBasedTagResolver.TagResolutionException::class.java)
-        assertThat(failure).isExactlyInstanceOf(defaultFailure.javaClass).hasMessage(defaultFailure.message)
-    }
-
-    @ParameterizedTest
-    @MethodSource
-    fun `a failing member is named in the failure`(payload: Any, message: String, rootCauseMessage: String) {
-        // when
-        val failure = catchThrowable { resolve(payload) }
-
-        // then
-        assertThat(failure)
-            .isExactlyInstanceOf(KotlinTagResolutionException::class.java)
-            .hasMessageStartingWith(message)
-            .hasRootCauseMessage(rootCauseMessage)
-    }
-
-    @Test
-    fun `a tagged property of a companion object is rejected, as it is not declared by the payload class`() {
-        // when
-        val failure = catchThrowable { resolve(CompanionCourse()) }
-
-        // then
-        assertThat(failure)
-            .isExactlyInstanceOf(KotlinTagResolutionException::class.java)
-            .hasMessage(
-                "AnnotationBasedKotlinTagResolver supports tags on the properties and functions of a payload class " +
-                    "and its supertypes only, but the tagged member sharedCourse of " +
-                    "${CompanionCourse::class.java.name} is not one of them",
-            )
-    }
-
-    private fun resolve(payload: Any): Set<Tag> = testSubject.resolve(asEventMessage(payload))
-
-    private fun resolveWithBoth(payload: Any?): Resolved {
-        // An event without a payload is built directly, because EventTestUtils.asEventMessage requires a payload.
-        val event: EventMessage =
-            if (payload == null) GenericEventMessage(MessageType("CourseCreated"), null) else asEventMessage(payload)
-        return Resolved(testSubject.resolve(event), defaultResolver.resolve(event))
-    }
-
-    private fun sourcedEventIdentifiers(configuration: Configuration, tag: Tag): List<String> {
-        val eventStore = configuration.getComponent(EventStore::class.java)
-        return aUnitOfWork().executeWithResult<List<String>> { context ->
-            eventStore.transaction(context)
-                .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
-                .reduce(emptyList<String>()) { identifiers, entry ->
-                    identifiers.orEmpty() + entry.message().identifier()
-                }
-                .thenApply { it.orEmpty() }
-        }.join()
-    }
 
-    /** The tags of the same event from the resolver under test and from the [AnnotationBasedTagResolver]. */
-    class Resolved(val tags: Set<Tag>, val defaultTags: Set<Tag>)
-
-    /**
-     * A base class of Kotlin payloads with a tagged nullable value class property that holds `null`: it gives no tag,
-     * but makes the resolver under test resolve the payload itself instead of handing it to its
-     * [AnnotationBasedTagResolver].
-     */
-    open class ResolvedByTestSubject {
-        @field:EventTag
-        val absentCourse: CourseId? = null
+        @Test
+        fun `the default configuration keeps the AnnotationBasedTagResolver, whose tags carry the underlying value`() {
+            // given
+            val configuration = EventSourcingConfigurer.create().build()
+            val event = asEventMessage(CourseCreated(courseId()))
+
+            // when
+            configuration.getComponent(EventStore::class.java).publish(null, event).join()
+
+            // then
+            assertThat(configuration.getComponent(TagResolver::class.java))
+                .isExactlyInstanceOf(AnnotationBasedTagResolver::class.java)
+            assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().toString()))).isEmpty()
+            assertThat(sourcedEventIdentifiers(configuration, Tag.of("course", courseId().uuid.toString())))
+                .containsExactly(event.identifier())
+        }
     }
 
-    data class CourseCreated(@field:EventTag(key = "course") val courseId: CourseId)
-
-    // The classes below are not local classes: the compiler mangles the getter name of a value class property of a
-    // class like these, but not of a local class.
-
-    class AllPlacements(
-        @EventTag(key = "constructor") val onConstructorProperty: CourseId,
-        @get:EventTag(key = "getter") val onGetter: CourseId,
-        @get:EventTag val onGetterWithoutKey: CourseId,
-        @field:EventTag private val privateCourse: CourseId,
-        @get:EventTag internal val internalCourse: CourseId,
-    )
-
-    class TaggedFunction(private val courseId: CourseId) : ResolvedByTestSubject() {
-        @EventTag(key = "course")
-        fun course(): CourseId = courseId
-    }
+    @Nested
+    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
+    inner class SameAsAnnotationBasedTagResolver {
 
-    class NullableGetters(@get:EventTag val seats: Seats?, @get:EventTag val comment: Comment?)
+        @ParameterizedTest
+        @MethodSource
+        fun `same tags as the AnnotationBasedTagResolver`(payload: Any?, expected: Set<Tag>) {
+            // when
+            val resolved = resolveWithBoth(payload)
 
-    class ImplementsDefaultCourse : HasDefaultCourse
+            // then
+            assertThat(resolved.tags).isEqualTo(resolved.defaultTags)
+            assertThat(resolved.tags).containsExactlyInAnyOrderElementsOf(expected)
+        }
 
-    /** An event interface whose tagged abstract property its implementations override. */
-    interface CourseEvent {
-        @get:EventTag
-        val courseId: CourseId
-    }
+        @Test
+        fun `tagged fields are read without calling their getters or initializing their delegates`() {
+            // given
+            class Payload : ResolvedByTestSubject() {
+                var getterCalls = 0
+                var initializations = 0
 
-    class CourseEnrolled(override val courseId: CourseId) : CourseEvent
+                @field:EventTag
+                val name: String = "n"
+                    get() {
+                        getterCalls++
+                        return field
+                    }
 
-    /** An event interface with a tagged getter implemented in the interface, for which kotlinc adds a bridge. */
-    interface StudentEvent {
-        @get:EventTag(key = "student")
-        val studentTag: String
-            get() = "s1"
-    }
+                @delegate:EventTag
+                val lazyCourse: CourseId by lazy { courseId().also { initializations++ } }
 
-    class StudentEnrolled : ResolvedByTestSubject(), StudentEvent
+                @delegate:EventTag
+                val lazyBox: Box<String> by lazy { Box("b").also { initializations++ } }
 
-    /** A base class whose tagged abstract property its subclasses override. */
-    abstract class CourseEventBase {
-        @get:EventTag
-        abstract val courseId: CourseId
-    }
+                @delegate:EventTag
+                val lazyId: LazyId by lazy { LazyId(lazy { "l" }).also { initializations++ } }
+            }
+            val payload = Payload()
 
-    class CourseOpened(override val courseId: CourseId) : CourseEventBase()
+            // when
+            val resolved = resolveWithBoth(payload)
 
-    /** Its companion object property has its backing field in this class, as a static field. */
-    class CompanionCourse {
-        companion object {
-            @field:EventTag(key = "course")
-            val sharedCourse = CourseId(UUID.fromString("0190a3c4-5b6e-7f80-9a1b-2c3d4e5f6a7c"))
+            // then
+            assertThat(resolved.tags).isEqualTo(resolved.defaultTags)
+            assertThat(resolved.tags.map { it.key() })
+                .containsExactlyInAnyOrder("name", $$"lazyCourse$delegate", $$"lazyBox$delegate", $$"lazyId$delegate")
+            assertThat(payload.getterCalls).isZero()
+            assertThat(payload.initializations).isZero()
         }
-    }
-
-    class FailingValueClassGetter(@field:EventTag val plain: CourseId) {
-        @get:EventTag
-        val failing: CourseId
-            get() = throw IllegalStateException("not available")
-    }
-
-    @JvmInline
-    value class EnrollmentKey(@field:EventTag(key = "course") val courseId: CourseId)
 
-    companion object {
+        @ParameterizedTest
+        @MethodSource
+        fun `same failures as the AnnotationBasedTagResolver for invalid tagged functions`(payload: Any) {
+            // given
+            val event = asEventMessage(payload)
 
-        /** Returns the course identifier used throughout these tests. */
-        private fun courseId() = CourseId(UUID.fromString("0190a3c4-5b6e-7f80-9a1b-2c3d4e5f6a7b"))
+            // when
+            val failure = catchThrowable { testSubject.resolve(event) }
+            val defaultFailure = catchThrowable { defaultResolver.resolve(event) }
 
-        private fun case(name: String, payload: Any?, vararg expected: Tag): Arguments =
-            argumentSet(name, payload, expected.toSet())
+            // then
+            assertThat(defaultFailure).isInstanceOf(AnnotationBasedTagResolver.TagResolutionException::class.java)
+            assertThat(failure).isExactlyInstanceOf(defaultFailure.javaClass).hasMessage(defaultFailure.message)
+        }
 
-        @JvmStatic
         fun `same tags as the AnnotationBasedTagResolver`(): Stream<Arguments> {
             data class Strings(
                 @field:EventTag val onField: String = "a",
@@ -425,13 +272,15 @@ internal class AnnotationBasedKotlinTagResolverTest {
                     Tag.of("get", "g"),
                     Tag.of("getaway", "a"),
                 ),
-                case(
-                    "a tagged function returning a value class",
-                    TaggedFunction(courseId()),
-                    Tag.of("course", courseId().uuid.toString()),
-                ),
                 case("value classes that wrap null", NullWrappers()),
                 case("a getter implemented in an interface", StudentEnrolled(), Tag.of("student", "s1")),
+                case(
+                    "members of a companion object",
+                    CompanionMembers(),
+                    Tag.of("kind", "k"),
+                    Tag.of("VERSION", "v1"),
+                    Tag.of("region", "eu"),
+                ),
                 case(
                     "a Java payload",
                     JavaTaggedEvent("c"),
@@ -442,7 +291,6 @@ internal class AnnotationBasedKotlinTagResolverTest {
             )
         }
 
-        @JvmStatic
         fun `same failures as the AnnotationBasedTagResolver for invalid tagged functions`(): Stream<Arguments> {
             class WithParameter : ResolvedByTestSubject() {
                 @EventTag
@@ -460,42 +308,27 @@ internal class AnnotationBasedKotlinTagResolverTest {
                 argumentSet("a tagged function returning Unit", ReturningUnit()),
             )
         }
+    }
 
-        @JvmStatic
-        fun `a failing member is named in the failure`(): Stream<Arguments> {
-            class ThrowingGetter(@field:EventTag(key = "course") val courseId: CourseId) {
-                @get:EventTag
-                val failing: String
-                    get() = throw IllegalStateException("not available")
-            }
-
-            data class UnprintableValue(@field:EventTag val id: Unprintable)
-
-            return Stream.of(
-                argumentSet(
-                    "a tagged getter that throws",
-                    ThrowingGetter(courseId()),
-                    "Failed to resolve tag from method: getFailing",
-                    "not available",
-                ),
-                argumentSet(
-                    "a tagged value class getter that throws",
-                    FailingValueClassGetter(courseId()),
-                    // The getter of a value class property has a mangled name, getFailing-<hash>.
-                    "Failed to resolve tag from method: getFailing-",
-                    "not available",
-                ),
-                argumentSet(
-                    "a value class whose toString() throws",
-                    UnprintableValue(Unprintable(courseId().uuid)),
-                    "Failed to resolve tag from field: id",
-                    "not printable",
-                ),
-            )
+    @Nested
+    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
+    inner class ValueClasses {
+
+        @ParameterizedTest
+        @MethodSource
+        fun `value class properties and functions are tagged with the text of the value class`(
+            payload: Any,
+            expected: Set<Tag>,
+        ) {
+            // when
+            val resolved = resolveWithBoth(payload)
+
+            // then
+            assertThat(resolved.tags).containsExactlyInAnyOrderElementsOf(expected)
+            assertThat(resolved.defaultTags).isNotEqualTo(resolved.tags)
         }
 
-        @JvmStatic
-        fun `value class properties are tagged with the text of the value class`(): Stream<Arguments> {
+        fun `value class properties and functions are tagged with the text of the value class`(): Stream<Arguments> {
             data class NullableCourse(@field:EventTag(key = "course") val courseId: CourseId?)
 
             data class Wrappers(
@@ -543,6 +376,12 @@ internal class AnnotationBasedKotlinTagResolverTest {
                     Tag.of("privateCourse", course),
                     Tag.of("internalCourse", course),
                 ),
+                case(
+                    "functions returning a value class, keyed as if their name were not mangled",
+                    TaggedFunctions(courseId()),
+                    Tag.of("course", course),
+                    Tag.of("mainCourse", course),
+                ),
                 case(
                     "a getter of a local class, whose name the compiler does not mangle",
                     LocalGetter(courseId()),
@@ -573,6 +412,12 @@ internal class AnnotationBasedKotlinTagResolverTest {
                     Tag.of("course", "course_b"),
                 ),
                 case("a property of a value class payload", EnrollmentKey(courseId()), Tag.of("course", course)),
+                case(
+                    "properties of a companion object",
+                    CompanionCourse(),
+                    Tag.of("course", CompanionCourse.sharedCourse.toString()),
+                    Tag.of("staticCourse", CompanionCourse.sharedCourse.toString()),
+                ),
                 case(
                     "a Java payload extending a Kotlin class with a value class property",
                     JavaChildOfKotlinValueClassHolder(courseId().uuid.toString()),
@@ -581,4 +426,214 @@ internal class AnnotationBasedKotlinTagResolverTest {
             )
         }
     }
+
+    @Nested
+    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
+    inner class Failures {
+
+        @ParameterizedTest
+        @MethodSource
+        fun `a failing member is named in the failure`(
+            payload: Any,
+            message: String,
+            causeMessage: String,
+            rootCauseMessage: String,
+        ) {
+            // when
+            val failure = catchThrowable { resolve(payload) }
+
+            // then
+            assertThat(failure)
+                .isExactlyInstanceOf(KotlinTagResolutionException::class.java)
+                .hasMessageStartingWith(message)
+                .hasRootCauseMessage(rootCauseMessage)
+                .cause().hasMessage(causeMessage)
+        }
+
+        @Test
+        fun `a tagged enum entry is rejected, as it is neither a property nor a function`() {
+            // when
+            val failure = catchThrowable { resolve(TaggedEntry.ENTRY) }
+
+            // then
+            assertThat(failure)
+                .isExactlyInstanceOf(KotlinTagResolutionException::class.java)
+                .hasMessage(
+                    "AnnotationBasedKotlinTagResolver supports tags on the properties and functions of a payload " +
+                        "class, its supertypes and their companion objects only, but the tagged member ENTRY of " +
+                        "${TaggedEntry::class.java.name} is not one of them",
+                )
+        }
+
+        fun `a failing member is named in the failure`(): Stream<Arguments> {
+            class ThrowingGetter(@field:EventTag(key = "course") val courseId: CourseId) {
+                @get:EventTag
+                val failing: String
+                    get() = throw IllegalStateException("not available")
+            }
+
+            data class UnprintableValue(@field:EventTag val id: Unprintable)
+
+            return Stream.of(
+                argumentSet(
+                    "a tagged getter that throws",
+                    ThrowingGetter(courseId()),
+                    "Failed to resolve tag from method: getFailing",
+                    // ReflectionUtils wraps the failure of a getter, as for the AnnotationBasedTagResolver.
+                    "Unable to access method for invocation.",
+                    "not available",
+                ),
+                argumentSet(
+                    "a tagged value class getter that throws",
+                    FailingValueClassGetter(courseId()),
+                    // The getter of a value class property has a mangled name, getFailing-<hash>.
+                    "Failed to resolve tag from method: getFailing-",
+                    "Unable to access method for invocation.",
+                    "not available",
+                ),
+                argumentSet(
+                    "a value class whose toString() throws",
+                    UnprintableValue(Unprintable(courseId().uuid)),
+                    "Failed to resolve tag from field: id",
+                    "not printable",
+                    "not printable",
+                ),
+            )
+        }
+    }
+
+    private fun resolve(payload: Any): Set<Tag> = testSubject.resolve(asEventMessage(payload))
+
+    private fun resolveWithBoth(payload: Any?): Resolved {
+        // An event without a payload is built directly, because EventTestUtils.asEventMessage requires a payload.
+        val event: EventMessage =
+            if (payload == null) GenericEventMessage(MessageType("CourseCreated"), null) else asEventMessage(payload)
+        return Resolved(testSubject.resolve(event), defaultResolver.resolve(event))
+    }
+
+    private fun sourcedEventIdentifiers(configuration: Configuration, tag: Tag): List<String> {
+        val eventStore = configuration.getComponent(EventStore::class.java)
+        return aUnitOfWork().executeWithResult<List<String>> { context ->
+            eventStore.transaction(context)
+                .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
+                .reduce(emptyList<String>()) { identifiers, entry ->
+                    identifiers.orEmpty() + entry.message().identifier()
+                }
+                .thenApply { it.orEmpty() }
+        }.join()
+    }
+
+    /** The tags of the same event from the resolver under test and from the [AnnotationBasedTagResolver]. */
+    class Resolved(val tags: Set<Tag>, val defaultTags: Set<Tag>)
+
+    /**
+     * A base class of Kotlin payloads with a tagged nullable value class property that holds `null`: it gives no tag,
+     * but makes the resolver under test resolve the payload itself instead of handing it to its
+     * [AnnotationBasedTagResolver].
+     */
+    open class ResolvedByTestSubject {
+        @field:EventTag
+        val absentCourse: CourseId? = null
+    }
+
+    data class CourseCreated(@field:EventTag(key = "course") val courseId: CourseId)
+
+    // The classes below are not local classes: the compiler mangles the getter name of a value class property of a
+    // class like these, but not of a local class.
+
+    class AllPlacements(
+        @EventTag(key = "constructor") val onConstructorProperty: CourseId,
+        @get:EventTag(key = "getter") val onGetter: CourseId,
+        @get:EventTag val onGetterWithoutKey: CourseId,
+        @field:EventTag private val privateCourse: CourseId,
+        @get:EventTag internal val internalCourse: CourseId,
+    )
+
+    class TaggedFunctions(private val courseId: CourseId) {
+        @EventTag(key = "course")
+        fun course(): CourseId = courseId
+
+        @EventTag
+        fun getMainCourse(): CourseId = courseId
+    }
+
+    class NullableGetters(@get:EventTag val seats: Seats?, @get:EventTag val comment: Comment?)
+
+    class ImplementsDefaultCourse : HasDefaultCourse
+
+    /** An event interface whose tagged abstract property its implementations override. */
+    interface CourseEvent {
+        @get:EventTag
+        val courseId: CourseId
+    }
+
+    class CourseEnrolled(override val courseId: CourseId) : CourseEvent
+
+    /** An event interface with a tagged getter implemented in the interface, for which kotlinc adds a bridge. */
+    interface StudentEvent {
+        @get:EventTag(key = "student")
+        val studentTag: String
+            get() = "s1"
+    }
+
+    class StudentEnrolled : ResolvedByTestSubject(), StudentEvent
+
+    /** A base class whose tagged abstract property its subclasses override. */
+    abstract class CourseEventBase {
+        @get:EventTag
+        abstract val courseId: CourseId
+    }
+
+    class CourseOpened(override val courseId: CourseId) : CourseEventBase()
+
+    /** Its companion object members are static members of this class: backing fields and `@JvmStatic` methods. */
+    class CompanionMembers {
+        companion object {
+            @JvmField
+            @field:EventTag(key = "kind")
+            val kinds = listOf("k")
+
+            @field:EventTag
+            const val VERSION = "v1"
+
+            @JvmStatic
+            @EventTag(key = "region")
+            fun region(): String = "eu"
+        }
+    }
+
+    /** Its companion object properties of a value class type have their backing field and getter in this class. */
+    class CompanionCourse {
+        companion object {
+            @field:EventTag(key = "course")
+            val sharedCourse = CourseId(UUID.fromString("0190a3c4-5b6e-7f80-9a1b-2c3d4e5f6a7c"))
+
+            @JvmStatic
+            @get:EventTag
+            val staticCourse = sharedCourse
+        }
+    }
+
+    enum class TaggedEntry {
+        @EventTag
+        ENTRY,
+    }
+
+    class FailingValueClassGetter(@field:EventTag val plain: CourseId) {
+        @get:EventTag
+        val failing: CourseId
+            get() = throw IllegalStateException("not available")
+    }
+
+    @JvmInline
+    value class EnrollmentKey(@field:EventTag(key = "course") val courseId: CourseId)
+
+    companion object {
+
+        /** Returns the course identifier used throughout these tests. */
+        private fun courseId() = CourseId(UUID.fromString("0190a3c4-5b6e-7f80-9a1b-2c3d4e5f6a7b"))
+
+        private fun case(name: String, payload: Any?, vararg expected: Tag): Arguments =
+            argumentSet(name, payload, expected.toSet())
+    }
 }
`````
