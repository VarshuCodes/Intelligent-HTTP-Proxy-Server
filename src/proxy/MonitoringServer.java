
package proxy;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class MonitoringServer {

    public static void start() throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8090), 0);

        server.createContext("/api/stats", exchange -> {

            handleStatsRequest(exchange);

        });
        server.createContext("/api/logs", exchange -> {

            handleLogsRequest(exchange);

        });

        server.start();

        System.out.println(
                "Monitoring Server started on port 8090");

        System.out.println(
                "Statistics API: http://localhost:8090/api/stats");
    }

    private static void handleStatsRequest(HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*");

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String json = "{"
                + "\"totalRequests\":" + CacheManager.getTotalRequests() + ","
                + "\"cacheHits\":" + CacheManager.getCacheHits() + ","
                + "\"cacheMisses\":" + CacheManager.getCacheMisses() + ","
                + "\"hitRate\":" + CacheManager.getHitRate() + ","
                + "\"cachedResources\":" + CacheManager.getCacheSize() + ","
                + "\"backends\":{"
                + "\"backend1\":" + isBackendOnline(8081) + ","
                + "\"backend2\":" + isBackendOnline(8082) + ","
                + "\"backend3\":" + isBackendOnline(8083)
                + "},"
                + "\"backendRequests\":{"
                + "\"backend1\":" + LoadBalancer.getBackendRequestCount(0) + ","
                + "\"backend2\":" + LoadBalancer.getBackendRequestCount(1) + ","
                + "\"backend3\":" + LoadBalancer.getBackendRequestCount(2)
                + "}"
                + "}";
        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
    private static void handleLogsRequest(HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*");

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (String log : RequestLogger.getLogs()) {
            if (!first) {
                json.append(",");
            }

            json.append(log);
            first = false;
        }

        json.append("]");

        byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
    private static boolean isBackendOnline(int port) {

        try (Socket socket = new Socket()) {

            socket.connect(
                new InetSocketAddress("localhost", port), 1000);

            return true;

        } catch (IOException e) {

            return false;
        }
    }
}
