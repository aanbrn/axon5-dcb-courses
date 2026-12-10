---
phase: quick-261210-aq6
plan: 01
subsystem: tooling
tags: [agent-skills, gsd, reuse, adr-0014, adr-0004]
requires: []
provides:
  - two vendored Kotlin backend skills with project notes, discovered through the skill manifest only
  - pin file for Kotlin/kotlin-backend-agent-skills
  - gsd-planner agent_skills without gradle-best-practices
affects: [phase-4-planning, gsd-planner]
key-files:
  created:
    - .claude/skills/spring-context-di-reasoning/SKILL.md
    - .claude/skills/dependency-conflict-resolver/SKILL.md
    - config/agent-skills/kotlin-backend-agent-skills.properties
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - REUSE.toml
    - NOTICE
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/tooling.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - .claude/CLAUDE.md
decisions:
  - "Vendor two of nine skills, SKILL.md only, each with one marked project note (OD-2; OD-1 reduced from four after the independent review and the author's keep-only-really-useful rule)"
  - "Reject transaction-consistency-designer and spring-kotlin-code-review after first adopting them"
  - "No Renovate manager; manual re-pin with a seven-day cooldown (OD-4)"
  - "gradle-best-practices leaves gsd-planner (OD-3)"
metrics:
  completed: 2026-12-10
status: complete
commits: 6
plan_head_before: 759a4b2f9835e6c4b01fc3376996959ec5aaf1c4
plan_head_after: bdd5710c
actuals:
  tokens: 100000
  tasks: 3
  commits: 6
---

# Phase quick-261210-aq6 Plan 01: Adopt a vetted backend batch of agent skills Summary

Two skills of Kotlin/kotlin-backend-agent-skills (MIT, pinned at `fd0ed52`), `spring-context-di-reasoning` and
`dependency-conflict-resolver`, are vendored as single `SKILL.md` files with one marked project note each, tracked,
licensed and pinned, and mapped to no agent; the planner loses `gradle-best-practices`; the nine verdicts, the update
procedure and the amendments are documented. Four skills were first adopted; the review and rework below reduced them
to two.

## Commits

| Task | Commit | Content |
| ---- | ------ | ------- |
| 1 (tracer) | 9d3b3c1 | transaction-consistency-designer end to end: doctor allow-list (test-first), .gitignore, vendored file with note, pin file, REUSE, NOTICE, gsd-planner mapping and policy |
| 2 | 2dc7969 | the other three skills, extended allow-list, pin, REUSE and NOTICE, gsd-code-reviewer mapping and policy |
| 3 | d5da080 | docs/tooling.md, ADR-0014, ADR-0004, `.claude/CLAUDE.md` skills block |
| review fix | 0e17624 | reject `spring-kotlin-code-review` and `transaction-consistency-designer`; `.gitignore` admits only SKILL.md; re-pin step 1; re-wraps |
| review fix | 12c7441 | drop the wrong `(CICD-05)` reference from the dependency note and PROJECT.md |
| second review | bdd5710 | correct the BOM alignment rule in the dependency note, ADR-0016 CICD-05, fenced re-pin command |

## Review and rework

An independent fresh-agent review found one major issue: the note of `transaction-consistency-designer`, force-loaded
into the planner for Phase 4, did not say that the read-side transaction is the event processor's unit of work (token
and projection commit together through Axon's Spring transaction manager) and that the final service classes cannot be
proxied, so the planner would likely plan `@Transactional` projection handlers. Minor findings: a missing persistence
ADR cited by the review note, `.gitignore` admitting whole directories although the docs said SKILL.md only, a wrong
requirement ID (CICD-05), an ambiguous re-pin step, and unwrapped lines.

The author then set the rule to keep only skills that are really useful. `transaction-consistency-designer` is
rejected: command-side consistency is a DCB append condition (ADR-0026, ADR-0021, ADR-0024), the read-side transaction
is the processor's unit of work, and its `@Transactional`, propagation, isolation and locking advice applies to neither
side. `spring-kotlin-code-review` is rejected: its body is generic review practice that `gsd-code-reviewer` already
applies, its Spring checklist is model knowledge, it needed a note overriding its JPA items and output contract, and
force-loading it would add about 5 KB to every review. The `gsd-code-reviewer` mapping returned to its pre-task value.
The other minor findings were fixed as listed in the table above. A second independent review found no major
issue; its minor findings (the BOM alignment rule in the dependency note, the same wrong CICD-05 in ADR-0016, a long
command line) are fixed in bdd5710. It judged `dependency-conflict-resolver` borderline but worth keeping; it is the
first candidate for replacement in the cross-phase skills survey.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Taplo collapses a one-element array**
- **Found during:** Task 1, `spotlessCheck`
- **Issue:** the single-path `REUSE.toml` annotation written as a multi-line array failed `spotlessTomlCheck`.
- **Fix:** wrote the one-element form `path = [".claude/..."]` in Task 1; Task 2 expands it to the four-path
  multi-line array, which Taplo accepts.
- **Files modified:** REUSE.toml
- **Commit:** 9d3b3c1

**2. [Rule 1 - Bug] Vale spelling findings in new Markdown**
- **Found during:** Task 3
- **Issue:** `datasource` and `customiser` are unknown words for Vale.
- **Fix:** reworded as "data source of Renovate" and "`ObjectMapper` configuration beans".
- **Files modified:** docs/tooling.md, docs/adr/0014-claude-code-skills-and-mcp-servers.md
- **Commit:** d5da080

Minor wording deviations: the claude-tracking fail message is written as a comma list ending in "and the SKILL.md of the
vendored Kotlin backend skills"; the CLAUDE.md skills block equals the generator output byte for byte.

## Authentication gates

None. The `gh api` reads succeeded with the existing login, and `config-set` ran without a prompt in the agent worktree.

## Verification

Run on the committed content (HEAD `d5da080`, the files of Tasks 1 and 2 unchanged since their commits):

- `bash scripts/test-doctor.sh`: 375 passed before, 388 passed, 0 failed after (RED seen first: "tracked transaction
  skill" and "tracked Kotlin backend skills" failed before their doctor change).
- Strip-and-hash, four skills: `dependency-conflict-resolver OK`, `spring-context-di-reasoning OK`,
  `spring-kotlin-code-review OK`, `transaction-consistency-designer OK`; the pin file holds exactly the four `blob.` keys.
- Doctor `claude-tracking`: `ok ... (62 files)` after Task 1, `ok ... (65 files)` after Task 2.
- `mise x -- reuse lint`: compliant (1164 / 1164); `reuse spdx` lists MIT with `2026 Alexey Afanasyev` and
  `2026 Anton Yalyshev` for the skill.
- `git ls-files --eol`: SKILL.md and pin file `i/lf w/lf`.
- `mise x -- ./gradlew checkGsdConfigPolicy checkNotice spotlessCheck`: BUILD SUCCESSFUL (Tasks 1 and 2);
  `spotlessCheck checkAdrs checkToolingInventory checkGsdConfigPolicy checkNotice checkClaudeAskRules`: BUILD SUCCESSFUL
  (Task 3); `:architecture-rules:architectureTest :code-rules:architectureTest`: BUILD SUCCESSFUL.
- typos, Vale (0 errors in the three docs), editorconfig-checker, shellcheck: no finding.
- Docs guards: no removed table row in docs/tooling.md; exactly 2 removed rows in ADR-0004; CLAUDE.md `4 0`, skills
  table 8 rows; the full pin SHA appears in none of the four documents; every one of the nine skills is named in
  docs/tooling.md.
- No Kotlin or Gradle script changed, so Qodana was not run.

`gsd_run query agent-skills` outputs:

- gsd-planner: spike findings, DCB, `axoniq-app-development:axoniq-app-dev` plugin line, `transaction-consistency-designer`
  (no gradle-best-practices).
- gsd-code-reviewer: spike findings, `gradle-best-practices` plugin line, `spring-kotlin-code-review`,
  `transaction-consistency-designer`.
- gsd-executor (unchanged): spike findings, DCB, verify-touched-modules, axoniq-app-dev, gradle-best-practices.

## For the merge and pull request

- Governed files changed: `.planning/config.json`, `governance/gsd-config-policy.json`, `REUSE.toml`,
  `scripts/doctor.sh` (also `.claude/CLAUDE.md`, `docs/adr/0004-gsd-configuration.md`,
  `docs/adr/0014-claude-code-skills-and-mcp-servers.md` per the project's governed list). The merge hook asks once; the
  pull request needs the `governance-approved` label.
- Approvals the author gives in the pull request: the source and its provenance (individual copyright holder under the
  Kotlin organisation, two commits, dormant); the two adoptions with their notes; the removal of
  `gradle-best-practices` from gsd-planner, which amends the ADR-0004 mapping.
- Candidates for later phases are not listed here: the cross-phase skills survey that follows this task builds the
  catalogue, including `schema-migration-planner` for Phase 4 planning.

## Known Stubs

None.

## Threat Flags

None. No new network endpoint, auth path or schema; the only third-party content is Markdown fetched by full SHA and
verified by blob id (T-aq6-01).

## Self-Check: PASSED

- Files: the two SKILL.md files, the pin file and this summary exist; `git ls-files` lists the two SKILL.md paths.
- Commits 9d3b3c1, 2dc7969, d5da080, 0e17624, 12c7441 and bdd5710 are ancestors of HEAD.
