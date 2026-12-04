package net.minecentral.bettermenus.editor;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecentral.bettermenus.config.ConfigurationLoader;

/** Called under the plugin lifecycle/reload lock. Validate first, then swap directories. */
public final class MenuWorkspaceStore {
    private final Path root;
    private final ConfigurationLoader loader;
    private final Consumer<ConfigurationLoader.Snapshot> publish;
    public MenuWorkspaceStore(Path root, ConfigurationLoader loader, Consumer<ConfigurationLoader.Snapshot> publish) {
        this.root = root; this.loader = loader; this.publish = publish;
    }
    public String snapshot() throws IOException { loader.load(root); return MenuWorkspace.encode(MenuWorkspace.read(root.resolve("menus"))); }
    public void apply(String content, String original, String captured) throws IOException {
        var next = MenuWorkspace.parse(content);
        var current = MenuWorkspace.read(root.resolve("menus"));
        if (!current.equals(MenuWorkspace.parse(captured)) || (!original.isEmpty() && !current.equals(MenuWorkspace.parse(original))))
            throw new IOException("Menus changed since upload or sync started. Run /bm editor again");
        var previous = loader.load(root);
        Path stage = Files.createTempDirectory(root, ".editor-stage-");
        try {
            Files.copy(root.resolve("config.yml"), stage.resolve("config.yml"));
            Files.createDirectory(stage.resolve("lang"));
            try (var languages = Files.list(root.resolve("lang"))) {
                for (Path file : languages.filter(Files::isRegularFile).toList()) Files.copy(file, stage.resolve("lang").resolve(file.getFileName()));
            }
            Files.createDirectory(stage.resolve("menus"));
            for (var entry : next.entrySet()) Files.writeString(stage.resolve("menus").resolve(entry.getKey()), entry.getValue());
            // Keep non-YAML files; menus alone are replaced, including intentional deletions.
            try (var files = Files.list(root.resolve("menus"))) {
                for (Path file : files.filter(p -> !MenuWorkspace.yaml(p)).toList()) Files.copy(file, stage.resolve("menus").resolve(file.getFileName()));
            }
            var candidate = loader.load(stage);
            if (!current.equals(MenuWorkspace.read(root.resolve("menus")))) throw new IOException("Menus changed during validation");
            Path backups = root.resolve("editor-backups");
            if (Files.isSymbolicLink(backups)) throw new IOException("Backup directory must not be a symlink");
            Files.createDirectories(backups);
            String id = UUID.randomUUID().toString();
            Path journal = root.resolve("editor-pending.txt");
            Files.writeString(journal, id, StandardOpenOption.CREATE_NEW);
            try {
                Files.move(root.resolve("menus"), backups.resolve(id), StandardCopyOption.ATOMIC_MOVE);
                Files.move(stage.resolve("menus"), root.resolve("menus"), StandardCopyOption.ATOMIC_MOVE);
                publish.accept(candidate);
                Files.delete(journal);
            } catch (Exception failure) {
                try { recover(root); publish.accept(previous); } catch (Exception recovery) { failure.addSuppressed(recovery); }
                throw new IOException("Sync could not be applied; previous menus restored where possible. Check editor-backups", failure);
            }
        } finally { deleteTree(stage); }
    }
    /** Recover an interrupted swap before loading any menus at startup. */
    public static void recover(Path root) throws IOException {
        Path journal = root.resolve("editor-pending.txt");
        if (!Files.exists(journal)) return;
        if (Files.isSymbolicLink(journal) || Files.size(journal) > 64) throw new IOException("Invalid editor recovery journal");
        String id = Files.readString(journal);
        if (!id.matches("[a-f0-9-]{36}")) throw new IOException("Invalid editor recovery ID");
        Path backup = root.resolve("editor-backups").resolve(id);
        if (Files.isSymbolicLink(backup) || Files.isSymbolicLink(backup.getParent())) throw new IOException("Invalid editor backup path");
        if (Files.exists(backup)) {
            if (Files.exists(root.resolve("menus"))) Files.move(root.resolve("menus"), root.resolve(".editor-interrupted-" + UUID.randomUUID()));
            Files.move(backup, root.resolve("menus"), StandardCopyOption.ATOMIC_MOVE);
        } else if (!Files.isDirectory(root.resolve("menus"))) throw new IOException("Editor recovery needs manual backup restoration");
        Files.delete(journal);
    }
    private static void deleteTree(Path path) throws IOException {
        if (!Files.exists(path)) return;
        try (var files = Files.walk(path)) { for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file); }
    }
}
