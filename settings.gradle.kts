pluginManagement {
    repositories {
        maven("https://artifactory.tcsbank.ru/artifactory/maven-all")
        maven("https://registry.tcsbank.ru/repository/java-commons-group")
    }
    plugins {
        val kotlinVersion: String by settings
        val springBootVersion: String by settings
        val springDependencyManagementVersion: String by settings

        kotlin("jvm") version kotlinVersion
        kotlin("plugin.spring") version kotlinVersion
        id("org.springframework.boot") version springBootVersion
        id("io.spring.dependency-management") version springDependencyManagementVersion
    }
}

rootProject.name = "infsys"
