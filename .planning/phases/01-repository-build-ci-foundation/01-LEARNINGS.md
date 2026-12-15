---
phase: 1
phase_name: "Repository, Build & CI Foundation"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 7
  lessons: 12
  patterns: 28
  surprises: 6
missing_artifacts: []
---

# Phase 1 Learnings: Repository, Build & CI Foundation

This file keeps only the learnings that would change a future plan and that no owner records yet (criterion approved by
the author on 2026-12-14). Learnings already recorded by an owner (an ADR, `.claude/CLAUDE.md`, a skill,
`.planning/codebase/`, `docs/`), history and superseded items were removed; the full extraction is commit 74ee40ad. A
**Route to:** line names the owner that should take the item over. The interim retrospective is in
`.planning/RETROSPECTIVE.md`.

## Lessons

### Governing a path has a friction cost that must be named in advance

Newly governed root build files mean every later edit (for example adding a module to `settings.gradle.kts` in Phase 2)
needs the label and prompts the agent; Renovate Gradle wrapper PRs are manual merges since the jar is not a version-only
diff (D-12 already). Governing `.mise/locks/**` and a future root `package.json` add similar friction.

**Context:** Widening the governed list in plans 01-17 and 01-19. **Source:** 01-17-PLAN.md, 01-17-SUMMARY.md,
01-19-SUMMARY.md

---

**Route to:** governance/governed-paths.txt (header, Boundary rule)

### A STOP rule in the plan caught plan errors instead of letting the executor improvise

The plan told the executor to stop and report on unexpected RED outcomes, and execution used it three times. The
corrections (`88af1c0`, `039551a`) went through the orchestrator, not executor deviations.

**Context:** Plan 01-21 execution. **Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### GSD hooks fail in Claude Code sessions started inside a git worktree

The hooks are registered in the main checkout's `.claude/settings.local.json` as
`"$CLAUDE_PROJECT_DIR"/.claude/hooks/...`, but `$CLAUDE_PROJECT_DIR` points to the worktree, where the gitignored,
locally installed `.claude/hooks/` does not exist; every GSD session run from a phase worktree therefore ran without the
GSD guards. Options: install GSD locally in each worktree, or register the hooks with absolute paths.

**Context:** Deferred follow-up from UAT test 3, carried as a tooling blocker in STATE.md. **Source:** 01-UAT.md,
STATE.md

---

## Patterns

### Tracer first, then TDD for the remaining work

Each plan starts with a tracer task that proves the thinnest end-to-end path (policy check, plugin, wiring, tests),
re-runs its automated verify after the commit, and only then expands; the remaining checks are written test-first (RED
commit with failing tests, GREEN commit). When a plan must start with a mandatory gate (package legitimacy), the tracer
is the next task.

**When to use:** Plans that plug a new layer into the build or add several checks behind one new plugin or workflow.
**Source:** 01-01-SUMMARY.md, 01-02-SUMMARY.md, 01-03-PLAN.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-07-SUMMARY.md,
01-09-SUMMARY.md, 01-10-SUMMARY.md

---

### Guard-mutation acceptance criteria

Acceptance greps carry `[HEAD=... EXPECT=...]` annotations and the base commit, and some include a "GUARD MUTATION"
(writing a GAV literal in `platform/build.gradle.kts`, adding a java/node entry to `mise.toml`) so the check is shown to
bite. Later plans also pin what must not change: the original ten governed entries, the `Bash(*config-set*)` rule, the
WR-02 deferral, the ADR-0001 section count, the governance trigger and the `GradleFixture` function count.

**When to use:** Acceptance criteria that forbid something or must keep something unchanged. **Source:** 01-01-PLAN.md,
01-02-PLAN.md, 01-03-PLAN.md, 01-04-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md, 01-21-PLAN.md

---

### TDD with real RED evidence for custom runners

RED is run against the unchanged code and documented from the real output with a semantic assessment (failures on
planned assertions, not setup), because the bash runners print `ok -`/`FAIL -` and emit no TAP or JUnit, so the
`tdd-red-evidence` classifier has no adapter. Example: R1 against the unchanged script gave 80 passed, 1 failed (exit 0
and "no governed file is touched"); R8 and R9 failed against the status-only reading (89 passed, 2 failed); GREEN gave
91 passed. Cases already passing because an earlier task delivered them are expected and noted.

**When to use:** Test-first work with bash test harnesses. **Source:** 01-15-SUMMARY.md, 01-16-SUMMARY.md,
01-18-PLAN.md, 01-18-SUMMARY.md

---

## Surprises

### Spotless hashes the native executable at configuration-cache store time

A nonexistent placeholder path for a missing taplo failed with
`File signature can only be created for existing regular files` before the hint task could run.

**Impact:** The placeholder had to be an existing file, and the check had to be a separate task. **Source:**
01-05-SUMMARY.md

---
