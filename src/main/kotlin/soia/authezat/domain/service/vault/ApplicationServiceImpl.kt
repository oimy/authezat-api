package soia.authezat.domain.service.vault

import org.springframework.stereotype.Service
import soia.authezat.domain.service.vault.values.ApplicationCreationNames
import soia.authezat.domain.service.vault.values.ApplicationCreationPolicies

@Service("VaultApplicationService")
class ApplicationServiceImpl(
    private val approleService: ApproleService,
    private val secretService: SecretService,
    private val k8sService: K8sService,
    private val policyService: PolicyService,
    private val userpassService: UserpassService,
) :
    ApplicationService {

    override fun create(name: String, usernames: List<String>, token: String) {
        val names: ApplicationCreationNames = ApplicationHelper.getCreationNames(
            applicationName = name
        )
        val policies: ApplicationCreationPolicies = ApplicationHelper.getCreationPolicies(
            applicationName = name,
            secretPath = names.secretPath,
            k8sPath = names.k8sPath
        )

        try {
            approleService.create(name = names.approle, token = token)
            secretService.create(path = "${names.secretPath}/production", data = mapOf("hello" to name), token = token)
            k8sService.create(path = "${names.k8sPath}/deployment", data = mapOf("hello" to name), token = token)
            policyService.create(name = names.secretMetadataPolicy, records = policies.secretMetadata, token = token)
            policyService.create(name = names.secretReaderPolicy, records = policies.secretReader, token = token)
            policyService.create(name = names.secretWriterPolicy, records = policies.secretWriter, token = token)
            policyService.create(name = names.k8sMetadataPolicy, records = policies.k8sMetadata, token = token)
            policyService.create(name = names.k8sReaderPolicy, records = policies.k8sReader, token = token)
            policyService.create(name = names.k8sWriterPolicy, records = policies.k8sWriter, token = token)
            approleService.assignPolicy(name = names.approle, policyName = names.secretReaderPolicy, token = token)
            usernames.forEach { username ->
                userpassService.assignPolicy(name = username, policyName = names.secretMetadataPolicy, token = token)
                userpassService.assignPolicy(name = username, policyName = names.secretReaderPolicy, token = token)
                userpassService.assignPolicy(name = username, policyName = names.secretWriterPolicy, token = token)
                userpassService.assignPolicy(name = username, policyName = names.approleIdPolicy, token = token)
            }
        } catch (e: Exception) {
            this.deleteByNames(creationNames = names, token = token)
            throw e
        }
    }

    override fun list(token: String): List<String> = approleService.list(token = token)
        .data.keys
        .map { it.replace("-app", "") }

    override fun delete(name: String, token: String) {
        val names: ApplicationCreationNames = ApplicationHelper.getCreationNames(name)

        this.deleteByNames(creationNames = names, token = token)
    }

    private fun deleteByNames(
        creationNames: ApplicationCreationNames,
        token: String,
    ) {
        try {
            approleService.delete(name = creationNames.approle, token = token)
            secretService.delete(path = creationNames.secretPath, token = token)
            k8sService.delete(path = creationNames.k8sPath, token = token)
            policyService.delete(name = creationNames.secretMetadataPolicy, token = token)
            policyService.delete(name = creationNames.secretReaderPolicy, token = token)
            policyService.delete(name = creationNames.secretWriterPolicy, token = token)
            policyService.delete(name = creationNames.k8sMetadataPolicy, token = token)
            policyService.delete(name = creationNames.k8sReaderPolicy, token = token)
            policyService.delete(name = creationNames.k8sWriterPolicy, token = token)
            policyService.delete(name = creationNames.approleIdPolicy, token = token)
        } catch (_: Exception) {
        }
    }

}