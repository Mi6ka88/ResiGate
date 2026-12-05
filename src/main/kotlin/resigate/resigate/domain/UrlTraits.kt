package resigate.resigate.domain

import java.time.LocalDate

sealed class UrlTraits (val url:String, val domain:String) {
    class NoHttps(
        url: String,
        domain: String
    ) : UrlTraits(url, domain)

    class ExcessiveLength(
        url: String,
        domain: String,
        val length: Int
    ) : UrlTraits(url, domain)

    class TooManySubdomains(
        url: String,
        domain: String,
        val count: Int
    ) : UrlTraits(url, domain)

    class IpAddressAsHost(
        url: String,
        domain: String
    ) : UrlTraits(url, domain)

    class UserInfoInUrl(
        url: String,
        domain: String,
        val userInfo: String
    ) : UrlTraits(url, domain)

    class SuspiciousKeywords(
        url: String,
        domain: String,
        val keywords: List<String>
    ) : UrlTraits(url, domain)

    class PunycodeDomain(
        url: String,
        domain: String
    ) : UrlTraits(url, domain)

    class LookalikeDomain(
        url: String,
        domain: String,
        val trustedDomain: String,
        val distance: Int
    ) : UrlTraits(url, domain)

    class NonStandardPort(
        url: String,
        domain: String,
        val port: Int
    ) : UrlTraits(url, domain)

    class DomainAge(
        url: String,
        domain: String,
        val age: LocalDate
    ) : UrlTraits(url, domain)
}