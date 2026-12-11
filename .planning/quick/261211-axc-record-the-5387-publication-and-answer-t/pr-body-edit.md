Resolves #5328

Kotlin applications often tag events with value class identifiers, such as `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` of `course-<uuid>`. `AnnotationBasedTagResolver` reads the JVM member, which holds the underlying `UUID`, so the event is tagged `course=<uuid>`, and criteria built from the identifier, `Tag.of("course", courseId.toString())`, silently select nothing.

As suggested in #5328, this pull request adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension and changes nothing in core:

- A value class property, or a function that returns a value class, is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name, and such a function is keyed as if its name were not mangled.
- Every other supported member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are members declared in Java classes, `null` values and the expansion of `Iterable` and `Map` values, which are traversed through the same `spliterator()` and `stream()` calls. A payload type of supported members, none of which needs boxing or a different default key, or with an invalid tagged function, is resolved by core as a whole. Beyond these differences and what is described below, it supports nothing that `AnnotationBasedTagResolver` does not support.
- It supports tags on the properties and functions that a payload class and its supertypes declare, and on the members of their companion objects that the JVM places in the class: `@JvmField` and `const val` properties, the backing fields of other properties, and `@JvmStatic` functions and getters. A value class payload cannot be tagged on the properties and functions it declares, other than its underlying property, because Kotlin compiles them to static methods that take the underlying value, as in core. Any other tagged member of a Kotlin class, such as an enum entry or the boxed getter that `@JvmExposeBoxed` adds to a value class property, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself. `TagResolutionException` cannot be used, because its constructors are private.
- Tagged members are found as core finds them, bridge methods aside, mapped to Kotlin properties and functions through kotlin-reflect, and cached per payload type. Per event, they are read through `ReflectionUtils.getMemberValue`, as in core, and a value is boxed through the `box-impl` method of its value class.
- It is never registered automatically, because tags are stored with the events. The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter or function, and the expanded entries or items of a value class that wraps a `Map` or an `Iterable`), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading, and with the aggregate-based `AggregateBasedJpaEventStorageEngine`, where the tag value is the aggregate identifier, the resolver has to be registered before the first event.

This replaces the draft #5374, which changed `AnnotationBasedTagResolver` itself.

**Alternatives in core.** A small `protected` hook in `AnnotationBasedTagResolver`, asking how the value of a tagged member is read and what its default key is, would let the Kotlin resolver override only that hook instead of repeating the discovery of tagged members, the key defaults and the expansion, so the two resolvers could not drift apart. Independently, a non-private constructor of `TagResolutionException` would let the Kotlin resolver throw it, making `KotlinTagResolutionException` unnecessary. I kept this pull request to the Kotlin module, as suggested in #5328, and can switch to either if you prefer.

Verification:

- `AnnotationBasedKotlinTagResolverTest` (41 tests in four nested groups, mostly table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class members, the value class cases, the rejected member, the failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
- The Kotlin module gets the `axon-messaging` test jar, in test scope, for `EventTestUtils` and `UnitOfWorkTestUtils`.
- `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on JDK 21, and the new test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._


<!-- This is an auto-generated comment: release notes by coderabbit.ai -->
<!-- coderabbit-ai-generated:v1 -->

## Summary by CodeRabbit

* **New Features**
  * Added Kotlin event-tag resolution for value-class properties, using the value class’s string representation and Kotlin property names.
  * Added examples for registering the resolver, selecting events by value-class tags, and matching old and new tag formats during migration.
* **Documentation**
  * Documented supported Kotlin members, resolver registration, and how changing resolvers affects tags on new events and event criteria. Clarified how value-class tags differ from default tag resolution.
<!-- end of auto-generated comment: release notes by coderabbit.ai -->



