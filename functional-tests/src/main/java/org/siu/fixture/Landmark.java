package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

/** Read the actual publisher template through Minecraft, including data fixing.
 * Clone just the block under study so the same player reach works for each building. */
public enum Landmark {
    HUT("mangrove-hut", "explorify:mangrove_hut/main/01", 3, 28, 9),
    MANOR("old-manor", "structory:harvest/old_manor/old_manor", 28, 12, 25),
    TREASURE("manor-treasure", "structory:harvest/old_manor/old_manor", 11, 3, 23),
    MANSION("old-mansion", "structory:harvest/old_mansion", 28, 11, 25),
    TOWER("nomad-barrel", "structory_towers:nomad_outpost", 1, 1, 1),
    WARSHIP("ship-lectern", "illagerwarship:illager-warship", 4, 8, 11);

    public final String label;
    private final String template;
    private final BlockPos offset;

    Landmark(String label, String template, int x, int y, int z) {
        this.label = label;
        this.template = template;
        offset = new BlockPos(x, y, z);
    }

    public boolean lectern() { return this != TREASURE && this != TOWER; }

    private static String coord(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos target, boolean legacyShip, Consumer<String> command) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(target.below(), Blocks.STONE.defaultBlockState());
        // MANOR and TREASURE come from the same building. Keep it intact between visits.
        int height = switch (this) {
            case HUT -> 20;
            case MANOR, TREASURE -> 58;
            case MANSION -> 82;
            case TOWER -> 112;
            case WARSHIP -> 146;
        };
        var anchor = target.offset(-16, height, -16);
        // Only the 1.20.1 Fabric pool still generates illager-warship. Newer jars
        // can contain both templates but reference warshipfix in the actual pool.
        boolean fixedShip = this == WARSHIP && !legacyShip;
        String structure = fixedShip ? "illagerwarship:warshipfix" : template;
        var block = fixedShip ? new BlockPos(11, 8, 43) : offset;
        if (this != TREASURE) command.accept("place template " + structure + " " + coord(anchor));
        var source = anchor.offset(block);
        if (!matches(level, source)) throw new IllegalStateException("Unexpected template block in "
                + structure + " at " + block + ": " + level.getBlockState(source));
        command.accept("clone " + coord(source) + " " + coord(source) + " " + coord(target) + " replace");
        if (!matches(level, target)) throw new IllegalStateException("Clone lost " + label);
    }

    public boolean matches(Level level, BlockPos pos) {
        if (!lectern()) return level.getBlockState(pos).is(Blocks.BARREL);
        // The client receives HAS_BOOK. The actual stack is sent when the menu opens.
        return hasBook(level, pos, true) && (!(level instanceof ServerLevel)
                || level.getBlockEntity(pos) instanceof LecternBlockEntity stand && stand.getBook().is(Items.WRITABLE_BOOK));
    }

    private static boolean hasBook(Level level, BlockPos pos, boolean present) {
        var state = level.getBlockState(pos);
        return state.is(Blocks.LECTERN) && state.getValue(LecternBlock.HAS_BOOK) == present;
    }

    public static void use(Minecraft mc, BlockPos target) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, target));
    }

    public static boolean reader(Object screen, AbstractContainerMenu menu) {
        return screen instanceof net.minecraft.client.gui.screens.inventory.LecternScreen
                && menu instanceof net.minecraft.world.inventory.LecternMenu;
    }

    public static void take(Screen screen, String version) {
        for (var child : screen.children()) {
            if (child instanceof Button b && b.active && b.visible
                    && b.getMessage().getString().equals(Component.translatable("lectern.take_book").getString())) {
                HostedInput.click(screen, version, b.getX() + b.getWidth() / 2.0, b.getY() + b.getHeight() / 2.0);
                return;
            }
        }
        throw new IllegalStateException("Missing active Take Book control on the publisher lectern");
    }

    public static boolean taken(Player player, Level level, BlockPos pos) {
        return player.containerMenu == player.inventoryMenu && player.getInventory().countItem(Items.WRITABLE_BOOK) == 1
                && hasBook(level, pos, false) && (!(level instanceof ServerLevel)
                || level.getBlockEntity(pos) instanceof LecternBlockEntity stand && stand.getBook().isEmpty());
    }

    public static int lootSlot(AbstractContainerMenu menu) {
        if (menu.slots.size() != 63) return -1;
        for (int slot = 0; slot < 27; slot++) if (menu.getSlot(slot).hasItem()) return slot;
        return -1;
    }
}
