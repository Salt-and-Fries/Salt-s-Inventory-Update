package siu.qa;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.inventory.MenuType;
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
    private void siu$observe(CallbackInfo callback) throws ReflectiveOperationException {
        var client = Minecraft.getInstance();
        var current = client.gui.screen();
        if (client.gui.overlay() == null && current != null &&
                current.getClass().getName().equals("net.neoforged.neoforge.client.gui.LoadingErrorScreen")) {
            siu$continueLogoNotices(current);
            return;
        }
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
        // A title screen alone doesn't tell us if frozen menu registries still dispatch to SIU.
        var lookup = MenuScreens.class.getDeclaredMethod("getConstructor", MenuType.class);
        lookup.setAccessible(true);
        var nativeLookup = Class.forName("com.salts_inventory_update.client.InventoryDesktopScreen", false, loader)
                .getMethod("nativeContainerConstructor", MenuType.class);
        for (MenuType<?> menu : new MenuType<?>[]{MenuType.GENERIC_9x3, MenuType.CRAFTING}) {
            var desktop = lookup.invoke(null, menu);
            var original = nativeLookup.invoke(null, menu);
            if (original == null || desktop == null || original == desktop
                    || !desktop.getClass().getName().startsWith("com.salts_inventory_update."))
                throw new IllegalStateException("Missing SIU or native constructor for " + menu);
        }
        System.out.println("SIU_PATCH_ROUTES chest and crafting");
        System.out.println("SIU_PATCH_READY " + net.minecraft.SharedConstants.getCurrentVersion().name());
        client.stop();
    }

    @Unique
    private static void siu$continueLogoNotices(Screen current) throws ReflectiveOperationException {
        // This screen also displays real load failures. Only acknowledge the known
        // logoFile notices from the pinned Controlify and YACL releases.
        var errors = current.getClass().getDeclaredField("modLoadErrors");
        var warnings = current.getClass().getDeclaredField("modLoadWarnings");
        errors.setAccessible(true);
        warnings.setAccessible(true);
        var failures = (java.util.List<?>) errors.get(current);
        var notices = (java.util.List<?>) warnings.get(current);
        if (!failures.isEmpty() || notices.isEmpty())
            throw new IllegalStateException("NeoForge loading errors: " + failures);
        for (var notice : notices) {
            var text = notice.getClass().getDeclaredMethod("text");
            text.setAccessible(true);
            var message = ((Component) text.invoke(notice)).getString();
            if (!message.contains("logoFile") || !(message.contains("controlify") || message.contains("yet_another_config_lib_v3")))
                throw new IllegalStateException("Unexpected NeoForge warning: " + message);
            System.out.println("SIU_PATCH_UPSTREAM_NOTICE " + message);
        }
        var proceed = Component.translatable("fml.button.continue.launch").getString();
        for (var child : current.children()) {
            if (child instanceof Button button && button.isVisible() && button.active
                    && button.getMessage().getString().equals(proceed)) {
                button.onPress(new KeyEvent(257, 0, 0, false));
                return;
            }
        }
        throw new IllegalStateException("No active Continue button for NeoForge notices");
    }
}
