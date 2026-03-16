plugins {
    kotlin("jvm") version "2.0.21"
    application
}

application {
    mainClass.set("terminalbuffer.MainKt")
}

group = "terminalbuffer"
version = "1.0.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
