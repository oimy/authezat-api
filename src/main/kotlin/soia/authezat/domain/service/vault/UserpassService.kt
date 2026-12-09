package soia.authezat.domain.service.vault

import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassListResponse

interface UserpassService {

    fun login(username: String, password: String): String

    fun list(token: String): AsvaultUserpassListResponse

    fun assignPolicy(name: String, policyName: String, token: String)

    fun removePolicy(name: String, policyName: String, token: String)

}