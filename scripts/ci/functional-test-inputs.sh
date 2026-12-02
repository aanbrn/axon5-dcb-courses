#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Decides whether the `functional-test` job of .github/workflows/ci.yml must run the build-logic TestKit suite
# (`./gradlew :build-logic:functionalTest`), and writes `skip=true` or `skip=false` to GITHUB_OUTPUT. The later steps of
# the job run on `skip != 'true'`, so only a proven skip skips anything.
#
# Why. The suite took about 14 minutes while it ran serially, the longest job of the workflow, and it still costs
# minutes in four forks, while most pull requests (documentation, upstream records, domain code) change nothing it
# reads. The job still has to end with `success`: the required `ci-success` context counts a job that was skipped as a
# whole as a failure (docs/adr/0001-workflow-permissions-and-required-checks.md), so the skip happens step by step
# inside a job that always runs. docs/adr/0010-test-levels-as-jvm-test-suites.md records the decision (amendment of
# 2026-12-01) and the four forks (amendment of 2026-12-02).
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
#   2. The repository files the `functionalTest` task of build-logic/build.gradle.kts declares as inputs, which are the
#      files the fixtures copy (GradleFixture.copyFromRepo) or read. scripts/ci is a directory input because the mirror
#      init script lives there and the job runs the other scripts of that directory.
#   3. The environment of the job itself: the workflow, the local maven-central-mirror action, and every mise
#      configuration, lock and rc location that mise reads at the root, which decide the shfmt and taplo the job
#      installs. Node.js and the JDK come from .nvmrc and .java-version (groups 2 and 1).
# Deliberately not inputs: the root build.gradle.kts and the module build scripts (the fixtures never read them and
# every other Gradle job configures them), documentation, and the other workflows.
# Maintenance rule: a fixture that reads a new repository file declares it as a `functionalTest` input (the task needs
# that to stay cacheable), and scripts/ci/test-functional-test-inputs.sh then fails until the file is listed here.
#
# What it never does: skip on an event other than `pull_request`, skip when HEAD is not a merge commit with both
# parents present, print file names outside a `::stop-commands::` block under Actions (a changed file name is text a
# pull request author controls and could look like a workflow command), or write anything but `skip=true` or
# `skip=false` to GITHUB_OUTPUT. A git failure fails the step, which fails the job and never skips the suite.
#
# Usage: functional-test-inputs.sh   (no arguments; run inside the checkout, it acts on the repository of the current
#                                     directory)
#
# Environment:
#   GITHUB_EVENT_NAME  the event; anything but `pull_request` (unset included) runs the suite
#   GITHUB_OUTPUT      the file that receives `skip=true` or `skip=false`; nothing is written when it is empty
#   GITHUB_ACTIONS     when `true`, the decision also prints annotations and the listings sit in a stop-commands block
#
# Exit codes: 0 for every decision; 2 for a usage error; any other status is a failed git command.
set -euo pipefail

# Git pathspecs: files, or directories whose whole content counts.
readonly INPUTS=(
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

  # 3. The environment of the job: the workflow, its local action and the mise configuration, lock and rc files.
  .github/workflows/ci.yml
  .github/actions/maven-central-mirror
  mise.toml
  mise.lock
  .mise
  .mise.toml
  mise.local.toml
  .mise.local.toml
  mise
  .config/mise.toml
  .config/mise.local.toml
  .config/mise
  .tool-versions
  .miserc.toml
  .miserc.local.toml
  .config/miserc.toml
)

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
input_count=$(grep -c . <<<"$changed_inputs" || true)

if [[ $input_count -gt 0 ]]; then
  echo "functional-test-inputs: running the suite: $input_count of the $changed_count changed files are inputs of it:"
  print_files "$changed_inputs"
  decide run
fi

echo "functional-test-inputs: skipping the suite: none of the $changed_count changed files is an input of it:"
print_files "$changed"
if [[ $actions == true ]]; then
  echo "::notice title=Functional tests skipped::No file this pull request changes is an input of the build-logic" \
    "TestKit suite; see scripts/ci/functional-test-inputs.sh."
fi
decide skip
