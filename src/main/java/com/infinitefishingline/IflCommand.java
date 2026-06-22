package com.infinitefishingline;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IflCommand implements CommandExecutor, TabCompleter {

    private final InfiniteFishingLinePlugin plugin;

    public IflCommand(InfiniteFishingLinePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§b[IFL] §7/ifl <version|distance|reload|debug on|off>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "version" -> sender.sendMessage("§b[IFL] §fInfiniteFishingLine v"
                    + plugin.getPluginMeta().getVersion()
                    + " §7(max-line-distance=" + plugin.getMaxDistanceBlocks() + " blocks, debug="
                    + plugin.isDebug() + ")");
            case "distance" -> sender.sendMessage("§b[IFL] §7max-line-distance-blocks = §f"
                    + plugin.getMaxDistanceBlocks());
            case "reload" -> {
                if (notAdmin(sender)) return true;
                plugin.reloadIflConfig();
                sender.sendMessage("§b[IFL] §aConfig reloaded. max-line-distance-blocks = "
                        + plugin.getMaxDistanceBlocks());
            }
            case "debug" -> {
                if (notAdmin(sender)) return true;
                if (args.length < 2) {
                    sender.sendMessage("§b[IFL] §7debug is " + (plugin.isDebug() ? "§aON" : "§cOFF"));
                    return true;
                }
                boolean on = args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("true");
                plugin.setDebug(on);
                sender.sendMessage("§b[IFL] §7debug set to " + (on ? "§aON" : "§cOFF"));
            }
            default -> sender.sendMessage("§b[IFL] §7/ifl <version|distance|reload|debug on|off>");
        }
        return true;
    }

    private boolean notAdmin(CommandSender sender) {
        if (!sender.hasPermission("infinitefishingline.admin")) {
            sender.sendMessage("§b[IFL] §cYou don't have permission.");
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> out = new ArrayList<>();
            for (String s : Arrays.asList("version", "distance", "reload", "debug")) {
                if (s.startsWith(args[0].toLowerCase())) {
                    out.add(s);
                }
            }
            return out;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("debug")) {
            return Arrays.asList("on", "off");
        }
        return new ArrayList<>();
    }
}
