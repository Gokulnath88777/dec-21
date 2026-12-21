package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/** A small REST API using the JDK's built-in HTTP server. */
public class App {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = create(port, new TodoStore());
        server.start();
        System.out.println("Backend running on port " + server.getAddress().getPort());
    }

    public static HttpServer create(int port, TodoStore store) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", exchange -> handle(exchange, store));
        server.setExecutor(Executors.newFixedThreadPool(4));
        return server;
    }

    private static void handle(HttpExchange ex, TodoStore store) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();

            if (path.equals("/api/health") && method.equals("GET")) {
                send(ex, 200, "{\"status\":\"UP\"}");

            } else if (path.equals("/api/todos") && method.equals("GET")) {
                send(ex, 200, store.toJson());

            } else if (path.equals("/api/todos") && method.equals("POST")) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String text = Json.extractText(body);
                if (text == null || text.isBlank()) {
                    send(ex, 400, "{\"error\":\"text is required\"}");
                } else {
                    send(ex, 201, store.add(text.trim()).toJson());
                }

            } else if (path.startsWith("/api/todos/") && method.equals("DELETE")) {
                int id;
                try {
                    id = Integer.parseInt(path.substring("/api/todos/".length()));
                } catch (NumberFormatException e) {
                    send(ex, 400, "{\"error\":\"invalid id\"}");
                    return;
                }
                if (store.delete(id)) {
                    send(ex, 204, null);
                } else {
                    send(ex, 404, "{\"error\":\"not found\"}");
                }

            } else {
                send(ex, 404, "{\"error\":\"not found\"}");
            }
        } catch (Exception e) {
            send(ex, 500, "{\"error\":\"server error\"}");
        } finally {
            ex.close();
        }
    }

    private static void send(HttpExchange ex, int status, String body) throws IOException {
        if (body == null) {
            ex.sendResponseHeaders(status, -1);
            return;
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
