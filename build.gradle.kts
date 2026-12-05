// SPDX-License-Identifier: MIT
plugins {
    id("courses.root")
    id("courses.governance")
    id("courses.coverage")
}

// The product modules of the backend whose Kover reports merge into the one aggregated report (TEST-08).
// `:test-support` and `:architecture-rules` live under `backend/` too, but they hold the test library and the structure
// rules, not product code, so their reports stay out of the aggregation.
dependencies {
    kover(project(":contracts-kernel"))
    kover(project(":contracts-events"))
    kover(project(":contracts-commands"))
    kover(project(":contracts-queries"))
    kover(project(":serialization-jackson"))
    kover(project(":command-service"))
}
