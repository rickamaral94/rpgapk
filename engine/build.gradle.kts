plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    // Teste com o modelo real (llama.cpp no host): só roda se RPG_LLAMA_LIB e RPG_MODEL forem definidos.
    environment("RPG_LLAMA_LIB", System.getenv("RPG_LLAMA_LIB") ?: "")
    environment("RPG_MODEL", System.getenv("RPG_MODEL") ?: "")
    // ferramentas da voz neural (tools/voice): só rodam com estas variáveis
    for (v in listOf("RPG_VOICE_CORPUS", "RPG_VOICE_EXTRA", "RPG_VOICE_REF", "RPG_VOICE_LEX", "RPG_VOICE_IDS", "RPG_TRANSCRIPT")) environment(v, System.getenv(v) ?: "")
    testLogging { events("passed", "failed", "skipped"); showStandardStreams = true; exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    maxHeapSize = "2g"
}
