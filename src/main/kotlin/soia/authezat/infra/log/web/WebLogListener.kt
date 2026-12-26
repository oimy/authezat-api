package soia.authezat.infra.log.web

import jakarta.servlet.ServletRequestEvent
import jakarta.servlet.ServletRequestListener
import org.springframework.stereotype.Component
import org.springframework.validation.BindingResult
import soia.authezat.infra.log.Logging
import tools.jackson.core.JacksonException

/**
 * Writes exactly one log per web request.
 *
 * A request is destroyed after its error response has been written, unlike filters which end before that.
 */
@Component
class WebLogListener(
    private val bodyMasker: BodyMasker,
) : ServletRequestListener {

    override fun requestDestroyed(event: ServletRequestEvent) {
        val exchange: WebExchange = WebExchange.findBy(event.servletRequest) ?: return
        log.info { describe(exchange) }
    }

    private fun describe(exchange: WebExchange): String =
        listOfNotNull(
            exchange.request.method,
            exchange.maskedUri,
            exchange.response.status,
            "${exchange.measureElapsed().toMillis()}ms",
            "client=${exchange.request.remoteAddr}",
            describeRequestBody(exchange)?.let { "request=$it" },
            exchange.responseBody?.let { "response=${bodyMasker.mask(it)}" },
            exchange.exception?.let { "error=${describeException(it)}" },
        ).joinToString(" ")

    private fun describeRequestBody(exchange: WebExchange): String? {
        val requestBody: Any = exchange.requestBody
            ?: return exchange.request.contentLengthLong.takeIf { it > 0 }?.let { "[unread $it bytes]" }
        return bodyMasker.mask(requestBody)
    }

    /**
     * Exception messages may contain the rejected value itself, so only its type and location are described.
     */
    private fun describeException(exception: Throwable): String {
        val cause: Throwable? = exception.cause
        val location: String? = when {
            exception is BindingResult -> exception.fieldErrors.joinToString { "${it.field}:${it.code}" }
            cause is JacksonException -> cause.path.joinToString(".") { it.propertyName ?: "[${it.index}]" }
            else -> null
        }
        return exception.javaClass.simpleName + location?.ifEmpty { null }?.let { "($it)" }.orEmpty()
    }

    companion object : Logging()

}
