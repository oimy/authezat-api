package soia.authezat.infra.log

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.whenever
import kotlin.test.fail
import org.slf4j.Logger as Slf4jLogger

@ExtendWith(MockitoExtension::class)
class SimpleLoggerTest(
    @param:Mock private val slf4jLogger: Slf4jLogger,
) {

    private val logger: Logger = SimpleLogger(logger = slf4jLogger)

    @Test
    @DisplayName("로그 레벨이 활성화되어 있을 때, 각 레벨로 메시지를 기록합니다.")
    fun logEnabledLevels() {
        whenever { slf4jLogger.isDebugEnabled } answer { true }
        whenever { slf4jLogger.isInfoEnabled } answer { true }
        whenever { slf4jLogger.isWarnEnabled } answer { true }

        logger.debug { "debug-message" }
        logger.info { "info-message" }
        logger.warn { "warn-message" }
        logger.error { "error-message" }

        verify(slf4jLogger).debug("debug-message")
        verify(slf4jLogger).info("info-message")
        verify(slf4jLogger).warn("warn-message")
        verify(slf4jLogger).error("error-message")
    }

    @Test
    @DisplayName("로그 레벨이 비활성화되어 있을 때, 메시지를 만들지 않습니다.")
    fun skipDisabledLevels() {
        whenever { slf4jLogger.isDebugEnabled } answer { false }
        whenever { slf4jLogger.isInfoEnabled } answer { false }
        whenever { slf4jLogger.isWarnEnabled } answer { false }

        logger.debug { fail("debug message must not be created") }
        logger.info { fail("info message must not be created") }
        logger.warn { fail("warn message must not be created") }
    }

    @Test
    @DisplayName("메시지가 null일 때, 문자열 null로 기록합니다.")
    fun logNullMessage() {
        whenever { slf4jLogger.isDebugEnabled } answer { true }
        whenever { slf4jLogger.isInfoEnabled } answer { true }
        whenever { slf4jLogger.isWarnEnabled } answer { true }

        logger.debug { null }
        logger.info { null }
        logger.warn { null }
        logger.error { null }

        verify(slf4jLogger).debug("null")
        verify(slf4jLogger).info("null")
        verify(slf4jLogger).warn("null")
        verify(slf4jLogger).error("null")
    }

}
