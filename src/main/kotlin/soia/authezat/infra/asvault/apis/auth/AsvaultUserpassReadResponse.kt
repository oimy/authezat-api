package soia.authezat.infra.asvault.apis.auth

data class AsvaultUserpassReadResponse(
    val requestId: String,
    val leaseId: String,
    val renewable: Boolean,
    val leaseDuration: Int,
    val data: UserDetail,
    val wrapInfo: Any?,
    val warnings: Any?,
    val auth: Any?,
) {
    data class UserDetail(
        val tokenBoundCidrs: List<String>,
        val tokenExplicitMaxTtl: Int,
        val tokenMaxTtl: Int,
        val tokenNoDefaultPolicy: Boolean,
        val tokenNumUses: Int,
        val tokenPeriod: Int,
        val tokenPolicies: List<String>,
        val tokenTtl: Int,
        val tokenType: String,
    )
}