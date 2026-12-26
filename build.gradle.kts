plugins {
    java
}

group = "dev.openai.farmersdelight"
version = "0.4.0-alpha"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Paper 26.4.1 API. This is a beta-era API line; pin a stable build when available.
    compileOnly("io.papermc.paper:paper-api:26.4.1.build.+")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}
