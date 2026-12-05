package resigate.resigate.domain

import java.time.LocalDate


sealed interface UrlTraits {
    data object NoHttps : UrlTraits

    data class ExcessiveLength(
        val length: Int
    ) : UrlTraits

    data class TooManySubdomains(
        val count: Int
    ) : UrlTraits

    data object IpAddressAsHost : UrlTraits

    data class UserInfoInUrl(
        val userInfo: String
    ) : UrlTraits

    data object PunycodeDomain : UrlTraits

    data class LookalikeDomain(
        val trustedDomain: String,
        val distance: Int
    ) : UrlTraits

    data class NonStandardPort(
        val port: Int
    ) : UrlTraits

    data class DomainAge(
        val age: LocalDate
    ) : UrlTraits
}
