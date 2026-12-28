package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.entity.BlockEntity;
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

    public static final List<String> FUSION_INPUTS = List.of("draconium_core", "draconium_ingot", "draconium_ingot",
            "basic_relay_crystal", "wyvern_energy_core", "basic_relay_crystal");

    private static List<?> injectors(Object core) throws ReflectiveOperationException {
        var result = (List<?>) core.getClass().getMethod("getInjectors").invoke(core);
        if (result.size() != FUSION_INPUTS.size()) throw new IllegalStateException("Expected six linked injectors");
        return result;
    }

    /** Original-client comparison. The desktop fixture instead transfers the same inputs through JEI. */
    public static void loadFusion(BlockEntity core, Function<String, Item> items) {
        try {
            core.getClass().getMethod("updateInjectors").invoke(core);
            var attached = injectors(core);
            for (int i = 0; i < attached.size(); i++) {
                var tile = attached.get(i);
                var part = items.apply("draconicevolution:" + FUSION_INPUTS.get(i));
                tile.getClass().getMethod("setInjectorStack", ItemStack.class).invoke(tile, new ItemStack(part));
            }
            core.getClass().getMethod("setCatalystStack", ItemStack.class).invoke(core, new ItemStack(Items.DIAMOND_AXE));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the wyvern axe", failure);
        }
    }

    public static boolean fusionActive(Object core, boolean crafting) {
        try {
            return core.getClass().getMethod("getActiveRecipe").invoke(core) != null
                    && (boolean) core.getClass().getMethod("isCrafting").invoke(core) == crafting;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot query the fusion core", failure);
        }
    }

    /** Send OP through Brandon's Core. Only the fixture's power supply is accelerated. */
    public static boolean charge(Object core, boolean full) {
        if (!fusionActive(core, true)) return false;
        try {
            var insert = Class.forName("com.brandon3055.brandonscore.utils.EnergyUtils").getMethod(
                    "insertEnergy", BlockEntity.class, long.class, Direction.class, boolean.class);
            long total = 0;
            for (var injector : injectors(core)) {
                var type = injector.getClass();
                var energy = type.getMethod("getInjectorEnergy");
                long required = (long) type.getMethod("getEnergyRequirement").invoke(injector);
                long target = full ? required : required / 2;
                long initial = (long) energy.invoke(injector);
                if (required <= 0 || initial != (full ? required / 2 : 0)) return false;
                for (long remaining = target - initial; remaining > 0; ) {
                    long accepted = (long) insert.invoke(null, injector, remaining, Direction.EAST, false);
                    if (accepted <= 0 || accepted > remaining)
                        throw new IllegalStateException("Injector accepted " + accepted + " of " + remaining);
                    remaining -= accepted;
                }
                if ((long) energy.invoke(injector) != target) return false;
                total += target;
            }
            return full ? total >= 8_000_000L : total > 0 && total < 8_000_000L;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot feed fusion injectors", failure);
        }
    }

    public static boolean consumed(Object core) {
        try {
            if ((boolean) core.getClass().getMethod("isCrafting").invoke(core)) return false;
            for (var tile : injectors(core)) {
                var type = tile.getClass();
                if (!((ItemStack) type.getMethod("getInjectorStack").invoke(tile)).isEmpty()
                        || (long) type.getMethod("getInjectorEnergy").invoke(tile) != 0) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read spent fusion injectors", failure);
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
