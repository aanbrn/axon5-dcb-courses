---
phase: quick-261219-bp9
plan: 01
subsystem: governance
tags: [adr-0029, coupling-cohesion, konsist, architecture-rules, agents]
requires: []
provides:
  - PackageCycleArchitectureTest, a repository-wide rule that no packages of one Kotlin source set import each other in a ring
  - ADR-0029 as the single owner of the coupling and cohesion rules for every artifact, program code and every agent included
  - A trigger for every agent in the Working Rules of .claude/CLAUDE.md and a pointer in AGENTS.md
affects: [docs/adr/0029, docs/adr/0004, AGENTS.md, .claude/CLAUDE.md, docs/tooling.md, .planning/codebase/ARCHITECTURE.md]
key-files:
  created:
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/PackageCycleArchitectureTest.kt
  modified:
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
    - docs/adr/0004-gsd-configuration.md
    - AGENTS.md
    - .claude/CLAUDE.md
    - docs/tooling.md
    - .planning/codebase/ARCHITECTURE.md
key-decisions:
  - "Packages are checked by one Konsist rule in :code-rules, per source set, over imports; Gradle already refuses project rings"
  - "The three review questions stay written only in ADR-0029; every other place cites them"
status: complete
actuals:
  tokens: 60000
  tasks: 3
  commits: 7
commits: 7
plan_head_before: 8bc7686102193b346db234bb120c94779387f02e
plan_head_after: 2962c8484173e94633fca4602b2cc5065bac32f2
---

# Phase quick-261219-bp9 Plan 01: Coupling and cohesion for every agent and for program code Summary

A Konsist rule now fails the build on a ring of packages in any Kotlin source set of backend, tooling and build-logic,
and ADR-0029 plus a two-sentence trigger make every agent, in every kind of work, apply its review questions, program
code included.

## What was done

1. **Task 1 (tracer, TDD).** `PackageCycleArchitectureTest` in the `architectureTest` suite of `:code-rules`. Node =
   (module, source set, package). Edge = an import that names a top-level declaration of the repository, by full name or
   by its longest dotted prefix. Ring = two or more nodes that reach each other. The test has no exclusion, allowlist or
   baseline, proves that its graph is not empty, and carries planted cases: two-package and three-package rings, a
   broken ring, test/fixture/main separation, nested and member imports, library and own-package imports, and a reading
   test over a temporary directory. A failure names every import of a ring with its source set, packages, path and line.
2. **Task 2.** ADR-0029 now owns the rules for program code and for every agent, with a new section "What checks program
   code". ADR-0004 records why `AGENTS.md` carries a pointer to ADR-0029, and `AGENTS.md` carries it.
3. **Task 3.** The Working Rule "Coupling and cohesion" in `.claude/CLAUDE.md` is a two-sentence trigger. Two lines of
   the Reviews section of `docs/tooling.md` are corrected. `.planning/codebase/ARCHITECTURE.md` names the rule, and the
   generated sections of `.claude/CLAUDE.md` were regenerated from it with `generate-claude-md`.

## Decisions for the author

- **D-01 (code rule).** Done as a Konsist test in `:code-rules`, because that module reads every Kotlin source of the
  repository.
- **D-02 (no exceptions).** No exclusion, allowlist or baseline. Measured: 228 Kotlin files (backend 144, tooling 13,
  build-logic 71), 24 (module, source set) pairs, 47 package nodes, 685 edges (backend 666, tooling 0, build-logic 19),
  zero rings.
- **D-03 (ADR-0029 owns the rules).** Done. The three questions are written word for word only there, each with a code
  form.
- **D-04 to D-06 (Codex and the pointers).** `AGENTS.md` points to ADR-0029, ADR-0004 records why, and
  `docs/tooling.md` cites the owners.
- **D-05 (trigger).** Two sentences in `.claude/CLAUDE.md`, outside the generated markers.
- **D-07 (measurement).** Gradle refuses a project ring. Two throwaway projects that depend on each other failed
  `:a:compileJava` with "Circular dependency between the following tasks: :a:compileJava \--- :b:compileJava \---
  :a:compileJava (*)" (Gradle 9.9.4). Written into ADR-0029.
- **D-08 (gates).** Qodana, lint and the module gates pass, see Verification.
- **Why per source set.** Merging the source sets of a module produced 3 false rings (in `architecture-rules`,
  `command-service` and `contracts/kernel`); a test importing main code is not a ring.
- **Why not detekt, Qodana or ArchUnit.** The detekt default config has no cycle rule, the Qodana profile names no cycle
  inspection, and ArchUnit lives only in `:architecture-rules`, which reads compiled backend `main` classes only.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The graph test expected edges from `tooling/`**
- **Found during:** Task 1, GREEN.
- **Issue:** The plan expected import edges from tooling too. Measured: its modules keep each source set in one package
  (12 files in `...coderules`, 1 in `...doctor`), so there are none.
- **Fix:** The graph test requires files from all three roots and edges from `backend/` and `build-logic/` only, with a
  comment that says why.
- **Files modified:** `PackageCycleArchitectureTest.kt`
- **Commit:** 87de9628

**2. [Rule 1 - Bug] Detekt and Qodana findings in the new test**
- **Found during:** Task 1 and the Qodana gate.
- **Issue:** detekt `MagicNumber` on line-number literals; nine Qodana findings (`DestructuringDeclaration`,
  `SameParameterValue`, `CollectionConcatenationToBuildCollection`, `ConvertCallChainIntoSequence`), then two
  inspections that disagreed on one line (`DestructingShortFormNameMismatch` for `_`, `DestructuringDeclaration` for no
  destructuring).
- **Fix:** Derived the line numbers, reshaped the code, and destructured with names that match the properties
  (`path`, `node`, `declarations`, `imports`), asserting `path` too. No suppression.
- **Commits:** 8bc32e98, bc7edd0d, 2962c848 (extra `fix` commits; the Task 3 commit was also amended once to keep the
  phrase "creates, changes or reviews" on one line for its grep check).

### Other differences

- detekt is 2.0.0-alpha.8 in the catalog at this commit, while the plan and the generated CLAUDE.md say alpha.6.
- The measured base includes the new test file (228 files, the plan counted 227 at planning time).

## ADR-0029 review

- **`PackageCycleArchitectureTest.kt`**: one reason to change (the ring rule); depends only on Konsist, Kotest, JUnit and
  the `ArchitectureScopes` scope it reads; its private types sit beside the only code that uses them.
- **ADR-0029, ADR-0004**: ADR-0029 owns the rules, ADR-0004 owns what `AGENTS.md` holds; neither restates the other.
  Records carry no outgoing links that the link check reads.
- **`AGENTS.md`, `.claude/CLAUDE.md`, `docs/tooling.md`**: each cites ADR-0029 and restates no question; the copies guard
  for `with one reason to change?` outside ADR-0029 returns no match.
- **`.planning/codebase/ARCHITECTURE.md`**: names the rule and cites its owner; the generated section follows it.

## Notes for the orchestrator

- The Qodana runs used work directories under `$HOME` named `qodana-261219-bp9.*` (and their `.log` files). They are
  scratch and may be deleted.
- A linked worktree has no `.claude/gsd-core`, so `generate-claude-md` was run by absolute path from the main checkout
  against this worktree. The regenerated diff is only the two map bullets plus the Working Rule.
- No governed path was touched. STATE.md, ROADMAP.md and BATCH.json were not written, and this SUMMARY is not committed.

## Verification

- `./gradlew :code-rules:architectureTest` before the implementation: 41 tests, 5 failed on assertions (RED, 91bdad72).
- `spotlessApply :code-rules:check spotlessCheck`: BUILD SUCCESSFUL (GREEN, 87de9628, and again on 2962c848).
- `./gradlew :code-rules:check :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs
  spotlessCheck --rerun-tasks`: BUILD SUCCESSFUL on 2962c848.
- `scripts/qodana.sh`: 0 problems, exit 0 on 2962c848 (earlier runs: 9 problems on 4e52c230, 1 on 8bc32e98, 1 on
  bc7edd0d, all fixed at their cause).
- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed, on 2962c848 (includes `link-cycles`, `claude-md`,
  `shell-tests`).
- Grep checks of the plan (phrase counts, removed sentences, copies guard): all as specified.

## Self-Check: PASSED

All created and modified files exist, and the seven commits are ancestors of HEAD (2962c848).
