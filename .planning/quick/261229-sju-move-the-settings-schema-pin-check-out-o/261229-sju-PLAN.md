---
phase: quick-261229-sju
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lint/settings-schema.sh
  - scripts/lint/test-settings-schema.sh
  - scripts/lint/harness.sh
  - scripts/lint.sh
  - scripts/test-lint.sh
  - scripts/qodana.sh
  - scripts/test-qodana.sh
  - config/json-schemas/claude-code-settings.properties
  - docs/adr/0051-vendored-claude-code-settings-schema.md
  - docs/tooling.md
  - .claude/skills/update-dependencies/SKILL.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-move-the-settings-schema-pin-check-out-of-scripts-qodana-sh.md
  - .planning/todos/completed/2026-12-20-drop-the-skill-pointer-from-the-claude-code-settings-schema.md
files_deleted:
  - .planning/todos/pending/2026-12-20-move-the-settings-schema-pin-check-out-of-scripts-qodana-sh.md
  - .planning/todos/pending/2026-12-20-drop-the-skill-pointer-from-the-claude-code-settings-schema.md
autonomous: true
requirements: [CICD-08]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "mise x -- scripts/lint.sh settings-schema passes on the tree, and the Lint job runs the same step without a change of the workflow"
    - "The step fails with one finding on a changed copy and on each other damage that the launcher refused: a file that is missing or a symbolic link, a source that is not the SchemaStore URL at a full commit, a missing, repeated or malformed key of the pin, and settings that name another schema, none or two"
    - "scripts/qodana.sh still refuses each of these before Docker starts, because it runs the same check on the directory it analyses"
    - "Below its settings and two helpers, scripts/qodana.sh consists of functions with one job each, which main calls in the old order, and every other refusal keeps its message and its exit code"
    - "scripts/qodana.sh reports zero problems on the final commit"
    - "The pin file names no skill, and ADR-0051, the tooling page and the update-dependencies skill say that the settings-schema step checks the copy"
    - "Both todos lie in .planning/todos/completed with their outcome"
  artifacts:
    - path: "scripts/lint/settings-schema.sh"
      provides: "The one check of the vendored settings schema, its pin and the $schema of the settings"
      contains: "SOURCE_PATTERN"
    - path: "scripts/lint/test-settings-schema.sh"
      provides: "One case for each damage, and the intact fixture"
      contains: "one byte added to the copy"
    - path: "scripts/qodana.sh"
      provides: "The Qodana launcher, divided into functions"
      contains: "check_settings_schema"
    - path: "scripts/test-qodana.sh"
      provides: "The refusals of the launcher, which no normal run meets, and the image stage"
      contains: "refused_line"
  key_links:
    - from: "scripts/lint.sh"
      to: "scripts/lint/settings-schema.sh"
      via: "step_settings_schema runs it through run_check"
      pattern: "run_check settings-schema"
    - from: "scripts/qodana.sh"
      to: "scripts/lint/settings-schema.sh"
      via: "check_settings_schema runs it in the analysed directory"
      pattern: "scripts/lint/settings-schema\\.sh"
    - from: "scripts/lint/settings-schema.sh"
      to: "config/json-schemas/claude-code-settings.properties"
      via: "it reads source and sha256 of the pin"
      pattern: "claude-code-settings\\.properties"
---

<objective>
The vendored Claude Code settings schema has a check of its own, a step of `scripts/lint.sh`. `scripts/qodana.sh` runs
that check instead of holding it, and the rest of the launcher is divided into named functions.

Purpose: today only the Qodana launcher compares the copy with its pin, so the pin is verified only where Qodana runs,
by a script whose name says something else (ADR-0029, rule 1).
Output: the check and its test, the divided launcher with a test of its refusals, the corrected texts and two closed
todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-move-the-settings-schema-pin-check-out-of-scripts-qodana-sh.md
@.planning/todos/pending/2026-12-20-drop-the-skill-pointer-from-the-claude-code-settings-schema.md
@.claude/skills/verify-before-commit/SKILL.md
@docs/adr/0051-vendored-claude-code-settings-schema.md
@scripts/qodana.sh
</context>

<evidence>
Measured on 2026-12-29 on a scratch clone of `792417a0` that holds every text of this plan, under macOS bash 3.2 and
Homebrew bash 5.3.

| Check                                                                       | Result                              |
| --------------------------------------------------------------------------- | ----------------------------------- |
| The new check on the tree, and with one byte added to the copy              | exit 0, and exit 1 with one finding |
| `scripts/lint/test-settings-schema.sh`, both bashes                         | 57 passed, 0 failed                 |
| `scripts/test-lint.sh` and `scripts/lint/test-claude-tracking.sh`, both     | 0 failed                            |
| The new `scripts/test-qodana.sh` on the launcher of `792417a0`              | 130 passed, 0 failed                |
| The same test on the divided launcher, both bashes                          | 130 passed, 0 failed                |
| The divided launcher on a tree with the planted byte                        | exit 1 before Docker                |
| The step `shell-tests-and-isolation`, bash 3.2 first on `PATH`              | 32 files, 2721 passed, 0 failed     |
| The other 18 lint steps                                                     | passed                              |
| `spotlessCheck`, `checkAdrs`, `checkToolingInventory`, architecture suites  | passed                              |

The two rows about `scripts/test-qodana.sh` come from a second trial, on a clone of `0c432e20` to which the texts of
task 1 and task 2 were applied from this plan. The other rows are from the first trial. There the whole step
`shell-tests-and-isolation` ran before the last edits of the check and of the launcher and its test; the tests that
these edits touch ran again after them. Qodana was not run: task 3 does that.

The old `scripts/test-qodana.sh` covered only the refusals of the schema, the linter and the image pull, and not, for
example, a plugin zip with another checksum. No normal run meets one, so a division could lose it unseen. The new test
was tried on the divided launcher with the `exit` of one refusal removed at a time, 20 times. It failed 17 times. In the
other three the launcher still ends with exit 1: without `qodana.yaml` and after a download with another checksum the
next command fails, and a missing SHA-256 command is refused by the schema check before `check_plugin_tools` looks for
it. So that one message of `check_plugin_tools` has no case.

No other vendored copy has an automated check of its checksum. The DCB skill, the Kotlin backend skills and the Google
style have commands that a person runs, in their README or pin file.
</evidence>

<planning_decisions>
**The check is a step of `scripts/lint.sh`, not a build-logic task.** The required Lint job runs every step, so CI needs
no workflow change, and a developer runs it without Qodana. The checks of vendored and installed files that exist
(`claude-tracking`, `reuse`) are steps too. The strongest argument for build-logic is that `checkQodanaConfiguration`
already pins the other inputs of the gate there. It does not hold, because the launcher needs the same check on an
exported directory before Docker starts, and it would have to start Gradle for it.

**The launcher still refuses before Docker, by running the check.** ADR-0051 promises that refusal, and a local Qodana
run, such as the gate of a phase, does not follow a lint run. The strongest counter-argument is that `ci-success`
already requires the Lint job, so the call repeats work in CI. It costs less than a second. Dropping the refusal would
change the promise of ADR-0051, which only the author decides, so this plan does not do it.

**ADR-0051 gets a dated note and no new decision.** What is refused, and when, stays. Only the place of the check moves.

**The check takes no argument and reads the current directory.** So the launcher can run it on an exported project, and
`lint.sh` runs it as it runs every check. It comes from the checkout of the launcher, never from the analysed directory.

**The check compares whole lines, not extracted values.** The old block counted the lines of each key. One comparison
replaces count and pattern, but only when it sees every line: the shell drops an empty last line, so a comparison of the
values accepted a pin with a second, empty `source=`. The test therefore repeats each key with an empty value.

**The launcher is divided by moving its blocks, in the old order.** Nothing is rewritten on the way. Two things change
because of the split. A schema refusal now prints the finding of the check, which starts with `settings-schema:`, and
then one line of the launcher; it still goes to stderr with exit code 1. A malformed, missing or repeated SHA-256 gives
the same finding as a wrong one. And `check_plugin_tools` looks for a SHA-256 command, because the launcher relied on
the schema block for that. The strongest argument against a division is that it risks a lost refusal, which no normal
run would show. Therefore the test of the refusals comes first and passes on the undivided launcher.

**The pin file does not name the check.** ADR-0029, rule 3, wants no pointer from a thing to its user. The file already
cites ADR-0051, which says who checks it.

**Owners (ADR-0029).** ADR-0051 owns what is refused, `scripts/lint/settings-schema.sh` implements it, the pin owns the
commit and the checksum, and the update-dependencies skill owns the update procedure.

**Governed paths.** `scripts/lint.sh`, `scripts/lint/**`, `scripts/qodana.sh` and `config/json-schemas/**` are governed,
so the pull request needs the label `governance-approved`. `governance/governed-paths.txt` does not change, because
`scripts/lint/**` covers the new files. No governed file is deleted or renamed.

**The other lane.** Quick task 261229-qay also edits `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, in the
unit E10. This plan edits the heading of unit F2 only. No other file is shared.
</planning_decisions>

<detector_outcomes>
- ai-integration (external API coverage): does not apply. No external API is integrated.
- assumption-delta: skipped, a quick task has no phase section in the roadmap.
- schema-gate: does not apply. The JSON schema of the settings is no database schema, and its bytes do not change.
- security: fires; `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<safety>
- Edit the governed files with the file tools only (Edit, Write), never with a shell write. When a prompt is declined,
  stop and report. `chmod +x` on the two new scripts is the only shell command on a governed path.
- No `git stash`, no push, no `shellcheck disable`. STATE.md and the commit of the SUMMARY belong to the orchestrator.
- To plant a change of the copy, use a temporary copy of the tree, never the worktree.
- Qodana needs a work directory of its own under `$HOME`, because other lanes may run it at the same time. Delete the
  directory after the last run.
- `PATH` can hold an entry with a blank, so quote it in every command: `PATH="/opt/homebrew/bin:$PATH"`.
</safety>

<texts>
Use these texts word for word. They passed the checks of the trial. A line number of an old file is its line at
`792417a0` (`git show 792417a0:<file>`). At `0c432e20`, the base of this branch, these files are the same.

**C1. `scripts/lint/settings-schema.sh`** (new, executable):

```bash
#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The settings-schema step: the schema that validates .claude/settings.json is the reviewed copy with its pin. ADR-0051
# decides what the check refuses. It stops at the first finding, downloads nothing, runs nothing from the files it reads
# and prints none of their text.
#
# Usage: settings-schema.sh, in the root of the tree to check. It needs no temporary file, so it ignores the work
# directory that lint.sh passes to every check.
# Exit codes: 0 no finding, 1 a finding or the check cannot run.
set -euo pipefail

readonly SETTINGS=.claude/settings.json
readonly COPY=config/json-schemas/claude-code-settings.json
readonly PIN=config/json-schemas/claude-code-settings.properties
readonly SOURCE_PATTERN='^source=https://raw\.githubusercontent\.com/SchemaStore/schemastore/[0-9a-f]{40}/src/schemas/json/claude-code-settings\.json$'

# shellcheck source=/dev/null
source "$(dirname "${BASH_SOURCE[0]}")/../lib/sha256.sh"

# refuse <text>...: prints the finding and ends the check.
refuse() {
  echo "settings-schema: $*"
  exit 1
}

for file in "$PIN" "$COPY" "$SETTINGS"; do
  if [[ -L $file || ! -f $file ]]; then refuse "$file must be a regular file"; fi
done

# The comparisons take every line of a key and not only its value, so a missing key and a repeated one fail them too,
# even when the second line has no value.
pinned_source=$(sed -n '/^source=/p' "$PIN")
if ! [[ $pinned_source =~ $SOURCE_PATTERN ]]; then
  refuse "$PIN must have one source= line, the raw.githubusercontent.com URL of claude-code-settings.json" \
    "in SchemaStore at a full 40-character commit"
fi

if ! find_sha256_command; then refuse "neither sha256sum nor shasum is on PATH"; fi
actual_sha256=$(sha256_of "$COPY")
pinned_sha256=$(sed -n '/^sha256=/p' "$PIN")
if [[ $pinned_sha256 != "sha256=$actual_sha256" ]]; then
  refuse "$COPY has SHA-256 $actual_sha256, but $PIN does not have this value in its one sha256= line"
fi

# Every line that holds the key is taken, and a well-formed one is reduced to schema=<value>.
reference=$(sed -nE -e '/"[$]schema"/!d' \
  -e 's/^[[:space:]]*"[$]schema":[[:space:]]*"([^"]*)",?[[:space:]]*$/schema=\1/' -e p "$SETTINGS")
if [[ $reference != "schema=../$COPY" ]]; then
  refuse "$SETTINGS must contain exactly one \"\$schema\" line, and it must name ../$COPY"
fi
```

**C2. `scripts/lint/test-settings-schema.sh`** (new, executable):

```bash
#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the settings-schema step. Every case damages one thing in the fixture repository, whose settings, schema and
# pin the harness writes, and expects the finding that names it.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

SETTINGS=.claude/settings.json
COPY=config/json-schemas/claude-code-settings.json
PIN=config/json-schemas/claude-code-settings.properties
REGULAR='must be a regular file$'
ONE_SOURCE='claude-code-settings\.properties must have one source= line, '
ONE_SHA256='claude-code-settings\.json has SHA-256 [0-9a-f]{64}, but .*claude-code-settings\.properties does not have '
ONE_REFERENCE='\.claude/settings\.json must contain exactly one "[$]schema" line, and it must name \.\./config/'

# edit <file> <sed expression>: edits a file of the fixture in place, as the sed of macOS and of Linux both can.
edit() {
  sed -i.bak -E "$2" "$D/repo/$1"
  rm "$D/repo/$1.bak"
}

# replace_by_link <file>: puts a symbolic link to the same content in the place of a file of the fixture.
replace_by_link() {
  mv "$D/repo/$1" "$D/target"
  ln -s "$D/target" "$D/repo/$1"
}

# refused <damage> <regex>: the step fails on the damaged fixture with this one finding. It leaves the fixture whole.
refused() {
  run_lint "$D" settings-schema
  assert_code "settings-schema: $1" 1
  assert_out "settings-schema: $1" "^settings-schema: .*$2"
  assert_eq "settings-schema: $1: one finding" "$(grep -c '^settings-schema: ' <<<"$OUT")" 1
  git -C "$D/repo" checkout -q -- .claude config
}

D=$TMP/settings-schema
make_env "$D"
run_lint "$D" settings-schema
assert_code "settings-schema: the whole fixture" 0

printf ' ' >>"$D/repo/$COPY"
refused "one byte added to the copy" "$ONE_SHA256"

for file in "$PIN" "$COPY" "$SETTINGS"; do
  rm "$D/repo/$file"
  refused "$file is missing" "$file $REGULAR"
  replace_by_link "$file"
  refused "$file is a symbolic link" "$file $REGULAR"
done

edit "$PIN" 's|/[0-9a-f]{40}/|/master/|'
refused "the source names a branch" "$ONE_SOURCE"
edit "$PIN" 's|raw\.githubusercontent\.com|example.com|'
refused "the source names another host" "$ONE_SOURCE"
edit "$PIN" '/^source=/d'
refused "the source is missing" "$ONE_SOURCE"
echo 'source=' >>"$D/repo/$PIN"
refused "the source is repeated, with an empty value" "$ONE_SOURCE"

edit "$PIN" 's/^sha256=.*/sha256=NOT-A-CHECKSUM/'
refused "the SHA-256 is malformed" "$ONE_SHA256"
assert_no_out "settings-schema: a finding prints no text of the pin" 'NOT-A-CHECKSUM'
edit "$PIN" '/^sha256=/d'
refused "the SHA-256 is missing" "$ONE_SHA256"
echo 'sha256=' >>"$D/repo/$PIN"
refused "the SHA-256 is repeated, with an empty value" "$ONE_SHA256"

edit "$SETTINGS" 's|"\.\./.*"|"https://json.schemastore.org/claude-code-settings.json"|'
refused "the settings name a remote schema" "$ONE_REFERENCE"
edit "$SETTINGS" '/schema/d'
refused "the settings name no schema" "$ONE_REFERENCE"
echo "\"\$schema\": \"\"" >>"$D/repo/$SETTINGS"
refused "the settings name a second schema, with an empty value" "$ONE_REFERENCE"

cp -R "$SYSBIN" "$TMP/tools"
rm -f "$TMP/tools/sha256sum"
EXTRA_ENV="PATH=$TMP/tools" run_lint "$D" settings-schema
assert_code "settings-schema: only shasum" 0
rm "$TMP/tools/shasum"
EXTRA_ENV="PATH=$TMP/tools" refused "no hasher" 'neither sha256sum nor shasum is on PATH$'

finish
```

**C3. The edits of `scripts/lint/harness.sh`, `scripts/lint.sh` and `scripts/test-lint.sh`:**

```diff
# scripts/lint.sh
@@
 readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping
-  claude-md claude-md-citations link-cycles link-anchors eol renovate compose shell-tests-and-isolation)
+  claude-md claude-md-citations settings-schema link-cycles link-anchors eol renovate compose shell-tests-and-isolation)
 # The mise tool ids of the tools the Lint job installs, read by its step "Read the lint tools" through `--print-tools`.
@@
 
+step_settings_schema() {
+  run_check settings-schema
+}
+
 step_link_cycles() {
# scripts/lint/harness.sh
@@
 for tool in bash env git xargs mktemp cp rm cat sed awk grep sort tr head tail wc dirname basename touch find printf \
-  cksum mkdir ls rg jq diff; do
+  cksum mkdir ls rg jq diff cut sha256sum shasum; do
   if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
@@
 
+# write_settings_schema <repo>: the inputs of the settings-schema step, which are settings that name the schema, an empty
+# JSON object as the schema, and its pin.
+write_settings_schema() {
+  mkdir -p "$1/config/json-schemas"
+  cat >"$1/.claude/settings.json" <<'JSON'
+{
+  "$schema": "../config/json-schemas/claude-code-settings.json"
+}
+JSON
+  printf '{}\n' >"$1/config/json-schemas/claude-code-settings.json"
+  cat >"$1/config/json-schemas/claude-code-settings.properties" <<'PIN'
+# The pin of the fixture.
+source=https://raw.githubusercontent.com/SchemaStore/schemastore/0123456789abcdef0123456789abcdef01234567/src/schemas/json/claude-code-settings.json
+sha256=ca3d163bab055381827226140568f3bef7eaac187cebd76878e0b63e9e442356
+PIN
+}
+
 # make_repo <repo>: a clean repository with LF line endings, a .gitattributes file, Markdown files, shell scripts
-# (two of them tests), the GSD pin and a .claude/CLAUDE.md with generated sections, one untracked test script that must
-# never run, and the untracked GSD installation that the claude-md step runs (an empty file, the fake `node` answers).
+# (two of them tests), the GSD pin, a .claude/CLAUDE.md with generated sections and a .claude/settings.json with its
+# pinned schema, one untracked test script that must never run, and the untracked GSD installation that the claude-md
+# step runs (an empty file, the fake `node` answers).
 make_repo() {
@@
   write_claude_md "$repo/.claude/CLAUDE.md"
+  write_settings_schema "$repo"
   cat >"$repo/scripts/test-ok.sh" <<'TEST'
@@
 !/.claude/CLAUDE.md
+!/.claude/settings.json
 !/.claude/skills/
# scripts/test-lint.sh
@@
 STEPS='actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping'
-STEPS+=' claude-md claude-md-citations link-cycles link-anchors eol renovate compose shell-tests-and-isolation'
+STEPS+=' claude-md claude-md-citations settings-schema link-cycles link-anchors eol renovate compose'
+STEPS+=' shell-tests-and-isolation'
 
@@
 assert_calls "$D" "all pass: typos" \
-  '^typos --isolated --config _typos\.toml --force-exclude \.claude/CLAUDE\.md \.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
+  '^typos --isolated --config _typos\.toml --force-exclude \.claude/CLAUDE\.md .*\.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
 assert_calls "$D" "all pass: vale" \
@@
   "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
-assert_out "all pass: summary" '18 steps, 18 passed, 0 failed, 0 skipped, 0 partial'
+assert_out "all pass: summary" '19 steps, 19 passed, 0 failed, 0 skipped, 0 partial'
 assert_out "all pass: latin-script" '^ok +latin-script'
@@
 assert_out "--skip zizmor: the summary names the excluded step" '^  excluded by --skip: zizmor$'
-assert_out "--skip zizmor: the summary counts seventeen steps" '17 steps, 17 passed, 0 failed, 0 skipped, 0 partial'
+assert_out "--skip zizmor: the summary counts eighteen steps" '18 steps, 18 passed, 0 failed, 0 skipped, 0 partial'
 run_lint "$D" --ci --skip zizmor --skip typos
@@
   --skip latin-script --skip claude-tracking --skip skill-mapping --skip claude-md --skip claude-md-citations \
-  --skip link-cycles --skip link-anchors --skip eol --skip renovate --skip compose --skip shell-tests-and-isolation
+  --skip settings-schema --skip link-cycles --skip link-anchors --skip eol --skip renovate --skip compose \
+  --skip shell-tests-and-isolation
 assert_code "--skip of every step" 2
@@
 assert_out "typos fails: the summary names typos" 'failed steps: typos'
-assert_out "typos fails: summary counts" '18 steps, 17 passed, 1 failed'
+assert_out "typos fails: summary counts" '19 steps, 18 passed, 1 failed'
 
@@
 assert_code "GitHub Actions" 1
-assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "18"
-assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "18"
+assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "19"
+assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "19"
 assert_out "GitHub Actions: a failed step prints an error" '^::error title=lint::typos failed'
 assert_eq "GitHub Actions: only the failed step prints an error" "$(grep -c '^::error' <<<"$OUT")" "1"
-assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "18"
+assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "19"
 assert_eq "GitHub Actions: the summary row of the failed step" \
```

**Q1. The edits of `scripts/test-qodana.sh`.** First these, down to the end of `image_case`. Also delete the old lines
83-204, which hold `replace_in_pin` and the sections "the intact project", "the copy", "the pin" and "the reference".

```diff
# scripts/test-qodana.sh
@@
 # SPDX-License-Identifier: MIT
-# Self-contained tests for two stages of qodana.sh.
-# The schema stage: every case builds a project directory that holds only qodana.yaml, .claude/settings.json and the
-# vendored Claude Code settings schema with its pin, damages one of them, and runs the launcher on that directory. The
-# launcher refuses before it looks for Docker. The intact case gets past the schema stage and stops at the linter check,
-# because its qodana.yaml pins no linter on purpose.
-# The image stage: every case runs the launcher on a project that passes every earlier check, with a fake `docker` first
-# on the PATH and the real `timeout`, and reads what the launcher asked the fake to do. The fake pulls, stalls or fails
-# as the case scripts it. Still no case starts a container or touches the network.
+# Self-contained tests of what the launcher qodana.sh does before the analysis. Every case runs it on a project
+# directory that holds only the files the launcher reads, with a fake `docker` first on the PATH, so no case starts a
+# container or touches the network.
+# The image stage: the project passes every earlier check, and the case reads what the launcher asked the fake to do.
+# The fake pulls, stalls or fails as the case scripts it. The `timeout` is the real one.
+# The refusals: the same project is damaged in one place, and the launcher names the damage and ends before it calls
+# docker.
 set -euo pipefail
@@
 SCHEMA=config/json-schemas/claude-code-settings.json
-PIN=config/json-schemas/claude-code-settings.properties
-# The JSON key of the reference, which the launcher's refusal names.
-KEY="\$schema"
 
@@
 n=0
-# fresh: a project directory in $PROJECT with the four files copied from the repository.
+# fresh: a project directory in $PROJECT with qodana.yaml, the Claude Code settings, their schema and its pin, copied
+# from the repository.
 fresh() {
@@
   cp "$ROOT/$SCHEMA" "$PROJECT/$SCHEMA"
-  cp "$ROOT/$PIN" "$PROJECT/$PIN"
-  # No linter is pinned, so a project that passes the schema stage is refused by the linter check that follows it.
-  sed -i.bak -E 's/^linter:.*/linter: not-a-linter/' "$PROJECT/qodana.yaml"
-  rm "$PROJECT/qodana.yaml.bak"
+  cp "$ROOT/${SCHEMA%.json}.properties" "$PROJECT/${SCHEMA%.json}.properties"
 }
@@
 PLUGIN_VERSION=9.9.9
+PLUGIN_PIN=.qodana/axon-plugin.properties
 ELAPSED=0
 
+# replace_line <file> <key> <new line>: replaces the line of the key in a file of $PROJECT.
+replace_line() {
+  sed -i.bak -E "s|^$2[=:].*|$3|" "$PROJECT/$1"
+  rm "$PROJECT/$1.bak"
+}
+
+# pin_plugin: packs what lies in the zip-source directory of the case as the plugin zip in the work directory, and pins
+# it in the project.
+pin_plugin() {
+  local zip="$TMP/work$n/plugins/$PLUGIN_ID-$PLUGIN_VERSION.zip"
+  mkdir -p "$PROJECT/.qodana" "$(dirname "$zip")"
+  rm -f "$zip"
+  (cd "$CASE/zip-source" && zip -q -r "$zip" .)
+  printf 'id=%s\nversion=%s\nsha256=%s\n' "$PLUGIN_ID" "$PLUGIN_VERSION" \
+    "$(shasum -a 256 "$zip" | cut -d' ' -f1)" >"$PROJECT/$PLUGIN_PIN"
+}
+
 # image_case <present|absent> <scripted pull behaviour: ok, fail or stall, one word per attempt>: a project that passes
@@
 image_case() {
-  local present="$1" zip_source zip
+  local present="$1"
   shift
   fresh
-  sed -i.bak -E "s|^linter:.*|linter: ${IMAGE}|" "$PROJECT/qodana.yaml"
-  rm "$PROJECT/qodana.yaml.bak"
+  replace_line qodana.yaml linter "linter: $IMAGE"
   CASE="$TMP/case$n"
   BIN="$CASE/bin"
-  zip_source="$CASE/zip-source"
-  zip="$TMP/work$n/plugins/$PLUGIN_ID-$PLUGIN_VERSION.zip"
-  mkdir -p "$BIN" "$zip_source/IdeaPlugin/lib" "$PROJECT/.qodana" "$(dirname "$zip")"
-  (cd "$zip_source" && zip -q -r "$zip" IdeaPlugin)
-  printf 'id=%s\nversion=%s\nsha256=%s\n' "$PLUGIN_ID" "$PLUGIN_VERSION" \
-    "$(shasum -a 256 "$zip" | cut -d' ' -f1)" >"$PROJECT/.qodana/axon-plugin.properties"
+  mkdir -p "$BIN" "$CASE/zip-source/IdeaPlugin/lib"
+  pin_plugin
   if [[ "$present" == present ]]; then : >"$CASE/image-present"; fi
```

Then insert this section before the last two lines, which print the summary and exit:

```bash
# --- the refusals ------------------------------------------------------------------------------------

# refused <damage> <text of the refusal> [VAR=value ...]: the launcher refuses the damaged project of image_case with
# this text, before it calls docker. It ends there, so it prints no second line of its own.
refused() {
  local name="$1" text="$2"
  shift 2
  run_launcher PATH="$BIN:$PATH" "$@"
  assert_code "$name" 1
  assert_out "$name" "$text"
  grep '^qodana: ' <<<"$OUT" >"$CASE/lines" || true
  assert_count "$name" "lines of the launcher" "$CASE/lines" 1
  assert_count "$name" "docker calls" "$CASE/calls" 0
}

# refused_line <file> <key> <new line> <text of the refusal>: a project whose one damage is this line.
refused_line() {
  image_case present
  replace_line "$1" "$2" "$3"
  refused "$1 with '$3'" "$4"
}

CODE=0
OUT=$(env -i PATH="$PATH" HOME="$TMP" bash "$LAUNCHER" one two 2>&1) || CODE=$?
assert_code "two arguments" 2
assert_out "two arguments" "usage: scripts/qodana.sh [project-dir]"

image_case present
mkdir "$PROJECT/.idea"
refused "an .idea directory" "already contains .idea/"

image_case present
rm "$PROJECT/qodana.yaml"
refused "no qodana.yaml" "qodana.yaml is missing"

image_case present
printf ' ' >>"$PROJECT/$SCHEMA"
refused "a changed settings schema" "$SCHEMA has SHA-256"

image_case present
ln -s "$PROJECT/qodana.yaml" "$PROJECT/.qodana/entry-points.xml"
refused "entry points as a symbolic link" ".qodana/entry-points.xml must be a regular file"

image_case present
echo '<project/>' >"$PROJECT/.qodana/entry-points.xml"
cat >"$BIN/git" <<'FAKE'
#!/usr/bin/env bash
echo "no hash"
FAKE
chmod +x "$BIN/git"
refused "entry points without a hash" "could not hash .qodana/entry-points.xml"

refused_line qodana.yaml linter "linter: jetbrains/qodana-jvm-community:2000.1" "qodana.yaml must pin linter"

# The tools that the launcher checks for one after the other, on a PATH that holds only links to the real tools it runs
# before the first of these checks.
image_case present
mkdir "$TMP/tools"
for tool in bash cut dirname grep head sed; do
  ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
done
refused "no SHA-256 command" "neither sha256sum nor shasum is on PATH" PATH="$TMP/tools"
ln -s "$(command -v shasum)" "$TMP/tools/shasum"
for tool in docker timeout curl unzip; do
  refused "no $tool" "qodana: $tool is not on PATH" PATH="$TMP/tools"
  ln -s "$BIN/docker" "$TMP/tools/$tool"
done

image_case present
rm "$PROJECT/$PLUGIN_PIN"
refused "no plugin pin" "$PLUGIN_PIN must be a regular file"

image_case present
mv "$PROJECT/$PLUGIN_PIN" "$CASE/pin"
ln -s "$CASE/pin" "$PROJECT/$PLUGIN_PIN"
refused "the plugin pin as a symbolic link" "$PLUGIN_PIN must be a regular file"

image_case present
replace_line "$PLUGIN_PIN" version ""
refused "no plugin version" "$PLUGIN_PIN must contain version= exactly once"

image_case present
echo "version=$PLUGIN_VERSION" >>"$PROJECT/$PLUGIN_PIN"
refused "a repeated plugin version" "$PLUGIN_PIN must contain version= exactly once"

refused_line "$PLUGIN_PIN" id "id=another.plugin" "the plugin id must be $PLUGIN_ID"
refused_line "$PLUGIN_PIN" version "version=latest" "the plugin version must be dotted numbers"
refused_line "$PLUGIN_PIN" sha256 "sha256=NOT-A-CHECKSUM" "the plugin sha256 must be 64 lower-case hexadecimal"

image_case present
rm "$TMP/work$n/plugins/"*.zip
cat >"$BIN/curl" <<'FAKE'
#!/usr/bin/env bash
while [[ "$1" != --output ]]; do shift; done
echo "not the pinned zip" >"$2"
FAKE
chmod +x "$BIN/curl"
refused "a download with another checksum" "$PLUGIN_ID $PLUGIN_VERSION zip has SHA-256"
if [[ -z "$(ls "$TMP/work$n/plugins")" ]]; then
  pass "a download with another checksum: neither kept nor unpacked"
else
  fail "a download with another checksum: something is left in the plugins directory"
fi

image_case present
mkdir "$CASE/zip-source/Another"
pin_plugin
refused "a plugin zip with a second directory" "exactly one top-level directory IdeaPlugin"

image_case present
rmdir "$CASE/zip-source/IdeaPlugin/lib"
pin_plugin
refused "a plugin zip without lib/" "exactly one top-level directory IdeaPlugin with a lib/ directory"
```

**Q3. The new `scripts/qodana.sh`.** Old lines 20-23 of the header become:

```bash
# The schema that validates .claude/settings.json is a vendored copy with a pin. Before Docker starts, the launcher runs
# scripts/lint/settings-schema.sh on the analysed directory and refuses what that check refuses (ADR-0051).
```

Old lines 42-48, the constants of the schema, go. Lines 49-96 stay (`pin_value`, `ensure_image`, `root`, the `source`
line and `work_dir`). Everything from line 97 on becomes the text below. In it, `<a-b>` stands for the old lines a to b,
unchanged apart from two more blanks of indentation; only 110-114 keep theirs. The comments inside these lines move with
them.

```bash
# The functions below run in the order of main. Each does one job, and these variables carry what a later one needs.
project_dir=''
cache_key=''
linter=''
plugin_id=''
plugin_version=''
plugin_sha256=''
plugins_dir=''
plugin_zip=''
plugin_dir=''

# Exports the committed HEAD into the work directory, which makes it the project directory.
export_head() {
  <110-114>
}

# Refuses a project directory that already has `.idea/` or lacks qodana.yaml.
check_project() {
  <119-127>
}

# Refuses a project whose `.claude/settings.json` Qodana would validate against anything but the reviewed schema. The
# check comes from the checkout of this script, never from the analysed directory.
check_settings_schema() {
  if ! (cd "${project_dir}" && "${BASH}" "${root}/scripts/lint/settings-schema.sh") >&2; then
    echo "qodana: refusing to analyse a directory that fails the settings schema check" >&2
    exit 1
  fi
}

# Makes the committed entry-point list the project's `.idea/misc.xml`; its blob keys the analysis cache.
install_entry_points() {
  local <167>
  <168-181>
}

# Reads the image that qodana.yaml pins.
read_linter() {
  <183-187>
}

# Refuses a host without the commands that pull and run the image.
check_engine() {
  <189-196>
}

# Reads the pin of the Axon Framework plugin from the analysed tree. The endpoint and the one allowed plugin id are
# fixed in this script, so pull request content cannot redirect the download.
read_plugin_pin() {
  local <201>
  <202-221>
}

# Refuses a host without the commands that download, verify and unpack the plugin.
check_plugin_tools() {
  local tool
  <222-227>
  <150-153>
}

# Downloads exactly the pinned version of the plugin, unless the work directory holds it already, and keeps the zip only
# when it has the pinned SHA-256. So nothing unverified is ever unpacked.
download_plugin() {
  local download downloaded_sha256
  <229-244>
}

# Unpacks the verified zip into a fresh directory, from which the analysis mounts it.
unpack_plugin() {
  <246-253>
}

# Runs the analysis in the image, and ends the script with the exit status of Qodana.
run_analysis() {
  local <257>
  local <258>
  <259-277>
}

main() {
  <97-102>
  local <103>
  <104-108>
  if [[ $# -eq 0 ]]; then
    export_head
  else
    <116>
  fi
  check_project
  check_settings_schema
  install_entry_points
  read_linter
  check_engine
  read_plugin_pin
  check_plugin_tools
  download_plugin
  unpack_plugin
  ensure_image "${linter}" "${pull_timeout}"
  run_analysis
}

main "$@"
```

**T1. `config/json-schemas/claude-code-settings.properties`**, instead of the old lines 7-9:

```properties
# Nothing is downloaded from `source`: the URL only records where the copy came from. This file is the only place that
# records the commit and the checksum.
```

**T2. `docs/adr/0051-vendored-claude-code-settings-schema.md`.** Instead of the bullet of the Decision Outcome that
starts with "`scripts/qodana.sh` refuses to start Docker":

```markdown
- The `settings-schema` step of `scripts/lint.sh` fails when the copy's SHA-256 differs from the pin, when the pin's
  source is not a SchemaStore raw URL at a full commit, when the copy, the pin or `.claude/settings.json` is missing or
  a symbolic link, when a pin key is missing or repeated, or when `.claude/settings.json` names any other `$schema`.
  `scripts/lint/test-settings-schema.sh` proves each of these and the intact case.
- `scripts/qodana.sh` runs the same check on the tree it analyses and refuses to start Docker when the check fails, so
  no analysis reads a schema that differs from the pinned one. `scripts/test-qodana.sh` proves it without Docker or the
  network.
```

Instead of the consequence "Good, because drift is visible and governed":

```markdown
- Good, because drift is visible and governed: a changed copy fails the Lint job, a local lint run, and the launcher
  before Docker starts.
```

As the last dated note, before "Revisit:":

```markdown
- Updated on 2026-12-29 (quick task 261229-sju): no decision changed. The check of the copy moved out of
  `scripts/qodana.sh` into `scripts/lint/settings-schema.sh`, a step of `scripts/lint.sh`, so it also runs without
  Qodana (ADR-0029, rule 1). The launcher runs that check and still refuses the same damage before Docker starts. The
  Decision Outcome and the Consequences say so.
```

**T3. `docs/tooling.md`.** In the table row "Claude Code settings schema", "checked against the pinned SHA-256 by
`scripts/qodana.sh`" becomes "checked against its pin by the `settings-schema` step of `scripts/lint.sh`", and
`spotlessApply` aligns the table. In the section Qodana, the bullet "The settings schema" ends, from its line with
"pins the commit", with:

```markdown
  `config/json-schemas/claude-code-settings.properties` pins the commit and the SHA-256. The `settings-schema` step of
  [Lint](#lint) checks the copy, its pin and the `$schema`, and `scripts/qodana.sh` runs the same check before Docker
  starts. IntelliJ IDEA resolves a relative `$schema` against the file, so the IDE needs no configuration.
```

In the section Lint, "Eighteen, in this order" becomes "Nineteen, in this order". Between the entries
`claude-md-citations` and `link-cycles` stands:

```markdown
  `settings-schema` (the schema that `.claude/settings.json` names is the vendored copy, and the copy matches its pin,
  see [ADR-0051](adr/0051-vendored-claude-code-settings-schema.md#decision-outcome)),
```

The passage from "The steps `latin-script`" to "the crash of" becomes:

```markdown
The steps `latin-script`, `claude-tracking`,
  `skill-mapping`, `claude-md`, `claude-md-citations`, `settings-schema`, `link-cycles`, `link-anchors` and
  `shell-tests-and-isolation` are checks of the repository's own: each is a script under `scripts/lint/` named after its
  step, with its test `scripts/lint/test-{name}.sh`. Each step that calls a tool holds the command that the job ran as a
  separate workflow step before 2026-12-10. Two of these steps run a check of the repository's own after that command,
  and it has its test beside it too: `renovate` runs the note check, `scripts/lint/renovate-notes.sh`, and `shellcheck`
  runs the locale check, `scripts/lint/locale-assignments.sh`, which keeps the crash of
```

In the bullet Governance, the end of the last sentence, from "the `link-anchors` cases", becomes:

```markdown
the `link-anchors` cases the real `awk` and `jq`, the `settings-schema`
  cases the real `sed` and SHA-256 command, and the `claude-md` cases use a fake `node` as the generator.
```

**T4. `.claude/skills/update-dependencies/SKILL.md`**, section "The Claude Code settings schema". Its first paragraph
and its step 5:

```markdown
The pin is `config/json-schemas/claude-code-settings.properties`: `source`, the SchemaStore raw URL at a full commit,
and `sha256` of the copy `config/json-schemas/claude-code-settings.json`. The `settings-schema` step of
`scripts/lint.sh` fails on a copy that differs from the pin (ADR-0051). Check when `.claude/settings.json` starts to use
a Claude Code field that the copy lacks, and whenever the minimum Claude Code release that `scripts/doctor.sh` enforces
moves.
```

```markdown
5. Edit `source` and `sha256` in the pin with the file tools, run `mise x -- scripts/lint.sh settings-schema`, commit,
   run `scripts/qodana.sh`, which analyses the committed HEAD, and ask the author to add the `governance-approved` label
   (ADR-0051).
```

**T5. The outcomes of the todos.** Both start with the line "Closed in quick task 261229-sju on 2026-12-29." The check:

```markdown
- The check is `scripts/lint/settings-schema.sh`, the `settings-schema` step of `scripts/lint.sh`. The Lint job runs it,
  and so does a local lint run without Qodana. `scripts/lint/test-settings-schema.sh` plants each damage.
- `scripts/qodana.sh` runs the same check on the directory it analyses, so it still refuses the same damage before
  Docker starts, as ADR-0051 promises.
- The rest of the launcher is divided into functions with one job each, which `main` calls in the old order. The old
  test covered only the refusals of the schema, the linter and the image pull, so `scripts/test-qodana.sh` now has a
  case for each other refusal that a run can reach.
```

The pointer:

```markdown
The sentence is gone. The statement that `scripts/qodana.sh` checks the copy went with it, because the check moved to
the `settings-schema` step of `scripts/lint.sh`, and ADR-0051, which the pin names, says who runs it.
```
</texts>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The settings-schema step checks the copy in every lint run</name>
  <files>scripts/lint/settings-schema.sh, scripts/lint/test-settings-schema.sh, scripts/lint/harness.sh, scripts/lint.sh, scripts/test-lint.sh</files>
  <read_first>scripts/lint/harness.sh (make_repo, run_lint), scripts/lint.sh (STEP_IDS, run_check and the steps), scripts/lib/sha256.sh</read_first>
  <behavior>
    - The intact fixture passes, also when only `shasum` is on PATH.
    - One byte added to the copy fails the step.
    - Each of the pin, the copy and the settings fails it when missing and when it is a symbolic link.
    - A source on a branch or another host, a missing or repeated source, and a malformed, missing or repeated SHA-256 fail it, also when the repeated line has no value.
    - Settings with a remote schema, no schema or a second one, also an empty one, fail it, and so does a PATH without a SHA-256 command.
    - Each damage gives exit 1 and exactly one finding.
  </behavior>
  <action>
    Red: create C2, make it executable with `chmod +x`, make the three edits of C3 and run the new test. It fails, because the check does not exist yet. Note the output for the SUMMARY.

    Green: create C1 and make it executable. Run the verification and commit.
  </action>
  <verify>
    <automated>bash -c 'set -eu; for first in /bin /opt/homebrew/bin; do for test in scripts/lint/test-settings-schema.sh scripts/test-lint.sh scripts/lint/test-claude-tracking.sh; do PATH="$first:$PATH" mise x -- "$first/bash" "$test" >/dev/null || { echo "FAILED under $first/bash: $test"; exit 1; }; done; done; mise x -- scripts/lint.sh settings-schema shellcheck editorconfig reuse typos; mise x -- ./gradlew spotlessCheck --console=plain'</automated>
    <automated>bash -c 'set -eu; tree=$(mktemp -d); trap "rm -rf \"$tree\"" EXIT; git archive -o "$tree/tree.tar" HEAD; tar -xf "$tree/tree.tar" -C "$tree"; cd "$tree"; bash scripts/lint/settings-schema.sh; printf " " >>config/json-schemas/claude-code-settings.json; if bash scripts/lint/settings-schema.sh; then echo "the planted change passed"; exit 1; fi'</automated>
  </verify>
  <done>The step passes on the tree and fails on the planted byte. The tests pass under both bashes. The second command reads the commit, so it runs after the commit. Before the task the script does not exist.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The launcher runs that check, and each of its functions has one job</name>
  <files>scripts/test-qodana.sh, scripts/qodana.sh</files>
  <read_first>scripts/qodana.sh (whole), scripts/test-qodana.sh (whole)</read_first>
  <behavior>
    - Every refusal gives exit 1 (two arguments: exit 2), its text, no second line of the launcher and no call of docker: `.idea/`, no `qodana.yaml`, a changed copy of the schema, entry points that are a symbolic link or get no hash, an unpinned linter, no SHA-256 command, docker, timeout, curl or unzip, a plugin pin that is missing or a symbolic link, a missing or repeated key and a wrong value in it, a download with another checksum, and a zip with a second directory or without `lib/`.
    - The eight cases of the image stage stay as they are.
  </behavior>
  <action>
    First the test alone: make the edits of Q1 and run it on the launcher as it is. It must pass, because it describes behaviour that the division must keep. Commit it.

    Then the launcher: make the edits of Q3. Move the old blocks with their messages, and correct nothing on the way. Run the verification and commit. When a case fails, the launcher is wrong and not the test.

    The second command of the verification runs the test on the old launcher. The third prints each line that the launcher lost, without indentation, comments and the word `local`, and leaves out the lines about the schema. Only the ends of the old schema block may remain.
  </action>
  <verify>
    <automated>bash -c 'set -euo pipefail; for first in /bin /opt/homebrew/bin; do PATH="$first:$PATH" mise x -- "$first/bash" scripts/test-qodana.sh | tail -n 1 | grep -x "summary: 130 passed, 0 failed"; done; mise x -- scripts/lint.sh shellcheck editorconfig typos; mise x -- ./gradlew spotlessCheck --console=plain'</automated>
    <automated>bash -c 'set -eu; tree=$(mktemp -d); trap "rm -rf \"$tree\"" EXIT; git archive -o "$tree/tree.tar" HEAD; tar -xf "$tree/tree.tar" -C "$tree"; git show 792417a0:scripts/qodana.sh >"$tree/scripts/qodana.sh"; mise x -- bash "$tree/scripts/test-qodana.sh" >"$tree/log"; grep -x "summary: 130 passed, 0 failed" "$tree/log"'</automated>
    <automated>bash -c 'set -eu; lines() { sed -E "s/^[[:space:]]+//; /^#/d; /^\$/d; s/^local ([a-z_]+=)/\1/" "$1" | sort; }; old=$(mktemp); trap "rm -f \"$old\"" EXIT; git show 792417a0:scripts/qodana.sh >"$old"; lost=$(sort -u <(grep -vi schema <(comm -23 <(lines "$old") <(lines scripts/qodana.sh)))); echo "$lost"; test "$lost" = "$(printf "done\nexit 1\nfi")"'</automated>
  </verify>
  <done>The test gives 130 passed and 0 failed on the old and on the new launcher, under both bashes. The launcher lost no line but those of the schema block.</done>
</task>

<task type="auto">
  <name>Task 3: The texts say where the check runs, and the whole gate passes</name>
  <files>config/json-schemas/claude-code-settings.properties, docs/adr/0051-vendored-claude-code-settings-schema.md, docs/tooling.md, .claude/skills/update-dependencies/SKILL.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-20-move-the-settings-schema-pin-check-out-of-scripts-qodana-sh.md, .planning/todos/completed/2026-12-20-drop-the-skill-pointer-from-the-claude-code-settings-schema.md</files>
  <precondition>A container engine runs (`docker info` succeeds), because the Qodana gate needs it.</precondition>
  <action>
    Make the edits T1 to T4. Then run `mise x -- ./gradlew spotlessApply --console=plain`, which only aligns the table row. The front matter of ADR-0051 already carries the date 2026-12-29.

    Move both todos with `git mv` from .planning/todos/pending to .planning/todos/completed. Add `completed: 2026-12-29` and `status: completed` as the last two lines of their front matter and a section Outcome with T5. Leave Problem and Solution as they are. In the work-plan note, append to the bold heading of unit F2, behind its closing asterisks, the same words that the heading of F1 carries: an em dash and "done on 2026-12-29: quick task 261229-sju", wrapped at 120 characters.

    Run the first command of the verification and commit. Then run the other two on the commit, because Qodana analyses the committed HEAD. The second includes the shell tests, which took 17 minutes in the trial on a busy machine. Give each a tool timeout of 30 minutes, or wait as section 4 of verify-before-commit says. Edit no script while they run. Fix every finding at its cause and run the gate again. Delete the work directory of Qodana at the end.
  </action>
  <verify>
    <automated>bash -c 'set -eu; test "$(grep -c "skill" config/json-schemas/claude-code-settings.properties)" -eq 0; test -z "$(ls .planning/todos/pending | grep settings-schema)"; mise x -- scripts/lint.sh --skip shell-tests-and-isolation; mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain'</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261229-sju" scripts/qodana.sh</automated>
  </verify>
  <done>The pin names no skill [HEAD=1 EXPECT=0] and no todo about it is pending [HEAD=2 EXPECT=0]. All 19 lint steps pass, and Qodana exits 0 with zero problems on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| -------- | ----------- |
| pull request → Lint and Qodana jobs | The copy, its pin, the settings and the plugin pin come from the tree of a contributor |
| analysed directory → launcher | The launcher reads files of a directory that it does not own, and runs a check on it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --------- | -------- | --------- | -------- | ----------- | --------------- |
| T-261229-sju-01 | Tampering | the copy, its pin and the check | medium | mitigate | All three are governed paths, so a change needs the label; the Lint job and the launcher refuse a copy that differs from the pin |
| T-261229-sju-02 | Tampering | a refusal of the launcher is lost in the division | medium | mitigate | `scripts/test-qodana.sh` has a case for each refusal of the launcher that a run can reach and passes on the old and the new one; the refusals inside the schema check have theirs in `scripts/lint/test-settings-schema.sh`; a comparison shows that no other line went |
| T-261229-sju-03 | Elevation of privilege | `check_settings_schema` | medium | mitigate | It runs the check from the checkout of the launcher, never the file of the analysed directory |
| T-261229-sju-04 | Tampering | a symbolic link that leads the check out of the tree | low | mitigate | The check refuses the pin, the copy and the settings when one is a symbolic link |
| T-261229-sju-05 | Spoofing | the findings in the job log | low | mitigate | A finding prints fixed names and the computed SHA-256, never text of the files, so no file can print a workflow command |
| T-261229-sju-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package is installed or added |
</threat_model>

<verification>
- The verification of each task, the last one on the final commit.
- `git diff --name-only origin/main...HEAD` lists only the files of this plan and the artifacts of this quick task.
- The bytes of `config/json-schemas/claude-code-settings.json` did not change.
</verification>

<success_criteria>
- The check passes on the tree and fails on a planted change of the copy and on every other damage that the old block of
  the launcher refused.
- It runs in the Lint job and locally without Qodana, and the launcher refuses the same damage before Docker starts.
- The launcher is divided into functions, and its other refusals keep their messages and exit codes.
- Nothing in the repository says any more that only the launcher checks the copy, and the pin points to no skill.
- `scripts/qodana.sh` reports zero problems.
</success_criteria>

<output>
Create `.planning/quick/261229-sju-move-the-settings-schema-pin-check-out-o/261229-sju-SUMMARY.md` when done, with the
red output of task 1, the counts of both launcher tests, the result of Qodana and the Verification list of
verify-before-commit, section 7.
</output>
