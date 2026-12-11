---
phase: quick-261211-mho
plan: 01
subsystem: ci
tags: [bash, shell-tests, lint, ci, test-isolation, BASH_ENV]

requires:
  - phase: quick-261211-k1a
    provides: the wait test whose inherited runner variables failed six cases in CI
provides:
  - "shell-tests step of scripts/lint.sh runs every test with runner decoys and a BASH_ENV hook that reports inherited starts"
  - "scripts/test-lint.sh fixtures proving the step (one positive, four negative cases)"
  - "eight shell tests that start their script under test with env -i and an allowlist"
  - "the rule in docs/tooling.md (Lint) and .claude/CLAUDE.md (Build Rules)"
affects: [every future scripts/test-*.sh and scripts/*/test-*.sh, the CI Lint job]

actuals:
  tokens: 21000
  tasks: 3
  commits: 6

tech-stack:
  added: []
  patterns:
    - "env -i plus an explicit allowlist for every repository script a shell test starts"
    - "BASH_ENV hook with a one-shot DEBUG trap that records the scripts a test starts with its inherited environment"

key-files:
  created: []
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - scripts/ci/test-wait-for-wrapper-validation.sh
    - scripts/ci/test-functional-test-inputs.sh
    - scripts/ci/test-retry-on-rate-limit.sh
    - scripts/ci/test-dump-java-processes.sh
    - scripts/test-apply-github-settings.sh
    - scripts/test-qodana.sh
    - scripts/adr/test-reader-test.sh
    - scripts/adr/test-shape-check.sh
    - docs/tooling.md
    - .claude/CLAUDE.md

key-decisions:
  - "The rule is enforced at run time by a BASH_ENV hook, not by parsing the tests: the existing styles (env -i on the line before the script, runner arrays, copies of scripts, exec env in a background subshell) defeat line-based parsing"
  - "The hook uses a DEBUG trap that fires at the first command of the started script, because macOS bash 3.2 has not set $0 to the script while it reads BASH_ENV"
  - "GH_TOKEN and GITHUB_TOKEN are never decoyed; lint.sh already removes both before any step"
  - "The test list reaches the loop on descriptor 3 and every test reads an empty standard input, so no test can consume the list"
  - "The reader test passes STANDIN_DIR as a case variable of env -i instead of exporting it"

patterns-established:
  - "A shell test never inherits: env -i PATH=... HOME=... TMPDIR=... plus the case variables"
  - "Fixture repositories in scripts/test-lint.sh drive the real shell-tests step through run_lint"

requirements-completed: [CICD-08, CICD-01]

duration: 62min
completed: 2026-12-11
status: complete
commits: 6
plan_head_before: 2d99395dbc2f5188e5e98bf7533ce6d2b2cd8ab3
plan_head_after: 424f54a312920dd463f9c248622d0dbbcbca98be
---

# Phase quick-261211-mho Plan 01: Isolate the environment of the shell tests Summary

**The `shell-tests` lint step now runs every test with GitHub runner decoys and a BASH_ENV hook, fails with an `inherited environment: <test> started <script>` line for every script a test starts without `env -i`, and all eight offending tests are converted.**

## Performance

- **Duration:** about 62 min (the real `shell-tests` step takes about 290 s and ran four times)
- **Tasks:** 3 (one tracer, two auto)
- **Files modified:** 12 (no file created besides this SUMMARY)

## Accomplishments

- `step_shell_tests` runs each tracked test with the runner decoys (`GITHUB_ACTIONS`, `CI`, `GITHUB_REPOSITORY`,
  `GITHUB_SHA`, `GITHUB_BASE_REF`, `GITHUB_HEAD_REF`, `GITHUB_EVENT_NAME`, `GITHUB_OUTPUT`, `GITHUB_STEP_SUMMARY`,
  `GITHUB_ENV`, `GITHUB_PATH`, `GITHUB_STATE`, `RUNNER_TEMP`, `JAVA_HOME`) and `BASH_ENV` pointing at a hook. The hook
  installs a one-shot DEBUG trap and records every `*.sh` script that is not a `test-*` file and that a test starts with
  its inherited environment. The step fails when a test fails or the log has a line, on a workstation and in CI alike.
  It works on macOS `/bin/bash` 3.2.57 and on bash 5 (`scripts/test-lint.sh` passes under both).
- `scripts/test-lint.sh` gained 19 assertions (145 to 164): a positive fixture and four negative fixtures (plain start,
  variable-unsetting `env`, assignment prefix with the shebang, copy in a temporary directory). The positive fixture also
  runs a `bash -c` command and an executable without a `.sh` name, which are not reported, records the decoys the test
  sees, and shows that no token and no `GITHUB_ACTIONS` reaches `lint.sh` itself. The fixture target exits 7 with a fixed
  line, which proves that the hook changes neither output nor exit status.
- Eight tests start their script with `env -i` and an allowlist: wait, functional-test-inputs, retry-on-rate-limit,
  dump-java-processes, apply-github-settings, qodana, reader-test and shape-check. None keeps an `env -u`. The wait test
  no longer exports its own decoys (it has no `^export ` line at all).
- `docs/tooling.md` (Lint section) states the rule, the allowlist guidance, the enforcement, the limits and how to run
  one test alone. `.claude/CLAUDE.md` lists the rule under Build Rules with the check that enforces it.

## Task Commits

1. **Task 1 (tracer, TDD): hostile `shell-tests` step proven by fixtures and on the wait test**
   - RED `6af6fc66` (test) - 9 of the 164 assertions fail (every new assertion of the check), the fixture tests pass on their own
   - GREEN `17171519` (feat) - the step, 164 passed, 0 failed
   - `e01c95cb` (test) - the wait test in a cleared environment, 109 passed, 0 failed
2. **Task 2: CI-launcher and settings tests** - `be301cfa` (test)
3. **Task 3: remaining tests and docs** - `5c7945e9` (test), `424f54a3` (docs)

**Plan metadata:** committed by the orchestrator.

## Verification

Commit `424f54a3` unless noted. Every command ran from the checkout root through `mise x --`.

- `mise x -- scripts/lint.sh` (through a wrapper that refuses a partial run): `HEAD=424f54a3 exit=0 report=0`, `ok    shell-tests (294s)`,
  `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped, 0 partial`, `lint: all selected steps passed`. docker (colima),
  `gh auth token` and a clean tree were all present, so no step was skipped or partial.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`: `BUILD SUCCESSFUL in 3s`.
- `mise x -- bash scripts/test-lint.sh`: `164 passed, 0 failed` (also with `/bin/bash` 3.2.57 first on PATH).
- `mise x -- shellcheck` on all eight changed tests, `scripts/lint.sh` and `scripts/test-lint.sh`: no finding.
- Pre-commit hook (format, gitleaks, reuse, typos, editorconfig, shellcheck, vale) passed on every commit.
- Real step after Task 1 (`e01c95cb`): `exit=1 report=7`, the seven unconverted tests, none for the wait test.
- Real step after Task 2 (`be301cfa`): `exit=1 report=3` (`test-qodana.sh`, `test-reader-test.sh`, `test-shape-check.sh`); every test of the run ended `0 failed`.
- No Kotlin or Gradle file changed, so no Qodana run (verify-touched-modules section 3).

### Evidence 1: decoy run (nine tests, plain `bash`)

One `mise x -- bash` harness exported `GITHUB_ACTIONS=true`, `CI=true`, `GITHUB_REPOSITORY=decoy/inherited`, a 40-hex
`GITHUB_SHA`, `GITHUB_BASE_REF`, `GITHUB_HEAD_REF`, `GITHUB_EVENT_NAME`, `GITHUB_OUTPUT`, `GITHUB_STEP_SUMMARY`,
`RUNNER_TEMP` and `JAVA_HOME` (non-existent paths), `GH_TOKEN=decoy-token`, `WRAPPER_VALIDATION_ATTEMPTS=1`,
`WRAPPER_VALIDATION_POLL_SECONDS=7`, `RATE_LIMIT_RETRY_DELAY_SECONDS=7`, `QODANA_WORK_DIR`, `XDG_CACHE_HOME` and
`LINT_ROOT` (non-existent paths):

| Test | Result |
| --- | --- |
| scripts/adr/test-reader-test.sh | 112 passed, 0 failed |
| scripts/adr/test-shape-check.sh | 72 passed, 0 failed |
| scripts/ci/test-dump-java-processes.sh | 37 passed, 0 failed |
| scripts/ci/test-functional-test-inputs.sh | 162 passed, 0 failed |
| scripts/ci/test-retry-on-rate-limit.sh | 57 passed, 0 failed |
| scripts/ci/test-wait-for-wrapper-validation.sh | 109 passed, 0 failed |
| scripts/test-apply-github-settings.sh | 125 passed, 0 failed |
| scripts/test-qodana.sh | summary: 30 passed, 0 failed |
| scripts/test-lint.sh | 164 passed, 0 failed |

### Evidence 2: step mutation

`git archive HEAD` into a scratch directory outside the checkout, `git init` with a fixed identity under
`GIT_CONFIG_GLOBAL=/dev/null`, the eight converted tests overwritten with `git show 54147210:<path>`, the other seven
tests untracked (`git rm -q --cached`), then `mise x -- bash <scratch>/scripts/lint.sh shell-tests`:

```text
exit=1 report=8
inherited environment: scripts/adr/test-reader-test.sh started scripts/adr/reader-test.sh
inherited environment: scripts/adr/test-shape-check.sh started scripts/adr/shape-check.sh
inherited environment: scripts/ci/test-dump-java-processes.sh started scripts/ci/dump-java-processes.sh
inherited environment: scripts/ci/test-functional-test-inputs.sh started scripts/ci/functional-test-inputs.sh
inherited environment: scripts/ci/test-retry-on-rate-limit.sh started scripts/ci/retry-on-rate-limit.sh
inherited environment: scripts/ci/test-wait-for-wrapper-validation.sh started scripts/ci/wait-for-wrapper-validation.sh
inherited environment: scripts/test-apply-github-settings.sh started scripts/apply-github-settings.sh
inherited environment: scripts/test-qodana.sh started scripts/qodana.sh
```

Every base test ended `0 failed` (112, 72, 37, 162, 57, 109, 125 passed, and `summary: 30 passed, 0 failed`), so
the failure comes from the report alone.

### Evidence 3: behavioural mutation of the motivating case

A scratch copy of the converted wait test, the wait script and `.github/workflows`, with the run line of `run_wait`
replaced by `env -u GITHUB_ACTIONS -u WRAPPER_VALIDATION_ATTEMPTS "${assignments[@]}"` (the form before f088a0eb), run
with `GITHUB_ACTIONS=true`, `GITHUB_REPOSITORY=decoy/inherited` and `GITHUB_SHA=fedcba98...` exported:

```text
== mutated
FAIL - invalid input (!GITHUB_REPOSITORY): exits 2 (exit 0, 1 call(s))
FAIL - invalid input (!GITHUB_REPOSITORY): never calls gh (exit 0, 1 call(s))
FAIL - invalid input (!GITHUB_REPOSITORY): names GITHUB_REPOSITORY (exit 0, 1 call(s))
FAIL - invalid input (!GITHUB_SHA): exits 2 (exit 0, 1 call(s))
FAIL - invalid input (!GITHUB_SHA): never calls gh (exit 0, 1 call(s))
FAIL - invalid input (!GITHUB_SHA): names GITHUB_SHA (exit 0, 1 call(s))
103 passed, 6 failed
== unmutated
109 passed, 0 failed
```

This reproduces the 261211-k1a CI failure.

## Decisions Made

See `key-decisions`. In short: run-time detection through a `BASH_ENV` hook instead of source parsing; a DEBUG trap
instead of reading `$0` at once (bash 3.2); no token decoys; the test list on descriptor 3 with an empty standard input
for the tests.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Shellcheck SC2016 in the first version of the fixture helper**
- **Found during:** Task 1 (RED commit, pre-commit shellcheck)
- **Issue:** `write_fixture_test` took the start command as a single-quoted argument, which shellcheck reports (SC2016)
- **Fix:** the helper now reads the start commands from standard input and the cases pass them as quoted heredocs
- **Files modified:** scripts/test-lint.sh
- **Committed in:** 6af6fc66 (the commit that the hook first rejected)

**2. [Rule 1 - Bug] Reader test lost its exported `STANDIN_DIR`**
- **Found during:** Task 3 (first run after `env -i`: 40 passed, 72 failed, `STANDIN_DIR: unbound variable` from the stand-in)
- **Issue:** the stand-in `claude` read `STANDIN_DIR`, which the test had exported; `env -i` correctly dropped it
- **Fix:** `STANDIN_DIR` is a case variable passed to `env -i`, and the `export` line is gone
- **Files modified:** scripts/adr/test-reader-test.sh
- **Committed in:** 5c7945e9

**3. [Rule 2 - Missing critical] Standard input of the tests could consume the test list**
- **Found during:** Task 1
- **Issue:** a `while read` loop that runs `bash "$test"` lets the test read the list from standard input (the old `xargs` gave the tests an empty one)
- **Fix:** the list comes in on descriptor 3 and each test gets `</dev/null`
- **Files modified:** scripts/lint.sh
- **Committed in:** 17171519

**Task-notes tightenings (author-approved, not deviations):** (1) the wait test is checked to have no `^export ` line
at all (`export-lines=0`, `GITHUB_REPOSITORY=decoy` count 0); (2) the step's decoys also cover `GITHUB_ENV`,
`GITHUB_PATH` and `GITHUB_STATE`, pointing at empty files in the step's temporary directory, and the positive fixture
asserts all five runner files; (3) the docs state the limits of the check, including grandchildren and a test that
removes `BASH_ENV`.

**Total deviations:** 3 auto-fixed (1 blocking, 1 bug, 1 missing critical). **Impact on plan:** none on scope.

### Plan text vs measurement

The plan's threat model entry T-mho-03 names `GITHUB_OUTPUT` and `GITHUB_STEP_SUMMARY`; the step also decoys
`GITHUB_ENV`, `GITHUB_PATH` and `GITHUB_STATE` (task notes, tightening 2), so those three runner files cannot be written
by a test either.

## Issues Encountered

- The sandbox guard refused several compound Bash commands that mixed `git` or a `for` loop with text that names
  `github`; those were rewritten as plain commands or small harness scripts in the scratchpad. No file was written with
  a shell command inside the checkout.
- The tracer gate: after commit `e01c95cb` the tracer's automated verify was re-run end to end (`test-lint.sh` 164
  passed, wait test 109 passed, shellcheck clean, the greps) before any expansion task, and the real step named exactly
  the seven unconverted tests.

## Known Stubs

None.

## Threat Flags

None. The `BASH_ENV` hook file and its log live in a `mktemp -d` directory that the step's subshell removes on EXIT,
INT and TERM (T-mho-04); the hook only appends to the log and ends with status 0 (T-mho-05).

## Limits of the check (as documented in docs/tooling.md)

The hook reports the scripts that a test starts with bash. It does not report `bash -c` commands, executables without a
`.sh` name, or scripts that a script under test starts in turn (grandchildren), and a test that removes `BASH_ENV`
escapes it (review territory, threat T-mho-07, accepted).

## Next Phase Readiness

The branch needs the `governance-approved` label (scripts/lint.sh and scripts/ci/** are governed paths). The pull
request also runs the build-logic TestKit suite in the CI `functional-test` job, because `scripts/ci` is an input of
`functional-test-inputs.sh` (unchanged).

## Self-Check: PASSED

- Files exist: scripts/lint.sh, scripts/test-lint.sh, the eight converted tests, docs/tooling.md and .claude/CLAUDE.md
  (all tracked in the branch, `git status --short` clean before this file).
- Commits exist: 6af6fc66, 17171519, e01c95cb, be301cfa, 5c7945e9, 424f54a3 (`git rev-list --count 2d99395d..HEAD` is 6).
