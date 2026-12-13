---
phase: quick-261213-sp9
plan: 01
subsystem: governance-lint
tags: [claude-md, gsd, lint, ci, shell-tests, renovate]

requires:
  - phase: quick-261213-sp9
    provides: the plan of part A and the locked decisions QD-1 to QD-10
provides:
  - ".claude/CLAUDE.md regenerated from its current sources, with a reduced Decision Precedence section"
  - "the claude-md step of scripts/lint.sh, with fixture cases in scripts/test-lint.sh"
  - "a Lint job step that fetches the pinned GSD, checked against the real workflow by scripts/test-lint.sh"
  - "documentation of the step, the fetch and the regeneration in docs/tooling.md and in the Renovate note of the GSD pin"
  - "the stale-file note in UP-0027"
affects: [quick-261213-sp9 part B (deny hook, ADR-0028, Working Rules rule, remaining upstream records)]

actuals:
  tokens: 35000
  tasks: 3
  commits: 3
plan_head_before: 1640a7ff05f4af40b1a0d76c0ba86eb18d6ecf4c
plan_head_after: feaa766dd6bfb5621d62e587a046c4700d9e6b71

tech-stack:
  added: []
  patterns:
    - "claude-md lint step: regenerate into a temporary copy with env -i, compare managed sections by name, fail closed"
    - "CI fetch of one pinned npm tarball with npm pack --ignore-scripts, unpacked into an ignored directory"

key-files:
  created: []
  modified:
    - .claude/CLAUDE.md
    - scripts/lint.sh
    - scripts/test-lint.sh
    - .github/workflows/ci.yml
    - docs/tooling.md
    - renovate.json5
    - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
    - _typos.toml
    - REUSE.toml

key-decisions:
  - "Strict gate on the generated CLAUDE.md sections: any difference fails, no allowlist of expected drift (QD-1, QD-5)"
  - "The Lint job fetches the pinned GSD with npm pack --ignore-scripts and unpacks only package/gsd-core (PD-1)"
  - "The step uses the main checkout's GSD in a linked worktree and proves the generator's identity against governance/gsd-version (PD-2)"
  - "Developer Profile is compared with GSD's placeholder, never with a generated profile (PD-4)"

requirements-completed: [AIDEV-03, AIDEV-07, CICD-08, UPS-01]

coverage:
  - id: D1
    description: ".claude/CLAUDE.md holds the output of a plain generate-claude-md run in every managed section; the text outside the markers is unchanged apart from the reduced Decision Precedence section; no secret or personal data"
    requirement: "AIDEV-03"
    verification:
      - kind: other
        ref: "grep -c '^<!-- GSD:stack-start source:codebase/STACK.md -->$' .claude/CLAUDE.md (1); sha256 of the lines outside the markers and outside Decision Precedence equals 3627823f...; gitleaks dir: no leaks"
        status: pass
    human_judgment: false
  - id: D2
    description: "scripts/lint.sh claude-md regenerates into a temporary copy and fails, with section, diff and destination, on every drift and fail-closed case"
    requirement: "CICD-08"
    verification:
      - kind: integration
        ref: "mise x -- bash scripts/test-lint.sh (342 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The CI Lint job fetches the pinned GSD before the lint run; docs, Renovate note and UP-0027 describe the new state"
    requirement: "AIDEV-07"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (13 steps, 13 passed, 0 skipped); mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkToolingInventory --console=plain"
        status: pass
    human_judgment: true
    rationale: "The fetch step runs on a GitHub runner for the first time in the pull request; only the workflow wiring and a local replay of the same commands (npm pack, tar, jq, runtime-identity) were run here"

duration: 46min
completed: 2026-12-13
status: complete
---

# Phase quick-261213-sp9 Plan 01: Part A of the CLAUDE.md managed-section gate Summary

**A strict `claude-md` lint step (regenerate with the pinned GSD into a temporary copy, fail on any managed-section difference) with a Lint job fetch of the pinned `@opengsd/gsd-core`, on top of a regenerated `.claude/CLAUDE.md`**

## Performance

- **Duration:** 46 min
- **Started:** 2026-12-13T14:24:01Z
- **Completed:** 2026-12-13T15:11Z
- **Tasks:** 3
- **Files modified:** 9

## Accomplishments

- `.claude/CLAUDE.md` is regenerated with a plain `generate-claude-md` run ("Generated 6/6 sections", no fallback). The
  stack section now comes from `.planning/codebase/STACK.md`, conventions and architecture from the codebase map. The
  text outside the markers is unchanged apart from the Decision Precedence section.
- `mise x -- scripts/lint.sh claude-md` fails on any difference of a managed section (body or start marker), naming the
  section, printing a `diff -u` and saying where the text belongs, and fails closed on a missing source, a failing,
  missing or foreign generator, malformed markers and an untracked skill. A live run in this agent worktree used the main
  checkout's GSD (notice printed) and passed with 7 sections equal; a manual edit of the stack section failed it with the
  expected output, and the file was restored from git.
- The Lint job has a step "Fetch the pinned GSD for the claude-md check" between the mise action and the lint runs;
  `scripts/test-lint.sh` checks it against the real workflow (position, pin read, plain-version check, `npm pack
  --ignore-scripts`, extraction into `.claude`, `VERSION` from the tarball, no env, token or expression).
- `docs/tooling.md` (Lint, GSD updates, Adding a project skill), the Renovate note of the GSD pin and UP-0027 describe
  the gate, the fetch and the regeneration.

## Task Commits

1. **Task 1: Regenerate CLAUDE.md and reduce Decision Precedence** - `e510eb8a` (docs)
2. **Task 2: claude-md lint step and its fixture cases** - `bc7a6e58` (ci)
3. **Task 3: CI fetch step, documentation, Renovate note, UP-0027** - `feaa766d` (ci)

**Plan metadata:** left to the orchestrator (this SUMMARY, STATE.md and the docs commit).

## Files Created/Modified

- `.claude/CLAUDE.md` - regenerated managed sections, reduced Decision Precedence
- `scripts/lint.sh` - `claude-md` step, helpers and header text (governed)
- `scripts/test-lint.sh` - fake `node`, new fixture, about 100 new cases, fetch-step wiring checks
- `.github/workflows/ci.yml` - fetch step in the Lint job (governed)
- `docs/tooling.md` - Lint, GSD updates and Adding a project skill
- `renovate.json5` - regeneration in the `prBodyNotes` of the GSD pin rule (governed)
- `_typos.toml` - dropped the pattern only the old research stack table matched (governed)
- `REUSE.toml` - annotation for `.claude/CLAUDE.md` (governed, see deviations)
- `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md` - stale-file note

## Decisions Made

- The measured planning findings held: a plain run changes stack, conventions and architecture and leaves project,
  skills, workflow and profile identical; the packaged tarball's `gsd-tools.cjs` writes the same output as the installed
  one (checked here with a local replay of the fetch step: `runtime-identity` reports 1.24.0 and `profile-output.cjs` is
  byte-identical).
- The generator's Markdown normaliser is scoped by the prior file: it rewrites only the lines whose source changed and
  keeps the rest byte for byte. Regenerating the committed file in place is a fixed point (verified), and a regeneration
  of a hand-edited file can show blank-line noise next to the changed lines in the step's diff. `docs/tooling.md` says
  to regenerate in place, never from a fresh file.
- **Decision Precedence check (PD-11, QD-2), confirmed with grep against the regenerated Technology Stack section.**
  Dropped as stated there: the ktfmt bullet (ktfmt 0.65 through Spotless), the JDK from `.java-version` and Node.js
  from `.nvmrc` clauses, and the TypeID part of the entity-ID bullet (stated as "TypeID entity IDs"). Kept as not
  stated: Cloud Native Buildpacks (verbatim), pnpm from `packageManager` plus the version catalog via `:platform` (the
  stack line about `platform/build.gradle.kts` is cut off and only says it imports BOMs), no MapStruct or other mapping
  generators and no kapt, release-please and one branch per phase with squash merges (verbatim). Because the
  `:platform` clause stays, `.claude/skills/dependency-conflict-resolver/SKILL.md` keeps its citation and was not
  changed. `_typos.toml` lost the `-Pagent` pattern after `git grep` showed it matched only `_typos.toml`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] REUSE rejected the regenerated `.claude/CLAUDE.md`**
- **Found during:** Task 1 (the first commit attempt failed in the `reuse` pre-commit job)
- **Issue:** The generated Conventions section quotes the SPDX header line of Kotlin files from
  `.planning/codebase/CONVENTIONS.md`. REUSE parsed the quotation as a licence tag ("invalid SPDX License Expression")
  and the commit hook and the Lint job's `reuse` step would fail. Changing the generated text is excluded by QD-1.
- **Fix:** Added an `override` annotation for `.claude/CLAUDE.md` to `REUSE.toml`, the same device the file already
  uses for `.planning/**` for the same reason, with a comment saying why.
- **Files modified:** `REUSE.toml` (governed, not in the plan's list of governed files)
- **Verification:** `mise x -- reuse lint` compliant; full `scripts/lint.sh` passed
- **Committed in:** `e510eb8a`

**2. [Rule 1 - Bug] shellcheck SC2016 on the new code**
- **Found during:** Task 2 (`scripts/lint.sh shellcheck`)
- **Issue:** The awk program in a single-quoted variable and a sed script `'$a\...'` in the test were reported as
  SC2016; suppressions are forbidden.
- **Fix:** The awk program is written by a function from a quoted heredoc into a file in the step's temporary directory
  and run with `awk -f`; the test's sed script appends after the last hand line instead of using `$a`.
- **Files modified:** `scripts/lint.sh`, `scripts/test-lint.sh`
- **Committed in:** `bc7a6e58`

**3. [Rule 1 - Bug] `mktemp -d` ignores TMPDIR on macOS**
- **Found during:** Task 2 (the isolation case saw `GSD_HOME` outside the case's `tmp` directory)
- **Issue:** A `mktemp -d` without a template does not honour `TMPDIR` on macOS, so the temporary directory was
  outside the case directory and "no temporary file is left" was vacuously true.
- **Fix:** The step uses `mktemp -d "${TMPDIR:-/tmp}/claude-md.XXXXXX"`; the assertions are now real.
- **Files modified:** `scripts/lint.sh`
- **Committed in:** `bc7a6e58`

**4. [Plan wording] Task 3 verify count**
- The check `awk ... | grep -c 'npm pack --ignore-scripts'` expects exactly 1; the explaining comment above the step
  contained the same words, so the comment now says "`npm pack` with `--ignore-scripts`".
- **Committed in:** `feaa766d`

**TDD note (Task 2, `tdd="true"`).** The plan says to commit once. The cases were written first and run against the
script without the step: 102 of 332 assertions failed (RED), then 332 passed after the step (GREEN); a single commit
holds both, as the plan prescribes.

---

**Total deviations:** 3 auto-fixed (1 blocking, 2 bugs) plus 1 wording adjustment
**Impact on plan:** All necessary; no scope creep. The REUSE.toml change adds one governed file to the review.

## Issues Encountered

- The shell-tests step takes about five minutes (the whole `scripts/**/test-*.sh` set), so lint runs were done in the
  background.
- The first full gate for the Lint-job fetch can only happen on a GitHub runner. A local replay of the same commands
  (`npm pack --ignore-scripts`, `tar`, `jq -j`, `runtime-identity`, `generate-claude-md`) produced the expected output.

## Verification

Commit `feaa766d` unless noted (every command from the checkout root through `mise x --`):

- `mise x -- scripts/lint.sh` - 13 steps, 13 passed, 0 failed, 0 skipped, 0 partial (claude-md used the main checkout's
  GSD 1.24.0, 7 sections equal)
- `mise x -- bash scripts/test-lint.sh` - 342 passed, 0 failed
- `mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkToolingInventory --console=plain` - BUILD SUCCESSFUL
- `mise x -- gitleaks dir --no-banner --redact .claude/CLAUDE.md` - no leaks (on `e510eb8a`, file unchanged since)
- `mise x -- reuse lint` - compliant (on `e510eb8a`)
- Task 1 and 3 `<automated>` checks run with their recorded expectations (stack marker 1, fallback text 0,
  `research/STACK` 0, ktfmt in Decision Precedence 0, kept override bullets 4, outside-text sha256 equal to the
  recorded value, no e-mail or home path, `-Pagent` in `_typos.toml` 0, ci.yml `npm pack --ignore-scripts` 1,
  `` `claude-md` `` in docs 7, `generate-claude-md` in docs 5 and in `renovate.json5` 1, "take only the lines between"
  0, "regenerated by hand" in UP-0027 1)
- Qodana and the architecture suites did not run: no Kotlin, Gradle or `docs/adr/` file changed.

## For the orchestrator

- **Governed files of the plan's commits (for the governed-diff review):** `.github/workflows/ci.yml`, `_typos.toml`,
  `renovate.json5`, `scripts/lint.sh`, and, from deviation 1, `REUSE.toml`. All were edited with the Edit tool.
- **The GSD installation is not tracked** (`.gitignore` ignores `/.claude/*` with named exceptions; only
  `governance/gsd-version` is committed). PD-1 closes it for CI with the fetch step (`npm pack --ignore-scripts`,
  extraction of `package/gsd-core` only, `VERSION` from the tarball's `package.json`). PD-2 closes it for linked
  worktrees: the step uses the main checkout's installation, proves it with `runtime-identity` against the pin and
  prints a notice.
- **Part B must follow on the same branch before the pull request merges** (see "Deferred to part B" in the plan): the
  deny hook, the Working Rules bullet, ADR-0028, the remaining upstream records (UP-0022, UP-0023, UP-0024, UP-0025,
  UP-0027 Workaround, UP-0034) and the hook sentence in docs/tooling.md. Between the parts, those records still cite the
  decision of 2026-12-05.
- **STATE.md decision line for the docs commit, next to the Phase 01 GSD decisions:** "2026-12-13: strict gate on the
  generated CLAUDE.md sections. `scripts/lint.sh claude-md` regenerates with the pinned GSD into a temporary copy and
  fails on any difference of a managed section, with no allowlist; the Lint job fetches the pinned GSD with
  `npm pack --ignore-scripts`; a GSD pin bump and a changed project skill regenerate the whole file."

## Known Stubs

None.

## Threat Flags

None beyond the plan's threat model (T-sp9-01 and T-sp9-SC cover the new `npm pack` network call of the Lint job).

## Self-Check: PASSED

All created or modified files exist and the three task commits (`e510eb8a`, `bc7a6e58`, `feaa766d`) are ancestors of HEAD; no file was deleted.
