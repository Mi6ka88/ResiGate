package resigate.resigate.domain

sealed interface ContentTraits {

    data object PasswordFormPresent : ContentTraits

    data class FormActionToForeignDomain(
        val actionDomain: String
    ) : ContentTraits

    data class CredentialExfiltrationEndpoint(
        val endpoint: String,
        val channel: String
    ) : ContentTraits

    data object OtpCodeRequested : ContentTraits

    data class SuspiciousFileDownload(
        val fileName: String,
        val extension: String
    ) : ContentTraits

    data class UrgencyPhrases(
        val phrases: List<String>
    ) : ContentTraits

    data class FullPageForeignFrame(
        val src: String
    ) : ContentTraits

    data object ObfuscatedScript : ContentTraits

    data class ResourcesFromImpersonatedDomain(
        val sourceDomain: String,
        val resourceCount: Int
    ) : ContentTraits
}
