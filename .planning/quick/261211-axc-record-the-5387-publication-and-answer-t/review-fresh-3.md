Review of #5387: PUB 4555efa250..HEAD 5af9324214, plus the five texts

HEAD is 5af93242147a1fedc5dce4c3bdd60f766813348e. I built HEAD in a copy of my own and ran `AnnotationBasedKotlinTagResolverTest` on JDK 21: 41 tests, 0 failures, 0 errors. That matches the "41 tests" in the body edit. The copy is deleted.

## Findings

**F-01 (minor, checks 2 and 6): the JPA note and the architecture comment leave out that the two histories are read in no defined order.**
- How `OrEventCriteria.flatten()` builds the set at BASE (`messaging/.../eventstreaming/OrEventCriteria.java:56-59`):
  ```java
  return criteria.stream().flatMap(c -> c.flatten().stream()).collect(Collectors.toSet());
  ```
  The result is a `HashSet`.
- `AggregateBasedJpaEventStorageEngine.source` (`eventsourcing/.../jpa/AggregateBasedJpaEventStorageEngine.java:268-275`) builds one `AggregateSource` per criterion of `condition.criteria().flatten()` and chains them with `reduce(..., MessageStream::concatWith)`.
- So `EventCriteria.either(old, new)` from `TagResolverExamples.kt` may give the entity the events under the new identifier before those under the old one.
- This is CodeRabbit's "concatenates rather than merging into one ordered history" point, and it is the strongest reason for the conclusion. The stated reason is weaker: an append under the old identifier only happens with a writer still on the old resolver, or after a rollback.
- The guide (`eventsourcing.adoc:118-121`) never mentions the order. The draft comment says "read the two streams one after the other", which suggests the order is fine.
- Proposed guide lines (each under 120 columns):
  ```
  With the `AggregateBasedJpaEventStorageEngine`, the value of an event's single tag is the identifier of its aggregate.
  When a switch changes that value, the new events of an entity get a new identifier and a sequence that starts again.
  Criteria that match both values read the events of each identifier in turn, in no defined order.
  An append under one identifier is not checked against the events appended under the other.
  With this engine, register the resolver before the first event is stored.
  ```
- In `draft-comment-architecture.md`, replace "read the two streams one after the other, but an append …" with: "read the two streams one after the other, in no defined order, since `flatten()` collects the criteria into a set, and an append under one identifier is not checked against the events appended under the other."
- Add the same point to the message of 84f57bc8b1. It is still unpushed, so it can be amended.

**F-02 (minor, checks 2 and 6): only the JPA engine is named.**
- The reference guide at BASE also documents `AggregateBasedAxonServerEventStorageEngine` as aggregate-based storage: `docs/reference-guide/modules/migration/pages/paths/event-store.adoc:29,58,69`.
- The general section `events/pages/event-store-internals.adoc:244-250` ("Aggregate-based storage") speaks of aggregate-based storage as a whole.
- The 96d4593207 message and thread reply 4842316877 also spoke of "aggregate-based storage" in general.
- A maintainer is likely to ask whether the Axon Server aggregate engine behaves the same. Its code is not in this repository, so I could not verify it.
- Proposal: confirm that it uses the single tag value as the aggregate identifier. If it does, write "With an aggregate-based storage engine, such as the `AggregateBasedJpaEventStorageEngine`, …" in the guide, in the architecture comment ("on aggregate-based storage") and in the body bullet. If it is not confirmed, keep the JPA-only wording.

**F-03 (minor, check 3): the body edit changes one statement the new commits did not affect.**
- Live: "and so are Java payloads". New: "and so are members declared in Java classes".
- The old wording was already untrue at PUB. A Java subclass of a Kotlin class with a value class property (fixture `JavaChildOfKotlinValueClassHolder`) is boxed, and the guide already said "any member of a Java class".
- The other three changes are each tied to a new commit: delegation (66c516d0cf), the boundary and value class payload (5af9324214), wrapped collections and JPA (1798969d62, 84f57bc8b1), and the 39→41 test count.
- Proposal: keep the correction, since leaving a false statement is worse, and accept it as a deliberate deviation from "nothing else". The alternative is to drop it and fix it separately.

**F-04 (nit, check 4):** in `draft-reply-4881477590.md:2`, `region=EU` is a tag value but is not in a code span; CodeRabbit wrote it in code. Change to "once per entry, as `region=EU`, and …".

**F-05 (nit, check 2):** the KDoc sentence at `AnnotationBasedKotlinTagResolver.kt:58-61` ("a tag that it rejects, such as … which Kotlin compiles …, is rejected here too") has an ambiguous "it" and three nested clauses. Proposal:

> Beyond these differences and what is described below, this resolver supports nothing that the [AnnotationBasedTagResolver] does not support, and a tag that the [AnnotationBasedTagResolver] rejects is rejected here too, possibly with a [KotlinTagResolutionException]. For example, Kotlin compiles a property or function that a value class payload declares, other than its underlying property, to a static method that takes the underlying value, so a tag on it is rejected.

**F-06 (nit, checks 1 and 5):** `AnnotationBasedKotlinTagResolverTest.kt:310,326` puts the `ComputedLabel` row (a property) in the method source "same failures as the AnnotationBasedTagResolver for invalid tagged functions". The comment on the row explains it, so this is acceptable. Optionally rename the source to "…for invalid tagged methods".

**F-07 (nit, check 3):** the body's Verification line (`./mvnw … verify` on JDK 21, the test class on JDK 25) needs re-running on HEAD before posting. I only ran the test class, on JDK 21.

## Overall view per check

1. **Commits.** All four answer their finding minimally.
   - 66c516d0cf matches the code: `taggedMembersOf` returns `null` at line 122 for a function with parameters or one returning void, and at line 127 when nothing differs from the default.
   - Delegated properties and nullable value classes over a primitive do fall to `differsFromDefault == false`.
   - The `WrappedCollections` row pins `labels=box_{region=eu}` and `item=box_[a, b]`, and asserts that the defaults differ.
   - The `ComputedLabel` row asserts the same exception class and message from both resolvers, as the commit says.
2. **Statements.**
   - True against the code:
     - the boundary sentence;
     - the value class payload members, whose static `-impl` methods have a parameter and so go to the core resolver, which rejects them;
     - the wrapped-collection migration lines;
     - the single tag as aggregate identifier (`AggregateBasedEventStorageEngineUtils.resolveAggregateIdentifier`);
     - the sequence restarting, through the empty-stream marker `firstSequenceNumber - 1`;
     - the unique index (`AggregateEventEntry.java:47`, `aggregateIdentifier,aggregateSequenceNumber`, unique);
     - `ReflectionUtils.fieldsOf` and `methodsOf` not filtering statics;
     - no static-member cases in the core tests (`AnnotationBasedTagResolverTest` has only static nested classes).
   - Missing: the read order (F-01) and possibly the Axon Server engine (F-02).
3. **Consistency.** The texts agree with the published threads. The architecture comment explicitly addresses the earlier "rather than add per-store exceptions" reply (4842316877). The body edit is scoped correctly apart from F-03.
4. **Form.**
   - Every text ends with the AI line as its own paragraph, and all lines are at most 120 columns.
   - All SHAs resolve: 66c516d0cf, 1798969d62, 84f57bc8b1, 5af9324214, 96d4593207 and 4555efa250.
   - No link points outside the project.
   - The static-members comment opens with `@smcvb`, the maintainer who decided the approach in #5328.
   - Every added guide line is one sentence of at most 120 columns.
   - Minor code-span nit: F-04.
5. **Conventions.** The `[#5328]` subjects, "Refers to #5328." trailers, test style (parameterized `argumentSet` rows) and docs style all match the earlier commits.
6. **Other.** A maintainer would most likely raise F-01 (event order on JPA) and F-02 (the Axon Server aggregate engine).

**Verdict:** nothing is wrong enough to block publication, but F-01 should be fixed in the guide, the commit message and the architecture comment first, and F-02 decided, because CodeRabbit's ordering point would otherwise stay half answered.
