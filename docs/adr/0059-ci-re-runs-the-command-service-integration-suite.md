---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decision of 2026-11-28, first recorded in ADR-0010)"]
---

# ADR-0059: CI re-runs the command service's integration suite and never replays a cached pass

## Context and Problem Statement

The job `Integration tests and coverage` of a pull request is green, and its reader takes from it that the integration
tests passed on this change. Gradle does not promise that. It keeps the result of a task together with its inputs, and
when the same inputs come again, it takes the kept result instead of running the task. For a test suite that is a
replay: the job is green, its log marks the task with `FROM-CACHE`, and no test ran.

For most suites a replay is as good as a run, because their result follows from their inputs. The integration suite of
the command service is different. Its tests let commands compete on a real Axon Server, and the timing of that race is
no input that Gradle knows.

Gradle keeps results and downloads in one directory, `~/.gradle`, the _Gradle user home_. A job of CI starts on a fresh
machine without it, so the action `setup-gradle` saves its caches in one job and restores them in later ones. Its
setting `cache-provider: basic` selects the open-source way to do that, through the cache of GitHub Actions.

That is how CI could replay this suite. CI's Gradle jobs restore a Gradle user home that `setup-gradle` wrote from main
with `cache-provider: basic`. Its `~/.gradle/caches` includes the local build cache and cannot be narrowed (the
integration job of main push run 45839542899 loaded build-logic tasks FROM-CACHE). A pull request that leaves the
command service unchanged could therefore replay main's result, and a replayed pass of a suite that races a real Axon
Server proves nothing.

The question is whether CI may take the result of this suite from the cache.

## Considered Options

- Every job that uses the suite runs its tests again each time (chosen).
- A job may replay them from the restored cache, as it did before.

## Decision Outcome

Chosen option: "every job that uses the suite runs its tests again each time", because the race takes place only when
the tests run.

- **The jobs.** Two jobs of `ci.yml` use the suite, and both run its task with Gradle's option `--rerun`, which executes
  the task whatever the cache holds. `integration-test`, shown as `Integration tests and coverage`, runs the whole
  suite against an Axon Server that the tests start. `compose-smoke`, shown as `Compose smoke test`, starts the Docker
  Compose stack that a contributor uses and runs one test class of the suite from the host against it. That is the host
  scenario. In `compose-smoke` a replay would also skip the host scenario against the stack the job starts, because the
  running stack is no task input.
- **What stays cacheable.** The `:test-support` smoke suite, the unit and component suites and compilation stay
  cacheable.
- **The gates of GSD.** They re-run the suite too, as
  [ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md#the-integration-suite-of-the-command-service)
  decides. It also says how the option works and which other ways to force a run were weighed.

### Consequences

- Good, because a green job says that the tests it names ran in that job and passed.
- Bad, because a pull request pays for the suite even when it leaves the command service unchanged. The cost is none for
  a pull request that changes the command service, because the suite executes anyway. Otherwise it is about one minute
  in `integration-test` (the Phase 2 suite took about 57 seconds in CI run 46099471930) and a JVM and Spring start in
  `compose-smoke`. In the measurements that follow, the job command is the one of `integration-test`. Locally, the job
  command took 40 seconds warm with the re-run.
- The time limits of the jobs stay. The re-run cannot make a job slower than a run in which every task executes. The
  cold local run of the job command took 71 seconds, and cold CI runs of the Phase 2 job took 2 minutes 31 seconds to 3
  minutes 8 seconds. So `timeout-minutes` stays 30 for `integration-test` and 20 for `compose-smoke`.

### Confirmation

No automated check proves that the two commands hold the option. To confirm it, read the log of each job, for example
that of CI run 52651333904: it shows the command with the option, and `Task :command-service:integrationTest` without
`FROM-CACHE` behind it.

## More Information

- This decision was first recorded in ADR-0010, on 2026-11-28 (quick task 261128-fk7). Quick task 261230-ctg moved it
  here on 2026-12-30, because it changes with the cache of the CI jobs and with the suites that race a server, and the
  test levels do not (ADR-0029, Rule 1). This record supersedes that part of ADR-0010. No decision changed.
- Revisit it when another module gets an Axon Server integration suite (add its path to both jobs and to the gate
  command that ADR-0054 describes) and when a job approaches its timeout.
