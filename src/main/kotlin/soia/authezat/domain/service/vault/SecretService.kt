package soia.authezat.domain.service.vault

import soia.authezat.infra.asvault.apis.sys.AsvaultSecretCreateResponse
import soia.authezat.infra.asvault.apis.sys.AsvaultSecretReadResponse

interface SecretService {

    fun create(path: String, data: Map<String, Any>, token: String): AsvaultSecretCreateResponse

    fun read(path: String, token: String): AsvaultSecretReadResponse

    fun delete(path: String, token: String)

}