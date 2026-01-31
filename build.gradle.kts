plugins {
    kotlin("jvm") version "2.2.0"
    application
}

repositories {
    mavenLocal()
    mavenCentral()
    google()
}

dependencies {
    // wasi-emscripten-host for WASI runtime
    implementation("at.released.weh:bindings-chicory-wasip1-jvm:0.7.0-SNAPSHOT")
    implementation("com.dylibso.chicory:runtime:1.5.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

    // Arrow for Either types (used by wasi-emscripten-host)
    implementation("io.arrow-kt:arrow-core:2.1.2")

    // kotlinx-io for RawSource/RawSink
    implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.8.0")
}

application {
    mainClass.set("AlpineTerminalKt")
}

kotlin {
    jvmToolchain(22)
}

// Increase memory for the WASM runtime
tasks.withType<JavaExec> {
    jvmArgs = listOf("-Xmx4g", "-Xms1g")
}
