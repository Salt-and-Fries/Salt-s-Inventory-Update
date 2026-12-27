package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;

/** Follow the same Aer from a Warded Jar into a disk, back into the jar,
 * and finally into the network's view of that jar through the storage bus. */
public enum AeEssentiaTransfer {
    IMPORT("import"), EXPORT("export"), STORAGE("storage");

    private static final int AMOUNT = 3;
    private final String label;

    AeEssentiaTransfer(String name) {
        label = "ae2-essentia-" + name;
    }

    public static AeEssentiaTransfer route(String item) {
        return switch (item) {
            case "appliedthaumaturge:essentia_import_bus" -> IMPORT;
            case "appliedthaumaturge:essentia_export_bus" -> EXPORT;
            case "appliedthaumaturge:essentia_storage_bus" -> STORAGE;
            default -> null;
        };
    }

    private Object key() throws ReflectiveOperationException {
        if (this != IMPORT) return AeKeyFixture.key(AeKeyFixture.ESSENTIA);
        // A nonmatching whitelist must keep the sample in place until the user clears it.
        var terra = Class.forName("com.leclowndu93150.thaumaturge.api.aspect.TTAspects").getField("TERRA").get(null);
        return Class.forName("com.traverse.appliedthaumaturge.me.key.EssentiaKey")
                .getMethod("of", ResourceKey.class).invoke(null, terra);
    }

    void attach(MinecraftServer server, BlockPos pos, Function<String, Item> lookup, Object part)
            throws ReflectiveOperationException {
        AeFluxFixture.bind(part, key());
        if (this != IMPORT) return;
        var level = server.overworld();
        var drive = level.getBlockEntity(pos.south());
        var inventory = drive.getClass().getMethod("getInternalInventory").invoke(drive);
        var cell = new ItemStack(lookup.apply("appliedthaumaturge:essentia_cell_1k"));
        Class.forName("appeng.api.inventories.InternalInventory").getMethod("setItemDirect", int.class, ItemStack.class)
                .invoke(inventory, 1, cell);
        var at = pos.below();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + at.getX() + " " + at.getY() + " " + at.getZ() + " thaumaturge:jar_normal");
        var jar = level.getBlockEntity(at);
        var aer = AeKeyFixture.key(AeKeyFixture.ESSENTIA);
        var aspect = aer.getClass().getMethod("holderOrNull", HolderLookup.Provider.class).invoke(aer, level.registryAccess());
        jar.getClass().getMethod("fill", Holder.class, int.class).invoke(jar, aspect, AMOUNT);
        if ((int) jar.getClass().getMethod("amount").invoke(jar) != AMOUNT)
            throw new IllegalStateException("Cannot stock Warded Jar");
    }

    private boolean displayed(AbstractContainerMenu menu) {
        try {
            return key().equals(AeFluxFixture.displayedKey(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label, failure);
        }
    }

    public void schedule(HostedSteps steps, Supplier<BlockPos> pos, Supplier<AbstractContainerMenu> menu,
            Consumer<Slot> click, BooleanSupplier empty, Consumer<String> capture,
            Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> submit, BooleanSupplier done) {
        steps.add(label + "-bound", () -> {}, () -> displayed(menu.get()) && empty.getAsBoolean(),
                () -> capture.accept(label + "-bound"), this == IMPORT ? 52 : 6);
        observe(steps, pos, submit, done, false);
        steps.add(label + "-clear", () -> click.accept(AeFluxFixture.filter(menu.get())),
                () -> empty.getAsBoolean() && !AeFluxFixture.filter(menu.get()).hasItem(),
                () -> capture.accept(label + "-clear"), 8);
        observe(steps, pos, submit, done, true);
    }

    private void observe(HostedSteps steps, Supplier<BlockPos> pos,
            Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> submit, BooleanSupplier done, boolean cleared) {
        int expectedJar = this == IMPORT && cleared ? 0 : AMOUNT;
        int exposed = this == STORAGE ? expectedJar : AMOUNT - expectedJar;
        class Witness implements BiConsumer<ServerPlayer, AbstractContainerMenu> {
            boolean settled;
            @Override public void accept(ServerPlayer player, AbstractContainerMenu menu) {
                try {
                    var level = player.level();
                    var cable = pos.get();
                    var part = Class.forName("appeng.api.parts.PartHelper").getMethod("getPart", BlockGetter.class,
                            BlockPos.class, Direction.class).invoke(null, level, cable, Direction.DOWN);
                    if (part != menu.getClass().getMethod("getHost").invoke(menu) || !player.inventoryMenu.getCarried().isEmpty()
                            || !menu.getCarried().isEmpty() || !(cleared ? AeFluxFixture.cleared(menu) : displayed(menu)))
                        throw new IllegalStateException("Wrong mounted bus, cursor or filter on " + label);
                    var jar = level.getBlockEntity(cable.below());
                    var drive = level.getBlockEntity(cable.south());
                    var disk = drive.getClass().getMethod("getCellInventory", int.class).invoke(drive, 1);
                    var aer = AeKeyFixture.key(AeKeyFixture.ESSENTIA);
                    int content = (int) jar.getClass().getMethod("amount").invoke(jar);
                    var aspect = aer.getClass().getMethod("holderOrNull", HolderLookup.Provider.class)
                            .invoke(aer, level.registryAccess());
                    if (content < 0 || content > AMOUNT || !WirelessTerminalFixture.hasStock(disk, aer, AMOUNT - content)
                            || (int) jar.getClass().getMethod("amountOf", Holder.class).invoke(jar, aspect) != content)
                        throw new IllegalStateException("Unbalanced Aer on " + label + " jar=" + content);
                    var node = Class.forName("appeng.api.parts.IPart").getMethod("getGridNode").invoke(part);
                    var grid = Class.forName("appeng.api.networking.IGridNode").getMethod("getGrid").invoke(node);
                    var service = Class.forName("appeng.api.networking.IGrid").getMethod("getStorageService").invoke(grid);
                    var storage = Class.forName("appeng.api.networking.storage.IStorageService")
                            .getMethod("getInventory").invoke(service);
                    settled = content == expectedJar && WirelessTerminalFixture.hasStock(storage, aer, exposed);
                    if (settled) System.out.println("ARCANE_ESSENTIA " + label + " cleared=" + cleared + " jar=" + content
                            + " disk=" + (AMOUNT - content) + " visible=" + exposed);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot read real Essentia network", failure);
                }
            }
        }
        var observation = new Witness();
        steps.add(label + (cleared ? "-authority" : "-filtered"), () -> submit.accept(observation), () -> {
            if (!done.getAsBoolean()) return false;
            if (observation.settled) return true;
            submit.accept(observation);
            return false;
        }, () -> {}, 3);
    }
}
