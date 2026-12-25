---
id: "UP-0029"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7129"]
reported: "2026-12-09"
updated: "2026-12-24"
---

# UP-0029: GSD generate-claude-md hangs or fails on a FIFO or /dev/stdout output

## Symptom

A user runs `gsd-tools generate-claude-md --output <path>` with a path that is not a regular file. The path is
`/dev/stdout`, to print the generated instruction file into a pipe, or a FIFO (a named pipe) that another process reads.
On the published 1.24.0 package the command does not write, on macOS (Node.js v24.20.0, arm64) and on Linux (the
`node:24` image, Node.js v24.23.0, Debian 12, arm64, run as root):

- `--output` naming a FIFO that a `cat` reader holds open: the command never returns (killed after 10 s) and the reader
  receives nothing, on both platforms. With no reader the outcome is the same.
- `--output /dev/stdout` or `/dev/fd/1` with stdout a pipe of a Node.js parent process, which is how a Node.js program
  runs a command with captured output: on macOS the command never returns; on Linux it exits 1 with an `ENXIO` error
  ("no such device or address, open '/dev/stdout'").
- `--output /dev/stdout` with stdout a shell pipe (`| cat`): on macOS exit 1 with an `EACCES` error ("permission
  denied, open '/dev/stdout'"); on Linux the command never returns.
- `--output /dev/stdout` redirected with `>` to a file: on macOS the same `EACCES`; on Linux exit 0, but nothing is
  generated: the command reads the file the shell has just truncated, finds no GSD markers and writes its "skipped"
  result into the redirected file. Appended with `>>` to a GSD-managed file: on macOS the same `EACCES` and the file is
  unchanged; on Linux exit 0, and a second copy of the instruction file follows the first (1773 bytes grow to 3927 and
  the file holds two project sections).
- `--output /dev/stdout` on a pseudo terminal: the command never returns, on both platforms.

`generate-claude-profile --output` shows the same on the same targets. `write-profile --output` and
`generate-dev-preferences --output` do not: they return exit 0 and write to the FIFO, to the Node.js pipe, to the shell
pipe and to the redirected file, so the defect is in the two commands and not in the shared write. The development
branch `next` and the head of the open pull request #7127 give the same outcome and error text as the package in all 33
probe cases on both platforms.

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

Versions: the published 1.24.0 package, `next` at faed5d916c4b076035483eda3408cf07bf48f7a1 and the #7127 head
fb9e3b073d76da44feaa1f29c764030d1dcb84dd, all three probed. Impact on this repository: none in code; no workflow passes
`--output` to these commands. `gsd` has no key that the dependency-update advisory compares, so the advisory never names
this record.

## Minimal reproduction

Run on 2026-12-09 with three builds: the unpacked 1.24.0 package (`<pkg>`, from `npm pack @opengsd/gsd-core@1.24.0`; the
tarball integrity equals the registry value), a build of `next` at faed5d916c (`<next>`) and a build of the #7127 head
fb9e3b073d (`<pr>`), the last two in detached worktrees with `npm ci --ignore-scripts` and `npm run build:lib`. macOS:
27.2.1, Node.js v24.20.0, arm64. Linux: a container of the image `node:24` (digest
`sha256:9a870218441ce75f25e49dff2ab2a8eefd47004b77da810b4b51986adf4cffcc`), Debian GNU/Linux 12, kernel 6.8.0 aarch64,
`uid=0(root)`, Node.js v24.23.0, with the three builds probed side by side. The installer and `npx` were not run; the
draft names `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`, whose bin target is the same
`gsd-core/bin/gsd-tools.cjs`.

1. User path. In an empty directory with `git init` and a fresh `HOME`, create `.planning/PROJECT.md` with an H1 and a
   `## What This Is` paragraph, then run each command with a hard limit of 8 seconds. The control writes a regular file;
   the others are the defect. Shell job-control lines are left out. On macOS:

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

   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output /dev/stdout >> .claude/CLAUDE.md
   exit=1 (the same EACCES); CLAUDE.md bytes before=1773 after=1773; project sections=1
   ```

   On Linux the first two commands give the same result; the others differ:

   ```text
   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output /dev/stdout | cat
   exit=137 (killed after 8 s)

   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output /dev/stdout > got.json
   exit=0
   got.json: "action": "skipped", "reason": "existing instruction file has no GSD markers (hand-crafted); not
   overwriting. Pass --force to overwrite."

   $ node <pkg>/gsd-core/bin/gsd-tools.cjs generate-claude-md --output /dev/stdout >> .claude/CLAUDE.md
   exit=0; CLAUDE.md bytes before=1773 after=3927; project sections=2
   ```

   The contrast `write-profile --input analysis.json --output /dev/stdout | cat` prints the profile and exits 0 on both.

2. Probe. A script runs each command with `NODE_OPTIONS=--require` of a preload that appends one line to a file before
   it delegates a call of `fs.openSync`, `fs.readFileSync`, `fs.statSync`, `fs.lstatSync`, `fs.realpathSync`,
   `fs.writeSync` or `fs.writeFileSync` on the target path or on descriptors 0 to 2, with the first two stack frames
   inside the build. Every case runs in a fresh project with `HOME` set inside it and is killed after 10 seconds with
   its process group. The Node.js pipe is a pipe of the parent process (`stdio: 'pipe'`). The shell pipe is `| cat`
   into a file, with the exit status of the command written to a separate file. The pseudo terminal is `pty.spawn` of
   Python 3. Results for 33 cases per build; "hang" means killed after 10 seconds. The package, `next` and the #7127
   head give the same outcome and error text in every row of both tables. macOS:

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

   Linux:

   | Target and stdout                     | `generate-claude-md`              | `generate-claude-profile` | `write-profile`          | `generate-dev-preferences` |
   | ------------------------------------- | --------------------------------- | ------------------------- | ------------------------ | -------------------------- |
   | regular file (control)                | exit 0                            | exit 0                    | exit 0                   | exit 0                     |
   | FIFO, `cat` reader started first      | hang, reader got 0 bytes          | hang, reader got 0 bytes  | exit 0, reader got file  | exit 0, reader got file    |
   | FIFO, no reader                       | hang                              | hang                      | exit 1 `ENXIO`           | exit 1 `ENXIO`             |
   | `/dev/stdout`, Node.js pipe           | exit 1 `ENXIO`                    | exit 1 `ENXIO`            | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/fd/1`, Node.js pipe             | exit 1 `ENXIO`                    | exit 1 `ENXIO`            | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/stdout`, shell pipe             | hang                              | hang                      | exit 0, file on the pipe | exit 0, file on the pipe   |
   | `/dev/stdout`, `>` to a file          | exit 0, "skipped" result, no file | exit 0, section written   | exit 0, file written     | exit 0, file written       |
   | `/dev/stdout`, `>>` to a managed file | exit 0, second copy appended      | not run                   | not run                  | not run                    |
   | `/dev/stdout`, pseudo terminal        | hang                              | not run                   | not run                  | not run                    |

   Where the contrast commands write to a pipe or a redirected file, the target receives the written file followed by
   the JSON result object of the command (2967 bytes for `write-profile`: the 2758-byte profile and 209 bytes of JSON),
   as the CLI flushes its own stdout writes after the command has run.

3. Trace. The last line before each hang names the blocking call. In the built files of the package, on both platforms
   (`profile-output.cjs` lines 1092, 976 and 1166 are the source lines 1211, 1088 and 1286 at the v1.24.0 commit; on
   `next` the traces name `profile-output.cjs` lines 1107, 989 and 1181, which are the source lines 1226, 1101 and 1301;
   `shell-command-projection.cjs` line 2383, 2387 on `next`, is the `fs.readFileSync` inside `platformReadSync`):

   ```text
   generate-claude-md, FIFO with a reader (hang, macOS and Linux):
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1092
   generate-claude-md, /dev/stdout into a Node.js pipe (hang on macOS, exit 1 ENXIO on Linux):
     readFileSync path=/dev/stdout flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1092
   generate-claude-md, /dev/stdout into a shell pipe (exit 1 EACCES on macOS, hang on Linux): the same line is the last
   generate-claude-profile, FIFO with a reader (hang):
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:976
   ```

   `generate-claude-md` reads the target a second time after its write. To see that read on its own, the preload can
   answer the first read of the target as absent (an instrumentation, not a product behaviour). Then the FIFO reader
   receives the whole file (1696 bytes), and the command still hangs, on the read after the write:

   ```text
   generate-claude-md, FIFO with a reader, first read answered as absent (hang, macOS and Linux):
     readFileSync path=<project>/out/pipe.md flag=utf-8 SKIPPED-BY-PROBE at ...:2383 < profile-output.cjs:1092
     openSync path=<project>/out/pipe.md flags=...+O_NONBLOCK at ...:1796 < shell-command-projection.cjs:2082
     readFileSync path=<project>/out/pipe.md flag=utf-8 at shell-command-projection.cjs:2383 < profile-output.cjs:1166
   ```

   With `/dev/stdout` and the first read answered as absent, the second read fails or blocks as the first one does:
   Node.js pipe, hang on macOS and `ENXIO` on Linux (the 1685 bytes of the instruction file reach the pipe through the
   CLI's flush of its captured output); shell pipe, `EACCES` on macOS and hang on Linux. Fixing only the first read
   would leave all of them.

4. Which step blocks when a Node.js child reads its own `/dev/stdout`, the open or the read (a child that calls
   `fs.openSync('/dev/stdout', 'r')`, then `fs.readSync`, killed after 5 s):

   | stdout of the child | macOS                                                                           | Linux                                                                 |
   | ------------------- | ------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
   | Node.js pipe        | the open returns a descriptor at once (`isSocket=true`); the read never returns | the open fails at once with `ENXIO`                                   |
   | shell pipe          | the open fails at once with `EACCES`                                            | the open returns a descriptor (`isFIFO=true`); the read never returns |

   For a FIFO the open itself blocks: a child that calls `fs.openSync(fifo, 'r')` while a `cat` reader waits on the same
   FIFO and no process writes does not return within 4 seconds, on macOS and on Linux.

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

Mechanism, as the probes confirm it on each platform:

- FIFO, both platforms: `fs.readFileSync` opens the path for reading, which blocks until a writer opens it. The reader
  of the user is also waiting for the command to write, so neither side moves. With no reader the pre-read blocks the
  same way, so the `ENXIO` that the write promises for a FIFO without a reader is never reached.
- `/dev/stdout` into a Node.js pipe: on macOS the open duplicates the socket the parent holds and the read waits for
  bytes that only this process would write. On Linux the open of `/dev/stdout` fails with `ENXIO`, the failure of
  reopening the socket pair that holds the stdio of a Node.js child, which the documentation of `allowSpecialTarget`
  names as the reason why the write never reopens a descriptor alias; the write avoids the reopen and the pre-read does
  not.
- `/dev/stdout` into a shell pipe: on macOS the open fails with `EACCES`, because the descriptor the shell opened is
  write-only. On Linux the open succeeds and returns the other end of the same pipe, and the read waits for bytes that
  only this process would write.
- `/dev/stdout` redirected with `>`: on Linux the reopened file is the one the shell has just truncated, so the
  pre-read returns an empty string, not `null`; the command takes its branch for an existing file without GSD markers
  (a hand-crafted instruction file) and prints the "skipped" result, into the redirected file. `>>` onto a GSD-managed
  file: on Linux the pre-read returns the old content, the command takes the update branch and writes the whole updated
  file through descriptor 1, whose append mode is kept, so a second copy follows the first; that append is the documented behaviour of a `>>` redirect (the `allowSpecialTarget` documentation: "`>>` appends"), not a defect. Both expectations were held
  before the probes; they are confirmed on Linux and refuted on macOS, where the open fails with `EACCES` before either
  branch.
- Reads after the write: `generate-claude-md` reads the target again at line 1301. With the first read out of the way
  that read fails or blocks the same way (reproduction step 3), so it is a second, independent occurrence.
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

Tests: the `platformWriteSync`-level cases in `tests/config-loader-bounded-read.platform.test.cjs` cover a special
target ("a user-chosen character device (allowSpecialTarget) is written in place", "a user-chosen /dev/stdout
(allowSpecialTarget) reaches the captured stdout", "/dev/fd/1 (an inherited pipe or socket descriptor) is written
through the descriptor", "a FIFO with no reader is refused with ENXIO even with allowSpecialTarget"). The one
command-level case of a special target is in the same file, "profile-output --output /dev/null (a user-chosen device) is
written", which calls `cmdGenerateClaudeProfile` with `/dev/null`, whose read returns an empty string at once, so the
suite does not reach the hang (found by the independent review of the draft). The command-level tests of the four
commands (`tests/claude-md.test.cjs`, `tests/claude-md-path.test.cjs`, `tests/profile-output.test.cjs`) pass `--output`
with regular files only, none uses `mkfifo` or `/dev/stdout`, and no workflow, command, agent or documentation file
passes `--output` to these commands except `gsd-core/workflows/new-project.md`, which passes the instruction file path.
So nothing runs the promise for a FIFO or `/dev/stdout` at the command level, and the promise is written in the 1.21.0
changelog, the body of #5932 and the `allowSpecialTarget` documentation, not in the user documentation.

## Workaround

None in code. For users: write to a regular file and print it (`--output out.md`, then `cat out.md`). No file carries a
marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-09, when the issue was posted,
and moves to `fixed-upstream` when a GSD release writes a FIFO with a reader and `/dev/stdout` into a pipe for
`generate-claude-md` and `generate-claude-profile`.

## How to verify removal

Run the probe of the minimal reproduction with the release, on macOS and on Linux. Expected, for `generate-claude-md`
and `generate-claude-profile`: the FIFO with a reader, the Node.js pipe, the shell pipe and the `>` redirect return exit
0 and the target receives the generated instruction file (a pipe or a redirected file also the JSON result, as for
`write-profile`); the FIFO without a reader fails promptly with `ENXIO`, as `write-profile` does; the pseudo terminal
returns; no case hangs. The `>>` case onto a GSD-managed file may append or fail, but it returns.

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

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`, re-fetched at `next` on
2026-12-09), posted with `gh issue create --body-file` from the block below, which holds every form field as `###
<label>` in form order, as the form renders an issue body.

Status on 2026-12-09: posted as [open-gsd/gsd-core#7129](https://github.com/open-gsd/gsd-core/issues/7129) with `gh
issue create --body-file`, after the independent review with its findings applied and the author's approval of the text.
The independent review's search of issues and pull requests ran just before the author saw the draft and a last search
("generate-claude-md /dev/stdout") right before posting found nothing new. The title line and the block below match the
posted title and body, read back with `gh issue view`. The `bug` and `needs-triage` labels of the form were requested
but not applied, as the account cannot label issues in the repository; triage adds them.

Review on 2026-12-09: An independent fresh-agent review, given the code, the
evidence and the draft, found the report a real bug with no duplicate and no competing pull request, and named two wrong
statements and a draft too long for its purpose. Its findings were applied: the test-coverage claim now names the one
command-level `/dev/null` case and why it passes; the `>>` append, which the `allowSpecialTarget` documentation names as
intended, and the Linux-only redirect paragraph are cut; the proposed fix keeps one option, with the smaller alternative
in a clause, and words `profile_status` for `generate-claude-md` only; "What happened?" is shorter, names the terminal
case, and quotes the body of #5932 next to the changelog; the #7037 item is cut; the steps say how to stop the hung
reader and how `generate-claude-profile` reproduces; the title is shorter. Decisions taken in preparation and reported
to the author at approval: one issue for both commands (same module, same cause, one fix); Impact `Minor — Cosmetic or
edge case`, because no shipped workflow passes a special target; #7127 is not named; the redirect cases are left out.

Form: Bug Report, because the commands behave contrary to what the 1.21.0 changelog and the body of #5932 promise for a
user-chosen `--output` device or pipe, which upstream `CONTRIBUTING.md` treats as a fix ("behaves contrary to documented
behavior"), not as an enhancement.

Maintainer triage on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7129#issuecomment-7653983717)),
which the comment marks as generated by AI during triage: the maintainer (trek-e) confirmed the bug. Read back on
2026-12-13 from the timeline of the issue, the comment came at 15:10:58Z and at 15:11:00Z the maintainer set `bug` and
`confirmed-bug` and removed `needs-triage`. The triage reproduced the symptom on macOS with the built CLI at `next`
(`274584880`): `generate-claude-md --output /dev/stdout | cat` and `generate-claude-profile --analysis <file> --output
/dev/stdout | cat` exit 1 with `EACCES: permission denied, open '/dev/stdout'` and empty stdout, while
`generate-claude-md --output <fifo>` with a `cat` reader never returns and a process sample shows it blocked in the open
of the FIFO; `generate-dev-preferences` to `/dev/stdout` works as the control. Linux and the terminal case were not run.
Root cause as the comment gives it: the commands read the user-chosen `--output` target with `platformReadSync` (a plain
`fs.readFileSync`, where only `ENOENT` maps to null) before writing it, and `generate-claude-md` reads it again after
writing to derive `profile_status`, at `src/profile-output.cts:1153`, `:1278` and `:1353`; the writes already pass
`allowSpecialTarget`, but the reads were never bounded, which breaks the contract of #5932 (`CHANGELOG.md:326`). The
reads are long-standing (`df04aae5e`, 2026-06-02), and the contract gap dates from `a00b42e65` (#5932, 2026-11-08). The
comment rates the blast radius medium and warns that a fix inside `platformReadSync` would widen the scope, because it
has 87 callers. Desired behaviour in the Agent Brief: a user-chosen special `--output` (FIFO, device, `/dev/stdout`)
counts as having no prior content, is written through the descriptor it names as `write-profile` and
`generate-dev-preferences` already do, and the command returns with `profile_status` taken from the content it wrote.
Acceptance: a FIFO with a reader and `/dev/stdout` into a pipe both work for both commands, regular-file output is
byte-identical, `--global` and config-derived targets still refuse special files, and command-level tests fail before
the fix. The comment puts `platformReadSync` for its other callers, `generate-dev-preferences`, `write-profile` and the
wait for a slow FIFO reader out of scope. It names the same three read sites as the Root cause section above, at the
line numbers of `next` instead of `faed5d916c`, and its Agent Brief matches in effect the first option of the issue's
Proposed fix (skip the reads for a special target and take `profile_status` from the written content), although the
comment does not name an option. The triage ran on macOS only, while How to verify removal asks for macOS and Linux. The
cross-reference event of 16:01:52Z on the issue comes from the triage comment of #7107
([UP-0027](0027-gsd-map-codebase-claude-md-not-refreshed.md)), which names this issue as touching the same module.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author, and nothing was posted. The record stays `reported`, because the lifecycle of
ADR-0013 has no state for a confirmed bug and moves it to `fixed-upstream` only when a released GSD version contains the
fix. The issue ends with the offer "Happy to send a PR with the regression test.", and the Agent Brief now states the
desired behaviour. Whether this repository prepares that pull request, through the pull request steps of ADR-0013 and
with the author's approval before anything is published, is the author's decision; the author took that decision for
UP-0022 to UP-0025 on 2026-12-06. Until then the Workaround section stays.

Title: bug(profile-output): `generate-claude-md` and `generate-claude-profile` hang or fail when `--output` is a FIFO or `/dev/stdout`

<!-- prettier-ignore -->
````markdown
### Pre-submission checklist

- [X] I have searched existing issues and this bug has not already been reported

### GSD Version

1.24.0

### Runtime

Claude Code

### Operating System

macOS

### Node.js Version

v24.20.0

### Shell

/bin/zsh

### Installation Method

npx @opengsd/gsd-core@latest (fresh run)

### What happened?

I ran `gsd-tools generate-claude-md --output /dev/stdout | cat` to print the generated instruction file instead of writing it to disk. On macOS it exits with `EACCES: permission denied, open '/dev/stdout'`; on Linux it never returns. In a terminal, without the pipe, it waits for input instead of printing. With `--output` naming a FIFO that `cat` reads, it never returns and `cat` gets nothing, on both platforms. When a Node.js process runs it with stdout as a pipe, as an agent runtime does, it never returns on macOS and exits with `ENXIO: no such device or address, open '/dev/stdout'` on Linux. `generate-claude-profile --analysis <file> --output <target>` behaves the same with these targets.

This contradicts #5932 ("`profile-output --output` to `/dev/stdout`, `/dev/stderr` or a FIFO still works") and its 1.21.0 changelog entry ("a user-chosen `--output` device or pipe such as /dev/stdout is still written, through the descriptor it names rather than by reopening the path").

The cause: both commands read the target with a plain `fs.readFileSync` (`platformReadSync`) before writing it, and `generate-claude-md` reads it again after; the write itself already handles these targets through `allowSpecialTarget`.

### What did you expect?

The instruction file on the pipe, in the terminal or at the FIFO reader, and the command returning, as `write-profile --output` and `generate-dev-preferences --output` do: they pass the same `allowSpecialTarget`, do not read the target, and write to all of these targets.

### Steps to reproduce

1. In an empty directory, create `.planning/PROJECT.md` with the fixture below.
2. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --output /dev/stdout | cat`.
3. Run `mkfifo out.md; cat out.md &`, then `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --output out.md` (it hangs; stop it with Ctrl-C and end the reader with `kill %1`).

The fixture for `.planning/PROJECT.md`:

~~~markdown
# Demo Project

## What This Is

A demo service.
~~~

### Error output / logs

macOS, step 2:
Error: capability command "generate-claude-md" router "routeGenerateClaudeMd" in module "profile-pipeline-command-router.cjs" threw: EACCES: permission denied, open '/dev/stdout'
Linux, stdout a pipe of a Node.js process:
Error: capability command "generate-claude-md" router "routeGenerateClaudeMd" in module "profile-pipeline-command-router.cjs" threw: ENXIO: no such device or address, open '/dev/stdout'

### GSD Configuration

_No response_

### GSD State (if relevant)

_No response_

### Runtime settings.json (if relevant)

_No response_

### How often does this happen?

Every time (100% reproducible)

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

Write to a regular file and print it: `gsd-tools generate-claude-md --output out.md`, then `cat out.md`.

### Additional context

Claude Code 2.1.339, macOS 27.2.1, Node.js v24.20.0, zsh. Linux: the `node:24` image (Debian 12, Node.js v24.23.0). A build of `next` at faed5d916c gives the same results on both platforms.

<details>
<summary>Analysis</summary>

At v1.24.0: [the `generate-claude-profile` read](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1088), [the `generate-claude-md` read before the write](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1211), [its read after the write](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1286) and [`platformReadSync`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L2520), which maps only `ENOENT` to `null`. Opening a FIFO for reading blocks until a writer exists, and reopening `/dev/stdout` fails or blocks depending on the platform and on what stdout is. With the first read treated as absent, the read after the write in `generate-claude-md` still blocks or fails, so both reads need the fix.

The one command-level test of a special target, `profile-output --output /dev/null (a user-chosen device) is written` in `tests/config-loader-bounded-read.platform.test.cjs`, uses `/dev/null`, whose read returns empty at once; no test covers a FIFO or `/dev/stdout` at the command level.

</details>

**Proposed fix**

Move the special-target check that `platformWriteSync` makes under `allowSpecialTarget` into a function both commands use, skip the reads when it matches (treat the target as absent), and let `generate-claude-md` take `profile_status` from the content it wrote. A regression test runs both commands with a FIFO that has a reader and with `/dev/stdout` into a pipe, each in a child process with a timeout. Output to a regular file does not change. A smaller alternative is a non-blocking read that treats anything but a regular file as absent, like `readPriorMarkdown`. Would you accept the first?

Happy to send a PR with the regression test.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [X] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
````

### Upstream changes up to 2026-12-23

Our pull request #7103 merged into `next` on 2026-12-16 and #7040 closed
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)); the issue of this record is unchanged. Next step: the pull
request for #7129 follows the one for #7119 ([UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)) and is proven
on macOS and Linux. #7127, cited in this record, is still open
([UP-0022](0022-gsd-claude-md-link-mode-relative-imports.md)).

### Fix pull request open-gsd/gsd-core#7353 from the maintainer (2026-12-23)

trek-e opened [#7353](https://github.com/open-gsd/gsd-core/pull/7353) for #7129 at 05:42:15Z on 2026-12-23, from
`fix/7129-generate-to-special-target` into `next`. At +223/-20, it changes a changeset, `src/profile-output.cts`,
`src/shell-command-projection.cts` and `tests/config-loader-bounded-read.platform.test.cjs`. Its body says "Fixes
#7129", so it closes #7129 when it merges.

Its body says what the change does:

- Both commands write the whole document to a FIFO, `/dev/stdout` or `/dev/null` given with `--output`.
- The reported `profile_status` comes from the content written.
- A FIFO or device that comes from the configuration or from `--global` is refused at once.
- Output to a regular file stays byte for byte the same.

The root cause that it names is the read of the target before the write, and in `generate-claude-md` the read after it,
as in the analysis of this record. Its body reports tests on Linux.

Our own pull request for #7129, offered in the issue and planned on 2026-12-16, is therefore not needed. This supersedes
the next step of the entry before, which placed that pull request after the one for #7119.

State at 2026-12-23T09:21Z: open.

Next step: wait for #7353 to merge and for a GSD release that contains it, then run How to verify removal with that
release on macOS and on Linux. The record stays `reported`.

### Merge of open-gsd/gsd-core#7353 (2026-12-24)

Pull request #7353 merged into `next` at 01:59:39Z on 2026-12-24 as merge commit `b9a9b79d4`, and the closing reference
closed #7129 as completed at 01:59:41Z. This supersedes the next step of the entry before, whose wait for the merge is
over.

v1.25.0, the latest release and the version that `governance/gsd-version` pins, does not contain the merge commit: the
compare `v1.25.0...b9a9b79d4` reads `ahead` by 103 commits.

State at 2026-12-24T07:59Z: merged.

Next step: wait for a GSD release that contains `b9a9b79d4`, then run How to verify removal with that release on macOS
and on Linux. The record then moves to `fixed-upstream`. The record stays `reported`.
