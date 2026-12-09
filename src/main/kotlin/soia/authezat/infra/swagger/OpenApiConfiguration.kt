package soia.authezat.infra.swagger

import org.springdoc.core.utils.SpringDocUtils
import org.springframework.context.annotation.Configuration
import soia.authezat.infra.database.auditor.annotations.AuditedBy

@Configuration
class OpenApiConfiguration {
    init {
        SpringDocUtils.getConfig()
            .addAnnotationsToIgnore(AuditedBy::class.java)
    }
}