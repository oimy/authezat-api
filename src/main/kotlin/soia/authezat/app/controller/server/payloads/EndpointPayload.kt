package soia.authezat.app.controller.server.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.app.controller.access.payloads.RolePayload
import soia.authezat.infra.database.dolphin.server.enums.EndpointMethod

@Schema(description = "endpoint information")
data class EndpointPayload(
    @Schema(description = "endpoint serial number")
    val srl: Long,
    @Schema(description = "server serial number")
    val serverSrl: Long,
    @Schema(description = "HTTP method")
    val method: EndpointMethod,
    @Schema(description = "endpoint path")
    val path: String,
    @Schema(description = "roles assigned to this endpoint")
    val roles: List<RolePayload> = emptyList(),
)