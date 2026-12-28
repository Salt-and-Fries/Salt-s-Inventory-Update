package org.siu.fixture;

import java.util.List;
import java.util.concurrent.CompletableFuture;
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

/** Exercise native AE2 input and output slots on a powered grid. */
public final class AePanelFixture {
    private static final List<Item> SAMPLES = List.of(Items.IRON_INGOT, Items.COPPER_INGOT, Items.DIAMOND,
            Items.REDSTONE, Items.EMERALD, Items.COAL, Items.GOLD_INGOT, Items.IRON_BLOCK, Items.DIRT,
            Items.COBBLESTONE, Items.OAK_LOG, Items.BOOK, Items.WHEAT, Items.GLASS, Items.STICK, Items.BONE,
            Items.STRING, Items.CLAY_BALL, Items.LAPIS_LAZULI);

    public static AePanelFixture forMenu(String label) {
        return switch (label) {
            case "ae2-ex_interface", "ae2-mega_interface", "ae2-ex_emc_interface", "ae2-mega_emc_interface" -> new AePanelFixture(label, true, false);
            case "ae2-ex_pattern_provider", "ae2-mega_pattern_provider" -> new AePanelFixture(label, false, false);
            case "ae2-ex_drive", "ae2-part-cell_dock", "ae2-exp_io_port", "ae2-ex_io_port" -> new AePanelFixture(label, false, true);
            default -> null;
        };
    }

    public final String label;
    public final boolean ghost;
    private final boolean drive;
    private final ItemStack[] samples;
    private CompletableFuture<Boolean> grid;
    private ServerLevel world;
    private BlockPos station;

    private AePanelFixture(String label, boolean ghost, boolean drive) {
        this.label = label;
        this.ghost = ghost;
        this.drive = drive;
        samples = new ItemStack[ghost ? (hasSecondPage() ? 19 : 18) : label.equals("ae2-ex_drive") ? 2 : 1];
    }

    private boolean port() { return label.endsWith("_io_port"); }

    private boolean dock() { return label.equals("ae2-part-cell_dock"); }

    public boolean hasSecondPage() { return label.equals("ae2-ex_interface") || label.equals("ae2-ex_emc_interface"); }

    public boolean onPage(AbstractContainerMenu menu, int page) {
        return ExtendedAeFixture.page(menu) == page
                && slot(menu, 17).isActive() == (page == 0)
                && slot(menu, 18).isActive() == (page == 1);
    }

    public boolean intactConfigRows(AbstractContainerMenu menu) {
        try {
            var field = menu.getClass().getDeclaredField("CONFIG_PATTERN");
            field.setAccessible(true);
            var rows = (Object[]) field.get(null);
            var slots = menu.getClass().getMethod("getSlots", field.getType().getComponentType());
            if (rows.length != 4) return false;
            for (var row : rows) {
                var group = (List<?>) slots.invoke(menu, row);
                if (group.size() != 9 || group.stream().distinct().count() != 9) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect ExtendedAE config rows", failure);
        }
    }

    public int count() { return samples.length; }

    public void supply(ServerLevel level, ServerPlayer player, BlockPos pos, String version, Function<String, Item> registry) {
        world = level;
        station = pos.immutable();
        // The drive's front cannot attach to the grid. Power it from above.
        var power = pos.above();
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(),
                "setblock " + power.getX() + " " + power.getY() + " " + power.getZ() + " ae2:creative_energy_cell");
        if (port()) {
            // A separate mounted cell starts with 17 iron. The port must move
            // all 17 from the player's cell into that drive, then return the empty shell.
            var posDrive = pos.south();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(),
                    "setblock " + posDrive.getX() + " " + posDrive.getY() + " " + posDrive.getZ() + " ae2:drive[facing=east]");
            WirelessTerminalFixture.loadDrive(server, pos, registry.apply("ae2:item_storage_cell_1k"), Items.IRON_INGOT);
        }
        var inventory = player.getInventory();
        inventory.clearContent();
        try {
            for (int i = 0; i < count(); i++) {
                samples[i] = ghost ? new ItemStack(SAMPLES.get(i)) : drive
                        ? storageCell(registry, i, version)
                        : AeCraftingTreeFixture.processingPattern(version);
                inventory.setItem(9 + i, samples[i].copy());
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not prepare " + label + " items", failure);
        }
        player.inventoryMenu.broadcastFullState();
        player.containerMenu.broadcastChanges();
    }

    private ItemStack storageCell(Function<String, Item> registry, int index, String version)
            throws ReflectiveOperationException {
        var cell = new ItemStack(registry.apply(dock() ? "megacells:item_storage_cell_1m"
                : index == 0 ? "ae2:item_storage_cell_1k" : "ae2:item_storage_cell_4k"));
        if (dock() || port()) WirelessTerminalFixture.stockCell(cell, WirelessTerminalFixture.key());
        if (version.equals("1.20.1")) {
            // AE2 15 reads a blank cell with getOrCreateTag during rendering. Give the
            // specimen a persistent name before copying so full NBT equality survives
            // that first read and detects any replacement with an unnamed empty cell.
            var name = net.minecraft.network.chat.Component.literal(dock() ? "Dock" : index == 0 ? "Left bank" : "Right bank");
            ObserverNames.method(ItemStack.class, "setHoverName", net.minecraft.network.chat.Component.class).invoke(cell, name);
        }
        return cell;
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
        if (port()) return AePartFixture.firstSlot(menu, "MACHINE_INPUT");
        // Index into the original slot list. The second drive bank and later interface
        // pages have different AE semantics, and the player slots can move between releases.
        var type = ghost ? "FakeSlot" : "RestrictedInputSlot";
        var cells = menu.slots.stream().filter(s -> s.getClass().getSimpleName().equals(type)).toList();
        // Edit the final slot on the second page. It shares screen coordinates
        // with the clay ball on the first page, so a stale hit target loses data.
        int target = ghost ? (i == 18 ? 35 : i) : drive ? (i == 0 ? 0 : 19) : 17;
        if (cells.size() <= target) throw new IllegalStateException(label + " only exposed " + cells.size() + " " + type);
        return cells.get(target);
    }

    public Slot output(AbstractContainerMenu menu, int i) {
        return port() ? AePartFixture.firstSlot(menu, "MACHINE_OUTPUT") : slot(menu, i);
    }

    public boolean result(ItemStack stack, int i) {
        // Clients do not always receive the full cell contents. Read those on the server.
        return port() ? stack.is(samples[i].getItem()) && stack.getCount() == 1 : held(stack, i);
    }

    public boolean inserted(AbstractContainerMenu menu, int i) {
        return (!port() || !slot(menu, i).hasItem()) && result(output(menu, i).getItem(), i);
    }

    /** Grid boot takes several server ticks. Only the server may read its node. */
    public boolean online() {
        if (grid != null && !grid.isDone()) return false;
        if (grid != null && grid.join()) return true;
        grid = CompletableFuture.supplyAsync(() -> powered(world, station), world.getServer());
        return false;
    }

    private boolean powered(ServerLevel level, BlockPos pos) {
        try {
            if (dock()) {
                var part = AePartFixture.mountedPart(level, pos);
                var node = Class.forName("appeng.api.parts.IPart").getMethod("getGridNode").invoke(part);
                return node != null && (boolean) Class.forName("appeng.api.networking.IGridNode").getMethod("isActive").invoke(node);
            }
            var block = level.getBlockEntity(pos);
            var node = block.getClass().getMethod("getMainNode").invoke(block);
            return (boolean) Class.forName("appeng.api.networking.IManagedGridNode").getMethod("isActive").invoke(node);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label + " network", failure);
        }
    }

    public boolean verify(ServerLevel level, BlockPos pos, ServerPlayer player, AbstractContainerMenu menu,
                          ItemStack cursor, boolean installed, int page) {
        if (!powered(level, pos) || !cursor.isEmpty()) return false;
        if (dock()) {
            try {
                var part = AePartFixture.mountedPart(level, pos);
                var storage = part.getClass().getMethod("getCellInventory", int.class).invoke(part, 0);
                if (installed != (storage != null)) return false;
                if (installed && !WirelessTerminalFixture.hasStock(storage, WirelessTerminalFixture.key(),
                        WirelessTerminalFixture.STOCK)) return false;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the mounted MEGA Cell", failure);
            }
        }
        if (port()) {
            var returned = output(menu, 0).getItem();
            var carried = player.getInventory().getItem(9);
            var cell = installed ? returned : carried;
            if (slot(menu, 0).hasItem() || !(installed ? carried : returned).isEmpty()
                    || !result(cell, 0) || !WirelessTerminalFixture.portableStock(cell, 0)
                    || !WirelessTerminalFixture.serverStock(level.getServer(), pos, 2 * WirelessTerminalFixture.STOCK))
                return false;
            // Do not join the next independent machine to this drive or drop its contents.
            if (!installed) {
                WirelessTerminalFixture.setDriveCell(level.getServer(), pos, ItemStack.EMPTY);
                level.destroyBlock(pos.south(), false);
            }
            return true;
        }
        if (hasSecondPage() && ExtendedAeFixture.page(menu) != page) return false;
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
