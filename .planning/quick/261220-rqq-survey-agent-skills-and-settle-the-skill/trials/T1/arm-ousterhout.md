<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: ousterhout
- Model and effort: opus, xhigh
- Cap: USD 6
- Real cost: USD 0.4446
- Turns: 14
- Duration: 143 s
- Tokens: input 8, cache creation 16878, cache read 33631, output 15141
- Stop: success, error flag False

---

## Recommendation: keep the ADR-0009 layout, add two services, and turn the naming rule into code

I read every module build script except `backend/contracts/queries/build.gradle.kts`. `module-listing.txt` counts that file, but it is not in the workspace. The scripts for `platform/` and `build-logic/` are missing too, so I leave both unchanged.

### Modules and directories

| Project | Directory | Main dependencies |
|---|---|---|
| `:contracts-kernel` | `backend/contracts/kernel` | none |
| `:contracts-commands` | `backend/contracts/commands` | kernel (`api`); annotations as `compileOnly` |
| `:contracts-events` | `backend/contracts/events` | kernel (`api`); annotations as `compileOnly` |
| `:contracts-queries` | `backend/contracts/queries` | kernel |
| `:serialization-jackson` | `backend/serialization-jackson` | kernel (`implementation`), Jackson (`api`) |
| `:command-service` | `backend/command-service` | commands, events, serialization-jackson |
| `:query-service` (new) | `backend/query-service` | events, queries, serialization-jackson |
| `:bff` (new; this is the gateway) | `backend/bff` | commands, queries, serialization-jackson |
| `:tooling:test-support` | `tooling/test-support` | Testcontainers; used in integration-test scope only |
| `:tooling:architecture`, `:tooling:doctor` | `tooling/…` | no project dependencies |

**Dependency direction:**
- Services depend on message kinds, which depend on the kernel.
- Services also depend on serialization, which depends on the kernel.
- No service depends on another service.
- No message kind depends on another kind.
- Contracts depend on nothing except the kernel.
- Tooling appears only in test scopes.

### Why each boundary exists

- **A kernel plus three message kinds.** The compiler enforces the CQRS split: the BFF cannot see events, and the query service cannot see commands. With a single contracts module, only Konsist would enforce that.
- **Contracts separate from serialization.** The wire format is a decision that changes and that every service shares, so one module should own it. That module has one main file but eight golden-file tests. Its depth comes from the knowledge it hides, not its size.
  - Folding it into the kernel would ship Jackson at runtime to every consumer, which D-04 forbids.
  - Folding it into `:command-service` would make the query service depend on a service.
- **One project per deployable.** Each service is one image. If the query service needs something that now lives in `:command-service` (Axon wiring, the test application), move that piece down; container wiring goes into `:tooling:test-support`. Never add a dependency from one service to another. Don't extract a shared module until a second caller actually exists.
- **Tooling stays out of the graph.** It is on no production classpath. One catch: `generateCatalogues` reads `backend/**/src` by path, so the tooling depends on the `backend/` directory, and all backend code must stay under it.

### Naming rule

A backend project is named after its directory path below `backend/`, with `/` replaced by `-`. So `contracts/kernel` becomes `:contracts-kernel` and `query-service` becomes `:query-service`. For services, that name is also the compose service name and the image name (CICD-10). Tooling project paths mirror their directories: `:tooling:<dir>`.

Put the rule in one settings function, for example `backend("contracts/kernel")`, which does both the `include` and the `projectDir`. A new module then costs one line, and the rule can't drift away from the comment that describes it.

### Layouts compared

**A: flat names under `backend/` (chosen).** This is the ADR-0009 layout. Names are unique and qualified, and each service has one name for its directory, compose service and image.

**B: fully nested paths** such as `:backend:contracts:kernel` and `:backend:command-service`. The `backend/` and `backend/contracts/` directories exist, so this avoids the ADR's objection about an intermediate project with no directory, and it needs no `projectDir` lines. I reject it because:
- The leaf names `kernel`, `events`, `commands` and `queries` lose their `contracts-` qualifier in jar, Kover, IDE and test-fixture capability names.
- It adds two empty container projects.
- It renames every project path in the build scripts and in CI task calls.
- All it buys is project paths that mirror directories. The settings function removes A's only real cost, the `projectDir` lines, much more cheaply.

**C: service-owned modules**, with contracts inside each service. I reject it because events feed the query service and commands feed the BFF, so services would have to depend on each other.

### Loose ends

- `:contracts-queries` is already included and aggregated by Kover, but it has no source files. It should be filled during the query-service phase.
- The root Kover list is a third place to edit for every new module. Derive it from the same module list if isolated projects allow that.
- `automation-service` is in the ADR but not planned. Don't create it yet.
