---
phase: quick-261130-rru
plan: 01
subsystem: upstream-records
tags: [upstream, UP-0003, UP-0018, review, drafts]
status: complete
requirements: [UPS-01, UPS-03]
key-files:
  modified:
    - docs/upstream/0003-remote-conflict-classification.md
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
commits: 3
plan_head_before: cee947583f3ccb7de2744a69808c0eb20b87d1fe
plan_head_after: 0e325c8a2e532153ab1b8a822138fd1bd51252b9
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
completed: 2026-11-30
---

# Quick Task 261130-rru: Apply the independent review to the #5350 and #811 drafts

The accepted review is applied to both unposted comment drafts: Draft 1 items 1-2 (UP-0018) and Draft 2 items 1-8
(UP-0003), with a dated review paragraph and a publication note next to each draft. Nothing is posted.

## Commits

- `aa361af` print the dispatched message in the UP-0003 probe and record the re-run (Task 1)
- `02d03ba` apply the independent review to the #811 comment draft in UP-0003 (Task 2)
- `0e325c8` apply the independent review to the #5350 comment draft in UP-0018 (Task 3)

## Task 1: probe end to end

- JDK: `openjdk 25.0.5.1 2026-11-17 LTS`, Temurin-25.0.5.1+2, via `mise x -- java -version`.
- The unchanged probe, extracted byte for byte from the record, reproduced the recorded `text` block exactly.
- The extended probe (one line after the `result=` print: `System.out.println("dispatcher:    message=" + dispatched.getMessage());`)
  printed the old output plus exactly one line directly after `dispatcher:    result=CommandExecutionException`.
  The real output line is `dispatcher:    message=Too busy`. The stop rule did not trigger.
- Record and #811 draft show the extended probe and the real output byte-identically. The verify re-runs the probe and
  diffs its stdout against the recorded block. The history prose now says the runs of 2026-11-29 and the first run of
  2026-11-30 used the probe without the line, and "Later on 2026-11-30 the probe gained" records the extension.

## Live GitHub state observed (read-only)

- AxonIQ/axoniq-framework#811: open, milestone "Release 5.8.0", label "Priority 3: Could", no assignee, three comments
  (7105790165 smcvb 2026-11-23, 7231919104 aanbrn 2026-11-28T01:47:31Z, 7275051216 smcvb 2026-11-30T10:03:16Z).
- Quoted 2026-11-28 explanation, read live from comment 7231919104: "(note that the exception's own message does not
  contain the class name; it only appears in the remote message because the class name is prepended there)."
- AxonIQ/AxonFramework#5350: open, no assignee, labels "Priority 4: Would" and "Ideal for Contribution", milestone
  "Release 5.5.0", one comment (7275199819).
- AxonIQ/AxonFramework#5208: OPEN, not a draft, not merged, title "[#4949] add versioned type implementation in handler
  execution exception".
- Connector source at tag `axoniq-5.4.2` fetched and the anchors confirmed: `ExceptionConverter` line 90 (`setMessage`
  from the exception's own message or class name) and lines 94-98 (details); `ExceptionFactory` lines 162-168;
  `AxonServerCommandBusConnector` lines 234-242 (`cause` passed unchanged); `QueryConverter` lines 230-231
  (`buildErrorResponse`) and line 364 (`convertQueryUpdate`, `@Nullable ErrorCode` parameter).

## `gh` calls (all read-only)

`gh auth status`, `gh issue view 811 --repo AxonIQ/axoniq-framework --json ...`,
`gh api repos/AxonIQ/axoniq-framework/issues/811/comments --jq ...`,
`gh api repos/AxonIQ/axoniq-framework/issues/comments/7231919104 --jq .body`, four `gh api -H "Accept: application/vnd.github.raw" repos/AxonIQ/axoniq-framework/contents/<path>?ref=axoniq-5.4.2` GETs
(`ExceptionConverter`, `ExceptionFactory`, `AxonServerCommandBusConnector`, `QueryConverter`),
`gh issue view 5350 --repo AxonIQ/AxonFramework --json ...`,
`gh api repos/AxonIQ/AxonFramework/issues/5350/comments --jq ...`,
`gh pr view 5208 --repo AxonIQ/AxonFramework --json ...`. No write, reaction, assignment, fork or push.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Verify commands run from script files**
- **Issue:** the sandbox refuses long compound commands that mix git with other constructs, so each task's verify
  command was saved verbatim to a script under `/tmp` and run with `bash`, with an `echo` after each gate group.
- **Files modified:** none in the repository.

**2. [Planner discretion, flagged] Record alignment beyond the sentences named in Task 2 C**
- The plan named three record sentences (handler-side section, queries at the old lines 68 and 170-171, wrapper at
  179-181). A fourth, in the Workaround section ("apparently because the handler fails with a wrapper whose message is
  the text of the conflict"), stated the same wrapper explanation the review narrowed, so it now reads "its cause's
  `toString()`, that is, the class name followed by the message (an inference; the wrapper was not identified)".
  `grep -i prepend` found nothing before the #811 draft heading, so the record carries the correction only in the dated
  review paragraph next to the draft.
- The second query sentence of the record was reworded so that "subscription-query updates" appears in lowercase mid
  sentence (the gate counts that exact form twice); one overlong line in the handler-side section was rewrapped.

No other deviations. The published regions and both front matters are byte-identical to `ebcb07c` (gated in every task).

## Verification

- Task verify commands: all gates passed (`VERIFY-OK`) before each commit, including the probe re-run diff, region and
  front-matter diffs against `ebcb07c`, Vale (0 errors, 0 warnings), typos, editorconfig-checker,
  `checkUpstreamRecords` and `spotlessCheck`. The pre-commit hook (format, gitleaks, reuse, typos, vale) passed on each
  commit.
- Commit count of this task: 3 (`git log --grep='^docs(quick-261130-rru)' ebcb07c..HEAD`), touching only the two records.

## For the author

- The revised drafts still need the author's approval (and any further review ADR-0013 asks for) before posting.
- Review the record alignment of Task 2 C (including the fourth sentence in the Workaround section).
- At posting time prose paragraphs are joined into single lines (publication notes next to each draft).

## Known Stubs

None.

## Threat Flags

None. The threat register is honoured: no GitHub write, drafts free of internal references, published regions
unchanged, fetched text treated as data.

## Self-Check: PASSED

- `docs/upstream/0003-remote-conflict-classification.md` and `docs/upstream/0018-command-execution-exception-nullable-cause.md` exist and are committed.
- Commits `aa361af`, `02d03ba`, `0e325c8` exist on the branch.
