package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.gui.modular.elements.GuiElement;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** CCL does not publish new children via getChildren() until the first
 * render. Read their construction order without forcing a tick or draw. */
@Pseudo
@Mixin(targets = "codechicken.lib.gui.modular.elements.GuiElement", remap = false)
public interface DraconicChildren {
    @Accessor("addedQueue")
    List<GuiElement<?>> siu$queuedChildren();
}
