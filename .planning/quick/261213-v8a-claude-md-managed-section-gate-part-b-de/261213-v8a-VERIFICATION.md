---
phase: quick-261213-v8a
verified: 2026-12-13T17:30:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".planning/quick/261213-v8a-claude-md-managed-section-gate-part-b-de/261213-v8a-PLAN.md"
  - ".planning/quick/261213-v8a-claude-md-managed-section-gate-part-b-de/261213-v8a-SUMMARY.md"
  - "docs/adr/0028-generated-claude-md-sections.md"
  - "docs/tooling.md"
  - "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
covered_digest: "v4:sha256:a6a7251752faf6750ffcd2ebe11906b474668a84d4836d22f5557f482e74c076"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261213-v8a: CLAUDE.md managed-section gate, part B, verification report

**Goal:** a PreToolUse hook that denies changes of text between GSD markers of `.claude/CLAUDE.md` and says where to write instead, with an `env -i` shell test; the "Generated sections." rule; ADR-0028; `docs/tooling.md` mentions; the reconcile-knowledge step fix; the UP-0034 record of the comment; the Workaround/Impact updates of six upstream records.
**Verified:** 2026-12-13, on HEAD 5f10ec4f (commits 810cd54c, ca1f31da, 004a4cdd).
**Status:** passed
**Re-verification:** No, initial verification. No tracked file was edited and nothing was committed.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | An Edit, Write or MultiEdit changing text between GSD markers of a CLAUDE.md is denied, with a reason that names the section, where it belongs, the regeneration command and the no-routing-line sentence | VERIFIED | I drove the hook with JSON on stdin against the real `.claude/CLAUDE.md`. An Edit of `## Project Skills` gave `deny` naming section `skills` and "the description in the front matter of each skill's SKILL.md". An Edit in the project section gave `deny` naming `.planning/PROJECT.md`. An Edit in the profile section gave `deny`. A Write that changed a section gave `deny`. A MultiEdit with one outside and one inside edit gave `deny`. Removing `<!-- GSD:skills-end -->` gave `deny` ("would break the markers", line 425). Every reason carries `generate-claude-md` and "needs no routing line". Also `deny` for a symlink `AGENTS.md`, a `Claude.MD` copy, and a relative `CLAUDE.md` resolved against `cwd`. |
| 2 | An edit outside the markers, a file not named CLAUDE.md, and a CLAUDE.md without markers get no decision; an uncomputable result asks when markers exist; malformed input asks; the hook never answers allow | VERIFIED | An Edit of `**Captured output.**` gave empty output, exit 0. A Write that kept every section and changed hand text gave empty output. `/tmp/x.md` gave empty output. Garbage stdin gave `ask` ("not a JSON object"). An `old_string` that is not found, on a file with markers, gave `ask`. All exits were 0, and no output contained `allow`. The hook source has no `allow` path: `answer` takes only `ask` or `deny`, and an EXIT trap turns an undecided exit into an ask. |
| 3 | `.claude/settings.json` registers the hook once as a third PreToolUse group (Edit\|Write\|MultiEdit, bash, script under `${CLAUDE_PROJECT_DIR}`, timeout 30, onFailure block); the two ADR-0015 groups are byte for byte unchanged; the shell test checks the registration with `env -i` | VERIFIED | The plan's jq filter printed 1. `.hooks.PreToolUse | length` printed 3. `sha256(jq -c '.hooks.PreToolUse[0:2]')` is `4c6b24dd…95b2`, equal to the baseline. `disableAllHooks` is null. The test (`scripts/governance/test-deny-claude-md-managed-edit.sh`) has 3 `env -i` occurrences and a registration case. I ran it: `57 passed, 0 failed`. Both scripts are tracked as 100755. |
| 4 | Working Rules ends with the bullet "Generated sections."; the first 522 lines of `.claude/CLAUDE.md` are byte for byte those of 3d537a6e; the `claude-md` lint step stays green | VERIFIED | `head -n 522` of the current file and the whole file at 3d537a6e both hash to `fe76882d…6c35`. The diff against 3d537a6e is only the 7 appended lines, in Working Rules, with the literal `<name>` marker form and a link to ADR-0028. `mise x -- scripts/lint.sh claude-md` printed "7 sections equal what generate-claude-md writes (GSD 1.24.0)" with 1 passed, 0 failed, 0 skipped. |
| 5 | ADR-0028 records the strict gate and the hook with options, consequences and confirmation; `docs/tooling.md` names the hook and links ADR-0028 in the Lint bullet and in Tracked Claude Code files; reconcile-knowledge no longer prescribes a regeneration of the skills markers alone | VERIFIED | I read ADR-0028 in full. It has accepted status, date 2026-12-13, Context, Drivers, four Considered Options, Decision Outcome with parts A and B and three sub-decisions, Consequences, Confirmation, Pros and Cons, and More Information. It has no aggregates or "In this project" subsection and no workaround marker. `docs/tooling.md` mentions the hook and ADR-0028 twice in the Lint bullet and twice in Tracked Claude Code files. The reconcile-knowledge diff replaces "marker-only regeneration of the Project Skills table" with "regeneration of the whole `.claude/CLAUDE.md`", and its front matter is unchanged. |
| 6 | UP-0034 records the comment of 13:39:26Z with the skills-section case and commits 9ae2d94b, 5d73cf95, d1cfa670, 11dce00, and its body verbatim, equal to the live body | VERIFIED | The plan's `diff` of `gh api --method GET repos/open-gsd/gsd-core/issues/comments/7673320869 --jq '.body \| rtrimstr("\n")'` against the four-backtick block in UP-0034 printed nothing, exit 0. The live comment has `created_at` and `updated_at` 2026-12-13T13:39:26Z and `html_url` `…/issues/7206#issuecomment-7673320869`. UP-0034 lines 412 to 420 name the link, the time and all four commits. |
| 7 | The Workaround sections of UP-0022, 0023, 0024, 0025, 0027, 0034 and the Impact paragraphs of 0022, 0023, 0024, 0025, 0034 cite the decision of 2026-12-13 (ADR-0028); every record keeps `workaround: false` and carries no marker | VERIFIED | The Workaround sections contain 2026-12-05 0 times and ADR-0028 once each in all six records. The Symptom/Impact sections have 0 stale phrases and 1 ADR-0028 mention in each of the five. Front matter in all six has `workaround: false`, `updated: "2026-12-13"`, `status: "reported"`. `UPSTREAM: UP-[0-9]` appears 0 times in CLAUDE.md, tooling.md, ADR-0028 and both scripts. I read the diffs of UP-0022, 0025 and 0027; they read correctly and keep the facts the plan said to keep. |
| 8 | Gates pass with no suppression, baseline or skipped step; nothing is published upstream | VERIFIED | `mise x -- ./gradlew spotlessCheck checkClaudeAskRules checkAdrs checkUpstreamRecords checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` ended BUILD SUCCESSFUL (some tasks came from the build cache). `scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script` passed 6 of 6. There is no `shellcheck disable` in either script. All `gh` calls I ran were GET. The SUMMARY reports a full `scripts/lint.sh` run of 13/13; I did not repeat that 330 s run. |

**Score:** 8/8 truths verified, 0 behavior-unverified.

## Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `scripts/governance/deny-claude-md-managed-edit.sh` | VERIFIED | 320 lines. Real jq computation of the after-text, with the same marker grammar as the lint step. It has an EXIT trap, a static ask when jq is missing, and `claude_md_where`. |
| `scripts/governance/test-deny-claude-md-managed-edit.sh` | VERIFIED | 369 lines, 57 cases, `env -i`, compares `claude_md_where` with the lint.sh copy, checks the registration. |
| `.claude/settings.json` | VERIFIED | Third group present. |
| `.claude/CLAUDE.md` | VERIFIED | The bullet contains `**Generated sections.**`. |
| `docs/adr/0028-generated-claude-md-sections.md` | VERIFIED | Substantive and complete. |
| `docs/tooling.md` | VERIFIED | Mentions in both places. |
| `docs/upstream/0034-…md` | VERIFIED | Contains `issuecomment-7673320869` and the body block. |

## Key Link Verification

| From | To | Status | Details |
|------|----|--------|---------|
| settings.json | the hook script | WIRED | The args name `${CLAUDE_PROJECT_DIR}/scripts/governance/deny-claude-md-managed-edit.sh`, and the script exists with mode 100755. |
| the hook | `scripts/lint.sh` | WIRED | The shell test case "claude_md_where is byte for byte the function of scripts/lint.sh" passed. |
| the shell test | settings.json | WIRED | The registration case passed against the real file. |
| CLAUDE.md, tooling.md, UP-0034 | ADR-0028 | WIRED | Links present. |

## Behavioral Spot-Checks

| Behavior | Result | Status |
|----------|--------|--------|
| Hook shell test | 57 passed, 0 failed, 3.8 s | PASS |
| Edit inside a managed section is denied (6 variants, 3 tool types) | deny | PASS |
| Edit outside, Write that keeps sections, non-CLAUDE.md file | empty output | PASS |
| Symlink, mixed case name, relative path | deny | PASS |
| Not-found `old_string` on a file with markers | ask | PASS |

## Anti-Patterns

No TBD, FIXME or XXX in the new scripts or ADR. No stubs. Working tree: only the untracked SUMMARY.md, and my manual hook runs used a temporary directory that I removed.

## Requirements Coverage

AIDEV-03, CICD-08, DOC-03 and UPS-01 are all supported by the evidence above.

## Human Verification Required

None. One note, not a gap: Claude Code reads hooks when a session starts, so the hook acts in sessions started after the merge. Registration in a live session was not exercised. That is outside what can be checked here, and the shell test plus my stdin runs cover the hook's behavior.

## Gaps Summary

None.

---

_Verified: 2026-12-13_
_Verifier: Claude (gsd-verifier)_
