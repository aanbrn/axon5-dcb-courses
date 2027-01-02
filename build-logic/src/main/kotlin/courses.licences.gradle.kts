// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.licences.DependencyLicenceCheck
import io.github.aanbrn.courses.buildlogic.licences.LicencePolicy

// Dependency licences (CICD-09). Every Kotlin module writes a CycloneDX SBOM of its runtime classpaths and checks each
// component against the dependency licence policy from `check`. ADR-0012 decides the policy and why both tasks run per
// module. Never apply the SBOM plugin from the root project or `allprojects`, and let every task write only below the
// build directory of its own module.

plugins { id("org.cyclonedx.bom") }

tasks.cyclonedxDirectBom {
    // Only what ships or runs: the compiler, analysis and documentation tool classpaths are not dependencies of the
    // product, and they would drown the check in tooling components.
    includeConfigs = listOf(".*RuntimeClasspath")
    jsonOutput = layout.buildDirectory.file("licences/bom.json").get().asFile
    xmlOutput.unsetConvention()
    // A serial number changes on every run and would make the SBOM, a task output, differ between identical builds.
    includeBomSerialNumber = false
}

val checkDependencyLicences =
    tasks.register<DependencyLicenceCheck>("checkDependencyLicences") {
        group = "verification"
        description = "Fails when a runtime dependency's licence is not allowed by ${LicencePolicy.PATH}."
        bom.set(tasks.cyclonedxDirectBom.flatMap { it.jsonOutput })
        policy.set(layout.settingsDirectory.file(LicencePolicy.PATH))
        report.set(layout.buildDirectory.file("reports/licences/dependency-licences.txt"))
    }

tasks.named("check") { dependsOn(checkDependencyLicences) }
