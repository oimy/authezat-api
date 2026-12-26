package soia.authezat.infra.log.web

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.core.env.Environment
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import soia.authezat.app.controller.account.UserController
import soia.authezat.app.controller.session.SessionController
import soia.authezat.app.handlers.BadRequestHandler
import soia.authezat.domain.service.access.RoleService
import soia.authezat.domain.service.account.UserService
import soia.authezat.domain.service.session.SessionService
import soia.authezat.domain.service.session.values.Session
import soia.authezat.infra.log.annotations.Masked
import soia.authezat.infra.security.SecurityFilterConfiguration
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private const val SECRET = "TOP-SECRET"

@SpringBootTest(
    classes = [WebLogTest.TestApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"],
)
@ExtendWith(OutputCaptureExtension::class)
class WebLogTest(
    @Autowired private val environment: Environment,
) {

    @MockitoBean
    private lateinit var sessionService: SessionService

    @MockitoBean
    private lateinit var userService: UserService

    @MockitoBean
    private lateinit var roleService: RoleService

    @Test
    @DisplayName("응답 본문과 쿼리의 민감한 값은 로그에서만 마스킹하고, 실제 응답은 그대로 반환합니다.")
    fun maskQueryAndResponse(output: CapturedOutput) {
        `when`(sessionService.findBySessionKey(SECRET)).thenReturn(createSession())

        val response = send("GET", "/session/sessions?sessionKey=$SECRET")
        val log = output.awaitWebLog()

        assertContains(response.body(), SECRET)
        assertContains(log, "GET /session/sessions?sessionKey=*** 200 ")
        assertContains(log, """response={"sessionKey":"***","expiredAt":"""")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("검증에 실패하면, 거부된 값 대신 필드와 사유를 기록하고 에러 응답도 기록합니다.")
    fun maskRejectedValue(output: CapturedOutput) {
        val body = """{"username":"johndoe","password":"$SECRET","name":" ","email":"$SECRET@example.com"}"""

        val response = send("POST", "/account/users", body)
        val log = output.awaitWebLog()

        assertEquals(400, response.statusCode())
        assertContains(log, "POST /account/users 400 ")
        assertContains(log, """"password":"***"""")
        assertContains(log, """"username":"johndoe"""")
        assertContains(log, """"status":400""")
        assertContains(log, "error=MethodArgumentNotValidException(name:NotBlank)")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("본문을 해석할 수 없으면, 내용 없이 크기만 기록합니다.")
    fun hideUnreadableBody(output: CapturedOutput) {
        send("POST", "/session/sessions", """{"username":"johndoe","password":"$SECRET""")
        val log = output.awaitWebLog()

        assertContains(log, "request=[unread ")
        assertContains(log, "error=HttpMessageNotReadableException")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("매칭되는 컨트롤러가 없으면, 모든 쿼리 값을 마스킹합니다.")
    fun maskEveryQueryOfUnknownPath(output: CapturedOutput) {
        send("GET", "/unknown?sessionKey=$SECRET&page=1")
        val log = output.awaitWebLog()

        assertContains(log, "GET /unknown?sessionKey=***&page=*** 404 ")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("처리되지 않은 예외가 발생해도, 500 응답을 한 번만 기록합니다.")
    fun logUnhandledException(output: CapturedOutput) {
        val response = send("GET", "/test/failure?token=$SECRET&page=1")
        val log = output.awaitWebLog()

        assertEquals(500, response.statusCode())
        assertContains(log, "GET /test/failure?token=***&page=1 500 ")
        assertContains(log, """"status":500""")
        assertContains(log, "error=IllegalStateException")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("경로 변수, 중첩된 목록, null이 있어도 민감한 값을 마스킹합니다.")
    fun maskPathVariableAndNestedPayload(output: CapturedOutput) {
        val body = """[{"secret":"$SECRET","child":{"secret":"$SECRET","child":null}},{"secret":null,"child":null}]"""

        val response = send("POST", "/test/tokens/$SECRET/items/7", body)
        val log = output.awaitWebLog()

        val expectedBody =
            """[{"secret":"***","child":{"secret":"***","child":null}},{"secret":null,"child":null}]"""
        assertEquals(200, response.statusCode())
        assertContains(log, "POST /test/tokens/***/items/7 200 ")
        assertContains(log, "request=$expectedBody response=$expectedBody")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("방화벽이 거부하여 컨트롤러에 도달하지 못한 요청도 기록합니다.")
    fun logRejectedRequest(output: CapturedOutput) {
        send("GET", "/test//failure")

        assertContains(output.awaitWebLog(), "GET /test//failure 400 ")
    }

    @Test
    @DisplayName("긴 본문은 잘라서 기록합니다.")
    fun truncateLongBody(output: CapturedOutput) {
        send("GET", "/test/long")

        assertContains(output.awaitWebLog(), "...(5000 more characters)")
    }

    @Test
    @DisplayName("요청 본문 전체가 민감하면, 본문을 통째로 마스킹합니다.")
    fun maskWholeRequestBody(output: CapturedOutput) {
        val response = send("POST", "/test/secrets", """{"secret":"$SECRET","child":null}""")
        val log = output.awaitWebLog()

        assertEquals("received", response.body())
        assertContains(log, "POST /test/secrets 200 ")
        assertContains(log, "request=*** response=received")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("본문의 타입이 맞지 않으면, 값 대신 잘못된 위치를 기록합니다.")
    fun describeMismatchedLocation(output: CapturedOutput) {
        val response = send("POST", "/test/tokens/1/items/7", """[{"secret":null,"child":"$SECRET"}]""")
        val log = output.awaitWebLog()

        assertEquals(400, response.statusCode())
        assertContains(log, "error=HttpMessageNotReadableException([0].child)")
        assertFalse(output.all.contains(SECRET))
    }

    @Test
    @DisplayName("본문 최상위의 타입이 맞지 않으면, 위치 없이 예외 타입만 기록합니다.")
    fun describeMismatchedRoot(output: CapturedOutput) {
        send("POST", "/test/tokens/1/items/7", "\"$SECRET\"")
        val log = output.awaitWebLog()

        assertContains(log, "error=HttpMessageNotReadableException")
        assertFalse(log.contains("HttpMessageNotReadableException("))
        assertFalse(output.all.contains(SECRET))
    }

    private fun send(method: String, uri: String, body: String? = null): HttpResponse<String> {
        val bodyPublisher = body?.let { HttpRequest.BodyPublishers.ofString(it) }
            ?: HttpRequest.BodyPublishers.noBody()
        val request = HttpRequest.newBuilder(URI("http://localhost:${environment["local.server.port"]}$uri"))
            .header("Content-Type", "application/json")
            .method(method, bodyPublisher)
            .build()
        return HttpClient.newHttpClient().use { it.send(request, HttpResponse.BodyHandlers.ofString()) }
    }

    /** The log is written after the response has been sent, so a client can be ahead of it. */
    private fun CapturedOutput.awaitWebLog(): String {
        val deadline = System.nanoTime() + 3_000_000_000
        while (findWebLogs().isEmpty() && System.nanoTime() < deadline) Thread.sleep(10)
        Thread.sleep(50)
        return findWebLogs().single()
    }

    private fun CapturedOutput.findWebLogs(): List<String> = all.lines().filter { "client=127.0.0.1" in it }

    private operator fun Environment.get(name: String): String = getRequiredProperty(name)

    private fun createSession() = Session(
        userSrl = 1,
        sessionKey = SECRET,
        expiredAt = LocalDateTime.now(),
        srl = 1,
        createdBy = UUID.randomUUID(),
        createdAt = LocalDateTime.now(),
        modifiedBy = UUID.randomUUID(),
        modifiedAt = LocalDateTime.now(),
    )

    data class NodePayload(
        @Masked
        val secret: String?,
        val child: NodePayload?,
    )

    @RestController
    class TestController {

        @GetMapping("/test/failure")
        fun fail(@RequestParam("token") @Masked secret: String, @RequestParam page: Int): String =
            throw IllegalStateException("failed on $page, ${secret.length}")

        @PostMapping("/test/tokens/{token}/items/{item}")
        fun echo(
            @PathVariable @Masked token: String,
            @PathVariable item: Long,
            @RequestBody nodes: List<NodePayload>,
        ): List<NodePayload> = nodes

        @PostMapping("/test/secrets")
        fun receive(@RequestBody @Masked node: NodePayload): String = "received"

        @GetMapping("/test/long")
        fun getLongText(): String = "a".repeat(15_000)

    }

    @Configuration
    @EnableAutoConfiguration
    @Import(
        BodyMasker::class,
        UriMasker::class,
        WebLogFilter::class,
        WebLogBodyAdvice::class,
        WebLogListener::class,
        BadRequestHandler::class,
        SecurityFilterConfiguration::class,
        SessionController::class,
        UserController::class,
        TestController::class,
    )
    class TestApplication

}
