---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author"]
---

# ADR-0034: `doctor` diagnoses the environment without changing it

## Context and Problem Statement

A contributor builds, tests and runs the system on their own machine, and the environment that makes this work is
fragile: a container engine on macOS (colima or Docker Desktop), mise-pinned tools, a DCB context in Axon Server,
Testcontainers settings and an AI tooling installation. A contributor who sees a failure needs to learn the cause and the
fix without reading the build. The question is how that environment is checked.

## Decision Drivers

- A diagnosis must never change the machine, and each environment check must have one implementation.

## Considered Options

- `doctor` as a shell bootstrap plus a Gradle task (chosen), versus shell only, versus Gradle only.
- A `doctor` that prints the fix command (chosen), versus one with a `--fix` mode.
- A `doctor --ci` job in CI (chosen), versus a local-only `doctor`.

## Decision Outcome

Chosen option: "a diagnose-only `doctor` that is a shell bootstrap plus a Gradle task and runs in CI as well", because
it tells the contributor what to run without running it, and because the shell part still runs when Java or mise is
missing, which is exactly when a contributor needs a diagnosis.

- **Entry point.** `scripts/doctor.sh` runs the checks that must work before Gradle can start or that Gradle does not
  own. It then runs `./gradlew doctor`, which holds the JVM-side checks, the connection of Testcontainers to Docker
  through the Testcontainers library itself (`:doctor`) included. The tooling page lists the checks
  ([Environment check](../tooling.md#environment-check-doctor)).
- **One implementation per check (D-48).** The shell delegates the checks Gradle already owns instead of repeating them. When
  Java is missing, the `java` check fails, and the `gradle` check, which runs the delegated ones, ends as `warn` and
  says that it skipped them.
- **Diagnose only.** One run reports every check and does not stop at the first check that fails, so a contributor sees
  every problem at once (D-28). Every check ends as `ok`, `warn`, `fail` or `skip` with the exact fix command, and the
  script exits non-zero on any `fail`. It installs, updates, starts and deletes nothing, and never prints a secret. A `--fix` mode was
  not adopted.
- **Another tool's state file.** A check that reads another tool's state file, such as the check of the Claude Code
  plugin records (`claude-plugins`), reads the file with `jq` and runs none of the tool's commands, because a command can
  write that state. It compares paths physically (`cd <dir> && pwd -P`), so a link or a trailing slash never makes two
  spellings of one directory differ. It prints only identifiers that it validated and fixed messages, never a field of
  the file, and a file that it cannot read ends as one warning with the manual fix.
- **`--ci` mode.** A separate `Doctor` CI job runs `scripts/doctor.sh --ci` on Ubuntu with Docker. The checks that only make
  sense on a developer machine are reported as `skip`. Each of them calls `local_only` in the script, and the output of
  the run names them.

### Consequences

- Good, because one command explains why the environment does not work and what fixes it.
- Good, because a diagnosis is safe to run at any time and in CI.
- Bad, because `doctor` reads `.env` for the token and cannot see a variable exported only in the shell.

### Confirmation

- `scripts/test-doctor.sh` runs in CI with the other shell tests, and the `Doctor` job runs `scripts/doctor.sh --ci`.

## Pros and Cons of the Options

### A shell bootstrap plus a Gradle task

- Good, because the shell runs when Java or mise is missing, which is exactly when a contributor needs a diagnosis, and Gradle
  runs the checks that already exist as tasks.
- Bad, because the split needs the D-48 rule that every check has one home. Shell only would repeat the Node, formatter and
  daemon-JVM checks, and Gradle only cannot run without Java.

### Diagnose and print the fix, or fix

- Good, because a diagnosing `doctor` is safe to run at any time and in CI and never surprises a developer's machine.
- Bad, because the contributor runs the fix. A `--fix` mode changes the machine and was deferred (D-28).

### `doctor --ci` in CI, or local only

- Good, because the diagnosis then has a continuously verified implementation, with the machine-specific checks skipped.
- Bad, because it is one more CI job under the required `ci-success`.

## More Information

- Until 2026-12-16 this decision was the second half of ADR-0011, which keeps the local runtime. Quick task 261216-anr
  moved it here because it changes for other reasons than the runtime (ADR-0029, rule 1). The rules are stated in their
  current form, and no decision changed.
- The rule for a check that reads another tool's state file comes from the interim retrospective of phases 1-3 of
  2026-12-14 and was recorded on 2026-12-15 by quick task 261215-i6k.
- Decisions: D-27 to D-29 and D-48, and TOOL-03 and TOOL-04.
- Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The part of D-28 that only the tooling page and the
  header of `scripts/doctor.sh` stated, that one run reports every check, is now written in the Diagnose only bullet,
  and both cite this record instead of restating it (ADR-0029, rule 2).
- Updated on 2026-12-21 (quick task 261221-ccr): no decision changed. The check of the tracked `.claude/` files left
  doctor for the `claude-tracking` step of `scripts/lint.sh`, because it judges repository content, not the environment
  this record gives doctor.
- Updated on 2026-12-31 (quick task 261231-rat): no decision of this record changed. `doctor` no longer checks the
  DNS servers of colima, which the agent proposed and the author approved.
  [UP-0011](../upstream/0011-colima-aaaa-dns.md) gives the reason.
- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The lists of the checks left this record, because
  some of them had gaps: the tooling page lists the checks, and the script marks those that `--ci` skips. The Context no
  longer calls the container engine pinned, which it is not.
- Updated on 2027-01-02 (quick task 270102-hd5): no decision changed. The sentence on a missing Java runtime read as if
  each delegated check ended as `skip`. The script has ended them as one `warn` from the start.
- Upstream record: [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (the image-store check of `doctor`,
  ADR-0008).
