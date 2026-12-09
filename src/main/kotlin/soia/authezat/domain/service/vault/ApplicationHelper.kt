package soia.authezat.domain.service.vault

import soia.authezat.domain.service.vault.values.ApplicationCreationNames
import soia.authezat.domain.service.vault.values.ApplicationCreationPolicies
import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyCapability
import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyRecord

class ApplicationHelper {

    companion object {
        fun getCreationNames(applicationName: String) =
            ApplicationCreationNames(
                approle = "$applicationName-app",
                approleIdPolicy = "approle-id-$applicationName",
                secretPath = "/$applicationName",
                secretMetadataPolicy = "secret-metadata-$applicationName",
                secretReaderPolicy = "secret-reader-$applicationName",
                secretWriterPolicy = "secret-writer-$applicationName",
                k8sPath = "/$applicationName",
                k8sMetadataPolicy = "k8s-metadata-$applicationName",
                k8sReaderPolicy = "k8s-reader-$applicationName",
                k8sWriterPolicy = "k8s-writer-$applicationName",
            )

        fun getCreationPolicies(applicationName: String, secretPath: String, k8sPath: String) =
            ApplicationCreationPolicies(
                k8sMetadata = createK8sMetadataPolicyRecords(name = applicationName),
                k8sReader = createK8sReaderPolicyRecords(secretPath = secretPath),
                k8sWriter = createK8sWriterPolicyRecords(secretPath = secretPath),
                secretMetadata = createSecretMetadataPolicyRecords(name = applicationName),
                secretReader = createSecretReaderPolicyRecords(secretPath = secretPath),
                secretWriter = createSecretWriterPolicyRecords(secretPath = secretPath),
            )

        private fun createK8sMetadataPolicyRecords(name: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "k8s/metadata/$name",
                    capabilities = listOf(AsvaultPolicyCapability.LIST)
                ),
                AsvaultPolicyRecord(
                    path = "k8s/metadata/$name/*",
                    capabilities = listOf(AsvaultPolicyCapability.LIST, AsvaultPolicyCapability.READ)
                ),
            )

        private fun createK8sReaderPolicyRecords(secretPath: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "k8s/data$secretPath",
                    capabilities = listOf(AsvaultPolicyCapability.READ)
                ),
                AsvaultPolicyRecord(
                    path = "k8s/data$secretPath/*",
                    capabilities = listOf(AsvaultPolicyCapability.READ)
                ),
            )

        private fun createK8sWriterPolicyRecords(secretPath: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "k8s/data$secretPath",
                    capabilities = listOf(AsvaultPolicyCapability.CREATE, AsvaultPolicyCapability.UPDATE)
                ),
                AsvaultPolicyRecord(
                    path = "k8s/data$secretPath/*",
                    capabilities = listOf(AsvaultPolicyCapability.CREATE, AsvaultPolicyCapability.UPDATE)
                )
            )

        private fun createSecretMetadataPolicyRecords(name: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "secret/metadata/$name",
                    capabilities = listOf(AsvaultPolicyCapability.LIST)
                ),
                AsvaultPolicyRecord(
                    path = "secret/metadata/$name/*",
                    capabilities = listOf(AsvaultPolicyCapability.LIST, AsvaultPolicyCapability.READ)
                ),
            )

        private fun createSecretReaderPolicyRecords(secretPath: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "secret/data$secretPath",
                    capabilities = listOf(AsvaultPolicyCapability.READ)
                ),
                AsvaultPolicyRecord(
                    path = "secret/data$secretPath/*",
                    capabilities = listOf(AsvaultPolicyCapability.READ)
                ),
            )

        private fun createSecretWriterPolicyRecords(secretPath: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "secret/data$secretPath",
                    capabilities = listOf(AsvaultPolicyCapability.CREATE, AsvaultPolicyCapability.UPDATE)
                ),
                AsvaultPolicyRecord(
                    path = "secret/data$secretPath/*",
                    capabilities = listOf(AsvaultPolicyCapability.CREATE, AsvaultPolicyCapability.UPDATE)
                )
            )

        private fun createApproleIdPolicyRecords(approleName: String): List<AsvaultPolicyRecord> =
            listOf(
                AsvaultPolicyRecord(
                    path = "auth/approle/role/$approleName/role-id",
                    capabilities = listOf(AsvaultPolicyCapability.READ)
                ),
                AsvaultPolicyRecord(
                    path = "auth/approle/role/$approleName/secret-id",
                    capabilities = listOf(AsvaultPolicyCapability.CREATE, AsvaultPolicyCapability.UPDATE),
                    options = mapOf("min_wrapping_ttl" to "60s", "max_wrapping_ttl" to "600s")
                )
            )
    }

}