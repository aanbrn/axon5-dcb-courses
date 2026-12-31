---
created: 2026-12-20T12:00:00.000Z
title: Trim docs/tooling.md to tool reference and person how-tos
area: docs
severity: minor
files:
  - docs/tooling.md:14-16
  - docs/tooling.md:141-145
  - docs/tooling.md:150-151
  - docs/tooling.md:181-184
  - docs/tooling.md:211-213
  - docs/tooling.md:271-294
  - docs/tooling.md:316-326
  - docs/tooling.md:563-569
  - docs/tooling.md:615-630
  - docs/tooling.md:731-778
  - docs/tooling.md:780-837
  - docs/tooling.md:992-1018
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md:240
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md:252
  - .github/CONTRIBUTING.md:40
completed: 2026-12-31
status: completed
---

## Problem

About half of the 1018 lines of `docs/tooling.md` are explanations, rules no ADR owns, verdict records and design notes
about other files (`:780-804`, `:806-837`, `:992-998`, `:1010-1018`), and the name "Tooling" states none of that
(questions 1 and 4 of ADR-0029). Several sections copy their owners (question 2):

- `:141-145` copies the KDoc of `DetektCompilerErrorGate.kt:20-27`; `:316-326` the usage header of
  `scripts/lint.sh:8-19`; `:14-16` the worktree hook hint of `orchestrate-gsd/SKILL.md:70`; `:271-294` restate ADR-0018
  and ADR-0035.
- `:150-151` and `:181-184` are an agent debug procedure (it belongs in the pre-commit verification skill); `:563-569`
  doctor's worktree detail; `:615-630` how the agent picks a review (it belongs to the orchestration skills, citing
  ADR-0030); `:211-213` a vetting rule that ADR-0014 owns.
- `:731-778` holds the review criteria of vendored skills, which ADR-0014 names this page as owner of
  (`docs/adr/0014-...md:240`, `:252`); `:999-1009` branch protection notes that ADR-0037 and the header of
  `scripts/github-settings.sh` own.

And `:992` and `:1010` name `.github/SECURITY.md` and `.github/CONTRIBUTING.md` while both link back
(`.github/CONTRIBUTING.md:40`), a two-way link (question 3). ADR-0029 audit T-24.

## Solution

The author decided on 2026-12-20: first trim the page to one page of tool reference and person how-tos; split it into
Getting started, Tool reference and Reviews pages only if kinds still mix after the trim. Move each copied or foreign
section to the owner named above (procedures into skills, rules into ADRs, as ADR-0048 says); the survey and verdict
tables become records under ADR-0014 More Information; move the vendored-skill review criteria back into ADR-0014 or the
`update-dependencies` skill; drop the tooling side of the SECURITY and CONTRIBUTING links. In the note at `:1016-1018` drop only the
statement that the guide restates the rules (quick task 261230-pv2 ended that), and keep the duty that no other file
holds: a change to the required contexts, the template or the label rule updates the guide in the same pull request.

Depends on "Make an ADR-0046 amendment the owner of the Renovate rebase rule", "Make ADR-0029 Confirmation the only text
of the review trigger", "Give the shell-test isolation rule one owner and a named step", "Make docs/tooling.md the one
owner of the install-and-build steps", "Give the latin-script lint step one owner for its allowlist rules" and "Make
.planning/config.json the one owner of the Codex model settings", each of which removes one section first. Verification:
`./gradlew checkToolingInventory`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); every moved rule found once
with `git grep`. Size L.

## Outcome

Closed in quick task 261231-dwo on 2026-12-31.

- `docs/tooling.md` went from 1001 to 380 lines. It holds the tool tables, how to install, run and update the tools, and
  how a person starts the processes of the agent. It stays one page, because only the two kinds that ADR-0048 allows
  remain.
- ADR-0014 now holds the review criteria and, as records, the tables of both surveys. A later verdict goes to
  `docs/agent-skills-survey.md`. ADR-0035 holds the decision and the known causes of the compiler-error gate, and the
  message of the gate names that record. The vetting rule for planned tools went to `orchestrate-gsd`, because ADR-0014
  does not cover tools.
- Notes about a file went into that file, and the duty to update the contributing guide into ADR-0048. Most of the other
  texts already stood at their owners. The plan maps every section and names its owner.
- The page no longer names `.github/SECURITY.md` or `.github/CONTRIBUTING.md`, so the two-way link is gone.
- Getting started gained the install command of Claude Code and the step `gh auth login`.
