package soia.authezat.app.controller.access

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import jakarta.validation.constraints.Max
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.access.payloads.RoleUserRequestFetchUserPayload
import soia.authezat.app.controller.access.payloads.RoleUserRequestPayload
import soia.authezat.app.controller.access.payloads.RoleUserRequestSavePayload
import soia.authezat.domain.service.access.RoleUserRequestService
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import soia.authezat.infra.database.dolphin.base.enums.RequestStatus
import java.util.*

@RestController
@RequestMapping("/access/roles")
@Validated
class RoleUserRequestController(
    private val roleUserRequestService: RoleUserRequestService,
) {

    @Operation(summary = "request a role", description = "request access to a role")
    @PostMapping("/{roleSrl}/requests")
    @Audited
    fun save(
        @Parameter(description = "role serial number")
        @PathVariable roleSrl: Long,
        @RequestBody roleSave: RoleUserRequestSavePayload,
        @AuditedBy createdBy: UUID,
    ) =
        roleUserRequestService.save(
            roleSrl = roleSrl,
            accessType = roleSave.accessType,
            content = roleSave.content,
            createdBy = createdBy
        )

    @Operation(summary = "get outbound requests", description = "get role access requests sent by current user")
    @GetMapping("/requests/outbound")
    @Audited
    fun getOutboundRequests(
        @Parameter(description = "request statuses for search, multiple values can be provided separated by comma")
        @RequestParam statuses: Set<RequestStatus>,
        @AuditedBy createdBy: UUID,
    ): List<RoleUserRequestPayload> =
        roleUserRequestService.findAllByStatusInAndCreatedBy(statuses = statuses, createdBy = createdBy)
            .map {
                RoleUserRequestPayload(
                    srl = it.srl,
                    roleSrl = it.roleSrl,
                    accessType = it.accessType,
                    content = it.content,
                    status = it.status,
                    reason = it.reason,
                )
            }

    @Operation(summary = "get inbound requests", description = "get role access requests received by current user (as an approver)")
    @GetMapping("/requests/inbound")
    @Audited
    fun getInboundRequests(
        @Parameter(description = "request status for search")
        @RequestParam status: RequestStatus,
        @AuditedBy accessedBy: UUID,
    ): List<RoleUserRequestFetchUserPayload> =
        roleUserRequestService.findAllByStatusFetchUser(status = status, accessedBy = accessedBy)
            .map {
                RoleUserRequestFetchUserPayload(
                    srl = it.srl,
                    roleSrl = it.roleSrl,
                    userName = it.user.name,
                    accessType = it.accessType,
                    content = it.content,
                    status = it.status,
                    reason = it.reason,
                )
            }

    @Operation(summary = "approve a request", description = "approve a role access request")
    @PatchMapping("/requests/{requestSrl}/approve")
    @Audited
    fun accept(
        @PathVariable requestSrl: Long,
        @AuditedBy acceptedBy: UUID,
    ) =
        roleUserRequestService.accept(srl = requestSrl, acceptedBy = acceptedBy)

    @Operation(summary = "reject a request", description = "reject a role access request")
    @PatchMapping("/requests/{requestSrl}/reject")
    @Audited
    fun reject(
        @PathVariable requestSrl: Long,
        @Parameter(description = "rejected reason")
        @RequestParam @Max(255) reason: String,
        @AuditedBy rejectedBy: UUID,
    ) =
        roleUserRequestService.reject(srl = requestSrl, reason = reason, rejectedBy = rejectedBy)

    @Operation(summary = "delete a request", description = "delete a role access request")
    @DeleteMapping("/requests/{requestSrl}")
    @Audited
    fun delete(
        @PathVariable requestSrl: Long,
        @AuditedBy deletedBy: UUID,
    ) =
        roleUserRequestService.delete(srl = requestSrl, deletedBy = deletedBy)

}