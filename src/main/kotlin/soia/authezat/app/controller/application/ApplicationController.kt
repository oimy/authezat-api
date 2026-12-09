package soia.authezat.app.controller.application

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import soia.authezat.app.controller.application.payloads.ApplicationPayload
import soia.authezat.app.controller.application.payloads.ApplicationSavePayload
import soia.authezat.app.controller.application.payloads.ApplicationVerifyPayload
import soia.authezat.app.controller.application.payloads.GeneratedApplicationPayload
import soia.authezat.domain.service.access.RoleService
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.account.ApplicationService
import soia.authezat.infra.database.auditor.annotations.Audited

@RestController
@RequestMapping("/applications")
class ApplicationController(
    private val applicationService: ApplicationService,
    private val roleService: RoleService,
) {

    @Operation(summary = "create an application", description = "register a new application")
    @PostMapping
    @Audited
    fun save(@RequestBody @Valid application: ApplicationSavePayload): ApplicationPayload =
        applicationService.save(application.name)
            .let {
                ApplicationPayload(uuid = it.uuid, name = it.name, firstKey = it.firstKey, secondKey = it.secondKey)
            }

    @Operation(summary = "verify an application", description = "verify application name and key")
    @PostMapping("/verify")
    fun verify(@RequestBody @Valid application: ApplicationVerifyPayload): GeneratedApplicationPayload {
        val verifiedApplication = applicationService.findByNameAndKeyOrNull(
            name = application.name,
            key = application.key
        )
        if (verifiedApplication == null) {
            throw IllegalArgumentException("Application not found")
        }

        val roles: List<Role> = roleService.findAllByApplicationSrl(verifiedApplication.srl)
        return GeneratedApplicationPayload(
            uuid = verifiedApplication.uuid,
            name = verifiedApplication.name,
            roleSrls = roles.map { it.srl }
        )
    }

    @Operation(summary = "rotate application keys", description = "rotate API keys for an application")
    @PostMapping("/rotate")
    @Audited
    fun rotate(@RequestBody @Valid rotation: ApplicationVerifyPayload): ApplicationPayload =
        applicationService.rotate(name = rotation.name, key = rotation.key)
            .let {
                ApplicationPayload(uuid = it.uuid, name = it.name, firstKey = it.firstKey, secondKey = it.secondKey)
            }

}