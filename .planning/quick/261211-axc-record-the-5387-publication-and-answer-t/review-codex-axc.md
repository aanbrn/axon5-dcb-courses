## Findings

**F-01 · HIGH · Checks 1 and 2. Delegation depends on how members are read and named.**  
`eventsourcing.adoc:71–73`, `AnnotationBasedKotlinTagResolver.kt:76–79`, `draft-reply-4881477583.md:2–4`, and `pr-body-edit.md:8` say that payloads whose members “all get the same tags” go to core. At `HEAD`, `AnnotationBasedKotlinTagResolver.kt:120–126,181–196` tests `differsFromDefault`, which is set by boxing or a different default name. `AnnotationBasedKotlinTagResolverTest.kt:558–566` demonstrates the distinction directly. Its null `absentCourse` produces no tag in either resolver and still forces Kotlin resolution. An invalid method also delegates only if discovery reaches it. An unsupported tagged field can fail first (`AnnotationBasedKotlinTagResolver.kt:104–123,208–220`). This affects the explanation in `0e0d44253a` as well.

Use this wording in the guide, KDoc, commit message, and publication texts where applicable:

> After member discovery, the resolver delegates the whole payload if no tagged member needs boxing or a different default key. It also delegates when discovery encounters a tagged JVM method with parameters or a `void` return type. The default resolver reports invalid tag methods and member-resolution failures as `AnnotationBasedTagResolver.TagResolutionException`.

**F-02 · HIGH · Checks 1 and 2. The computed-getter test supports a narrower claim about value-class payloads.**  
`f7814d5629`, `eventsourcing.adoc:67–68`, and `AnnotationBasedKotlinTagResolver.kt:58–60` say the underlying property is the only supported source of tags on a value-class payload. At `HEAD`, `AnnotationBasedKotlinTagResolver.kt:112–126,208–215` inspects methods from supertypes and uses each method’s declaring class. At `BASE`, `ReflectionUtils.java:296–304,367–371` explicitly adds declared interface methods. A value class implementing a Java interface with a tagged, zero-argument default method can therefore get a tag from that method. The new row at `AnnotationBasedKotlinTagResolverTest.kt:146–158,322–326,673–678` checks that the two resolvers report the same failure for one computed getter.

Replace the general restriction with:

> A tagged computed getter on a value-class payload is rejected if its JVM method takes the underlying value as a parameter.

Replace the blanket parity promise in `draft-reply-4881477583.md:6–7` and `pr-body-edit.md:8` with the specific rules being preserved. For the reply, use:

> The guide also calls out computed getters that compile to JVM methods with parameters. The new test checks that both resolvers report the same failure for one such getter.

**F-03 · HIGH · Checks 1 and 2. The migration text overstates when collection tags and keys change.**  
`eventsourcing.adoc:98–103` and `draft-reply-4881477590.md:1–7` describe changes without specifying the JVM representation. At `BASE`, `AnnotationBasedTagResolver.java:141–188,218–232` expands the object the JVM member returns. An already-boxed wrapper that implements neither collection interface already produces one string tag. The old default getter key is also derived from the JVM name, so it is `labels-<hash>` rather than `getLabels-<hash>`. At `HEAD`, `AnnotationBasedKotlinTagResolver.kt:165–166,181–196,261–280` changes the default name only for a mangled method and expands the resulting object if it implements `Iterable` or `Map`. The `LocalGetter` row explicitly covers an unmangled getter (`AnnotationBasedKotlinTagResolverTest.kt:408–412`). A value class implementing `Map` uses the entries of the map actually expanded, whose keys need not match the old output. The universal `toString()` statement in `pr-body-edit.md:7` also needs that collection qualification.

For the collection reply, use:

> Thanks. When the JVM member exposes the underlying collection, `AnnotationBasedTagResolver` expands it. An unkeyed `Map` uses its entry keys, and a `List` uses the explicit key or the JVM-derived default key. When the boxed value class implements neither `Map` nor `Iterable`, the Kotlin resolver emits one tag with its `toString()`. The migration note explains which old tags readers need to match, and the test checks the new tags for both wrappers.

In the guide and PR body, describe default-key changes for **mangled** getters and functions, and say that unkeyed map expansion uses the keys of the map being expanded.

**F-04 · HIGH · Checks 1 and 2. The JPA restriction needs to distinguish sourcing from a safe write migration.**  
`eventsourcing.adoc:105–107`, `draft-comment-architecture.md:3–10`, and `pr-body-edit.md:11` imply that switching always starts a new sequence or that dual criteria are ineffective on aggregate-based storage. At `BASE`, `AggregateBasedEventStorageEngineUtils.java:44–70` accepts zero or one tag and takes the identifier from the tag’s value. A key-only change leaves that identifier unchanged. `AggregateBasedJpaEventStorageEngine.java:246–261` sequences by the actual identifier. Its `source` implementation flattens the criteria and concatenates the per-identifier streams (`:265–305`). The branch order is unspecified because `EventCriteria.either` and `OrEventCriteria.flatten` collect into sets (`EventCriteria.java:268–280`, `OrEventCriteria.java:55–59`). The unique index covers `aggregateIdentifier,aggregateSequenceNumber` (`AggregateEventEntry.java:47`), so cross-stream writes do not conflict. That is the same limitation recorded in the message of `96d4593207`.

Use this wording for the architecture reply and carry the same distinction into the guide and body:

> Thanks for pointing out the JPA case. `AggregateBasedJpaEventStorageEngine` uses the single tag value as the aggregate identifier. If that value changes, new events go to a different stream with its own sequence. Sourcing with both values concatenates the streams in an unspecified order. Appends detect sequence conflicts only for the identifiers being written. Register the resolver before storing events whose aggregate identifier would change.

**F-05 · HIGH · Checks 2 and 3. Java payloads can inherit Kotlin tag behavior.**  
`pr-body-edit.md:8` says that “Java payloads” are tagged as by core. At `HEAD`, the resolver checks `member.declaringClass` (`AnnotationBasedKotlinTagResolver.kt:208–215`). The test explicitly expects a Java subclass to receive the Kotlin tag for an inherited value-class property and a different tag from core (`AnnotationBasedKotlinTagResolverTest.kt:345–346,450–454`). Replace “and so are Java payloads” with “and so are tagged members declared in Java classes.” Whether this correction belongs in the exact live-body edit remains unverified.

**F-06 · HIGH · Checks 2 and 6. The creation warning describes a default as an absolute.**  
`eventsourcing.adoc:117` says a creation command without loading “is checked for conflicts only with the tags of the first tagged event it appends.” At `BASE`, `DefaultEventStoreTransaction.java:176–185` uses those tags to initialize the condition. `DefaultEventStoreTransaction.java:248–265` then applies a configured override, and `AppendCriteriaInterceptor.java:218–229` can replace the criteria. `InMemoryEventStorageEngine.java:209–215` checks the resulting condition against stored tags. This wording predates the local commits.

Use “By default, creation without loading derives its append criteria from the first tagged event.” In the PR body, describe the limitation as “Sourcing criteria have no effect on a creation command that loads no state.”

**F-07 · MEDIUM · Checks 1 and 5. The collection row checks the exact new tags and only aggregate inequality for the old tags.**  
`5cf506f236` explains both old expansions. At `HEAD`, `AnnotationBasedKotlinTagResolverTest.kt:345–346,370–373,437–442` asserts the exact new tags and that the two complete sets differ. The row would still pass if one old expansion regressed while the other kept the sets unequal. Assert the exact `BASE` set for this fixture as well: `region=eu`, `item=a`, and `item=b`, as derived from `AnnotationBasedTagResolver.java:163–183`.

**F-08 · MEDIUM · Check 4. The full PR body ends with the generated summary.**  
`pr-body-edit.md:23` contains the required disclosure as its own paragraph. Lines 26 onward put the visible “Summary by CodeRabbit” after it. Move the exact disclosure below `<!-- end of auto-generated comment: release notes by coderabbit.ai -->` to meet the final-line requirement. Put `kotlin-reflect` in a code span at `pr-body-edit.md:10`.

## Overall assessment

**1. Commits and tests.** The four commits are narrowly scoped. Separating delegation from failure and documenting the JPA limitation are changes worth keeping, with the qualifications above. The computed-getter row checks the exception type and message. The collection row checks the exact new tags. I counted 41 test invocations in four nested groups from source. Execution on JDK 21 and JDK 25 remains unverified.

**2. Technical accuracy.** The resolver and storage findings above follow from source. `AggregateBasedJpaEventStorageEngine` is the only concrete aggregate-based storage engine I found at `BASE`. The `CourseId` example, opt-in registration, and private core exception constructors agree with the code.

**3. Published context and exact body delta.** Unverified. Read-only `gh` requests for the PR, issue, review, and inline comments failed with `error connecting to api.github.com`. The escalation attempt returned `approval request failed`. I used the supplied drafts and local history, which cannot establish agreement with the live threads, the live body, or the attribution to #5328.

**4. Publication format.** The three discussion drafts are polite, read correctly with paragraph lines joined, and have maximum line lengths of 120, 120, and 119 columns, respectively. All 15 guide lines added after `PUB` are single sentences of at most 120 columns. The short SHAs resolve in the reviewed local history and the drafts contain no out-of-project links. The body format exceptions are in F-08.

**5. Upstream conventions.** All four subjects start with `[#5328]`. The new rows use the existing nested JUnit 5 and AssertJ structure. The guide uses the established AsciiDoc format.

**6. Maintainer concerns.** The JPA note should make clear that reading both identifiers can replay the streams in either order and that append conflict detection stays scoped to the identifiers written. Those are the consequences that matter when deciding whether to switch an existing deployment.

**Verdict:** Publication is blocked by the HIGH findings. The live GitHub comparison remains unverified.