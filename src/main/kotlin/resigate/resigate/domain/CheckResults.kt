package resigate.resigate.domain

data class UrlCheckResult(
    val url: String,
    val domain: String,
    val traits: List<UrlTraits>
)

data class PageCheckResult(
    val url: String,
    val finalUrl: String,
    val domain: String,
    val contentTraits: List<ContentTraits>,
    val asuTpTraits: List<AsuTpProfileTraits>
) {
    val redirected: Boolean get() = url != finalUrl
}
