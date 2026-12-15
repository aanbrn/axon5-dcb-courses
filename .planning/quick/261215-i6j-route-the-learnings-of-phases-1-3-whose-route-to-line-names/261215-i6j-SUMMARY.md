---
phase: quick-261215-i6j
plan: 01
subsystem: planning-knowledge
tags: [codebase-map, conventions, learnings, claude-md, todos]

requires:
  - phase: 01-repository-build-ci-foundation
    provides: 23 learnings routed to the codebase map
  - phase: 02-runtime-infrastructure-dcb-spikes
    provides: 9 learnings routed to the codebase map
  - phase: 03-command-walking-skeleton
    provides: 3 learnings and the NFKC item routed to the codebase map or a todo
provides:
  - CONVENTIONS.md Gradle code, Shell scripts, SPDX, KDoc, Comments and Error Handling rules from the phase 1-3 learnings
  - STACK.md Renovate annotation rule and the runtime-only Spring of the Axoniq starter
  - STRUCTURE.md location of a generated file and its freshness check
  - CONCERNS.md entries for the flaky TestKit classes, the ID map key form and the image rule gap
  - Three pending todos (flaky tests, NFKC name length, shellcheck disable comments)
affects: [orchestrator removal of the routed items from the three LEARNINGS.md files]

actuals:
  tokens: 5700
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns: [one rule written once at its owner, merged duplicate learnings]

key-files:
  created:
    - .planning/todos/pending/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md
    - .planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md
    - .planning/todos/pending/2026-12-15-remove-the-shellcheck-disable-comments-from-the-repository-s.md
  modified:
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STACK.md
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/CONCERNS.md
    - .claude/CLAUDE.md

key-decisions:
  - "Routed the SC2016 learning as the double-quoted escaped-dollar fix only; the removal of the seven existing disable directives is a todo"
  - "Merged the three tool-path items, the seven shell error handling items and the SPDX items into single bullets"
  - "Recorded the code over the item text for the JSON map key (read back from the raw UUID) and for the test KDoc rule"

requirements-completed: []

duration: 15min
completed: 2026-12-15
status: complete
plan_head_before: 0ecbab22c565afc77f4900b0b19869d244add677
plan_head_after: e8c04eed9ebab8bfa22223570b5c1dd1de2a3827
---

# Phase quick-261215-i6j Plan 01: Route the learnings of phases 1 to 3 to the codebase map Summary

**The 35 routed learnings of phases 1 to 3 now live once in CONVENTIONS, STACK, STRUCTURE and CONCERNS (merged where they repeat each other), CLAUDE.md is regenerated, and three pending todos track the flaky tests, the NFKC name length edge and the shellcheck disable comments.**

## Performance

- **Duration:** about 15 min
- **Tasks:** 3
- **Files modified:** 9 (4 codebase map documents, `.claude/CLAUDE.md`, 3 new todos, this SUMMARY)

## Accomplishments

- The tool-path rule is one Gradle code bullet that names `ExecutableOnPath` (tracer, Task 1), and it reaches the generated Conventions section of `.claude/CLAUDE.md`.
- The Gradle code and Shell scripts paragraphs of CONVENTIONS.md are bullet lists, so every rule reaches the generated section. The seven shell error handling items became five bullets in which no rule appears twice.
- STACK, STRUCTURE and CONCERNS hold their routed items in their own shape, and the three todos exist with add-todo frontmatter.
- The intro sentence of CONVENTIONS.md no longer claims that a check or an ADR enforces every convention.

## Task Commits

1. **Task 1: tool-path resolution group into CONVENTIONS, tracer** - `5b709c07` (docs)
2. **Task 2: remaining CONVENTIONS and STACK items** - `a1a37379` (docs)
3. **Task 3: STRUCTURE and CONCERNS items and three todos** - `e8c04eed` (docs)

Tracer gate: the tracer verify (greps plus `scripts/lint.sh claude-md link-cycles`) was re-run end to end and passed, so the expansion went ahead.

## Routing table

Dispositions: `new rule` is a new bullet or entry, `merged into <bullet>` is one entry that several items share, `already owned by` names the owner that states the rule, `todo` names the tracker, `handed to` names the owner of a part.

| Source | Item heading | Owner and section | Disposition |
| ------ | ------------ | ----------------- | ----------- |
| 01-LEARNINGS.md | Missing-binary check is a separate task, not a `doFirst` | CONVENTIONS.md, Module Design, Gradle code | merged into the environment-check bullet with "Environment-dependent task publishes a file used as input" |
| 01-LEARNINGS.md | Fence SPDX text in string literals with `REUSE-IgnoreStart`/`REUSE-IgnoreEnd` | CONVENTIONS.md, Code Style, Formatting, SPDX bullet | merged into the REUSE bullet with the two other SPDX items |
| 01-LEARNINGS.md | `governance.yml` sets `defaults.run.shell: bash` | CONVENTIONS.md, Module Design, Shell scripts | new rule |
| 01-LEARNINGS.md | Never rely on the JDK's PATH lookup: resolve the absolute path yourself (G-01-2, author direction) | CONVENTIONS.md, Module Design, Gradle code | merged into the `ExecutableOnPath` bullet (Task 1) |
| 01-LEARNINGS.md | REUSE parses any `SPDX-License-Identifier:` text as a tag | CONVENTIONS.md, Code Style, Formatting, SPDX bullet | merged into the REUSE bullet |
| 01-LEARNINGS.md | Command substitutions do not inherit `set -e` | CONVENTIONS.md, Module Design, Shell scripts | merged into the "failed read never looks like an empty result" bullet |
| 01-LEARNINGS.md | `errexit` is suspended inside a function called from an `\|\|` list | CONVENTIONS.md, Module Design, Shell scripts | merged into the "failed read never looks like an empty result" bullet |
| 01-LEARNINGS.md | The JDK resolves a bare program name against a PATH cached at first process launch (G-01-2, JDK-6413313) | CONVENTIONS.md, Module Design, Gradle code | merged into the `ExecutableOnPath` bullet (Task 1) |
| 01-LEARNINGS.md | `.java-version` read with a clear failure | CONVENTIONS.md, Error Handling, Gradle-task sentence | merged into the message sentence with "A failing check names its remedy" |
| 01-LEARNINGS.md | Environment-dependent task publishes a file used as input | CONVENTIONS.md, Module Design, Gradle code | merged into the environment-check bullet |
| 01-LEARNINGS.md | A failing check names its remedy | CONVENTIONS.md, Error Handling, Gradle-task sentence | merged into the existing `GradleException` sentence |
| 01-LEARNINGS.md | Optional-input checks use file-collection inputs | CONVENTIONS.md, Module Design, Gradle code | new rule |
| 01-LEARNINGS.md | Escaped-regex lint rules | CONVENTIONS.md, Module Design, Gradle code | new rule |
| 01-LEARNINGS.md | Policy in a tested script; the workflow only wires `env:` | CONVENTIONS.md, Module Design, Shell scripts | new rule for the script part; the `env:` part handed to ADR-0001 (item 261215-i6k); the `env -i` case part already owned by the Build Rules of `.claude/CLAUDE.md` |
| 01-LEARNINGS.md | Zero-dependency readers for one-table formats | CONVENTIONS.md, Module Design, Gradle code | new rule |
| 01-LEARNINGS.md | Fail-closed listing script | CONVENTIONS.md, Module Design, Shell scripts | merged into the failed-read bullet and the temporary-path bullet |
| 01-LEARNINGS.md | Plan hygiene and Bash 3.2 compatibility for repository scripts | CONVENTIONS.md, Formatting (SPDX bullet, pre-commit hook bullet) and Shell scripts (Bash 3.2 bullet) | split: SPDX part and `--no-verify` part merged into those bullets, Bash 3.2 part merged with the quoted-replacement item; `git stash` handed to the Agent Git Workflow of `.claude/CLAUDE.md`; `lefthook install` already owned by `docs/tooling.md` and the README; the `.planning/config.json` rule already owned by ADR-0004 and `checkGsdConfigPolicy` |
| 01-LEARNINGS.md | Run a producer into a script-level temp file, check its status, then count what the consumer saw | CONVENTIONS.md, Module Design, Shell scripts | merged into the failed-read bullet and the temporary-path bullet |
| 01-LEARNINGS.md | One value source resolves a tool path and feeds both the guard and the formatter | CONVENTIONS.md, Module Design, Gradle code | merged into the `ExecutableOnPath` bullet (Task 1) |
| 01-LEARNINGS.md | detekt and Dokka constraints for build-logic KDoc | CONVENTIONS.md, Comments, KDoc | new rule (first sentence, `@param`, backticks), corrected against the detekt configuration |
| 01-LEARNINGS.md | ktfmt was invisible to Renovate | STACK.md, Configuration, Dependency alignment | new rule |
| 01-LEARNINGS.md | A temporary file leaked after a successful listing | CONVENTIONS.md, Module Design, Shell scripts | merged into the temporary-path bullet |
| 01-LEARNINGS.md | An unset `PR_NUMBER` made the first listing script exit 0 on one bash | CONVENTIONS.md, Module Design, Shell scripts | new rule (validate every input variable first) |
| 02-LEARNINGS.md | The shared JSON module knows the kernel only | CONCERNS.md, Fragile Areas | new entry for the ID map key; the kernel-only dependency part already owned by ARCHITECTURE.md, ADR-0009 (D-02) and the `CoursesJsonModule` KDoc; tracker is the pending todo of 2026-11-30 |
| 02-LEARNINGS.md | `GeneratedFileCheck` is generic on purpose | STRUCTURE.md, Where to Add New Code | new entry (location only; the shared-render rule stays in CONVENTIONS.md) |
| 02-LEARNINGS.md | Container image rule is a comment-stripped text scan | CONCERNS.md, Fragile Areas | new entry |
| 02-LEARNINGS.md | Spotless's licence-header step deletes a comment above the first statement | CONVENTIONS.md, Comments, convention-plugin bullet | merged into the existing rule |
| 02-LEARNINGS.md | Kotlin nested comments break KDoc | CONVENTIONS.md, Comments, KDoc | new rule |
| 02-LEARNINGS.md | macOS bash 3.2 keeps quotes in quoted replacements inside parameter expansion | CONVENTIONS.md, Module Design, Shell scripts | merged into the Bash 3.2 bullet |
| 02-LEARNINGS.md | shellcheck SC2016 on intentional single-quoted dollar strings | CONVENTIONS.md, Module Design, Shell scripts | new rule, the fix only; removal of the existing directives is todo `.planning/todos/pending/2026-12-15-remove-the-shellcheck-disable-comments-from-the-repository-s.md` |
| 02-LEARNINGS.md | Generated file, committed, with a cacheable freshness check in `check` | CONVENTIONS.md, Module Design, Gradle code | new rule (the shared render and the fix command) |
| 02-LEARNINGS.md | Temporary bridge that empties itself | CONVENTIONS.md, Module Design, Gradle code | new rule, cites `UpstreamRecordCheck.unrecordedMarkers` |
| 03-LEARNINGS.md | The Axoniq starter exposes Spring and Spring Boot at runtime only | STACK.md, Frameworks, Axoniq Framework bullet | merged into the existing bullet |
| 03-LEARNINGS.md | Known flaky and pre-existing issues | CONCERNS.md, Known Bugs | new entry for the two TestKit classes, todo `.planning/todos/pending/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md`; the `ForbiddenVoid` and detekt compiler-error parts are closed and have no CONCERNS line |
| 03-LEARNINGS.md | Two enforcers sharing constants; a temporary raise proves the gate bites | CONVENTIONS.md, Module Design, Gradle code | new rule for the convention part; the proof part handed to TESTING.md (item 261215-i6i) |
| 03-LEARNINGS.md | The NFKC name-length edge is still untested | none | todo `.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md` |

## Parts handed to another owner

- `git stash` (from "Plan hygiene and Bash 3.2 compatibility for repository scripts"): no owner states it. It belongs to the Agent Git Workflow of `.claude/CLAUDE.md`, which this plan does not edit. The executor rules forbid it already, but the repository text does not.
- The proof part of "Two enforcers sharing constants; a temporary raise proves the gate bites" (raise a bound once to see both enforcers fail, an inert RED skeleton so TestKit fails on behaviour): a mutation and RED-evidence rule for TESTING.md, item 261215-i6i.
- How untrusted PR values enter a workflow step, from "Policy in a tested script; the workflow only wires `env:`": ADR-0001, item 261215-i6k.
- Already owned elsewhere, nothing written: the `env -i` environment of each shell test (Build Rules of `.claude/CLAUDE.md`), `lefthook install` once per clone (`docs/tooling.md`, README), the `.planning/config.json` rule (ADR-0004, `checkGsdConfigPolicy`), the kernel-only dependency of `:serialization-jackson` (ARCHITECTURE.md, ADR-0009, KDoc).
- Dropped as history or detail without a rule for a reader: the "39 cases at first" count and the deleted `command -v` helper (PATH items), the 29 REUSE errors (SPDX item), that Gradle's own `@InputFile` validation reports a missing `compose/versions.env` (GeneratedFileCheck item), the textual conflict of parallel plans editing the same catalog lines (starter item).

## Facts corrected against the code

- **JSON map key.** The item says an ID map key comes out as a raw UUID "and cannot be read back". The `CoursesJsonModule` KDoc and `JsonRoundTripTest` say the key is written as the raw UUID and read back from it, and a TypeID-form key is rejected. CONCERNS.md follows the code.
- **Known flaky issues.** `ForbiddenVoid` was closed by quick task 261127-8ec (no source holds it now), and the detekt "compiler errors found during analysis" message became fatal through `DetektCompilerErrorGate` (quick task 261213-wqa). Only the two TestKit classes remain open.
- **KDoc scope.** The item says KDoc on every public declaration "including test classes". `config/detekt/detekt.yml` exempts test functions and properties and keeps `UndocumentedPublicClass` for test classes, which the existing KDoc bullet already states, so the new bullet carries only the first-sentence, `@param` and backtick rules.
- **`ExecutableOnPath` users.** The item names node, taplo and shfmt. `courses.root.gradle.kts` also resolves `docker` through it, so the bullet names no tool list.
- **Renovate annotations.** The item says ktfmt only. `prettier` carries the annotation line too, and the bullet names both.
- **Image rule.** The item says Konsist cannot see the call. The identifier rules moved to compiled classes (quick task 261212-hgg), which makes the compiled-class check a named safe modification.

## Deviations from Plan

None - plan executed exactly as written. Two edits went beyond the wording of the plan and were needed by its verify line: the SC2016 bullet names the finding code `SC2016`, and the `.java-version` item has no sentence of its own because the Gradle-task message sentence cites `JavaVersionFile.kt` as evidence.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

- The `created` time of the three todos was first written as 06:50 UTC, about six minutes ahead of the clock. It was corrected to 06:44 UTC and amended into the Task 3 commit, and the full lint ran again on the amended commit.

## Known Stubs

None.

## Threat Flags

None. No network endpoint, auth path or schema changed.

## Observations for the orchestrator

- `CONCERNS.md` line 9 says `.planning/todos/pending/*.md` holds 16 items. It already held more before this plan and holds three more now. The count was not edited here.
- `STACK.md` still lists Kotlin 2.4.21 while the catalog holds 2.5.0 (and detekt 2.0.0-alpha.7 against alpha.6 in the text). That drift is older than this plan, and generate-claude-md copies it into `.claude/CLAUDE.md`.
- No LEARNINGS.md, no `.planning/STATE.md`, no `BATCH.json` and no shell script was changed.

## Verification

Spotless, Gradle `check` and Qodana do not apply: no Kotlin, Gradle or shell file changed, and `.planning` and `.claude`
are outside the Spotless contract (sections 2 and 3 of the verify-touched-modules skill).

- `mise x -- scripts/lint.sh claude-md link-cycles` on `5b709c07` (Task 1): 2 steps passed ("7 sections equal what generate-claude-md writes (GSD 1.24.0)", "111 dependencies from 189 links between 67 artifacts, no cycle").
- Tracer verify of Task 1 (the three `grep -c` checks for `ExecutableOnPath` and `JDK-6413313` plus the lint above) on `5b709c07`: passed.
- `mise x -- scripts/lint.sh claude-md link-cycles` on the Task 2 content, before `a1a37379`: 2 steps passed (112 dependencies from 190 links, no cycle).
- Task 2 verify greps (`VerifyFormatterBinary`, `REUSE-IgnoreStart`, `ConfigurableFileCollection`, `ComposeVersions`, `SC2016`, `defaults.run.shell` in CONVENTIONS.md; `depName`, `spring-context` in STACK.md; the old intro claim absent) on `a1a37379`: passed.
- `mise x -- npx --yes prettier@3.10.1 --check` on the three new todo files: "All matched files use Prettier code style!" (before the amend; the amend changed only the `created` line).
- `mise x -- scripts/lint.sh` (full) on `4b2f508f`: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial.
- `mise x -- scripts/lint.sh` (full) on `e8c04eed`, the final commit: exit 0, "lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial" (compose step ran and passed).
- Routing table check, the plan's `while read` loop over the 35 routed headings and the NFKC heading, on the SUMMARY: 0 missing; the table has 36 rows.
- Guard, `git diff --name-only 0ecbab22c565afc77f4900b0b19869d244add677 HEAD | grep -cE 'LEARNINGS\.md$|^\.planning/STATE\.md$|\.sh$'` on `e8c04eed`: 0.
- `mise x -- typos` and `mise x -- vale` on this SUMMARY, and a search for non-ASCII characters: no finding.

## Self-Check: PASSED

- Commits `5b709c07`, `a1a37379` and `e8c04eed` are ancestors of HEAD (`git rev-list --count 0ecbab22..HEAD` is 3, the amend of Task 3 replaced `4b2f508f`).
- The three todo files, the four edited codebase map documents and `.claude/CLAUDE.md` exist in HEAD.
