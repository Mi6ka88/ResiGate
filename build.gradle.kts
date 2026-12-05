plugins {
    kotlin(Plugins.kotlinJvm) version Versions.kotlin
    kotlin(Plugins.kotlinSpring) version Versions.kotlin
    id(Plugins.springBoot) version Versions.springBoot
    id(Plugins.springDependencyManagement) version Versions.springDependencyManagement
    kotlin(Plugins.kotlinJpa) version Versions.kotlin
}

group = "ResiGate"
version = "0.0.1-SNAPSHOT"
description = "ResiGate"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(Versions.java)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(Libs.springBootDataJpaStarter)
    implementation(Libs.arrowCore)
    implementation(Libs.kotlinReflect)
    implementation(Libs.jsoup)
    implementation(Libs.kotlinLogging)
    runtimeOnly(Libs.postgresqlDriver)
    testImplementation(Libs.springBootDataJpaTestStarter)
    testImplementation(Libs.kotlinTestJunit5)
    testRuntimeOnly(Libs.junitPlatformLauncher)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
