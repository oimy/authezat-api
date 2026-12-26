package soia.authezat.app.controller.session.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.log.annotations.Masked
import java.time.OffsetDateTime
import java.util.UUID

@Schema(description = "authenticated session information")
data class GeneratedSessionPayload(
    @Schema(description = "session authentication key")
    @Masked
    val sessionKey: String,
    @Schema(description = "session expiration time")
    val expiredAt: OffsetDateTime,
    @Schema(description = "authenticated user's unique identifier")
    val userId: UUID,
    @Schema(description = "authenticated user's name")
    val userName: String,
    @Schema(description = "list of role serial numbers assigned to the user")
    val roleSrls: List<Long>,
)