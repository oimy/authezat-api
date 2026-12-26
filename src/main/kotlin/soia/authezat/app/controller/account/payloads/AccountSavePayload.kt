package soia.authezat.app.controller.account.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import soia.authezat.infra.log.annotations.Masked

@Schema(description = "payload for creating a user account")
data class AccountSavePayload(
    @Schema(description = "username", example = "johndoe")
    @field:NotBlank
    val username: String,
    @Schema(description = "password", minLength = 8, maxLength = 64)
    @field:NotBlank
    @Size(min = 8, max = 64)
    @Masked
    val password: String,
    @Schema(description = "user full name", example = "John Doe")
    @field:NotBlank
    val name: String,
    @Schema(description = "user email address", example = "john@example.com")
    @field:NotBlank
    @Masked
    val email: String,
)