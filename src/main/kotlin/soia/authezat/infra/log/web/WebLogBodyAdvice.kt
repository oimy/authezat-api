package soia.authezat.infra.log.web

import org.springframework.core.MethodParameter
import org.springframework.http.HttpInputMessage
import org.springframework.http.MediaType
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice
import soia.authezat.infra.log.annotations.Masked
import java.lang.reflect.Type

/**
 * Hands over the request and response body objects to the current [WebExchange].
 *
 * Objects are collected instead of raw bytes, because [Masked] can only be found on their types.
 */
@ControllerAdvice
class WebLogBodyAdvice : RequestBodyAdviceAdapter(), ResponseBodyAdvice<Any> {

    override fun supports(
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>,
    ): Boolean = true

    override fun afterBodyRead(
        body: Any,
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>,
    ): Any {
        findExchange()?.requestBody = if (parameter.hasParameterAnnotation(Masked::class.java)) MASK else body
        return body
    }

    override fun supports(returnType: MethodParameter, converterType: Class<out HttpMessageConverter<*>>): Boolean =
        true

    override fun beforeBodyWrite(
        body: Any?,
        returnType: MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out HttpMessageConverter<*>>,
        request: ServerHttpRequest,
        response: ServerHttpResponse,
    ): Any? {
        findExchange()?.responseBody = body
        return body
    }

    private fun findExchange(): WebExchange? =
        (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)
            ?.let { WebExchange.findBy(it.request) }

}
