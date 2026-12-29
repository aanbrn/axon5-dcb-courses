---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decisions of Phase 2, first recorded in ADR-0007)"]
---

# ADR-0056: Event tags and entities in Kotlin rely on workarounds until Axon Framework supports them

## Context and Problem Statement

An entity ID of this project is a Kotlin value class over a `UUID`, and its `toString()` is its TypeID, for example
`course_01jdq8x6v2f3k9m4r7t5w0y1zb` ([ADR-0007](0007-kotlin-ids-tags-and-serialization.md)). Axon Framework reads such
an ID from a property in two places. In an event it turns a property with `@EventTag` into a tag, by which a decision
later finds the event. In a command it takes the ID from the property with `@TargetEntityId` to find the entity of the
command, its decision model.

In both places Axon reads the property through Java reflection. Kotlin compiles a property of an ID type to a field and
a getter of the plain type `UUID`, so Axon gets the `UUID` and not the value class. Spike 002 found what follows: the
tag holds the raw UUID and not the TypeID, and an entity that is registered with the value class as its ID type is not
found. A command whose decision needs a key of several values has no `@TargetEntityId`. A resolver of the project builds
that key in Kotlin and needs no workaround. The spike also found that Axon ignores the `?` of a nullable entity
parameter unless its Kotlin extension is on the classpath.

How do events get tagged with the TypeID, and how do entities load by it?

## Considered Options

- `KotlinTagResolver`, a tag resolver of the project's own that boxes the value class (chosen), versus Axon's default
  `AnnotationBasedTagResolver`.
- For an entity that a command names with `@TargetEntityId`: `UUID` as the ID type of its registration (chosen) versus
  the value class, or a custom `EntityIdResolverDefinition`, which spike 002 names and did not try.
- The Axon Kotlin extension, `axon-kotlin`, on the classpath (chosen) versus Axon without it.

## Decision Outcome

Chosen options: the first of each line above. Without them, a criterion built from an ID misses the events whose tag
holds the raw UUID, a command whose `@TargetEntityId` is a value class does not find the entity that is registered with
that class as its ID type, and a nullable entity parameter fails when no entity exists yet.

- **`KotlinTagResolver`.** Axon's default `AnnotationBasedTagResolver` reads the annotated JVM field or getter and calls
  `toString()` on it. For a value class over `UUID` that is the unboxed raw UUID, so events are tagged
  `course=01a20333-…` while every criterion built from a `CourseId` asks for `course=course_01…`. The two never match
  and the criteria select nothing: no error, only invariants that silently stop being enforced. `KotlinTagResolver`
  reads the property through `kotlin-reflect`, so the value class is boxed and the tag is the canonical TypeID. It is
  registered as the `TagResolver` component and tracked as UP-0004. It resolves the tags of the payload only; the tag of
  the idempotency key comes from a decorator that ADR-0021 describes. How it tags a collection and a null value stands
  in the section Workaround of UP-0004.
- **Entities register with `UUID`.** `@TargetEntityId` on a value-class property resolves the unboxed type, so an entity
  module registered with `CourseId::class.java` fails with `MissingRepositoryException … with id type [java.util.UUID]`.
  Registering the entity with `UUID::class.java` works, because the JVM signatures of the criteria builder and the
  getter agree while Kotlin code still sees `CourseId`. This is tracked as UP-0005 and applies from Phase 3, with the
  first entity.
- **`axon-kotlin`.** A nullable `@InjectEntity` parameter is treated as non-null without the Axon Kotlin extension, so
  the command service adds it with the first entity in Phase 3.

### Consequences

- Good, because tag values and criteria are produced from the same `toString()`, and a test guards the one failure that
  would be silent.
- Bad, because the Axon wiring leans on three defects worked around until upstream changes: UP-0004 (tags), UP-0005
  (entity ID type) and the nullable `@InjectEntity` behaviour.

### Confirmation

- `KotlinTagResolverTest` asserts that the tag value equals `id.toString()` and that Axon's own resolver tags the raw
  UUID, the guard for the silent mismatch. It also pins the tags of a collection and of a null value.

## More Information

- This decision was first recorded in ADR-0007, on 2026-11-23. Quick task 261229-smw moved it here on 2026-12-29,
  because it changes when Axon Framework fixes the defects, and the IDs and their JSON do not (ADR-0029, rule 1). This
  record supersedes that part of ADR-0007. No decision changed. ADR-0007 listed no options for this part, so those above
  come from spike 002.
- Spike: `.planning/spikes/002-kotlin-tags-jackson-typeid/README.md`, points 3, 7 and 8 of its Investigation Trail.
- Upstream records: [UP-0004](../upstream/0004-tag-resolver-value-classes.md) (reported as AxonIQ/AxonFramework#5328)
  and [UP-0005](../upstream/0005-target-entity-id-value-classes.md) (covered by AxonIQ/AxonFramework#3761).
- Revisit the tag and entity workarounds when UP-0004 and UP-0005 are fixed upstream. When both workarounds are gone,
  this record becomes `deprecated`. If `axon-kotlin` is still needed then, its bullet moves to another record first.
- The update of 2026-12-26 (audit item T-89 of ADR-0029) changed no decision and no tag. It was made in ADR-0007.
  `KotlinTagResolver` also added the tag of the idempotency key. That part moved to a class of its own (ADR-0021), so
  the workaround of UP-0004 can be removed without touching the idempotency check.
