---
phase: 03-command-walking-skeleton
plan: 20
subsystem: docs
tags: [adr, madr, decision-records, idempotency, event-versioning, retry, dcb]
status: complete

requires:
  - phase: 03-command-walking-skeleton
    provides: "The mechanisms the ADRs describe: decision record publication (03-07), central idempotency (03-13), event catalogue and golden files (03-14), decision reference (03-16), the Axon Server proofs (03-17, 03-18), conflict retry (03-05), course values (03-03)"
provides:
  - "ADR-0020: DecisionRecorded as a best-effort diagnostic event in the DCB context, with the rejected separate context and the probe evidence"
  - "ADR-0021: the idempotency key enforced inside the decision (metadata, central interceptor, key tag, fingerprints, no replay of rejections)"
  - "ADR-0022: valid-by-construction command values, bounds and the one-way course-name normalisation"
  - "ADR-0023: minimal permissive events, the versioning policy, golden files and the Phase 3 event table"
  - "ADR-0024: handling-side bounded conflict retry with capped full jitter and the typed command overload"
affects: [03-19, 03-23, phase-04, phase-05, phase-08, phase-09, phase-11]

plan_head_before: 5fd62db13b7de473f9d4eeaa98e19e8d884219b3
plan_head_after: edd2fc7e16f22ed86b4b020753c07a6b880805a4

actuals:
  tokens: 13400
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns:
    - "An ADR states what was built and names the test or rule that confirms each claim in its Confirmation section"
    - "ADR prose passes Vale and typos, Prettier layout at 120 columns, and checkAdrs"

key-files:
  created:
    - docs/adr/0020-decision-records-as-diagnostic-events.md
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/adr/0022-valid-by-construction-command-values.md
    - docs/adr/0023-event-catalogue-and-versioning.md
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  modified: []

key-decisions:
  - "The five ADRs keep the fixed numbers 0020 to 0024 and the planned file names, because plan 03-19 links them from the Event Modeling pages and plan 03-23 from the register-student page"
  - "ADR-0023 says openly that the naming rule (subject plus past-tense verb) is only a review convention: MessageArchitectureTest checks the declared name equals the class name, nothing checks the grammar"
  - "ADR-0024 refines the retry sketched in ADR-0006 instead of superseding it; ADR-0006 is not edited because it is outside this plan's files"
  - "The probe evidence in ADR-0020 quotes only the public outputs recorded in CONTEXT.md (maxContexts, maxReplicationGroups, the 403 and error code AXONIQ-1700); no token, workspace identifier or node name appears (T-03-25)"

patterns-established:
  - "Where a mechanism has a measured margin (the 40-way race at maximum attempts 7, 7, 8, 7, 8 against a limit of 26), the ADR records the measurement next to the derivation"

requirements-completed: [DEMO-01, IDEM-01, SUBS-07]

coverage:
  - id: D1
    description: "ADR-0020 records decision records as best-effort DecisionRecorded events in the DCB context, the rejected separate context with the probe evidence, the unneeded RecordDecision fallback and a Confirmation that names the isolation, publisher and integration tests"
    requirement: DEMO-01
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck --console=plain"
        status: pass
      - kind: other
        ref: "grep -c 'AXONIQ-1700' docs/adr/0020-decision-records-as-diagnostic-events.md (2)"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0021 records the key as the only, mandatory, permanent idempotency mechanism inside the decision, with fingerprints, idempotency-key-reused, no replay of rejections and the K1 fallback that was not needed"
    requirement: IDEM-01
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck --console=plain"
        status: pass
      - kind: other
        ref: "grep -c 'idempotency-key-reused' docs/adr/0021-idempotency-keys-inside-the-decision.md (2)"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0022, ADR-0023 and ADR-0024 record the value, event and retry decisions with their rejected alternatives, evidence and enforcing tests; numbering runs 0001 to 0024 without a gap"
    requirement: SUBS-07
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs (exit 0); highest ADR number 0024; grep NFKC in ADR-0022 (5); grep UP-0003 in ADR-0024 (6)"
        status: pass
    human_judgment: false
  - id: D4
    description: "Whether each ADR explains its decision clearly enough for a reader who moves from aggregates to DCB, and whether the prose reads as a reference-quality record"
    verification: []
    human_judgment: true
    rationale: "Clarity and reasoning quality are editorial judgements that Vale, typos, Prettier and checkAdrs cannot assert; the first reader to meet them is the author"

duration: 22min
completed: 2026-11-27
---

# Phase 3 Plan 20: ADR-0020 to ADR-0024 Summary

**Five accepted MADR records, written after the mechanisms exist, that explain the diagnostic `DecisionRecorded` journal event, the in-decision idempotency key, valid-by-construction values with one course-name normalisation, the minimal permissive event catalogue with golden files, and the handling-side full-jitter retry with a typed overload.**

## Performance

- **Duration:** about 22 min
- **Started:** 2026-11-27T11:00:00Z (approximate, not captured at launch)
- **Completed:** 2026-11-27T11:22:00Z
- **Tasks:** 2
- **Files modified:** 5 (all created)

## Accomplishments

- ADR-0020 states the storage answer that ADR-0006 left to Phase 3: a technical event with one tag in the namespace `courses-diagnostics`, published outside the unit of work through a bounded queue and one worker. It records the separate context that was rejected with the public probe output (`maxContexts: 1`, `403 [AXONIQ-1700]`), the unneeded `RecordDecision` fallback, the `commandId` and `attempt` reference on every event, the knowledge marker and the `token <= knowledgeMarker` reconstruction convention that plan 03-18 pinned.
- ADR-0021 states why the check for a used key sits inside the DCB boundary: Axon merges the criteria of every source call of a unit of work into the append condition, so concurrent same-key requests conflict and the loser's retry finds the winner. It records the three answers of the interceptor, the restoration of the success from the sealed result type, the fingerprint format, that rejections are not replayed (with the amended success criterion 3 wording), and the K1 fallback that was not needed.
- ADR-0022 records that input validation is not a business rejection, the bounds of D-15, and the one-way normalisation with the collapse-before-trim order that keeps it idempotent, the rejected ICU4J case folding and the unneeded hash fallback (the tag limits probe).
- ADR-0023 records the naming rule, permissive types, minimal facts with the one allowed copy of data, the versioning policy (optional field with a default keeps the version, anything else is a new version plus an upcaster), the golden-file contract, the Phase 3 event table and that the actor goes into metadata, never the payload.
- ADR-0024 records the handling-side placement at `Int.MIN_VALUE + 10`, the derivation of the defaults (5 ms, 250 ms, 25 retries) and their measurement (maximum attempt 7, 7, 8, 7 and 8 against a limit of 26 in five 40-way runs), the typed `CommandOverloaded` failure that is not a business rejection, and the removal criteria of UP-0003.
- Every ADR has `status: "accepted"`, names its decision IDs in `decision-makers`, has a Confirmation section that names real test classes and rules, and passes `checkAdrs`, Spotless, Vale, typos and editorconfig-checker.

## Task Commits

1. **Task 1: Decision records and idempotency are explained** - `2bbe613` (docs)
2. **Task 2: Values, events and retries are explained** - `edd2fc7` (docs)

**Plan metadata:** the SUMMARY commit that follows this file (docs: complete plan)

## Files Created/Modified

- `docs/adr/0020-decision-records-as-diagnostic-events.md` - D-01 to D-06
- `docs/adr/0021-idempotency-keys-inside-the-decision.md` - D-07 to D-12
- `docs/adr/0022-valid-by-construction-command-values.md` - D-13 to D-15
- `docs/adr/0023-event-catalogue-and-versioning.md` - D-19 to D-25
- `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md` - D-33 and D-34

## Decisions Made

See `key-decisions`. In short: numbers and file names are fixed for the sibling plans; the naming rule is documented as a review convention because no test checks the grammar; ADR-0024 refines ADR-0006 without editing it; only public probe output is quoted.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Prose gate findings in the new ADRs**
- **Found during:** Task 1 and Task 2 (verification, the same Vale and typos gates that the pre-commit hook runs)
- **Issue:** Vale reported the words "tokened", "unsubscription", "denormalisation", "deserialise", "deserialising" and "injectable" as spelling errors and the capital letter "I" as a first-person pronoun warning.
- **Fix:** Reworded in place ("a container that holds a token", "after the student unsubscribed", "convenience copies of data", "read back", "can be replaced in tests", "the Turkish dotted capital letter").
- **Files modified:** the five ADRs (before their commits)
- **Verification:** `vale --no-global --config .vale.ini docs/adr/002*.md` reports 0 errors, 0 warnings; typos and editorconfig-checker are clean.
- **Committed in:** `2bbe613` and `edd2fc7`

**2. [Rule 3 - Blocking] Lines longer than 120 columns**
- **Found during:** verification
- **Issue:** The first drafts had about 60 lines of 121 to 141 columns. Prettier runs with `proseWrap: preserve` and the editorconfig line-length check is off, so no gate fails, but every other ADR keeps to 120.
- **Fix:** Reflowed the five files once with the repository's own Prettier version and configuration (`--prose-wrap always`); the output is stable under the Spotless Prettier step (`preserve`).
- **Files modified:** the five ADRs (before their commits)
- **Verification:** `spotlessCheck` green; no line above 120 columns.
- **Committed in:** `2bbe613` and `edd2fc7`

---

**Total deviations:** 2 auto-fixed (both Rule 3, formatting and wording)
**Impact on plan:** none on scope or content.

## Issues Encountered

- `git commit` runs lefthook (format, gitleaks, reuse, typos, vale) and all five checks passed on both commits.
- The full `./gradlew check` was not run: the plan changes Markdown only, and the plan's own verify command (`checkAdrs spotlessCheck`) plus Vale and typos cover the changed files.

## Known Stubs

None.

## Threat Flags

None. T-03-25 is mitigated: ADR-0020 quotes only `maxContexts`, `maxReplicationGroups`, the `403` and the error code from the recorded probe, and no token, workspace identifier or node name; gitleaks passed on both commits. T-03-SC: no package was installed.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plans 03-19 and 03-23 can link ADR-0020 to ADR-0024 by the fixed numbers and file names.
- `checkAdrs` sees 0001 to 0024 without a gap. Plan 03-25 only amends ADR-0018, so no number is open.
- Phase 4 reads `DecisionRecorded` through a streaming processor filtered on the namespace; Phase 5 maps `idempotency-key-reused` to 422 and the overload to 503 with `Retry-After`; Phase 11 relies on the `token <= knowledgeMarker` convention recorded in ADR-0020.

## Self-Check: PASSED

- FOUND: the five ADR files under `docs/adr/`.
- FOUND: commits `2bbe613` and `edd2fc7`, both ancestors of HEAD.
- Acceptance criteria: `AXONIQ-1700` in ADR-0020 2; `idempotency-key-reused` in ADR-0021 2; a Confirmation heading in ADR-0020 1; highest ADR number 0024; `NFKC` in ADR-0022 5; `UP-0003` in ADR-0024 6; `checkAdrs spotlessCheck` BUILD SUCCESSFUL.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-27*
