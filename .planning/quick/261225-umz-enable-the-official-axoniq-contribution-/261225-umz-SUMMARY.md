---
phase: quick-261225-umz
plan: 01
subsystem: tooling
tags: [claude-code-plugins, project-skills, upstream, axoniq]

requires: []
provides:
  - "The plugin axoniq-framework-contribution@axoniq, enabled at the unchanged marketplace pin"
  - "ADR-0030 decision that the skill of an upstream project exists before its first patch or pull request"
  - "Project skill contribute-to-axoniq with commands that ran on a throwaway clone of AxonFramework"
  - "Work plan unit UG9 and the retargeted unit U4"
affects: [U4, UG2, UG6, UG7, UG9]

actuals:
  tokens: 7100 # chars/4 over the diff b46bdacd..78574c1f
  tasks: 3
  commits: 3
commits: 3
plan_head_before: b46bdacd9fe9c4271646dee50aba92d086edc381
plan_head_after: 78574c1fcfbc571e5d63e9b61ed9b3c3e60bcb3c

tech-stack:
  added: [axoniq-framework-contribution plugin 1.4.2]
  patterns: ["one project skill contribute-to-<project> per upstream project"]

key-files:
  created:
    - .claude/skills/contribute-to-axoniq/SKILL.md
  modified:
    - .claude/settings.json
    - docs/tooling.md
    - docs/quick-start.md
    - docs/agent-skills-survey.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .planning/codebase/INTEGRATIONS.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/pending/2026-12-20-rename-docs-quick-start-md-to-docs-local-runtime-md.md
    - scripts/doctor.sh
    - .gitignore
    - governance/unmapped-skills.txt
    - .claude/CLAUDE.md

key-decisions:
  - "The Antora error filter selects the Vale severity column, so a warning whose text holds the word error is not listed"
  - "The skill says the formatter leaves some lines over the limit alone, because it did wrap a breakable long Java line"

requirements-completed: [AIDEV-01, AIDEV-03, UPS-03]

coverage:
  - id: D1
    description: "The official contribution plugin is enabled at the unchanged pin and installs"
    requirement: AIDEV-01
    verification:
      - kind: integration
        ref: "real install into a scratch CLAUDE_CONFIG_DIR from a scratch clone, then scripts/doctor.sh"
        status: pass
    human_judgment: false
  - id: D2
    description: "Tooling, quick start, survey, ADR-0014 and integrations agree with the settings"
    requirement: AIDEV-01
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (18 steps, 18 passed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0030 and upstream-contribution hold the rule that the skill of a project comes first"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs --rerun"
        status: pass
    human_judgment: true
    rationale: "Only the author confirms that the decision and the step say what was meant and are clear"
  - id: D4
    description: "The work plan holds UG9, the dependencies of UG2, UG6 and UG7 on it, and the new U4"
    verification:
      - kind: other
        ref: "count gate of task 2: units=79, places with the new count=3, with the new total=3, depending on UG9=3"
        status: pass
    human_judgment: false
  - id: D5
    description: "The skill contribute-to-axoniq, with commands that ran and quotes that match their comments"
    requirement: AIDEV-03
    verification:
      - kind: integration
        ref: "every command block on a clone of AxonFramework at 4cb5d3e673; 8 of 8 quotes compared through gh api"
        status: pass
    human_judgment: true
    rationale: "Only the author confirms that the skill is clear and that its remarks are the ones that matter"
  - id: D6
    description: "The skill is tracked, admitted in ADR-0043, listed as unmapped and in the generated CLAUDE.md"
    requirement: AIDEV-03
    verification:
      - kind: other
        ref: "lint steps claude-tracking, skill-mapping, claude-md, claude-md-citations, link-cycles"
        status: pass
    human_judgment: false

duration: 30min
completed: 2026-12-25
status: complete
---

# Quick Task 261225-umz: Axoniq contribution plugin and skill Summary

The official Axon Framework contribution plugin is enabled at the unchanged pin, ADR-0030 now asks for a skill per
upstream project before its first patch, and `contribute-to-axoniq` is that skill for the AxonIQ repositories.

## Task Commits

1. **Task 1: enable the plugin and update the records** - `238aa6b6` (docs)
2. **Task 2: the skill of an upstream project comes first** - `f8f52dbc` (docs)
3. **Task 3: the skill contribute-to-axoniq** - `78574c1f` (docs)

SUMMARY.md, STATE.md, ROADMAP.md and the PLAN are not committed by this executor.

## Checks

| Check | Output |
| ----- | ------ |
| Full `scripts/lint.sh` on `78574c1f` | `lint summary: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial` (exit 0) |
| Gradle checks on `78574c1f`, check and architecture tasks with `--rerun` | `BUILD SUCCESSFUL in 1m 4s` |
| Link checks (part of the lint) | `link-cycles: 167 dependencies from 290 links between 99 artifacts, no cycle`; `link-anchors: 94 anchor link(s), all resolve` |
| Generated file (part of the lint) | `claude-md: 7 sections equal what generate-claude-md writes (GSD 1.25.0)` |
| Quotes of the skill | `quotes=8 links=8`, then `quote ok` for each of the 8 comment ids |
| Line-length block of the written skill in a fresh clone | `width ok` (the two Java lines, 123 and 121) |
| AxonIQ-only lines left in `upstream-contribution` | `gate ok: 0 AxonIQ-only lines` |
| Task 1 gates | `jq` `true`; `scripts/test-doctor.sh` `443 passed, 0 failed`; settings and tooling agree (`same`); enabled plugins 2 to 3 |
| Task 1 tracer re-run on the committed content | `443 passed, 0 failed`, `lint summary: 6 steps, 6 passed`, `exit 0` |
| Task 2 gates | `units=79`, `newcount=3`, `total=3`, `dependsUG9=3`; lint 4 of 4; `BUILD SUCCESSFUL` |
| Pre-commit hook, all three commits | format, gitleaks, reuse, typos, vale, editorconfig (and shellcheck on task 1) passed |
| `git diff --name-only b016fc60` | the 16 files of `files_modified` and this task's PLAN, nothing else |

Qodana was not run: no Kotlin or Gradle file changed.

## Doctor, both outputs

In this checkout, which has the setting but no installation (the expected state before the merge):

```
warn  claude-plugins: axoniq-framework-contribution@axoniq is enabled in .claude/settings.json but not installed for this clone
      claude plugin install axoniq-framework-contribution@axoniq --scope project (once per clone, in the main checkout)
summary: 13 ok, 5 warn, 1 fail, 1 skip
```

In a scratch clone after a real install into a scratch `CLAUDE_CONFIG_DIR`:

```
ok  claude-plugins: 3 enabled plugins are installed for this clone (axoniq-app-development@axoniq, axoniq-framework-contribution@axoniq, gradle-skills@gradle-skills)
ok  claude-code: 2.1.358 meets the minimum 2.1.324
summary: 14 ok, 4 warn, 1 fail, 1 skip
```

The one failure in both is `gsd`, which is not installed in a worktree or a scratch clone.

## Listing cost of the plugin

`claude plugin details`, version 1.4.2: 4 skills, no agent, hook, MCP or LSP server. Always on about 353 tokens. On
invoke: docs about 2.7k, code about 2.9k, review about 3.7k, pr-comments about 5.9k.

## Every command block of the skill, as run

Clone of the source of the author's pull request at `4cb5d3e673`, merge base `8f1497e83b`, upstream remote `upstream`.

| Block | Placeholders filled | Output |
| ----- | ------------------- | ------ |
| Setup | clone, `upstream` | exit 0, 13 changed files |
| Line length | none | Java 2: `AppendObservingEventStorageEngineTest.java:477: 123`, `:480: 121`. AsciiDoc 6: `events/pages/infrastructure.adoc:92: 125`, `monitoring/pages/event-store.adoc` `:4: 130`, `:10: 130`, `:14: 186`, `:59: 126`, `:60: 214`. Kotlin 0 |
| Line length, planted Kotlin line | none | `.../extensions/kotlin/eventsourcing/EntityModuleExamples.kt:29: 133`; 0 Kotlin hits after the restore |
| Formatter | IDE configuration directory, IDE application | `13 file(s) scanned.`, `13 file(s) formatted.`; diff in 3 files only, blank lines in two `AxonConfig.java` and one reflowed sentence and blank line in `monitoring/pages/index.adoc` |
| Javadoc | `eventsourcing` | exit 0, `LoggingAppendObserver.java:56: warning: use of default constructor, which does not provide a comment`, `1 warning` |
| Samples | none | exit 0, no output |
| Tests | `eventsourcing`, `org/axonframework/eventsourcing` | `Tests run: 825, Failures: 0, Errors: 0, Skipped: 54`, `BUILD SUCCESS` |
| Guide | none | Antora exit 1; two Vale errors, on `implement-command-subscribe-student.html` (`proselint.But`) and `migration/index.html` (`AxonIQ.Headings`), both pages untouched by the branch |

The line-length block gave the same output in bash and zsh, and an independent count with `git blame` gave the same
eight lines. Claims of the prose were reproduced too: `javac` without `target/classes` first failed with 73 errors, and
the formatter probe corrected indentation, spacing, braces, a call chain and two sentences on one line, left imports in
their order and joined an AsciiDoc heading with the list below it.

## Status of the author's working copy

Read only. `git status --short` before and after is the same six ` M` lines
(`events/pages/infrastructure.adoc`, `monitoring/pages/event-store.adoc`, `AppendObserver.java`,
`AppendObservingEventStorageEngine.java`, `LoggingAppendObserver.java`,
`AppendObservingEventStorageEngineTest.java`), and `HEAD` is still `4cb5d3e6739dc1f0d0aa86dd3c9758d2c9422162`.

## ADR-0029 review questions

| Artifact | 1 one purpose | 2 rules written only here | 3 links to owners | 4 name states it |
| -------- | ------------- | ------------------------- | ----------------- | ---------------- |
| `contribute-to-axoniq` | yes | yes, with one overlap below | yes | yes |
| `upstream-contribution` | yes | yes for the AxonIQ lines; the gsd-core paragraph stays until UG9 | yes | yes |
| ADR-0030 | yes | yes: the decision is here, the steps are in the skill | record | yes |

The overlap: the CLA sentence of the new skill says that every pull request plan includes the CLA check, which
`upstream-contribution` states in general form. The plan asked for this wording. The orchestrator cut the sentence to the
fact alone after the merge back (commit `0e07de2e`), so the overlap is gone.

The other changed files are records and inventories that got entries within their existing purpose.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The Antora error filter listed a warning**
- **Found during:** Task 3
- **Issue:** the planned `awk` pattern `/ error /` also matched a warning whose message holds "error cases"
- **Fix:** the filter is `$2 == "error"`; the block of the written skill ran again and lists two errors
- **Commit:** `78574c1f`

**2. [Rule 1 - Bug] The planned claim about the formatter and the line limit was too strong**
- **Found during:** Task 3
- **Issue:** on a probe the formatter wrapped a breakable Java line over the limit, so "misses the line limit" is false
- **Fix:** the skill says that it leaves some lines over the limit alone
- **Commit:** `78574c1f`

**3. [Rule 3 - Blocking] The survey section needed the listing cost before the commit**
- **Found during:** Task 1
- **Issue:** the numbers come from a scratch install that the plan placed after the commit
- **Fix:** one preliminary scratch install before the commit, then the proof from a fresh clone after it
- **Commit:** `238aa6b6`

**4. [Rule 3 - Blocking] Vale spelling error in the survey**
- **Found during:** Task 1
- **Fix:** the sentence names the `org.jspecify` null annotations in a code span
- **Commit:** `238aa6b6`

**Total deviations:** 4 auto-fixed. No scope change.

## Note on the commit trailer

The three commits end with `Co-Authored-By: Claude Opus 5.6`, as the task prompt asked. The harness names Claude
Sonnet 5.6 as the model of this executor session.

## Known Stubs

None. The placeholders in the command blocks of the skill are filled by its reader.

## User Setup Required

One step is left after the merge, for the orchestrating session: in the main checkout run
`claude plugin install axoniq-framework-contribution@axoniq --scope project`, reload the plugins and see
`scripts/doctor.sh` report 3 installed plugins.

## Self-Check: PASSED

- `.claude/skills/contribute-to-axoniq/SKILL.md` exists and is tracked
- `238aa6b6`, `f8f52dbc` and `78574c1f` are ancestors of `HEAD`
- the working tree was clean after the last commit, before this SUMMARY
