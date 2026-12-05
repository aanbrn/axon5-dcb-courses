// SPDX-License-Identifier: MIT
plugins {
    id("courses.root")
    id("courses.governance")
    id("courses.coverage")
}

// The product modules of the backend whose Kover reports merge into the one aggregated report (TEST-08).
// `:test-support` lives under `backend/` too, but it holds the test library of the suites, not product code, so its
// report stays out of the aggregation.
dependencies {
    kover(project(":contracts-kernel"))
    kover(project(":contracts-events"))
    kover(project(":contracts-commands"))
    kover(project(":contracts-queries"))
    kover(project(":serialization-jackson"))
    kover(project(":command-service"))
}
