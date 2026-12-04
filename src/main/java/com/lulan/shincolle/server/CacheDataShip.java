package com.lulan.shincolle.server;

import com.lulan.shincolle.item.ShipSpawnEgg;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Cache data for ship UID → entity mapping.
 * <p>
 * Saved to disk via ShinWorldData for ship backup/recovery.
 * Used for commands, dupe checking, and radar.
 */
public class CacheDataShip {

    public int entityID;
    public ResourceKey<Level> dimension;
    public int classID;
    public boolean isDead;
    public boolean gone;
    /** True when the recorded position was taken at a chunk-unload or server-save boundary. */
    public boolean posVerified;
    public int posX;
    public int posY;
    public int posZ;
    public CompoundTag entityNBT;
    public boolean sunk;
    public ResourceKey<Level> sunkDimension;
    public int sunkX;
    public int sunkY;
    public int sunkZ;

    public CacheDataShip(int eid, ResourceKey<Level> dimension, int cid, boolean isDead,
                         double posX, double posY, double posZ, CompoundTag nbt) {
        this(eid, dimension, cid, isDead, posX, posY, posZ, nbt, false, null, 0, 0, 0);
    }

    public CacheDataShip(int eid, ResourceKey<Level> dimension, int cid, boolean isDead,
                         double posX, double posY, double posZ, CompoundTag nbt,
                         boolean sunk, ResourceKey<Level> sunkDimension,
                         int sunkX, int sunkY, int sunkZ) {
        this.entityID = eid;
        this.dimension = dimension;
        this.classID = cid;
        this.isDead = isDead;
        this.posX = Mth.floor(posX);
        this.posY = Mth.floor(posY);
        this.posZ = Mth.floor(posZ);
        this.entityNBT = nbt;
        this.sunk = sunk;
        this.sunkDimension = sunkDimension;
        this.sunkX = sunkX;
        this.sunkY = sunkY;
        this.sunkZ = sunkZ;
    }

    public void setSunkLocation(ResourceKey<Level> dimension, int x, int y, int z) {
        this.sunk = true;
        this.sunkDimension = dimension;
        this.sunkX = x;
        this.sunkY = y;
        this.sunkZ = z;
    }

    public void clearSunkLocation() {
        this.sunk = false;
        this.sunkDimension = null;
        this.sunkX = 0;
        this.sunkY = 0;
        this.sunkZ = 0;
    }

    public Component savedName() {
        if (this.entityNBT != null && this.entityNBT.contains("CustomName", Tag.TAG_STRING)) {
            String name = this.entityNBT.getString("CustomName");
            if (!name.isEmpty()) {
                try {
                    Component customName = Component.Serializer.fromJson(name);
                    if (customName != null) {
                        return customName;
                    }
                } catch (RuntimeException ignored) {
                    // A malformed cached custom name falls back to the ship type.
                }
            }
        }
        EntityType<?> type = ShipSpawnEgg.getEntityTypeForClass(this.classID);
        return type != null ? Component.translatable(type.getDescriptionId())
                : Component.translatable("item.shincolle_kai.ship_spawn_egg");
    }
}
