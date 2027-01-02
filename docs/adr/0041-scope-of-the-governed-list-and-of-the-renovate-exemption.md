---
status: "accepted"
date: "2027-01-02"
decision-makers:
  [
    "repository author (decisions of 2026-11-24 in quick tasks 261124-eum, 261124-gju and 261124-hbh, recorded in ADR-0003, moved by quick task 261216-k90, 2026-12-16)",
  ]
---

# ADR-0041: Scope of the governed list and of the Renovate exemption

## Context and Problem Statement

A pull request that touches a governed path fails `governance-success` until the maintainer adds the
`governance-approved` label. That is the governance gate of [ADR-0003](0003-governance-gate-trust-boundary.md).
`governance/governed-paths.txt` lists the governed paths. `scripts/governance/check-governed-files.sh` applies the label
rule with one exemption: a `renovate[bot]` pull request whose governed diffs change only versions, as that script
defines them.

The list was first drawn around the governance checks themselves, their policy files and their wiring. Two things were
left open. The configuration of the other jobs that `ci-success` requires, the launchers those jobs run and the module
convention plugin that wires the build-job gates into every Kotlin module stayed outside, so an unlabelled edit to one of
them could relax a required gate while CI stays green. And the exemption covered every governed path, so Renovate could
bump the GSD pin without the label. The pin selects the release whose hooks and agents run in the maintainer's Claude
Code session, so that bump would pass the gate with no human review of the release.

The question is which paths the list covers beyond the governance checks, and which governed paths the Renovate
exemption leaves out.

## Decision Drivers

- An unlabelled edit never relaxes a required gate while CI stays green.
- A release that runs code in the maintainer's Claude Code session is adopted only after a human has reviewed it.
- Routine Renovate version bumps of governed paths need no label.

## Considered Options

- The list covers only the governance checks, their policy files and their wiring, versus also the configuration of
  every job that `ci-success` requires, under every file name and directory level its tool reads, and the launchers those
  jobs run (chosen).
- Every module convention plugin stays outside the list, versus the ones that wire a required gate governed for that
  wiring (chosen).
- The GSD pin takes the version-only exemption like every other governed path, versus never (chosen).

## Decision Outcome

Chosen option: "the list covers the required jobs' configuration and launchers and the module convention plugins that
wire a required gate, and the exemption never covers the pins that `never_exempt_reason` names", because then no
unlabelled edit relaxes a required gate while CI stays green, no release that runs in the maintainer's Claude Code
session is adopted unreviewed, and Renovate's other version bumps still pass without the label.

A path is governed when a change to it alone can rewrite the policy, stop a governance check from running, or make one
pass without evaluating. That covers the policy files, the tool pins and the dependency update policy among them, under
every file name their tool reads; the checks and their wiring; the root build configuration that applies and selects
them; the build that compiles them; the convention plugins of the root project and of the settings; and the launcher
that CI runs them with. Three rules add to it, one for each option:

- **The required jobs' configuration and launchers are governed.** The list covers the configuration of every job that
  `ci-success` requires, under every file name and directory level its tool reads, and the launchers those jobs run. An
  edit to one of them alone can add an exclusion, an override or an ignore entry, switch a rule off, or make the job pass
  without analysing, while CI stays green. `governance/governed-paths.txt` names the paths and records each exclusion
  with its reason, so this ADR names no tool and no path of that list.
- **A module convention plugin that wires a required gate is governed.** Four plugins wire such gates into every Kotlin
  module, so an unlabelled edit to one of them could switch a build-job gate off while CI stays green.
  `courses.kotlin-jvm` sets `allWarningsAsErrors` and Dokka's `failOnWarning` and applies the next two. `courses.detekt`
  applies detekt with the governed rule set and wires `checkStaleSuppressions`. `courses.licences` wires
  `checkDependencyLicences`. `courses.test-suites` wires the test suites and `checkTestFixtures`. A plugin that only
  adds a test suite, `courses.architecture-tests`, and every module's own build script stay outside, because under
  isolated projects they cannot reach the root project's governance tasks.
- **A pin that `never_exempt_reason` names never takes the exemption.** The function sits in
  `scripts/governance/check-governed-files.sh` and prints the reason of each pin it names, and a path it names needs the
  label whatever its diff, so its bump waits for a human merge. `governance/gsd-version` is one of them because the pin
  selects the GSD release whose hooks and agents run in the maintainer's Claude Code session, so the bump is adopted
  only after a human has reviewed the release. `.qodana/axon-plugin.properties` is the other, under the rule that
  [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-axon-framework-plugin) owns. Every other governed path
  takes the exemption on a diff that `check-governed-files.sh` counts as version-only. The move of a mise sidecar lock
  file under `.mise/locks/` to the directory of the new version counts too, when its lines are version-only as well.
  Every `npm:renovate` or `pipx:reuse` bump makes such a move. Before this rule each one needed the label by hand, which
  also stopped the automerge of the mise patch updates.

### Consequences

- Good, because an unlabelled edit to a required job's configuration or launcher, or to the gate wiring of every Kotlin
  module, fails `governance-success`.
- Good, because Renovate's version-only bumps of every governed path other than the two pins still need no label.
- Bad, because every governed path makes each later edit of it ask the author and need the label.
- Bad, because a module's own build script can still switch off that module's detekt task, licence task or compiler
  options. Such a line shows only in the diff the maintainer reads.
- Bad, because a bump of either pin waits for a human merge.

### Confirmation

`scripts/governance/test-check-governed-files.sh` pins these rules. The `shell-tests-and-isolation` step of
`scripts/lint.sh` runs it in the Lint job and locally. Its boundary cases pin governed and ungoverned paths: nested
configuration files and the module convention plugins that wire a gate are governed, `courses.architecture-tests` and a
module build script are not. Its Renovate cases pin the exemption: a version-only bump passes, a human author with a
version-only diff needs the label, and a bump of either pin is told that the pin is never exempt. The
`governance-success` job runs `check-governed-files.sh` on every pull request.

## More Information

- The author decided these rules on 2026-11-24: the pin never takes the exemption in quick task 261124-eum, the required
  jobs' configuration and launchers in quick task 261124-gju, and `courses.kotlin-library` in quick task 261124-hbh.
  ADR-0003 recorded them as Consequences until quick task 261216-k90 moved them here on 2026-12-16, so that each ADR has
  one reason to change (ADR-0029). This ADR supersedes that part of ADR-0003.
- Updated on 2026-12-20 (quick task 261220-b9r): no decision changed. The list of never-exempt pins, the array
  `NEVER_EXEMPT_PATHS`, became the function `never_exempt_reason` of `check-pr.sh`, so that the failure message prints
  the reason of the pin it names: the GSD hooks for `governance/gsd-version`, the Qodana gate for the Axon Framework
  plugin pin.
- Updated on 2026-12-23 (quick task 261222-x36): no decision changed. The step of `scripts/lint.sh` that runs the shell
  tests is named `shell-tests-and-isolation`, for both of its jobs.
- Updated on 2026-12-29 (quick task 261229-knc): the rule on module convention plugins names the plugins that took over
  the gates of `courses.kotlin-library`. By the author's decision of 2026-12-20 that plugin became `courses.kotlin-jvm`,
  detekt with its stale-suppression check moved into `courses.detekt`, and `checkTestFixtures` moved into
  `courses.test-suites`. That last plugin stood outside the list while it wired no such gate. It is governed now, so
  each later edit of it asks the author and needs the label.
- Updated on 2026-12-29 (quick task 261229-qay): no decision changed. The rule on what the governance checks themselves
  need, which opens the Decision Outcome, moved here from the header of `governance/governed-paths.txt`. The header now
  cites this ADR, so that the boundary has one owner (ADR-0029).
- Updated on 2027-01-01 (quick task 270101-ikk): no decision changed. The script that applies the label rule is named
  `check-governed-files.sh` after the rule it holds (ADR-0029, question 4), and its test `test-check-governed-files.sh`.
  Their names were `check-pr.sh` and `test-check-pr.sh`, and the older notes keep them.
- Updated on 2027-01-02 (quick task 270102-cdi): no decision changed. The author decided on 2026-11-22 that the
  exemption covers the move of a sidecar lock file. That stood only in a Key Decision row of `.planning/PROJECT.md`, and
  a comment of `governance/governed-paths.txt` still denied it. The header of that file also repeated the residual on
  module build scripts, which stands in the Consequences only now.
