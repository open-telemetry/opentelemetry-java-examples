package io.opentelemetry.example.otlp.logthrottling;

import com.sun.net.httpserver.HttpServer;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.logging.Logger;

public final class ExporterLogThrottlingExample {

  public static void main(String[] args) throws IOException {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/v1/traces",
        exchange -> {
          try (exchange) {
            exchange.getRequestBody().readAllBytes();
            exchange.sendResponseHeaders(503, -1);
          }
        });
    server.start();

    try {
      OtlpHttpSpanExporter exporter =
          OtlpHttpSpanExporter.builder()
              .setEndpoint("http://127.0.0.1:" + server.getAddress().getPort() + "/v1/traces")
              .setRetryPolicy(null)
              .build();
      try (SdkTracerProvider tracerProvider =
          SdkTracerProvider.builder()
              .addSpanProcessor(SimpleSpanProcessor.create(exporter))
              .build()) {
        Tracer tracer = tracerProvider.get("otlp-log-throttling-example");
        for (int attempt = 0; attempt < 5; attempt++) {
          tracer.spanBuilder("example-export").startSpan().end();
        }
      }
      Logger.getLogger("io.opentelemetry.exporter.otlp.internal.HttpExporter")
          .severe("An exporter error still reaches the console");
      Logger applicationLogger = Logger.getLogger(ExporterLogThrottlingExample.class.getName());
      applicationLogger.warning("First application warning");
      applicationLogger.warning("Second application warning");
    } finally {
      server.stop(0);
    }
  }

  private ExporterLogThrottlingExample() {}
}
