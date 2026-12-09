package soia.authezat.app.controller.access.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "payload for creating a role")
data class RoleSavePayload(
    @Schema(description = "role name", example = "ADMIN")
    val name: String,
)