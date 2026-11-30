---
phase: quick-261130-irc
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/config.json
  - governance/gsd-config-policy.json
  - docs/adr/0004-gsd-configuration.md
  - docs/tooling.md
autonomous: true
requirements: [AIDEV-05, AIDEV-06, AIDEV-07, DOC-03]

estimate:
  tokens: 45000
  raw_tokens: 45000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "`.planning/config.json` and `governance/gsd-config-policy.json` both carry the top-level keys `\"runtime\": \"claude\"` and `\"resolve_model_ids\": false` (a JSON boolean), as the last two keys after `granularity`, in the order GSD's own setter appends them; every other key equals the planning base `4be4cd6`, and `.planning/config.json` stays in GSD's `JSON.stringify(config, null, 2)` form, so setting either key again through GSD changes no byte (author decision 2026-11-30)"
    - "With a scratch GSD home whose `.gsd/defaults.json` holds `\"resolve_model_ids\": \"omit\"` and `\"runtime\": \"opencode\"`, `gsd_run query config-get resolve_model_ids --raw` prints `false` and `gsd_run query config-get runtime --raw` prints `claude`; at `4be4cd6` the same probe prints `omit` and fails with `Key not found: runtime`, so the project no longer inherits either key from a machine's defaults"
    - "Agent model resolution does not change: `gsd_run query resolve-model` returns `opus` for `gsd-planner`, `sonnet` for `gsd-executor` and `haiku` for `gsd-plan-checker`, as at `4be4cd6`"
    - "`checkGsdConfigPolicy` passes because the configuration and its policy copy agree"
    - "ADR-0004 records the decision: a new `### Decision:` section on the two explicit keys with the reason, the measurement and the residual (other merged keys stay open to a machine's defaults and only doctor's `gsd-defaults` warning shows them), rejected options 19 to 22, one Context sentence, one Consequences bullet, one revisit trigger and front matter date `2026-11-30`; `checkAdrs` passes"
    - "`docs/tooling.md` tells contributors why doctor's `gsd-defaults` step warns and that the project sets `runtime` and `resolve_model_ids` explicitly, linking ADR-0004"
    - "Prettier (`spotlessPrettierCheck`), Vale (no alert at warning level or above), typos and editorconfig-checker report nothing on the changed files"
  artifacts:
    - path: ".planning/config.json"
      provides: "GSD project configuration with the runtime and model-ID mode set explicitly"
      contains: "\"resolve_model_ids\": false"
    - path: "governance/gsd-config-policy.json"
      provides: "Policy copy that `checkGsdConfigPolicy` compares the configuration against"
      contains: "\"runtime\": \"claude\""
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "Recorded decision, reason, measurement and residual for the two explicit keys"
      contains: "resolve_model_ids"
    - path: "docs/tooling.md"
      provides: "Contributor-facing explanation of the gsd-defaults doctor step and the explicit keys"
      contains: "gsd-defaults"
  key_links:
    - from: ".planning/config.json"
      to: "governance/gsd-config-policy.json"
      via: "checkGsdConfigPolicy (ConfigPolicyCheck) parses both documents and fails on any added, removed or changed key"
    - from: ".planning/config.json"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "ADR-0004, Changing the configuration deliberately, step 4: the reason for a non-obvious key is recorded in the ADR"
    - from: "docs/tooling.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "Markdown link from the doctor section bullet on gsd-defaults"
---

<objective>
Set `"runtime": "claude"` and `"resolve_model_ids": false` explicitly in `.planning/config.json` and in its policy copy
`governance/gsd-config-policy.json`, prove that a machine's `~/.gsd/defaults.json` can no longer change either value
for this project, and record the decision in ADR-0004 and in `docs/tooling.md`. This implements the author decision of
2026-11-30.

Purpose: GSD 1.23.0 (`governance/gsd-version`) fills keys that `.planning/config.json` leaves unset from the
machine-wide `~/.gsd/defaults.json`, one key at a time. The author's machine held `resolve_model_ids: "omit"` and
`runtime: "opencode"` there, written by a GSD install for another runtime. Those keys are now removed from the author's
machine (doctor is green), but any contributor machine can get them back. Setting both keys in the project makes the
project immune to any machine's global defaults for these two keys.

Output: two governed JSON files with two added keys each, an amended ADR-0004, one new bullet in `docs/tooling.md`, and
the measured before and after values of the hostile-defaults probe in the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@/Users/afanasyev/Development/axon5-dcb-courses/.planning/STATE.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/CLAUDE.md
@docs/adr/0004-gsd-configuration.md

Planning base: `4be4cd6` (branch `gsd/phase-03-command-walking-skeleton`). Facts established at planning time
(2026-11-30, GSD 1.23.0 installed and pinned):

- **The merge.** GSD's configuration loader (`.claude/gsd-core/bin/lib/config-loader.cjs`, the GSD installation in the
  main checkout) merges `~/.gsd/defaults.json` per key beneath the project's own keys (`_underGlobalDefaults`,
  `_globalDefaultsLayer`, GSD change #4071). The keys it merges are `GLOBAL_DEFAULTS_RESOLUTION_KEYS`: `model_profile`,
  `commit_docs`, `research`, `plan_checker`, `verifier`, `nyquist_validation`, `post_planning_gaps`,
  `research_before_questions`, `parallelization`, `text_mode`, `resolve_model_ids`, `context_window`,
  `subagent_timeout`, `model_overrides`, `models`, `granularity`, `granularities`, `planning`, `dynamic_routing`,
  `effort`, `fast_mode`, `agent_skills`, `response_language`, `runtime`, `model_profile_overrides`, `model_policy`.
  `_globalDefaultsLayer` skips `runtime` (its comment: the installer stamps it with whichever runtime installed first,
  an install identity) and `planning`.
- **Who writes the shared file.** `.claude/gsd-core/bin/lib/model-resolver.cjs`, comment block #2297: the installer
  writes `resolve_model_ids: "omit"` into the shared `~/.gsd/defaults.json` for every runtime that lacks native model
  aliases (#1156). The install-time model resolver (`readGsdRuntimeProfileResolver` in
  `.claude/gsd-core/bin/lib/install-model-override-resolver.cjs`) reads `runtime` from the project first and from the
  shared file second; it is used by the OpenCode and Kilo agent converters only
  (`.claude/gsd-core/bin/lib/runtime-artifact-layout.cjs`).
- **Key semantics.** `.claude/gsd-core/references/planning-config.md` line 282: `resolve_model_ids` is boolean or
  string, default `false`, values `false`, `true`, `"omit"`; `true` maps aliases to full Claude IDs (taken from GSD's
  catalogue, `MODEL_ALIAS_MAP` in `model-catalog.cjs`); `"omit"` returns the tier alias on Claude Code, the runtime tier
  map where one applies, otherwise an empty string. `.claude/gsd-core/references/model-profile-resolution.md` lines
  57-68 say the same and that on the Claude runtime the tier alias is passed to `model=` as-is. Both `runtime` and
  `resolve_model_ids` are in `validKeys` of `.claude/gsd-core/bin/shared/config-schema.manifest.json`. GSD resolves the
  runtime from the project's `runtime` key before the per-install marker (`runtime-slash.cjs`, `model-resolver.cjs`).
  `planning-config.md` line 458: Claude Code's runtime descriptor declares `dispatch.isolation: harness-worktree`.
- **Probe measured at `4be4cd6`.** With `GSD_HOME` pointing at a scratch directory whose `.gsd/defaults.json` is
  `{"resolve_model_ids":"omit","runtime":"opencode"}`: `gsd_run query config-get resolve_model_ids --raw` printed
  `omit` (exit 0) and `gsd_run query config-get runtime --raw` failed with `Error: Key not found: runtime` (exit 1).
  On a scratch project with both keys set, the same probe printed `false` and `claude`.
- **No behaviour change.** On a copy of the config with and without the two keys, `resolve-model` returned
  `gsd-planner` `opus`, `gsd-executor` `sonnet`, `gsd-plan-checker` `haiku`, `gsd-verifier` `sonnet`,
  `gsd-codebase-mapper` `haiku` both times. The author's real `~/.gsd/defaults.json` now sets no keys, and
  `scripts/doctor.sh` reported `17 ok, 0 warn, 0 fail, 0 skip`.
- **Shape GSD writes.** `.planning/config.json` is exactly `JSON.stringify(config, null, 2)` plus a trailing newline.
  GSD's setter (`cmdConfigSet` in `lib/config.cjs` next to the `gsd_run` launcher) applied to the current file appends
  `"runtime": "claude"` and then `"resolve_model_ids": false` (boolean) after `"granularity": "standard"`; applied
  again to that result it changes no byte.
- **Policy file.** `governance/gsd-config-policy.json` is Prettier-formatted (short arrays on one line), so it differs
  in bytes from the configuration. `checkGsdConfigPolicy` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt`)
  compares the parsed documents, ignoring key order and whitespace. Spotless's Prettier step formats the policy and
  `docs/**/*.md`; `.planning/` is outside Spotless.
- **Governance.** `.planning/config.json` (line 101) and `governance/**` (line 106) are governed in
  `governance/governed-paths.txt`; `docs/adr/` and `docs/tooling.md` are not. Change the governed files with the Edit
  tool, never with shell writes (`.claude/CLAUDE.md`, Agent Git Workflow). In an agent worktree the edit hook does not
  ask; the merge hook asks the author once when the branch is merged (ADR-0015). The Claude Code ask rule
  `Bash(*config-set*)` matches any shell command that contains that text, so no automated command below contains it.
- **Docs baselines.** `docs/tooling.md` mentions the global GSD defaults only in the doctor list (lines 300 and 311) and
  never names the `gsd-defaults` step, `runtime` or `resolve_model_ids`. Vale with `--output=line` prints nothing for
  `docs/adr/0004-gsd-configuration.md` and `docs/tooling.md` (`.vale.ini` `MinAlertLevel = warning`); typos and
  editorconfig-checker pass. Prettier uses `proseWrap: preserve` and `printWidth: 120`, so wrap prose by hand at 120
  columns.
- **ADR house form for an amendment** (commits `e97ce3a`, `261dc6d`): bump the front matter `date` to the amendment
  day, keep `status: "accepted"` and `decision-makers`, add rejected alternatives to Considered Options with the next
  numbers, add a `### Decision:` section before `### Consequences`, add a Consequences bullet and a "When to revisit"
  bullet. `checkAdrs` (`AdrCheck.kt`) requires front matter keys `status`, `date`, `decision-makers` and the sections
  Context and Problem Statement, Considered Options and Decision Outcome.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Set runtime and resolve_model_ids explicitly in the configuration and its policy, end to end</name>
  <files>.planning/config.json, governance/gsd-config-policy.json</files>
  <read_first>.planning/config.json, governance/gsd-config-policy.json</read_first>
  <action>
  Implements the author decision of 2026-11-30 (AIDEV-05). Use the Edit tool for both files; both are governed paths.

  1. `.planning/config.json`: replace the last top-level line `"granularity": "standard"` with that line plus a comma,
     followed by `"runtime": "claude",` and `"resolve_model_ids": false` on their own lines, each indented by two
     spaces, before the closing brace. `false` is the JSON boolean, not a string. The result must be byte-identical to
     what GSD's setter writes (two-space indentation, one trailing newline after the closing brace), so that a later
     `config-set` of either key with the same value changes no byte. Do not touch any other key, and do not reorder keys.
  2. `governance/gsd-config-policy.json`: make the same change at the same position (after `"granularity":
     "standard"`, before the closing brace). Keep the file's Prettier form; two scalar lines need no reflow.
  3. Do not run `spotlessApply` or any formatter that rewrites the governed files; `spotlessPrettierCheck` in the verify
     step proves the policy file is still in Prettier form.
  4. Run the automated verify command from the checkout root. It (a) checks both files against `4be4cd6` for exactly
     these two added keys in this order with every other key unchanged and the configuration in GSD's JSON form,
     (b) runs GSD's setter for both keys on a temporary copy and compares bytes, (c) runs the hostile-defaults probe
     through a scratch `GSD_HOME` that holds `resolve_model_ids` `omit` and `runtime` `opencode`, (d) checks that agent
     model resolution is unchanged, and (e) runs `checkGsdConfigPolicy` and `spotlessPrettierCheck`. Record in the
     SUMMARY the probe values before (from this plan's context: `omit`, `Key not found: runtime`) and after.
  5. Commit both files in one commit, for example
     `chore(quick-261130-irc): set runtime and resolve_model_ids explicitly in the GSD configuration`.
  </action>
  <verify>
    <automated>node -e 'const fs=require("fs"),{execFileSync:x}=require("child_process"),{isDeepStrictEqual:eq}=require("util");for(const f of [".planning/config.json","governance/gsd-config-policy.json"]){const raw=fs.readFileSync(f,"utf8"),now=JSON.parse(raw),base=JSON.parse(x("git",["show","4be4cd6:"+f],{encoding:"utf8"}));if(now.runtime!=="claude")throw new Error(f+": runtime");if(now.resolve_model_ids!==false)throw new Error(f+": resolve_model_ids");if(Object.keys(now).slice(-3).join()!=="granularity,runtime,resolve_model_ids")throw new Error(f+": key order");if(f.startsWith(".planning")&&JSON.stringify(now,null,2)+"\n"!==raw)throw new Error(f+": not in the JSON form GSD writes");delete now.runtime;delete now.resolve_model_ids;if(!eq(now,base))throw new Error(f+": other keys changed")}console.log("ok")' && T="$(mktemp -d)" && mkdir "$T/.planning" && cp .planning/config.json "$T/.planning/config.json" && node -e 'const m=require(process.argv[1]);m.cmdConfigSet(process.argv[2],"runtime","claude",true);m.cmdConfigSet(process.argv[2],"resolve_model_ids","false",true)' "$(dirname "$(command -v gsd_run)")/lib/config.cjs" "$T" >/dev/null && cmp .planning/config.json "$T/.planning/config.json" && rm -rf "$T" && H="$(mktemp -d)" && mkdir "$H/.gsd" && printf '{"resolve_model_ids":"omit","runtime":"opencode"}' > "$H/.gsd/defaults.json" && test "$(GSD_HOME="$H" gsd_run query config-get resolve_model_ids --raw)" = "false" && test "$(GSD_HOME="$H" gsd_run query config-get runtime --raw)" = "claude" && rm -rf "$H" && test "$(gsd_run query resolve-model gsd-planner --raw)" = "opus" && test "$(gsd_run query resolve-model gsd-executor --raw)" = "sonnet" && test "$(gsd_run query resolve-model gsd-plan-checker --raw)" = "haiku" && mise x -- ./gradlew checkGsdConfigPolicy spotlessPrettierCheck --console=plain  # exit status of the chain; at HEAD the node check fails on runtime and the probe prints omit [HEAD=1 EXPECT==0 @4be4cd6]</automated>
  </verify>
  <done>Both files carry `"runtime": "claude"` and `"resolve_model_ids": false` as their last two keys and differ from `4be4cd6` in nothing else; GSD's setter is a byte no-op on the configuration; under a hostile scratch `defaults.json` GSD resolves `false` and `claude`; agent models are unchanged; `checkGsdConfigPolicy` and `spotlessPrettierCheck` pass; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 2: Record the explicit keys in ADR-0004 and explain the gsd-defaults step in docs/tooling.md</name>
  <files>docs/adr/0004-gsd-configuration.md, docs/tooling.md</files>
  <read_first>docs/adr/0004-gsd-configuration.md, docs/tooling.md (lines 290-312, section "Environment check (doctor)"), scripts/doctor.sh (lines 483-507, check_gsd_defaults)</read_first>
  <action>
  Amend ADR-0004 in its house form (author decision of 2026-11-30; ADR step 4 "Record the reason for a non-obvious key
  in this ADR"; DOC-03). Every fact below comes from this plan's context section; do not add claims beyond it. Wrap prose
  at 120 columns; continuation lines of list items 19 to 22 indent four spaces like items 10 to 18.

  1. Front matter: set `date` to `"2026-11-30"`. Keep `status: "accepted"` and `decision-makers` unchanged.
  2. Context and Problem Statement: after the sentence that ends with "a GSD update can add keys.", add one sentence
     stating that since GSD 1.23.0 a key the file leaves unset can also come from the machine-wide
     `~/.gsd/defaults.json`.
  3. Considered Options: in the first sentence of the section, drop the word "two" (the ADR now holds more decisions),
     so the line starts with: The chosen options are the decisions under Decision Outcome. Then append four rejected
     alternatives, numbered 19 to 22:
     - 19: leaving both keys unset and relying on a clean `~/.gsd/defaults.json` on every machine, guarded only by
       doctor's `gsd-defaults` warning. The warning is local and advisory, and `checkGsdConfigPolicy` reads the project
       file alone, so an inherited value never shows up in a diff.
     - 20: `resolve_model_ids: "omit"`, the value GSD's installer writes into the shared file for runtimes without
       native model aliases. On Claude Code it also yields the tier alias, but elsewhere it yields another runtime's
       tier map or an empty string, so the agent model would depend on where GSD runs instead of on this file.
     - 21: `resolve_model_ids: true`. It maps the tier aliases to the full Claude model IDs in GSD's own catalogue, so the
       model an agent gets would follow the GSD release instead of Claude Code's mapping of the aliases.
     - 22: leaving `runtime` to GSD's inference from the per-install marker. It resolves to Claude Code today, but only
       as a property of the installation; the 1.23.0 loader leaves `runtime` out of its per-key merge, yet the
       install-time model resolver of the OpenCode and Kilo agent converters still falls back to the shared file.
  4. Decision Outcome: add a section headed `### Decision: the runtime and the model-ID mode are explicit`, placed after
     the section "Decision: the execute-phase gates run the Gradle build" and before `### Consequences`. Cover, in this
     order and in plain prose with short lists where they help:
     - The two top-level keys and values: `runtime` is `"claude"`, `resolve_model_ids` is `false`; the author decided
       this on 2026-11-30.
     - Why: since GSD 1.23.0 (`governance/gsd-version`), the configuration loader fills a fixed list of keys that
       `.planning/config.json` leaves unset from `~/.gsd/defaults.json`, one key at a time (`GLOBAL_DEFAULTS_RESOLUTION_KEYS`
       in GSD's `config-loader.cjs`, GSD change #4071). `resolve_model_ids` is on the list, and GSD's installer writes
       `"omit"` for it into that shared file whenever it installs GSD for a runtime without native model aliases (#1156);
       the installer also stamps `runtime` there with the first runtime it installed. The author's machine held `"omit"`
       and `"opencode"` from such an install; doctor's `gsd-defaults` step flagged them and they are now removed, but any
       contributor machine that installs GSD for another runtime gets them back.
     - The measurement of 2026-11-30: with a scratch GSD home (`GSD_HOME`) whose `defaults.json` held
       `"resolve_model_ids": "omit"` and `"runtime": "opencode"`, `config-get resolve_model_ids` returned `omit` and
       `config-get runtime` found no key before the change, and `false` and `claude` after it. A key the project sets is
       never outranked by the global layer.
     - What the values mean: `false` is GSD's documented default; GSD passes Claude Code the tier aliases (`opus`,
       `sonnet`, `haiku`) that `model_profile` selects per agent, and Claude Code maps them to its current models.
       `claude` is the runtime this repository installs GSD for (`--claude --local`, `docs/tooling.md`), whose runtime
       descriptor declares `dispatch.isolation: harness-worktree`, which the isolated executor dispatches of
       `.claude/CLAUDE.md` ("Agent Git Workflow") rely on. The project key comes before the per-install marker wherever
       GSD resolves the runtime.
     - No behaviour change today: with a clean `~/.gsd/defaults.json` GSD already resolved both values, and
       `resolve-model` returns `opus` for `gsd-planner`, `sonnet` for `gsd-executor` and `haiku` for `gsd-plan-checker`
       before and after.
     - The residual: the other keys of the merge list that this file leaves unset, for example `context_window`,
       `effort`, `model_overrides` and `response_language`, can still come from a machine's defaults.
       `checkGsdConfigPolicy` compares the two files only, so it cannot see an inherited value; doctor's `gsd-defaults`
       step (AIDEV-07) remains the guard and warns while the shared file sets any key.
  5. Consequences: add one bullet stating that `runtime` and `resolve_model_ids` no longer depend on the machine that runs
     GSD, while the other keys GSD merges from `~/.gsd/defaults.json` still do and only doctor's warning shows them.
  6. When to revisit: add one bullet that starts with `- Explicit runtime and model-ID keys:` and names these triggers:
     the project runs GSD on a second runtime; a GSD release changes the default of `resolve_model_ids` or the keys it
     merges from `~/.gsd/defaults.json` (check during the GSD update review in `docs/tooling.md`, section "GSD
     updates"); a key this file leaves unset turns out to be inherited from a machine's defaults, and then deciding, as
     a policy change, whether to set it too.

  Then add one bullet at the end of the "Environment check (doctor)" section of `docs/tooling.md`, after the bullet on
  `scripts/doctor.sh --ci` and before `## MCP servers`. It says: doctor's `gsd-defaults` step warns while
  `~/.gsd/defaults.json` sets any key, because since GSD 1.23.0 GSD fills several keys that `.planning/config.json`
  leaves unset from that machine-wide file, and installing GSD for another runtime writes keys such as `runtime` and
  `resolve_model_ids` into it; the project sets those two keys explicitly
  ([ADR-0004](adr/0004-gsd-configuration.md)), so they never come from the machine; review the other keys the step lists
  and delete those this project must not inherit (the fix hint doctor prints). This is the planner's discretion on the
  open docs question: `docs/tooling.md` is where contributors set up a machine, and it named the check without saying why
  it matters. Do not change `scripts/doctor.sh`.

  Run the automated verify command from the checkout root and fix every finding of Prettier, Vale, typos and
  editorconfig-checker in the two files. Commit both files in one commit, for example
  `docs(quick-261130-irc): record the explicit runtime and model-ID keys in ADR-0004 and docs/tooling.md`.
  </action>
  <verify>
    <automated>grep -q '^date: "2026-11-30"$' docs/adr/0004-gsd-configuration.md && grep -q '^### Decision: .*runtime' docs/adr/0004-gsd-configuration.md && grep -q '^The chosen options are the decisions under Decision Outcome' docs/adr/0004-gsd-configuration.md && grep -q '^19\. ' docs/adr/0004-gsd-configuration.md && grep -q '^20\. ' docs/adr/0004-gsd-configuration.md && grep -q '^21\. ' docs/adr/0004-gsd-configuration.md && grep -q '^22\. ' docs/adr/0004-gsd-configuration.md && grep -q '^- Explicit runtime and model-ID keys' docs/adr/0004-gsd-configuration.md && test "$(grep -c 'resolve_model_ids' docs/adr/0004-gsd-configuration.md)" -ge 3 && grep -q 'GSD 1.23.0' docs/adr/0004-gsd-configuration.md && grep -q 'gsd-defaults' docs/tooling.md && grep -q 'resolve_model_ids' docs/tooling.md && mise x -- ./gradlew checkAdrs checkToolingInventory spotlessPrettierCheck --console=plain && test -z "$(mise x -- vale --no-global --config .vale.ini --output=line docs/adr/0004-gsd-configuration.md docs/tooling.md)" && mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0004-gsd-configuration.md docs/tooling.md && mise x -- editorconfig-checker  # exit status of the chain; at HEAD every grep gate fails (date 2026-11-28, no new section, options end at 18, no resolve_model_ids or gsd-defaults in either file), while Vale, typos and editorconfig-checker are already clean and must stay clean [HEAD=1 EXPECT==0 @4be4cd6]</automated>
  </verify>
  <done>ADR-0004 carries date `2026-11-30`, the context sentence, rejected options 19 to 22, the new Decision section with reason, measurement, meaning, no-change evidence and residual, a Consequences bullet and a revisit trigger; `docs/tooling.md` explains the `gsd-defaults` step and the explicit keys with a link to ADR-0004; `checkAdrs`, `checkToolingInventory`, `spotlessPrettierCheck`, Vale, typos and editorconfig-checker pass; one commit holds both files.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| machine-wide `~/.gsd/defaults.json` → this project's GSD resolution | A file shared by every GSD installation on the machine, written by installs for other runtimes, fills keys the project leaves unset and so steers agent models and runtime resolution here |
| governed configuration → GSD workflows | `.planning/config.json` is read by every GSD workflow; a changed key changes how phases are planned, executed and verified |
| pull request content → governance gate | The governance gate runs from the pull request's own tree; the label and the maintainer's reading of the diff are the control (ADR-0003) |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-irc-01 | Tampering | `resolve_model_ids` and `runtime` inherited from `~/.gsd/defaults.json` | medium | mitigate | Both keys set explicitly in the configuration and the policy; Task 1 proves with a scratch `GSD_HOME` holding `omit` and `opencode` that GSD resolves `false` and `claude` |
| T-irc-02 | Tampering | `.planning/config.json` and `governance/gsd-config-policy.json` | medium | mitigate | Task 1 node check proves both files differ from `4be4cd6` only by the two planned keys and values in the planned order; `checkGsdConfigPolicy` keeps them equal; governed paths, so the merge hook asks the author (ADR-0015) and the phase pull request needs `governance-approved` (ADR-0001) |
| T-irc-03 | Tampering | Other merged keys the project leaves unset (`context_window`, `effort`, `model_overrides`, `response_language` and the rest of `GLOBAL_DEFAULTS_RESOLUTION_KEYS`) | low | accept | Outside the author decision; ADR-0004 records the residual and a revisit trigger, and doctor's `gsd-defaults` step (AIDEV-07) warns while the shared file sets any key |
| T-irc-04 | Information disclosure | Probe output, ADR text, SUMMARY | low | mitigate | The probe uses a scratch `GSD_HOME` with synthetic values and never reads the real `~/.gsd/defaults.json`; documents name keys and values of the project only, as doctor names keys only |
| T-irc-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install in scope; checks use tools pinned in `mise.toml` and the installed, pinned GSD 1.23.0 |
</threat_model>

<verification>
- Task 1 and Task 2 automated commands pass in the executor worktree, in order.
- `git diff 4be4cd6 --stat` after both commits lists exactly `.planning/config.json`, `governance/gsd-config-policy.json`,
  `docs/adr/0004-gsd-configuration.md` and `docs/tooling.md` (plus this plan and its SUMMARY).
- No file under `build-logic/`, `scripts/` or `.claude/` changes.
- After the orchestrator merges the executor branch into the main checkout (the merge hook asks the author once, listing
  `.planning/config.json` and `governance/gsd-config-policy.json`; read `git diff HEAD...<branch>` first):
  - `gsd_run query config-get runtime --raw` prints `claude` and `gsd_run query config-get resolve_model_ids --raw`
    prints `false`;
  - `scripts/doctor.sh` exits 0 and reports 0 fail (it reads no project config file, so the change cannot affect it;
    run it in the main checkout, because the agent worktree has no GSD installation);
  - the phase pull request of `gsd/phase-03-command-walking-skeleton` carries the `governance-approved` label before it
    merges.
</verification>

<success_criteria>
- `.planning/config.json` and `governance/gsd-config-policy.json` set `"runtime": "claude"` and
  `"resolve_model_ids": false`, and nothing else changes in them.
- A hostile `~/.gsd/defaults.json` (`omit`, `opencode`) no longer changes either value for this project; agent models
  are unchanged.
- ADR-0004 and `docs/tooling.md` record the decision, its reason, the measurement and the residual; `checkGsdConfigPolicy`,
  `checkAdrs`, `checkToolingInventory`, `spotlessPrettierCheck`, Vale, typos and editorconfig-checker pass.
- In the main checkout after the merge, `config-get` prints `claude` and `false`, and doctor reports 0 fail.
</success_criteria>

<output>
Create `.planning/quick/261130-irc-set-runtime-claude-and-resolve-model-ids/261130-irc-SUMMARY.md` when done
</output>
