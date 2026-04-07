import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class SortingServer {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws IOException {
        Path projectRoot = Path.of("").toAbsolutePath().normalize();
        Path frontendDir = projectRoot.resolve("frontend");
        int port = resolvePort();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/sort", new SortHandler());
        server.createContext("/", new StaticFileHandler(frontendDir));
        server.setExecutor(null);
        server.start();

        System.out.println("Sorting web app running at http://localhost:" + port);
    }

    private static int resolvePort() {
        String portValue = System.getenv("PORT");
        if (portValue == null || portValue.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(portValue.trim());
        } catch (NumberFormatException ex) {
            return DEFAULT_PORT;
        }
    }

    private static class SortHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            SortResult result;
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                String algorithm = query.getOrDefault("algorithm", "bubble");
                int size = parseInt(query.get("size"), 40, 10, 150);
                result = SortingService.runSort(algorithm, size);
            } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                SortRequest request = SortRequest.fromJson(body);
                result = request.hasCustomArray()
                        ? SortingService.runSort(request.algorithm(), request.array())
                        : SortingService.runSort(request.algorithm(), request.size());
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            sendJson(exchange, 200, result.toJson());
        }

        private int parseInt(String value, int fallback, int min, int max) {
            if (value == null) {
                return fallback;
            }
            try {
                int parsed = Integer.parseInt(value);
                return Math.max(min, Math.min(max, parsed));
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }
    }

    private record SortRequest(String algorithm, int size, int[] array) {
        private static SortRequest fromJson(String json) {
            String algorithm = extractString(json, "algorithm", "bubble");
            int size = extractInt(json, "size", 40);
            int[] array = extractIntArray(json, "array");
            return new SortRequest(algorithm, size, array);
        }

        private boolean hasCustomArray() {
            return array != null && array.length > 0;
        }

        private static String extractString(String json, String field, String fallback) {
            String marker = "\"" + field + "\"";
            int start = json.indexOf(marker);
            if (start < 0) {
                return fallback;
            }
            int colon = json.indexOf(':', start);
            int quoteStart = json.indexOf('"', colon + 1);
            int quoteEnd = json.indexOf('"', quoteStart + 1);
            if (quoteStart < 0 || quoteEnd < 0) {
                return fallback;
            }
            return json.substring(quoteStart + 1, quoteEnd);
        }

        private static int extractInt(String json, String field, int fallback) {
            String marker = "\"" + field + "\"";
            int start = json.indexOf(marker);
            if (start < 0) {
                return fallback;
            }
            int colon = json.indexOf(':', start);
            int begin = colon + 1;
            while (begin < json.length() && Character.isWhitespace(json.charAt(begin))) {
                begin++;
            }
            int end = begin;
            while (end < json.length() && "-0123456789".indexOf(json.charAt(end)) >= 0) {
                end++;
            }
            try {
                return Integer.parseInt(json.substring(begin, end).trim());
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }

        private static int[] extractIntArray(String json, String field) {
            String marker = "\"" + field + "\"";
            int start = json.indexOf(marker);
            if (start < 0) {
                return null;
            }
            int open = json.indexOf('[', start);
            int close = json.indexOf(']', open);
            if (open < 0 || close < 0) {
                return null;
            }
            String content = json.substring(open + 1, close).trim();
            if (content.isEmpty()) {
                return new int[0];
            }
            String[] parts = content.split(",");
            int[] values = new int[Math.min(parts.length, 150)];
            int count = 0;
            for (String part : parts) {
                try {
                    values[count++] = Math.max(1, Math.min(320, Integer.parseInt(part.trim())));
                } catch (NumberFormatException ignored) {
                }
            }
            int[] trimmed = new int[count];
            System.arraycopy(values, 0, trimmed, 0, count);
            return trimmed;
        }
    }

    private static class StaticFileHandler implements HttpHandler {
        private final Path frontendDir;

        private StaticFileHandler(Path frontendDir) {
            this.frontendDir = frontendDir;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            String normalized = "/".equals(requestPath) ? "/index.html" : requestPath;
            Path file = frontendDir.resolve("." + normalized).normalize();

            if (!file.startsWith(frontendDir) || Files.notExists(file) || Files.isDirectory(file)) {
                sendText(exchange, 404, "Not found", "text/plain; charset=utf-8");
                return;
            }

            String contentType = contentType(file);
            byte[] bytes = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(bytes);
            }
        }

        private String contentType(Path file) {
            String name = file.getFileName().toString().toLowerCase();
            if (name.endsWith(".html")) {
                return "text/html; charset=utf-8";
            }
            if (name.endsWith(".css")) {
                return "text/css; charset=utf-8";
            }
            if (name.endsWith(".js")) {
                return "application/javascript; charset=utf-8";
            }
            return "application/octet-stream";
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> values = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return values;
        }

        String[] parts = rawQuery.split("&");
        for (String part : parts) {
            String[] pair = part.split("=", 2);
            String key = decode(pair[0]);
            String value = pair.length > 1 ? decode(pair[1]) : "";
            values.put(key, value);
        }
        return values;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, json, "application/json; charset=utf-8");
    }

    private static void sendText(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        headers.set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
