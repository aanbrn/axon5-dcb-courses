<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: codebase-design
- Model and effort: opus, xhigh
- Cap: USD 6
- Real cost: USD 0.4571
- Turns: 16
- Duration: 130 s
- Tokens: input 10, cache creation 19299, cache read 53736, output 14596
- Stop: success, error flag False

---

I recommend keeping the layout from ADR-0009 and adding the planned services to it. The redesign should not move any directory. ADR-0009 was accepted on 2026-11-23 and says the layout is costly to reverse. The `backend/` paths are already used in CI filters, Renovate, REUSE, IDE run configurations and the catalogue generator's input `backend/**/src/**/*.kt` (`tooling/architecture/build.gradle.kts:34`). None of the files I read gives a reason to move.

### Layouts compared

**A. Backend code under `backend/`, short flat project names, contracts split by message kind, one module per service (chosen).** Each service is one deep module. Its unit, component and integration test suites test it through its interface: commands go in, events come out. The Axon and Spring setup code stays private inside the service.

**B. Each service split into ports and adapters** (`:command-service-domain`, `-adapters`, `-app`). Rejected:
- The decision models are `@EventSourced` Spring classes and the handlers are `@Component`s, so a domain module without Spring and Axon would hold almost nothing.
- Each part would have exactly one consumer. Merging the parts back would not push any complexity into callers, so the split adds no value.
- At 27 main files, the command service is too small to split.

**C. Nested project paths that copy the directory tree** (`:backend:contracts:kernel`). Rejected:
- It adds two empty intermediate projects.
- The contracts projects would be named just `kernel`, `events` and `queries`, which tell a reader nothing in jar names or build output.
- Every task path gets longer.
- It reverses an accepted ADR without a new reason.

ADR-0009 also rejected one shared contracts module and modules by domain area (DCB decisions span entities). Nothing has changed that reopens either option.

### Modules and dependency direction

| Project | Directory | Depends on | Why the module boundary is here |
|---|---|---|---|
| `:contracts-kernel` | `backend/contracts/kernel` | nothing | IDs, tag registry, `Rejection`: the types every message shares |
| `:contracts-commands` / `-events` / `-queries` | `backend/contracts/<kind>` | kernel (`api`); Axon and Jackson `compileOnly` | One module per message kind, so each consumer depends only on the kinds it uses. No Axon or Jackson code reaches a consumer at runtime. |
| `:serialization-jackson` | `backend/serialization-jackson` | kernel (`implementation`) | One `CoursesJsonModule` instead of three copies of the kernel's Jackson mapping |
| `:command-service` | `backend/command-service` | commands, events; serialization at runtime | Write side |
| `:query-service` (new) | `backend/query-service` | events, queries; serialization at runtime | Read side; never uses commands |
| `:bff` (new, the gateway) | `backend/bff` | commands, queries; serialization at runtime | Never uses events |
| `:platform` | `platform/` | nothing | Keeps library versions aligned |
| `:tooling:test-support` | `tooling/test-support` | nothing | Testcontainers helpers; used only by integration tests |
| `:tooling:architecture`, `:tooling:doctor` | `tooling/…` | no project dependencies | The architecture checks read source files and do not compile against the modules |

**Direction:**
- Services depend on contracts, and contracts depend on the kernel.
- No contracts module depends on another contracts module, and nothing depends on a service.
- `:serialization-jackson` uses the commands and events only in its tests.

**Not to add yet:**
- **A shared Axon support module.** The `KotlinTagResolver`, the decision-capture decorator and the retry all serve only the command service today. Extract them when a second service needs the same code.
- **`:automation-service`** (events and commands). Add it when a phase needs it.
- **Keep `:contracts-queries`** even though it has no source files yet. `ContractsArchitectureTest` requires exactly four contracts modules.

### Naming rule

- **Backend modules:** every project under `backend/` sits directly under the root project. Its name is its path below `backend/` with `/` replaced by `-` (`contracts/kernel` → `:contracts-kernel`, `query-service` → `:query-service`). A `projectDir` line in `settings.gradle.kts` maps the name to the directory.
- **Services:** the project name, directory, compose service name and image suffix are the same string.
- **Tooling:** projects under `tooling/` keep the nested form `:tooling:<dir>`, because no image or compose service uses those names.
- **The gateway** is called `bff` everywhere. Don't give it a second name.

The naming rule is mechanical, so a small settings helper such as `backend("contracts/kernel")` could replace the hand-written `projectDir` lines, which ADR-0009 lists as a cost. Each new backend module also needs a line in the coverage (`kover`) list in the root `build.gradle.kts`.

The build scripts for `contracts-queries` and `platform` aren't in this directory, so I based their table rows on ADR-0009.
