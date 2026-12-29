---
phase: quick-261229-smw
verified: 2026-12-29T15:12:33Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/spike-findings-axon5-dcb-courses/SKILL.md"
  - ".claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-PLAN.md"
  - ".planning/quick/261229-smw-split-the-tag-and-entity-workarounds-out/261229-smw-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt"
  - "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
  - "docs/adr/0021-idempotency-keys-inside-the-decision.md"
  - "docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
  - "docs/event-model/register-student.md"
covered_digest: "v4:sha256:1da776d8d467859c91b1b12d884714a2a5e0bc32c936ce965641b9c579086ede"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261229-smw: Verification Report

**Goal:** ADR-0007 keeps the entity IDs, the tag keys and their serialization, and the new ADR-0056 owns the workarounds
for Axon Framework with event tags and entities in Kotlin. No decision changed, no fact of the old ADR-0007 is lost or
stands in both records, and every citation names the record that owns what it means.

**Verified:** 2026-12-29T15:12:33Z at commit `9d2af8d7`, which holds `origin/main` `fefb906d`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth (plan must_haves) | Status | Evidence |
|---|-------------------------|--------|----------|
| 1 | The three workarounds have one owner, ADR-0056, which names UP-0004 and UP-0005 and says when it becomes deprecated | VERIFIED | ADR-0056 holds the bullets `KotlinTagResolver`, Entities register with `UUID` and `axon-kotlin`, links both records and states the deprecation in More Information |
| 2 | ADR-0007 holds the ID codec, the ID classes, the tag keys and the Jackson serialization, and its title names no workaround | VERIFIED | Read whole: sections TypeID codec and ID classes, Tag keys, Serialization; the title is "Entity IDs are TypeID value classes, serialized by one shared Jackson module" |
| 3 | Every sentence of the old ADR-0007 stands word for word in one record, except the four that the plan lists | VERIFIED | Own sentence comparison, not the plan's script: of 96 units, exactly the title, the "Three places" sentence, the heading "Tags and entity IDs" and the "The short `KotlinTagResolver`" sentence are in neither record; no old sentence stands in both (only the six MADR section headings do) |
| 4 | Every live citation of ADR-0007 names the record that holds what it cites | VERIFIED | `git grep` over the tracked tree outside `.planning/quick`; see the table below |
| 5 | The map, the generated sections of `.claude/CLAUDE.md` and the spike reference say what `KotlinTagResolver` does today and name the check of the tag text | VERIFIED | The map row agrees with `resolve` in the class; `claude-md` reports 7 sections equal to the generator; `EventTagValueArchitectureTest` is named in CONVENTIONS, ARCHITECTURE and ADR-0007 |
| 6 | The todo lies in completed with its outcome, and unit F4 is marked done | VERIFIED | `status: completed`, section Outcome; the F4 line of the work plan reads "done on 2026-12-29: quick task 261229-smw" |

**Score:** 6/6 truths verified (0 present, behavior-unverified). No truth asserts runtime behaviour.

### Sentences of ADR-0056 against their sources

| Claim | Checked against | Result |
|-------|-----------------|--------|
| Axon reads both properties through Java reflection and gets the unboxed `UUID` | UP-0004 Symptom, UP-0005 Root cause, spike points 3 and 7 | holds |
| A command with a key of several values has no `@TargetEntityId`; a resolver of the project builds the key | the command contracts (only `RegisterStudent` has the annotation) and the resolvers in the create, subscribe and unsubscribe slices | holds |
| Axon ignores the `?` of a nullable entity parameter without `axon-kotlin` | spike point 8 | holds |
| The options, and "ADR-0007 listed no options for this part" | spike Results and Considered Options of the old ADR-0007 | holds |
| `KotlinTagResolver` boxes through `kotlin-reflect`, is registered as `TagResolver`, resolves payload tags only | the class, `CommandServiceConfigurationEnhancer.kt:96-98` | holds |
| Collection and null rules stand in section Workaround of UP-0004 | UP-0004 | holds |
| Entity registered with `UUID`, tracked as UP-0005 | `RegisterStudentSlice.kt` (`@EventSourced(idType = UUID::class)`), UP-0005 | holds |
| `axon-kotlin` on the command service | `backend/command-service/build.gradle.kts:25` | holds |
| `KotlinTagResolverTest` asserts the TypeID text, the raw UUID of Axon's resolver, collection and null tags | the test cases | holds |
| First recorded in ADR-0007 on 2026-11-23; upstream issues 5328 and 3761 | the first version of ADR-0007 (`9ae2d94b`), UP-0004, UP-0005 | holds |

### Citations of ADR-0007 and ADR-0056

| Place | What it means | Owner | Result |
|-------|---------------|-------|--------|
| ADR-0021, The tag and the metadata | the tag resolver of the service | ADR-0056 | correct |
| `register-student.md` | the ID text; link text equals the new heading | ADR-0007 | correct |
| CONVENTIONS, marker of UP-0005; ARCHITECTURE, row `KotlinTagResolver` | the workarounds | ADR-0056 | correct |
| Spike reference: steps 3 and 6, three bullets of What to Avoid | resolver, entity registration, `axon-kotlin` | ADR-0056 | each named bullet exists |
| Spike reference: codec, ID class, generator, Jackson, sealed results, library | ADR-0007 subjects | ADR-0007 | correct |
| Spike reference: Requirements, step 7; `SKILL.md` table | both | both | correct |
| ADR-0022, ADR-0023, ADR-0025, ADR-0026, ADR-0042 | Jackson wiring, tag keys and text, UUIDv7 IDs, "entity IDs, their tags and the serialization" | ADR-0007 | still true |
| PROJECT, REQUIREMENTS, business-rules, tooling, CONVENTIONS entity IDs, ARCHITECTURE `CoursesJsonModule`, CLAUDE.md, KDoc of `EventTagValueArchitectureTest` | IDs, their text, serialization | ADR-0007 | still true |
| Roadmap, retrospective, STATE history, notes, phases, todos, debug records, test data | history or fixtures | not live | unchanged |

No file in `docs/upstream/` cites ADR-0007, and no other branch holds another ADR-0056.

### Required Artifacts and Key Links

`verify.artifacts`: 4 of 4 passed. `verify.key-links`: 4 of 4 verified. Data-flow trace does not apply to records.

### Checks Run

| Command | Result |
|---------|--------|
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck --no-watch-fs --console=plain` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh typos vale editorconfig link-cycles link-anchors claude-tracking skill-mapping claude-md claude-md-citations` | 9 of 9 steps passed; five Vale warnings in files the task did not touch |

No Kotlin or Gradle source changed. The architecture suites and Qodana were not run, as the task asked.

### Review questions of ADR-0029, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 direction | 4 name | 5 place |
|----------|-----------|-------------|-------------|--------|---------|
| ADR-0056 | yes | yes, see info 1 | yes (records cite reasons) | yes | yes, `docs/adr/` |
| ADR-0007 | yes | yes | yes | yes, see info 3 | yes |
| ADR-0021, register-student page (one citation each) | unchanged | yes | yes | yes | yes |
| Spike findings skill | yes | see info 4 | yes, `link-cycles` and `claude-md-citations` pass | yes | yes |
| ARCHITECTURE, CONVENTIONS, CONCERNS (changed lines and the whole purpose) | yes | yes | yes | yes | yes |

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| DOC-03: ADRs record every significant decision | SATISFIED | The decisions on the workarounds stand in ADR-0056, with options and reasons |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in the added lines.

### Observations (information, no gap)

1. The Context of ADR-0056 restates two facts of ADR-0007 in its own words: an ID is a value class over a `UUID`, and its
   `toString()` is the TypeID, with the same example. It cites ADR-0007 and repeats no decision, so the record can be
   read alone. A strict reading of "no fact stands in both records" would count it.
2. The consequence "tag values and criteria are produced from the same `toString()`" moved to ADR-0056. The fact stays
   true after Axon fixes the defects, so whoever deprecates ADR-0056 has to decide whether ADR-0007 takes it back.
3. The title of ADR-0007 names the IDs and their serialization, not the tag keys, which the record also holds. The file
   name still says "tags". The plan chose this; the author judges it.
4. The last Constraints bullet of the spike reference still calls the two defects "Upstream-record candidates", although
   they are UP-0004 and UP-0005. The text is older than this task.

### Left for the orchestrator

`.planning/STATE.md:194` still lists the todo as pending and links its old path, which no longer exists. The plan and
the SUMMARY leave that line to the orchestrator; it has to change before the pull request.

### Human Verification Required

None. No check judges whether the two records read clearly; the author does that when approving the pull request.

---

_Verified: 2026-12-29T15:12:33Z_
_Verifier: Claude (gsd-verifier)_
