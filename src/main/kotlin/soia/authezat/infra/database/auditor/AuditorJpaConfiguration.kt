package soia.authezat.infra.database.auditor

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.AuditorAware
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import java.util.*
import java.util.UUID

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
class AuditorJpaConfiguration {

    @Bean
    fun auditorAware(): AuditorAware<UUID> {
        return AuditorAware {
            val auditor: UUID? = AuditorContextHolder.getAuditor()
            Optional.ofNullable(auditor)
        }
    }

}