---
phase: quick-261126-jzf
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/config.json
  - governance/gsd-config-policy.json
  - docs/adr/0004-gsd-configuration.md
autonomous: true
requirements: [AIDEV-05, AIDEV-06, DOC-03]

estimate:
  tokens: 50000
  raw_tokens: 50000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "`gsd_run query config-get workflow.build_command --raw` prints `mise x -- ./gradlew assemble --console=plain`, so the execute-phase post-merge build gate runs a Gradle assemble instead of skipping the build"
    - "`gsd_run query config-get workflow.test_command --raw` prints `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain`, and `normalize-test-command` returns it unchanged, so the post-merge test gate and the end-of-phase regression gate run the Gradle build instead of `true`"
    - "`gsd_run query config-get workflow.test_gate_timeout --raw` prints `1800`, stored as a JSON number"
    - "`workflow._auto_chain_active` is pinned at `false` in both files, so the `config-set workflow._auto_chain_active false` that `/gsd-execute-phase` runs without `--auto` leaves `.planning/config.json` byte-identical, and `checkGsdConfigPolicy` inside the gated build stays green"
    - "`checkGsdConfigPolicy` passes: governance/gsd-config-policy.json carries the same four keys, and nothing else changed in either file"
    - "The configured test command, run the way the post-merge gate runs it (config-get, normalize-test-command, run-with-timeout with the configured limit), exits 0 within 1800 s on the current tree"
    - "ADR-0004 names the three gate keys, why they exist, what the test gate covers, the regression-gate answer, the pinned auto-chain flag with its `--auto` limit, and a revisit trigger"
  artifacts:
    - path: .planning/config.json
      provides: "The pinned auto-chain flag and the three execute-phase gate keys in the workflow object"
      contains: "\"test_gate_timeout\": 1800"
    - path: governance/gsd-config-policy.json
      provides: "The same four keys in the committed policy (whole-file pin, ADR-0004)"
      contains: "\"_auto_chain_active\": false"
    - path: docs/adr/0004-gsd-configuration.md
      provides: "The recorded decision for the gate keys and the pinned auto-chain flag"
      contains: "### Decision: the execute-phase gates run the Gradle build"
  key_links:
    - from: .planning/config.json
      to: governance/gsd-config-policy.json
      via: "checkGsdConfigPolicy (ConfigPolicyCheck) compares the two parsed documents; any added, removed or changed key fails it"
    - from: .planning/config.json
      to: build-logic/src/main/kotlin/courses.governance.gradle.kts
      via: "the configured test command runs `build`, whose `check` includes checkGsdConfigPolicy; pinning `_auto_chain_active: false` makes execute-phase's reset write produce no diff, so the gate does not fail on it"
    - from: docs/adr/0004-gsd-configuration.md
      to: .planning/config.json
      via: "ADR-0004 'Recording later keys': a non-obvious key gets a section in the same pull request that changes it"
---

<objective>
Configure the GSD execute-phase gates for this Gradle build. GSD 1.22.0 (`governance/gsd-version`) detects Xcode,
Makefile, Justfile, Cargo, Go, Python and package.json projects only. For this repository it therefore skips the
post-merge build step ("No build command detected") and runs `true` as both the post-merge test command and the
end-of-phase regression test command. With the three keys set, every wave merge and every phase end runs the
real Gradle build.

The gated build includes `checkGsdConfigPolicy`. For that reason the plan also pins `workflow._auto_chain_active`
at `false`, so that execute-phase's own reset write leaves the configuration unchanged (author decision of
2026-11-26).

Purpose: without the gate, plans that each pass in their own worktree can merge into a tree that does not build
or test green, and nothing notices until CI runs on the pull request.

Output:
- Four keys in `.planning/config.json` and the same four in `governance/gsd-config-policy.json` (the whole-file
  policy pin).
- Proof, end to end, through GSD's own resolution, writer and timeout wrappers.
- A new decision section in ADR-0004.

Author decisions (2026-11-26, relayed by the coordinator):

- **A1.** Keep the exact test command `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain`.
  It covers CI's `build` and `integration-test` jobs together and needs Docker. The ADR states that coverage
  precisely and does not describe the command as a copy of one CI job.
- **A2.** Pin `"_auto_chain_active": false` in the `workflow` object of both files, directly after
  `security_block_on`: the position where `config-set` appended it when execute-phase ran today.
  - Why: `/gsd-execute-phase` without `--auto` always runs `config-set workflow._auto_chain_active false`. With
    the key already present at that value, the write produces no diff, and `checkGsdConfigPolicy` inside the
    gated build stays green.
  - Known limit: a run started with `--auto`, or a plan or discuss run with `--chain`, sets the key to `true`, and
    the policy check then fails. The author does not use those modes. Revisit if that changes.

Facts established at planning time (HEAD `eacd2a7`). Re-check them, do not take them on trust:

- **Post-merge gate.** `.claude/gsd-core/workflows/execute-phase/steps/post-merge-gate.md` reads:
  - `workflow.build_command`, run under a fixed 300 s `run-with-timeout` that no key changes; a timeout there is
    a warning;
  - `workflow.test_command`, normalised through `normalize-test-command`;
  - `workflow.test_gate_timeout`, which falls back to `600` when the key is missing.

  At HEAD, `config-get workflow.build_command` and `config-get workflow.test_gate_timeout` both fail with "Key not
  found".
- **Regression-gate answer: yes.**
  - `regression-gate-run.md` runs when `regression-gate.md` is reached through `verify-phase-goal.md`
    `regression_gate_dispatch`. That happens before the verifier, when earlier phases have VERIFICATION.md files;
    phases 01 and 02 do.
  - It reads `workflow.test_command` first and `workflow.test_gate_timeout`. Once the key is set, it runs the whole
    command. The collected prior-phase test-file list feeds only GSD's pytest fallback arm.
  - A timeout there halts the phase before verification (`REGRESSION GATE ABORTED`, exit 124).
  - `audit-fix.md` reads the same two keys.
- **Normalisation.** `normalize-test-command` returns both configured commands unchanged; it rewrites only
  watch-mode JS runners.
- **The auto-chain flag and `config-set`.** `config-set` (`cmdConfigSet` → `setConfigValue` in
  `.claude/gsd-core/bin/lib/config.cjs`) parses the file, sets the value at the key's existing position (a new key
  is appended to the end of its object) and writes `JSON.stringify(config, null, 2)` plus one trailing newline.
  - The HEAD file already has exactly that form.
  - The writer was run on temporary copies at planning time. On a copy with the four keys present it changed no
    byte. On a copy of HEAD, without the key, it appended `"_auto_chain_active": false` after
    `"security_block_on": "high"`.
  - GSD 1.22.0 writes the key only as `true` (plan-phase and discuss-phase with `--auto` or `--chain`, new-project
    auto mode) or `false` (execute-phase and plan-phase without those flags, transition), and never removes it.
- **The policy.** It has no allow-list: `ConfigPolicyCheck` compares the parsed `.planning/config.json` with
  `governance/gsd-config-policy.json` and fails on any added, removed or changed key. Adding the keys therefore
  needs the identical change in the policy file and no change to build-logic (ADR-0004, "Changing the
  configuration deliberately", step 2).
  - Both files are governed (`governance/governed-paths.txt`: `.planning/config.json` and `governance/**`), so the
    pull request needs the `governance-approved` label.
  - `.planning/` is excluded from Spotless, Prettier and editorconfig-checker. `governance/gsd-config-policy.json`
    is Prettier-formatted (printWidth 120).
- **Test coverage.** Locally, `build` runs `check`, and the `courses.test-suites` convention wires every JVM test
  suite into `check`, including `integrationTest`. CI's `build` job runs
  `build checkDependencyLicences -x integrationTest -x :build-logic:functionalTest` and leaves `integrationTest` to
  its `integration-test` job. So the gate covers the CI `build` and `integration-test` jobs, minus
  `checkDependencyLicences` and the TestKit suite.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0004-gsd-configuration.md
@governance/gsd-config-policy.json
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Set the four keys in the config and the policy, prove the no-diff reset and the build gate end to end</name>
  <files>.planning/config.json, governance/gsd-config-policy.json</files>
  <read_first>
    - .planning/config.json
    - governance/gsd-config-policy.json
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt
    - docs/adr/0004-gsd-configuration.md (section "Changing the configuration deliberately")
    - /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-phase/steps/post-merge-gate.md (read only: GSD install file, untracked, present only in the main checkout)
    - /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/lib/config.cjs (read only: `cmdConfigSet`, `setConfigValue`, `_setNestedValue`)
  </read_first>
  <action>
1. Edit `.planning/config.json` with the Edit tool. In the `workflow` object, directly after the current last
   entry `"security_block_on": "high"`, add exactly four entries in this order:
   - `"_auto_chain_active": false`, a JSON boolean (author decision A2). This is the position where `config-set`
     appends it.
   - `"build_command": "mise x -- ./gradlew assemble --console=plain"`
   - `"test_command": "mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain"`
   - `"test_gate_timeout": 1800`, a JSON number, not a string.

   Keep the file in the exact form `config-set` writes: two-space indentation, one entry per line, a comma added
   after `"high"`, no trailing comma after the last new entry, and the file ending with `}` and one newline as
   now. The verify checks this byte for byte, because the no-diff property of execute-phase's reset write
   depends on it.

   Use the Edit tool rather than `config-set` because the project's path-independent `Bash(*config-set*)` ask
   rule (AIDEV-08) would stop the isolated executor on a permission prompt. Inside a verified agent worktree the
   edit hook does not ask, and the merge hook asks the author once at merge time (ADR-0015).

   Add no other key. No formatter touches `.planning/`.
2. Make the identical four-entry change, in the same order, to `governance/gsd-config-policy.json`, after
   `"security_block_on": "high"`, with the surrounding two-space indentation. Each entry fits on one line within
   Prettier's 120 columns. This implements step 2 of ADR-0004, "Changing the configuration deliberately".

   Do not change `ConfigPolicyCheck`, `courses.governance.gradle.kts` or any other build-logic file: the policy has
   no allow-list, so the policy file is the only place a deliberate change is made. The check's failure message,
   which says transient runtime keys must be reset before committing, stays accurate: a flipped flag is reset to
   `false`.
3. Prove that execute-phase's reset write produces no diff (author decision A2).
   - Do not run the `config-set` CLI against the worktree: the `Bash(*config-set*)` ask rule makes that
     impractical in an isolated executor.
   - Instead, create a fresh `mktemp -d` directory, copy `.planning/config.json` to `.planning/config.json` inside
     it, and run GSD's own writer on that copy with `node`:
     - load the module `lib/config.cjs` next to the `gsd_run` launcher on PATH, i.e.
       `"$(dirname "$(command -v gsd_run)")/lib/config.cjs"`;
     - call its exported `cmdConfigSet` with the temporary directory, the key path `workflow._auto_chain_active`,
       the string value `false` and raw output, which is the exact code path behind
       `config-set workflow._auto_chain_active false`;
     - compare the two files with `cmp`.
   - This touches no project setting, because the copy lives outside the repository.
   - The verify also asserts statically that the worktree file equals `JSON.stringify(config, null, 2)` plus a
     newline, which is the form `config-set` writes.
   - Record in the SUMMARY that this proof replaces the in-repository `config-set` plus `git diff --quiet` check,
     and why.
4. Prove that GSD resolves the keys the way the post-merge gate does.
   - Run `gsd_run query config-get --raw` for all four keys. `gsd_run` is on PATH; inside the worktree it reads the
     worktree's own `.planning/`, because the worktree owns that directory.
   - Run `gsd_run query normalize-test-command "<the test command>" --cwd .` and confirm that it returns the
     command unchanged.
5. Run the configured build command the way post-merge gate Step A runs it, with the same fixed 300 s limit:
   - Create `build/gsd-gate/`.
   - Take `date +%s` before and after
     `gsd_run run-with-timeout 300 -- bash -c "$(gsd_run query config-get workflow.build_command --raw)"`, and
     redirect Gradle's output to `build/gsd-gate/build-gate.log`.
   - Print only the log's last 30 lines, to keep the transcript small.
   - Record the exit code and the elapsed seconds in the SUMMARY.
   - If the run exits 124 only because Gradle configured cold in a fresh worktree, run it once more and record
     both timings. In GSD a build-gate timeout is a warning, not a failure.
   - Give the Bash tool a 600000 ms timeout for this step and for the verify command.
6. Commit both files in one commit. Both are governed paths: the pull request needs the `governance-approved`
   label (ADR-0001, AIDEV-06), and the orchestrator's merge of this worktree triggers the ADR-0015 merge-hook
   prompt for them.
  </action>
  <verify>
    <automated>node -e 'const fs=require("fs"),{execFileSync:x}=require("child_process"),{isDeepStrictEqual:eq}=require("util");const want={_auto_chain_active:false,build_command:"mise x -- ./gradlew assemble --console=plain",test_command:"mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain",test_gate_timeout:1800};for(const f of [".planning/config.json","governance/gsd-config-policy.json"]){const raw=fs.readFileSync(f,"utf8"),now=JSON.parse(raw),base=JSON.parse(x("git",["show","eacd2a7:"+f],{encoding:"utf8"}));if(Object.keys(now.workflow).slice(-5).join()!=="security_block_on,"+Object.keys(want).join())throw new Error(f+": workflow key order");if(f.startsWith(".planning")&&JSON.stringify(now,null,2)+"\n"!==raw)throw new Error(f+": not in the form config-set writes");for(const[k,v]of Object.entries(want)){if(now.workflow[k]!==v)throw new Error(f+": workflow."+k);delete now.workflow[k]}if(!eq(now,base))throw new Error(f+": other keys changed")}console.log("ok")' && T="$(mktemp -d)" && mkdir "$T/.planning" && cp .planning/config.json "$T/.planning/config.json" && node -e 'require(process.argv[1]).cmdConfigSet(process.argv[2],"workflow._auto_chain_active","false",true)' "$(dirname "$(command -v gsd_run)")/lib/config.cjs" "$T" && cmp .planning/config.json "$T/.planning/config.json" && rm -rf "$T" && test "$(gsd_run query config-get workflow._auto_chain_active --raw)" = "false" && test "$(gsd_run query config-get workflow.build_command --raw)" = "mise x -- ./gradlew assemble --console=plain" && test "$(gsd_run query config-get workflow.test_command --raw)" = "mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain" && test "$(gsd_run query config-get workflow.test_gate_timeout --raw)" = "1800" && test "$(gsd_run query normalize-test-command 'mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain' --cwd .)" = 'mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain' && mise x -- ./gradlew checkGsdConfigPolicy checkPrTemplate spotlessPrettierCheck --console=plain && gsd_run run-with-timeout 300 -- bash -c "$(gsd_run query config-get workflow.build_command --raw)"  # exit status of the chain; at HEAD the node check fails on the workflow key order and config-get reports Key not found [HEAD=1 EXPECT==0 @eacd2a7]</automated>
  </verify>
  <done>Both JSON files end their `workflow` object with `security_block_on` followed by `_auto_chain_active: false`,
  `build_command`, `test_command` and `test_gate_timeout: 1800`, with the exact values. Every other key equals HEAD
  `eacd2a7`, and `.planning/config.json` is byte-identical to the form `config-set` writes. GSD's `cmdConfigSet`
  run on a temporary copy with `workflow._auto_chain_active false` changes no byte. `config-get` returns all four
  values, and `normalize-test-command` returns the test command unchanged. `checkGsdConfigPolicy`,
  `checkPrTemplate` and `spotlessPrettierCheck` pass. The configured build command exits 0 through
  `run-with-timeout 300`, and its duration is recorded in the SUMMARY. Both files are committed together.</done>
</task>

<task type="auto">
  <name>Task 2: Prove the test gate end to end and record the decision in ADR-0004</name>
  <files>docs/adr/0004-gsd-configuration.md</files>
  <precondition>A Docker-compatible engine is running (`docker info` exits 0), because the `integrationTest` suites that the configured `build` runs use Testcontainers; halt and report if it is not.</precondition>
  <read_first>
    - docs/adr/0004-gsd-configuration.md (the whole file: front matter, Considered Options, Decision Outcome sections including "Changing the configuration deliberately", Consequences, More Information)
    - /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-phase/steps/regression-gate-run.md (read only)
    - /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-phase/steps/regression-gate.md (read only)
    - .github/workflows/ci.yml (the `build`, `integration-test` and `functional-test` jobs, their `timeout-minutes`)
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts (the `check` wiring comment and block)
  </read_first>
  <action>
1. Run the test gate the way post-merge gate Step B runs it, on the tree that contains the Task 1 commit:
   - Resolve `TEST_CMD` with `gsd_run query config-get workflow.test_command --raw`.
   - Pass it through `gsd_run query normalize-test-command "$TEST_CMD" --cwd .`.
   - Resolve the limit with `gsd_run query config-get workflow.test_gate_timeout --raw`.
   - Create `build/gsd-gate/`, take `date +%s`, then run
     `gsd_run run-with-timeout "<limit>" -- bash -c "$TEST_CMD"` with all output redirected to
     `build/gsd-gate/test-gate.log`.
   - Write two lines, `exit=<status>` and `seconds=<elapsed>`, into `build/gsd-gate/test-gate-result.txt`.
   - Print only the last 40 lines of the log.

   Start it with the Bash tool's `run_in_background: true`, because the full build with integration tests can
   exceed the 10-minute foreground limit, and wait for the completion notification. You may draft step 2 while
   it runs.

   If the run exits non-zero, do not change product code, tests or the configured values to make it pass. That
   is outside this task. Name the failing Gradle task and test in the SUMMARY and report the result as a
   deviation. Report an exit of 124 the same way, and do not raise the timeout: 1800 is the author's value.
2. Edit `docs/adr/0004-gsd-configuration.md`. Hard-wrap prose at 120 columns or fewer, like the rest of the file:
   Prettier runs with `proseWrap: preserve`, so it will not re-wrap the text.

   a. Front matter: set `date` to today's date (`date +%F`), as the 2026-11-25 amendment did. Leave `status` and
      `decision-makers` unchanged.

   b. "Considered Options": append four rejected alternatives, numbered 5 to 8.
      - 5: leave the gate keys unset. GSD detects no Gradle build, so the post-merge gate skips its build step,
        and both the post-merge and the regression gate run `true`.
      - 6: include `:build-logic:functionalTest` in the test command. The TestKit suite takes about nine minutes,
        CI runs it in its own `functional-test` job (quick task 261125-bha), and the post-merge gate runs after
        every wave.
      - 7: leave the auto-chain flag out of the configuration, and decline or revert execute-phase's `config-set`
        write before every gate. That is a manual step on every run, and forgetting it fails the gate.
      - 8: exclude `checkGsdConfigPolicy` from the test command. The gate would then miss real configuration
        drift.

   c. "Changing the configuration deliberately": amend the closing paragraph about transient runtime keys so that
      it no longer contradicts decision A2. That paragraph currently says the key is never committed and that
      transient keys are never copied into the policy. Rewrite it to say:
      - `workflow._auto_chain_active` is committed at `false` on purpose (link to the new decision section);
      - a `true` value is still never committed;
      - every other transient runtime key is still reset before committing and never copied into the policy;
      - the failure message of the check names the offending key path, as the current text says.

   d. Add a section with the exact heading `### Decision: the execute-phase gates run the Gradle build`. Place it
      after the `agent_skills` decision section and before `### Consequences`. Cover these points, in short
      paragraphs:
      - The decision. Name the three gate keys and their exact values in backticks. State that
        `/gsd-execute-phase` runs a build gate and a test gate after each wave is merged, and a regression gate
        before the verifier.
      - Why. GSD 1.22.0 (`governance/gsd-version`) detects Xcode, Makefile, Justfile, Cargo, Go, Python and
        package.json projects, never Gradle. Without the keys, the post-merge gate skipped its build step and ran
        `true` as its test command, and the regression gate ran `true` too. A wave whose plans each passed in their
        own worktree could therefore merge into a tree that does not build. `mise x --` runs the tools pinned in
        `mise.toml`, as the pre-commit hook does, and `--console=plain` keeps the gate log readable.
      - What the test gate covers (decision A1). `build` runs `check`, and the `courses.test-suites` convention
        wires every JVM test suite into `check`, including `integrationTest`. The test gate therefore covers CI's
        `build` and `integration-test` jobs together, except two things:
        - `checkDependencyLicences`, which CI's `build` job names explicitly and `check` does not include;
        - `:build-logic:functionalTest`, which CI runs in its `functional-test` job.

        The gate needs a running Docker-compatible engine.
      - Timeouts:
        - The post-merge build step has a fixed 300-second limit in GSD that no key changes, and a timeout there
          is a warning.
        - `workflow.test_gate_timeout` replaces GSD's 600-second default.
        - 1800 seconds matches the 30-minute `timeout-minutes` of CI's `build` and `integration-test` jobs.
        - Quote the step 1 measurement as evidence, in minutes, with today's date.
      - The regression-gate answer. The end-of-phase regression gate consumes the same keys: it takes its command
        from `workflow.test_command` first and bounds it with `workflow.test_gate_timeout`. With the key set, it
        runs the whole command rather than only the test files of earlier phases, which GSD uses only in its pytest
        fallback. A timeout there halts the phase before verification, while in the post-merge gate it is only a
        warning. `/gsd-audit-fix` reads the same two keys.
      - The pinned auto-chain flag (decision A2):
        - The gated `check` includes `checkGsdConfigPolicy`.
        - `/gsd-execute-phase` started without `--auto` always runs `config-set` to set
          `workflow._auto_chain_active` to `false` before it reads the configuration.
        - The configuration and the policy therefore carry that key at `false`, at the position where `config-set`
          appends it.
        - The write then changes no byte, so the policy check in the gated build stays green.
        - Known limit: a run started with `--auto`, or a plan or discuss run with `--chain`, sets the key to `true`,
          and the policy check then fails until the key is reset to `false`. The author does not use those modes.

   e. "Consequences": add one bullet. Every post-merge gate (after each wave) and the regression gate run the full
      Gradle build locally, which lengthens phase execution and needs a running Docker engine.

   f. "More Information" > "When to revisit": add one bullet, "Gate commands". Revisit when any of these happens:
      - a gate times out;
      - CI's `build` or `integration-test` job changes the tasks it runs;
      - the build-logic TestKit suite becomes fast enough to join the test gate (the pending STATE.md todo on
        parallelising it);
      - a GSD update changes how the gates or `config-set` handle these keys (check this during the GSD update
        review in `docs/tooling.md`, section "GSD updates");
      - the author starts using `--auto` or `--chain`, which flips the pinned flag.

      Leave "Recording later keys" unchanged.

   Cite only facts that are true of the files read above. If a fact differs from this list when you read the
   source, write the observed fact and note the difference in the SUMMARY.
3. Commit the ADR change on its own, after Task 1's commit.
  </action>
  <verify>
    <automated>grep -qx 'exit=0' build/gsd-gate/test-gate-result.txt && test "$(grep -c '^### Decision: the execute-phase gates run the Gradle build$' docs/adr/0004-gsd-configuration.md)" -eq 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F 'mise x -- ./gradlew assemble --console=plain')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F 'mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F 'workflow.test_gate_timeout')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F '1800')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -i 'regression gate')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F 'integrationTest')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F 'checkDependencyLicences')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F -- '--auto')" -ge 1 && test "$(grep -v '^#' docs/adr/0004-gsd-configuration.md | grep -c -F '_auto_chain_active')" -ge 4 && test "$(sed -n 's/^date: "\(.*\)"$/\1/p' docs/adr/0004-gsd-configuration.md)" = "$(date +%F)" && mise x -- ./gradlew checkAdrs checkGsdConfigPolicy spotlessPrettierCheck --console=plain  # exit status of the chain; at HEAD the result file is absent, the heading and the new content counts are 0, the auto-chain key appears in 2 lines and the date is 2026-11-25 [HEAD=1 EXPECT==0 @eacd2a7]</automated>
  </verify>
  <done>`build/gsd-gate/test-gate-result.txt` records `exit=0`, and the SUMMARY records the elapsed seconds of the
  full test-gate run under the 1800 s limit. ADR-0004 contains:
  - the new decision section: the three gate keys and their values, the reason, the coverage note (integration
    suites in, `checkDependencyLicences` and the TestKit suite out), the timeouts with the measured duration, the
    regression-gate answer, and the pinned `_auto_chain_active: false` with its `--auto`/`--chain` limit;
  - an amended transient-key paragraph that no longer contradicts the pin;
  - four new rejected options, a Consequences bullet, a "Gate commands" revisit bullet and today's `date`.

  `checkAdrs`, `checkGsdConfigPolicy` and `spotlessPrettierCheck` pass.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `.planning/config.json` to the orchestrator shell | The post-merge, regression and audit-fix gates pass `workflow.build_command` and `workflow.test_command` to `bash -c` on the author's machine |
| GSD runtime writes to `.planning/config.json` | Workflows call `config-set` (for example the auto-chain flag) during a run, between the author's commits |
| Pull request to `main` | The two JSON files are governed paths, so a change needs the `governance-approved` label and the maintainer's review of the diff |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-jzf-01 | Tampering / Elevation of privilege | `workflow.build_command`, `workflow.test_command` (run by `bash -c` at every gate) | high | mitigate | The values are fixed literals with no interpolation of outside input. Task 1 verify asserts the exact strings in both files. `checkGsdConfigPolicy` fails on any later change of a value. Both files are governed (`governance-approved` label, ADR-0001, AIDEV-06), and the ADR-0015 merge hook makes the author confirm the merge |
| T-jzf-02 | Tampering / Denial of service | `workflow._auto_chain_active`, written by GSD at run time and checked by the gated `checkGsdConfigPolicy` | medium | mitigate | Pinned at `false` in both files (decision A2). Task 1 verify proves that GSD's `cmdConfigSet` writing `false` changes no byte, and that the file is in the form `config-set` writes. A flip to `true` under `--auto` or `--chain` fails the policy check visibly and is never committed. ADR-0004 records the limit and its revisit trigger. The Task 1 node check rejects any other added or changed key, compared against HEAD `eacd2a7` |
| T-jzf-03 | Denial of service | Gate duration: up to 1800 s per wave, and the regression gate halts on a timeout | low | accept | Author-chosen budget. Task 2 measures the real duration, and the ADR revisit trigger covers timeouts |
| T-jzf-04 | Information disclosure | Gradle gate output in the transcript, and the policy check report | low | accept | The commands carry no secrets. The policy check reports key paths only, never values (ConfigPolicyCheck KDoc) |
| T-jzf-SC | Tampering | npm/pip/cargo installs | low | accept | This plan installs no packages. The mise tools it runs are already pinned and locked (`mise.lock`) |
</threat_model>

<verification>
- Task 1 and Task 2 automated commands pass in the executor worktree.
- `git diff eacd2a7 -- .planning/config.json governance/gsd-config-policy.json docs/adr/0004-gsd-configuration.md`
  shows only the four added `workflow` entries per JSON file and the ADR-0004 amendment.
- No file under `build-logic/`, `scripts/` or `.github/` changed.
</verification>

<success_criteria>
- The post-merge build gate resolves `mise x -- ./gradlew assemble --console=plain`, and the post-merge test gate
  and the regression gate resolve `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` with a
  1800 s limit. Proof: `config-get`, `normalize-test-command` and the two real runs through `run-with-timeout`.
- Execute-phase's `config-set workflow._auto_chain_active false` leaves `.planning/config.json` unchanged. Proof:
  GSD's writer run on a temporary copy, plus the static check of the form `config-set` writes.
- `checkGsdConfigPolicy` passes with the policy updated in the same change set.
- ADR-0004 records the decision, the regression-gate answer and the pinned auto-chain flag with its limit.
</success_criteria>

<output>
Create `.planning/quick/261126-jzf-configure-the-gsd-post-merge-gate-comman/261126-jzf-SUMMARY.md` when done.
Include:
- the build-gate and test-gate exit codes and elapsed seconds;
- which no-diff proof was used for the auto-chain flag (the writer on a temporary copy instead of the CLI in the
  worktree) and why;
- any fact that differed from the planning list.
</output>
