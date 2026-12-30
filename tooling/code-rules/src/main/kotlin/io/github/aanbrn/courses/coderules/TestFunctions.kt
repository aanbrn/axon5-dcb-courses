// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration

/**
 * Whether a function is a test for the rules and the catalogues: it carries `@Test` or `@ParameterizedTest`.
 *
 * @return `true` for a test function
 */
fun KoFunctionDeclaration.isTest(): Boolean = hasAnnotationWithName("Test", "ParameterizedTest")
