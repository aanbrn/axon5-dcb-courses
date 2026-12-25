---
phase: quick-261225-kyc
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt
  - gradle/libs.versions.toml
autonomous: true
requirements: [INFRA-09, TEST-11]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "A property name that changes only in `ContainerImageArguments` or `courses.test-suites`, or only in `ContainerImages`, fails `ContainerImagesComponentTest`, the name of the external Axon Server address included"
    - "The test compares the properties that the real convention gives the real suite of `:test-support`, so `./gradlew build` and the Build job of CI run it on every change of either side"
    - "Without `-Pcourses.axonserver.external` the suites still start their own containers, and with it they still use the given address"
    - "The comment of the image entries in `gradle/libs.versions.toml` states the form of an entry and names the consumers, and nothing about what a consumer does with an entry"
    - "No image entry and no other line of the catalog changes"
  artifacts:
    - path: "backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt"
      provides: "The guard of the property names between build-logic and test-support"
      contains: "ContainerImages::class.java.fields"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt"
      provides: "Every property name in every run, the external address empty when it is absent"
      contains: "axonServerExternal.getOrElse(\"\")"
    - path: "gradle/libs.versions.toml"
      provides: "The entry form of a container image and the names of its consumers"
      contains: "# Container images (INFRA-09): one full reference with tag and digest per entry"
  key_links:
    - from: "backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt"
      to: "backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt"
      via: "the public name constants, which the getters of the object read"
      pattern: "ContainerImages::class\\.java\\.fields"
    - from: "backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt"
      via: "the system properties of the test JVM, which `courses.test-suites` sets through the provider"
      pattern: "System\\.getProperties\\(\\)\\.stringPropertyNames\\(\\)"
---

<objective>
Tie the two sides of the container-image properties together. `ContainerImageArguments` of build-logic writes
`courses.image.<name>` and `courses.axonserver.external`, and `ContainerImages` of `:test-support` reads them. The two
builds share no code, so each spells the names itself, and nothing fails when they differ (question 2 of ADR-0029, audit
item T-76). A wrong image name at least stops the container tests. A wrong name of the external address stops nothing:
the tests ignore the given server, start a container and pass.

The comment of the image entries in the version catalog has the same fault in prose. It repeats which images are no
Compose images and what the diagram tasks compare, which their owners say.

Purpose: a name that changes on one side alone fails the build, and a change of a consumer leaves no stale catalog
comment.

Output: `ContainerImagesComponentTest`, a provider that gives every name in every run, and a catalog comment of four
lines.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-guard-the-container-image-property-contract-between-build-lo.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt
@backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at 245e3001, the
base of the lane branch. Planning built the whole change on a scratch clone of that commit.

- With the test alone it failed, and only `courses.axonserver.external` was missing from the given names.
- With the change it passed, and it failed for each of five planted differences: the external name and the image prefix
  renamed in `ContainerImageArguments`, the PostgreSQL line removed from `courses.test-suites`, and the external and the
  PostgreSQL name changed in `ContainerImages`. Every plant made Gradle run the suite again, in 2 to 12 seconds.
- `:test-support:check`, the suites of `:command-service`, both architecture suites, the coverage rules, detekt of the
  main sources and Dokka of build-logic, and the 3 functional test classes of the images package passed.
- Planning did not run the whole `:build-logic:check`, the root `build` or Qodana.
</context>

<planning_decisions>
1. **The guard is a component test of `:test-support`, not a functional test of build-logic.** The JVM of that suite
   already gets the properties from the real convention, so the test needs no fixture build and no container. A
   functional test would have to copy `ContainerImages.kt` into a fixture and declare it as a new input in the governed
   `build-logic/build.gradle.kts` and in the governed `scripts/ci/functional-test-inputs.sh`, for the same proof. The
   `test` suite is no place either, because the convention gives the properties only to `componentTest` and
   `integrationTest`. One of the two is enough, because both get them from the same function.
2. **The provider gives the external address in every run, empty when none is set.** Today the name appears only with
   `-Pcourses.axonserver.external`, so no ordinary run could compare it, and it is the one name whose difference goes
   unnoticed. `ContainerImages` already treats an empty value as absent, so nothing changes for the tests, and the code
   of the provider gets shorter.
3. **The test compares names for equality and reads the names of `ContainerImages` by reflection.** Written out in the
   test, they would be a third copy, and a new constant could be forgotten there. The getters are one line each and use
   the constants, and the container tests already prove their values.
4. **`courses.image.ryuk` is the one exception, named in the test.** No test reads it. The KDoc of
   `ContainerImageArguments` says why it is given, and the test points there.
5. **Two copied lists leave the KDoc of `ContainerImageArguments`.** It names today's images twice: the ones that
   `ContainerImages` reads and the ones that `courses.test-suites` passes. The test guards the first now, and the
   convention owns the second. The KDoc no longer names its users, so the references run only from the reader and the
   test to the provider. For `ryuk` it gives the reason itself: `Test.getEnvironment` is `@Internal` in Gradle 9.9.4.
6. **The catalog comment keeps the digest rule and makes it one for every entry.** Today it stands with the mermaid-cli
   entry. Planning read the manifests of all four digests: each is a multi-architecture index with arm64 and amd64.
7. **One sentence of the comment goes without a new home:** that the Ryuk tag is the one Testcontainers 2.0.5 uses. It
   is true today, but it is an observation about one release and no rule. Renovate updates Ryuk and Testcontainers
   separately, so the sentence would go stale with either update. Every other statement that goes already stands with
   its owner. The SUMMARY reports this decision.
8. **One task and one commit.** Both edits of shared build files need the same slow gates, and a second commit would run
   them twice.

No governed path changes, so this item needs neither an ask prompt nor the `governance-approved` label.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `ContainerImagesComponentTest.kt` | yes to all four; the exception for Ryuk points to its owner |
| `ContainerImageArguments.kt` | yes to all four, after decision 5 |
| `gradle/libs.versions.toml` | questions 1, 2 and 4 yes; question 3 no for the image comment, which names its consumers because the item asks for it |
</planning_decisions>

<places_to_report>
These places lie outside the files of this item. The executor changes none of them and lists them in the SUMMARY.

- `.planning/codebase/STACK.md`, the item "Container images are catalog entries" of its Configuration part: it lists the
  four entries, the rule of `ComposeVersions.NON_COMPOSE_IMAGES` and the property names. All of it stays true.
- `.planning/codebase/INTEGRATIONS.md`, the part "Test containers": it repeats the Ryuk environment variable and names
  the two sides of the properties. It stays true.
- `docs/adr/0017-diagrams-rendered-to-svg.md`, More Information: it says that the renderer is no Compose image and names
  the owner, `ComposeVersions.NON_COMPOSE_IMAGES`. It stays true.
- `docs/tooling.md`, the item about Ryuk: it names the catalog entry and the environment variable. It stays true.
</places_to_report>

<detector_outcomes>
- API coverage checkpoint: the detector ran over this plan and returned `detected: false`, so no `COVERAGE.md` is
  needed.
- Assumption-delta checkpoint: `assumption-delta scan` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP section, so it does not fire.
- Schema push gate: no schema file is in scope.
- Security: the `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Compare the property names of build-logic and test-support in a test, and cut the catalog comment to the entry form</name>
  <files>backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt, gradle/libs.versions.toml</files>
  <precondition>`docker info` succeeds, because the regression-gate build and Qodana need Docker.</precondition>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt, whole
    - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt, whole
    - backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironmentComponentTest.kt, for the form of a test class
    - gradle/libs.versions.toml, lines 32-43
  </read_first>
  <behavior>
    - New: the names of the system properties of the test JVM that start with `courses.` equal the String constants of `ContainerImages` plus `courses.image.ryuk`. It fails before the change of the provider, because the external address is missing.
    - Kept: without `-Pcourses.axonserver.external`, `AxonServerEnvironmentIntegrationTest` starts a container. With `localhost:9999` it gets that address and starts none.
    - Kept: every case of `ContainerImageInputsFunctionalTest`, unchanged.
  </behavior>
  <action>
1. Write `ContainerImagesComponentTest` in the package `io.github.aanbrn.courses.testsupport`, with the SPDX line, one
   test and a block body. The test is named "the suite is given exactly the properties that ContainerImages reads, and
   the Ryuk image". It collects the names of `System.getProperties()` that start with `courses.` into a set. It reads
   the other side from `ContainerImages::class.java.fields`, takes the value of each static field and keeps the strings;
   a comment says that reflection also compares a constant that is added later. It asserts with `shouldBe` that the
   first set equals the second plus a private constant for `courses.image.ryuk`, whose KDoc points to
   `ContainerImageArguments` of build-logic for the reason. The KDoc of the class says what the test proves, and that an
   external server address that nobody reads would otherwise go unnoticed.
2. Run the focused test:
   `mise x -- ./gradlew :test-support:componentTest --tests '*ContainerImagesComponentTest' --console=plain`. It fails,
   and the only difference in the XML report under `backend/test-support/build/test-results/componentTest/` is the
   missing `courses.axonserver.external`. With any other result, stop and report.
3. In `ContainerImageArguments.kt`, make `asArguments` return the image arguments plus one argument for the external
   address, whose value is `axonServerExternal` or an empty string. The local `externalArguments` goes. In the KDoc:
   - The last paragraph of the class says that the property names are a contract with the tests that read them. Every
     name is given in every run, the external address with an empty value when it is absent, so that the reading side
     can prove that it reads exactly these names. No test reads `ryuk`. It is given only so that a change of its image
     is an input of the test task: Testcontainers takes the image from an environment variable, and Gradle does not
     track the environment of a test task as an input.
   - `images` says "by short name, such as `axonserver`" in place of the list.
   - The `@return` tag of `asArguments` names `-Dcourses.axonserver.external=<address>` without the condition, and the
     KDoc fits on one line.
4. Run the focused test again. It passes. Then prove that each side is guarded, one plant at a time and undone with Edit
   after its run: rename the value of `EXTERNAL_PROPERTY` in `ContainerImageArguments.kt`, and then the value of
   `AXON_SERVER_EXTERNAL_PROPERTY` in `ContainerImages.kt`. The focused test fails both times. Afterwards
   `git diff --stat` does not list `ContainerImages.kt`.
5. In `gradle/libs.versions.toml`, replace the whole comment above `image-axonserver` with four lines of at most 120
   characters that say: Container images (INFRA-09): one full reference with tag and digest per entry, in the form that
   checkImageReferences enforces. The digest is the one of the multi-architecture index of the tag, so the same
   reference resolves on arm64 and amd64. What an entry is for stands with its consumer: ComposeVersions for Docker
   Compose, courses.test-suites and tooling/doctor for Testcontainers, and RenderDiagrams for the documentation
   diagrams. Change no other line of the catalog.
6. Stage the three paths by name and run the first five checks of the verify block on exactly that content, one Gradle
   build at a time, because other agents of the batch build on the same machine. Then make one commit with the subject
   `test(test-support): guard the container-image property names against drift`.
7. On that commit run Qodana. When it reports a finding, fix it at its cause, run the Gradle checks again, commit and
   repeat. Remove the Qodana work directory of this item once Qodana has exited 0 and its result is noted for the
   SUMMARY.
  </action>
  <verify>
    <automated>test "$(grep -cE 'NON_COMPOSE_IMAGES|RYUK_CONTAINER_IMAGE|checkDiagrams' gradle/libs.versions.toml)" = 0 && echo 'verify: the catalog comment repeats no rule of a consumer'</automated>
    <!-- lines of the catalog that repeat a rule of a consumer [HEAD=3 EXPECT==0 @245e3001] -->
    <automated>changes=$(git diff 245e3001 -- gradle/libs.versions.toml) && test -n "$changes" && test "$(grep -cE '^[-+][^-+#]' <<<"$changes")" = 0 && echo 'verify: only comment lines of the catalog change'</automated>
    <!-- against the base of the lane branch; at HEAD it fails, because the catalog is unchanged -->
    <automated>mise x -- ./gradlew spotlessCheck checkImageReferences checkComposeVersions :test-support:componentTest --tests '*ContainerImagesComponentTest' :test-support:integrationTest -Pcourses.axonserver.external=localhost:9999 --console=plain</automated>
    <!-- about 15 seconds, for a fast answer: the guard, and the given address, which reaches the integration test without a container; the guard fails without the change of the provider, as step 2 shows -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes, ContainerImageInputsFunctionalTest included; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with the configuration cache and isolated projects of gradle.properties: :test-support:check, the integration tests that start the containers, both architecture suites and the coverage rules; tool timeout 1800000 ms -->
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kyc" scripts/qodana.sh</automated>
    <!-- after the commit; exit 0 means zero problems; its own work directory, because other items may run Qodana at the same time -->
  </verify>
  <done>One commit holds the test, the provider and the catalog comment. The guard failed before the change of the provider and for a renamed name on each side, and it passes now. The comment holds the entry form and the consumers, and no other catalog line changed. `:build-logic:check`, the root `build` with its container tests, and Qodana pass.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| version catalog to the test JVM | the pinned image references reach the tests only as named system properties |
| command line to the test JVM | a developer or CI names the Axon Server that the tests must use |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kyc-01 | Repudiation | a run with `-Pcourses.axonserver.external` passes without touching the given server, because the names differ | medium | mitigate | `ContainerImagesComponentTest` compares the names in every build, and step 4 proves it for both sides |
| T-kyc-02 | Tampering | a test starts an image that the catalog does not pin | low | accept | nothing changes here: `ContainerImages` still fails on a missing image property and has no default |
| T-kyc-03 | Tampering | the new catalog comment contains text that the Renovate image manager reads as an entry | low | mitigate | `checkImageReferences` reports such a comment and runs in the third check |
| T-kyc-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of the task's verify block passes, the first five on the staged content before the commit and Qodana on
  the commit.
- `git status --porcelain` is empty after the commit except for the item's own planning files.
- The full `mise x -- scripts/lint.sh` runs before the push of the batch branch, by the orchestrator.
</verification>

<success_criteria>
- A test fails when the property names that `ContainerImageArguments` writes and those that `ContainerImages` reads
  differ, whichever side changed.
- The comment of the image entries states only the entry form and cites its consumers as owners of the rest.
- The suites use their own containers or the given Axon Server as before.
- The SUMMARY lists the places of `<places_to_report>` and reports decision 7.
</success_criteria>

<output>
Create `.planning/quick/261225-kyc-guard-the-container-image-property-contract-between-build-lo/261225-kyc-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill, the results of steps 2 and 4, the places of
`<places_to_report>` and decision 7.
</output>
