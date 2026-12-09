package soia.authezat.infra.asvault.models.auth

import org.springframework.http.HttpMethod
import soia.authezat.infra.asvault.AsvaultApi
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleGenerateSecretIdResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleListResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadRoleIdResponse

class AsvaultApprole(client: AsvaultClient) : AsvaultApi(client) {

    fun upsert(roleName: String, token: String, detail: Map<String, Any> = mapOf()) = request(
        method = HttpMethod.POST,
        path = "/auth/approle/role/$roleName"
    )
        .token(token)
        .body(detail)
        .build()

    fun read(roleName: String, token: String) = request(
        method = HttpMethod.GET,
        path = "/auth/approle/role/$roleName",
        responseType = AsvaultApproleReadResponse::class
    )
        .token(token)
        .build()

    fun list(token: String) = request(
        method = HttpMethod.GET,
        path = "/auth/approle/role",
        responseType = AsvaultApproleListResponse::class
    )
        .query("list", true)
        .token(token)
        .build()

    fun delete(roleName: String, token: String) = request(
        method = HttpMethod.DELETE,
        path = "/auth/approle/role/$roleName",
    )
        .token(token)
        .build()

    fun updatePolicies(roleName: String, policies: List<String>, token: String) = request(
        method = HttpMethod.POST,
        path = "/auth/approle/role/$roleName/policies"
    )
        .token(token)
        .body("token_policies", policies)
        .build()

    fun readRoleId(roleName: String, token: String) = request(
        method = HttpMethod.GET,
        path = "/auth/approle/role/$roleName/role-id",
        responseType = AsvaultApproleReadRoleIdResponse::class
    )
        .token(token)
        .build()

    fun generateWrappedSecretId(roleName: String, ttl: Int, numUses: Int, token: String) = request(
        method = HttpMethod.POST,
        path = "/auth/approle/role/$roleName/secret-id",
        responseType = AsvaultApproleGenerateSecretIdResponse::class
    )
        .body("ttl", ttl)
        .body("num_uses", numUses)
        .token(token)
        .build()

}