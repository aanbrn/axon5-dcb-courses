---
created: 2026-12-20T12:00:00.000Z
title: Split ADR-0004 into agent wiring, gates and review tooling
area: docs
severity: minor
files:
  - docs/adr/0004-gsd-configuration.md:7
  - docs/adr/0004-gsd-configuration.md:244-245
  - docs/adr/0004-gsd-configuration.md:412-413
  - docs/adr/0004-gsd-configuration.md:423
  - docs/adr/0004-gsd-configuration.md:550
  - docs/adr/0004-gsd-configuration.md:556
  - docs/adr/0004-gsd-configuration.md:565
  - .planning/config.json:55
completed: 2026-12-29
status: completed
---

## Problem

ADR-0004 is titled after a file, "# ADR-0004: GSD configuration as a decision" (`:7`), and holds seven decisions with
separate revisit criteria (question 1 and 4 of ADR-0029). It restates configuration values instead of naming their keys,
for example the `workflow.test_command` string at `:244-245`, the same as `.planning/config.json:55`, and the values at
`:423` (question 2). It also holds steps of the GSD update review, "(check this during the GSD update review of the
`update-dependencies` skill)" at `:412-413` and in the same form near `:550`, `:556` and `:565`, which are procedure
that the skill owns. ADR-0029 audit T-15.

## Solution

The author decided on 2026-12-20 to split by reason to change: one record for the agent wiring, one for the gates, one
for the review tooling (supersede ADR-0004 or keep it as the wiring record, as ADR-0001 allows for a split, and update
every citation of ADR-0004 to the record that owns the cited part). Name configuration values by their key. Move the
update-review check steps into `update-dependencies`.

Depends on "Make .planning/config.json the one owner of the Codex model settings". Verification: `./gradlew checkAdrs
checkGsdConfigPolicy`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); `git grep -n 'ADR-0004'` shows each
citation pointing at the record that now owns it. Size L.

## Outcome

Closed in quick task 261229-o5l on 2026-12-29.

- ADR-0004 stays as the record of the agent wiring, with the title "One pinned configuration file wires the GSD agents".
  It keeps the pin of the whole file, which makes every change of the wiring a reviewed one.
- The execute-phase gates are ADR-0054, and Codex as the default cross-AI reviewer is ADR-0055.
- The records repeat neither the two gate commands, which `.planning/config.json` holds, nor the commits of the agent
  skills, which their pin files hold. A value that the author decided or approved, such as the limit of the test gate,
  stays next to its reason.
- The steps of the GSD update review stand only in the section "The GSD pin" of `update-dependencies`. Its search lists
  every revisit trigger that names GSD, also those of records that ADR-0004 never held.
- No decision changed. A comparison with the old text found every sentence in the three records, except the 28 that the
  summary of the quick task lists with their new wording.
