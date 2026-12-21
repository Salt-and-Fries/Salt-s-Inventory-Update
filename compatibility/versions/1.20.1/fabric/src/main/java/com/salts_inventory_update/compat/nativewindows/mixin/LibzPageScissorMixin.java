package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
/** 1.20.1 native scroll widgets submit GUI-absolute clips even when their draw pose is translated. */
@Mixin(GuiGraphics.class)
public abstract class LibzPageScissorMixin {
    @ModifyVariable(method="enableScissor",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private int salts$pageLeft(int value){return LibzCharacterTabs.clipX(value,false);}
    @ModifyVariable(method="enableScissor",at=@At("HEAD"),argsOnly=true,ordinal=1)
    private int salts$pageTop(int value){return LibzCharacterTabs.clipY(value,false);}
    @ModifyVariable(method="enableScissor",at=@At("HEAD"),argsOnly=true,ordinal=2)
    private int salts$pageRight(int value){return LibzCharacterTabs.clipX(value,true);}
    @ModifyVariable(method="enableScissor",at=@At("HEAD"),argsOnly=true,ordinal=3)
    private int salts$pageBottom(int value){return LibzCharacterTabs.clipY(value,true);}
}
