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

NEW_COMMITS=7
GATES=green

`NEW_COMMITS` counts `PUB..HEAD` on the head `1cde80d10b` (six fix commits and the F-01 commit of `## Step E in the main
session`, whose gates are recorded there); part 2 corrected it from 6. The list below is the first gate run, on the
head of part 1, `53f80627afca8ccf15df3ca6e5302af2050e3426`, against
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

## Local CodeRabbit review

Step E, continuation executor (2026-12-10). Docker (colima) was still running from part 1. Each run uses
`<R>/scripts/cr-run<n>-sdr.sh` (`review --committed --base-commit BASE --plain` inside `<W>`, output in
`<E>/coderabbit-run-<n>.txt`).

- Run 16, 2026-12-10 15:19Z to 15:28Z: CLI 0.9.7 (`coderabbit --version` right before the run, the pin of
  `mise.upstream.toml`), head `53f80627afca8ccf15df3ca6e5302af2050e3426`, base
  `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, mode OSS (mode line: "This looks like a public open-source repository.
  CodeRabbit will review it for free, and no organization will be billed. Free OSS limits apply."), comparison
  `enhancement/5328/kotlin-tag-resolver → main`, 12 files. "No new findings", with 1 previous finding (the one listed
  as previous since run 12: the delegate finding of runs 9 to 11, fixed by `60e101aafd` before `PUB`). The CLI
  replaced itself during the run (`--version` after the run printed 0.9.9); `MISE_ENV=upstream mise install --force
  http:coderabbit` restored the pin, and `--version` printed 0.9.7 again.
- Run 17, 2026-12-10, by the main session after the folds of `## Step E in the main session`: CLI 0.9.7 before the
  run (`cr-run17-sdr.sh`, a copy of `cr-run16-sdr.sh` with `N=17`), head `1cde80d10b90a918291d4d022682945bac49dd52`,
  base `BASE`, mode OSS, comparison `enhancement/5328/kotlin-tag-resolver → main`, 12 files. "No new findings", with
  the same 1 previous finding. The CLI again replaced itself (0.9.9 after the run); the forced install restored 0.9.7.

## Codex review of the patch

Prompt `codex-prompt-patch.md` (assembled by a script in the executor's scratchpad: the brief with `BASE`, `PUB`, the
checks and the notes of this run (no network, the two sentences on English and `.env`), the author decision, the six
approved findings (table rows and sections of `FINDINGS.md`), the test mapping, the live pull request body read with GET
during run 16 (head still `PUB`, open, not a draft, last update 2026-12-08T14:37:42Z), `git log --format='commit %H%n%B'
PUB..HEAD` and `git diff PUB HEAD`). Run: `codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c
model_reasoning_effort=high --cd <W> --output-last-message <scratch>/review-patch-codex.md -` with the prompt on stdin,
15:28:46Z to 15:33:20Z, exit 0. Review: `review-patch-codex.md`, 7 findings, verdict "The callable-matching regression
blocks the push".

Triage state: the executor verified the findings by reading the code and planned the dispositions below. The first
write in `<W>` (the failing-first row of finding 1) was refused by the GSD worktree path guard (the active worktree
root of the executor differs from the git root of `<W>`), so the executor stopped with `## TASK BLOCKED: path guard`
(Execution split, step 3) before any change in `<W>`: `<W>` is clean at `53f80627af`, and nothing was folded. The main
session runs the rest of step E.

| # | Codex | Verified | Planned disposition |
|---|-------|----------|---------------------|
| 1 | HIGH: `hasSignatureOf` (`Resolver.kt:229-230` at the head) compares the JVM name and the parameter types only, and properties are searched before functions, so a tagged function can take the metadata of a getter with the same JVM name and parameters but another return type, and be boxed into that getter's value class. `PUB` compared `javaGetter == member` and `javaMethod == member`. | By reading, not yet by a build. Reachable only through an explicit `@get:JvmName` (a value class getter otherwise has a mangled name), and only with a getter of a nullable value class over a primitive (otherwise both JVM descriptors are equal and kotlinc reports a clash). Example: `class SharedJvmName(@get:JvmName("count") val seats: Seats?) : ResolvedByTestSubject() { @EventTag fun count(): Int = 7 }`: `seats` (getter `count()LSeats;`) matches the tagged `count()I`, its value class `Seats` has `box-impl(int)`, `getMemberValueType` of `count()I` is `int`, so the value `7` is boxed and tagged `count=seats_7` where core tags `count=7`. Whether kotlinc accepts the fixture is unverified. | Fix in F-05 (`c1006e0393`, where `hasSignatureOf` came in): compare the return type as well (`returnType == method.returnType`). Within one class a non-bridge method is unique by name, parameters and return type, so this equals the identity check of `PUB` for the class's own members and still matches the static `@JvmStatic` method against the companion's method, which has the same descriptor. Failing-first test: the row above in the parity table (`same tags as the AnnotationBasedTagResolver`, after the `Keys` row, description "a tagged function that shares its JVM name and parameters with a value class getter", expected `Tag.of("count", "7")`); red on the head, green with the fix, red again with only the fix reverted. Codex's extra proposal, a static-only companion fallback, would add a branch that no member can reach (a tagged member that reaches the fallback and matches a companion descriptor is a static field or method), so it is left out with that reason. |
| 2 | MEDIUM: since F-06 a payload with a tagged function that returns a value class is resolved by the Kotlin path, so an unrelated tagged `Iterable` of that payload is traversed through `asSequence()` instead of core's `spliterator()` (F-01). | Confirmed by reading (`Resolver.kt:119`, `:253-265`); the input is the contrived one of F-01 (an `Iterable` whose `spliterator()` and `iterator()` disagree). | Not a new defect: F-01, which the author kept as it is ("All other rows stay as they are"); F-06 widens the payloads on that path from value class properties to value class properties and functions. List it for the author with that trade-off in the approval message (fix F-01: about +3 main lines and a test row; keep: the contrived input stays different from core). Not declined by the executor. |
| 3 | LOW: the `InvocationTargetException` of `box-impl` stays in the cause chain since F-03 dropped the unwrap. | By reading and by the part 1 probe (see `### Implementation decisions`, F-03): `box-impl` calls the private constructor that only stores the value and does not run the `init` block, so it cannot throw for a value the member holds. | Answer with that reason; an unwrap would be an unreachable, untested branch. |
| 4 | MEDIUM: the guide and KDoc overstate companion support (a companion function or getter without `@JvmStatic` stays in the `Companion` class, which neither resolver inspects); the migration sentence says the key loses the hash although a keyless `Map` value keeps its entry keys; the rejection message says "properties and functions ... only" although Java members are supported; "inspected once" for a `ClassValue`. | Confirmed by reading (`Resolver.kt:97-118`: discovery is `ReflectionUtils.fieldsOf` and `methodsOf` of the payload type; `:259-265`). | Fix in F-11 (`81976c24f6`) and F-05 for the message: name the companion members the JVM places in the class (`@JvmField`, `const val`, the backing fields of its properties and `@JvmStatic` functions and getters); state the key change as from `courseId-<hash>` to `courseId`, with "a `Map` value keeps its entry keys"; message "... supports tags in a Kotlin class on its properties and functions and on those of its companion object only, but the tagged member <name> of <class> is none of them" (the rejection test changes with it). "A supported payload type is inspected once" is the author's chosen wording (F-08 in the decision): list Codex's alternative ("cached per payload type", because `ClassValue` may compute a value more than once under contention) for the author. |
| 5 | LOW: eight guide lines exceed 120 columns; the tracing condition is implicit. | The guide follows upstream's one-sentence-per-line rule (`.editorconfig`: `ij_asciidoc_one_sentence_per_line = true` for `*.adoc`; 20 lines over 120 columns in the page at `PUB`, 43 in `event-publishing.adoc`), so the width is the convention. Upstream `docs/CLAUDE.md` asks for "one main claim per sentence". | Answer the width with the convention; split the two long sentences (the exception routing at `guide.adoc:66`, the migration key sentence at `:90`) into one claim each, and name the tracing condition ("when event tags are added to tracing spans, tags are resolved before a handler handles a stored event, so ..."). |
| 6 | LOW: two commit bodies overstate: F-06 says a function returning a value class always has a mangled name and returns the underlying value; F-10 says every asserted key is a row of the value class table, although the explicit assertions of core's mangled key shape are gone. | Confirmed by reading the messages (`<R>/scripts/msg-F06.txt`, `msg-F10.txt`) against `Resolver.kt:170-183` and the test mapping. | Reword both bodies with `git commit --fixup=reword:<sha>` and the non-interactive autosquash (sequence editor `true`), together with the folds of findings 1 and 4. |
| 7 | LOW: the live body needs the edit for F-05 and F-06, 37 tests and the CodeRabbit summary. | Confirmed; the statements are listed under `## Behaviour and API changes for the body edit`. | Step F (part 2) writes `pr-body-edit.md`; the summary that CodeRabbit appended stays unchanged in the edit as the plan says (CodeRabbit regenerates it on its next review). |

After the fixes of findings 1, 4 and 6, the plan asks for step D again on the folded head (`g-sdr.sh`, the JDK 25 run,
the commit-alone builds, the formatter, Qodana with the probe, coverage) and one more CodeRabbit run (run 17, a copy of
`cr-run16-sdr.sh` with `N=17`), then the dispositions above are final.

## Step E in the main session

The GSD worktree path guard refused the continuation executor's first write in `<W>`, so the main session ran the rest
of step E (Execution split, step 3).

Author decisions of 2026-12-10 on the two points of the Codex review that changed an earlier decision:

- F-01 is fixed after all (Codex finding 2): F-06 widened the payloads on the Kotlin path, and the fix is small.
- The KDoc says that the tagged members of a supported payload type are "found through `kotlin-reflect` and cached per
  payload type" (Codex finding 4), not "inspected once".

Final dispositions of the Codex review of the patch:

| # | Disposition |
|---|-------------|
| 1 | Fixed in F-05: `hasSignatureOf` compares the return type as well. The failing-first row `a tagged function that shares its JVM name and parameters with a value class getter` (fixture `SharedJvmName`, which kotlinc accepts) failed on `53f80627af` with `count=seats_7` instead of `count=7` (`<E>/red-sdr-codex1.log`) and passes with the fix (`<E>/green-sdr-codex1.log`). The static-only companion fallback is left out: no member can reach it. |
| 2 | Fixed as F-01 in the new commit `1cde80d10b` (`[#5328] Traverse Iterable and Map values as AnnotationBasedTagResolver does`): `Iterable` values through `StreamSupport.stream(spliterator())`, `Map` values and entries through `stream()`. The failing-first row `an Iterable traversed through its spliterator` (fixture `DisagreeingIterable`) gave `via-iterator` without the fix (`<E>/red-sdr-F01.log`) and passes with it (`<E>/green-sdr-F01.log`). |
| 3 | Not changed: `box-impl` cannot throw (part 1 probe); an unwrap would be an unreachable branch. |
| 4 | Fixed: the rejection message (F-05) now reads "... supports tags in a Kotlin class on its properties and functions and on those of its companion object only, but the tagged member <name> of <class> is none of them", with its test; the KDoc and the guide (F-11) name the supported companion members (`@JvmField` and `const val` properties, the backing fields of other properties, `@JvmStatic` functions and getters), the key change "to `courseId`, unless its value is a `Map`, which keeps its entry keys", and "cached per payload type". |
| 5 | Width answered by upstream's one-sentence-per-line convention; the two long guide sentences are split into one claim each, and the tracing condition is explicit ("When event tags are added to tracing spans, tags are also resolved before an event handler handles a stored event"). |
| 6 | Fixed: the bodies of F-06 (mangling and the nullable value class over a primitive) and F-10 (only the explicit shape of the mangled keys is no longer asserted) are reworded, and the F-05 body names the return type check. |
| 7 | For step F: `pr-body-edit.md` covers F-01, F-05 and F-06 and 39 tests. |

The folds went in with `--fixup`, `--fixup=reword:` and `rebase -i --autosquash PUB` (sequence editor `true`); three
conflicts in the test file (the F-05 layout before the `@Nested` regrouping of F-12) were resolved by hand, and the
final tree equals the tree before the autosquash.

`PUB..HEAD` in `<W>`, head `1cde80d10b90a918291d4d022682945bac49dd52`:

- `f3550b4b62` [#5328] Read tagged members through ReflectionUtils
- `c69b7d6c52` [#5328] Support tags on companion object members
- `abdc753f04` [#5328] Box tagged functions that return a value class
- `c5a8dc752f` [#5328] Drop the test that repeats the value class keys
- `f5bc570ea1` [#5328] Tighten the documentation of the Kotlin tag resolver
- `20eeb10812` [#5328] Group the tag resolver tests and use fragment tag descriptions
- `1cde80d10b` [#5328] Traverse Iterable and Map values as AnnotationBasedTagResolver does

Step D again on `1cde80d10b` (`UPSTREAM=292888621193010cf31637c2290113b4bc53f31b`, logs in `<E>`):

- `verify` on JDK 21 (`g-sdr.sh`, `verify-j21-sdr.log`): `exit 0`, `You have 0 Checkstyle violations` in all 13
  modules. The test class on Temurin 25 (`test-j25-sdr.log`): 39 tests, 0 failures. Commit-alone builds
  (`commit-sdr-1.log` to `commit-sdr-7.log`): all `exit 0`; `<X>` is back at `BASE`.
- Line width (`width-sdr.sh`): no Kotlin line over 120 columns in any new commit. Formatter (`format-sdr.log`): the
  two Java fixtures "Formatted well", the module `pom.xml` "Needs reformatting" at the known line 18, unchanged.
- Coverage of the resolver (`coverage-sdr-after.log`, 39 tests): lines 93 of 93, branches 102 of 103 (the missed
  branch is the `hasSignatureOf` case at line 234 as before), instructions 751 of 751; the exception 2 of 2 lines.
- The head's tests against the resolver of `PUB` (`red-sdr-PUB.log`): 39 tests, 5 failures and 2 errors, the defect
  tests of F-01, F-03, F-05 and F-06.
- Qodana (`qodana-gates-sdr.sh`): the probe reported (`qodana-probe-sdr.log`); the head run found 69 problems against
  59 at `PUB`, no kind outside the accepted set, none in main code; the new ones are test fixtures that only reflection
  reads (`SharedJvmName`, `Traversal`, the companion fixtures) and line shifts. No suppression, no baseline.
- Merge with live upstream `main` (added by the author on 2026-12-10): in a throwaway clone, `1cde80d10b` merged with
  `292888621193010cf31637c2290113b4bc53f31b` without conflicts (23 files of `main` changed, none of the 12 of the pull
  request); `verify` of `PL` on JDK 21 (`merge-main-sdr.log`): `exit 0`, Checkstyle clean in 13 modules, 39 resolver
  tests passed. The clone is deleted.
- Nothing was pushed or posted; the fork branch is still at `PUB`.

## Part 2 start (2026-12-10)

Part 2 (steps F to H) ran as a fresh continuation executor on `472e9ad1`, the commit that records step E. `H5392` =
`a4367c291d3230d981533c5a9b4c45c73e09ebce`. Nothing was written in `<W>`, `<X>` or `<Q>`; probes ran in a copy of the
executor's own, and their sources and log are in `<E>`.

Live reads with GET at 2026-12-10T16:20Z to 16:23Z; the premise of the drafts holds:

- #5392: open, not a draft, head `a4367c291d3230d981533c5a9b4c45c73e09ebce` (`H5392`), not merged or closed; comments
  and reviews only by the author and CodeRabbit (review comments too); reviews requested from `schananas`, `hatzlj` and
  `MateuszNaKodach`. At 08:07Z the maintainer `smcvb` assigned it, set `Type: Enhancement` and `Priority 4: Would` and
  the milestone Release 5.5.0, without a comment.
- #5387: open, not a draft, head `PUB`, `REVIEW_REQUIRED`, last update 2026-12-08T14:37:42Z; comments, reviews and
  review comments only by the author and CodeRabbit. `smcvb` assigned it and set its labels (`Type: Feature`,
  `Priority 3: Could`) and the milestone Release 5.5.0 on 2026-12-08.
- #5328: open, last update 2026-12-07T10:44:37Z; `smcvb` wrote four of its six comments (the other two are the
  author's), so he directed it.
- #5372: open, last update 2026-12-09T11:47:20Z; `smcvb` wrote two of its three comments.

So the mention `@smcvb` of both drafts is the maintainer who directed #5328 and triaged #5392 and #5387.

## Divergence evidence

Code at the head of `<W>` (`1cde80d10b`, `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/
AnnotationBasedKotlinTagResolver.kt`, below `Kt:<line>`) against `AnnotationBasedTagResolver` at `H5392`
(`eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java`, below
`Core:<line>`, read with `git -C <C> show H5392:<path>`). `ReflectionUtils` is the same blob at `BASE`, `H5392` and
`UP_MAIN` (`git -C <C> diff --stat BASE H5392` does not list it; H5392 descends from `BASE`), below `RU:<line>`.

Probe (`<E>/divergence-sdr.log`, `HEAD=1cde80d10b...`, `UPSTREAM=<UP_MAIN>`, `exit 0`; sources and the script in
`<E>/divergence-probe-sdr/`): `javac` of `AnnotationBasedTagResolver` at `H5392`, `kotlinc` 2.5.0 of the resolver and
the exception at the head against it (so the Kotlin resolver's delegate is core after #5392), and a probe `main` that
resolves each payload with both resolvers, on JDK 21, against the module classes in `<W>`'s `target` directories (read
only). The log prints that core was loaded from the probe's own output.

1. Which payload types the Kotlin resolver resolves itself (holds). `Kt:88-92`: `taggedMembersCache.get(...) ?: return
   delegate.resolve(event)`, with `delegate = AnnotationBasedTagResolver()` (`Kt:82`), the core class itself.
   `taggedMembersOf` returns `null` when a tagged method has parameters or returns `void` (`Kt:116-118`) and when no
   tagged member `differsFromDefault` (`Kt:122`), which is true only for a member holding the underlying value of a
   value class or with a mangled name of a value class property or function (`Kt:169-193`). So a payload type without
   a value class member, or with an invalid tagged method, goes to core as a whole and follows #5392 unchanged. Probe
   controls `D1c` (an `Iterable` with two keys) and `D2c` (a tagged interface method and its tagged override) without a
   value class member: the Kotlin resolver gives the same traversals (1), calls (1) and tags as core at `H5392`.
2. Per-key traversal of an `Iterable` (holds). `Kt:149-151`: `keys.flatMapTo(HashSet()) { key -> tagsForValue(value,
   name, key) }`, and `tagsForValue` traverses the value on each call (`Kt:258-263`:
   `StreamSupport.stream(value.spliterator(), false)`). Core at `H5392` creates the tags of all keys in one traversal
   (`Core:211-213`, `Core:229-244`, "as an `Iterable` may allow only one traversal"). Probe: `D1` (value class property
   plus an `Iterable` tagged `@EventTag` and `@EventTag(key = "alias")`): core 1 traversal, Kotlin 2; `D1s` (the same
   with a single-pass `Iterable`): core `[alias=x, alias=y, course=c1, items=x, items=y]`, Kotlin
   `[course=course_c1, items=x, items=y]`, so the second key yields no tags.
3. A member declared more than once is read once per declaration: holds for methods, left out for a field and its
   accessor. `Kt:102-121` creates one `TaggedMember` per tagged field and per tagged non-bridge method, with no
   grouping, and each reads its own member (`Kt:150`). `ReflectionUtils.methodsOf` returns the declared methods of the
   class, of its interfaces and of its superclasses (`RU:296-305`), so an interface or superclass method and its
   override are both found. Core at `H5392` groups the declarations by `ReflectionUtils.dispatchTarget`
   (`Core:134-142`, `RU:692-704`) and reads each group once. Probe: `D2` (tagged interface method and tagged override, plus a value class
   property): core 1 call, Kotlin 2; `D2b` (the same with a superclass method): core 1, Kotlin 2; tags equal. The field
   and accessor case: core at `H5392` reads the field of a record component through its accessor when the accessor
   carries the tag (`Core:128`, `Core:168-180`). A Kotlin `@JvmRecord` with a value class component compiles (probe
   `RecordWithValueClass`: field `course` and accessor `course()`, both `String`, both with `@EventTag`), and the Kotlin
   resolver reads its field and its accessor separately; but the generated accessor only returns the field, and a
   constructor property of a Kotlin record cannot have a custom getter, so both reads give the same value and the
   accessor runs once in either resolver. With no observable difference, the comment names methods only. A Java record
   has no Kotlin member and goes to core (point 1).
4. No fallback to a declaration that needs no `setAccessible` (holds, by reading). Each `TaggedMember` reads its own
   member through `ReflectionUtils.getMemberValue` (`Kt:150`, `RU:448-457`), which calls `ensureAccessible`
   (`RU:101-102`, `RU:428-429`), and that calls `setAccessible(true)` unless the member is public and non-final in a
   public class (`RU:187-191`, `RU:216-220`); a method of a Kotlin class is final unless `open`. Core at `H5392` reads a
   group through a declaration that is readable without `setAccessible` when one exists
   (`Core:141`, `Core:187-202`: public, non-final, in a public class of a package exported to the module of
   `ReflectionUtils`), such as a public interface method of an exported package. So for a method tagged both in such an
   interface and in the implementing Kotlin class, in a module that does not open the payload's package to Axon, the
   Kotlin resolver's `setAccessible` on the class method fails (`InaccessibleObjectException`), where core reads the
   interface method. The #5392 body states the same for core ("This is checked with a module-path probe only"); no
   module-path probe was run here, because reading decides: the Kotlin resolver never chooses between declarations.

Other differences after #5392, checked and not divergences: the default keys of a group's declarations stay per
declaration in core (`Core:129`, `Core:139`), as in the Kotlin resolver; the failure message names the member read
(`Core:221-224`, `Kt:153-154`); bridges map to the bridged method in core (`RU` `dispatchTarget`) and are skipped by the
Kotlin resolver (`Kt:111-113`), with the same tags.

The hook (`readValue`, `defaultKeyOf`), derived from `H5392`:

- `readValue`: the private read is the single call `Object value = getMemberValue(member, payload);` (`Core:207`) on the
  group's read member. A `protected Object readValue(Member member, Object payload)` maps one to one.
- `defaultKeyOf`: the default key is `getMemberIdentifierName(Member)` (`Core:294-299`, private, the getter rule for
  methods only), called for methods (`Core:139`); fields use `field.getName()` (`Core:129`), which is what
  `getMemberIdentifierName` returns for a field. A `protected String defaultKeyOf(Member member)` maps one to one.

Both map one to one, so the comment gives them as `readValue(Member, Object)` and `defaultKeyOf(Member)`. The live body
of #5387 offers this hook in its "Alternatives in core" paragraph ("asking how the value of a tagged member is read and
what its default key is").

## Drafts

- `draft-comment-5392.md`: `@smcvb`; #5387 builds on core tagging (core resolves a payload type without a value class
  member as a whole, the Kotlin resolver repeats core's member handling for the others), so it should follow the
  semantics of #5392; decide #5392 first, #5387 is adapted afterwards. 103 words with the footer (`wc -w`).
- `draft-comment-5387.md`: `@smcvb`; the dependency on #5392; that core-resolved payload types follow #5392 unchanged;
  the three verified divergences after #5392 (points 2, 3 for methods and 4 above); the adaptation once #5392 is
  decided; one question on the two-method `protected` hook `readValue(Member, Object)` and `defaultKeyOf(Member)` that
  the description offers. 270 words with the footer (`wc -w`).

Both are hand-wrapped at most 120 columns, have no fenced block, link or local path, keep code names in code spans and
code spans on one line, and end with the footer as their own paragraph. Each paragraph and list item is joined into one
line at publication.

## Body edit

`pr-body-edit.md` is the live body read with `gh pr view 5387 -R AxonIQ/AxonFramework --json body --jq .body` at
2026-12-10T16:23Z (head still `PUB`), with only the sentences below changed; the CodeRabbit summary and every other line
are unchanged and in the live body's own lines (`diff` of the live body and the edit: 6 lines changed). The file keeps
the trailing newline that `jq` adds. Before and after, hand-wrapped:

1. F-06. Before: "A value class property is tagged with the `toString()` of the value class. A getter tagged through
   `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name."
   After: "A value class property, or a function that returns a value class, is tagged with the `toString()` of the
   value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled
   (`getCourseId-<hash>`), is keyed by the property name, and such a function is keyed as if its name were not
   mangled." (`Kt:169`, `Kt:182-186`.)
2. F-06 and F-01. Before: "Every other supported member is tagged as by `AnnotationBasedTagResolver`, tagged functions
   and `@delegate:` tags included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map`
   values. A payload type without a value class property is resolved by core as a whole." After: "Every other supported
   member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are Java payloads, `null`
   values and the expansion of `Iterable` and `Map` values, which are traversed through the same `spliterator()` and
   `stream()` calls. A payload type without a value class member is resolved by core as a whole." (`Kt:258-273`
   against `BASE` core lines 166, 175 and 181.)
3. F-05. Before: "It supports tags on the properties and functions that a payload class and its supertypes declare. Any
   other tagged member of a Kotlin class, such as a property of a companion object, is rejected with a new
   `KotlinTagResolutionException`, ..." After: "It supports tags on the properties and functions that a payload class
   and its supertypes declare, and on the members of their companion objects that the JVM places in the class:
   `@JvmField` and `const val` properties, the backing fields of other properties, and `@JvmStatic` functions and
   getters. Any other tagged member of a Kotlin class, such as an enum entry, is rejected with a new
   `KotlinTagResolutionException`, ..." (the rest of the item unchanged; `Kt:204-217`, the KDoc at `Kt:67-72`.)
4. F-03, F-06 and the KDoc wording "cached per payload type". Before: "Tagged members are found as core finds them,
   bridge methods aside, and mapped to Kotlin properties through kotlin-reflect once per payload type. Per event, they
   are read through Java reflection, and a value is boxed through the `box-impl` method of its value class." After:
   "Tagged members are found as core finds them, bridge methods aside, mapped to Kotlin properties and functions through
   kotlin-reflect, and cached per payload type. Per event, they are read through `ReflectionUtils.getMemberValue`, as in
   core, and a value is boxed through the `box-impl` method of its value class." (`Kt:84-86`, `Kt:150`, `Kt:162`.)
5. F-06. Before: "... stored events keep their old tag values (and keys, for a mangled getter), ..." After: "... stored
   events keep their old tag values (and keys, for a mangled getter or function), ..." (the rest unchanged.)
6. Test count (F-01, F-05, F-06, F-10, F-12). Before: "`AnnotationBasedKotlinTagResolverTest` (36 tests, mostly
   table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class properties, ..." After:
   "`AnnotationBasedKotlinTagResolverTest` (39 tests in four nested groups, mostly table-driven): the same tags as
   `AnnotationBasedTagResolver` for everything but value class members, ..." (`<E>/test-j25-sdr.log`: 39 tests; the
   `@Nested` classes `Registration`, `SameAsAnnotationBasedTagResolver`, `ValueClasses`, `Failures`.)

F-03's new cause chain and F-10 to F-12 change no other statement of the body; the "Alternatives in core" paragraph and
the verification commands stay as they are.

## Final review brief

`REVIEW-BRIEF-final.md` holds no conclusion of ours: inputs (`<C>`, `<W>`, `<J21>`, `PUB`, `PUB..HEAD`, `BASE`,
`H5392`, the four GitHub items, the three text files by repository path), six checks, the read-only rules of the merit
brief (with read-only `gh` GET allowed, because no text is redacted this time, and only the three text files of this
repository), and `## Output` (major, minor or nit with evidence, and a one-line verdict on publication).

## Refs after

`<E>/refs-after-sdr.txt`, written with `<R>/scripts/refs-sdr.sh` (the same two commands and line format as step A) at
the end of part 2: 264 `ref` lines and 13 `worktree` lines, as before. With the line of
`refs/heads/enhancement/5328/kotlin-tag-resolver` and the worktree lines of `<W>`, `<X>` and `<Q>` left out, the two
files are identical (273 lines; compared with the plan's `awk` filter). The full `diff` has exactly three changed lines:
the branch `B` (`PUB` to `1cde80d10b`), `<W>` (`PUB` to `1cde80d10b`) and `<Q>` (detached, `PUB` to `1cde80d10b`, the
head, as the plan wants). `<X>` is detached at `BASE`, unchanged.
`refs/remotes/origin/enhancement/5328/kotlin-tag-resolver` is still `PUB` and `refs/remotes/upstream/main` is still
`0640e63a643778973e00108e7d91ba65c35de070`. Nothing was pushed, posted, edited or reacted to.

## Fresh-agent rounds

- Round 1 (2026-12-11, the orchestrator, a fresh `general-purpose` agent with `REVIEW-BRIEF-final.md`, placeholders
  replaced; report `<scratch>/sdr/review-final-fresh-1.md`): 0 major, 4 minor (F-01 to F-04), 3 nit (F-05 to F-07).
  No major, so the rounds end with round 1 (Execution split, step 4); its minor findings and nits go to Task 3.
- Two of them concern commit messages in `<W>`, which the Task 3 executors cannot write, so the orchestrator reworded
  them right after round 1 with `--fixup=reword:` and `rebase -i --autosquash PUB` (sequence editor `true`); every
  commit keeps its tree, so the gates, CodeRabbit run 17 and the merge check of `## Step E in the main session` hold
  for the new SHAs:
  - F-01: the body of the companion commit no longer says that the `SharedJvmName` test fails without the change; it
    now says that the test guards the comparison of return types, and the broken wrap is fixed.
  - F-06: the subject of the traversal commit is now `[#5328] Traverse Iterable and Map values like
    AnnotationBasedTagResolver` (72 columns).
- `PUB..HEAD` in `<W>`, head `4555efa250`: `f3550b4b62` (F-03), `3b2ab8b047` (F-05, was `c69b7d6c52`), `97c3e538a8`
  (F-06, was `abdc753f04`), `27f99fabe0` (F-10, was `c5a8dc752f`), `802ebd34c2` (F-11, was `f5bc570ea1`), `21dc123b88`
  (F-12, was `20eeb10812`), `4555efa250` (F-01, was `1cde80d10b`).
- Left for Task 3: F-02, F-03, F-04 and F-05 (the comment on #5387) and F-07 (a code nit; a change would need the gates
  and a new round, so Task 3 decides it with that cost).

## Final review dispositions

Task 3 part 1 ran as a fresh executor on `30100c9c`, the commit that records round 1. `review-final-fresh-1.md` is the
orchestrator's copy of round 1, verbatim (scratch paths already scrubbed to `<scratch>`; no local path in it). Round 1
is the only and last round (no major finding). Each finding was checked against the code at the head of `<W>`
(`4555efa250`, below `Kt:<line>`), core at `H5392` (`Core:<line>`) and `ReflectionUtils` at `BASE` (`RU:<line>`), all
read with `git show` or from the working tree of `<W>`; nothing was written in `<W>`.

- F-01 (minor, commit message of the companion commit): fixed by the orchestrator before Task 3
  (`## Fresh-agent rounds`): the body of `3b2ab8b047` now says that the `SharedJvmName` test guards the comparison of
  return types, and the broken wrap is fixed; tree unchanged.
- F-02 (minor, comment on #5387, first point): confirmed. `Kt:149-151` calls `tagsForValue` once per key, and each call
  traverses the value through `StreamSupport.stream(value.spliterator(), false)` (`Kt:258-263`); `Iterable`'s default
  `spliterator()` asks for a new iterator, so an `Iterable` that reuses one iterator yields nothing for the second key,
  and one built as `Iterable { stream.iterator() }` throws `IllegalStateException` on the second call, which
  `Kt:152-154` wraps in `KotlinTagResolutionException`. The reviewer's probe gave both outcomes, and the body of #5392
  names the same two ("only the first key did, or the resolution failed"). Fixed in the draft: "... yields tags for the
  first key only, or fails to resolve, where core traverses it once for all keys."
- F-03 (minor, comment on #5387, third point): confirmed. `RU:187-191` calls `setAccessible(true)` unless the member is
  public and non-final in a public class (`RU:216-220`); for a public method of a public class in an exported package
  that call succeeds without the package being opened, so the failure needs a package that is neither exported nor
  opened (or a class that is not public). Core's own Javadoc at `H5392` says so (`Core:182-186`: "a class of a package
  that is neither exported nor opened"). Fixed in the draft: "In a module that neither exports nor opens the payload's
  package to Axon, ..." (the rest of the point unchanged, rewrapped).
- F-04 (minor, comment on #5387, the count): confirmed, and it corrects point 3 of `## Divergence evidence`, which said
  that a Java record has no Kotlin member and goes to core. A Java record can inherit a tagged value class member from a
  Kotlin interface: `ReflectionUtils.methodsOf` finds the interface method, `TaggedMember.of` maps it to the Kotlin
  function and marks it `differsFromDefault` (`Kt:166-193`), so the whole record is resolved by the Kotlin resolver
  (`Kt:122`). That resolver creates one `TaggedMember` per tagged field and per tagged method, with no grouping
  (`Kt:102-121`), so it reads the component's field and its tagged explicit accessor separately; core at `H5392` groups
  the field under the tagged accessor (`Core:128`, `Core:168-180`) and reads it once. The reviewer's probe
  (`ProbeRecord`, an explicit accessor returning `courseId.toUpperCase()`) gave `courseId=c-1` and `courseId=C-1` from
  the Kotlin resolver against `courseId=C-1` from core. Fixed in the draft: a fourth point, "It reads the field of a
  record component and its tagged explicit accessor separately, where core reads the accessor once for both. This
  concerns a Java record that inherits a tagged value class member from a Kotlin interface.", and "in three points"
  becomes "in four points". The record of part 2 lists four divergences.
- F-05 (nit, comment on #5387, first sentence): accepted. #5387 works without #5392; only its adaptation waits for the
  decision, so "depends on" overclaims. Fixed in the draft: "@smcvb, #5392 changes how `AnnotationBasedTagResolver`
  reads tagged members, which affects this pull request." The comment on #5392 says "builds on core's tagging" and "I
  suggest deciding this pull request first", which does not claim a merge dependency, so it stays as it is.
- F-06 (nit, subject of the traversal commit): fixed by the orchestrator before Task 3 (`## Fresh-agent rounds`): the
  subject of `4555efa250` is `[#5328] Traverse Iterable and Map values like AnnotationBasedTagResolver` (72 columns).
- F-07 (nit, `Kt:224-230`, `member as Method` cast twice in the `else` branch of `declaredCallableOf`): confirmed and
  answered, not changed. It is a style nit with no effect on behaviour (the `else` branch runs only for a `Method`,
  because `TaggedMember.of` gets only fields and methods, `Kt:102-121`), and a `when` with an `else -> null` branch
  would add a branch that no test can reach. A change in `<W>` now would need the gates of step D, a CodeRabbit run and
  a new fresh round for two casts. If a maintainer or CodeRabbit raises it after the push, it goes in with the
  adaptation to #5392, which changes the resolver again in any case.

The draft on #5387 after these fixes: 313 words with the footer (`wc -w`), lines at most 120 columns, the mention first,
the footer on its own line. The draft on #5392 and `pr-body-edit.md` are unchanged by round 1. The Codex review below
then reworded the fourth point and the first two paragraphs again; the final texts are the draft files.

## Codex review of the drafts

The prompt (`codex-prompt-final.md`) is the head written for this run, then the three texts inlined in fences of four
backticks as they stood after the round 1 fixes (draft on #5392, draft on #5387, `pr-body-edit.md`), then
`## Notes for this run` with the sentences of Task 1 step C on the sandbox, path:line, the ratings, English and `.env`,
and `## Output`. It names `BASE`, `PUB`, `HEAD` = `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`, `H5392`, the path of the
Kotlin resolver at `HEAD` and of `AnnotationBasedTagResolver` at `BASE` and `H5392`. Run on 2026-12-11 with
`codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high --cd <W>` (model and
effort from `review.models.codex` and `review.effort.codex`), the prompt on stdin, about 6 minutes, 111,845 tokens, exit
0; `<W>` was clean and at `4555efa250` afterwards. The review is `review-final-codex.md`, verbatim (no local path in
it): 10 findings, 3 HIGH, 6 MEDIUM, 1 LOW, and the verdict "Hold publication until the delegation rule, #5392
comparison, hook question, and migration wording are corrected." Each finding, checked against the code:

- C-01 (MEDIUM, the delegation rule in all three texts): confirmed in part. `Kt:122` hands a payload to core only when
  no tagged member `differsFromDefault`, so an untagged value class member does not keep a payload with the Kotlin
  resolver, and a tagged member that `kotlinCallableOf` rejects throws during discovery (`Kt:204-216`) instead of
  delegating. "A payload type without a value class member is resolved by core" stays true as a sufficient condition,
  but "for the other payload types, this resolver repeats ..." overclaims. Fixed: the comment on #5387 says "A payload
  type without a tagged value class member is resolved by `AnnotationBasedTagResolver` as a whole, unless this resolver
  rejects one of its members, ... For a payload type that this resolver resolves itself, ..."; the comment on #5392 says
  "unless it rejects a member, it hands a payload type without a tagged value class member to
  `AnnotationBasedTagResolver` as a whole, and for the payload types it resolves itself ..."; and `pr-body-edit.md`
  change 2 now ends "A payload type without a tagged value class member is resolved by core as a whole." (the rejection
  is stated two items later in the body). The invalid-method delegation stays out of the comments: such a payload goes
  to core, so it follows #5392 like the payloads the sentence names, and the reference guide states it
  (`eventsourcing.adoc:68`).
- C-02 (MEDIUM, first point, `toString()` per key and `forEachRemaining`): answered, no change. The point already says
  that the tags of an `Iterable` are created once per key, which includes rendering the items once per key; a second
  `toString()` call is observable only for an item with a side effect in `toString()`, and the switch from a stream to
  `spliterator().forEachRemaining` at `H5392` (`Core:233-243`) gives the same tags. The single-pass outcomes are fixed
  by F-02.
- C-03 (HIGH, second point): confirmed in part, fixed. `ReflectionUtils.methodsOf` adds the methods of each declared
  interface recursively without deduplication (`RU:296-305`, `RU:367-371`), so a method of an interface reached twice (a
  diamond) is found twice and read twice by the Kotlin resolver (`Kt:108-121`); core at `H5392` groups by
  `dispatchTarget` (`Core:134-142`). The point now reads "It invokes a tagged method once for every declaration of it
  that it finds, such as one in a supertype and its override, where core invokes it once." Bridges: answered, no change,
  as in `## Divergence evidence` (skipped by the Kotlin resolver, mapped to the bridged method by core, the same tags).
  Coalesced keys: tags are a set in both resolvers, so only the number of calls differs, which the point states. The
  same-name, other-return-type case is not a statement of the texts and is listed below as an open point for #5392.
- C-04 (MEDIUM, third point): confirmed, fixed. Core prefers a declaration that is public, non-final, in a public class
  of a package exported to the module of `ReflectionUtils` (`Core:193-202`), not merely one that needs no
  `setAccessible`: a public non-final method of a public class in an unexported package skips `setAccessible`
  (`RU:187-191`, `RU:216-220`) and still fails at `Method.invoke`. The point now says "with no fallback to a declaration
  that Axon can read without `setAccessible`"; the outcome (the Kotlin resolver fails, core reads the interface method)
  holds either way.
- C-05 (MEDIUM, fourth point): confirmed, fixed. Core groups a tagged field under the component's accessor only when the
  accessor itself is tagged (`Core:168-180`), which also holds for an implicit accessor that receives the annotation;
  there the values are equal and only the number of reads differs. The point now reads "It reads a tagged record
  component through its field and through its tagged accessor separately, where core reads the accessor once for both,
  so an explicit accessor that returns another value adds a tag. This concerns a Java record that inherits a tagged
  value class member from a Kotlin interface." The order of the reads is not a statement of the texts; no change for it.
  The combined Java record case was run by the round 1 reviewer's probe (`courseId=c-1` and `courseId=C-1` against
  `courseId=C-1`; see F-04), so Codex's "unverified by compilation" is settled.
- C-06 (HIGH, "four points" incomplete): confirmed in part, fixed. The value class tags and keys, the
  `KotlinTagResolutionException` and the rejection already differ from core at `BASE` and are the subject of #5387; the
  comment now says "After #5392, besides the value class handling and the exception type that this resolver adds, it
  would differ from core for those payload types in four points". The body's parity sentence (change 2: "Every other
  supported member is tagged as by `AnnotationBasedTagResolver`, ...") and the test line are about tags and stay: the
  parity cases compare tags (`AnnotationBasedKotlinTagResolverTest`, group `SameAsAnnotationBasedTagResolver`).
- C-07 (HIGH, the hook question): answered, one cut. `defaultKeyOf(Member)` is asked per declaration, as core computes
  the key (`Core:129`, `Core:139`), which is what the comment proposes. `readValue(Member, Object)` gets the selected
  read member (`Core:207`); the Kotlin resolver derives the boxing from the member alone (`Kt:166-193`:
  `kotlinCallableOf(member)` on its declaring class), and a group's declarations are a method and its overrides, which
  all return the same value class (a Kotlin override of a value class function or getter keeps the mangled name and
  return type), so the selected member suffices; bridges and exception wrapping would then be core's, which is the point
  of the hook and of the "Alternatives in core" paragraph of the body. The question asks the maintainer's preference and
  does not promise an implementation, so the signatures stay. Cut: "so the two could not drift apart" at the end of the
  comment's last paragraph, which overpromised; the body's own "Alternatives in core" paragraph is the live text of the
  published description, which the commits did not make untrue, and stays.
- C-08 (MEDIUM, the body's example and value rule): answered, no change. The opening example of the body is live text
  that the commits did not change; it states the problem (`course=<uuid>` against `course-<uuid>`) with the key of the
  sample in the reference guide (`TagResolverExamples.kt:27-37`, `@EventTag(key = "course")`). The expansion of an
  `Iterable` or `Map` value class and the `null` rule are documented in the reference guide (`eventsourcing.adoc:61`),
  which the body points to as the documentation; the body is a summary of the change, not its specification.
- C-09 (MEDIUM, the migration warning): answered, no change. Codex's evidence agrees with the sentence: the default
  conflict check of a creation command handled without loading uses the tags of the first tagged event it appends
  (`DefaultEventStoreTransaction.java:176-185` at `HEAD`: `EventCriteria.havingTags(tags)` of the tagged event), so
  criteria built for sourcing that match both formats do not help it, which is what the body says; an explicit append
  criteria override is a further option that the body does not rule out. The reference guide states the same
  (`eventsourcing.adoc:104-105`). The parenthesis "(and keys, for a mangled getter or function)" is the same rule as
  `eventsourcing.adoc:93`.
- C-10 (LOW, test count and runs): answered, no change. The 39 tests in four nested groups are confirmed by Codex from
  the source and by the Task 2 run (`<E>/test-j25-sdr.log`); the JDK 21 verify of the five modules and the JDK 25 run
  are recorded under `## Gates` for the head's tree (the rewording of F-01 and F-06 kept every tree). The live body's
  other sentences (#5328, #5374, "I kept this pull request to the Kotlin module") are unchanged live text.
- Check 4 of the review (style: cut "So it should follow the semantics that this pull request introduces" and "One
  question for that"): answered, no change. The first sentence is the reason for the suggested order, the second
  introduces the question; both are short.
- Check 5 of the review (the reference guide repeats the value, delegation and migration statements,
  `eventsourcing.adoc:59-68,90-105`): read, no change needed in `<W>`. The guide already states the precise rules that
  C-01, C-08 and C-09 ask for: the rejection (`:66`), the delegation of a payload without value class members or with an
  invalid tagged function (`:68`), the expansion of an `Iterable` or `Map` value class and the `null` rule (`:61`), and
  the creation-command caveat (`:104`).

Open point for #5392 (from C-03, not a statement of the texts and no change in `<W>`): `ReflectionUtils.dispatchTarget`
matches an override by name and parameter types without the return type (`isOverrideOrSame`, `RU:755-769` at `H5392`,
the same blob at `BASE`), and the first match among `getDeclaredMethods()` wins (`RU:706-716`). A Kotlin class can
declare two methods with one JVM name and the same parameters that differ only in the return type, such as the fixture
`SharedJvmName` of the Kotlin tests (`@get:JvmName("count") val seats: Seats?` and `@EventTag fun count(): Int`). If
both were tagged, core at `H5392` could map both to one target (`Core:138`) and read the group through one of them
(`Core:141`, `Core:207`), so the other's keys would get the wrong value. With only the function tagged, the target may
be the getter, but the group's read member is the function itself (`readMemberByTarget.merge(target, method, ...)`,
`Core:141`), so the tags are right. Unverified by execution (the order of `getDeclaredMethods()` is unspecified); the
Kotlin resolver at `HEAD` does not group and is not affected. It goes to the author with the approval message as a
question for #5392, to be probed before that pull request changes.

The draft on #5387 after both reviews: 352 words with the footer (`wc -w`); the draft on #5392: 111 words. Both keep the
mention first, the footer on its own line and lines of at most 120 columns. `pr-body-edit.md` differs from the live body
in the same 6 lines as before; change 2 of `## Body edit` now ends "A payload type without a tagged value class member
is resolved by core as a whole."

## Task 3 part 2

Part 2 (steps C to F) ran as a fresh continuation executor on `86f2bffe`, the merge of part 1. `RUN_DATE` is 2026-12-11
(the machine's local date; the live reads ran from 19:22Z on 2026-12-10 in UTC). Nothing was written in `<W>`, `<X>`,
`<Q>` or `<C>`; the refs were listed read-only into the executor's scratchpad.

- Step C, the search right before the texts, GET and read-only GraphQL only: #5387 open, not a draft, head `PUB`,
  `REVIEW_REQUIRED`, last update 2026-12-08T14:37:42Z, the same 2 comments, 6 reviews and 3 resolved review threads as
  recorded; #5392 open, not a draft, head `H5392`, last update 2026-12-10T08:07:57Z (the triage), the same 3 comments, 3
  reviews and 1 resolved thread; no maintainer comment or review on either; #5328 last comment 2026-12-07T10:44:37Z,
  #5372 last comment 2026-12-09T11:47:11Z. `gh search prs` and `gh search issues` (all states, updated on or after
  2026-12-09) for `AnnotationBasedKotlinTagResolver`, `AnnotationBasedTagResolver`, `TagResolver` and "value class":
  only #5392 and #5372, for `AnnotationBasedTagResolver`. `gh pr list --state all --search "updated:>=2026-12-09"`: 11
  pull requests, only #5392 touches `AnnotationBasedTagResolver`, `TagResolver`, `EventTag` or `extensions/kotlin/`.
  Discussions enabled, 0 discussions, GraphQL search for `TagResolver`, `EventTag` and "value class": 0. Forum
  `search.json`: `TagResolver` 0 results, `EventTag value class` and `value class tag` only release announcements and
  old unrelated topics. Live upstream `main` still `UP_MAIN` (compare `identical`). The live body still equals the base
  of `pr-body-edit.md` (6 changed lines, as before). Nothing stopped the texts.
- Refs, read-only (`for-each-ref` and `worktree list --porcelain` of `<C>`, compared with `<E>/refs-before-sdr.txt` by
  the filter of the plan): 264 `ref` and 13 `worktree` lines, equal outside `B`, `<W>`, `<X>` and `<Q>`. `B` and `<W>`
  are at `4555efa250`, `<Q>` is detached at `1cde80d10b` (the same tree `fcce9e6fab`), `<X>` at `BASE`; the fork branch
  is still `PUB`, `refs/remotes/upstream/main` still `0640e63a64`; `<W>` is clean.
- Step D: UP-0004 `updated` 2026-12-11; the search paragraph at the end of `## Prior reports`; runs 16 and 17 in
  `## Local CodeRabbit review` (its version sentence now names 0.9.9 for those runs); the subsection
  `### Independent review of AxonIQ/AxonFramework#5387 on its own merits (2026-12-11)` with both drafts verbatim, the
  six changed places of the body edit before and after, the open points for the approval (the #5392 question of
  `## Codex review of the drafts` among them) and the publication plan.
- Step E: UP-0020 `updated` 2026-12-11 and `### Relation to AxonIQ/AxonFramework#5387 (2026-12-11)`.
- Step F: the part 2 verify lines pass, except the body-edit line as written: it requires the phrase "Proposed edit of
  the pull request body (applied only after the author's approval):" exactly once in UP-0004, but the record already
  held it twice (the two CodeRabbit review subsections of 2026-12-08), so the count is 3. The same check scoped to the
  new subsection finds it once. `checkUpstreamRecords spotlessCheck` passed; `scripts/lint.sh` ran after the commit.

## Next

The approval message (upstream-contribution skill, "Approval and publication"), then publication through `/gsd-fast`
after the author's approval.

## Gates on the final head

After the verifier (2026-12-11), the orchestrator ran `g-sdr.sh` again on `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`:
JDK 21 `verify` (`verify-j21-sdr.log`), the JDK 25 test class (`test-j25-sdr.log`) and the seven commit-alone builds
(`commit-sdr-1.log` to `commit-sdr-7.log`), all `exit 0`, `UPSTREAM=292888621193010cf31637c2290113b4bc53f31b`; `<X>`
is back at `BASE`. The logs now name the final head, and the Task 2 verify line on them passes as written.
