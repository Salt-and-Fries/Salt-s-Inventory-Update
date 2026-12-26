package com.salts_inventory_update.compat.nativewindows;

import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity;
import net.geforcemods.securitycraft.inventory.AbstractKeypadFurnaceMenu;
import net.geforcemods.securitycraft.inventory.BlockChangeDetectorMenu;
import net.geforcemods.securitycraft.inventory.BlockPocketManagerMenu;
import net.geforcemods.securitycraft.inventory.CustomizeBlockMenu;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.inventory.KeycardReaderMenu;
import net.geforcemods.securitycraft.inventory.LaserBlockMenu;
import net.geforcemods.securitycraft.inventory.ProjectorMenu;
import net.geforcemods.securitycraft.inventory.SecureTradingStationMenu;
import net.geforcemods.securitycraft.inventory.SingleLensMenu;
import net.geforcemods.securitycraft.inventory.TrophySystemMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Preserve each device's opening rules while its inventory remains attached. */
public final class SecurityDeviceAccess {
    private SecurityDeviceAccess() {}

    // The publisher either checks the boat's original position or, on 26.2+,
    // tries to cast its module inventory to a block entity.
    public static boolean validEntity(Player player, CustomizeBlockMenu menu) {
        return menu.moduleInv instanceof Entity entity && entity.isAlive()
                && player.level().getEntity(menu.entityId) == entity && DeviceReach.inRange(player, entity)
                && entity instanceof IOwnable owner && owner.isOwnedBy(player);
    }

    public static boolean validBlock(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu instanceof KeycardReaderMenu reader)
            return live(player, reader.be) && !reader.be.isDisabled() && !reader.be.isDenied(player)
                    && (reader.be.isOwnedBy(player) || reader.be.isAllowed(player));
        if (menu instanceof BlockChangeDetectorMenu detector)
            return detector.be instanceof BlockChangeDetectorBlockEntity block && live(player, block)
                    && (block.isOwnedBy(player) || block.isAllowed(player));
        if (menu instanceof CustomizeBlockMenu modules)
            return modules.moduleInv instanceof BlockEntity block && live(player, block)
                    && (!(block instanceof IOwnable owner) || owner.isOwnedBy(player));
        if (menu instanceof ProjectorMenu projector)
            return live(player, projector.be) && projector.be.isOwnedBy(player);
        if (menu instanceof LaserBlockMenu laser)
            return live(player, laser.be) && laser.be.isEnabled() && laser.be.isOwnedBy(player);
        if (menu instanceof TrophySystemMenu trophy)
            return live(player, trophy.be) && !trophy.be.isDisabled() && trophy.be.isOwnedBy(player);
        if (menu instanceof SingleLensMenu lens)
            return live(player, lens.be) && lens.be instanceof IOwnable owner && owner.isOwnedBy(player);

        // A valid passcode grants access independently of ownership. Public
        // interfaces also retain their publisher's per-slot restrictions.
        if (menu instanceof AbstractKeypadFurnaceMenu furnace)
            return live(player, furnace.be) && !furnace.be.isDisabled() && !furnace.be.isDenied(player);
        // These constructors conditionally add ordinary storage slots for
        // owners. The slots themselves do not recheck ownership or modules.
        if (menu instanceof SecureTradingStationMenu trade)
            return live(player, trade.be) && !trade.be.isDisabled() && !trade.be.isDenied(player)
                    && trade.hasStorageModule == trade.be.isModuleEnabled(ModuleType.STORAGE)
                    && trade.withStorageAccess == (trade.hasStorageModule && trade.be.isOwnedBy(player));
        if (menu instanceof InventoryScannerMenu scanner) {
            // Filters and confiscated stacks share one container. From 1.21.11
            // it wraps the contents list. Without storage, slot 10 is the lens.
            boolean expanded = scanner.getSlot(10).container == scanner.getSlot(0).container;
            return live(player, scanner.be) && !scanner.be.isDisabled()
                    && expanded == (scanner.be.isOwnedBy(player) && scanner.be.isModuleEnabled(ModuleType.STORAGE));
        }
        if (menu instanceof BlockPocketManagerMenu pocket)
            return live(player, pocket.be) && pocket.isOwner == pocket.be.isOwnedBy(player)
                    && pocket.hasStorageModule == (pocket.isOwner && pocket.be.isModuleEnabled(ModuleType.STORAGE));
        return false;
    }

    private static boolean live(ServerPlayer player, BlockEntity block) {
        var level = player.level();
        return block != null && !block.isRemoved() && block.getLevel() == level
                && level.isLoaded(block.getBlockPos()) && level.getBlockEntity(block.getBlockPos()) == block;
    }
}
