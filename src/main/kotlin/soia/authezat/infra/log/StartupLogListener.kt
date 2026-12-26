package soia.authezat.infra.log

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/**
 * Replaces the startup logs of Spring Boot, which are the same on every run, with a single line.
 */
@Component
class StartupLogListener {

    @EventListener
    fun logStartup(event: ApplicationReadyEvent) {
        val environment = event.applicationContext.environment
        log.info {
            "started with profiles=${environment.activeProfiles.toList()}" +
                " port=${environment.getProperty("local.server.port")} in ${event.timeTaken?.toMillis()}ms"
        }
    }

    companion object : Logging()

}
