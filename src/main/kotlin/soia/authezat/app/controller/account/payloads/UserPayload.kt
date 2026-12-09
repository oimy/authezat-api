package soia.authezat.app.controller.account.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "user information")
data class UserPayload(
    @Schema(description = "user serial number")
    val srl: Long,
    @Schema(description = "user name")
    val name: String,
    @Schema(description = "user email")
    val email: String,
)