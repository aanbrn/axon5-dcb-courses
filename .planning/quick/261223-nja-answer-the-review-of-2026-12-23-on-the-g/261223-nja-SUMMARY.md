---
phase: quick-261223-nja
plan: 01
subsystem: upstream
tags: [upstream, gsd, up-0022, claude-md, link-mode]
status: complete

requires:
  - phase: quick-261207-l24
    provides: the published pull request open-gsd/gsd-core#7127
provides:
  - the published answer to the review of 2026-12-23
  - UP-0022 with the Contract, the CodeRabbit runs 3 to 8 and the publication
affects: [UP-0022, ADR-0028]

key-files:
  modified:
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
    - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md
    - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md

key-decisions:
  - "Checkpoint A, 2026-12-23: the import is written from the real directory of the instruction file"
  - "Checkpoint B, 2026-12-25: publish; an output reached through a link from outside the project and a root CLAUDE.md that is a link stay as on next"

coverage:
  - id: D1
    description: "A link-mode import loads in Claude Code from a plain and from a linked .claude"
    verification:
      - kind: other
        ref: "run-probe.cjs --check at c32bbd7d2 on Claude Code 2.1.358, exit 0 (first run NONE for the plain case, 9 of 9 repeats load)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The fix is covered by tests that fail without it and breaks nothing"
    verification:
      - kind: unit
        ref: "tests/claude-md-path.test.cjs: 19 tests of #7037, 13 fail on the merge base, 6 pin unchanged behaviour"
        status: pass
      - kind: other
        ref: "npm test in a node:24 container at c32bbd7d2: 76,055 pass, 0 fail, 409 skipped, 1 todo; upstream CI green"
        status: pass
    human_judgment: false
  - id: D3
    description: "The six findings are answered and the answer is published with the author's approval"
    verification:
      - kind: other
        ref: "comment 8063701970 and the review request of 2026-12-25 on the pull request"
        status: pass
    human_judgment: true
    rationale: "The maintainer decides whether the answer settles the review"
---

# Quick task 261223-nja: answer the review of 2026-12-23 on the GSD link-mode pull request

The review's question about a linked `.claude` found a real gap, which is fixed, and the answer to the question and to all
six findings was published on 2026-12-25. The pull request waits for the maintainer.

## The question

At the published head `ecadeeb6a`, Claude Code 2.1.357 loaded a decoy beside the target of a linked `.claude`, because it
resolves an import from the real directory of the file. The rule commit `5475ab249` writes the import from there. Its tests
failed first on the code of `ecadeeb6a`, and Claude Code loads the project's document after it, through a link inside and a
link outside the project. Not checked with Claude Code: Windows junctions, Linux and an interactive session.

## The findings

| Finding | Answer |
|---|---|
| Minor 1, the CRLF limit | `16c9503c4` |
| Minor 2, the accepted texts of `--auto` | `5d0725e58`, `a6569012d` |
| Minor 3, the old default in the translations | `fff5654f2`, `a6569012d` |
| Minor 4, the body | rewritten |
| Nit 1, the comment of `classifyAutoSection` | `a6569012d`, rewrapped in `c32bbd7d2` |
| Nit 2, the changeset form | `c5573c8af` |

The reviews of the patch added the escaped space (`d9c4c348e`) and the import base of an output with `..` after a link
(`781fb199f`, `7410b624c`, `a6569012d`). Every finding with its disposition is in `findings.md`.

## Sync, tests and reviews

- Merge base `2c12a2aa8`, final head `c32bbd7d2`. `next` was merged once, in `def5b44f9`, because it conflicted; the later
  commits of `next` merge without a conflict.
- At the final head: `lint:ci` passes, the five test files of the instruction file pass with 214 tests, the full suite passes in
  a Linux container, and upstream CI passes except `Reviewed or maintainer`, which also failed on the earlier heads.
- Reviews: the rounds of a fresh Opus agent and of Codex on the patch that `findings.md` lists, a final fact review with no code defect, reader passes of
  both on the texts, and CodeRabbit runs 3 to 8. Every finding has its disposition in `findings.md`. The texts were edited after the last reviews to apply
  their findings, and the edited answers were checked against their commits, not reviewed again.

## Deviations from the plan

- The author confirmed the sections Contract and Local CodeRabbit review of UP-0022 on 2026-12-25 after the publication,
  not before it, from a plain explanation and without reading the full text.
- `self-test.json` stays in the evidence directory. `body.md`, `body.diff` and `reply.md` hold the texts as corrected
  after the publication.
- Two published sentences were too broad, and the verification found them: the `../` per level in the body and the
  `--output` bullet of the reply. UP-0022 records the correction.
- The full suite, lint, probe and CodeRabbit ran twice in the last round, because the final fresh review found an unwrapped
  comment line.

## State of the working copies

The clone is on `fix/7037-link-imports-from-output-dir` at `c32bbd7d2`, equal to the published branch. The evidence is under
`~/.cache/gsd-7037/review-1223`, the published body and reply in its `published/`; the Linux clone is detached at the final head.
