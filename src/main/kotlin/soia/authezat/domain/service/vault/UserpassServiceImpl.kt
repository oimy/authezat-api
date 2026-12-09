package soia.authezat.domain.service.vault

import org.springframework.stereotype.Service
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassListResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassLoginResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultUserpassReadResponse

@Service
class UserpassServiceImpl(private val asvaultClient: AsvaultClient) : UserpassService {

    override fun login(username: String, password: String): String {
        val loginResponse: AsvaultUserpassLoginResponse = asvaultClient.userpass
            .login(username = username, password = password)
            .execute()

        return loginResponse.auth.clientToken
    }

    override fun list(token: String): AsvaultUserpassListResponse =
        asvaultClient.userpass
            .list(token = token)
            .execute()

    override fun assignPolicy(name: String, policyName: String, token: String) {
        val user: AsvaultUserpassReadResponse = asvaultClient.userpass
            .read(username = name, token = token)
            .execute()
        if (user.data.tokenPolicies.contains(policyName)) {
            return
        }

        val newPolicies: List<String> = user.data.tokenPolicies + listOf(policyName)
        asvaultClient.userpass
            .updatePolicies(username = name, policies = newPolicies, token = token)
            .execute()
    }

    override fun removePolicy(name: String, policyName: String, token: String) {
        val user: AsvaultUserpassReadResponse = asvaultClient.userpass
            .read(username = name, token = token)
            .execute()
        if (!user.data.tokenPolicies.contains(policyName)) {
            return
        }

        val newPolicies: List<String> = user.data.tokenPolicies - listOf(policyName).toSet()
        asvaultClient.userpass
            .updatePolicies(username = name, policies = newPolicies, token = token)
            .execute()
    }

}