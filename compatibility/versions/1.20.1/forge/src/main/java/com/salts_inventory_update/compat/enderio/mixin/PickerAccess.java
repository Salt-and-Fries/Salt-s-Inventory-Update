package com.salts_inventory_update.compat.enderio.mixin;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.enderio.core.client.gui.widgets.EnumIconWidget", remap = false)
public interface PickerAccess {
    @Accessor("icons") Map<?, ? extends AbstractWidget> siu$icons();
    @Accessor("setter") Consumer<Enum<?>> siu$setter();
    @Invoker("selectNext") void siu$cycle(boolean forward);
}
