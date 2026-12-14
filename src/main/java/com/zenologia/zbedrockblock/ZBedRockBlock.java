package com.zenologia.zbedrockblock;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ZBedRockBlock extends JavaPlugin {

    private static ZBedRockBlock instance;
    private Config cfg;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        if (!reloadLocalConfig()) {
            // Keep the normal Bukkit startup fallback for an unreadable file.
            cfg = readConfig(getConfig());
        }

        Bukkit.getPluginManager().registerEvents(new LoginBlockListener(this), this);

        final Commands commands = new Commands(this);
        PluginCommand cmd = getCommand("zbedrockblock");
        if (cmd != null) {
            cmd.setExecutor(commands);
            cmd.setTabCompleter(commands);
        }

        getLogger().info("ZBedRockBlock enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ZBedRockBlock disabled.");
    }

    public boolean reloadLocalConfig() {
        try (Reader defaults = getTextResource("config.yml")) {
            if (defaults == null) {
                throw new IOException("Bundled config.yml is missing");
            }
            File file = new File(getDataFolder(), "config.yml");
            cfg = readConfig(loadSettings(file, defaults));
            return true;
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().warning("Could not load config.yml: " + e.getMessage());
            return false;
        }
    }

    static YamlConfiguration loadSettings(File file, Reader defaults) throws IOException, InvalidConfigurationException {
        YamlConfiguration installed = new YamlConfiguration();
        installed.load(file);
        YamlConfiguration bundled = new YamlConfiguration();
        bundled.load(defaults);

        boolean changed = false;
        for (String key : bundled.getKeys(true)) {
            if (bundled.isConfigurationSection(key)) {
                if (installed.contains(key) && !installed.isConfigurationSection(key)) {
                    throw new InvalidConfigurationException("Expected a section at " + key);
                }
                continue;
            }
            if (!installed.contains(key)) {
                installed.set(key, bundled.get(key));
                installed.setComments(key, bundled.getComments(key));
                installed.setInlineComments(key, bundled.getInlineComments(key));
                changed = true;
            }
        }
        if (changed) {
            Path target = file.toPath();
            Path temp = Files.createTempFile(target.getParent(), "config.yml.", ".tmp");
            try {
                installed.save(temp.toFile());
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
        }
        return installed;
    }

    private Config readConfig(ConfigurationSection config) {
        var messages = config.getConfigurationSection("messages");
        return new Config(
                config.getBoolean("enabled", true),
                config.getBoolean("ignore-ops", true),
                config.getString("bedrock-prefix", ".").trim(),
                config.getString("kick-message", "<red>Bedrock accounts aren’t allowed on this server.</red>"),
                config.getBoolean("debug", false),
                messages == null ? null : messages.getValues(false)
        );
    }

    public Config cfg() { return cfg; }
    public static ZBedRockBlock inst() { return instance; }

    public void debug(String msg) { if (cfg.debug) getLogger().info("[DEBUG] " + msg); }

    public Component parse(String raw) { return MessageParser.parse(raw); }

    @SuppressWarnings("unchecked")
    public String msg(String path, String def) {
        if (cfg.messages == null) return def;
        Object v = cfg.messages.get(path);
        return v instanceof String ? (String) v : def;
    }

    public static final class Config {
        public final boolean enabled;
        public final boolean ignoreOps;
        public final String prefix;
        public final String kickMessage;
        public final boolean debug;
        public final java.util.Map<String, Object> messages;

        public Config(boolean enabled, boolean ignoreOps, String prefix, String kickMessage, boolean debug,
                      java.util.Map<String, Object> messages) {
            this.enabled = enabled;
            this.ignoreOps = ignoreOps;
            this.prefix = prefix;
            this.kickMessage = kickMessage;
            this.debug = debug;
            this.messages = messages;
        }
    }
}
