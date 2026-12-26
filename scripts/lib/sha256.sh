# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# Hashes files with whichever of sha256sum and shasum is on PATH, written once (ADR-0029). Source this file.

# find_sha256_command: sets the array SHA256_COMMAND to the command that prints a `<hash>  <path>` line for each file it
# gets as an argument. Fails when neither tool is on PATH.
find_sha256_command() {
  if command -v sha256sum >/dev/null; then
    SHA256_COMMAND=(sha256sum)
  elif command -v shasum >/dev/null; then
    SHA256_COMMAND=(shasum -a 256)
  else
    return 1
  fi
}

# sha256_of <file>: prints the SHA-256 of the file. Call find_sha256_command first.
sha256_of() {
  "${SHA256_COMMAND[@]}" "$1" | cut -d' ' -f1
}
