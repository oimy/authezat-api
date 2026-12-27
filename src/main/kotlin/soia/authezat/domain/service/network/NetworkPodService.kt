package soia.authezat.domain.service.network

import soia.authezat.domain.service.network.values.NetworkPod

interface NetworkPodService {

    fun save(name: String, namespace: String, labelMap: Map<String, String>, ports: List<Int>)

    fun findAll(): List<NetworkPod>

}