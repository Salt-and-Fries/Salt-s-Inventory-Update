package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataOutput;
import codechicken.lib.gui.modular.ModularGuiContainer;
import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.elements.GuiSlots;
import codechicken.lib.gui.modular.elements.GuiTextField;
import codechicken.lib.gui.modular.lib.GuiRender;
import codechicken.lib.gui.modular.lib.container.ContainerGuiProvider;
import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedByte;
import com.brandon3055.brandonscore.lib.datamanager.ManagedEnum;
import com.brandon3055.brandonscore.lib.datamanager.ManagedInt;
import com.brandon3055.brandonscore.lib.datamanager.ManagedString;
import com.brandon3055.brandonscore.lib.entityfilter.FilterBase;
import com.brandon3055.brandonscore.lib.entityfilter.FilterType;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.EnergyCoreMenu;
import com.brandon3055.draconicevolution.inventory.EntityDetectorMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.GrinderMenu;
import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.draconic.mixin.DraconicChildren;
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
import org.jspecify.annotations.Nullable;

/** The original provider still builds, measures, paints and operates every
 * component. SIU owns the frame, slot contents and shared cursor. */
public class DraconicWindow<T extends DETileMenu<?>> extends ModularGuiContainer<T> implements DesktopNativeTextInput, DesktopNativeModal {
    private final @Nullable DraconicExpansion expansion;
    private static final ThreadLocal<DraconicWindow<?>> ACTIVE = new ThreadLocal<>();
    private double pointerX = -10000;
    private double pointerY = -10000;

    DraconicWindow(T menu, Inventory player, Component title, ContainerGuiProvider<T> provider) {
        super(menu, player, provider);
        expansion = provider instanceof DraconicExpansion view ? view : null;
        syncExpansion();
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
        if (expansion instanceof EnergyCorePalette palette) palette.reset();
        if (getMenu() instanceof com.brandon3055.draconicevolution.inventory.DraconiumChestMenu chest)
            DraconiumView.positionCells(getModularGui(), chest);
        if (getMenu() instanceof EntityDetectorMenu && expansion != null) {
            // DE adds the five range/threshold/rate/mode groups after the
            // filter. Its expanded list must own their pixels and clicks.
            for (var child : builtChildren(root)) {
                if (child.getClass() == GuiElement.class && child.ySize() == 23)
                    child.setEnabled(() -> !expansion.siu$expanded());
            }
        }
    }

    static List<GuiElement<?>> builtChildren(GuiElement<?> parent) {
        var children = parent.getChildren();
        return children.isEmpty() ? ((DraconicChildren) parent).siu$queuedChildren() : children;
    }

    /** CCL groups the main grid and hotbar under one plain positioning element.
     * Keep that anchor in the constraint graph while hiding both sets of cells. */
    static GuiElement<?> playerAnchor(GuiElement<?> root) {
        for (var child : builtChildren(root)) {
            if (child.getClass() == GuiElement.class && builtChildren(child).size() == 2
                    && builtChildren(child).stream().allMatch(GuiSlots.class::isInstance)) {
                child.setEnabled(false);
                return child;
            }
        }
        throw new IllegalStateException("Missing modular inventory anchor");
    }

    private void syncExpansion() {
        if (expansion != null && getMenu() instanceof DraconicExpansion.Layout panel)
            panel.siu$expanded(expansion.siu$expanded());
    }

    @Override public @Nullable DesktopWindowBounds desktopNativeModalBounds() {
        if (expansion instanceof ReactorView) return null;
        if (expansion instanceof DraconiumView chest) return chest.overlay(leftPos, topPos);
        if (expansion == null || !expansion.siu$expanded()) return null;
        return expansion instanceof EnergyCorePalette ? EnergyCorePalette.BOUNDS
                : new DesktopWindowBounds(0, 0, imageWidth, imageHeight + 15);
    }

    public double pointerX() { return pointerX; }
    public double pointerY() { return pointerY; }

    @Override public void render(GuiGraphics graphics, int x, int y, float tick) {
        pointerX = x;
        pointerY = y;
        if (expansion instanceof ReactorView view && getMenu() instanceof ReactorMenu reactor) view.refresh(reactor);
        if (expansion instanceof EnergyCorePalette palette)
            palette.arrange(getModularGui().getRoot(), leftPos, topPos);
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
    public static final class PanelRender extends GuiRender {
        private final GuiGraphics graphics;
        private final float offsetX, offsetY;

        PanelRender(GuiGraphics graphics) {
            super(net.minecraft.client.Minecraft.getInstance(), graphics.pose(), graphics.bufferSource());
            this.graphics = graphics;
            // Horizontal bars rotate the pose before asking for their shader bounds.
            // Retain just the unrotated capture origin.
            var transform = graphics.pose().last().pose();
            offsetX = transform.m30();
            offsetY = transform.m31();
        }

        /** The bar shader reads gl_FragCoord in the cropped target, with a bottom-left origin. */
        public java.awt.Rectangle energyBar(double x, double y, double width, double height) {
            var projection = com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix();
            int frameHeight = Math.round(-2f / projection.m11());
            double scale = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
            return new java.awt.Rectangle((int) ((x + offsetX) * scale),
                    (int) ((frameHeight - y - offsetY - height) * scale),
                    (int) (width * scale), (int) (height * scale));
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
        if (getMenu() instanceof DisenchanterMenu || expansion != null) root.updateMouseOver(x, y, false);
        return withOwner(() -> release ? getModularGui().mouseReleased(x, y, button) : getModularGui().mouseClicked(x, y, button));
    }

    public void recipeTransfer(Runnable action) {
        if (getMenu() instanceof FusionCraftingCoreMenu) withOwner(() -> {
            action.run();
            return true;
        });
    }

    @Override public void mouseMoved(double x, double y) {
        if (!(expansion instanceof EnergyCorePalette || expansion instanceof DraconiumView) || !expansion.siu$expanded()) {
            super.mouseMoved(x, y);
            return;
        }
        // The host reports an offscreen sentinel outside a clipped viewport.
        if (x < 0 || y < 0) return;
        pointerX = x;
        pointerY = y;
        withOwner(() -> {
            super.mouseMoved(x, y);
            return true;
        });
    }

    final boolean withOwner(BooleanSupplier action) {
        var previous = ACTIVE.get();
        ACTIVE.set(this);
        try {
            return action.getAsBoolean();
        } finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
            syncExpansion();
        }
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        return expansion == null ? super.keyPressed(key, scan, modifiers)
                : withOwner(() -> super.keyPressed(key, scan, modifiers));
    }

    @Override public boolean charTyped(char character, int modifiers) {
        return expansion == null ? super.charTyped(character, modifiers)
                : withOwner(() -> super.charTyped(character, modifiers));
    }

    public static boolean filter(Object filter, int action, int id, @Nullable FilterType type, @Nullable FilterBase node) {
        var owner = ACTIVE.get();
        if (owner == null || DraconicFilters.filter(owner.getMenu()) != filter) return false;
        DesktopClientApi.routeNativePayload(owner, DraconicMachines.FILTER,
                DraconicFilters.request(action, id, type, node, owner.getMenu().getCarried()));
        return true;
    }

    public static boolean control(Object manager, IManagedData field) {
        var owner = ACTIVE.get();
        if (owner == null || owner.getMenu().tile.getDataManager() != manager) return false;
        if (!DraconicMachines.allowed(owner.getMenu(), field)) return true;
        if (field instanceof ManagedInt colour) {
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.CONTROL,
                    ByteBuffer.allocate(5).put((byte) field.getIndex()).putInt(colour.get()).array());
            return true;
        }
        if (field instanceof ManagedString target) {
            var text = target.get().getBytes(StandardCharsets.UTF_8);
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.CONTROL,
                    ByteBuffer.allocate(1 + text.length).put((byte) field.getIndex()).put(text).array());
            return true;
        }
        int value;
        if (field instanceof ManagedEnum<?> mode) value = mode.get().ordinal();
        else if (field instanceof ManagedByte area) value = area.get();
        else if (field instanceof ManagedBool flag) value = flag.get() ? 1 : 0;
        else return true;
        DesktopClientApi.routeNativePayload(owner, DraconicMachines.CONTROL, new byte[]{(byte) field.getIndex(), (byte) value});
        return true;
    }

    @Override public boolean desktopNativeTextInputFocused() {
        return (getMenu() instanceof FlowGateMenu || expansion != null) && focused(getModularGui().getRoot());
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
        if (menu instanceof ReactorMenu reactor && (action == 0 || action == 99)) {
            var buffer = Unpooled.buffer();
            try {
                var request = DraconicVersion.request(buffer, menu.player);
                write.accept(request);
                int command;
                if (action == 0) {
                    command = request.readByte();
                    if (command < 0 || command > 3) return true;
                } else {
                    var mode = com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent.RSMode
                            .valueOf(request.readString());
                    var selected = ((ReactorControls.Selection) reactor).siu$component();
                    if (selected == null || !selected.getBlockPos().equals(request.readPos())) return true;
                    command = 4 + mode.ordinal();
                }
                DesktopClientApi.routeNativePayload(owner, DraconicMachines.REACTOR_CONTROL, new byte[]{(byte) command});
            } finally {
                buffer.release();
            }
            return true;
        }
        if (menu instanceof FusionCraftingCoreMenu && action == 0) {
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.CRAFT, new byte[0]);
            return true;
        }
        if (menu instanceof EnergyCoreMenu && (action == 1 || action == 2)) {
            DesktopClientApi.routeNativePayload(owner, DraconicMachines.SIGNAL, new byte[]{(byte) action, 0});
            return true;
        }
        boolean extract = menu instanceof DisenchanterMenu && action == 1;
        boolean gate = menu instanceof FlowGateMenu && (action == 0 || action == 1);
        boolean signal = menu instanceof GrinderMenu && action == 1
                || menu instanceof EntityDetectorMenu && action >= 0 && action <= 8;
        if (!extract && !gate && !signal) return false;
        var buffer = Unpooled.buffer();
        try {
            var request = DraconicVersion.request(buffer, menu.player);
            write.accept(request);
            if (signal) {
                DesktopClientApi.routeNativePayload(owner, DraconicMachines.SIGNAL, new byte[]{(byte) action, request.readByte()});
            } else if (gate) {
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
