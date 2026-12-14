---
phase: quick-261214-nzr
verified: 2026-12-14T00:00:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/261214-nzr-do-the-todo-planning-todos-pending-2026-12-14-run-fresh-agen/261214-nzr-PLAN.md"
  - ".planning/quick/261214-nzr-do-the-todo-planning-todos-pending-2026-12-14-run-fresh-agen/261214-nzr-SUMMARY.md"
  - ".planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md"
  - "docs/tooling.md"
covered_digest: "v4:sha256:e74786e095374e612b18429050168f7b9e72cdf7cc3e1cbc94eb6ebc48f85f8a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261214-nzr: Opus for fresh-agent reviews - Verification Report

**Goal:** Record in docs/tooling.md "Reviews" that fresh-agent review passes run on Opus by default and on Fable only when the author asks, align the reader-pass command that named sonnet, check whether REVIEW-BRIEF templates or the upstream-contribution and writing-for-readers skills name a model, and close the todo with an outcome.
**Status:** passed
**Re-verification:** No - initial verification (judged at HEAD 86469422, with the post-merge wording "name no model, so a change of the model is made here")

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Reader-pass block runs `claude -p` with `--model opus`; no Sonnet alias in a `--model` option | VERIFIED | docs/tooling.md:711 `claude -p --safe-mode --tools "" --no-session-persistence --model opus`; `grep -- '--model' docs/tooling.md` shows only opus (lines 641, 711, 721) and the Codex model; no `sonnet` anywhere in the file's `--model` options. Other flags and the Codex command unchanged. |
| 2 | The changed command was run from an empty directory and answered; the run sentence records Claude Code version and date | VERIFIED | docs/tooling.md:720-721: "Both commands were run with Claude Code 2.1.346 and codex-cli 0.177.1 on 2026-12-12, and the Claude command again with `--model opus` on Claude Code 2.1.346 on 2026-12-14." `claude --version` here prints 2.1.346, consistent. The live run itself was not repeated (per instruction); its record is in the SUMMARY (printed `OK`, run twice) and in the todo Outcome. |
| 3 | `**Which Claude model.**` paragraph states the default (Agent `model: "opus"`, `claude -p --model opus`), the Fable-on-request exception, the reason with numbers and source, and why Opus + Codex stay independent | VERIFIED | docs/tooling.md:640-648, directly after `**Why Codex.**`. Contains all four elements: default, `fable` only when the author asks, UP-0035 / quick 261214-ad2 / 2026-12-14 / three rounds / 130,000-180,000 tokens / limits hit too hard, and independence via Codex of another family. Last sentence (post-merge wording): "The review briefs in the skills `writing-for-readers` and `upstream-contribution` name no model, so a change of the model is made here." Accurate at HEAD: `git grep` for model names in `.claude/skills`, `docs/templates`, `docs/adr` finds nothing; `grep` over `.claude/skills/*/SKILL.md` finds none. |
| 4 | Skills, `docs/templates`, ADRs, GSD templates name no Claude model; the todo outcome says so and names the historical briefs left unchanged | VERIFIED | Re-ran the check: no Claude model name in skills, templates or ADRs (only the Codex `--model gpt-6.2-sol` in ADR-0004). `.claude/gsd-core/templates` has only `retrospective.md:31` "Model mix" cost field; no review brief. Outcome section contains "name no Claude model", `.claude/gsd-core/templates`, and the Left-unchanged bullet naming the 261214-ad2 brief and earlier Sonnet-alias plans. upstream-contribution still sends the reader to docs/tooling.md "Reviews" (lines 18, 38, 47, 109). The plan's key link from writing-for-readers to docs/tooling.md is intentionally gone (sibling 261214-nzs, author decision); the paragraph wording was adjusted to match and no longer claims such a link. |
| 5 | Todo under `.planning/todos/completed/` with `status: completed`, `completed:` date, `## Outcome (date)` whose first sentence answers the todo; closing commit records the pending file as `D` | VERIFIED | Completed file has `completed: 2026-12-14`, `status: completed`, `## Outcome (2026-12-14)` opening "docs/tooling.md "Reviews" now says that the fresh-agent fact passes and reader passes run on Opus by default and on Fable only when the author asks, and the reader-pass command uses `--model opus`." Pending path absent. `git show --name-status --no-renames 75863691` lists `D .planning/todos/pending/...` and `A .planning/todos/completed/...`. |
| 6 | `checkToolingInventory spotlessCheck` and `scripts/lint.sh` pass on committed content | VERIFIED (by record) | Not re-run here (docs-only change; heavy gates). SUMMARY records BUILD SUCCESSFUL, 13/13 lint steps and the pre-commit hook on all three commits (cd5e3913, 693b48d9, 75863691, all present in history). Text inspected: British spelling, no serial comma, ISO dates, wrapped at 120 columns, consistent with Vale style. No contrary evidence found. |

**Score:** 6/6 truths verified (0 behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `docs/tooling.md` | Model rule + reader-pass command on Opus, contains `**Which Claude model.**` | VERIFIED | Present, substantive, wired (referenced by upstream-contribution skill) |
| `.planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md` | Closed todo, contains `## Outcome (` | VERIFIED | Present with all required keys and bullets |

### Key Link Verification

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| upstream-contribution SKILL.md | docs/tooling.md "Reviews" | WIRED | Lines 18, 38, 47, 109 |
| writing-for-readers SKILL.md | docs/tooling.md | INTENTIONALLY REMOVED | Skill made self-contained by sibling 261214-nzs; the model paragraph's last sentence reworded in 86469422 to not depend on it |
| Todo Outcome | docs/tooling.md "Reviews" | WIRED | Outcome names the section and the changed command |

### Requirements Coverage

No requirement IDs declared (`requirements-completed: []`).

### Anti-Patterns Found

None. No TBD/FIXME/XXX markers introduced; docs-only change.

### Human Verification Required

None.

### Gaps Summary

No gaps. Goal achieved at HEAD: the rule is recorded in docs/tooling.md, the reader-pass command is aligned to Opus and its run recorded, the model-name check was done and reported, and the todo is closed with an outcome.

---

_Verified: 2026-12-14_
_Verifier: Claude (gsd-verifier)_
