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

public final class ZBedRockBlock extends JavaPlugin {

    private static ZBedRockBlock instance;
    private Config cfg;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        cfg = readConfig(getConfig());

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
        // JavaPlugin.reloadConfig() falls back to defaults on a YAML error.
        YamlConfiguration next = new YamlConfiguration();
        try {
            next.load(new File(getDataFolder(), "config.yml"));
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().warning("Keeping the previous settings. Could not load config.yml: " + e.getMessage());
            return false;
        }
        cfg = readConfig(next);
        return true;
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
