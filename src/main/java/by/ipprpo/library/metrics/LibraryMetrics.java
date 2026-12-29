package by.ipprpo.library.metrics;

import com.sun.net.httpserver.HttpServer;
import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class LibraryMetrics {
    private static final PrometheusMeterRegistry REGISTRY =
            new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    public static final Counter OPERATIONS_TOTAL = Counter.builder("library_operations_total")
            .description("Total number of library operations")
            .register(REGISTRY);

    public static final Counter OPERATIONS_SUCCESS_TOTAL = Counter.builder("library_operations_success_total")
            .description("Total number of successful library operations")
            .register(REGISTRY);

    public static final Counter OPERATIONS_ERROR_TOTAL = Counter.builder("library_operations_error_total")
            .description("Total number of failed library operations")
            .register(REGISTRY);

    // Индивидуальные метрики для варианта 1 (Библиотека)
    public static final Counter BOOKS_ISSUED_TOTAL = Counter.builder("library_books_issued_total")
            .description("Total number of successfully issued books")
            .register(REGISTRY);

    public static final Counter BOOKS_RETURNED_TOTAL = Counter.builder("library_books_returned_total")
            .description("Total number of successfully returned books")
            .register(REGISTRY);

    public static final Counter BOOKS_UNAVAILABLE_TOTAL = Counter.builder("library_books_unavailable_total")
            .description("Attempts to work with an unavailable or non-existent book")
            .register(REGISTRY);

    private LibraryMetrics() {
    }

    public static PrometheusMeterRegistry getRegistry() {
        return REGISTRY;
    }

    public static HttpServer startMetricsServer(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/metrics", exchange -> {
            String response = REGISTRY.scrape();
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; version=0.0.4; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        return server;
    }
}