package soia.authezat.app.controller.account

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.access.payloads.RolePayload
import soia.authezat.app.controller.account.payloads.AccountSavePayload
import soia.authezat.app.controller.account.payloads.IdentifiedUserPayload
import soia.authezat.app.controller.account.payloads.UserModifyPayload
import soia.authezat.app.controller.account.payloads.UserPayload
import soia.authezat.domain.service.account.UserService
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import java.util.*

@RestController
@RequestMapping("/account/users")
class UserController(
    private val userService: UserService,
) {

    @Operation(summary = "create a user", description = "create a new user account")
    @PostMapping
    @Audited
    fun save(@RequestBody @Valid accountSave: AccountSavePayload) =
        userService.save(
            name = accountSave.name,
            email = accountSave.email,
            username = accountSave.username,
            password = accountSave.password
        )

    @Operation(summary = "modify a user", description = "modify user account information")
    @PatchMapping("/{userSrl}")
    @Audited
    fun modify(
        @Parameter(description = "user serial number")
        @PathVariable userSrl: Long,
        @RequestBody @Valid user: UserModifyPayload
    ) =
        userService.modify(srl = userSrl, name = user.name, email = user.email)

    @Operation(summary = "find all users", description = "find all users in the system")
    @GetMapping
    fun findAll(): List<UserPayload> =
        userService.findAll().map { UserPayload(srl = it.srl, name = it.name, email = it.email) }

    @Operation(summary = "find user by srl", description = "find user by serial number")
    @GetMapping("/{userSrl}")
    fun findBySrl(@PathVariable userSrl: Long): IdentifiedUserPayload =
        userService.findBySrl(userSrl).let { IdentifiedUserPayload(uuid = it.uuid, name = it.name) }

    @Operation(summary = "get roles of a user", description = "get roles assigned to a user by serial number")
    @GetMapping("/{userSrl}/roles")
    fun getRolesBySrl(@PathVariable userSrl: Long): List<RolePayload> =
        userService.getRolesBySrl(userSrl).map { RolePayload(srl = userSrl, name = it.name) }

}