package net.minecentral.bettermenus.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

public final class YamlReader {
    private YamlReader() {}
    public static Map<?, ?> read(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file)) {
            return read(reader, file.toString());
        }
    }
    public static Map<?, ?> read(java.io.Reader reader, String source) {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setMaxAliasesForCollections(0);
        options.setCodePointLimit(1_000_000);
        try {
            return MenuParser.object(new Yaml(new SafeConstructor(options)).load(reader), source);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(source + ": " + e.getMessage(), e);
        }
    }
}
