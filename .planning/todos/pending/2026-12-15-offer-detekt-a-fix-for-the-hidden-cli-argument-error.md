---
created: 2026-12-15T00:00:00.000Z
title: Offer detekt a fix for the hidden CLI argument error
area: upstream
severity: minor
files:
  - docs/upstream/0035-detekt-plugin-default-language-version.md
---

## Problem

When the detekt CLI rejects both `--api-version` and `--language-version`, the Gradle task shows only `There was a
problem running detekt.`, also with `--stacktrace`. Clikt reports the two errors as one `MultiUsageError` whose message
is null; `parseArguments` in `detekt-cli` `Main.kt` passes that null on in `HandledArgumentViolation`, and the plugin's
`processResult` (`DetektInvoker.kt`) falls back to its fixed text. With one rejected option the message reaches the
user. Since 2026-12-27 detekt PR #9993 (UP-0035) passes no version of its own, so today only a build that sets both
versions to ones that detekt does not support meets the unclear failure. From Kotlin 2.5.20 on the compile tasks always
set both (KT-92039), so every build whose language version detekt does not support will meet it, whether that version is
too new or too old.

## Solution

Wait until #9993 is merged or closed, so that detekt reviews one change of ours at a time. The question in the reply of
2026-12-15, whether to fix this in #9993 or apart, got no answer. #9993 is about another concern now, so the fix gets a
pull request of its own.

Then verify the guess (when the message is null, show the `usageText` that Clikt's help formatter already
rendered through `formatMessage`; the messages of `MultiUsageError.errors` alone miss errors whose message is null by
design) with a test and prepare the
fix through the upstream-contribution skill and the author's approval. Search
detekt/detekt for an existing report first.
