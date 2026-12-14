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

## Decisions

### Package-legitimacy gate before the first install, answered by the author

Plan 01-03 Task 1 is a blocking human checkpoint for prettier, renovate, reuse and charset-normalizer (flagged SUS by a
too-new heuristic, no SLOP), plus the `brew install mise` approval and shfmt/taplo as information. The tracer is
therefore Task 2. UAT test 6 has the author's confirmation that the gate was answered before any install.

**Rationale:** No package enters the toolchain without the author vetting it. **Source:** 01-03-PLAN.md,
01-03-SUMMARY.md, 01-UAT.md

---

**Route to:** `docs/tooling.md` (Planned tools: how a tool moves into the main table)

### Missing-binary check is a separate task, not a `doFirst`

`VerifyFormatterBinary` (same pattern as `verifyNodeVersion`) owns the error message.

**Rationale:** Spotless fingerprints step state before any `doFirst` runs, so only an upstream task can fail first with
a useful message. **Source:** 01-05-SUMMARY.md, STATE.md

---

**Route to:** `.planning/codebase/CONVENTIONS.md` (Gradle code)

### Fence SPDX text in string literals with `REUSE-IgnoreStart`/`REUSE-IgnoreEnd`

SPDX text that has to live in a string literal (build-logic regex, test expectations) is wrapped in the fence comments
instead of being rewritten or overridden by path.

**Rationale:** Sources stay readable and keep their own authoritative headers. **Source:** 01-06-SUMMARY.md, STATE.md

---

**Route to:** `.planning/codebase/CONVENTIONS.md` (Code Style, SPDX header)

### Hook is not installed during phase execution

The hook is proven only with `lefthook run pre-commit --no-auto-install`, and the author installs it once per clone. UAT
test 1 later exercised the installed hook in the phase worktree.

**Rationale:** `lefthook install` writes into the shared `.git/hooks`, which every worktree sees. **Source:**
01-08-PLAN.md, 01-08-SUMMARY.md, 01-UAT.md, STATE.md

---

**Route to:** `.claude/skills/orchestrate-gsd/SKILL.md` (executor dispatch)

### `governance.yml` sets `defaults.run.shell: bash`

GitHub then runs every step with `-e -o pipefail` instead of the default `bash -e`. Trigger, permissions, pins and
`governance-success` stay unchanged.

**Rationale:** Without pipefail a failing producer in a pipeline is invisible. **Source:** 01-15-PLAN.md,
01-15-SUMMARY.md, 01-UAT.md

---

**Route to:** `.planning/codebase/CONVENTIONS.md` (Shell scripts)

### Never rely on the JDK's PATH lookup: resolve the absolute path yourself (G-01-2, author direction)

Every program build-logic launches is an absolute path found by the `ExecutableOnPath` value source over
`System.getenv("PATH")`. It returns the first absolute entry holding an executable regular file, without resolving
symlinks, so the directory Spotless prefixes for npm is the PATH directory itself. Node, taplo and shfmt all use it, and
the shell-based `command -v` helper (itself a bare-name `sh` launch) is deleted.

**Rationale:** The author's UAT direction: do not let exec look the binary up; a warm daemon's bare-name lookup used a
stale PATH. **Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-UAT.md, 01-VERIFICATION.md, STATE.md

---

**Route to:** `.planning/codebase/CONVENTIONS.md` (Gradle code)

### Verify against the roadmap goal although the MVP guard would refuse

ROADMAP.md marks Phase 1 `Mode: mvp`, but the goal is not a user story (`user-story.validate` returns `valid: false`).
The verifier did not refuse and verified against the roadmap goal and its five success criteria, mapping the
01-SKELETON.md capability; strict MVP framing would be a planning-document fix through `/gsd-mvp-phase 1`.

**Rationale:** The goal is unambiguous, the phase was verified twice before on the same terms, and the skeleton states
the end-to-end capability a user story would carry. **Source:** 01-VERIFICATION.md

---

**Route to:** `.claude/skills/orchestrate-gsd/SKILL.md` (/gsd-verify-work)

**Author decision (2026-12-14):** Going past a GSD guard was a deviation; when a guard does not fit, stop and ask the
author. Fix the Mode lines of non-story phases through a GSD command (`/gsd-phase`), never by hand.

## Lessons

### Cache-invalidation wiring tested only by construction hid a real defect

Cross-version invalidation (Node switch, taplo/shfmt version or config change) was not exercised in plans 01-04 and
01-05 because only one version was installed; the wiring was covered by passing guard tests and recorded as
human-judgment coverage. Superseded: UAT test 2 exercised it and found that a warm daemon did not see a Node switch on
PATH (G-01-2), which plan 01-21 fixed.

**Context:** Construction-only coverage of environment-dependent behaviour. **Source:** 01-04-SUMMARY.md,
01-05-SUMMARY.md, 01-UAT.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Functional test (TestKit))

### REUSE parses any `SPDX-License-Identifier:` text as a tag

Prose or string literals quoting an SPDX header produce "invalid SPDX License Expression" errors (29 from planning docs,
plus three build-logic sources). New files outside `.planning/**` and docs that quote SPDX text need the IgnoreStart/End
fence.

**Context:** The trap recurs in every later planning document, hence the `.planning/**` override. **Source:**
01-06-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Code Style, Formatting: SPDX header bullet)

### lefthook auto-installs hooks on `run`

The first `lefthook run pre-commit` wrote a hook and a checksum file into the shared git directory, contrary to the
orchestrator's instruction, so the hook would have run in the main checkout and all worktrees; the two files were
removed. Use `--no-auto-install` in any session sharing `.git`. In lefthook 2.2.2 the colour option is `--colors off`,
not `--no-colors`.

**Context:** Hook verification in plan 01-08. **Source:** 01-08-SUMMARY.md, STATE.md

---

**Route to:** docs/tooling.md (Getting started / lefthook row)

### Local Renovate platform needs tracked files

`renovate --platform=local` lists files with `git ls-files`, so an untracked `renovate.json5` is silently ignored;
extract dry runs need the config added to git first.

**Context:** Local Renovate dry runs in plan 01-11. **Source:** 01-11-SUMMARY.md

---

**Route to:** docs/tooling.md (Notes, Renovate)

### Local Renovate dry runs prove config, not hosted behaviour

Extract and lookup dry runs (token only as a process environment variable) verified managers, the JDK proposal (`25`
from 21, none from 25) and group branches. Hosted-app behaviour (labels, cooldown pending, automerge after required
checks) was proven only by the first live run (UAT test 10). The local run falls back to RegExp when RE2 is not
installed, so regex validation may be less strict than the hosted app's.

**Context:** Plan 01-11 verification versus the post-merge UAT. **Source:** 01-11-SUMMARY.md, 01-UAT.md

---

**Route to:** docs/tooling.md (Notes, Renovate)

### The pedantic zizmor persona is a standing requirement

The pedantic persona flags non-default permissions without an explanatory comment (for example `issues: read`) and
missing concurrency limits; a one-line comment per permission keeps both personas clean. The auditor persona
additionally reports `secrets-outside-env` for the optional `GRADLE_ENCRYPTION_KEY` in `with:`, accepted because only
that persona flags it.

**Context:** Every new workflow in plans 01-09, 01-10 and 01-12. **Source:** 01-09-SUMMARY.md, 01-10-SUMMARY.md,
01-12-SUMMARY.md

---

**Route to:** docs/adr/0001-workflow-permissions-and-required-checks.md (Decision Outcome)

### Command substitutions do not inherit `set -e`

A failed rulesets GET inside a helper would have read as "no ruleset" and `--apply` would POST a duplicate. Explicit
`|| exit 1` in the helper, an abort on non-404 errors from the alerts probe, and tests cover it.

**Context:** `apply-github-settings.sh` in plan 01-13; a failed read must never read as an empty state. **Source:**
01-13-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### `errexit` is suspended inside a function called from an `||` list

`check_governed_files` therefore ends its `jq 'length'` line with an explicit `|| return 1`, the same trap closed by
explicit exits in plan 01-13. Plan 01-18 met it again: `main` calls `check_governed_files` from an `||` list, so every
status there must be handled explicitly.

**Context:** Hardening `check-pr.sh` in plans 01-15 and 01-18. **Source:** 01-15-PLAN.md, 01-18-PLAN.md,
01-18-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### Governing a path has a friction cost that must be named in advance

Newly governed root build files mean every later edit (for example adding a module to `settings.gradle.kts` in Phase 2)
needs the label and prompts the agent; Renovate Gradle wrapper PRs are manual merges since the jar is not a version-only
diff (D-12 already). Governing `.mise/locks/**` and a future root `package.json` add similar friction.

**Context:** Widening the governed list in plans 01-17 and 01-19. **Source:** 01-17-PLAN.md, 01-17-SUMMARY.md,
01-19-SUMMARY.md

---

**Route to:** governance/governed-paths.txt (header, Boundary rule)

### The JDK resolves a bare program name against a PATH cached at first process launch (G-01-2, JDK-6413313)

A warm Gradle daemon therefore ran the `node` of the client that started it: UAT test 2 saw `verifyNodeVersion` still
report Node 24 after a switch to 22 on PATH, and only `--no-daemon` saw the change. Gradle updates `System.getenv()` and
the native environment for every build, so `System.getenv("PATH")` is current and only the bare-name lookup is stale.
The verifier re-proved the fix with a live warm-daemon reproduction (`Node.js 22 is active, but .nvmrc requires 24`,
daemon reused).

**Context:** UAT gap G-01-2, root-caused in a debug session and closed by plan 01-21. **Source:** 01-21-PLAN.md,
01-21-SUMMARY.md, 01-UAT.md, 01-VERIFICATION.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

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

### `.java-version` read with a clear failure

The JDK major is parsed from `.java-version`; an empty or non-numeric file throws a `GradleException` naming
`.java-version`.

**When to use:** Deriving a toolchain from a single version file. **Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Environment-dependent task publishes a file used as input

A task that checks the environment (`verifyNodeVersion`, `VerifyFormatterBinary`) runs every build, writes its result to
a file, and every dependent cacheable Spotless task takes that file (plus its config file) as an input.

**When to use:** Cacheable tasks that depend on an external binary or runtime version. **Source:** 01-04-SUMMARY.md,
01-05-SUMMARY.md, 01-VERIFICATION.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Negative TestKit tests per gate

Each gate (detekt `UndocumentedPublicClass`, Dokka broken link, Spotless format and header, Prettier, taplo, shfmt,
properties, Node mismatch) is proven to fail on a violation, then to be fixed by `spotlessApply`, then to pass;
formatting idempotence is checked by a second apply that leaves `git status` empty.

**When to use:** Any new quality gate. **Source:** 01-02-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Functional test (TestKit))

### Guard-mutation acceptance criteria

Acceptance greps carry `[HEAD=... EXPECT=...]` annotations and the base commit, and some include a "GUARD MUTATION"
(writing a GAV literal in `platform/build.gradle.kts`, adding a java/node entry to `mise.toml`) so the check is shown to
bite. Later plans also pin what must not change: the original ten governed entries, the `Bash(*config-set*)` rule, the
WR-02 deferral, the ADR-0001 section count, the governance trigger and the `GradleFixture` function count.

**When to use:** Acceptance criteria that forbid something or must keep something unchanged. **Source:** 01-01-PLAN.md,
01-02-PLAN.md, 01-03-PLAN.md, 01-04-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md, 01-21-PLAN.md

---

### A failing check names its remedy

Every governance failure message says how to fix it (reset transient keys, update the policy in the same PR, run
`updateDaemonJvm`, use the catalog and lazy APIs, request the label from a maintainer).

**When to use:** Any new repository check. **Source:** 01-07-SUMMARY.md, 01-09-PLAN.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Optional-input checks use file-collection inputs

Declare inputs that may be missing as `ConfigurableFileCollection` so the task can raise a message naming the file.

**When to use:** Checks whose missing input is itself a finding. **Source:** 01-07-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Escaped-regex lint rules

Write scanner regexes in escaped form so the scanner's own source does not match its rules; changes go through a test.

**When to use:** Line-based source scanners. **Source:** 01-07-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Policy in a tested script; the workflow only wires `env:`

Decision and parsing logic live in tested bash scripts (39 cases at first, a clean `env -i` environment per case,
NUL-separated jq output for odd filenames); workflow steps pass every PR value through `env:` and keep logic out of
inline `run:` bodies.

**When to use:** Any CI policy that touches attacker-controlled PR data or parses API output. **Source:** 01-09-PLAN.md,
01-09-SUMMARY.md, 01-15-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### Single normalise function shared by CI and tests

Keep the normaliser in one function so tests exercise exactly what CI runs, with fixtures from real tool output (a real
`mise lock` diff) rather than hand-written ones.

**When to use:** Diff-classification logic. **Source:** 01-09-PLAN.md, 01-09-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Shell self-test)

### Zero-dependency readers for one-table formats

Read the single TOML table or Markdown table a check needs with line readers instead of adding a parser to build-logic,
tolerating Prettier column padding.

**When to use:** Cross-checks of metadata files where a parser dependency is disproportionate. **Source:**
01-10-PLAN.md, 01-10-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Settings as code with a read-only-by-default script

Keep desired JSON in the repository, read with GET only, write solely in `--apply`, re-read afterwards and fail while
deltas remain. Test with a fake `gh` on `PATH` that serves fixture JSON per endpoint and logs `METHOD ENDPOINT`,
asserting zero non-GET calls in dry-run and check modes.

**When to use:** Managing any live platform configuration from the repository. **Source:** 01-13-PLAN.md,
01-13-SUMMARY.md

---

**Route to:** docs/tooling.md (Notes, Branch protection / settings as code)

### Approval-gated outward actions

Present the exact read-only dry-run delta in a blocking decision, hand the author the exact commands (secret values
piped from the generator or typed at a prompt), then verify read-only and record each item as done or deferred with a
trigger.

**When to use:** Any change to live GitHub or third-party state. **Source:** 01-14-PLAN.md, 01-14-SUMMARY.md, 01-UAT.md

---

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md

**Author decision (2026-12-14):** After the author approves a change to GitHub or a third-party service, the agent
applies the approved change itself; the author types only secret values.

### Fail-closed listing script

Run the API call as a plain command (not a pipeline), check its exit status, reject empty output, combine pages and
type-check the result, then atomically rename onto the destination after removing any stale destination, cleaning temp
files in an EXIT trap.

**When to use:** Whenever a gate consumes API output. **Source:** 01-15-PLAN.md, 01-15-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### Fake `gh` with log, stdout and exit variables, chained into the real gate

`FAKE_GH_LOG`, `FAKE_GH_STDOUT` and `FAKE_GH_EXIT` drive a fake `gh` first on `PATH` under `env -i`; chain cases run the
real `check-pr.sh` on the listing's destination to prove the gate evaluates the real list or fails closed.

**When to use:** Testing scripts that wrap a CLI whose failures must propagate. **Source:** 01-15-PLAN.md,
01-15-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Shell self-test)

### Shared-grammar parity

When a shell script and a build-logic parser read one file, cross-reference each in comments, state the grammar in the
Kotlin KDoc, and test one case table on both sides (G1-G9 in shell, K1-K9 in TestKit). Any change to `load_globs` must
change `GovernedPaths.parse` and both tables together.

**When to use:** Two implementations of one file format. **Source:** 01-16-PLAN.md, 01-16-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Shell self-test)

### TDD with real RED evidence for custom runners

RED is run against the unchanged code and documented from the real output with a semantic assessment (failures on
planned assertions, not setup), because the bash runners print `ok -`/`FAIL -` and emit no TAP or JUnit, so the
`tdd-red-evidence` classifier has no adapter. Example: R1 against the unchanged script gave 80 passed, 1 failed (exit 0
and "no governed file is touched"); R8 and R9 failed against the status-only reading (89 passed, 2 failed); GREEN gave
91 passed. Cases already passing because an earlier task delivered them are expected and noted.

**When to use:** Test-first work with bash test harnesses. **Source:** 01-15-SUMMARY.md, 01-16-SUMMARY.md,
01-18-PLAN.md, 01-18-SUMMARY.md

---

### Plan hygiene and Bash 3.2 compatibility for repository scripts

Never `git stash`, never `lefthook install`, never `--no-verify`; `.planning/config.json` must not change; files outside
`.planning/**` quoting SPDX tag text need the REUSE fences. macOS `/bin/bash` 3.2 is the `bash` on PATH locally: no
associative arrays and no expansion of a possibly empty array under `set -u`; shims are `#!/bin/sh`; heredoc lines start
at column 0 or at multiples of two spaces for editorconfig-checker.

**When to use:** Every plan that writes or runs repository scripts. **Source:** 01-09-SUMMARY.md, 01-12-PLAN.md,
01-15-PLAN.md, 01-16-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-21-PLAN.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### `boundary_case <path> <governed|ungoverned>` runs against the real commented list

The helper writes a one-entry files list with `jq -n --arg` and runs the real gate with no label and a human author.
Governed expects exit 1 with `touches governed files`, ungoverned exit 0 with `no governed file is touched`; it also
proves the comment grammar of plan 01-16 on the real file.

**When to use:** Every governed or deliberately excluded path. **Source:** 01-17-PLAN.md, 01-17-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Shell self-test) or governance/governed-paths.txt header

### Pin every recorded exclusion with an ungoverned boundary case

Exclusions explained in the list's comments (catalog, `gradlew.bat`, module conventions, `mise.ci.toml`,
`mise.local.lock`, `frontend/package.json`, subdirectory mise config) each get a passing-without-label test.

**When to use:** Any stated boundary that must not drift. **Source:** 01-17-PLAN.md, 01-19-PLAN.md, 01-19-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Shell self-test) or governance/governed-paths.txt header

### Run a producer into a script-level temp file, check its status, then count what the consumer saw

`mktemp` file as a script-level global, EXIT trap registered first in `main`, plain command with `|| jq_status=$?`,
explicit failure message with the status, then a second count-based guard for a producer that exits 0 but writes short
or torn output.

**When to use:** Whenever a loop is fed by a process whose failure would otherwise shorten the input. **Source:**
01-18-PLAN.md, 01-18-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### A fake tool wrapper first on PATH, selected by a mode variable, isolates one guard per test

`fake_jq` writes an executable wrapper that passes through to the real jq unless the call has `--raw-output0`, then acts
by `FAKE_JQ_MODE` (`pass`, `exit-after-output`, `drop-entries`, `torn-record`). R7 proves the status guard alone, R8 and
R9 the completeness guard alone; `FAKE_JQ_REAL` keeps validation and label checks real.

**When to use:** Proving that each of several independent guards fails on its own. **Source:** 01-18-PLAN.md,
01-18-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Shell self-test)

### Leftover-file test that cannot pass vacuously

`run_tmpdir_case` gives a case its own empty TMPDIR and passes only when the exit code and output match, a log written
by the wrapper shows the records file existed during the run, and the directory is empty afterwards.

**When to use:** Testing temp-file cleanup on passing and failing paths. **Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Shell self-test)

### One value source resolves a tool path and feeds both the guard and the formatter

`ExecutableOnPath` (`ValueSource<String, Parameters>`) is the only place in build-logic main sources that reads the
environment, checked by `grep -rl getenv build-logic/src/main`. As a value source it invalidates the configuration cache
only when the resolved path changes, unlike a direct `PATH` read. `VerifyNodeVersion` takes an
`@Input @Optional executable`, and `courses.root` passes the same `nodePath` to it and to Spotless `nodeExecutable`;
when node is absent, configuration still succeeds and `verifyNodeVersion` fails first.

**When to use:** Any build that launches external binaries and caches results that depend on them. **Source:**
01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Gradle code)

### Isolate a TestKit daemon with a per-test `java.io.tmpdir` and assert its PID

A per-test `-Djava.io.tmpdir=<fresh dir>` in `org.gradle.jvmargs` (keeping Gradle's default
`-Xmx512m -XX:MaxMetaspaceSize=384m`) makes the daemon incompatible with every other one, so build 1 is its first build.
A fixture task printing `daemon-pid=` computed in `doLast` proves all builds reused it.

**When to use:** Any regression test about warm-daemon state. **Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Functional test (TestKit))

### Logging pass-through shim to prove which binary ran

A `#!/bin/sh` shim appends `$*` to a log outside the fixture and `exec`s the real binary; the log shows `--version` for
the guard and `serve.js` for Prettier's server. A shim printing `v1.0.0` or `v22.0.0` proves the mismatch message
`Node.js N is active, but .nvmrc requires 24`. Keep shims and logs in a separate `toolsDir` outside Spotless targets,
and use a `realExecutable` oracle independent of the production resolver.

**When to use:** Asserting which executable a build or tool actually launched. **Source:** 01-21-PLAN.md,
01-21-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Test Structure, Functional test (TestKit))

### Mutation check proves a test assertion is not vacuous

For the relative-entry rule, temporarily remove only the absolute-entry condition, confirm test (d) fails at build B on
`a build logic input of type 'ExecutableOnPath' has changed` while the control prints `relative-node-visible=true`, then
restore and confirm no leftover diff. A control probe in the same build shows the file is visible to the same Java file
checks the resolver uses.

**When to use:** Tests whose passing state could be explained by the scenario not happening at all. **Source:**
01-21-PLAN.md, 01-21-SUMMARY.md

---

**Route to:** .planning/codebase/TESTING.md (Common Patterns)

### detekt and Dokka constraints for build-logic KDoc

KDoc on every public declaration including nested interfaces and test classes, the first sentence ending with a period,
no `@param` tags unless every parameter has one, and backticks instead of KDoc links for JDK, Gradle and Spotless names
because Dokka fails on warnings.

**When to use:** Writing any build-logic source. **Source:** 01-21-PLAN.md, 01-16-PLAN.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Comments)

## Surprises

### Spotless hashes the native executable at configuration-cache store time

A nonexistent placeholder path for a missing taplo failed with
`File signature can only be created for existing regular files` before the hint task could run.

**Impact:** The placeholder had to be an existing file, and the check had to be a separate task. **Source:**
01-05-SUMMARY.md

---

### ktfmt was invisible to Renovate

It was only a `[versions]` entry without a library alias, so the Spotless formatter version would never have been
updated despite rules naming it.

**Impact:** One catalog annotation line, outside the plan's `files_modified`. **Source:** 01-11-SUMMARY.md

---

**Route to:** .planning/codebase/STACK.md (Configuration, version catalog bullet)

### Action automerge may rarely fire

With `pinGitHubActionDigestsToSemver`, SHA-pinned Actions with a `# vX.Y.Z` comment are reported as patch/minor, not
digest, so the D-12 Actions automerge rule mostly hits branch-pinned Actions; this was unobservable at lookup time
because no Action update was pending.

**Impact:** Most Action bumps merge by hand; revisit if automerge is wanted for them. **Source:** 01-11-SUMMARY.md

---

**Route to:** docs/tooling.md (Notes, Renovate)

### Token-shaped literals are never allowed in artifacts

The hook test generates a synthetic `ghp_` token at run time into a scratch file that is deleted; no token-shaped
literal appears in plans, summaries or committed files (T-01-14).

**Impact:** gitleaks blocking was proven (exit 1, confirmed again in UAT test 1) without leaking a pattern into history.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md, 01-UAT.md

---

**Route to:** .planning/codebase/TESTING.md (Shell self-test)

### A temporary file leaked after a successful listing

`list-pr-files.sh` declared its temp paths `local` in `main`, but the EXIT trap runs after `main` returns and sees them
unset, leaving `pr-files.json.XXXXXX` beside the destination on every success.

**Impact:** Caught by the Task 2 RED run; the paths became script-level globals cleaned by a named `cleanup` trap, the
pattern plan 01-18 reused for `RECORDS_FILE`. **Source:** 01-15-SUMMARY.md, 01-18-PLAN.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)

### An unset `PR_NUMBER` made the first listing script exit 0 on one bash

After an unbound-variable message the Task 1 script exited 0, and a missing destination directory failed only through a
raw `mktemp` error.

**Impact:** Explicit input validation became necessary, including
`PR_FILES_JSON must name a file in an existing directory`. **Source:** 01-15-SUMMARY.md

---

**Route to:** .planning/codebase/CONVENTIONS.md (Module Design, Shell scripts)
