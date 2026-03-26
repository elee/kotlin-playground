val ktor_version: String by project
val kotlin_version: String by project

plugins {
    kotlin("jvm") version "2.3.10"
    id("io.ktor.plugin") version "3.4.1"
}

group = "repro"
version = "0.0.1"

ktor {
    openApi {
        enabled = true
    }
}

application {
    mainClass.set("repro.ApplicationKt")
}

repositories {
    mavenCentral()
}

dependencies {
    kotlinCompilerPluginClasspath("io.ktor:ktor-compiler-plugin:$ktor_version")
    implementation("io.ktor:ktor-server-core-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-netty-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-openapi:$ktor_version")
    implementation("io.ktor:ktor-server-resources:$ktor_version")
}
