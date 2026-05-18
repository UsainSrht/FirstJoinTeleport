package me.usainsrht.firstJoinTeleport;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FJTCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = ChatColor.GOLD + "[FJT] " + ChatColor.RESET;
    private static final String PERM   = "firstjointeleport.admin";

    private final FirstJoinTeleport plugin;

    public FJTCommand(FirstJoinTeleport plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERM)) {
            sender.sendMessage(PREFIX + ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "set": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage(PREFIX + ChatColor.RED + "Only players can set the spawn location.");
                    return true;
                }
                Player player = (Player) sender;
                plugin.setSpawnLocation(player.getLocation());
                sender.sendMessage(PREFIX + ChatColor.GREEN + "Spawn location set to your current position ("
                        + ChatColor.WHITE + player.getWorld().getName()
                        + ChatColor.GREEN + " "
                        + ChatColor.WHITE + String.format("%.2f, %.2f, %.2f", player.getLocation().getX(),
                                player.getLocation().getY(), player.getLocation().getZ())
                        + ChatColor.GREEN + ").");
                return true;
            }

            case "reload": {
                plugin.reloadConfig();
                sender.sendMessage(PREFIX + ChatColor.GREEN + "Configuration reloaded.");
                return true;
            }

            default:
                sendHelp(sender, label);
                return true;
        }
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(ChatColor.GOLD + "━━ FirstJoinTeleport ━━");
        sender.sendMessage(ChatColor.YELLOW + "/" + label + " set"
                + ChatColor.GRAY + " – Set the spawn to your current position");
        sender.sendMessage(ChatColor.YELLOW + "/" + label + " reload"
                + ChatColor.GRAY + " – Reload config.yml");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(PERM)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return Arrays.asList("set", "reload");
        }
        return Collections.emptyList();
    }
}

