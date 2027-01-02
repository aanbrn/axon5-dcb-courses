---
status: "accepted"
date: "2027-01-02"
decision-makers:
  ["repository author (decisions of 2026-12-01, 2026-12-02, 2026-12-17 and 2026-12-24, restated by 261216-anq)"]
---

# ADR-0033: Execution of the build-logic TestKit suite, locally and on CI

## Context and Problem Statement

A contributor who changes a convention plugin runs `./gradlew check`, waits for minutes and wants to know what takes so
long. Another one opens a pull request, sees the `Functional tests (build-logic)` job of the CI workflow either finish
within seconds or run for minutes, and wants to know why. Both have met the TestKit suite of `build-logic`, the build
that holds the convention plugins of this repository. TestKit is Gradle's library for testing plugins: the tests start
throwaway Gradle builds, the _fixtures_, that apply the plugins and prove what they do.

[ADR-0010](0010-test-levels-as-jvm-test-suites.md) decides that the local `check` runs the suite (its decision D-19) and
that the suite has its own CI job (D-20). This ADR decides how the suite runs in both places. Those decisions change
with the running time and the reliability of this one suite and not for test-level reasons, so they sit here and not in
ADR-0010 (ADR-0029, Rule 1). Some of them hold for every run, the others on CI only:

- **Every run.** How a fixture loads `build-logic`, how the test classes are spread over four test JVMs, the read-only
  dependency cache, the time limit of a test and the memory of the Gradle processes that run the fixtures. `check` and
  CI spread the classes in four groups of about the same length, the _lanes_. The read-only cache gives a fixture what
  the build that runs the tests has already downloaded.
- **CI only.** Which runs execute the suite, the dependency cache that the job restores, the time limit of the step, the
  watchdog and the artifacts. The _watchdog_ writes down what every JVM is doing when a run takes too long.

The problems, in the order of the parts of the decision that answer them:

1. The suite took about 14 minutes while it ran serially, the longest job of the workflow, and most pull requests, such
   as documentation, upstream records and domain code, cannot change its result. The decision is which runs execute
   the suite.
2. The fixtures could not run in parallel. Every fixture included the real `build-logic` directory as a build, nested
   builds compile that directory into its own build directory, so two fixtures at once would rewrite the classes the
   other one loads. In a fresh TestKit home, as on every CI runner, each fixture also resolved the plugin classpath of
   `build-logic` again. The decision is how a fixture loads `build-logic`.
3. Even in parallel, Gradle deals the test classes of one Test task to its forks up front, so one fork ended last, at
   1.3 to 1.8 times the balanced time. The decision is how the classes are split into lanes.
4. Every fixture build downloaded its dependencies again on the runner. The decision is which dependency caches the
   fixture builds read.
5. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where: Gradle
   writes the XML results only when a Test task ends, and the cleanup after the job killed the test workers and the
   fixture daemons without a trace. The decision is which diagnostics a hanging run leaves behind.

## Decision Drivers

- The required `ci-success` context counts a job that is skipped as a whole as a failure
  ([ADR-0001](0001-workflow-permissions-and-required-checks.md)), so the job must always run and always end.
- Fail safe: only a proven skip skips, and anything the decision cannot read runs the suite.
- No third-party action joins the supply chain, and the decision is testable locally.
- A changed file name is text that the pull request author controls, so it never reaches the workflow command channel.
- No test may pass because the plugin is loaded differently from how the build loads it.
- Wall-clock time on the 4-vCPU hosted runner, without a fixture result depending on another fixture.
- Diagnostics never hold system properties, the environment or a heap dump.

## Considered Options

Which runs execute the suite:

- A third-party paths-filter action.
- A job-level `if:`.
- A repository script over plain git, with every later step conditional (chosen).

Which changes of the mise files count as an input:

- Every change of `mise.toml`, `mise.lock` and `.mise`.
- A comparison of the two files with taplo.
- A comparison with the standard library's TOML parser under `python3 -I` (chosen).

How a fixture loads `build-logic`:

- Every fixture includes the real `build-logic` directory as a build, so the suite runs serially.
- The plugin classpath from a frozen copy of the jar, with an included mode for the tests whose subject is the included
  build (chosen).

How the daemon-JVM mismatch test creates its mismatch:

- A private copy of `build-logic` for the one test that needs a fixture daemon on another JDK.
- The mismatch created through `.java-version`, in the default mode (chosen).

How the classes are split:

- A fixed number of forks of one Test task, or a share of the processors.
- Four round-robin forks of one Test task.
- One lane for `CiMavenMirrorFunctionalTest` plus three round-robin forks, or plus four.
- Four explicit lanes from a longest-first assignment (chosen).

Which dependency caches the fixture builds read:

- The outer Gradle home's caches, read-only (chosen).
- A dependency cache of the fixtures' own on CI, kept although its effect on the runner is small (chosen).
- The same cache, dropped.

## Decision Outcome

Chosen option, one per part: a repository script over plain git for the skip, a frozen plugin jar with an included mode
for the loading, four explicit lanes, two dependency caches, and four layers of hang diagnostics. Together they are the
one answer to "how does this suite run": the skip saves the run, the loading and the lanes shorten it, the caches
lessen its downloads, and the diagnostics make it observable when it hangs. The decision has five parts:

1. Which runs execute the suite.
2. How a fixture loads `build-logic`.
3. The lanes.
4. The dependency caches.
5. The hang diagnostics.

### Which runs execute the suite

A pull request runs the suite only when its merge commit changes an input of it. The decision has six points:

- **Where it runs.** The first step of `functional-test` after the checkout runs `scripts/ci/functional-test-inputs.sh`.
  The checkout uses `fetch-depth: 2`, which brings both parents of the merge commit.
- **What it compares.** The script compares the merge commit that `actions/checkout` checks out with its first parent,
  which is the base the pull request merges into.
- **What a skip is.** Every later step of the job carries `if: steps.suite-inputs.outputs.skip != 'true'`, so the job
  still runs and ends with `success`. The job itself never carries an `if:`.
- **What the inputs are.** Three groups, below, with the mise files counted only through what the job installs.
- **What fails safe.** Everything else runs the suite.
- **What it costs.** A skipped pull request relies on the last push run of main for the same inputs.

The script prints why it decided and every changed file, and raises a notice annotation on a skip. Under GitHub Actions
it puts the file listing between `::stop-commands::` and a random token that resumes commands, because a changed file
name could look like a workflow command.

The inputs come from what the suite reads, in three groups. The script lists what is in each group, and its header
gives the reason:

- **The suite and the build that compiles and runs it.** The sources of `build-logic` and the files that configure its
  build and the wrapper.
- **The repository files the fixtures copy or read.** They are the files that the `functionalTest` tasks declare as
  inputs, plus `scripts/ci`.
- **The environment of the job.** The workflow, the local actions and the mise files. The job installs only some of the
  tools that `mise.toml` and `mise.lock` name, so a change of either file counts only when it changes more than the
  entries of the other tools. The script finds that out with the standard library's `tomllib` under `python3 -I`.

The root build script, the module build scripts that no fixture copies, the documentation and the other workflows are
deliberately not inputs, because the fixtures never read them, and every other Gradle job configures those build
scripts. The rule for a fixture that reads a new repository file is to declare the file as a `functionalTest` input,
which Gradle needs anyway for the task to stay cacheable. After that, `scripts/ci/test-functional-test-inputs.sh` fails
until the script lists the file.

The decision fails safe in these cases:

- Every push to main, every `workflow_dispatch` run and every other event except `pull_request` runs the suite.
- A pull-request checkout whose HEAD lacks the two parents of a merge commit runs it.
- A missing step output runs it, because only a proven skip writes `skip=true` and the later steps run on
  `skip != 'true'`.
- A missing file on either side of the mise comparison, TOML that does not parse, a missing `python3` and any other
  failure of the comparison count the file as a changed input.
- A failing git command, or a governed list that the script cannot use, fails the step, which fails the job and never
  skips the suite.

The cost is that a skipped pull request relies on the last push run of main for the same inputs. The up-to-date branch
rule of the `main` ruleset makes the tip of main the base, and every push to main runs the suite in full. Drift outside
the repository, such as the runner image or a remote repository, shows on the next push to main, and a
`workflow_dispatch` run on a branch forces a full run. The local `check` still runs the suite (D-19 of ADR-0010).

When the suite runs, the job starts its lanes through the rate-limit wrapper of
[ADR-0016](0016-ci-dependency-downloads.md).

### How a fixture loads `build-logic`

A fixture loads `build-logic` in one of two modes, and no test may pass because the plugin is loaded differently:

- **Why the fixtures were serial.** Every fixture included the real directory through `includeBuild`, and those nested
  builds compile it into its own build directory.
- **The default mode.** The fixture injects a frozen copy of the jar.
- **The included mode.** A test still includes the real directory when its subject is the included build.
- **The cross-fork lock.** Every included-mode run holds an exclusive file lock.
- **The one mismatch test.** The JDK mismatch test runs in the default mode.
- **The guard and the canary.** A fixture that loaded nothing cannot pass a test.

The default mode loads `build-logic` through `GradleRunner.withPluginClasspath` from a frozen copy of its jar. The
`syncPluginUnderTest` task writes the copy into `build-logic/build/plugin-under-test` before any functional-test task
starts, and the runtime dependencies of `build-logic` follow it on the classpath. The test tasks get that classpath as a
`@Classpath` input of a `CommandLineArgumentProvider`, so Gradle infers that the sync runs first. No fixture build
writes the copy, so fixtures in this mode run in parallel test forks. The Phase 1 finding that an injected plugin
classpath cannot resolve the typed `libs` accessor no longer holds on Gradle 9.9.3: the runtime classpath of
`build-logic` carries the accessor classes, and with them the accessor resolves.

A test keeps the included mode when its subject is the included build itself, for example the repositories that the
included `build-logic` build resolves from. It says so with the parameter `includeBuildLogic` of `GradleFixture`. Every
included-mode run holds an exclusive `FileChannel` lock on a file under `build-logic/build/tmp/functionalTest`, across
forks. The lock must stay: two included builds in different forks would write the same build directory at the same time,
and a test of the configuration cache holds it across both of its runs.

The test `different majors fail and name the regeneration command` of `DaemonJvmCheckFunctionalTest` needs a mismatch
between the build JDK and the JDK that `.java-version` names. It creates the mismatch through `.java-version`, with the
daemon JVM properties at the build JDK, and runs in the default mode (author decision of 2026-12-02, chosen over a
private copy of `build-logic`). So no fixture daemon runs on JDK 21, and the real `build-logic` is compiled only on the
build JDK.

`GradleFixture.runAndFail` fails a test whose build output carries a plugin-load failure: `was not found in any of the
following sources`, a missing `LibrariesForLibs` extension, `UnsupportedClassVersionError`, `NoClassDefFoundError`, or a
missing included `build-logic`. Such a failure cannot satisfy a test that expects some other failure. A canary test,
`a default fixture applies the conventions from the frozen plugin-under-test jar` of `ConventionsFunctionalTest`, proves
that a default fixture includes no build and applies `courses.formatting` from a jar with the content of the frozen jar
(Gradle loads it from a copy in its transforms cache).

### The lanes

The suite runs in four balanced lanes. The decision has six points:

- **Why lanes.** Gradle deals the test classes of one Test task to its forks round-robin and up front, so one fork ends
  last.
- **Why not more forks.** Every test JVM takes a worker lease, so forks beyond the lease count gain nothing.
- **The tasks.** The lifecycle task `functionalTestLanes` runs four single-fork Test tasks, `functionalTestLane1` to
  `functionalTestLane4`.
- **The lists.** Lanes 1 to 3 run explicit class lists, lane 4 runs every class the lists do not name.
- **The whole suite.** `functionalTest` stays the whole suite in four round-robin forks, for focused runs.
- **The artifact.** The XML results of every run that executes the suite are kept.

A model of the dealing over the class files of the suite reproduced the fork groups of all six CI runs 271 to 281, and in
every one of them the fork that got `CiMavenMirrorFunctionalTest`, with its compiles of the real build logic, ended at
1.3 to 1.8 times the balanced bound. More forks of the one task do not help on the runner, because every test JVM takes
a worker lease, so at most `--max-workers` of them run at once across all Test tasks, four on the 4-vCPU runner (in
Gradle 9.9.3 `ForkingTestDefinitionProcessor` takes a lease per fork, and `TestMainAction` releases the task's own
lease while it waits). The forks of `functionalTest` are a fixed four and not a share of the processors, because a fork
mostly waits on its fixture daemon.

With the per-class times of those runs normalised by a per-run speed factor, the model gave these predictions for the
critical fork. They are model predictions, not results:

| Split of the classes                                         | Critical fork |
| ------------------------------------------------------------ | ------------- |
| Four round-robin forks, as they ran                          | 374 seconds   |
| One lane for `CiMavenMirrorFunctionalTest` plus three forks  | 416 seconds   |
| One lane plus four forks, which needs five leases            | 261 seconds   |
| Four explicit lanes from a longest-first assignment (chosen) | 218 to 219 s  |

`check` and the `functional-test` job run the suite through `functionalTestLanes`, the lifecycle task that depends on
the four single-fork Test tasks. Lanes 1 to 3 run the explicit class lists in `build-logic/build.gradle.kts`, assigned
longest first from the normalised CI class times. Lane 4 runs every class the lists do not name, so a new or renamed
class still runs, and a check at configuration time rejects a class listed for two lanes. `functionalTest` stays the
whole suite in four round-robin forks (`maxParallelForks = 4`), for a focused `--tests` run, and is not wired into
`check`. The shared inputs, system properties and argument providers are declared once for the five tasks,
`functionalTest` and the four lanes. The `build` job excludes the lanes (D-20 of ADR-0010).

Every run that executes the suite uploads its XML results as the artifact `functional-test-results`, kept 30 days, with
one directory per lane, so the CI test windows can be compared over runs. The HTML reports keep their upload on a
failure or a cancellation, as the artifact `functional-test-reports` for 7 days.

### The dependency caches

The fixture builds read two dependency caches, and one of them is kept although it saves the runner little:

- **The outer Gradle home, read-only.** Every fixture build reads its `caches` directory through `GRADLE_RO_DEP_CACHE`.
- **Its accepted risk.** Gradle advises against it for a cache in use, and the author accepted that.
- **The TestKit home.** The test tasks hand one home to every fixture through the system property `testKitDir`.
- **The CI cache.** The job restores and saves the dependencies of that home.
- **What stays out of it.** Lock files and `gc.properties`.
- **The key.** The hash covers the mirror init script too (amendment of 2026-12-17).
- **What an entry holds.** What the fixtures of one run resolved, and no version from before (amendment of 2026-12-30).
- **Why it is kept.** It spares the mirror most of the fixture downloads, and Maven Central those of the
  declared-repository runs of `CiMavenMirrorFunctionalTest` between dependency updates (amendment of 2026-12-17). Until
  that amendment the reason was that it spared Maven Central about 400 MB per run.

Every fixture build reads the outer Gradle user home's `caches` directory as a read-only dependency cache through
`GRADLE_RO_DEP_CACHE`, which halved the cold suite in the research for the parallel fixtures (505 seconds to 254
seconds). Gradle's documentation advises against pointing the read-only cache at the cache of a Gradle installation in
use, because that cache may be written while it is read. That risk is accepted (author decision of 2026-12-02): Gradle
never writes to a read-only cache, a torn read can only fail a fixture build and never make one pass, the CI job runs no
other Gradle work while the Test tasks run, and one line of `GradleFixture` reverts it. Until the amendment of
2026-12-17 the cache served the fixtures nothing on the runner: the outer Gradle home there holds only what the outer
build resolves, it resolved that through the CI-only Maven Central mirror (ADR-0016), while the fixtures resolved from
`mavenCentral()`, and Gradle keys its cache per repository. Since that amendment the fixtures put the same mirror first
(ADR-0016), so the cache is expected to serve them what the outer build resolved. That follows from the same
per-repository keying and has not been measured.

The fixtures get a TestKit home of their own. The test tasks hand it to the test JVM as the system property `testKitDir`
through an `@Internal` argument provider, so the location never enters the task's cache key, and `GradleFixture` uses it
as the TestKit home of every fixture build. On CI the home comes from `COURSES_TESTKIT_DIR`, which the `Functional
tests` step sets to `${{ runner.temp }}/gradle-test-kit`. Elsewhere the variable stays unset, and the lanes and
`functionalTest` share one home under `build-logic/build/tmp/functionalTest/work/.gradle-test-kit`. Several processes
can use one TestKit home at the same time.

The CI cache of that home works like this:

- **Restore.** Before the suite, the job restores the one path `${{ runner.temp }}/gradle-test-kit/caches/modules-2`
  with `actions/cache/restore`. The key is `testkit-modules-`, the runner OS and a hash of the version catalog, the
  wrapper properties (a copied cache needs a compatible Gradle version), `platform/build.gradle.kts`, the
  `*.gradle.kts` files of `build-logic`, its sources and, since the amendment of 2026-12-17, the mirror init script.
  Gradle keys the cached metadata by repository, so the script that defines the mirror repository is part of what the
  entry holds. When one of them changes, a prefix restore key gives a pull request the latest entry, and a run on main
  starts empty (amendment of 2026-12-30).
- **Save.** Only a passing run on main without an exact hit saves the cache, so pull requests only read it. The save
  step lists the same path as the restore step, because a different path list is a different cache version.
- **Lock files.** Gradle's guidance for a copied dependency cache leaves out the lock files and `gc.properties`. A
  negated entry in the cache steps' `path` cannot do that, because `actions/cache` resolves its paths without implicit
  descendants and archives a listed directory whole (actions/toolkit#713, actions/cache#494). A step with the save
  step's condition deletes every `*.lock` file and `gc.properties` below the path before the save.
- **Size.** An entry takes about 500 MB (the local run of 2026-12-30 from an empty home left 498 MB, packed as
  `actions/cache` packs it) and shares the repository's 10 GB cache budget with the setup-gradle, Qodana and mise
  entries.
- **The mirror.** The `init.d` of the TestKit home stays empty. On CI each fixture build gets the mirror from
  `GradleFixture` (ADR-0016, amendment of 2026-12-17), and `CiMavenMirrorFunctionalTest` opts out and keeps testing the
  declared repositories. The first run after that amendment fetches the fixture metadata from the mirror once, and
  reuses the cached artifacts after a checksum fetch (experiment E1 of the debug session
  `testkit-429-after-dep-update`).

The cache is kept for a reason other than speed. The CI-measured effect is small (debug session
`testkit-warm-cache-no-gain`): the restored cache saves the runner about 10 seconds of downloads per fork, net about 15
seconds on the critical fork, and the summed class time, normalised by each run's speed factor, is the same cold and
warm (927 seconds against 925 seconds), because the runner reaches Maven Central at data-centre speed. It was kept
because it spared Maven Central about 400 MB per run, and since the amendment of 2026-12-17 because it spares the
mirror most of the fixture downloads, and Maven Central those of the declared-repository runs of
`CiMavenMirrorFunctionalTest` between dependency updates.

Amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb; debug session
testkit-429-after-dep-update): a dependency update changed the key and made a job fail for good. Pull request #197 raised
Axon Framework to 5.4.3. The first run on `main` restored an older cache entry by prefix, which lacked the two new BOM
POMs, and the fixtures, which resolved from `mavenCentral()` with no mirror, fetched them from Maven Central while it
rate-limited the runner's IP address (run 49977514630). So the fixture builds of CI now resolve through the mirror, which
`GradleFixture` adds to each build when the `Functional tests` step switches it on, and the key hashes the mirror
script. ADR-0016 owns the mirror, the switch and the retry of a 429; this ADR owns what the cache holds.

Amendment of 2026-12-30 (quick task 261230-oqs): a run on main no longer restores an older entry by prefix. Until then
the first run on main after a change of the key restored the latest older entry, the fixtures added the versions that
were new, and the run saved both. Nothing removed a version that no fixture resolved any more, so the entry grew from
511 MB on 2026-12-10 to 686 MB on 2026-12-30, while a local run from an empty home left 498 MB. Only main saves, so only
main goes without the prefix. Its run then starts empty and saves what its own fixtures resolved. The keys start with
`testkit-modules-` instead of `testkit-deps-` since then, so no run restores one of the old entries.

A pull request keeps the prefix, because it never saves and the latest entry spares it the downloads. The price is that
the run on main downloads the dependencies again when the key changed, which 33 of the about 260 commits since
2026-12-10 did. In the local run from an empty home the mirror served all but 1.2 MB of these downloads. A second run
that started from what the first one left downloaded 0.4 MB, all of it from the mirror.

Gradle's own cleanup before the save was rejected. Its public setting counts whole days since the last use, which says
nothing about a home that is some minutes old, and the setting that takes a point in time is internal to Gradle.

### The hang diagnostics

A hanging run leaves four layers of diagnostics, each inside the budget of the one outside it:

- **The test timeout.** Every functional test has a default JUnit timeout of 8 minutes.
- **The step timeout.** The `Functional tests` step has `timeout-minutes: 22`, inside the job's 30 minutes.
- **The watchdog.** After 18 minutes a watchdog dumps every JVM once, and a step dumps again on a failure or a
  cancellation.
- **The artifact.** The `functional-test-diagnostics` artifact keeps the dumps and the lanes' binary results for 7 days.

The first three layers derive from one measurement. The largest single test took 152.6 seconds in the six CI runs on the
slowest runner and 161 seconds locally with a cold TestKit home. The default timeout of 8 minutes is about three times
that, so one hung test plus the slowest normal step, about 12.5 minutes, still ends inside the 22-minute step timeout.
The 22 minutes leave the job's 30 minutes (`timeout-minutes: 30`) room for the dumps and the uploads. The watchdog fires
at 18 minutes, beyond any normal run, and before the step timeout ends the Gradle client, whose cancellation stops the
test workers.

The test timeout is set in `build-logic/src/functionalTest/resources/junit-platform.properties`. The test runs in a
separate thread, so it fails at the timeout even when the TestKit call ignores the interrupt, and JUnit prints a dump of
every thread to the test's standard output before it interrupts the test. A probe with a 5-second default ended the four
tests of `CiMavenMirrorFunctionalTest` with timeout failures that name each test in 22 seconds, and the class XML held
the stack of the blocked `GradleRunner` call in the failures and in the dump.

The watchdog is `scripts/ci/dump-java-processes.sh`, started in the background of the step, and a step after the suite
runs the same script on a failure or a cancellation. The script writes, for every JVM, the thread dump with locks, the
command line, the class-metadata summary (`VM.metaspace`) and the heap summary, and writes the process table and the
TestKit daemon logs. It never asks for system properties or the environment, never copies a heap dump, and prints only
fixed progress lines. The `functional-test-diagnostics` artifact holds the dumps of both steps and the binary test
results of the lanes. Gradle writes the XML results of a lane only when the lane ends. While it runs, its results so far
sit in `binary/in-progress-results-generic.bin`, and a finished lane has `binary/results-generic.bin`, so a hung run
still shows which lanes ended and what the hung one ran.

Two probes on the real suite, with a random value in the environment of every fixture build, dumped the live test
workers with their `Test worker` thread inside `GradleRunner` and the fixture daemons of the TestKit home. The random
value appeared in no dump and no copied log: the TestKit daemon logs list environment variable names at debug level,
never their values, so the copy of those logs stays.

The fixture daemons run with `-Xmx512m -Xms256m -XX:MaxMetaspaceSize=768m -XX:+ExitOnOutOfMemoryError` (amendment of
2026-12-24). `GradleFixture` passes these arguments to every fixture build as `org.gradle.jvmargs` on the command line,
which outranks any `gradle.properties` a test writes, and a test that needs a daemon of its own adds arguments through
the fixture. Until that amendment the daemons ran with TestKit's default `-XX:MaxMetaspaceSize=384m` and `-Xmx512m`: the
largest class-metadata use seen then was 295 MB, 77 percent of the limit, and the limit was to be raised only when a run
showed `OutOfMemoryError: Metaspace` or a dump showed a fixture daemon at 85 percent or more.

Amendment of 2026-12-24 (quick task 261224-jk2; main run 51528835720): a test of the `Functional tests` job ran into its
8-minute timeout, because the fixture daemon under it had run out of class metadata, so the trigger above fired. The
daemon had read 58 percent of 384 MiB at its 26th build, 67 percent at its 126th and 74 percent at its 216th. During that
build, a `:lib:check` of `TestSuitesFunctionalTest` on commit 30cf413727, it threw `OutOfMemoryError: Metaspace` with 382
of 384 MB taken by 73,667 classes in 2,064 class loaders, and Gradle then took about ten minutes to fail the build. The
heap never passed 4 percent of 512 MiB, so only the class-metadata ceiling rises.

The new ceiling of 768 MiB comes from what that run used. The rest of its lane ran on a fresh daemon, which grew by
another 88 MiB over 135 builds. So one daemon for the whole lane would have read about 372 MiB at its last build start
and peaked at about 472 MiB or more, because one heavy build needed at least 100 MiB beyond its reading at its start. 768
MiB is the smallest ceiling, in steps of 128 MiB, that leaves room below the new trigger for as much growth again as the
run showed, about 150 MiB. That last reading is about 48 percent of it and the peak about 61 percent. Class metadata is
committed only as it is used, so the higher ceiling costs memory only when a daemon needs it.

A daemon that still runs out now exits at its first OutOfMemoryError. It runs one build at a time, so the exit fails only
the build that already ran out, and the next fixture build starts a fresh daemon. In a one-off local probe with a ceiling
of 256 MiB, the fixture build failed about 10 seconds after it started, and TestKit reported
`DaemonDisappearedException: Gradle build daemon disappeared unexpectedly`. The cost is that the exited daemon cannot be
dumped, and its log never names the error, because the console lines of the JVM don't reach it. The log is still the
evidence: if the daemon had run a build before, its last health line shows the reading at the start of the failed one.
Gradle's default daemon arguments also ask for a heap dump at an OutOfMemoryError, and on a local machine every
exhaustion left a file of about 190 to 330 MB in `build-logic/`, untracked and not ignored by git, so a broad `git add`
could commit it. The fixture daemons therefore write no heap dump (quick task 261224-lj9). Nothing read those dumps: the
diagnostics never take a heap dump (Decision Drivers), and the cause of the failure in run 51528835720 came from its
daemon logs and `VM.metaspace`. A git-ignored directory would only keep a file that nobody reads, so the dump is left
out, not moved. A test that needs one for an investigation asks for it through the fixture's own daemon arguments. The
JUnit timeout stays the guard for every other hang.

Raise the ceiling again when a run logs `OutOfMemoryError: Metaspace`, when a fixture daemon disappears during a build,
or when a daemon log reads 75 percent or more of the ceiling at a build start (576 MiB of 768 MiB), because one heavy
fixture build can need about 100 MiB more than the reading at its start. The last of the three shows in the daemon logs
of a local TestKit home, or in the diagnostics of a run that already failed or was cancelled, because CI uploads daemon
logs only then.

### Consequences

- Good, because a pull request that changes no input spends no suite minutes, and the required context still gets its
  `success`.
- Good, because the fixtures run in parallel without one fixture changing what another one loads, and a fixture that
  loaded nothing cannot pass a test.
- Good, because the lanes remove the last-fork imbalance that more forks of one task cannot remove.
- Good, because a run that hangs leaves thread dumps of every JVM, the TestKit daemon logs and the binary results, and
  never a value of the environment.
- Good, because a fixture daemon that runs out of class metadata fails its build at once instead of holding its lane
  until the test timeout.
- Bad, because such a daemon exits before the dump step can read it and leaves no heap dump, so its log, which does not
  name the error, is the evidence.
- Bad, because a skipped pull request trusts the last run of main for the same inputs, and drift outside the repository
  shows only on the next push to main.
- Bad, because the list of inputs and the lane lists are kept by hand. A fixture that reads a new repository file needs a
  new input entry, and the shell test fails until it is there. The lane lists need rebalancing when one lane ends far
  after the others.
- Bad, because the read-only cache reads a cache that a Gradle installation may be writing, a risk the author accepted.
- Bad, because the CI dependency cache saves the runner little and takes part of the 10 GB cache budget.
- Bad, because every included-mode run holds a lock across forks, so those runs are serial.

### Confirmation

- `scripts/ci/test-functional-test-inputs.sh`, run by the `lint` job, proves the decision on real merge commits and
  shallow clones, and fails when the list misses a declared `functionalTest` input or a file a fixture copies.
- The `mise` cases of the same script prove that the pull request #60 shape and a comment-only change skip the suite,
  that a change of `min_version`, `[settings]`, `[env]` or the entries of the job's tools runs it, that malformed TOML
  on either side, a failing `python3` and a deleted file run it, and that the script's job-tool list equals the
  `install_args` of the `functional-test` job.
- The canary test of `ConventionsFunctionalTest` proves that a default-mode fixture includes no build and applies
  `courses.formatting` from a jar with the content of the frozen `plugin-under-test` jar, and `GradleFixture.runAndFail`
  fails a test whose build could not load the conventions, so the parallel suite cannot pass on a fixture that loads
  nothing.
- `build-logic/build.gradle.kts` rejects, at configuration time, a test class listed for two lanes, and lane 4 runs
  every class the other lists do not name, so the lanes can neither run a class twice nor drop one.
- `scripts/ci/test-dump-java-processes.sh`, run by the `lint` job, proves on a stub `jcmd` that the dump script dumps
  every JVM but the entry of `jcmd` itself, survives a JVM that `jcmd` cannot reach, copies the TestKit daemon logs and
  never a heap dump, prints nothing it dumped, and leaves no `sleep` behind when a TERM ends its wait.
- `GradleFixtureDaemonJvmFunctionalTest` reads the flags of a fixture daemon from inside it and proves the raised
  class-metadata ceiling, TestKit's heap defaults, the exit flag and that no heap dump is asked for, and
  `ExecutableOnPathFunctionalTest` proves that a test's own daemon arguments reach its daemon.

## Pros and Cons of the Options

### A third-party paths-filter action

- Good, because it is a ready-made filter.
- Bad, because it joins the supply chain of a required job, and its decision cannot be run locally.

### A job-level `if:`

- Good, because it is the simplest way to skip a job.
- Bad, because a job skipped as a whole counts as a failure of `ci-success` (ADR-0001).

### A repository script over plain git

- Good, because it is plain git, testable on real merge commits, and the job still ends with `success`.
- Bad, because the list of inputs is a list to keep.

### Every change of the mise files counts

- Good, because it is the simplest rule.
- Bad, because a Renovate pull request that bumps a tool the job never installs ran the whole suite. Pull request #60
  bumped `npm:renovate` in `mise.toml`, in `mise.lock` and in the sidecar lock files under `.mise/locks`.

### A comparison with taplo

- Good, because taplo is the project's TOML tool.
- Bad, because the runner image does not ship taplo, and mise-action installs it only after the decision.

### A comparison with the standard library's TOML parser

- Good, because the runner image ships Python 3 with `tomllib`, and `-I` keeps a module planted in the checkout off the
  import path.
- Bad, because the decision step now parses two files, so every failure of the parse has to fall back to running the
  suite.

### Every fixture includes the real `build-logic` as a build

- Good, because every fixture tests the directory itself.
- Bad, because the nested builds write the same build directory, so the suite must run serially, about 14 minutes, and
  every fixture resolves the plugin classpath again in a fresh TestKit home.

### The plugin classpath from a frozen jar, with an included mode

- Good, because fixtures in the default mode never write what another one reads, so they run in parallel.
- Bad, because the tests of the included mode need a lock across forks, and a fixture could pass on a plugin that
  loaded differently, which the plugin-load guard and the canary close.

### A private copy of `build-logic` for the daemon-JVM test

- Good, because the test could keep an included build on another JDK.
- Bad, because a fixture daemon on JDK 21 would compile the real `build-logic` too, and each copy costs a compile. The
  mismatch through `.java-version` needs none of that.

### A fixed number of forks, or a share of the processors

- Good, because a share of the processors adapts to the machine.
- Bad, because a fork mostly waits on its fixture daemon, so the processor count says little about how many forks pay.
  Four is fixed.

### Four round-robin forks of one Test task

- Good, because it is one setting, `maxParallelForks`.
- Bad, because the fork with `CiMavenMirrorFunctionalTest` ended last at 1.3 to 1.8 times the balanced bound. It stays
  for focused runs only.

### One lane plus three round-robin forks, or plus four

- Good, because only the one heavy class is placed by hand.
- Bad, because with three forks the model gave 416 seconds, worse than the 374 seconds of the round-robin forks, and
  with four forks it gave 261 seconds but needs five worker leases on a runner that has four.

### Four explicit longest-first lanes

- Good, because the model gave 218 to 219 seconds for the critical lane and the lanes need only the four leases the
  runner has.
- Bad, because the lists are kept by hand and need rebalancing when the class times move.

### The outer Gradle home's caches, read-only

- Good, because it halved the cold suite in the research for the parallel fixtures.
- Bad, because Gradle advises against it for a cache in use, and until the amendment of 2026-12-17 it served nothing on
  the runner.

### A dependency cache of the fixtures' own on CI, kept

- Good, because it spares the mirror most of the fixture downloads, and Maven Central those of the declared-repository
  runs of `CiMavenMirrorFunctionalTest` between dependency updates (amendment of 2026-12-17).
- Bad, because it saves the runner little and takes part of the 10 GB cache budget.

### A dependency cache of the fixtures' own on CI, dropped

- Good, because it removes the cache entries and three steps of the job.
- Bad, because every run then downloads the fixture dependencies from the mirror again, and the declared-repository
  runs of `CiMavenMirrorFunctionalTest` from Maven Central (amendment of 2026-12-17).

## More Information

- Quick tasks: 261201-u51 (the skip, as an amendment of ADR-0010 on 2026-12-01), 261201-x4k (the parallel fixtures,
  the amendment of 2026-12-02), 261202-dsd (the dependency cache of the fixtures), 261202-ov2 (the lanes, the hang
  diagnostics, the cache correction and the mise comparison, the second amendment of 2026-12-02), 261224-jk2 (the
  class-metadata ceiling of the fixture daemons, the amendment of 2026-12-24) and 261224-lj9 (the heap dump left out, in
  the same amendment).
- The amendment of 2026-12-24: daemon 2900 of run 51528835720 ran 216 builds and the fresh daemon after it 139. The
  one-off probe defined class loaders in a fixture task until the daemon ran out. TestKit threw after 9.5 to 10.4 seconds
  in three runs, and in the run that sent the console output of the JVM to a file it read
  `Terminating due to java.lang.OutOfMemoryError: Metaspace`. Three full local runs of the four lanes with the new
  arguments, on the same Mac with Temurin 25.0.5.1 and Gradle 9.9.4, peaked at 44, 42 and 40 percent of 768 MiB at a
  build start.
- Parallel fixtures, local measurements on a 10-core Mac with 32 GB of memory, macOS 27.2.1, Temurin 25.0.5.1 and
  Gradle 9.9.3, each run with `--rerun`. One fork with a cold TestKit home took 13 minutes 25 seconds (the test window
  was 804 seconds) for 307 tests. Four forks took 3 minutes 41 seconds cold (window 219 seconds) and 3 minutes 51
  seconds warm (window 229 seconds), each for 308 tests. The machine ran other work during the four-fork runs (load
  average 6 to 11, against 3 at the start of the serial run), so those times are, if anything, pessimistic. The summed
  resident memory of all `java` processes peaked at 5.9 GiB in the cold run, 3.9 GiB above the sample taken before it.
  The research measured a warm serial run at 718 seconds. A one-off mutation of a message in `JavaVersionFile.kt` failed
  the test that asserts that message and re-ran `syncPluginUnderTest`, and every run counted exactly 308 tests: the 307
  that existed before and the canary.
- Parallel fixtures, CI. The first run of the four-fork suite (pull request #53, 2026-12-02) took 8 minutes 9 seconds for
  the `Functional tests` step, against 10 minutes 46 seconds for the serial suite in main run 46665561582 (2026-12-01).
  That single comparison understates the gain: over 51 serial CI runs the median test window was 637 seconds, and the two
  first four-fork runs had windows of 413 and 437 seconds. Debug session `testkit-ci-speedup-gap` found why CI gains
  less than a local machine: the read-only cache serves the fixtures nothing on the runner, and the round-robin fork
  that gets `CiMavenMirrorFunctionalTest` finishes last at about twice the balanced time. The CPU count matters little:
  four instead of ten CPUs cost only 4 to 11 percent in the same container.
- The dependency cache, local runs on the same Mac with an outer Gradle home that emulates the runner (fresh, the mirror
  init script in `init.d`, only the Gradle distribution reused), each with `--rerun` and four forks, for 308 tests in 28
  result files and none skipped: the code before the cache with a cold TestKit home took 8 minutes 27 seconds (window 384
  seconds, summed class times 829 seconds), the cache and the TestKit home with a cold home 7 minutes 45 seconds (window
  357 seconds, class times 762 seconds), and with a home that held only the restored `caches/modules-2` of the cold run 5
  minutes 41 seconds (window 238 seconds, class times 503 seconds). That gain was the download time over the author's
  connection, which a runner never pays, so it does not carry over. The CI effect is the one in part 4.
- The lanes, local runs on the same Mac with the method above plus `--max-workers=4`, the runner's lease count, each with
  `--rerun`. The four round-robin forks took 8 minutes 17 seconds with a cold TestKit home (window 365 seconds, summed
  class times 754 seconds, the fork with `CiMavenMirrorFunctionalTest` ending last while the others ended at 93, 98 and
  198 seconds), and 5 minutes 54 seconds and 5 minutes 28 seconds warm (windows 240 and 207 seconds, class times 507 and
  494 seconds, the same fork last). The four lanes took 4 minutes 54 seconds through `functionalTestLanes` and 4 minutes
  34 seconds with every lane named, both warm (windows 181 and 174 seconds, class times 468 and 490 seconds). The lanes
  started within a second of each other and ended at 109, 181, 119 and 59 seconds and at 130, 174, 114 and 72 seconds;
  locally lane 2 ends last, because its classes weigh more on the Mac than on the runner. Every run counted 311 tests in
  28 result files, none skipped, and each lane held exactly its planned classes.
- How the CI effect of the lanes is read. The step time is no measure: it includes the outer build's setup, and the
  runners differ in speed by a factor of 1.7. The window is: the earliest class start to the latest class end over the
  XML of every lane directory of the `functional-test-results` artifact. A run's speed factor is the median, over the
  test cases whose mean over the reference runs is at least 1 second, of the case's time divided by that mean, and the
  normalised window is the window divided by the speed factor. The reference is the six four-fork runs 271 to 281,
  whose normalised windows were 418, 389, 379, 430, 368 and 398 seconds, median 393 seconds; their per-case means are in
  `.planning/quick/261202-ov2-balance-the-testkit-forks-make-hangs-dia/261202-ov2-ci-reference.json`, because the
  artifacts expire. The effect of the lanes is the median normalised window of at least three runs with lanes against
  393 seconds. The decision to run the lanes claimed no CI number for them.
- Revisit criteria:
  - Lower the four forks of `functionalTest` to 3 or 2 when a CI run shows memory pressure.
  - Drop the read-only dependency cache if a fixture build ever fails reading it.
  - Drop the TestKit dependency cache of the `functional-test` job when a restored cache fails a fixture build or its
    entries evict the setup-gradle or Qodana caches.
  - Rebalance the lane lists when the `functional-test-results` windows show one lane ending far after the others.
  - Revisit the per-test timeout when a legitimate test passes 3 minutes on CI.
- The amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb) changed what the fixtures resolve
  from on CI and what the key of the dependency cache hashes. The evidence is run 49977514630 and the debug session
  `.planning/debug/testkit-429-after-dep-update.md`; the decision itself is in
  [ADR-0016](0016-ci-dependency-downloads.md).
- This ADR supersedes three amendments of ADR-0010, which held these decisions until ADR-0010 moved them here on
  2026-12-16: the amendment of 2026-12-01 (the skip, quick task 261201-u51), the amendment of 2026-12-02 (quick task
  261201-x4k) and the second amendment of 2026-12-02 (quick task 261202-ov2).
- Updated on 2026-12-27 (quick task 261227-q0j): no decision changed. The root plugin was split into one plugin per
  concern, and the root build script now wires the `check` of the included build, so the root `check` of a fixture no
  longer reaches it. `check depends on checkDiagrams` of `DiagramsFunctionalTest` therefore runs in the default mode,
  only the four tests of `CiMavenMirrorFunctionalTest` keep the included mode, and the revisit criterion about that list
  is gone.
- Updated on 2026-12-29 (quick task 261229-qay): no decision changed. The script reads the locations of the mise files
  from `governance/governed-paths.txt`, their one list, instead of a copy (ADR-0029). `.mise/` therefore counts through
  its configuration files and no longer as a whole: lock files, environment files and tasks below it, and a symbolic
  link of that name, are no inputs.
- Updated on 2026-12-30 (quick task 261230-ctg): no decision changed. The title, the file name and the Context said that
  this record decides how CI runs the suite, while the loading of the fixtures, their spread over test JVMs, the
  read-only cache, the time limit of a test and the arguments of the fixture daemons hold for every run. They now say
  how the suite runs. The file was named `0033-ci-execution-of-the-build-logic-testkit-suite.md` before, and the records
  of finished work still call it that. The commands of the job stand in `ci.yml` only.
- Updated on 2026-12-31 (quick task 261231-iig): no decision changed. The contents of the input groups and the number of
  tests in the included mode were copied here from the code. On 2026-12-27, 2026-12-29 and 2026-12-30 a change of the
  code had to edit the copy, although nothing was decided about either. The code holds them now, and this record cites
  it.
- Updated on 2026-12-31 (quick task 261231-iik): no decision changed. This record said that the fixtures never read a
  module build script. They have copied the one of `:platform` all along, and now the test of the Testcontainers probe
  copies the one of `:doctor`. The sentence is now about the scripts that no fixture copies.
- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `ci.yml`, of
  `build-logic/build.gradle.kts`, of `scripts/ci/functional-test-inputs.sh` and of `GradleFixture` cite this record and
  no longer repeat it. Three facts that stood only there are above now: the other Gradle jobs configure the build
  scripts that are no inputs, several processes can share a TestKit home, and Gradle writes the XML results of a lane at
  its end.
- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The comments of `junit-platform.properties` and of
  `scripts/ci/dump-java-processes.sh` cite this record and no longer repeat it. Why run 282 left nothing stood only in
  the script and is in the Context now.
