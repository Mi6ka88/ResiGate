package resigate.resigate.usecases

import arrow.core.Either
import resigate.resigate.domain.UrlCheckResult

interface CheckUrlUseCase {
    fun execute(request: Request): Either<UrlCheckError, UrlCheckResult>

    data class Request(val url: String)
}

sealed class UrlCheckError {
    object BlankUrl : UrlCheckError()
    class InvalidUrl(val url: String) : UrlCheckError()
    object SettingsNotConfigured : UrlCheckError()
}
