package soia.authezat.infra.asvault.models.sys

import org.springframework.http.HttpMethod
import soia.authezat.infra.asvault.AsvaultApi
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyRecord

class AsvaultPolicy(client: AsvaultClient) : AsvaultApi(client) {

    fun upsert(name: String, records: List<AsvaultPolicyRecord>, token: String) =
        this.request(
            method = HttpMethod.POST,
            path = "/sys/policy/$name"
        )
            .body("policy", records.joinToString(separator = "\n") { it.toHcl() })
            .token(token)
            .build()

    fun delete(name: String, token: String) =
        this.request(
            method = HttpMethod.DELETE,
            path = "/sys/policy/$name"
        )
            .token(token)
            .build()

}