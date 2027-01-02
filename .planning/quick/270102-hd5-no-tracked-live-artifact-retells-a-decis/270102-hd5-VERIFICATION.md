---
phase: quick-270102-hd5
verified: 2027-01-02T06:49:36Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md"
  - ".planning/PROJECT.md"
  - ".planning/ROADMAP.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/quick/270102-hd5-no-tracked-live-artifact-retells-a-decis/270102-hd5-PLAN.md"
  - ".planning/quick/270102-hd5-no-tracked-live-artifact-retells-a-decis/270102-hd5-SUMMARY.md"
  - ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
  - ".qodana/entry-points.xml"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "config/json-schemas/claude-code-settings.properties"
  - "docs/adr/0008-container-images-with-buildpacks.md"
  - "docs/adr/0034-doctor-diagnoses-the-environment.md"
  - "docs/local-runtime.md"
  - "docs/upstream/0012-docker-containerd-platform-export.md"
  - "scripts/doctor.sh"
  - "scripts/qodana.sh"
covered_digest: "v4:sha256:2f30d678cf0953e6f08f9859dc8f340fffc35c016ba0b26b44bdadb0401a9fdf"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270102-hd5 Verification Report

**Goal:** no tracked live artifact retells a decision of ADR-0005, 0008, 0011, 0018, 0034, 0051 or 0053 or of UP-0012.
**Verified:** 2027-01-02T06:49:36Z
**Status:** passed
**Re-verification:** No, initial verification, renewed after the fix of its one warning
**Range:** `6d0e5743..b625d5a3` on `gsd/phase-4-adr-comparison-runtime-and-tools`

## Observable Truths

| # | Truth | Status | Evidence |
| --- | --- | --- | --- |
| 1 | No tracked live artifact retells a decision of this part; each place names its owner and keeps what is its own; the SUMMARY has the table | VERIFIED | Own searches of the tracked live files for each of the eight documents found no retelling outside the places that the PLAN lists as staying. The SUMMARY holds both tables |
| 2 | Each reason or fact that left a place stands at its owner | VERIFIED | Every cited owner was opened. ADR-0008 Context holds the reasons for the buildpacks, and UP-0012 names the image store of the first runs |
| 3 | The texts that contradicted an owner agree with it | VERIFIED | `PROJECT.md` row and `ROADMAP.md` research line against ADR-0008; `CONCERNS.md` against ADR-0012, whose More Information names the change of the Axoniq terms; ADR-0034 against `check_java` and `check_gradle`, unchanged in that respect since `9ae2d94b`, and asserted in `test-doctor.sh` |
| 4 | The five code and configuration files differ in comments only, and `doctor.sh` prints the same help text | VERIFIED | Own comparison, see below; `--help` output equals the header of the base |
| 5 | The todo holds the comparison with the other ADRs, four uncompared places and two contradictions for the author | VERIFIED | The todo was read whole: four places, two contradictions (`pack` row, last clause of INFRA-17), `pending/` |

**Score:** 5/5 (0 present, behavior-unverified)

## Nothing else changed

- `git diff --name-status` lists the 14 files of `files_modified` as `M` and the PLAN as `A`. `.claude/CLAUDE.md` has no
  diff, and no file mode changed.
- A comparison independent of `check.py`: the shell syntax tree of `shfmt --to-json` without comments and positions for
  the two scripts, a string-aware comment stripper for the Gradle file, a DOM walk for the XML and the key lines of the
  properties file. Result: 5 files compared, 0 problems.
- The same check, on scratch copies, reported a planted change in each of the five files (a version, an `rm` argument, a
  task name, a pin key line and an entry point) and passed the unchanged copy and an added comment. The copies are
  removed.
- No removed or added line holds a `shellcheck` directive, an SPDX tag or an `UPSTREAM` marker.
- The nine Markdown files were read hunk by hunk.

## Cited owners

| Citation | Holds what the reader is sent for |
| --- | --- |
| ADR-0005 from `CONCERNS.md` | Yes: Decision Outcome (pass-through, "CI uses no token") and the revisit trigger |
| ADR-0012 from `CONCERNS.md` | Yes: the Axoniq modules and, in More Information, "when the Axoniq terms change" |
| ADR-0008 from `PROJECT.md`, `ROADMAP.md`, `doctor.sh`, the spike reference | Yes: Context, Frontend image, Boot images, Local prerequisites ("Both image stores are accepted"), Consequences (build times) |
| ADR-0018 from `qodana.sh`, `entry-points.xml`, the Gradle file | Yes: The profile, The Spring entry point (warm cache), The Axon Framework plugin, One mechanism per annotation, the amendment on the `exclude` list |
| ADR-0034 (Another tool's state file) from `doctor.sh` | Yes |
| ADR-0051 from `qodana.sh` and the schema pin | Yes. `update-dependencies` asks for `source` and `sha256` only, so no procedure wants the removed commit date |
| ADR-0053 from `qodana.sh` | Yes |
| UP-0012 citing spike 005 and `02-RESEARCH.md` | Yes: item 7 of the Investigation Trail, and the Docker engine row of Environment Availability (since `b625d5a3`, see W1) |

The line numbers in `CONCERNS.md` match the files: `compose/infra.yaml` 6-30, 15-17 and 58-61, `.env.example` 10-12.

## Review questions of ADR-0029, whole artifacts

The SUMMARY says that the executor asked them of the changed passages only. They were asked of the whole of each of the
14 files here. No finding of this part beyond I1 to I3. Copies of decisions of other ADRs in these files belong to the
later parts. The two moved items stand in a fitting place (the Context of ADR-0008, the Workaround history of UP-0012).
No new class, state field or helper exists.

## Findings

Blockers: none.

Warnings: none open.

- **W1, resolved by `b625d5a3`.** `docs/upstream/0012-docker-containerd-platform-export.md:61-62` spoke of a
  Testcontainers probe that the cited section does not record. It now says that the engine that Testcontainers and
  Compose used in phase 2 had the classic store too, which is what the section says. The commit changes this sentence
  and the wrapping of its paragraph only, in that one file. `checkUpstreamRecords` and the lint steps `typos vale
  editorconfig link-anchors` pass on it.

Infos:

- **I1** `.claude/skills/update-dependencies/SKILL.md:112-114`: the "Why" of the container image steps says how the
  catalog, `compose/versions.env` and `checkComposeVersions` relate (ADR-0011, Images from the catalog) without citing
  it. It reads as a short reason for the steps, and the PLAN lists only the plugin and schema parts of this skill.
- **I2** `scripts/doctor.sh:243`: the comment above `CONTAINERD_STORE_MIN_DOCKER` points to `docs/tooling.md`, a page
  that uses the value and does not own it. It was so at the base.
- **I3** `270102-hd5-SUMMARY.md`, Review questions: asked of the changed passages, while ADR-0029 asks them of each whole
  artifact. Covered by the section above.

## Behavioral Spot-Checks and Lint

| Command | Result |
| --- | --- |
| `mise x -- bash scripts/test-qodana.sh` | 130 passed, 0 failed |
| `mise x -- bash scripts/test-doctor.sh` | 433 passed, 0 failed |
| `scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations shellcheck reuse settings-schema` | 11 steps passed |
| `verify.artifacts` and `verify.key-links` on the PLAN | 4/4 and 4/4 |

The whole build, Qodana and the whole lint were not repeated.

## Requirements Coverage

| Requirement | Status | Evidence |
| --- | --- | --- |
| DOC-03 (ADRs record every significant decision) | SATISFIED | The reasons for the buildpacks stand in ADR-0008, and the copies cite their ADRs |
| TOOL-03 (`doctor` verifies the environment) | SATISFIED | Behavior unchanged, and ADR-0034 now describes a missing Java runtime as the script reports it |

## Anti-Patterns

No `FIXME`, `HACK` or `TODO` was added. The `TBD` strings in `ROADMAP.md` are the existing plan placeholders of later
phases, and the words in `CONCERNS.md` line 11 are prose about markers. None is a debt marker of this task.

## Open items that are no gaps

The row `pack` in `docs/tooling.md` and the last clause of INFRA-17 wait for the author, as the PLAN and the todo say.
No human verification is needed.

---

_Verifier: Claude (gsd-verifier)_
