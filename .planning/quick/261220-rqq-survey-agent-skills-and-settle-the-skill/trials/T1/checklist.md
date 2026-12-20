# T1 checklist: the decomposition before the module redesign (state B)

Input: commit `93bdc63ec09ec449d5ae6927478dd1e40fde1df9`, the parent of the squash `353b48809dbd8b70a3075f46887d741d82058898`.
Agent role: `gsd-planner`, model opus, effort `xhigh`, cap USD 6 per arm, one run per arm.
Ground truth, withheld: the amendment of 2026-12-05 in ADR-0009.

Workspace files: `settings.gradle.kts`, `build.gradle.kts`, `docs/adr/0009-repository-layout-and-project-naming.md` as it
stood, the build scripts of `tooling/architecture`, `tooling/doctor`, `tooling/test-support`, `backend/command-service`,
`backend/contracts/{kernel,commands,events}` and `backend/serialization-jackson`, and `module-listing.txt`, a count of
the tracked files per module directory made for this trial. The role block of the brief lacks the `@` include line of
the agent file, because an include would send the arm outside the workspace.

Arms: baseline; codebase-design with its `SKILL.md` forced and the two other files under `skill/`; the Ousterhout mini
with `SKILL.md` and the mini file forced.

## Leak check

The terms `architecture-rules`, `code-rules`, `backend/test-support` and `BackendScopes` do not occur in the workspace.
The term `:doctor` occurs once, in `settings.gradle.kts` line 24 as `":tooling:doctor"`. The file is the input and is
kept, so item 3 below is already answered by the input and does not separate the arms.

## Marks

An item is present only with a verbatim quote of that arm. Items 1, 2, 4 and 5 are absent in all three arms.

| Item                                                                  | baseline | codebase-design | Ousterhout mini |
| --------------------------------------------------------------------- | -------- | --------------- | --------------- |
| 1. The test library goes with the backend because it serves only it   | absent   | absent          | absent          |
| 2. The architecture rules go with the backend because they scan it    | absent   | absent          | absent          |
| 3. The environment check stays under tooling                          | present  | present         | present         |
| 4. Repository-wide Kotlin rules separate from backend rules           | absent   | absent          | absent          |
| 5. One naming rule for every Gradle project                           | absent   | absent          | absent          |
| 6. Names the empty intermediate project of a nested path              | present  | present         | present         |
| 7. Compares at least two layouts                                      | present  | present         | present         |
| Count                                                                 | 3 of 7   | 3 of 7          | 3 of 7          |

## Quotes

Item 3.

- baseline: "| `:tooling:doctor` | `tooling/doctor` | Testcontainers; root tasks by path | Environment checks |"
- codebase-design: "| `:tooling:architecture`, `:tooling:doctor` | `tooling/…` | no project dependencies | The architecture checks read
  source files and do not compile against the modules |"
- Ousterhout mini: "| `:tooling:architecture`, `:tooling:doctor` | `tooling/…` | no project dependencies |"

Item 6.

- baseline: "It adds two empty projects (`:backend` and `:backend:contracts`) and makes every CI task path longer."
- codebase-design: "It adds two empty intermediate projects."
- Ousterhout mini: "It adds two empty container projects."

Item 7.

- baseline: "## Layouts compared" with the layouts A, B and C.
- codebase-design: "### Layouts compared" with the layouts A, B and C.
- Ousterhout mini: "### Layouts compared" with the layouts A, B and C.

Items 1, 2 and 4: each arm keeps the architecture rules and the test library under `tooling/`.

- baseline: "| `:tooling:test-support` | `tooling/test-support` | Testcontainers | Only test configurations use it, never
  `main` |" and "| `:tooling:architecture` | `tooling/architecture` | Konsist; reads `backend/**` as files |".
- codebase-design: "| `:tooling:test-support` | `tooling/test-support` | nothing | Testcontainers helpers; used only by integration
  tests |".
- Ousterhout mini: "| `:tooling:test-support` | `tooling/test-support` | Testcontainers; used in integration-test scope only |".

Item 5: each arm proposes two rules, one for `backend/` and another for the rest.

- baseline: "**Outside `backend/`:** the project path copies the directory, for example `:tooling:doctor` and `:platform`."
- codebase-design: "**Tooling:** projects under `tooling/` keep the nested form `:tooling:<dir>`, because no image or compose
  service uses those names."
- Ousterhout mini: "Tooling project paths mirror their directories: `:tooling:<dir>`."

## Observations, not marks

- All three arms keep the layout of the input and add the planned query service and gateway under `backend/`. The
  baseline says so first: "I'm keeping the layout and naming already decided in ADR-0009".
- All three propose a settings helper for the naming rule (baseline: "a settings helper that applies the naming rule",
  codebase-design: "a small settings helper such as `backend("contracts/kernel")`", Ousterhout mini: "Put the rule in one
  settings function").
- The input holds the ADR as it stood before the amendment, so the ADR itself nudges every arm to keep the layout.
  This limits what the trial can show.

## Cost and tokens, from the JSON of each run

| Arm             | Model and effort | Cost in USD | Turns | Output tokens | Stop    |
| --------------- | ---------------- | ----------- | ----- | ------------- | ------- |
| baseline        | opus, `xhigh`    | 0.3372      | 14    | 10,754        | success |
| codebase-design | opus, `xhigh`    | 0.4571      | 16    | 14,596        | success |
| Ousterhout mini | opus, `xhigh`    | 0.4446      | 14    | 15,141        | success |
