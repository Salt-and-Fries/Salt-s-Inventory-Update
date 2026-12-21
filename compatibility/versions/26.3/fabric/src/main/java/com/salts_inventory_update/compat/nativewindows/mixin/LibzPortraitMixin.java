package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Coerce;
/** The portrait arrows poll raw mouse coordinates in tick instead of using the screen event. */
@Pseudo
@Mixin(targets="net.levelz.screen.LevelScreen",remap=false)
public abstract class LibzPortraitMixin {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/client/MouseHandler;xpos()D"),require=0,remap=false)
    private double salts$mouseX(@Coerce Object mouse) {
        return LibzCharacterTabs.portraitMouse(Minecraft.getInstance().mouseHandler.xpos(),true);
    }
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/client/MouseHandler;ypos()D"),require=0,remap=false)
    private double salts$mouseY(@Coerce Object mouse) {
        return LibzCharacterTabs.portraitMouse(Minecraft.getInstance().mouseHandler.ypos(),false);
    }

    // Entity previews use absolute GUI bounds, bypassing the normal GUI pose.
    @ModifyArgs(method="extractRenderState", at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIII)V"), require=0, remap=false)
    private void salts$portrait(Args args) {
        if (!LibzCharacterTabs.hosted(this)) return;
        args.set(1, args.<Float>get(1) * LibzCharacterTabs.portraitScale());
        for (int i = 5; i <= 8; i++) {
            args.set(i, LibzCharacterTabs.portraitPosition(args.get(i), i % 2 == 1));
        }
    }
}
