---
phase: quick-261231-dwo
verified: 2026-12-31T05:17:02Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/skills/change-outside-services/SKILL.md"
  - ".claude/skills/orchestrate-gsd/SKILL.md"
  - ".claude/skills/reconcile-knowledge/SKILL.md"
  - ".claude/skills/select-agent-skills/SKILL.md"
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".claude/skills/verify-before-commit/SKILL.md"
  - ".github/CONTRIBUTING.md"
  - ".github/SECURITY.md"
  - ".planning/quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/261231-dwo-PLAN.md"
  - ".planning/quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/261231-dwo-SUMMARY.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt"
  - "docs/adr/0012-dependency-licence-policy.md"
  - "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0028-generated-claude-md-sections.md"
  - "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
  - "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
  - "docs/adr/0048-documentation-for-people-and-skills-for-agents.md"
  - "docs/agent-skills-survey.md"
  - "docs/tooling.md"
  - "docs/upstream/0017-detekt-precompiled-script-plugins.md"
  - "docs/upstream/0024-gsd-skill-description-folded-scalar.md"
  - "docs/upstream/0030-renovate-digest-stability-check-pending.md"
  - "docs/upstream/0035-detekt-plugin-default-language-version.md"
  - "mise.upstream.toml"
  - "renovate.json5"
  - "scripts/lint/claude-md.sh"
  - "scripts/lint/test-claude-md.sh"
covered_digest: "v4:sha256:18adc6b2946447dd9ca0a0b39b01b205034e27b0f1b651bcf8e03c47d4bb9192"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8 must-haves verified
  gaps_closed:
    - "Every text taken off the page stands once at its owner"
  gaps_remaining: []
  regressions: []
---

# Quick task 261231-dwo: Verification Report

**Goal:** `docs/tooling.md` holds only the tool reference and how-tos for people, and nothing on it copies a rule,
procedure or reason that another artifact owns. Every text taken off the page stands once at its owner. Every link to a
moved section resolves, no two-way link remains with `.github/SECURITY.md` or `.github/CONTRIBUTING.md`, and Getting
started names how to install Claude Code and has a step for `gh auth login`.
**Verified:** 2026-12-31T05:17:02Z, on `881026ce`
**Status:** passed
**Re-verification:** Yes, after `bc846cc0`. The first run, on `ad68818c`, found 7/8. This run checked the failed truth,
the files changed since and the merge of `main` (`881026ce`).

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| --- | --- | --- | --- |
| 1 | The page holds the tools and how to install, run and update them, and no rule, agent procedure or reason that another artifact owns | VERIFIED | Read the whole page (380 lines) on the first run and each changed hunk on this one. The procedures, long reasons and passing restatements are gone. The Docker section keeps its reasons by decision of the plan, see Minor remark 4. |
| 2 | Every text taken off the page stands once at its owner | VERIFIED | The two lost facts now stand at their owners: the comment of `.github/SECURITY.md` names the links, the free text and the words about vulnerabilities and disclosure, and `orchestrate-gsd`, Shipping a phase, says that the worktree of an executor never ships and needs neither GSD nor the capability. The two clauses cut from the page still have an owner (`verify-before-commit`, "Never switch off a file or a block"; ADR-0014, "Personal servers stay local"). The proof script of the plan passes (132 quotes). |
| 3 | Getting started installs Claude Code and signs in to GitHub with named commands | VERIFIED | Step 5 `gh auth login`, step 8 `brew install --cask claude-code@latest`. |
| 4 | A changed verdict goes to `docs/agent-skills-survey.md`, and the tables in ADR-0014 stay as records | VERIFIED | ADR-0014, section Survey; `select-agent-skills` sections 1 and 7; `update-dependencies`; the todo of 2026-12-09. |
| 5 | The two tool tables and the two survey tables lost no row | VERIFIED | All 98 table lines of `1f7fc56b:docs/tooling.md` stand unchanged on the page or in ADR-0014. |
| 6 | Every link to a heading of the page, and to a moved section, finds its heading | VERIFIED | `link-anchors`: 57 links resolve. The three absolute URLs of CONTRIBUTING (`#getting-started`, `#lint`, `#qodana`) checked by hand. |
| 7 | The page names neither `.github/SECURITY.md` nor `.github/CONTRIBUTING.md` | VERIFIED | No match on the page; `link-cycles`: no cycle. |
| 8 | A detekt task with compiler errors names ADR-0035, and the gate behaves as before | VERIFIED | Outside comments, the only change in both Kotlin files is the message string. The two copies of the region are equal. The functional tests ran in the reused build of `1dabdaf3`, not rerun here. |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts

`verify.artifacts`: 4/4 passed (`docs/tooling.md`, ADR-0014, ADR-0035, the completed todo).

### Key Link Verification

`verify.key-links` reports 0/5, because it searches for the full target path and these links are relative links or
record IDs. Each was checked by hand.

| From | To | Status |
| --- | --- | --- |
| `DetektCompilerErrorGate.kt` | ADR-0035 (named in the message) | WIRED |
| `docs/agent-skills-survey.md` | ADR-0014 `#review-criteria` | WIRED |
| `select-agent-skills` | ADR-0014, Review criteria and Survey | WIRED |
| ADR-0014 | `docs/agent-skills-survey.md` | WIRED |
| `docs/tooling.md` | `ToolingTableCheck.kt` (mise rows) | WIRED (`checkToolingInventory` passed) |

### Behavioral Spot-Checks

All on `881026ce`.

| Behavior | Command | Result |
| --- | --- | --- |
| Documents checks | `./gradlew checkToolingInventory checkAdrs checkUpstreamRecords` | BUILD SUCCESSFUL |
| Changed text | `scripts/lint.sh typos vale claude-md claude-md-citations link-cycles link-anchors` | 6 passed (57 anchor links, no cycle; Vale 0 errors) |
| The new hint | `scripts/lint/test-claude-md.sh` | 124 passed, 0 failed |
| Changed scripts | `shfmt -d`, `scripts/lint.sh shellcheck editorconfig` | no diff, 2 passed |
| Quotes and rows of the plan | `python3 -I` on the `python proof` block, base `1f7fc56b` | `132 quotes, 69 + 29 rows` |

Probe execution: none declared.

### Reused evidence

Build, lint and Qodana ran on `1dabdaf3`. Since then the SUMMARY, the five files of `bc846cc0` and two files from
`main` changed (`gradle/libs.versions.toml`, #396; `.github/actions/setup-mise/action.yml`, #398). The full build,
Spotless included, and Qodana have not run on this head. The orchestrator runs the whole lint beside this run, so its
result is not part of this report.

### Requirements Coverage

| Requirement | Status | Evidence |
| --- | --- | --- |
| TOOL-01 | SATISFIED | The inventory tables are unchanged and `checkToolingInventory` passes. |
| AIDEV-01 | SATISFIED | Plugins and vendored skills stay in the tool table; verdicts are in ADR-0014. |
| AIDEV-03 | SATISFIED | The requirement cites ADR-0014, which owns the tracked files. |
| DOC-03 | SATISFIED | ADR-0014 and ADR-0035 record what had no record before. |

### ADR-0029 review questions (whole changed artifacts)

The answers that are not a plain "yes":

| Artifact | Question | Answer |
| --- | --- | --- |
| `docs/tooling.md` | 2 (one owner) | No, in one place: Minor remark 4. |
| `select-agent-skills`, `update-dependencies` | 2 | No: Minor remark 2. |
| `.github/SECURITY.md`, `.github/CONTRIBUTING.md` | 2 | No: Minor remark 5. |
| `build-logic/build.gradle.kts` | 2 | No by design and older than the task: verbatim copies that a test guards. |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in an added line outside `.planning/`.

### Minor remarks

Remarks 1, 3, 6 and 7 of the first run are fixed in `bc846cc0`. Three remain, by decision of the orchestrator. None
fails a truth.

2. `select-agent-skills` and `update-dependencies` restate that a later verdict goes to the survey page. Kept, because a
   skill has to say where the agent reads and writes a verdict, and it cites ADR-0014 for it.
4. The Docker section keeps the reasons of UP-0011 and UP-0012. The page part about colima is out of scope here. The
   todo of 2026-12-30 names only the colima settings of Testcontainers.
5. The reason for absolute links stands in the comments of `.github/SECURITY.md` and `.github/CONTRIBUTING.md`. Kept,
   because each comment is about its own file.

### Advisory (New Scope, Unevidenced)

None.

### Human Verification Required

None as a separate step. The author judges whether the page is clear (ADR-0044) in the review of the pull request.

### Gaps Summary

No gaps.

---

_Verified: 2026-12-31T05:17:02Z_
_Verifier: Claude (gsd-verifier)_
