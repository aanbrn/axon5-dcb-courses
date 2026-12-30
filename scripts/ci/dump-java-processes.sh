#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Writes a snapshot of every JVM of the current user into a directory: the thread dump with lock information, the
# command line, the Metaspace and the heap summary of each, the process table of those JVMs, and, when a TestKit home is
# given, the TestKit daemon logs and fatal error logs. The `functional-test` job of .github/workflows/ci.yml runs it 18
# minutes into the build-logic TestKit suite as a watchdog and again after a failed or cancelled suite, and uploads the
# directory as the `functional-test-diagnostics` artifact.
#
# Why. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where:
# Gradle writes the XML results only when a Test task ends, and the post-job cleanup killed the test workers and the
# fixture daemons without a trace. A thread dump of every live JVM while the hang lasts shows which test waits on what;
# docs/adr/0033-execution-of-the-build-logic-testkit-suite.md (The hang diagnostics) records the decision.
#
# What it never does: print the content of a dump or a log (standard output gets only fixed progress lines), ask a JVM
# for its system properties or environment, copy a heap dump (`*.hprof`), let a failing or hanging jcmd call end the
# script (each call is bounded by `timeout 30` and its error goes into that JVM's file), or leave its `sleep` behind
# when a TERM ends the wait of `--after`.
#
# Usage: dump-java-processes.sh [--after <seconds>] <output-dir> [<testkit-home>]
#
#   --after <seconds>  wait that long before the snapshot (a non-negative integer)
#   <output-dir>       created when missing; receives jcmd-l.txt, ps.txt, <pid>.threads.txt, <pid>.command-line.txt,
#                      <pid>.metaspace.txt and <pid>.heap.txt
#   <testkit-home>     a TestKit home whose test-kit-daemon/**/*.log and hs_err_pid*.log files are copied below
#                      <output-dir>/testkit-home; hs_err_pid*.log files below ./build-logic go to <output-dir>/build-logic
#
# Environment:
#   JAVA_HOME  when it holds bin/jcmd, that jcmd is used; otherwise the one on PATH
#
# Exit codes: 0 after a valid command line, whatever the JVMs answered; 2 for a usage error; 143 when a TERM ends the
# wait.
set -euo pipefail

usage() {
  echo "usage: dump-java-processes.sh [--after <seconds>] <output-dir> [<testkit-home>]" >&2
  exit 2
}

delay=''
if [[ ${1:-} == --after ]]; then
  [[ $# -ge 2 && $2 =~ ^[0-9]+$ ]] || usage
  delay=$2
  shift 2
fi
[[ $# -ge 1 && $# -le 2 && -n $1 ]] || usage
out=$1
testkit_home=${2:-}

# The wait runs `sleep` as a child and waits for it, so a TERM interrupts `wait` at once and the trap ends the child.
if [[ -n $delay ]]; then
  sleep "$delay" &
  sleeper=$!
  trap 'kill "$sleeper" 2>/dev/null || true; exit 143' TERM INT
  wait "$sleeper" || true
  trap - TERM INT
fi

mkdir -p "$out"

jcmd=''
if [[ -n ${JAVA_HOME:-} && -x $JAVA_HOME/bin/jcmd ]]; then
  jcmd=$JAVA_HOME/bin/jcmd
elif command -v jcmd >/dev/null 2>&1; then
  jcmd=$(command -v jcmd)
fi

# bounded <file> <command...>: runs the command for at most 30 seconds with both streams appended to the file, and
# records a failure in the same file instead of ending the script.
bounded() {
  local file=$1 status=0
  shift
  timeout 30 "$@" >>"$file" 2>&1 || status=$?
  if [[ $status -ne 0 ]]; then
    echo "dump-java-processes: the command ended with status $status" >>"$file"
  fi
}

pids=()
if [[ -z $jcmd ]]; then
  echo "dump-java-processes: no jcmd in JAVA_HOME or on PATH" >"$out/jcmd-l.txt"
else
  bounded "$out/jcmd-l.txt" "$jcmd" -l
  # `jcmd -l` lists `<pid> <main class or jar> [arguments]`; jcmd's own entry is skipped.
  while read -r pid main _; do
    if [[ $pid =~ ^[0-9]+$ && $main != *sun.tools.jcmd.JCmd ]]; then
      pids+=("$pid")
    fi
  done <"$out/jcmd-l.txt"
fi

for pid in ${pids[@]+"${pids[@]}"}; do
  bounded "$out/$pid.threads.txt" "$jcmd" "$pid" Thread.print -l
  bounded "$out/$pid.command-line.txt" "$jcmd" "$pid" VM.command_line
  bounded "$out/$pid.metaspace.txt" "$jcmd" "$pid" VM.metaspace
  bounded "$out/$pid.heap.txt" "$jcmd" "$pid" GC.heap_info
done

if [[ ${#pids[@]} -gt 0 ]]; then
  # `etime` rather than `etimes`, which the ps of macOS lacks.
  bounded "$out/ps.txt" ps -o pid,ppid,etime,rss,args -p "$(
    IFS=,
    echo "${pids[*]}"
  )"
fi

# copy_logs <source-root> <target-root> <find-predicate...>: copies the matching regular files below the source root to
# the same relative paths below the target root.
copy_logs() {
  local source=$1 target=$2 file relative
  shift 2
  [[ -d $source ]] || return 0
  {
    find "$source" -type f \( "$@" \) -print0 2>/dev/null || true
  } | while IFS= read -r -d '' file; do
    relative=${file#"$source"/}
    mkdir -p "$target/$(dirname "$relative")"
    cp "$file" "$target/$relative" 2>/dev/null || true
  done
}

copied=0
if [[ -n $testkit_home ]]; then
  copy_logs "$testkit_home" "$out/testkit-home" -path '*/test-kit-daemon/*' -name '*.log' -o -name 'hs_err_pid*.log'
fi
copy_logs build-logic "$out/build-logic" -name 'hs_err_pid*.log'
if [[ -d $out/testkit-home || -d $out/build-logic ]]; then
  copied=$(find "$out/testkit-home" "$out/build-logic" -type f 2>/dev/null | grep -c . || true)
fi

echo "dump-java-processes: dumped ${#pids[@]} JVM(s) and copied $copied log file(s) into $out"
