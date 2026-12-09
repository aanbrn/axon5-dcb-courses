---
id: "UP-0020"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: false
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5372"]
reported: "2026-12-04"
updated: "2026-12-10"
---

# UP-0020: `AnnotationBasedTagResolver` evaluates a tagged Java record component twice

## Symptom

For an event whose payload is a Java record with a tagged component, such as `record CourseCreated(@EventTag String
courseId)`, `AnnotationBasedTagResolver` finds two tagged members for the one component, the private field and the
accessor method, because `javac` copies the annotation of a record component to the field and to the implicitly declared
accessor. On every `resolve` call it reads both members, one through `Field.get` and one by invoking the accessor,
builds a tag set for each and lets `Collectors.toSet()` remove the duplicate tag. The resolved tags of a plain record
are correct, so the only cost is that the per-member work is done twice per call. A record whose explicitly declared
accessor is tagged with the same key and returns another value gets both values as tags, which shows that both members
are read.

Observed in the source of Axon Framework 5.4.2 and on upstream `main` at `1f080bdd91`, where the probe below ran.

The impact here is none: this repository tracks no Java source, and its event payloads are Kotlin classes. The
duplicate was found while measuring the work for AxonIQ/AxonFramework#5328, see
[UP-0004](0004-tag-resolver-value-classes.md).

## Minimal reproduction

The reproducer is one Java file with four records and a `main` method that resolves the tags of each and prints what
`javac` put on the field, the accessor and the record component. `ExplicitAccessor` and `AccessorOnly` are the two
workaround records of the issue draft. Compiled and run on 2026-12-04 with Temurin 25.0.5.1
against the module jars of upstream `main` at `1f080bdd91` (`axon-common`, `axon-messaging` and `axon-eventsourcing`
5.5.0-SNAPSHOT, built from a local checkout of that commit), `jspecify`, `slf4j-api` and `reactive-streams` on the class
path.

```java
import org.axonframework.eventsourcing.annotation.EventTag;
import org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver;
import org.axonframework.messaging.core.MessageType;
import org.axonframework.messaging.eventhandling.GenericEventMessage;

import java.util.List;

record CourseCreated(@EventTag String courseId) {

}

record UpperCased(@EventTag String courseId) {

    @EventTag
    @Override
    public String courseId() {
        return courseId.toUpperCase();
    }
}

record ExplicitAccessor(@EventTag String courseId) {

    @Override
    public String courseId() {
        return courseId;
    }
}

record AccessorOnly(String courseId) {

    @EventTag
    @Override
    public String courseId() {
        return courseId;
    }
}

public class Repro {

    public static void main(String[] args) throws Exception {
        var resolver = new AnnotationBasedTagResolver();
        var payloads = List.of(
                new CourseCreated("c-1"),
                new UpperCased("c-1"),
                new ExplicitAccessor("c-1"),
                new AccessorOnly("c-1"));
        for (var payload : payloads) {
            var type = payload.getClass();
            System.out.println(type.getSimpleName()
                    + ": @EventTag on field " + type.getDeclaredField("courseId").isAnnotationPresent(EventTag.class)
                    + ", on accessor " + type.getDeclaredMethod("courseId").isAnnotationPresent(EventTag.class)
                    + ", on record component " + type.getRecordComponents()[0].isAnnotationPresent(EventTag.class));
            var event = new GenericEventMessage(new MessageType("event"), payload);
            System.out.println("  tags: " + resolver.resolve(event));
        }
    }
}
```

Printed output (the SLF4J "no providers" warnings on the error stream are left out):

```text
CourseCreated: @EventTag on field true, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1]]
UpperCased: @EventTag on field true, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1], Tag[key=courseId, value=C-1]]
ExplicitAccessor: @EventTag on field true, on accessor false, on record component false
  tags: [Tag[key=courseId, value=c-1]]
AccessorOnly: @EventTag on field false, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1]]
```

A longer probe with the same jars, run earlier the same day, printed facts that the proposal of the issue draft relies
on. The cases of `ExplicitAccessor` and `AccessorOnly`, which it also covered, are in the reproducer output above.

- For `CourseCreated`, a scan that mirrors `taggedMembersOf` (the field loop, then the method loop) over
  `ReflectionUtils.fieldsOf` and `ReflectionUtils.methodsOf` finds two members, the field `courseId` and the method
  `courseId()`.
- For a record with a tagged accessor that counts its invocations, one `resolve` call invoked the accessor once and
  returned both tags.
- A local annotation with the shape of `@EventTag` and `ElementType.RECORD_COMPONENT` added to its targets is present on
  the field, on the accessor and on the record component, so adding the target does not remove the field and the
  accessor as annotated members.

## Root cause

`@EventTag` has the targets `METHOD`, `FIELD` and `ANNOTATION_TYPE`, and no `RECORD_COMPONENT`
([line 99][event-tag]). Because `@EventTag` applies to fields and methods, `javac` propagates the annotation of a record
component to the private field and to the implicitly declared accessor, and the reproducer printed exactly that
(`@EventTag` present on the field and on the accessor, absent on the record component, which the annotation does not
apply to).

The resolver caches its tagged members per payload type in a `ClassValue` ([lines 96-101][resolver-cache]).
`taggedMembersOf` loops over `ReflectionUtils.fieldsOf` and adds every tagged field, then loops over
`ReflectionUtils.methodsOf` and adds every tagged method ([lines 116-129][resolver-members]), so the one record
component becomes two entries. `taggedMemberOf` takes the keys from the attributes of the `@EventTag` annotations
([lines 131-139][resolver-keys]). A field is named after the field and a method after `getMemberIdentifierName`, which
strips the `get` prefix of a getter and leaves any other name alone ([lines 218-233][resolver-name]), so a record
accessor keeps the component name and an `@EventTag` without a key yields the same tag key for the field and the
accessor.

`resolve` streams the cached members on every call, and `flatMap` over `tagsFrom` plus `Collectors.toSet()` merge the
results ([lines 103-114][resolver-resolve]). `tagsFrom` reads the value of each member through
`ReflectionUtils.getMemberValue`, builds a new `HashSet` per member and wraps a failure in a `TagResolutionException`
that names the member as `field: ` or `method: ` ([lines 141-161][resolver-tags]). `getMemberValue` hands a `Field` to
`getFieldValue`, which calls `field.get(object)`, and invokes a `Method` ([lines 448-457][reflection-member] and
[lines 101-108][reflection-field]). So on `main` the value of the field member is read directly from the field and not
through the accessor; both reads yield the same value for an implicitly declared accessor, and the set removes the
duplicate tag. The reader that prefers an accessor for a tagged field exists only on the unmerged branch for #5328 (see
[UP-0004](0004-tag-resolver-value-classes.md)) and is not part of `main`.

Axon Framework 5.4.2 has the same duplicate in another shape. Its `resolve` concatenates the stream of tagged fields
and the stream of tagged methods with `Stream.concat` ([line 79][resolver-542-resolve]). Each of the two streams
inspects the members of the payload class on every call, without a cache
([lines 83-89 and 111-117][resolver-542-streams]), and both read through `getMemberValue`.

Cost. Quick task 261204-jph of this repository measured the call with JMH 1.37 on Temurin 25.0.5.1, in 8 interleaved
single-fork rounds (5 warm-up and 10 measured one-second iterations, average time per call, `-prof gc`, a fixed 512 MB
heap), with the classes of the Kotlin extension (`axon-kotlin`) on the class path and a payload of the Java record
`JavaRecordEvent(@EventTag String courseId)`. Each interval is a two-sided 99% Student t half-width over the 8 fork
means, and each difference uses an unequal-variance 99% t interval. Times are in nanoseconds per call.

- Upstream `main` at `1f080bdd91`: 128.4 +/- 3.7 and 968 bytes allocated per call.
- The branch prepared for #5328 at `c3ecd4a9cb`: 176.4 +/- 10.8 and 1000 bytes per call, 48.0 +/- 10.9 more than `main`.
- That branch with a trial class that skips the field member of a record when the component accessor carries the same
  tag keys, placed first on the class path: 87.1 +/- 2.3 and 714 bytes per call, 41.3 +/- 3.9 less than `main` and
  89.3 +/- 11.0 less than the branch.

`main` plus that change alone was not measured, so the figures show the order of the gain from reading one member per
record component, not its exact size. The speed of this payload on Temurin 25 is bimodal across forks. All 8 `main`
forks of these rounds were in the faster mode, and of 12 earlier single-fork runs of `main` with this payload on
Temurin 25, with and without `axon-kotlin`, 10 were in the faster mode and 2 in the slower one (on Temurin 21, 6 of 24).
A compile log of the slower mode shows that C2 did not inline
`java.util.AbstractList$RandomAccessSpliterator::forEachRemaining` ("already compiled into a big method") in the stream
pipeline of `resolve`; this is supporting context only. No new measurement was made for this record.

[event-tag]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L99
[resolver-cache]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L96-L101
[resolver-resolve]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L103-L114
[resolver-members]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L116-L129
[resolver-keys]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L131-L139
[resolver-tags]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L141-L161
[resolver-name]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L218-L233
[reflection-member]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L448-L457
[reflection-field]: https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L101-L108
[resolver-542-resolve]: https://github.com/AxonIQ/AxonFramework/blob/22acd58b9f59ee39d2c4efd32ca987efee420bcd/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L79
[resolver-542-streams]: https://github.com/AxonIQ/AxonFramework/blob/22acd58b9f59ee39d2c4efd32ca987efee420bcd/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L83-L117

## Workaround

None, and none is needed: the resolved tags are correct, and the only cost is that the per-member work is done twice per
call. This repository tracks no Java source, so no code here depends on the duplicate or avoids it.

## Removal criteria

Not applicable while there is no workaround. The record moves to `fixed-upstream` when an Axon Framework release
evaluates each record component once, as its release notes or the source of its `AnnotationBasedTagResolver` show.

## How to verify removal

Without presuming which change upstream makes, read the `AnnotationBasedTagResolver` of the release for one evaluated
member per record component, or rerun the reproducer of this record against the release. The tags of `CourseCreated`
must stay as printed above, and the tags of `UpperCased` show whether the change keeps both values (as the reproducer
prints today) or only the value of the accessor; either answer is a decision for the maintainers, so the check is that
the resolver evaluates one member for `CourseCreated`, not that the output of `UpperCased` stays the same.

## Prior reports

The duplicate search of 2026-12-04, the day the issue
[AxonIQ/AxonFramework#5372](https://github.com/AxonIQ/AxonFramework/issues/5372) was posted, is logged in full in the
section Upstream issue draft. It used GET requests only, over issues and pull requests of every state of
`AxonIQ/AxonFramework`, and the bodies of every hit that its title did not settle were read:

- `AnnotationBasedTagResolver` found 8 hits: #5328 (open, the Kotlin value class issue), #5172 (merged), #3297, #4308
  and #3910 (all about meta-annotations), #4770 (entity event filtering), and #3806 and #3314 (the titles settle them).
- "duplicate tag" found #4735 (open, whether duplicate tag keys are allowed) and #4753 (merged, storage engine tests);
  "tagged member" found #5172 again; "record component" found 5 hits, none about tags.
- "EventTag record", "record accessor tag", `RECORD_COMPONENT`, `getRecordComponents`, "EventTag field method" and "tag
  resolver record" found nothing.

None of the hits reports, discusses or changes the evaluation of one record component as two tagged members. #4995 (open
draft, the `NullPointerException` of `KotlinReflectPropertyAccessStrategy`, named in UP-0004) changes no resolver file,
and none of the 28 open pull requests changes `AnnotationBasedTagResolver.java` or `EventTag.java`.

The search before the fix pull request ran on 2026-12-09, with GET requests and read-only GraphQL queries only. Before
any code, `gh issue view 5372` showed the issue open, assigned to the author, in the milestone Release 5.5.0, with the
maintainer comment of 2026-12-09 as its last one, and no open pull request named the issue. Right before the pull
request text was written, `gh search issues` and `gh search prs` in all states for `collectMatchingMethodsAndFields`,
`deduplicateRecordFields`, `AnnotationBasedTagResolver`, "record component", "EventTag record" and `5372` found, besides
#5372 and #5328, the merged pull requests #4777 ("Only deduplicate fluent accessors for records") and #3975 (sealed
interface entity evolution), which introduced and use the helper, #5387 (open, the Kotlin resolver of UP-0004, no
overlap), #5374 (closed), and older merged or closed pull requests on meta-annotations, entity event filtering and
dependency bumps. Of the open pull requests, only #5332 (sealed event types, in other hunks of `ReflectionUtils.java`)
and #4948 (`AnnotatedEntityMetamodel.java`, untouched by the fix) change one of `ReflectionUtils.java`,
`ReflectionUtilsTest.java`, `AnnotationBasedTagResolver.java`, `EventTag.java` or `AnnotatedEntityMetamodel.java`. The
GraphQL discussion search for "record EventTag" returned nothing, and the Axoniq forum search found only the 5.1.0
release announcement for "EventTag record" and nothing for `collectMatchingMethodsAndFields`. Nothing competes with the
fix.

## Local CodeRabbit review

`AxonIQ/AxonFramework` runs the CodeRabbit bot on every pull request, so ADR-0013 asks for a local review before the fix
is pushed. Every run used the binary that `MISE_ENV=upstream mise which coderabbit` resolved, inside the worktree of the
branch `enhancement/5372/resolve-record-component-once` in the upstream clone, with
`review --committed --base-commit 0640e63a643778973e00108e7d91ba65c35de070 --plain`, most of them with `--fresh`; the
raw output is kept outside the repository with the other evidence. The mode line of every run reported a public
open-source repository with the free OSS limits of three reviews in a rolling window. `coderabbit --version` printed
0.9.7, the pin of `mise.upstream.toml`, right before every run; after most runs the binary had replaced itself with
0.9.9 without `coderabbit update` being run, and `MISE_ENV=upstream mise install --force http:coderabbit` restored 0.9.7
before the next run.

Runs 1 to 5 reviewed the first design, which changed `ReflectionUtils.collectMatchingMethodsAndFields`:

- Run 1: 1 minor finding, a static record field named like a tagged method lost its tag. Fixed in that design.
- Run 2: no new findings.
- Run 3: 2 minor findings: a component named like a getter lost its key, fixed in that design; a record that implements
  a tagged interface method was still read twice. On the agent's recommendation, which the author accepted, the second
  stayed out of that design as a question for the maintainers.
- Run 4: no new findings.
- Run 5: the interface case of run 3 again.

An independent review then showed that the first design dropped tags, and the design changed twice (see the fix pull
request below). Runs on the final design:

- Run 6, 7, 9, 12, 13 and 17: no new findings. Run 17 ran with `--fresh` on the head `72c77cc9b5`.
- Run 8: 1 minor finding: a single-pass `Iterable` returned by a member that is now read once got tags for its first key
  only. Fixed: the tags of all keys are created in one traversal, with a test that fails without the fix.
- Run 11: 1 minor finding: collecting the elements first kept a reused element only once. Fixed: the text of each
  element is taken during the traversal, with a test that fails on the collecting variant.
- Run 10, 14, 15 and 16: refused, the OSS review limit was reached.

The gate script for the final builds also started a fresh review before each build, logged as an extra run 5, which
used up the limit and overwrote the output of the first run 5; its findings are kept in the triage notes. The line was
removed from the script. After run 17, `coderabbit review findings` listed only the stored finding of run 11, which is
fixed.

## Upstream issue draft

Target: `AxonIQ/AxonFramework`, as an enhancement request that follows the four headings of the upstream template
`2_enhancement_request.md` (Enhancement Description, Current Behaviour, Wanted Behaviour, Possible Workarounds). The
resolved tags are correct, because the set removes the duplicate, and the only cost is that the per-member work is done
twice per call; the bug template asks for an expected behaviour that differs from the actual one, which this case does not have. The issue type
is left to the maintainers.

Status on 2026-12-04: posted as https://github.com/AxonIQ/AxonFramework/issues/5372 after the author approved the final
text under the Publication rules of ADR-0013. The body was first posted hand-wrapped like this record; GitHub renders
every single newline as a line break, so the same text with each prose paragraph and list item joined into one line
replaced it minutes later. Code blocks kept their lines and the footer stays its own paragraph.

Revised on 2026-12-04 after an independent fresh-agent review, whose findings the author approved closing in full. The
issue now carries only the main figure of the measurement and no timing of the unpublished branch for #5328, attributes
the propagation to the field and method targets of `@EventTag`, words the cost as per-member work done twice, names
Axon Framework 5.4.2 by source and `main` as reproduced with the 5.4.2 links on the tagged commit, mentions the Kotlin
`@JvmRecord` case in one line, extends option 3 to `@EventTags`, says that the case came up while working on #5328, and
shows a reproducer that includes the two workaround records, re-run without any measurement. No further review round
runs before the author reads the text.

Revised again on 2026-12-04 by the author's decision: the Wanted Behaviour section of the issue now proposes one
coherent approach, to resolve a tagged record component as one unit, in place of the three alternatives it listed
before. The approach adds `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`, walks
`Class.getRecordComponents()` once per payload type, takes the tag keys from the component, its field and its accessor,
reads the value once through the accessor and reports a failing read as a record component. The section names the
behaviour change for a record like `UpperCased`, which would yield only the value of its accessor, and asks the
maintainers whether they agree. The approach was neither built nor run, the section gives no figures, and the other
sections of the issue are unchanged.

Also on 2026-12-04, by the author's decision, the issue no longer quotes the JMH timing of `main`: a figure for the
current code without one for the proposed approach does not support the request, and the approach was not measured.
The figures stay in this record.

Duplicate search on 2026-12-04, GET requests only, over issues and pull requests of every state of
`AxonIQ/AxonFramework`. `AnnotationBasedTagResolver` found 8 hits: #5328 (open, the Kotlin value class issue), #5172
(merged) and #3297, #4308 and #3910 (all about meta-annotations), #4770 (entity event filtering), #3806 and #3314 (the
titles settle them). "duplicate tag" found #4735 (open, whether duplicate tag keys are allowed) and #4753 (merged,
storage engine tests), and "tagged member" found #5172 again. "record component" found 5 hits, none about tags (token
handling and dependency updates). "EventTag record", "record accessor tag", `RECORD_COMPONENT`, `getRecordComponents`,
"EventTag field method" and "tag resolver record" found nothing. The bodies of every hit that its title does not settle
were read. None reports, discusses or changes the evaluation of one record component as two tagged members. #4995 (open
draft, `KotlinReflectPropertyAccessStrategy` NPE, named in UP-0004) changes `PropertyAccessStrategy.java`, the Kotlin
strategy and its test, and no resolver file. Of the 28 open pull requests, none changes
`AnnotationBasedTagResolver.java` or `EventTag.java`.

Relation to UP-0004 and #5328 (see [UP-0004](0004-tag-resolver-value-classes.md)): the duplicate exists on `main`
independent of #5328. The branch for #5328 reads a tagged field through its accessor where one exists, and the trial of
quick task 261204-jph skipped the record field member on that branch. The author decided on 2026-12-04 not to adopt that
change (candidate a of the trial): the code of the #5328 branch is unchanged, and the pull request text for #5328, not
yet opened, now references AxonIQ/AxonFramework#5372 for the double evaluation of a record component.

Open questions for the author: whether the issue should offer a pull request (as drafted it does not), and the Kotlin
`@JvmRecord` case: where Kotlin places an annotation on the property of a `@JvmRecord` class was not verified, so the
issue mentions the case in one neutral line and asks nothing about it.

Maintainer reply of 2026-12-07: the maintainer wrote that the issue "would be resolved immediately" by
`ReflectionUtils#collectMatchingMethodsAndFields`, which knows records and deduplicates. The issue is labelled "Priority
4: Would" and assigned to nobody. A throwaway probe on the 5.4.2 jars of `axon-common` and `axon-eventsourcing` (not
kept), filtering the result of `collectMatchingMethodsAndFields` by `@EventTag`, found one tagged member, the accessor,
for a record with an implicit accessor and for one whose explicit accessor carries `@EventTag`, and none for a record
like `ExplicitAccessor`, whose explicit accessor is not annotated: the method drops a record component field whenever a
same-named accessor without parameters and with the same return type exists, before the filter runs, and `javac`
propagates the component annotation only to an implicitly declared accessor. An independent fresh-agent review confirmed
the probe and that `ReflectionUtils` is unchanged on `main`. After the author's approval, the author's account replied
that the method covers the common case, named that lost tag with the record example, and offered a small pull request
that uses the method and keeps that case tagged, leaving the choice to the maintainer.

Title: `AnnotationBasedTagResolver` evaluates a tagged Java record component twice, as field and as accessor

<!-- prettier-ignore -->
````markdown
### Enhancement Description

A tagged component of a Java record becomes two tagged members of `AnnotationBasedTagResolver`, the private field and
the accessor method, and `resolve` reads both on every call to produce the same tag. Could each record component be
evaluated once?

### Current Behaviour

Axon Framework 5.4.2 (by source) and `main` at commit 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 (reproduced).

`@EventTag` has the targets `METHOD`, `FIELD` and `ANNOTATION_TYPE`
([source](https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java#L99)).
Because `@EventTag` applies to fields and methods, `javac` propagates the annotation of a record component to the
private field and to the implicitly declared accessor, so the resolver sees two tagged members for one component.
`taggedMembersOf` collects every tagged field and then every tagged method
([source](https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L116-L129)).
`resolve` streams the cached members on every call, reads each one through `ReflectionUtils.getMemberValue` and merges
the tag sets with `Collectors.toSet()`, which removes the duplicate tag
([source](https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L103-L114)).
`getMemberValue` reads a field with `Field.get` and invokes a method
([source](https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/common/src/main/java/org/axonframework/common/ReflectionUtils.java#L448-L457)),
so on `main` the field member is read directly from the field and the accessor is invoked separately. An `@EventTag`
without a key yields the same tag key for both members, because a record accessor keeps the component name
([source](https://github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L218-L233)).
Axon Framework 5.4.2 has the same duplicate: its `resolve` concatenates a stream of tagged fields and a stream of tagged
methods, and each of them inspects the members of the payload class on every call
([source](https://github.com/AxonIQ/AxonFramework/blob/22acd58b9f59ee39d2c4efd32ca987efee420bcd/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L79-L117)).

This reproducer was compiled and run with Temurin 25.0.5.1 against the module jars of `main` at the commit above:

```java
import org.axonframework.eventsourcing.annotation.EventTag;
import org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver;
import org.axonframework.messaging.core.MessageType;
import org.axonframework.messaging.eventhandling.GenericEventMessage;

import java.util.List;

record CourseCreated(@EventTag String courseId) {

}

record UpperCased(@EventTag String courseId) {

    @EventTag
    @Override
    public String courseId() {
        return courseId.toUpperCase();
    }
}

record ExplicitAccessor(@EventTag String courseId) {

    @Override
    public String courseId() {
        return courseId;
    }
}

record AccessorOnly(String courseId) {

    @EventTag
    @Override
    public String courseId() {
        return courseId;
    }
}

public class Repro {

    public static void main(String[] args) throws Exception {
        var resolver = new AnnotationBasedTagResolver();
        var payloads = List.of(
                new CourseCreated("c-1"),
                new UpperCased("c-1"),
                new ExplicitAccessor("c-1"),
                new AccessorOnly("c-1"));
        for (var payload : payloads) {
            var type = payload.getClass();
            System.out.println(type.getSimpleName()
                    + ": @EventTag on field " + type.getDeclaredField("courseId").isAnnotationPresent(EventTag.class)
                    + ", on accessor " + type.getDeclaredMethod("courseId").isAnnotationPresent(EventTag.class)
                    + ", on record component " + type.getRecordComponents()[0].isAnnotationPresent(EventTag.class));
            var event = new GenericEventMessage(new MessageType("event"), payload);
            System.out.println("  tags: " + resolver.resolve(event));
        }
    }
}
```

```text
CourseCreated: @EventTag on field true, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1]]
UpperCased: @EventTag on field true, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1], Tag[key=courseId, value=C-1]]
ExplicitAccessor: @EventTag on field true, on accessor false, on record component false
  tags: [Tag[key=courseId, value=c-1]]
AccessorOnly: @EventTag on field false, on accessor true, on record component false
  tags: [Tag[key=courseId, value=c-1]]
```

The tags of the plain record are right, so the only cost is that the per-member work is done twice: two reflective reads
and two tag sets per `resolve` call. `UpperCased` shows that both members are read, because its field and its accessor
yield different values for the same key. `ExplicitAccessor` and `AccessorOnly` each carry the annotation on one member
and resolve the same tag as `CourseCreated`.

### Wanted Behaviour

Resolve a tagged record component as one unit:

1. Add `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`, so that the annotation is present where it is
   written and reflection over the record components sees it.
2. For a record payload, walk `Class.getRecordComponents()` once and cache the result per payload type, as the tagged
   members are cached today. For each component, collect the tag keys from the component itself, its field and its
   accessor, and no longer add that field and that accessor as separate tagged members. A custom annotation that is
   meta-annotated with `@EventTag` but lacks the `RECORD_COMPONENT` target keeps working, because `javac` still places
   it on the field and on the accessor. Other tagged methods of a record, and all classes that are not records, are
   resolved as today.
3. Read the value of each component once, through the accessor, which is the public contract of a record component.
4. Report a failing read as a record component, for example `record component: courseId`, instead of
   `field: courseId` or `method: courseId` in `TagResolutionException`.

Adding `RECORD_COMPONENT` alone does not remove the duplicate. `@EventTag` must keep its `FIELD` and `METHOD` targets
for classes that are not records, so `javac` still places the annotation on the field and on the accessor as well: a
local annotation with the shape of `@EventTag` and that target was present on the field, on the accessor and on the
record component.

This changes the result for one kind of record. A record whose explicitly declared accessor returns something other than
the stored field, such as `UpperCased` above, yields both values today (`c-1` and `C-1`) and would yield only the value
of the accessor (`C-1`). I see this as a correction, because the value of the accessor is the value of the record
component, but it is a behaviour change, so I name it here for you to judge.

Do you agree with this approach, including that change?

Kotlin `@JvmRecord` classes may need the same treatment.

This came up while working on #5328, which touches the same resolver.

### Possible Workarounds

Declare the accessor explicitly without the annotation, as `ExplicitAccessor` does, which leaves only the field as the
tagged member, or leave the component untagged and put `@EventTag` on an explicitly declared accessor, as `AccessorOnly`
does, which leaves only the accessor as the tagged member. The output above shows that both resolve the same tag as
`CourseCreated`. Both cost boilerplate for every tagged component.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Fix pull request for AxonIQ/AxonFramework#5372 (2026-12-10)

On 2026-12-09 the maintainer `smcvb` answered the comment of 2026-12-07, which had warned that
`collectMatchingMethodsAndFields` used as it is drops the tag of a component whose explicit accessor is not annotated
and had offered a small pull request: "Frankly, I am curious what this would look like. So if you don't mind spending
some tokens on this last suggestion for yours, please do". He assigned the issue to the author and set the milestone
Release 5.5.0. Under ADR-0013 the prepared pull request is the answer.

The design went through three rounds, each ended by an independent fresh-agent review:

1. Change `collectMatchingMethodsAndFields` to filter first and use it in the resolver. The review found that a record
   implementing a tagged interface method lost its component tag, and that `AnnotatedEntityMetamodel` would see an
   `@EntityMember` component in `hasEntityMembers` but not in `initializeChildren`.
2. Use the helper unchanged, add back the tagged record fields it leaves out, and group methods by dispatch target. The
   review found that keys only the field carries, such as a meta-annotation that targets fields only, were lost.
3. Final: no helper. The resolver groups the tagged declarations by the member they come down to, a method by
   `ReflectionUtils.dispatchTarget` and the field of a record component by its accessor when the accessor itself carries
   `@EventTag`, reads each group once and keeps the keys and default key of every declaration. Later reviews added that
   each group is read through a declaration that needs no `setAccessible` where there is one (without it, a package-
   private class implementing a public tagged interface method failed in a module that does not open its package,
   where `main` resolved it), and that the tags of an `Iterable` are created in one `spliterator` traversal.

The agent recommended the switch from round 1 to round 2 and from round 2 to round 3, and the author accepted both,
asking for full checks and reviews after each change. The helper is not used, against the suggestion in the issue
comments; the pull request body says why.

Outcome for the four records of the reproducer, `main` and the branch:

| Record             | Tags on `main`  | Members read on `main` | Tags on the branch | Members read on the branch |
| ------------------ | --------------- | ---------------------- | ------------------ | -------------------------- |
| `CourseCreated`    | `c-1`           | field and accessor     | `c-1`              | accessor                   |
| `UpperCased`       | `c-1` and `C-1` | field and accessor     | `C-1`              | accessor                   |
| `ExplicitAccessor` | `c-1`           | field                  | `c-1`              | field                      |
| `AccessorOnly`     | `c-1`           | accessor               | `c-1`              | accessor                   |

Probe programs of the reviewers compared `main` and the branch on more than 60 payload shapes: plain classes,
inheritance, overrides across packages, bridges, covariant and generic signatures, default methods, static and private
methods, lambdas, proxies, collections, maps, null values and null element texts, throwing members and iterators, and
named modules. The keys and values differ only where the commit message and the body say: a component whose explicit
accessor is tagged gives the value of the accessor for all its keys, a member read once gives one value for all its keys, a
single-pass `Iterable` gives tags for every key of one member, and in a module that does not open its package a member
declared more than once resolves when one declaration needs no `setAccessible`. No shape fails on the branch that
resolves on `main`. The module-path behaviour is checked by probes only, as the test setup runs on the class path.

Branch `enhancement/5372/resolve-record-component-once` in the upstream clone, created without upstream tracking from
`upstream/main` `0640e63a643778973e00108e7d91ba65c35de070`, which had not moved at the last fetch of 2026-12-10, with
one commit, `72c77cc9b5` "[#5372] Read a tagged record component or method once": `AnnotationBasedTagResolver` (+136
-31 lines with Javadoc) and its test (+352 lines, 15 new tests).

Red then green. On the base, `shouldEvaluateTaggedRecordComponentOnce`,
`shouldResolveTagsOfComponentFromExplicitAccessorWhenBothAreAnnotated`,
`shouldInvokeAccessorOnceWhenItsInterfaceDeclarationIsAnnotatedToo`,
`shouldInvokeGenericMethodOnceThroughItsBridgeAndDeclarations`,
`shouldInvokeOverriddenMethodOnceWithTagsOfAllItsDeclarations` and `shouldResolveEveryKeyOfSinglePassIterable` fail;
the other new tests pass on the base and guard cases that a narrower change breaks, such as the tag of a component
whose explicit accessor is not annotated. `shouldResolveEveryElementOfIterableThatReusesItsElement` failed on the
collecting variant of run 11.

Gates on the head `72c77cc9b5`, all on 2026-12-10:

- The commit built on its own with Temurin 21, `-pl common,eventsourcing -am test` with the test classes: successful,
  with no `checkstyle` violation.
- `./mvnw -pl eventsourcing,modelling,test -am verify` on Temurin 21: successful, every test passed.
- `AnnotationBasedTagResolverTest` (41 tests) on Temurin 25: all passed.
- Javadoc of `eventsourcing` through the `javadoc` profile: successful.
- The IntelliJ formatter with `axon_code_style.xml`: it would join the meta-annotation `@interface CourseRef` onto the
  line of its last annotation, as it would for the six meta-annotations that `main` already has in the same test file;
  the new one follows the file. No other added line is reformatted.
- JaCoCo through the `coverage` profile: all 53 executable changed lines of `AnnotationBasedTagResolver` covered, no
  missed instruction or branch.
- Qodana with the committed `Project_Default.xml` of the clone and `--diff-start` at the base: 0 problems. A planted
  unused method was reported first, so the scan reaches test sources. Earlier rounds found unused, same-value,
  exposed-class and cast findings in new test fixtures, fixed in the tests.
- The local CodeRabbit loop above and six independent fresh-agent reviews; the last two found no major finding, and
  their minor findings were fixed or named in the body.

Open points for the author's approval: the preference for a declaration that needs no `setAccessible` has no unit test,
as it only shows in a named module; the null and empty-collection accessor case and the accessor named in a read
failure have no test of their own.

Nothing is pushed or posted. Next come the author's approval, then the push to the fork, the pull request, and the move
of `upstream` and Prior reports of this record.

### Pull request draft for AxonIQ/AxonFramework#5372 (2026-12-10)

Target: the branch `enhancement/5372/resolve-record-component-once` at `72c77cc9b5` on the base `0640e63a64`.

Publication: one line per paragraph and per list item, because GitHub renders every newline; the footer is its own
paragraph; base `main`; the CLA is signed; labels and milestone are set by the maintainers.

Title: `Read a tagged record component or method once in AnnotationBasedTagResolver`

<!-- prettier-ignore -->
````markdown
Resolves #5372

`AnnotationBasedTagResolver` read every tagged declaration on its own, so the field and the accessor of a tagged record component were read and converted twice. A tagged method declared by an interface or a superclass and by the method that implements or overrides it was likewise invoked once per declaration; a record accessor that implements a tagged interface method is one such case, which is why methods are part of this change.

The resolver now groups the tagged declarations by the member they come down to: a method by the method the JVM dispatches to (`ReflectionUtils.dispatchTarget`), and the field of a record component by its accessor when the accessor itself carries `@EventTag`. Each group is read once, through a declaration that needs no `setAccessible` where there is one, and every declaration keeps its own keys and default key. The tags of all keys of an `Iterable` value are created in one traversal.

The smaller change discussed in the issue comments, built on `collectMatchingMethodsAndFields`, does not work: the helper leaves out a record field whenever the record has a same-named method, so tags that only the field carries would be lost, such as a component tag with an explicit, untagged accessor or a meta-annotation that targets fields only.

Behaviour changes:
- When a component and its explicit accessor both carry `@EventTag`, the accessor's value gives the tags of both. The upper-casing accessor from the issue yields `C-1` instead of `c-1` and `C-1`; an accessor that returns `null` or an empty collection now yields no tags for that component, and a failure to read it names the accessor.
- A member read once yields one value for all its keys, also when its value differs on every call, and the text of each element of an `Iterable` value is taken once for all keys.
- A single-pass `Iterable` now yields tags for every key of one tagged member; before, only the first key did, or the resolution failed.
- In a module that does not open its package to Axon, a member declared more than once now resolves when one of its declarations can be read without `setAccessible`; before, a failure to make any of them accessible failed the resolution. This is checked with a module-path probe only, as the test setup runs on the class path.

Verification: new tests in `AnnotationBasedTagResolverTest`, six of which fail on `main`; `./mvnw -pl eventsourcing,modelling,test -am verify` on JDK 21 and the test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
