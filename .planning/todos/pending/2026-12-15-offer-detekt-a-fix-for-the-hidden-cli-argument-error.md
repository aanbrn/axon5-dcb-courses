---
created: 2026-12-15T00:00:00.000Z
title: Offer detekt a fix for the hidden CLI argument error
area: upstream
severity: minor
files:
  - docs/upstream/0035-detekt-plugin-default-language-version.md
---

## Problem

When the detekt CLI rejects an argument, the Gradle task shows only `There was a problem running detekt.`, also with
`--stacktrace`. The CLI wraps a parse error as `HandledArgumentViolation(e.message, usageText)` (`detekt-cli`,
`Main.kt`, `parseArguments`); for an error raised by `fail(...)` the message is null, and the plugin's `processResult`
(`detekt-gradle-plugin`, `DetektInvoker.kt`) shows the message or that fixed text, so the CLI's own text, such as
`"2.1" passed to --language-version, expected one of [...]`, never reaches the user. With the simplified fix of detekt
PR #9993 (UP-0035) a project whose Kotlin Gradle plugin default detekt does not support now hits this failure, as an
unsupported version set on the compile task already does. The author chose on 2026-12-15 to keep it out of #9993 and to
offer a separate small fix.

## Solution

After the maintainer has answered the reply on #9993 (the reply offers this fix): a small pull request that shows the
usage text of `HandledArgumentViolation` when its message is empty, with a test, through the upstream-contribution
skill and the author's approval. Search detekt/detekt for an existing report first.
