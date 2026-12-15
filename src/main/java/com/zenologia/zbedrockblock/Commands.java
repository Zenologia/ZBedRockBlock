package com.zenologia.zbedrockblock;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class Commands implements TabExecutor {

    private final ZBedRockBlock plugin;

    public Commands(ZBedRockBlock plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("zbedrockblock.admin")) {
            sender.sendMessage(color(plugin.msg("no-permission", "&cYou don't have permission.")));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(color("&e/" + label + " reload &7- Reload config"));
            sender.sendMessage(color("&e/" + label + " test <name> &7- Check if a name would be blocked"));
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                if (plugin.reloadLocalConfig()) {
                    sender.sendMessage(color(plugin.msg("reload-success", "&aZBedRockBlock config reloaded.")));
                } else {
                    sender.sendMessage(color(plugin.msg("reload-failed", "&cCould not load config.yml. Previous settings kept.")));
                }
                return true;
            }
            case "test" -> {
                if (args.length < 2) {
                    sender.sendMessage(color(plugin.msg("usage-test", "&cUsage: /" + label + " test <name>")));
                    return true;
                }
                String name = args[1];
                var cfg = plugin.cfg();
                Player target = plugin.getServer().getPlayerExact(name);
                var decision = LoginBlockListener.check(cfg, name, target);
                String message = switch (decision) {
                    case BLOCKED -> plugin.msg("test-blocked", "&eTest for &f%name%&e: &cBLOCKED (would be kicked)");
                    case ALLOWED -> plugin.msg("test-allowed", "&eTest for &f%name%&e: &aALLOWED");
                    case UNKNOWN_EXEMPTIONS -> plugin.msg("test-offline",
                            "&eTest for &f%name%&e: Prefix matches. Player is offline, so exemptions are unknown.");
                };
                sender.sendMessage(color(message.replace("%name%", name)));

                if (decision != LoginBlockListener.Decision.ALLOWED) {
                    Component preview = plugin.parse(cfg.kickMessage);
                    sender.sendMessage(color(plugin.msg("test-header", "&7Kick preview (as seen by player/proxy):")));
                    if (sender instanceof Player player) {
                        if (player instanceof Audience) player.sendMessage(preview);
                        else player.sendMessage(MessageParser.toLegacy(preview));
                    } else {
                        sender.sendMessage(color("&f" + ChatColor.stripColor(ComponentToPlain.toPlain(preview))));
                    }
                }
                return true;
            }
            default -> {
                sender.sendMessage(color("&cUnknown subcommand."));
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("zbedrockblock.admin")) return List.of();
        if (args.length == 1) {
            return partial(Arrays.asList("reload", "test"), args[0]);
        }
        if (args.length == 2 && "test".equalsIgnoreCase(args[0])) {
            String prefix = plugin.cfg().prefix;
            if (prefix.isEmpty()) return List.of();
            return partial(List.of(prefix + "Steve", prefix + "Example"), args[1]);
        }
        return List.of();
    }

    private static List<String> partial(List<String> base, String token) {
        String t = token.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : base) if (s.toLowerCase(Locale.ROOT).startsWith(t)) out.add(s);
        return out;
    }

    private static String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
}
