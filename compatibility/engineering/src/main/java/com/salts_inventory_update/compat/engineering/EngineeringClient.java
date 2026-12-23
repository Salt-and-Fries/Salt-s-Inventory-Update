package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.ItemContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class EngineeringClient extends CompactNativeTemplate<SessionFragments> {
    private final String titleKey;

    private EngineeringClient(String name) {
        super(view -> DesktopNativeLayout.builder().keep("machine", panel(name, view), 0, 0).build());
        titleKey = name.equals("toolbox") ? "item.immersiveengineering.toolbox" : "block.immersiveengineering." + switch (name) {
            case "woodencrate" -> "crate";
            case "circuittable" -> "circuit_table";
            case "fluidsorter" -> "fluid_sorter";
            case "toolboxblock" -> "toolbox_block";
            default -> name;
        };
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        var original = context.originalTitle();
        if (context.model() instanceof ItemContainer held && context.minecraft().player != null)
            return context.minecraft().player.getItemBySlot(held.getEquipmentSlot()).getHoverName();
        // Some providers deliberately omit their in-world label. The desktop
        // still needs a title, especially when the window is minimized.
        if (original.getString().isBlank() || (original.getContents() instanceof TranslatableContents text
                && text.getKey().equals("item.immersiveengineering.toolbox.name") && !Language.getInstance().has(text.getKey())))
            return Component.translatable(titleKey);
        return original;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context) {
        return NativeBatchLayouts.center(super.nativeLayout(context), context.fontWidth(title(context)) + 72);
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> EngineeringMenus.bind());
        for (String name : EngineeringMenus.MENUS)
            NativeWindowPolish.installTemplate(EngineeringMenus.MOD, EngineeringMenus.MOD + ":" + name,
                    () -> new EngineeringClient(name));
    }

    static DesktopWindowBounds panel(String name, DesktopNativeView view) {
        return switch (name) {
            // Newer crates have an editable name immediately above the first row.
            case "woodencrate" -> view.widgets().stream().anyMatch(widget -> widget.bounds().y() < 17)
                    ? new DesktopWindowBounds(4, 3, 168, 71) : new DesktopWindowBounds(7, 17, 162, 54);
            case "craftingtable" -> new DesktopWindowBounds(3, 15, 170, 102);
            case "workbench" -> new DesktopWindowBounds(0, 0, 176, 74);
            case "circuittable" -> new DesktopWindowBounds(0, 0, 234, 83);
            case "logic_unit" -> new DesktopWindowBounds(32, 0, 112, 74);
            case "item_batcher" -> new DesktopWindowBounds(0, 14, 176, 97);
            case "sorter", "fluidsorter" -> new DesktopWindowBounds(0, 0, 176, 153);
            // The open lid extends above the publisher's nominal image.
            case "toolboxblock", "toolbox" -> new DesktopWindowBounds(0, -18, 176, 161);
            case "maintenancekit" -> new DesktopWindowBounds(0, 0, 195, 74);
            case "revolver" -> new DesktopWindowBounds(0, 0, view.imageBounds().width(), 76);
            case "cloche" -> new DesktopWindowBounds(0, 0, 176, 76);
            // Add runs through row 99. IE's inventory label starts on that same row.
            case "turret_gun", "turret_chem" -> new DesktopWindowBounds(0, 0, 176, 100);
            default -> throw new IllegalArgumentException("Missing Immersive Engineering panel " + name);
        };
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context,
            ResourceLocation channel, byte[] data) {
        if (!EngineeringMenus.DATA.equals(channel) || !(context.model() instanceof IEContainerMenu menu)) return;
        var message = context.state().receive(data);
        if (message != null) EngineeringWire.receive(menu, context.minecraft().level.registryAccess(), message);
    }
}
