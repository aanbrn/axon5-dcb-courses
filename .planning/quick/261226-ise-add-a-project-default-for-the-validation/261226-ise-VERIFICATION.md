---
phase: quick-261226-ise
verified: 2026-12-27T00:41:53Z
status: passed
score: 11/11 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/quick/261226-ise-add-a-project-default-for-the-validation/261226-ise-PLAN.md"
  - ".planning/quick/261226-ise-add-a-project-default-for-the-validation/261226-ise-SUMMARY.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
covered_digest: "v4:sha256:daebb4691decff62d5b2946d7584e498219f78699478e4a11d68533617d9c909"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 10/11
  gaps_closed:
    - "UP-0036 describes the final state (truth 9): the overlap with #7727 and the commit of the real runs"
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-ise: Verification Report

**Task goal:** a GSD project can switch the validation of its quick tasks on by default, as the maintainer approved on
open-gsd/gsd-core#7297; the change has passed its reviews and checks and is published as open-gsd/gsd-core#7675 with the
author's approval; UP-0036, the skill `contribute-to-gsd-core` and unit UG7 of the work plan describe the final state.

**Verified:** 2026-12-27T00:41:53Z
**Status:** passed, no warning open
**Re-verification:** Yes, after the gap fix: lane `31f70b9a`, pull request head `eef17fa968`, base `c8727bc0c7`. The
commit changed two sentences and one phrase of UP-0036. Those were checked in full, with the body, the pull request and
the covered files; the rest stands from the pass at `fe8fccdd`.

The goal holds. The change survived the second rebase, the full suite ran on the new head, the published text matches the
record, and the record now says what the rebase met and which text the real runs used.

## Goal Achievement

### Must-haves overtaken after planning

The author approved the push after planning, so the truth "Nothing was pushed, commented or edited on GitHub" and the
"draft" of the pull request body are judged by the final state: published, with the approved text. For the second rebase
the session record holds the question about the forced push and the one changed line of the body, and the author's
approval at 2026-12-27T00:34:25Z, before the push. The RED count is 47 cases in seven files, where the plan says 32 in
four. The changeset artifact's `pr: 0` is now `pr: 7675`, which the publication requires.

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | With the key, both init commands answer without flags as with `--validate`; without it as on `next` | VERIFIED | `src/init.cts` is equal on both heads; the `#7297` tests pass in the full suite on `eef17fa968` |
| 2   | Flags add to the key; `--skip-validate` removes only what the key adds; a resume ignores the key | VERIFIED | Same |
| 3   | `quickRunModes` alone decides the modes, and both workflows take them from `modes` | VERIFIED | Init lines and the `modes` paragraph read on `eef17fa968`; `the quick workflows take their modes from init` passes in half 2. The real runs were made before the second rebase |
| 4   | The RED commit fails and the code commit fails none; tests go through the CLI and the shipped bash lines | VERIFIED | Measured before the rebases; `99cf9c0816` adds and removes the same lines. Not measured again on this base |
| 5   | `config-get` answers `false` without the key; `config-set` refuses all but `true` and `false` | VERIFIED | The default and the refusal stand in the source on `eef17fa968`; the `#7297` config tests pass |
| 6   | Documentation, help, changeset, CONTEXT.md and generated files; lint, changeset and documentation lint pass | VERIFIED | `r3-lint.log`, written after the rebased commits, runs `lint:ci` to its last step; `lint-tests` and `docs-lint` are not among the failed or pending checks of the pull request |
| 7   | The full suite passed in the container on the last commit, with `GSD_EMITTED_BASE` at the merge base | VERIFIED | Both result files name `eef17fa968`, exit 0. The script takes the merge base with `origin/next`, which was `c8727bc0c7` |
| 8   | The skill names the newest `next` in its refresh note and holds what the reviews up to 2026-12-26 add | VERIFIED | The skill is unchanged (info I2) |
| 9   | UP-0036 holds the contract, the overlap, the reviews and the body, and describes the final state | VERIFIED | Commit table, base, overlap, suite numbers, real runs and body match the sources |
| 10  | Unit UG7 says what was done and what comes next | VERIFIED | The text of UG7 still holds: published, waiting for the maintainer |
| 11  | Published as #7675 with the author's approval (replaces "nothing was pushed") | VERIFIED | PR open, head `eef17fa968`, five commits, closes #7297, `MERGEABLE`, title as recorded |

**Score:** 11/11 truths verified (0 present, behaviour-unverified)

### Changed claims against their sources

| Claim of `fe8fccdd` and `31f70b9a` | Source | Result |
| ------------------- | ------ | ------ |
| Base `c8727bc0c710ec4b194f6dbf1151afdfded70921` | `git merge-base`, `origin/next` of the clone, GitHub `next` | holds |
| Head `eef17fa968` and five commits in the order of the table | `git log` of the clone, commits of #7675 | holds |
| Commits before: `e13b826848` to `c611b76804`, in that order | `git range-diff` against `backup-7297-c611b7680` | holds |
| Rebased on 2026-12-27 with the author's approval | commit dates 06:37 +0700; approval of the push | holds |
| Cause is #7727 | `merge-tree` of `c611b76804` and `c8727bc0c7` in a scratch clone | holds |
| "had changed many of the files that the branch changes too, and two of them conflicted" | `git diff` of `fa024238b0` against the files of the branch | holds: 18 of 45, 2 conflicts |
| "Real runs ... with the text of `c611b76804`, before the second rebase, in three new projects" | the workflows installed in the three projects of the runs, against that commit | holds: equal but for the rewrites of the installer |
| "on the base of that time" | the measurement predates the rebases | holds, closes I10 |
| Conflicts: the guard test and `docs/CLI-SURFACE-MANIFEST.json` | the same trial merge | holds, exactly these two |
| The guard test keeps the exceptions of both changes | the file on `eef17fa968` | holds |
| The manifest was generated again | range-diff; `lint:ci` on the new commits | consistent; the generator was not run again here |
| 84,955 tests, 84,601 passed, 0 failed, 353 skipped | `rebase-1.result`, `rebase-2.result` | holds: 46,234 + 38,721; 46,039 + 38,562; 194 + 159 (info I9) |
| "On the earlier heads" one `stall-leftovers` test failed | `suite-1.first.result`, `rebase-1-first.result` | holds |
| The rebases changed only the suite numbers of the body | body before the edit against the live body | holds, one line |
| The record's body equals the live body | `gh pr view 7675` | equal except the padding of one table |
| SUMMARY: five commits, base, suite numbers | the same sources | holds |

`git range-diff` shows commits 3 to 5 equal. Commits 1 and 2 differ through the conflicts and their context: the lines
they add and remove are equal, but for two lines of the manifest where `next` turned `workstreamScoped` to `true`.
The messages of all five commits are equal.

### Advisory (New Scope, Unevidenced)

None.

### Required Artifacts

The upstream paths were checked by hand on `eef17fa968`.

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `src/init.cts` (upstream branch) | `quickRunModes`, `modes` | VERIFIED | Equal to `c611b76804` |
| `tests/section-manifest-init-facts.test.cjs` | behaviour of key, flags, resume, workstream | VERIFIED | Passes in half 2 |
| `.changeset/7297-quick-validate-default.md` | changeset | VERIFIED | Commits 3 and 4 equal |
| `.claude/skills/contribute-to-gsd-core/SKILL.md` | refreshed skill | VERIFIED | Unchanged |
| `docs/upstream/0036-gsd-quick-validate-default.md` | contract, overlap, checks, reviews, body | VERIFIED | Present and matching the sources |

### Key Link Verification

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `quick.md` | `src/init.cts` | init line passes `--ws`, `--resume` and `$SKIP_VALIDATE_PARAM`, next step reads `modes` | WIRED |
| `quick-batch.md` | `src/init.cts` | init line passes `--resume <id>` and `$SKIP_VALIDATE_PARAM`, next step reads `modes` | WIRED |
| `src/init-command-router.cts` | `src/init.cts` | hands `skip-validate` and `resume` over | WIRED |

### Data-Flow Trace (Level 4)

`workflow.quick_validate` in `.planning/config.json` is read by `quickRunModes`, reaches `modes` and the section
manifest, and the workflows read both: FLOWING in the CLI tests, the init-line tests and the real runs made before the
second rebase.

### Behavioral Spot-Checks

| Test | Result |
| ---- | ------ |
| Full suite on `eef17fa968` (result files and logs, not run again) | 0 failed, no `not ok` line in either half |
| The `#7297` suites in those logs | pass |

### Probe Execution

Not applicable: no `probe-*.sh` is declared.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| UPS-01 | SATISFIED | The record exists, links #7297 and #7675 and matches the sources |
| UPS-03 | SATISFIED | The author's approval came before the push of the rebased branch |

### Pull request

At about 00:42Z on 2026-12-27: 32 checks pass, 4 skipped, 13 pending (Ubuntu, macOS and Windows shards), and
`Reviewed or maintainer` fails, as expected before a maintainer review. No review and no comment. `MERGEABLE`.

### ADR-0029 Confirmation

About the changed record, UP-0036: (1) one purpose, one upstream case: yes. (2) no rule written here that another
artifact owns: yes, the steps after a review point to gate 5 of `contribute-to-gsd-core`. (3) links only to owners,
none back: yes, and it is a record, whose links cite reasons. (4) the name states the purpose: yes. The SUMMARY, also
changed, is a record of one task: four times yes. The skill is unchanged. The work plan keeps its older finding I3.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in the changed files.

| ID | Where | Severity | Finding |
| -- | ----- | -------- | ------- |
| I2 | skill, refresh note | Info | Names `215c72acd5`, an older `next` than the base of the branch. Kept: the note says what was read |
| I3 | work plan | Info | Its Conventions restate rules owned elsewhere, and UG7 Scope restates the decision that UP-0036 owns. Both predate this change |
| I6 | UP-0036, Contract | Info | Still names `37980e4569` as core and the commit `98f6617014`, from before both rebases. The paragraphs under the pull request let a reader translate them |
| I7 | UP-0036, rebase and checks | Info | The three edited places were not rewrapped: lines up to 154 characters in paragraphs wrapped at 120. The line-length check is off for Markdown |
| I8 | UP-0036, round on the test | Info | "the sentence of the same paragraph" means the paragraph of `quick.md` that reads `modes`, named one bullet above; it can be read as a paragraph of the body |
| I9 | UP-0036, checks | Info | 84,601 and 353 leave one of 84,955 unnamed: a `todo` test of half 1 |
| I11 | UP-0036, overlap | Info | Dated 2026-12-26 at `8b339fed72`; #6653 is open at `bb268dbc1f` now. Its overlap was not measured again |
| I12 | UP-0036, checks | Info | The 47 failing cases were counted before the rebases, not on `99cf9c0816` |

The gap of the previous version and its info I10 are closed by `31f70b9a`.

### Human Verification Required

None.

### Gaps Summary

No gaps.

---

_Verified: 2026-12-27T00:41:53Z_
_Verifier: Claude (gsd-verifier)_
