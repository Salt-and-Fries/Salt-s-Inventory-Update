package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.client.DesktopControlSprites;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.fluids.FluidStack;

/** Restore the Blood Chest's own material around its live machine panel, excluding its armor rail. */
public final class BloodChestWindow extends CyclopsWindow implements DesktopWindowDecoration<AbstractContainerMenu, OrderedFrames> {
    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath("evilcraft", "textures/gui/blood_chest_gui.png");
    private static final ResourceLocation BUTTONS = ResourceLocation.fromNamespaceAndPath("salts_inventory_update", "textures/gui/window_controls.png");

    private BloodChestWindow() {
        super(view -> EvilClient.layout("blood_chest", "machine"));
    }

    public static void install() {
        EvilClient.installInventories(false, BloodChestWindow::new);
    }

    @Override public DesktopWindowDecoration<AbstractContainerMenu, OrderedFrames> decoration(
            DesktopWindowContext<AbstractContainerMenu, OrderedFrames> c) {
        return this;
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, OrderedFrames> c, List<DesktopControlState> controls) {
        int x = c.windowX(), y = c.windowY(), w = c.windowWidth(), h = c.windowHeight();
        // Native body is x=20..195. Stretch only the clean rim and title material,
        // skipping the baked sockets and the player panel below the 80th pixel.
        c.texture(PANEL, x, y, 20, 0, 4, 4, 4, 4, 256, 256);
        c.texture(PANEL, x + 4, y, 24, 0, w - 8, 4, 168, 4, 256, 256);
        c.texture(PANEL, x + w - 4, y, 192, 0, 4, 4, 4, 4, 256, 256);
        c.texture(PANEL, x, y + 4, 20, 4, 4, h - 8, 4, 68, 256, 256);
        c.texture(PANEL, x + 4, y + 4, 24, 4, w - 8, h - 8, 168, 8, 256, 256);
        c.texture(PANEL, x + w - 4, y + 4, 192, 4, 4, h - 8, 4, 68, 256, 256);
        c.texture(PANEL, x, y + h - 4, 20, 162, 4, 4, 4, 4, 256, 256);
        c.texture(PANEL, x + 4, y + h - 4, 24, 162, w - 8, 4, 168, 4, 256, 256);
        c.texture(PANEL, x + w - 4, y + h - 4, 192, 162, 4, 4, 4, 4, 256, 256);

        int right = x + w;
        for (var control : controls) {
            if (control.control() == DesktopWindowControl.RESIZE_GRIP) continue;
            var rect = control.bounds();
            var sprite = DesktopControlSprites.sprite(control);
            c.texture(BUTTONS, rect.x(), rect.y(), sprite.sourceX(), sprite.sourceY(), 11, 11, 11, 11, 132, 33);
            right = Math.min(right, rect.x());
        }
        int space = Math.max(0, right - x - 12);
        String name = c.originalTitle().getString();
        if (c.fontWidth(name) > space) name = c.trimToWidth(name, Math.max(0, space - c.fontWidth("..."))) + "...";
        c.text(name, x + 6, y + 5, 0xFFFFEDED, true);
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, OrderedFrames> c, int x, int y) {
        if (!(c instanceof DesktopNativeContext<?, ?> nativeContext)) return false;
        var p = nativeContext.nativeSourceAt(x, y).orElse(null);
        // setTank(16, 58, ..., 63, 72) uses the lower-left as its origin.
        if (p == null || p.x() < 63 || p.x() >= 79 || p.y() < 14 || p.y() >= 72) return false;
        FluidStack fluid = (FluidStack) ForeignMenuAccess.invoke(c.model(), "getFluidStack");
        int capacity = (int) ForeignMenuAccess.invoke(c.model(), "getFluidCapacity");
        Component name = fluid.isEmpty() ? Component.translatable("fluid_type.evilcraft.blood") : fluid.getHoverName();
        c.tooltip(List.of(name, Component.literal(fluid.getAmount() + " / " + capacity + " mB")), x, y);
        return true;
    }
}
