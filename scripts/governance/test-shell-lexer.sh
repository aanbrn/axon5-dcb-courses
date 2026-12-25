#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for shell-lexer.sh: each case lexes a text, or asks is_shell_name about a word, and compares the
# result. A lexer case compares a dump of every output of one lex_command call: its exit status, each word with its
# simple command (numbered in the order in which the words first show it), depth, dynamic mark and redirect mark, then
# the shell heredoc segments, the nested scripts and the substitution heredoc bodies, with a newline shown as \n and a
# tab as \t. Every case starts through env -i with an explicit allowlist (the Build Rules of .claude/CLAUDE.md): PATH
# alone, an empty directory, which also proves that the lexer runs no program. The script that bash runs exports LC_ALL
# itself, as a caller of the lexer does.
set -euo pipefail

SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)
LEXER="$SCRIPT_DIR/shell-lexer.sh"
BASH_BIN=$(command -v bash)

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
EMPTY="$TMP/empty"
mkdir -p "$EMPTY"

passed=0
failed=0

# What a caller does before it lexes: `-e` stays off, as in the caller that the lexer was written for.
PREAMBLE="set -uo pipefail; export LC_ALL=C; source \"\$1\" || exit 70; shift"

# Lexes each text in turn and dumps the outputs of the last call.
IFS= read -r -d '' DUMP <<'DUMP' || true
for text in "$@"; do
  status=0
  lex_command "$text" || status=$?
done
printf 'status %s\n' "$status"

newline=$'\n'
tab=$'\t'
shown_newline='\n'
shown_tab='\t'
# visible <text>: sets VISIBLE to the text on one line.
visible() {
  VISIBLE=${1//$newline/$shown_newline}
  VISIBLE=${VISIBLE//$tab/$shown_tab}
}

count=0
ordinals=()
for ((index = 0; index < ${#TOKENS[@]}; index++)); do
  segment=${TOKEN_SEGMENT[index]}
  if [[ -z ${ordinals[segment]:-} ]]; then
    count=$((count + 1))
    ordinals[segment]=$count
  fi
  visible "${TOKENS[index]}"
  printf '%s %s %s %s [%s]\n' "${ordinals[segment]}" "${TOKEN_DEPTH[index]}" "${TOKEN_DYNAMIC[index]}" \
    "${TOKEN_REDIRECT[index]}" "$VISIBLE"
done
for segment in ${HEREDOC_SHELL_SEGMENTS[@]+"${HEREDOC_SHELL_SEGMENTS[@]}"}; do
  printf 'shell-heredoc %s\n' "${ordinals[segment]:-unknown}"
done
for body in ${NESTED_SCRIPTS[@]+"${NESTED_SCRIPTS[@]}"}; do
  visible "$body"
  printf 'nested [%s]\n' "$VISIBLE"
done
for body in ${HEREDOC_SUBSTITUTION_BODIES[@]+"${HEREDOC_SUBSTITUTION_BODIES[@]}"}; do
  visible "$body"
  printf 'substitution [%s]\n' "$VISIBLE"
done
DUMP

# in_clean_bash <script> <argument>...: runs the preamble and the script on the lexer in an empty environment.
in_clean_bash() {
  local script=$1
  shift
  env -i PATH="$EMPTY" "$BASH_BIN" -c "$PREAMBLE
$script" driver "$LEXER" "$@" 2>&1
}

pass() {
  passed=$((passed + 1))
  echo "ok   - $1"
}

# fail <name> <what was wrong> <output of the script>
fail() {
  local line
  failed=$((failed + 1))
  echo "FAIL - $1 ($2)"
  while IFS= read -r line; do
    echo "       | $line"
  done <<<"$3"
}

# expect <name> <expected dump> <text>...: compares the dump of the last text.
expect() {
  local name=$1 expected=$2 output code=0
  shift 2
  output=$(in_clean_bash "$DUMP" "$@") || code=$?
  if [[ $code -eq 0 && $output == "$expected" ]]; then
    pass "$name"
  else
    fail "$name" "exit $code, expected: ${expected//$'\n'/ / }" "$output"
  fi
}

# lex_case <name> <text> <line>...: the lexing is complete and the dump after its status is these lines.
lex_case() {
  local name=$1 text=$2 line expected='status 0'
  shift 2
  for line in "$@"; do
    expected+=$'\n'$line
  done
  expect "$name" "$expected" "$text"
}

# incomplete_case <name> <text>: lex_command fails on the text.
incomplete_case() {
  local name=$1 output code=0
  output=$(in_clean_bash "$DUMP" "$2") || code=$?
  if [[ $code -eq 0 && ${output%%$'\n'*} == 'status 1' ]]; then
    pass "$name"
  else
    fail "$name" "exit $code, expected status 1" "$output"
  fi
}

# name_case <name> <expected exit status> <word>: what is_shell_name says about the word.
name_case() {
  local name=$1 expected=$2 output code=0
  # The script expands its argument, not this test.
  output=$(in_clean_bash "is_shell_name \"\$1\"" "$3") || code=$?
  if [[ $code -eq $expected ]]; then
    pass "$name"
  else
    fail "$name" "exit $code, expected $expected" "$output"
  fi
}

# --- words and simple commands --------------------------------------------------------------------------------------

lex_case "quotes and escapes join into words of one command" "git 'a b' \"c\"d e\\ f" \
  '1 0 0 0 [git]' '1 0 0 0 [a b]' '1 0 0 0 [cd]' '1 0 0 0 [e f]'
lex_case "every list operator, a newline and a subshell end a simple command" $'a x;b y|c&&d||e&f\n(g h)i' \
  '1 0 0 0 [a]' '1 0 0 0 [x]' '2 0 0 0 [b]' '2 0 0 0 [y]' '3 0 0 0 [c]' '4 0 0 0 [d]' '5 0 0 0 [e]' \
  '6 0 0 0 [f]' '7 0 0 0 [g]' '7 0 0 0 [h]' '8 0 0 0 [i]'
lex_case "a comment ends at the end of its line" 'a # b c' '1 0 0 0 [a]'

# --- dynamic words --------------------------------------------------------------------------------------------------

lex_case "variables, ANSI-C quoting and brace expansions are dynamic" \
  $'x $NAME ${NAME} "$NAME" $\'y\' {a,b} {1..3}' \
  '1 0 0 0 [x]' $'1 0 1 0 [$NAME]' $'1 0 1 0 [${NAME}]' $'1 0 1 0 [$NAME]' '1 0 1 0 [y]' '1 0 1 0 [{a,b}]' \
  '1 0 1 0 [{1..3}]'
lex_case "a word that holds a command substitution is dynamic" $'y $(x) `z`' \
  '1 0 0 0 [y]' '2 1 0 0 [x]' '1 0 1 0 []' '3 1 0 0 [z]' '1 0 1 0 []'
lex_case "quoted braces, a group and braces without a list are not dynamic" "'{a,b}' \"{a,b}\" x{y}; { a; }" \
  '1 0 0 0 [{a,b}]' '1 0 0 0 [{a,b}]' '1 0 0 0 [x{y}]' '2 0 0 0 [{]' '2 0 0 0 [a]' '3 0 0 0 [}]'

# --- substitutions --------------------------------------------------------------------------------------------------

lex_case "a command substitution is a command of its own, and the outer command continues" $'echo $(git x) y' \
  '1 0 0 0 [echo]' '2 1 0 0 [git]' '2 1 0 0 [x]' '1 0 1 0 []' '1 0 0 0 [y]'
lex_case "a nested substitution is one level deeper" $'$(a $(b))' \
  '1 1 0 0 [a]' '2 2 0 0 [b]' '1 1 1 0 []' '3 0 1 0 []'

# --- redirections ---------------------------------------------------------------------------------------------------

lex_case "redirection targets are marked and a file descriptor is no word" 'a 2>&1 >out <in b' \
  '1 0 0 0 [a]' '1 0 0 1 [1]' '1 0 0 1 [out]' '1 0 0 1 [in]' '1 0 0 0 [b]'
lex_case "the target of &> is marked" 'a &>file' '1 0 0 0 [a]' '1 0 0 1 [file]'
lex_case "the text of a here-string is marked" "bash <<<'x y'" '1 0 0 0 [bash]' '1 0 0 2 [x y]'

# --- heredocs -------------------------------------------------------------------------------------------------------

lex_case "a heredoc fed to a shell is a nested script, and the line after it is lexed" \
  $'bash <<\'EOF\'\necho $(x)\nEOF\nb' \
  '1 0 0 0 [bash]' '2 0 0 0 [b]' 'shell-heredoc 1' $'nested [echo $(x)\\n]'
lex_case "a heredoc fed to a shell behind an assignment and a path is a nested script" \
  $'X=1 /bin/bash <<EOF\ny\nEOF\nz' \
  '1 0 0 0 [X=1]' '1 0 0 0 [/bin/bash]' '2 0 0 0 [z]' 'shell-heredoc 1' 'nested [y\n]'
lex_case "an unquoted heredoc of another program keeps a body with a \$( substitution" $'cat <<EOF\n$(x)\nEOF' \
  '1 0 0 0 [cat]' $'substitution [$(x)\\n]'
lex_case "an unquoted heredoc of another program keeps a body with a backtick substitution" $'cat <<EOF\n`x`\nEOF' \
  '1 0 0 0 [cat]' $'substitution [`x`\\n]'
lex_case "a quoted delimiter keeps the body out of the substitution bodies" $'cat <<\'EOF\'\n$(x)\nEOF' \
  '1 0 0 0 [cat]'
lex_case "<<- strips the leading tabs before it compares the delimiter line" $'cat <<-EOF\n\t$(x)\n\tEOF\nb' \
  '1 0 0 0 [cat]' '2 0 0 0 [b]' $'substitution [\\t$(x)\\n]'

# --- arithmetic -----------------------------------------------------------------------------------------------------

lex_case "<< in an arithmetic expansion is no heredoc" $'echo $((1<<2))\nb' \
  '1 0 0 0 [echo]' '1 0 1 0 []' '2 0 0 0 [b]'
lex_case "<< in an arithmetic command is no heredoc and leaves no word" $'((x<<2))\nb' '1 0 0 0 [b]'
lex_case "<< in an arithmetic command after if is no heredoc" $'if ((x<<2)); then y; fi\nb' \
  '1 0 0 0 [if]' '2 0 0 0 [then]' '2 0 0 0 [y]' '3 0 0 0 [fi]' '4 0 0 0 [b]'
lex_case "a substitution inside an arithmetic expansion is lexed as a command" $'echo $((1 + $(x)))' \
  '1 0 0 0 [echo]' '2 2 0 0 [x]' '1 0 1 0 []'

# --- incomplete text ------------------------------------------------------------------------------------------------

incomplete_case "an unterminated single quote is incomplete" "'x"
incomplete_case "an unterminated double quote is incomplete" '"x'
incomplete_case "an unterminated \$( is incomplete" $'$(x'
incomplete_case "an unterminated backtick is incomplete" $'`x'
incomplete_case "an arithmetic closed by one parenthesis is incomplete" $'echo $((1)'
incomplete_case "a heredoc whose delimiter line never comes is incomplete" $'cat <<EOF\nx'
incomplete_case "a heredoc without <<- does not take an indented delimiter line" $'cat <<EOF\n\tEOF'
incomplete_case "a heredoc on the last line is incomplete" 'cat <<EOF'

# --- state and shell names ------------------------------------------------------------------------------------------

# The first text fills the shell heredoc segments, the nested scripts and the substitution bodies and stays incomplete.
expect "a second call keeps nothing of the first" $'status 0\n1 0 0 0 [a]' \
  $'bash <<EOF\nx\nEOF\ncat <<EOF\n$(y)\nEOF\n\'' 'a'

for shell in bash sh zsh dash ksh; do
  name_case "is_shell_name knows $shell" 0 "$shell"
done
for word in fish bash5 '' /bin/bash; do
  name_case "is_shell_name rejects '$word'" 1 "$word"
done

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
