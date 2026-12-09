package soia.authezat.app.controller.session.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "payload for creating a session (login)")
data class SessionSavePayload(
    @Schema(description = "username", example = "johndoe")
    @field:NotBlank
    val username: String,
    @Schema(description = "password", minLength = 8, maxLength = 64)
    @field:NotBlank
    @Size(min = 8, max = 64)
    val password: String,
)