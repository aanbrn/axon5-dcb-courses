#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the renovate step. The renovate cases run the real awk of the note check on fixture `renovate.json5` files,
# while the config validator of that step stays a fake.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# The renovate step: the validator (a fake) and the note check (the real awk) over a fixture renovate.json5

# write_renovate_notes <repo> <line>...: a renovate.json5 with one rule whose prBodyNotes array holds the given lines.
write_renovate_notes() {
  local repo=$1
  shift
  {
    printf '{\n  packageRules: [\n    {\n      description: "fixture",\n      prBodyNotes: [\n'
    printf '        %s\n' "$@"
    printf '      ],\n    },\n  ],\n}\n'
  } >"$repo/renovate.json5"
}

# line_of <file> <text>: the number of the first line that holds the text.
line_of() {
  grep -n -F -m 1 -- "$2" "$1" | sed 's/:.*//'
}

D=$TMP/rn-empty
make_env "$D"
run_lint "$D" renovate
assert_code "renovate: a file without notes" 0
assert_out "renovate: a file without notes counts none" '^renovate: 0 pull request notes checked'
assert_calls "$D" "renovate: the validator runs" \
  '^renovate-config-validator --strict --no-global renovate\.json5 \[token=\]$'

D=$TMP/rn-pass
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  // A comment that mentions prBodyNotes is no note.
  packageRules: [
    {
      description: "block form",
      prBodyNotes: [
        "The pin is `mise.lock` with `locked = true`. Ask Claude Code to merge it.",
        "A note with an escaped \"quote\" and a \\ backslash. Ask Claude Code to merge it.",
      ],
    },
    {
      description: "inline form",
      prBodyNotes: ["Ask Claude Code to merge it."],
    },
  ],
}
JSON5
run_lint "$D" renovate
assert_code "renovate: good notes in both forms" 0
assert_out "renovate: good notes in both forms are counted" '^renovate: 3 pull request notes checked; '
assert_calls "$D" "renovate: the validator runs before good notes" \
  '^renovate-config-validator --strict --no-global renovate\.json5 \[token=\]$'

D=$TMP/rn-phrase
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.",' '"Merge it yourself.",'
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'Merge it yourself')
run_lint "$D" renovate
assert_code "renovate: a note without the phrase" 1
assert_out "renovate: the file and line of the note are named" \
  "^renovate\\.json5:$NOTE_LINE: the pull request note does not say \"Ask Claude Code\""
assert_eq "renovate: only the note without the phrase is named" "$(grep -c '^renovate\.json5:' <<<"$OUT")" "1"
assert_out "renovate: the failed step is listed" '^lint: failed steps: renovate$'
assert_calls "$D" "renovate: the validator ran although the notes fail" \
  '^renovate-config-validator --strict --no-global renovate\.json5 \[token=\]$'

D=$TMP/rn-command
make_env "$D"
write_renovate_notes "$D/repo" \
  "\"Ask Claude Code to run ${BT}./gradlew build${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}mise lock${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}scripts/qodana.sh${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}/gsd-quick${BT} first.\","
run_lint "$D" renovate
assert_code "renovate: notes that name commands" 1
assert_eq "renovate: every command note is a finding" \
  "$(grep -c '^renovate\.json5:[0-9]*: the pull request note names the command' <<<"$OUT")" "4"
assert_out "renovate: a gradle command is named" "names the command ${BT}\\./gradlew build${BT}"
assert_out "renovate: a command with a blank is named" "names the command ${BT}mise lock${BT}"
assert_out "renovate: a script is named" "names the command ${BT}scripts/qodana\\.sh${BT}"
assert_out "renovate: a slash command is named" "names the command ${BT}/gsd-quick${BT}"

D=$TMP/rn-single-quote
make_env "$D"
write_renovate_notes "$D/repo" "'Ask Claude Code to merge it.',"
NOTE_LINE=$(line_of "$D/repo/renovate.json5" "'Ask Claude Code")
run_lint "$D" renovate
assert_code "renovate: a single-quoted note is not read" 1
assert_out "renovate: the line of the single-quoted note is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-quoted-key
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  packageRules: [
    {
      "prBodyNotes": ["Ask Claude Code to merge it."],
    },
  ],
}
JSON5
NOTE_LINE=$(line_of "$D/repo/renovate.json5" '"prBodyNotes"')
run_lint "$D" renovate
assert_code "renovate: the key in quotes is not read" 1
assert_out "renovate: the line of the quoted key is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-unclosed
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  packageRules: [
    {
      prBodyNotes: [
        "Ask Claude Code to merge it.",
JSON5
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'prBodyNotes')
run_lint "$D" renovate
assert_code "renovate: an array that is never closed" 1
assert_out "renovate: the line where the array opens is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-backtick
make_env "$D"
write_renovate_notes "$D/repo" "\"Ask Claude Code about the ${BT}mise.lock file.\","
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'Ask Claude Code about')
run_lint "$D" renovate
assert_code "renovate: a note with an odd number of backticks" 1
assert_out "renovate: the line of the unbalanced note is named" "^renovate\\.json5:$NOTE_LINE: cannot read the pull request note"

D=$TMP/rn-comment
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.", // a reason'
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'a reason')
run_lint "$D" renovate
assert_code "renovate: a comment after a note is not read" 1
assert_out "renovate: the line of the commented note is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-validator
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.",'
touch "$D/fail-renovate-config-validator"
run_lint "$D" renovate
assert_code "renovate: a failing validator" 1
assert_out "renovate: the notes are still checked when the validator fails" '^renovate: 1 pull request note checked'
assert_out "renovate: the failed step is listed after a failing validator" '^lint: failed steps: renovate$'

D=$TMP/rn-missing
make_env "$D"
rm "$D/repo/renovate.json5"
run_lint "$D" renovate
assert_code "renovate: a missing renovate.json5" 1
assert_out "renovate: the missing file is named" '^renovate: renovate\.json5 is missing or unreadable'

D=$TMP/rn-usage
run_check_script "$D" "$SCRIPT_DIR/lint/renovate-notes.sh"
assert_code "renovate-notes.sh: no work directory is a usage error" 2
assert_out "renovate-notes.sh: no work directory is a usage error" '^usage: renovate-notes\.sh <work-dir>$'

finish
