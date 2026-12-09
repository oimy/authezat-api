package soia.authezat.app.controller.application.payloads

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "payload for creating an application")
data class ApplicationSavePayload(
    @Schema(description = "application name", example = "my-service")
    @field:NotBlank
    val name: String
)