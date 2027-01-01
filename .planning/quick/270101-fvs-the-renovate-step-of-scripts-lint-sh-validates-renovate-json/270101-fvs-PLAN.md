---
phase: quick-270101-fvs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lint.sh
  - scripts/test-lint.sh
  - scripts/lint/test-renovate-notes.sh
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
  - .planning/todos/pending/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md
  - .planning/todos/completed/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md
files_deleted:
  - .planning/todos/pending/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md
autonomous: true

must_haves:
  truths:
    - "A person who puts an option into renovate.json5 that only a self-hosted global config may hold, such as platform, gets a failed renovate step that names the option"
    - "The unchanged renovate.json5 passes the renovate step"
    - "The step gives the same verdict on a machine that has a global Renovate config: a config.js in the repository root, RENOVATE_* variables, ENV_PREFIX or CODESPACES change nothing"
    - "A failing validator still fails the step, and the pull request notes are still checked then"
  artifacts:
    - path: "scripts/lint.sh"
      provides: "The validator call of the renovate step, as a repository config and without a global config of the machine"
      contains: "renovate_validate"
    - path: "scripts/test-lint.sh"
      provides: "The expected call, and the case of a machine with a global config"
      contains: "renovate: a machine with a global config"
    - path: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      provides: "What the renovate step checks, under Confirmation"
      contains: "as a repository config"
  key_links:
    - from: "scripts/lint.sh"
      to: "renovate.json5"
      via: "step_renovate runs renovate_validate in a work directory, and that runs the validator with --no-global"
      pattern: "renovate-config-validator --strict --no-global renovate\\.json5"
    - from: "scripts/test-lint.sh"
      to: "scripts/lint.sh"
      via: "a fake validator prints the variables and the config file that it gets from the step"
      pattern: "global config: "
---

<objective>
The `renovate` step of `scripts/lint.sh` validates `renovate.json5` as a repository config, which it is. Today the
validator takes a file named on the command line for the global config of a self-hosted Renovate, so an option that only
such a config may hold passes.

Purpose: a mistake of this kind fails the lint instead of reaching the hosted Renovate.
Output: the changed call with its isolation, its tests, the corrected sentence of ADR-0046 and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md
@.claude/skills/verify-before-commit/SKILL.md
@scripts/lint.sh
@scripts/lint/harness.sh
</context>

<planning_decisions>

**The claims of the todo hold** for the pinned validator, now 45.51.1. A file with only `platform` exits 0 as it is
called today ("as global config") and 1 with `--no-global` ("as repo config"). The unchanged `renovate.json5` exits 0
both ways.

**The validator picks up the global config of a workstation, and that changes its verdict, so the call is isolated.** It
loads that config before it reads its arguments, with `--no-global` too. Measured in scratch directories:

| On the machine | File | Exit code without it | Exit code with it |
| --- | --- | --- | --- |
| `config.js` in the current directory, or `RENOVATE_ALLOWED_ENV`, or the same under another `ENV_PREFIX` | one `env` option | 1 | 0 |
| a broken `config.js`, or `RENOVATE_CONFIG_FILE` names no file, or `RENOVATE_CONFIG` is no JSON | the unchanged one | 0 | 1 |
| `RENOVATE_AUTOMERGE=maybe` | the unchanged one | 0 | 99 |
| `CODESPACES=true`, no input | only `platform` | 1 | 0: it asks for a repository name and validates nothing |

Neither this machine nor the Lint job has such a setup today. A local dry run of Renovate is the likely source of one.

**How it is isolated.** The function unsets the `RENOVATE_*` variables by their prefix, `ENV_PREFIX` and `CODESPACES`,
and sets `RENOVATE_CONFIG_FILE` to an empty config, so `config.js` is not read. Two shorter ways do not fit CI, where
the validator is started by a mise shim (`.github/actions/setup-mise/action.yml`):

- `env -i`, as `scripts/lint/claude-md.sh` does for node, would take `MISE_DISABLE_TOOLS` from the shim, which reads it
  (by the comment of that action; not tried in CI);
- in an empty current directory the shim does not find `mise.toml` and fails with "No version is set for shim" (tried
  here).

**What the todo missed.** Its line numbers are old, so the texts below are quoted. Confirmation of ADR-0046 names the
call, with the old flags. It now says what the step checks, and only `scripts/lint.sh` holds the flags.

**What stays.** ADR-0014, ADR-0050, `docs/tooling.md`, the codebase map and the `verify-before-commit` skill say that
the step or the tool validates the configuration, which stays true. ADR-0027 is deprecated and names its own check of
December. The header of `scripts/lint.sh` still describes the step. `renovate.json5` and `scripts/lint/harness.sh` do
not change; the sibling 270101-fvr edits the header of the harness, in either order. The work plan has no row for this
todo.

**Owners and the questions of ADR-0029.** `scripts/lint.sh` owns the call and the reason for its isolation, ADR-0046
names the check, and `scripts/test-lint.sh` tests the steps that stand in the launcher. The one new function:

- `renovate_validate`: `eol_renormalise` is its pattern, a command of a step that needs a work directory and an
  environment of its own. `claude_md_node` also isolates a tool, but in another script and in the way that fails here.
  The function stands in the launcher, because it calls a tool: ADR-0036 gives a script under `scripts/lint/` to the
  checks of the repository's own only.

The case of the machine with a global config stands in `scripts/test-lint.sh`, next to those of `compose` and `eol`,
because its code is in the launcher. `test-renovate-notes.sh` tests the note check.

**Governed files:** `scripts/lint.sh` and `scripts/lint/test-renovate-notes.sh`. Edit them with the Edit tool only. When
the author declines a prompt, stop and report. The pull request needs the `governance-approved` label. The other files
are not governed. **Not needed:** Qodana, because no Kotlin or Gradle file changes.

**Tried while planning**, in a scratch clone at 64e53b54 with the texts below. `scripts/test-lint.sh`: 181 passed, and
`test-renovate-notes.sh`: 34 passed, with bash 3.2 and 5.3. The new case fails with the old call and when any one of the
four parts of the isolation is missing. The real validator gave the exit codes of the verify commands. shellcheck and
shfmt, and the lint steps `typos`, `vale`, `editorconfig`, `eol`, `link-cycles`, `link-anchors`, `reuse` and
`latin-script` passed. Not run: Gradle and the whole lint, because the machine was under load. One run had failed in
another step with "fork: Resource temporarily unavailable". If that line appears, run the command again.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the threat
model below.
</planning_decisions>

<texts>

Each pair of blocks is the exact old and new text. Every old text occurs once in its file, except where the action says
otherwise.

### scripts/lint.sh

Old:

````bash lint-old
# Both checks run on every call, and each exit status is kept, because run_step calls the step with errexit off and a
# later success must not hide an earlier failure.
step_renovate() {
  local validator_status=0 notes_status=0
  renovate-config-validator --strict renovate.json5 || validator_status=$?
````

New:

````bash lint-new
# renovate_validate <work directory>: validates renovate.json5 as a repository config, so an option of a global config
# is an error. The validator also loads the global config of the machine, which can turn its verdict either way:
# config.js in the current directory or the file in RENOVATE_CONFIG_FILE, and the RENOVATE_* variables or those with the
# prefix in ENV_PREFIX. With CODESPACES=true it asks for a repository name and can end without a verdict. So it gets an
# empty config file and none of these variables. The others stay, because the mise shim that starts it in CI reads them.
# The subshell of with_work_dir keeps the change from the later steps.
renovate_validate() {
  printf '{}\n' >"$1/global.json" || return 1
  unset ENV_PREFIX CODESPACES "${!RENOVATE_@}"
  RENOVATE_CONFIG_FILE=$1/global.json renovate-config-validator --strict --no-global renovate.json5
}

# Both checks run on every call, and each exit status is kept, because run_step calls the step with errexit off and a
# later success must not hide an earlier failure.
step_renovate() {
  local validator_status=0 notes_status=0
  with_work_dir renovate renovate_validate || validator_status=$?
````

### scripts/test-lint.sh, the new case

Insert it directly before the comment block of the section "GitHub Actions: log groups, annotations and the step
summary", that is before the line of dashes above that title.

````bash case-new
# ---------------------------------------------------------------------------------------------------------------------
# Renovate: the validator never sees a global Renovate config of the machine

D=$TMP/renovate
make_env "$D"
# This fake prints what the real validator would read a global config from.
cat >"$D/bin/renovate-config-validator" <<'FAKE'
#!/usr/bin/env bash
env | sed -n -E 's/^(RENOVATE_[A-Z_]*|ENV_PREFIX|CODESPACES)=.*/variable \1/p'
printf 'global config: %s\n' "$(cat "$RENOVATE_CONFIG_FILE")"
FAKE
EXTRA_ENV='RENOVATE_CONFIG_FILE=config.js RENOVATE_ALLOWED_ENV=[] ENV_PREFIX=MY_ CODESPACES=true' run_lint "$D" renovate
assert_code "renovate: a machine with a global config" 0
assert_eq "renovate: the validator gets no Renovate variable of the machine" "$(grep '^variable ' <<<"$OUT")" \
  "variable RENOVATE_CONFIG_FILE"
assert_out "renovate: the global config of the validator is empty" '^global config: \{\}$'

````

### scripts/lint/test-renovate-notes.sh, the first case

Old:

````bash notes-old
assert_calls "$D" "renovate: the validator runs" '^renovate-config-validator --strict renovate\.json5 \[token=\]$'
````

New, on two lines because one would be too long:

````bash notes-new
assert_calls "$D" "renovate: the validator runs" \
  '^renovate-config-validator --strict --no-global renovate\.json5 \[token=\]$'
````

### docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md

Old:

````markdown adr-old
- The `renovate` step of `scripts/lint.sh` runs `renovate-config-validator --strict` over `renovate.json5`, in the Lint
  job and locally.
````

New:

````markdown adr-new
- The `renovate` step of `scripts/lint.sh` validates `renovate.json5` as a repository config, in the Lint job and
  locally, so an option that only the global config of a self-hosted Renovate may hold fails it.
````

Append as the last lines of the file:

````markdown adr-note
- Update of 2027-01-01 (quick task 270101-fvs): no decision changed. Until then the `renovate` step of Confirmation
  validated `renovate.json5` as a global config, so it let an option such as `platform` pass.
````

### The outcome of the todo

````markdown outcome

## Outcome

Closed in quick task 270101-fvs on 2027-01-01.

- The `renovate` step passes `--no-global`. With `platform: "github"` planted in a copy of `renovate.json5` it fails and
  names the option, and the unchanged file passes.
- The validator does load the global config of a workstation, and that changed its verdict. A `config.js` in the current
  directory or `RENOVATE_ALLOWED_ENV` let an `env` option pass that fails without them. A broken `config.js`, a
  `RENOVATE_CONFIG_FILE` that does not exist or a bad value of a `RENOVATE_*` variable failed the unchanged file. With
  `CODESPACES=true` and no input it exited 0 without having validated anything. So the step gives the validator an empty
  config file and none of these variables, and a case of `scripts/test-lint.sh` proves it.
- Confirmation of ADR-0046 says that the file is validated as a repository config. This todo did not name that place.
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Validate renovate.json5 as a repository config, without a global config of the machine</name>
  <files>scripts/lint.sh, scripts/test-lint.sh, scripts/lint/test-renovate-notes.sh, docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md, .planning/todos/pending/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md, .planning/todos/completed/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md</files>
  <read_first>
    - scripts/lint.sh, from `with_work_dir` and from `eol_renormalise` to `step_cooldown`
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md, its front matter, Confirmation and the last lines
  </read_first>
  <precondition>The texts marked old stand in the files as quoted. When one does not, stop and report instead of adapting it.</precondition>
  <behavior>
    - The step calls the validator with `--strict --no-global renovate.json5`, in the full run and alone
    - With RENOVATE_CONFIG_FILE, another RENOVATE_ variable, ENV_PREFIX and CODESPACES set, the validator gets none of them but a RENOVATE_CONFIG_FILE that holds an empty config
  </behavior>
  <action>
1. Tests first. In `scripts/test-lint.sh` insert the flag `--no-global` after `--strict` in the expected call of the
   assertion "all pass: renovate-config-validator", and insert the block `case-new`. In
   `scripts/lint/test-renovate-notes.sh` replace `notes-old` by `notes-new`, and insert the same flag in the expected call
   of the assertions "renovate: the validator runs before good notes" and "renovate: the validator ran although the notes
   fail". Run both tests through `mise x -- bash` and see exactly these four assertions on the call and the two on the
   global config of the machine fail.
2. In `scripts/lint.sh` replace `lint-old` by `lint-new`. Run both tests again: they pass.
3. In ADR-0046 replace `adr-old` by `adr-new`, append `adr-note`, and set `date` in the front matter to the day of the
   note. If the work is done on another day than 2027-01-01, use that day in both places and in the outcome.
4. Close the todo in the root of the checkout with the GSD verb, which moves the file and writes the two front matter
   lines: `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete
   2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md`. Then append the block `outcome` to the moved
   file.
5. Stage the six paths, the old place of the todo included, and commit them together as `ci: validate renovate.json5 as a
   repository config`. Then run the verify commands on the commit, because `typos`, `vale` and `eol` need the move to be
   committed. Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>work=$(mktemp -d); awk '{ print } /^\{$/ && !p { print "  platform: \"github\","; p = 1 }' renovate.json5 >"$work/renovate.json5"; out=$(LINT_ROOT="$work" mise x -- scripts/lint.sh renovate 2>&1); rc=$?; rm -rf "$work"; tail -n 3 <<<"$out"; test "$rc" -eq 1 && grep -q 'platform.*option is a global option' <<<"$out"</automated>
    <fails_when>non-zero exit, as at 64e53b54, where the step ends with "lint: all selected steps passed" on the planted option</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 1 with the old lint.sh, exit 0 with the new one.
    <automated>RENOVATE_CONFIG_FILE=missing.json RENOVATE_AUTOMERGE=maybe ENV_PREFIX=MY_ CODESPACES=true mise x -- scripts/lint.sh renovate</automated>
    <fails_when>non-zero exit, as at 64e53b54, with "Custom config file specified in RENOVATE_CONFIG_FILE must exist"; or no line "Config validated successfully against 1 file(s)"</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 1 with the old lint.sh, exit 0 with the new one, on the unchanged renovate.json5.
    <automated>out=$(mise x -- bash scripts/test-lint.sh 2>&1); rc=$?; grep -E '^FAIL|^[0-9]+ passed' <<<"$out"; test "$rc" -eq 0 && grep -q '^ok   - renovate: the global config of the validator is empty' <<<"$out"</automated>
    <fails_when>non-zero exit, as at 64e53b54, where the new case is missing; a "FAIL" line names an assertion that does not hold</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 1 at 64e53b54, exit 0 with the change, "181 passed, 0 failed".
    <automated>mise x -- bash scripts/lint/test-renovate-notes.sh</automated>
    <fails_when>non-zero exit, with a "FAIL" line or without "34 passed, 0 failed"; it fails when only the script or only this test has the new call</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 0 with the change, "34 passed, 0 failed".
    <automated>grep -q '^- The .* validates `renovate.json5` as a repository config' docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md && grep -q '^- Update of .*quick task 270101-fvs' docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md # [HEAD=absent EXPECT==present @64e53b54]</automated>
    <fails_when>non-zero exit, as at 64e53b54: the sentence of Confirmation or the update note is missing</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 1 at 64e53b54, exit 0 with the change.
    <automated>test ! -e .planning/todos/pending/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md && grep -q '^## Outcome$' .planning/todos/completed/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md</automated>
    <fails_when>non-zero exit, as at 64e53b54: the todo is still pending or has no outcome</fails_when>
    [VALIDATED: bash -n exit 0] Observed: exit 1 at 64e53b54, exit 0 with the change.
    <automated>mise x -- ./gradlew checkAdrs architectureTest spotlessCheck --console=plain --no-watch-fs</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the command was not run while planning, because the machine was under load.
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the whole run was not made while planning, because the machine was under load.
  </verify>
  <done>One commit holds the isolated call, its tests, the two changes of ADR-0046 with the new date, and the closed todo. Every verify command passed on it, and no other file changed.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| machine of a developer -> lint verdict | Variables and a `config.js` that are not in the repository can reach a check of the repository |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-fvs-01 | Tampering | `renovate_validate`: a global config of the machine makes a wrong `renovate.json5` pass locally | low | mitigate | An empty config file and no such variable, proven by the new case. The Lint job is the gate and has no such config |
| T-fvs-02 | Elevation of Privilege | `config.js` in the repository root, which the validator runs as code | low | mitigate | `RENOVATE_CONFIG_FILE` names the empty file, so the validator does not load `config.js` |
| T-fvs-03 | Information Disclosure | a token in a `RENOVATE_*` variable | low | mitigate | The validator no longer gets these variables. `scripts/lint.sh` drops GH_TOKEN and GITHUB_TOKEN as before |
| T-fvs-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no version |
</threat_model>

<verification>
- Every command of the verify block passes on exactly the content that is committed.
- The diff of the commit touches the six declared paths only, and `renovate.json5` is not among them.
</verification>

<success_criteria>
- A planted global-only option fails the `renovate` step, and the committed configuration passes it, whatever Renovate
  setup the machine has.
- The tests, ADR-0046 and the closed todo agree with the new call.
</success_criteria>

<output>
Create `.planning/quick/270101-fvs-the-renovate-step-of-scripts-lint-sh-validates-renovate-json/270101-fvs-SUMMARY.md` when
done, with the line on the new function from this plan and the Verification list of the `verify-before-commit` skill.
</output>
