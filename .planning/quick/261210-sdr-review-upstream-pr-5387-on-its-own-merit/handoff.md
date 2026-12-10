# Handoff: fixes of AxonIQ/AxonFramework#5387 (261210-sdr, Task 2)

Names as in the plan's `## Names`: `<C>` the upstream clone, `<W>` the branch worktree, `<X>` and `<Q>` the helper
worktrees, `<E>` the evidence directory, `<R>` the parent directory of `<W>` (new scripts in `<R>/scripts`), `<S>` the
261208-syf script directory. `BASE` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, `PUB` =
`96d45932073b1af27d1d5b7207a0b668d72dbc24`. Every evidence log named below lives in `<E>`, starts with `HEAD=<full SHA>`
and `UPSTREAM=<UP_MAIN>` and ends with `exit <n>`.

## Author decision (2026-12-10)

```text
fix-selected: F-03, F-05, F-06, F-10, F-11, F-12

Details of the selection (the orchestrator's recommendation, accepted by the author):
- F-05 is fixed with option (b), not (a): support companion object members instead of rejecting them. For a tagged field of a Kotlin class that is not a declared member property, also look it up among `companionObject?.declaredMemberProperties` (`javaField == member`), so a companion property of a value class type is boxed and keyed like any property; for a tagged method that is not a declared member function or property getter, also look it up among the companion object's functions and properties (a `@JvmStatic` function or property getter); only a member that is still unmatched is rejected as before. Payloads without a value class member then resolve exactly as with core again. Docs, KDoc and the rejection test change accordingly.
- F-06: tagged functions returning a value class are boxed and keyed like properties.
- F-10: drop the key test (`ResolverTest.kt:150-161`) and the class KDoc of the test (`:47-53`).
- F-11 includes the wording of F-08 ("a supported payload type is inspected once").
- F-03 and F-12 as in FINDINGS.md.
All other rows stay as they are.
```

More than four findings are approved, so part 1 ends after step D and a continuation runs step E (plan, Execution
split, step 3).

## Start (2026-12-10)

- `<E>/refs-before-sdr.txt` was written before anything touched `<C>`: 264 `ref` lines (`for-each-ref`: local branches,
  remote-tracking refs, tags; no stash) and 13 `worktree` lines (the main working tree first).
  `refs/remotes/upstream/main` is `0640e63a643778973e00108e7d91ba65c35de070` (stale, not fetched), the branch and the
  fork branch are at `PUB`.
- #5387 read with GET at 2026-12-10T14:40Z: open, not a draft, head `96d45932073b1af27d1d5b7207a0b668d72dbc24` (`PUB`),
  `REVIEW_REQUIRED`, last update 2026-12-08T14:37:42Z.
- `<W>` was clean at `PUB`.
- Precondition: the Docker engine (colima) was not running; the executor started it with `colima start` (its saved
  profile, no option) for the Qodana gate, a local and reversible step. The CodeRabbit pin resolved
  (`MISE_ENV=upstream mise which coderabbit`, 0.9.7) and `codex login status` succeeded.
- Scripts in `<R>/scripts`: `refs-sdr.sh` (refs and worktrees, steps A and H), `sync-sdr.sh` (step A), `g-sdr.sh` (from
  `<S>/g-syf.sh`: `PUB` as the start of the commit loop, logs `verify-j21-sdr.log`, `test-j25-sdr.log` and
  `commit-sdr-<n>.log`), `fmt-sdr.sh` (from `fmt-syf.sh`, log `format-sdr.log`), `qodana-sdr.sh` (from `qodana.sh`),
  `cov-sdr.sh` (JaCoCo of the test class, steps B and D) and `cr-run16-sdr.sh` (from `cr-run15.sh`, for step E). Every
  copy writes `UPSTREAM=<UP_MAIN>` with the value below instead of reading the stale local `upstream/main`.

## Sync

UP_MAIN=292888621193010cf31637c2290113b4bc53f31b

Live upstream `main` read through `gh api repos/AxonIQ/AxonFramework/commits/main` at 2026-12-10T14:40Z; commit date
2026-12-10T13:15:10Z. The blobs at `BASE` (`git -C <W> rev-parse BASE:<path>`) and at `UP_MAIN`
(`gh api repos/AxonIQ/AxonFramework/contents/<path>?ref=UP_MAIN --jq .sha`) are equal for every compared path
(`<E>/sync-sdr.log`, `result=0`), so `BASE` stays the base of every gate:

| Path | Blob at `BASE` and at `UP_MAIN` |
|------|---------------------------------|
| `common/src/main/java/org/axonframework/common/ReflectionUtils.java` | `1e153314fbc441c10495652e618e288961219b3d` |
| `common/src/main/java/org/axonframework/common/annotation/AnnotationUtils.java` | `4341c6388e3b323b7494367f13a6cc8b522635da` |
| `docs/reference-guide/modules/events/pages/event-publishing.adoc` | `6a7fa625c63235e5ddbde7ce6b99ef9fa740b237` |
| `docs/reference-guide/modules/extensions/examples/extensions/kotlin/eventsourcing/TagResolverExamples.kt` | absent in both |
| `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc` | `a2e2a31189c5ad1a1a5ffa300725b381c123434d` |
| `docs/reference-guide/modules/extensions/pages/kotlin/index.adoc` | `902c713ac3f8917ffe7011c6fc567d85de56f99b` |
| `docs/reference-guide/modules/extensions/pages/kotlin/reflection.adoc` | `dc77e422179d627928f031b66233edcf4b856dff` |
| `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java` | `8c5fe8aa825ced279d18d5cd4c1c10b90f39cd9b` |
| `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/TagResolver.java` | `b4dd2ef84965a9eb7c160881e19aefab3ea50da0` |
| `extensions/kotlin/kotlin/pom.xml` | `fb3e1b171e408fb9f8245c66ddf6d4f25532a2c0` |
| `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt` | absent in both |
| `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt` | absent in both |
| `extensions/kotlin/kotlin/src/test/java/org/axonframework/extension/kotlin/eventsourcing/fixture/JavaChildOfKotlinValueClassHolder.java` | absent in both |
| `extensions/kotlin/kotlin/src/test/java/org/axonframework/extension/kotlin/eventsourcing/fixture/JavaTaggedEvent.java` | absent in both |
| `extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt` | absent in both |
| `extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/tagResolverFixtures.kt` | absent in both |

## Baseline

At `PUB`, `<E>/coverage-sdr-before.log` (`cov-sdr.sh`: the test class with `-Dcoverage` on JDK 21, then
`jacoco:report` of the module with the `jacoco-ut.exec` of the `coverage` profile): 36 tests, 0 failures.
`AnnotationBasedKotlinTagResolver.kt`: lines 85 of 85, branches 102 of 103 (the missed branch is on line 204, the
`member is Method` operand of the rejection check), instructions 742 of 742, methods 20 of 20.
`KotlinTagResolutionException.kt`: lines 2 of 2.

## Fixes

Six new local commits on `B` above `PUB` in `<W>`, one per approved finding, in the order of `FINDINGS.md`; subjects
`[#5328] ...`, bodies wrapped at 72 columns that say how and why and end with `Refers to #5328.` and the
`Co-Authored-By` trailer of the earlier `[#5328]` commits. Nothing is pushed; the fork branch stays at `PUB`.

| Finding | Commit | Subject |
|---------|--------|---------|
| F-03 | `f3550b4b62` | `[#5328] Read tagged members through ReflectionUtils` |
| F-05 | `c1006e0393` | `[#5328] Support tags on companion object members` |
| F-06 | `f55da6da0e` | `[#5328] Box tagged functions that return a value class` |
| F-10 | `3a4aa5bf86` | `[#5328] Drop the test that repeats the value class keys` |
| F-11 (with F-08) | `81976c24f6` | `[#5328] Tighten the documentation of the Kotlin tag resolver` |
| F-12 | `53f80627af` | `[#5328] Group the tag resolver tests and use fragment tag descriptions` |

Three corrections were folded with `git -C <W> commit --fixup=<sha>` and `git -C <W> rebase -i --autosquash PUB`
(sequence editor `true`, the non-interactive form of the plan's `rebase --autosquash PUB`), so the SHAs of the
evidence logs written before a fold are pre-fold SHAs:

1. Into F-05, before F-10 was written: the F-05 replacement of the class KDoc ended mid-line and left a line of 142
   columns; the paragraph was rewrapped (F-05 `4f06093500` became `06513596cf`, F-06 `e8efdb8d90` became
   `c112ae7d4b`).
2. Into F-03, after the first Qodana run of the head `46c55558b7`: Qodana reported `RedundantNullableReturnType` in main
   code (`'memberValue' is always non-null type`, on `val memberValue: Any? = ReflectionUtils.getMemberValue(...)`). The
   value now goes straight into a private `boxed(memberValue: Any?)` function of `TaggedMember`, whose KDoc says that
   the value may be `null` although the signature of `getMemberValue` does not say so.
3. Into F-05, after the same run: Qodana reported `MayBeConstant` in the test fixture (`@JvmField val KIND = "k"` might
   be `const`), a kind outside the accepted set. The fixture became `@JvmField val kinds = listOf("k")`, which cannot be
   `const` and gives the same tag `kind=k` (the `Iterable` expansion). The autosquash stopped with a conflict on this
   fixup, because F-12 moved the surrounding blocks; it was resolved by taking the F-05 version of the test file and
   changing only that fixture line (`<R>/scripts/resolve-fixup-sdr.sh`). The head tree after the fold equals the tree
   before it with both fixups (`git -C <W> diff ORIG_HEAD HEAD` empty).

The logs `red-sdr-F03.log` to `mutation-sdr-F06.log` were written before folds 2 and 3 (`HEAD=` of the commit below
each fix at that time). `red-sdr-PUB.log` repeats the red evidence on the final head: the test class of the head
`53f80627af` against the resolver of `PUB` fails with 4 failures and 2 errors, exactly the defect tests of F-03 (the
two getter rows), F-05 (the enum entry test and the two companion rows) and F-06 (the function row). Reverting only the
fix of F-03, F-05 or F-06 restores the resolver code of that finding's parent, so the mutation evidence holds for the
folded code too; the gates below all ran on the final head.

### Evidence (`<E>`, test class on JDK 21, `<R>/scripts/t-sdr.sh` and `mut-sdr.sh`)

Each red log ran the new test with the resolver of the commit below the fix; each mutation log reverted only the main
source file of the fix to that commit (`git -C <W> checkout -- <file>`), kept the new test, and restored the fix.

| Finding | Red | Green | Mutation |
|---------|-----|-------|----------|
| F-03 | `red-sdr-F03.log`: 36 tests, 2 failures (`a failing member is named in the failure`, the two getter rows: immediate cause `not available` instead of `Unable to access method for invocation.`) | `green-sdr-F03.log`: 36, 0 | `mutation-sdr-F03.log`: 36, the same 2 failures |
| F-05 | `red-sdr-F05.log`: 38 tests, 1 failure (enum entry message) and 2 errors (the companion rows of the parity and value class tables throw the old rejection) | `green-sdr-F05.log`: 38, 0 | `mutation-sdr-F05.log`: 38, the same 1 failure and 2 errors |
| F-06 | `red-sdr-F06.log`: 38 tests, 1 failure (the function row of the value class table) | `green-sdr-F06.log`: 38, 0 | `mutation-sdr-F06.log`: 38, the same failure |
| F-10 | (test reduction, see `## Test mapping`) | `coverage-sdr-F10.log`: 37, 0 | n/a |
| F-11 | (texts only) | `green-sdr-F11.log`: 37, 0 | n/a |
| F-12 | (grouping and KDoc tags only) | `green-sdr-F12.log`: 37, 0 | n/a |

### Implementation decisions

- F-03: the member value and its JVM type are read through `ReflectionUtils.getMemberValue` and `getMemberValueType`;
  the `read` closure and the two `of(Field)` and `of(Method)` overloads are gone, so `TaggedMember.of(member, keys)` is
  one function. The value goes into a private `boxed(memberValue: Any?)` (after fold 2 below), because
  `getMemberValue` is `@NullMarked` and Kotlin types its result as non-null although a field or getter can hold
  `null`. No unwrap is kept for `box-impl`
  (FINDINGS proposed one): a probe with a value class whose `init` block rejects the value showed that `box-impl` does
  not run the `init` block (it calls the private constructor that only stores the value), so it cannot throw for a
  value that the JVM member holds, and an unwrap would be an untested branch. The failure test gained a
  `causeMessage` column (`Unable to access method for invocation.` for the two getter rows, `not printable` for the
  `toString()` row).
- F-05 (option b, as the author chose): a member is looked up in the declaring class and then in its companion object
  (`companionObject?.declaredCallableOf(member)`). A field matches a property by `javaField == member` (a companion
  property's backing field, `@JvmField` and `const val` are static fields of the outer class). A method matches a
  property getter or a function by JVM name and parameter types, because the static method that `@JvmStatic` creates
  in the outer class is not the companion's method that `javaMethod` and `javaGetter` return (probe:
  `WithCompanion$Companion.kind()` against the static `WithCompanion.kind()`). The same signature match is used for the
  declaring class itself, where it finds the same method as identity did. The still unmatched member of the rejection
  test is an enum entry (`enum class TaggedEntry { @EventTag ENTRY }`): an enum entry is a static field that is neither
  a property nor a companion member. A `@JvmOverloads` copy was considered and rejected as an example, because its
  sibling with parameters is an invalid tagged method, so the payload goes to core before the rejection. The rejection
  message now reads "supports tags on the properties and functions of a payload class, its supertypes and their
  companion objects only, but the tagged member <name> of <class> is not one of them". Tests: a parity row with a
  companion `@JvmField`, `const val` and `@JvmStatic` function (no value class member, so resolved by core as a whole),
  and a value class row with a companion property (backing field) and a `@JvmStatic` getter of a value class type.
- F-06: `kotlinPropertyOf` became `kotlinCallableOf`, which returns the `KCallable` of the member, so a function
  returning a value class is boxed like a property. A mangled function tagged without a key is keyed by its Kotlin name
  with core's getter rule applied (`memberIdentifierName`, which now takes a name), so the key is the one core gives
  without the hash: `getMainCourse-<hash>` is keyed `mainCourse`, like core keys an unmangled `getMainCourse()`. A
  mangled getter keeps the property name as before. The `TaggedFunction` parity row moved to the value class table as
  `TaggedFunctions` with a keyed and a keyless function; the table's test is renamed to
  `value class properties and functions are tagged with the text of the value class`.
- F-10: the test class KDoc keeps its first line, "Test class validating the [AnnotationBasedKotlinTagResolver].",
  because upstream test classes open with that sentence; only the part that repeated the production KDoc is gone
  (FINDINGS counted the whole 7-line block, so the cut is 18 lines instead of 19).
- F-11: the guide states the key change as "keys such a getter by the property name", gains a paragraph break between
  the rule and the supported members with their failures, drops the standard library sentence of the first paragraph
  (the migration block names `UInt` and `Duration`), says "without value class members" (functions count since F-06),
  and adds "Either exception is thrown wherever tags are resolved: when an event is appended and, while event tags are
  added to tracing spans, when an event handler handles a stored event."
  (`TracingEventTagsHandlerEnhancerDefinition` resolves tags before the handler runs). The KDoc says "A supported
  payload type is inspected once" (F-08) and "without a value class member".
- F-12: four `@Nested inner class`es (`Registration`, `SameAsAnnotationBasedTagResolver`, `ValueClasses`, `Failures`);
  the three with parameterized tests carry `@TestInstance(TestInstance.Lifecycle.PER_CLASS)`, so their argument
  factories are regular member functions next to their tests (JUnit's documented way for Kotlin; an inner class has no
  companion object). Shared fixtures, `courseId()` and `case()` stay in the outer class. `KotlinTagResolutionException`
  and the `@throws` of `kotlinCallableOf` use fragment style. The diff is mostly indentation (`git diff -w` is small).

## Test mapping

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

## Behaviour and API changes for the body edit

For part 2 (step F decides the body edit against the live body). No public API changes:
`AnnotationBasedKotlinTagResolver` and `KotlinTagResolutionException` keep their signatures and the exception keeps its
`internal` constructor.

- F-03: on the payloads the Kotlin resolver resolves itself, a read failure is now caused by
  `IllegalStateException("Unable to access method for invocation.")`, which wraps the `InvocationTargetException` of the
  getter, as with `AnnotationBasedTagResolver`; before, the getter's own exception was the direct cause. The message
  is unchanged.
- F-05: tags on companion object members (`@JvmField`, `const val`, the backing field of a companion property, a
  `@JvmStatic` function or getter) are supported; a companion property of a value class type is boxed and keyed like
  any property; a payload without value class members resolves as with core. Only a tagged member that is neither a
  property nor a function of the class, its supertypes or their companion objects (such as an enum entry) is
  rejected, with the message "... supports tags on the properties and functions of a payload class, its supertypes
  and their companion objects only, but the tagged member <name> of <class> is not one of them". The body's list of
  rejected members shrinks accordingly.
- F-06: a tagged function that returns a value class is tagged with the `toString()` of the value class and, without a
  key, keyed as if its name were not mangled (`course-<hash>` becomes `course`, `getMainCourse-<hash>` becomes
  `mainCourse`). A body statement that functions are tagged as with core no longer holds.
- F-10, F-11, F-12: no behaviour change. The test class has 37 tests (36 at `PUB`) in four `@Nested` groups.

## Gates

NEW_COMMITS=6
GATES=green

All on the final head `53f80627afca8ccf15df3ca6e5302af2050e3426`, against
`UPSTREAM=292888621193010cf31637c2290113b4bc53f31b` (the live upstream `main` of `## Sync`); scripts in `<R>/scripts`,
logs in `<E>`:

- `verify` on JDK 21 (`g-sdr.sh`, `-pl
  common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`):
  `verify-j21-sdr.log`, `exit 0`; 8147 tests, 0 failures, 0 errors, 682 skipped (8146 at `PUB`: the resolver class has
  one test more); `You have 0 Checkstyle violations` in all 13 modules.
- The test class on Temurin 25 (`test-j25-sdr.log`, `exit 0`): 37 tests, 0 failures (36 at `PUB`).
- Commit-alone builds in `<X>` with `-DskipTests` (`commit-sdr-1.log` to `commit-sdr-6.log`, one per new commit in
  order, `HEAD=` of each commit): all `exit 0`; `<X>` is back at `BASE`.
- Line width: no Kotlin line over 120 columns in any file of any new commit (`width-sdr.sh`).
- IntelliJ formatter with `axon_code_style.xml` (`fmt-sdr.sh`, `format-sdr.log`): the two Java fixtures "Formatted
  well", the module `pom.xml` "Needs reformatting" (the known line 18, unchanged since `PUB`, where `format-syf.log`
  shows the same); the new commits change no Java or XML file.
- Qodana (`qodana-gates-sdr.sh`, image `jetbrains/qodana-jvm-community:2026.3` pinned by digest, the committed
  `Project_Default.xml`, `--diff-start=BASE`, no suppression, no baseline): the probe commit `bcca89727a` (detached in
  `<Q>` on the head, an unused private function `qodanaProbeUnused` in the test class) was reported twice
  (`UnusedSymbol`, `SameReturnValue`; `qodana-probe-sdr.log`), then `<Q>` returned to the head and the head run
  (`qodana-sdr.log`, `qodana-sdr.sarif.json`) found 64 problems against 59 at `PUB` (`qodana-syf.sarif.json`):
  `UnusedSymbol` 38, `unused` 18, `SameReturnValue` 6, `FieldCanBeLocal` 1, `EmptyMethod` 1; no kind outside the
  accepted set, none in main code. The six new ones are test fixtures that only reflection reads, all in
  `AnnotationBasedKotlinTagResolverTest.kt`: `CompanionMembers.region()` (`UnusedSymbol` and `SameReturnValue`, line
  601), `CompanionMembers.kinds` (594), `CompanionMembers.VERSION` (597), `CompanionCourse.staticCourse` (613),
  `TaggedFunctions.getMainCourse()` (557); one is gone (`CompanionCourse.sharedCourse`, now read by a test row). The
  first head run, on `46c55558b7`, had found 65 problems with two outside the accepted set; folds 2 and 3 fixed both.
- Coverage of `AnnotationBasedKotlinTagResolver.kt` (`coverage-sdr-after.log`, 37 tests): lines 88 of 88, branches 100
  of 101, instructions 733 of 733, methods 19 of 19 (at `PUB`: lines 85 of 85, branches 102 of 103). Every line stays
  covered and one branch stays missed. The missed branch moved: at `PUB` it was the `member is Method` operand of the
  rejection check, which F-05 removed; now it is the case of `hasSignatureOf` (line 230) where a method of the same
  name has other parameter types, which a tagged method (it has none) meets only as an untagged overload that the
  lookup reaches before the tagged method. `KotlinTagResolutionException.kt`: 2 of 2 lines.
- `git -C <W> diff --name-only PUB HEAD`: `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc`,
  `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt`,
  `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/KotlinTagResolutionException.kt`,
  `extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt`; all four are named
  by the approved findings (F-05, F-06 and F-11 the guide; F-12 the exception).
- The fork branch `origin/enhancement/5328/kotlin-tag-resolver` is still `PUB`; nothing was pushed or posted.

## Size effect

`git -C <W> diff --stat PUB HEAD`: 4 files, 412 insertions, 342 deletions (`-w`: 335 and 265, the rest is the
indentation of the `@Nested` grouping). The resolver grows from 262 to 277 lines (`boxed`, the companion lookup and
`hasSignatureOf`, against the removed read closures and factory overloads), the test class from 584 to 639 lines (the
grouping and the new rows), the exception file stays at 32 lines and the guide keeps its length (one sentence fewer, one
paragraph break more). The whole pull request (`BASE..HEAD`) is 1226 insertions and 2 deletions in 12 files (1156 and 2
at `PUB`).

## Next

Step E (the local CodeRabbit runs from run 16 with `<R>/scripts/cr-run16-sdr.sh`, then the Codex second opinion on the
patch) runs in a continuation, because more than four findings were approved (plan, Execution split, step 3).
