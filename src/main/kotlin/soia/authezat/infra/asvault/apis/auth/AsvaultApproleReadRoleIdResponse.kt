package soia.authezat.infra.asvault.apis.auth

data class AsvaultApproleReadRoleIdResponse(
    val auth: Any?,
    val warnings: Any?,
    val wrapInfo: Any?,
    val data: RoleId,
    val leaseDuration: Int,
    val renewable: Boolean,
    val leaseId: String,
) {
    data class RoleId(
        val roleId: String,
    )
}