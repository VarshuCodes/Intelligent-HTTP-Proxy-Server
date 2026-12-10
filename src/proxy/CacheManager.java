
package proxy;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class CacheManager {

    private static final ConcurrentHashMap<String, CachedResponse> cache =
            new ConcurrentHashMap<>();

    // Cache statistics
    private static final AtomicInteger totalRequests = new AtomicInteger(0);
    private static final AtomicInteger cacheHits = new AtomicInteger(0);
    private static final AtomicInteger cacheMisses = new AtomicInteger(0);

    // Record incoming request
    public static void recordRequest() {
        totalRequests.incrementAndGet();
    }

    // Record cache hit
    public static void recordHit() {
        cacheHits.incrementAndGet();
    }

    // Record cache miss
    public static void recordMiss() {
        cacheMisses.incrementAndGet();
    }

    // Store response
    public static void put(String key, byte[] response,
                           String lastModified) {

        cache.put(key, new CachedResponse(response, lastModified));

        System.out.println("CACHE: Stored resource - " + key);
    }

    // Retrieve cached response
    public static CachedResponse get(String key) {
        return cache.get(key);
    }

    // Check cache
    public static boolean contains(String key) {
        return cache.containsKey(key);
    }

    // Cache size
    public static int getCacheSize() {
        return cache.size();
    }

    // Statistics getters
    public static int getTotalRequests() {
        return totalRequests.get();
    }

    public static int getCacheHits() {
        return cacheHits.get();
    }

    public static int getCacheMisses() {
        return cacheMisses.get();
    }

    // Calculate hit rate
    public static double getHitRate() {

        int total = cacheHits.get() + cacheMisses.get();

        if (total == 0) {
            return 0.0;
        }

        return (cacheHits.get() * 100.0) / total;
    }

    // Display statistics
    public static void displayStatistics() {

        System.out.println("\n===== CACHE STATISTICS =====");
        System.out.println("Total Requests: " + getTotalRequests());
        System.out.println("Cache Hits: " + getCacheHits());
        System.out.println("Cache Misses: " + getCacheMisses());
        System.out.printf("Cache Hit Rate: %.2f%%%n", getHitRate());
        System.out.println("Cached Resources: " + getCacheSize());
        System.out.println("============================\n");
    }

    // Cached response data
    public static class CachedResponse {

        private final byte[] response;
        private final String lastModified;

        public CachedResponse(byte[] response, String lastModified) {
            this.response = response;
            this.lastModified = lastModified;
        }

        public byte[] getResponse() {
            return response;
        }

        public String getLastModified() {
            return lastModified;
        }
    }
}
