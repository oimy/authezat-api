package soia.authezat.app.controller.account.payloads

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "identified user information")
data class IdentifiedUserPayload(
    @Schema(description = "user unique identifier")
    val uuid: UUID,
    @Schema(description = "user name")
    val name: String,
)