package soia.authezat.app.controller.server.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "payload for registering a server")
data class ServerModifyPayload(
    @Schema(description = "server base URL", example = "https://auth.example.com")
    val url: String,
    @Schema(description = "server version", example = "1")
    val version: Short,
)