#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Decides whether the `functional-test` job of .github/workflows/ci.yml must run the build-logic TestKit suite
# (`./gradlew :build-logic:functionalTestLanes`), and writes `skip=true` or `skip=false` to GITHUB_OUTPUT. The later
# steps of the job run on `skip != 'true'`, so only a proven skip skips anything.
#
# Why. The suite took about 14 minutes while it ran serially, the longest job of the workflow, and it still costs
# minutes in four lanes, while most pull requests (documentation, upstream records, domain code) change nothing it
# reads. The job still has to end with `success`: the required `ci-success` context counts a job that was skipped as a
# whole as a failure (docs/adr/0001-workflow-permissions-and-required-checks.md), so the skip happens step by step
# inside a job that always runs. docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md records the decision,
# the parallel suite and the mise comparison.
#
# The base. For a `pull_request` event actions/checkout checks out a merge commit of the pull request into its base
# branch. Its first parent is that base, and `fetch-depth: 2` is enough to have both parents. Comparing HEAD with its
# first parent compares exactly the tree the job would test with the base it merges into. The event's base SHA would
# need deeper history and can lag behind the merge ref. The `main` ruleset requires an up-to-date branch, so that base is
# the tip of main, whose push run executed the full suite on the same inputs.
#
# The inputs, in three groups, derived from what the suite reads:
#   1. The suite and the build that compiles and runs it. Most fixtures load build-logic from the jar its own build
#      produces, and that build reads the version catalog through its settings, while a few fixtures include the real
#      build-logic directory, so the group is unchanged. Gradle's wrapper, daemon JVM, properties and settings decide
#      how that build runs.
#   2. The repository files the functional-test tasks of build-logic/build.gradle.kts declare as inputs, which are the
#      files the fixtures copy (GradleFixture.copyFromRepo) or read. scripts/ci is a directory input because the mirror
#      init script lives there and the job runs the other scripts of that directory.
#   3. The environment of the job itself: the workflow, the local maven-central-mirror action, and every mise
#      configuration, lock and rc location that mise reads at the root, which decide the shfmt and taplo the job
#      installs. governance/governed-paths.txt lists these locations. Node.js and the JDK come from .nvmrc and
#      .java-version (groups 2 and 1). Of mise.toml and mise.lock the job reads only `min_version`, `[settings]`,
#      `[env]` and the entries of the two tools it installs, so a change of either file counts only when it changes more
#      than the `[tools]` entries of other tools (below). .mise/locks holds the sidecar lock files of npm and pipx tools
#      the job never installs and is no input.
#
# The mise comparison. For each of mise.toml and mise.lock that the merge changes, the script writes the base and head
# versions to a temporary directory and compares them with `python3 -I` and the standard library's tomllib, after
# dropping from the top-level `tools` table every entry of a tool not in JOB_TOOLS. taplo cannot do it, because the
# runner image does not ship it and mise-action installs it only after this step; `-I` keeps a module planted in the
# checkout (a `tomllib.py`, say) off the import path. Fail-safe rule: a file that either parent lacks, TOML that does
# not parse, a missing python3 and any other failure of the comparison count the file as a changed input. The
# comparison prints nothing; a file that does not count is listed with the other changed files, plus one fixed line.
# Deliberately not inputs: the root build.gradle.kts and the module build scripts (the fixtures never read them and
# every other Gradle job configures them), documentation, and the other workflows.
# Maintenance rule: a fixture that reads a new repository file declares it as a `functionalTest` input (the task needs
# that to stay cacheable), and scripts/ci/test-functional-test-inputs.sh then fails until the file is listed here.
#
# What it never does: skip on an event other than `pull_request`, skip when HEAD is not a merge commit with both
# parents present, print a file name or an entry of the governed list outside a `::stop-commands::` block under Actions
# (it is text a pull request author controls and could look like a workflow command), or write anything but `skip=true`
# or `skip=false` to GITHUB_OUTPUT. A git failure or a governed list that it cannot use fails the step, which fails the
# job and never skips the suite.
#
# Usage: functional-test-inputs.sh   (no arguments; run inside the checkout, it acts on the repository of the current
#                                     directory)
#
# Environment:
#   GITHUB_EVENT_NAME  the event; anything but `pull_request` (unset included) runs the suite
#   GITHUB_OUTPUT      the file that receives `skip=true` or `skip=false`; nothing is written when it is empty
#   GITHUB_ACTIONS     when `true`, the decision also prints annotations and the listings sit in a stop-commands block
#
# Exit codes: 0 for every decision; 2 for a usage error; any other status is a failed git command or an unusable
# governed list.
set -euo pipefail

# The grammar of the governed list asks for byte-wise comparison.
export LC_ALL=C

SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../governance/governed-paths.sh"

# Git pathspecs: files, or directories whose whole content counts.
INPUTS=(
  # 1. The suite and the build that compiles and runs it.
  build-logic
  settings.gradle.kts
  gradle.properties
  gradle/libs.versions.toml
  gradle/wrapper
  gradlew
  gradle/gradle-daemon-jvm.properties
  .java-version

  # 2. The repository files the `functionalTest` task declares as inputs, which the fixtures copy or read.
  config
  .qodana
  qodana.yaml
  platform/build.gradle.kts
  governance/dependency-licences.json
  NOTICE
  .prettierrc.yaml
  .taplo.toml
  .editorconfig
  .nvmrc
  renovate.json5
  scripts/ci
  scripts/governance/governed-paths.sh

  # 3. The environment of the job: the workflow, its local action and, added below, the mise locations.
  .github/workflows/ci.yml
  .github/actions/maven-central-mirror
)

# The tools the job installs: equal to the `install_args` of the mise-action step of the functional-test job in
# .github/workflows/ci.yml (scripts/ci/test-functional-test-inputs.sh guards that), and the only `[tools]` entries of
# mise.toml and mise.lock that count.
readonly JOB_TOOLS=(aqua:mvdan/sh aqua:tamasfe/taplo)

# The comparison of two versions of mise.toml or mise.lock, run as `python3 -I -c` with the base file, the head file
# and the job tools as arguments. It parses both with the standard library's tomllib, keeps of the top-level `tools`
# table only the job tools (an empty table counts as none), and exits 0 only when the two documents are then equal. A
# parse error or a `tools` value that is not a table ends it with another status.
readonly TOML_COMPARE='
import sys, tomllib

def load(path):
    with open(path, "rb") as stream:
        document = tomllib.load(stream)
    tools = document.pop("tools", {})
    if not isinstance(tools, dict):
        raise SystemExit(3)
    kept = {name: entry for name, entry in tools.items() if name in sys.argv[3:]}
    if kept:
        document["tools"] = kept
    return document

sys.exit(0 if load(sys.argv[1]) == load(sys.argv[2]) else 1)
'

usage() {
  echo "usage: functional-test-inputs.sh" >&2
  exit 2
}

[[ $# -eq 0 ]] || usage

actions=false
if [[ ${GITHUB_ACTIONS:-} == true ]]; then
  actions=true
fi

# decide <run|skip>: records the decision in GITHUB_OUTPUT, when there is one, and ends the script.
decide() {
  if [[ -n ${GITHUB_OUTPUT:-} ]]; then
    if [[ $1 == skip ]]; then
      echo 'skip=true' >>"$GITHUB_OUTPUT"
    else
      echo 'skip=false' >>"$GITHUB_OUTPUT"
    fi
  fi
  exit 0
}

# print_files <names>: one name per line, indented. Under Actions the listing sits between a stop-commands line and the
# line that resumes commands, whose token is random, so no name can end the block or start a command.
print_files() {
  local token='' name
  if [[ -z $1 ]]; then
    return 0
  fi
  if [[ $actions == true ]]; then
    token=$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')
    echo "::stop-commands::$token"
  fi
  while IFS= read -r name; do
    printf '  %s\n' "$name"
  done <<<"$1"
  if [[ -n $token ]]; then
    echo "::$token::"
  fi
}

# The mise locations are the entries of the governed list that have mise in their name, and .tool-versions. An entry
# that names a file, or a directory with `/**`, becomes a pathspec. Any other `**`, which a literal pathspec cannot
# match, stops the script, and so does an entry that starts with `/` or has a `..` segment, which git can reject with a
# line of its own that quotes the entry. mise.toml and mise.lock are compared apart (see JOB_TOOLS).
governed=$(governed_globs "$SCRIPT_DIR/../../governance/governed-paths.txt")
if [[ -z $governed ]]; then
  echo "functional-test-inputs: governed-paths.sh gave no answer" >&2
  exit 1
fi
while IFS= read -r entry; do
  case $entry in
  mise.toml | mise.lock | '.mise/locks/**') ;;
  *mise* | .tool-versions)
    if [[ ${entry%'/**'} == *'**'* || $entry == /* || /$entry/ == */../* ]]; then
      echo "functional-test-inputs: a mise entry of the governed list is not a file, or a directory with /**, on a" \
        "relative path without '..':" >&2
      print_files "$entry" >&2
      exit 1
    fi
    INPUTS+=("${entry%'/**'}")
    ;;
  esac
done <<<"$governed"
readonly INPUTS

cd "$(git rev-parse --show-toplevel)"

event=${GITHUB_EVENT_NAME:-}
if [[ $event != pull_request ]]; then
  echo "functional-test-inputs: running the suite: the '${event:-<unset>}' event always runs it"
  decide run
fi

read -r -a commit_line <<<"$(git rev-list --parents -n 1 HEAD)"
parents=$((${#commit_line[@]} - 1))
if [[ $parents -ne 2 ]]; then
  echo "functional-test-inputs: running the suite: HEAD has $parents parent(s) in this checkout, not the two of a pull" \
    "request's merge commit, so the change cannot be compared with its base"
  if [[ $actions == true ]]; then
    echo "::warning title=Functional tests not filtered::The checkout does not hold both parents of a pull request's" \
      "merge commit, so the build-logic TestKit suite runs in full."
  fi
  decide run
fi

# Literal pathspecs turn glob characters off, --no-renames makes a file moved out of an input directory count as a
# deletion there, and forced path quoting keeps every name on one line.
diff_names=(git --literal-pathspecs -c core.quotePath=true diff --no-renames --name-only HEAD^1 HEAD)
changed=$("${diff_names[@]}")
changed_inputs=$("${diff_names[@]}" -- "${INPUTS[@]}")
changed_count=$(grep -c . <<<"$changed" || true)

# compare_mise_file <file>: sets mise_counts to `true` when the merge's change of the file counts as an input, which is
# when either parent lacks the file or the comparison does not prove that only entries of other tools changed, and to
# `false` otherwise. A failing `git show` fails the step.
work=''
mise_counts=true
compare_mise_file() {
  local status=0
  mise_counts=true
  git cat-file -e "HEAD^1:$1" 2>/dev/null || return 0
  git cat-file -e "HEAD:$1" 2>/dev/null || return 0
  if [[ -z $work ]]; then
    work=$(mktemp -d)
    trap 'rm -rf "$work"' EXIT
  fi
  git show "HEAD^1:$1" >"$work/base.toml"
  git show "HEAD:$1" >"$work/head.toml"
  python3 -I -c "$TOML_COMPARE" "$work/base.toml" "$work/head.toml" "${JOB_TOOLS[@]}" >/dev/null 2>&1 || status=$?
  if [[ $status -eq 0 ]]; then
    mise_counts=false
  fi
}

other_tools_only=false
for mise_file in mise.toml mise.lock; do
  grep -Fxq -- "$mise_file" <<<"$changed" || continue
  compare_mise_file "$mise_file"
  if [[ $mise_counts == true ]]; then
    changed_inputs=$(printf '%s\n%s' "$changed_inputs" "$mise_file" | grep . || true)
  else
    other_tools_only=true
  fi
done
input_count=$(grep -c . <<<"$changed_inputs" || true)

# A fixed line: nothing from the files reaches the output.
report_other_tools() {
  if [[ $other_tools_only == true ]]; then
    echo "functional-test-inputs: mise.toml or mise.lock changed only in entries of tools the job does not install"
  fi
}

if [[ $input_count -gt 0 ]]; then
  echo "functional-test-inputs: running the suite: $input_count of the $changed_count changed files are inputs of it:"
  print_files "$changed_inputs"
  report_other_tools
  decide run
fi

echo "functional-test-inputs: skipping the suite: none of the $changed_count changed files is an input of it:"
print_files "$changed"
report_other_tools
if [[ $actions == true ]]; then
  echo "::notice title=Functional tests skipped::No file this pull request changes is an input of the build-logic" \
    "TestKit suite; see scripts/ci/functional-test-inputs.sh."
fi
decide skip
