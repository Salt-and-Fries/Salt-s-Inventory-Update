package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopLinkedStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlock;
import net.p3pp3rf1y.sophisticatedstorage.item.StorageTierUpgradeItem;
import org.spongepowered.asm.mixin.Mixin;

/** These blocks construct their opening data inside useWithoutItem, with no reusable MenuProvider. */
@Mixin(value = {ChestBlock.class, BarrelBlock.class, ShulkerBoxBlock.class}, remap = false)
public abstract class LinkedStorageMixin implements DesktopLinkedStorage {
    @Override
    public boolean desktopAccessible(net.minecraft.server.level.ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
            net.minecraft.core.Direction.UP, pos, false);
        var event = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(player,
            net.minecraft.world.InteractionHand.MAIN_HAND, pos, hit);
        if (event.isCanceled() || event.getUseBlock() == net.neoforged.neoforge.common.util.TriState.FALSE
            || player.level() != level || !level.isLoaded(pos)) return false;
        var state = level.getBlockState(pos);
        if (level.getBlockEntity(pos) instanceof net.p3pp3rf1y.sophisticatedstorage.block.WoodStorageBlockEntity wood) {
            if (wood.isPacked()) return false;
            if (!(state.getBlock() instanceof ChestBlock)) return true;
            BlockPos other = desktopPartner(state, pos);
            return !ChestBlock.isChestBlockedAt(level, pos) && (other.equals(pos)
                || !ChestBlock.isChestBlockedAt(level, other)
                    && level.getBlockEntity(other) instanceof net.p3pp3rf1y.sophisticatedstorage.block.WoodStorageBlockEntity peer
                    && !peer.isPacked());
        }
        return level.getBlockEntity(pos) instanceof net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlockEntity;
    }

    @Override
    public BlockPos desktopPartner(BlockState state, BlockPos pos) {
        return state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
            ? pos.relative(ChestBlock.getConnectedDirection(state)) : pos;
    }

    @Override
    public boolean desktopUpgradeFrom(BlockState previous, Item item) {
        if (!(item instanceof StorageTierUpgradeItem)) return false;
        var block = previous.getBlock();
        return block instanceof DesktopLinkedStorage
            || block instanceof net.minecraft.world.level.block.ChestBlock
            || block instanceof net.minecraft.world.level.block.BarrelBlock
            || block instanceof net.minecraft.world.level.block.ShulkerBoxBlock;
    }
}
