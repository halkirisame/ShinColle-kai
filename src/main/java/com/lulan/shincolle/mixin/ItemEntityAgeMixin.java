package com.lulan.shincolle.mixin;

import com.lulan.shincolle.item.HostileEggLifetime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
abstract class ItemEntityAgeMixin {
    @Unique
    private static final String shincolle$longHostileEggAge = "shincolle_kai:long_hostile_egg_age";

    @Shadow
    private int age;

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void shincolle$saveLongEggAge(CompoundTag tag, CallbackInfo callback) {
        if (age > Short.MAX_VALUE
                && tag.getCompound("ForgeData").getBoolean(HostileEggLifetime.MANAGED_LIFETIME_MARKER)) {
            tag.putShort("Age", Short.MAX_VALUE);
            tag.putInt(shincolle$longHostileEggAge, age);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void shincolle$loadLongEggAge(CompoundTag tag, CallbackInfo callback) {
        if (tag.contains(shincolle$longHostileEggAge, Tag.TAG_INT)
                && tag.getCompound("ForgeData").getBoolean(HostileEggLifetime.MANAGED_LIFETIME_MARKER)) {
            age = Math.max(age, tag.getInt(shincolle$longHostileEggAge));
        }
    }

    @Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
    private void shincolle$keepDistinctEggLifetimes(ItemEntity other, CallbackInfo callback) {
        ItemEntity self = (ItemEntity) (Object) this;
        // Vanilla only retains the winning entity's lifespan when merging stacks.
        if (self.lifespan != other.lifespan && self.getItem().is(other.getItem().getItem())
                && (self.getPersistentData().getBoolean(HostileEggLifetime.MANAGED_LIFETIME_MARKER)
                    || other.getPersistentData().getBoolean(HostileEggLifetime.MANAGED_LIFETIME_MARKER))) {
            callback.cancel();
        }
    }
}
