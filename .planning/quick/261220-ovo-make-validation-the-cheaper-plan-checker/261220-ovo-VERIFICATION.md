---
phase: quick-261220-ovo
verified: 2026-12-20T00:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/orchestrate-gsd/SKILL.md"
  - ".github/CONTRIBUTING.md"
  - ".planning/config.json"
  - ".planning/quick/261220-ovo-make-validation-the-cheaper-plan-checker/261220-ovo-PLAN.md"
  - ".planning/quick/261220-ovo-make-validation-the-cheaper-plan-checker/261220-ovo-SUMMARY.md"
  - "docs/adr/0004-gsd-configuration.md"
  - "docs/tooling.md"
  - "docs/upstream/0030-renovate-digest-stability-check-pending.md"
  - "governance/gsd-config-policy.json"
  - "renovate.json5"
  - "scripts/lint.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:6ee52d9c8c85aa1f8a0cac161261bda667a8921ec6f978cafbfd144db80e773d"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 6/7
  gaps_closed:
    - "ADR-0029 Q2: the orchestrate-gsd section restated the Working Rule it cites (closed by commit e28d2bea)"
  gaps_remaining: []
  regressions: []
---

# Quick 261220-ovo: Verification Report

**Goal:** Make validation, the cheaper plan checker and the Renovate note rule permanent: (a) Working Rule in
`.claude/CLAUDE.md` plus the steps in orchestrate-gsd, one owner and one citer (ADR-0029); (b) `gsd-plan-checker` on
sonnet through `model_overrides`, by the procedure of "Changing the GSD configuration"; (c) the `renovate` step of
`scripts/lint.sh` fails on a `prBodyNotes` entry without "Ask Claude Code" or naming a command, with test cases, and
every current note passes.
**Verified:** 2026-12-20 (tree at commit e28d2bea)
**Status:** passed
**Re-verification:** Yes, after gap closure. The first run (tree at 6c35ca6b) found one gap, recorded below as closed.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | The renovate step runs the validator, then checks every `prBodyNotes` note; fails naming file and line for a missing phrase, a command in a code span, and every unreadable form | VERIFIED | `step_renovate` in `scripts/lint.sh` keeps both statuses and returns 1 if either failed; the awk program was read in full. Mutations on a scratch copy (`LINT_ROOT`): "Ask Claude Code" replaced fails with nine findings naming lines (for example `renovate.json5:438`); a `mise lock` span added names lines 174, 244 and 370. The new fixture cases cover missing file, single quote, quoted key, unclosed array, odd backticks, comment after a value and a failing validator |
| 2 | Every current note passes: 9 notes checked, equal to the count in the file; the Docker digest rule keeps `statusCheckWhen` but no note | VERIFIED | `scripts/lint.sh renovate` prints `renovate: 9 pull request notes checked; each says "Ask Claude Code" and names no command`; `grep -c 'Ask Claude Code' renovate.json5` is 9; the diff of `renovate.json5` to `d0fead1d` only removes the 3 lines of the old note |
| 3 | `scripts/test-lint.sh` holds cases for the pass, both failures, the fail-closed forms and a failing validator, all passing | VERIFIED | Ran it: `442 passed, 0 failed` (410 old plus 32 new); no script changed after that run (the fix commit touches only Markdown) |
| 4 | Every spawn of gsd-plan-checker resolves to sonnet; config equals policy; the only config change is the override | VERIFIED | `resolve-model gsd-plan-checker --raw` returns `sonnet`, the mapper `opus`; `jq -S` of `.planning/config.json` and `governance/gsd-config-policy.json` are identical; each differs from `d0fead1d` by the one added line; `checkGsdConfigPolicy` passes |
| 5 | ADR-0004 records the decision with reason, rejected options, consequence, revisit trigger and a dated update note; no sentence states the checker's old tier as current | VERIFIED | Options 37 and 38, `### Decision: the plan checker runs on sonnet`, a Consequences bullet, the "The plan checker" revisit bullet, an update note of 2026-12-20 and the new `date`; the "No behaviour change today" sentence now reports the 2026-11-30 measurement; remaining `haiku` mentions are that measurement, option 37 and the mapper; `checkAdrs` passes |
| 6 | `.claude/CLAUDE.md` has the Working Rule outside the GSD markers; the skill holds the steps behind it and cites it, restating none of it; CONTRIBUTING starts a quick task with `--validate`; generated sections match their sources | VERIFIED | The bullet `**Starting quick tasks.**` sits in Working Rules, outside the markers, and names no skill. The skill section opens by citing it and no link points back. After e28d2bea, step 1 keeps only that the rule holds when a Next Up block, todo or plan omits the flag and that the batch command rejects `--full`; step 2 is the author-omitted-flag procedure; step 3 keeps only the owner-of-each-rule element and why a list of places lets work pass unseen; the reason line adds the history. The flag and the end-state wording of the rule no longer appear in the skill. The description trigger and the regenerated Project Skills row are in place; the `claude-md` step passes. CONTRIBUTING step 3 reads `/gsd-quick --validate` |
| 7 | On the final commit `scripts/test-lint.sh`, the full `scripts/lint.sh` and `scripts/doctor.sh` pass | VERIFIED | First run on 6c35ca6b: full lint `14 steps, 14 passed, 0 failed, 0 skipped`, doctor `18 ok, 3 warn, 0 fail, 0 skip`. On e28d2bea (Markdown-only change): `vale typos latin-script link-cycles claude-md editorconfig` 6 of 6 passed, `spotlessCheck checkAdrs` BUILD SUCCESSFUL; the orchestrator reports the full lint 14 of 14 on that commit |

**Score:** 7/7 truths verified, 0 behaviour-unverified

### Gap closure (from the first run)

- **Gap:** the orchestrate-gsd section "Starting a quick task or batch" restated two claims of the Working Rule it cites
  (the flag on every command with `--full`, and "end state: what is true when the work is done ... commands that prove
  it"), against the plan's "Copy no wording of the rule beyond its name". ADR-0029 Q2.
- **Closure:** commit e28d2bea. Re-read whole: the section no longer states what the rule owns. Step 1's "a batch
  always takes `--validate`" is a consequence of the batch command rejecting `--full`, not a copy of the rule. Q1 to Q4
  hold for the change. The two short lines in `.github/CONTRIBUTING.md` step 3 and in the `--skip` sentence of
  `docs/tooling.md` are reflowed to the 120-column wrap; the text is unchanged. Remaining Q1/Q2 "no" answers of the
  orchestrate-gsd skill belong to T-04 and T-12.

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `scripts/lint.sh` | validator then note check | VERIFIED | `renovate_notes_awk_program`, `renovate_notes_check`, `step_renovate`; header sentence; POSIX awk; fails closed on a missing file, an awk failure and missing stats |
| `scripts/test-lint.sh` | renovate cases | VERIFIED | New section with `write_renovate_notes`; header clause |
| `renovate.json5` | nine notes | VERIFIED | Diff only removes lines |
| UP-0030 | Workaround without the note; `updated` | VERIFIED | Points to ADR-0046 and `docs/tooling.md` |
| `docs/tooling.md` | Lint steps say what renovate checks | VERIFIED | Parenthetical in the Steps bullet; paragraph reflowed |
| config and policy | override in both | VERIFIED | Identical after parsing |
| ADR-0004 | decision and options | VERIFIED | See truth 5 |
| `.claude/CLAUDE.md` | rule, regenerated row | VERIFIED | Only the orchestrate-gsd row changed in generated sections |
| orchestrate-gsd skill | section and trigger | VERIFIED | Gap closed |
| `.github/CONTRIBUTING.md` | `/gsd-quick --validate` | VERIFIED | Present; paragraph reflowed |
| T-39 todo | lists the new check | VERIFIED | Problem and Solution updated |

### Key Link Verification

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `scripts/lint.sh` | `renovate.json5` | `step_renovate` calls `renovate_notes_check` | WIRED |
| `scripts/test-lint.sh` | `scripts/lint.sh` | `run_lint "$D" renovate` over fixtures | WIRED |
| config | policy | `checkGsdConfigPolicy` | WIRED |
| ADR-0004 | config | names `model_overrides` for `gsd-plan-checker` | WIRED |
| orchestrate-gsd skill | `.claude/CLAUDE.md` | opens by citing "Starting quick tasks"; no link back | WIRED |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Test suite | `mise x -- bash scripts/test-lint.sh` | 442 passed, 0 failed | PASS |
| Real notes pass | `mise x -- scripts/lint.sh renovate` | 9 notes checked | PASS |
| Missing phrase fails | scratch copy, phrase replaced | fails, lines named | PASS |
| Command span fails | scratch copy, `mise lock` span | fails, span and lines named | PASS |
| Model resolution | `resolve-model gsd-plan-checker --raw` | sonnet | PASS |
| Gradle checks | `checkGsdConfigPolicy checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck` | BUILD SUCCESSFUL | PASS |
| Full lint (first run) | `mise x -- scripts/lint.sh` | 14 of 14, 0 skipped | PASS |
| Lint steps after the fix | `scripts/lint.sh vale typos latin-script link-cycles claude-md editorconfig` | 6 of 6 | PASS |
| Doctor | `scripts/doctor.sh` | 18 ok, 3 warn, 0 fail, 0 skip | PASS |

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| CICD-08, CICD-04 | SATISFIED | Truths 1-3 |
| AIDEV-05, DOC-03 | SATISFIED | Truths 4-5 |
| AIDEV-02 | SATISFIED | Truth 6 |

### ADR-0029 review (whole artifacts, four questions)

No new finding. The artifacts `scripts/lint.sh`, `scripts/test-lint.sh`, `renovate.json5`, UP-0030, `docs/tooling.md`,
the config pair, ADR-0004, `.claude/CLAUDE.md`, the orchestrate-gsd skill, `.github/CONTRIBUTING.md` and the T-39 todo
were read whole. Existing "no" answers are owned by audit todos T-02 to T-04, T-12, T-15, T-17, T-23 to T-29, T-36,
T-37, T-39 and others, as the plan listed them.

### Anti-Patterns Found

None. No TBD, FIXME or XXX in the changed lines, no stubs.

### Human Verification Required

None.

### Gaps Summary

No gaps remain. The pull request touches governed paths and needs the author's `governance-approved` label, which the
verifier does not grant.

---

_Verified: 2026-12-20_
_Verifier: Claude (gsd-verifier)_
