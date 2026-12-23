# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The facts that find, verify, install, fetch and run the GSD installation, written once (ADR-0029): the pin file, the
# shape of a valid pin, the package, the path of the GSD tools, the install command and the command line that runs the
# tools. Source this file.
# The constants are read-only and never exported. bash keeps the export attribute of a variable that came from the
# environment through a later assignment, so `export -n` clears it: without it, a GSD_TOOLS that a caller exported would
# reach every child with the value of this file. `declare -r +x` is no substitute, because it makes a local variable when
# a function sources the file.

# The pin of the GSD release, relative to a checkout root. Renovate's custom manager updates it.
readonly GSD_PIN_FILE=governance/gsd-version
export -n GSD_PIN_FILE
# The npm package that the install fetches and that `runtime-identity` reports.
readonly GSD_PACKAGE=@opengsd/gsd-core
export -n GSD_PACKAGE
# The GSD tools, relative to the checkout root they are installed in.
readonly GSD_TOOLS=.claude/gsd-core/bin/gsd-tools.cjs
export -n GSD_TOOLS

# gsd_read_pin <checkout root>: prints the pinned version. Exit status 1 when the pin file is missing, 2 when it cannot
# be read and 3 when it holds anything but one plain version. The content is never printed, because a file can hold
# anything. The shape is strict because a command and a package spec are built from it, and the Renovate custom manager
# writes exactly that shape.
gsd_read_pin() {
  local file=$1/$GSD_PIN_FILE pin
  [[ -f $file ]] || return 1
  [[ -r $file ]] || return 2
  pin=$(<"$file") || return 2
  [[ $pin =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || return 3
  printf '%s\n' "$pin"
}

# gsd_install_command <pin>: prints the command that installs the pinned release in the current directory.
gsd_install_command() {
  printf 'npx -y %s@%s --claude --local\n' "$GSD_PACKAGE" "$1"
}

# gsd_tools_command <argument>...: prints the command line that runs the GSD tools, for a message.
gsd_tools_command() {
  local IFS=' '
  printf 'node %s %s\n' "$GSD_TOOLS" "$*"
}
