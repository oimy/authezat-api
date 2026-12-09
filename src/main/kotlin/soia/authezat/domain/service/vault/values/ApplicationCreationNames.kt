package soia.authezat.domain.service.vault.values

data class ApplicationCreationNames(
    val approle: String,
    val approleIdPolicy: String,
    val secretPath: String,
    val secretMetadataPolicy: String,
    val secretReaderPolicy: String,
    val secretWriterPolicy: String,
    val k8sPath: String,
    val k8sMetadataPolicy: String,
    val k8sReaderPolicy: String,
    val k8sWriterPolicy: String,
)
