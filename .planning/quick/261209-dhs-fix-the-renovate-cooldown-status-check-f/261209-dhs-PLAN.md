---
phase: quick-261209-dhs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - renovate.json5
  - docs/upstream/0030-renovate-digest-stability-check-pending.md
  - docs/tooling.md
autonomous: true
requirements: [CICD-04, UPS-01, UPS-02]

estimate:
  tokens: 75000
  raw_tokens: 75000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "On the committed config every Docker digest and pin-digest update resolves `statusCheckWhen.minimumReleaseAge` to `never` and every other update keeps a value other than `never`: a local `renovate --platform=local --dry-run=lookup` trace run on a copy of the repository gives exit 0 for the after gate and exit 1 for the same gate on the pre-change copy"
    - "The lookup-stage cooldown is untouched: the top level still sets `minimumReleaseAge: \"7 days\"` and `internalChecksFilter: \"strict\"`, the only `minimumReleaseAgeBehaviour` key is still the JDK rule's, and the diff of `renovate.json5` against `main` adds exactly 9 non-comment lines (the new rule) and removes none"
    - "The diagnosis holds on the real files: in the after trace run no Docker digest or pin-digest upgrade carries a `releaseTimestamp`, which is the input the branch-stage check reads"
    - "Record UP-0030 exists at docs/upstream/0030-renovate-digest-stability-check-pending.md with product `renovate`, product-version `45.20.1`, status `reported`, workaround `true`, the two upstream URLs (renovatebot/renovate issue 45236 and pull request 46645) and reported `2026-08-12`; its sections are Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal, Prior reports and Upstream issue draft in that order; the only `UPSTREAM: UP-0030` marker outside docs/upstream sits in renovate.json5; checkUpstreamRecords passes"
    - "Prior reports records the GET-only search of the execution day over renovatebot/renovate issues, pull requests in every state and Discussions, with every query verbatim and its hit count; nothing is posted, commented on or reacted to upstream"
    - "The grouped-branch caveat (rules apply per upgrade, a branch takes its status settings from its first upgrade after sorting) is stated with the outcome the after trace run showed for this repository and the triggers that would create a mixed branch, in the record and in the docs/tooling.md Notes"
    - "docs/tooling.md Notes carries a bullet that links UP-0030, says the cooldown still holds and why `timestamp-optional` was not used, covers the pending statuses left on older pull requests, and states the removal condition: delete the rule once the hosted Renovate runs a release with the fix, read from `updatedInVer` in the `renovate-debug` comment of a Renovate pull request"
    - "`renovate-config-validator --strict`, every step of the CI Lint job (ci-lint.sh with `rc=0`, a compliant `reuse lint` line and `vale pipe status: 0`) and `./gradlew checkUpstreamRecords checkToolingInventory spotlessCheck` pass on the final HEAD"
  artifacts:
    - path: renovate.json5
      provides: "Package rule that turns off only the `renovate/stability-days` status check for Docker digest and pin-digest updates, with the UP-0030 marker"
      contains: "statusCheckWhen: { minimumReleaseAge: \"never\" },"
    - path: docs/upstream/0030-renovate-digest-stability-check-pending.md
      provides: "UP-0030 tracking record for renovatebot/renovate issue 45236 and pull request 46645"
      contains: "## Prior reports"
    - path: docs/tooling.md
      provides: "Notes bullet with the reason, the caveats and the removal condition"
      contains: "upstream/0030-renovate-digest-stability-check-pending.md"
  key_links:
    - from: renovate.json5
      to: docs/upstream/0030-renovate-digest-stability-check-pending.md
      via: "the `UPSTREAM: UP-0030` marker on the first comment line of the Docker digest rule"
      pattern: "UPSTREAM: UP-0030"
    - from: build-logic/src/main/kotlin/courses.governance.gradle.kts
      to: docs/upstream/0030-renovate-digest-stability-check-pending.md
      via: "the unchanged `checkUpstreamRecords` registration reads every `docs/upstream/*.md` and scans `**/*.json5` for markers, so `check` ties the record to the rule"
      pattern: "register<UpstreamRecordCheck>"
    - from: docs/tooling.md
      to: docs/upstream/0030-renovate-digest-stability-check-pending.md
      via: "relative Markdown link from the Notes bullet"
      pattern: "upstream/0030-renovate-digest-stability-check-pending.md"
---

<objective>
Stop the false `renovate/stability-days` pending status on Docker digest and pin-digest pull requests without weakening
the seven-day cooldown, as diagnosed in the debug session renovate-digest-before-cooldown. Renovate checks the minimum
release age twice. The lookup stage, under `internalChecksFilter: "strict"`, already holds digest and pin-digest updates
for seven days by the registry's push time of the tag. The branch stage reads `upgrade.releaseTimestamp`, which Renovate
never sets for digests, so with the default `timestamp-required` behaviour it reports pending on every run. This is the
upstream bug renovatebot/renovate#45236, with the unmerged fix #46645.

Purpose: a check that can never pass teaches reviewers to ignore it (CICD-04). The fix turns off only that status check
for Docker digest and pin-digest updates; the workaround gets an upstream record and a marker (UPS-01, UPS-02), and the
docs/tooling.md Notes say why it is not an exception to the cooldown and when it goes.
Output: three commits on the checked-out branch `gsd/phase-4-renovate-digest-cooldown` (the rule, the record with its
marker, the Notes bullet) and SUMMARY material. Nothing is pushed, nothing is posted upstream, and shipping is the
orchestrator's job.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/debug/renovate-digest-before-cooldown.md
@docs/templates/upstream-record.md
@.claude/skills/verify-touched-modules/SKILL.md

Read only the parts named:
- `renovate.json5` lines 1-16 (top-level cooldown comment and settings), 137-191 (the ordering comment, the cooldown
  rules and the sidecar rule) and 366-394 (the container image, Axon Server and PostgreSQL rules)
- `docs/adr/0013-upstream-records-and-workaround-markers.md` sections "Records and markers" and "Publication (UPS-03)"
  up to the end of the amendment of 2026-12-06
- `docs/upstream/0016-detekt-compiler-plugins.md`, the model of a record that tracks an existing upstream issue opened
  by someone else (status `reported`, the issue's opening date, Prior reports and a "Not needed" draft section)
- `docs/tooling.md` from `## Notes` (line 628) to the rebase bullet that starts at line 680

Baseline: `main` and `HEAD` are 39b0636 at planning time; the orchestrator's plan commit (with the debug session file)
sits on top and touches only `.planning/`. The branch `gsd/phase-4-renovate-digest-cooldown` is checked out from `main`.

Facts established at planning time. The Renovate source is the 45.20.1 tarball at
/private/tmp/claude-501/s/393441276428/scratchpad/rv-45.20.1 (the version the hosted app last ran); the local
validator is the mise-pinned `npm:renovate` 45.11.2.

- The option. `statusCheckWhen` (`lib/config/options/index.ts` L484-L505) has `scopes: sharedScopes`, which include
  `packageRule` (`lib/config/options/scopes.ts` L37-L44), is `mergeable: true`, takes `always`, `never` or `failed` per
  key, and defaults `minimumReleaseAge` to `always`. The validator checks its keys and values
  (`lib/config/validation.ts` L882 on). The local 45.11.2 install knows the option (its `dist/config/options/index.js`
  and `renovate-schema.json` contain it).
- The only reader. `setStability` (`lib/workers/repository/update/branch/status-checks.ts` L84-L94) returns before
  posting anything when the value is `never`. With `failed` it returns early only for a green status, so a pending one is
  still posted, which is why `failed` does not help. `statusCheckNames.minimumReleaseAge` set to null would also skip the
  post (L103-L109), but the docs present `statusCheckWhen` set to `never` as the way to skip a check.
- What the setting does not change. `statusCheckWhen` does not touch `stabilityStatus` itself. `stabilityStatus` also
  feeds the branch-creation skip for `prCreation` `not-pending` or `status-success` (`update/branch/index.ts`
  L351-L370) and the branch-automerge and not-pending PR paths (`update/pr/index.ts` L231, L274). This repository keeps
  `prCreation` at its default `immediate`, and no rule automerges a Docker update, so nothing else changes. The lookup
  hold (`lookup/index.ts` L486 and L628, `applyMinimumReleaseAgeToDigestUpdate`) does not read `statusCheckWhen`.
- The branch-stage check. `checkUpgradeMinimumReleaseAge` (`status-checks.ts` L208-L218) passes `upgrade.releaseTimestamp`
  with `minimumReleaseAgeBehaviour ?? 'timestamp-required'`. Inside lookup only `lookup/generate.ts` L39-L41 writes
  `update.releaseTimestamp` (versioned updates). `lookup/digest.ts` L81 says the digest age is deliberately not stored
  there.
- Per upgrade, then per branch. `updates/flatten.ts` L193-L210 applies the package rules to each upgrade with its
  `updateType`, so `matchUpdateTypes` works for this option. `generateBranchConfig` (`updates/generate.ts`) drops pending
  upgrades from a branch that is not wholly pending (L237-L244), trace-logs the remaining upgrades as
  `generateBranchConfig` (L245), sorts them by file position and name (L411-L433) and takes the branch config from the
  first one (L435-L440). So in a branch that mixes a matching and a non-matching upgrade, the branch's
  `statusCheckWhen` follows whichever sorts first: either the false pending stays, or the real status of the other
  upgrade is hidden. The lookup hold applies in both cases.
- Grouping today. The defaults of `pin` and `pinDigest` set `groupName: 'Pin Dependencies'` (`options/index.ts`
  L2306-L2356); `digest` gets a per-dependency `branchTopic`. No group rule of `renovate.json5` matches a Docker image.
  The github-actions group rule regroups that manager's `pin`, `pinDigest` and `digest` updates. The
  `group:recommended` presets that match the docker datasource set only `commitMessageTopic` (`group:nodeJs`,
  `group:gradle`) or match images this repository does not use (`group:dotNetCore`, `group:pnpm`). The Docker
  references are the `image-*` catalog lines and `compose/versions.env` (custom.regex: axonserver, postgres, the GHCR
  mermaid-cli image, ryuk), `qodana.yaml` (custom.regex) and the spike compose files under
  `.claude/skills/spike-findings-axon5-dcb-courses/sources/` and `.planning/spikes/` (docker-compose; tags without a
  digest, the source of the pin-digest updates of pull request 28). No workflow has a `container:` or `services:` image.
  So no mixed branch is expected today. Later triggers: a manager that produces `pin` updates outside the github-actions
  group (for example frontend `devDependencies` under `:pinDevDependencies` in Phase 5), or a workflow `container:` or
  `services:` image, whose digest updates the github-actions group rule would put next to action updates.
- Upstream state (GET, 2026-12-09). Issue 45236 is OPEN, opened 2026-08-12 by a Renovate maintainer from Discussion
  45202 of 2026-08-10, labels `minimumReleaseAge`, `audience:user`, `bucket:bug-fix`; it names Docker digest and lock
  file maintenance pull requests and suggests `timestamp-optional` as a workaround. Pull request 46645 "fix: correct
  release-age checks for digest updates" is OPEN, not a draft, review required, opened 2026-10-01. The newest release is
  45.24.0 (2026-12-09T02:46Z). The tag `45.20.1` exists upstream, so permalinks of the form
  `https://github.com/renovatebot/renovate/blob/45.20.1/<path>#L<a>-L<b>` resolve.
- The hosted version. The `renovate-debug` HTML comment at the end of the body of pull request 99 holds base64 JSON
  that decodes to `createdInVer` and `updatedInVer` 45.20.1. That field is how a reader learns the version the Mend app
  ran.
- Existing pending statuses. GitHub keeps a commit status on its commit, and with `never` Renovate posts nothing, so a
  pending status set before the rule stays on that head commit until Renovate pushes a new one (the rebase/retry
  checkbox, a conflict or a newer digest). The required checks of the `main` ruleset are only `ci-success` and
  `governance-success`, so the status never blocked a merge.
- The marker scan. `checkUpstreamRecords` scans `**/*.json5` and `**/*.md` except `docs/upstream/**`,
  `docs/templates/**`, `.planning/**` and `.claude/**` (`build-logic/src/main/kotlin/courses.governance.gradle.kts`
  L44-L56 and L158-L185). The existing marker convention in this file is a comment line that starts with the marker and
  continues in prose (the UP-0021 rule). docs/tooling.md is scanned too, so it links the record and never carries the
  marker form.
- Not in scope: the lock file maintenance rules (they exist because Renovate cannot age lock file maintenance at either
  stage, and Renovate 45.20.1 lets only the cargo and npm managers enforce the age themselves), the GitHub Actions digest
  updates, and the spike compose files that Renovate scans.
</context>

<source_audit>
| Source | Item | Covered by |
|--------|------|------------|
| GOAL | Package rule scoped to the docker datasource and `matchUpdateTypes` digest and pinDigest that stops the stability-days status check, with the option verified in the docs and the 45.20.1 source | Planning facts (option, reader, scope); Task 1 (rule, validator, before/after trace lookup) |
| GOAL | No `minimumReleaseAgeBehaviour` change; the lookup-stage cooldown stays intact | Task 1 (key-count and diff gates, comment states why), Task 2 (record), Task 3 (Notes) |
| GOAL | The rule carries an UPSTREAM marker naming the record, in the repository's convention | Task 2 (marker line, checkUpstreamRecords) |
| GOAL | Check whether grouped pull requests mixing digest and other updates are affected and record the caveat | Planning facts (per-upgrade rules, first-upgrade branch config, grouping today); Task 1 (mixed-branch query on the trace log); Tasks 2 and 3 (caveat in the record and the Notes) |
| GOAL | Tracking record for issue 45236 and pull request 46645 under the next free number, product `renovate`, version the Mend app runs, no new upstream post, removal condition | Task 2 |
| GOAL | docs/tooling.md Notes entry with the removal condition | Task 3 |
| GOAL | Validate with `renovate-config-validator` as CI runs it, every CI lint step, and `./gradlew checkUpstreamRecords spotlessCheck` | Task 1, Task 2, Task 3 (final run of ci-lint.sh) |
| GOAL | Do not commit the debug session file; do not push or open a pull request | Every commit stages files by name; nothing under `.planning/` is staged; no push |
| REQ | CICD-04 (Renovate with grouping and minimum release age) | Tasks 1 and 3 |
| REQ | UPS-01 (one record per upstream case), UPS-02 (marker and check) | Task 2 |
| RESEARCH / CONTEXT | None (quick task, no research, no CONTEXT.md); the debug session is the evidence | Tasks 1-3 cite it |
</source_audit>

<tasks>

<task type="tracer">
  <name>Task 1: Docker digest and pin-digest updates skip only the stability status check, proven by a local Renovate lookup on a copy of the repository before and after</name>
  <files>renovate.json5</files>
  <precondition>Pull request 46645 of renovatebot/renovate is still unmerged (`gh pr view 46645 --repo renovatebot/renovate --json state -q .state` prints OPEN), Docker Hub and ghcr.io answer anonymous requests, and the mise-pinned `renovate` 45.11.2 and `jq` run from the worktree root.</precondition>
  <action>
Work from the worktree root. `<scratch>` is a new directory of your own under the session scratchpad. Run each git
command on its own, because the worktree sandbox refuses compound git commands. If the precondition fails because the
pull request was merged, stop and report `blocked`: the rule may no longer be needed and the author decides.

1. Baseline fixture, before any edit. Run `git archive --format=tar -o <scratch>/head.tar HEAD`, create
   `<scratch>/digest-base`, run `tar -xf <scratch>/head.tar -C <scratch>/digest-base`, then make it a git repository
   with three separate commands: `git -C <scratch>/digest-base init -q -b main`, `git -C <scratch>/digest-base add -A`
   and `git -C <scratch>/digest-base -c commit.gpgsign=false commit -q -m fixture`.

2. Edit `renovate.json5` with the Edit tool only, because it is governed. Keep every comment line within 120 columns
   and wrap comments like their neighbours.
   - Insert a new package rule right after the closing `},` of the rule whose description begins
     "Gradle lock file maintenance: off", and before the comment "Generated sidecar lockfiles of the mise npm and pipx
     tools". Separate it by a blank line. The rule has exactly five keys, in this order:
     `description: "Docker digest and pin-digest updates: no stability status check, which cannot pass for them; the cooldown holds"`,
     `matchDatasources: ["docker"]`, `matchUpdateTypes: ["digest", "pinDigest"]`,
     `statusCheckWhen: { minimumReleaseAge: "never" }` (per the planning facts; do not use the `failed` mode) and a
     `prBodyNotes` array with one string of two sentences: Renovate posts no `renovate/stability-days` check for a
     Docker digest or pin-digest update, because its branch-stage check cannot see a digest's age; the seven-day
     cooldown still applies, as Renovate proposes such an update only after the registry has reported its tag pushed at
     least seven days earlier (docs/tooling.md, Notes).
   - Above the rule, add a `//` comment block in prose. It names settings in prose and never repeats the rule's
     key-value lines verbatim, and it carries no record number yet (Task 2 adds the marker line). Points:
     - Docker digest and pin-digest updates (CICD-04). Renovate checks the minimum release age twice.
     - The lookup check, which `internalChecksFilter` set to strict turns into a hold, ages such an update against the
       registry's push time of its tag and holds it for seven days. A re-push restarts the wait, and a registry that
       reports no push time holds it for good. So no digest reaches a branch earlier.
     - The branch check, which posts `renovate/stability-days`, reads a release timestamp that Renovate never sets for
       a digest, so under the default `timestamp-required` behaviour it stays pending on every run although the lookup
       check passed.
     - This rule turns off only that status check. The hold is unchanged, so this is not an exception to the seven
       days.
     - The behaviour setting stays at its default: `timestamp-optional` would also let the lookup check pass a digest
       whose registry reports no push time (the GHCR images, or any Docker Hub image while its tag API fails), a silent
       waiver.
     - A branch takes this setting from its first update after sorting, so in a branch that groups such an update with
       another update the check follows whichever sorts first (docs/tooling.md, Notes).
   - In the top-level comment above the cooldown setting (lines 6-13), add one sentence after the lock file maintenance
     sentences: Docker digest and pin-digest updates keep the cooldown, but Renovate's own status check for it can
     never pass on them, so a package rule below turns off only that check (docs/tooling.md, Notes).
   - In the comment above `packageRules` that begins "Rules apply in order and later rules win", name the new rule as
     the last of the cooldown rules (npm, then the two lock file maintenance rules, then the Docker digest status
     rule), re-wrapped within 120 columns.
   - Touch nothing else: not the top-level cooldown settings, not any `minimumReleaseAgeBehaviour`, not the groups,
     labels, automerge rules or the rebase rule.

3. Validate: `mise x -- renovate-config-validator --strict renovate.json5` must report that the config validated
   successfully. Then `mise x -- ./gradlew spotlessCheck --console=plain`; fix a failure with `spotlessApply` and rerun.

4. After fixture. Create `<scratch>/digest-after`, extract `<scratch>/head.tar` into it, copy the edited
   `renovate.json5` over the fixture's copy, and make it a git repository with the same three commands as in step 1.

5. Run the lookup on each fixture from the worktree root, with stdout and stderr in separate files:
   `mise x -- sh -c "cd '<dir>' && LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local --dry-run=lookup --enabled-managers=custom.regex,docker-compose" > <scratch>/<name>.log 2> <scratch>/<name>.err`.
   It runs without a token and reads Docker Hub, ghcr.io and the other registries the custom managers name.

6. Read the logs with jq. Every query below begins with the definition
   `def m: .datasource == "docker" and (.updateType == "digest" or .updateType == "pinDigest");` and reads the upgrades
   as `[.[] | select(.msg == "generateBranchConfig") | .config[]]` under `jq -s`.
   - Print one line per upgrade of each log with
     `jq -r 'select(.msg == "generateBranchConfig") | .config[] | "\(.branchName) | \(.depName) \(.updateType) \(.datasource) pending=\(.pendingChecks // false) releaseTimestamp=\(.releaseTimestamp // "none") stability=\(.statusCheckWhen.minimumReleaseAge // "unset")"'`
     and save the after lines to `<scratch>/digest-lookup.txt`.
   - The gate: `(upgrades | any(m)) and (upgrades | any(m | not)) and (upgrades | all(if m then .statusCheckWhen.minimumReleaseAge == "never" else .statusCheckWhen.minimumReleaseAge != "never" end))`
     with `-e`. The base log must give `false` (exit 1), the after log `true` (exit 0).
   - The diagnosis check on the after log: `upgrades | map(select(m)) | all(.releaseTimestamp == null)` with `-e` must
     exit 0. Note which versioned Docker upgrades carry a `releaseTimestamp`, for the record.
   - The mixed-branch query on the after log:
     `upgrades | group_by(.branchName) | map(select(any(.[]; m) and any(.[]; m | not)) | .[0].branchName)` with `-c`.
     Planning expects `[]`. Save the output to `<scratch>/digest-lookup.txt` as well; Tasks 2 and 3 state it.
   - If the after gate fails, or any Docker digest or pin-digest upgrade carries a `releaseTimestamp`, stop and report
     `blocked` with the printed lines. Do not change the rule to fit the output.

7. Checks before the commit, each on its own: `mise x -- typos --isolated --config _typos.toml --force-exclude renovate.json5`,
   `mise x -- editorconfig-checker` and `mise x -- reuse lint`. Fix every finding at its cause; never add a suppression
   or an exclusion.

8. Commit `renovate.json5` alone, staged by name (never stage anything under `.planning/`), with the subject
   `ci(renovate): skip the stability status check on Docker digest updates`. The body says that Renovate's branch-stage
   release-age check can never pass for Docker digest and pin-digest updates, that the lookup-stage seven-day hold is
   unchanged, and that a local lookup on a copy of the repository proved the rule applies to exactly those updates. No
   `owner/repo#N` reference and no URL. End it with `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. Never
   push.
  </action>
  <verify>
    <automated>mise x -- renovate-config-validator --strict renovate.json5 && test "$(grep -nE '^[[:space:]]*statusCheckWhen:' renovate.json5 | cut -d: -f2-)" = '      statusCheckWhen: { minimumReleaseAge: "never" },' && test "$(grep -A3 -F 'description: "Docker digest and pin-digest updates: no stability status check' renovate.json5 | sed -n '2,4p' | tr -d ' \n')" = 'matchDatasources:["docker"],matchUpdateTypes:["digest","pinDigest"],statusCheckWhen:{minimumReleaseAge:"never"},' && test "$(grep -nE '^[[:space:]]*minimumReleaseAgeBehaviour:' renovate.json5 | cut -d: -f2-)" = '      minimumReleaseAgeBehaviour: "timestamp-optional",' && grep -qxE '  minimumReleaseAge: "7 days",' renovate.json5 && grep -qxE '  internalChecksFilter: "strict",' renovate.json5 && test "$(grep -nE '^      statusCheckWhen:' renovate.json5 | cut -d: -f1)" -gt "$(grep -n 'Gradle lock file maintenance: off' renovate.json5 | cut -d: -f1)" && test "$(grep -nE '^      statusCheckWhen:' renovate.json5 | cut -d: -f1)" -lt "$(grep -n 'Ignore the generated mise sidecar lockfiles' renovate.json5 | cut -d: -f1)"</automated>
  </verify>
  <acceptance_criteria>
    - `grep -nE '^[[:space:]]*statusCheckWhen:' renovate.json5` lists a single line whose text is the six-space rule-level `statusCheckWhen: { minimumReleaseAge: "never" },` [HEAD=absent EXPECT==present], so no top-level or second setting exists
    - The three lines after the new rule's `description` line are its `matchDatasources`, `matchUpdateTypes` and `statusCheckWhen` keys with the values of step 2 [HEAD=absent EXPECT==present]
    - `grep -nE '^[[:space:]]*minimumReleaseAgeBehaviour:' renovate.json5` lists only the JDK rule's line [HEAD=present EXPECT==present @39b0636 GUARD MUTATION: a behaviour key added to the new rule or anywhere else adds a second line and turns it red], so no behaviour waiver was added
    - The top-level lines `  minimumReleaseAge: "7 days",` and `  internalChecksFilter: "strict",` are still present [HEAD=present EXPECT==present @39b0636 GUARD MUTATION: removing or changing either top-level cooldown setting turns it red]
    - The rule's `statusCheckWhen` line number lies between the line of the Gradle lock file maintenance description and the line of the sidecar rule description [HEAD=absent EXPECT==present]
    - `git diff -U0 main -- renovate.json5`, run on its own and filtered to lines that are neither diff headers, blank lines nor `//` comments, has 9 added lines (`{`, `description`, `matchDatasources`, `matchUpdateTypes`, `statusCheckWhen`, `prBodyNotes: [`, its string, `],`, `},`) [HEAD=0 EXPECT==9]
    - The same filtered diff has no removed line [HEAD=0 EXPECT==0 @39b0636 GUARD MUTATION: any edit to an existing key, rule or value adds a removed line and turns it red]
    - The after-fixture gate exits 0 and the base-fixture gate exits 1 [HEAD=1 EXPECT==0]; the diagnosis check on the after log exits 0; the mixed-branch query output is saved for Tasks 2 and 3
    - `renovate-config-validator --strict`, `spotlessCheck`, typos, editorconfig-checker and `reuse lint` pass on the committed content
  </acceptance_criteria>
  <done>On the committed config only Docker digest and pin-digest updates skip the stability status check, as a local lookup on the repository's own files proves before and after, and the cooldown settings are unchanged. `renovate.json5` changed only by the rule and comments, and the change is committed, not pushed.</done>
</task>

<task type="auto">
  <name>Task 2: Record UP-0030 as a tracking record of the upstream issue and pull request, with the marker on the rule</name>
  <files>docs/upstream/0030-renovate-digest-stability-check-pending.md, renovate.json5</files>
  <precondition>`ls docs/upstream/` shows no file starting with `0030-` (the highest number is 0029); if 0030 is taken, stop and report `blocked`.</precondition>
  <action>
Work from the worktree root; run each git command on its own. Every upstream request is a GET: no `gh issue comment`,
no reaction, no review, no `gh pr` write of any kind (ADR-0013, Publication; nothing is published by this plan).

1. Upstream facts (GET only). Read issue 45236 with its comments
   (`gh issue view 45236 --repo renovatebot/renovate --comments`) and its fields (`--json number,state,createdAt,author,labels,title`),
   pull request 46645 (`gh pr view 46645 --repo renovatebot/renovate --json number,state,isDraft,reviewDecision,createdAt,updatedAt,mergedAt,title`)
   and the newest releases (`gh release list --repo renovatebot/renovate --limit 5`). Then search, recording each query
   verbatim with its hit count: `gh search issues --repo renovatebot/renovate --include-prs --state open` and the same
   with `--state closed`, `--json number,title,state,url --limit 50`, for the queries `stability-days digest`,
   `minimumReleaseAge digest pending`, `pinDigest minimumReleaseAge` and `releaseTimestamp digest`; and the
   Discussions with `gh api graphql` over `search(type: DISCUSSION, first: 20)` for
   `repo:renovatebot/renovate minimumReleaseAge digest` and `repo:renovatebot/renovate stability-days digest`.
   Renovate has no forum besides its Discussions. Verify by GET each related item you cite: Discussion 45202, the
   timestamp-gap items the issue names (38656, 38659, 37196, 38658) and the 2026-07-30 lookup-stage digest age work
   (44965, 44968), with title and state.

2. Re-confirm each source line range of the planning facts with `grep -n` in
   /private/tmp/claude-501/s/393441276428/scratchpad/rv-45.20.1 and cite them as permalinks at the tag `45.20.1`.

3. Create `docs/upstream/0030-renovate-digest-stability-check-pending.md` from `docs/templates/upstream-record.md`,
   delete the template comment and the template's CodeRabbit section (no pull request goes upstream), and follow
   `docs/upstream/0016-detekt-compiler-plugins.md` as the model of a record that tracks someone else's issue. Front
   matter, eight lines: `id: "UP-0030"`, `product: "renovate"`, `product-version: "45.20.1"`, `status: "reported"`,
   `workaround: true`, `upstream:` with the issue URL then the pull request URL, `reported: "2026-08-12"` (the issue's
   opening date) and `updated:` with the execution date. Title:
   `# UP-0030: Renovate's branch-stage release-age check stays pending for good on Docker digest and pin-digest updates`.
   Sections, in this order, each written for a reader who does not know the debug session:
   - Symptom. The hosted Renovate (the Mend Renovate GitHub App; footers show 44.262.1, 45.5.0, 45.12.0 and 45.20.1)
     posted `renovate/stability-days` pending ("Updates have not met minimum release age requirement") on the Docker
     pull requests 28 (pin digest of axonserver), 35 (axonserver 2026.1.8-nonroot digest), 67 (postgres 18.7 digest,
     tag pushed 2026-11-26T16:08Z) and 99 (qodana-jvm-community 2026.3 digest, pushed 2026-11-30T22:51Z), re-set on
     later runs and never green, while the versioned pull request 27 got success; link each as
     `https://github.com/aanbrn/axon5-dcb-courses/pull/<n>`. The impact is a false signal only: each digest entered its
     branch seven days and two to ten hours after its push, the eclipse-temurin pin left pull request 28 after its tag
     was re-pushed, and the check is not required, but a check that never passes teaches reviewers to ignore it. Say
     that the product `renovate` names the hosted Renovate, which no file of this repository pins (`npm:renovate` in
     `mise.toml` is the local config validator, a separate install), so the dependency-update advisory never matches
     this record, and `scripts/doctor.sh` lists it once it is `fixed-upstream` while its marker remains. Say that the
     issue also names lock file maintenance, and that this repository's two lock file maintenance rules have their own
     reasons (docs/tooling.md, Notes) and are not workarounds of this record.
   - Minimal reproduction. Generic steps: a repository with any `minimumReleaseAge`, the default behaviour and
     `internalChecksFilter` set to strict, and a Docker Hub image referenced by tag and digest whose tag is re-pushed;
     once the push is older than the minimum release age, Renovate opens the digest pull request and its stability
     status is pending on that and every later run. Add the local evidence of Task 1 from `<scratch>/digest-lookup.txt`
     (Renovate 45.11.2, lookup dry run on a copy of this repository): the Docker digest and pin-digest upgrades carry
     no `releaseTimestamp`, and name the versioned Docker upgrades that carry one. Mention the reproductions reported in
     the issue thread, as far as step 1 confirmed them.
   - Root cause. The two stages, with permalinks at `45.20.1`: the lookup hold for digest and pin-digest updates, the
     only writer of `update.releaseTimestamp` in lookup and the comment in `lookup/digest.ts`, the branch-stage check
     with its `timestamp-required` default, and `setStability`.
   - Workaround. The package rule and what it changes (only the posting of the status check), why not
     `timestamp-optional` (it also lets the lookup pass a digest with no push time: GHCR images, any Docker Hub image
     while its tag API fails, as the docker datasource then falls back to the registry tag list), why not `failed`
     (it still posts a pending status), the grouped-branch caveat with the mixed-branch query result of Task 1 and the
     later triggers of the planning facts, and that a pending status set before the rule stays on its commit until
     Renovate pushes a new one. Then the marker bullet:
     `renovate.json5`: the comment above the package rule "Docker digest and pin-digest updates: no stability status
     check, ...", carrying `UPSTREAM: UP-0030`.
   - Removal criteria. A Renovate release that contains a fix of issue 45236 (pull request 46645 or a successor), and
     the hosted app running that release or a later one, read from `updatedInVer` in the base64 `renovate-debug`
     comment at the end of a Renovate pull request body that was opened or updated afterwards. Then the rule, its
     comment block, the sentences that point to it in the top-level and ordering comments of `renovate.json5` and the
     docs/tooling.md Notes bullet go, and this record moves to `workaround-removed`.
   - How to verify removal. With the rule removed on `main`, the next Docker digest pull request, or an open one after
     its rebase/retry checkbox is ticked, shows `renovate/stability-days` success once its digest is older than seven
     days: `gh api repos/aanbrn/axon5-dcb-courses/commits/<head sha>/statuses --jq '.[] | select(.context == "renovate/stability-days") | .state'`
     prints `success` first.
   - Prior reports. The search of step 1 with its date, places (issues, pull requests in every state, Discussions),
     queries and hit counts, and each related item with how it differs. State that the debug session of 2026-12-09
     also searched by GET but did not record its queries. State that the record reports through the existing issue,
     opened by a Renovate maintainer from Discussion 45202, instead of opening a new one, and that nothing is
     published.
   - Upstream issue draft. Not needed: issue 45236 is this defect, with the root cause and a fix pull request; a comment
     or reaction would be posted only after the author approves its text, and none is planned.

4. Marker. In `renovate.json5`, start the first line of the Docker digest rule's comment block with `UPSTREAM: UP-0030`
   right after the `//`, as the UP-0021 rule does, and re-wrap the block within 120 columns. Add the record number in
   prose, without the marker form, to the sentence of the top-level comment that Task 1 added. The marker form appears
   exactly once outside `docs/upstream/`.

5. Checks, each on its own: `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` (fix a Spotless
   failure with `spotlessApply`), `mise x -- renovate-config-validator --strict renovate.json5`,
   `mise x -- vale --no-global --config .vale.ini docs/upstream/0030-renovate-digest-stability-check-pending.md`,
   `mise x -- typos --isolated --config _typos.toml --force-exclude docs/upstream/0030-renovate-digest-stability-check-pending.md renovate.json5`
   and `mise x -- editorconfig-checker`. Fix Vale errors at their cause; warnings are advisory. Never add a
   suppression, an exclusion or a vocabulary entry to pass a check.

6. Commit the record and `renovate.json5`, staged by name, with the subject
   `docs(upstream): record the Renovate digest stability check defect as UP-0030`. The body says the record tracks an
   existing upstream issue and an open fix, nothing was posted, and the rule now carries the marker. No `owner/repo#N`
   reference and no URL. End it with the Co-Authored-By trailer. Never push.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkUpstreamRecords --console=plain && m="$(git grep -n 'UPSTREAM: UP-0030' -- . ':!docs/upstream' ':!.planning')" && test "${m%%:*}" = renovate.json5 && test "$(printf '%s\n' "$m" | wc -l | tr -d ' ')" = 1 && test "$(sed -n '2,6p' docs/upstream/0030-renovate-digest-stability-check-pending.md | tr '\n' '|')" = 'id: "UP-0030"|product: "renovate"|product-version: "45.20.1"|status: "reported"|workaround: true|' && grep -qx 'reported: "2026-08-12"' docs/upstream/0030-renovate-digest-stability-check-pending.md && grep -qxE 'updated: "20[0-9]{2}-[0-9]{2}-[0-9]{2}"' docs/upstream/0030-renovate-digest-stability-check-pending.md && grep -q 'https://github.com/renovatebot/renovate/issues/45236' docs/upstream/0030-renovate-digest-stability-check-pending.md && grep -q 'https://github.com/renovatebot/renovate/pull/46645' docs/upstream/0030-renovate-digest-stability-check-pending.md && test "$(grep -E '^## ' docs/upstream/0030-renovate-digest-stability-check-pending.md | tr '\n' '|')" = "## Symptom|## Minimal reproduction|## Root cause|## Workaround|## Removal criteria|## How to verify removal|## Prior reports|## Upstream issue draft|"</automated>
  </verify>
  <acceptance_criteria>
    - `docs/upstream/0030-renovate-digest-stability-check-pending.md` exists [HEAD=absent EXPECT==present]; its front matter has the eight keys with the values of step 3, the `upstream` list holds the issue and pull request URLs in that order, and its `##` headings are exactly the eight sections in order [HEAD=absent EXPECT==present]
    - `git grep -n 'UPSTREAM: UP-0030' -- . ':!docs/upstream' ':!.planning'` lists a single line, in `renovate.json5`, the first line of the Docker digest rule's comment block [HEAD=absent EXPECT==present]
    - Prior reports lists the execution-day search with every query verbatim and its hit count, and the record cites the source lines as permalinks at `45.20.1`
    - `checkUpstreamRecords`, `spotlessCheck`, `renovate-config-validator --strict`, Vale (no errors), typos and editorconfig-checker pass on the committed content; the diff gate of Task 1 still shows 0 removed and 9 added non-comment lines
    - No upstream write happened: the step 1 commands are all GET requests
  </acceptance_criteria>
  <done>UP-0030 tracks issue 45236 and pull request 46645 with a recorded search, the root cause, the caveats and the removal condition; the rule carries its marker, checkUpstreamRecords passes, and both files are committed, not pushed.</done>
</task>

<task type="auto">
  <name>Task 3: Notes bullet in docs/tooling.md with the reason, the caveats and the removal condition, and the full lint run</name>
  <files>docs/tooling.md</files>
  <action>
Work from the worktree root; run each git command on its own.

1. In `docs/tooling.md`, Notes, add one bullet right after the lock file maintenance bullet (it ends with the sub-bullet
   "The evidence", which closes with "same refresh without it took.") and before the bullet that begins "Renovate
   rebases a pull request that it does not automerge". Write it like its neighbours: a lead sentence, then bold-led
   sub-bullets. Link the record as `[UP-0030](upstream/0030-renovate-digest-stability-check-pending.md)`; never write
   the marker form here, because this file is scanned for markers. Content:
   - Lead: Renovate posts no stability check on Docker digest and pin-digest pull requests; the seven-day cooldown
     still holds for them, and only Renovate's status check is off, with the record link.
   - **Where the cooldown lives.** Renovate's lookup stage, under `internalChecksFilter` set to strict, ages a digest
     or pin-digest update against the registry's push time of its tag (Docker Hub `tag_last_pushed`), holds it for
     seven days and restarts on a re-push; a registry that reports no push time, like ghcr.io for the mermaid-cli
     image, holds it for good. Observed: every digest of pull requests 35, 67 and 99 and the axonserver pin of pull
     request 28 entered its branch seven days and two to ten hours after the push.
   - **Why the check never passed.** The branch stage, which posts `renovate/stability-days`, reads a release
     timestamp that Renovate never sets for a digest, so it reported pending on every run (upstream issue 45236).
   - **The rule.** A package rule in `renovate.json5` turns off only that status check for Docker digest and pin-digest
     updates, and the pull request body says why. The cooldown did not move and was not waived, so this is not an
     exception like the two listed above. `timestamp-optional`, the workaround the upstream issue suggests, was not
     used, because it would also let the lookup stage pass a digest without a push time: the GHCR images, and any
     Docker Hub image while the Docker Hub tag API fails.
   - **Grouped branches.** A branch takes the setting from its first update after sorting. State the mixed-branch result
     of Task 1 for this repository today and the triggers that would create a mixed branch (`pin` updates of another
     manager joining the shared "Pin Dependencies" branch, such as frontend `devDependencies` under
     `:pinDevDependencies`, or a workflow `container:` or `services:` image joining the github-actions group). In such a
     branch either the false pending stays or the real status of the other update is hidden; the lookup hold applies
     either way.
   - **Older pull requests.** A pending status set before the rule stays on its commit until Renovate pushes a new one;
     ticking the rebase/retry checkbox before a manual merge, as the next bullet asks, replaces it.
   - **Removal.** Delete the rule once the hosted Renovate runs a release with the fix (pull request 46645 or a
     successor). The version the Mend app ran is `updatedInVer` in the base64 `renovate-debug` comment at the end of a
     Renovate pull request body. The steps are in the record.

2. Final checks on the final content, each on its own:
   - `mise x -- ./gradlew checkUpstreamRecords checkToolingInventory spotlessCheck --console=plain` (fix a Spotless
     failure with `spotlessApply`).
   - `bash /private/tmp/claude-501/s/393441276428/scratchpad/thx-work/ci-lint.sh` from the worktree root. It mirrors
     every step of the CI Lint job, `renovate-config-validator --strict renovate.json5` included. It passes only when it
     prints `rc=0`, its `reuse` line reports a compliant project and it prints `vale pipe status: 0`, because the
     `reuse` and Vale steps run through pipes that hide their exit status. Fix every finding at its cause; never add a
     suppression, an exclusion or a vocabulary entry. If a Vale error concerns a product name, rephrase.

3. Scope check: `git diff --name-only main` lists exactly `docs/tooling.md`, `docs/upstream/0030-renovate-digest-stability-check-pending.md`
   and `renovate.json5` besides the orchestrator's `.planning/` files.

4. Commit `docs/tooling.md` alone, staged by name, with the subject
   `docs(tooling): note why Docker digest pull requests carry no stability check`, a body that names the cooldown that
   still holds and the removal condition, no `owner/repo#N` reference and no URL, and the Co-Authored-By trailer. Never
   push. Write the SUMMARY (not committed by the executor) with the printed lookup lines, the mixed-branch result, the
   search queries and counts, every check with its outcome, the note that `renovate.json5` is governed so the pull
   request needs the `governance-approved` label, and the post-merge check for the author: the next Docker digest pull
   request shows no `renovate/stability-days` status.
  </action>
  <verify>
    <automated>test "$(grep -c 'upstream/0030-renovate-digest-stability-check-pending.md' docs/tooling.md)" -ge 1 && test "$(grep -c 'updatedInVer' docs/tooling.md)" -ge 1 && test "$(grep -c 'stability-days' docs/tooling.md)" -ge 2 && mise x -- ./gradlew checkUpstreamRecords checkToolingInventory spotlessCheck --console=plain && mise x -- renovate-config-validator --strict renovate.json5</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'upstream/0030-renovate-digest-stability-check-pending.md' docs/tooling.md` prints at least 1 [HEAD=0 EXPECT>=1]
    - `grep -c 'updatedInVer' docs/tooling.md` prints at least 1 [HEAD=0 EXPECT>=1], so the removal condition says how to read the hosted version
    - `grep -c 'stability-days' docs/tooling.md` prints at least 2 [HEAD=1 EXPECT>=2]
    - The new bullet sits between the lock file maintenance bullet and the rebase bullet, and it states the mixed-branch result of Task 1
    - ci-lint.sh prints `rc=0`, a compliant `reuse` line and `vale pipe status: 0`; `checkUpstreamRecords`, `checkToolingInventory` and `spotlessCheck` pass on the final HEAD
    - `git diff --name-only main` shows only the three planned files outside `.planning/`
  </acceptance_criteria>
  <done>The Notes explain why Docker digest pull requests carry no stability check, why the cooldown still holds, the grouped-branch and older-pull-request caveats and when the rule goes; every CI lint step and the Gradle checks pass on the final HEAD; the change is committed, not pushed, and the SUMMARY exists.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `renovate.json5` on `main` → hosted Renovate app | The Mend app reads the config from `main`, decides which updates reach a branch and posts status checks on `renovate/*` branches |
| Renovate pull request → `main` | A human merges Docker updates; the `main` ruleset requires `ci-success` and `governance-success` |
| agent worktree → main checkout and `main` | The governed `renovate.json5` changes in an agent worktree and reaches the main checkout only through the merge hook (ADR-0015) and `main` only through a reviewed pull request |
| this repository → renovatebot/renovate | Only GET requests cross it; publication needs the author's approval (ADR-0013) |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-dhs-01 | Tampering | Cooldown silently waived for Docker digests | high | mitigate | The rule sets only `statusCheckWhen`, which only `setStability` reads; the lookup hold does not read it. Gates keep one `minimumReleaseAgeBehaviour` key (the JDK rule), the top-level `minimumReleaseAge` and `internalChecksFilter`, and a 0-removed/9-added non-comment diff. The before/after lookup proves the setting lands only on Docker digest and pin-digest updates |
| T-dhs-02 | Repudiation | A real stability status hidden in a mixed branch | low | mitigate | The trace-log query shows no mixed branch today; the record and the Notes state the mechanism and the triggers that would create one, and the lookup hold applies regardless |
| T-dhs-03 | Elevation of privilege | Governed `renovate.json5` changed by an agent | medium | mitigate | Edit tool in the isolated agent worktree; the ADR-0015 merge hook asks the author; the pull request needs `governance-approved` (`scripts/governance/check-pr.sh`); the SUMMARY names the file |
| T-dhs-04 | Repudiation | Workaround outlives the upstream fix | medium | mitigate | `UPSTREAM: UP-0030` marker tied to the record by `checkUpstreamRecords`; removal criteria with how to read the hosted version; `scripts/doctor.sh` lists a `fixed-upstream` record whose marker remains |
| T-dhs-05 | Spoofing | A post or reaction upstream without the author's approval | medium | mitigate | Task 2 uses GET requests only and the record says nothing is published (ADR-0013, UPS-03) |
| T-dhs-06 | Information disclosure | Local Renovate dry run and `gh` reads | low | accept | The lookup runs without a token on a scratch copy of public repository content and writes logs to the scratchpad; `gh` reads public upstream data with the author's existing login |
| T-dhs-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install is in scope, so the package-legitimacy gate has nothing to check; every tool runs from the existing `mise.lock` |
</threat_model>

<verification>
- Task 1: the strict validator passes; the key-count, ordering and diff gates pass; the fixture gate goes from exit 1
  (base) to exit 0 (after); no Docker digest or pin-digest upgrade carries a `releaseTimestamp`; `spotlessCheck`,
  typos, editorconfig-checker and `reuse lint` pass.
- Task 2: `checkUpstreamRecords` passes with the new record and the single marker; the front matter, URL and heading
  gates pass; Vale, typos, the validator and editorconfig-checker pass.
- Task 3: the Notes gates pass; ci-lint.sh prints `rc=0`, a compliant `reuse` line and `vale pipe status: 0`;
  `checkUpstreamRecords`, `checkToolingInventory` and `spotlessCheck` pass on the final HEAD; the scope check lists only
  the three planned files.
- Qodana: not required, because no Kotlin or Gradle file changes (verify-touched-modules section 3).
</verification>

<success_criteria>
- The branch carries three new commits: `ci(renovate): skip the stability status check on Docker digest updates`,
  `docs(upstream): record the Renovate digest stability check defect as UP-0030` and
  `docs(tooling): note why Docker digest pull requests carry no stability check`. Nothing is pushed and nothing is
  posted upstream.
- On the committed config only Docker digest and pin-digest updates skip `renovate/stability-days`, as the local lookup
  proves, and the seven-day hold is unchanged.
- UP-0030 tracks issue 45236 and pull request 46645 with its removal condition, and the Notes tell a reader why the
  check is absent and when the rule goes.
</success_criteria>

<output>
Create `.planning/quick/261209-dhs-fix-the-renovate-cooldown-status-check-f/261209-dhs-SUMMARY.md` when done (not committed by the executor; the orchestrator commits the docs)
</output>
