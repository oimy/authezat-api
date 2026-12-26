package soia.authezat.infra.log

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.boot.SpringApplication
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.context.support.GenericApplicationContext
import org.springframework.core.env.MapPropertySource
import java.time.Duration
import kotlin.test.assertContains

@ExtendWith(OutputCaptureExtension::class)
class StartupLogListenerTest {

    @Test
    @DisplayName("애플리케이션이 준비되면, 프로필과 포트, 소요 시간을 한 줄로 기록합니다.")
    fun logStartup(output: CapturedOutput) {
        StartupLogListener().logStartup(createEvent(timeTaken = Duration.ofMillis(1234)))

        assertContains(output.all, "started with profiles=[local] port=8080 in 1234ms")
    }

    @Test
    @DisplayName("소요 시간을 알 수 없어도, 예외 없이 기록합니다.")
    fun logStartupWithoutTimeTaken(output: CapturedOutput) {
        StartupLogListener().logStartup(createEvent(timeTaken = null))

        assertContains(output.all, "started with profiles=[local] port=8080 in nullms")
    }

    private fun createEvent(timeTaken: Duration?): ApplicationReadyEvent {
        val context = GenericApplicationContext()
        context.environment.setActiveProfiles("local")
        context.environment.propertySources
            .addFirst(MapPropertySource("test", mapOf("local.server.port" to "8080")))
        return ApplicationReadyEvent(SpringApplication(), emptyArray(), context, timeTaken)
    }

}
