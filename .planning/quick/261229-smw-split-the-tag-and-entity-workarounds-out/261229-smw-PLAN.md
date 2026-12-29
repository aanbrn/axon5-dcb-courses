---
phase: quick-261229-smw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md
  - docs/adr/0021-idempotency-keys-inside-the-decision.md
  - docs/event-model/register-student.md
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/CONCERNS.md
  - .claude/CLAUDE.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md
files_deleted:
  - .planning/todos/pending/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The three workarounds for tags and entities in Kotlin have one owner, ADR-0056, which names UP-0004 and UP-0005 and says that it becomes deprecated when both workarounds are gone"
    - "ADR-0007 holds the ID codec, the ID classes, the tag keys and the Jackson serialization, and its title names no workaround"
    - "Every sentence of the old ADR-0007 stands word for word in one of the two records, except the four that the plan lists with their new wording"
    - "Every live citation of ADR-0007 names the record that holds what it cites, and every citation of a part that stays is unchanged"
    - "The codebase map, the generated sections of .claude/CLAUDE.md and the spike reference say what KotlinTagResolver does today and name the check of the tag text"
    - "The todo of 2026-12-20 on this split lies in .planning/todos/completed with its outcome, and unit F4 of the work plan is marked done"
  artifacts:
    - path: "docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
      provides: "The decision on the three workarounds, with its options, reasons, consequences, confirmation, upstream records and revisit trigger"
      contains: "# ADR-0056: Event tags and entities in Kotlin rely on workarounds until Axon Framework supports them"
    - path: "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
      provides: "The decisions on the IDs, their tag keys and their JSON"
      contains: "# ADR-0007: Entity IDs are TypeID value classes, serialized by one shared Jackson module"
    - path: ".planning/todos/completed/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md"
      provides: "The closed todo"
      contains: "status: completed"
    - path: ".planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-SUMMARY.md"
      provides: "The lasting map from each passage of the old ADR-0007 to its new place, with the sentences that got new wording"
      contains: "Old passage to new place"
  key_links:
    - from: "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
      to: "docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
      via: "the context and the note of 2026-12-29"
      pattern: "0056-axon-workarounds-for-tags-and-entities-in-kotlin\\.md"
    - from: "docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "the bullet Upstream records, which also links UP-0005"
      pattern: "upstream/0004-tag-resolver-value-classes\\.md"
    - from: "docs/adr/0021-idempotency-keys-inside-the-decision.md"
      to: "docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
      via: "the bullet The tag and the metadata, on the tag resolver of the service"
      pattern: "\\(ADR-0056\\)"
    - from: ".claude/CLAUDE.md"
      to: ".planning/codebase/ARCHITECTURE.md"
      via: "generate-claude-md copies the sections of the map"
      pattern: "Workaround UP-0004 \\(ADR-0056\\)"
---

<objective>
ADR-0007 decides what an entity ID is and how it is stored as JSON. It also holds three workarounds for Axon Framework,
which change for another reason: they go when Axon fixes the defects. Move them into a record of their own, ADR-0056,
name ADR-0007 for what it keeps, point every live citation at the record that holds what it cites, and close the todo of
2026-12-20.

Purpose: when UP-0004 or UP-0005 is fixed, one record changes, and the decisions on IDs and serialization stay untouched.
Output: ADR-0056, a shorter ADR-0007, the moved citations, map passages that are true today, and the closed todo. No
decision, no Kotlin source and no configuration changes.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0007-kotlin-ids-tags-and-serialization.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there. Line numbers of ADR-0007 mean
commit d0aff450, the base of this branch. PLAN in a command is the path of this file,
`.planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md`.

All three tasks were carried out from this plan in a scratch clone of `main` at 0c432e20, which holds the lanes that
merged after d0aff450. Every patch applied there, and each also applies at d0aff450. The verify commands of each task
passed on its result, and the whole lint passed on the final commit. GSD in the clone was a link to the installation of
the main checkout. At the base every patch gate and the comparison failed, as they must. The comparison also ran after
one sentence of ADR-0056 had been altered, and it named that sentence.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| The line runs between what stays true when Axon fixes the defects and what does not. ADR-0007 keeps the codec, the ID classes, the tag keys and the serialization. ADR-0056 gets `KotlinTagResolver`, the entities registered with `UUID` and `axon-kotlin` | ADR-0029, rule 1: a record has one reason to change | The tag keys are about tags too. They are no workaround: they hold with any tag resolver, so they would outlive ADR-0056 |
| `EventTagValueArchitectureTest` goes into the Confirmation of ADR-0007 | It checks that an ID writes its own text, which ADR-0007 decides, and it stays when Axon boxes value classes | It guards tags. Its KDoc already names ADR-0007 as the owner of the text and UP-0004 as the owner of the resolver |
| One new record, not one for each upstream defect | The todo asks for one record tied to UP-0004 and UP-0005, and both defects have one cause: Axon reads the unboxed `UUID` | The two fixes will ship in different releases. Each bullet can go on its own, and the record becomes `deprecated` with the last one |
| The `@EventTag` bullet of `CONVENTIONS.md` alone names `EventTagValueArchitectureTest`, and the bullet on entity IDs stays as it is, although 261227-tjl-SUMMARY.md lists it for naming no check | The check reads the value classes in the type of a tagged property, so it belongs to the rule on tags. One bullet states that rule (ADR-0029, rule 2) | A reader of the ID bullet does not learn that a check exists. Naming it there would say too much: it does not see an ID that no event tags, and it does not check that the text is the canonical TypeID |
| The bullet `axon-kotlin` moves too | It is part of the entity wiring, and the old consequence counts it as the third defect that the wiring works around | It is an official extension without an upstream record, and it may stay when the other two go. ADR-0056 therefore says that the bullet moves to another record first if the extension is still needed then |
| ADR-0056 is titled "Event tags and entities in Kotlin rely on workarounds until Axon Framework supports them" | The title says what is decided and when it ends | It names no class. A class name would cover one of the three workarounds only |
| ADR-0007 gets the title "Entity IDs are TypeID value classes, serialized by one shared Jackson module" and keeps its file name | The old title, "tagged and serialized through Kotlin-aware wiring", names the part that moves | A new title makes one link text stale, on the page of register-student. Task 1 changes it |
| ADR-0007 stays accepted, and ADR-0056 supersedes that part of it | The splits of ADR-0004 and ADR-0018 did the same, and so did ADR-0042, which also came out of ADR-0007 | None: `superseded by` would retire the decisions that stay |
| The spike reference points to the resolver in the command service instead of holding a copy | The copy is the resolver of the spike. It writes one tag for a whole collection, which is wrong today, and the code has one owner (ADR-0029, rule 2) | One added sentence would be a smaller edit. It would leave 17 lines of code that an agent must not copy |
| `EventTagsTest`, the test `no event carries two tags with the same key`, stays | It is right for every event of today, and it fails with a clear message at the first event whose sample holds two elements in a tagged collection. That change then decides what the test says | A comment now could save that author a minute. It would need the full Kotlin checks and a Qodana run for no change in behaviour |

The todo and the task description do not contradict each other. The description adds the passages that batch 261227-w68
left incomplete.

## Old passage to new place

| Lines of the old ADR-0007 | Content | New place |
|---|---|---|
| 1-7 | Front matter, title | Stay, with a new title. The date is 2026-12-29 already |
| 9-19 | Context | Stays, without the question on tags and entities, which stands in the Context of ADR-0056. A pointer leads there |
| 21-33 | Drivers and options | Stay |
| 35-56 | Codec and ID classes | Stay |
| 58-61 | Registry of the tag keys | Stays, under the heading "Tag keys" |
| 62-75 | `KotlinTagResolver`, Entities register with `UUID`, `axon-kotlin` | ADR-0056, Decision Outcome |
| 77-92 | Serialization, first consequence | Stay |
| 93-94 | Consequence on the one `toString()` | ADR-0056, Consequences |
| 95-97 | Two consequences | Stay |
| 98-99 | Consequence on the three defects | ADR-0056, Consequences |
| 101-103, 106-109 | Confirmation of the IDs, the serialization and the contracts | Stay, with `EventTagValueArchitectureTest` added |
| 104-105 | `KotlinTagResolverTest` | ADR-0056, Confirmation |
| 111-143 | Pros and cons, spike, decisions | Stay |
| 144-145 | Upstream records | ADR-0056, More Information |
| 146-147 | Revisit triggers | The first sentence stays, the second goes to ADR-0056 |
| 148-155, 159-161 | Notes of 2026-11-30, 2026-12-16 and 2026-12-29 (261229-asq) | Stay |
| 156-158 | Note of 2026-12-26 on the idempotency tag | ADR-0056, More Information |

Four sentences do not stand word for word in one of the two records:

| Old wording | New wording |
|---|---|
| The title "… tagged and serialized through Kotlin-aware wiring" | "… serialized by one shared Jackson module" |
| "Three places have to agree on that string, and spike 002 found that the Axon defaults do not agree with it:" | "Two questions follow:" in ADR-0007, whose pointer says that the Axon defaults do not agree with that string. ADR-0056 says that spike 002 found it, and why |
| The heading "Tags and entity IDs" | "Tag keys" |
| "The short `KotlinTagResolver` reads the property …" | The same sentence without "The short". The class has grown from about 25 lines in the spike to 58, and the word adds nothing to the decision |

The sentence of the spike bullet, "two defaults do not", stands word for word in ADR-0007. A new sentence behind it names
the two, because ADR-0056 has three workarounds.

ADR-0056 holds new sentences as well. Each has a source: the Context and the options come from the README of spike 002
(Research, points 3, 7 and 8 of the Investigation Trail, and Results), the limits to `@TargetEntityId` and to an entity
registered with the value class from UP-0005, the sentences on a key of several values from the three slices that have
one (`CreateCourseSlice.kt`, `SubscribeStudentSlice.kt`, `UnsubscribeStudentSlice.kt`), the sentences on collections and
null values from UP-0004 and `KotlinTagResolverTest`, the notes from the todo and this task.

## Citations that move or change

| Place | Now | Task |
|---|---|---|
| ADR-0021, bullet The tag and the metadata: the tag resolver of the service | ADR-0056 | 1 |
| `docs/event-model/register-student.md`: the link text | The new title of ADR-0007; the target stays, because the page needs the ID text | 1 |
| `.planning/codebase/CONVENTIONS.md`: the marker of UP-0005 on a decision class | ADR-0056 | 2 |
| `.planning/codebase/ARCHITECTURE.md`, row `KotlinTagResolver` | Cites ADR-0056 next to UP-0004, and says how a collection and a null value are tagged, because 261227-w6a-SUMMARY.md lists the row as incomplete | 2 |
| Spike reference, steps 3 and 6 and three bullets of What to Avoid | ADR-0056 | 2 |
| Spike reference, Requirements and step 7, and the table of its SKILL.md | Both records | 2 |

A record in which only a citation changes gets neither a date nor a note, as in the split of ADR-0004.

## Citations that stay as they are

- They need the ID text, the tag keys or the JSON, which ADR-0007 keeps: the other lines of the spike reference,
  `ARCHITECTURE.md` (row `CoursesJsonModule`), `CONVENTIONS.md` (entity IDs), `.planning/PROJECT.md`,
  `.planning/REQUIREMENTS.md`, `docs/catalogues/business-rules.md`, ADR-0022, ADR-0023, ADR-0025, ADR-0026,
  `docs/tooling.md` and the KDoc of `EventTagValueArchitectureTest`.
- Three of these were close, and each still leads to the right record. "The tags of the events" in ADR-0023 and "the tags
  of the identifiers" in ADR-0026 mean the key and the text of a tag, which ADR-0007 decides in its sections Tag keys
  and TypeID codec and ID classes. ADR-0026 names UP-0005 itself where a slice uses `UUID` as its key. "Event and tag
  serialization" in `docs/tooling.md` is the reason against a Jackson skill, so it means the JSON and the ID text. A
  reader who looks for the resolver instead finds the link to ADR-0056 in the context of ADR-0007.
- They are history: the note of 2026-12-16 in ADR-0042, the roadmap, the retrospective, the audit note, completed todos,
  phases, quick tasks and debug records.
- They are test data: `EventModelPageArchitectureTest` and `scripts/adr/test-check-coming-from-aggregates.sh`.
- The line of the todo in `.planning/STATE.md` belongs to the orchestrator.

No file in `docs/upstream/` cites ADR-0007, so UP-0004 and UP-0005 stay untouched.

## Review questions of ADR-0029

- One reason to change: ADR-0007 changes with the IDs or their JSON, ADR-0056 with Axon Framework.
- One owner: the collection and null rules of the resolver stay in UP-0004 and the KDoc. ADR-0056 names the section, and
  the row of the map says in half a sentence what the class does and names UP-0004.
- Links between records: ADR-0007 and ADR-0056 cite each other for reasons, which the rule allows for records.
- Name: each title says the decision.
- Place: both are decision records in `docs/adr/`.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on the scope and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text or the exact patch. Take it out of this plan instead of typing it:
`awk '/^````$/{p=0} p; /^````[a-z]+ NAME$/{p=1}' "$PLAN"` prints the block NAME.

### ADR-0056: docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md

````markdown adr-0056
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
````

### ADR-0007: every change

````diff adr-0007
diff --git a/docs/adr/0007-kotlin-ids-tags-and-serialization.md b/docs/adr/0007-kotlin-ids-tags-and-serialization.md
index c51bf7e8..d9f9afea 100644
--- a/docs/adr/0007-kotlin-ids-tags-and-serialization.md
+++ b/docs/adr/0007-kotlin-ids-tags-and-serialization.md
@@ -4,20 +4,22 @@ date: "2026-12-29"
 decision-makers: ["repository author"]
 ---
 
-# ADR-0007: Entity IDs are TypeID value classes, tagged and serialized through Kotlin-aware wiring
+# ADR-0007: Entity IDs are TypeID value classes, serialized by one shared Jackson module
 
 ## Context and Problem Statement
 
 Entity IDs must be the same string in DCB tags, events, the API and the UI (IDEM-04): a TypeID, that is a type prefix plus
 a UUIDv7 in Crockford base32, for example `course_01jdq8x6v2f3k9m4r7t5w0y1zb`. In Kotlin an ID is a value class that
-validates its prefix and format. Three places have to agree on that string, and spike 002 found that the Axon defaults do
-not agree with it:
+validates its prefix and format. Two questions follow:
 
 - Which TypeID implementation do the JVM and the TypeScript frontend use? Decision D-07 asked for a mature library and
   allowed an own codec as the fallback.
-- How do events get tagged with the TypeID, and how do entities load by it?
 - How do events, commands and sealed command results cross the wire and come back as the same types?
 
+How Axon tags events with the TypeID and loads entities by it is the question of
+[ADR-0056](0056-axon-workarounds-for-tags-and-entities-in-kotlin.md), because the Axon defaults do not agree with that
+string.
+
 ## Decision Drivers
 
 - The canonical TypeID string is the only representation, and a wrong tag silently disables a DCB invariant.
@@ -55,24 +57,10 @@ Chosen options: the first of each pair above, for the reasons below.
   former wording, "generators come from vetted libraries (maturity verified in Phase 1)", was corrected to state that the
   Kotlin codec is the project's own and that TypeScript uses `typeid-js`.
 
-### Tags and entity IDs
+### Tag keys
 
 - **Registry.** `object Tags` in the kernel holds the tag keys as `const val`, because annotations need compile-time
   constants. A tag key equals its TypeID prefix, so `course=course_01…` names the entity the same way its ID does (D-10).
-- **`KotlinTagResolver`.** Axon's default `AnnotationBasedTagResolver` reads the annotated JVM field or getter and calls
-  `toString()` on it. For a value class over `UUID` that is the unboxed raw UUID, so events are tagged
-  `course=01a20333-…` while every criterion built from a `CourseId` asks for `course=course_01…`. The two never match
-  and the criteria select nothing: no error, only invariants that silently stop being enforced. The short
-  `KotlinTagResolver` reads the property through `kotlin-reflect`, so the value class is boxed and the tag is the
-  canonical TypeID. It is registered as the `TagResolver` component and tracked as UP-0004. It resolves the tags of the
-  payload only; the tag of the idempotency key comes from a decorator that ADR-0021 describes.
-- **Entities register with `UUID`.** `@TargetEntityId` on a value-class property resolves the unboxed type, so an entity
-  module registered with `CourseId::class.java` fails with `MissingRepositoryException … with id type [java.util.UUID]`.
-  Registering the entity with `UUID::class.java` works, because the JVM signatures of the criteria builder and the
-  getter agree while Kotlin code still sees `CourseId`. This is tracked as UP-0005 and applies from Phase 3, with the
-  first entity.
-- **`axon-kotlin`.** A nullable `@InjectEntity` parameter is treated as non-null without the Axon Kotlin extension, so
-  the command service adds it with the first entity in Phase 3.
 
 ### Serialization
 
@@ -90,23 +78,18 @@ Chosen options: the first of each pair above, for the reasons below.
 
 - Good, because the TypeID has one definition per language, checked against the official vectors, and the project owes
   nothing to an abandoned dependency.
-- Good, because tag values and criteria are produced from the same `toString()`, and a test guards the one failure that
-  would be silent.
 - Good, because the contracts stay free of framework runtime, and Jackson and Axon concerns sit in one module each.
 - Bad, because the project maintains its own codec. A mature library would replace it, and the vectors would still
   be the test.
-- Bad, because the Axon wiring leans on three defects worked around until upstream changes: UP-0004 (tags), UP-0005
-  (entity ID type) and the nullable `@InjectEntity` behaviour.
 
 ### Confirmation
 
 - `TypeIdVectorsTest` runs the 30 official vectors, and `TypeIdPropertyTest` the round-trip properties, in the kernel.
-- `KotlinTagResolverTest` asserts that the tag value equals `id.toString()` and that Axon's own resolver tags the raw
-  UUID, the guard for the silent mismatch.
 - `JsonRoundTripTest` and `AxonServerSerializationIntegrationTest` prove the Jackson round trip, the stored type names
   and a sealed result through the command gateway on a real Axon Server.
-- `MessageArchitectureTest` requires an `@EventTag` key that is a reference into `Tags`. `ContractsArchitectureTest`
-  keeps Jackson and Axon out of the contracts except as annotations (ADR-0038).
+- `MessageArchitectureTest` requires an `@EventTag` key that is a reference into `Tags`. `EventTagValueArchitectureTest`
+  requires a `toString()` of its own in every value class that the type of a tagged property names.
+  `ContractsArchitectureTest` keeps Jackson and Axon out of the contracts except as annotations (ADR-0038).
 
 ## Pros and Cons of the Options
 
@@ -139,12 +122,11 @@ Chosen options: the first of each pair above, for the reasons below.
 ## More Information
 
 - Spike: `.planning/spikes/002-kotlin-tags-jackson-typeid/README.md`, verdict PARTIAL: everything works, two defaults do
-  not.
+  not. These are the tag resolver and the lookup of an entity by a value-class ID, the first two workarounds of
+  ADR-0056.
 - Decisions: D-05 to D-10, D-44, and the IDEM-04 wording fix required by D-07.
-- Upstream records: [UP-0004](../upstream/0004-tag-resolver-value-classes.md) (reported as AxonIQ/AxonFramework#5328) and
-  [UP-0005](../upstream/0005-target-entity-id-value-classes.md) (covered by AxonIQ/AxonFramework#3761).
 - Revisit the codec decision when a JVM TypeID library has a recent release, several maintainers and the vectors in its own
-  tests. Revisit the tag and entity workarounds when UP-0004 and UP-0005 are fixed upstream.
+  tests.
 - The update of 2026-11-30 (plan 03-29, UAT gap G-03-114) changed no decision. [ADR-0025](0025-uuidv7-identifiers-from-one-generator.md)
   extends the UUIDv7 rule of the entity IDs to idempotency keys and Axon message identifiers. The generator that
   `TypedIdCompanion.random()` used privately became the kernel extension point `UuidGenerator`, whose time-ordered UUIDs
@@ -153,9 +135,10 @@ Chosen options: the first of each pair above, for the reasons below.
   driver, option, consequence, confirmation and revisit criterion, moved to ADR-0042, which supersedes that part of this
   record, so that each ADR has one reason to change (ADR-0029). The two restatements of the metadata-only dependency of
   the contracts became citations of ADR-0038.
-- The update of 2026-12-26 (audit item T-89 of ADR-0029) changed no decision and no tag. `KotlinTagResolver` also
-  added the tag of the idempotency key. That part moved to a class of its own (ADR-0021), so the workaround of UP-0004
-  can be removed without touching the idempotency check.
 - The update of 2026-12-29 (quick task 261229-asq) changed no decision. The result of `SubscribeStudent`, the example of
   the bullet on sealed results, now carries the full name of its command. The JSON of a result names its case and not
   the interface, so it is as before.
+- The update of 2026-12-29 (quick task 261229-smw) changed no decision. The workarounds of the Axon wiring for tags and
+  entities, with their consequences, confirmation and revisit criterion, moved to ADR-0056, which supersedes that part
+  of this record. They change when Axon Framework fixes the defects, and the IDs and their JSON do not (ADR-0029,
+  rule 1).
````

### The citations in ADR-0021 and on the page of register-student

````diff citations-docs
diff --git a/docs/adr/0021-idempotency-keys-inside-the-decision.md b/docs/adr/0021-idempotency-keys-inside-the-decision.md
index 03fd51a5..eb517722 100644
--- a/docs/adr/0021-idempotency-keys-inside-the-decision.md
+++ b/docs/adr/0021-idempotency-keys-inside-the-decision.md
@@ -97,7 +97,7 @@ not needed.
   A command that arrives over Axon Server holds the JSON bytes of its payload and no Java object, so the class is found
   from the payload type or, for bytes, from `STATE_CHANGING_COMMANDS` by message type name.
 - **The tag and the metadata.** `IdempotencyTagResolver` decorates the tag resolver of the service, whichever that is
-  (ADR-0007), and adds `idempotency=<key>` to every event that a keyed command appends. `IdempotencyMetadataProvider`
+  (ADR-0056), and adds `idempotency=<key>` to every event that a keyed command appends. `IdempotencyMetadataProvider`
   stamps `idempotencyKey` and `commandFingerprint` into the metadata of those events. The tag is taken from a command
   message only, never from another message in the context, so an event handler that appends events does not inherit the
   key of the event it handles, and the diagnostics events published without a context carry no key.
diff --git a/docs/event-model/register-student.md b/docs/event-model/register-student.md
index 2d68ac22..3a2c585c 100644
--- a/docs/event-model/register-student.md
+++ b/docs/event-model/register-student.md
@@ -80,7 +80,7 @@ idempotency key of the command, which the command service adds to every decision
   tagged `STUD-01`; and
   [`IdempotencyIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt),
   tagged `IDEM-01`, `IDEM-02` and `STUD-01`.
-- Decisions: [ADR-0007: Entity IDs are TypeID value classes, tagged and serialized through Kotlin-aware wiring](../adr/0007-kotlin-ids-tags-and-serialization.md),
+- Decisions: [ADR-0007: Entity IDs are TypeID value classes, serialized by one shared Jackson module](../adr/0007-kotlin-ids-tags-and-serialization.md),
   [ADR-0017: Documentation diagrams are rendered to stamped SVG with a pinned mermaid-cli and embedded through `<picture>`](../adr/0017-diagrams-rendered-to-svg.md),
   [ADR-0020: Decision records are diagnostic events in the DCB context](../adr/0020-decision-records-as-diagnostic-events.md),
   [ADR-0021: Idempotency keys are enforced inside the DCB decision](../adr/0021-idempotency-keys-inside-the-decision.md),
````

### The map and the spike skill

````diff map-and-skill
diff --git a/.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md b/.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
index f773d203..6c1c63d7 100644
--- a/.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
+++ b/.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
@@ -33,7 +33,7 @@ Spike sessions wrapped: 2026-11-22
 |------|-----------|-------------|
 | Axon Server runtime | references/axon-server-runtime.md | Compose service, client wiring and Axon Server facts that the spikes proved; ADR-0011 owns the runtime decisions and ADR-0005 the licence and the token |
 | Decision capture and retries | references/decision-capture-and-retries.md | How the `@Internal` `EventStorageEngine` decorator records each attempt; ADR-0006 owns the capture, ADR-0024 the retry and ADR-0026 the creation slices |
-| Kotlin ids, tags, serialization | references/kotlin-ids-tags-serialization.md | TypeID codec, tag resolver, entity-ID and Jackson patterns that the spike proved; ADR-0007 owns their decisions |
+| Kotlin ids, tags, serialization | references/kotlin-ids-tags-serialization.md | TypeID codec, tag resolver, entity-ID and Jackson patterns that the spike proved; ADR-0007 owns the ID and Jackson decisions and ADR-0056 the tag resolver and the entity registration |
 | Container images | references/container-images.md | Boot and nginx image recipes and Paketo facts that the spike proved; ADR-0008 owns the image settings and the local prerequisites |
 
 ## Source Files
diff --git a/.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md b/.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
index 42211458..e4e62fe9 100644
--- a/.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
+++ b/.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
@@ -3,7 +3,7 @@
 ## Requirements
 
 - Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
-  (No further idea-scoped requirement covers this area; ADR-0007 owns its decisions.)
+  (No further idea-scoped requirement covers this area; ADR-0007 and ADR-0056 own its decisions.)
 
 ## How to Build It
 
@@ -27,33 +27,16 @@
    object Tags { const val COURSE = CourseId.PREFIX; const val STUDENT = StudentId.PREFIX }
    ```
 
-3. **KotlinTagResolver**, registered as the `TagResolver` component as ADR-0007 decides (bullet `KotlinTagResolver`):
-
-   ```kotlin
-   class KotlinTagResolver : TagResolver {
-       override fun resolve(event: EventMessage): Set<Tag> {
-           val payload = event.payload() ?: return emptySet()
-           return payload::class.memberProperties.flatMap { prop ->
-               val anns = buildList {
-                   addAll(prop.annotations.filterIsInstance<EventTag>())
-                   prop.javaField?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
-                   prop.javaGetter?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
-               }
-               if (anns.isEmpty()) return@flatMap emptyList()
-               val value = prop.getter.call(payload) ?: return@flatMap emptyList()
-               anns.distinct().map { Tag.of(it.key.ifBlank { prop.name }, value.toString()) }
-           }.toSet()
-       }
-   }
-   ```
-
+3. **KotlinTagResolver**, registered as the `TagResolver` component as ADR-0056 decides (bullet `KotlinTagResolver`).
+   The code is `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt`. Do not
+   copy the resolver of the spike, which writes one tag for a whole collection.
 4. **Messages** carry the names and versions that ADR-0042 decides, stored as `courses.CourseCreated#1`.
    `@EventTag(key = Tags.COURSE)` on the constructor property works (lands on the field).
 5. **One Jackson 3 module** (`tools.jackson`), as ADR-0007 decides (section Serialization, which also says where the
    `@JsonTypeInfo` of a sealed result sits): a `SimpleModule` with a `ValueSerializer`/`ValueDeserializer` per id
    type (`gen.writeString(id.toString())` / `Companion.parse`). jackson-module-kotlin discovers sealed subtypes;
    `data object` deserialises to the singleton. In Spring Boot a module `@Bean` reaches Axon's converter.
-6. **Entities** register with the underlying id type, as ADR-0007 decides (bullets Entities register with `UUID` and
+6. **Entities** register with the underlying id type, as ADR-0056 decides (bullets Entities register with `UUID` and
    `axon-kotlin`); Kotlin code keeps its types:
 
    ```kotlin
@@ -63,16 +46,16 @@
    @CommandHandler fun handle(cmd: …, @InjectEntity seats: CourseSeats?, appender: EventAppender)
    ```
 
-7. **Permanent tests**: ADR-0007 (Confirmation) names them.
+7. **Permanent tests**: ADR-0007 and ADR-0056 (Confirmation) name them.
 
 ## What to Avoid
 
-- **Axon's default `AnnotationBasedTagResolver`** with value classes: ADR-0007 (bullet `KotlinTagResolver`) describes
+- **Axon's default `AnnotationBasedTagResolver`** with value classes: ADR-0056 (bullet `KotlinTagResolver`) describes
   the silent mismatch; the spike saw it for every annotation form (`@EventTag`, `@field:`, `@get:`).
-- **`autodetected(CourseId::class.java, …)`** fails as ADR-0007 says (bullet Entities register with `UUID`), with or
+- **`autodetected(CourseId::class.java, …)`** fails as ADR-0056 says (bullet Entities register with `UUID`), with or
   without axon-kotlin.
 - **Non-null `@InjectEntity` for possibly-new entities**: `EntityNotFoundException` (`MissingEntityStrategy.FAIL`).
-  `Entity?` without axon-kotlin behaves the same (ADR-0007, bullet `axon-kotlin`).
+  `Entity?` without axon-kotlin behaves the same (ADR-0056, bullet `axon-kotlin`).
 - **Sealed results without polymorphic type info**: ADR-0007 (bullet Sealed results carry `@JsonTypeInfo`).
 - **Third-party TypeID libraries**: ADR-0007 (bullet Own codec, no library) gives the search and why none fits.
 - `@SpringBootApplication` classes without `kotlin("plugin.spring")` and with the default `proxyBeanMethods`:
diff --git a/.planning/codebase/ARCHITECTURE.md b/.planning/codebase/ARCHITECTURE.md
index 5827b1d5..64f99b13 100644
--- a/.planning/codebase/ARCHITECTURE.md
+++ b/.planning/codebase/ARCHITECTURE.md
@@ -57,7 +57,7 @@ PostgreSQL:        runs in `compose/infra.yaml` for the planned query/automation
 | `CommandServiceApplication` | Spring Boot entry point. The only HTTP surface is actuator health (D-28). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` |
 | `CommandServiceConfiguration` | Spring beans: the enhancer with bound `ConflictRetryProperties`, the `DecisionRecordPublisher` as the `DecisionRecorder` through `registerDecisionRecorder` (`capture/DecisionRecorderRegistration.kt`), which closes it at `Phase.OUTBOUND_EVENT_CONNECTORS`, the `CoursesJsonModule` bean | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt` |
 | `CommandServiceConfigurationEnhancer` | Axon `ConfigurationEnhancer`. Registers the converter (only if absent), `KotlinTagResolver` and its decorator `IdempotencyTagResolver`, `AttemptCounter`, both correlation data providers, both command interceptors, the capture decorator, `RecorderGuard`, `ConflictRetryExecutor` and the `ConflictRetryingCommandBus` decorator | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt` |
-| `KotlinTagResolver` | Resolves `@EventTag` through kotlin-reflect so value-class IDs become TypeID strings. Workaround UP-0004. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt` |
+| `KotlinTagResolver` | Resolves `@EventTag` through kotlin-reflect so value-class IDs become TypeID strings: one tag for each non-null element of a tagged collection, none for a null value. Workaround UP-0004 (ADR-0056). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt` |
 | `UuidGeneratorIdentifierFactory` | Axon `IdentifierFactory` backed by the single UUIDv7 `UuidGenerator` (ADR-0025). Registered through `META-INF/services`. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt`, `backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory` |
 | `IdempotencyInterceptor` | Sources `idempotency=<key>` events inside the command's DCB transaction. First use proceeds, a resend with the same fingerprint gets the stored success, a reused key gets `idempotency-key-reused` (ADR-0021) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt` |
 | `IdempotencyTagResolver`, `IdempotencyMetadataProvider`, `CommandFingerprint`, `CommandOutcomes`, `STATE_CHANGING_COMMANDS` | Add `idempotency=<key>` to every event appended in a keyed command, whatever tag resolver is registered. Stamp key and fingerprint into event metadata. Restore sealed result outcomes by reflection. List every state-changing command. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/` |
@@ -259,7 +259,7 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 - **A `DecisionRecorder` is mandatory:** `RecorderGuard` resolves it at `Phase.EXTERNAL_CONNECTIONS`, so a missing recorder stops startup.
 - **New state-changing commands must be added to `STATE_CHANGING_COMMANDS`** (`idempotency/StateChangingCommands.kt`). `StateChangingCommandsTest` fails when one is missing.
 - **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
-- **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
+- **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
 
 ## Anti-Patterns
 
diff --git a/.planning/codebase/CONCERNS.md b/.planning/codebase/CONCERNS.md
index e6158b69..b1a8b4b1 100644
--- a/.planning/codebase/CONCERNS.md
+++ b/.planning/codebase/CONCERNS.md
@@ -24,7 +24,7 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
   - UP-0018 and UP-0021: the project's own `ConflictRetryingCommandBus` and a `CommandOverloadedException` that extends the base class of `CommandExecutionException`.
 - Files:
   - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:94,119,147-150`
-  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:37`
+  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:44`
   - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:65,195,229`
   - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:35,93,132,167`
   - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt:29-30`
@@ -148,8 +148,8 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 - Improvement path: A subscription decision sources every subscription of its course and of its student, so this cost grows with history. Record only the type and tags in production, or make payload capture opt-in on the recorder.
 
 **Tag resolution reflects over every payload on every append:**
-- Problem: `KotlinTagResolver.resolve` walks `payload::class.memberProperties` with kotlin-reflect. For every property it collects annotations from the property, the field and the getter, and it sets `isAccessible = true` on each call. Nothing is cached per payload class.
-- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:48-96`
+- Problem: `KotlinTagResolver.resolve` walks `payload::class.memberProperties` with kotlin-reflect. For every property it collects annotations from the property, the field and the getter, and for every tagged property it sets `isAccessible = true` on each call. Nothing is cached per payload class.
+- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:55-102`
 - Cause: The resolver is written for correctness with value classes (UP-0004) and has not been optimised.
 - Improvement path: Cache the list of tagged properties and their `EventTag` keys per `KClass` in a `ConcurrentHashMap`, so that only the value is read per event. Revisit this when the load test exists.
 
diff --git a/.planning/codebase/CONVENTIONS.md b/.planning/codebase/CONVENTIONS.md
index 8a32c2cb..9df2af44 100644
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -192,7 +192,8 @@ the checks that enforce a rule are named where they exist.
   )
   ```
 - Every `@EventTag` key references the `Tags` registry. Only diagnostics events carry `Tags.DECISION`, and they carry no
-  other tag (`DiagnosticsIsolationArchitectureTest.kt`).
+  other tag (`DiagnosticsIsolationArchitectureTest.kt`). Every value class in the type of a tagged property declares its
+  own `toString()` (`EventTagValueArchitectureTest.kt`).
 - Give event properties permissive types only: IDs, `String`, `Int`, `Long`, `Boolean`, their collections and nullable
   forms, and classes of the events module. Never use the validating kernel types (`CourseName`, `Capacity`) in an event,
   so old facts still read after a rule tightens (`EventsPackageArchitectureTest.kt`). Commands carry the validating
@@ -215,7 +216,7 @@ the checks that enforce a rule are named where they exist.
     `@ForcedEntityCreator constructor()`, the command's `@TargetEntityId`, and a plain `@InjectEntity` parameter. The
     criteria builder still takes the value class (`criteria(studentId: StudentId)`) (`RegisterStudentSlice.kt`).
   Mark the decision classes as ADR-0026 says (UP-0014) and, for an id type of `UUID`, with the marker of UP-0005
-  (ADR-0007), as those files do.
+  (ADR-0056), as those files do.
 - Write a handler as a single expression over the decision model: a `when` for several rules, an `if`/`else` for one.
   Check the rules in the declared order of the `<Name>Rejection` object, so the first broken rule wins and a repeated
   command gets the same code:
````

### Unit F4 of the work plan

````diff unit-f4
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index ea85a4de..14bcdfbd 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -434,8 +434,9 @@ in the root package.
   update-review steps into `update-dependencies`.
 - Depends on C3 (Codex owner), C8, A1. Size L. ~0.9M.
 
-**F4. Quick: Split the tag and entity workarounds out of ADR-0007** — new ADR tied to UP-0004/UP-0005. Depends on F3
-(ADR numbers). Size M. ~0.6M.
+**F4. Quick: Split the tag and entity workarounds out of ADR-0007** — done on 2026-12-29: quick task 261229-smw
+
+New ADR tied to UP-0004/UP-0005. Depends on F3 (ADR numbers). Size M. ~0.6M.
 
 **F5. Quick: Split the pull request review out of ADR-0045 or rename its file** — new ADR, citations in `ci.yml`,
 `scripts/ci/wait-for-dependency-snapshots.sh` header, map documents **[map]**. Depends on D4 (poll helper), F4. Size M.
````

### The outcome of the todo

````markdown outcome
## Outcome

Closed in quick task 261229-smw on 2026-12-29.

- The workarounds for tags and entities are ADR-0056, which names UP-0004 and UP-0005 and becomes `deprecated` when both
  workarounds are gone.
- ADR-0007 keeps the ID codec, the ID classes, the tag keys and the Jackson serialization, and its title now names the
  IDs and the serialization. The tag keys are no workaround: they hold with any tag resolver.
- No decision changed. A comparison with the old text found every sentence in the two records, except the four that the
  summary of the quick task lists with their new wording.
````

### The comparison with the old text

It reads the old ADR-0007 from commit d0aff450 and exits with 0 when every sentence stands word for word in one of the
two records or begins like one of the four listed ones. Otherwise it names each lost sentence and exits with 1.

````python fidelity-check
# fidelity: start
import re, subprocess, sys

ADR = "docs/adr/"
OLD = ADR + "0007-kotlin-ids-tags-and-serialization.md"
NEW = [OLD, ADR + "0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"]
# The start of each sentence of the old text that has no literal copy in the two records.
CHANGED = [
    "Entity IDs are TypeID value classes, tagged and serialized through",
    "Three places have to agree on that string, and spike 002 found",
    "### Tags and entity IDs",
    "The short `KotlinTagResolver` reads the property through",
]

def sentences(text):
    found = []
    for block in re.split(r"\n\s*\n|\n(?=\s*(?:- |\d+\. |\|))", text.split("---\n", 2)[2]):
        flat = re.sub(r"^(?:- |\d+\. )", "", re.sub(r"\s+", " ", block).strip())
        found += [s for s in re.split(r"(?<=[.:?]) (?=[A-Z`\[*])", flat) if s]
    return found

old = subprocess.run(["git", "show", "d0aff450:" + OLD], capture_output=True, text=True, check=True).stdout
new = re.sub(r"\s+", " ", " ".join(open(path, encoding="utf-8").read() for path in NEW))
rest = list(CHANGED)
lost = []
for sentence in sentences(old):
    if sentence not in new:
        start = next((c for c in rest if sentence.startswith(c)), None)
        rest.remove(start) if start else lost.append(sentence)
for sentence in lost:
    print("lost or changed:", sentence, file=sys.stderr)
for start in rest:
    print("listed as changed, but the old wording still stands:", start, file=sys.stderr)
print("fidelity: failed" if lost or rest else "fidelity: ok")
sys.exit(1 if lost or rest else 0)
# fidelity: end
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: The workarounds have their own record, and the first citations lead to it</name>
  <files>docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md, docs/adr/0007-kotlin-ids-tags-and-serialization.md, docs/adr/0021-idempotency-keys-inside-the-decision.md, docs/event-model/register-student.md</files>
  <read_first>docs/adr/0007-kotlin-ids-tags-and-serialization.md in full; docs/adr/0021-idempotency-keys-inside-the-decision.md, bullet The tag and the metadata</read_first>
  <precondition>`git rev-parse HEAD:docs/adr/0007-kotlin-ids-tags-and-serialization.md` prints the same blob as `git rev-parse d0aff450:docs/adr/0007-kotlin-ids-tags-and-serialization.md`, and no record numbered 0056 or higher exists in docs/adr.</precondition>
  <action>
    This slice takes the decision from its old place through its new record to the record that cites it.

    Create ADR-0056 from the block adr-0056. Apply the blocks adr-0007 and citations-docs with `git apply -`. When a
    patch is refused, stop and report instead of editing by hand.

    Read both records once from start to end. Every pronoun and every "above", "both" and "that part" must have its
    referent in the same record. Read the changed sentence of ADR-0021 next to ADR-0056 and check that the record says
    what the sentence claims.

    Run the verify commands on the content you commit, then commit as
    `docs(adr): give the Axon workarounds for tags and entities a record of their own`, with the trailer that the
    attribution reminder of your own session gives.
  </action>
  <verify>
    <automated>check=$(sed -n '/^# fidelity: start$/,/^# fidelity: end$/p' .planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md) && test -n "$check" && python3 -I -c "$check"</automated>
    <automated>PLAN=.planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md; awk '/^````$/{p=0} p; /^````[a-z]+ adr-0056$/{p=1}' "$PLAN" | diff - docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md</automated>
    <automated>PLAN=.planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md; for block in adr-0007 citations-docs; do awk -v name="$block" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN" | git apply -R --check - || exit 1; done # the patches are applied as written</automated>
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale editorconfig link-cycles link-anchors</automated>
  </verify>
  <done>ADR-0056 exists and passes checkAdrs. ADR-0007 holds no workaround, and its context and its note lead to
  ADR-0056. The comparison reports no lost sentence. A reader of ADR-0021 who asks which tag resolver the service has
  reaches ADR-0056.</done>
</task>

<task type="auto">
  <name>Task 2: The map, the spike skill and CLAUDE.md name the right record and say what is true today</name>
  <files>.planning/codebase/ARCHITECTURE.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/CONCERNS.md, .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md, .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md, .claude/CLAUDE.md</files>
  <read_first>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt; .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md</read_first>
  <action>
    Apply the block map-and-skill with `git apply -`. When it is refused, stop and report instead of editing by hand.

    Then read each changed citation next to the passage of the record it names, and each changed statement on
    `KotlinTagResolver` next to its source: line 44 holds the marker of UP-0004, and lines 55 to 102 hold `resolve` and
    its helpers. The row `KotlinTagResolver` must agree with the KDoc of the class: one tag for each element of a tagged
    collection that is not null, and none for a null value.

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning two lines changed: the row `KotlinTagResolver` and the bullet Architecture
    rules fail the build. When another line changes, find out why before you commit. Never edit a generated section by
    hand, and leave the front matter of the skill alone, because its description is a source of that file.

    Leave `.planning/codebase/TESTING.md` alone: another lane edits it.

    Run the verify commands on the content you commit, then commit as
    `docs(codebase): name the record of the tag and entity workarounds and the check of the tag text`, with the same
    trailer.
  </action>
  <verify>
    <automated>PLAN=.planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md; awk '/^````$/{p=0} p; /^````[a-z]+ map-and-skill$/{p=1}' "$PLAN" | git apply -R --check - # the patch is applied as written</automated>
    <automated>f=backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt; sed -n 44p "$f" | grep -q 'UPSTREAM: UP-0004' && sed -n 55p "$f" | grep -q 'override fun resolve' # a guard that holds at HEAD too: these are the lines that CONCERNS.md cites after the patch</automated>
    <automated>mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale editorconfig link-cycles claude-tracking skill-mapping claude-md claude-md-citations</automated>
  </verify>
  <done>No line of the map or of the spike skill names ADR-0007 for a workaround. The map lists
  `EventTagValueArchitectureTest`, and the spike reference holds no outdated copy of the resolver. The lint step
  claude-md finds the generated sections equal to their sources.</done>
</task>

<task type="auto">
  <name>Task 3: The todo is closed, unit F4 is marked done, and the whole lint passes on the committed tree</name>
  <files>.planning/todos/completed/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <read_first>.planning/todos/pending/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md; unit F4 of the work plan note</read_first>
  <action>
    Look for citations that arrived with main since d0aff450: search the tracked files outside `.planning` with
    `git grep` for the number of the old record and for its file name. Read every hit that the plan does not list next
    to the part of the record it means, and point it at the record that holds that part.

    Close the todo with the GSD verb from the root of the checkout:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md`.
    The verb moves the file and writes `completed` and `status`; do neither by hand. Append the block outcome to the
    moved file after an empty line. Apply the block unit-f4 with `git apply -`. When it is refused because another lane
    changed the note, make the same replacement with the Edit tool. When the verb wrote another date than 2026-12-29,
    use that date in both texts. The verb stages nothing, so stage the deleted and the new path of the
    todo. The line of the todo in `.planning/STATE.md` belongs to the orchestrator.

    Commit as `docs(planning): close the todo on the workarounds of ADR-0007`, with the same trailer.

    Run the verify commands on the clean committed tree, the lint with a timeout of 1800000 ms. Fix a finding at its
    cause, commit and repeat the command. Dokka, the coverage rules and Qodana are not needed, because no Kotlin source,
    build script or configuration of theirs changes. Push nothing: the orchestrator ships the branch.
  </action>
  <verify>
    <automated>t=2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md; grep -q '^status: completed$' ".planning/todos/completed/$t" && grep -q '^## Outcome$' ".planning/todos/completed/$t" && test ! -e ".planning/todos/pending/$t"</automated>
    <automated>grep -c '^\*\*F4\. .*— done on ' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md # units F4 marked done [HEAD=0 EXPECT==1]</automated>
    <automated>git diff --quiet "$(git merge-base HEAD origin/main)" -- backend tooling build-logic docs/upstream .planning/codebase/TESTING.md # a guard that holds at HEAD too: this work leaves the code, the upstream records and the testing map alone</automated>
    <automated>check=$(sed -n '/^# fidelity: start$/,/^# fidelity: end$/p' .planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md) && test -n "$check" && python3 -I -c "$check"</automated>
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>Every live citation names the record that holds the cited part, those that came with main included. The todo lies
  in completed with its outcome, unit F4 has the done mark in the form of the other units, and the whole lint passes on
  the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| none crossed | The change edits decision records, planning documents and one project skill. No input, secret, permission or running code changes |
| repository -> agents | Agents follow the map, `.claude/CLAUDE.md` and the spike skill as instructions |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261229-smw-01 | Repudiation | A reason, a consequence or a revisit trigger of ADR-0007 gets lost or altered in the move | medium | mitigate | The comparison of Tasks 1 and 3 reads the old text from git and names every sentence that is in neither record and not on the list of four |
| T-261229-smw-02 | Tampering | An agent copies the outdated resolver of the spike, and events with a tagged collection get one tag that no criterion finds | medium | mitigate | Task 2 replaces the copy in the spike reference with the path of the resolver in the command service |
| T-261229-smw-03 | Tampering | A generated section of `.claude/CLAUDE.md` differs from its source, so agents follow a text that nobody reviewed | medium | mitigate | Only the generator writes the sections, and the lint step claude-md compares them in Tasks 2 and 3 |
| T-261229-smw-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The comparison with the old ADR-0007 finds every sentence or its listed new wording (Tasks 1 and 3).
- `checkAdrs`, `checkUpstreamRecords`, `spotlessCheck` and both architecture suites pass (Tasks 1 and 3).
- `claude-md` finds the generated sections equal to their sources (Tasks 2 and 3).
- Each changed citation was read next to its target (Tasks 1 to 3).
- `scripts/lint.sh` passes every step on the committed tree (Task 3).
</verification>

<success_criteria>
- From the title of a record a reader finds the IDs with their JSON, or the workarounds.
- When Axon fixes UP-0004 and UP-0005, ADR-0056 changes and ADR-0007 does not.
- No decision, option, consequence, date or revisit trigger is lost or means something else.
- Every live citation leads to the record that holds the cited part, and the todo is completed.
</success_criteria>

<output>
Create `.planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-SUMMARY.md` when done. It has a
section "Old passage to new place" with both tables of that section of this plan, corrected where the work differed from
them, so that the record of the move does not depend on the plan. It also holds a table of the citations, each with the
record it names now and the result of reading it next to its target, the result of each verify command with the commit
it ran on, and every deviation from this plan. The orchestrator commits it.
</output>
