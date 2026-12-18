plugins {
    id("java")
    id("application")
}

description = "OpenTelemetry Example for rate-limiting OTLP/HTTP exporter warnings"
extra.set("moduleName", "io.opentelemetry.examples.otlp.logthrottling")

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

application {
    mainClass = "io.opentelemetry.example.otlp.logthrottling.ExporterLogThrottlingExample"
    applicationDefaultJvmArgs = listOf("-Djava.util.logging.manager=org.apache.logging.log4j.jul.LogManager")
}

dependencies {
    implementation("io.opentelemetry:opentelemetry-sdk")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp")

    runtimeOnly(platform("org.apache.logging.log4j:log4j-bom:2.26.1"))
    runtimeOnly("org.apache.logging.log4j:log4j-core")
    runtimeOnly("org.apache.logging.log4j:log4j-jul")
}
