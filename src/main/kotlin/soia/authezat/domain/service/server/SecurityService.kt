package soia.authezat.domain.service.server

interface SecurityService {

    /**
     * Checks that the given URL is safe to be registered as a server, and throws if it is not.
     *
     * This prevents server-side request forgery (SSRF) through URLs pointing to internal resources.
     * The URL must use HTTPS, must have a host and must not contain user info. The host is resolved by DNS,
     * and every resolved address must be outside the loopback, private, link-local and other reserved ranges
     * that are blocked. Hosts such as `localhost` and cloud metadata servers are rejected by name.
     *
     * The result is only valid at the time of the call, because the host may resolve to another address later.
     *
     * @param url the URL to check
     * @throws IllegalArgumentException if the URL is blank, is malformed, violates any of the rules or its host cannot be resolved
     */
    fun evaluateUrlOrThrow(url: String)

}