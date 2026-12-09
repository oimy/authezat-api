package soia.authezat.infra.asvault.apis.sys

import java.time.OffsetDateTime

data class AsvaultSecretCreateResponse(
    val data: SecretDetail
) {
    data class SecretDetail(
        val createdTime: OffsetDateTime,
        val customMetadata: Map<String, String>?,
        val deletionTime: String,
        val destroyed: Boolean,
        val version: Int
    )
}