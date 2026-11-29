---
phase: 03-command-walking-skeleton
plan: 25
subsystem: testing
tags: [qodana, axon-framework-plugin, adr, static-analysis, intellij-inspections]

requires:
  - phase: 03-command-walking-skeleton
    provides: "All Phase 3 sources (plans 03-21, 03-23, 03-24 merged into the base) and quick task 261126-pf1 (profile, entry points, pinned Axon plugin)"
provides:
  - "Phase-end proof that scripts/qodana.sh exits 0 with zero findings, 53 modules and the pinned Axon plugin loaded"
  - "Probe evidence that the pinned plugin alone covers every Axon annotation Phase 3 uses"
  - "ADR-0018 Confirmation amended with the phase-end run"
affects: [phase-04, qodana-gate, adr-0018]

actuals:
  tokens: 900
  tasks: 2
  commits: 1
plan_head_before: 5cef6e00113191b872881a438d4a6950891bc425
plan_head_after: 6008104200452c7d25bf39c57f5d159eb5b11fa1

tech-stack:
  added: []
  patterns:
    - "Phase-end gate confirmation: run the launcher on the committed HEAD, then a probe copy outside the repository with one unannotated control member"

key-files:
  created: []
  modified:
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md

key-decisions:
  - "No Axon annotation added to .qodana/entry-points.xml; the pinned plugin remains the only Axon mechanism"

requirements-completed: [TEST-06]

coverage:
  - id: D1
    description: "scripts/qodana.sh exits 0 on the phase's final HEAD (0 problems, 53 modules, no baseline, no suppression, plugin loaded)"
    requirement: TEST-06
    verification:
      - kind: other
        ref: "scripts/qodana.sh (exit 0, 'Analysis results: 0 problem detected', Modules.json holds 53 modules, idea.log names Axon Framework 0.10.1)"
        status: pass
    human_judgment: false
  - id: D2
    description: "A probe copy with one unannotated unused private function reports only that function (UnusedSymbol and its Annotator duplicate); no annotated Axon member is reported"
    requirement: TEST-06
    verification:
      - kind: other
        ref: "scripts/qodana.sh <probe copy under $HOME/.cache> (exit 255, qodana.sarif.json holds exactly 2 results, both at the control function)"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0018 Confirmation names the phase-end run and its result; checkAdrs and checkQodanaProfile stay green"
    requirement: TEST-06
    verification:
      - kind: other
        ref: "mise x -- ./gradlew spotlessApply checkAdrs checkQodanaProfile --console=plain (BUILD SUCCESSFUL); grep -c 'phase-end' ADR-0018 prints 2"
        status: pass
    human_judgment: false

duration: 9min
completed: 2026-11-29
status: complete
---

# Phase 3 Plan 25: Phase-End Qodana Confirmation Summary

**Qodana gate confirmed green on Phase 3's final sources (0 problems, 53 modules, pinned Axon plugin loaded), with a probe proving the plugin alone covers all six Axon annotations the phase uses, recorded in ADR-0018**

## Performance

- **Duration:** 9 min
- **Started:** 2026-11-29T03:15:30Z
- **Completed:** 2026-11-29T03:24:30Z
- **Tasks:** 2
- **Files modified:** 1

## Accomplishments

- `scripts/qodana.sh` on the committed HEAD `5cef6e0` exited 0: "Analysis results: 0 problem detected", `courses` profile applied, no baseline, `failThreshold: 0`, 53 modules in `projectStructure/Modules.json`, and `Axon Framework (io.axoniq.ide.intellij, 0.10.1)` in `idea.log`.
- Probe on a `git archive HEAD` copy under `$HOME/.cache/axon5-dcb-courses/p25/probe` (not in the repository): one unannotated, unused private function added to `CreateCourseHandler`. The launcher exited 255 with exactly two results, both for that function (`UnusedSymbol` and its `Annotator` duplicate). No member carrying `@CommandHandler` (4 occurrences), `@EventSourcingHandler` (8), `@EventCriteriaBuilder` (4), `@ForcedEntityCreator` (4), `@InjectEntityId` (2) or `@EventSourced` (4) was reported.
- `grep -c 'itemvalue="org.axonframework' .qodana/entry-points.xml` prints 0; the list still holds `Bean` and `DynamicPropertySource` only, and `checkQodanaProfile` is green.
- ADR-0018's Confirmation now records the phase-end run (date, commit, module count, result, probe outcome).

## Task Commits

1. **Task 1: Run the gate on the phase's final HEAD and probe the plugin coverage** - no commit (verification only; its declared file is the ADR, amended in task 2 with the evidence)
2. **Task 2: Amend ADR-0018 with the phase-end confirmation** - `6008104` (docs)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` - Confirmation amended with the phase-end run, replacing the forward-looking sentence about plan 03-25.

## Decisions Made

None - followed plan as specified. No finding appeared, so no source was fixed and no suppression, baseline, exclusion or entry point was added.

## Deviations from Plan

None - plan executed exactly as written.

The first probe used a control function returning the constant `42`, which also tripped `SameReturnValue`. That came from the shape of the control, not from the plugin; the control was changed to `private fun probeControlUnused(value: Int): Int = value + 1` and the probe rerun, giving exactly the two expected results. Both runs are described in the ADR. This is a probe refinement, not a deviation from the plan.

## Issues Encountered

None. The `.idea/` directory that the launcher writes into the probe copy was removed before the second probe run, as the launcher refuses a directory that already contains it.

## User Setup Required

None - no external service configuration required.

## Known Stubs

None.

## Threat Flags

None. The plan touched only documentation; T-03-29 stays mitigated by the unchanged pin, the checksum-verified mount and the `checkQodanaProfile` rejection of Axon entry points (all exercised by the green run).

## Next Phase Readiness

The required Qodana gate is green on all Phase 3 sources, so the phase can close on D-27. Evidence logs stay outside the repository under `$HOME/.cache/axon5-dcb-courses/p25/` (`run1.log`, `run1.sarif.json`, `probe.log`, `probe2.log`).

## Self-Check: PASSED

- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` exists and contains the phase-end paragraph.
- Commit `6008104` is an ancestor of HEAD.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-29*
