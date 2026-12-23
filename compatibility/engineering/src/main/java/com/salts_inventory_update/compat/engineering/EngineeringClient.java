package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.ItemContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class EngineeringClient extends CompactNativeTemplate<SessionFragments> {
    private static final Component EMPTY = Component.translatable("gui.immersiveengineering.empty");
    private final String name;
    private final String titleKey;

    private EngineeringClient(String name) {
        super(view -> layout(name, view));
        this.name = name;
        titleKey = name.equals("toolbox") ? "item.immersiveengineering.toolbox" : "block.immersiveengineering." + switch (name) {
            case "woodencrate", "cart_crate" -> "crate";
            case "circuittable" -> "circuit_table";
            case "fluidsorter" -> "fluid_sorter";
            case "toolboxblock" -> "toolbox_block";
            case "cokeoven" -> "coke_oven";
            case "alloysmelter" -> "alloy_smelter";
            case "blastfurnace" -> "blast_furnace";
            case "blastfurnace_advanced" -> "advanced_blast_furnace";
            case "arcfurnace" -> "arc_furnace";
            case "autoworkbench" -> "auto_workbench";
            case "radiotower" -> "radio_tower";
            case "chunkloader" -> "chunk_loader";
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

    @Override public boolean supportsGhostIngredients() {
        return switch (name) {
            case "assembler", "item_batcher", "sorter", "fluidsorter" -> true;
            default -> false;
        };
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, SessionFragments> context) {
        if (!name.equals("shelf")) return;
        // IE draws only installed crates. Slot pairs alternate front and back
        // and all 27 cells of a given crate share the same visibility.
        var menu = context.model();
        for (int i = 0; i < menu.slots.size() - 36; i += 2 * 27)
            if (menu.getSlot(i).isActive() || menu.getSlot(i + 1).isActive()) return;
        context.text(EMPTY, context.contentX() + (context.contentWidth() - context.fontWidth(EMPTY)) / 2,
                context.contentY() + 65, 0xff404040, false);
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> EngineeringMenus.bind());
        for (String name : EngineeringMenus.MENUS)
            NativeWindowPolish.installTemplate(EngineeringMenus.MOD, EngineeringMenus.MOD + ":" + name,
                    () -> new EngineeringClient(name));
    }

    private static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        var layout = DesktopNativeLayout.builder().keep("machine", panel(name, view), 0, 0);
        // The shelf side switch sits immediately to the right of the player
        // tray. Retain just that button, centered below the two banks.
        if (name.equals("shelf"))
            layout.keep("side", new DesktopWindowBounds(266, 138, 16, 16), 168, 138);
        return layout.build();
    }

    static DesktopWindowBounds panel(String name, DesktopNativeView view) {
        return switch (name) {
            // Newer crates have an editable name immediately above the first row.
            case "woodencrate", "cart_crate" -> view.widgets().stream().anyMatch(widget -> widget.bounds().y() < 17)
                    ? new DesktopWindowBounds(4, 3, 168, 71) : new DesktopWindowBounds(7, 17, 162, 54);
            case "craftingtable" -> new DesktopWindowBounds(3, 15, 170, 102);
            case "workbench" -> new DesktopWindowBounds(0, 0, 176, 74);
            case "circuittable" -> new DesktopWindowBounds(0, 0, 234, 83);
            case "logic_unit" -> new DesktopWindowBounds(32, 0, 112, 74);
            case "item_batcher" -> new DesktopWindowBounds(0, 14, 176, 97);
            case "sorter", "fluidsorter" -> new DesktopWindowBounds(0, 0, 176, 153);
            // The open lid extends above the publisher's nominal image.
            case "toolboxblock", "toolbox" -> new DesktopWindowBounds(0, -18, 176, 161);
            case "maintenancekit" -> new DesktopWindowBounds(0, 0, 195, 72);
            case "revolver" -> new DesktopWindowBounds(0, 0, view.imageBounds().width(), 75);
            case "cloche" -> new DesktopWindowBounds(0, 0, 176, 76);
            // Add runs through row 99. IE's inventory label starts on that same row.
            case "turret_gun", "turret_chem" -> new DesktopWindowBounds(0, 0, 176, 100);
            case "shelf" -> new DesktopWindowBounds(0, 0, 352, 138);
            // The final framed input cells extend into IE's inventory label row.
            case "mixer" -> new DesktopWindowBounds(0, 0, 176, 78);
            case "autoworkbench" -> new DesktopWindowBounds(0, 0, 176, 95);
            // The radio console owns no player tray.
            case "radiotower" -> view.imageBounds();
            case "cokeoven", "alloysmelter", "blastfurnace", "blastfurnace_advanced", "assembler", "squeezer",
                    "fermenter", "refinery", "arcfurnace", "chunkloader" ->
                    new DesktopWindowBounds(0, 0, view.imageBounds().width(), view.imageBounds().height() - 91);
            default -> throw new IllegalArgumentException("Missing Immersive Engineering panel " + name);
        };
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        if (context.model() instanceof NativeCraftingOwner assembler && context instanceof DesktopNativeContext<?, ?> owner)
            assembler.siu$recipeOwner(owner);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        if (context.model() instanceof NativeCraftingOwner assembler) assembler.siu$recipeOwner(null);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context,
            ResourceLocation channel, byte[] data) {
        if (!EngineeringMenus.DATA.equals(channel) || !(context.model() instanceof IEContainerMenu menu)) return;
        var message = context.state().receive(data);
        if (message != null) EngineeringWire.receive(menu, context.minecraft().level.registryAccess(), message);
    }
}
