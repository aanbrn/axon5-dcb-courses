---
phase: quick-261129-ig3
plan: 01
subsystem: upstream-records
tags: [upstream, UP-0018, axon, jspecify, issue-draft]
requires: []
provides:
  - UP-0018 issue draft that follows the AxonFramework enhancement template
  - UP-0018 record with the verified annotation history and corrected gate rationale
affects: [docs/upstream/0018-command-execution-exception-nullable-cause.md]
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
key-decisions:
  - "The record's gate rationale now rests on the verified #4251 history (base-class and one query cause annotated in the same change, none on CommandExecutionException) and on the open #5208 repeating the split"
requirements-completed: [UPS-01, UPS-03]
status: complete
duration: 10min
completed: 2026-11-29
actuals:
  tokens: 9000
  tasks: 2
  commits: 2
plan_head_before: bd386049c55e6bd52feac227225c27909141ca9f
plan_head_after: 0bf5eaf0a7f777239c4482ca6708bb558f6ea6f4
---

# Phase quick-261129-ig3 Plan 01: Apply the independent review to the UP-0018 issue draft Summary

The UP-0018 issue draft now follows the four headings of the AxonFramework enhancement template with the reviewer's body,
and the record tells the verified #4251, #4867 and #5208 annotation history. Nothing was published.

## Commits

| Task | Commit    | Message                                                                      |
| ---- | --------- | ---------------------------------------------------------------------------- |
| 1    | `037f194` | docs(quick-261129-ig3): rewrite the UP-0018 issue draft to the enhancement template |
| 2    | `0bf5eaf` | docs(quick-261129-ig3): correct the UP-0018 root cause and gate rationale    |

Only `docs/upstream/0018-command-execution-exception-nullable-cause.md` changed in these commits (the plan and
`COVERAGE.md` came from the orchestrator's pre-dispatch commit `bd38604`).

## Re-verification: every `gh` call (all read-only GETs) and one fetch

All planning-time facts were re-confirmed; no observation differed.

| Call                                                                                                                         | Observation                                                                                                               |
| ---------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------- |
| `gh auth status`                                                                                                             | logged in (precondition)                                                                                                  |
| `gh api -X GET repos/AxonIQ/AxonFramework/contents/.github/ISSUE_TEMPLATE/2_enhancement_request.md` (raw)                    | exactly the four headings Enhancement Description, Current Behaviour, Wanted Behaviour, Possible Workarounds              |
| `gh api -X GET .../contents/messaging/src/main/java/org/axonframework/messaging/{commandhandling,queryhandling,core}/*.java?ref=axon-5.4.2` (raw; the three exceptions, `commandhandling/package-info.java`, `SimpleQueryBus.java`) | `CommandExecutionException` plain cause at 42, 55, 70, 96; `QueryExecutionException` `@Nullable` at 41, plain at 53, 68, 94; `HandlerExecutionException` `@Nullable` at 70, 75, 93, 108, 135; package-info line 20 `@NullMarked`; `SimpleQueryBus` 229-230 `new QueryExecutionException(` / `"Subscription update buffer overflow", null` |
| same two subclass files and `HandlerExecutionException` at `?ref=main` and `?ref=axon-5.4.x`                                 | identical cause declarations                                                                                              |
| `gh api -X GET repos/AxonIQ/AxonFramework/pulls/4251 --jq '{title,merged_at,merge_commit_sha}'`                              | `[#3816] Adopt JSpecify nullability annotations - Nullmarked`, merged 2026-03-05T16:06:49Z, `fe22bc9995ca64c10cc8e667347dd1c9f0b994be` |
| `gh api -X GET repos/AxonIQ/AxonFramework/commits/fe22bc9995ca64c10cc8e667347dd1c9f0b994be --jq '[.parents[].sha]'`          | single parent `85b88529a177f784e0cd5932ca00a27bad340d66`                                                                  |
| the three exception files and three package-info files at the parent ref and at the squash ref (raw)                         | parent: no `@Nullable` cause in any class, no `@NullMarked` (the `queryhandling` package-info did not exist at the parent, 404). Squash: three package-info files `@NullMarked`; all three `HandlerExecutionException` constructors and only the two-argument `QueryExecutionException` constructor have `@Nullable` cause; no `CommandExecutionException` constructor has it; `SimpleQueryBus` called `new QueryExecutionException("Subscription update buffer overflow", null)` at both refs |
| `gh api -X GET repos/AxonIQ/AxonFramework/pulls/4867 --jq '{title,merged_at,merge_commit_sha,body}'`                         | merged 2026-08-05T07:20:42Z, merge commit `a71833c27e8acfcb613813d2638d88b83ab852ae`; body says "one step closer" to throwing a custom `CommandExecutionException` or `QueryExecutionException`, including domain-specific details |
| `gh api -X GET repos/AxonIQ/AxonFramework/commits/a71833c27e8acfcb613813d2638d88b83ab852ae` (patches)                        | `@Nullable` added to `details`, new `Converter` constructor with plain cause on both subclasses; no existing cause changed |
| `gh api -X GET repos/AxonIQ/AxonFramework/pulls/5208 --jq '{title,state,draft,updated_at}'`                                  | open, not a draft, updated 2026-11-19T08:00:12Z                                                                           |
| `gh api -X GET 'repos/AxonIQ/AxonFramework/pulls/5208/files?per_page=100'` (patches)                                          | new `VersionedType` constructor: plain `Throwable cause` on `CommandExecutionException`, `@Nullable Throwable cause` on `QueryExecutionException` |
| `curl -sL https://kotlinlang.org/docs/whatsnew21.html` (read-only fetch)                                                      | section "Change of JSpecify nullability mismatch diagnostics severity to strict" in Kotlin 2.1.0                           |

No other `gh` command was run; no write of any kind reached GitHub, and nothing was pushed.

## Local compiler probes

Classpath: only `axon-messaging-5.4.2.jar` and `axon-common-5.4.2.jar` from the Gradle cache; no compiler flag;
`kotlinc-jvm 2.4.21 (JRE 25.0.5.1+2-LTS)`, `javac 25.0.5.1`; scratch directory removed afterwards.

| Probe                                                                                       | Result                                                                    |
| ------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- |
| 1. the draft's Kotlin block                                                                 | exit 1, `error: null cannot be a value of a non-null type 'Throwable'.`   |
| 2. same class with `RuntimeException("x")` as cause                                         | exit 0                                                                    |
| 3. Kotlin class extending `HandlerExecutionException` with `("Too busy", null, mapOf(...))` | exit 0                                                                    |
| 4. Java class extending `CommandExecutionException`, `super("Too busy", null, Map.of(...))` | exit 0 (`javac`)                                                          |

## Deviations from Plan

None - plan executed exactly as written. Two observations, neither a deviation:

- The plan's fact "no `@NullMarked` in the `commandhandling`, `queryhandling` and `core` package-info files" at the
  parent holds, with the nuance that `queryhandling/package-info.java` did not exist there at all. The record words it
  as "none of the three classes annotated a cause", which is accurate either way.
- The Task 2 gate failed once on three hand-wrapped lines over 120 columns (two in the new Root cause text, one in step 3);
  they were rewrapped and the gate re-run green before the commit.

## Gates (final tree)

`checkUpstreamRecords`, `spotlessCheck`, Vale (0 errors, 0 warnings), typos, editorconfig-checker: all pass. The record
front matter is byte-identical to `0c2533e` (`open`, `upstream: []`, `reported: null`), the draft's title, Kotlin block
and error block are byte-identical to `0c2533e`, and `git grep 'UPSTREAM: UP-0018' -- backend` still lists line 29 of
`CommandOverloadedException.kt`.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- FOUND: docs/upstream/0018-command-execution-exception-nullable-cause.md
- FOUND commit `037f194`, FOUND commit `0bf5eaf` (both ancestors of HEAD)
