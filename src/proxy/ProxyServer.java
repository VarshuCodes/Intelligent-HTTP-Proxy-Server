
package proxy;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ProxyServer {

    public static void main(String[] args) {

        int proxyPort = 8080;

        try (ServerSocket proxySocket = new ServerSocket(proxyPort)) {
        	MonitoringServer.start();

            System.out.println("Proxy Server started on port " + proxyPort);

            while (true) {
                Socket clientSocket = proxySocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket clientSocket) {

        try (
            BufferedReader clientIn = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));

            OutputStream clientOut = clientSocket.getOutputStream()
        ) {

            String requestLine = clientIn.readLine();

            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }

            Map<String, String> headers = new HashMap<>();
            String line;

            while ((line = clientIn.readLine()) != null && !line.isEmpty()) {
                int colon = line.indexOf(':');

                if (colon > 0) {
                    headers.put(
                        line.substring(0, colon).trim().toLowerCase(),
                        line.substring(colon + 1).trim()
                    );
                }
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2 || !parts[0].equals("GET")) {
                sendError(clientOut, 405, "Method Not Allowed");
                return;
            }

            CacheManager.recordRequest();
            String cacheKey = parts[1];
            CacheManager.CachedResponse cached =
                    CacheManager.get(cacheKey);
            if (cached == null) {
                CacheManager.recordMiss();
            }

            int backendPort = LoadBalancer.getNextBackendPort();

            if (backendPort == -1) {
                sendError(clientOut, 503, "Service Unavailable");
                System.out.println("ERROR: All backend servers are offline.");
                return;
            }

            LoadBalancer.recordBackendRequest(backendPort);
            System.out.println("Request: " + requestLine);
            System.out.println("Cache key: " + cacheKey);
            System.out.println("Forwarding to backend port: " + backendPort);

            try (
                Socket backendSocket = new Socket("localhost", backendPort);

                OutputStream backendOut = backendSocket.getOutputStream();

                InputStream backendIn = backendSocket.getInputStream()
            ) {

                StringBuilder backendRequest = new StringBuilder();

                backendRequest.append(requestLine).append("\r\n");
                backendRequest.append("Host: localhost:")
                        .append(backendPort).append("\r\n");

                if (cached != null
                        && cached.getLastModified() != null) {

                    backendRequest.append("If-Modified-Since: ")
                            .append(cached.getLastModified())
                            .append("\r\n");

                    System.out.println("CACHE: Validating cached resource");
                } else {
                    System.out.println("CACHE: Cache MISS");
                }

                backendRequest.append("Connection: close\r\n\r\n");

                backendOut.write(
                    backendRequest.toString().getBytes(StandardCharsets.UTF_8)
                );
                backendOut.flush();

                ByteArrayOutputStream responseBuffer =
                        new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = backendIn.read(buffer)) != -1) {
                    responseBuffer.write(buffer, 0, bytesRead);
                }

                byte[] backendResponse = responseBuffer.toByteArray();

                String responseText =
                        new String(backendResponse, StandardCharsets.ISO_8859_1);

                if (responseText.startsWith("HTTP/1.1 304")) {
                	CacheManager.recordHit();

                    System.out.println("CACHE: 304 Not Modified - Cache HIT");

                    clientOut.write(cached.getResponse());

                } else if (responseText.startsWith("HTTP/1.1 200")) {
                	if (cached != null) {
                	    CacheManager.recordMiss();
                	}

                    String lastModified =
                            extractHeader(responseText, "Last-Modified");

                    CacheManager.put(
                        cacheKey,
                        backendResponse,
                        lastModified
                    );

                    clientOut.write(backendResponse);

                } else {
                    clientOut.write(backendResponse);
                }

                int responseStatus = extractStatusCode(responseText);

                RequestLogger.addLog(
                    parts[0],
                    cacheKey,
                    backendPort,
                    responseStatus
                );

                clientOut.flush();
            }

            System.out.println("Response sent to client successfully.");
            CacheManager.displayStatistics();

        } catch (IOException e) {
            System.out.println("Proxy error: " + e.getMessage());
        }
    }
    private static int extractStatusCode(String response) {

        try {
            String statusLine = response.split("\r\n")[0];
            return Integer.parseInt(statusLine.split(" ")[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    private static String extractHeader(String response, String name) {

        String[] lines = response.split("\r\n");

        for (String line : lines) {
            if (line.toLowerCase().startsWith(name.toLowerCase() + ":")) {
                return line.substring(line.indexOf(':') + 1).trim();
            }
        }

        return null;
    }

    private static void sendError(
            OutputStream out, int status, String message) throws IOException {

        byte[] body = message.getBytes(StandardCharsets.UTF_8);

        String response = "HTTP/1.1 " + status + " " + message + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n\r\n";

        out.write(response.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }
}
