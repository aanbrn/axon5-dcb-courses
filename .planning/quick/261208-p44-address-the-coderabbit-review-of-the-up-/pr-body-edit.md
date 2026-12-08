Resolves #5328

Kotlin applications often tag events with value class identifiers, such as `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` of `course-<uuid>`. `AnnotationBasedTagResolver` reads the JVM member, which holds the underlying `UUID`, so the event is tagged `course=<uuid>`, and criteria built from the identifier, `Tag.of("course", courseId.toString())`, silently select nothing.

As suggested in #5328, this pull request adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension and changes nothing in core:

- A value class property is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name.
- Every other supported member is tagged as by `AnnotationBasedTagResolver`, tagged functions and `@delegate:` tags included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map` values. A payload type without a value class property is resolved by core as a whole.
- It supports tags on the properties and functions that a payload class and its supertypes declare. Any other tagged member of a Kotlin class, such as a property of a companion object, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself. `TagResolutionException` cannot be used, because its constructors are private.
- Tagged members are found as core finds them, bridge methods aside, and mapped to Kotlin properties through kotlin-reflect once per payload type. Per event, they are read through Java reflection, and a value is boxed through the `box-impl` method of its value class.
- It is never registered automatically, because tags are stored with the events. The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, which do not cover the conflict check of a creation command handled without loading.

This replaces the draft #5374, which changed `AnnotationBasedTagResolver` itself.

**Alternatives in core.** A small `protected` hook in `AnnotationBasedTagResolver`, asking how the value of a tagged member is read and what its default key is, would let the Kotlin resolver override only that hook instead of repeating the discovery of tagged members, the key defaults and the expansion, so the two resolvers could not drift apart. Independently, a non-private constructor of `TagResolutionException` would let the Kotlin resolver throw it, making `KotlinTagResolutionException` unnecessary. I kept this pull request to the Kotlin module, as suggested in #5328, and can switch to either if you prefer.

Verification:

- `AnnotationBasedKotlinTagResolverTest` (36 tests, mostly table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class properties, the value class cases, the rejected member, the failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
- The Kotlin module gets the `axon-messaging` test jar, in test scope, for `EventTestUtils` and `UnitOfWorkTestUtils`.
- `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on JDK 21, and the new test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._


<!-- This is an auto-generated comment: release notes by coderabbit.ai -->

<!-- coderabbit-ai-generated:v1 -->

## Summary by CodeRabbit

* **New Features**
  * Added Kotlin event-tag resolution for value-class properties, using their own string representation and Kotlin property names.
  * Added examples for configuring the resolver, selecting events by value-class tags, and matching old and new tag formats during migration.
* **Documentation**
  * Clarified how Kotlin value-class tags differ from default tag resolution, how to configure the resolver, and how resolver changes affect stored events and event criteria.

<!-- end of auto-generated comment: release notes by coderabbit.ai -->
