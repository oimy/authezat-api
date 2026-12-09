package soia.authezat.infra.asvault.models.auth

import org.springframework.http.HttpMethod
import soia.authezat.infra.asvault.AsvaultApi
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassListResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassLoginResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassReadResponse

class AsvaultUserpass(client: AsvaultClient) : AsvaultApi(client) {

    fun login(username: String, password: String) = request(
        method = HttpMethod.POST,
        path = "/auth/userpass/login/$username",
        responseType = AsvaultUserpassLoginResponse::class
    )
        .body("password", password)
        .build()

    fun read(username: String, token: String) = request(
        method = HttpMethod.GET,
        path = "/auth/userpass/users/$username",
        responseType = AsvaultUserpassReadResponse::class
    )
        .token(token)
        .build()

    fun list(token: String) = request(
        method = HttpMethod.GET,
        path = "/auth/userpass/users",
        responseType = AsvaultUserpassListResponse::class
    )
        .query("list", true)
        .token(token)
        .build()

    fun updatePolicies(username: String, policies: List<String>, token: String) = request(
        method = HttpMethod.POST,
        path = "/auth/userpass/users/$username/policies"
    )
        .token(token)
        .body("token_policies", policies)
        .build()

}