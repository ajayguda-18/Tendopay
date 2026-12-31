import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.Executors;

/** Loopback-only API fixture server for parallel UI work. No bank or provider connection. */
public class Demo {
    static final Path FIXTURES = Path.of("api", "fixtures");
    record Case(String id, int score, String type, int limit) {}
    static final List<Case> cases = List.of(
        new Case("platinum", 500, "PLATINUM", 40000),
        new Case("gold", 300, "GOLD", 20000),
        new Case("visa-low", 150, "VISA", 10000),
        new Case("visa-high", 150, "VISA", 10000),
        new Case("documents", 50, "", 0),
        new Case("existing", 300, "GOLD", 20000)
    );
    static final Map<String,String> bodies = new HashMap<>();
    static final Map<String,Case> submitted = new HashMap<>();
    static boolean pinChanged = false;
    static final String NO_MATCH = "{\"code\":\"UNKNOWN_FIXTURE\",\"message\":\"Use a supplied demo request with the same field order.\"}";

    // Only matching known examples. Do not use this as a JSON parser in a service.
    static String compact(String body) {
        boolean quoted = false;
        StringBuilder result = new StringBuilder();
        for (char c : body.toCharArray()) {
            if (c == '"') quoted = !quoted;
            if (quoted || !Character.isWhitespace(c)) result.append(c);
        }
        return result.toString();
    }
    static void send(HttpExchange ex, int status, String json) throws IOException {
        var bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }
    static String status(Case c) {
        String state = c.limit() == 0 ? "DOCUMENTS_REQUIRED" : "APPROVED";
        String type = c.limit() == 0 ? "null" : "\"" + c.type() + "\"";
        String limit = c.limit() == 0 ? "null" : Integer.toString(c.limit());
        String card = c.limit() == 0 ? "null" : "\"card-" + c.id() + "\"";
        return """
            {"applicationId":"%s","status":"%s","score":%d,"cardType":%s,"limitUsd":%s,"cardId":%s}
            """.formatted(c.id(), state, c.score(), type, limit, card);
    }
    static void handle(HttpExchange ex) throws IOException {
        try (ex) {
            var path = ex.getRequestURI().getPath();
            var method = ex.getRequestMethod();
            String origin = ex.getRequestHeaders().getFirst("Origin");
            if (origin != null) {
                if (!Set.of("http://localhost:5173", "http://127.0.0.1:5173").contains(origin)) {
                    send(ex, 403, "{\"code\":\"ORIGIN_BLOCKED\",\"message\":\"Use the local demo origin.\"}");
                    return;
                }
                var h = ex.getResponseHeaders();
                h.set("Access-Control-Allow-Origin", origin);
                h.set("Access-Control-Allow-Headers", "Content-Type");
                h.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                h.set("Vary", "Origin");
            }
            if (method.equals("OPTIONS")) { ex.sendResponseHeaders(204, -1); return; }
            if (method.equals("GET") && path.equals("/health")) {
                send(ex, 200, "{\"mode\":\"LOCAL_FIXTURES\",\"status\":\"UP\"}"); return;
            }
            if (method.equals("POST")) {
                var raw = ex.getRequestBody().readNBytes(8193);
                if (raw.length > 8192) { send(ex, 413, NO_MATCH); return; }
                String body = compact(new String(raw, StandardCharsets.UTF_8));
                if (path.equals("/api/applications")) {
                    for (Case c : cases) {
                        if (body.equals(bodies.get(c.id()))) {
                            submitted.put(c.id(), c);
                            if (c.id().equals("platinum")) pinChanged = false; // reset this demo only
                            send(ex, 202, "{\"applicationId\":\"" + c.id() + "\",\"status\":\"SUBMITTED\"}");
                            return;
                        }
                    }
                    if (body.equals(bodies.get("invalid"))) {
                        send(ex, 400, "{\"code\":\"INVALID_SALARY\",\"message\":\"Annual salary must be nonnegative.\"}");
                    } else send(ex, 400, NO_MATCH);
                    return;
                }
                if (path.equals("/api/pin/setup")) {
                    if (!submitted.containsKey("platinum") || !body.equals(bodies.get("pin"))) {
                        send(ex, 400, "{\"code\":\"INVALID_PIN_SETUP\",\"message\":\"Check the demo details and try again.\"}");
                    } else if (pinChanged) {
                        send(ex, 409, "{\"code\":\"PIN_ALREADY_SET\",\"message\":\"First-time setup is complete.\"}");
                    } else {
                        pinChanged = true;
                        send(ex, 200, "{\"status\":\"PIN_SET\"}");
                    }
                    return;
                }
            }
            if (method.equals("GET") && path.startsWith("/api/applications/")) {
                Case c = submitted.get(path.substring("/api/applications/".length()));
                if (c != null) { send(ex, 200, status(c)); return; }
            }
            if (method.equals("GET") && path.startsWith("/api/cards/card-")) {
                Case c = submitted.get(path.substring("/api/cards/card-".length()));
                if (c != null && c.limit() > 0) {
                    boolean done = c.id().equals("platinum") && pinChanged;
                    send(ex, 200, """
                        {"cardId":"card-%s","maskedNumber":"**** 0000","pinSetupComplete":%b}
                        """.formatted(c.id(), done));
                    return;
                }
            }
            send(ex, 404, "{\"code\":\"NOT_FOUND\",\"message\":\"No matching demo record.\"}");
        }
    }
    public static void main(String[] args) throws IOException {
        if (!Files.isDirectory(FIXTURES)) throw new IOException("Run java tools/Demo.java from the extracted project root.");
        try (var files = Files.list(FIXTURES)) {
            for (Path p : files.filter(f -> f.toString().endsWith(".json")).toList()) {
                bodies.put(p.getFileName().toString().replace(".json",""), compact(Files.readString(p)));
            }
        }
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8088), 0);
        server.createContext("/", Demo::handle);
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.start();
        System.out.println("Demo ready at http://127.0.0.1:8088/health  |  Ctrl+C to stop");
    }
}
