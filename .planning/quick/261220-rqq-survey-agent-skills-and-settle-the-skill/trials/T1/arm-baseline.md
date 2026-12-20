<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: baseline
- Model and effort: opus, xhigh
- Cap: USD 6
- Real cost: USD 0.3372
- Turns: 14
- Duration: 97 s
- Tokens: input 8, cache creation 14589, cache read 27083, output 10754
- Stop: success, error flag False

---

I'm keeping the layout and naming already decided in ADR-0009 (accepted 2026-11-23, and already set up in `settings.gradle.kts`), with one small change: a settings helper that applies the naming rule. The ADR's condition for revisiting the decision (a Gradle release that makes nested paths workable without intermediate directories) is not met by anything in these files.

## Layouts compared

- **A: the current design.** Directories live under `backend/`, and the Gradle project names are flat, mapped to their directories with `projectDir`.
- **B: project paths copy the directories.** For example `:backend:contracts:kernel` and `:backend:command-service`, with no `projectDir` lines. This is not the option the ADR rejected (`:contracts:kernel`). Here every intermediate project has a real directory, so the ADR's argument about the deprecated missing directory does not apply. Image names would still work, because the last part of `:backend:command-service` is `command-service`. I reject B for other reasons:
  - The contracts projects would be named `kernel`, `commands`, `events` and `queries`. Those generic names would show up as jar names, Kover report rows and IDE modules, and two projects with the same group and name can be confused in dependency resolution.
  - It adds two empty projects (`:backend` and `:backend:contracts`) and makes every CI task path longer.
  - Every `project(":…")` reference and the build-script check in `ContractsArchitectureTest` would need new paths. The directories would not change at all, and they are what CI filters, Renovate and REUSE point to. So B costs work and gains nothing.
- **C: everything flat at the top level, with no `backend/`.** The ADR already rejected this: the contracts would lose their grouping and sit next to `platform/`, `build-logic/` and `tooling/`.

I also reject splitting a service into layer modules (domain, application, adapters). The command service is organised by vertical slices (27 main files). The slice boundaries are package rules that Konsist checks, not Gradle dependencies.

**Choice: A.**

## Modules

| Project | Directory | Depends on | Reason for the boundary |
|---|---|---|---|
| `:contracts-kernel` | `backend/contracts/kernel` | no other project | IDs, tag registry, `Rejection`; the root of the graph |
| `:contracts-commands` | `backend/contracts/commands` | kernel (`api`); Axon and Jackson as `compileOnly` | Write side; must not depend on events (D-02) |
| `:contracts-events` | `backend/contracts/events` | kernel (`api`); Axon as `compileOnly` | The events the system records |
| `:contracts-queries` | `backend/contracts/queries` | kernel (according to the ADR) | Read side; for now only a build script, no source files |
| `:serialization-jackson` | `backend/serialization-jackson` | kernel (`implementation`); Jackson (`api`) | The JSON format doesn't depend on which messages exist; it uses the contracts only in tests |
| `:command-service` | `backend/command-service` | commands, events; serialization-jackson as `compileOnly` + `runtimeOnly`; test-support in `integrationTest` only | Write model |
| `:query-service` (planned) | `backend/query-service` | events, queries, serialization-jackson | Read model; never commands |
| `:bff` (the planned gateway) | `backend/bff` | commands, queries, serialization-jackson | Never events: clients don't see the event stream |
| `:tooling:test-support` | `tooling/test-support` | Testcontainers | Only test configurations use it, never `main` |
| `:tooling:architecture` | `tooling/architecture` | Konsist; reads `backend/**` as files | Not a project dependency, so the rules can't create cycles |
| `:tooling:doctor` | `tooling/doctor` | Testcontainers; root tasks by path | Environment checks |
| `:platform` | `platform/` | (could not read its script) | Version alignment |

`build-logic/` stays an included build that provides the `courses.*` plugins. `automation-service`, listed in the ADR, is added in its own phase.

## Dependency direction

- Dependencies only point toward the kernel: services → contracts or serialization → kernel.
- No service depends on another service, and no contracts module depends on another contracts module except the kernel.
- `tooling` reaches production code only through test configurations (test-support) or by reading files (architecture).
- A contracts module may declare Axon or Jackson only as `compileOnly` or in test scopes (D-04, D-44).

## Naming rule

- **Under `backend/`:** the project name is the directory path below `backend/`, with `/` replaced by `-`. So `contracts/kernel` becomes `:contracts-kernel` and `command-service` becomes `:command-service`. For services, that name is also the compose service name and the image name (CICD-10).
- **Outside `backend/`:** the project path copies the directory, for example `:tooling:doctor` and `:platform`.
- **Change:** write the rule once in a settings helper, for example `backendProject("contracts/kernel")`, which runs `include` and sets `projectDir`. That removes the hand-written `projectDir` line per module, which the ADR lists as a cost.

## Caveats

- The build scripts of `backend/contracts/queries`, `platform/` and `build-logic/` are not in this directory. Their dependencies above come from the ADR, not from the scripts.
- `:contracts-queries` has a build script but no source files. It should stay, because `ContractsArchitectureTest` expects exactly four contracts modules.
- I named the planned gateway `bff`, as the ADR does.
- Each new service also needs a line in the `kover` block of the root `build.gradle.kts`.
