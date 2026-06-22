package com.infinitefishingline;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.bukkit.event.entity.EntityRemoveEvent;

import java.util.logging.Logger;

/**
 * Vanilla {@link FishingHook} with a configurable owner break distance, plus
 * detailed diagnostic logging so we can see exactly when/why the server removes
 * a hook.
 *
 * <p><b>Server-side break:</b> vanilla retracts in
 * {@code FishingHook.tick() -> shouldStopFishing(player)} when
 * {@code this.distanceToSqr(player) > 1024.0} (32 blocks). That call's receiver
 * is the hook, so overriding {@link #distanceToSqr(Entity)} works: we rescale it
 * so the {@code <= 1024} test instead trips at {@link #maxDistanceSq}.</p>
 *
 * <p><b>Client-side render cull:</b> vanilla {@code FishingHook} also hardcodes
 * {@link #shouldRenderAtSqrDistance(double)} to {@code distanceSq < 4096.0}
 * (64 blocks). That method runs on the CLIENT against the client's own vanilla
 * class, so a server plugin cannot raise it - the bobber/line stop being drawn
 * at 64 blocks no matter what we do here. We still override it for completeness,
 * but it does not affect remote clients.</p>
 */
public class InfiniteFishingHook extends FishingHook {

    /** Configured max break distance, squared. <= 0 means vanilla 32 blocks. */
    public static volatile double maxDistanceSq = 200.0 * 200.0;
    public static volatile boolean debug = false;
    public static Logger log;

    public InfiniteFishingHook(Player owner, Level level, int luck, int lureSpeed) {
        super(owner, level, luck, lureSpeed);
    }

    @Override
    public double distanceToSqr(Entity entity) {
        double real = super.distanceToSqr(entity);
        if (maxDistanceSq > 0.0 && entity == this.getPlayerOwner()) {
            double scaled = real * 1024.0 / maxDistanceSq;
            if (debug && log != null && this.tickCount % 20 == 0) {
                log.info(String.format("[debug] distanceToSqr id=%d real=%.1f (%.1f blocks) -> scaled=%.1f (vanilla breaks >1024)",
                        getId(), real, Math.sqrt(real), scaled));
            }
            return scaled;
        }
        return real;
    }

    @Override
    public void tick() {
        if (debug && log != null && this.tickCount % 20 == 0) {
            Player owner = this.getPlayerOwner();
            double real = owner == null ? -1 : super.distanceToSqr(owner);
            log.info(String.format("[debug] TICK id=%d ownerNull=%b holdingRod=%b realDist=%.1f state=%s removed=%b",
                    getId(), owner == null, owner != null && isHoldingRod(owner),
                    real < 0 ? -1 : Math.sqrt(real), this.currentState, this.isRemoved()));
        }
        super.tick();
    }

    @Override
    public void remove(RemovalReason reason, EntityRemoveEvent.Cause cause) {
        if (debug && log != null) {
            Player owner = this.getPlayerOwner();
            double real = owner == null ? -1 : super.distanceToSqr(owner);
            log.info(String.format("[debug] HOOK REMOVED id=%d reason=%s cause=%s ownerNull=%b realDist=%.1f",
                    getId(), reason, cause, owner == null, real < 0 ? -1 : Math.sqrt(real)));
            StackTraceElement[] st = Thread.currentThread().getStackTrace();
            for (int i = 2; i < Math.min(st.length, 9); i++) {
                log.info("[debug]   at " + st[i]);
            }
        }
        super.remove(reason, cause);
    }

    /** Server-side only - real clients ignore this (see class javadoc). */
    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSq) {
        double cap = maxDistanceSq > 0.0 ? maxDistanceSq + 1024.0 : 4096.0;
        return distanceSq < cap;
    }

    private boolean isHoldingRod(Player owner) {
        return owner.getMainHandItem().is(Items.FISHING_ROD)
                || owner.getOffhandItem().is(Items.FISHING_ROD);
    }
}
