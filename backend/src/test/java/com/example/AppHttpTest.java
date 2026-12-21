package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Starts the real server on a random free port and calls it over HTTP. */
class AppHttpTest {

    private HttpServer server;
    private String base;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void start() throws Exception {
        server = App.create(0, new TodoStore()); // port 0 = pick any free port
        server.start();
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private HttpResponse<String> call(String method, String path, String body) throws Exception {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .method(method, publisher)
                .header("Content-Type", "application/json")
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthReturnsUp() throws Exception {
        HttpResponse<String> res = call("GET", "/api/health", null);
        assertEquals(200, res.statusCode());
        assertEquals("{\"status\":\"UP\"}", res.body());
    }

    @Test
    void createListAndDeleteTodo() throws Exception {
        HttpResponse<String> created = call("POST", "/api/todos", "{\"text\":\"Learn Docker\"}");
        assertEquals(201, created.statusCode());
        assertEquals("{\"id\":1,\"text\":\"Learn Docker\"}", created.body());

        HttpResponse<String> list = call("GET", "/api/todos", null);
        assertTrue(list.body().contains("Learn Docker"));

        assertEquals(204, call("DELETE", "/api/todos/1", null).statusCode());
        assertEquals("[]", call("GET", "/api/todos", null).body());
    }

    @Test
    void emptyTextIsRejected() throws Exception {
        assertEquals(400, call("POST", "/api/todos", "{\"text\":\"   \"}").statusCode());
    }

    @Test
    void deletingMissingTodoReturns404() throws Exception {
        assertEquals(404, call("DELETE", "/api/todos/99", null).statusCode());
    }
}
