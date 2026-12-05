package resigate.resigate.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class ContentTraitsEntity(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var minBase64Length: Int,
    var minImpersonatedResources: Int,
    var maxPageSizeKb: Int,
    var frameSizePercent: Double,
)