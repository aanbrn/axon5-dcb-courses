---
phase: 03-command-walking-skeleton
plan: 29
subsystem: docs
tags: [adr, uuidv7, identifierfactory, uuidgenerator, security-register, gap-closure]

requires:
  - phase: 03-command-walking-skeleton
    provides: "UuidGenerator extension point and its UUIDv7 default (plan 03-27), UuidGeneratorIdentifierFactory and IdentifierArchitectureTest (plan 03-28)"
provides:
  - "ADR-0025: the one identifier source, the author's decisions of 2026-11-30 (scope, one source, names, identifier formats)"
  - "Dated notes in ADR-0007, ADR-0020 and ADR-0021 pointing to ADR-0025, no decision changed"
  - "T-03-16 and AR-03-03 rationale on UUIDv7 keys from UuidGenerator.unguessable()"
  - "IDEM-04 standing obligation in the ROADMAP for the factory move, the frontend keys and the Phase 6 check"
affects: [phase 4 query service (moves the factory into a shared module), phase 5 frontend keys, phase 6 built images]

plan_head_before: 0eea2466530c91e612a7b6820c1fb93fc33a6718
plan_head_after: 1e36f4efffe57d96fcd1fdfb251155ccfdcfa9d5

actuals:
  tokens: 9000
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns:
    - "Update note form in ADR More Information: dated bullet naming plan and gap, stating that no decision changed"

key-files:
  created:
    - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  modified:
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0020-decision-records-as-diagnostic-events.md
    - .planning/ROADMAP.md
    - .planning/phases/03-command-walking-skeleton/03-SECURITY.md

key-decisions:
  - "ADR-0025 states the UUIDv7 scope, the kernel UuidGenerator extension point and its names as the author's decisions of 2026-11-30, dated and attributed"
  - "ADR-0025 records ULID as covered by the chosen design and KSUID and other formats that are not 128 bits as rejected, with the boundary: the 128-bit UUID value type is fixed, UuidGenerator varies how the bits are generated"
  - "The factory stays in the command service until the second service JVM arrives; the IDEM-04 ROADMAP row obliges that phase to move it"

patterns-established:
  - "Standing obligations for later phases live in the ROADMAP Cross-Cutting Conventions row of the requirement and cite the ADR"

requirements-completed: [IDEM-04, DOC-03]

coverage:
  - id: D1
    description: "ADR-0025 records the decisions, the design, the identifier-format decision, the lazy selection, the lock, the options, the out-of-scope sites and the confirmation; it passes checkAdrs, Prettier, Vale and typos"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck; mise x -- vale --no-global --config .vale.ini docs/adr/; mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0007, ADR-0020 and ADR-0021 carry a dated pointer to ADR-0025, with status and date unchanged"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "grep -c 'ADR-0025' on the three ADRs prints 1 each; front matter dates of ADR-0007 and ADR-0020 unchanged"
        status: pass
    human_judgment: false
  - id: D3
    description: "T-03-16 and AR-03-03 rest on UUIDv7 keys from UuidGenerator.unguessable(), with a rationale update subsection"
    requirement: IDEM-04
    verification:
      - kind: other
        ref: "grep '^| T-03-16 ' and '^| AR-03-03 ' in 03-SECURITY.md each contain UUIDv7; '### Rationale update (plan 03-29' count 1"
        status: pass
    human_judgment: false
  - id: D4
    description: "The IDEM-04 ROADMAP row obliges later phases: one generator, one factory per JVM, the factory move in Phase 4, UUIDv7 frontend keys in Phase 5, the Phase 6 check"
    requirement: IDEM-04
    verification:
      - kind: other
        ref: "grep '^| IDEM-04 |' .planning/ROADMAP.md | grep -c UuidGenerator prints 1"
        status: pass
    human_judgment: false
  - id: D5
    description: "The full build passes at the wave-3 boundary"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew build --console=plain (exit 0, 12m 27s)"
        status: pass
    human_judgment: false
  - id: D6
    description: "ADR-0025 reads as a reference-quality record of the decisions"
    verification: []
    human_judgment: true
    rationale: "Whether the prose is accurate to the author's decisions and reads well is an editorial judgment no test asserts"

duration: 55min
completed: 2026-11-30
status: complete
---

# Phase 3 Plan 29: ADR-0025 and the identifier standing obligation Summary

**ADR-0025 records the one-generator UUIDv7 decision (the kernel `UuidGenerator` extension point, its ServiceLoader selection, the lock and the lazy selection, ULID covered, KSUID rejected), with pointers in ADR-0007, ADR-0020 and ADR-0021, a UUIDv7 basis for T-03-16 and AR-03-03, and an IDEM-04 obligation for Phases 4 to 6.**

## Performance

- **Duration:** about 55 min, of which the full build took 12m 27s
- **Tasks:** 2
- **Files modified:** 6 (1 created, 5 modified)

## Accomplishments

- ADR-0025 (new): context from the UAT question and the persisted identifiers, drivers, 11 options, the author's decisions of 2026-11-30 (scope, one source, names; identifier formats with the ULID and KSUID outcome and the boundary of the extension point), the design with the lock around `timeOrdered()` and the lazy `instance`, placement of the factory with the move criterion, consequences including the out-of-scope third-party sites, confirmation by the tests and the architecture rule of plans 03-27 and 03-28, and Pros and Cons blocks with ULID and KSUID headings.
- ADR-0007, ADR-0020 and ADR-0021 each end More Information with a dated note that points to ADR-0025 and says that no decision changed; status and date stay.
- 03-SECURITY.md: T-03-16 and AR-03-03 rewritten on UUIDv7 keys with 74 fresh random bits, new subsection "Rationale update (plan 03-29, UAT gap G-03-114)".
- ROADMAP IDEM-04 row: obligations for the one generator, one factory per JVM, the Phase 4 factory move, UUIDv7 frontend keys (Phase 5) and the Phase 6 ServiceLoader check.

## Task Commits

1. **Task 1: ADR-0025, the ADR-0021 pointer and the IDEM-04 obligation** - `0b621cd` (docs)
2. **Task 2: ADR-0007 and ADR-0020 pointers, T-03-16 and AR-03-03 on UUIDv7 keys** - `1e36f4e` (docs)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `docs/adr/0025-uuidv7-identifiers-from-one-generator.md` - the decision record
- `docs/adr/0021-idempotency-keys-inside-the-decision.md` - dated pointer
- `docs/adr/0007-kotlin-ids-tags-and-serialization.md` - dated pointer
- `docs/adr/0020-decision-records-as-diagnostic-events.md` - dated pointer (the earlier note of plan 03-26 is kept)
- `.planning/ROADMAP.md` - IDEM-04 row of Cross-Cutting Conventions, content edit only
- `.planning/phases/03-command-walking-skeleton/03-SECURITY.md` - T-03-16, AR-03-03 and the rationale update subsection

## Decisions Made

- Test and rule names in the Confirmation follow the SUMMARYs of plans 03-27 and 03-28 and the test sources (`Version7UuidGeneratorTest`, `UuidGeneratorTest`, `IdempotencyKeyTest`, `TypeIdPropertyTest`, `UuidGeneratorIdentifierFactoryTest`, `CommandServiceComponentTest`, `CommandServiceIntegrationTest`, `IdentifierArchitectureTest`, `CatalogueArchitectureTest`).
- The ADR names no hypothetical ULID variant class, as the plan requires.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Vale spelling errors in the first draft of ADR-0025**
- **Found during:** Task 1 verification
- **Issue:** Vale.Spelling rejected "JDK's", "JUG's", "appender's" and "unguessability", and Google.We warned on the quoted author question ("do we use").
- **Fix:** Reworded to "the random UUID factory of the JDK", "the JUG `timeBasedEpochGenerator()`", "the events that entity handlers append" and "identifiers that cannot be guessed"; the author's UAT question is paraphrased, not quoted.
- **Files modified:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
- **Verification:** Vale reports 0 errors and 0 warnings over `docs/adr/`.
- **Committed in:** `0b621cd` (part of the Task 1 commit)

---

**Total deviations:** 1 auto-fixed (1 bug in the draft, before commit)
**Impact on plan:** none; wording only.

## Issues Encountered

- The worktree sandbox refuses compound git commands, so the plan-head ledger was written from the known base commit `0eea246`, and git commands ran one at a time.
- The plan's `git diff --stat HEAD~2 -- docs/adr/` check was run against the base commit instead (`0eea246..HEAD`): it lists only 0007, 0020, 0021 and the new 0025.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Every item of the G-03-114 "missing" list is covered with plans 03-27 and 03-28, within the scope the author decided.
- Phase 4 planning reads the factory move and the one-source rule from the IDEM-04 ROADMAP row; Phase 5 the UUIDv7 frontend keys; Phase 6 the ServiceLoader check in the built images.
- `scripts/qodana.sh` belongs to the post-merge gate (ADR-0018) and was not run here; the plan changes documentation only.

## Self-Check: PASSED

- `docs/adr/0025-uuidv7-identifiers-from-one-generator.md` exists; commits `0b621cd` and `1e36f4e` are ancestors of HEAD.
- Acceptance criteria re-run: title count 1, `IdentifierFactory` 17, distinct names 5, `2026-11-30` 5, `IdentifierArchitectureTest` 2, out-of-scope sites 2, ULID and KSUID present in Considered Options, Decision Outcome and Pros and Cons headings, `format-agnostic` 1, lazy 1, `IllegalStateException` 1, `lock` 6, `timeBasedEpochGenerator` 2, `### Coming from aggregates` 0, ADR-0021 pointer 1, ROADMAP IDEM-04 `UuidGenerator` 1, highest ADR number `0025`, ADR-0007 and ADR-0020 pointers 1 each with front matter dates unchanged, T-03-16 and AR-03-03 `UUIDv7` 1 each, rationale update heading 1.
- `checkAdrs`, `spotlessCheck`, Vale over `docs/adr/` and typos exit clean; `./gradlew build` exits 0.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-30*
