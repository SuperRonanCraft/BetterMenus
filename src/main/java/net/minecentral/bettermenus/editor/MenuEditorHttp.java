package net.minecentral.bettermenus.editor;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public final class MenuEditorHttp {
    private final URI endpoint;
    public MenuEditorHttp(URI website) { endpoint = website.resolve("/api/editor/bettermenus"); }
    public JsonObject request(JsonObject body, String token) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) endpoint.toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(10_000); connection.setReadTimeout(20_000);
        connection.setRequestMethod(body == null ? "GET" : "POST");
        connection.setRequestProperty("X-Editor-Plugin", "bettermenus");
        connection.setRequestProperty("X-Editor-Protocol", "5");
        connection.setRequestProperty("X-Editor-Schema-Version", MenuWorkspace.SCHEMA);
        connection.setRequestProperty("X-Editor-Actor", "plugin");
        if (token != null) connection.setRequestProperty("X-Editor-Sync-Token", token);
        try {
            if (body != null) {
                connection.setDoOutput(true); connection.setRequestProperty("Content-Type", "application/json");
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(bytes.length);
                try (var out = connection.getOutputStream()) { out.write(bytes); }
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new IOException("Website returned HTTP " + status + ". The code may be expired or used; generate a fresh command");
            try (var input = connection.getInputStream()) {
                byte[] bytes = input.readNBytes(6 * MenuWorkspace.TOTAL_BYTES + 1);
                if (bytes.length > 6 * MenuWorkspace.TOTAL_BYTES) throw new IOException("Editor response exceeds size limit");
                return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (JsonParseException | IllegalStateException e) { throw new IOException("Invalid editor response", e); }
        } finally { connection.disconnect(); }
    }
}
