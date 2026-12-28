package com.salts_inventory_update.compat.steves;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import vswe.stevescarts.containers.ContainerMinecart;
import vswe.stevescarts.containers.ContainerUpgrade;

public final class SteveWindows extends CompactNativeTemplate<Void> {
    private final String name;

    private SteveWindows(String name) {
        super(view -> layout(name));
        this.name = name;
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> SteveMenus.bind());
        for (String name : SteveMenus.MENUS)
            NativeWindowPolish.installTemplate(SteveMenus.MOD, SteveMenus.MOD + ":" + name, () -> new SteveWindows(name));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof ContainerMinecart menu && menu.cart.hasCustomName())
            return menu.cart.getCustomName();
        if (context.model() instanceof ContainerUpgrade menu)
            return menu.getUpgrade().getBlockState().getBlock().getName();
        return Component.translatable(switch (name) {
            case "cart_assembler" -> "block.stevescarts.blockcartassembler";
            case "cargo_manager" -> "block.stevescarts.blockcargomanager";
            case "cargo_liquid" -> "block.stevescarts.blockliquidmanager";
            default -> "entity.stevescarts.modular_cart";
        });
    }

    @Override public DesktopWindowBounds nativeSlotBounds(int index, DesktopWindowBounds cell) {
        // ContainerMinecart starts with every module laid out at full height, including
        // rows underneath the player tray. Match ModuleBase.handleScroll even before
        // the first render moves those rows offscreen. It clips the 16px item, not its rim.
        if (name.equals("minecart") && (cell.y() < 3 || cell.y() > 151)) return null;
        return cell;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var body = super.nativeLayout(context);
        if (context.model() instanceof ContainerUpgrade menu) {
            body = switch (menu.getUpgrade().getBlockState().getBlock().getDescriptionId()) {
                case "block.stevescarts.upgrade_module_input" -> panel(62, 23, 130, 58);
                case "block.stevescarts.upgrade_thermal_engine" -> panel(5, 16, 68, 58);
                case "block.stevescarts.upgrade_generic_engine" -> {
                    var effects = menu.getUpgrade().getUpgrade().getEffects();
                    int width = 0;
                    for (var effect : effects) width = Math.max(width, context.fontWidth(effect.getName()));
                    yield panel(5, 16, 160, 6 + effects.size() * 12).toBuilder().canvas(width + 8, 0).build();
                }
                default -> body;
            };
        }
        return NativeBatchLayouts.center(body, context.fontWidth(title(context)) + 72);
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        if (!(context.model() instanceof ContainerUpgrade menu) || !menu.getUpgrade().getBlockState()
                .getBlock().getDescriptionId().equals("block.stevescarts.upgrade_generic_engine")) return;
        // The passive engine only draws a player inventory in the original.
        // After detaching it, show the publisher's two localized effect lines.
        int y = context.contentY() + 4;
        for (var effect : menu.getUpgrade().getUpgrade().getEffects()) {
            context.text(effect.getName(), context.contentX() + 4, y, 0xff404040, false);
            y += 12;
        }
    }

    private static DesktopNativeLayout layout(String name) {
        return switch (name) {
            // Grouped modes add a continuous frame outside each slot bank.
            case "cargo_manager" -> panel(4, 8, 297, 122);
            case "cargo_liquid" -> panel(4, 8, 222, 122);
            case "upgrade" -> panel(5, 16, 246, 86);
            // Assembly has controls on both sides of the detachable tray.
            // Preserve the preview, dropdowns and the two lower progress bars.
            case "cart_assembler" -> DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(8, 13, 496, 229), 0, 0)
                    .hide(new DesktopWindowBounds(8, 13, 131, 5))
                    .hide(new DesktopWindowBounds(175, 173, 162, 76)).build();
            // Module coordinates and the draggable scrollbar are computed
            // against the full cart body, independent of installed modules.
            case "minecart" -> DesktopNativeLayout.builder()
                    // ModuleBase.handleScroll exposes a full item starting at Y=4.
                    // Its 18-pixel slot frame therefore reaches Y=3.
                    .keep("machine", new DesktopWindowBounds(5, 3, 468, 248), 0, 0)
                    .hide(new DesktopWindowBounds(5, 169, 153, 12))
                    .hide(new DesktopWindowBounds(158, 173, 162, 76)).build();
            default -> throw new IllegalArgumentException(name);
        };
    }

    private static DesktopNativeLayout panel(int x, int y, int w, int h) {
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(x, y, w, h), 0, 0).build();
    }
}
