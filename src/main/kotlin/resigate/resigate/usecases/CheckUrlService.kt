package resigate.resigate.usecases

import arrow.core.Either
import arrow.core.raise.context.either
import arrow.core.raise.context.ensure
import arrow.core.raise.context.ensureNotNull
import org.springframework.stereotype.Service
import resigate.resigate.domain.UrlCheckResult
import resigate.resigate.domain.UrlTraits
import resigate.resigate.persistence.service.SettingsService
import java.net.URI

private val STANDARD_PORTS = setOf(80, 443)
private val IPV4 = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

@Service
class CheckUrlService(private val settingsService: SettingsService) : CheckUrlUseCase {
    override fun execute(request: CheckUrlUseCase.Request): Either<UrlCheckError, UrlCheckResult> = either {
        val url = request.url.trim()
        ensure(url.isNotBlank()) { UrlCheckError.BlankUrl }

        val uri = ensureNotNull(runCatching { URI(url) }.getOrNull()) { UrlCheckError.InvalidUrl(url) }
        val domain = ensureNotNull(uri.host) { UrlCheckError.InvalidUrl(url) }

        val urlSettings = ensureNotNull(settingsService.getUrlSettings())
            { UrlCheckError.SettingsNotConfigured }

        val traits = listOfNotNull(
            notHttps(url),
            excessiveLength(url, urlSettings.maxUrlLength),
            tooManySubdomains(domain, urlSettings.maxSubdomains),
            ipAddressAsHost(domain),
            userInfoInUrl(uri),
            punycodeDomain(domain),
            nonStandardPort(uri),
        )

        UrlCheckResult(url, domain, traits)
    }

    private fun notHttps(url: String): UrlTraits? =
        if (!url.startsWith("https://", ignoreCase = true)) UrlTraits.NoHttps else null

    private fun excessiveLength(url: String, maxUrlLength: Int): UrlTraits? =
        if (url.length > maxUrlLength) UrlTraits.ExcessiveLength(url.length) else null

    private fun tooManySubdomains(domain: String, maxSubdomains: Int): UrlTraits? {
        val count = domain.split(".").size - 2
        return if (count > maxSubdomains) UrlTraits.TooManySubdomains(count) else null
    }

    private fun ipAddressAsHost(domain: String): UrlTraits? =
        if (IPV4.matches(domain) || domain.startsWith("[")) UrlTraits.IpAddressAsHost else null

    private fun userInfoInUrl(uri: URI): UrlTraits? =
        uri.userInfo?.let { UrlTraits.UserInfoInUrl(it) }

    private fun punycodeDomain(domain: String): UrlTraits? =
        if (domain.lowercase().split(".").any { it.startsWith("xn--") }) UrlTraits.PunycodeDomain else null

    private fun nonStandardPort(uri: URI): UrlTraits? =
        if (uri.port != -1 && uri.port !in STANDARD_PORTS) UrlTraits.NonStandardPort(uri.port) else null
}
