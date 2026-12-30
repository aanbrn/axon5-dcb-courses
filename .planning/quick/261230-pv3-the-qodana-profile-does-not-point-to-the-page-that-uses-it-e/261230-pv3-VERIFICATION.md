---
phase: quick-261230-pv3
verified: 2026-12-30T13:23:49Z
status: passed
score: 3/3 must-haves verified
covered_files:
  - .planning/quick/261230-pv3-the-qodana-profile-does-not-point-to-the-page-that-uses-it-e/261230-pv3-PLAN.md
  - .planning/quick/261230-pv3-the-qodana-profile-does-not-point-to-the-page-that-uses-it-e/261230-pv3-SUMMARY.md
  - .qodana/profiles/courses.xml
  - docs/tooling.md
covered_digest: "v4:sha256:d281cf34aa58ee5ef819f2aafd98f17bb426fa955a558e756c7ab0e8c71e9232"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261230-pv3 Verification Report

**Goal:** the Qodana profile `.qodana/profiles/courses.xml` does not point to the page and the check that use it, and its
settings are unchanged.

**Verified:** 2026-12-30T13:23:49Z, branch `gsd/phase-4-small-owners-and-renames` at `6f6b4752`
**Change:** `git diff 72303aea ee703c84`
**Status:** passed
**Re-verification:** No gaps to close. Refreshed for `49d9f47d` and then for `6f6b4752`, the merge of `main`. The checks
below ran at `09a4af7b`. Since then `docs/tooling.md` changed in one sentence about the lint tests and in one cell of the
tool table (`git diff 54adfb15 6f6b4752`), both outside the Qodana section; no other covered file changed.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | The header names no artifact that uses the profile, and ADR-0018 is the only document it cites | VERIFIED | The header (lines 2-6) holds no `docs/tooling.md` and no `checkQodanaConfiguration`. Its two citations are both ADR-0018. |
| 2 | `checkQodanaConfiguration` accepts the profile, whose elements are those of 67eacd15 | VERIFIED | Rerun with `--rerun`: the task executed, `BUILD SUCCESSFUL`, report `profile courses: 3 tools (1 switched off), 2 entry points, 2 excludes`. The content from `<profile` to the end has the same blob hash, `3a0d5861`, at 67eacd15, 72303aea and HEAD. The whole file at HEAD is `e552a7ea`, the planned text. |
| 3 | `docs/tooling.md` still gives the IDE import steps, and this task does not change the page | VERIFIED | Lines 271-276 hold the steps at `6f6b4752`. `git diff --stat 72303aea ee703c84 -- docs/tooling.md` is empty. |

**Score:** 3/3 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `.qodana/profiles/courses.xml` | VERIFIED | Holds "the deviations recorded in ADR-0018". Loaded by `qodana.yaml:16`, read by `courses.governance.gradle.kts:235`. |
| `.planning/todos/completed/2026-12-20-drop-the-pointer-to-docs-tooling-md-from-the-qodana-profile.md` | VERIFIED | Has `completed`, `status: completed` and `## Outcome`. The pending copy is gone. The Outcome matches the code. |

### Key Link Verification

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `docs/tooling.md` | `.qodana/profiles/courses.xml` | lines 236 and 272 name the file | WIRED, one way |

### Owners of the removed facts

| Removed fact | Where it stands |
| ------------ | --------------- |
| The check pins the tools and options | `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md`, section "The profile" and "The guard and the IDE"; `docs/tooling.md:241`; the policy block of `build-logic/src/main/kotlin/courses.governance.gradle.kts:229-261`; the failure message of `QodanaConfigurationCheck.kt:92` names that file and ADR-0018 |
| The page describes the IDE import | `docs/tooling.md:271-276` (ADR-0018, line 145, also holds a short form, older than this task) |

### ADR-0029 review questions, whole artifacts

`.qodana/profiles/courses.xml`:

1. One purpose: yes, the inspection deviations of the gate, which the IDE imports too.
2. One owner per rule: yes. See the Info note below.
3. Links only to owners: yes. It cites ADR-0018 only, and no link points back to a user.
4. Name states the purpose: yes. `courses` is the profile name (`myName`) under `.qodana/profiles/`.
5. Place: yes. Nothing was added or moved, and `qodana.yaml` loads it from there.

The closed todo (a record):

1. yes. 2. yes, it states no rule. 3. yes, the links of a record cite reasons.
4. yes, the name states the task as it was opened; the Outcome says that the pointer to the check went too.
5. yes. The place compared is `.planning/todos/pending/`, which holds open work, against `.planning/todos/completed/`,
   which holds closed todos with the same `completed`, `status: completed` and `## Outcome` form (193 files there, 165
   with an `## Outcome`).

The SUMMARY is a record of this task. Its claims that were rerun hold: the file hash, the report line, the seven lint
steps and the Vale count of 0 errors and 5 warnings.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| The check accepts the profile | `mise x -- ./gradlew checkQodanaConfiguration --rerun --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` | PASS |
| The lint steps that read the changed files | `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles link-anchors` | 7 passed, 0 failed | PASS |

Probe execution: none declared.

### Requirements Coverage

| Requirement | Source | Status | Evidence |
| ----------- | ------ | ------ | -------- |
| CICD-01 | PLAN | SATISFIED (unchanged) | The static analysis gate runs the same profile elements. |

### Anti-Patterns Found

None. No debt marker in the changed files.

### Info

- `.qodana/profiles/courses.xml:4-5`: the remaining sentence restates the reason that ADR-0018 records under "Gradle
  version freshness", and it names the length of the cooldown, which ADR-0046 owns. It is older than this task, it
  explains an element of this file beside its ADR citation, and the plans of 261230-pv3 and 261230-pv0 keep it as a
  reason on purpose. It is not counted as a finding.
- `.planning/STATE.md:160` still links the todo at its old `pending/` path. This is known and left to the orchestrator.
- `.qodana/entry-points.xml:8` and `qodana.yaml:14` and `:24` name the check the same way. This is known and outside this
  item.

### Human Verification Required

None.

### Not Checked

- No Qodana analysis (`scripts/qodana.sh`) and no IDE import. Only an XML comment changed. The todo had asked for the
  Qodana run, and the required CI job `qodana` covers it.
- The whole lint of this HEAD, which runs in another process.
- The functional tests of the check, and GitHub (the label `governance-approved`, CI).
- The other seven items of the batch.

---

_Verified: 2026-12-30T13:23:49Z_
_Verifier: Claude (gsd-verifier)_
