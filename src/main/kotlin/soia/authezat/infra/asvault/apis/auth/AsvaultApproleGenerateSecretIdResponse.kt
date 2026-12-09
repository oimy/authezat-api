package soia.authezat.infra.asvault.apis.auth

data class AsvaultApproleGenerateSecretIdResponse(
    val auth: Any?,
    val warnings: Any?,
    val wrapInfo: Any?,
    val data: SecretId,
    val leaseDuration: Int,
    val renewable: Boolean,
    val leaseId: String,
) {
    data class SecretId(
        val secretId: String,
        val secretIdAccessor: String,
        val secretIdTtl: Int,
        val secretIdNumUses: Int,
    )
}