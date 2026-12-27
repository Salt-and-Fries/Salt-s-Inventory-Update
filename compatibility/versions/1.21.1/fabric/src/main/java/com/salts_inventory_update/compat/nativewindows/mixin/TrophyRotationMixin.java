package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.TrophyPreview;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The 1.21.1 editor also previews three axes and a player or Pokémon pose. */
@Pseudo
@Mixin(targets = "cy.jdkdigital.trophymanager.common.blockentity.TrophyBlockEntity", remap = false)
abstract class TrophyRotationMixin implements TrophyPreview.Rotation {
    @Shadow public float rotX;
    @Shadow public float rotY;
    @Shadow public float rotZ;
    @Shadow public CompoundTag entity;

    @Override public Runnable siu$undoTrophyRotation() {
        float x = rotX, y = rotY, z = rotZ;
        CompoundTag data = entity;
        Tag pose = data == null ? null : data.get("Pose");
        Tag type = data == null ? null : data.get("PoseType");
        return () -> {
            rotX = x;
            rotY = y;
            rotZ = z;
            if (data != null && data == entity) {
                siu$restorePose("Pose", pose);
                siu$restorePose("PoseType", type);
            }
        };
    }

    @Unique private void siu$restorePose(String key, Tag value) {
        if (value == null) entity.remove(key);
        else entity.put(key, value);
    }
}
