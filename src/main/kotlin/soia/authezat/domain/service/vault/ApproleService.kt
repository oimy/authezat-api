package soia.authezat.domain.service.vault

import soia.authezat.infra.asvault.apis.auth.AsvaultApproleGenerateSecretIdResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleListResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadResponse
import soia.authezat.infra.asvault.apis.auth.AsvaultApproleReadRoleIdResponse

interface ApproleService {

    fun create(name: String, token: String)

    fun read(name: String, token: String): AsvaultApproleReadResponse

    fun list(token: String): AsvaultApproleListResponse

    fun assignPolicy(name: String, policyName: String, token: String)

    fun removePolicy(name: String, policyName: String, token: String)

    fun delete(name: String, token: String)

    fun getRoleId(name: String, token: String): AsvaultApproleReadRoleIdResponse

    fun generateWrappedSecretId(name: String, token: String): AsvaultApproleGenerateSecretIdResponse

}