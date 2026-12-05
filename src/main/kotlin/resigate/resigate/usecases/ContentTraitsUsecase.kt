package resigate.resigate.usecases

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import resigate.resigate.domain.ContentTraits
import resigate.resigate.domain.ContentTraits.CredentialExfiltrationEndpoint
import resigate.resigate.domain.ContentTraits.FormActionToForeignDomain
import resigate.resigate.domain.ContentTraits.FullPageForeignFrame
import resigate.resigate.domain.ContentTraits.ObfuscatedScript
import resigate.resigate.domain.ContentTraits.OtpCodeRequested
import resigate.resigate.domain.ContentTraits.PasswordFormPresent
import resigate.resigate.domain.ContentTraits.ResourcesFromImpersonatedDomain
import resigate.resigate.domain.ContentTraits.SuspiciousFileDownload
import resigate.resigate.domain.ContentTraits.UrgencyPhrases
import resigate.resigate.persistence.ContentTraitsEntity
import java.net.URI

private val OTP_LENGTH = 4..8
private val DECODE_CALLS = Regex("""\b(atob|unescape|decodeURIComponent|fromCharCode)\s*\(""")
private val DOM_WRITES = Regex("""document\.write|innerHTML|outerHTML|insertAdjacentHTML""")
private val PERCENT_SIZE = Regex("""^\s*(\d+(?:\.\d+)?)\s*(%|vw|vh)\s*$""")

internal fun analyzePage(document: Document, pageDomain: String, settings: ContentTraitsEntity): List<ContentTraits> =
    listOfNotNull(
        passwordFormPresent(document),
        formActionToForeignDomain(document, pageDomain, settings.trustedSsoDomains),
        credentialExfiltrationEndpoint(document, settings.exfiltrationEndpoints),
        otpCodeRequested(document, settings.otpPhrases),
        suspiciousFileDownload(document, settings.dangerousExtensions),
        urgencyPhrases(document, settings.urgencyPhrases),
        fullPageForeignFrame(document, pageDomain, settings.frameSizePercent),
        obfuscatedScript(document, settings.minBase64Length),
        resourcesFromImpersonatedDomain(document, pageDomain, settings.brandDomains, settings.minImpersonatedResources),
    )

private fun passwordFormPresent(document: Document): ContentTraits? =
    if (document.selectFirst("input[type=password]") != null) PasswordFormPresent else null

private fun formActionToForeignDomain(
    document: Document,
    pageDomain: String,
    trustedSsoDomains: List<String>
): ContentTraits? {
    for (form in document.select("form[action]")) {
        val actionHost = hostOf(form.absUrl("action")) ?: continue
        val isForeign = !sameSite(actionHost, pageDomain)
        val isTrustedSso = trustedSsoDomains.any { belongsTo(actionHost, it) }
        if (isForeign && !isTrustedSso) {
            return FormActionToForeignDomain(actionDomain = actionHost)
        }
    }
    return null
}

private fun credentialExfiltrationEndpoint(document: Document, endpoints: List<String>): ContentTraits? {
    for (form in document.select("form[action]")) {
        val action = form.absUrl("action")
        val endpoint = endpoints.firstOrNull { action.contains(it, ignoreCase = true) }
        if (endpoint != null) return CredentialExfiltrationEndpoint(endpoint = action, channel = endpoint)
    }
    for (script in document.select("script")) {
        val code = script.data() + " " + script.absUrl("src")
        val endpoint = endpoints.firstOrNull { code.contains(it, ignoreCase = true) }
        if (endpoint != null) return CredentialExfiltrationEndpoint(endpoint = endpoint, channel = endpoint)
    }
    return null
}

private fun otpCodeRequested(document: Document, otpPhrases: List<String>): ContentTraits? {
    val inputs = document.select("input")
    if (inputs.isEmpty()) return null

    val hasOtpAutocomplete = inputs.any { it.attr("autocomplete").equals("one-time-code", ignoreCase = true) }
    val hasShortNumericField = inputs.any {
        it.attr("inputmode").equals("numeric", ignoreCase = true) &&
            it.attr("maxlength").toIntOrNull() in OTP_LENGTH
    }
    val captions = document.select("label").map { it.text() } +
        inputs.flatMap { listOf(it.attr("placeholder"), it.attr("aria-label")) }
    val hasOtpCaption = captions.any { caption -> otpPhrases.any { caption.contains(it, ignoreCase = true) } }

    return if (hasOtpAutocomplete || hasShortNumericField || hasOtpCaption) OtpCodeRequested else null
}

private fun suspiciousFileDownload(document: Document, dangerousExtensions: List<String>): ContentTraits? {
    for (link in document.select("a[href]")) {
        val fileName = fileNameOf(link) ?: continue
        val extension = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        if (extension.isNotEmpty() && dangerousExtensions.any { it.equals(extension, ignoreCase = true) }) {
            return SuspiciousFileDownload(fileName = fileName, extension = extension)
        }
    }
    return null
}

private fun fileNameOf(link: Element): String? {
    val fromDownloadAttr = link.attr("download").trim()
    if (fromDownloadAttr.isNotEmpty()) return fromDownloadAttr

    val path = runCatching { URI(link.absUrl("href")).path }.getOrNull() ?: return null
    return path.substringAfterLast('/').ifBlank { null }
}

private fun urgencyPhrases(document: Document, phrases: List<String>): ContentTraits? {
    val text = document.body().text()
    val found = phrases.filter { text.contains(it, ignoreCase = true) }
    return if (found.isNotEmpty()) UrgencyPhrases(found) else null
}

private fun fullPageForeignFrame(document: Document, pageDomain: String, minSizePercent: Double): ContentTraits? {
    document.select("iframe[src], frame[src]").forEach { frame ->
        val src = frame.absUrl("src")
        val frameHost = hostOf(src) ?: return@forEach
        if (sameSite(frameHost, pageDomain)) return@forEach

        val insideFrameset = frame.tagName() == "frame"
        val width = sizePercent(frame, "width")
        val height = sizePercent(frame, "height")
        val coversPage = width != null && height != null && width >= minSizePercent && height >= minSizePercent

        if (insideFrameset || coversPage) return FullPageForeignFrame(src = src)
    }
    return null
}

private fun sizePercent(element: Element, property: String): Double? {
    val fromAttr = element.attr(property)
    val fromStyle = element.attr("style")
        .split(';')
        .map { it.split(':', limit = 2) }
        .firstOrNull { it.size == 2 && it[0].trim().equals(property, ignoreCase = true) }
        ?.get(1)
        .orEmpty()
    return listOf(fromStyle, fromAttr)
        .firstNotNullOfOrNull { PERCENT_SIZE.find(it)?.groupValues?.get(1)?.toDoubleOrNull() }
}

private fun obfuscatedScript(document: Document, minBase64Length: Int): ContentTraits? {
    val base64 = Regex("""[A-Za-z0-9+/]{$minBase64Length,}={0,2}""")
    val found = document.select("script").any { script ->
        val code = script.data()
        base64.containsMatchIn(code) && DECODE_CALLS.containsMatchIn(code) && DOM_WRITES.containsMatchIn(code)
    }
    return if (found) ObfuscatedScript else null
}

private fun resourcesFromImpersonatedDomain(
    document: Document,
    pageDomain: String,
    brandDomains: List<String>,
    minResources: Int
): ContentTraits? {
    val resourceHosts = (
        document.select("img[src], script[src]").map { it.absUrl("src") } +
            document.select("link[href]").map { it.absUrl("href") }
        )
        .mapNotNull { hostOf(it) }

    return brandDomains
        .filterNot { belongsTo(pageDomain, it) }
        .map { brand -> brand to resourceHosts.count { belongsTo(it, brand) } }
        .filter { (_, count) -> count >= minResources }
        .maxByOrNull { (_, count) -> count }
        ?.let { (brand, count) -> ResourcesFromImpersonatedDomain(sourceDomain = brand, resourceCount = count) }
}
