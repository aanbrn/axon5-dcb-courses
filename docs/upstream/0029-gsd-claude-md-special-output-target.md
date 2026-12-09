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
  file through descriptor 1, whose append mode is kept, so a second copy follows the first. Both expectations were held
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

None in code. For users: write to a regular file and print it (`--output out.md`, then `cat out.md`). No file carries a
marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted and to
`fixed-upstream` when a GSD release writes a FIFO with a reader and `/dev/stdout` into a pipe for `generate-claude-md`
and `generate-claude-profile`.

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
2026-12-09), posted with `gh issue create --body-file` from the block below, which holds every form field as
`### <label>` in form order, as the form renders an issue body.

Status on 2026-12-09: drafted, not yet reviewed, not published. An independent fresh-agent review runs before the author
sees it. Open questions for the author:

- One issue for both commands? `generate-claude-profile` shares the pre-read and sits in the same source file, so the
  draft names it; the fix options cover both.
- Impact `Moderate — Feature is broken but I have a workaround`, or another choice?
- Should the draft name #7127 (it would say that the pull request, whose body says that `/dev/stdout` keeps the output
  of `next`, gives the same result)? The draft leaves it out.
- The two Linux-only results of a redirect (`>` exits 0 without generating anything, `>>` appends a second copy) are one
  paragraph of "What happened?" and the analysis; keep them or cut them to the pipe and FIFO cases?

Form: Bug Report, because the commands behave contrary to documented behaviour (the 1.21.0 changelog entry for a
user-chosen `--output` device or pipe), which upstream `CONTRIBUTING.md` treats as a fix ("behaves contrary to
documented behavior"), not as an enhancement. Impact `Moderate — Feature is broken but I have a workaround`: the command
does not write to a pipe or a FIFO, and a regular file followed by `cat` gives the same result.

Title: bug(profile-output): `generate-claude-md` and `generate-claude-profile` hang or fail with `--output` on a FIFO or
`/dev/stdout`, because they read the target before writing it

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

I ran `generate-claude-md --output /dev/stdout | cat` to print the generated instruction file instead of writing it to disk. On macOS the command exits with `EACCES: permission denied, open '/dev/stdout'`; on Linux (the `node:24` image) it never returns. With `--output` naming a FIFO that `cat` is reading, the command never returns and `cat` receives nothing, on both platforms. With stdout a pipe of a Node.js parent process, the command never returns on macOS and exits with `ENXIO: no such device or address, open '/dev/stdout'` on Linux. `generate-claude-profile --output` hangs or fails on the same FIFO and pipe targets. This contradicts the 1.21.0 changelog (#5759, #5932): "a user-chosen `--output` device or pipe such as /dev/stdout is still written, through the descriptor it names rather than by reopening the path, waiting without a time limit for a slow reader".

On Linux, `--output /dev/stdout > file` exits 0 without generating anything (the file receives the "skipped" result), and `--output /dev/stdout >> CLAUDE.md` on a GSD-managed file appends a second copy of the instruction file.

The write already supports these targets through `allowSpecialTarget`; the reads around it do not. `cmdGenerateClaudeMd` reads the target with `platformReadSync`, a plain `fs.readFileSync`, before it writes and once more after, and `cmdGenerateClaudeProfile` reads it before. Opening a FIFO for reading blocks until a writer exists, and reopening `/dev/stdout` fails or blocks depending on the platform. `write-profile --output` and `generate-dev-preferences --output` pass the same flag, do not read the target, and write to the FIFO with a reader, to both kinds of pipe and to the redirected file.

### What did you expect?

The instruction file on the pipe or at the FIFO reader, and the command returning, as `write-profile --output` and `generate-dev-preferences --output` do with the same targets.

### Steps to reproduce

1. In an empty directory run `git init` and create `.planning/PROJECT.md` with the fixture below.
2. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --output /dev/stdout | cat`.
3. Run `mkfifo out.md; cat out.md &`, then `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --output out.md`.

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

Moderate — Feature is broken but I have a workaround

### Workaround (if any)

Write to a regular file and print it: `gsd-tools generate-claude-md --output out.md`, then `cat out.md`.

### Additional context

Claude Code 2.1.339, macOS 27.2.1, Node.js v24.20.0, zsh. Linux: the `node:24` image (Debian 12, Node.js v24.23.0, run as root). I ran the commands with `node gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package, which is the bin target of the `npx` commands above. A build of `next` at faed5d916c gives the same outcomes on both platforms.

<details>
<summary>Analysis</summary>

At the v1.24.0 commit: [the `generate-claude-profile` read](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1088), [the `generate-claude-md` read before the write](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1211), [its read after the write](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1286) and [`platformReadSync`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L2520), which maps only `ENOENT` to `null`. `platformWriteSync` classifies the target under `allowSpecialTarget` (a character device, a FIFO or a descriptor alias such as `/dev/stdout`) and writes it in place, an alias through its descriptor; the callers' reads never reach that classification. The reads of `generate-claude-md` date from the profiling pipeline (March 2026); `allowSpecialTarget` reached these commands with #5932.

A trace of the `fs` calls on the target path ends at the first read in every hang. On macOS a child that opens its own `/dev/stdout` gets a descriptor when stdout is a Node.js pipe and the read never returns, and the open fails with `EACCES` when stdout is a shell pipe. On Linux the open fails with `ENXIO` for a Node.js pipe, and for a shell pipe it returns a descriptor on the same pipe and the read never returns. For a FIFO the open itself blocks, on both. With the first read answered as absent, the read after the write in `generate-claude-md` blocks or fails the same way, so fixing only the first read would not be enough.

The only tests of a special target are at the `platformWriteSync` level (`tests/config-loader-bounded-read.platform.test.cjs`); the command-level tests pass regular files only, and `write-profile` and `generate-dev-preferences` (no read of the target) are the contrast.

</details>

**Proposed fix**

Could the two commands stop reading a special target? Options, from the smallest:

- Both commands read the target through a reader that opens non-blocking and treats a file that is not a regular file as absent, as `readPriorMarkdown` in `src/shell-command-projection.cts` does for its Markdown prior, and `generate-claude-md` takes `profile_status` from the content it wrote instead of reading the target again. This fixes the FIFO and the pipes on both platforms; a `>` redirect on Linux still reads the truncated regular file and reports "skipped".
- Both commands skip the read when `--output` names what `platformWriteSync` already treats as special under `allowSpecialTarget`, descriptor aliases included even when they resolve to a regular file, treat the target as absent and take `profile_status` from the content they wrote. That decision is a closure inside `platformWriteSync` today, so it would move into a function both use. Then `>` receives the instruction file and `>>` an appended copy of it.
- Either option with a command-level regression test: a FIFO with a reader, and `/dev/stdout` into a pipe, each under a child process with a timeout.

None of these changes the output for a regular file. Which of these, if any, would you accept?

**Related**

- #5759 and #5932: the promise of a user-chosen `--output` device or pipe, whose tests stop at `platformWriteSync`.
- #7037: its brief says "An output path outside the project and special targets keep today's output", which for these commands is a hang or a failure today.

Happy to send a PR with a regression test for the option you pick.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [X] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
````
