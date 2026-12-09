package soia.authezat.app.controller.vault

import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.vault.payloads.UserpassLoginPayload
import soia.authezat.domain.service.vault.UserpassService
import soia.authezat.infra.asvault.auditor.annotations.AsvaultToken

@RestController
@RequestMapping("/vault/auth/userpass")
class UserpassController(private val userpassService: UserpassService) {

    @PostMapping("/login")
    fun login(@RequestBody loginPayload: UserpassLoginPayload) =
        userpassService.login(loginPayload.username, loginPayload.password)

    @GetMapping("/list")
    fun list(@AsvaultToken token: String) = userpassService.list(token = token)

}