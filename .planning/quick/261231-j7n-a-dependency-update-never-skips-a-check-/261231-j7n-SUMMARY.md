---
phase: quick-261231-j7n
plan: 01
subsystem: infra
tags: [renovate, detekt, mcp, adr, skills]

requires:
  - phase: quick-261231-iig
    provides: "The entry of ADR-0035 on the check of detekt 2.0.0-alpha.8, and the texts that the blocks of the plan patch"
provides:
  - "detekt and the two MCP servers never merge themselves, each in a Renovate group of their own"
  - "ADR-0050 states that an update with a check by hand waits for a person"
  - "The update-dependencies skill tests the revisit triggers of the ADRs on every update merged by hand, and has a kind detekt"
  - "ADR-0018 holds the trigger of the Sentry finding, and the ADR template reminds the writer of a trigger"
affects: [renovate, update-dependencies, adr]

actuals:
  tokens: 5370
  tasks: 2
  commits: 2
plan_head_before: ea3703f200e0b927bd71680eee3cec342d00f0d6
plan_head_after: d660e2d1e519afadb5490b0f6d63f5641e42db2e

tech-stack:
  added: []
  patterns:
    - "An update with a check by hand that an ADR asks for has a Renovate rule with automerge false behind every automerge rule"

key-files:
  created: []
  modified:
    - renovate.json5
    - docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
    - .claude/skills/update-dependencies/SKILL.md
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/templates/adr.md

key-decisions:
  - "The texts of the plan were applied as they stand"

patterns-established:
  - "A revisit trigger that asks for a check on a new version of a dependency uses the word revisit and the name of the dependency"

requirements-completed: [CICD-04]

coverage:
  - id: D1
    description: "Updates of detekt and of the two MCP servers wait for a person, on branches of their own, and every other case settles as before"
    requirement: "CICD-04"
    verification:
      - kind: other
        ref: "mise x -- node build/j7n/proof.mjs 75d0e528"
        status: pass
    human_judgment: false
  - id: D2
    description: "The hosted Renovate applies the new rules after the merge"
    requirement: "CICD-04"
    verification: []
    human_judgment: true
    rationale: "The hosted app reads the rules from main; no local run shows its branches or its automerge"
  - id: D3
    description: "The one search command of the skill finds all 29 triggers"
    requirement: "CICD-04"
    verification:
      - kind: other
        ref: "bash build/j7n/triggers.sh"
        status: pass
    human_judgment: false
  - id: D4
    description: "Steps 1 to 3 of the kind detekt run as they are written"
    requirement: "CICD-04"
    verification:
      - kind: manual_procedural
        ref: "trial with 2.0.0-alpha.7 and 2.0.0-alpha.8, see Trial of the kind detekt"
        status: pass
    human_judgment: false
  - id: D5
    description: "The wording of ADR-0050, the skill, ADR-0018 and the ADR template, with the three additions of the agent"
    verification: []
    human_judgment: true
    rationale: "Whether the texts read right and whether the three proposals are wanted is for the author to judge in the diff"

duration: 18min
completed: 2026-12-31
status: complete
---

# Quick task 261231-j7n: A dependency update never skips a check that an ADR asks for

**detekt and the two MCP servers no longer merge themselves, and the update-dependencies skill tests the revisit triggers of the ADRs on every update that a person merges, with a new kind for detekt.**

## Performance

- **Duration:** 18 min
- **Started:** 2026-12-31T10:11:10Z
- **Completed:** 2026-12-31T10:29:08Z
- **Tasks:** 2
- **Files modified:** 5

## Accomplishments

- A detekt update gets the branch `renovate/detekt` (`renovate/major-detekt` for a major one), never merges itself and
  carries a note that sends the reader to Claude Code and the skill.
- The two MCP servers share the branch `renovate/mcp-servers` (`renovate/major-mcp-servers`), so their update cannot join
  a pull request of other mise tools that is already set to merge.
- ADR-0050 states the rule, its reason, its cost and that no script can check it.
- The skill has one trigger search for every update merged by hand, the vendored copies included, and a kind detekt.
- ADR-0018 has the trigger of the Sentry finding, and the ADR template reminds the writer of a trigger.

## Task Commits

1. **Task 1: An update with a check by hand waits for a person** - `1861db11` (ci)
2. **Task 2: The skill carries out the checks, and the writer of a trigger is reminded** - `d660e2d1` (docs)

## Added while planning

These three are proposals of the agent, not decisions of the author. The author sees them in the diff.

- **The MCP servers get a group of their own.** One property, `groupName: "mcp servers"`, in their package rule.
- **ADR-0018 gets a trigger for the Sentry finding.** Before, only the summary of quick task 261126-pf1 asked for it.
- **The sentence on the Google style of Vale in the skill changed.** It now names the Vale updates that a person merges.

## Verification

The commands of Task 1, on `1861db11` (the first four also before that commit, on the same content):

| Command | Result |
| --- | --- |
| `mise x -- node build/j7n/proof.mjs 75d0e528` | `ok`, exit 0 |
| `git apply -R --check build/j7n/renovate.patch` | exit 0 |
| `git apply -R --check build/j7n/decision.patch` | exit 0 |
| `mise x -- scripts/lint.sh renovate typos vale link-cycles link-anchors` | 5 passed, 0 failed; 10 pull request notes |
| `mise x -- ./gradlew checkAdrs spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` |

The commands of Task 2 and the repeat of the others, on `d660e2d1`:

| Command | Result |
| --- | --- |
| `bash build/j7n/triggers.sh` | exit 0, 29 found, 0 missing |
| `git apply -R --check build/j7n/procedure.patch` | exit 0 |
| `test ! -e build-logic/src/main/kotlin/probe` | exit 0 |
| `mise x -- ./gradlew checkAdrs spotlessCheck architectureTest --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`; `checkAdrs` and the three `architectureTest` tasks came from the build cache |
| `mise x -- ./gradlew checkAdrs --rerun architectureTest --rerun --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`; all four executed |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed, 0 skipped |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 passed, 0 failed (542 s), no `not ok` line |
| `mise x -- node build/j7n/proof.mjs 75d0e528` | `ok`, exit 0 |
| `git apply -R --check` of `renovate.patch` and `decision.patch` | exit 0 |

Red states before each change: the proof reported no changed case and then failed on an assertion that names
`dev.detekt:detekt-gradle-plugin major`; `triggers.sh` stopped with `expected one search command`.

The only warnings of the lint are Vale warnings on lines that this task did not write, and the renovate validator printed
`RE2 not usable, falling back to RegExp`, as it does on this machine. No Qodana run, because no analysed file changed.

## Proof with the pinned Renovate 45.44.5

```
security: 576 cases are security pull requests
routine: 972 cases
security: 972 cases
```

Changed cases: in the routine run the 27 update cases of the three `dev.detekt` dependencies and the 18 of the two MCP
servers; in the security run the same 27 and the `pin` and `pinDigest` cases of the two servers. The assertion that no
other case changed passed.

Before:

| Case                                    | branchName                               | automerge | rebaseWhen |
| --------------------------------------- | ---------------------------------------- | --------- | ---------- |
| `dev.detekt:detekt-gradle-plugin` major | `renovate/major-formatting-and-analysis` | false     | conflicted |
| `dev.detekt:detekt-gradle-plugin` patch | `renovate/formatting-and-analysis`       | true      | auto       |
| `dev.detekt:detekt-core` major          | `renovate/major-formatting-and-analysis` | false     | conflicted |
| `dev.detekt:detekt-core` patch          | `renovate/formatting-and-analysis`       | true      | auto       |
| `dev.detekt` major                      | `renovate/major-formatting-and-analysis` | false     | conflicted |
| `dev.detekt` patch                      | `renovate/formatting-and-analysis`       | true      | auto       |
| `npm:@upstash/context7-mcp` major       | `renovate/npm-upstash-context7-mcp-2.x`  | false     | conflicted |
| `npm:@upstash/context7-mcp` patch       | `renovate/dev-tools`                     | false     | conflicted |
| `npm:@playwright/mcp` major             | `renovate/npm-playwright-mcp-2.x`        | false     | conflicted |
| `npm:@playwright/mcp` patch             | `renovate/dev-tools`                     | false     | conflicted |
| `prettier` patch                        | `renovate/formatting-and-analysis`       | true      | auto       |
| `lefthook` patch                        | `renovate/dev-tools`                     | true      | auto       |

After:

| Case                                    | branchName                         | automerge | rebaseWhen |
| --------------------------------------- | ---------------------------------- | --------- | ---------- |
| `dev.detekt:detekt-gradle-plugin` major | `renovate/major-detekt`            | false     | conflicted |
| `dev.detekt:detekt-gradle-plugin` patch | `renovate/detekt`                  | false     | conflicted |
| `dev.detekt:detekt-core` major          | `renovate/major-detekt`            | false     | conflicted |
| `dev.detekt:detekt-core` patch          | `renovate/detekt`                  | false     | conflicted |
| `dev.detekt` major                      | `renovate/major-detekt`            | false     | conflicted |
| `dev.detekt` patch                      | `renovate/detekt`                  | false     | conflicted |
| `npm:@upstash/context7-mcp` major       | `renovate/major-mcp-servers`       | false     | conflicted |
| `npm:@upstash/context7-mcp` patch       | `renovate/mcp-servers`             | false     | conflicted |
| `npm:@playwright/mcp` major             | `renovate/major-mcp-servers`       | false     | conflicted |
| `npm:@playwright/mcp` patch             | `renovate/mcp-servers`             | false     | conflicted |
| `prettier` patch                        | `renovate/formatting-and-analysis` | true      | auto       |
| `lefthook` patch                        | `renovate/dev-tools`               | true      | auto       |

`minimumReleaseAge` is 7 days in every row, before and after.

Two updates in one run, branch and automerge:

```
detekt with prettier, before:  { 'renovate/formatting-and-analysis': true }
detekt with prettier, after:   { 'renovate/detekt': false, 'renovate/formatting-and-analysis': true }
MCP with lefthook, before:     { 'renovate/dev-tools': false }
MCP with lefthook, after:      { 'renovate/dev-tools': true, 'renovate/mcp-servers': false }
```

## Trial of the kind detekt

Run on the working tree with the text of the skill, 2.0.0-alpha.7 as the pinned and 2.0.0-alpha.8 as the new version.
No command needed a change.

1. The diff of the default configurations adds one rule, `RedundantExplicitOperatorCall` (`active: false`), and nothing
   on suppressions.
2. The probe was written as the skill gives it and never staged.
3. `compileKotlin` passed. `detektMain` failed with 10 issues, among them `UnnecessaryNotNullOperator`,
   `UnnecessarySafeCall`, `UnsafeCast` and `UnusedUnaryOperator`. The other six are `UndocumentedPublicFunction` (4) and
   `MagicNumber` (2) on the probe, which the text of the step does not mention.

The probe directory and the two downloaded files are deleted.

## Decisions Made

None. The texts of the plan were applied as they stand.

## Deviations from Plan

No file differs from the blocks of the plan. Three things differ in how the checks ran:

- **Extract and lookup dry run, added.** `verify-before-commit` asks for it on a change of `renovate.json5`. It ran with
  `--platform=local --dry-run=lookup` in a scratch copy of `ea3703f2` with the new `renovate.json5`, without a token:
  63 files and 185 dependencies extracted, the pending Context7 MCP update proposed on `renovate/mcp-servers`, no detekt
  update pending. Without a GitHub token the run made no lookup for the dependencies that need one, and warned so.
- **Forced rerun, added,** because the first Gradle run took four tasks from the build cache.
- **The lint ran in two halves** and every Gradle call had `--no-watch-fs`, as the dispatch asked.

The commit ledger and the spawn sentinel of the executor protocol were not written, because the sandbox refuses a git
command with a redirect; the base `ea3703f2` was recorded from the output of `git rev-parse HEAD`. `STATE.md`,
`ROADMAP.md` and `REQUIREMENTS.md` are untouched, as the dispatch asked.

## Issues Encountered

None.

## User Setup Required

None.

## Next Phase Readiness

After the merge, the next detekt version comes on `renovate/detekt` and the next MCP update on `renovate/mcp-servers`,
both without auto-merge. The pull request needs the `governance-approved` label, because it changes `renovate.json5`.

## Self-Check: PASSED

The five changed files exist, and `1861db11` and `d660e2d1` are ancestors of HEAD.

---
*Quick task: 261231-j7n*
*Completed: 2026-12-31*

## Corrections after the verification

The verification found three sentences that promised more than is true, and two more that needed a word. The texts of
the plan therefore no longer match the files in these places: the diff of the detekt configurations shows changed
`excludes` too, step 3 of the kind says what a compile failure in another file means, and ADR-0050 says that a new
detekt version waits for a person and why digest updates of GitHub actions stay in the list. The general step gives as
its reason that no required check reads the triggers, and no longer cites ADR-0050 for it.
