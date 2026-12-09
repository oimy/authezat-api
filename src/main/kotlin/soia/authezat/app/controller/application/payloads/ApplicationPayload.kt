package soia.authezat.app.controller.application.payloads

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "application information including API keys")
data class ApplicationPayload(
    @Schema(description = "application unique identifier")
    val uuid: UUID,
    @Schema(description = "application name")
    val name: String,
    @Schema(description = "application first API key")
    val firstKey: String,
    @Schema(description = "application second API key")
    val secondKey: String,
)