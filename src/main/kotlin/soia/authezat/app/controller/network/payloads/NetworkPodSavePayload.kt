package soia.authezat.app.controller.network.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "payload for registering a network pod")
data class NetworkPodSavePayload(
    @Schema(description = "pod name", example = "authezat-api")
    val name: String,
    @Schema(description = "pod namespace", example = "default")
    val namespace: String,
    @Schema(description = "labels used to select the pod", example = "{\"app\": \"authezat-api\"}")
    val labelMap: Map<String, String>,
    @Schema(description = "ports exposed by the pod", example = "[8080]")
    val ports: List<Int>,
)
