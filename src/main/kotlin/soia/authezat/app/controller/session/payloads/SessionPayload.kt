package soia.authezat.app.controller.session.payloads

import io.swagger.v3.oas.annotations.media.Schema
import java.time.OffsetDateTime

@Schema(description = "session information")
data class SessionPayload(
    @Schema(description = "session key")
    val sessionKey: String,
    @Schema(description = "session expiration time")
    val expiredAt: OffsetDateTime
)