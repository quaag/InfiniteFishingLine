package com.infinitefishingline;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Supplier;

public class InfiniteFishingLinePlugin extends JavaPlugin {

    private boolean debug;
    private int maxDistanceBlocks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        applyConfig();

        getServer().getPluginManager().registerEvents(new FishingListener(this), this);

        IflCommand cmd = new IflCommand(this);
        if (getCommand("ifl") != null) {
            getCommand("ifl").setExecutor(cmd);
            getCommand("ifl").setTabCompleter(cmd);
        }

        getLogger().info("InfiniteFishingLine enabled (max-line-distance=" + maxDistanceBlocks + " blocks).");
    }

    private void applyConfig() {
        this.debug = getConfig().getBoolean("debug", false);
        this.maxDistanceBlocks = Math.max(0, getConfig().getInt("max-line-distance-blocks", 200));
        // 0 (or disabled) -> vanilla 32-block behaviour.
        boolean enabled = getConfig().getBoolean("enabled", true);
        InfiniteFishingHook.maxDistanceSq =
                (enabled && maxDistanceBlocks > 0) ? (double) maxDistanceBlocks * maxDistanceBlocks : 0.0;
        InfiniteFishingHook.debug = this.debug;
        InfiniteFishingHook.log = getLogger();
    }

    public void reloadIflConfig() {
        reloadConfig();
        applyConfig();
    }

    public int getMaxDistanceBlocks() {
        return maxDistanceBlocks;
    }

    /** Tracking range to request (blocks); the server still clamps to view distance. */
    public int getTrackingRangeBlocks() {
        // Keep tracking comfortably larger than the break distance. Configurable.
        int configured = getConfig().getInt("tracking-range-blocks", 256);
        return Math.max(configured, maxDistanceBlocks + 32);
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
        InfiniteFishingHook.debug = debug;
        getConfig().set("debug", debug);
        saveConfig();
    }

    public void debug(Supplier<String> message) {
        if (debug) {
            getLogger().info("[debug] " + message.get());
        }
    }
}
