---
phase: quick-261201-vss
plan: 01
subsystem: upstream
tags: [upstream, axon-framework, jspecify, kotlin, pull-request-draft]
status: complete
requires: [UP-0018 recorded pull request plan, maintainer invitation on AxonIQ/AxonFramework#5350]
provides:
  - local unpushed branch enhancement/5350/nullable-execution-exception-cause (one commit) in the fork clone
  - evidence logs under /Users/afanasyev/.cache/af-5350/evidence/
  - UP-0018 pull request draft section
  - REVIEW-BRIEF.md for step 6
affects: [docs/upstream/0018-command-execution-exception-nullable-cause.md]
tech-stack:
  added: []
  patterns: [evidence logs headed by HEAD and UPSTREAM SHAs and ending in the exit status]
key-files:
  created:
    - .planning/quick/261201-vss-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md
    - /Users/afanasyev/.cache/af-5350/repro/Repro.kt
  modified:
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - /Users/afanasyev/.cache/af-5350/wt/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java
    - /Users/afanasyev/.cache/af-5350/wt/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java
decisions:
  - "UP-0018 pull request body carries the 'Generated with Claude Code' line (robot emoji and link) as its own paragraph directly before the ADR-0013 footer, as in #5338 (author decision relayed by the coordinator on 2026-12-01); it is the one line exempt from the plain-ASCII gate"
  - "UP-0018 pull request body offers a Kotlin compile-time test in extensions/kotlin, because those modules compile with Kotlin 2.4.21 and no -Xjspecify-annotations option (JSpecify strict by default)"
metrics:
  duration: 16min
  completed: 2026-12-01
actuals:
  tokens: 4500
  tasks: 3
  commits: 1
plan_head_before: 2f82f2c978658490e614e16b1c6a1240763ea3c4
plan_head_after: 03c3df6f1a880b2655f1ce802fd9d39c44c1f614
---

# Phase quick-261201-vss Plan 01: Prepare the upstream pull request for UP-0018 Summary

One annotation-only commit (`@Nullable` on 4 `CommandExecutionException` and 3 `QueryExecutionException` cause
parameters) on a local, unpushed branch of the fork, proven red-then-green by a Kotlin reproduction and passing the
JDK 21 module verify, the JDK 25 exception tests, the IntelliJ formatter and Qodana diff mode; plus the pull request
draft appended to UP-0018 and a results-free review brief for step 6.

`commits: 1` counts this repository only; the AxonFramework branch holds its own single commit `ca8f376338`.

## Clone snapshot

Before (2026-12-01, matches the planning facts): main working tree on
`enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f5f742b6885d33d85fa000256b25927`,
`status --porcelain` empty, stash empty, refs checksum `d0a1eac53bf7b56682acf8c62c966d9f62e1911b`, worktrees: main and
`/Users/afanasyev/.cache/af-qodana/wt` (detached at `02a61bbd5f`); `R` did not exist.

After: identical for everything the plan does not own (refs checksum without the new branch still
`d0a1eac53bf7b56682acf8c62c966d9f62e1911b`, main tree on the same branch and clean, stash empty, af-qodana at
`02a61bbd5f`). New, owned by this plan: branch `enhancement/5350/nullable-execution-exception-cause` (at
`ca8f376338ea105b87e474f09fc7f23d32d50396`, tracking `upstream/main` as set by `worktree add -b`), worktree
`/Users/afanasyev/.cache/af-5350/wt` on it, detached worktree `/Users/afanasyev/.cache/af-5350/qodana-wt` at the same
SHA (clean). `origin` has no `enhancement/5350/*` branch. The local `upstream/main` ref moved from `dabd5dccad` to
`24867d5533` with the fetch.

## Base and commit

- `U` = `24867d5533d803e8a057ee393a03da2b5269a527` (2026-12-01, "Adjust setup settings for Maven specifically"). Six
  fetches (step B, before the green run, the JDK 21 verify, the formatter, the JDK 25 run and Qodana) never moved it:
  0 rebases.
- Commit `ca8f376338ea105b87e474f09fc7f23d32d50396`, author Alexey Afanasyev (clone identity), subject
  `[#5350] Accept a null cause in command and query execution exceptions`, body wrapped at 72 with the co-author
  trailer. Diff: 2 files, 7 insertions, 7 deletions, each removed line equal to its added line minus `@Nullable `.

## Step 2 search (live, 2026-12-01)

- `gh pr list` (27 open pull requests, drafts included, with files): only #5208 touches `CE`, `QE` or `HE` (it touches
  all three plus their tests).
- `gh search prs` / `gh search issues` for the three class names: open PRs #5208 and #3944 (the latter mentions
  `QueryExecutionException` but changes none of the three files); no PR updated since 2026-11-29; open issues #5350,
  #4949 (the issue of #5208) and #1415 (unrelated, "Improved API for Aggregate State Transitions"); no issue closed
  since 2026-11-29.
- #5208: OPEN, not a draft, not merged, updated 2026-11-19, head `6942d4183e`. Its diff adds
  `CommandExecutionException(String, Throwable cause, @Nullable Object, @Nullable VersionedType)` (non-null cause) and
  `QueryExecutionException(String, @Nullable Throwable cause, ...)` (nullable cause). Not a competing fix.
- `git log --since=2026-11-29 upstream/main -- CE QE HE`: empty (last change `b16b04f7ad`, 2026-08-04).
- Base check: 4 plain `Throwable cause` in `CE`, 3 in `QE`, both import `org.jspecify.annotations.Nullable`, all 5 in
  `HE` `@Nullable`. The only main-source subclasses of `HandlerExecutionException` are `CE` and `QE`.

## Evidence (`/Users/afanasyev/.cache/af-5350/evidence/`)

| Log | HEAD | Result |
|-----|------|--------|
| `build-base.log` | `U` | reactor `package` + `cp.txt`, BUILD SUCCESS |
| `repro-base.log` | `U` | 8 x `null cannot be a value of a non-null type 'Throwable'.` (lines 4, 8-14), `exit 1`; control line 17 compiles |
| `repro-base-strict.log` | `U` | same 8 errors with `-Xjspecify-annotations=strict`, `exit 1` |
| `build-head.log` | `ca8f376338` | reactor `package` + `cp.txt`, BUILD SUCCESS |
| `repro-head.log` | `ca8f376338` | `exit 0` |
| `repro-head-strict.log` | `ca8f376338` | `exit 0` |
| `verify-jdk21.log` | `ca8f376338` | Temurin 21.0.13.1, Maven 3.10.2, checkstyle 3.6.0 `check` in axon-parent, common, conversion, update, messaging; tests: common 605 (9 skipped), conversion 191, update 55, messaging 5592 (616 skipped), 0 failures/errors; BUILD SUCCESS, `exit 0` |
| `test-jdk25.log` | `ca8f376338` | Temurin 25.0.5.1; `QueryExecutionExceptionTest` 2, `CommandExecutionExceptionTest` 2, 0 failures; BUILD SUCCESS, `exit 0` |
| `format.log` | `ca8f376338` | IntelliJ IDEA 2026.3 (IU-263.7307.200) `format -dry -s axon_code_style.xml`: both files "Formatted well", `exit 0`, `ADDED_LINES_REFORMATTED=0` |
| `qodana.log` | `ca8f376338` | Qodana for JVM 2026.3 (QDJVM-263.8362, image `jetbrains/qodana-jvm-community:2026.3@sha256:5420d961...`), `scoped` script, `qodana.recommended`, `--diff-start=U`: `Analysis results: 0 problem detected`, `exit 0`; Q back at `ca8f376338`, clean |

kotlinc: `kotlinc-jvm 2.4.21 (JRE 25.0.5.1+2-LTS)`. `cp.txt` holds 3 reactor jars from `W` (common, update, conversion)
and no `org/axonframework` artifact from `~/.m2`. All logs carry `HEAD=` and `UPSTREAM=24867d5533...` headers.
IDE directories isolated via `IDEA_PROPERTIES=/Users/afanasyev/.cache/af-5350/idea/idea.properties` (config, system,
log and plugins under `R/idea`, confirmed populated). The Qodana Maven cache was copied (not moved) from
`/Users/afanasyev/.cache/af-qodana/cache/.m2`.

## Kotlin test offer

Included in the body. `extensions/kotlin/pom.xml` sets `kotlin.version` 2.4.21 and only `-Xjsr305=strict`; no POM in
the clone sets `-Xjspecify-annotations` and only `examples/university-demo-kotlin` overrides the language version
(2.2, still strict JSpecify). `extensions/kotlin/kotlin` depends on `axon-messaging`.

## GitHub and network calls (all read-only)

- `gh pr list -R AxonIQ/AxonFramework --state open --limit 300 --json number,title,isDraft,files`
- `gh search prs <term> -R AxonIQ/AxonFramework --state open ...` and `gh search prs <term> ... --updated '>=2026-11-29'`
  for each of the three class names (6 calls)
- `gh search issues <term> -R AxonIQ/AxonFramework --state open ...` and
  `gh search issues <term> ... --state closed --closed '>=2026-11-29'` for each of the three names (6 calls)
- `gh pr view 5208 -R AxonIQ/AxonFramework --json state,isDraft,mergedAt,updatedAt,files,baseRefName,headRefOid`
- `gh pr diff 5208 -R AxonIQ/AxonFramework` (issued once with a trailing `--`, then without, in one command line)
- `gh pr view 5338 --repo AxonIQ/AxonFramework --json body,title,state` (coordinator request)
- `git -C <clone> fetch upstream main` 6 times; `git -C <clone> ls-remote --heads origin 'refs/heads/enhancement/5350/*'`
  twice. No push, no pull request, comment, reaction, fork or `gh api` write.

## Deviations from Plan

1. **[Coordinator instruction] Claude Code line in the body.** Mid-run the coordinator relayed an author decision: the
   body carries `🤖 Generated with [Claude Code](https://claude.com/claude-code)` as in #5338. Placed as its own
   paragraph directly before the footer (as #5338 does), the decision recorded in the Publication note, and the
   plain-ASCII gate run with that one line exempted (all other body lines ASCII). The brief tells reviewers the same.
2. **[Rule 3 - Blocking] Verify commands split.** The worktree-isolation sandbox refuses compound shell commands that
   mention git. The plan's `<automated>` verify chains were run as separate single `git -C` commands plus git-free
   check scripts in the session scratchpad (`check1.sh`, `check2.sh`, `check3.sh`) fed with the SHAs from those calls;
   the Qodana header and `docker run` were issued as two plain commands. Every check of the three verifies passed. The
   `check3.sh` fence-count line reports a false FAIL from its own quoting (backticks inside an eval string); a direct
   `grep -c -x` gives 3 opening and 3 closing four-backtick fences, as required.
3. **[Rule 1 - Lint] Vale findings in the draft notes.** Vale flagged `checkstyle`, `JSpecify` (spelling) and
   `AxonIQ` in prose (ADR-0019); fixed with code spans as the record uses elsewhere and the name "Axoniq". Overlong
   lines were rewrapped; the brief's long commands were shortened with `<clone>`/`<branch>` placeholders.
4. **Extra evidence logs.** `build-base.log` and `build-head.log` record the two reactor builds of steps E and H.

## Flags for the orchestrator

- Step 6 is still to run: fresh agents with `REVIEW-BRIEF.md`, review rounds until no major finding, a control review,
  then a final sync with upstream `main` and the final review.
- The draft ends with the ADR-0013 footer, preceded by the Claude Code line per the author's decision above.
- Worktrees `W` (`/Users/afanasyev/.cache/af-5350/wt`) and `Q` (`/Users/afanasyev/.cache/af-5350/qodana-wt`) stay in
  place for steps 6 and 7. `W/messaging/target` holds the last build (JDK 25 test run recompiled the classes).
- The branch tracks `upstream/main` (git default for `worktree add -b ... upstream/main`); set the push target
  explicitly at step 7.

## Self-Check: PASSED

- FOUND: `docs/upstream/0018-command-execution-exception-nullable-cause.md` (draft heading, title, fenced body)
- FOUND: `.planning/quick/261201-vss-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md`
- FOUND: `/Users/afanasyev/.cache/af-5350/repro/Repro.kt` and all 10 evidence logs
- FOUND: commit `03c3df6` in this repository; commit `ca8f376338` on the AxonFramework branch
