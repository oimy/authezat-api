package soia.authezat.domain.service.vault.values

import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyRecord

data class ApplicationCreationPolicies(
    val k8sMetadata: List<AsvaultPolicyRecord>,
    val k8sReader: List<AsvaultPolicyRecord>,
    val k8sWriter: List<AsvaultPolicyRecord>,
    val secretMetadata: List<AsvaultPolicyRecord>,
    val secretReader: List<AsvaultPolicyRecord>,
    val secretWriter: List<AsvaultPolicyRecord>,
)
