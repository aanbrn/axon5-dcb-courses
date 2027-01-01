---
phase: quick-270101-nb9
verified: 2027-01-01T10:39:09Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/quick/270101-nb9-the-skill-contribute-to-gsd-core-tells-t/270101-nb9-PLAN.md"
  - ".planning/quick/270101-nb9-the-skill-contribute-to-gsd-core-tells-t/270101-nb9-SUMMARY.md"
covered_digest: "v4:sha256:08b3f51f61222c6b79fed209fe7ca437390c6d330e58110dd1bfd1e10e68b80e"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 270101-nb9 Verification Report

**Task goal:** the skill `contribute-to-gsd-core` tells the next contributor what the work on open-gsd/gsd-core#7675,
#7127 and #8168 taught and the skill did not say.
**Verified:** 2027-01-01T10:39:09Z, HEAD `b10665f1193e41c1a59b0f3f50efff8b99fd5927` against `origin/main` `f201c67d`
**Status:** passed
**Re-verification:** Yes, after the third commit of the skill and the merge of `origin/main` (#422)

## Goal Achievement

### Observable Truths

| #   | Truth                                                                                      | Status   | Evidence |
| --- | ------------------------------------------------------------------------------------------ | -------- | -------- |
| 1   | Gate 4: a merge or a rebase, both accepted, and what runs again after either one           | VERIFIED | Gate 4 says both, quotes review 6564648486 of #7675, names the full suite and the self-test report, and sends "every merge or rebase" to the new block. The rebase command stands in `CONTRIBUTING.md` on `next`, section "A conflicted PR runs no CI". |
| 2   | One list of steps in order: delete leftovers, fit the change, generate, test               | VERIFIED | Block "After a merge of `next` or a rebase", four numbered steps, checked against `next` (below). |
| 3   | A bug report knows where a read-only version stands and says when no real run met it       | VERIFIED | Two points of "Write an issue". Both quotes stand in #6943 and #7830. Eleven of the twelve reports named in the plan open `GSD Version` with a release number; #6627 opens with "First seen on an earlier release". |
| 4   | A bug close to an open epic: issue or comment, and what trek-e then does                   | VERIFIED | Third point. Own sample: 255 issues since #7868, 758 comments since 2026-12-29T23:00Z. 78 closed with "This report is valid", each with a row in an epic of 12-29 or 12-31 (66) or in #4629 (12). The 4 open ones with a row (#8029, #8032, #8063, #8066) all say "Fix it on its own". No case of trek-e sending a reporter to a comment instead of an issue. |
| 5   | The rank of the target's rules points to ADR-0030; resolving a thread needs approval       | VERIFIED | "These rules win on the terms of ADR-0030 (part Pull requests). Resolving a thread needs the approval of the author". `contribute-to-axoniq` uses the same short form. |
| 6   | Every quote of the new text stands word for word at its link                               | VERIFIED | Fetched through the API: #7675 review, #7127 reviews (both), #7210 review, #5818 review, #6943, #7830, comments 8225964270 (#7924) and 8241855953 (#7855). Nine quotes found, the two pre-existing ones of gate 4 included. |
| 7   | Description, refresh note and the rest unchanged; no other file outside `.planning/`       | VERIFIED | `git diff origin/main` shows only the edited places of the five edits in the skill, and besides the skill only the PLAN. |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### The commits

- SHA-256 of the skill at `d53efd7a` and `03fffcfb` is `0a13b3b1...e078`, the digest of the plan.
- `git diff d53efd7a HEAD` on the skill holds two hunks: one sentence of gate 4 (`79c91ed8`) and step 4 of the new block
  (`b10665f1`).
- The gate 4 sentence means what the block means: "After every merge or rebase go on with section Checks". The planned
  one reached the block only through conflicts in generated files.
- Step 4 now ends "after them every block of this section that fits the change". It agrees with gate 4, whose full test
  suite is one of these blocks ("for the commit that goes to review"), and with `upstream-contribution`, "Checks before
  every push and every text", which runs "each block whose heading fits the change". Reviews and the approval of the push
  stay with that skill, and the step no longer reads as the whole list.
- The merge `d14ae872` had no conflict resolution and changed neither the two skills nor ADR-0029 or ADR-0030.
- Prettier 3.10.3 leaves the file of HEAD unchanged.

### Steps of the new block against `next`

| Claim | Source read | Result |
| ----- | ----------- | ------ |
| `build:lib` leaves the compiled file of a removed source | `package.json` (`tsc -p tsconfig.build.json`, no clean script), `tsconfig.build.json` | holds |
| `git status` shows it as `??` | `.gitignore` has one line per source, none without a source now; `b1af5fe4a` and `87a7d731b` removed source and line together | holds |
| step 3 writes it into `docs/INVENTORY-MANIFEST.json` | `scripts/gen-inventory-manifest.cjs` | holds for a file directly in `bin/lib`, see info 1 |
| `GRAMMARS` lists the flags of some workflows, and the full suite can pass with one missing | `src/run-context.cts` on `next`, the same file at `72c6a90cba`, the record of UP-0036 | holds |
| a new setting needs a group, which the test checks | `tests/mcp-command-policy.test.cjs`, "each setting is in exactly one group" | holds |
| trek-e asks to "re-run lint and the affected tests" | review 5986909859 | holds |

### Required Artifacts and Key Links

| Item | Status | Details |
| ---- | ------ | ------- |
| `.claude/skills/contribute-to-gsd-core/SKILL.md`, contains the new heading | VERIFIED | `verify.artifacts` 1/1 |
| Pointer to ADR-0030, "win on the terms of ADR-0030" | WIRED | `verify.key-links` 1/1 |

Data-flow trace, probes and behavioral spot-checks: not applicable, the change is Markdown. Lint was not repeated: the
orchestrator runs it without the shell tests on this HEAD.

### Task text, point by point

- Points 1, 2, 4 and 5 are delivered, with two corrections of point 2 that the SUMMARY names.
- The choice of the impact (part of point 4) is left out and named, and is an open question.
- Point 3 (`workflow` scope) is left out. The SUMMARY says so plainly under "Not delivered": it is true, it is not
  delivered here, it belongs to `upstream-contribution`, and question 1 puts it to the author.
- No sentence of the skill, the task directory or the commit messages credits the author with a recommendation.

### Requirements Coverage

| Requirement | Description | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| UPS-03 | Upstream-first, publication after reviews and approval (ADR-0030) | SATISFIED | The skill points to ADR-0030 and keeps the approval for resolving a thread; no gate of ADR-0030 is weakened. |

### Review Questions of ADR-0029, about the whole skill

1. **One purpose:** yes. How work in gsd-core is done on top of `upstream-contribution`.
2. **Each rule written once:** yes. Step 4 words the choice of blocks much as `upstream-contribution` does (info 4).
3. **Links point to owners:** yes. The new links go to threads of the target; ADR-0030 is cited by name; nothing points
   back to a user of the skill.
4. **Name states the purpose:** yes, for the skill and for the new heading.
5. **Place:** yes. The new block stands in Checks between "One test file, while you write" and "Lint, for every change".
   Compared with gate 4 (read while planning, holds the rule and no commands) and a section of its own. The readers of
   Checks are those who run a branch before a push, and `upstream-contribution` sends them to every block whose heading
   fits. The neighbours are blocks headed by their condition ("for a change of ..."). The three issue points stand among
   the other points on what a report holds (info 2).

### Advisory (New Scope, Unevidenced)

None.

### Warnings

None. The warning of the first verification, that step 4 read as the whole list after a merge, is fixed by `b10665f1`.

### Info

1. The manifest reads `bin/lib` flat, and `src` has five subfolders. A leftover in a subfolder shows as `??` but is not
   written into the manifest. The step (delete it) stays right.
2. The epic point decides whether to open an issue at all, yet stands after the points on what a report holds. It also
   names no day of reading, unlike the title point, and rests on three days of practice, all on reports of one person.
3. The example "I found this by reading" stands beside the rule of `upstream-contribution` to verify a scenario end to
   end through the public API. The two do not contradict, but the point does not say that the check still applies.
4. "Every block of this section that fits the change" is close to the sentence of `upstream-contribution` on section
   Checks. The two agree.
5. Outside this task: open PR open-gsd/gsd-core#7675, head `72c6a90cba`, has no `--skip-validate` in the `GRAMMARS`
   entries of `quick` and `quick-batch`, the case that step 2 names. On `next`, `quick.md` and `quick-batch.md` call no
   `run` verb yet, so nothing breaks today.

The first verification also noted a repeat of "full test suite" in step 4 and a stale sentence in the SUMMARY. Both are
fixed.

### Anti-Patterns Found

None. No debt marker in the skill.

### Human Verification Required

None. Clarity of the new text is not judged here; the author alone confirms it (ADR-0044).

### Not checked

- The commands of the new block were not run in a gsd-core worktree; they were read against the sources.
- The empty-file trial of the plan on `gen-inventory-manifest.cjs --check` was not repeated.
- The full test suite of `72c6a90cba` was taken from the record of UP-0036, not run.
- The counts of the planner for the title point and the impact (pre-existing or left out) were not recounted.

---

_Verified: 2027-01-01T10:39:09Z_
_Verifier: Claude (gsd-verifier)_
