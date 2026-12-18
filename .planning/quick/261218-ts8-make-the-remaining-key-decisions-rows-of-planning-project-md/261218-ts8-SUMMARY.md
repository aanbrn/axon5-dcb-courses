---
phase: quick-261218-ts8
plan: 01
subsystem: planning
tags: [adr-0029, key-decisions, project-md, owners]

requires: []
provides:
  - 17 Key Decisions rows of .planning/PROJECT.md that cite their owners instead of restating them
  - the todo on the remaining Key Decisions rows, closed with an Outcome note
affects: [orchestrator STATE.md update, follow-up todos for the copies found outside PROJECT.md]

actuals:
  tokens: 4900
  tasks: 3
  commits: 3

plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: 8ca0f213dd54577bcc546356129341afdf0d7e22

tech-stack:
  added: []
  patterns: [decision in a few words plus a plain-text owner ID, Outcome cells kept byte for byte]

key-files:
  created: []
  modified:
    - .planning/PROJECT.md
    - .planning/todos/completed/2026-12-18-make-the-remaining-key-decisions-rows-cite-their-owners.md

key-decisions:
  - "Seventeen Key Decisions rows cite their owners in plain text and keep their Outcome cells (P-1 widened the todo's five rows)"
  - "The formatting row stays, because the Constraints section of PROJECT.md states its choice (D-02)"

requirements-completed: []

duration: 35min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts8 Plan 01: Make the remaining Key Decisions rows cite their owners Summary

**Seventeen Key Decisions rows of `.planning/PROJECT.md` now hold the decision in a few words and cite INFRA-09, INFRA-11,
ADR-0045, ADR-0010, ADR-0046 and eleven more owners in plain text, with every Outcome cell unchanged and the todo closed.**

## Performance

- **Duration:** about 35 min, of which about 7 min was the full `scripts/lint.sh`
- **Completed:** 2026-12-18T15:08:00Z
- **Tasks:** 3
- **Files modified:** 3 under the task commits (`.planning/PROJECT.md` and the todo, moved), plus this SUMMARY

## Accomplishments

- The five rows of the todo (single source of versions, BOM alignment, line width, test class suffix, Gradle wrapper
  9.9.3) cite INFRA-09; INFRA-11 with ADR-0045; the `maxLineWidth` declaration; ADR-0010; ADR-0046.
- Of the four rows the todo asked to read, three cite GH-06 with GH-07, TOOL-01 to TOOL-03 and TEST-10; the formatting
  row stays (D-02).
- Nine more rows that restate an owner cite ADR-0007, UI-07, UI-08 with UI-09, GH-05, ADR-0013, ADR-0014, INFRA-08,
  CICD-02 with ADR-0008 and TEST-14 (planning decision P-1).
- The todo is in `.planning/todos/completed/` with its text unchanged and an Outcome note.

## Task Commits

1. **Task 1: five named rows** - `9f13db55` (docs)
2. **Task 2: read rows and nine further rows** - `2c1460b2` (docs)
3. **Task 3: close the todo** - `8ca0f213` (docs)

The SUMMARY is left uncommitted for the orchestrator.

## Files Created/Modified

- `.planning/PROJECT.md` - 17 Key Decisions rows reduced, every other line unchanged against `f6adeb97`
- `.planning/todos/completed/2026-12-18-make-the-remaining-key-decisions-rows-cite-their-owners.md` - the closed todo,
  moved from `.planning/todos/pending/` with `git mv`

## Copies removed

Each row is found by its content; the base line is the line at `f6adeb97`. Every owner was confirmed on the tree
before the edit.

| Base line | Base text (in a few words) | New text | Owner (file and line) |
| --------- | -------------------------- | -------- | --------------------- |
| 121 | the per-ecosystem list: catalog for everything Gradle consumes, `.java-version`, `.nvmrc`, `packageManager` with lockfile, SHA for Actions | `(INFRA-09)` | `.planning/REQUIREMENTS.md:13` (INFRA-09); the Action pins also `docs/adr/0040-*.md:67` |
| 141 | the examples (Spring Boot's Jackson, a BOM's transitive libraries) | cut | Jackson group and comment `renovate.json5:283-288`, group rules `renovate.json5:261` |
| 141 | the group per catalog BOM, the `api` constraint referencing a catalog alias | `(INFRA-11, ADR-0045)` | `.planning/REQUIREMENTS.md:14` (INFRA-11); `docs/adr/0045-*.md:56-66` (constraint for an alert on a transitive dependency) |
| 141 | the release-train examples: Axon with Axoniq, Kotlin compiler with stdlib, Spring Boot's own modules | cut, rule stays | groups `kotlin`, `spring-boot`, `axon` in `renovate.json5:262-296`; `gradle/libs.versions.toml:16-17` (the `axon` comment) |
| 143 | ktfmt kotlinlang style with `maxWidth` 120 | `maxLineWidth` in `courses.root.gradle.kts` | `build-logic/src/main/kotlin/courses.root.gradle.kts:127-141` |
| 143 | taplo `column_width`, Prettier `printWidth`, `proseWrap: preserve` | same | `.taplo.toml:4`, `.prettierrc.yaml:3-8`, `.editorconfig:16,25` |
| 143 | the 140 backstop, kept in the row | kept | declared in `config/detekt/detekt.yml:135-137` |
| 145 | the five suffixes `*Test` to `*FunctionalTest` | `(ADR-0010)` | `docs/adr/0010-*.md:83-84` |
| 145 | "no Maven-style `*IT`" and "a Konsist rule checks the suffix per source set" | cut | `docs/adr/0010-*.md:83-84`, `TestNamingArchitectureTest` at `:149` |
| 147 | release date 2026-11-27, four days, CICD-04 cooldown | `(ADR-0046)` | `docs/adr/0046-*.md:15,66-69` |
| 147 | `LatestMinorVersion` (IntelliJ `Default` profile, HIGH, `failThreshold: 0`), first failure on PR #41, profile switch since 2026-12-02, row of 2026-12-02 | cut | `docs/adr/0018-*.md:73,261-290` (section Gradle version freshness) and the row `Renovate alone keeps the Gradle wrapper current` |
| 147 | the checksum from services.gradle.org, the local Renovate dry-run lookup | cut | not in a rule: facts of the one-off verification, kept in `.planning/quick/261201-s93-*/261201-s93-SUMMARY.md:38,70,114` |
| 122 | TypeID definition: type prefix, UUIDv7, base32; stored as native `uuid` | `(ADR-0007)` | `docs/adr/0007-*.md:11-12,50-51`; IDEM-04 `.planning/REQUIREMENTS.md:84` |
| 123 | a UI-SPEC per UI-bearing phase | `(UI-07)` | `.planning/REQUIREMENTS.md:112` |
| 124 | axe checks in component and E2E tests | `(UI-08, UI-09)` | `.planning/REQUIREMENTS.md:113-114` |
| 125 | PR via `/gsd-ship`; ruleset settings (PR required, checks, linear history) | `(GH-06, GH-07)` | `.planning/REQUIREMENTS.md:193-194`; `.github/rulesets/main.json` |
| 126 | GSD `create_tag: false` | `(GH-05)` | `.planning/REQUIREMENTS.md:192` (GSD milestone tagging disabled); `.planning/config.json:15` pinned by `governance/gsd-config-policy.json:15` |
| 127 | one record per case in `docs/upstream/`, workaround markers by record ID, CI consistency check | `(ADR-0013)` | `docs/adr/0013-*.md:7,17-18`; UPS-01 `.planning/REQUIREMENTS.md:198` |
| 128 | nothing dropped | the three choices tagged `(TOOL-01, TOOL-02, TOOL-03)` | `.planning/REQUIREMENTS.md:205-207` |
| 129 | "project-local" | `(ADR-0014)` | placement: `docs/adr/0043-*.md:7` and AIDEV-01 `.planning/REQUIREMENTS.md:212`; vetting: `docs/adr/0014-*.md:7,17-25` |
| 130 | Gradle Node plugin; BFF OpenAPI, generated client, frontend build chain | `(INFRA-08)` | `.planning/REQUIREMENTS.md:28` |
| 131 | `bootBuildImage` for JVM, Web Servers buildpack for frontend, no Dockerfiles | `(CICD-02, ADR-0008)` | `.planning/REQUIREMENTS.md:149`; `docs/adr/0008-*.md:12,30,35` |
| 132 | "no Kotest runner" | `(TEST-14)` | `.planning/REQUIREMENTS.md:143`; `docs/adr/0010-*.md:79-80` (Libraries, D-21) |
| 136 | detekt `comments` rules, Dokka `failOnWarning` | `(TEST-10)` | `.planning/REQUIREMENTS.md:138`; the detekt rule set is `docs/adr/0035-*.md` |

Rows 130 and 131 also lost the same clauses from their reason cells (the build chain and "no Dockerfiles"), so the
lines above cover both cells.

## Rows read to their owners

The verdict of the plan on all 41 rows of the Key Decisions table, checked on the tree. The number is the line at
`f6adeb97`; every row is still one line.

| Base line | Verdict and owner |
| --------- | ----------------- |
| 111 | Stays: Core Value states the choice |
| 112 | Stays: Constraints, Tech stack (backend) |
| 113 | Stays: Constraints, Event store |
| 114 | Stays: Constraints, Architecture |
| 115 | Already cites its owner (ADR-0026) |
| 116 | Already cites its owners (ADR-0020, ADR-0021) |
| 117 | Already cites its owners (DOC-03, ADR-0044) |
| 118 | Stays: Out of Scope states the choice (comparison in docs only) |
| 119 | Stays: Out of Scope states the choice (no authentication in v1) |
| 120 | Stays: Context states the choice (AI-assisted process is a deliverable) |
| 121 | Reduced, Task 1: INFRA-09 |
| 122 | Reduced, Task 2 (P-1): ADR-0007 |
| 123 | Reduced, Task 2 (P-1): UI-07 |
| 124 | Reduced, Task 2 (P-1): UI-08, UI-09 |
| 125 | Reduced, Task 2 (the todo's reading): GH-06, GH-07 |
| 126 | Reduced, Task 2 (P-1): GH-05 |
| 127 | Reduced, Task 2 (P-1): ADR-0013 |
| 128 | Reduced, Task 2 (the todo's reading): TOOL-01, TOOL-02, TOOL-03 |
| 129 | Reduced, Task 2 (P-1): ADR-0014 |
| 130 | Reduced, Task 2 (P-1): INFRA-08 |
| 131 | Reduced, Task 2 (P-1): CICD-02, ADR-0008 |
| 132 | Reduced, Task 2 (P-1): TEST-14 |
| 133 | Stays: Constraints, Test build structure |
| 134 | Stays: Constraints, Frontend |
| 135 | Stays (the todo's reading): Constraints, Formatting states the choice, TEST-09 delivers it |
| 136 | Reduced, Task 2 (the todo's reading): TEST-10 |
| 137 | Already cites its owner (ADR-0003) |
| 138 | Already cites its owner (ADR-0002) |
| 139 | Stays: no other artifact states the locking deferral |
| 140 | Stays: the row names its declaration in `mise.toml`, whose comment carries the same reason |
| 141 | Reduced, Task 1: INFRA-11, ADR-0045 |
| 142 | Stays: no other artifact states Node.js 26 |
| 143 | Reduced, Task 1: `maxLineWidth` in `courses.root.gradle.kts` |
| 144 | Already cites its owner (ADR-0041) |
| 145 | Reduced, Task 1: ADR-0010 |
| 146 | Already cites its owner (ADR-0018) |
| 147 | Reduced, Task 1: ADR-0046 |
| 148 | Already cites its owner (ADR-0033) |
| 149 | Already cites its owner (`rebaseWhen` in `renovate.json5`) |
| 150 | Already cites its owner (ADR-0037) |
| 151 | Already cites its owner (ADR-0018) |

Count: 5 reduced in Task 1, 12 reduced in Task 2 (3 of the todo's reading, 9 of P-1, all 12 as the plan listed
them), 11 already cite, 10 stay because another section states the choice, 3 stay because no other artifact states
the choice: 5 + 12 + 11 + 10 + 3 = 41.

## ADR-0029 review

Purpose of `.planning/PROJECT.md`, in one sentence: it states what the project is and what it must achieve, and logs the
decisions the author made with their reasons and outcomes.

1. Can the purpose be stated in one sentence, with one reason to change? Yes.
2. Is every rule it states written only here, copied from no owner and copied by no other artifact? Inside the file:
   yes now, since no reduced row restates an owner and the rows that stay have no other owner (see the verdicts above).
   The other direction: no. Four other artifacts copy what the Key Decisions own or restate a rule that its owner holds
   (findings 1 to 3 below), and one finding is a stale status (finding 4).
3. Does every link point to the owner of something the artifact uses, with none pointing back to a user or only
   mentioning another artifact? Yes. The file holds no Markdown link, no code-span path to a Markdown file and no
   mention of the tooling page; the citations are plain-text IDs. The skill `dependency-conflict-resolver` and the
   tooling page point here, which is a use of the Key Decisions.

The review gives findings only. It says nothing about whether any text is clear; the author alone confirms that.

Findings, none edited, each with a one-line proposal:

1. The hand-written Decision Precedence section of `.claude/CLAUDE.md` (lines 477-480) restates the buildpack, the
   version sources (catalog and `packageManager`) and the release-please and branch decisions that CICD-02, INFRA-09,
   GH-05 and GH-07 own, and the no-mapping-generators bullet restates TEST-18 and the Out of Scope table of
   REQUIREMENTS.md. Proposal: replace each bullet by a citation of its owner ID.
2. `.planning/ROADMAP.md` line 384 (the INFRA-09 and INFRA-10 row of the Cross-Cutting Conventions) restates the version
   sources of INFRA-09, and line 388 (TEST-11, TEST-12 and TEST-14) restates the suffix list of ADR-0010 and the runner
   conventions that the Key Decisions row for the test class suffix owns. Proposal: keep the sub-scopes by phase, cite
   INFRA-09 for the sources, and cite ADR-0010 for the suffix list.
3. `.planning/codebase/CONVENTIONS.md:117` (line width) and `.planning/codebase/STACK.md:82` (Jackson free to move ahead
   of the BOM) restate the line width and the BOM alignment rows without citing them. They are generated by the mapper,
   so the fix belongs to the `codebase-map-citations` skill and the next remap: cite the row's owners (`maxLineWidth`,
   INFRA-11 with ADR-0045).
4. The Outcome cells of rows 121, 122, 127, 128, 129 and 133 state a status that is no longer current (for example row
   128 says the `doctor` check is pending, while TOOL-03 is checked off; row 121 says images follow in Phase 2 and the
   Phase 2 images are in the catalog). Proposal: refresh them at the next phase transition, as the Evolution section of
   PROJECT.md says.

Copies that stay by design: the comments at `gradle/libs.versions.toml:19` and `renovate.json5:283` state a fact about
their own block (ADR-0029, Scope and owner), and `docs/tooling.md:494` states the `proseWrap: preserve` consequence for
the tooling page, not the row's decision.

## Notes for the orchestrator

- **STATE.md todo line to close.** `.planning/STATE.md:176` is
  `- [2026-12-18] [planning] Make the remaining Key Decisions rows cite their owners - [todo file](.planning/todos/pending/2026-12-18-make-the-remaining-key-decisions-rows-cite-their-owners.md)`;
  remove it, since the todo is now in `.planning/todos/completed/`.
- **STATE.md quick-task row to add.**
  `| 261218-ts8 | Make the remaining Key Decisions rows of .planning/PROJECT.md cite their owners | 2026-12-18 | <final merge hash> | <path of this directory> |`.
- **Scope decision P-1.** The todo named five rows plus four to read. Reading all 41 found nine more that restate an
  owner without citing it (TypeID, UI phasing, Storybook, release-please, upstream-first, skills, frontend subprojects,
  buildpacks, JUnit 6), so Task 2 reduced them too. The Outcome note of the todo says so.
- **`.claude/CLAUDE.md` was not regenerated.** `generateProjectSection` reads only the title, What This Is, Core Value and
  Constraints of PROJECT.md, none of which changed, and the `claude-md` lint step proved the 7 generated sections equal
  what `generate-claude-md` writes. No commit of this item touches `.claude/CLAUDE.md`.
- **Proposed todos, one per artifact with findings (ADR-0029, Found violations).**
  1. `.claude/CLAUDE.md`, hand-written Decision Precedence: cite CICD-02, INFRA-09, GH-05, GH-07 and TEST-18 instead of
     restating them (finding 1).
  2. `.planning/ROADMAP.md`, Cross-Cutting Conventions rows INFRA-09 and TEST-11, TEST-12, TEST-14: cite INFRA-09 and
     ADR-0010 (finding 2).
  3. `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/STACK.md`: cite the owners of the line width and the
     Jackson alignment through the mapper skill at the next remap (finding 3).
  4. `.planning/PROJECT.md`, six stale Outcome cells (finding 4): refresh at the next phase transition.
- **Citation of ADR-0014 for row 129.** ADR-0014 states the vetting of third-party skills, ADR-0043 the placement of the
  project's own skills, and AIDEV-01 the plugin rule. The plan names ADR-0014 alone for the row, so the row cites it;
  the owners of the other two parts are in the table above.
- **Two verification facts of row 147** (the services.gradle.org checksum and the Renovate dry-run lookup) are held in
  no ADR or requirement. They are facts of the one-off verification, not rules, and the SUMMARY of quick task 261201-s93
  keeps them, so they were cut with the rest of the row's history.
- `.planning/PROJECT.md` is not in the Spotless contract and was never run through Prettier.

## Deviations from Plan

None - plan executed exactly as written.

One note on method, not a deviation: the plan's line range for the `maxLineWidth` declaration in
`courses.root.gradle.kts` (128-141) is 127-141 in the worktree, and the two skills `axoniq-app-development:axoniq-app-dev` and
`gradle-skills:gradle-best-practices` that the prompt asked to load were not loaded, because the item changes
Markdown in `.planning/` only and no Axon or Gradle file.

## Issues Encountered

None.

## Verification

Every command ran from the worktree root. Commits: `9f13db55` (Task 1), `2c1460b2` (Task 2), `8ca0f213` (Task 3, the
final commit, which holds all planned content; the SUMMARY is untracked).

| Command | Result | Commit |
| ------- | ------ | ------ |
| Task 1 `<verify>` lines (grep counts, Outcome and reason cell diffs, 43-line table, line guard, link guard) | all 16 values as expected: 1 0 1 0 1 0 1 0 1 1 0 0 0 43 0 0 | `9f13db55` content, before commit |
| `mise x -- scripts/lint.sh editorconfig typos latin-script claude-md link-cycles` | 5 steps, 5 passed | before `9f13db55` |
| Task 2 `<verify>` lines | all 8 values as expected: 0 0 1 0 0 43 0 0 | `2c1460b2` content, before commit |
| `mise x -- scripts/lint.sh editorconfig typos latin-script claude-md link-cycles` | 5 steps, 5 passed | before `2c1460b2` and again before `8ca0f213` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL in 5s | `8ca0f213` |
| `mise x -- scripts/lint.sh` | exit 0, `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (the `renovate` step printed an RE2 fallback warning and validated the config) | `8ca0f213` |
| Task 3 `<verify>` lines | see the list below | `8ca0f213` plus this SUMMARY |

No Kotlin or Gradle file changed, so Qodana was not run.

## Self-Check: PASSED

Task 3 verify lines, run after this SUMMARY was written, all as expected: the todo is in `completed/` and gone from
`pending/` (0); its Problem and Solution equal the base byte for byte (0); the Outcome names `261218-ts8`, INFRA-09,
ADR-0010, ADR-0046, GH-06, TEST-10, ADR-0007, CICD-02 and Constraints (0 missing); no line over 120 columns (0); the five
SUMMARY sections exist (0 missing); 41 rows of the verdict table (41); the five files named (0 missing); the commits of
the item touch only PROJECT.md, the todo and the plan directory (0 files outside).

Planned commits only: `git rev-list --count d6284c29..HEAD` is 3 and no commit touches `.claude/CLAUDE.md`.
