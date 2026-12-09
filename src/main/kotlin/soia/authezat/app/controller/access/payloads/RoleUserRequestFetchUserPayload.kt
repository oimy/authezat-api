package soia.authezat.app.controller.access.payloads

import io.swagger.v3.oas.annotations.media.Schema
import soia.authezat.infra.database.dolphin.access.enums.RoleUserAccessType
import soia.authezat.infra.database.dolphin.base.enums.RequestStatus

@Schema(description = "detailed role access request information including user details")
data class RoleUserRequestFetchUserPayload(
    @Schema(description = "request serial number")
    val srl: Long,
    @Schema(description = "role serial number")
    val roleSrl: Long,
    @Schema(description = "requesting user's name")
    val userName: String,
    @Schema(description = "requested access type")
    val accessType: RoleUserAccessType,
    @Schema(description = "request content/reason")
    val content: String,
    @Schema(description = "request status")
    val status: RequestStatus,
    @Schema(description = "rejection reason, if applicable")
    val reason: String?,
)
