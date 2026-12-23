---
phase: quick-261223-cbg
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - renovate.json5
  - .planning/todos/completed/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md
  - .planning/todos/pending/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md
files_deleted:
  - .planning/todos/pending/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md
autonomous: true
requirements: [CICD-04]

estimate:
  tokens: 40000
  raw_tokens: 80000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "renovate.json5 writes the package patterns of the formatting and analysis tools once, in the group rule `Formatting and analysis tools`; the patch automerge rule of these tools matches the group with `matchJsonata` on its `groupName` and keeps `matchUpdateTypes: [\"patch\"]` and `automerge: true`, so a tool added to the group gets its patch updates automerged with no second edit"
    - "Renovate's own rule engine, the mise-pinned renovate 45.38.0, gives every update of an 85-case matrix (the nine real coordinates of the group and eight controls, each as a major, minor, patch, digest and pinDigest update) the same automerge value and groupName under the HEAD file and under the changed file: 0 differences and 13 automerged cases on each side; a wrong group name in the expression gives 9 differences"
    - "A local Renovate lookup dry run (`--platform=local --dry-run=lookup`, no token) on two fixtures that differ only in renovate.json5 proposes the same upgrades with the same branch, automerge value and group; a patch upgrade of the group automerges, a minor upgrade of the group and a patch upgrade of another group do not"
    - "`mise x -- scripts/lint.sh renovate` (the strict config validator and the pull request note check) exits 0, `spotlessCheck` and `checkUpstreamRecords` pass, and the full `mise x -- scripts/lint.sh` passes after the last commit"
    - "The todo is in .planning/todos/completed/ with an Outcome, closed through the GSD todo verb, and .planning/STATE.md is not edited"
  artifacts:
    - path: "renovate.json5"
      provides: "The Renovate configuration whose patch automerge rule of the formatting and analysis tools matches their group by name"
      contains: "matchJsonata: [\"groupName = 'formatting and analysis'\"],"
    - path: ".planning/todos/completed/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "renovate.json5"
      to: "renovate.json5"
      via: "the automerge rule's matchJsonata reads the groupName that the earlier group rule `Formatting and analysis tools` sets in the same pass of applyPackageRules, which applies the rules in order"
      pattern: "groupName = 'formatting and analysis'"
    - from: "scripts/lint.sh"
      to: "renovate.json5"
      via: "step_renovate runs renovate-config-validator --strict renovate.json5 and scripts/lint/renovate-notes.sh"
      pattern: "renovate-config-validator --strict renovate.json5"
---

<objective>
Write the package list of the formatting and analysis tools once in `renovate.json5`. Today the same eight patterns
(Spotless, ktfmt, Prettier, detekt and Dokka) stand in two rules: the group rule `Formatting and analysis tools`, which
puts their updates into one pull request, and the rule `Automerge patch updates of the formatting and analysis tools`.
A tool added to one list and not the other would be grouped but never automerged, or the reverse. This breaks question 2
of ADR-0029 (audit finding T-57). After the change the automerge rule selects the group by its name with
`matchJsonata`, as the rebase rule at the end of the file already selects by the settled `automerge` value, and the
list stays only in the group rule.

Purpose: one place to change when a formatting tool is added or removed, with the automerge set unchanged: the same
updates merge themselves as before, and no other update starts to.
Output: the edited `renovate.json5`, the equivalence evidence (Renovate's rule engine over a case matrix and a local
lookup dry run), and the completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md
@.claude/skills/verify-before-commit/SKILL.md

No CONTEXT.md exists for a quick item. The planning decisions below are the decisions of this plan, measured at HEAD
7428d255 of the branch `gsd/phase-4-script-cohesion` (quick batch 261223-cbb). The item touches no Kotlin, Axon or DCB
code. The todo cites `renovate.json5:301-310`, `:341-350` and `:472`; at HEAD these are lines 304-317 (the group rule),
344-358 (the automerge rule) and 477 (the `matchJsonata` of the rebase rule).
</context>

<planning_decisions>
1. **How `matchJsonata` sees the group.** Grounded in the pinned Renovate 45.38.0 (`mise where npm:renovate`, then
   `node_modules/renovate/dist/util/package-rules/index.js` and `jsonata.js`): `applyPackageRules` tests the rules in
   order against a running config and merges each matching rule into it before it tests the next one, and the JSONata
   matcher evaluates each expression against that running config (the docs: "A JSONata expression to match against the
   full config object"). So when the automerge rule is tested, the group rule earlier in the list has already set
   `groupName` to `formatting and analysis`. The rebase rule at the end of the file relies on the same order for
   `automerge`. Renovate has no `matchGroupNames` matcher, so `matchJsonata` is the one way to select a group.
2. **Nothing else overrides the name.** Between the group rule and the automerge rule only two rules set a `groupName`:
   `github-actions` (manager github-actions) and `dev tools` (manager mise, minor, patch and digest). None of the
   group's tools comes from these managers: Spotless, detekt and Dokka come from the gradle manager and ktfmt and
   Prettier from the custom regex manager over the annotated `[versions]` keys of `gradle/libs.versions.toml`. The
   presets of `extends` come before every repository rule, and no preset uses the name `formatting and analysis`. The
   probe of Task 1 also covers a hypothetical Prettier from mise: it lands in `dev tools`, and the mise patch rule
   automerges its patch under both files, so even that case does not change.
3. **The rule keeps its form.** The automerge rule keeps its description, `matchUpdateTypes: ["patch"]` and
   `automerge: true`, as the other two automerge rules of D-12 do; only `matchPackageNames` becomes
   `matchJsonata: ["groupName = 'formatting and analysis'"]`. The JSONata string literal uses single quotes, so the
   JSON5 string needs no escape. The comment above `packageRules` (groups before automerge) and the D-12 comment
   ("exactly three rules") stay true and unchanged.
4. **The new coupling is named where it is read.** The automerge rule now depends on the group name. A renamed group
   would silently stop the automerge of these patches, a fail-safe direction (pull requests wait for a person, nothing
   merges unreviewed), so a comment on each rule names the link instead of a new check: the group rule says that a tool
   added there also gets its patch updates automerged and that a new group name must be written in the automerge rule,
   and the automerge rule says why it can read the name. The target_text block gives the exact lines.
5. **Proof, deterministic.** A scratch Node probe (never committed) imports `applyPackageRules`,
   `resolveConfigPresets`, `getConfig` and `mergeChildConfig` from the pinned Renovate and compares the HEAD file with
   the changed file over the case matrix of block C. It mirrors Renovate's passes: once per dependency before lookup,
   then the `datasource-merge` and `update-type-merge` passes per update. At planning it printed
   `cases=85 diffs=0 automerge-true old=13 new=13` for the target text and `cases=85 diffs=9 automerge-true old=13 new=4`
   for a mutant whose expression names another group, so it can fail. The planner's prototype is
   `/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/cbg-probe/automerge-equivalence.mjs`;
   copy it to the executor's scratchpad when it still exists, otherwise write it from block C.
6. **Proof, as the verify-before-commit skill asks for `renovate.json5`.** The `renovate` step of `scripts/lint.sh`
   decides validity by its exit status (the validator prints a pre-existing `RE2 not usable` warning and still exits
   0; that warning is not a finding). Then a lookup dry run with `--platform=local` proves the grouping and the
   proposed updates. It runs on two tiny fixture repositories (block D) that differ only in `renovate.json5`, because a
   local run reads only the files that `git ls-files` lists and the real catalog may have no pending update of the
   group on the day. The fixture pins older releases so that the group has a patch and a minor upgrade. It reads only
   Maven Central, the Gradle Plugin Portal and the npm registry, so it needs no token: each lookup runs under
   `env -u RENOVATE_TOKEN -u GITHUB_COM_TOKEN -u RENOVATE_GITHUB_COM_TOKEN -u GITHUB_TOKEN`, so no token reaches it
   even when the shell has one, and with `RENOVATE_BASE_DIR` and `RENOVATE_CACHE_DIR` under the scratchpad, so it
   writes nothing to the shared default directories. The log line `Using configured cacheDir: <dir>` proves the
   setting took effect. No command of this plan prints a token. At planning both runs exited 0 and gave the same five
   lines, three of them automerged, and a run with these settings gave the same lines.
7. **Rule owners (ADR-0029).** The group rule of `renovate.json5` owns the package list; the automerge rule owns the
   decision that patch updates of the group merge themselves (D-12); the verify-before-commit skill owns how a change to
   `renovate.json5` is checked; ADR-0015 owns the governed-edit prompt. No rule moves.
8. **Governed file.** `renovate.json5` is a governed path: edit it with the Edit tool only, so the hooks of ADR-0015
   ask the author. When the author declines, stop and report; never work around the prompt. The pull request of the
   batch therefore needs the `governance-approved` label (merge-pull-request skill). Keep off
   `governance/governed-paths.txt`, `.claude/settings.json`, `.gitignore` and `build-logic/**`, which the parallel lane
   of quick task 261223-axb edits. Sibling 261223-cbf of batch 261223-cbb runs after this item and edits only the
   comment lines of `renovate.json5` that give the never-exempt reasons (the GSD rule and the Axon Framework plugin
   rule); this plan's gates, the checksums included, run on this item's own commit before that edit, and Task 2 checks
   that the item's base still holds the planned file (blob `74f81b8b6a6884a76624f5fb6e8d59ae61365d70`). This item
   needs nothing from a sibling, so `depends_on` is empty.
9. **Worktree and records.** Run each git command on its own, never inside a loop, an `&&` chain or a redirect. `$T`
   is `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists; it is git-ignored, so in an executor worktree
   it is the same path under the main checkout, the parent directory of the output of
   `git rev-parse --path-format=absolute --git-common-dir`. Commit with plain `git add` and `git commit`, because the
   GSD commit helper drops a staged deletion (UP-0033) and the todo move stages one. Do not edit `.planning/STATE.md`:
   the coordinator of the batch owns it. Run no Prettier `--write` on `.planning/`. SCRATCH in the commands below is the
   executor's own scratchpad directory. The item's base is the HEAD of the worktree before Task 1: the executor runs
   `git rev-parse HEAD` on its own and writes the 40-character SHA it prints to `SCRATCH/base-rev` with the Write tool,
   and Task 2 measures the item's commits from it, because the batch branch may already hold merged siblings.
10. **Checks.** Every verify block runs as one script that stops at the first failed gate, prints
    `GATE FAILED: <gate>` and exits 1, so its exit status is the verdict. Task 1: the probe, the `renovate` lint step,
    `spotlessCheck` (Prettier formats JSON5; the Prettier 3.10.2 that ships with the pinned Renovate left the target
    text unchanged at planning) and `checkUpstreamRecords` (it reads the `UPSTREAM:` markers of every `.json5` file).
    Task 2: the lookup comparison, the committed state (a clean tree; changed paths since the base exactly
    `renovate.json5`, the todo move and this item's quick directory; `.planning/STATE.md` untouched) and the full
    `mise x -- scripts/lint.sh` after the last commit. No Kotlin or Gradle file changes, so Qodana and the
    architecture suites do not run.
11. **ADR-0029 review.** In Task 2 the executor asks the four questions of ADR-0029 Confirmation about the two edited
    rules. A "no" that this change causes is fixed here. Any other "no" goes into the SUMMARY with the artifact, the
    question, the evidence and the pending todo that covers it, if one does; it is not fixed here.
</planning_decisions>

<target_text>
Every block below gives exact text. "Line N" is the line number at HEAD 7428d255. Leading spaces are partly listing
indentation: the lines of blocks A and B carry four spaces of listing before the file's own indentation (so the comment
lines start at column 7 of the file), and the catalog lines of block D carry eight spaces of listing and start at column
1 of the file.

A. `renovate.json5`, the group rule: insert these two lines between line 304 (`    {`) and line 305
(`      description: "Formatting and analysis tools",`). The rest of the rule, its eight patterns included, stays.

          // The automerge rule of these tools below matches this group by its name: a tool added here also gets its patch
          // updates automerged, and a new group name must be written in that rule too.

B. `renovate.json5`, the automerge rule: lines 344-358 become these eight lines.

        {
          // Matches the group by the groupName that the group rule above has already set, because rules apply in order, so
          // the package list of these tools is written once, in the group rule (ADR-0029).
          description: "Automerge patch updates of the formatting and analysis tools",
          matchJsonata: ["groupName = 'formatting and analysis'"],
          matchUpdateTypes: ["patch"],
          automerge: true,
        },

   The whole file then has cksum `560520071 27617` and git blob `cdf4ce447bb742b198a14ad2c9fe6d1d954ba4d7` (HEAD:
   `1903499670 27413`, blob `74f81b8b6a6884a76624f5fb6e8d59ae61365d70`). No new line is longer than 120 columns; the
   file keeps its 29 older long lines (strings and comments that Prettier does not break).

C. The probe, `SCRATCH/automerge-equivalence.mjs`, an ES module run as
`LOG_LEVEL=fatal node SCRATCH/automerge-equivalence.mjs <renovate package dir> <old file> <new file>`, where the
package dir is the real path `$(cd "$(mise where npm:renovate)/node_modules/renovate" && pwd -P)` (the real path,
because `json5` resolves only from there).
   - Load: `createRequire(<dir>/package.json)` gives `json5`; dynamic `import()` of `<dir>/dist/` modules
     `util/package-rules/index.js` (`applyPackageRules`), `config/presets/index.js` (`resolveConfigPresets`, which
     returns `{ config }`), `config/defaults.js` (`getConfig`) and `config/utils.js` (`mergeChildConfig`). Each file is
     parsed with json5, its presets resolved (internal presets, no network), and merged over `getConfig()`. Fail when
     no package rule was resolved.
   - Cases, as `[manager, datasource, depName, packageName]`, each with the update types major, minor, patch, digest and
     pinDigest (17 x 5 = 85 cases). The group: gradle/maven `com.diffplug.spotless:spotless-plugin-gradle` (both names);
     gradle/gradle-plugin `com.diffplug.spotless` with packageName `com.diffplug.spotless:com.diffplug.spotless.gradle.plugin`;
     regex/maven `com.facebook:ktfmt`; regex/npm `prettier`; gradle/maven `dev.detekt:detekt-gradle-plugin` and
     `dev.detekt:detekt-core`; gradle/gradle-plugin `dev.detekt` with packageName `dev.detekt:dev.detekt.gradle.plugin`;
     gradle/maven `org.jetbrains.dokka:dokka-gradle-plugin`; gradle/gradle-plugin `org.jetbrains.dokka` with packageName
     `org.jetbrains.dokka:org.jetbrains.dokka.gradle.plugin`. The controls: gradle/maven
     `org.jetbrains.kotlin:kotlin-stdlib` and `io.kotest:kotest-assertions-core`; mise/github-releases `shellcheck`
     (packageName `koalaman/shellcheck`); mise/npm `@playwright/mcp` and `prettier`; github-actions/github-tags
     `actions/checkout`; regex/npm `@opengsd/gsd-core`; regex/custom.jetbrains-marketplace `io.axoniq.ide.intellij`
     (packageName `18628`). The manager of the custom regex manager is `regex`, as Renovate names it in a lookup log.
   - Per case and per file: `applyPackageRules` on the merged config plus the dependency fields with stage
     `pre-lookup`, then on that result plus `updateType` with `datasource-merge`, then on that result with
     `update-type-merge`. Compare `automerge` and `groupName` of the two files.
   - Output: one line per case (`same` or `DIFF`, the case, both values), then the last line
     `cases=<n> diffs=<d> automerge-true old=<a> new=<b>`; exit 0 when `d` is 0, else 1.

D. The two lookup fixtures, `SCRATCH/rfx-base` and `SCRATCH/rfx-after`. Each holds `gradle/libs.versions.toml` with
exactly these lines, written with the Write tool:

        [versions]
        spotless = "8.11.0"
        # renovate: datasource=maven depName=com.facebook:ktfmt
        ktfmt = "0.64"
        # renovate: datasource=npm depName=prettier
        prettier = "3.10.0"
        dokka = "2.3.0"
        kotest = "6.2.6"

        [libraries]
        spotless-gradle-plugin = { module = "com.diffplug.spotless:spotless-plugin-gradle", version.ref = "spotless" }
        dokka-gradle-plugin = { module = "org.jetbrains.dokka:dokka-gradle-plugin", version.ref = "dokka" }
        kotest-assertions-core = { module = "io.kotest:kotest-assertions-core", version.ref = "kotest" }

        [plugins]
        dokka = { id = "org.jetbrains.dokka", version.ref = "dokka" }

   `rfx-base/renovate.json5` is the copy of HEAD (`SCRATCH/head.json5`); `rfx-after/renovate.json5` is the committed
   file. At planning the upgrade lines of both runs were, sorted:

        renovate/formatting-and-analysis | gradle com.diffplug.spotless:spotless-plugin-gradle minor automerge=false group=formatting and analysis
        renovate/formatting-and-analysis | gradle org.jetbrains.dokka patch automerge=true group=formatting and analysis
        renovate/formatting-and-analysis | gradle org.jetbrains.dokka:dokka-gradle-plugin patch automerge=true group=formatting and analysis
        renovate/formatting-and-analysis | regex prettier patch automerge=true group=formatting and analysis
        renovate/kotest | gradle io.kotest:kotest-assertions-core patch automerge=false group=kotest
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  the todo and this plan, returned `detected: false` (exit 1, a real negative). The item integrates no external API,
  so no `COVERAGE.md` is written.
- Assumption delta (`workflow.assumption_delta` true): `query assumption-delta scan 261223-cbg --json` returned
  `skipped: true, reason: phase_unresolved`, because a quick item has no ROADMAP section, so the checkpoint does not
  fire. A supplementary scan of the todo and this plan through the same library matched only ordinary words ("no
  second edit", "another group", "also", "custom regex manager"); no identity or key turns from one to many, optional
  or chosen, so no decision is recorded.
- Schema push gate (`workflow.schema_push_detection` true): no Payload, Prisma, Drizzle, Supabase or TypeORM file is in
  scope (only `renovate.json5` and a todo), so it is skipped and no push task is injected.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. It has
  no high threat.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "a patch update of a formatting tool automerges through its group": rewrite the automerge rule on the group, prove the automerge set unchanged with Renovate's rule engine, validate and commit</name>
  <files>renovate.json5</files>
  <read_first>
    - renovate.json5 (lines 144-147, 258-358 and 466-480: the order comment, the groups, the automerge rules and the rebase rule)
    - scripts/lint.sh (lines 236-242, step_renovate)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. Record the item's base (planning decision 9): run `git rev-parse HEAD` on its own and write the SHA it prints, with a
   final newline, to `SCRATCH/base-rev` with the Write tool. Confirm with `git status --porcelain -- renovate.json5`
   (on its own) that the file is clean, then copy it: `cp renovate.json5 SCRATCH/head.json5`. Its cksum must be
   `1903499670 27413`; when it differs, the base no longer holds the planned file, so stop and report blocked.
2. Put the probe in place as planning decision 5 and block C of target_text describe, and run it once with the HEAD
   copy as both files: it must print `cases=85 diffs=0 automerge-true old=13 new=13`, which proves the loading and the
   presets work before the edit.
3. With the Edit tool (planning decision 8; the governed-edit hook asks the author), apply block A of target_text to the
   group rule and block B to the automerge rule, per planning decisions 3 and 4. Change nothing else in the file.
4. Run the verify block before the commit; it reads only files, builds the mutant of the guard itself and prints
   `GATE FAILED: <gate>` at the first failed gate. If a gate fails, stop and report blocked with the output; do not
   change the rule, the matrix or the expected values to fit. Prettier left the target text unchanged at planning, so
   a failed `spotlessCheck` means the edit differs from blocks A and B: make it match them.
5. Stage `renovate.json5` with plain `git add` and commit with plain `git commit` (each on its own):
   `chore(quick-261223-cbg): match the automerge rule of the formatting tools on their Renovate group`. The pre-commit
   hook runs on the staged file; when it rejects or reformats it, fix the file, rerun the verify block and commit
   again, never bypassing the hook. Task 2 proves the committed state. Keep the probe output for the SUMMARY: the last
   line of both runs and the 13 automerged cases.
  </action>
  <verify>
    <automated>set -o pipefail; S=SCRATCH; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; R=$(cd "$(mise where npm:renovate)/node_modules/renovate" && pwd -P) || fail 'renovate package dir'; grep -q -x -E '[0-9a-f]{40}' "$S/base-rev" || fail 'base revision recorded'; test "$(cksum < "$S/head.json5")" = '1903499670 27413' || fail 'head copy is the planned HEAD file'; test "$(cksum < renovate.json5)" = '560520071 27617' || fail 'renovate.json5 equals blocks A and B applied to HEAD'; test "$(grep -o -F '"com.facebook:ktfmt"' renovate.json5 | wc -l | tr -d ' ')" = 1 || fail 'package list written once'; test "$(grep -o -F 'groupName: "formatting and analysis"' renovate.json5 | wc -l | tr -d ' ')" = 1 || fail 'group name set once'; test "$(awk 'length > 120 {n++} END {print n+0}' renovate.json5)" = 29 || fail 'no new line over 120 columns'; LOG_LEVEL=fatal node "$S/automerge-equivalence.mjs" "$R" "$S/head.json5" renovate.json5 > "$S/probe.txt" 2>&1 || fail 'probe exit status on the changed file'; test "$(tail -n 1 "$S/probe.txt")" = 'cases=85 diffs=0 automerge-true old=13 new=13' || fail 'probe: same automerge set'; sed "s/groupName = 'formatting and analysis'/groupName = 'formatting'/" renovate.json5 > "$S/mutant.json5" || fail 'mutant built'; LOG_LEVEL=fatal node "$S/automerge-equivalence.mjs" "$R" "$S/head.json5" "$S/mutant.json5" > "$S/probe-mutant.txt" 2>&1; test $? = 1 || fail 'probe exit status on the mutant'; test "$(tail -n 1 "$S/probe-mutant.txt")" = 'cases=85 diffs=9 automerge-true old=13 new=4' || fail 'probe catches the mutant'; mise x -- scripts/lint.sh renovate </dev/null || fail 'renovate lint step'; mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain </dev/null || fail 'spotlessCheck and checkUpstreamRecords'; echo 'all Task 1 gates passed'</automated>
    <!-- base revision file with a 40-character SHA: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- head copy with the HEAD cksum 1903499670 27413, taken before the edit: [HEAD=present EXPECT==present @7428d255 GUARD MUTATION: a copy taken after the edit makes every probe comparison vacuous] -->
    <!-- renovate.json5 with cksum 560520071 27617, blocks A and B applied to HEAD (blob cdf4ce447bb742b198a14ad2c9fe6d1d954ba4d7): [HEAD=absent EXPECT==present @7428d255] -->
    <!-- matches of the ktfmt pattern, so the list stands once: [HEAD=2 EXPECT==1 @7428d255] -->
    <!-- matches of the group name setting: [HEAD=1 EXPECT==1 @7428d255 GUARD MUTATION: a renamed group] -->
    <!-- lines over 120 columns: [HEAD=29 EXPECT==29 @7428d255 GUARD MUTATION: a new comment line over 120] -->
    <!-- probe HEAD copy vs changed file, differences: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: the mutant below gives 9; the cksum and ktfmt gates prove the change itself] -->
    <!-- probe HEAD copy vs changed file, automerged cases on the new side: [HEAD=13 EXPECT==13 @7428d255 GUARD MUTATION: the mutant gives 4] -->
    <!-- probe HEAD copy vs mutant naming another group, differences: [HEAD=absent EXPECT==9 @7428d255] -->
    <!-- renovate lint step exit status: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an unknown option in a package rule fails the strict validator] -->
    <!-- verify block exit status: [HEAD=1 EXPECT==0 @7428d255 GUARD MUTATION: any failed gate prints GATE FAILED with its name and exits 1] -->
  </verify>
  <done>The patch automerge rule of the formatting and analysis tools matches their group with
  `matchJsonata: ["groupName = 'formatting and analysis'"]`, the package list stands only in the group rule, and both
  rules carry the comments of target_text. Renovate's rule engine gives the same automerge value and group for all 85
  cases (13 automerged on each side) and catches the mutant. The `renovate` lint step, `spotlessCheck` and
  `checkUpstreamRecords` pass, and the change is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Prove the grouping and the proposed updates with a local Renovate lookup, close the todo and run the full lint</name>
  <files>.planning/todos/completed/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md, .planning/todos/pending/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md</files>
  <precondition>Task 1 is committed, and SCRATCH/head.json5 still holds the HEAD file (cksum 1903499670 27413).</precondition>
  <read_first>
    - .claude/skills/verify-before-commit/SKILL.md, section 2 (the `renovate.json5` bullet)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation
    - .planning/todos/completed/2026-12-22-correct-what-up-0006-and-up-0013-say-about-an-axon-server-tr.md, section Outcome (the form)
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. Build the fixtures of block D of target_text (planning decision 6): make `SCRATCH/rfx-base/gradle` and
   `SCRATCH/rfx-after/gradle`, write the catalog of block D into each with the Write tool, copy `SCRATCH/head.json5` to
   `SCRATCH/rfx-base/renovate.json5` and the committed `renovate.json5` to `SCRATCH/rfx-after/renovate.json5`. Make each
   a git repository, every git command on its own: `git -C <dir> init -q -b main`, `git -C <dir> add -A`,
   `git -C <dir> -c commit.gpgsign=false commit -q -m fixture`.
2. From the checkout root, run the lookup on each fixture with stdout and stderr in separate files, with every token
   variable unset and Renovate's base and cache directories under the scratchpad (planning decision 6):
   `env -u RENOVATE_TOKEN -u GITHUB_COM_TOKEN -u RENOVATE_GITHUB_COM_TOKEN -u GITHUB_TOKEN RENOVATE_BASE_DIR=SCRATCH/renovate-base RENOVATE_CACHE_DIR=SCRATCH/renovate-cache mise x -- sh -c "cd 'SCRATCH/rfx-base' && LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local --dry-run=lookup --enabled-managers=gradle,custom.regex" > SCRATCH/rfx-base.log 2> SCRATCH/rfx-base.err`,
   then the same for `rfx-after`. Both must exit 0.
3. Run the lookup gates of the verify block (every gate before the one that reads `SCRATCH/base-rev`). If the base
   log has no patch upgrade of the group (a newer release moved an upgrade to minor, or a fresh release is still inside
   the seven-day cooldown), lower that tool's pin in both fixtures to an older patch of its newest minor line, commit
   the fixtures again and rerun both lookups; record the pins in the SUMMARY. If the two runs differ, stop and report
   blocked with both lists; do not change the rule to fit.
4. Close the todo through GSD. Resolve `$T` as planning decision 9 says, then run
   `node "$T" todo complete 2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says: done in quick
   task 261223-cbg (with its date) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`; the package
   list of the formatting and analysis tools stands only in their group rule, and the patch automerge rule matches the
   group with `matchJsonata` on `groupName`; Renovate's rule engine (45.38.0) gave the same automerge value and group
   for all 85 cases of the matrix, and a lookup dry run on two fixtures proposed the same upgrades; the `renovate` lint
   step passes; and the plan and summary directory
   `.planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on/` in a code span. Do not
   edit `.planning/STATE.md`. Stage the removed pending file and the new completed file with plain `git add` on the two
   paths, each git command on its own (UP-0033), and commit with plain `git commit`:
   `docs(quick-261223-cbg): close the todo on the formatting tools package list`.
5. Run the whole verify block after this last commit: the lookup gates, the committed-state gates and the full
   `mise x -- scripts/lint.sh`. Fix each finding at its root, with no suppression, baseline or skipped step, commit each
   fix and run the block again until it prints `all Task 2 gates passed` and exits 0.
6. ADR-0029 review (planning decision 11): ask the four questions about the group rule and the automerge rule, and
   record every answer for the SUMMARY.
7. In the SUMMARY, give the probe's last lines (changed file and mutant), the 13 automerged cases, the sorted upgrade
   lines of both lookups, the pins used, the lint results and the ADR-0029 answers.
  </action>
  <verify>
    <automated>set -o pipefail; S=SCRATCH; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; TODO=2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md; Q=.planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on; F='select(.msg=="generateBranchConfig") | .config[] | "\(.branchName) | \(.manager) \(.depName) \(.updateType) automerge=\(.automerge) group=\(.groupName // "-")"'; test "$(jq -r 'select(.msg | startswith("Using configured cacheDir: ")) | .msg' "$S/rfx-base.log")" = "Using configured cacheDir: $S/renovate-cache" || fail 'base lookup used the scratch cache dir'; test "$(jq -r 'select(.msg | startswith("Using configured cacheDir: ")) | .msg' "$S/rfx-after.log")" = "Using configured cacheDir: $S/renovate-cache" || fail 'after lookup used the scratch cache dir'; jq -r "$F" "$S/rfx-base.log" | sort > "$S/rfx-base.txt" || fail 'base upgrade list'; jq -r "$F" "$S/rfx-after.log" | sort > "$S/rfx-after.txt" || fail 'after upgrade list'; test "$(cksum < "$S/rfx-base/renovate.json5")" = '1903499670 27413' || fail 'base fixture holds the HEAD file'; cmp -s "$S/rfx-after/renovate.json5" renovate.json5 || fail 'after fixture holds the committed file'; test -s "$S/rfx-after.txt" || fail 'after lookup proposed upgrades'; cmp -s "$S/rfx-base.txt" "$S/rfx-after.txt" || fail 'both lookups propose the same upgrades'; test "$(grep -c ' patch automerge=true group=formatting and analysis$' "$S/rfx-after.txt")" -ge 1 || fail 'a patch upgrade of the group automerges'; test "$(grep -c ' automerge=false group=formatting and analysis$' "$S/rfx-after.txt")" -ge 1 || fail 'a group upgrade that is not a patch does not automerge'; test "$(grep -c ' automerge=false group=kotest$' "$S/rfx-after.txt")" -ge 1 || fail 'the kotest control does not automerge'; test "$(jq -s '[.[] | select(.level >= 50)] | length' "$S/rfx-base.log")" = 0 || fail 'no error in the base lookup log'; test "$(jq -s '[.[] | select(.level >= 50)] | length' "$S/rfx-after.log")" = 0 || fail 'no error in the after lookup log'; B=$(cat "$S/base-rev") || fail 'base revision readable'; git merge-base --is-ancestor "$B" HEAD || fail 'base is an ancestor of HEAD'; test "$(git rev-parse "${B}:renovate.json5")" = 74f81b8b6a6884a76624f5fb6e8d59ae61365d70 || fail 'base holds the planned renovate.json5'; test "$(cksum < renovate.json5)" = '560520071 27617' || fail 'renovate.json5 equals the target text'; ST=$(git status --porcelain) || fail 'git status ran'; test -z "$ST" || fail 'clean working tree'; CH=$(git diff --no-renames --name-only "$B" HEAD) || fail 'changed paths listed'; grep -q -x -F renovate.json5 <<<"$CH" || fail 'renovate.json5 committed'; grep -q -x -F ".planning/todos/completed/$TODO" <<<"$CH" || fail 'completed todo committed'; grep -q -x -F ".planning/todos/pending/$TODO" <<<"$CH" || fail 'pending todo removal committed'; test -z "$(grep -x -F .planning/STATE.md <<<"$CH")" || fail '.planning/STATE.md untouched'; test -z "$(grep -v -x -F -e renovate.json5 -e ".planning/todos/completed/$TODO" -e ".planning/todos/pending/$TODO" <<<"$CH" | grep -v -F "$Q/")" || fail 'only renovate.json5, the todo move and the quick directory changed'; test -f ".planning/todos/completed/$TODO" || fail 'completed todo present'; test ! -e ".planning/todos/pending/$TODO" || fail 'pending todo gone'; test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' ".planning/todos/completed/$TODO" | grep -c -F '261223-cbg')" -ge 1 || fail 'Outcome names 261223-cbg'; mise x -- scripts/lint.sh </dev/null || fail 'full lint'; echo 'all Task 2 gates passed'</automated>
    <!-- lookup logs that report the scratch cache dir, Using configured cacheDir: SCRATCH/renovate-cache: [HEAD=absent EXPECT==present @7428d255 GUARD MUTATION: a run without RENOVATE_CACHE_DIR reports the default dir] -->
    <!-- fixture logs and upgrade lists: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- upgrade lines of the base lookup that differ from the after lookup (cmp of the sorted lists; at planning 5 lines each and 0 differences): [HEAD=absent EXPECT==0 @7428d255 GUARD MUTATION: the mutant of Task 1 in rfx-after turns 3 lines to automerge=false] -->
    <!-- after-lookup patch upgrades of the group that automerge (3 at planning: dokka twice and prettier): [HEAD=absent EXPECT>=1 @7428d255] -->
    <!-- after-lookup upgrades of the group that do not automerge (1 at planning: the spotless minor): [HEAD=absent EXPECT>=1 @7428d255] -->
    <!-- after-lookup upgrades of the kotest group that do not automerge, the control (1 at planning, a patch): [HEAD=absent EXPECT>=1 @7428d255] -->
    <!-- error-level lines, level 50 or above, in the after log (0 at planning): [HEAD=absent EXPECT==0 @7428d255] -->
    <!-- completed todo with an Outcome that names 261223-cbg: [HEAD=absent EXPECT==present @7428d255] -->
    <!-- pending copy of the todo: [HEAD=present EXPECT==absent @7428d255] -->
    <!-- full lint exit status after the last commit: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a finding in any step fails it; the renovate step passed at HEAD and on the target text at planning] -->
    <!-- base revision that is an ancestor of HEAD and holds renovate.json5 blob 74f81b8b6a6884a76624f5fb6e8d59ae61365d70: [HEAD=absent EXPECT==present @7428d255 GUARD MUTATION: a sibling that changed renovate.json5 before this item] -->
    <!-- git status --porcelain, lines of output: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an uncommitted fix] -->
    <!-- changed paths since the base that are renovate.json5, the completed todo and the removed pending todo, each present: [HEAD=0 EXPECT==3 @7428d255] -->
    <!-- changed paths since the base that are .planning/STATE.md: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edit of STATE.md, which the coordinator owns] -->
    <!-- changed paths since the base outside renovate.json5, the todo move and this item's quick directory: [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an edit of a lane-axb path or of another file] -->
    <!-- verify block exit status: [HEAD=1 EXPECT==0 @7428d255 GUARD MUTATION: any failed gate prints GATE FAILED with its name and exits 1] -->
  </verify>
  <done>Two local lookups that differ only in `renovate.json5` propose the same upgrades with the same branch,
  automerge value and group, with an automerged patch upgrade of the group, a group upgrade that is not automerged and
  a non-automerged control. The todo is completed with an Outcome, STATE.md is untouched, the full lint passes on the
  committed tree, and the ADR-0029 answers are recorded for the SUMMARY.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261223-cbg, its todo, the constraints of the batch) | Plan coverage |
|---|---|
| Write the formatting-tools package list once | Task 1 step 3, blocks A and B; the ktfmt-count and cksum gates |
| The automerge rule matches the group with `matchJsonata`, as the rebase rule does | Planning decisions 1 and 3; block B |
| The automerge set is unchanged, shown by a Renovate dry run or the validator | Task 1 probe over Renovate's rule engine (85 cases, mutant guard); Task 2 lookup dry runs; the `renovate` lint step |
| `mise x -- scripts/lint.sh` (renovate step) passes | Task 1 verify (`renovate` step); Task 2 verify (full run) |
| Todo verification: `renovate-config-validator` | The `renovate` step runs it with `--strict` (Task 1) |
| Todo reason: ADR-0029 question 2, audit T-57 | Objective; planning decision 11 and Task 2 step 6 |
| Constraint: `renovate.json5` is governed, Edit tool only | Planning decision 8; Task 1 step 3 |
| Constraint: check how `matchJsonata` and groups behave in the pinned Renovate | Planning decisions 1 and 2 (read in 45.38.0 source and the docs) |
| Constraint: a deterministic local proof; no GitHub token in a printing command | Planning decisions 5 and 6; neither the probe nor the lookups use a token |
| Constraint: keep off governed-paths.txt, .claude/settings.json, .gitignore and build-logic | None of them is in files_modified (planning decision 8) |
| Constraint: anchor links in planning text sit in code spans | The plan quotes no anchor link |
| Skill verify-before-commit, `renovate.json5` bullet | Task 1 (`renovate` step by exit status), Task 2 (lookup dry runs on committed fixtures, no token) |
| REQ CICD-04 (grouping of Renovate updates) | The group and its automerge keep their behaviour, with the list written once |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Renovate to the main branch | An update that a rule automerges reaches main with no human review once the required checks pass |
| renovate.json5 to the governance check | The file is governed; a change needs the author's prompt answer and the `governance-approved` label |
| scratch probe and lookups to outside registries and secrets | The proofs run pinned Renovate code and read public registries; a token must not be used or printed |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. No threat here is high.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-cbg-01 | Elevation of privilege | the automerge rule matching more updates than before, which would merge unreviewed | medium | mitigate | Task 1 probe: 0 differences over 85 cases with 13 automerged on each side, and the mutant guard; Task 2 lookup comparison; planning decision 2 shows no other rule or preset sets the group name |
| T-261223-cbg-02 | Denial of service | a later rename of the group silently stops the automerge of these patches | low | mitigate | Fail-safe direction (updates wait for a person); the comments of blocks A and B name the link on both rules (planning decision 4) |
| T-261223-cbg-03 | Information disclosure | a GitHub token in a dry-run command or its log | medium | mitigate | The lookups read only Maven Central, the Gradle Plugin Portal and npm, run under `env -u` for `RENOVATE_TOKEN`, `GITHUB_COM_TOKEN`, `RENOVATE_GITHUB_COM_TOKEN` and `GITHUB_TOKEN`, and keep their base and cache directories under the scratchpad; no command of the plan sets or prints a token (planning decision 6) |
| T-261223-cbg-04 | Tampering | the governed `renovate.json5` edited past the hooks of ADR-0015 | low | mitigate | Edit tool only, stop on a declined prompt; the pull request needs `governance-approved` (planning decision 8) |
| T-261223-cbg-05 | Tampering | `.planning/STATE.md` edited by the item while the coordinator owns it | low | mitigate | Planning decision 9; the Task 2 gate tests that `git diff --no-renames --name-only` from the item base holds no `.planning/STATE.md` |
| T-261223-cbg-06 | Tampering | the probe running code from the Renovate install | low | accept | It imports only the mise-pinned, lock-verified renovate 45.38.0 that the lint step already runs |
| T-261223-cbg-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the plan runs the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
Each verify block is one script that prints `GATE FAILED: <gate>` and exits 1 at the first failed gate, and prints
`all Task <n> gates passed` and exits 0 otherwise. At planning both blocks were run under bash and `zsh -f` on scratch
stand-ins (the target text, the fixture logs and a scratch repository with the expected commits; the lint and Gradle
calls stubbed): both passed, and a changed expected value, a dirty tree, a committed `.planning/STATE.md` and a commit
of another path each stopped the block with the name of their gate.

- Task 1 verify: the recorded base, the cksums of the HEAD copy and the changed file, the ktfmt count (the list stands
  once), the group name count, the long-line count, the probe on the changed file (85 cases, 0 differences, 13
  automerged on each side) and on the mutant (exit 1, 9 differences), the `renovate` lint step, `spotlessCheck` and
  `checkUpstreamRecords`.
- Task 2 verify: both lookups on the scratch cache dir, identical upgrade lists with an automerged group patch, a
  non-automerged group upgrade and a non-automerged control, no error-level log line; the base is an ancestor of HEAD
  and holds the planned file; a clean tree; changed paths since the base exactly `renovate.json5`, the todo move and
  this item's quick directory, `.planning/STATE.md` not among them; the completed todo with its Outcome; the full lint.
</verification>

<success_criteria>
- `renovate.json5` writes the formatting and analysis package patterns once, and the automerge rule selects their group
  by name.
- The same updates automerge as before, shown by Renovate's own rule engine and by a local lookup dry run.
- The `renovate` lint step and the full `mise x -- scripts/lint.sh` pass; `spotlessCheck` and `checkUpstreamRecords`
  pass.
- The todo is completed with an Outcome, and `.planning/STATE.md` is untouched.
</success_criteria>

<output>
Create `.planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on/261223-cbg-SUMMARY.md` when done
</output>
