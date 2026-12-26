package soia.authezat.infra.log.web

import jakarta.servlet.ServletException
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletRequestEvent
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.core.MethodParameter
import org.springframework.http.HttpInputMessage
import org.springframework.http.MediaType
import org.springframework.http.converter.StringHttpMessageConverter
import org.springframework.http.server.ServletServerHttpRequest
import org.springframework.http.server.ServletServerHttpResponse
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.mock.web.MockServletContext
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import tools.jackson.databind.json.JsonMapper
import kotlin.reflect.jvm.javaMethod
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * Covers what an actual web request of [WebLogTest] can hardly reproduce.
 */
@ExtendWith(MockitoExtension::class, OutputCaptureExtension::class)
class WebLogComponentTest(
    @param:Mock private val inputMessage: HttpInputMessage,
) {

    private val webLogFilter = WebLogFilter(UriMasker())
    private val webLogBodyAdvice = WebLogBodyAdvice()
    private val webLogListener = WebLogListener(BodyMasker(JsonMapper.builder().build()))

    @AfterEach
    fun resetRequestContext() = RequestContextHolder.resetRequestAttributes()

    @Test
    @DisplayName("HTTP 요청이나 응답이 아니면, 수집하지 않고 그대로 통과시킵니다.")
    fun passNonHttpExchange() {
        val httpRequest = MockHttpServletRequest()
        val nonHttpRequest: ServletRequest = mock(ServletRequest::class.java)
        val nonHttpResponse: ServletResponse = mock(ServletResponse::class.java)
        val passed = mutableListOf<Pair<ServletRequest, ServletResponse>>()

        webLogFilter.doFilter(nonHttpRequest, nonHttpResponse) { request, response -> passed.add(request to response) }
        webLogFilter.doFilter(httpRequest, nonHttpResponse) { request, response -> passed.add(request to response) }

        assertEquals(listOf(nonHttpRequest to nonHttpResponse, httpRequest to nonHttpResponse), passed)
        assertNull(WebExchange.findBy(httpRequest))
    }

    @Test
    @DisplayName("ServletException이 발생하면, 원인이 있을 때는 원인을, 없을 때는 자신을 수집하고 다시 던집니다.")
    fun unwrapServletException() {
        val cause = IllegalStateException()
        val wrapped = ServletException(cause)
        val bare = ServletException()

        assertSame(cause, doFilterAndFail(wrapped).exception)
        assertSame(bare, doFilterAndFail(bare).exception)
    }

    @Test
    @DisplayName("ServletException이 아닌 예외가 발생하면, 그 예외를 수집하고 수집한 응답 본문은 버립니다.")
    fun collectOtherException() {
        val exception = IllegalStateException()

        val actual: WebExchange = doFilterAndFail(exception)

        assertSame(exception, actual.exception)
        assertNull(actual.responseBody)
    }

    @Test
    @DisplayName("처리 중인 요청이 없거나 수집 대상이 아니면, 본문을 수집하지 않고 그대로 반환합니다.")
    fun passBodyWithoutExchange() {
        assertEquals("body", readBody("body"))
        assertEquals("body", writeBody("body"))

        RequestContextHolder.setRequestAttributes(ServletRequestAttributes(MockHttpServletRequest()))
        assertEquals("body", readBody("body"))
        assertEquals("body", writeBody("body"))
    }

    @Test
    @DisplayName("수집된 내용이 없는 요청이 종료되면, 기록하지 않습니다.")
    fun skipLogWithoutExchange(output: CapturedOutput) {
        webLogListener.requestDestroyed(ServletRequestEvent(MockServletContext(), MockHttpServletRequest()))

        assertFalse(output.all.contains("client="))
    }

    @Test
    @DisplayName("요청과 응답에 본문이 없으면, 본문과 에러 항목 없이 기록합니다.")
    fun logWithoutBody(output: CapturedOutput) {
        val request = MockHttpServletRequest("DELETE", "/empty")
        webLogFilter.doFilter(request, MockHttpServletResponse()) { _, _ -> }

        webLogListener.requestDestroyed(ServletRequestEvent(MockServletContext(), request))

        val log: String = output.all.lines().single { "client=127.0.0.1" in it }
        assertContains(log, Regex("DELETE /empty 200 \\d+ms client=127\\.0\\.0\\.1$"))
    }

    private fun doFilterAndFail(exception: Exception): WebExchange {
        val request = MockHttpServletRequest()
        val actualException = assertThrows<Exception> {
            webLogFilter.doFilter(request, MockHttpServletResponse()) { _, _ ->
                WebExchange.findBy(request)?.responseBody = "body"
                throw exception
            }
        }
        assertSame(exception, actualException)
        return requireNotNull(WebExchange.findBy(request))
    }

    private fun readBody(body: Any): Any = webLogBodyAdvice.afterBodyRead(
        body = body,
        inputMessage = inputMessage,
        parameter = methodParameter,
        targetType = String::class.java,
        converterType = StringHttpMessageConverter::class.java
    )

    private fun writeBody(body: Any?): Any? = webLogBodyAdvice.beforeBodyWrite(
        body = body,
        returnType = methodParameter,
        selectedContentType = MediaType.TEXT_PLAIN,
        selectedConverterType = StringHttpMessageConverter::class.java,
        request = ServletServerHttpRequest(MockHttpServletRequest()),
        response = ServletServerHttpResponse(MockHttpServletResponse())
    )

    private val methodParameter = MethodParameter(requireNotNull(::handle.javaMethod), 0)

    @Suppress("unused")
    private fun handle(body: String) = Unit

}
