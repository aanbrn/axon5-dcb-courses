# Kotlin IDs, Event Tags and Jackson 3 Serialization

## Requirements

- Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
  (No further idea-scoped requirement covers this area; ADR-0007 owns its decisions.)

## How to Build It

1. **TypeID codec** (spec v0.3.0, own implementation as ADR-0007 decides): prefix regex
   `^([a-z]([a-z_]{0,61}[a-z])?)?$`, suffix 26 chars lowercase Crockford `0123456789abcdefghjkmnpqrstvwxyz`,
   2 zero bits + 128 bits, first char ≤ `7`. About 60 lines in
   `.planning/spikes/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/typeid/TypeId.kt`. Test with the official
   `spec/valid.yml` (9) and `spec/invalid.yml` (21) from jetify-com/typeid commit
   `26a84e85491203834ed0d1c3423ba5f679a67114`, plus 100 000 random round trips. UUIDv7 comes from the library and the
   one generator that ADR-0007 and ADR-0025 decide.
2. **ID value class** (ADR-0007):

   ```kotlin
   @JvmInline
   value class CourseId(override val uuid: UUID) : TypedId {
       override fun toString() = TypeId.encode(PREFIX, uuid)
       companion object : TypedIdCompanion<CourseId>("course", ::CourseId) { const val PREFIX = "course" }
   }
   // companion gives parse(s) (IllegalArgumentException "Wrong TypeID prefix … expected 'course', got 'student'"),
   // parseOrNull(s), random(), of(uuid)
   object Tags { const val COURSE = CourseId.PREFIX; const val STUDENT = StudentId.PREFIX }
   ```

3. **KotlinTagResolver**, registered as the `TagResolver` component as ADR-0007 decides (bullet `KotlinTagResolver`):

   ```kotlin
   class KotlinTagResolver : TagResolver {
       override fun resolve(event: EventMessage): Set<Tag> {
           val payload = event.payload() ?: return emptySet()
           return payload::class.memberProperties.flatMap { prop ->
               val anns = buildList {
                   addAll(prop.annotations.filterIsInstance<EventTag>())
                   prop.javaField?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
                   prop.javaGetter?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
               }
               if (anns.isEmpty()) return@flatMap emptyList()
               val value = prop.getter.call(payload) ?: return@flatMap emptyList()
               anns.distinct().map { Tag.of(it.key.ifBlank { prop.name }, value.toString()) }
           }.toSet()
       }
   }
   ```

4. **Messages** carry the names and versions that ADR-0042 decides, stored as `courses.CourseCreated#1`.
   `@EventTag(key = Tags.COURSE)` on the constructor property works (lands on the field).
5. **One Jackson 3 module** (`tools.jackson`), as ADR-0007 decides (section Serialization, which also says where the
   `@JsonTypeInfo` of a sealed result sits): a `SimpleModule` with a `ValueSerializer`/`ValueDeserializer` per id
   type (`gen.writeString(id.toString())` / `Companion.parse`). jackson-module-kotlin discovers sealed subtypes;
   `data object` deserialises to the singleton. In Spring Boot a module `@Bean` reaches Axon's converter.
6. **Entities** register with the underlying id type, as ADR-0007 decides (bullets Entities register with `UUID` and
   `axon-kotlin`); Kotlin code keeps its types:

   ```kotlin
   EventSourcedEntityModule.autodetected(UUID::class.java, CourseSeats::class.java)
   @EventCriteriaBuilder fun criteria(id: CourseId) = …   // JVM: criteria-<hash>(java.util.UUID)
   data class SubscribeToCourse(@TargetEntityId val courseId: CourseId, …)  // getter returns UUID
   @CommandHandler fun handle(cmd: …, @InjectEntity seats: CourseSeats?, appender: EventAppender)
   ```

7. **Permanent tests**: ADR-0007 (Confirmation) names them.

## What to Avoid

- **Axon's default `AnnotationBasedTagResolver`** with value classes: ADR-0007 (bullet `KotlinTagResolver`) describes
  the silent mismatch; the spike saw it for every annotation form (`@EventTag`, `@field:`, `@get:`).
- **`autodetected(CourseId::class.java, …)`** fails as ADR-0007 says (bullet Entities register with `UUID`), with or
  without axon-kotlin.
- **Non-null `@InjectEntity` for possibly-new entities**: `EntityNotFoundException` (`MissingEntityStrategy.FAIL`).
  `Entity?` without axon-kotlin behaves the same (ADR-0007, bullet `axon-kotlin`).
- **Sealed results without polymorphic type info**: ADR-0007 (bullet Sealed results carry `@JsonTypeInfo`).
- **Third-party TypeID libraries**: ADR-0007 (bullet Own codec, no library) gives the search and why none fits.
- `@SpringBootApplication` classes without `kotlin("plugin.spring")` and with the default `proxyBeanMethods`:
  "@Configuration class may not be final". The rule on `proxyBeanMethods` and the Kotlin Spring plugin is in
  `.planning/codebase/CONVENTIONS.md`.

## Constraints

- Project compiler flags (`-Xjsr305=strict -Xjspecify-annotations=strict`, `allWarningsAsErrors`) were mirrored; no
  `-Xannotation-default-target` override.
- Under `-Xjspecify-annotations=strict`, `MessageStream.reduce` passes its accumulator as nullable and completes with a
  nullable result, `executeWithResult` cannot infer its result type, and `AxonConfiguration` lookups return nullable
  types. Give explicit type arguments, default a nullable accumulator (`count ?: 0`, `orEmpty()`), and turn a value that
  must be present into a non-null one as the rule on `!!` in `.planning/codebase/CONVENTIONS.md` says.
- The UUID-id-type approach relies on Kotlin's documented value-class JVM ABI (name mangling, unboxed getters).
  Alternative not tried: a custom `EntityIdResolverDefinition` (also needs a custom criteria resolver).
- Upstream-record candidates: `AnnotationBasedTagResolver` ignores value classes; `@TargetEntityId` on a value-class
  property resolves the unboxed type.

## Origin

Synthesized from spikes: 002
Source files available in: .planning/spikes/002-kotlin-tags-jackson-typeid/
