---
status: diagnosed
trigger: "Each `### Coming from aggregates` subsection of ADR-0020 to ADR-0024 lets a reader who knows aggregates grasp what the aggregate habit is, why it fails here and what DCB does (UAT test 116, gap G-03-116)"
created: 2026-12-01T00:00:00Z
updated: 2026-12-01T00:30:00Z
---

## Current Focus

bug_class: Bohrbug (deterministic documentation/brief defect; reproduces on every read and on every new ADR written from the template, see ADR-0026)
known_pattern_candidate: none in knowledge-base.md; upstream session adrs-lack-aggregate-bridge.md (G-03-20) authored the text under test
hypothesis: CONFIRMED - the brief (diagnosis drafts -> plan 03-26 -> template guidance) specified a 3-5 sentence mechanism contrast in DCB vocabulary and routed the concrete scenario out of the ADRs, so the subsections state the aggregate habit and the DCB answer abstractly and never show the pain; no gate measured comprehension
test: done (see Evidence)
expecting: n/a
next_action: return ROOT CAUSE FOUND to the orchestrator (goal find_root_cause_only); do not edit ADRs, template or ROADMAP

reasoning_checkpoint:
  hypothesis: "The subsections are too technical and show no pain because the brief that produced them asked for a 3-5 sentence contrast of mechanisms, supplied that contrast pre-written in DCB vocabulary, and explicitly left scenarios to DOC-07/DOC-08; the executor transcribed it faithfully and every gate checked form and token presence only."
  confirming_evidence:
    - "Shipped text vs diagnosis drafts: word-sequence similarity 0.71-0.93; drafts were denser (longest sentence 56-82 words) than the shipped text"
    - "03-26-PLAN must_haves and acceptance: 'three to five sentences', per-ADR mechanism contrasts, sentence-end counter [.?!]( |$); no scenario, consequence, reader-knowledge or term-definition clause; 'full comparison per scenario belongs to DOC-07/DOC-08' in template, plan and ROADMAP"
    - "Every subsection has a 50-72-word sentence and 5-7 undefined DCB terms (criteria, consistency marker, knowledge marker, append condition, sourcing, boundary)"
    - "ADR-0026, written later from the same template and gate, reproduces the defect (198 words, 4 sentences, 61/74/37/26)"
    - "Benchmark (Killing the Aggregate / dcb.events course-subscriptions) teaches by a concrete scenario and a modelling dilemma with visible consequences; the subsections contain neither"
  falsification_test: "If a subsection written from the same brief by a different writer came out plain and scenario-led, or if the shipped text diverged substantially from the dictated drafts, the brief would not be the cause. Neither holds: the text tracks the drafts, and the independent later ADR-0026 shows the same shape."
  fix_rationale: "Rewriting the five paragraphs alone fixes the symptom; the template comment, the ROADMAP DOC-03 clause and the sentence-count gate pattern must change too, or the next ADR (and ADR-0026 already) repeats it. The new brief has to name the reader (knows Axon 4 aggregates, does not know DCB terms), require one concrete moment of the courses domain, the consequence the reader would feel, plain words or a definition on first use, and drop the hard 3-5 sentence cap in favour of a reader test."
  blind_spots: "Could not read the original 'Killing the Aggregate' post (secondary sources only: dcb.events, eventsourcing docs). Did not draft or test replacement text with a reader. Whether a longer, scenario-led subsection collides with the DOC-07/DOC-08 Phase 13 scope is an author decision, not verified here. ADR-0020's contrast is inverted (decision records are a cost DCB adds, not an aggregate pain), which may need a different framing than the other four."
  candidate_causes:
    - "planning (brief content): diagnosis drafts and plan dictated abstract DCB-vocabulary contrasts; scenario explicitly deferred to DOC-07/DOC-08"
    - "planning/config (format): 3-5 sentence cap hardened into a sentence-count gate and a template rule"
    - "artifact (placement): subsection at the end of a dense Context, with back-references ('named above', 'D-22')"
    - "process/gates: no reader-comprehension check before the author's UAT; all checks structural"
    - "eliminated: executor deviation; linters forcing jargon; factual error"
  and_gate: "yes - (1) the content brief without a scenario/pain/plain-vocabulary requirement and (2) the length cap act together: a plain, scenario-led text cannot fit four or five sentences, and a longer text written to the same content brief would still be an abstract mechanism contrast. (3) placement aggravates, (4) the missing comprehension gate explains why it reached UAT."

## Symptoms

expected: Each `### Coming from aggregates` subsection of ADR-0020 to ADR-0024 explains what the aggregate habit is, why it fails here, and what DCB does, so that a reader who knows aggregates grasps the point.
actual: |
  ADR-0020: far too technical; very hard for a reader to grasp the point.
  ADR-0021: slightly clearer, still too technical; hard to take in from this one paragraph alone.
  ADR-0022: correct in principle, but clear only to someone who has already built this with aggregates on the previous Axon version; for everyone else the pain of the problem is not obvious.
  ADR-0023: too technical, the pain is not obvious.
  ADR-0024: too technical, the pain is not obvious.
errors: None reported
reproduction: UAT test 116 (re-check of UAT test 20) - read the five subsections as a reader who knows aggregates
started: Discovered during UAT, after plan 03-26 (gap G-03-20) wrote the subsections

## Eliminated

- hypothesis: the executor of plan 03-26 deviated from the brief and wrote its own technical wording
  evidence: shipped text matches the diagnosis drafts dictated by the plan at 0.71-0.93 word-sequence similarity; the executor only split 2-3 sentence drafts (longest 56-82 words) into 4-5 sentences; 03-26-SUMMARY D1-D3 match the plan
  timestamp: 2026-12-01T00:22:00Z

- hypothesis: the prose gates (Vale, typos, Prettier, checkAdrs) forced the technical vocabulary or the brevity
  evidence: Vale only rejects a few spellings ("denormalised", person names, Latin abbreviations) and Google.Jargon is off; checkAdrs ignores extra paragraphs and level-3 content (prior session); the 3-5 sentence cap is a plan acceptance criterion and template rule, not a linter
  timestamp: 2026-12-01T00:24:00Z

- hypothesis: the subsections are factually wrong about aggregate practice
  evidence: the author's report calls ADR-0022 "correct in principle" and complains about accessibility and missing pain, not accuracy; the claims match concepts.md of the vendored DCB skill (one stream per aggregate as the unit of optimistic locking, saga fallback for cross-entity rules, one event in one stream)
  timestamp: 2026-12-01T00:20:00Z

- hypothesis: placement at the end of Context alone causes the problem
  evidence: the author judged each paragraph on its own ("from this one paragraph alone"); read standalone the paragraphs are still dense (50+ word sentences, undefined DCB terms, no scenario); placement is contributory only
  timestamp: 2026-12-01T00:16:00Z

## Evidence

- timestamp: 2026-12-01T00:05:00Z
  checked: .planning/debug/knowledge-base.md (2 entries) and the upstream session .planning/debug/adrs-lack-aggregate-bridge.md
  found: no KB entry about editorial or ADR content. The upstream session (G-03-20 diagnosis) wrote the per-ADR bridge text itself (per_adr_analysis.*.bridge) and set "Keep each to 3-5 sentences" in placement_rationale; its own drafts already use DCB vocabulary (criteria, consistency marker, append condition, sourcing, knowledge marker, global position)
  implication: known_pattern_candidate none; but the wording under test was authored in the diagnosis, not by the executor - the brief is a prime suspect

- timestamp: 2026-12-01T00:08:00Z
  checked: the five `### Coming from aggregates` subsections (docs/adr/0020..0024) vs adrs-lack-aggregate-bridge.md per_adr_analysis vs 03-26-PLAN.md Task 1 step 1 and Task 2 items 1-4
  found: the shipped paragraphs are near-verbatim transcriptions of the plan's dictated content, which is itself a near-verbatim copy of the diagnosis bridges (ADR-0020, 0022, 0023, 0024 differ only in splitting/joining clauses; ADR-0021 identical in substance)
  implication: the executor followed the plan exactly; the wording, density and vocabulary were fixed upstream (diagnosis -> plan), so the defect is in the brief

- timestamp: 2026-12-01T00:10:00Z
  checked: 03-26-PLAN.md must_haves and acceptance criteria; docs/templates/adr.md guidance comment
  found: must_haves fix "three to five sentences" and list per-ADR mechanism contrasts to carry (knowledge marker vs sequence number, processed-keys set vs key tag, set validation vs append condition, one stream vs multi-tag fact, stream-version vs criteria conflict). Acceptance criteria: heading count, heading position, a punctuation-based sentence counter `[.?!]( |$)` between 3 and 5, no aggregates in Considered Options, front matter unchanged, G-03-20 note. No criterion or guidance names the reader's prior knowledge, a concrete scenario, the consequence the reader would feel (bug, lost update, contention, extra infrastructure), or a ban on DCB terms the reader does not know yet. The template repeats "three to five sentences: what one would do with aggregates, why that is worse here, and what the DCB design does instead" with the same gaps; the only human check is "the author reads ... at re-verification"
  implication: the brief optimised for brevity and mechanism-completeness, measurable by grep, and left comprehension for a reader from aggregates unspecified; the sentence cap pushes content into long compound sentences

- timestamp: 2026-12-01T00:14:00Z
  checked: words per sentence (split at sentence ends) and DCB-only terms in each subsection
  found: |
    ADR-0020 4 sentences, 120 words (25/31/33/31); ADR-0021 5 sentences, 141 words (13/72/21/18/17);
    ADR-0022 4 sentences, 115 words (17/57/24/17); ADR-0023 4 sentences, 140 words (19/51/50/20);
    ADR-0024 4 sentences, 129 words (24/34/54/17). Every subsection has at least one sentence of 50+ words.
    Terms a reader from aggregates has not met yet, used without explanation: criteria/criterion, consistency marker,
    knowledge marker, global position, append condition, conditional append, sourcing/sources, boundary, tag isolation,
    journal, stream identity, stored contract, one-way; internal references "named above", "D-22". No subsection names a
    person, a concrete moment ("two students click Subscribe for the last seat") or a user-visible consequence (an
    overbooked course, two courses with one name, a lost or duplicated subscription, a hot stream)
  implication: the "why it fails" half is stated as a mechanism inside DCB vocabulary, not as pain the reader recognises from their own aggregate code; the half about DCB depends on vocabulary the reader is about to learn

- timestamp: 2026-12-01T00:16:00Z
  checked: Context sections before each subsection (docs/adr/0020..0024 lines 9 to the subsection)
  found: each subsection sits at the END of Context, after dense DCB-internal setup (ADR-0024: AXONIQ-4005, CommandExecutionException, UP-0003, append condition bound to the old consistency marker; ADR-0020: ADR-0006 decorator, maxContexts, namespace and tag key one-way). ADR-0021's bridge points back with "the second source of truth named above". The bridge is a coda for a reader who already followed the technical context, not an entry point for a reader who has not
  implication: placement (prescribed by the diagnosis placement_rationale and the template) adds to the problem: the reader from aggregates meets the hardest text first, and the bridge leans on it

- timestamp: 2026-12-01T00:18:00Z
  checked: ADR-0026 (quick task 261130-rko, written after the template guidance landed) and its PLAN must_haves and gate
  found: ADR-0026's `### Coming from aggregates` has 4 sentences, 198 words (61/74/37/26), terms criteria/sources/locks/union/axis; the rko plan copied "three to five sentences" from the template, named ADR-0020..0024 as the style model ("ADR-0020..0024 measure 4, 5, 4, 4, 4") and gated with the same sentence-end counter
  implication: the recurrence guard installed for G-03-20 (template comment + ROADMAP DOC-03 clause + sentence-count gate pattern) now reproduces the defect in every new ADR; ADR-0026 has the same defect although UAT test 116 did not cover it

- timestamp: 2026-12-01T00:20:00Z
  checked: the benchmark the author named in UAT test 20 ("Killing the Aggregate"), through dcb.events (course-subscriptions example, aggregates topic) and the vendored skill .claude/skills/dynamic-consistency-boundaries/references/concepts.md
  found: the article and dcb.events teach through one concrete scenario of this very domain (a course holds at most N students, a student joins at most M courses) and a dilemma: put the subscription in the Course aggregate and the student limit cannot be checked; in the Student aggregate and capacity cannot be checked; a Subscription aggregate does not help; one big aggregate kills parallelism; a saga brings compensation and temporary inconsistency. Only then DCB. concepts.md introduces each DCB term (tag, criterion, criteria, consistency marker) with a definition and a worked example before using it
  implication: the benchmark conveys "pain" as a modelling dilemma with consequences the reader recognises; the shipped subsections skip the dilemma and the consequences and jump to the mechanism

- timestamp: 2026-12-01T00:22:00Z
  checked: word-sequence similarity (difflib) between adrs-lack-aggregate-bridge.md per_adr_analysis bridges and the shipped subsections; sentence structure of the drafts
  found: similarity 0.76 (0020), 0.72 (0021), 0.80 (0022), 0.71 (0023), 0.93 (0024). The drafts were 107-127 words in 2-3 sentences with the longest sentence 56-82 words; the executor split them into 4-5 sentences without changing vocabulary
  implication: the density and vocabulary originate in the diagnosis drafts; the executor made them slightly more readable, not less. The defect was injected at diagnosis time and carried unchanged by the plan

- timestamp: 2026-12-01T00:24:00Z
  checked: grep for reader-oriented requirements (scenario, concrete, pain, plain language, jargon, define, audience, reader) in docs/templates/adr.md, 03-26-PLAN.md, adrs-lack-aggregate-bridge.md and the ROADMAP DOC-03 row
  found: the only occurrences of "scenario" say the opposite: "the full comparison per scenario belongs to the documentation (DOC-07, DOC-08)" (template, plan x3, ROADMAP). "plain words" in the plan means only words Vale accepts ("copied", not "denormalised"). "Write it as a reader-facing explanation in the voice of the ADR" - the ADR house voice is the dense formal style of the surrounding Context. Nothing asks for the reader's prior knowledge, a concrete moment, a consequence the reader would feel, or a definition of DCB terms on first use. Vale Google.Jargon is off (.vale.ini:71). REQUIREMENTS DOC-07 "Comparison with the Axon 4 aggregate approach for each scenario" is Phase 13
  implication: the brief explicitly routed the scenario (the carrier of the pain) out of the ADRs and kept only the abstract contrast in them

- timestamp: 2026-12-01T00:26:00Z
  checked: 03-26-SUMMARY.md coverage D1-D3, 03-VERIFICATION.md rows 9-10, UAT test 116 expected text
  found: D1-D3 verified by awk heading/sentence counts, grep, checkAdrs, Vale, typos, build (human_judgment false); VERIFICATION row 9 "Headings exist in all five ADRs. Editorial quality is a human item."; the verifier's pre-reading in test 116 checked that the listed contrasts are present ("all five do (four sentences each; ...)"), not that a reader from aggregates understands them. No independent reader-simulation review ran before the author's UAT
  implication: every gate between the brief and the author measured presence and form; comprehension was first measured by the author, so the defect reached UAT (why not caught)

## Resolution

root_cause: |
  The brief, not the wording of the executor. Plan 03-26 and the template turned "explain the decision to a reader who
  knows aggregates" into a length-capped mechanism checklist, and dictated text that was already written in DCB
  vocabulary. Contributing causes (AND-gate, at least the first two together):
  (1) Brief content (planning): the G-03-20 diagnosis (adrs-lack-aggregate-bridge.md per_adr_analysis) drafted each
      bridge as an abstract mechanism contrast in DCB terms (criteria, consistency marker, knowledge marker, append
      condition, sourcing, boundary, tag isolation), and plan 03-26 dictated those drafts nearly verbatim (similarity
      0.71-0.93). The three slots "what one would do with aggregates / why that is worse / what DCB does" describe slots,
      not a reader: nothing asks for a concrete moment of this domain, the consequence the reader would feel (an
      overbooked course, two courses with one name, a lost or doubled subscription, a hot registry stream, a
      compensating saga) or a definition of each DCB term on first use. The brief even routed "the full comparison per
      scenario" out of the ADRs to DOC-07/DOC-08 (Phase 13), so the carrier of the pain was excluded by rule.
  (2) Format cap (planning): "short bridging paragraph" from the UAT 20 resolution became "3-5 sentences" in the
      diagnosis, a punctuation-based sentence-count gate in the plan, and a rule in docs/templates/adr.md. Three moves
      (habit, pain, DCB answer) for a non-trivial contrast in four or five sentences produce 50-72-word sentences in
      every subsection; one paragraph is too little room for a scenario, and the cap removed it.
  (3) Placement (artifact, contributory): the subsection sits at the end of a dense DCB-internal Context and leans on it
      ("the second source of truth named above", "D-22"), so it reads as a coda for someone who followed the technical
      text, not as an entry point for someone who has not.
  (4) Gates (why not caught): plan acceptance criteria, the SUMMARY coverage, the phase verifier and the UAT pre-reading
      all checked presence, position, sentence count and contrast tokens; no reader-comprehension check ran before the
      author's UAT.
  The recurrence guard of G-03-20 (template comment, ROADMAP DOC-03 clause, sentence-count gate pattern) now propagates
  the same defect: ADR-0026 (quick task 261130-rko) copied the format and has 198 words in four sentences (61/74/37/26).
fix: "(not applied - find_root_cause_only)"
verification: ""
files_changed: []

fix_direction:
  principle: "Do not dictate finished prose in the plan again (dictated drafts were part of the cause). Specify the reader and the moves, then gate with a reader test."
  reader: "knows Axon 4 style aggregates (one aggregate per entity, one stream, version conflicts, sagas); has not read about DCB; does not know criteria, consistency marker, append condition, sourcing, tag"
  moves_per_subsection:
    - "one concrete moment of the courses domain (who does what at the same time)"
    - "how an aggregate design models it, in the reader's own terms"
    - "what goes wrong, as a consequence the reader would feel (wrong data, a failed request, a hot spot, extra infrastructure, a compensating saga)"
    - "what the DCB design does, with each DCB term either avoided or explained in the same sentence"
    - "optionally a link to the DCB skill concepts or, later, to DOC-07/DOC-08"
  per_adr_pain_to_show:
    ADR-0020: "Inverted contrast: with aggregates 'why was the 31st student rejected?' is answered by replaying one stream up to the version the command saw; a DCB decision read facts of a course and of a student at once, so nothing records that view unless it is written down. Say plainly that this is a cost DCB adds and the record pays it; then why the record does not disturb business decisions."
    ADR-0021: "The client times out and sends 'subscribe Alice to course X' again. Which aggregate remembers the key, the course or the student? A deduplication table is a second write: a crash between it and the event append either loses the subscription or lets the repeat through. DCB: the key is one more label on the subscription event, checked by the same decision that checks seats, in one atomic write."
    ADR-0022: "Two admins create 'Event Modeling' and 'event modeling' at the same moment. Each course aggregate sees only itself, so both succeed. Workarounds: a name table updated afterwards (window for duplicates), one registry aggregate (every course creation in the system queues behind it), or a reservation saga (reserve, create, release on failure). DCB: the create decision asks 'does any course already have this name?' and the write fails if one appeared meanwhile; hence the normalised name is the key and cannot change later."
    ADR-0023: "'Alice subscribes to course X' is one fact. With aggregates it lands in one stream only, so the other side needs a second event, a saga, or copied data. DCB: one event labelled with both the course and the student; the labels become part of the stored contract this ADR governs."
    ADR-0024: "Forty students try to take the last ten seats. With a Course aggregate they conflict on the course's version, which is fine; but an unrelated change to the same course conflicts too, and the per-student limit lives in another aggregate and cannot conflict at all (saga). DCB: only commands that read the same facts conflict, so the retry policy has to handle exactly the real races, and a bounded retry ends in a clear 'too busy' answer."
    ADR-0026: "Same defect, outside UAT test 116 scope; include it in the rewrite."
  recurrence_guard:
    - "docs/templates/adr.md: replace 'three to five sentences' and the three slots with the reader definition and the moves above; drop the 'scenario belongs to DOC-07/DOC-08' sentence or narrow it to 'diagrams and code snippets'"
    - ".planning/ROADMAP.md DOC-03 row: same change to the content clause"
    - "Plan gates: replace the sentence-count gate with an independent fresh-agent reader test (the agent gets only the subsection and the reader definition and must restate the scenario, the aggregate failure and the DCB answer) plus a check that no undefined DCB term appears"
  author_decisions_needed:
    - "Length and form: how much room the subsection may take (for example 2-4 short paragraphs) and whether it may move to the top of Context"
    - "Boundary with DOC-07/DOC-08 (Phase 13): a per-ADR scenario is now required in the ADR; the diagrams and snippets stay in Phase 13"
