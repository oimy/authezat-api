package soia.authezat.app.controller.vault

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import soia.authezat.domain.service.vault.ApproleService
import soia.authezat.infra.asvault.auditor.annotations.AsvaultToken

@RestController
@RequestMapping("/vault/auth/approle")
class ApproleController(
    private val approleService: ApproleService,
) {

    @PostMapping("/{name}/role-id")
    fun getRoleId(
        @PathVariable name: String,
        @AsvaultToken token: String,
    ) =
        approleService.getRoleId(name = name, token = token)

    @PostMapping("/{name}/secret-id")
    fun getSecretId(
        @PathVariable name: String,
        @AsvaultToken token: String,
    ) =
        approleService.generateWrappedSecretId(name = name, token = token)

}