package resigate.resigate.persistence.service

import org.springframework.stereotype.Service
import resigate.resigate.persistence.UrlTraitsRepository

@Service
class UrlTraitsService(private val urlTraitsRepository: UrlTraitsRepository){
    fun getSettings() = urlTraitsRepository.findFirstByOrderByIdAsc()
}