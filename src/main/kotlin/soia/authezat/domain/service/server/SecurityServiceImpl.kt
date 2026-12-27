package soia.authezat.domain.service.server

import org.springframework.stereotype.Service
import java.net.InetAddress
import java.net.URI
import java.net.URISyntaxException
import java.net.UnknownHostException

@Service(value = "ServerSecurityService")
class SecurityServiceImpl : SecurityService {

    companion object {
        private val allowedSchemes = setOf("https")
        private val blockedHosts = setOf("localhost", "metadata.google.internal", "metadata.goog")
    }

    override fun evaluateUrlOrThrow(url: String) {
        require(url.isNotBlank()) { "url must not be blank" }

        val uri = try {
            URI(url.trim())
        } catch (e: URISyntaxException) {
            throw IllegalArgumentException("invalid url", e)
        }
        val scheme = uri.scheme?.lowercase()
            ?: throw IllegalArgumentException("url scheme is required")
        require(scheme in allowedSchemes) { "unsupported scheme: $scheme" }

        require(uri.userInfo == null) { "user info is not allowed in url" }
        val host = uri.host?.lowercase()?.trimEnd('.')
            ?: throw IllegalArgumentException("url host is required")
        require(host !in blockedHosts) { "blocked host: $host" }

        val addresses = try {
            InetAddress.getAllByName(host)
        } catch (e: UnknownHostException) {
            throw IllegalArgumentException("failed to resolve host: $host", e)
        }
        require(addresses.isNotEmpty()) { "no IP addresses resolved for host: $host" }

        for (addr in addresses) {
            require(!addr.isForbiddenAddress()) {
                "Forbidden target IP address: ${addr.hostAddress}"
            }
        }
    }

    private fun InetAddress.isForbiddenAddress(): Boolean {
        if (
            this.isAnyLocalAddress || // 0.0.0.0, ::
            this.isLoopbackAddress || // 127.0.0.0/8, ::1
            this.isLinkLocalAddress || // 169.254.0.0/16, fe80::/10
            this.isSiteLocalAddress || // 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16
            this.isMulticastAddress
        ) {
            return true
        }

        val bytes = this.address
        return when (bytes.size) {
            4    -> {
                val b0 = bytes[0].toInt() and 0xFF
                val b1 = bytes[1].toInt() and 0xFF
                (b0 == 100 && b1 in 64..127) ||
                    (b0 == 192 && b1 == 0 && (bytes[2].toInt() and 0xFF) == 0) ||
                    (b0 == 198 && b1 in 18..19)
            }
            16   -> {
                val b0 = bytes[0].toInt() and 0xFF
                val b1 = bytes[1].toInt() and 0xFF
                (b0 and 0xFE) == 0xFC ||
                    (bytes.sliceArray(0..9)
                        .all { it == 0.toByte() } && b1 == 0xFF && (bytes[2].toInt() and 0xFF) == 0xFF)
            }
            else -> true
        }
    }
}