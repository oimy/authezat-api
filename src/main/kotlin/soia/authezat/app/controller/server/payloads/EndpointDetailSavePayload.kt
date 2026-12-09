package soia.authezat.app.controller.server.payloads

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "payload for saving endpoint detailed information")
data class EndpointDetailSavePayload(
    @Schema(description = "endpoint serial number")
    val endpointSrl: Long,
    @Schema(description = "OpenAPI operation ID")
    val operationId: String,
    @Schema(description = "operation summary")
    val summary: String? = null,
    @Schema(description = "operation description")
    val description: String? = null,
    @Schema(description = "operation tags")
    val tags: List<String>,
    @Schema(description = "operation variables")
    val variables: List<Map<String, Any>>,
    @Schema(description = "operation parameters")
    val parameters: List<Map<String, Any>>,
    @Schema(description = "operation request bodies")
    val requestBodies: List<Map<String, Any>>,
    @Schema(description = "operation response bodies")
    val responseBodies: List<Map<String, Any>>,
)