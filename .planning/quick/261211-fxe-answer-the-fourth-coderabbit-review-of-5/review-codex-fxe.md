# Codex review (261211-fxe)

Model `gpt-6.2-sol`, reasoning effort `high`, read-only sandbox, on head `dbaee55391`; verbatim, path-scrubbed.

## Findings

**F-01 · HIGH · Checks 1 and 2 — The old key rule is ambiguous, and the tag count is wrong.** The guide at HEAD says “once per entry or item … under the member's own key.” The commit message repeats “the member's own key,” and `draft-reply-4883082462.md:2–4` uses that wording even for a `Map` with an explicit key. At BASE, `annotationKey.isBlank() ? memberName : annotationKey` selects the `Iterable` key, and the explicit-key `Map` branch passes `annotationKey` directly to `new Tag(...)`. The branches filter nulls and collect a set. For example, an unboxed list containing `"a", null, "a"` produces one old tag. The keyless `Map` branch derives keys from entries, so “never the JVM name” should describe how the key is chosen. An entry key can itself contain that name. [Guide at HEAD, `eventsourcing.adoc:105`](<W>/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc:105) · [BASE, `AnnotationBasedTagResolver.java:163`](<W>/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java:163)

Replace guide lines 105–106 with:

```asciidoc
The default resolver used non-null `Iterable` items as tag values.
It keyed them by the non-blank annotation key or by the name derived from the JVM member.
For a `Map` with a non-blank annotation key, it used that key with the non-null entry values.
With a blank annotation key, it used `Map` entry keys and values, skipping entries with a null key or value.
```

Replace the commit body before the issue reference and trailer with:

```text
The migration note described how the default resolver expanded wrapped
collections but omitted the keys needed to match stored tags.

Record how it chose keys for wrapped Iterables and Maps, including
the use of entry keys for Maps tagged without a key on a getter.

Refers to #5328.
```

Replace the first reply with the following, substituting the revised commit’s short SHA. The `labels` example is supported by the fixture and its expected `Tag.of("labels", "box_{region=eu}")`. [HEAD, `AnnotationBasedKotlinTagResolverTest.kt:370`](<W>/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt:370) · [HEAD, `AnnotationBasedKotlinTagResolverTest.kt:438`](<W>/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt:438)

```markdown
Thanks for flagging the missing keys. `<short SHA>` clarifies that the default resolver keyed wrapped `Iterable` items
by the non-blank annotation key or the JVM-derived member name. For a wrapped `Map`, it used the non-blank annotation
key when present and the entry keys otherwise. A field `labels` tagged without a key and wrapping `{"region": "eu"}`
used to yield `region=eu`. The Kotlin resolver tags the wrapper's `toString()` under `labels`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

**F-02 · HIGH · Check 2 — The new tag count is per resolved key.** Guide line 107 says the member “gets one tag.” At HEAD, `keys.flatMapTo(HashSet())` applies `tagsForValue` for every annotation key, and the scalar branch builds a tag with `annotationKeyOrMemberName(...)`. The same boxed wrapper tagged with explicit keys `first` and `second` therefore yields two tags. [Guide at HEAD, `eventsourcing.adoc:107`](<W>/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc:107) · [HEAD, `AnnotationBasedKotlinTagResolver.kt:156`](<W>/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt:156) · [HEAD, `AnnotationBasedKotlinTagResolver.kt:283`](<W>/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt:283)

Replace line 107 with:

```asciidoc
After boxing the collection, the Kotlin resolver uses the value class's `toString()` as the tag value.
It uses the non-blank annotation key or its default member key for each tag.
```

**F-03 · HIGH · Checks 2 and 3 — The second reply overstates the mangled-name rule.** `draft-reply-4881477590.md:1–2` says a getter or function that “holds one value” previously used “the mangled JVM name.” The HEAD test includes “a getter of a local class, whose name the compiler does not mangle,” and expects `localCourse`. HEAD retains the default name when the JVM method name lacks `-`. Even for a mangled getter, BASE strips `get` and lowercases the initial, so `courseId-<hash>` is *derived from* `getCourseId-<hash>`. Guide lines 100–103 should scope the change to cases where both resolvers derive a key from the member. A default resolver reading a JVM `Map` uses its entries, regardless of the declaration’s type or name. [HEAD, `AnnotationBasedKotlinTagResolverTest.kt:408`](<W>/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/AnnotationBasedKotlinTagResolverTest.kt:408) · [HEAD, `AnnotationBasedKotlinTagResolver.kt:189`](<W>/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt:189) · [BASE, `AnnotationBasedTagResolver.java:180`](<W>/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java:180) · [BASE, `AnnotationBasedTagResolver.java:218`](<W>/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java:218)

Replace guide lines 100–103 with:

```asciidoc
When both resolvers derive a key from a mangled getter or function, the Kotlin resolver uses the Kotlin declaration.
For example, the key derived from `getCourseId-<hash>` changes from `courseId-<hash>` to `courseId`.
When both resolvers expand the same `Map` entries with a blank annotation key, the entry keys stay the same.
```

Replace the second reply with:

```markdown
Thanks for pointing out the getter case. `<short SHA>` clarifies that the default resolver used the entry keys when a
getter returned the wrapped `Map` on the JVM and the annotation key was blank. A `region` entry with value `EU` yielded
`region=EU`. The mangled-name rule applies when both resolvers derive the key from a mangled getter or function.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

**F-04 · HIGH · Check 3 — The surrounding migration note overstates when criteria stop matching.** HEAD line 99 says criteria built from the value class “do not match the events stored before the switch.” A value class wrapping a `String` can return that same string from `toString()`. With an explicit annotation key, BASE builds `Tag(key, value.toString())` from the string and HEAD builds the same pair from the boxed value. A criterion for that pair still matches. This is adjacent to the commit’s changes and matters because the note tells readers which criteria to migrate. [Guide at HEAD, `eventsourcing.adoc:99`](<W>/docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc:99) · [BASE, `AnnotationBasedTagResolver.java:187`](<W>/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java:187) · [HEAD, `AnnotationBasedKotlinTagResolver.kt:283`](<W>/extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt:283)

Replace line 99 with:

```asciidoc
After switching, scalar tags use the value class's `toString()`, including for `UInt` and `Duration`.
Criteria using a changed key or value can miss events stored before the switch.
```

## Check summary

**1. Scope and response.** `PUB..HEAD` is one documentation-only commit. It adds the missing entry-key rule for wrapped maps, including getters. F-01 prevents the wording from fully resolving the old-key question. Coverage of the live review is unverified.

**2. Technical accuracy.** Source inspection confirms the `region=eu` to `labels=box_{region=eu}` example and the entry-key rule for a getter whose JVM return value is the wrapped map. The findings follow from the cited branches and fixtures. No probe or build ran.

**3. Context and PR body.** The guide needs the qualifications in F-03 and F-04. The commit preserves resolver behavior, so behavioral claims that were accurate at PUB still hold at HEAD. The live PR body, issue, and threads remain unverified. Read-only `gh` could not reach `api.github.com`, and the escalation request was rejected.

**4. Publication format.** Both inlined drafts peak at 118 columns, join cleanly by paragraph, and end with the exact disclosure in its own paragraph. Their code names are in code spans, and their references stay within the project. The three added guide lines are single sentences of 97, 108, and 61 columns. The current short SHA resolves locally. Use the revised SHA in both replies after amending the commit.

**5. Upstream conventions.** The `[#5328]` subject prefix and `Refers to #5328.` reference conform. The added guide lines use ASCII and pass `git diff --check`. Vale is unverified. [HEAD, `CLAUDE.md:45`](<W>/CLAUDE.md:45) · [HEAD, `docs/CLAUDE.md:298`](<W>/docs/CLAUDE.md:298)

**6. Other maintainer concerns.** The verified findings can be addressed in the guide, commit message, and replies. The commit introduces no runtime changes.

**Verdict — Hold publication until the verified wording errors are fixed and the revised replies are checked against the live threads and PR body.**