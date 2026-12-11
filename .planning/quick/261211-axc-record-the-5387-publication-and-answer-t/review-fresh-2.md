Review of PUB..HEAD (HEAD = d986dc1b407b47b341b8ed66f49610ddd5f33f4f; commits fc42371dd2, 1fb5e0c2f7, 6460970392, d986dc1b40) and the four texts for #5387.

What I checked: I read the diff, the resolver at HEAD, `AnnotationBasedTagResolver`, `ReflectionUtils`, `AggregateBasedJpaEventStorageEngine`, `AggregateEventEntry` and `AggregateBasedEventStorageEngineUtils` at BASE, plus the live PR body, comments, review 6290923839 and its two inline threads. I ran one probe in my own copy of HEAD: `-pl extensions/kotlin/kotlin -am test`, offline, JDK 21, with `AnnotationBasedKotlinTagResolverTest` and an extra probe test. The suite passes with tests="41", which matches the body's new count. I deleted the copy afterwards.

## Findings

**F-01 (major, checks 1, 2).** The new contract statement is wrong for a value class payload that overrides an interface property, and the outcome depends on reflection order.
- **Claim in the docs.** KDoc `AnnotationBasedKotlinTagResolver.kt:58-60` says "this resolver behaves as the [AnnotationBasedTagResolver], also in what it rejects, such as a tag on a property or function that a value class payload declares, other than its underlying property, which Kotlin compiles to a static method that takes the underlying value". The guide says the same in `eventsourcing.adoc:63` and `:67-68`: "Kotlin compiles them to static methods that take the underlying value, so tags on them are rejected."
- **Probe payload.** `interface Labelled { val lbl: String }` and `@JvmInline value class ProbeVc2(@get:EventTag(key = "u") val s: String) : Labelled { @get:EventTag(key = "label") override val lbl: String get() = "l-$s" }`.
- **What Kotlin compiles.** Two annotated methods: an instance bridge `public String getLbl()` carrying `@EventTag(key="label")`, and `public static String getLbl-impl(String)` carrying the same annotation.
- **Kotlin resolver result:** `THROW KotlinTagResolutionException: AnnotationBasedKotlinTagResolver supports tags in a Kotlin class on its properties and functions and on those of its companion object only, but the tagged member getLbl of ...ProbeVc2 is none of them`. The message is also misleading, because `getLbl` is a property getter.
- **Core result:** `THROW TagResolutionException: The @EventTag annotated method [public static java.lang.String ...ProbeVc2.getLbl-impl(java.lang.String)] should not contain any parameters ...`.
- **Why it is order-dependent.** In `taggedMembersOf` (`:112-125`), `TaggedMember.of` runs on each tagged method before the later methods are checked for validity. Here `getDeclaredMethods` returned `getLbl()` before `getLbl-impl`. That order is unspecified, so the exception type depends on it. The plain computed-property case in the new test row (`ComputedLabel`) does match core; the probe confirmed it.
- **Proposed fix (code).** Check every tagged method for parameters or a `void` return before mapping any member to `TaggedMember`. For example, first collect `(method, keys)` pairs, return `null` if any is invalid, then build the members. Add a test row "an overriding property of a value class payload" to `same failures as the AnnotationBasedTagResolver for invalid tagged functions`.
- **Proposed text change.** Guide `:68`: "Kotlin compiles them to static methods that take the underlying value, also when they override a member of an interface, so tags on them are rejected." The KDoc can stay as it is once the code fix makes the rejection identical.
- **Alternative without a code change.** Drop "also in what it rejects" from both places. I do not recommend it.

**F-02 (minor, checks 2, 6).** The new guide sentences hand the payload to "it", which has no antecedent.
- Guide `:69-73` read "...makes the resolver throw a `KotlinTagResolutionException` that names the member. / A failure in reading a member or in building its tags is thrown as a `KotlinTagResolutionException` too. / A payload of supported members, none of which needs boxing or a different default key, is handed to it as a whole. / So is a payload ... which it rejects."
- The nearest nouns are the exception and "the resolver". `AnnotationBasedTagResolver` was last named at `:63`. At PUB the sentence named it.
- New wording:
  - "A payload of supported members, none of which needs boxing or a different default key, is handed to `AnnotationBasedTagResolver` as a whole."
  - "So is a payload of supported members with a tagged function that has parameters or returns nothing, which `AnnotationBasedTagResolver` rejects."

**F-03 (minor, check 3).** The body edit leaves a statement that the new commits made incomplete.
- `pr-body-edit.md:9` still says "It supports tags on the properties and functions that a payload class and its supertypes declare".
- d986dc1b40 adds to the guide that a value class payload cannot be tagged on its own properties and functions other than the underlying property. That is exactly the case its commit message says "the list of supported members suggested otherwise".
- Proposed addition after the first sentence of that bullet: "A value class payload is the exception: Kotlin compiles its properties and functions, other than its underlying property, to static methods that take the underlying value, so tags on them are rejected, as in core."

**F-04 (minor, check 3).** The body edit changes a statement that no new commit touched.
- `pr-body-edit.md:8` replaces "and so are Java payloads" with "and so are members declared in Java classes".
- The new wording is more accurate: a Java subclass of a Kotlin payload is boxed for its Kotlin-declared members. But it fixes something that was already imprecise at PUB, not something the new commits made untrue.
- Either keep the live wording, or keep the correction and mention it to the author as a deliberate extra fix. Do not let it ride along silently.

**F-05 (minor, checks 4, 6).** `draft-comment-architecture.md` opens with an unrelated question, and its main answer is buried.
- Lines 1-7 are a question to `@smcvb` about static members. The answer to the architecture finding only starts at line 9.
- The brief describes this text as the answer to the architecture finding. A reader coming from the CodeRabbit review meets an unrelated contract question first, which makes the comment harder to follow and mixes two decisions in one thread.
- The facts in the question are true at BASE: `fieldsOf` and `methodsOf` use `getDeclaredFields` and `getDeclaredMethods` with no static filter, and core `AnnotationBasedTagResolverTest` has no static tagged member.
- Proposed change: put the architecture paragraphs first and the `@smcvb` question last, or post the question as a separate comment.

**F-06 (nit, checks 2, 6).** The JPA paragraph's wording is loose and slightly overstated.
- Guide `:119`: "Its old and new events are then not checked for conflicts with each other." Stored events are not checked against each other; appends are checked.
- Reading both streams still works, and concurrent appends under the new identifier still conflict through the unique index. What is lost is the check between an append under one identifier and an append under the other: a writer still on the old resolver during a rollout, or after switching back.
- Proposed `:119`: "An append under one identifier is then not checked against events appended under the other."
- In `draft-comment-architecture.md:16`, "here the migration option itself does not apply" could become "here the migration option does not keep one aggregate history".

**F-07 (nit, check 3).** The body and the guide disagree on scope.
- `pr-body-edit.md:11` says "on aggregate-based storage". Guide `:117` names only `AggregateBasedJpaEventStorageEngine`, the only aggregate-based engine in the repository at BASE.
- Align them. For example, the body could say "on the aggregate-based `AggregateBasedJpaEventStorageEngine`", or the guide could say "With an aggregate-based storage engine, such as the `AggregateBasedJpaEventStorageEngine`".

**F-08 (nit, check 6).** Guide `:99`, "So does a function returning a value class that is tagged without a key.", can be read as the value class being tagged. Proposed: "So does a tagged function without a key that returns a value class."

## Overall view per check

1. **Commits.** fc42371dd2, 1fb5e0c2f7 and 6460970392 each answer their finding minimally. The new rows hold:
   - `WrappedCollections`: Kotlin resolver `labels=box_{region=eu}`, `item=box_[a, b]`; core `region=eu`, `item=a`, `item=b`. The guide's old-tag statement is confirmed.
   - `ComputedLabel`: both resolvers throw the same `TagResolutionException`.

   d986dc1b40's general claim fails for overriding members (F-01).
2. **Truth of statements.** These are verified:
   - delegation condition: `differsFromDefault` = boxing or a renamed key, which covers delegate fields and nullable value classes over primitives;
   - wrapped-collection tags;
   - JPA facts: the single tag's value is the aggregate identifier, the key is the type, sources are concatenated per criterion, the sequence restarts from the marker at -1, and `AggregateEventEntry` has a unique index on `aggregateIdentifier,aggregateSequenceNumber`;
   - short SHAs resolve, and 96d4593207 is in PUB.

   Exceptions are F-01 and F-02.
3. **Consistency with the threads.** The texts match the published threads, including the earlier "rather than add per-store exceptions" reply, which `draft-comment-architecture.md` explicitly reconciles. The body edit misses one statement (F-03) and changes one that is out of scope (F-04). The test count 41 is correct.
4. **Form.** All texts end with the required footer. Draft lines are at most 120 columns and paragraphs join cleanly. Code names are in code spans, and no links point outside the project. Every added guide line is one sentence of at most 120 columns. Ordering in the architecture comment: F-05.
5. **Upstream conventions.** Subjects carry `[#5328]` and bodies end with "Refers to #5328.", matching the earlier commits. The test rows follow the table-driven, given/when/then style.
6. **Anything else.** A maintainer would mostly raise F-01, where the message "is none of them" is wrong for a property getter, and the "it" reference (F-02).

**Verdict:** publication is blocked by F-01 (the new statement "behaves as `AnnotationBasedTagResolver`, also in what it rejects" is false and order-dependent for an overriding property of a value class payload) and should also wait on F-02 and F-03.
