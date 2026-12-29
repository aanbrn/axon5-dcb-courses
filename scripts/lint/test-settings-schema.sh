#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the settings-schema step. Every case damages one thing in the fixture repository, whose settings, schema and
# pin the harness writes, and expects the finding that names it.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

SETTINGS=.claude/settings.json
COPY=config/json-schemas/claude-code-settings.json
PIN=config/json-schemas/claude-code-settings.properties
REGULAR='must be a regular file$'
ONE_SOURCE='claude-code-settings\.properties must have one source= line, '
ONE_SHA256='claude-code-settings\.json has SHA-256 [0-9a-f]{64}, but .*claude-code-settings\.properties does not have '
ONE_REFERENCE='\.claude/settings\.json must contain exactly one "[$]schema" line, and it must name \.\./config/'

# edit <file> <sed expression>: edits a file of the fixture in place, as the sed of macOS and of Linux both can.
edit() {
  sed -i.bak -E "$2" "$D/repo/$1"
  rm "$D/repo/$1.bak"
}

# replace_by_link <file>: puts a symbolic link to the same content in the place of a file of the fixture.
replace_by_link() {
  mv "$D/repo/$1" "$D/target"
  ln -s "$D/target" "$D/repo/$1"
}

# refused <damage> <regex>: the step fails on the damaged fixture with this one finding. It leaves the fixture whole.
refused() {
  run_lint "$D" settings-schema
  assert_code "settings-schema: $1" 1
  assert_out "settings-schema: $1" "^settings-schema: .*$2"
  assert_eq "settings-schema: $1: one finding" "$(grep -c '^settings-schema: ' <<<"$OUT")" 1
  git -C "$D/repo" checkout -q -- .claude config
}

D=$TMP/settings-schema
make_env "$D"
run_lint "$D" settings-schema
assert_code "settings-schema: the whole fixture" 0

printf ' ' >>"$D/repo/$COPY"
refused "one byte added to the copy" "$ONE_SHA256"

for file in "$PIN" "$COPY" "$SETTINGS"; do
  rm "$D/repo/$file"
  refused "$file is missing" "$file $REGULAR"
  replace_by_link "$file"
  refused "$file is a symbolic link" "$file $REGULAR"
done

edit "$PIN" 's|/[0-9a-f]{40}/|/master/|'
refused "the source names a branch" "$ONE_SOURCE"
edit "$PIN" 's|raw\.githubusercontent\.com|example.com|'
refused "the source names another host" "$ONE_SOURCE"
edit "$PIN" '/^source=/d'
refused "the source is missing" "$ONE_SOURCE"
echo 'source=' >>"$D/repo/$PIN"
refused "the source is repeated, with an empty value" "$ONE_SOURCE"

edit "$PIN" 's/^sha256=.*/sha256=NOT-A-CHECKSUM/'
refused "the SHA-256 is malformed" "$ONE_SHA256"
assert_no_out "settings-schema: a finding prints no text of the pin" 'NOT-A-CHECKSUM'
edit "$PIN" '/^sha256=/d'
refused "the SHA-256 is missing" "$ONE_SHA256"
echo 'sha256=' >>"$D/repo/$PIN"
refused "the SHA-256 is repeated, with an empty value" "$ONE_SHA256"

edit "$SETTINGS" 's|"\.\./.*"|"https://json.schemastore.org/claude-code-settings.json"|'
refused "the settings name a remote schema" "$ONE_REFERENCE"
edit "$SETTINGS" '/schema/d'
refused "the settings name no schema" "$ONE_REFERENCE"
echo "\"\$schema\": \"\"" >>"$D/repo/$SETTINGS"
refused "the settings name a second schema, with an empty value" "$ONE_REFERENCE"

cp -R "$SYSBIN" "$TMP/tools"
rm -f "$TMP/tools/sha256sum"
EXTRA_ENV="PATH=$TMP/tools" run_lint "$D" settings-schema
assert_code "settings-schema: only shasum" 0
rm "$TMP/tools/shasum"
EXTRA_ENV="PATH=$TMP/tools" refused "no hasher" 'neither sha256sum nor shasum is on PATH$'

finish
