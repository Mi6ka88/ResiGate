package resigate.resigate.domain

sealed interface AsuTpProfileTraits {

    data class ImpersonatesVendor(
        val vendor: String
    ) : AsuTpProfileTraits

    data class FakeVendorSoftwareDownload(
        val vendor: String,
        val fileName: String
    ) : AsuTpProfileTraits

    data class RemoteAccessPortalImpersonation(
        val product: String
    ) : AsuTpProfileTraits

    data class OrganizationDomainLookalike(
        val organizationDomain: String,
        val distance: Int
    ) : AsuTpProfileTraits

    data class ProcurementLure(
        val phrases: List<String>
    ) : AsuTpProfileTraits
}
