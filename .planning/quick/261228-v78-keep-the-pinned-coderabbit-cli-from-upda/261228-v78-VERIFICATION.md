---
phase: quick-261228-v78
verified: 2026-12-28T15:57:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/upstream-contribution/SKILL.md"
  - ".planning/quick/261228-v78-keep-the-pinned-coderabbit-cli-from-upda/261228-v78-PLAN.md"
  - ".planning/quick/261228-v78-keep-the-pinned-coderabbit-cli-from-upda/261228-v78-SUMMARY.md"
  - "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
  - "docs/tooling.md"
covered_digest: "v4:sha256:2f41009a94ec78def57e1361ed43b47d820e5a683ec37b129104b7b6b4ea4b9b"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261228-v78: Verification Report

**Task goal:** A local CodeRabbit review runs the pinned CLI and leaves it pinned.
**Verified:** 2026-12-28T15:57:00Z, at `ea9b3295` (same tree as `15570316`, `d0feb358`)
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Every call of the CLI in the command block of the skill runs with the automatic update off | VERIFIED | The calls were taken out of the skill as written, their arguments replaced with `doctor`, and run: both printed "Auto-update is disabled". The variable was not set in the calling environment. Control runs: unset, `1` and `TRUE` print "Auto-update is eligible", only `true` prints "disabled". |
| 2 | The version check before and after each run stays, and a mismatch stops the review until the pin is installed again | VERIFIED | Skill lines 302-307: compare before each run, "On a mismatch, the review does not run", `mise install --force http:coderabbit` from `mise.upstream.lock`, "the check repeats", "Check again after each run". |
| 3 | ADR-0030 holds the decision, its reason and its facts | VERIFIED | Lines 170-181: the exact value `true`, `1` ignored, undocumented, both answers of `coderabbit doctor`, both reviews of 2026-12-28. Consequence (lines 301-302) and update note (370-371) agree. See "Facts of the two reviews" below. |
| 4 | `docs/tooling.md` says what a person has to know, and nothing false | VERIFIED | Lines 875-877: a review replaces the pinned binary unless the update is turned off, and the reviews of the author's agent turn it off (ADR-0030). The false sentence "names no setting that turns this off" is gone, and no other tracked text outside history says it. |
| 5 | No rule of the replaced passages is lost, and the checks pass on the last commit | VERIFIED | `git diff b69be943` compared passage by passage (below); checks in "Behavioral Spot-Checks". |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Lost-rule comparison against `b69be943`

| Rule or fact of the old text | Where it stands now |
| ---------------------------- | ------------------- |
| Compare the version with the pin before each run and again after it | Skill bullet |
| Reinstall with `--force` from the lock, repeat the check, a mismatch stops the review | Skill bullet, and ADR-0030 for the wait |
| `coderabbit update` is never run | ADR-0030; `docs/tooling.md` "Never run `coderabbit update`" (the second copy in the same paragraph was removed) |
| Ignore the skills prompt and the update banner | `docs/tooling.md`, kept |
| Facts of UP-0025 and UP-0024 with their dates | ADR-0030, kept word for word. The two links from `docs/tooling.md` went with the sentence they supported |
| Pointer of the skill to its owner | Skill bullet, kept and extended |

### Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `.claude/skills/upstream-contribution/SKILL.md` | VERIFIED | `verify.artifacts` passed; the variable stands in front of both calls |
| `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` | VERIFIED | `verify.artifacts` passed |
| `docs/tooling.md` | VERIFIED | `verify.artifacts` passed |

### Key Link Verification

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| skill | ADR-0030 | WIRED | `verify.key-links` reported "Pattern not found" because the bullet name wraps across lines 305-306 of the skill. Read by hand: "ADR-0030 (bullet The CodeRabbit CLI and its version)". |
| `docs/tooling.md` | ADR-0030 | WIRED | Pattern found |

Data-flow trace (Level 4): not applicable, documents only.

### Behavioral Spot-Checks

No CodeRabbit review was started and `coderabbit update` was not run. The CLI printed `1.0.0`, the pin, before and
after the runs.

| Check | Result | Status |
| ----- | ------ | ------ |
| First `<automated>` check of task 1 (`doctor` through the calls of the skill) | "disabled" twice, exit 0 | PASS |
| First `<automated>` check of task 2 (only the skill and ADR-0030 name the variable; the new sentence is on the page) | exit 0 | PASS |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --rerun-tasks --no-build-cache --console=plain` | `BUILD SUCCESSFUL`, 43 of 43 tasks executed | PASS |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 17 steps passed, 0 failed | PASS |
| `shell-tests-and-isolation` | Not rerun. Reported passed on `15570316`; `git rev-parse` gives the same tree for `15570316` and `HEAD` | Accepted |
| Qodana | Not run: no Kotlin or Gradle file changed (verify-before-commit, section 3) | Not applicable |

### Facts of the two reviews of 2026-12-28

These are history and could not be replayed. What is on this machine agrees with them:

- The CLI log of the 15:25Z review that the plan cites is no longer there; the oldest log left is from 15:49Z.
- The pinned binary was last written at 14:58:12Z, right after a review record of 14:53Z (the replacement and the
  reinstall), and was not written again, although review records exist from 15:27Z and 15:45Z. The records do not show
  whether those runs set the variable.
- The release `1.20261221.1` exists (HTTP 200 for its `SHA256SUMS`).

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| UPS-03 | SATISFIED (already complete since Phase 2) | The change keeps the local review of an upstream patch on the pinned CLI |

### Review questions of ADR-0029, whole artifacts

| Question | ADR-0030 | `upstream-contribution` | `docs/tooling.md` |
| -------- | -------- | ----------------------- | ----------------- |
| 1. One purpose, one reason to change | yes: what an upstream text or patch passes before it leaves, and why | yes: the steps that carry ADR-0030 out | yes: the tools and how a person installs, runs and updates them |
| 2. Every rule only here | no, older overlap (F-1, F-2); yes for what this change adds | no, older overlap (F-1, F-4) | no, older overlap (F-1, F-2, F-3) |
| 3. Links point to owners | yes: no link added; the update note names the skill, as earlier update notes do (records cite) | yes | yes: cites ADR-0030; two unused links removed |
| 4. Name states the purpose | yes | yes | yes |
| 5. Right place | yes: the bullet already owns the CLI and its version | yes: the agent that runs a review passes through this block; `mise.upstream.toml` is not read in the upstream clone, and `update-dependencies` is read only when the pin moves | yes: the Install paragraph already tells what can move the pin |

### Findings (older than this change, none blocking)

None of these was added or widened by the change. ADR-0029 counts a "no" as a finding, so they are listed for the
orchestrator and the author.

| ID | Severity | Finding |
| -- | -------- | ------- |
| F-1 | Warning | The limits of the Free plan stand in ADR-0030 (More Information), in `docs/tooling.md` ("Plan and limits") and, for the hourly limit, in the skill (line 314). |
| F-2 | Warning | `coderabbit update` is never run: stated in ADR-0030 and again in `docs/tooling.md`. |
| F-3 | Warning | `docs/tooling.md`, the intro and "How it runs and what to expect", restate when ADR-0030 runs the review and what happens to findings. |
| F-4 | Info | The skill restates the rule that the version is compared before each run, which ADR-0030 also states. The check after a run stands only in the skill. |

Info: the clause of the skill "because a release that ignores the variable replaces itself during a run" is a short
form of the reason in ADR-0030. It is needed to say why the check repeats, and the bullet names the ADR as the owner.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` in the added lines. Vale reports one warning in ADR-0030 at line 84, outside
the changed passages.

### Human check (not judged here)

The plan's `<human-check>` asks the author to read three passages: the bullet "The CodeRabbit CLI and its version" of
ADR-0030, the first bullet under the command block of the skill, and the end of the Install paragraph of
`docs/tooling.md`. The verifier template would set `human_needed` for such an item. The task for this verification
says that the author does the reading in the merge approval, which the orchestrator asks for, and that the status
follows the machine-provable goal. So it is noted here and not listed under `human_verification`. The merge approval
has to include it.

---

_Verified: 2026-12-28T15:57:00Z_
_Verifier: Claude (gsd-verifier)_
