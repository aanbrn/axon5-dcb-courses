---
phase: quick-261221-htq
verified: 2026-12-21T07:10:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - .github/SECURITY.md
  - .planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-PLAN.md
  - .planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md
covered_digest: "v4:sha256:aa0986fdce0469b67cc593558ba5874f0a5ce6440963991c64792040fdca54c9"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261221-htq: Drop the link back to the README from .github/SECURITY.md Verification Report

**Goal:** `.github/SECURITY.md` no longer links back to the README; every fact a reporter needs stays; the README keeps its link to SECURITY.md; lint (link checks included) passes; the todo is closed with an Outcome.
**Verified:** 2026-12-21
**Status:** passed
**Re-verification:** No, initial verification

## Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Opening paragraph keeps its description and no longer names the README (link or plain text) | VERIFIED | Lines 3-6 of `.github/SECURITY.md` hold the full description (learning and showcase reference implementation, production standards, teaching reference and not a product, no releases, images, packages or deployment, no authentication in the first version). `grep -n -i readme .github/SECURITY.md` finds nothing. |
| 2   | Paragraph refilled to the 120-column fill with "Framework 5." on one line; every other line byte-identical to base | VERIFIED | `git diff 21dac406 HEAD -- .github/SECURITY.md` and the same against `f3886c02` show 4 insertions and 4 deletions, all inside lines 3-6. The link to the private reporting form (line 20) is untouched. |
| 3   | README.md unchanged and still links to the policy | VERIFIED | `git diff 21dac406 HEAD -- README.md` is empty. Line 29 still reads `[security policy](.github/SECURITY.md)`. |
| 4   | Todo is in `completed/` with status completed and an Outcome, gone from `pending/`, in the same commit | VERIFIED | The pending copy is absent. The completed file has `status: completed`, `completed: 2026-12-21` and a `## Outcome` section that names 261221-htq and the README. Commit `7ab22747` changes the policy and the todo move only. |
| 5   | Live citers of the policy still read true | VERIFIED | Re-ran the citer search outside the policy: README:29, CONTRIBUTING:34, `docs/tooling.md` 1016/1035/1039, `governance/governed-paths.txt` 160-162. Each still holds true against the edited policy (reporting section, link to the private form and four absolute blob/main links are unchanged). The SUMMARY records the citers and the ADR-0029 review. |
| 6   | link-cycles finds no cycle; lint and spotlessCheck pass | VERIFIED | `scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles eol`: 6 passed, 0 failed, `eol` skipped only because of the untracked batch files in the tree. link-cycles reports "149 dependencies from 265 links between 91 artifacts, no cycle". Vale reports 0 errors (3 warnings in an unrelated file). `./gradlew spotlessCheck` exits 0. |

**Score:** 6/6 truths verified.

## Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `.github/SECURITY.md` | Opening paragraph without the README pointer | VERIFIED | Contains the planned "Framework 5. It is engineered to production standards..." text. |
| `.planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md` | Closed todo with Outcome | VERIFIED | `## Outcome` present. |
| `261221-htq-SUMMARY.md` | Citers, ADR-0029 review, notes, verification | VERIFIED | Sections present; `status: complete`. |

## Key Link Verification

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| `README.md` | `.github/SECURITY.md` | WIRED | Link at line 29 intact. |
| `.github/CONTRIBUTING.md` | `.github/SECURITY.md` | WIRED | Absolute blob/main link at line 34 unchanged. |
| `.github/SECURITY.md` | ADR-0045, ADR-0013, ADR-0030, compose/infra.yaml | WIRED | The other links in the policy are unchanged. |

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| GH-03 (policy states supported versions, private channel, timelines, scope, safe harbour) | SATISFIED | Only lines 3-6 changed; the scope statement and every other section are intact. |

## Anti-Patterns Found

None. No debt markers were added; the change is prose-only.

## Notes

- `.planning/STATE.md` still lists the todo at its pending path. The coordinator owns it, so this is not a gap.
- `.github/CONTRIBUTING.md` lines 3-4 carry the same kind of back link. They belong to todo T-29 and were correctly left alone.
- `.github/**` is a governed path, so the batch pull request needs the `governance-approved` label.
- Whether the opening paragraph reads clearly is the author's call (ADR-0044). The text keeps the original words in the same order, so no clarity regression is expected.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
