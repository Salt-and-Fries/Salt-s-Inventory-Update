package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** The fixture unlocks magic on the logical server through each release's own API. */
public final class MagicaFixture {
    public static final String BAG = "arsmagicalegacy:rune_bag";
    public static final String BOOK = "arsmagicalegacy:spell_book";
    public static final String ARCANE = "arsmagicalegacy:arcane_spell_book";
    public static final String TABLE = "arsmagicalegacy:inscription_table";
    public static final String OBELISK = "arsmagicalegacy:obelisk";

    private MagicaFixture() {}

    public static String insert(String version, String id) {
        return id.equals(BAG) ? version.equals("1.20.1") ? "arsmagicalegacy:white_rune" : "arsmagicalegacy:black_rune"
                : "arsmagicalegacy:spell";
    }

    public static boolean book(String id) { return BOOK.equals(id) || ARCANE.equals(id); }

    public static void held(ServerPlayer player, String version, String id, Function<String, Item> items) {
        unlock(player, version);
        player.getInventory().setItem(9, new ItemStack(items.apply(insert(version, id))));
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, Block block,
                             String id, String version) {
        unlock(player, version);
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        var state = block.defaultBlockState();
        // A right half is the controller. Its onPlace creates the left half.
        if (TABLE.equals(id)) state = block.getStateDefinition().getPossibleStates().stream()
                .filter(s -> s.getProperties().stream().anyMatch(p -> p.getName().equals("half")
                        && s.getValue(p).toString().equalsIgnoreCase("right"))).findFirst().orElseThrow();
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
    }

    public static boolean named(ServerLevel level, BlockPos pos, String version) {
        var table = level.getBlockEntity(pos);
        if (table == null) return false;
        try {
            Object value;
            if (version.equals("1.20.1")) {
                value = table.getClass().getMethod("getSpellName").invoke(table);
            } else {
                var data = table.getClass().getMethod("getMenuData").invoke(table);
                value = ((java.util.Optional<?>) data.getClass().getMethod("name").invoke(data)).orElse(null);
            }
            return value instanceof net.minecraft.network.chat.Component name && name.getString().equals("Arcana");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect native inscription", ex);
        }
    }

    private static void unlock(ServerPlayer player, String version) {
        try {
            if (version.equals("1.20.1")) {
                Class<?> api = Class.forName("com.github.minecraftschurlimods.arsmagicalegacy.common.magic.MagicHelper");
                Object helper = api.getMethod("instance").invoke(null);
                if (!(boolean) api.getMethod("knowsMagic", Player.class).invoke(helper, player))
                    api.getMethod("setLevel", Player.class, int.class).invoke(helper, player, 1);
            } else {
                var api = Class.forName("at.minecraftschurli.mods.arsmagicalegacy.api.ArsMagicaApi");
                var access = api.getMethod("magicHelper");
                Object helper = access.invoke(null);
                Class<?> type = access.getReturnType();
                if (!(boolean) type.getMethod("knowsMagic", Player.class).invoke(helper, player))
                    type.getMethod("initiateMagic", Player.class).invoke(helper, player);
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to initiate magic", ex);
        }
    }
}
