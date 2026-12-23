## Contract

The contract of the fix in open-gsd/gsd-core#7127, as prepared on 2026-12-23 (published head `ecadeeb6a`) in answer to
the review of 2026-12-23. Core is the behaviour of `generate-claude-md` on `next` at the merge base `dabb7b4dd8`,
including `classifyAutoSection` of #7103, which the fix reuses and does not change. To be confirmed by the author.

- Difference from core, link mode only: an import is written as the path from the directory of the instruction file to
  the document, so Claude Code loads it from the file it sits in. The project root is found among the ancestors of that
  directory by native real path, so a project reached through a link is still recognized.
- The rule holds for the instruction file of every runtime: the copilot and trae files get `../`, files at the project
  root keep `@.planning/`.
- `--auto` counts the project-root-relative import that earlier versions wrote as unedited, in LF and CRLF files, and
  regenerates it.
- Boundary, documented in `docs/CONFIGURATION.md` and REQ-CMDPATH-05 at `ecadeeb6a`: everything else behaves as `next`,
  byte for byte. That covers embed mode, every file at the project root (a root `CLAUDE.md` that is a symbolic link
  included), every output path outside the project such as `/dev/stdout`, the fallback sections and the hand-edit
  classification.
- The fix adds no rejection.
- Changes of the contract, none of which widens it:
  - the triage's Agent Brief of 2026-12-06 (outside paths keep today's import, other runtimes follow the same rule,
    `--auto` accepts the earlier import);
  - the special-target branch dropped on 2026-12-08;
  - the symbolic-link handling settled by the control reviews and approved by the author on 2026-12-09;
  - the CRLF limit removed after #7103 merged (reply of 2026-12-17).
- Open, for the author's decision before this section is final: the symbolic-link handling of 2026-12-09 writes the
  import from the instruction file's directory as spelled. A probe of 2026-12-23 shows that Claude Code resolves the
  import from the real directory of the file when `.claude` is a symbolic link to a directory inside the project.
  In that layout the written import points next to the link target, not at the project's `.planning/`. For a link to a
  directory outside the project the probe was inconclusive.
- Open question to the maintainers: none yet; the review's question about a symbolic-linked `.claude` is answered by
  the probe above.
