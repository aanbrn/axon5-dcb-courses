# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# Splits a shell command text into the words of its simple commands without running anything, close enough to bash to
# find the simple commands it runs.
#
# lex_command <text> sets
#   TOKENS          each word with its quotes removed;
#   TOKEN_SEGMENT   the number of the simple command the word belongs to;
#   TOKEN_DYNAMIC   1 when the word holds an expansion that only a shell can evaluate ($NAME, $(...), `...`, $'...', or
#                   an unquoted brace expansion such as {a,b} and {1..3}, which bash turns into several words);
#   TOKEN_REDIRECT  1 when the word is the target of a redirection, 2 when it is the text of a here-string;
#   TOKEN_DEPTH     how many command substitutions enclose the word (an arithmetic around one counts as a level, too);
#   NESTED_SCRIPTS  the bodies of heredocs fed to a shell, which the shell runs as scripts;
#   HEREDOC_SHELL_SEGMENTS  the numbers of the simple commands that run a shell on a heredoc;
#   HEREDOC_SUBSTITUTION_BODIES  the other bodies of heredocs with an unquoted delimiter, which the shell expands, that
#                   hold a command substitution.
# Its exit status says whether the lexing is complete: it fails when quoting, a substitution or an arithmetic is left
# open, an arithmetic closes with a single `)`, or a heredoc does not get its delimiter line.
# An unquoted `<<` is a heredoc except in arithmetic: inside `$((...))`, and inside `((...))` at the start of a command
# (also after `if`, `while`, `for` and the like), `<` and `>` are operators, so the text there registers no redirect or
# heredoc and is dropped when the arithmetic closes; only a command substitution inside it is read as a command. A
# heredoc whose delimiter line never comes makes the lexing incomplete, as does an arithmetic that closes with a single
# `)` (bash reads it as a subshell in a subshell) or that never closes.
# The text of a command substitution is a simple command of its own; the word that holds it continues afterwards as a
# dynamic word. The words of one simple command are contiguous among the words of the same TOKEN_DEPTH. The helpers
# lex_* share the state of lex_command through bash's dynamic scoping. Runs of ordinary characters are taken in one
# step, because every character access costs a pass over the text in bash.
#
# is_shell_name <name> says whether a program name is that of a shell.
#
# The patterns ASSIGNMENT_PATTERN, DIGITS_PATTERN, ARITHMETIC_COMMAND_PATTERN and BRACE_EXPANSION_PATTERN say how the
# lexer reads a word.
#
# Callers export LC_ALL=C first. Everything runs under bash 3.2, the bash macOS ships. It runs no program and reads no
# environment variable.

readonly ASSIGNMENT_PATTERN='^[A-Za-z_][A-Za-z0-9_]*='
readonly DIGITS_PATTERN='^[0-9]+$'
# The first word of a simple command after which `((` starts an arithmetic command (or none: `((i++))`, `for ((...))`).
readonly ARITHMETIC_COMMAND_PATTERN='^(if|while|until|elif|then|do|else|for|!|\{)?$'
# Unquoted text that bash expands as a brace expansion: braces around a comma or a `..`, as in `{a,b}` and `{1..3}`.
readonly BRACE_EXPANSION_PATTERN='[{][^{}]*(,|\.\.)[^{}]*[}]'

# is_shell_name <name>: succeeds for the base name of a shell; the caller strips the directory.
is_shell_name() {
  case $1 in
  bash | sh | zsh | dash | ksh) return 0 ;;
  esac
  return 1
}

lex_end_word() {
  if [[ $in_word -eq 1 ]]; then
    # `shadow` holds the unquoted text of the word, which is all that brace expansion looks at.
    if [[ $shadow == *'{'* && $shadow =~ $BRACE_EXPANSION_PATTERN ]]; then
      dynamic=1
    fi
    TOKENS+=("$word")
    TOKEN_SEGMENT+=("$segment")
    TOKEN_DYNAMIC+=("$dynamic")
    TOKEN_REDIRECT+=("$redirect")
    TOKEN_DEPTH+=($((${#contexts[@]} - 1)))
    if [[ $redirect -eq 0 && -z $segment_command && ! $word =~ $ASSIGNMENT_PATTERN ]]; then
      segment_command=${word##*/}
    fi
    redirect=0
  fi
  word=''
  shadow=''
  in_word=0
  dynamic=0
}

lex_end_segment() {
  lex_end_word
  segment_count=$((segment_count + 1))
  segment=$segment_count
  segment_command=''
  redirect=0
}

# lex_open_substitution <S|B>: starts a command substitution, $(...) or `...`, inside the current word.
lex_open_substitution() {
  saved_words+=("$word")
  saved_segments+=("$segment")
  saved_commands+=("$segment_command")
  word=''
  in_word=0
  dynamic=0
  lex_end_segment
  contexts+=("$1")
  depths+=(0)
}

lex_close_substitution() {
  local top=$((${#contexts[@]} - 1)) saved=$((${#saved_words[@]} - 1))
  lex_end_word
  unset 'contexts[top]' 'depths[top]'
  word=${saved_words[saved]}
  segment=${saved_segments[saved]}
  segment_command=${saved_commands[saved]}
  unset 'saved_words[saved]' 'saved_segments[saved]' 'saved_commands[saved]'
  in_word=1
  dynamic=1
}

# lex_open_dollar_paren: starts what `$(` at i opens: an arithmetic expansion for `$((`, whose text `<` and `>` are
# operators in, or a command substitution. Moves i past the opening.
lex_open_dollar_paren() {
  if [[ ${text:i+2:1} == '(' ]]; then
    lex_open_substitution A
    i=$((i + 3))
  else
    lex_open_substitution S
    i=$((i + 2))
  fi
}

# lex_close_arithmetic: ends an arithmetic expansion or command at the closing parenthesis at i. Bash closes it with
# `))`; a single `)` at its outer level means the text was a subshell in a subshell, which the lexer did not read as
# commands, so the lexing is incomplete. The text of the arithmetic is dropped; a command substitution inside it was
# opened as one and is analysed. An arithmetic expansion continues the word that holds it as a dynamic part, and an
# arithmetic command leaves no word.
lex_close_arithmetic() {
  local kind=${contexts[${#contexts[@]} - 1]}
  if [[ ${text:i+1:1} == ')' ]]; then
    i=$((i + 2))
  else
    LEX_INCOMPLETE=1
    i=$((i + 1))
  fi
  word=''
  in_word=0
  dynamic=0
  lex_close_substitution
  if [[ $kind == C ]]; then
    word=''
    shadow=''
    in_word=0
    dynamic=0
  fi
}

# lex_quoted <ansi>: reads a single-quoted string that starts at i; with ansi=1 a backslash escapes the next character,
# as in $'...', and the word becomes dynamic because the escapes are not decoded.
lex_quoted() {
  local ansi=$1 c rest
  i=$((i + 1))
  in_word=1
  if [[ $ansi -eq 0 ]]; then
    rest=${text:i}
    if [[ $rest == *"'"* ]]; then
      rest=${rest%%"'"*}
      word+=$rest
      i=$((i + ${#rest} + 1))
      return 0
    fi
    word+=$rest
    i=$length
    LEX_INCOMPLETE=1
    return 0
  fi
  while ((i < length)); do
    c=${text:i:1}
    if [[ $c == "'" ]]; then
      i=$((i + 1))
      return 0
    fi
    if [[ $ansi -eq 1 && $c == "\\" ]]; then
      word+=${text:i:2}
      dynamic=1
      i=$((i + 2))
      continue
    fi
    word+=$c
    i=$((i + 1))
  done
  LEX_INCOMPLETE=1
}

# lex_heredoc_delimiter: reads the delimiter word of a heredoc that starts at i, with its quotes removed, and whether it
# was quoted, which keeps the shell from expanding the body.
lex_heredoc_delimiter() {
  local c delimiter='' quoted=0
  while [[ ${text:i:1} == ' ' || ${text:i:1} == $'\t' ]]; do
    i=$((i + 1))
  done
  while ((i < length)); do
    c=${text:i:1}
    case $c in
    ' ' | $'\t' | $'\n' | ';' | '&' | '|' | '<' | '>' | '(' | ')') break ;;
    "'" | '"')
      quoted=1
      i=$((i + 1))
      while ((i < length)) && [[ ${text:i:1} != "$c" ]]; do
        delimiter+=${text:i:1}
        i=$((i + 1))
      done
      i=$((i + 1))
      ;;
    "\\")
      quoted=1
      delimiter+=${text:i+1:1}
      i=$((i + 2))
      ;;
    *)
      delimiter+=$c
      i=$((i + 1))
      ;;
    esac
  done
  if [[ -z $delimiter ]]; then
    LEX_INCOMPLETE=1
  fi
  heredoc_delimiters+=("$delimiter")
  heredoc_quoted+=("$quoted")
}

# lex_redirect: reads a redirection operator at i. A word of digits right before it is a file descriptor, and the word
# after it is a target, not an argument. A heredoc is registered so that its body is skipped at the next newline.
lex_redirect() {
  if [[ $in_word -eq 1 && $dynamic -eq 0 && $word =~ $DIGITS_PATTERN ]]; then
    word=''
    shadow=''
    in_word=0
  else
    lex_end_word
  fi
  if [[ ${text:i:3} == '<<<' ]]; then
    i=$((i + 3))
    redirect=2
  elif [[ ${text:i:2} == '<<' ]]; then
    i=$((i + 2))
    if [[ ${text:i:1} == '-' ]]; then
      heredoc_strips+=(1)
      i=$((i + 1))
    else
      heredoc_strips+=(0)
    fi
    if is_shell_name "$segment_command"; then
      heredoc_shells+=(1)
      HEREDOC_SHELL_SEGMENTS+=("$segment")
    else
      heredoc_shells+=(0)
    fi
    lex_heredoc_delimiter
  else
    i=$((i + 1))
    while [[ ${text:i:1} == '>' || ${text:i:1} == '&' || ${text:i:1} == '|' ]]; do
      i=$((i + 1))
    done
    redirect=1
  fi
}

# lex_heredoc_bodies: after a newline, skips the bodies of the heredocs registered on the line before, keeps those fed to
# a shell in NESTED_SCRIPTS and the expanded ones with a command substitution in HEREDOC_SUBSTITUTION_BODIES.
lex_heredoc_bodies() {
  local index line body rest candidate found
  for ((index = 0; index < ${#heredoc_delimiters[@]}; index++)); do
    body=''
    found=0
    while ((i < length)); do
      rest=${text:i}
      line=${rest%%$'\n'*}
      i=$((i + ${#line} + 1))
      candidate=$line
      if [[ ${heredoc_strips[index]} -eq 1 ]]; then
        while [[ $candidate == $'\t'* ]]; do
          candidate=${candidate#?}
        done
      fi
      if [[ $candidate == "${heredoc_delimiters[index]}" ]]; then
        found=1
        break
      fi
      body+=$line$'\n'
    done
    # The text ended before the delimiter line. Bash would take the rest as the body, but a `<<` that never gets its
    # delimiter is more likely one the lexer misread, and then the rest holds commands it did not see.
    if [[ $found -eq 0 ]]; then
      LEX_INCOMPLETE=1
    fi
    if [[ ${heredoc_shells[index]} -eq 1 ]]; then
      NESTED_SCRIPTS+=("$body")
    elif [[ ${heredoc_quoted[index]} -eq 0 && ($body == *"\$("* || $body == *"\`"*) ]]; then
      HEREDOC_SUBSTITUTION_BODIES+=("$body")
    fi
  done
  heredoc_delimiters=()
  heredoc_quoted=()
  heredoc_strips=()
  heredoc_shells=()
}

lex_command() {
  local text=$1 length=${#1} i=0 c next context top rest chunk
  local word='' shadow='' in_word=0 dynamic=0 redirect=0 segment=0 segment_count=0 segment_command=''
  local LEX_INCOMPLETE=0
  local -a contexts=(U) depths=(0) saved_words=() saved_segments=() saved_commands=()
  local -a heredoc_delimiters=() heredoc_quoted=() heredoc_strips=() heredoc_shells=()
  TOKENS=()
  TOKEN_SEGMENT=()
  TOKEN_DYNAMIC=()
  TOKEN_REDIRECT=()
  TOKEN_DEPTH=()
  NESTED_SCRIPTS=()
  HEREDOC_SHELL_SEGMENTS=()
  HEREDOC_SUBSTITUTION_BODIES=()
  while ((i < length)); do
    c=${text:i:1}
    top=$((${#contexts[@]} - 1))
    context=${contexts[top]}
    if [[ $context == D ]]; then
      case $c in
      '"')
        unset 'contexts[top]' 'depths[top]'
        i=$((i + 1))
        ;;
      "\\")
        next=${text:i+1:1}
        case $next in
        '$' | '`' | '"' | "\\") word+=$next ;;
        $'\n') ;;
        *) word+="\\$next" ;;
        esac
        i=$((i + 2))
        ;;
      '$')
        if [[ ${text:i+1:1} == '(' ]]; then
          lex_open_dollar_paren
        else
          word+='$'
          dynamic=1
          i=$((i + 1))
        fi
        ;;
      '`')
        lex_open_substitution B
        i=$((i + 1))
        ;;
      *)
        rest=${text:i}
        chunk=${rest%%[\"\$\`\\]*}
        word+=$chunk
        i=$((i + ${#chunk}))
        ;;
      esac
      continue
    fi
    if [[ $context == A || $context == C ]]; then
      # Arithmetic: `<` and `>` are operators, so nothing here is a redirection or a heredoc. Only a command
      # substitution, which runs, is opened; the rest is dropped when the arithmetic closes.
      case $c in
      '(')
        depths[top]=$((depths[top] + 1))
        i=$((i + 1))
        ;;
      ')')
        if [[ ${depths[top]} -gt 0 ]]; then
          depths[top]=$((depths[top] - 1))
          i=$((i + 1))
        else
          lex_close_arithmetic
        fi
        ;;
      '$')
        if [[ ${text:i+1:1} == '(' ]]; then
          lex_open_dollar_paren
        else
          i=$((i + 1))
        fi
        ;;
      '`')
        lex_open_substitution B
        i=$((i + 1))
        ;;
      "\\") i=$((i + 2)) ;;
      *)
        rest=${text:i}
        chunk=${rest%%[\(\)\$\`\\]*}
        i=$((i + ${#chunk}))
        ;;
      esac
      continue
    fi
    case $c in
    ' ' | $'\t')
      lex_end_word
      i=$((i + 1))
      ;;
    $'\n')
      lex_end_segment
      i=$((i + 1))
      lex_heredoc_bodies
      ;;
    ';' | '|')
      lex_end_segment
      i=$((i + 1))
      ;;
    '&')
      if [[ ${text:i+1:1} == '>' ]]; then
        lex_end_word
        i=$((i + 1))
        lex_redirect
      else
        lex_end_segment
        i=$((i + 1))
      fi
      ;;
    '(')
      if [[ $in_word -eq 0 && ${text:i+1:1} == '(' && $segment_command =~ $ARITHMETIC_COMMAND_PATTERN ]]; then
        lex_open_substitution C
        i=$((i + 2))
      else
        if [[ $context == S ]]; then
          depths[top]=$((depths[top] + 1))
        fi
        lex_end_segment
        i=$((i + 1))
      fi
      ;;
    ')')
      if [[ $context == S && ${depths[top]} -eq 0 ]]; then
        lex_close_substitution
      else
        if [[ $context == S ]]; then
          depths[top]=$((depths[top] - 1))
        fi
        lex_end_segment
      fi
      i=$((i + 1))
      ;;
    '`')
      if [[ $context == B ]]; then
        lex_close_substitution
      else
        lex_open_substitution B
      fi
      i=$((i + 1))
      ;;
    '<' | '>') lex_redirect ;;
    "'") lex_quoted 0 ;;
    '"')
      contexts+=(D)
      depths+=(0)
      in_word=1
      i=$((i + 1))
      ;;
    "\\")
      next=${text:i+1:1}
      if [[ $next != $'\n' ]]; then
        word+=$next
        in_word=1
      fi
      i=$((i + 2))
      ;;
    '$')
      next=${text:i+1:1}
      if [[ $next == '(' ]]; then
        lex_open_dollar_paren
      elif [[ $next == "'" ]]; then
        i=$((i + 1))
        dynamic=1
        lex_quoted 1
      else
        word+='$'
        dynamic=1
        in_word=1
        i=$((i + 1))
      fi
      ;;
    '#')
      if [[ $in_word -eq 0 ]]; then
        rest=${text:i}
        rest=${rest%%$'\n'*}
        i=$((i + ${#rest}))
      else
        word+=$c
        shadow+=$c
        i=$((i + 1))
      fi
      ;;
    *)
      rest=${text:i}
      chunk=${rest%%[[:space:]\;\&\|\(\)\<\>\'\"\$\`\\]*}
      # A character that ends a run without being special, such as a carriage return, is taken alone.
      [[ -n $chunk ]] || chunk=$c
      word+=$chunk
      shadow+=$chunk
      in_word=1
      i=$((i + ${#chunk}))
      ;;
    esac
  done
  lex_end_segment
  # A heredoc registered on the last line has no body and no delimiter line.
  if [[ ${#contexts[@]} -ne 1 || ${#heredoc_delimiters[@]} -gt 0 ]]; then
    LEX_INCOMPLETE=1
  fi
  return "$LEX_INCOMPLETE"
}
