package soia.authezat.domain.service.vault

import org.springframework.stereotype.Service
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleGenerateSecretIdResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleListResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadRoleIdResponse

@Service
class ApproleServiceImpl(
    private val asvaultClient: AsvaultClient,
) :
    ApproleService {

    override fun create(name: String, token: String) {
        asvaultClient.approle.upsert(
            roleName = name, token = token, detail = mapOf(
                "token_type" to "batch",
                "token_policies" to listOf("default"),
                "bind_secret_id" to true,
            )
        )
            .execute()
    }

    override fun getRoleId(name: String, token: String): AsvaultApproleReadRoleIdResponse =
        asvaultClient.approle.readRoleId(
            roleName = name,
            token = token,
        )
            .execute()

    override fun generateWrappedSecretId(name: String, token: String): AsvaultApproleGenerateSecretIdResponse =
        asvaultClient.approle.generateWrappedSecretId(
            roleName = name,
            token = token,
            ttl = 600,
            numUses = 1
        )
            .execute()

    override fun removePolicy(name: String, policyName: String, token: String) {
        val approle: AsvaultApproleReadResponse = asvaultClient.approle
            .read(roleName = name, token = token)
            .execute()
        if (!approle.data.tokenPolicies.contains(policyName)) {
            return
        }

        val newPolicies: List<String> = approle.data.tokenPolicies - listOf(policyName).toSet()
        asvaultClient.approle
            .updatePolicies(roleName = name, newPolicies, token = token)
            .execute()
    }

    override fun read(name: String, token: String): AsvaultApproleReadResponse =
        asvaultClient.approle
            .read(roleName = name, token = token)
            .execute()

    override fun list(token: String): AsvaultApproleListResponse =
        asvaultClient.approle
            .list(token = token)
            .execute()

    override fun assignPolicy(name: String, policyName: String, token: String) {
        val approle = this.read(name = name, token = token)
        if (approle.data.tokenPolicies.contains(policyName)) {
            return
        }

        val newPolicies: List<String> = approle.data.tokenPolicies + listOf(policyName)
        asvaultClient.approle.updatePolicies(roleName = name, policies = newPolicies, token = token)
            .execute()
    }

    override fun delete(name: String, token: String) {
        asvaultClient.approle.delete(roleName = name, token = token)
            .execute()
    }

}