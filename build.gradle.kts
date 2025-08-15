plugins {
    kotlin("jvm") version "2.2.0"
    java
    `java-gradle-plugin`
    `maven-publish`
}

group = "com.closedbrain"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.0.0")
    implementation(kotlin("gradle-plugin-api"))
    implementation(gradleApi())
    implementation(gradleKotlinDsl())
    implementation("com.google.auto.service:auto-service-annotations:1.1.1")
    implementation("net.bytebuddy:byte-buddy:1.17.6")
    implementation("net.bytebuddy:byte-buddy-agent:1.17.6")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    enabled = true
}

gradlePlugin {
    plugins {
        register("dynamic") {
            id = "com.closedbrain.dynamic"
            implementationClass = "com.closedbrain.dynamic.DynamicGradlePlugin"
        }
    }
}