package soia.authezat.domain.service.network.values

import soia.authezat.domain.service.base.BaseValue
import soia.authezat.infra.database.dolphin.network.NetworkPodEntity
import java.time.LocalDateTime
import java.util.*

data class NetworkPod(
    val name: String,
    val namespace: String,
    val labelMap: Map<String, String>,
    val ports: List<Int>,

    override val srl: Long,
    override val createdBy: UUID,
    override val createdAt: LocalDateTime,
    override val modifiedBy: UUID,
    override val modifiedAt: LocalDateTime,
) :
    BaseValue {

    constructor(pod: NetworkPodEntity) : this(
        name = pod.name,
        namespace = pod.namespace,
        labelMap = pod.labelMap,
        ports = pod.ports,

        srl = pod.srl,
        createdBy = pod.createdBy,
        createdAt = pod.createdAt,
        modifiedBy = pod.modifiedBy,
        modifiedAt = pod.modifiedAt,
    )

}