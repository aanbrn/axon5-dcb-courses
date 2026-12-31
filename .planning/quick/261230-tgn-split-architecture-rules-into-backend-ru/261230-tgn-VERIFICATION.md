---
phase: quick-261230-tgn
verified: 2026-12-31T02:22:30Z
status: passed
score: 8/8 must-haves verified
covered_files:
  [
    ".claude/CLAUDE.md",
    ".claude/skills/verify-before-commit/SKILL.md",
    ".github/workflows/dependency-submission.yml",
    ".planning/quick/261230-tgn-split-architecture-rules-into-backend-ru/261230-tgn-PLAN.md",
    ".planning/quick/261230-tgn-split-architecture-rules-into-backend-ru/261230-tgn-SUMMARY.md",
    "backend/backend-rules/build.gradle.kts",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/CommandContractArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/DiagnosticsIsolationArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventModelPageArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventTagValueArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventsPackageArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/GoldenFileArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/IdentifierArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/MessageArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuleTagArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuntimeClasspathArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/AliasProbes.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/IdentifierFactoryProbes.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/JugProbes.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/QualifiedProbes.kt",
    "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/UuidFactoryProbes.kt",
    "backend/catalogues/build.gradle.kts",
    "backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/MarkdownTable.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/PageOrigin.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/RejectionCatalogue.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/Requirements.kt",
    "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/RuleCatalogue.kt",
    "backend/catalogues/src/test/kotlin/io/github/aanbrn/courses/catalogues/MarkdownTableTest.kt",
    "backend/catalogues/src/test/kotlin/io/github/aanbrn/courses/catalogues/RequirementsTest.kt",
    "build.gradle.kts",
    "docs/adr/0009-repository-layout-and-project-naming.md",
    "docs/adr/0010-test-levels-as-jvm-test-suites.md",
    "docs/adr/0025-uuidv7-identifiers-from-one-generator.md",
    "docs/adr/0026-one-narrow-decision-model-per-slice.md",
    "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md",
    "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md",
    "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md",
    "docs/agent-skills-survey.md",
    "docs/tooling.md",
    "docs/upstream/0037-axoniq-testcontainer-compile-scope.md",
    "governance/governed-paths.txt",
    "governance/latin-script-allowlist.txt",
    "gradle/libs.versions.toml",
    "qodana.yaml",
    "settings.gradle.kts",
    "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt",
    "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt",
  ]
covered_digest: "v4:sha256:164d5e567210bc0b68013c08e464246124557186d863d72e48a2f0077843999e"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-tgn: split of `:architecture-rules` Verification Report

**Goal:** split `:architecture-rules` into `:backend-rules` and `:catalogues`, move every rule and test to the module it
belongs to without changing what it checks, and let every live text name the new owner.
**Verified:** 2026-12-31, at 7ee49a4c. The verifier's Gradle run and the truths date from 8fa9edc2; 3129e5b5 changes documents, 7ee49a4c one KDoc line
**Status:** passed; every finding is fixed or dispositioned
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth                                                                  | Status   | Evidence |
| --- | ---------------------------------------------------------------------- | -------- | -------- |
| 1   | The build has both new modules and no old one, and `build` passes       | VERIFIED | `settings.gradle.kts` includes `:backend-rules` and `:catalogues`; `backend/architecture-rules` does not exist. The full build was not repeated here, on the caller's instruction: that half rests on the executor's run at 0fa69f68. HEAD differs from it by `mise.toml`, the summary, the three documents of 3129e5b5 and the KDoc line of 7ee49a4c. |
| 2   | The 198 tests still run and pass: 79, 34 and 85                         | VERIFIED | Result files: 79 tests in 13 classes of `:backend-rules`, 34 of `:catalogues` (21 + 6 + 7), no failure or skip. The 85 of `:code-rules` were not re-run; its sources differ only in two KDoc lines. |
| 3   | The rules find what they found before                                   | VERIFIED | Content diff of all moved sources: package and import lines, three messages with the new path, one KDoc sentence, one test name, `supportModules()`, and the KDoc line that 7ee49a4c adds. No rule body changed. Planted violations were not repeated. |
| 4   | `generateCatalogues` writes the committed pages without a diff          | VERIFIED | The task itself was not run here. Both tests that compare a committed page with the generated one passed, `GenerateCataloguesKt` (the task's `mainClass`) is in `catalogues.jar`, and `docs/catalogues` has no diff since 43885383. |
| 5   | The command service can import a package of neither new module          | VERIFIED | `supportModules()` reads both directories, `SliceArchitectureTest` derives the forbidden packages from it, and `BackendScopeSanityArchitectureTest` asserts files below both. |
| 6   | A forgotten module fails the Qodana exclude list and the class list     | VERIFIED | `courses.governance.gradle.kts` derives the exclude list from `allprojects`. `IdentifierArchitectureTest` compares the backend modules that have `main` Kotlin with the imported ones. |
| 7   | Neither module is in the submitted graph or the aggregated coverage     | VERIFIED | The exclude pattern of `dependency-submission.yml` names both; the `kover(...)` list of the root build names neither. The submitted graph itself is readable only after the merge. |
| 8   | Every live text names the owner; dated records keep the old name        | VERIFIED | The plan's `git grep` returns exactly its six dated texts. No hit in code, build, CI, skills or map. `.planning/STATE.md:164` is the exception that the plan leaves to the orchestrator, see Follow-ups. |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts` passes 6 of 6 and `verify.key-links` 4 of 4. Checked by reading as well: `:backend-rules` imports
`Requirements` and `RuleCatalogue` from `:catalogues`, nothing in `:catalogues` or `:code-rules` imports the other way,
and the three modules that apply `courses.architecture-tests` are `:backend-rules`, `:catalogues` and `:code-rules`.

### Nothing lost

| Compared, 43885383 against HEAD                        | Result |
| ------------------------------------------------------ | ------ |
| Annotated test functions of `backend/` and `tooling/`  | 572 on each side; one renamed (the support modules scope test, which names the new modules) |
| Test source files                                      | Same names; `BackendScopes.kt` is new among them because it left `main` |
| `@Tag` values with their counts                        | Identical |
| `docs/catalogues`, `docs/event-model`                  | No diff |

### The deviation: the self-dependency of the rules suite

VERIFIED. The block in `backend/backend-rules/build.gradle.kts` removes from `architectureTestImplementation` the
project dependencies on the module's own path, and nothing else.

- `:platform` and the other project dependencies have other paths and stay.
- The suite has what it needs: the module has no `main` sources and declares nothing on `implementation`, and
  `courses.kotlin-jvm` adds the platform to every `*Implementation` configuration directly. 79 tests pass.
- It takes effect: the verifier's build ran no `:backend-rules:jar` or `:backend-rules:compileKotlin`, while
  `:catalogues:jar` and `:code-rules:jar` ran. The Qodana results of 08:58 show 0 problems and the module
  `backend-rules.architectureTest` depending on `code-rules.main` and `catalogues.main` only.
- The predicate would also drop `testFixtures(project())`. This cannot happen: `checkTestFixtures` fails a module that
  has fixtures and no `main` code (ADR-0058).

### Behavioral Spot-Checks

| Behavior             | Command | Result | Status |
| -------------------- | ------- | ------ | ------ |
| The two suites pass  | `mise x -- ./gradlew :backend-rules:architectureTest :catalogues:check --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`, 57 tasks, 19 executed, 38 from cache, exit 0 | PASS |

The three test tasks came from the build cache, so this run proves that their inputs equal those of a passing run, not
that the tests executed again. The restored result files date from 08:14 to 08:52 local time, the executor's runs.

Probe execution: none declared. Data-flow trace: not applicable, nothing renders dynamic data.

### Requirements Coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| TEST-11     | SATISFIED | The suites stay separate JVM Test Suites wired into `check`; neither module was in the aggregated coverage before |
| TEST-15     | SATISFIED | Tags and the generated rule catalogue are unchanged |

No debt marker (`TBD`, `FIXME`, `XXX`) and no new `@Suppress` in the added lines.

## Review questions of ADR-0029

Read in full: the two build scripts, `BackendScopes.kt`, the skill and the decision part of ADR-0009. The moved rule
classes and generator files were judged from their diffs and headers. In the large texts where the change is a rename
(the other ADRs, the codebase maps, `.claude/CLAUDE.md`, the lists and configuration), only the changed passages were
judged.

| Artifact                                             | 1   | 2   | 3   | 4   | 5   |
| ---------------------------------------------------- | --- | --- | --- | --- | --- |
| `backend/backend-rules/build.gradle.kts`             | yes | yes | yes | yes | yes |
| `backend/catalogues/build.gradle.kts`                | yes | yes | yes | yes | yes |
| `:backend-rules` rule classes, probes, `BackendScopes` | yes | yes | yes | yes | yes |
| `:catalogues` generator and its unit tests           | yes | yes | yes | yes | yes |
| `:catalogues` with `CatalogueArchitectureTest`       | no (W2, accepted) | yes | yes | no (W2, accepted) | no (W2, accepted) |
| `docs/adr/0009`                                      | yes | yes | yes | yes | yes |
| `docs/tooling.md`                                    | yes | yes | yes | yes | yes |
| Other renamed records, maps, lists, skill            | yes | yes | yes | yes | yes |

Facts for question 5:

- Modules: `backend/` against `tooling/`; ADR-0009 keeps `tooling/` for what serves the whole repository, and both
  modules read the backend only.
- `BackendScopes`: every reader is a class of `:backend-rules`, so it stands with them. `:code-rules` keeps its scopes
  in `main` because a generator and two other suites read them. The move takes it out of the checks that read `main`
  sources only, which the plan states and accepts.
- The self-dependency fix: compared were `courses.test-suites`, which owns the dependencies of the suites and serves
  every module with suites, and the script of the one module that has no `main`. The module script is the narrower place.
- Rules on rejection codes and tags: see W2.

### Anti-Patterns and Findings

Findings at 8fa9edc2, with the line numbers of that commit, and their outcome.

| #  | Where | Finding | Severity | Outcome |
| -- | ----- | ------- | -------- | ------- |
| W1 | `docs/tooling.md:123-126`, `docs/adr/0009-repository-layout-and-project-naming.md:127-129` | This change adds to both texts the full list of what `CatalogueArchitectureTest` rejects (stale page, duplicate or non-kebab code, code without rule or test, unknown tag, complete requirement without test). The KDoc of the test class owns that list, so it now stands three times (question 2). Keep the short phrase "the rules on what the pages list" and name the test class | Warning, introduced by this change | Fixed in 3129e5b5: neither text lists the rules any more. `docs/tooling.md` points at the KDoc of the test class, see I2 |
| W2 | `backend/catalogues/.../CatalogueArchitectureTest.kt` | The class holds two kinds of check: that the pages are current, and rules on contracts and tests (unique kebab-case codes, a code has a test, tags name requirements, completed requirements have tests). The second kind changes with no change of a page, so `:catalogues` has two reasons to change and its name states one. Similar rules stand in `:backend-rules` (`CommandContractArchitectureTest` for rejection tables, `RuleTagArchitectureTest` for tags), which already depends on `:catalogues`, so moving them forms no ring. The plan and ADR-0009 give a reason for the place (same literals and tags as the generator) but record no comparison with `:backend-rules`. The todo words the split as rules against generator | Warning, a judgment: confirm with the author or move; a move changes the counts 79 and 34 | Dispositioned by the orchestrator, no change: the rules stay in `:catalogues`, because they judge exactly the entries that the pages list and read the same literals and tags as the generator, as ADR-0009 says. The review answers stay as found |
| W3 | `docs/adr/0009-repository-layout-and-project-naming.md:113-117` | The list of classes of `:backend-rules` lacks `EventTagValueArchitectureTest` and `RuntimeClasspathArchitectureTest`. The gap predates this change, which rewrote the bullet | Warning, predates the change | Fixed in 3129e5b5: the bullet names two classes as examples and keeps no inventory |
| I1 | `.planning/codebase/STACK.md:94-96` | The Konsist line names `:backend-rules` and `:code-rules` as the modules with `architectureTest` suites; `:catalogues` has one too | Info | Fixed in 3129e5b5: the line names `:catalogues`. The generated line in `.claude/CLAUDE.md` takes the first line of the bullet, which did not change |
| I2 | `docs/tooling.md:123`, KDoc of `CatalogueArchitectureTest` | Found in 3129e5b5: the page says that the KDoc lists the rules on what the pages list. The KDoc has no line for `every rejection code states its rule`, which the removed copies named. The test still enforces the rule and names it. One bullet in the KDoc closes it, and that edit changes a covered file, so this report then reads as stale | Info | Fixed in 7ee49a4c: the KDoc has the line, and it matches the check, which reads the first sentence of the KDoc of each code. The result file of the test class shows 21 tests passed after the edit |

### Human Verification Required

None.

### Follow-ups outside this verification

- `.planning/STATE.md:164` still lists the todo as pending under the old name, with a link to the moved file. The plan
  leaves this row to the orchestrator.
- This verification ran no check on 3129e5b5 or 7ee49a4c. A Kotlin file changed after the last Qodana run, so Qodana
  runs again before the push, then the lint (`verify-before-commit`, section 3).
- After the merge, read the SBOM as the Confirmation of ADR-0045 says.
- Six governed files changed, so the pull request needs the label `governance-approved`.

### Gaps Summary

No gap against the must-haves: the split is in place, no rule, test or tag is lost, and no live text outside the
orchestrator's row names the old module. W1, W3 and I1 are fixed in 3129e5b5. W2 stays as a recorded "no" that the
orchestrator accepts. I2 is fixed in 7ee49a4c.

---

_Verified: 2026-12-31T02:22:30Z_
_Verifier: Claude (gsd-verifier)_
