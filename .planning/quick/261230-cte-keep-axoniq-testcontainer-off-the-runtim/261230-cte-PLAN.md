---
phase: quick-261230-cte
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/build.gradle.kts
  - backend/architecture-rules/build.gradle.kts
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt
  - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - docs/tooling.md
  - .planning/codebase/ARCHITECTURE.md
  - .claude/CLAUDE.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md
files_deleted:
  - .planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md
autonomous: true
requirements: [UPS-01, UPS-02]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "No jar on the runtime classpath of :command-service holds a test library that axoniq-testcontainer brings (axoniq-testcontainer, Testcontainers, duct-tape, docker-java, JNA, JUnit, opentest4j, Hamcrest, Awaitility), so no jar or image built from it can ship one"
    - "The service context starts without the module: CommandServiceComponentTest passes on a classpath that no longer holds it"
    - "The integration tests still get Testcontainers through :test-support and pass against a real Axon Server"
    - "The build fails when one of these libraries reaches the runtime classpath of a backend module that ships, through the Axoniq starter or through any other dependency, and the message names the jars"
    - "The check cannot pass on a classpath that lacks the libraries behind the backend modules: it fails when the configuration resolves the modules alone"
    - "The exclusion carries the marker UPSTREAM: UP-0037 with its reason, and UP-0037 says workaround: true, what removes the exclusion and how to verify that"
    - "ADR-0045 says that test libraries stay out and what checks it, and no longer says that they ship"
    - "The tooling page and the codebase map, and with it .claude/CLAUDE.md, name the new check"
  artifacts:
    - path: "backend/command-service/build.gradle.kts"
      provides: "The exclusion at the dependency on the starter, with its marker"
      contains: "UPSTREAM: UP-0037"
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt"
      provides: "The check on the runtime classpath that ships, and its two controls"
      contains: "class RuntimeClasspathArchitectureTest"
    - path: "backend/architecture-rules/build.gradle.kts"
      provides: "The runtime classpath of the backend modules that ship, handed to the suite"
      contains: "courses.shippedRuntimeClasspath"
    - path: "docs/upstream/0037-axoniq-testcontainer-compile-scope.md"
      provides: "The workaround, its evidence and the way back"
      contains: "workaround: true"
    - path: ".planning/todos/completed/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "backend/architecture-rules/build.gradle.kts"
      to: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt"
      via: "the system property courses.shippedRuntimeClasspath of the architectureTest task"
      pattern: "courses\\.shippedRuntimeClasspath"
    - from: "backend/command-service/build.gradle.kts"
      to: "docs/upstream/0037-axoniq-testcontainer-compile-scope.md"
      via: "the marker, which checkUpstreamRecords compares with the front matter of the record in both directions"
      pattern: "UPSTREAM: UP-0037"
    - from: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      to: "docs/upstream/0037-axoniq-testcontainer-compile-scope.md"
      via: "the bullet Test libraries stay out"
      pattern: "0037-axoniq-testcontainer-compile-scope\\.md"
---

<objective>
The Axoniq Spring Boot starter brings its test module `axoniq-testcontainer` in compile scope (UP-0037). So the runtime
classpath of `:command-service` holds Testcontainers, JUnit and other test libraries, and every jar or image built from
the service would ship them. Exclude the module at the dependency on the starter, add a check that fails when one of
these libraries comes back by any path, and bring UP-0037 and ADR-0045 up to date.

Purpose: the service ships no test library, and a later dependency or a new service cannot bring one back unnoticed.
Output: the exclusion with its marker, `RuntimeClasspathArchitectureTest`, both records, the pages that describe the
checks and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@backend/command-service/build.gradle.kts
@backend/architecture-rules/build.gradle.kts
@docs/upstream/0037-axoniq-testcontainer-compile-scope.md
@docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@.claude/skills/verify-before-commit/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there. PLAN in a command is the path of
this file, `.planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-PLAN.md`.

Quick task 261230-ctg merges first. It changes other lines of `docs/tooling.md`, `.planning/codebase/ARCHITECTURE.md`,
`.claude/CLAUDE.md` and the work plan note, and the block map has one of its lines as context.

## What was measured

The facts of the table were measured on 2026-12-30 at 91101693. `main` moved to a22f1b52 since. In between, neither the
catalog nor a file that a block changes in Task 1 changed, and in `:command-service` only a comment of
`application.yml` did.

The texts of this plan ran at a22f1b52 with the texts of quick task 261230-ctg on top: the failing and the passing runs
of the check, both tasks with their Gradle commands and text checks, 243 tests of the three suites of `:command-service`
among them, and 18 of the 19 steps of `scripts/lint.sh`. The shell tests of the lint did not run again, because this
plan changes no script. They passed at 91101693. Qodana did not run, because Task 2 runs it once on the final commit.

| Question | Answer |
|---|---|
| Is the defect still there? | Yes. The catalog version 5.4.3 is the newest release, its POM declares the module with `<scope>compile</scope>`, and so does `main` at 1918b744 of 2026-12-29. AxonIQ/axoniq-framework#889 is open with the milestone Release 5.6.0, unchanged since 2026-12-23 |
| Who uses the module at runtime? | Of the 64 classes of `axoniq-spring-boot-autoconfigure`, only `AxonServerTestContainerConnectionDetailsFactory` and its nested class. No condition guards them. They are listed in `META-INF/spring.factories`, and only Spring Boot's `ConnectionDetailsFactories` would load them. No library on the runtime classpath of the service asks for it, and the superclass is in `spring-boot-testcontainers`, which was never on that classpath. No class names JUnit or Awaitility |
| Does the service start without it? | Yes. Started with the service jar and its runtime classpath alone, no suite involved, against Axon Server 2026.2.0 in a container: it connected, registered its command handlers and reported health UP, with the module and without it. The condition evaluation reports of both runs are identical |
| What leaves the runtime classpath? | 20 of 141 jars: `axoniq-testcontainer`, `testcontainers`, three docker-java jars, `jna`, `duct-tape`, six JUnit jars, `opentest4j`, `awaitility`, `hamcrest` and four `commons-*` jars. `gson` stays, because `grpc-core` brings it |
| What happens to the compile classpath? | 20 of 135 jars leave it: the same libraries, with `gson` and `apiguardian-api` and without the two JUnit engines. Until now main code of the service could import JUnit and Testcontainers |
| What happens to the suites? | `test` and `componentTest` lose the Testcontainers part, which they do not use. The classpaths of `integrationTest` stay the same, because `:test-support` declares `axoniq-testcontainer` itself |
| Does the check work? | Red without the exclusion, with fifteen jars named. Green with it. The other five of the 20 jars are no finding: the four `commons-*` jars are general libraries, and the `junit-jupiter` jar holds no package. Red for three other paths: `runtimeOnly` of Awaitility in the service, `runtimeOnly` of Testcontainers in `:serialization-jackson` and `api` of JUnit in `:contracts-events` |
| Can the check pass without having looked? | Not when the libraries are missing. With `isTransitive = false` on the configuration and no exclusion the first version of the check was green. Now it is red and says that the auto-configuration of Spring Boot is missing |
| Is a module covered that a later block adds to the list? | Yes. With `:command-service` declared in a second `dependencies` block at the end of the script and no exclusion, the check is red and names the jars |

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| The exclusion stands at the declaration of the starter | It is next to its cause. It cleans the compile classpath too, so main code cannot be compiled against a library that is missing at runtime. It hides no other path | An exclusion on the configuration `runtimeClasspath` is what the todo words, and it would stop every path at once. It would also hide a second path silently, and leave the compile classpath as it is |
| No component metadata rule in `settings.gradle.kts` | One service uses the starter. The rule would stand in a governed root file, far from the reader of the service | The query service of Phase 4 will need the exclusion again. The check then fails and its message points at the line to repeat, and two uses are the time to compare a shared place |
| The check is an architecture test of `:architecture-rules` | That module already resolves a list of the backend modules and hands it to its suite, and `IdentifierArchitectureTest` fails when a module is missing in the list. A new service is covered with no further edit | `checkTestFixtures` of build-logic inspects configurations too. It decides which module may own a fixture and says nothing about what ships |
| The check reads the packages inside the jars, not the module names | It finds a library under every file name and version, and a repackaged jar with the original packages | A list of module coordinates would be shorter to read. It would miss the next JUnit artifact |
| The check first looks for a package of Spring Boot's auto-configuration | No module declares that library, only the starters bring it, as the starter brings the test libraries. When it is there, the classpath was resolved behind the modules | A comparison with the runtime classpath of the service would be exact. Isolated projects do not let one project read the configurations of another, and a number of jars would change with every update |
| The list of the shipped modules is filled with `addAllLater` | It is read when the classpath is resolved, so the order of the blocks in the script does not matter. It costs a line or two and reads only configurations of its own project, so isolated projects and the configuration cache accept it | `addAll` works for the script as it is. A module in a later block would be missed without a message |
| The SBOM and `checkDependencyLicences` are not used for the check | They cover the runtime classpaths of the suites too, so they hold test libraries by design. The policy entry of `axoniq-testcontainer`, "test scope only", stays needed and becomes true | One more use of an existing report would need no new test. It could not tell what ships from what a suite uses |
| No new test starts the context | `CommandServiceComponentTest` starts it already, and after the exclusion its runtime classpath is without the module | It proves the start only as long as no one adds the module to the suite. `componentTest` has no reason to, and the start with the bare runtime classpath was measured |

## What the todo says, and what is true today

- It names 5.4.1. The catalog has 5.4.3, with the same defect.
- It lists `gson` among the libraries. `gson` stays (the todo already corrects this on 2026-12-22). Awaitility,
  `opentest4j`, `hamcrest` and three more `commons-*` jars are missing in its list.
- It speaks of the runtime classpath only. The libraries are on the compile classpath too.
- It expects class conditions. There are none: the one factory is never loaded in the service, as the table above says.
- It says that the test suites use the module through `:test-support`. Only `integrationTest` does.
- It asks for a test that no Testcontainers or JUnit jar is there. The end state is wider: every test library that the
  module brings, and by any path.
- Step 3, the record and the upstream issue, is done.

## Governed files

None. The module build scripts, the architecture tests, `docs/`, `.planning/` and `.claude/CLAUDE.md` are not in
`governance/governed-paths.txt`, so the pull request needs no `governance-approved` label for this change.

## Owners of the rules

| Rule | Owner |
|---|---|
| Test libraries do not ship and are not in the submitted graph | ADR-0045 |
| Which libraries count as test libraries | `TEST_LIBRARY_PACKAGES` of `RuntimeClasspathArchitectureTest`. Its KDoc and ADR-0045 point there |
| The facts of the defect, the workaround and its removal | UP-0037 |
| The form of the marker, and that it agrees with the record | ADR-0013, checked by `checkUpstreamRecords` |
| Which suite holds which test, and that `:test-support` serves the integration tests | ADR-0010 |
| Which modules belong to the backend list | `IdentifierArchitectureTest` (ADR-0025) |

## Review questions of ADR-0029

1. One purpose: `RuntimeClasspathArchitectureTest` has one rule and its controls. `ClasspathProperty` hands files to the
   suite and replaces a class that did this for one property only. The exclusion has one reason to go, the upstream fix.
2. One owner: see the table above. The list of the backend modules stays in one place, because the new classpath is
   derived from it. The packages of the test libraries stand in one constant. UP-0037 alone names the POM, so the
   sentence of ADR-0045 on the POM of 5.4.1 goes.
3. Links: ADR-0045 links to UP-0037, which names ADR-0045 without a link. The test cites ADR-0045, and the message names
   the build script that shows an exclusion.
4. Names: the class says what it looks at. The configuration and the property say `shippedRuntimeClasspath`.
5. Place, with the facts:
   - The check: compared were `:architecture-rules`, the `test` suite of `:command-service` and build-logic. Every build
     and the CI job `build` run the suite of `:architecture-rules`, whichever module brings the library. A test in
     `:command-service` runs only there and would be copied for the next service. The neighbour with the same mechanism,
     `IdentifierArchitectureTest`, stands in `:architecture-rules`.
   - The exclusion: compared were the declaration, the configuration and `settings.gradle.kts`. Who changes the starter
     passes the declaration. The other markers of the service stand at the code they explain as well.
   - The facts of the defect stand in UP-0037, where the other upstream records keep theirs.

## After the merge, for the orchestrator

- `.planning/STATE.md`: the row of the todo and the row of this quick task.
- Once the submission workflow ran on the merge commit, read the Maven packages of the SBOM as the Confirmation of
  ADR-0045 says. `com.github.docker-java`, `net.java.dev.jna`, `org.awaitility`, `org.junit.jupiter`,
  `org.junit.platform`, `org.testcontainers/testcontainers` and `axoniq-testcontainer` are gone. On 2026-12-30, before
  the change, all of them were there. The nodes `org.junit/junit-bom` and `org.testcontainers/testcontainers-bom` stay,
  because `:platform` imports both BOMs, which hold no code. That is why the Confirmation looks for docker-java.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on this plan and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text or the exact patch. Take it out of this plan instead of typing it:
`awk '/^````$/{p=0} p; /^````[a-z]+ NAME$/{p=1}' "$PLAN"` prints the block NAME. A patch goes into `git apply -`.

### The runtime classpath that ships, handed to the suite

````diff rules-build
diff --git a/backend/architecture-rules/build.gradle.kts b/backend/architecture-rules/build.gradle.kts
index d079a07e..21913bd5 100644
--- a/backend/architecture-rules/build.gradle.kts
+++ b/backend/architecture-rules/build.gradle.kts
@@ -50,24 +50,41 @@ dependencies {
     backendProductionClasses(project(":command-service"))
 }
 
+// The runtime classpath that ships: the jars of the backend modules listed above and of every library that they bring.
+// `:test-support` ships nowhere. `RuntimeClasspathArchitectureTest` looks for test libraries in these jars. The list is
+// read when the classpath is resolved, so a module that a later block adds is in it too.
+val shippedRuntimeClasspath: Configuration =
+    configurations.create("shippedRuntimeClasspath") {
+        isCanBeConsumed = false
+        isCanBeResolved = true
+        attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
+        dependencies.addAllLater(
+            provider { backendProductionClasses.dependencies.filter { it.name != "test-support" } },
+        )
+    }
+
 /**
- * Hands the class directories of the backend production classes to the test JVM as the system property
- * `courses.backendProductionClasses`. Gradle calls it when the test task runs, so the files are resolved then and never
- * at configuration time, and the `@Classpath` input builds the listed modules first and re-runs the rules when a class
- * changes. A plain `systemProperty` would stringify the collection instead of resolving it.
+ * Hands [files] to the test JVM as the system property [property]. Gradle calls it when the test task runs, so the
+ * files are resolved then and never at configuration time, and the `@Classpath` input builds the listed modules first
+ * and re-runs the rules when a class or a library changes. A plain `systemProperty` would stringify the collection
+ * instead of resolving it.
  */
-class BackendProductionClasses(@get:Classpath val classes: FileCollection) : CommandLineArgumentProvider {
-    override fun asArguments(): List<String> =
-        listOf("-Dcourses.backendProductionClasses=" + classes.files.joinToString(File.pathSeparator))
+class ClasspathProperty(@get:Input val property: String, @get:Classpath val files: FileCollection) :
+    CommandLineArgumentProvider {
+    override fun asArguments(): List<String> = listOf("-D$property=" + files.files.joinToString(File.pathSeparator))
 }
 
 tasks.named<Test>("architectureTest") {
     description =
-        "Runs the Konsist rules over the sources of the repository and the ArchUnit identifier rules over the " +
-            "compiled backend production classes."
+        "Runs the Konsist rules over the sources of the repository, the ArchUnit identifier rules over the " +
+            "compiled backend production classes and the test library rule over the runtime classpath that ships."
     jvmArgumentProviders.add(
-        BackendProductionClasses(files(backendProductionClasses, sourceSets.main.get().output.classesDirs)),
+        ClasspathProperty(
+            "courses.backendProductionClasses",
+            files(backendProductionClasses, sourceSets.main.get().output.classesDirs),
+        ),
     )
+    jvmArgumentProviders.add(ClasspathProperty("courses.shippedRuntimeClasspath", shippedRuntimeClasspath))
 }
 
 // The catalogues (D-17, D-34, TEST-15) are Markdown pages that the generator in `main` derives from the Kotlin sources
````

### The check: backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt

````kotlin rule-test
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.io.File
import java.util.jar.JarFile
import org.awaitility.Awaitility
import org.junit.jupiter.api.Test

/**
 * No test library ships with the backend (ADR-0045): no jar on the runtime classpath of the modules that ship holds one
 * of the packages in `TEST_LIBRARY_PACKAGES`, whichever dependency brings it.
 *
 * The build script of this module resolves that classpath from its list of the backend modules and hands the jars to
 * the suite. `IdentifierArchitectureTest` fails when a backend module is missing from the list, so a new service is
 * covered too. The rule reads the packages inside the jars, so it finds a library under any file name. It first looks
 * for the auto-configuration of Spring Boot, because a classpath without the libraries behind the modules would pass.
 */
class RuntimeClasspathArchitectureTest {
    @Test
    fun `no jar on the runtime classpath that ships holds a test library`() {
        val shipped =
            checkNotNull(System.getProperty(CLASSPATH_PROPERTY)) {
                    "the system property $CLASSPATH_PROPERTY is not set: the runtime classpath that ships comes from " +
                        "backend/architecture-rules/build.gradle.kts"
                }
                .split(File.pathSeparator)
                .filter { it.isNotBlank() }
                .map { File(it) }

        withClue(
            "the runtime classpath that ships lacks the auto-configuration of Spring Boot, which only the starters " +
                "bring: backend/architecture-rules/build.gradle.kts no longer resolves every library",
        ) {
            jarsWith(listOf(STARTER_PACKAGE), shipped).shouldNotBeEmpty()
        }
        withClue(
            "a test library would ship with a service: `./gradlew :<module>:dependencyInsight --configuration " +
                "runtimeClasspath --dependency <name>` shows what brings it, and " +
                "backend/command-service/build.gradle.kts shows how to exclude it",
        ) {
            jarsWith(TEST_LIBRARY_PACKAGES, shipped) shouldBe emptyList()
        }
    }

    @Test
    fun `the jars of JUnit and Awaitility are reported, and the jar of the Kotlin standard library is not`() {
        val junit = jarOf(Test::class.java)
        val awaitility = jarOf(Awaitility::class.java)
        val kotlin = jarOf(Unit::class.java)

        jarsWith(TEST_LIBRARY_PACKAGES, listOf(junit, awaitility, kotlin)) shouldBe
            listOf(awaitility.name, junit.name).sorted()
    }

    /** The names of [jars] that hold a class or a resource of one of [packages], sorted. */
    private fun jarsWith(packages: List<String>, jars: List<File>): List<String> =
        jars
            .filter { jar ->
                JarFile(jar).use { file ->
                    file.entries().asSequence().any { entry -> packages.any(entry.name::startsWith) }
                }
            }
            .map { it.name }
            .sorted()

    private fun jarOf(type: Class<*>): File = File(type.protectionDomain.codeSource.location.toURI())

    private companion object {
        const val CLASSPATH_PROPERTY = "courses.shippedRuntimeClasspath"

        /** A package of a library that no backend module declares: it arrives only behind a starter. */
        const val STARTER_PACKAGE = "org/springframework/boot/autoconfigure/"

        /** The packages of the test libraries, as the entries of a jar spell them. */
        val TEST_LIBRARY_PACKAGES: List<String> =
            listOf(
                "io/axoniq/framework/testcontainer/",
                "org/testcontainers/",
                "org/rnorth/",
                "com/github/dockerjava/",
                "com/sun/jna/",
                "org/junit/",
                "org/opentest4j/",
                "org/hamcrest/",
                "org/awaitility/",
            )
    }
}
````

### The exclusion

````diff service-build
diff --git a/backend/command-service/build.gradle.kts b/backend/command-service/build.gradle.kts
index 37c0afd2..e8dae08e 100644
--- a/backend/command-service/build.gradle.kts
+++ b/backend/command-service/build.gradle.kts
@@ -16,7 +16,12 @@ dependencies {
     implementation(libs.axon.eventsourcing)
     // The decision models are `@EventSourced` Spring stereotypes, and the starter configures Axon for the Spring Boot
     // application of the service.
-    implementation(libs.axoniq.spring.boot.starter)
+    implementation(libs.axoniq.spring.boot.starter) {
+        // UPSTREAM: UP-0037 The starter brings `axoniq-testcontainer`, and with it Testcontainers, JUnit and
+        // Awaitility, in compile scope. Without the exclusion they would ship with the service. The integration tests
+        // get Testcontainers through `:test-support`.
+        exclude(group = "io.axoniq.framework", module = "axoniq-testcontainer")
+    }
     // The handlers of the slices are `@Component`s; the starter exposes Spring to its consumers at runtime only.
     implementation(libs.spring.context)
     // The settings of the service are `@ConfigurationProperties` classes; the starter exposes Spring Boot at runtime
````

### UP-0037

````diff up-0037
diff --git a/docs/upstream/0037-axoniq-testcontainer-compile-scope.md b/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
index 0fb35d38..3b760a35 100644
--- a/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
+++ b/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
@@ -3,10 +3,10 @@ id: "UP-0037"
 product: "axon"
 product-version: "5.4.3"
 status: "reported"
-workaround: false
+workaround: true
 upstream: ["https://github.com/AxonIQ/axoniq-framework/issues/889"]
 reported: "2026-12-22"
-updated: "2026-12-23"
+updated: "2026-12-30"
 ---
 
 # UP-0037: `axoniq-spring-boot-autoconfigure` declares `axoniq-testcontainer` in compile scope, so test libraries ship in the application jar
@@ -18,17 +18,16 @@ compile scope without `optional`. So Testcontainers with docker-java and JNA, th
 Awaitility reach the runtime classpath of every application that uses the starter, and `bootJar` packages them into the
 application jar, although only tests use them.
 
-The impact on this repository, read on 2026-12-22 at 01:44Z from
+The impact on this repository before the workaround, read on 2026-12-22 at 01:44Z from
 `./gradlew :command-service:dependencies --configuration runtimeClasspath`:
 
-- The runtime classpath of `:command-service` lists `io.axoniq.framework:axoniq-testcontainer:5.4.3`,
+- The runtime classpath of `:command-service` listed `io.axoniq.framework:axoniq-testcontainer:5.4.3`,
   `org.testcontainers:testcontainers:2.0.5`, the JUnit Jupiter and Platform jars at 6.1.3 (requested at 6.0.3 and aligned
-  by the JUnit BOM of `:platform`) and `org.awaitility:awaitility:4.3.0`. `com.google.code.gson:gson` 2.14.0 is there on
-  two paths. The catalog key `axon` is `5.4.3` and also versions the Axoniq BOM, so it is the product key of this
+  by the JUnit BOM of `:platform`) and `org.awaitility:awaitility:4.3.0`. `com.google.code.gson:gson` 2.14.0 was there
+  on two paths. The catalog key `axon` is `5.4.3` and also versions the Axoniq BOM, so it is the product key of this
   record.
-- An image built from the service would ship all of them.
-- The dependency graph that the repository submits to GitHub, and its vulnerability alerts, carry them, as ADR-0045
-  (bullet "Test libraries that ship today") records.
+- An image built from the service would have shipped all of them.
+- The dependency graph that the repository submits to GitHub, and its vulnerability alerts (ADR-0045), carried them.
 
 ## Minimal reproduction
 
@@ -66,22 +65,33 @@ uses `AxonServerContainer` in its tests without declaring `axoniq-testcontainer`
 
 ## Workaround
 
-None in code yet, and no file carries a marker. The todo
-`.planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md` plans the exclusion from the
-runtime classpath of `:command-service`, not from its test suites, with its marker. By ADR-0013 (Markers), this record
-then gets `workaround: true`.
+`:command-service` excludes `axoniq-testcontainer` from its dependency on the starter. That keeps the test libraries off
+its runtime classpath and off its compile classpath, so main code cannot be compiled against a library that is missing
+at runtime. An exclusion on the runtime classpath alone would leave that gap. The integration tests get Testcontainers
+through `:test-support`, which declares `axoniq-testcontainer` itself.
+
+- `backend/command-service/build.gradle.kts`: the exclusion, with the marker.
+
+The service runs without the module. In `axoniq-spring-boot-autoconfigure` 5.4.3 only
+`AxonServerTestContainerConnectionDetailsFactory` and its nested class name `AxonServerContainer`. Their superclasses
+are in `spring-boot-testcontainers`, which was not on the runtime classpath before the exclusion either, and no library
+there asks Spring Boot's `ConnectionDetailsFactories` for a factory. On 2026-12-30 the service started with the jars of
+its runtime classpath alone against Axon Server 2026.2.0, with the module and without it, and the condition evaluation
+report of Spring Boot was the same line for line.
+
+`RuntimeClasspathArchitectureTest` fails when one of these libraries is on the runtime classpath of a backend module
+that ships, by this path or by another.
 
 ## Removal criteria
 
 An Axoniq Framework release whose `axoniq-spring-boot-autoconfigure` POM declares `axoniq-testcontainer` as optional,
-with test scope, or not at all. The POM at its release tag shows it. Until the exclusion lands there is nothing to
-remove.
+with test scope, or not at all. The POM at its release tag shows it.
 
 ## How to verify removal
 
 On that release, remove the exclusion and its marker and run
-`./gradlew :command-service:dependencies --configuration runtimeClasspath`: the runtime classpath of `:command-service`
-lists no `axoniq-testcontainer`, `testcontainers`, `junit-jupiter` or `awaitility`.
+`./gradlew :architecture-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest'`. It passes when the starter
+brings none of the test libraries any more. On 5.4.3 without the exclusion it fails and names the jars.
 
 ## Prior reports
 
@@ -203,11 +213,15 @@ State read on 2026-12-22 at 01:44Z: open, no label, no comment. It awaits Axoniq
 
 The comment asks no question, makes no request and leaves no decision to the author, so by ADR-0030 (Answers to
 maintainer responses) it needs no answer, and a thank-you without content is not posted. The defect is accepted for a
-release, not fixed: the record stays `reported`, and the Removal criteria and the exclusion that the Workaround section
-plans are unchanged.
+release, not fixed: the record stays `reported`, and the Removal criteria are unchanged.
 
 State at 2026-12-23T09:24Z: open, type Enhancement, label `Priority 2: Should`, milestone `Release 5.6.0`, due on
 2027-04-15.
 
+State read on 2026-12-30: the same, with no new comment and no linked pull request. 5.4.3 is the newest release, and
+`main` at
+[`1918b744`](https://github.com/AxonIQ/axoniq-framework/blob/1918b744df057e23691fa4284a13decc612e5c31/dependency-injection/spring/spring-boot-autoconfigure/pom.xml#L246-L251)
+still declares the module in compile scope (lines 246 to 251).
+
 Next step: wait for an Axoniq Framework release whose `axoniq-spring-boot-autoconfigure` POM meets the Removal criteria;
-until then the exclusion that the Workaround section plans goes ahead.
+until then the exclusion stays.
````

### ADR-0045

````diff adr-0045
diff --git a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
index defe2ba6..7d30f61a 100644
--- a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
+++ b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@@ -92,12 +92,10 @@ Ten rules follow.
   module only adds alerts. The graph reports what ships, so it is filtered no further by group or artifact. Each
   submitted graph is a snapshot with a job key: the workflow name with the id of the `generate` job, so a rename of
   either changes it. The workflow also runs for pull requests, which ADR-0057 decides.
-- **Test libraries that ship today.** Testcontainers, JUnit, Awaitility and their dependencies are on the
-  runtime classpath of `:command-service`, and in no project as a direct dependency. They arrive only through
-  `io.axoniq.framework:axoniq-testcontainer`, which the Axoniq auto-configuration declares in compile scope. Their
-  alerts are real while they ship and are handled like any other. A planned separate change keeps `axoniq-testcontainer`
-  off the runtime classpath of the service, as a workaround of an upstream defect with its own upstream record. Then
-  these packages leave the graph and the workflow needs no edit.
+- **Test libraries stay out.** No test library is on the runtime classpath of a product project, so none ships and none
+  raises an alert. The Axoniq auto-configuration would bring Testcontainers and others to `:command-service`, because it
+  declares `io.axoniq.framework:axoniq-testcontainer` in compile scope. The build script of the service excludes that
+  module, as the workaround of [UP-0037](../upstream/0037-axoniq-testcontainer-compile-scope.md).
 - **Two jobs.** The action runs Gradle with the environment it inherits, and that environment holds the `github-token`
   input ([`execution/gradle.ts`](https://github.com/gradle/actions/blob/8da46b539cd8fe6ab27ca75128919a18d757604c/sources/src/execution/gradle.ts)).
   A single job with `contents: write` would hand a write token to every plugin, build script and dependency that the
@@ -143,8 +141,6 @@ Ten rules follow.
 - Bad, because the excluded dependencies get no alert.
 - Bad, because a constraint stays until someone removes it, and until then Renovate keeps moving it, so it can hold the
   library above the version that the library that brings it requests.
-- Bad, because the test libraries that ship today raise alerts for code that should not ship, until the planned
-  exclusion lands.
 - Bad, because the `generate` job runs Gradle without isolated projects, and downloads the graph plugin without checksum
   verification until Gradle dependency verification lands (Phase 6). It holds a read-only token, so the plugin can at
   worst falsify the graph of one run.
@@ -162,8 +158,11 @@ Ten rules follow.
 - After the merge of the workflow, and again after a change of the workflow, of its filters or of the major version of
   the action, the SBOM lists Maven packages. This command prints a number above zero, and the list holds
   `pkg:maven/org.springframework.boot/spring-boot@` and `pkg:maven/org.axonframework/axon-messaging@`, and no
-  `com.lemonappdev`, `dev.detekt` or `com.diffplug` package:
+  `com.lemonappdev`, `dev.detekt`, `com.diffplug` or `com.github.docker-java` package:
   `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/"))] | length'`.
+- `RuntimeClasspathArchitectureTest` of `:architecture-rules` reads the jars on the runtime classpath of the product
+  projects and fails when one holds a test library, whichever dependency brings it. Its list of packages says which
+  libraries count.
 - For each constraint of the rule on transitive dependencies,
   `dependencyInsight --dependency <group>:<name> --configuration runtimeClasspath` of every project that resolves the
   library shows the constrained version. After the merge, the alert closes once the next run of the submission workflow
@@ -181,19 +180,16 @@ Ten rules follow.
   dependency of the Gradle version. No package of Konsist, detekt, Spotless, Dokka, Kover or CycloneDX appeared, and no
   Kotest package other than the `kotest-bom` platform node. 14 test-library packages appeared, all reachable from
   `axoniq-testcontainer` and none direct.
-- The Axoniq path is the POM of
-  [`axoniq-spring-boot-autoconfigure` 5.4.1](https://repo1.maven.org/maven2/io/axoniq/framework/axoniq-spring-boot-autoconfigure/5.4.1/axoniq-spring-boot-autoconfigure-5.4.1.pom),
-  which declares `axoniq-testcontainer` with scope `compile` and no `optional` flag.
 - GitHub's automatic dependency submission supports Gradle since 2025-05. It runs a workflow that GitHub manages, which
   takes no `env:` block and no filter
   ([documentation](https://docs.github.com/en/code-security/reference/supply-chain-security/automatic-dependency-submission)),
   so it cannot keep build code away from a write token or select the runtime classpaths.
 - `gradle/actions/dependency-submission` uses the commit that the `setup-gradle` and wrapper validation pins use.
   Renovate moves all three together after the cooldown.
-- Revisit when the planned exclusion of `axoniq-testcontainer` lands, when scanning that fails a build lands (CICD-05),
-  when the build holds release secrets (signed releases, Phase 12) and its classpaths then matter, when the action stops
-  passing its environment to Gradle, when GitHub's automatic submission gains filters and an action that can be pinned, or when
-  Renovate's malicious-package detection leaves experimental or works without `osvVulnerabilityAlerts`.
+- Revisit when scanning that fails a build lands (CICD-05), when the build holds release secrets (signed releases,
+  Phase 12) and its classpaths then matter, when the action stops passing its environment to Gradle, when GitHub's
+  automatic submission gains filters and an action that can be pinned, or when Renovate's malicious-package detection
+  leaves experimental or works without `osvVulnerabilityAlerts`.
 - The first alert on a transitive dependency, quick task 261217-cas: alert #1, GHSA-xxph-c9ww-hj94 (CVE-2026-102554,
   severity high), is raised on `com.google.guava:guava` in the range `>= 4.0, <= 33.7.1-jre`, and 33.7.2-android is the
   first patched version. Deserializing Guava's `CompactHashMap`, `CompactHashSet` or `MapMakerInternalMap` can allocate
@@ -214,3 +210,7 @@ Ten rules follow.
   ADR-0057, which supersedes that part of this record. They change with the review action and with pull requests from
   forks, and the alerts do not (ADR-0029, rule 1). Two texts that were out of date are corrected: the consequence on the
   test libraries counted the rules wrongly, and More Information named an old version of the action.
+- Updated on 2026-12-30 (quick task 261230-cte): `:command-service` excludes `axoniq-testcontainer`, as this record had
+  announced, so the test libraries that it brings neither ship nor raise alerts. The bullet "Test libraries that ship
+  today" became "Test libraries stay out", its consequence and its revisit criterion are gone, and a check guards the
+  rule. More Information no longer names the POM that declares the module, because UP-0037 does.
````

### Unit G7 of the work plan

````diff unit-g7
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index 80ad5526..cb5a12e3 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -536,10 +536,12 @@ UP-0037 (`docs/upstream/0037-axoniq-testcontainer-compile-scope.md`)
   the reviews of `independent-reviews`; publish only after the author's approval, then wait.
 - Files: the new record under `docs/upstream/`. Depends on: nothing. Size M. No label. ~0.6M.
 
-**G7. Quick: Keep axoniq-testcontainer off the runtime classpath** — `backend/command-service/build.gradle.kts`
-(exclusion with `UPSTREAM:` marker), a classpath/context test, ADR-0045 (split in F5) note. The record is G7a's, UP-0037
-(`docs/upstream/0037-axoniq-testcontainer-compile-scope.md`), and G7 sets `workaround: true` in it when it adds the
-marker. Depends on G7a, F5. Size M, major. Label if build scripts outside module are touched. Qodana. ~0.6M.
+**G7. Quick: Keep axoniq-testcontainer off the runtime classpath** — done on 2026-12-30: quick task 261230-cte excluded
+the module from the starter dependency of `:command-service`, and `RuntimeClasspathArchitectureTest` fails when a test
+library returns to the runtime classpath of a backend module that ships. UP-0037 says what removes the exclusion.
+
+- `backend/command-service/build.gradle.kts` (exclusion with `UPSTREAM:` marker), a classpath test, ADR-0045, UP-0037.
+  Depends on G7a, F5. Size M, major. No label. Qodana. ~0.6M.
 
 **G8. Quick (2 todos):** — done on 2026-12-29: quick task 261229-asq renamed the results, the rejection tables and the
 slice packages, and proved on a real Axon Server that the stored and sent names stay as they were.
````

### The tooling page and the map

````diff map
diff --git a/.planning/codebase/ARCHITECTURE.md b/.planning/codebase/ARCHITECTURE.md
index e3a709b9..8a899104 100644
--- a/.planning/codebase/ARCHITECTURE.md
+++ b/.planning/codebase/ARCHITECTURE.md
@@ -259,7 +259,7 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 - **A `DecisionRecorder` is mandatory:** `RecorderGuard` resolves it at `Phase.EXTERNAL_CONNECTIONS`, so a missing recorder stops startup.
 - **New state-changing commands must be added to `STATE_CHANGING_COMMANDS`** (`idempotency/StateChangingCommands.kt`). `StateChangingCommandsTest` fails when one is missing.
 - **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
-- **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
+- **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `RuntimeClasspathArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
 
 ## Anti-Patterns
 
diff --git a/docs/tooling.md b/docs/tooling.md
index b4a315e1..aa0f424a 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -122,9 +122,11 @@ backend, among them `ContractsArchitectureTest` (no framework logic in the contr
 (`tooling/code-rules`) holds the repository-wide hygiene rules, among them `TestNamingArchitectureTest` (test suffix per
 suite, block-bodied tests), `ContainerImageArchitectureTest` (no image literals) and `ScopeSanityArchitectureTest`
 (every rule sees the modules it must); `BackendScopeSanityArchitectureTest` does the same for the backend scopes. The
-scanned files are declared task inputs. `IdentifierArchitectureTest` is the exception to the Konsist reading: it reads
-the compiled `main` classes of the backend modules with ArchUnit, so the suite of `:architecture-rules` builds those
-modules first ([ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md)).
+scanned files are declared task inputs. Two rules read compiled code instead, so the suite of
+`:architecture-rules` builds the backend modules first. `IdentifierArchitectureTest` reads their `main` classes with
+ArchUnit ([ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md)), and `RuntimeClasspathArchitectureTest` looks
+for test libraries in the jars that ship
+([ADR-0045](adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)).
 
 detekt runs from `check` with type resolution. Every Kotlin compilation of a module has its own task, `detekt` followed
 by the compilation name (for example `detektMain`, `detektTest`, `detektComponentTest`, and `detektFunctionalTest` in
````

### The outcome of the todo

````markdown outcome
## Outcome

Closed in quick task 261230-cte on 2026-12-30.

- Step 1: the auto-configuration 5.4.3 names classes of the module in one factory for Spring Boot's Testcontainers
  support, which the service does not have. The service started without the module, against a real Axon Server too.
- Step 2: the exclusion stands at the dependency on the starter in `backend/command-service/build.gradle.kts`, so the
  compile classpath of the service lost the module as well. The unit and component suites run without it, and
  `CommandServiceComponentTest` proves that the context starts. The integration tests get it through `:test-support`.
- `RuntimeClasspathArchitectureTest` reads the jars on the runtime classpath of every backend module that ships and
  fails when one holds one of these test libraries, whichever dependency brings it.
- Step 4: ADR-0045 says that test libraries stay out, and UP-0037 has `workaround: true` with the way back.
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: The service ships no test library, and the build fails when one comes back</name>
  <files>backend/architecture-rules/build.gradle.kts, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt, backend/command-service/build.gradle.kts, docs/upstream/0037-axoniq-testcontainer-compile-scope.md</files>
  <read_first>backend/architecture-rules/build.gradle.kts; backend/command-service/build.gradle.kts; backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt, the KDoc and the reading of its system property; docs/upstream/0037-axoniq-testcontainer-compile-scope.md in full; docs/adr/0013-upstream-records-and-workaround-markers.md, the section on markers</read_first>
  <precondition>The facts and the texts of this plan still hold when each of these commands exits 0. `grep -qx 'axon = "5.4.3"' gradle/libs.versions.toml`: the Axoniq version is the measured one. `test -f docs/adr/0058-test-fixtures-hold-only-test-helpers.md`: quick task 261230-ctg is merged. `PLAN=.planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-PLAN.md; for block in rules-build service-build up-0037 adr-0045; do awk -v name="$block" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN" | git apply --check - || exit 1; done`: the build scripts and the records are as the blocks expect them. `docker info`: the integration tests can start Axon Server.</precondition>
  <action>
    Start with the failing check. Apply the block rules-build with `git apply -` and create the test from the block
    rule-test. Run the first verify command. It must fail in the test on the runtime classpath that ships. The
    console shows only the place of the failure. The test report,
    `backend/architecture-rules/build/test-results/architectureTest/TEST-*RuntimeClasspathArchitectureTest.xml`, must
    name fifteen jars: awaitility, axoniq-testcontainer, docker-java-api, docker-java-transport,
    docker-java-transport-zerodep, duct-tape, hamcrest, jna, junit-jupiter-api, junit-jupiter-engine,
    junit-jupiter-params, junit-platform-commons, junit-platform-engine, opentest4j and testcontainers. The other test
    must pass. Keep the message for the summary before the next run overwrites the report. When the check passes at this
    point or names other jars, stop and report.

    Before you go on, prove the control of the check once: add the line `isTransitive = false` to the configuration
    `shippedRuntimeClasspath`, run the command again and see it fail with the message that the auto-configuration of
    Spring Boot is missing. Remove the line. Keep this message for the summary too.

    Apply the block service-build and run the same command again. Now it passes.

    Apply the block up-0037. It belongs to the same commit as the marker, because `checkUpstreamRecords` compares both
    and fails on either one alone.

    When a patch is refused, stop and report instead of editing by hand.

    Run the other verify commands on the content you commit, then commit the four files as
    `fix(command-service): keep the test libraries of the Axoniq starter off the runtime classpath`, with the trailer
    that the attribution reminder of your own session gives.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest' --console=plain</automated>
    <automated>PLAN=.planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-PLAN.md; for block in rules-build service-build up-0037; do awk -v name="$block" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN" | git apply -R --check - || exit 1; done; awk '/^````$/{p=0} p; /^````[a-z]+ rule-test$/{p=1}' "$PLAN" | diff - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt # the texts are as the plan writes them</automated>
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkUpstreamRecords spotlessCheck --console=plain</automated>
  </verify>
  <done>The check was red without the exclusion and on a classpath without libraries, and it is green with the
  exclusion. `CommandServiceComponentTest` starts the context without the module, the integration tests pass against
  Axon Server, the identifier rules still read their classes, and the marker agrees with UP-0037.</done>
</task>

<task type="auto">
  <name>Task 2: ADR-0045 and the pages that describe the checks say what is true, the todo is closed, and every gate passes</name>
  <files>docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md, docs/tooling.md, .planning/codebase/ARCHITECTURE.md, .claude/CLAUDE.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md</files>
  <read_first>docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md in full; .planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md; unit G7 of the work plan note</read_first>
  <action>
    Apply the block adr-0045 with `git apply -` and read the record once from start to end. It must say nowhere that
    test libraries ship today, except in the dated measurement and the dated notes, and it must still have the ten rules
    it announces.

    Apply the blocks map and unit-g7. When one is refused because another lane changed the file, make the same
    replacements with the Edit tool.

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning one line changed, "Architecture rules fail the build". When another line
    changes, find out why before you commit. Never edit a generated section by hand.

    Close the todo with the GSD verb from the root of the checkout: `node
    /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete
    2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md`. The verb moves the file and writes `completed`
    and `status`; do neither by hand. Append the block outcome to the moved file after an empty line. When the verb
    wrote another date than 2026-12-30, use that date in the outcome and in unit G7. The verb stages nothing, so stage
    the deleted and the new path of the todo. Leave `.planning/STATE.md` alone.

    Commit as `docs(adr): say that test libraries stay out of the service and of its alerts`, with the same trailer.

    Run the verify commands on the clean committed tree, the lint and Qodana with a timeout of 1800000 ms. Qodana runs
    once, because Kotlin and Gradle files changed. Fix a finding at its cause, commit and repeat the command. Push
    nothing: the orchestrator ships the branch.
  </action>
  <verify>
    <automated>PLAN=.planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-PLAN.md; awk '/^````$/{p=0} p; /^````[a-z]+ adr-0045$/{p=1}' "$PLAN" | git apply -R --check - # the record is as the plan writes it</automated>
    <automated>t=2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md; grep -q '^status: completed$' ".planning/todos/completed/$t" && grep -q '^## Outcome$' ".planning/todos/completed/$t" && test ! -e ".planning/todos/pending/$t"</automated>
    <automated>grep -c '^\*\*G7\. .*— done on ' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md # unit G7 marked done [HEAD=0 EXPECT==1]</automated>
    <automated>test "$(grep -l RuntimeClasspathArchitectureTest docs/tooling.md .planning/codebase/ARCHITECTURE.md .claude/CLAUDE.md | wc -l)" -eq 3 # the page, the map and its copy name the check; the lint steps claude-md, link-cycles and link-anchors prove the rest [HEAD=0 EXPECT==3]</automated>
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>ADR-0045 states the rule, its workaround and its check. The tooling page, the map and `.claude/CLAUDE.md` name
  the check. The todo lies in completed with its outcome, unit G7 has the done mark in the form of the other units,
  Qodana reports no problem and the whole lint passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Maven repositories -> the service | Every library on the runtime classpath runs with the rights of the service. This change makes the set smaller |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261230-cte-01 | Elevation of Privilege | A Docker client and native access code (docker-java, JNA) ship in the service, where a flaw in them or a gadget they offer helps an attacker | medium | mitigate | Task 1 excludes the module that brings them, and `RuntimeClasspathArchitectureTest` fails when one returns |
| T-261230-cte-02 | Denial of Service | A class of the excluded module is needed at runtime after all, now or after an upgrade, and the service fails to start | medium | mitigate | `CommandServiceComponentTest` starts the context without the module in every build, and the integration tests run commands against a real Axon Server. The start with the bare runtime classpath was measured |
| T-261230-cte-03 | Repudiation | The check passes because it saw nothing: an empty classpath, one that holds the modules without their libraries, a service missing in the list, or a scan that finds no package | medium | mitigate | The test fails on a missing property, and on a classpath without the auto-configuration of Spring Boot, which arrives only behind a starter. `IdentifierArchitectureTest` fails when a backend module is missing in the list, and the probe test proves on the real jars of JUnit and Awaitility that the scan finds them |
| T-261230-cte-04 | Tampering | Another test library that the list of packages does not name ships | low | accept | The list holds what `axoniq-testcontainer` brings. A library beyond it is a new dependency, which the author sees in the pull request and in the licence check |
| T-261230-cte-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing and adds no dependency |
</threat_model>

<verification>
- The new check fails before the exclusion and names the fifteen jars, fails when the classpath holds the modules
  alone, and passes after the exclusion (Task 1).
- `:command-service:check` passes: the context starts without the module, and the integration tests keep Testcontainers
  (Task 1).
- `:architecture-rules:check` passes: `IdentifierArchitectureTest` still reads its classes through the renamed provider
  (Task 1).
- `checkUpstreamRecords` finds the marker and the record in agreement, and `checkAdrs` passes (Tasks 1 and 2).
- Qodana reports no problem, and `scripts/lint.sh` passes every step on the committed tree (Task 2).
</verification>

<success_criteria>
- The runtime classpath of `:command-service` holds no test library that `axoniq-testcontainer` brings.
- The service starts, and every suite passes with what it needs.
- A dependency that brings one of these libraries to a backend module that ships fails the build with the name of the jar
  and the way to find its source.
- Who upgrades Axoniq reads in UP-0037 when the exclusion can go and which command proves it.
- ADR-0045, the tooling page and the map describe what is true, and the todo is completed.
</success_criteria>

<output>
Create `.planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-SUMMARY.md` when done. It holds
both messages of the failing check from Task 1, the block "After the merge, for the orchestrator" with anything that
changed in it, the result of each verify command with the commit it ran on, and every deviation from this plan. The
orchestrator commits it.
</output>
