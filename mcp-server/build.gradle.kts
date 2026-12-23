plugins {
    kotlin("jvm") version "2.4.10"
    kotlin("plugin.spring")
    id("org.springframework.boot")
}

tasks.bootJar {
    archiveClassifier.set("")
}

tasks.jar {
    enabled = false
}

group = "com.weaponofchoice"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(platform("org.springframework.ai:spring-ai-bom:2.1.0"))
    implementation("org.springframework.ai:spring-ai-starter-mcp-server-webmvc")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
}

springBoot {
    mainClass.set("com.weaponofchoice.mcp.MainKt")
}
