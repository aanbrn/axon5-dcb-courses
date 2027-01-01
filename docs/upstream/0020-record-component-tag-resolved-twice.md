---
id: "UP-0020"
product: "axon"
product-version: "5.4.2"
status: "fixed-upstream"
workaround: false
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5372", "https://github.com/AxonIQ/AxonFramework/pull/5392"]
reported: "2026-12-04"
updated: 2027-01-01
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
[lines 101-108][reflection-field]). So at `1f080bdd91` the value of the field member is read directly from the field
and not through the accessor; both reads yield the same value for an implicitly declared accessor, and the set removes
the duplicate tag.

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

The search before the response to the first CodeRabbit review of the pull request
[AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392) ran on 2026-12-10, with GET requests
and read-only GraphQL queries only, and is logged outside the repository with the other evidence. `gh pr view 5392`
showed the pull request open, not a draft, mergeable, with the review decision `REVIEW_REQUIRED`, still at the head
`72c77cc9b59258a1e9bb66eace45de3440dfa231`, with one comment (the CodeRabbit walkthrough of 2026-12-09T22:39:52Z) and
one review (CodeRabbit, `COMMENTED`, 22:49:36Z). A GraphQL query of its review threads found one thread, unresolved and
not outdated, whose only comment is the inline comment 4864862199 of CodeRabbit. `gh issue view 5372` showed the issue
open, assigned to the author, in the milestone Release 5.5.0, with the maintainer comment of 2026-12-09T11:47:11Z as its
last one. `gh pr list --state open` filtered for `AnnotationBasedTagResolver`, `ReflectionUtils.java` and `EventTag.java`
returned only #5392 and #5332 (sealed event types, the known neighbour). `gh search prs` and `gh search issues` for
`5372` and for `AnnotationBasedTagResolver`, updated on or after 2026-12-09, returned only #5392 and #5372. There was no
review, comment or thread reply by anyone other than CodeRabbit on #5392, no comment on #5372 after the one of 2026-12-09T11:47:11Z, and no
competing pull request, so nothing stopped the work.

The search before the answer to the review of 2026-12-17 ran on 2026-12-18, with GET requests only. `gh search prs`
for open pull requests on `TagResolver` returned only #5387 and the unrelated #4334, `gh search issues` for open issues on
`EventTag` returned #5372, #5328 and the older #4177 and #4735, and `gh search prs` for "5.5.0 release notes" returned
only #5392. No 5.5 section exists in the release notes of `upstream/main` (`594fc32c58`), and `upstream/main` changed no
file of the pull request since its merge base, so nothing competes and no merge is needed.

No search for an existing report was recorded before the reply of 2026-12-21. It answers the question of the maintainer
in the thread of the pull request itself, which the review of 2026-12-21 opened.

The search before the answer to the review of 2026-12-24 ran on the same day, with GET requests only. #5392 is open,
`dirty`, at `724ebe0656`, with no comment or review after the review of 08:56:40Z, and #5372 is unchanged since
2026-12-09. `gh search prs` for open pull requests on `5372`, `AnnotationBasedTagResolver`, "record component" and "5.5
release notes" returned only #5392, #5387 and the unrelated #5332 and #5086, and `gh search issues` for open issues on
`EventTag` returned #5372, #5421, #5328, #4177 and #4735, so nothing competes. The conflict came from `main`, whose
commits for #4311 had added a 5.5 section to the release notes.

## Contract

The contract of the fix in AxonIQ/AxonFramework#5392 (ADR-0013, amendment of 2026-12-11), confirmed by the author on
2026-12-18 before the review of 2026-12-17 was triaged. Core is `AnnotationBasedTagResolver` at `0640e63a64`, the merge
base of the pull request.

- Difference: tagged declarations are grouped by the member they come down to, a method by the method the JVM
  dispatches to (`ReflectionUtils.dispatchTarget`) and the field of a record component by its accessor when the accessor
  itself carries `@EventTag`; each group is read once and every declaration keeps its own keys and default key. Core
  reads every declaration on its own.
- Difference: when a record component and its explicit accessor both carry `@EventTag`, the value of the accessor gives the
  tags of both declarations.
- Difference: a member read once gives one value for all its keys; the text of each element of an `Iterable` value is
  taken once for all keys, and a single-pass `Iterable` gives tags for every key where core gave only the first key or
  failed.
- Difference, `widens the contract`: a group is read through a declaration that needs no `setAccessible` where there is
  one, preferring one whose package is exported to the reading module (`a4367c291d`), so a member declared more than
  once in a module that does not open its package resolves where core failed. It came from the answer to the CodeRabbit
  review and was published with the author's approval (subsection CodeRabbit review of AxonIQ/AxonFramework#5392).
- Boundary rule: everything else behaves as core; the "Behaviour changes" list of the published body is the complete
  list.
- Rejections added: none. Open questions to the maintainers: none.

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

The runs on the response to the first review of the published pull request used the same binary, base and options, both
with `--fresh`, and the mode line of both reported the free OSS limits. `coderabbit --version` printed 0.9.7 right before
each; after each, the binary reported 0.9.9 without `coderabbit update` being run, and the pin was restored to 0.9.7:

- Run 18, 2026-12-10: head `2fc77090f3`, version 0.9.7 (after: 0.9.9, restored), `--fresh`, no new findings; the
  stored finding of run 11 was listed again, fixed at `72c77cc9b5`. `2fc77090f3` is the first form of the response
  commit, later amended in its Javadoc wording only.
- Run 19, 2026-12-10: head `a4367c291d`, version 0.9.7 (after: 0.9.9, restored), `--fresh`, no new findings; again only
  the stored finding of run 11, fixed.
- Run 20, 2026-12-18: head `8afe90dc8fc9274fa037586ec2787cacfdff8678`, base `0640e63a64`, version 0.9.9, the pin of `mise.upstream.toml` since the
  Renovate update (after: 1.0.0 without `coderabbit update`, restored to 0.9.9), no new findings; the stored finding of
  run 11 was listed again, fixed at `72c77cc9b5`.
- Run 21, 2026-12-18: head `ce67bbddff`, the answer to the review of 2026-12-17 after both fact rounds, base
  `0640e63a64`, version 0.9.9 (after: 1.0.0 without `coderabbit update`, restored to 0.9.9), no new findings.
- Run 23, 2026-12-24: head `798fd0cc15`, base `8f1497e83b`, the answer to the review of `smcvb` after the merge of
  `upstream/main`, version 0.9.9 (after: 1.20261221.1 without `coderabbit update`, restored to 0.9.9), `--fresh`,
  committed changes, no findings. Run 22 of 2026-12-18 is the one in the subsection "CodeRabbit reviews after the
  answers to MateuszNaKodach".
- Run 24, 2026-12-24: head `4c6fa18351`, base `8f1497e83b`, the head before the merge was dropped (release notes left
  to the maintainers), version 0.9.9 (after: 1.20261221.1 without `coderabbit update`, restored to 0.9.9), `--fresh`,
  committed changes, no findings.
- Run 25, 2026-12-24: head `130a8a4522`, base `0640e63a64`, the answer to `smcvb` without a merge of `main`, version
  0.9.9 (after: 1.20261221.1 without `coderabbit update`, restored to 0.9.9), `--fresh`, committed changes, one
  unverified finding. It asked whether `ReflectionUtils.dispatchTarget` merges an annotated private `Base.getId()` with
  an annotated public `Child.getId()`, which would read `Child` for both keys. The code refutes it:
  `dispatchTargetOnce` returns a private or static method unchanged (`ReflectionUtils.java:708-709` on `main`), and
  `Child.getId()` resolves to itself, so the two stay separate groups.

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
paragraph; base `main`; Axoniq merges a pull request only with a signed CLA, which the CLA bot checks; labels and
milestone are set by the maintainers.

Title: `Read a tagged record component or method once in AnnotationBasedTagResolver`

<!-- prettier-ignore -->
````markdown
Resolves #5372

`AnnotationBasedTagResolver` read every tagged declaration on its own, so the field and the accessor of a tagged record component were read and converted twice. A tagged method declared by an interface or a superclass and by the method that implements or overrides it was likewise invoked once per declaration; a record accessor that implements a tagged interface method is one such case, which is why methods are part of this change.

The resolver now groups the tagged declarations by the member they come down to: a method by the method the JVM dispatches to (`ReflectionUtils.dispatchTarget`), and the field of a record component by its accessor when the accessor itself carries `@EventTag`. Each group is read once, through a declaration that needs no `setAccessible` where there is one, and every declaration keeps its own keys and default key. The tags of all keys of an `Iterable` value are created in one traversal.

The smaller change discussed in the issue comments, built on `collectMatchingMethodsAndFields`, does not work: the helper leaves out a record field whenever the record has a same-named method, so tags that only the field carries would be lost, such as a component tag with an explicit, untagged accessor or a meta-annotation that targets fields only.

Behaviour changes:
- When a component and its explicit accessor both carry `@EventTag`, the value of the accessor gives the tags of both. The upper-casing accessor from the issue yields `C-1` instead of `c-1` and `C-1`; an accessor that returns `null` or an empty collection now yields no tags for that component, and a failure to read it names the accessor.
- A member read once yields one value for all its keys, also when its value differs on every call, and the text of each element of an `Iterable` value is taken once for all keys.
- A single-pass `Iterable` now yields tags for every key of one tagged member; before, only the first key did, or the resolution failed.
- In a module that does not open its package to Axon, a member declared more than once now resolves when one of its declarations can be read without `setAccessible`; before, a failure to make any of them accessible failed the resolution. This is checked with a module-path probe only, as the test setup runs on the class path.

Verification: new tests in `AnnotationBasedTagResolverTest`, six of which fail on `main`; `./mvnw -pl eventsourcing,modelling,test -am verify` on JDK 21 and the test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Publication on 2026-12-10, after the author's explicit approval: the branch `enhancement/5372/resolve-record-component-once`
was pushed to the author's fork, and the pull request #5392 (<https://github.com/AxonIQ/AxonFramework/pull/5392>) was
opened against `main` at 2026-12-09T22:38:08Z (UTC) with the head `72c77cc9b5` on the base `0640e63a64`. Its title and
body read back equal to the draft above, apart from the trailing newline that `jq` adds. CodeRabbit later appended its
"Summary by CodeRabbit" block below the body.

### CodeRabbit review of AxonIQ/AxonFramework#5392 (2026-12-10)

The CodeRabbit bot reviewed #5392 at 22:49:36Z on 2026-12-09, review 6270687145, state `COMMENTED`
([review](https://github.com/AxonIQ/AxonFramework/pull/5392#pullrequestreview-6270687145)), after its walkthrough
comment of 22:39:52Z. It holds one inline comment and one architecture finding, both minor.

- Inline comment 4864862199 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4864862199)),
  minor, "Functional Correctness", on line 188 of `AnnotationBasedTagResolver.java`, titled "Include module exports when
  selecting the read declaration". Claim: when a public payload class is in a package that its module neither exports
  nor opens and implements a tagged interface of an exported package, both declarations pass
  `ReflectionUtils.isNonFinalPublicMember`; the class declaration arrives first and is retained, and invoking it fails
  although the interface declaration is readable, which leaves the module-path fallback of the pull request body
  incomplete. Suggestion: check the accessibility from the module of the reflection caller when choosing the
  declaration, add this case to the module-path probe, and keep the exported public declaration as a control.
- Architecture finding, minor, in the review body only. Claim: a tagged explicit accessor that returns `null` or an empty
  collection now gives no tag where the base used the non-null tag of the field, which can remove the implicit
  uniqueness check of a creation without loading, because the transaction then supplies no conflict condition and the
  default in-memory engine can commit a duplicate. Suggestion: preserve a stable identity tag, or require an independent
  append condition for affected creations.

Verification of the inline claim before any code: the module-path probe gave the same failure on the base and on
`72c77cc9b5`, an `IllegalAccessException` because module `pq` does not export `pq.internal` to the module of the
resolver, so it is no regression of the pull request. The module bullet of the body, however, promises that such a
member resolves when one of its declarations can be read without `setAccessible`, which the case contradicted.

Decisions: the plan for this response chose the fix as one new commit on the published branch, with no history rewrite
and no force-push, and an answer to the inline finding in its own thread. For the architecture finding, no code change
is the recommendation of the agent, awaiting the author's decision: it is the first behaviour change listed in the body,
and reading the component a second time, which is what the issue removes, is the only reason the value of the field came
in on `main`. The author decided that the upstream steps (the fix, the gates, the search and the drafts) run in the main
session, because the path guard blocks an isolated executor outside this repository. The architecture finding is
answered with a pull request comment, because a review body has no thread to reply in and the architecture findings on
#5387 were answered the same way. Nothing is pushed, posted or edited before the author approves the diff, the texts and
this record.

Search and sync: the search above ran right before the texts. `git fetch upstream` left `upstream/main` at the base
`0640e63a643778973e00108e7d91ba65c35de070`, so no merge or rebase was needed. The refs and worktrees of the clone, apart
from the branch and its own worktrees, have the checksums that were recorded first (`REFS=421e1757166f` and
`WORKTREES=ceefdd08486a`, abbreviated), and the fork branch still points at `72c77cc9b5`.

The fix, `a4367c291d3230d981533c5a9b4c45c73e09ebce` "[#5372] Prefer a declaration in an exported package for reading",
one new commit on `72c77cc9b5`, which is unchanged. It changes `AnnotationBasedTagResolver` only (+13 -2 lines). A new
private helper `isReadableWithoutSetAccessible(Member)` is true when `ReflectionUtils.isNonFinalPublicMember` holds and
the module of the declaring class exports its package to the module of `ReflectionUtils`, using `Module#isExported`
with `ReflectionUtils.class.getModule()`. `preferredReadMember` keeps its shape and uses the helper for both operands: a
candidate replaces the current declaration only when the current one cannot be read that way and the candidate can. The
module of `ReflectionUtils` is the reader, because its `Field.get` and `Method.invoke` perform the read in
`getMemberValue`, and `ensureAccessible` skips `setAccessible` for a non-final public member. `Module#isExported` is also
true for a package that is opened to that module and for every package of an unnamed module, so the class path, where
every package is exported, behaves as before. The Javadoc of `preferredReadMember` now says "neither exported nor opened"
and the helper names the module that performs the read. The commit was first made as `2fc77090f3` and amended once,
changing only the wording of those two Javadoc comments, after the independent review below and before anything was
published. No unit test was added, because the test setup runs on the class path and no test reaches the not-exported
branch; the module-path probe is the evidence.

The module-path probe on Temurin 25, with the classes of the base `0640e63a64`, of `72c77cc9b5` and of the new head
merged into one automatic module, next to the modules `pq` (the new case and its controls) and `pm` (the earlier probe of
the preference for a declaration that needs no `setAccessible`). `HiddenTagged` is a public class of the package
`pq.internal`, which is not exported, that overrides the method `HasId.id()` tagged `iface` by an exported interface with
its own `@EventTag(key = "own")`:

| Case                   | Base `0640e63a64`                                                   | `72c77cc9b5`                                                        | New head `a4367c291d`        |
| ---------------------- | ------------------------------------------------------------------- | ------------------------------------------------------------------- | ---------------------------- |
| `PublicImpl`           | `[iface=exported]`                                                  | `[iface=exported]`                                                  | `[iface=exported]`           |
| `HiddenImpl`           | `[iface=hidden]`                                                    | `[iface=hidden]`                                                    | `[iface=hidden]`             |
| `HiddenTagged`         | `IllegalAccessException`: module `pq` does not export `pq.internal` | `IllegalAccessException`: module `pq` does not export `pq.internal` | `[iface=hidden, own=hidden]` |
| `pm` `PubRec`          | `InaccessibleObjectException`: module `pm` does not open `pm`       | `[id=c]`                                                            | `[id=c]`                     |
| `pm` `PkgRec`          | `InaccessibleObjectException`: module `pm` does not open `pm`       | `InaccessibleObjectException`: module `pm` does not open `pm`       | same as `72c77cc9b5`         |
| `pm` `PubRecFieldOnly` | `InaccessibleObjectException`: module `pm` does not open `pm`       | `InaccessibleObjectException`: module `pm` does not open `pm`       | same as `72c77cc9b5`         |
| `pm` `Hidden`          | `InaccessibleObjectException`: module `pm` does not open `pm`       | `[hi=w, pi=w]`                                                      | `[hi=w, pi=w]`               |
| `pm` `PubImplFinal`    | `[pf=w, pi=w]`                                                      | `[pf=w, pi=w]`                                                      | `[pf=w, pi=w]`               |

The new head resolves both keys of the failing case, and the output of the `pm` probe is equal on `72c77cc9b5` and on the
new head. The exported public control and the earlier cases are unchanged.

Gates on the new head `a4367c291d`, all on 2026-12-10, with the logs outside the repository:

- The commit built on its own with Temurin 21, `-pl common,eventsourcing -am` with `ReflectionUtilsTest` (60 tests) and
  `AnnotationBasedTagResolverTest` (41 tests): successful, 0 failures.
- `./mvnw -pl eventsourcing,modelling,test -am verify` on Temurin 21: successful, with the same module totals as at
  `72c77cc9b5`: 55, 5666 (616 skipped), 581 (3 skipped), 781 (54 skipped), 186, 612 (9 skipped) and 191 tests, 0
  failures and 0 errors in each.
- `AnnotationBasedTagResolverTest` (41 tests) on Temurin 25: all passed.
- Javadoc of `eventsourcing` through the `javadoc` profile on Temurin 21: successful.
- JaCoCo through the `coverage` profile over the diff from the base: 56 changed executable lines covered and 1 not, the
  line of the export check (`AnnotationBasedTagResolver.java:201`, no missed instruction, 1 missed branch). That branch is
  the not-exported case, which the class path cannot reach, as expected; only the probe reaches it.
- The IntelliJ formatter with `axon_code_style.xml`: only the lines 142 and 143 of the test, the meta-annotation
  `@interface CourseRef`, are put into a reformatting hunk, as at `72c77cc9b5`; the resolver is not reported.
- Qodana with the committed `Project_Default.xml` and `--diff-start` at the base: 0 problems. The planted unused method
  `qodanaPlantedProbe` on a dangling commit was reported first, so the scan reaches the changed files.
- The local CodeRabbit runs 18 and 19, no new findings (see the section Local CodeRabbit review).

Independent review, round 1, by a fresh agent given only the review brief, on `2fc77090f3` and the first drafts: no major
finding. It built extra module-path probes, with a package that is opened but not exported, a qualified export, and a
module with a public superclass override, a generic bridge, a record accessor, a protected base method and a tagged
interface on a record field. No payload that resolved on `72c77cc9b5` fails or changes on the new head; the superclass
override, the generic bridge and the record accessor of a hidden class fail on the base and on `72c77cc9b5` and resolve
on the new head; the protected base method and the tagged interface on a record field fail on all three; the class path
output is identical on all three jars. Minor, fixed: the inline draft said "does not export", while a package that is
opened but not exported resolves too, so it now says "neither exports nor opens to Axon". Minor, fixed: the comment draft
referred to the wrong example of the issue, so the reference was dropped. Nits, applied: the Javadoc wording "neither
exported nor opened" and the note why the module of `ReflectionUtils` is checked, and the inline draft now says that the
read declaration is preferred where a group has one and names the superclass, generic bridge and record accessor
shapes. Nit, kept: the sentence of the body "before, a failure to make any of them accessible failed the resolution" is
loose for the not-exported case, where `main` fails when it invokes the member and not when it makes it accessible;
accepted, with no body edit.

Body edit: none proposed. The module bullet of the body, "In a module that does not open its package to Axon, a member
declared more than once now resolves when one of its declarations can be read without `setAccessible`", stays accurate
on the new head: in the probe case the package is neither exported nor opened and the interface declaration can be read
without `setAccessible`, so the member now resolves.

Open points for the author's approval:

- The not-exported branch of the new check has no unit test; it is the one missed branch of the coverage run, reached
  only by the module-path probe.
- The answer to the architecture finding is without a code change; this is the recommendation of the agent, awaiting the
  author's decision.
- Every local CodeRabbit finding is fixed or answered: runs 18 and 19 found nothing new.

Reply in the thread of inline comment 4864862199 (posted only after the author's approval):

<!-- prettier-ignore -->
````markdown
Confirmed: when a public class of a package that its module neither exports nor opens to Axon overrides a method of a tagged interface in an exported package and adds its own `@EventTag`, the class declaration was kept, and Axon cannot invoke it. `main` fails on the same payload, because it reads that class declaration on its own.
Fixed in a4367c291d: where a group has one, it is now read through a public, non-final declaration of a public class in a package exported to the module that reads it. A module-path probe now resolves both keys of that class, and of the same shape with a superclass, a generic bridge or a record accessor, while the results for a public class of an exported package and for the earlier module cases stay the same; there is no unit test, as the tests run on the class path, where every package is exported.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Comment on the pull request (posted only after the author's approval):

<!-- prettier-ignore -->
````markdown
On the architecture finding about an accessor that returns `null` or an empty collection: no code change, as this is the first behaviour change listed in the description.
When a record component and its explicit accessor both carry `@EventTag`, the value of the accessor is the value of the component, so an accessor that returns `null` or an empty collection gives no tag, as any tagged member with such a value does on `main`. On `main` the value of the field came in only because the component was read a second time, which #5372 removes.
A record that wants the value of the field as its tag keeps `@EventTag` on the component only; the field is then read, also when an explicit accessor returns something else.
A creation without loading derives its append condition from the tags of the first tagged event it appends, so an event without tags gets no such condition on `main` either.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Publication on 2026-12-10, after the author's explicit approval: `a4367c291d` was pushed to the fork branch
`enhancement/5372/resolve-record-component-once` as a fast-forward from `72c77cc9b5`, and the head of #5392 read back as
`a4367c291d3230d981533c5a9b4c45c73e09ebce`. The reply
([4865620202](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4865620202)) went into the thread of the
inline comment 4864862199, and the pull request comment
([7570203047](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7570203047)) answered the architecture
finding; both read back equal to the drafts above, apart from the trailing newline that `jq` adds. The body was not
edited in this round. CodeRabbit then marked the thread outdated and resolved it.

### Second CodeRabbit review of AxonIQ/AxonFramework#5392 (2026-12-10)

CodeRabbit reviewed the new commit at 00:20Z on 2026-12-10, review 6271638807, state `COMMENTED`
([review](https://github.com/AxonIQ/AxonFramework/pull/5392#pullrequestreview-6271638807)), over `72c77cc9b5` to
`a4367c291d`, with no inline comment and one minor architecture finding in the review body. Claim: a non-empty tag set
can still make the check for a duplicate miss events stored before the change. For the two-key record of the tests, a
component with `@EventTag(key = "course")` and an explicit accessor with a plain `@EventTag` that returns another value,
`main` stored `course=c-1` and `courseId=C-1`, while the branch gives `course=C-1` and `courseId=C-1`; an append
criterion needs every one of its tags on one stored event, so it misses the old event, also in the check of a creation
without loading. Suggestion: keep a common identity criterion across both tag forms, or migrate the affected history.

Verification: the matching of `main` and of the branch is `tags.containsAll(criterionTags)`, and a creation without
loading adds an append condition at `ORIGIN` from the tags of its first tagged event only. A probe of the reviewer
resolved each payload with the resolver of `main` and with that of the branch, and matched each criterion against the
other side's stored tags:

| Payload                                                                  | New criterion, old event | Old criterion, new event |
| ------------------------------------------------------------------------ | ------------------------ | ------------------------ |
| Two-key record (key only on the component, accessor returns other value) | misses                   | misses                   |
| `UpperCased` from the issue (one key)                                    | matches                  | misses                   |
| Accessor with a superset of the keys of the component                    | matches                  | misses                   |
| Single-pass `Iterable` with two keys                                     | misses                   | matches                  |
| Plain record, or accessor that returns the stored value                  | matches                  | matches                  |

An accessor that returns `null` or an empty collection gives no tags, so a creation without loading gets no condition at
all, which the comment of the first round already answered.

Disposition, recommended by the agent and approved by the author: no code change. The issue named this behaviour change
for the maintainers to judge, `collectMatchingMethodsAndFields`, which the maintainer suggested, reads such a component
through its accessor only as well, and keeping the old tags would mean reading the component twice again. The answer is a
pull request comment, as the finding has no thread, and one paragraph added to the pull request body after the list of
behaviour changes, so that the effect on stored events is in the description; whether it needs a release note or a
migration path is left to the maintainers.

Independent fresh-agent review of the drafts:

- Round 1: 2 major findings. The comment named `UpperCased` as the main case, but with one key the old events carry
  the value of the accessor too and still match; the body sentence claimed a miss for every changed tag set, which is
  false for `UpperCased`. Minor findings: the empty tag set, the reverse direction, and the module change, which cannot
  affect stored events because resolution failed on `main`. All fixed: the comment names the two-key shape, the one-key
  case, the reverse direction and the single-pass `Iterable`, and the body sentence names the affected shapes.
- Round 2: no major finding. One minor (the body condition narrowed to a key that only the component carries, as an
  accessor with a superset of the keys still matches) and one nit (the reverse direction worded as criteria built from
  the tags stored on `main`), both applied.

Publication on 2026-12-10, after the author's explicit approval: the live body was first read back unchanged since the
first round, then edited with the added paragraph and read back equal to the draft, and the pull request comment
([7570590187](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7570590187)) was posted and read back
equal, both apart from the trailing newline that `jq` adds.

The added body paragraph:

<!-- prettier-ignore -->
````markdown
Events stored before this change keep the tags they were stored with, so a criterion built from the new tags misses those that do not carry all of them, also in the check of a creation without loading: this applies to a component that carries a key its explicit, tagged accessor does not, where the accessor returns a different value, and to a single-pass `Iterable` with more than one key. For a component and an explicit accessor that both carry `@EventTag` and return different values, a criterion built from the old tags also misses events stored after this change.
````

The pull request comment:

<!-- prettier-ignore -->
````markdown
On the architecture finding of the second review, about events stored before this change: correct for the record it names. When a component carries `@EventTag(key = "course")` and its explicit accessor carries a plain `@EventTag` and returns a different value, `main` stored `course=c-1` and `courseId=C-1`, while this change gives `course=C-1` and `courseId=C-1`, so a criterion built from the new tags does not match the old events, also in the check of a creation without loading.

This needs a key that only the component carries and an accessor that returns a different value. With one key, as `UpperCased` in the issue, the old events carry the value of the accessor as well and still match, and a record whose accessor returns the stored value keeps its tags. The other direction holds too: a criterion built from the tags stored on `main`, or from the value of the field, does not match events stored after the change. Among the other changes, a single-pass `Iterable` with more than one key now gives tags for every key, so events stored with the tags of the first key only are missed in the same way; an accessor that returns `null` or an empty collection gives no tags at all, as answered above.

The issue named this change for the maintainers to judge, and `collectMatchingMethodsAndFields`, suggested there, also reads such a component through its accessor only. Keeping the old tags would mean reading the component twice again, which is what #5372 removes, so I added a sentence on stored events to the description and left the code as it is; whether this needs a release note or a migration path is for the maintainers to decide.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Maintainer triage of AxonIQ/AxonFramework#5392 (2026-12-10)

At 08:07Z on 2026-12-10 the maintainer `smcvb` assigned the pull request to the author, set the labels `Type: Enhancement` and
`Priority 4: Would` and the milestone Release 5.5.0, as for the author's other pull requests of this milestone. The
reviews requested from `schananas`, `hatzlj` and `MateuszNaKodach` are pending; no new comment came with the triage.

Next: the review of the maintainers.

### Relation to AxonIQ/AxonFramework#5387 (2026-12-11)

[AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387) (UP-0004) adds an opt-in Kotlin tag
resolver that builds on core's tagging: it hands a payload type without a tagged value class member to
`AnnotationBasedTagResolver` and repeats core's member handling for the payload types it resolves itself, so it will
follow the semantics of #5392. On 2026-12-11 the comment on #5392
([comment](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7605444880)) suggested deciding it first, and
the comment on #5387 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7605449155)) named where
the Kotlin resolver would differ from core after #5392 and asked about a hook in core. Both were posted that day and
read back equal to the texts in [UP-0004](0004-tag-resolver-value-classes.md), which also holds the review of #5387 on
its own merits. Read on 2026-12-11 at 01:24Z, #5392 is open and not a draft at the head `a4367c291d`, its review
decision is `REVIEW_REQUIRED`, and it has no reply to the comment and no maintainer comment or review.

### Maintainer reply on the order of AxonIQ/AxonFramework#5392 and #5387 (2026-12-11)

At 16:41:47Z on 2026-12-11 the maintainer `smcvb` answered the comment on the order
([comment](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7627549075)): he will follow it, #5392 first
and then #5387, once he gets to the review. The team first finishes its priority 1 work, and aims to resolve the
outstanding pull requests before the release candidate of 5.5.0 at the end of the year. The reply asks nothing, so
nothing is answered. #5392 awaits the review of the maintainers.

### Review of AxonIQ/AxonFramework#5392 by MateuszNaKodach (2026-12-17)

MateuszNaKodach reviewed the pull request at `a4367c291d` (review 6396932224, `COMMENTED`, 23:34:20Z) with four inline
notes. He accepted both behaviour changes and built a compatibility probe on the branch `probe/5392-compat` of the
upstream repository. The live re-read of 2026-12-18 found no other note and no answer by `smcvb`.

| Note       | Ask                                                                                | Answer                                               |
| ---------- | ---------------------------------------------------------------------------------- | ---------------------------------------------------- |
| 4966572436 | a 5.5.0 release-notes line for the record component read once through its accessor | `c4dd063f8b`, new `[#release_5_5]` section           |
| 4966572661 | its own release-notes line for the single-pass `Iterable` with two keys            | `c4dd063f8b`, second item of that section            |
| 4966572902 | a module-path test of the export check                                             | `c75863c106`, `AnnotationBasedTagResolverModuleTest` |
| 4966573119 | optional: one holder per target instead of two maps, with a `register` helper      | `4ef6c89278`, `TargetGroup`, without the helper      |

The three commits sit on top of the published head; nothing is pushed before the author approves.

- `c75863c106` compiles a named module at test time with the JDK compiler: an exported interface tags a method that a
  public class of a package the module does not export overrides with its own `@EventTag`. It loads the module in its
  own layer with the test class loader as parent and resolves the tags. With the export check of
  `isReadableWithoutSetAccessible` removed in a scratch build, it fails with a `TagResolutionException` whose root cause
  is `IllegalAccessException: ... module tagged does not export tagged.internal to unnamed module`; at the head it
  passes with `[iface=hidden, own=hidden]`, the result of the earlier module-path probe. No dependency is added.
- `4ef6c89278` replaces the two maps by one `TargetGroup` per target, created with its first declaration. The first
  Qodana run flagged the field that started as `null` (`NotNullFieldNotInitialized`, `ConstantValue`), so the
  constructor takes the first declaration. The `register` helper was left out, because with the holder each loop
  already adds its declaration in one call; the resolver tests pass unchanged.
- `c4dd063f8b` adds a `[#release_5_5]` section to `major-releases.adoc` with a short introduction, as the 5.3 section
  has, and three items: the record component read once, the single-pass `Iterable` with two or more keys, and a method
  tagged in several declarations or through a bridge method called once, the sixth failure of the compatibility probe
  (`CountsOnEveryCall`). The two fact reviews found the two-item version incomplete. The release notes of upstream list
  pull request titles at release time, so the section holds only these behaviour changes. Vale with the upstream
  configuration reports nothing on the new lines.
- #5392 stays out of the forum reply and the #5387 comment: it is an optimisation, not a contract question (decision of
  2026-12-11), and nothing should read as if it were incomplete.

Gates on 2026-12-18: `common,eventsourcing` builds with `verify -DskipTests` at `c75863c106` (the code of the checked
`4f85ea0bb6` with one Javadoc line wrapped anew) and at `4ef6c89278`; `./mvnw -pl eventsourcing,modelling,test -am verify` on
Temurin 21 succeeded on the code of `c4dd063f8b`; the two test classes pass on Temurin 25 (41 and 1 tests); the
`javadoc` profile succeeded at `8afe90dc8fc9274fa037586ec2787cacfdff8678` with no warning on the resolver. JaCoCo through the `coverage` profile: all
58 executable changed lines of `AnnotationBasedTagResolver` covered, with no missed branch; the module test now reaches
the not-exported branch that the run of 2026-12-12 missed. The IntelliJ formatter with `axon_code_style.xml` wrapped
one Javadoc line of the module test anew, folded into its commit, and would indent the blank lines of its two text blocks,
which the compiler strips (declined). Qodana in diff mode from `0640e63a64` with the committed project profile: a
planted unused method was reported first; the first run also found `NotNullFieldNotInitialized` and `ConstantValue` on
`TargetGroup.readMember`, fixed in `4ef6c89278`, and the rerun found only the planted probe's two problems. Local
CodeRabbit run 21 at `ce67bbddff` (the code of `c4dd063f8b` but the Javadoc line): no new findings.

The body edit replaces the sentence that the module-path behaviour "is checked with a module-path probe only, as the
test setup runs on the class path" by "`AnnotationBasedTagResolverModuleTest` checks this in a named module that it
compiles at test time", "in the check of a creation without loading" by "when a creation command is checked without
loading the entity", and the Verification line names the new test class and "the test classes on JDK 25".

Draft reply to 4966572436:

> Added in c4dd063f8b: a new 5.5 section in `major-releases.adoc` lists the tag changes and asks users with one of those shapes to check their criteria.
> The record component item also says that an accessor returning `null` or an empty collection now gives no tags for the component, as in the last two rows of your table.
> Besides the two cases you named, it lists a third: a method tagged where it is declared and where it is overridden is now called once for all its keys.
> Before, it was called once for each tagged declaration, so a getter that returns a new value on every call gave a tag for each value, as in the sixth failure of your compatibility probe.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4966572661:

> Added in c4dd063f8b as its own item in the new 5.5 section of `major-releases.adoc`, next to the record component item.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4966572902:

> Added in c75863c106: `AnnotationBasedTagResolverModuleTest` shows that a tagged method declared in a package the module does not export is read through its exported declaration, and fails without the export check.
> The test compiles a small named module at test time and loads it in its own module layer.
> The module exports an interface with a tagged method, and a public class in a package it does not export overrides that method with its own `@EventTag`.
> Both tags are found from the declarations; the export check only chooses the interface method to invoke, and without it the call through the class fails with a `TagResolutionException`, ultimately caused by an `IllegalAccessException`.
> It needs only the JDK compiler, so no dependency is added.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4966573119:

> Done in 4ef6c89278: one `TargetGroup` per target member now replaces the two maps and holds the declaration to read through and the keys, so the field loop and the method loop each add a declaration with one call.
> I left out the separate `register` helper: with the holder, each loop already adds in one call, so the helper would add a method without removing a line.
> The resolver tests pass unchanged.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Publication on 2026-12-18, after the author's explicit approval: `a4367c291d..c4dd063f8b` was pushed to the fork
branch as a fast-forward, the four inline replies above were posted (4976405679, 4976406034, 4976406389, 4976406746)
and the body edit applied, each read back equal to the approved text. The review of MateuszNaKodach was re-requested
through the "Re-request review" button in the author's signed-in browser session, because the API returns 404 for a
contributor from a fork. Next step: wait for his review and the maintainers' decision on the merge order with #5387.

### CodeRabbit reviews after the answers to MateuszNaKodach (2026-12-18)

The cloud review of `c4dd063f8b` posted one inline "Minor" comment (4976446962) with a title and no description; the
CodeRabbit app showed nothing more. With the author's approval the agent asked in the thread
([4976593420](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4976593420)), and CodeRabbit withdrew the
finding and resolved the thread. Two additional comments of that review, citing the project's `CLAUDE.md`, asked for
AssertJ and `EventTestUtils` in `AnnotationBasedTagResolverModuleTest`. Commit `724ebe0656` applies both: the
assertions use `assertThat`, and the event message comes from `EventTestUtils.asEventMessage`. Gates: the module test
and the 41 resolver tests pass on JDK 21 and 25, the IntelliJ formatter leaves the files unchanged, Qodana reports only
the two problems of the planted probe, and local CodeRabbit (0.9.9, `--fresh`, run 22) reports no new findings. The
author approved the push, `c4dd063f8b..724ebe0656`.

The cloud review of `724ebe0656` had no inline comment and three major architecture findings in its body: the check of
a creation without loading, an accessor that returns `null` or an empty collection, and an entity that loads by the old
tag. All three repeat the findings answered on 2026-12-10 and follow from the behaviour change that the description and
the 5.5 release notes name. With the author's approval the agent answered without a code change
([7839328108](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7839328108)). Next step unchanged: the
review of MateuszNaKodach and the maintainers' decision on the merge order with #5387.

### Approval of AxonIQ/AxonFramework#5392 (2026-12-21)

MateuszNaKodach approved the pull request at 15:31:25Z on 2026-12-21 at `724ebe0656`
([review 6443234311](https://github.com/AxonIQ/AxonFramework/pull/5392#pullrequestreview-6443234311)). He found nothing
broken when he tried it on his sample application, wrote that the other points of
[post 4](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/4) of topic 6865 can be added on
top after the merge, and asked: "Do you want to add anything here, or can we merge it right away?" The question needs an
answer (ADR-0030, Answers to maintainer responses).

The check `Test and Build on JDK 25` failed on that head, because the OpenRewrite tests of `axon-migration` could not
download POMs from Maven Central (HTTP 429). The previous head `c4dd063f8b` passed the same check.

The author drafted the reply, and it went through the reviews and received the approval on 2026-12-21, together with the
forum reply of the same day. [UP-0032](0032-tag-resolver-contract.md) records the reviews and the approval once. The
reviews moved the commitment to switch #5387 to the hook out of this reply and into the forum reply;
[UP-0004](0004-tag-resolver-value-classes.md) owns the hook. The reply was posted at 15:52:40Z as
[comment 7917939269](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7917939269) and read back equal to
this text:

<!-- prettier-ignore -->
````markdown
@MateuszNaKodach Thanks for the review, and for trying it on your sample app! I have nothing to add here, so I'm happy for it to be merged as it is.

The red `Test and Build on JDK 25` check is not about this change: the OpenRewrite tests of `axon-migration` couldn't download POMs from Maven Central (HTTP 429). The previous commit passed the same check, so a re-run should turn it green.

After the merge I'll pick up the [points from the forum](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/4).

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

State, read at 17:16Z on 2026-12-21: open and not a draft, approved, not merged, at head `724ebe0656`, mergeable state
unstable because of the red check.

Next: `smcvb` requested changes on 2026-12-24; see the next subsection.

### Review of AxonIQ/AxonFramework#5392 by `smcvb` (2026-12-24)

`smcvb` requested changes at 08:56:40Z on 2026-12-24
([review 6458130240](https://github.com/AxonIQ/AxonFramework/pull/5392#pullrequestreview-6458130240)): the release
notes of the pull request should be short and point to it, as every other entry does, because the issue and pull request
descriptions carry the details. Four inline comments:

| Comment    | Place                                           | Ask                                                                                                 | Answering commit |
| ---------- | ----------------------------------------------- | --------------------------------------------------------------------------------------------------- | ---------------- |
| 5044155577 | `major-releases.adoc:9`                         | drop the paragraph, or package it in one or two sentences that refer to the pull request            | `b8fe994bf8`     |
| 5044184102 | `AnnotationBasedTagResolver.java:179`           | move `preferredReadMember` and `isReadableWithoutSetAccessible` into `TargetGroup`, their only user | `3185ffa643`     |
| 5044199123 | thread 4966572661                               | remove the release-notes item for the single-pass `Iterable`                                        | `b8fe994bf8`     |
| 5044249028 | `AnnotationBasedTagResolverModuleTest.java:106` | `Assumptions#assumeThat` instead of `assertThat`, so a contributor without a JDK is not broken      | `130a8a4522`     |

The pull request was `dirty`: upstream `main` (`8f1497e83b`) had added its own 5.5 section with a list of behavioral
changes, which conflicted with the release-notes addition of the pull request. MateuszNaKodach had asked for those lines
on 2026-12-17 (threads 4966572436 and 4966572661). On 2026-12-24 the author approved dropping them. In practice the
maintainers edit the release notes themselves, and the pull request body already describes every
behaviour change. Commit `b8fe994bf8` therefore removes the whole addition, so the page is as it was before the pull
request. Without it the pull request no longer conflicts with `main`, and no merge of `main` is needed: `git merge-tree`
of `130a8a4522` with `8f1497e83b` reports no conflict. A first version merged `main` (`bf60f343e0`) before the removal;
it was never pushed and was replaced by the three commits on `724ebe0656`, whose Java changes are identical. The
Contract is unchanged.

Gates on `130a8a4522`:

- Builds. Each commit after `724ebe0656` builds. `verify` of Modelling, Event Sourcing and Test Fixtures passes on JDK
  21, and the test classes pass on JDK 25. `javap` lists both moved methods in `TargetGroup`.
- The new assumption. With `--limit-modules java.se,jdk.unsupported,jdk.zipfs`, which leaves the runtime without a
  compiler, the module test is skipped at `130a8a4522` and fails at `3185ffa643`.
- Format. The IntelliJ formatter touches only blank lines of a text block that predates this round.
- Local CodeRabbit run 25 reports one unverified finding, which the code refutes (subsection Local CodeRabbit review).
- Qodana with the committed `Project_Default.xml` in diff mode from `0640e63a64` reports only the two problems of the
  planted probe.

Qodana 2026.3.1 RC hangs in the Maven import with the Maven 3.10.3 wrapper that `main` brought. This was bisected on
2026-12-24: `724ebe0656` passes with the 3.10.2 wrapper and hangs when only the wrapper changes. The branch keeps the
3.10.2 wrapper of its base, so the scan needed no change.

The reviews:

- The fact pass (Opus) found no defect in the commits or the drafts.
- Both fact passes flagged the CodeRabbit summary in the body. It still says that the release notes describe the tag
  changes, so it goes to the author with the drafts, and the publication plan checks it after the push.
- Codex also raised points on text and code that predate this round:
  - the module-access sentence of the body;
  - a runtime without the `java.compiler` module, where `ToolProvider` itself is missing;
  - the module name, which the module test fixture writes twice.
    They are kept for the author's eye.
- The reader passes, run twice, led to these changes:
  - the comment on the review is one sentence, because no merge needs explaining;
  - the assumption reply drops the reason that `smcvb` gave.

The author approved the commits and the texts on 2026-12-24, and they were published the same day:

- The push `724ebe0656..130a8a4522` is a fast-forward, and every SHA named in a reply is on the pushed head.
- Four replies, each read back equal to its approved text:
  - [5047260436](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5047260436) in 5044155577;
  - [5047260770](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5047260770) in 5044184102;
  - [5047261120](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5047261120) in 4966572661;
  - [5047261454](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5047261454) in 5044249028.
- The comment on the review,
  [8036318010](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-8036318010), read back equal.
- The review of `smcvb` was re-requested through the "Re-request review" button in the author's signed-in browser
  session at 14:32:26Z.

The pull request is no longer `dirty`. Its state is `blocked`, waiting for reviews. The thread of MateuszNaKodach
4966572436 keeps its reply of 2026-12-18 without a new one, by the author's choice. CodeRabbit reviewed `130a8a4522` with no new
comment. It regenerated its summary in the body, which no longer mentions release notes, so no body edit was needed.
The fork CI of `130a8a4522` passed: both test-and-build runs on JDK 21 and JDK 25, and the CLA check.

### New description of AxonIQ/AxonFramework#5392 (2026-12-26)

The pull request was reviewed again by the rules of the skill `contribute-to-axoniq`. The code needed no change, and the
head is still `130a8a4522`. On top of upstream `main` of that day 798 tests pass and 54 are skipped. The description was
long and started from the internals, so it was rewritten: what was wrong, the change, and the three cases in which a user
sees a difference. It was set after the author's approval and read back equal.

One behaviour has no test: an accessor that returns `null` or an empty collection gives no tag. A probe confirmed it,
and the description names it.

````markdown
Resolves #5372

`AnnotationBasedTagResolver` read a tagged component of a Java record twice for every event, once from the field and once from the accessor. This PR reads it once. Ordinary events keep their tags. A few unusual ones get other tags than before, and they are listed under "What changes for users".

## What was wrong

```java
record CourseCreated(@EventTag String courseId) {
}
```

The Java compiler copies `@EventTag` to the field of `courseId` and to the accessor it generates. The resolver read both, only to get the same tag twice.

The same happened to a method that has `@EventTag` on more than one of its declarations, for example in an interface and in the class that implements it. It was invoked once for each of them.

## Change

- A record component is read once, through its accessor, when the accessor carries `@EventTag` too. An accessor written by hand without `@EventTag` is not used, and the field is read as before.
- A method with several tagged declarations is invoked once.
- When the annotations on the field and the accessor, or on the declarations of a method, have different keys, the one value gets a tag for each key.
- An `Iterable` is traversed once for all its keys.

Reusing `ReflectionUtils.collectMatchingMethodsAndFields`, as suggested in the issue, would lose tags. For a record it always takes the accessor instead of the field, even when the accessor is written by hand and only the field carries `@EventTag`.

## What changes for users

There are three cases. In the first two an event gets other tags than before, and in the third an event that used to fail now works.

Events that are already stored keep their tags. In cases 1 and 2 a new event can therefore have other tags than an old one with the same content. Criteria that match only one of them miss the other, both when an entity is loaded and when an append is checked for conflicts. Anyone with such an event should check the criteria that use its tags.

**1. The field and the accessor of a record give different values.** This takes an accessor that is written by hand and carries `@EventTag` itself:

```java
record CourseCreated(@EventTag String courseId) {

    @EventTag
    public String courseId() {
        return courseId.toUpperCase();
    }
}
// before: courseId=c-1, courseId=C-1    after: courseId=C-1
```

Only the value of the accessor counts now. When the accessor returns `null` or an empty collection, there is no tag.

**2. A second read gives another result than the first.**

| Tagged member                                                                                      | Before                                       | After              |
| -------------------------------------------------------------------------------------------------- | -------------------------------------------- | ------------------ |
| Method with several tagged declarations that returns a new value on every call                     | a different value for each declaration       | one value          |
| `Iterable` that can be traversed only once, in a record component or with several `@EventTag` keys | tags for the first key only, or an exception | tags for every key |

**3. The event is in a Java module that does not open its package to Axon.** A tagged record component always failed there, because Axon could not read the field. It now works when the record is public, its package is exported and the accessor carries `@EventTag`, as a generated one does. A method with several tagged declarations now works when one of them is a public method of a public type in an exported package.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Merge of AxonIQ/AxonFramework#5392 (2026-12-28)

`smcvb` approved `130a8a4522` at 09:32:13Z on 2026-12-28 with "My concerns have been addressed, hence I'm approving this
pull request." ([review](https://github.com/AxonIQ/AxonFramework/pull/5392#pullrequestreview-6528461856)) and merged it
two minutes later as `e2c31c5cb471c5b389f770eea943061f07b47acd`. #5372 was closed as completed
([comment](https://github.com/AxonIQ/AxonFramework/issues/5372#issuecomment-8145997119)). Both are in the milestone
Release 5.5.0.

The first release with the change is 5.5.0-RC1 of 2026-12-31; 5.4.4 does not contain it. Checked on 2027-01-01 against
both: 5.5.0-RC1 reads a tagged record component once and 5.4.4 twice. The reproducer prints the same tags for
`CourseCreated` in both, and for `UpperCased` 5.5.0-RC1 keeps only the value of the accessor.
