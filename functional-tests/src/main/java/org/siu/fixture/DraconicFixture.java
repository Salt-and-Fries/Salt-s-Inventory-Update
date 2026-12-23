package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Draconic block placement for both original and SIU launches. */
public final class DraconicFixture {
    public static final String SCREEN = "codechicken.lib.gui.modular.ModularGuiContainer";
    private static final String STABILIZER = "draconicevolution:reactor_stabilizer";

    private DraconicFixture() {}

    public enum Gear {
        CONFIG("toolConfig", "modular.itemconfig.ConfigurableItem", "configurable_item", "wyvern_pickaxe"),
        MODULES("toolModules", "modular.ModularItem", "modular_item", "wyvern_pickaxe"),
        DISLOCATOR("dislocatorGui", "Dislocator", "", "advanced_dislocator");

        public final String label;
        public final String item;
        private final String menu, binding, screen;
        Gear(String key, String view, String menu, String stack) {
            binding = key;
            label = "de-" + key;
            screen = "com.brandon3055.draconicevolution.client.gui." + view + "Gui$Screen";
            this.menu = "draconicevolution:" + menu;
            item = "draconicevolution:" + stack;
        }

        public void equip(ServerPlayer player, Item tool) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean returned(Player player, Item tool) {
            return player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty()
                    && player.getMainHandItem().is(tool) && player.getInventory().countItem(tool) == 1;
        }

        public boolean shown(Object page, Player player) {
            if (page == null || !screen.equals(page.getClass().getName())) return false;
            if (this == DISLOCATOR) return player.containerMenu == player.inventoryMenu;
            return page instanceof AbstractContainerScreen<?> view && player.containerMenu == view.getMenu()
                    && menu.equals(BuiltInRegistries.MENU.getKey(view.getMenu().getType()).toString());
        }

        public void open() {
            try {
                var keys = Class.forName("com.brandon3055.draconicevolution.client.keybinding.KeyBindings");
                var key = (KeyMapping) keys.getField(binding).get(null);
                if (this == MODULES) {
                    HostedInput.modified("SHIFT", () -> HostedInput.press(key));
                } else if (this == CONFIG) {
                    HostedInput.press(key);
                } else {
                    var previous = (InputConstants.Key) KeyMapping.class.getMethod("getKey").invoke(key);
                    try {
                        key.setKey(InputConstants.getKey("key.keyboard.j"));
                        KeyMapping.resetMapping();
                        HostedInput.press(key);
                    } finally {
                        key.setKey(previous);
                        KeyMapping.resetMapping();
                    }
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot press " + binding, failure);
            }
        }
    }

    /** Use the publisher's actual OP store so its ordinary container sync drives the gauge. */
    public static boolean halfCharge(net.minecraft.world.level.Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) return false;
        try {
            var store = tile.getClass().getField("opStorage").get(tile);
            var read = store.getClass().getMethod("getOPStored");
            long half = (long) store.getClass().getMethod("getMaxOPStored").invoke(store) / 2;
            if (level instanceof ServerLevel) {
                if (half <= 0 || (long) read.invoke(store) != 0)
                    throw new IllegalStateException("Expected an empty generator with positive capacity");
                store.getClass().getMethod("modifyEnergyStored", long.class).invoke(store, half);
            }
            return half > 0 && (long) read.invoke(store) == half;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Draconic generator", failure);
        }
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos origin, String id,
                             Function<String, Block> registry) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        var block = registry.apply(id);
        if (block == null || block == Blocks.AIR) throw new IllegalArgumentException("Unknown block " + id);
        if (!STABILIZER.equals(id)) {
            var state = block.defaultBlockState();
            level.setBlock(origin, state, 3);
            block.setPlacedBy(level, origin, state, player, new ItemStack(block.asItem()));
            if (id.equals("draconicevolution:crafting_core")) {
                // Six independent, unobstructed paths on the east face. The core
                // discovers and links the real injectors through its normal scan.
                var injector = registry.apply("draconicevolution:wyvern_crafting_injector").defaultBlockState()
                        .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.WEST);
                for (int dy = 0; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++)
                    level.setBlock(origin.offset(4, dy, dz), injector, 3);
            }
            return;
        }

        // Build four facing stabilizers. The player's click on the north
        // stabilizer must still discover, validate and bind the reactor.
        var center = origin.south(4);
        level.setBlock(center, registry.apply("draconicevolution:reactor_core").defaultBlockState(), 3);
        for (var side : Direction.Plane.HORIZONTAL) {
            var pos = center.relative(side, 4);
            level.setBlock(pos, block.defaultBlockState(), 3);
            var tile = level.getBlockEntity(pos);
            try {
                var facing = tile.getClass().getField("facing").get(tile);
                facing.getClass().getMethod("set", Enum.class).invoke(facing, side.getOpposite());
                tile.setChanged();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot orient stabilizer at " + pos, failure);
            }
        }
    }
}
