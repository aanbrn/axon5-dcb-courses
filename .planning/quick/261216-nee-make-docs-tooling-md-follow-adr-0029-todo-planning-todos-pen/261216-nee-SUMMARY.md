---
phase: quick-261216-nee
plan: 01
subsystem: docs
tags: [docs, tooling, adr-0029, citations, governance]
requires: []
provides:
  - "docs/tooling.md cites the current owner of every decision, reason, approval and rule it used to restate, and keeps every command, inventory, check description and heading"
  - "The comments of scripts/lint.sh and the Lint job of ci.yml cite ADR-0036 for the two-step shape and the token placement"
  - "The todos Make docs/tooling.md follow ADR-0029 and Make ADR-0011 follow ADR-0029 are closed"
affects: [docs/tooling.md, scripts/lint.sh, .github/workflows/ci.yml]
actuals:
  tokens: 60000
  tasks: 3
  commits: 4
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: 8c1d359caa5e6060e327662aa2c7996b537b0a07
tech-stack:
  added: []
  patterns: ["a citation names the one record that owns the rule (ADR-0029 rule 2)"]
key-files:
  created: []
  modified:
    - docs/tooling.md
    - scripts/lint.sh
    - .github/workflows/ci.yml
    - .planning/todos/completed/2026-12-14-make-docs-tooling-md-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md
key-decisions:
  - "The doctor rule that one run reports every check stays on the page as a description of a run and cites ADR-0034; the omission in ADR-0034 is finding F-1"
  - "No section of the page moves and no heading changes (D-A8)"
duration: about 90 min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-nee Plan 01: Make docs/tooling.md follow ADR-0029 Summary

**`docs/tooling.md` now says what each tool is and how to use it and cites ADR-0004, ADR-0014, ADR-0018, ADR-0019, ADR-0028, ADR-0030, ADR-0032, ADR-0033, ADR-0034, ADR-0035, ADR-0036, ADR-0037, ADR-0041, ADR-0043 and the Build Rules of `.claude/CLAUDE.md` for the decisions it restated, with every heading, command and inventory unchanged.**

## Performance

- **Duration:** about 90 min, including one full lint run
- **Tasks:** 3
- **Files modified:** 5 (the page, two governed comments, two todos moved and appended)

## Accomplishments

- The page opens with its purpose in one sentence, and each section keeps its commands, steps, inventories, tool-table
  rows and check descriptions.
- Every restated decision, reason, rejected option, approval and rule became a citation of its owner, at its first
  citation in a section as a link and afterwards as the plain ID.
- Three dangling anchors into ADR-0018 were repaired, and every anchor of the page resolves.
- Every citation of ADR-0013 and of ADR-0010 for the TestKit runs, and every dated amendment citation, was repointed.
- Both governed files changed in comment and help text only.
- Both todos were moved to `completed` with an Outcome.

## Task Commits

1. **Task 1: Cite the owners in the first half of the page** (tracer, lead to Lint, plus the two governed comments) - `7ed02bcb`
2. **Task 2: Cite the owners from Prose and spelling to Claude Code skills** - `13741614`
3. **Task 3a: Cite the owners from Tracked Claude Code files to Notes** - `1dc788f9`
4. **Task 3b: Close both todos** - `8c1d359c`

## Decisions

- D-A1 to D-A4, D-A6 to D-A9 and D-A11 were executed as planned. The plain ID ADR-0044 is the only citation of that
  record, and no link names a `0044-` file. The skills `reconcile-knowledge`, `orchestrate-gsd` and `upstream-contribution`
  appear in plain text only, so the `link-cycles` step reports no cycle (the last run: 120 dependencies from 209 links
  between 78 artifacts).
- D-A5: behaviour 1 (one run reports every check) is a rule. The page keeps one description of what a run shows and
  cites ADR-0034. Behaviour 2 (`./gradlew doctor --continue` is the last call) is usage and stays.
- D-A7: the two governed files were edited with the Edit tool, in comments and help text only, and no token expression
  was written.
- D-A8: no heading changed and no section moved. The Reviews, Knowledge reconciliation, Claude Code skills and Upstream
  pull request review sections hold only tool usage, setup, checks and the lists that ADR-0004 and ADR-0014 assign to the
  page.
- Judgements under D-A1 that the owner map did not settle:
  - The sentence "A framework entry point is never handled by suppression" folded into the citation of ADR-0018
    `#one-mechanism-per-annotation`.
  - The reasons for the tracking and licence choices of vendored skills became one pointer to the two vendored sections
    of ADR-0014. The facts about the `agents/openai.yaml` file stay as usage (a re-pin must not bring it back).
  - The Claude review model paragraph of Reviews stays, because the page owns the choice (quick task 261214-nzr).
  - A dated amendment citation in the Qodana exclusions bullet ("the amendment of 2026-11-28") lost its date and cites
    the More Information section of ADR-0018, so the whole-page gate on dated amendment citations holds. This sits in the
    Task 1 range and was changed in the Task 3 commit.
  - The history of the Gradle wrapper adoption in Notes stays as a list of exceptions; the clause that says how the
    wrapper stays current now cites ADR-0018 `#gradle-version-freshness`.

## Citation inventory

Base line numbers are those of the base `5a0fe3ac` page (the planning HEAD `650839f6` text).

| Section (base lines) | Restatement replaced | Owner cited |
| --- | --- | --- |
| Lead (3) | "pins every tool" | purpose sentence, no owner |
| Tools table (88) | CodeRabbit CLI row cited the old record | ADR-0030 |
| Tools, TestKit (100-106) | which runs execute the suite, both ADR-0010 citations | ADR-0033 `#which-runs-execute-the-suite`, then plain ADR-0033 |
| Tools, detekt overlap (158-171) | overlap with Qodana, the four compiler-duplicate rules | ADR-0035 `#overlap-with-qodana`, `#duplicates-the-same-defect-in-both-tools-51-rules`, `#rules-that-repeat-compiler-warnings`, `#active-rules` (repairs three dangling ADR-0018 anchors) |
| Tools, `detektPrecompiledScripts` (173-192) | alpha.7 history, the SAM-with-receiver coding rule | ADR-0035 `#rules-that-repeat-compiler-warnings`, UP-0016 |
| Tools, stale suppressions (194-212) | why the gate works by mutation | ADR-0035 `#stale-suppressions` |
| Qodana (239-253) | profile deviations, one mechanism per annotation | ADR-0018 `#the-profile`, `#one-mechanism-per-annotation` |
| Qodana (257) | the plugin pin and the Renovate exemption | ADR-0041 `#decision-outcome` |
| Qodana (259-282) | settings schema, IDE parity and import | ADR-0018 `#pinned-claude-code-settings-schema`, `#the-guard-and-the-ide` |
| Qodana (289-314) | exclude-list rule, overlap kept, suppression policy | ADR-0018 `#more-information`, ADR-0035 `#overlap-with-qodana`, `#stale-suppressions` |
| Lint lead and `--ci` (324-353) | one shared script, two workflow steps, token placement | ADR-0036 `#decision-outcome` |
| Lint, Latin script (354) | language constraint | `.planning/PROJECT.md`, Constraints |
| Lint, Shell tests (384-412) | the shell-test rule, its reason and anecdote | Build Rules of `.claude/CLAUDE.md` |
| Lint, claude-md (413-459) | design and the own-text rule | ADR-0028 `#decision-outcome` |
| Lint, link-cycles (461-470) | the direction of a link | ADR-0029 `#choosing-the-direction-of-a-link` |
| Lint, Governance (479-486) | why `scripts/lint.sh` is governed | ADR-0041 `#decision-outcome` |
| Prose and spelling (489-524) | scope, severity, governance, British prose | ADR-0019 `#decision-outcome`, then plain ADR-0019 |
| Environment check (555-572) | diagnose only, one implementation per check | ADR-0034 `#decision-outcome` and D-48 |
| MCP servers (596-608) | never pre-approved, never automerged | ADR-0014 `#mcp-servers-d-42-aidev-04` |
| GSD updates (620-624) | the pin is governed and never exempt | ADR-0041 `#decision-outcome` (rule 3) |
| Reviews (660-667) | upstream texts, the issue-draft brief | ADR-0030 `#reviews` |
| Reviews (671-702) | why Codex, why not mise, model and effort, AGENTS.md rules | ADR-0004 `#decision-codex-is-the-default-cross-ai-reviewer` |
| Reviews (725-775) | meaning criterion, findings only, approval, consent check, sandbox, residual risk | ADR-0030, plain ADR-0044, ADR-0004 |
| Knowledge reconciliation (779-821) | routing, frequency rule, advisory shape, consent binding, procedure, what it leaves alone | ADR-0032 `#what-runs-and-when`, `#how-a-checkout-installs-it`; the reconcile-knowledge skill in plain text |
| Claude Code skills (825-862) | vetting, plugin pinning, approval | ADR-0014 `#skills-d-40-aidev-01` |
| Vendored skills (866-930) | tracking and licence reasons, Renovate-manager reasons, DCB update steps, precedence and exit | ADR-0014 vendored sections; Update section of the DCB README |
| Review criteria (932-945) | precedence of project guidance | ADR-0014 vendored-skill section |
| Tracked Claude Code files (1006-1032) | the exception count, the interim exception and its phase, the approval of the embed summaries | ADR-0014 `#tracked-files-d-39-amending-aidev-03`, ADR-0043 `#exit` |
| Upstream pull request review (1048-1127) | the local review, the CLI alone, the triage of findings | ADR-0030 `#reviews`, then plain ADR-0030 |
| Notes (1168-1170) | how the Gradle wrapper stays current | ADR-0018 `#gradle-version-freshness` |
| Notes (1278-1290) | ruleset settings, reasons, Scorecard tier reasoning | ADR-0037 `#decision-outcome` |

The two governed comments: the header of `scripts/lint.sh` (the `--skip` help, the line "so the two cannot drift apart"
and the token sentence) and the comment above the zizmor step of the Lint job in `.github/workflows/ci.yml` now cite
ADR-0036 and keep the facts about their own block.

## Findings

- **F-1 (for ADR-0034):** D-28 and the header of `scripts/doctor.sh` state that one run reports every check instead of
  stopping at the first failure. ADR-0034 cites D-28 but its Diagnose only bullet omits that rule, so the page cites an
  owner that says only part of it. No pending todo covers it.
- Rules the page keeps because no owner states them, each with no pending todo:
  - the IDE parity rule: the Qodana image year and minor equal the IDE release, and the IDE runs the same Axon plugin
    version;
  - the reason for excluding `EditorConfigOptionRedundancy` (INFRA-14);
  - the reason a compiler-diagnostic suppression is not allowed (quick task 261127-va6; ADR-0035 says only that the
    architecture test covers compiler diagnostics);
  - the paragraph that aligns the detekt language version with the Kotlin compiler;
  - the rule "Upstream issue drafts follow the upstream project's templates" in Prose and spelling, whose owner I did not
    find;
  - the Renovate cooldown, lock-file-maintenance and digest-check rules and the Gradle wrapper validation design of Notes.
    `renovate.json5` cites the page's Notes as their owner, so a record would have to take them first. The todo
    `2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` covers only the Gradle lock file
    maintenance part.
- The Security policy and Contributing guide bullets of Notes describe texts held elsewhere. No pending todo covers
  them.

## ADR-0029 review

1. **Does it hold one purpose?** `docs/tooling.md`: yes, with the purpose in its lead sentence. The scripts/lint.sh
   header and the Lint job comment: yes, each describes its own block.
2. **Does it state a rule that another artifact owns?** `docs/tooling.md`: no, except the findings above, where no owner
   states the rule. The `scripts/lint.sh` header and the Lint job comment: no, they cite ADR-0036.
3. **Does it make a link that closes a cycle?** No. The `link-cycles` step reports no cycle for any of the three.

## Notes for the orchestrator

- Both `scripts/lint.sh` and `.github/workflows/ci.yml` are governed paths: the pull request needs the
  `governance-approved` label, and the merge hook asks before the merge.
- Sibling nei must not make `.claude/CLAUDE.md` link `docs/tooling.md`. If it moves the shell-test Build Rule, the
  citation of the page moves with it.
- Siblings nej and neh must not make `config/vale/README.md` or `docs/templates/upstream-record.md` link
  `docs/tooling.md`, because the page links both.
- The plain ID ADR-0044 can become a link once 261216-ned has merged.
- The repository has no check of anchor links, which is how three anchors went stale. A check would be a new todo.
- The Co-Authored-By trailer of every commit names Claude Sonnet 5.5, as the attribution reminder of the session says.
  The dispatch text asked for Claude Opus 5.5.

## Verification

- Static gates of Task 1 and Task 2 (headings against `650839f6`, anchors, absent and kept phrases): passed.
- Task 3 page gate (absent phrases, kept phrases, section citations, no `ADR-0013`, no dated amendment, no `0044-`):
  passed.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`: BUILD SUCCESSFUL (after each task).
- Prettier at the catalog version on `docs/tooling.md`: passed.
- `mise x -- scripts/test-lint.sh`: 410 passed, 0 failed (Task 1).
- `mise x -- scripts/lint.sh vale typos link-cycles latin-script`: 4 passed after each task.
- `mise x -- scripts/lint.sh vale typos link-cycles latin-script shellcheck actionlint zizmor`: 7 passed (Task 1).
- Full `mise x -- scripts/lint.sh` on the committed tree (HEAD `8c1d359c`): 14 steps, 14 passed, 0 failed (the
  `shell-tests` step ran 295 s).
- Todo and commit gates: both todos moved with an Outcome, no pending copy, only declared files in the item commits, no
  change under `docs/adr`, `.claude`, `scripts/doctor.sh`, `scripts/test-lint.sh`, `config` or `governance`.

## Self-Check: PASSED

All four commits exist on the branch, the page, both todos and the two governed files are tracked and clean.
