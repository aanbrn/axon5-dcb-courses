// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.serialization.coursesJsonMapper
import java.security.MessageDigest
import java.util.HexFormat
import org.axonframework.messaging.commandhandling.CommandMessage
import tools.jackson.databind.JsonNode
import tools.jackson.databind.MapperFeature
import tools.jackson.databind.cfg.JsonNodeFeature
import tools.jackson.databind.json.JsonMapper

private const val ALGORITHM = "SHA-256"
private const val ALGORITHM_LABEL = "sha-256"

/**
 * The mapper that writes the canonical JSON of a command payload.
 *
 * It is a copy of the project mapper, so a value type is written the way it is on the wire, with its keys sorted at
 * every level: properties alphabetically, and not creator parameters first (which would make the text depend on the
 * order of a constructor), and the properties of a JSON tree by name (which a tree read from bytes keeps in the order
 * of the document otherwise).
 */
private val canonicalMapper: JsonMapper =
    coursesJsonMapper()
        .rebuild()
        .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
        .disable(MapperFeature.SORT_CREATOR_PROPERTIES_FIRST)
        .enable(JsonNodeFeature.WRITE_PROPERTIES_SORTED)
        .build()

/**
 * The fingerprint of a command: what a key was first used with, so that a resend with the same payload can be told from
 * a reuse of the key for something else (D-09).
 *
 * The value is `<command qualified name>#sha-256:<lower-case hex>`, for example
 * `courses.RegisterStudent#sha-256:3a7b...`. The hex is the SHA-256 of the UTF-8 bytes of the canonical JSON of the
 * payload, whose property order and formatting never change it. The algorithm is part of the value, so that a later
 * algorithm can be told from this one in events that are already stored.
 *
 * The payload is read as it arrives: a typed command object (in memory) and the JSON bytes of a command that came over
 * Axon Server give the same fingerprint, because both are turned into a JSON tree and written with sorted keys.
 *
 * @param command the command message to fingerprint
 * @return the fingerprint of the command's type and payload
 */
fun fingerprintOf(command: CommandMessage): String {
    val tree: JsonNode =
        when (val payload = command.payload()) {
            is ByteArray -> canonicalMapper.readTree(payload)
            else -> canonicalMapper.valueToTree(payload)
        }
    val digest = MessageDigest.getInstance(ALGORITHM).digest(canonicalMapper.writeValueAsBytes(tree))
    return "${command.type().qualifiedName().fullName()}#$ALGORITHM_LABEL:${HexFormat.of().formatHex(digest)}"
}
