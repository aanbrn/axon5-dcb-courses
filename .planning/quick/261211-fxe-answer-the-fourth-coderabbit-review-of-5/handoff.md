# Handoff: answer to the fourth CodeRabbit review of AxonIQ/AxonFramework#5387 (261211-fxe)

## Live state

Read with GET on 2026-12-11 at 05:45:08Z (UTC). #5387 is open, not a draft, at the head `PUB`
`f2ec1bb865033a791b2fac3f10dc7cbc38153a2c`, `REVIEW_REQUIRED`. Since the author's posts of 04:13:45Z to 04:13:50Z, only
`coderabbitai[bot]` wrote: review 6292889598 with inline comment 4883082462 (04:23:02Z), comment 7609757821 (04:23:09Z,
automatic reviews paused) and review 6292918860 with reply 4883107110 in thread 4881477590 (04:26:40Z). No maintainer
commented or reviewed.

Path: continue

## Sync

UP_MAIN=292888621193010cf31637c2290113b4bc53f31b

Its date is 2026-12-10T13:15:10Z. `R/scripts/sync-fxe.sh` compared 18 paths (the files changed between `BASE` and `PUB`
and the core files the resolver depends on) between `BASE` and `UP_MAIN`: all 18 the same, `result=0`
(`<E>/sync-fxe.log`).

## Start

2026-12-11 05:45Z. `<E>/refs-before-fxe.txt` written first (277 lines). Scripts copied with `-fxe` names: `sync-fxe.sh`,
`g-fxe.sh` (JDK 21 `verify` and the JDK 25 test class only; with one new commit, the head `verify` is its build alone,
so `X` stays at `BASE`), `fmt-fxe.sh`, `qodana-fxe.sh`, `qodana-gates-fxe.sh` (comparison base
`<E>/qodana-axc.sarif.json`, the SARIF of the tree of `PUB`) and `cr-run22-fxe.sh`. Docker was running.

## Verification of the finding

Each claim against `AnnotationBasedTagResolver.java` at `BASE` and the probe of 261211-axc (`<E>/probe-f2-axc.log`):

- A wrapped `Iterable` gave one tag per non-null item under the member's own key: the explicit key, else the member
  name (`AnnotationBasedTagResolver.java:164-170`, `:191-193`). For a getter the member name is its name with `get`
  stripped (`AnnotationBasedTagResolver.java:122`, `:218-233`), so a value class getter keeps its mangled suffix: probe
  line 65, `ItemsGetterNoKey default=[items-5NH899c=a, items-5NH899c=b]`.
- A wrapped `Map` without a key gave one tag per entry under the entry key, "regardless of property name"
  (`AnnotationBasedTagResolver.java:180-184`), also through a getter: probe line 57, `LabelsGetterNoKey
  default=[region=EU, tier=gold]`.
- A wrapped `Map` with an explicit key gave one tag per entry value under that key
  (`AnnotationBasedTagResolver.java:171-179`): probe lines 55 and 59, `default=[label=EU]`.
- This resolver gives one tag with the `toString()` of the value class: probe lines 54 to 68 (`kotlin=` rows) and the
  `WrappedCollections` row of the test class (`labels=box_{region=eu}`).
- Between `PREV` `4555efa250` and `PUB`, `AnnotationBasedKotlinTagResolver.kt` changed only KDoc lines, so the probe
  holds at `PUB`.

Line 102: kept, line 102 gives the rule of lines 100-101 for a value class that holds one value: AnnotationBasedTagResolver.java:187-193 key that one tag by the explicit key, else the member name, which for a getter keeps its mangled suffix (AnnotationBasedTagResolver.java:122, probe line 65); a wrapped Map tagged without a key never used the member name, because AnnotationBasedTagResolver.java:180-184 key each tag by the entry key (probe line 57), so the new lines name that exception after line 102, as line 103 names another one, and line 102 stays within 120 columns.

## Fix

`8619ea95a4` `[#5328] Name the old tag keys of value classes wrapping collections`, on `PUB` (first `dbaee55391`,
folded into `b3623817ba` after the first fresh round and Codex, then into `8619ea95a4` after the confirming round, each
time with an `amend!` commit and `rebase -i --autosquash PUB`). Line 105 of the guide,

```text
Such a member was tagged once per entry or item, and now gets one tag with the `toString()` of the value class.
```

becomes three lines:

```text
Such a member was tagged once per entry or item of the wrapped value, under the key it had for a single value.
A wrapped `Map` tagged without a key used its entry keys instead, also through a getter or function, never the JVM name.
Now such a member gets the `toString()` of the value class as its tag value, under the key given above.
```

This refines the wording accepted by the author, which as one line is 176 columns, leaves out the wrapped `Map` with an
explicit key (one tag per entry value under that key) and does not answer CodeRabbit's follow-up on the getter. The
first commit said "under the member's own key" and "Now it gets one tag"; the fold follows fresh-agent findings F-01
and F-02 and Codex findings F-01 and F-02 (see below): "the key it had for a single value" covers the explicit key,
the field name and the mangled getter name of line 102, and the last line names no tag count, because `@EventTag` is
`@Repeatable` and a member with several keys gets one tag per key. The confirming round added "or function" to the
`Map` line (a keyless function returning such a value class also used the entry keys) and "the key given above" to the
last line (the new key of lines 100-102, not the old key of line 105). The `Map` line is exactly 120 columns. The resolver and its tests stay unchanged: the old
tags are core's behaviour, covered by `MapTests` and the iterable tests of `AnnotationBasedTagResolverTest` at `BASE`,
and the `WrappedCollections` row already asserts the new tags and that core's differ.

Sentence per line: read, 3 added lines, each one whole sentence

## Gates

NEW_COMMITS=1

GATES=green

On `8619ea95a4` against `UP_MAIN`: JDK 21 `verify` of `PL` exit 0 with 0 Checkstyle violations
(`<E>/verify-j21-fxe.log`); JDK 25 `AnnotationBasedKotlinTagResolverTest` 41 tests, 0 failures, 0 errors
(`<E>/test-j25-fxe.log`); `X` untouched at `BASE`. Formatter dry run: only the known line 18 of
`extensions/kotlin/kotlin/pom.xml` (`<E>/format-fxe.log`). Qodana: the planted probe was reported (`UnusedSymbol`,
`SameReturnValue`), then the head gave 70 problems against 70 at `PUB` (`<E>/qodana-axc.sarif.json`), all of accepted
kinds, none in main code, none only at the head. The same gates were green on `dbaee55391` and on `b3623817ba` before each fold.

## Local CodeRabbit review

- Run 22, 2026-12-11: version 0.9.7 before, head `dbaee55391`, base `BASE`, mode `review --committed --plain`, no new
  findings (one previous finding listed by the CLI, already answered in earlier tasks), pin restored to 0.9.7 after the
  CLI updated itself to 0.9.9 (`<E>/coderabbit-run-22.txt`).
- Run 23, 2026-12-11: version 0.9.7 before, head `b3623817ba` (after the fold), base `BASE`, mode `review --committed
  --plain`, no new findings, pin restored to 0.9.7 (`<E>/coderabbit-run-23.txt`).

- Run 24, 2026-12-11: version 0.9.7 before, head `8619ea95a4` (after the second fold), base `BASE`, mode `review
  --committed --plain`, no new findings, pin restored to 0.9.7 (`<E>/coderabbit-run-24.txt`).

CR_LAST_HEAD=8619ea95a4d31f8050b4f95d6c32d281b8a5bc23

## Drafts

- `draft-reply-4883082462.md`: the reply to the new inline comment; it names the old keys of each case, the
  `region=eu` example, the new tag under `labels` and the commit `8619ea95a4`.
- `draft-reply-4881477590.md`: a second reply in that thread, because CodeRabbit's follow-up 4883107110 asks for a
  clarification of line 102 and keeps the thread open; it states the line 102 decision and the `region=EU` example. The
  author can drop it at approval.

No body edit: the migration bullet of the live body lists the old keys "for a mangled getter or function, and the
expanded entries or items of a value class that wraps a `Map` or an `Iterable`" without stating their keys, so it stays
true after the commit, and the fresh agent confirmed that it holds.

## Fresh-agent rounds

- Round 1: major 0, minor 3, nit 1 (`review-fresh-1.md`). F-01 (minor, "Now it gets one tag" after the `Map` line
  reads as about that line only and does not give the new key): fixed, the last line says "such a member" and "under
  the key of a single value". F-02 (nit, "the member's own key" undefined): fixed with its proposed wording. F-03
  (minor, reply 1 said "the member's own key" for an explicit key): fixed, the reply lists the explicit key, the member
  name and the mangled getter name. F-04 (minor, reply 2 scoped line 102 to "holds one value", which leaves out the
  items of a wrapped `Iterable`): fixed with its proposed first sentence.

- Round 2 (confirming, on `b3623817ba`): major 0, minor 0, nit 3 (`review-fresh-2.md`). F-01 (the `Map` line names
  the getter but not the function): fixed, "also through a getter or function". F-02 ("the key of a single value" can
  read as the old key of line 105): fixed, "under the key given above". F-03 (reply 1 names the mangled name for a
  getter only): fixed, "for a getter or a function"; reply 2 got the same "or function". Its remark that both replies
  open with "Right, thanks:" does not hold (reply 2 opens with "Line 102"), so nothing changes there.

FRESH_ROUNDS=2

FRESH_AUTHOR_ASKED=2026-12-11T06:20Z: yes, run a confirming round on `b3623817ba` with the revised replies

## Codex review

`review-codex-fxe.md`, on `dbaee55391`, four findings rated HIGH:

- F-01 (the "member's own key" ambiguity; null and duplicate items; "never the JVM name"): the key ambiguity is fixed
  by the fold, as fresh-agent F-02. No change for the rest: "once per entry or item" describes core's expansion, whose
  skipping of null items and set semantics are core's own behaviour outside this note, and "never the JVM name" says
  how the key was chosen, which an entry key that happens to equal the name does not contradict.
- F-02 (one member can have several keys, so "one tag" is wrong): verified (`EventTag` is `@Repeatable` at `BASE`) and
  fixed by the fold; the last line names no tag count.
- F-03 (lines 100-102 overstate the key change: a getter of a local class is not mangled): no change. Lines 100-102
  are published text outside both CodeRabbit comments, and line 102 states the change from "the mangled JVM name", so a
  getter without one has no change to describe; the boundary rule of the contract todo applies.
- F-04 (line 99, a value class whose `toString()` returns the wrapped string keeps matching criteria): no change. Line
  99 is published text outside both comments; the default `toString()` of a value class names the class, and an
  overriding one is the user's own choice, an exotic case under the boundary rule.

The author is asked whether a confirming fresh round runs, because Codex rated the findings behind the fold HIGH.

Search before the confirming round (GET, 2026-12-11T06:18Z, at the author's request): #5387 and #5392 unchanged (heads
`f2ec1bb865` and `a4367c291d`, no comment or review after 04:26:40Z), nothing new on #5328, and `gh search prs` and
`gh search issues` (updated on or after 2026-12-11) for `AnnotationBasedKotlinTagResolver`, `AnnotationBasedTagResolver`
and "value class" found only #5387 and #5392.

## Refs after

`<E>/refs-after-fxe.txt` equals `<E>/refs-before-fxe.txt` without the lines of the branch and the worktrees `W` and
`Q`; `refs/remotes/origin/enhancement/5328/kotlin-tag-resolver` is still `PUB`, and `X` is at `BASE`.
