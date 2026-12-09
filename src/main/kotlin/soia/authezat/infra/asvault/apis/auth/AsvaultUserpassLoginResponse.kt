package soia.authezat.infra.asvault.apis.auth

data class AsvaultUserpassLoginResponse(
    val requestId: String,
    val leaseId: String,
    val renewable: Boolean,
    val leaseDuration: Int,
    val auth: Auth,
) {
    data class Auth(
        val clientToken: String,
        val accessor: String,
        val policies: List<String>,
        val tokenPolicies: List<String>,
        val metadata: Map<String, Any>,
        val leaseDuration: Int,
        val renewable: Boolean,
        val entityId: String,
        val tokenType: String,
        val orphan: Boolean,
        val mfaRequirement: Any?,
        val numUses: Int,
    )
}