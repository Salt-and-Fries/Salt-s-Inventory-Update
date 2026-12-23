package com.salts_inventory_update.compat.neural.mixin;

import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {"dev.shadowsoffire.hostilenetworks.gui.DeepLearnerContainer",
        "dev.shadowsoffire.hostilenetworks.gui.DeepLearnerMenu"}, remap = false)
public interface DeepLearnerNotifier {
    @Accessor(value = "notifyCallback", remap = false) Consumer<Integer> siu$modelListener();
}
