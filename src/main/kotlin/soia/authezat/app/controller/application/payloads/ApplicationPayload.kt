package soia.authezat.app.controller.application.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.log.annotations.Masked
import java.util.UUID

@Schema(description = "application information including API keys")
data class ApplicationPayload(
    @Schema(description = "application unique identifier")
    val uuid: UUID,
    @Schema(description = "application name")
    val name: String,
    @Schema(description = "application first API key")
    @Masked
    val firstKey: String,
    @Schema(description = "application second API key")
    @Masked
    val secondKey: String,
)