package soia.authezat.infra.asvault.apis.auth

data class AsvaultApproleReadResponse(
    val auth: Any?,
    val warnings: Any?,
    val wrapInfo: Any?,
    val data: Approle,
    val leaseDuration: Int,
    val renewable: Boolean,
    val leaseId: String,
) {
    data class Approle(
        val tokenTtl: Int,
        val tokenMaxTtl: Int,
        val secretIdTtl: Int,
        val secretIdNumUses: Int,
        val tokenPolicies: List<String>,
        val period: Int?,
        val bindSecretId: Boolean,
        val secretIdBoundCidrs: List<String>?,
    )
}