// SPDX-License-Identifier: MIT
pluginManagement { includeBuild("build-logic") }

plugins { id("courses.settings") }

rootProject.name = "axon5-dcb-courses"

// Role-based layout (D-01, D-03). Backend code lives under `backend/`:
//   backend/contracts/{kernel,commands,events,queries}                  flat projects `:contracts-*`
//   backend/{serialization-jackson,test-support}                        flat projects named like their directories
//   backend/{backend-rules,catalogues}                                  flat projects named like their directories
//   backend/{command-service,query-service,automation-service,bff}      flat projects named like their compose
//                                                                       services and images
//   tooling/{code-rules,doctor}                                         flat projects named like their directories
// `platform/`, `build-logic/`, `frontend/`, `docs-site/` and `tooling/` stay at the top level. Each phase adds the
// modules it needs. Every project gets a flat name, and a project in a nested directory is mapped to its directory
// through `projectDir`, so Gradle synthesizes no empty intermediate project such as `:tooling`.

include(
    ":platform",
    ":contracts-kernel",
    ":contracts-events",
    ":contracts-commands",
    ":contracts-queries",
    ":serialization-jackson",
    ":test-support",
    ":backend-rules",
    ":catalogues",
    ":code-rules",
    ":doctor",
    ":command-service",
)

project(":contracts-kernel").projectDir = file("backend/contracts/kernel")

project(":contracts-events").projectDir = file("backend/contracts/events")

project(":contracts-commands").projectDir = file("backend/contracts/commands")

project(":contracts-queries").projectDir = file("backend/contracts/queries")

project(":serialization-jackson").projectDir = file("backend/serialization-jackson")

project(":test-support").projectDir = file("backend/test-support")

project(":backend-rules").projectDir = file("backend/backend-rules")

project(":catalogues").projectDir = file("backend/catalogues")

project(":command-service").projectDir = file("backend/command-service")

project(":code-rules").projectDir = file("tooling/code-rules")

project(":doctor").projectDir = file("tooling/doctor")
