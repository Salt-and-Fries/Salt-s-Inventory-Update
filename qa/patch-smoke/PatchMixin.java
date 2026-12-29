package siu.qa;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class PatchMixin {
    @Unique private int siu$frames;
    @Unique private int siu$loadingTicks;

    @Inject(method = "tick", at = @At("TAIL"))
    private void siu$observe(CallbackInfo callback) throws ClassNotFoundException {
        var client = Minecraft.getInstance();
        if (client.gui.overlay() == null && client.gui.screen() instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen onboarding) {
            onboarding.onClose();
            return;
        }
        if (client.gui.overlay() != null || !(client.gui.screen() instanceof TitleScreen)) {
            if (++siu$loadingTicks > 2400)
                throw new IllegalStateException("Startup stalled on " + client.gui.screen() + " with " + client.gui.overlay());
            return;
        }
        if (++siu$frames != 30) return;
        var loader = getClass().getClassLoader();
        for (String name : new String[]{
            "com.salts_inventory_update.client.InventoryDesktopScreen",
            "com.salts_inventory_update.compat.CompatibilityBootstrap",
            "com.salts_inventory_update.controlify.RadialInventoryScreen",
            "com.salts_inventory_update.controlify.WorkspaceSearchKeyboard",
            "net.minecraft.client.gui.screens.inventory.InventoryScreen",
            "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen",
            "net.minecraft.client.gui.screens.recipebook.RecipeBookComponent",
            "net.minecraft.client.gui.screens.recipebook.RecipeBookPage",
            "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent",
            "dev.isxander.controlify.impl.gui.keyboard.KeyboardOverlayScreen",
            "dev.isxander.controlify.impl.ingame.InGameInputHandler",
            "dev.isxander.controlify.impl.screenop.VirtualMouseState"
        }) {
            Class<?> linked = Class.forName(name, false, loader);
            linked.getDeclaredMethods();
            if (name.startsWith("com.salts_inventory_update.")) {
                System.out.println("SIU_PATCH_LOADED " + name + " from " + linked.getProtectionDomain().getCodeSource().getLocation());
            }
        }
        System.out.println("SIU_PATCH_READY " + net.minecraft.SharedConstants.getCurrentVersion().name());
        client.stop();
    }
}
