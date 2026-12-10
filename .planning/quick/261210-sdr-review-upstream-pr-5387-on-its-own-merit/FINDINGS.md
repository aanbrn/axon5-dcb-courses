# Findings: AxonIQ/AxonFramework#5387 on its own merits (2026-12-10)

Paths are relative to the upstream clone and refer to `PUB` = `96d45932073b1af27d1d5b7207a0b668d72dbc24` unless marked
`BASE` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`. Short names: `Resolver.kt` is
`extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt`, `ResolverTest.kt` is
`extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt`, `Core.java` is
`eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java` at `BASE`,
and `guide.adoc` is `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc`.

## Live state

Read with GET only on 2026-12-10 (UTC, after 14:10):

- #5387 is open, not a draft, head `96d45932073b1af27d1d5b7207a0b668d72dbc24` (`PUB`), `reviewDecision`
  `REVIEW_REQUIRED`, last update 2026-12-08T14:37:42Z. Reviews and comments are CodeRabbit's and the author's only.
- No review comment of #5387 after 2026-12-08T14:37:42Z, and no comment of #5328 after 2026-12-07T10:44:37Z: no
  maintainer has reviewed or commented on either since the last recorded state.
- The branch worktree is at `PUB` with an empty `git status --porcelain`.

Path: review

## How the reviews ran

- Brief: `REVIEW-BRIEF-merit.md`, the plan block byte for byte. It lists eight areas to examine and mentions neither the
  core pull request that changes tag reading nor an adaptation plan.
- Texts: `texts-merit.md`, 22 items of #5387 and #5328 fetched once by the orchestrator (GET only) and redacted before
  any reviewer saw them. `redactions-merit.md` records `Omitted sentences: 1` (the author's #5328 comment of
  2026-12-04). The redaction check (`5392`, `5372`, and the lines matching `adapt|follow-up|pending change`) found
  nothing in the texts. The fresh agent could not use GitHub or the web.
- Reviewers: a fresh `general-purpose` agent dispatched by the orchestrator with the brief (it built and ran probes in
  a copy of its own), and a Codex second opinion (`codex exec --sandbox read-only --ephemeral`, model `gpt-6.2-sol`,
  reasoning effort `high`, prompt on stdin = brief + the same texts + run notes; 14:17:55Z to 14:24:06Z, 6 minutes 11
  seconds). Codex has no network and cannot build, so it reasoned from the code.
- Deviation, approved by the author after the plan check (reviewer independence): the reviewers did not get the
  author's clone and branch worktree. `<C>` and `<W>` of the brief were replaced by one single-branch review clone
  without other refs (only `enhancement/5328/kotlin-tag-resolver` at `PUB` plus upstream tags, no `origin` remote), so
  neither reviewer could reach the other branches of the clone. Codex used the same clone as `--cd`. The review clone
  was `git status --short` empty after both reviews. Everything else of the brief and the independence gates is
  unchanged.
- Counts: fresh review 0 major, 4 minor, 4 nit; Codex 1 HIGH, 7 MEDIUM, 2 LOW. Codex's own IDs `R-01` to `R-10` are
  written `C-01` to `C-10` below; `R-NN` always means the fresh review.
- Triage: every finding was checked against the code at `PUB` and `BASE`; probes ran in a copy of `PUB` of my own
  (JDK 21, `./mvnw -B -q -o -pl extensions/kotlin/kotlin -am test`, one build at a time, no `install`, the copy outside
  the repository). Probe output is quoted in the evidence. Triage after the UP-0004 subsection on the Kotlin tag
  resolver was read, and after the UP-0020 pull request draft for the "adaptation" column.
- Triage severity totals: 0 major, 4 minor, 8 nit/judgement over 12 findings; no finding is a correctness defect in the
  value class handling itself. Both reviews agree that the boxing, nullable, nested, generic, delegate, `Iterable` and
  `Map` handling holds.

## Findings

Columns: ID; finding; sources; severity (fresh / Codex / triage); verified; proposed change; size effect (lines and
tests); behaviour or public API change; PR body change; touched by the later adaptation to the core change (yes, no or
unclear, from the UP-0020 pull request draft: members read once, grouped by dispatch target, one traversal for all keys
of an `Iterable`, a declaration that needs no `setAccessible` preferred); recommendation.

| ID | Finding | Sources | Severity (fresh / Codex / triage) | Verified | Proposed change | Size effect | Behaviour or API | Body change | Adaptation | Recommendation |
|----|---------|---------|-----------------------------------|----------|-----------------|-------------|------------------|-------------|------------|----------------|
| F-01 | `Iterable` and `Map` values are traversed through `asSequence()`, core goes through `spliterator()` and `stream()`: an `Iterable` whose two entry points differ gives different tags | C-01 | - / HIGH / nit | confirmed by probe, input contrived | traverse as core does (`StreamSupport.stream(value.spliterator(), false)`, `values.stream()`, `entries.stream()`) | main about 0; test +about 12, fixture +about 25 | none | none | yes (core moves to one traversal for all keys) | keep: contrived `Iterable`, a test and fixture larger than the fix, and the adaptation rewrites this code |
| F-02 | Every bridge method is skipped, core scans them: a Java covariant bridge of a non-idempotent getter is read twice by core and once here | C-02 | - / MEDIUM / nit | confirmed by probe, only non-idempotent getters differ | skip only bridges of value class getters | main +10 to +20, test +15 to +25 | none | none | yes (core moves to dispatch-target grouping) | keep: documented in the body, core's own helper `ReflectionUtils.uniqueByDispatchTarget` and Spring skip bridges the same way, same tags for idempotent getters |
| F-03 | Read failures on the Kotlin path lose core's cause chain (`IllegalStateException("Unable to access ...")`, then `InvocationTargetException`, then the user exception) | R-04, C-03 | minor / MEDIUM / nit | confirmed by probe | read through `ReflectionUtils.getMemberValue` and `getMemberValueType` (drop the `read` closure and the two `of` overloads), keep an unwrap only for the failure of `box-impl` | main about -3 to -6, test +3 (one assertion on the immediate cause) | the cause chain equals core's; no API change | none | yes (reading code) | fix: cheap, shortens the code and makes stack traces read the same in both resolvers |
| F-04 | A second public exception type next to core's `TagResolutionException`; a user's `catch` must know both, and which fires depends on another member of the payload | R-04, C-05 | minor / MEDIUM / judgement | confirmed (same probe as F-03) | (a) keep; (b) a non-private constructor or factory of `TagResolutionException` in core (+2 to +10 Java lines), type and 32-line file dropped; (c) a JDK exception | (a) 0; (b) about -32 Kotlin lines, +5 to +10 Java | (b) and (c) change the exception type and public API | (b) rewrites the "Alternatives in core" paragraph | no | keep: the body already names (b) as the alternative, core stays untouched in this pull request, both reviews call the type defensible under the private constructors |
| F-05 | A tagged member that is neither a property nor a function (companion object property, `@JvmStatic` method) is rejected even in a payload with no value class property, which core tags; with event tag tracing enabled the rejection also surfaces when a stored event is handled | R-02, C-08 | minor / MEDIUM / minor | confirmed by probe | (a) keep the rejection and document the tracing path; (b) also look up `companionObject.declaredMemberProperties` for a field and treat unmatched methods as functions | (b) main about 0 to +5, test -14 +1 row, KDoc and guide -2 sentences | (b) companion value class properties get tagged with the value class text; no API change | (b) the "rejected with" bullet shrinks | no | keep (a): the rejection is the documented contract, and it is what stops a companion property of a value class type from silently getting the very bug this resolver fixes (core would tag its raw value); add the tracing path to the guide sentence (part of F-11) |
| F-06 | A tagged function that returns a value class gets the mangled key and the raw value, as with core; the pull request fixes properties only | R-01 | minor / - / minor | confirmed by probe and by the pinned test row | look the function up as a `KCallable` (the lookup `declaredMemberFunctions.any { it.javaMethod == member }` already exists) and box through `box-impl` like a property; key a mangled name by the Kotlin name | main +2, KDoc and guide -1 sentence each, test: the `TaggedFunction` row moves to the value class table (0), +1 keyless row | functions returning a value class are tagged with the value class text and a keyless one by its Kotlin name; no API change | the bullet "tagged functions and `@delegate:` tags included" loses "functions"; test count 36 to 37 | yes (`TaggedMember.of` region) | fix: closes a silent wrong output of the same bug class for little code, and removes a documented limitation |
| F-07 | The resolver repeats core's member discovery, key defaults and expansion (about 40 lines) and a payload takes one of two paths (the `delegate`, or its own code), which is why the tests need `ResolvedByTestSubject`; F-01, F-02, F-03 and F-09 come from this | R-03, C-01 (tail) | minor / - / judgement | confirmed (`Resolver.kt:215-222` and `:238-260` against `Core.java:163-193` and `:218-233`) | (a) the `protected` hook the body offers (member value and default key): about -60 main lines and the scaffolding, +15 to +30 core lines; (b) drop the delegate path and replicate the two validation messages: about -15 main, -10 test, +6 | (a) core API addition; (b) uniform failures | (a) is the maintainers' decision | no | the author's choice of option A with the hook as the stated alternative | keep: the decision belongs to the maintainers; it is the one question of the mirror comment on #5387 |
| F-08 | The KDoc says tagged members are "inspected once"; a rejected payload type is inspected again on every resolution (`ClassValue` caches no exception): 8.6 µs against 1.2 µs per resolve in the probe | R-05, C-06 | nit / MEDIUM / nit | confirmed by probe | wording: "a supported payload type is inspected once"; no code | KDoc 0 lines | none | none | no | fix (wording only, part of F-11): a rejected event never gets appended, so there is nothing to cache |
| F-09 | A payload with an unsupported member and an invalid tagged method fails with the rejection (fields are mapped first) where the KDoc says the invalid method goes to core; `box-impl` lookup and `setAccessible` run outside the member-naming `try` | C-04 | - / MEDIUM / nit | confirmed by probe for the order; the boxing access is judgement (module path only) | map after validating the methods; wrap the `box-impl` lookup | main +10 to +20, test +10 to +15 | the failure of a payload that has two defects | none | yes (discovery) | keep: two defects in one payload, and a module path run only |
| F-10 | The tests could be shorter: the key test (`ResolverTest.kt:150-161`) repeats exact keys of the value class table, and the class KDoc (`:47-53`) repeats the production KDoc | R-06, C-09 | nit / LOW / nit | confirmed; about 19 lines, no case lost beyond the explicit statement that core's keys are mangled (`isNotEqualTo` at `:147` still proves a difference) | drop the key test and the class KDoc; optionally nest the Java fixtures | -19 test lines, -1 test | none | test count 36 to 35 | unclear | keep: about 2 percent of the change, and the larger cut is F-07 (a); the author may take these two cuts as an optional extra |
| F-11 | Texts: the guide says the resolver "uses the property name as the default key" (only a mangled getter changes its key), the migration block omits that a rejected or failing payload also fails when a stored event is handled with tag tracing, and the section is denser than a reference page needs (a 13-line block, the standard library sentence twice) | R-07, C-07, C-08, C-09 | nit / MEDIUM / minor | confirmed (`guide.adoc:59`, `:62-67`, `:89`; `TracingEventTagsHandlerEnhancerDefinition.java:103-127` at `BASE` resolves tags before the handler runs) | state the key change as "a mangled getter is keyed by the property name"; add "when appending, and when handling with tag tracing" to the rejection sentence; drop the standard library sentence in the first paragraph and shorten the exception routing | docs and KDoc about -6 lines net | none | none | no | fix: wording only, no behaviour |
| F-12 | Upstream conventions: the test class has no `@Nested` grouping (the upstream `CLAUDE.md` test guidelines ask for it) and `KotlinTagResolutionException.kt:26-27` writes `@param message The message ...` in sentence style | R-08, C-10 | nit / LOW / nit | confirmed (`ResolverTest.kt` is flat; `KotlinTagResolutionException.kt:26-27`) | group into `@Nested inner class`es (wiring, parity, value classes, failures); KDoc fragments | test about 0 lines (indentation), KDoc 2 lines | none | none | no | fix: a maintainer comment that is certain to come, and it costs no behaviour |

### F-01 Traversal entry points of `Iterable` and `Map`

- `Resolver.kt:241`: `value.asSequence().filterNotNull().mapTo(HashSet()) { Tag(key, it.toString()) }`; `:246`
  `value.values.asSequence()`; `:248` `value.entries.asSequence()`. Core (`Core.java:166`):
  `StreamSupport.stream(iterable.spliterator(), false)`; `:175` `map.values().stream()`; `:181`
  `map.entrySet().stream()`.
- The two differ only for an `Iterable` whose `spliterator()` does not enumerate what `iterator()` does. Probe: a Java
  `Iterable` returning `via-iterator` from `iterator()` and `via-spliterator` from `spliterator()`, as the tagged getter
  of a Java payload that extends a Kotlin class with a value class property (so that the Kotlin path runs):
  `kotlin: [Tag[key=course, value=course_0190a3c4-...], Tag[key=odd, value=via-iterator]]`,
  `core:   [Tag[key=course, value=0190a3c4-...], Tag[key=odd, value=via-spliterator]]`.
- Standard collections and `Map`s behave identically (the parity table covers them). Codex rated this HIGH because an
  unrelated value class member changes persisted tags of the other members; the triage keeps the mechanism but rates it
  a nit, because an `Iterable` whose entry points disagree violates the `Spliterator` contract of the `Iterable`.

### F-02 Bridge methods

- `Resolver.kt:107`: `if (method.isBridge) { continue }`; core scans bridges (`Core.java:121`).
- Probe: a Java class extending a Kotlin value class holder and a subclass with a covariant override
  `String next()` tagged `@EventTag(key = "next")`, whose body counts calls: `kotlin: [..., Tag[key=next, value=cn2],
  Tag[key=next, value=cn1]]`, `core: [..., Tag[key=next, value=cn5], Tag[key=next, value=cn4], Tag[key=next,
  value=cn3]]`. Core invokes the override, its bridge and the superclass declaration; the Kotlin path skips the bridge.
  For a getter that returns the same value on every call both resolvers give the same set.
- `common/.../ReflectionUtils.java:814-830` (`uniqueByDispatchTarget`, at `BASE`) removes bridges for annotated message
  handlers for the same reason, and the pull request body states "bridge methods aside".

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

### F-04 The second exception type

- `KotlinTagResolutionException.kt:30-31`: `class KotlinTagResolutionException internal constructor(...) :
  RuntimeException(message, cause)`. Core's constructors are private (`Core.java:252-258`). Nothing in the framework
  catches `TagResolutionException` (the throw sites are the only references at `BASE`).
- The probes of F-03 and F-05 show both types for the same registered resolver, depending on whether another member of
  the payload is a value class.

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

### F-07 Repeated core logic, two paths and the hook

- Duplicated: getter name stripping `Resolver.kt:215-222` = `Core.java:218-233`; key defaults and expansion
  `Resolver.kt:238-260` = `Core.java:163-193`; the validity check folded into `return null` (`Resolver.kt:112-113`).
  The delegate path is `Resolver.kt:86` and `:118`; `ResolvedByTestSubject` (`ResolverTest.kt:230-238`) exists to force
  the Kotlin path in tests.
- The maintainer in #5328 asked for a contained Kotlin-specific resolver and wrote that "some other hierarchy might be
  nice"; the body's "Alternatives in core" paragraph offers the hook. No change without the maintainers' answer.

### F-08 "Inspected once"

- `Resolver.kt:64` (KDoc): "The tagged members of a payload type are inspected once through `kotlin-reflect`".
  `computeValue` (`Resolver.kt:80-82`) throws for a rejected type, and `ClassValue` stores no exception, so the next
  `resolve` inspects it again. Probe: `PROBE cost ns/resolve rejected=8553 supported=1162`.
- Core's KDoc has the same wording for supported types ("inspected once per payload type").

### F-09 Validation order and the `box-impl` lookup

- Fields are mapped first (`Resolver.kt:98-103`), methods are validated afterwards (`:112-113`). Probe, a Kotlin payload
  with the companion field of F-05 and `@EventTag fun withParameter(value: String)`: `kotlin: THROWS
  KotlinTagResolutionException: ...the tagged member KIND ... is not one of them`, `core: THROWS
  AnnotationBasedTagResolver$TagResolutionException: The @EventTag annotated method [...withParameter(java.lang.String)]
  should not contain any parameters ...`. The KDoc (`Resolver.kt:69-71`) says an invalid tagged method fails with core's
  exception.
- `Resolver.kt:169` (`declaredMethods.single`) and `:182` (`ReflectionUtils.ensureAccessible(boxMethod)`) run in
  `computeValue`, outside the `try` of `tagsFrom`. `box-impl` is `public static final`, so `isAccessible` is false and
  `setAccessible(true)` always runs; it throws `InaccessibleObjectException` only for a value class in a package that a
  module-path application neither exports nor opens. Not probed: the test setup runs on the class path.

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

## Candidate areas

- C1 Size and reviewability (can the table-driven tests shrink without losing coverage): rows F-10 and F-07. The
  tests are 584 of 1156 lines, mostly fixtures and expected tags of real cases. Both reviews find only about 30 to 55
  lines that can go without losing a tested promise (F-10: about 19 lines safe; the rest are optional wiring tests and
  file merges), so the table-driven tests are already close to their floor. The large cut is F-07 (a): about 60 main
  lines and the test scaffolding, a decision for the maintainers, with core API.
- C2 `KotlinTagResolutionException` exists because `TagResolutionException` has private constructors: rows F-04 and
  F-03. Both reviews call the type defensible and name the same alternatives (a constructor or factory in core, or a
  JDK exception); the cost is two types for one registration point (F-03, F-04). The triage keeps it: the body states
  the alternative.
- C3 A payload type with one value class property is resolved entirely by the Kotlin resolver: rows F-07, F-01, F-02,
  F-05 and F-09 (and F-03). The parity table holds for the cases it lists; the divergences are the ones of F-01 (an
  `Iterable` with disagreeing entry points), F-02 (non-idempotent getters through covariant bridges), F-05 (unsupported
  members rejected where core tags them), F-09 (the order of two defects). Neither review found a divergence for an
  ordinary payload.
- C4 Error messages compared with core: rows F-03, F-04 and F-09. For the failures of a getter the messages are equal
  (`Failed to resolve tag from method: <JVM name>`, mangled names included); the invalid-method failures are core's own
  through the delegate (pinned by the test of `same failures as the AnnotationBasedTagResolver ...`); the differences
  are the exception type and cause chain on the Kotlin path (F-03, F-04) and the new rejection message, which has no
  counterpart in core (F-05).

## Not taken up

- C-01 (HIGH) as a blocker: the mechanism is confirmed (F-01) but only for an `Iterable` whose `iterator()` and
  `spliterator()` disagree; rated nit in the triage, not a blocker.
- C-06, the allocation part (a result set per member and per collection on the warm path): not measured by either
  reviewer, and core allocates the same way (`Collectors.toSet()` per member); no change.
- C-04's wrap of the `box-impl` failure: module path only, rolled into F-09.
- Area 4 of Codex, the direct Java call with a `null` event hitting Kotlin's parameter guard instead of core's message:
  outside the Kotlin API contract; the author answered it the same way in earlier rounds (UP-0004).
- R-06's optional cuts of the configurer test and the Java fixture files, and the default configuration test (Codex
  C-10 also asks to drop its exact-class assertion): kept (F-10). The `axon-messaging` test jar dependency: justified by
  the upstream `CLAUDE.md` rule, no finding.
- Duplicates: R-03 and C-01's tail are F-07; R-04 and C-05 are F-04; R-05 and C-06 are F-08; R-08 and C-10 are F-12;
  R-06 and C-09 are F-10.

## Decision requested

Recommended option: fix-selected

Recommended to fix: F-03, F-06, F-11, F-12. All four are small, none needs a new public type, and none depends on the
maintainers: F-06 (functions boxed like properties, +2 main lines, KDoc and guide shorter, one keyless row), F-03 (read
through core's reflection helpers, about -3 to -6 main lines, one assertion on the cause), F-11 (wording and a tracing
sentence, about -6 doc lines, no code), F-12 (`@Nested` grouping and fragment KDoc, about 0 lines). F-08 is covered by
F-11. Together: about -10 to -15 lines overall (main about -3 to -6 +2, docs and KDoc about -8, tests about +4 to +6),
no test removed, test count 36 to 37, one body edit (the "functions" half of the bullet on every other supported
member, and the test count) and one behaviour change (tagged functions returning a value class). Fixing all twelve
rows would add the Java and test lines of F-01, F-02 and F-09 (about +45 to +75 lines) and remove about 19 test lines
(F-10), against recommendations to keep them.
