package soia.authezat.app.controller.account.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.log.annotations.Masked

@Schema(description = "payload for modifying user information")
data class UserModifyPayload(
    @Schema(description = "new user name", example = "Jane Doe")
    val name: String,
    @Schema(description = "new user email", example = "jane@example.com")
    @Masked
    val email: String,
)