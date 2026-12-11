Review of PUB..HEAD (HEAD = f7814d562923109a861d9cbcd6bd7bf97764698a) and the four texts for #5387

## Findings

**F-01 (major, checks 2 and 3): the guide, the KDoc and the f7814d5629 commit message say that a value class payload can be tagged only on its underlying property. A probe shows this is false.**
- Where it appears:
  - Guide at HEAD, `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc:67-68`: "A payload that is itself a value class can be tagged on its underlying property only. / Kotlin compiles its other members to static methods that take the underlying value, so tags on them are rejected."
  - KDoc, `AnnotationBasedKotlinTagResolver.kt:58-60`: "...such as a tag on a member of a payload that is itself a value class other than its underlying property..."
  - Commit message of f7814d5629: "a payload that is itself a value class can be tagged on its underlying property only".
- The statement contradicts line 65 (tags that an interface declares are supported) and line 66 (companion members that the JVM places in the class are supported).
- Probe: a copy of HEAD with an extra test, resolving with both resolvers.
  - `@JvmInline value class CompanionVc(val raw: String) { companion object { @EventTag(key="version") const val VERSION="v1"; @JvmStatic @get:EventTag(key="static") val staticOne="s" } }`. Both resolvers return `[version=v1, static=s]`.
  - `interface Labelled { @get:EventTag(key="label") val label: String }` with `value class InterfaceVc(val raw: String) : Labelled { override val label get() = "l-$raw" }`. Both return `[label=l-x]`, read through the instance bridge `getLabel()`.
  - `value class FunVc(val raw: String) { @EventTag(key="f") fun f() = ... }`. Both throw `TagResolutionException` on `static f-impl(String)`, which is correct.
- Only the members that the value class itself declares are rejected (its properties and functions other than the underlying property).
- Proposed guide wording, replacing lines 67-68:
  - "Of a payload that is itself a value class, the properties and functions it declares, other than its underlying property, cannot be tagged."
  - "Kotlin compiles them to static methods that take the underlying value, so tags on them are rejected."
- Proposed KDoc wording: "...also in what it rejects, such as a tag on a property or function that a value class payload declares, other than its underlying property, which Kotlin compiles to a static method that takes the underlying value."
- The commit message needs the same narrowing before the push; this is a reword of an unpushed commit, not a force-push. None of the four texts repeats the claim.

**F-02 (minor, check 3): `pr-body-edit.md:11` still lists key changes only "for a mangled getter or function".**
- After 5cf506f236, the guide says a value class that wraps a `Map` changes its keys too: `region=eu` becomes `labels=box_{region=eu}`. It also says a value class that wraps an `Iterable` changes from one tag per item to one tag.
- The statement is now incomplete against the guide that the new commits produce.
- Proposed wording: "stored events keep their old tag values (and keys, for a mangled getter or function or a value class wrapping a `Map`)".
- Also a grammar nit in the same line, "do not help a creation command handled without loading, nor on aggregate-based storage". Proposed: "...do not help a creation command handled without loading, nor help on aggregate-based storage, where the tag value is the aggregate identifier."

**F-03 (minor, checks 3 and 4): `draft-comment-architecture.md:1` says "On the architecture finding of the last review:".**
- The commits are pushed before the comment is posted, so CodeRabbit will probably review the new head first, and "the last review" will then point to the wrong review.
- Proposed wording: "On the architecture finding of the CodeRabbit review of 4555efa250:".

**F-04 (nit, check 2): guide lines 71-72 and the matching sentence of `draft-reply-4881477583.md` say that a payload with an invalid tagged function is always handed over.**
- A payload that also has an unsupported tagged member is not handed over. The KDoc (lines 76-79) qualifies this correctly with "A supported payload type".
- Probe: `enum class EnumWithInvalid { @EventTag ENTRY; @EventTag fun withParam(x: String) = x }`.
  - Kotlin resolver throws `KotlinTagResolutionException` ("...tagged member ENTRY ... is none of them"), because fields are inspected before methods.
  - Core throws `TagResolutionException` for `withParam`.
- Proposed guide line 71: "Otherwise, a payload whose tagged members all get the same tags as with `AnnotationBasedTagResolver` is handed to it as a whole." Optional in the reply.

**F-05 (nit, check 2): guide line 63 says "apart from the rejection below", but line 70 contains a second difference.**
- Read failures of the payloads this resolver resolves itself are thrown as `KotlinTagResolutionException`, not `TagResolutionException`.
- Proposed wording: "...also in what it rejects, apart from the rejection and the exception type described below."

**F-06 (nit, check 5): the aggregate-based sentences of the guide (lines 105-107) sit before the two options they refer to.**
- They come between "Criteria that select the events stored before the switch need the old key with the old value." and the option list, so "the first option" refers forward.
- Consider moving them after the list, after line 118, and ending with "...so with this engine, register the resolver before the first event is stored." The content is correct.

**F-07 (nit, check 1): the new `WrappedCollections` row pins only the new tags.**
- `resolved.defaultTags` is only asserted as not equal. The migration note's claim about the old tags is not pinned: `region=eu`, `item=a`, `item=b`.
- The commit message and the reply say only that the row pins the new tags, so neither is wrong. Optional.

## Overall view per check

1. **Commits.** Each commit answers its finding minimally. The 41 tests pass in a copy of HEAD (surefire: tests=41, failures=0, errors=0), which matches the body's count. The `ComputedLabel` row correctly shows that both resolvers fail alike: the delegated `TagResolutionException` with the same message. The `WrappedCollections` row checks the new tags, as stated.
2. **Truth of statements.** All statements are true except F-01, plus the nits F-04 and F-05.
   - The delegation rule matches `taggedMembersOf` (lines 104-127).
   - The aggregate-based statements match BASE:
     - `resolveAggregateIdentifier` takes the single tag's value.
     - `AggregateSequencer.incrementAndGetSequenceOf` sequences per identifier.
     - `MessageStream::concatWith` joins the per-criterion sources.
     - The unique `@Index(columnList = "aggregateIdentifier,aggregateSequenceNumber")` is on `AggregateEventEntry`.
   - `AggregateBasedJpaEventStorageEngine` is the only aggregate-based engine at BASE.
   - The wrapped-Map and wrapped-Iterable behaviour matches both resolvers' code.
3. **Consistency.**
   - The replies match the two inline comments and the review body.
   - The architecture comment follows the format of the earlier "On the two architecture findings" comment and explains the difference from 96d4593207 well.
   - The body edit changes exactly three lines (8, 11 and 19), all justified, but misses the wrapped-Map key change (F-02).
4. **Form.** All four texts end with the disclosure line as their own paragraph. No line is over 120 columns. Code names are in code spans and there are no external links. The 10-character SHAs resolve to the new commits. Every added guide line is one sentence of at most 120 columns.
5. **Conventions.** `[#5328]` subjects, "Refers to #5328.", given/when/then test style with `argumentSet` rows, and KDoc style all match the PR.
6. **Anything else.** A maintainer may note that "behaves as `AnnotationBasedTagResolver`, also in what it rejects" is a lasting promise about a class that repeats core logic, and #5392 is pending. The author's comment 7605449155 already discloses this, so no change is needed.

**Verdict:** F-01 blocks publication, because the guide, the KDoc and a commit message state a false restriction that the probe disproves. Fix it, and preferably F-02 and F-03, before pushing and posting.

The probe copy under `<scratchpad>/fresh-axc-1/` has been deleted. Nothing in the clone or its worktrees was modified.
