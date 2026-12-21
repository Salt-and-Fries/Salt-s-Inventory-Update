package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Coerce;
/** The portrait arrows poll raw mouse coordinates in tick instead of using the screen event. */
@Pseudo
@Mixin(targets="net.levelz.screen.LevelScreen",remap=false)
public abstract class LibzPortraitMixin {
    @Redirect(method="method_25393",at=@At(value="INVOKE",target="Lnet/minecraft/class_312;method_1603()D"),require=0,remap=false)
    private double salts$mouseX(@Coerce Object mouse) {
        return LibzCharacterTabs.portraitMouse(Minecraft.getInstance().mouseHandler.xpos(),true);
    }
    @Redirect(method="method_25393",at=@At(value="INVOKE",target="Lnet/minecraft/class_312;method_1604()D"),require=0,remap=false)
    private double salts$mouseY(@Coerce Object mouse) {
        return LibzCharacterTabs.portraitMouse(Minecraft.getInstance().mouseHandler.ypos(),false);
    }
}
