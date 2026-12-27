package soia.authezat.app.controller.network.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.domain.service.network.values.NetworkRuleFetch
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol

@Schema(description = "network rule information")
data class NetworkRulePayload(
    @Schema(description = "network rule serial number")
    val srl: Long,
    @Schema(description = "pod that sends traffic")
    val sourcePod: NetworkPodPayload,
    @Schema(description = "pod that receives traffic")
    val targetPod: NetworkPodPayload,
    @Schema(description = "network protocol")
    val protocol: NetworkProtocol,
    @Schema(description = "target port")
    val port: Int,
) {

    constructor(rule: NetworkRuleFetch) : this(
        srl = rule.srl,
        sourcePod = NetworkPodPayload(rule.sourcePod),
        targetPod = NetworkPodPayload(rule.targetPod),
        protocol = rule.protocol,
        port = rule.port.toInt(),
    )

}
