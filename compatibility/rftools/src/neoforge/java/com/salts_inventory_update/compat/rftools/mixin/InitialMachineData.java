package com.salts_inventory_update.compat.rftools.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * These four RFTools serializers read a lazy attachment. Creating it while
 * ChunkHolder flushes the first update queues another change for the same
 * section, which can leave later placements invisible to tracking clients.
 * Read the publisher's default while there is no level to reschedule.
 * Saved attachments and item components are applied after construction.
 */
final class InitialMachineData {
    private InitialMachineData() {}

    @Pseudo
    @Mixin(targets = "mcjty.rftoolsbuilder.modules.shield.blocks.ShieldProjectorTileEntity", remap = false)
    static abstract class Shield {
        @Shadow public abstract int getShieldColor();

        @Inject(method = "<init>", at = @At("RETURN"))
        private void siu$createAttachment(CallbackInfo info) {
            getShieldColor();
        }
    }

    @Pseudo
    @Mixin(targets = "mcjty.rftoolsutility.modules.logic.blocks.InvCheckerTileEntity", remap = false)
    static abstract class Checker {
        @Shadow public abstract int getAmount();

        @Inject(method = "<init>", at = @At("RETURN"))
        private void siu$createAttachment(CallbackInfo info) {
            getAmount();
        }
    }

    @Pseudo
    @Mixin(targets = "mcjty.rftoolsutility.modules.screen.blocks.ScreenTileEntity", remap = false)
    static abstract class Display {
        @Shadow public abstract int getColor();

        @Inject(method = "<init>", at = @At("RETURN"))
        private void siu$createAttachment(CallbackInfo info) {
            getColor();
        }
    }

    @Pseudo
    @Mixin(targets = "mcjty.rftoolsutility.modules.teleporter.blocks.MatterTransmitterTileEntity", remap = false)
    static abstract class Transmitter {
        @Shadow public abstract String getName();

        @Inject(method = "<init>", at = @At("RETURN"))
        private void siu$createAttachment(CallbackInfo info) {
            getName();
        }
    }
}
