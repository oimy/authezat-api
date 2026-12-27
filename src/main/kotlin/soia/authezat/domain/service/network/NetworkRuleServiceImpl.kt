package soia.authezat.domain.service.network

import jakarta.persistence.EntityNotFoundException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.domain.service.network.values.NetworkRuleFetch
import soia.authezat.infra.database.dolphin.network.NetworkPodEntity
import soia.authezat.infra.database.dolphin.network.NetworkPodRepository
import soia.authezat.infra.database.dolphin.network.NetworkRuleEntity
import soia.authezat.infra.database.dolphin.network.NetworkRuleRepository
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol

@Service
class NetworkRuleServiceImpl(
    private val networkPodRepository: NetworkPodRepository,
    private val networkRuleRepository: NetworkRuleRepository,
) :
    NetworkRuleService {

    @Transactional
    override fun save(
        sourcePodSrl: Long,
        targetPodSrl: Long,
        protocol: NetworkProtocol,
        port: UShort,
    ) {
        val sourcePodEntity: NetworkPodEntity = networkPodRepository.findByIdOrNull(sourcePodSrl)
            ?: throw EntityNotFoundException()
        val targetPodEntity: NetworkPodEntity = networkPodRepository.findByIdOrNull(targetPodSrl)
            ?: throw EntityNotFoundException()

        val ruleEntity = NetworkRuleEntity(
            sourcePod = sourcePodEntity,
            targetPod = targetPodEntity,
            protocol = protocol,
            port = port
        )
        networkRuleRepository.save(ruleEntity)
    }

    @Transactional
    override fun poll(): NetworkRuleFetch? {
        val disabledRuleSrl: Long = networkRuleRepository.findSrlByNotEnabledForUpdateSkipLocked()
            ?: return null
        val ruleEntity: NetworkRuleEntity = networkRuleRepository.findBySrlFetch(disabledRuleSrl)
            ?: throw EntityNotFoundException()

        ruleEntity.enabled = true
        return NetworkRuleFetch(ruleEntity)
    }

    @Transactional(readOnly = true)
    override fun findAll(): List<NetworkRuleFetch> =
        networkRuleRepository.findAllFetch().map { NetworkRuleFetch(it) }


    @Transactional
    override fun delete(srl: Long) {
        val ruleEntity = networkRuleRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()

        networkRuleRepository.delete(ruleEntity)
    }

}