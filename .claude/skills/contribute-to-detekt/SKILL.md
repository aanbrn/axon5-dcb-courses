---
name: contribute-to-detekt
description: What work in detekt/detekt needs on top of upstream-contribution, with the rules of the target to read first, its policy on AI-assisted contributions, the checks with their commands, what the maintainers keep asking for and the files that stay untouched. Use it when planning, writing, reviewing or verifying a change for detekt/detekt, and when answering a review there.
---

# Contribute to detekt

This skill says how work in detekt/detekt is done. It adds what is particular to that repository to the
`upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says when to load it.

Last refresh: 2026-12-27, against `b79d997bedced40c475d69912b963da49db0c0e3` of `main` and the reviews up to 2026-12-26.

## Read the rules of the target first

Before you plan or change anything, read these on the branch `main` of the target:

- `AGENTS.md`, the official guidance for agents;
- `.github/CONTRIBUTING.md`;
- `bots/dangerfile.js`, the checks of the bot that comments on pull requests;
- `website/README.md`, for a change to the documentation.

As ADR-0030 decides (part Pull requests), these rules win over this skill and over the rules of this repository. A step
of theirs that posts or pushes still waits for the approval of the author.

The project asks for no CLA and no sign-off. It has no inspection profile for IntelliJ IDEA, so the inspection step of
`upstream-contribution` does not apply.

## Follow the policy on AI

The policy on AI-assisted contributions is in `AGENTS.md`, section "AI Contribution Policy", and in
`.github/CONTRIBUTING.md`, section "A note on AI-generated contributions". Three things follow for our work:

- **Replies.** An agent may improve the wording of a reply, but "human judgment must guide the conversation"
  (`AGENTS.md`, section "Human Explanation Requests"). So the author gives the substance of every reply, and the agent
  supplies the facts and helps with the wording.
- **Reviews.** Under "Review Policy" (`AGENTS.md`, section "Requirements for AI-Assisted PRs"), the Codex second opinion
  of `independent-reviews` is the review by another model. A pass by the model that wrote the patch stays our own check
  and is never presented as a review in the pull request.
- **Commits.** Every commit names the agent in a `Co-authored-by:` trailer ("Commit Attribution" in the same section).

## Checks

Run each block from the root of a worktree of the clone, the Gradle ones with JDK 21. On JDK 25 the tests with the
oldest supported Gradle (`GradleVersionSpec`) are skipped, and the build still passes.

### One test class of the Gradle plugin, while you write

```bash
./gradlew -pdetekt-gradle-plugin test --tests '*<class>*' -PenablePTS=false
```

A class under `src/functionalTest` takes `functionalTest` in place of `test` and needs `./gradlew publishToMavenLocal`
first. Without `-PenablePTS=false`, Develocity predicts which tests the change needs and leaves the others out.

### The Gradle plugin, for the commit that goes to review

```bash
./gradlew publishToMavenLocal
./gradlew -pdetekt-gradle-plugin build -x detekt -PenablePTS=false -PwarningsAsErrors=true
./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektFunctionalTestMinSupportedGradle \
  detektTestFixtures
./gradlew :detekt-gradle-plugin:buildHealth :detekt-gradle-plugin:dokkaGenerate
./gradlew :detekt-cli:runWithArgsFile
```

Besides these commands, CI repeats the tests on other JDKs and on Windows and macOS, and runs the detekt tasks of every
module with the changed plugin. The commands in `AGENTS.md` run none of the plugin's tests: the root `build` leaves the
plugin out, and `detektFunctionalTest` analyses the functional tests without running them.

The first line publishes the detekt of the checkout, which the functional tests take from the local Maven repository.
With an empty Gradle cache it took eight minutes, and the second line five. The last line runs the detekt of the
checkout over the whole repository with the rules of `config/detekt/detekt.yml`, which the detekt tasks of the plugin do
not use.

Without an Android SDK the Android tests are skipped, and the build still passes. Say in the pull request that they did
not run.

### The documentation

```bash
cd website
npx --yes yarn@1 install --frozen-lockfile
npx --yes yarn@1 generate-and-build
npx --yes yarn@1 serve --no-open
```

The build fails on a broken link. The last command serves the site on port 3000 until you stop it. It replaces the
`yarn start` of `website/README.md`, which fails at the commit of the last refresh.

Which file to change depends on where the page comes from:

- `website/docs/` holds the pages of the next release, which the site serves under `/docs/next/`.
- `website/versioned_docs/version-<release>/` holds the copy of that release, and the site serves that of the last one
  under `/docs/`. A text that is true for released versions goes into their copies too: "Can you add it in all the
  versioned pages between alpha.0 and alpha.8 then?"
  ([detekt/detekt#10005](https://github.com/detekt/detekt/pull/10005#issuecomment-7813215757)).
- `website/src/components/MigrationGuide.mdx` holds the migration guide, one text without a copy for each release.
- The `.mdx` files in `website/docs/rules/` and `website/docs/gettingstarted/_cli-options.mdx` are generated and not in
  git. They come from the sources of the rules and from `CliArgs.kt` of `detekt-cli`.

## What the maintainers keep asking for

3flex, cortinico, BraisGabin and schalkms review the pull requests.

- **Write few comments in the code, and none that repeats it.** "Can we reduce the commentary in the comment?"
  ([detekt/detekt#9659](https://github.com/detekt/detekt/pull/9659#pullrequestreview-5013175740)). "Too much comments."
  ([detekt/detekt#9403](https://github.com/detekt/detekt/pull/9403#pullrequestreview-5049270858)). "clean up unnecessary
  comments, presumably made by AI"
  ([detekt/detekt#9869](https://github.com/detekt/detekt/pull/9869#pullrequestreview-5983452117)).
- **Change no more than is needed, and take the simplest fix.** "I think this can be fixed with something much simpler."
  ([detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915)). "we don't need to
  make this change" ([detekt/detekt#9454](https://github.com/detekt/detekt/pull/9454#pullrequestreview-4608256611)).
- **Let the Gradle plugin behave as the Kotlin compiler and its Gradle plugin do.** "Can you check the behaviour of the
  Kotlin compiler? I'd prefer to align to that."
  ([detekt/detekt#9626](https://github.com/detekt/detekt/pull/9626#pullrequestreview-4967415949)). "We shouldn't need
  any parameters to configure the detekt compilation task that doesn't exist on the Kotlin compilation task."
  ([detekt/detekt#9403](https://github.com/detekt/detekt/pull/9403#issuecomment-4704843091)).
- **Add few tests, each of which fails without the fix.** "can you confirm that without the fix all of the new tests
  fail?" ([detekt/detekt#9364](https://github.com/detekt/detekt/pull/9364#pullrequestreview-4423976668)). "The
  implementation code is trivial and Gradle plugin functional tests are slow."
  ([detekt/detekt#9946](https://github.com/detekt/detekt/pull/9946#issuecomment-7374891888)).
- **Keep a pull request to one concern.** "Can this be split please?"
  ([detekt/detekt#9672](https://github.com/detekt/detekt/pull/9672#pullrequestreview-5056678962)). "This is unrelated to
  this PR, please cleanup" ([detekt/detekt#9936](https://github.com/detekt/detekt/pull/9936#discussion_r4757952663)).
- **Note a breaking change in the migration guide.** "Can you also update the migration guide with a note about this
  please" ([detekt/detekt#9672](https://github.com/detekt/detekt/pull/9672#pullrequestreview-5055034413)). "let's
  document it in the migration guide"
  ([detekt/detekt#9219](https://github.com/detekt/detekt/pull/9219#discussion_r3741725022)).
- **Explain a thing on one page of the documentation and link to it.** "we should not re-explain this over and over"
  ([detekt/detekt#9565](https://github.com/detekt/detekt/pull/9565#discussion_r3708181929)). On one explanation that
  stood in the options of three rules: "the code is still duplicated"
  ([detekt/detekt#8783](https://github.com/detekt/detekt/issues/8783#issuecomment-7262641416)).

## Never touch

- `website/src/pages/changelog-2.0.0.mdx`, unless a maintainer asks for a note there. A maintainer fills it from the
  report of a script when a release is prepared (`.github/CONTRIBUTING.md`, section "Releasing new detekt versions").
- `default-detekt-config.yml` and `deprecation.properties` in `detekt-core/src/main/resources/` by hand.
  `./gradlew generateDefaultDetektConfig generateDeprecationList` writes them from the rules.
- `src/main/resources/config/config.yml` in `detekt-rules-ktlint-wrapper`, `detekt-rules-libraries` and
  `detekt-rules-ruleauthors` by hand. The build of each module writes it from its rules.
