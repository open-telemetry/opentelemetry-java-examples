# Rate-limiting OTLP/HTTP exporter warnings

Use Log4j 2's [BurstFilter](https://logging.apache.org/log4j/2.x/manual/filters.html#BurstFilter)
to reduce repeated warning messages when an OTLP/HTTP endpoint is unavailable.
The Java SDK uses `java.util.logging` (JUL) for its diagnostics. The example's
JVM arguments install the [JUL-to-Log4j bridge](https://logging.apache.org/log4j/2.x/log4j-jul.html#bridge-logmanager)
before JUL starts.

Run from the repository root with JDK 17:

```sh
./gradlew :opentelemetry-examples-otlp-log-throttling:run
```

The example sends five spans to a loopback HTTP endpoint that always returns
503. It disables OTLP retries so each span produces one request. The console
shows one exporter warning, a sample exporter error, and both application
warnings. Remove `BurstFilter` from `src/main/resources/log4j2.xml` and rerun
to see the additional exporter warnings permitted by the SDK's own throttling.

The filter applies to the HTTP exporter logger. With `maxBurst="1"` and
`rate="0.001"` it allows one warning within a 1,000-second window.
More severe events bypass the filter. For example, a connection failure can
be logged at `ERROR`, whereas an HTTP 503 is logged at `WARN`.
Adjust `rate` (events per second) and `maxBurst` to suit your application.
The filter affects log output only. It does not change retry behavior or the
SDK's own throttling, and it uses an internal logger name that can vary by SDK
version and transport.
