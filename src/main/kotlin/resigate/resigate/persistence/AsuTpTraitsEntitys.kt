package resigate.resigate.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.springframework.data.jpa.repository.JpaRepository

@Entity
class AsuTpTraitsEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val maxLookalikeDistance: Int,
    val minLookalikeDomainLength: Int,
    val organizationDomains: List<String>,
    val procurementPhrases: List<String>,
    val firmwareExtensions: List<String>
)

interface AsuTpSettingsRepository : SettingsRepository<AsuTpTraitsEntity>

@Entity
class RemoteAccessPortalEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val product: String,
    val keywords: List<String>,
    val legitimateHosts: List<String>
)

interface RemoteAccessPortalRepository : JpaRepository<RemoteAccessPortalEntity, Long>

@Entity
class VendorEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val name: String,
    val aliases: List<String>,
    val trustedDomains: List<String>
)

interface VendorRepository : JpaRepository<VendorEntity, Long>