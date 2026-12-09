package soia.authezat.app.controller.access.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import soia.authezat.infra.database.dolphin.access.enums.RoleUserAccessType

@Schema(description = "payload for requesting role access")
data class RoleUserRequestSavePayload(
    @Schema(description = "access type (e.g. READ, WRITE, ADMIN)")
    val accessType: RoleUserAccessType,
    @Schema(description = "request content/reason", maxLength = 256)
    @Max(256)
    val content: String,
)
