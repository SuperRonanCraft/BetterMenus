package net.minecentral.bettermenus;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecentral.bettermenus.editor.MenuEditorHttp;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuEditorHttpTest {
    @Test void sendsMenuProtocolAndNeverFollowsRedirects() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var calls = new AtomicInteger();
        server.createContext("/api/editor/bettermenus", exchange -> {
            assertEquals("5", exchange.getRequestHeaders().getFirst("X-Editor-Protocol"));
            assertEquals("bettermenus", exchange.getRequestHeaders().getFirst("X-Editor-Plugin"));
            assertEquals("menus-v1", exchange.getRequestHeaders().getFirst("X-Editor-Schema-Version"));
            if (calls.getAndIncrement() == 0) {
                assertEquals("POST", exchange.getRequestMethod());
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                assertTrue(body.contains("menus/"));
                byte[] response = "{\"token\":\"abcdefgh\"}".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(201, response.length); exchange.getResponseBody().write(response);
            } else {
                assertEquals("abcdefgh", exchange.getRequestHeaders().getFirst("X-Editor-Sync-Token"));
                exchange.getResponseHeaders().set("Location", "/redirected"); exchange.sendResponseHeaders(302, -1);
            }
            exchange.close();
        });
        server.createContext("/redirected", exchange -> { calls.incrementAndGet(); exchange.sendResponseHeaders(200, -1); exchange.close(); });
        server.start();
        try {
            var http = new MenuEditorHttp(URI.create("http://127.0.0.1:" + server.getAddress().getPort()));
            var body = new JsonObject(); body.addProperty("configFile", "menus/");
            assertEquals("abcdefgh", http.request(body, null).get("token").getAsString());
            assertThrows(java.io.IOException.class, () -> http.request(null, "abcdefgh"));
            assertEquals(2, calls.get());
        } finally { server.stop(0); }
    }
}
