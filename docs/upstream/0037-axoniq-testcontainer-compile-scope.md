---
id: "UP-0037"
product: "axon"
product-version: "5.4.3"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/axoniq-framework/issues/889"]
reported: "2026-12-22"
updated: "2027-01-01"
---

# UP-0037: `axoniq-spring-boot-autoconfigure` declares `axoniq-testcontainer` in compile scope, so test libraries ship in the application jar

## Symptom

`axoniq-spring-boot-starter` 5.4.3 brings `axoniq-spring-boot-autoconfigure`, which declares `axoniq-testcontainer` in
compile scope without `optional`. So Testcontainers with docker-java and JNA, the JUnit Jupiter and Platform jars and
Awaitility reach the runtime classpath of every application that uses the starter, and `bootJar` packages them into the
application jar, although only tests use them.

The impact on this repository before the workaround, read on 2026-12-22 at 01:44Z from
`./gradlew :command-service:dependencies --configuration runtimeClasspath`:

- The runtime classpath of `:command-service` listed `io.axoniq.framework:axoniq-testcontainer:5.4.3`,
  `org.testcontainers:testcontainers:2.0.5`, the JUnit Jupiter and Platform jars at 6.1.3 (requested at 6.0.3 and aligned
  by the JUnit BOM of `:platform`) and `org.awaitility:awaitility:4.3.0`. `com.google.code.gson:gson` 2.14.0 was there
  on two paths. The catalog key `axon` is `5.4.3` and also versions the Axoniq BOM, so it is the product key of this
  record.
- An image built from the service would have shipped all of them.
- The dependency graph that the repository submits to GitHub, and its vulnerability alerts (ADR-0045), carried them.

## Minimal reproduction

The two files and the steps are those of the published issue (section "Upstream issue draft" below): a Spring Boot 4.1.3
project with `axoniq-spring-boot-starter` 5.4.3, a main class, and `gradle bootJar`.

Result of the run of 2026-12-21: `BOOT-INF/lib` holds `axoniq-testcontainer-5.4.3.jar`, `testcontainers-2.0.5.jar` with
the docker-java and JNA jars, six JUnit 6.0.3 jars, `awaitility-4.3.0.jar` and a few more. With
`io.axoniq.framework:axoniq-testcontainer` excluded, the jar loses 21 jars, 66,476,940 bytes against 39,379,484 bytes.

## Root cause

`axoniq-spring-boot-autoconfigure` declares the module with `<scope>compile</scope>`
([`pom.xml` lines 224 to 229 at the tag `axoniq-5.4.3`](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.3/dependency-injection/spring/spring-boot-autoconfigure/pom.xml#L224-L229)),
while `spring-boot-testcontainers` and `testcontainers` a few lines below
([lines 235 to 245](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.3/dependency-injection/spring/spring-boot-autoconfigure/pom.xml#L235-L245))
are `<optional>true</optional>`. The declaration is unchanged on `main`, read at
[`0c5ac52f`](https://github.com/AxonIQ/axoniq-framework/blob/0c5ac52f58a0004c179f6261ef8810aa22e75e14/dependency-injection/spring/spring-boot-autoconfigure/pom.xml#L235-L240)
(2026-12-21), lines 235 to 240.

`axoniq-testcontainer` itself declares `testcontainers`, `junit-jupiter` and `awaitility` in compile scope
([`pom.xml` lines 43 to 59](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.3/testing/axoniq-testcontainer/pom.xml#L43-L59)),
so every application of the starter gets them. `axon-server-connector` declares the same module with test scope
([`pom.xml` lines 75 to 80](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.3/connector/axon-server-connector/pom.xml#L75-L80)),
which shows the intended use.

`gson`: the `axoniq-testcontainer` POM declares it too (lines 38 to 41), but `grpc-core` of `axon-server-connector`
brings it as well. So the exclusion leaves `gson` on the classpath, and it is not among the 21 jars. The first draft of
the issue named `gson` among the jars; the fact pass corrected that (section "Reviews and approval").

Facts for the author that the issue does not carry, from the analysis of the Opus fact pass: marking
`axoniq-testcontainer` optional keeps `@ServiceConnection` working. `ConnectionDetailsFactories` loads the factories
with a logging failure handler, and the factory checks `AxonServerContainer` by class name. Only an application that
uses `AxonServerContainer` in its tests without declaring `axoniq-testcontainer` itself would need to add it.

## Workaround

`:command-service` excludes `axoniq-testcontainer` from its dependency on the starter. That keeps the test libraries off
its runtime classpath and off its compile classpath, so main code cannot be compiled against a library that is missing
at runtime. An exclusion on the runtime classpath alone would leave that gap. The integration tests get Testcontainers
through `:test-support`, which declares `axoniq-testcontainer` itself.

- `backend/command-service/build.gradle.kts`: the exclusion, with the marker.

The service runs without the module. In `axoniq-spring-boot-autoconfigure` 5.4.3 only
`AxonServerTestContainerConnectionDetailsFactory` and its nested class name `AxonServerContainer`. Their superclasses
are in `spring-boot-testcontainers`, which was not on the runtime classpath before the exclusion either, and no library
there asks Spring Boot's `ConnectionDetailsFactories` for a factory. On 2026-12-30 the service started with the jars of
its runtime classpath alone against Axon Server 2026.2.0, with the module and without it, and the condition evaluation
report of Spring Boot was the same line for line.

`RuntimeClasspathArchitectureTest` fails when one of these libraries is on the runtime classpath of a backend module
that ships, by this path or by another.

## Removal criteria

An Axoniq Framework release whose `axoniq-spring-boot-autoconfigure` POM declares `axoniq-testcontainer` as optional,
with test scope, or not at all. The POM at its release tag shows it.

## How to verify removal

On that release, remove the exclusion and its marker and run
`./gradlew :backend-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest'`. It passes when the starter
brings none of the test libraries any more. On 5.4.3 without the exclusion it fails and names the jars.

## Prior reports

Two searches ran, GET requests only.

1. Before drafting, at about 23:30Z on 2026-12-21, in the issues and pull requests of `AxonIQ/axoniq-framework` and
   `AxonIQ/AxonFramework` through `gh search issues`: `axoniq-testcontainer compile`, `axoniq-testcontainer optional`
   and `testcontainer autoconfigure scope`. In `AxonIQ/axoniq-framework` also
   `gh issue list --state all --search "testcontainer in:title"` and `gh pr list --state all --search testcontainer`.
   Result: no report of this problem. The only hit,
   [AxonIQ/axoniq-framework#221](https://github.com/AxonIQ/axoniq-framework/issues/221) (open, titled
   `Improve License Resolution for Axon Server Testcontainer`), is about the licence resolution of the Axon Server test
   container and is unrelated.
2. Again before the approval, by the Opus fact pass of the review round of 2026-12-21, in the issues and pull requests
   of both repositories: `axoniq-testcontainer`, `testcontainers in:title`, `junit in:title`, `classpath in:title`,
   `dependency scope`, `testcontainers optional`, `transitive dependency testcontainers` and
   `spring-boot-autoconfigure pom`. Result: no report of this problem. The related
   [AxonIQ/axoniq-framework#566](https://github.com/AxonIQ/axoniq-framework/pull/566) (a pull request, closed on
   2026-10-01, titled `Pin testcontainers version everywhere, enforce it, raise container logging to INFO`) only pinned
   the Testcontainers versions.

## Upstream issue draft

Published at 00:40:53Z on 2026-12-22 as [AxonIQ/axoniq-framework#889](https://github.com/AxonIQ/axoniq-framework/issues/889)
after the author's approval, and read back equal to the text below.

Title: axoniq-spring-boot-starter puts Testcontainers and JUnit into the application jar

<!-- prettier-ignore -->
````markdown
A Spring Boot application that adds `axoniq-spring-boot-starter` gets Testcontainers, JUnit Jupiter and Awaitility on its runtime classpath, so they are packaged into the application jar, although only tests use them. In a minimal application they are 21 jars, and the jar grows from 39 MB to 66 MB.

### Basic information

* Axoniq Framework version: 5.4.3 (the `axoniq-testcontainer` dependency is unchanged on `main`)
* JDK version: 25
* Complete executable reproducer if available (e.g. GitHub Repo): the two files in the steps below

### Steps to reproduce

1. Create a project with this `build.gradle.kts`:

   ```kotlin
   plugins {
       java
       id("org.springframework.boot") version "4.1.3"
       id("io.spring.dependency-management") version "1.1.7"
   }
   repositories { mavenCentral() }
   dependencies {
       implementation("org.springframework.boot:spring-boot-starter")
       implementation("io.axoniq.framework:axoniq-spring-boot-starter:5.4.3")
   }
   ```

   and this `src/main/java/demo/App.java`:

   ```java
   package demo;

   import org.springframework.boot.SpringApplication;
   import org.springframework.boot.autoconfigure.SpringBootApplication;

   @SpringBootApplication
   public class App {
       public static void main(String[] args) {
           SpringApplication.run(App.class, args);
       }
   }
   ```

2. Run `gradle bootJar` and list `BOOT-INF/lib` of the jar in `build/libs`.

### Expected behaviour

Adding the starter leaves `axoniq-testcontainer` and its test libraries out of the application jar. The 5.0 to 5.1 migration guide already tells users to add `axoniq-testcontainer` with test scope.

### Actual behaviour

`BOOT-INF/lib` holds `axoniq-testcontainer-5.4.3.jar`, `testcontainers-2.0.5.jar` with the docker-java and JNA jars it needs, six JUnit 6.0.3 jars, `awaitility-4.3.0.jar` and a few more, 21 jars in all. They come in because `axoniq-spring-boot-autoconfigure` declares `axoniq-testcontainer` as a compile dependency.

The likely place is that dependency in `dependency-injection/spring/spring-boot-autoconfigure/pom.xml`. It has `<scope>compile</scope>`, while `testcontainers` and `spring-boot-testcontainers` next to it are `<optional>true</optional>`. I'm happy to send a pull request if that helps.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Reviews and approval

Before publication the draft went through a fact pass of a fresh Claude agent on Opus, a fact pass of Codex and a cold
reader pass of a fresh Claude agent and of Codex.

| Pass                                               | Finding                                                                                                      | Disposition                                                                                  |
| -------------------------------------------------- | ------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------- |
| Opus fact                                          | `gson` also comes through `grpc-core` of `axon-server-connector`, so it stays without `axoniq-testcontainer` | Fixed: `gson` removed from the text                                                          |
| Opus fact, Codex fact                              | "The POM on `main` is the same" is wrong, because `main` differs elsewhere                                   | Fixed: "the `axoniq-testcontainer` dependency is unchanged on `main`"                        |
| Opus fact                                          | The jar list was incomplete, and the count and sizes show the impact                                         | Fixed: the count of 21 jars and the sizes, 66 MB with and 39 MB without, added and verified  |
| Opus fact, Codex fact, Claude reader, Codex reader | "The two files below" showed one file, and the reproducer did not run as written                             | Fixed: `App.java` added, and `gradle bootJar` named                                          |
| Opus fact                                          | The migration guide from 5.0 to 5.1 already says test scope                                                  | Accepted: one sentence in Expected behaviour                                                 |
| Opus fact                                          | "Never starts a container outside its tests" describes a typical application, not every one                  | Fixed: "although only tests use them"                                                        |
| Codex fact                                         | Cut the dependency tree, one sentence suffices                                                               | Accepted: the tree is replaced by one sentence                                               |
| Codex fact (ADR-0029, question 2)                  | Expected behaviour restated the instruction of Spring Boot for `spring-boot-testcontainers`                  | Fixed: Expected behaviour states the packaging expectation only                              |
| Codex fact, Codex reader                           | Drop the offer of a pull request and the AI footer                                                           | Declined: the footer is required (ADR-0030, Disclosure), and the offer is the usual practice |
| Claude reader                                      | The JDK version is not needed                                                                                | Declined: the issue template asks for it                                                     |
| Claude reader                                      | "The starter brings no test libraries" restates the title                                                    | Fixed by the rewritten Expected behaviour                                                    |

The author approved the text before its publication.

State read on 2026-12-22 at 01:44Z: open, no label, no comment. It awaits Axoniq's answer.

### Triage of AxonIQ/axoniq-framework#889 (2026-12-23)

`smcvb` triaged the issue on 2026-12-23:

- At 08:54:26Z, the issue type Enhancement and the label `Priority 2: Should`.
- At 08:54:29Z, the milestone `Release 5.6.0`, due on 2027-04-15.
- At 08:55:03Z,
  [comment 7986266076](https://github.com/AxonIQ/axoniq-framework/issues/889#issuecomment-7986266076): "Worth looking
  into this for sure to minimize the modules." It also thanks the reporter.

The comment asks no question, makes no request and leaves no decision to the author, so by ADR-0030 (Answers to
maintainer responses) it needs no answer, and a thank-you without content is not posted. The defect is accepted for a
release, not fixed: the record stays `reported`, and the Removal criteria are unchanged.

State at 2026-12-23T09:24Z: open, type Enhancement, label `Priority 2: Should`, milestone `Release 5.6.0`, due on
2027-04-15.

State read on 2027-01-01: the same, with no new comment and no linked pull request. The newest release, 5.4.4 of
2026-12-30, still declares the module in compile scope, and so does `main` at
[`1b72d03c`](https://github.com/AxonIQ/axoniq-framework/blob/1b72d03c0448a4ac7ac8274fca7414d1b7ab9f35/dependency-injection/spring/spring-boot-autoconfigure/pom.xml#L246-L251)
(lines 246 to 251).

Next step: wait for an Axoniq Framework release whose `axoniq-spring-boot-autoconfigure` POM meets the Removal criteria;
until then the exclusion stays.
