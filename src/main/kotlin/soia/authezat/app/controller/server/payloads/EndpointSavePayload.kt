package soia.authezat.app.controller.server.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.database.dolphin.server.enums.EndpointMethod

@Schema(description = "payload for saving an endpoint")
data class EndpointSavePayload(
    @Schema(description = "HTTP method")
    val method: EndpointMethod,
    @Schema(description = "endpoint path", example = "/api/v1/users")
    val path: String,
    @Schema(description = "endpoint detailed information")
    val detail: EndpointDetailSavePayload,
)