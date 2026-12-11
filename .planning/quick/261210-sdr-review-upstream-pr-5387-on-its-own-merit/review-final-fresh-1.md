## Findings

**F-01 (minor, check 1).** Commit `c69b7d6` ("Support tags on companion object members") says in its message: "The tests of companion members and of a function sharing the JVM name of a value class getter fail without the change." Only the first half is true.
- Probe: I took the commit's tree and restored only the main code of `c69b7d6^`. Three tests failed: "same tags" [11] (`CompanionMembers`), value class [14] (`CompanionCourse`) and the enum-entry message test. The `SharedJvmName` row passed without the fix.
- A second probe at `HEAD` dropped only `returnType == method.returnType` from `hasSignatureOf` (`AnnotationBasedKotlinTagResolver.kt:233`). Exactly "same tags" [12] = `SharedJvmName` failed.
- So that test guards the signature matching that this same commit introduces; it is not a regression test for the old code.
- Also, the body has a broken wrap: a 25-character line "property of a value class" between lines of about 70.
- Proposed wording: "The tests of companion members fail without the change; the test of a function sharing the JVM name of a value class getter guards the comparison of return types." Rewrap the paragraph.

**F-02 (minor, check 2).** `draft-comment-5387.md:7-8` says: "A single-pass `Iterable` tagged with two keys then yields tags for the first key only". That is only one of two outcomes. I probed `HEAD` with a payload that the Kotlin resolver resolves itself, with `@field:EventTag(key="k1") @field:EventTag(key="k2")` on two kinds of `Iterable`:
- one reusing a single iterator: `[k1=a, k1=b]`
- one built as `Iterable { stream.iterator() }`: `THROWS KotlinTagResolutionException ... cause IllegalStateException: stream has already been operated upon or closed`

The body of #5392 itself says "only the first key did, or the resolution failed".

Proposed wording: "A single-pass `Iterable` tagged with two keys then yields tags for the first key only, or fails to resolve, where core traverses it once for all keys."

**F-03 (minor, check 2).** `draft-comment-5387.md:10-12` says: "In a module that does not open the payload's package to Axon, … then fails to resolve". That is too broad.
- `ReflectionUtils.ensureAccessible` (BASE `common/.../ReflectionUtils.java:187-191`) calls `setAccessible(true)` on the final method of a public class.
- That call succeeds when the package is exported, even if it is not opened. So the failure needs a package that is neither exported nor opened, or a non-public class.
- Core at H5392 says exactly that in the Javadoc of `preferredReadMember` (`AnnotationBasedTagResolver.java:183-186`): "a class of a package that is neither exported nor opened".
- Proposed wording: "In a module that neither exports nor opens the payload's package to Axon, …"

**F-04 (minor, check 2).** "it would differ from core for those payload types in three points" (`draft-comment-5387.md:5`) is incomplete. The Kotlin resolver also reads a tagged record component through its field and through its tagged explicit accessor separately.
- Probe at `HEAD`: a Java record `ProbeRecord(@EventTag String courseId) implements HasDefaultCourse` (a Kotlin interface with a tagged default value class getter), whose explicit `@EventTag` accessor returns `courseId.toUpperCase()`. The Kotlin resolver gives `courseId=c-1`, `courseId=C-1` and `defaultCourse=course_…`.
- At H5392, `targetOf` (`AnnotationBasedTagResolver.java:168-180`) groups the field under the accessor and reads it once, so core gives only `courseId=C-1`. This is the first behaviour change listed in the body of #5392.
- Proposed change: add a bullet "- It reads the field and the tagged explicit accessor of a record component separately, where core reads the accessor once for both; this concerns a Java record that takes a value class member from a Kotlin interface." Alternatively, drop the count: "in these points:".

**F-05 (nit, check 6).** "this pull request depends on #5392" (`draft-comment-5387.md:1`) reads like a merge dependency. #5387 works without #5392; only its adaptation waits for the decision. Proposed wording: "@smcvb, #5392, which changes how `AnnotationBasedTagResolver` reads tagged members, affects this pull request."

**F-06 (nit, check 5).** The subject of `1cde80d` is 75 characters, the only one over 72. Optional: "[#5328] Traverse Iterable and Map values like AnnotationBasedTagResolver".

**F-07 (nit, check 5).** `AnnotationBasedKotlinTagResolver.kt:224-230` casts `member as Method` twice in the else branch. Optional: `when (member) { is Field -> …; is Method -> …; else -> null }`.

## Overall view per check

1. **Commits.** All four fix commits are correct and minimal for their messages. Each test fails when only the main code is reverted at its own commit:
   - `f3550b4`: the 2 failure rows.
   - `c69b7d6`: 3 tests, but not the `SharedJvmName` one (F-01).
   - `abdc753`: the `TaggedFunctions` row.
   - `1cde80d`: the `Traversal` row.

   `20eeb10` changes no assertion; the only difference is the rewrap of one message string. At `HEAD`: 39 tests pass on JDK 21 and on JDK 25. I did not re-run the full multi-module `verify` that the body's verification list claims.
2. **Truth of the texts.**
   - Every statement of the body edit holds at `HEAD`, against core at BASE where it compares. This includes the 39 tests in four nested groups, the `spliterator()`/`stream()` traversal, the companion members and the reading through `ReflectionUtils.getMemberValue`.
   - The new reference-guide sentence about tracing matches `TracingEventTagsHandlerEnhancerDefinition`.
   - Points 2 and 3 of the #5387 comment hold, with point 3 narrowed (F-03). Point 1 needs F-02, and the count needs F-04.
   - The hook question fits H5392. The default key there is computed per declaration (`field.getName()` and `getMemberIdentifierName(method)`, lines 129 and 139), and the value is read once per group through one member (line 207). So `defaultKeyOf(Member)` and `readValue(Member, Object)` are the two points the Kotlin resolver would override.
   - The comment on #5392 is accurate.
3. **Body edit scope.** The edit changes exactly the statements that the new commits made untrue or incomplete: functions, companion members, traversal, reading, the test count, and the key change for functions. Nothing else changes, and every behaviour change of the new commits is covered. The change in the cause chain of a failure is covered implicitly by "as in core".
4. **Form of the comments.** Both comments start with `@smcvb`, who is the deciding maintainer (he chose the Kotlin-specific resolver in #5328 and answered in #5372). Both end with the disclosure line as their own paragraph. All lines are at most 120 columns and read correctly once joined. Code names are in code spans, and there are no outside links. The body keeps the live body's lines and disclosure.
5. **Conventions.** `[#5328]` subjects, given/when/then, `@Nested` groups and fragment-style tags all match the upstream guidelines. Only the nits F-01 (wrap), F-06 and F-07 remain.
6. **Anything else.** Nothing beyond F-05.

**Verdict:** nothing is a blocker, but I'd fix the false test claim in the `c69b7d6` message (F-01) and the three inaccurate statements in the #5387 comment (F-02 to F-04) before publishing.

My probe copy is deleted and no process is left running. The probe logs are in `<scratch>`: `rev-<commit>.log`, `probe1.log`, `probeA.log` and `jdk25.log`.
