---
id: "UP-0005"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/3761"]
reported: "2025-10-08"
updated: "2026-12-06"
---

# UP-0005: @TargetEntityId on a Kotlin value-class property resolves the unboxed UUID

## Symptom

A command whose `@TargetEntityId` property has a Kotlin value-class type, such as `CourseId`, resolves the entity ID as
the underlying `java.util.UUID`, not as the value class. An entity registered for the value-class ID type is then never
found: `EventSourcedEntityModule.autodetected(CourseId::class.java, ...)` fails with a `MissingRepositoryException`
that names the id type `java.util.UUID`.

Observed with Axon Framework 5.4.2, with and without the `axon-kotlin` extension on the classpath. Its
`KotlinReflectPropertyAccessStrategy`, which boxes value classes for property access, does not apply to the
resolution of `@TargetEntityId`.

The defect is already reported upstream as [AxonIQ/AxonFramework#3761][issue], open since 2025-10-08 with the label
`Priority 3: Could`. The observations above go beyond that issue and could be added to it as a comment. Writing the
comment is a publication step that needs the approval of the author (plan 02-22), so nothing is posted by this record.

[issue]: https://github.com/AxonIQ/AxonFramework/issues/3761

## Minimal reproduction

```kotlin
@JvmInline
value class CourseId(val uuid: UUID)

data class SubscribeStudent(@TargetEntityId val courseId: CourseId)

@EventSourced
class CourseSeats { /* ... */ }

EventSourcedEntityModule.autodetected(CourseId::class.java, CourseSeats::class.java)
```

Send a `SubscribeStudent` command. The command handler fails to find a repository for the id type `java.util.UUID`.
Registering the module with `UUID::class.java` as the id type works, because the JVM signatures agree: an
`@EventCriteriaBuilder` function taking a `CourseId` compiles to a function that takes a `java.util.UUID`, and the
getter of the property returns a `java.util.UUID`, while Kotlin code inside the entity still sees `CourseId`.

## Root cause

`AnnotationBasedEntityIdResolver` reads the annotated JVM member reflectively, and the resolved identifier is whatever
`ReflectionUtils.getMemberValue` returns ([`resolve` and `getIdentifiers`, lines 56-87][resolver]). For a value-class
property the member holds the underlying `UUID`, so the resolved id type is `java.util.UUID`, and the repository
lookup by the value-class type fails. It is the same unboxing as in [UP-0004](0004-tag-resolver-value-classes.md).

[resolver]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/modelling/src/main/java/org/axonframework/modelling/annotation/AnnotationBasedEntityIdResolver.java#L56-L87

## Workaround

The entities that target a student by a value-class ID are registered with the underlying `UUID` as the id type, as
described in the reproduction. The criteria builder of the entity takes the value class, which the JVM erases to the
same `UUID`, so Kotlin code inside the entity still sees the value class. Every registration carries an `UPSTREAM`
marker with this record's number.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt`:
  `@EventSourced(idType = UUID::class)` on the decision model of the register-student slice, marked above the annotation.
- `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt`:
  the plain-Java registration of the same entity with `EventSourcedEntityModule.autodetected(UUID::class.java, ...)`.

## Removal criteria

A released Axon Framework version that closes issue 3761 so that `@TargetEntityId` on a value-class property resolves
the value class, and `EventSourcedEntityModule.autodetected(CourseId::class.java, ...)` finds the repository. The same
release lets every slice register its entity with the value-class ID type, which removes the markers above.

## How to verify removal

In a scratch test on the new release, register a minimal entity with `EventSourcedEntityModule.autodetected` and the
value-class id type, send a command with an annotated value-class property and expect it to be handled, with no
`MissingRepositoryException`. Once the workaround exists, the same test after changing the registrations to the
value-class id type is the check, followed by `mise x -- ./gradlew :command-service:integrationTest`.

## Prior reports

No search for an existing report was recorded at the time. The record reports through the existing issue
[AxonIQ/AxonFramework#3761](https://github.com/AxonIQ/AxonFramework/issues/3761), opened on 2025-10-08 by someone else,
instead of opening a new one, and says that its observations could be added to it as a comment. That comment is not
published. Where and with which queries #3761 was found, and on which day, are not recorded.
