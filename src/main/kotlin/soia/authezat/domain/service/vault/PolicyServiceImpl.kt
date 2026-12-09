package soia.authezat.domain.service.vault

import org.springframework.stereotype.Service
import soia.authezat.infra.asvault.AsvaultClient
import soia.authezat.infra.asvault.apis.sys.AsvaultPolicyRecord

@Service
class PolicyServiceImpl(
    private val asvaultClient: AsvaultClient,
) :
    PolicyService {

    override fun create(name: String, records: List<AsvaultPolicyRecord>, token: String) =
        asvaultClient.policy
            .upsert(name = name, records = records, token = token)
            .execute()


    override fun delete(name: String, token: String) =
        asvaultClient.policy
            .delete(name = name, token = token)
            .execute()

}