---
phase: quick-261201-vdf
plan: 01
subsystem: ci
tags: [renovate, ci, rebase]
requires: []
provides:
  - Renovate rebases manual pull requests only on conflict; D-12 automerge pull requests keep `auto`
affects: [renovate.json5, docs/tooling.md, .planning/PROJECT.md]
tech-stack:
  added: []
  patterns: ["last package rule with matchJsonata on the settled automerge value"]
key-files:
  created: []
  modified: [renovate.json5, docs/tooling.md, .planning/PROJECT.md]
key-decisions:
  - "Renovate rebases the pull requests it does not automerge only when they conflict; automerge pull requests keep auto; prHourlyLimit and prConcurrentLimit stay at their defaults"
requirements-completed: [CICD-04]
metrics:
  duration: 25min
  completed: 2026-12-01
status: complete
commits: 2
plan_head_before: 552234d7244dd3d03db6a6ab0cbf9a2c77b8c2d5
plan_head_after: 033d50adad33da927c2979f66541d4485707ad2b
actuals:
  tokens: 9000
  tasks: 2
  commits: 2
---

# Phase quick-261201-vdf Plan 01: Stop Renovate rebase churn Summary

Renovate now rebases a pull request it does not automerge only when it conflicts with `main`, through a last package rule matching `automerge = false` and a matching `vulnerabilityAlerts` key. D-12 automerge pull requests keep `auto`.

## Commits

| Task | Commit | Message |
| ---- | ------ | ------- |
| 1 | d1266ed (`d1266ed756da06cfa92051627cab726a3b78ec76`) | `ci(renovate): rebase manual Renovate pull requests only when they conflict` |
| 2 | 033d50a (`033d50adad33da927c2979f66541d4485707ad2b`) | `docs: record the Renovate rebase decision` |

Nothing is pushed. Branch of the worktree: `worktree-agent-a6f1318978d9f71ad`.

## Renovate evidence

Fixture: a scratch `mise.toml` with `"npm:prettier" = "3.10.0"` (newest release 3.10.1, checked with `npm view`) and
`"npm:@upstash/context7-mcp" = "4.7.3"`, committed in its own `git init` repository next to a copy of `renovate.json5`.
Run: `LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local --dry-run=lookup --enabled-managers=mise` (Renovate
44.259.1). Logs: `.../scratchpad/exec/rebase-base.log` and `.../scratchpad/exec/rebase-after.log`.

Base (pre-change file):

```text
npm:@upstash/context7-mcp minor automerge=false rebaseWhen=auto
npm:prettier patch automerge=true rebaseWhen=auto
null lockFileMaintenance automerge=false rebaseWhen=auto
```

jq gate: `false`, exit 1.

After (committed file):

```text
npm:@upstash/context7-mcp minor automerge=false rebaseWhen=conflicted
npm:prettier patch automerge=true rebaseWhen=auto
null lockFileMaintenance automerge=false rebaseWhen=conflicted
```

jq gate: `true`, exit 0.

## Verification

All commands ran from the worktree root, each on its own.

Task 1, ran on the working tree that became `d1266ed`:

| Command | Result |
| ------- | ------ |
| `mise x -- renovate-config-validator --strict renovate.json5` | "Config validated successfully against 1 file(s)" (validated as global config; an RE2 native-module warning is environmental and pre-existing) |
| Task 1 `<automated>` grep gates (rule count 1, `rebaseWhen` rule line 1, `vulnerabilityAlerts` key 1, no top-level `rebaseWhen`, rule after the last `automerge:` line) | pass |
| `awk '/matchJsonata: \["automerge = false"\]/{f=1;next} f&&/^[[:space:]]*description:/{c++} END{print c+0}' renovate.json5` | 0, the rule is last |
| `git diff -U0 23981df -- renovate.json5` non-comment lines | 1 removed, 6 added non-blank (7 with the blank separator line between the rules, which the plan's count leaves out) |
| fixture jq gate, base and after | exit 1 and exit 0 (see above) |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL |
| `mise x -- typos --isolated --config _typos.toml --force-exclude renovate.json5` | exit 0 |
| `mise x -- editorconfig-checker` | exit 0 |
| `mise x -- reuse lint` | compliant |
| lefthook pre-commit at commit (format, gitleaks, reuse, typos) | pass |

Task 2, ran on the working tree that became `033d50a` (on top of `d1266ed`):

| Command | Result |
| ------- | ------ |
| `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL |
| `mise x -- vale --no-global --config .vale.ini docs/tooling.md` | 0 errors, 0 warnings, 0 suggestions |
| `mise x -- typos --isolated --config _typos.toml --force-exclude docs/tooling.md .planning/PROJECT.md` | exit 0 |
| `mise x -- editorconfig-checker` | exit 0 |
| `mise x -- reuse lint` | compliant |
| Notes and Key Decisions greps (`rebaseWhen` >= 1, `rebase/retry` >= 1, `prConcurrentLimit` 1, Key Decisions `rebaseWhen` 1) | pass |
| `git diff --name-only 23981df..HEAD` | exactly `renovate.json5`, `docs/tooling.md`, `.planning/PROJECT.md`, `261201-vdf-PLAN.md` |
| lefthook pre-commit at commit (format, gitleaks, reuse, typos, vale) | pass |

Qodana: not run. No Kotlin or Gradle file changed, so verify-touched-modules section 3 does not apply.

## Deviations from Plan

None. The plan executed as written. The commit trailer names `Claude Sonnet 5.5`, the model that ran the task, as the
conversation's attribution instruction says; the dispatch prompt asked for `Claude Opus 5.5`.

## Governed file

This branch changes `renovate.json5` (`governance/governed-paths.txt` line 145), edited with the Edit tool. The
merge hook asks the author before it reaches the main checkout, and the pull request needs the `governance-approved`
label (`scripts/governance/check-pr.sh`).

## Follow-ups for the author

- After the merge, check the Rebasing line of the open manual Renovate pull requests (#20, #27, #28, #35, #44, #47 at
  planning time). It should change from "Whenever PR is behind base branch" to "Whenever PR becomes conflicted", and
  they should stop getting rebase pushes when `main` moves.
- Merge a manual Renovate pull request by ticking its rebase/retry checkbox first, not with GitHub's Update branch
  button.
- If CI still queues, `commitHourlyLimit` is the next lever, at the cost of slower automerge.

## Known Stubs

None.

## Self-Check: PASSED

- `renovate.json5`, `docs/tooling.md` and `.planning/PROJECT.md` carry the changes.
- Commits `d1266ed` and `033d50a` are ancestors of HEAD, and the tree is clean.
