package soia.authezat.app.controller.server

import io.swagger.v3.oas.annotations.Operation
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.access.payloads.RolePayload
import soia.authezat.app.controller.server.payloads.*
import soia.authezat.domain.service.server.EndpointService
import soia.authezat.domain.service.server.ServerService
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import java.util.*

@RestController
@RequestMapping("/server/servers")
class ServerController(
    private val serverService: ServerService,
    private val endpointService: EndpointService,
) {

    @Operation(summary = "create a server", description = "register a new server")
    @PostMapping
    @Audited
    fun save(@RequestBody serverSave: ServerSavePayload, @AuditedBy createdBy: UUID) =
        serverService.save(
            name = serverSave.name,
            url = serverSave.url,
            version = serverSave.version,
            createdBy = createdBy
        )

    @PatchMapping("/{serverSrl}")
    @Audited
    fun modify(
        @PathVariable("serverSrl") srl: Long,
        @RequestBody serverModify: ServerModifyPayload,
        @AuditedBy modifiedBy: UUID,
    ) {
        serverService.modify(
            srl = srl,
            url = serverModify.url,
            version = serverModify.version,
            modifiedBy = modifiedBy
        )
    }

    @Operation(summary = "find all servers in detail", description = "find all servers registered in the system")
    @GetMapping("/all")
    fun findAll(): List<ServerPayload> =
        serverService.findAll().map { ServerPayload(srl = it.srl, name = it.name, url = it.url, version = it.version) }

    @Operation(summary = "find accessible servers", description = "find servers accessible by current user")
    @GetMapping
    @Audited
    fun findAll(@AuditedBy accessedBy: UUID): List<ServerPayload> =
        serverService.findAll(accessedBy = accessedBy)
            .map { ServerPayload(srl = it.srl, name = it.name, url = it.url, version = it.version) }

    @Operation(summary = "bulk save endpoints", description = "register multiple endpoints for a server")
    @PostMapping("/{serverSrl}/endpoints/bulk")
    @Audited
    fun saveEndpoints(
        @PathVariable serverSrl: Long,
        @RequestBody endpointSaves: List<EndpointSavePayload>,
        @AuditedBy createdBy: UUID,
    ) =
        endpointService.saveAll(serverSrl = serverSrl, endpointSaves = endpointSaves, createdBy = createdBy)

    @Operation(
        summary = "find endpoints by server",
        description = "find all endpoints of a server accessible by current user"
    )
    @GetMapping("/{serverSrl}/endpoints")
    @Audited
    fun findAllEndpointsByServerSrlAndAccessedBy(
        @PathVariable serverSrl: Long,
        @AuditedBy accessedBy: UUID,
    ): List<EndpointPayload> =
        endpointService.findAllByServerSrlFetchRole(serverSrl, accessedBy = accessedBy).map {
            EndpointPayload(
                srl = it.srl,
                serverSrl = it.serverSrl,
                method = it.method,
                path = it.path,
                roles = it.roles.map { role -> RolePayload(srl = role.srl, name = role.name) }
            )
        }

}