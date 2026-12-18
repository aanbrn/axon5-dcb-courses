---
phase: quick-261218-ts4
plan: 01
subsystem: docs
tags: [adr-0029, adr-0013, adr-0031, upstream-records, template]

requires:
  - phase: quick-261217-kf0
    provides: the review that found the last copy in the upstream-record template
provides:
  - The Product key paragraph of the upstream-record template as a citation of the Records rule of ADR-0013
affects: [docs/templates/upstream-record.md]

actuals:
  tokens: 1500
  tasks: 2
  commits: 2
plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: 54a803d5

tech-stack:
  added: []
  patterns: [a copy of a rule becomes a plain-text citation of its owner ADR, so the link-cycles check sees no new edge]

key-files:
  created: []
  modified:
    - docs/templates/upstream-record.md
    - .planning/todos/completed/2026-12-18-cite-adr-0013-for-the-product-key-in-the-upstream-record-tem.md

key-decisions:
  - "ADR-0013 stays the one owner of the keys that `product` may name; the template cites its Records rule"
  - "The template keeps the instruction to say so in the Symptom section when a product has no key, with ADR-0031 as the reason"

requirements-completed: [UPS-01, UPS-04, DOC-03]

duration: 12min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts4 Plan 01: Cite ADR-0013 for the product key Summary

**The Product key paragraph of the upstream-record template cites the Records rule of ADR-0013 instead of listing the accepted keys, and the todo is closed with an Outcome note**

## Performance

- **Duration:** about 12 min
- **Tasks:** 2
- **Files modified:** 2 (the template; the todo, moved)

## Accomplishments

- The template lists no product key itself, so the Records bullet of ADR-0013 is the one owner (ADR-0029 rule 2).
- The author of a record still reads what to do for a product without a key, such as colima: say so in the Symptom
  section, with the dependency-update advisory (ADR-0031) as the reason.
- The todo is in `.planning/todos/completed/` with its original text and an Outcome note.

## Task Commits

1. **Task 1: the Product key paragraph cites the Records rule of ADR-0013** - `7bb62b71` (docs)
2. **Task 2: close the todo** - `54a803d5` (docs)

**Plan metadata:** none; this SUMMARY stays uncommitted for the orchestrator.

## Files Created/Modified

- `docs/templates/upstream-record.md` - the Product key paragraph, from four lines to two
- `.planning/todos/completed/2026-12-18-cite-adr-0013-for-the-product-key-in-the-upstream-record-tem.md` - the todo with its
  Outcome note, moved from `.planning/todos/pending/`

## Copy replaced

File and lines: `docs/templates/upstream-record.md:20-23` on f6adeb97, now lines 20-21.

- Base text, in a few words: the key the advisory matches, spelled out as a version alias of
  `gradle/libs.versions.toml`, a tool key of `mise.toml`, `mise`, `gradle`, `java`, `node` or `action:<owner>/<repo>`,
  then the colima case.
- New text, two lines: "Product key: name in `product` a key that the Records rule of ADR-0013 lists. When the product
  has no such key, such as colima, the dependency-update advisory (ADR-0031) never matches the record; that is fine, say
  so in the Symptom section." The target text of the plan was used word for word, and Vale needed no change.
- Owner: the Records bullet of `docs/adr/0013-upstream-records-and-workaround-markers.md` (lines 42-44), which lists
  every key the base paragraph listed. Task 1 step 1 found no rule and no key that only the template stated, so
  nothing moved into the ADR and ADR-0013 is unchanged.

## Remaining places of the product-key rule

Search on the final tree: `git grep -n -I -i -E '<owner>/<repo>|product key|product-key|version alias|tool key of|no pinned key|without a pinned key'`,
hits outside the planning history read in context.

- The owner: `docs/adr/0013-upstream-records-and-workaround-markers.md:42-44` (Records bullet) and its update note at
  line 109.
- The copy this item replaced: `docs/templates/upstream-record.md:20-21`.
- The placeholder kept by D-03: `docs/templates/upstream-record.md:3`.
- Other copies in ordinary artifacts: none new. `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md`
  lines 38-45 name the pinned versions that the advisory compares (keys of the catalog and of `[tools]`, `mise`, Gradle,
  `.java-version`, `.nvmrc`, the `uses:` lines). That is the owner's own decision about what the advisory reads, so it
  stays, and ADR-0013 line 44 cites ADR-0031 for it. Lines 59 and 92 of ADR-0031 give the consequence for a product
  without a pinned key (colima, GSD): it is the owner's consequence and revisit trigger, so it stays too.
- Records that keep their text (ADR-0029 rule 4): `docs/upstream/0011-colima-aaaa-dns.md:23`,
  `0015-conflict-read-before-visibility.md:42`, `0022-gsd-claude-md-link-mode-relative-imports.md:33`,
  `0023-gsd-claude-md-embed-mode-drops-content.md:34`, `0024-gsd-skill-description-folded-scalar.md:33`,
  `0025-gsd-claude-md-auto-false-manual-edit.md:37`, `0027-gsd-map-codebase-claude-md-not-refreshed.md:68` and
  `0034-gsd-claude-md-section-fingerprint.md:53`. Each says in its own Symptom or Workaround text that its product has
  no pinned key, which is the instruction of the template.
- Code comments on their own block: `scripts/upstream/changed-dependencies.sh:258` (`action_changed` says what the
  function prints) and `:145` (the shape of a `uses:` reference).
- Mentions without rule text: `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt:39`
  (a catalog alias in another sense) and `.planning/STATE.md:172` (the todo line, see the notes below).

## ADR-0029 review

Purpose of the template in one sentence: it is the form from which a record in `docs/upstream/` is copied, with a
placeholder and a short instruction for each field and section.

1. Can the purpose be stated in one sentence, with one reason to change? Yes: the shape of a record.
2. Is every rule it states written only here, copied from no owner and copied by no other artifact? No, two findings.
   - Finding 1: the Front matter paragraph (lines 16-18) says that all eight keys are required and that `id` must be
     UP-NNNN with the file's number. The Records bullet of ADR-0013 states the eight keys and the heading form as well.
     Proposal: the paragraph keeps the accepted syntax that the form's author needs and cites the Records rule of
     ADR-0013 for the keys. Owning todo: none; a new todo is needed.
   - Finding 2: the placeholder on line 3 lists the same keys in the shorter form
     `<catalog version key, mise tool key, mise, gradle, java, node or action:<owner>/<repo>>`. It shows the shape of
     the field and states no rule, but it names the keys and can drift the way the paragraph did (it was edited by hand
     when the key `mise` was added). D-03 keeps it, so this is not an edit. Proposal for the author: name the rule in the
     placeholder, for example `<a key of the Records rule of ADR-0013>`, if the drift risk outweighs the hint. Owning
     todo: none; the author decides.
   - The paragraph that Task 1 wrote cites its owner and restates no key. It states the consequence for a product
     without a key (the advisory never matches) in half a clause as the reason for the instruction, and cites
     ADR-0031, which owns that consequence (rule 4, a reason citation). The text was therefore not changed by the review.
3. Does every link point to the owner of something the artifact uses, with none pointing back to a user or only
   mentioning another artifact? Yes. The template cites ADR-0013, ADR-0030 and ADR-0031 as plain-text IDs, links to no
   artifact, and `link-cycles` reports no cycle.

No verdict on whether the text is clear: the author alone confirms that (ADR-0044).

## Decisions Made

None beyond the plan. The review text above changed nothing in the paragraph.

## Deviations from Plan

None - plan executed exactly as written.

The plan asked to load the skills `axoniq-app-development:axoniq-app-dev` and `gradle-skills:gradle-best-practices`
through the Skill tool. The plan itself states that this item changes Markdown only and that these skills do not apply,
so they were not loaded.

## Issues Encountered

None.

## Notes for the orchestrator

- `.planning/STATE.md` line 172 on f6adeb97 (`Cite ADR-0013 for the product key in the upstream-record template`) is
  the todo line to close: it points at the pending path
  `.planning/todos/pending/2026-12-18-cite-adr-0013-for-the-product-key-in-the-upstream-record-tem.md`, which no longer
  exists. Add the quick-task row for 261218-ts4 (commits `7bb62b71` and `54a803d5`, base `d6284c29`).
- Finding 1 (Front matter paragraph repeats the eight keys of ADR-0013): propose a new todo "Cite ADR-0013 for the front
  matter keys in the upstream-record template". `docs/templates/adr.md:14` holds the same front-matter syntax sentence,
  so the owner of the accepted syntax (the `checkUpstreamRecords` parser and its shared ADR parser) is a question for
  that todo.
- Finding 2 (the line 3 placeholder names the keys): needs the author's decision; D-03 kept it.
- The two commits were made with plain git (`git mv`, then a plain commit). Git reports the todo move as an add plus a
  delete, even with `-M`, because the Outcome note is longer than half of the file; the history of the pending path is
  still reachable by its path.
- No Kotlin or Gradle file changed, so Qodana and the architecture suites did not run.

## Verification

All commands ran from the worktree root through `mise x --`. Task 1 verify lines ran on the content of `7bb62b71`
(the paragraph and the rest of the template did not change afterwards), and the Task 2 lines and the gates on `54a803d5`.

- Task 1 guard lines, on `7bb62b71`: no accepted key in the paragraph `0`; `Records rule of ADR-0013` `1`;
  `dependency-update advisory (ADR-0031)` `1`; `say so in the Symptom section` `1`; diff of the template against
  f6adeb97 outside the paragraph `0`; lines over 120 columns `0`; ADR-0013 unchanged against f6adeb97 exit `0`.
- `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain` on `7bb62b71`: `BUILD SUCCESSFUL`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles` on `7bb62b71`: 5 steps, 5 passed
  (Vale 0 errors, 0 warnings, 0 suggestions; `link-cycles`: 112 dependencies from 202 links between 79 artifacts, no
  cycle).
- Task 2 guard lines, on `54a803d5`: pending file gone and completed file present exit `0`; original text of the todo
  kept byte for byte `0`; Outcome names 261218-ts4, ADR-0013 and ADR-0031, missing `0`; scope gate (files under
  261218-ts4 subjects outside the plan) `0`.
- `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain` on `54a803d5`: `BUILD SUCCESSFUL`.
- `mise x -- scripts/lint.sh` on `54a803d5`: exit 0, `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (shell-tests 70 passed, 0 failed).

## Self-Check: PASSED
