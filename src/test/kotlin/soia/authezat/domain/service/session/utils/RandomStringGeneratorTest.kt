package soia.authezat.domain.service.session.utils

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RandomStringGeneratorTest {

    private val generator: StringGenerator = RandomStringGenerator()

    @Test
    @DisplayName("길이가 주어졌을 때, 영문자와 숫자로만 이루어진 해당 길이의 문자열을 생성합니다.")
    fun test_10() {
        // when
        val actual: String = generator.generate(64)

        // then
        assertTrue(actual.matches(Regex("[A-Za-z0-9]{64}")))
    }

    @Test
    @DisplayName("여러 번 호출했을 때, 서로 다른 문자열을 생성합니다.")
    fun test_20() {
        assertNotEquals(generator.generate(64), generator.generate(64))
    }

    @Test
    @DisplayName("길이로 0이 주어졌을 때, 빈 문자열을 생성합니다.")
    fun test_30() {
        assertEquals("", generator.generate(0))
    }

}
