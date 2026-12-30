---
name: contribute-to-detekt
description: What work in detekt/detekt needs on top of upstream-contribution, with the rules of the target to read first, its policy on AI-assisted contributions, the checks with their commands, what the maintainers keep asking for and the files that stay untouched. Use it when planning, writing, reviewing or verifying a change for detekt/detekt, and when answering a review there.
---

# Contribute to detekt

This skill says how work in detekt/detekt is done. It adds what is particular to that repository to the
`upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says when to load it.

Last refresh: 2026-12-27, against `1a5118c95a4f49c9fac6976d0e236d4f4e6ae145` of `main`.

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
export ANDROID_HOME=<Android SDK>
rm -rf detekt-gradle-plugin/build/tmp/functionalTest/work/.gradle-test-kit/caches/build-cache-1
./gradlew publishToMavenLocal
./gradlew -pdetekt-gradle-plugin cleanTest cleanFunctionalTest cleanFunctionalTestMinSupportedGradle \
  build -x detekt --no-build-cache -PenablePTS=false -PwarningsAsErrors=true
./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektFunctionalTestMinSupportedGradle \
  detektTestFixtures
./gradlew :detekt-gradle-plugin:buildHealth :detekt-gradle-plugin:dokkaGenerate
./gradlew :detekt-cli:runWithArgsFile
```

The test jobs for other JDKs and for Windows and macOS stay with CI, and so do the detekt tasks of every module with the
changed plugin. The test tasks of the plugin declare no input for the published detekt, so after a
change of core Gradle takes their old results, as up to date or from the build cache. That is why the second Gradle
command deletes these results and leaves the cache out, and why a green CI does not show that the tests ran: in
[this job of detekt/detekt#9993](https://github.com/detekt/detekt/actions/runs/52199121428/job/161416545684) `test`,
`functionalTest` and `functionalTestMinSupportedGradle` are `FROM-CACHE`. The commands in `AGENTS.md` run none of the
plugin's tests: the root `build` leaves the plugin out, and `detektFunctionalTest` analyses the functional tests without
running them.

The first Gradle command publishes the detekt of the checkout, which the functional tests take from the local Maven
repository. With an empty Gradle cache it took eight minutes, and the second one five. The last one runs the detekt of
the checkout over the whole repository with the rules of `config/detekt/detekt.yml`, which the detekt tasks of the
plugin do not use.

The published detekt stays in `~/.m2/repository/dev/detekt` until the clean-up after the pull request. It has the
version of the last release (`2.0.0-alpha.8` on 2026-12-28), so any other build that reads that repository takes the
patch for the release.

Without an Android SDK the Android tests are skipped, and the build still passes. The SDK needs the platform 34 and the
Build-Tools 36.0.0 before the run, because otherwise the parallel tests download the Build-Tools at the same time and
break the archive. `rm` deletes the build cache of the builds that the functional tests start. With an old one,
`DetektAndroidSpec` fails, because the detekt task inside comes from the cache and does not print its arguments. With
the SDK, three tests of `DetektMultiplatformSpec` stay skipped, because detekt disables them itself, which needs no
waiver. When the author waives the Android tests, say in the pull request that they did not run.

### Core and the CLI, for the commit that goes to review

```bash
./gradlew build -PenablePTS=false -PwarningsAsErrors=true
./gradlew detektMain detektTest detektFunctionalTest detektTestFixtures
./gradlew buildHealth
```

These lines leave the plugin out, but its functional tests run the detekt of the checkout. So run the block above up
to its second Gradle command, and its last command, as well. While you write, this runs one test class:
`./gradlew :<module>:test --tests '*<class>*' -PenablePTS=false`, with `detekt-core` or `detekt-cli` as the module.

### What a rule consists of, for a change of a rule, its tests or its documentation, or of `detekt-generator`

```bash
./gradlew verifyGeneratorOutput
./gradlew :<module>:test --tests '*<Rule>*' -Pcompile-test-snippets=true -PenablePTS=false
(cd detekt-sample-extensions && ./gradlew build)
```

The first line fails when a generated configuration file is not committed. The second is for a change of a rule: it
compiles the code snippets in the tests of the rule, which the other test runs do not. CI does that for all rules. The
last one builds the sample rules that users copy.

### The two generators of the website, for a change of a rule, `CliArgs.kt`, `detekt-generator` or `website/scripts/`

```bash
PAGES=$(mktemp -d)
(cd website && npx --yes yarn@1 install --frozen-lockfile)
git clean -fqX website/docs && (cd website && node scripts/generate-docs.mjs)
cp -R website/docs "$PAGES"
git clean -fqX website/docs && ./gradlew :detekt-generator:copyDocumentation :detekt-generator:generateCliOptions
diff -ru "$PAGES/docs" website/docs
```

Two generators write the same pages, and `verify-website-generators.yaml` fails when they differ. `git clean` deletes
only the generated pages, which git ignores. The generators agree when `diff` prints nothing.

### Coverage, for a change of code or tests

```bash
./gradlew jacocoMergedTestReport jacocoMergedFunctionalTestReport -PenablePTS=false
python3 -I <directory of the script>/uncovered.py "$(git merge-base HEAD <upstream remote>/main)" \
  code-coverage-report/build/reports/jacoco/*/*.xml
```

`uncovered.py` is the script of `upstream-contribution`, section "Checks before every push and every text". The reports
take the results of the test runs above and run the tests that are missing. CI sends the same two reports to Codecov,
which asks for 80 % of the added lines (`.codecov.yml`).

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
  under `/docs/`. A text that is true for the last release goes into its copy too, as
  [`bots/dangerfile.js`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/bots/dangerfile.js#L87-L92)
  asks when a pull request changes `website/docs/` alone. Older copies change only when a maintainer asks: "Can you add
  it in all the versioned pages between alpha.0 and alpha.8 then?"
  ([detekt/detekt#10005](https://github.com/detekt/detekt/pull/10005#issuecomment-7813215757)).
- `website/src/components/MigrationGuide.mdx` holds the migration guide, one text without a copy for each release.
- The `.mdx` files in `website/docs/rules/` and `website/docs/gettingstarted/_cli-options.mdx` are generated and not in
  git. They come from the sources of the rules and from `CliArgs.kt` of `detekt-cli`.

## How people write there

Read on 2026-12-27 in the files, in recently merged pull requests and in the conversations on them.

### The description of a pull request

- **It opens with the problem or the change.** `Fixes #…` or `Closes #…`, when there is an issue, stands on a line of its
  own, mostly the first. The text says what was wrong, "Baseline support is built into detekt, but detekt treated it as an
  optional extension." ([detekt/detekt#9691](https://github.com/detekt/detekt/pull/9691)), or what the change
  brings ([detekt/detekt#9871](https://github.com/detekt/detekt/pull/9871)).
- **It tells in prose what went wrong, why, and what the change does about it.** "The fix was to ask for the path of the
  import instead." ([detekt/detekt#9673](https://github.com/detekt/detekt/pull/9673)). That holds for a complex change
  too ([detekt/detekt#9911](https://github.com/detekt/detekt/pull/9911)). When words do not show the case, a Kotlin
  snippet does ([detekt/detekt#9829](https://github.com/detekt/detekt/pull/9829)). The maintainers hardly ever use
  headings. Some contributors use Problem and Fix ([detekt/detekt#9894](https://github.com/detekt/detekt/pull/9894)).
- **It sounds like a colleague.** The first person is fine, and an author who does not know something says so: "I don't
  know why these classes were used in the wrapper" ([detekt/detekt#10020](https://github.com/detekt/detekt/pull/10020)).
- **A limit or a change of behaviour belongs to the story.** "Not a comprehensive fix for #9965, but the simplest
  workaround possible to unblock #9888." ([detekt/detekt#9966](https://github.com/detekt/detekt/pull/9966)).
- **A test is mentioned for what it shows, and evidence is linked or folded.** "This PR adds a failing test for that
  case (first commit) and then fixes it (second commit)."
  ([detekt/detekt#9784](https://github.com/detekt/detekt/pull/9784)). A long stack trace can be folded in `<details>`
  ([detekt/detekt#9847](https://github.com/detekt/detekt/pull/9847)).
- **Left out:** the commands, counts and tables of test runs, checklists, lists of what did not change, and the history
  of the work. Many contributors end with commands and counts, the maintainers hardly ever. Follow the maintainers.

### A comment or an answer to a review

- **The first words say whether the author agrees, and what changed follows at once.** "Makes sense, removed primary
  constructor property reporting in 3d6aab6."
  ([detekt/detekt#9952](https://github.com/detekt/detekt/pull/9952#discussion_r5007734346)). A maintainer simply says
  "Done (extension function)" ([detekt/detekt#9751](https://github.com/detekt/detekt/pull/9751#discussion_r4548185419)).
- **It answers in prose, hardly ever with a list and never under a heading.** Only an answer outside a review thread
  quotes, and then only what it answers
  ([detekt/detekt#9881](https://github.com/detekt/detekt/pull/9881#issuecomment-6794562871)).
- **Disagreement comes at once, with its reason and a way out.** The answer that opens with "Those cases are already
  handled, just outside `isConstantExpression()`." ends with "Easy to fold into the single walk if you'd rather have it
  that way." ([detekt/detekt#10018](https://github.com/detekt/detekt/pull/10018#discussion_r4979212387)).
- **What stays open is said in passing.** "Maybe something better we can do but they're only annotations used in tests
  so shouldn't be a problem." ([detekt/detekt#9888](https://github.com/detekt/detekt/pull/9888#discussion_r4871746361)).
- **Left out:** a summary of the thread or of an earlier comment, and numbers of tests.

### What a patch writes into the files

- **A comment gives only the reason, and a link when there is one**, such as "Why not InputFile?" with the issue of
  Gradle behind it
  ([`Detekt.kt`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt#L81)).
- **KDoc is for `detekt-api` and the rules** (`AGENTS.md`, section "Code Conventions"). Elsewhere internal and private
  members mostly have none, and one that has it gives the reason and does not retell the name: "`Configuration.visible`
  has no effect from Gradle 9.0 on"
  ([`GradleCompat.kt`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/GradleCompat.kt#L6-L18)).
- **The name of a test is a sentence on the behaviour**, "detekt create baseline task can be configured without errors"
  ([`DetektTaskGroovyDslSpec.kt`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/detekt-gradle-plugin/src/functionalTest/kotlin/dev/detekt/gradle/DetektTaskGroovyDslSpec.kt#L84)).
- **A pull request becomes one commit under its own title**, which says the change in the imperative: "Target JVM 1.8 in
  Gradle plugin to maintain compatibility with older Gradle versions"
  ([detekt/detekt#9987](https://github.com/detekt/detekt/pull/9987)). The messages of its commits stay below the title.
  A maintainer writes nothing there or only the reason, "The whole project targets Java 17 now"
  ([`d49148d`](https://github.com/detekt/detekt/commit/d49148d4766109ad13b17d7adc6aed06ffa9a30a)).

### A text of the documentation

The section "The documentation" above says which file holds a page and which copies it has. The sidebar follows the
folders and the `sidebar_position` of each page, so a new page needs no change of `website/sidebars.js`.

- **The place follows from what the reader wants.** `gettingstarted/` is about running detekt, `introduction/` about its
  concepts and its configuration, and the migration guide about what changes for a user of 1.x. A new behaviour gets a
  section beside its neighbours
  ([`configurations.mdx`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/website/docs/introduction/configurations.mdx#L152-L187)).
  A subject of its own, such as the syntax that several rules share, gets a page
  ([`function-signatures.mdx`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/website/docs/introduction/function-signatures.mdx#L8-L10)).
  A trap ends the section on its subject
  ([`gradle.mdx`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/website/docs/gettingstarted/gradle.mdx#L535-L539)).
- **The migration guide changes where its subject stands.** A new minimum version changes the table, and the paragraph
  that it makes wrong goes ([detekt/detekt#9672](https://github.com/detekt/detekt/pull/9672)). A `diff` block shows
  before and after, and a plain block shows what is new.
- **A section on a feature opens with what the reader can do.** "A rule can run several times with different settings."
  Then comes the example after an introduction, "For example, this forbids `println` everywhere and reports
  `Thread.sleep` in tests as a warning only:", and after it what follows from it
  ([`configurations.mdx`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/website/docs/introduction/configurations.mdx#L152-L187)).
- **A version is named only where the behaviour differs**, "Since 2.0.0, detekt analyzes code with the Kotlin Analysis
  API."
  ([`memory.mdx`](https://github.com/detekt/detekt/blob/b79d997bedced40c475d69912b963da49db0c0e3/website/docs/gettingstarted/memory.mdx#L13-L16)).
  Notes such as `:::caution` are rare.

## What the maintainers keep asking for

3flex, cortinico, BraisGabin and schalkms review the pull requests. Their reviews were read up to 2026-12-27.

### The code

- **Change no more than is needed, and take the simplest fix.** "I think this can be fixed with something much simpler."
  ([detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915)). "we don't need to
  make this change" ([detekt/detekt#9454](https://github.com/detekt/detekt/pull/9454#pullrequestreview-4608256611)).
- **Write few comments in the code, and none that repeats it.** "Can we reduce the commentary in the comment?"
  ([detekt/detekt#9659](https://github.com/detekt/detekt/pull/9659#pullrequestreview-5013175740)). "Too much comments."
  ([detekt/detekt#9403](https://github.com/detekt/detekt/pull/9403#pullrequestreview-5049270858)). "clean up unnecessary
  comments, presumably made by AI"
  ([detekt/detekt#9869](https://github.com/detekt/detekt/pull/9869#pullrequestreview-5983452117)).
- **Name a thing for what it is, and the same everywhere.** "I was confused what it meant"
  ([detekt/detekt#8421](https://github.com/detekt/detekt/pull/8421#discussion_r2262602819)). "would prefer the test
  names are all using "Analysis API" consistently"
  ([detekt/detekt#8421](https://github.com/detekt/detekt/pull/8421#discussion_r2262621124)).
- **Let the Gradle plugin behave as the Kotlin compiler and its Gradle plugin do.** "Can you check the behaviour of the
  Kotlin compiler? I'd prefer to align to that."
  ([detekt/detekt#9626](https://github.com/detekt/detekt/pull/9626#pullrequestreview-4967415949)). "We shouldn't need
  any parameters to configure the detekt compilation task that doesn't exist on the Kotlin compilation task."
  ([detekt/detekt#9403](https://github.com/detekt/detekt/pull/9403#issuecomment-4704843091)).

### The tests

- **Add few tests, each of which fails without the fix.** "can you confirm that without the fix all of the new tests
  fail?" ([detekt/detekt#9364](https://github.com/detekt/detekt/pull/9364#pullrequestreview-4423976668)). "The
  implementation code is trivial and Gradle plugin functional tests are slow."
  ([detekt/detekt#9946](https://github.com/detekt/detekt/pull/9946#issuecomment-7374891888)). "We don't need tests for
  such a trivial function"
  ([detekt/detekt#9300](https://github.com/detekt/detekt/pull/9300#pullrequestreview-4217781682)). But a promise about
  what detekt does when it runs gets a functional test: "There's no functional test checking that this results in
  expected behaviour" ([detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993#discussion_r5066021657)).
- **Put a test into the module of the code that it checks, and into the spec that is there for it.** "the
  detekt-gradle-plugin shouldn't be testing something that belongs in UnreachableCodeSpec", as a contributor put it
  ([detekt/detekt#9911](https://github.com/detekt/detekt/pull/9911#discussion_r4723584684)). "Can you instead move those
  tests to be inside" `SuppressionsSpec.kt`, a maintainer asked
  ([detekt/detekt#10013](https://github.com/detekt/detekt/pull/10013#discussion_r5050065856)). So the test of a change
  in `Lifecycle.kt` of `detekt-core` stands in `detekt-core` too, also when the command line shows the result
  ([detekt/detekt#8560](https://github.com/detekt/detekt/pull/8560)).
- **Check in a test that the run it makes succeeds.** "Please add assertions for each task execution that checks that
  the build is successful"
  ([detekt/detekt#7535](https://github.com/detekt/detekt/pull/7535#pullrequestreview-2235064265)). In core that is
  `error` of the result, because `AnalysisFacade.run()` returns a failure instead of throwing it.

### The pull request and the documentation

- **Keep a pull request to one concern.** "Can this be split please?"
  ([detekt/detekt#9672](https://github.com/detekt/detekt/pull/9672#pullrequestreview-5056678962)). "This is unrelated to
  this PR, please cleanup" ([detekt/detekt#9936](https://github.com/detekt/detekt/pull/9936#discussion_r4757952663)).
  That can hold for the documentation too: "make any documentation changes in a new PR"
  ([detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993#discussion_r5066013387)).
- **Test a claim before you write it.** "This "may not" should have been tested before submitting a PR to confirm, so it
  could be turned into a "does not" instead."
  ([detekt/detekt#8858](https://github.com/detekt/detekt/pull/8858#pullrequestreview-3470506127)).
- **Note a breaking change in the migration guide.** "Can you also update the migration guide with a note about this
  please" ([detekt/detekt#9672](https://github.com/detekt/detekt/pull/9672#pullrequestreview-5055034413)). "let's
  document it in the migration guide"
  ([detekt/detekt#9219](https://github.com/detekt/detekt/pull/9219#discussion_r3741725022)).
- **Explain a thing on one page of the documentation and link to it.** "we should not re-explain this over and over"
  ([detekt/detekt#9565](https://github.com/detekt/detekt/pull/9565#discussion_r3708181929)). On one explanation that
  stood in the options of three rules: "the code is still duplicated"
  ([detekt/detekt#8783](https://github.com/detekt/detekt/issues/8783#issuecomment-7262641416)).

## Update a pull request after a review

Answer a review with a new commit, also when the approach changes, and change the title and the description with it.
That is what authors do there. Of the 50 pull requests of people, those of bots left out, that were merged from
2026-12-07 to 2026-12-27 after the review of a maintainer, 10 got new commits and no force-push after the first such
review, as in [detekt/detekt#9983](https://github.com/detekt/detekt/pull/9983). In 13 others the branch was force-pushed
after that review, but in only one of them by the author. The extra commits do not stay, because they become one at the
merge.

## Never touch

- `website/src/pages/changelog-2.0.0.mdx`, unless a maintainer asks for a note there. A maintainer fills it from the
  report of a script when a release is prepared (`.github/CONTRIBUTING.md`, section "Releasing new detekt versions").
- `default-detekt-config.yml` and `deprecation.properties` in `detekt-core/src/main/resources/` by hand.
  `./gradlew generateDefaultDetektConfig generateDeprecationList` writes them from the rules.
- `src/main/resources/config/config.yml` in `detekt-rules-ktlint-wrapper`, `detekt-rules-libraries` and
  `detekt-rules-ruleauthors` by hand. The build of each module writes it from its rules.
