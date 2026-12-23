---
phase: quick-261222-x36
verified: 2026-12-23T12:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/261222-x36-PLAN.md"
  - ".planning/quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/261222-x36-SUMMARY.md"
  - "docs/adr/0019-prose-linting-and-spell-checking.md"
  - "docs/adr/0028-generated-claude-md-sections.md"
  - "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
  - "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/tooling.md"
  - "governance/governed-paths.txt"
  - "governance/latin-script-allowlist.txt"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/lib/markdown-links.awk"
  - "scripts/lint.sh"
  - "scripts/lint/latin-script.sh"
  - "scripts/lint/link-anchors.sh"
  - "scripts/lint/link-cycles.sh"
  - "scripts/lint/shell-tests-and-isolation.sh"
  - "scripts/lint/test-latin-script.sh"
  - "scripts/lint/test-link-anchors.sh"
  - "scripts/lint/test-shell-tests-and-isolation.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:d13cd09daa090e3c5bc92ef4ddba01d7a39738a5ca70def4d19cfa4b7c204d33"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261222-x36: Work plan unit D3 Verification Report

**Goal:** the lint steps own their rules once: the `latin-script` rules, the shell-test isolation rule and a new
`link-anchors` check.

**Verified:** 2026-12-23, branch `gsd/phase-4-lint-owners` at `8d1044f6`, merge base `c0daf6ab` (the tip of
`origin/main`)

**Status:** passed

**Re-verification:** yes. The first run passed at `9506bfd9` with three warnings. The branch has since merged
`origin/main` and resolved them.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | A broken heading anchor fails the `link-anchors` step, the planted one among them | VERIFIED | `test-link-anchors.sh` 34 passed at `8d1044f6`. At `9506bfd9` a broken anchor planted into `docs/tooling.md` of a scratch clone failed the step, and a second fixture reported 10 of its 11 broken links and none of the valid ones; the missed form is now a named limit |
| 2 | Every anchor link of the committed tree resolves | VERIFIED | 93 links at `8d1044f6`, all resolve. At `9506bfd9` a separate script with its own slug rule agreed on all 91 links of that tree |
| 3 | Both link checks read Markdown through `scripts/lib/markdown-links.awk`, and `link-cycles` prints what the base printed | VERIFIED | Base and new `link-cycles` gave identical output and work files on one tree at `9506bfd9`; neither script changed since; `test-link-cycles.sh` 68 passed |
| 4 | The step is `shell-tests-and-isolation`, and a test that starts a script without `env -i` still fails it | VERIFIED | The renamed test passed 26 cases, the four bad starts among them; a planted fixture failed with `inherited environment:` at `9506bfd9` |
| 5 | The isolation rule and its allowlist are written once, in the Build Rules | VERIFIED | The bullet holds the whole allowlist outside the GSD markers; the step header and, now, the comment of the CLAUDE.md hook test cite it; the tooling page keeps one line |
| 6 | Each `latin-script` rule has one owner, and ADR-0019 records the scope | VERIFIED | The hint alone orders the fixes; the header says how the allowlist applies; the allowlist holds its entry format and four entries; the amendment now cites decision D2 of quick task 261212-hgh |
| 7 | The full lint run and `checkAdrs` pass, the three todos are completed, D3 is marked done | VERIFIED | See the commands below |

**Score:** 7/7 truths verified, none present but behaviour-unverified.

### Commands run by the verifier at `8d1044f6`

`/bin/bash` 3.2.57 ran every shell test.

| Command | Result |
| ------- | ------ |
| `mise x -- /bin/bash scripts/lint.sh` | 18 steps, 18 passed, 0 failed |
| `scripts/test-lint.sh`, inside the step above | 165 passed, 0 failed |
| `test-link-anchors.sh`, `test-link-cycles.sh`, `test-shell-tests-and-isolation.sh`, `test-latin-script.sh` | 34, 68, 26 and 54 passed, 0 failed |
| `scripts/governance/test-deny-claude-md-managed-edit.sh` | 64 passed, 0 failed |
| `./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL |

### Changes since the first run

| Change | Checked |
| ------ | ------- |
| Merge `8b3603db` of `origin/main` | Its combined diff is empty, so no conflict was resolved by hand |
| The anchor link in the PLAN of quick task 261222-x3o is in a code span | `link-anchors` passes on the merged tree |
| ADR-0019 cites decision D2 instead of an author decision | Read in the diff; `checkAdrs` passes |
| The comment of the CLAUDE.md hook test cites the Build Rules | Comment only; its 64 cases pass |
| The Limits of `link-anchors.sh` name a destination on the line after its `](` | Comment only; its 34 cases pass |

### Earlier findings

| # | Finding of the first run | State |
| - | ------------------------ | ----- |
| 1 | `link-anchors` would fail after the merge with `origin/main` | Resolved |
| 2 | ADR-0019 attributed the scope to an author decision | Resolved |
| 3 | The hook test cited the tooling page for the `env -i` allowlist | Resolved |
| 4 | Info: the unread destination form was not a named limit | Resolved |
| 5 | Info: the sentence that a case asserts its own check's message now lives in one test file only | Unchanged, no action needed for the goal |

### Artifacts, key links and requirements

At `9506bfd9` `verify.artifacts` passed 8 of 8 and `verify.key-links` 6 of 6; the later commit changed only comments in
the files those checks read, apart from the ADR wording. The only files removed from governed paths are
`scripts/lint/shell-tests.sh` and `scripts/lint/test-shell-tests.sh`, as approved. CICD-08 and DOC-03 are satisfied.
`docs/upstream`, `build-logic`, `.planning/codebase`, `.claude/skills`, `.planning/STATE.md` and `.planning/ROADMAP.md`
do not differ from `origin/main`.

### Human Verification Required

None.

---

_Verifier: Claude (gsd-verifier)_
