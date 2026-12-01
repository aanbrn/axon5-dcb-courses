---
phase: quick-261201-vdf
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - renovate.json5
  - docs/tooling.md
  - .planning/PROJECT.md
autonomous: true
requirements: [CICD-04]

estimate:
  tokens: 45000
  raw_tokens: 45000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "Every Renovate update that Renovate does not automerge resolves to `rebaseWhen: \"conflicted\"`, and every update that the D-12 rules automerge keeps Renovate's default `auto`. A local `renovate --platform=local --dry-run=lookup --enabled-managers=mise` run with `LOG_LEVEL=trace` on a scratch fixture that holds the committed `renovate.json5` prints `npm:prettier patch automerge=true rebaseWhen=auto` and `npm:@upstash/context7-mcp minor automerge=false rebaseWhen=conflicted`. The same run on the pre-change file prints `rebaseWhen=auto` for both"
    - "`renovate.json5` gains exactly one package rule, the last one, that matches `automerge = false` through `matchJsonata` and sets `rebaseWhen: \"conflicted\"`, plus `rebaseWhen: \"conflicted\"` in `vulnerabilityAlerts`, plus comments. No other key or value changes: the cooldown, the three D-12 automerge rules, the never-automerge rules, groups and labels are untouched, and there is no top-level `rebaseWhen` and no PR or commit limit"
    - "`renovate-config-validator --strict renovate.json5` passes"
    - "A manual Renovate pull request can still be rebased on demand: the decision record says to tick its rebase/retry checkbox before merging and not to use GitHub's Update branch button"
    - "The decision, its reason, the limit on mixed groups and the reasons for leaving `prHourlyLimit` and `prConcurrentLimit` at their defaults are recorded in the `renovate.json5` comments, a Notes bullet of `docs/tooling.md` and a row of the `.planning/PROJECT.md` Key Decisions table"
    - "`checkToolingInventory`, `spotlessCheck`, Vale (no errors), typos, editorconfig-checker and `reuse lint` pass on the committed content, and nothing is pushed"
  artifacts:
    - path: "renovate.json5"
      provides: "Last package rule that rebases manual Renovate pull requests only on conflict; the same for security pull requests"
      contains: "matchJsonata: [\"automerge = false\"]"
    - path: "docs/tooling.md"
      provides: "Notes bullet on when Renovate rebases, how to merge a manual Renovate pull request, and why the limits stay at their defaults"
      contains: "rebase/retry"
    - path: ".planning/PROJECT.md"
      provides: "Key Decisions row for the Renovate rebase policy"
      contains: "rebaseWhen"
  key_links:
    - from: "renovate.json5"
      to: ".github/rulesets/main.json"
      via: "with `rebaseWhen: auto` Renovate's GitHub platform reads the ruleset's strict status-check policy (getBranchForceRebase) and rebases every branch that falls behind; the new rule takes manual pull requests out of that path"
      pattern: "\"strict_required_status_checks_policy\": true"
    - from: "renovate.json5"
      to: "renovate.json5"
      via: "the rebase rule reads the `automerge` value that the D-12 automerge rules and the later never-automerge rules settle, so it must stay after every rule that sets `automerge`"
      pattern: "matchJsonata: [\"automerge = false\"]"
    - from: "docs/tooling.md"
      to: "renovate.json5"
      via: "the Notes bullet names the last package rule and the `vulnerabilityAlerts` setting"
      pattern: "rebaseWhen"
---

<objective>
Stop Renovate from rerunning every CI job on every open Renovate pull request each time `main` moves. Pull requests that
Renovate does not automerge are rebased only when they conflict (`rebaseWhen: "conflicted"`). Pull requests that the
three D-12 rules automerge keep being rebased whenever they fall behind, so platform automerge can still meet the
ruleset's up-to-date rule. Record the decision where Renovate decisions live.

Purpose: on 2026-12-01 every merge to `main` made Renovate rebase all of its open pull requests (#20, #27, #28, #35, #44,
#47, all manual). Each rebase reran every CI job, including the build-logic TestKit suite of about 14 minutes. Four
Renovate runs queued behind two running ones, and the project's own pull requests waited.

Output: one `ci(renovate)` commit for `renovate.json5`, one `docs` commit for the record, and the SUMMARY. Never push.
The branch `gsd/phase-4-renovate-rebase-churn` already exists from `main` 23981df.

Facts established at planning time (HEAD 23981df, clean tree; the plan commit sits on top and touches only this file).
Docs are `https://docs.renovatebot.com/configuration-options/`; source paths are in `renovatebot/renovate` `main` and
were checked again in the pinned Renovate 44.259.1 (`mise.toml` line 44) under its `dist/` tree:

- Docs, `rebaseWhen`: `auto` "will use `behind-base-branch` if configured to automerge or repository has been set to
  require PRs to be up to date. Otherwise, `conflicted` will be used instead", and `conflicted` for a base branch with a
  merge queue. `conflicted`: "Renovate will rebase only if the branch is conflicted". The docs advise against
  `conflicted` for automerge pull requests under a must-be-up-to-date rule, because automerge then stalls, and against
  `never`.
- The cause. `.github/rulesets/main.json` line 36 sets `"strict_required_status_checks_policy": true` and has no
  `merge_queue` rule. `getBranchForceRebase` of the GitHub platform checks rulesets first (44.259.1
  `modules/platform/github/index.js` lines 548-559). `determineRebaseWhenValue` (`lib/workers/repository/update/branch/
  reuse.ts`; 44.259.1 `reuse.js` lines 153-170) turns `auto` into `behind-base-branch` when the branch automerges or the
  platform forces rebases. So today every Renovate branch, manual or not, rebases when behind.
- Scope. `rebaseWhen` has `scopes: sharedScopes` (`lib/config/options/index.ts`), and `sharedScopes`
  (`lib/config/options/scopes.ts`) includes `packageRule` and `vulnerabilityAlert`. So it is allowed in `packageRules`
  and in `vulnerabilityAlerts`.
- No packageRule matcher selects on automerge directly, but `matchJsonata` evaluates against the running update config,
  and `applyPackageRules` (`lib/util/package-rules/index.ts`) applies the rules in order, merging each match before
  testing the next. So a last rule with `matchJsonata: ["automerge = false"]` sees the final `automerge` of every
  update. `automerge` is always defined, because the top level sets `automerge: false`.
- Why not `rebaseWhen: "automerging"`: for a branch that does not automerge it resolves to `never`, not `conflicted`.
- Rebase on demand keeps working. `decideBranchReuse` (`reuse.ts`) returns `no-reuse` when the rebase/retry checkbox,
  the Dependency Dashboard or the rebase label asks for it, before any `rebaseWhen` check. The pull request body says
  "or you tick the rebase/retry checkbox" for every value, and its Rebasing line reads "Whenever PR becomes conflicted"
  for `conflicted` (44.259.1 `workers/repository/update/pr/body/config-description.js` lines 21-25). Docs,
  `gitIgnoredAuthors`: "Renovate will treat any PR as modified if another Git author has added to the branch", and then
  "will not perform any further commits". So GitHub's Update branch button on a Renovate branch stops Renovate from
  updating it.
- Branch level. `generateBranchConfig` (`lib/workers/repository/updates/generate.ts`; 44.259.1 `generate.js` line 275)
  sets the branch's `automerge` to `every(upgrade.automerge)` and takes the other settings, `rebaseWhen` included, from
  the first upgrade after sorting by file position and name. So a group pull request that mixes an automerge update with
  a manual one is never automerged, and it rebases like its first update. That limit is recorded, not worked around:
  avoiding it would mean changing the D-12 rules or the groups, which this task must not touch.
- Existing branches are not recreated by this change. `rebaseWhen` is not one of `upgradeFingerprintFields`
  (44.259.1 `workers/repository/process/fingerprint-fields.js`).
- Limits, from the docs. `prHourlyLimit` "only limits PR creation. Renovate can still rebase existing branches".
  `prConcurrentLimit` caps open pull requests (default 10, six are open; security pull requests bypass it), so lowering it
  holds updates back without stopping the rebases of the open ones. `commitHourlyLimit` "limits both branch creation and
  automatic rebasing" (manual rebases bypass it), but it would also delay the D-12 automerge rebases. Decision: no limit
  changes. `commitHourlyLimit` is recorded as the next lever if CI still queues.
- Planning-time proof. A scratch fixture held a copy of `renovate.json5` and a `mise.toml` with
  `"npm:prettier" = "3.10.0"` (latest 3.10.1, released 2026-11-12) and `"npm:@upstash/context7-mcp" = "4.7.3"`
  (latest 4.8.0). It was committed in its own `git init` repository. The trace lookup printed this per upgrade:
  - Unchanged file: `npm:@upstash/context7-mcp minor automerge=false rebaseWhen=auto`,
    `npm:prettier patch automerge=true rebaseWhen=auto`, and
    `null lockFileMaintenance automerge=false rebaseWhen=auto`.
  - With the planned rule and the `vulnerabilityAlerts` key: `... rebaseWhen=conflicted`, `... rebaseWhen=auto` and
    `... rebaseWhen=conflicted`.
  - The jq gate of Task 1 exited 1, then 0. `renovate-config-validator --strict` passed on the changed copy, with the
    file named and as repository config.
- Governed: `renovate.json5` (`governance/governed-paths.txt` line 145). Not governed: `docs/tooling.md`,
  `.planning/PROJECT.md`. No Kotlin or Gradle file changes, so verify-touched-modules section 3 needs no Qodana run.
- Record locations: Renovate rule comments in `renovate.json5`; Notes of `docs/tooling.md` (last bullet, the cooldown
  exceptions, ends at line 518); `.planning/PROJECT.md` Key Decisions (last row, the Gradle 9.9.3 exception, line 147,
  then `## Evolution` at line 149). D-12 itself lives in `.planning/phases/01-repository-build-ci-foundation/
  01-CONTEXT.md` and stays unchanged.

Out of scope, on purpose. Leave these unchanged: the cooldown (`minimumReleaseAge`, `internalChecksFilter`), the three
D-12 automerge rules and every never-automerge rule, the groups, labels and `platformAutomerge`. Also out of scope:
`keepUpdatedLabel`, any PR or commit limit, the `main` ruleset, and the CI job layout (the pending todo "Parallelise
the build-logic TestKit suite" covers that).
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md

Read only the parts named:
- `renovate.json5` lines 1-40 (top-level settings and the `vulnerabilityAlerts` comment), lines 76-80 (the
  "Rules apply in order" comment) and lines 280-end (the automerge rules through the last rule)
- `docs/tooling.md` from `## Notes` (line 491) to the end
- `.planning/PROJECT.md` lines 107-150 (the Key Decisions table and the `## Evolution` heading)
</context>

<source_audit>
| Source | Item | Covered by |
|--------|------|------------|
| GOAL | Manual Renovate pull requests rebase only when conflicted | Task 1 (last package rule, `vulnerabilityAlerts`) |
| GOAL | Automerge pull requests keep rebasing when behind, so platform automerge meets the up-to-date rule | Task 1 (rule matches only `automerge = false`; fixture proves `auto` stays for an automerge patch; ordering gate) |
| GOAL | Renovate semantics verified in the official docs first (packageRules scope, `auto` with platformAutomerge and the strict ruleset, rebase/retry checkbox) | Planning-time facts above (docs and source cited); Task 1 re-proves them with the fixture lookup |
| GOAL | Consider `prConcurrentLimit` / `prHourlyLimit` per the docs | Planning-time facts (no change, reasons cited); Task 1 comment and Task 2 record |
| GOAL | Cooldown, automerge rules and D-12 untouched | Task 1 diff gate (1 removed and 6 added non-comment lines) |
| GOAL | Decision recorded in renovate.json5 comments, docs/tooling.md Notes, PROJECT.md Key Decisions | Task 1 (comments), Task 2 (Notes bullet, Key Decisions row) |
| GOAL | Governed file edited with the file tools; the merge hook asks the author | Task 1 (Edit tool), SUMMARY governed-file list |
| GOAL | Verify with the strict validator, a local dry run, Vale, typos, editorconfig-checker and reuse | Task 1, Task 2 |
| GOAL | Branch gsd/phase-4-renovate-rebase-churn, never push | Tasks 1-2 (commit only) |
| REQ | CICD-04 (Renovate updates with grouping and minimum release age) | Task 1 (Renovate behaviour), Task 2 (record) |
| RESEARCH / CONTEXT | None (quick task, no research, no CONTEXT.md) | n/a |
</source_audit>

<tasks>

<task type="tracer">
  <name>Task 1: Manual Renovate pull requests rebase only on conflict, proven by a local Renovate lookup before and after</name>
  <files>renovate.json5</files>
  <precondition>The npm registry is reachable, and the mise-pinned `renovate` 44.259.1 and `jq` run from the worktree root.</precondition>
  <action>
Work from the worktree root. `<scratch>` is your scratch directory. Run each git command on its own, because the
worktree sandbox refuses compound git commands.

1. Baseline. Before any edit, copy `renovate.json5` to `<scratch>/rebase-base/renovate.json5` (create the directory).

2. Edit `renovate.json5` with the Edit tool only, because it is governed. Keep every line within 120 columns, and wrap
   comments like their neighbours.
   - Append one package rule as the LAST element of `packageRules`, after the Qodana rule. It has exactly three keys,
     in this order: `description: "Pull requests Renovate does not automerge: rebase only when conflicted"`,
     `matchJsonata: ["automerge = false"]` and `rebaseWhen: "conflicted"`. Above it, add a `//` comment block that
     states the points below. The comments name the settings in prose and never repeat the rule's key-value lines
     verbatim, because the gates count those lines:
     - The default `auto` rebases a branch whenever it falls behind `main` if it automerges or if the repository
       requires up-to-date branches. The `main` ruleset does require them, so every merge rebased every open Renovate
       pull request and reran every CI job.
     - This rule keeps `auto` for the pull requests that automerge (D-12), because platform automerge merges them only
       once they are up to date. It rebases every other pull request only when it conflicts.
     - Before merging such a pull request by hand, tick its rebase/retry checkbox and let CI run. Do not use GitHub's
       Update branch button: Renovate stops updating a branch that another author changed.
     - The rule reads the `automerge` value that the rules above settle, so it must stay the last rule.
     - A group pull request that mixes an automerge update with a manual one is never automerged and rebases like its
       first update.
     - The PR and commit limits stay at their defaults: `prHourlyLimit` limits only PR creation, and `prConcurrentLimit`
       only how many pull requests are open (see `docs/tooling.md`, Notes).
   - Change the `vulnerabilityAlerts` line to
     `vulnerabilityAlerts: { addLabels: ["security"], automerge: false, rebaseWhen: "conflicted" },` and add one
     sentence to the comment above it: security pull requests are manual too, so they also rebase only when they conflict.
   - In the comment above `packageRules` that begins "Rules apply in order and later rules win", add that the rebase rule
     comes last.
   - Do not touch any other key or value. That includes `minimumReleaseAge`, `internalChecksFilter`, `automerge`,
     `platformAutomerge`, every automerge or never-automerge rule, the groups and the labels. Add no top-level rebase
     setting and no PR or commit limit (per the planning facts).

3. Validate: run `mise x -- renovate-config-validator --strict renovate.json5`. It must report
   "Config validated successfully".

4. Prove the behaviour with the same fixture as at planning time. Make two fixture directories, each a new empty
   directory: `<scratch>/rebase-base`, which already holds the baseline copy, and `<scratch>/rebase-after`, which gets a
   byte-for-byte copy of the edited `renovate.json5`.
   - In each one, write a `mise.toml` with a `[tools]` table and two entries. The first is `"npm:prettier"` pinned to the
     release just before the newest prettier release on the same minor line. Look it up with
     `mise x -- npm view prettier version` and `mise x -- npm view prettier versions --json`. At planning time the newest
     was 3.10.1, so the pin was 3.10.0. If the newest release is X.Y.0, use another npm package whose newest release has
     an earlier published patch on its minor line. Any mise npm tool works, because the mise patch rule automerges it.
     The second entry is `"npm:@upstash/context7-mcp" = "4.7.3"`.
   - Make each directory a git repository with three separate commands: `git -C <dir> init -q -b main`,
     `git -C <dir> add -A` and `git -C <dir> -c commit.gpgsign=false commit -q -m fixture`.
   - From the worktree root, run
     `mise x -- sh -c "cd '<dir>' && LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local --dry-run=lookup --enabled-managers=mise"`
     with stdout and stderr going to `<scratch>/<dir-name>.log`. It runs without a token and reads only the npm registry.
   - For each log, print the upgrades with
     `jq -r 'select(.msg=="generateBranchConfig") | .config[] | "\(.depName) \(.updateType) automerge=\(.automerge) rebaseWhen=\(.rebaseWhen)"'`.
   - Then run the gate
     `jq -s -e '[.[] | select(.msg=="generateBranchConfig") | .config[]] as $u | ($u | any(.automerge == true)) and ($u | any(.automerge != true)) and ($u | all((.automerge == true and .rebaseWhen == "auto") or (.automerge != true and .rebaseWhen == "conflicted")))'`.
     The base log must give `false` with exit 1. The after log must give `true` with exit 0, and must list the prettier
     patch with `automerge=true rebaseWhen=auto` and context7-mcp with `automerge=false rebaseWhen=conflicted`.
   - If the after log breaks either rule, stop and report `blocked` with the printed lines. Do not change the rule to fit
     the output. Keep both logs and the printed lines for the SUMMARY.

5. Checks before the commit, per verify-touched-modules sections 2 and 5. Run each on its own:
   - `mise x -- ./gradlew spotlessCheck --console=plain` (Prettier formats JSON5; fix a failure with `spotlessApply`)
   - `mise x -- typos --isolated --config _typos.toml --force-exclude renovate.json5`
   - `mise x -- editorconfig-checker`
   - `mise x -- reuse lint`

   Fix every finding at its cause. Never add a suppression or an exclusion.

6. Commit `renovate.json5` alone, staged by name, with the message
   `ci(renovate): rebase manual Renovate pull requests only when they conflict`. The body says three things: `auto`
   rebased every behind branch because the `main` ruleset requires up-to-date branches; the new last rule keeps `auto`
   for D-12 automerge pull requests; and a local lookup proved both outcomes. End it with the Co-Authored-By trailer.
   Never push.
  </action>
  <verify>
    <automated>mise x -- renovate-config-validator --strict renovate.json5 && test "$(grep -c 'matchJsonata: \["automerge = false"\]' renovate.json5)" = 1 && test "$(grep -cE '^      rebaseWhen: "conflicted",$' renovate.json5)" = 1 && test "$(grep -c 'automerge: false, rebaseWhen: "conflicted" }' renovate.json5)" = 1 && test "$(grep -cE '^  rebaseWhen:' renovate.json5)" = 0 && test "$(grep -n 'matchJsonata: \["automerge = false"\]' renovate.json5 | cut -d: -f1)" -gt "$(grep -nE '^[[:space:]]*automerge: ' renovate.json5 | tail -1 | cut -d: -f1)"</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'matchJsonata: \["automerge = false"\]' renovate.json5` prints 1 [HEAD=0 EXPECT==1]
    - `grep -cE '^      rebaseWhen: "conflicted",$' renovate.json5` prints 1 [HEAD=0 EXPECT==1]
    - `grep -c 'automerge: false, rebaseWhen: "conflicted" }' renovate.json5` prints 1 [HEAD=0 EXPECT==1]
    - `grep -cE '^  rebaseWhen:' renovate.json5` prints 0 [HEAD=0 EXPECT==0 @23981df GUARD MUTATION: a top-level `rebaseWhen` (which would also hit the automerge pull requests) turns it red]. This is an invariant that holds together with the positive gates above
    - The line number of the `matchJsonata` line is greater than that of the last line matching `^[[:space:]]*automerge: ` [HEAD=absent EXPECT==present], so the rule sits after every rule that sets `automerge`
    - `awk '/matchJsonata: \["automerge = false"\]/{f=1;next} f&&/^[[:space:]]*description:/{c++} END{print c+0}' renovate.json5` prints 0 [HEAD=0 EXPECT==0 @23981df GUARD MUTATION: a rule added after the rebase rule turns it red], so the rule is the last one. This is an invariant that holds only together with the `matchJsonata` gate
    - `git diff -U0 23981df -- renovate.json5`, run on its own, shows exactly 1 removed and 6 added lines that are neither diff headers nor `//` comments: the old `vulnerabilityAlerts` line out, and the new `vulnerabilityAlerts` line, `{`, `description`, `matchJsonata`, `rebaseWhen` and `},` in. Removed count [HEAD=0 EXPECT==1], added count [HEAD=0 EXPECT==6]. So the cooldown, the automerge rules, the groups and the labels are unchanged
    - The after-fixture jq gate exits 0, and the base-fixture jq gate exits 1 [HEAD=1 EXPECT==0]. The after log lists the prettier patch with `automerge=true rebaseWhen=auto` and context7-mcp with `automerge=false rebaseWhen=conflicted`
    - `renovate-config-validator --strict`, `spotlessCheck`, typos, editorconfig-checker and `reuse lint` pass on the committed content
  </acceptance_criteria>
  <done>A Renovate run on the committed config gives manual updates `rebaseWhen: conflicted` and automerge updates `auto`, as a local lookup proves before and after. `renovate.json5` changed only by the rule, the `vulnerabilityAlerts` key and comments, and the change is committed and not pushed.</done>
</task>

<task type="auto">
  <name>Task 2: Record the Renovate rebase decision in docs/tooling.md and the PROJECT.md Key Decisions, then write the SUMMARY</name>
  <files>docs/tooling.md, .planning/PROJECT.md, .planning/quick/261201-vdf-stop-renovate-from-flooding-ci-with-reba/261201-vdf-SUMMARY.md</files>
  <precondition>Task 1 is committed, and the working tree has no uncommitted change.</precondition>
  <action>
Use the Edit tool. Write reader-first, in the project's plain style, and follow the Vale Google style: no "we", no
future tense ("does not automerge", not "will not"). Keep lines within 120 columns, wrapped like their neighbours.

1. `docs/tooling.md`. Append one bullet at the end of `## Notes`, after the bullet about the cooldown exceptions. It
   states:
   - Renovate rebases a pull request that it does not automerge only when the pull request conflicts with `main`. The
     setting is `rebaseWhen: "conflicted"`, set by the last package rule of `renovate.json5` and in
     `vulnerabilityAlerts`.
   - The reason. Renovate's default `auto` rebased every open pull request whenever `main` moved, because the `main`
     ruleset requires up-to-date branches. Each rebase reran every CI job, including the build-logic TestKit suite of
     about 14 minutes, and on 2026-12-01 Renovate runs queued ahead of project pull requests.
   - Pull requests that automerge (D-12) still rebase whenever they fall behind, because platform automerge merges only
     an up-to-date branch.
   - To merge a manual Renovate pull request, tick its rebase/retry checkbox, wait for CI, then merge. GitHub's Update
     branch button adds a commit by another author, and Renovate then stops updating the branch.
   - A group pull request that mixes an automerge update with a manual one is never automerged and rebases like its
     first update.
   - `prHourlyLimit` and `prConcurrentLimit` stay at Renovate's defaults. The first limits only how fast pull requests
     are created, not rebases. The second limits only how many are open, by holding updates back. `commitHourlyLimit`,
     which caps every push including automatic rebases, is the next step if CI still queues.
2. `.planning/PROJECT.md`. Append one row to the Key Decisions table, directly after the Gradle wrapper 9.9.3 row, which
   is the last row before the blank line and `## Evolution`. Keep the form `| Decision | Rationale | Outcome |`.
   - Decision: Renovate rebases the pull requests it does not automerge only when they conflict
     (`rebaseWhen: "conflicted"` through a last package rule matching `automerge = false`, and in
     `vulnerabilityAlerts`). Automerge pull requests (D-12) keep `auto`. `prHourlyLimit` and `prConcurrentLimit` stay
     at their defaults.
   - Rationale. With `auto`, Renovate rebases a behind branch when it automerges or when the repository requires
     up-to-date branches, and the `main` ruleset sets `strict_required_status_checks_policy`. So every merge rebased
     every open Renovate pull request and reran all CI jobs (about 14 minutes for the TestKit suite), and on 2026-12-01
     four Renovate runs queued behind two running ones. Platform automerge needs an up-to-date branch, so automerge pull
     requests keep rebasing. A manual one is rebased on demand through its rebase/retry checkbox, which works whatever
     `rebaseWhen` says. A local trace lookup on a fixture (Renovate 44.259.1) showed `conflicted` for manual updates
     and `auto` for an automerge patch. A group pull request that mixes both is never automerged and rebases like its
     first update. `prHourlyLimit` limits only PR creation and `prConcurrentLimit` only open PRs, so neither reduces
     rebases. `commitHourlyLimit` is the next lever.
   - Outcome: `✓ 2026-12-01 (author decision)`.
3. Checks before the commit (verify-touched-modules sections 2 and 5). Run each on its own:
   - `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain`
   - `mise x -- vale --no-global --config .vale.ini docs/tooling.md` (errors fail; warnings are advisory and go in the
     SUMMARY)
   - `mise x -- typos --isolated --config _typos.toml --force-exclude docs/tooling.md .planning/PROJECT.md`
   - `mise x -- editorconfig-checker`
   - `mise x -- reuse lint`

   Fix a formatting failure with `spotlessApply`, and fix every other finding at its cause. No Kotlin or Gradle file
   changed in this task, so section 3 (Qodana) does not apply. Say so in the SUMMARY.
4. Commit the two files, staged by name, with the message `docs: record the Renovate rebase decision`. The body names
   the two places and the reason. End it with the Co-Authored-By trailer. Never push.
5. Scope check. Run `git diff --name-only 23981df..HEAD` on its own. It must list exactly `renovate.json5`,
   `docs/tooling.md`, `.planning/PROJECT.md` and this quick task's `261201-vdf-PLAN.md`.
6. Write `261201-vdf-SUMMARY.md` in this quick task's directory from the summary template. Use `status: complete` only
   if every check passed; otherwise use `blocked` and name the failing command. Do not commit it, because the
   orchestrator commits the docs. It contains:
   - The Verification list of verify-touched-modules section 7: every command of Tasks 1 and 2 verbatim, its result and
     the commit it ran on.
   - The Renovate evidence: the prettier version pinned in the fixture, the printed upgrade lines of the base and after
     logs, and both jq gate results.
   - The governed file this branch changes, `renovate.json5`. The merge hook asks the author about it, and the pull
     request needs the `governance-approved` label.
   - Follow-ups for the author, without acting on them:
     - After the merge, check the Rebasing line of the open manual Renovate pull requests (#20, #27, #28, #35, #44, #47
       at planning time). It should change from "Whenever PR is behind base branch" to "Whenever PR becomes conflicted",
       and they should stop getting rebase pushes when `main` moves.
     - Merge a manual Renovate pull request by ticking its rebase/retry checkbox first.
     - If CI still queues, `commitHourlyLimit` is the next lever, at the cost of slower automerge.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain && test "$(awk '/^## Notes/,0' docs/tooling.md | grep -c 'rebaseWhen')" -ge 1 && test "$(awk '/^## Notes/,0' docs/tooling.md | grep -c 'rebase/retry')" -ge 1 && test "$(awk '/^## Key Decisions/,/^## Evolution/' .planning/PROJECT.md | grep -c 'rebaseWhen')" = 1 && mise x -- vale --no-global --config .vale.ini docs/tooling.md && mise x -- editorconfig-checker && mise x -- reuse lint && test -f .planning/quick/261201-vdf-stop-renovate-from-flooding-ci-with-reba/261201-vdf-SUMMARY.md</automated>
  </verify>
  <acceptance_criteria>
    - `awk '/^## Notes/,0' docs/tooling.md | grep -c 'rebaseWhen'` prints at least 1 [HEAD=0 EXPECT>=1]
    - `awk '/^## Notes/,0' docs/tooling.md | grep -c 'rebase/retry'` prints at least 1 [HEAD=0 EXPECT>=1]
    - `awk '/^## Notes/,0' docs/tooling.md | grep -c 'prConcurrentLimit'` prints at least 1 [HEAD=0 EXPECT>=1]
    - `awk '/^## Key Decisions/,/^## Evolution/' .planning/PROJECT.md | grep -c 'rebaseWhen'` prints 1 [HEAD=0 EXPECT==1]
    - `checkToolingInventory`, `spotlessCheck`, Vale (no errors), typos, editorconfig-checker and `reuse lint` pass on the committed content
    - `git diff --name-only 23981df..HEAD` lists only the four files named in point 5
    - The SUMMARY exists and carries the Verification list, the Renovate evidence, the governed-file note and the follow-ups, and its `status` matches the results
  </acceptance_criteria>
  <done>A reader of docs/tooling.md or the PROJECT.md Key Decisions learns when Renovate rebases, why, how to merge a manual Renovate pull request, the mixed-group limit and why the limits stay at their defaults. Every check passes, the record is committed and not pushed, and the SUMMARY holds the evidence for the merge and the follow-ups.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `renovate.json5` on `main` → hosted Renovate app | The app reads the config from `main` and pushes to `renovate/*` branches. Its rebase policy decides how often CI runs on those branches |
| Renovate pull request → `main` | Platform automerge (D-12) or a human merges it. The `main` ruleset requires up-to-date branches and green required checks |
| agent worktree → main checkout and `main` | The governed `renovate.json5` changes in an agent worktree. It reaches the main checkout only through the merge hook, and `main` only through a reviewed pull request |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-vdf-01 | Denial of service | D-12 automerge pull requests stall behind `main` | medium | mitigate | The rule matches only `automerge = false`, so automerge updates keep `auto` and `behind-base-branch`. The fixture lookup proves `auto` for an automerge patch. The ordering and last-rule gates keep the rule after every rule that sets `automerge` |
| T-vdf-02 | Tampering | A manual Renovate pull request merged without CI on current `main` | medium | mitigate | The strict ruleset still blocks merging a behind branch. The record says to rebase it through the rebase/retry checkbox, so CI runs on the rebased branch before the merge. Renovate also rebases it automatically when it conflicts |
| T-vdf-03 | Elevation of privilege | Governed `renovate.json5` changed by an agent | medium | mitigate | The Edit tool is used in the isolated agent worktree. The ADR-0015 merge hook asks the author before the file reaches the main checkout, the pull request needs `governance-approved` (`scripts/governance/check-pr.sh`), and the SUMMARY names the file |
| T-vdf-04 | Repudiation | An undocumented change to Renovate's rebase policy | low | mitigate | The `renovate.json5` comments, the `docs/tooling.md` Notes and the PROJECT.md Key Decisions record the policy, its reason and its limits |
| T-vdf-05 | Denial of service | A security pull request left behind `main` | low | accept | Security pull requests are never automerged, so a human merges them with the rebase/retry checkbox like any manual pull request, and Renovate still rebases them on conflict. `prConcurrentLimit` stays at its default, and security pull requests bypass it anyway |
| T-vdf-06 | Information disclosure | Local Renovate dry run | low | accept | `--platform=local --dry-run=lookup` runs with no token in a scratch fixture, reads only the npm registry and writes its logs to the scratch directory |
| T-vdf-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install is in scope, so the package-legitimacy gate has nothing to check. The fixture pins npm tools only inside a scratch `mise.toml` that Renovate reads and never installs. Every tool runs from the existing `mise.lock` |
</threat_model>

<verification>
- Task 1: `renovate-config-validator --strict` passes. The rule, `vulnerabilityAlerts` and ordering gates pass. The
  diff shows 1 removed and 6 added non-comment lines. The fixture jq gate goes from exit 1 (base) to exit 0 (after), and
  `spotlessCheck`, typos, editorconfig-checker and `reuse lint` pass.
- Task 2: the Notes bullet and the Key Decisions row exist. `checkToolingInventory`, `spotlessCheck`, Vale, typos,
  editorconfig-checker and `reuse lint` pass, the scope check lists only the planned files, and the SUMMARY exists.
- Qodana: not required, because no Kotlin or Gradle file changes (verify-touched-modules section 3).
</verification>

<success_criteria>
- The branch carries two new commits: `ci(renovate): rebase manual Renovate pull requests only when they conflict` and
  `docs: record the Renovate rebase decision`. Nothing is pushed.
- On the committed config, manual Renovate updates resolve to `rebaseWhen: conflicted` and D-12 automerge updates to
  `auto`, as the local lookup proves. Nothing else in the Renovate behaviour changes.
- The decision is recorded in the three places, and the SUMMARY carries the Verification list, the governed-file note
  and the post-merge checks for the author.
</success_criteria>

<output>
Create `.planning/quick/261201-vdf-stop-renovate-from-flooding-ci-with-reba/261201-vdf-SUMMARY.md` when done (not committed by the executor; the orchestrator commits the docs)
</output>
