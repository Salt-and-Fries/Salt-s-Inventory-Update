package com.salts_inventory_update.compat.nativewindows;

import com.blakebr0.extendedcrafting.tileentity.AutoEnderCrafterTileEntity;
import com.blakebr0.extendedcrafting.tileentity.AutoFluxCrafterTileEntity;
import com.blakebr0.extendedcrafting.tileentity.AutoTableTileEntity;
import com.blakebr0.extendedcrafting.tileentity.CompressorTileEntity;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The native grids and results remain owned by their Cucumber menus. */
public final class ExtendedCraftingMenus {
    static final String MOD = "extendedcrafting";
    static final List<String> MACHINES = List.of(
            "basic_table", "advanced_table", "elite_table", "ultimate_table",
            "basic_auto_table", "advanced_auto_table", "elite_auto_table", "ultimate_auto_table",
            "crafting_core", "compressor", "ender_crafter", "auto_ender_crafter",
            "flux_alternator", "flux_crafter", "auto_flux_crafter");

    private ExtendedCraftingMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(
                MOD, ExtendedCraftingMenus::install));
    }

    static void install() {
        DesktopServerPayloadHandler<?> tweaks = DesktopServerApi.findPayloadHandler(
                MenuType.CRAFTING, ReviewedNativeWindows.CRAFTING_TWEAKS);
        for (String name : MACHINES) {
            var type = CucumberMenus.bind(MOD + ":" + name, menu -> menu.slots.size());
            if (type == null) continue;
            if (name.endsWith("_table") && tweaks instanceof CraftingGridActions grids)
                DesktopServerApi.registerNativePayload(type, ReviewedNativeWindows.CRAFTING_TWEAKS, grids::handleTable);
            if (name.equals("compressor") || name.contains("auto_")) registerControls(type, name);
        }
    }

    // Forge 6.x uses Cucumber SimpleChannel discriminators in this order.
    private enum Control {
        EJECT("eject_mode_switch"), LIMIT("input_limit_switch"), RUN("running_switch"),
        SELECT("select_recipe"), SAVE("save_recipe");

        final String channel;
        Control(String channel) { this.channel = channel; }

        boolean accepts(String name) {
            return switch (this) {
                case EJECT, LIMIT -> name.equals("compressor");
                case RUN -> name.endsWith("_auto_table");
                case SELECT, SAVE -> name.contains("auto_");
            };
        }
    }

    private static void registerControls(MenuType<AbstractContainerMenu> type, String name) {
        var menuId = java.util.Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type));
        if (DesktopEnvironment.isModLoaded("forge")) {
            DesktopServerApi.registerNativePayload(type, menuId.withPath("main"),
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                byte[] data = context.data();
                int id = data.length == 0 ? -1 : data[0];
                if (id < 0 || id >= Control.values().length || !Control.values()[id].accepts(name)) {
                    context.reject("Unexpected Extended Crafting action");
                    return;
                }
                apply(context, Control.values()[id], data, 1);
            });
            return;
        }
        for (Control control : Control.values()) {
            if (control.accepts(name)) DesktopServerApi.registerNativePayload(type, menuId.withPath(control.channel),
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>)
                            context -> apply(context, control, context.data(), 0));
        }
    }

    // The native SAVE button is a toggle. Shift-clicking a used memory clears it.
    private static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context,
                              Control control, byte[] data, int offset) {
        var menu = context.menu();
        if (!context.visible() || context.player().isSpectator() || !menu.stillValid(context.player())
                || !(menu instanceof DesktopNativeBlockSource source)) return;
        // The only legal recipe selectors are 0, 1 and 2, each one byte as a VarInt.
        boolean recipe = control == Control.SAVE || control == Control.SELECT;
        int index = recipe && data.length > offset + 8 ? data[offset + 8] : 0;
        var pos = source.desktopSourcePosition();
        if (pos == null || data.length != offset + (recipe ? 9 : 8) || index < 0 || index > 2
                || ByteBuffer.wrap(data, offset, 8).getLong() != pos.asLong()) {
            context.reject("Invalid Extended Crafting target or recipe");
            return;
        }
        var machine = context.player().level().getBlockEntity(pos);
        if (machine instanceof CompressorTileEntity compressor) {
            if (control == Control.EJECT) compressor.toggleEjecting();
            else if (control == Control.LIMIT) compressor.toggleInputLimit();
            else return;
        } else if (machine instanceof AutoTableTileEntity table) {
            if (control == Control.RUN) table.toggleRunning();
            else if (control == Control.SELECT) table.selectRecipe(index);
            else if (table.getRecipeStorage().hasRecipe(index)) table.deleteRecipe(index);
            else table.saveRecipe(index);
        } else if (recipe && machine instanceof AutoEnderCrafterTileEntity ender) {
            if (control == Control.SELECT) ender.selectRecipe(index);
            else if (ender.getRecipeStorage().hasRecipe(index)) ender.deleteRecipe(index);
            else ender.saveRecipe(index);
        } else if (recipe && machine instanceof AutoFluxCrafterTileEntity flux) {
            if (control == Control.SELECT) flux.selectRecipe(index);
            else if (flux.getRecipeStorage().hasRecipe(index)) flux.deleteRecipe(index);
            else flux.saveRecipe(index);
        } else return;
        context.broadcastChanges();
    }
}
