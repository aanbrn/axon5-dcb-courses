---
phase: quick-261219-gtm
plan: 01
subsystem: docs
tags: [adr, skills, gsd-configuration, adr-0048]
requires: []
provides:
  - "orchestrate-gsd section 'Changing the GSD configuration' with the five steps of a configuration change"
  - "ADR-0004 without step-by-step procedure, with the decisions in the policy decision and a line for people"
affects: [docs/adr/0004-gsd-configuration.md, .claude/skills/orchestrate-gsd/SKILL.md, .claude/CLAUDE.md]
actuals:
  tokens: 2600
  tasks: 2
  commits: 1
plan_head_before: e300a32a692aefda5ec88c806e3312dda25f249a
plan_head_after: 38245cc4e47c1e6cefccc2e8c4f4755d1ca7a3b5
tech-stack:
  added: []
  patterns: ["ADR holds the decision, a skill holds the procedure (ADR-0048)"]
key-files:
  created: []
  modified:
    - docs/adr/0004-gsd-configuration.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/CLAUDE.md
key-decisions:
  - "The three procedure pieces of ADR-0004 moved to one skill section; every decision they held stands in the policy decision"
requirements-completed: []
duration: 25min
completed: 2026-12-19
status: complete
---

# Quick 261219-gtm: Move the GSD configuration-change steps out of ADR-0004 Summary

**The numbered steps of a GSD configuration change left ADR-0004 for a new section of the orchestrate-gsd skill, whose description now names the trigger, while the ADR keeps the decisions, one line for people and a dated update note.**

## Sorting of ADR-0004

Line ranges are those of the base `e300a32a`.

| Piece | Lines | Kind | Outcome |
|---|---|---|---|
| "Changing the configuration deliberately", steps 1 to 4 | 118-131 | agent procedure | moved to the skill, section `## Changing the GSD configuration`: ADR steps 1 and 2 became skill step 1, ADR step 3 became skill step 4, ADR step 4 became skill step 2; skill steps 3 and 5 come from the runtime-key paragraph and the mapper clause |
| Same section, paragraph on runtime keys | 133-136 | decision | folded into the policy decision as the runtime-key bullet |
| Same section, ask rules, label and ADR-0003 point | 120-130 | explanation of the controls | folded into the policy decision as the governed-path bullet |
| Mapper decision, "How it reaches the agent" | 413-416 | explanation plus one command clause | clause dropped, explanation and the update-review pointer kept |
| "Recording later keys" | 533-537 | procedure around a decision | decision and example keys folded into the policy decision (reason bullet), steps in the skill (step 2) |
| Everything else (context, options, other decisions, consequences, notes, When to revisit) | rest | decision, explanation, record | unchanged; one update note added |

## Decisions for the author

- D-01 sorting: applied as in the table above.
- D-02 decisions as three bullets in the policy decision, procedure as one skill section after "Changes to GitHub or a third-party service": applied.
- D-03 skill description gains "when the GSD configuration in .planning/config.json changes"; `.claude/CLAUDE.md` regenerated with the pinned generator: only the orchestrate-gsd row changed.
- D-04 line for people at the end of the policy decision, naming "the orchestrate GSD skill" in plain words: applied.
- D-05 `checkGsdConfigPolicy` failure message: unchanged, it names no moved section.
- D-06 empty `depends_on`: the executor worked from the base with the changes of 261219-gtk and 261219-gtl and kept them.
- D-07 SUMMARY left uncommitted for the orchestrator.

## ADR-0029 review (findings only)

- ADR-0004: one purpose, the GSD configuration decisions (yes). Every rule written once, controls cited to AIDEV-08, ADR-0015, ADR-0001 and ADR-0003 (yes). Links only to owners, the skill named in plain words with no link form (yes).
- orchestrate-gsd skill: the new section fits the purpose of refining GSD workflows (yes). It restates no rule of ADR-0004, ADR-0015, ADR-0001, ADR-0003 or the ADR template, and cites them in plain text (yes).
- `.claude/CLAUDE.md` row: owned by the skill description through ADR-0028, regenerated, not edited by hand (yes).
- `checkGsdConfigPolicy` message: unchanged (D-05).

## Deviations from Plan

- **Co-author trailer.** The plan names `Claude Opus 5.5`; the batch brief and the system attribution name `Claude Sonnet 5.5`, so the commit carries `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.
- **Generator path.** The worktree holds no `.claude/gsd-core/bin/gsd-tools.cjs`, so the plan's fallback applied: the same path under the main checkout root, run under `env -i` with `PATH`, `HOME` and an empty `GSD_HOME`.
- **Policy bullet placement.** The existing sentence on D-14 was followed by one bullet list; the three new bullets continue that list rather than start a second one.
- **Pointers to `docs/tooling.md`.** No pointer needed adapting: the mapper decision already cites the `update-dependencies` skill (sibling item 261219-gtl), and it stays as it stands.

## Notes for the orchestrator

- ADR-0004 still points to the "Reviews" section of `docs/tooling.md` in the Codex decision (sibling 261219-gtk owns it); not touched here.
- ADR-0048's interim consequence that lists ADR-0004 is a record and stays as written.
- The glued regression-gate paragraph inside the Timeouts list of the gates decision is a formatting defect outside this item; reported for a todo, not fixed.
- The pending todo "Move agent procedures from the docs into skills" is not closed by this item.
- The author should read the new skill section, its description and the policy decision of ADR-0004 with the review question of ADR-0029 before the merge (ADR-0043).
- The sweep found no tracked artifact outside the records that names a removed section or the old sync command form.

## Verification

| Command | Result | Commit |
|---|---|---|
| grep gates of Task 1 (removed headings 0, `gsd-tools effort` 0, policy-decision decisions 2, skill mentions 2, new section 1, `effort sync --apply` 1, description trigger 1) | pass | working tree before 38245cc4 |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | working tree identical to 38245cc4 |
| sweep `git grep` for the removed headings and command | no match (exit 1) | 38245cc4 |
| `git diff --name-only e300a32a HEAD` | only `.claude/CLAUDE.md`, `.claude/skills/orchestrate-gsd/SKILL.md`, `docs/adr/0004-gsd-configuration.md` | 38245cc4 |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial (claude-md, link-cycles, shell-tests included) | 38245cc4 |
| pre-commit hook (format, gitleaks, reuse, typos, vale, editorconfig) | pass | 38245cc4 |

No Kotlin or Gradle file changed, so Qodana did not run.

## Self-Check: PASSED
