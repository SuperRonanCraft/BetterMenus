package net.minecentral.bettermenus.editor;

import com.google.gson.JsonObject;
import java.net.URI;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecentral.bettermenus.config.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Only explicit commands perform network I/O. One bounded operation at a time. */
public final class MenuEditorClient implements AutoCloseable {
    private static final String WEBSITE = "https://www.minecentral.net";
    private final JavaPlugin plugin;
    private final MenuWorkspaceStore store;
    private final Messages messages;
    private final MenuEditorHttp http = new MenuEditorHttp(URI.create(WEBSITE));
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> { var thread = new Thread(r, "BetterMenus-editor"); thread.setDaemon(true); return thread; });
    private final AtomicBoolean busy = new AtomicBoolean();
    private volatile boolean stopped;
    public MenuEditorClient(JavaPlugin plugin, MenuWorkspaceStore store, Messages messages) {
        this.plugin = plugin; this.store = store; this.messages = messages;
    }
    public void execute(CommandSender sender, String token) {
        if (stopped || !sender.hasPermission("bettermenus.editor")) return;
        if (token != null && !token.matches("[A-Za-z0-9_-]{8}")) { messages.send(sender, "editor-invalid-token"); return; }
        if (!busy.compareAndSet(false, true)) { messages.send(sender, "editor-busy"); return; }
        messages.send(sender, token == null ? "editor-uploading" : "editor-syncing");
        submit(() -> {
            try {
                String captured;
                synchronized (plugin) { if (stopped) return; captured = store.snapshot(); }
                if (token == null) {
                    var body = new JsonObject(); body.addProperty("plugin", "bettermenus"); body.addProperty("protocol", 5);
                    body.addProperty("configFile", "menus/"); body.addProperty("schemaVersion", MenuWorkspace.SCHEMA);
                    body.addProperty("version", plugin.getPluginMeta().getVersion()); body.addProperty("content", captured);
                    var result = http.request(body, null);
                    String code = result.get("token").getAsString();
                    if (!code.matches("[A-Za-z0-9_-]{8}")) throw new IllegalArgumentException("Invalid upload response");
                    reply(sender, () -> {
                        messages.send(sender, "editor-link");
                        String url = WEBSITE + "/plugins/bettermenus/editor?token=" + code;
                        sender.sendMessage(Component.text(url).clickEvent(ClickEvent.openUrl(url)));
                    });
                } else {
                    var result = http.request(null, token);
                    if (!MenuWorkspace.SCHEMA.equals(result.get("schemaVersion").getAsString()) || !"menus/".equals(result.get("configFile").getAsString())) throw new IllegalArgumentException("Unsupported sync response");
                    String content = result.get("content").getAsString(), original = result.get("original").getAsString();
                    MenuWorkspace.parse(content); if (!original.isEmpty()) MenuWorkspace.parse(original);
                    // Recheck permissions on the owning thread before queueing the disk transaction.
                    reply(sender, () -> submit(() -> {
                        try {
                            synchronized (plugin) { if (stopped) return; store.apply(content, original, captured); }
                            reply(sender, () -> messages.send(sender, "editor-applied"));
                        } catch (Exception e) { failed(sender, e); }
                        finally { busy.set(false); }
                    }));
                    return;
                }
            } catch (Exception e) { failed(sender, e); }
            finally { if (token == null) busy.set(false); }
            busy.set(false);
        });
    }
    private void submit(Runnable task) {
        try { worker.execute(task); } catch (RejectedExecutionException ignored) { busy.set(false); }
    }
    private void reply(CommandSender sender, Runnable task) {
        synchronized (plugin) {
            if (stopped) { busy.set(false); return; }
            Runnable checked = () -> { if (!stopped && sender.hasPermission("bettermenus.editor") && (!(sender instanceof Player player) || player.isOnline())) task.run(); else busy.set(false); };
            if (sender instanceof Player player) {
                // A retired entity must not leave the single-operation guard stuck.
                if (!player.getScheduler().execute(plugin, checked, () -> busy.set(false), 1L)) busy.set(false);
            } else plugin.getServer().getGlobalRegionScheduler().execute(plugin, checked);
        }
    }
    private void failed(CommandSender sender, Exception error) {
        plugin.getLogger().warning("Editor operation failed: " + error.getClass().getSimpleName());
        String reason = error instanceof java.io.IOException || error instanceof IllegalArgumentException ? error.getMessage() : "Unexpected editor response";
        reply(sender, () -> messages.send(sender, "editor-failed", reason == null ? "Unknown error" : reason));
    }
    @Override public void close() { stopped = true; worker.shutdownNow(); busy.set(false); }
}
