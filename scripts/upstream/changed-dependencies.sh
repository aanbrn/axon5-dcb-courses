#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Dependency-update advisory (UPS-04, D-32): when a change moves a pinned version, lists the upstream
# records (docs/upstream/*.md) whose workaround that version might make removable, with their removal
# criteria, in the job summary and as warning annotations. Advisory only: it never fails on a match.
#
# Usage: changed-dependencies.sh <base-sha>
#
# Changed keys, each compared between the base revision and HEAD (so a moved line or a comment change is
# not a change):
#   <key>             a changed, added or removed key of [versions] in gradle/libs.versions.toml
#   <key>             a changed, added or removed key of [tools] in mise.toml (quotes removed)
#   mise              the top-level `min_version` of mise.toml differs, the mise version that CI installs
#   gradle            gradle/wrapper/gradle-wrapper.properties differs
#   java              .java-version differs
#   node              .nvmrc differs
#   action:<o>/<r>    the set of `uses: <o>/<r>@<ref>` lines under .github/workflows/ and .github/actions/ differs for
#                     <o>/<r>
#
# The records come from the Gradle task `exportUpstreamRecords`, which checks the records of the working
# tree and exports those that are not settled. It runs only when a key changed and needs a Java runtime.
# The report names a record of the export when its `product` equals a changed key. Products without a pinned
# key (colima, GSD) never match.
#
# Record text is repository-controlled, so no line of it that this script writes may begin a workflow
# command. In the Markdown summary every line carries a prefix (`### `, `- `, `> `). In the warning
# annotation `%`, CR and LF are escaped (and `:` and `,` in the title property). What Gradle prints reaches
# the job log unchanged, as in every Gradle job: the build runs code of the change, which could print
# anything, and the job holds no secret and no write permission (ADR-0040).
#
# A missing, empty or all-zero base (a new branch, workflow_dispatch) or a base that is not in the
# checkout (a force push) skips the advisory with exit 0. Exit codes: 0 success or skipped, 2 usage
# error, any other a failed git, Gradle or jq command.
set -euo pipefail

# Byte-wise comparison and stable sorting regardless of the caller's locale.
export LC_ALL=C

readonly RECORDS='build/reports/governance/upstream-records.json'

usage() {
  echo "usage: changed-dependencies.sh <base-sha>" >&2
  exit 2
}

# GitHub workflow-command escaping: `data` for the message, `property` additionally for a property value.
# The replacements sit in variables because quoting inside ${var//x/y} differs between bash versions.
escape_data() {
  local value=$1 percent='%' cr=$'\r' lf=$'\n'
  value=${value//$percent/%25}
  value=${value//$cr/%0D}
  value=${value//$lf/%0A}
  printf '%s' "$value"
}

escape_property() {
  local value colon=':' comma=','
  value=$(escape_data "$1")
  value=${value//$colon/%3A}
  value=${value//$comma/%2C}
  printf '%s' "$value"
}

# code_span <text>: the text as a Markdown code span, with backticks replaced so it cannot end the span.
code_span() {
  local value=$1 backtick='`' quote="'"
  value=${value//$backtick/$quote}
  printf '%s%s%s' "$backtick" "$value" "$backtick"
}

# Shared awk helpers: trim, and cut a trailing `# comment` that sits outside quotes.
AWK_LIB=''
read -r -d '' AWK_LIB <<'AWK' || true
function trim(s) {
  sub(/^[[:space:]]+/, "", s)
  sub(/[[:space:]]+$/, "", s)
  return s
}
function strip_comment(s,    i, c, q) {
  q = ""
  for (i = 1; i <= length(s); i++) {
    c = substr(s, i, 1)
    if (q == "") {
      if (c == "\"" || c == "\047") {
        q = c
      } else if (c == "#") {
        return trim(substr(s, 1, i - 1))
      }
    } else if (c == q) {
      q = ""
    }
  }
  return trim(s)
}
AWK
readonly AWK_LIB

# Prints `<tag> TAB <key> TAB <value>` for every `key = value` line inside [<section>] of a TOML file. An empty
# section name selects the top-level lines before the first table header.
AWK_TOML=''
read -r -d '' AWK_TOML <<'AWK' || true
BEGIN { in_section = (section == "") }
{
  sub(/\r$/, "")
  line = strip_comment($0)
}
line == "" { next }
line ~ /^\[/ {
  in_section = (line == "[" section "]")
  next
}
!in_section { next }
{
  first = substr(line, 1, 1)
  if (first == "\"" || first == "\047") {
    rest = substr(line, 2)
    end = index(rest, first)
    if (end == 0) next
    key = substr(rest, 1, end - 1)
    after = trim(substr(rest, end + 1))
    if (substr(after, 1, 1) != "=") next
    value = trim(substr(after, 2))
  } else {
    eq = index(line, "=")
    if (eq == 0) next
    key = trim(substr(line, 1, eq - 1))
    value = trim(substr(line, eq + 1))
  }
  gsub(/\t/, " ", value)
  print tag "\t" key "\t" value
}
AWK
readonly AWK_TOML

# Reads tagged pairs (B before, H after) and prints every key that is added, removed or has another value.
AWK_PAIR_DIFF=''
read -r -d '' AWK_PAIR_DIFF <<'AWK' || true
$1 == "B" { before[$2] = $3; seen[$2] = 1 }
$1 == "H" { after[$2] = $3; seen[$2] = 1 }
END {
  for (key in seen) {
    if (!(key in before) || !(key in after) || before[key] != after[key]) print key
  }
}
AWK
readonly AWK_PAIR_DIFF

# Prints `<owner>/<repo>@<ref>` for every remote `uses:` line of a workflow file.
AWK_USES=''
read -r -d '' AWK_USES <<'AWK' || true
{
  sub(/\r$/, "")
  if (!match($0, /^[[:space:]]*(-[[:space:]]+)?uses:[[:space:]]*/)) next
  rest = substr($0, RLENGTH + 1)
  sub(/^["\047]/, "", rest)
  at = index(rest, "@")
  if (at == 0) next
  path = substr(rest, 1, at - 1)
  ref = substr(rest, at + 1)
  sub(/["\047#[:space:]].*$/, "", ref)
  if (path ~ /^\./ || path ~ /^docker:/) next
  if (split(path, parts, "/") < 2) next
  print parts[1] "/" parts[2] "@" ref
}
AWK
readonly AWK_USES

# file_at <rev> <path>: the content of the file at the revision, or nothing when the revision has no such file. A read
# that fails is a failure.
file_at() {
  local listed
  listed=$(git ls-tree --name-only "$1" -- "$2") || return
  [[ -z $listed ]] || git show "$1:$2"
}

# tagged_pairs <tag> <rev> <path> <section>: the key/value pairs of one TOML section at one revision.
tagged_pairs() {
  file_at "$2" "$3" |
    awk -v tag="$1" -v section="$4" "${AWK_LIB}
${AWK_TOML}"
}

# toml_changed <path> <section>: the keys of the section that differ between base and head.
toml_changed() {
  {
    tagged_pairs B "$BASE_SHA" "$1" "$2" &&
      tagged_pairs H "$HEAD_SHA" "$1" "$2"
  } | awk -F '\t' "${AWK_PAIR_DIFF}"
}

# single_value_changed: `gradle`, `java` or `node` for every file of one version that differs between base and head.
single_value_changed() {
  git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- gradle/wrapper/gradle-wrapper.properties .java-version .nvmrc |
    sed -e 's|^gradle/.*|gradle|' -e 's|^\.java-version$|java|' -e 's|^\.nvmrc$|node|'
}

# workflow_uses <rev>: every remote `uses:` reference of the workflows and the local actions at the revision.
workflow_uses() {
  local path
  git ls-tree -r --name-only "$1" -- .github/workflows .github/actions | while IFS= read -r path; do
    case "$path" in
    *.yml | *.yaml) git show "$1:$path" | awk "${AWK_USES}" ;;
    *) ;;
    esac
  done
}

# action_changed: `action:<owner>/<repo>` for every action whose set of pinned references differs.
action_changed() {
  {
    workflow_uses "$BASE_SHA" | sort -u | sed 's/^/B\t/'
    workflow_uses "$HEAD_SHA" | sort -u | sed 's/^/H\t/'
  } | awk -F '\t' '
    $1 == "B" { before[$2] = 1; seen[$2] = 1 }
    $1 == "H" { after[$2] = 1; seen[$2] = 1 }
    END {
      for (pin in seen) {
        if (!(pin in before) || !(pin in after)) {
          split(pin, parts, "@")
          print "action:" parts[1]
        }
      }
    }'
}

# The changed keys, one per line. Call it as a plain command and not inside `$(...)`, where bash drops `set -e` and a
# failed read would be lost.
collect_changed_keys() {
  local top_level
  toml_changed gradle/libs.versions.toml versions
  toml_changed mise.toml tools
  top_level=$(toml_changed mise.toml '')
  if grep -Fxq min_version <<<"$top_level"; then echo mise; fi
  single_value_changed
  action_changed
}

# --- arguments ----------------------------------------------------------------------------------

[[ $# -eq 1 ]] || usage
BASE=$1
[[ $BASE != -* ]] || usage

REPO_ROOT=$(git rev-parse --show-toplevel)
cd "$REPO_ROOT"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
REPORT="$TMP/report.md"
WARNINGS="$TMP/warnings.txt"
: >"$REPORT"
: >"$WARNINGS"

# Appends the Markdown report to the job summary, or prints it when there is none, then prints the
# warning annotations. Every exit path goes through here.
finish() {
  if [[ -n ${GITHUB_STEP_SUMMARY:-} ]]; then
    cat "$REPORT" >>"$GITHUB_STEP_SUMMARY"
  else
    cat "$REPORT"
  fi
  cat "$WARNINGS"
  exit 0
}

# A one-line status for the job log; without a summary file the report itself goes to standard output.
say() {
  if [[ -n ${GITHUB_STEP_SUMMARY:-} ]]; then
    echo "$1"
  fi
}

skip() {
  printf '## Upstream records advisory\n\n%s\n' "$1" >>"$REPORT"
  say "$1"
  finish
}

if [[ -z $BASE || $BASE =~ ^0+$ ]]; then
  skip "No base commit; upstream advisory skipped."
fi
BASE_SHA=$(git rev-parse --verify --quiet "${BASE}^{commit}") ||
  skip "Base commit is not available in this checkout; upstream advisory skipped."
HEAD_SHA=$(git rev-parse --verify 'HEAD^{commit}')

# --- changed keys -------------------------------------------------------------------------------

collect_changed_keys >"$TMP/collected-keys.txt"
sort -u "$TMP/collected-keys.txt" >"$TMP/changed-keys.txt"

{
  printf '## Upstream records advisory\n\n'
  if [[ ! -s $TMP/changed-keys.txt ]]; then
    printf 'No dependency version changed.\n\n'
  else
    keys=''
    while IFS= read -r key; do
      keys+="$(code_span "$key"), "
    done <"$TMP/changed-keys.txt"
    printf 'Changed keys: %s\n\n' "${keys%, }"
  fi
} >>"$REPORT"

# --- records ------------------------------------------------------------------------------------

# One JSON object per matching record, on one line each. An export that is empty or lacks a value is an
# error and never "no match".
: >"$TMP/matches.jsonl"
if [[ -s $TMP/changed-keys.txt ]]; then
  ./gradlew exportUpstreamRecords --console=plain >&2
  jq -nc --rawfile changed "$TMP/changed-keys.txt" '
    ($changed | split("\n")) as $keys
    | input[]
    | if [.id, .title, .product, .status, .path, .removalCriteria] | all(type == "string" and . != "") then .
      else error("a record of the export lacks a value") end
    | select(.product | IN($keys[]))' "$RECORDS" >"$TMP/matches.jsonl"
fi

matched=0
while IFS= read -r record; do
  id=$(jq -r .id <<<"$record")
  title=$(jq -r .title <<<"$record")
  record_path=$(jq -r .path <<<"$record")
  matched=$((matched + 1))
  {
    printf '### %s: %s\n\n' "$id" "$title"
    printf -- '- Product: %s\n' "$(code_span "$(jq -r .product <<<"$record")")"
    printf -- '- Status: %s\n' "$(code_span "$(jq -r .status <<<"$record")")"
    printf -- '- Record: %s\n\n' "$(code_span "$record_path")"
    printf 'Removal criteria:\n\n'
    jq -r '.removalCriteria | split("\n")[] | "> \(.)"' <<<"$record"
    printf '\n'
  } >>"$REPORT"
  printf '::warning title=%s::%s\n' \
    "$(escape_property "Upstream record ${id}")" \
    "$(escape_data "${title} — check the removal criteria in ${record_path}")" >>"$WARNINGS"
done <"$TMP/matches.jsonl"

if [[ $matched -eq 0 ]]; then
  printf 'No upstream records affected.\n' >>"$REPORT"
  say "No upstream records affected."
else
  say "${matched} upstream record(s) affected; see the summary for their removal criteria."
fi
finish
