package soia.authezat.app.controller.session

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.session.payloads.GeneratedSessionPayload
import soia.authezat.app.controller.session.payloads.SessionPayload
import soia.authezat.app.controller.session.payloads.SessionSavePayload
import soia.authezat.app.utils.asOffset
import soia.authezat.domain.service.access.RoleService
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.account.UserService
import soia.authezat.domain.service.account.values.User
import soia.authezat.domain.service.session.SessionService
import soia.authezat.domain.service.session.values.Session
import soia.authezat.infra.database.auditor.annotations.Audited
import soia.authezat.infra.log.annotations.Masked
import java.time.LocalDateTime

@RestController
@RequestMapping("/session/sessions")
class SessionController(
    private val sessionService: SessionService,
    private val userService: UserService,
    private val roleService: RoleService,
) {

    companion object {
        private const val DEFAULT_SESSION_EXPIRED_MINUTE = 60
    }

    @Operation(summary = "create a session", description = "authenticate user and create a new session")
    @PostMapping
    @Audited
    fun clearAndSave(@RequestBody sessionSave: SessionSavePayload): GeneratedSessionPayload {
        val user: User = userService.getByUsernameAndPassword(
            username = sessionSave.username,
            password = sessionSave.password
        )
        val expiredAt: LocalDateTime = LocalDateTime.now().plusMinutes(DEFAULT_SESSION_EXPIRED_MINUTE.toLong())
        val session: Session = sessionService.clearAndSave(
            userSrl = user.srl,
            expiredAt = expiredAt
        )
        val roles: List<Role> = roleService.findAllByUserSrl(userSrl = user.srl)

        return GeneratedSessionPayload(
            sessionKey = session.sessionKey,
            expiredAt = session.expiredAt.asOffset(),
            userId = user.uuid,
            userName = user.name,
            roleSrls = roles.map { it.srl },
        )
    }

    @Operation(summary = "find session", description = "find session details by session key")
    @GetMapping
    fun findBySessionKey(
        @Parameter(description = "session key")
        @RequestParam @Masked sessionKey: String,
    ): SessionPayload =
        sessionService.findBySessionKey(key = sessionKey).let {
            SessionPayload(sessionKey = it.sessionKey, expiredAt = it.expiredAt.asOffset())
        }

}