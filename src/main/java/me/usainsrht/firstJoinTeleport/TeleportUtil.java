package me.usainsrht.firstJoinTeleport;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

/**
 * Platform-aware teleport helper.
 *
 * <ul>
 *   <li><b>Folia</b> – calls {@code player.teleportAsync(location)} via reflection,
 *       which is the only supported way to teleport under region-threading.</li>
 *   <li><b>Spigot / Paper</b> – runs a 1-tick delayed task on the main thread so the
 *       player is guaranteed to be fully registered before the teleport fires.</li>
 * </ul>
 */
public final class TeleportUtil {

    /** True when the server is running Folia (threaded-region scheduler). */
    private static final boolean FOLIA;

    static {
        boolean folia;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            folia = true;
        } catch (ClassNotFoundException e) {
            folia = false;
        }
        FOLIA = folia;
    }

    private TeleportUtil() {}

    /**
     * Teleports {@code player} to {@code location} safely on both Folia and classic servers.
     */
    public static void teleport(final Plugin plugin, final Player player, final Location location) {
        if (FOLIA) {
            teleportFolia(plugin, player, location);
        } else {
            // 1-tick delay ensures the player is fully initialised before teleporting.
            Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
                @Override
                public void run() {
                    if (player.isOnline()) {
                        player.teleport(location);
                    }
                }
            }, 1L);
        }
    }

    /**
     * Folia requires {@code teleportAsync} – synchronous {@code teleport()} throws
     * {@link UnsupportedOperationException} even from within a region thread.
     * We call the method via reflection so the code compiles against Spigot 1.8.8.
     */
    private static void teleportFolia(final Plugin plugin, final Player player, final Location location) {
        try {
            Method teleportAsync = player.getClass().getMethod("teleportAsync", Location.class);
            teleportAsync.invoke(player, location);
        } catch (Exception e) {
            plugin.getLogger().warning(
                    "Folia teleportAsync failed for " + player.getName() + ": " + e.getMessage());
        }
    }
}
