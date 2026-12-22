---
phase: quick-261222-f6g
plan: 01
subsystem: docs
tags: [claude-md, working-rules, adr-0029]
requires: []
provides:
  - "Simplest first working rule bounded by every other rule of the repository"
affects: [.claude/CLAUDE.md]
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified: [.claude/CLAUDE.md]
key-decisions:
  - "The Simplest first bullet holds the wording the author approved on 2026-12-22, word for word, wrapped at 120 columns"
requirements-completed: [AIDEV-03]
duration: 20min
completed: 2026-12-22
status: complete
commits: 1
plan_head_before: e8b00e39aa47f737cbeb10e64add505071e5e03b
plan_head_after: b340ed1e37cb2a294a4ecf557e6dee6ee78006f5
actuals:
  tokens: 400
  tasks: 1
  commits: 1
---

# Phase quick-261222-f6g Plan 01: Bound the Simplest first rule Summary

The Simplest first bullet of `.claude/CLAUDE.md` now compares a change, a plan or a text with the smallest one that fully
meets the goal and every other rule of the repository, the coupling and cohesion rule of ADR-0029 included, and never
cuts a split that gives each artifact one purpose.

## Change

Commit `b340ed1e` (`docs(quick-261222-f6g): bound the Simplest first rule by every other rule of the repository`),
4 lines added, 2 removed, only in the bullet and outside every GSD marker. `.claude/CLAUDE.md` was edited with the Edit
tool and not regenerated.

Old bullet (lines 525-527):

```text
- **Simplest first.** Before showing a change, a plan or a text, compare it with the smallest one that fully meets the
  goal. Every piece beyond it needs a failure a user would actually meet; otherwise cut it. Never cut what the goal
  needs: a case a user meets, a test of promised behaviour, or a check that guards a real failure.
```

New bullet (lines 525-529):

```text
- **Simplest first.** Before showing a change, a plan or a text, compare it with the smallest one that fully meets the
  goal and every other rule of the repository, the coupling and cohesion rule of ADR-0029 included. Every piece beyond
  it needs a failure a user would actually meet; otherwise cut it. Never cut what the goal or a rule needs: a case a
  user meets, a test of promised behaviour, a check that guards a real failure, or a split that gives each artifact one
  purpose.
```

Line lengths are 118, 118, 116, 119 and 10, as the plan predicted.

Reason: in quick task 261222-d53 the orchestrator applied the rule to prefer renaming `ship-pull-request` over splitting
it. That met the task but left two purposes in one skill, which questions 1, 3 and 4 of ADR-0029 reject. The author asked
on 2026-12-22 that the rule say that the simplest option must still meet every other rule, and approved the wording the
same day.

## Owner and restatement check

`git grep -n -i -e 'simplest[ -]first' -e 'smallest one that fully meets'` over the tracked scope outside the record
class and history files printed exactly one line:

```text
.claude/CLAUDE.md:525:- **Simplest first.** Before showing a change, a plan or a text, compare it with the smallest one that fully meets the
```

So the rule has one owner. Owners of the other rules the task touched: low coupling and high cohesion and its review
questions, ADR-0029 (cited, unchanged); generated text of `.claude/CLAUDE.md`, ADR-0028 and the `claude-md` step
(untouched); no skill cites a rule of `.claude/CLAUDE.md`, ADR-0029 and the `claude-md-citations` step; what runs before
a commit, the `verify-before-commit` skill.

## ADR-0029 review

Purpose of `.claude/CLAUDE.md`: the standing instructions every agent session loads, partly generated project context
and partly hand-written rules.

For the changed bullet alone, all four questions are "yes": one purpose, written only here, one plain-text citation of
the owner (ADR-0029) with no link back, and a name (`Simplest first`) that states the rule.

Questions for the whole file:

1. One purpose with one reason to change: no. The file mixes the generated map sections, Decision Precedence, Build
   Rules and Working Rules, which change for different reasons. The shape is fixed by the GSD generator (ADR-0028). Not
   fixed here. No pending todo covers the mix as a whole; the todo
   `.planning/todos/pending/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md` covers the
   related section-map duplication.
2. Every rule written only here: no. Decision Precedence restates Key Decisions that `.planning/PROJECT.md` and the ADRs
   own (for example `:478` "Container images come from Cloud Native Buildpacks (CICD-02, ADR-0008)"), and the Build
   Rules fixture bullet repeats the generated "Test fixtures hold only test helpers (ADR-0010)" line. Covered by
   `.planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md`. Not caused by
   this change.
3. Every link points to the owner, none points back: no. The Worktree procedures bullet routes to the Orchestrate GSD
   skill while that skill uses CLAUDE.md rules, a plain-text two-way link. Covered by the same todo. Not caused by this
   change.
4. The name states the one purpose: yes. `CLAUDE.md` is the file name that Claude Code loads, and the section and bullet
   names state their subjects.

No "no" was caused by this change, so nothing was fixed here.

## Verification

All on commit `b340ed1e`, with `.claude/CLAUDE.md` clean (`git status --porcelain` printed nothing).

- Bullet gate (joined bullet equals the approved wording, 5 lines, none over 120 columns): printed `OK`.
- `git merge-base HEAD origin/main`: `7b724e62b74ee10541bd03e99894a4420f877a33`.
- `git diff --name-only origin/main...HEAD` outside the quick task directory: one line, `.claude/CLAUDE.md`.
- `git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md`: `4	2	.claude/CLAUDE.md`.
- `git status --porcelain -- .claude/CLAUDE.md`: 0 lines.
- Restatement check: 1 line, `.claude/CLAUDE.md:525:`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL in 5s`.
- `mise x -- scripts/lint.sh`: exit 0, `lint summary: 17 steps, 17 passed, 0 failed, 0 skipped, 0 partial`
  (`shell-tests` 330 s). No local fallback or partial notice was printed. The pre-commit hook also passed (format,
  gitleaks, reuse, typos, vale, editorconfig).

Qodana and the architecture suites did not run: no Kotlin, Gradle or architecture-scope file changed.

## Deviations from Plan

None - plan executed exactly as written.

## Known Stubs

None.

## Notes for the orchestrator

- `.planning/STATE.md`, the PLAN and this SUMMARY are left for the docs commit.
- No governed path changed, so no `governance-approved` label is needed.
- `.claude/CLAUDE.md` was not regenerated.

## Self-Check: PASSED

- FOUND: `.claude/CLAUDE.md` (changed bullet at line 525)
- FOUND: commit `b340ed1e` (ancestor of HEAD)
