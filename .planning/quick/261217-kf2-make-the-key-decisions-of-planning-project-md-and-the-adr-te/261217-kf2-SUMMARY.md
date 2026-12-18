---
phase: quick-261217-kf2
plan: 01
subsystem: documentation
tags: [adr-0029, adr-0044, key-decisions, owners, docs]
requires:
  - phase: quick-261217-kf1
    provides: the tooling-page rules moved to owners (ADR-0046), merged into the base
provides:
  - "Key Decisions rows 117, 144, 146, 148, 149 and 151 of .planning/PROJECT.md cite their owners"
  - "the DOC-03 row of .planning/ROADMAP.md and the prompt of docs/templates/adr.md cite ADR-0044"
  - "the todo on the Key Decisions and the ADR template closed"
affects: [codebase map remap, Key Decisions review]
actuals:
  tokens: 5200
  tasks: 3
  commits: 3
plan_head_before: 4bde27c087b42b8c7fd71bc19b5f108087f31598
plan_head_after: 7410d0eb256eb4d4b5e8cd769ed4021b2a214dea
tech-stack:
  added: []
  patterns: ["a rule is written once; Key Decisions rows keep the decision, a plain-text owner citation and one reason"]
key-files:
  created: []
  modified:
    - .planning/PROJECT.md
    - .planning/ROADMAP.md
    - docs/templates/adr.md
    - .planning/todos/completed/2026-12-16-make-project-md-key-decisions-and-the-adr-template-cite-owners.md
key-decisions:
  - "Row 149 cites the rebaseWhen declaration in renovate.json5, because no ADR states the rebase rule and the tooling page links back to .planning/PROJECT.md"
requirements-completed: []
coverage:
  - id: D1
    description: "The clarity rule is cited to ADR-0044 in PROJECT.md row 117, the DOC-03 roadmap row and the ADR template, with no restatement left"
    verification:
      - kind: other
        ref: "Task 1 verify commands (grep and line diff guards against 714f74af)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Key Decisions rows 144, 146, 148, 149 and 151 cite ADR-0041, ADR-0018, ADR-0033, renovate.json5 and ADR-0018 with unchanged Outcome cells"
    verification:
      - kind: other
        ref: "Task 2 verify commands (grep and line diff guards against 714f74af)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The review of the edited artifacts reads clearly and the proposals are worth acting on"
    verification: []
    human_judgment: true
    rationale: "Only the author confirms that a text is clear (ADR-0044)"
duration: 40min
completed: 2026-12-18
status: complete
---

# Phase quick-261217-kf2 Plan 01: Key Decisions and the ADR template cite owners Summary

**Six Key Decisions rows, the DOC-03 roadmap row and the ADR template now cite the owners of the rules they restated (ADR-0044, ADR-0041, ADR-0018, ADR-0033 and the `rebaseWhen` declaration of `renovate.json5`), and the todo is closed.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3
- **Files modified:** 4 (three edited artifacts and the moved todo)

## Accomplishments

- The clarity rule of ADR-0044 is cited, not restated, in the Key Decisions row of DOC-03, the DOC-03 row of the
  roadmap and the template's prompt, which still tells the writer that the author reads the subsection before the ADR
  is accepted.
- Rows 144, 146, 148, 149 and 151 are the decision, a plain-text owner and a one-line reason, with every Outcome cell
  byte for byte as before. The table keeps its 43 rows and `.planning/PROJECT.md` still has no Markdown link and no
  code-span path to a Markdown file.
- No generated section of `.claude/CLAUDE.md` changed (D-04), so the file was not regenerated.

## Task Commits

1. **Task 1: Cite ADR-0044 for the clarity rule** - `5ed06210` (docs)
2. **Task 2: Make five Key Decisions rows cite their owners** - `07f94a02` (docs)
3. **Task 3: Close the todo** - `7410d0eb` (docs)

**Plan metadata:** this SUMMARY is left uncommitted by design.

## Files Created/Modified

- `.planning/PROJECT.md` - six Key Decisions rows cite owners
- `.planning/ROADMAP.md` - DOC-03 row cites ADR-0044
- `docs/templates/adr.md` - the prompt to the writer cites ADR-0044
- `.planning/todos/completed/2026-12-16-make-project-md-key-decisions-and-the-adr-template-cite-owners.md` - moved from
  pending, with an Outcome note

## Copies removed

| File and line (base 714f74af) | Base text, in a few words | New text | Owner (file and line on the final tree) |
| --- | --- | --- | --- |
| `.planning/PROJECT.md:117`, Decision cell | clarity "confirmed by the author's reading (DOC-03)" | adds `, ADR-0044` | `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:50-53` |
| `.planning/PROJECT.md:117`, Outcome cell | "because no check may let a model decide whether a text is clear" | `(quick task 261212-vcw, ADR-0044)`; the dated removal stays as history | `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:25, 50` |
| `docs/templates/adr.md:44-46` | "Whether the subsection is clear ... because no check lets a model decide whether a text is clear (author decision of 2026-12-12)" | "The author alone confirms that the subsection is clear for its reader by reading it before the ADR is accepted (ADR-0044)." | `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:50-53` |
| `.planning/ROADMAP.md:387` | "confirmed by the author alone, who reads it, because no check lets a model decide ... (author decision of 2026-12-12, quick task 261212-vcw)" | "the author alone confirms the subsection by reading it (ADR-0044)" | `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:50-53` |
| `.planning/PROJECT.md:144` | a sidecar-lock move whose paths differ only in the tool version counts as modified; npm integrity hashes, uv upload times and PyPI path segments normalise like digests | `(ADR-0041)` | `scripts/governance/check-pr.sh:4-12` (exemption and sidecar rule), `:103-112` (normalisation), `:131` (`is_sidecar_version_move`); `docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md:15-16, 47-49` |
| `.planning/PROJECT.md:144` | the cases that still need `governance-approved` (an added or removed dependency, another tool's or hash's directory, a human author, every other governed file); the WR-07 cost note | dropped | `scripts/governance/check-pr.sh:4-12`; `docs/adr/0041-...md:15-16`; the WR-07 note is history (STATE.md) |
| `.planning/PROJECT.md:146` | profile file, Spring `@Bean` entry point, pinned Axon plugin, `failThreshold: 0` | `ADR-0018 decides its profile, Spring entry point and Axon Framework plugin` | `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:53, 78, 108`; `qodana.yaml:16-17` |
| `.planning/PROJECT.md:146` | image pinned once as tag + digest, run by `scripts/qodana.sh`, Renovate year.minor rule, manual merge, IDE parity | dropped | `qodana.yaml:8-10`; `renovate.json5:435-441`; `docs/adr/0018-...md:154`; `docs/tooling.md:261` |
| `.planning/PROJECT.md:146` | `EditorConfigOptionRedundancy` and build-output exclusions | dropped | `qodana.yaml:20-28`; `build-logic/src/main/kotlin/courses.governance.gradle.kts:193`; `docs/tooling.md:271-272` |
| `.planning/PROJECT.md:146` | choice of `Default` over `qodana.recommended`; the pin not in the catalog; 2026.3 adopted in the cooldown; 12 and 240 findings | dropped | `qodana.yaml:12-14`; Key Decisions row 121; `docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md:64`; `docs/adr/0018-...md:12` (counts are history, quick task 261122-kqn) |
| `.planning/PROJECT.md:148` | inputs script, runs on every push to main, job always ends `success`, shell test, rejected third-party filter, ADR-0010 amendment | `(ADR-0033)` | `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:36-37, 49, 100-105, 132, 145-147, 372, 389` |
| `.planning/PROJECT.md:149` | setting in the last package rule and `vulnerabilityAlerts`, the automerge case, the group case, the rebase checkbox, PR and commit limits, the local lookup (Renovate 44.259.1) | `` (`rebaseWhen: "conflicted"` in `renovate.json5`) `` | `renovate.json5:44, 459-472`; `docs/tooling.md:1104-1115` (the local lookup is history, quick task 261201-vdf) |
| `.planning/PROJECT.md:151` | the one switched-off inspection pinned by `checkQodanaProfile`, why the profile and not an exclude, IDE parity, the 9.9.3 history | `(ADR-0018)` | `docs/adr/0018-...md:73-78, 154, 261-285`; Key Decisions row 147; `docs/adr/0046-...md:66` |

## Places that restate the clarity rule

Found by `git grep -n -i -e 'text is clear' -e 'clear for its reader' -e 'clarity confirmed' -e 'confirmed by the author' -e ADR-0044 -e 0044-findings` on the final tree.

- **Copies this item removed:** `.planning/PROJECT.md:117`, `.planning/ROADMAP.md:387`, `docs/templates/adr.md:44-46`.
- **Ordinary artifacts that still restate the rule:**
  - `.claude/skills/writing-for-readers/SKILL.md:105, 111` (gives no verdict on clarity; judges findings by ADR-0044).
    Owner: sibling 261217-kf0.
  - `.claude/skills/upstream-contribution/SKILL.md:18, 43-44` cite ADR-0044 with the gloss "findings judged by their
    meaning, and clarity confirmed by the author alone". No pending todo owns it.
  - `docs/tooling.md:702, 727-728` cite ADR-0044 with the glosses "a finding counts by its meaning" and "the author
    alone confirms the clarity of a text". No pending todo owns it.
- **Records that keep their text (ADR-0029 Rule 4):** `docs/adr/0029-...md:36, 178` and `docs/adr/0030-...md:64, 181,
  224, 308-311` cite ADR-0044; `.planning/STATE.md:134, 455, 463`, `.planning/RETROSPECTIVE.md:135, 154`,
  `.planning/notes/explain-from-simple-to-complex.md:82-83` and the seed `SEED-261201-dw3` record the decision as
  history.
- **Citations that restate nothing:** `docs/adr/0044-...md` itself (the owner) and `docs/upstream/0025-...md:197`
  (confirmed by the author for another matter).
- **Rebase rule:** stated by `renovate.json5:44, 459-472` (the declaration and the comment above the last package
  rule) and `docs/tooling.md:1104-1115` (the Notes). No ADR states it (`git grep -l -F rebaseWhen -- docs/adr` finds
  none, and ADR-0046 says nothing about rebasing), so row 149 cites the declaration in `renovate.json5`; it cannot cite
  the tooling page, which links back to `.planning/PROJECT.md`.
- **Planning history that names these terms** (no edit): `.planning/quick` 52 files, `.planning/phases` 1,
  `.planning/debug` 3, `.planning/todos/completed` 6 (before the move of this todo), `.planning/milestones` 0,
  `.planning/research` 0, `.planning/spikes` 0.

## ADR-0029 review

Findings only; no verdict on whether a text is clear (the author alone confirms that).

- `.planning/PROJECT.md`. Purpose: the project definition and its Key Decisions log, with one reason to change.
  1. Yes. 2. No, for the rows below. 3. Yes: no Markdown link, no code-span path to a Markdown file, owners cited as
  plain IDs.
  Of the 43 Key Decisions rows, 6 were reduced here; 5 more still cite an owner (rows 115, 116, 137, 138, 150). Rows
  that record a choice no other artifact owns: the other 23. Rows that still restate a rule another artifact owns:
  - Row 121 (single source of truth for versions): the version catalog and `.java-version`, `.nvmrc`, `mise.toml`.
  - Row 141 (BOM alignment and release trains): `platform/build.gradle.kts` and the comment at `renovate.json5:283`.
  - Row 143 (line width 120 for every artifact): `.editorconfig:12-25` and `.prettierrc.yaml`.
  - Row 145 (test class suffix per suite): ADR-0010 and the Konsist rule that checks it.
  - Row 147 (Gradle wrapper 9.9.3 exception): ADR-0046:66 and ADR-0018:261-285.
  - Rows 125, 128, 135 and 136 (Git workflow, mise tools, formatting, ktfmt and detekt) were not read down to their
    owners; they may hold copies too.
- `docs/templates/adr.md`. Purpose: the shape of a new ADR, with one reason to change. 1. Yes. 2. Yes: the clarity
  rule is cited, the prompt to the writer stays. 3. Yes: it cites ADR-0029 and ADR-0044 in plain text and links to no
  user.
- `.planning/ROADMAP.md`, DOC-03 row only, question 2: the row still states the ADR placement duties of ADR-0029-era
  plans (the plan fixes numbers and file names, the subsection's shape and the research rows); the clarity rule is
  now cited. Proposal: none for the clarity rule; the shape duties belong to `docs/templates/adr.md` and are a
  separate finding for a later roadmap pass.

## Notes for the orchestrator

- **STATE.md.** This item does not touch `.planning/STATE.md`. Close the todo line 169:
  `- [2026-12-16] [planning] Make the PROJECT.md Key Decisions and the ADR template cite owners ...` (the line that
  links `.planning/todos/pending/2026-12-16-make-project-md-key-decisions-and-the-adr-template-cite-owners.md`; the
  file is now under `.planning/todos/completed/`), and add the row `261217-kf2 | Make the Key Decisions and the ADR
  template cite owners | 2026-12-18 | 7410d0eb` to the quick-task table.
- **Owner of row 149.** `renovate.json5` (`rebaseWhen: "conflicted"`, lines 44 and 472, with the comment above the last
  package rule). No ADR states the rule, and `docs/tooling.md` cannot be cited because it links back to
  `.planning/PROJECT.md` (ADR-0029, rule 3).
- **`.claude/CLAUDE.md` was not regenerated.** `generateProjectSection` reads only the title, What This Is, Core Value
  and Constraints of `.planning/PROJECT.md`, none of which changed. The `claude-md` lint step reports 7 sections equal
  to what `generate-claude-md` writes.
- **Proposed todo (one for the artifact).** "Make the remaining Key Decisions rows of `.planning/PROJECT.md` cite their
  owners": rows 121, 141, 143, 145 and 147 as listed in the review, plus a read of rows 125, 128, 135 and 136 for the
  same finding.
- **Other findings and proposals.** The `upstream-contribution` skill (lines 18, 43-44) and the tooling page (lines
  702, 727-728) cite ADR-0044 with a short gloss: the author decides whether to shorten them to a bare citation.
  `writing-for-readers` belongs to 261217-kf0. The shape duties in the DOC-03 roadmap row: leave to a later roadmap pass.
- **Commit trailer.** The commits carry `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>` (the model that
  ran; the batch context named Opus 5.5).

## Decisions Made

- Row 149 cites the `renovate.json5` declaration, the fallback of the plan, because no ADR at the base states the
  rebase rule.

## Deviations from Plan

None - plan executed exactly as written. The guard base 714f74af was still valid: `git diff 714f74af HEAD` of the three
edited files was empty before the first edit, so no precondition needed adapting. Task 2 replaced the five rows with a
short Python script, which asserted each old Outcome cell before writing, instead of five Edit calls; the result is the
same text.

## Issues Encountered

None.

## Verification

All commands ran in the worktree. `mise x --` prefixes the Gradle and lint runs.

| Command | Result | Commit it ran on |
| --- | --- | --- |
| Task 1 grep and diff guards (11 lines) | all as expected (0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0) | working tree before `5ed06210` |
| `./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | working tree before `5ed06210` |
| `scripts/lint.sh editorconfig typos vale latin-script claude-md link-cycles` | 6 of 6 steps passed | working tree before `5ed06210` |
| Task 2 grep, row count and diff guards (19 lines) | all as expected (row count 43, other-line diff 0, link guard 0) | working tree before `07f94a02` |
| `scripts/lint.sh editorconfig typos latin-script claude-md link-cycles` | 5 of 5 steps passed | working tree before `07f94a02` |
| Task 3 todo, Outcome, 120-column and scope guards (6 lines) | all 0 | `7410d0eb` |
| `./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | `7410d0eb` |
| `scripts/lint.sh` (full) | 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial; `claude-md` used the GSD of the main checkout (notice) | `7410d0eb` |

Each commit also passed the lefthook pre-commit hook (format, gitleaks, reuse, typos, vale, editorconfig). No Kotlin or
Gradle file changed, so Qodana did not run.

## Self-Check: PASSED

- `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `docs/templates/adr.md` and the completed todo exist.
- Commits `5ed06210`, `07f94a02` and `7410d0eb` are ancestors of HEAD; `git rev-list --count` from
  `4bde27c0` to HEAD is 3.
- No commit touched `.claude/CLAUDE.md`, an ADR, `docs/tooling.md` or a record.
