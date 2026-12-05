package resigate.resigate.usecases

import arrow.core.Either
import resigate.resigate.domain.UrlTraits

interface CheckUrlUseCase {
    fun execute(request: Request): Either<Error, List<UrlTraits>>

    data class Request(val url: String)

    sealed class Error {
        object BlankUrl : Error()
        class InvalidUrl(val url: String) : Error()
        object SettingsNotConfigured : Error()
    }
}