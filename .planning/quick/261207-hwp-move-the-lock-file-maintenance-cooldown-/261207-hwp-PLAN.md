---
phase: quick-261207-hwp
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - mise.toml
  - renovate.json5
  - docs/tooling.md
autonomous: false
requirements: [CICD-04]

estimate:
  tokens: 85000
  raw_tokens: 85000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "`mise.toml` sets `minimum_release_age = \"7d\"` under `[settings]` (decision 1 of 2026-12-07), with a comment. In the worktree `mise settings get minimum_release_age` prints `7d`, and so does `MISE_ENV=upstream mise settings get minimum_release_age`, because the opt-in upstream environment inherits the `[settings]` of `mise.toml` as it inherits `locked = true`"
    - "Renovate's lock file maintenance command for mise, `mise lock --bump`, run as Renovate runs it (config trusted, not in mise safe mode) on a scratch copy of the changed tree, adds no version that is younger than seven days. A control copy without the setting reproduces the content of pull request 20 (node 26.14.0, jose 6.3.0, undici 7.30.5), which shows the check would catch a regression. While jose 6.3.0 (published 2026-12-05T09:42Z) and undici 7.30.4/7.30.5 (published 2026-12-04T12:42Z/13:04Z) are younger than seven days, the copy with the setting holds neither"
    - "The setting changes no install: `mise lock --check` exits 0 with and without `MISE_ENV=upstream`, a fresh install into an empty `MISE_DATA_DIR` installs the locked jose 6.2.19 and undici 7.30.3 for `npm:@upstash/context7-mcp`, `scripts/doctor.sh --ci` reports `mise` and `tools` ok, and no commit of this plan changes `mise.lock`, `mise.upstream.lock` or anything under `.mise/locks`"
    - "A local `renovate --platform=local --dry-run=lookup --enabled-managers=mise,gradle` run on a fixture with the committed `renovate.json5` shows the lock file maintenance update of the mise manager with `minimumReleaseAge: null` and `automerge: false`, every other update still at `minimumReleaseAge: \"7 days\"`, and the Gradle lock file maintenance update in the state that the Task 2 decision selects. The same run with the HEAD `renovate.json5` shows both lock file maintenance updates at `\"7 days\"`"
    - "`renovate-config-validator --strict renovate.json5` passes, every step of the CI Lint job passes locally, and `spotlessCheck`, `checkToolingInventory` and `:build-logic:check` (whose TestKit suite reads `renovate.json5`) pass on the committed content"
    - "`docs/tooling.md` (Notes) and the `renovate.json5` comments state the same decision (decision 3): the lock file maintenance cooldown of mise moved into mise and is not an exception to the seven-day policy, how Gradle lock file maintenance is handled, and that mise reads the setting only while Renovate runs `mise lock` outside mise safe mode"
  artifacts:
    - path: "mise.toml"
      provides: "Seven-day minimum release age that mise applies to version resolution and to `mise lock --bump`"
      contains: "minimum_release_age = \"7d\""
    - path: "renovate.json5"
      provides: "Package rule that removes Renovate's own age check from lock file maintenance of the mise manager, plus the Gradle rule the Task 2 decision selects"
      contains: "matchUpdateTypes: [\"lockFileMaintenance\"]"
    - path: "docs/tooling.md"
      provides: "Notes bullet on where the lock file maintenance cooldown lives, the Gradle handling and the safe-mode limit"
      contains: "minimum_release_age"
  key_links:
    - from: "renovate.json5"
      to: "mise.toml"
      via: "the mise lock file maintenance rule sets `minimumReleaseAge: null` only because `minimum_release_age` in mise.toml holds `mise lock --bump` to seven days"
      pattern: "minimumReleaseAge: null"
    - from: "mise.toml"
      to: "mise.lock"
      via: "`mise lock --bump`, the command of Renovate's mise lock file maintenance, re-resolves node from `.nvmrc` and the transitive npm and PyPI dependencies of the sidecar lockfiles under `.mise/locks` against the cutoff"
      pattern: "minimum_release_age"
    - from: "docs/tooling.md"
      to: "renovate.json5"
      via: "the Notes bullet names the lock file maintenance rules and the mise setting, and the renovate.json5 header comment points to docs/tooling.md"
      pattern: "lock file maintenance"
---

<objective>
Unblock Renovate's lock file maintenance pull request 20 (open since 2026-11-23, always pending on
`renovate/stability-days`) by moving the seven-day cooldown of mise lock file maintenance from Renovate into mise, as the
author decided on 2026-12-07:

1. Decision 1: `minimum_release_age = "7d"` under `[settings]` in `mise.toml`.
2. Decision 2: a `renovate.json5` package rule with `matchUpdateTypes: ["lockFileMaintenance"]` and
   `matchManagers: ["mise"]` that sets `minimumReleaseAge: null`, commented that mise enforces the cooldown itself and that
   Gradle lock file maintenance is not covered by this rule.
3. Decision 3: the decision recorded in `docs/tooling.md`, consistent with the `renovate.json5` comments.

Purpose: lock file maintenance updates carry no release timestamp, so under the default
`minimumReleaseAgeBehaviour: "timestamp-required"` Renovate's own seven-day check can never pass for them. The cooldown
must live in the tool that resolves the versions, and the seven-day policy (CICD-04) must not be loosened.

Planning found that decision 2 as written does not unblock pull request 20 on its own: the shared lock file maintenance
branch also carries Gradle updates, which keep the stability check pending (evidence below). Task 2 asks the author how to
handle them before any `renovate.json5` change is made.

Output: `mise.toml`, `renovate.json5` and `docs/tooling.md` changed and committed in two commits; no lockfile changed.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@mise.toml
@mise.upstream.toml
@renovate.json5
@docs/tooling.md
@.github/workflows/ci.yml

Planning-time evidence (2026-12-07, about 06:00 UTC, mise 2026.12.4, Renovate 45.4.0 from `mise.toml`). The executor
re-checks it in the tasks; it is recorded here so the reasons are visible.

- Command. Renovate's mise manager runs `mise lock --bump` for lock file maintenance (Renovate docs, mise manager, "Lock
  file support" and "Trust model for lock file updates"). The docs say Renovate uses mise safe mode (`MISE_SAFE=1`) by
  default, and safe mode ignores project `[settings]` (mise `settings.toml`, `safe`; mise `docs/security.md`, "Ignored
  configuration"). A scratch run of `MISE_SAFE=1 mise lock --bump` pruned `java` and `node` from `mise.lock`, because it
  also ignores `idiomatic_version_file_enable_tools`, and `mise settings get minimum_release_age` reported the setting as
  not set. Pull request 20 bumps node from 26.13.1 to 26.14.0 instead of pruning it. Mend's hosted Renovate therefore runs
  `mise trust` and `mise lock` outside safe mode for this repository (`mise` allowed as an unsafe execution), and project
  `[settings]` apply there. `mise.toml` is the right file.
- With the setting (scratch copy, config trusted, `mise lock --bump`): node went to 26.14.0. nodejs.org dates it
  2026-11-30 and mise compares by that date, so it counts as exactly seven days old; GitHub published it at
  2026-11-30T23:07Z. With an 8-day cutoff node stayed at 26.13.1, so the cutoff does filter node. jose went to 6.2.18 and
  undici to 7.30.2: the locked 6.2.19 (2026-11-30T18:06Z) and 7.30.3 (2026-12-02T07:56Z) are younger than seven days, and
  6.3.0 and 7.30.5 were not taken. The `npm:renovate` sidecar was re-resolved too, because mise re-checks locked matches
  when a cutoff is configured rather than defaulted.
- Control (same run without the setting): node 26.14.0, jose 6.3.0 and undici 7.30.5, which is exactly the diff of pull
  request 20. In both runs mise also rewrote `.mise/locks/pipx-reuse/*/uv.lock` (`exclude-newer` moved to the cutoff:
  24 hours ago in the control, seven days ago with the setting).
- Installs replay the lock. With the setting, `mise lock --check` exited 0 (also with `MISE_ENV=upstream`, where the
  setting reads `7d`). Fresh installs into an empty `MISE_DATA_DIR` installed the locked jose 6.2.19 and undici 7.30.3 for
  `npm:@upstash/context7-mcp` and the locked tomlkit 0.15.2 for `pipx:reuse`, and changed no lockfile.
- Gradle. In Renovate 45.4.0 (`workers/repository/updates/flatten.js`) every manager that supports lock file maintenance
  gets a lock file maintenance update for each of its package files, whether or not a lock file exists. The gradle manager
  supports it (for `gradle.lockfile`). Renovate's stability check (`computeInternalChecksStatus` in
  `workers/repository/update/branch/status-checks.js`) turns pending for the whole branch when any one of its updates has
  a `minimumReleaseAge` and no release timestamp. A local `renovate --platform=local --dry-run=lookup
  --enabled-managers=mise,gradle` run on a fixture (one mise tool and a Gradle catalog) gave these results:
  - With the HEAD `renovate.json5`, branch `renovate/lock-file-maintenance` held a gradle and a mise lock file
    maintenance update, both at `minimumReleaseAge: "7 days"`. That is why pull request 20 carries the `deps:gradle`
    label.
  - With only the mise rule of decision 2, mise was at `null` and gradle still at `"7 days"`, so the check stays pending.
  - With an added gradle rule `enabled: false`, only the mise update remained, at `null`.
- Renovate does not read mise's own setting: the 45.4.0 mise manager declares "mise has its own `minimum_release_age`
  setting, which Renovate does not read yet". So `minimumReleaseAgePackageManagerSync` cannot replace the null rule of
  decision 2.
- `setStability` sets no status when no update has a minimum release age, so the old pending status stays on the current
  head commit of pull request 20. That pull request rebases only on conflict, so after the merge it needs its
  rebase/retry checkbox ticked to get a new head.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Seven-day cooldown in mise, proven with Renovate's lock file maintenance command on a scratch copy</name>
  <files>mise.toml</files>
  <precondition>mise trusts the worktree's config: `mise settings get locked` prints `true` in the worktree root before the edit (an agent worktree inherits the trust of the main checkout). If it does not, stop and report blocked: an untrusted config makes every check below read the setting as unset.</precondition>
  <action>
Implements decision 1. Record the starting commit with `git rev-parse HEAD` as BASE for the lockfile gate of Task 3.

1. Edit `mise.toml` with the Edit tool only, never a shell write: it is governed (governance/governed-paths.txt). Under
   `[settings]`, after `locked = true`, add `minimum_release_age = "7d"`. Above it, add a `#` comment in the style of the
   file, at most 120 columns, that says:
   - mise holds back every release younger than seven days, the same cooldown Renovate applies (CICD-04);
   - the cutoff applies when mise resolves a version request (Node.js `26` from `.nvmrc`, `latest`) and when
     `mise lock --bump`, the command of Renovate's lock file maintenance, refreshes `mise.lock`, and the npm and pipx
     tools pass it to `aube` and `uv` for their transitive dependencies;
   - exact pins and the versions recorded in `mise.lock` are not filtered, so installs replay the lock;
   - `renovate.json5` leaves the lock file maintenance cooldown of mise to this setting.

   Do not use `mise settings set`, which writes the file through mise. `7d` is the duration syntax that the
   mise docs (`settings.toml`, `minimum_release_age`) and `mise lock --help` (`--minimum-release-age`) accept.
2. Read the setting back. `mise settings get minimum_release_age` and
   `MISE_ENV=upstream mise settings get minimum_release_age` must both print `7d`. `mise lock --check` and
   `MISE_ENV=upstream mise lock --check` must exit 0. `MISE_ENV=upstream mise ls --current` must still list
   `http:coderabbit` 0.9.7: the exact pin is not filtered, and `mise.upstream.toml` needs no change.
3. Prove the lock file maintenance behaviour on scratch copies, never in the worktree. Make a new empty directory in your
   scratchpad (or `mktemp -d` when no scratchpad is given) and call it LFM_SCRATCH. Shell state does not persist, so
   write the literal path into every command. Run each git command on its own (.claude/CLAUDE.md, Agent Git Workflow).
   - Snapshots: `git stash create` prints a commit of the edited working tree without changing anything. Then
     `git archive -o LFM_SCRATCH/with.tar <that commit>` and `git archive -o LFM_SCRATCH/head.tar HEAD`.
   - Extract with.tar into LFM_SCRATCH/with-setting and into LFM_SCRATCH/safe-mode, and head.tar into
     LFM_SCRATCH/control. In each copy run `git -C <copy> init -q`, `git -C <copy> add -A` and
     `git -C <copy> -c commit.gpgsign=false commit -q -m base`.
   - In with-setting and control, run `MISE_TRUSTED_CONFIG_PATHS=LFM_SCRATCH mise lock --bump` from inside the copy. That
     is the equivalent of Renovate's `mise trust` plus `mise lock --bump` outside safe mode (see the evidence in
     context). In safe-mode, run `MISE_SAFE=1 mise lock --bump` and record what it does to `mise.lock` (planning saw
     node and java pruned) and what `MISE_SAFE=1 mise settings get minimum_release_age` prints. This run only provides
     evidence for the docs statement in Task 3, so it has no pass condition.
   - In with-setting, also run `MISE_TRUSTED_CONFIG_PATHS=LFM_SCRATCH mise lock --bump --dry-run --json --minimum-release-age 8d`
     on a fresh extraction of with.tar. While the newest Node.js 26 release is younger than eight days by its nodejs.org
     date, node must stay at the locked 26.13.1. That shows the cutoff filters node, and that the 7-day result for node
     comes from mise dating releases by day.
   - Write LFM_SCRATCH/lfm-check.sh, a bash script that is never committed. Given a copy, it lists every version the
     refresh added and exits 1 if any of them is younger than seven days. It checks three things:
     - (a) Every `name@version` key on an added line of the `packages:` section of `git -C <copy> diff -U0` over the
       `aube-lock.yaml` files under `.mise/locks`. Look up each publish time as `.time[version]` of
       `https://registry.npmjs.org/<name with / encoded as %2F>` with curl and jq. It is YOUNG when it is later than
       now minus seven days, in UTC.
     - (b) Every tool whose version set differs between `git -C <copy> show HEAD:mise.lock` and the refreshed
       `mise.lock`. Compare them with `mise x -- python3 -I` and `tomllib`. For node, compare the `date` of `v<version>`
       in `https://nodejs.org/dist/index.json` with today minus seven days, by day as mise does. Print any other changed
       tool as CHECK, with the version, for a manual release-date lookup.
     - (c) A changed `exclude-newer` in a `uv.lock` under `.mise/locks/pipx-*`. It is YOUNG when it is later than now
       minus seven days.
     The script prints one line per item: ecosystem, name, version, release time, then `ok`, `YOUNG` or `CHECK`.
   - Expected: `bash LFM_SCRATCH/lfm-check.sh LFM_SCRATCH/with-setting` exits 0 with no CHECK line. The same script on
     LFM_SCRATCH/control exits 1 and lists the `uv.lock` cutoff, plus jose 6.3.0 and undici 7.30.5 while they are
     younger than seven days.
   - If with-setting fails, stop and report blocked with the script output. Do not change the setting to fit.
4. Replay check, which emulates CI. From the worktree root run
   `MISE_DATA_DIR=LFM_SCRATCH/data mise install node npm:@upstash/context7-mcp`. Then read the `version` field of every
   `node_modules/jose/package.json` and `node_modules/undici/package.json` under
   LFM_SCRATCH/data/installs/npm-upstash-context7-mcp. jose 6.2.19 and undici 7.30.3 must be among them: they are the
   locked versions, both younger than seven days, which shows a configured cutoff does not filter a lock.
5. Gates before the commit, per the verify-touched-modules skill (sections 2 and 5). Run each command on its own from the
   worktree root:
   - the CI Lint job steps: `mise x -- actionlint`; `mise x -- zizmor --no-progress .github/workflows .github/actions`;
     shellcheck over `git ls-files -z '*.sh'`; `mise x -- editorconfig-checker`; `mise x -- reuse lint`; typos and Vale
     exactly as docs/tooling.md (Prose and spelling) runs them;
   - the line-ending renormalisation check on a copy of the index: `git rev-parse --git-path index`, copy that file to
     LFM_SCRATCH/index, then `GIT_INDEX_FILE=LFM_SCRATCH/index git add --renormalize .` and
     `GIT_INDEX_FILE=LFM_SCRATCH/index git diff --cached --exit-code --stat`;
   - `mise x -- renovate-config-validator --strict renovate.json5`; `docker compose config --quiet`; every tracked
     `scripts/test-*.sh` and `scripts/*/test-*.sh` run with bash under `mise x --`;
   - `scripts/doctor.sh --ci`: `mise` and `tools` must be ok. The `gsd` step is skipped in an agent worktree, which has
     no GSD installation; the orchestrator runs the full `scripts/doctor.sh` in the main checkout after the merge-back;
   - `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`. Taplo formats `mise.toml`; fix a failure
     with `spotlessApply`.

   No Kotlin or Gradle file changes, so Qodana is not run. Fix every finding at its cause, with no suppression, baseline,
   exclusion or skipped task.
6. `git status --porcelain` must list only `mise.toml`. Stage it by name and commit it alone with the message
   `chore(deps): hold back releases younger than seven days in mise`. The body says that the cutoff applies to version
   requests and to `mise lock --bump`, that locked versions and exact pins are not filtered, and that a scratch refresh
   proved the cutoff. End it with the Co-Authored-By trailer from the attribution reminder. Do not put any `#` issue
   reference or URL in the message.
  </action>
  <verify>
    <automated>test "$(mise settings get minimum_release_age)" = 7d && test "$(MISE_ENV=upstream mise settings get minimum_release_age)" = 7d && mise lock --check && MISE_ENV=upstream mise lock --check   # at HEAD the first test fails: mise reports the setting as not set</automated>
    <automated>test "$(grep -c '^minimum_release_age = "7d"$' mise.toml)" -ge 1   # line count [HEAD=0 EXPECT>=1]</automated>
    <automated>git diff --quiet HEAD -- mise.lock mise.upstream.lock .mise/locks   # exit status [HEAD=0 EXPECT==0 @ecdb709 GUARD MUTATION: running mise lock --bump in the worktree rewrites mise.lock and turns it to 1], run on its own</automated>
    <automated>bash LFM_SCRATCH/lfm-check.sh LFM_SCRATCH/with-setting && ! bash LFM_SCRATCH/lfm-check.sh LFM_SCRATCH/control   # literal LFM_SCRATCH path; EXPECT exit 0 overall</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain</automated>
  </verify>
  <done>`mise.toml` carries the commented `minimum_release_age = "7d"` and is committed alone. Both environments read it
  as `7d` and lock checks pass. The scratch refresh with the setting adds nothing younger than seven days, and the
  control reproduces pull request 20. The replay install keeps the locked versions. Every Lint step,
  `scripts/doctor.sh --ci` (`mise` and `tools` ok), `spotlessCheck` and `checkToolingInventory` passed on the committed
  content. No lockfile changed.</done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Task 2: Decide how Gradle lock file maintenance is handled, because it keeps pull request 20 pending</name>
  <decision>How to handle the Gradle lock file maintenance updates. They share Renovate's lock file maintenance branch with
  the mise update and keep `renovate/stability-days` pending even after decision 2 lands.</decision>
  <context>
Decision 2 of 2026-12-07 removes Renovate's age check from mise lock file maintenance and deliberately leaves Gradle out:
Gradle has no release-age cooldown of its own, and lock file maintenance changes no Gradle lockfile today. Planning
checked how Renovate builds the branch (see the evidence in the plan context). Renovate 45.x creates a lock file
maintenance update for every Gradle package file even though no `gradle.lockfile` exists; Gradle dependency locking is
planned for Phase 6. All lock file maintenance updates go into the one branch `renovate/lock-file-maintenance`, and the
stability check is pending as soon as any update of the branch has a minimum release age and no release timestamp.

A local Renovate lookup on a fixture with decision 2 alone showed the mise update at `null` and the Gradle update still at
`"7 days"`, so pull request 20 would stay pending. The Gradle update changes no file today. It only carries the age check
that can never pass.

Whichever option is chosen, Task 3 still adds the mise rule of decision 2 unchanged, and Task 1's mise setting is
unaffected. After the merge, pull request 20 still shows its old pending status on its current head until someone ticks
its rebase/retry checkbox (it rebases only on conflict).
  </context>
  <options>
    <option id="disable-gradle-lfm">
      <name>Recommended: switch Gradle lock file maintenance off until Gradle dependency locking exists</name>
      <pros>Pull request 20 is unblocked. The seven-day policy is not loosened anywhere: nothing is exempted, and the
      update being switched off changes no file today. Gradle's cooldown is not "moved" anywhere it cannot be enforced.
      This matches the intent of decision 2. Adds one rule: `matchManagers: ["gradle"]`,
      `matchUpdateTypes: ["lockFileMaintenance"]`, `enabled: false`.</pros>
      <cons>One more rule than decision 2 named. The Phase 6 work that adds Gradle lockfiles must switch it back on and
      decide how a Gradle lock refresh waits seven days, because Gradle cannot enforce that itself. The rule comment and
      docs/tooling.md say so, and the orchestrator should capture a todo for Phase 6.</cons>
    </option>
    <option id="null-gradle-lfm">
      <name>Also set minimumReleaseAge: null for Gradle lock file maintenance</name>
      <pros>Unblocks pull request 20 and keeps Gradle lock file maintenance switched on.</pros>
      <cons>Once Phase 6 adds Gradle lockfiles, Renovate's Gradle lock refresh adopts brand-new versions with no cooldown
      at all, because Gradle has none. That is a silent loosening of CICD-04 unless Phase 6 remembers to revisit it.
      Contradicts the reason decision 2 gave for leaving Gradle out.</cons>
    </option>
    <option id="mise-only">
      <name>Keep decision 2 exactly as written (mise rule only)</name>
      <pros>No change beyond the decided rule. The mise cooldown and the docs still land.</pros>
      <cons>Pull request 20 stays pending on `renovate/stability-days`, so the goal of the task is not met. The rule
      comment and docs must then say that the Gradle update keeps the shared branch pending.</cons>
    </option>
  </options>
  <resume-signal>Reply with disable-gradle-lfm, null-gradle-lfm or mise-only. If the orchestrator already obtained the
  author's answer before dispatch, it passes it in the executor prompt and this checkpoint resolves at once.</resume-signal>
</task>

<task type="auto">
  <name>Task 3: Renovate rules for lock file maintenance and the decision record in docs/tooling.md</name>
  <files>renovate.json5, docs/tooling.md</files>
  <precondition>Task 2 has an answer from the author: disable-gradle-lfm, null-gradle-lfm or mise-only. Without one, stop at the checkpoint.</precondition>
  <action>
Implements decision 2, with the Gradle handling selected in Task 2, and decision 3. Edit `renovate.json5` with the Edit
tool only, because it is governed. `docs/tooling.md` is not governed, but use the file tools there too.

1. `renovate.json5`. Read the whole file first and keep its comment style: `//` comments above each rule, a
   `description`, 120 columns, British English.
   - Mise rule (always). Insert a new rule directly after the npm cooldown rule (the first package rule), so that the
     cooldown rules stay together at the top. Write it as `description`, `matchManagers: ["mise"]`,
     `matchUpdateTypes: ["lockFileMaintenance"]` and `minimumReleaseAge: null`. Add a `prBodyNotes` entry (Claude's
     discretion, recorded in the SUMMARY). It says that mise holds lock file maintenance to its own seven-day cooldown
     (`minimum_release_age` in `mise.toml`), so Renovate shows no stability check here. Before merging, the reviewer
     confirms that `mise.lock` still lists `node` and `java` and that no version the pull request adds is younger than
     seven days, because mise reads the setting only while Renovate runs `mise lock` outside mise safe mode
     (docs/tooling.md, Notes).
   - Comment above the mise rule. It says:
     - lock file maintenance updates carry no release timestamp, so under `timestamp-required` Renovate's own check
       stays pending for good (Renovate docs, Minimum Release Age, lock file maintenance updates);
     - for the mise manager the cooldown therefore lives in mise: `mise lock --bump`, the command this update runs,
       holds back every version younger than seven days (`minimum_release_age` in mise.toml);
     - Renovate does not read that setting yet, so this rule removes only Renovate's duplicate check, and the
       cooldown is moved, not waived;
     - Gradle lock file maintenance is deliberately not covered by this rule: Gradle has no release-age cooldown of its
       own, and lock file maintenance changes no Gradle lockfile today.
   - Gradle, by the Task 2 answer:
     - disable-gradle-lfm: add a second rule right after the mise rule: `description`, `matchManagers: ["gradle"]`,
       `matchUpdateTypes: ["lockFileMaintenance"]`, `enabled: false`. Its comment says three things. Renovate creates a
       Gradle lock file maintenance update for every Gradle build file even without a `gradle.lockfile`, and that update
       kept the shared lock file maintenance pull request pending. Gradle cannot hold a refresh back itself, so the
       update is switched off rather than exempted. The change that adds Gradle lockfiles (Phase 6) switches it back on
       and decides how a Gradle lock refresh waits seven days.
     - null-gradle-lfm: add a second rule `matchManagers: ["gradle"]`, `matchUpdateTypes: ["lockFileMaintenance"]`,
       `minimumReleaseAge: null`. Its comment states the author's decision and that Phase 6 must revisit it before
       Gradle lockfiles exist, because from then on the refresh would have no cooldown.
     - mise-only: add no Gradle rule. Extend the mise rule comment to say that the Gradle update in the same branch
       keeps `renovate/stability-days` pending until Gradle is handled.
   - Header comment (lines 6 to 10). Add that lock file maintenance has no release timestamp, so for mise the cooldown
     lives in `mise.toml` and a package rule removes Renovate's own check, which is not an exception. Keep the sentence
     that exceptions are listed in docs/tooling.md.
   - Ordering comment above `packageRules`. Change "the npm cooldown comes first" so that it covers the cooldown rules,
     including the new rule or rules.
   - Leave every other key and rule unchanged: the top-level `minimumReleaseAge: "7 days"`, the npm rule, the automerge
     rules and the last rebase rule.
2. `docs/tooling.md`, Notes. Add one bullet directly after the bullet that starts "Renovate holds every release back for
   seven days (CICD-04)". It says:
   - Renovate's lock file maintenance (weekly; for mise `mise lock --bump`, which refreshes `mise.lock` and the sidecar
     lockfiles under `.mise/locks`) carries no release timestamp. Under the default `timestamp-required`,
     `renovate/stability-days` therefore stayed pending on the lock file maintenance pull request from 2026-11-23.
   - The cooldown of that refresh lives in mise: `minimum_release_age = "7d"` under `[settings]` in `mise.toml`. It
     applies when mise resolves a request (Node.js from `.nvmrc`, `latest`) and when `mise lock --bump` re-resolves.
     `aube` and `uv` apply it to the transitive dependencies of the npm and pipx tools. Exact pins and locked versions
     are not filtered, so `mise install` and CI replay the lock unchanged. The `upstream` environment inherits it.
     Renovate's own cooldown still governs every version it proposes in `mise.toml`.
   - A `renovate.json5` package rule removes Renovate's own check from lock file maintenance of the mise manager only.
     The cooldown moved; this is not an exception like the two listed in the bullet above.
   - Gradle, as decided in Task 2 (switched off until Phase 6 adds Gradle lockfiles, exempted with a Phase 6 revisit,
     or still pending).
   - The limit: mise reads project settings only for a trusted config. Renovate's mise docs default to mise safe mode,
     which ignores project `[settings]`. The hosted Renovate runs `mise trust` and `mise lock` for this repository: its
     refreshes keep node and java, which a safe-mode refresh drops. If that ever changes, the refresh falls back to
     mise's 24-hour default and drops node and java. The pull request is never automerged, and its body asks the
     reviewer to check for both.
   - The evidence in one sentence: on 2026-12-07 a scratch refresh with the setting held back jose 6.3.0 and undici
     7.30.5, which the same refresh without it took.

   Write tool names that are not English words in backticks (`aube`, `uv`, `mise lock --bump`), because Vale's spelling
   rule is an error.
3. Prove the rules with a local Renovate lookup, as quick task 261201-vdf did. Make two new empty fixture directories in
   your scratchpad: rfx-base and rfx-after. Into each, write:
   - a `mise.toml` with `[tools]` and `"npm:@upstash/context7-mcp" = "4.9.1"`;
   - a `gradle/libs.versions.toml` with `[libraries]` and `kotest-assertions = "io.kotest:kotest-assertions-core:6.2.7"`;
   - a copy of `renovate.json5`: rfx-base gets the HEAD version (`git show HEAD:renovate.json5`, written with the
     Write tool), and rfx-after gets the edited file byte for byte.

   Make each fixture a git repository with `git -C <dir> init -q -b main`, `git -C <dir> add -A` and
   `git -C <dir> -c commit.gpgsign=false commit -q -m fixture`. From the worktree root, run
   `mise x -- sh -c "cd '<dir>' && LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local --dry-run=lookup --enabled-managers=mise,gradle"`
   with output to `<scratch>/<dir-name>.log`. It runs without a token and reads only the npm registry and Maven Central.
   - Print `jq -r 'select(.msg=="generateBranchConfig") | .config[] | "\(.manager) \(.depName) \(.updateType) minimumReleaseAge=\(.minimumReleaseAge) automerge=\(.automerge) rebaseWhen=\(.rebaseWhen) branch=\(.branchName)"'`
     for both logs and keep the lines for the SUMMARY.
   - Expected, by the Task 2 answer. disable-gradle-lfm: exactly one lock file maintenance update, mise, at
     `minimumReleaseAge=null automerge=false`. null-gradle-lfm: two, mise and gradle, both at null. mise-only: mise at
     null and gradle at `7 days`. Every other update stays at `7 days`. The base log shows both lock file maintenance
     updates at `7 days`.
   - If no non-lock-file update appears, lower the context7 pin to an older 4.9.x release and rerun.
   - If the after log breaks the expectation, stop and report blocked with the printed lines. Do not change the rule to
     fit.
4. Gates before the commit (verify-touched-modules, sections 2 and 5). Run all the Lint job steps listed in Task 1 step 5
   again, including Vale and typos over `docs/tooling.md`. Then run `scripts/doctor.sh --ci` and
   `mise x -- ./gradlew spotlessCheck checkToolingInventory :build-logic:check --console=plain`. The build-logic TestKit
   suite declares `renovate.json5` as an input (`ImageReferenceCheckFunctionalTest` reads its image regex), takes about
   four minutes and needs a foreground tool timeout that covers it. Prettier formats JSON5 and Markdown through Spotless;
   fix a failure with `spotlessApply`. Fix every finding at its cause.
5. `git status --porcelain` must list only `renovate.json5` and `docs/tooling.md`. Stage both by name and commit them
   together. The message is `ci(renovate): leave the lock file maintenance cooldown of mise to mise`. The body says:
   lock file maintenance has no release timestamp, so Renovate's check never passes; mise now holds the cutoff; the
   Gradle handling chosen by the author; and the local lookup result. End it with the Co-Authored-By trailer, with no `#`
   reference or URL. Then run the lockfile gate against BASE from Task 1.
  </action>
  <verify>
    <automated>mise x -- renovate-config-validator --strict renovate.json5</automated>
    <automated>test "$(grep -c 'matchUpdateTypes: \["lockFileMaintenance"\]' renovate.json5)" -ge 1   # line count [HEAD=0 EXPECT>=1]; the per-option rule set is decided by the lookup gate below</automated>
    <automated>test "$(grep -c 'minimum_release_age' docs/tooling.md)" -ge 1   # [HEAD=0 EXPECT>=1]</automated>
    <automated>jq -s -e '[.[] | select(.msg=="generateBranchConfig") | .config[]] as $u | ($u | map(select(.updateType=="lockFileMaintenance"))) as $l | ($l | length) == 1 and ($l | all(.manager=="mise" and .minimumReleaseAge==null and .automerge==false)) and ($u | map(select(.updateType!="lockFileMaintenance")) | length > 0 and all(.minimumReleaseAge=="7 days"))' SCRATCH/rfx-after.log   # disable-gradle-lfm gate: EXPECT exit 0 on rfx-after.log, exit 1 on rfx-base.log; for the other answers adjust the lock file maintenance count and states as Task 3 step 3 lists</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkToolingInventory :build-logic:check --console=plain</automated>
    <automated>git diff --quiet BASE HEAD -- mise.lock mise.upstream.lock .mise/locks   # BASE = Task 1 start commit; exit status [HEAD=0 EXPECT==0 @ecdb709 GUARD MUTATION: committing a refreshed mise.lock or sidecar turns it to 1], run on its own</automated>
    <human-check>After the merge, tick the rebase/retry checkbox of Renovate's lock file maintenance pull request (20).
    Wait for Renovate's run and CI. Expected for disable-gradle-lfm and null-gradle-lfm: the new head commit has no
    pending `renovate/stability-days`, and the pull request no longer carries `deps:gradle` (disable-gradle-lfm). Every
    version in its diff is at least seven days old: given the evidence, jose and undici may move back to the newest
    releases older than seven days, and the `npm:renovate` sidecar may change too. `mise.lock` still lists node and java.
    For mise-only, the status stays pending.</human-check>
  </verify>
  <done>`renovate.json5` holds the mise lock file maintenance rule (`minimumReleaseAge: null`, with comment and PR body
  note) and the Gradle handling the author chose, and its header and ordering comments are current. The docs/tooling.md
  Notes record the same decision, the Gradle handling and the safe-mode limit. The validator, the local Renovate lookup
  gate, every Lint step, `scripts/doctor.sh --ci`, `spotlessCheck`, `checkToolingInventory` and `:build-logic:check` pass
  on the committed content. Both files are committed in one commit, and no lockfile changed since BASE.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| npm, nodejs.org, PyPI registries to mise.lock and .mise/locks | Versions published by third parties enter the repository through Renovate's lock file maintenance (`mise lock --bump`) |
| Hosted Renovate (Mend) to repository pull requests | An operator-controlled bot decides whether `mise lock` runs trusted (project `[settings]` apply) or in safe mode (they do not) |
| Executor scratch runs to the worktree | Lock refreshes, fixture builds and replay installs must never write tracked files |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-hwp-01 | Tampering | renovate.json5 mise lock file maintenance rule | high | mitigate | Renovate's check is removed only because `minimum_release_age = "7d"` in mise.toml holds `mise lock --bump` to seven days. Task 1 proves it on a scratch refresh with `lfm-check.sh`: nothing added is younger than seven days, and the control takes jose 6.3.0 and undici 7.30.5. The Task 3 lookup shows the update at `automerge=false`, and no automerge rule matches `lockFileMaintenance` |
| T-hwp-02 | Elevation of privilege | Hosted Renovate running mise in safe mode | medium | mitigate | Safe mode ignores project `[settings]`: 24-hour default, and node and java pruned. The mise rule's `prBodyNotes` asks the reviewer to confirm that node and java stay listed and that nothing is younger than seven days. docs/tooling.md Notes states the limit. The pull request is merged only by hand |
| T-hwp-03 | Tampering | Gradle lock file maintenance after Phase 6 lockfiles | medium | mitigate | Handled by the Task 2 decision. disable-gradle-lfm removes the update until Phase 6 decides a cooldown; null-gradle-lfm records the Phase 6 revisit in the rule comment and the docs; mise-only keeps Renovate's check |
| T-hwp-04 | Tampering | Commits of this plan | medium | mitigate | Every lock refresh runs on scratch copies extracted with `git archive`. Before each commit `git status --porcelain` must list only the plan's files, files are staged by name, and `git diff --quiet BASE HEAD -- mise.lock mise.upstream.lock .mise/locks` must exit 0 |
| T-hwp-05 | Denial of service | CI installs (Lint, Doctor, Build jobs) | medium | mitigate | `mise lock --check` exits 0 with the setting, and the replay install into an empty `MISE_DATA_DIR` installs the locked versions, which are younger than seven days, so a configured cutoff does not filter a lock. The CI jobs of the pull request confirm it |
| T-hwp-06 | Information disclosure | Local Renovate lookup and scratch refreshes | low | accept | They run without a token in scratch directories and read only public registries (npm, Maven Central, nodejs.org, PyPI). Logs stay in the scratch directory |
| T-hwp-SC | Tampering | npm/pip/cargo installs | high | accept | No new package is installed. The replay install takes only tools already pinned with checksums in mise.lock and its sidecars, so no package legitimacy checkpoint applies |
</threat_model>

<verification>
- Task 1: the setting reads `7d` in both mise environments, lock checks pass, and the scratch refresh with the setting
  adds nothing younger than seven days while the control reproduces pull request 20. The replay install keeps the locked
  versions. The Lint steps, `scripts/doctor.sh --ci`, `spotlessCheck` and `checkToolingInventory` are green on the
  committed `mise.toml`.
- Task 2: the author's answer is recorded in the SUMMARY with the option id.
- Task 3: the validator and the Renovate lookup gate pass for the chosen option. The Lint steps, `scripts/doctor.sh
  --ci`, `spotlessCheck`, `checkToolingInventory` and `:build-logic:check` are green on the committed `renovate.json5` and
  `docs/tooling.md`. No lockfile changed since BASE.
- After the merge-back, the orchestrator runs `scripts/doctor.sh` in the main checkout, where `gsd`, `mise` and `tools`
  must be ok. After the merge to `main`, the human check of Task 3 applies.
- SUMMARY: every command verbatim, with its result and the commit it ran on (verify-touched-modules, section 7). Include
  the `lfm-check.sh` output for both copies, the safe-mode observation, the 8-day node result, the replay-install
  versions, the Renovate lookup lines for both fixtures, and the nodejs.org date and GitHub publish time of the Node.js
  version the refresh chose.
</verification>

<success_criteria>
- mise holds every version resolution and every `mise lock --bump` to seven days (decision 1), proven on a scratch copy
  of the committed tree. CI installs and the upstream environment are unaffected.
- Renovate no longer runs its own age check on mise lock file maintenance (decision 2). Gradle lock file maintenance is
  handled as the author chose in Task 2. With disable-gradle-lfm or null-gradle-lfm, no update of the lock file
  maintenance branch carries a minimum release age, so `renovate/stability-days` can no longer stay pending.
- docs/tooling.md and the renovate.json5 comments tell the same story (decision 3): the cooldown moved and was not
  waived, how Gradle is handled, and the safe-mode limit.
- Nothing loosens the seven-day policy, there are no suppressions or baselines, no lockfile is committed, and only
  `mise.toml`, `renovate.json5` and `docs/tooling.md` change.
</success_criteria>

<output>
Create `.planning/quick/261207-hwp-move-the-lock-file-maintenance-cooldown-/261207-hwp-SUMMARY.md` when done
</output>
