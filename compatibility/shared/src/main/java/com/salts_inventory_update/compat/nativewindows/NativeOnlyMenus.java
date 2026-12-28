package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Books and selectors own their full-screen lifecycle. Only physical inventories can be hosted. */
final class NativeOnlyMenus {
    private NativeOnlyMenus() { }

    static final List<String> SCRIPT_MODS = List.of("kubejs", "kubegroovy");

    // These menus send action icons in vanilla chest slots. Scripted menus can
    // even replace the inventory rows temporarily and restore them on close.
    private static final Set<String> SELECTORS = Set.of(
            "eu.pb4.polymer.core.impl.ui.MicroUi$InternalScreenHandler",
            "dev.latvian.mods.kubejs.gui.chest.CustomChestMenu",
            "dev.uncandango.kubegroovy.gui.chest.CustomChestMenu");

    static void install() {
        for (String id : IDS) guard(id, false);
        boolean selectors = DesktopEnvironment.isModLoaded("polymer-core");
        for (String mod : SCRIPT_MODS) {
            if (!DesktopEnvironment.isModLoaded(mod)) continue;
            selectors = true;
            // The three-argument openChestGUI captures the inventory before openMenu.
            // Even discarding a probe fires the script's closed callback. Only the
            // second provider builds CustomChestMenu in the audited releases.
            DesktopMenuBindings.excludeProvider(mod.equals("kubejs")
                    ? "dev.latvian.mods.kubejs.core.ServerPlayerKJS$2"
                    : "dev.uncandango.kubegroovy.core.ServerPlayerKGY$2");
            // The separate inventory API uses a real container and sends the grid
            // dimensions in the opening buffer. Keep the publisher's quick move.
            CompatibilityRegistrations.register(mod, () ->
                    NativeMenuSupport.bindNative(NativeMenuSupport.type(mod + ":menu"), true));
        }
        if (selectors) {
            for (int rows = 1; rows <= 6; rows++) guard("minecraft:generic_9x" + rows, true);
        }
    }

    private static void guard(String id, boolean allowStorage) {
        var type = NativeMenuSupport.type(id);
        if (type == null || DesktopServerApi.findWindowHandler(type) != null) return;
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return allowStorage && !SELECTORS.contains(menu.getClass().getName());
            }
        });
    }

    static final Set<String> IDS = Set.of(
        // A computer requires both the live player menu and native terminal focus.
        // CC sends terminal updates only to watchers of the actual open ComputerMenu.
        "computercraft:computer", "computercraft:pocket_computer_no_term",
        "computercraft:pocket_computer_lectern", "computercraft:printout", "computercraft:turtle",
        // Glasses are a ComputerMenu with module slots. The remote keyboard
        // uses a hidden terminal widget, exclusive mouse capture and Escape.
        "advancedperipherals:smart_glasses_container", "advancedperipherals:keyboard_container",
        // SFM's IDE layers logs, examples and editors over its one live ManagerContainerMenu.
        // The server resolves program analysis, inspections and log subscriptions through it.
        "sfm:manager",
        // This spell editor uses the viewport as a canvas and its own three-column
        // player cabinet. Inscription requires the active Focal Manipulator menu.
        "thaumaturge:focal_manipulator",
        // The passcode editor samples clicks on 36 locked player slots.
        // Its Set action requires this exact publisher menu on the server.
        "enderthing:passcode",
        // Steve's Carts exposes no inventory in these two control panels.
        // The distributor keeps PolyLib's original menu-addressed listeners.
        "stevescarts:activator", "stevescarts:distributor",
        // Slotless Oritech dashboards and the in-station upgrade tree keep
        // their own input and synchronization. The station inventory is separate.
        "oritech:modifier_screen", "oritech:inventory_proxy_screen",
        "oritech:reactor_screen", "oritech:redstone_addon_screen",
        // TemPad apps replace one another by redirecting a live held or
        // workstation context. Their 36 slots all belong to the player.
        "tempad:teleport", "tempad:new_location", "tempad:settings", "tempad:timeline",
        "tempad:portal_setup", "tempad:guide",
        // Notes use the whole viewport as a canvas around the anchored inventory.
        "little_big_redstone:note_board",
        // Backup cells are snapshots. The preview owns paging, avatar and
        // permission-checked copy actions, with no live player slots.
        "epitaphs:preview",
        // The tournament journal is an organizer and signup form without inventory slots.
        "starcatcher:stand_menu",
        // Hephaestus' modern workbench moves the world camera to the table,
        // sets its own GUI scale and restores both from the real screen lifecycle.
        "hephaestus_tools:arsenal_workbench",
        // All eight tabs reuse one slotless FluxMenu. Its live provider owns
        // the tile or held configurator and tracks the viewer until removed().
        "fluxnetworks:flux_menu",
        // The tablet owns navigation across its apps, including the SD
        // reader's card return on Escape. Flight and dashboard pages are slotless.
        "stellaris:tablet_menu", "stellaris:tablet", "stellaris:wiki", "stellaris:sd_card_reader",
        "stellaris:planet_selection_menu", "stellaris:galaxy_menu", "stellaris:wait_menu",
        "stellaris:gravity_manipulator", "stellaris:electric_light",
        // Witchery draws live power and a multiplier over a full-width altar banner.
        // This readout has no slots and receives a separate position-based update.
        "witchery:altar_menu",
        // The page-turning reader has no slots. Its lectern is a separate menu.
        "iceandfire:bestiary",
        // Extreme Reactors uses ZeroCore's own menu listener and control
        // tree for the slotless machine dashboards and port editors.
        "bigreactors:reactorcontroller", "bigreactors:reactoraccessportfluid", "bigreactors:reactorcontrolrod",
        "bigreactors:reactorredstoneport", "bigreactors:reactorfluidport", "bigreactors:turbinecontroller",
        "bigreactors:turbineredstoneport", "bigreactors:turbinefluidport", "bigreactors:reprocessorcontroller",
        "bigreactors:fluidizercontroller", "bigreactors:energizercontroller", "bigreactors:energizerpowerport",
        // Slotless Neo Vitae selectors and status editors route against the live menu.
        "neovitae:alternator", "neovitae:dungeon_seal", "neovitae:experience_tome", "neovitae:trainer",
        "neovitae:ritual_diviner", "neovitae:ritual_ledger", "neovitae:ritual_configurator",
        "aether_ii:guidebook", "exposure:album", "exposure:lectern_album",
        // The reinforced lectern inherits vanilla page navigation and has no player grid.
        "securitycraft:reinforced_lectern",
        "waystones:waystone_selection", "waystones:sharestone_selection",
        "waystones:warp_scroll_selection", "waystones:portal_scroll_selection",
        "waystones:warp_stone_selection", "waystones:portstone_selection",
        "waystones:admin_selection", "waystones:inventory_selection",
        "waystones:waystone_settings", "waystones:waystone");
}
