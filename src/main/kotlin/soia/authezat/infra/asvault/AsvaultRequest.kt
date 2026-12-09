package soia.authezat.infra.asvault

import org.springframework.http.HttpMethod
import kotlin.reflect.KClass

class AsvaultRequest<R : Any> private constructor(
    private val client: AsvaultClient,
    private val method: HttpMethod,
    private val path: String,
    private val responseType: KClass<R>?,
    private val queryMap: Map<String, Any>,
    private val bodyMap: Map<String, Any>,
    private val headersMap: Map<String, String>,
) {

    class Builder<R : Any>(
        private val client: AsvaultClient,
    ) {
        private var method: HttpMethod? = null
        private var path: String? = null
        private var responseType: KClass<R>? = null
        private val queryMap = mutableMapOf<String, Any>()
        private val bodyMap = mutableMapOf<String, Any>()
        private val headersMap = mutableMapOf<String, String>()

        fun method(httpMethod: HttpMethod) = apply {
            this.method = httpMethod
        }

        fun path(path: String) = apply {
            this.path = path
        }

        fun responseType(responseType: KClass<R>) = apply {
            this.responseType = responseType
        }

        fun query(key: String, value: Any) = apply {
            this.queryMap[key] = value
        }

        fun query(map: Map<String, Any>) = apply {
            this.queryMap.putAll(map)
        }

        fun body(key: String, value: Any) = apply {
            this.bodyMap[key] = value
        }

        fun body(map: Map<String, Any>) = apply {
            this.bodyMap.putAll(map)
        }

        fun header(key: String, value: String) = apply {
            this.headersMap[key] = value
        }

        fun header(map: Map<String, String>) = apply {
            this.headersMap.putAll(map)
        }

        fun token(token: String) = apply {
            this.headersMap["X-Vault-Token"] = token
        }

        fun build(): AsvaultRequest<R> {
            val thisHttpMethod = this.method
            check(thisHttpMethod != null)
            val thisPath = this.path
            check(thisPath != null)

            return AsvaultRequest(
                client = client,
                method = thisHttpMethod,
                path = thisPath,
                responseType = this.responseType,
                queryMap = queryMap,
                bodyMap = bodyMap,
                headersMap = headersMap
            )
        }
    }

    companion object {
        fun <R : Any> builder(client: AsvaultClient) = Builder<R>(client)
    }

    fun execute(): R = this.client.execute(
        method = this.method,
        path = this.path,
        responseType = this.responseType,
        queryMap = this.queryMap,
        bodyMap = this.bodyMap,
        headersMap = this.headersMap
    )

}