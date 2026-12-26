package soia.authezat.app.controller.session.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.log.annotations.Masked
import java.time.OffsetDateTime

@Schema(description = "session information")
data class SessionPayload(
    @Schema(description = "session key")
    @Masked
    val sessionKey: String,
    @Schema(description = "session expiration time")
    val expiredAt: OffsetDateTime
)