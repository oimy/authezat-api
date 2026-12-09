package soia.authezat.infra.asvault

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import org.springframework.web.client.RestClient
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.json.JsonMapper
import java.net.HttpURLConnection
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Configuration
@EnableConfigurationProperties(value = [AsvaultProperties::class])
class AsvaultConfiguration {

    @Bean
    fun asvaultRestClient(asvaultProperties: AsvaultProperties): RestClient {
        val snakeCaseMapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build()
        val snakeCaseConverter = JacksonJsonHttpMessageConverter(snakeCaseMapper)

        val requestFactory = createInsecureRequestFactory()

        return RestClient.builder()
            .requestFactory(requestFactory)
            .baseUrl(asvaultProperties.url)
            .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
            .configureMessageConverters { converters ->
                converters.registerDefaults()
                converters.withJsonConverter(snakeCaseConverter)
            }
            .build()
    }

    private fun createInsecureRequestFactory(): SimpleClientHttpRequestFactory {
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) = Unit
                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) = Unit
            }
        )

        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, trustAllCerts, SecureRandom())
        }

        return object : SimpleClientHttpRequestFactory() {
            override fun prepareConnection(connection: HttpURLConnection, httpMethod: String) {
                if (connection is HttpsURLConnection) {
                    connection.sslSocketFactory = sslContext.socketFactory
                    connection.hostnameVerifier = { _, _ -> true }
                }
                super.prepareConnection(connection, httpMethod)
            }
        }.apply {
            setConnectTimeout(3000)
            setReadTimeout(5000)
        }
    }
}