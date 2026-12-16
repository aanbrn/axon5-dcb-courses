---
phase: quick-261216-l5e
plan: 01
subsystem: docs
tags: [adr, citations, adr-0029, adr-0040, adr-0041, adr-0042, adr-0043]
requires:
  - phase: quick-261216-k8u
    provides: the ADR-0029 batch 3 splits (ADR-0041, ADR-0042, ADR-0043, the creation-slice rule in ADR-0026)
provides:
  - every live citation of a rule that batch 3 moved names its new owner
  - ADR-0040 log rule with the stop-commands form
affects: [adr, docs/tooling.md, governed scripts, project-skill citations]
actuals:
  tokens: 6500
  tasks: 3
  commits: 3
plan_head_before: 99a5c05101165e5c31adeac31d40df3b4853b430
plan_head_after: 1d5390581876397a3b36e720ebcad602549ffc6a
tech-stack:
  added: []
  patterns: [cite the owner of a rule, never restate it (ADR-0029 rule 2)]
key-files:
  created: []
  modified:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MessageNamespace.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
    - docs/adr/0040-workflow-hardening-rules.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - docs/tooling.md
    - scripts/doctor.sh
    - scripts/governance/check-pr.sh
    - .gitignore
    - .planning/REQUIREMENTS.md
    - .planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md
    - .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md
    - .planning/todos/pending/2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md
key-decisions:
  - "ADR-0040 admits a stop-commands block with a per-run random token as a third form of the log rule (author decision of 2026-12-16)"
requirements-completed: []
duration: 90min
completed: 2026-12-16
status: complete
---

# Quick Task 261216-l5e: Repoint the citations made stale by ADR-0029 batch 3 Summary

**Fourteen files now cite ADR-0041, ADR-0042, ADR-0043 and ADR-0026 where batch 3 moved a rule, ADR-0024 dates the retry design it replaced, and ADR-0040 admits the stop-commands listing that `functional-test-inputs.sh` already writes.**

## Performance

- **Duration:** about 90 min, dominated by the full lint (shell tests 330 s) and Qodana
- **Started:** 2026-12-16T08:47:22Z
- **Tasks:** 3
- **Files modified:** 14 (plus this SUMMARY)

## Accomplishments

- The KDocs of `MessageNamespace` and `MessageArchitectureTest` cite ADR-0042 and no longer restate the one-way rule.
- ADR-0024 says it replaced the first retry design that ADR-0006 recorded on 2026-11-23; date `2026-12-16` and a no-decision-changed note.
- ADR-0040 names three forms of the log rule with the test of each, ties its Confirmation to the form, and records the author decision.
- Citations of the project skills point to ADR-0043 and those of the governed-list scope to ADR-0041, each edit only a citation.

## Task Commits

1. **Task 1: message KDocs, ADR-0024, ADR-0040, spike-findings todo** - `999b19be` (docs)
2. **Task 2: governed-list scope and project-skills citations in scripts, ADR-0004, ADR-0019, docs/tooling.md** - `08a42e48` (docs)
3. **Task 3: `.gitignore`, AIDEV-02 and the two skill todos** - `1d539058` (docs)

## Citations repointed

| File and line | Old citation | New citation | Owner and rule cited |
| --- | --- | --- | --- |
| `backend/contracts/kernel/.../MessageNamespace.kt:7-9` | "declares a namespace," plus a restated one-way sentence | "declares a namespace (ADR-0042)," sentence deleted | ADR-0042, explicit message names and versions |
| `backend/architecture-rules/.../MessageArchitectureTest.kt:12` | restated one-way sentence | "named arguments (ADR-0042)." | ADR-0042 |
| `docs/adr/0024-...md:3` and `:133-135` and last bullet | `date: "2026-12-05"`; "It refines the retry sketched in ADR-0006" | `date: "2026-12-16"`; "This decision replaced the first retry design that ADR-0006 recorded on 2026-11-23"; dated no-decision-changed note | ADR-0006 as the dated record of the replaced design (rewrapped the following bullet lines) |
| `docs/adr/0040-...md:58-63`, Confirmation `:75-77`, last bullet | log rule with two forms | three forms (prefix, escaping, `::stop-commands::` block), the test of each, the form each script uses, dated note | ADR-0040 (own rule, author decision) |
| `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` (appended) | none | section "Owner of the creation-slice rule (2026-12-16)" | ADR-0026, bullet Creation slices |
| `scripts/doctor.sh:936` | `(ADR-0014)` | `(ADR-0014, ADR-0043)` | ADR-0043, admission of each project skill |
| `scripts/governance/check-pr.sh:36` | `GSD updates; ADR-0003)` | `GSD updates; ADR-0041)` | ADR-0041, `NEVER_EXEMPT_PATHS` scope |
| `docs/adr/0004-gsd-configuration.md:199-200` | link to ADR-0014 | link to ADR-0043 | ADR-0043, verification skill and Exit into the plugin |
| `docs/adr/0004-gsd-configuration.md:520` | "takes the skill over." | "takes the skill over (ADR-0043)." | ADR-0043, Exit into the AIDEV-02 plugin |
| `docs/adr/0019-prose-linting-and-spell-checking.md:16` | `governed path (ADR-0003)` | `governed path (ADR-0041)` | ADR-0041, governed-list scope |
| `docs/tooling.md:620-623` | link to ADR-0003 after `NEVER_EXEMPT_PATHS` | link to ADR-0041 (bullet rewrapped, line breaks only) | ADR-0041 |
| `docs/tooling.md:1025-1028` | link to ADR-0014 for the project skills | link to ADR-0043 (bullet rewrapped) | ADR-0043 |
| `docs/tooling.md:1036` | `ADR-0014 and the AIDEV-02` | `ADR-0043 and the AIDEV-02` | ADR-0043 |
| `.gitignore:13` and `:23` | `# ADR-0014: the project...` | `# ADR-0043: the project...` | ADR-0043 |
| `.planning/REQUIREMENTS.md:213` (AIDEV-02) | `interim exception (ADR-0014)` | `interim exception (ADR-0043)` | ADR-0043 |
| `.planning/todos/pending/2026-11-30-...md` | `files:` without ADR-0043; "ADR-0014 put"; "narrow ADR-0014 exceptions"; "`agent_skills` and ADR-0014" | ADR-0043 file entry; "ADR-0043 put"; "ADR-0014 and ADR-0043 exceptions"; "`agent_skills`, ADR-0014 and ADR-0043" (two paragraphs rewrapped) | ADR-0043 (project skill) next to ADR-0014 (vendored) |
| `.planning/todos/pending/2026-12-12-...md` | `files:` without ADR-0043; "procedure (ADR-0014, ...)" | ADR-0043 file entry; "procedure (ADR-0014, ADR-0043, ...)" | ADR-0043 next to ADR-0014 |

## Citations checked and left

Step 1 greps of Task 3 over the tree (planning history excluded) found no unplanned stale citation. Hits that stay:

- ADR-0014 for the vendored and tracked `.claude/` items: `.gitignore:11` and `:15`, ADR-0004 `:189`, `:203` and `:228`,
  `docs/tooling.md:929`, REQUIREMENTS AIDEV-03 (`:214`), ADR-0012:83 (MCP servers and mise tools, admitted by ADR-0014), ADR-0028:92,
  `config/agent-skills/kotlin-backend-agent-skills.properties:2`, the vendored skill notes and the README of the
  vendored skill.
- ADR-0003 for the gate residual and its option 3: ADR-0004 `:122`, `:161` and `:507`, `.planning/PROJECT.md:137` and `:150`,
  ADR-0001:57, ADR-0015, ADR-0016:138, ADR-0037:65, ADR-0041 (own backlink).
- ADR-0001 for the token permissions and required contexts (`docs/tooling.md:1244` and `:1256`, ADR-0010:152, ADR-0033, ADR-0036,
  ADR-0040).
- ADR-0006 for the capture (`DecisionCaptureEngine.kt:49`, ADR-0020, ADR-0026:189, `docs/upstream/0015`), ADR-0007 for IDs, tags and
  serialization (REQUIREMENTS IDEM-04, the event-model pages, ADR-0022, ADR-0023, ADR-0026), ADR-0020 for the diagnostics
  namespace (ADR-0042:31, ADR-0023:170, event-model pages).
- ADR-0023:123 and :169 already cite ADR-0042. The remaining hits of `one-way` and `fixed prefix` are the tag values of
  `CourseName`, ADR-0039, ADR-0020's persisted type and tag key, shell comments and the ADR-0040 rule itself: none states the
  message-name rule.
- Finding records of pending todos that cite ADR-0014 or ADR-0006 with line numbers of the audit date
  (`2026-12-14-make-docs-tooling-md-follow-adr-0029.md:49-52`, `2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md:39-40`,
  `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md:20-22`): dated findings, not citations of a moved rule.
- Excluded planning history, count of hits per path of the six owner IDs: `.planning/quick` 1492, `.planning/phases` 284,
  `.planning/todos/completed` 61, `.planning/debug` 35, `.planning/STATE.md` 15, `.planning/codebase` 11,
  `.planning/quick-batches` 9, `.planning/RETROSPECTIVE.md` 5, `.claude/CLAUDE.md` 2, `docs/upstream` 2,
  `.planning/spikes` 0.

## ADR-0040 change

- The Log text rule accepts three forms: a fixed prefix, escaping, and a listing inside a `::stop-commands::` block whose token is
  random per run and is repeated in the line that resumes commands. The test of a prefix or escaping feeds `::error::`,
  `::set-output` and an encoded `%0A` line; the test of a block feeds a command-looking line and checks that it stays inside
  the block.
- The Confirmation bullet Automated now says the shell tests feed the injection lines "for the form each script uses".
- The last More Information bullet records the update of 2026-12-16 (quick task 261216-l5e), the author decision, and names
  `scripts/ci/functional-test-inputs.sh` and ADR-0033 (plain text, no link, so the link graph gets no cycle).
- No script changed. `scripts/ci/functional-test-inputs.sh` and its test already use the block form.

## Notes for the orchestrator

- `scripts/doctor.sh` and `scripts/governance/check-pr.sh` are governed and changed in one comment line each (edited with the
  Edit tool only). The merge hook asks the author once and the pull request needs the `governance-approved` label.
- `.gitignore` is not governed, contrary to the 261216-k8y SUMMARY.
- `docs/tooling.md` lines 620-623 restate the `NEVER_EXEMPT_PATHS` rule that ADR-0041 owns, lines 1027-1028 restate the Exit of
  ADR-0043, and ADR-0004 lines 193-199 restate the reason for the verification skill that ADR-0043 owns. Each was repointed only,
  and no pending todo removes the copy.
- The generated `.claude/CLAUDE.md` and `.planning/codebase/` keep their citations (`INTEGRATIONS.md:140` names ADR-0003 for
  `check-pr.sh`) until the codebase map is refreshed. `STATE.md` is unchanged.
- The Task 1 plan gate needed one rewrap beyond the plan: replacing the ADR-0024 sentence lengthened the bullet, so the following
  lines were rewrapped to stay at 120 columns (words unchanged).

## Deviations from Plan

None - plan executed exactly as written. Two rewraps of Markdown paragraphs that the plan anticipated (ADR-0024 bullet,
the first paragraph of the 2026-11-30 todo solution) moved line breaks only.

## Known Stubs

None.

## Threat Flags

None.

## Verification

Planned-text guards (`l5e_guard` of the three tasks over all fourteen files), the width check, the scope check (only the fourteen
files changed, nothing untracked) and the commit count (3) passed on HEAD `1d5390581876397a3b36e720ebcad602549ffc6a`.

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- ./gradlew spotlessApply --console=plain` | BUILD SUCCESSFUL (reflowed the two KDocs) | working tree of Task 1 |
| `mise x -- ./gradlew spotlessCheck checkAdrs :contracts-kernel:check :architecture-rules:check :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL, `adrs.txt` empty | content of `999b19be` |
| `bash scripts/adr/shape-check.sh docs/adr/0024-bounded-conflict-retry-and-typed-overload.md` | shape: PASS | `999b19be`, `1d539058` |
| `mise x -- scripts/lint.sh vale typos link-cycles latin-script` | 4 steps passed | content of `999b19be` |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL, `adrs.txt` empty | content of `08a42e48` |
| `mise x -- scripts/lint.sh shellcheck editorconfig vale typos link-cycles latin-script` | 6 steps passed | content of `08a42e48` |
| `mise x -- ./gradlew checkAdrs spotlessCheck checkToolingInventory :contracts-kernel:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers --console=plain` | BUILD SUCCESSFUL in 1m 27s, `adrs.txt` empty | `1d539058` |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed (shell-tests 70 passed) | `1d539058` |
| `scripts/qodana.sh` | exit 0, "0 problem detected", printed "analysing the committed HEAD 1d539058" (own `QODANA_WORK_DIR`) | `1d539058` |

## Self-Check

## Self-Check: PASSED

Commits `999b19be`, `08a42e48` and `1d539058` are ancestors of HEAD; all five required sections are present once; the
front matter holds `status: complete`; every file of `files_modified` appears in the Citations repointed table.
