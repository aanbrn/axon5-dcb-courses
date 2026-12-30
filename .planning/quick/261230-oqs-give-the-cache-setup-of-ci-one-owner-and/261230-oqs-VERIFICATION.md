---
phase: quick-261230-oqs
verified: 2026-12-30T13:29:53Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".github/actions/setup-gradle-ci/action.yml"
  - ".github/actions/setup-mise/action.yml"
  - ".github/workflows/ci.yml"
  - ".github/workflows/dependency-submission.yml"
  - ".planning/quick/261230-oqs-give-the-cache-setup-of-ci-one-owner-and/261230-oqs-PLAN.md"
  - ".planning/quick/261230-oqs-give-the-cache-setup-of-ci-one-owner-and/261230-oqs-SUMMARY.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0040-workflow-hardening-rules.md"
  - "docs/adr/0057-required-dependency-review-of-pull-requests.md"
  - "docs/tooling.md"
  - "scripts/ci/functional-test-inputs.sh"
  - "scripts/ci/test-functional-test-inputs.sh"
  - "scripts/test-lint.sh"
  - "scripts/upstream/changed-dependencies.sh"
  - "scripts/upstream/test-changed-dependencies.sh"
covered_digest: "v4:sha256:d8b59fa5b58371c60162883f539ab44f7e617e74823cf583082a61fce02a72ea"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 3/5
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261230-oqs: Verification Report

**Goal:** the setup of mise and of the Gradle cache in the CI jobs has one owner each, a local action; every job gets
what it had; and the cache of the TestKit suite no longer grows with every change of its key.

**Verified:** 2026-12-30 on branch `gsd/phase-4-ci-cache-setup`, HEAD a1971de3, base 4d94a7d1, merged as 22ac58de (pull
request 392) with the same tree

**Status:** passed. All five truths are verified. The two that only CI could show are judged from the logs of the pull
request run 52756551130 and of the run of the merge commit 52758340377 (section CI Evidence).

**Re-verification:** Yes, three times after the first report at d76e84be. 814381cf added one assertion to
`scripts/test-lint.sh` and changed one comment of `dependency-submission.yml`, the merge of origin/main 2f4bb38a brought
planning records only, and a1971de3 shortened one comment of `ci.yml`. The last round adds the CI evidence; no file
changed for it.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The version, cache settings and reason of `setup-gradle`, and the version, `min_version` reading and JDK and Node.js switch of mise, stand in one file each; `ci.yml` repeats none | VERIFIED | `ci.yml` calls `setup-gradle-ci` in six jobs and `setup-mise` in five, and holds no pin, no `MISE_DISABLE_TOOLS`, no `min_version` reading and no cache setting of the two |
| 2 | Every job gets what it had; main saves the Gradle home, pull requests and forks only read it, `upstream-records` never saves and gets no key | VERIFIED | CI-1 to CI-6: read-only in all six post steps of the pull request, writable in five on main, read-only in `upstream-records` on main too, and no key there |
| 3 | A pull request that changes a local action runs the TestKit suite, and a new pin inside a local action shows in the advisory | VERIFIED | 184 and 117 cases pass. With the old input list 182 pass and 2 fail; with the old advisory 116 pass and 1 fails |
| 4 | The next entry of main holds only what its run resolved; a pull request still restores by prefix | VERIFIED | CI-4 and CI-6: main passed no restore key, found nothing, ran the suite from an empty home and saved 479,569,398 bytes; the pull request passed `testkit-modules-Linux-`, a literal prefix of that saved key. A hit by that prefix has not happened yet (CI-8) |
| 5 | ADR-0057 says that the dependency graph does not see the pins of local actions, and what that costs | VERIFIED | The bullet exists. Both quotes it rests on are in GitHub's documentation today: workflows "must be located in the .github/workflows/ directory", and "alerts are only generated for actions that use semantic versioning, not SHA versioning" |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Job by job, 4d94a7d1 against HEAD

| Job | Steps and conditions | Tools and environment | Writes the Gradle cache | Key |
|-----|----------------------|-----------------------|-------------------------|-----|
| build | same order, no conditions | shfmt, taplo; `MISE_DISABLE_TOOLS` now via `GITHUB_ENV` | main only, as before | yes |
| integration-test | same | no mise, no variable, as before | main only | yes |
| functional-test | same order; both `if` kept on the two calls | shfmt, taplo; variable via `GITHUB_ENV` | main only | yes |
| compose-smoke | same | no mise | main only | yes |
| lint | `--print-tools` still before mise | list of `lint.sh`; variable via `GITHUB_ENV` | no Gradle | no |
| doctor | same | every tool (no `install_args`, the input defaults to empty) | main only | yes |
| upstream-records | same | no mise | never (`cache-read-only: true` becomes the string `true`) | no |
| secrets | same | gitleaks; variable via `GITHUB_ENV` | no Gradle | no |
| qodana, dependency-review, ci-success | unchanged | unchanged | unchanged | no |

- The steps that now run without `MISE_DISABLE_TOOLS` (checkout, `setup-java`, `setup-node`, the input script,
  `--print-tools`) use no mise.
- A pull request from a fork: the secret is empty and `github.ref` is not main, so it reads only, as before. TestKit
  restores by prefix and saves nothing.
- The composite `run` steps use `shell: bash`, which adds `pipefail` over the former default; the moved script has no
  pipe. It gave `version=2026.12.15` in an empty environment and exit 1 without `min_version`.

### TestKit restore key

| Case | main | pull request |
|------|------|--------------|
| `restore-keys` | empty, so only the exact key | `testkit-modules-Linux-` |
| Exact hit | restore, no delete, no save | restore, no save |
| Key changed | miss, starts empty, saves its own | latest `testkit-modules-` entry by prefix |
| First run | miss, starts empty, saves | miss until main has saved |

`cache-hit` is compared with `!= 'true'`, so a miss and a prefix hit both count as no exact hit. The save and delete
conditions are unchanged.

### Required Artifacts and Key Links

`verify.artifacts`: 5 of 5 pass. `verify.key-links`: 3 of 4 pass; the fourth
(`functional-test-inputs.sh` to `.github/actions`) fails only because the tool cannot read a directory (`EISDIR`). By
hand it is wired: the entry stands in `INPUTS` and its two new test cases pass.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Lint launcher test | `bash scripts/test-lint.sh` at a1971de3 | 178 passed, 0 failed | PASS |
| Lint steps over `ci.yml` | `scripts/lint.sh actionlint zizmor editorconfig reuse typos vale latin-script eol` at a1971de3 | 8 passed, 0 failed | PASS |
| Other tests that read `ci.yml` or the workflows | the inputs test and both `test-wait-for-*.sh` at a1971de3 | 184, 167 and 131 passed, 0 failed | PASS |
| The tool list forward is guarded | the same, with the `install_args` line of `setup-mise` deleted, and with it reading another input | 177 passed, 1 failed, both times | PASS |
| The changed workflow | `actionlint .github/workflows/dependency-submission.yml` at 6b94f8a6 | no finding | PASS |
| Suite inputs test | `bash scripts/ci/test-functional-test-inputs.sh` | 184 passed, 0 failed | PASS |
| Advisory test | `bash scripts/upstream/test-changed-dependencies.sh` | 117 passed, 0 failed | PASS |
| actionlint and zizmor | `scripts/lint.sh actionlint zizmor` | 2 steps, 2 passed | PASS |
| zizmor personas | pedantic; auditor | no finding; six `secrets-outside-env` (the key lines of `ci.yml`, 66, 132, 226, 363, 481 at a1971de3, and `settings-drift.yml` 46) | PASS |
| A misspelled input of an action | actionlint in a scratch clone | rejected | PASS |
| This change reports no moved pin | new advisory against 4d94a7d1; old one | "No dependency version changed."; the old one reports `action:jdx/mise-action` | PASS |
| Tests fail without the change | scratch clone, old scripts and old workflow | `test-lint.sh` exit 1 at the lint job (with no `FAIL` line, as its old form did); 182/2; 116/1 | PASS |

### Readers of the moved lines

Searched scripts, tests, docs, ADRs, skills, codebase map, `renovate.json5`, `lefthook.yml` and the governed list.
`.github/**` is governed; the zizmor hook already matches `action.yml`; no Renovate rule limits the actions to
workflows; the exemption of `check-pr.sh` compares changed lines and not paths. Left behind: WR-02, IN-02.

### ADR texts against the code

- ADR-0016, ADR-0031, ADR-0040: match the code. The zizmor counts of ADR-0040 were measured again and hold.
- ADR-0033: matches the workflow. "33 of the about 260 commits" holds (33 of 265 first-parent commits to 4d94a7d1). The
  old entries of main took 685,532,773 to 685,536,113 bytes. Its "about 500 MB" holds for the first entry that CI saved,
  479,569,398 bytes. The sizes of the local runs were not measured again.
- ADR-0057: matches, and claims no more than the documentation. The two pins have left the SBOM (CI-7).

### ADR-0029 review questions, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
|----------|-----------|-------------|---------|--------|---------|
| `setup-mise`, `setup-gradle-ci` | yes | yes | yes | yes | yes: next to `maven-central-mirror`; only `ci.yml` calls them, and `dependency-submission.yml` calls another action |
| `ci.yml` | yes | yes for this change (note) | yes | yes | yes |
| the two CI scripts, `test-lint.sh`, the advisory and its test | yes | yes | yes | yes | yes: each new case sits in the test of its script |
| ADR-0016, 0031, 0033, 0040, 0057 | yes | yes | yes | yes | yes: the new ADR-0057 bullet stands beside the fork limit of the review |
| `docs/tooling.md`, skill, `CONCERNS.md`, `STRUCTURE.md`, work plan, todos | yes | yes | yes | yes | yes |

Note on `ci.yml`: older comment blocks, the header on dependency downloads and the one above the `testkit-deps` step,
still retell parts of ADR-0016 and ADR-0033. They stood before this change, and the pending todo "Remove every retelling
of a decision that an ADR owns" covers comments of configuration files, so they are not a finding of this task.

The new assertion of `test-lint.sh` completes the chain that the file already tests, from the lint job's tool list to
`mise-action`, and stands right after the assertion on that list.

### Findings

| ID | Severity | State | Place | Finding |
|----|----------|-------------------|-------|---------|
| WR-01 | Warning | Closed in 814381cf | `scripts/test-lint.sh:72-74` | Nothing checked that `setup-mise` passes `install_args` on to `mise-action`. The new assertion fails when the line is deleted or reads another input |
| WR-02 | Warning | Open | `.planning/STATE.md:155` and `:167`, on `origin/main` too | Both closed todos still stand under Pending Todos with links to `todos/pending/` files that no longer exist. Pull request 392 merged the tree of a1971de3, which holds neither the record of the orchestrator nor this report |
| IN-01 | Info | Closed in 814381cf | `.github/workflows/dependency-submission.yml:56` | The comment named `setup-gradle` steps that `ci.yml` no longer has; it now says "As in every Gradle job of ci.yml." |
| IN-02 | Info | Stays, by the orchestrator's decision | `docs/tooling.md:966`; `.github/workflows/gradle-wrapper-validation.yml:18` | "`setup-gradle` in `ci.yml`" is still true through the action; wording only |
| IN-03 | Info | Used for the CI evidence | SUMMARY, What only CI can prove | An empty input shows as an absent line of the log group, and the group shows the main step only (CI-5). The advisory's "No dependency version changed." goes to the job summary, not the log; CI-2 of the earlier report expected it there |
| IN-04 | Info | Stays, by the orchestrator's decision | `.github/actions/setup-mise/action.yml:16,23-25` | No actionlint shellcheck pass on these lines. The plan records it |
| IN-05 | Info | Closed in a1971de3 | `.github/workflows/ci.yml:240-241` | The comment that retold ADR-0033's amendment is gone; the block now points to the ADR for why main goes without the prefix restore key. ADR-0033 holds each reason it gave: only main saves, so only main goes without the prefix; after a key change its run starts empty and saves what its own fixtures resolved; with the prefix it saved the older entry too, and nothing removed the versions no longer resolved |

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` was added.

## CI Evidence

Read from the unpacked logs of the pull request run 52756551130 and the main run 52758340377; the SBOM and the cache
list with one GitHub call each. Neither run has an `##[error]` line, and each has the same five `##[warning]` lines,
Vale warnings of the Lint job.

| ID | What had to show | What the logs show | Result |
|----|------------------|--------------------|--------|
| CI-1 | Pull request: the five jobs with the key only read | `cache-provider: basic`, `cache-read-only: true`, `cache-encryption-key: ***`; post step `Basic (read-only)` and `(Entry not saved: cache is read-only)` | Shown |
| CI-2 | Pull request: `upstream-records` gets no key and reports no change | `cache-read-only: true`, no key line, the same post lines; `No upstream records affected.` and no Gradle run, which only a changed key starts | Shown |
| CI-3 | mise in the five jobs, both runs | `version: 2026.12.15`, the `install_args` of each job (none in `doctor`), `MISE_DISABLE_TOOLS: java,node`, also in the environment of later steps; the mise cache restored in all five, in `functional-test` under the `de3da5c2...` key of run 52732372595 | Shown |
| CI-4 | Pull request: TestKit passes the prefix | `restore-keys: testkit-modules-Linux-`, `Cache not found for input keys:` with both keys, no save step, `BUILD SUCCESSFUL in 8m 50s` from an empty home | Shown |
| CI-5 | Main: the input of `upstream-records` reaches the post step | `cache-read-only: true`; post step `Basic (read-only)` and `(Entry not saved: cache is read-only)` | Shown |
| CI-6 | Main: the five other jobs may write; TestKit starts empty and saves | `cache-read-only: false`; post step `Basic`, not saved only because `entry with key already exists`. No `restore-keys:` line, not found, `BUILD SUCCESSFUL in 7m 8s`, `Cache saved with key: testkit-modules-Linux-9896fe53...`; one entry of 479,569,398 bytes against 685.5 MB of each `testkit-deps-` entry | Shown |
| CI-7 | The two pins left the SBOM | It lists `gradle/actions/wrapper-validation` and `gradle/actions/dependency-submission`, and neither `jdx/mise-action` nor `gradle/actions/setup-gradle` | Shown |
| CI-8 | A pull request with another key hits by prefix | No such run yet | Not observed |

**CI-8 blocks no truth.** What this change decides is the restore key of each ref, and both values are in the logs: none
on main, `testkit-modules-Linux-` on a pull request. The key that main saved begins with that string. The match by prefix
is the behaviour of `actions/cache`, which the change does not touch and which run 52732372595 showed with the old
prefix (`Cache hit for restore-key: testkit-deps-Linux-...`). So it stays an observation for a later run, not an open
item of this task.

Two limits of the runs, neither of which opens a truth:

- No pull request from a fork ran. Its read-only mode comes from the same `github.ref` comparison that CI-1 shows.
- On main no job wrote a Gradle home, because the entry of the key already existed. The post steps ran in writable mode.

## Not Checked

- Qodana, Gradle, the architecture suites, the whole lint and the other shell tests, as the brief asks. The executor's
  results for them are not confirmed here, and neither is the whole lint of 6b94f8a6 that another process ran.
- The local measurements of the plan and of ADR-0033 (498 MB, 676 MB, 148 unused versions, download amounts), the growth
  history from 511 MB, and the Renovate extract of ADR-0057.
- That a run which restores the new TestKit entry downloads next to nothing, a success criterion of the plan and not a
  truth, comes with CI-8; ADR-0033 rests it on a local run.

---

_Verified: 2026-12-30T13:29:53Z_
_Verifier: Claude (gsd-verifier)_
