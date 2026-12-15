package com.zenologia.zbedrockblock;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

import java.util.Locale;
import java.util.logging.Level;

public final class LoginBlockListener implements Listener {

    private final ZBedRockBlock plugin;

    public LoginBlockListener(ZBedRockBlock plugin) {
        this.plugin = plugin;
    }

    enum Decision { ALLOWED, BLOCKED, UNKNOWN_EXEMPTIONS }

    static Decision check(ZBedRockBlock.Config cfg, String name, Player player) {
        if (!cfg.enabled || cfg.prefix.isEmpty()
                || !name.toLowerCase(Locale.ROOT).startsWith(cfg.prefix.toLowerCase(Locale.ROOT))) {
            return Decision.ALLOWED;
        }
        if (player == null) return Decision.UNKNOWN_EXEMPTIONS;
        if (player.hasPermission("zbedrockblock.bypass")) return Decision.ALLOWED;
        if (!cfg.ignoreOps && player.isOp()) return Decision.ALLOWED;
        return Decision.BLOCKED;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent event) {
        final ZBedRockBlock.Config cfg = plugin.cfg();
        if (!cfg.enabled || event.getResult() != PlayerLoginEvent.Result.ALLOWED) return;
        Player player = event.getPlayer();
        Decision decision = check(cfg, player.getName(), player);
        plugin.debug("Check " + player.getName() + " vs prefix '" + cfg.prefix + "': " + decision);

        if (decision == Decision.BLOCKED) {
            try {
                Component msg = plugin.parse(cfg.kickMessage);
                if (player instanceof Audience) {
                    event.disallow(PlayerLoginEvent.Result.KICK_OTHER, msg);
                } else {
                    event.disallow(PlayerLoginEvent.Result.KICK_OTHER, MessageParser.toLegacy(msg));
                }
            } catch (RuntimeException | LinkageError ex) {
                // A formatting failure must never turn a refusal into a successful login.
                event.disallow(PlayerLoginEvent.Result.KICK_OTHER, cfg.kickMessage);
                plugin.getLogger().log(Level.WARNING, "Could not format the kick message, using the configured text.", ex);
            }
        }
    }
}
