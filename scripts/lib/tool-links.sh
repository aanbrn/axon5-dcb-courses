# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# Builds a directory of links to real tools for the PATH of a script that a shell test starts, written once (ADR-0029).
# Source this file.

# link_tools <directory> <tool>...: makes the directory when it is missing and links each tool into it under its own
# name, as the PATH of the test finds it. A PATH of the fakes and this directory holds only what the test names, so a
# tool that the test forgets is missing on every machine. `type -P` finds the program where bash has a builtin of that
# name. A missing tool is named on standard error, and the function fails. A script or a fake that starts through
# `#!/usr/bin/env bash` needs bash among the tools. The shim of a version manager needs more than its link, so a test
# runs under mise, which puts the programs themselves on PATH.
link_tools() {
  local directory=$1 tool program
  shift
  mkdir -p "$directory" || return
  for tool in "$@"; do
    program=$(type -P "$tool") || {
      echo "link_tools: $tool is not on PATH; run the test as mise x -- bash <test script>" >&2
      return 1
    }
    ln -s "$program" "$directory/$tool" || return
  done
}
