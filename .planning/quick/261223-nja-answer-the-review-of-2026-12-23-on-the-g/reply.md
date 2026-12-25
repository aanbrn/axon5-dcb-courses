@trek-e Claude Code resolves the import from the real directory of the file, not from the directory as spelled, so your question about a symlinked `.claude` found a real gap. With `.claude` linked to another directory of the project, the import of the reviewed head did not load the project's document. 5475ab249 now writes the path from the real directory, and Claude Code 2.1.358 loads it, also when the link points outside the project. I checked this on macOS only, not with Windows junctions.

Your findings:

- Minor 1: the CRLF limit is gone from the requirement (REQ-CMDPATH-06 since the merge of `next`, which took 05) and from the regenerated `docs/FEATURES.md` (16c9503c4).
- Minor 2: the `claude_md_path` row now lists every earlier text that `--auto` accepts as unedited: the earlier link import (5d0725e58), and the earlier fallback and workflow texts that came with the merge of `next` (a6569012d).
- Minor 3: the pt-BR and zh-CN rows and their JSON examples give `./.claude/CLAUDE.md` (fff5654f2). The zh-CN and ja-JP `FEATURES.md` had the same old default, now corrected too (a6569012d).
- Minor 4: the PR description is rewritten for this head: no CRLF limit, no section on #7103, and the current test counts.
- Nit 1: the `classifyAutoSection` comment no longer lists the accepted texts, so it cannot fall behind the caller again (a6569012d). It says only that the text generated now is compared first.
- Nit 2: the changeset uses the change and explanation form (c5573c8af).

Three more changes came out of checking the symlink case and the merge:

- A space in an import path is escaped, because Claude Code stops at it (d9c4c348e).
- The import is now also right for an absolute `--output` that has `..` after a link, as long as the path as written stays inside the project (781fb199f, a6569012d). Otherwise it stays as on `next`.
- The link-mode case of `tests/map-codebase-instruction-refresh.test.cjs`, new in `next`, expected the old import and now expects the new one (a6569012d).

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
