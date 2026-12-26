package soia.authezat.infra.log.web

import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.DefaultParameterNameDiscoverer
import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.util.UriComponentsBuilder
import soia.authezat.infra.log.annotations.Masked
import java.net.URLDecoder

/**
 * Builds the URI of a request whose [Masked] path variables and query parameters are hidden.
 *
 * It depends on the matched controller, so it must be called after the request has been dispatched.
 */
@Component
class UriMasker {

    private val parameterNameDiscoverer = DefaultParameterNameDiscoverer()

    fun mask(request: HttpServletRequest): String {
        val handlerMethod = request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE) as? HandlerMethod
        val maskedParameters: List<MethodParameter> = handlerMethod?.methodParameters.orEmpty()
            .filter { it.hasParameterAnnotation(Masked::class.java) }

        val path = maskPath(request, maskedParameters)
        val query = request.queryString?.let { queryString ->
            // without a matched controller nobody knows what is sensitive, so every value is hidden
            maskQuery(queryString) { name -> handlerMethod == null || name in findQueryNames(maskedParameters) }
        }
        return if (query == null) path else "$path?$query"
    }

    private fun maskPath(request: HttpServletRequest, maskedParameters: List<MethodParameter>): String {
        val maskedNames: List<String> = maskedParameters.mapNotNull { parameter ->
            parameter.getParameterAnnotation(PathVariable::class.java)
                ?.let { it.name.ifEmpty { parameter.discoverName() } }
        }
        if (maskedNames.isEmpty()) return request.requestURI

        val pattern: String = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE).toString()
        val variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) as? Map<*, *>
        val maskedVariables: Map<String, Any?> = variables.orEmpty().entries
            .associate { (name, value) -> name.toString() to if (name in maskedNames) MASK else value }
        return runCatching {
            request.contextPath + UriComponentsBuilder.fromPath(pattern).buildAndExpand(maskedVariables).toUriString()
        }.getOrDefault(pattern)
    }

    private fun findQueryNames(maskedParameters: List<MethodParameter>): List<String> =
        maskedParameters.mapNotNull { parameter ->
            parameter.getParameterAnnotation(RequestParam::class.java)?.name.orEmpty()
                .ifEmpty { parameter.discoverName() }
        }

    private fun maskQuery(queryString: String, isMasked: (name: String) -> Boolean): String =
        queryString.split("&").joinToString("&") { pair ->
            val encodedName = pair.substringBefore("=")
            val name: String? = runCatching { URLDecoder.decode(encodedName, Charsets.UTF_8) }.getOrNull()
            if (name == null || isMasked(name)) "$encodedName=$MASK" else pair
        }

    private fun MethodParameter.discoverName(): String? {
        initParameterNameDiscovery(parameterNameDiscoverer)
        return parameterName
    }

}
