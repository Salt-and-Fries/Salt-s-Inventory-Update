package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.inventory.SecureTradingStationMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Retain each original device and its overlays without a second player grid. */
public record SecurityCraftWindows(SecurityCraftDevice device)
        implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void initializeClient() {
        SecurityCraftMenus.install();
        // OwnerRestrictedSlot.set deliberately ignores all ghost writes.
        // Use the same display list as the publisher's scanner click handler.
        DesktopMenuFactories.synchronizeVirtualSlots(InventoryScannerMenu.class, (menu, slot, stack) -> {
            int index = slot.index;
            if (index < 10 && slot.getContainerSlot() == index && menu.be != null && !menu.be.isRemoved()
                    && menu.be.getLevel() != null && menu.be.getLevel().getBlockEntity(menu.be.getBlockPos()) == menu.be) {
                menu.be.getContents().set(index, stack);
            }
        });
        // Trade payment samples occupy cells 0-1. The reward samples follow
        // the five real payment slots and use the device's cells 2-3.
        DesktopMenuFactories.synchronizeVirtualSlots(SecureTradingStationMenu.class, (menu, slot, stack) -> {
            int index = switch (slot.index) {
                case 0, 1 -> slot.index;
                case 7, 8 -> slot.index - 5;
                default -> -1;
            };
            if (index >= 0 && slot.getContainerSlot() == index && menu.be != null && slot.container == menu.be
                    && !menu.be.isRemoved() && menu.be.getLevel() != null
                    && menu.be.getLevel().getBlockEntity(menu.be.getBlockPos()) == menu.be) {
                menu.be.getContents().set(index, stack);
            }
        });
        for (var device : SecurityCraftDevice.values())
            NativeWindowPolish.installTemplate(SecurityCraftDevice.MOD, device.id, () -> new SecurityCraftWindows(device));
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (device == SecurityCraftDevice.DISGUISE && context.model() instanceof DisguiseSelection selection)
            selection.siu$observeDisguise(null, null);
    }

    @Override public boolean supportsGhostIngredients() {
        return device == SecurityCraftDevice.SCANNER;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(context.nativeView()), context.fontWidth(title(context)) + 100);
    }

    DesktopNativeLayout layout(DesktopNativeView view) {
        return switch (device) {
            case HOLDER, BRIEFCASE, LENS -> DesktopNativeView.union(view.slots().stream()
                    .filter(s -> !s.player() && s.active()).map(DesktopNativeView.Slot::bounds).toList())
                    .map(cells -> DesktopNativeLayout.builder().keep("editor", cells, 0, 0).build())
                    .orElseGet(() -> NativeWindowPolish.machine(view));
            case REINFORCER -> face(4, 16, 168, 76);
            // All three use AbstractFurnaceScreen's recipe button at (20, 34).
            case FURNACE, SMOKER, BLAST -> face(19, 16, 119, 56);
            case MODULES, ENTITY -> modules(view);
            case DISGUISE, PROJECTOR -> selector(device == SecurityCraftDevice.PROJECTOR);
            case TRADE -> face(4, 15, 168, firstPlayerRow(view) - 26);
            case LASER -> titled(176, 161);
            case TROPHY, READER -> titled(176, 155);
            case CHANGES -> DesktopNativeLayout.builder()
                    .keep("editor", box(4, 3, 192, 136), 0, 0)
                    .hide(box(17, 3, 151, 14))
                    .keep("history", box(4, 139, 166, 33), 0, 136).build();
            case SCANNER -> scanner(view.imageBounds().width() > 190);
            case POCKET -> view.imageBounds().width() == 256
                    ? DesktopNativeLayout.builder().keep("editor", box(4, 4, 248, 148), 0, 0)
                            .hide(box(4, 4, 118, 13))
                            // The player caption starts beside the last construction row.
                            .hide(box(4, 138, 119, 14))
                            // The three material counts and hover targets originally sat
                            // beside the player grid. Keep them beside the construction grid.
                            .keep("materials", box(170, 154, 82, 80), 248, 34).build()
                    : face(6, 18, 164, 172);
        };
    }

    private static DesktopNativeLayout modules(DesktopNativeView view) {
        // Device and entity options are native buttons and sliders placed outside
        // the texture. Preserve their real spacing and stop before the player rows.
        var builder = DesktopNativeLayout.builder().keep("editor", box(3, 15, 170, 66), 0, 0)
                .hide(box(3, 71, 120, 10));
        var controls = view.widgets().stream().filter(DesktopNativeView.Widget::visible)
                .map(DesktopNativeView.Widget::bounds).filter(b -> b.x() >= view.imageBounds().width()).toList();
        DesktopNativeView.union(controls).ifPresent(bounds -> builder.keep("options", bounds, 175, 0));
        return builder.build();
    }

    // The selector was attached to the old inventory frame. Its three-sided
    // outer bevel would float inside the new frame. Keep the controls from
    // y=12 through the bottom of the page buttons at y=152.
    private static DesktopNativeLayout selector(boolean projector) {
        return DesktopNativeLayout.builder()
                .keep("selector", box(-186, 11, 189, 142), 0, 0)
                .keep("editor", box(3, 16, projector ? 169 : 109, projector ? 135 : 66),
                        189, projector ? 5 : 38).build();
    }

    private static DesktopNativeLayout scanner(boolean storage) {
        // The inventory caption starts at y=103, beside the bottom of the lens.
        var builder = DesktopNativeLayout.builder().keep("editor", box(4, 4, 182, 103), 0, 0)
                .hide(box(4, 102, 154, 5));
        // The 27 real confiscated-item slots sit beside the player inventory.
        if (storage) builder.keep("storage", box(186, 5, 56, 186), 182, 0);
        return builder.build();
    }

    private static int firstPlayerRow(DesktopNativeView view) {
        return view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(s -> s.bounds().y()).min().orElse(101);
    }

    // Retain manual buttons and the trophy's real lens socket either side of the title.
    private static DesktopNativeLayout titled(int width, int bottom) {
        return DesktopNativeLayout.builder().keep("editor", box(3, 3, width - 6, bottom - 3), 0, 0)
                .hide(box(23, 3, width - 46, 13)).build();
    }

    private static DesktopNativeLayout face(int x, int y, int width, int height) {
        return DesktopNativeLayout.builder().keep("editor", box(x, y, width, height), 0, 0).build();
    }

    private static DesktopWindowBounds box(int x, int y, int width, int height) {
        return new DesktopWindowBounds(x, y, width, height);
    }
}
