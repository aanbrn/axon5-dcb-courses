---
phase: quick-261223-cbg
plan: 01
subsystem: ci
tags: [renovate, automerge, jsonata]

requires: []
provides:
  - The package list of the formatting and analysis tools written once, in their Renovate group rule
  - A patch automerge rule that selects that group by its name with matchJsonata
affects: [261223-cbf]

actuals:
  tokens: 1053
  tasks: 2
  commits: 2

commits: 2
plan_head_before: c5f515c5809ee8283798d44e581a464e878f88eb
plan_head_after: a6580d49b6643cef6e0f656ec9b91d6992d0135c

tech-stack:
  added: []
  patterns:
    - A Renovate rule selects a group set earlier in the list with matchJsonata on groupName

key-files:
  created:
    - .planning/todos/completed/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md
  modified:
    - renovate.json5

key-decisions: []

requirements-completed: [CICD-04]

coverage:
  - id: D1
    description: "The package list stands only in the group rule, and the same updates automerge as before"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "automerge-equivalence.mjs: cases=85 diffs=0 automerge-true old=13 new=13; mutant diffs=9 new=4"
        status: pass
    human_judgment: false
  - id: D2
    description: "A local lookup dry run proposes the same upgrades with the same branch, automerge value and group"
    requirement: CICD-04
    verification:
      - kind: integration
        ref: "renovate --platform=local --dry-run=lookup on two fixtures, sorted upgrade lists equal"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed through the GSD todo verb with an Outcome"
    verification:
      - kind: other
        ref: "Task 2 verify block gates on the todo move and the Outcome"
        status: pass
    human_judgment: false

duration: 11min
completed: 2026-12-23
status: complete
---

# Quick 261223-cbg: Write the formatting-tools package list once Summary

**The patch automerge rule of the formatting and analysis tools now matches their Renovate group by `groupName`, so the
eight package patterns stand only in the group rule and the automerged set is unchanged.**

## Performance

- **Duration:** about 11 min
- **Started:** 2026-12-23T03:03:40Z
- **Completed:** 2026-12-23T03:14Z
- **Tasks:** 2
- **Files modified:** `renovate.json5` and the move of one todo

## Accomplishments

- `renovate.json5`: the automerge rule uses `matchJsonata: ["groupName = 'formatting and analysis'"]` in place of its
  copy of the eight patterns, and keeps `matchUpdateTypes: ["patch"]` and `automerge: true`.
- Both rules carry a comment that names the link between them. The file equals the target text of the plan
  (cksum `560520071 27617`, blob `cdf4ce447bb742b198a14ad2c9fe6d1d954ba4d7`).
- The todo is in `.planning/todos/completed/` with an Outcome. `.planning/STATE.md` is not edited.

## Task Commits

1. **Task 1: match the automerge rule on the group** - `bbabc7df` (chore)
2. **Task 2: close the todo** - `a6580d49` (docs)

## Evidence

### Rule engine of Renovate 45.38.0

- HEAD file against itself, before the edit: `cases=85 diffs=0 automerge-true old=13 new=13`.
- HEAD file against the changed file: `cases=85 diffs=0 automerge-true old=13 new=13`.
- HEAD file against the mutant that names another group (exit 1): `cases=85 diffs=9 automerge-true old=13 new=4`.

The 13 automerged cases, the same on both sides:

| Manager | Dependency | Update type | Group |
|---------|------------|-------------|-------|
| gradle | `com.diffplug.spotless:spotless-plugin-gradle` | patch | formatting and analysis |
| gradle | `com.diffplug.spotless` | patch | formatting and analysis |
| regex | `com.facebook:ktfmt` | patch | formatting and analysis |
| regex | `prettier` | patch | formatting and analysis |
| gradle | `dev.detekt:detekt-gradle-plugin` | patch | formatting and analysis |
| gradle | `dev.detekt:detekt-core` | patch | formatting and analysis |
| gradle | `dev.detekt` | patch | formatting and analysis |
| gradle | `org.jetbrains.dokka:dokka-gradle-plugin` | patch | formatting and analysis |
| gradle | `org.jetbrains.dokka` | patch | formatting and analysis |
| mise | `shellcheck` | patch | dev tools |
| mise | `prettier` | patch | dev tools |
| github-actions | `actions/checkout` | digest | github-actions |
| github-actions | `actions/checkout` | pinDigest | github-actions |

### Lookup dry runs

Both runs exited 0, used the scratch cache directory, logged no line of level 50 or above, and gave these sorted upgrade
lines, identical between the HEAD file and the changed file:

```
renovate/formatting-and-analysis | gradle com.diffplug.spotless:spotless-plugin-gradle minor automerge=false group=formatting and analysis
renovate/formatting-and-analysis | gradle org.jetbrains.dokka patch automerge=true group=formatting and analysis
renovate/formatting-and-analysis | gradle org.jetbrains.dokka:dokka-gradle-plugin patch automerge=true group=formatting and analysis
renovate/formatting-and-analysis | regex prettier patch automerge=true group=formatting and analysis
renovate/kotest | gradle io.kotest:kotest-assertions-core patch automerge=false group=kotest
```

The pins are those of the plan (spotless 8.11.0, ktfmt 0.64, prettier 3.10.0, dokka 2.3.0, kotest 6.2.6); none had to
be lowered. The lookups proposed no ktfmt upgrade and the fixture holds no detekt, so for these two tools the proof is
the rule engine matrix alone. No token reached either run.

## Verification

| Command | Result | Content |
|---------|--------|---------|
| `mise x -- scripts/lint.sh renovate` | passed | the file committed as `bbabc7df` |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain` | BUILD SUCCESSFUL | the file committed as `bbabc7df` |
| `mise x -- scripts/lint.sh` | 18 steps, 18 passed, 0 failed, 0 skipped | `a6580d49` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | `a6580d49` |
| `mise x -- renovate-config-validator --no-global --strict renovate.json5` | validated as repo config, exit 0 | `a6580d49` |

No Kotlin or Gradle file changed, so Qodana and the architecture suites did not run.

## ADR-0029 review

The four questions of the Confirmation section, for the two edited rules:

| Question | Group rule | Automerge rule |
|----------|------------|----------------|
| 1. One purpose, one reason to change | yes: which tools form the set | yes: patch updates of the group merge themselves |
| 2. Every rule written only here | yes: the list now stands only here | yes: it refers to the group by name and copies no pattern |
| 3. Links point to owners only | yes: no link leaves the rule's file | yes |
| 4. The name states the purpose | yes | yes |

The group rule's comment names the automerge rule, which uses the group. It is a warning inside one file, not a link
between artifacts.

For `renovate.json5` as a whole, two "no" answers exist that this change does not cause, so they are not fixed here:

| Question | Evidence | Pending todo |
|----------|----------|--------------|
| 2 | the seven-day cooldown value and reason are also written outside ADR-0046 | `2026-12-20-make-adr-0046-the-one-owner-of-the-seven-day-cooldown.md` |
| 2 and 3 | the rebase rule is written in three places and its comment points back to `docs/tooling.md` | `2026-12-20-make-an-adr-0046-amendment-the-owner-of-the-renovate-rebase.md` |

The never-exempt reasons of the GSD and Axon Framework plugin rules belong to sibling 261223-cbf and were not reviewed
here.

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None - plan executed as written. One check was added: the validator run with `--no-global` in the Verification table.

## Issues Encountered

- Out of scope, pre-existing: the `renovate` step of `scripts/lint.sh` runs `renovate-config-validator --strict
  renovate.json5` without `--no-global`, so Renovate validates the repository file as a global self-hosted
  configuration (its log says `Validating renovate.json5 as global config`; the validator's help text describes the
  flag). The changed file also passes as a repository configuration. No pending todo naming `renovate.json5` covers
  this.
- The validator warns `RE2 not usable` and exits 0, as the plan and the verify-before-commit skill expect.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- `renovate.json5` is a governed path, so the pull request of the batch needs the `governance-approved` label.
- Sibling 261223-cbf edits comment lines of `renovate.json5`; the checksums above describe the file before that edit.

## Self-Check: PASSED

- `renovate.json5` and the completed todo exist; the pending todo is gone.
- `bbabc7df` and `a6580d49` are ancestors of HEAD.
