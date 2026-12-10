
package proxy;

import java.io.*;
import java.net.*;

public class BackendServer {

    private static final String LAST_MODIFIED =
            "Wed, 09 Dec 2026 00:00:00 GMT";

    public static void main(String[] args) {

        int port = Integer.parseInt(args[0]);
        String serverName = args[1];

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println(serverName + " started on port " + port);

            while (true) {

                Socket client = serverSocket.accept();

                new Thread(() -> handleClient(client, serverName, port)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(
            Socket client, String serverName, int port) {

        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));

            OutputStream out = client.getOutputStream()
        ) {

            String requestLine = in.readLine();
            String ifModifiedSince = null;

            String line;

            while ((line = in.readLine()) != null && !line.isEmpty()) {

                if (line.toLowerCase().startsWith("if-modified-since:")) {
                    ifModifiedSince = line.substring(
                            line.indexOf(":") + 1).trim();
                }
            }

            System.out.println(serverName + " received: " + requestLine);

            // Check whether the resource has changed
            if (LAST_MODIFIED.equals(ifModifiedSince)) {

                String response =
                        "HTTP/1.1 304 Not Modified\r\n"
                        + "Last-Modified: " + LAST_MODIFIED + "\r\n"
                        + "Connection: close\r\n"
                        + "\r\n";

                out.write(response.getBytes("UTF-8"));
                out.flush();

                System.out.println(serverName + " sent 304 Not Modified.");
                return;
            }

            String html = "<html><body>"
                    + "<h1>Welcome to " + serverName + "</h1>"
                    + "<p>Backend server is working!</p>"
                    + "<p>Port: " + port + "</p>"
                    + "</body></html>";

            byte[] body = html.getBytes("UTF-8");

            String headers =
                    "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: text/html; charset=UTF-8\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Last-Modified: " + LAST_MODIFIED + "\r\n"
                    + "Connection: close\r\n"
                    + "\r\n";

            out.write(headers.getBytes("UTF-8"));
            out.write(body);
            out.flush();

            System.out.println(serverName + " sent response successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
