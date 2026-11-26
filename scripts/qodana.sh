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
# QODANA_WORK_DIR defaults to ${XDG_CACHE_HOME:-$HOME/.cache}/axon5-dcb-courses/qodana and holds
# `cache/analysis/<key>`, `cache/gradle`, `plugins/`, `results/` and `project/`. On colima it must be under $HOME,
# the only directory the VM shares. The exit status is Qodana's own: 0 when clean, 255 when the problems
# exceed `failThreshold`.
set -euo pipefail

# The one accepted form of the `linter:` value in qodana.yaml; it comes from pull request content.
readonly LINTER_PATTERN='^jetbrains/qodana-jvm-community:[0-9]{4}\.[0-9]+@sha256:[0-9a-f]{64}$'
# The only plugin the gate may mount, and the accepted forms of its pinned version and checksum.
readonly PLUGIN_ID='io.axoniq.ide.intellij'
readonly VERSION_PATTERN='^[0-9]+(\.[0-9]+){1,3}$'
readonly SHA256_PATTERN='^[0-9a-f]{64}$'

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
work_dir="${QODANA_WORK_DIR:-${XDG_CACHE_HOME:-${HOME}/.cache}/axon5-dcb-courses/qodana}"

if [[ $# -gt 1 ]]; then
  echo "qodana: usage: scripts/qodana.sh [project-dir]" >&2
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

# The Axon Framework plugin: read the pin from the analysed tree, download exactly that version, verify the zip
# against the pinned SHA-256 before anything is unpacked, and mount the unpacked plugin read-only. The endpoint and the
# one allowed plugin id are fixed here, so pull request content cannot redirect the download.
pin_file="${project_dir}/.qodana/axon-plugin.properties"
if [[ -L "${pin_file}" || ! -f "${pin_file}" ]]; then
  echo "qodana: .qodana/axon-plugin.properties must be a regular file" >&2
  exit 1
fi

# Prints the value of the key that occurs exactly once in the pin file.
pin_value() {
  local key="$1" count
  count="$(grep -c "^${key}=" "${pin_file}" || true)"
  if [[ "${count}" != 1 ]]; then
    echo "qodana: .qodana/axon-plugin.properties must contain ${key}= exactly once" >&2
    exit 1
  fi
  sed -n "s/^${key}=//p" "${pin_file}"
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

plugin_id="$(pin_value id)"
plugin_version="$(pin_value version)"
plugin_sha256="$(pin_value sha256)"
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
exec docker run --rm \
  --user "$(id -u):$(id -g)" \
  --volume "${project_dir}:/data/project" \
  --volume "${analysis_cache}:/data/cache" \
  --volume "${gradle_cache}:/data/cache/gradle" \
  --volume "${plugin_dir}/IdeaPlugin:/opt/idea/plugins/IdeaPlugin:ro" \
  --volume "${work_dir}/results:/data/results" \
  "${linter}" \
  scan --print-problems --property=idea.headless.enable.statistics=false
