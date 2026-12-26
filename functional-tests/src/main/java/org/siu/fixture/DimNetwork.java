package org.siu.fixture;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;

/** Two pack releases. The additional identity is a server-side NeoForge player, without a network connection. */
public final class DimNetwork {
    public static final String PIPE = "pipez:fluid_pipe";
    private static final UUID GUEST = UUID.fromString("d543e356-d2c2-4c72-a8a7-a1f53582c27f");

    private DimNetwork() {}

    public static boolean applies(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    private static BlockEntity owner(AbstractContainerMenu menu) throws ReflectiveOperationException {
        return (BlockEntity) menu.getClass().getField("owner").get(menu);
    }

    private static void frequency(BlockEntity block, ServerPlayer owner, int channel) throws ReflectiveOperationException {
        var type = Class.forName("edivad.dimstorage.api.Frequency");
        var next = owner == null ? type.getConstructor(int.class).newInstance(channel)
                : type.getConstructor(Player.class, int.class).newInstance(owner, channel);
        block.getClass().getMethod("setFrequency", type).invoke(block, next);
    }

    private static ServerPlayer peer(ServerLevel level, ServerPlayer user) throws ReflectiveOperationException {
        var profile = GameProfile.class.getConstructor(UUID.class, String.class).newInstance(GUEST, "DimStoragePeer");
        var peer = (ServerPlayer) Class.forName("net.neoforged.neoforge.common.util.FakePlayerFactory")
                .getMethod("get", ServerLevel.class, GameProfile.class).invoke(null, level, profile);
        peer.setPos(user.getX(), user.getY(), user.getZ());
        if (!peer.getUUID().equals(GUEST) || user.getUUID().equals(GUEST))
            throw new IllegalStateException("Expected distinct server players");
        return peer;
    }

    public static boolean access(ServerLevel level, ServerPlayer player, AbstractContainerMenu menu, boolean shared) {
        try {
            var guest = peer(level, player);
            var chest = owner(menu);
            var access = chest.getClass().getMethod("canAccess", Player.class);
            return (boolean) access.invoke(chest, player) && menu.stillValid(player)
                    && (boolean) access.invoke(chest, guest) == shared && menu.stillValid(guest) == shared;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot compare DimStorage access for two identities", failure);
        }
    }

    public static boolean revoke(ServerLevel level, ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var chest = owner(menu);
            frequency(chest, peer(level, player), 1);
            return revoked(level, player, chest) && !menu.stillValid(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change the private chest owner", failure);
        }
    }

    public static boolean revoked(ServerLevel level, ServerPlayer player, BlockEntity chest) {
        try {
            var access = chest.getClass().getMethod("canAccess", Player.class);
            return (boolean) access.invoke(chest, peer(level, player)) && !(boolean) access.invoke(chest, player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check the private chest owner", failure);
        }
    }

    public static void restore(BlockEntity chest, ServerPlayer player) {
        try {
            frequency(chest, player, 1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot return the private chest to its owner", failure);
        }
    }

    public static void connect(ServerLevel level, ServerPlayer player, AbstractContainerMenu menu, Block pipe) {
        try {
            var source = owner(menu);
            var middle = source.getBlockPos().east();
            var target = middle.east();
            var tank = source.getBlockState().getBlock();
            level.setBlock(target.below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(target, tank.defaultBlockState(), 3);
            tank.setPlacedBy(level, target, level.getBlockState(target), player, new ItemStack(tank));
            frequency(level.getBlockEntity(target), null, 42);
            PipeFixture.connect(level, middle, pipe, Direction.WEST, Direction.EAST);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot connect the second channel through Pipez", failure);
        }
    }

    public static boolean empty(AbstractContainerMenu menu, Player player) {
        return EquipmentFixture.configured(menu, true) && EquipmentFixture.liquid(menu, player, false);
    }

    public static boolean transferred(ServerLevel level, ServerPlayer player, AbstractContainerMenu menu, String version) {
        try {
            var source = owner(menu);
            var destination = level.getBlockEntity(source.getBlockPos().east(2));
            return empty(menu, player) && water(source, version) == 0 && water(destination, version) == 1000;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect DimStorage transfer", failure);
        }
    }

    private static long water(BlockEntity device, String version) throws ReflectiveOperationException {
        var storage = device.getClass().getMethod("getStorage").invoke(device);
        boolean legacy = version.equals("1.21.1");
        var fluid = storage.getClass().getMethod(legacy ? "getFluidInTank" : "getResource", int.class).invoke(storage, 0);
        long amount = legacy ? (int) fluid.getClass().getMethod("getAmount").invoke(fluid)
                : (long) storage.getClass().getMethod("getAmountAsLong", int.class).invoke(storage, 0);
        if (amount != 0 && fluid.getClass().getMethod("getFluid").invoke(fluid) != Fluids.WATER)
            throw new IllegalStateException("Non-water resource in dimensional tank");
        return amount;
    }
}
