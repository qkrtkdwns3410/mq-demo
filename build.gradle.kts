plugins {
    kotlin("jvm") version "1.9.25" apply false
    kotlin("plugin.spring") version "1.9.25" apply false
    id("org.springframework.boot") version "3.3.2" apply false
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "io.spring.dependency-management")

    group = rootProject.group
    version = rootProject.version

    repositories { mavenCentral() }

    // Kotlin Toolchain 설정 (확장 명시적 지정)
    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
        jvmToolchain(17)
    }

    tasks.withType<Test> { useJUnitPlatform() }
}

val springBootVersion = "3.3.2"

project(":common") {
    // 공통 DTO/유틸 모듈 (Spring Boot 플러그인 미사용)
    dependencies {
        add("implementation", "org.springframework.boot:spring-boot-starter-validation:${springBootVersion}")
        add("implementation", "com.fasterxml.jackson.core:jackson-databind:2.17.2")
    }
}

configure(listOf(project(":main-api"), project(":chat-api"))) {
    apply(plugin = "org.springframework.boot")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")

    dependencies {
        add("implementation", project(":common"))
        add("implementation", "org.jetbrains.kotlin:kotlin-reflect")
        add("implementation", "com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
        add("implementation", "org.springframework.boot:spring-boot-starter-web:${springBootVersion}")
        add("implementation", "org.springframework.boot:spring-boot-starter-actuator:${springBootVersion}")
        add("implementation", "org.springframework.boot:spring-boot-starter-amqp:${springBootVersion}")
        add("implementation", "org.springframework.boot:spring-boot-starter-validation:${springBootVersion}")
        add("testImplementation", "org.springframework.boot:spring-boot-starter-test:${springBootVersion}")
        add("testImplementation", "org.springframework.boot:spring-boot-testcontainers:${springBootVersion}")
        add("testImplementation", "org.testcontainers:junit-jupiter:1.20.1")
        add("testImplementation", "org.testcontainers:rabbitmq:1.20.1")
    }
}

project(":infra") {
    // 선택: 테스트에서만 사용 (Testcontainers)
    dependencies {
        add("testImplementation", "org.testcontainers:junit-jupiter:1.20.1")
        add("testImplementation", "org.testcontainers:rabbitmq:1.20.1")
    }
}
