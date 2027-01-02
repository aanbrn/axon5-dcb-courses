---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author (gap G-02-1 decision, 2026-11-25; amendment decisions, 2026-12-17 and 2026-12-24)"]
---

# ADR-0016: CI dependency downloads go through a Maven Central mirror first, with a one-retry rate-limit wrapper

## Context and Problem Statement

The `compose-smoke` job failed at commit 729dcff (run 45532702352) because repo.maven.apache.org answered a download with
HTTP 429. The failing chain started at a Plugin Portal redirect and ended at Maven Central for the library dependencies
of the `kotlin-dsl` plugin. The second attempt of the same run succeeded, which confirms a flake and not a defect of the
build.

The cause is structural. Pull-request runs of the jobs that `main` does not run yet start with an empty Gradle cache
(`cache-read-only` keeps a pull request from ever writing the cache), so each downloads the whole plugin and dependency
classpath from a shared runner IP address, which is what Maven Central rate-limits. Gradle retries a failed download
internally, but for about three seconds only, which is far shorter than the window of the rate limit. After an HTTP 429
or 5xx it then disables the repository for the rest of the build ("Repository ... is disabled due to earlier error") and
does not move on to the next repository, so the declared repository order gives no protection against it; only a 404
moves on.

The five required Gradle jobs (`build`, `integration-test`, `functional-test`, `compose-smoke`, `doctor`) must fail for
repository reasons no more often than the shared infrastructure forces them to.

## Decision Drivers

- Required jobs fail only for reasons that belong to the change, not for a rate limit on a shared host.
- Local builds read exactly the repositories the settings files declare, and Renovate looks Maven dependencies up in the
  mirror first with the declared repositories behind it (amendment of 2026-12-24).
- No weaker cache policy: the cache stays written from `main` only, and the provider stays `basic`.
- Reproducibility: every run installs the same file with the same content.
- The trust position of every download source is stated plainly.

## Considered Options

- A CI-only init script that puts a Maven Central mirror first, plus a one-retry wrapper keyed to Gradle's HTTP 429
  message (chosen).
- The mirror as a trailing fallback after `mavenCentral()`.
- `allowInsecureContinueWhenDisabled` on the repositories.
- Gradle's internal `org.gradle.internal.network.retry.*` properties.
- Writing the cache from pull requests, or switching to the enhanced cache provider.
- The mirror in the settings files.

## Decision Outcome

Chosen option: "a CI-only init script that puts a Maven Central mirror first, plus a one-retry wrapper keyed to
Gradle's HTTP 429 message", because it is the only option that keeps rate-limited hosts out of the jobs without changing
what local builds read or weakening the cache policy (amendment of 2026-12-24).

- `scripts/ci/maven-central-mirror.init.gradle.kts` adds Google's mirror,
  `https://maven-central.storage-download.googleapis.com/maven2/`, as the first plugin repository and the first
  dependency repository of every build, the root build and the included `build-logic` build alike. The repositories the
  settings files declare follow it in their original order. The Gradle Plugin Portal is added back behind the mirror in
  the plugin list, because it is Gradle's implicit default and disappears once that list is not empty. A file the mirror
  lacks (HTTP 404, for example a Plugin Portal marker) is found in the repositories behind it.
- The local composite action `.github/actions/maven-central-mirror` installs the script into
  `${GRADLE_USER_HOME:-$HOME/.gradle}/init.d/`, and each Gradle job of `ci.yml` calls it after `setup-gradle`. A file
  there reaches every Gradle invocation of a job, including the one inside `scripts/doctor.sh --ci`, with no change to
  any command line. One definition replaces a copy in each job, so the step cannot drift between jobs.
- `scripts/ci/retry-on-rate-limit.sh` (plan 02-24) stays as the second line: it reruns a Gradle step once, after a delay,
  when Gradle reports HTTP 429 from whichever host answered.
- `cache-provider: basic` and `cache-read-only` on pull requests stay as they are. Both stand once, in the local
  composite action `.github/actions/setup-gradle-ci`, through which every Gradle job of `ci.yml` calls `setup-gradle`.

Amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb; debug session
testkit-429-after-dep-update): the TestKit fixture builds of the `functional-test` job resolve through the mirror too,
and a 429 inside one of them fails its test where the wrapper can see it.

What happened. Pull request #197 raised Axon Framework to 5.4.3, and with it the key of the `testkit-deps` cache. The
first run on `main` restored an older entry by prefix, and that entry lacked the two new BOM POMs. The fixture builds
fetched them from Maven Central, which was rate-limiting the runner's IP address at that moment, so 28 TestKit tests
failed (run 49977514630). The wrapper never ran the step a second time. The fixture builds run in TestKit's own Gradle
home, which has no `init.d` script, so they had no mirror, and Gradle's console output of a test run names the exception
class of a failed test and never its message, so the 429 line stayed in the test reports and never reached the job log
that the wrapper reads. The rerun of the job passed.

What changes.

- On CI, `GradleFixture` adds `scripts/ci/maven-central-mirror.init.gradle.kts` to every fixture build with
  `--init-script`. The switch is the environment variable `COURSES_TESTKIT_MAVEN_MIRROR`, which only the `Functional
tests` step sets. `build-logic/build.gradle.kts` hands it to the test JVM as an input of the test tasks, so a result
  that was proven with the switch off never stands in for a run with it on. The script is not a file in the `init.d` of
  the TestKit home: that directory reaches every build of the shared home, the declared-repository runs of
  `CiMavenMirrorFunctionalTest` included, and that test, whose subject is the repository order with and without the
  script, opts out of the switch. Local fixture builds and fixtures in an IDE are unchanged and read exactly the
  repositories their settings declare.
- A fixture build whose output carries Gradle's 429 line fails its test, whether the build failed, was expected to fail
  or passed, and the failure message names the line. `GradleFixture` also writes the matched lines to the standard error
  of the test, and the functional-test tasks print the standard error of a test on the console, so the unchanged wrapper
  finds the line and runs the step once more. A failure without that line is never retried, and a passing run prints
  neither the line nor a standard-error block.

Rejected, with one reason each:

- Installing the script into the `init.d` of the TestKit home: it would reach the runs of `CiMavenMirrorFunctionalTest`
  that must go without it.
- Warming the TestKit cache through the mirror: Gradle keeps cached metadata per repository, so a cache filled through
  the mirror cannot serve a build that declares `mavenCentral()` (experiment E1 of the debug session ended with "No
  cached version ... available for offline mode").
- Widening the wrapper's scan to the test result files: the seven `runAndFail` tests that failed in run 49977514630
  carry no 429 line there, and it would change the contract of a governed script.
- The full exception format on the console: it prints 47 to 138 KB of fixture output for one real failure.

Amendment of 2026-12-24 (author decision, recorded by quick task 261224-uh3): Renovate looks Maven dependencies up in
the mirror first too, with Maven Central and the Gradle Plugin Portal behind it.

What happened. Since 2026-12-23 Maven Central has answered the shared IP addresses of the hosted Renovate (Mend) with
HTTP 429. The Mend job log of 2026-12-24, 13:22 GMT+7, shows it for `detekt-core`, the Axon BOM files and others, and
lookups through the Plugin Portal are redirected to Maven Central and fail the same way. Renovate counts the 429 as a
failed lookup of that dependency, and one failed lookup leaves every group branch unchanged for the run, with the log
line "A dependency lookup failed in this run - leaving the group branch unchanged". So the `github-actions` group with
the `jdx/mise-action` update (pull request 276) stopped moving although its own lookups all succeeded, and so did the
`dev tools`, `kotest` and `spring-boot` groups; branches of a single dependency still moved. Renovate looked libraries
up in the two declared repositories and plugin markers in the Plugin Portal alone, and the CI mirror was kept away from
it on purpose.

What changes.

- A package rule of `renovate.json5` with `matchDatasources: ["maven"]` gives every Maven lookup three registries in
  this order: the mirror, Maven Central and the Plugin Portal. It replaces the lists that the gradle manager reads from
  the settings files.
- Renovate asks every registry and merges the versions. Since renovatebot/renovate pull request 45299 (merged
  2026-08-18, in 44.50.0 and later and in the pinned 45.38.0), a 429 from Maven Central fails the lookup only when no
  other registry answered.
- The mirror's versions win the merge, so release timestamps come from its `Last-Modified` header.
- Renovate skips Maven Central for plugin markers by itself, so a marker comes from the mirror or the Plugin Portal.
- The gradle manager no longer skips `scripts/ci/**`, because the rule, not the Gradle files, decides the registries.
- Local builds are unchanged.

Rejected, with one reason each:

- Waiting for Maven Central to lift the throttling: the groups stay frozen for as long as it lasts, nobody sees when it
  ends, and it recurs (CI met it in 2026-11, Renovate in 2026-12).
- Maven Central first with the mirror behind it: the timestamps would come from Maven Central, and a timestamp request
  that it refuses leaves the release without one, which holds the update under the cooldown.
- The mirror alone without the declared repositories: a package that the mirror lacks, such as
  `org.gradle.toolchains:foojay-resolver`, which only the Plugin Portal holds, would never be found.
- Letting the gradle manager read the mirror from the CI init script: the order of the merged list then follows the
  order in which Renovate reads the files, not a stated order.
- The `hunt` strategy, which stops at the first registry that answers: no configuration option selects it, and Renovate
  always merges the registries of a Maven lookup.

### Consequences

- Good, because a Maven Central rate limit no longer reaches a job as long as the mirror serves the file.
- Good, because local builds and every settings file are unchanged, and for Gradle the mirror exists only in a file the
  workflow installs (amendment of 2026-12-24).
- Good, because a TestKit test pins the repository order of the fixture build and of the real `build-logic` build, and
  the script is a `functionalTest` input, so a change to it reruns that test.
- Bad, because the mirror is an additional, unverified download source until Phase 6. `gradle/verification-metadata.xml`
  does not exist yet, so nothing checks the mirrored artifacts by checksum. Integrity rests on HTTPS and on the mirror's
  operator (Google), the same basis on which the build trusts Maven Central today; the `.sha1` files Gradle checks come from
  the same host, so they catch corruption, not tampering. The author accepted this on 2026-11-25. When CICD-05 lands,
  dependency verification checks every artifact by checksum whatever repository served it, so it covers the mirrored
  artifacts with no mirror-specific entry.
- Bad, because the jobs now depend on the mirror's availability. A 5xx from the mirror disables it and fails the build
  without moving on, and the wrapper retries only a 429. Accepted because the outage risk of the Google-hosted mirror is
  lower than Maven Central's per-IP rate limit for shared runners.
- Good, because a fixture build that tolerates a 429 (the CycloneDX case, which passed with the line in its output)
  no longer passes with degraded output (amendment of 2026-12-17).
- Bad, because two residuals stay. The first (amendment of 2026-12-17): the run of `CiMavenMirrorFunctionalTest`
  without the script resolves the classpath of `build-logic` from the Plugin Portal and Maven Central, so an update of
  a `build-logic` dependency still exposes that one test to a 429, and the retry now covers it. The second: the `qodana`
  job runs Gradle in its own container with its own Gradle home, so it is unchanged. It has no retry either, because a
  second run would repeat the whole analysis and its cache is restored from `main`, where the job already runs.
- Bad, because the retry runs on the same runner IP address after 60 seconds, and Maven Central's operator publishes no block duration,
  so the second run can meet the 429 again (amendment of 2026-12-17).
- Good, because a Maven Central 429 no longer fails a Renovate lookup while the mirror serves the file, so a throttled
  run still moves the group branches (amendment of 2026-12-24).
- Bad, because the mirror URL is written twice, in the init script and in `renovate.json5`, which cannot share a value,
  and each names the other (amendment of 2026-12-24).
- Bad, because the rule repeats the repositories that the settings files declare: a repository added to a settings file
  must be added to the rule too, or Renovate never looks there, and the Dependency Dashboard reports a package that only
  this repository holds as a failed lookup (amendment of 2026-12-24).
- Bad, because release timestamps come from the mirror's `Last-Modified`, the time when Google copied the file. On
  2026-12-24 the `spring-boot-dependencies` 4.2.1 POM showed 2026-12-17 14:36:59 UTC on Maven Central and 2026-12-18
  02:21:21 UTC on the mirror, and the `detekt-core` 2.0.0-alpha.8 POM showed 2026-12-11 01:20:01 UTC and 2026-12-12
  01:56:35 UTC. The seven days of [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) count from that
  later time, never from an earlier one, and the mirror's operator decides these timestamps on the same trust basis as
  the artifacts that CI downloads from it (amendment of 2026-12-24).
- Bad, because two residuals of Renovate stay: a package that neither the mirror nor the Gradle Plugin Portal holds yet
  still fails its lookup while Maven Central throttles, and Renovate still asks Maven Central for every library, so its rate-limit warning can still
  show on the Dependency Dashboard (amendment of 2026-12-24).

### Confirmation

`CiMavenMirrorFunctionalTest` (build-logic `functionalTest` suite) runs the real script, a fixture build and the real
`build-logic` build under `--configuration-cache --isolated-projects`, and asserts the order of both repository lists with
and without the script and the configuration-cache reuse of a second run. Its fixture opts out of the mirror switch of
the run, because its subject is the order without the script too. Since the amendment of 2026-12-17 two more tests of
that class pin the switch: `with the mirror switch on a fixture build puts the mirror first once`, and `a fixture build
follows the mirror switch of the run`, which fails on CI when the chain from the `Functional tests` step through
`build-logic/build.gradle.kts` to `GradleFixture` breaks. `GradleFixtureRateLimitFunctionalTest` proves, against a
loopback server that answers every request with 429, that a `run`, a `runAndFail` and a passing build that met a 429
fail their test with Gradle's line in the message and on standard error. Its loopback case also pins Gradle's own
wording of that line, which the wrapper matches too: a Gradle upgrade that changes it fails that test in its Renovate
pull request, instead of silently ending the retry. The first run of the CI workflow on GitHub
runners is plan 02-30. Revisit the decision when CICD-05 adds dependency verification (the mirror then needs no further
trust note), when Maven Central stops rate-limiting shared runners, when the mirror stops serving a file the build
needs, when a settings file declares another repository, or when a Renovate release changes how it merges the registries
of a Maven lookup (amendment of 2026-12-24).

The amendment of 2026-12-24 is confirmed by the local lookup dry runs of quick task 261224-uh3 (Renovate 45.38.0 from
`mise.toml`, `--platform=local --dry-run=lookup`, the gradle and regex managers). They looked 27 Maven packages up and
asked the mirror first for each. With Maven Central disabled by a host rule, every package was looked up without a
warning or a failed lookup, with the same proposals as in the normal run. The mirror served 26 of the packages, and the
other one, `org.gradle.toolchains:foojay-resolver`, came from the Plugin Portal itself, without its redirect to Maven
Central. Renovate skipped Maven Central for all 5 plugin markers. The first hosted run after the merge confirms the
amendment on Mend's addresses: its job log has no line that leaves a group branch unchanged, and pull request 276 is
rebased.

## Pros and Cons of the Options

### A CI-only init script that puts a mirror first, plus the 429 retry (chosen)

- Good, because the mirror answers before the rate-limited host is asked, and the retry covers a 429 from whichever host
  does answer.
- Good, because nothing local changes.
- Bad, because of the unverified source and the dependency on the mirror's availability described above.

### The mirror as a trailing fallback after `mavenCentral()`

- Good, because Maven Central stays the primary source.
- Bad, because it is useless for the failure that matters: Gradle does not move to the next repository after a 429 or a
  5xx, so the mirror would never be asked.

### `allowInsecureContinueWhenDisabled`

- Good, because Gradle would continue to the next repository after a disabled one.
- Bad, because the resolved artifacts then depend on which repository happened to answer, which breaks reproducibility.
  The Gradle user guide itself names the option insecure (Graph resolution, Repository disabling). Rejected, and the
  property is not used anywhere.

### Gradle's internal `org.gradle.internal.network.retry.*` properties

- Good, because they tune the retry inside Gradle.
- Bad, because they are unsupported internals that Gradle has renamed before, and a retry inside one repository does not
  solve a rate limit that lasts longer than the retry. In Gradle 9.9.2 `NetworkingIssueVerifier` treats 408 and 429 as
  transient, and `NetworkOperationBackOffAndRetry` makes three attempts with a back-off that starts at one second and
  doubles.

### Writing the cache from pull requests, or the enhanced cache provider

- Good, because a warm cache would download less.
- Bad, because a cache written by a pull request can poison what `main` restores. The author rejected it and keeps the
  `basic` provider.

### The mirror in the settings files

- Good, because every build would use it with no workflow step.
- Bad, because it changes what local builds read, and puts an unverified source into every developer's build. Renovate
  asks the mirror through its own rule (amendment of 2026-12-24).

## More Information

- Gap G-02-1 of phase 02, the failure analysis in `.planning/debug/compose-smoke-ci-failure.md`.
- `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh` live under the governed path
  `scripts/ci/**`, so a pull request that changes one needs the `governance-approved` label (ADR-0003, ADR-0015).
- The amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb) brought the mirror and the one retry
  to the TestKit fixture builds. The evidence is run 49977514630 (attempt 1 failed 28 tests, the rerun passed) and the
  debug session `.planning/debug/testkit-429-after-dep-update.md`. The growth of the TestKit cache is not part of it
  ([ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md), amendment of 2026-12-30).
- The amendment of 2026-12-24 (author decision, recorded by quick task 261224-uh3) extended the mirror to Renovate's
  lookups. The evidence is the Mend job log of 2026-12-24 (read by the author), pull request 276, the dry runs of that
  quick task, the todo `2026-12-24-point-the-renovate-maven-lookups-at-a-maven-central-mirror` and these Renovate source
  files at tag 45.38.0: `lib/modules/datasource/index.ts`, `lib/modules/datasource/maven/index.ts`,
  `lib/modules/datasource/maven/util.ts`, `lib/modules/datasource/postprocess-release.ts` and, for the guard of the
  group branches, `lib/workers/repository/process/fetch.ts`, `lib/workers/repository/updates/branchify.ts` and
  `lib/workers/repository/process/write.ts`.
- Update of 2026-12-26 (quick task 261226-q85): the advisory job of ADR-0031 runs Gradle too, so it uses the mirror and
  the one retry like the five Gradle jobs above. It never writes the cache, because what one task resolves must not be
  the entry that the build jobs restore.
- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. The jobs repeated the `setup-gradle` step with its
  cache settings; the step now stands once in `.github/actions/setup-gradle-ci`. An action cannot read a secret, so each
  job still passes the cache encryption key, and the advisory job passes none and asks for a read-only cache.
- Updated on 2027-01-01 (quick task 270101-kfp): no decision changed. No job passes a cache encryption key any more, as
  the rule on secrets of [ADR-0040](0040-workflow-hardening-rules.md) says. Two sentences counted on
  configuration-cache entries that a run restores from `main`: the driver on reproducibility, and the one on the
  composite action of the mirror, which said that the init script adds the same to the configuration-cache fingerprint
  in every run. No run ever restored such an entry, because the `basic` provider saves only `caches` and `wrapper` of
  the Gradle user home, so both sentences lost that part.
- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `ci.yml`, `renovate.json5` and
  `build-logic/build.gradle.kts` cite this record and no longer repeat it. Why the `qodana` job has no retry stood only
  in the header of `ci.yml`, and it stands with the residuals now.
- Updated on 2027-01-02 (quick task 270102-cdi): no decision changed. The headers of the two scripts cite this record
  and no longer repeat its reasons. How long Gradle retries by itself, and that its user guide names
  `allowInsecureContinueWhenDisabled` insecure, stood only in the header of the wrapper, and both stand here now.
