# Review of three texts for AxonIQ/AxonFramework#5387 and #5392

You review three texts that are about to be published on GitHub, before the author approves them. Your working
directory is a worktree of the upstream clone of AxonIQ/AxonFramework with the branch
`enhancement/5328/kotlin-tag-resolver` of pull request #5387 ("Kotlin tag resolver for value class properties",
resolving issue #5328) checked out at its local head.

- `BASE` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the merge base of #5387 with upstream `main`.
- `PUB` = `96d45932073b1af27d1d5b7207a0b668d72dbc24`, the published head of #5387.
- `HEAD` = `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`, the local head of #5387: seven local commits `PUB..HEAD`, not yet
  pushed. The body edit below describes `HEAD`.
- `H5392` = `a4367c291d3230d981533c5a9b4c45c73e09ebce`, the head of the open core pull request #5392, which changes how
  `AnnotationBasedTagResolver` reads tagged members. It descends from `BASE` and is reachable in this clone.
- The Kotlin resolver: `extensions/kotlin/kotlin/src/main/kotlin/eventsourcing/AnnotationBasedKotlinTagResolver.kt` at
  `HEAD` (in the working tree).
- Core's resolver: `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java`,
  at `BASE` (`git show BASE:<path>`, unchanged in `HEAD`) and at `H5392` (`git show H5392:<path>`).
- `common/src/main/java/org/axonframework/common/ReflectionUtils.java` is the same at `BASE`, `HEAD` and `H5392`.
- Other useful commands: `git log PUB..HEAD`, `git diff PUB HEAD`, `git diff BASE H5392`, and the tests of the Kotlin
  resolver under `extensions/kotlin/kotlin/src/test/kotlin/`.

The texts:

1. A comment on #5392 (the core pull request), addressed to the maintainer who triaged both pull requests.
2. A comment on #5387, addressed to the same maintainer: how the Kotlin resolver would differ from core after #5392, and
   a question on a `protected` hook in core.
3. The edited body of #5387: the live body with only the sentences that the local commits made untrue or incomplete
   changed; the CodeRabbit summary at its end is generated and stays as it is.

The comments are hand-wrapped; every paragraph and list item is joined into one line when they are posted.

## What to check

1. Every factual statement of the three texts is true: the comments against the Kotlin resolver at `HEAD` and core at
   `H5392` (for "after #5392") or `BASE` (for "on `main` today"); the body against `HEAD`. In particular, each of the
   points in which the comment on #5387 says the Kotlin resolver would differ from core after #5392 holds, under the
   conditions it states and with the outcome it states, and no other difference of observable behaviour between the
   Kotlin resolver at `HEAD` and core at `H5392` is missing from that list, for the payload types that the Kotlin
   resolver resolves itself.
2. The hook question: `readValue(Member, Object)` and `defaultKeyOf(Member)` map onto what `AnnotationBasedTagResolver`
   at `H5392` does, so that the Kotlin resolver could override only those two and reuse the rest.
3. The two comments agree with each other and with the body, and the order they propose (decide #5392 first, adapt
   #5387 afterwards) is stated without overclaiming (for example, #5387 does not need #5392 to work).
4. Form: each comment starts with the mention of the maintainer, is self-contained (no links to other repositories or
   local documents), keeps code names in code spans, reads correctly once its lines are joined, and ends with the
   disclosure line as its own paragraph. Wording a maintainer would find unclear, ambiguous or longer than needed.
5. Anything else a maintainer would comment on.

## Text 1: comment on #5392

````markdown
@smcvb, a note on the order of this pull request and #5387.

#5387 adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension. It builds on core's tagging: it hands a
payload type without a value class member to `AnnotationBasedTagResolver` as a whole, and for the other payload types it
repeats the member handling of `AnnotationBasedTagResolver`. So it should follow the semantics that this pull request
introduces.

I suggest deciding this pull request first. Once it is decided, I will adapt #5387 to the outcome, as described in a
comment there.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Text 2: comment on #5387

````markdown
@smcvb, #5392 changes how `AnnotationBasedTagResolver` reads tagged members, which affects this pull request.

A payload type without a value class member is resolved by `AnnotationBasedTagResolver` as a whole, so it follows #5392
unchanged. For the other payload types, this resolver repeats the member handling of `AnnotationBasedTagResolver` as it
is on `main` today. After #5392, it would differ from core for those payload types in four points:

- It creates the tags of an `Iterable` value once per key. A single-pass `Iterable` tagged with two keys then yields
  tags for the first key only, or fails to resolve, where core traverses it once for all keys.
- It invokes a method tagged both in a supertype and in its override once per declaration, where core invokes it once.
- It reads each tagged declaration itself, with no fallback to a declaration that needs no `setAccessible`. In a module
  that neither exports nor opens the payload's package to Axon, a method tagged both in a public interface of an
  exported package and in the implementing class then fails to resolve, where core reads it through the interface
  method.
- It reads the field of a record component and its tagged explicit accessor separately, where core reads the accessor
  once for both. This concerns a Java record that inherits a tagged value class member from a Kotlin interface.

I will adapt this pull request once #5392 is decided. One question for that: would you prefer the alternative that the
description offers, a `protected` hook of two methods in `AnnotationBasedTagResolver`, `readValue(Member, Object)` and
`defaultKeyOf(Member)`? This resolver would then override only how a tagged member's value is read and what its default
key is, and reuse the discovery, grouping and expansion of `AnnotationBasedTagResolver` instead of repeating them, so
the two could not drift apart.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Text 3: edited body of #5387

````markdown
Resolves #5328

Kotlin applications often tag events with value class identifiers, such as `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` of `course-<uuid>`. `AnnotationBasedTagResolver` reads the JVM member, which holds the underlying `UUID`, so the event is tagged `course=<uuid>`, and criteria built from the identifier, `Tag.of("course", courseId.toString())`, silently select nothing.

As suggested in #5328, this pull request adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension and changes nothing in core:

- A value class property, or a function that returns a value class, is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name, and such a function is keyed as if its name were not mangled.
- Every other supported member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map` values, which are traversed through the same `spliterator()` and `stream()` calls. A payload type without a value class member is resolved by core as a whole.
- It supports tags on the properties and functions that a payload class and its supertypes declare, and on the members of their companion objects that the JVM places in the class: `@JvmField` and `const val` properties, the backing fields of other properties, and `@JvmStatic` functions and getters. Any other tagged member of a Kotlin class, such as an enum entry, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself. `TagResolutionException` cannot be used, because its constructors are private.
- Tagged members are found as core finds them, bridge methods aside, mapped to Kotlin properties and functions through kotlin-reflect, and cached per payload type. Per event, they are read through `ReflectionUtils.getMemberValue`, as in core, and a value is boxed through the `box-impl` method of its value class.
- It is never registered automatically, because tags are stored with the events. The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter or function), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.

This replaces the draft #5374, which changed `AnnotationBasedTagResolver` itself.

**Alternatives in core.** A small `protected` hook in `AnnotationBasedTagResolver`, asking how the value of a tagged member is read and what its default key is, would let the Kotlin resolver override only that hook instead of repeating the discovery of tagged members, the key defaults and the expansion, so the two resolvers could not drift apart. Independently, a non-private constructor of `TagResolutionException` would let the Kotlin resolver throw it, making `KotlinTagResolutionException` unnecessary. I kept this pull request to the Kotlin module, as suggested in #5328, and can switch to either if you prefer.

Verification:

- `AnnotationBasedKotlinTagResolverTest` (39 tests in four nested groups, mostly table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class members, the value class cases, the rejected member, the failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
- The Kotlin module gets the `axon-messaging` test jar, in test scope, for `EventTestUtils` and `UnitOfWorkTestUtils`.
- `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on JDK 21, and the new test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._


<!-- This is an auto-generated comment: release notes by coderabbit.ai -->
<!-- coderabbit-ai-generated:v1 -->

## Summary by CodeRabbit

* **New Features**
  * Added Kotlin event-tag resolution for value-class properties, using the value class’s string representation and Kotlin property names.
  * Added examples showing how to register the resolver, select events by value-class tags, and match old and new tag formats during migration.
* **Documentation**
  * Explained supported Kotlin members, resolver registration, and how changing resolvers affects tags on newly stored events and event criteria. Also clarified how Kotlin value-class tags differ from default tag resolution.
<!-- end of auto-generated comment: release notes by coderabbit.ai -->


````

## Notes for this run

Your sandbox has no network and cannot write, so the texts are inlined above and no build can run; reason from the code
and mark a finding that only a build would decide as unverified.

Verify every claim against the code and cite path:line.

Rate each finding HIGH (major), MEDIUM (minor) or LOW (nit).

Write the review in English: it is stored as a file of a repository.

Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets.

## Output

A list of findings, each with an ID (C-01, C-02, ...), its rating, the text and line it concerns, the evidence
(path:line, quoted code) and a proposed wording; then one paragraph per check above; then a one-line verdict on whether
the texts can be published.
