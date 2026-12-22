package com.salts_inventory_update.compat.enderio.mixin;

import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.enderio.core.client.gui.widgets.BaseEnumPickerWidget", remap = false)
public interface PickerAccess {
    @Accessor("icons") Map<?, ? extends AbstractWidget> siu$icons();
    @Accessor("shouldAdvanceOnPress") boolean siu$advances();
    @Invoker("selectNext") void siu$cycle(boolean forward);
    @Invoker("setValue") void siu$choose(Enum<?> value);
}
