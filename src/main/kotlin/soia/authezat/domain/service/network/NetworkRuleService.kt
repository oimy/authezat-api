package soia.authezat.domain.service.network

import soia.authezat.domain.service.network.values.NetworkRuleFetch
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol

interface NetworkRuleService {

    fun save(sourcePodSrl: Long, targetPodSrl: Long, protocol: NetworkProtocol, port: UShort)

    fun poll(): NetworkRuleFetch?

    fun findAll(): List<NetworkRuleFetch>

    fun delete(srl: Long)

}