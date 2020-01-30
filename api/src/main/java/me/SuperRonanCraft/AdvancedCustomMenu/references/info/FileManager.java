package me.SuperRonanCraft.AdvancedCustomMenu.references.info;

import com.google.common.base.Charsets;
import me.SuperRonanCraft.AdvancedCustomMenu.Main;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;

public class FileManager {

    private HashMap<Files, YamlConfiguration> yaml = new HashMap<>();
    private static FileManager instance;

    public static FileManager getInstance() {
        return instance;
    }

    /**
     * Sets up all necessary files.
     */
    public void setup(Main pl) {
        instance = this;
        if (!pl.getDataFolder().exists())
            if (!pl.getDataFolder().mkdirs())
                return;
        loadFiles(pl);
    }

    private void loadFiles(Main pl) {
        for (Files file : Files.values())
            loadFile(file);
        for (Languages file : Languages.values())
            createFile(new File(pl.getDataFolder(), file.fileLocation), file.fileLocation, false);
    }

    /**
     * Gets the file from the system.
     *
     * @return The file from the system.
     */
    public YamlConfiguration getFile(Files file) {
        return yaml.get(file);
    }

    private void loadFile(Files file) {
        if (file.equals(Files.LANGUAGE)) {
            file.setFileLocation("lang" + File.separator + getFile(Files.CONFIG).getString("Settings.Language-File"));
            File f = new File(Main.getInstance().getDataFolder(), file.fileLocation);
            if (f.exists()) {
                //files.put(file, f);
                yaml.put(file, YamlConfiguration.loadConfiguration(f));
                setDefaults(yaml.get(file), f, true);
                saveFile(file, f);
                return;
            } else
                file.resetFileName();
        }
        File f = createFile(new File(Main.getInstance().getDataFolder(), file.fileLocation), file.fileLocation, file
                .override);
        //files.put(file, f);
        yaml.put(file, YamlConfiguration.loadConfiguration(f));
        setDefaults(yaml.get(file), f, false);
        saveFile(file, f);
    }

    private File createFile(File f, String loc, boolean override) {
        if (!f.exists() || override)
            Main.getInstance().saveResource(loc, override);
        return f;
    }

    private void setDefaults(YamlConfiguration yaml, File original, boolean isFile) {
        InputStream defConfigStream = Main.getInstance().getResource(original.getPath().replace(Main.getInstance()
                .getDataFolder().getPath() + "\\", "").replace("\\", "/"));
        if (defConfigStream == null) {
            if (isFile) {
                defConfigStream = Main.getInstance().getResource("lang/en.yml");
                if (defConfigStream == null)
                    return;
            } else
                return;
        }
        yaml.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream, Charsets.UTF_8)));
        yaml.options().copyDefaults(true);
    }

    /**
     * Saves the file from the loaded state to the file system.
     */
    public void saveFile(Files file, File f) {
        try {
            yaml.get(file).save(f);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public enum Files {

        // ENUM_NAME("FileName.yml", override?),
        CONFIG("config.yml", false), LANGUAGE("lang/en.yml", false), UPDATES("updates.yml", true), CREATION("creation.yml", false);
        private String originalLocation, fileLocation;
        private boolean override;

        Files(String fileLocation, boolean override) {
            this.fileLocation = fileLocation;
            this.originalLocation = fileLocation;
            this.override = override;
        }

        private void resetFileName() {
            fileLocation = originalLocation;
        }

        private void setFileLocation(String fileLocation) {
            this.fileLocation = fileLocation;
        }

        public YamlConfiguration getFile() {
            return getInstance().getFile(this);
        }

        private void setDefaults() {
            final InputStream defConfigStream = Main.getInstance().getResource(originalLocation);
            if (defConfigStream == null)
                return;
            getFile().setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream, Charsets
                    .UTF_8)));
            getFile().options().copyDefaults(true);
        }
        // public void saveFile() {
        //    getInstance().saveFile(this);
        // }
    }

    public enum Languages {

        // ENUM_NAME("File/Path.yml"),
        GERMAN("lang/de.yml"), ENGLISH("lang/en.yml"), SPANISH("lang/es.yml"), FRENCH("lang/fr.yml"), SWEDISH
                ("lang/sv.yml");
        private String fileLocation;

        Languages(String fileLocation) {
            this.fileLocation = fileLocation;
        }
    }
}
