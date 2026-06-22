package com.infinitefishingline;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import org.bukkit.craftbukkit.entity.CraftFishHook;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public class FishingListener implements Listener {

    private final InfiniteFishingLinePlugin plugin;

    public FishingListener(InfiniteFishingLinePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (!plugin.getConfig().getBoolean("enabled", true)) {
            return;
        }
        if (event.getState() != PlayerFishEvent.State.FISHING) {
            return; // we only need to swap the hook at cast time
        }
        Player player = event.getPlayer();
        plugin.debug(() -> "Cast by " + player.getName());

        int luck = rodEnchant(player, Enchantment.LUCK_OF_THE_SEA);
        int lure = rodEnchant(player, Enchantment.LURE);
        FishHook vanillaHook = event.getHook();

        // PlayerFishEvent(FISHING) fires BEFORE the vanilla hook is added to the
        // world, so swap one tick later when it is genuinely live.
        plugin.getServer().getScheduler().runTask(plugin,
                () -> swap(player, vanillaHook, luck, lure));
    }

    private void swap(Player player, FishHook bukkitVanilla, int luck, int lure) {
        try {
            if (bukkitVanilla == null || !bukkitVanilla.isValid()) {
                return;
            }
            ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
            FishingHook vanilla = ((CraftFishHook) bukkitVanilla).getHandle();
            ServerLevel level = (ServerLevel) vanilla.level();

            InfiniteFishingHook ours = new InfiniteFishingHook(nmsPlayer, level, luck, lure);
            ours.snapTo(vanilla.getX(), vanilla.getY(), vanilla.getZ(),
                    vanilla.getYRot(), vanilla.getXRot());
            ours.setDeltaMovement(vanilla.getDeltaMovement());

            vanilla.discard();
            if (level.addFreshEntity(ours)) {
                nmsPlayer.fishing = ours;
                FishHook newHook = (FishHook) ours.getBukkitEntity();
                extendTrackingRange(newHook, 0);
                plugin.debug(() -> "Swapped in hook id=" + newHook.getEntityId() + " for " + player.getName()
                        + " (server break distance=" + plugin.getMaxDistanceBlocks()
                        + " blocks, tracking range=" + plugin.getTrackingRangeBlocks()
                        + " blocks, client line render is hardcoded to 64 blocks)");
            } else {
                ours.discard();
                plugin.getLogger().warning("Could not add hook entity for " + player.getName()
                        + "; player may need to recast.");
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Hook swap failed for " + player.getName()
                    + " (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ").");
            if (plugin.isDebug()) {
                t.printStackTrace();
            }
        }
    }

    /**
     * Raise the client tracking range so the bobber/line stays visible out toward
     * the configured distance (still clamped by each player's view distance). The
     * tracker may not exist the same tick the entity spawns, so retry briefly.
     */
    private void extendTrackingRange(FishHook hook, int attempt) {
        if (!hook.isValid()) {
            return;
        }
        int blocks = plugin.getTrackingRangeBlocks();
        TrackingRange.Result result = TrackingRange.apply(((CraftFishHook) hook).getHandle(), blocks);
        if (result == TrackingRange.Result.NOT_READY && attempt < 10) {
            plugin.getServer().getScheduler().runTaskLater(plugin,
                    () -> extendTrackingRange(hook, attempt + 1), 1L);
        } else if (result == TrackingRange.Result.APPLIED) {
            plugin.debug(() -> "Extended tracking range to " + blocks + " blocks");
        }
    }

    private int rodEnchant(Player player, Enchantment ench) {
        if (ench == null) {
            return 0;
        }
        ItemStack main = player.getInventory().getItemInMainHand();
        if (main.getType().name().endsWith("FISHING_ROD")) {
            return main.getEnchantmentLevel(ench);
        }
        ItemStack off = player.getInventory().getItemInOffHand();
        if (off.getType().name().endsWith("FISHING_ROD")) {
            return off.getEnchantmentLevel(ench);
        }
        return 0;
    }
}
