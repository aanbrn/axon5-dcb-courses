---
phase: quick-261216-nel
plan: 01
subsystem: docs
tags: [adr, citations, adr-0029, upstream-publication]
requires: []
provides:
  - "Every in-scope citation of the upstream publication process, the dependency-update advisory and the clarity rule names the ADR that owns it"
affects: [261216-ned, 261216-nee, 261216-nef, 261216-neh]
actuals:
  tokens: 1500
  tasks: 3
  commits: 2
  plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
  plan_head_after: 112ccd7916b1d07e33bfea2160409e2ae007cd21
tech-stack:
  added: []
  patterns: ["citation-only edit guarded by a whitespace-normalised planned-text comparison"]
key-files:
  created: []
  modified:
    - .github/SECURITY.md
    - renovate.json5
    - mise.upstream.toml
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md
    - .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md
    - .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
    - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
key-decisions:
  - "ADR-0044 is cited as plain text in ADR-0029, because only item 261216-ned creates it"
  - "SECURITY.md keeps its ADR-0013 link for records and markers and gains an ADR-0030 link for publication"
requirements-completed: []
coverage:
  - id: D1
    description: "Eleven citation places name the ADR that owns the rule, and no other word changed"
    verification:
      - kind: other
        ref: "planned-text guard over all eleven files (nel_guard), whitespace-normalised"
        status: pass
    human_judgment: false
  - id: D2
    description: "No in-scope citation of a moved rule is left, and the files that still cite ADR-0013 are exactly the planned eight"
    verification:
      - kind: other
        ref: "git grep inventory with the planned list of files and counts"
        status: pass
    human_judgment: false
  - id: D3
    description: "The edits read correctly as citations of the owners, in particular the new SECURITY.md sentence and the plain-text ADR-0044 citation"
    verification: []
    human_judgment: true
    rationale: "Clarity is confirmed by the author alone; the guards prove only that no other word changed"
duration: 25min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-nel Plan 01: Repoint the remaining ADR-0013 citations Summary

**Eleven citations of ADR-0013 for the publication of upstream texts, the dependency-update advisory and the clarity rule now name ADR-0030, ADR-0031 and ADR-0044, with no other word changed.**

## Performance

- **Duration:** about 25 min, most of it the full `scripts/lint.sh` run
- **Started:** 2026-12-16T10:15:00Z
- **Completed:** 2026-12-16T10:38:00Z
- **Tasks:** 3
- **Files modified:** 11 (plus this SUMMARY)

## Accomplishments

- A reader who follows the citation in `.github/SECURITY.md`, `renovate.json5` or `mise.upstream.toml` lands on ADR-0030,
  which owns the publication of upstream texts and patches and the CodeRabbit CLI pin. SECURITY.md keeps its ADR-0013
  link, because the records and the markers are still ADR-0013's rule.
- ADR-0004 and ADR-0043 and the four pending todos that plan an upstream publication cite ADR-0030. ADR-0027 links
  ADR-0031 for the dependency-update advisory. ADR-0029 cites ADR-0044 for the rule that the author alone confirms
  clarity.
- The planned-text guard shows that, per file, the starting text with the planned old-to-new pairs applied equals the new
  text once whitespace is normalised. The guard passed in bash; no rule text around a citation changed.

## Task Commits

1. **Task 1: SECURITY.md, renovate.json5, mise.upstream.toml** - `650b9147` (docs)
2. **Task 2: four ADRs and four pending todos** - `112ccd79` (docs)
3. **Task 3: re-check, gates and this SUMMARY** - no commit of its own; the SUMMARY is left for the orchestrator

## Files Created/Modified

See the table in "Citations repointed". No file was created and none deleted.

## Citations repointed

| File and line (at the new commit)                                                                               | Old citation                                                    | New citation                                                                        | Owner and the rule it cites                                                          |
| --------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------- | ----------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| `.github/SECURITY.md:85-87`                                                                                     | none after "published upstream after the author's approval"    | link to ADR-0030 on its own line                                                    | ADR-0030, publication after the author's approval                                    |
| `renovate.json5:114`                                                                                            | `ADR-0013` in the CodeRabbit CLI manager description           | `ADR-0030`                                                                          | ADR-0030, the CodeRabbit CLI and its pin in `mise.upstream.toml`                     |
| `mise.upstream.toml:2`                                                                                          | `(ADR-0013, Publication)`                                       | `(ADR-0030)`                                                                        | ADR-0030, publication to upstream repositories                                       |
| `docs/adr/0004-gsd-configuration.md:450`                                                                        | `This ADR and ADR-0013 record the approval`                     | `This ADR and ADR-0030 record the approval`                                         | ADR-0030, the Codex second opinion and the author's approval of 2026-12-10           |
| `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md:95-97`                                                         | `[ADR-0013](0013-upstream-records-and-workaround-markers.md)`   | `[ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md)`           | ADR-0031, the dependency-update advisory (bullet rewrapped to three lines)           |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:36`                                         | `[ADR-0013](...), second amendment of 2026-12-12` (two lines)   | `(ADR-0044)` as plain text, joined into one line of 115 columns                     | ADR-0044, clarity confirmed by the author alone (created by 261216-ned)              |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:62`                                   | `on top of ADR-0013.`                                           | `on top of ADR-0030.`                                                               | ADR-0030, the publication process the skill adds working details to                 |
| `.planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md:27`                              | `publish the draft per ADR-0013`                                | `publish the draft per ADR-0030`                                                    | ADR-0030, approval, disclosure and self-contained text                               |
| `.planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md:29`      | `upstream (ADR-0013`                                            | `upstream (ADR-0030`                                                                | ADR-0030, search first and the rest of the process                                   |
| `.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md:30`            | `through the ADR-0013 upstream steps`                           | `through the ADR-0030 upstream steps`                                               | ADR-0030, the upstream steps                                                         |
| `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md:43`          | `forum threads first (ADR-0013)`                                | `forum threads first (ADR-0030)`                                                    | ADR-0030, search first                                                               |

## Citations left for another owner

Re-checked with `git grep` at the final commit. Every citation of a moved rule outside this item's scope, by the item that
handles it:

- **261216-ned:** `.claude/skills/writing-for-readers/SKILL.md:111`; `docs/adr/0030-upstream-publication-after-reviews-and-approval.md`
  (lines 6, 67, 86, 91, 305 and 310 name ADR-0013 for records, the Prior reports section and the supersession, and the
  rule bullets move to ADR-0044 there).
- **261216-nee:** `docs/tooling.md` (eight hits: lines 88, 661, 666, 734, 764, 1049, 1068 and 1107) and its todo
  `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` (lines 26 and 58).
- **261216-nef:** `.claude/skills/upstream-contribution/SKILL.md` (19 hits, lines 3 to 146), its todo
  `2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md` (lines 18 to 39), and the generated
  `.claude/CLAUDE.md:443`, the description of that skill, whose source is the skill itself.
- **261216-neh:** `docs/templates/upstream-issue.md` (four hits) and `docs/templates/upstream-record.md` (eleven hits)
  with their todos `2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md` (lines 18 to 22) and
  `2026-12-14-make-the-upstream-record-template-follow-adr-0029.md` (lines 15 to 29).
- **Orchestrator, no todo, not edited here:** `.planning/STATE.md`, lines 134, 230, 247, 254, 255, 338, 362 and 437 in this
  worktree (the plan listed them one line earlier; the file has since gained a line).
- **Planning history, a dated record:** `.planning/notes/explain-from-simple-to-complex.md:84` (section "Update of
  2026-12-12"), three hits in `.planning/RETROSPECTIVE.md` (lines 56, 107 and 132), and the directories `.planning/quick`
  (1436 hits), `.planning/quick-batches` (6), `.planning/phases` (24), `.planning/todos/completed` (64) and
  `.planning/debug` (12). `.planning/spikes` has none.
- **Upstream records, `docs/upstream/` (68 hits):** dated log entries of what was done under ADR-0013 at the time. A link
  out of a record is a reason citation (ADR-0029 rule 4), as the 261216-ano SUMMARY records.
- **Files that hold no ADR-0013 citation at HEAD, though a sibling item owns them:** `.claude/skills/reconcile-knowledge`
  (261216-neg), `config/vale/README.md` (261216-nej), `.planning/PROJECT.md` and `docs/event-model/create-course.md`
  (261216-nek).

## Citations checked and left

These cite what ADR-0013 still owns, or are no citation of a rule:

- `.github/SECURITY.md:84`: records and the markers at the workaround.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:32`: the section
  Prior reports, past `open`.
- `docs/adr/0013-upstream-records-and-workaround-markers.md:7`: its own title.
- `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:40`: an upstream record is needed.
- `docs/adr/0026-one-narrow-decision-model-per-slice.md:86` and `:174`: the workaround markers.
- `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:19`: the events of 2026-12-14, and `:116`: an
  example of a plain-text citation.
- `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md:6, 15, 38, 90`: its origin and the record format.
- `scripts/lint.sh:620`: an example of a plain-text citation.
- `.planning/codebase/ARCHITECTURE.md:88`, `CONCERNS.md:11`, `CONVENTIONS.md:344` and `STRUCTURE.md:35`, and
  `.claude/CLAUDE.md:299` (generated from `ARCHITECTURE.md:88`): markers and records.
- Hits on "dependency-update advisory" and "Publication (UPS-03)" in ADR-0013 (the two pointer sections and the update
  note), ADR-0030, ADR-0031, the two templates, `scripts/upstream/changed-dependencies.sh:3` (cites UPS-04 and D-32, no
  ADR) and `.planning/ROADMAP.md:166` (cites UPS-03, no ADR): owners, siblings or no ADR citation.

## ADR-0029 review

Question 3, does the changed citation point to the owner of the rule the file uses, answered for each file:

1. `.github/SECURITY.md`: yes. ADR-0013 owns the records and markers, ADR-0030 owns the publication after approval; each
   clause links its own owner.
2. `renovate.json5`: yes. ADR-0030 owns the CodeRabbit CLI and its pin.
3. `mise.upstream.toml`: yes. The pin and the opt-in environment belong to ADR-0030, the whole of which is about
   publication, so the locator "Publication" went away.
4. ADR-0004: yes. The Codex approval of 2026-12-10 is recorded in ADR-0030.
5. ADR-0027: yes. ADR-0031 owns the advisory.
6. ADR-0029: yes, once 261216-ned lands. ADR-0044 will own "Clarity confirmed by the author alone". Until then the
   citation points at an ADR that does not exist in a sibling worktree (see the notes).
7. ADR-0043: yes. The skill holds working details of the process that ADR-0030 owns.
8. to 11. The four todos: yes. Each plans a publication and follows the steps that ADR-0030 owns.

Questions 1 and 2, as findings only:

- `.github/SECURITY.md`: the sentence "published upstream after the author's approval" restates in short the approval
  gate that ADR-0030 owns. It is a one-clause summary with a link, which ADR-0029 allows, so there is no finding.
- ADR-0004:449-451 repeats why GSD's consent check does not cover the Codex lane and then points at the ADRs that record
  the approval. The repetition is ADR-0004's own reason for its decision, so there is no finding.
- ADR-0029:36 now cites ADR-0044 without a link. That is the batch rule, not a defect. Proposal: when 261216-ned has
  landed, make it a link in a later citation round if the author wants links for ADR-0044 everywhere.

## Decisions Made

- ADR-0044 stays plain text in ADR-0029, as the batch rule says, so the file needs no ADR-0044 to exist for `checkAdrs`
  to pass in this worktree.
- The new SECURITY.md citation sits on its own line, because the absolute GitHub link is one unbreakable token of 133
  columns, as the ADR-0013 link above it already is.

## Deviations from Plan

None - plan executed exactly as written.

The commit trailer names Claude Sonnet 5.5, the model that ran the executor, where the dispatch note names Opus 5.5.
The harness attribution rule for this session takes precedence.

## Issues Encountered

- The gate commands of the plan, copied into a helper script that ran under zsh, stopped at the scope check, because zsh
  does not split an unquoted variable of file names. The plan's own commands list the files literally. The helper
  passed in bash, the shell of the committed gate, and no file or edit was affected.

## Notes for the orchestrator

- `.github/SECURITY.md` and `renovate.json5` are governed paths and changed in one citation each, so the merge hook asks
  the author once and the pull request needs the `governance-approved` label. `mise.upstream.toml` is not governed.
- ADR-0029 now cites ADR-0044, which only 261216-ned creates. That line must not land without ned. If ned does not
  merge, change the citation to ADR-0030 before the merge.
- The item has no todo, so it closes none and deletes no file. STATE.md is unchanged.
- The lines of STATE.md that cite ADR-0013 shifted by one against the plan (see "Citations left for another owner").

## User Setup Required

None - no external service configuration required.

## Verification

All commands ran from the repository root of the worktree. No Kotlin or Gradle file changed, so no Qodana run is due.

- Planned-text guard over the three files of Task 1, the width check, in bash: pass, on the working tree equal to
  `650b9147`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL, on the content of `650b9147`.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles renovate`: 7 steps, 7 passed, 0
  skipped, on the content of `650b9147`.
- Planned-text guard over the eight files of Task 2 and the width check: pass, on the content of `112ccd79`.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL, `build/reports/governance/adrs.txt` empty, on `112ccd79` (run again at the end with the same result).
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 steps, 5 passed, on `112ccd79`.
- Task 3 gate in bash (guards of all eleven files, width check, inventory of the files that still cite ADR-0013 with
  their counts, scope check, at least two commits): pass, on `112ccd79`.
- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial, on `112ccd79`.
- Pre-commit hooks (format, gitleaks, reuse, typos, vale, editorconfig) passed on both commits.

## Self-Check: PASSED

- All eleven edited files exist and are committed: `git status --short` is empty before this SUMMARY.
- Commits `650b9147` and `112ccd79` are ancestors of HEAD.
- The six headings of the plan (Citations repointed, Citations left for another owner, Citations checked and left,
  ADR-0029 review, Notes for the orchestrator, Verification) occur once each.
