package soia.authezat.app.controller.vault

import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.vault.payloads.ApplicationApproleCreatePayload
import soia.authezat.domain.service.vault.ApplicationService
import soia.authezat.infra.asvault.auditor.annotations.AsvaultToken

@RestController("VaultApplicationController")
@RequestMapping("/vault/application")
class ApplicationController(
    private val applicationService: ApplicationService,
) {

    @PostMapping("/{name}")
    fun create(
        @PathVariable name: String,
        @RequestBody application: ApplicationApproleCreatePayload,
        @AsvaultToken token: String,
    ) =
        applicationService.create(name = name, usernames = application.usernames, token = token)

    @GetMapping("/list")
    fun list(@AsvaultToken token: String) =
        applicationService.list(token = token)

    @DeleteMapping("/{name}")
    fun delete(@PathVariable name: String, @AsvaultToken token: String) =
        applicationService.delete(name = name, token = token)

}