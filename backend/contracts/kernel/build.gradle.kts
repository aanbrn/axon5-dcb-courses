// SPDX-License-Identifier: MIT
plugins {
    id("courses.test-suites")
    `java-test-fixtures`
}

dependencies {
    implementation(libs.java.uuid.generator)
    // The ID generators in `testFixtures` return kotest `Arb` values, so consumers need kotest-property.
    testFixturesApi(libs.kotest.property)
    testFixturesImplementation(libs.java.uuid.generator)
    // `shouldBeUuidV7` is an assertion that the tests of the kernel and of the services share, so it lives in the
    // fixtures.
    testFixturesImplementation(libs.kotest.assertions.core)
    testImplementation(libs.jackson.dataformat.yaml)
}
