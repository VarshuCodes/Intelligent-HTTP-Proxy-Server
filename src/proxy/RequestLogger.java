package proxy;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RequestLogger {

    private static final List<String> logs =
            new CopyOnWriteArrayList<>();

    public static void addLog(
            String method,
            String url,
            int backendPort,
            int status) {

        String time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss"));

        String backend = "Backend-" + (backendPort - 8080);

        String log = "{"
                + "\"time\":\"" + time + "\","
                + "\"method\":\"" + method + "\","
                + "\"url\":\"" + url + "\","
                + "\"backend\":\"" + backend + "\","
                + "\"status\":" + status
                + "}";

        logs.add(0, log);

        if (logs.size() > 100) {
            logs.remove(logs.size() - 1);
        }
    }

    public static List<String> getLogs() {
        return logs;
    }
}