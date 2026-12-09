package soia.authezat.app.controller.access

import io.swagger.v3.oas.annotations.Operation
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.access.payloads.RolePayload
import soia.authezat.app.controller.access.payloads.RoleSavePayload
import soia.authezat.domain.service.access.RoleService
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import java.util.*

@RestController
@RequestMapping("/access/roles")
class RoleController(
    private val roleService: RoleService,
) {

    @Operation(summary = "create a role", description = "create a role of request user")
    @PostMapping
    @Audited
    fun save(@RequestBody roleSave: RoleSavePayload, @AuditedBy createdBy: UUID) =
        roleService.save(name = roleSave.name, createdBy = createdBy)

    @Operation(summary = "find all roles", description = "find all roles in the system")
    @GetMapping
    fun findAll(): List<RolePayload> =
        roleService.findAll().map { RolePayload(srl = it.srl, name = it.name) }

    @Operation(summary = "find my roles", description = "find roles accessible by current user")
    @GetMapping("/self")
    @Audited
    fun findAllByAccessedBy(@AuditedBy accessedBy: UUID): List<RolePayload> =
        roleService.findAll(accessedBy = accessedBy).map { RolePayload(srl = it.srl, name = it.name) }

}