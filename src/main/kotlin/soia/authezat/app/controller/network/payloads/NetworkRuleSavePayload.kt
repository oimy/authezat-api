package soia.authezat.app.controller.network.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol

@Schema(description = "payload for registering a network rule")
data class NetworkRuleSavePayload(
    @Schema(description = "serial number of the pod that sends traffic")
    val sourcePodSrl: Long,
    @Schema(description = "serial number of the pod that receives traffic")
    val targetPodSrl: Long,
    @Schema(description = "network protocol", example = "TCP")
    val protocol: NetworkProtocol,
    @field:Min(1)
    @field:Max(65535)
    @Schema(description = "target port", example = "8080")
    val port: Int,
)
