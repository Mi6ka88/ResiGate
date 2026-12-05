package resigate.resigate.usecases

import java.net.InetAddress
import java.net.URI

internal fun hostOf(url: String): String? =
    runCatching { URI(url).host?.lowercase() }.getOrNull()

internal fun belongsTo(host: String, domain: String): Boolean =
    host.equals(domain, ignoreCase = true) || host.endsWith(".$domain", ignoreCase = true)

internal fun belongsToAny(host: String, domains: List<String>): Boolean =
    domains.any { domain -> belongsTo(host, domain) }

internal fun sameSite(a: String, b: String): Boolean {
    fun site(host: String) = host.lowercase().split('.').takeLast(2).joinToString(".")
    return site(a) == site(b)
}

internal fun isInternalAddress(host: String): Boolean =
    runCatching {
        InetAddress.getAllByName(host).any {
            it.isLoopbackAddress || it.isSiteLocalAddress || it.isLinkLocalAddress || it.isAnyLocalAddress
        }
    }.getOrDefault(false)
