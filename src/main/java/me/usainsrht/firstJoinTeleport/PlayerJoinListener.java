package me.usainsrht.firstJoinTeleport;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final FirstJoinTeleport plugin;

    public PlayerJoinListener(FirstJoinTeleport plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Skip players who have joined before.
        if (player.hasPlayedBefore()) {
            return;
        }

        Location spawnLoc = plugin.getSpawnLocation();
        if (spawnLoc == null) {
            plugin.getLogger().warning("Cannot teleport " + player.getName()
                    + " – spawn location is not configured or the world is not loaded.");
            return;
        }

        TeleportUtil.teleport(plugin, player, spawnLoc);
    }
}

