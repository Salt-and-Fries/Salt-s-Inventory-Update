package com.salts_inventory_update.controlify;

import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.InputComponent;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Typed access to the Minecraft and Controlify calls that differ between releases. */
public final class WorkspacePlatform {
    private WorkspacePlatform() { }

    public static ResourceLocation id(String path) {
        ResourceLocation id = ResourceLocation.tryBuild("salts_inventory_controlify", path);
        if (id == null) throw new ResourceLocationException("Invalid Controlify resource path: " + path);
        return id;
    }

    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    static void setScreen(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    public static float threshold(InputComponent input) {
        return input.config().config().buttonActivationThreshold;
    }

    public static boolean mixedInput(InputComponent input) {
        return input.config().config().mixedInput;
    }

    public static boolean justPressed(ControllerStateView current, ControllerStateView previous,
                                      ResourceLocation button) {
        return current.isButtonDown(button) && !previous.isButtonDown(button);
    }

    static boolean acceptsOutput(Slot slot, ItemStack output) {
        return slot.isActive() && slot.mayPlace(output);
    }

    static boolean matchesOutput(ItemStack stack, ItemStack output) {
        return ItemStack.isSameItemSameTags(stack, output);
    }

    public static void renderGameplayTransition(GuiGraphicsExtractor graphics, float partialTick) {
        if (!SaltsControlifyClient.tuckedWindowsAvailable()) return;
        var client = SaltsControlifyClient.instance();
        client.renderTuckedPreview(screen -> screen.renderWorkspace(graphics, Integer.MIN_VALUE, Integer.MIN_VALUE, partialTick));
        TuckedWindowTabs.render(graphics, client.windows(), client.desktop());
    }
}
