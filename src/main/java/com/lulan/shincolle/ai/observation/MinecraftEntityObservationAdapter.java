package com.lulan.shincolle.ai.observation;

import com.lulan.shincolle.ai.domain.CurrentTargetRawObservation;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.EntityTypeKey;
import com.lulan.shincolle.ai.domain.ObservationBounds;
import com.lulan.shincolle.ai.domain.ObservationPosition;
import com.lulan.shincolle.ai.domain.RawEntityObservation;
import com.lulan.shincolle.ai.domain.RelationIdentity;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.utility.TeamHelper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class MinecraftEntityObservationAdapter {
    private static final int MAX_CACHED_DIMENSIONS = 64;
    private static final ConcurrentHashMap<ResourceLocation, DimensionKey> DIMENSION_KEY_CACHE =
            new ConcurrentHashMap<>();

    private MinecraftEntityObservationAdapter() {
    }

    /** Cached conversion from Minecraft dimension id to AI-domain {@link DimensionKey}. */
    public static DimensionKey dimensionKey(ResourceLocation dimension) {
        Objects.requireNonNull(dimension, "dimension");
        DimensionKey cached = DIMENSION_KEY_CACHE.get(dimension);
        if (cached != null) {
            return cached;
        }
        DimensionKey created = new DimensionKey(dimension.getNamespace(), dimension.getPath());
        synchronized (DIMENSION_KEY_CACHE) {
            DimensionKey existing = DIMENSION_KEY_CACHE.get(dimension);
            if (existing != null) {
                return existing;
            }
            if (DIMENSION_KEY_CACHE.size() < MAX_CACHED_DIMENSIONS) {
                DIMENSION_KEY_CACHE.put(dimension, created);
            }
        }
        return created;
    }

    /** Lightweight handle construction without capturing full entity observation fields. */
    public static TargetHandle handleOf(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        return new TargetHandle(entity.getUUID(), dimensionKey(entity.level().dimension().location()));
    }

    /** Size of an entity, so callers never read Minecraft dimensions themselves. */
    public static ObservationBounds boundsOf(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        return new ObservationBounds(entity.getBbWidth(), entity.getBbHeight());
    }

    public static RawEntityObservation observe(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        if (entity.level().isClientSide()) {
            throw new IllegalArgumentException("AI observations must be captured on the server");
        }
        ResourceLocation dimension = entity.level().dimension().location();
        ResourceLocation entityType = Objects.requireNonNull(
                ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()), "entityType");
        return new RawEntityObservation(
                new TargetHandle(entity.getUUID(), dimensionKey(dimension)),
                new EntityTypeKey(entityType.getNamespace(), entityType.getPath()),
                RelationIdentity.fromLegacyPlayerUid(TeamHelper.getPlayerUID(entity)),
                new ObservationPosition(entity.getX(), entity.getY(), entity.getZ()),
                entity.isAlive());
    }

    public static CurrentTargetRawObservation observeCurrent(Entity target, long observedAtTick) {
        return target == null
                ? CurrentTargetRawObservation.absent(observedAtTick)
                : CurrentTargetRawObservation.observed(observe(target), observedAtTick);
    }
}
