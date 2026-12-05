package resigate.resigate.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.NoRepositoryBean

@NoRepositoryBean
interface SettingsRepository<T : Any> : JpaRepository<T, Long> {
    fun findFirstByOrderByIdAsc(): T?
}
