// SPDX-License-Identifier: MIT
plugins {
    id("courses.test-suites")
    `java-test-fixtures`
}

dependencies {
    // The service registers `CoursesJsonModule` as a Spring bean, so main compiles against the mapper module, and the
    // module is on every runtime classpath (the service, the fixtures and all suites). `compileOnly` plus `runtimeOnly`
    // instead of `implementation` keeps it off the compile classpath of the suites, which do not name it (D-21).
    compileOnly(project(":serialization-jackson"))
    runtimeOnly(project(":serialization-jackson"))
    // The slices import the commands and the events of the contracts (the kernel arrives through them).
    implementation(project(":contracts-commands"))
    implementation(project(":contracts-events"))
    implementation(libs.axon.eventsourcing)
    // The decision models are `@EventSourced` Spring stereotypes, and the starter configures Axon for the Spring Boot
    // application of the service.
    implementation(libs.axoniq.spring.boot.starter) {
        // UPSTREAM: UP-0037 The starter brings `axoniq-testcontainer`, and with it Testcontainers, JUnit and
        // Awaitility, in compile scope. Without the exclusion they would ship with the service. The integration tests
        // get Testcontainers through `:test-support`.
        exclude(group = "io.axoniq.framework", module = "axoniq-testcontainer")
    }
    // The handlers of the slices are `@Component`s; the starter exposes Spring to its consumers at runtime only.
    implementation(libs.spring.context)
    // The settings of the service are `@ConfigurationProperties` classes; the starter exposes Spring Boot at runtime
    // only.
    implementation(libs.spring.boot)
    implementation(libs.axon.kotlin)
    implementation(libs.axon.server.connector)
    implementation(libs.kotlin.reflect)
    // The only HTTP surface of the service is the health endpoints of the actuator (D-28). WebFlux serves them without
    // a servlet container, consistent with the BFF. The Spring Boot Gradle plugin and `bootBuildImage` stay in Phase 6.
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.webflux)

    // The test application of the fixtures builds on the same Axon artifacts as the service; its public API exposes
    // Axon types (the event store, the unit of work factory and the command gateway), so consumers see them. The
    // fixtures also read events of the contracts, so their API exposes those too.
    testFixturesApi(libs.axon.eventsourcing)
    testFixturesApi(project(":contracts-events"))
    testFixturesImplementation(libs.axon.server.connector)
    // `AxonTestFixture` is the given-when-then specification of the decisions (plan 03-02).
    testFixturesApi(libs.axon.test)
    // The slice registrations of the fixtures name `EventSourcedEntityModule` and `CommandHandlingModule`.
    testFixturesImplementation(libs.axon.modelling)
    // `shouldHaveAppended` is an assertion that every decision test shares, so it lives in the fixtures.
    testFixturesImplementation(libs.kotest.assertions.core)

    // The kernel fixtures carry the shared UUIDv7 assertion that all three suites use.
    testImplementation(testFixtures(project(":contracts-kernel")))
    componentTestImplementation(testFixtures(project(":contracts-kernel")))
    integrationTestImplementation(testFixtures(project(":contracts-kernel")))
    // The unit suite sees the commands through main; the infrastructure suites send them and name them themselves.
    componentTestImplementation(project(":contracts-commands"))
    integrationTestImplementation(project(":contracts-commands"))
    testImplementation(libs.axon.kotlin.test)

    // The component suite starts the Spring Boot application of the service, without Axon Server or PostgreSQL.
    componentTestImplementation(libs.spring.boot.starter.test)
    componentTestRuntimeOnly(libs.logback.classic)

    // The integration suite also starts the Spring Boot application of the service, here on a real Axon Server.
    integrationTestImplementation(libs.spring.boot.starter.test)
    integrationTestImplementation(project(":test-support"))
    integrationTestRuntimeOnly(libs.logback.classic)
    testRuntimeOnly(libs.logback.classic)
}
