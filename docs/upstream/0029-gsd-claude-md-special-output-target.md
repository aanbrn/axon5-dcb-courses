---
id: "UP-0029"
product: "gsd"
product-version: "1.24.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-09"
---

# UP-0029: GSD generate-claude-md hangs or fails on a FIFO or /dev/stdout output

## Symptom

A user runs `gsd-tools generate-claude-md --output <path>` with a path that is not a regular file. The path is
`/dev/stdout`, to print the generated instruction file into a pipe, or a FIFO (a named pipe) that another process reads.
On the published 1.24.0 package, on macOS (Node.js v24.20.0, arm64), the command does not write:

- `--output` naming a FIFO that a `cat` reader holds open: the command never returns (killed after 10 s) and the reader
  receives nothing. With no reader the outcome is the same.
- `--output /dev/stdout` or `/dev/fd/1` with stdout a pipe of a Node.js parent process, which is how a Node.js program
  runs a command with captured output: the command never returns.
- `--output /dev/stdout` with stdout a shell pipe (`| cat`), redirected with `>` to a file or appended with `>>` to a
  GSD-managed file: exit 1 with `EACCES: permission denied, open '/dev/stdout'`.
- `--output /dev/stdout` on a pseudo terminal: the command never returns.

`generate-claude-profile --output` shows the same on the same targets. `write-profile --output` and
`generate-dev-preferences --output` do not: they return exit 0 and write to the FIFO, to the Node.js pipe and to the
shell pipe, so the defect is in the two commands and not in the shared write.

Upstream promises the opposite. The 1.21.0 changelog entry for #5759 (#5932) says that "a user-chosen `--output` device
or pipe such as /dev/stdout is still written, through the descriptor it names rather than by reopening the path, waiting
without a time limit for a slow reader", and the body of #5932 says that `profile-output --output` to `/dev/stdout`,
`/dev/stderr` or a FIFO "still works". The shared write honours that promise through `allowSpecialTarget`; the two
commands read the target through `platformReadSync` before the write, and `generate-claude-md` reads it again after the
write, and that plain read blocks on a FIFO and fails or blocks on `/dev/stdout`.

Found on 2026-12-08 in quick task 261208-uli. Its parity probe of the fix that
[UP-0022](0022-gsd-claude-md-link-mode-relative-imports.md) records (the open pull request #7127) ran `--output
/dev/stdout` and a FIFO against `next` and against the fix and saw the same hang or failure on both, so the fix dropped
its special-target row. The pull request body still says that every output path outside the project, such as
`/dev/stdout`, keeps the output of `next` byte for byte; that holds because there is no output to keep.

Versions: the published 1.24.0 package (probed), `next` at faed5d916c4b076035483eda3408cf07bf48f7a1 (code read) and the
#7127 head fb9e3b073d76da44feaa1f29c764030d1dcb84dd (probed in the second step of this record). Impact on this
repository: none in code; no workflow passes `--output` to these commands. `gsd` has no key that the dependency-update
advisory compares, so the advisory never names this record.

## Minimal reproduction

Run on 2026-12-09 on macOS 27.2.1 (Node.js v24.20.0) with the unpacked 1.24.0 package (`<pkg>`, from `npm pack
@opengsd/gsd-core@1.24.0`; the tarball integrity equals the registry value). The installer and `npx` were not run; the
draft names `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`, whose bin target is the same
`gsd-core/bin/gsd-tools.cjs`.

1. User path. In an empty directory with `git init` and a fresh `HOME`, create `.planning/PROJECT.md` with an H1 and a
   `## What This Is` paragraph, then run each command with a hard limit of 8 seconds. The control writes a regular file;
   the other two are the defect. Shell job-control lines are left out.

   ```text
   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output .claude/CLAUDE.md
   { "claude_md_path": "<project>/.claude/CLAUDE.md", "action": "created", ... }
   exit=0

   $ mkfifo out.md; cat out.md > got.txt &
   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output out.md
   exit=137 (killed after 8 s)
   reader still waiting after the command was killed; bytes in got.txt: 0

   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output /dev/stdout | cat
   (stdout through the pipe ends here)
   exit=1
   stderr first line: Error: capability command "generate-claude-md" router "routeGenerateClaudeMd" in module
   "profile-pipeline-command-router.cjs" threw: EACCES: permission denied, open '/dev/stdout'
   ```

   The contrast `write-profile --input analysis.json --output /dev/stdout | cat` prints the profile and exits 0.

2. Probe. A script runs each command with `NODE_OPTIONS=--require` of a preload that appends one line to a file before
   it delegates a call of `fs.openSync`, `fs.readFileSync`, `fs.statSync`, `fs.lstatSync`, `fs.realpathSync`,
   `fs.writeSync` or `fs.writeFileSync` on the target path or on descriptors 0 to 2, with the first two stack frames
   inside the build. Every case runs in a fresh project with `HOME` set inside it and is killed after 10 seconds with
   its process group. The Node.js pipe is a pipe of the parent process (`stdio: 'pipe'`). The shell pipe is `| cat`
   into a file, with the exit status of the command written to a separate file. The pseudo terminal is `pty.spawn` of
   Python 3. Results on the 1.24.0 package, macOS (33 cases; "hang" means killed after 10 seconds):

   | Target and stdout                     | `generate-claude-md`            | `generate-claude-profile` | `write-profile`          | `generate-dev-preferences` |
   | ------------------------------------- | ------------------------------- | ------------------------- | ------------------------ | -------------------------- |
   | regular file (control)                | exit 0                          | exit 0                    | exit 0                   | exit 0                     |
   | FIFO, `cat` reader started first      | hang, reader got 0 bytes        | hang, reader got 0 bytes  | exit 0, reader got file  | exit 0, reader got file    |
   | FIFO, no reader                       | hang                            | hang                      | exit 1 `ENXIO`           | exit 1 `ENXIO`             |
   | `/dev/stdout`, Node.js pipe           | hang                            | hang                      | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/fd/1`, Node.js pipe             | hang                            | hang                      | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/stdout`, shell pipe             | exit 1 `EACCES`                 | exit 1 `EACCES`           | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/stdout`, `>` to a file          | exit 1 `EACCES`                 | exit 1 `EACCES`           | exit 0, file written     | exit 0, file written       |
   | `/dev/stdout`, `>>` to a managed file | exit 1 `EACCES`, file unchanged | not run                   | not run                  | not run                    |
   | `/dev/stdout`, pseudo terminal        | hang                            | not run                   | not run                  | not run                    |

   Where the contrast commands write to a pipe or a redirected file, the target receives the written file followed by
   the JSON result object of the command (2967 bytes for `write-profile`: the 2758-byte profile and 209 bytes of JSON),
   as the CLI flushes its own stdout writes after the command has run.

3. Trace. The last line before each hang names the blocking call, in the built file `profile-output.cjs` of the package
   (source lines in the Root cause section):

   ```text
   generate-claude-md, FIFO with a reader (hang):
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1092
   generate-claude-md, /dev/stdout into a Node.js pipe (hang):
     readFileSync path=/dev/stdout flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1092
   generate-claude-md, /dev/stdout into a shell pipe (exit 1): the same call, then the error write
     readFileSync path=/dev/stdout flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1092
   generate-claude-profile, FIFO with a reader (hang):
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:976
   ```

   `generate-claude-md` reads the target a second time after its write. To see that read on its own, the preload can
   answer the first read of the target as absent (an instrumentation, not a product behaviour). Then the FIFO reader
   receives the whole file (1696 bytes), and the command still hangs, on the read after the write:

   ```text
   generate-claude-md, FIFO with a reader, first read answered as absent (hang):
     readFileSync path=<project>/out/pipe.md flag=utf-8 SKIPPED-BY-PROBE at ...:2383 < profile-output.cjs:1092
     openSync path=<project>/out/pipe.md flags=131077+O_NONBLOCK at ...:1796 < shell-command-projection.cjs:2082
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1166
   ```

   With `/dev/stdout` and the first read answered as absent, the Node.js pipe hangs at that second read and the shell
   pipe fails there with the same `EACCES`; fixing only the first read would leave both.

4. Which step blocks on macOS when a Node.js child reads its own `/dev/stdout` (stdout a Node.js pipe): a child that
   calls `fs.openSync('/dev/stdout', 'r')` gets a descriptor at once (`fstat`: `isSocket=true`), and the following
   `fs.readSync` never returns (killed after 5 s). The open duplicates the socket the parent reads from, so the child
   waits for bytes that only it could write.

## Root cause

`src/profile-output.cts` on `next` at faed5d916c4b076035483eda3408cf07bf48f7a1 (a 10-character prefix from here on):

- Line 25 imports `platformReadSync` under the name `safeReadFile`, next to `platformWriteSync` and `platformEnsureDir`.
- `cmdGenerateClaudeMd` (line 1134) reads the target before it decides between creating, skipping and updating it, at
  line 1226 (`existingContent = safeReadFile(outputPath)`), writes it at lines 1241 and 1298 with
  `allowSpecialTarget: Boolean(options.output)`, and reads it back at line 1301 to compute `profile_status` from
  `finalContent`, which holds the result of `safeReadFile(outputPath)`.
- `cmdGenerateClaudeProfile` (line 972) carries the comment "Only a path the user typed after --output may be a device
  or pipe (/dev/stdout); the global and config-derived targets keep refusing special files (#5759)." at line 1098,
  reads the target at line 1101 (`existingContent = safeReadFile(targetPath)`) and writes it at lines 1117 and 1120 with
  `allowSpecialTarget: userChosenTarget`. It does not read the target after the write.
- `cmdWriteProfile` (write at line 777) and `cmdGenerateDevPreferences` (write at line 960) pass the same flag and do
  not read the target first. They are the contrast of the probes, and `git grep allowSpecialTarget -- src` finds no
  other caller of `platformWriteSync` with the flag, so no other caller reads its target before the write.

`src/shell-command-projection.cts` at the same commit:

- `platformReadSync` (line 2524) is `fs.readFileSync(filePath, encoding)` and maps only `ENOENT` to `null`. It does not
  open non-blocking and does not check the file type. The built line `shell-command-projection.cjs:2383` of the traces
  is this call. By contrast `platformReadBytesSync` (line 2502) opens with `O_NONBLOCK` and refuses a non-regular file
  with `ENXIO`, and `readPriorMarkdown` (line 1655) opens with `O_NONBLOCK`.
- `platformWriteSync` (line 2057) classifies the target when `allowSpecialTarget` is set (lines 2222 to 2262): a
  character device, a FIFO or one of the descriptor aliases (`descriptorAliasFd`, line 1997: `/dev/stdout`,
  `/dev/stderr`, `/dev/fd/0` to `/dev/fd/2`, `/proc/self/fd/0` to `/proc/self/fd/2`) is written in place, an alias
  through the descriptor number it names and never reopened by path. The documentation of the option (around line 1486)
  says "A descriptor alias is never reopened by path" and "A FIFO needs a reader (ENXIO otherwise)". The callers' reads
  never reach this classification.

Mechanism, as the probes confirm it on macOS (Linux follows in the second step of this record):

- FIFO: `fs.readFileSync` opens the path for reading, which blocks until a writer opens it. The reader of the user is
  also waiting for the command to write, so neither side moves. With no reader the pre-read blocks the same way.
- `/dev/stdout` into a Node.js pipe: the open duplicates the socket the parent holds and the read waits for bytes that
  only this process would write (step 4 of the reproduction).
- `/dev/stdout` into a shell pipe or a redirect: opening `/dev/stdout` for reading reopens a descriptor that the shell
  opened write-only, which fails with `EACCES` on macOS. This refutes the expectation that a `>` redirect would let the
  pre-read see the truncated empty file and report "no GSD markers" instead of writing; on macOS the read fails first.
  Likewise `>>` onto a GSD-managed file does not append an updated copy; the command fails before any write and the file
  is unchanged.
- `platformReadSync` passes every error but `ENOENT` on, so a failed open reaches the command router and ends as exit 1.

History (`git log -S` in a worktree of `next`): `safeReadFile(outputPath)` entered `generate-claude-md` with the
developer profiling pipeline on 2026-03-16 (4cf6c04a3), already before and after the write. The target read of
`generate-claude-profile` was a plain `fs.readFileSync(targetPath, 'utf-8')` before the platform seam migration of
2026-05-13 (439d9ceac) renamed it. The flag `allowSpecialTarget` reached `src/profile-output.cts` with the merge of
#5932 on 2026-11-08 (a00b42e65), which changed the writes and no read of these commands.

At the v1.24.0 commit 9302bb79b05978f2f061cbaf0cfe4e9929dac960 the same code is at
[`cmdGenerateClaudeProfile` pre-read](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1088),
[`cmdGenerateClaudeMd` pre-read](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1211),
[its writes](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1283),
[its read after the write](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1286)
and
[`platformReadSync`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L2520).

Tests: only `platformWriteSync`-level cases cover a special target, in
`tests/config-loader-bounded-read.platform.test.cjs` ("a user-chosen character device (allowSpecialTarget) is written in
place", "a user-chosen /dev/stdout (allowSpecialTarget) reaches the captured stdout", "/dev/fd/1 (an inherited pipe or
socket descriptor) is written through the descriptor", "a FIFO with no reader is refused with ENXIO even with
allowSpecialTarget"). The command-level tests of the four commands (`tests/claude-md.test.cjs`,
`tests/claude-md-path.test.cjs`, `tests/profile-output.test.cjs`) pass `--output` with regular files only, none uses
`mkfifo` or `/dev/stdout`, and no workflow, command, agent or documentation file passes `--output` to these commands
except `gsd-core/workflows/new-project.md`, which passes the instruction file path. So nothing runs the promise at the
command level.

## Workaround

None in code. For users: write to a regular file and print it, as in `gsd-tools generate-claude-md --output out.md &&
cat out.md`. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted and to
`fixed-upstream` when a GSD release writes a FIFO with a reader and `/dev/stdout` into a pipe for `generate-claude-md`
and `generate-claude-profile`.

## How to verify removal

Run the probe of the minimal reproduction with the release. Expected: for both commands the FIFO with a reader, the
Node.js pipe, the shell pipe and the `>` redirect return exit 0 and the target receives the generated instruction file
(the pipe followed by the JSON result, as for `write-profile`), the FIFO without a reader fails promptly with `ENXIO`
(as `write-profile` does) and no case hangs.

## Prior reports

Searched on 2026-12-09 in open-gsd/gsd-core, GET requests only: issues in every state with
`gh search issues --include-prs=false --limit 100`, pull requests in every state with `gh search prs --limit 100`, and
Discussions with the GraphQL `search` of type `DISCUSSION` (Discussions are enabled), for each of "/dev/stdout" (33
issues, 63 pull requests, 1 discussion), "dev stdout" (1, 4, 1), "stdout output" (1, 1, 1), "output pipe" (0, 1, 1),
"FIFO" (13, 39, 0), "named pipe" (2, 4, 1), `allowSpecialTarget` (0, 1, 0), `safeReadFile` (4, 3, 0), `platformReadSync`
(11, 24, 0), "special target" (1, 0, 0), "ENXIO" (1, 6, 0), "EACCES" (20, 53, 0), "generate-claude-md output" (2, 0, 0),
"generate-claude-md hang" (0, 0, 0), "generate-claude-profile output" (0, 0, 0), "write-profile output" (0, 1, 0),
"profile-output" (100, 100, 1; both lists hit the limit of 100) and "hangs pipe" (0, 0, 0). The hits were read by title
and filtered for commands whose `--output` hangs or fails; the Discord server the README links needs an account and was
not searched. The open and draft pull requests that touch `src/profile-output.cts` or `src/shell-command-projection.cts`
(`gh pr list --state open --json number,title,isDraft,files`, 67 open) are #7127 (link-mode imports), #7103 (`--auto`
under #7040), #7075 (skills table under #7039), #6948, #6923 and #5550; their diffs add no change to the reads of the
output target, to `platformReadSync` or to `allowSpecialTarget` (#6923 replaces `readPriorMarkdown` in the write path
only, #7103 adds an import).

- #5759 (closed 2026-11-08): `resolve-model` hangs when a `config.json` is a FIFO. It reports the unbounded reads of
  `config.json` and names `platformReadSync` ("a plain blocking read") only for the config loader; its triage says that
  changing the shared plain-file reader for its other callers is out of scope. It does not mention `--output`, the
  commands' own reads of their target or `/dev/stdout`. Not a duplicate.
- #5932 (merged 2026-11-08 as a00b42e65b8e9207f909c0432665a0149f0e560b): its fix of #5759. It bounds the config reads
  and hardens `platformWriteSync`; it says "The one exception is the user's own `--output` for `profile-output`
  (`allowSpecialTarget`)", describes the descriptor-alias and FIFO write, and lists as the only user-visible change that
  `profile-output --output` to `/dev/stdout`, `/dev/stderr` or a FIFO "still works". Its regression tests are at the
  `platformWriteSync` level. It is the origin of the promise and does not touch the commands' reads.
- #7037 (open): link mode writes root-relative `@` imports; its triage says "An output path outside the project and
  special targets keep today's output". #7127 is the pull request for it; its body names `/dev/stdout` as an output path
  that keeps the output of `next` byte for byte. Related, not a duplicate: neither reports the hang.
- #5758, #5789 and #5857 (closed): a FIFO hangs the dispatch-isolation sentinel reader, the SUMMARY status reader and
  the `.gsd/.gitignore` writer; each is a different command and file. #5121 (closed): a symlink to `/dev/zero` as a
  `SKILL.md`.
- #7119 (open, our UP-0028): the shared Markdown write changes fenced blocks; unrelated to the target type.

Verdict: no duplicate and no competing pull request; a new Bug Report.
