package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** A native fallback's menu was closed by RFTools. Remember that provenance
 * on the actual tile, without holding a player or surviving tile replacement. */
@Pseudo
@Mixin(targets = {
        "mcjty.rftoolsbuilder.modules.builder.blocks.BuilderTileEntity",
        "mcjty.rftoolsbuilder.modules.scanner.blocks.ComposerTileEntity"
}, remap = false)
abstract class McJtyNativeCardMixin implements McJtyMenus.NativeShape {
    @Unique private Set<AbstractContainerMenu> siu$nativeEditors;

    @Override public boolean siu$nativeShape(AbstractContainerMenu owner, McJtyMenus.ShapeStep step) {
        if (step == McJtyMenus.ShapeStep.ENTER) {
            if (siu$nativeEditors == null) siu$nativeEditors = Collections.newSetFromMap(new WeakHashMap<>());
            siu$nativeEditors.add(owner);
            return true;
        }
        if (siu$nativeEditors == null) return false;
        return step == McJtyMenus.ShapeStep.RETURN ? siu$nativeEditors.remove(owner) : siu$nativeEditors.contains(owner);
    }
}

