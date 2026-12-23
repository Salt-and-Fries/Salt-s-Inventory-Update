package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.gui.modular.ModularGuiContainer;
import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.elements.GuiText;
import codechicken.lib.gui.modular.lib.GuiRender;
import codechicken.lib.gui.modular.lib.container.ContainerGuiProvider;
import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedEnum;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The original provider still builds, measures, paints and operates every
 * component. SIU owns the frame, slot contents and shared cursor. */
public final class DraconicWindow<T extends DETileMenu<?>> extends ModularGuiContainer<T> {
    private static final ThreadLocal<DraconicWindow<?>> ACTIVE = new ThreadLocal<>();
    private double pointerX = -10000;
    private double pointerY = -10000;

    DraconicWindow(T menu, Inventory player, Component title, ContainerGuiProvider<T> provider) {
        super(menu, player, provider);
        getModularGui().setGuiTitle(title);
        getModularGui().renderScreenBackground(false);
    }

    @Override protected void init() {
        var title = getModularGui().getGuiTitle();
        getModularGui().setGuiTitle(Component.empty());
        try {
            super.init();
        } finally {
            getModularGui().setGuiTitle(title);
        }
        var root = getModularGui().getRoot();
        leftPos = (int) root.xMin();
        topPos = (int) root.yMin();
        imageWidth = (int) root.xSize();
        imageHeight = (int) root.ySize();
        hideInventoryLabel(root);
    }

    private static void hideInventoryLabel(GuiElement<?> owner) {
        for (var child : owner.getChildren()) {
            if (child instanceof GuiText text && text.getText() != null
                    && text.getText().getContents() instanceof TranslatableContents key
                    && key.getKey().equals("gui_tkt.brandonscore.your_inventory")) {
                text.setEnabled(false);
            } else hideInventoryLabel(child);
        }
    }

    public double pointerX() { return pointerX; }
    public double pointerY() { return pointerY; }

    @Override public void render(GuiGraphics graphics, int x, int y, float tick) {
        pointerX = x;
        pointerY = y;
        var render = GuiRender.convert(graphics);
        graphics.pose().pushPose();
        try {
            getModularGui().render(render, tick);
            getModularGui().renderOverlay(render, tick);
        } finally {
            graphics.pose().popPose();
        }
    }

    @Override public void renderSlot(GuiRender graphics, Slot slot) {
        // GuiSlots has already painted the backing art and empty-slot icon.
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        // The root has a three-pixel desktop drag handle of its own.
        return y >= topPos + 3 && input(x, y, button, false);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return input(x, y, button, true);
    }

    private boolean input(double x, double y, int button, boolean release) {
        pointerX = x;
        pointerY = y;
        var previous = ACTIVE.get();
        ACTIVE.set(this);
        try {
            return release ? getModularGui().mouseReleased(x, y, button) : getModularGui().mouseClicked(x, y, button);
        } finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
    }

    public static boolean control(Object manager, IManagedData field) {
        var owner = ACTIVE.get();
        if (owner == null || owner.getMenu().tile.getDataManager() != manager) return false;
        if (!DraconicMachines.allowed(owner.getMenu(), field)) return true;
        int value;
        if (field instanceof ManagedEnum<?> mode) value = mode.get().ordinal();
        else if (field instanceof ManagedBool flag) value = flag.get() ? 1 : 0;
        else return true;
        DesktopClientApi.routeNativePayload(owner, DraconicMachines.CONTROL, new byte[]{(byte) field.getIndex(), (byte) value});
        return true;
    }

    public static boolean extract(Object tile, Consumer<MCDataOutput> write, int action) {
        var owner = ACTIVE.get();
        if (owner == null || !(owner.getMenu() instanceof DisenchanterMenu menu)
                || menu.tile != tile || action != 1) return false;
        var buffer = Unpooled.buffer();
        try {
            var request = new MCDataByteBuf(buffer, menu.player.registryAccess());
            write.accept(request);
            var key = request.readResourceLocation();
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.EXTRACT,
                    key.toString().getBytes(StandardCharsets.UTF_8));
        } finally {
            buffer.release();
        }
        return true;
    }
}
