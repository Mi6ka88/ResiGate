package resigate.resigate.usecases

import arrow.core.Either
import arrow.core.raise.context.either
import arrow.core.raise.context.ensure
import arrow.core.raise.context.ensureNotNull
import arrow.core.raise.context.raise
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import resigate.resigate.domain.PageCheckResult
import resigate.resigate.persistence.service.SettingsService

private val log = KotlinLogging.logger { }

@Component
class CheckPageContent(
    private val settingsService: SettingsService,
    private val htmlFetcher: HtmlFetcher,
    private val asuTpUsecase: AsuTpUsecase,
) {
    fun checkPage(url: String): Either<PageCheckError, PageCheckResult> = either {
        val trimmed = url.trim()
        val host = ensureNotNull(hostOf(trimmed)) { PageCheckError.InvalidUrl(trimmed) }
        ensure(!isInternalAddress(host)) { PageCheckError.InternalAddress(host) }

        val contentSettings =
            ensureNotNull(settingsService.getContentSettings()) { PageCheckError.SettingsNotConfigured }
        val asuTpSettings = ensureNotNull(settingsService.getAsuTpSettings()) { PageCheckError.SettingsNotConfigured }

        val document = runCatching { htmlFetcher.fetchHtml(trimmed, contentSettings.maxPageSizeKb) }
            .onFailure { log.warn(it) { "Не удалось загрузить страницу $trimmed" } }
            .getOrElse { raise(PageCheckError.PageUnavailable) }

        val finalUrl = document.location().ifBlank { trimmed }
        val pageDomain = hostOf(finalUrl) ?: host

        PageCheckResult(
            url = trimmed,
            finalUrl = finalUrl,
            domain = pageDomain,
            contentTraits = analyzePage(document, pageDomain, contentSettings),
            asuTpTraits = asuTpUsecase.analyzeAsuTpTraits(document, pageDomain, asuTpSettings),
        )
    }
}

sealed class PageCheckError {
    class InvalidUrl(val url: String) : PageCheckError()
    class InternalAddress(val host: String) : PageCheckError()
    object PageUnavailable : PageCheckError()
    object SettingsNotConfigured : PageCheckError()
}
