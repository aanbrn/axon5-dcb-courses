// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication

/**
 * The command service: the Spring Boot application that handles the commands of the courses domain (D-28).
 *
 * Spring Boot and the Axoniq starter discover the command slices by their stereotypes, and
 * [CommandServiceConfiguration] adds the wiring that the slices rely on. Commands arrive through Axon Server, not over
 * HTTP: the only HTTP surface of the service is the health endpoints of the actuator.
 *
 * `proxyBeanMethods = false` keeps the application class final without the Kotlin Spring plugin, because no bean method
 * of the service calls another one.
 */
@SpringBootApplication(proxyBeanMethods = false) class CommandServiceApplication

/**
 * Starts the command service.
 *
 * It calls the array overload of [SpringApplication.run], which passes the arguments on as they are, where the vararg
 * call of `runApplication` copies them.
 *
 * @param args the command-line arguments, which Spring Boot reads as properties
 */
fun main(args: Array<String>) {
    SpringApplication.run(arrayOf(CommandServiceApplication::class.java), args)
}
