import org.gradle.api.tasks.bundling.Zip

plugins {
    java
}

group = "xyz.duckycash"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven(url = "https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.4.build.+")
    testCompileOnly("io.papermc.paper:paper-api:26.4.build.+")
    testRuntimeOnly("io.papermc.paper:paper-api:26.4.build.+")
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.2")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

val resourcePackZip = tasks.register<Zip>("resourcePack") {
    from("src/main/resourcepack")
    archiveFileName.set("RedStoneAnywhere-Resource-Pack.zip")
    destinationDirectory.set(layout.buildDirectory.dir("generated/resourcepack"))
}

tasks.processResources {
    dependsOn(resourcePackZip)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(mapOf("version" to project.version))
    }
    from(resourcePackZip.flatMap { it.archiveFile }) {
        into("")
    }
}

tasks.test {
    useJUnitPlatform()
}
