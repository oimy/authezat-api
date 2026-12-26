package soia.authezat.infra.log.web

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerMapping
import soia.authezat.infra.log.annotations.Masked
import kotlin.reflect.KFunction
import kotlin.reflect.jvm.javaMethod
import kotlin.test.assertEquals

class UriMaskerTest {

    private val uriMasker = UriMasker()

    @Test
    @DisplayName("이름을 명시한 경로 변수는 명시한 이름으로 찾아 마스킹하고, 컨텍스트 경로를 유지합니다.")
    fun maskNamedPathVariable() {
        val request = createRequest("/api/tokens/TOP-SECRET/items/7", TestHandler::named).apply {
            contextPath = "/api"
            setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/tokens/{token}/items/{item}")
            setAttribute(
                HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE,
                mapOf("token" to "TOP-SECRET", "item" to "7")
            )
        }

        assertEquals("/api/tokens/***/items/7", uriMasker.mask(request))
    }

    @Test
    @DisplayName("경로 변수 값을 알 수 없으면, 실제 경로 대신 패턴을 남깁니다.")
    fun fallbackToPattern() {
        val request = createRequest("/tokens/TOP-SECRET", TestHandler::named).apply {
            setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/tokens/{token}")
        }

        assertEquals("/tokens/{token}", uriMasker.mask(request))
    }

    @Test
    @DisplayName("이름을 명시하지 않은 쿼리는 파라미터 이름으로 찾아 마스킹합니다.")
    fun maskQueryByParameterName() {
        val request = createRequest("/search", TestHandler::unnamed).apply {
            queryString = "secret=TOP-SECRET&implicit=TOP-SECRET&page=1"
        }

        assertEquals("/search?secret=***&implicit=***&page=1", uriMasker.mask(request))
    }

    @Test
    @DisplayName("해석할 수 없는 쿼리 이름은 값을 마스킹합니다.")
    fun maskUndecodableQueryName() {
        val request = createRequest("/search", TestHandler::unnamed).apply {
            queryString = "%zz=TOP-SECRET&page=1"
        }

        assertEquals("/search?%zz=***&page=1", uriMasker.mask(request))
    }

    private fun createRequest(uri: String, handler: KFunction<*>) = MockHttpServletRequest("GET", uri).apply {
        val handlerMethod = HandlerMethod(TestHandler(), requireNotNull(handler.javaMethod))
        setAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE, handlerMethod)
    }

    @Suppress("unused")
    class TestHandler {

        fun named(@PathVariable("token") @Masked secret: String) = Unit

        fun unnamed(@RequestParam @Masked secret: String, @Masked implicit: String, @RequestParam page: Int) = Unit

    }

}
