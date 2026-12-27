package soia.authezat.domain.service.network.values

import soia.authezat.domain.service.base.BaseValue
import soia.authezat.infra.database.dolphin.network.NetworkRuleEntity
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol
import java.time.LocalDateTime
import java.util.*

data class NetworkRuleFetch(
    val sourcePod: NetworkPod,
    val targetPod: NetworkPod,
    val protocol: NetworkProtocol,
    val port: UShort,

    override val srl: Long,
    override val createdBy: UUID,
    override val createdAt: LocalDateTime,
    override val modifiedBy: UUID,
    override val modifiedAt: LocalDateTime,
) :
    BaseValue {

    constructor(job: NetworkRuleEntity) : this(
        sourcePod = NetworkPod(job.sourcePod),
        targetPod = NetworkPod(job.targetPod),
        protocol = job.protocol,
        port = job.port,

        srl = job.srl,
        createdBy = job.createdBy,
        createdAt = job.createdAt,
        modifiedBy = job.modifiedBy,
        modifiedAt = job.modifiedAt,
    )

}