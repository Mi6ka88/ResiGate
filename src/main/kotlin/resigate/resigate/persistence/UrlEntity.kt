package resigate.resigate.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Suppress("LongParameterList")
@Entity
class UrlEntity(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var maxUrlLength: Int,
    var maxSubdomains: Int,
    var suspiciousKeywords: List<String>
)

interface UrlTraitsRepository: JpaRepository<UrlEntity, Long>{
    fun findFirstByOrderByIdAsc(): UrlEntity?
}