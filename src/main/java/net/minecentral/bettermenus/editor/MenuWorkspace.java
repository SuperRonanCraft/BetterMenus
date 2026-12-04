package net.minecentral.bettermenus.editor;

import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;

/** Wire format: a bounded list of filename/source pairs, never arbitrary paths. */
public final class MenuWorkspace {
    public static final String SCHEMA = "menus-v1";
    public static final int FILE_BYTES = 128 * 1024, TOTAL_BYTES = 1024 * 1024;
    private MenuWorkspace() {}
    public static Map<String, String> parse(String json) {
        if (json.getBytes(StandardCharsets.UTF_8).length > TOTAL_BYTES) throw new IllegalArgumentException("Menu workspace exceeds 1 MiB");
        var result = new TreeMap<String, String>();
        var names = new HashSet<String>();
        var array = JsonParser.parseString(json).getAsJsonArray();
        if (array.size() > 32) throw new IllegalArgumentException("At most 32 menu files are supported");
        for (var entry : array) {
            var object = entry.getAsJsonObject();
            if (!object.keySet().equals(Set.of("key", "source"))) throw new IllegalArgumentException("Invalid menu file entry");
            String key = string(object.get("key")), source = string(object.get("source"));
            if (!key.matches("[a-zA-Z0-9_-]{1,100}\\.ya?ml") || !names.add(key.toLowerCase(Locale.ROOT))) throw new IllegalArgumentException("Invalid or duplicate menu filename");
            if (source.getBytes(StandardCharsets.UTF_8).length > FILE_BYTES) throw new IllegalArgumentException("Menu file exceeds 128 KiB");
            result.put(key, source);
        }
        return Collections.unmodifiableMap(result);
    }
    private static String string(JsonElement value) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) throw new IllegalArgumentException("Expected a string");
        return value.getAsString();
    }
    public static String encode(Map<String, String> files) {
        var array = new JsonArray();
        new TreeMap<>(files).forEach((key, source) -> { var item = new JsonObject(); item.addProperty("key", key); item.addProperty("source", source); array.add(item); });
        String json = new GsonBuilder().disableHtmlEscaping().create().toJson(array);
        parse(json); return json;
    }
    public static boolean yaml(Path path) { String name = path.getFileName().toString(); return name.endsWith(".yml") || name.endsWith(".yaml"); }
    public static Map<String, String> read(Path directory) throws IOException {
        if (Files.isSymbolicLink(directory) || !Files.isDirectory(directory)) throw new IOException("Expected a real menus directory");
        var files = new TreeMap<String, String>();
        int bytes = 0;
        try (var entries = Files.list(directory)) {
            for (Path file : entries.sorted().toList()) {
                if (Files.isSymbolicLink(file) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Editor sync requires a flat menus directory without symlinks");
                if (!yaml(file)) continue;
                if (Files.size(file) > FILE_BYTES) throw new IOException("Menu file exceeds 128 KiB");
                bytes += (int) Files.size(file);
                if (files.size() >= 32 || bytes > TOTAL_BYTES) throw new IOException("Menu workspace exceeds its size limit");
                files.put(file.getFileName().toString(), Files.readString(file));
            }
        }
        return parse(encode(files));
    }
}
