object Versions {
    const val kotlin = "2.4.21"
    const val springBoot = "4.2.0"
    const val springDependencyManagement = "1.1.7"
    const val java = 17

    const val arrow = "2.2.2.1"
    const val jsoup = "1.23.2"
    const val kotlinLogging = "8.0.7"
}

object Plugins {
    const val kotlinJvm = "jvm"
    const val kotlinSpring = "plugin.spring"
    const val kotlinJpa = "plugin.jpa"
    const val springBoot = "org.springframework.boot"
    const val springDependencyManagement = "io.spring.dependency-management"
}

object Libs {
    const val springBootDataJpaStarter = "org.springframework.boot:spring-boot-starter-data-jpa"
    const val kotlinReflect = "org.jetbrains.kotlin:kotlin-reflect"
    const val postgresqlDriver = "org.postgresql:postgresql"

    const val arrowCore = "io.arrow-kt:arrow-core:${Versions.arrow}"
    const val jsoup = "org.jsoup:jsoup:${Versions.jsoup}"
    const val kotlinLogging = "io.github.oshai:kotlin-logging-jvm:${Versions.kotlinLogging}"

    const val springBootDataJpaTestStarter = "org.springframework.boot:spring-boot-starter-data-jpa-test"
    const val kotlinTestJunit5 = "org.jetbrains.kotlin:kotlin-test-junit5"
    const val junitPlatformLauncher = "org.junit.platform:junit-platform-launcher"
}
