package soia.authezat.infra.security

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordEncoderConfigurationTest {

    @Test
    @DisplayName("비밀번호를 암호화하면, 원본과 다르고 원본 비밀번호로만 검증됩니다.")
    fun passwordEncoder() {
        val encoder = PasswordEncoderConfiguration().passwordEncoder()

        val actual: String? = encoder.encode("password-0")

        assertNotEquals("password-0", actual)
        assertTrue(encoder.matches("password-0", actual))
        assertFalse(encoder.matches("password-1", actual))
    }

}
