# Reply draft: detekt/detekt#9993, review of 2026-12-14

- **Target:** a reply on detekt/detekt#9993 to the review of 3flex of 2026-12-14T21:34:20Z, changes requested at
  `5683203d83` (https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915).
- **When:** after the author's own review of the code and his push of the new commit, `0cc05b7a1e` in the scratch clone.
  The reply names that short SHA, which changes if the commit is amended before the push. The author posts it himself,
  because detekt asks that a person writes every reply.
- **Order of the steps:** push of the new commit, edit of the pull request body (`gh pr edit 9993 --body-file`, the body
  is the Pull request draft of UP-0035), this reply, re-requested review.
- **Mention:** `@3flex` is intentional. The reply asks the maintainer a question.
- **AI footer:** the draft carries none. The author decides whether to add one.

<!-- reply:start -->

@3flex Agreed, the change was more than the problem needs. I simplified it in 0cc05b7a1e.

Removed:

- The check of the selected detekt tool version. The cost: a CLI selected through `toolVersion` is now judged by detekt's own Kotlin, so an older CLI selected that way can receive a default it rejects.
- The check of version options in the free compiler arguments.
- Reading the CLI's supported language versions at build time, with its extra configurations and `BuildConfig` fields.
- Most of the tests and the long comment.

Kept: one range check, so the default is passed only when the CLI can take it. Without it, a project on Kotlin Gradle plugin 2.1 (default language version 2.1), green today, would start to fail, because the CLI rejects 2.1. Versions set on the compile task or on the detekt task still win.

The window runs from three versions below the Kotlin that detekt is built on, which the Kotlin docs promise on the JVM, to one version above it. The upper bound is not documented, only observed: Kotlin 2.4.10 accepts 2.5, and Kotlin 2.5.0 accepts 2.6 and 2.7. That fixes the case of the issue, detekt on Kotlin 2.4.10 with Kotlin Gradle plugin 2.5.0. A Kotlin Gradle plugin more than one version ahead gets no flag, as today.

Do you see anything else that could be simpler?
<!-- reply:end -->
