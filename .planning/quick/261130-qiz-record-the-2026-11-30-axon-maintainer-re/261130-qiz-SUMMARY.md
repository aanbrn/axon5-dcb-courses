---
phase: quick-261130-qiz
plan: 01
subsystem: upstream-records
tags: [upstream, ADR-0013, axon, documentation]
requires: []
provides:
  - "UP-0018 logs the #5350 invitation, the opened pull-request gate and a reply draft"
  - "UP-0003 logs the #811 reply, the 2026-11-30 re-verification and a handler-side findings comment draft"
affects:
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
  - docs/upstream/0003-remote-conflict-classification.md
key-files:
  created: []
  modified:
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - docs/upstream/0003-remote-conflict-classification.md
decisions:
  - "UP-0018 stays reported: the lifecycle has no state for an invited pull request"
  - "The #811 draft states the match dependency in the verified, narrower form"
  - "The #5350 reply keeps the QueryExecutionException scope clause (author decision of 2026-11-30)"
metrics:
  duration: "about 50 minutes"
  completed: "2026-11-30"
  tasks: 3
  files: 2
status: complete
actuals:
  tokens: 6500
  tasks: 3
  commits: 3
plan_head_before: ba71d511813f5434940704267019fe1fbfff088e
plan_head_after: 0a6835d3f9cdf27856930e646f1f57f0753c27e9
---

# Phase quick-261130-qiz Plan 01: Record the 2026-11-30 Axon maintainer replies Summary

UP-0018 and UP-0003 now log the two maintainer replies of 2026-11-30, UP-0003 carries a fully re-verified record with a
corrected message-match statement, and both records end with a self-contained, unposted comment draft. Nothing was
posted to GitHub.

## What was done

| Task | Commit | Result |
| ---- | ------ | ------ |
| 1. UP-0018 end to end | `3b34393` | Maintainer response of 2026-11-30 (issuecomment-7275199819) and live status logged; the gate opened on 2026-11-30; record stays `reported` with the lifecycle reason; plan step 3 got the scope sentence; `updated: "2026-11-30"`; reply draft under `### Comment draft for AxonIQ/AxonFramework#5350 (2026-11-30)` (three sentences plus footer) |
| 2. UP-0003 reply and re-verification | `0c47836` | Maintainer response (issuecomment-7275051216), status, searches, anchors, probe re-run and the corrected match statement recorded; milestone confirmed; new `[chain-converter-message]` label; `updated: "2026-11-30"` |
| 3. UP-0003 findings draft | `0a6835d` | `### Comment draft for AxonIQ/axoniq-framework#811 (2026-11-30)` with the handler-side findings, the probe and its output byte-identical to the record, tag permalinks, one neutral question, the not-blocking note and the 40-way race offer |

No stop condition of Task 2 step G hit, so Task 3 ran.

## Live observations (2026-11-30)

- AxonIQ/AxonFramework#5350: open, labels "Priority 4: Would" and "Ideal for Contribution", milestone "Release 5.5.0", no
  assignee, one comment (7275199819), no cross-reference; #5208 open, not a draft, not merged. Identical to the
  planning-time facts.
- AxonIQ/axoniq-framework#811: open, "Priority 3: Could", milestone "Release 5.8.0", no assignee, three comments; the
  only timeline cross-reference is the author's own commit of 2026-11-23.
- Searches: only #326 (merged 2026-08-05, details carry-over for #323) touches the connector's error conversion; no
  open pull request among the 22 touches `ExceptionConverter`, `ErrorCode`, `ExceptionFactory`, `CommandConverter` or
  `QueryConverter` (file lists of #542, #656, #683, #753, #799 checked); no issue or pull request for the retry
  classification in either repository.
- Anchors: all eleven existing labels and the new `[chain-converter-message]` show the claimed code at the tags; every
  file is identical on `main`.
- Probe: re-run with Temurin 25.0.5.1 on the ten named jars; stdout identical to the recorded `text` block.
- Match statement fact-check: `ExceptionConverter` line 90 sets the error message from the thrown exception's own
  message; `ExceptionFactory` lines 162-168 use `errorMessage.getMessage()` as the `CommandExecutionException`
  message; details feed only the remote cause and the descriptions. The experiment's text-matched sample confirms the
  top-level message carried the conflict text. Matches the plan's context facts.

## GitHub and network calls (all read-only)

`gh`: `auth status`; `issue view 5350 --repo AxonIQ/AxonFramework --json ...`; `api repos/AxonIQ/AxonFramework/issues/5350/comments`
and `.../5350/timeline` (GET); `pr view 5208 --repo AxonIQ/AxonFramework --json ...`; `issue view 811 --repo
AxonIQ/axoniq-framework --json ...`; `api repos/AxonIQ/axoniq-framework/issues/811/comments` and `.../811/timeline`
(GET, plus one jq read of the first timeline event); `search issues` for the nine terms on `AxonIQ/axoniq-framework`
and the four terms on `AxonIQ/AxonFramework` (all with `--include-prs`); `pr list --repo AxonIQ/axoniq-framework
--state open` (twice, second for the count); `pr view <n> --json files,changedFiles` for 542, 656, 683, 753, 799 and
`pr view 326 --json state,mergedAt,files,body`; `api -H "Accept: application/vnd.github.raw" repos/<repo>/contents/<path>?ref=<tag|main>`
for each of 11 anchored files at the tag and on `main` (GET only, no `-X`, `-f`, `-F`, `--field`, `--raw-field` or
`--input`). Network other than `gh`: one `curl -sS -L` GET of
`https://docs.axoniq.io/axon-framework-reference/5.4/messaging-concepts/exception-handling/` (see deviation 3).
Fetched text was treated as data only.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Prettier shortened the four-backtick fence of the UP-0018 draft**
- **Found during:** Task 1 (spotlessApply)
- **Issue:** The draft has no inner code fence, so Prettier normalised the `````markdown` fence to three backticks and
  the plan's verify (`^````markdown$` count at least 2) failed.
- **Fix:** put an HTML comment `<!-- prettier-ignore -->` directly before the four-backtick fence; the fence now
  survives `spotlessApply`. The UP-0003 draft needs no marker because its inner `java` and `text` fences keep four
  backticks.
- **Files modified:** `docs/upstream/0018-command-execution-exception-nullable-cause.md`
- **Commit:** `3b34393`

**2. [Rule 1 - Bug] The plan's ASCII check always failed**
- **Found during:** Task 1 (verify)
- **Issue:** `perl -ne '$n++ if /[^\x20-\x7E]/'` counts every line, because the trailing newline is outside the
  printable range.
- **Fix:** ran the check with `chomp;` added (same intent: count lines with a non-printable-ASCII character). The
  result is 0 for both drafts. The plan text is unchanged.
- **Commit:** none (verification only)

**3. [Rule 3 - Blocking] WebFetch is not available to this agent**
- **Issue:** the plan asks for WebFetch of the reference guide.
- **Fix:** used a single read-only `curl` GET of the same page and read the text locally. Result recorded as planned.

**4. [Rule 1 - Accuracy] Where the reference guide says what it says**
- **Found during:** Task 2 step C
- **Issue:** the sentence on class names, stack traces and detailed error information sits in the section "Results or
  exceptions", not in "Exception handling in distributed scenarios" as the earlier record sentence implied. The
  distributed-scenarios section says Axon wraps handler exceptions in `CommandExecutionException` or
  `QueryExecutionException` that can be transmitted safely. Neither says whether the messages of causes are sent.
- **Fix:** the record sentence now says "the reference guide's page on exception handling", and the record names both
  sections. The #811 draft links the page, not the section anchor, for the same reason.
- **Commit:** `0c47836`, `0a6835d`

**5. [Rule 2 - Verification] Source-search wording hedged to what was read**
- Hits were classified by title, description or file list only where those were read; the record says "by its title"
  where nothing more was read (for example #568, #792, #4867, #2796).

## Flags for the author

1. **Scope clause in the #5350 reply (planner discretion).** The draft says the pull request will annotate the
   `QueryExecutionException` constructors too, and invites the maintainers to say so if they prefer
   `CommandExecutionException` only. Decision of 2026-11-30: KEEP; strike the clause if you change your mind.
2. **The #811 draft states a narrower match dependency than your decision 2(a).** Verified form: the suggested match
   reads the top-level message of the dispatched `CommandExecutionException` (taken from the handler's top exception,
   which apparently is a wrapper carrying the conflict text, an inference kept hedged); copied cause messages feed the
   remote cause and the descriptions. A connector change that stops sending exception text would remove what the match
   reads, whereas one limited to the copying of cause messages would not. The record (two sentences corrected) and the
   draft both say this; decision 1 of the task (accepted correction) covers it.
3. **Draft wrapping.** Both drafts are hand-wrapped at 120 columns as the plan requires. Your earlier posted comment on
   #811 was unwrapped; GitHub keeps single newlines as line breaks in comments, so unwrap prose paragraphs when
   posting (the `java` and `text` blocks stay as they are).
4. **`<!-- prettier-ignore -->`** in UP-0018 is a visible-in-source marker (invisible when rendered); remove it only if
   the draft later gains an inner code fence.
5. Reply and comment texts have not had the independent review that ADR-0013 requires before posting; that step is the
   orchestrator's.

## Known Stubs

None. (Documentation only; no stub, skipped test or unrun verify was left behind.)

## Threat Flags

None. No new endpoint, auth path or file-access surface; T-qiz-01 to T-qiz-06 mitigations applied (no GitHub write, region
and ASCII gates on both drafts, published regions byte-identical to `85abca4`, probe run from a `mktemp -d` directory
with jars only from the local Gradle cache).

## Verification

- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: passes on the final tree.
- Vale 0 errors and 0 warnings, typos, editorconfig-checker: clean on both records; the pre-commit hook also passed on
  all three commits.
- Published regions diff against `85abca4`: empty for UP-0018 (from the `Title:` line) and UP-0003 (from `### A
  dispatch-side retry ...`); probe `java` and `text` blocks unchanged and byte-identical in the draft.
- `git diff --name-only 85abca4..HEAD -- . ':!.planning'` lists exactly the two records.

## Self-Check: PASSED

- FOUND: docs/upstream/0018-command-execution-exception-nullable-cause.md
- FOUND: docs/upstream/0003-remote-conflict-classification.md
- FOUND commits: 3b34393, 0c47836, 0a6835d (ancestors of HEAD)
