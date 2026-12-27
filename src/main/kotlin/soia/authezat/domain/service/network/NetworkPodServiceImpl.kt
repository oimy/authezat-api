package soia.authezat.domain.service.network

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.domain.service.network.values.NetworkPod
import soia.authezat.infra.database.dolphin.network.NetworkPodEntity
import soia.authezat.infra.database.dolphin.network.NetworkPodRepository

@Service
class NetworkPodServiceImpl(
    private val networkPodRepository: NetworkPodRepository,
) :
    NetworkPodService {

    @Transactional
    override fun save(
        name: String,
        namespace: String,
        labelMap: Map<String, String>,
        ports: List<Int>,
    ) {
        val podEntity = NetworkPodEntity(name = name, namespace = namespace, labelMap = labelMap, ports = ports)

        networkPodRepository.save(podEntity)
    }

    @Transactional(readOnly = true)
    override fun findAll(): List<NetworkPod> =
        networkPodRepository.findAll().map { NetworkPod(it) }

}