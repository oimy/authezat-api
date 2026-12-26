package soia.authezat.infra.log.web

import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.servlet.DispatcherServlet

/**
 * Starts a [WebExchange] before any other filter so that even rejected requests are logged.
 *
 * The URI and the exception are resolved here, because an error dispatch replaces the matched controller afterward.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class WebLogFilter(
    private val uriMasker: UriMasker,
) : Filter {

    override fun doFilter(request: ServletRequest, response: ServletResponse, chain: FilterChain) {
        if (request !is HttpServletRequest || response !is HttpServletResponse) return chain.doFilter(request, response)

        val exchange = WebExchange(request = request, response = response)
        exchange.attachTo(request)
        try {
            chain.doFilter(request, response)
            exchange.exception = request.getAttribute(DispatcherServlet.EXCEPTION_ATTRIBUTE) as? Throwable
        } catch (e: Throwable) {
            exchange.exception = if (e is ServletException) e.rootCause ?: e else e
            exchange.responseBody = null
            throw e
        } finally {
            exchange.maskedUri = uriMasker.mask(request)
        }
    }

}
