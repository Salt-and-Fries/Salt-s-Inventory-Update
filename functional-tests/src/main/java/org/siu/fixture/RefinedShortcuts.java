package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Use real key presses. The original screens poll the physical key during keyPressed. */
public enum RefinedShortcuts {
    FOCUS("getFocusSearchBar", "f7"),
    NETWORK("getClearCraftingGridMatrixToNetwork", "f8"),
    INVENTORY("getClearCraftingGridMatrixToInventory", "f9");

    private final String getter;
    private final String key;

    RefinedShortcuts(String getter, String key) {
        this.getter = getter;
        this.key = key;
    }

    private KeyMapping mapping() throws ReflectiveOperationException {
        var type = Class.forName("com.refinedmods.refinedstorage.common.content.KeyMappings");
        return (KeyMapping) type.getMethod(getter).invoke(type.getField("INSTANCE").get(null));
    }

    public void press() {
        try {
            var mapping = mapping();
            var saved = HostedInput.key(mapping);
            try {
                mapping.setKey(InputConstants.getKey("key.keyboard." + key));
                KeyMapping.resetMapping();
                HostedInput.press(mapping);
            } finally {
                mapping.setKey(saved);
                KeyMapping.resetMapping();
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot trigger RS " + getter, failure);
        }
    }

    public static boolean ready(boolean fabric) {
        try {
            return FOCUS.mapping() != null && (NETWORK.mapping() == null) == fabric && (INVENTORY.mapping() == null) == fabric;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect RS key bindings", failure);
        }
    }

    public static boolean focused(AbstractContainerScreen<?> view) {
        var box = view.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                .filter(boxInView -> boxInView.visible).findFirst().orElseThrow();
        return box.isFocused();
    }

    public static void seed(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 4));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean checkReach(ServerPlayer player, ServerLevel level,
                                     java.util.function.Predicate<ServerPlayer> canRestore) {
        try {
            var peer = ServerPeer.at(level, player, new java.util.UUID(0, 16327), "GridGuest");
            if (!canRestore.test(peer)) return false;
            try {
                peer.setPos(player.getX() + 32, player.getY(), player.getZ());
                if (canRestore.test(peer)) return false;
            } finally {
                peer.setPos(player.getX(), player.getY(), player.getZ());
            }
            return canRestore.test(peer);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the retained machine's reach", failure);
        }
    }

    /** Only the non-operator can prove that a live security policy actually denies OPEN. */
    public static boolean access(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
            java.util.function.BiPredicate<ServerPlayer, BlockEntity> permits, boolean allowed) {
        try {
            var peer = ServerPeer.at(level, player, new java.util.UUID(0, 16327), "GridGuest");
            var tile = level.getBlockEntity(pos);
            var node = Class.forName("com.refinedmods.refinedstorage.common.support.containermenu.NetworkNodeMenuProvider");
            return node.isInstance(tile) && menu.stillValid(peer)
                    && (boolean) node.getMethod("canOpen", ServerPlayer.class).invoke(tile, peer) == allowed
                    && permits.test(peer, tile) == allowed;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the retained machine's OPEN permission", failure);
        }
    }

    public static void security(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        var side = pos.south().east();
        if (block == Blocks.AIR) level.setBlock(side, block.defaultBlockState(), 3);
        else RefinedFixture.place(player, level, side, block);
    }

    public static boolean replace(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
        var old = level.getBlockEntity(pos);
        var block = level.getBlockState(pos).getBlock();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        RefinedFixture.place(player, level, pos, block);
        var replacement = level.getBlockEntity(pos);
        return old != null && replacement != null && old != replacement
                && old.getType() == replacement.getType() && !menu.stillValid(player);
    }

    /** Forge 1.20.1 polls the configured clear binding from GridScreen.tick. */
    public static final class Classic {
        private Classic() {}

        private static KeyMapping mapping(String field) throws ReflectiveOperationException {
            return (KeyMapping) Class.forName("com.refinedmods.refinedstorage.RSKeyBindings").getField(field).get(null);
        }

        public static void focus() {
            try {
                HostedInput.press(mapping("FOCUS_SEARCH_BAR"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot press the classic search key", failure);
            }
        }

        public static void clear(boolean down) {
            try {
                var mapping = mapping("CLEAR_GRID_CRAFTING_MATRIX");
                if (down) HostedInput.hold(InputConstants.KEY_LCONTROL, true);
                try {
                    HostedInput.hold(mapping, down);
                } finally {
                    if (!down) HostedInput.hold(InputConstants.KEY_LCONTROL, false);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot use the classic matrix binding", failure);
            }
        }

        public static net.minecraft.world.inventory.Slot slot(AbstractContainerMenu menu, boolean pattern) {
            return menu.slots.stream().filter(s -> s.getClass().getSimpleName()
                    .equals(pattern ? "LegacyFilterSlot" : "CraftingGridSlot") && s.x == 26
                    && s.getContainerSlot() == 0 && s.isActive()).findFirst().orElseThrow();
        }

        public static boolean matrix(AbstractContainerMenu menu, boolean pattern, boolean cleared) {
            var sample = slot(menu, pattern).getItem();
            return cleared ? sample.isEmpty() : pattern ? sample.is(Items.STONE) : stack(sample);
        }

        public static boolean verified(ServerPlayer player, BlockPos origin, ServerLevel level,
                                       AbstractContainerMenu menu, boolean pattern, boolean cleared) {
            return menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                    && matrix(menu, pattern, cleared)
                    && player.getInventory().countItem(Items.STONE) == (pattern ? 4 : 0)
                    && RefinedFixture.stored(level, origin, cleared && !pattern ? 4 : 0);
        }
    }

    public static boolean stack(ItemStack stack) {
        return stack.is(Items.STONE) && stack.getCount() == 4;
    }

    /** The keyboard handler owns Escape release when persistent windows are enabled. */
    public static void escape() {
        try {
            try {
                HostedInput.hold(InputConstants.KEY_ESCAPE, true);
            } finally {
                HostedInput.hold(InputConstants.KEY_ESCAPE, false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot tap Escape on the hosted display", failure);
        }
    }

    public boolean verified(ServerPlayer player, ServerLevel level, BlockPos origin, AbstractContainerMenu menu) {
        return menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && !RefinedGear.matrix(menu).hasItem() && player.getInventory().countItem(Items.STONE) == (this == NETWORK ? 0 : 4)
                && RefinedFixture.stored(level, origin, this == NETWORK ? 4 : 0);
    }

    /** A single stack travels through five real closes of the same Crafting Grid. */
    public enum Close {
        KEEP("none", null),
        STORE_X("network-x", NETWORK),
        RETURN_ESCAPE("inventory-escape", INVENTORY),
        STORE_ESCAPE("network-escape", NETWORK),
        RETURN_X("inventory-x", INVENTORY);

        public final String label;
        private final RefinedShortcuts destination;

        Close(String name, RefinedShortcuts destination) {
            this.label = "rs-close-" + name;
            this.destination = destination;
        }

        public boolean fromNetwork() { return destination == INVENTORY; }
        public boolean escape() { return this == STORE_ESCAPE || this == RETURN_ESCAPE; }

        public static int inventorySource(net.minecraft.world.entity.player.Player player) {
            for (int slot = 0; slot < 36; slot++) if (stack(player.getInventory().getItem(slot))) return slot;
            throw new IllegalStateException("Missing returned crafting stack");
        }

        public boolean retained(ServerPlayer player, ServerLevel level, BlockPos origin) {
            try {
                var block = level.getBlockEntity(origin);
                var matrix = (net.minecraft.world.Container) block.getClass().getMethod("getCraftingMatrix").invoke(block);
                for (int i = 0; i < matrix.getContainerSize(); i++) {
                    var sample = matrix.getItem(i);
                    if (this == KEEP && i == 0 ? !stack(sample) : !sample.isEmpty()) return false;
                }
                return player.inventoryMenu.getCarried().isEmpty()
                        && player.getInventory().countItem(Items.STONE) == (destination == INVENTORY ? 4 : 0)
                        && RefinedFixture.stored(level, origin, destination == NETWORK ? 4 : 0);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the closed RS matrix", failure);
            }
        }

        public boolean reopened(AbstractContainerScreen<?> view) {
            var first = RefinedGear.matrix(view.getMenu());
            return (this == KEEP ? stack(first.getItem()) : !first.hasItem())
                    && RefinedFixture.active(view, destination == NETWORK);
        }

        public void configure() {
            configure(this != KEEP);
        }

        public static void restore() {
            KEEP.configure(true);
        }

        private void configure(boolean write) {
            try {
                var platform = Class.forName("com.refinedmods.refinedstorage.common.Platform");
                var config = platform.getMethod("getConfig").invoke(platform.getField("INSTANCE").get(null));
                var type = Class.forName("com.refinedmods.refinedstorage.common.Config");
                var entry = type.getMethod("getCraftingGrid").invoke(config);
                var property = entry.getClass().getDeclaredField("craftingMatrixCloseBehavior");
                property.setAccessible(true);
                var getter = type.getMethod("getCraftingGrid").getReturnType().getMethod("getCraftingMatrixCloseBehavior");
                String name = this == KEEP ? "NONE" : "CLEAR_TO_" + destination.name();
                var value = getter.getReturnType().getField(name).get(null);
                if (write) {
                    if (property.getType().isEnum()) property.set(entry, value);
                    else property.getType().getMethod("set", Object.class).invoke(property.get(entry), value);
                }
                if (getter.invoke(entry) != value) throw new IllegalStateException("RS rejected " + name);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot apply RS crafting close behavior", failure);
            }
        }
    }
}
