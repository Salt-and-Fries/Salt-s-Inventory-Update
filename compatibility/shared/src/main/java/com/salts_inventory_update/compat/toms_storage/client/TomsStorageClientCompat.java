package com.salts_inventory_update.compat.toms_storage.client;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopHelpPage;
import com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition;
import com.salts_inventory_update.compat.toms_storage.TomsStorageCompat;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class TomsStorageClientCompat {
    private TomsStorageClientCompat() {}

    public static void initialize() {
        // Loader client setup may already have fired the startup callback.
        registerAll();
        DesktopClientApi.registerHelpPage(TomsStorageCompat.id("instructions"),
            new DesktopHelpPage("Tom's Simple Storage", "T", List.of(
                new DesktopHelpPage.Section("When installed", List.of(
                    "Storage and crafting terminals appear as Salt windows.",
                    "Terminal search, sorting, and recipes stay inside the window.")),
                new DesktopHelpPage.Section("Other supported screens", List.of(TomsStorageCompat.LEGACY
                    ? "Filters, inventory links and level emitters use Salt layouts."
                    : "Filters, inventory links, level emitters, and filing cabinets use Salt layouts.")))));
        DesktopClientApi.onClientStarted(client -> registerAll());
    }

    private static void registerAll() {
        register(TomsStorageCompat.STORAGE_TERMINAL, new TomsStorageDesktopWindows.Terminal(false));
        register(TomsStorageCompat.CRAFTING_TERMINAL, new TomsStorageDesktopWindows.Terminal(true));
        register(TomsStorageCompat.INVENTORY_CONFIGURATOR, new TomsStorageDesktopWindows.InventoryConfigurator());
        register(TomsStorageCompat.LEVEL_EMITTER, new TomsStorageDesktopWindows.LevelEmitter());
        register(TomsStorageCompat.INVENTORY_LINK, new TomsStorageDesktopWindows.InventoryLink());
        register(TomsStorageCompat.ITEM_FILTER, new TomsStorageDesktopWindows.ItemFilter());
        register(TomsStorageCompat.TAG_ITEM_FILTER, new TomsStorageDesktopWindows.TagItemFilter());
        if (!TomsStorageCompat.LEGACY) register(TomsStorageCompat.FILING_CABINET, new TomsStorageDesktopWindows.FilingCabinet());
    }

    private static <S> void register(String id, DesktopWindowDefinition<AbstractContainerMenu, S> definition) {
        var type = TomsStorageCompat.menu(id);
        if (type != null) DesktopClientApi.replaceWindow(type, definition);
    }
}
