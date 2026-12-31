// SPDX-License-Identifier: MIT
plugins {
    id("courses.formatting")
    id("courses.diagrams")
    id("courses.compose-versions")
    id("courses.governance")
    id("courses.coverage")
}

// The product modules of the backend whose Kover reports merge into the one aggregated report (TEST-08).
// `:test-support`, `:backend-rules` and `:catalogues` live under `backend/` too, but they hold the test library, the
// structure rules and the catalogue generator, not product code, so their reports stay out of the aggregation.
dependencies {
    kover(project(":contracts-kernel"))
    kover(project(":contracts-events"))
    kover(project(":contracts-commands"))
    kover(project(":contracts-queries"))
    kover(project(":serialization-jackson"))
    kover(project(":command-service"))
}

// build-logic is a separate included build: root `check` reaches its detekt, Dokka and TestKit
// checks through it.
tasks.named("check") { dependsOn(gradle.includedBuild("build-logic").task(":check")) }
