package me.usainsrht.firstJoinTeleport;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class FirstJoinTeleport extends JavaPlugin {

    private static FirstJoinTeleport instance;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);

        FJTCommand cmd = new FJTCommand(this);
        if (getCommand("fjt") != null) {
            getCommand("fjt").setExecutor(cmd);
            getCommand("fjt").setTabCompleter(cmd);
        }

        getLogger().info("FirstJoinTeleport v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("FirstJoinTeleport disabled.");
    }

    public static FirstJoinTeleport getInstance() {
        return instance;
    }

    /**
     * Reads the spawn location from config. Returns null if the configured world is not loaded.
     */
    public Location getSpawnLocation() {
        FileConfiguration cfg = getConfig();
        String worldName = cfg.getString("spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            getLogger().warning("Spawn world '" + worldName + "' is not loaded or does not exist!");
            return null;
        }
        double x     = cfg.getDouble("spawn.x", 0.0);
        double y     = cfg.getDouble("spawn.y", 64.0);
        double z     = cfg.getDouble("spawn.z", 0.0);
        float  yaw   = (float) cfg.getDouble("spawn.yaw", 0.0);
        float  pitch = (float) cfg.getDouble("spawn.pitch", 0.0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    /**
     * Persists a Location to config.yml.
     */
    public void setSpawnLocation(Location loc) {
        getConfig().set("spawn.world", loc.getWorld().getName());
        getConfig().set("spawn.x",     loc.getX());
        getConfig().set("spawn.y",     loc.getY());
        getConfig().set("spawn.z",     loc.getZ());
        getConfig().set("spawn.yaw",   (double) loc.getYaw());
        getConfig().set("spawn.pitch", (double) loc.getPitch());
        saveConfig();
    }
}
