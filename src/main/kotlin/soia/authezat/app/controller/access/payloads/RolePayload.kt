package soia.authezat.app.controller.access.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "role information")
data class RolePayload(
    @Schema(description = "role serial number")
    val srl: Long,
    @Schema(description = "role name")
    val name: String,
)