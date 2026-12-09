package soia.authezat.infra.asvault

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "asvault")
data class AsvaultProperties(
    val url: String,
)