package soia.authezat.domain.service.vault

import org.springframework.stereotype.Service
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.sys.AsvaultSecretCreateResponse
import soia.authezat.infra.asvault.apis.sys.AsvaultSecretReadResponse

@Service
class K8sServiceImpl(private val asvaultClient: AsvaultClient) : K8sService {

    override fun create(path: String, data: Map<String, Any>, token: String): AsvaultSecretCreateResponse =
        asvaultClient.k8s
            .create(path = path, data = data, token = token)
            .execute()

    override fun read(path: String, token: String): AsvaultSecretReadResponse =
        asvaultClient.k8s
            .read(path = path, token = token)
            .execute()

    override fun delete(path: String, token: String) {
        this.getAllSubPaths(rootPath = path, token = token).forEach { subPath ->
            asvaultClient.k8s
                .deleteMetadata(path = subPath, token = token)
                .execute()
        }
    }

    private fun getAllSubPaths(rootPath: String, token: String): List<String> {
        val (directoryPaths, subPaths) = asvaultClient.k8s
            .list(path = rootPath, token = token)
            .execute()
            .data.keys.partition { it.endsWith("/") }

        val secretPaths = subPaths.map { rootPath + "/" + it.removePrefix("/") }
        if (directoryPaths.isEmpty()) {
            return secretPaths
        }

        val subSecretPaths = directoryPaths.flatMap {
            val directoryName = it.removeSuffix("/")
            getAllSubPaths(rootPath = "$rootPath/$directoryName", token = token)
        }
        return secretPaths + subSecretPaths
    }

}