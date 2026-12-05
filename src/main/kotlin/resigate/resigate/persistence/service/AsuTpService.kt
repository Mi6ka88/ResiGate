package resigate.resigate.persistence.service

import org.springframework.stereotype.Service
import resigate.resigate.persistence.RemoteAccessPortalEntity
import resigate.resigate.persistence.RemoteAccessPortalRepository
import resigate.resigate.persistence.VendorEntity
import resigate.resigate.persistence.VendorRepository

@Service
class AsuTpService(
    private val vendorRepository: VendorRepository,
    private val remoteAccessPortalRepository: RemoteAccessPortalRepository
) {
    fun getVendors(): List<VendorEntity> = vendorRepository.findAll()
    fun getRemoteAccessPortals(): List<RemoteAccessPortalEntity> = remoteAccessPortalRepository.findAll()
}