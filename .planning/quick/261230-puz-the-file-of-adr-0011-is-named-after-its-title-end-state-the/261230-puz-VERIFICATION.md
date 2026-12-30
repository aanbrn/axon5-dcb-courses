---
phase: quick-261230-puz
verified: 2026-12-30T13:03:00Z
status: passed
score: 3/3 must-haves verified
covered_files:
  - .planning/quick/261230-puz-the-file-of-adr-0011-is-named-after-its-title-end-state-the/261230-puz-PLAN.md
  - .planning/quick/261230-puz-the-file-of-adr-0011-is-named-after-its-title-end-state-the/261230-puz-SUMMARY.md
  - .planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
  - docs/adr/0011-local-runtime-is-one-compose-project.md
covered_digest: "v4:sha256:bd131f9083224cede74ca92fc2ee97ff2618d039683851d4a80caae4e04e7152"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-puz: Verification Report

**Goal:** the file of ADR-0011 is named after its title, `docs/adr/0011-local-runtime-is-one-compose-project.md`, its
text is unchanged, and nothing live points to the old name.
**Verified:** 2026-12-30T13:03:00Z, lane HEAD 09a4af7b, change `72303aea..172fa262`
**Status:** passed, with one warning from the review questions of ADR-0029 on text that the change did not touch
**Re-verification:** no, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | The file has the name of its title and the text it had under the old name | ✓ VERIFIED | Blob `3c0d438e` for the old path at `72303aea`, the new path at `172fa262` and at HEAD, and the working file. The old path does not exist at HEAD. The diff shows a rename at 100%. Title on line 7 is "The local runtime is one compose project"; the slug drops the leading article, as for ADR-0037 and ADR-0038. |
| 2   | The old file name stands only in completed todos, quick task and batch records, and phase records | ✓ VERIFIED | `git grep --untracked local-runtime-and-doctor` outside those four paths finds nothing (status 1). A second search for the variants (`runtime-and-doctor`, `runtime and doctor`, `0011-local`, `adr/0011`, the name split at a line end) finds nothing live. At `72303aea` only the todo itself held the name outside those paths. |
| 3   | `checkAdrs` accepts the renamed record, and the lint steps for links pass | ✓ VERIFIED | `checkAdrs` executed, `BUILD SUCCESSFUL`. `link-cycles`: no cycle. `link-anchors`: 104 links, all resolve. |

**Score:** 3/3 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `docs/adr/0011-local-runtime-is-one-compose-project.md` | ✓ VERIFIED | `verify.artifacts` passes; read by `checkAdrs` through `docs/adr/*.md`. |
| `.planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md` | ✓ VERIFIED | `completed`, `status` and `## Outcome` in the form of the neighbouring closed todo; the pending file is gone. Its three Outcome statements hold: the name is the proposed one, no live text named the old file, and `link-cycles` looks for cycles only. |

The plan declares no key links.

### Live references

Every live citation of the record is by number and needs no change: ADR-0034 (line 84), ADR-0009 (lines 100 and 176),
`.planning/codebase/INTEGRATIONS.md` (lines 20-21), and the skill `spike-findings-axon5-dcb-courses` (`SKILL.md` line
34, `references/axon-server-runtime.md` lines 10, 33 and 48). The section and bullet that the skill names still exist.
No script, configuration file, workflow or governed-path entry names the file.

### Behavioral checks

| Check | Command | Result | Status |
| ----- | ------- | ------ | ------ |
| ADR rules | `mise x -- ./gradlew checkAdrs --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` | PASS |
| Formatting | `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` | PASS |
| Lint on the changed files | `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles link-anchors` | 7 passed, 0 failed, 0 skipped; the 5 Vale warnings are in other files | PASS |

No probes apply.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DOC-03 | ✓ SATISFIED | The record passes `checkAdrs` under its new name. |

### Review questions of ADR-0029

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | --------- | ----------- | ------- | ------ | ------- |
| ADR-0011 | yes: how the local runtime is composed | no, see the warning | yes: a record, so its links cite reasons | yes: file and title state the decision | yes: with ADR-0001 to ADR-0059 in `docs/adr/`, the path that `checkAdrs` and the record class of `link-cycles` read |
| The closed todo | yes | yes | yes: it has no link | yes | yes: `.planning/todos/completed/`, beside the other closed todos |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in the changed files.

| Place | Finding | Severity | Impact |
| ----- | ------- | -------- | ------ |
| `compose/infra.yaml:3-4, 8-9, 12-13`, `compose/postgres/init/01-service-databases.sh:3-4`, `.planning/codebase/INTEGRATIONS.md:18-21` | Question 2: they tell decisions and reasons of ADR-0011 again (loopback only, the fixed hostname, no init container, a database per service). Some comments may pass as facts about their own lines. | ⚠️ Warning, older than this change | Not a gap of this item. The end state of the todo `2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md` covers configuration comments and the map; its list does not name these places and says it is not complete. |

### Notes, not findings

- `.planning/STATE.md:173` still lists this todo as pending and links the pending path, which is gone. The orchestrator
  owns that row.
- ADR-0009 lines 100 and 175-176 still say that `:doctor` appears in ADR-0011. The same todo of 2026-12-30 lists them.

### Human Verification Required

None.

### Not checked

- The whole `scripts/lint.sh`, which runs in another process, and the architecture suites. No Kotlin or Gradle file
  changed, so the SUMMARY's claims about them were not repeated.
- Qodana.
- GitHub, including the closed pull request that the plan says names the old file.

---

_Verified: 2026-12-30T13:03:00Z_
_Verifier: Claude (gsd-verifier)_
