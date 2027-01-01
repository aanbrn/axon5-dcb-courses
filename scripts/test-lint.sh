#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for the launcher lint.sh, its tool list and the workflow wiring. scripts/lint/harness.sh holds
# the fakes and the fixtures that they share with the tests of the checks under scripts/lint/. The cases prove which
# command every step runs, that GH_TOKEN and GITHUB_TOKEN reach zizmor only (and no tool at all when zizmor is not
# selected), how the script reports a missing tool, what it skips locally and never skips under `--ci`, and that the
# tool list and the workflow wiring match the real `.github/workflows/ci.yml`: the Lint job's two invocations together
# cover every step once, and only the zizmor invocation has the job token. They never run a step on the real
# repository, so the `shell-tests-and-isolation` step of the Lint job (which runs this file) cannot recurse into itself.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/lint/harness.sh"
REAL_ROOT=$(cd "$SCRIPT_DIR/.." && pwd)

# The ids of the steps in CI order.
STEPS='actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping'
STEPS+=' claude-md claude-md-citations settings-schema link-cycles link-anchors eol renovate cooldown compose'
STEPS+=' shell-tests-and-isolation'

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

# install_args: the `install_args` value of the lint job's setup-mise step, on one line, whether the workflow writes it
# on one line or folds it.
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
action_line=$(lint_job | grep -nF -- 'uses: ./.github/actions/setup-mise' | cut -d: -f1)
assert_eq "the Lint job has an install_args value" "$([[ -n $(install_args) ]] && echo yes)" "yes"
assert_eq "the lint tools step comes before the mise action" \
  "$([[ -n $tools_line && $tools_line -lt $action_line ]] && echo yes)" "yes"
assert_eq "the mise action installs exactly the output of the lint tools step" "$(install_args)" \
  "\${{ steps.lint-tools.outputs.tools }}"
# Without this line mise-action would install every tool of mise.toml in each job that calls setup-mise.
assert_eq "setup-mise passes the tools of its caller on to mise-action" \
  "$(sed -n 's/^ *install_args: //p' "$REAL_ROOT/.github/actions/setup-mise/action.yml")" "\${{ inputs.install_args }}"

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
# in a workflow step of its own, between the mise action and the lint runs. The step takes the pin and the package from
# scripts/lib/gsd.sh.
FETCH_NAME='Fetch the pinned GSD for the claude-md check'
fetch_step=$(workflow_step "$FETCH_NAME")
fetch_line=$(lint_job | grep -n -- "- name: $FETCH_NAME" | cut -d: -f1)
mise_line=$(lint_job | grep -nF -- 'uses: ./.github/actions/setup-mise' | cut -d: -f1)
other_line=$(lint_job | grep -n -- '- name: Run the other lint checks' | cut -d: -f1)
assert_eq "the Lint job has the GSD fetch step" "$([[ -n $fetch_step ]] && echo yes)" "yes"
assert_eq "the GSD fetch step comes after the mise action and before the lint checks" \
  "$([[ $mise_line -lt $fetch_line && $fetch_line -lt $other_line ]] && echo yes)" "yes"
assert_eq "the GSD fetch step loads scripts/lib/gsd.sh" \
  "$(grep -c '^          source scripts/lib/gsd\.sh$' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step reads the pin through gsd_read_pin" "$(grep -c 'gsd_read_pin' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step names no pin file, pin pattern or package of its own" \
  "$(grep -c 'governance/gsd-version\|@opengsd\|opengsd-\|\[0-9\]' <<<"$fetch_step")" "0"
assert_eq "the GSD fetch step packs the pinned release without lifecycle scripts" \
  "$(grep -c 'file="[$](npm pack --ignore-scripts .*"[$]{GSD_PACKAGE}@[$]{pin}")"$' <<<"$fetch_step")" "1"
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
  '^typos --isolated --config _typos\.toml --force-exclude \.claude/CLAUDE\.md .*\.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
assert_calls "$D" "all pass: vale" \
  '^vale --no-global --no-skip --config \.vale\.ini \.claude/CLAUDE\.md README\.md docs/a\.md \[token=\]$'
assert_calls "$D" "all pass: node asks the identity of GSD" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity --raw \[token=\]$'
assert_calls "$D" "all pass: node regenerates into a temporary copy" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md --output .*/copy\.md \[token=\]$'
assert_calls "$D" \
  "all pass: renovate-config-validator" '^renovate-config-validator --strict --no-global renovate\.json5 \[token=\]$'
assert_calls "$D" "all pass: docker" '^docker compose config --quiet \[token=\]$'
assert_eq "all pass: both tracked shell tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
assert_out "all pass: summary" '20 steps, 20 passed, 0 failed, 0 skipped, 0 partial'
assert_out "all pass: latin-script" '^ok +latin-script'
assert_out "all pass: claude-md-citations" '^ok +claude-md-citations'
assert_out "all pass: link-cycles" '^ok +link-cycles'
assert_out "all pass: link-anchors" '^ok +link-anchors'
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
    assert_out "CI invocation '$ci_line': link-anchors ran" '^ok +link-anchors'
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
assert_out "--skip zizmor: the summary counts nineteen steps" '19 steps, 19 passed, 0 failed, 0 skipped, 0 partial'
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
  --skip settings-schema --skip link-cycles --skip link-anchors --skip eol --skip renovate --skip cooldown \
  --skip compose --skip shell-tests-and-isolation
assert_code "--skip of every step" 2
assert_eq "usage errors call no tool" "$(called_tools "$D")" ""

# ---------------------------------------------------------------------------------------------------------------------
# --staged: typos and vale over the staged files only, as the pre-commit hook runs them

D=$TMP/staged
make_env "$D"
run_lint "$D" --staged typos vale
assert_code "--staged with nothing staged" 0
assert_eq "--staged with nothing staged: no tool is called" "$(called_tools "$D")" ""
printf 'edit\n' >>"$D/repo/README.md"
printf '# New\n' >"$D/repo/docs/new page.md"
printf 'plain\n' >"$D/repo/notes.txt"
git -C "$D/repo" add README.md 'docs/new page.md' notes.txt
git -C "$D/repo" mv docs/a.md docs/moved.md
git -C "$D/repo" rm -q governance/gsd-version
printf '\n' >>"$D/repo/renovate.json5"
run_lint "$D" --staged typos vale
assert_code "--staged" 0
assert_calls "$D" "--staged: typos gets the staged files, a renamed one included, the deleted and the unstaged not" \
  '^typos --isolated --config _typos\.toml --force-exclude README\.md docs/moved\.md docs/new page\.md notes\.txt \[token=\]$'
assert_calls "$D" "--staged: vale gets the Markdown files among them" \
  '^vale --no-global --no-skip --config \.vale\.ini README\.md docs/moved\.md docs/new page\.md \[token=\]$'
touch "$D/fail-typos"
run_lint "$D" --staged typos vale
assert_code "--staged with a finding" 1
assert_out "--staged with a finding: the summary names the step" 'failed steps: typos$'
run_lint "$D" --staged typos reuse
assert_code "--staged with another step" 2
assert_out "--staged with another step: says which" 'only the steps typos and vale, not reuse'
run_lint "$D" --staged
assert_code "--staged without a step" 2
assert_eq "--staged usage errors call no tool" "$(called_tools "$D")" ""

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
assert_out "typos fails: summary counts" '20 steps, 19 passed, 1 failed'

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
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" actionlint shell-tests-and-isolation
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
# Renovate: the validator never sees a global Renovate config of the machine

D=$TMP/renovate
make_env "$D"
# This fake prints what the real validator would read of a global config and of the log settings.
cat >"$D/bin/renovate-config-validator" <<'FAKE'
#!/usr/bin/env bash
env | sed -n -E 's/^(RENOVATE_[A-Z_]*|ENV_PREFIX|CODESPACES|LOG_[A-Z_]*)=.*/variable \1/p'
printf 'global config: %s\n' "$(cat "$RENOVATE_CONFIG_FILE")"
FAKE
log_settings='LOG_LEVEL=verbose LOG_FILE=x.log LOG_FILE_LEVEL=verbose'
EXTRA_ENV="RENOVATE_CONFIG_FILE=config.js RENOVATE_ALLOWED_ENV=[] ENV_PREFIX=MY_ CODESPACES=true $log_settings" \
  run_lint "$D" renovate
assert_code "renovate: a machine with a global config" 0
assert_eq "renovate: the validator gets no setting of the machine" "$(grep '^variable ' <<<"$OUT")" \
  "variable RENOVATE_CONFIG_FILE"
assert_out "renovate: the global config of the validator is empty" '^global config: \{\}$'

# ---------------------------------------------------------------------------------------------------------------------
# GitHub Actions: log groups, annotations and the step summary

D=$TMP/gha
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV="GITHUB_ACTIONS=true GITHUB_STEP_SUMMARY=$D/summary.md GH_TOKEN=job-token" run_lint "$D" --ci
assert_code "GitHub Actions" 1
assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "20"
assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "20"
assert_out "GitHub Actions: a failed step prints an error" '^::error title=lint::typos failed'
assert_eq "GitHub Actions: only the failed step prints an error" "$(grep -c '^::error' <<<"$OUT")" "1"
assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "20"
assert_eq "GitHub Actions: the summary row of the failed step" \
  "$(grep -c '^| typos | failed | [0-9]* |$' "$D/summary.md")" "1"

D=$TMP/plain
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_no_out "outside GitHub Actions: no log groups" '^::group::'

finish
