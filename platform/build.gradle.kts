// SPDX-License-Identifier: MIT
plugins { `java-platform` }

javaPlatform { allowDependencies() }

dependencies {
    api(platform(libs.spring.boot.bom))
    api(platform(libs.axon.framework.bom))
    api(platform(libs.axoniq.framework.bom))
    api(platform(libs.testcontainers.bom))
    api(platform(libs.jackson.bom))
    api(platform(libs.kotlin.bom))
    api(platform(libs.junit.bom))
    api(platform(libs.kotest.bom))

    constraints {
        // Deliberate override: Spring Boot manages an older Kotlin than the one this build compiles
        // with. The catalog's Kotlin wins, because Gradle selects the highest requested version.
        api(libs.kotlin.stdlib)
        // Not managed by any imported BOM, so the version is pinned here.
        api(libs.java.uuid.generator)
        api(libs.konsist)
        // Dependabot alert GHSA-xxph-c9ww-hj94 (CVE-2026-102554) covers the Guava that gRPC 1.84.1 requests
        // (33.6.0-android). The Spring Boot BOM selects that gRPC for the Axon Server connector, so the service gets
        // that Guava. Gradle takes the higher catalog version, so this constraint lifts Guava to a patched release.
        // Remove it once the gRPC on the runtime classpath requests a Guava that no advisory covers by itself: gRPC
        // 1.86.0, which requests 33.7.2-android, is the first to do so. ADR-0045 owns the rule.
        api(libs.guava)
    }
}
