---
id: "UP-0040"
product: "gradle"
product-version: "9.9.4"
status: "reported"
workaround: true
upstream: ["https://github.com/gradle/gradle/issues/30790"]
reported: "2024-10-04"
updated: "2026-12-31"
---

# UP-0040: A reused configuration cache entry gives a task the environment of an earlier run

## Symptom

A developer on colima runs `./gradlew doctor`, and the Testcontainers probe fails and prints the variables to export. The
developer exports them in the same terminal and runs the command again. The probe fails with the same message, because
it still sees the environment of the first run. The build prints `Reusing configuration cache.` and nothing else that
points to the cause.

It was observed on 2026-12-31 with Gradle 9.9.4 and the configuration cache on, as `gradle.properties` sets it. It hit
every task of this repository whose build script sets an environment variable: the probe (`testcontainersProbe`) and the
suites `componentTest` and `integrationTest`. A variable that is removed after the first run stays in the same way.

## Minimal reproduction

A build with `org.gradle.configuration-cache=true` in `gradle.properties` and this `build.gradle.kts`:

```kotlin
tasks.register<Exec>("show") {
    environment("OTHER", "any value")
    commandLine("printenv", "PROBE")
}
```

```sh
PROBE=first ./gradlew -q show
PROBE=second ./gradlew -q show
```

Both runs print `first`. Without the line `environment("OTHER", "any value")` the second run prints `second`.

## Root cause

A task keeps its environment in a map that Gradle fills at the first access, with a copy of the whole environment of
the current run
([`DefaultProcessForkOptions.java` at `v9.9.4`](https://github.com/gradle/gradle/blob/v9.9.4/platforms/core-runtime/process-services/src/main/java/org/gradle/process/internal/DefaultProcessForkOptions.java#L133-L138)).
A script that sets one variable makes that access while the build is configured, so the copy goes into the configuration
cache entry. Gradle does not record the copied variables as inputs of the entry, so a change of them does not
invalidate it. When no script touches the map, Gradle fills it when the task starts.

## Workaround

The scripts set their variables in `doFirst`, so the map is filled when the task starts. A comment on the issue proposes
the same.

- `tooling/doctor/build.gradle.kts`: the Ryuk image of the probe, carrying `UPSTREAM: UP-0040`.
- `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`: the variables of the `componentTest` and
  `integrationTest` suites, carrying `UPSTREAM: UP-0040`.

## Removal criteria

A Gradle release in which a reused configuration cache entry no longer keeps the inherited variables, named in the
release notes or in the issue.

## How to verify removal

Set the variables in both places outside `doFirst` again and run the tests that cover them:

```sh
./gradlew :build-logic:functionalTest --tests '*TestSuitesFunctionalTest.a container suite sees*' \
  --tests '*TestcontainersProbeFunctionalTest*'
```

They fail with the defect, and the defect is gone when they pass.

## Prior reports

The defect was already reported by someone else, so nothing was published for this record. All searches ran on
2026-12-31.

- **Web**, for `Gradle configuration cache Exec JavaExec Test task environment variables captured at configuration time`:
  a [thread of the Gradle forum](https://discuss.gradle.org/t/how-to-debug-configuration-cache-of-environment-variables/49527)
  that ends with a link to [gradle/gradle#30790](https://github.com/gradle/gradle/issues/30790). The issue describes the
  same defect for `Exec` and `JavaExec` tasks. It was opened on 2024-10-04, is open and carries the labels `a:bug` and
  `has:workaround`. A member of Gradle wrote on 2024-10-07 that it is in the backlog.
- **Issues** of `gradle/gradle` in every state, for `configuration cache environment stale Exec inherited environment`,
  `"environment" configuration cache JavaExec Test environment variables not updated reused`,
  `configuration cache forkOptions environment captured` and `"configuration cache" "environment variables" in:title`.
  Only the last query had hits. Besides #30790, one of the five is close:
  [#27560](https://github.com/gradle/gradle/issues/27560), closed as not planned, asks to store only the variables that a
  build reads, for security.
- **Pull requests** of `gradle/gradle` in every state, for `"configuration cache" environment Exec in:title,body` and
  `30790`: [#30856](https://github.com/gradle/gradle/pull/30856) and its successor
  [#30869](https://github.com/gradle/gradle/pull/30869) propose a fix. Both were closed without a merge, the second on
  2024-11-06.
- **Discussions**: `gradle/gradle` has none enabled. The forum was searched for
  `configuration cache environment variables Exec` and `configuration cache JavaExec environment stale`, without another
  report.
