---
id: "UP-0032"
product: "axon"
product-version: "5.5.0-SNAPSHOT"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-11"
---

# UP-0032: `AnnotationBasedTagResolver` has no written contract for the members and values it tags

## Symptom

`AnnotationBasedTagResolver` of Axon Framework has no written contract. Its class Javadoc, the Javadoc of `@EventTag`
and `@EventTags` and the guide section "Event tagging" describe tagged fields and methods, inherited members, the
default key and the explicit key, the stripped `get` prefix of a getter, repeated annotations and meta-annotations,
`Iterable` and `Map` values and `null` values. Whatever else JVM reflection returns for a payload type is tagged as
well, without a written promise.

This matters now because a second resolver has to state what it repeats. The opt-in Kotlin resolver of
AxonIQ/AxonFramework#5387 (see [UP-0004](0004-tag-resolver-value-classes.md)) has the boundary rule that it supports
nothing beyond `AnnotationBasedTagResolver`, and that rule has no written ground. Gray zones surface one at a time as
side effects of reviews: the static members that core reads (the question of
[comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810)), the boxed getter that
`@JvmExposeBoxed` adds to a value class property, and the record component of
[UP-0020](0020-record-component-tag-resolved-twice.md).

The impact on this repository is none in code: its event payloads are Kotlin classes whose tagged members are plain
properties. This repository pins `axon` 5.4.1 (held by UP-0021); no released version was probed. The record describes
the code of upstream `main` at the commit named below, whose root `pom.xml` has the revision `5.5.0-SNAPSHOT`.

## Minimal reproduction

The probe ran on 2026-12-11 against `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the merge base of upstream `main`
(`0640e63a643778973e00108e7d91ba65c35de070` at the last fetch of the local clone, 2026-12-10) with the branch of
AxonIQ/AxonFramework#5387 (`8619ea95a4d31f8050b4f95d6c32d281b8a5bc23`). The boundary rule of #5387 refers to core at
this base, and #5387 changes no core file. `git diff --quiet` between the merge base and that `main` exited 0 for
`AnnotationBasedTagResolver.java`, `EventTag.java`, `EventTags.java` and `ReflectionUtils.java` (and for
`AnnotationUtils.java`), so the observations also describe `main` as fetched.

The harness is a JUnit 5 test class `SlzProbeTest` in `extensions/kotlin/kotlin/src/test/kotlin`, with the Java
payloads in `extensions/kotlin/kotlin/src/test/java`, so that Java and Kotlin payloads compile in one build of a
detached checkout of the commit. It ran with Temurin 21.0.13.1 and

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
shows its payload in declared form, so that the probe can be rebuilt. The sources, the Maven logs and the case files are
kept outside the repository with the other evidence.

Drift check, as of 2026-12-11: the GitHub commits API for `main` names the same newest commit for each of the five files
as the history of the probed commit, namely `a0b0e3dd2c` (2026-10-15) for `AnnotationBasedTagResolver.java` and
`EventTag.java`, `d02a452156` (2026-01-06) for `EventTags.java`, `72da30de48` (2026-11-04) for `ReflectionUtils.java`
and `3e379a3cb3` (2026-12-02) for `AnnotationUtils.java`. Upstream `main` changed none of them after the probed commit.

## Root cause

The resolver has no written contract, so its behaviour is whatever its code and JVM reflection produce. The probe
matrix below is the observed behaviour. The classification gives each behaviour a class by these rules, in order: a
documentation sentence or a core test covers it and the observation matches with a meaningful result (intended); one
covers it and the observation disagrees (undefined); nothing covers it and the result is stable and meaningful
(incidental); nothing covers it and the result is not stable or not meaningful (undefined). The documentation is the
class Javadoc of `AnnotationBasedTagResolver`, the Javadoc of `@EventTag` and `@EventTags` and the guide section "Event
tagging"; the core tests are the tests outside the extensions that name `AnnotationBasedTagResolver` or `EventTag`,
chiefly `AnnotationBasedTagResolverTest`. A behaviour not classified intended is a gray zone. The questions about the
gray zones are collected in the section Upstream issue draft, not here.

`taggedMembersOf` loops over `ReflectionUtils.fieldsOf` and then over `ReflectionUtils.methodsOf` of the payload type
and keeps every member with at least one `@EventTag` occurrence ([lines 116-129][resolver-members]). `fieldsOf` returns
the declared fields of the class and of every superclass ([lines 222-253][reflection-fields-of]), and `methodsOf` the
declared methods of the class, of every superclass and of every interface they declare
([lines 273-305][reflection-methods-of] and [lines 367-372][reflection-interfaces]). Neither filters by modifier.

### Probe matrix

| Case | Payload                                                  | Observed        | Tagged members                   | Behaviour      |
| ---- | -------------------------------------------------------- | --------------- | -------------------------------- | -------------- |
| B1   | static field `@EventTag public static String KIND = "k"` | `tags=[KIND=k]` | `members=[F:SlzB1.KIND{static}]` | static-members |

### Classification

| Behaviour      | Cases | Observed behaviour                                                                         | Class      | Evidence                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| -------------- | ----- | ------------------------------------------------------------------------------------------ | ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| static-members | B1    | A tagged static field is read and tagged with its name and the value of the class's field. | incidental | `fieldsOf` and `methodsOf` do not filter static members ([`fieldsOf`][reflection-fields-of], [`methodsOf`][reflection-methods-of]); no documentation sentence or core test: the [class Javadoc][resolver-javadoc], the [`@EventTag` Javadoc][event-tag-javadoc] and the [guide section][guide-tagging] name fields and methods without modifiers, and `grep -n static` over the core tests finds no tagged static member. Asked in [comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810). |

[resolver-javadoc]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L43-L90
[resolver-members]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L116-L129
[event-tag-javadoc]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L26-L99
[guide-tagging]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/docs/reference-guide/modules/events/pages/event-publishing.adoc#L212-L254
[reflection-fields-of]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L222-L253
[reflection-methods-of]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L273-L305
[reflection-interfaces]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L367-L372
[reflection-member-value]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L448-L457

## Workaround

None, and none is needed: no code of this repository depends on a gray zone. The Kotlin resolver of #5387 states its
boundary rule, and this record describes the behaviour that rule refers to.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the discussion topic is posted on
`discuss.axoniq.io`, with its link in `upstream` and its date in `reported`, and to `fixed-upstream` when an Axon
Framework release documents the behaviour of `AnnotationBasedTagResolver` in its Javadoc or guide and covers it with
tests.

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
- `EventTag`: 36 hits. Besides the above: #4735 (open, "Fine-tune `Tag` restrictions", about restricting blank or
  reserved tag keys and values in `Tag` itself), #3276 and #3277 (the feature request and the pull request that
  introduced the resolver; the pull request body points to its test as the description of the use cases), #4059 and
  #4064 (the documentation of `@EventTag` for event dispatchers), #4538 (the migration guide for `@EventTag`), #4998 and
  #5021 (an OpenRewrite recipe that tags child entity events), #4177 (sealed event hierarchies, which uses `@EventTag`
  on record components in an example), and issues and pull requests about entity routing, storage engines, test
  fixtures and the migration whose titles settle them.
- `"EventTag" static`, `EventTag inheritance`, `EventTag array`, `EventTag Optional`, `EventTag Map null`,
  `EventTag record accessor`, `TagResolver contract` and `tag resolver documentation`: no hits.
- `EventTag override`: 1 hit, #5372.
- `JvmExposeBoxed`: 2 hits, #5387 and a dependency update (#4641).

No hit asks for or describes a written contract of the members and values the resolver tags, or reports static members,
overrides, bridge methods, arrays, wrappers, nested collections or the `null` handling of a `Map` as a problem. #4735
is about `Tag` itself, not about what the resolver reads.

GitHub Discussions of `AxonIQ/AxonFramework` are enabled and hold no discussion (a total count of 0), so no discussion
search ran.

The Axoniq forum `discuss.axoniq.io`, through `search.json`: `EventTag` found 10 topics (usage questions, such as whether a
user identifier should be a tag and why `StateManager` does not use `@EventTag`, a migration report, release
announcements, and the 5.0.0-M1 feedback topic, whose author relies on `@EventTag` on a method for nested identifiers);
`event tag static` found 3 topics and `tag resolver` 12, none about the resolver; `EventTag inheritance` found only the
5.1.0 release announcement; `AnnotationBasedTagResolver`, `TagResolver`, `EventTag array` and `JvmExposeBoxed` found
nothing. No topic discusses which members or values the resolver tags.

The static-members question was asked on 2026-12-11 in
[comment 7609591810](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810) on #5387; as of this
search no maintainer had answered it. This record refers to it and does not ask it again. The search runs again right
before the post goes to the author.
