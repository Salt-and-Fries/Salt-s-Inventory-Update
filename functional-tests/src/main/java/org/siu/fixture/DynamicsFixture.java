package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Original screen coordinates. Native controls, not packet injection, change the menu. */
public record DynamicsFixture(String label, int x, int y, boolean programmer) {
    public static final String BOOK = "integrateddynamics:on_the_dynamics_of_integration";
    public static final String PORTABLE = "integratedterminals:terminal_storage_portable";
    public static final String AMOUNT = "integratedterminals:part_terminal_storage_crafting_option_amount_part";
    public static final String PLAN = "integratedterminals:part_terminal_storage_crafting_plan_part";
    public static final String TERMINAL = "integratedterminals:part_terminal_storage_part";
    public static final String JOBS = "integratedterminals:part_terminal_crafting_jobs";
    public static final String JOB_DETAIL = JOBS + "_plan";

    /** Page numbers restart at zero in each section. */
    public record BookPage(Object section, int page) {}

    // Both manuals use the same 283x180 parchment. Only Dynamics overrides
    // the page-arrow offsets in ScreenInfoBook.
    public record Navigation(String prefix, int next, int previous, int y) {}
    public static final Navigation DYNAMICS = new Navigation("id-", 266, 16, 168);
    public static final Navigation DARKNESS = new Navigation("evil-", 251, 32, 161);

    public static BookPage page(Object screen) {
        try {
            var book = Class.forName("org.cyclops.cyclopscore.infobook.ScreenInfoBook").getDeclaredField("infoBook");
            book.setAccessible(true);
            var api = Class.forName("org.cyclops.cyclopscore.infobook.IInfoBook");
            var state = book.get(screen);
            return new BookPage(api.getMethod("getCurrentSection").invoke(state),
                    (int) api.getMethod("getCurrentPage").invoke(state));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Cyclops book page", failure);
        }
    }

    /** The native manual uses the same parchment, mirrored on the right side.
     * The first 1.21.1 port lost that entire page under a translated clip. */
    public static void checkPages(java.nio.file.Path path, int viewport, double left, double top, boolean contents) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = image.getWidth() / (double) viewport;
            for (int page : new int[]{0, 141}) {
                int parchment = 0, links = 0;
                for (int x = 16; x < 127; x += 3) for (int y = 16; y < 161; y += 3) {
                    int pixel = image.getRGB((int) ((left + page + x) * scale), (int) ((top + y) * scale));
                    int red = (pixel >> 16) & 255, green = (pixel >> 8) & 255, blue = pixel & 255;
                    if (red > 185 && green > 160 && red > blue + 15) parchment++;
                    if (blue > 110 && blue > red + 70 && blue > green + 70) links++;
                }
                if (parchment < 750) throw new IllegalStateException("Missing hosted book page at " + page);
                // Both stock tables of contents have blue chapter links on
                // both pages. The model can move back before the frame does.
                if (contents && links < 15) throw new IllegalStateException("Contents did not repaint at " + page);
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Cannot inspect book frame", failure);
        }
    }

    /** Stock empty glass ranges from gray 132 to 180 with dark tick marks.
     * A missing alpha channel makes the same band nearly white (235 to 255). */
    public static boolean gauge(java.nio.file.Path path, int viewport, double left, double top) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = image.getWidth() / (double) viewport;
            int gray = 0, ticks = 0;
            for (int y = 0; y < 32; y++) for (int x = 0; x < 7; x++) {
                int pixel = image.getRGB((int) ((left + x) * scale), (int) ((top + y) * scale));
                int intensity = pixel & 255;
                if (intensity >= 115 && intensity <= 200) gray++;
                if (intensity < 65) ticks++;
            }
            return gray > 150 && ticks >= 5;
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Cannot inspect gauge", failure);
        }
    }

    public record Page(String label, int x, int y, String target) {}

    public static boolean selected(AbstractContainerMenu menu, int quantity) {
        try {
            var type = menu.getClass();
            String name = (String) type.getMethod("getSelectedTab").invoke(menu);
            var tab = type.getMethod("getTabClient", String.class).invoke(menu, name);
            if (tab == null) return false;
            return (long) tab.getClass().getMethod("getTotalQuantity", int.class).invoke(tab, 0) == quantity;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read storage tab", failure);
        }
    }

    public static boolean crafting(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            String name = (String) type.getMethod("getSelectedTab").invoke(menu);
            Object tab = type.getMethod("getTabCommon", String.class).invoke(menu, name);
            return tab != null && tab.getClass().getSimpleName()
                    .equals("TerminalStorageTabIngredientComponentItemStackCraftingCommon");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read crafting tab", failure);
        }
    }

    /** The native scale button cycles from XY to Y, X and SMALL. */
    public record Scale(String label, boolean narrow, boolean shortGrid) {
        public boolean matches(Object screen) {
            try {
                var type = screen.getClass();
                int width = (int) type.getMethod("getGridXSize").invoke(screen);
                int height = (int) type.getMethod("getGridYSize").invoke(screen);
                // A centered recipe consumes four rows. The terminal keeps at
                // least two ingredient rows even on the five-row SMALL preset.
                int rows = narrow ? 2 : 5;
                return (narrow ? width == 9 * 18 : width > 9 * 18)
                        && (shortGrid ? height == rows * 18 : height > 5 * 18);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing terminal grid dimensions", failure);
            }
        }
    }

    public static final List<Scale> SCALES = List.of(new Scale("idnet-scaley", true, false),
            new Scale("idnet-scalex", false, true), new Scale("idnet-compact", true, true));

    public static Slot craftingCell(AbstractContainerMenu menu, int index) {
        try {
            var type = menu.getClass();
            String name = (String) type.getMethod("getSelectedTab").invoke(menu);
            var cells = (List<?>) type.getMethod("getTabSlots", String.class).invoke(menu, name);
            // Publisher pairs hold a Slot and its callback. Entry zero is the
            // output, then nine ingredients in row-major order and the three
            // variable filters inherited from the ordinary items tab.
            if (cells.size() != 13) throw new IllegalStateException("Unexpected recipe slots " + cells.size());
            return (Slot) ((java.util.Map.Entry<?, ?>) cells.get(index)).getKey();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing terminal crafting tab", failure);
        }
    }

    public static boolean crafted(ServerPlayer player, AbstractContainerMenu menu) {
        return crafting(menu) && player.getInventory().countItem(Items.DIAMOND) == 13
                && player.getInventory().countItem(Items.OAK_LOG) == 0
                && player.getInventory().countItem(Items.OAK_PLANKS) == 4
                && !craftingCell(menu, 0).hasItem() && !craftingCell(menu, 1).hasItem()
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean extracted(ServerPlayer player, ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos.east()) instanceof Container chest && chest.isEmpty()
                && player.getInventory().countItem(Items.DIAMOND) == 13 && player.inventoryMenu.getCarried().isEmpty();
    }

    public static AbstractWidget confirm(Object screen) {
        try {
            var type = Class.forName("org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalStorageCraftingPlan");
            var field = type.getDeclaredField("buttonConfirm");
            field.setAccessible(true);
            return (AbstractWidget) field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing planner confirmation", failure);
        }
    }

    public static boolean delivered(ServerPlayer player, ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos.east()) instanceof Container chest
                && chest.countItem(Items.CHEST) == 1 && chest.countItem(Items.OAK_PLANKS) == 0
                && player.getInventory().countItem(Items.CHEST) == 0
                && player.inventoryMenu.getCarried().isEmpty();
    }

    /** Keep an actual job waiting for output. A barrel accepts the eight
     * ingredients from a processing interface without producing a chest. */
    public static boolean queue(ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var holder = menu.getClass().getMethod("getNetwork").invoke(menu);
            // Forge returns LazyOptional, NeoForge returns Optional directly.
            var network = holder instanceof java.util.Optional<?> value ? value
                    : (java.util.Optional<?>) holder.getClass().getMethod("resolve").invoke(holder);
            var craft = Class.forName("org.cyclops.integratedcrafting.core.CraftingHelpers");
            // Use the only recipe published by the interface. Some releases have
            // the card factory but no separate createRecipeDefinition helper.
            var networkType = Class.forName("org.cyclops.integrateddynamics.api.network.INetwork");
            var crafting = craft.getMethod("getCraftingNetworkChecked", networkType).invoke(null, network.orElseThrow());
            var recipes = (com.google.common.collect.Multimap<?, ?>)
                    Class.forName("org.cyclops.integratedcrafting.api.network.ICraftingNetwork")
                            .getMethod("getRecipeCraftingInterfaces", int.class).invoke(crafting, 0);
            if (recipes.keySet().size() != 1) throw new IllegalStateException("Expected exactly one chest recipe");
            var ids = craft.getMethod("getGlobalCraftingJobIdentifier").invoke(null);
            var schedule = craft.getMethod("calculateAndScheduleCraftingJob",
                    networkType, int.class,
                    Class.forName("org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeDefinition"),
                    int.class, boolean.class, boolean.class, Class.forName(craft.getName() + "$IIdentifierGenerator"),
                    java.util.UUID.class);
            return schedule.invoke(null, network.orElseThrow(), 0, recipes.keySet().iterator().next(),
                    1, false, false, ids, player.getUUID()) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not schedule processing job", failure);
        }
    }

    public static int jobs(AbstractContainerMenu menu) {
        try {
            return ((List<?>) menu.getClass().getMethod("getCraftingJobs").invoke(menu)).size();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not inspect active jobs", failure);
        }
    }

    public static boolean cancelled(AbstractContainerMenu menu, ServerLevel level, BlockPos pos) {
        return jobs(menu) == 0 && level.getBlockEntity(pos.north()) instanceof Container barrel
                && barrel.countItem(Items.OAK_PLANKS) == 8
                && level.getBlockEntity(pos.east()) instanceof Container chest && chest.isEmpty();
    }

    public static AbstractWidget cancel(Object screen) {
        String label = net.minecraft.network.chat.Component.translatable(
                "gui.integratedterminals.terminal_crafting_job.craftingplan.cancel").getString();
        for (var child : ((net.minecraft.client.gui.screens.Screen) screen).children())
            if (child instanceof AbstractWidget widget && widget.visible && widget.active
                    && label.equals(widget.getMessage().getString())) return widget;
        return null;
    }

    /** Find the recipe entry among the stored ingredients even when sort order changes. */
    public static int chestOption(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            String name = (String) type.getMethod("getSelectedTab").invoke(menu);
            var tab = type.getMethod("getTabClient", String.class).invoke(menu, name);
            if (tab == null) return -1;
            int channel = (int) type.getMethod("getSelectedChannel").invoke(menu);
            var slots = (List<?>) tab.getClass().getMethod("getSlots", int.class, int.class, int.class)
                    .invoke(tab, channel, 0, 9);
            for (int i = 0; i < slots.size(); i++) {
                if (slots.get(i).getClass().getSimpleName().equals("TerminalStorageSlotIngredientCraftingOption")) return i;
            }
            return -1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect network crafting options", failure);
        }
    }

    public static final String NOTE = "// salt";
    public static final String SAVED = NOTE + "!";

    public static boolean hasFocusMode(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2") || version.equals("26.3");
    }

    public static AbstractWidget editorWidget(Object screen, boolean toolbar) {
        return editorControl(screen, toolbar ? "buttonFocus" : "textArea");
    }

    // Basic upstream versions consume characters in EditBox's hidden buffer.
    // Verify that defect on the original client, then use its working paste
    // shortcut to exercise the same immediate close and disk reload.
    public static boolean missedEdit(Screen editor, AbstractContainerMenu menu) {
        var field = (EditBox) editorWidget(editor, false);
        return field.isFocused() && field.getCursorPosition() == NOTE.length() && selectedFile(menu, "");
    }

    public static void pasteScript(Screen screen, String version, String text) {
        HostedInput.requireHostedDisplay();
        var keyboard = Minecraft.getInstance().keyboardHandler;
        var previous = keyboard.getClipboard();
        try {
            keyboard.setClipboard(text);
            boolean classic = CreativeInput.classic(version);
            Runnable paste = () -> CreativeInput.tap(screen, com.mojang.blaze3d.platform.InputConstants.KEY_V, classic, 2);
            if (classic) HostedInput.control(version, paste);
            else paste.run();
        } finally {
            keyboard.setClipboard(previous);
        }
    }

    public static AbstractWidget scriptDialog(Object screen) {
        return editorChild(screen, "WidgetDialog");
    }

    public static AbstractWidget findButton(Object screen) {
        // The third icon is Find. Measure from Undo after focus-mode layout.
        var first = editorControl(screen, "buttonUndo");
        for (var child : ((Screen) screen).children())
            if (child instanceof AbstractWidget widget && widget.visible && widget.getClass() == first.getClass()
                    && widget.getY() == first.getY() && widget.getX() == first.getX() + first.getWidth() * 2)
                return widget;
        throw new IllegalStateException("Missing script Find button");
    }

    public static AbstractWidget closeFind(Object screen) {
        return editorControl(editorChild(screen, "WidgetSearchBar"), "buttonClose");
    }

    public static boolean scriptSearch(Object screen, String value) {
        var bar = editorChild(screen, "WidgetSearchBar");
        return value == null ? bar == null : bar != null && ((EditBox) editorControl(bar, "input")).getValue().equals(value);
    }

    public static boolean saltSelected(Object screen) {
        var text = editorWidget(screen, false);
        try {
            int a = (int) text.getClass().getMethod("getSelectionPos").invoke(text);
            int b = (int) text.getClass().getMethod("getCursorPos").invoke(text);
            return Math.min(a, b) == NOTE.indexOf("salt") && Math.max(a, b) == NOTE.length();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing script selection", failure);
        }
    }

    private static AbstractWidget editorChild(Object screen, String type) {
        for (var child : ((Screen) screen).children())
            if (child instanceof AbstractWidget widget && widget.visible
                    && widget.getClass().getSimpleName().equals(type)) return widget;
        return null;
    }

    public static AbstractWidget dialogButton(Object screen, boolean confirm) {
        return editorControl(scriptDialog(screen), confirm ? "buttonConfirm" : "buttonCancel");
    }

    public static void typeFilename(Screen target, Object editor, boolean classic) {
        var input = (EditBox) editorControl(scriptDialog(editor), "input");
        try {
            CreativeInput.replace(target, input, "salt.js", classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot type the new script name", failure);
        }
    }

    private static AbstractWidget editorControl(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return (AbstractWidget) field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing editor control", failure);
        }
    }

    public static boolean inFocusMode(Object screen) {
        try {
            return (boolean) screen.getClass().getMethod("isFocusMode").invoke(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing editor focus state", failure);
        }
    }

    public static boolean selectedFile(AbstractContainerMenu menu, String text) {
        try {
            return menu.getClass().getMethod("getActiveScriptPath").invoke(menu) != null
                    && text.equals(menu.getClass().getMethod("getActiveScript").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read active script", failure);
        }
    }

    public static boolean created(AbstractContainerMenu menu) {
        return disk(menu, null);
    }

    public static boolean disk(AbstractContainerMenu menu, String text) {
        return disk(menu, text, null);
    }

    public static boolean retainedScript(AbstractContainerMenu menu, boolean renamed) {
        return renamed ? disk(menu, SAVED + "x", "salt.js") : disk(menu, SAVED);
    }

    private static boolean disk(AbstractContainerMenu menu, String text, String filename) {
        try {
            var entries = (java.util.Map<?, ?>) menu.getClass().getMethod("getLastScripts").invoke(menu);
            return entries.size() == 1 && entries.values().iterator().next() instanceof java.util.Map<?, ?> files
                    && files.size() == 1 && (text == null || files.containsValue(text))
                    && (filename == null || filename.equals(files.keySet().iterator().next().toString()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect connected drive", failure);
        }
    }

    public static List<Page> pages(String label) {
        return switch (label) {
            case "idnet-integrateddynamics-part_block_reader" -> List.of(
                    new Page("idnet-settings", -11, 9, "integrateddynamics:part_settings"),
                    new Page("idnet-back-reader", 186, 14, "integrateddynamics:part_reader"),
                    new Page("idnet-offsets", -11, 29, "integrateddynamics:part_offset"),
                    new Page("idnet-offsets-back", 186, 14, "integrateddynamics:part_reader"));
            case "idnet-integratedtunnels-part_importer_item" -> List.of(
                    new Page("idnet-aspects", 121, 25, "integrateddynamics:aspect_settings"),
                    new Page("idnet-back-importer", 13, 10, "integrateddynamics:part_writer"));
            case "idnet-integratedcrafting-part_interface_crafting" -> List.of(
                    new Page("idnet-interface", 162, 10, "integratedcrafting:part_interface_crafting_settings"));
            case "idnet-integratedcrafting-part_interface_crafting_attuned" -> List.of(
                    new Page("idnet-attuned-offsets", -11, 29,
                            "integratedcrafting:part_interface_crafting_attuned_offsets"));
            default -> List.of();
        };
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label,
                             Block block, Function<String, Item> items) {
        level.removeBlock(pos, false);
        level.removeBlock(pos.east(), false);
        var north = level.getBlockState(pos.north());
        if (north.is(Blocks.CRAFTING_TABLE) || north.is(Blocks.BARREL)) level.removeBlock(pos.north(), false);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        String itemId = switch (label) {
            case "idnet-request", "idnet-jobs" -> {
                boolean processing = label.equals("idnet-jobs");
                setBlock(player, level, pos.north(), processing ? Blocks.BARREL : Blocks.CRAFTING_TABLE);
                setBlock(player, level, pos.east(), Blocks.CHEST);
                ((Container) level.getBlockEntity(pos.east())).setItem(0, new ItemStack(Items.OAK_PLANKS, 8));
                yield "integratedterminals:part_terminal_" + (processing ? "crafting_job" : "storage");
            }
            case "idnet-stocked" -> {
                player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
                setBlock(player, level, pos.east(), Blocks.CHEST);
                ((Container) level.getBlockEntity(pos.east())).setItem(0, new ItemStack(Items.DIAMOND, 13));
                yield "integratedterminals:part_terminal_storage";
            }
            case "idnet-disk" -> {
                setBlock(player, level, pos.east(), Block.byItem(items.apply("integratedscripting:scripting_drive")));
                var drive = level.getBlockEntity(pos.east());
                try {
                    ((Container) drive.getClass().getMethod("getInventory").invoke(drive))
                            .setItem(0, new ItemStack(items.apply("integratedscripting:scripting_disk")));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Missing scripting drive inventory", failure);
                }
                yield "integratedscripting:part_terminal_scripting";
            }
            default -> label.substring("idnet-".length()).replace('-', ':');
        };
        setBlock(player, level, pos, block);
        if (itemId.endsWith(":scripting_drive")) return;
        boolean card = label.equals("idnet-request") || label.equals("idnet-jobs");
        if (label.equals("idnet-stocked") || card)
            mount(player, pos, Direction.EAST, "integratedtunnels:part_interface_item", items);
        if (card) {
            mount(player, pos, Direction.NORTH, "integratedcrafting:part_interface_crafting", items);
            prepareChestCard(level, pos, items);
        }
        // The cable itself opens nothing. The client must raycast the west face.
        mount(player, pos, Direction.WEST, itemId, items);
    }

    private static void prepareChestCard(ServerLevel level, BlockPos pos, Function<String, Item> items) {
        try {
            var card = chestCard(level, items);
            if (card.isEmpty()) throw new IllegalStateException("Chest recipe card is empty");
            var state = partState(level, pos, Direction.NORTH);
            var inventory = state.getClass().getMethod("getInventoryVariables").invoke(state);
            ((Container) inventory).setItem(0, card);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not seed crafting interface", failure);
        }
    }

    private static ItemStack chestCard(ServerLevel level, Function<String, Item> items)
            throws ReflectiveOperationException {
        var id = BuiltInRegistries.ITEM.getKey(Items.CHEST);
        Class<?> helper;
        try {
            helper = Class.forName("org.cyclops.integratedcrafting.gametest.GameTestHelpersIntegratedCrafting");
        } catch (ClassNotFoundException noFactory) {
            // Forge 1.20.1 predates the factory. Use the actual shaped recipe,
            // including its empty centre and all accepted plank alternatives.
            var recipes = Level.class.getMethod("getRecipeManager").invoke(level);
            var entry = (java.util.Optional<?>) recipes.getClass().getMethod("byKey", id.getClass()).invoke(recipes, id);
            var converter = Class.forName("org.cyclops.commoncapabilities.modcompat.vanilla.capability.recipehandler.VanillaRecipeTypeRecipeHandler");
            var definition = converter.getMethod("recipeToRecipeDefinition",
                    Class.forName("net.minecraft.world.item.crafting.Recipe"), Level.class)
                    .invoke(null, entry.orElseThrow(), level);
            String mod = "org.cyclops.integrateddynamics.";
            var types = Class.forName(mod + "core.evaluate.variable.ValueTypes");
            var recipe = Class.forName(mod + "core.evaluate.variable.ValueObjectTypeRecipe$ValueRecipe")
                    .getMethod("of", Class.forName("org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeDefinition"))
                    .invoke(null, definition);
            var facade = Class.forName(mod + "core.item.ValueTypeVariableFacade")
                    .getConstructor(boolean.class, Class.forName(mod + "api.evaluate.variable.IValueType"),
                            Class.forName(mod + "api.evaluate.variable.IValue"))
                    .newInstance(true, types.getField("OBJECT_RECIPE").get(null), recipe);
            var registry = Class.forName(mod + "core.item.VariableFacadeHandlerRegistry");
            return (ItemStack) registry.getMethod("writeVariableFacadeItem", ItemStack.class,
                            Class.forName(mod + "api.item.IVariableFacade"), Class.forName(mod + "api.item.IVariableFacadeHandler"))
                    .invoke(registry.getMethod("getInstance").invoke(null), new ItemStack(items.apply("integrateddynamics:variable")),
                            facade, types.getField("REGISTRY").get(null));
        }
        return (ItemStack) helper.getMethod("createVariableForRecipe", Level.class, RecipeType.class, id.getClass())
                .invoke(null, level, RecipeType.CRAFTING, id);
    }

    private static Object partState(ServerLevel level, BlockPos pos, Direction side)
            throws ReflectiveOperationException {
        var parts = Class.forName("org.cyclops.integrateddynamics.core.helper.PartHelpers");
        // Forge's first argument is BlockGetter. NeoForge narrows it to Level.
        var lookup = java.util.Arrays.stream(parts.getMethods())
                .filter(method -> method.getName().equals("getPartContainerChecked") && method.getParameterCount() == 3)
                .filter(method -> method.getParameterTypes()[0].isInstance(level)
                        && method.getParameterTypes()[1] == BlockPos.class && method.getParameterTypes()[2] == Direction.class)
                .findFirst().orElseThrow(() -> new NoSuchMethodException("Missing level-based part lookup"));
        var cable = lookup.invoke(null, level, pos, side);
        return Class.forName("org.cyclops.integrateddynamics.api.part.IPartContainer")
                .getMethod("getPartState", Direction.class).invoke(cable, side);
    }

    private static void setBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
    }

    public static void prepareTool(ServerPlayer player, ServerLevel level, BlockPos pos,
                                   ItemStack tool, Function<String, Item> items) {
        boolean portable = tool.is(items.apply(PORTABLE));
        String part = portable ? "part_connector_omni_directional" : "part_block_reader";
        place(player, level, pos, "idnet-integrateddynamics-" + part,
                Block.byItem(items.apply("integrateddynamics:cable")), items);
        if (portable) return;
        // The wrench opens only after copying a real part in configuration mode.
        try {
            // The publisher omits defaults from the snapshot. A freshly
            // mounted reader has nothing to copy until settings are changed.
            var state = partState(level, pos, Direction.WEST);
            var settings = Class.forName("org.cyclops.integrateddynamics.api.part.IPartState");
            settings.getMethod("setUpdateInterval", int.class).invoke(state, 17);
            settings.getMethod("setChannel", int.class).invoke(state, 2);
            var wrench = tool.getItem();
            var mode = Class.forName("org.cyclops.integrateddynamics.item.ItemWrench$Mode");
            wrench.getClass().getMethod("setMode", ItemStack.class, mode)
                    .invoke(wrench, tool, mode.getField("CONFIG").get(null));
            var type = Class.forName("org.cyclops.integrateddynamics.api.part.PartPos");
            var partPos = type.getMethod("of", net.minecraft.world.level.Level.class, BlockPos.class, Direction.class)
                    .invoke(null, level, pos, Direction.WEST);
            wrench.getClass().getMethod("copyPartConfig", ItemStack.class,
                    net.minecraft.world.entity.player.Player.class, type).invoke(wrench, tool, player, partPos);
            var snapshots = Class.forName("org.cyclops.integrateddynamics.core.helper.PartConfigHelpers");
            var registry = Class.forName("net.minecraft.core.HolderLookup$Provider");
            if (((java.util.Optional<?>) snapshots.getMethod("getSnapshot", registry, ItemStack.class)
                    .invoke(null, level.registryAccess(), tool)).isEmpty())
                throw new IllegalStateException("Reader configuration snapshot was empty");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not copy the reader configuration", failure);
        }
    }

    public static void link(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, HostedInput.hit(client, pos));
    }

    public static boolean linked(ItemStack stack) {
        try {
            return (int) stack.getItem().getClass().getMethod("getGroupId", ItemStack.class).invoke(null, stack) >= 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing portable connector group", failure);
        }
    }

    private static void mount(ServerPlayer player, BlockPos pos, Direction side, String itemId, Function<String, Item> items) {
        var part = new ItemStack(items.apply(itemId));
        player.setItemInHand(InteractionHand.MAIN_HAND, part);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(side.getStepX() * 0.2, 0, 0), side, pos, false);
        try {
            if (!part.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction())
                throw new IllegalStateException("Cannot mount " + itemId);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.inventoryMenu.broadcastFullState();
        }
    }

    public static List<DynamicsFixture> actions(String menu) {
        return switch (menu) {
            case "id-delay" -> List.of(new DynamicsFixture("id-interval", 105, 104, false),
                    new DynamicsFixture("id-capacity", 105, 128, false));
            case "id-logic_programmer", "id-portable_logic_programmer" ->
                    List.of(new DynamicsFixture(menu + "-item", 45, 26, true));
            default -> List.of();
        };
    }

    public boolean matches(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            if (programmer) {
                var selected = type.getMethod("getActiveElement").invoke(menu);
                if (selected == null) return false;
                var expected = Class.forName("org.cyclops.integrateddynamics.core.evaluate.variable.ValueTypes")
                        .getField("OBJECT_ITEMSTACK").get(null);
                return selected.getClass().getMethod("getValueType").invoke(selected) == expected;
            }
            return Integer.valueOf(2).equals(type.getMethod("getLastUpdateValue").invoke(menu))
                    && Integer.valueOf(label.equals("id-capacity") ? 6 : 5)
                    .equals(type.getMethod("getLastCapacityValue").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Integrated Dynamics control " + label, failure);
        }
    }
}
