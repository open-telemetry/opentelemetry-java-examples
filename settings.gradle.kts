pluginManagement {
    plugins {
        id("com.diffplug.spotless") version "8.12.0"
        id("com.gradleup.shadow") version "9.6.1"
        id("com.google.protobuf") version "0.10.1"
        id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
        id("com.google.cloud.tools.jib") version "3.5.4"
        id("com.gradle.develocity") version "4.6.1"
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention")
    id("com.gradle.develocity")
}

val develocityServer = "https://community.develocity.cloud"
val isCI = System.getenv("CI") != null
val develocityAccessKey = System.getenv("DEVELOCITY_ACCESS_KEY") ?: ""
val isRemoteBuildCachePushEnabled = isCI && develocityAccessKey.isNotEmpty()
val shouldDisableLocalBuildCache =
    isRemoteBuildCachePushEnabled && System.getenv("GITHUB_REF_NAME") == "main"

develocity {
    if (develocityAccessKey.isNotEmpty()) {
        server = develocityServer
        projectId = "OpenTelemetry"
    }

    buildScan {
        if (develocityAccessKey.isNotEmpty()) {
        } else if (isCI) {
            termsOfUseUrl = "https://gradle.com/help/legal-terms-of-use"
            termsOfUseAgree = "yes"
        } else {
            publishing.onlyIf { false }
        }

        capture {
            fileFingerprints = true
        }

        buildScanPublished {
            File("build-scan.txt").printWriter().use { writer ->
                writer.println(buildScanUri)
            }
        }
    }
}

buildCache {
    // Tasks restored from the local cache are never pushed to the remote cache. Disable the local
    // cache on the authenticated main build so the remote cache converges on complete.
    local {
        isEnabled = !shouldDisableLocalBuildCache
    }

    remote(develocity.buildCache) {
        server = develocityServer
        isPush = isRemoteBuildCachePushEnabled
    }
}

rootProject.name = "opentelemetry-java-examples"
include(
    ":opentelemetry-examples-autoconfigure",
    ":opentelemetry-examples-declarative-configuration",
    ":opentelemetry-examples-javaagent-declarative-configuration",
    ":opentelemetry-examples-http",
    ":opentelemetry-examples-jaeger",
    ":opentelemetry-examples-javaagent",
    ":opentelemetry-examples-log-appender",
    ":opentelemetry-examples-logging",
    ":opentelemetry-examples-logging-k8s-stdout-otlp-json",
    ":opentelemetry-examples-manual-tracing",
    ":opentelemetry-examples-metrics",
    ":opentelemetry-examples-micrometer-shim",
    ":opentelemetry-examples-otlp",
    ":opentelemetry-examples-otlp-log-throttling",
    ":opentelemetry-examples-prometheus",
    ":opentelemetry-examples-sdk-usage",
    ":opentelemetry-examples-telemetry-testing",
    ":opentelemetry-examples-zipkin",
    ":opentelemetry-examples-spring-native",
    ":opentelemetry-examples-spring-declarative-configuration",
    ":opentelemetry-examples-kotlin-extension",
    ":opentelemetry-examples-grpc",
    ":opentelemetry-examples-resource-detection-gcp",
    ":doc-snippets:api",
    ":doc-snippets:configuration",
    ":doc-snippets:getting-started",
    ":doc-snippets:exporters",
    ":doc-snippets:spring-starter",
    ":doc-snippets:extensions-minimal",
    ":doc-snippets:extensions-testapp",
    ":doc-snippets:prometheus-compatibility",
)

rootProject.children.forEach {
    if (it.name != "doc-snippets") {
        it.projectDir = file(
          "$rootDir/${it.name}".replace("opentelemetry-examples-", "")
        )
    }
}
