#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for the launcher lint.sh, its tool list and the workflow wiring. scripts/lint/harness.sh holds the fakes and the fixtures that they share with the
# tests of the checks under scripts/lint/. The link-cycles cases run the real awk and sort on fixture repositories,
# because the verdict of that step is theirs. The cases prove which command every step runs, that GH_TOKEN and
# GITHUB_TOKEN reach zizmor only (and no tool at all when zizmor is not selected), how the script reports a missing tool,
# what it skips locally and never skips under `--ci`, and that the tool list and the workflow wiring match the real
# `.github/workflows/ci.yml`: the Lint job's two invocations together cover every step once, and only the zizmor
# invocation has the job token. They never run a step on the real repository, so the `shell-tests` step of the Lint job
# (which runs this file) cannot recurse into itself.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/lint/harness.sh"
REAL_ROOT=$(cd "$SCRIPT_DIR/.." && pwd)

# The ids of the steps in CI order.
STEPS='actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping'
STEPS+=' claude-md claude-md-citations link-cycles eol renovate compose shell-tests'

# lint_job: the lint job of the real workflow.
lint_job() {
  awk '/^  lint:/,/^  doctor:/' "$REAL_ROOT/.github/workflows/ci.yml"
}

# workflow_step <name>: the lines of the Lint job's workflow step with that name, up to the next step or the job's end.
workflow_step() {
  lint_job | awk -v name="      - name: $1" '
    $0 == name { found = 1; print; next }
    found && (/^      - / || /^$/) { exit }
    found { print }'
}

# install_args: the `install_args` value of the lint job's mise-action, on one line, whether the workflow writes it on
# one line or folds it.
install_args() {
  lint_job | awk '
    /install_args: >-/ { match($0, /^ */); base = RLENGTH; collecting = 1; next }
    /install_args: / { sub(/^ *install_args: /, ""); line = $0; next }
    collecting {
      match($0, /^ */)
      if (RLENGTH <= base) { exit }
      sub(/^ +/, "")
      line = line (line == "" ? "" : " ") $0
    }
    END { print line }'
}

# ---------------------------------------------------------------------------------------------------------------------
# The script itself, the tool list and the workflow wiring (against the real repository, running nothing)

D=$TMP/meta
make_env "$D"

if [[ -x $LINT ]]; then pass "lint.sh is executable"; else fail "lint.sh is executable" "$LINT"; fi

run_lint "$D" --print-tools
assert_code "print-tools" 0
assert_out "print-tools ends with ripgrep and jq" ' aqua:BurntSushi/ripgrep jq$'
print_tools=$OUT

# The Lint job installs what --print-tools prints: a step reads the list into its output, and the mise action takes it.
tools_step=$(workflow_step 'Read the lint tools')
tools_line=$(lint_job | grep -n -- '- name: Read the lint tools' | cut -d: -f1)
action_line=$(lint_job | grep -n -- 'uses: jdx/mise-action' | cut -d: -f1)
assert_eq "the Lint job has an install_args value" "$([[ -n $(install_args) ]] && echo yes)" "yes"
assert_eq "the lint tools step comes before the mise action" \
  "$([[ -n $tools_line && $tools_line -lt $action_line ]] && echo yes)" "yes"
assert_eq "the mise action installs exactly the output of the lint tools step" "$(install_args)" \
  "\${{ steps.lint-tools.outputs.tools }}"

# run_tools_step <case directory> <root>: the `run:` body of the lint tools step from that root, as GitHub runs a step
# without `shell:`. It sets CODE to the exit status and leaves the step output in <case directory>/github-output.
run_tools_step() {
  mkdir -p "$1/home" "$1/tmp"
  : >"$1/github-output"
  awk '/^        run: \|$/ { body = 1; next } body && sub(/^          /, "") { print }' <<<"$tools_step" >"$1/body.sh"
  CODE=0
  (cd "$2" && env -i PATH="$SYSBIN" HOME="$1/home" TMPDIR="$1/tmp" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 \
    GITHUB_OUTPUT="$1/github-output" bash -e "$1/body.sh") >/dev/null 2>&1 || CODE=$?
}

run_tools_step "$TMP/lint-tools" "$REAL_ROOT"
assert_eq "the lint tools step writes the print-tools output to its step output" \
  "$CODE $(cat "$TMP/lint-tools/github-output")" "0 tools=$print_tools"

mkdir -p "$TMP/no-tools/root/scripts"
printf '#!/usr/bin/env bash\necho\n' >"$TMP/no-tools/root/scripts/lint.sh"
chmod +x "$TMP/no-tools/root/scripts/lint.sh"
run_tools_step "$TMP/no-tools" "$TMP/no-tools/root"
assert_eq "an empty tool list fails the lint tools step" \
  "$([[ $CODE -ne 0 && ! -s $TMP/no-tools/github-output ]] && echo yes)" "yes"

assert_eq "the Lint job runs scripts/lint.sh in two run steps" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci')" "2"
assert_eq "the Lint job runs the zizmor step on its own" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci zizmor$')" "1"
assert_eq "the Lint job runs every other step with --skip zizmor" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci --skip zizmor$')" "1"
assert_eq "the job token is named once in the Lint job" "$(lint_job | grep -c 'github\.token')" "1"
assert_eq "the zizmor workflow step has the job token" \
  "$(workflow_step 'Run the zizmor check' | grep -c '^          GH_TOKEN: .*github\.token')" "1"
assert_eq "the workflow step of the other checks has no env at all" \
  "$(workflow_step 'Run the other lint checks' | grep -c 'env:\|TOKEN\|secrets\.')" "0"
assert_eq "the Lint job has no token in its job-level env" \
  "$(lint_job | awk '/^    steps:/ {exit} {print}' | grep -c 'TOKEN\|github\.token\|secrets\.')" "0"

# The claude-md step needs the GSD of governance/gsd-version, which is not committed: the Lint job fetches that release
# in a workflow step of its own, between the mise action and the lint runs.
FETCH_NAME='Fetch the pinned GSD for the claude-md check'
fetch_step=$(workflow_step "$FETCH_NAME")
fetch_line=$(lint_job | grep -n -- "- name: $FETCH_NAME" | cut -d: -f1)
mise_line=$(lint_job | grep -n -- 'uses: jdx/mise-action' | cut -d: -f1)
other_line=$(lint_job | grep -n -- '- name: Run the other lint checks' | cut -d: -f1)
assert_eq "the Lint job has the GSD fetch step" "$([[ -n $fetch_step ]] && echo yes)" "yes"
assert_eq "the GSD fetch step comes after the mise action and before the lint checks" \
  "$([[ $mise_line -lt $fetch_line && $fetch_line -lt $other_line ]] && echo yes)" "yes"
assert_eq "the GSD fetch step reads the pin" "$(grep -c 'cat governance/gsd-version' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step accepts only a plain version" \
  "$(grep -c '\^\[0-9\]+\\\.\[0-9\]+\\\.\[0-9\]+\$' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step packs the pinned release without lifecycle scripts" \
  "$(grep -c 'npm pack --ignore-scripts .*@opengsd/gsd-core@' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step installs nothing and runs no package" \
  "$(grep -c 'npm install\|npm ci\|npx\|pnpm\|yarn' <<<"$fetch_step")" "0"
assert_eq "the GSD fetch step unpacks gsd-core into .claude" \
  "$(grep -c 'tar .* -C \.claude .*package/gsd-core' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step writes the version file from the tarball" \
  "$(grep -c 'package/package\.json | jq -j \.version > \.claude/gsd-core/VERSION' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step stops on the first error" "$(grep -c 'set -euo pipefail' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step has no env, token, secret or expression" \
  "$(grep -c 'env:\|TOKEN\|secrets\.\|github\.token\|[$]{{' <<<"$fetch_step")" "0"

run_lint "$D" --list
assert_code "list" 0
assert_eq "list prints the step ids in CI order" "$OUT" "$(tr ' ' '\n' <<<"$STEPS")"
assert_eq "list runs nothing" "$(called_tools "$D")" ""

run_lint "$D" --help
assert_code "help" 0
assert_out "help" 'Usage: lint\.sh'
assert_eq "help runs nothing" "$(called_tools "$D")" ""

# ---------------------------------------------------------------------------------------------------------------------
# All fakes pass: every tool once, in CI order, with the job's exact arguments

D=$TMP/all
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_code "all pass" 0
assert_eq "all pass: every tool is called once, in CI order" "$(called_tools "$D")" \
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_calls "$D" "all pass: actionlint" '^actionlint  \[token=\]$'
assert_calls "$D" "all pass: zizmor" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
assert_calls "$D" "all pass: shellcheck" '^shellcheck scripts/sub/test-nested\.sh scripts/test-ok\.sh \[token=\]$'
assert_calls "$D" "all pass: editorconfig-checker" '^editorconfig-checker  \[token=\]$'
assert_calls "$D" "all pass: reuse" '^reuse lint \[token=\]$'
assert_calls "$D" "all pass: typos" \
  '^typos --isolated --config _typos\.toml --force-exclude \.claude/CLAUDE\.md \.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
assert_calls "$D" "all pass: vale" \
  '^vale --no-global --config \.vale\.ini \.claude/CLAUDE\.md README\.md docs/a\.md \[token=\]$'
assert_calls "$D" "all pass: node asks the identity of GSD" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity --raw \[token=\]$'
assert_calls "$D" "all pass: node regenerates into a temporary copy" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md --output .*/copy\.md \[token=\]$'
assert_calls "$D" \
  "all pass: renovate-config-validator" '^renovate-config-validator --strict renovate\.json5 \[token=\]$'
assert_calls "$D" "all pass: docker" '^docker compose config --quiet \[token=\]$'
assert_eq "all pass: both tracked shell tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
assert_out "all pass: summary" '17 steps, 17 passed, 0 failed, 0 skipped, 0 partial'
assert_out "all pass: latin-script" '^ok +latin-script'
assert_out "all pass: claude-md-citations" '^ok +claude-md-citations'
assert_out "all pass: link-cycles" '^ok +link-cycles'
assert_no_out "all pass: the token never appears" 'job-token'
ALL_TOOLS=$(called_tools "$D")

# ---------------------------------------------------------------------------------------------------------------------
# The two invocations of the real Lint job together are the full run, and only the zizmor one has the job token

D=$TMP/union
make_env "$D"
union=''
ci_runs=$(lint_job | sed -n 's/^        run: scripts\/lint\.sh //p')
assert_eq "the workflow has two lint.sh invocations to replay" "$(grep -c . <<<"$ci_runs")" "2"
while IFS= read -r ci_line; do
  read -r -a ci_args <<<"$ci_line"
  if [[ $ci_line == *--skip* ]]; then
    # The workflow gives this step no token.
    run_lint "$D" "${ci_args[@]}"
    assert_code "CI invocation '$ci_line' without a token" 0
    assert_no_calls "$D" "CI invocation '$ci_line': no tool sees a token" 'token=yes'
    assert_eq "CI invocation '$ci_line': no shell test sees a token" "$(sort -u "$D/shell-tests-token.log")" "token="
    assert_out "CI invocation '$ci_line': the excluded step is named" 'excluded by --skip: zizmor'
    assert_no_out "CI invocation '$ci_line': the run is not announced as partial" 'PARTIAL'
    assert_out "CI invocation '$ci_line': latin-script ran" '^ok +latin-script'
    assert_out "CI invocation '$ci_line': claude-md-citations ran" '^ok +claude-md-citations'
    assert_out "CI invocation '$ci_line': link-cycles ran" '^ok +link-cycles'
  else
    EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" "${ci_args[@]}"
    assert_code "CI invocation '$ci_line' with the job token" 0
    assert_calls "$D" "CI invocation '$ci_line': zizmor is online" '^zizmor --no-progress .* \[token=yes\]$'
  fi
  union="$union $(called_tools "$D")"
done <<<"$ci_runs"
assert_eq "the union of the two CI invocations calls every tool of a full run exactly once" \
  "$(tr ' ' '\n' <<<"$union" | grep . | sort | tr '\n' ' ')" "$(tr ' ' '\n' <<<"$ALL_TOOLS" | sort | tr '\n' ' ')"

# ---------------------------------------------------------------------------------------------------------------------
# --skip: every step but the named ones, and always named in the output

D=$TMP/skip
make_env "$D"
run_lint "$D" --skip zizmor
assert_code "--skip zizmor" 0
assert_eq "--skip zizmor: every tool but zizmor, in CI order" "$(called_tools "$D")" \
  "actionlint shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_out "--skip zizmor: a notice names the excluded step" '^notice: excluded by --skip: zizmor'
assert_out "--skip zizmor: the summary names the excluded step" '^  excluded by --skip: zizmor$'
assert_out "--skip zizmor: the summary counts sixteen steps" '16 steps, 16 passed, 0 failed, 0 skipped, 0 partial'
run_lint "$D" --ci --skip zizmor --skip typos
assert_code "--ci --skip zizmor --skip typos" 0
assert_eq "--skip twice: both are left out" "$(called_tools "$D")" \
  "actionlint shellcheck editorconfig-checker reuse vale node node renovate-config-validator docker"
assert_out "--skip twice under --ci: both are named" 'excluded by --skip: zizmor typos'
touch "$D/fail-typos"
run_lint "$D" --ci --skip zizmor
assert_code "--ci --skip zizmor with a failing step" 1
assert_out "--ci --skip zizmor with a failing step: the failure is named" 'failed steps: typos'
rm "$D/fail-typos"
run_lint "$D" --skip
assert_code "--skip without a step" 2
run_lint "$D" --skip nonsense
assert_code "--skip of an unknown step" 2
assert_out "--skip of an unknown step: says so" 'unknown step to skip: nonsense'
run_lint "$D" --skip zizmor typos
assert_code "--skip with a step argument" 2
assert_out "--skip with a step argument: says why" 'cannot be combined'
run_lint "$D" --skip actionlint --skip zizmor --skip shellcheck --skip editorconfig --skip reuse --skip typos --skip vale \
  --skip latin-script --skip claude-tracking --skip skill-mapping --skip claude-md --skip claude-md-citations \
  --skip link-cycles --skip eol --skip renovate --skip compose --skip shell-tests
assert_code "--skip of every step" 2
assert_eq "usage errors call no tool" "$(called_tools "$D")" ""

# ---------------------------------------------------------------------------------------------------------------------
# One failing tool: every later step still runs, and the run names the failure

D=$TMP/fail
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_code "typos fails" 1
assert_eq "typos fails: every later step still runs" "$(called_tools "$D")" \
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_out "typos fails: the step result names typos" '^fail +typos'
assert_out "typos fails: the summary names typos" 'failed steps: typos'
assert_out "typos fails: summary counts" '17 steps, 16 passed, 1 failed'

# ---------------------------------------------------------------------------------------------------------------------
# Arguments

D=$TMP/args
make_env "$D"
run_lint "$D" nonsense
assert_code "unknown step" 2
assert_out "unknown step" 'unknown step or option: nonsense'
assert_eq "unknown step: no tool is called" "$(called_tools "$D")" ""
run_lint "$D" typos --nonsense
assert_code "unknown option" 2
assert_eq "unknown option: no tool is called" "$(called_tools "$D")" ""
run_lint "$D" typos vale
assert_code "typos vale" 0
assert_eq "typos vale: only those two, in that order" "$(called_tools "$D")" "typos vale"
run_lint "$D" vale typos
assert_eq "vale typos: CI order wins" "$(called_tools "$D")" "typos vale"

# ---------------------------------------------------------------------------------------------------------------------
# A missing tool

D=$TMP/missing
make_env "$D"
rm "$D/bin/typos"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D"
assert_code "missing tool" 1
assert_out "missing tool: names the tool" 'missing.*typos'
assert_out "missing tool: names the fix" 'mise install'
assert_out "missing tool: names the mise form" 'mise x -- scripts/lint\.sh'
assert_eq "missing tool: no step ran" "$(called_tools "$D")" ""
run_lint "$D" vale
assert_code "missing tool of an unselected step" 0
assert_eq "missing tool of an unselected step: the selected step ran" "$(called_tools "$D")" "vale"
assert_no_calls "$D" "the script never calls mise" '^mise '

# ---------------------------------------------------------------------------------------------------------------------
# The job token

D=$TMP/token
make_env "$D"
EXTRA_ENV='GH_TOKEN=secret-one' run_lint "$D" zizmor actionlint
assert_code "GH_TOKEN" 0
assert_calls "$D" \
  "GH_TOKEN: zizmor is online with the token" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
assert_calls "$D" "GH_TOKEN: every other tool sees none" '^actionlint  \[token=\]$'
assert_no_calls "$D" "GH_TOKEN: gh is not asked" '^gh '
assert_no_out "GH_TOKEN: the token is never printed" 'secret-one'
assert_out "GH_TOKEN: the run is complete" '2 steps, 2 passed, 0 failed, 0 skipped, 0 partial'

# Without zizmor in the selection, a token in the environment reaches no tool and no shell test.
rm -f "$D/shell-tests-token.log"
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" actionlint shell-tests
assert_code "tokens without zizmor" 0
assert_calls "$D" "tokens without zizmor: actionlint sees none" '^actionlint  \[token=\]$'
assert_eq "tokens without zizmor: a shell test sees none" "$(sort -u "$D/shell-tests-token.log")" "token="
assert_no_calls "$D" "tokens without zizmor: gh is not asked" '^gh '
assert_no_out "tokens without zizmor: the tokens are never printed" 'secret-'
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" --ci --skip zizmor
assert_code "tokens under --ci --skip zizmor" 0
assert_no_calls "$D" "tokens under --ci --skip zizmor: no tool sees one" 'token=yes'
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" zizmor shellcheck
assert_calls "$D" "both tokens with zizmor: zizmor gets one" '^zizmor --no-progress .* \[token=yes\]$'
assert_calls "$D" "both tokens with zizmor: shellcheck sees none" '^shellcheck .* \[token=\]$'

EXTRA_ENV='GITHUB_TOKEN=secret-two' run_lint "$D" zizmor
assert_calls "$D" "GITHUB_TOKEN: zizmor is online with the token" '^zizmor --no-progress .* \[token=yes\]$'
assert_no_out "GITHUB_TOKEN: the token is never printed" 'secret-two'

printf 'secret-three\n' >"$D/gh-token"
run_lint "$D" zizmor
assert_code "gh auth token" 0
assert_calls "$D" "gh auth token: zizmor is online with the token" '^zizmor --no-progress .* \[token=yes\]$'
assert_no_out "gh auth token: the token is never printed" 'secret-three'
rm "$D/gh-token"

run_lint "$D" zizmor
assert_code "no token locally" 0
assert_calls "$D" "no token locally: zizmor runs offline" \
  '^zizmor --offline --no-progress \.github/workflows \.github/actions \[token=\]$'
assert_out "no token locally: a notice says the online audits were skipped" 'notice: .*zizmor.*online audits'
assert_out "no token locally: the summary marks the run partial" '1 partial'
assert_out "no token locally: the summary explains the partial step" 'partial zizmor:'
assert_out "no token locally: the run is announced as partial" 'lint: PARTIAL'

run_lint "$D" --ci zizmor
assert_code "no token under --ci" 1
assert_no_calls "$D" "no token under --ci: zizmor is not run offline" '^zizmor '
assert_out "no token under --ci: the step fails" '^fail +zizmor'

rm "$D/bin/gh"
run_lint "$D" zizmor
assert_code "no token and no gh" 0
assert_calls "$D" "no token and no gh: zizmor runs offline" '^zizmor --offline '

# ---------------------------------------------------------------------------------------------------------------------
# Compose

D=$TMP/compose
make_env "$D"
touch "$D/docker-compose-fails"
run_lint "$D" compose
assert_code "compose plugin missing locally" 0
assert_no_calls "$D" "compose plugin missing locally: config is not run" '^docker compose config'
assert_out "compose plugin missing locally: notice" 'notice: .*compose'
assert_out "compose plugin missing locally: skipped" '1 skipped'
run_lint "$D" --ci compose
assert_code "compose plugin missing under --ci" 1
assert_out "compose plugin missing under --ci: the step fails" '^fail +compose'

rm "$D/docker-compose-fails" "$D/bin/docker"
run_lint "$D" compose
assert_code "no docker locally" 0
assert_out "no docker locally: skipped" '1 skipped'
run_lint "$D" --ci compose
assert_code "no docker under --ci" 1

# ---------------------------------------------------------------------------------------------------------------------
# Line endings

D=$TMP/eol
make_env "$D"
run_lint "$D" eol
assert_code "clean repository" 0
assert_out "clean repository: passed" '1 step, 1 passed'

printf 'untracked\n' >"$D/repo/untracked.txt"
run_lint "$D" eol
assert_code "an untracked file does not matter" 0

printf 'edit\n' >>"$D/repo/README.md"
before=$(git -C "$D/repo" ls-files -s | cksum)
run_lint "$D" eol
assert_code "modified tracked file locally" 0
assert_out "modified tracked file locally: commit-first notice" 'notice: .*commit'
assert_out "modified tracked file locally: skipped" '1 skipped'
run_lint "$D" --ci eol
assert_code "modified tracked file under --ci" 1
assert_out "modified tracked file under --ci: the step fails" '^fail +eol'
after=$(git -C "$D/repo" ls-files -s | cksum)
assert_eq "the real index is unchanged" "$after" "$before"
assert_eq "the real index has nothing staged" "$(git -C "$D/repo" diff --cached --name-only | wc -l | tr -d ' ')" "0"

D=$TMP/crlf
make_env "$D"
rm "$D/repo/.gitattributes"
git -C "$D/repo" rm -q --cached .gitattributes
printf 'a\r\nb\r\n' >"$D/repo/crlf.txt"
commit_all "$D/repo" "commit CRLF before the attributes"
printf '* text=auto eol=lf\n' >"$D/repo/.gitattributes"
commit_all "$D/repo" "set the attributes"
before=$(git -C "$D/repo" ls-files -s | cksum)
run_lint "$D" eol
assert_code "CRLF committed before .gitattributes" 1
assert_out "CRLF committed before .gitattributes: the step fails" '^fail +eol'
after=$(git -C "$D/repo" ls-files -s | cksum)
assert_eq "CRLF case: the real index is unchanged" "$after" "$before"
assert_eq "CRLF case: the temporary index is removed" "$(find "$D/tmp" -type f | wc -l | tr -d ' ')" "0"
run_lint "$D" eol
assert_eq "eol: no temporary file is left after a second run" "$(find "$D/tmp" -type f | wc -l | tr -d ' ')" "0"

# ---------------------------------------------------------------------------------------------------------------------
# link-cycles: the links between the Markdown artifacts of a fixture repository must form no cycle (ADR-0029). The cases
# run the real awk and sort, and run lint.sh only through run_lint, which starts it under `env -i`.

D=$TMP/lc-inline
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md#top).'
commit_all "$D/repo" "two artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: two artifacts through inline links" 1
assert_out "link-cycles: the step fails" '^fail +link-cycles'
assert_out "link-cycles: a cycle of two" '^cycle of 2 artifacts:$'
assert_out "link-cycles: the first link is named with file and line" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: the second link is named with file and line" '^  docs/b\.md -> docs/a\.md: docs/b\.md:3$'
assert_out "link-cycles: the closing line counts the cycles and names the rule" \
  '^link-cycles: 1 cycle\(s\); keep the link that uses what the other artifact owns and drop the one that only ''mentions it \(ADR-0029\)$'
FIRST_REPORT=$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")
run_lint "$D" link-cycles
assert_eq "link-cycles: the same failing fixture gives the same report" \
  "$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")" \
  "$FIRST_REPORT"
assert_eq "link-cycles: the report holds only printable ASCII" \
  "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"

D=$TMP/lc-forms
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}docs/b.md${BT}."
write_md "$D/repo" docs/b.md "Uses the skill ${BT}alpha${BT}."
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'The skill.'
write_md "$D/repo" .claude/skills/alpha/references/r.md 'Back to [a](../../../../docs/a.md).'
commit_all "$D/repo" "three artifacts across three forms, a skill as one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: three artifacts across the three forms" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: a skill directory is one artifact" \
  '^  \.claude/skills/alpha/ -> docs/a\.md: \.claude/skills/alpha/references/r\.md:3$'
assert_out "link-cycles: a code span with a path is a link" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a code span with a skill name is a link" \
  '^  docs/b\.md -> \.claude/skills/alpha/: docs/b\.md:3$'

D=$TMP/lc-skill-path
make_env "$D"
write_md "$D/repo" docs/a.md 'The text names .claude/skills/alpha/SKILL.md without a code span.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path in plain text"
run_lint "$D" link-cycles
assert_code "link-cycles: an occurrence of a skill path in a line is a link" 1
assert_out "link-cycles: the occurrence is named" '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-reference
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: b.md'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
commit_all "$D/repo" "a reference definition"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition closes a cycle" 1
assert_out "link-cycles: the reference definition is named" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'

# Fenced code is not read: the fence rules are those of CommonMark (ADR-0029).
D=$TMP/lc-fence
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A backtick fence with a tilde line and a reference definition inside it:' \
  "${BT}${BT}${BT}markdown" \
  "See [b](b.md) and ${BT}docs/b.md${BT}." \
  '~~~' \
  '[ref]: b.md' \
  "   ${BT}${BT}${BT}" \
  'A tilde fence closed by a longer run, with a shorter run inside it:' \
  '~~~~' \
  'See [b](b.md).' \
  '~~~' \
  'See [b](b.md).' \
  '~~~~~~ ' \
  'No link is left in this file.'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "links inside fenced code blocks"
run_lint "$D" link-cycles
assert_code "link-cycles: a link inside a fenced code block is no link" 0
assert_out "link-cycles: the fenced links are not counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-fence-edges
make_env "$D"
write_md "$D/repo" docs/a.md \
  'The fence below is closed, so the link after it counts:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).' \
  "${BT}${BT}${BT}" \
  'After the fence: [b](b.md).' \
  "${BT}${BT}${BT}x${BT}${BT}${BT} is a code span, not a fence, so this link counts: [b](b.md)." \
  "    ${BT}${BT}${BT}" \
  'An indent of four spaces is no fence, so this link counts too: [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "the lines around a fence"
run_lint "$D" link-cycles
assert_code "link-cycles: the lines around a fenced code block are read" 1
assert_no_out "link-cycles: the link inside the fence is not named" 'docs/a\.md:5'
assert_out "link-cycles: the links after the fence, after a code span and after an indented fence line are named" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:7 docs/a\.md:8 docs/a\.md:10$'

D=$TMP/lc-fence-open
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A fence that never closes runs to the end of the file:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "a fence that never closes"
run_lint "$D" link-cycles
assert_code "link-cycles: an unclosed fence hides the rest of the file" 0

# Link targets are read as in CommonMark: percent escapes, the <...> form, parentheses and titles.
D=$TMP/lc-percent
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](d%20e.md).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written with a percent escape"
run_lint "$D" link-cycles
assert_code "link-cycles: a percent escape resolves to a name with a space" 1
assert_out "link-cycles: the escaped target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'
assert_out "link-cycles: the link back is named" '^  docs/d e\.md -> docs/c\.md: docs/d e\.md:3$'

D=$TMP/lc-angle
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](<d e.md> "a title") and [x](<missing file.md>).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written in angle brackets"
run_lint "$D" link-cycles
assert_code "link-cycles: an angle-bracket target may hold spaces" 1
assert_out "link-cycles: the angle-bracket target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'

D=$TMP/lc-parens
make_env "$D"
write_md "$D/repo" docs/c.md 'See [f](f(1).md), then [g](g\(2\).md "t (x)") and [h](h.md (a title)).'
write_md "$D/repo" "docs/f(1).md" 'Back to [c](c.md).'
write_md "$D/repo" "docs/g(2).md" 'Back to [c](c.md).'
write_md "$D/repo" docs/h.md 'Back to [c](c.md).'
commit_all "$D/repo" "targets with parentheses and titles"
run_lint "$D" link-cycles
assert_code "link-cycles: parentheses and titles in a target" 1
assert_out "link-cycles: a balanced pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/f\(1\)\.md: docs/c\.md:3$'
assert_out "link-cycles: an escaped pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/g\(2\)\.md: docs/c\.md:3$'
assert_out "link-cycles: a title in parentheses ends the target" '^  docs/c\.md -> docs/h\.md: docs/c\.md:3$'

D=$TMP/lc-utf8
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](note%C3%A9.md).'
write_md "$D/repo" $'docs/note\xc3\xa9.md' 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a non-ASCII letter, written with percent escapes"
run_lint "$D" link-cycles
assert_code "link-cycles: percent escapes of a UTF-8 name resolve" 1
assert_out "link-cycles: the escaped UTF-8 target is named" '^  docs/c\.md -> docs/note.*\.md: docs/c\.md:3$'

D=$TMP/lc-malformed
make_env "$D"
write_md "$D/repo" docs/a.md \
  'An unclosed [b](b.md and a space in a bare target [b](b c.md) are no links.' \
  'A broken angle form [b](<b.md) and a stray percent [b](100%.md) are none either.' \
  'A title that never ends [b](b.md "title) is none.'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" "docs/b c.md" 'See [a](a.md).'
commit_all "$D/repo" "link-like text that is no link"
run_lint "$D" link-cycles
assert_code "link-cycles: link-like text that CommonMark does not read as a link" 0

D=$TMP/lc-not-links
make_env "$D"
write_md "$D/repo" docs/a.md \
  'Citations: ADR-0001, UP-0001, D-16, 261214-ssv and 2026-12-14.' \
  "A bare name ${BT}README.md${BT} is no link, and a name without a slash never is." \
  'A URL https://example.invalid/docs/b.md and [a site](https://example.invalid/docs/b.md) are no links.' \
  'An anchor [here](#top), a self link [a](a.md) and a missing file [m](missing.md) are none either.' \
  "Neither are ${BT}docs/missing.md${BT} and ${BT}docs/untracked.md${BT}, nor a glob like ${BT}docs/**/*.md${BT}."
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" README.md 'See [a](docs/a.md).'
write_md "$D/repo" .claude/skills/beta/SKILL.md 'See [r](references/r.md).'
write_md "$D/repo" .claude/skills/beta/references/r.md 'Back to [the skill](../SKILL.md).'
commit_all "$D/repo" "text that is no link"
write_md "$D/repo" docs/untracked.md 'See [a](a.md).'
run_lint "$D" link-cycles
assert_code "link-cycles: nothing counts that is no link" 0
assert_out "link-cycles: the step passes" '^ok +link-cycles'
assert_out "link-cycles: only the two real links are counted" \
  '^link-cycles: 2 dependencies from 2 links between 3 artifacts, no cycle$'

# The summary line counts links and dependencies apart: two links on two lines to one artifact are one dependency, and
# two forms to one artifact on one line are one link.
D=$TMP/lc-counts
make_env "$D"
write_md "$D/repo" docs/a.md "See [b](b.md) and ${BT}docs/b.md${BT} on one line." 'And [b](b.md) again on another.'
write_md "$D/repo" docs/b.md 'No link here.'
commit_all "$D/repo" "two links to one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: two links to one artifact" 0
assert_out "link-cycles: the line counts links and dependencies apart, and the singular is right" \
  '^link-cycles: 1 dependency from 2 links between 2 artifacts, no cycle$'

D=$TMP/lc-records
make_env "$D"
RECORDS='docs/adr/0001-x.md docs/upstream/0001-x.md docs/event-model/x.md .planning/phases/01-x/01-01-PLAN.md
.planning/quick/q/q-PLAN.md .planning/todos/pending/t.md .planning/debug/d.md .planning/spikes/s.md .planning/seeds/s.md
.planning/research/r.md .planning/notes/n.md .planning/RETROSPECTIVE.md .planning/knowledge-reconciliation.md
.planning/v9-MILESTONE-AUDIT.md .planning/REQUIREMENTS.md'
RECORD_LINES=()
for record in $RECORDS; do
  write_md "$D/repo" "$record" 'The reason of a rule is cited here: [a](/docs/a.md).'
  RECORD_LINES+=("A record: \`$record\`.")
done
write_md "$D/repo" docs/a.md "${RECORD_LINES[@]}"
commit_all "$D/repo" "one fixture file per entry of the record class"
run_lint "$D" link-cycles
assert_code "link-cycles: a link out of a record is a citation, for every entry of the record class" 0
assert_out "link-cycles: the records are in the graph as link targets" \
  '^link-cycles: 15 dependencies from 15 links between 16 artifacts, no cycle$'

D=$TMP/lc-ordinary
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}.planning/PROJECT.md${BT} and ${BT}.planning/codebase/STACK.md${BT}."
write_md "$D/repo" .planning/PROJECT.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/codebase/STACK.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: PROJECT.md and the codebase map are ordinary artifacts" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: the link out of PROJECT.md counts" \
  '^  \.planning/PROJECT\.md -> docs/a\.md: \.planning/PROJECT\.md:3$'
assert_out "link-cycles: the link out of the codebase map counts" \
  '^  \.planning/codebase/STACK\.md -> docs/a\.md: \.planning/codebase/STACK\.md:3$'
assert_out "link-cycles: the link into PROJECT.md counts" '^  docs/a\.md -> \.planning/PROJECT\.md: docs/a\.md:3$'
assert_out "link-cycles: the link into the codebase map counts" \
  '^  docs/a\.md -> \.planning/codebase/STACK\.md: docs/a\.md:3$'

D=$TMP/lc-ordinary-more
make_env "$D"
write_md "$D/repo" docs/a.md \
  "Uses ${BT}.planning/ROADMAP.md${BT}, ${BT}.planning/STATE.md${BT} and ${BT}.planning/sub/v1-MILESTONE-AUDIT.md${BT}."
write_md "$D/repo" .planning/ROADMAP.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/STATE.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/sub/v1-MILESTONE-AUDIT.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts, a milestone audit only counts directly under .planning"
run_lint "$D" link-cycles
assert_code "link-cycles: ROADMAP.md, STATE.md and a nested milestone audit are ordinary artifacts" 1
assert_out "link-cycles: a cycle of four" '^cycle of 4 artifacts:$'

D=$TMP/lc-generated
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
sed "s|^Fixture project text\\.\$|Fixture project text, see ${BT}docs/a.md${BT}.|" "$D/repo/.claude/CLAUDE.md" \
  >"$D/claude-md.new"
cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
commit_all "$D/repo" "a reference to docs/a.md inside a generated section"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference inside a generated section is no link" 0
assert_out "link-cycles: only the link into CLAUDE.md is counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-hand
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\nA hand line with %s.\n' "${BT}docs/a.md${BT}" >>"$D/repo/.claude/CLAUDE.md"
HAND_LINE=$(awk '/^A hand line with/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a reference to docs/a.md on a hand-written line"
run_lint "$D" link-cycles
assert_code "link-cycles: the same reference on a hand-written line is a link" 1
assert_out "link-cycles: the line of CLAUDE.md is named" \
  "^  \\.claude/CLAUDE\\.md -> docs/a\\.md: \\.claude/CLAUDE\\.md:$HAND_LINE\$"

D=$TMP/lc-newline
make_env "$D"
write_md "$D/repo" "docs/x"$'\n'"y.md" 'A file name with a newline.'
commit_all "$D/repo" "a Markdown path with a newline"
run_lint "$D" link-cycles
assert_code "link-cycles: a Markdown path with a newline" 1
assert_out "link-cycles: the step says that it cannot read the path" \
  '^link-cycles: a tracked Markdown path holds a newline'

D=$TMP/lc-reference-title
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: <b.md> "A title"' "[other]: c.md 'Another title'"
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
write_md "$D/repo" docs/c.md 'Back to [a](a.md).'
commit_all "$D/repo" "reference definitions with a title"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition with a title" 1
assert_out "link-cycles: a definition in angle brackets with a title is a link" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a bare definition with a title is a link" '^  docs/a\.md -> docs/c\.md: docs/a\.md:4$'

D=$TMP/lc-skill-dot
make_env "$D"
write_md "$D/repo" docs/a.md 'The skill is at .claude/skills/alpha.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path at the end of a sentence"
run_lint "$D" link-cycles
assert_code "link-cycles: a skill path followed by the full stop of its sentence" 1
assert_out "link-cycles: the trailing dot is not part of the skill name" \
  '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-symlink
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
ln -s a.md "$D/repo/docs/b.md"
commit_all "$D/repo" "a symlink named like a Markdown file"
run_lint "$D" link-cycles
assert_code "link-cycles: a symlinked Markdown file is no artifact" 0
assert_out "link-cycles: nothing is read through the symlink" \
  '^link-cycles: 0 dependencies from 0 links between 0 artifacts, no cycle$'

D=$TMP/lc-deleted
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "two artifacts, one deleted from the working tree"
rm "$D/repo/docs/b.md"
run_lint "$D" link-cycles
assert_code "link-cycles: a tracked file that is deleted from the working tree is no artifact" 0

D=$TMP/lc-open-marker
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\n<!-- GSD:extra-start source:fixture -->\nA generated line.\n\nA hand line with %s.\n' "${BT}docs/a.md${BT}" \
  >>"$D/repo/.claude/CLAUDE.md"
OPEN_LINE=$(awk '/^<!-- GSD:extra-start/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a GSD start marker with no end marker"
run_lint "$D" link-cycles
assert_code "link-cycles: a start marker with no end marker" 1
assert_out "link-cycles: the file and line of the open marker are named" \
  "^link-cycles: \\.claude/CLAUDE\\.md:$OPEN_LINE opens a GSD marker that no end marker closes"

# ---------------------------------------------------------------------------------------------------------------------
# GitHub Actions: log groups, annotations and the step summary

D=$TMP/gha
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV="GITHUB_ACTIONS=true GITHUB_STEP_SUMMARY=$D/summary.md GH_TOKEN=job-token" run_lint "$D" --ci
assert_code "GitHub Actions" 1
assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "17"
assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "17"
assert_out "GitHub Actions: a failed step prints an error" '^::error title=lint::typos failed'
assert_eq "GitHub Actions: only the failed step prints an error" "$(grep -c '^::error' <<<"$OUT")" "1"
assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "17"
assert_eq "GitHub Actions: the summary row of the failed step" \
  "$(grep -c '^| typos | failed | [0-9]* |$' "$D/summary.md")" "1"

D=$TMP/plain
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_no_out "outside GitHub Actions: no log groups" '^::group::'

finish
