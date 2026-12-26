package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Operate the publisher's actual slots with power but no external storage or autocrafting. */
public final class AePanelFixture {
    private static final List<Item> SAMPLES = List.of(Items.IRON_INGOT, Items.COPPER_INGOT, Items.DIAMOND,
            Items.REDSTONE, Items.EMERALD, Items.COAL, Items.GOLD_INGOT, Items.IRON_BLOCK, Items.DIRT,
            Items.COBBLESTONE, Items.OAK_LOG, Items.BOOK, Items.WHEAT, Items.GLASS, Items.STICK, Items.BONE,
            Items.STRING, Items.CLAY_BALL);

    public static AePanelFixture forMenu(String label) {
        return switch (label) {
            case "ae2-ex_interface", "ae2-mega_interface" -> new AePanelFixture(label, true, false);
            case "ae2-ex_pattern_provider", "ae2-mega_pattern_provider" -> new AePanelFixture(label, false, false);
            case "ae2-ex_drive" -> new AePanelFixture(label, false, true);
            default -> null;
        };
    }

    public final String label;
    public final boolean ghost;
    private final boolean drive;
    private final ItemStack[] samples;

    private AePanelFixture(String label, boolean ghost, boolean drive) {
        this.label = label;
        this.ghost = ghost;
        this.drive = drive;
        samples = new ItemStack[ghost ? SAMPLES.size() : 1];
    }

    public int count() { return samples.length; }

    public void supply(ServerLevel level, ServerPlayer player, BlockPos pos, String version, Function<String, Item> registry) {
        var power = pos.south();
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(),
                "setblock " + power.getX() + " " + power.getY() + " " + power.getZ() + " ae2:creative_energy_cell");
        var inventory = player.getInventory();
        inventory.clearContent();
        try {
            for (int i = 0; i < count(); i++) {
                samples[i] = ghost ? new ItemStack(SAMPLES.get(i)) : drive
                        ? new ItemStack(registry.apply("ae2:item_storage_cell_1k"))
                        : AeCraftingTreeFixture.processingPattern(version);
                inventory.setItem(9 + i, samples[i].copy());
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not encode the provider pattern", failure);
        }
        player.inventoryMenu.broadcastFullState();
        player.containerMenu.broadcastChanges();
    }

    public boolean supplied(Player player) {
        for (int i = 0; i < count(); i++) if (!inPack(player, i)) return false;
        return true;
    }

    public boolean inPack(Player player, int i) {
        return ItemStack.matches(samples[i], player.getInventory().getItem(9 + i));
    }

    public boolean held(ItemStack cursor, int i) { return ItemStack.matches(samples[i], cursor); }

    public Slot slot(AbstractContainerMenu menu, int i) {
        // Index into the original slot list. The second drive bank and later interface
        // pages have different AE semantics, and the player slots can move between releases.
        var type = ghost ? "FakeSlot" : "RestrictedInputSlot";
        var cells = menu.slots.stream().filter(s -> s.getClass().getSimpleName().equals(type)).toList();
        int target = ghost ? i : drive ? 19 : 17;
        if (cells.size() <= target) throw new IllegalStateException(label + " only exposed " + cells.size() + " " + type);
        return cells.get(target);
    }

    public boolean inserted(AbstractContainerMenu menu, int i) {
        return held(slot(menu, i).getItem(), i);
    }

    public boolean verify(ServerLevel level, BlockPos pos, ServerPlayer player, AbstractContainerMenu menu,
                          ItemStack cursor, boolean installed) {
        try {
            var block = level.getBlockEntity(pos);
            var node = block.getClass().getMethod("getMainNode").invoke(block);
            if (!(boolean) Class.forName("appeng.api.networking.IManagedGridNode").getMethod("isActive").invoke(node))
                throw new IllegalStateException(label + " is not on a powered grid");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label + " network", failure);
        }
        if (!cursor.isEmpty()) return false;
        for (int i = 0; i < count(); i++) {
            if (installed) {
                if (!inserted(menu, i)) return false;
            } else if (slot(menu, i).hasItem()) return false;
            if (ghost || !installed) {
                if (!inPack(player, i)) return false;
            } else if (!player.getInventory().getItem(9 + i).isEmpty()) return false;
        }
        return true;
    }
}
