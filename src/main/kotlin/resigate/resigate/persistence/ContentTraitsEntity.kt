package resigate.resigate.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Suppress("LongParameterList")
@Entity
class ContentTraitsEntity(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var minBase64Length: Int,
    var minImpersonatedResources: Int,
    var maxPageSizeKb: Int,
    var frameSizePercent: Double,
    var urgencyPhrases: List<String>,
    var otpPhrases: List<String>,
    var dangerousExtensions: List<String>,
    var trustedSsoDomains: List<String>,
    var exfiltrationEndpoints: List<String>,
    var brandDomains: List<String>,
)

interface ContentSettingsRepository : SettingsRepository<ContentTraitsEntity>
