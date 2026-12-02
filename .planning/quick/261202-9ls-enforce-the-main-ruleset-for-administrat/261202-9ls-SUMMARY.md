---
phase: quick-261202-9ls
plan: 01
subsystem: ci-governance
tags: [github-ruleset, openssf-scorecard, branch-protection, adr]
requires: []
provides:
  - "main ruleset without bypass actors and with stale review dismissal (declared, not yet applied)"
affects: [settings-drift workflow, ADR-0001, ADR-0003, GH-06]
key-files:
  modified:
    - .github/rulesets/main.json
    - scripts/apply-github-settings.sh
    - scripts/test-apply-github-settings.sh
    - docs/adr/0003-governance-gate-trust-boundary.md
    - docs/adr/0001-workflow-permissions-and-required-checks.md
    - .planning/REQUIREMENTS.md
    - .planning/PROJECT.md
    - docs/tooling.md
decisions:
  - "The main ruleset declares no bypass actor and dismisses stale reviews on push; zero approvals, no code-owner review and no last-push approval stay"
requirements: [GH-06]
completed: 2026-12-02
status: complete
commits: 3
plan_head_before: dd94679b2114bf989c7aac6edb09453990e23a5e
plan_head_after: ec2a9c2
actuals:
  tokens: 30000
  tasks: 3
  commits: 3
---

# Phase quick-261202-9ls Plan 01: Enforce the main ruleset for administrators Summary

The declared `main` ruleset now has an empty `bypass_actors` list and `dismiss_stale_reviews_on_push: true`, the settings script reports an empty bypass list as `none`, the tests prove every new drift case, and ADR-0003, ADR-0001, GH-06, the PROJECT.md Key Decisions and `docs/tooling.md` record the decision and why the Scorecard score stays 4.

## Commits

| Task | Commit    | Message                                                                           |
| ---- | --------- | --------------------------------------------------------------------------------- |
| 1    | `0f69f20` | ci(ruleset): apply the main ruleset to administrators and dismiss stale reviews   |
| 2    | `c9d4e6f` | docs(adr): record that the main ruleset binds administrators                      |
| 3    | `ec2a9c2` | docs(tooling): record the Branch-Protection score of the main ruleset             |

Branch `worktree-agent-ac780204782b4d78d`, base `dd94679`. Nothing pushed.

## What changed

- `.github/rulesets/main.json`: `"bypass_actors": []` (key kept, so the `PUT` body clears the live actor and `proj` keeps comparing it) and `dismiss_stale_reviews_on_push: true`. Every other key is unchanged from 065e5b7 (jq-gated).
- `scripts/apply-github-settings.sh`: `print_bypass_actors` prints `ruleset <name> bypass actors:` and then `  none` for an empty list, otherwise the per-actor lines. The "confirm the repository admin role" heading is gone.
- `scripts/test-apply-github-settings.sh`: three apply assertions replaced; the old "a missing bypass actor is drift" test replaced by "a bypass actor on the live ruleset is drift", "a live ruleset without the bypass_actors field is drift" (fail closed) and "stale review dismissal switched off is drift"; new section "the live ruleset before admin enforcement" with `--dry-run` (no writes) and `--apply` (exactly one `PUT repos/owner/repo/rulesets/42`). 107 assertions became 125.
- ADR-0003: amendment of 2026-12-02 (decision, no-bypass consequence and the never-bypass rule, Scorecard tier reasoning, the author's apply step), option 3 sentence rewritten, More Information bullet, extended When to revisit, `date: "2026-12-02"`. ADR-0001: Consequences bullet linking ADR-0003, new More Information section, `date: "2026-12-02"`.
- GH-06 reworded (still complete); one new Key Decisions row in PROJECT.md; one `Branch protection.` bullet at the end of `docs/tooling.md` Notes.

## Governed files

`.github/rulesets/main.json` and `scripts/apply-github-settings.sh` are governed. The ADR-0015 merge hook asks the author before they reach the main checkout, and the pull request needs the `governance-approved` label. Both were changed with the Edit tool.

## GitHub and alerts

Nothing was written to GitHub: the only call against the real repository was the read-only `--dry-run`. No alert was dismissed (alert #1 stays open at score 4, with the administrators and stale-dismissal warnings expected to disappear after the apply). Nothing was pushed. GH-06 stays complete with its new wording. `config/**`, `scripts/ci/**`, `.github/workflows/**`, `.github/actions/**`, `mise.toml` and `mise.lock` are unchanged (empty diff against 065e5b7), so the TestKit suite skips on the pull request. Qodana (verify-touched-modules section 3) does not apply: no Kotlin or Gradle file changed.

## Verification

Commands ran from the worktree root. "On" names the commit whose content was checked.

| Command | Result | On |
| ------- | ------ | -- |
| `jq -e` gate on `main.json` (empty bypass list, the planned `pull_request` parameter object) | `true` | 0f69f20 content |
| jq diff of `main.json` against 065e5b7 without `bypass_actors` and `dismiss_stale_reviews_on_push` | empty diff (REST-UNCHANGED) | 0f69f20 |
| `grep -c` of the old assertions and heading (`RepositoryRole 5 mode=pull_request`, `a missing bypass actor is drift`, `confirm the repository admin role`) | 0, 0, 0 | 0f69f20 |
| `bash scripts/test-apply-github-settings.sh` | 125 passed, 0 failed | 0f69f20 |
| `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | exit 0 | 0f69f20 and ec2a9c2 |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | 0f69f20 content |
| `mise x -- editorconfig-checker` | exit 0 | 0f69f20, c9d4e6f, ec2a9c2 |
| `bash scripts/apply-github-settings.sh --dry-run --only ruleset --repo aanbrn/axon5-dcb-courses` | exit 0, exactly the two planned differences, output below | 0f69f20 |
| `mise x -- ./gradlew checkAdrs :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | c9d4e6f content |
| `mise x -- vale --no-global --config .vale.ini docs/adr/0003-governance-gate-trust-boundary.md docs/adr/0001-workflow-permissions-and-required-checks.md` | 0 errors, 0 warnings, 0 suggestions in 2 files | c9d4e6f content |
| `mise x -- typos --isolated --config _typos.toml --force-exclude <the two ADRs, REQUIREMENTS.md, PROJECT.md>` | exit 0 | c9d4e6f content |
| `mise x -- actionlint` | exit 0 | ec2a9c2 (HEAD) |
| `mise x -- zizmor --no-progress .github/workflows .github/actions` | exit 0 (see deviation 1) | ec2a9c2 |
| `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | exit 0 | ec2a9c2 |
| `mise x -- editorconfig-checker` | exit 0 | ec2a9c2 |
| `mise x -- reuse lint` | 952 / 952 files, compliant with REUSE 3.3 | ec2a9c2 |
| `git ls-files -z \| xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` | exit 0 | ec2a9c2 |
| `git ls-files -z -- '*.md' \| xargs -0 -r mise x -- vale --no-global --config .vale.ini` | 0 errors, 0 warnings, 0 suggestions in 63 files | ec2a9c2 |
| Renormalisation: copy of the index, `GIT_INDEX_FILE=<copy> git add --renormalize .`, then `git diff --cached --exit-code --stat` | exit 0, empty diff | ec2a9c2 |
| `mise x -- renovate-config-validator --strict renovate.json5` | exit 0, "Config validated successfully" (the RE2 native-module warning is an environment quirk of the mise install) | ec2a9c2 |
| `docker compose config --quiet` | exit 0 | ec2a9c2 |
| `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' \| xargs -0 -r -n1 bash` | exit 0; 11 scripts, 0 failures (`test-apply-github-settings.sh`: 125 passed) | ec2a9c2 |
| `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | ec2a9c2 (HEAD) |
| `git diff --name-only 065e5b7..HEAD -- config scripts/ci .github/workflows .github/actions mise.toml mise.lock` | empty | ec2a9c2 |
| `git diff --name-only 065e5b7..HEAD` | the eight planned files plus `261202-9ls-PLAN.md` | ec2a9c2 |

Live dry-run output (read-only, nothing written):

```text
repository: aanbrn/axon5-dcb-courses, mode: dry-run, sections: ruleset
ruleset main: update
    @@ -1,9 +1,3 @@
     {
    -  "bypass_actors": [
    -    {
    -      "actor_id": 5,
    -      "actor_type": "RepositoryRole",
    -      "bypass_mode": "pull_request"
    -    }
    -  ],
    +  "bypass_actors": [],
       "conditions": {
    @@ -30,3 +24,3 @@
             ],
    -        "dismiss_stale_reviews_on_push": false,
    +        "dismiss_stale_reviews_on_push": true,
             "require_code_owner_review": false,
1 delta(s); nothing written (dry-run)
```

Vale reported no warnings anywhere.

## Deviations from Plan

1. **[Environment] zizmor token.** The plan's command prefix `GH_TOKEN="$(gh auth token)"` was left off: the sandbox refuses git-named command forms it cannot verify, and the session environment already carries `GH_TOKEN` (`gh auth status` shows the account logged in through it). zizmor ran with that token and exited 0.
2. **[Placement] Test section.** The new "live ruleset before admin enforcement" section sits at the end of the "ruleset comparison" section, before the "security toggles" section header, which is where the plan puts it.

No auth gates, no stubs, no new threat surface. Tracer feedback gate: the Task 1 end-to-end checks (jq gates, test suite, live dry-run) all passed before the docs tasks started.

## Decision line for STATE.md

`[Quick 261202-9ls]: the main ruleset declares no bypass actor (its rules and required contexts bind administrators) and dismisses stale reviews on push; zero approvals, no code-owner review and no last-push approval stay for the single maintainer (ADR-0003 amendment of 2026-12-02); Scorecard Branch-Protection stays 4; the author applies the ruleset after the merge`

## Author steps after the merge (not acted on)

1. Expect the Settings drift run that the merge push starts to fail with `ruleset main: update`; the declared ruleset is ahead of the live one until step 3.
2. From an up-to-date `main` checkout run `scripts/apply-github-settings.sh --dry-run --only ruleset` and check that it shows only the two differences (the admin bypass actor removed, `dismiss_stale_reviews_on_push` from false to true).
3. Run `scripts/apply-github-settings.sh --apply --only ruleset`. Expect `applying: update ruleset 27821915`, `applied; the live settings match the declared ones`, then `ruleset main bypass actors:` and `  none`. If it ends with `deltas remain after apply` and the live side lacks `bypass_actors`, GitHub withheld the field: stop and report it.
4. Re-run the drift check (`gh workflow run settings-drift.yml`) and confirm it succeeds.
5. Dispatch Scorecard (`gh workflow run scorecard.yml`) or wait for its Monday run. Alert #1 stays open at score 4 with three warnings (approvers, code-owner review, last push approval); the warnings about administrators and stale review dismissal should be gone. Do not dismiss the alert.
6. From then on the merge button offers no bypass to the admin: a pull request merges only when `ci-success` and `governance-success` are green.

## Self-Check: PASSED

All eight files exist and are modified in commits 0f69f20, c9d4e6f and ec2a9c2, which are ancestors of HEAD; the working tree held only this SUMMARY before it was written.
