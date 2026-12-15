# Reply draft: detekt/detekt#9993, review of 2026-12-14

- **Target:** a reply on detekt/detekt#9993 to the review of 3flex of 2026-12-14T21:34:20Z, changes requested at
  `5683203d83` (https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915).
- **When:** after the author's own review of the code and his push of the new commit, `1e0759a4e1` in the scratch clone.
  The reply names that short SHA, which changes if the commit is amended before the push. The author posts it himself,
  because detekt asks that a person writes every reply.
- **Order of the steps:** push of the new commit, edit of the pull request body (`gh pr edit 9993 --body-file`, the body
  is the Pull request draft of UP-0035), this reply, re-requested review.
- **Mention:** `@3flex` is intentional. The reply asks the maintainer a question.
- **AI footer:** the draft carries none. The author decides whether to add one.

<!-- reply:start -->

@3flex Agreed, it was far more than the problem needs. The fix is now one `.orElse` on each version convention in `SharedTasks.kt`, in 1e0759a4e1: the language version falls back to `KotlinVersion.DEFAULT`, and the API version to the task's language version.

The first version tried to guarantee that no build would start to fail because of the new default, so it checked the default against the versions the CLI accepts and guarded every case where it couldn't know them. Even for that goal it wasn't the simplest solution, and the goal itself wasn't worth it: an unsupported version set on the compile task already fails today.

I removed everything else: the check of the selected tool version, the check of version options in the free compiler arguments, reading the CLI's supported language versions at build time, and most of the tests.

One consequence: a project whose default detekt doesn't support, such as Kotlin Gradle plugin 2.1, now fails `detektMain`, as it fails today when it sets 2.1 on the compile task. Setting the version on the detekt task restores the old behaviour. The failure only says "There was a problem running detekt." As far as I can tell, that is because the plugin now passes both `--api-version` and `--language-version`: Clikt reports two rejected options as one `MultiUsageError`, which has no message of its own, and the plugin shows only the message of `HandledArgumentViolation`. Clikt renders the errors into the formatted help, which `parseArguments` in `Main.kt` already keeps as `usageText`, so using that text when the message is null might be enough to show `"2.1" passed to --language-version, expected one of [...]` in the Gradle output. Would you rather have that fixed in this PR or in a separate one?

The reproducer is in #9992 under Steps to Reproduce. The shortest one: Kotlin Gradle plugin 2.5.0, detekt 2.0.0-alpha.7 and `fun newId(): String = Uuid.generateV7().toString()`; `detektMain` asks for an opt-in that 2.5 doesn't need.

Do you see anything else that could be simpler?

<!-- reply:end -->
