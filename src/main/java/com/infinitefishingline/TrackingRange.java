package com.infinitefishingline;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Field;

/**
 * Bumps a tracked entity's client tracking range.
 *
 * <p>{@code EntityType.FISHING_BOBBER} is registered with
 * {@code clientTrackingRange(4)} = 64 blocks, so the client deletes the bobber
 * (and the fishing line visually detaches) once the player is more than ~64
 * blocks away, even though the hook still exists server-side.</p>
 *
 * <p>{@code ChunkMap.TrackedEntity.getEffectiveRange()} reads a {@code private
 * final int range} field. We raise it here. {@code updatePlayer} still clamps
 * the effective range to {@code playerViewDistance * 16}, so this never tracks
 * the hook beyond chunks the client already has loaded - it only removes the
 * artificial 64-block cap. Moonrise stores the per-entity tracker on the entity
 * itself via {@code moonrise$getTrackedEntity()}.</p>
 */
final class TrackingRange {

    private static Field rangeField;
    private static boolean disabled;

    private TrackingRange() {
    }

    /** Result of an apply attempt. */
    enum Result {
        APPLIED,    // range was set
        NOT_READY,  // tracker not created yet - caller should retry next tick
        FAILED      // reflection unavailable - give up, don't retry
    }

    static Result apply(Entity entity, int blocks) {
        if (disabled) {
            return Result.FAILED;
        }
        try {
            ChunkMap.TrackedEntity tracked = entity.moonrise$getTrackedEntity();
            if (tracked == null) {
                return Result.NOT_READY;
            }
            if (rangeField == null) {
                Field f = ChunkMap.TrackedEntity.class.getDeclaredField("range");
                f.setAccessible(true);
                rangeField = f;
            }
            rangeField.setInt(tracked, blocks);
            return Result.APPLIED;
        } catch (NoSuchFieldException | IllegalAccessException | RuntimeException e) {
            disabled = true;
            return Result.FAILED;
        }
    }
}
