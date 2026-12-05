package resigate.resigate.usecases

import org.jsoup.nodes.Document
import org.springframework.stereotype.Component
import resigate.resigate.domain.AsuTpProfileTraits
import resigate.resigate.domain.levenshtein
import resigate.resigate.persistence.AsuTpTraitsEntity
import resigate.resigate.persistence.RemoteAccessPortalEntity
import resigate.resigate.persistence.VendorEntity
import resigate.resigate.persistence.service.AsuTpService

@Component
class AsuTpUsecase(
    private val asuTpService: AsuTpService,
) {
    fun analyzeAsuTpTraits(
        document: Document,
        pageDomain: String,
        settings: AsuTpTraitsEntity
    ): List<AsuTpProfileTraits> {
        val vendors = asuTpService.getVendors()
        val portals = asuTpService.getRemoteAccessPortals()

        return listOfNotNull(
            impersonatesVendor(document, pageDomain, vendors),
            fakeVendorSoftwareDownload(document, pageDomain, vendors, settings.firmwareExtensions),
            remoteAccessPortalImpersonation(document, pageDomain, portals),
            organizationDomainLookalike(document, pageDomain, settings),
            procurementLure(document, settings.procurementPhrases),
        )
    }

    private fun impersonatesVendor(
        document: Document,
        pageDomain: String,
        vendors: List<VendorEntity>,
    ): AsuTpProfileTraits? {
        val vendor = getVendorFromPage(vendors, document) ?: return null
        if (belongsToAny(pageDomain, vendor.trustedDomains)) return null
        return AsuTpProfileTraits.ImpersonatesVendor(vendor.name)
    }

    private fun fakeVendorSoftwareDownload(
        document: Document,
        pageDomain: String,
        vendors: List<VendorEntity>,
        firmwareExtensions: List<String>,
    ): AsuTpProfileTraits? {
        val vendor = getVendorFromPage(vendors, document) ?: return null
        if (belongsToAny(pageDomain, vendor.trustedDomains)) return null
        val downloadLinks = buildList {
            document.select("a[href]")
                .map { it.absUrl("href") }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("a[download]")
                .map { it.attr("download") }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("iframe[src]")
                .map { it.absUrl("src") }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("""form[action]""")
                .map { it.absUrl("action") }
                .filter { it.isNotBlank() }
                .forEach(::add)
        }.distinct()
        val resultFile = downloadLinks
            .map { it.substringBefore('?').substringBefore('#').substringAfterLast('/') }
            .firstOrNull { fileName ->
                fileName.substringAfterLast('.', "").lowercase() in firmwareExtensions
            } ?: return null
        return AsuTpProfileTraits.FakeVendorSoftwareDownload(vendor.name, resultFile)
    }

    private fun remoteAccessPortalImpersonation(
        document: Document,
        pageDomain: String,
        portals: List<RemoteAccessPortalEntity>,
    ): AsuTpProfileTraits? {
        val content = buildList {
            document.selectFirst("title")
                ?.text()
                ?.takeIf { it.isNotBlank() }
                ?.let(::add)
            document.selectFirst("""meta[property="og:site_name"]""")
                ?.attr("content")
                ?.takeIf { it.isNotBlank() }
                ?.let(::add)
            document.select("h1, h2, h3")
                .map { it.text() }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("img[alt]")
                .map { it.attr("alt") }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("img[src]")
                .map { it.attr("src").substringBefore('?').substringAfterLast('/') }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("label, button, input[type=submit]")
                .map { it.text().ifBlank { it.attr("value") } }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("footer")
                .map { it.text() }
                .filter { it.isNotBlank() }
                .forEach(::add)
        }.joinToString(" ")
        val portal = portals
            .firstOrNull { portal ->
                portal.keywords
                    .any { keyword -> content.contains(keyword, ignoreCase = true) }
            } ?: return null
        if (belongsToAny(pageDomain, portal.legitimateHosts)) return null
        return AsuTpProfileTraits.RemoteAccessPortalImpersonation(portal.product)
    }

    private fun getVendorFromPage(vendors: List<VendorEntity>, document: Document): VendorEntity? {
        val content = buildList {
            document.selectFirst("title")
                ?.text()
                ?.takeIf { it.isNotBlank() }
                ?.let(::add)
            document.selectFirst("""meta[property="og:site_name"]""")
                ?.attr("content")
                ?.takeIf { it.isNotBlank() }
                ?.let(::add)
            document.select("h1, h2")
                .map { it.text() }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("img[alt]")
                .map { it.attr("alt") }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("footer")
                .map { it.text() }
                .filter { it.isNotBlank() }
                .forEach(::add)
        }.joinToString(" ")

        return vendors.firstOrNull { vendor ->
            vendor.aliases.any { alias -> content.contains(alias, ignoreCase = true) }
        }
    }

    private fun organizationDomainLookalike(
        document: Document,
        pageDomain: String,
        settings: AsuTpTraitsEntity,
    ): AsuTpProfileTraits? {
        val hosts = buildList {
            add(pageDomain)
            document.select("form[action]")
                .mapNotNull { hostOf(it.absUrl("action")) }
                .forEach(::add)
        }.distinct()

        return hosts
            .filterNot { host -> belongsToAny(host, settings.organizationDomains) }
            .map { host -> secondLevelName(host) }
            .filter { name -> name.length >= settings.minLookalikeDomainLength }
            .firstNotNullOfOrNull { name ->
                settings.organizationDomains.firstNotNullOfOrNull { organizationDomain ->
                    val distance = levenshtein(name, secondLevelName(organizationDomain))
                    if (distance <= settings.maxLookalikeDistance) {
                        AsuTpProfileTraits.OrganizationDomainLookalike(organizationDomain, distance)
                    } else {
                        null
                    }
                }
            }
    }

    private fun procurementLure(document: Document, procurementPhrases: List<String>): AsuTpProfileTraits? {
        val content = buildList {
            document.title()
                .takeIf { it.isNotBlank() }
                ?.let(::add)
            document.body()
                .text()
                .takeIf { it.isNotBlank() }
                ?.let(::add)
            document.select("a[href]")
                .map { it.absUrl("href").substringBefore('?').substringAfterLast('/') }
                .map { it.replace('_', ' ').replace('-', ' ') }
                .filter { it.isNotBlank() }
                .forEach(::add)
            document.select("a[download]")
                .map { it.attr("download").replace('_', ' ').replace('-', ' ') }
                .filter { it.isNotBlank() }
                .forEach(::add)
        }.joinToString(" ")
        return procurementPhrases
            .filter { phrase -> content.contains(phrase, ignoreCase = true) }
            .takeIf { it.isNotEmpty() }
            ?.let(AsuTpProfileTraits::ProcurementLure)
    }

    private fun secondLevelName(host: String): String =
        host.lowercase().split('.').takeLast(2).first()
}
