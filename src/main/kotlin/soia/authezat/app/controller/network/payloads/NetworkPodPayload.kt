package soia.authezat.app.controller.network.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.domain.service.network.values.NetworkPod

@Schema(description = "network pod information")
data class NetworkPodPayload(
    @Schema(description = "network pod serial number")
    val srl: Long,
    @Schema(description = "pod name")
    val name: String,
    @Schema(description = "pod namespace")
    val namespace: String,
    @Schema(description = "labels used to select the pod")
    val labelMap: Map<String, String>,
    @Schema(description = "ports exposed by the pod")
    val ports: List<Int>,
) {

    constructor(pod: NetworkPod) : this(
        srl = pod.srl,
        name = pod.name,
        namespace = pod.namespace,
        labelMap = pod.labelMap,
        ports = pod.ports,
    )

}
