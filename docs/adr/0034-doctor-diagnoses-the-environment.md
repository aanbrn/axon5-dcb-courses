---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author"]
---

# ADR-0034: `doctor` diagnoses the environment without changing it

## Context and Problem Statement

A contributor builds, tests and runs the system on their own machine, and the environment that makes this work is
fragile: a pinned container engine on macOS (colima or Docker Desktop), mise-pinned tools, a DCB context in Axon Server,
Testcontainers settings and an AI tooling installation. A contributor who sees a failure needs to learn the cause and the
fix without reading the build. The question is how that environment is checked.

## Considered Options

- A `doctor` that prints the fix command (chosen), versus one with a `--fix` mode.

## Decision Outcome

Chosen option: "a `doctor` that prints the fix command", because it tells the contributor what to run without running
it.

- **Diagnose only.** Every check ends as `ok`, `warn`, `fail` or `skip` with the exact fix command, and the script exits
  non-zero on any `fail`. It installs, updates, starts and deletes nothing, and never prints a secret. A `--fix` mode was
  not adopted.
- **Another tool's state file.** A check that reads another tool's state file, such as the check of the Claude Code
  plugin records (`claude-plugins`), reads the file with `jq` and runs none of the tool's commands, because a command can
  write that state. It compares paths physically (`cd <dir> && pwd -P`), so a link or a trailing slash never makes two
  spellings of one directory differ. It prints only identifiers that it validated and fixed messages, never a field of
  the file, and a file that it cannot read ends as one warning with the manual fix.

### Consequences

- Good, because a diagnosis is safe to run at any time and in CI.

### Confirmation

- `scripts/test-doctor.sh` runs in CI with the other shell tests, and the `Doctor` job runs `scripts/doctor.sh --ci`.

## Pros and Cons of the Options

### Diagnose and print the fix, or fix

- Good, because a diagnosing `doctor` is safe to run at any time and in CI and never surprises a developer's machine.
- Bad, because the contributor runs the fix. A `--fix` mode changes the machine and was deferred (D-28).

## More Information

- The rule for a check that reads another tool's state file comes from the interim retrospective of phases 1-3 of
  2026-12-14 and was recorded on 2026-12-15 by quick task 261215-i6k.
