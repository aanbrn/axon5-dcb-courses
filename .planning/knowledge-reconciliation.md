# Knowledge reconciliation log

This log records each run of the `reconcile-knowledge` project skill (`.claude/skills/reconcile-knowledge/SKILL.md`).
The skill writes one section per run. The time in the heading of the last section is the baseline of the next run: it
reviews only the memories created or changed after that time. The log names only the memories that are routed out of
memory, never one that stays.

## 2026-12-10T07:45:17Z, quick task 261210-jq8

- The first reconciliation: a one-off audit of all memories. The approved table stayed in the chat.
- Reviewed: 40.
- To the repository: 19 (the `.claude/CLAUDE.md` section Working Rules 5, the skill `upstream-contribution` 8, the
  skill `orchestrate-gsd` 5, `scripts/lint.sh` 1).
- Deleted or moved to `.planning`: 11 (two of them leave todos).
- Stayed in memory: 10.
- Delete after the merge, in this order: `checkpoint-worktree-auto-removal`, `colima-docker-config`,
  `executor-context-by-path`, `fix-post-merge-gate-without-asking`, `flag-own-draft-prs`, `follow-gsd-strictly`,
  `forum-posting-typing-speed`, `frontend-state-management-open`, `full-check-after-fixes`, `gsd-agent-skills-pending`,
  `gsd-ship-only-for-phases`, `local-coderabbit-findings-predict-public`, `merge-without-waiting`, `no-half-measures`,
  `no-idle-upstream-pr-monitoring`, `no-milestone-audit-before-last-phase`, `qodana-recommended-skips-tests`,
  `queue-2026-12-10`, `resume-2026-12-02-up0004`, `review-mechanisms`, `run-ci-lint-locally-before-push`,
  `size-budget-is-a-proxy`, `test-fixtures-only-for-test-helpers`, `uat-batch-mechanical-checks`, `up0004-endgame-cap`,
  `upstream-post-checklist`, `upstream-pr-after-maintainer-reply`, `upstream-pr-human-reviewable-size`,
  `worktree-session-git-handling`, `zsh-echo-json`.
- Trim after the merge: none.
