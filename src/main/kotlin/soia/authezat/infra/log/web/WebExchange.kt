package soia.authezat.infra.log.web

import jakarta.servlet.ServletRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.time.Duration

/**
 * Everything to be logged about a single web request, collected while it is being processed.
 */
class WebExchange(
    val request: HttpServletRequest,
    val response: HttpServletResponse,
) {

    var maskedUri: String = request.requestURI
    var requestBody: Any? = null
    var responseBody: Any? = null
    var exception: Throwable? = null

    private val startedNanoTime: Long = System.nanoTime()

    fun measureElapsed(): Duration = Duration.ofNanos(System.nanoTime() - startedNanoTime)

    fun attachTo(request: ServletRequest) = request.setAttribute(ATTRIBUTE_NAME, this)

    companion object {
        private val ATTRIBUTE_NAME: String = WebExchange::class.java.name

        fun findBy(request: ServletRequest): WebExchange? = request.getAttribute(ATTRIBUTE_NAME) as? WebExchange
    }

}
