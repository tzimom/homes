group = "net.tzimom"
version = "0.1.0"

plugins {
    id("java-library")
    id("com.gradleup.shadow") version "9.3.1"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

repositories {
    mavenCentral()

    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")

    implementation("com.zaxxer:HikariCP:7.0.2")
    implementation("org.xerial:sqlite-jdbc:3.51.1.0")
}

tasks.shadowJar {
    relocate("com.zaxxer", "net.tzimom.homes.shadow.zaxxer")
    relocate("org.xerial", "net.tzimom.homes.shadow.xerial")
}
