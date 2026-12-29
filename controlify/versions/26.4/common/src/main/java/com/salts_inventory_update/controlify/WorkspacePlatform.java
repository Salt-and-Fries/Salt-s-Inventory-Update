package com.salts_inventory_update.controlify;

import com.salts_inventory_update.controlify.input.WorkspaceInputState;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Typed access to the Minecraft and Controlify calls that differ between releases. */
public final class WorkspacePlatform {
    private WorkspacePlatform() { }

    public static Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    static void setScreen(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    public static float threshold(Controller controller) {
        return ((ControllerImpl) controller).input().settings().buttonActivationThreshold;
    }

    public static boolean justPressed(WorkspaceInputState current, WorkspaceInputState previous,
                                      net.minecraft.resources.Identifier button) {
        return current.isButtonDown(button) && !previous.isButtonDown(button);
    }

    static boolean acceptsOutput(Slot slot, ItemStack output) {
        return slot.isActive() && !slot.isFake() && slot.mayPlace(output);
    }

    static boolean matchesOutput(ItemStack stack, ItemStack output) {
        return ItemStack.isSameItemSameComponents(stack, output);
    }

    public static void renderGameplayTransition(GuiGraphicsExtractor graphics, float partialTick) {
        if (!SaltsControlifyClient.tuckedWindowsAvailable()) return;
        var client = SaltsControlifyClient.instance();
        client.renderTuckedPreview(screen -> screen.renderWorkspace(graphics, Integer.MIN_VALUE, Integer.MIN_VALUE, partialTick));
        TuckedWindowTabs.render(graphics, client.windows(), client.desktop());
    }
}
