# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# Finds the root of the main checkout (the main worktree) of a repository, written once (ADR-0029). Source this file.

# main_checkout_root <directory>: prints the root of the main checkout of the repository that holds <directory>, the same
# for the main checkout and for every linked worktree of it. A bare repository or a separate git directory has no main
# checkout, so it prints nothing and succeeds. When git fails, it fails and leaves git's message on standard error. The
# absolute form of the path needs git 2.31, which GIT_MIN_VERSION of scripts/doctor.sh covers.
main_checkout_root() {
  local common
  common=$(git -C "$1" rev-parse --path-format=absolute --git-common-dir) || return
  if [[ $common == */.git ]]; then
    printf '%s\n' "${common%/.git}"
  fi
}
