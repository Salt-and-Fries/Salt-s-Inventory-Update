package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/** Crouch-interact with the real vehicles, then open the publisher's planet selector. */
public enum AstraFlight {
    ROCKET("rocket", 8, 10), ROVER("rover", 16, 18), LANDER("lander", 0, 11);

    public final String name, entity, menu;
    public final int cargo, cells, sample;
    public static final String PLANETS = "earth.terrarium.adastra.client.screens.PlanetsScreen";

    AstraFlight(String kind, int cargo, int cells) {
        this.name = "ada-" + kind;
        this.entity = "ad_astra:" + (cargo == 0 ? "" : "tier_1_") + kind;
        this.menu = "ad_astra:" + kind + "_menu";
        this.cargo = cargo;
        this.cells = cells;
        // The lander's final recovery cell and each vehicle's first cargo cell
        // address inventory index 2, beyond the fuel/return cells.
        this.sample = cargo == 0 ? 10 : 0;
    }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
            "summon " + entity + " " + (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 0.5)
                    + " {NoGravity:1b,Invulnerable:1b,OnGround:1b}");
        // Rover radio and trunk parts share their parent's EntityType.
        var vehicles = level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(0.5),
                e -> entity.equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString())
                        && !e.getClass().getName().endsWith(".VehiclePart"));
        if (vehicles.size() != 1) throw new IllegalStateException("Expected one " + entity + ", found " + vehicles);
        var vehicle = vehicles.get(0);
        try {
            var inventory = (Container) vehicle.getClass().getMethod("inventory").invoke(vehicle);
            inventory.setItem(2, new ItemStack(Items.DIAMOND, 4));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing vehicle inventory", failure);
        }
        return vehicle.getId();
    }

    public boolean contents(AbstractContainerMenu owner, Player player, boolean collected) {
        if (owner.slots.size() != cells + 36 || !menu.equals(BuiltInRegistries.MENU.getKey(owner.getType()).toString())
                || !owner.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        var stack = owner.getSlot(sample).getItem();
        if (collected ? !stack.isEmpty() : !stack.is(Items.DIAMOND) || stack.getCount() != 4) return false;
        int diamonds = 0;
        for (int i = 0; i < 36; ++i) {
            var item = player.getInventory().getItem(i);
            if (item.is(Items.DIAMOND)) diamonds += item.getCount();
        }
        return diamonds == (collected ? 4 : 0);
    }

    public static void planets(ServerPlayer player, ServerLevel level) {
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(player), "adastra planets");
    }

    public static boolean page(Object screen, int index) {
        if (!(screen instanceof AbstractContainerScreen<?> view) || !PLANETS.equals(screen.getClass().getName())
                || !"ad_astra:planets_menu".equals(BuiltInRegistries.MENU.getKey(view.getMenu().getType()).toString()))
            return false;
        try {
            var page = screen.getClass().getDeclaredField("pageIndex");
            page.setAccessible(true);
            return page.getInt(screen) == index;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Planets page", failure);
        }
    }

    public static void selectFirst(Screen screen) {
        try {
            var list = screen.getClass().getDeclaredField("buttons");
            list.setAccessible(true);
            var button = (Button) ((List<?>) list.get(screen)).get(0);
            double x = button.getX() + button.getWidth() / 2.0, y = button.getY() + button.getHeight() / 2.0;
            screen.mouseMoved(x, y);
            for (String method : List.of("mouseClicked", "mouseReleased"))
                Screen.class.getMethod(method, double.class, double.class, int.class).invoke(screen, x, y, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Planets controls", failure);
        }
    }
}
