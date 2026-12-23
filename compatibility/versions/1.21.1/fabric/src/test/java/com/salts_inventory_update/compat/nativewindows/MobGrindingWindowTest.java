package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobGrindingWindowTest {
    private static final BlockPos POS = new BlockPos(10, -60, 4);
    private static final String WORLD = "minecraft:overworld";

    @Test void hopperKeepsItsWholeTankAndLastControlAbovePlayerSlots() {
        var layout = new MobGrindingWindow(MobGrindingMenus.HOPPER).layout();
        assertEquals(1, layout.placements(new DesktopWindowBounds(156, 8, 12, 120)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(173, 113, 68, 16)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(133, 111, 18, 18)).size());
        assertTrue(layout.placements(new DesktopWindowBounds(43, 143, 18, 18)).isEmpty());
    }

    @Test void upperControlsRemainAlignedWithTheMachineBody() {
        var solidifier = new MobGrindingWindow(MobGrindingMenus.SOLIDIFIER).layout();
        var power = new DesktopWindowBounds(148, 8, 20, 16);
        assertEquals(0, solidifier.placements(power).get(0).bounds().y());
        assertEquals(1, solidifier.placements(new DesktopWindowBounds(62, 72, 34, 16)).size());
        assertEquals(1, solidifier.placements(new DesktopWindowBounds(25, 71, 18, 18)).size());
        var spawner = new MobGrindingWindow(MobGrindingMenus.SPAWNER).layout();
        assertEquals(1, spawner.placements(new DesktopWindowBounds(79, 111, 18, 18)).size());
        assertEquals(1, spawner.placements(new DesktopWindowBounds(101, 113, 68, 16)).size());
    }

    @Test void acceptsOnlyMatchingPositionAndMachineButtons() {
        var bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            bytes.writeBlockPos(POS);
            bytes.writeInt(12);
            byte[] payload = new byte[bytes.readableBytes()];
            bytes.readBytes(payload);
            assertEquals(12, MobGrindingMenus.HOPPER.decode(payload, false, WORLD, 5, POS));
            assertEquals(-1, MobGrindingMenus.SPAWNER.decode(payload, false, WORLD, 5, POS));
            assertEquals(-1, MobGrindingMenus.HOPPER.decode(payload, false, WORLD, 5, POS.above()));
            assertEquals(-1, MobGrindingMenus.HOPPER.decode(new byte[11], false, WORLD, 5, POS));
        } finally {
            bytes.release();
        }
    }

    @Test void legacyChannelValidatesDiscriminatorDimensionPlayerAndTrailingData() {
        var bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            bytes.writeVarInt(6);
            bytes.writeUtf(WORLD);
            bytes.writeInt(5);
            bytes.writeInt(1);
            bytes.writeBlockPos(POS);
            byte[] data = new byte[bytes.readableBytes()];
            bytes.readBytes(data);
            var owner = MobGrindingMenus.SPAWNER;
            assertEquals(1, owner.decode(data, true, WORLD, 5, POS));
            assertEquals(-1, owner.decode(data, true, "minecraft:the_end", 5, POS));
            assertEquals(-1, owner.decode(data, true, WORLD, 6, POS));
            assertEquals(-1, MobGrindingMenus.HOPPER.decode(data, true, WORLD, 5, POS));
            assertEquals(-1, owner.decode(java.util.Arrays.copyOf(data, data.length + 1), true, WORLD, 5, POS));
        } finally {
            bytes.release();
        }
    }
}
