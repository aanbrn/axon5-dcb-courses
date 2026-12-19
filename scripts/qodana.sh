#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Runs the Qodana gate exactly as the CI `qodana` job does: the IntelliJ IDEA inspections of the
# profile in qodana.yaml, from the digest-pinned image named there, with nothing uploaded anywhere.
# Usage: scripts/qodana.sh [project-dir]
# With no argument it exports the committed HEAD into <work dir>/project and analyses that, so
# uncommitted changes are not analysed. Qodana writes `.idea/` into the directory it analyses, so the
# IDE's working tree is never used. With an argument it analyses that directory as it is; CI passes its
# fresh checkout. Either way the directory must not contain `.idea/`.
# IntelliJ keeps entry-point annotations per project, in `.idea/misc.xml`, not in an inspection profile.
# The launcher therefore installs the committed .qodana/entry-points.xml as `.idea/misc.xml` of the
# analysed directory before Qodana starts (with an argument, in that directory). Qodana restores `.idea`
# settings from its analysis cache before it reads the project (QD-13987), so the analysis cache is named
# by the git blob of that file and emptied before every run: a warm one made Qodana skip the Gradle sync.
# The Gradle home is shared and kept.
# The Community image has no Axon support, so the launcher also mounts the Axon Framework IntelliJ plugin
# pinned in .qodana/axon-plugin.properties: it downloads that exact version from the JetBrains Marketplace,
# refuses a zip whose SHA-256 differs from the pin before unpacking it, and mounts it read-only. A bad or
# malformed pin, or a different plugin id, stops the script before Docker starts.
# JsonSchemaCompliance validates .claude/settings.json against the schema named by its `$schema`, a relative path to the
# vendored copy config/json-schemas/claude-code-settings.json, pinned in claude-code-settings.properties. Before Docker
# starts, the launcher refuses a copy whose SHA-256 differs from the pin, a pin whose source is not a SchemaStore URL at
# a full commit, a pin or copy that is not a regular file, and any other `$schema`. scripts/test-qodana.sh proves it.
# Before the analysis the launcher pulls the pinned image unless the engine already holds it. Each attempt is bounded by
# QODANA_PULL_TIMEOUT_SECONDS (default 300), the launcher tries once more after a failed or timed-out attempt, and the
# analysis then runs with `--pull never`. The bound needs `timeout` on the PATH. ADR-0018, section Bounded image pull,
# gives the reasons.
# QODANA_WORK_DIR defaults to ${XDG_CACHE_HOME:-$HOME/.cache}/axon5-dcb-courses/qodana and holds
# `cache/analysis/<key>`, `cache/gradle`, `plugins/`, `results/` and `project/`. On colima it must be under $HOME,
# the only directory the VM shares. The exit status is Qodana's own: 0 when clean, 255 when the problems
# exceed `failThreshold`. The launcher itself exits 1 for a refusal or when no image could be pulled in two attempts,
# and 2 for a usage error or a malformed QODANA_PULL_TIMEOUT_SECONDS.
set -euo pipefail

# The one accepted form of the `linter:` value in qodana.yaml; it comes from pull request content.
readonly LINTER_PATTERN='^jetbrains/qodana-jvm-community:[0-9]{4}\.[0-9]+@sha256:[0-9a-f]{64}$'
# The only plugin the gate may mount, and the accepted forms of its pinned version and checksum.
readonly PLUGIN_ID='io.axoniq.ide.intellij'
readonly VERSION_PATTERN='^[0-9]+(\.[0-9]+){1,3}$'
readonly SHA256_PATTERN='^[0-9a-f]{64}$'

# The vendored Claude Code settings schema: the one accepted form of the pinned source (a SchemaStore raw URL at a full
# commit) and the one reference that `.claude/settings.json` may name as its `$schema`.
readonly SCHEMA_SOURCE_PATTERN='^https://raw\.githubusercontent\.com/SchemaStore/schemastore/[0-9a-f]{40}/src/schemas/json/claude-code-settings\.json$'
readonly SCHEMA_REFERENCE='../config/json-schemas/claude-code-settings.json'
readonly SCHEMA_COPY='config/json-schemas/claude-code-settings.json'
readonly SCHEMA_PIN='config/json-schemas/claude-code-settings.properties'

# Prints the value of the key that occurs exactly once in the pin file given as the first argument.
pin_value() {
  local file="$1" key="$2" count
  count="$(grep -c "^${key}=" "${file}" || true)"
  if [[ "${count}" != 1 ]]; then
    echo "qodana: ${file#"${project_dir}"/} must contain ${key}= exactly once" >&2
    exit 1
  fi
  sed -n "s/^${key}=//p" "${file}"
}

# Prints the SHA-256 of a file with whichever of sha256sum and shasum exists.
sha256_of() {
  if command -v sha256sum >/dev/null; then
    sha256sum "$1" | cut -d' ' -f1
  elif command -v shasum >/dev/null; then
    shasum -a 256 "$1" | cut -d' ' -f1
  else
    echo "qodana: neither sha256sum nor shasum is on PATH" >&2
    exit 1
  fi
}

# Makes the engine hold the image given as the first argument, which the caller has checked against LINTER_PATTERN. An
# image that is already there is not pulled. Otherwise `docker pull` runs under `timeout` for at most the number of
# seconds given as the second argument, and one more time at once when that attempt fails or runs out of time. Two
# failed attempts end the script with exit 1.
ensure_image() {
  local image="$1" seconds="$2" attempt started status
  if docker image inspect "${image}" >/dev/null 2>&1; then
    return 0
  fi
  echo "qodana: pulling ${image} (time limit per attempt: ${seconds} s)" >&2
  for attempt in 1 2; do
    started="${SECONDS}"
    status=0
    timeout --foreground "${seconds}" docker pull "${image}" || status=$?
    if [[ "${status}" -eq 0 ]]; then
      echo "qodana: pulled ${image} in $((SECONDS - started)) seconds" >&2
      return 0
    fi
    if [[ "${status}" -eq 124 ]]; then
      echo "qodana: pull attempt ${attempt} of 2 hit the time limit of ${seconds} s" >&2
    else
      echo "qodana: pull attempt ${attempt} of 2 failed with status ${status}" >&2
    fi
    if [[ "${attempt}" -eq 1 ]]; then
      echo "qodana: trying once more" >&2
    fi
  done
  echo "qodana: could not pull ${image} in two attempts; the registry may be unavailable." >&2
  echo "qodana: rerun later, or on a slow connection raise QODANA_PULL_TIMEOUT_SECONDS, the seconds one attempt may take" >&2
  exit 1
}

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
work_dir="${QODANA_WORK_DIR:-${XDG_CACHE_HOME:-${HOME}/.cache}/axon5-dcb-courses/qodana}"

if [[ $# -gt 1 ]]; then
  echo "qodana: usage: scripts/qodana.sh [project-dir]" >&2
  exit 2
fi

# The time one attempt to pull the image may take. It comes from the caller's environment, so it is validated first.
pull_timeout="${QODANA_PULL_TIMEOUT_SECONDS-300}"
if ! [[ "${pull_timeout}" =~ ^[1-9][0-9]*$ ]]; then
  echo "qodana: QODANA_PULL_TIMEOUT_SECONDS must be a positive whole number of seconds without leading zeros" >&2
  exit 2
fi

if [[ $# -eq 0 ]]; then
  project_dir="${work_dir}/project"
  rm -rf -- "${project_dir}"
  mkdir -p "${project_dir}"
  git -C "${root}" archive --format=tar HEAD | tar -x -C "${project_dir}"
  echo "qodana: analysing the committed HEAD $(git -C "${root}" rev-parse --short HEAD)" >&2
else
  project_dir="$(cd "$1" && pwd)"
fi

if [[ -e "${project_dir}/.idea" ]]; then
  echo "qodana: refusing to analyse a directory that already contains .idea/" >&2
  exit 1
fi

if [[ ! -f "${project_dir}/qodana.yaml" ]]; then
  echo "qodana: qodana.yaml is missing from the project directory" >&2
  exit 1
fi

# The Claude Code settings schema. JsonSchemaCompliance validates `.claude/settings.json` against the schema its
# `$schema` names, so the gate must neither read a remote document nor a copy that differs from the reviewed one. The
# pin, the copy and the settings come from the analysed tree, so they are checked here, before Docker starts: all three
# are regular files, the pin names a SchemaStore raw URL at a full commit and a SHA-256, the copy has that SHA-256, and
# `$schema` is the one proven relative reference. Nothing is downloaded or executed from these values.
for schema_file in "${SCHEMA_PIN}" "${SCHEMA_COPY}" .claude/settings.json; do
  if [[ -L "${project_dir}/${schema_file}" || ! -f "${project_dir}/${schema_file}" ]]; then
    echo "qodana: ${schema_file} must be a regular file" >&2
    exit 1
  fi
done
schema_source="$(pin_value "${project_dir}/${SCHEMA_PIN}" source)"
schema_sha256="$(pin_value "${project_dir}/${SCHEMA_PIN}" sha256)"
if ! [[ "${schema_source}" =~ ${SCHEMA_SOURCE_PATTERN} ]]; then
  echo "qodana: the source in ${SCHEMA_PIN} must be a raw.githubusercontent.com URL of claude-code-settings.json in SchemaStore at a full 40-character commit" >&2
  exit 1
fi
if ! [[ "${schema_sha256}" =~ ${SHA256_PATTERN} ]]; then
  echo "qodana: the sha256 in ${SCHEMA_PIN} must be 64 lower-case hexadecimal characters" >&2
  exit 1
fi
schema_actual_sha256="$(sha256_of "${project_dir}/${SCHEMA_COPY}")"
if [[ "${schema_actual_sha256}" != "${schema_sha256}" ]]; then
  echo "qodana: ${SCHEMA_COPY} has SHA-256 ${schema_actual_sha256}, the pin expects ${schema_sha256}" >&2
  exit 1
fi
schema_lines="$(grep -c '"[$]schema"' "${project_dir}/.claude/settings.json" || true)"
schema_reference="$(sed -nE 's/^[[:space:]]*"[$]schema":[[:space:]]*"([^"]*)",?[[:space:]]*$/\1/p' "${project_dir}/.claude/settings.json" | head -n 1)"
if [[ "${schema_lines}" != 1 || "${schema_reference}" != "${SCHEMA_REFERENCE}" ]]; then
  echo "qodana: .claude/settings.json must contain exactly one \"\$schema\" line, and it must name ${SCHEMA_REFERENCE}" >&2
  exit 1
fi

# The committed entry-point list becomes the project's `.idea/misc.xml`; its blob keys the analysis cache.
entry_points="${project_dir}/.qodana/entry-points.xml"
cache_key="no-entry-points"
if [[ -L "${entry_points}" ]]; then
  echo "qodana: .qodana/entry-points.xml must be a regular file, not a symbolic link" >&2
  exit 1
fi
if [[ -f "${entry_points}" ]]; then
  mkdir -p -- "${project_dir}/.idea"
  cp -- "${entry_points}" "${project_dir}/.idea/misc.xml"
  cache_key="$(git hash-object -- "${entry_points}")"
  if ! [[ "${cache_key}" =~ ^[0-9a-f]{40,64}$ ]]; then
    echo "qodana: could not hash .qodana/entry-points.xml" >&2
    exit 1
  fi
fi

linter="$(sed -nE 's/^linter:[[:space:]]+([^[:space:]]+).*/\1/p' "${project_dir}/qodana.yaml" | head -n 1)"
if ! [[ "${linter}" =~ ${LINTER_PATTERN} ]]; then
  echo "qodana: qodana.yaml must pin linter as jetbrains/qodana-jvm-community:<year.minor>@sha256:<digest>" >&2
  exit 1
fi

if ! command -v docker >/dev/null; then
  echo "qodana: docker is not on PATH; install a Docker-compatible engine (see docs/tooling.md)" >&2
  exit 1
fi
if ! command -v timeout >/dev/null; then
  echo "qodana: timeout is not on PATH" >&2
  exit 1
fi

# The Axon Framework plugin: read the pin from the analysed tree, download exactly that version, verify the zip
# against the pinned SHA-256 before anything is unpacked, and mount the unpacked plugin read-only. The endpoint and the
# one allowed plugin id are fixed here, so pull request content cannot redirect the download.
pin_file="${project_dir}/.qodana/axon-plugin.properties"
if [[ -L "${pin_file}" || ! -f "${pin_file}" ]]; then
  echo "qodana: .qodana/axon-plugin.properties must be a regular file" >&2
  exit 1
fi

plugin_id="$(pin_value "${pin_file}" id)"
plugin_version="$(pin_value "${pin_file}" version)"
plugin_sha256="$(pin_value "${pin_file}" sha256)"
if [[ "${plugin_id}" != "${PLUGIN_ID}" ]]; then
  echo "qodana: the plugin id must be ${PLUGIN_ID}, not ${plugin_id}" >&2
  exit 1
fi
if ! [[ "${plugin_version}" =~ ${VERSION_PATTERN} ]]; then
  echo "qodana: the plugin version must be dotted numbers such as 0.10.1" >&2
  exit 1
fi
if ! [[ "${plugin_sha256}" =~ ${SHA256_PATTERN} ]]; then
  echo "qodana: the plugin sha256 must be 64 lower-case hexadecimal characters" >&2
  exit 1
fi
for tool in curl unzip; do
  if ! command -v "${tool}" >/dev/null; then
    echo "qodana: ${tool} is not on PATH" >&2
    exit 1
  fi
done

plugins_dir="${work_dir}/plugins"
plugin_zip="${plugins_dir}/${plugin_id}-${plugin_version}.zip"
mkdir -p "${plugins_dir}"
if [[ ! -f "${plugin_zip}" || "$(sha256_of "${plugin_zip}")" != "${plugin_sha256}" ]]; then
  rm -f -- "${plugin_zip}"
  download="$(mktemp "${plugins_dir}/download.XXXXXX")"
  curl --fail --silent --show-error --location --proto '=https' --tlsv1.2 --output "${download}" \
    "https://plugins.jetbrains.com/plugin/download?pluginId=${plugin_id}&version=${plugin_version}"
  downloaded_sha256="$(sha256_of "${download}")"
  if [[ "${downloaded_sha256}" != "${plugin_sha256}" ]]; then
    rm -f -- "${download}"
    echo "qodana: the ${plugin_id} ${plugin_version} zip has SHA-256 ${downloaded_sha256}, the pin expects ${plugin_sha256}" >&2
    exit 1
  fi
  mv -- "${download}" "${plugin_zip}"
fi

plugin_dir="${plugins_dir}/unpacked"
rm -rf -- "${plugin_dir}"
mkdir -p "${plugin_dir}"
unzip -q "${plugin_zip}" -d "${plugin_dir}"
if [[ "$(find "${plugin_dir}" -mindepth 1 -maxdepth 1 | wc -l | tr -d ' ')" != 1 || ! -d "${plugin_dir}/IdeaPlugin/lib" ]]; then
  echo "qodana: the plugin zip must contain exactly one top-level directory IdeaPlugin with a lib/ directory" >&2
  exit 1
fi

ensure_image "${linter}" "${pull_timeout}"

analysis_cache="${work_dir}/cache/analysis/${cache_key}"
gradle_cache="${work_dir}/cache/gradle"

# The analysis cache is emptied before every run. Measured on this project: on a warm analysis cache Qodana
# skips the Gradle sync, keeps the cached project model and reports 93 false "Unresolved reference" findings in
# the precompiled script plugins of build-logic, while an empty one syncs Gradle in about two minutes and
# reports none. The Gradle home in `cache/gradle` is what makes a run cheap, and it is kept.
rm -rf -- "${work_dir}/results" "${analysis_cache}"
mkdir -p "${work_dir}/results" "${analysis_cache}" "${analysis_cache}/gradle" "${gradle_cache}"

# No -e variables and no token are passed: there is no Qodana Cloud and nothing is uploaded. The profile
# comes from qodana.yaml only; a command-line profile would override it.
exec docker run --rm --pull never \
  --user "$(id -u):$(id -g)" \
  --volume "${project_dir}:/data/project" \
  --volume "${analysis_cache}:/data/cache" \
  --volume "${gradle_cache}:/data/cache/gradle" \
  --volume "${plugin_dir}/IdeaPlugin:/opt/idea/plugins/IdeaPlugin:ro" \
  --volume "${work_dir}/results:/data/results" \
  "${linter}" \
  scan --print-problems --property=idea.headless.enable.statistics=false
