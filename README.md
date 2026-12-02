# Axon 5 DCB Courses

[![REUSE status](https://api.reuse.software/badge/github.com/aanbrn/axon5-dcb-courses)](https://api.reuse.software/info/github.com/aanbrn/axon5-dcb-courses)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/17370/badge)](https://www.bestpractices.dev/projects/17370)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/aanbrn/axon5-dcb-courses/badge)](https://scorecard.dev/viewer/?uri=github.com/aanbrn/axon5-dcb-courses)

Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate and collide on its version, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

This project replaces aggregates with Dynamic Consistency Boundaries (DCB), a technique Sara Pellegrini introduced in her 2023 article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html): each decision guards only the events it depends on, not a whole aggregate. The name says how: the boundary is the set of events a command reads and its save checks, here those of its course and student, not one aggregate's; consistency means the command's rules hold over that set when the save succeeds; dynamic means each command chooses its own set. The name is used beyond this project: [dcb.events](https://dcb.events/) describes the technique and lists libraries implementing it, and this project's framework, Axon Framework 5, the successor of Axon Framework 4, supports it. A subscription reads only the past events of its course or its student, decides, and saves its new event only if no new event about either was stored after it read them. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.

The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.

## Quick start

Clone the repository (`git clone https://github.com/aanbrn/axon5-dcb-courses.git`) and run the steps below in the clone.

1. Install [mise](https://mise.jdx.dev/) and activate it in your shell, so that Node.js, shfmt and taplo are on `PATH` for the formatters. Without activation, prefix commands with `mise x --` (for example `mise x -- ./gradlew build`).
2. Run `mise install` in the repository root to install every pinned tool.
3. Run `lefthook install` once per clone to enable the git hooks.
4. Run `./gradlew build` to build and check the whole multi-project build.

[docs/quick-start.md](docs/quick-start.md) then starts the local runtime (Axon Server and PostgreSQL in Docker Compose), lists its endpoints and shows how to run the tests and stop the runtime again.

The full tool inventory, with the single place where each version is declared, is in [docs/tooling.md](docs/tooling.md).

## Feedback and contributing

- **Bugs and enhancement requests:** open an issue in the [issue tracker](https://github.com/aanbrn/axon5-dcb-courses/issues) after searching the open and closed issues.
- **Vulnerabilities:** report them privately, as the [security policy](.github/SECURITY.md) describes, and never in a public issue or pull request.
- **Contributions:** the [contributing guide](.github/CONTRIBUTING.md) explains how to propose a change and what a pull request must meet before it is merged. Contributions are accepted under the MIT licence of the project.

## Licence

The project is licensed under the [MIT licence](LICENSE) and is [REUSE](https://reuse.software/) compliant: every file carries licence information, either in an SPDX header or in `REUSE.toml`. The Gradle wrapper files keep their Apache-2.0 licence. Run `mise x -- reuse lint` to check compliance.
