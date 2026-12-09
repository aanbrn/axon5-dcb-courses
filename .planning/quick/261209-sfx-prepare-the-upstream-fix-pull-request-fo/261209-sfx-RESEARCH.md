# Quick Task 261209-sfx: Upstream fix PR for AxonIQ/AxonFramework#5372 (UP-0020) - Research

**Researched:** 2026-12-09
**Domain:** `AnnotationBasedTagResolver`, `ReflectionUtils#collectMatchingMethodsAndFields`, Java records, upstream contribution gates
**Confidence:** HIGH (all code read at `upstream/main` `0640e63a64` after `git fetch upstream`; propagation and dedup semantics probed with javac 25.0.5.1)

## Summary

The resolver today walks `ReflectionUtils.fieldsOf` then `ReflectionUtils.methodsOf` itself, so a tagged record component becomes two tagged members (field and accessor). `collectMatchingMethodsAndFields(type, filter)` removes record fields by name/arity/type against **all** methods **before** `filter` runs, so it drops the field of a component whose explicit accessor is not annotated, and the tag vanishes. javac puts the component annotation only on the field in that case. The maintainer's own earlier PR #4777 says a record `@EntityMember` "can still be discovered" on field or accessor, which this case contradicts, so the shared helper is the right place for the fix.

**Primary recommendation (Option A):** make the dedup in `collectMatchingMethodsAndFields` filter-aware (filter the methods first, drop a record field only when a *matching* accessor remains; about 4 changed lines in `common`), then replace the two loops in `AnnotationBasedTagResolver.taggedMembersOf` by one call `collectMatchingMethodsAndFields(payloadType, <is tagged>)`. In the promised case the tag value is the **field** value (the annotated member), which is exactly what `main` produces today, so that case does not change. The only changed outcome of the whole PR is the record whose field and accessor are both tagged (`UpperCased`: `{c-1, C-1}` becomes `{C-1}`), which the issue already named and which the maintainer's suggested helper implies.

<user_constraints>
## User Constraints (no CONTEXT.md; the task brief and ADR-0013 act as constraints)

- Prepare only: do not push, post or write code into the clone. The branch/PR goes out only after the author approves (ADR-0013 Publication, steps 1 to 7).
- ADR-0013 amendment of 2026-12-08, "Scope of a fix": a fix PR changes no existing behaviour unless the maintainers ask for it. Here the maintainer asked for `collectMatchingMethodsAndFields`; the unavoidable behaviour change (`UpperCased`) must be named in the PR body.
- Keep the PR small and parity-focused: the promised case plus the double-evaluation fix, no exotic cases (size is a proxy; judge by clarity, never cut meaningful tests for a number).
- Never run `coderabbit update`, `--api-key` or `--config`; one Maven build at a time; never `install`.
</user_constraints>

## Verified facts about the code (upstream/main `0640e63a64`)

### Resolver (`eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java`) [VERIFIED: read via `git show upstream/main:<path>`]
- Cache: `ClassValue<List<TaggedMember>>`, computed by `taggedMembersOf(payloadType)` (l.96-101).
- `taggedMembersOf` (l.116-129): loop over `ReflectionUtils.fieldsOf(payloadType)` calling `taggedMemberOf(field, field.getName())`, then loop over `ReflectionUtils.methodsOf(payloadType)` calling `taggedMemberOf(method, getMemberIdentifierName(method))` and `assertValidTagMethod(method)` for tagged methods; returns `List.copyOf(...)`. Fields first, then methods; order is not semantically relevant because `resolve` collects into `Collectors.toSet()` (l.110-113).
- `taggedMemberOf` (l.131-139) is generic `<M extends AnnotatedElement & Member>`; keys come from `AnnotationUtils.findAllAnnotationAttributes(member, EVENT_TAG_ANNOTATION)` mapped through `attributes.get("key")` and `.distinct()`. It handles direct, repeated (`@EventTags`) and meta-annotated occurrences.
- `getMemberIdentifierName(Member)` (l.218-223) returns `member.getName()` for a `Field` and strips a `get` prefix only for a `Method`, so it can serve both kinds.
- `tagsFrom` (l.141-161) reads via `ReflectionUtils.getMemberValue(member, payload)`, `null` gives no tag, and failures become `TagResolutionException("Failed to resolve tag from field: " | "method: " + name)`. `TagResolutionException` has private constructors (l.250-258).
- Header: `Copyright (c) 2010-2026. Axon Framework`, class `@author Mateusz Nowak`, `@since 5.0.0`. Last functional change to the file: `a0b0e3dd2c [#3297] Resolve event tags from meta-annotated annotations`.

### `ReflectionUtils` (`common/src/main/java/org/axonframework/common/ReflectionUtils.java`) [VERIFIED: l.571-616]
```java
// l.578
private static Predicate<Field> deduplicateRecordFields(List<Method> methods) {
    return field -> methods.stream()
            .noneMatch(method -> method.getName().equals(field.getName())
                    && method.getParameterCount() == 0
                    && method.getReturnType().equals(field.getType()));
}
// l.606-616
public static List<? extends Member> collectMatchingMethodsAndFields(Class<?> type, Predicate<Member> filter) {
    List<Method> methods = stream(ReflectionUtils.methodsOf(type).spliterator(), false).toList();
    Predicate<Field> deduplicateFilter = type.isRecord() ? deduplicateRecordFields(methods) : field -> true;
    var fields = stream(ReflectionUtils.fieldsOf(type).spliterator(), false).filter(deduplicateFilter);
    return Stream.concat(fields, methods.stream()).filter(filter).toList();
}
```
- Dedup runs against the **unfiltered** method list and before `filter`; only for `type.isRecord()` (the `isRecord()` guard came from #4777, "Only deduplicate fluent accessors for records", merged 2026-07-24).
- Uses the same `methodsOf` (includes interface methods, super classes) and `fieldsOf` (subtype first) the resolver uses today, so member discovery, inheritance and order (fields, then methods) stay identical for non-records.
- Callers on main: `AnnotatedEntityMetamodel` l.347 (`hasEntityMembers`, filter `isAnnotatedWith(EntityMember.class)`) and l.606 via `collectMethodsAndFields` (filter `it -> true`). Tests: `ReflectionUtilsTest` nested `CollectAnnotatedMethodsAndFieldsTest` (`Foo`, `Bar` record, `Baz`; 3 tests, AssertJ).
- `AnnotationUtils.isAnnotatedWith(Class)` (l.615) returns `Predicate<Member>` based on `isAnnotationPresent`; do not use it for the resolver: keep the exact `findAllAnnotationAttributes` semantics (repeatable container and meta-annotations) by writing the predicate from `tagKeysOf`.

### `@EventTag` / `@EventTags` [VERIFIED: EventTag.java l.99 and EventTags.java l.30]
`@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE})`, `@Retention(RUNTIME)`, `@Repeatable(EventTags.class)`; Javadoc says "Field or method level annotation". No `RECORD_COMPONENT`, no `PARAMETER`.

### javac propagation (JLS 8.10.3), probed in this session (javac 25.0.5.1, local annotation clones, scratch outside the clone)
```
Plain         (@Tag on component):                  field=true accessor=true  component=false ctorParam=false | current=[Method:courseId] proposed=[Method:courseId]
Explicit      (explicit unannotated accessor):      field=true accessor=false component=false ctorParam=false | current=[]               proposed=[Field:courseId]
ExplicitBoth  (explicit accessor also @Tag):        field=true accessor=true  component=false ctorParam=false | current=[Method:courseId] proposed=[Method:courseId]
AccessorOnly  (@Tag only on explicit accessor):     field=false accessor=true component=false ctorParam=false | current=[Method:courseId] proposed=[Method:courseId]
AllTargets    (annotation with PARAMETER+RECORD_COMPONENT): field=true accessor=true component=true ctorParam=true | ... [Method:courseId]
AllTargetsExplicitCtor:                              field=true accessor=true component=true ctorParam=false
Compact (compact canonical constructor):             field=true accessor=true component=false ctorParam=false
```
`current` is a copy of today's `collectMatchingMethodsAndFields` logic, `proposed` is the filter-first dedup of Option A. Conclusions: (1) with the existing targets the annotation lands on field and implicit accessor only; (2) an explicit accessor never receives the component annotation; (3) adding `RECORD_COMPONENT` is useless for this fix (present on the component, but field and accessor still carry it) and would widen public API, so do not touch `@EventTag`/`@EventTags` targets.

## Options (compared)

| Option | Change | Size | Behaviour | Verdict |
|---|---|---|---|---|
| **A. Filter-aware dedup in `collectMatchingMethodsAndFields` + resolver uses it** | `common`: filter methods first, filter fields, dedup record field only against matching methods (about 4 lines + Javadoc sentence). `eventsourcing`: replace both loops by one call + predicate; net fewer lines. | smallest, one idea | promised case tagged from the field; plain, accessor-only and both-tagged records give one member; non-records identical; `hasEntityMembers` stops losing an `@EntityMember` component with an unannotated explicit accessor (same bug class, same direction) | **Recommended** |
| B. Resolver-only post-processing | Call the helper with the filter, then for records re-add tagged fields it dropped whose same-named accessor is not in the result | about 10-12 resolver lines, re-implements the helper's name/arity/type matching | zero effect outside the resolver | Fallback if the maintainer does not want `ReflectionUtils` semantics touched |
| C. Pass a smarter predicate into the helper | none possible | n/a | the filter runs after the dedup and sees one member at a time, so it can never bring a dropped field back | Not viable (verified from the code above) |
| D. Keep own loops, skip a record field when its accessor is tagged | resolver only, no use of the helper | smallest resolver diff | does not "use `collectMatchingMethodsAndFields`", which the maintainer suggested and we offered | Reject |

Option A matches the Javadoc intent "deduplicated" (a field is a duplicate only if its accessor is also in the result) and the explanation in #4777, so it is a bug fix of the helper, not a new feature.

### Sketch (design only, to be coded by the executor in a fresh worktree)
```java
// ReflectionUtils
public static List<? extends Member> collectMatchingMethodsAndFields(Class<?> type, Predicate<Member> filter) {
    List<Method> methods = stream(ReflectionUtils.methodsOf(type).spliterator(), false).filter(filter).toList();
    Predicate<Field> deduplicateFilter = type.isRecord() ? deduplicateRecordFields(methods) : field -> true;
    var fields = stream(ReflectionUtils.fieldsOf(type).spliterator(), false)
            .filter(filter)
            .filter(deduplicateFilter);
    return Stream.concat(fields, methods.stream()).toList();
}
// AnnotationBasedTagResolver
private List<TaggedMember> taggedMembersOf(Class<?> payloadType) {
    return ReflectionUtils.collectMatchingMethodsAndFields(payloadType, this::isTagged)   // isTagged = !tagKeysOf(member).isEmpty()
                          .stream()
                          .map(this::taggedMemberOf)        // name via getMemberIdentifierName(member); keys via tagKeysOf
                          .toList();                         // assertValidTagMethod(method) for Method members, as today
}
```
Notes: `taggedMemberOf` is generic over `AnnotatedElement & Member` and the helper returns `List<? extends Member>`, so take a `Member` and use `instanceof AnnotatedElement`/cast, or branch on `Field`/`Method`. `Predicate<Member>` composes with `Stream<Field>.filter` (`Predicate<? super Field>`). Keep `assertValidTagMethod` exactly where it is (cache-compute time, so a failure is not cached, as now). Update the Javadoc of `collectMatchingMethodsAndFields`/`collectMethodsAndFields`/`deduplicateRecordFields` (accessor must also match the filter) and one sentence in the resolver class Javadoc (a tagged record component is resolved once, from its accessor when that is tagged, otherwise from its field). Fragment-style `@param` tags (CLAUDE.md), `{@link}` for classes, no spec/plan references (`.claude/rules/javadoc-no-spec-references.md`).

### Which value becomes the tag (decision for the promised case)
The value of the **annotated member**: field value in the explicit-unannotated-accessor case. Reasons: (1) that is what `main` yields today for `ExplicitAccessor` (`c-1`) and for any non-record tagged field, so parity and no behaviour change; (2) `@EventTag` Javadoc defines the value as read from the tagged "field or method"; (3) the issue's own `R` example would otherwise silently start calling a user-written accessor (`toUpperCase()`) that the user did not annotate. The "read through the accessor" idea of the earlier issue draft is not needed and is dropped (the maintainer chose the helper approach).

### Outcome table (main today vs after Option A), from the issue's reproducer records
| Record | main | after |
|---|---|---|
| `CourseCreated(@EventTag String courseId)` | `{courseId=c-1}` (2 members) | same tags, 1 member |
| `ExplicitAccessor` (explicit, unannotated accessor) | `{c-1}` from the field | `{c-1}` from the field (naive use of the helper: `{}`) |
| `AccessorOnly` | `{c-1}` from the accessor | same |
| `UpperCased` (component and explicit accessor both `@EventTag`, accessor upper-cases) | `{c-1, C-1}` | `{C-1}` (**only behaviour change**; the maintainer's suggested helper implies it; the issue named it) |
| Mixed keys: component `@EventTag(key="a")` plus explicit accessor `@EventTag(key="b")` | both tags | only the accessor's tag; exotic, accept, mention in one clause or not at all, do not test |

## Existing tests and conventions to match
- `eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java` [VERIFIED: read]: package-private class, field `private final AnnotationBasedTagResolver tagResolver`, helper `anEventMessage(Object payload)` at the bottom (`new GenericEventMessage(new MessageType("event"), payload)`), `@Nested` classes with local fixtures (`RecordTests` l.61 holds `TestRecord`, `NullableRecord`; `ComplexCases`, `CollectionTests`, `InvalidMethodTests`, `InheritanceAndVisibilityTests`, ...). Plain `org.junit.jupiter.api.Assertions.*` (`assertEquals`, `assertTrue`, `assertThrows`), `// given`, `// when`, `// then` comments, names `shouldXxx`, no `@DisplayName`. Fixtures are package-private records/static classes declared inside the nested class.
- `common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java` [VERIFIED: read]: nested `CollectAnnotatedMethodsAndFieldsTest` with `Foo`, `Bar` (record), `Baz`; AssertJ `assertThat(members).hasSize(2)` / `.extracting(Member::getName).containsExactlyInAnyOrder(...)`; names like `findAllMethodsAndFieldsOnRecord`.
- Upstream `CLAUDE.md` rules [VERIFIED: read]: JUnit 5 + AssertJ (prefer AssertJ over plain JUnit assertions), `// given`, `// when`, `// then`, `@Nested` grouping, no `@DisplayName`, no mocks, events via `EventTestUtils` (the resolver test predates this and uses its local helper; keep the local helper for parity and use AssertJ in the new tests).
- Records as test fixtures are fine: the project builds with `java.version` 21 (`pom.xml` l.73, `.java-version` 21.0) and existing nested records are already used.

### Tests to add (tracer first; red on main unless stated)
1. `ReflectionUtilsTest.CollectAnnotatedMethodsAndFieldsTest`: record whose explicit accessor is not matched but whose field is, filter on the field only: result is exactly the field (**red on main**: empty). Record where field and accessor both match: only the accessor (green on main; pins the dedup). Optionally a record whose accessor matches and field does not. Existing three tests stay unchanged.
2. `AnnotationBasedTagResolverTest.RecordTests` (or a new `@Nested class RecordAccessorTests`): (a) component tag with explicit unannotated accessor that upper-cases: tags are `{courseId=<field value>}` (the promised case; green on main, guards against naive helper use); (b) component tag plus tagged explicit accessor: exactly the accessor value (**red on main**, the tracer: two values today); (c) tag only on the explicit accessor: one tag; (d) plain record with `@EventTags`/two keys: one tag per key (optional). Fixture accessors must not call each other; assert on the `Set<Tag>` contents (`containsExactlyInAnyOrder` / `isEqualTo`).
3. No test for the mixed-key case and none for Kotlin `@JvmRecord`.

## Upstream contribution rules [VERIFIED unless noted]
- Target branch: `main`. Issue milestone is "Release 5.5.0" and every recent PR merges into `main` (e.g. #5359, #5380, #5364); `axon-5.4.x` exists but backports are done by maintainers via a `/backport` comment (`.github/workflows/backport.yml`: issue_comment starting with `/backport`, author association OWNER/MEMBER/COLLABORATOR). No new 5.4.x work from us.
- Branch name: our prior PRs used `enhancement/<issue>/<slug>`, and #5359 (a `Type: Bug`) used `enhancement/5350/...`; contributors also use `bug/<issue>/<slug>` (#5360, #5380). #5372 has only the label `Priority 4: Would` and no type, and was filed as an enhancement request. Use `enhancement/5372/resolve-record-component-once`. Not a gate (governance applies to this repo, not to the fork).
- Commit: subject `[#5372] <imperative sentence>` (e.g. `[#5372] Resolve a tagged record component once`), body wrapped at 72, trailer with the attribution line the executing session is told to use (earlier plans guard `awk 'length > 72'` and a trailer on every commit). Fold fixes into the commit that introduced the code (ADR-0013 step 5).
- PR: title as plain sentence (#5359 style), body starts `Resolves #5372`, one line per paragraph and list item (GitHub renders single newlines), a short "Verification" bullet list with the exact Maven command and JDKs, footer `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`. There is no `pull_request_template.md` upstream (`git ls-tree` of `.github` shows none). Labels and milestone are set by maintainers; CodeRabbit comments automatically.
- CLA: signed long ago (memory note); skip the question.
- Style: `axon_code_style.xml` (CONTRIBUTING.md names it), 4-space indent, Javadoc on non-private members, license header `Copyright (c) 2010-2026. Axon Framework` already present; no new files are planned, so no header or `@author` work. Docs: the reference guide (`docs/reference-guide/modules/events/pages/event-publishing.adoc` l.228-254) does not mention records, so no page needs a change; release notes are written by maintainers at release time (not part of contributor PRs; confirmed only by absence in recent merged PRs, so [ASSUMED]).
- Search right before the text goes to the author (ADR-0013). State on 2026-12-09, GET only: open PRs touching the relevant files: #5332 (`ReflectionUtils.java` and its test, but only `collectSealedHierarchyIfSealed`/new `collectConcreteSealedTypes` hunks around l.638+ and an appended test; no overlap with l.571-616, expect a trivial rebase), #4948 (`AnnotatedEntityMetamodel.java`, untouched by Option A), #5387 (our Kotlin resolver, no overlap, see below). No open PR touches `AnnotationBasedTagResolver.java`, `EventTag.java` or `collectMatchingMethodsAndFields`; `gh search prs "collectMatchingMethodsAndFields"` finds only merged #4777 and #3975. #5374 is CLOSED. Repeat the full recorded search (ADR-0013) before drafting the text.

## Gate recipes (from UP-0001/UP-0004 and the #5350/#5326/#5328 quick tasks; all re-checked present in this environment)
Setup: new worktree of the author's fork clone outside this repo, e.g. `R=/Users/afanasyev/.cache/af-5372`, `W=$R/wt`, `git -C /Users/afanasyev/Development/AxonFramework fetch upstream` then `git worktree add -b enhancement/5372/resolve-record-component-once $W upstream/main` (HEAD of the main working tree is on `enhancement/5328/tag-resolver-property-access-strategy`; do not touch it nor the worktrees under `/Users/afanasyev/.cache/af-5326`, `af-5328`, `af-5350`, `af-qodana`). Record the refs before and after as earlier tasks did. Sync with `upstream/main` before every verification and before publication.

- **Tracer first:** write the red tests (1 and 2b above), confirm red on the base, then implement.
- **Maven, one build at a time, never `install`, `cd $W &&` each time:**
  `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk ./mvnw -B -V -pl common,eventsourcing,modelling,test -am verify` (JDK 21, whole `verify` includes checkstyle; `modelling` and `test` consume the changed helper/resolver via `AnnotatedEntityMetamodel` and `ChildEntityEventTaggingTest`). Then on JDK 25 only the changed test classes: `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-25.jdk ./mvnw -B -V -pl common,eventsourcing -am test -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false`. Optionally also `extensions/kotlin/kotlin` (and `docs/_samples-kotlin`) to show #5387-independent Kotlin tests stay green. Log with `HEAD=`/`UPSTREAM=` header lines as in `/Users/afanasyev/.cache/af-5350/evidence/`. Each commit builds on its own with `-DskipTests`.
- **Formatter (ADR-0013 step 3):** `IDEA_PROPERTIES=$R/idea/idea.properties "/Users/afanasyev/Applications/IntelliJ IDEA.app/Contents/bin/format.sh" -dry -s $W/axon_code_style.xml <changed .java files>` with an `idea.properties` whose `idea.config.path`, `idea.system.path`, `idea.log.path` and `idea.plugins.path` point into `$R/idea` (copy the layout of `/Users/afanasyev/.cache/af-5350/idea`). Judge only added lines; no added line may need reformatting.
- **Qodana (step 4):** separate detached worktree `$R/qodana-wt` at the head, `docker run --rm --user 501:20 --volume $R/qodana-wt:/data/project --volume /Users/afanasyev/Development/AxonFramework/.git:/Users/afanasyev/Development/AxonFramework/.git --volume $R/qodana/cache:/data/cache --volume $R/qodana/results:/data/results <image from the linter: line of /Users/afanasyev/Development/axon5-dcb-courses/qodana.yaml> scan --profile-path /data/project/.idea/inspectionProfiles/Project_Default.xml --diff-start=<merge base> --print-problems --property=idea.headless.enable.statistics=false` (the **committed IDE profile**; `qodana.recommended` skips test sources, see memory `qodana-recommended-skips-tests`). Prove the scope first with a **planted probe** (an unused private method `qodanaPlantedProbe` in `ReflectionUtilsTest` or the resolver test, committed on a dangling detached commit, never on a branch, then check the head out again). Copy, never move, the Maven cache `/Users/afanasyev/.cache/af-5328/kotlin/qodana/cache/.m2` into `$R/qodana/cache/.m2`. Accepted unavoidable kinds on reflection fixtures (`UnusedSymbol`, `unused`, `SameReturnValue`, `FieldCanBeLocal`, `EmptyMethod`) are the existing precedent; no suppression, no baseline. Docker/colima is running; the image digest in `qodana.yaml` is the one to use at run time (it differs from older logs).
- **Local CodeRabbit (second amendment 2026-12-06):** `CODERABBIT=$(MISE_ENV=upstream mise which coderabbit)` (resolves to `/Users/afanasyev/.local/share/mise/installs/http-coderabbit/0.9.7/coderabbit`, `--version` printed 0.9.7 now); before every run compare `"$CODERABBIT" --version` with the pin `0.9.7` in `mise.upstream.toml`, on mismatch `MISE_ENV=upstream mise install --force http:coderabbit` and re-check, and check again after each run (the CLI replaces itself). Then, inside `$W`: `git fetch upstream`; `MERGE_BASE=$(git merge-base HEAD upstream/main)`; `"$CODERABBIT" review --committed --base-commit "$MERGE_BASE" --plain` (add `--fresh` for the whole patch). No `--config`, no `--api-key`, never `coderabbit update`; Free limit 3 reviews/hour. Every finding fixed in the introducing commit (with a test for a defect) or answered with a reason; record each run in the UP-0020 record section `Local CodeRabbit review` (`docs/templates/upstream-record.md`). Runs after the review rounds close and the branch is synced, before the final review.
- **Independent fresh-agent review rounds** (step 5), then final review (step 6) that also checks every claim of the PR body against the code; then author approval (step 7) before any push or comment.

## Pitfalls
1. **Filter runs after dedup.** A predicate passed into the current helper can never rescue the dropped field; any fix must change where the filter is applied or post-process (Options A/B).
2. **Resolver must keep `assertValidTagMethod` and name derivation.** Field name unchanged; method name via `getMemberIdentifierName` (strips `get` only for methods); the record accessor `courseId()` keeps `courseId` as the key, the field has the same name, so keys agree between field-only and accessor-only cases.
3. **Behaviour change to disclose in the body:** `UpperCased` yields only the accessor's value, and the helper now keeps an `@EntityMember` component field when its explicit accessor is not annotated (`AnnotatedEntityMetamodel.hasEntityMembers`), which previously reported no members. State both in one or two sentences with the "ADR scope" reasoning: the first is what the maintainer's suggestion implies, the second is the same defect in the helper's other caller. Run `modelling` and `test` modules to show nothing else moves. Mixed-key records (see table) are a known narrowing of the same kind.
4. **`ReflectionUtilsTest` existing `findAllMethodsAndFieldsOnRecord`** (record `Bar(String xfield)` plus private `xmethod`, filter `startsWith("x")`) must still return `xfield` and `xmethod`; with Option A the accessor matches, so the field is still deduplicated. Verified by reasoning, to be confirmed by the run.
5. **Do not touch `@EventTag` targets** (`RECORD_COMPONENT` adds public API and does not remove the field/accessor duplicates; probe above).
6. **Interplay with #5387 (`AnnotationBasedKotlinTagResolver`, OPEN, REVIEW_REQUIRED, MERGEABLE):** no conflict and no dependency. #5387 changes only `extensions/kotlin/**` and docs (`eventsourcing.adoc`, `index.adoc`, `reflection.adoc`, `event-publishing.adoc`, a sample); it reads `common` and `eventsourcing` unchanged. The Kotlin resolver does its **own** discovery with `ReflectionUtils.fieldsOf`/`methodsOf` (AnnotationBasedKotlinTagResolver.kt l.98-104) and delegates the whole payload to a core `AnnotationBasedTagResolver` unless a value-class member needs special reading (`differsFromDefault`), so Java records go through core and gain the fix. Only a Kotlin `@JvmRecord` payload that also has a value-class member would keep the double evaluation in the Kotlin path, and its Javadoc claim that members are found "as the `AnnotationBasedTagResolver` finds them" drifts for records. Out of scope; at most one neutral sentence in the PR body, or none.
7. **#5332** edits `ReflectionUtils.java` and its test in different hunks (sealed types, around l.638 and an appended test): rebase is trivial, but sync before verifying.
8. **Tests compiled with `-parameters`?** Irrelevant here: nothing reads parameter names; records are compiled for Java 21 so they are fine in test sources. [ASSUMED for `-parameters`; not checked in the POM].
9. **Fixture visibility:** nested records are package-private inside `@Nested` inner classes; reflective access goes through `ReflectionUtils.getMemberValue`/`ensureAccessible` as for the existing `TestRecord`, so keep fixtures in the same style.

## Don't hand-roll
| Problem | Use |
|---|---|
| Record field/accessor dedup | `ReflectionUtils.collectMatchingMethodsAndFields` (fixed filter-aware), not a second implementation in the resolver |
| Key extraction incl. `@EventTags` and meta-annotations | existing `AnnotationUtils.findAllAnnotationAttributes` via the resolver's `taggedMemberOf` |
| Reading values | `ReflectionUtils.getMemberValue` |

## Assumptions Log
| # | Claim | Risk if wrong |
|---|---|---|
| A1 | Release notes are not part of contributor PRs | A maintainer may ask for a note; trivial |
| A2 | `-parameters` is not needed by any new test | None expected |
| A3 | Changing the helper's filter-dedup semantics is acceptable to the maintainer (it is his helper and his #4777 reasoning); if not, switch to Option B | Rework of about 10 lines; the design questions are already answered |
| A4 | Branch name `enhancement/5372/...` suits an issue with no `Type:` label | Cosmetic |

All other claims above are verified against code read or probes run in this session.

## Validation Architecture
| Property | Value |
|---|---|
| Framework | JUnit 5 + AssertJ, Maven Surefire, checkstyle in `verify` |
| Quick run | `JAVA_HOME=<jdk21> ./mvnw -B -pl common,eventsourcing -am test -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false` |
| Full | `./mvnw -B -V -pl common,eventsourcing,modelling,test -am verify` (JDK 21), changed classes again on JDK 25 |
| Wave 0 gaps | none; the test classes exist, no new framework or fixture module is needed |

## Environment Availability
| Dependency | Available | Version |
|---|---|---|
| Upstream clone + `upstream` remote | yes | fetched; `upstream/main` = `0640e63a64` |
| JDK 21 / 25 Temurin | yes | `/Library/Java/JavaVirtualMachines/temurin-21.jdk`, `temurin-25.jdk` |
| IntelliJ formatter | yes | `/Users/afanasyev/Applications/IntelliJ IDEA.app/Contents/bin/format.sh` |
| Docker (colima) for Qodana | yes | server 29.10.0, colima running |
| CodeRabbit CLI | yes | 0.9.7 via `MISE_ENV=upstream mise which coderabbit` |
| `gh` | yes | GET and `pr`/`issue` reads worked |

## Sources
- Code read at `upstream/main` `0640e63a64` (`git show`): `AnnotationBasedTagResolver.java`, `ReflectionUtils.java` (l.571-616), `EventTag.java`, `EventTags.java`, `AnnotationUtils.java` (l.615), `AnnotatedEntityMetamodel.java` (l.347, 606), `AnnotationBasedTagResolverTest.java`, `ReflectionUtilsTest.java`, `CLAUDE.md`, `AGENTS.md`, `CONTRIBUTING.md`, `.claude/rules/*`, `.github/workflows/backport.yml`; branch `origin/enhancement/5328/kotlin-tag-resolver` (`AnnotationBasedKotlinTagResolver.kt`, diff stat vs upstream/main).
- GitHub (GET only): issue #5372 (labels, assignee `aanbrn`, milestone Release 5.5.0, all 3 comments), PR #5359 (format precedent), #5387 (open), #4777 (merged, rationale for the record dedup), #5332 and #4948 (open, file overlap).
- Repo records: `docs/upstream/0020-record-component-tag-resolved-twice.md`, `0004-tag-resolver-value-classes.md`, ADR-0013, `docs/tooling.md` section "Upstream pull request review", earlier quick-task plans and evidence logs under `/Users/afanasyev/.cache/af-5350/evidence/`.
- Probe: `/private/tmp/claude-501/s/393441276428/scratchpad/probe/Probe.java` (javac 25.0.5.1; copies of the helper logic, no Axon jars, nothing written into the clone).

**Valid until:** about 2026-12-16 (upstream `main` moves daily; re-fetch and re-search before branching and before the text).
