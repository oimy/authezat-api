package soia.authezat.app.controller.server.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "server information")
data class ServerPayload(
    @Schema(description = "server serial number")
    val srl: Long,
    @Schema(description = "server name")
    val name: String,
    @Schema(description = "server base URL")
    val url: String,
    @Schema(description = "server version")
    val version: Short
)