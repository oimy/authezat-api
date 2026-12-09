package soia.authezat.infra.asvault

import org.springframework.http.HttpMethod
import kotlin.reflect.KClass

abstract class AsvaultApi(private val client: AsvaultClient) {

    fun request(method: HttpMethod, path: String) =
        AsvaultRequest.builder<Unit>(this.client)
            .method(method)
            .path("/v1$path")

    fun <R : Any> request(method: HttpMethod, path: String, responseType: KClass<R>) =
        AsvaultRequest.builder<R>(this.client)
            .method(method)
            .path("/v1$path")
            .responseType(responseType)

}