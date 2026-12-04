package com.lulan.shincolle.ai.observation;

import com.lulan.shincolle.ai.diag.TickStallProbe;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.RawEntityObservation;
import com.lulan.shincolle.ai.domain.SearchBounds;
import com.lulan.shincolle.ai.domain.SpatialCandidateProfiler;
import com.lulan.shincolle.ai.domain.SpatialCandidateProvider;
import com.lulan.shincolle.ai.domain.SpatialQuery;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Server-side Minecraft implementation of the combat-target spatial query boundary. */
public final class MinecraftSpatialCandidateProvider implements SpatialCandidateProvider {

    private final ServerLevel level;
    private final DimensionKey dimension;
    private final SpatialCandidateProfiler profiler;

    public MinecraftSpatialCandidateProvider(ServerLevel level) {
        this(level, SpatialCandidateProfiler.NONE);
    }

    public MinecraftSpatialCandidateProvider(ServerLevel level, SpatialCandidateProfiler profiler) {
        this.level = Objects.requireNonNull(level, "level");
        ResourceLocation location = level.dimension().location();
        this.dimension = MinecraftEntityObservationAdapter.dimensionKey(location);
        this.profiler = Objects.requireNonNull(profiler, "profiler");
    }

    /** Returns live candidate entities matching the spatial query without wrapping each into a raw observation. */
    public List<Entity> queryEntities(SpatialQuery query) {
        Objects.requireNonNull(query, "query");
        if (!this.dimension.equals(query.source().dimension())) {
            throw new IllegalArgumentException("Spatial query source dimension does not match provider level");
        }
        SearchBounds searched = query.bounds();
        AABB bounds = new AABB(
                searched.minX(), searched.minY(), searched.minZ(),
                searched.maxX(), searched.maxY(), searched.maxZ());
        boolean probing = TickStallProbe.isEnabled();
        long probeStart = probing ? TickStallProbe.spatialQueryBegin() : 0L;
        List<Entity> entities = this.level.getEntities((Entity) null, bounds, entity ->
                !query.source().uuid().equals(entity.getUUID())
                        && !entity.isSpectator()
                        && !entity.isRemoved()
                        && entity.isAlive());
        if (probing) {
            TickStallProbe.spatialQueryEnd(query.source().uuid(), probeStart, entities.size());
        }
        this.profiler.recordQuery(entities.size());
        return entities;
    }

    @Override
    public List<RawEntityObservation> query(SpatialQuery query) {
        List<Entity> entities = queryEntities(query);
        List<RawEntityObservation> observations = new ArrayList<>(entities.size());
        for (int i = 0, n = entities.size(); i < n; i++) {
            observations.add(MinecraftEntityObservationAdapter.observe(entities.get(i)));
        }
        return List.copyOf(observations);
    }
}
