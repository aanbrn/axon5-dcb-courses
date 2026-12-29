#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The settings-schema step: the schema that validates .claude/settings.json is the reviewed copy with its pin. ADR-0051
# decides what the check refuses. It stops at the first finding, downloads nothing, runs nothing from the files it reads
# and prints none of their text.
#
# Usage: settings-schema.sh, in the root of the tree to check. It needs no temporary file, so it ignores the work
# directory that lint.sh passes to every check.
# Exit codes: 0 no finding, 1 a finding or the check cannot run.
set -euo pipefail

readonly SETTINGS=.claude/settings.json
readonly COPY=config/json-schemas/claude-code-settings.json
readonly PIN=config/json-schemas/claude-code-settings.properties
readonly SOURCE_PATTERN='^source=https://raw\.githubusercontent\.com/SchemaStore/schemastore/[0-9a-f]{40}/src/schemas/json/claude-code-settings\.json$'

# shellcheck source=/dev/null
source "$(dirname "${BASH_SOURCE[0]}")/../lib/sha256.sh"

# refuse <text>...: prints the finding and ends the check.
refuse() {
  echo "settings-schema: $*"
  exit 1
}

for file in "$PIN" "$COPY" "$SETTINGS"; do
  if [[ -L $file || ! -f $file ]]; then refuse "$file must be a regular file"; fi
done

# The comparisons take every line of a key and not only its value, so a missing key and a repeated one fail them too,
# even when the second line has no value.
pinned_source=$(sed -n '/^source=/p' "$PIN")
if ! [[ $pinned_source =~ $SOURCE_PATTERN ]]; then
  refuse "$PIN must have one source= line, the raw.githubusercontent.com URL of claude-code-settings.json" \
    "in SchemaStore at a full 40-character commit"
fi

if ! find_sha256_command; then refuse "neither sha256sum nor shasum is on PATH"; fi
actual_sha256=$(sha256_of "$COPY")
pinned_sha256=$(sed -n '/^sha256=/p' "$PIN")
if [[ $pinned_sha256 != "sha256=$actual_sha256" ]]; then
  refuse "$COPY has SHA-256 $actual_sha256, but $PIN does not have this value in its one sha256= line"
fi

# Every line that holds the key is taken, and a well-formed one is reduced to schema=<value>.
reference=$(sed -nE -e '/"[$]schema"/!d' \
  -e 's/^[[:space:]]*"[$]schema":[[:space:]]*"([^"]*)",?[[:space:]]*$/schema=\1/' -e p "$SETTINGS")
if [[ $reference != "schema=../$COPY" ]]; then
  refuse "$SETTINGS must contain exactly one \"\$schema\" line, and it must name ../$COPY"
fi
