#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for dump-java-processes.sh. Every case runs the real script in a cleared environment (`env -i`)
# with a stub `jcmd` first on PATH and no JAVA_HOME, so no real JVM is touched, and proves five things: a wrong command
# line exits 2 with the usage line; every listed JVM but jcmd's own entry gets a thread, command-line, Metaspace and
# heap file, and a JVM that jcmd cannot reach gets its error in its file without stopping the others or failing the
# script; the TestKit daemon logs and fatal error logs are copied and heap dumps never are; nothing from a dumped file
# reaches standard output; and `--after` waits before it dumps, while a TERM during the wait ends the script without
# leaving its `sleep` behind.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/dump-java-processes.sh"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# A value that the stub prints into every dump file and that must never reach standard output.
readonly SECRET_MARKER='stub-dump-content-7f3a'

# --- stub jcmd -----------------------------------------------------------------------------------

# jcmd: `jcmd -l` prints $STUB_DIR/jvms and jcmd's own entry; `jcmd <pid> <command...>` prints a line with the pid, the
# command and the marker, unless $STUB_DIR/fail-<pid> exists, in which case it prints an error to standard error and
# exits 1. Every call is appended to $STUB_DIR/calls.
mkdir -p "$TMP/bin"
cat >"$TMP/bin/jcmd" <<STUB
#!/usr/bin/env bash
set -euo pipefail
printf '%s\n' "\$*" >>"\$STUB_DIR/calls"
if [[ \$1 == -l ]]; then
  if [[ -f "\$STUB_DIR/jvms" ]]; then
    cat "\$STUB_DIR/jvms"
  fi
  echo "\$\$ jdk.jcmd/sun.tools.jcmd.JCmd -l"
  exit 0
fi
if [[ -f "\$STUB_DIR/fail-\$1" ]]; then
  echo "\$1: Unable to open socket file: target process not responding" >&2
  exit 1
fi
echo "\$1 \${*:2} $SECRET_MARKER"
STUB
chmod +x "$TMP/bin/jcmd"

# The tools that the script and the stub run.
link_tools "$TMP/tools" bash cat cp dirname find grep mkdir ps sleep timeout

# --- assertion helpers ---------------------------------------------------------------------------

# expect <name> <command...>: passes when the command succeeds; a failure prints the last run's output.
expect() {
  local name=$1
  shift
  if "$@"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $CODE)"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$OUT"
  fi
}

contains() { grep -Fq -- "$1" <<<"$OUT"; }
absent() { ! grep -Fq -- "$1" <<<"$OUT"; }
exit_code_is() { [[ $CODE -eq $1 ]]; }
file_has() { [[ -f $1 ]] && grep -Fq -- "$2" "$1"; }
no_file() { [[ ! -e $1 ]]; }
# absent_call <text>: no call of the stub jcmd in this case carried the text.
absent_call() { [[ -f "$STUB_DIR/calls" ]] && ! grep -Fq -- "$1" "$STUB_DIR/calls"; }
# no_file_named <dir> <pattern>: no file below the directory matches the name pattern.
no_file_named() { [[ -z $(find "$1" -name "$2" -print 2>/dev/null) ]]; }
# dumped <dir> <pid>: the pid has a non-empty thread, command-line, Metaspace and heap file.
dumped() {
  local kind
  for kind in threads command-line metaspace heap; do
    [[ -s "$1/$2.$kind.txt" ]] || return 1
  done
}

# --- scenario helpers ----------------------------------------------------------------------------

CASE=0
STUB_DIR=''
DUMP=''

# new_case: a fresh stub directory and a fresh, not yet existing output directory.
new_case() {
  CASE=$((CASE + 1))
  STUB_DIR="$TMP/case-$CASE"
  DUMP="$STUB_DIR/out"
  mkdir -p "$STUB_DIR"
}

# run_dump <argument...>: runs the script inside the case directory in an environment built from nothing: `env -i` with
# a PATH of the stub and the linked tools and with the case directory is the whole environment, so JAVA_HOME and a real
# jcmd are absent by construction and no real JVM is touched. Sets OUT (both streams) and CODE.
run_dump() {
  CODE=0
  OUT=$(cd "$STUB_DIR" && env -i PATH="$TMP/bin:$TMP/tools" STUB_DIR="$STUB_DIR" bash "$SCRIPT" "$@" 2>&1) || CODE=$?
}

# --- 1. usage ------------------------------------------------------------------------------------

new_case
run_dump
expect "no argument: exits 2" exit_code_is 2
expect "no argument: prints the usage line" contains 'usage: dump-java-processes.sh'
run_dump --after
expect "--after without seconds: exits 2" exit_code_is 2
run_dump --after soon "$DUMP"
expect "--after with a non-number: exits 2" exit_code_is 2
run_dump "$DUMP" "$STUB_DIR" extra
expect "three arguments: exits 2" exit_code_is 2
expect "usage error: writes no output directory" no_file "$DUMP"

# --- 2. no JVM -----------------------------------------------------------------------------------

new_case
run_dump "$DUMP"
expect "no JVM: exits 0" exit_code_is 0
expect "no JVM: writes the process listing" file_has "$DUMP/jcmd-l.txt" 'sun.tools.jcmd.JCmd'
expect "no JVM: dumps no process" no_file_named "$DUMP" '*.threads.txt'

# --- 3. two JVMs, jcmd's own entry skipped ---------------------------------------------------------

new_case
printf '%s\n' '101 org.gradle.launcher.daemon.bootstrap.GradleDaemon 9.9.3' \
  '202 worker.org.gradle.process.internal.worker.GradleWorkerMain Gradle Test Executor 1' >"$STUB_DIR/jvms"
run_dump "$DUMP"
expect "two JVMs: exits 0" exit_code_is 0
expect "two JVMs: dumps the first" dumped "$DUMP" 101
expect "two JVMs: dumps the second" dumped "$DUMP" 202
expect "two JVMs: prints the threads with locks" file_has "$DUMP/101.threads.txt" '101 Thread.print -l'
expect "two JVMs: prints the command line" file_has "$DUMP/202.command-line.txt" '202 VM.command_line'
expect "two JVMs: prints the Metaspace" file_has "$DUMP/202.metaspace.txt" '202 VM.metaspace'
expect "two JVMs: prints the heap" file_has "$DUMP/202.heap.txt" '202 GC.heap_info'
jcmd_pid=$({ sed -n 's/^\([0-9]*\) jdk.jcmd.*/\1/p' "$DUMP/jcmd-l.txt" 2>/dev/null || true; } | head -n 1)
listed_jcmd() { [[ -n $jcmd_pid ]]; }
expect "two JVMs: lists jcmd's own entry" listed_jcmd
expect "two JVMs: does not dump jcmd itself" no_file "$DUMP/$jcmd_pid.threads.txt"
expect "two JVMs: writes the process table" file_has "$DUMP/ps.txt" 'PID'
expect "two JVMs: never asks for system properties" absent_call 'VM.system_properties'
expect "two JVMs: prints nothing from the dumps" absent "$SECRET_MARKER"
expect "two JVMs: names the number of JVMs" contains 'dumped 2 JVM(s)'

# --- 4. one JVM that jcmd cannot reach -------------------------------------------------------------

new_case
printf '%s\n' '303 org.gradle.launcher.daemon.bootstrap.GradleDaemon 9.9.3' '404 GradleWorkerMain' >"$STUB_DIR/jvms"
touch "$STUB_DIR/fail-303"
run_dump "$DUMP"
expect "unreachable JVM: exits 0" exit_code_is 0
expect "unreachable JVM: writes the error into its file" file_has "$DUMP/303.threads.txt" 'target process not responding'
expect "unreachable JVM: still dumps the other" dumped "$DUMP" 404

# --- 5. TestKit home: daemon logs copied, heap dumps not ---------------------------------------------

new_case
home="$STUB_DIR/testkit-home"
mkdir -p "$home/test-kit-daemon/9.9.3" "$STUB_DIR/build-logic/build/tmp"
echo 'daemon log line' >"$home/test-kit-daemon/9.9.3/daemon-1.out.log"
echo 'heap' >"$home/test-kit-daemon/9.9.3/java_pid1.hprof"
echo 'fatal error' >"$STUB_DIR/build-logic/build/tmp/hs_err_pid77.log"
run_dump "$DUMP" "$home"
expect "TestKit home: exits 0" exit_code_is 0
expect "TestKit home: copies the daemon log" file_has "$DUMP/testkit-home/test-kit-daemon/9.9.3/daemon-1.out.log" 'daemon log line'
expect "TestKit home: copies no heap dump" no_file_named "$DUMP" '*.hprof'
expect "TestKit home: copies the fatal error log below build-logic" file_has "$DUMP/build-logic/build/tmp/hs_err_pid77.log" 'fatal error'
expect "TestKit home: prints nothing from the logs" absent 'daemon log line'

# --- 6. --after waits, and a TERM during the wait leaves no sleep behind ---------------------------

new_case
start=$(date +%s)
run_dump --after 1 "$DUMP"
end=$(date +%s)
waited() { [[ $((end - start)) -ge 1 ]]; }
expect "--after 1: exits 0" exit_code_is 0
expect "--after 1: waits at least a second" waited
expect "--after 1: dumps after the wait" file_has "$DUMP/jcmd-l.txt" 'sun.tools.jcmd.JCmd'

new_case
(cd "$STUB_DIR" && exec env -i PATH="$TMP/bin:$TMP/tools" STUB_DIR="$STUB_DIR" bash "$SCRIPT" --after 30 "$DUMP") \
  >"$STUB_DIR/after.log" 2>&1 &
dump_pid=$!
sleeper=''
for _ in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20; do
  sleeper=$(pgrep -P "$dump_pid" sleep || true)
  [[ -z $sleeper ]] || break
  sleep 0.25
done
kill -TERM "$dump_pid" 2>/dev/null || true
CODE=0
wait "$dump_pid" || CODE=$?
sleep 0.5
OUT="script pid $dump_pid, sleep pid ${sleeper:-<none>}: $(cat "$STUB_DIR/after.log")"
found_sleep() { [[ -n $sleeper ]]; }
sleep_gone() { ! kill -0 "$sleeper" 2>/dev/null; }
expect "--after 30 killed: the wait ran a sleep" found_sleep
expect "--after 30 killed: leaves no sleep behind" sleep_gone
expect "--after 30 killed: exits non-zero" test "$CODE" -ne 0
expect "--after 30 killed: dumps nothing" no_file "$DUMP/jcmd-l.txt"

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
