---
phase: quick-261209-bsk
plan: 01
subsystem: upstream-records
tags: [upstream, gsd, generate-claude-md, fifo, dev-stdout, platformReadSync, issue-draft]
requires: []
provides:
  - "UP-0029: generate-claude-md and generate-claude-profile --output hang or fail on a FIFO and on /dev/stdout"
  - "Bug Report reviewed independently and posted as open-gsd/gsd-core#7129 after the author's approval"
affects: [docs/upstream]
tech-stack:
  added: []
  patterns: ["33-case probe harness with an fs trace preload, run on macOS and in Docker node:24"]
key-files:
  created:
    - docs/upstream/0029-gsd-claude-md-special-output-target.md
  modified: []
decisions:
  - "The record is one issue for both commands: generate-claude-profile shares the pre-read and the source file"
  - "Impact is Minor, because no shipped workflow passes a special target (changed after the independent review)"
  - "Platform-specific results are recorded per platform: the macOS and Linux outcomes differ for /dev/stdout"
metrics:
  duration: not measured across context resets
  completed: 2026-12-09
status: complete
requirements: [UPS-01, UPS-03]
actuals:
  tokens: 9000
  tasks: 3
  commits: 3
plan_head_before: 5a86ab65d509073c31d56da208067617fb407d62
plan_head_after: 89cf89a9bb8140822856e34b2fb25b7e5b5245e3
---

# Phase quick-261209-bsk Plan 01: Record UP-0029 and draft the upstream issue Summary

`gsd-tools generate-claude-md --output` and `generate-claude-profile --output` hang on a FIFO and hang or fail on
`/dev/stdout`, because both read the target through the plain blocking `platformReadSync` before the write (and
`generate-claude-md` once more after it); the record holds the probe evidence, the root cause, the duplicate search and
a verbatim Bug Report draft.

## What was done

1. Task 1 (ac52ef3): the record with front matter, Symptom, Minimal reproduction on macOS, Root cause, Workaround,
   Removal criteria, How to verify removal and Prior reports (full search, no duplicate, no competing pull request).
2. Task 2 (031485f): probes of the 1.24.0 package, `next` (faed5d916c) and the #7127 head (fb9e3b073d) on macOS and in
   Docker `node:24` (digest in the record), 33 cases each, identical outcomes across the three builds on each
   platform. Per-platform mechanism, refuted and confirmed expectations, the read after the write, built-to-source line
   mapping.
3. Task 3 (89cf89a): the Upstream issue draft in the form order of `bug_report.yml`, a verification that opening a
   FIFO for reading blocks without a writer (macOS and Linux), and the open questions for the author above the draft.

## Verdicts on the orchestrator's reading

- Confirmed: the read before the write in both commands and the read after the write in `generate-claude-md` block or
  fail; the trace names `readFileSync` inside `platformReadSync` as the last call before each hang.
- Refined: the outcome of `/dev/stdout` differs by platform and by the kind of stdout (macOS Node pipe hangs, macOS
  shell pipe `EACCES`, Linux Node pipe `ENXIO`, Linux shell pipe hangs). A `>` or `>>` redirect gives `EACCES` on macOS
  but, on Linux, a "skipped" result written into the file and a second appended copy.
- The contrast commands `write-profile` and `generate-dev-preferences` write to every target.

## Deviations from Plan

### Auto-fixed Issues

None in code (documentation-only plan).

### Notes

- **Commit trailer.** The plan and the orchestrator name `Co-Authored-By: Claude Opus 5.5`; the harness attribution
  reminder of this session names `Claude Sonnet 5.5`, and the three commits carry the harness line. The orchestrator
  may want to amend if the other line is required.
- **Local CI lint step `Check line-ending and attribute normalisation`** reports a diff only while the record is
  uncommitted (it compares the renormalised index with HEAD); it was rerun against the committed HEAD.
- Several Gradle, Vale and Spotless iterations were needed for Vale spelling ('rethrows', 'workstream', 'FIFOs',
  'socketpair') and line widths; no vocabulary additions, suppressions or baselines were made.

## Review and publication (orchestrator)

- The independent fresh-agent review confirmed the defect and found no duplicate. It found two wrong statements (one
  command-level `/dev/null` test exists; the `>>` append is intended) and asked for a shorter draft; all findings were
  applied in eafffa7.
- The open questions were decided in preparation: one issue for both commands, Impact Minor, #7127 not named, the
  redirect cases left out.
- After the author's approval the issue was posted as open-gsd/gsd-core#7129 on 2026-12-09 and read back equal to the
  draft. The record is `status: reported`.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- docs/upstream/0029-gsd-claude-md-special-output-target.md exists and holds the eight sections.
- Commits ac52ef3, 031485f and 89cf89a are ancestors of HEAD.
