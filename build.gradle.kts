// SPDX-License-Identifier: MIT
plugins {
    id("courses.root")
    id("courses.governance")
    id("courses.coverage")
}

// The backend modules whose Kover reports merge into the one aggregated report (TEST-08).
dependencies {
    kover(project(":contracts-kernel"))
    kover(project(":contracts-events"))
    kover(project(":contracts-commands"))
    kover(project(":contracts-queries"))
    kover(project(":serialization-jackson"))
    kover(project(":command-service"))
}
