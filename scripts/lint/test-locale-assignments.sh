#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the locale check that the shellcheck step runs after shellcheck. The cases run lint.sh only through run_lint,
# which starts it under `env -i`.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# write_script <repo> <path> <line>...: a tracked shell script of these lines, the first one on line 1. An @ stands for
# LC_ALL, so this file holds none of the forms that the check looks for.
write_script() {
  local repo=$1 path=$2
  shift 2
  printf '%s\n' "$@" | sed 's/@/LC_ALL/' >"$repo/$path"
  git -C "$repo" add -- "$path"
}

D=$TMP/la-allowed
make_env "$D"
write_script "$D/repo" scripts/allowed.sh 'export @=C' '@=C' '  @=C # a note' 'env @=C sort file' 'env -u @ sort file' \
  "env -i PATH=\"\$tools\" \\" '  @=C bash script.sh' 'list+=(@=C)' '(@=C; sort file)' "[[ \${@:-} == C ]]" \
  '# @=C sort file' "local caller=\${@:-}" 'LC_CTYPE=C sort file' "x=\$(env @=C sort file)" \
  "x=\"\$(env @=C sort file)\"" "local x=\$(env -u @ sort file)"
run_lint "$D" shellcheck
assert_code "locale-assignments: the allowed forms" 0

D=$TMP/la-found
make_env "$D"
write_script "$D/repo" scripts/found.sh '@=C sort file' "if ! @=C grep a file; then" "x=\$(@=C grep -c a file)" \
  'cat file | @=C sort' 'IFS= @=C read -r line' "true \\" '  && @=C awk 1 file' "case \$x in a) @=C sort file ;; esac" \
  'LANG=C sort file' '  local @=C' 'f() { declare -x @=C; }' 'typeset a=1 @' '(unset @; sort file)' 'export @=' '@=""' \
  'export a=1 @='
run_lint "$D" shellcheck
assert_code "locale-assignments: a script that goes back to the default locale" 1
assert_eq "locale-assignments: every form is named with its file and line" \
  "$(sed -n 's/^scripts\/found\.sh:\([0-9]*\): .*/\1/p' <<<"$OUT" | tr '\n' ' ')" "1 2 3 4 5 6 8 9 10 11 12 13 14 15 16 "
assert_out "locale-assignments: the closing line says what to write" \
  '^locale-assignments: write env LC_ALL=C <command>, or export the variable'
assert_out "locale-assignments: the shellcheck step fails" '^fail +shellcheck'

D=$TMP/la-usage
run_check_script "$D" "$SCRIPT_DIR/lint/locale-assignments.sh"
assert_code "locale-assignments.sh: no work directory is a usage error" 2

finish
