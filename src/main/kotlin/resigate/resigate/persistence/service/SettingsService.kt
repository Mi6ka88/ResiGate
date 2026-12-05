package resigate.resigate.persistence.service

import org.springframework.stereotype.Service
import resigate.resigate.persistence.AsuTpSettingsRepository
import resigate.resigate.persistence.AsuTpTraitsEntity
import resigate.resigate.persistence.ContentSettingsRepository
import resigate.resigate.persistence.ContentTraitsEntity
import resigate.resigate.persistence.UrlEntity
import resigate.resigate.persistence.UrlSettingsRepository

@Service
class SettingsService(
    private val urlSettingsRepository: UrlSettingsRepository,
    private val contentSettingsRepository: ContentSettingsRepository,
    private val asuTpSettingsRepository: AsuTpSettingsRepository
) {
    fun getUrlSettings(): UrlEntity? = urlSettingsRepository.findFirstByOrderByIdAsc()

    fun getContentSettings(): ContentTraitsEntity? = contentSettingsRepository.findFirstByOrderByIdAsc()

    fun getAsuTpSettings(): AsuTpTraitsEntity? = asuTpSettingsRepository.findFirstByOrderByIdAsc()
}
