package soia.authezat.app.handlers

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import java.sql.SQLIntegrityConstraintViolationException
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ExceptionHandlerTest {

    @Test
    @DisplayName("메시지가 있는 IllegalArgumentException이 주어졌을 때, 메시지를 담은 400 응답을 반환합니다.")
    fun handleIllegalArgumentWithMessage() {
        val actual = BadRequestHandler().handleIllegalArgument(IllegalArgumentException("invalid key given"))

        assertEquals(HttpStatus.BAD_REQUEST.value(), actual.status)
        assertEquals("Bad Request", actual.title)
        assertEquals("invalid key given", actual.detail)
        assertNotNull(Instant.parse(actual.properties?.get("timestamp").toString()))
    }

    @Test
    @DisplayName("메시지가 없는 IllegalArgumentException이 주어졌을 때, 기본 메시지를 담은 400 응답을 반환합니다.")
    fun handleIllegalArgumentWithoutMessage() {
        val actual = BadRequestHandler().handleIllegalArgument(IllegalArgumentException())

        assertEquals(HttpStatus.BAD_REQUEST.value(), actual.status)
        assertEquals("Bad Request", actual.detail)
    }

    @Test
    @DisplayName("EntityNotFoundException이 주어졌을 때, 본문 없는 406 응답을 반환합니다.")
    fun handleNotFound() {
        val actual = EntityExceptionHandler().handleNotFound(EntityNotFoundException())

        assertEquals(HttpStatus.NOT_ACCEPTABLE, actual.statusCode)
        assertNull(actual.body)
    }

    @Test
    @DisplayName("SQLIntegrityConstraintViolationException이 주어졌을 때, 본문 없는 400 응답을 반환합니다.")
    fun handleIntegrity() {
        val actual = SQLExceptionHandler().handleIntegrity(SQLIntegrityConstraintViolationException())

        assertEquals(HttpStatus.BAD_REQUEST, actual.statusCode)
        assertNull(actual.body)
    }

}
