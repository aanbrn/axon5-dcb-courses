---
phase: quick-261220-b9r
verified: 2026-12-20T12:00:00Z
status: passed
score: 8/9 must-haves verified
covered_files:
  - ".planning/quick/261220-b9r-fix-the-twenty-defects-found-by-the-adr-/261220-b9r-PLAN.md"
  - ".planning/quick/261220-b9r-fix-the-twenty-defects-found-by-the-adr-/261220-b9r-SUMMARY.md"
  - "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
  - "governance/governed-paths.txt"
  - "scripts/apply-github-settings.sh"
  - "scripts/governance/check-pr.sh"
  - "scripts/lint.sh"
covered_digest: "v4:sha256:0feecec6cdf9069b444dde3707d6fc3046f443d96556d3b98a1f79b9a0055936"
behavior_unverified: 0
overrides_applied: 0
gaps:
  - truth: "No text this task touches or makes false states something the repository contradicts (texts the fixes would leave false are corrected)"
    status: partial
    reason: "Removing NEVER_EXEMPT_PATHS (D-08) left one statement naming the removed identifier: governance/governed-paths.txt:215 says 'NEVER_EXEMPT_PATHS is unchanged'. The executor corrected ADR-0041, the update-dependencies skill and docs/tooling.md but missed this one (it is a governed path, so the edit needs the author's prompt)."
    artifacts:
      - path: "governance/governed-paths.txt"
        issue: "line 215 names NEVER_EXEMPT_PATHS, which no longer exists after commit 2acae8d7"
    missing:
      - "Reword the clause at governance/governed-paths.txt:215 to say that the paths named by never_exempt_reason in scripts/governance/check-pr.sh are unchanged (or drop the clause); edit with the file tools so the ADR-0015 hook asks."
---

# Quick task 261220-b9r: Verification Report

**Goal:** Every defect D-01..D-20 of the ADR-0029 audit is gone, each fixed in its smallest correct form at its owner, with a test where behaviour changes (check-pr.sh reason per path, apply-github-settings.sh failing on an unknown or unapplicable key, hardened XML parser rejecting a DOCTYPE), texts the fixes would leave false corrected, and nothing else changed.
**Verified:** 2026-12-20 on branch `gsd/phase-4-audit-defects`, HEAD `d8269489` (tree identical to `f1292a9b`, base `c02fc15d`)
**Status:** gaps_found (one small gap, no blocker on a defect itself)
**Re-verification:** No

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | D-01/D-02: detekt gets the compile task's arguments, no bridge flag; ADR-0035 dated and records it | VERIFIED | `grep -c -- '-Xname-based-destructuring' courses.kotlin-library.gradle.kts` is 0; `setProperty("freeCompilerArgs"...)` block gone, language/API conventions and `UPSTREAM: UP-0035` kept, `compilerArgsOf` still used at line 154. ADR-0035 Active rules names "the release of the catalog key `detekt`", dates 142 rules to alpha.7 on 2026-12-07, update note 2026-12-20, front-matter date bumped. Compiler-error gate result is the executor's evidence (SUMMARY: full `build` green with detekt tasks executed uncached, then `build :build-logic:check :koverVerify :checkCoverageTiers` green on second run after an unrelated lane-2 OOM flake). |
| 2 | D-07: Kover report read through `parseSecurely`, DOCTYPE fails | VERIFIED | `CoverageTiers.readClasses` calls `parseSecurely(report, report.path)`, no `DocumentBuilderFactory` left; `parseSecurely` sets `disallow-doctype-decl`. Both users (`CoverageTiersCheck` line 279, summary line 311) go through `readClasses`. New case `a report that declares a DOCTYPE is rejected` uses an otherwise well-formed report (checked the `report()` helper), asserts FAILED and `declares a DOCTYPE`. RED commit `7f88753a` precedes GREEN `ba9b4480` (UnexpectedBuildSuccess at base). No package ring: `coverage` -> `governance`, `governance` imports nothing of `coverage`. I did not re-run Gradle. |
| 3 | D-08: each never-exempt pin prints its own reason | VERIFIED | `never_exempt_reason` (glob-free `case`, fails for any other path and for empty) replaces the array; message loop prints `never exempt: <path> (<reason>)`; `bash scripts/governance/test-check-pr.sh`: 176 passed, 0 failed. Tightened Axon case requires `\(.*Qodana gate\)`, so the GSD reason cannot satisfy it (RED `116b6f3d`, GREEN `2acae8d7`). |
| 4 | D-09: unknown or unapplicable security key fails before any write | VERIFIED | `check_security` reads `.security | keys_unsorted[]` with a checked read (`|| die`), maps five known keys to kinds, `die`s on any other naming `security.<key>`; runs inside `compute_deltas` before `apply_changes`. File order equals the old order (checked against the real settings file). New case asserts exit 1, key named, no write. `bash scripts/test-apply-github-settings.sh`: 133 passed, 0 failed. |
| 5 | D-12: kernel fixtures hold only helpers other modules consume | VERIFIED | `ClockedUuidV7Generator.kt` and `IdArbs.kt` moved by `git mv` into the kernel `src/test`, package changed, redundant imports dropped from `TypeIdPropertyTest`; `testFixturesApi(kotest-property)` and the fixtures' `java-uuid-generator` line removed; fixtures dir now holds `InParallel`, `TestIds`, `UuidV7Assertions` with no `com.fasterxml.uuid` or kotest-property import; every other user of kotest-property gets it from `courses.test-suites:77`. |
| 6 | Texts and map no longer state what the repository contradicts (D-03..D-06, D-10, D-11, D-13..D-18, D-20, and texts the fixes make false) | PARTIAL | All twenty named texts corrected and spot-checked against the code (D-05 comment, D-10 KDoc, D-11 both mirror notes, D-13 `command.slice` holds only `EventNames.kt`, D-14 three KDocs, D-15 matches `.editorconfig-checker.json` `MaxLineLength: true`, D-17 three rewraps, D-18 `ryuk` only via env var, D-06 CONTRIBUTING, D-04 ADR-0045). D-03 owner gate from the plan printed nothing. Map citations into changed files re-pointed and read back (`:147`, `:173`, `:143-146`, `:104-131`, `:191-206`). Remaining stale text: `governance/governed-paths.txt:215` still names `NEVER_EXEMPT_PATHS` (see gap). |
| 7 | Generated sections of `.claude/CLAUDE.md` equal generator output; no drifted version, no folded-scalar marker | VERIFIED | Row 442 is `| verify-touched-modules | Verification ...`; SKILL.md `description:` is one plain scalar and parses as YAML (583 chars). The `claude-md` lint step passing is the executor's evidence (14/14 steps at `f1292a9b`; I did not regenerate). |
| 8 | lint.sh temp paths under TMPDIR; format glob complete | VERIFIED | No bare `mktemp` remains (`grep` shows all five calls with `"${TMPDIR:-/tmp}/<name>.XXXXXX"`); `lefthook.yml` glob now lists `.env.example`, `NOTICE`, `governance/gsd-version`, matching the Spotless `misc` targets in `courses.root.gradle.kts:196-198`; `format-staged.sh` passes any path through. shellcheck on the five scripts: clean. |
| 9 | Final gates: `build`, `:build-logic:check`, `lint.sh`, `qodana.sh` pass | VERIFIED (executor evidence) | SUMMARY: lint 14/14 exit 0 at `f1292a9b`, Qodana exit 0 "0 problem detected" at `f1292a9b`, final `build :build-logic:check :koverVerify :checkCoverageTiers` BUILD SUCCESSFUL on second run. `git diff f1292a9b d8269489` is empty, so HEAD equals the gated tree. The first run's lane-2 `StreamCorruptedException` is the already recorded CONCERNS OOM flake in a test this task did not touch. Not re-run by me, as instructed. |

**Score:** 8/9 truths verified (truth 6 partial, folded into the one gap above; truth 9 rests on the executor's recorded evidence).

### Required Artifacts / Key Links

| Artifact / link | Status | Details |
| --------------- | ------ | ------- |
| `CoverageTiers.kt` -> `QodanaXml.parseSecurely` | WIRED | import plus call in `readClasses` |
| `apply-github-settings.sh` -> `repository-settings.json` | WIRED | `keys_unsorted` present |
| `test-check-pr.sh` -> `check-pr.sh` | WIRED | `never exempt: ... \(` patterns present |
| kernel `TypeIdPropertyTest` -> moved helpers | WIRED | same package, no fixtures import |
| map -> `.claude/CLAUDE.md` via generator | WIRED | no folded marker, owner citations |

### Behavioral Spot-Checks (run by me)

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| check-pr reasons per path | `bash scripts/governance/test-check-pr.sh` | 176 passed, 0 failed | PASS |
| settings applier unknown key | `bash scripts/test-apply-github-settings.sh` | 133 passed, 0 failed | PASS |
| D-03 owner comparison (plan gate) | plan Task 3 second automated command | printed nothing | PASS |
| plan grep gates (flag, parser, wraps, mktemp, folded scalar) | grep gates | all PASS | PASS |
| shellcheck | `mise x -- shellcheck` on the five scripts | clean | PASS |

### Out-of-plan edits (judged)

| Edit | Verdict |
| ---- | ------- |
| ADR-0041 (rule sentence, Decision Outcome, update note, date) | Necessary and correct: it named `NEVER_EXEMPT_PATHS` as the mechanism, which D-08 removed; the update note follows `docs/templates/adr.md`. |
| `update-dependencies` skill (two lines) | Necessary and correct: both lines named the removed array. The two new lines run 121-125 columns, over the 120 convention (cosmetic; markdown has `proseWrap: preserve`, so no gate catches it). |
| `docs/tooling.md` (the NEVER_EXEMPT line, plus the in-plan bridge-flag clause) | Necessary and correct; same minor over-width on the new line. The same sweep missed `governance/governed-paths.txt:215` (the gap). |

### ADR-0029 review (whole artifacts the task changed)

No new "no" introduced by this task. Existing "no" answers stay as the plan listed them (T-48 `check-pr.sh`, T-49 `apply-github-settings.sh`, T-39/T-27/T-37 `lint.sh`, T-66 `courses.kotlin-library`, T-68/T-69 `CoverageTiers`/`QodanaXml`, T-55 `.prettierrc.yaml`, T-56 `lefthook.yml`, T-24 `docs/tooling.md`, T-36 CONTRIBUTING and skill restatements). Changes that improved answers: Q2/Q3 for `CoverageTiers` (one hardened parser, user to owner), Q2 for `check-pr.sh` (reason kept once per pin, not once plus a wrong shared message), Q3 for the map (owner citations in place of copied numbers), Q3 for the mirror script and action (no caller lists). Observations, not gaps: ADR-0035 now states "the flag left on 2026-12-20" in three places of one document (Chosen option, The bridge flag bullet, More Information), which is the ADR update-note convention but repeats one fact; `ContainerImageArguments.kt` name stays borderline (it also carries the external Axon Server address), as the executor recorded.

### Anti-Patterns

None found in the changed code: no TODO/FIXME/XXX added, no suppression, baseline or skipped task introduced.

### SUMMARY accuracy

Mostly accurate. The Per-defect table labels rows D-04, D-06 and D-20 with the wrong text (D-04 is described as the ADR-0035/tooling texts, D-06 as "CONTRIBUTING and skill description", D-20 as ADR-0045), though every defect is in fact fixed. Citations that were already wrong at the base (`CONCERNS.md:51`, `:90`, `:199` into `build-logic/build.gradle.kts` and `courses.kotlin-library.gradle.kts:142`) are covered only by a generic line, not listed. Neither affects the goal.

### Gaps Summary

All twenty defects are fixed at their owners, and the three behaviour changes (D-07, D-08, D-09) have RED-then-GREEN tests that I re-ran or inspected. One text the D-08 fix left false was missed: `governance/governed-paths.txt:215` still says `NEVER_EXEMPT_PATHS is unchanged`, and that identifier no longer exists. This is a governed path, so the fix needs the author's approval prompt. Everything else changed is in scope or a justified consequence.

---

_Verified: 2026-12-20_
_Verifier: Claude (gsd-verifier)_

## Gap closure (orchestrator, 2026-12-20)

The one gap of truth 6 was closed in commit 4f96272b: the comment of `governance/governed-paths.txt` now names
`never_exempt_reason` instead of the removed `NEVER_EXEMPT_PATHS`. `git grep -n NEVER_EXEMPT_PATHS` outside the
quick-task and phase records leaves only the history lines of the completed todo of 2026-12-16 and the ADR-0041 update
note that records the rename. With it, 9/9 must-haves hold, so the status is passed.
