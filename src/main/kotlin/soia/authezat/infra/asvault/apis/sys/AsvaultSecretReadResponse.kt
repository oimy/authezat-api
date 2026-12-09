package soia.authezat.infra.asvault.apis.sys

import java.time.OffsetDateTime


data class AsvaultSecretReadResponse(
    val data: SecretContent,
) {
    data class SecretContent(
        val data: Map<String, Any>,
        val metadata: SecretMetadata,
    )

    data class SecretMetadata(
        val createdTime: OffsetDateTime,
        val customMetadata: Map<String, String>,
        val deletionTime: String,
        val destroyed: Boolean,
        val version: Int,
    )
}