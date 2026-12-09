package soia.authezat.infra.asvault.models.sys

/**
 * {
 *   "request_id": "665f1e6f-9f95-bec2-26f3-f3aef0bc63fa",
 *   "lease_id": "",
 *   "renewable": false,
 *   "lease_duration": 0,
 *   "data": {
 *     "keys": [
 *       "ffdf/",
 *       "production"
 *     ]
 *   },
 *   "wrap_info": null,
 *   "warnings": null,
 *   "auth": null,
 *   "mount_type": "kv"
 * }
 */
data class AsvaultSecretListResponse(
    val requestId: String,
    val leaseId: String,
    val renewable: Boolean,
    val leaseDuration: Int,
    val data: SecretList,
    val wrapInfo: Any?,
    val warnings: Any?,
    val auth: Any?,
    val mountType: String
) {
    data class SecretList(
        val keys: List<String>
    )
}