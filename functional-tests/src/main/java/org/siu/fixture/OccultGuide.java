package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Plain native screens, including the dictionary supplied through Modonomicon. */
public enum OccultGuide {
    CALLING("calling", "book_of_calling_foliot_transport_items", "occultism.client.gui.spirit.BookOfCallingGui"),
    MACHINE("machine", "book_of_calling_djinni_manage_machine", "occultism.client.gui.spirit.BookOfCallingManagedMachineGui"),
    FAMILIAR("familiar", "familiar_tablet", "occultism.client.gui.tablet.FamiliarTabletScreen"),
    DICTIONARY("dictionary", "dictionary_of_spirits", "modonomicon.client.gui.book.node.BookParentNodeScreen");

    // Real node hit test at 1280 x 900 and GUI scale 2. The Forge book
    // places its unlocked introduction two rows above the pack editions.
    public static final int INTRO_X = 62;
    public static int introY(String version) { return version.equals("1.20.1") ? 176 : 218; }

    private static final String BOOK = "com.klikli_dev.modonomicon.client.gui.book.";

    public static String intro(String version) {
        return BOOK + (version.equals("1.20.1") ? "BookContentScreen" : "entry.BookEntryDoublePageScreen");
    }

    public final String label, item, screen;

    OccultGuide(String label, String item, String screen) {
        this.label = "occult-" + label;
        this.item = "occultism:" + item;
        this.screen = "com.klikli_dev." + screen;
    }

    public boolean present(String version) { return this != FAMILIAR || version.startsWith("26."); }

    public void seed(ServerPlayer player, Level level, BlockPos origin, Item item, String version) {
        player.getInventory().clearContent();
        var book = new ItemStack(item);
        if (this == MACHINE) {
            level.setBlock(origin, Blocks.FURNACE.defaultBlockState(), 3);
            try {
                // Occultism compares both endpoints when this component returns
                // from the server. A no-arg MachineReference is not a linked book.
                var posType = Class.forName("com.klikli_dev.occultism.api.common.data.GlobalBlockPos");
                var pos = posType.getConstructor(BlockPos.class, Level.class).newInstance(origin, level);
                var furnace = BuiltInRegistries.BLOCK.getKey(Blocks.FURNACE);
                var ref = Class.forName("com.klikli_dev.occultism.api.common.data.MachineReference");
                var machine = version.equals("1.20.1")
                    ? ref.getConstructor(posType, furnace.getClass(), boolean.class, posType, furnace.getClass(), boolean.class)
                        .newInstance(pos, furnace, true, pos, furnace, true)
                    : ref.getConstructor(posType, furnace.getClass(), boolean.class, Direction.class,
                        posType, furnace.getClass(), boolean.class, Direction.class)
                        .newInstance(pos, furnace, true, Direction.DOWN, pos, furnace, true, Direction.UP);
                Class.forName("com.klikli_dev.occultism.util.ItemNBTUtil")
                    .getMethod("setManagedMachine", ItemStack.class, ref)
                    .invoke(null, book, machine);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Unable to seed the managed-machine book", error);
            }
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Minecraft mc, BlockPos origin, Item item) {
        return mc.player.getMainHandItem().is(item) && !mc.player.isCrouching()
            && (this != MACHINE || mc.level.getBlockState(origin).is(Blocks.FURNACE));
    }

    public void open(Minecraft mc, BlockPos origin) {
        if (this == MACHINE) {
            var hit = new BlockHitResult(new Vec3(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ()),
                Direction.NORTH, origin, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        } else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public boolean isOpen(Minecraft mc, Object actual, String version) {
        return displayed(mc, actual, this == DICTIONARY && version.equals("1.20.1") ? BOOK + "BookOverviewScreen" : screen);
    }

    public static boolean displayed(Minecraft mc, Object actual, String expected) {
        return actual != null && actual.getClass().getName().equals(expected)
            && mc.player.containerMenu == mc.player.inventoryMenu && mc.player.inventoryMenu.getCarried().isEmpty();
    }
}
