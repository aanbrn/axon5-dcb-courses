// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoImportDeclaration
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * No packages of one Kotlin source set import each other in a ring (ADR-0029, section "What checks program code"; quick
 * task 261219-bp9).
 *
 * The ADR owns the definition: what a node, an edge and a ring are, and why a ring is looked for inside one source set
 * of one module and why imports are enough. This class reads the sources of [ArchitectureScopes.kotlinSources] through
 * Konsist: the node of a file comes from its `moduleName`, `sourceSetName` and package, so Konsist stays the one owner
 * of the path layout, and the declarations of a file are its top-level classes, interfaces, objects, functions,
 * properties and type aliases. A failure names every import of a ring with its source set, the importing and the
 * imported package, and the repository-relative path and line of the import, never the text of a file.
 *
 * The rule holds no exclusion, allowlist or baseline. The planted cases build the same model from plain values, so they
 * prove the detector without a scan, and the repository tests prove that the scan is not empty.
 */
class PackageCycleArchitectureTest {
    @Test
    fun `no packages of one Kotlin source set import each other in a ring`() {
        val rings = findRings(importEdges(repositoryFiles()))

        withClue(rings.joinToString(separator = "\n") { it.report() }) { rings.shouldBeEmpty() }
    }

    @Test
    fun `the import graph of the repository holds the sources of backend, tooling and build-logic and their imports`() {
        val files = repositoryFiles()
        val edges = importEdges(files)

        withClue("no Kotlin source entered the import graph") { files.shouldNotBeEmpty() }
        // A tooling module keeps each of its source sets in one package, so no import of a tooling file leaves its
        // package: the sources of the three roots must be in the graph, and the roots with several packages must
        // have edges.
        listOf("backend/", "tooling/", "build-logic/").forEach { prefix ->
            withClue("the import graph holds no file below $prefix") {
                files.any { it.path.startsWith(prefix) } shouldBe true
            }
        }
        listOf("backend/", "build-logic/").forEach { prefix ->
            withClue("the import graph holds no edge from a file below $prefix") {
                edges.any { it.path.startsWith(prefix) } shouldBe true
            }
        }
    }

    @Test
    fun `two packages that import each other form one ring that names both imports`() {
        val x = source("m/src/main/kotlin/a/x/X.kt", "a.x", setOf("X"), listOf(SourceImport("a.y.Y", 1)))
        val y = source("m/src/main/kotlin/a/y/Y.kt", "a.y", setOf("Y"), listOf(SourceImport("a.x.X", 2)))

        val rings = findRings(importEdges(listOf(x, y)))

        rings shouldHaveSize 1
        rings.single().nodes shouldHaveSize 2
        rings.single().report() shouldContain "m/src/main/kotlin/a/x/X.kt:1"
        rings.single().report() shouldContain "m/src/main/kotlin/a/y/Y.kt:2"
    }

    @Test
    fun `three packages that import each other in a loop form one ring`() {
        val files = threePackages(closeLoop = true)

        val rings = findRings(importEdges(files))

        rings shouldHaveSize 1
        rings.single().nodes shouldHaveSize files.size
        rings.single().edges shouldHaveSize files.size
    }

    @Test
    fun `three packages whose imports point one way form no ring`() {
        val files = threePackages(closeLoop = false)

        findRings(importEdges(files)).shouldBeEmpty()
    }

    @Test
    fun `a test that imports a fixture that imports the production package of the test forms no ring`() {
        val production = source("m/src/main/kotlin/p/P.kt", "p", setOf("P"))
        val fixture =
            source(
                "m/src/testFixtures/kotlin/f/F.kt",
                "f",
                setOf("F"),
                listOf(SourceImport("p.P", 2)),
                sourceSet = "testFixtures",
            )
        val test =
            source(
                "m/src/test/kotlin/p/PTest.kt",
                "p",
                setOf("PTest"),
                listOf(SourceImport("f.F", 1)),
                sourceSet = "test",
            )

        val edges = importEdges(listOf(production, fixture, test))

        edges shouldHaveSize 2
        findRings(edges).shouldBeEmpty()
    }

    @Test
    fun `an import of a nested or member declaration points to the package of its top-level declaration`() {
        val importer =
            source(
                "m/src/main/kotlin/a/x/X.kt",
                "a.x",
                setOf("X"),
                listOf(SourceImport("a.y.Outer.Inner", 1), SourceImport("a.y.Registry.KEY", 2)),
            )
        val owner = source("m/src/main/kotlin/a/y/Y.kt", "a.y", setOf("Outer", "Registry"))

        val edges = importEdges(listOf(importer, owner))

        edges.map { it.line } shouldBe listOf(1, 2)
        edges.map { it.to.packageName }.toSet() shouldBe setOf("a.y")
    }

    @Test
    fun `an import of a library name or of a declaration of the own package and source set is no edge`() {
        val importer =
            source(
                "m/src/main/kotlin/a/x/X.kt",
                "a.x",
                setOf("X"),
                listOf(SourceImport("kotlin.io.path.Path", 1), SourceImport("a.x.Own", 2)),
            )
        val sibling = source("m/src/main/kotlin/a/x/Own.kt", "a.x", setOf("Own"))

        importEdges(listOf(importer, sibling)).shouldBeEmpty()
    }

    @Test
    fun `a source file is read with its package, its top-level declarations and its imports by full name and line`(
        @TempDir directory: Path,
    ) {
        val file = directory.resolve("m/src/main/kotlin/a/x/X.kt")
        file.parent.createDirectories()
        val source =
            """
            package a.x

            import a.y.Y as Alias
            import a.y.Outer.Inner

            class X {
                class Nested
            }

            object Registry

            fun helper() = Unit

            val CONSTANT = 1

            typealias Names = List<String>
            """
                .trimIndent()
        file.writeText(source)

        val (path, node, declarations, imports) =
            Konsist.scopeFromExternalDirectory(directory.toString()).files.single().let { sourceFile(it, it.path) }

        fun lineOfImport(prefix: String): Int = source.lines().indexOfFirst { it.startsWith(prefix) } + 1
        path shouldContain "a/x/X.kt"
        node.packageName shouldBe "a.x"
        declarations shouldBe setOf("X", "Registry", "helper", "CONSTANT", "Names")
        imports shouldBe
            listOf(
                SourceImport("a.y.Y", lineOfImport("import a.y.Y")),
                SourceImport("a.y.Outer.Inner", lineOfImport("import a.y.Outer.Inner")),
            )
    }

    /** One package of one source set of one module: the node of the import graph. */
    private data class PackageNode(val module: String, val sourceSet: String, val packageName: String)

    /** An import of a source file: the name as written, without an alias, and its line. */
    private data class SourceImport(val name: String, val line: Int)

    /**
     * A Kotlin source as the rule sees it.
     *
     * @property path the repository-relative path of the file, with `/` separators
     * @property node the package and source set the file belongs to
     * @property declarations the simple names of the top-level declarations of the file
     * @property imports the imports of the file
     */
    private data class SourceFile(
        val path: String,
        val node: PackageNode,
        val declarations: Set<String>,
        val imports: List<SourceImport>,
    )

    /** An import of [path] at [line] that makes package [from] depend on package [to]. */
    private data class ImportEdge(
        val from: PackageNode,
        val to: PackageNode,
        val path: String,
        val line: Int,
        val importName: String,
    ) {
        /** The report line of the import: source set, packages, then the place of the import. */
        fun report(): String =
            "[${from.module}/${from.sourceSet}] ${from.packageName} -> ${to.packageName}: $path:$line imports $importName"
    }

    /** A strongly connected set of [nodes] and the [edges] between them. */
    private data class PackageRing(val nodes: List<PackageNode>, val edges: List<ImportEdge>) {
        /** The failure text of the ring: its packages, then every import of the ring. */
        fun report(): String =
            (listOf(
                    "these packages form a ring: " +
                        nodes.joinToString { (val module, val sourceSet, val packageName) ->
                            "$module/$sourceSet $packageName"
                        },
                ) + edges.map { "  ${it.report()}" })
                .joinToString(separator = "\n")
    }

    /** The files of the repository as the rule sees them. */
    private fun repositoryFiles(): List<SourceFile> =
        ArchitectureScopes.kotlinSources().files.map { sourceFile(it, ArchitectureScopes.relativePath(it.path)) }

    /** The model of [file], to be reported under [path]. */
    private fun sourceFile(file: KoFileDeclaration, path: String): SourceFile =
        SourceFile(
            path = path,
            node = PackageNode(file.moduleName, file.sourceSetName, file.packagee?.name.orEmpty()),
            declarations =
                buildSet {
                    file.classesAndInterfacesAndObjects(includeNested = false, includeLocal = false).mapTo(this) {
                        it.name
                    }
                    file.functions(includeNested = false, includeLocal = false).mapTo(this) { it.name }
                    file.properties(includeNested = false).mapTo(this) { it.name }
                    file.typeAliases.mapTo(this) { it.name }
                },
            imports = file.imports.map { SourceImport(it.name, lineOf(it)) },
        )

    /** The line of [import], which Konsist reports at the end of its location as `path:line:column`. */
    private fun lineOf(import: KoImportDeclaration): Int {
        val match = checkNotNull(LOCATION.find(import.location)) { "Konsist reports no line for ${import.name}." }
        return match.groupValues[1].toInt()
    }

    /** A source of module `m`, source set `main` unless [sourceSet] says otherwise. */
    private fun source(
        path: String,
        packageName: String,
        declarations: Set<String>,
        imports: List<SourceImport> = emptyList(),
        sourceSet: String = "main",
    ): SourceFile = SourceFile(path, PackageNode("m", sourceSet, packageName), declarations, imports)

    /** Packages `p`, `q` and `r` of one source set, each importing the next, and `r` importing `p` when [closeLoop]. */
    private fun threePackages(closeLoop: Boolean): List<SourceFile> =
        listOf(
            source("m/src/main/kotlin/p/P.kt", "p", setOf("P"), listOf(SourceImport("q.Q", 1))),
            source("m/src/main/kotlin/q/Q.kt", "q", setOf("Q"), listOf(SourceImport("r.R", 1))),
            source(
                "m/src/main/kotlin/r/R.kt",
                "r",
                setOf("R"),
                if (closeLoop) listOf(SourceImport("p.P", 1)) else emptyList(),
            ),
        )

    /**
     * The edges of the import graph of [files]: one for each import that names a top-level declaration of the
     * repository, or a member of one, in a package or source set other than the one of the importing file.
     */
    private fun importEdges(files: List<SourceFile>): List<ImportEdge> {
        val owners =
            files
                .flatMap { (val node, val declarations) ->
                    declarations.map { qualifiedName(node.packageName, it) to node }
                }
                .groupBy({ it.first }, { it.second })
        return files.flatMap { (val path, val node, val imports) ->
            imports.flatMap { (val name, val line) ->
                ownersOf(name, owners).filter { it != node }.map { ImportEdge(node, it, path, line, name) }
            }
        }
    }

    /** The nodes that declare the longest dotted prefix of [importName] that some file declares, or none. */
    private fun ownersOf(importName: String, owners: Map<String, List<PackageNode>>): Set<PackageNode> =
        generateSequence(importName) { name -> name.substringBeforeLast('.', "").ifEmpty { null } }
            .firstNotNullOfOrNull { owners[it] }
            .orEmpty()
            .toSet()

    private fun qualifiedName(packageName: String, name: String): String =
        if (packageName.isEmpty()) name else "$packageName.$name"

    /**
     * The rings of the graph of [edges]: every strongly connected set of two or more packages, found from the set of
     * packages that each package reaches. A node is in the ring of another when each reaches the other. The result is
     * sorted, so a failure reads the same on every run.
     */
    private fun findRings(edges: List<ImportEdge>): List<PackageRing> {
        val successors = edges.groupBy({ it.from }, { it.to }).mapValues { it.value.toSet() }
        val reachable = successors.keys.associateWith { reachableFrom(it, successors) }
        return reachable.keys
            .asSequence()
            .map { node -> setOf(node) + reachable.getValue(node).filter { node in reachable[it].orEmpty() } }
            .filter { it.size > 1 }
            .toSet()
            .map { component ->
                PackageRing(
                    nodes = component.sortedWith(NODE_ORDER),
                    edges =
                        edges
                            .filter { (val from, val to) -> from in component && to in component }
                            .sortedWith(compareBy({ it.path }, { it.line }, { it.importName })),
                )
            }
            .sortedWith(compareBy(NODE_ORDER) { it.nodes.first() })
    }

    /** The packages that [start] reaches through one or more imports, by an iterative walk. */
    private fun reachableFrom(start: PackageNode, successors: Map<PackageNode, Set<PackageNode>>): Set<PackageNode> {
        val reached = mutableSetOf<PackageNode>()
        val pending = ArrayDeque(successors[start].orEmpty())
        while (pending.isNotEmpty()) {
            val node = pending.removeLast()
            if (reached.add(node)) pending.addAll(successors[node].orEmpty())
        }
        return reached
    }

    private companion object {
        /** The order of the packages in a report: module, source set, package. */
        val NODE_ORDER: Comparator<PackageNode> = compareBy({ it.module }, { it.sourceSet }, { it.packageName })

        /** The end of a Konsist location, `path:line:column`. */
        val LOCATION = Regex(""":(\d+):\s*\d+$""")
    }
}
