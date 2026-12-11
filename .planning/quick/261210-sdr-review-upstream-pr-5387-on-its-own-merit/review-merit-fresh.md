# Review of AxonIQ/AxonFramework#5387 at 96d45932 (base a43b1e85)

Paths below are relative to the clone and refer to `HEAD` unless marked `BASE`. Short names used throughout:
- `Resolver.kt` = `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt`
- `ResolverTest.kt` = `extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt`
- `Core.java` = `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java` at `BASE`

**Probe.** I extracted `HEAD` into a scratch copy, added a `ProbeTest.kt` and ran `./mvnw -B -q -pl extensions/kotlin/kotlin -am test -Dtest='ProbeTest,AnnotationBasedKotlinTagResolverTest'` on JDK 21. The PR's 36 tests passed, and so did the probe. I then deleted the copy; the clone is unchanged (`git status` is clean). The probe output is quoted in the findings that depend on it.

## Findings

### R-01: tagged functions that return a value class still get the bug this resolver fixes (minor, areas 3 and 5)
- **Evidence.** `Resolver.kt:50-52` and the docs say "This applies to properties only: a tagged function that returns a value class … [is] tagged as with `AnnotationBasedTagResolver`". `kotlinPropertyOf` returns `null` for functions (`Resolver.kt:203-212`), so neither boxing nor renaming happens.
- **Probe.** For `class ProbeFunction { @EventTag fun course(): CourseId = … }`:
  - both resolvers: `[Tag[key=course-27f304c, value=0190a3c4-…]]`
  - the JVM method is `course-27f304c:java.util.UUID`

  So a function gives the mangled key and the unboxed value, the same symptom as #5328. The test pins this as intended: `ResolverTest.kt:428-432` expects `Tag.of("course", courseId().uuid.toString())`.
- **Why it matters.** A maintainer will ask why a "Kotlin value class" resolver leaves this half of the problem in place. It also means a later fix will change stored tags a second time for users who have already switched.
- **Proposed change.** Add a function branch to `TaggedMember.of`. Find the `KFunction` with `javaMethod == member`. If its `returnType` classifier is a value class, box through `box-impl` when `method.returnType` equals the `box-impl` parameter type. When the JVM name contains `-`, key by `KFunction.name`.
- **Effect.** About +6 lines in main. The function case moves from the "same tags" table to the value-class table (net 0 tests). Behaviour: functions are also tagged with the value class text. No API change. Docs and KDoc lose one limitation sentence each.

### R-02: tagged companion members are rejected although core handles them (minor, areas 3 and 4)
- **Evidence.** `Resolver.kt:203-211` throws for any tagged member of a Kotlin class that is not a declared property or function, "whatever its type" (KDoc lines 65-68). The check runs while members are collected (`Resolver.kt:96-117`), before the `differsFromDefault` decision. So it also hits payloads that have no value class property at all, which the description says are "resolved by core as a whole".
- **Probe.** Neither payload below has a value class property:
  - `class P(@field:EventTag val name: String) { companion object { @JvmField @EventTag(key="kind") val KIND = "k" } }`
    - Kotlin resolver: `KotlinTagResolutionException: … the tagged member KIND … is not one of them`
    - core: `[Tag[key=kind, value=k], Tag[key=name, value=n]]`
  - The same with a `@JvmStatic @EventTag fun kind()` in the companion: Kotlin resolver throws, core gives both tags.

  Opting in therefore breaks appends of payloads that work today, and, as the CodeRabbit architecture comment noted, also tracing with tag enrichment.
- **Proposed change.**
  - For a field, also search `kotlinClass.companionObject?.declaredMemberProperties` for `javaField == member`. The static backing field in the outer class maps to the companion property, so value class companion properties get boxed too.
  - For every other unmatched member (for example `@JvmStatic` methods), return `null` and read the member as core does instead of throwing.
- **Effect.** About ±0 lines in main. Removes the rejection test (`ResolverTest.kt:191-204`, -14 lines, replaced by one table case), the `CompanionCourse` fixture, and two sentences each from the KDoc and docs. Behaviour: parity with core for these payloads. `KotlinTagResolutionException` is then only used for read failures (see R-04).

### R-03: Tag building is duplicated, and payloads take two different paths (minor, area 3)
- **Duplication.** The Kotlin resolver re-implements these core parts:
  - getter name stripping: `Resolver.kt:215-222` = `Core.java:218-233`
  - key defaults and expansion of `Iterable` and `Map`: `Resolver.kt:238-260` = `Core.java:163-193`
  - the method validity check, folded into `return null`: `Resolver.kt:112-113`

  About 40 lines must now track core by hand. Any later core change (a new expansion rule, a key rule, a fix to `toLowerCase()`, which depends on the default locale) silently diverges. The parity table (`ResolverTest.kt:92-101`) only catches drift for the cases it lists.
- **Two paths.** A type is handled either by the delegate (`Resolver.kt:86`, `:118`) or by its own code. That split is why the tests need `ResolvedByTestSubject` (`ResolverTest.kt:230-238`), a base class whose only job is to force the Kotlin path. It is also why failures come in two exception types (R-04).
- **Options.**
  - (a) Ask the maintainers for the `protected` hook in `AnnotationBasedTagResolver` that the PR body already offers: member value and default name per member. smcvb wrote "some other hierarchy might be nice". This removes about 60 lines of main code and the `ResolvedByTestSubject` scaffolding, with zero behaviour change in core.
  - (b) Keep everything in the module but drop the delegate path. Always resolve in the Kotlin code and replicate the two `assertValidTagMethod` messages (+6 lines). This removes the `delegate` field, the `null` return, `differsFromDefault` and `ResolvedByTestSubject` (about -15 lines main, -10 test). It also makes failures uniform.
- **Recommendation.** Raise (a) explicitly with the maintainers before merge, since it decides the shape of the code. Fall back to (b) only if they decline.

### R-04: Failures come in two exception types with different cause chains (minor, areas 2 and 4)
- **Probe.**
  - Throwing getter, payload without a value class property: `AnnotationBasedTagResolver$TagResolutionException: Failed to resolve tag from method: getFailing <- IllegalStateException: Unable to access method for invocation. <- InvocationTargetException <- IllegalStateException: not available`. This is identical to core.
  - The same getter on a payload with a value class property: `KotlinTagResolutionException: Failed to resolve tag from method: getFailing <- IllegalStateException: not available` (unwrapped at `Resolver.kt:149`).
- **Why it matters.** A user's `catch` or log filter must know both types, and which one fires depends on whether some other member of the payload is a value class. Nothing in the framework catches `TagResolutionException` (`git grep` at `BASE` finds only the throw sites), so the new type mainly exists for this asymmetry. The message parity is good (same text, member named).
- **Alternatives for the new public type, with costs:**
  - (i) Keep `KotlinTagResolutionException`: +1 public type.
  - (ii) Ask core for `protected` constructors on `TagResolutionException` (two lines in core, no behaviour change), and make `KotlinTagResolutionException` extend it or drop it. One `catch` type then covers both resolvers.
  - (iii) Throw a JDK type such as `IllegalStateException`: no new API, but callers lose a distinguishing type.
- **Proposed change.** (ii), together with R-03 (a) or (b). Separately, keep core's cause chain (do not unwrap at line 149) so stack traces read the same in both resolvers.
- **Effect.** -32 lines (the exception file) if the type is dropped, or about ±0 if it extends core's. No behaviour change apart from the exception type.

### R-05: Rejected payload types are re-inspected on every event (nit, area 6)
- **Evidence.** The exception from `computeValue` (`Resolver.kt:80-82`) is not cached by `ClassValue`. Every `resolve` of such a type re-runs kotlin-reflect, which contradicts "inspected once through `kotlin-reflect`" (KDoc line 64).
- **Probe.** About 14.9 µs per resolve for the rejected type against about 3.3 µs for a supported value class payload.
- **Proposed change.** It goes away with R-02. Otherwise, cache the failure (for example, store a throwing `TaggedMember`).
- **Effect.** About +3 lines, or 0 with R-02.

### R-06: Some tests could be cut without losing a tested promise (nit, area 1)
- **Value class key test.** `ResolverTest.kt:150-161` ("a value class getter without a key is keyed by the property name …") repeats keys the value class table already asserts exactly: `onGetterWithoutKey` at `:537-545` and `seats`/`comment` at `:562-567`. Its only extra is pinning core's mangled keys, which `isNotEqualTo` at `:147` already covers. Drop it: -12 lines, -1 test.
- **Default-configuration test.** `ResolverTest.kt:75-90` tests core's default configuration and core's bug, not this class. Drop it: -16 lines, -1 test.
- **Configurer test.** The end-to-end configurer test (`:59-73`) plus `sourcedEventIdentifiers` (`:215-225`) proves only core's `EventStore` and `Tag` equality. Registration is already compiled in the docs sample. It could also go (-27 lines, 6 imports), but this is optional because some maintainers like one wiring test.
- **Keep the test-jar dependency.** The upstream `CLAUDE.md` requires "Always create sample events using EventTestUtils", which justifies the `axon-messaging` test-jar in `pom.xml:53-59`.
- **Java fixtures.** The two files could be nested static classes in one file (-about 15 lines of license and header). Optional.
- **Total.** About -30 to -55 test lines without a lost promise. R-02 and R-03 remove more.

### R-07: The docs section is denser than a reference page needs (nit, area 7)
- **Evidence.** `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc` (new section, its first paragraph is 10 sentences) restates KDoc-level detail: standard library classes, `null` over a nullable underlying type, which exception type surfaces on which path, and the support matrix.
- **Proposed change.** Keep the problem, the example, registration and the IMPORTANT migration block. Move the exception and support details to KDoc, or drop them with R-02 and R-04.
- **Effect.** About -6 to -8 doc lines. No behaviour change.

### R-08: Upstream conventions: the test file has no `@Nested` grouping and one KDoc uses sentence style (nit, area 7)
- **`@Nested`.** Upstream `CLAUDE.md` ("Test Guidelines"): "Always use JUnit5 @Nested classes to group logically connected tests cases". `ResolverTest.kt` is flat. Group the tests, for example into wiring, parity, value classes and failures (±0 lines).
- **KDoc tag style.** `KotlinTagResolutionException.kt:26-27` uses `@param message The message describing the failure.` Upstream requires fragment style ("the message describing the failure"). Two-line fix.
- **Commit messages.** These follow the `[#5328] Subject` / body / "Refers to" convention.

## Overall view per area

1. **Size.** 1156 lines against an issue that estimated "about 25" is the main reviewability problem. Roughly 50 test lines (R-06) and some doc lines (R-07) can go without losing a promise. The larger cut comes only from R-03 (a), the core hook, which removes about 60 main lines and the test scaffolding.
2. **Exception type.** The new public type is defensible given core's private constructors. Its real cost is two exception types per resolver (R-04). Two lines in core (`protected` constructors) are the cleaner option.
3. **Design.** Resolving a whole type when one member needs Kotlin handling is correct in behaviour: the parity table holds, and the probe matched core everywhere except where intended. It does duplicate about 40 lines of core logic and creates a second path (R-03). Two scope choices are questionable: functions are left unfixed (R-01), and companion members are rejected even on unaffected types (R-02).
4. **Failure behaviour.** Messages match core. The exception type and cause chain depend on the payload (R-04). Payloads that core resolves can now fail after opt-in (R-02).
5. **Correctness.** No issue for the value class handling itself. The probe confirmed:
   - boxing and nullable `Box<String>?`/`Box<String?>?` (field type is `Box`, so no double boxing)
   - value class over a value class, generic and `UInt`/`Duration`
   - unmangling of getter keys
   - bridge skipping (the generic override `getId:Object` is `bridge=true` with the annotation copied, and the mangled getter carries it too)
   - `$delegate` exclusion, Java payloads, `Iterable`/`Map`, `null`

   The claims hold, except "inspected once" for rejected types (R-05) and the function limitation, which is documented but questionable (R-01).
6. **Caching and threads.** `ClassValue` holds only `Member`/`Method` objects and lambdas, not the resolver or `KProperty`, the same pattern as core. Concurrent computation is harmless, and nothing blocks class unloading. The per-event path uses Java reflection only. One nit (R-05).
7. **API, docs and conventions.** The API is small (one final class and one exception with an `internal` constructor), and `@since 5.5.0` matches the milestone. The docs are accurate (the anchors exist, the samples compile in `_samples-kotlin`) but dense (R-07). The test-jar dependency is justified by the upstream rules. Two convention nits (R-08).
8. **Other.** The PR states it was "prepared with an AI coding agent", and smcvb said he would not promise to sign off on LLM output. A smaller diff (R-03 (a) or (b), R-06) will matter more for acceptance than any single defect. No other blocker.

## Verdict
No correctness defect blocks approval. What a maintainer is likely to hold it on:
- the design question in R-03: duplicating core versus a small `protected` hook, together with the exception type in R-04
- the scope choices in R-01 (functions left unfixed) and R-02 (companion members rejected)
- overall size

These should be settled with the maintainers before merge.
