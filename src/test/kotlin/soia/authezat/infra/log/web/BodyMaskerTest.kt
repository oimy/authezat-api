package soia.authezat.infra.log.web

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.core.io.ByteArrayResource
import tools.jackson.databind.json.JsonMapper
import kotlin.test.assertEquals

class BodyMaskerTest {

    private val bodyMasker = BodyMasker(JsonMapper.builder().build())

    @Test
    @DisplayName("문자열의 줄바꿈은 이스케이프하여 한 줄로 만듭니다.")
    fun escapeLineBreaks() {
        assertEquals("a\\r\\nb", bodyMasker.mask("a\r\nb"))
    }

    @Test
    @DisplayName("바이트 배열은 내용 대신 크기만 남깁니다.")
    fun hideBytes() {
        assertEquals("[3 bytes]", bodyMasker.mask(byteArrayOf(1, 2, 3)))
    }

    @Test
    @DisplayName("리소스는 내용 대신 타입만 남깁니다.")
    fun hideResource() {
        assertEquals("[ByteArrayResource]", bodyMasker.mask(ByteArrayResource(byteArrayOf(1))))
    }

    @Test
    @DisplayName("변환할 수 없는 본문은 내용 없이 타입과 원인만 남깁니다.")
    fun hideUnconvertibleBody() {
        assertEquals("[unloggable BrokenPayload: DatabindException]", bodyMasker.mask(BrokenPayload()))
    }

    @Test
    @DisplayName("최대 길이까지는 자르지 않고, 넘으면 넘은 만큼 잘라냅니다.")
    fun truncateOverMaxLength() {
        assertEquals("a".repeat(10_000), bodyMasker.mask("a".repeat(10_000)))
        assertEquals("a".repeat(10_000) + "...(1 more characters)", bodyMasker.mask("a".repeat(10_001)))
    }

    class BrokenPayload {
        @Suppress("unused")
        val value: String
            get() = throw IllegalStateException("TOP-SECRET")
    }

}
