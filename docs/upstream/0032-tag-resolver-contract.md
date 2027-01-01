---
id: "UP-0032"
product: "axon"
product-version: "5.5.0-SNAPSHOT"
status: "fixed-upstream"
workaround: false
upstream:
  [
    "https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865",
    "https://github.com/AxonIQ/AxonFramework/issues/5432",
    "https://github.com/AxonIQ/AxonFramework/issues/5433",
    "https://github.com/AxonIQ/AxonFramework/issues/5434",
    "https://github.com/AxonIQ/AxonFramework/issues/5435",
    "https://github.com/AxonIQ/AxonFramework/issues/5436",
    "https://github.com/AxonIQ/AxonFramework/pull/5437",
    "https://github.com/AxonIQ/AxonFramework/pull/5439",
    "https://github.com/AxonIQ/AxonFramework/pull/5440",
  ]
reported: "2026-12-11"
updated: 2027-01-01
---

# UP-0032: `AnnotationBasedTagResolver` has no written contract for the members and values it tags

## Symptom

`AnnotationBasedTagResolver` of Axon Framework had no written contract until release 5.4.4 of 2026-12-30, which holds
the docs of AxonIQ/AxonFramework#5437. On 2026-12-11, on upstream `main`, the class Javadoc of the resolver, the Javadoc
of `@EventTag` and `@EventTags` and the guide section "Event tagging" described tagged fields and methods, inherited
members, the default key and the explicit key, the stripped `get` prefix of a getter, repeated annotations and
meta-annotations, `Iterable` and `Map` values and `null` values. Whatever else JVM reflection returned for a payload
type was tagged as well, without a written promise.

This mattered on 2026-12-11 because a second resolver had to state what it repeats. The opt-in Kotlin resolver of
AxonIQ/AxonFramework#5387 had the boundary rule that it supports nothing beyond `AnnotationBasedTagResolver`, and that
rule had no written ground. The rule of today is in the section Contract of
[UP-0004](0004-tag-resolver-value-classes.md). Gray zones surfaced one at a time as side effects of reviews: the static
members that core reads (the question of
[comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810)), the boxed getter that
`@JvmExposeBoxed` adds to a value class property, and the record component of
[UP-0020](0020-record-component-tag-resolved-twice.md).

The impact on this repository is none in code: its event payloads are Kotlin classes whose tagged members are plain
properties. On 2026-12-11 this repository pinned `axon` 5.4.1 (held by UP-0021); no released version was probed then.
The sections Minimal reproduction and Root cause describe the code of upstream `main` at the commit named below, whose
root `pom.xml` has the revision `5.5.0-SNAPSHOT`. The comparison with the first release that has the docs is in the
section "Comparison with Axon Framework 5.4.4".

## Minimal reproduction

The probe ran on 2026-12-11 against `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the merge base of upstream `main`
(`0640e63a643778973e00108e7d91ba65c35de070` at the last fetch of the local clone, 2026-12-10) with the branch of
AxonIQ/AxonFramework#5387 (`8619ea95a4d31f8050b4f95d6c32d281b8a5bc23`). The boundary rule that #5387 had then refers to
core at this base, and at that commit #5387 changed no core file. `git diff --quiet` between the merge base and that
`main` exited 0 for `AnnotationBasedTagResolver.java`, `EventTag.java`, `EventTags.java` and `ReflectionUtils.java` (and
for `AnnotationUtils.java`), so the observations also describe `main` as fetched.

The harness is a JUnit 5 test class `SlzProbeTest` in `extensions/kotlin/kotlin/src/test/kotlin`, with the Java
payloads in `extensions/kotlin/kotlin/src/test/java`, so that Java and Kotlin payloads compile in one build of a
detached checkout of the commit, with the Kotlin compiler 2.5.0 of that module. It ran with Temurin 21.0.13.1 and

```shell
./mvnw -B -V -pl extensions/kotlin/kotlin -am test -Dtest=SlzProbeTest -Dsurefire.failIfNoSpecifiedTests=false
```

Each case resolves `new GenericEventMessage(new MessageType("event"), payload)` with a new `AnnotationBasedTagResolver`
and prints one line of six fields: the case, the resolved tags sorted by key and value (or the exception and its
message), the first cause, the number of calls of a counting member, whether two payloads of equal content gave equal
tags, and the tagged members. The tagged members come from a scan that mirrors `taggedMembersOf`: every member that
`ReflectionUtils.fieldsOf` or `ReflectionUtils.methodsOf` returns and on which
`AnnotationUtils.findAllAnnotationAttributes(member, EventTag.class)` finds an occurrence, written as
`F:<declaring class>.<name>` or `M:<declaring class>.<name>/<parameter count>` with the flags `static`, `private`,
`synthetic` and `bridge` that apply. The scan is the probe's own mirror, not the output of `taggedMembersOf`. The class
path also holds the classes of the Kotlin extension; core at this commit does not consult them, because it reads every
member through `ReflectionUtils.getMemberValue` ([lines 448-457][reflection-member-value]). Each row of the probe matrix
shows its payload in declared form, so that the probe can be rebuilt. The sources, the Maven logs, the case files and
the `javap` output are kept outside the repository with the other evidence.

Run 1 probed case B1 alone. Runs 2 and 3 probed all 54 cases with the same sources, both successful; the matrix copies
run 2. Run 3 repeated run 2 byte for byte, including G1 and G10, whose values carry identity hash codes: the JVM produced
the same identity hash codes in both runs, while `same=false` in both shows that two payloads of equal content get
different tags within one run. No other value depends on the run. The form `@JvmExposeBoxed` without a use-site target
did not compile for K5 ("not applicable to target 'value parameter'"), so the matrix shows `@get:JvmExposeBoxed`, the
only change.

`javap -p` and `javap -v` of the compiled payloads show the members that the matrix names: `SlzK4` has only the getter
`java.lang.String getId-X5oRauM()`; `SlzK5` has that getter and the boxed getter `slz.SlzCourseId getId()`, both with
`@EventTag`; `SlzK12` has `getKind()` with the access flags `ACC_PUBLIC, ACC_BRIDGE` and `@EventTag`, next to the
default method of `SlzK12HasKind`; `SlzK15` carries `@EventTag` on the field `id` and on the record component `id`, not
on the accessor `id()`; `SlzK10Code` declares `public static final java.lang.String getUpper-impl(java.lang.String)`.

Drift check, as of 2026-12-11: the GitHub commits API for `main` names the same newest commit for each of the five files
as the history of the probed commit, namely `a0b0e3dd2c` (2026-10-15) for `AnnotationBasedTagResolver.java` and
`EventTag.java`, `d02a452156` (2026-01-06) for `EventTags.java`, `72da30de48` (2026-11-04) for `ReflectionUtils.java`
and `3e379a3cb3` (2026-12-02) for `AnnotationUtils.java`. Upstream `main` changed none of them after the probed commit.

## Root cause

The resolver had no written contract, so its behaviour was whatever its code and JVM reflection produced. The probe
matrix below is the observed behaviour. The classification gives each behaviour a class by these rules, in order: a
documentation sentence or a core test covers it and the observation matches with a meaningful result (intended); one
covers it and the observation disagrees (undefined); nothing covers it and the result is stable and meaningful, that is
equal payload content gives equal tags and the value is a value of the payload (incidental); nothing covers it and the
result is not stable or not meaningful (undefined). A behaviour that a documentation sentence or a core test covers only
indirectly, through a test fixture that relies on it without testing it or through a documented rule that applies to a
JVM member the source does not declare, is classified `indirect` (verifier warnings of 2026-12-11). The documentation is
the class Javadoc of `AnnotationBasedTagResolver`, the Javadoc of `@EventTag` and `@EventTags` and the guide section
"Event tagging"; the core tests are the 45 test sources outside the extensions that name `AnnotationBasedTagResolver` or
`EventTag`, chiefly `AnnotationBasedTagResolverTest`. A behaviour not classified intended is a gray zone; an `indirect`
one is asked about separately. The questions about the gray zones are collected in the section Upstream issue draft, not
here.

`taggedMembersOf` loops over `ReflectionUtils.fieldsOf` and then over `ReflectionUtils.methodsOf` of the payload type
and keeps every member with at least one `@EventTag` occurrence ([lines 116-129][resolver-members]). `fieldsOf` returns
the declared fields of the class and of every superclass ([lines 222-253][reflection-fields-of]), and `methodsOf` the
declared methods of the class, of every superclass and of every interface they declare
([lines 273-305][reflection-methods-of] and [lines 367-372][reflection-interfaces]). Neither filters by modifier, and
neither skips synthetic or bridge methods. `resolve` reads every kept member on each call and merges the tags into one
set ([lines 103-114][resolver-resolve]); `tagsFrom` and `createTagsForValue` turn a value into tags, expanding an
`Iterable` and a `Map` and calling `toString()` on anything else ([lines 141-189][resolver-values]).

### Probe matrix

| Case | Payload                                                                                                                                                            | Observed                                                                                                                                                                                                                                                                                                                    | Tagged members                                                                      | Behaviour                        |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- | -------------------------------- |
| A1   | fields `@EventTag String id = "i"` and `@EventTag(key = "k") String other = "o"`                                                                                   | `tags=[id=i, k=o]`                                                                                                                                                                                                                                                                                                          | `members=[F:SlzA1.id, F:SlzA1.other]`                                               | field-and-method-tags            |
| A2   | method `@EventTag public String getCourseId()` returning `"c"`                                                                                                     | `tags=[courseId=c]`                                                                                                                                                                                                                                                                                                         | `members=[M:SlzA2.getCourseId/0]`                                                   | default-keys                     |
| A3   | method `@EventTag public String courseId()` returning `"c"`                                                                                                        | `tags=[courseId=c]`                                                                                                                                                                                                                                                                                                         | `members=[M:SlzA3.courseId/0]`                                                      | default-keys                     |
| A4   | method `@EventTag public boolean isActive()` returning `true`                                                                                                      | `tags=[isActive=true]`                                                                                                                                                                                                                                                                                                      | `members=[M:SlzA4.isActive/0]`                                                      | default-keys                     |
| A5   | methods `get()` returning `"g"`, `getURL()` returning `"u"` and `getaway()` returning `"w"`, each `@EventTag public String`                                        | `tags=[get=g, getaway=w, uRL=u]`                                                                                                                                                                                                                                                                                            | `members=[M:SlzA5.get/0, M:SlzA5.getURL/0, M:SlzA5.getaway/0]`                      | default-keys, acronym-getter-key |
| A6   | field `@EventTag String name = "f"` and method `@EventTag public String getName()` returning `"m"`                                                                 | `tags=[name=f, name=m]`                                                                                                                                                                                                                                                                                                     | `members=[F:SlzA6.name, M:SlzA6.getName/0]`                                         | field-and-getter-same-key        |
| A7   | field `@EventTag String getName = "x"`                                                                                                                             | `tags=[getName=x]`                                                                                                                                                                                                                                                                                                          | `members=[F:SlzA7.getName]`                                                         | default-keys                     |
| A8   | field `@EventTag(key = " ") String id = "i"`                                                                                                                       | `tags=[id=i]`                                                                                                                                                                                                                                                                                                               | `members=[F:SlzA8.id]`                                                              | blank-key                        |
| A9   | method `@EventTag public String id(String suffix)` and field `@EventTag String ok = "ok"`                                                                          | `EXC org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver$TagResolutionException: The @EventTag annotated method [public java.lang.String org.axonframework.extension.kotlin.slz.SlzJavaPayloads$SlzA9.id(java.lang.String)] should not contain any parameters as none are allowed on event Tag providers` | `members=[F:SlzA9.ok, M:SlzA9.id/1]`                                                | invalid-tag-methods              |
| A10  | method `@EventTag public void touch()` and field `@EventTag String ok = "ok"`                                                                                      | `EXC org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver$TagResolutionException: The @EventTag annotated method [public void org.axonframework.extension.kotlin.slz.SlzJavaPayloads$SlzA10.touch()] should not return void`                                                                               | `members=[F:SlzA10.ok, M:SlzA10.touch/0]`                                           | invalid-tag-methods              |
| B1   | static field `@EventTag public static String KIND = "k"`                                                                                                           | `tags=[KIND=k]`                                                                                                                                                                                                                                                                                                             | `members=[F:SlzB1.KIND{static}]`                                                    | static-members                   |
| B2   | static method `@EventTag public static String kind()` returning `"k"`                                                                                              | `tags=[kind=k]`                                                                                                                                                                                                                                                                                                             | `members=[M:SlzB2.kind/0{static}]`                                                  | static-members                   |
| B3   | `enum SlzB3Color { @EventTag RED, GREEN }`, the payload is `GREEN`                                                                                                 | `tags=[RED=RED]`                                                                                                                                                                                                                                                                                                            | `members=[F:SlzB3Color.RED{static}]`                                                | enum-constants                   |
| C1   | field `@EventTag private String id = "i"`                                                                                                                          | `tags=[id=i]`                                                                                                                                                                                                                                                                                                               | `members=[F:SlzC1.id{private}]`                                                     | private-members                  |
| C2   | method `@EventTag private String secret()` returning `"s"`                                                                                                         | `tags=[secret=s]`                                                                                                                                                                                                                                                                                                           | `members=[M:SlzC2.secret/0{private}]`                                               | private-members                  |
| C3   | `SlzC3 extends SlzC3Base`, the superclass declares `@EventTag private String baseId = "b"`                                                                         | `tags=[baseId=b]`                                                                                                                                                                                                                                                                                                           | `members=[F:SlzC3Base.baseId{private}]`                                             | private-members                  |
| D1   | `record SlzD1(@EventTag String courseId)` with `"c-1"`                                                                                                             | `tags=[courseId=c-1]`                                                                                                                                                                                                                                                                                                       | `members=[F:SlzD1.courseId{private}, M:SlzD1.courseId/0]`                           | record-components                |
| D2   | `record SlzD2(@EventTag String courseId)` with the accessor `@EventTag public String courseId()` returning `courseId.toUpperCase()`, `"c-1"`                       | `tags=[courseId=C-1, courseId=c-1]` `calls=1`                                                                                                                                                                                                                                                                               | `members=[F:SlzD2.courseId{private}, M:SlzD2.courseId/0]`                           | record-accessor-value            |
| D3   | `record SlzD3(@EventTag String courseId)` with the untagged accessor `public String courseId()` returning `courseId`, `"c-1"`                                      | `tags=[courseId=c-1]`                                                                                                                                                                                                                                                                                                       | `members=[F:SlzD3.courseId{private}]`                                               | record-components                |
| E1   | `SlzE1Base` with `@EventTag public String id()` returning `"base"`, `SlzE1` overrides it `@EventTag` returning `"sub"`                                             | `tags=[id=sub]` `calls=2`                                                                                                                                                                                                                                                                                                   | `members=[M:SlzE1.id/0, M:SlzE1Base.id/0]`                                          | overridden-methods               |
| E2   | as E1, the override in `SlzE2` untagged                                                                                                                            | `tags=[id=sub]` `calls=1`                                                                                                                                                                                                                                                                                                   | `members=[M:SlzE2Base.id/0]`                                                        | overridden-methods               |
| E3   | `SlzE3Base` with `@EventTag(key = "a") public String id()` returning `"base"`, `SlzE3` overrides it `@EventTag(key = "b")` returning `"sub"`                       | `tags=[a=sub, b=sub]` `calls=2`                                                                                                                                                                                                                                                                                             | `members=[M:SlzE3.id/0, M:SlzE3Base.id/0]`                                          | overridden-methods               |
| E4   | `SlzE4Base` with field `@EventTag public String id = "base"`, `SlzE4` with field `@EventTag public String id = "sub"`                                              | `tags=[id=base, id=sub]`                                                                                                                                                                                                                                                                                                    | `members=[F:SlzE4.id, F:SlzE4Base.id]`                                              | shadowed-fields                  |
| E5   | `interface SlzE5Kind` with `@EventTag default String kind()` returning `"i"`, `SlzE5` does not override it                                                         | `tags=[kind=i]`                                                                                                                                                                                                                                                                                                             | `members=[M:SlzE5Kind.kind/0]`                                                      | interface-default-methods        |
| E6   | `interface SlzE6Identified` with `@EventTag String id()`, `SlzE6` implements it untagged returning `"impl"`                                                        | `tags=[id=impl]` `calls=1`                                                                                                                                                                                                                                                                                                  | `members=[M:SlzE6Identified.id/0]`                                                  | overridden-methods               |
| F1   | `interface SlzF1Identified<T>` with `@EventTag T id()`, `SlzF1 implements SlzF1Identified<String>` with the untagged `public String id()` returning `"impl"`       | `tags=[id=impl]` `calls=1`                                                                                                                                                                                                                                                                                                  | `members=[M:SlzF1Identified.id/0]`                                                  | bridge-methods                   |
| F2   | as F1, the implementation in `SlzF2` also `@EventTag`                                                                                                              | `tags=[id=impl]` `calls=3`                                                                                                                                                                                                                                                                                                  | `members=[M:SlzF2.id/0, M:SlzF2.id/0{synthetic,bridge}, M:SlzF2Identified.id/0]`    | bridge-methods                   |
| F3   | `SlzF3Base` with `@EventTag public Object value()` returning `"base"`, `SlzF3` overrides it with `@EventTag public String value()` returning `"v"`                 | `tags=[value=v]` `calls=3`                                                                                                                                                                                                                                                                                                  | `members=[M:SlzF3.value/0, M:SlzF3.value/0{synthetic,bridge}, M:SlzF3Base.value/0]` | bridge-methods                   |
| F4   | inner class `SlzF4Inner` with `@EventTag public String own = "o"` of `SlzF4Outer`, which has `@EventTag public String outer = "x"`                                 | `tags=[own=o]`                                                                                                                                                                                                                                                                                                              | `members=[F:SlzF4Inner.own]`                                                        | enclosing-instance               |
| G1   | fields `@EventTag String[] ids = {"a", "b"}` and `@EventTag int[] nums = {1, 2}`                                                                                   | `tags=[ids=[Ljava.lang.String;@3383649e, nums=[I@10fde30a]` `same=false`                                                                                                                                                                                                                                                    | `members=[F:SlzG1.ids, F:SlzG1.nums]`                                               | arrays                           |
| G2   | fields `Optional.of("x")` under `@EventTag(key = "o1")`, `Optional.empty()` under `o2`, `OptionalInt.of(3)` under `o3` and `new AtomicReference<>("r")` under `o4` | `tags=[o1=Optional[x], o2=Optional.empty, o3=OptionalInt[3], o4=r]`                                                                                                                                                                                                                                                         | `members=[F:SlzG2.absent, F:SlzG2.number, F:SlzG2.present, F:SlzG2.reference]`      | wrapper-values                   |
| G3   | fields `@EventTag List<List<String>> nested = List.of(List.of("a", "b"), List.of("c"))` and `@EventTag List<String> empty = List.of()`                             | `tags=[nested=[a, b], nested=[c]]`                                                                                                                                                                                                                                                                                          | `members=[F:SlzG3.empty, F:SlzG3.nested]`                                           | nested-collections               |
| G4   | field `@EventTag List<String> items = Arrays.asList("a", null)`                                                                                                    | `tags=[items=a]`                                                                                                                                                                                                                                                                                                            | `members=[F:SlzG4.items]`                                                           | null-elements-and-entries        |
| G5   | field `@EventTag Map<String, String> entries`, a `HashMap` with `null` to `"v0"`, `"k1"` to `null` and `"k2"` to `"v2"`                                            | `tags=[k2=v2]`                                                                                                                                                                                                                                                                                                              | `members=[F:SlzG5.entries]`                                                         | null-elements-and-entries        |
| G6   | the map of G5 under `@EventTag(key = "m")`                                                                                                                         | `tags=[m=v0, m=v2]`                                                                                                                                                                                                                                                                                                         | `members=[F:SlzG6.entries]`                                                         | null-elements-and-entries        |
| G7   | field `@EventTag Map<String, List<String>> groups = Map.of("k", List.of("a", "b"))`                                                                                | `tags=[k=[a, b]]`                                                                                                                                                                                                                                                                                                           | `members=[F:SlzG7.groups]`                                                          | nested-collections               |
| G8   | field `@EventTag SlzG8NullText value`, whose class overrides `toString()` to return `null`                                                                         | `EXC org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver$TagResolutionException: Failed to resolve tag from field: value` `cause=java.lang.IllegalArgumentException: A Tag's value cannot be null`                                                                                                        | `members=[F:SlzG8.value]`                                                           | null-tostring                    |
| G9   | field `@EventTag String id = ""`                                                                                                                                   | `tags=[id=]`                                                                                                                                                                                                                                                                                                                | `members=[F:SlzG9.id]`                                                              | empty-value                      |
| G10  | fields `@EventTag SlzG10Color color = SlzG10Color.RED` (an enum) and `@EventTag SlzG10Plain plain` (a class without a `toString()` override)                       | `tags=[color=RED, plain=org.axonframework.extension.kotlin.slz.SlzJavaPayloads$SlzG10Plain@21d8bcbe]` `same=false`                                                                                                                                                                                                          | `members=[F:SlzG10.color, F:SlzG10.plain]`                                          | identity-tostring                |
| K1   | `class SlzK1(@EventTag val id: String)` with `"i"`                                                                                                                 | `tags=[id=i]`                                                                                                                                                                                                                                                                                                               | `members=[F:SlzK1.id{private}]`                                                     | use-site-targets                 |
| K2   | `class SlzK2(@get:EventTag val id: String)` with `"i"`                                                                                                             | `tags=[id=i]`                                                                                                                                                                                                                                                                                                               | `members=[M:SlzK2.getId/0]`                                                         | use-site-targets                 |
| K3   | `class SlzK3(@EventTag val id: SlzCourseId)` with `@JvmInline value class SlzCourseId(val raw: String)`, `"c-1"`                                                   | `tags=[id=c-1]`                                                                                                                                                                                                                                                                                                             | `members=[F:SlzK3.id{private}]`                                                     | value-class-properties           |
| K4   | `class SlzK4(@get:EventTag val id: SlzCourseId)` with `"c-1"`                                                                                                      | `tags=[id-X5oRauM=c-1]`                                                                                                                                                                                                                                                                                                     | `members=[M:SlzK4.getId-X5oRauM/0]`                                                 | mangled-getter-key               |
| K5   | `class SlzK5(@get:EventTag @get:JvmExposeBoxed val id: SlzCourseId)`, opted in to `ExperimentalStdlibApi`, with `"c-1"`                                            | `tags=[id=SlzCourseId(raw=c-1), id-X5oRauM=c-1]`                                                                                                                                                                                                                                                                            | `members=[M:SlzK5.getId-X5oRauM/0, M:SlzK5.getId/0]`                                | boxed-getter                     |
| K6   | `class SlzK6` with `companion object { @EventTag const val KIND = "k" }`                                                                                           | `tags=[KIND=k]`                                                                                                                                                                                                                                                                                                             | `members=[F:SlzK6.KIND{static}]`                                                    | static-members                   |
| K7   | `class SlzK7` with `companion object { @JvmField @EventTag val tag = "t" }`                                                                                        | `tags=[tag=t]`                                                                                                                                                                                                                                                                                                              | `members=[F:SlzK7.tag{static}]`                                                     | static-members                   |
| K8   | `class SlzK8` with `companion object { @JvmStatic @EventTag fun kind(): String = "k" }`                                                                            | `tags=[kind=k]`                                                                                                                                                                                                                                                                                                             | `members=[M:SlzK8.kind/0{static}]`                                                  | static-members                   |
| K9   | `@JvmInline value class SlzK9Code(@EventTag val raw: String)` with `"r"`, boxed as the payload                                                                     | `tags=[raw=r]`                                                                                                                                                                                                                                                                                                              | `members=[F:SlzK9Code.raw{private}]`                                                | value-class-payload              |
| K10  | `@JvmInline value class SlzK10Code(val raw: String)` with `@get:EventTag val upper: String get() = raw.uppercase()`, `"r"`, boxed as the payload                   | `EXC org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver$TagResolutionException: The @EventTag annotated method [public static final java.lang.String slz.SlzK10Code.getUpper-impl(java.lang.String)] should not contain any parameters as none are allowed on event Tag providers`                       | `members=[M:SlzK10Code.getUpper-impl/1{static}]`                                    | value-class-payload-members      |
| K11  | `class SlzK11(@get:JvmName("courseKey") @get:EventTag val id: String)` with `"i"`                                                                                  | `tags=[courseKey=i]`                                                                                                                                                                                                                                                                                                        | `members=[M:SlzK11.courseKey/0]`                                                    | jvm-name                         |
| K12  | `interface SlzK12HasKind { @get:EventTag val kind: String get() = "i" }` and `class SlzK12 : SlzK12HasKind`                                                        | `tags=[kind=i]`                                                                                                                                                                                                                                                                                                             | `members=[M:SlzK12.getKind/0{bridge}, M:SlzK12HasKind.getKind/0]`                   | interface-default-methods        |
| K13  | `inner class SlzK13Inner { @EventTag val own = "o" }` of `class SlzK13Outer { @EventTag val outer = "x" }`                                                         | `tags=[own=o]`                                                                                                                                                                                                                                                                                                              | `members=[F:SlzK13Inner.own{private}]`                                              | enclosing-instance               |
| K14  | `open class SlzK14Base { @EventTag open val id: String = "base" }` and `class SlzK14 : SlzK14Base() { @EventTag override val id = "sub" }`                         | `tags=[id=base, id=sub]`                                                                                                                                                                                                                                                                                                    | `members=[F:SlzK14.id{private}, F:SlzK14Base.id{private}]`                          | shadowed-fields                  |
| K15  | `@JvmRecord data class SlzK15(@EventTag val id: String)` with `"i"`                                                                                                | `tags=[id=i]`                                                                                                                                                                                                                                                                                                               | `members=[F:SlzK15.id{private}]`                                                    | record-components                |

### Classification

The search terms of the evidence "no documentation sentence or core test" were run over the three documentation sources
and the 45 core test sources: tagged members with `@Override`, `static`, `Optional`, `AtomicReference`, an array type, an
empty string value or a blank key; `bridge`; tagged enum constants; non-static nested payload classes; and Kotlin
payloads. None of them found a tagged member of that kind in a core test; the scan is kept with the other evidence.

| Behaviour                   | Cases              | Observed behaviour                                                                                                                                                                                                                                                                                                                                   | Class      | Evidence                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| --------------------------- | ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| field-and-method-tags       | A1                 | A tagged field gives one tag keyed by the field name or the explicit key, with the field value as text.                                                                                                                                                                                                                                              | intended   | [Class Javadoc][resolver-javadoc], [`@EventTag` Javadoc][event-tag-javadoc] and [guide section][guide-tagging]; test `shouldResolveTagsFromFieldsAndMethods` ([test][test-fields-methods]).                                                                                                                                                                                                                                                                                                         |
| default-keys                | A2, A3, A4, A5, A7 | Without a key, a method named `get` plus an upper-case letter loses the prefix and the next letter is lower-cased (`getCourseId` gives `courseId`); any other method (`courseId`, `isActive`, `get`, `getaway`) and every field (`getName`) keeps its name.                                                                                          | intended   | [`@EventTag#key` Javadoc][event-tag-key] ("with "get" stripped for getter methods") and [`getMemberIdentifierName`][resolver-name]; test `shouldStripGetPartFromGetterMethods` ([test][test-getter]) covers `getName`, `getidentifier` and `get`.                                                                                                                                                                                                                                                   |
| acronym-getter-key          | A5                 | `getURL()` gets the key `uRL`: the prefix is stripped and only the first remaining letter is lower-cased.                                                                                                                                                                                                                                            | undefined  | The [`@EventTag#key` Javadoc][event-tag-key] says that `get` is stripped, which would give `URL`; the observed key `uRL` is neither that nor a name in the source. Code: [`stripGetterConvention`][resolver-name]. No core test has a getter whose name continues with more than one capital.                                                                                                                                                                                                       |
| field-and-getter-same-key   | A6                 | A tagged field and a tagged getter of the same name both give a tag under the same key, one with each value.                                                                                                                                                                                                                                         | incidental | [`taggedMembersOf`][resolver-members] keeps both members and [`resolve`][resolver-resolve] merges their tags; no documentation sentence or core test (searched: a field and a getter with the same default key). Duplicate tag keys are discussed in #4735.                                                                                                                                                                                                                                         |
| blank-key                   | A8                 | A key of only spaces counts as no key, and the member name is the key.                                                                                                                                                                                                                                                                               | incidental | [`annotationKeyOrMemberName`][resolver-blank-key] tests `isBlank`; the [`@EventTag#key` Javadoc][event-tag-key] speaks only of a key "left empty"; no core test with a blank key (searched: `key = " "`).                                                                                                                                                                                                                                                                                           |
| invalid-tag-methods         | A9, A10            | A tagged method with a parameter or a `void` return fails the whole resolution with `TagResolutionException`, also when other members are valid.                                                                                                                                                                                                     | intended   | [`@EventTag` Javadoc][event-tag-method] ("must contain no parameters and returns non-void value") and [`assertValidTagMethod`][resolver-valid-method]; tests `shouldThrowExceptionForVoidMethod` and `shouldThrowExceptionForMethodWithParameters` ([tests][test-invalid-methods]).                                                                                                                                                                                                                 |
| static-members              | B1, B2, K6, K7, K8 | Tagged static fields and methods of the payload class are read and tagged. Kotlin places a companion `const val`, a `@JvmField` and a `@JvmStatic` function as static members of the payload class, so they are tagged too. The value belongs to the class, not to the instance.                                                                     | incidental | [`fieldsOf`][reflection-fields-of] and [`methodsOf`][reflection-methods-of] do not filter static members; no documentation sentence or core test: the [class Javadoc][resolver-javadoc], the [`@EventTag` Javadoc][event-tag-javadoc] and the [guide section][guide-tagging] name fields and methods without modifiers, and no core test has a tagged static member (searched: `static`). Asked in [comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810). |
| enum-constants              | B3                 | An `@EventTag` on an enum constant tags every constant of that enum with the tagged constant: the payload `GREEN` gets `RED=RED`.                                                                                                                                                                                                                    | undefined  | An enum constant is a static field of the enum class, which [`fieldsOf`][reflection-fields-of] returns like B1; no documentation sentence or core test (searched: tagged enum constants). The value is not a value of the payload.                                                                                                                                                                                                                                                                  |
| private-members             | C1, C2, C3         | Private fields and methods, also those of a superclass, are made accessible and tagged.                                                                                                                                                                                                                                                              | intended   | [Class Javadoc][resolver-javadoc] ("Supports inherited fields and methods"); test `shouldResolveAllFieldsAndMethodsRegardlessOfVisibility` ([test][test-visibility]).                                                                                                                                                                                                                                                                                                                               |
| record-components           | D1, D3, K15        | A tagged component of a Java record gives its value once. The field and the implicit accessor both carry the annotation and both are read (#5372); with an untagged explicit accessor (D3), and for a Kotlin `@JvmRecord` class (K15, annotation on the field and the record component), only the field is a tagged member.                          | intended   | Test `shouldResolveTagsFromRecord` ([test][test-record]). The double read is AxonIQ/AxonFramework#5372 ([UP-0020](0020-record-component-tag-resolved-twice.md)), changed by #5392, merged on 2026-12-28 for 5.5.0.                                                                                                                                                                                                                                                                                  |
| record-accessor-value       | D2                 | A record whose tagged explicit accessor returns another value than the component field gets both values under the component's key; the accessor is invoked once, and the field is read directly.                                                                                                                                                     | incidental | [`taggedMembersOf`][resolver-members] and [`getMemberValue`][reflection-member-value]; no documentation sentence or core test (searched: explicit record accessors). Reported in #5372 ([UP-0020](0020-record-component-tag-resolved-twice.md)); #5392, merged for 5.5.0, gives only the value of the accessor.                                                                                                                                                                                     |
| overridden-methods          | E1, E2, E3, E6     | A tagged method declared by a superclass or an interface is invoked through virtual dispatch, so the override's value is tagged under the key of every tagged declaration (`a` and `b` in E3), also when the override itself is untagged (E2, E6). Each tagged declaration invokes the override once (two calls in E1 and E3).                       | incidental | [`methodsOf`][reflection-methods-of] returns every declaration and [`getMemberValue`][reflection-member-value] invokes each; the [class Javadoc][resolver-javadoc] says "Supports inherited fields and methods" without addressing overrides, and no core test overrides a tagged method (searched: `@Override`). #5392, merged for 5.5.0, invokes such a method once.                                                                                                                              |
| interface-default-methods   | E5, K12            | A tagged default method of an interface that the payload class does not override is tagged. For K12, Kotlin also puts a delegating `getKind()` with the flag `ACC_BRIDGE` and the annotation into the class; both members give the same tag.                                                                                                         | indirect   | The integration tests of the administration suite source events by the tag `Person`, which their interface [`PersonEvent`][person-event] declares on `@EventTag(key = "Person") default String tag()`; [`addMethodsOnDeclaredInterfaces`][reflection-interfaces].                                                                                                                                                                                                                                   |
| shadowed-fields             | E4, K14            | A field that shadows a tagged superclass field of the same name gives a second tag under the same key with the superclass field's value. For the Kotlin property override (K14), the base backing field keeps the base initializer `base`, which the property no longer returns.                                                                     | incidental | [`fieldsOf`][reflection-fields-of] returns the fields of every superclass; no documentation sentence or core test (searched: a subclass field named like a tagged superclass field). Duplicate tag keys are discussed in #4735.                                                                                                                                                                                                                                                                     |
| bridge-methods              | F1, F2, F3         | `javac` copies the annotations of a tagged generic implementation or covariant override to its synthetic bridge method, so such a method is three tagged members that dispatch to one method (three calls in F2 and F3). A tagged generic interface method with an untagged implementation (F1) is one member. The tag is the override's value once. | incidental | [`methodsOf`][reflection-methods-of] does not skip bridge methods; no documentation sentence or core test (searched: `bridge`, generic tagged interfaces). #5392, merged for 5.5.0, invokes such a method once.                                                                                                                                                                                                                                                                                     |
| enclosing-instance          | F4, K13            | For an inner class payload, the tagged fields of the enclosing instance are not read; only the inner class's own fields are tagged.                                                                                                                                                                                                                  | incidental | [`fieldsOf`][reflection-fields-of] walks superclasses, not enclosing classes, and the reference to the enclosing instance (`this$0`) is not tagged; no documentation sentence or core test (searched: non-static nested payload classes).                                                                                                                                                                                                                                                           |
| arrays                      | G1                 | An array is not expanded like an `Iterable`; its tag value is the `toString()` of the array, a type code and an identity hash code, so two payloads of equal content get different tags (`same=false`).                                                                                                                                              | undefined  | [`createTagsForValue`][resolver-values] expands `Iterable` and `Map` only and calls `toString()` otherwise, as the [`@EventTag` Javadoc][event-tag-tostring] says for values in general; no core test with an array (searched: array types). The text is identity-based.                                                                                                                                                                                                                            |
| wrapper-values              | G2                 | `Optional` and `OptionalInt` are not unwrapped: their tag values are `Optional[x]`, `Optional.empty` and `OptionalInt[3]`, so an empty `Optional` gives a tag where a `null` value gives none. `AtomicReference` gives `r`, because its `toString()` returns the value.                                                                              | undefined  | The general `toString()` sentence of the [`@EventTag` Javadoc][event-tag-tostring] yields the wrapper's own text; no documentation sentence or core test addresses wrapper types (searched: `Optional`, `AtomicReference`). The text of a wrapper is not a value of the payload as such.                                                                                                                                                                                                            |
| nested-collections          | G3, G7             | An `Iterable` is expanded one level: the `toString()` of each element is a tag, so an inner list gives `[a, b]`, and an empty `Iterable` gives no tag. A `Map` value that is a list gives its `toString()`.                                                                                                                                          | intended   | The `Iterable` and `Map` sentences of the [`@EventTag` Javadoc][event-tag-collections] ("The tag value is obtained by calling toString() on each element", "Map values are used as tag values"); tests `shouldCreateTagsFromCollection` ([test][test-collection]) and `shouldUseMapKeysWhenNoAnnotationKeyProvided` ([test][test-map]).                                                                                                                                                             |
| null-elements-and-entries   | G4, G5, G6         | `null` elements of an `Iterable` give no tag. Without a key, a `Map` entry with a `null` key or a `null` value gives no tag; with a key, only `null` values are skipped, so the value of the `null` key (`v0`) is tagged.                                                                                                                            | intended   | [`@EventTag` Javadoc][event-tag-collections] ("for each non-null element", "for each non-null value"); tests `shouldSkipTagsWithNullValue` ([test][test-collection]) and `shouldHandleNullKeysAndValues` ([test][test-map]).                                                                                                                                                                                                                                                                        |
| null-tostring               | G8                 | A value whose `toString()` returns `null` fails the whole resolution with `TagResolutionException`, caused by the `IllegalArgumentException` of `Tag`.                                                                                                                                                                                               | undefined  | The [`@EventTag` Javadoc][event-tag-tostring] says that no tag is created when `toString()` returns `null`; the observed line is the exception. [`createTagsForValue`][resolver-values] passes the `null` text to [`Tag`][tag-record], which rejects it.                                                                                                                                                                                                                                            |
| empty-value                 | G9                 | An empty string gives a tag with an empty value.                                                                                                                                                                                                                                                                                                     | incidental | [`createTagsForValue`][resolver-values] and [`Tag`][tag-record] accept it; no documentation sentence or core test (searched: empty string values). The open #4735 proposes to disallow blank values.                                                                                                                                                                                                                                                                                                |
| identity-tostring           | G10                | A value whose class does not override `toString()` is tagged with the class name and an identity hash code, so two payloads of equal content get different tags (`same=false`); an enum value is tagged with its name.                                                                                                                               | undefined  | The `toString()` sentence of the [`@EventTag` Javadoc][event-tag-tostring]; test `shouldHandleComplexTypes` ([test][test-complex]) uses a record, whose `toString()` reflects its content. The observation matches the sentence, but the text is identity-based, so the result is not meaningful.                                                                                                                                                                                                   |
| use-site-targets            | K1, K2             | Without a use-site target, Kotlin 2.5 puts `@EventTag` of a constructor property on the backing field (K1); with `@get:` it is on the getter `getId`, whose prefix is stripped (K2). Both give `id=i`.                                                                                                                                               | intended   | Fields and getter methods as in `field-and-method-tags` and `default-keys`: [`@EventTag` Javadoc][event-tag-javadoc]; tests `shouldResolveTagsFromFieldsAndMethods` ([test][test-fields-methods]) and `shouldStripGetPartFromGetterMethods` ([test][test-getter]).                                                                                                                                                                                                                                  |
| value-class-properties      | K3                 | A tagged property of a Kotlin value class type is stored in a field of the underlying type, so the tag value is the underlying value `c-1`, not the `toString()` of the value class.                                                                                                                                                                 | incidental | [`fieldsOf`][reflection-fields-of] and [`getMemberValue`][reflection-member-value] read the JVM field; no documentation sentence or core test (searched: Kotlin payloads). Reported as AxonIQ/AxonFramework#5328 ([UP-0004](0004-tag-resolver-value-classes.md)).                                                                                                                                                                                                                                   |
| mangled-getter-key          | K4                 | With `@get:EventTag`, the annotation is on the getter that Kotlin names with a hash suffix, so the key is `id-X5oRauM` and the value is the underlying value.                                                                                                                                                                                        | undefined  | [`getMemberIdentifierName`][resolver-name] strips `get` from the JVM name; no documentation sentence or core test (searched: Kotlin payloads). The key is a compiler-generated name. Reported as #5328 ([UP-0004](0004-tag-resolver-value-classes.md)).                                                                                                                                                                                                                                             |
| boxed-getter                | K5                 | `@JvmExposeBoxed` adds a second getter `getId()` that returns the value class, and Kotlin puts `@EventTag` on both getters, so one property gives two tags: `id-X5oRauM=c-1` and `id=SlzCourseId(raw=c-1)`.                                                                                                                                          | undefined  | Both getters carry the annotation (the `javap` output in the section Minimal reproduction), and [`taggedMembersOf`][resolver-members] keeps both; no documentation sentence or core test (searched: Kotlin payloads). One key is a compiler-generated name, and one property gives two values.                                                                                                                                                                                                      |
| jvm-name                    | K11                | `@get:JvmName("courseKey")` renames the getter, and the method name `courseKey` is the key.                                                                                                                                                                                                                                                          | intended   | [`@EventTag#key` Javadoc][event-tag-key] (the member name is the key) and [`getMemberIdentifierName`][resolver-name]; test `shouldStripGetPartFromGetterMethods` ([test][test-getter]) keeps a method name without the getter convention.                                                                                                                                                                                                                                                           |
| value-class-payload         | K9                 | A boxed value class payload with a tagged underlying property is tagged through the field of the box class, `raw=r`.                                                                                                                                                                                                                                 | incidental | [`fieldsOf`][reflection-fields-of] reads the field of the box class; no documentation sentence or core test (searched: Kotlin payloads).                                                                                                                                                                                                                                                                                                                                                            |
| value-class-payload-members | K10                | A tagged property that a value class payload declares compiles to a static method that takes the underlying value (`getUpper-impl(String)`), and that method fails the resolution as a tagged method with a parameter.                                                                                                                               | indirect   | [`@EventTag` Javadoc][event-tag-method] and [`assertValidTagMethod`][resolver-valid-method]; test `shouldThrowExceptionForMethodWithParameters` ([tests][test-invalid-methods]). The JVM member has a parameter.                                                                                                                                                                                                                                                                                    |

### Undefined behaviours

As probed on 2026-12-11. What release 5.4.4 leaves open of it is in the section "Comparison with Axon Framework 5.4.4".

- `acronym-getter-key`: the Javadoc promises that `get` is stripped. The key `uRL` strips it and also lower-cases the
  next letter, which gives a name that appears nowhere in the source and differs from the JavaBeans name `URL`.
- `enum-constants`: the tag of the payload `GREEN` comes from the constant `RED`, so it is not a value of the payload;
  every constant of the enum gets the same tag.
- `arrays`: the tag value is the identity-based `toString()` of the array, so equal payloads give different tags and a
  tag cannot be predicted from the content.
- `wrapper-values`: the tag value is the text of the wrapper (`Optional[x]`), not the wrapped value, and an empty
  `Optional` gives the tag `Optional.empty`, while the Javadoc creates no tag for a `null` value.
- `null-tostring`: the Javadoc says that a `null` text gives no tag; the resolution fails instead.
- `identity-tostring`: the tag value contains an identity hash code, so equal payloads give different tags.
- `mangled-getter-key`: the key is a name that the Kotlin compiler generates (`id-X5oRauM`), which appears nowhere in the
  source and can change with the compiler.
- `boxed-getter`: one property gives two tags, one under a compiler-generated key and one with the `toString()` of the
  value class.

[resolver-javadoc]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L43-L90
[resolver-resolve]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L103-L114
[resolver-members]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L116-L129
[resolver-values]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L141-L189
[resolver-blank-key]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L191-L193
[resolver-valid-method]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L195-L209
[resolver-name]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L211-L233
[event-tag-javadoc]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L26-L99
[event-tag-tostring]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L31-L44
[event-tag-collections]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L46-L77
[event-tag-method]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L79
[event-tag-key]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L104-L113
[guide-tagging]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/docs/reference-guide/modules/events/pages/event-publishing.adoc#L212-L254
[tag-record]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/messaging/src/main/java/org/axonframework/messaging/eventstreaming/Tag.java#L45-L54
[reflection-fields-of]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L222-L253
[reflection-methods-of]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L273-L305
[reflection-interfaces]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L367-L372
[reflection-member-value]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L448-L457
[test-record]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L61-L107
[test-fields-methods]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L109-L169
[test-complex]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L171-L204
[test-collection]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L206-L266
[test-map]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L311-L397
[test-invalid-methods]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L444-L470
[test-getter]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L426-L486
[test-visibility]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java#L489-L540
[person-event]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/integrationtests/src/test/java/org/axonframework/integrationtests/testsuite/administration/events/PersonEvent.java#L22-L29

## Workaround

None, and none is needed: no code of this repository depends on a gray zone. The Kotlin resolver of #5387 states its
boundary rule. The probe matrix shows core at the commit named above, before #5392 and #5439 changed it, and the
classification says where.

## Removal criteria

Not applicable while there is no workaround. The record moves to `fixed-upstream` when an Axon Framework release
documents the behaviour of `AnnotationBasedTagResolver` in its Javadoc or guide and covers it with tests.

## How to verify removal

Read the Javadoc and the guide section of that release for each behaviour of the classification, rerun the probe of the
section Minimal reproduction against the release, and compare each row with what is documented. A row that differs is
either a documented change or a new question.

## Prior reports

The search of 2026-12-11 ran before the classification, with read-only requests only (GET requests to the GitHub REST
and search APIs, one read-only GraphQL query, and GET requests to the forum's `search.json`); the responses are kept
outside the repository with the other evidence.

Issues and pull requests of every state of `AxonIQ/AxonFramework`, with `gh search issues --include-prs`:

- `AnnotationBasedTagResolver`: 12 hits. #5328 (open, the Kotlin value class property,
  [UP-0004](0004-tag-resolver-value-classes.md)), #5387 (open, the opt-in Kotlin resolver of UP-0004), #5374 (closed,
  the earlier pull request for #5328), #5372 (open) and #5392 (open, its fix), both
  [UP-0020](0020-record-component-tag-resolved-twice.md), #3297, #4308, #3910 and #5172 (meta-annotations, merged in
  #5172), #4770 (entity event filtering), #3806 and #3314 (the titles settle them).
- `EventTag`: 36 hits. Besides the above: #4735 (open, "Fine-tune `Tag` restrictions"; its body proposes to restrict
  blank or reserved tag keys and values in `Tag` itself, and its comments discuss duplicate tag keys, which one comment
  notes that `@EventTag` already produces for an `Iterable`), #3276 and #3277 (the feature request and the pull request
  that introduced the resolver; the pull request body points to its test as the description of the use cases), #4059
  and #4064 (the documentation of `@EventTag` for event dispatchers), #4538 (the migration guide for `@EventTag`), #4998
  and #5021 (an OpenRewrite recipe that tags child entity events), #4177 (sealed event hierarchies, which uses
  `@EventTag` on record components in an example), and issues and pull requests about entity routing, storage engines,
  test fixtures and the migration whose titles settle them.
- `"EventTag" static`, `EventTag inheritance`, `EventTag array`, `EventTag Optional`, `EventTag Map null`,
  `EventTag record accessor`, `TagResolver contract` and `tag resolver documentation`: no hits.
- `EventTag override`: 1 hit, #5372.
- `JvmExposeBoxed`: 2 hits, #5387 and a dependency update (#4641).

No hit asks for or describes a written contract of the members and values the resolver tags, or reports static members,
overrides, bridge methods, arrays, wrappers, nested collections or the `null` handling of a `Map` as a problem. #4735
is about `Tag` itself, not about what the resolver reads.

GitHub Discussions of `AxonIQ/AxonFramework` are enabled and hold no discussion (a total count of 0), so no discussion
search ran.

The Axoniq forum `discuss.axoniq.io`, through `search.json`: `EventTag` found 10 topics (usage questions, such as
whether a user identifier should be a tag and why `StateManager` does not use `@EventTag`, a migration report, release
announcements, and the 5.0.0-M1 feedback topic, whose author relies on `@EventTag` on a method for nested identifiers);
`event tag static` found 3 topics and `tag resolver` 12, none about the resolver; `EventTag inheritance` found only the
5.1.0 release announcement; `AnnotationBasedTagResolver`, `TagResolver`, `EventTag array` and `JvmExposeBoxed` found
nothing. No topic discusses which members or values the resolver tags.

The static-members question was asked on 2026-12-11 in
[comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810) on #5387; as of this
search no maintainer had answered it. This record refers to it and does not ask it again.

No search for an existing report was recorded before post 5 of 2026-12-21. It answers the plan of a maintainer in the
topic itself, which post 4 opened.

The search before the publication of 2026-12-28 ran on that day at 14:51Z and at 15:43Z. The first one covered the items
with `EventTag` created since 2026-12-27, the open pull requests that touch `EventTag`, `AnnotationBasedTagResolver` or
`event-publishing.adoc`, and topic 6865. The second one repeated the last two and ran `gh search issues --include-prs`
in `AxonIQ/AxonFramework` for `EventTag in:title`, `EventTag enum`, `EventTag array`, `EventTag Optional`,
`EventTag toString null`, `EventTag getter key` and `AnnotationBasedTagResolver`. Nobody had reported one of the five
cases, only #5387 touched the same files, and the topic had no post after post 5.

No search was recorded before the reply of 2026-12-29 on #5437. It answers a suggestion in the review of that pull
request.

## Local CodeRabbit review

The runs on AxonIQ/AxonFramework#5437, all on 2026-12-28 with the CLI 1.0.0, against the base
`9539f64f7ddc3c59095c20a144a899eddf300159` and in the mode OSS, as the CLI printed:

- Run 1, head `8731e1d82b`: no findings.
- Run 2, head `3eb7deef9c`: 1 minor finding. The guide said that an annotated field and an annotated getter give two
  tags, which does not hold for a record. Fixed.
- Run 3, head `bc9fc59f09`: no new findings.
- Run 4, head `83be1475cd`, the published one: no new findings.

## Upstream issue draft

Target: a discussion topic on the Axoniq forum `discuss.axoniq.io`, written as a plain human post (author decision of
2026-12-11). `CONTRIBUTING.md` of Axon Framework at the probed commit sends bugs, feature requests and ideas about
improvements to the issue page, and sends any other way to help to the discussion platform of Axoniq at
`discuss.axoniq.io`. The post is not a bug report: it asks the maintainers about the contract of a working component.

Framing: the proposal is descriptive. It asks the maintainers to document and test the current behaviour of
`AnnotationBasedTagResolver`, so that what it does becomes a promise. Nothing that works today is proposed for removal
or rejection, because users may rely on it and a breaking change does not fit 5.x. Each gray zone is first a plain "is
this intended?" question. Any narrowing is the maintainers' decision alone, through a deprecation and a major version.
Documenting everything as it is has a known risk: it cements incidental behaviour such as the double tag of the boxed
getter that `@JvmExposeBoxed` adds, which is why the question comes first. A written contract gives the boundary rule of
the Kotlin resolver of #5387 written ground without narrowing core.

Gray-zone questions, one per behaviour of the classification that is not intended. They are the working list for the
post, not post text. The post groups and shortens them in plain words, and offers to document and test the contract that
the maintainers agree on.

- `field-and-getter-same-key`: is it intended that a tagged field and a tagged getter of the same name both give a tag
  under the same key?
- `blank-key`: is it intended that a key of only spaces counts as no key?
- `static-members`: asked in
  [comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810); the post refers to
  that comment and does not ask again.
- `record-accessor-value`: is it intended that a record with a tagged explicit accessor gets both the component value and
  the accessor value, as reported in #5372?
- `overridden-methods`: is it intended that an override is invoked once per tagged declaration and tagged under every
  key of them, also when the override itself is untagged?
- `shadowed-fields`: is it intended that a shadowed superclass field still gives a tag under the same key?
- `bridge-methods`: is it intended that the synthetic bridge methods of a generic or covariant override are tagged
  members of their own?
- `enclosing-instance`: is it intended that an inner class payload does not get the tags of its enclosing instance?
- `empty-value`: is it intended that an empty string gives a tag with an empty value?
- `value-class-properties`: is it intended that a tagged Kotlin value class property gives the underlying value, as
  discussed in #5328?
- `value-class-payload`: is it intended that a boxed Kotlin value class payload is tagged through its underlying field?
- `acronym-getter-key`: is it intended that `getURL()` gives the key `uRL`?
- `enum-constants`: is it intended that a tagged enum constant tags every constant of its enum?
- `arrays`: is it intended that an array is tagged with its identity-based text instead of one tag per element?
- `wrapper-values`: is it intended that an `Optional` is tagged with its own text, so that an empty `Optional` gives a
  tag?
- `null-tostring`: is it intended that a value whose `toString()` returns `null` fails the resolution, while the
  Javadoc says that no tag is created?
- `identity-tostring`: is it intended that a value without its own `toString()` is tagged with an identity hash code?
- `mangled-getter-key`: is it intended that the key of a tagged Kotlin value class getter is the compiler-generated
  name?
- `boxed-getter`: is it intended that a property with a `@JvmExposeBoxed` boxed getter gives two tags?

Indirectly covered behaviours, asked about separately:

- `interface-default-methods`: is it intended that a tagged default method of an interface is tagged as an inherited
  method, which the `PersonEvent` fixture of the integration tests relies on but no resolver test covers?
- `value-class-payload-members`: is it intended that a tagged property of a value class payload fails the resolution,
  because its JVM getter takes the underlying value as a parameter?

Status on 2026-12-11: approved by the author after six review rounds by a fresh agent and Codex; the author asked for
every gray zone and the two `indirect` behaviours to be named, so that the maintainers see the full scope. Posted as
[topic 6865](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865) in the category Axon Framework at 16:23:37Z, after a repeated search right before posting found
no new topic. At the author's request the agent posted it from the author's own logged-in session, through the
Discourse `POST /posts.json` call of a Playwright browser, instead of the author entering it by hand as the Discourse
paragraph of ADR-0013 prescribes; the author signed in themselves, and the agent never saw the credentials. Discourse
allows a new user two links per post, so with the author's approval the links to the issues #5372 and #5328 became
plain text (`AxonFramework issue #5372` and `AxonFramework issue #5328`). The title line and the block below match the
posted title and body, read back from `/raw/6865/1` on 2026-12-11.

Title: AF5: Which @EventTag behaviours are intended?

Category: Axon Framework

```markdown
While working on a Kotlin tag resolver ([AxonFramework PR #5387](https://github.com/AxonIQ/AxonFramework/pull/5387)), I used `AnnotationBasedTagResolver` as the reference for what to support, so I needed to know exactly what it supports. I couldn't find that written down.

The resolver finds annotated fields and methods through reflection, expands `Iterable` and `Map` values and turns every other non-null value into text with `toString()`. The Javadoc describes these rules, including inherited members, and the guide shows the common cases. Neither says where the supported members and values end. Apart from rejecting tagged methods with parameters or a `void` return, the resolver uses every tagged member that reflection finds, whatever its kind, so some effects are hard to predict. I tried a range of Java and Kotlin payloads and found the cases below.

Members:

- Tagged static fields and methods of the payload class are read, including Kotlin companion `const val`, `@JvmField` and `@JvmStatic` members. I asked about this in [a comment on PR #5387](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810).
- `@EventTag` can be put on an enum constant: with only `RED` tagged, the payload `GREEN` gets the tag `RED=RED`.
- In my tests, a method tagged in a superclass or an interface was invoked once for each tagged declaration, and each call returned the override's value, also when the override itself was not tagged. When a method and its override are tagged with the keys `a` and `b`, both tags get the override's value.
- In my generic and covariant override tests with both declarations tagged, `javac` copied `@EventTag` to the synthetic bridge method, so the override ran three times and produced one distinct tag.
- When a subclass field and the superclass field it shadows are both tagged and hold different values, the event gets two tags under the same key, one with each value.
- For an inner class payload, the tagged fields of the enclosing instance are not read.
- A tagged record component and its tagged explicit accessor that returns a different value give two tags under the same key (this case is in AxonFramework issue #5372).

Keys:

- A tagged `name` field and a tagged `getName()` share the default key `name`, so when they give different text, the event gets two tags with that key.
- `getURL()` gets the default key `uRL`: `get` is stripped and only the next letter is lower-cased.
- A key of only spaces counts as no key, so a tagged string field falls back to its name.

Values:

- Arrays are tagged with their `toString()`, which holds an identity hash code, so in my tests equal-content payloads got different tags.
- A plain object that inherits `Object.toString()` is tagged with the class name and an identity hash code, with the same effect.
- `Optional` is not unpacked, so an empty one gives the tag value `Optional.empty`, while a `null` value gives no tag.
- An empty string gives a tag with an empty value.

Kotlin makes this harder, because the compiler renames members and adds members that the source does not show:

- In my test, a tagged property of a value class type gave the underlying value as the tag value, not the `toString()` of the value class (AxonFramework issue #5328).
- A boxed value class payload is tagged through its annotated underlying field.
- `@get:EventTag` on a property `id` of a value class type tags a getter that the compiler names with a hash suffix, such as `getId-X5oRauM`, so the key becomes `id-X5oRauM`.
- With `@get:JvmExposeBoxed` added, both getters carry `@EventTag`, so the one property gives two tags.

Two more cases follow from the documented rules, but I'm not sure the result is intended:

- A tagged default method of an interface that the payload class does not override is tagged, as an inherited method. The `PersonEvent` of the integration tests relies on this, but no test of the resolver covers it. In my Kotlin test of an interface property with a default getter, the compiler also put a delegating bridge getter with the annotation into the class, and both gave the same tag.
- In my test, a property tagged with `@get:EventTag` inside a value class that is itself the payload compiled to a static method that takes the underlying value, `getUpper-impl(String)`. The resolution then failed with a `TagResolutionException` for a tagged method with a parameter, although the Kotlin getter declares none.

One case contradicts the Javadoc: when `toString()` returns `null`, the resolution throws a `TagResolutionException`, while the `@EventTag` Javadoc says that no tag is created.

Is there an intended set of members and values that the resolver supports, and which of these cases, apart from the static members, belong to it? Once that is clear, I'm happy to help with the documentation and tests.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

### Community reply on topic 6865 (2026-12-11)

At 18:10:41Z on 2026-12-11 the forum user `davidjones` replied
([post 2](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/2)). The profile is hidden and
carries no staff or moderator flag, so the reply is not a maintainer answer. It reads the bridge method duplication,
the duplicate keys of a tagged field and the tagged superclass field it shadows, and the tagged record component with
its tagged explicit accessor as reflection artifacts, bugs or at least undefined, not behaviours to document as
supported. It proposes one tag per key with an explicit conflict policy: reject ambiguous declarations at startup, or
prefer the most specific member deterministically. It calls static and companion members more arguable, to be
documented separately if kept.

The rejection at startup would narrow what the resolver accepts today, which is for the maintainers to decide, and this
record proposes nothing for removal or narrowing. The author decided on 2026-12-12 not to reply for now and to wait for
a maintainer's answer.

### Reviews of 2026-12-17 and the next step (2026-12-18)

The reviews of MateuszNaKodach on AxonIQ/AxonFramework#5392 and #5387 of 2026-12-17 answer some cases of the topic for
those pull requests, as his view and not as the maintainers' answer to the topic: he accepts the record component read
once through its accessor and the single-pass `Iterable` with two keys as bug fixes for the 5.5.0 release notes
(UP-0020), and on #5387 he proposes to keep tagging static and companion members as core does and asks `smcvb` whether to
move the Kotlin member handling into a `protected` hook of core (UP-0004). The only reply in the topic, by `davidjones` on
2026-12-11, reads the bridge, shadowed-field and record-accessor cases as reflection artifacts and proposes one tag per
key with an explicit conflict policy; no one from Axoniq has answered.

The author decided on 2026-12-18 that the reflection behaviour of `AnnotationBasedTagResolver` is a problem of core
that exists on its own. With the `protected` hook, which #5387 itself offered as an alternative and MateuszNaKodach
prefers, the Kotlin resolver follows core and the problem stays in one place; a copy of the member handling would make
two. So #5387 goes to the hook once `smcvb` agrees and does not wait for this topic. The topic gets a reply now because
the review raised some of its cases, and the #5387 comment invites both reviewers here. The reply asks softly, since
the team has other priorities. #5392 is not named: it is an optimisation, not a contract question.

Draft reply to `davidjones`:

> @davidjones Thanks, that is how I read several of these cases too: they look like the result of how reflection sees the class rather than of a decision about what `@EventTag` means.
>
> The review of [#5387](https://github.com/AxonIQ/AxonFramework/pull/5387) has since run into some of the same cases, such as tagged enum entries and the boxed getters of `@JvmExposeBoxed`. There, I offered a `protected` hook in core as an alternative, for how the value of a tagged member is read and what its default key is, and the reviewer prefers it. With it, the Kotlin resolver reuses core's member handling, so these questions stay in one place, `AnnotationBasedTagResolver`, instead of being copied into a second resolver, and an answer here would settle them for both.
>
> There's no rush, but I'd welcome the view of anyone from the Axon Framework team here.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Posted on 2026-12-18 at 10:54:07Z after the author's approval, as
[post 3](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/3) in reply to post 2, from the
author's signed-in browser session through the Discourse `POST /posts.json` call, as on 2026-12-11; the author signed in
themselves. Read back from `/raw/6865/3`, it equals the draft above.

Next step: when the team answers, the documentation and tests of both resolvers follow the contract the answer gives
(UP-0004 for #5387).

### Answer of MateuszNowak in topic 6865 (2026-12-21)

At 15:01:30Z, [post 4](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/4) came from
MateuszNowak, Axoniq staff and forum moderator. It is the forum account of MateuszNaKodach, whose comment on #5387
links it as his answer ([UP-0004](0004-tag-resolver-value-classes.md)). His plan per case, in brief:

- Every case of the topic reproduces on `main` and on #5392. He agrees with `davidjones` that several cases come from how
  reflection sees the class, but he would not reject ambiguous payloads at startup, because applications that start
  today would stop starting. So the plan is to fix what is clearly a bug, and to keep and document the rest.
- Kept and documented: static and companion members, a field that a subclass declares again (two fields, two tags), inner classes, a field
  and a getter of the same property, a blank key, an empty string, the need for a stable `toString()`, and default
  interface methods.
- Fixed by #5392 ([UP-0020](0020-record-component-tag-resolved-twice.md)): a method that is declared more than once.
- Five fixes: a tagged enum constant gives no tag, arrays are expanded like an `Iterable`, an `Optional` is unwrapped and
  gives no tag when it is empty, a `toString()` that returns `null` gives no tag as the Javadoc of `@EventTag` says, and a
  getter whose name starts with an acronym gets the JavaBeans key (`URL`). On the last he asks `Steven_van_Beelen` for
  his view, because it changes keys that are stored.
- Kotlin: core keeps reading what the JVM shows, and the Kotlin meaning belongs to the opt-in resolver of #5387 through
  the hook ([UP-0004](0004-tag-resolver-value-classes.md)).
- Next steps he asks for: once #5392 merges, one pull request with docs and tests for the behaviour that stays, and one
  issue per fix, each with a release note line, because a fix changes the tags of new events only.

The post asks the author to do this work, so it is answered in the next section.

### Reply to post 4 and its reviews (2026-12-21)

Reviews of the two replies of 2026-12-21, this one and the comment on #5392
([UP-0020](0020-record-component-tag-resolved-twice.md) records that comment): a fact pass of a fresh agent on Opus, a
fact pass of Codex, and a reader pass of Claude Opus and of Codex for each text. No search for an existing report was
recorded before either reply (see Prior reports).

| Text          | Finding                                                                                                                      | Raised by                          | Disposition                                                                                                         |
| ------------- | ---------------------------------------------------------------------------------------------------------------------------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------------------- |
| #5392 comment | Medium: the first draft named two test classes, but the job had 7 failures in three classes, all HTTP 429 from Maven Central | Opus, Codex                        | fixed: the sentence names the 429 cause and says that a re-run should turn the check green                          |
| #5392 comment | Low: nobody could tell what the hook is                                                                                      | Opus, Codex, both reader passes    | cut here; the commitment lives once, in the forum reply, and "points from the forum" links post 4                   |
| #5392 comment | Low: the red check does not block the merge                                                                                  | Opus                               | kept as one sentence                                                                                                |
| Forum reply   | Low to Medium: the draft held the acronym issue back for Steven, while post 4 asks for all five issues                       | Opus, Codex                        | fixed: all five issues are opened and the acronym one says that it waits for Steven's view, named without a mention |
| Forum reply   | Low: whose release note line                                                                                                 | Opus, Codex, reader pass of Claude | reworded: each issue names the release note line its fix needs                                                      |
| Forum reply   | Low: "keeping core compatible" adds nothing                                                                                  | Codex                              | cut                                                                                                                 |
| Forum reply   | Low: what the hook is and when it comes                                                                                      | Codex, both reader passes          | reworded: core keeps deciding which members are tagged, and "Then" orders the hook after the issues                 |
| Forum reply   | Low: nothing needs saying about `davidjones`                                                                                 | Opus                               | nothing added                                                                                                       |
| Forum reply   | Note: the #5387 comment expects enum entries and `@JvmExposeBoxed` getters tagged as core tags them, post 4 one tag `id`     | Opus                               | recorded as the open point of the hook in UP-0004                                                                   |
| Both texts    | The AI footer and the thanks could go                                                                                        | reader passes                      | kept: the footer is required on every upstream text, and the thanks is courtesy                                     |

The author approved both final texts on 2026-12-21.

The reply was posted at 15:54:08Z as
[post 5](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/5) in reply to post 4, and read
back from `/raw/6865/5` equal to this text:

> @MateuszNowak Thank you for running every case and for the clear plan. It works for me.
>
> Once [#5392](https://github.com/AxonIQ/AxonFramework/pull/5392) is merged, I'll open:
>
> - one pull request with docs and tests for the behaviour that stays as it is,
> - one issue for each fix: the enum constant, arrays, `Optional`, `toString()` returning `null`, and the acronym getter key. Each issue will name the release note line its fix needs, telling users to check criteria that match on the changed tags. The one for the acronym key will also say that it waits for Steven's view, since it changes keys that are already stored.
>
> Then I'll move [#5387](https://github.com/AxonIQ/AxonFramework/pull/5387) to the hook: core keeps deciding which members are tagged, and the Kotlin resolver only decides how a member's value is read and what its default key is. That way the fixes above reach the Kotlin resolver through core.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

### The five issues and AxonIQ/AxonFramework#5437 (2026-12-28)

#5392 was merged on 2026-12-28, and what post 5 promised was published on the same day between 15:56Z and 15:59Z:

| Published                                                    | Subject                                                                         | Row of the classification |
| ------------------------------------------------------------ | ------------------------------------------------------------------------------- | ------------------------- |
| [#5432](https://github.com/AxonIQ/AxonFramework/issues/5432) | An enum constant tags every value of the enum                                   | `enum-constants`          |
| [#5433](https://github.com/AxonIQ/AxonFramework/issues/5433) | An array gives one tag, not one for each element                                | `arrays`                  |
| [#5434](https://github.com/AxonIQ/AxonFramework/issues/5434) | An `Optional` is tagged instead of its value                                    | `wrapper-values`          |
| [#5435](https://github.com/AxonIQ/AxonFramework/issues/5435) | An event cannot be published when `toString()` of a tagged value returns `null` | `null-tostring`           |
| [#5436](https://github.com/AxonIQ/AxonFramework/issues/5436) | A getter such as `getURL()` gives the key `uRL`                                 | `acronym-getter-key`      |
| [#5437](https://github.com/AxonIQ/AxonFramework/pull/5437)   | The pull request with docs and tests for the behaviour that stays               | the others                |

Each issue names the release note that its fix needs. #5437 was published as one commit, `83be1475cd` on the branch
`documentation/event-tag-contract`. It changes the guide page `event-publishing.adoc`, the Javadoc of `@EventTag` and
`AnnotationBasedTagResolverTest`. It changes no behaviour, so this record has no section Contract.

A fact pass and a reader pass, each by Opus and by Codex, read the texts and the patch in four rounds, the last one at
`bc9fc59f09`. What the last round changed:

- **#5437:** the guide drops its sentence on records and says that an annotated field and getter can give a tag for each
  value.
- **#5433:** the workaround with a `List` helps only when the event then has a single tag.
- **#5435:** the key of a `Map` entry matters only without an explicit key.
- **#5436:** the example uses the in-memory store, because the aggregate-based JPA engine finds the event by its value.

Declined were an event factory and AssertJ in the new tests, because the whole test class does without them, a rewrite
of older passages of the guide and the Javadoc, and the removal of the links to the forum and of the sentence that #5436
waits for `smcvb`, which post 5 promised.

The full build, the coverage, the samples and Qodana ran on `3eb7deef9c`. After it only the guide, the Javadoc and a
constant of a test changed. The 51 tests of the resolver and the Javadoc check passed on `bc9fc59f09`, and the build of
the guide and the CI on `83be1475cd`.
The author accepted the Qodana findings on the test fixtures, whose members only reflection reads.

[#4735](https://github.com/AxonIQ/AxonFramework/issues/4735) in the milestone Release 5.6.0 considers to disallow empty
tag values, which would change one test of #5437. A fix of the five cases reaches the Kotlin resolver through core,
because #5387 has moved to the hook ([UP-0004](0004-tag-resolver-value-classes.md)).

### Merge of AxonIQ/AxonFramework#5437 and the fixes of the five issues (2026-12-29)

`smcvb` [approved #5437](https://github.com/AxonIQ/AxonFramework/pull/5437#pullrequestreview-6542406855) and merged it
at 09:44:34Z as `2d23b7cd9a`, in the milestone Release 5.5.0. The merge holds two suggestions of `smcvb` for the Javadoc
of `@EventTag`. [One of them](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084250241) says that an
empty text gives no tag, but the code gives a tag with an empty value, as post 4 confirms.
[Our reply](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084534236) points this out and proposes
nothing.

On the same day the five issues got the milestone Release 5.4.4, the assignees `aanbrn` and `smcvb`, and a priority:
`Priority 1: Must` for #5435, `Priority 2: Should` for #5434, `Priority 3: Could` for #5432 and #5433, and
`Priority 4: Would` for #5436. `smcvb` agreed that the key of a getter such as `getURL()` changes,
[in #5436](https://github.com/AxonIQ/AxonFramework/issues/5436#issuecomment-8181469424) and in
[post 6](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/6).

At 10:54:21Z `smcvb` opened [#5439](https://github.com/AxonIQ/AxonFramework/pull/5439) for `main`, in the milestone
Release 5.5.0. It fixes all five cases and corrects the sentence on the empty text, so this project makes no fix of its
own. MateuszNaKodach [approved it](https://github.com/AxonIQ/AxonFramework/pull/5439#pullrequestreview-6545954488), and
it was merged at 16:31:56Z as `04b3deade8`. `smcvb` then closed #5432 to #5436 as completed.

The branch `axon-5.4.x` has the docs and the fixes too. `smcvb` backported #5437 and #5439 together in
[#5440](https://github.com/AxonIQ/AxonFramework/pull/5440), merged at 12:17:36Z as `b3bcd99f27`, in the milestone
Release 5.4.4.

#5387 has taken in the merge of #5439 ([UP-0004](0004-tag-resolver-value-classes.md)).

### Comparison with Axon Framework 5.4.4 (2027-01-01)

[5.4.4](https://github.com/AxonIQ/AxonFramework/releases/tag/axon-5.4.4) of 2026-12-30 is the first release with the
docs, the tests and the five fixes, through #5440. So the record moves to `fixed-upstream` (section Removal criteria).
The Javadoc of `@EventTag` and the guide section now say which members and values give a tag and how its key is chosen.
In the probe, only the cases of the five issues give other tags than in the matrix: A5, B3, G1, G2 and G8.

What the docs of 5.4.4 leave open:

- **G6:** with a key on the annotation, the value of a `null` map key is tagged too, while the first sentence of the
  Javadoc on `Map` asks for a non-null key. The Javadoc of 5.5.0-RC1 corrects the sentence.
- **D1, E1, E3, F2, F3 and K12:** the resolver reads the same value two or three times. 5.5.0-RC1 reads it once
  ([UP-0020](0020-record-component-tag-resolved-twice.md)).
- **K3, K4 and K5:** a property of a Kotlin value class type is tagged as the JVM sees it, in K4 with the key
  `id-X5oRauM`. The opt-in Kotlin resolver of #5387 changes this ([UP-0004](0004-tag-resolver-value-classes.md)).
- **K10:** an event that is itself a value class fails when a computed property of it is tagged. This is a known limit
  that #5387 does not change (UP-0004, section Contract).
