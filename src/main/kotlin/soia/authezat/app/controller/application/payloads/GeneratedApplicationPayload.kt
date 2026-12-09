package soia.authezat.app.controller.application.payloads

import io.swagger.v3.oas.annotations.media.Schema
import java.util.*

@Schema(description = "verified application information")
data class GeneratedApplicationPayload(
    @Schema(description = "application unique identifier")
    val uuid: UUID,
    @Schema(description = "application name")
    val name: String,
    @Schema(description = "list of role serial numbers associated with this application")
    val roleSrls: List<Long>,
)