package soia.authezat.domain.service.vault

import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyRecord

interface PolicyService {

    fun create(name: String, records: List<AsvaultPolicyRecord>, token: String)

    fun delete(name: String, token: String)

}