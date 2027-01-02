---
phase: quick-270102-hko
verified: 2027-01-02T10:36:29Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/skills/independent-reviews/SKILL.md"
  - ".claude/skills/orchestrate-gsd/SKILL.md"
  - ".github/workflows/ci.yml"
  - ".github/workflows/dependency-submission.yml"
  - ".planning/quick/270102-hko-no-tracked-live-artifact-retells-a-decis/270102-hko-PLAN.md"
  - ".planning/quick/270102-hko-no-tracked-live-artifact-retells-a-decis/270102-hko-SUMMARY.md"
  - ".vale.ini"
  - "_typos.toml"
  - "build-logic/src/main/kotlin/courses.diagrams.gradle.kts"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/courses.licences.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt"
  - "config/vale/styles/Courses/Axoniq.yml"
  - "docs/adr/0002-codeql-kotlin-analysis.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0019-prose-linting-and-spell-checking.md"
  - "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
  - "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
  - "docs/adr/0048-documentation-for-people-and-skills-for-agents.md"
  - "docs/templates/doc-page.md"
  - "docs/tooling.md"
  - "gradle/libs.versions.toml"
  - "scripts/ci/wait-for-dependency-snapshots.sh"
  - "scripts/lint.sh"
  - "scripts/lint/latin-script.sh"
  - "scripts/lint/link-cycles.sh"
  - "scripts/upstream/changed-dependencies.sh"
covered_digest: "v4:sha256:04a649f7c4d2e73f05306128fd4110b5f74abe5ccc55a498e7e5fbe796d2cb56"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 5/6
  gaps_closed:
    - "No tracked live artifact retells a decision of these ADRs: docs/templates/doc-page.md now cites ADR-0017 (7934d470)"
  gaps_remaining: []
  regressions: []
---

# Quick task 270102-hko: Verification Report

**Goal:** no tracked live artifact retells a decision of ADR-0001, 0002, 0012, 0013, 0016, 0017, 0019, 0029, 0030,
0031, 0036, 0037, 0040, 0044 to 0050 or 0057.
**Verified:** 2027-01-02T10:36:29Z
**Status:** passed
**Re-verification:** Yes, after the gap was fixed.
**Diff verified:** `707da0ba..7934d470` on `gsd/phase-4-adr-comparison-ci-and-docs`.

## The closed gap

The page template asked for fenced Mermaid blocks, which ADR-0017 rejects. `docs/templates/doc-page.md:15` now says
"Write and embed a diagram as ADR-0017 decides, and keep it small enough to read without zooming". ADR-0017 holds both
the writing (a `.mmd` file next to the page, rendered by `renderDiagrams`) and the embedding (`<picture>` and a source
link), and the size advice is the template's own. The file was read whole, and the SUMMARY's table of places that
changed has its row. No fenced Mermaid block stands in `docs/`, `.github/`, the README or the skills outside the ADRs.

The same commit names `gradle-wrapper.properties` again in the header of `scripts/upstream/changed-dependencies.sh`,
which agrees with `single_value_changed`.

## Observable truths

| # | Truth | Status | Evidence |
| --- | --- | --- | --- |
| 1 | No live artifact retells a decision of these ADRs; the SUMMARY has the table of every place | VERIFIED | The one missed place is fixed; a second search found no further one |
| 2 | Each cut reason or fact stands at its owner | VERIFIED | Unchanged since the first verification, where the owners were opened |
| 3 | The three contradicting texts agree with their owners | VERIFIED | Unchanged; the header of `changed-dependencies.sh` was read again |
| 4 | The out-of-date facts of ADR-0002, 0019, 0030 and 0048 are correct and no decision changed | VERIFIED | The four ADRs are unchanged since the first verification |
| 5 | The sixteen code and configuration files differ in comments only | VERIFIED | The first proof covers them; the one changed since, `changed-dependencies.sh`, prints the same minified `shfmt` form as at `707da0ba`, and a planted change prints another |
| 6 | The todo says what is left and holds four places for the author | VERIFIED | The todo is unchanged |

**Score:** 6/6 truths verified (0 present, behaviour-unverified).

## Second search

Words of my own over the templates, the READMEs, the skills outside the vendored copies, the contributing guide, the
security policy, the pull request template and the pages of `docs/` outside the ADRs and upstream records: diagrams,
spelling and prose, merging and the ruleset, titles, dependency updates and alerts, upstream texts and reviews,
licences, CI and security. The four templates other than the page template, the README, `config/vale/README.md`, and the
skills `merge-pull-request`, `ship-pull-request` and `writing-for-readers` were read whole.

No text contradicts one of these ADRs. The places that tell part of a decision name the owner and give a step, an
instruction to a writer or what a person meets. The header of `docs/templates/upstream-issue.md` sums up ADR-0030 in one
clause next to its citation, which is read as a pointer and not as a retelling.

## Commands

| Command | Result |
| --- | --- |
| `test-changed-dependencies.sh` | 117 passed, 0 failed |
| `scripts/lint.sh` with 16 quick steps (actionlint, zizmor, shellcheck, editorconfig, reuse, typos, vale, latin-script, link-cycles, link-anchors, skill-mapping, claude-md, claude-md-citations, claude-tracking, cooldown, renovate) | 16 passed |
| `./gradlew spotlessCheck checkAdrs checkDiagrams` | BUILD SUCCESSFUL |

The whole build, Qodana, the whole lint and the four other script tests were not repeated; their inputs did not change
since the first verification, except as listed above.

## Advisory (new scope, unevidenced)

None.

## Infos

None changes the status.

| File | Line | Info |
| --- | --- | --- |
| `scripts/lint/link-cycles.sh` | 40-41 | The comment of `link_cycles_is_record` still lists the record class of ADR-0029; it cites the ADR and describes the function's own `case` |
| `docs/adr/0019-prose-linting-and-spell-checking.md` | 83-84 | Older than this task: the vendored copies that typos leaves out are given as two, and `_typos.toml` also leaves out the settings schema |
| `.github/workflows/ci.yml` | 522-524, 551 | Short reasons that ADR-0057 holds too stand at their settings; the SUMMARY's table of places that keep their text does not list them |
| `docs/adr/0016-ci-dependency-downloads.md` | 180 | A sentence changed without a new date and update note, as the plan says |
| SUMMARY of this task | headline, Performance | It still counts 27 files and names the commit `6bd8532d` only, while its file list has 28 with the page template of `7934d470` |

## Review questions of ADR-0029

For the two files of the fix: each keeps one purpose and its name, writes no rule a second time, links only to owners it
uses, and no part was added or moved. For the other changed artifacts the answers of the first verification stand: yes
to all five, with the infos above as the remainders seen.

## Human verification

None. The four open places wait for the author by the plan and are no gaps.

---

_Verified: 2027-01-02T10:36:29Z_
_Verifier: Claude (gsd-verifier)_
