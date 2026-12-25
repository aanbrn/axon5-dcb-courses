// SPDX-License-Identifier: MIT
plugins { id("courses.architecture-tests") }

dependencies {
    // The shared scopes in `main` return Konsist scopes, so every consumer compiles against the same Konsist version.
    api(libs.konsist)

    // The source views in `main` read Kotlin through the compiler front end: `KotlinLexer` for the masked view and the
    // syntax tree for suppressions. The version comes from the catalog and the kotlin BOM, not from Konsist.
    implementation(libs.kotlin.compiler.embeddable)

    // `BuildLogicDetektSuppressionArchitectureTest` reads the rule catalogue of detekt, `default-detekt-config.yml`,
    // from the classpath. The `detekt-core` jar that serves it is a non-transitive `runtimeOnly` dependency of the
    // suite: the jar alone is enough, and its compiler dependency tree must not meet Konsist's on the test classpath.
    // The test runtime classpath is an input of the test task, so a detekt upgrade, which changes that jar, runs the
    // rules again. The jar is licensed Apache-2.0, which `checkDependencyLicences` reads from every runtime classpath.
    architectureTestRuntimeOnly(libs.detekt.core) { isTransitive = false }
}
