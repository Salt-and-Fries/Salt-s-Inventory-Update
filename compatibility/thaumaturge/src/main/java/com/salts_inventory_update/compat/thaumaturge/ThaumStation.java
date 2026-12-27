package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.content.device.mirror.MenuHandMirror;
import com.leclowndu93150.thaumaturge.content.menu.AbstractHeldItemMenu;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Original panels, including the border and shadow, above the separate player tray. */
enum ThaumStation {
    SPA(TTMenus.SPA, 54, 5, 68, 68),
    SMELTER(TTMenus.SMELTER, 48, 0, 80, 72),
    SPRAYER(TTMenus.POTION_SPRAYER, 28, 4, 136, 136),
    SIPHON(TTMenus.VOID_SIPHON, 69, 21, 38, 38),
    GRINDSTONE(TTMenus.ARCANE_GRINDSTONE, 29, 15, 118, 56),
    WORKBENCH(TTMenus.ARCANE_WORKBENCH, 4, 4, 184, 136),
    DECONSTRUCTION(TTMenus.DECONSTRUCTION_TABLE, 44, 5, 85, 67),
    RESEARCH(TTMenus.RESEARCH_TABLE, 6, 3, 245, 161),
    THAUMATORIUM(TTMenus.THAUMATORIUM, 29, 5, 118, 118),
    GOLEM(TTMenus.GOLEM_BUILDER, 4, 0, 200, 136),
    POUCH(TTMenus.FOCUS_POUCH, 28, 39, 125, 74),
    HARNESS(TTMenus.THAUMOSTATIC_HARNESS, 47, 4, 82, 72),
    MIRROR(TTMenus.HAND_MIRROR, 54, 1, 62, 76);

    final DeferredHolder<MenuType<?>, ? extends MenuType<?>> type;
    final int x, y, width, height;

    ThaumStation(DeferredHolder<MenuType<?>, ? extends MenuType<?>> type, int x, int y, int width, int height) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    static void bind() {
        for (var station : values()) {
            var menu = station.type.get();
            // Block positions (including the double table) or the actual held
            // hand. Only the grindstone and main-hand mirror send no extra data.
            NativeMenuSupport.bindNative(menu, station != GRINDSTONE && station != MIRROR);
            DesktopMenuBindings.registerStorage(menu, (owner, slot) -> false);
            if (station == POUCH || station == HARNESS || station == MIRROR)
                DesktopItemSources.register(menu, (player, owner) -> {
                    int index = owner instanceof MenuHandMirror mirror ? mirror.mirrorHotbarSlot
                            : ((AbstractHeldItemMenu) owner).blockedHotbarSlot;
                    int slot = index < 0 ? Inventory.SLOT_OFFHAND : index;
                    var stack = player.getInventory().getItem(slot);
                    var expected = switch (station) {
                        case POUCH -> TTItems.FOCUS_POUCH.get();
                        case HARNESS -> TTItems.THAUMOSTATIC_HARNESS.get();
                        case MIRROR -> TTItems.HAND_MIRROR.get();
                        default -> throw new IllegalStateException("Not held");
                    };
                    boolean server = player instanceof ServerPlayer;
                    if (!stack.is(expected) || server && !owner.stillValid(player))
                        throw new IllegalStateException("Missing held " + station.type.getId());
                    // The publisher writes the contents to this exact object on
                    // close. A second, even identical, device cannot take over.
                    return new DesktopItemSources.Source(slot, station.type.getId() + "/" + slot, stack,
                            current -> server ? current == stack : current.is(expected));
                });
        }
        ThaumActions.bind();
    }
}
