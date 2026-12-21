package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Coerce;
/** This Fabric-only upstream screen positions its portrait using the full Window instead of its own size. */
@Pseudo
@Mixin(targets="net.levelz.screen.SkillScreen",remap=false)
public abstract class LibzSkillViewportMixin {
    @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/class_1041;method_4486()I"),remap=false)
    private int salts$pageWidth(@Coerce Object window) {
        return LibzCharacterTabs.pageWidth(Minecraft.getInstance().getWindow().getGuiScaledWidth());
    }
    @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/class_1041;method_4502()I"),remap=false)
    private int salts$pageHeight(@Coerce Object window) {
        return LibzCharacterTabs.pageHeight(Minecraft.getInstance().getWindow().getGuiScaledHeight());
    }
}
