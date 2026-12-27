package soia.authezat.infra.database.dolphin.network

import jakarta.persistence.*
import soia.authezat.infra.database.dolphin.base.JobEntity
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol

@Entity
@Table(name = "network_rule_apply_job")
class NetworkRuleApplyJobEntity(
    @JoinColumn(name = "source_pod_srl", nullable = false, updatable = false)
    @ManyToOne(optional = false)
    var sourcePod: NetworkPodEntity,

    @JoinColumn(name = "target_pod_srl", nullable = false, updatable = false)
    @ManyToOne(optional = false)
    var targetPod: NetworkPodEntity,

    @Enumerated(EnumType.STRING)
    var protocol: NetworkProtocol = NetworkProtocol.TCP,

    var port: UShort,
) :
    JobEntity()