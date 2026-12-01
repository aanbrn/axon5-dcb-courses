---
phase: quick-261126-lvr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0014-entity-creator-without-events.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
  - .planning/phases/03-command-walking-skeleton/03-CONTEXT.md
  - .planning/phases/03-command-walking-skeleton/03-RESEARCH.md
  - .planning/phases/03-command-walking-skeleton/03-PATTERNS.md
  - .planning/phases/03-command-walking-skeleton/03-08-PLAN.md
  - .planning/phases/03-command-walking-skeleton/03-12-PLAN.md
  - .planning/phases/03-command-walking-skeleton/03-25-PLAN.md
  - .planning/STATE.md
autonomous: true
requirements: [UPS-01, UPS-02, UPS-03]

estimate:
  tokens: 70000
  raw_tokens: 70000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "D-26 in 03-CONTEXT.md prescribes `@ForcedEntityCreator` as the only creator of every decision model (no payload; an `@InjectEntityId` parameter is allowed) and cites 03-01-SUMMARY deviation 1 and UP-0014"
    - "docs/upstream/0014-entity-creator-without-events.md records that in Axon Framework 5.4.2 a plain `@EntityCreator` without a payload yields no entity when no event exists, contrary to the `EntityCreator` Javadoc, with source links at tag `axon-5.4.2`, status `reported` through AxonIQ/AxonFramework#5124 and `workaround: true`; `checkUpstreamRecords` passes"
    - "RegisterStudentSlice.kt carries exactly one `UPSTREAM: UP-0014` marker next to its `@ForcedEntityCreator`, so the record and the code point at each other (ADR-0013)"
    - "03-RESEARCH.md (Pattern 2 code sample and first key point, the COURSE-01 row, Pitfall 3, the primary source list) and 03-PATTERNS.md prescribe `@ForcedEntityCreator`; no passage of either file prescribes the plain creator"
    - "Plans 03-08 and 03-12 prescribe a forced identifier-based creator for CourseCreationDecision, SubscriptionDecision and EnrolmentDecision, each with an UP-0014 marker and a bullet in the record, and list the record in their files"
    - "Plan 03-25's Qodana probe truth, fallback entry points and probe step name `@ForcedEntityCreator`"
    - "STATE.md Pending Todos no longer holds the wave-3 creator todo and still holds the wave-4 Qodana Spring todo; no SUMMARY file and no executed plan (03-01 to 03-06) changes"
  artifacts:
    - path: docs/upstream/0014-entity-creator-without-events.md
      provides: "The upstream record of the stale EntityCreator Javadoc and the forced-creator workaround"
      contains: 'id: "UP-0014"'
    - path: backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
      provides: "The first marked workaround site"
      contains: "UPSTREAM: UP-0014"
    - path: .planning/phases/03-command-walking-skeleton/03-CONTEXT.md
      provides: "D-26 amended with the creator rule"
      contains: "@ForcedEntityCreator"
    - path: .planning/phases/03-command-walking-skeleton/03-RESEARCH.md
      provides: "Pattern 2 and Pitfall 3 corrected"
      contains: "@ForcedEntityCreator constructor()"
    - path: .planning/phases/03-command-walking-skeleton/03-PATTERNS.md
      provides: "Slice target shape corrected"
      contains: "@ForcedEntityCreator constructor()"
    - path: .planning/phases/03-command-walking-skeleton/03-08-PLAN.md
      provides: "Create-course decision model with the forced creator"
      contains: "@ForcedEntityCreator constructor(@InjectEntityId private val key: NewCourseKey)"
    - path: .planning/phases/03-command-walking-skeleton/03-12-PLAN.md
      provides: "Subscribe and unsubscribe decision models with the forced creator"
      contains: "@ForcedEntityCreator constructor(@InjectEntityId private val id: SubscriptionId)"
    - path: .planning/phases/03-command-walking-skeleton/03-25-PLAN.md
      provides: "Qodana probe annotation list with the forced creator"
      contains: "@ForcedEntityCreator"
    - path: .planning/STATE.md
      provides: "Pending Todos without the resolved creator todo"
      contains: "[Phase 3, before wave 4]"
  key_links:
    - from: docs/upstream/0014-entity-creator-without-events.md
      to: backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
      via: "checkUpstreamRecords: a record with `workaround: true` needs at least one `UPSTREAM: UP-0014` marker, and every marker needs the record"
    - from: .planning/phases/03-command-walking-skeleton/03-CONTEXT.md
      to: .planning/phases/03-command-walking-skeleton/03-12-PLAN.md
      via: "Plans 03-08 and 03-12 cite \"D-26 as amended\" where they prescribe the forced creator"
    - from: .planning/phases/03-command-walking-skeleton/03-12-PLAN.md
      to: docs/upstream/0014-entity-creator-without-events.md
      via: "Each slice that plans 03-08 and 03-12 create adds its marker and a Workaround bullet to UP-0014"
---

<objective>
Close the STATE.md pending todo "[Phase 3, before wave 3]": every place in the not-yet-executed Phase 3 artifacts that
prescribes the plain creator for a decision model moves to `@ForcedEntityCreator`, and the defect gets an upstream record.

Plan 03-01 found that in Axon Framework 5.4.2 a plain `@EntityCreator` without a payload yields no entity when no event
exists: the handler fails with `EntityNotFoundException`. `@ForcedEntityCreator` initialises the model, and the append
still carries a condition with a non-null consistency marker (03-01-SUMMARY, deviation 1). Wave 3 (plan 03-08) creates the
next decision model, so the plans must be corrected before it runs.

Purpose: the remaining slices are built right on the first try, and the workaround is findable and removable under
ADR-0013 (UPS-01, UPS-02). The upstream draft is prepared but not published (UPS-03).
Output: UP-0014 with its marker in `RegisterStudentSlice.kt`; amended D-26, 03-RESEARCH.md, 03-PATTERNS.md and plans
03-08, 03-12 and 03-25; the todo removed from STATE.md.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/templates/upstream-record.md
@docs/templates/upstream-issue.md
@docs/upstream/0003-remote-conflict-classification.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt

## Live observations made at planning time (2026-11-26, HEAD f349a66)

The edit scope below comes from `grep -rn EntityCreator .planning/phases/03-command-walking-skeleton/` and the other reads
listed here, not from STATE.md.

Mentions of the creator in Phase 3 artifacts, with what this plan does about each:

| File | Line(s) at f349a66 | What it says | Action |
|------|--------------------|--------------|--------|
| 03-CONTEXT.md | D-26 (line 167-172) | No creator named | Task 1: add the creator rule |
| 03-RESEARCH.md | 256 | COURSE-01 row prescribes the plain creator without a payload | Task 2 |
| 03-RESEARCH.md | 589, 591 | Pattern 2 code sample: source comment and `SubscriptionDecision` class header | Task 2 |
| 03-RESEARCH.md | 616-620 | Pattern 2 first key point: quotes the `EntityCreator` Javadoc ("always initialize") | Task 2 |
| 03-RESEARCH.md | 914, 918 | Pitfall 3 "What goes wrong" and "How to avoid" | Task 2 |
| 03-RESEARCH.md | 1215 | Primary sources list (`EntityCreator`) | Task 2 |
| 03-PATTERNS.md | 309, 315-316 | Slice target shape and the excerpt sources | Task 2 |
| 03-08-PLAN.md | 131, 144 | read_first bullet on the creator Javadoc; `CourseCreationDecision` header | Task 3 |
| 03-12-PLAN.md | 113, 150 | `SubscriptionDecision` and `EnrolmentDecision` headers | Task 3 |
| 03-25-PLAN.md | 35, 140, 141 | Probe truth (annotation list); fallback entry points; probe step | Task 3 |
| 03-01-PLAN.md | 40, 83, 137 | Executed plan | Not touched: 03-01 is executed, and its SUMMARY records the deviation |
| 03-01-SUMMARY.md | several | Deviation 1 | Not touched: SUMMARY of an executed plan |

Outside Phase 3, and not touched: `.planning/research/ARCHITECTURE.md` (lines 104 and 140) and
`.planning/research/PITFALLS.md` (lines 88, 275 and 333) are the pre-roadmap research snapshot, which Phase 3 research
supersedes. The spike sources under `.planning/spikes/` and `.claude/skills/spike-findings-axon5-dcb-courses/sources/`
are evidence of the spikes as they ran. `.claude/skills/dynamic-consistency-boundaries/` is a pinned vendored copy of an
upstream skill (ADR-0014).

Evidence for the record (re-check each item in Task 1):

- `EntityCreator.java` in `axon-eventsourcing-5.4.2-sources.jar` (Gradle cache, and on GitHub at tag `axon-5.4.2`, path
  `eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/EntityCreator.java`, verified with
  `gh api`), lines 51-53: "Secondly, a constructor or factory method can define no payload. It can still define the
  identifier as an argument. This will always initialize the entity, even if no events are found in the stream. This is
  useful for entities that are created without an origin event, such as those with a dynamic boundary."
- `AnnotationBasedEventSourcedEntityFactory.java` line 392:
  `if (noOp || (!forced && isNoArgOrIdBasedCreatorWithoutFirstEvent(firstEventMessage))) {` followed by `return null;`.
  This branch is what 03-01 hit.
- `ForcedEntityCreator.java` (`@since 5.3.1`): line 36 says the forced variant makes a no-argument creator "always create
  the entity". Lines 92-94 give the precedence rule: among creators that take no event, the one with the most parameters
  is selected, so a plain identifier-based creator takes precedence over a forced no-argument one. Lines 96-97 note
  that forced creation "is viewed as an aggregate-centric solution".
- AF 5.4 reference guide, page "Entity Creator"
  (`https://docs.axoniq.io/axon-framework-reference/5.4/commands/entities/entity-creator/`). For the no-argument creator
  it says only "Axon invokes this constructor to create the initial instance, then replays all events to rebuild state".
  It does not cover the case with no events and does not mention `@ForcedEntityCreator`.
- Upstream PR AxonIQ/AxonFramework#5124 "Make no-arg and id-based @EntityCreator always create and deprecate
  @ForcedEntityCreator": open draft by a community contributor, opened 2026-10-07, milestone "Release 5.5.0", labels
  "Type: Feature" and "Priority 2: Should". It is stacked on #4948 (base branch `entity-creator-null-support`) and its
  body starts with "TO DISCUSS LATER". Its description says that since 5.3.0 such creators return `null` without a first
  event, as observed. The PR would restore always-create and deprecate `@ForcedEntityCreator` for removal. It does not
  modify `EntityCreator.java`.
- The documentation contradicts the behaviour, so the condition of the todo ("add an upstream record if the behaviour
  contradicts the AF5 documentation") holds and the record is created.

## Decisions taken in this plan (Claude's discretion, reversible)

- **`workaround: true`, status `reported`.** Without the defect the project would use the documented plain creator, and
  upstream intends to restore it (#5124), so `@ForcedEntityCreator` is a workaround that becomes removable. Removal is
  also forced: once a release deprecates `@ForcedEntityCreator`, `allWarningsAsErrors` fails the bump. ADR-0013 allows
  `reported` through an existing upstream issue or pull request, with its opening date. If upstream keeps the 5.3
  behaviour and fixes the Javadoc instead, the record becomes `wont-fix` and the markers stay, as ADR-0013 (D-45) says.
- **Marker placement.** The workaround is the annotation on the creator in the class header, so the marker comment sits on
  its own line directly above `@EventSourced`, in the style of the existing UP-0005 comment in the same file.
- **Record file name** `docs/upstream/0014-entity-creator-without-events.md` (UP-0013 is the highest existing number).
  Plans 03-08 and 03-12 refer to this exact path.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Amend D-26, record UP-0014 and mark the shipped forced creator</name>
  <files>.planning/phases/03-command-walking-skeleton/03-CONTEXT.md, docs/upstream/0014-entity-creator-without-events.md, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt</files>
  <read_first>
    - .planning/phases/03-command-walking-skeleton/03-CONTEXT.md lines 160-180 (D-26 and its neighbours, for the bullet form)
    - .planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md section "Deviations from Plan", item 1
    - docs/templates/upstream-record.md (front matter keys, lifecycle, marker rules, required sections)
    - docs/upstream/0003-remote-conflict-classification.md (tone, link style with reference links, draft block layout)
    - docs/adr/0013-upstream-records-and-workaround-markers.md sections "Records and markers" and "Publication (UPS-03)"
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt lines 22-36 (KDoc and the UP-0005 marker comment)
  </read_first>
  <action>
This task links the decision, the record, the code marker and the build check from end to end. Implements D-26 as
amended. Keep every Markdown line at 120 columns or fewer. Prettier runs with `proseWrap: preserve`, so wrap the lines
by hand the way the surrounding text is wrapped.

1. Re-check the evidence listed in the context section. Use `gh api` on
   `repos/AxonIQ/AxonFramework/contents/<path>?ref=axon-5.4.2`, decode `.content`, and confirm the cited line numbers of
   `EntityCreator.java` (51-53), `AnnotationBasedEventSourcedEntityFactory.java` (392) and `ForcedEntityCreator.java`
   (36, 92-97). The paths are under `eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/`.
   Run `gh pr view 5124 --repo AxonIQ/AxonFramework --json state,isDraft,milestone,createdAt,updatedAt` and fetch the
   reference guide page with WebFetch.
   - If `gh` or the network is unavailable, read the same files from `axon-eventsourcing-5.4.2-sources.jar` under
     `~/.gradle/caches/modules-2/files-2.1/org.axonframework/axon-eventsourcing/5.4.2/` with `unzip -p`. Use the
     planning-time observations for the PR and the guide, and say so in the SUMMARY.
   - If a line number differs, cite the observed one.
   - If the PR has been merged or closed by now, record the observed state in the record.
   - Only if the `EntityCreator` Javadoc no longer says that a creator without a payload always initialises the entity:
     stop and report, because the premise of the record would be gone. This cannot happen on the immutable 5.4.2
     sources.
2. D-26 in `03-CONTEXT.md`: append to the D-26 bullet, in its 2-space continuation indent, a bold
   "**Creator (amended 2026-11-26 after plan 03-01):**" sentence. Content:
   - The decision model's only creator is a `@ForcedEntityCreator` constructor without a payload. An `@InjectEntityId`
     parameter is allowed. No second creator exists, because a plain identifier-based creator would take precedence.
   - The line above `@EventSourced` carries a `// UPSTREAM: UP-0014` marker comment.
   - Why: in Axon Framework 5.4.2 a plain `@EntityCreator` without a payload yields no entity when no event exists, so the
     handler fails with `EntityNotFoundException`, although its Javadoc says otherwise. Cite 03-01-SUMMARY deviation 1
     and `docs/upstream/0014-entity-creator-without-events.md`.
   - Forced creation keeps the sourcing, so the append still carries a condition with a non-null consistency marker
     (RESEARCH Pitfall 3).
   Change nothing else in the file.
3. Create `docs/upstream/0014-entity-creator-without-events.md` from `docs/templates/upstream-record.md`, deleting the
   template comment. The title is
   "# UP-0014: A plain `@EntityCreator` without a payload yields no entity when no event exists, contrary to its Javadoc".
   Front matter:
   - `id: "UP-0014"`, `product: "axon"` (the catalog version key), `product-version: "5.4.2"`
   - `status: "reported"`, `workaround: true`
   - `upstream: ["https://github.com/AxonIQ/AxonFramework/pull/5124"]`, `reported: "2026-10-07"` (the PR's opening
     date, ADR-0013), `updated:` today's date (`date +%F`)

   Sections:
   - **Symptom**
     - Observed in plan 03-01 with Axon Framework 5.4.2, Axoniq Framework 5.4.2 and Axon Server 2026.1.8: a
       `@CommandHandler` outside the entity with a non-null `@InjectEntity` of an `@EventSourced` model whose creator is
       a plain no-argument `@EntityCreator`. The first registration of a student fails with
       `EntityNotFoundException: No entity found for identifier [...]`.
     - Impact: every DCB decision model in this repository must be sourced, and must exist, even before its first event,
       because the append condition comes from that sourcing.
   - **Minimal reproduction**
     - Numbered steps: an entity with a plain no-argument creator and one `@EventSourcingHandler`; a handler outside
       the entity injecting it non-null; send a command for an identifier with no events; observe the exception.
     - Swap in `@ForcedEntityCreator`: the handler then runs on the default instance. In this repository
       `RegisterStudentIntegrationTest` proves that the append still carries a non-null consistency marker.
   - **Root cause**
     - The factory line 392 branch: a no-argument or identifier-only creator that is not forced returns `null` without a
       first event.
     - The `EntityCreator` Javadoc lines 51-53 promise the opposite. Quote them.
     - The `ForcedEntityCreator` Javadoc (since 5.3.1) describes the real rule and the precedence rule. Note its remark
       that forced creation is "aggregate-centric", although a DCB decision model is exactly the dynamic-boundary case
       that the `EntityCreator` Javadoc names.
     - The reference guide page does not cover the case with no events and does not mention the forced variant.
     - #5124 dates the change to 5.3.0.
     - Use reference-style links to the three source files at tag `axon-5.4.2`, with line anchors, and to the guide page.
   - **Workaround**
     - Each decision model's only creator is a `@ForcedEntityCreator` constructor without a payload (an
       `@InjectEntityId` parameter is allowed), marked as below.
     - One bullet per marker location. Today that is only
       `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt`.
     - One sentence saying that plans 03-08 and 03-12 add the bullets for the create-course, subscribe and unsubscribe
       slices.
   - **Removal criteria**
     - An Axon Framework release in which a no-argument and an identifier-based `@EntityCreator` create the entity
       without events (#5124, milestone 5.5.0 at the time of writing), shown by its release notes or the changed factory.
     - Such a release deprecates `@ForcedEntityCreator`, so `allWarningsAsErrors` fails the dependency bump until the
       markers are worked off.
     - If upstream instead keeps the behaviour and fixes the Javadoc, the record becomes `wont-fix` and the markers stay.
   - **How to verify removal**
     - Replace `@ForcedEntityCreator` with `@EntityCreator` in every marked file and delete the markers.
     - Run `mise x -- ./gradlew :command-service:test :command-service:integrationTest --console=plain`: first
       registrations, creations and subscriptions still succeed, and the consistency-marker assertion of
       `RegisterStudentIntegrationTest` still holds.
   - **Upstream issue draft**
     - Target: a comment on AxonIQ/AxonFramework#5124, or a documentation issue if that PR is closed unmerged.
     - A verbatim publishable block in the form of `docs/templates/upstream-issue.md`, shortened for a comment. It
       contains:
       - the versions;
       - the observation;
       - the Javadoc lines that still promise always-initialise in 5.3.x to 5.4.2;
       - the DCB use case (a decision model sourced by criteria before its first event, which the forced Javadoc calls
         aggregate-centric);
       - support for #5124;
       - a request to correct the `EntityCreator` Javadoc and the reference guide in a 5.4.x patch if #5124 does not
         land there.
     - A status line: "Not published; waits for the author's approval (UPS-03)."
     - The draft must contain no tokens, no home-directory paths and no e-mail addresses.

   Do not publish, comment, react or open anything upstream. UPS-03 requires the author's approval first.
4. `RegisterStudentSlice.kt`: directly above `@EventSourced(idType = UUID::class)` and below the existing UP-0005 comment,
   add a line comment starting with `// UPSTREAM: UP-0014`. It says, within 120 columns per line and over at most two
   lines like the UP-0005 comment, that the forced creator is used because since Axon Framework 5.3.0 a plain creator
   without a payload yields no entity when no event exists, and that `@EntityCreator` returns once it always creates
   again. Change no code and no KDoc.
5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify commands. Commit the three files in one
   commit.
  </action>
  <verify>
    <automated>test -f docs/upstream/0014-entity-creator-without-events.md && grep -q '^id: "UP-0014"' docs/upstream/0014-entity-creator-without-events.md && grep -q '^status: "reported"' docs/upstream/0014-entity-creator-without-events.md && grep -q '^workaround: true' docs/upstream/0014-entity-creator-without-events.md && grep -q 'pull/5124' docs/upstream/0014-entity-creator-without-events.md && [ "$(grep -c '/Users/' docs/upstream/0014-entity-creator-without-events.md)" -eq 0 ] && [ "$(grep -c 'UPSTREAM: UP-0014' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt)" -ge 1 ] && [ "$(awk 'length > 120' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt | wc -l)" -eq 0 ] && [ "$(grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-CONTEXT.md)" -ge 1 ] && [ "$(grep -c 'UP-0014' .planning/phases/03-command-walking-skeleton/03-CONTEXT.md)" -ge 1 ]</automated>
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain && mise x -- editorconfig-checker && mise x -- reuse lint</automated>
    <fails_when>any test or count gate is false, "BUILD FAILED" (record and marker disagree, a section is missing, `reported` without link or date, formatting), or a non-zero exit from editorconfig-checker or reuse</fails_when>
  </verify>
  <acceptance_criteria>
    - `test -f docs/upstream/0014-entity-creator-without-events.md` succeeds [HEAD=absent EXPECT==present @f349a66]
    - `grep -c 'UPSTREAM: UP-0014' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt` prints at least 1 [HEAD=0 EXPECT>=1 @f349a66]
    - `grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-CONTEXT.md` prints at least 1 [HEAD=0 EXPECT>=1 @f349a66]
    - `grep -c 'UP-0014' .planning/phases/03-command-walking-skeleton/03-CONTEXT.md` prints at least 1 [HEAD=0 EXPECT>=1 @f349a66]
    - `grep -c '/Users/' docs/upstream/0014-entity-creator-without-events.md` prints 0 [HEAD=error:2 EXPECT==0 @f349a66]
    - `mise x -- ./gradlew checkUpstreamRecords spotlessCheck` ends with BUILD SUCCESSFUL
  </acceptance_criteria>
  <done>UP-0014 exists with status `reported` (#5124), `workaround: true`, all required sections, source links at
  `axon-5.4.2` and an unpublished comment draft. Its single marker sits in `RegisterStudentSlice.kt`. D-26 prescribes the
  forced creator. `checkUpstreamRecords`, `spotlessCheck`, editorconfig-checker and `reuse lint` pass. One commit.</done>
</task>

<task type="auto">
  <name>Task 2: Correct 03-RESEARCH.md and 03-PATTERNS.md to prescribe the forced creator</name>
  <files>.planning/phases/03-command-walking-skeleton/03-RESEARCH.md, .planning/phases/03-command-walking-skeleton/03-PATTERNS.md</files>
  <read_first>
    - .planning/phases/03-command-walking-skeleton/03-RESEARCH.md lines 254-257, 585-632, 912-922, 1210-1217
    - .planning/phases/03-command-walking-skeleton/03-PATTERNS.md lines 300-318
    - docs/upstream/0014-entity-creator-without-events.md (written in Task 1; cite it, do not restate it)
  </read_first>
  <action>
Find each passage by its anchor text, because line numbers shift as you edit. Keep lines at 120 columns or fewer, wrapped
by hand like their neighbours. Change nothing outside the passages below. Implements D-26 as amended in Task 1.

03-RESEARCH.md:
1. Requirements table row starting `| COURSE-01 |`: the Research Support cell becomes "`CreateCourse` slice with
   `@InjectEntity` over a `@ForcedEntityCreator` model so the append carries a condition (Pattern 2, Pitfall 3, UP-0014)".
2. Pattern 2 code sample, the `// Source: spike 001 Domain.kt` comment: replace "AF5 EntityCreator Javadoc" with "AF5
   ForcedEntityCreator Javadoc and AnnotationBasedEventSourcedEntityFactory (5.4.2)".
3. Pattern 2 code sample, the `class SubscriptionDecision` header line: put `@ForcedEntityCreator` in place of the creator
   annotation, keep `constructor()`, and change the trailing comment to "forced: initialised even without events, never
   null (UP-0014)".
4. Pattern 2, "Key points verified in sources": replace the whole first bullet (the one quoting "will always initialize
   the entity") with a corrected bullet. Content:
   - In 5.4.2 a plain `@EntityCreator` without a payload (no argument, or `@InjectEntityId` only) yields no entity when no
     event exists. `AnnotationBasedEventSourcedEntityFactory` returns `null` unless the creator is forced [VERIFIED:
     line 392 of `AnnotationBasedEventSourcedEntityFactory.java`; plan 03-01 `RegisterStudentIntegrationTest`].
   - The `EntityCreator` Javadoc still says such a creator "will always initialize the entity, even if no events are
     found in the stream". This is UP-0014; AxonIQ/AxonFramework#5124 dates the change to 5.3.0 and would restore it.
   - `@ForcedEntityCreator` (since 5.3.1) always creates the entity [VERIFIED: `ForcedEntityCreator.java` Javadoc]. Use
     it for **every** slice, including `CreateCourse` and `RegisterStudent`, as the only creator on the class. Among
     creators that take no event the one with the most parameters is selected, so a plain identifier-based creator would
     win over a forced no-argument one.
   - Sourcing then happens, so the append has a condition with a non-null consistency marker (Pitfall 3, proven by
     plan 03-01).
   - A plain creator yields `null` without events, with or without a payload. That explains the spike's
     `EntityNotFoundException` with a non-null `@InjectEntity`.
   - End with "(Corrected 2026-11-26 after plan 03-01, deviation 1.)".
5. Pitfall 3, "**What goes wrong:**": the payload-taking creator phrase becomes "a plain `@EntityCreator`, with or without
   a payload, yields `null` when no event exists (5.4.2, UP-0014)". Leave the rest of the sentence as it is.
6. Pitfall 3, "**How to avoid:**": the injected decision model is described as one "whose only creator is a
   `@ForcedEntityCreator` constructor without a payload (an `@InjectEntityId` parameter is allowed)". Leave the rest
   unchanged.
7. Sources, "### Primary (HIGH confidence)", the item that lists `EntityCreator`, `EventSourced`: insert
   `ForcedEntityCreator`, `AnnotationBasedEventSourcedEntityFactory` directly after `EntityCreator`.

03-PATTERNS.md:
8. The paragraph starting "Target shape (03-RESEARCH Patterns 2 and 3)": the creator phrase becomes "a
   `@ForcedEntityCreator constructor()` (no payload; an `@InjectEntityId` parameter is allowed; the only creator on the
   class; the line above `@EventSourced` carries a `// UPSTREAM: UP-0014` comment, D-26 as amended)".
9. Same section, the sentence on where the concrete excerpts for the AF5 annotations come from (dynamic-consistency-
   boundaries `examples.md` section 1 and spike 001 `Domain.kt`): add that both excerpts show the plain `@EntityCreator`,
   which yields no entity without events in 5.4.2, so slices use `@ForcedEntityCreator` instead (UP-0014).

Commit both files in one commit.
  </action>
  <verify>
    <automated>[ "$(grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md)" -eq 0 ] && [ "$(grep -c 'no-payload `@EntityCreator`' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md)" -eq 0 ] && [ "$(grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md)" -ge 6 ] && [ "$(grep -c 'UP-0014' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md)" -ge 3 ] && [ "$(grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-PATTERNS.md)" -eq 0 ] && [ "$(grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-PATTERNS.md)" -ge 2 ]</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <fails_when>any count gate is false or "BUILD FAILED"</fails_when>
  </verify>
  <acceptance_criteria>
    - `grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md` prints 0 [HEAD=1 EXPECT==0 @f349a66]
    - `grep -c 'no-payload `@EntityCreator`' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md` prints 0 [HEAD=3 EXPECT==0 @f349a66]
    - `grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md` prints at least 6 [HEAD=0 EXPECT>=6 @f349a66]
    - `grep -c 'UP-0014' .planning/phases/03-command-walking-skeleton/03-RESEARCH.md` prints at least 3 [HEAD=0 EXPECT>=3 @f349a66]
    - `grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-PATTERNS.md` prints 0 [HEAD=1 EXPECT==0 @f349a66]
    - `grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-PATTERNS.md` prints at least 2 [HEAD=0 EXPECT>=2 @f349a66]
  </acceptance_criteria>
  <done>No passage of 03-RESEARCH.md or 03-PATTERNS.md prescribes the plain creator. Pattern 2, the COURSE-01 row,
  Pitfall 3, the source list and the slice target shape name `@ForcedEntityCreator` and cite UP-0014. The corrected key
  point states the verified 5.4.2 behaviour and the only-creator rule. One commit.</done>
</task>

<task type="auto">
  <name>Task 3: Amend plans 03-08, 03-12 and 03-25 and remove the todo from STATE.md</name>
  <files>.planning/phases/03-command-walking-skeleton/03-08-PLAN.md, .planning/phases/03-command-walking-skeleton/03-12-PLAN.md, .planning/phases/03-command-walking-skeleton/03-25-PLAN.md, .planning/STATE.md</files>
  <read_first>
    - .planning/phases/03-command-walking-skeleton/03-08-PLAN.md lines 1-25 (front matter) and 120-160 (the slice task)
    - .planning/phases/03-command-walking-skeleton/03-12-PLAN.md lines 1-20 (front matter), 88-130 (subscribe task) and 132-170 (unsubscribe task)
    - .planning/phases/03-command-walking-skeleton/03-25-PLAN.md lines 30-40 and 136-145
    - .planning/STATE.md section "### Pending Todos"
  </read_first>
  <action>
Find passages by anchor text. Only these plans change: they are not executed yet (no SUMMARY). Keep each plan's
structure intact: XML elements, front matter keys, task count (03-08 and 03-12 have 2 tasks, 03-25 has 3). Edit only the
spots below. Implements D-26 as amended in Task 1. The record path is
`docs/upstream/0014-entity-creator-without-events.md`.

03-08-PLAN.md:
1. Front matter `files_modified`: add the record path on its own list line after the `CreateCourseSlice.kt` line.
2. The task whose files element lists `CreateCourseSlice.kt`: append the record path to that comma-separated list.
3. Its read_first bullet on the AF 5.4.2 creator Javadoc becomes: "AF 5.4.2 `ForcedEntityCreator` Javadoc
   (identifier-based forced creator with `@InjectEntityId`; a plain identifier-based creator takes precedence over a
   forced one, so the forced creator is the only creator) and `InjectEntity` attributes `idProperty`, `idResolver`
   (sources in the Gradle cache); `docs/upstream/0014-entity-creator-without-events.md` and 03-01-SUMMARY.md deviation 1
   (why not the plain `@EntityCreator`)".
4. Action item 2 (`slice/createcourse/CreateCourseSlice.kt`): in the `CourseCreationDecision` class header put
   `@ForcedEntityCreator` in place of the creator annotation, so it reads
   `@ForcedEntityCreator constructor(@InjectEntityId private val key: NewCourseKey)`. Directly after that header text
   insert:
   "(D-26 as amended: the only creator on the class; the line above `@EventSourced` carries a `// UPSTREAM: UP-0014`
   comment saying why the forced creator is used; add the slice file as a bullet to the Workaround section of
   `docs/upstream/0014-entity-creator-without-events.md` and set the record's `updated` date)".
5. That task's acceptance criteria list: add two bullets in the bracketed baseline form its neighbouring bullets use,
   with the commit reference set to `git rev-parse --short HEAD` at the time of this edit:
   - `grep -c 'UPSTREAM: UP-0014' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt`
     prints at least 1; baseline HEAD error:2 (the file does not exist yet), EXPECT>=1.
   - `grep -c 'createcourse/CreateCourseSlice.kt' docs/upstream/0014-entity-creator-without-events.md` prints at
     least 1; baseline HEAD 0, EXPECT>=1.

03-12-PLAN.md:
6. Front matter `files_modified`: add the record path once, on its own list line.
7. The files element of both tasks (the subscribe task and the unsubscribe task): append the record path.
8. Subscribe task, action item 3: in the `SubscriptionDecision` class header put `@ForcedEntityCreator` in place of the
   creator annotation, so it reads `@ForcedEntityCreator constructor(@InjectEntityId private val id: SubscriptionId)`.
   Insert the same parenthetical as in step 4, naming the subscribe slice file.
9. Unsubscribe task, action item 2: in the `EnrolmentDecision` class header put `@ForcedEntityCreator` in place of the
   creator annotation, keeping `constructor(@InjectEntityId …)`. Insert the same parenthetical, naming the unsubscribe
   slice file.
10. Each task's acceptance criteria list: add a marker bullet for its slice file
    (`slice/subscribe/SubscribeStudentSlice.kt` and `slice/unsubscribe/UnsubscribeStudentSlice.kt` under
    `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`) that prints at least 1, baseline HEAD
    error:2, EXPECT>=1. Add a bullet that the record names that file, which prints at least 1, baseline HEAD 0, EXPECT>=1.
    Use the same
    bracketed form and commit reference as in step 5.

03-25-PLAN.md:
11. Front matter truth starting "With the plugin, Qodana reports no `UnusedSymbol`": in its annotation list put
    `@ForcedEntityCreator` in place of the plain creator annotation. The phase's decision models use only the forced
    creator (D-26 as amended).
12. Action step 1, fallback route, after "plus the Axon annotations as entry points": insert "(including
    `org.axonframework.eventsourcing.annotation.reflection.ForcedEntityCreator`, which the plugin may recognise only
    through its `@EntityCreator` meta-annotation)".
13. Action step 2 (probe), after "no Axon-annotated member is": insert "(including the `@ForcedEntityCreator`
    constructors of the decision models)".

STATE.md:
14. In "### Pending Todos", delete exactly the one bullet this plan resolves: the creator todo, whose bracketed label
    names Phase 3 and the wave-3 deadline and whose text begins "Replace the no-payload". Leave every other
    line of STATE.md as it is, including the "[Phase 3, before wave 4]" bullet and the Quick Tasks table, which the
    orchestrator updates.

Before committing, confirm with `git status --short` that no `*-SUMMARY.md` file and no plan 03-01 to 03-06 changed.
Commit the four files in one commit.
  </action>
  <verify>
    <automated>[ "$(grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md)" -eq 0 ] && [ "$(grep -c '@ForcedEntityCreator constructor(@InjectEntityId private val key: NewCourseKey)' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md)" -ge 1 ] && [ "$(grep -c 'docs/upstream/0014-entity-creator-without-events.md' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md)" -ge 3 ] && [ "$(grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md)" -eq 0 ] && [ "$(grep -c '@ForcedEntityCreator constructor(@InjectEntityId' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md)" -ge 2 ] && [ "$(grep -c 'docs/upstream/0014-entity-creator-without-events.md' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md)" -ge 4 ] && [ "$(grep -c 'or `@EntityCreator` members' .planning/phases/03-command-walking-skeleton/03-25-PLAN.md)" -eq 0 ] && [ "$(grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-25-PLAN.md)" -ge 3 ] && [ "$(grep -c 'Phase 3, before wave 3' .planning/STATE.md)" -eq 0 ] && [ "$(grep -c 'before wave 4' .planning/STATE.md)" -ge 1 ] && [ "$(grep -cE '^.task type=' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md)" -ge 2 ] && [ "$(grep -cE '^.task type=' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md)" -ge 2 ] && [ "$(grep -cE '^.task type=' .planning/phases/03-command-walking-skeleton/03-25-PLAN.md)" -ge 3 ]</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <fails_when>any count gate is false, a plan lost or gained a task, or "BUILD FAILED"</fails_when>
  </verify>
  <acceptance_criteria>
    - `grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md` prints 0 [HEAD=1 EXPECT==0 @f349a66]
    - `grep -c '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md` prints 0 [HEAD=2 EXPECT==0 @f349a66]
    - `grep -c 'docs/upstream/0014-entity-creator-without-events.md' .planning/phases/03-command-walking-skeleton/03-08-PLAN.md` prints at least 3 [HEAD=0 EXPECT>=3 @f349a66]
    - `grep -c 'docs/upstream/0014-entity-creator-without-events.md' .planning/phases/03-command-walking-skeleton/03-12-PLAN.md` prints at least 4 [HEAD=0 EXPECT>=4 @f349a66]
    - `grep -c 'or `@EntityCreator` members' .planning/phases/03-command-walking-skeleton/03-25-PLAN.md` prints 0 [HEAD=1 EXPECT==0 @f349a66]
    - `grep -c 'ForcedEntityCreator' .planning/phases/03-command-walking-skeleton/03-25-PLAN.md` prints at least 3 [HEAD=0 EXPECT>=3 @f349a66]
    - `grep -c 'Phase 3, before wave 3' .planning/STATE.md` prints 0 [HEAD=1 EXPECT==0 @f349a66]; the wave-4 todo stays (guarded in the verify command)
  </acceptance_criteria>
  <done>Plans 03-08 and 03-12 prescribe the forced identifier-based creator for all three decision models, with an
  UP-0014 marker, a record bullet and the record in their files. Plan 03-25's probe and fallback name the forced
  creator. STATE.md no longer lists the resolved todo. No executed artifact changed. One commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository → upstream tracker (AxonIQ/AxonFramework) | The record holds a draft for a public comment; publication is an author decision |
| repository → public readers of `docs/upstream/` | The record is published with the repository and on the documentation site |
| upstream sources → record claims | Claims about Axon behaviour rest on sources read over the network |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-lvr-01 | Spoofing / Repudiation | Upstream comment draft in UP-0014 | medium | mitigate | Task 1 writes the draft only; no `gh` write command (issue, comment, review, reaction) is run; the record states "Not published; waits for the author's approval (UPS-03)" |
| T-lvr-02 | Information disclosure | UP-0014 text and draft | low | mitigate | Template rule: no tokens, home-directory paths or e-mail addresses; Task 1 gate counts home-directory paths in the record and expects 0 |
| T-lvr-03 | Tampering (integrity of documentation) | Claims about AF 5.4.2 in the record, RESEARCH and D-26 | low | mitigate | Every claim cites a source line at tag `axon-5.4.2`, re-checked with `gh api` in Task 1, or the 03-01 integration test |
| T-lvr-04 | Tampering | Amended plans 03-08, 03-12, 03-25 consumed by later executors | low | mitigate | Edits limited to listed anchors; Task 3 gate keeps the task count of 03-12; plan files are reviewed at the phase PR |
| T-lvr-SC | Tampering | npm/pip/cargo installs | low | accept | This plan installs no packages; it runs only pinned mise tools and the Gradle wrapper already in the repository |
</threat_model>

<verification>
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` ends with BUILD SUCCESSFUL. The phase's
  post-merge gate runs the full build after the merge (ADR-0004).
- `mise x -- editorconfig-checker` and `mise x -- reuse lint` exit 0 (CI lint job steps).
- `grep -rn '@EntityCreator constructor' .planning/phases/03-command-walking-skeleton/` lists only lines of 03-01-PLAN.md,
  the executed plan.
- `git diff --name-only <plan base>..HEAD` lists exactly the nine files in `files_modified`. None is a SUMMARY or plan 03-01
  to 03-06, and none is a governed path, so the merge hook does not ask.
</verification>

<success_criteria>
- D-26 prescribes `@ForcedEntityCreator` as the only creator of every decision model. 03-RESEARCH.md, 03-PATTERNS.md and
  plans 03-08, 03-12 and 03-25 agree with it, so wave 3 (plan 03-08) builds the create-course decision model correctly
  on the first run.
- UP-0014 documents the contradiction between the `EntityCreator` Javadoc and the 5.4.2 factory. It is linked to
  AxonIQ/AxonFramework#5124, has a marker in `RegisterStudentSlice.kt` and removal criteria that the dependency-update
  advisory prints on the next `axon` bump. Its upstream comment draft waits for the author.
- The STATE.md pending todo "[Phase 3, before wave 3]" is gone.
</success_criteria>

<output>
Create `.planning/quick/261126-lvr-replace-the-no-payload-entitycreator-wit/261126-lvr-SUMMARY.md` when done.
</output>
