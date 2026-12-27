package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Include visible desktop sessions when the publisher recounts players using a block. */
@Pseudo
@Mixin(targets = {
    "vectorwing.farmersdelight.common.block.entity.CabinetBlockEntity$1",
    "net.mehvahdjukaar.supplementaries.common.block.tiles.OpeneableContainerBlockEntity$ContainerCounter",
    "net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile$ContainerCounter",
    "twilightforest.block.entity.SkullChestBlockEntity$1",
    "twilightforest.block.entity.KeepsakeCasketBlockEntity$1",
    "appeng.blockentity.storage.SkyChestBlockEntity$1",
    "appeng.blockentity.storage.SkyStoneChestBlockEntity$1",
    "dev.gigaherz.enderthing.blocks.EnderKeyChestBlockEntity$1",
    "com.aetherteam.aether.blockentity.TreasureChestBlockEntity$1",
    "com.aetherteam.aetherii.blockentity.SentryCrateBlockEntity$1",
    "mekanism.common.tile.TileEntityPersonalStorage$1",
    "mods.railcraft.world.level.block.entity.VoidChestBlockEntity$1",
    "com.axperty.storagedelight.block.entity.BookshelfDoorBlockEntity$1",
    "com.axperty.storagedelight.block.entity.CabinetBlockEntity$1",
    "com.axperty.storagedelight.block.entity.CabinetCountertopBlockEntity$1",
    "com.axperty.storagedelight.block.entity.CabinetVariantBlockEntity$1",
    "com.axperty.storagedelight.block.entity.DrawerBlockEntity$1",
    "com.axperty.storagedelight.block.entity.DrawerBooksBlockEntity$1",
    "com.axperty.storagedelight.block.entity.DrawerDoorBlockEntity$1",
    "com.axperty.storagedelight.block.entity.GlassCabinetBlockEntity$1",
    "com.axperty.storagedelight.block.entity.SmallDrawersBlockEntity$1",
    "noobanidus.mods.lootr.common.block.entity.LootrChestBlockEntity$1",
    "noobanidus.mods.lootr.common.block.entity.LootrBarrelBlockEntity$1",
    "noobanidus.mods.lootr.block.entities.LootrChestBlockEntity$1",
    "noobanidus.mods.lootr.block.entities.LootrBarrelBlockEntity$1",
    "net.zestyblaze.lootr.block.entities.LootrChestBlockEntity$1",
    "net.zestyblaze.lootr.block.entities.LootrBarrelBlockEntity$1"
}, remap = false)
public abstract class StorageOpenersMixin {
    @WrapMethod(method = {"isOwnContainer", "method_31679", "m_142718_"}, remap = false)
    private boolean salts$ownsOpenBlock(Player player, Operation<Boolean> original) {
        if (original.call(player)) return true;
        if (!(player instanceof ServerPlayer)) return false;

        // Only the synchronous ownership check sees the detached menu. Keep the publisher's
        // precise test for the backing tile, combined container or per-player inventory.
        return DesktopSessions.hasOpenSessionMatching(player, menu -> {
            if (menu == player.containerMenu) return false;
            var previous = player.containerMenu;
            player.containerMenu = menu;
            try {
                return original.call(player);
            } finally {
                player.containerMenu = previous;
            }
        });
    }
}
