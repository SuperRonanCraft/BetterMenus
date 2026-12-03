package net.minecentral.bettermenus;

import java.nio.file.Files;
import java.util.Objects;
import net.minecentral.bettermenus.action.BuiltinActions;
import net.minecentral.bettermenus.command.BetterMenusCommand;
import net.minecentral.bettermenus.config.*;
import net.minecentral.bettermenus.menu.*;
import net.minecentral.bettermenus.platform.*;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class BetterMenusPlugin extends JavaPlugin {
    private final MenuRegistry registry = new MenuRegistry();
    private final Messages messages = new Messages();
    private MenuService menus;
    private MenuScheduler scheduler;
    private ConfigurationLoader loader;
    @Override public void onEnable() {
        try {
            installDefaults();
            var actions = BuiltinActions.create();
            var items = new ItemFactory();
            loader = new ConfigurationLoader(new MenuParser(actions::validate), items::validate);
            scheduler = new PaperMenuScheduler(this);
            menus = new MenuService(registry, new MenuRenderer(getServer(), items), messages, getServer());
            if (!reloadMenus()) throw new IllegalStateException("Initial configuration is invalid; see errors above");
            var command = new BetterMenusCommand(getServer(), registry, menus, messages, this::reloadMenus);
            var registered = Objects.requireNonNull(getCommand("bettermenus"), "Missing command metadata");
            registered.setExecutor(command); registered.setTabCompleter(command);
            getServer().getPluginManager().registerEvents(new MenuListener(menus, scheduler, actions, messages, getLogger()), this);
            getLogger().info("Loaded " + registry.all().size() + " menus.");
        } catch (Exception e) {
            getLogger().severe("Could not enable BetterMenus: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }
    }
    private void installDefaults() throws java.io.IOException {
        var root = getDataFolder().toPath();
        Files.createDirectories(root);
        for (String file : new String[]{"config.yml", "lang/en.yml"})
            if (!Files.exists(root.resolve(file))) saveResource(file, false);
        // An existing empty menus directory is intentional; never repopulate it on reload.
        if (!Files.exists(root.resolve("menus"))) saveResource("menus/example.yml", false);
    }
    public boolean reloadMenus() {
        try {
            var candidate = loader.load(getDataFolder().toPath());
            // All parsing and cross-reference checks finish before changing active state.
            scheduler.cancelAll();
            menus.closeAll();
            registry.replace(candidate.menus());
            messages.replace(candidate.messages());
            return true;
        } catch (Exception e) {
            getLogger().severe("Configuration reload rejected: " + e.getMessage());
            return false;
        }
    }
    @Override public void onDisable() {
        if (scheduler != null) scheduler.cancelAll();
        if (menus != null) menus.closeAll();
        HandlerList.unregisterAll(this);
    }
}
