---
phase: quick-261226-uou
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - docs/catalogues/business-rules.md
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md
  - docs/adr/0021-idempotency-keys-inside-the-decision.md
  - docs/upstream/0004-tag-resolver-value-classes.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/INTEGRATIONS.md
  - .claude/CLAUDE.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
  - .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
  - .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md
files_deleted:
  - .planning/todos/pending/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md
autonomous: true
requirements: [IDEM-01]
estimate:
  tokens: 50000
  raw_tokens: 100000
  tasks: 3
  confidence: high
must_haves:
  truths:
    - "An event appended while a command with an idempotency key is handled carries idempotency=<key> beside the tags of its payload, in the unit fixture, in the Spring context and in Axon Server, as before"
    - "An event published without a unit of work, a decision record, and an event appended while a message other than a command is handled carry no key tag"
    - "KotlinTagResolver resolves payload tags only and names no command, no metadata key and no idempotency, so deleting it one day changes nothing in the idempotency package"
    - "IdempotencyTagResolver works around any TagResolver, one that reads the unit of work included"
    - "Without the registration of the decorator the unit and component suites fail"
    - "The marker, ADR-0007, ADR-0021, UP-0004, the map documents and .claude/CLAUDE.md describe two units, and the coverage tiers cover both without an edit"
    - "The todo lies in .planning/todos/completed with its outcome"
  artifacts:
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt"
      provides: "The decorator that adds the key of the handled command to the tags of an event (D-10)"
      contains: "class IdempotencyTagResolver"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt"
      provides: "The workaround of UP-0004: the tags of the payload"
      contains: "register that one instead and delete this class"
    - path: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt"
      provides: "The five moved tests of the key tag and one of the decorated resolver"
      contains: "a decorated resolver that reads the unit of work receives it"
    - path: "docs/adr/0021-idempotency-keys-inside-the-decision.md"
      provides: "The owner of the rule that a keyed command tags its events"
      contains: "`IdempotencyTagResolver` decorates the tag resolver"
    - path: ".planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt"
      via: "registerDecorator of the TagResolver component"
      pattern: "registerDecorator\\(TagResolver::class\\.java"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt"
      via: "the tag Tags.IDEMPOTENCY that the check sources by, and the command that the check adds to the context of the transaction"
      pattern: "Tags\\.IDEMPOTENCY"
    - from: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      via: "the class of the TagResolver component in the Spring context"
      pattern: "IdempotencyTagResolver::class\\.java"
---

<objective>
`KotlinTagResolver` does two jobs. It boxes Kotlin value classes, so that an event is tagged with the TypeID of its
course (the workaround of UP-0004), and it adds `idempotency=<key>` to the events of a command with a key (D-10). The
first job ends when `axon-kotlin` ships its own resolver. The second one is ours and stays.

This plan gives each job its own class. `KotlinTagResolver` keeps the payload tags. A small decorator in the idempotency
package adds the key to the tags of whatever resolver is registered.

Purpose: the workaround can be deleted one day without touching the idempotency check (ADR-0029, audit item T-89).
Output: `IdempotencyTagResolver` with its test and registration, a shorter `KotlinTagResolver`, and the records that
describe both. No event gets another tag than today.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/todos/pending/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
</context>

<planning_decisions>

**The design.** `IdempotencyTagResolver(delegate)` implements Axon's `TagResolver`, asks the delegate for the tags and
adds the key when the unit of work handles a command that has one. The enhancer registers it with
`registry.registerDecorator(TagResolver::class.java, 0)`, the way it already decorates Axon's registries.

**Why it works**, read in the sources of the pinned Axon Framework 5.4.3:

- The event store asks the configuration for one `TagResolver` component and gets the decorated one. For an event
  appended in a transaction it calls `resolve(event, context)`; for an event published without a unit of work, such as a
  decision record, it calls `resolve(event)`.
- The registry decorates after every enhancer has registered its components, so the decorator wraps the registered
  resolver whatever the order of the two lines, and it will wrap another resolver the same way.
- A module of the configuration may decorate a second time. That is harmless, because tags are a set.
- Kotlin's `by delegate` forwards only the abstract `resolve(event)`. `resolve(event, context)` has a default body in
  Java, so the class must override it, as it does.
- Axon's default `resolve(event, context)` ignores the message in the context and caches the tags of an event for the
  unit of work. `KotlinTagResolver` now inherits it. Its tags depend on the event alone, so the cached set is right. The
  key is added outside the cache, to a copy.

**Rejected.** Axon's `MultiTagResolver` does not pass the unit of work on, so the key would never be found. A second
override inside `KotlinTagResolver` is what we have now.

**Tests: which move, which are new.** The five tests with the tag IDEM-01 in `KotlinTagResolverTest` move to
`IdempotencyTagResolverTest`, on a stub resolver instead of `KotlinTagResolver`. New are the test of a decorated
resolver that reads the unit of work and the assertion of the component test that the configuration holds the decorator.
The behaviour tests stay as they are and prove that nothing changed: `IdempotencyTest`, `DecisionReferenceTest`,
`DecisionRecordCoreTest`, `CommandServiceIntegrationTest` and `IdempotencyIntegrationTest`.

**The business rules catalogue changes.** Its generator recognises the annotation `Tag` by name. The old tests used the
import alias `TestTag`, the only one in the repository, so the catalogue never listed them. With the plain name the row
of IDEM-01 gains the six tests.

**The coverage tiers need no edit.** `CoverageTiers.kt` already names `command.idempotency.*` and
`command.KotlinTagResolver*` as two patterns, and its KDoc names both concerns.

**Governed paths: none is touched**, so the pull request needs no `governance-approved` label. `CoverageTiers.kt` is
governed, and this plan does not edit it.

**Texts that stay as they are**

| Text | Why |
|---|---|
| ADR-0009, ADR-0023, ADR-0025 | They speak of the payload tags or the place of `KotlinTagResolver`, which stay |
| `CommandServiceConfiguration.kt` | Its KDoc does not say who adds the key |
| ARCHITECTURE.md (Layers, Anti-Patterns), STACK.md, STRUCTURE.md, CONVENTIONS.md, TESTING.md | What they say of `KotlinTagResolver` stays true |
| `spike-findings-axon5-dcb-courses`, `.planning/research`, `.planning/spikes`, the audit note of 2026-12-20 | Records of their time |
| The todo about guarding every value class | It names the file, which stays |

**Review questions of ADR-0029** (1 one purpose, 2 each rule at one owner, 3 links to owners and no cycle, 4 the name
states the purpose)

| Artifact | 1 | 2 | 3 | 4 |
|---|---|---|---|---|
| `IdempotencyTagResolver.kt` | Adds the key of the handled command to the tags of an event | ADR-0021 owns the rule, the KDoc cites D-10 | Knows `TagResolver`, `Tags`, `MetadataKeys` and the interceptor beside it, not `KotlinTagResolver` | yes |
| `KotlinTagResolver.kt` | Tags an event with the boxed values of its payload | ADR-0007 owns the rule, UP-0004 the removal | Loses its links to commands, metadata and units of work | yes |
| `CommandServiceConfigurationEnhancer.kt` | Wires the Axon components of the service | The rules stay in the ADRs; it says why it decorates | Root package to idempotency package, as before, no ring | yes |
| `IdempotencyInterceptor.kt` | Unchanged; two words now name the class of its own package | ADR-0021 | One link less out of the package | yes |
| `IdempotencyTagResolverTest.kt` | Which events get the key tag | Holds the cases that `KotlinTagResolverTest` gives up | Uses a stub, not the workaround | yes |
| `KotlinTagResolverTest.kt`, `EventTagsTest.kt` | Payload tags only | The KDoc names the owner of the key tag | No test of idempotency left | yes |
| `CommandServiceComponentTest.kt` | The wiring of the Spring context | One assertion for the outermost resolver | Unchanged | yes |
| ADR-0007, ADR-0021, UP-0004 | One decision each, and the workaround | Each names the other's part by its number only | ADR-0007 and ADR-0021 cite each other, which ADR-0029 allows between records; `link-cycles` checks it | yes |
| Map documents, CLAUDE.md | The current state | They cite the ADR and the file | Generated from the map | yes |

Owners of the other rules touched: ADR-0013 for the marker, ADR-0028 for the generated sections, ADR-0010 for the test
levels, `RuleTagArchitectureTest` for the requirement tag of a decision test.

**GSD detectors.** Schema: no ORM file, does not fire. API coverage: no external API is integrated. Assumption delta: no
phase section for a quick task; judged by hand, no identity or data model changes. Security: fires, see
`<threat_model>`.

</planning_decisions>

<reference_code>
Planning ran all of this in a throwaway clone: 191 unit, 13 component and 31 integration tests passed, with detekt,
ktfmt, Dokka, both architecture suites, the coverage tiers and the ADR and upstream checks. Qodana reported zero
problems on the code. It had refused `IdempotencyTagResolver(TagResolver { ... })` in the test as a redundant
constructor, so keep the short form of Block E.

**Block A, `idempotency/IdempotencyTagResolver.kt`, new**

```kotlin
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.Tag

/**
 * Tags every event that a command with an idempotency key appends with that key, `idempotency=<key>`, on top of the
 * tags of the resolver it decorates (D-10).
 *
 * The check of [IdempotencyInterceptor] sources the events of a key by this tag, so the key is part of the consistency
 * boundary of the decision. Without the tag the check would find nothing, silently, and a resent command would be
 * decided again.
 *
 * The key is read from the command that the unit of work handles, never from another message: an event that is appended
 * while an event is handled does not inherit the key of that event, and an event published without a unit of work, such
 * as a decision record, gets no key.
 *
 * @param delegate resolves every other tag of an event
 */
class IdempotencyTagResolver(private val delegate: TagResolver) : TagResolver by delegate {

    /**
     * Resolves the tags of [event] and adds the key of the command that is handled in [context].
     *
     * The key is added on every call and outside the delegate, because Axon's default form of this method ignores the
     * message in the context and caches the tags of an event for the unit of work.
     *
     * @param event the event to tag
     * @param context the unit of work in which the event is appended, or `null` for an event published outside one
     * @return the tags of the delegate, plus `idempotency=<key>` when the unit of work handles a command with a key
     */
    override fun resolve(event: EventMessage, context: ProcessingContext?): Set<Tag> {
        val tags = delegate.resolve(event, context)
        val command = context?.let { Message.fromContext(it) } as? CommandMessage
        val key = command?.metadata()?.get(MetadataKeys.IDEMPOTENCY_KEY)
        return if (key == null) tags else tags + Tag.of(Tags.IDEMPOTENCY, key)
    }
}
```

**Block B, `KotlinTagResolver.kt`.** The last paragraph of the class KDoc goes, the marker changes, the override with
the context goes, and the body of the private function becomes the body of the remaining `resolve`. The KDoc of that
`resolve` and everything from `.memberProperties` down stay as they are.

```kotlin
 * An empty `key` falls back to the property name, as Axon's resolver does.
 */
// UPSTREAM: UP-0004 Axon's tag resolver does not box Kotlin value classes. When axon-kotlin ships its opt-in Kotlin
// resolver, register that one instead and delete this class.
class KotlinTagResolver : TagResolver {

    override fun resolve(event: EventMessage): Set<Tag> {
        val payload = event.payload() ?: return emptySet()
        return payload::class
            .memberProperties
```

**Block C, `CommandServiceConfigurationEnhancer.kt`.** The two bullets of the class KDoc, the KDoc of `enhance` and the
registration. The marker of UP-0004 and the line below it stay as they are; only the last two lines are new:

```kotlin
 * - [TagResolver] is [KotlinTagResolver], so that events are tagged with the TypeID of their value-class properties and
 *   the criteria built from the same IDs match them.
 * - [IdempotencyInterceptor] is registered as a command handler interceptor through the [HandlerInterceptorRegistry],
 *   so that every command is checked against its idempotency key in its own unit of work. [IdempotencyTagResolver]
 *   decorates the [TagResolver], so that every event of a keyed command carries the key as the tag that this check
 *   selects, and [IdempotencyMetadataProvider] is registered with the [CorrelationDataProviderRegistry], so that the
 *   event carries the key and the fingerprint of the command in its metadata (D-10). No slice holds any idempotency
 *   code (D-26).

     * Registers the converter, the tag resolver, the idempotency tag decorator, metadata provider and interceptor, the
     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the retry
     * executor and the retry decorator.

        // UPSTREAM: UP-0004 Axon's default tag resolver tags the raw UUID of a Kotlin value-class property, so the
        // resolver is replaced.
        registry.registerComponent(TagResolver::class.java) { KotlinTagResolver() }
        // Decorated and not part of the resolver above, so that the key tag stays when that workaround goes.
        registry.registerDecorator(TagResolver::class.java, 0) { _, _, resolver -> IdempotencyTagResolver(resolver) }
```

**Block D, `IdempotencyInterceptor.kt`,** the class KDoc and the comment above the transaction:

```kotlin
 * one (see [IdempotencyMetadataProvider]). The tag of the key is added to every event by [IdempotencyTagResolver].

        // without it `IdempotencyTagResolver` finds no command and no event would carry the tag of the key.
```

**Block E, `idempotency/IdempotencyTagResolverTest.kt`, new**

```kotlin
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.EmptyApplicationContext
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.Metadata
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.core.unitofwork.SimpleUnitOfWorkFactory
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The tag that puts the idempotency key into the consistency boundary of a decision (D-10): which events get it, and
 * that it joins the tags of the decorated resolver, whatever that resolver is.
 */
@Tag("IDEM-01")
class IdempotencyTagResolverTest {
    private val student = TestIds.studentId(1)
    private val payloadTag = DcbTag.of(Tags.STUDENT, student.toString())
    private val resolver = IdempotencyTagResolver { setOf(payloadTag) }
    private val key = IdempotencyKey.random().toString()
    private val keyed = Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key)

    @Test
    fun `an event appended while a command with a key is handled is tagged with the key`() {
        resolveHandling(command(keyed)) shouldBe setOf(payloadTag, DcbTag.of(Tags.IDEMPOTENCY, key))
    }

    @Test
    fun `an event appended while a command without a key is handled gets no key tag`() {
        resolveHandling(command(Metadata.emptyInstance())) shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event appended while another event is handled never gets the key of that event`() {
        resolveHandling(event(keyed)) shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event appended in a unit of work that handles no message gets no key tag`() {
        inUnitOfWork { context -> resolver.resolve(event(), context) } shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event published without a unit of work gets no key tag even when its metadata holds a key`() {
        resolver.resolve(event(keyed), null) shouldBe setOf(payloadTag)
        resolver.resolve(event(keyed)) shouldBe setOf(payloadTag)
    }

    @Test
    fun `a decorated resolver that reads the unit of work receives it`() {
        val contextTag = DcbTag.of("handled", "RegisterStudent")
        val contextAware =
            object : TagResolver {
                override fun resolve(event: EventMessage): Set<DcbTag> = emptySet()

                override fun resolve(event: EventMessage, context: ProcessingContext?): Set<DcbTag> =
                    if (context == null) emptySet() else setOf(contextTag)
            }

        resolveHandling(command(keyed), IdempotencyTagResolver(contextAware)) shouldBe
            setOf(contextTag, DcbTag.of(Tags.IDEMPOTENCY, key))
    }

    private fun command(metadata: Metadata) =
        GenericCommandMessage(MessageType(RegisterStudent::class.java), RegisterStudent(student, StudentName.of("Ada")))
            .andMetadata(metadata)

    private fun event(metadata: Metadata = Metadata.emptyInstance()) =
        GenericEventMessage(MessageType(StudentRegistered::class.java), StudentRegistered(student, "Ada"), metadata)

    /** Resolves the tags of an event in a unit of work that handles [handled], the way the event store does. */
    private fun resolveHandling(handled: Message, tagResolver: TagResolver = resolver): Set<DcbTag> =
        inUnitOfWork { context ->
            tagResolver.resolve(event(), Message.addToContext(context, handled))
        }

    private fun inUnitOfWork(resolve: (ProcessingContext) -> Set<DcbTag>): Set<DcbTag> =
        SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
            .create()
            .executeWithResult { context -> CompletableFuture.completedFuture(resolve(context)) }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
```

**Block F, `EventTagsTest.kt`,** the last paragraph of the class KDoc:

```kotlin
 * The `idempotency` tag is not part of this table, because it comes from the command and not from the event (D-10):
 * `IdempotencyTagResolver` adds it, and `IdempotencyTagResolverTest` covers it. Both forms of `resolve` are checked
 * here for an event without a unit of work.
```

**Block G, the records.** ADR-0007, the end of the bullet **`KotlinTagResolver`** and a new last bullet of More
Information:

```markdown
  canonical TypeID. It is registered as the `TagResolver` component and tracked as UP-0004. It resolves the tags of the
  payload only; the tag of the idempotency key comes from a decorator that ADR-0021 describes.

- The update of 2026-12-26 (audit item T-89 of ADR-0029) changed no decision and no tag. `KotlinTagResolver` also
  added the tag of the idempotency key. That part moved to a class of its own (ADR-0021), so the workaround of UP-0004
  can be removed without touching the idempotency check.
```

ADR-0021, the bullet **The tag and the metadata**, two sentences of Confirmation and a new last bullet of More
Information:

```markdown
- **The tag and the metadata.** `IdempotencyTagResolver` decorates the tag resolver of the service, whichever that is
  (ADR-0007), and adds `idempotency=<key>` to every event that a keyed command appends. `IdempotencyMetadataProvider`
  stamps `idempotencyKey` and `commandFingerprint` into the metadata of those events. The tag is taken from a command
  message only, never from another message in the context, so an event handler that appends events does not inherit the
  key of the event it handles, and the diagnostics events published without a context carry no key.

  `CommandFingerprintTest`, `CommandOutcomesTest`, `IdempotencyTagResolverTest` and `IdempotencyKeyTest` pin the
  fingerprint, the outcome restoration for all four commands, the events that get the tag and the format of the key.

  `CommandServiceComponentTest` pins the wiring order of the interceptors and the tag decorator in the Spring context.

- The update of 2026-12-26 (audit item T-89 of ADR-0029) changed no decision and no tag. `KotlinTagResolver`, the
  workaround of UP-0004, used to add the tag of the key. `IdempotencyTagResolver` in the idempotency package adds it
  now, so that each of the two classes has one reason to change.
```

UP-0004, the end of the first paragraph of Removal criteria and the paragraph of How to verify removal:

```markdown
repository registers it itself, in place of `KotlinTagResolver`, which then goes as a whole. The idempotency tag (D-10)
is not part of the workaround: `IdempotencyTagResolver` decorates whichever resolver is registered and stays as it is.
The release notes or the resolver in the release show it. On 2026-12-08 the issue is assigned to the author and sits on
milestone "Release 5.5.0" (due 2027-01-14); which release carries the resolver depends on when the pull request merges.

With the new release, let `KotlinTagResolverTest` and `EventTagsTest` create the upstream resolver instead of
`KotlinTagResolver`, and run them. The tests of the TypeID tags pass with the upstream resolver, and both null tests
must pass as well: the upstream resolver yields no tag for a tagged property whose value is null and for a nullable
value-class property that holds null. A release whose resolver throws or emits a tag for either null case does not meet
the removal criteria yet. The test `Axon's own resolver tags the raw UUID...` is no signal, because the opt-in resolver
leaves `AnnotationBasedTagResolver` unchanged; it keeps passing and then shows why the upstream resolver is registered.
Then register the upstream resolver in `CommandServiceConfigurationEnhancer`, delete `KotlinTagResolver`, both markers
and the class pattern in `CoverageTiers`, and run `mise x -- ./gradlew :command-service:integrationTest`: the capture
and conflict tests still see their events through criteria built from the TypeIDs.
```

**Block H, the map.** The last two rows of the command-service box in ARCHITECTURE.md, each 77 characters wide:

```text
│  KotlinTagResolver · IdempotencyTagResolver · IdempotencyMetadataProvider │
│  DecisionReferenceProv. · wired by CommandServiceConfigurationEnhancer    │
```

Step 7 of the Primary Command Path begins:

```markdown
7. On commit, `KotlinTagResolver` tags each event from its `@EventTag` properties, and `IdempotencyTagResolver` around it adds the idempotency key of the command (`idempotency/IdempotencyTagResolver.kt`).
```

INTEGRATIONS.md, the end of the bullet about idempotency:

```markdown
  command's transaction so the key joins the append condition (ADR-0021); `idempotency/IdempotencyTagResolver.kt` adds
  that tag to every event of a keyed command, and `idempotency/IdempotencyMetadataProvider.kt` stamps key and
  fingerprint into event metadata.
```
</reference_code>

<rules_for_every_task>
- Run every command from the root of your own checkout. The one absolute path in this plan, the GSD tools in the main
  checkout, is there because a worktree has no GSD installation.
- Take the texts from the reference blocks. When one does not work as written, stop and report what you saw.
- No governed path is touched. When an edit seems to need one, stop and report.
- No suppression, no baseline, no disabled test, no `git stash`. Fix a finding at its cause.
- Never open, print or quote `.env` or another git-ignored file that can hold secrets.
- `mise x -- ./gradlew spotlessApply --console=plain` formats Kotlin and Markdown; read what it changed before you
  commit. Run it and `generateCatalogues` as two commands: Gradle refuses both in one.
- Do not run `./gradlew --stop`: it would stop the daemons of other lanes. Do not run Qodana: the orchestrator does.
- The SUMMARY, this plan, `.planning/STATE.md` and `.planning/ROADMAP.md` are the orchestrator's to commit.
</rules_for_every_task>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Give the idempotency tag its own decorator, from the enhancer to the stored event</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt, backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt, docs/catalogues/business-rules.md</files>
  <precondition>Docker runs (`docker info` succeeds), because the integration tests start Axon Server.</precondition>
  <read_first>
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt (whole file)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt (lines 1 to 120)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt (lines 25 to 95)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt (whole file)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt (lines 20 to 60)
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt (lines 1 to 60 and 210 to 235)
  </read_first>
  <behavior>
    - In a unit of work that handles a command with a key, the resolver returns the tags of the decorated resolver plus
      `idempotency=<key>`.
    - It adds nothing for a command without a key, for an event that is handled, for a unit of work without a message and
      for an event without a unit of work, even when the metadata of the event holds a key.
    - A decorated resolver that reads the unit of work receives it.
    - The `TagResolver` component of the Spring context is the decorator (new assertion, fails on the old code).
  </behavior>
  <action>
    Tests first. Create `IdempotencyTagResolverTest` from Block E. In `KotlinTagResolverTest` delete the five tests that
    carry the requirement IDEM-01, which Block E now holds, together with what only they used: the helpers
    `commandWith` and `resolveHandling`, the companion object with the timeout, the metadata parameter of `event`, and
    the unused imports, the alias `TestTag` among them. Every test of a payload stays unchanged. In
    `CommandServiceComponentTest` the test about the production tag resolver expects the class `IdempotencyTagResolver`
    instead of `KotlinTagResolver`. Change the KDoc of `EventTagsTest` as in Block F. Compile once: the only errors name
    the missing class.

    Now show what an unregistered decorator does. Create `IdempotencyTagResolver` from Block A (D-10) and reduce
    `KotlinTagResolver` as in Block B, but do not touch the enhancer yet. Run the unit and component suites with
    `mise x -- ./gradlew :command-service:test :command-service:componentTest --continue --console=plain`. Planning saw
    nine unit tests fail (seven of `IdempotencyTest`, and one each of `DecisionRecordCoreTest` and
    `DecisionReferenceTest`) and two component tests (the wiring test, and the one in which a resent registration appends
    once). Keep the list of failures for the SUMMARY. It is the proof that a missing registration cannot pass unnoticed.

    Then register the decorator and change the KDoc of the enhancer as in Block C, and the two mentions in
    `IdempotencyInterceptor` as in Block D. Keep the marker of UP-0004 above the registration of `KotlinTagResolver`.
    Both suites pass.

    Run spotlessApply, and after it
    `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`. In `docs/catalogues/business-rules.md`
    the row of IDEM-01 gains the six tests; the other changed lines are only padding of the table.

    Run the verify commands, then commit everything in one commit, because the new test does not compile without the new
    class: `refactor(command-service): give the idempotency tag a decorator of its own`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain</automated>
    <automated>! grep -qiE 'idempoten|MetadataKeys|CommandMessage|ProcessingContext' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt # [HEAD=present EXPECT==absent]</automated>
  </verify>
  <done>The full check of the command service passes on a real Axon Server, with the same number of tests as before plus
  one. `KotlinTagResolver` has one `resolve` and no word about commands or keys. The SUMMARY lists the failures seen
  while the decorator was not registered. One commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 2: Let the decisions and the upstream record describe the two units</name>
  <files>docs/adr/0007-kotlin-ids-tags-and-serialization.md, docs/adr/0021-idempotency-keys-inside-the-decision.md, docs/upstream/0004-tag-resolver-value-classes.md</files>
  <read_first>
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md (lines 1 to 70 and 135 to the end)
    - docs/adr/0021-idempotency-keys-inside-the-decision.md (lines 1 to 8, 90 to 145 and 180 to the end)
    - docs/upstream/0004-tag-resolver-value-classes.md (lines 1 to 112)
  </read_first>
  <action>
    Make the edits of Block G in the three files. Set the `date` in the front matter of both ADRs to 2026-12-26; the
    `updated` field of UP-0004 already holds that date, so set it only when it does not. No decision changes: ADR-0021
    keeps the rule that a keyed command tags its events (D-10), and ADR-0007 keeps the rule for payload tags.

    Do not write the id of this quick task into the three files: its last three letters look like a typo to the spelling
    gate, whose configuration is governed. The update bullets cite the audit item T-89 instead.

    Read the Workaround section of UP-0004 once more against the code. It speaks of payload tags and of the registration
    in the enhancer, so planning found nothing to change there.

    Run spotlessApply and the verify commands, then commit:
    `docs(adr): describe the idempotency tag and the value-class workaround as two units`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig</automated>
  </verify>
  <done>ADR-0021 names `IdempotencyTagResolver` as the class that adds the key and its test as the proof, ADR-0007 says
  that `KotlinTagResolver` resolves the payload only, and UP-0004 tells the reader to delete the whole class. The checks
  pass and one commit holds the three files.</done>
</task>

<task type="auto">
  <name>Task 3: Bring in main, update the map and CLAUDE.md, and close the todo</name>
  <files>.planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/INTEGRATIONS.md, .claude/CLAUDE.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md, .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md, .planning/todos/pending/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md, .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md</files>
  <precondition>Tasks 1 and 2 are committed and `git status --short` shows nothing but planning files of the orchestrator.</precondition>
  <read_first>
    - .claude/skills/write-codebase-map/SKILL.md
    - .planning/codebase/ARCHITECTURE.md (lines 8 to 75 and 134 to 150)
    - .planning/codebase/INTEGRATIONS.md (lines 24 to 40)
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md (units G4 to G6)
    - .planning/todos/completed/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md (the form of a closed todo)
  </read_first>
  <action>
    First bring in main. The branch starts at 53ccc6fe, and other lanes may have merged since. Run
    `git fetch origin main`, then `git log --oneline HEAD..origin/main`. When it lists commits, run
    `git merge --no-edit origin/main`. In a conflict in `.claude/CLAUDE.md` take the version of main; the file is
    generated again below. Stop and report any other conflict.

    Then the map. Find every place by its text, not by the line numbers of this plan, which planning took before the
    merge.
    - ARCHITECTURE.md: the diagram rows and step 7 as in Block H. In the component table the row of the enhancer names
      `KotlinTagResolver` and its decorator `IdempotencyTagResolver`; the row of `KotlinTagResolver` loses its sentence
      about the key; the row of `IdempotencyMetadataProvider` starts with `IdempotencyTagResolver` and the sentence "Add
      `idempotency=<key>` to every event appended in a keyed command, whatever tag resolver is registered."
    - INTEGRATIONS.md: the bullet as in Block H.
    - CONCERNS.md: the problem of the uncached reflection names `KotlinTagResolver.resolve`, the function that now holds
      the code.

    The files grew or shrank, so follow each citation with a line number to the line it means. In planning the enhancer
    lines moved like this: 89-91 to 91-93, 92 to 94, 105 to 109, 115 to 119, 143-146 to 147-150, 147 to 151, 173-216 to
    177-220 and 191-206 to 195-210. In `KotlinTagResolver.kt` 49 became 37 and 73-125 became 48-96. The citations stand
    in ARCHITECTURE.md, in CONCERNS.md and in two pending todos: "Move ConflictRetryExecutor into the command.retry
    package" (138-141 to 142-145 and 173 to 177, in the front matter and in the text) and "Remove the workarounds of
    UP-0018, UP-0021 and UP-0026" (145 to 149).

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`. In
    planning three rows of the component table changed. Never edit a generated section by hand.

    In the work plan mark unit G5 as done in the form of G6: "— done on 2026-12-26: quick task 261226-uou", and say in
    one sentence that a decorator in `command.idempotency` adds the key and `KotlinTagResolver` keeps the payload tags.

    Close the todo with the GSD verb, from the root of your checkout:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md`.
    It moves the file from `pending` to `completed` in the checkout it runs in and writes `completed` and `status` into
    the front matter; do neither by hand. Then add a section Outcome at the end of the moved file, below Problem and
    Solution. It starts "Closed in quick task 261226-uou on 2026-12-26.", with the date that the verb wrote, and says
    which class adds the key, that UP-0004 can now be removed by deleting `KotlinTagResolver`, and which tests fail when
    the decorator is not registered. The verb stages nothing, so stage both paths with `git add`, the deleted one in
    `pending` and the new one in `completed`; `git status --short` then shows one rename.

    Run spotlessApply. Commit as `docs(planning): record the two tag resolvers in the map and close the todo`, then run
    the verify commands on the committed tree. Run the first one also when nothing was merged: it is quick when its
    inputs did not change. The lint takes several minutes, so give it a timeout of 1800000 ms. Fix a finding at its
    cause, commit, and repeat the command.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs checkUpstreamRecords spotlessCheck --console=plain</automated>
    <automated>test ! -e .planning/todos/pending/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md && grep -q '^status: completed$' .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The branch contains origin/main. The map, the generated CLAUDE.md and the work plan name both resolvers with
  their own job, and each line citation of the two changed files points to the line it means. The todo lies in
  `completed` with its outcome. Every verify command exits 0 on the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| command dispatcher -> command service | The idempotency key arrives as metadata of a command and becomes a tag of the stored events |
| command service -> event store | The tags of an event decide which later decisions find it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-uou-01 | Tampering | `CommandServiceConfigurationEnhancer`, a missing decorator leaves events without the key, so a resent command changes state twice and no error shows | high | mitigate | The wiring assertion of `CommandServiceComponentTest`, seven tests of `IdempotencyTest` and the resend on a real Axon Server; Task 1 shows them failing without the registration |
| T-uou-02 | Spoofing | `IdempotencyTagResolver`, an event takes the key of a message that is not the handled command | medium | mitigate | The key is read from a `CommandMessage` in the unit of work only; tests for a handled event, no message, no unit of work and a key in the metadata of the event |
| T-uou-03 | Tampering | Axon's cache of tags in the unit of work, a cached set with or without the key | low | mitigate | The key is added outside the delegate on every call and to a copy; `IdempotencyTest` checks the tag on the appended events |
| T-uou-04 | Information Disclosure | Decision records, a key tag on a diagnostic event | medium | mitigate | They are published without a unit of work; `DecisionReferenceTest` checks that they carry no idempotency tag |
| T-uou-05 | Tampering | The format of the key | low | accept | Unchanged: `IdempotencyInterceptor` refuses a missing or malformed key before anything is appended |
| T-uou-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The unit and component suites fail while the decorator is not registered and pass when it is (Task 1).
- The unit, component and integration tests of idempotency, tags and decision records pass; apart from the five moved
  tests and the wiring assertion no test changes (Task 1).
- The ADR, upstream, architecture and link checks pass (Task 2).
- `scripts/lint.sh` passes on the committed tree, with the `claude-md` step that compares CLAUDE.md with its sources
  (Task 3). The orchestrator runs Qodana.
</verification>

<success_criteria>
- `KotlinTagResolver` can be deleted by registering another resolver in its place; nothing in `command.idempotency`
  names it.
- One class of `command.idempotency` adds `idempotency=<key>`, and the same events carry the same tags as before.
- Forgetting to register that class fails the build.
- The marker, the two ADRs, UP-0004, the map and CLAUDE.md say so, and the todo is completed.
</success_criteria>

<output>
Create `.planning/quick/261226-uou-split-the-idempotency-tag-out-of-kotlint/261226-uou-SUMMARY.md` when done. It holds
the failures seen without the registration, the result of each verify command, whether origin/main was merged, and every
deviation from this plan. The orchestrator commits it.
</output>
