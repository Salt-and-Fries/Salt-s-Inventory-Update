package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Preserve the publisher's variable-height listing, order slot and two mode tabs.
 * Only the native player panel is removed. Every reply stays with its original screen. */
public abstract class OccultStorageWindow implements DesktopNativeTemplate<AbstractContainerMenu, SessionFragments> {
    private static final ThreadLocal<Screen> REPLY = new ThreadLocal<>();

    public interface Target extends NativeCraftingMenu {
        int siu$rows();
        void siu$rows(int count);
        @Nullable DesktopNativeContext<?, ?> siu$storageOwner();
        void siu$storageOwner(@Nullable DesktopNativeContext<?, ?> owner);

        @Override default String siu$craftTransferHandler() { return OccultWire.HANDLER; }
        @Override default boolean siu$hasRecipeTarget() {
            var owner = siu$storageOwner();
            if (owner == null || owner.model() != this || !owner.windowHandle().isOpen()
                    || !owner.visible() || !owner.inventoryAvailable() || !owner.carriedStack().isEmpty()) return false;
            var menu = (AbstractContainerMenu) this;
            return owner.sessionId() == menu.containerId
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
        }

        @Override default void siu$invokeRecipeTransfer(Runnable action) {
            if (siu$hasRecipeTarget()) siu$storageOwner().runNativeAction(screen -> action.run());
        }
    }

    static void install(Supplier<OccultStorageWindow> factory) {
        if (!DesktopEnvironment.isModLoaded(OccultStorage.MOD)) return;
        DesktopClientApi.onClientStarted(client -> OccultStorage.register());
        for (var path : OccultStorage.MENUS)
            NativeWindowPolish.installTemplate(OccultStorage.MOD, "occultism:" + path, factory::get);
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        var original = context.originalTitle();
        String key = original.getString();
        return switch (key) {
            case "stable_wormhole", "storage_controller" -> Component.translatable("block.occultism." + key);
            case "storage_remote" -> Component.translatable("item.occultism.storage_remote");
            default -> original;
        };
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context) {
        int rows = ((Target) context.model()).siu$rows();
        return layout(context.nativeView(), rows);
    }

    static DesktopNativeLayout layout(DesktopNativeView view, int rows) {
        var grid = view.slotBounds(1, 9).orElseThrow();
        var order = view.slotBounds(10).orElseThrow();
        boolean modern = order.x() < 0;
        int top = -(modern ? 24 : 33) - 18 * rows;
        int left = grid.x() - (modern ? 63 : 36);
        int height = grid.y() + grid.height() + (modern ? 6 : 5) - top;
        int pad = modern ? 5 : 12;
        // The classic gray backdrop joins the removed inventory. Trim its bevel
        // so SIU supplies the single border. The modern strip extends three
        // pixels beyond its body on each side, over the original tabs.
        var terminal = modern ? new DesktopWindowBounds(left + 3, top, 212, height)
            : new DesktopWindowBounds(left + 4, top + 4, 168, height - 4);
        var request = new DesktopWindowBounds(order.x() - pad, order.y() - pad, 18 + pad * 2, 18 + pad * 2);
        // On classic screens these tabs used to sit beside the now-detached player inventory.
        int width = modern ? 26 : 24;
        var tabs = new DesktopWindowBounds(modern ? -2 : 27, modern ? 0 : 72, width, 58);
        var frame = DesktopNativeLayout.builder().keep("terminal", terminal, modern ? 3 : 0, 0);
        if (modern) {
            frame.keep("search-left", new DesktopWindowBounds(left, top, 3, 21), 0, 0)
                .keep("search-right", new DesktopWindowBounds(left + 215, top, 3, 21), 215, 0);
        }
        return frame
            .exterior("order", request, -request.width() - 4, 25)
            .exterior("mode", tabs, -width, 20 + terminal.height() - tabs.height()).build();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        if (context instanceof DesktopNativeContext<?, ?> owner) ((Target) context.model()).siu$storageOwner(owner);
        if (context instanceof DesktopInputContext<?, ?> input) OccultWire.refresh(input);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        ((Target) context.model()).siu$storageOwner(null);
        context.state().clear();
    }

    private static Object member(Class<?> type, Object screen, String name) throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(screen);
    }

    private static Class<?> terminal() throws ClassNotFoundException {
        return Class.forName(OccultStorage.ROOT + "client.gui.storage.StorageControllerGuiBase");
    }

    /** Use each release's own item hit tester. Only the visible page is inspected on click. */
    public static ItemStack cellAt(Object screen, boolean modern, int x, int y) {
        try {
            var owner = modern ? member(terminal(), screen, "itemGrid") : screen;
            var cells = (java.util.List<?>) member(modern ? owner.getClass() : terminal(), owner, modern ? "slots" : "itemSlots");
            if (cells == null || cells.isEmpty()) return ItemStack.EMPTY;
            var hit = cells.get(0).getClass().getMethod("isMouseOverSlot", int.class, int.class);
            for (var cell : cells)
                if ((boolean) hit.invoke(cell, x, y)) return (ItemStack) ForeignMenuAccess.invoke(cell, "getStack");
            return ItemStack.EMPTY;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Occultism storage cell", e);
        }
    }

    /** The field descriptor changed from EditBox to its scaled subclass in 26.x. */
    public static EditBox search(Object screen) {
        try {
            return (EditBox) member(terminal(), screen, "searchBar");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Occultism search field", e);
        }
    }

    public static Screen replyTarget(Screen original) {
        Screen target = REPLY.get();
        return target == null ? original : target;
    }

    protected void receive(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context, Object key, byte[] part) {
        if (!OccultWire.snapshot(key)) return;
        byte[] update = context.state().receive(part);
        if (update == null || !(context instanceof DesktopNativeContext<?, ?> nativeContext)) return;
        nativeContext.runNativeAction(screen -> {
            var client = context.minecraft();
            var buffer = OccultWire.buffer(Unpooled.wrappedBuffer(update), client.player);
            var previous = REPLY.get();
            try {
                String name = switch (buffer.readUnsignedByte()) {
                    case 1 -> "MessageUpdateStacks";
                    case 2 -> "MessageUpdateLinkedMachines";
                    default -> throw new IllegalArgumentException("Unknown Occultism storage update");
                };
                var packet = OccultStorage.decode(buffer, name);
                REPLY.set(screen);
                OccultWire.received(packet, "onClientReceived", Minecraft.class, client, Player.class, client.player);
            } finally {
                if (previous == null) REPLY.remove();
                else REPLY.set(previous);
                buffer.release();
            }
        });
    }
}
