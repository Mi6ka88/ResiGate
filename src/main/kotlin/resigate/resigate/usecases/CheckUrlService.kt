package resigate.resigate.usecases

import arrow.core.Either
import arrow.core.raise.context.either
import arrow.core.raise.context.ensure
import arrow.core.raise.context.ensureNotNull
import org.springframework.stereotype.Service
import resigate.resigate.domain.UrlTraits
import resigate.resigate.persistence.service.UrlTraitsService
import java.net.URI

private val STANDARD_PORTS = setOf(80, 443)
private val IPV4 = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

@Service
class CheckUrlService(private val urlTraitsService: UrlTraitsService) : CheckUrlUseCase {
    override fun execute(request: CheckUrlUseCase.Request): Either<CheckUrlUseCase.Error, List<UrlTraits>> = either {
        val url = request.url.trim()
        ensure(url.isNotBlank()) { CheckUrlUseCase.Error.BlankUrl }

        val uri = ensureNotNull(runCatching { URI(url) }.getOrNull()) { CheckUrlUseCase.Error.InvalidUrl(url) }
        val domain = ensureNotNull(uri.host) { CheckUrlUseCase.Error.InvalidUrl(url) }

        val urlSettings = ensureNotNull(urlTraitsService.getSettings()) { CheckUrlUseCase.Error.SettingsNotConfigured }

        listOfNotNull(
            notHttps(url, domain),
            excessiveLength(url, domain, urlSettings.maxUrlLength),
            tooManySubdomains(url, domain, urlSettings.maxSubdomains),
            ipAddressAsHost(url, domain),
            userInfoInUrl(url, domain, uri),
            punycodeDomain(url, domain),
            nonStandardPort(url, domain, uri),
        )
    }

    private fun notHttps(url: String, domain: String): UrlTraits? =
        if (!url.startsWith("https://", ignoreCase = true)) UrlTraits.NoHttps(url, domain) else null

    private fun excessiveLength(url: String, domain: String, maxUrlLength: Int): UrlTraits? =
        if (url.length > maxUrlLength) UrlTraits.ExcessiveLength(url, domain, url.length) else null

    private fun tooManySubdomains(url: String, domain: String, maxSubdomains: Int): UrlTraits? {
        val count = domain.split(".").size - 2
        return if (count > maxSubdomains) UrlTraits.TooManySubdomains(url, domain, count) else null
    }

    private fun ipAddressAsHost(url: String, domain: String): UrlTraits? =
        if (IPV4.matches(domain) || domain.startsWith("[")) UrlTraits.IpAddressAsHost(url, domain) else null

    private fun userInfoInUrl(url: String, domain: String, uri: URI): UrlTraits? =
        uri.userInfo?.let { UrlTraits.UserInfoInUrl(url, domain, it) }

    private fun punycodeDomain(url: String, domain: String): UrlTraits? =
        if (domain.lowercase().split(".").any { it.startsWith("xn--") }) UrlTraits.PunycodeDomain(url, domain) else null

    private fun nonStandardPort(url: String, domain: String, uri: URI): UrlTraits? =
        if (uri.port != -1 && uri.port !in STANDARD_PORTS) UrlTraits.NonStandardPort(url, domain, uri.port) else null
    }