package soia.authezat.app.controller.application.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import soia.authezat.infra.log.annotations.Masked

@Schema(description = "payload for verifying an application")
data class ApplicationVerifyPayload(
    @Schema(description = "application name", example = "my-service")
    @field:NotBlank
    val name: String,
    @Schema(description = "application API key", example = "abc123def456")
    @field:NotBlank
    @Masked
    val key: String,
)