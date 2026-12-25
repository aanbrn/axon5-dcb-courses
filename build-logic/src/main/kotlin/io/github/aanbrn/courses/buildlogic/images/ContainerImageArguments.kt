// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.images

import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.process.CommandLineArgumentProvider

/**
 * Hands the container images of the version catalog, and the optional external Axon Server address, to a test task as
 * system properties.
 *
 * The values are `@Input`s of the provider, so Gradle tracks them as inputs of the test task: a new image tag or digest
 * in the catalog, or another external address, re-runs the tests instead of reusing a cached result. A plain
 * `systemProperty(name, provider)` would hide that dependency from the task's cache key.
 *
 * The property names are a contract with the tests that read them. Every name is given in every run, the external
 * address with an empty value when it is absent, so that the reading side can prove that it reads exactly these names.
 * No test reads `ryuk`. It is given only so that a change of its image is an input of the test task: Testcontainers
 * takes the image from an environment variable, and Gradle does not track the environment of a test task as an input.
 */
abstract class ContainerImageArguments : CommandLineArgumentProvider {

    /** Full image references (tag and digest) by short name, such as `axonserver`. */
    @get:Input abstract val images: MapProperty<String, String>

    /** The address of an Axon Server that is already running, such as `localhost:8124`; absent to start a container. */
    @get:Input @get:Optional abstract val axonServerExternal: Property<String>

    /** @return one `-Dcourses.image.<name>=<reference>` per image, and `-Dcourses.axonserver.external=<address>` */
    override fun asArguments(): Iterable<String> {
        val imageArguments = images.get().toSortedMap().map { (name, reference) -> "-D$IMAGE_PREFIX$name=$reference" }
        return imageArguments + "-D$EXTERNAL_PROPERTY=${axonServerExternal.getOrElse("")}"
    }

    private companion object {
        const val IMAGE_PREFIX = "courses.image."
        const val EXTERNAL_PROPERTY = "courses.axonserver.external"
    }
}
