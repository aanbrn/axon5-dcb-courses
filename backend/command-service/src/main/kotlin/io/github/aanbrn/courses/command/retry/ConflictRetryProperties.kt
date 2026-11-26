// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.time.Duration
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("courses.command.retry")
data class ConflictRetryProperties(
    val base: Duration = Duration.ofMillis(5),
    val cap: Duration = Duration.ofMillis(250),
    val maxRetries: Int = 25,
)
