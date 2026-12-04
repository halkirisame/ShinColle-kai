package com.lulan.shincolle.ai.observation;

import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.TargetResolver;
import com.lulan.shincolle.ai.domain.ValidatingTargetResolver;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Resolves loaded, live server entities from stable combat-target handles. */
public final class MinecraftTargetResolver implements TargetResolver<Entity> {

    private final ValidatingTargetResolver<Entity> resolver;

    public MinecraftTargetResolver(ServerLevel level) {
        ServerLevel checkedLevel = Objects.requireNonNull(level, "level");
        ResourceLocation location = checkedLevel.dimension().location();
        DimensionKey dimension = MinecraftEntityObservationAdapter.dimensionKey(location);
        this.resolver = new ValidatingTargetResolver<>(
                dimension,
                uuid -> Optional.ofNullable(checkedLevel.getEntity(uuid)),
                Entity::getUUID,
                entity -> !entity.isRemoved() && entity.isAlive());
    }

    @Override
    public Optional<Entity> resolve(TargetHandle handle) {
        return this.resolver.resolve(handle);
    }

    /**
     * Allocation-free equivalent of {@code new MinecraftTargetResolver(level).resolve(handle).orElse(null)}.
     */
    public static Entity resolveEntity(ServerLevel level, TargetHandle handle) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(handle, "handle");
        DimensionKey levelDim = MinecraftEntityObservationAdapter.dimensionKey(level.dimension().location());
        if (!levelDim.equals(handle.dimension())) {
            return null;
        }
        return resolveEntityInLevel(level, handle.uuid());
    }

    /**
     * Resolves a loaded, live entity in {@code level} whose UUID matches {@code uuid}.
     */
    public static Entity resolveEntityInLevel(ServerLevel level, UUID uuid) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(uuid, "uuid");
        Entity entity = level.getEntity(uuid);
        if (entity == null || !uuid.equals(entity.getUUID()) || entity.isRemoved() || !entity.isAlive()) {
            return null;
        }
        return entity;
    }
}
