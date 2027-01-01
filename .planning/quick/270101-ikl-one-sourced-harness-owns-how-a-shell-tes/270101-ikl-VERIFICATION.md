---
phase: quick-270101-ikl
verified: 2027-01-01T09:49:58Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/quick/270101-ikl-one-sourced-harness-owns-how-a-shell-tes/270101-ikl-PLAN.md"
  - ".planning/quick/270101-ikl-one-sourced-harness-owns-how-a-shell-tes/270101-ikl-SUMMARY.md"
  - ".planning/todos/completed/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md"
  - "governance/governed-paths.txt"
  - "scripts/adr/test-check-coming-from-aggregates.sh"
  - "scripts/ci/github-api-poll-harness.sh"
  - "scripts/ci/test-dump-java-processes.sh"
  - "scripts/ci/test-functional-test-inputs.sh"
  - "scripts/ci/test-retry-on-rate-limit.sh"
  - "scripts/ci/test-wait-for-dependency-snapshots.sh"
  - "scripts/ci/test-wait-for-wrapper-validation.sh"
  - "scripts/governance/test-ask-governed-edit.sh"
  - "scripts/governance/test-ask-governed-merge.sh"
  - "scripts/governance/test-check-branch-name.sh"
  - "scripts/governance/test-check-governed-files.sh"
  - "scripts/governance/test-check-pr-title.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-governed-paths.sh"
  - "scripts/governance/test-hook-protocol.sh"
  - "scripts/governance/test-list-pr-files.sh"
  - "scripts/lib/test-tool-links.sh"
  - "scripts/lib/tool-links.sh"
  - "scripts/lint/harness.sh"
  - "scripts/lint/shell-tests-and-isolation.sh"
  - "scripts/lint/test-shell-tests-and-isolation.sh"
  - "scripts/test-doctor.sh"
  - "scripts/test-github-settings.sh"
  - "scripts/test-qodana.sh"
  - "scripts/upstream/test-changed-dependencies.sh"
covered_digest: "v4:sha256:f5ca7a4a16c5be131ff92f0727a79412df0145bdde360d41e026be5dc8cdd52f"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270101-ikl: Verification Report

**Goal:** a script under test sees only the fakes and the tools that its test names, one function builds the directory of
these tools, the two wait tests share one harness, and the lint step fails a test that hands the PATH of its caller on.
**Verified:** 2027-01-01, branch `gsd/phase-4-shell-test-isolation`, HEAD `fce5a453`, against plan commit `f72fdf0b`.
**Status:** passed. The three warnings of the first report are fixed; five notes remain.
**Re-verification:** Yes, after the fixes `7994f0c9` and `fce5a453` and the merge of `origin/main` (#418, #419). No
earlier report had gaps.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A test that hands its caller's PATH to a repository script, plain or after fakes, fails the step and is named | VERIFIED | Planted in real tests in a scratch clone: `test-check-pr-title.sh` with `PATH="$PATH"`, `test-check-branch-name.sh` with `PATH="$TOOLS:$PATH"` and `test-list-pr-files.sh` without `-i`. Each was named with its script (`inherited PATH`, `inherited PATH`, `inherited environment`), the step exited 1, and the same five unchanged tests exited 0 in silence. On `fce5a453`, an `env -i` with no PATH planted in `test-check-pr-title.sh` and `test-list-pr-files.sh` was named in both |
| 2 | A script under test finds only the fakes and the tools that its test names | VERIFIED | Every `env -i` start in the tracked tests sets a PATH of fakes, linked tools or an empty directory; a `tail` call planted in `github-api-poll.sh` failed 36 and 39 cases of the new wait tests against 3 and 3 of the old ones |
| 3 | A missing tool is named with the command that starts the test correctly | VERIFIED | `test-tool-links.sh` 4/4; `test-lint.sh` without mise exits 1 with `link_tools: rg is not on PATH; run the test as mise x -- bash <test script>` |
| 4 | The fake `gh`, the fake `sleep`, the start and the predicates of the wait tests exist once | VERIFIED | Both diffs read: the only function defined in both tests is `run_wait`, which holds the script and its variables |
| 5 | Every shell test passes with the cases it had before, in bash 3.2 and 5; the test of the step has 27 | VERIFIED | Changed tests and all users of `lint/harness.sh` run one by one in bash 3.2.57 and 5.3.20, all counts as in the plan, 0 failed. Before and after in bash 3.2, the case names are equal except for renamed assertions of the step test and one measured duration in `test-qodana.sh`. `test-shell-lexer.sh` is unchanged and was not run |
| 6 | The Build Rule says what a test must do, names `link_tools` and forbids the caller's PATH | VERIFIED | `.claude/CLAUDE.md` lines 488-496; the only hunk starts at line 489, after the last GSD marker (line 473); `claude-md` step passes with 7 sections equal to the generator |

**Score:** 6/6 (0 present, behavior-unverified).

The merge brought no change to a shell test or to a script under test other than the fix. The wait tests, whose guards
read workflows that #418 changed, pass on `cb51a73c` with 167 and 131 cases.

## Did the wait tests keep their cases and assertions?

Yes. With `run_wait_isolated` mapped to `run_wait` and the two renamed `*_only_in` calls mapped to `text_only_in`, the
section of the cases differs from the old file only by removed helper definitions. Case lines are identical and in the
same order (167 and 131). Ten faults planted in `github-api-poll.sh` and both wait scripts (no wait, wait after the last
attempt, no token check, no annotation, leaked `gh` stderr, ignored warning header, case-sensitive header name, changed
default attempts, any run succeeds, pending runs ignored) failed exactly the same cases before and after.

## Required Artifacts and Key Links

`verify.artifacts` 5/5 passed. `verify.key-links` 4/4 verified. The files of the three commits equal `files_modified`.
Commits `519a88a1`, `11b35fe2` and `44a14582` exist. The todo is moved to `completed/` with a section Outcome.

## Behavioral Spot-Checks

| Behavior | Check | Result |
|----------|-------|--------|
| The step test notices a broken step | on `754d132d`: removed `PATH="$callers_path:$PATH"`, removed `break`, first PATH wins; on `cb51a73c`: removed `*=*) ;;`; on `fce5a453`: removed exclusion of `test-*.sh` (3 cases), default PATH for every `env` (4), no default after `-i` (1) | each fails at least one case |
| The step test after the fixes | `test-shell-tests-and-isolation.sh` in bash 3.2 and 5.3 on `fce5a453` | 27/27 in both |
| Which `env` starts are reports | planted `env LC_ALL=C grep <script>` and `env -u GITHUB_ACTIONS bash <script>` | the first is silent, the second is reported once, as `inherited environment` |
| `/bin/sh` fallback of the `env` program | forced `shell=/bin/sh` | 27/27 |
| The library test notices a broken `link_tools` | `command -v` for `type -P`, missing tool skipped, no `mkdir` | each fails at least one case |
| Quick lint steps on the lane | `claude-md`, `claude-md-citations`, `link-cycles`, `shellcheck` | 4 passed |

No probe scripts apply. The verifier did not run the whole shell test step, Gradle or Qodana, and did not observe CI. The
SUMMARY records a whole lint on `cb51a73c`, which the verifier did not repeat; `fce5a453` only narrows what is reported.

## Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| CICD-08 | SATISFIED | the lint step and the shell tests above |
| AIDEV-08 | SATISFIED | governed paths comment extended, `scripts/lib/**` stays governed |

No `TBD`, `FIXME` or `XXX` marker in the new or changed code, and `git diff --check` is clean.

## Warnings of the First Report

| # | Finding | Status on `fce5a453` | Evidence |
|---|---------|----------------------|----------|
| W1 | The step was silent on a start with no PATH | fixed for `env -i` | planted in two real tests and named; the step test has the fixture `test-no-path.sh`; the header says the same |
| W2 | `governed-paths.txt` claimed more than the library does | fixed | "how a shell test links the real tools that it lets a script see" |
| W3 | The header did not say that a linked `env` is the step's own | fixed as a stated fact | header of `shell-tests-and-isolation.sh`, end of the paragraph on the second look |

The two remarks of the second report are answered: the exclusion of `test-*.sh` has a case now, and
`env LC_ALL=C grep <script>` is no longer reported.

## Notes

- **I1. A false report is still possible, and only after `env -i` or a `PATH=` of the caller.** The `env` program takes
  the first `.sh` argument for a started script, so `env -i PATH="$PATH" chmod +x "$TMP/x.sh"` is reported as a start of
  `x.sh`. The failure is loud, and no current test was seen to do it.
- **I2. Other silent forms.** The named ones behaved as named in the first round (`/usr/bin/env` by path, system
  directories, removed BASH_ENV, `bash -c`). Also silent and not named: a PATH made from the directory of a real tool
  (`$(dirname "$(command -v jq)")`), `${PATH#*:}`, and `exec -c` with PATH set again inside `bash -c`. By the code at
  line 73, not tried: a start without PATH where `-i` is not the first argument, or is written `-` or
  `--ignore-environment`. No current test uses such a form.
- **I3. `docs/tooling.md` line 196** still says only that no test "hands its environment to the script it starts". True,
  but it does not mention the PATH. The plan chose to leave it.
- **I4. ADR-0029, question 1, on two files** (see below).
- **I5. Left on disk by the executor**, outside the repository: `ikl-pin3` and `ikl-pin5` in the scratchpad of the
  session, one symlink each.

## ADR-0029 Review Questions

| File | 1 purpose | 2 one owner | 3 links one way | 4 name | 5 place |
|------|-----------|-------------|-----------------|--------|---------|
| `scripts/lib/tool-links.sh` | yes | yes | yes | yes | yes |
| `scripts/lib/test-tool-links.sh` | yes | yes | yes | yes | yes |
| `scripts/ci/github-api-poll-harness.sh` | yes, with a note | yes | yes | yes, with a note | yes |
| `scripts/lint/shell-tests-and-isolation.sh` | no by its own header, older than this task | yes | yes | yes | yes |
| `scripts/lint/test-shell-tests-and-isolation.sh` | yes | yes | yes | yes | yes |
| Build Rule in `.claude/CLAUDE.md` | yes | yes | yes | no name of its own | yes |

- The harness holds the fakes and the start of the script, and also helpers that read workflow YAML (lines 168-217).
  Its one purpose is "what the two wait tests share"; the workflow helpers have nothing to do with the poll that the
  name states. They are shared by exactly these two tests and by nothing else in `scripts/`, so no better owner exists.
- The header of the step says "It has two jobs" (line 2): it runs the tests and checks their isolation. The check only
  works during that run, and the name states both.

### Question 5, facts and one line for each new helper, program and state field

- `tool-links.sh`: sits in `scripts/lib/` beside `claude-files.sh`, `gsd.sh`, `main-checkout.sh` and `sha256.sh`; its
  callers are the shell tests, `lint/harness.sh` and the poll harness.
- `test-tool-links.sh`: beside its library and run by the step's `scripts/*/test-*.sh` glob; the first test in
  `scripts/lib/`, whose other libraries are tested through their users.
- `github-api-poll-harness.sh`: beside `github-api-poll.sh`; two callers, the two wait tests.
- `link_tools`: was in `test-hook-protocol.sh`, with a second loop in `lint/harness.sh`, which builds lint fixtures and
  is not the owner.
- `run_isolated`: no shared start exists; every other test keeps its own `env -i` line because its variables differ.
- `finish`: `lint/harness.sh` has one, but loading that file builds the fixtures of the lint tests.
- `text_only_in`: replaces `write_only_in` and `id_token_only_in`; nothing else does this.
- `expect_equal`: `assert_eq` of `lint/harness.sh` does the same, but that harness loads `tool-links.sh`.
- `callers_path` and the generated `env` program with `real_env`: beside the hook file of the step; the hook cannot do
  this, because `env -i` drops it.
- `TMP`, `CASE`, `FAKE_DIR`, `OUT`, `CODE`, `passed`, `failed`: moved from the two wait tests, not new.

## Human Verification Required

None.

---

_Verified: 2027-01-01T09:49:58Z_
_Verifier: Claude (gsd-verifier)_
