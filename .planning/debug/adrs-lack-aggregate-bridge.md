---
status: diagnosed
trigger: "adrs-lack-aggregate-bridge: ADR-0020 to ADR-0024 should explain each decision clearly enough for a reader who moves from aggregates to DCB, and read as reference-quality records."
created: 2026-11-30T00:00:00Z
updated: 2026-11-30T00:50:00Z
---

## Current Focus

bug_class: Bohrbug (deterministic documentation/planning gap; reproduces on every read of the five ADRs)
hypothesis: CONFIRMED - no artifact upstream of the ADRs (requirement DOC-03 and its standing obligation, the ADR template, plan 03-20) required an ADR to position its decision against aggregate practice, while the whole aggregate narrative was allocated to DOC-07/DOC-08 in Phase 13; the executor followed plan 03-20 exactly and produced mechanism records whose options are DCB-internal only
test: done (see Evidence)
expecting: n/a
next_action: return ROOT CAUSE FOUND to the orchestrator (goal find_root_cause_only); do not edit ADRs

reasoning_checkpoint:
  hypothesis: "ADR-0020..0024 lack an aggregate bridge because the obligation existed nowhere at authoring time: DOC-03 and its ROADMAP standing obligation are content-neutral, docs/templates/adr.md is generic MADR with no prior-practice or audience prompt, and plan 03-20 specified per-ADR mechanism checklists, DCB-internal options and token-grep acceptance criteria, routing none of the research's aggregate contrasts into read_first; the aggregate comparison was assigned wholesale to DOC-07/DOC-08 (Phase 13)."
  confirming_evidence:
    - "grep -ic aggregat: 0 hits in docs/adr/0020..0024"
    - "03-20-PLAN must_haves/acceptance: AXONIQ-1700, idempotency-key-reused, NFKC, UP-0003 greps + checkAdrs; no audience or aggregate clause; read_first omits 03-RESEARCH 'Don't Hand-Roll' and 'State of the Art' (the rows that name registry aggregate, dedup store, aggregate with identity-scoped loading)"
    - "03-20-SUMMARY coverage D4 names the reader-from-aggregates criterion only as a post-hoc human check (verification [], human_judgment true)"
    - "docs/templates/adr.md has no audience slot; docs/templates/doc-page.md mandates 'Purpose and audience' and says 'an ADR owns the reasoning', closing an ownership loop with DOC-07"
    - "REQUIREMENTS.md: DOC-03 'ADRs record every significant decision' vs DOC-07/DOC-08 (Phase 13) owning all aggregate comparison"
  falsification_test: "Finding any planning artifact (requirement, roadmap convention, template comment, plan must_have, CONTEXT decision) that required Phase 3 ADRs to compare with aggregate practice would show the executor deviated and refute the planning-gap cause. None found in REQUIREMENTS.md, ROADMAP.md, PROJECT.md, 03-CONTEXT.md, 03-20-PLAN.md, docs/templates/adr.md."
  fix_rationale: "A bridging paragraph in each ADR's Context fixes the symptom; adding the obligation to the ADR template guidance and to the DOC-03 standing obligation in ROADMAP.md fixes the cause, so plan-phase carries it into the must_haves of Phases 4-12 ADRs (Phase 9 transfer is the strongest aggregate contrast)."
  blind_spots: "Did not read the 03-DISCUSSION-LOG for an explicit author statement deferring all comparison to Phase 13 (none surfaced by grep in CONTEXT/RESEARCH). Did not run Prettier/typos on draft bridge text (Vale probed only). Claims about Axon 4 practice (per-aggregate lock, routing by aggregate id, (aggregateIdentifier, sequenceNumber) uniqueness) are from framework knowledge and the vendored DCB skill, not re-verified against Axon 4 sources in this session."
  candidate_causes:
    - "config/planning: requirement decomposition - DOC-03 content-neutral, comparison allocated wholly to DOC-07/DOC-08 Phase 13; ROADMAP standing obligation for DOC-03 has no content clause"
    - "code/artifact: docs/templates/adr.md is audience-neutral generic MADR 4.0.0 (contrast: doc-page.md requires Purpose and audience)"
    - "process: plan 03-20 authored mechanism-checklist must_haves, DCB-internal option lists, token-grep acceptance and a read_first that filtered out the research's aggregate contrasts; house-style analog ADR-0016 is an infrastructure ADR"
    - "gates (ruled as non-cause): checkAdrs/Vale/typos/Prettier check structure and prose form only and cannot assert audience fit; human UAT was the designed gate and caught it"
  and_gate: "yes - the gap needed all three upstream omissions at once: had DOC-03's standing obligation, the ADR template guidance or plan 03-20's must_haves carried the aggregate-bridge requirement, the executor (who followed the plan exactly) would have written it. Root cause is therefore a set."

## Symptoms

expected: Whether each ADR explains its decision clearly enough for a reader who moves from aggregates to DCB, and whether the prose reads as a reference-quality record.
actual: User reported: The article Killing the Aggregate explains well why moving from aggregates to DCB is necessary; it is not clear how our ADRs explain it. Resolution chosen: where a decision differs from aggregate practice, ADR-0020 to ADR-0024 get a short bridging paragraph (what one would do with aggregates, why that is worse, what DCB does here: e.g. set validation for course-name uniqueness, deduplication table vs key inside the decision, stream-version conflict vs criteria conflict); the full before/after comparison stays with DOC-07 and DOC-08 in Phase 13.
errors: None reported
reproduction: Test 20 in UAT (.planning/phases/03-command-walking-skeleton/03-UAT.md)
started: Discovered during UAT

## Eliminated

- hypothesis: checkAdrs or the MADR template structure forbids extra content in an ADR, so a bridge could not be added
  evidence: AdrCheck.kt validates file name, gapless numbering, front matter, title and the presence/non-emptiness of three level-2 sections; it never rejects unknown sections, level-3 headings or extra paragraphs
  timestamp: 2026-11-30T00:16:00Z

- hypothesis: Vale (Google style + Courses) would flag aggregate-comparison prose, discouraging it
  evidence: probe with the project config (scratch copy, scope widened to *.md) passed "aggregate", "registry aggregate", "saga(s)", "lookup table", "sequence number", "optimistic locking", "criteria conflict", "Axon 4", "Killing the Aggregate" and backticked Axon 4 identifiers; only "denormalised" and the author names Pellegrini/Bastian/Waidelich fail Vale.Spelling (error). Google.Will/We are warnings only
  timestamp: 2026-11-30T00:42:00Z

- hypothesis: the executor deviated from plan 03-20 (the plan asked for an aggregate comparison and it was skipped)
  evidence: 03-20-PLAN must_haves, actions and acceptance criteria contain no aggregate or audience clause; 03-20-SUMMARY D1..D3 match the plan exactly; the audience criterion appears only as the executor's own post-hoc human check D4
  timestamp: 2026-11-30T00:35:00Z

- hypothesis: the comparison material did not exist in the phase, so the writer could not have included it
  evidence: 03-RESEARCH.md "Don't Hand-Roll" (registry aggregate, unique indexes, dedup store), "State of the Art" (aggregate with identity-scoped loading) and Anti-Patterns (shared model recreates the aggregate) hold it; the vendored DCB skill references/concepts.md and examples.md hold the general argument
  timestamp: 2026-11-30T00:31:00Z

## Evidence

- timestamp: 2026-11-30T00:05:00Z
  checked: knowledge-base.md and resolved sessions for ADR/aggregate/editorial patterns
  found: two KB entries (decision-capture-conflict-null, detekt-build-logic-errors), neither about ADR content or editorial gaps
  implication: no known-pattern candidate; investigate from scratch

- timestamp: 2026-11-30T00:06:00Z
  checked: grep -ic "aggregat" docs/adr/00*.md
  found: 0 hits in ADR-0020..0024; hits only in 0001, 0003, 0010, 0012 (CI "aggregated" checks / coverage, not the DDD aggregate)
  implication: hint confirmed; no Phase 3 ADR names the aggregate alternative at all

- timestamp: 2026-11-30T00:10:00Z
  checked: full text of ADR-0020..0024
  found: every ADR is a complete MADR record (Context, Drivers, Considered Options, Outcome, Consequences, Confirmation, Pros and Cons, More Information). Considered Options are drawn only from within the DCB design space (e.g. ADR-0021 compares a dedup table, natural idempotency, K1, R2 - but never "an aggregate's processed-command-id set"; ADR-0022 compares NFKC vs ICU vs hash - never "a uniqueness aggregate/lookup table + saga"; ADR-0024 describes "a DCB decision that loses a race" - never contrasts with a stream-version/aggregate-sequence conflict). Context sections assume the reader already thinks in DCB terms (consistency boundary, criteria, append condition)
  implication: the records explain choices relative to sibling DCB choices, not relative to aggregate practice; the reader migrating from Axon 4 gets no anchor

- timestamp: 2026-11-30T00:14:00Z
  checked: docs/templates/adr.md (MADR 4.0.0 template)
  found: sections Context and Problem Statement / Decision Drivers / Considered Options / Decision Outcome (Consequences, Confirmation) / Pros and Cons / More Information. Guidance comment covers front matter, numbering, which sections are required or optional, and what Confirmation holds. No slot, prompt or guidance about the intended reader, the prior-art (aggregate) baseline, or a comparison with the practice the decision replaces
  implication: the template is audience-neutral generic MADR; nothing at template level asks an ADR author to position a decision against aggregate practice

- timestamp: 2026-11-30T00:16:00Z
  checked: build-logic/.../governance/AdrCheck.kt (checkAdrs)
  found: validates file name NNNN-slug, gapless numbering, front matter keys/values, title `# ADR-NNNN: <title>` and that the three level-2 sections Context and Problem Statement, Considered Options, Decision Outcome exist and are non-empty. It does not reject unknown sections or extra paragraphs, and inspects no prose content
  implication: checkAdrs neither caused the gap nor blocks a fix; a bridging paragraph (or even a level-3 subsection) inside Context passes unchanged

- timestamp: 2026-11-30T00:18:00Z
  checked: .vale.ini, config/vale/styles/Courses, vocabulary accept/reject
  found: Vale runs Vale+Google+Courses on docs/**/*.md. Errors include Vale.Spelling, Vale.Terms, Vale.Repetition, Google.Latin etc.; Google.Will/We/FirstPerson are warnings only; Google.Passive, Anthropomorphism, Jargon are off. "aggregate" is an ordinary English word; accept.txt has "Dynamic Consistency Boundar(?:y|ies)" but no person names (e.g. article authors) and no Axon 4 API names
  implication: Vale does not constrain a bridge paragraph in plain prose; only proper names of article authors or non-dictionary terms (e.g. AggregateLifecycle, @AggregateIdentifier) would need backticks or a vocabulary entry. Hypothetical "would" phrasing is advisory at worst

- timestamp: 2026-11-30T00:20:00Z
  checked: README.md line 5
  found: "built on Axon Framework 5 using Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article 'Killing the Aggregate' ... It is aimed at developers moving from Axon 4 aggregates to DCB."
  implication: the stated primary audience is exactly the reader the ADRs do not address

- timestamp: 2026-11-30T00:24:00Z
  checked: .planning/phases/03-command-walking-skeleton/03-20-PLAN.md (must_haves, action, acceptance_criteria, success_criteria)
  found: must_haves.truths list per-ADR mechanism content keyed to decision IDs (D-01..D-34) plus "follows the MADR template ... passes checkAdrs". Actions enumerate context, options, outcome, confirmation per ADR; every listed option is a DCB-internal alternative. Acceptance criteria are token greps (AXONIQ-1700, idempotency-key-reused, NFKC, UP-0003, ## Confirmation, highest number 0024) plus checkAdrs/spotlessCheck. Purpose says "the reasoning a reader of this reference implementation needs" without defining the reader. House-style analog is ADR-0016 (CI dependency downloads), an infrastructure ADR. read_first never points at README audience, PROJECT.md core value, or the article
  implication: the plan translated "record the decision" into "record the mechanism and its DCB-internal alternatives"; no must_have, action step or acceptance criterion carried the core-value comparison into the ADRs, so the executor had no reason to write one and no check could miss it

- timestamp: 2026-11-30T00:28:00Z
  checked: .planning/REQUIREMENTS.md DOC-03/DOC-07/DOC-08 and traceability; ROADMAP.md cross-cutting conventions row for DOC-03; PROJECT.md Key Decisions
  found: DOC-03 "ADRs record every significant decision" (content-neutral; Complete in Phase 2). DOC-07 "Comparison with the Axon 4 aggregate approach for each scenario" and DOC-08 "Axon 4 -> Axon 5/DCB migration guide" both Phase 13. ROADMAP standing obligation for DOC-03: "Every significant decision gets an ADR in the phase that makes it" (no content clause). PROJECT.md Key Decision "Aggregate comparison only in docs | Keeps scope manageable while preserving the before/after story" (meant: no aggregate code), and core value "...and why that is better than the aggregate-based approach"
  implication: requirement decomposition put the whole aggregate narrative into DOC-07/DOC-08 (Phase 13) and left DOC-03 with no audience/comparison clause; "comparison only in docs" was read as "only in the Phase 13 docs", so no Phase 3 artifact inherited any obligation to bridge from aggregates

- timestamp: 2026-11-30T00:31:00Z
  checked: 03-RESEARCH.md "Don't Hand-Roll" (line 871), "State of the Art" (line 1027), "Anti-Patterns" (line 862); 03-CONTEXT.md D-26 (line 170)
  found: research already holds the bridge material: "Optimistic concurrency, uniqueness, capacity | Don't build: Locks, unique indexes, a registry aggregate | Use: DCB append condition from the sourced criteria"; "Idempotency table | Dedup store | Key tag in the append condition"; "Aggregate with identity-scoped loading -> DCB decision model sourced by tag criteria"; D-26 "a model shared by several commands is rejected because it recreates the aggregate". The 03-20 read_first cited only research Summary 1-3, Patterns 1/4/6, Tag Limits, Marker facts for Task 1, and no research section at all for Task 2
  implication: the comparison existed in the phase's own research but was not routed to the ADR writer; the plan's read_first selection filtered it out

- timestamp: 2026-11-30T00:33:00Z
  checked: docs/templates/doc-page.md vs docs/templates/adr.md; 02-19-PLAN.md (template origin)
  found: doc-page template mandates "## Purpose and audience" ("Write for one named audience per page") and says "Link to the decisions ... instead of repeating them: an ADR owns the reasoning, a test owns the proof". The ADR template (02-19 Task 1) is a straight MADR 4.0.0 copy with no audience element; 02-19 never discussed audience for ADRs. ADR-0001..0019 are infrastructure/tooling decisions where an aggregate contrast is irrelevant, so the gap only became visible with the first domain ADRs in Phase 3
  implication: ownership loop - documentation pages (incl. future DOC-07) defer reasoning to ADRs, while ADRs defer the aggregate comparison to Phase 13 documentation; nothing owns the per-decision "why not the aggregate way"

- timestamp: 2026-11-30T00:35:00Z
  checked: 03-20-SUMMARY.md coverage block
  found: coverage D4 "Whether each ADR explains its decision clearly enough for a reader who moves from aggregates to DCB ..." with verification [] and human_judgment true; D1..D3 verified only by checkAdrs/spotlessCheck and token greps
  implication: the audience criterion was formulated only after writing, as a deferred human check, never as an authoring obligation; the human UAT (test 20) was the only gate and it caught the gap as designed

- timestamp: 2026-11-30T00:36:00Z
  checked: grep D-26 / "decision model" / "per slice" across docs/adr
  found: D-26 (one narrow decision model per slice; shared model rejected because it recreates the aggregate) is recorded in no ADR; ADR-0021 only cites it as a constraint. docs/event-model/*.md also contain no "aggregat"
  implication: out of scope for 0020..0024 but relevant blind spot: the Phase 3 decision closest to "killing the aggregate" has no ADR, and the slice pages do not bridge either

- timestamp: 2026-11-30T00:38:00Z
  checked: governance/governed-paths.txt
  found: docs/adr/** is deliberately outside the governed set ("files the checks read as data"); docs/templates/** is not listed; the Vale vocabulary is ungoverned ("adding a term needs no approval", author decision 2026-11-27); .vale.ini and the style rules are governed
  implication: no governance hook constrains editing the ADRs or the template; adding author names to accept.txt is allowed without approval

- timestamp: 2026-11-30T00:40:00Z
  checked: house convention for editing accepted ADRs (ADR-0006 line 143, ADR-0024 lines 197-209)
  found: non-decision edits keep the front matter `date` (ADR-0024 stays 2026-11-27 after updates of 11-28 and 11-29) and add a More Information bullet "The update of YYYY-MM-DD (quick task <id>) changed no decision. ..."
  implication: a bridge edit should follow that note pattern and leave status/date untouched

- timestamp: 2026-11-30T00:42:00Z
  checked: Vale 3.28.1 with a scratch copy of .vale.ini (StylesPath absolute, section [*.md]) on candidate bridge vocabulary; probe removed afterwards
  found: only Vale.Spelling errors on "denormalised", "Pellegrini", "Bastian", "Waidelich"; all aggregate/saga/stream/sequence vocabulary and backticked Axon 4 identifiers pass
  implication: Vale constrains only word choice (say "copied" rather than "denormalised"; omit author names or add them to the Courses vocabulary)

- timestamp: 2026-11-30T00:44:00Z
  checked: .claude/skills/dynamic-consistency-boundaries/references/concepts.md and examples.md (vendored AxonFramework skill)
  found: "Traditional event sourcing maps one aggregate to one event stream, and uses that stream as the consistency boundary (the unit of optimistic locking)"; cross-entity rules "fall back to a process manager / saga and eventual consistency"; "an event belongs to exactly one stream" so facts are copied; uniqueness "holds without a unique index or a registry aggregate"
  implication: authoritative in-repo source for the bridge wording; supports per-ADR bridges for 0020, 0021, 0022 (uniqueness half), 0023 (tags/one-fact-many-entities half) and 0024

## Resolution

root_cause: "No artifact upstream of ADR-0020..0024 required an ADR to position its decision against aggregate practice, so plan 03-20 produced faithful mechanism records whose options and reasoning stay inside the DCB design space. Three omissions had to coincide (AND-gate): (1) planning/config - DOC-03 ('ADRs record every significant decision') and its ROADMAP standing obligation are content-neutral, while the whole aggregate narrative was allocated to DOC-07/DOC-08 in Phase 13, so 'aggregate comparison only in docs' (PROJECT.md) was read as 'only in the Phase 13 docs'; (2) artifact - docs/templates/adr.md is a generic MADR 4.0.0 copy with no audience or prior-practice prompt (unlike doc-page.md, which requires 'Purpose and audience' and declares that 'an ADR owns the reasoning', creating an ownership loop with DOC-07); (3) process - plan 03-20's must_haves, actions and acceptance criteria were per-decision mechanism checklists plus token greps and checkAdrs, its read_first omitted the 03-RESEARCH rows that already contrast aggregates (Don't Hand-Roll, State of the Art, Anti-Patterns), and its style analog was an infrastructure ADR (ADR-0016); the reader-from-aggregates criterion surfaced only as the executor's post-hoc human check D4, which UAT test 20 then failed as designed."
fix: "(not applied - find_root_cause_only)"
verification: ""
files_changed: []

per_adr_analysis:
  ADR-0020 (decision records as diagnostic events):
    differs: "yes"
    bridge: "With aggregates, what a decision knew is implicit: the aggregate identifier and the sequence number it was loaded at name exactly the events it saw, and a technical event appended to that stream would bump the sequence and make the next command conflict. A DCB decision sees the result of a query across several entities, so its knowledge is a set of criteria plus a global position that must be written down (the knowledge marker), and because membership of a boundary is decided by tags rather than by stream, a record with its own decision tag can live in the same journal without entering any business decision."
    placement: "Context and Problem Statement, after the first paragraph (before the ADR-0006 link)"
  ADR-0021 (idempotency keys inside the decision):
    differs: "yes"
    bridge: "With aggregates, a key is remembered either in the state of the one aggregate the command targets (a processed-keys set that grows with the aggregate and has no owner when a command spans two aggregates, such as a subscription of a student to a course) or in a deduplication table beside the event store, which Axon Server cannot write in the same transaction as the append; a repeated creation ends in a technical 'aggregate already exists' failure rather than the original success. In DCB the key is a tag, so sourcing it adds one criterion to the decision's own boundary and the key check and the business rules are one conditional append, whatever entities the decision spans."
    placement: "Context and Problem Statement, replacing or extending the first constraint bullet (the dedup-store bullet already exists and only needs naming as the aggregate-world habit)"
  ADR-0022 (valid-by-construction values, one normalisation):
    differs: "partly - valid-by-construction value types are the same practice with aggregates (no bridge needed for that half); course-name uniqueness differs strongly"
    bridge: "Uniqueness of a name across courses is the classic set-validation problem of aggregates: one course aggregate cannot see the others, so the check moves to a lookup table filled by an event handler (eventually consistent, or atomic only when it shares the event store's database), to a registry aggregate that holds every name (one hot stream that serialises every creation), or to a reservation saga with compensation. Here the create-course decision sources the events tagged with the normalised name, so the name check is part of the decision's own append condition, and the normalisation function becomes the definition of the key Axon Server compares, which is why it is one-way."
    placement: "Context and Problem Statement, end of the second paragraph (after 'Axon Server matches tag values exactly ...')"
  ADR-0023 (event catalogue and versioning):
    differs: "partly - naming, versioning, upcasters and golden files are the same with aggregates; tags, multi-entity facts and the minimal-fact rule differ"
    bridge: "With aggregates an event belongs to the stream of exactly one aggregate and carries its identifier and sequence number; a fact that concerns a course and a student is split into one event per aggregate joined by a saga, and an aggregate copies data of other aggregates into its own events to check a rule locally. A DCB event is one fact tagged with every entity it concerns (StudentSubscribed carries course and student), and a decision reads the facts of other entities by their tags, so no event needs a copy for another entity's rule; the tags replace the stream identity and become part of the stored contract."
    placement: "Context and Problem Statement, after 'The questions are ...' paragraph; the D-25 table's Tags column then reads as the payoff"
  ADR-0024 (bounded conflict retry, typed overload):
    differs: "yes"
    bridge: "With aggregates, a conflict means two commands loaded the same aggregate at the same sequence number and both tried to append the next one: the stream is the unit of optimistic locking, so commands on one aggregate collide even when they touch unrelated state, and a rule over two aggregates cannot conflict at all and needs a saga. In DCB the conflict is a criteria conflict: an append fails only when an event matching the decision's own criteria was appended after its consistency marker, so subscriptions of different students to different courses never collide while a race for the last seats of one course, or one student's subscriptions, do. The retry still has to source fresh events and decide again, just as an aggregate would be reloaded."
    placement: "Context and Problem Statement, right after the first paragraph ('A DCB decision that loses a race ...')"

placement_rationale: "Context and Problem Statement is required by checkAdrs and already frames why the problem exists; the bridge explains why the aggregate habit does not carry over. It is not a Considered Option, because aggregates are excluded project-wide (PROJECT.md 'DCB instead of aggregates'), so listing them would be a straw man and inflate Pros and Cons. A uniform lead-in (a level-3 heading such as '### Coming from aggregates' at the end of Context, or a paragraph opening 'Coming from aggregates:') keeps the five ADRs scannable and makes a later mechanical check possible. Keep each to 3-5 sentences; the full before/after with diagrams and snippets stays with DOC-07/DOC-08."

constraints:
  checkAdrs: "none - extra paragraphs and level-3 headings inside Context pass"
  vale: "Vale.Spelling errors on 'denormalised' and author names (Pellegrini, Bastian, Waidelich); use plain words or add names to config/vale/styles/config/vocabularies/Courses/accept.txt (ungoverned). Google.Will/We are warnings only"
  prettier: "Markdown reflowed at 120 columns by Spotless/Prettier; run spotlessApply"
  governance: "docs/adr/** and docs/templates/** are not governed paths; no ask hook"
  house_convention: "keep status and date; add a More Information bullet 'The update of YYYY-MM-DD (quick task <id>) changed no decision. It added the bridge from aggregate practice ...' as in ADR-0006 and ADR-0024"

recurrence_guard_direction: "Template guidance in docs/templates/adr.md (when a decision departs from aggregate practice, Context says in a short paragraph what one would do with aggregates, why that is worse here and what DCB does; the full comparison is DOC-07/DOC-08) plus a content clause on the DOC-03 row of ROADMAP.md Cross-cutting conventions, so plan-phase carries it into ADR must_haves of Phases 4-12 (Phase 9 transfer is the strongest case); future ADR plans should route the research 'Don't Hand-Roll'/'State of the Art' rows into read_first."

out_of_scope_note: "D-26 (one narrow decision model per slice; a shared model recreates the aggregate) has no ADR at all; the Event Modeling slice pages contain no aggregate bridge either. Flag to the orchestrator; not part of G-03-20."
