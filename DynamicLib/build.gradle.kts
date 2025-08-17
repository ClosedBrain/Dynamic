plugins {
    kotlin("jvm") version "2.2.0"
    `maven-publish`
}

group = "com.closedbrain"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = project.group.toString()
            artifactId = "dynamic"
            version = project.version.toString()
        }
    }
}