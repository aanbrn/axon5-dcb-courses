// SPDX-License-Identifier: MIT
plugins {
    id("courses.test-suites")
    `java-test-fixtures`
}

dependencies {
    // The service compiles against the mapper and needs the module on every runtime classpath (the service, the
    // fixtures and all suites), but no test source compiles against it. `implementation` would also put it on the
    // unit-test compile classpath, which `testImplementation` inherits. Main does not import it yet.
    compileOnly(project(":serialization-jackson"))
    runtimeOnly(project(":serialization-jackson"))
    // The slices import the commands and the events of the contracts (the kernel arrives through them).
    implementation(project(":contracts-commands"))
    implementation(project(":contracts-events"))
    implementation(libs.axon.eventsourcing)
    // The decision models are `@EventSourced` Spring stereotypes; the Spring Boot application class itself arrives with
    // the shell of the service (plan 03-10).
    implementation(libs.axoniq.spring.boot.starter)
    // The handlers of the slices are `@Component`s; the starter exposes Spring to its consumers at runtime only.
    implementation(libs.spring.context)
    // The settings of the service are `@ConfigurationProperties` classes; the starter exposes Spring Boot at runtime
    // only.
    implementation(libs.spring.boot)
    implementation(libs.axon.kotlin)
    implementation(libs.axon.server.connector)
    implementation(libs.kotlin.reflect)

    // The test application of the fixtures builds on the same Axon artifacts as the service; its public API exposes
    // Axon types (the event store, the unit of work factory and the command gateway), so consumers see them. The
    // capacity
    // harness handles a command and appends events of the contracts, so its API exposes those too.
    testFixturesApi(libs.axon.eventsourcing)
    testFixturesApi(project(":contracts-events"))
    testFixturesApi(project(":contracts-commands"))
    testFixturesImplementation(libs.axon.server.connector)
    // `AxonTestFixture` is the given-when-then specification of the decisions (plan 03-02).
    testFixturesApi(libs.axon.test)
    // The slice registrations of the fixtures name `EventSourcedEntityModule` and `CommandHandlingModule`.
    testFixturesImplementation(libs.axon.modelling)
    // `shouldHaveAppended` is an assertion that every decision test shares, so it lives in the fixtures.
    testFixturesImplementation(libs.kotest.assertions.core)

    testImplementation(testFixtures(project(":contracts-kernel")))
    testImplementation(libs.axon.kotlin.test)

    integrationTestImplementation(project(":tooling:test-support"))
    integrationTestRuntimeOnly(libs.logback.classic)
    testRuntimeOnly(libs.logback.classic)
}
