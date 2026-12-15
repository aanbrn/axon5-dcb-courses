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
user. The simplified fix of detekt PR #9993 (UP-0035) always passes both flags, so a project whose Kotlin Gradle plugin
default detekt does not support meets the unclear failure.

## Solution

Wait for the maintainer's answer to the reply on #9993, which asks whether to fix it in that pull request or apart.
Then verify the guess (when the message is null, show the `usageText` that Clikt's help formatter already
rendered through `formatMessage`; the messages of `MultiUsageError.errors` alone miss errors whose message is null by
design) with a test and prepare the
fix where the maintainer prefers, through the upstream-contribution skill and the author's approval. Search
detekt/detekt for an existing report first.
