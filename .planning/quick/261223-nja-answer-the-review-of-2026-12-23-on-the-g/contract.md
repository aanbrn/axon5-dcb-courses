## Contract

The contract of the fix in open-gsd/gsd-core#7127, as prepared on 2026-12-23 (published head `ecadeeb6a`, synced with
`next` on 2026-12-25) in answer to the review of 2026-12-23. Core is the behaviour of `generate-claude-md` on `next` at
the merge base `2c12a2aa8`, including `classifyAutoSection` of #7103, which the fix reuses and does not change.

- Difference from core, link mode only: an import is written as the path from the real directory of the instruction
  file (the native real path of its directory) to the document. Claude Code resolves an import from that real
  directory, so it loads the import also when `.claude` is a symbolic link. The output counts as inside the project when
  one of its directory's ancestors, as written with `..` resolved, has the project's real path, so a project reached
  through a link is still recognized; an output with no such ancestor keeps `@.planning/`, also when the kernel follows
  a link in the path back into the project.
- A space in an import path is escaped, because Claude Code ends an import at a space. A target on another Windows drive
  gets an absolute path.
- The rule holds for the instruction file of every runtime: the `copilot` and `trae` files get `../`, files at the
  project root keep `@.planning/`.
- `--auto` counts the project-root-relative import that earlier versions wrote as unedited, in LF and CRLF files, and
  regenerates it.
- Boundary, documented in `docs/CONFIGURATION.md` and REQ-CMDPATH-06 at `c32bbd7d2`: everything else behaves as `next`,
  byte for byte. That covers embed mode, every file at the project root (a root `CLAUDE.md` that is a symbolic link
  included), every output path outside the project such as `/dev/stdout`, the fallback sections and the hand-edit
  classification.
- The fix adds no rejection.
- Changes of the contract, none of which widens it:
  - the triage's Agent Brief of 2026-12-06 (outside paths keep today's import, other runtimes follow the same rule,
    `--auto` accepts the earlier import);
  - the special-target branch dropped on 2026-12-08;
  - the symbolic-link handling settled by the control reviews and approved by the author on 2026-12-09;
  - the CRLF limit removed after #7103 merged (reply of 2026-12-17);
  - 2026-12-23, decided by the author after a Claude Code probe showed that a `.claude` linked to a directory inside
    the project loads the import from the link target's directory: the import is now written from the real directory
    of the instruction file, which supersedes the symbolic-link handling of 2026-12-09. It does not widen the contract,
    because it makes the promised import load in a layout that the tests already claimed.
- Open question to the maintainers: none.

The author confirmed this section on 2026-12-25, after the publication and from a plain explanation of its content,
without reading the full text.
