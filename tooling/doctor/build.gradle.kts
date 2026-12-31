// SPDX-License-Identifier: MIT
plugins {
    // No tests yet. The module takes this convention for `checkTestFixtures`, which every Kotlin module gets from it.
    id("courses.test-suites")
}

dependencies {
    // The probe reaches Docker through the Testcontainers library itself, the way every test does, so it shares the
    // platform-aligned version and the Testcontainers configuration (`~/.testcontainers.properties`, `DOCKER_HOST`,
    // Ryuk).
    implementation(libs.testcontainers)
}

val testcontainersProbe =
    tasks.register<JavaExec>("testcontainersProbe") {
        group = "help"
        description = "Checks Testcontainers connectivity through the Testcontainers library; changes nothing."
        mainClass.set("io.github.aanbrn.courses.doctor.TestcontainersProbeKt")
        classpath = sourceSets.main.get().runtimeClasspath
        // The catalog pins the image (INFRA-09): the probe starts the same Ryuk reaper as the tests.
        val ryukImage = libs.versions.image.ryuk
        // UPSTREAM: UP-0040 a variable set at configuration time freezes the whole environment in the configuration
        // cache, so this one is set when the task starts, and a `DOCKER_HOST` exported since the last run counts.
        doFirst { environment("TESTCONTAINERS_RYUK_CONTAINER_IMAGE", ryukImage.get()) }
        // The result depends on the environment (Docker, user configuration), not on declared inputs, so it runs on
        // every build.
        outputs.upToDateWhen { false }
    }

// The one command that diagnoses the JVM side of the environment. It delegates to the checks that already exist as root
// tasks (one implementation per check, D-48) and adds the Testcontainers probe. The tasks are named by path, so no
// other project's model is touched under isolated projects.
tasks.register("doctor") {
    group = "help"
    description =
        "Runs every JVM-side environment check: Node and formatter binaries, daemon JVM consistency and Testcontainers " +
            "connectivity; changes nothing."
    dependsOn(testcontainersProbe, ":verifyNodeVersion", ":verifyShfmt", ":verifyTaplo", ":checkDaemonJvm")
}
