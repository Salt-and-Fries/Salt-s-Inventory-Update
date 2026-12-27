package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.content.device.mirror.MenuHandMirror;
import com.leclowndu93150.thaumaturge.content.device.bore.MenuArcaneBore;
import com.leclowndu93150.thaumaturge.content.entity.construct.EntityOwnedConstruct;
import com.leclowndu93150.thaumaturge.content.entity.construct.MenuTurretBasic;
import com.leclowndu93150.thaumaturge.content.golem.logistics.MenuGolemLogistics;
import com.leclowndu93150.thaumaturge.content.golem.seals.MenuSealBase;
import com.leclowndu93150.thaumaturge.content.menu.AbstractHeldItemMenu;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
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
    MIRROR(TTMenus.HAND_MIRROR, 54, 1, 62, 76),
    TURRET(TTMenus.TURRET_BASIC, 66, 16, 43, 51),
    ADVANCED(TTMenus.TURRET_ADVANCED, 28, 10, 147, 57),
    BORE(TTMenus.ARCANE_BORE, 66, 16, 43, 51),
    PECH(TTMenus.PECH, 28, 12, 120, 50),
    SEAL(TTMenus.SEAL, -10, -10, 196, 164),
    LOGISTICS(TTMenus.GOLEM_LOGISTICS, 0, 0, 215, 215);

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
            // Retain native opening data, including the Bore's entity/block discriminator.
            if (station == SEAL || station == LOGISTICS) {
                NativeMenuSupport.bindNative(menu, station == SEAL, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu owner) { return owner.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu owner, Slot slot) {
                        return owner instanceof MenuGolemLogistics || owner instanceof MenuSealBase seal
                                && slot.index >= 0 && slot.index < seal.filterSlotCount();
                    }
                }, null);
            } else NativeMenuSupport.bindNative(menu, station != GRINDSTONE && station != MIRROR);
            DesktopMenuBindings.registerStorage(menu, (owner, slot) -> false);
            if (station == TURRET || station == ADVANCED || station == BORE)
                DesktopExternalItemSources.register(menu, (player, owner) -> {
                    if (!(player instanceof ServerPlayer server)) return null;
                    Object source = owner instanceof MenuTurretBasic turret ? turret.turret() : ((MenuArcaneBore) owner).bore();
                    return new Construct(server, source);
                });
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

    // Unlike the Pech, these local menus only test whether the machine is alive.
    // A detached desktop can walk away. Keep the publisher's entity interaction
    // margin and recheck ownership on every use, including after a pause.
    private record Construct(ServerPlayer owner, Object source) implements DesktopExternalItemSources.Lease {
        @Override public boolean isValid() {
            if (source instanceof BlockEntity block)
                return block.getLevel() == owner.level() && owner.level().hasChunkAt(block.getBlockPos())
                        && Container.stillValidBlockEntity(block, owner);
            double reach = owner.entityInteractionRange() + 4.0;
            return source instanceof EntityOwnedConstruct mob && mob.isAlive() && mob.level() == owner.level()
                    && mob.isOwner(owner) && mob.getBoundingBox().distanceToSqr(owner.getEyePosition()) <= reach * reach;
        }
        @Override public void close() {} // No reserve or mutation of the host.
    }
}
