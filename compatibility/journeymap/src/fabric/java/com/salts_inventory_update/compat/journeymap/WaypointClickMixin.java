package com.salts_inventory_update.compat.journeymap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Older Fabric clients queue a key press on only one of JourneyMap's two B bindings.
 * Its in-world loop ignores GUI-only keys, while the fullscreen map handles raw input. */
@Pseudo
@Mixin(targets = "journeymap.client.event.handlers.KeybindingHandler", remap = false)
abstract class WaypointClickMixin {
    @Unique private KeyMapping siu$fullscreenWaypoint;

    @WrapOperation(method = "consume()Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z", remap = true))
    private boolean siu$waypointClick(KeyMapping binding, Operation<Boolean> original) {
        if (original.call(binding)) return true;
        if (!binding.getName().equals("key.journeymap.create_waypoint") || binding.isUnbound()) return false;
        var client = Minecraft.getInstance();
        if (client.screen != null || client.player == null) return false;
        if (siu$fullscreenWaypoint == null) {
            for (var key : client.options.keyMappings) {
                if (key.getName().equals("key.journeymap.fullscreen_create_waypoint")) {
                    siu$fullscreenWaypoint = key;
                    break;
                }
            }
        }
        return siu$fullscreenWaypoint != null && binding.same(siu$fullscreenWaypoint)
                && siu$fullscreenWaypoint.consumeClick();
    }
}
