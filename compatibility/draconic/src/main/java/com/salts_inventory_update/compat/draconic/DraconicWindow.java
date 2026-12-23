package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataOutput;
import codechicken.lib.gui.modular.ModularGuiContainer;
import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.elements.GuiTextField;
import codechicken.lib.gui.modular.lib.GuiRender;
import codechicken.lib.gui.modular.lib.container.ContainerGuiProvider;
import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedEnum;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import io.netty.buffer.Unpooled;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The original provider still builds, measures, paints and operates every
 * component. SIU owns the frame, slot contents and shared cursor. */
public final class DraconicWindow<T extends DETileMenu<?>> extends ModularGuiContainer<T> implements DesktopNativeTextInput {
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
    }

    public double pointerX() { return pointerX; }
    public double pointerY() { return pointerY; }

    @Override public void render(GuiGraphics graphics, int x, int y, float tick) {
        pointerX = x;
        pointerY = y;
        var render = new PanelRender(graphics);
        graphics.pose().pushPose();
        try {
            getModularGui().render(render, tick);
            getModularGui().renderOverlay(render, tick);
        } finally {
            graphics.pose().popPose();
        }
    }

    /**
     * CCL normally clips against the full window's GL viewport. A capture
     * uses a smaller render target. Keep CCL's native drawing and route its
     * nested list/text clips through the supplied GuiGraphics scissor stack.
     */
    private static final class PanelRender extends GuiRender {
        private final GuiGraphics graphics;

        PanelRender(GuiGraphics graphics) {
            super(net.minecraft.client.Minecraft.getInstance(), graphics.pose(), graphics.bufferSource());
            this.graphics = graphics;
        }

        @Override public void pushScissorRect(double x, double y, double width, double height) {
            pushScissor(x, y, x + Math.max(0, width), y + Math.max(0, height));
        }

        @Override public void pushScissor(double left, double top, double right, double bottom) {
            graphics.enableScissor((int) Math.floor(left), (int) Math.floor(top),
                    (int) Math.ceil(right), (int) Math.ceil(bottom));
        }

        @Override public void popScissor() { graphics.disableScissor(); }

        // Native widgets draw their text directly into the panel unless
        // deferred through the same capture layer as ordinary menu tips.
        @Override public void componentTooltip(List<? extends FormattedText> lines, double x, double y,
                                                int top, int bottom, int edgeTop, int edgeBottom, ItemStack stack) {
            graphics.renderComponentTooltip(font(), lines, (int) x, (int) y, stack);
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
        // CCL normally refreshes this on the next tick, which can still
        // refer to the previous desktop window during a fast click.
        var root = getModularGui().getDirectRoot();
        root.updateMouseOver(x, y, false);
        // GuiScrolling checks its own cached hover in blockMouseOver(child),
        // but CCL visits children before their parent. On entry the first pass
        // updates the viewport, the second resolves the clipped list buttons.
        if (getMenu() instanceof DisenchanterMenu) root.updateMouseOver(x, y, false);
        return withOwner(() -> release ? getModularGui().mouseReleased(x, y, button) : getModularGui().mouseClicked(x, y, button));
    }

    public void recipeTransfer(Runnable action) {
        if (getMenu() instanceof FusionCraftingCoreMenu) withOwner(() -> {
            action.run();
            return true;
        });
    }

    private boolean withOwner(BooleanSupplier action) {
        var previous = ACTIVE.get();
        ACTIVE.set(this);
        try {
            return action.getAsBoolean();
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

    @Override public boolean desktopNativeTextInputFocused() {
        return getMenu() instanceof FlowGateMenu && focused(getModularGui().getRoot());
    }

    private static boolean focused(GuiElement<?> parent) {
        if (parent instanceof GuiTextField edit) return edit.isFocused();
        for (var child : parent.getChildren()) if (child.isEnabled() && focused(child)) return true;
        return false;
    }

    public static boolean transfer(ResourceLocation recipe, boolean maximum) {
        var owner = ACTIVE.get();
        if (owner == null || !(owner.getMenu() instanceof FusionCraftingCoreMenu)) return false;
        var id = recipe.toString().getBytes(StandardCharsets.UTF_8);
        DesktopClientApi.routeNativePayload(owner, DraconicMachines.TRANSFER,
                ByteBuffer.allocate(1 + id.length).put((byte) (maximum ? 1 : 0)).put(id).array());
        return true;
    }

    public static boolean tileAction(Object tile, Consumer<MCDataOutput> write, int action) {
        var owner = ACTIVE.get();
        if (owner == null || owner.getMenu().tile != tile) return false;
        var menu = owner.getMenu();
        if (menu instanceof FusionCraftingCoreMenu && action == 0) {
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.CRAFT, new byte[0]);
            return true;
        }
        boolean extract = menu instanceof DisenchanterMenu && action == 1;
        boolean gate = menu instanceof FlowGateMenu && (action == 0 || action == 1);
        if (!extract && !gate) return false;
        var buffer = Unpooled.buffer();
        try {
            var request = DraconicVersion.request(buffer, menu.player);
            write.accept(request);
            if (gate) {
                String number = request.readString();
                if (!number.isEmpty()) {
                    long limit;
                    try {
                        limit = Long.parseLong(number);
                    } catch (NumberFormatException invalidRate) {
                        // The native gate leaves its old rate unchanged on invalid or overflowing input.
                        return true;
                    }
                    if (limit >= 0) DesktopClientApi.routeNativePayload(owner, DraconicMachines.FLOW,
                            ByteBuffer.allocate(1 + Long.BYTES).put((byte) action).putLong(limit).array());
                }
            } else {
                var key = DraconicVersion.readEnchant(request);
                DesktopClientApi.routeNativePayload(owner, DraconicMachines.EXTRACT,
                        key.getBytes(StandardCharsets.UTF_8));
            }
        } finally {
            buffer.release();
        }
        return true;
    }
}
