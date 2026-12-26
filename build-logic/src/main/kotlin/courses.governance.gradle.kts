// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.buildscripts.BuildScriptLintCheck
import io.github.aanbrn.courses.buildlogic.daemonjvm.DaemonJvmConsistencyCheck
import io.github.aanbrn.courses.buildlogic.documents.AdrCheck
import io.github.aanbrn.courses.buildlogic.documents.ExportUpstreamRecords
import io.github.aanbrn.courses.buildlogic.documents.GenerateUpstreamIndex
import io.github.aanbrn.courses.buildlogic.documents.PrTemplateCheck
import io.github.aanbrn.courses.buildlogic.documents.RemindUpstreamRemoval
import io.github.aanbrn.courses.buildlogic.documents.ToolingTableCheck
import io.github.aanbrn.courses.buildlogic.documents.UpstreamRecordCheck
import io.github.aanbrn.courses.buildlogic.generatedfiles.GeneratedFileCheck
import io.github.aanbrn.courses.buildlogic.governance.ClaudeSettingsGovernanceCheck
import io.github.aanbrn.courses.buildlogic.governance.ConfigPolicyCheck
import io.github.aanbrn.courses.buildlogic.images.ComposeVersions
import io.github.aanbrn.courses.buildlogic.images.ImageReferenceCheck
import io.github.aanbrn.courses.buildlogic.licences.LicencePolicy
import io.github.aanbrn.courses.buildlogic.licences.NoticeCheck
import io.github.aanbrn.courses.buildlogic.qodana.QodanaConfigurationCheck
import org.gradle.api.artifacts.VersionCatalogsExtension

// Repository governance checks (D-13): cacheable build-logic tasks wired into `check`, so a local
// build and CI enforce the same rules. A task here that is no check says so in its own comment. The
// plugin is applied to the root project only.

plugins { base }

val reports = layout.buildDirectory.dir("reports/governance")

val checkGsdConfigPolicy =
    tasks.register<ConfigPolicyCheck>("checkGsdConfigPolicy") {
        group = "verification"
        description = "Fails when .planning/config.json deviates from governance/gsd-config-policy.json."
        config.set(layout.projectDirectory.file(".planning/config.json"))
        policy.set(layout.projectDirectory.file("governance/gsd-config-policy.json"))
        report.set(reports.map { it.file("gsd-config-policy.txt") })
    }

val checkClaudeGovernanceSettings =
    tasks.register<ClaudeSettingsGovernanceCheck>("checkClaudeGovernanceSettings") {
        group = "verification"
        description = "Fails when the Claude Code ask rules and governance hooks do not cover the governed paths."
        claudeSettings.set(layout.projectDirectory.file(".claude/settings.json"))
        governedPaths.set(layout.projectDirectory.file("governance/governed-paths.txt"))
        report.set(reports.map { it.file("claude-governance-settings.txt") })
    }

// Directories that are generated, vendored or owned by another tool are never scanned. The functional tests of the
// checks hold fixture text that would trip the checks themselves.
val scanExcludes =
    listOf(
        "**/build/**",
        "**/.gradle/**",
        "**/.kotlin/**",
        "**/node_modules/**",
        "**/.git/**",
        "**/.idea/**",
        "**/.mise/**",
        "**/.planning/**",
        "**/.claude/**",
        "build-logic/src/functionalTest/**",
    )

val checkBuildScripts =
    tasks.register<BuildScriptLintCheck>("checkBuildScripts") {
        group = "verification"
        description =
            "Fails on version literals and on eager or cross-project APIs in build scripts, and on build-logic " +
                "Kotlin sources that pass a lambda to exec, javaexec or visit (UP-0016)."
        sources.from(
            layout.projectDirectory.asFileTree.matching {
                include(
                    "**/*.gradle.kts",
                    "gradle.properties",
                    "build-logic/src/main/kotlin/**/*.kt",
                )
                exclude(scanExcludes)
            },
        )
        report.set(reports.map { it.file("build-scripts.txt") })
    }

val checkDaemonJvm =
    tasks.register<DaemonJvmConsistencyCheck>("checkDaemonJvm") {
        group = "verification"
        description = "Fails when .java-version and gradle-daemon-jvm.properties name different JDKs."
        javaVersionFile.from(layout.projectDirectory.file(".java-version").asFile)
        daemonJvmProperties.from(
            layout.projectDirectory.file("gradle/gradle-daemon-jvm.properties").asFile,
        )
        report.set(reports.map { it.file("daemon-jvm.txt") })
    }

val checkPrTemplate =
    tasks.register<PrTemplateCheck>("checkPrTemplate") {
        group = "verification"
        description = "Fails when the pull request template drifts from the /gsd-ship body sections."
        config.set(layout.projectDirectory.file(".planning/config.json"))
        template.set(layout.projectDirectory.file(".github/PULL_REQUEST_TEMPLATE.md"))
        report.set(reports.map { it.file("pr-template.txt") })
    }

val checkToolingInventory =
    tasks.register<ToolingTableCheck>("checkToolingInventory") {
        group = "verification"
        description = "Fails when mise.toml and docs/tooling.md list different mise tools."
        miseToml.set(layout.projectDirectory.file("mise.toml"))
        inventory.set(layout.projectDirectory.file("docs/tooling.md"))
        report.set(reports.map { it.file("tooling-inventory.txt") })
    }

// The expected text is the rendering of every compose image of the catalog through `ComposeVersions.images`, the same
// function `generateComposeVersions` (courses.root) uses. The catalog is read at configuration time as a plain value:
// its contents are settings-level constants and a changed catalog already invalidates the configuration cache.
val composeImages = ComposeVersions.images(the<VersionCatalogsExtension>().named("libs"))
val checkComposeVersions =
    tasks.register<GeneratedFileCheck>("checkComposeVersions") {
        group = "verification"
        description = "Fails when compose/versions.env differs from the image references in the version catalog."
        expected.set(ComposeVersions.render(composeImages))
        actual.set(layout.projectDirectory.file("compose/versions.env"))
        fixCommand.set("./gradlew generateComposeVersions")
        report.set(reports.map { it.file("compose-versions.txt") })
    }

val checkImageReferences =
    tasks.register<ImageReferenceCheck>("checkImageReferences") {
        group = "verification"
        description = "Fails on a compose image that is not a variable and on a catalog image without tag and digest."
        composeFiles.from(
            layout.projectDirectory.asFileTree.matching {
                include("compose.yaml", "compose.yml", "compose/**/*.yaml", "compose/**/*.yml")
            },
        )
        catalog.set(layout.projectDirectory.file("gradle/libs.versions.toml"))
        report.set(reports.map { it.file("image-references.txt") })
    }

// Every exception of the licence policy and the Axoniq terms URL must appear in NOTICE (CICD-09, D-31). The per-module
// check `checkDependencyLicences` (courses.licences) reads the same policy.
val checkNotice =
    tasks.register<NoticeCheck>("checkNotice") {
        group = "verification"
        description = "Fails when NOTICE does not name every exception of ${LicencePolicy.PATH}."
        policy.set(layout.projectDirectory.file(LicencePolicy.PATH))
        notice.set(layout.projectDirectory.file("NOTICE"))
        report.set(reports.map { it.file("notice.txt") })
    }

// Every ADR has the MADR front matter, a number that continues the sequence without gaps, and the required sections
// (DOC-03, D-38). The template `docs/templates/adr.md` is outside the input on purpose.
val checkAdrs =
    tasks.register<AdrCheck>("checkAdrs") {
        group = "verification"
        description = "Fails when an ADR breaks the MADR front matter, numbering or structure rules."
        adrs.from(layout.projectDirectory.asFileTree.matching { include("docs/adr/*.md") })
        report.set(reports.map { it.file("adrs.txt") })
    }

val upstreamRecords = layout.projectDirectory.asFileTree.matching { include("docs/upstream/*.md") }

// The index of the upstream records that the documentation site publishes (UPS-02, ADR-0013). `checkUpstreamRecords`
// is finalized by this task, so the index is written with every run of the check, a failed one included.
val generateUpstreamIndex =
    tasks.register<GenerateUpstreamIndex>("generateUpstreamIndex") {
        group = "documentation"
        description = "Writes the index of the upstream records as a Markdown table."
        records.from(upstreamRecords)
        index.set(reports.map { it.file("upstream-index.md") })
    }

// Every workaround carries an `UPSTREAM` marker that names a record in docs/upstream/, and a record whose workaround is
// gone leaves no marker behind (UPS-01, UPS-02). The records and the templates are the only places that may show the
// marker syntax as an example.
val checkUpstreamRecords =
    tasks.register<UpstreamRecordCheck>("checkUpstreamRecords") {
        group = "verification"
        description = "Fails when upstream records and UPSTREAM markers disagree."
        records.from(upstreamRecords)
        sources.from(
            layout.projectDirectory.asFileTree.matching {
                include(
                    "**/*.kt",
                    "**/*.kts",
                    "**/*.sh",
                    "**/*.yaml",
                    "**/*.yml",
                    "**/*.toml",
                    "**/*.json",
                    "**/*.json5",
                    "**/*.md",
                    "**/*.properties",
                    "**/*.xml",
                    ".env.example",
                    "NOTICE",
                )
                exclude(scanExcludes)
                exclude("docs/upstream/**", "docs/templates/**")
            },
        )
        report.set(reports.map { it.file("upstream-records.txt") })
        finalizedBy(generateUpstreamIndex)
    }

// The reminder that a workaround may go (ADR-0013). It finalizes the check, so every build that checks the records
// shows it, even when the check is up to date. It also depends on the check, so a record or a marker with a problem
// fails the build instead of dropping its reminder.
val remindUpstreamRemoval =
    tasks.register<RemindUpstreamRemoval>("remindUpstreamRemoval") {
        group = "verification"
        description = "Warns about every upstream record that is fixed upstream while its workaround remains."
        dependsOn(checkUpstreamRecords)
        records.from(upstreamRecords)
    }

checkUpstreamRecords { finalizedBy(remindUpstreamRemoval) }

// The records for the dependency-update advisory (ADR-0031). The export depends on the check, so a record or a marker
// with a problem fails it instead of missing from it.
tasks.register<ExportUpstreamRecords>("exportUpstreamRecords") {
    group = "documentation"
    description = "Writes the upstream records that are not settled as JSON."
    dependsOn(checkUpstreamRecords)
    records.from(upstreamRecords)
    json.set(reports.map { it.file("upstream-records.json") })
}

// The directories that the `All` entry of qodana.yaml has to name, which hold what the build writes into the checkout.
// They follow the projects that settings.gradle.kts includes and the included builds, so no list of them stands here.
// Under isolated projects the root project may read the directory of another project, which the settings fix, but not
// its `layout.buildDirectory`, so `build` is Gradle's default name, which every project of this build keeps. The caches
// `.gradle` and `.kotlin` lie at the root of a build only.
val includedBuildDirectories = gradle.includedBuilds.map { it.projectDir }
val buildOutput =
    (allprojects.map { it.projectDir } + includedBuildDirectories).map { it.resolve("build") } +
        (listOf(projectDir) + includedBuildDirectories).flatMap { listOf(it.resolve(".gradle"), it.resolve(".kotlin")) }

// The Qodana gate may run only the committed profile and entry-point list of ADR-0018 (D-27): IntelliJ's `Default`
// profile plus the SameParameterValue scope and the Annotator options, with LatestMinorVersion switched off because
// Renovate owns Gradle version freshness (ADR-0018, amendment of 2026-12-02), and the two Spring entry points. No other
// inspection may be switched off, and qodana.yaml may exclude nothing but the build output and .editorconfig. This
// block is the policy; an edit to one of the three files that it does not mirror fails the build. Axon annotations are
// covered by the pinned Axon Framework plugin and must never become an entry point.
val checkQodanaConfiguration =
    tasks.register<QodanaConfigurationCheck>("checkQodanaConfiguration") {
        group = "verification"
        description =
            "Fails when the Qodana profile, entry-point list or qodana.yaml exclude list deviates from the policy of " +
                "ADR-0018."
        profileFile.from(layout.projectDirectory.file(".qodana/profiles/courses.xml").asFile)
        entryPointsFile.from(layout.projectDirectory.file(".qodana/entry-points.xml").asFile)
        configFile.from(layout.projectDirectory.file("qodana.yaml").asFile)
        profileName.set("courses")
        toolLevels.putAll(
            mapOf("SameParameterValue" to "WARNING", "Annotator" to "ERROR", "LatestMinorVersion" to "WARNING"),
        )
        disabledTools.add("LatestMinorVersion")
        toolOptions.putAll(
            mapOf(
                "SameParameterValue.highestModifier" to "PRIVATE",
                "Annotator.highlightErrorElements" to "true",
                "Annotator.runAnnotators" to "true",
                "Annotator.runVisitors" to "true",
            ),
        )
        entryPoints.addAll(
            "org.springframework.context.annotation.Bean",
            "org.springframework.test.context.DynamicPropertySource",
        )
        excludes.putAll(
            mapOf(
                "All" to buildOutput.map { it.relativeTo(projectDir).invariantSeparatorsPath },
                "EditorConfigOptionRedundancy" to listOf(".editorconfig"),
            ),
        )
        report.set(reports.map { it.file("qodana-configuration.txt") })
    }

tasks.named("check") {
    dependsOn(
        checkGsdConfigPolicy,
        checkClaudeGovernanceSettings,
        checkBuildScripts,
        checkDaemonJvm,
        checkPrTemplate,
        checkToolingInventory,
        checkComposeVersions,
        checkImageReferences,
        checkNotice,
        checkUpstreamRecords,
        checkAdrs,
        checkQodanaConfiguration,
    )
}
