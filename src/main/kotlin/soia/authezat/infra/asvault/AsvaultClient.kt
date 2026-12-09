package soia.authezat.infra.asvault

import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import soia.authezat.domain.log.Logging
import soia.authezat.infra.asvault.exceptions.EmptyResultException
import soia.authezat.infra.asvault.models.auth.AsvaultApprole
import soia.authezat.infra.asvault.models.auth.AsvaultUserpass
import soia.authezat.infra.asvault.models.sys.AsvaultPolicy
import soia.authezat.infra.asvault.models.sys.AsvaultSecret
import java.nio.charset.StandardCharsets
import kotlin.reflect.KClass

@Component
class AsvaultClient(private val restClient: RestClient) {

    companion object : Logging()

    val userpass: AsvaultUserpass = AsvaultUserpass(this)
    val approle: AsvaultApprole = AsvaultApprole(this)
    val secret: AsvaultSecret = AsvaultSecret("/secret", this)
    val k8s: AsvaultSecret = AsvaultSecret("/k8s", this)
    val policy: AsvaultPolicy = AsvaultPolicy(this)

    @Suppress("UNCHECKED_CAST")
    fun <R : Any> execute(
        method: HttpMethod,
        path: String,
        responseType: KClass<R>?,
        queryMap: Map<String, Any>,
        bodyMap: Map<String, Any>,
        headersMap: Map<String, String>,
    ): R {
        val baseSpec = restClient.method(method)
            .uri { uriBuilder ->
                uriBuilder.path(path)
                queryMap.forEach { (key, value) ->
                    uriBuilder.queryParam(key, value)
                }
                uriBuilder.build()
            }
            .headers { headers ->
                headersMap.forEach { (key, value) ->
                    headers.add(key, value)
                }
            }

        val requestSpec = when (method) {
            HttpMethod.GET,
            HttpMethod.DELETE,
                 -> baseSpec
            HttpMethod.POST,
            HttpMethod.PUT,
            HttpMethod.PATCH,
                 -> baseSpec.contentType(MediaType.APPLICATION_JSON).body(bodyMap)
            else -> throw IllegalArgumentException("Unsupported HTTP method: $method")
        }

        val responseSpec = requestSpec
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError) { _, response ->
                val errorBody = response.body.readAllBytes()
                    .toString(StandardCharsets.UTF_8)
                    .ifBlank { response.statusText }
                    .trim()

                log.error { "method: $method, path: $path, status: ${response.statusCode.value()}, error: $errorBody" }

                throw when (response.statusCode.value()) {
                    400  -> IllegalArgumentException(errorBody)
                    401  -> AuthorizationDeniedException(errorBody)
                    403  -> AuthorizationDeniedException(errorBody)
                    404  -> EmptyResultException()
                    else -> IllegalStateException(errorBody)
                }
            }

        if (responseType == null) {
            responseSpec.toBodilessEntity()
            return Unit as R
        }

        return try {
            responseSpec.body(responseType.java)
                ?: throw IllegalStateException("Failed to retrieve response")
        } catch (npe: NullPointerException) {
            println(responseSpec.body(Map::class.java))
            throw npe
        }
    }
}