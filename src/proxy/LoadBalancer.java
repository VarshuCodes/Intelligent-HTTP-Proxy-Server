
package proxy;

import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class LoadBalancer {

    // Backend server ports
    private static final int[] BACKEND_PORTS = {
        8081, 8082, 8083
    };

    // Keeps track of the next backend
    private static final AtomicInteger counter = new AtomicInteger(0);

    // Tracks requests handled by each backend
    private static final AtomicIntegerArray backendRequestCounts =
            new AtomicIntegerArray(BACKEND_PORTS.length);

    // Checks whether a backend server is online
    public static boolean isBackendOnline(int port) {

        try (Socket socket = new Socket()) {

            socket.connect(
                new InetSocketAddress("localhost", port), 500
            );

            return true;

        } catch (IOException e) {
            return false;
        }
    }

    // Selects an available backend using Round Robin
    public static int getNextBackendPort() {

        int startIndex = Math.floorMod(
            counter.getAndIncrement(),
            BACKEND_PORTS.length
        );

        for (int i = 0; i < BACKEND_PORTS.length; i++) {

            int index = (startIndex + i) % BACKEND_PORTS.length;

            int port = BACKEND_PORTS[index];

            if (isBackendOnline(port)) {
                return port;
            }
        }

        // All backend servers are offline
        return -1;
    }

    // Records a request handled by a backend
    public static void recordBackendRequest(int port) {

        for (int i = 0; i < BACKEND_PORTS.length; i++) {

            if (BACKEND_PORTS[i] == port) {
                backendRequestCounts.incrementAndGet(i);
                break;
            }
        }
    }

    // Returns the request count for a backend
    public static int getBackendRequestCount(int index) {
        return backendRequestCounts.get(index);
    }
}
