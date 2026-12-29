#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the latin-script step. The cases run the real rg and jq, because the verdict of that step is theirs.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# Latin script: the step runs the real rg and jq. Every letter outside ASCII is written as a printf octal escape, so this
# file holds none and needs no allowlist entry: U+0416 is \320\226, U+03C3 is \317\203, U+65E5 is \346\227\245, U+00E9 is
# \303\251, U+00DF is \303\237, U+00B5 is \302\265, U+2139 is \342\204\271, U+2014 is \342\200\224 and the combining
# acute U+0301 is \314\201.

D=$TMP/latin
make_env "$D"
printf '# Mixed\nName: \320\226a\na \317\203 \346\227\245\n' >"$D/repo/docs/mixed.md"
commit_all "$D/repo" "mixed script fixture"
run_lint "$D" latin-script
assert_code "latin-script: letters outside the Latin script" 1
assert_out "latin-script: the step fails" '^fail +latin-script'
assert_out "latin-script: a Cyrillic letter, column in characters" '^docs/mixed\.md:2:7: U\+0416$'
assert_out "latin-script: a Greek letter" '^docs/mixed\.md:3:3: U\+03C3$'
assert_out "latin-script: a Han character after a Greek letter, column 5 and not the byte offset" \
  '^docs/mixed\.md:3:5: U\+65E5$'
assert_eq "latin-script: three findings and no other line of the file" "$(grep -c '^docs/' <<<"$OUT")" "3"
assert_out "latin-script: the hint names the allowlist" 'governance/latin-script-allowlist\.txt'
assert_out "latin-script: the hint gives the English rewrite before the allowlist" \
  '^hint: .*translate the text.*latin-script-allowlist\.txt'
assert_no_out "latin-script: the hint holds no pointer to a page" '^hint: .*docs/'
assert_eq "latin-script: the output is ASCII only" "$(env LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"
run_lint "$D" --ci latin-script
assert_code "latin-script under --ci" 1
assert_eq "latin-script under --ci: the same three findings" \
  "$(grep -c '^docs/mixed\.md:[0-9]*:[0-9]*: U+' <<<"$OUT")" "3"
printf -- '--max-count=1\n' >"$D/rgrc"
EXTRA_ENV="RIPGREP_CONFIG_PATH=$D/rgrc" run_lint "$D" latin-script
assert_code "latin-script with a ripgrep config of the developer" 1
assert_eq "latin-script: a personal ripgrep config changes nothing" \
  "$(grep -c '^docs/mixed\.md:[0-9]*:[0-9]*: U+' <<<"$OUT")" "3"

# write_allowlist: the allowlist of the case in $D, one line per argument.
write_allowlist() {
  mkdir -p "$D/repo/governance"
  printf '%s\n' "$@" >"$D/repo/governance/latin-script-allowlist.txt"
}

write_allowlist "# U+0416 and U+03C3 are test data of the fixture" "" "docs/mixed.md U+0416 U+03C3"
run_lint "$D" latin-script
assert_code "latin-script allowlist: two of three code points listed" 1
assert_out "latin-script allowlist: the unlisted letter is reported" '^docs/mixed\.md:3:5: U\+65E5$'
assert_no_out "latin-script allowlist: the listed letters are not reported" 'U\+(0416|03C3)$'
printf '\320\226\n' >"$D/repo/docs/other.md"
commit_all "$D/repo" "a second file with the same letter"
run_lint "$D" latin-script
assert_out "latin-script allowlist: an entry covers its own file only" '^docs/other\.md:1:1: U\+0416$'
git -C "$D/repo" rm -q docs/other.md
commit_all "$D/repo" "remove the second file"
write_allowlist "docs/mixed.md"$'\t'"U+0416  U+03C3   U+65E5"
run_lint "$D" latin-script
assert_code "latin-script allowlist: every code point listed, tabs and repeated spaces between them" 0
assert_out "latin-script allowlist: the step passes" '^ok +latin-script'

write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5" "docs/gone.md U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: an entry for a file that is not tracked" 1
assert_out "latin-script allowlist: stale entry, the file is gone" \
  '^governance/latin-script-allowlist\.txt:2: .*stale entry: docs/gone\.md is not a tracked text file'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+0436"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a code point the file does not hold" 1
assert_out "latin-script allowlist: stale entry, the code point is absent" \
  '^governance/latin-script-allowlist\.txt:1: .*stale entry: docs/mixed\.md no longer holds U\+0436'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+0041"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a Latin letter listed" 1
assert_out "latin-script allowlist: U+0041 is not flagged by the step" \
  '^governance/latin-script-allowlist\.txt:1: .*U\+0041 is not a letter the step flags'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+00B5"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a Common letter listed" 1
assert_out "latin-script allowlist: U+00B5 is not flagged by the step" \
  '^governance/latin-script-allowlist\.txt:1: .*U\+00B5 is not a letter the step flags'
for malformed in "docs/mixed.md U+41G" "docs/mixed.md" "docs/mixed.md U+D800"; do
  write_allowlist "$malformed"
  run_lint "$D" latin-script
  assert_code "latin-script allowlist: malformed line '$malformed'" 1
  assert_out "latin-script allowlist: malformed line '$malformed' is named" \
    '^governance/latin-script-allowlist\.txt:1: .*malformed line'
done
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5" "docs/mixed.md U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a path listed twice" 1
assert_out "latin-script allowlist: the second line names the first" \
  '^governance/latin-script-allowlist\.txt:2: .*docs/mixed\.md is listed twice \(first on line 1\)'

D=$TMP/latin-ok
make_env "$D"
mkdir -p "$D/repo/assets"
printf '\303\251 \303\237 \302\265 \342\204\271 \342\200\224 e\314\201\n' >"$D/repo/docs/latin.md"
printf '\000\320\226\n' >"$D/repo/assets/blob.bin"
commit_all "$D/repo" "passing fixtures"
printf '\320\226\n' >"$D/repo/docs/untracked.md"
run_lint "$D" latin-script
assert_code "latin-script: Latin letters, Common letters, a binary and an untracked file" 0
assert_out "latin-script: the step passes" '^ok +latin-script'
write_allowlist "assets/blob.bin U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: an entry for a binary file" 1
assert_out "latin-script allowlist: a binary file is not a text file" \
  '^governance/latin-script-allowlist\.txt:1: .*stale entry: assets/blob\.bin is not a tracked text file'

D=$TMP/latin-space
make_env "$D"
printf '\320\226\n' >"$D/repo/docs/with space.md"
commit_all "$D/repo" "a name with a space"
run_lint "$D" latin-script
assert_code "latin-script: a file name with a space" 1
assert_out "latin-script: the path survives the space" '^docs/with space\.md:1:1: U\+0416$'

D=$TMP/latin-utf8
make_env "$D"
printf 'ok \377\n\320\226\n' >"$D/repo/docs/bad.txt"
commit_all "$D/repo" "a file that is not valid UTF-8"
run_lint "$D" latin-script
assert_code "latin-script: a file that is not valid UTF-8" 1
assert_out "latin-script: the first ill-formed line is named" \
  '^docs/bad\.txt:1: not valid UTF-8, so its letters cannot be read$'
assert_no_out "latin-script: the letters of that file are not read" '^docs/bad\.txt:2:'

D=$TMP/latin-path
make_env "$D"
printf 'ascii\n' >"$D/repo/docs/"$'\320\226'".md"
commit_all "$D/repo" "a file name in another script"
run_lint "$D" latin-script
assert_code "latin-script: a file name in another script" 1
assert_out "latin-script: the path is escaped and its letter named" '^docs/<U\+0416>\.md: the path holds U\+0416$'
assert_eq "latin-script: the output is ASCII only" "$(env LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"

D=$TMP/latin-tools
make_env "$D"
mkdir "$D/sysbin-without-rg-and-jq"
for tool_path in "$SYSBIN"/*; do
  case ${tool_path##*/} in
  rg | jq) ;;
  *) ln -s "$(readlink "$tool_path")" "$D/sysbin-without-rg-and-jq/${tool_path##*/}" ;;
  esac
done
EXTRA_ENV="PATH=$D/bin:$D/sysbin-without-rg-and-jq" run_lint "$D" latin-script
assert_code "latin-script without rg and jq" 1
assert_out "latin-script without rg and jq: names both tools" 'missing tool\(s\) for the selected steps: rg jq'
assert_out "latin-script without rg and jq: names the fix" 'mise install'
assert_no_out "latin-script without rg and jq: no step ran" '==> latin-script'

D=$TMP/latin-usage
run_check_script "$D" "$SCRIPT_DIR/lint/latin-script.sh"
assert_code "latin-script.sh: no work directory is a usage error" 2
assert_out "latin-script.sh: no work directory is a usage error" '^usage: latin-script\.sh <work-dir>$'

finish
