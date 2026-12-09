package soia.authezat.app.controller.server

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.access.payloads.RolePayload
import soia.authezat.app.controller.server.payloads.EndpointDetailPayload
import soia.authezat.app.controller.server.payloads.EndpointDetailSavePayload
import soia.authezat.app.controller.server.payloads.EndpointPayload
import soia.authezat.app.utils.asLocal
import soia.authezat.domain.service.server.EndpointService
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import java.time.OffsetDateTime
import java.util.*

@RestController
@RequestMapping("/server/endpoints")
class EndpointController(
    private val endpointService: EndpointService,
) {

    @Operation(summary = "find all endpoints", description = "find all endpoints modified after a specific time")
    @GetMapping
    fun findAllByModifiedAtGreaterThenFetchRole(
        @Parameter(description = "endpoints that was modified after this datetime. modified time in ISO-8601 format, e.g., 2023-01-01T00:00:00Z")
        @RequestParam afterModifiedAt: OffsetDateTime): List<EndpointPayload> =
        endpointService.findAllByModifiedAtGreaterThenFetchRole(afterModifiedAt = afterModifiedAt.asLocal())
            .map { endpoint ->
                val roles: List<RolePayload> = endpoint.roles.map { RolePayload(srl = it.srl, name = it.name) }
                EndpointPayload(
                    srl = endpoint.srl,
                    serverSrl = endpoint.serverSrl,
                    method = endpoint.method,
                    path = endpoint.path,
                    roles = roles
                )
            }

    @Operation(summary = "get roles of an endpoint", description = "get roles assigned to an endpoint by serial number")
    @GetMapping("/{endpointSrl}/roles")
    fun getRolesBySrl(@PathVariable endpointSrl: Long): List<RolePayload> =
        endpointService.findBySrlFetchRole(endpointSrl).roles.map { RolePayload(srl = it.srl, name = it.name) }

    @Operation(summary = "get endpoint detail", description = "get detailed information about an endpoint")
    @GetMapping("/{endpointSrl}/detail")
    fun getDetailOrNull(@PathVariable endpointSrl: Long): EndpointDetailPayload? =
        endpointService.getDetailOrNull(endpointSrl)?.let {
            EndpointDetailPayload(
                endpointSrl = it.endpointSrl,
                operationId = it.operationId,
                summary = it.summary,
                description = it.description,
                tags = it.tags,
                variables = it.variables,
                parameters = it.parameters,
                requestBodies = it.requestBodies,
                responseBodies = it.responseBodies,
            )
        }

    @Operation(summary = "modify or save endpoint detail", description = "update or create detailed information about an endpoint")
    @PutMapping("/{endpointSrl}/detail")
    @Audited
    fun modifyOrSaveDetail(
        @PathVariable endpointSrl: Long,
        @RequestBody detail: EndpointDetailSavePayload,
    ): EndpointDetailPayload {
        val changedDetail = endpointService.saveOrModifyDetail(srl = endpointSrl, detail = detail)
        return EndpointDetailPayload(
            endpointSrl = changedDetail.endpointSrl,
            operationId = changedDetail.operationId,
            summary = changedDetail.summary,
            description = changedDetail.description,
            tags = changedDetail.tags,
            variables = changedDetail.variables,
            parameters = changedDetail.parameters,
            requestBodies = changedDetail.requestBodies,
            responseBodies = changedDetail.responseBodies,
        )
    }

    @Operation(summary = "add a role to an endpoint", description = "assign a role to an endpoint")
    @PostMapping("/{endpointSrl}/roles/{roleSrl}")
    @Audited
    fun addRole(@PathVariable endpointSrl: Long, @PathVariable roleSrl: Long, @AuditedBy addedBy: UUID) =
        endpointService.addRole(srl = endpointSrl, roleSrl = roleSrl, addedBy = addedBy)

    @Operation(summary = "remove a role from an endpoint", description = "unassign a role from an endpoint")
    @DeleteMapping("/{endpointSrl}/roles/{roleSrl}")
    @Audited
    fun removeRole(@PathVariable endpointSrl: Long, @PathVariable roleSrl: Long, @AuditedBy removedBy: UUID) =
        endpointService.removeRole(srl = endpointSrl, roleSrl = roleSrl, removedBy = removedBy)

}