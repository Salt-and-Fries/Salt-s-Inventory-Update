package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;


import com.salts_inventory_update.api.client.desktop.DesktopHudApi;
import com.salts_inventory_update.api.client.desktop.DesktopHudContext;
import com.salts_inventory_update.api.client.desktop.DesktopHudLayout;
import com.salts_inventory_update.api.client.desktop.DesktopHudSlot;
import net.minecraft.ChatFormatting;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.util.Pair;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.input.CharacterEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.recipebook.BlastingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SmeltingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SmokingRecipeBookComponent;
import com.salts_inventory_update.api.client.input.KeyEvent;
import net.minecraft.client.model.geom.ModelLayers;
import com.salts_inventory_update.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.player.inventory.Hotbar;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import com.salts_inventory_update.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import com.salts_inventory_update.api.desktop.DesktopMerchantAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowHandle;
import com.salts_inventory_update.api.client.desktop.DesktopWindowOptions;
import com.salts_inventory_update.api.client.desktop.DesktopWindowPresentation;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSurface;
import com.salts_inventory_update.api.client.desktop.DesktopSurfaceMode;
import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopViewportPolicy;
import com.salts_inventory_update.api.client.desktop.DesktopWindowAction;
import com.salts_inventory_update.api.client.desktop.DesktopWindowState;
import com.salts_inventory_update.api.client.desktop.DesktopWindowTasks;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopControllerTarget;
import com.salts_inventory_update.api.client.desktop.DesktopChromeMetrics;
import com.salts_inventory_update.api.client.desktop.DesktopWindowDecoration;
import com.salts_inventory_update.api.client.desktop.DesktopControlState;
import com.salts_inventory_update.api.client.desktop.DesktopWindowControl;
import com.salts_inventory_update.api.client.desktop.DesktopWindowEnvironment;
import com.salts_inventory_update.api.client.desktop.DesktopGestureEvent;
import com.salts_inventory_update.api.client.desktop.DesktopGesturePhase;
import com.salts_inventory_update.api.client.desktop.DesktopGestureSnapshot;
import com.salts_inventory_update.api.client.desktop.DesktopSlotPreview;
import com.salts_inventory_update.api.client.desktop.DesktopPopup;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopResizePolicy;
import com.salts_inventory_update.api.client.desktop.DesktopSlotContext;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopCreativeGrid;
import com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition;
import com.salts_inventory_update.api.client.desktop.DesktopWindowLookupContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSize;
import com.salts_inventory_update.api.client.desktop.widget.DesktopTextBoxState;
import com.salts_inventory_update.api.client.desktop.widget.DesktopWidgets;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSearchOverlay;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserCategory;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSortStage;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserView;
import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.internal.desktop.PhysicalSlotKey;
import com.salts_inventory_update.internal.desktop.RecipeSourcePool;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.mixin.client.MenuScreensAccessor;
import com.salts_inventory_update.mixin.client.RecipeBookComponentAccessor;
import com.salts_inventory_update.mixin.client.RecipeBookPageAccessor;
import com.salts_inventory_update.mixin.client.OverlayRecipeComponentAccessor;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.network.DesktopPackets.DesktopCustomPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopGhostRecipePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopMerchantOffersPayload;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class InventoryDesktopScreen extends Screen implements MenuAccess {
    private boolean contextualTypeCodepoint(int codepoint, int modifiers) {
        if (!Character.isValidCodePoint(codepoint)) return false;
        boolean consumed=false;
        for(char character:Character.toChars(codepoint))consumed |= this.charTyped(new CharacterEvent(character,modifiers));
        return consumed;
    }

    private static boolean contextualUsable(ItemStack stack) { return !stack.isDamaged() && !stack.isEnchanted() && !stack.has(DataComponents.CUSTOM_NAME); }

    private static boolean contextualFuel(ItemStack stack) {
        var client=Minecraft.getInstance();
        return net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.isFuel(stack);
    }

    private static long apiResourceRevision;
    private static final boolean JEI_TRANSFER_DEBUG = Boolean.getBoolean("salts_inventory_update.jeiTransferDebug");
    private static final int TOP_BAR_HEIGHT = 16;
    static final int SLOT_SIZE = 18;
    private static final int SLOT_ITEM_SIZE = 16;
    private static final int CONTROL_SIZE = 11;
    private static final long CONTROL_TOOLTIP_DELAY_MS = 1_000L;
    private static final long PENDING_PICKUP_ALL_TIMEOUT_MS = 2_000L;
    private static final long PENDING_QUICK_MOVE_ALL_TIMEOUT_MS = 2_000L;
    private static final int CONTROL_GAP = 3;
    private static final int CONTROL_RIGHT_EXTRA_INSET = 2;
    private static final int TITLE_LEFT_PADDING = 6;
    private static final int TITLE_TO_CONTROLS_GAP = 6;
    private static final int CONTROL_POPUP_PADDING = 4;
    private static final int INVENTORY_DEFAULT_COLUMNS = 9;
    private static final int INVENTORY_DEFAULT_VISIBLE_ROWS = 3;
    private static final int INVENTORY_MAX_AUTO_VISIBLE_ROWS = 8;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int OFFHAND_CONTAINER_SLOT = 40;
    private static final int OFFHAND_MENU_SLOT_FALLBACK = 45;
    private static final int OFFHAND_HOTBAR_GAP = 11;
    private static final int INVENTORY_HOTBAR_GAP = 4;
    private static final int INVENTORY_HOTBAR_WIDTH = HOTBAR_SLOT_COUNT * SLOT_SIZE;
    private static final int INVENTORY_HOTBAR_RESERVED_HEIGHT = INVENTORY_HOTBAR_GAP + SLOT_SIZE;
    private static final int WINDOW_CONTENT_PADDING = 8;
    private static final int SCROLLBAR_WIDTH = 14;
    private static final int SCROLLBAR_THUMB_WIDTH = 12;
    private static final int SCROLLBAR_THUMB_HEIGHT = 15;
    private static final int SCROLLBAR_INSET = 1;
    private static final int SCROLLBAR_RIGHT_INSET = -2;
    private static final int SCROLLBAR_RESERVED_WIDTH = SCROLLBAR_WIDTH - 2;
    private static final int MIN_CONTAINER_WIDTH = 128;
    private static final int MIN_CONTAINER_HEIGHT = 64;
    private static final int LEGACY_MENU_SESSION = -1;
    private static final ResourceLocation WINDOW_TEXTURE = WindowedInventoryClient.id("textures/gui/window.png");
    private static final ResourceLocation WINDOW_CONTROLS_TEXTURE = WindowedInventoryClient.id("textures/gui/window_controls_native_view.png");
    private static final ResourceLocation SLOT_TEXTURE = WindowedInventoryClient.id("textures/gui/slots.png");
    private static final ResourceLocation CONTAINER_WIDGETS_TEXTURE = WindowedInventoryClient.id("textures/gui/container_widgets.png");
    private static final ResourceLocation CHARACTER_CRAFT_ARROW_TEXTURE = WindowedInventoryClient.id("textures/gui/character_crafting_arrow.png");
    private static final ResourceLocation ANVIL_HAMMER_TEXTURE = WindowedInventoryClient.id("textures/gui/anvil_hammer.png");
    private static final ResourceLocation SMITHING_HAMMER_TEXTURE = WindowedInventoryClient.id("textures/gui/smithing_hammer.png");
    private static final ResourceLocation GRINDSTONE_TEXTURE = WindowedInventoryClient.id("textures/gui/grindstone_sprite.png");
    private static final ResourceLocation STONECUTTER_CONTAINER_TEXTURE = WindowedInventoryClient.id("textures/gui/stonecutter_container.png");
    private static final ResourceLocation LOOM_INPUTS_TEXTURE = WindowedInventoryClient.id("textures/gui/loom_inputs.png");
    private static final ResourceLocation LOOM_OPTIONS_TEXTURE = WindowedInventoryClient.id("textures/gui/loom_options.png");
    private static final ResourceLocation LOOM_PREVIEW_TEXTURE = WindowedInventoryClient.id("textures/gui/loom_preview.png");
    private static final ResourceLocation CRAFTER_SLOT_TEXTURE = WindowedInventoryClient.id("textures/gui/crafter_slot.png");
    private static final ResourceLocation CRAFTER_DISABLED_SLOT_TEXTURE = WindowedInventoryClient.id("textures/gui/crafter_disabled_slot.png");
    private static final ResourceLocation CRAFTER_OUTPUT_DISPLAY_TEXTURE = WindowedInventoryClient.id("textures/gui/crafter_output_display.png");
    private static final ResourceLocation CRAFTER_POWERED_REDSTONE_TEXTURE = WindowedInventoryClient.id("textures/gui/crafter_powered_redstone.png");
    private static final ResourceLocation CRAFTER_UNPOWERED_REDSTONE_TEXTURE = WindowedInventoryClient.id("textures/gui/crafter_unpowered_redstone.png");
    private static final ResourceLocation BEACON_UI_TEXTURE = WindowedInventoryClient.id("textures/gui/beacon_ui.png");
    private static final ResourceLocation BREWING_UI_SLOTS_TEXTURE = WindowedInventoryClient.id("textures/gui/brewing_ui_slots.png");
    private static final ResourceLocation CARTOGRAPHY_PLUS_TEXTURE = WindowedInventoryClient.id("textures/gui/plus.png");
    private static final ResourceLocation LARGE_SLOT_TEXTURE = WindowedInventoryClient.id("textures/gui/large_slot.png");
    private static final ResourceLocation CREATIVE_SEARCH_BAR_TEXTURE = WindowedInventoryClient.id("textures/gui/search_bar.png");
    private static final ResourceLocation CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE = WindowedInventoryClient.id("textures/gui/scroll_bar_behind.png");
    private static final ResourceLocation INCREASE_INVENTORY_BUTTON_TEXTURE = WindowedInventoryClient.id("textures/gui/increase_inventory_button.png");
    private static final ResourceLocation MODEL_DISPLAY_TEXTURE = WindowedInventoryClient.id("textures/gui/3d_model_display.png");
    private static final ResourceLocation WINDOW_BACKGROUND_DYNAMIC_TEXTURE = WindowedInventoryClient.id("textures/gui/window_background_dynamic.png");
    private static final ResourceLocation HOTBAR_OFFHAND_LEFT_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final ResourceLocation INVENTORY_EFFECT_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("container/inventory/effect_background_large");
    private static final int WINDOW_TEXTURE_SIZE = 11;
    private static final int WINDOW_EDGE_SIZE = 5;
    private static final int LINK_CONTROL_TEXTURE_COLUMN = 9;
    private static final int SORT_CONTROL_TEXTURE_COLUMN = 10;
    private static final int INVENTORY_SORT_CONTROL_TEXTURE_COLUMN = 1;
    private static final int FORCE_SORT_CONTROL_TEXTURE_COLUMN = 11;
    private static final int CONTROL_TEXTURE_WIDTH = CONTROL_SIZE * 13;
    private static final int CONTROL_TEXTURE_HEIGHT = CONTROL_SIZE * 3;
    private static final int SLOT_TEXTURE_WIDTH = SLOT_SIZE * 2;
    private static final int SLOT_TEXTURE_HEIGHT = SLOT_SIZE;
    private static final int CONTAINER_WIDGETS_TEXTURE_WIDTH = 48;
    private static final int CONTAINER_WIDGETS_TEXTURE_HEIGHT = 30;
    private static final int ANVIL_HAMMER_TEXTURE_SIZE = 30;
    private static final int SMITHING_HAMMER_TEXTURE_WIDTH = 30;
    private static final int SMITHING_HAMMER_TEXTURE_HEIGHT = 31;
    private static final int GRINDSTONE_TEXTURE_WIDTH = 54;
    private static final int GRINDSTONE_TEXTURE_HEIGHT = 56;
    private static final int STONECUTTER_CONTAINER_TEXTURE_WIDTH = 81;
    private static final int STONECUTTER_CONTAINER_TEXTURE_HEIGHT = 56;
    private static final int LOOM_INPUTS_TEXTURE_WIDTH = 50;
    private static final int LOOM_INPUTS_TEXTURE_HEIGHT = 55;
    private static final int LOOM_OPTIONS_TEXTURE_WIDTH = 73;
    private static final int LOOM_OPTIONS_TEXTURE_HEIGHT = 58;
    private static final int LOOM_PREVIEW_TEXTURE_WIDTH = 20;
    private static final int LOOM_PREVIEW_TEXTURE_HEIGHT = 40;
    private static final int CRAFTER_SLOT_TEXTURE_SIZE = 18;
    private static final int CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE = 26;
    private static final int CRAFTER_REDSTONE_TEXTURE_SIZE = 16;
    private static final int BEACON_UI_TEXTURE_WIDTH = 216;
    private static final int BEACON_UI_TEXTURE_HEIGHT = 123;
    private static final int BREWING_UI_SLOTS_TEXTURE_WIDTH = 103;
    private static final int BREWING_UI_SLOTS_TEXTURE_HEIGHT = 60;
    private static final int CARTOGRAPHY_PLUS_TEXTURE_SIZE = 13;
    private static final int LARGE_SLOT_TEXTURE_SIZE = 26;
    private static final int LARGE_SLOT_ITEM_OFFSET = 5;
    private static final int INCREASE_INVENTORY_BUTTON_TEXTURE_WIDTH = 36;
    private static final int INCREASE_INVENTORY_BUTTON_TEXTURE_HEIGHT = 18;
    private static final int INCREASE_INVENTORY_BUTTON_FRAME_SIZE = 18;
    private static final int ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE = 3;
    private static final int WIDGET_FLAME_EMPTY_X = 0;
    private static final int WIDGET_FLAME_EMPTY_Y = 0;
    private static final int WIDGET_FLAME_FULL_X = 14;
    private static final int WIDGET_FLAME_FULL_Y = 0;
    private static final int WIDGET_FLAME_WIDTH = 14;
    private static final int WIDGET_FLAME_HEIGHT = 14;
    private static final int WIDGET_ARROW_EMPTY_X = 0;
    private static final int WIDGET_ARROW_EMPTY_Y = 14;
    private static final int WIDGET_ARROW_FULL_X = 24;
    private static final int WIDGET_ARROW_FULL_Y = 14;
    private static final int WIDGET_ARROW_WIDTH = 24;
    private static final int WIDGET_ARROW_HEIGHT = 16;
    private static final int RECIPE_BOOK_WIDTH = 147;
    private static final int RECIPE_BOOK_HEIGHT = 166;
    private static final int RECIPE_BOOK_TAB_LEFT_OVERHANG = 30;
    private static final int RECIPE_BOOK_BUTTON_WIDTH = 20;
    private static final int RECIPE_BOOK_BUTTON_HEIGHT = 18;
    private static final long DOUBLE_CLICK_WINDOW_MS = 250L;
    private static final int RECIPE_BOOK_GAP = 4;
    private static final int CHARACTER_WINDOW_WIDTH = 176;
    private static final int CHARACTER_BOTTOM_PADDING = 4;
    private static final int CHARACTER_WINDOW_HEIGHT = TOP_BAR_HEIGHT + 82 + CHARACTER_BOTTOM_PADDING;
    private static final int CHARACTER_CONTENT_MARGIN = 0;
    private static final DesktopWindowSurface CHARACTER_API_SURFACE = new DesktopWindowSurface(DesktopSurfaceMode.SALT,
        new com.salts_inventory_update.api.client.desktop.DesktopInsets(0, TOP_BAR_HEIGHT, 0, CHARACTER_BOTTOM_PADDING),
        true, List.of(), DesktopViewportPolicy.CLAMP);
    private static final int CHARACTER_ARMOR_X = 8;
    private static final int CHARACTER_ARMOR_Y = 8;
    private static final int CHARACTER_MODEL_X = 25;
    private static final int CHARACTER_MODEL_Y = 7;
    private static final int CHARACTER_MODEL_WIDTH = 51;
    private static final int CHARACTER_MODEL_HEIGHT = 72;
    private static final int CHARACTER_MODEL_SCALE = 30;
    private static final int CHARACTER_OFFHAND_X = 77;
    private static final int CHARACTER_OFFHAND_Y = 62;
    private static final int CHARACTER_CRAFT_X = 98;
    private static final int CHARACTER_CRAFT_Y = 18;
    private static final int CHARACTER_CRAFT_ARROW_X = 135;
    private static final int CHARACTER_CRAFT_ARROW_Y = 28;
    private static final int CHARACTER_CRAFT_ARROW_SIZE = 16;
    private static final int CHARACTER_CRAFT_RESULT_X = 154;
    private static final int CHARACTER_CRAFT_RESULT_Y = 28;
    private static final int CHARACTER_RECIPE_BUTTON_X = 104;
    private static final int CHARACTER_RECIPE_BUTTON_Y = 61;
    private static final int CHARACTER_EFFECT_GAP = 4;
    private static final int CHARACTER_EFFECT_WIDTH = 120;
    private static final int CHARACTER_EFFECT_HEIGHT = 32;
    private static final int CHARACTER_EFFECT_ICON_SIZE = 18;
    private static final int CHARACTER_EFFECT_ICON_X = 7;
    private static final int CHARACTER_EFFECT_ICON_Y = 7;
    private static final int CHARACTER_EFFECT_TEXT_X = 32;
    private static final int CHARACTER_EFFECT_NAME_Y = 7;
    private static final int CHARACTER_EFFECT_DURATION_Y = 17;
    private static final int CHARACTER_EFFECT_NAME_COLOR = 0xFFFFFFFF;
    private static final int CHARACTER_EFFECT_DURATION_COLOR = 0xFF7F7F7F;
    private static final int JEI_WINDOW_WIDTH = 214;
    private static final int JEI_WINDOW_HEIGHT = 198;
    private static final int JEI_SEARCH_HEIGHT = 12;
    private static final int JEI_SEARCH_GAP = 5;
    private static final int JEI_GRID_COLUMNS = 10;
    private static final int JEI_GRID_ROWS = 8;
    private static final int JEI_GRID_Y = JEI_SEARCH_HEIGHT + JEI_SEARCH_GAP;
    private static final int JEI_SCROLLBAR_GAP = 3;
    private static final int JEI_SCROLLBAR_BACKGROUND_HEIGHT = JEI_GRID_ROWS * SLOT_SIZE;
    private static final int JEI_SCROLLBAR_TRACK_HEIGHT = JEI_SCROLLBAR_BACKGROUND_HEIGHT - SCROLLBAR_INSET * 2 - SCROLLBAR_THUMB_HEIGHT;
    private static final Component JEI_TITLE = Component.literal("Recipe Browser");
    private static final int JEI_RECIPE_MIN_HEIGHT = 176;
    private static final int JEI_RECIPE_BORDER_PADDING = 6;
    private static final int JEI_RECIPE_MIN_PADDING = 4;
    private static final int JEI_RECIPE_NAV_BAR_PADDING = 2;
    private static final int JEI_RECIPE_HEADER_HEIGHT = 18;
    private static final int JEI_RECIPE_TAB_SIZE = 24;
    private static final int JEI_RECIPE_TAB_GAP = 0;
    private static final int JEI_RECIPE_MAX_TABS_PER_PAGE = 7;
    private static final int JEI_RECIPE_TAB_PAGE_BUTTON_SIZE = 18;
    private static final int JEI_RECIPE_TAB_PAGE_BUTTON_GAP = 2;
    private static final int JEI_RECIPE_FAVORITE_BUTTON_SIZE = 13;
    private static final int JEI_RECIPE_FAVORITE_BUTTON_ICON_SIZE = 9;
    private static final int JEI_RECIPE_FAVORITE_BUTTON_GAP = 1;
    private static final int JEI_RECIPE_SIDE_BUTTON_RESERVED_WIDTH = JEI_RECIPE_FAVORITE_BUTTON_GAP + JEI_RECIPE_FAVORITE_BUTTON_SIZE;
    private static final int JEI_RECIPE_TRANSFER_BUTTON_ICON_SIZE = 9;
    private static final int JEI_RECIPE_MISSING_SLOT_COLOR = 0x66FF0000;
    private static final int JEI_RECIPE_OPTION_BUTTON_SIZE = 16;
    private static final int JEI_RECIPE_OPTION_BUTTON_BORDER = 1;
    private static final int JEI_RECIPE_OPTION_TAB_PADDING = 5;
    private static final int JEI_RECIPE_OPTION_TAB_OVERLAP = 6;
    private static final int JEI_RECIPE_OPTION_TAB_WIDTH = JEI_RECIPE_OPTION_BUTTON_BORDER * 2 + JEI_RECIPE_OPTION_TAB_PADDING * 2 + JEI_RECIPE_OPTION_BUTTON_SIZE;
    private static final int JEI_RECIPE_OPTION_TAB_HEIGHT = JEI_RECIPE_OPTION_BUTTON_BORDER * 2 + JEI_RECIPE_OPTION_TAB_PADDING * 2 + JEI_RECIPE_OPTION_BUTTON_SIZE * 2;
    private static final int JEI_DEFAULT_TAB_BUTTON_SIZE = 13;
    private static final int JEI_DEFAULT_TAB_BUTTON_ICON_SIZE = 9;
    private static final int JEI_DEFAULT_TAB_BUTTON_GAP = 4;
    private static final int JEI_RECIPE_TOP_TAB_FRAME_OVERLAP = 5;
    private static final int JEI_RECIPE_TOP_TAB_Y_OFFSET = -2;
    private static final int JEI_RECIPE_LIST_TOP_PADDING = 6;
    private static final int JEI_RECIPE_SCROLLBAR_GAP = 3;
    private static final int JEI_RECIPE_BUTTON_SIZE = 13;
    private static final int JEI_RECIPE_ARROW_WIDTH = 9;
    private static final int JEI_RECIPE_ARROW_HEIGHT = 7;
    private static final int JEI_RECIPE_STATION_TAB_SIZE = 28;
    private static final int JEI_RECIPE_STATION_TAB_FRAME_OVERLAP = 6;
    private static final int JEI_RECIPE_STATION_TAB_BORDER_LEFT = 8;
    private static final int JEI_RECIPE_STATION_TAB_BORDER_RIGHT = 9;
    private static final int JEI_RECIPE_STATION_TAB_BORDER_TOP = 8;
    private static final int JEI_RECIPE_STATION_TAB_BORDER_BOTTOM = 8;
    private static final int JEI_RECIPE_STATION_SLOT_BORDER = 4;
    private static final int JEI_RECIPE_STATION_SLOT_SIZE = 18;
    private static final int JEI_RECIPE_STATION_GAP = 1;
    private static final int JEI_RECIPE_STATION_PADDING = 5;
    private static final int RECIPE_BROWSER_VIEW_DEFAULT_WIDTH = 260;
    private static final int RECIPE_BROWSER_VIEW_DEFAULT_HEIGHT = 190;
    private static final int RECIPE_BROWSER_VIEW_MIN_WIDTH = 120;
    private static final int RECIPE_BROWSER_VIEW_MIN_HEIGHT = 88;
    private static final double RECIPE_BROWSER_VIEW_CLICK_DRAG_THRESHOLD_SQUARED = 16.0D;
    private static final ResourceLocation JEI_TAB_SELECTED_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/tab_selected.png");
    private static final ResourceLocation JEI_TAB_UNSELECTED_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/tab_unselected.png");
    private static final ResourceLocation JEI_CATALYST_TAB_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/station_panel.png");
    private static final ResourceLocation JEI_CATALYST_SLOT_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/station_slot.png");
    private static final ResourceLocation JEI_RECIPE_OPTIONS_TAB_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/recipe_options_tab.png");
    private static final int JEI_BUTTON_TEXTURE_SIZE = 16;
    private static final int JEI_BUTTON_TEXTURE_BORDER = 3;
    private static final ResourceLocation JEI_BUTTON_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/button.png");
    private static final ResourceLocation JEI_BUTTON_HIGHLIGHTED_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/button_highlighted.png");
    private static final ResourceLocation JEI_ARROW_NEXT_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/arrow_next.png");
    private static final ResourceLocation JEI_ARROW_PREVIOUS_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/arrow_previous.png");
    private static final ResourceLocation JEI_BOOKMARK_BUTTON_ENABLED_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/bookmark_button_enabled.png");
    private static final ResourceLocation JEI_HISTORY_BUTTON_ENABLED_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/history_button_enabled.png");
    private static final ResourceLocation JEI_RECIPE_BOOKMARK_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/recipe_bookmark.png");
    private static final ResourceLocation JEI_BOOKMARKS_FIRST_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/bookmarks_first.png");
    private static final ResourceLocation JEI_CRAFTABLE_FIRST_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/craftable_first.png");
    private static final ResourceLocation JEI_RECIPE_TRANSFER_TEXTURE = WindowedInventoryClient.id("textures/gui/recipe_browser/icons/recipe_transfer.png");
    private static final int MOUNT_SADDLE_SLOT = 0;
    private static final int MOUNT_BODY_SLOT = 1;
    private static final int MOUNT_STORAGE_START_SLOT = 2;
    private static final int MOUNT_STORAGE_ROWS = 3;
    private static final int MOUNT_EQUIPMENT_X = 0;
    private static final int MOUNT_EQUIPMENT_Y = 9;
    private static final int MOUNT_MODEL_X = 26;
    private static final int MOUNT_MODEL_Y = 0;
    private static final int MOUNT_MODEL_WIDTH = 70;
    private static final int MOUNT_MODEL_HEIGHT = 54;
    private static final int MOUNT_MODEL_SCALE = 17;
    private static final float MOUNT_MODEL_MOUSE_SCALE = 0.25F;
    private static final int MOUNT_STORAGE_GAP = 8;
    private static final int MOUNT_STORAGE_X = MOUNT_MODEL_X + MOUNT_MODEL_WIDTH + MOUNT_STORAGE_GAP;
    private static final int MOUNT_STORAGE_Y = 0;
    private static final int MOUNT_CONTENT_HEIGHT = Math.max(MOUNT_MODEL_HEIGHT, MOUNT_STORAGE_ROWS * SLOT_SIZE);
    private static final int FURNACE_CONTENT_MARGIN = 6;
    private static final int FURNACE_CONTENT_WIDTH = 90;
    private static final int FURNACE_CONTENT_HEIGHT = 58;
    private static final int FURNACE_INPUT_SLOT = 0;
    private static final int FURNACE_FUEL_SLOT = 1;
    private static final int FURNACE_RESULT_SLOT = 2;
    private static final int FURNACE_INPUT_X = 0;
    private static final int FURNACE_INPUT_Y = 0;
    private static final int FURNACE_FUEL_X = 0;
    private static final int FURNACE_FUEL_Y = 40;
    private static final int FURNACE_RESULT_X = 72;
    private static final int FURNACE_RESULT_Y = 22;
    private static final int FURNACE_FLAME_X = 0;
    private static final int FURNACE_FLAME_Y = 22;
    private static final int FURNACE_ARROW_X = 30;
    private static final int FURNACE_ARROW_Y = 21;
    private static final int FURNACE_RECIPE_BUTTON_X = 30;
    private static final int FURNACE_RECIPE_BUTTON_Y = 40;
    private static final int CRAFTING_TABLE_CONTENT_MARGIN = 6;
    private static final int CRAFTING_TABLE_CONTENT_WIDTH = 146;
    private static final int CRAFTING_TABLE_CONTENT_HEIGHT = 54;
    private static final int CRAFTING_TABLE_GRID_COLUMNS = 3;
    private static final int CRAFTING_TABLE_GRID_ROWS = 3;
    private static final int CRAFTING_TABLE_GRID_X = 0;
    private static final int CRAFTING_TABLE_GRID_Y = 0;
    private static final int CRAFTING_TABLE_ARROW_X = 66;
    private static final int CRAFTING_TABLE_ARROW_Y = 19;
    private static final int CRAFTING_TABLE_RESULT_X = 104;
    private static final int CRAFTING_TABLE_RESULT_Y = 18;
    private static final int CRAFTING_TABLE_RECIPE_BUTTON_X = CRAFTING_TABLE_RESULT_X + SLOT_SIZE + 4;
    private static final int CRAFTING_TABLE_RECIPE_BUTTON_Y = CRAFTING_TABLE_RESULT_Y - 1;
    private static final int ANVIL_CONTENT_MARGIN = 6;
    private static final int ANVIL_CONTENT_WIDTH = 158;
    private static final int ANVIL_CONTENT_HEIGHT = 70;
    private static final int ANVIL_INPUT_SLOT = 0;
    private static final int ANVIL_ADDITIONAL_SLOT = 1;
    private static final int ANVIL_RESULT_SLOT = 2;
    private static final int ANVIL_HAMMER_X = 0;
    private static final int ANVIL_HAMMER_Y = 0;
    private static final int ANVIL_TEXT_FIELD_X = 48;
    private static final int ANVIL_TEXT_FIELD_Y = 8;
    private static final int ANVIL_TEXT_FIELD_WIDTH = 110;
    private static final int ANVIL_TEXT_FIELD_HEIGHT = 16;
    private static final int ANVIL_TEXT_X = ANVIL_TEXT_FIELD_X + 4;
    private static final int ANVIL_TEXT_Y = ANVIL_TEXT_FIELD_Y + 4;
    private static final int ANVIL_MAX_NAME_LENGTH = 50;
    private static final int ANVIL_INPUT_SLOT_X = 0;
    private static final int ANVIL_ADDITIONAL_SLOT_X = 58;
    private static final int ANVIL_RESULT_SLOT_X = 124;
    private static final int ANVIL_SLOT_Y = 50;
    private static final int ANVIL_PLUS_X = 33;
    private static final int ANVIL_PLUS_Y = 53;
    private static final int ANVIL_ARROW_X = 89;
    private static final int ANVIL_ARROW_Y = 51;
    private static final int ANVIL_ERROR_X = 86;
    private static final int ANVIL_ERROR_Y = 48;
    private static final int ANVIL_ERROR_WIDTH = 28;
    private static final int ANVIL_ERROR_HEIGHT = 21;
    private static final int ANVIL_COST_Y = 38;
    private static final int SMITHING_CONTENT_MARGIN = 6;
    private static final int SMITHING_CONTENT_WIDTH = 168;
    private static final int SMITHING_CONTENT_HEIGHT = 66;
    private static final int SMITHING_HAMMER_X = 0;
    private static final int SMITHING_HAMMER_Y = 0;
    private static final int SMITHING_LABEL_X = 40;
    private static final int SMITHING_LABEL_Y = 16;
    private static final int SMITHING_TEMPLATE_SLOT = 0;
    private static final int SMITHING_BASE_SLOT = 1;
    private static final int SMITHING_ADDITION_SLOT = 2;
    private static final int SMITHING_RESULT_SLOT = 3;
    private static final int SMITHING_TEMPLATE_SLOT_X = 8;
    private static final int SMITHING_BASE_SLOT_X = 26;
    private static final int SMITHING_ADDITION_SLOT_X = 44;
    private static final int SMITHING_RESULT_SLOT_X = 98;
    private static final int SMITHING_SLOT_Y = 48;
    private static final int SMITHING_ARROW_X = 67;
    private static final int SMITHING_ARROW_Y = 48;
    private static final int SMITHING_PREVIEW_LEFT = 126;
    private static final int SMITHING_PREVIEW_TOP = 2;
    private static final int GRINDSTONE_CONTENT_MARGIN = 6;
    private static final int GRINDSTONE_CONTENT_WIDTH = 122;
    private static final int GRINDSTONE_CONTENT_HEIGHT = 56;
    private static final int GRINDSTONE_INPUT_SLOT = 0;
    private static final int GRINDSTONE_ADDITIONAL_SLOT = 1;
    private static final int GRINDSTONE_RESULT_SLOT = 2;
    private static final int GRINDSTONE_SPRITE_X = 0;
    private static final int GRINDSTONE_SPRITE_Y = 0;
    private static final int GRINDSTONE_INPUT_SLOT_X = 19;
    private static final int GRINDSTONE_INPUT_SLOT_Y = 4;
    private static final int GRINDSTONE_ADDITIONAL_SLOT_X = 19;
    private static final int GRINDSTONE_ADDITIONAL_SLOT_Y = 24;
    private static final int GRINDSTONE_ARROW_X = 68;
    private static final int GRINDSTONE_ARROW_Y = 21;
    private static final int GRINDSTONE_RESULT_SLOT_X = 104;
    private static final int GRINDSTONE_RESULT_SLOT_Y = 21;
    private static final int STONECUTTER_CONTENT_MARGIN = 6;
    private static final int STONECUTTER_CONTENT_WIDTH = 150;
    private static final int STONECUTTER_CONTENT_HEIGHT = 56;
    private static final int STONECUTTER_INPUT_SLOT = 0;
    private static final int STONECUTTER_RESULT_SLOT = 1;
    private static final int STONECUTTER_INPUT_SLOT_X = 0;
    private static final int STONECUTTER_INPUT_SLOT_Y = 19;
    private static final int STONECUTTER_PANEL_X = 32;
    private static final int STONECUTTER_PANEL_Y = 0;
    private static final int STONECUTTER_RECIPE_GRID_X = STONECUTTER_PANEL_X + 1;
    private static final int STONECUTTER_RECIPE_GRID_Y = STONECUTTER_PANEL_Y + 1;
    private static final int STONECUTTER_RECIPE_COLUMNS = 4;
    private static final int STONECUTTER_RECIPE_ROWS = 3;
    private static final int STONECUTTER_RECIPE_BUTTON_WIDTH = 16;
    private static final int STONECUTTER_RECIPE_BUTTON_HEIGHT = 18;
    private static final int STONECUTTER_VISIBLE_RECIPES = STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_ROWS;
    private static final int STONECUTTER_SCROLLBAR_X = STONECUTTER_PANEL_X + 68;
    private static final int STONECUTTER_SCROLLBAR_Y = STONECUTTER_PANEL_Y + 1;
    private static final int STONECUTTER_SCROLLBAR_WIDTH = 12;
    private static final int STONECUTTER_SCROLLBAR_HEIGHT = 15;
    private static final int STONECUTTER_SCROLLBAR_TRAVEL = 41;
    private static final int STONECUTTER_RESULT_SLOT_X = 124;
    private static final int STONECUTTER_RESULT_SLOT_Y = 15;
    private static final int LOOM_CONTENT_MARGIN = 6;
    private static final int LOOM_CONTENT_WIDTH = 170;
    private static final int LOOM_CONTENT_HEIGHT = 69;
    private static final int LOOM_BANNER_SLOT = 0;
    private static final int LOOM_DYE_SLOT = 1;
    private static final int LOOM_PATTERN_SLOT = 2;
    private static final int LOOM_RESULT_SLOT = 3;
    private static final int LOOM_INPUTS_X = 0;
    private static final int LOOM_INPUTS_Y = 4;
    private static final int LOOM_BANNER_SLOT_X = LOOM_INPUTS_X + 7;
    private static final int LOOM_BANNER_SLOT_Y = LOOM_INPUTS_Y + 12;
    private static final int LOOM_DYE_SLOT_X = LOOM_INPUTS_X + 27;
    private static final int LOOM_DYE_SLOT_Y = LOOM_INPUTS_Y + 12;
    private static final int LOOM_PATTERN_SLOT_X = LOOM_INPUTS_X + 17;
    private static final int LOOM_PATTERN_SLOT_Y = LOOM_INPUTS_Y + 31;
    private static final int LOOM_OPTIONS_X = 58;
    private static final int LOOM_OPTIONS_Y = 2;
    private static final int LOOM_PATTERN_GRID_X = LOOM_OPTIONS_X + 1;
    private static final int LOOM_PATTERN_GRID_Y = LOOM_OPTIONS_Y + 1;
    private static final int LOOM_PATTERN_COLUMNS = 4;
    private static final int LOOM_PATTERN_ROWS = 4;
    private static final int LOOM_PATTERN_BUTTON_SIZE = 14;
    private static final int LOOM_VISIBLE_PATTERNS = LOOM_PATTERN_COLUMNS * LOOM_PATTERN_ROWS;
    private static final int LOOM_SCROLLBAR_X = LOOM_OPTIONS_X + 60;
    private static final int LOOM_SCROLLBAR_Y = LOOM_OPTIONS_Y + 1;
    private static final int LOOM_SCROLLBAR_WIDTH = 12;
    private static final int LOOM_SCROLLBAR_HEIGHT = 15;
    private static final int LOOM_SCROLLBAR_TRAVEL = 41;
    private static final int LOOM_PREVIEW_X = 142;
    private static final int LOOM_PREVIEW_Y = -6;
    private static final int LOOM_RESULT_SLOT_X = 139;
    private static final int LOOM_RESULT_SLOT_Y = 43;
    private static final int CRAFTER_CONTENT_MARGIN = 6;
    private static final int CRAFTER_CONTENT_WIDTH = 134;
    private static final int CRAFTER_CONTENT_HEIGHT = 54;
    private static final int CRAFTER_INPUT_SLOT_COUNT = 9;
    private static final int CRAFTER_GRID_COLUMNS = 3;
    private static final int CRAFTER_GRID_ROWS = 3;
    private static final int CRAFTER_GRID_X = 0;
    private static final int CRAFTER_GRID_Y = 0;
    private static final int CRAFTER_REDSTONE_X = 76;
    private static final int CRAFTER_REDSTONE_Y = 19;
    private static final int CRAFTER_OUTPUT_X = 108;
    private static final int CRAFTER_OUTPUT_Y = 14;
    private static final int CRAFTER_OUTPUT_ITEM_OFFSET = 5;
    private static final int CRAFTER_SLOT_STATE_ENABLED_FLAG = 16;
    private static final int BEACON_CONTENT_MARGIN = 6;
    private static final int BEACON_CONTENT_WIDTH = BEACON_UI_TEXTURE_WIDTH;
    private static final int BEACON_CONTENT_HEIGHT = BEACON_UI_TEXTURE_HEIGHT;
    private static final int BEACON_BUTTON_SIZE = 22;
    private static final int BEACON_BUTTON_ICON_OFFSET = 2;
    private static final int BEACON_BUTTON_ICON_SIZE = 18;
    private static final int BEACON_PRIMARY_LABEL_CENTER_X = 54;
    private static final int BEACON_SECONDARY_LABEL_CENTER_X = 162;
    private static final int BEACON_LABEL_Y = 5;
    private static final int BEACON_PRIMARY_BUTTON_BASE_X = 46;
    private static final int BEACON_PRIMARY_BUTTON_BASE_Y = 18;
    private static final int BEACON_BUTTON_GAP = 2;
    private static final int BEACON_BUTTON_STEP_X = BEACON_BUTTON_SIZE + BEACON_BUTTON_GAP;
    private static final int BEACON_BUTTON_STEP_Y = 25;
    private static final int BEACON_SECONDARY_BUTTON_X = 139;
    private static final int BEACON_UPGRADE_BUTTON_X = 163;
    private static final int BEACON_SECONDARY_BUTTON_Y = 43;
    private static final int BEACON_PAYMENT_SLOT = 0;
    private static final int BEACON_PAYMENT_SLOT_X = 128;
    private static final int BEACON_PAYMENT_SLOT_Y = 104;
    private static final int BEACON_MATERIALS_Y = 106;
    private static final int[] BEACON_MATERIALS_X = {13, 34, 56, 79, 101};
    private static final int BEACON_CONFIRM_X = 162;
    private static final int BEACON_CONFIRM_Y = 101;
    private static final int BEACON_CANCEL_X = 188;
    private static final int BEACON_CANCEL_Y = 101;
    private static final int BEACON_EFFECT_ID_MASK = 0xFFFF;
    private static final int BEACON_SECONDARY_EFFECT_SHIFT = 16;
    private static final int BREWING_CONTENT_MARGIN = 6;
    private static final int BREWING_CONTENT_WIDTH = BREWING_UI_SLOTS_TEXTURE_WIDTH;
    private static final int BREWING_CONTENT_HEIGHT = BREWING_UI_SLOTS_TEXTURE_HEIGHT;
    private static final int BREWING_BOTTLE_0_SLOT = 0;
    private static final int BREWING_BOTTLE_1_SLOT = 1;
    private static final int BREWING_BOTTLE_2_SLOT = 2;
    private static final int BREWING_INGREDIENT_SLOT = 3;
    private static final int BREWING_FUEL_SLOT = 4;
    private static final int BREWING_FUEL_SLOT_X = 1;
    private static final int BREWING_FUEL_SLOT_Y = 2;
    private static final int BREWING_INGREDIENT_SLOT_X = 63;
    private static final int BREWING_INGREDIENT_SLOT_Y = 2;
    private static final int BREWING_BOTTLE_0_SLOT_X = 40;
    private static final int BREWING_BOTTLE_0_SLOT_Y = 36;
    private static final int BREWING_BOTTLE_1_SLOT_X = 63;
    private static final int BREWING_BOTTLE_1_SLOT_Y = 43;
    private static final int BREWING_BOTTLE_2_SLOT_X = 86;
    private static final int BREWING_BOTTLE_2_SLOT_Y = 36;
    private static final int BREWING_FUEL_LENGTH_X = 44;
    private static final int BREWING_FUEL_LENGTH_Y = 29;
    private static final int BREWING_FUEL_LENGTH_WIDTH = 18;
    private static final int BREWING_FUEL_LENGTH_HEIGHT = 4;
    private static final int BREWING_PROGRESS_X = 81;
    private static final int BREWING_PROGRESS_Y = 1;
    private static final int BREWING_PROGRESS_WIDTH = 9;
    private static final int BREWING_PROGRESS_HEIGHT = 28;
    private static final int BREWING_BUBBLES_X = 47;
    private static final int BREWING_BUBBLES_BASE_Y = 28;
    private static final int BREWING_BUBBLES_WIDTH = 12;
    private static final int BREWING_BUBBLES_HEIGHT = 29;
    private static final int[] BREWING_BUBBLE_LENGTHS = {29, 24, 20, 16, 11, 6, 0};
    private static final int CARTOGRAPHY_CONTENT_MARGIN = 6;
    private static final int CARTOGRAPHY_CONTENT_WIDTH = 174;
    private static final int CARTOGRAPHY_CONTENT_HEIGHT = 66;
    private static final int CARTOGRAPHY_MAP_SLOT = 0;
    private static final int CARTOGRAPHY_ADDITIONAL_SLOT = 1;
    private static final int CARTOGRAPHY_RESULT_SLOT = 2;
    private static final int CARTOGRAPHY_MAP_SLOT_X = 0;
    private static final int CARTOGRAPHY_MAP_SLOT_Y = 1;
    private static final int CARTOGRAPHY_ADDITIONAL_SLOT_X = 0;
    private static final int CARTOGRAPHY_ADDITIONAL_SLOT_Y = 39;
    private static final int CARTOGRAPHY_PREVIEW_X = 68;
    private static final int CARTOGRAPHY_PREVIEW_Y = 0;
    private static final int CARTOGRAPHY_PREVIEW_SIZE = 66;
    private static final int CARTOGRAPHY_INPUT_COLUMN_RIGHT = CARTOGRAPHY_MAP_SLOT_X - 1 + SLOT_SIZE;
    private static final int CARTOGRAPHY_INPUT_GAP_TOP = CARTOGRAPHY_MAP_SLOT_Y - 1 + SLOT_SIZE;
    private static final int CARTOGRAPHY_INPUT_GAP_BOTTOM = CARTOGRAPHY_ADDITIONAL_SLOT_Y - 1;
    private static final int CARTOGRAPHY_PLUS_X = CARTOGRAPHY_MAP_SLOT_X - 1 + (SLOT_SIZE - CARTOGRAPHY_PLUS_TEXTURE_SIZE) / 2;
    private static final int CARTOGRAPHY_PLUS_Y = CARTOGRAPHY_INPUT_GAP_TOP + (CARTOGRAPHY_INPUT_GAP_BOTTOM - CARTOGRAPHY_INPUT_GAP_TOP - CARTOGRAPHY_PLUS_TEXTURE_SIZE) / 2;
    private static final int CARTOGRAPHY_ARROW_X = CARTOGRAPHY_INPUT_COLUMN_RIGHT + (CARTOGRAPHY_PREVIEW_X - CARTOGRAPHY_INPUT_COLUMN_RIGHT - WIDGET_ARROW_WIDTH) / 2;
    private static final int CARTOGRAPHY_ARROW_Y = CARTOGRAPHY_INPUT_GAP_TOP + (CARTOGRAPHY_INPUT_GAP_BOTTOM - CARTOGRAPHY_INPUT_GAP_TOP - WIDGET_ARROW_HEIGHT) / 2;
    private static final int CARTOGRAPHY_RESULT_SLOT_X = 156;
    private static final int CARTOGRAPHY_RESULT_SLOT_Y = 24;
    private static final int CARTOGRAPHY_ERROR_X = 35;
    private static final int CARTOGRAPHY_ERROR_Y = 25;
    private static final int CARTOGRAPHY_ERROR_WIDTH = 28;
    private static final int CARTOGRAPHY_ERROR_HEIGHT = 21;
    private static final int CARTOGRAPHY_DUPLICATED_WIDTH = 50;
    private static final int CARTOGRAPHY_LOCKED_WIDTH = 10;
    private static final int CARTOGRAPHY_LOCKED_HEIGHT = 14;
    private static final int ENCHANTMENT_CONTENT_MARGIN = 6;
    private static final int ENCHANTMENT_CONTENT_WIDTH = 154;
    private static final int ENCHANTMENT_CONTENT_HEIGHT = 58;
    private static final int ENCHANTMENT_ITEM_SLOT = 0;
    private static final int ENCHANTMENT_LAPIS_SLOT = 1;
    private static final int ENCHANTMENT_ITEM_SLOT_X = 1;
    private static final int ENCHANTMENT_ITEM_SLOT_Y = 33;
    private static final int ENCHANTMENT_LAPIS_SLOT_X = 21;
    private static final int ENCHANTMENT_LAPIS_SLOT_Y = 33;
    private static final int ENCHANTMENT_BOOK_X = 0;
    private static final int ENCHANTMENT_BOOK_Y = 0;
    private static final int ENCHANTMENT_BOOK_WIDTH = 38;
    private static final int ENCHANTMENT_BOOK_HEIGHT = 31;
    private static final int ENCHANTMENT_BUTTON_X = 46;
    private static final int ENCHANTMENT_BUTTON_Y = 0;
    private static final int ENCHANTMENT_BUTTON_WIDTH = 108;
    private static final int ENCHANTMENT_BUTTON_HEIGHT = 19;
    private static final int MERCHANT_CONTENT_MARGIN = 6;
    private static final int MERCHANT_CONTENT_WIDTH = 242;
    private static final int MERCHANT_CONTENT_HEIGHT = 80;
    private static final int MERCHANT_BOTTOM_PADDING = 4;
    private static final int MERCHANT_VISIBLE_TRADES = 4;
    private static final int MERCHANT_TRADE_ROW_HEIGHT = 20;
    private static final int MERCHANT_TRADE_LIST_X = 0;
    private static final int MERCHANT_TRADE_LIST_Y = 10;
    private static final int MERCHANT_TRADE_LIST_WIDTH = 88;
    private static final int MERCHANT_TRADE_SCROLLBAR_X = 92;
    private static final int MERCHANT_TRADE_SCROLLBAR_WIDTH = 6;
    private static final int MERCHANT_PAYMENT_1_SLOT = 0;
    private static final int MERCHANT_PAYMENT_2_SLOT = 1;
    private static final int MERCHANT_RESULT_SLOT = 2;
    private static final int MERCHANT_DETAIL_OFFSET_X = -8;
    private static final int MERCHANT_DETAIL_OFFSET_Y = 16;
    private static final int MERCHANT_PAYMENT_1_X = 136;
    private static final int MERCHANT_PAYMENT_2_X = 162;
    private static final int MERCHANT_RESULT_X = 220;
    private static final int MERCHANT_SLOT_Y = 37;
    private static final int MERCHANT_TRADE_ARROW_X = 186;
    private static final int MERCHANT_TRADE_ARROW_Y = 37;
    private static final int MERCHANT_TRADE_ARROW_WIDTH = 10;
    private static final int MERCHANT_TRADE_ARROW_HEIGHT = 9;
    private static final int MERCHANT_OUT_OF_STOCK_WIDTH = 28;
    private static final int MERCHANT_OUT_OF_STOCK_HEIGHT = 21;
    private static final int MERCHANT_DETAIL_LABEL_Y = 0;
    private static final int MERCHANT_PROGRESS_X = 136;
    private static final int MERCHANT_PROGRESS_Y = 12;
    private static final int MERCHANT_PROGRESS_WIDTH = 102;
    private static final int MERCHANT_PROGRESS_HEIGHT = 5;
    private static final int CREATIVE_CONTENT_MARGIN = 6;
    private static final int CREATIVE_TAB_WIDTH = 26;
    private static final int CREATIVE_TAB_HEIGHT = 32;
    private static final int CREATIVE_TAB_FRAME_OVERLAP = 5;
    private static final int CREATIVE_TAB_X_OFFSET = -6;
    private static final int CREATIVE_TOP_TAB_Y_OFFSET = -1;
    private static final int CREATIVE_BOTTOM_TAB_Y_OFFSET = 1;
    private static final int CREATIVE_TABS_PER_ROW = CreativeTabLayout.COLUMNS;
    private static final int CREATIVE_TAB_PAGE_BUTTON_WIDTH = 11;
    private static final int CREATIVE_TAB_PAGE_BUTTON_HEIGHT = 12;
    private static final int CREATIVE_TAB_PAGE_BUTTON_GAP = 0;
    private static final int CREATIVE_TAB_PAGE_BUTTON_TITLE_GAP = 5;
    private static final int CREATIVE_TAB_PAGE_BUTTON_Y_OFFSET = 4;
    private static final int CREATIVE_PANEL_WIDTH = 184;
    private static final int CREATIVE_PANEL_HEIGHT = 96;
    private static final int CREATIVE_CONTENT_WIDTH = CREATIVE_PANEL_WIDTH;
    private static final int CREATIVE_CONTENT_HEIGHT = CREATIVE_PANEL_HEIGHT;
    private static final int CREATIVE_GRID_COLUMNS = 9;
    private static final int CREATIVE_GRID_ROWS = 5;
    private static final int CREATIVE_GRID_X = 4;
    private static final int CREATIVE_GRID_Y = 4;
    private static final int CREATIVE_INVENTORY_GRID_Y = 4;
    private static final int CREATIVE_SEARCH_TITLE_GAP = 8;
    private static final int CREATIVE_SEARCH_CONTROLS_GAP = 6;
    private static final int CREATIVE_SEARCH_MIN_WIDTH = 24;
    private static final int CREATIVE_SEARCH_HEIGHT = 12;
    private static final int CREATIVE_SEARCH_TEXTURE_WIDTH = 3;
    private static final int CREATIVE_SEARCH_TEXTURE_HEIGHT = 12;
    private static final int CREATIVE_SCROLLBAR_X = 167;
    private static final int CREATIVE_SCROLLBAR_Y = CREATIVE_GRID_Y - 1;
    private static final int CREATIVE_SCROLLBAR_BACKGROUND_WIDTH = 14;
    private static final int CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_WIDTH = 14;
    private static final int CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_HEIGHT = 3;
    private static final int CREATIVE_SCROLLBAR_WIDTH = 12;
    private static final int CREATIVE_SCROLLBAR_HEIGHT = 15;
    private static final int CREATIVE_SCROLLBAR_INSET = 1;
    private static final int CREATIVE_SCROLLBAR_BACKGROUND_HEIGHT = CREATIVE_GRID_ROWS * SLOT_SIZE;
    private static final int CREATIVE_SCROLLBAR_TRACK_HEIGHT = CREATIVE_SCROLLBAR_BACKGROUND_HEIGHT - CREATIVE_SCROLLBAR_INSET * 2 - CREATIVE_SCROLLBAR_HEIGHT;
    private static final int CREATIVE_DELETE_SLOT_X = 167;
    private static final int CREATIVE_DELETE_SLOT_Y = CREATIVE_INVENTORY_GRID_Y;
    private static final int CREATIVE_INVENTORY_SCROLLBAR_X = CREATIVE_SCROLLBAR_X;
    private static final int CREATIVE_INVENTORY_SCROLLBAR_Y = CREATIVE_DELETE_SLOT_Y + SLOT_SIZE + 4;
    private static final int CREATIVE_INVENTORY_SCROLLBAR_BACKGROUND_HEIGHT = CREATIVE_PANEL_HEIGHT - CREATIVE_INVENTORY_SCROLLBAR_Y - 3;
    private static final int CREATIVE_INVENTORY_SCROLLBAR_TRACK_HEIGHT = CREATIVE_INVENTORY_SCROLLBAR_BACKGROUND_HEIGHT - CREATIVE_SCROLLBAR_INSET * 2 - CREATIVE_SCROLLBAR_HEIGHT;
    private static final int CREATIVE_TAB_ICON_OFFSET_X = 5;
    private static final int CREATIVE_TAB_ICON_OFFSET_TOP = 9;
    private static final int CREATIVE_TAB_ICON_OFFSET_BOTTOM = 7;
    private static final int CREATIVE_PICKED_STACK_SIZE = 64;
    private static final Component CREATIVE_TITLE = Component.literal("Creative");
    private static final Component CREATIVE_DELETE_TOOLTIP = Component.translatable("inventory.binSlot");
    private static final ResourceLocation MERCHANT_TRADE_ARROW_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow");
    private static final ResourceLocation MERCHANT_TRADE_ARROW_OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow_out_of_stock");
    private static final ResourceLocation MERCHANT_OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/out_of_stock");
    private static final ResourceLocation MERCHANT_SCROLLBAR_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller");
    private static final ResourceLocation MERCHANT_SCROLLBAR_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller_disabled");
    private static final ResourceLocation MERCHANT_DISCOUNT_STRIKETHROUGH_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/discount_strikethrough");
    private static final ResourceLocation SMITHING_TEMPLATE_ARMOR_TRIM_SPRITE = ResourceLocation.withDefaultNamespace("item/empty_slot_smithing_template_armor_trim");
    private static final ResourceLocation SMITHING_TEMPLATE_NETHERITE_UPGRADE_SPRITE = ResourceLocation.withDefaultNamespace("item/empty_slot_smithing_template_netherite_upgrade");
    private static final List<ResourceLocation> SMITHING_TEMPLATE_SPRITES = List.of(SMITHING_TEMPLATE_ARMOR_TRIM_SPRITE, SMITHING_TEMPLATE_NETHERITE_UPGRADE_SPRITE);
    private static final Vector3f SMITHING_ARMOR_STAND_TRANSLATION = new Vector3f();
    private static final Quaternionf SMITHING_ARMOR_STAND_ANGLE = new Quaternionf().rotationXYZ(0.43633232F, 0.0F, (float) Math.PI);
    private static final int SMITHING_ARMOR_STAND_X = 141;
    private static final int SMITHING_ARMOR_STAND_Y = 66;
    private static final float SMITHING_ARMOR_STAND_Y_ROT = 235.0F;
    private static final float SMITHING_ARMOR_STAND_SCALE = 25.0F;
    private static final ResourceLocation STONECUTTER_SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
    private static final ResourceLocation STONECUTTER_SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");
    private static final ResourceLocation STONECUTTER_RECIPE_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final ResourceLocation STONECUTTER_RECIPE_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_highlighted");
    private static final ResourceLocation STONECUTTER_RECIPE_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe");
    private static final ResourceLocation LOOM_BANNER_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/banner_slot");
    private static final ResourceLocation LOOM_DYE_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/dye_slot");
    private static final ResourceLocation LOOM_PATTERN_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern_slot");
    private static final ResourceLocation LOOM_SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller");
    private static final ResourceLocation LOOM_SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller_disabled");
    private static final ResourceLocation LOOM_PATTERN_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern_selected");
    private static final ResourceLocation LOOM_PATTERN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern_highlighted");
    private static final ResourceLocation LOOM_PATTERN_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern");
    private static final ResourceLocation LOOM_ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/error");
    private static final ResourceLocation BEACON_BUTTON_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_disabled");
    private static final ResourceLocation BEACON_BUTTON_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation BEACON_BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation BEACON_BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button");
    private static final ResourceLocation BEACON_CONFIRM_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/confirm");
    private static final ResourceLocation BEACON_CANCEL_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/cancel");
    private static final ResourceLocation ANVIL_TEXT_FIELD_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/text_field");
    private static final ResourceLocation ANVIL_TEXT_FIELD_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/text_field_disabled");
    private static final ResourceLocation ANVIL_ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/error");
    private static final ResourceLocation CREATIVE_SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/creative_inventory/scroller");
    private static final ResourceLocation CREATIVE_SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/creative_inventory/scroller_disabled");
    private static final ResourceLocation CREATIVE_BUTTONS_TEXTURE = ResourceLocation.fromNamespaceAndPath("salts_inventory_update", "textures/gui/creative_buttons.png");
    private static final ResourceLocation[] CREATIVE_TOP_TAB_UNSELECTED_SPRITES = creativeTabSprites("tab_top_unselected");
    private static final ResourceLocation[] CREATIVE_TOP_TAB_SELECTED_SPRITES = creativeTabSprites("tab_top_selected");
    private static final ResourceLocation[] CREATIVE_BOTTOM_TAB_UNSELECTED_SPRITES = creativeTabSprites("tab_bottom_unselected");
    private static final ResourceLocation[] CREATIVE_BOTTOM_TAB_SELECTED_SPRITES = creativeTabSprites("tab_bottom_selected");
    private static final ResourceLocation CARTOGRAPHY_ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/error");
    private static final ResourceLocation CARTOGRAPHY_SCALED_MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/scaled_map");
    private static final ResourceLocation CARTOGRAPHY_DUPLICATED_MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/duplicated_map");
    private static final ResourceLocation CARTOGRAPHY_MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/map");
    private static final ResourceLocation CARTOGRAPHY_LOCKED_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/locked");
    private static final ResourceLocation BREWING_FUEL_LENGTH_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/fuel_length");
    private static final ResourceLocation BREWING_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/brew_progress");
    private static final ResourceLocation BREWING_BUBBLES_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/bubbles");
    private static final ResourceLocation ENCHANTING_BOOK_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/enchanting_table_book.png");
    private static final ResourceLocation ENCHANTMENT_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot");
    private static final ResourceLocation ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_highlighted");
    private static final ResourceLocation ENCHANTMENT_SLOT_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot_disabled");
    private static final ResourceLocation[] ENCHANTMENT_LEVEL_SPRITES = {
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3")
    };
    private static final ResourceLocation[] ENCHANTMENT_LEVEL_DISABLED_SPRITES = {
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1_disabled"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2_disabled"),
        ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3_disabled")
    };
    private static final int COLOR_WINDOW_TITLE = 0xFF111111;
    private static final int COLOR_TEXT = 0xFFE8EDF5;
    private static final int COLOR_MUTED_TEXT = 0xFFB3BDCC;
    private static final int COLOR_HOTBAR_HOVER = 0x44000000;
    private static final int COLOR_DRAG_PREVIEW = 0x80FFFFFF;
    private static final int NORMAL_GUI_TINT = 0xFFFFFFFF;
    private static final int LINK_MODE_ORIGIN_FILL = 0x3355FF77;
    private static final int LINK_MODE_ORIGIN_OUTLINE = 0xFF55FF77;
    private static final int LINK_MODE_LINKED_FILL = 0x3355FF77;
    private static final int LINK_MODE_TARGET_FILL = 0x3355A8FF;


    private static int currentGuiTint = NORMAL_GUI_TINT;
    private static final Component TITLE = Component.literal("Salt's Inventory Desktop");
    private static final Component INSTRUCTIONS_TITLE = Component.literal("Salt's Inventory Help");
    private static final int INSTRUCTIONS_WINDOW_WIDTH = 300;
    private static final int INSTRUCTIONS_WINDOW_HEIGHT = 190;
    private static final int INSTRUCTIONS_ICON_SIZE = 18;
    private static final int INSTRUCTIONS_INNER_PADDING = 8;
    private static final int INSTRUCTIONS_SCROLLBAR_SPACE = 7;
    private static final int INSTRUCTIONS_NAV_BUTTON_WIDTH = 56;
    private static final int INSTRUCTIONS_NAV_BUTTON_HEIGHT = 20;
    private static final ResourceLocation INSTRUCTIONS_BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation INSTRUCTIONS_BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation INSTRUCTIONS_BUTTON_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("widget/button_disabled");
    private static final int WINDOW_PLACEMENT_MARGIN = 8;
    private static final int WINDOW_PLACEMENT_GAP = 8;
    private static final int WINDOW_CASCADE_OFFSET = 14;
    private static final List<WindowControl> FULL_TITLE_CONTROLS = List.of(WindowControl.FOCUS, WindowControl.PIN, WindowControl.LOCK, WindowControl.LINK, WindowControl.CLOSE);

    private static final List<WindowControl> COMPACT_TITLE_CONTROLS = List.of(WindowControl.ELLIPSIS, WindowControl.CLOSE);
    private static final List<WindowControl> POPUP_CONTROLS = List.of(WindowControl.FOCUS, WindowControl.PIN, WindowControl.LOCK, WindowControl.LINK);


    private static @Nullable InventoryDesktopScreen singleton;
    private @Nullable InventoryWindow apiKeyboardFocusWindow;
    private @Nullable InventoryWindow apiLastModalWindow;
    private static final Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> VANILLA_SCREEN_CONSTRUCTORS = new LinkedHashMap<>();
    private static final Set<MenuType<?>> FORCED_CONTAINER_SCREENS = new HashSet<>();
    private static Field menuScreensField;
    private static boolean internalApiDefinitionsRegistered;
    private static int nextDesktopId = 1;

    private final int desktopId;
    private final List<DesktopContainerSession> sessions = new ArrayList<>();
    private final List<InventoryWindow> windows = new ArrayList<>();
    private @Nullable LocalPlayer owner;
    private @Nullable UUID pendingMountedVehicleId;
    private boolean hotbarOnly;
    private boolean cameraControl;

    private @Nullable InventoryWindow movingWindow;
    private @Nullable InventoryWindow pressedControlWindow;
    private final InstructionsPage.Guide guide = new InstructionsPage.Guide();
    private @Nullable WindowControl pressedControl;
    private boolean pressedControlInPopup;
    private @Nullable ControlHit hoveredControlTooltip;
    private long hoveredControlTooltipStartedMs;
    private @Nullable InventoryWindow editingAnvilWindow;
    private @Nullable InventoryWindow editingCreativeSearchWindow;
    private @Nullable InventoryWindow editingJeiSearchWindow;
    private @Nullable RecipeBrowserAccess searchOverlayOwner;
    private @Nullable RecipeBrowserSearchOverlay searchOverlay;
    private @Nullable InventoryWindow popupWindow;
    private @Nullable CreativeModeTab rememberedCreativeTab;
    private @Nullable CreativeTabLayout<CreativeModeTab> cachedCreativeTabs;
    private @Nullable String linkOriginKey;
    private Set<String> linkGroup = Set.of();
    private boolean syncingLinkedWindows;
    private int rememberedCreativeScrollRow;
    private String rememberedCreativeSearch = "";
    private int moveOffsetX;
    private int moveOffsetY;
    private @Nullable InventoryWindow resizingWindow;
    private int resizeStartMouseX;
    private int resizeStartMouseY;
    private int resizeStartWidth;
    private int resizeStartHeight;
    private int resizeStartWindowX;
    private int resizeStartWindowY;
    private DesktopHitRole surfaceResizeRole = DesktopHitRole.RESIZE_SOUTH_EAST;
    private @Nullable InventoryWindow scrollingCreativeWindow;
    private @Nullable InventoryWindow scrollingJeiWindow;
    private @Nullable InventoryWindow draggingJeiRecipeLayoutWindow;
    private @Nullable RecipeBrowserRecipe draggingJeiRecipeLayoutEntry;
    private @Nullable InventoryWindow draggingRecipeBrowserViewWindow;
    private @Nullable RecipeBrowserEntry pressedRecipeBrowserViewEntry;
    private double recipeBrowserViewPressX;
    private double recipeBrowserViewPressY;
    private boolean recipeBrowserViewDragged;
    private @Nullable InventoryWindow lastFocusedJeiTransferTargetWindow;
    private String lastJeiTransferDiagnosticKey = "";
    private long lastJeiTransferDiagnosticAt;
    private @Nullable InventoryWindow scrollingStorageWindow;
    private @Nullable InventoryWindow apiPointerCaptureWindow;
    private int apiPointerCaptureButton = -1;
    private @Nullable Slot dragStartSlot;
    private long apiGestureSequence;
    private long apiGestureId;
    private @Nullable InventoryWindow apiGestureOwner;
    private java.util.Set<InventoryWindow> apiGestureObservers;
    private @Nullable PendingSlotClick pendingSlotClick;
    private @Nullable DragDistribution dragDistribution;
    private @Nullable SlotKey lastClickedSlotKey;
    private boolean lastSlotClickHadCarried;
    private @Nullable PendingPickupAll pendingPickupAll;
    private @Nullable PendingQuickMoveAll pendingQuickMoveAll;
    private @Nullable SlotKey lastPrimitiveClickSlotKey;
    private int lastPrimitiveClickButton = -1;
    private long lastPrimitiveClickTimeMs;
    private boolean contextualRecipePresentation;
    private boolean characterEffectsPresentation;
    private @Nullable UUID contextualHoverSource;
    private int contextualHoverSession = Integer.MIN_VALUE;
    private ItemStack sharedCarried = ItemStack.EMPTY;
    private ItemStack lastQuickMoved = ItemStack.EMPTY;
    private @Nullable SlotKey lastQuickMovedSlotKey;
    private int nextDebugClickId = 1;
    private @Nullable BookModel enchantmentBookModel;
    private @Nullable BannerFlagModel loomBannerFlagModel;
    private boolean attackingWorld;
    private boolean usingWorld;
    private int recipePlacementSessionId = Integer.MIN_VALUE;

    private final @Nullable String stateWorldKey;

    private InventoryDesktopScreen(Minecraft client) {
        super(TITLE);
        this.stateWorldKey = DesktopWindowStateStore.client().worldKey(client);
        this.desktopId = nextDesktopId++;
        DesktopDebug.log("client singleton created id={}", this.desktopId);
    }

    private final Set<UUID> workspaceProtectedWindows = new HashSet<>();
    private @Nullable InventoryWindow workspacePointerWindow;
    private @Nullable InventoryWindow workspaceLastPointerWindow;
    private @Nullable UUID workspaceTransferFirst;
    private @Nullable UUID workspaceTransferSecond;
    private boolean workspaceHud;

    private boolean externallyPresented() {
        var host = DesktopClientApi.workspaceHost();
        return host != null && host.enabled();
    }

    private static ItemStack workspacePreviewIcon(InventoryWindow window) {
        if (window.kind == WindowKind.INVENTORY) return new ItemStack(Items.CHEST);
        if (window.kind == WindowKind.CREATIVE) return new ItemStack(Items.GRASS_BLOCK);
        if (window.kind == WindowKind.CHARACTER) return new ItemStack(Items.ARMOR_STAND);
        Minecraft client = Minecraft.getInstance();
        if (window.session != null && client.level != null) {
            String dimension = client.level.dimension().location().toString();
            var source = com.salts_inventory_update.internal.desktop.WorkspacePreviewSource.blockPosition(
                    window.session.sourceKey(), dimension);
            if (source != null) {
                var position = new net.minecraft.core.BlockPos(source.x(), source.y(), source.z());
                if (client.level.isLoaded(position)) {
                    ItemStack item = new ItemStack(client.level.getBlockState(position).getBlock().asItem());
                    if (!item.isEmpty()) return item;
                }
            }
        }
        AbstractContainerMenu menu = window.session != null ? window.session.menu() : window.legacyMenu;
        if (menu instanceof CraftingMenu) return new ItemStack(Items.CRAFTING_TABLE);
        if (menu instanceof BlastFurnaceMenu) return new ItemStack(Items.BLAST_FURNACE);
        if (menu instanceof SmokerMenu) return new ItemStack(Items.SMOKER);
        if (menu instanceof AbstractFurnaceMenu) return new ItemStack(Items.FURNACE);
        if (menu instanceof BrewingStandMenu) return new ItemStack(Items.BREWING_STAND);
        if (menu instanceof AnvilMenu) return new ItemStack(Items.ANVIL);
        if (menu instanceof BeaconMenu) return new ItemStack(Items.BEACON);
        if (menu instanceof CartographyTableMenu) return new ItemStack(Items.CARTOGRAPHY_TABLE);
        if (menu instanceof CrafterMenu) return new ItemStack(Items.CRAFTER);
        if (menu instanceof EnchantmentMenu) return new ItemStack(Items.ENCHANTING_TABLE);
        if (menu instanceof GrindstoneMenu) return new ItemStack(Items.GRINDSTONE);
        if (menu instanceof LoomMenu) return new ItemStack(Items.LOOM);
        if (menu instanceof SmithingMenu) return new ItemStack(Items.SMITHING_TABLE);
        if (menu instanceof StonecutterMenu) return new ItemStack(Items.STONECUTTER);
        if (menu instanceof DesktopMerchantAccess) return new ItemStack(Items.EMERALD);
        if (menu instanceof net.minecraft.world.inventory.HorseInventoryMenu) return new ItemStack(Items.SADDLE);
        return new ItemStack(window.kind == WindowKind.CONTAINER ? Items.CHEST : Items.BOOK);
    }

    private static boolean workspaceInventoryHud() {
        return singleton != null && singleton.workspaceHud && singleton.externallyPresented() || SaltsInventoryConfig.get().returnHotbarToInventory;
    }

    /** Spatial GUI chooses its projection from the currently visible surfaces. */
    public boolean hasVisibleContainerWorkspace() {
        for (int index = 0; index < this.windows.size(); index++) {
            InventoryWindow window = this.windows.get(index);
            if (!window.apiDisposed && !window.companionHidden && !window.persistentHidden
                && window.kind != WindowKind.INVENTORY && window.kind != WindowKind.CREATIVE
                && window.kind != WindowKind.CHARACTER) return true;
        }
        return false;
    }

    /** Generic public-API adapter. Models, menus and session lifetimes stay owned by this desktop. */
    public com.salts_inventory_update.api.client.desktop.DesktopWorkspace workspaceAccess() {
        return new com.salts_inventory_update.api.client.desktop.DesktopWorkspace() {
            private InventoryWindow find(UUID id) {
                for (InventoryWindow window : InventoryDesktopScreen.this.windows) {
                    if (window.apiInstanceId.equals(id)) return window;
                }
                return null;
            }
            private boolean interactive(InventoryWindow window) {
                if (window == null || window.apiDisposed || window.companionHidden || window.persistentHidden) return false;
                if (externallyPresented() && !window.apiInstanceId.equals(workspaceTransferFirst)
                    && !window.apiInstanceId.equals(workspaceTransferSecond)) return false;
                InventoryWindow modal = apiModalWindow();
                return modal == null || modal == window;
            }
            @Override public boolean isValid() { return current(Minecraft.getInstance()) == InventoryDesktopScreen.this; }
            @Override public boolean isNativeScreenActive() { return Minecraft.getInstance().screen == InventoryDesktopScreen.this; }
            @Override public java.util.List<com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow> windows() {
                return List.copyOf(InventoryDesktopScreen.this.windows).stream().filter(w -> !w.apiDisposed && !w.companionHidden)
                    .map(w -> new com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow(apiWindowHandle(w),
                        attachmentKind(w),
                        w.title.getString(), !workspaceProtectedWindows.contains(w.apiInstanceId) && apiOptions(w).closable())).toList();
            }
            @Override public DesktopWindowHandle ensureWindow(com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow.Kind kind) {
                WindowKind nativeKind = switch (kind) {
                    case PLAYER_INVENTORY -> isCreativePlayer(Minecraft.getInstance()) ? WindowKind.CREATIVE : WindowKind.INVENTORY;
                    case CHARACTER -> WindowKind.CHARACTER;
                    default -> throw new IllegalArgumentException("Only built-in inventory surfaces can be ensured");
                };
                InventoryWindow window = InventoryDesktopScreen.this.windows.stream()
                    .filter(w -> w.kind == nativeKind && w.session == null && w.legacyMenu == null).findFirst().orElse(null);
                if (window == null) {
                    showWindow(nativeKind);
                    window = InventoryDesktopScreen.this.windows.stream()
                        .filter(w -> w.kind == nativeKind && w.session == null && w.legacyMenu == null).findFirst().orElseThrow();
                }
                 window.persistentHidden = false;
                compactWorkspaceInventoryWindow(window);
                return apiWindowHandle(window);
            }
            @Override public void initialize(int width, int height) {
                InventoryDesktopScreen.this.init(Minecraft.getInstance(),width,height);
                compactWorkspaceInventoryWindows();
            }
            @Override public void restoreWindow(UUID id) {
                InventoryWindow window = find(id);
                if (window == null || window.companionHidden) return;

                boolean wasHidden = window.persistentHidden;
                  window.persistentHidden = false;
                compactWorkspaceInventoryWindow(window);
                if (wasHidden && window.session != null) DesktopContainerClient.setSessionVisible(window.session.sessionId(), true);

                commitApiSurface(window);
                notifyApiWindowState(window);
            }
            @Override public void tick() {
                InventoryDesktopScreen.this.tick();
                compactWorkspaceInventoryWindows();
            }
            @Override public void renderWindow(UUID id, GuiGraphicsExtractor raw, int x, int y, float partialTick) {
                InventoryWindow window = find(id);
                if (window == null) return;
                var graphics = raw;
                graphics.nextStratum();
                InventoryWindow previous = workspacePointerWindow;
                workspacePointerWindow = window;
                try {
                    if (window.builtinAttachments.isEmpty()) renderAttachedRecipeBook(graphics, window, x, y, partialTick);
                    InventoryDesktopScreen.this.renderWindow(graphics, window, x, y, partialTick);
                    if (!window.builtinAttachments.isEmpty()) {
                        graphics.nextStratum();
                        renderAttachedRecipeBook(graphics, window, x, y, partialTick);
                    }
                    renderApiOverlay(graphics, window, x, y);
                    if (x != Integer.MIN_VALUE) extractHoveredTooltip(graphics, x, y);
                } finally { workspacePointerWindow = previous; }
            }
            @Override public void renderWindowFrame(GuiGraphicsExtractor graphics,
                    com.salts_inventory_update.api.client.desktop.DesktopWindowBounds bounds, Component title) {
                InventoryDesktopScreen.this.renderSaltWindowFrame(graphics, bounds.x(), bounds.y(),
                    bounds.width(), bounds.height(), title.getString());
            }
            @Override public void renderCarried(GuiGraphicsExtractor raw, int x, int y) {
                var preview = dragCarriedPreview();
                InventoryDesktopScreen.renderCarried(raw, preview.stack(), x, y, Minecraft.getInstance(), preview.countText());
            }
            @Override public ItemStack previewIcon(UUID id) {
                InventoryWindow window = find(id);
                return window == null || window.apiDisposed ? ItemStack.EMPTY : workspacePreviewIcon(window);
            }
            @Override public boolean containsPointer(UUID id, double x, double y) {
                if (!Double.isFinite(x) || !Double.isFinite(y)) return false;
                InventoryWindow window = find(id);
                return interactive(window) && (apiModalWindow() == window || window.contains(x, y)
                    || apiExternalRegionContains(window, x, y) || attachedRecipeBookContains(window, x, y));
            }
            @Override public boolean dismissOutsidePointer(UUID id, double x, double y) {
                if (!Double.isFinite(x) || !Double.isFinite(y)) return false;
                InventoryWindow window = find(id);
                if (!interactive(window) || window.apiPopups == null) return false;
                List<DesktopPopup> popups = List.copyOf(window.apiPopups);
                boolean dismissed = false;
                for (int index = popups.size() - 1; index >= 0; index--) {
                    DesktopPopup popup = popups.get(index);
                    if (popup.contains(window.x, window.y, x, y)) return dismissed;
                    if (popup.dismissOnOutside()) dismissed |= dismissApiPopup(window, popup, DesktopPopup.Dismissal.OUTSIDE_PRESS);
                    if (popup.modal()) return true;
                }
                return dismissed;
            }
            @Override public boolean pointer(UUID id, PointerAction action, double x, double y, int button, double dx, double dy) {
                InventoryWindow window = find(id);
                if (!interactive(window) || !Double.isFinite(x) || !Double.isFinite(y)
                    || !Double.isFinite(dx) || !Double.isFinite(dy)) return false;
                workspacePointerWindow = window; workspaceLastPointerWindow = window;
                try {
                    return switch (action) {
                        case PRESS -> InventoryDesktopScreen.this.mouseClicked(new MouseButtonEvent(x, y, button), false);
                        case RELEASE -> InventoryDesktopScreen.this.mouseReleased(new MouseButtonEvent(x, y, button));
                        case MOVE -> { InventoryDesktopScreen.this.mouseMoved(x, y); yield true; }
                        case DRAG -> InventoryDesktopScreen.this.mouseDragged(new MouseButtonEvent(x, y, button), dx, dy);
                        case SCROLL -> InventoryDesktopScreen.this.mouseScrolled(x, y, dx, dy);
                    };
                } finally { workspacePointerWindow = null; }
            }
            @Override public boolean keyPressed(int key, int scan, int modifiers) {
                // Workspace ownership never forwards movement, inventory toggles or desktop-management shortcuts.
                return isTextInputActive() && InventoryDesktopScreen.this.keyPressed(new KeyEvent(key, scan, modifiers));
            }
            @Override public boolean keyReleased(int key, int scan, int modifiers) {
                return isTextInputActive() && InventoryDesktopScreen.this.keyReleased(new KeyEvent(key, scan, modifiers));
            }
            @Override public boolean charTyped(char character, int modifiers) { return charTyped((int) character, modifiers); }
            @Override public boolean charTyped(int codepoint, int modifiers) { return contextualTypeCodepoint(codepoint, modifiers); }
            @Override public boolean textInputActive(UUID id) {
                InventoryWindow window = find(id);
                return interactive(window) && (window == activeCreativeSearchWindow() || window == activeJeiSearchWindow()
                    || window == activeAnvilEditWindow() || window == apiKeyboardFocusWindow && apiWantsTextInput());
            }
            @Override public List<DesktopWindowBounds> textInputBounds(UUID id) {
                InventoryWindow window=find(id);
                if(!interactive(window)) return List.of();
                if(window.kind==WindowKind.JEI && window.jeiMode==RecipeBrowserMode.INGREDIENTS)
                    return List.of(new DesktopWindowBounds(jeiSearchX(window),jeiSearchY(window),jeiSearchWidth(window),JEI_SEARCH_HEIGHT));
                if(window.kind==WindowKind.CREATIVE && creativeSearchRect(window)!=null) {
                    var rect=creativeSearchRect(window);return List.of(new DesktopWindowBounds(rect.x(),rect.y(),rect.width(),rect.height()));
                }
                if(window.containerMenu() instanceof AnvilMenu) return List.of(new DesktopWindowBounds(anvilContentX(window)+ANVIL_TEXT_FIELD_X,
                    anvilContentY(window)+ANVIL_TEXT_FIELD_Y,ANVIL_TEXT_FIELD_WIDTH,ANVIL_TEXT_FIELD_HEIGHT));
                return apiTextInputBounds(window);
            }
            @Override public Slot hoveredSlot(UUID id, double x, double y) {
                InventoryWindow window = find(id);
                SlotHit hit = interactive(window) && Double.isFinite(x) && Double.isFinite(y)
                    ? window.slotAt(InventoryDesktopScreen.this, x, y) : null;
                return hit == null ? null : hit.slot();
            }
            @Override public List<DesktopSlotHit> visibleSlots(UUID id) {
                InventoryWindow window = find(id);
                if (!interactive(window)) return List.of();
                if (window.kind == WindowKind.INVENTORY && window.apiDefinition == null
                        && window.builtinAttachments.isEmpty() && window.apiSurface.regions().isEmpty()) {
                    List<Slot> slots = mainInventorySlots();
                    SlotGridLayout layout = storageLayout(window, virtualSlotCount(slots.size()));
                    window.scrollRow = clamp(window.scrollRow, 0, layout.maxScrollRow());
                    return layout.inventoryTargets(playerMenu(), slots, window.contentX(), window.contentY(),
                        window.scrollRow, usesInventoryWindowHotbar() ? hotbarSlots() : List.of(),
                        inventoryHotbarX(window), inventoryHotbarY(window));
                }
                Set<DesktopSlotHit> result = new LinkedHashSet<>();
                // Native slots expose a sixteen-pixel hit area. Sampling every half-slot finds
                // custom/native layouts through their existing hit tester, including scroll offsets.
                sampleSlots(window, window.x, window.y, window.width, window.height, result);
                for (DesktopWindowRegion region : apiExternalRegions(window)) {
                    if (region != null && region.interactive()) sampleSlots(window,
                        (long) window.x + region.x(), (long) window.y + region.y(), region.width(), region.height(), result);
                }
                return List.copyOf(result);
            }
            @Override public List<DesktopWindowBounds> visibleControls(UUID id) {
                InventoryWindow window = find(id);
                return interactive(window) ? workspaceControlBounds(window) : List.of();
            }
            @Override public List<com.salts_inventory_update.api.client.desktop.DesktopControllerTarget> controllerTargets(UUID id) {
                InventoryWindow window = find(id);
                return interactive(window) ? workspaceControllerTargets(window, visibleSlots(id)) : List.of();
            }
            @Override public boolean scrollController(UUID id, double x, double y, int direction, boolean edgeOnly) {
                InventoryWindow window = find(id);
                return interactive(window) && workspaceControllerScroll(window, x, y, direction, edgeOnly);
            }
            @Override public boolean controllerScrollAvailable(UUID id, double x, double y) {
                InventoryWindow window = find(id);
                return interactive(window) && workspaceControllerScrollAvailable(window, x, y);
            }
            @Override public boolean creativeHotbarAt(UUID id, double x, double y, boolean stack) {
                InventoryWindow window = find(id);
                if (!interactive(window) || window.kind != WindowKind.CREATIVE
                        || !Double.isFinite(x) || !Double.isFinite(y)) return false;
                CreativeItemHit hit = creativeItemAt(window, x, y);
                if (hit == null) return false;
                workspaceCreativeHotbar(hit.stack(), stack);
                return true;
            }
            @Override public boolean creativeCatalogAt(UUID id, double x, double y) {
                InventoryWindow window = find(id);
                return interactive(window) && Double.isFinite(x) && Double.isFinite(y)
                    && creativeItemAt(window, x, y, false) != null;
            }
            @Override public boolean creativeHotbarDeleteAt(UUID id, double x, double y) {
                InventoryWindow window = find(id);
                if (!interactive(window) || !Double.isFinite(x) || !Double.isFinite(y)) return false;
                SlotHit hit = window.slotAt(InventoryDesktopScreen.this, x, y);
                return workspaceCreativeHotbarDeleteTarget(window, hit) && hit.slot().hasItem();
            }
            @Override public DesktopWindowBounds presentationBounds(UUID id) {
                InventoryWindow window = find(id);
                if (window == null) throw new IllegalArgumentException("Unknown workspace window: " + id);
                DesktopWindowBounds bounds = new DesktopWindowBounds(window.x, window.y, window.width, window.height);
                if(window.kind==WindowKind.JEI) {
                    var visual=visibleWindowBounds(window);
                    bounds=new DesktopWindowBounds(visual.x(),visual.y(),visual.width(),visual.height());
                }
                if (window.kind == WindowKind.CREATIVE) {
                    for (var placement : creativeTabsForPage(window)) {
                        CreativeTabRect rect = creativeTabRect(window, placement);
                        bounds = WorkspaceSurfaceGeometry.union(bounds,
                            new DesktopWindowBounds(rect.x(), rect.y(), rect.width(), rect.height()));
                    }
                }
                for (DesktopWindowRegion region : apiExternalRegions(window)) {
                    if (region.width() > 0 && region.height() > 0 && (region.visual() || region.interactive())) {
                        bounds = WorkspaceSurfaceGeometry.union(bounds,
                            new DesktopWindowBounds(window.x + region.x(), window.y + region.y(), region.width(), region.height()));
                    }
                }
                RecipeBookComponent recipeBook = visibleRecipeBook(window);
                if (recipeBook != null) {
                    updateRecipeBookPosition(window, recipeBook);
                    bounds = WorkspaceSurfaceGeometry.union(bounds, new DesktopWindowBounds(
                        window.recipeBookX - RECIPE_BOOK_TAB_LEFT_OVERHANG, window.recipeBookY,
                        recipeBookBoundsWidth(), RECIPE_BOOK_HEIGHT));
                    for (DesktopWindowBounds control : recipeBookControlBounds(window)) {
                        bounds = WorkspaceSurfaceGeometry.union(bounds, control);
                    }
                    DesktopWindowBounds overlay = recipeBookOverlayBounds(window);
                    if (overlay != null) bounds = WorkspaceSurfaceGeometry.union(bounds, overlay);
                }
                return bounds;
            }
            private void sampleSlots(InventoryWindow window, long left, long top, int width, int height, Set<DesktopSlotHit> result) {
                for (long y = top; y < top + height; y += SLOT_ITEM_SIZE / 2) {
                    for (long x = left; x < left + width; x += SLOT_ITEM_SIZE / 2) {
                        if (!window.contains(x, y) && !apiExternalRegionContains(window, x, y)) continue;
                        SlotHit hit = window.slotAt(InventoryDesktopScreen.this, x, y);
                        if (hit != null && hit.slotId() >= 0 && hit.slot().isActive()) result.add(new DesktopSlotHit(hit.slotId(), hit.x(), hit.y()));
                    }
                }
            }
            @Override public void clickAt(UUID id, double x, double y, int button, ClickType type) {
                InventoryWindow window = find(id);
                SlotHit hit = interactive(window) && Double.isFinite(x) && Double.isFinite(y)
                    ? window.slotAt(InventoryDesktopScreen.this, x, y) : null;
                if (hit == null) return;
                workspaceLastPointerWindow = window;
                if (type == ClickType.QUICK_MOVE) {
                    if (!workspaceDeleteCreativeHotbar(window, hit)) quickMoveSlot(hit);
                }
                else InventoryDesktopScreen.this.slotClicked(hit, button, type);
            }
            @Override public void dropCarried(int button) { dropCarriedOutside(button); }
            @Override public ItemStack carriedStack() { return InventoryDesktopScreen.this.sharedCarried.copy(); }
            @Override public void cancelInput() { clearTransientInteractionState("external-presentation"); setApiKeyboardFocus(null); stopWorldAttack(); stopWorldUse(); }
            @Override public void transferPair(UUID first, UUID second) {
                workspaceTransferFirst = first; workspaceTransferSecond = second;
                if (apiKeyboardFocusWindow != null && !apiKeyboardFocusWindow.apiInstanceId.equals(first)
                        && !apiKeyboardFocusWindow.apiInstanceId.equals(second)) setApiKeyboardFocus(null);
                for (InventoryWindow window : List.copyOf(InventoryDesktopScreen.this.windows)) {
                    if (!window.apiInstanceId.equals(first) && !window.apiInstanceId.equals(second)) clearPopupStateFor(window);
                }
            }
            @Override public void protectWindow(UUID id) { workspaceProtectedWindows.add(id); }
            @Override public boolean sortWindow(UUID id, boolean force) {
                InventoryWindow window = find(id);
                return window != null && sortIntoOpenWindows(window, force);
            }
            @Override public boolean canSortWindow(UUID id) {
                InventoryWindow window = find(id);
                return window != null && sharedCarried.isEmpty()
                    && InventoryDesktopScreen.this.canSortWindow(window, false);
            }
            @Override public void forceInventoryHud(boolean enabled) {
                // A host switches its input mode before releasing presentation ownership.
                // Remember the previous forced surface without querying that new input mode.
                boolean old = workspaceHud || SaltsInventoryConfig.get().returnHotbarToInventory;
                workspaceHud = enabled;
                if (old != workspaceInventoryHud()) refreshInventoryWindowLayout(old);
                if (enabled) compactWorkspaceInventoryWindows();
                else restoreWorkspaceInventoryWindows();
            }
            @Override public com.salts_inventory_update.api.client.desktop.DesktopContextualMenu contextualMenu(UUID id) {
                InventoryWindow window = find(id);
                return interactive(window) ? contextualSnapshot(window) : com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.NONE;
            }
            @Override public boolean craftToWindow(UUID sourceId, UUID destinationId, ResourceLocation recipe) {
                return contextualCraftToWindow(sourceId, destinationId, recipe, false);
            }
            @Override public boolean craftStackToWindow(UUID sourceId, UUID destinationId, ResourceLocation recipe) {
                return contextualCraftToWindow(sourceId, destinationId, recipe, true);
            }
            private boolean contextualCraftToWindow(UUID sourceId, UUID destinationId, ResourceLocation recipe, boolean stack) {
                InventoryWindow source = find(sourceId), destination = find(destinationId);
                if (!interactive(source) || !interactive(destination) || source == destination
                    || !(contextualNativeMenu(source) instanceof RecipeBookMenu<?, ?>)
                    || destination.kind == WindowKind.CHARACTER || destination.kind == WindowKind.CREATIVE || !sharedCarried.isEmpty()) return false;
                int targetSession = destination.kind == WindowKind.INVENTORY ? DesktopPackets.PLAYER_MENU_SESSION
                    : destination.session == null ? Integer.MIN_VALUE : destination.session.sessionId();
                var option = contextualSnapshot(source).recipes().stream().filter(entry -> entry.id().equals(recipe)).findFirst().orElse(null);
                if (targetSession == Integer.MIN_VALUE || option == null || !option.craftable()
                    || !stack && !contextualOutputFits(destination, option.output())) return false;
                int sourceSession = source.kind == WindowKind.CHARACTER ? DesktopPackets.PLAYER_MENU_SESSION : source.session.sessionId();
                return stack ? DesktopContainerClient.craftStackToWindow(sourceSession, targetSession, recipe)
                    : DesktopContainerClient.craftToWindow(sourceSession, targetSession, recipe);
            }
            @Override public boolean prepareCookingRecipe(UUID sourceId, ResourceLocation recipe) {
                InventoryWindow source = find(sourceId);
                if (!interactive(source) || source.session == null || !(contextualNativeMenu(source) instanceof AbstractFurnaceMenu) || !sharedCarried.isEmpty()) return false;
                var option = contextualSnapshot(source).recipes().stream().filter(entry -> entry.id().equals(recipe)).findFirst().orElse(null);
                return option != null && option.craftable() && DesktopContainerClient.prepareCookingRecipe(source.session.sessionId(), recipe);
            }
            @Override public boolean beginRecipeHover(UUID sourceId) {
                InventoryWindow source = find(sourceId);
                AbstractContainerMenu menu = source == null ? null : contextualNativeMenu(source);
                if (!interactive(source) || !(menu instanceof RecipeBookMenu<?, ?> || menu instanceof AbstractFurnaceMenu)
                    || !sharedCarried.isEmpty()) return false;
                int session = source.kind == WindowKind.CHARACTER ? DesktopPackets.PLAYER_MENU_SESSION
                    : source.session == null ? Integer.MIN_VALUE : source.session.sessionId();
                if (session == Integer.MIN_VALUE) return false;
                if (contextualHoverSession != Integer.MIN_VALUE) DesktopContainerClient.endRecipeHover(contextualHoverSession);
                contextualHoverSource = null; contextualHoverSession = Integer.MIN_VALUE;
                if (!DesktopContainerClient.beginRecipeHover(session)) return false;
                contextualHoverSource = sourceId; contextualHoverSession = session;
                return true;
            }
            @Override public boolean updateRecipeHover(UUID sourceId, ResourceLocation recipe) {
                InventoryWindow source = find(sourceId);
                return sourceId != null && sourceId.equals(contextualHoverSource) && interactive(source)
                    && DesktopContainerClient.updateRecipeHover(contextualHoverSession, recipe);
            }
            @Override public void endRecipeHover(UUID sourceId) {
                if (sourceId == null || !sourceId.equals(contextualHoverSource)) return;
                int session = contextualHoverSession;
                contextualHoverSource = null; contextualHoverSession = Integer.MIN_VALUE;
                DesktopContainerClient.endRecipeHover(session);
            }
            @Override public List<com.salts_inventory_update.api.client.desktop.DesktopRecipeGhost> recipeHoverGhosts(UUID sourceId) {
                return sourceId != null && sourceId.equals(contextualHoverSource)
                    ? DesktopContainerClient.recipeHoverGhosts(contextualHoverSession) : List.of();
            }
            @Override public boolean recipeHoverRejected(UUID sourceId) {
                return sourceId != null && sourceId.equals(contextualHoverSource)
                    && DesktopContainerClient.recipeHoverRejected(contextualHoverSession);
            }
            @Override public void setCharacterEffectsPresentation(boolean enabled) {
                characterEffectsPresentation = enabled;
            }
            @Override public void setContextualRecipePresentation(boolean enabled) {
                contextualRecipePresentation = enabled;
                if (!enabled) clearContextualHover();
            }
            @Override public com.salts_inventory_update.api.client.desktop.DesktopContextualBookHint contextualBookHint(UUID id) {
                InventoryWindow window = find(id);
                return window == null || window.apiDisposed ? null : contextualHint(window);
            }
            @Override public boolean selectContextualTab(UUID id, ResourceLocation tabId) {
                InventoryWindow window = find(id);
                if (!interactive(window) || window.kind != WindowKind.CREATIVE || tabId == null) return false;
                for (CreativeModeTab tab : creativeTabLayout().tabs()) {
                    if (tabId.equals(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab))) {
                        selectCreativeTab(window, tab, false);
                        return true;
                    }
                }
                return false;
            }
            @Override public void closeClosableWindows() {
                for (InventoryWindow window : List.copyOf(InventoryDesktopScreen.this.windows)) {
                    if (!workspaceProtectedWindows.contains(window.apiInstanceId) && apiOptions(window).closable()) closeWindow(window, "external-close-all", true);
                }
                DesktopContainerClient.finishWorkspace();
                cancelInput();
            }
        };
    }

    private com.salts_inventory_update.api.client.desktop.DesktopContextualMenu contextualSnapshot(InventoryWindow window) {
        var none = com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.NONE;
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.level == null) return none;
        if (window.kind == WindowKind.CREATIVE) {
            CreativeModeTab selected = selectedCreativeTab(window);
            var tabs = creativeTabLayout().tabs().stream().map(tab -> new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Tab(
                BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab), tab.getDisplayName().getString(), tab.getIconItem(), tab == selected)).toList();
            return new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu(
                com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.CREATIVE, List.of(), List.of(), tabs);
        }
        AbstractContainerMenu nativeMenu=contextualNativeMenu(window);
        if (!(nativeMenu instanceof RecipeBookMenu<?, ?> recipeMenu)) return none;
        boolean crafting=nativeMenu instanceof CraftingMenu || nativeMenu instanceof InventoryMenu;
        AbstractFurnaceMenu furnace=nativeMenu instanceof AbstractFurnaceMenu menu?menu:null;
        if(!crafting && furnace==null)return none;
        var contents=new net.minecraft.world.entity.player.StackedContents();
        List<Slot> availableSlots=contextualAvailableSlots();
        List<ItemStack> available=availableSlots.stream().map(Slot::getItem).toList();
        for(ItemStack stack:available)contents.accountSimpleStack(stack);
        var categories=contextualCategories(nativeMenu);
        int nativeWidth=crafting?recipeMenu.getGridWidth():1,nativeHeight=crafting?recipeMenu.getGridHeight():1;
        var recipes=new ArrayList<com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Recipe>();
        Set<ResourceLocation> seen=new HashSet<>();
        var book=this.minecraft.player.getRecipeBook();
        for(var category:net.minecraft.client.RecipeBookCategories.getCategories(recipeMenu.getRecipeBookType())) {
            if(net.minecraft.client.RecipeBookCategories.AGGREGATE_CATEGORIES.containsKey(category))continue;
            for(var collection:book.getCollection(category))for(var entry:collection.getRecipes()) {
                var recipe=entry.value();
                if(!book.contains(entry) || !seen.add(entry.id()) || recipe.isSpecial() || !recipe.canCraftInDimensions(nativeWidth,nativeHeight))continue;
                if(crafting && !(recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe))continue;
                if(furnace!=null && (!(recipe instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe cooking)
                    || cooking.getType()!=(furnace instanceof SmokerMenu?net.minecraft.world.item.crafting.RecipeType.SMOKING:
                        furnace instanceof BlastFurnaceMenu?net.minecraft.world.item.crafting.RecipeType.BLASTING:net.minecraft.world.item.crafting.RecipeType.SMELTING)))continue;
                ItemStack output=recipe.getResultItem(this.minecraft.level.registryAccess());
                if(output.isEmpty() || !output.isItemEnabled(this.minecraft.level.enabledFeatures()))continue;
                var ingredients=recipe.getIngredients();
                int gridWidth=1,gridHeight=1;
                if(recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped) {gridWidth=shaped.getWidth();gridHeight=shaped.getHeight();}
                else if(crafting) {gridWidth=Math.min(nativeWidth,Math.max(1,ingredients.size()));gridHeight=(ingredients.size()+gridWidth-1)/gridWidth;}
                List<com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Ingredient> grid=new ArrayList<>(),requirements=new ArrayList<>();
                for(var ingredient:ingredients) {
                    List<ItemStack> alternatives=java.util.Arrays.stream(ingredient.getItems()).map(ItemStack::copy).toList();
                    grid.add(contextualIngredient(alternatives,1,available));
                    if(ingredient.isEmpty())continue;
                    int existing=-1;
                    for(int i=0;i<requirements.size();i++)if(contextualSameAlternatives(requirements.get(i).alternatives(),alternatives)){existing=i;break;}
                    if(existing<0)requirements.add(contextualIngredient(alternatives,1,available));
                    else {var previous=requirements.get(existing);requirements.set(existing,new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Ingredient(alternatives,previous.required()+1,previous.available()));}
                }
                boolean craftable=contents.canCraft(recipe,null);
                if(furnace!=null) {
                    List<ItemStack> fuels=net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.getFuel().keySet().stream().map(net.minecraft.world.item.Item::getDefaultInstance).toList();
                    ItemStack currentInput=furnace.getSlot(0).getItem(),currentFuel=furnace.getSlot(1).getItem();
                    Slot inputSlot=furnace.getSlot(0),fuelSlot=furnace.getSlot(1);
                    boolean hoverActive=window.session!=null && DesktopContainerClient.recipeHoverActive(window.session.sessionId());
                    var sources=new ArrayList<>(availableSlots.stream().filter(slot->!(slot.container==inputSlot.container && slot.getContainerSlot()==inputSlot.getContainerSlot())
                        && !(slot.container==fuelSlot.container && slot.getContainerSlot()==fuelSlot.getContainerSlot())).map(Slot::getItem).toList());
                    if(hoverActive && !currentInput.isEmpty())sources.add(currentInput);
                    var ingredient=ingredients.isEmpty()?null:ingredients.getFirst();
                    var allocation=com.salts_inventory_update.internal.desktop.ContextualCookingAvailability.allocate(sources,
                        stack->ingredient!=null && contextualUsable(stack) && ingredient.test(stack) && inputSlot.mayPlace(stack)
                            && (hoverActive || currentInput.isEmpty() || ItemStack.isSameItemSameComponents(currentInput,stack))
                            && (hoverActive?1:currentInput.getCount()+1)<=Math.min(stack.getMaxStackSize(),inputSlot.getMaxStackSize(stack)),
                        stack->contextualFuel(stack) && fuelSlot.mayPlace(stack),!furnace.isLit() && currentFuel.isEmpty());
                    int fuelCount=(int)Math.min(Integer.MAX_VALUE,(long)allocation.fuelAvailable()+(contextualFuel(currentFuel)?currentFuel.getCount():0));
                    if(!furnace.isLit())requirements.add(new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Ingredient(fuels,1,fuelCount));
                    craftable &= allocation.ready() && (furnace.isLit() || currentFuel.isEmpty() || contextualFuel(currentFuel))
                        && contextualCookingFits(furnace,grid.getFirst().alternatives(),output,hoverActive);
                }
                recipes.add(new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Recipe(entry.id(),contextualCategoryId(category),output,gridWidth,gridHeight,grid,requirements,craftable));
            }
        }
        var station=new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Station(nativeWidth,nativeHeight,
            furnace==null?ItemStack.EMPTY:furnace.getSlot(0).getItem(),furnace==null?ItemStack.EMPTY:furnace.getSlot(1).getItem(),
            furnace==null?recipeMenu.getSlot(recipeMenu.getResultSlotIndex()).getItem():furnace.getSlot(2).getItem(),furnace==null?0:furnace.getBurnProgress(),furnace==null?0:furnace.getLitProgress());
        return new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu(furnace==null?com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.CRAFTING:com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.COOKING,categories,recipes,List.of(),station);
    }

    private static ResourceLocation contextualCategoryId(net.minecraft.client.RecipeBookCategories category) {
        return ResourceLocation.withDefaultNamespace(category.name().toLowerCase(java.util.Locale.ROOT));
    }

    private List<com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Category> contextualCategories(AbstractContainerMenu menu) {
        List<com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Category> result=new ArrayList<>();
        if(!(menu instanceof RecipeBookMenu<?, ?> recipeMenu))return List.of();
        result.add(new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Category(ResourceLocation.withDefaultNamespace(menu instanceof AbstractFurnaceMenu?"cooking_all":"crafting_all"),"All recipes",new ItemStack(menu instanceof SmokerMenu?Items.SMOKER:menu instanceof BlastFurnaceMenu?Items.BLAST_FURNACE:menu instanceof AbstractFurnaceMenu?Items.FURNACE:Items.CRAFTING_TABLE)));
        for(var category:net.minecraft.client.RecipeBookCategories.getCategories(recipeMenu.getRecipeBookType())) {
            if(net.minecraft.client.RecipeBookCategories.AGGREGATE_CATEGORIES.containsKey(category))continue;
            String title=switch(category) {
                case CRAFTING_BUILDING_BLOCKS,FURNACE_BLOCKS,BLAST_FURNACE_BLOCKS->"Building blocks";
                case CRAFTING_REDSTONE->"Redstone";
                case CRAFTING_EQUIPMENT->"Equipment";
                case FURNACE_FOOD,SMOKER_FOOD->"Food";
                default->"Miscellaneous";
            };
            ItemStack icon=category.getIconItems().isEmpty()?new ItemStack(Items.BOOK):category.getIconItems().getFirst();
            result.add(new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Category(contextualCategoryId(category),title,icon));
        }
        return List.copyOf(result);
    }

    private AbstractContainerMenu contextualNativeMenu(InventoryWindow window) {
        return window.kind == WindowKind.CHARACTER ? this.playerMenu() : window.containerMenu();
    }

    private void clearContextualHover() {
        int session = this.contextualHoverSession;
        this.contextualHoverSource = null;
        this.contextualHoverSession = Integer.MIN_VALUE;
        if (session != Integer.MIN_VALUE) DesktopContainerClient.endRecipeHover(session);
    }

    private List<Slot> contextualAvailableSlots() {
        return this.availableRecipeSlots(Set.of());
    }

    private List<Slot> availableRecipeSlots(Set<PhysicalSlotKey> excluded) {
        var sources = new RecipeSourcePool(this.player(), excluded);
        sources.collect(this.playerMenu());
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.session != null && !window.apiDisposed && !window.companionHidden && !window.persistentHidden) {
                sources.collect(window.session.menu());
            }
        }
        return sources.slots();
    }

    private static boolean contextualCookingFits(AbstractFurnaceMenu furnace, List<ItemStack> alternatives, ItemStack output, boolean hoverActive) {
        ItemStack input = furnace.getSlot(0).getItem(), currentOutput = furnace.getSlot(2).getItem();
        return (hoverActive || input.isEmpty() || alternatives.stream().anyMatch(option -> ItemStack.isSameItemSameComponents(input, option)))
            && (hoverActive || input.getCount() < furnace.getSlot(0).getMaxStackSize(input.isEmpty() && !alternatives.isEmpty() ? alternatives.getFirst() : input))
            && (currentOutput.isEmpty() || ItemStack.isSameItemSameComponents(currentOutput, output))
            && currentOutput.getCount() + output.getCount() <= Math.min(output.getMaxStackSize(), furnace.getSlot(2).getMaxStackSize(output));
    }

    private com.salts_inventory_update.api.client.desktop.DesktopContextualBookHint contextualHint(InventoryWindow window) {
        AbstractContainerMenu menu = contextualNativeMenu(window);
        DesktopWindowBounds activation;
        var kind = com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.CRAFTING;
        if (window.kind == WindowKind.CHARACTER && menu instanceof RecipeBookMenu<?, ?>) activation = new DesktopWindowBounds(
            characterContentX(window) + CHARACTER_CRAFT_X - 2, characterContentY(window) + CHARACTER_CRAFT_Y - 2, 40, 40);
        else if (menu instanceof CraftingMenu) activation = new DesktopWindowBounds(craftingTableContentX(window) - 2, craftingTableContentY(window) - 2, 58, 58);
        else if (menu instanceof AbstractFurnaceMenu) {
            kind = com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.COOKING;
            activation = new DesktopWindowBounds(furnaceContentX(window) - 2, furnaceContentY(window) - 2, 22, 22);
        } else if (window.kind == WindowKind.CREATIVE) {
            kind = com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Kind.CREATIVE;
            activation = new DesktopWindowBounds(window.x, window.y, window.width, window.height);
        } else return null;
        return new com.salts_inventory_update.api.client.desktop.DesktopContextualBookHint(kind, activation,
            new DesktopWindowBounds(window.x + window.width - 23, window.y + TOP_BAR_HEIGHT + 2, 20, 18));
    }

    private static boolean contextualSameAlternatives(List<ItemStack> first, List<ItemStack> second) {
        return first.size() == second.size() && first.stream().allMatch(stack -> second.stream().anyMatch(other -> ItemStack.isSameItemSameComponents(stack, other)));
    }

    private boolean contextualOutputFits(InventoryWindow destination, ItemStack output) {
        List<Slot> slots;
        if (destination.kind == WindowKind.INVENTORY) slots = this.minecraft.player.inventoryMenu.slots.stream().filter(slot ->
            slot.container == com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player) && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 36
                || InventoryExpansion.isExtraSlot(slot)).toList();
        else slots = destination.session == null ? List.of() : destination.session.containerSlots();
        long capacity = 0;
        for (Slot slot : slots) {
            if (!slot.isActive() || slot.isFake() || !slot.mayPlace(output) || DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, slot)) continue;
            ItemStack present = slot.getItem();
            if (!present.isEmpty() && !ItemStack.isSameItemSameComponents(present, output)) continue;
            capacity += Math.max(0, Math.min(output.getMaxStackSize(), slot.getMaxStackSize(output)) - present.getCount());
            if (capacity >= output.getCount()) return true;
        }
        return false;
    }

    private static com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Ingredient contextualIngredient(
        List<ItemStack> alternatives, int required, List<ItemStack> available) {
        int count = 0;
        for (ItemStack stack : available) if (!stack.isEmpty() && contextualUsable(stack)
            && alternatives.stream().anyMatch(option -> option.is(stack.getItem()))) count += stack.getCount();
        return new com.salts_inventory_update.api.client.desktop.DesktopContextualMenu.Ingredient(alternatives, required, count);
    }

    public static InventoryDesktopScreen getOrCreate(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            throw new IllegalStateException("Cannot create inventory desktop without a local player");
        }

        if (singleton != null && singleton.owner != player) {
            singleton.clearForOwnerChange("player/world changed");
            singleton = null;
        }

        if (singleton == null) {
            singleton = new InventoryDesktopScreen(minecraft);
        } else {
            DesktopDebug.trace("client singleton reused id={}", singleton.desktopId);
        }

        singleton.minecraft = minecraft;
        singleton.font = minecraft.font;
        singleton.owner = player;
        if (singleton.sharedCarried.isEmpty()) {
            singleton.sharedCarried = player.inventoryMenu.getCarried().copy();
        }
        return singleton;
    }

    public static @Nullable InventoryDesktopScreen current(Minecraft minecraft) {
        if (singleton == null || minecraft.player == null || singleton.owner != minecraft.player) {
            return null;
        }

        return singleton;
    }

    /** Explicit developer action; ordinary API definitions are never replaced by the inspector. */
    public boolean inspectNativeWindow() {
        for(int i=this.windows.size()-1;i>=0;i--) {
            InventoryWindow window=this.windows.get(i);
            if(window.persistentHidden||window.companionHidden||!(window.apiDefinition instanceof com.salts_inventory_update.client.automatic.AutomaticNativeWindow))continue;
            var editor=window.apiDefinition instanceof com.salts_inventory_update.client.automatic.NativeTemplateWindow existing?existing:
                new com.salts_inventory_update.client.automatic.NativeTemplateWindow((com.salts_inventory_update.client.automatic.AutomaticNativeWindow.State)window.apiState,null);
            window.apiDefinition=editor;editor.enableInspector();this.setFocusedWindow(window);return true;
        }
        return false;
    }

    static @Nullable DesktopContainerSession sessionForNetworking(Minecraft minecraft, int sessionId) {
        InventoryDesktopScreen screen = current(minecraft);
        return screen == null ? null : screen.session(sessionId);
    }

    /** Called by the public client API; client-only models never bind an inventory menu. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static @Nullable DesktopWindowHandle openApiView(
        Minecraft minecraft, String key, Object model, Component title, DesktopWindowDefinition definition
    ) {
        if (!minecraft.isSameThread()) throw new IllegalStateException("Open desktop views on the client main thread");
        if (!SaltsInventoryRuntime.isEnabled() || minecraft.player == null) return null;
        InventoryDesktopScreen screen = getOrCreate(minecraft);
        for (InventoryWindow existing : screen.windows) {
            if (key.equals(existing.apiViewKey)) {
                if (existing.apiModel != model) throw new IllegalStateException("View instance key already belongs to another model: " + key);
                var handle = screen.apiWindowHandle(existing);
                handle.focus();
                return handle;
            }
        }
        var setup = new DesktopWindowSetupContext(minecraft, model, title, Integer.MIN_VALUE, key,
            List.of(), 240, 160, 256, 192);
        DesktopWindowSize size;
        try { size = java.util.Objects.requireNonNull(definition.defaultSize(setup), "defaultSize"); }
        catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                key, "create-view", "View size callback failed", failure);
            return null;
        }
        InventoryWindow window = new InventoryWindow(WindowKind.CLIENT_API, title, 0, 0, size.width(), size.height());
        window.apiModel = model;
        window.apiViewKey = key;
        if (!screen.initializeApiWindow(window, definition, setup)) return null;
        screen.placeOrRestoreWindow(window, WindowPlacement.CENTER);
        screen.windows.add(window);
        screen.hotbarOnly = false;
        screen.showIfNeeded(minecraft);
        if (!screen.apiOpened(window)) return screen.apiWindowHandle(window);
        screen.setFocusedWindow(window);
        screen.handleWindowOpened(window, "api-view-add");
        return screen.apiWindowHandle(window);
    }

    static boolean canStartFallbackTitleDrag(DesktopHitRole role, boolean slotHit) {
        return role != DesktopHitRole.SLOT && !slotHit;
    }

    private boolean beginSurfaceInteraction(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        if (window.apiDefinition == null || this.surfaceControlAt(window, event.x(), event.y()) != null) return false;
        DesktopHitRole role = window.apiSurface.hitRole(window.x, window.y, window.width, window.height, event.x(), event.y());
        if (this.externallyPresented() && (role == DesktopHitRole.MOVE || role.resizing())) return true;
        if (role == DesktopHitRole.MOVE && event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return this.requestApiWindowAction(window, DesktopWindowAction.MANAGEMENT_MENU);
        }
        if (role == DesktopHitRole.CONTROL || role == DesktopHitRole.POPUP) {
            if (this.apiMouseClicked(window, event, doubleClick)) this.captureApiPointer(window, event);
            this.commitApiSurface(window);
            return true;
        }
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT || window.slotAt(this, event.x(), event.y()) != null) return false;
        if (role == DesktopHitRole.MOVE && this.apiActionAvailable(window, DesktopWindowAction.MOVE)) {
            this.cancelApiPointerCapture(null);
            this.clearSlotInteractionState("surface-move");
            this.movingWindow = window;
            this.resizingWindow = null;
            this.moveOffsetX = (int) event.x() - window.x;
            this.moveOffsetY = (int) event.y() - window.y;
            return true;
        }
        if (role.resizing() && this.apiActionAvailable(window, DesktopWindowAction.RESIZE)) {
            this.cancelApiPointerCapture(null);
            this.clearSlotInteractionState("surface-resize");
            this.resizingWindow = window;
            this.movingWindow = null;
            this.resizeStartMouseX = (int) event.x();
            this.resizeStartMouseY = (int) event.y();
            this.resizeStartWindowX = window.x;
            this.resizeStartWindowY = window.y;
            this.resizeStartWidth = window.width;
            this.resizeStartHeight = window.height;
            this.surfaceResizeRole = role;
            return true;
        }
        return false;
    }

    /** Reload listeners marshal here on the client thread; worlds do not repeat provider registration. */
    public static void resourcesReloaded() {
        apiResourceRevision++;
        com.salts_inventory_update.client.automatic.NativeProfileFiles.reload();
        DesktopContainerClient.refreshNativeTemplates();
        if (singleton == null) return;
        for (InventoryWindow window : List.copyOf(singleton.windows)) {
            try {
                singleton.notifyApiEnvironment(window);
                singleton.commitApiSurface(window);
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    window.debugName(), "resource-reload", "Resource callback failed", failure);
            }
        }
    }

    private DesktopWindowEnvironment currentApiEnvironment() {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.getWindow() == null) {
            return new DesktopWindowEnvironment(Math.max(0, this.width), Math.max(0, this.height), 1, apiResourceRevision);
        }
        var viewport = client.getWindow();
        return new DesktopWindowEnvironment(viewport.getGuiScaledWidth(), viewport.getGuiScaledHeight(),
            viewport.getGuiScale(), apiResourceRevision);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void notifyApiEnvironment(InventoryWindow window) {
        if (window.apiDefinition == null || window.apiDisposed) return;
        DesktopWindowEnvironment environment = this.currentApiEnvironment();
        if (environment.equals(window.apiEnvironment)) return;
        if (window.apiEnvironment != null) this.cancelApiInput(window, "environment-change");
        if (window.apiDisposed) return;
        window.apiEnvironment = environment;
        ((DesktopWindowDefinition) window.apiDefinition).environmentChanged(
            this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), environment);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private String apiLayoutRevision(InventoryWindow window) {
        String revision = java.util.Objects.requireNonNull(((DesktopWindowDefinition) window.apiDefinition)
            .layoutRevision(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)), "layoutRevision");
        if (revision.length() > 256) throw new IllegalArgumentException("Layout revision exceeds 256 characters");
        return revision;
    }

    @Override
    protected void updateNarrationState(net.minecraft.client.gui.narration.NarrationElementOutput output) {
        InventoryWindow owner = this.apiModalWindow();
        if (owner == null) owner = this.apiKeyboardFocusWindow;
        if (owner == null || owner.apiDisposed || owner.persistentHidden || owner.apiDefinition == null) {
            super.updateNarrationState(output);
            return;
        }
        this.apiNarrate(owner, output);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiNarrate(InventoryWindow owner, net.minecraft.client.gui.narration.NarrationElementOutput output) {
        try {
            if (owner.apiControlFocus != null) {
                output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE,
                    this.managementControlLabel(owner, WindowControl.valueOf(owner.apiControlFocus.name())));
                output.add(net.minecraft.client.gui.narration.NarratedElementType.USAGE,
                    Component.translatable("narration.salts_inventory_update.management_control"));
                return;
            }
            ((DesktopWindowDefinition) owner.apiDefinition).narrate(
                this.apiContext(owner, null, Integer.MIN_VALUE, Integer.MIN_VALUE), output);
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                owner.debugName(), "narration", "Narration callback failed", failure);
        }
    }

    private @Nullable InventoryWindow gestureWindow(SlotHit hit) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.containerMenu() == hit.menu() && window.sessionId() == hit.sessionId()) return window;
        }
        return null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void publishApiGesture(DesktopGestureEvent.Outcome outcome, String reason) {
        if (this.apiGestureId == 0) return;
        if (this.apiGestureObservers == null) this.apiGestureObservers = new java.util.HashSet<>();
        List<SlotHit> hits = this.dragDistribution != null ? this.dragDistribution.slots()
            : this.pendingSlotClick == null ? List.of() : List.of(this.pendingSlotClick.hit());
        for (SlotHit hit : hits) {
            InventoryWindow window = this.gestureWindow(hit);
            if (window != null && window.apiDefinition != null && !window.apiClosedDelivered) this.apiGestureObservers.add(window);
        }
        DesktopGestureEvent event = new DesktopGestureEvent(this.apiGestureId, outcome, reason);
        List<InventoryWindow> observers = List.copyOf(this.apiGestureObservers);
        boolean terminal = outcome == DesktopGestureEvent.Outcome.COMPLETED || outcome == DesktopGestureEvent.Outcome.CANCELLED;
        if (terminal) { this.apiGestureId = 0; this.apiGestureOwner = null; this.apiGestureObservers.clear(); }
        for (InventoryWindow window : observers) {
            if (window.apiClosedDelivered) continue;
            try { ((DesktopWindowDefinition) window.apiDefinition).gestureChanged(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event); }
            catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    window.debugName(), "gesture", "Gesture observer failed", failure);
            }
        }
    }

    private boolean apiGestureQuery;

    private DesktopGestureSnapshot apiGestureSnapshot(InventoryWindow window, int mouseX, int mouseY) {
        boolean captured = this.apiPointerCaptureWindow == window && !window.apiDisposed;
        List<SlotHit> hits = this.dragDistribution != null ? this.dragDistribution.slots()
            : this.pendingSlotClick == null ? List.of() : List.of(this.pendingSlotClick.hit());
        boolean participates = window.containerMenu() != null && hits.stream().anyMatch(hit -> hit.menu() == window.containerMenu());
        ItemStack carried = window.kind == WindowKind.CLIENT_API ? ItemStack.EMPTY : this.sharedCarried;
        if (!participates || this.apiGestureId == 0) return new DesktopGestureSnapshot(0, DesktopGesturePhase.NONE,
            -1, -1, null, List.of(), carried, null, captured);
        DragDistribution drag = this.activeDragPreview();
        List<SlotHit> targets = drag == null ? List.of() : this.previewDragTargets(drag);
        SlotHit hovered = null;
        boolean alreadyQuerying = this.apiGestureQuery;
        this.apiGestureQuery = true;
        try {
            if (!alreadyQuerying && this.windowAt(mouseX, mouseY) == window) hovered = window.slotAt(this, mouseX, mouseY);
        } finally { this.apiGestureQuery = alreadyQuerying; }
        List<SlotHit> previewHits = new ArrayList<>(hits);
        if (hovered != null && !previewHits.contains(hovered)) previewHits.add(hovered);
        List<DesktopSlotPreview> previews = new ArrayList<>();
        for (SlotHit hit : previewHits) {
            boolean eligible = this.canDragDistributeTo(hit);
            boolean selected = drag != null && targets.contains(hit);
            DragSlotPreview preview = selected ? this.dragSlotPreview(hit, drag.quickCraftType(), this.dragPreviewSlots(targets)) : null;
            previews.add(new DesktopSlotPreview(hit.sessionId(), hit.slotId(),
                preview == null ? hit.slot().getItem() : preview.stack(), preview == null ? null : preview.countText(),
                eligible, selected, hovered != null && hovered.slot() == hit.slot() && hovered.sessionId() == hit.sessionId()));
        }
        DragCarriedPreview cursor = this.dragCarriedPreview();
        int button = this.pendingSlotClick != null ? this.pendingSlotClick.button() : drag.button();
        int type = this.pendingSlotClick != null ? this.pendingSlotClick.quickCraftType() : drag.quickCraftType();
        return new DesktopGestureSnapshot(this.apiGestureId, drag == null ? DesktopGesturePhase.PENDING : DesktopGesturePhase.DISTRIBUTING,
            button, type, this.apiGestureOwner == null ? null : this.apiGestureOwner.apiInstanceId,
            previews, cursor.stack(), cursor.countText(), captured);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean dismissApiPopup(InventoryWindow window, DesktopPopup popup, DesktopPopup.Dismissal reason) {
        if (window.apiDisposed || window.apiDefinition == null) return false;
        try {
            boolean dismissed = ((DesktopWindowDefinition) window.apiDefinition).dismissPopup(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), popup.id(), reason);
            if (dismissed && !window.apiDisposed) {
                this.cancelApiPointerCapture(window);
                this.commitApiSurface(window);
            }
            return dismissed;
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "popup-dismiss", "Popup dismissal failed", failure);
            return false;
        }
    }

    private boolean dismissApiOutsidePress(double mouseX, double mouseY) {
        List<InventoryWindow> owners = List.copyOf(this.windows);
        for (int index = owners.size() - 1; index >= 0; index--) {
            InventoryWindow owner = owners.get(index);
            if (this.externallyPresented() && !owner.apiInstanceId.equals(this.workspaceTransferFirst)
                && !owner.apiInstanceId.equals(this.workspaceTransferSecond)) continue;
            if (owner.apiDisposed || owner.companionHidden || owner.persistentHidden || owner.apiPopups == null) continue;
            List<DesktopPopup> popups = owner.apiPopups;
            for (int popupIndex = popups.size() - 1; popupIndex >= 0; popupIndex--) {
                DesktopPopup popup = popups.get(popupIndex);
                if (popup.contains(owner.x, owner.y, mouseX, mouseY) && this.windowAt(mouseX, mouseY) == owner) return false;
                if (popup.dismissOnOutside()) this.dismissApiPopup(owner, popup, DesktopPopup.Dismissal.OUTSIDE_PRESS);
                if (popup.modal()) return true;
            }
        }
        return false;
    }

    private boolean dismissApiEscape(InventoryWindow window) {
        if (window.apiPopups == null) return false;
        for (int index = window.apiPopups.size() - 1; index >= 0; index--) {
            DesktopPopup popup = window.apiPopups.get(index);
            if (popup.dismissOnEscape()) return this.dismissApiPopup(window, popup, DesktopPopup.Dismissal.ESCAPE);
            if (popup.modal()) return true;
        }
        return false;
    }

    private DesktopWindowState apiWindowState(InventoryWindow window) {
        return new DesktopWindowState(window.apiInstanceId, !window.apiDisposed && this.windows.contains(window), window.x, window.y, window.width, window.height, window.pinMode != PinMode.UNPINNED, window.locked, window == this.apiKeyboardFocusWindow, window.focused, !window.apiDisposed && this.windows.contains(window)
                && !window.persistentHidden && !window.companionHidden);
    }

    /** Authenticated metadata update; it retains the menu, widgets, position and input lifetime. */
    public void updateCompanionOwners(int sessionId, int[] ownerIds) {
        for (DesktopContainerSession session : this.sessions) {
            if (session.sessionId() == sessionId && session.isCompanion()) {
                session.setCompanionOwners(ownerIds);
                this.updateCompanionVisibility();
                return;
            }
        }
    }

    private boolean isCompanion(InventoryWindow window) {
        return window.session != null && window.session.isCompanion();
    }

    private @Nullable InventoryWindow eligibleCompanionOwner(InventoryWindow companion) {
        if (!this.isCompanion(companion)) return null;
        for (int id : companion.session.companionOwnerIds()) {
            for (InventoryWindow owner : this.windows) {
                if (owner.session != null && owner.session.sessionId() == id
                    && !owner.apiDisposed && !owner.persistentHidden) return owner;
            }
        }
        return null;
    }

    private void updateCompanionVisibility() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (!this.isCompanion(window)) continue;
            boolean hidden = this.eligibleCompanionOwner(window) == null;
            if (window.companionHidden == hidden) continue;
            window.companionHidden = hidden;
            if (hidden) {
                this.cancelApiInput(window);
                this.clearPopupStateFor(window);
                if (window == this.apiKeyboardFocusWindow) this.setApiKeyboardFocus(null);
                if (window.focused) { window.focused = false; this.apiFocusChanged(window, false); }
            }
            this.notifyApiWindowState(window);
        }
    }

    private Component managementControlLabel(InventoryWindow window, WindowControl control) {
        if (control == WindowControl.CLOSE && this.maximizeModifierHeld() && this.canMaximize(window))
            return Component.translatable("tooltip.salts_inventory_update.window_control.maximize");
        if (control == WindowControl.PIN && window.apiSurface.mode() == DesktopSurfaceMode.MOD_OWNED
            && window.pinMode != PinMode.UNPINNED) {
            return Component.translatable("tooltip.salts_inventory_update.window_control.unpin");
        }
        return control.tooltip();
    }

    private DesktopWindowAction surfaceControlAction(InventoryWindow window, DesktopWindowControl control) {
        return switch (control) {
            case CLOSE -> DesktopWindowAction.USER_CLOSE;
            case PIN -> window.pinMode == PinMode.UNPINNED ? DesktopWindowAction.PIN : DesktopWindowAction.UNPIN;

            case ELLIPSIS -> DesktopWindowAction.MANAGEMENT_MENU;
            default -> throw new IllegalArgumentException("Unsupported surface control: " + control);
        };
    }

    private com.salts_inventory_update.api.client.desktop.@Nullable DesktopSurfaceControl surfaceControlAt(
        InventoryWindow window, double mouseX, double mouseY) {
        if (this.externallyPresented()) return null;
        if (window.apiSurface.mode() != DesktopSurfaceMode.MOD_OWNED || window.companionHidden
            || window.persistentHidden || window.apiDisposed) return null;
        for (var control : window.apiSurfaceControls) {
            var bounds = control.bounds();
            if (contains(mouseX, mouseY, window.x + bounds.x(), window.y + bounds.y(), bounds.width(), bounds.height())) return control;
        }
        return null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void renderSurfaceControls(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (this.externallyPresented()) return;
        if (window.apiDefinition == null || window.apiSurfaceControls.isEmpty()
            || window.apiSurface.mode() != DesktopSurfaceMode.MOD_OWNED) return;
        List<DesktopControlState> states = new ArrayList<>();
        boolean active = this.windowAt(mouseX, mouseY) == window;
        for (var control : window.apiSurfaceControls) {
            var local = control.bounds();
            var bounds = new DesktopWindowBounds(window.x + local.x(), window.y + local.y(), local.width(), local.height());
            boolean hovered = active && contains(mouseX, mouseY, bounds.x(), bounds.y(), bounds.width(), bounds.height());
            boolean selected = switch (control.control()) {
                case PIN -> window.pinMode != PinMode.UNPINNED;

                case ELLIPSIS -> this.popupWindow == window;
                default -> false;
            };
            states.add(new DesktopControlState(control.control(), bounds, hovered,
                this.pressedControlWindow == window && this.pressedControl != null
                    && this.pressedControl.name().equals(control.control().name()),
                this.apiActionAvailable(window, this.surfaceControlAction(window, control.control())), selected,
                window == this.apiKeyboardFocusWindow && control.control() == window.apiControlFocus));
        }
        try {
            ((DesktopWindowDefinition) window.apiDefinition).renderManagementControls(
                this.apiContext(window, graphics, mouseX, mouseY), List.copyOf(states));
            if (this.maximizeModifierHeld() && this.canMaximize(window)) for (var state : states) {
                if (state.control() != DesktopWindowControl.CLOSE) continue;
                var b = state.bounds();
                int row = state.pressed() ? 2 : state.hovered() ? 1 : 0;
                blitWindowControl(graphics, b.x(), b.y(), 12, row, b.width(), b.height());
            }
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "surface-controls", "Control rendering failed", failure);
        }
    }

    private boolean surfaceControlKeyboard(InventoryWindow window, KeyEvent event) {
        if (this.externallyPresented()) return false;
        if (window.apiSurfaceControls.isEmpty() || window.apiSurface.mode() != DesktopSurfaceMode.MOD_OWNED) return false;
        if (event.isEscape() && window.apiControlFocus != null) { window.apiControlFocus = null; return true; }
        if (event.key() == InputConstants.KEY_F10 && event.hasAltDown()) {
            window.apiControlFocus = window.apiSurfaceControls.stream().map(c -> c.control())
                .filter(c -> this.apiActionAvailable(window, this.surfaceControlAction(window, c))).findFirst().orElse(null);
            return window.apiControlFocus != null;
        }
        if (event.key() == InputConstants.KEY_TAB) {
            List<DesktopWindowControl> controls = window.apiSurfaceControls.stream().map(c -> c.control())
                .filter(c -> this.apiActionAvailable(window, this.surfaceControlAction(window, c))).toList();
            if (controls.isEmpty()) { window.apiControlFocus = null; return false; }
            int index = controls.indexOf(window.apiControlFocus);
            int next = index < 0 ? (event.hasShiftDown() ? controls.size() - 1 : 0)
                : index + (event.hasShiftDown() ? -1 : 1);
            if (next < 0 || next >= controls.size()) { window.apiControlFocus = null; return false; }
            window.apiControlFocus = controls.get(next);
            return true;
        }
        if (window.apiControlFocus != null && (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_SPACE)) {
            return this.requestApiWindowAction(window, this.surfaceControlAction(window, window.apiControlFocus));
        }
        return false;
    }

    private boolean apiActionAvailable(InventoryWindow window, DesktopWindowAction action) {
        java.util.Objects.requireNonNull(action, "action");
        if (window.apiDisposed || !this.windows.contains(window) || window.companionHidden) return false;
        if (this.isCompanion(window) && action != DesktopWindowAction.FOCUS && action != DesktopWindowAction.MOVE) return false;
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null && modal != window) return false;
        DesktopWindowOptions options = this.apiOptions(window);
        if (window.apiDisposed) return false;
        return switch (action) {
            case FOCUS -> true;
            case MANAGEMENT_MENU -> options.managementMenu();
            case USER_CLOSE -> options.closable() && !(this.externallyPresented() && workspaceProtectedWindows.contains(window.apiInstanceId));


            case PIN -> options.pinnable() && window.pinMode == PinMode.UNPINNED;
            case UNPIN -> options.pinnable() && window.pinMode != PinMode.UNPINNED;


            case MOVE -> options.movable() && !window.locked;
            case RESIZE -> this.canResizeWindow(window);
            case LOCK -> options.lockable() && !window.locked;
            case UNLOCK -> options.lockable() && window.locked;
        };
    }

    private boolean requestApiWindowAction(InventoryWindow window, DesktopWindowAction action) {
        if (!this.apiActionAvailable(window, action)) return false;
        switch (action) {
            case MOVE, RESIZE -> { return false; }
            case FOCUS -> { return this.apiWindowHandle(window).focus(); }
            case USER_CLOSE -> {
                if (this.maximizeModifierHeld() && this.canMaximize(window)) this.maximize(window);
                else this.closeWindow(window, "api-user-close");
            }
            case MANAGEMENT_MENU -> this.activateControl(window, WindowControl.ELLIPSIS);


            case PIN -> window.pinMode = PinMode.PINNED;
            case UNPIN -> {
                window.pinMode = PinMode.UNPINNED;

            }


            case LOCK, UNLOCK -> this.activateControl(window, WindowControl.LOCK);
        }
        if (this.windows.contains(window)) {
            this.saveWindowState(window);
            this.notifyApiWindowState(window);
        }
        return true;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void notifyApiWindowState(InventoryWindow window) {
        if (window.persistentHidden || window.companionHidden) for (var attachment : window.builtinAttachments)
            attachment.suspended(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        if (window.apiDefinition == null || window.apiClosedDelivered) return;
        DesktopWindowState state = this.apiWindowState(window);
        if (state.equals(window.apiLastState)) return;
        window.apiLastState = state;
        try {
            ((DesktopWindowDefinition) window.apiDefinition).windowStateChanged(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), state);
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "window-state", "State observer failed", failure);
        }
    }

    private DesktopWindowHandle apiWindowHandle(InventoryWindow window) {
        if (window.apiHandle != null) return window.apiHandle;
        window.apiHandle = new DesktopWindowHandle() {
            @Override public UUID instanceId() { return window.apiInstanceId; }
            @Override public boolean isOpen() { return !window.apiDisposed && InventoryDesktopScreen.this.windows.contains(window); }
            private void requireThread() {
                if (!Minecraft.getInstance().isSameThread()) throw new IllegalStateException("Use desktop handles on the client main thread");
            }
            @Override public boolean focus() {
                requireThread();
                if (!isOpen() || window.companionHidden) return false;
                InventoryWindow modal = InventoryDesktopScreen.this.apiModalWindow();
                if (modal != null && modal != window) return false;
                InventoryDesktopScreen.this.openExistingLinkedWindow(window);

                InventoryDesktopScreen.this.bringToFront(window);
                InventoryDesktopScreen.this.setFocusedWindow(window);
                InventoryDesktopScreen.this.showIfNeeded(Minecraft.getInstance());
                return true;
            }
            @Override public DesktopWindowState state() { requireThread(); return InventoryDesktopScreen.this.apiWindowState(window); }
            @Override public boolean available(DesktopWindowAction action) {
                requireThread(); return InventoryDesktopScreen.this.apiActionAvailable(window, action);
            }
            @Override public boolean request(DesktopWindowAction action) {
                requireThread(); return InventoryDesktopScreen.this.requestApiWindowAction(window, action);
            }
            @Override public boolean moveTo(int x, int y) {
                requireThread();
                if (!InventoryDesktopScreen.this.apiActionAvailable(window, DesktopWindowAction.MOVE)) return false;
                window.x = x; window.y = y;
                InventoryDesktopScreen.this.clampWindowIntoDesktop(window, 0);
                InventoryDesktopScreen.this.apiMoved(window);
                InventoryDesktopScreen.this.commitApiSurface(window);
                InventoryDesktopScreen.this.saveWindowState(window);
                InventoryDesktopScreen.this.notifyApiWindowState(window);
                return true;
            }
            @Override public boolean resizeTo(int width, int height) {
                requireThread();
                if (width <= 0 || height <= 0) throw new IllegalArgumentException("Surface size must be positive");
                if (!InventoryDesktopScreen.this.apiActionAvailable(window, DesktopWindowAction.RESIZE)) return false;
                DesktopWindowSize maximum = InventoryDesktopScreen.this.apiMaxSize(window);
                width = Math.max(InventoryDesktopScreen.this.minResizableWidth(window), width);
                height = Math.max(InventoryDesktopScreen.this.minResizableHeight(window), height);
                if (maximum != null) { width = Math.min(width, maximum.width()); height = Math.min(height, maximum.height()); }
                InventoryDesktopScreen.this.applyInternalWindowSize(window, DesktopWindowSize.of(width, height));
                InventoryDesktopScreen.this.snapResizableWindow(window);
                InventoryDesktopScreen.this.commitApiSurface(window);
                InventoryDesktopScreen.this.saveWindowState(window);
                InventoryDesktopScreen.this.notifyApiWindowState(window);
                return true;
            }
            @Override public boolean cancelInput() {
                requireThread();
                if (!isOpen()) return false;
                InventoryDesktopScreen.this.cancelApiInput(window);
                return true;
            }
            @Override public boolean schedule(Runnable action) {
                java.util.Objects.requireNonNull(action, "action");
                if (window.apiDisposed) return false;
                Minecraft.getInstance().execute(() -> {
                    if (!isOpen()) return;
                    try { action.run(); }
                    catch (RuntimeException failure) {
                        com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                            com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                            window.debugName(), "async-update", "Model update failed", failure);
                    }
                });
                return true;
            }
            @Override public boolean close() {
                requireThread();
                if (!isOpen() || InventoryDesktopScreen.this.isCompanion(window)
                    || InventoryDesktopScreen.this.externallyPresented() && workspaceProtectedWindows.contains(window.apiInstanceId)) return false;
                InventoryDesktopScreen.this.closeWindow(window, "api-handle-close", true);
                return true;
            }
        };
        return window.apiHandle;
    }

    public static boolean isSingleton(InventoryDesktopScreen screen) {
        return screen == singleton;
    }

    public static void reset(Minecraft minecraft) {
        NativeContainerView.reset(minecraft);
        if (singleton == null) {
            return;
        }

        singleton.clearForOwnerChange("client session reset");
        DesktopDebug.log("client singleton reset id={}", singleton.desktopId);
        singleton = null;
    }

    public static void registerContainerScreens() {
        MenuScreens.ScreenConstructor constructor = (menu, inventory, title) ->
            InventoryDesktopScreen.createContainerFallbackScreen(Minecraft.getInstance(), (AbstractContainerMenu) menu, inventory, title);
        registerContainerScreen(MenuType.GENERIC_9x1, constructor);
        registerContainerScreen(MenuType.GENERIC_9x2, constructor);
        registerContainerScreen(MenuType.GENERIC_9x3, constructor);
        registerContainerScreen(MenuType.GENERIC_9x4, constructor);
        registerContainerScreen(MenuType.GENERIC_9x5, constructor);
        registerContainerScreen(MenuType.GENERIC_9x6, constructor);
        registerContainerScreen(MenuType.GENERIC_3x3, constructor);
        registerContainerScreen(MenuType.CRAFTER_3x3, constructor);
        registerContainerScreen(MenuType.ANVIL, constructor);
        registerContainerScreen(MenuType.BEACON, constructor);
        registerContainerScreen(MenuType.BLAST_FURNACE, constructor);
        registerContainerScreen(MenuType.BREWING_STAND, constructor);
        registerContainerScreen(MenuType.CRAFTING, constructor);
        registerContainerScreen(MenuType.ENCHANTMENT, constructor);
        registerContainerScreen(MenuType.FURNACE, constructor);
        registerContainerScreen(MenuType.GRINDSTONE, constructor);
        registerContainerScreen(MenuType.HOPPER, constructor);
        registerContainerScreen(MenuType.LOOM, constructor);
        registerContainerScreen(MenuType.MERCHANT, constructor);
        registerContainerScreen(MenuType.SHULKER_BOX, constructor);
        registerContainerScreen(MenuType.SMITHING, constructor);
        registerContainerScreen(MenuType.SMOKER, constructor);
        registerContainerScreen(MenuType.CARTOGRAPHY_TABLE, constructor);
        registerContainerScreen(MenuType.STONECUTTER, constructor);
        syncForcedContainerScreens();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void syncForcedContainerScreens() {
        Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> screens = getMenuScreenConstructors();
        MenuScreens.ScreenConstructor constructor = (menu, inventory, title) ->
            InventoryDesktopScreen.createContainerFallbackScreen(Minecraft.getInstance(), (AbstractContainerMenu) menu, inventory, title);

        FORCED_CONTAINER_SCREENS.removeIf(menuType -> {
            ResourceLocation key = BuiltInRegistries.MENU.getKey(menuType);
            boolean stillForced = key != null && SaltsInventoryConfig.isForcedContainerWindow(key.toString());
            if (!stillForced && !isBuiltInDesktopScreenMenu(menuType)) {
                MenuScreens.ScreenConstructor<?, ?> original = VANILLA_SCREEN_CONSTRUCTORS.get(menuType);
                if (original == null) {
                    screens.remove(menuType);
                } else {
                    screens.put(menuType, original);
                }
            }
            return !stillForced;
        });

        for (MenuType<?> menuType : BuiltInRegistries.MENU) {
            ResourceLocation key = BuiltInRegistries.MENU.getKey(menuType);
            if (key == null || !SaltsInventoryConfig.isForcedContainerWindow(key.toString())) {
                continue;
            }
            VANILLA_SCREEN_CONSTRUCTORS.putIfAbsent(menuType, screens.get(menuType));
            screens.put(menuType, constructor);
            if (FORCED_CONTAINER_SCREENS.add(menuType)) {
                DesktopDebug.log("client forced container screen registered menu={}", key);
            }
        }
    }

    private static boolean isBuiltInDesktopScreenMenu(MenuType<?> menuType) {
        return menuType == MenuType.GENERIC_9x1
            || menuType == MenuType.GENERIC_9x2
            || menuType == MenuType.GENERIC_9x3
            || menuType == MenuType.GENERIC_9x4
            || menuType == MenuType.GENERIC_9x5
            || menuType == MenuType.GENERIC_9x6
            || menuType == MenuType.GENERIC_3x3
            || menuType == MenuType.CRAFTER_3x3
            || menuType == MenuType.ANVIL
            || menuType == MenuType.BEACON
            || menuType == MenuType.BLAST_FURNACE
            || menuType == MenuType.BREWING_STAND
            || menuType == MenuType.CRAFTING
            || menuType == MenuType.ENCHANTMENT
            || menuType == MenuType.FURNACE
            || menuType == MenuType.GRINDSTONE
            || menuType == MenuType.HOPPER
            || menuType == MenuType.LOOM
            || menuType == MenuType.MERCHANT
            || menuType == MenuType.SHULKER_BOX
            || menuType == MenuType.SMITHING
            || menuType == MenuType.SMOKER
            || menuType == MenuType.CARTOGRAPHY_TABLE
            || menuType == MenuType.STONECUTTER;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void registerInternalApiDefinitions() {
        if (internalApiDefinitionsRegistered) {
            return;
        }

        DesktopWindowDefinition furnaceDefinition = new FurnaceDesktopWindowDefinition();
        DesktopClientApi.replaceWindow((MenuType) MenuType.FURNACE, furnaceDefinition);
        DesktopClientApi.replaceWindow((MenuType) MenuType.BLAST_FURNACE, furnaceDefinition);
        DesktopClientApi.replaceWindow((MenuType) MenuType.SMOKER, furnaceDefinition);
        internalApiDefinitionsRegistered = true;
    }

    private static void registerContainerScreen(MenuType<?> menuType, MenuScreens.ScreenConstructor constructor) {
        Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> screens = getMenuScreenConstructors();
        VANILLA_SCREEN_CONSTRUCTORS.putIfAbsent(menuType, screens.get(menuType));
        screens.put(menuType, constructor);
    }

    public static void registerExternalDesktopContainerScreen(MenuType<?> menuType, String owner) {
        Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> screens = getMenuScreenConstructors();
        MenuScreens.ScreenConstructor constructor = (menu, inventory, title) ->
            InventoryDesktopScreen.addLegacyContainerWindow(Minecraft.getInstance(), (AbstractContainerMenu) menu, inventory, title);
        screens.put(menuType, constructor);
        DesktopDebug.log("client external desktop screen registered owner={} menu={}", owner, BuiltInRegistries.MENU.getKey(menuType));
    }

    private static Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> getMenuScreenConstructors() {
        try {
            return MenuScreensAccessor.salts_inventory_update$getScreens();
        } catch (AssertionError accessorError) {
            return getMenuScreenConstructorsReflectively(accessorError);
        }
    }

    /** Original constructor for the internal automatic host; API definitions always win first. */
    public static MenuScreens.ScreenConstructor<?, ?> nativeContainerConstructor(MenuType<?> type) {
        MenuScreens.ScreenConstructor<?, ?> original = VANILLA_SCREEN_CONSTRUCTORS.get(type);
        return original != null ? original : getMenuScreenConstructors().get(type);
    }

    private static Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> getMenuScreenConstructorsReflectively(AssertionError accessorError) {
        try {
            Field field = menuScreensField;
            if (field == null) {
                field = MenuScreens.class.getDeclaredField("SCREENS");
                field.setAccessible(true);
                menuScreensField = field;
            }
            return (Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>>) field.get(null);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            accessorError.addSuppressed(exception);
            throw accessorError;
        }
    }

    private static @Nullable MenuType<?> safeMenuType(AbstractContainerMenu menu) {
        try {
            return menu.getType();
        } catch (UnsupportedOperationException exception) {
            return null;
        }
    }

    private static String safeMenuKey(@Nullable AbstractContainerMenu menu) {
        if (menu == null) {
            return "none";
        }
        MenuType<?> menuType = safeMenuType(menu);
        return menuType == null ? "unknown" : String.valueOf(BuiltInRegistries.MENU.getKey(menuType));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Screen createContainerFallbackScreen(
        Minecraft minecraft,
        AbstractContainerMenu menu,
        Inventory playerInventory,
        Component title
    ) {
        MenuType<?> menuType = safeMenuType(menu);
        ResourceLocation menuKey = menuType == null ? null : BuiltInRegistries.MENU.getKey(menuType);
        if (menuKey != null && SaltsInventoryConfig.isForcedContainerWindow(menuKey.toString())) {
            DesktopDebug.log(
                "client forced desktop window container={} menu={} title={} serverSessions={}",
                menu.containerId,
                menuKey,
                title.getString(),
                DesktopContainerClient.canUseServerSessions()
            );
            return InventoryDesktopScreen.addLegacyContainerWindow(minecraft, menu, playerInventory, title);
        }

        MenuScreens.ScreenConstructor vanillaConstructor = menuType == null ? null : VANILLA_SCREEN_CONSTRUCTORS.get(menuType);
        if (vanillaConstructor != null) {
            DesktopDebug.log(
                "client vanilla screen delegated container={} title={} serverSessions={}",
                menu.containerId,
                title.getString(),
                DesktopContainerClient.canUseServerSessions()
            );
            return (Screen) vanillaConstructor.create(menu, playerInventory, title);
        }

        if (minecraft.player != null && minecraft.player.containerMenu == menu) {
            DesktopDebug.warn("client legacy fallback window container={} title={} reason=no-vanilla-constructor-active-menu", menu.containerId, title.getString());
            return InventoryDesktopScreen.addLegacyContainerWindow(minecraft, menu, playerInventory, title);
        }

        DesktopDebug.warn("client legacy fallback window container={} title={} reason=no-vanilla-constructor-inactive-menu", menu.containerId, title.getString());
        return InventoryDesktopScreen.addLegacyContainerWindow(minecraft, menu, playerInventory, title);
    }

    public static void openOrToggleInventory(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft)) {
            return;
        }

        if (isCreativePlayer(minecraft)) {
            openOrToggleCreative(minecraft);
            return;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        if (screen.restorePersistentWindowsForStandalone(WindowKind.INVENTORY)) {
            minecraft.getTutorial().onOpenInventory();
            screen.showIfNeeded(minecraft);
            return;
        }
        DesktopDebug.log("client request E inventory desktop={} active={}", screen.desktopId, minecraft.screen == screen);
        boolean openingInventory = !screen.hasStandaloneWindow(WindowKind.INVENTORY);
        screen.toggleWindow(WindowKind.INVENTORY);
        if (openingInventory && screen.hasStandaloneWindow(WindowKind.INVENTORY)) {
            minecraft.getTutorial().onOpenInventory();
        }
        screen.showIfNeeded(minecraft);
    }

    public static boolean openOrToggleRiddenInventory(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft) || !(minecraft.player.getVehicle() instanceof HasCustomInventoryScreen)) {
            return false;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        InventoryWindow mountedWindow = screen.riddenEntityWindow();
        if (mountedWindow != null) {
            screen.pendingMountedVehicleId = null;
            if (mountedWindow.persistentHidden) {
                screen.openExistingLinkedWindow(mountedWindow);
                screen.showWindow(isCreativePlayer(minecraft) ? WindowKind.CREATIVE : WindowKind.INVENTORY);
            } else {
                screen.closeWindow(mountedWindow, "mounted-inventory-toggle");
            }
            screen.showIfNeeded(minecraft);
            return true;
        }

        screen.pendingMountedVehicleId = minecraft.player.getVehicle().getUUID();
        minecraft.player.sendOpenInventory();
        return true;
    }

    public static void openOrToggleCreative(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft) || !isCreativePlayer(minecraft)) {
            return;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        if (screen.restorePersistentWindowsForStandalone(WindowKind.CREATIVE)) {
            minecraft.getTutorial().onOpenInventory();
            screen.showIfNeeded(minecraft);
            return;
        }
        DesktopDebug.log("client request E creative desktop={} active={}", screen.desktopId, minecraft.screen == screen);
        screen.removeStandaloneWindow(WindowKind.INVENTORY, "creative-inventory-key");
        boolean openingCreative = !screen.hasStandaloneWindow(WindowKind.CREATIVE);
        screen.toggleWindow(WindowKind.CREATIVE);
        if (openingCreative && screen.hasStandaloneWindow(WindowKind.CREATIVE)) {
            minecraft.getTutorial().onOpenInventory();
        }
        screen.showIfNeeded(minecraft);
    }

    public static boolean replaceVanillaCreativeScreen(Minecraft minecraft, @Nullable Screen incomingScreen) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            return false;
        }

        if (!(incomingScreen instanceof CreativeModeInventoryScreen) || !isCreativePlayer(minecraft)) {
            return false;
        }

        if (minecraft.screen instanceof InventoryDesktopScreen) {
            InventoryDesktopScreen screen = getOrCreate(minecraft);
            screen.restorePersistentWindows();
            screen.removeStandaloneWindow(WindowKind.INVENTORY, "creative-screen-replace");
            screen.showWindow(WindowKind.CREATIVE);
            screen.showIfNeeded(minecraft);
        } else if (minecraft.screen == null) {
            InventoryDesktopScreen screen = getOrCreate(minecraft);
            screen.restorePersistentWindows();
            screen.removeStandaloneWindow(WindowKind.INVENTORY, "creative-screen-replace");
            screen.showWindow(WindowKind.CREATIVE);
            screen.showIfNeeded(minecraft);
        } else {
            return false;
        }

        DesktopDebug.log("client vanilla creative screen replaced with desktop creative");
        return true;
    }

    public static void openOrToggleCharacter(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft)) {
            return;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        if (screen.restorePersistentWindowsForStandalone(WindowKind.CHARACTER)) {
            screen.showIfNeeded(minecraft);
            return;
        }
        DesktopDebug.log("client request C character desktop={} active={}", screen.desktopId, minecraft.screen == screen);
        screen.toggleWindow(WindowKind.CHARACTER);
        screen.showIfNeeded(minecraft);
    }

    public static void openOrToggleJei(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft)) {
            return;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        RecipeBrowserAccess access = RecipeBrowserBridge.access();
        if (!access.isAvailable()) {
            DesktopDebug.trace("client request H recipe browser ignored desktop={} reason=unavailable", screen.desktopId);
            return;
        }
        if (screen.restorePersistentWindowsForStandalone(WindowKind.JEI)) {
            screen.showIfNeeded(minecraft);
            return;
        }

        DesktopDebug.log("client request H recipe browser desktop={} active={}", screen.desktopId, minecraft.screen == screen);
        screen.toggleWindow(WindowKind.JEI);
        screen.showIfNeeded(minecraft);
    }

    public static boolean openInstructions(Minecraft minecraft) {
        if (!canUseDesktopInput(minecraft)) {
            return false;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        screen.restorePersistentWindows();
        DesktopDebug.log("client request help instructions desktop={} active={}", screen.desktopId, minecraft.screen == screen);
        screen.showWindow(WindowKind.INSTRUCTIONS);
        screen.showIfNeeded(minecraft);
        return screen.hasStandaloneWindow(WindowKind.INSTRUCTIONS);
    }

    public static void openHotbarOnly(Minecraft minecraft) {
        if (!SaltsInventoryRuntime.isEnabled() || minecraft.player == null || minecraft.screen != null) {
            return;
        }

        InventoryDesktopScreen screen = getOrCreate(minecraft);
        screen.hotbarOnly = true;
        DesktopDebug.trace("client hotbar-only show desktop={}", screen.desktopId);
        screen.showIfNeeded(minecraft);
    }

    public static void openOrAddSession(Minecraft minecraft, DesktopContainerSession session) {
        openOrAddSession(minecraft, session, true);
    }

    public static void openOrAddSession(Minecraft minecraft, DesktopContainerSession session, boolean visible) {
        if (!SaltsInventoryRuntime.isEnabled() || minecraft.player == null) {
            // The receiver has already acquired this session's source lock.
            session.close();
            if (minecraft.player != null) DesktopContainerClient.closeSession(session.sessionId());
            return;
        }
        InventoryDesktopScreen screen = getOrCreate(minecraft);
        screen.restorePersistentWindows();
        screen.addOrReplaceSession(session, visible);
        screen.showIfNeeded(minecraft);
    }

    public static void updateDesktopCursorTarget(Minecraft minecraft) {
        if (SaltsInventoryRuntime.isEnabled() && minecraft.screen instanceof InventoryDesktopScreen screen && screen.shouldUseCursorWorldTarget()) {
            screen.updateCursorWorldTarget();
        }
    }

    public static boolean interceptRecipeBookPlacement(Minecraft minecraft, int containerId, ResourceLocation recipeId, boolean useMaxItems) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            return false;
        }

        InventoryDesktopScreen screen = current(minecraft);
        if (screen == null || screen.recipePlacementSessionId == Integer.MIN_VALUE) {
            return false;
        }

        int sessionId = screen.recipePlacementSessionId;
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION || sessionId == LEGACY_MENU_SESSION) {
            return false;
        }

        boolean sent = DesktopContainerClient.placeRecipe(sessionId, recipeId, useMaxItems);
        DesktopDebug.trace(
            "client recipe book place intercepted desktop={} container={} session={} recipe={} useMax={} sent={}",
            screen.desktopId,
            containerId,
            sessionId,
            recipeId,
            useMaxItems,
            sent
        );
        return true;
    }

    public static void closeAllOpenWindows(Minecraft minecraft) {
        InventoryDesktopScreen screen = current(minecraft);
        if (screen == null) {
            return;
        }

        screen.clearOrCloseAllWindowsAndHide("hold-e");
    }

    public static void permanentlyCloseAllOpenWindows(Minecraft minecraft) {
        InventoryDesktopScreen screen = current(minecraft);
        if (screen == null) {
            return;
        }

        screen.closeAllWindowsAndHide(true);
    }



    private double scaledMouseX() {
        com.mojang.blaze3d.platform.Window window = this.minecraft.getWindow();
        return this.minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / Math.max(1, window.getScreenWidth());
    }

    private double scaledMouseY() {
        com.mojang.blaze3d.platform.Window window = this.minecraft.getWindow();
        return this.minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / Math.max(1, window.getScreenHeight());
    }

    public static InventoryDesktopScreen addLegacyContainerWindow(
        Minecraft minecraft,
        AbstractContainerMenu menu,
        Inventory playerInventory,
        Component title
    ) {
        InventoryDesktopScreen screen = getOrCreate(minecraft);
        screen.addLegacyContainerWindow(menu, playerInventory, title);
        DesktopDebug.log("client legacy fallback window desktop={} container={} title={}", screen.desktopId, menu.containerId, title.getString());
        return screen;
    }

    private static boolean canUseDesktopInput(Minecraft minecraft) {
        return SaltsInventoryRuntime.isEnabled()
            && minecraft.player != null
            && (minecraft.screen == null || minecraft.screen instanceof InventoryDesktopScreen);
    }

    private static boolean isCreativePlayer(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.isCreative();
    }

    public void updateSessionSlot(int sessionId, int slotIndex, int stateId, ItemStack stack) {
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            LocalPlayer player = this.player();
            if (player == null) {
                DesktopDebug.trace("client player slot update dropped desktop={} slot={} reason=no-player", this.desktopId, slotIndex);
                return;
            }

            InventoryExpansion.ensurePlayerMenuCanReadSlotCount(player, slotIndex + 1);
            AbstractContainerMenu playerMenu = player.inventoryMenu;
            if (slotIndex < 0 || slotIndex >= playerMenu.slots.size()) {
                DesktopDebug.trace("client player slot update dropped desktop={} slot={} reason=out-of-range size={}", this.desktopId, slotIndex, playerMenu.slots.size());
                return;
            }

            playerMenu.setItem(slotIndex, stateId, stack);
            DesktopDebug.trace("client player slot update desktop={} slot={} stack={}", this.desktopId, slotIndex, stack);
            return;
        }

        DesktopContainerSession session = this.session(sessionId);
        if (session == null) {
            DesktopDebug.trace("client slot update dropped desktop={} session={} slot={}", this.desktopId, sessionId, slotIndex);
            return;
        }

        session.updateSlot(slotIndex, stateId, stack);
        DesktopDebug.trace("client slot update desktop={} session={} slot={} stack={}", this.desktopId, sessionId, slotIndex, stack);
    }

    public void updateSessionData(int sessionId, int dataSlot, int value) {
        DesktopContainerSession session = this.session(sessionId);
        if (session == null) {
            DesktopDebug.trace("client data update dropped desktop={} session={} data={}", this.desktopId, sessionId, dataSlot);
            return;
        }

        session.updateData(dataSlot, value);
        DesktopDebug.trace("client data update desktop={} session={} data={} value={}", this.desktopId, sessionId, dataSlot, value);
    }

    public void setSharedCarried(ItemStack carried) {
        ItemStack copy = carried.copy();
        PendingPickupAll delayedPickupAll = this.pendingPickupAll;
        PendingQuickMoveAll delayedQuickMoveAll = this.pendingQuickMoveAll;
        if (!ItemStack.matches(this.sharedCarried, copy)) {
            DesktopDebug.trace("client carried desktop={} old={} new={}", this.desktopId, this.sharedCarried, copy);
            // A reply to an earlier placement can arrive while the next click/drag is held.
            // Keep that gesture when only the count changes; its preview and commit use the
            // latest count. A different cursor item (or an empty cursor) invalidates it.
            if (copy.isEmpty() || !ItemStack.isSameItemSameComponents(this.sharedCarried, copy)) {
                this.clearSlotInteractionState("carried-sync");
            }
        }

        this.sharedCarried = copy;
        this.syncSharedCarriedToMenus();
        if (delayedPickupAll != null && !copy.isEmpty()) {
            this.pendingPickupAll = delayedPickupAll;
            this.dispatchPendingPickupAll("carried-sync");
        }
        if (delayedQuickMoveAll != null) {
            this.pendingQuickMoveAll = delayedQuickMoveAll;
            this.dispatchPendingQuickMoveAll("carried-sync");
        }
    }

    private void setCreativeSharedCarried(ItemStack carried, String reason) {
        if (this.minecraft != null && isCreativePlayer(this.minecraft)) {
            boolean sent = DesktopContainerClient.syncCarried(carried);
            DesktopDebug.trace("client creative carried sync desktop={} reason={} stack={} sent={}", this.desktopId, reason, carried, sent);
            if (sent) {
                this.setSharedCarried(carried);
            }
            return;
        }
        this.setSharedCarried(carried);
    }

    public void removeSession(int sessionId) {
        DesktopContainerSession session = this.session(sessionId);
        if (session == null) return; // Acknowledgement of a local close.
        this.sessions.remove(session);
        try {
            this.clearSlotInteractionState("session-remove");
            this.removeSessionWindows(session);
        } finally {
            // Embedded sessions also own source locks and callbacks.
            session.close();
        }
        DesktopDebug.log("client session closed desktop={} session={}", this.desktopId, sessionId);
        this.closeIfEmpty();
    }

    private void removeSessionWindows(DesktopContainerSession session) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.session != session || window.apiDisposed) continue;
            this.closeLinkedWindows(window, "session-remove", false);
            this.exitLinkMode("session-remove");
            this.saveWindowState(window);
            this.closeRecipeBrowserView(window);
            this.apiClosed(window);
        }
    }

    public void setSessionVisible(int sessionId, boolean visible) {
        InventoryWindow window = this.windowForSession(sessionId);
        if (window == null) {
            DesktopDebug.trace("client visibility dropped desktop={} session={} visible={} reason=missing-window", this.desktopId, sessionId, visible);
            return;
        }

        if (visible) {
            if (window.persistentHidden) {
                this.promotePersistentWindow(window);
                this.setFocusedWindow(window);
            }
        } else if (window.persistentHidden) {
            window.focused = false;
        } else {
            this.closeWindow(window, "server-visibility-close");
        }
        this.closeIfEmpty();
    }

    public void applyMerchantOffers(DesktopMerchantOffersPayload payload) {
        DesktopContainerSession session = this.session(payload.sessionId());
        if (session != null) {
            session.applyMerchantOffers(payload);
            DesktopDebug.trace("client merchant offers desktop={} session={}", this.desktopId, payload.sessionId());
        }
    }

    public void refreshInventoryWindowLayout() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == WindowKind.INVENTORY) {
                this.clampInventoryWindowSize(window);
            } else if (window.kind == WindowKind.CREATIVE) {
                this.forceFixedWindowSize(window);
                this.clampWindowIntoDesktop(window);
            }
        }
    }

    public void refreshInventoryWindowLayout(boolean returnHotbarWasEnabled) {
        int previousReservedHeight = returnHotbarWasEnabled ? INVENTORY_HOTBAR_RESERVED_HEIGHT : 0;
        int reservedHeight = workspaceInventoryHud() ? INVENTORY_HOTBAR_RESERVED_HEIGHT : 0;
        int heightDelta = reservedHeight - previousReservedHeight;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == WindowKind.INVENTORY) {
                int maxWidth = Math.max(SLOT_SIZE + WINDOW_CONTENT_PADDING * 2, this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2);
                int maxHeight = Math.max(this.minResizableHeight(window), this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2);
                int minWidth = Math.min(this.minResizableWidth(window), maxWidth);
                int minHeight = Math.min(this.minResizableHeight(window), maxHeight);
                window.width = clamp(window.width, minWidth, maxWidth);
                window.height = clamp(window.height + heightDelta, minHeight, maxHeight);
                this.clampStorageScroll(window);
                this.clampWindowIntoDesktop(window);
            } else if (window.kind == WindowKind.CREATIVE) {
                this.forceFixedWindowSize(window);
                this.clampWindowIntoDesktop(window);
            }
        }
    }

    @Override
    protected void init() {
        // Re-establish all four walls after a resolution or GUI-scale change.
        for (InventoryWindow window : List.copyOf(this.windows)) {
            int oldX = window.x, oldY = window.y, oldWidth = window.width, oldHeight = window.height;
            this.clampInitialWindowSize(window);
            if (window.width != oldWidth || window.height != oldHeight) {
                this.apiResized(window);
                this.commitApiSurface(window);
            }
            if (!this.windows.contains(window)) continue;
            this.clampWindowIntoDesktop(window, 0);
            if (window.x != oldX || window.y != oldY) this.apiMoved(window);
        }
        DesktopDebug.trace("client init desktop={} width={} height={} windows={}", this.desktopId, this.width, this.height, this.windows.size());
    }

    public boolean hasWindows() {
        return this.hasInteractiveWindows();
    }

    public boolean usesInventoryWindowHotbar() {
        return workspaceInventoryHud() && this.hasInteractiveWindows();
    }

    public boolean isHotbarOnly() {
        return this.hotbarOnly && !this.hasInteractiveWindows();
    }

    public boolean canCloseHotbarOnly() {
        return this.isHotbarOnly() && this.sharedCarried.isEmpty();
    }

    public void setCameraControl(boolean cameraControl) {
        if (this.cameraControl != cameraControl) {
            DesktopDebug.trace("client camera bypass desktop={} active={}", this.desktopId, cameraControl);
        }
        if (!this.cameraControl && cameraControl) {
            this.movingWindow = null;
            this.resizingWindow = null;
            this.editingAnvilWindow = null;
            this.editingCreativeSearchWindow = null;
            this.editingJeiSearchWindow = null;
            this.scrollingCreativeWindow = null;
            this.scrollingJeiWindow = null;
            this.clearJeiRecipeLayoutDrag();
            this.clearRecipeBrowserViewDrag();
            this.scrollingStorageWindow = null;
            this.cancelApiPointerCapture(null);
            this.popupWindow = null;
            this.clearSlotInteractionState("camera-control");
            this.lastClickedSlotKey = null;
            this.clearLastQuickMoved();
            this.stopWorldAttack();
            this.stopWorldUse();
        } else if (this.cameraControl && !cameraControl) {
            this.stopWorldAttack();
            this.stopWorldUse();
        }
        this.cameraControl = cameraControl;
    }

    public boolean isCameraControlActive() {
        return this.cameraControl;
    }

    public boolean isCreativeSearchActive() {
        return this.activeCreativeSearchWindow() != null;
    }

    public boolean isTextInputActive() {
        return this.activeCreativeSearchWindow() != null
            || this.activeJeiSearchWindow() != null
            || this.activeAnvilEditWindow() != null
            || this.apiModalWindow() != null
            || this.apiWantsTextInput();
    }

    boolean hasTopTabWindows() { return this.hasInteractiveWindows(); }

    private boolean canMaximize(InventoryWindow window) {
        return !window.apiDisposed && (window.session != null || window.legacyMenu != null
            || window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CHARACTER);
    }

    private boolean maximizeModifierHeld() {
        if (this.minecraft == null) return false;
        var mapping = this.minecraft.options.keyShift;
        var binding = com.salts_inventory_update.platform.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(mapping);
        if (!com.salts_inventory_update.platform.fabric.api.client.keybinding.v1.KeyBindingHelper.isKeyModifierActive(mapping)) return false;
        if (binding.getType() == InputConstants.Type.MOUSE)
            return org.lwjgl.glfw.GLFW.glfwGetMouseButton(this.minecraft.getWindow().getWindow(), binding.getValue()) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        return InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), binding.getValue());
    }

    private void maximize(InventoryWindow window) {
        AbstractContainerMenu menu = window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CHARACTER
            ? this.playerMenu() : window.containerMenu();
        if (menu == null || this.minecraft == null) return;
        try {
            var nativeScreen = NativeContainerView.create(this.minecraft, menu, window.title, window.session);
            if (nativeScreen == null) return;
            this.clearTransientInteractionState("maximize");
            this.syncSharedCarriedToMenus();
            NativeContainerView.open(this.minecraft, this, nativeScreen,
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException failure) {
            DesktopDebug.warn("Native container view could not open: {}", failure.toString());
        }
    }

    @Override
    public void removed() {
        this.updateSearchOverlay(null);
        for (var window : List.copyOf(this.windows)) for (var attachment : window.builtinAttachments)
            attachment.suspended(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        if (this.mouseTweaksState != null) this.mouseTweaksState.clear();
        WindowedInventoryClient.resetMovementControl();
        this.setApiKeyboardFocus(null);
        if (this.minecraft != null) {
            WindowedInventoryClient.setCameraMouseGrab(this.minecraft, false);
            WindowedInventoryClient.syncMovementKeys(this.minecraft, false);
        }
        this.stopWorldAttack();
        this.stopWorldUse();
        this.clearTransientInteractionState("screen-removed");
        this.lastClickedSlotKey = null;
        this.clearLastQuickMoved();
        DesktopDebug.trace("client removed from active screen desktop={} windows={} sessions={}", this.desktopId, this.windows.size(), this.sessions.size());
        super.removed();
    }

    @Override
    public AbstractContainerMenu getMenu() {
        return this.playerMenu();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public boolean isInGameUi() {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        this.refreshAttachedWindows();
        this.tickSearchOverlay();
        this.updateCursorWorldTarget();
        this.tickWindowAnimations();
        if (this.pendingPickupAll != null
            && System.currentTimeMillis() - this.pendingPickupAll.queuedAtMs() > PENDING_PICKUP_ALL_TIMEOUT_MS) {
            this.cancelPendingPickupAll("timeout");
        }
        if (this.pendingQuickMoveAll != null
            && System.currentTimeMillis() - this.pendingQuickMoveAll.queuedAtMs() > PENDING_QUICK_MOVE_ALL_TIMEOUT_MS) {
            this.cancelPendingQuickMoveAll("timeout");
        }
        for (InventoryWindow window : List.copyOf(this.windows)) {
            this.trySendPendingAnvilName(window);
        }

        if (this.minecraft != null && this.minecraft.player != null
            && DesktopItemSources.isSelectedSlotLocked(this.minecraft.player)) {
            this.stopWorldAttack();
            this.stopWorldUse();
        }

        if (this.attackingWorld && this.minecraft != null) {
            if (this.cameraControl) {
                CursorWorldInteraction.continueAttackAtCrosshair(this.minecraft);
            } else {
                double mouseX = this.scaledMouseX();
                double mouseY = this.scaledMouseY();
                if (this.isPointOverInteractiveUi(mouseX, mouseY)) {
                    this.stopWorldAttack();
                } else {
                    CursorWorldInteraction.continueAttackAtCursor(this.minecraft, mouseX, mouseY);
                }
            }
        }
        if (this.usingWorld && this.minecraft != null) {
            if (this.cameraControl) {
                CursorWorldInteraction.continueUseAtCrosshair(this.minecraft);
            } else {
                double mouseX = this.scaledMouseX();
                double mouseY = this.scaledMouseY();
                if (!this.isPointOverInteractiveUi(mouseX, mouseY)) {
                    CursorWorldInteraction.continueUseAtCursor(this.minecraft, mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public void onClose() {
        if (!this.sharedCarried.isEmpty()) {
            DesktopDebug.trace("client close ignored desktop={} carried={}", this.desktopId, this.sharedCarried);
            return;
        }

        this.clearOrCloseAllWindowsAndHide("screen-close");
    }
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float tickProgress) {
    }

    @Override
    public void render(GuiGraphics rawGraphics, int mouseX, int mouseY, float tickProgress) {
        this.refreshAttachedWindows();
        GuiGraphicsExtractor graphics = GuiGraphicsExtractor.wrap(rawGraphics);
        int uiMouseX = this.cameraControl ? Integer.MIN_VALUE : mouseX;
        int uiMouseY = this.cameraControl ? Integer.MIN_VALUE : mouseY;
        // Detached hotbar and offhand slots sit behind desktop windows.
        if (!this.usesInventoryWindowHotbar()) {
            this.renderDesktopHotbarAffordances(graphics, uiMouseX, uiMouseY);
            graphics.nextStratum();
        }
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.persistentHidden || window.companionHidden || window.apiDisposed) {
                continue;
            }
            graphics.nextStratum();
            if (window.builtinAttachments.isEmpty()) this.renderAttachedRecipeBook(graphics, window, uiMouseX, uiMouseY, tickProgress);
            this.renderWindow(graphics, window, uiMouseX, uiMouseY, tickProgress);
            if (!window.builtinAttachments.isEmpty()) {
                graphics.nextStratum();
                this.renderAttachedRecipeBook(graphics, window, uiMouseX, uiMouseY, tickProgress);
            }
            this.renderApiOverlay(graphics, window, uiMouseX, uiMouseY);
            this.renderLinkModeHighlight(graphics, window);
            graphics.nextStratum();
        }

        graphics.nextStratum();
        this.renderControlPopup(graphics, uiMouseX, uiMouseY);
        if (!this.cameraControl) {
            DragCarriedPreview carriedPreview = this.dragCarriedPreview();
            renderCarried(graphics, carriedPreview.stack(), mouseX, mouseY, this.minecraft, carriedPreview.countText());
            this.extractHoveredTooltip(graphics, mouseX, mouseY);
        } else {
            this.clearControlTooltipHover();
        }
        this.renderDebugOverlay(graphics, uiMouseX, uiMouseY);
    }






    private void tickWindowAnimations() {
        this.updateCompanionVisibility();
        this.enforceApiModal();
        for (InventoryWindow window : List.copyOf(this.windows)) {
            this.enforceApiOptions(window);
            if (window.persistentHidden) {
                continue;
            }

            if (window.recipeBook != null && window.recipeBook.isVisible()) {
                window.recipeBook.tick();
            }
            var exclusive = window.builtinAttachments.stream().filter(DesktopBuiltinAttachment::isolatesContent).findFirst().orElse(null);
            if (exclusive != window.exclusiveBuiltinAttachment) {
                if (exclusive != null) for (var attachment : window.builtinAttachments) if (attachment != exclusive)
                    attachment.suspended(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
                window.exclusiveBuiltinAttachment = exclusive;
                this.clearTransientInteractionState("character-page-change");
            }
            if (window.kind == WindowKind.CHARACTER) this.forceFixedWindowSize(window);
            for (var attachment : this.builtinAttachments(window))
                attachment.tick(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            if (!window.builtinAttachments.isEmpty()) this.clampWindowIntoDesktop(window);
            if (this.apiTick(window)) {
                continue;
            }
            if (window.containerMenu() instanceof EnchantmentMenu enchantmentMenu) {
                window.enchantmentBookState().tick(enchantmentMenu);
            } else if (window.containerMenu() instanceof SmithingMenu smithingMenu) {
                window.smithingState().tick(smithingMenu);
            }
        }
    }
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        MouseButtonEvent event = new MouseButtonEvent(mouseX, mouseY, button);
        return this.mouseClicked(event, this.detectPrimitiveDoubleClick(event));
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    private boolean detectPrimitiveDoubleClick(MouseButtonEvent event) {
        SlotHit hit = this.slotAt(event.x(), event.y());
        SlotKey slotKey = hit == null ? null : SlotKey.of(hit);
        long now = System.currentTimeMillis();
        long elapsedMs = this.lastPrimitiveClickTimeMs == 0L ? -1L : now - this.lastPrimitiveClickTimeMs;
        boolean sameSlot = slotKey != null && slotKey.equals(this.lastPrimitiveClickSlotKey);
        boolean sameButton = event.button() == this.lastPrimitiveClickButton;
        boolean inWindow = elapsedMs >= 0L && elapsedMs < DOUBLE_CLICK_WINDOW_MS;
        boolean doubleClick = sameSlot && sameButton && inWindow;
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && slotKey != null) {
            DesktopDebug.probe(
                "client double-click detector desktop={} x={} y={} slot={} lastSlot={} sameSlot={} button={} lastButton={} sameButton={} elapsedMs={} windowMs={} double={} carried={} hit={}",
                this.desktopId,
                event.x(),
                event.y(),
                slotKey,
                this.lastPrimitiveClickSlotKey,
                sameSlot,
                event.button(),
                this.lastPrimitiveClickButton,
                sameButton,
                elapsedMs,
                DOUBLE_CLICK_WINDOW_MS,
                doubleClick,
                this.sharedCarried,
                this.describeSlotHit(hit)
            );
        }
        this.lastPrimitiveClickSlotKey = slotKey;
        this.lastPrimitiveClickButton = event.button();
        this.lastPrimitiveClickTimeMs = now;
        return doubleClick;
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        this.refreshAttachedWindows();
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        this.enforceApiModal();
        if (this.dismissApiOutsidePress(event.x(), event.y())) return true;
        DesktopDebug.trace(
            "client mouse down desktop={} button={} double={} x={} y={} carried={} hotbarOnly={} windows={} hover={}",
            this.desktopId,
            event.button(),
            doubleClick,
            event.x(),
            event.y(),
            this.sharedCarried,
            this.hotbarOnly,
            this.windows.size(),
            this.describeSlotHit(this.slotAt(event.x(), event.y()))
        );
        this.cancelPendingPickupAll("new-mouse-click");
        this.cancelPendingQuickMoveAll("new-mouse-click");
        // Minecraft's double-click flag is screen-wide and position-independent. Consume the
        // remembered slot for every press, including world/camera/control clicks, so an
        // intervening non-slot click cannot revive a stale collect-all or shift-double action.
        SlotKey previousClickedSlotKey = this.lastClickedSlotKey;
        this.lastClickedSlotKey = null;
        if (this.cameraControl) {
            this.handleGameplayClick(event);
            return true;
        }

        if (this.apiPointerCaptureWindow != null) {
            if (event.button() == this.apiPointerCaptureButton) {
                this.cancelApiPointerCapture(this.apiPointerCaptureWindow);
            } else {
                return true;
            }
        }

        if (!this.isContainerMouseButton(event)) {
            // Rebound shortcuts can use auxiliary buttons that have no vanilla slot gesture.
            if (this.popupControlAt(event.x(), event.y()) != null) return false;
            SlotHit hit = this.slotAt(event.x(), event.y());
            return hit != null && this.handleInventoryMouseShortcut(hit, event);
        }

        ControlHit popupHit = this.popupControlAt(event.x(), event.y());
        if (popupHit != null) {
            this.bringToFront(popupHit.window());
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.pressedControlWindow = popupHit.window();
                this.pressedControl = popupHit.control();
                this.pressedControlInPopup = true;
                DesktopDebug.trace("client popup control press desktop={} window={} control={}", this.desktopId, popupHit.window().debugName(), popupHit.control());
            }
            return true;
        }

        InventoryWindow window = this.windowAt(event.x(), event.y());
        boolean builtinPoint = window != null && this.builtinOwnsPoint(window, event.x(), event.y());
        WindowControl titleControl = window == null || builtinPoint ? null : this.titleBarControlAt(window, event.x(), event.y());
        if (this.popupWindow != null
            && !this.popupContains(event.x(), event.y())
            && !(window == this.popupWindow && titleControl == WindowControl.ELLIPSIS)) {
            this.popupWindow = null;
        }

        if (this.isLinkModeActive()) {
            if (window != null) {
                this.bringToFront(window);
                WindowControl control = titleControl;
                if (control != null) {
                    if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                        this.pressedControlWindow = window;
                        this.pressedControl = control;
                        this.pressedControlInPopup = false;
                        DesktopDebug.trace("client control press desktop={} window={} control={}", this.desktopId, window.debugName(), control);
                    }
                    return true;
                }
            }
            return this.handleLinkModeWindowClick(window, event);
        }

        InventoryWindow recipeBookWindow = this.recipeBookWindowAt(event.x(), event.y());
        if (recipeBookWindow != null && (window == null || window == recipeBookWindow)) {
            this.bringToFront(recipeBookWindow);
            this.recipeBookMouseClicked(recipeBookWindow, event, doubleClick);
            return true;
        }

        if (builtinPoint) {
            this.bringToFront(window);
            this.setApiKeyboardFocus(window);
            // Occlusion blocks hidden base cells, not controls rendered by the subview.
            if (this.apiMouseClicked(window, event, doubleClick)) {
                this.captureApiPointer(window, event);
                return true;
            }
            SlotHit hit = window.slotAt(this, event.x(), event.y());
            if (hit != null) this.handleSlotMouseClicked(hit, event, doubleClick, previousClickedSlotKey);
            return true;
        }

        if (window != null) {
            this.bringToFront(window);
            this.setApiKeyboardFocus(window.apiDefinition == null && window.builtinAttachments.isEmpty() ? null : window);

            if (this.beginSurfaceInteraction(window, event, doubleClick)) return true;
            WindowControl control = titleControl;
            if (control != null) {
                if (this.surfaceControlAt(window, event.x(), event.y()) != null) {
                    window.apiControlFocus = DesktopWindowControl.valueOf(control.name());
                }
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.pressedControlWindow = window;
                    this.pressedControl = control;
                    this.pressedControlInPopup = false;
                    DesktopDebug.trace("client control press desktop={} window={} control={}", this.desktopId, window.debugName(), control);
                }
                return true;
            }

            this.pressedControlWindow = null;
            this.pressedControl = null;
            this.pressedControlInPopup = false;
            if (!this.externallyPresented() && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.canResizeWindow(window) && window.resizeGripAt(event.x(), event.y())) {
                this.resizingWindow = window;
                this.movingWindow = null;
                this.scrollingJeiWindow = null;
                this.clearJeiRecipeLayoutDrag();
                this.clearRecipeBrowserViewDrag();
                this.scrollingStorageWindow = null;
                this.popupWindow = null;
                this.resizeStartMouseX = (int) event.x();
                this.resizeStartMouseY = (int) event.y();
                this.resizeStartWidth = window.width;
                this.resizeStartHeight = window.height;
                this.resizeStartWindowX = window.x;
                this.resizeStartWindowY = window.y;
                this.surfaceResizeRole = DesktopHitRole.RESIZE_SOUTH_EAST;
                DesktopDebug.trace("client resize start desktop={} window={} width={} height={}", this.desktopId, window.debugName(), window.width, window.height);
                return true;
            }

            boolean creativeTitleWidgetClick = window.kind == WindowKind.CREATIVE
                && (this.creativeSearchBoxContains(window, event.x(), event.y()) || this.creativeTabPageButtonAt(window, event.x(), event.y()) != null);
            boolean jeiTitleWidgetClick = window.kind == WindowKind.JEI && this.jeiDefaultTabButtonContains(window, event.x(), event.y());
            if (!this.externallyPresented() && !window.locked && this.apiOptions(window).movable() && window.isTopBar(event.x(), event.y()) && canStartFallbackTitleDrag(window.apiSurface.hitRole(window.x, window.y, window.width, window.height, event.x(), event.y()), window.slotAt(this, event.x(), event.y()) != null) && !creativeTitleWidgetClick && !jeiTitleWidgetClick) {
                this.movingWindow = window;
                this.resizingWindow = null;
                this.scrollingJeiWindow = null;
                this.clearJeiRecipeLayoutDrag();
                this.clearRecipeBrowserViewDrag();
                this.popupWindow = null;
                this.moveOffsetX = (int) event.x() - window.x;
                this.moveOffsetY = (int) event.y() - window.y;
                DesktopDebug.trace("client move start desktop={} window={}", this.desktopId, window.debugName());
                return true;
            }

            if (this.recipeBookButtonContains(window, event.x(), event.y())) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.toggleRecipeBook(window);
                }
                return true;
            }

            if (window.kind == WindowKind.CREATIVE) {
                return this.creativeMouseClicked(window, event, doubleClick, previousClickedSlotKey);
            }

            if (window.kind == WindowKind.JEI) {
                return this.jeiMouseClicked(window, event, doubleClick);
            }

            if (window.kind == WindowKind.RECIPE_BROWSER_VIEW) {
                return this.recipeBrowserViewMouseClicked(window, event, doubleClick);
            }

            if (window.kind == WindowKind.INSTRUCTIONS) {
                return this.instructionsMouseClicked(window, event);
            }

            if (!(window.apiDefinition instanceof DesktopWindowPresentation)
                && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && this.storageScrollbarContains(window, event.x(), event.y())) {
                this.scrollingStorageWindow = window;
                this.movingWindow = null;
                this.resizingWindow = null;
                this.scrollingJeiWindow = null;
                this.clearJeiRecipeLayoutDrag();
                this.popupWindow = null;
                this.updateStorageScrollFromMouse(window, event.y());
                DesktopDebug.trace("client storage scrollbar drag start desktop={} window={} scroll={}", this.desktopId, window.debugName(), window.scrollRow);
                return true;
            }

            if (window.kind == WindowKind.INVENTORY && this.increaseInventoryButtonContains(window, event.x(), event.y())) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.sharedCarried.isEmpty()) {
                    DesktopContainerClient.purchaseInventorySlot();
                }
                return true;
            }

            if (this.apiMouseClicked(window, event, doubleClick)) {
                this.captureApiPointer(window, event);
                this.clampInternalWindowRegions(window);
                return true;
            }

            int enchantmentButton = this.enchantmentButtonAt(window, event.x(), event.y());
            if (enchantmentButton >= 0) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.enchantmentButtonClicked(window, enchantmentButton);
                }
                return true;
            }

            int merchantTrade = this.merchantTradeAt(window, event.x(), event.y());
            if (merchantTrade >= 0) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.merchantTradeClicked(window, merchantTrade);
                }
                return true;
            }

            int stonecutterRecipe = this.stonecutterRecipeAt(window, event.x(), event.y());
            if (stonecutterRecipe >= 0) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.stonecutterRecipeClicked(window, stonecutterRecipe);
                }
                return true;
            }

            int loomPattern = this.loomPatternAt(window, event.x(), event.y());
            if (loomPattern >= 0) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.loomPatternClicked(window, loomPattern);
                }
                return true;
            }

            BeaconButtonHit beaconButton = this.beaconButtonAt(window, event.x(), event.y());
            if (beaconButton != null) {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                    this.beaconButtonClicked(window, beaconButton);
                }
                return true;
            }

            if (window.containerMenu() instanceof AnvilMenu && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                if (this.anvilTextFieldContains(window, event.x(), event.y())) {
                    this.focusAnvilTextField(window);
                    return true;
                }
                if (this.editingAnvilWindow == window) {
                    this.editingAnvilWindow = null;
                }
            }

            if (this.crafterSlotStateClicked(window, event)) {
                return true;
            }

            SlotHit slotHit = this.slotAt(event.x(), event.y());
            if (slotHit != null) {
                this.handleSlotMouseClicked(slotHit, event, doubleClick, previousClickedSlotKey);
            }
            return true;
        }

        SlotHit slotHit = this.slotAt(event.x(), event.y());
        if (slotHit != null) {
            this.handleSlotMouseClicked(slotHit, event, doubleClick, previousClickedSlotKey);
            return true;
        }

        if ((this.hasWindows() || this.hotbarOnly) && !this.sharedCarried.isEmpty()) {
            this.dropCarriedOutside(event.button());
            return true;
        }

        if ((this.hasWindows() || this.hotbarOnly) && this.sharedCarried.isEmpty()) {
            this.handleWorldClick(event);
            return true;
        }

        return this.hotbarOnly || !this.sharedCarried.isEmpty();
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void mouseMoved(double x, double y) {
        this.enforceApiModal();
        InventoryWindow window = this.apiPointerCaptureWindow != null ? this.apiPointerCaptureWindow : this.windowAt(x, y);
        if (window != null && window.apiDefinition != null && !window.persistentHidden && !window.companionHidden) {
            try {
                ((DesktopWindowDefinition) window.apiDefinition).mouseMoved(this.apiContext(window, null, (int) x, (int) y), x, y);
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    window.debugName(), "mouseMoved", "Window pointer callback failed", failure);
            }
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        return this.mouseDragged(new MouseButtonEvent(mouseX, mouseY, button), dx, dy);
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        this.enforceApiModal();
        if (this.cameraControl) {
            return true;
        }

        if (this.pressedControl != null) {
            return true;
        }

        if (this.isLinkModeActive()) {
            return true;
        }

        if (this.apiPointerCaptureWindow != null) {
            InventoryWindow window = this.apiPointerCaptureWindow;
            if (!this.isApiPointerCaptureValid(window)) {
                this.cancelApiPointerCapture(window);
            } else if (event.button() == this.apiPointerCaptureButton) {
                this.apiMouseDragged(window, event, dx, dy);
                this.clampInternalWindowRegions(window);
                return true;
            }
        }

        InventoryWindow recipeBookWindow = this.recipeBookWindowAt(event.x(), event.y());
        InventoryWindow hoveredWindow = this.windowAt(event.x(), event.y());
        if (recipeBookWindow != null && (hoveredWindow == null || hoveredWindow == recipeBookWindow)) {
            this.recipeBookMouseDragged(recipeBookWindow, event, dx, dy);
            return true;
        }

        if (this.resizingWindow != null) {
            InventoryWindow window = this.resizingWindow;
            int minWidth = this.minResizableWidth(window);
            int minHeight = this.minResizableHeight(window);
            int maxWidth = Math.max(minWidth, this.desktopWidth() - window.x);
            int maxHeight = Math.max(minHeight, this.desktopHeight() - window.y);
            DesktopWindowSize maxSize = this.apiMaxSize(window);
            if (maxSize != null) {
                maxWidth = Math.max(minWidth, Math.min(maxWidth, maxSize.width()));
                maxHeight = Math.max(minHeight, Math.min(maxHeight, maxSize.height()));
            }
            if (window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP) {
                maxWidth = maxSize == null ? Integer.MAX_VALUE : Math.max(minWidth, maxSize.width());
                maxHeight = maxSize == null ? Integer.MAX_VALUE : Math.max(minHeight, maxSize.height());
            }
            DesktopWindowBounds resized = new DesktopWindowBounds(this.resizeStartWindowX, this.resizeStartWindowY,
                this.resizeStartWidth, this.resizeStartHeight).resizeGesture(this.surfaceResizeRole,
                (int) event.x() - this.resizeStartMouseX, (int) event.y() - this.resizeStartMouseY,
                minWidth, minHeight, maxWidth, maxHeight);
            window.x = resized.x(); window.y = resized.y();
            window.width = resized.width(); window.height = resized.height();
            if (this.isResizableStorageWindow(window)) {
                this.clampStorageScroll(window);
            }
            this.constrainResizedWindowIntoDesktop(window, minWidth, minHeight);
            this.apiResized(window);
            this.commitApiSurface(window);
            return true;
        }

        if (this.scrollingCreativeWindow != null) {
            this.updateCreativeScrollFromMouse(this.scrollingCreativeWindow, event.y());
            return true;
        }

        if (this.dragRecipeBrowserView(event, dx, dy)) {
            return true;
        }

        if (this.dragJeiRecipeLayout(event, dx, dy)) {
            return true;
        }

        if (this.scrollingJeiWindow != null) {
            this.updateJeiScrollFromMouse(this.scrollingJeiWindow, event.y());
            return true;
        }

        if (this.scrollingStorageWindow != null) {
            this.updateStorageScrollFromMouse(this.scrollingStorageWindow, event.y());
            return true;
        }

        if (this.movingWindow != null) {
            this.movingWindow.x = (int) event.x() - this.moveOffsetX;
            this.movingWindow.y = (int) event.y() - this.moveOffsetY;
            this.clampWindowIntoDesktop(this.movingWindow, 0);
            this.apiMoved(this.movingWindow);
            this.commitApiSurface(this.movingWindow);
            this.clampInternalWindowRegions(this.movingWindow);
            return true;
        }

        InventoryWindow apiDragWindow = this.windowAt(event.x(), event.y());
        if (apiDragWindow != null && this.apiMouseDragged(apiDragWindow, event, dx, dy)) {
            return true;
        }

        if (this.pendingSlotClick != null) {
            this.updateDragDistribution(event.x(), event.y());
            return true;
        }

        return this.sharedCarried.isEmpty() ? this.hotbarOnly : true;
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        return this.mouseReleased(new MouseButtonEvent(mouseX, mouseY, button));
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        MouseTweaksState inputPreview = this.mouseTweaksState;
        if (inputPreview != null) inputPreview.begin();
        try {
        // Release the world action even if a UI control consumes the mouse-up.
        if (event.button() == org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) this.stopWorldUse();
        this.enforceApiModal();
        if (this.mouseTweaksState != null && this.mouseTweaksState.skipRightRelease
            && event.button() == org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            this.mouseTweaksState.skipRightRelease = false;
            return true;
        }
        DesktopDebug.trace(
            "client mouse up desktop={} button={} x={} y={} carried={} pending={} drag={}",
            this.desktopId,
            event.button(),
            event.x(),
            event.y(),
            this.sharedCarried,
            this.describePendingClick(),
            this.dragDistribution == null ? "none" : "button=" + this.dragDistribution.button() + ",type=" + this.dragDistribution.quickCraftType() + ",slots=" + this.dragDistribution.size()
        );
        if (this.cameraControl) {
            this.pressedControlWindow = null;
            this.pressedControl = null;
            this.pressedControlInPopup = false;
            this.cancelApiPointerCapture(null);
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.stopWorldAttack();
            } else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                this.stopWorldUse();
            }
            return true;
        }

        InventoryWindow capturedApiWindow = this.apiPointerCaptureWindow;
        if (capturedApiWindow != null) {
            if (event.button() != this.apiPointerCaptureButton) {
                // A different button press was swallowed while this owner held capture; swallow
                // its release too. Forwarding it could commit or cancel the owner's real gesture.
                return true;
            }
            boolean validCapture = this.isApiPointerCaptureValid(capturedApiWindow);
            this.clearApiPointerCapture(capturedApiWindow);
            if (validCapture) {
                this.apiMouseReleased(capturedApiWindow, event);
                this.clampInternalWindowRegions(capturedApiWindow);
            }
            return true;
        }

        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.pressedControl != null) {
            InventoryWindow window = this.pressedControlWindow;
            WindowControl control = this.pressedControl;
            boolean inPopup = this.pressedControlInPopup;
            this.pressedControlWindow = null;
            this.pressedControl = null;
            this.pressedControlInPopup = false;
            this.movingWindow = null;
            WindowControl releasedControl = inPopup && window != null
                ? this.popupControlAt(window, event.x(), event.y())
                : window == null ? null : this.titleBarControlAt(window, event.x(), event.y());
            if (this.windows.contains(window) && releasedControl == control) {
                this.activateControl(window, control, inPopup);
            } else if (window != null) {
                DesktopDebug.trace("client control release canceled desktop={} window={} control={}", this.desktopId, window.debugName(), control);
            }
            return true;
        }

        if (this.isLinkModeActive()) {
            this.movingWindow = null;
            this.resizingWindow = null;
            this.scrollingCreativeWindow = null;
            this.scrollingJeiWindow = null;
            this.clearJeiRecipeLayoutDrag();
            this.clearRecipeBrowserViewDrag();
            this.scrollingStorageWindow = null;
            this.cancelApiPointerCapture(null);
            this.clearSlotInteractionState("link-release");
            return true;
        }

        InventoryWindow movedWindow = this.movingWindow;
        this.movingWindow = null;
        InventoryWindow resizedWindow = this.resizingWindow;
        this.resizingWindow = null;
        boolean releasedRecipeBrowserView = this.releaseRecipeBrowserViewDrag(event);
        boolean releasedJeiRecipeLayout = this.releaseJeiRecipeLayoutDrag(event);
        this.scrollingCreativeWindow = null;
        this.scrollingJeiWindow = null;
        this.clearJeiRecipeLayoutDrag();
        this.clearRecipeBrowserViewDrag();
        this.scrollingStorageWindow = null;
        if (releasedRecipeBrowserView || releasedJeiRecipeLayout) {
            return true;
        }
        if (movedWindow != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.saveWindowState(movedWindow);
            this.apiMoved(movedWindow);
        }
        if (resizedWindow != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (resizedWindow.kind == WindowKind.RECIPE_BROWSER_VIEW) {
                this.clampWindowIntoDesktop(resizedWindow);
            } else if (SaltsInventoryConfig.get().enableWindowSnapping) {
                this.snapResizableWindow(resizedWindow);
            } else {
                this.clampStorageScroll(resizedWindow);
            }
            this.saveWindowState(resizedWindow);
            this.apiResized(resizedWindow);
        }
        if (this.pendingSlotClick != null && this.pendingSlotClick.button() == event.button()) {
            this.completePendingSlotClick();
            return true;
        }

        InventoryWindow apiReleaseWindow = this.windowAt(event.x(), event.y());
        if (apiReleaseWindow != null && this.apiMouseReleased(apiReleaseWindow, event)) {
            return true;
        }

        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return false;
        }

        this.dragStartSlot = null;
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.stopWorldAttack();
        } else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            this.stopWorldUse();
        }
        return this.windowAt(event.x(), event.y()) != null || this.hotbarOnly || !this.sharedCarried.isEmpty();
            } finally {
            if (inputPreview != null) inputPreview.end();
        }
    }

    private boolean handleInventoryMouseShortcut(SlotHit hit, MouseButtonEvent event) {
        var owner = hit.sessionId() == DesktopPackets.PLAYER_MENU_SESSION && hit.menu() == this.playerMenu()
            ? this.playerShortcutOwner() : this.containerShortcutOwner(hit);
        if (owner != null) for (var attachment : this.builtinAttachments(owner)) {
            if (attachment.inventoryMousePressed(this.apiContext(owner, null, (int) event.x(), (int) event.y()),
                    hit.slotId(), event)) return true;
        }
        return false;
    }

    private boolean isContainerMouseButton(MouseButtonEvent event) {
        return event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
            || event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
            || this.isApiMiddleMouse(event)
            || this.isCreativeCloneMouse(event)
            || this.isSwapOffhandMouse(event)
            || this.hotbarMouseButton(event) >= 0;
    }

    private boolean isApiMiddleMouse(MouseButtonEvent event) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            return false;
        }

        InventoryWindow window = this.windowAt(event.x(), event.y());
        return window != null && window.apiDefinition != null;
    }

    private boolean handleSlotMouseClicked(
        SlotHit hit,
        MouseButtonEvent event,
        boolean doubleClick,
        @Nullable SlotKey previousClickedSlotKey
    ) {
        if (this.handleInventoryMouseShortcut(hit, event)) return true;
        SlotKey clickedSlotKey = SlotKey.of(hit);
        boolean vanillaDoubleClick = doubleClick && clickedSlotKey.equals(previousClickedSlotKey);
        this.lastClickedSlotKey = clickedSlotKey;
        boolean previousClickHadCarried = this.lastSlotClickHadCarried;
        this.lastSlotClickHadCarried = !this.sharedCarried.isEmpty();
        if (this.isLockedSourceInteraction(hit, event)) {
            this.clearLastQuickMoved();
            this.clearSlotInteractionState("locked-item-source");
            DesktopDebug.trace("client slot mouse blocked desktop={} hit={} reason=locked-item-source", this.desktopId, this.describeSlotHit(hit));
            return true;
        }
        boolean creativePlayerSlot = this.isCreativePlayerMenuSlot(hit);
        DesktopDebug.trace(
            "client slot mouse branch desktop={} button={} double={} vanillaDouble={} creativePlayerSlot={} shift={} carried={} hit={}",
            this.desktopId,
            event.button(),
            doubleClick,
            vanillaDoubleClick,
            creativePlayerSlot,
            this.slotShiftHeld(event),
            this.sharedCarried,
            this.describeSlotHit(hit)
        );
        if (this.trySpecialSlotMouseClick(hit, event)) {
            this.clearLastQuickMoved();
            DesktopDebug.trace("client slot mouse branch consumed special desktop={} hit={}", this.desktopId, this.describeSlotHit(hit));
            return true;
        }

        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            this.clearLastQuickMoved();
            DesktopDebug.trace("client slot mouse branch ignored non-pickup desktop={} button={} hit={}", this.desktopId, event.button(), this.describeSlotHit(hit));
            return true;
        }

        if (vanillaDoubleClick
            && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
            && this.slotShiftHeld(event)
            && clickedSlotKey.equals(this.lastQuickMovedSlotKey)
            && !this.lastQuickMoved.isEmpty()) {
            DesktopDebug.trace("client slot mouse branch shift-double-move desktop={} hit={} lastQuickMoved={}", this.desktopId, this.describeSlotHit(hit), this.lastQuickMoved);
            this.quickMoveMatchingSlots(hit, this.lastQuickMoved);
            return true;
        }

        if (this.slotShiftHeld(event)) {
            DesktopDebug.trace("client slot mouse branch quick-move desktop={} hit={}", this.desktopId, this.describeSlotHit(hit));
            this.rememberLastQuickMoved(hit);
            this.quickMoveSlot(hit);
            return true;
        }

        this.clearLastQuickMoved();

        if (vanillaDoubleClick && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && !isCraftingResultSlot(hit)) {
            if (!DesktopMenuBindings.allowsPickupAllAnchor(hit.menu(), this.sharedCarried, hit.slot())) {
                DesktopDebug.trace(
                    "client pickup-all anchor rejected desktop={} hit={}",
                    this.desktopId,
                    this.describeSlotHit(hit)
                );
                return true;
            }
            if (this.sharedCarried.isEmpty()) {
                if (hit.sessionId() != LEGACY_MENU_SESSION) {
                    this.pendingPickupAll = new PendingPickupAll(SlotKey.of(hit), System.currentTimeMillis());
                    DesktopDebug.trace("client slot mouse branch pickup-all queued desktop={} hit={} reason=awaiting-carried-sync", this.desktopId, this.describeSlotHit(hit));
                }
                // A double click after placing must pick the stack back up before collecting.
                // Only the transition from a loaded cursor may start this pickup: subsequent
                // clicks with an empty cursor are still waiting for the same server response.
                if (previousClickHadCarried && hit.slot().hasItem()) {
                    this.slotClicked(hit, event.button(), ClickType.PICKUP);
                    if (hit.sessionId() == LEGACY_MENU_SESSION && !this.sharedCarried.isEmpty()) {
                        // Legacy menus update the cursor synchronously; managed menus use carried sync.
                        this.dispatchPickupAll(hit);
                    }
                }
            } else {
                DesktopDebug.trace("client slot mouse branch pickup-all desktop={} hit={} carried={}", this.desktopId, this.describeSlotHit(hit), this.sharedCarried);
                this.dispatchPickupAll(hit);
            }
            return true;
        }

        if (this.beginPendingSlotClick(hit, event)) {
            DesktopDebug.trace("client slot mouse branch pending desktop={} hit={} carried={}", this.desktopId, this.describeSlotHit(hit), this.sharedCarried);
            return true;
        }

        DesktopDebug.trace("client slot mouse branch direct-pickup desktop={} hit={} carried={}", this.desktopId, this.describeSlotHit(hit), this.sharedCarried);
        this.dragStartSlot = hit.slot();
        this.slotClicked(hit, event.button(), ClickType.PICKUP);
        return true;
    }

    private boolean isLockedSourceInteraction(SlotHit hit, MouseButtonEvent event) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return false;
        }
        if (DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, hit.slot())) {
            return true;
        }
        int hotbarSlot = this.hotbarMouseButton(event);
        return hotbarSlot >= 0 && DesktopItemSourceLocks.isInventorySlotLocked(this.minecraft.player, hotbarSlot);
    }

    private void dispatchPendingPickupAll(String reason) {
        PendingPickupAll pending = this.pendingPickupAll;
        this.pendingPickupAll = null;
        if (pending == null || this.sharedCarried.isEmpty()) {
            return;
        }
        if (System.currentTimeMillis() - pending.queuedAtMs() > PENDING_PICKUP_ALL_TIMEOUT_MS) {
            DesktopDebug.trace("client pickup-all delayed cancelled desktop={} anchor={} reason=expired-{}", this.desktopId, pending.anchor(), reason);
            return;
        }

        SlotHit anchor = this.slotHit(pending.anchor());
        if (anchor == null
            || this.minecraft != null && this.minecraft.player != null
                && DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, anchor.slot())
            || anchor != null && !DesktopMenuBindings.allowsPickupAllAnchor(
                anchor.menu(), this.sharedCarried, anchor.slot()
            )) {
            DesktopDebug.trace("client pickup-all delayed cancelled desktop={} anchor={} reason=invalid-or-locked-{}", this.desktopId, pending.anchor(), reason);
            return;
        }

        DesktopDebug.trace("client pickup-all delayed dispatch desktop={} anchor={} carried={} reason={}", this.desktopId, this.describeSlotHit(anchor), this.sharedCarried, reason);
        this.dispatchPickupAll(anchor);
    }

    private void cancelPendingPickupAll(String reason) {
        PendingPickupAll pending = this.pendingPickupAll;
        if (pending == null) {
            return;
        }
        this.pendingPickupAll = null;
        DesktopDebug.trace("client pickup-all delayed cancelled desktop={} anchor={} reason={}", this.desktopId, pending.anchor(), reason);
    }

    private void dispatchPickupAll(SlotHit anchor) {
        if (!DesktopMenuBindings.allowsPickupAllAnchor(anchor.menu(), this.sharedCarried, anchor.slot())) {
            DesktopDebug.trace(
                "client pickup-all dropped desktop={} anchorSession={} anchorSlot={} reason=anchor-policy",
                this.desktopId,
                anchor.sessionId(),
                anchor.slotId()
            );
            return;
        }
        if (anchor.sessionId() == LEGACY_MENU_SESSION) {
            this.slotClicked(anchor, GLFW.GLFW_MOUSE_BUTTON_LEFT, ClickType.PICKUP_ALL);
            return;
        }

        List<Integer> sourceSessions = this.visiblePickupAllSessions(anchor);
        if (!sourceSessions.contains(anchor.sessionId())) {
            DesktopDebug.warn("client pickup-all dropped desktop={} anchorSession={} anchorSlot={} reason=anchor-not-visible", this.desktopId, anchor.sessionId(), anchor.slotId());
            return;
        }

        boolean sent = DesktopContainerClient.pickupAll(
            anchor.sessionId(),
            anchor.slotId(),
            GLFW.GLFW_MOUSE_BUTTON_LEFT,
            sourceSessions
        );
        DesktopDebug.trace(
            "client pickup-all batch desktop={} anchorSession={} anchorSlot={} sessions={} sent={}",
            this.desktopId,
            anchor.sessionId(),
            anchor.slotId(),
            sourceSessions,
            sent
        );
        if (!sent && anchor.sessionId() == DesktopPackets.PLAYER_MENU_SESSION) {
            slotClicked(anchor.menu(), anchor.slotId(), GLFW.GLFW_MOUSE_BUTTON_LEFT, ClickType.PICKUP_ALL, this.minecraft);
            this.setSharedCarried(anchor.menu().getCarried());
        }
        this.notifyRecipeBooksSlotClicked(anchor);
    }

    private List<Integer> visiblePickupAllSessions(SlotHit anchor) {
        LinkedHashSet<Integer> sourceSessions = new LinkedHashSet<>();
        sourceSessions.add(anchor.sessionId());
        for (int index = this.windows.size() - 1; index >= 0; index--) {
            InventoryWindow window = this.windows.get(index);
            if (window.kind == WindowKind.CONTAINER
                && window.session != null
                && !window.persistentHidden && !window.companionHidden
                && window.session.sessionId() != anchor.sessionId()
                && this.hasPickupAllContainerCandidate(window.containerMenu(), this.sharedCarried)) {
                sourceSessions.add(window.session.sessionId());
            }
        }
        if (anchor.sessionId() != DesktopPackets.PLAYER_MENU_SESSION
            && this.hasPickupAllPlayerCandidate(this.sharedCarried)) {
            sourceSessions.add(DesktopPackets.PLAYER_MENU_SESSION);
        }
        return List.copyOf(sourceSessions);
    }

    private boolean hasPickupAllContainerCandidate(@Nullable AbstractContainerMenu menu, ItemStack carried) {
        return this.hasPickupAllCandidate(menu, carried, true);
    }

    private boolean hasPickupAllPlayerCandidate(ItemStack carried) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return false;
        }
        return this.hasPickupAllCandidate(this.minecraft.player.inventoryMenu, carried, false);
    }

    private boolean hasPickupAllCandidate(
        @Nullable AbstractContainerMenu menu,
        ItemStack carried,
        boolean excludePlayerInventorySlots
    ) {
        if (menu == null || this.minecraft == null || this.minecraft.player == null || carried.isEmpty()) {
            return false;
        }
        Inventory playerInventory = com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player);
        for (Slot slot : DesktopMenuBindings.all(menu)) {
            if (excludePlayerInventorySlots && DesktopMenuBindings.isPlayerInventorySlot(menu, slot, playerInventory)
                || DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, slot)
                || !slot.isActive()
                || slot.isFake()
                || !slot.hasItem()
                || !slot.mayPickup(this.minecraft.player)
                || !ItemStack.isSameItemSameComponents(carried, slot.getItem())
                || !DesktopMenuBindings.canQuickCraft(menu, slot, carried)
                || !DesktopMenuBindings.allowsPickupAll(menu, carried, slot)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private boolean trySpecialSlotMouseClick(SlotHit hit, MouseButtonEvent event) {
        if (this.sharedCarried.isEmpty() && this.isCreativeCloneMouse(event) && hit.slot().hasItem()) {
            DesktopDebug.trace("client special slot click clone desktop={} button={} hit={}", this.desktopId, event.button(), this.describeSlotHit(hit));
            this.slotClicked(hit, event.button(), ClickType.CLONE);
            return true;
        }

        if (!this.sharedCarried.isEmpty() && this.isCreativeCloneMouse(event)) {
            DesktopDebug.trace("client special slot click clone-drag-start desktop={} button={} hit={} carried={}", this.desktopId, event.button(), this.describeSlotHit(hit), this.sharedCarried);
            return this.beginPendingSlotClick(hit, event);
        }

        if (!this.sharedCarried.isEmpty()) {
            return false;
        }

        if (this.isSwapOffhandMouse(event)) {
            DesktopDebug.trace("client special slot click offhand-swap desktop={} hit={}", this.desktopId, this.describeSlotHit(hit));
            this.slotClicked(hit, Inventory.SLOT_OFFHAND, ClickType.SWAP);
            return true;
        }

        int hotbarSlot = this.hotbarMouseButton(event);
        if (hotbarSlot >= 0) {
            DesktopDebug.trace("client special slot click hotbar-swap desktop={} hotbar={} hit={}", this.desktopId, hotbarSlot, this.describeSlotHit(hit));
            this.slotClicked(hit, hotbarSlot, ClickType.SWAP);
            return true;
        }

        return false;
    }

    private void dropCarriedOutside(int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT || this.sharedCarried.isEmpty()) {
            return;
        }

        DesktopDebug.trace("client carried outside click desktop={} button={} carried={}", this.desktopId, button, this.sharedCarried);
        if (this.minecraft != null && this.minecraft.gameMode != null && isCreativePlayer(this.minecraft)) {
            ItemStack dropped = button == GLFW.GLFW_MOUSE_BUTTON_LEFT ? this.sharedCarried.copy() : this.sharedCarried.copyWithCount(1);
            ItemStack remaining = this.sharedCarried.copy();
            remaining.shrink(dropped.getCount());
            DesktopDebug.trace("client creative carried outside drop desktop={} dropped={} remaining={}", this.desktopId, dropped, remaining);
            this.minecraft.gameMode.handleCreativeModeItemDrop(dropped);
            this.setCreativeSharedCarried(remaining, "outside-drop");
            return;
        }

        SlotHit outside = this.outsidePlayerMenuHit();
        if (outside != null) {
            this.slotClicked(outside, button, ClickType.PICKUP);
        }
    }

    private @Nullable SlotHit outsidePlayerMenuHit() {
        AbstractContainerMenu menu = this.playerMenu();
        if (menu.slots.isEmpty()) {
            return null;
        }

        return new SlotHit(
            menu.slots.get(0),
            AbstractContainerMenu.SLOT_CLICKED_OUTSIDE,
            0,
            0,
            menu,
            DesktopPackets.PLAYER_MENU_SESSION
        );
    }

    private void handleWorldClick(MouseButtonEvent event) {
        if (this.minecraft == null || event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return;
        }
        if (this.minecraft.player != null && DesktopItemSources.isSelectedSlotLocked(this.minecraft.player)) {
            DesktopDebug.trace("client cursor-world click blocked desktop={} reason=locked-item-source", this.desktopId);
            return;
        }

        DesktopDebug.trace("client cursor-world click desktop={} button={} x={} y={} alt={}", this.desktopId, event.button(), event.x(), event.y(), this.cameraControl);
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.attackingWorld = true;
            CursorWorldInteraction.startAttackAtCursor(this.minecraft, event.x(), event.y());
        } else {
            this.usingWorld = true;
            CursorWorldInteraction.useAtCursor(this.minecraft, event.x(), event.y());
        }
    }

    private void handleGameplayClick(MouseButtonEvent event) {
        if (this.minecraft == null || event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return;
        }
        if (this.minecraft.player != null && DesktopItemSources.isSelectedSlotLocked(this.minecraft.player)) {
            DesktopDebug.trace("client gameplay click blocked desktop={} reason=locked-item-source", this.desktopId);
            return;
        }

        DesktopDebug.trace("client gameplay passthrough click desktop={} button={}", this.desktopId, event.button());
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.attackingWorld = true;
            CursorWorldInteraction.startAttackAtCrosshair(this.minecraft);
        } else {
            this.usingWorld = true;
            CursorWorldInteraction.useAtCrosshair(this.minecraft);
        }
    }

    private boolean isCreativeCloneMouse(MouseButtonEvent event) {
        return this.minecraft != null
            && this.minecraft.player != null
            && this.minecraft.player.hasInfiniteMaterials()
            && this.minecraft.options.keyPickItem.matchesMouse(event.button());
    }

    private boolean isSwapOffhandMouse(MouseButtonEvent event) {
        return this.minecraft != null && this.minecraft.options.keySwapOffhand.matchesMouse(event.button());
    }

    private int hotbarMouseButton(MouseButtonEvent event) {
        if (this.minecraft == null) {
            return -1;
        }

        for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
            if (this.minecraft.options.keyHotbarSlots[i].matchesMouse(event.button())) {
                return i;
            }
        }
        return -1;
    }

    private int quickCraftTypeFor(MouseButtonEvent event) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE;
        }
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY;
        }
        if (this.isCreativeCloneMouse(event)) {
            return AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE;
        }
        return -1;
    }

    private void stopWorldAttack() {
        if (this.attackingWorld && this.minecraft != null) {
            CursorWorldInteraction.stopAttack(this.minecraft);
        }
        this.attackingWorld = false;
    }

    private void stopWorldUse() {
        boolean wasUsingWorld = this.usingWorld;
        this.usingWorld = false;
        if (wasUsingWorld && this.minecraft != null && this.minecraft.player == this.owner
                && this.owner != null && this.owner.isUsingItem() && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.releaseUsingItem(this.owner);
        }
    }

    private boolean beginPendingSlotClick(SlotHit hit, MouseButtonEvent event) {
        int quickCraftType = this.quickCraftTypeFor(event);
        if (this.sharedCarried.isEmpty() || quickCraftType < 0) {
            DesktopDebug.trace(
                "client pending slot skipped desktop={} reason={} button={} carried={} hit={}",
                this.desktopId,
                this.sharedCarried.isEmpty() ? "carried-empty" : "unsupported-button",
                event.button(),
                this.sharedCarried,
                this.describeSlotHit(hit)
            );
            return false;
        }

        this.publishApiGesture(DesktopGestureEvent.Outcome.CANCELLED, "replaced");
        this.apiGestureId = ++this.apiGestureSequence;
        this.apiGestureOwner = this.gestureWindow(hit);
        this.pendingSlotClick = new PendingSlotClick(hit, event.button(), quickCraftType);
        this.dragDistribution = null;
        this.dragStartSlot = hit.slot();
        this.publishApiGesture(DesktopGestureEvent.Outcome.STARTED, "press");
        DesktopDebug.trace("client pending slot click desktop={} hit={} button={} quickCraftType={} carried={}", this.desktopId, this.describeSlotHit(hit), event.button(), quickCraftType, this.sharedCarried);
        return true;
    }

    private void updateDragDistribution(double mouseX, double mouseY) {
        PendingSlotClick pending = this.pendingSlotClick;
        if (pending == null || this.sharedCarried.isEmpty()) {
            this.clearPendingSlotClick();
            return;
        }

        SlotHit hit = this.slotAt(mouseX, mouseY);
        if (hit == null || !this.canDragDistributeTo(hit)) {
            DesktopDebug.trace(
                "client pending drag hover ignored desktop={} x={} y={} reason={} carried={} hit={}",
                this.desktopId,
                mouseX,
                mouseY,
                hit == null ? "no-slot" : "cannot-distribute",
                this.sharedCarried,
                this.describeSlotHit(hit)
            );
            return;
        }

        DragDistribution drag = this.dragDistribution;
        if (drag == null) {
            // Movement inside the pressed slot is still an ordinary placement click.
            if (SlotKey.of(hit).equals(SlotKey.of(pending.hit()))) {
                return;
            }
            drag = new DragDistribution(pending.button(), pending.quickCraftType());
            if (this.canDragDistributeTo(pending.hit())) {
                drag.add(pending.hit());
            }
        }

        if (!this.canAddDragDistributionSlot(drag, hit)) {
            DesktopDebug.trace("client pending drag hover ignored desktop={} x={} y={} reason=carried-limit carried={} hit={}", this.desktopId, mouseX, mouseY, this.sharedCarried, this.describeSlotHit(hit));
            return;
        }

        drag.add(hit);
        this.dragDistribution = drag;
        this.publishApiGesture(DesktopGestureEvent.Outcome.UPDATED, "targets");
        DesktopDebug.trace("client pending drag add desktop={} size={} hit={}", this.desktopId, drag.size(), this.describeSlotHit(hit));
    }

    private void completePendingSlotClick() {
        PendingSlotClick pending = this.pendingSlotClick;
        DragDistribution drag = this.dragDistribution;
        this.clearPendingSlotClick(true, "release");
        if (pending == null) {
            return;
        }

        if (drag != null && !this.sharedCarried.isEmpty()) {
            List<SlotHit> targets = this.previewDragTargets(drag);
            DesktopDebug.trace("client pending complete drag desktop={} dragSlots={} validTargets={} carried={}", this.desktopId, drag.size(), targets.size(), this.sharedCarried);
            if (!targets.isEmpty()) {
                this.applyDragDistribution(drag, targets);
            }
            return;
        }

        if (pending.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT || pending.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            DesktopDebug.trace("client pending complete click desktop={} hit={} button={} carried={}", this.desktopId, this.describeSlotHit(pending.hit()), pending.button(), this.sharedCarried);
            this.slotClicked(pending.hit(), pending.button(), ClickType.PICKUP);
        } else {
            DesktopDebug.trace("client pending complete ignored desktop={} button={} hit={}", this.desktopId, pending.button(), this.describeSlotHit(pending.hit()));
        }
    }

    private void clearPendingSlotClick() { this.clearPendingSlotClick(false, "cancelled"); }

    private void clearPendingSlotClick(boolean completed, String reason) {
        this.pendingSlotClick = null;
        this.dragDistribution = null;
        this.dragStartSlot = null;
        this.publishApiGesture(completed ? DesktopGestureEvent.Outcome.COMPLETED : DesktopGestureEvent.Outcome.CANCELLED, reason);
    }

    private boolean canDragDistributeTo(SlotHit hit) {
        if (this.sharedCarried.isEmpty()) {
            return false;
        }

        if (this.minecraft != null && this.minecraft.player != null
            && DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, hit.slot())) {
            return false;
        }

        Slot slot = hit.slot();
        if (!slot.isActive()
            || slot.isFake()
            || !slot.mayPlace(this.sharedCarried)
            || !hit.menu().canDragTo(slot)
            || !DesktopMenuBindings.canQuickCraft(hit.menu(), slot, this.sharedCarried)) {
            return false;
        }

        return this.dragPlacementCapacity(hit, this.sharedCarried) > 0;
    }

    private boolean canAddDragDistributionSlot(DragDistribution drag, SlotHit hit) {
        if (drag.contains(hit)) {
            return true;
        }
        if (drag.size() >= DesktopPackets.MAX_GESTURE_SLOTS) {
            return false;
        }
        if (drag.quickCraftType() == AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE) {
            return true;
        }

        return this.sharedCarried.getCount() > drag.size();
    }

    private void applyDragDistribution(DragDistribution drag, List<SlotHit> slots) {
        boolean hasLegacyTarget = slots.stream().anyMatch(hit -> hit.sessionId() == LEGACY_MENU_SESSION);
        if (hasLegacyTarget) {
            if (!this.dragUsesSingleSession(slots) || slots.get(0).sessionId() != LEGACY_MENU_SESSION) {
                DesktopDebug.warn("client drag distribute dropped desktop={} type={} slots={} reason=mixed-legacy-sessions", this.desktopId, drag.quickCraftType(), slots.size());
                return;
            }
            if (!this.applyVanillaQuickCraft(drag, slots)) {
                DesktopDebug.warn("client drag distribute dropped desktop={} type={} slots={} reason=legacy-quick-craft-failed", this.desktopId, drag.quickCraftType(), slots.size());
            }
            return;
        }

        List<DesktopContainerClient.SlotTarget> targets = slots.stream()
            .map(hit -> new DesktopContainerClient.SlotTarget(hit.sessionId(), hit.slotId()))
            .toList();
        boolean sent = DesktopContainerClient.dragSlots(drag.quickCraftType(), targets);
        DesktopDebug.trace("client drag distribute batch desktop={} button={} type={} slots={} sent={}", this.desktopId, drag.button(), drag.quickCraftType(), targets.size(), sent);
        if (!sent) {
            DesktopDebug.warn("client drag distribute dropped desktop={} type={} slots={} reason=batch-send-failed", this.desktopId, drag.quickCraftType(), targets.size());
        }
    }

    private boolean applyVanillaQuickCraft(DragDistribution drag, List<SlotHit> slots) {
        if (slots.isEmpty() || !this.dragUsesSingleSession(slots)) {
            return false;
        }

        int quickcraftType = drag.quickCraftType();
        int startMask = AbstractContainerMenu.getQuickcraftMask(AbstractContainerMenu.QUICKCRAFT_HEADER_START, quickcraftType);
        int continueMask = AbstractContainerMenu.getQuickcraftMask(AbstractContainerMenu.QUICKCRAFT_HEADER_CONTINUE, quickcraftType);
        int endMask = AbstractContainerMenu.getQuickcraftMask(AbstractContainerMenu.QUICKCRAFT_HEADER_END, quickcraftType);
        SlotHit first = slots.get(0);

        DesktopDebug.trace("client vanilla quick craft desktop={} button={} type={} session={} slots={}", this.desktopId, drag.button(), quickcraftType, first.sessionId(), slots.size());
        this.slotClicked(new SlotHit(first.slot(), AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, first.x(), first.y(), first.menu(), first.sessionId()), startMask, ClickType.QUICK_CRAFT);
        for (SlotHit hit : slots) {
            this.slotClicked(hit, continueMask, ClickType.QUICK_CRAFT);
        }
        this.slotClicked(new SlotHit(first.slot(), AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, first.x(), first.y(), first.menu(), first.sessionId()), endMask, ClickType.QUICK_CRAFT);
        return true;
    }

    private boolean dragUsesSingleSession(List<SlotHit> slots) {
        if (slots.isEmpty()) {
            return false;
        }

        int sessionId = slots.get(0).sessionId();
        for (SlotHit hit : slots) {
            if (hit.sessionId() != sessionId) {
                return false;
            }
        }
        return true;
    }

    private int dragPlacementCapacity(SlotHit hit, ItemStack carried) {
        Slot slot = hit.slot();
        if (!slot.isActive()
            || slot.isFake()
            || !slot.mayPlace(carried)
            || !hit.menu().canDragTo(slot)
            || !DesktopMenuBindings.canQuickCraft(hit.menu(), slot, carried)) {
            return 0;
        }

        ItemStack existing = slot.getItem();
        int max = DesktopMenuBindings.quickCraftMaxStackSize(hit.menu(), slot, carried);
        if (existing.isEmpty()) {
            return Math.max(0, max);
        }
        if (!ItemStack.isSameItemSameComponents(existing, carried)) {
            return 0;
        }
        return Math.max(0, max - existing.getCount());
    }

    private DragCarriedPreview dragCarriedPreview() {
        DragDistribution drag = this.activeDragPreview();
        if (drag == null) {
            return new DragCarriedPreview(this.sharedCarried, null);
        }

        List<SlotHit> targets = this.previewDragTargets(drag);
        if (targets.isEmpty()) {
            return new DragCarriedPreview(this.sharedCarried, null);
        }

        int remaining = this.dragPreviewRemaining(drag, targets);
        ItemStack stack = remaining <= 0 ? this.sharedCarried.copyWithCount(1) : this.sharedCarried.copyWithCount(remaining);
        String countText = remaining <= 0 ? ChatFormatting.YELLOW + "0" : null;
        return new DragCarriedPreview(stack, countText);
    }

    private @Nullable DragSlotPreview dragSlotPreview(Slot slot) {
        DragDistribution drag = this.activeDragPreview();
        if (drag == null) {
            return null;
        }

        SlotHit hit = drag.hitFor(slot);
        if (hit == null || !this.canDragDistributeTo(hit)) {
            return null;
        }

        List<SlotHit> targets = this.previewDragTargets(drag);
        if (targets.isEmpty()) {
            return null;
        }

        return this.dragSlotPreview(hit, drag.quickCraftType(), this.dragPreviewSlots(targets));
    }

    private @Nullable DragDistribution activeDragPreview() {
        if (this.dragDistribution == null || this.dragDistribution.size() == 0 || this.sharedCarried.isEmpty()) {
            return null;
        }

        return this.dragDistribution;
    }

    private List<SlotHit> previewDragTargets(DragDistribution drag) {
        List<SlotHit> targets = new ArrayList<>();
        for (SlotHit hit : drag.slots()) {
            if (this.canDragDistributeTo(hit)) {
                targets.add(hit);
                if (drag.quickCraftType() != AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE
                    && targets.size() >= this.sharedCarried.getCount()) {
                    break;
                }
            }
        }
        return targets;
    }

    private Set<Slot> dragPreviewSlots(List<SlotHit> targets) {
        Set<Slot> slots = new HashSet<>();
        for (SlotHit hit : targets) {
            slots.add(hit.slot());
        }
        return slots;
    }

    private int dragPreviewRemaining(DragDistribution drag, List<SlotHit> targets) {
        if (drag.quickCraftType() == AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE) {
            return this.sharedCarried.getMaxStackSize();
        }

        int remaining = this.sharedCarried.getCount();
        Set<Slot> targetSlots = this.dragPreviewSlots(targets);
        for (SlotHit hit : targets) {
            DragSlotPreview preview = this.dragSlotPreview(hit, drag.quickCraftType(), targetSlots);
            if (preview == null) {
                continue;
            }

            int existing = hit.slot().getItem().isEmpty() ? 0 : hit.slot().getItem().getCount();
            remaining -= Math.max(0, preview.stack().getCount() - existing);
        }
        return Math.max(0, remaining);
    }

    private @Nullable DragSlotPreview dragSlotPreview(SlotHit hit, int quickCraftType, Set<Slot> targetSlots) {
        ItemStack existing = hit.slot().getItem();
        int existingCount = existing.isEmpty() ? 0 : existing.getCount();
        int max = this.creativeSlotMaxStackSize(hit.slot(), this.sharedCarried);
        int previewCount = AbstractContainerMenu.getQuickCraftPlaceCount(targetSlots, quickCraftType, this.sharedCarried) + existingCount;
        String countText = null;
        if (previewCount > max) {
            previewCount = max;
            countText = ChatFormatting.YELLOW.toString() + max;
        }

        return new DragSlotPreview(this.sharedCarried.copyWithCount(previewCount), countText);
    }

    private void slotClicked(SlotHit hit, int button, ClickType input) {
        if (this.minecraft != null && this.minecraft.player != null
            && DesktopItemSources.shouldRejectClick(this.minecraft.player, hit.menu(), hit.slotId(), button, input, this.sharedCarried)) {
            this.clearSlotInteractionState("locked-item-source");
            DesktopDebug.trace("client slot click blocked desktop={} session={} slot={} button={} input={} reason=locked-item-source", this.desktopId, hit.sessionId(), hit.slotId(), button, input);
            return;
        }
        if (this.mouseTweaksState != null && this.mouseTweaksState.capture(hit, button, input)) return;
        int debugId = this.nextDebugClickId++;
        ItemStack slotBefore = hit.slot().getItem().copy();
        ItemStack carriedBefore = this.sharedCarried.copy();
        DesktopDebug.trace(
            "client slot click id={} desktop={} session={} slot={} button={} input={} menu={} slotBefore={} carriedBefore={} hit={}",
            debugId,
            this.desktopId,
            hit.sessionId(),
            hit.slotId(),
            button,
            input,
            hit.menu().containerId,
            slotBefore,
            carriedBefore,
            this.describeSlotHit(hit)
        );

        if (hit.sessionId() == LEGACY_MENU_SESSION) {
            if (this.minecraft == null || this.minecraft.player == null || this.minecraft.player.containerMenu != hit.menu()) {
                DesktopDebug.warn(
                    "client legacy click dropped menu={} playerMenu={} slot={} reason=mismatched-container",
                    hit.menu().containerId,
                    this.minecraft == null || this.minecraft.player == null ? -1 : this.minecraft.player.containerMenu.containerId,
                    hit.slotId()
                );
                return;
            }
            slotClicked(hit.menu(), hit.slotId(), button, input, this.minecraft);
            this.setSharedCarried(hit.menu().getCarried());
            DesktopDebug.trace("client slot click local result id={} slotAfter={} carriedAfter={}", debugId, hit.slot().getItem(), this.sharedCarried);
            return;
        }

        if (!DesktopContainerClient.clickSlot(debugId, hit.sessionId(), hit.slotId(), button, input, carriedBefore)) {
            if (hit.sessionId() == DesktopPackets.PLAYER_MENU_SESSION) {
                slotClicked(hit.menu(), hit.slotId(), button, input, this.minecraft);
                this.setSharedCarried(hit.menu().getCarried());
                DesktopDebug.trace("client slot click fallback result id={} slotAfter={} carriedAfter={}", debugId, hit.slot().getItem(), this.sharedCarried);
            } else {
                DesktopDebug.warn("client session click dropped session={} menu={} slot={} reason=packet-send-failed", hit.sessionId(), hit.menu().containerId, hit.slotId());
            }
        } else {
            DesktopDebug.trace("client slot click sent id={} awaiting server sync session={} slot={} carriedStill={}", debugId, hit.sessionId(), hit.slotId(), this.sharedCarried);
        }
        this.notifyRecipeBooksSlotClicked(hit);
    }

    private void notifyRecipeBooksSlotClicked(SlotHit hit) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.recipeBook != null && window.recipeBook.isVisible() && window.containerMenu() == hit.menu()) {
                window.recipeBook.slotClicked(hit.slot());
            }
        }
    }

    private @Nullable SlotHit slotHit(SlotKey key) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            AbstractContainerMenu menu = window.containerMenu();
            if (menu == null || window.sessionId() != key.sessionId() || key.slotId() < 0 || key.slotId() >= menu.slots.size()) {
                continue;
            }

            Slot slot = menu.slots.get(key.slotId());
            return new SlotHit(slot, key.slotId(), slot.x, slot.y, menu, window.sessionId());
        }

        if (key.sessionId() == DesktopPackets.PLAYER_MENU_SESSION) {
            AbstractContainerMenu menu = this.playerMenu();
            if (key.slotId() >= 0 && key.slotId() < menu.slots.size()) {
                Slot slot = menu.slots.get(key.slotId());
                return new SlotHit(slot, key.slotId(), slot.x, slot.y, menu, DesktopPackets.PLAYER_MENU_SESSION);
            }
        }
        return null;
    }

    private boolean slotShiftHeld(MouseButtonEvent event) {
        return this.isShiftHeld();
    }

    private boolean isShiftHeld() {
        return this.minecraft != null
            && (InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT));
    }

    private void rememberLastQuickMoved(SlotHit hit) {
        this.lastQuickMoved = hit.slot().hasItem() ? hit.slot().getItem().copy() : ItemStack.EMPTY;
        this.lastQuickMovedSlotKey = this.lastQuickMoved.isEmpty() ? null : SlotKey.of(hit);
    }

    private void clearLastQuickMoved() {
        this.lastQuickMoved = ItemStack.EMPTY;
        this.lastQuickMovedSlotKey = null;
    }

    private void quickMoveMatchingSlots(SlotHit anchor, ItemStack stack) {
        if (this.minecraft == null || this.minecraft.player == null || stack.isEmpty()) {
            return;
        }

        if (anchor.sessionId() != LEGACY_MENU_SESSION && ItemStack.matches(anchor.slot().getItem(), stack)) {
            this.pendingQuickMoveAll = new PendingQuickMoveAll(SlotKey.of(anchor), stack, System.currentTimeMillis());
            DesktopDebug.trace(
                "client quick move matching queued desktop={} session={} anchorSlot={} stack={} reason=awaiting-first-move-sync",
                this.desktopId,
                anchor.sessionId(),
                anchor.slotId(),
                stack
            );
            return;
        }

        this.dispatchQuickMoveMatchingSlots(anchor, stack);
    }

    private void dispatchPendingQuickMoveAll(String reason) {
        PendingQuickMoveAll pending = this.pendingQuickMoveAll;
        this.pendingQuickMoveAll = null;
        if (pending == null) {
            return;
        }
        if (System.currentTimeMillis() - pending.queuedAtMs() > PENDING_QUICK_MOVE_ALL_TIMEOUT_MS) {
            DesktopDebug.trace("client quick move matching delayed cancelled desktop={} anchor={} reason=expired-{}", this.desktopId, pending.anchor(), reason);
            return;
        }
        if (!this.sharedCarried.isEmpty()) {
            DesktopDebug.trace("client quick move matching delayed cancelled desktop={} anchor={} reason=carried-not-empty-{}", this.desktopId, pending.anchor(), reason);
            return;
        }

        SlotHit anchor = this.slotHit(pending.anchor());
        if (anchor == null
            || this.minecraft == null
            || this.minecraft.player == null
            || DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, anchor.slot())) {
            DesktopDebug.trace("client quick move matching delayed cancelled desktop={} anchor={} reason=invalid-or-locked-{}", this.desktopId, pending.anchor(), reason);
            return;
        }

        DesktopDebug.trace("client quick move matching delayed dispatch desktop={} anchor={} stack={} reason={}", this.desktopId, this.describeSlotHit(anchor), pending.stack(), reason);
        this.dispatchQuickMoveMatchingSlots(anchor, pending.stack());
    }

    private void cancelPendingQuickMoveAll(String reason) {
        PendingQuickMoveAll pending = this.pendingQuickMoveAll;
        if (pending == null) {
            return;
        }
        this.pendingQuickMoveAll = null;
        DesktopDebug.trace("client quick move matching delayed cancelled desktop={} anchor={} reason={}", this.desktopId, pending.anchor(), reason);
    }

    private void dispatchQuickMoveMatchingSlots(SlotHit anchor, ItemStack stack) {
        if (this.minecraft == null || this.minecraft.player == null || stack.isEmpty()) {
            return;
        }

        DesktopDebug.trace(
            "client quick move matching desktop={} session={} anchorSlot={} stack={}",
            this.desktopId,
            anchor.sessionId(),
            anchor.slotId(),
            stack
        );
        List<SlotHit> matchingHits = new ArrayList<>();
        LinkedHashSet<SlotKey> matchingKeys = new LinkedHashSet<>();
        for (Slot slot : DesktopMenuBindings.all(anchor.menu())) {
            if (slot == null
                || DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, slot)
                || !DesktopMenuBindings.isSamePhysicalInventory(anchor.menu(), anchor.slot(), anchor.menu(), slot)
                || !slot.isActive()
                || slot.isFake()
                || !slot.mayPickup(this.minecraft.player)
                || !slot.hasItem()
                || !ItemStack.isSameItemSameComponents(stack, slot.getItem())
                || DesktopMenuBindings.repeatedQuickMoveLimit(anchor.menu(), slot, stack) <= 0) {
                continue;
            }

            int slotId = DesktopMenuBindings.indexOf(anchor.menu(), slot);
            SlotKey key = new SlotKey(anchor.sessionId(), slotId);
            if (slotId >= 0 && matchingKeys.add(key)) {
                matchingHits.add(new SlotHit(slot, slotId, slot.x, slot.y, anchor.menu(), anchor.sessionId()));
                if (matchingHits.size() >= DesktopPackets.MAX_GESTURE_SLOTS) {
                    break;
                }
            }
        }
        if (matchingHits.isEmpty()) {
            return;
        }

        if (anchor.sessionId() == LEGACY_MENU_SESSION) {
            for (SlotHit hit : matchingHits) {
                this.slotClicked(hit, 0, ClickType.QUICK_MOVE);
            }
            return;
        }

        QuickMoveTarget target = this.quickMoveTarget(anchor);
        if (target.kind() < 0) return;
        List<DesktopContainerClient.SlotTarget> sources = matchingHits.stream()
            .map(hit -> new DesktopContainerClient.SlotTarget(hit.sessionId(), hit.slotId()))
            .toList();
        boolean sent = DesktopContainerClient.quickMoveSlots(sources, target.kind(), target.sessionId());
        DesktopDebug.trace(
            "client quick move matching batch desktop={} sourceSession={} sources={} targetKind={} targetSession={} sent={}",
            this.desktopId,
            anchor.sessionId(),
            sources.size(),
            target.kind(),
            target.sessionId(),
            sent
        );
        if (!sent) {
            DesktopDebug.warn("client quick move matching dropped desktop={} sourceSession={} sources={} reason=batch-send-failed", this.desktopId, anchor.sessionId(), sources.size());
        }
    }

    private void quickMoveSlot(SlotHit hit) {
        if (this.minecraft != null && this.minecraft.player != null
            && DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, hit.slot())) {
            DesktopDebug.trace("client quick move blocked desktop={} sourceSession={} sourceSlot={} reason=locked-item-source", this.desktopId, hit.sessionId(), hit.slotId());
            return;
        }
        if (!DesktopMenuBindings.allowsTargetedQuickMoveSource(hit.menu(), hit.slot())
            && !DesktopMenuBindings.useNativeQuickMove(hit.menu())) {
            DesktopDebug.trace(
                "client quick move blocked desktop={} sourceSession={} sourceSlot={} reason=source-disallows-quick-move",
                this.desktopId,
                hit.sessionId(),
                hit.slotId()
            );
            return;
        }
        QuickMoveTarget target = this.quickMoveTarget(hit);
        if (target.kind() < 0) return;
        int targetKind = target.kind();
        int targetSessionId = target.sessionId();
        DesktopDebug.trace(
            "client quick move desktop={} sourceSession={} sourceSlot={} targetKind={} targetSession={}",
            this.desktopId,
            hit.sessionId(),
            hit.slotId(),
            targetKind,
            targetSessionId
        );
        if (!DesktopContainerClient.quickMoveSlot(hit.sessionId(), hit.slotId(), targetKind, targetSessionId)
            && hit.sessionId() == DesktopPackets.PLAYER_MENU_SESSION && !this.externallyPresented()) {
            slotClicked(hit.menu(), hit.slotId(), 0, ClickType.QUICK_MOVE, this.minecraft);
            this.setSharedCarried(hit.menu().getCarried());
        }
    }

    private QuickMoveTarget quickMoveTarget(SlotHit hit) {
        if (this.externallyPresented()) {
            InventoryWindow source = this.workspacePointerWindow != null ? this.workspacePointerWindow : this.workspaceLastPointerWindow;
            UUID other = source != null && source.apiInstanceId.equals(this.workspaceTransferFirst)
                ? this.workspaceTransferSecond : source != null && source.apiInstanceId.equals(this.workspaceTransferSecond)
                ? this.workspaceTransferFirst : null;
            InventoryWindow destination = other == null ? null : this.windows.stream()
                .filter(w -> w.apiInstanceId.equals(other)).findFirst().orElse(null);
            if (destination == null || destination.kind == WindowKind.CLIENT_API || destination.kind == WindowKind.INSTRUCTIONS
                || destination.kind == WindowKind.JEI || destination.kind == WindowKind.RECIPE_BROWSER_VIEW) return new QuickMoveTarget(-1, 0);
            if (destination.session != null) return destination.session.sessionId() == hit.sessionId()
                ? new QuickMoveTarget(-1, 0) : new QuickMoveTarget(DesktopPackets.QUICK_TARGET_SESSION, destination.session.sessionId());
            if (destination.kind == WindowKind.CHARACTER)
                return new QuickMoveTarget(DesktopPackets.QUICK_TARGET_PLAYER_EQUIPMENT, DesktopPackets.PLAYER_MENU_SESSION);
            if (destination.kind == WindowKind.INVENTORY || destination.kind == WindowKind.CREATIVE)
                return new QuickMoveTarget(DesktopPackets.QUICK_TARGET_PLAYER_STORAGE, DesktopPackets.PLAYER_MENU_SESSION);
            return new QuickMoveTarget(-1, 0);
        }
        int targetKind = DesktopPackets.QUICK_TARGET_DEFAULT;
        int targetSessionId = DesktopPackets.PLAYER_MENU_SESSION;
        if (!DesktopMenuBindings.allowsTargetedQuickMoveSource(hit.menu(), hit.slot())) {
            return new QuickMoveTarget(targetKind, targetSessionId);
        }
        InventoryWindow focusedWindow = this.focusedWindow();
        if (focusedWindow != null
            && focusedWindow.kind == WindowKind.CONTAINER
            && focusedWindow.session != null
            && this.sessions.contains(focusedWindow.session)
            && !focusedWindow.persistentHidden
            && focusedWindow.session.sessionId() != hit.sessionId()) {
            targetKind = DesktopPackets.QUICK_TARGET_SESSION;
            targetSessionId = focusedWindow.session.sessionId();
        } else if (hit.sessionId() != DesktopPackets.PLAYER_MENU_SESSION && !this.hasVisibleInventoryWindow()) {
            targetKind = DesktopPackets.QUICK_TARGET_HOTBAR;
        }
        return new QuickMoveTarget(targetKind, targetSessionId);
    }

    private boolean hasVisibleInventoryWindow() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == WindowKind.INVENTORY && !window.persistentHidden && !window.companionHidden) {
                return true;
            }
            if (window.kind == WindowKind.CREATIVE && !window.persistentHidden && !window.companionHidden) {
                CreativeModeTab selectedTab = this.selectedCreativeTab(window);
                if (selectedTab != null && this.isCreativeInventoryTab(selectedTab)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isCraftingResultSlot(SlotHit hit) {
        return hit.menu() instanceof RecipeBookMenu<?, ?> recipeMenu && hit.slotId() == recipeMenu.getResultSlotIndex();
    }

    private String describePendingClick() {
        PendingSlotClick pending = this.pendingSlotClick;
        if (pending == null) {
            return "none";
        }

        return "button=" + pending.button()
            + ",type=" + pending.quickCraftType()
            + ",hit=" + this.describeSlotHit(pending.hit());
    }

    private String describeSlotHit(@Nullable SlotHit hit) {
        if (hit == null) {
            return "none";
        }

        Slot slot = hit.slot();
        return "session=" + hit.sessionId()
            + ",menu=" + hit.menu().containerId
            + ",slot=" + hit.slotId()
            + ",containerSlot=" + slot.getContainerSlot()
            + ",active=" + slot.isActive()
            + ",fake=" + slot.isFake()
            + ",mayPlaceCarried=" + (!this.sharedCarried.isEmpty() && slot.mayPlace(this.sharedCarried))
            + ",stack=" + slot.getItem();
    }

    private void enchantmentButtonClicked(InventoryWindow window, int buttonId) {
        AbstractContainerMenu menu = window.containerMenu();
        if (!(menu instanceof EnchantmentMenu enchantmentMenu) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        if (!this.canSelectEnchantment(enchantmentMenu, buttonId)) {
            DesktopDebug.trace("client enchant button ignored desktop={} window={} button={} reason=disabled", this.desktopId, window.debugName(), buttonId);
            return;
        }

        DesktopDebug.trace("client enchant button desktop={} session={} button={}", this.desktopId, window.sessionId(), buttonId);
        if (window.session != null) {
            if (!DesktopContainerClient.clickButton(window.session.sessionId(), buttonId)) {
                DesktopDebug.warn("client enchant button dropped session={} button={} reason=packet-send-failed", window.session.sessionId(), buttonId);
            }
            return;
        }

        if (this.minecraft.gameMode != null
            && window.legacyMenu == menu
            && this.minecraft.player.containerMenu == menu
            && enchantmentMenu.clickMenuButton(this.minecraft.player, buttonId)) {
            this.minecraft.gameMode.handleInventoryButtonClick(enchantmentMenu.containerId, buttonId);
        }
    }

    private void merchantTradeClicked(InventoryWindow window, int tradeIndex) {
        AbstractContainerMenu menu = window.containerMenu();
        if (!(menu instanceof DesktopMerchantAccess merchantMenu) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        if (tradeIndex < 0 || tradeIndex >= merchantMenu.desktopOffers().size()) {
            return;
        }

        DesktopDebug.trace("client merchant trade desktop={} session={} trade={}", this.desktopId, window.sessionId(), tradeIndex);

        if (window.session != null) {
            if (DesktopContainerClient.clickButton(window.session.sessionId(), tradeIndex)) {
                window.merchantSelectedTrade = tradeIndex;
                merchantMenu.desktopSelect(tradeIndex);
                merchantMenu.desktopMovePayment(tradeIndex);
            } else {
                DesktopDebug.warn("client merchant trade dropped session={} trade={} reason=packet-send-failed", window.session.sessionId(), tradeIndex);
            }
            return;
        }

        window.merchantSelectedTrade = tradeIndex;
        merchantMenu.desktopSelect(tradeIndex);
        merchantMenu.desktopMovePayment(tradeIndex);
        if (this.minecraft.gameMode != null && window.legacyMenu == menu && this.minecraft.player.containerMenu == menu) {
            this.minecraft.gameMode.handleInventoryButtonClick(((AbstractContainerMenu)merchantMenu).containerId, tradeIndex);
        }
    }

    private void stonecutterRecipeClicked(InventoryWindow window, int recipeIndex) {
        AbstractContainerMenu menu = window.containerMenu();
        if (!(menu instanceof StonecutterMenu stonecutterMenu) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        if (recipeIndex < 0 || recipeIndex >= stonecutterMenu.getNumRecipes()) {
            return;
        }

        DesktopDebug.trace("client stonecutter recipe desktop={} session={} recipe={}", this.desktopId, window.sessionId(), recipeIndex);
        if (window.session != null) {
            if (DesktopContainerClient.clickButton(window.session.sessionId(), recipeIndex)) {
                stonecutterMenu.clickMenuButton(this.minecraft.player, recipeIndex);
            } else {
                DesktopDebug.warn("client stonecutter recipe dropped session={} recipe={} reason=packet-send-failed", window.session.sessionId(), recipeIndex);
            }
            return;
        }

        if (!stonecutterMenu.clickMenuButton(this.minecraft.player, recipeIndex)) {
            return;
        }
        if (this.minecraft.gameMode != null && window.legacyMenu == menu && this.minecraft.player.containerMenu == menu) {
            this.minecraft.gameMode.handleInventoryButtonClick(stonecutterMenu.containerId, recipeIndex);
        }
    }

    private void loomPatternClicked(InventoryWindow window, int patternIndex) {
        AbstractContainerMenu menu = window.containerMenu();
        if (!(menu instanceof LoomMenu loomMenu) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        if (!this.shouldDisplayLoomPatterns(loomMenu) || patternIndex < 0 || patternIndex >= loomMenu.getSelectablePatterns().size()) {
            return;
        }

        DesktopDebug.trace("client loom pattern desktop={} session={} pattern={}", this.desktopId, window.sessionId(), patternIndex);
        if (window.session != null) {
            if (DesktopContainerClient.clickButton(window.session.sessionId(), patternIndex)) {
                loomMenu.clickMenuButton(this.minecraft.player, patternIndex);
            } else {
                DesktopDebug.warn("client loom pattern dropped session={} pattern={} reason=packet-send-failed", window.session.sessionId(), patternIndex);
            }
            return;
        }

        if (!loomMenu.clickMenuButton(this.minecraft.player, patternIndex)) {
            return;
        }
        if (this.minecraft.gameMode != null && window.legacyMenu == menu && this.minecraft.player.containerMenu == menu) {
            this.minecraft.gameMode.handleInventoryButtonClick(loomMenu.containerId, patternIndex);
        }
    }

    private void beaconButtonClicked(InventoryWindow window, BeaconButtonHit hit) {
        AbstractContainerMenu menu = window.containerMenu();
        if (!(menu instanceof BeaconMenu beaconMenu) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        this.syncBeaconSelection(window, beaconMenu);
        switch (hit.kind()) {
            case PRIMARY -> {
                if (!this.canSelectBeaconPrimary(beaconMenu, hit.effect())) {
                    return;
                }

                window.beaconPrimary = hit.effect();
                if (!this.canSelectBeaconSecondary(beaconMenu, window.beaconPrimary, window.beaconSecondary)) {
                    window.beaconSecondary = null;
                }
                window.beaconSelectionDirty = true;
                DesktopDebug.trace("client beacon primary desktop={} window={} effect={}", this.desktopId, window.debugName(), beaconEffectId(hit.effect()));
            }
            case SECONDARY, UPGRADE -> {
                if (!this.canSelectBeaconSecondary(beaconMenu, window.beaconPrimary, hit.effect())) {
                    return;
                }

                window.beaconSecondary = hit.effect();
                window.beaconSelectionDirty = true;
                DesktopDebug.trace("client beacon secondary desktop={} window={} effect={}", this.desktopId, window.debugName(), beaconEffectId(hit.effect()));
            }
            case CONFIRM -> {
                if (!this.canConfirmBeacon(beaconMenu, window)) {
                    return;
                }

                int buttonId = beaconButtonId(window.beaconPrimary, window.beaconSecondary);
                DesktopDebug.trace(
                    "client beacon confirm desktop={} session={} primary={} secondary={}",
                    this.desktopId,
                    window.sessionId(),
                    beaconEffectId(window.beaconPrimary),
                    beaconEffectId(window.beaconSecondary)
                );
                if (window.session != null) {
                    if (!DesktopContainerClient.clickButton(window.session.sessionId(), buttonId)) {
                        DesktopDebug.warn("client beacon confirm dropped session={} reason=packet-send-failed", window.session.sessionId());
                    }
                    return;
                }

                if (this.minecraft.getConnection() != null && window.legacyMenu == menu && this.minecraft.player.containerMenu == menu) {
                    this.minecraft.getConnection().send(new ServerboundSetBeaconPacket(
                        Optional.ofNullable(window.beaconPrimary),
                        Optional.ofNullable(window.beaconSecondary)
                    ));
                }
            }
            case CANCEL -> this.activateControl(window, WindowControl.CLOSE);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if ((Object) this instanceof DesktopMouseTweaksHooks hooks && hooks.salts_inventory_update$mouseTweaksScroll(x, y, scrollY)) return true;
        this.enforceApiModal();
        this.cancelPendingPickupAll("mouse-scroll");
        this.cancelPendingQuickMoveAll("mouse-scroll");
        if (this.cameraControl) {
            return this.apiModalWindow() == null && this.scrollHotbar(scrollY);
        }

        if (this.isLinkModeActive()) {
            return true;
        }

        InventoryWindow window = this.windowAt(x, y);
        if (window != null && window.kind == WindowKind.INSTRUCTIONS) {
            this.scrollInstructionsWindow(window, scrollY);
            return true;
        }

        if (window != null && window.kind == WindowKind.RECIPE_BROWSER_VIEW) {
            this.scrollRecipeBrowserView(window, x, y, scrollX, scrollY);
            return true;
        }

        if (window != null && window.kind == WindowKind.CREATIVE && this.creativeGridContains(window, x, y)) {
            if (this.scrollCreativeWindow(window, scrollY)) {
                return true;
            }
        }

        if (window != null && window.kind == WindowKind.JEI && this.jeiListScrollAreaContains(window, x, y)) {
            if (this.scrollJeiWindow(window, scrollY)) {
                return true;
            }
        }

        if (window != null && window.kind == WindowKind.JEI && window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            if (this.scrollJeiRecipeWindow(window, x, y, scrollX, scrollY)) {
                return true;
            }
        }

        if (window != null && this.apiMouseScrolled(window, x, y, scrollX, scrollY)) {
            return true;
        }

        if (window != null && window.containerMenu() instanceof DesktopMerchantAccess merchantMenu && this.merchantTradeListContains(window, x, y)) {
            MerchantOffers offers = merchantMenu.desktopOffers();
            int maxScroll = Math.max(0, offers.size() - MERCHANT_VISIBLE_TRADES);
            if (maxScroll > 0) {
                int oldScroll = window.merchantScroll;
                window.merchantScroll = clamp(window.merchantScroll + (scrollY < 0.0 ? 1 : -1), 0, maxScroll);
                DesktopDebug.trace("client merchant scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.merchantScroll, maxScroll);
                return true;
            }
        }

        if (window != null && window.containerMenu() instanceof StonecutterMenu stonecutterMenu && this.stonecutterRecipePanelContains(window, x, y)) {
            int maxScroll = stonecutterMaxScroll(stonecutterMenu);
            if (maxScroll > 0) {
                int oldScroll = window.stonecutterScroll;
                window.stonecutterScroll = clamp(window.stonecutterScroll + (scrollY < 0.0 ? 1 : -1), 0, maxScroll);
                DesktopDebug.trace("client stonecutter scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.stonecutterScroll, maxScroll);
                return true;
            }
        }

        if (window != null && window.containerMenu() instanceof LoomMenu loomMenu && this.loomPatternPanelContains(window, x, y)) {
            int maxScroll = loomMaxScroll(loomMenu);
            if (maxScroll > 0) {
                int oldScroll = window.loomScroll;
                window.loomScroll = clamp(window.loomScroll + (scrollY < 0.0 ? 1 : -1), 0, maxScroll);
                DesktopDebug.trace("client loom scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.loomScroll, maxScroll);
                return true;
            }
        }

        if (window != null
            && !(window.apiDefinition instanceof DesktopWindowPresentation)
            && this.isResizableStorageWindow(window)) {
            SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
            if (layout.scrollable()) {
                int oldScroll = window.scrollRow;
                window.scrollRow = clamp(window.scrollRow + (scrollY < 0.0 ? 1 : -1), 0, layout.maxScrollRow());
                DesktopDebug.trace("client storage scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.scrollRow, layout.maxScrollRow());
                return true;
            }
        }

        return this.apiModalWindow() == null && this.scrollHotbar(scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.keyPressed(new KeyEvent(keyCode, scanCode, modifiers));
    }

    public boolean keyPressed(KeyEvent event) {
        this.cancelPendingPickupAll("key-press");
        this.cancelPendingQuickMoveAll("key-press");
        this.enforceApiModal();
        if (event.isEscape() && this.popupWindow != null) {
            this.popupWindow = null;
            this.pressedControlWindow = null;
            this.pressedControl = null;
            this.pressedControlInPopup = false;
            return true;
        }
        // A grabbed cursor may still sit over a window slot; movement control selects the held slot.
        if (this.cameraControl && this.apiModalWindow() == null) {
            for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
                if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                    this.selectHotbarSlot(i);
                    return true;
                }
            }
        }
        if (this.apiKeyPressed(event)) return true;
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null) {
            if (event.isEscape() && this.apiOptions(modal).closable()) this.closeWindow(modal, "modal-escape");
            return true;
        }
        if (!event.isEscape() && this.apiWantsTextInput()) return true;
        if (event.isEscape()) {
            if (SaltsInventoryConfig.get().persistentWindows
                && InventoryKeyHoldController.handleInventoryKeyAction(this.minecraft, GLFW.GLFW_PRESS, event)) {
                return true;
            }
            this.clearOrCloseAllWindowsAndHide("escape");
            return true;
        }

        if (this.isLinkModeActive()) {
            if (this.minecraft.options.keyInventory.matches(event.key(), event.scancode())) {
                return InventoryKeyHoldController.handleInventoryKeyAction(this.minecraft, GLFW.GLFW_PRESS, event);
            }
            if (WindowedInventoryClient.characterWindowKey().matches(event.key(), event.scancode())) {
                openOrToggleCharacter(this.minecraft);
                return true;
            }
            if (WindowedInventoryClient.jeiWindowKey().matches(event.key(), event.scancode())) {
                openOrToggleJei(this.minecraft);
                return true;
            }
            return true;
        }

        if (this.handleRecipeBookKey(event)) {
            return true;
        }

        if (this.handleCreativeHotbarLoadOrSaveKey(event)) {
            return true;
        }

        if (this.handleCreativeCatalogKey(event)) {
            return true;
        }

        if (this.handleCreativeSearchOpenKey(event)) {
            return true;
        }

        if (this.handleCreativeSearchKey(event)) {
            return true;
        }

        if (this.handleJeiSearchKey(event)) {
            return true;
        }

        if (this.handleCreativeDropKey(event)) {
            return true;
        }

        if (this.handleAnvilEditKey(event)) {
            return true;
        }


        if (this.minecraft.options.keyInventory.matches(event.key(), event.scancode())) {
            return InventoryKeyHoldController.handleInventoryKeyAction(this.minecraft, GLFW.GLFW_PRESS, event);
        }

        if (WindowedInventoryClient.characterWindowKey().matches(event.key(), event.scancode())) {
            openOrToggleCharacter(this.minecraft);
            return true;
        }

        if (WindowedInventoryClient.jeiWindowKey().matches(event.key(), event.scancode())) {
            openOrToggleJei(this.minecraft);
            return true;
        }

        if (this.handleJeiLookupKey(event)) {
            return true;
        }

        SlotHit hoveredSlot = this.hoveredSlotForKeyboardInput();
        var shortcutOwner = this.playerShortcutOwner();
        if (shortcutOwner != null) {
            int slotId = hoveredSlot != null && hoveredSlot.sessionId() == DesktopPackets.PLAYER_MENU_SESSION
                && hoveredSlot.menu() == this.playerMenu() ? hoveredSlot.slotId() : -1;
            for (var attachment : this.builtinAttachments(shortcutOwner)) {
                if (attachment.inventoryKeyPressed(this.apiContext(shortcutOwner, null, Integer.MIN_VALUE, Integer.MIN_VALUE),
                        slotId, event)) return true;
            }
        }
        var storage = this.containerShortcutOwner(hoveredSlot);
        if (storage != null) {
            int slotId = hoveredSlot != null && hoveredSlot.menu() == storage.containerMenu() ? hoveredSlot.slotId() : -1;
            for (var attachment : storage.builtinAttachments) {
                if (attachment.inventoryKeyPressed(this.apiContext(storage, null, Integer.MIN_VALUE, Integer.MIN_VALUE),
                        slotId, event)) return true;
            }
        }
        if (hoveredSlot != null && this.handleSlotKeyPressed(hoveredSlot, event)) {
            return true;
        }

        for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
            if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                if (hoveredSlot != null) {
                    return true;
                }
                this.selectHotbarSlot(i);
                return true;
            }
        }

        if (hoveredSlot != null && this.minecraft.options.keySwapOffhand.matches(event.key(), event.scancode())) {
            return true;
        }

        this.syncMovementKey(event, true);
        return false;
    }

    private @Nullable InventoryWindow containerShortcutOwner(@Nullable SlotHit hit) {
        if (this.cameraControl || this.apiPointerCaptureWindow != null) return null;
        var owner = hit != null && hit.sessionId() != DesktopPackets.PLAYER_MENU_SESSION
            ? this.windowForSession(hit.sessionId()) : this.apiKeyboardFocusWindow;
        if (owner == null && hit == null && !this.windows.isEmpty()) owner = this.windows.get(this.windows.size() - 1);
        if (owner == null || owner.kind != WindowKind.CONTAINER || owner.builtinAttachments.isEmpty()
                || owner.apiDisposed || owner.persistentHidden || owner.companionHidden || this.isCompanion(owner)) return null;
        return owner;
    }

    private @Nullable InventoryWindow playerShortcutOwner() {
        if (this.cameraControl || this.apiPointerCaptureWindow != null) return null;
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            var window = this.windows.get(i);
            if ((window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CREATIVE)
                    && !window.persistentHidden && !window.companionHidden && !window.builtinAttachments.isEmpty()
                    && !this.isCompanion(window)) return window;
        }
        return null;
    }

    private @Nullable SlotHit hoveredSlotForKeyboardInput() {
        if (this.minecraft == null) {
            return null;
        }

        double mouseX = this.scaledMouseX();
        double mouseY = this.scaledMouseY();
        return this.slotAt(mouseX, mouseY);
    }

    private boolean handleJeiLookupKey(KeyEvent event) {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable()) {
            return false;
        }

        RecipeBrowserMode mode;
        if (access.matchesRecipeKey(event.key())) {
            mode = RecipeBrowserMode.RECIPES;
        } else if (access.matchesUsesKey(event.key())) {
            mode = RecipeBrowserMode.USES;
        } else {
            return false;
        }

        RecipeBrowserEntry entry = this.hoveredJeiLookupEntry(access);
        if (entry == null) {
            return false;
        }

        InventoryWindow window = this.showJeiWindowForLookup();
        if (window == null) {
            return false;
        }

        this.navigateToJeiRecipeView(window, entry, mode);
        this.showIfNeeded(this.minecraft);
        return true;
    }

    private @Nullable RecipeBrowserEntry hoveredJeiLookupEntry(RecipeBrowserAccess access) {
        if (this.minecraft == null) {
            return null;
        }

        double mouseX = this.scaledMouseX();
        double mouseY = this.scaledMouseY();

        RecipeBrowserEntry expandedViewEntry = this.recipeBrowserViewEntryAt(mouseX, mouseY);
        if (expandedViewEntry != null) {
            return expandedViewEntry;
        }

        JeiEntryHit jeiEntryHit = this.jeiEntryAt(mouseX, mouseY);
        if (jeiEntryHit != null) {
            return jeiEntryHit.entry();
        }

        RecipeBrowserEntry recipeEntry = this.hoveredRecipeBrowserRecipe(access, mouseX, mouseY);
        if (recipeEntry != null) {
            return recipeEntry;
        }

        SlotHit slotHit = this.slotAt(mouseX, mouseY);
        if (slotHit != null && slotHit.slot().hasItem()) {
            return access.entryForItemStack(slotHit.slot().getItem());
        }

        MerchantOfferItemHit offerHit = this.merchantOfferItemAt(mouseX, mouseY);
        if (offerHit != null && !offerHit.stack().isEmpty()) {
            return access.entryForItemStack(offerHit.stack());
        }

        CreativeItemHit creativeItemHit = this.creativeItemAt(mouseX, mouseY);
        if (creativeItemHit != null && !creativeItemHit.stack().isEmpty()) {
            return access.entryForItemStack(creativeItemHit.stack());
        }

        return null;
    }

    private @Nullable RecipeBrowserEntry hoveredRecipeBrowserRecipe(RecipeBrowserAccess access, double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        if (window == null || window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }

        JeiStationHit stationHit = this.jeiStationAt(window, mouseX, mouseY);
        if (stationHit != null) {
            return stationHit.station();
        }

        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }

        for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
            if (!contains(mouseX, mouseY, placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                continue;
            }
            try {
                return access.recipeIngredientAt(placement.recipe(), placement.x(), placement.y(), (int) mouseX, (int) mouseY);
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI recipe key lookup failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
                return null;
            }
        }

        return null;
    }

    private @Nullable InventoryWindow showJeiWindowForLookup() {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable()) {
            return null;
        }

        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (window.kind == WindowKind.JEI && window.session == null && window.legacyMenu == null) {
                if (window.persistentHidden) {
                    this.promotePersistentWindow(window);
                } else

                this.hotbarOnly = false;
                this.bringToFront(window);
                this.setFocusedWindow(window);
                return window;
            }
        }

        this.addWindow(WindowKind.JEI);
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (window.kind == WindowKind.JEI && window.session == null && window.legacyMenu == null) {
                return window;
            }
        }
        return null;
    }

    private boolean handleSlotKeyPressed(SlotHit hit, KeyEvent event) {
        if (this.minecraft == null) {
            return false;
        }

        if (this.sharedCarried.isEmpty() && this.minecraft.options.keySwapOffhand.matches(event.key(), event.scancode())) {
            this.slotClicked(hit, Inventory.SLOT_OFFHAND, ClickType.SWAP);
            return true;
        }

        if (this.sharedCarried.isEmpty()) {
            for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
                if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                    this.slotClicked(hit, i, ClickType.SWAP);
                    return true;
                }
            }
        } else {
            for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
                if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                    return true;
                }
            }
            if (this.minecraft.options.keySwapOffhand.matches(event.key(), event.scancode())) {
                return true;
            }
        }

        if (!hit.slot().hasItem()) {
            return false;
        }

        if (this.minecraft.options.keyPickItem.matches(event.key(), event.scancode()) && this.minecraft.player != null && this.minecraft.player.hasInfiniteMaterials()) {
            this.slotClicked(hit, 0, ClickType.CLONE);
            return true;
        }

        if (this.minecraft.options.keyDrop.matches(event.key(), event.scancode())) {
            this.slotClicked(hit, event.hasControlDown() ? 1 : 0, ClickType.THROW);
            return true;
        }

        return false;
    }

    private boolean handleCreativeHotbarLoadOrSaveKey(KeyEvent event) {
        if (this.minecraft == null || !isCreativePlayer(this.minecraft)) {
            return false;
        }

        boolean loadPressed = this.minecraft.options.keyLoadHotbarActivator.isDown();
        boolean savePressed = this.minecraft.options.keySaveHotbarActivator.isDown();
        if (!loadPressed && !savePressed) {
            return false;
        }

        for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
            if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                CreativeModeInventoryScreen.handleHotbarLoadOrSave(this.minecraft, i, loadPressed, savePressed);
                this.refreshVisibleCreativeWindows();
                return true;
            }
        }
        return false;
    }

    private boolean handleCreativeCatalogKey(KeyEvent event) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null || !this.minecraft.player.hasInfiniteMaterials()) {
            return false;
        }

        CreativeItemHit itemHit = this.creativeItemAtCurrentMouse();
        if (itemHit == null || !this.isCreativeCatalogStackActionable(itemHit.stack())) {
            return false;
        }

        if (this.minecraft.options.keyDrop.matches(event.key(), event.scancode()) && !this.minecraft.player.isSpectator()) {
            ItemStack dropped = itemHit.stack().copyWithCount(event.hasControlDown() ? itemHit.stack().getMaxStackSize() : 1);
            this.minecraft.player.drop(dropped, true);
            this.minecraft.gameMode.handleCreativeModeItemDrop(dropped);
            DesktopDebug.trace("client creative catalog drop desktop={} index={} stack={} ctrl={}", this.desktopId, itemHit.index(), dropped, event.hasControlDown());
            return true;
        }

        if (this.minecraft.options.keyPickItem.matches(event.key(), event.scancode())) {
            this.setCreativeSharedCarried(itemHit.stack().copyWithCount(itemHit.stack().getMaxStackSize()), "catalog-clone-key");
            return true;
        }

        if (this.minecraft.options.keySwapOffhand.matches(event.key(), event.scancode())) {
            this.putCreativeCatalogStackInInventorySlot(itemHit.stack(), Inventory.SLOT_OFFHAND, OFFHAND_MENU_SLOT_FALLBACK);
            return true;
        }

        for (int i = 0; i < this.minecraft.options.keyHotbarSlots.length && i < HOTBAR_SLOT_COUNT; i++) {
            if (this.minecraft.options.keyHotbarSlots[i].matches(event.key(), event.scancode())) {
                this.putCreativeCatalogStackInInventorySlot(itemHit.stack(), i, 36 + i);
                return true;
            }
        }
        return false;
    }

    private boolean handleCreativeSearchOpenKey(KeyEvent event) {
        if (this.minecraft == null || !isCreativePlayer(this.minecraft) || !this.minecraft.options.keyChat.matches(event.key(), event.scancode())) {
            return false;
        }

        InventoryWindow window = this.topmostCreativeWindow();
        if (window == null) {
            return false;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab != null && this.isCreativeSearchTab(selectedTab) && this.editingCreativeSearchWindow == window) {
            return false;
        }

        CreativeModeTab searchTab = CreativeModeTabs.searchTab();
        if (!this.creativeTabLayout().tabs().contains(searchTab)) {
            return false;
        }

        this.selectCreativeTab(window, searchTab, true);
        return true;
    }

    private @Nullable CreativeItemHit creativeItemAtCurrentMouse() {
        if (this.minecraft == null) {
            return null;
        }

        double mouseX = this.scaledMouseX();
        double mouseY = this.scaledMouseY();
        return this.creativeItemAt(mouseX, mouseY);
    }

    private @Nullable InventoryWindow topmostCreativeWindow() {
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (window.kind == WindowKind.CREATIVE && !window.persistentHidden && !window.companionHidden) {
                return window;
            }
        }
        return null;
    }

    private void putCreativeCatalogStackInInventorySlot(ItemStack source, int inventorySlot, int menuSlotId) {
        if (this.minecraft == null || this.minecraft.gameMode == null || this.minecraft.player == null || source.isEmpty()) {
            return;
        }
        if (DesktopItemSourceLocks.isInventorySlotLocked(this.minecraft.player, inventorySlot)) {
            DesktopDebug.trace("client creative catalog swap blocked desktop={} inventorySlot={} reason=locked-item-source", this.desktopId, inventorySlot);
            return;
        }

        ItemStack stack = source.copyWithCount(source.getMaxStackSize());
        com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player).setItem(inventorySlot, stack);
        this.minecraft.gameMode.handleCreativeModeItemAdd(stack, menuSlotId);
        this.minecraft.player.inventoryMenu.broadcastChanges();
        DesktopDebug.trace("client creative catalog swap desktop={} inventorySlot={} menuSlot={} stack={}", this.desktopId, inventorySlot, menuSlotId, stack);
    }

    private void refreshVisibleCreativeWindows() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == WindowKind.CREATIVE) {
                this.clampCreativeScroll(window, window.creativeScrollRow);
            }
        }
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return this.charTyped(new CharacterEvent(codePoint, modifiers));
    }

    public boolean charTyped(CharacterEvent event) {
        this.enforceApiModal();
        if (this.apiCharTyped(event)) return true;
        if (this.apiModalWindow() != null || this.apiWantsTextInput()) return true;
        if (this.isLinkModeActive()) {
            return true;
        }

        if (this.handleRecipeBookChar(event)) {
            return true;
        }

        InventoryWindow creativeWindow = this.activeCreativeSearchWindow();
        if (creativeWindow != null) {
            DesktopTextBoxState searchBox = creativeWindow.creativeSearchBox;
            searchBox.text(creativeWindow.creativeSearch);
            searchBox.focused(true);
            DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxChar(searchBox, event);
            if (result.changed()) {
                creativeWindow.creativeSearch = searchBox.text();
                creativeWindow.creativeScrollRow = 0;
                this.rememberCreativeWindow(creativeWindow);
            }
            return result.consumed();
        }

        InventoryWindow jeiWindow = this.activeJeiSearchWindow();
        if (jeiWindow != null) {
            DesktopTextBoxState searchBox = jeiWindow.jeiSearchBox;
            searchBox.text(this.jeiAccess().filterText());
            searchBox.focused(true);
            DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxChar(searchBox, event);
            if (result.changed()) {
                this.setJeiSearchText(jeiWindow, searchBox.text());
            }
            return result.consumed();
        }

        InventoryWindow window = this.activeAnvilEditWindow();
        if (window == null) {
            return false;
        }
        if (!event.isAllowedChatCharacter()) {
            return true;
        }

        DesktopTextBoxState nameBox = window.anvilNameBox;
        nameBox.text(window.anvilName);
        nameBox.focused(true);
        DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxChar(nameBox, event, ANVIL_MAX_NAME_LENGTH);
        if (result.changed()) {
            window.anvilName = nameBox.text();
            this.submitAnvilName(window);
        }
        return result.consumed();
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return this.keyReleased(new KeyEvent(keyCode, scanCode, modifiers));
    }

    public boolean keyReleased(KeyEvent event) {
        this.enforceApiModal();
        this.syncMovementKey(event, false);
        if (this.apiKeyReleased(event) || this.apiModalWindow() != null || this.apiWantsTextInput()) return true;
        if (this.isLinkModeActive()) {
            if (this.minecraft.options.keyInventory.matches(event.key(), event.scancode())) {
                return InventoryKeyHoldController.handleInventoryKeyAction(this.minecraft, GLFW.GLFW_RELEASE, event);
            }
            return true;
        }

        if (this.handleRecipeBookKeyRelease(event)) {
            return true;
        }

        if (this.minecraft.options.keyInventory.matches(event.key(), event.scancode())) {
            return InventoryKeyHoldController.handleInventoryKeyAction(this.minecraft, GLFW.GLFW_RELEASE, event);
        }

        this.syncMovementKey(event, false);
        return false;
    }

    private void syncMovementKey(KeyEvent event, boolean down) {
        if (this.minecraft.options.keyUp.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyUp.setDown(down);
        } else if (this.minecraft.options.keyLeft.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyLeft.setDown(down);
        } else if (this.minecraft.options.keyDown.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyDown.setDown(down);
        } else if (this.minecraft.options.keyRight.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyRight.setDown(down);
        } else if (this.minecraft.options.keyJump.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyJump.setDown(down);
        } else if (this.minecraft.options.keyShift.matches(event.key(), event.scancode())) {
            this.minecraft.options.keyShift.setDown(down && this.shouldPassShiftToMovement());
        } else if (this.minecraft.options.keySprint.matches(event.key(), event.scancode())) {
            this.minecraft.options.keySprint.setDown(down);
        }
    }

    private boolean shouldPassShiftToMovement() {
        return !this.hasWindows() || this.isCameraControlActive();
    }

    private boolean hasStandaloneWindow(WindowKind kind) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == kind && window.session == null && window.legacyMenu == null) {
                return true;
            }
        }
        return false;
    }

    private void toggleWindow(WindowKind kind) {
        for (int i = 0; i < this.windows.size(); i++) {
            InventoryWindow window = this.windows.get(i);
            if (window.kind == kind && window.session == null && window.legacyMenu == null) {
                if (this.externallyPresented() && this.workspaceProtectedWindows.contains(window.apiInstanceId)) {
                     window.persistentHidden = false;
                    this.setFocusedWindow(window);
                    return;
                }
                if (window.persistentHidden) {
                    this.promotePersistentWindow(window);
                    this.setFocusedWindow(window);
                } else {
                    this.closeWindow(window, "toggle");
                }
                return;
            }
        }

        this.addWindow(kind);
        this.hotbarOnly = false;
    }

    private boolean removeStandaloneWindow(WindowKind kind, String reason) {
        boolean removed = false;
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (window.kind == kind && window.session == null && window.legacyMenu == null) {
                this.closeWindow(window, reason);
                removed = true;
            }
        }

        return removed;
    }

    private void showWindow(WindowKind kind) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == kind && window.session == null && window.legacyMenu == null) {
                if (window.persistentHidden) {
                    this.promotePersistentWindow(window);
                    this.setFocusedWindow(window);
                }
                this.hotbarOnly = false;
                return;
            }
        }

        this.addWindow(kind);
        this.hotbarOnly = false;
    }

    private void addWindow(WindowKind kind) {
        InventoryWindow window;
        if (kind == WindowKind.INVENTORY) {
            int inventorySlotCount = this.inventoryVirtualSlotCount();
            int totalRows = rowsForSlots(inventorySlotCount, INVENTORY_DEFAULT_COLUMNS);
            int visibleRows = Math.max(INVENTORY_DEFAULT_VISIBLE_ROWS, Math.min(INVENTORY_MAX_AUTO_VISIBLE_ROWS, Math.max(1, totalRows)));
            boolean scrollbar = totalRows > visibleRows;
            int windowWidth = storageWindowWidth(INVENTORY_DEFAULT_COLUMNS, scrollbar);
            int windowHeight = inventoryWindowHeight(visibleRows);
            window = new InventoryWindow(
                kind,
                Component.literal("Inventory"),
                0,
                0,
                windowWidth,
                windowHeight
            );
            this.placeOrRestoreWindow(window, WindowPlacement.CENTER);
            this.clampInventoryWindowSize(window);
        } else if (kind == WindowKind.CREATIVE) {
            window = new InventoryWindow(
                kind,
                CREATIVE_TITLE,
                0,
                0,
                creativeWindowWidth(),
                creativeWindowHeight()
            );
            this.placeOrRestoreWindow(window, WindowPlacement.CENTER);
            this.initializeCreativeWindow(window);
            this.restoreCreativeWindow(window);
        } else if (kind == WindowKind.CHARACTER) {
            window = new InventoryWindow(
                kind,
                Component.literal("Character"),
                0,
                0,
                CHARACTER_WINDOW_WIDTH,
                CHARACTER_WINDOW_HEIGHT
            );
            this.placeOrRestoreWindow(window, WindowPlacement.BOTTOM_LEFT);
        } else if (kind == WindowKind.JEI) {
            window = new InventoryWindow(
                kind,
                JEI_TITLE,
                0,
                0,
                JEI_WINDOW_WIDTH,
                JEI_WINDOW_HEIGHT
            );
            this.placeOrRestoreWindow(window, WindowPlacement.TOP_RIGHT);
            this.initializeJeiWindow(window);
        } else if (kind == WindowKind.INSTRUCTIONS) {
            window = new InventoryWindow(
                kind,
                INSTRUCTIONS_TITLE,
                0,
                0,
                INSTRUCTIONS_WINDOW_WIDTH,
                INSTRUCTIONS_WINDOW_HEIGHT
            );
            this.placeOrRestoreWindow(window, WindowPlacement.CENTER);
        } else {
            return;
        }

        this.windows.add(window);
        if (!this.apiOpened(window)) return;
        this.setFocusedWindow(window);
        this.handleWindowOpened(window, "local-add");
        DesktopDebug.log("client window add desktop={} kind={} title={} windows={}", this.desktopId, kind, window.title.getString(), this.windows.size());

    }

    private void addRecipeBrowserViewWindow(RecipeBrowserView view) {
        int minWidth = Math.min(this.recipeBrowserViewMinWidth(view.title()), Math.max(1, this.desktopWidth()));
        int minHeight = Math.min(RECIPE_BROWSER_VIEW_MIN_HEIGHT, Math.max(1, this.desktopHeight()));
        int maxWidth = Math.max(minWidth, this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2);
        int maxHeight = Math.max(minHeight, this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2);
        InventoryWindow window = new InventoryWindow(
            WindowKind.RECIPE_BROWSER_VIEW,
            view.title(),
            0,
            0,
            clamp(RECIPE_BROWSER_VIEW_DEFAULT_WIDTH, minWidth, maxWidth),
            clamp(RECIPE_BROWSER_VIEW_DEFAULT_HEIGHT, minHeight, maxHeight)
        );
        window.recipeBrowserView = view;
        this.placeWindow(window, WindowPlacement.CENTER);
        this.windows.add(window);
        this.setFocusedWindow(window);
        this.hotbarOnly = false;
        this.handleWindowOpened(window, "recipe-browser-view-add");

        DesktopDebug.log("client recipe browser view add desktop={} window={} size={}x{}", this.desktopId, window.debugName(), window.width, window.height);
    }

    private void addLegacyContainerWindow(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        List<Slot> slots = findContainerSlots(menu, playerInventory);
        int minX = minSlotX(slots);
        int minY = minSlotY(slots);
        int contentWidth = containerContentWidth(slots, minX);
        int contentHeight = containerContentHeight(slots, minY);
        int defaultWindowWidth = this.containerWindowWidth(menu, title, slots.size(), contentWidth);
        int defaultWindowHeight = containerWindowHeight(menu, slots.size(), contentHeight);
        DesktopWindowDefinition<?, ?> apiDefinition = this.apiDefinitionFor(
            menu,
            title,
            slots,
            contentWidth,
            contentHeight,
            LEGACY_MENU_SESSION,
            "",
            DesktopPackets.SPECIAL_GENERIC
        );
        DesktopWindowSetupContext<?> apiSetup = this.apiSetupContext(
            menu,
            title,
            slots,
            contentWidth,
            contentHeight,
            defaultWindowWidth,
            defaultWindowHeight,
            LEGACY_MENU_SESSION,
            ""
        );
        DesktopWindowSize apiSize = this.apiDefaultSize(apiDefinition, apiSetup, defaultWindowWidth, defaultWindowHeight);
        this.logApiWindowBuild(
            "legacy",
            menu,
            title,
            LEGACY_MENU_SESSION,
            "",
            slots.size(),
            contentWidth,
            contentHeight,
            defaultWindowWidth,
            defaultWindowHeight,
            apiSize,
            apiDefinition
        );
        InventoryWindow window = new InventoryWindow(
            WindowKind.CONTAINER,
            title,
            0,
            0,
            apiSize.width(),
            apiSize.height(),
            null,
            menu,
            slots,
            minX,
            minY
        );
        window.mountedVehicleId = this.consumePendingMountedVehicleId("");
        this.initializeApiWindow(window, apiDefinition, apiSetup);
        this.openInventoryWindowForContainerIfConfigured(window);
        this.placeOrRestoreWindow(window, WindowPlacement.CONTAINER);
        this.windows.add(window);
        if (!this.apiOpened(window)) return;
        this.setFocusedWindow(window);
        this.hotbarOnly = false;
        this.setSharedCarried(menu.getCarried());
        this.handleWindowOpened(window, "legacy-add");

    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean bindEmbeddedSession(DesktopContainerSession session, @Nullable DesktopContainerSession replaced) {
        var handler = DesktopClientApi.embeddedSessionHandler(session.menu());
        if (handler == null) return false;
        boolean accepted = false;
        try { accepted = ((com.salts_inventory_update.api.client.desktop.DesktopEmbeddedSessionHandler) handler).opened(session.embeddedView()); }
        catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                session.sourceKey(), "embedded-open", "Embedded session callback failed", failure);
        }
        if (!accepted) {
            this.sessions.remove(session);
            DesktopContainerClient.closeSession(session.sessionId());
            session.close();
        } else if (replaced != null) {
            this.removeSession(replaced.sessionId());
        }
        return true;
    }

    private void addOrReplaceSession(DesktopContainerSession session, boolean visible) {
        WindowTransitionState transitionState = null;
        DesktopContainerSession transitionReplacedSession = null;
        if (session.replacesSessionId() > DesktopPackets.PLAYER_MENU_SESSION) {
            DesktopContainerSession replaced = this.session(session.replacesSessionId());
            if (replaced == null || !session.sourceKey().equals(replaced.sourceKey())) {
                DesktopDebug.warn(
                    "client session transition rejected desktop={} oldSession={} incomingSession={} source={}",
                    this.desktopId,
                    session.replacesSessionId(),
                    session.sessionId(),
                    session.sourceKey()
                );
                DesktopContainerClient.closeSession(session.sessionId());
                session.close();
                return;
            }

            transitionReplacedSession = replaced;
            for (InventoryWindow window : List.copyOf(this.windows)) {
                if (window.session == replaced) {
                    transitionState = WindowTransitionState.capture(window);
                    break;
                }
            }
        }

        if (!session.sourceKey().isEmpty()) {
            for (DesktopContainerSession existing : List.copyOf(this.sessions)) {
                if (!session.sourceKey().equals(existing.sourceKey())) {
                    continue;
                }
                if (session.sessionId() == existing.sessionId()) {
                    continue;
                }
                if (existing == transitionReplacedSession) {
                    continue;
                }

                DesktopDebug.warn(
                    "client duplicate source session desktop={} source={} oldSession={} incomingSession={} action=keep-existing",
                    this.desktopId,
                    session.sourceKey(),
                    existing.sessionId(),
                    session.sessionId()
                );
                DesktopContainerClient.closeSession(session.sessionId());
                session.close();
                return;
            }
        }

        boolean replacedSession = false;
        for (DesktopContainerSession existing : List.copyOf(this.sessions)) {
            if (existing.sessionId() == session.sessionId()) {
                this.sessions.remove(existing);
                existing.close();
                replacedSession = true;
            }
        }
        boolean replacedWindow = false;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.session != null && window.session.sessionId() == session.sessionId()) {
                if (transitionState == null && window.apiDefinition instanceof DesktopWindowPresentation) {
                    transitionState = WindowTransitionState.capture(window);
                }
                this.saveWindowState(window);
                this.clearPopupStateFor(window);
                this.apiClosed(window);
                this.windows.remove(window);
                replacedWindow = true;
            }
        }
        if (replacedSession && !replacedWindow) {
            DesktopDebug.log("client duplicate session id replaced desktop={} session={}", this.desktopId, session.sessionId());
        } else if (!replacedSession && replacedWindow) {
            DesktopDebug.warn("client stale window removed desktop={} session={}", this.desktopId, session.sessionId());
        }

        // Both menus must be addressable while the incoming renderer or embedded owner initializes.
        this.sessions.add(session);
        if (!session.isCompanion()) this.clearSlotInteractionState("session-add");
        session.setCarried(this.sharedCarried);
        if (this.bindEmbeddedSession(session, transitionReplacedSession)) return;
        if (session.specialKind() == DesktopPackets.SPECIAL_CAMEL || session.specialKind() == DesktopPackets.SPECIAL_LLAMA) {
            DesktopDebug.warn(
                "SIU_MOUNT_DIAG client_add_session_start desktop={} session={} special={} entityId={} columns={} visible={} source={} slots={} containerSlots={} content={}x{}",
                this.desktopId,
                session.sessionId(),
                session.specialKind(),
                session.entityId(),
                session.columns(),
                visible,
                session.sourceKey(),
                session.menu().slots.size(),
                session.containerSlots().size(),
                session.contentWidth(),
                session.contentHeight()
            );
        }

        int defaultWindowWidth = session.isMountSession()
            ? this.mountWindowWidth(session, session.title())
            : this.containerWindowWidth(session.menu(), session.title(), session.containerSlots().size(), session.contentWidth());
        int defaultWindowHeight = session.isMountSession()
            ? mountWindowHeight()
            : containerWindowHeight(session.menu(), session.containerSlots().size(), session.contentHeight());
        DesktopWindowDefinition<?, ?> apiDefinition = session.isMountSession()
            ? null
            : this.apiDefinitionFor(
                session.menu(),
                session.title(),
                session.containerSlots(),
                session.contentWidth(),
                session.contentHeight(),
                session.sessionId(),
                session.sourceKey(),
                session.specialKind()
            );
        if (apiDefinition == null && session.specialKind() == DesktopPackets.SPECIAL_AUTOMATIC_NATIVE) {
            this.sessions.remove(session);
            DesktopContainerClient.declineAutomaticWindow(session.sessionId());
            session.close();
            return;
        }
        DesktopWindowSetupContext<?> apiSetup = this.apiSetupContext(
            session.menu(),
            session.title(),
            session.containerSlots(),
            session.contentWidth(),
            session.contentHeight(),
            defaultWindowWidth,
            defaultWindowHeight,
            session.sessionId(),
            session.sourceKey()
        );
        DesktopWindowSize apiSize = this.apiDefaultSize(apiDefinition, apiSetup, defaultWindowWidth, defaultWindowHeight);
        this.logApiWindowBuild(
            "session",
            session.menu(),
            session.title(),
            session.sessionId(),
            session.sourceKey(),
            session.containerSlots().size(),
            session.contentWidth(),
            session.contentHeight(),
            defaultWindowWidth,
            defaultWindowHeight,
            apiSize,
            apiDefinition
        );
        if (session.specialKind() == DesktopPackets.SPECIAL_CAMEL || session.specialKind() == DesktopPackets.SPECIAL_LLAMA) {
            DesktopDebug.warn(
                "SIU_MOUNT_DIAG client_add_session_size desktop={} session={} special={} default={}x{} api={}x{} mountSession={}",
                this.desktopId,
                session.sessionId(),
                session.specialKind(),
                defaultWindowWidth,
                defaultWindowHeight,
                apiSize.width(),
                apiSize.height(),
                session.isMountSession()
            );
        }
        InventoryWindow window = new InventoryWindow(
            WindowKind.CONTAINER,
            session.title(),
            0,
            0,
            apiSize.width(),
            apiSize.height(),
            session
        );
        window.mountedVehicleId = this.consumePendingMountedVehicleId(session.sourceKey());
        boolean apiInitialized = this.initializeApiWindow(window, apiDefinition, apiSetup);
        if (transitionReplacedSession != null && !apiInitialized) {
            DesktopDebug.warn(
                "client session transition hosted initialization failed; using generic fallback desktop={} oldSession={} incomingSession={} source={}",
                this.desktopId,
                transitionReplacedSession.sessionId(),
                session.sessionId(),
                session.sourceKey()
            );
            window.apiDefinition = null;
            window.apiState = null;
            window.width = Math.min(defaultWindowWidth, Math.max(1, this.desktopWidth()));
            window.height = Math.min(defaultWindowHeight, Math.max(1, this.desktopHeight()));
        }
        if (transitionReplacedSession != null) {
            for (InventoryWindow transitionWindow : List.copyOf(this.windows)) {
                if (transitionWindow.session == transitionReplacedSession) {
                    this.saveWindowState(transitionWindow);
                    this.clearPopupStateFor(transitionWindow);
                    this.apiClosed(transitionWindow);
                    this.windows.remove(transitionWindow);
                }
            }
            this.sessions.remove(transitionReplacedSession);
            transitionReplacedSession.close();
            this.clearSlotInteractionState("session-transition");
            this.lastClickedSlotKey = null;
            this.clearLastQuickMoved();
            DesktopDebug.log(
                "client session transition desktop={} oldSession={} incomingSession={} source={}",
                this.desktopId,
                transitionReplacedSession.sessionId(),
                session.sessionId(),
                session.sourceKey()
            );
        }
        if (transitionState == null) {
            this.placeOrRestoreWindow(window, WindowPlacement.CONTAINER);
        } else {
            transitionState.apply(window);
        }
        this.applyInitialInternalWindowSize(window);
        if (transitionState != null) {
            this.clampWindowIntoDesktop(window);

        }


        if (!session.isCompanion()) {
            this.openInventoryWindowForContainerIfConfigured(window);
        }
        this.windows.add(window);
        if (session.isCompanion()) {
              window.locked = false; window.pinMode = PinMode.UNPINNED;
            InventoryWindow owner = this.eligibleCompanionOwner(window);
            if (owner != null) {
                var placed = com.salts_inventory_update.layout.CompanionPlacement.beside(
                    new DesktopWindowBounds(owner.x, owner.y, owner.width, owner.height),
                    window.width, window.height, this.desktopWidth(), this.desktopHeight());
                window.x = placed.x(); window.y = placed.y();
                this.clampWindowIntoDesktop(window);
                this.windows.remove(window);
                this.windows.add(this.windows.indexOf(owner), window);
            }
            this.updateCompanionVisibility();
        }
        if (!this.apiOpened(window)) return;
        if (session.isCompanion()) { this.notifyApiWindowState(window); }
        else {
            this.setFocusedWindow(window);
            this.hotbarOnly = false;


            this.handleWindowOpened(window, "session-add");
        }
        DesktopDebug.log(
            "client session window add desktop={} session={} title={} visible={} replacedSession={} replacedWindow={} windows={} sessions={}",
            this.desktopId,
            session.sessionId(),
            session.title().getString(),
            visible,
            replacedSession,
            replacedWindow,
            this.windows.size(),
            this.sessions.size()
        );
    }

    private void openInventoryWindowForContainerIfConfigured(InventoryWindow containerWindow) {
        if (this.isRidingEntityWindow(containerWindow) || SaltsInventoryConfig.get().openInventoryWhenContainersAreOpened) {
            if (isCreativePlayer(this.minecraftInstance())) {
                this.removeStandaloneWindow(WindowKind.INVENTORY, "container-open-creative");
                this.showWindow(WindowKind.CREATIVE);
            } else {
                this.showWindow(WindowKind.INVENTORY);
            }
        }
    }

    private @Nullable UUID consumePendingMountedVehicleId(String sourceKey) {
        UUID pending = this.pendingMountedVehicleId;
        this.pendingMountedVehicleId = null;
        Entity vehicle = this.minecraft == null || this.minecraft.player == null ? null : this.minecraft.player.getVehicle();
        if (pending == null || vehicle == null || !pending.equals(vehicle.getUUID())) {
            return null;
        }
        return sourceKey.isEmpty() || isEntitySourceKey(sourceKey, vehicle) ? pending : null;
    }

    private @Nullable InventoryWindow riddenEntityWindow() {
        InventoryWindow hidden = null;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (!this.isRidingEntityWindow(window)) {
                continue;
            }
            if (!window.persistentHidden && !window.companionHidden) {
                return window;
            }
            hidden = window;
        }
        return hidden;
    }

    private boolean isRidingEntityWindow(InventoryWindow window) {
        Entity vehicle = this.minecraft == null || this.minecraft.player == null ? null : this.minecraft.player.getVehicle();
        if (window.kind != WindowKind.CONTAINER || !(vehicle instanceof HasCustomInventoryScreen)) {
            return false;
        }
        if (vehicle.getUUID().equals(window.mountedVehicleId)) {
            return true;
        }
        return window.session != null
            && (window.session.isMountSession() && window.session.entityId() == vehicle.getId()
                || isEntitySourceKey(window.session.sourceKey(), vehicle));
    }

    private static boolean isEntitySourceKey(String sourceKey, Entity vehicle) {
        return sourceKey.startsWith("entity:") && sourceKey.endsWith(":" + vehicle.getUUID());
    }

    private DesktopWindowDefinition<?, ?> apiDefinitionFor(
        AbstractContainerMenu menu,
        Component title,
        List<Slot> slots,
        int contentWidth,
        int contentHeight,
        int sessionId,
        String sourceKey,
        int specialKind
    ) {
        MenuType<?> menuType = safeMenuType(menu);
        if (menuType == null) {
            return null;
        }
        var menuKey = BuiltInRegistries.MENU.getKey(menuType);
        DesktopWindowLookupContext context = new DesktopWindowLookupContext(
            menu,
            menuType,
            title,
            sessionId,
            sourceKey,
            specialKind,
            slots,
            contentWidth,
            contentHeight
        );
        DesktopWindowDefinition<?, ?> definition = DesktopClientApi.findDefinition(context);
        if (definition instanceof com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate<?, ?> template) {
            return com.salts_inventory_update.client.automatic.AutomaticNativeWindow.create(this.minecraft, menu, title, template);
        }
        if (definition != null) {
            DesktopDebug.log(
                "client api lookup desktop={} menu={} menuType={} title='{}' session={} source='{}' special={} slots={} content={}x{} definition={}",
                this.desktopId,
                menuKey,
                menuType,
                title.getString(),
                sessionId,
                sourceKey,
                specialKind,
                slots.size(),
                contentWidth,
                contentHeight,
                definitionName(definition)
            );

        }

        if (definition == null && (specialKind == DesktopPackets.SPECIAL_AUTOMATIC_NATIVE
            || com.salts_inventory_update.client.automatic.NativeProfileFiles.has(menuType))) {
            return com.salts_inventory_update.client.automatic.AutomaticNativeWindow.create(this.minecraft, menu, title);
        }
        return definition;
    }

    private void logApiWindowBuild(
        String path,
        AbstractContainerMenu menu,
        Component title,
        int sessionId,
        String sourceKey,
        int slotCount,
        int contentWidth,
        int contentHeight,
        int defaultWindowWidth,
        int defaultWindowHeight,
        DesktopWindowSize apiSize,
        @Nullable DesktopWindowDefinition<?, ?> apiDefinition
    ) {
        MenuType<?> menuType = safeMenuType(menu);
        if (menuType == null) {
            return;
        }
        var menuKey = BuiltInRegistries.MENU.getKey(menuType);
        if (apiDefinition == null) {
            return;
        }

        DesktopDebug.log(
            "client api window build desktop={} path={} menu={} title='{}' session={} source='{}' slots={} content={}x{} default={}x{} final={}x{} definition={}",
            this.desktopId,
            path,
            menuKey,
            title.getString(),
            sessionId,
            sourceKey,
            slotCount,
            contentWidth,
            contentHeight,
            defaultWindowWidth,
            defaultWindowHeight,
            apiSize.width(),
            apiSize.height(),
            definitionName(apiDefinition)
        );

    }



    private static String definitionName(@Nullable DesktopWindowDefinition<?, ?> definition) {
        return definition == null ? "none" : definition.getClass().getName();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private DesktopWindowSetupContext<?> apiSetupContext(
        AbstractContainerMenu menu,
        Component title,
        List<Slot> slots,
        int contentWidth,
        int contentHeight,
        int defaultWindowWidth,
        int defaultWindowHeight,
        int sessionId,
        String sourceKey
    ) {
        return new DesktopWindowSetupContext(
            this.minecraft,
            menu,
            title,
            sessionId,
            sourceKey,
            slots,
            contentWidth,
            contentHeight,
            defaultWindowWidth,
            defaultWindowHeight
        );
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private DesktopWindowSize apiDefaultSize(
        @Nullable DesktopWindowDefinition definition,
        DesktopWindowSetupContext setup,
        int defaultWidth,
        int defaultHeight
    ) {
        if (definition == null) {
            return DesktopWindowSize.of(defaultWidth, defaultHeight);
        }

        try {
            return definition.defaultSize(setup);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api default size failed desktop={} menu={} reason={}", this.desktopId, setup.sourceKey(), exception.toString());
            return DesktopWindowSize.of(defaultWidth, defaultHeight);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void commitApiSurface(InventoryWindow window) {
        if (window.apiDefinition == null || window.apiDisposed) return;
        DesktopWindowSurface surface = java.util.Objects.requireNonNull(
            ((DesktopWindowDefinition) window.apiDefinition).surface(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)), "surface");
        if (window.apiDisposed) return;
        ApiContext candidate = new ApiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE, surface);
        ((DesktopWindowDefinition) window.apiDefinition).prepareLayout(candidate);
        if (window.apiDisposed) return;
        surface = java.util.Objects.requireNonNull(
            ((DesktopWindowDefinition) window.apiDefinition).surface(candidate), "prepared surface");
        if (window.apiDisposed) return;
        if (window.apiDefinition instanceof DesktopWindowPresentation presentation) {
            List<DesktopWindowRegion> regions = presentation.externalRegions(candidate);
            if (window.apiDisposed) return;
            if (regions != null && !regions.isEmpty()) surface = surface.withRegions(regions);
        }
        List<com.salts_inventory_update.api.client.desktop.DesktopSurfaceControl> declaredControls =
            ((DesktopWindowDefinition) window.apiDefinition).managementControls(candidate);
        List<com.salts_inventory_update.api.client.desktop.DesktopSurfaceControl> surfaceControls =
            surface.mode() == DesktopSurfaceMode.MOD_OWNED && declaredControls != null ? List.copyOf(declaredControls) : List.of();
        java.util.Set<DesktopWindowControl> controlKinds = new java.util.HashSet<>();
        for (var control : surfaceControls) {
            if (!controlKinds.add(control.control())) throw new IllegalArgumentException("Duplicate management control: " + control.control());
            var bounds = control.bounds();
            for (var other : surfaceControls) {
                if (other == control) continue;
                var b = other.bounds();
                if (bounds.x() < b.x() + b.width() && bounds.x() + bounds.width() > b.x()
                    && bounds.y() < b.y() + b.height() && bounds.y() + bounds.height() > b.y()) {
                    throw new IllegalArgumentException("Overlapping management controls");
                }
            }
            surface = surface.withRegions(List.of(new DesktopWindowRegion(bounds.x(), bounds.y(), bounds.width(), bounds.height(),
                true, true, true, DesktopHitRole.CONTROL)));
        }
        List<DesktopPopup> declaredPopups = ((DesktopWindowDefinition) window.apiDefinition).popups(candidate);
        if (window.apiDisposed) return;
        List<DesktopPopup> popups = declaredPopups == null ? List.of() : List.copyOf(declaredPopups);
        java.util.Set<String> popupIds = new java.util.HashSet<>();
        for (DesktopPopup popup : popups) {
            if (!popupIds.add(popup.id())) throw new IllegalArgumentException("Duplicate popup id: " + popup.id());
            surface = surface.withRegions(popup.regions());
        }
        DesktopWindowDecoration decoration = surface.mode() == DesktopSurfaceMode.MOD_OWNED ? null
            : ((DesktopWindowDefinition) window.apiDefinition).decoration(candidate);
        if (window.apiDisposed) return;
        DesktopChromeMetrics chrome = decoration == null ? DesktopChromeMetrics.SALT
            : java.util.Objects.requireNonNull(decoration.metrics(), "decoration metrics");
        if (window.apiDisposed) return;
        if (this.windows.contains(window) && window.apiSurface.mode() != surface.mode()) {
            this.cancelApiInput(window, "surface-mode-change");
        }
        if (window.apiDisposed) return;
        window.apiSurface = surface;
        window.apiPopups = popups;
        window.apiSurfaceControls = surfaceControls;
        if (!controlKinds.contains(window.apiControlFocus)
            || window.apiControlFocus != null && !this.apiActionAvailable(window, this.surfaceControlAction(window, window.apiControlFocus))) {
            window.apiControlFocus = null;
        }
        window.apiDecoration = decoration;
        window.apiChrome = chrome;
        if (surface.viewportPolicy() == DesktopViewportPolicy.ADAPT) {
            WindowBounds bounds = this.visibleWindowBounds(window);
            int viewportWidth = this.desktopWidth(), viewportHeight = this.desktopHeight();
            if (viewportWidth > 0 && viewportHeight > 0
                && (bounds.width() > viewportWidth || bounds.height() > viewportHeight)) {
                String key = bounds.width() + "x" + bounds.height() + "@" + viewportWidth + "x" + viewportHeight;
                if (!key.equals(window.apiUnavailableKey)) {
                    window.apiUnavailableKey = key;
                    ((DesktopWindowDefinition) window.apiDefinition).surfaceUnavailable(
                        this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
                }
            } else window.apiUnavailableKey = "";
        } else window.apiUnavailableKey = "";
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean initializeApiWindow(InventoryWindow window, @Nullable DesktopWindowDefinition definition, DesktopWindowSetupContext setup) {
        window.apiDefinition = definition;
        if (definition == null) {
            window.apiState = null;
            return true;
        }

        try {
            window.apiInitialSize = DesktopWindowSize.of(window.width, window.height);
            window.apiTasks = new DesktopWindowTasks(this.apiWindowHandle(window));
            window.apiState = definition.createState(setup);
            this.notifyApiEnvironment(window);
            this.commitApiSurface(window);
            return true;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api state failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "state", "Window callback failed", exception);
            window.apiState = null;
            if (window.apiTasks != null) window.apiTasks.close();
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiLoadLocalState(InventoryWindow window, CompoundTag tag) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        if (window.kind == WindowKind.JEI) {
            window.jeiDefaultTabUid = tag.contains("jeiDefaultTab") ? tag.getString("jeiDefaultTab") : "";
        }
        if (window.apiDefinition == null) {
            return;
        }

        try {
            String revision = this.apiLayoutRevision(window);
            if (!revision.equals(tag.getString("salts:layout_revision"))) {
                if (window.apiInitialSize != null) {
                    window.width = window.apiInitialSize.width();
                    window.height = window.apiInitialSize.height();
                    this.apiResized(window);
                }
                tag = new CompoundTag();
            }
            ((DesktopWindowDefinition) window.apiDefinition).loadLocalState(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), tag);
            this.commitApiSurface(window);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api loadLocalState failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "loadLocalState", "Window callback failed", exception);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private CompoundTag apiSaveLocalState(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return new CompoundTag();
        CompoundTag tag = new CompoundTag();
        if (window.kind == WindowKind.JEI && !window.jeiDefaultTabUid.isEmpty()) {
            tag.putString("jeiDefaultTab", window.jeiDefaultTabUid);
        }
        if (window.apiDefinition == null) {
            return tag;
        }

        try {
            ((DesktopWindowDefinition) window.apiDefinition).saveLocalState(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), tag);
            tag.putString("salts:layout_revision", this.apiLayoutRevision(window));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api saveLocalState failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "saveLocalState", "Window callback failed", exception);
        }
        return tag;
    }

    private @Nullable DesktopContainerSession session(int sessionId) {
        for (DesktopContainerSession session : this.sessions) {
            if (session.sessionId() == sessionId) {
                return session;
            }
        }
        return null;
    }

    private List<Slot> mainInventorySlots() {
        AbstractContainerMenu menu = this.playerMenu();
        LocalPlayer player = this.player();
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : menu.slots) {
            if (InventoryExpansion.isMainInventorySlot(player, slot)) {
                slots.add(slot);
            }
        }
        slots.sort(Comparator.comparingInt(InventoryExpansion::storageOrder));
        return slots;
    }

    private int mainInventorySlotCount() {
        LocalPlayer player = this.player();
        int count = 0;
        for (Slot slot : this.playerMenu().slots) {
            if (InventoryExpansion.isMainInventorySlot(player, slot)) count++;
        }
        return count;
    }

    private static int virtualSlotCount(int slots) {
        return slots + (SaltsInventoryConfig.get().expandableInventory ? 1 : 0);
    }

    private int inventoryVirtualSlotCount() {
        return virtualSlotCount(this.mainInventorySlotCount());
    }

    private List<Slot> hotbarSlots() {
        AbstractContainerMenu menu = this.playerMenu();
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : menu.slots) {
            if (this.isPlayerInventorySlot(slot)
                && slot.index >= 9
                && slot.getContainerSlot() >= 0
                && slot.getContainerSlot() < HOTBAR_SLOT_COUNT) {
                slots.add(slot);
            }
        }
        slots.sort(Comparator.comparingInt(Slot::getContainerSlot));
        return slots;
    }

    private boolean isPlayerInventorySlot(Slot slot) {
        LocalPlayer player = this.player();
        return player != null && slot.container == com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(player);
    }

    private int storageSlotCount(InventoryWindow window) {
        return switch (window.kind) {
            case INVENTORY -> this.inventoryVirtualSlotCount();
            case CONTAINER -> window.containerSlots().size();
            case CHARACTER, CREATIVE, JEI, CLIENT_API, RECIPE_BROWSER_VIEW, INSTRUCTIONS -> 0;
        };
    }

    private void clampInventoryWindowSize(InventoryWindow window) {
        if (window.kind != WindowKind.INVENTORY) {
            return;
        }

        // New windows get their default size on creation; layout refreshes must preserve manual resizing.
        int maxWidth = Math.max(SLOT_SIZE + WINDOW_CONTENT_PADDING * 2, this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2);
        int maxHeight = Math.max(this.minResizableHeight(window), this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2);
        int minWidth = Math.min(this.minResizableWidth(window), maxWidth);
        int minHeight = Math.min(this.minResizableHeight(window), maxHeight);
        window.width = clamp(window.width, minWidth, maxWidth);
        window.height = clamp(window.height, minHeight, maxHeight);
        this.clampStorageScroll(window);
        this.clampWindowIntoDesktop(window);
    }

    private void compactWorkspaceInventoryWindows() {
        for (InventoryWindow window : this.windows) this.compactWorkspaceInventoryWindow(window);
    }

    private void compactWorkspaceInventoryWindow(InventoryWindow window) {
        if (!this.workspaceHud || !this.externallyPresented() || window.kind != WindowKind.INVENTORY) return;
        if (window.workspaceKeyboardHeight < 0) {
            window.workspaceKeyboardHeight = window.height
                - (SaltsInventoryConfig.get().returnHotbarToInventory ? 0 : INVENTORY_HOTBAR_RESERVED_HEIGHT);
        }
        int slotCount = this.inventoryVirtualSlotCount();
        SlotGridLayout layout = this.storageLayout(window, slotCount);
        window.height = WorkspaceSurfaceGeometry.compactInventoryHeight(slotCount,
            layout.columns(), INVENTORY_MAX_AUTO_VISIBLE_ROWS, TOP_BAR_HEIGHT, WINDOW_CONTENT_PADDING,
            SLOT_SIZE, inventoryHotbarReservedHeight(window));
        this.clampInventoryWindowSize(window);
    }

    private void restoreWorkspaceInventoryWindows() {
        for (InventoryWindow window : this.windows) {
            if (window.workspaceKeyboardHeight < 0) continue;
            window.height = window.workspaceKeyboardHeight;
            window.workspaceKeyboardHeight = -1;
            this.clampInventoryWindowSize(window);
        }
    }

    private SlotGridLayout storageLayout(InventoryWindow window, int slotCount) {
        return SlotGridLayout.fit(window.width - WINDOW_CONTENT_PADDING * 2,
            window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2 - inventoryHotbarReservedHeight(window),
            slotCount, SCROLLBAR_RESERVED_WIDTH);
    }

    private void clampStorageScroll(InventoryWindow window) {
        if (!this.isResizableStorageWindow(window)) {
            window.scrollRow = 0;
            return;
        }

        SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
        window.scrollRow = clamp(window.scrollRow, 0, layout.maxScrollRow());
    }

    private void snapResizableWindow(InventoryWindow window) {
        if (window.apiDefinition != null) {
            DesktopWindowSize minSize = this.apiMinSize(window);
            DesktopWindowSize snapSize = this.apiSnapSize(window);
            int oldWidth = window.width;
            int oldHeight = window.height;
            int minWidth = this.minResizableWidth(window);
            int minHeight = this.minResizableHeight(window);
            int maxWidth = Math.max(minWidth, this.desktopWidth() - window.x);
            int maxHeight = Math.max(minHeight, this.desktopHeight() - window.y);
            DesktopWindowSize maxSize = this.apiMaxSize(window);
            if (maxSize != null) {
                maxWidth = Math.max(minWidth, Math.min(maxWidth, maxSize.width()));
                maxHeight = Math.max(minHeight, Math.min(maxHeight, maxSize.height()));
            }
            if (window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP) {
                maxWidth = maxSize == null ? Integer.MAX_VALUE : Math.max(minWidth, maxSize.width());
                maxHeight = maxSize == null ? Integer.MAX_VALUE : Math.max(minHeight, maxSize.height());
            }
            int targetWidth = snapSize == null ? window.width : snapSize.width();
            int targetHeight = snapSize == null ? window.height : snapSize.height();
            window.width = clamp(targetWidth, Math.max(minWidth, minSize.width()), maxWidth);
            window.height = clamp(targetHeight, Math.max(minHeight, minSize.height()), maxHeight);
            this.constrainResizedWindowIntoDesktop(window, minWidth, minHeight);
            DesktopDebug.trace(
                "client api resize snap desktop={} window={} old={}x{} new={}x{} requested={}",
                this.desktopId,
                window.debugName(),
                oldWidth,
                oldHeight,
                window.width,
                window.height,
                snapSize == null ? "none" : snapSize.width() + "x" + snapSize.height()
            );
            return;
        }

        if (!this.isResizableStorageWindow(window)) {
            return;
        }

        int slotCount = this.storageSlotCount(window);
        SlotGridLayout layout = this.storageLayout(window, slotCount);
        int columns = layout.columns();
        int visibleRows = layout.scrollable()
            ? layout.visibleRows()
            : Math.max(1, Math.min(layout.visibleRows(), layout.totalRows()));
        if (!layout.scrollable() && slotCount > 0) {
            columns = clamp(rowsForSlots(slotCount, visibleRows), 1, layout.columns());
            visibleRows = Math.max(1, rowsForSlots(slotCount, columns));
        }

        int snappedWidth = storageWindowWidth(columns, layout.scrollable());
        int snappedHeight = storageWindowHeight(window, visibleRows);
        int oldWidth = window.width;
        int oldHeight = window.height;
        int minWidth = this.minResizableWidth(window);
        window.width = clamp(snappedWidth, minWidth, Math.max(minWidth, this.desktopWidth() - window.x));
        window.height = clamp(snappedHeight, this.minResizableHeight(window), Math.max(this.minResizableHeight(window), this.desktopHeight() - window.y));
        this.clampStorageScroll(window);
        DesktopDebug.trace(
            "client resize snap desktop={} window={} old={}x{} new={}x{} columns={} rows={} scrollable={}",
            this.desktopId,
            window.debugName(),
            oldWidth,
            oldHeight,
            window.width,
            window.height,
            columns,
            visibleRows,
            layout.scrollable()
        );
    }

    private boolean canResizeWindow(InventoryWindow window) {
        return SaltsInventoryConfig.get().allowResizing
            && !this.cameraControl
            && !window.locked
            && (window.kind == WindowKind.RECIPE_BROWSER_VIEW || this.apiResizePolicy(window) == DesktopResizePolicy.FREE || this.isResizableStorageWindow(window));
    }

    private boolean isResizableStorageWindow(InventoryWindow window) {
        if (window.kind == WindowKind.INVENTORY) {
            return true;
        }

        if (window.kind != WindowKind.CONTAINER) {
            return false;
        }

        if (window.session != null && window.session.isMountSession()) {
            return false;
        }

        AbstractContainerMenu menu = window.containerMenu();
        if (menu == null) {
            return false;
        }

        DesktopResizePolicy apiResizePolicy = this.apiResizePolicy(window);
        if (apiResizePolicy != null) {
            return apiResizePolicy == DesktopResizePolicy.STORAGE_GRID;
        }

        MenuType<?> type = safeMenuType(menu);
        if (isKnownStorageMenuType(type)) {
            return true;
        }

        if (isKnownFunctionalMenuType(type)) {
            return false;
        }

        return isDenseRegularStorageGrid(window.containerSlots());
    }

    private static boolean isKnownStorageMenuType(@Nullable MenuType<?> type) {
        return type == MenuType.GENERIC_9x1
            || type == MenuType.GENERIC_9x2
            || type == MenuType.GENERIC_9x3
            || type == MenuType.GENERIC_9x4
            || type == MenuType.GENERIC_9x5
            || type == MenuType.GENERIC_9x6
            || type == MenuType.GENERIC_3x3
            || type == MenuType.SHULKER_BOX
            || type == MenuType.HOPPER;
    }

    private static boolean isKnownFunctionalMenuType(@Nullable MenuType<?> type) {
        return type == MenuType.CRAFTER_3x3
            || type == MenuType.ANVIL
            || type == MenuType.BEACON
            || type == MenuType.BLAST_FURNACE
            || type == MenuType.BREWING_STAND
            || type == MenuType.CRAFTING
            || type == MenuType.ENCHANTMENT
            || type == MenuType.FURNACE
            || type == MenuType.GRINDSTONE
            || type == MenuType.LOOM
            || type == MenuType.MERCHANT
            || type == MenuType.SMITHING
            || type == MenuType.SMOKER
            || type == MenuType.CARTOGRAPHY_TABLE
            || type == MenuType.STONECUTTER;
    }

    private static boolean isDenseRegularStorageGrid(List<Slot> slots) {
        if (slots.isEmpty()) {
            return false;
        }

        int minX = minSlotX(slots);
        int minY = minSlotY(slots);
        int maxColumn = 0;
        int maxRow = 0;
        Set<Integer> occupied = new HashSet<>();
        for (Slot slot : slots) {
            int dx = slot.x - minX;
            int dy = slot.y - minY;
            if (dx < 0 || dy < 0 || dx % SLOT_SIZE != 0 || dy % SLOT_SIZE != 0) {
                return false;
            }

            int column = dx / SLOT_SIZE;
            int row = dy / SLOT_SIZE;
            maxColumn = Math.max(maxColumn, column);
            maxRow = Math.max(maxRow, row);
            if (!occupied.add(row * 256 + column)) {
                return false;
            }
        }

        return occupied.size() == (maxColumn + 1) * (maxRow + 1);
    }

    private int minResizableWidth(InventoryWindow window) {
        if (window.kind == WindowKind.RECIPE_BROWSER_VIEW) {
            return this.recipeBrowserViewMinWidth(window.title);
        }
        if (window.apiDefinition != null) {
            int minimum = this.apiMinSize(window).width();
            return window.apiSurface.mode() == DesktopSurfaceMode.MOD_OWNED ? minimum
                : Math.max(minimum, this.minimumTitleBarWidth(window.title));
        }
        if (window.kind == WindowKind.INVENTORY && workspaceInventoryHud()) {
            return Math.max(WINDOW_CONTENT_PADDING * 2 + INVENTORY_HOTBAR_WIDTH, this.minimumTitleBarWidth(window.title));
        }
        return Math.max(WINDOW_CONTENT_PADDING * 2 + SLOT_SIZE + SCROLLBAR_RESERVED_WIDTH, this.minimumTitleBarWidth(window.title));
    }

    private int minResizableHeight(InventoryWindow window) {
        if (window.kind == WindowKind.RECIPE_BROWSER_VIEW) {
            return RECIPE_BROWSER_VIEW_MIN_HEIGHT;
        }
        if (window.apiDefinition != null) {
            return this.apiMinSize(window).height();
        }
        return this.minResizableHeight() + inventoryHotbarReservedHeight(window);
    }

    private int recipeBrowserViewMinWidth(Component title) {
        return Math.max(RECIPE_BROWSER_VIEW_MIN_WIDTH, this.minimumTitleBarWidth(title));
    }

    private int minResizableHeight() {
        return TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + SLOT_SIZE;
    }

    private static int storageWindowWidth(int columns, boolean scrollbar) {
        return WINDOW_CONTENT_PADDING * 2 + columns * SLOT_SIZE + (scrollbar ? SCROLLBAR_RESERVED_WIDTH : 0);
    }

    private static int storageWindowHeight(int rows) {
        return TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + rows * SLOT_SIZE;
    }

    private static int inventoryWindowHeight(int rows) {
        return storageWindowHeight(rows) + (workspaceInventoryHud() ? INVENTORY_HOTBAR_RESERVED_HEIGHT : 0);
    }

    private static int creativeWindowWidth() {
        return CREATIVE_CONTENT_MARGIN * 2 + CREATIVE_CONTENT_WIDTH;
    }

    private static int creativeWindowHeight() {
        int hotbarHeight = workspaceInventoryHud() ? INVENTORY_HOTBAR_RESERVED_HEIGHT : 0;
        return TOP_BAR_HEIGHT + CREATIVE_CONTENT_MARGIN * 2 + CREATIVE_CONTENT_HEIGHT + hotbarHeight;
    }

    private static int storageWindowHeight(InventoryWindow window, int rows) {
        return window.kind == WindowKind.INVENTORY ? inventoryWindowHeight(rows) : storageWindowHeight(rows);
    }

    private static int inventoryHotbarReservedHeight(InventoryWindow window) {
        return window.kind == WindowKind.INVENTORY && workspaceInventoryHud()
            ? INVENTORY_HOTBAR_RESERVED_HEIGHT
            : 0;
    }

    private int mountWindowWidth(DesktopContainerSession session, Component title) {
        int storageColumns = this.mountStorageColumns(session);
        int contentWidth = MOUNT_MODEL_X + MOUNT_MODEL_WIDTH;
        if (storageColumns > 0) {
            contentWidth = MOUNT_STORAGE_X + storageColumns * SLOT_SIZE;
        }

        return Math.max(this.minimumTitleBarWidth(title), WINDOW_CONTENT_PADDING * 2 + contentWidth);
    }

    private static int mountWindowHeight() {
        return TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + MOUNT_CONTENT_HEIGHT;
    }

    private int mountStorageColumns(DesktopContainerSession session) {
        int storageSlotCount = Math.max(0, session.containerSlots().size() - MOUNT_STORAGE_START_SLOT);
        if (storageSlotCount <= 0) {
            return 0;
        }

        int neededColumns = rowsForSlots(storageSlotCount, MOUNT_STORAGE_ROWS);
        return session.columns() > 0 ? Math.min(session.columns(), neededColumns) : neededColumns;
    }

    private int containerWindowWidth(AbstractContainerMenu menu, Component title, int slotCount, int contentWidth) {
        int titleWidth = this.minimumTitleBarWidth(this.vanillaTitleBarTitle(menu, title));
        if (menu instanceof AbstractFurnaceMenu) {
            return Math.max(titleWidth, FURNACE_CONTENT_MARGIN * 2 + FURNACE_CONTENT_WIDTH);
        }
        if (menu instanceof CraftingMenu) {
            return Math.max(titleWidth, CRAFTING_TABLE_CONTENT_MARGIN * 2 + CRAFTING_TABLE_CONTENT_WIDTH);
        }
        if (menu instanceof AnvilMenu) {
            return Math.max(titleWidth, ANVIL_CONTENT_MARGIN * 2 + ANVIL_CONTENT_WIDTH);
        }
        if (menu instanceof CrafterMenu) {
            return Math.max(titleWidth, CRAFTER_CONTENT_MARGIN * 2 + CRAFTER_CONTENT_WIDTH);
        }
        if (menu instanceof BeaconMenu) {
            return Math.max(titleWidth, BEACON_CONTENT_MARGIN * 2 + BEACON_CONTENT_WIDTH);
        }
        if (menu instanceof BrewingStandMenu) {
            return Math.max(titleWidth, BREWING_CONTENT_MARGIN * 2 + BREWING_CONTENT_WIDTH);
        }
        if (menu instanceof CartographyTableMenu) {
            return Math.max(titleWidth, CARTOGRAPHY_CONTENT_MARGIN * 2 + CARTOGRAPHY_CONTENT_WIDTH);
        }
        if (menu instanceof SmithingMenu) {
            return Math.max(titleWidth, SMITHING_CONTENT_MARGIN * 2 + SMITHING_CONTENT_WIDTH);
        }
        if (menu instanceof GrindstoneMenu) {
            return Math.max(titleWidth, GRINDSTONE_CONTENT_MARGIN * 2 + GRINDSTONE_CONTENT_WIDTH);
        }
        if (menu instanceof StonecutterMenu) {
            return Math.max(titleWidth, STONECUTTER_CONTENT_MARGIN * 2 + STONECUTTER_CONTENT_WIDTH);
        }
        if (menu instanceof LoomMenu) {
            return Math.max(titleWidth, LOOM_CONTENT_MARGIN * 2 + LOOM_CONTENT_WIDTH);
        }
        if (menu instanceof EnchantmentMenu) {
            return Math.max(titleWidth, ENCHANTMENT_CONTENT_MARGIN * 2 + ENCHANTMENT_CONTENT_WIDTH);
        }
        if (menu instanceof DesktopMerchantAccess) {
            return Math.max(titleWidth, MERCHANT_CONTENT_MARGIN * 2 + MERCHANT_CONTENT_WIDTH);
        }
        StorageGridSize defaultGrid = defaultStorageGridSize(safeMenuType(menu), slotCount);
        if (defaultGrid != null) {
            return Math.max(this.minimumTitleBarWidth(title), storageWindowWidth(defaultGrid.columns(), false));
        }

        return Math.max(Math.max(MIN_CONTAINER_WIDTH, titleWidth), WINDOW_CONTENT_PADDING * 2 + contentWidth);
    }

    private static int containerWindowHeight(AbstractContainerMenu menu, int slotCount, int contentHeight) {
        if (menu instanceof AbstractFurnaceMenu) {
            return TOP_BAR_HEIGHT + FURNACE_CONTENT_MARGIN * 2 + FURNACE_CONTENT_HEIGHT;
        }
        if (menu instanceof CraftingMenu) {
            return TOP_BAR_HEIGHT + CRAFTING_TABLE_CONTENT_MARGIN * 2 + CRAFTING_TABLE_CONTENT_HEIGHT;
        }
        if (menu instanceof AnvilMenu) {
            return TOP_BAR_HEIGHT + ANVIL_CONTENT_MARGIN * 2 + ANVIL_CONTENT_HEIGHT;
        }
        if (menu instanceof CrafterMenu) {
            return TOP_BAR_HEIGHT + CRAFTER_CONTENT_MARGIN * 2 + CRAFTER_CONTENT_HEIGHT;
        }
        if (menu instanceof BeaconMenu) {
            return TOP_BAR_HEIGHT + BEACON_CONTENT_MARGIN * 2 + BEACON_CONTENT_HEIGHT;
        }
        if (menu instanceof BrewingStandMenu) {
            return TOP_BAR_HEIGHT + BREWING_CONTENT_MARGIN * 2 + BREWING_CONTENT_HEIGHT;
        }
        if (menu instanceof CartographyTableMenu) {
            return TOP_BAR_HEIGHT + CARTOGRAPHY_CONTENT_MARGIN * 2 + CARTOGRAPHY_CONTENT_HEIGHT;
        }
        if (menu instanceof SmithingMenu) {
            return TOP_BAR_HEIGHT + SMITHING_CONTENT_MARGIN * 2 + SMITHING_CONTENT_HEIGHT;
        }
        if (menu instanceof GrindstoneMenu) {
            return TOP_BAR_HEIGHT + GRINDSTONE_CONTENT_MARGIN * 2 + GRINDSTONE_CONTENT_HEIGHT;
        }
        if (menu instanceof StonecutterMenu) {
            return TOP_BAR_HEIGHT + STONECUTTER_CONTENT_MARGIN * 2 + STONECUTTER_CONTENT_HEIGHT;
        }
        if (menu instanceof LoomMenu) {
            return TOP_BAR_HEIGHT + LOOM_CONTENT_MARGIN * 2 + LOOM_CONTENT_HEIGHT;
        }
        if (menu instanceof EnchantmentMenu) {
            return TOP_BAR_HEIGHT + ENCHANTMENT_CONTENT_MARGIN * 2 + ENCHANTMENT_CONTENT_HEIGHT;
        }
        if (menu instanceof DesktopMerchantAccess) {
            return TOP_BAR_HEIGHT + MERCHANT_CONTENT_MARGIN * 2 + MERCHANT_CONTENT_HEIGHT + MERCHANT_BOTTOM_PADDING;
        }
        StorageGridSize defaultGrid = defaultStorageGridSize(safeMenuType(menu), slotCount);
        if (defaultGrid != null) {
            return storageWindowHeight(defaultGrid.rows());
        }

        int effectiveContentHeight = contentHeight;
        return Math.max(MIN_CONTAINER_HEIGHT, TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + effectiveContentHeight);
    }

    private static @Nullable StorageGridSize defaultStorageGridSize(@Nullable MenuType<?> type, int slotCount) {
        if (type == MenuType.GENERIC_3x3) {
            return new StorageGridSize(3, 3);
        }

        if (type == MenuType.HOPPER) {
            return new StorageGridSize(Math.max(1, slotCount), 1);
        }

        if (type == MenuType.GENERIC_9x1) {
            return new StorageGridSize(9, 1);
        }
        if (type == MenuType.GENERIC_9x2) {
            return new StorageGridSize(9, 2);
        }
        if (type == MenuType.GENERIC_9x3 || type == MenuType.SHULKER_BOX) {
            return new StorageGridSize(9, 3);
        }
        if (type == MenuType.GENERIC_9x4) {
            return new StorageGridSize(9, 4);
        }
        if (type == MenuType.GENERIC_9x5) {
            return new StorageGridSize(9, 5);
        }
        if (type == MenuType.GENERIC_9x6) {
            return new StorageGridSize(9, 6);
        }

        return null;
    }

    private int minimumTitleBarWidth(Component title) {
        return TITLE_LEFT_PADDING + this.font.width(minimumTitleText(title)) + TITLE_TO_CONTROLS_GAP + controlsWidth(COMPACT_TITLE_CONTROLS);
    }

    private static String minimumTitleText(Component title) {
        return minimumTitleText(title.getString());
    }

    private static String minimumTitleText(String title) {
        return title.isEmpty() ? "..." : title.substring(0, 1) + "...";
    }

    private static int controlsWidth(List<WindowControl> controls) {
        return controls.size() * CONTROL_SIZE + controls.size() * CONTROL_GAP + CONTROL_RIGHT_EXTRA_INSET;
    }

    private boolean canSortWindow(InventoryWindow window) {
        return this.canSortWindow(window, true);
    }

    private boolean canSortWindow(InventoryWindow window, boolean synchronizeCreativeState) {
        if (!DesktopContainerClient.canSortWindows() || window.persistentHidden) return false;
        if (window.kind == WindowKind.INVENTORY) return true;
        if (window.kind == WindowKind.CREATIVE) {
            CreativeModeTab tab = this.selectedCreativeTab(window, synchronizeCreativeState);
            return tab != null && this.isCreativeInventoryTab(tab);
        }
        AbstractContainerMenu menu = window.containerMenu();
        return window.kind == WindowKind.CONTAINER && window.session != null && menu != null
            && DesktopSortSlots.isSource(menu);
    }

    private List<WindowControl> sortControls(InventoryWindow window, List<WindowControl> controls) {
        List<WindowControl> result = new ArrayList<>(controls);
        int index = 0;
        if (this.canSortWindow(window)) result.add(index++, WindowControl.SORT_WINDOWS);
        if (this.canSortInventoryWindow(window)) result.add(index, WindowControl.SORT_INVENTORY);
        return List.copyOf(result);
    }

    private boolean canSortInventoryWindow(InventoryWindow window) {
        if (!DesktopContainerClient.canSortInventory() || window.persistentHidden) return false;
        if (window.kind == WindowKind.INVENTORY) return true;
        if (window.kind == WindowKind.CREATIVE) {
            CreativeModeTab tab = this.selectedCreativeTab(window, false);
            return tab != null && this.isCreativeInventoryTab(tab);
        }
        return window.kind == WindowKind.CONTAINER && window.session != null && window.containerMenu() != null
            && DesktopSortSlots.isStorage(window.containerMenu());
    }

    private void sortInsideWindow(InventoryWindow window) {
        if (!this.canSortInventoryWindow(window) || !this.sharedCarried.isEmpty()) return;
        int id = window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CREATIVE
            ? DesktopPackets.PLAYER_MENU_SESSION : window.session.sessionId();
        DesktopContainerClient.sortInventory(id);
    }

    private void sortIntoOpenWindows(InventoryWindow source) {
        this.sortIntoOpenWindows(source, this.isShiftHeld());
    }

    private boolean sortIntoOpenWindows(InventoryWindow source, boolean force) {
        if (!this.canSortWindow(source) || !this.sharedCarried.isEmpty()) return false;
        int sourceId = source.kind == WindowKind.INVENTORY || source.kind == WindowKind.CREATIVE
            ? DesktopPackets.PLAYER_MENU_SESSION : source.session.sessionId();
        List<Integer> destinations = new ArrayList<>();
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window == source || window.kind != WindowKind.CONTAINER || window.session == null
                || !this.sessions.contains(window.session) || window.persistentHidden || window.companionHidden) continue;
            AbstractContainerMenu menu = window.containerMenu();
            if (menu != null && DesktopSortSlots.isStorage(menu))
                destinations.add(window.session.sessionId());
        }
        // Session IDs are assigned on opening, independently of window stacking/focus order.
        destinations.sort(Integer::compareTo);
        InventoryWindow focused = this.focusedWindow();
        int focusedId = focused != null && focused.session != null ? focused.session.sessionId() : -1;
        return DesktopContainerClient.sortWindows(sourceId, destinations, focusedId, force);
    }

    private List<WindowControl> fullTitleControls() {
        return FULL_TITLE_CONTROLS;
    }

    private List<WindowControl> popupControls(InventoryWindow window) {
        List<WindowControl> controls = POPUP_CONTROLS;
        return this.sortControls(window, controls).stream().filter(control -> this.apiControlAllowed(window, control)).toList();
    }

    private static int rowsForSlots(int slotCount, int columns) {
        if (slotCount <= 0) {
            return 0;
        }

        return (slotCount + Math.max(1, columns) - 1) / Math.max(1, columns);
    }

    private int clampedWindowX(int preferredX, int windowWidth) {
        return clamp(preferredX, 8, Math.max(8, this.desktopWidth() - windowWidth - 8));
    }

    private int clampedWindowY(int preferredY, int windowHeight) {
        return clamp(preferredY, 8, Math.max(8, this.desktopHeight() - windowHeight - 8));
    }

    private int desktopWidth() {
        if (this.width > 0) {
            return this.width;
        }

        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    private int desktopHeight() {
        if (this.height > 0) {
            return this.height;
        }

        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    private void placeWindow(InventoryWindow window, WindowPlacement placement) {
        this.forceFixedWindowSize(window);
        this.clampInitialWindowSize(window);
        WindowBounds footprint = this.internalWindowPlacementFootprint(window);
        int placementWidth = footprint == null ? window.width : footprint.width();
        int placementHeight = footprint == null ? window.height : footprint.height();
        WindowPosition position = switch (placement) {
            case TOP_LEFT -> this.topLeftWindowPosition(placementWidth, placementHeight);
            case TOP_RIGHT -> this.topRightWindowPosition(placementWidth, placementHeight);
            case CENTER -> this.centeredWindowPosition(placementWidth, placementHeight);
            case BOTTOM_LEFT -> this.bottomLeftWindowPosition(placementWidth, placementHeight);
            case CONTAINER -> this.containerWindowPosition(placementWidth, placementHeight);
        };
        window.x = position.x() - (footprint == null ? 0 : footprint.x());
        window.y = position.y() - (footprint == null ? 0 : footprint.y());
        if (footprint != null || window.kind == WindowKind.JEI || window.kind == WindowKind.CREATIVE) {
            this.clampWindowIntoDesktop(window);
        }
        DesktopDebug.trace("client window placed desktop={} window={} placement={} x={} y={} size={}x{}", this.desktopId, window.debugName(), placement, window.x, window.y, window.width, window.height);
    }

    private @Nullable WindowBounds internalWindowPlacementFootprint(InventoryWindow window) {
        List<DesktopWindowRegion> regions = this.apiExternalRegions(window);
        if (regions.isEmpty()) {
            return null;
        }

        int x = 0;
        int y = 0;
        int right = window.width;
        int bottom = window.height;
        boolean external = false;
        for (DesktopWindowRegion region : regions) {
            if (region == null
                || !region.constrainsWindow()
                || region.width() <= 0
                || region.height() <= 0) {
                continue;
            }
            external = true;
            x = Math.min(x, region.x());
            y = Math.min(y, region.y());
            right = Math.max(right, region.x() + region.width());
            bottom = Math.max(bottom, region.y() + region.height());
        }
        return external ? WindowBounds.fromEdges(x, y, right, bottom) : null;
    }

    private void resetWindowGeometry(InventoryWindow window) {
        if (!DesktopClientApi.allowsGeometryReset(window.apiInstanceId)) return;
        DesktopWindowSize defaultSize = this.defaultWindowSize(window);
        int oldX = window.x;
        int oldY = window.y;
        int oldWidth = window.width;
        int oldHeight = window.height;
        window.width = defaultSize.width();
        window.height = defaultSize.height();
        window.scrollRow = 0;
        this.placeWindow(window, this.defaultPlacement(window));
        this.clampStorageScroll(window);
        this.apiMoved(window);
        this.apiResized(window);
        DesktopDebug.trace(
            "client window geometry reset desktop={} window={} old={}x{}@{},{} new={}x{}@{},{}",
            this.desktopId,
            window.debugName(),
            oldWidth,
            oldHeight,
            oldX,
            oldY,
            window.width,
            window.height,
            window.x,
            window.y
        );
    }

    private WindowPlacement defaultPlacement(InventoryWindow window) {
        return switch (window.kind) {
            case INVENTORY, CREATIVE, CLIENT_API, RECIPE_BROWSER_VIEW, INSTRUCTIONS -> WindowPlacement.CENTER;
            case CHARACTER -> WindowPlacement.BOTTOM_LEFT;
            case JEI -> WindowPlacement.TOP_RIGHT;
            case CONTAINER -> WindowPlacement.CONTAINER;
        };
    }

    private DesktopWindowSize defaultWindowSize(InventoryWindow window) {
        return switch (window.kind) {
            case INVENTORY -> {
                int slotCount = this.inventoryVirtualSlotCount();
                int totalRows = rowsForSlots(slotCount, INVENTORY_DEFAULT_COLUMNS);
                int visibleRows = Math.max(INVENTORY_DEFAULT_VISIBLE_ROWS, Math.min(INVENTORY_MAX_AUTO_VISIBLE_ROWS, Math.max(1, totalRows)));
                yield DesktopWindowSize.of(storageWindowWidth(INVENTORY_DEFAULT_COLUMNS, totalRows > visibleRows), inventoryWindowHeight(visibleRows));
            }
            case CREATIVE -> DesktopWindowSize.of(creativeWindowWidth(), creativeWindowHeight());
            case CHARACTER -> DesktopWindowSize.of(CHARACTER_WINDOW_WIDTH, CHARACTER_WINDOW_HEIGHT);
            case JEI -> this.jeiTargetWindowSize(window);
            case RECIPE_BROWSER_VIEW -> DesktopWindowSize.of(
                clamp(RECIPE_BROWSER_VIEW_DEFAULT_WIDTH, this.minResizableWidth(window), Math.max(this.minResizableWidth(window), this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2)),
                clamp(RECIPE_BROWSER_VIEW_DEFAULT_HEIGHT, this.minResizableHeight(window), Math.max(this.minResizableHeight(window), this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2))
            );
            case INSTRUCTIONS -> DesktopWindowSize.of(INSTRUCTIONS_WINDOW_WIDTH, this.instructionsWindowHeight());
            case CLIENT_API -> DesktopWindowSize.of(window.width, window.height);
            case CONTAINER -> this.defaultContainerWindowSize(window);
        };
    }

    private DesktopWindowSize defaultContainerWindowSize(InventoryWindow window) {
        AbstractContainerMenu menu = window.containerMenu();
        if (menu == null) {
            return DesktopWindowSize.of(window.width, window.height);
        }
        if (window.session != null && window.session.isMountSession()) {
            return DesktopWindowSize.of(this.mountWindowWidth(window.session, window.title), mountWindowHeight());
        }

        List<Slot> slots = window.containerSlots();
        int contentWidth;
        int contentHeight;
        int sessionId;
        String sourceKey;
        if (window.session != null) {
            contentWidth = window.session.contentWidth();
            contentHeight = window.session.contentHeight();
            sessionId = window.session.sessionId();
            sourceKey = window.session.sourceKey();
        } else {
            int minX = minSlotX(slots);
            int minY = minSlotY(slots);
            contentWidth = containerContentWidth(slots, minX);
            contentHeight = containerContentHeight(slots, minY);
            sessionId = LEGACY_MENU_SESSION;
            sourceKey = "";
        }

        int defaultWidth = this.containerWindowWidth(menu, window.title, slots.size(), contentWidth);
        int defaultHeight = containerWindowHeight(menu, slots.size(), contentHeight);
        DesktopWindowSetupContext<?> setup = this.apiSetupContext(menu, window.title, slots, contentWidth, contentHeight, defaultWidth, defaultHeight, sessionId, sourceKey);
        return this.apiDefaultSize(window.apiDefinition, setup, defaultWidth, defaultHeight);
    }

    private void placeOrRestoreWindow(InventoryWindow window, WindowPlacement placement) {
        DesktopWindowStateStore.WindowState state = this.loadWindowState(window);
        if (state == null) {
            this.placeWindow(window, placement);

            return;
        }

        window.locked = state.locked;
        window.pinMode = this.effectivePinMode(state.pinMode());
        this.apiLoadLocalState(window, state.localState(net.minecraft.nbt.TagParser::parseTag));
        if (state.width > 0 && state.height > 0) {
            window.width = state.width;
            window.height = state.height;
        }
        this.forceFixedWindowSize(window);

        this.clampInitialWindowSize(window);
        // Saved generic storage sizes must still fit whole cells, without stranded blank strips.
        if (window.apiDefinition == null && this.isResizableStorageWindow(window)) this.snapResizableWindow(window);
        if (window.pinMode == PinMode.UNPINNED && window.kind != WindowKind.JEI) {
            this.placeWindow(window, placement);
        } else {
            window.x = state.x;
            window.y = state.y;
            this.clampWindowIntoDesktop(window);
            DesktopDebug.trace(
                "client window restored desktop={} window={} pin={} x={} y={} size={}x{}",
                this.desktopId,
                window.debugName(),
                window.pinMode,
                window.x,
                window.y,
                window.width,
                window.height
            );
        }

    }

    private DesktopWindowStateStore.WindowState loadWindowState(InventoryWindow window) {
        String key = window.stateKey();
        if (key == null) {
            return null;
        }

        var saved = DesktopWindowStateStore.client().load(this.stateWorldKey, key).orElse(null);
        if (saved != null) return saved;
        String legacyKey = window.genericLegacyStateKey();
        if (legacyKey == null) return null;
        var legacy = DesktopWindowStateStore.client().load(this.stateWorldKey, legacyKey).orElse(null);
        if (legacy == null) return null;
        // Old source-only entries may belong to a different block/menu at the same position.
        // Carry over placement/pins, but let this menu choose its own initial grid dimensions.
        var migrated = new DesktopWindowStateStore.WindowState(legacy.x, legacy.y, 0, 0, legacy.locked, legacy.pinMode());
        migrated.localState = legacy.localState;
        return migrated;
    }

    private void saveWindowState(InventoryWindow window) {
        String key = window.stateKey();
        if (key == null) return;

        int rememberedHeight = window.workspaceKeyboardHeight >= 0
            ? window.workspaceKeyboardHeight
            : window.height;
        DesktopWindowStateStore.WindowState state = new DesktopWindowStateStore.WindowState(window.x, window.y, window.width, rememberedHeight, window.locked, window.pinMode);
        state.localState(this.apiSaveLocalState(window));
        DesktopWindowStateStore.client().save(this.stateWorldKey, key, state);
        DesktopDebug.trace(
            "client window state save desktop={} key={} window={} pin={} locked={} x={} y={} size={}x{}",
            this.desktopId,
            key,
            window.debugName(),
            window.pinMode,
            window.locked,
            window.x,
            window.y,
            window.width,
            window.height
        );
    }



    private PinMode effectivePinMode(PinMode pinMode) {

        return pinMode;
    }

    private @Nullable InventoryWindow attachmentOwner(InventoryWindow child) {
        if (child.apiAttachment == null) return null;
        return this.windows.stream().filter(w -> w.apiInstanceId.equals(child.apiAttachment.owner()) && w != child)
            .findFirst().orElse(null);
    }

    private @Nullable InventoryWindow attachedChild(InventoryWindow owner) {
        return this.windows.stream().filter(w -> w.apiAttachment != null && !w.apiDisposed
            && w.apiAttachment.owner().equals(owner.apiInstanceId)).findFirst().orElse(null);
    }

    private void fitAttachedWindow(InventoryWindow owner, InventoryWindow child) {
        var dock = child.apiAttachment;
        if (dock == null) return;
        int tabs = 0;
        DesktopWindowContext<AbstractContainerMenu, Void> ownerContext = this.apiContext(owner, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
        for (var attachment : this.builtinAttachments(owner)) {
            for (var reserve : attachment.placementBounds(ownerContext)) tabs = Math.max(tabs, -reserve.y());
            for (var region : attachment.regions(ownerContext)) if (region.constrainsWindow()) tabs = Math.max(tabs, -region.y());
        }
        var fitted = AttachedWindowLayout.above(owner.x, owner.y, owner.width, owner.height,
            dock.preferredHeight(), dock.topProtrusion(), dock.gap() + tabs, this.desktopWidth(), this.desktopHeight());
        owner.x = fitted.ownerX(); owner.y = fitted.ownerY();
        child.x = fitted.childX(); child.y = fitted.childY();
        child.width = fitted.width(); child.height = fitted.childHeight();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void refreshAttachedWindows() {
        for (var child : List.copyOf(this.windows)) {
            if (child.apiDisposed || child.apiDefinition == null) continue;
            DesktopWindowAttachment dock;
            try { dock = ((DesktopWindowDefinition) child.apiDefinition).attachment(
                this.apiContext(child, null, Integer.MIN_VALUE, Integer.MIN_VALUE)); }
            catch (RuntimeException failure) {
                DesktopDebug.warn("Attached layout failed: {}", failure.toString()); continue;
            }
            child.apiAttachment = dock;
            if (dock == null) continue;
            InventoryWindow owner = this.attachmentOwner(child);
            if (owner == null || owner.apiDisposed || owner.persistentHidden || owner.companionHidden
                || owner.builtinAttachments.stream().anyMatch(DesktopBuiltinAttachment::isolatesContent)
                || owner.apiAttachment != null || this.attachedChild(owner) != child) {
                this.closeWindow(child, "attachment-owner-unavailable", true); continue;
            }
            this.fitAttachedWindow(owner, child);
            this.commitApiSurface(child);
        }
    }

    private void clampWindowIntoDesktop(InventoryWindow window) {
        this.clampWindowIntoDesktop(window, 0);
    }

    private void clampWindowIntoDesktop(InventoryWindow window, int placementMargin) {
        InventoryWindow owner = this.attachmentOwner(window);
        if (owner != null) { this.fitAttachedWindow(owner, window); return; }
        InventoryWindow child = this.attachedChild(window);
        if (child != null) { this.fitAttachedWindow(window, child); return; }
        window.x = clamp(window.x, placementMargin, Math.max(placementMargin, this.desktopWidth() - window.width - placementMargin));
        window.y = clamp(window.y, placementMargin, Math.max(placementMargin, this.desktopHeight() - window.height - placementMargin));
        WindowBounds bounds = this.visibleWindowBounds(window);
        int minX = placementMargin;
        int minY = placementMargin;
        int maxRight = this.desktopWidth() - placementMargin;
        int maxBottom = this.desktopHeight() - placementMargin;
        boolean preserveInternalBase = this.hasInternalExternalRegions(window)
            || window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP;
        if (preserveInternalBase && bounds.width() > Math.max(0, maxRight - minX)) {
            window.x = clamp(window.x, minX, Math.max(minX, maxRight - window.width));
            bounds = this.visibleWindowBounds(window);
        } else {
            if (bounds.x() < minX) {
                window.x += minX - bounds.x();
                bounds = this.visibleWindowBounds(window);
            }
            if (bounds.right() > maxRight) {
                window.x -= bounds.right() - maxRight;
                bounds = this.visibleWindowBounds(window);
            }
        }
        if (preserveInternalBase && bounds.height() > Math.max(0, maxBottom - minY)) {
            int visibleHeight = window.height;
            window.y = clamp(window.y, minY, Math.max(minY, maxBottom - visibleHeight));
        } else {
            if (bounds.y() < minY) {
                window.y += minY - bounds.y();
                bounds = this.visibleWindowBounds(window);
            }
            if (bounds.bottom() > maxBottom) {
                window.y -= bounds.bottom() - maxBottom;
            }
        }
    }

    private void forceFixedWindowSize(InventoryWindow window) {
        if (window.kind == WindowKind.CREATIVE) {
            window.width = creativeWindowWidth();
            window.height = creativeWindowHeight();
        } else if (window.kind == WindowKind.CHARACTER) {
            var size = this.builtinAttachments(window).stream().map(DesktopBuiltinAttachment::windowSize)
                .flatMap(java.util.Optional::stream).findFirst()
                .orElse(DesktopWindowSize.of(CHARACTER_WINDOW_WIDTH, CHARACTER_WINDOW_HEIGHT));
            window.width = size.width();
            window.height = size.height();
        } else if (window.kind == WindowKind.JEI) {
            DesktopWindowSize size = this.jeiTargetWindowSize(window);
            window.width = size.width();
            window.height = size.height();
        } else if (window.kind == WindowKind.INSTRUCTIONS) {
            window.width = INSTRUCTIONS_WINDOW_WIDTH;
            window.height = this.instructionsWindowHeight();
        } else if (window.session != null && window.session.isMountSession()) {
            window.width = this.mountWindowWidth(window.session, window.title);
            window.height = mountWindowHeight();
        } else if (window.kind == WindowKind.CONTAINER && !this.isResizableStorageWindow(window)) {
            DesktopWindowSize fixedSize = this.defaultContainerWindowSize(window);
            window.width = fixedSize.width();
            window.height = fixedSize.height();
        }
    }

    private void clampInitialWindowSize(InventoryWindow window) {
        if (window.apiDefinition != null) {
            DesktopWindowSize size = this.boundedApiSize(window, DesktopWindowSize.of(window.width, window.height));
            window.width = size.width(); window.height = size.height();
            if (window.apiSurface.viewportPolicy() == DesktopViewportPolicy.CLAMP) {
                window.width = Math.min(window.width, Math.max(1, this.desktopWidth()));
                window.height = Math.min(window.height, Math.max(1, this.desktopHeight()));
            }
            return;
        }

        if (!this.isResizableStorageWindow(window)) {
            return;
        }

        int maxWidth = Math.max(SLOT_SIZE + WINDOW_CONTENT_PADDING * 2, this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2);
        int maxHeight = Math.max(TOP_BAR_HEIGHT + SLOT_SIZE + WINDOW_CONTENT_PADDING * 2, this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2);
        int minWidth = Math.min(this.minResizableWidth(window), maxWidth);
        int minHeight = Math.min(this.minResizableHeight(window), maxHeight);
        window.width = clamp(window.width, minWidth, maxWidth);
        window.height = clamp(window.height, minHeight, maxHeight);
        this.clampStorageScroll(window);
    }

    private WindowPosition centeredWindowPosition(int windowWidth, int windowHeight) {
        return new WindowPosition(
            this.clampedWindowX((this.desktopWidth() - windowWidth) / 2, windowWidth),
            this.clampedWindowY((this.desktopHeight() - windowHeight) / 2, windowHeight)
        );
    }

    private WindowPosition topLeftWindowPosition(int windowWidth, int windowHeight) {
        return new WindowPosition(
            this.clampedWindowX(8, windowWidth),
            this.clampedWindowY(8, windowHeight)
        );
    }

    private WindowPosition topRightWindowPosition(int windowWidth, int windowHeight) {
        return new WindowPosition(
            this.clampedWindowX(this.desktopWidth() - windowWidth - WINDOW_PLACEMENT_MARGIN, windowWidth),
            this.clampedWindowY(WINDOW_PLACEMENT_MARGIN, windowHeight)
        );
    }

    private WindowPosition bottomLeftWindowPosition(int windowWidth, int windowHeight) {
        return new WindowPosition(
            this.clampedWindowX(WINDOW_PLACEMENT_MARGIN, windowWidth),
            this.clampedWindowY(this.desktopHeight() - windowHeight - WINDOW_PLACEMENT_MARGIN, windowHeight)
        );
    }

    private WindowPosition containerWindowPosition(int windowWidth, int windowHeight) {
        return switch (SaltsInventoryConfig.get().windowOpeningStyle()) {
            case TOP_OUTSIDE -> this.topOutsideContainerWindowPosition(windowWidth, windowHeight);
            case AROUND_INVENTORY -> this.anchoredContainerWindowPosition(windowWidth, windowHeight, false);
            case VINTAGE_STORY -> this.anchoredContainerWindowPosition(windowWidth, windowHeight, true);
        };
    }

    private WindowPosition topOutsideContainerWindowPosition(int windowWidth, int windowHeight) {
        List<WindowPosition> candidates = new ArrayList<>();
        int topY = WINDOW_PLACEMENT_MARGIN;
        int centerX = (this.desktopWidth() - windowWidth) / 2;
        int rightX = this.desktopWidth() - windowWidth - WINDOW_PLACEMENT_MARGIN;
        int leftX = WINDOW_PLACEMENT_MARGIN;

        this.addPlacementCandidate(candidates, centerX, topY);

        List<Integer> rightYs = this.stackedColumnYs(rightX, windowWidth, windowHeight);
        List<Integer> leftYs = this.stackedColumnYs(leftX, windowWidth, windowHeight);
        if (!rightYs.isEmpty()) {
            this.addPlacementCandidate(candidates, rightX, rightYs.get(0));
        }
        if (!leftYs.isEmpty()) {
            this.addPlacementCandidate(candidates, leftX, leftYs.get(0));
        }

        int stackCount = Math.max(rightYs.size(), leftYs.size());
        for (int i = 1; i < stackCount; i++) {
            if (i < rightYs.size()) {
                this.addPlacementCandidate(candidates, rightX, rightYs.get(i));
            }
            if (i < leftYs.size()) {
                this.addPlacementCandidate(candidates, leftX, leftYs.get(i));
            }
        }

        for (WindowPosition candidate : candidates) {
            if (this.canPlaceWindowAt(candidate.x(), candidate.y(), windowWidth, windowHeight)) {
                return candidate;
            }
        }
        WindowKind inventoryKind = this.activeInventoryPlacementKind();

        WindowPosition free = this.findFreeWindowPosition(windowWidth, windowHeight);
        if (free != null) {
            return free;
        }

        int cascade = this.windows.size() % 8 * WINDOW_CASCADE_OFFSET;
        return new WindowPosition(
            this.clampedWindowX(centerX + cascade, windowWidth),
            this.clampedWindowY(topY + cascade, windowHeight)
        );
    }

    private WindowPosition anchoredContainerWindowPosition(int windowWidth, int windowHeight, boolean vintageStory) {
        WindowBounds anchor = this.inventoryPlacementAnchor(this.activeInventoryPlacementKind());
        List<WindowPosition> candidates = new ArrayList<>();
        if (vintageStory) {
            this.addVintageStoryPlacementCandidates(candidates, anchor, windowWidth, windowHeight);
        } else {
            this.addAroundInventoryPlacementCandidates(candidates, anchor, windowWidth, windowHeight);
        }

        for (WindowPosition candidate : candidates) {
            if (this.canPlaceWindowAt(candidate.x(), candidate.y(), windowWidth, windowHeight, anchor)) {
                return candidate;
            }
        }

        WindowPosition nearest = this.findNearestFreeWindowPosition(windowWidth, windowHeight, anchor);
        if (nearest != null) {
            return nearest;
        }

        return this.topOutsideContainerWindowPosition(windowWidth, windowHeight);
    }

    private void addAroundInventoryPlacementCandidates(List<WindowPosition> candidates, WindowBounds anchor, int windowWidth, int windowHeight) {
        int centeredX = anchor.x() + (anchor.width() - windowWidth) / 2;
        int centeredY = anchor.y() + (anchor.height() - windowHeight) / 2;
        int rightX = anchor.right() + WINDOW_PLACEMENT_GAP;
        int leftX = anchor.x() - windowWidth - WINDOW_PLACEMENT_GAP;
        int topY = anchor.y() - windowHeight - WINDOW_PLACEMENT_GAP;
        int bottomY = anchor.bottom() + WINDOW_PLACEMENT_GAP;

        this.addPlacementCandidate(candidates, centeredX, topY);
        this.addPlacementCandidate(candidates, rightX, centeredY);
        this.addPlacementCandidate(candidates, leftX, centeredY);
        this.addPlacementCandidate(candidates, rightX, topY);
        this.addPlacementCandidate(candidates, leftX, topY);
        this.addPlacementCandidate(candidates, rightX, bottomY);
        this.addPlacementCandidate(candidates, leftX, bottomY);
    }

    private void addVintageStoryPlacementCandidates(List<WindowPosition> candidates, WindowBounds anchor, int windowWidth, int windowHeight) {
        int rightX = anchor.right() + WINDOW_PLACEMENT_GAP;
        int leftX = anchor.x() - windowWidth - WINDOW_PLACEMENT_GAP;
        int middleY = anchor.y() + (anchor.height() - windowHeight) / 2;
        int topY = anchor.y();
        int bottomY = anchor.bottom() - windowHeight;

        this.addPlacementCandidate(candidates, rightX, middleY);
        this.addPlacementCandidate(candidates, rightX, topY);
        this.addPlacementCandidate(candidates, rightX, bottomY);
        this.addPlacementCandidate(candidates, leftX, middleY);
        this.addPlacementCandidate(candidates, leftX, topY);
        this.addPlacementCandidate(candidates, leftX, bottomY);
    }

    private WindowBounds inventoryPlacementAnchor(WindowKind inventoryKind) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == inventoryKind && !window.persistentHidden && !window.companionHidden) {
                return this.visibleWindowBounds(window);
            }
        }

        DesktopWindowSize defaultSize = this.defaultInventoryPlacementAnchorSize(inventoryKind);
        DesktopWindowStateStore.WindowState state = DesktopWindowStateStore.client().load(this.stateWorldKey, this.inventoryPlacementStateKey(inventoryKind))
            .orElse(null);
        if (state != null && state.pinMode() != PinMode.UNPINNED) {
            int width = inventoryKind == WindowKind.CREATIVE ? defaultSize.width() : state.width > 0 ? state.width : defaultSize.width();
            int height = inventoryKind == WindowKind.CREATIVE ? defaultSize.height() : state.height > 0 ? state.height : defaultSize.height();
            WindowPosition position = this.clampedInventoryPlacementAnchorPosition(inventoryKind, state.x, state.y, width, height);
            return this.inventoryPlacementAnchorBounds(inventoryKind, position.x(), position.y(), width, height);
        }

        WindowPosition position = this.centeredWindowPosition(defaultSize.width(), defaultSize.height());
        return this.inventoryPlacementAnchorBounds(inventoryKind, position.x(), position.y(), defaultSize.width(), defaultSize.height());
    }

    private WindowKind activeInventoryPlacementKind() {
        return isCreativePlayer(this.minecraftInstance()) ? WindowKind.CREATIVE : WindowKind.INVENTORY;
    }

    private DesktopWindowSize defaultInventoryPlacementAnchorSize(WindowKind inventoryKind) {
        if (inventoryKind == WindowKind.CREATIVE) {
            return DesktopWindowSize.of(creativeWindowWidth(), creativeWindowHeight());
        }

        int inventorySlotCount = this.inventoryVirtualSlotCount();
        int totalRows = rowsForSlots(inventorySlotCount, INVENTORY_DEFAULT_COLUMNS);
        int visibleRows = Math.max(INVENTORY_DEFAULT_VISIBLE_ROWS, Math.min(INVENTORY_MAX_AUTO_VISIBLE_ROWS, Math.max(1, totalRows)));
        boolean scrollbar = totalRows > visibleRows;
        return DesktopWindowSize.of(
            Math.max(this.minimumTitleBarWidth(Component.literal("Inventory")), storageWindowWidth(INVENTORY_DEFAULT_COLUMNS, scrollbar)),
            inventoryWindowHeight(visibleRows)
        );
    }

    private String inventoryPlacementStateKey(WindowKind inventoryKind) {
        return inventoryKind == WindowKind.CREATIVE ? "local:creative" : "local:inventory";
    }

    private WindowPosition clampedInventoryPlacementAnchorPosition(WindowKind inventoryKind, int preferredX, int preferredY, int width, int height) {
        int x = this.clampedWindowX(preferredX, width);
        int y = this.clampedWindowY(preferredY, height);
        WindowBounds bounds = this.inventoryPlacementAnchorBounds(inventoryKind, x, y, width, height);
        int minX = WINDOW_PLACEMENT_MARGIN;
        int minY = WINDOW_PLACEMENT_MARGIN;
        int maxRight = this.desktopWidth() - WINDOW_PLACEMENT_MARGIN;
        int maxBottom = this.desktopHeight() - WINDOW_PLACEMENT_MARGIN;
        if (bounds.x() < minX) {
            x += minX - bounds.x();
            bounds = this.inventoryPlacementAnchorBounds(inventoryKind, x, y, width, height);
        }
        if (bounds.y() < minY) {
            y += minY - bounds.y();
            bounds = this.inventoryPlacementAnchorBounds(inventoryKind, x, y, width, height);
        }
        if (bounds.right() > maxRight) {
            x -= bounds.right() - maxRight;
            bounds = this.inventoryPlacementAnchorBounds(inventoryKind, x, y, width, height);
        }
        if (bounds.bottom() > maxBottom) {
            y -= bounds.bottom() - maxBottom;
        }
        return new WindowPosition(x, y);
    }

    private WindowBounds inventoryPlacementAnchorBounds(WindowKind inventoryKind, int x, int y, int width, int height) {
        if (inventoryKind != WindowKind.CREATIVE) {
            return new WindowBounds(x, y, width, height);
        }

        int left = Math.min(x, x + CREATIVE_CONTENT_MARGIN + CREATIVE_TAB_X_OFFSET);
        int top = Math.min(y, y - CREATIVE_TAB_HEIGHT + CREATIVE_TAB_FRAME_OVERLAP + CREATIVE_TOP_TAB_Y_OFFSET);
        int right = Math.max(x + width, x + CREATIVE_CONTENT_MARGIN + CREATIVE_TAB_X_OFFSET + CREATIVE_TAB_WIDTH * CREATIVE_TABS_PER_ROW);
        int bottom = Math.max(y + height, y + height - CREATIVE_TAB_FRAME_OVERLAP + CREATIVE_BOTTOM_TAB_Y_OFFSET + CREATIVE_TAB_HEIGHT);
        return WindowBounds.fromEdges(left, top, right, bottom);
    }

    private @Nullable WindowPosition findNearestFreeWindowPosition(int windowWidth, int windowHeight, WindowBounds anchor) {
        int maxX = this.desktopWidth() - windowWidth - WINDOW_PLACEMENT_MARGIN;
        int maxY = this.desktopHeight() - windowHeight - WINDOW_PLACEMENT_MARGIN;
        if (maxX < WINDOW_PLACEMENT_MARGIN || maxY < WINDOW_PLACEMENT_MARGIN) {
            return null;
        }

        double anchorCenterX = anchor.x() + anchor.width() / 2.0D;
        double anchorCenterY = anchor.y() + anchor.height() / 2.0D;
        WindowPosition best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int y = WINDOW_PLACEMENT_MARGIN; y <= maxY; y += WINDOW_PLACEMENT_GAP) {
            for (int x = WINDOW_PLACEMENT_MARGIN; x <= maxX; x += WINDOW_PLACEMENT_GAP) {
                if (!this.canPlaceWindowAt(x, y, windowWidth, windowHeight, anchor)) {
                    continue;
                }

                double centerX = x + windowWidth / 2.0D;
                double centerY = y + windowHeight / 2.0D;
                double distance = (centerX - anchorCenterX) * (centerX - anchorCenterX)
                    + (centerY - anchorCenterY) * (centerY - anchorCenterY);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = new WindowPosition(x, y);
                }
            }
        }
        return best;
    }

    private void addPlacementCandidate(List<WindowPosition> candidates, int x, int y) {
        WindowPosition candidate = new WindowPosition(x, y);
        if (!candidates.contains(candidate)) {
            candidates.add(candidate);
        }
    }

    private List<Integer> stackedColumnYs(int x, int windowWidth, int windowHeight) {
        List<Integer> ys = new ArrayList<>();
        int y = WINDOW_PLACEMENT_MARGIN;
        for (int i = 0; i <= this.windows.size(); i++) {
            if (!ys.contains(y)) {
                ys.add(y);
            }

            int blockingBottom = this.blockingWindowBottom(x, y, windowWidth, windowHeight);
            if (blockingBottom < 0) {
                break;
            }

            y = blockingBottom + WINDOW_PLACEMENT_GAP;
            if (y + Math.min(windowHeight, TOP_BAR_HEIGHT) > this.desktopHeight() - WINDOW_PLACEMENT_MARGIN) {
                break;
            }
        }
        return ys;
    }

    private int blockingWindowBottom(int x, int y, int windowWidth, int windowHeight) {
        WindowBounds candidate = new WindowBounds(x, y, windowWidth, windowHeight);
        int bottom = -1;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            WindowBounds bounds = this.visibleWindowBounds(window);
            if (candidate.intersectsWithGap(bounds, WINDOW_PLACEMENT_GAP)) {
                bottom = Math.max(bottom, bounds.bottom());
            }
        }
        return bottom;
    }

    private @Nullable WindowPosition findFreeWindowPosition(int windowWidth, int windowHeight) {
        int maxX = this.desktopWidth() - windowWidth - WINDOW_PLACEMENT_MARGIN;
        int maxY = this.desktopHeight() - windowHeight - WINDOW_PLACEMENT_MARGIN;
        if (maxX < WINDOW_PLACEMENT_MARGIN || maxY < WINDOW_PLACEMENT_MARGIN) {
            return null;
        }

        for (int y = WINDOW_PLACEMENT_MARGIN; y <= maxY; y += WINDOW_PLACEMENT_GAP) {
            for (int x = WINDOW_PLACEMENT_MARGIN; x <= maxX; x += WINDOW_PLACEMENT_GAP) {
                if (this.canPlaceWindowAt(x, y, windowWidth, windowHeight)) {
                    return new WindowPosition(x, y);
                }
            }
        }
        return null;
    }

    private boolean canPlaceWindowAt(int x, int y, int windowWidth, int windowHeight) {
        return this.canPlaceWindowAt(x, y, windowWidth, windowHeight, null);
    }

    private boolean canPlaceWindowAt(int x, int y, int windowWidth, int windowHeight, @Nullable WindowBounds reservedBounds) {
        if (x < WINDOW_PLACEMENT_MARGIN
            || y < WINDOW_PLACEMENT_MARGIN
            || x + windowWidth > this.desktopWidth() - WINDOW_PLACEMENT_MARGIN
            || y + windowHeight > this.desktopHeight() - WINDOW_PLACEMENT_MARGIN) {
            return false;
        }

        WindowBounds candidate = new WindowBounds(x, y, windowWidth, windowHeight);
        if (reservedBounds != null && candidate.intersectsWithGap(reservedBounds, WINDOW_PLACEMENT_GAP)) {
            return false;
        }
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (candidate.intersectsWithGap(this.visibleWindowBounds(window), WINDOW_PLACEMENT_GAP)) {
                return false;
            }
        }
        return true;
    }

    private WindowBounds visibleWindowBounds(InventoryWindow window) {
        int x = window.x;
        int y = window.y;
        int right = window.x + window.width;
        int bottom = window.y + (window.height);
        if (window.kind == WindowKind.CREATIVE) {
            int tabsX = creativeContentX(window) + CREATIVE_TAB_X_OFFSET;
            int tabsRight = tabsX + CREATIVE_TAB_WIDTH * CREATIVE_TABS_PER_ROW;
            x = Math.min(x, tabsX);
            y = Math.min(y, creativeTopTabsY(window));
            right = Math.max(right, tabsRight);
            bottom = Math.max(bottom, creativeBottomTabsY(window) + CREATIVE_TAB_HEIGHT);
        }
        if (window.kind == WindowKind.JEI) {
            y = Math.min(y, window.y - jeiRecipeTopTabProtrusion());

            int topTabsWidth = window.jeiMode == RecipeBrowserMode.INGREDIENTS ? 0 : jeiRecipeTopTabsWidth(window);
            if (topTabsWidth > 0) {
                int tabsX = jeiRecipeTopTabsX(window);
                if (jeiRecipeHasCategoryTabPages(window)) {
                    topTabsWidth = Math.max(topTabsWidth, window.width - JEI_RECIPE_BORDER_PADDING);
                }
                right = Math.max(right, tabsX + topTabsWidth);
            }

            if (window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
                JeiRecipeButtonRect historyButton = jeiRecipeHistoryButtonRect(window);
                x = Math.min(x, historyButton.x());
                y = Math.min(y, historyButton.y());
                right = Math.max(right, historyButton.x() + historyButton.width());

                JeiRecipeButtonRect optionButtons = jeiRecipeOptionButtonBackgroundRect(window);
                x = Math.min(x, optionButtons.x());
                y = Math.min(y, optionButtons.y());
                bottom = Math.max(bottom, optionButtons.y() + optionButtons.height());
            }

            int stationTabsHeight = window.jeiMode == RecipeBrowserMode.INGREDIENTS ? 0 : jeiRecipeStationTabsHeight(window);
            if (stationTabsHeight > 0) {
                int tabsX = jeiRecipeStationTabsX(window);
                int tabsY = jeiRecipeStationTabsY(window);
                x = Math.min(x, tabsX);
                y = Math.min(y, tabsY);
                right = Math.max(right, tabsX + JEI_RECIPE_STATION_TAB_SIZE);
                bottom = Math.max(bottom, tabsY + stationTabsHeight);
            }
        }
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            if (region == null
                || !region.constrainsWindow()
                || region.width() <= 0
                || region.height() <= 0) {
                continue;
            }

            int regionX = window.x + region.x();
            int regionY = window.y + region.y();
            x = Math.min(x, regionX);
            y = Math.min(y, regionY);
            right = Math.max(right, regionX + region.width());
            bottom = Math.max(bottom, regionY + region.height());
        }
        DesktopWindowContext<AbstractContainerMenu, Void> attachmentContext = this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
        for (var attachment : this.builtinAttachments(window)) for (DesktopWindowBounds reserve : attachment.placementBounds(attachmentContext)) {
            x = Math.min(x, window.x + reserve.x()); y = Math.min(y, window.y + reserve.y());
            right = Math.max(right, window.x + reserve.x() + reserve.width());
            bottom = Math.max(bottom, window.y + reserve.y() + reserve.height());
        }
        InventoryWindow child = this.attachedChild(window);
        if (child != null) {
            var dock = child.apiAttachment;
            x = Math.min(x, window.x);
            y -= dock.gap() + child.height + dock.topProtrusion();
            right = Math.max(right, window.x + window.width);
        }
        return WindowBounds.fromEdges(x, y, right, bottom);
    }

    private void closeIfEmpty() {
        this.updateCompanionVisibility();
        if (this.hasInteractiveWindows()) {
            return;
        }

        if (this.sharedCarried.isEmpty()) {
            this.hotbarOnly = false;
            this.hideFromScreen();
        } else {
            this.hotbarOnly = true;
            this.showIfNeeded(this.minecraft == null ? Minecraft.getInstance() : this.minecraft);
        }
    }

    private void clearPopupStateFor(InventoryWindow window) {
        if (this.popupWindow == window) {
            this.popupWindow = null;
        }
        if (this.editingAnvilWindow == window) {
            this.editingAnvilWindow = null;
        }
        if (this.editingCreativeSearchWindow == window) {
            this.editingCreativeSearchWindow = null;
        }
        if (this.editingJeiSearchWindow == window) {
            this.editingJeiSearchWindow = null;
        }
        if (this.scrollingCreativeWindow == window) {
            this.scrollingCreativeWindow = null;
        }
        if (this.scrollingJeiWindow == window) {
            this.scrollingJeiWindow = null;
        }
        if (this.draggingJeiRecipeLayoutWindow == window) {
            this.clearJeiRecipeLayoutDrag();
        }
        if (this.draggingRecipeBrowserViewWindow == window) {
            this.clearRecipeBrowserViewDrag();
        }
        if (this.scrollingStorageWindow == window) {
            this.scrollingStorageWindow = null;
        }
        if (this.pressedControlWindow == window) {
            this.pressedControlWindow = null;
            this.pressedControl = null;
            this.pressedControlInPopup = false;
        }
    }

    private void clearJeiRecipeLayoutDrag() {
        this.draggingJeiRecipeLayoutWindow = null;
        this.draggingJeiRecipeLayoutEntry = null;
    }

    private void closeRecipeBrowserView(InventoryWindow window) {
        RecipeBrowserView view = window.recipeBrowserView;
        window.recipeBrowserView = null;
        if (view == null) {
            return;
        }

        try {
            view.close();
        } catch (RuntimeException | LinkageError exception) {
            DesktopDebug.warn("client recipe browser view close failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
    }

    private void clearSlotInteractionState(String reason) {
        if (this.pendingSlotClick != null
            || this.dragDistribution != null
            || this.dragStartSlot != null
            || this.pendingPickupAll != null
            || this.pendingQuickMoveAll != null) {
            DesktopDebug.trace(
                "client clear slot interaction desktop={} reason={} pending={} drag={} dragStart={} pickupAll={} quickMoveAll={}",
                this.desktopId,
                reason,
                this.describePendingClick(),
                this.dragDistribution == null ? "none" : "button=" + this.dragDistribution.button() + ",type=" + this.dragDistribution.quickCraftType() + ",slots=" + this.dragDistribution.size(),
                this.dragStartSlot == null ? "none" : this.dragStartSlot,
                this.pendingPickupAll == null ? "none" : this.pendingPickupAll.anchor(),
                this.pendingQuickMoveAll == null ? "none" : this.pendingQuickMoveAll.anchor()
            );
        }
        this.pendingSlotClick = null;
        this.dragDistribution = null;
        this.dragStartSlot = null;
        this.pendingPickupAll = null;
        this.pendingQuickMoveAll = null;
        this.publishApiGesture(DesktopGestureEvent.Outcome.CANCELLED, reason);
    }

    private void showIfNeeded(Minecraft minecraft) {
        if (minecraft.player == null) {
            return;
        }

        var workspaceHost = DesktopClientApi.workspaceHost();
        if (workspaceHost != null && workspaceHost.enabled()) {
            workspaceHost.opened(this.workspaceAccess());
            return;
        }

        if (!this.hasDesktopSurface()) {
            this.hideFromScreen();
            return;
        }

        if (minecraft.screen != this) {
            DesktopDebug.log("client screen show desktop={} windows={} sessions={} hotbarOnly={}", this.desktopId, this.windows.size(), this.sessions.size(), this.hotbarOnly);
            minecraft.setScreen(this);
        }
    }

    private void hideFromScreen() {
        Minecraft minecraft = this.minecraft == null ? Minecraft.getInstance() : this.minecraft;
        if (minecraft.screen == this) {
            DesktopDebug.log("client screen hide desktop={} windows={} sessions={}", this.desktopId, this.windows.size(), this.sessions.size());
            minecraft.setScreen(null);
        }
    }

    private boolean hasDesktopSurface() {
        return this.hotbarOnly || this.hasInteractiveWindows() || !this.sharedCarried.isEmpty();
    }

    private boolean hasInteractiveWindows() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (!window.persistentHidden && !window.companionHidden) {
                return true;
            }
        }
        return false;
    }



    private Minecraft minecraftInstance() {
        return this.minecraft == null ? Minecraft.getInstance() : this.minecraft;
    }

    private boolean isLinkModeActive() {
        return this.linkOriginKey != null;
    }

    private @Nullable String linkKey(InventoryWindow window) {
        String key = window.stateKey();
        return key == null || key.isBlank() ? null : key;
    }

    private int serverLinkSessionId(InventoryWindow window) {
        if (window.session != null) return window.session.sessionId();
        if (window.legacyMenu == null && (window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CREATIVE)) {
            return DesktopPackets.PLAYER_MENU_SESSION;
        }
        return window.legacyMenu != null && window.legacyMenu == this.playerMenu()
            ? DesktopPackets.PLAYER_MENU_SESSION : Integer.MIN_VALUE;
    }

    private @Nullable InventoryWindow windowForStateKey(String key) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            String windowKey = this.linkKey(window);
            if (key.equals(windowKey)) {
                return window;
            }
        }
        return null;
    }

    private boolean isLinkOrigin(InventoryWindow window) {
        String key = this.linkKey(window);
        return key != null && key.equals(this.linkOriginKey);
    }

    private boolean isLinkedToLinkOrigin(InventoryWindow window) {
        if (this.linkOriginKey == null) {
            return false;
        }
        String key = this.linkKey(window);
        return key != null
            && !key.equals(this.linkOriginKey)
            && this.linkGroup.contains(key);
    }

    private void beginLinkMode(InventoryWindow window) {
        String key = this.linkKey(window);
        if (key == null) {
            DesktopDebug.trace("client link mode ignored desktop={} window={} reason=no-key", this.desktopId, window.debugName());
            return;
        }

        this.clearLinkInteractionState();
        this.linkOriginKey = key;
        this.linkGroup = DesktopWindowStateStore.client().linkedWindowKeys(this.stateWorldKey, key);
        this.popupWindow = null;
        DesktopDebug.log("client link mode begin desktop={} origin={} window={}", this.desktopId, key, window.debugName());
    }

    private void exitLinkMode(String reason) {
        if (this.linkOriginKey == null) {
            return;
        }

        DesktopDebug.log("client link mode end desktop={} origin={} reason={}", this.desktopId, this.linkOriginKey, reason);
        this.linkOriginKey = null;
        this.linkGroup = Set.of();
    }

    private void clearLinkInteractionState() {
        this.movingWindow = null;
        this.resizingWindow = null;
        this.editingAnvilWindow = null;
        this.editingCreativeSearchWindow = null;
        this.editingJeiSearchWindow = null;
        this.scrollingCreativeWindow = null;
        this.scrollingJeiWindow = null;
        this.clearJeiRecipeLayoutDrag();
        this.clearRecipeBrowserViewDrag();
        this.scrollingStorageWindow = null;
        this.clearSlotInteractionState("link-mode");
    }

    private boolean handleLinkModeWindowClick(@Nullable InventoryWindow window, MouseButtonEvent event) {
        if (!this.isLinkModeActive()) {
            return false;
        }
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return true;
        }
        if (window == null) {
            return true;
        }

        String originKey = this.linkOriginKey;
        String targetKey = this.linkKey(window);
        if (originKey == null || targetKey == null) {
            return true;
        }

        if (targetKey.equals(originKey) || this.linkGroup.contains(targetKey)) {
            DesktopWindowStateStore.client().unlinkWindowKey(this.stateWorldKey, targetKey);
            int target = this.serverLinkSessionId(window);
            if (target != Integer.MIN_VALUE) DesktopContainerClient.detachSession(target);
            if (targetKey.equals(originKey)) {
                this.exitLinkMode("unlink-origin");
                return true;
            }
        } else if (DesktopWindowStateStore.client().linkWindowKeys(this.stateWorldKey, originKey, targetKey)) {
            InventoryWindow originWindow = this.windowForStateKey(originKey);
            int origin = originWindow == null ? Integer.MIN_VALUE : this.serverLinkSessionId(originWindow);
            int target = this.serverLinkSessionId(window);
            if (origin != Integer.MIN_VALUE && target != Integer.MIN_VALUE) DesktopContainerClient.linkSessions(origin, target);
        } else {
            DesktopDebug.warn("Window link rejected: no world or link limit reached");
            return true;
        }
        this.linkGroup = DesktopWindowStateStore.client().linkedWindowKeys(this.stateWorldKey, originKey);
        return true;
    }

    private void handleWindowOpened(InventoryWindow window, String reason) {
        if (!this.windows.contains(window) || window.persistentHidden) {
            return;
        }

        this.exitLinkMode("window-open");
        this.openLinkedWindows(window, reason);
    }

    private void openLinkedWindows(InventoryWindow origin, String reason) {
        if (this.syncingLinkedWindows) {
            return;
        }

        String originKey = this.linkKey(origin);
        if (originKey == null) {
            return;
        }

        Set<String> linkedKeys = DesktopWindowStateStore.client().linkedWindowKeys(this.stateWorldKey, originKey);
        if (linkedKeys.isEmpty()) {
            return;
        }

        this.syncingLinkedWindows = true;
        try {
            boolean needsServerSources = false;
            for (String linkedKey : linkedKeys) {
                if (linkedKey.equals(originKey)) {
                    continue;
                }

                InventoryWindow linkedWindow = this.windowForStateKey(linkedKey);
                if (linkedWindow != null) {
                    this.openExistingLinkedWindow(linkedWindow);
                    continue;
                }

                if (this.openLocalLinkedWindow(linkedKey)) {
                    continue;
                }

                String sourceKey = DesktopWindowStateStore.rawSourceKey(linkedKey);
                if (sourceKey != null && isBlockBackedLinkedSourceKey(sourceKey)) {
                    needsServerSources = true;
                }
            }

            int originSessionId = this.serverLinkSessionId(origin);
            if (needsServerSources && originSessionId != Integer.MIN_VALUE) {
                DesktopDebug.log("client linked source request desktop={} origin={} reason={}", this.desktopId, originKey, reason);
                DesktopContainerClient.openLinkedSources(originSessionId);
            }
        } finally {
            this.syncingLinkedWindows = false;
        }
    }

    private void openExistingLinkedWindow(InventoryWindow window) {
        if (window.persistentHidden) {
            if (window.session != null) {
                DesktopContainerClient.setSessionVisible(window.session.sessionId(), true);
            } else {
                this.promotePersistentWindow(window);
                this.setFocusedWindow(window);
            }
        }
    }

    private boolean openLocalLinkedWindow(String linkedKey) {
        WindowKind kind = localWindowKindForKey(linkedKey);
        if (kind == null) {
            return false;
        }
        if (kind == WindowKind.CREATIVE && !isCreativePlayer(this.minecraftInstance())) {
            return true;
        }
        if (kind == WindowKind.INVENTORY && isCreativePlayer(this.minecraftInstance())) {
            return true;
        }
        this.showWindow(kind);
        return true;
    }

    private void closeLinkedWindows(InventoryWindow origin, String reason, boolean forcePermanent) {
        if (this.syncingLinkedWindows) {
            return;
        }

        String originKey = this.linkKey(origin);
        Set<String> linkedKeys = originKey == null
            ? Set.of()
            : DesktopWindowStateStore.client().linkedWindowKeys(this.stateWorldKey, originKey);
        boolean mountedOrigin = this.isRidingEntityWindow(origin);
        boolean inventoryOrigin = this.isStandaloneInventoryWindow(origin);
        if (linkedKeys.isEmpty() && !mountedOrigin && !inventoryOrigin) {
            return;
        }

        this.syncingLinkedWindows = true;
        try {
            for (InventoryWindow window : List.copyOf(this.windows)) {
                if (window == origin) {
                    continue;
                }
                String linkedKey = this.linkKey(window);
                boolean mountedCandidate = this.isRidingEntityWindow(window);
                if (linkedKey != null && linkedKeys.contains(linkedKey)
                    || mountedOrigin && (mountedCandidate || this.isStandaloneInventoryWindow(window))
                    || inventoryOrigin && mountedCandidate) {
                    this.closeWindow(window, "linked-" + reason, forcePermanent);
                }
            }
        } finally {
            this.syncingLinkedWindows = false;
        }
    }

    private boolean isStandaloneInventoryWindow(InventoryWindow window) {
        return window.kind == (isCreativePlayer(this.minecraftInstance()) ? WindowKind.CREATIVE : WindowKind.INVENTORY)
            && window.session == null && window.legacyMenu == null;
    }

    private static @Nullable WindowKind localWindowKindForKey(String key) {
        return switch (key) {
            case "local:inventory" -> WindowKind.INVENTORY;
            case "local:creative" -> WindowKind.CREATIVE;
            case "local:character" -> WindowKind.CHARACTER;
            case "local:jei" -> WindowKind.JEI;
            case "local:instructions" -> WindowKind.INSTRUCTIONS;
            default -> null;
        };
    }

    private static boolean isBlockBackedLinkedSourceKey(String sourceKey) {
        return sourceKey.startsWith("block:") || sourceKey.startsWith("chest:");
    }

    private void clearOrCloseAllWindowsAndHide(String reason) {
        if (SaltsInventoryConfig.get().persistentWindows) {
            this.clearScreenPersistently(reason);
        } else {
            this.closeAllWindowsAndHide(false);
        }
    }

    private void closeAllWindowsAndHide() {
        this.closeAllWindowsAndHide(false);
    }

    private void closeAllWindowsAndHide(boolean forcePermanent) {
        DesktopDebug.log("client close all desktop={} windows={} sessions={}", this.desktopId, this.windows.size(), this.sessions.size());
        DesktopWindowStateStore.client().batch(() -> {
            for (InventoryWindow window : List.copyOf(this.windows)) {
                this.closeWindow(window, "close-all", forcePermanent);
            }
        });
        this.clearTransientInteractionState("close-all");
        this.hotbarOnly = false;
        this.stopWorldUse();
        this.closeIfEmpty();
    }

    private void clearScreenPersistently(String reason) {
        DesktopDebug.log("client persistent clear desktop={} reason={} windows={} sessions={}", this.desktopId, reason, this.windows.size(), this.sessions.size());
        DesktopWindowStateStore.client().batch(() -> {
            for (InventoryWindow window : List.copyOf(this.windows)) {
                if (window.persistentHidden) {
                    continue;
                }
                if (window.legacyMenu != null) {
                    this.closeWindow(window, "persistent-clear-legacy", true);
                } else {
                    this.hideWindowPersistently(window, reason);
                }
            }
        });
        this.clearTransientInteractionState("persistent-clear");
        this.hotbarOnly = false;
        this.stopWorldUse();
        this.closeIfEmpty();
    }

    private void hideWindowPersistently(InventoryWindow window, String reason) {
        if (!this.apiOptions(window).closable()) return;
        if (window.kind == WindowKind.CHARACTER) DesktopContainerClient.closeSession(DesktopPackets.PLAYER_MENU_SESSION);
        if (window == this.apiKeyboardFocusWindow) this.setApiKeyboardFocus(null);
        this.rememberCreativeWindow(window);
        this.saveWindowState(window);
        this.clearPopupStateFor(window);
        window.persistentHidden = true;
        window.focused = false;

        if (window.session != null) {
            DesktopContainerClient.setSessionVisible(window.session.sessionId(), false);
        }
        DesktopDebug.log("client window persistent hide desktop={} window={} reason={}", this.desktopId, window.debugName(), reason);
    }

    private boolean restorePersistentWindowsForStandalone(WindowKind requestedKind) {
        // A native child screen can return directly to the world. The suspended desktop still
        // owns its visible windows, so the first key resumes them instead of toggling one off.
        boolean suspended = !this.externallyPresented() && Minecraft.getInstance().screen != this;
        boolean requestedWasHidden = suspended ? this.hasStandaloneWindow(requestedKind)
            : this.hasPersistentHiddenStandaloneWindow(requestedKind);
        this.restorePersistentWindows();
        return requestedWasHidden;
    }

    private boolean hasPersistentHiddenStandaloneWindow(WindowKind kind) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.kind == kind && window.session == null && window.legacyMenu == null && window.persistentHidden) {
                return true;
            }
        }
        return false;
    }

    private void restorePersistentWindows() {
        if (!this.hasPersistentHiddenWindows()) {
            return;
        }

        DesktopDebug.log("client persistent restore desktop={} windows={} sessions={}", this.desktopId, this.windows.size(), this.sessions.size());
        InventoryWindow focusedWindow = null;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (!window.persistentHidden && !window.companionHidden) {
                continue;
            }
            if (window.session != null) {
                DesktopContainerClient.setSessionVisible(window.session.sessionId(), true);
                continue;
            }

            this.promotePersistentWindow(window);
            focusedWindow = window;
        }
        if (focusedWindow != null) {
            this.setFocusedWindow(focusedWindow);
        }
        this.hotbarOnly = false;
    }

    private boolean hasPersistentHiddenWindows() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.persistentHidden) {
                return true;
            }
        }
        return false;
    }

    private void promotePersistentWindow(InventoryWindow window) {
        window.persistentHidden = false;
        this.bringToFront(window);
        this.hotbarOnly = false;
        this.saveWindowState(window);
        DesktopDebug.log("client window persistent restore desktop={} window={}", this.desktopId, window.debugName());
        this.handleWindowOpened(window, "persistent-restore");
    }

    private void clearTransientInteractionState(String reason) {
        this.exitLinkMode(reason);
        this.movingWindow = null;
        this.resizingWindow = null;
        this.popupWindow = null;
        this.editingAnvilWindow = null;
        this.editingCreativeSearchWindow = null;
        this.editingJeiSearchWindow = null;
        this.pressedControlWindow = null;
        this.pressedControl = null;
        this.pressedControlInPopup = false;
        this.scrollingCreativeWindow = null;
        this.scrollingJeiWindow = null;
        this.clearJeiRecipeLayoutDrag();
        this.clearRecipeBrowserViewDrag();
        this.scrollingStorageWindow = null;
        this.cancelApiPointerCapture(null);
        this.clearSlotInteractionState(reason);
        DesktopDebug.trace("client transient state cleared desktop={} reason={}", this.desktopId, reason);
    }

    private void clearForOwnerChange(String reason) {
        this.stopWorldUse();
        this.clearContextualHover();
        this.setApiKeyboardFocus(null);
        this.apiLastModalWindow = null;
        DesktopDebug.log("client clear desktop={} reason={} windows={} sessions={}", this.desktopId, reason, this.windows.size(), this.sessions.size());
        this.clearTransientInteractionState(reason);
        DesktopWindowStateStore.client().batch(() -> {
            for (InventoryWindow window : List.copyOf(this.windows)) {
                if (window.apiDisposed) continue;
                this.rememberCreativeWindow(window);
                this.saveWindowState(window);
                this.closeRecipeBrowserView(window);
                this.apiClosed(window);
            }
        });
        this.windows.clear();
        for (DesktopContainerSession session : this.sessions) {
            session.close();
        }
        this.sessions.clear();
        this.owner = null;
        this.hotbarOnly = false;
        this.cameraControl = false;
        this.rememberedCreativeTab = null;
        this.rememberedCreativeScrollRow = 0;
        this.rememberedCreativeSearch = "";
        this.lastClickedSlotKey = null;
        this.clearLastQuickMoved();
        this.usingWorld = false;
        this.sharedCarried = ItemStack.EMPTY;
        this.stopWorldAttack();
    }

    private void activateControl(InventoryWindow window, WindowControl control) {
        this.activateControl(window, control, false);
    }

    private void activateControl(InventoryWindow window, WindowControl control, boolean fromPopup) {
        if (!this.apiControlAllowed(window, control) || window.apiDisposed || !this.windows.contains(window)
            || (this.apiModalWindow() != null && this.apiModalWindow() != window)) return;
        if (window.apiSurface.mode() == DesktopSurfaceMode.MOD_OWNED && control == WindowControl.PIN) {
            this.requestApiWindowAction(window, window.pinMode == PinMode.UNPINNED ? DesktopWindowAction.PIN : DesktopWindowAction.UNPIN);
            return;
        }
        DesktopDebug.log("client control desktop={} window={} control={}", this.desktopId, window.debugName(), control);
        switch (control) {
            case SORT_WINDOWS -> this.sortIntoOpenWindows(window);
            case SORT_INVENTORY -> this.sortInsideWindow(window);
            case CLOSE -> {
                if (this.maximizeModifierHeld() && this.canMaximize(window)) this.maximize(window);
                else this.closeWindow(window, "control-close");
            }

            case FOCUS -> {
                this.setFocusedWindow(window.focused ? null : window);
                if (!fromPopup && this.popupWindow == window) {
                    this.popupWindow = null;
                }
            }
            case PIN -> {
                window.pinMode = window.pinMode.next();
                {
                    this.saveWindowState(window);
                }
                if (!fromPopup && this.popupWindow == window) {
                    this.popupWindow = null;
                }
            }
            case LOCK -> {
                boolean locking = !window.locked;
                window.locked = locking;
                this.movingWindow = null;
                if (window.locked) {
                    this.resizingWindow = null;
                }
                if (!fromPopup && this.popupWindow == window) {
                    this.popupWindow = null;
                }
                if (locking && SaltsInventoryConfig.get().resetLockedWindows) {
                    this.resetWindowGeometry(window);
                }
                this.saveWindowState(window);
            }
            case LINK -> {
                String key = this.linkKey(window);
                if (key == null) {
                    return;
                }
                if (key.equals(this.linkOriginKey)) {
                    this.exitLinkMode("link-control");
                } else {
                    this.beginLinkMode(window);
                }
            }
            case ELLIPSIS -> this.popupWindow = this.popupWindow == window ? null : window;
        }
    }



    private boolean shouldUseCursorWorldTarget() {
        return !this.externallyPresented() && this.apiModalWindow() == null && !this.cameraControl
            && (this.hasWindows() || this.hotbarOnly)
            && this.minecraft != null
            && this.minecraft.player != null
            && this.minecraft.level != null;
    }

    private void updateCursorWorldTarget() {
        if (!this.shouldUseCursorWorldTarget()) {
            return;
        }

        double mouseX = this.scaledMouseX();
        double mouseY = this.scaledMouseY();
        CursorWorldInteraction.updateHitResultAtCursor(this.minecraft, mouseX, mouseY);
    }

    private boolean isPointOverInteractiveUi(double mouseX, double mouseY) {
        return this.windowAt(mouseX, mouseY) != null
            || this.recipeBookWindowAt(mouseX, mouseY) != null
            || this.detachedHudSlotAt(mouseX, mouseY) != null;
    }

    private boolean scrollHotbar(double scrollY) {
        if (scrollY == 0.0D || this.minecraft == null || this.minecraft.player == null) {
            return false;
        }

        Inventory inventory = com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player);
        int direction = scrollY < 0.0D ? 1 : -1;
        int selected = Math.floorMod(inventory.selected + direction, HOTBAR_SLOT_COUNT);
        this.selectHotbarSlot(selected);
        return true;
    }

    private void selectHotbarSlot(int slot) {
        // Hidden HUD selection stays fixed; inventory slot actions and window scrolling remain available.
        if (this.minecraft == null || this.minecraft.player == null || WindowedInventoryClient.shouldHideHotbar()) {
            return;
        }

        int selected = clamp(slot, 0, HOTBAR_SLOT_COUNT - 1);
        Inventory inventory = com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player);
        if (inventory.selected == selected) {
            return;
        }

        DesktopDebug.trace("client hotbar select desktop={} old={} new={}", this.desktopId, inventory.selected, selected);
        inventory.selected = selected;
        this.minecraft.player.connection.getConnection().send(new ServerboundSetCarriedItemPacket(selected));
    }

    private void closeLegacyContainer(InventoryWindow window) {
        if (this.minecraft == null || this.minecraft.player == null || window.legacyMenu == null) {
            return;
        }

        DesktopDebug.log("client legacy close desktop={} container={}", this.desktopId, window.legacyMenu.containerId);
        if (this.minecraft.player.containerMenu == window.legacyMenu) {
            this.minecraft.player.connection.send(new ServerboundContainerClosePacket(window.legacyMenu.containerId));
            this.minecraft.player.containerMenu = this.minecraft.player.inventoryMenu;
        } else {
            window.legacyMenu.removed(this.minecraft.player);
        }
    }

    private void closeWindow(InventoryWindow window, String reason) {
        this.closeWindow(window, reason, false);
    }

    private void closeWindow(InventoryWindow window, String reason, boolean forcePermanent) {
        if (this.externallyPresented() && this.workspaceProtectedWindows.contains(window.apiInstanceId)) return;
        if (this.isCompanion(window)) return; // Its server ownership, rather than desktop user cleanup, owns disposal.
        if (!this.windows.contains(window)) {
            return;
        }

        if (!forcePermanent && !this.apiOptions(window).closable()) return;
        if (!this.externallyPresented()) this.closeLinkedWindows(window, reason, forcePermanent);
        this.exitLinkMode("window-close");
        this.clearSlotInteractionState("window-close");
        this.rememberCreativeWindow(window);
        this.saveWindowState(window);
        this.cancelApiPointerCapture(window);
        if (window == this.apiKeyboardFocusWindow) this.setApiKeyboardFocus(null);

        // Native removed() emits its final configuration. Deliver it while the
        // detached server session is still live and before its close packet.
        if (window.apiDefinition instanceof com.salts_inventory_update.client.automatic.AutomaticNativeWindow)
            this.apiClosed(window);
        if (window.session != null) {
            DesktopContainerClient.closeSession(window.session.sessionId());
            this.sessions.remove(window.session);
            window.session.close();
        } else if (window.legacyMenu != null) {
            this.closeLegacyContainer(window);
        } else if (window.kind == WindowKind.CHARACTER) {
            DesktopContainerClient.closeSession(DesktopPackets.PLAYER_MENU_SESSION);
        }

        this.closeRecipeBrowserView(window);
        this.apiClosed(window);
        window.persistentHidden = false;
        this.windows.remove(window);
        DesktopDebug.log("client window remove desktop={} window={} reason={}", this.desktopId, window.debugName(), reason);
        this.closeIfEmpty();
    }







    private @Nullable InventoryWindow windowForSession(int sessionId) {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.session != null && window.session.sessionId() == sessionId) {
                return window;
            }
        }
        return null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void setApiKeyboardFocus(@Nullable InventoryWindow next) {
        if (next == this.apiKeyboardFocusWindow || (next != null && next.apiDisposed)) return;
        InventoryWindow previous = this.apiKeyboardFocusWindow;
        this.apiKeyboardFocusWindow = next;
        if (previous != null && previous.apiPopups != null) {
            for (DesktopPopup popup : List.copyOf(previous.apiPopups)) {
                if (popup.dismissOnFocusLoss()) this.dismissApiPopup(previous, popup, DesktopPopup.Dismissal.FOCUS_LOST);
            }
        }
        for (InventoryWindow window : new InventoryWindow[]{previous, next}) {
            if (window != null && window.apiClosedDelivered) continue;
            if (window == next && this.apiKeyboardFocusWindow != next) return;
            if (window == null) continue;
            for (var attachment : this.builtinAttachments(window)) {
                try {
                    attachment.keyboardFocusChanged(
                        this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), window == next);
                } catch (RuntimeException failure) {
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                        com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                        attachment.getClass().getName(), "attachment-focus", "Keyboard focus callback failed", failure);
                }
            }
            if (window.apiDefinition == null) continue;
            try {
                ((DesktopWindowDefinition) window.apiDefinition).keyboardFocusChanged(
                    this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), window == next);
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    window.debugName(), "keyboard-focus", "Keyboard focus callback failed", failure);
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private DesktopWindowOptions apiOptions(InventoryWindow window) {
        if (this.isCompanion(window)) return DesktopWindowOptions.DRAG_ONLY;
        if (window.apiClosedDelivered || window.apiDisposed) return DesktopWindowOptions.DEFAULT;
        if (window.apiDefinition == null) return DesktopWindowOptions.DEFAULT;
        try {
            return java.util.Objects.requireNonNull(((DesktopWindowDefinition) window.apiDefinition)
                .options(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "options", "Window options callback failed", failure);
            return new DesktopWindowOptions(false, false, true);
        }
    }

    private void enforceApiOptions(InventoryWindow window) {
        if (window.apiDefinition == null) return;
        DesktopWindowOptions options = this.apiOptions(window);
        if (!options.movable()) window.locked = true;
        else if (!options.lockable()) window.locked = false;
        if (!options.pinnable()) window.pinMode = PinMode.UNPINNED;


    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiControlAllowed(InventoryWindow window, WindowControl control) {
        if (window.apiDefinition != null && !((DesktopWindowDefinition) window.apiDefinition).managementControlAllowed(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), DesktopWindowControl.valueOf(control.name()))) return false;
        if (this.externallyPresented()) return false;
        if (this.isCompanion(window)) return false;
        DesktopWindowOptions options = this.apiOptions(window);
        return switch (control) {
            case CLOSE -> options.closable();

            case PIN -> options.pinnable();
            case LOCK -> options.lockable();
            case FOCUS, LINK, SORT_WINDOWS, SORT_INVENTORY -> window.kind != WindowKind.CLIENT_API;
            case ELLIPSIS -> options.managementMenu();
        };
    }

    private void setFocusedWindow(@Nullable InventoryWindow focusedWindow) {
        if (focusedWindow != null && focusedWindow.apiDisposed) return;
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null && modal != focusedWindow) return;
        this.setApiKeyboardFocus(focusedWindow != null && focusedWindow.apiDefinition != null ? focusedWindow : null);
        if (focusedWindow != null && focusedWindow.kind == WindowKind.CLIENT_API) return;
        for (InventoryWindow window : List.copyOf(this.windows)) {
            boolean oldFocused = window.focused;
            boolean newFocused = !window.persistentHidden && !window.companionHidden && window == focusedWindow;
            window.focused = newFocused;
            if (oldFocused != newFocused) {
                this.apiFocusChanged(window, newFocused);
            }
        }
        if (this.isJeiTransferTargetCandidateWindow(focusedWindow)) {
            this.lastFocusedJeiTransferTargetWindow = focusedWindow;
        }
        DesktopDebug.trace("client focus desktop={} window={}", this.desktopId, focusedWindow == null ? "none" : focusedWindow.debugName());
    }

    private void bringToFront(InventoryWindow window) {
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null && modal != window) return;
        InventoryWindow root = this.attachmentOwner(window);
        if (root == null) root = window;
        InventoryWindow child = this.attachedChild(root);
        if (this.windows.remove(root)) this.windows.add(root);
        if (child != null && this.windows.remove(child)) this.windows.add(child);
        if (this.popupWindow != null && this.popupWindow != window) {
            this.popupWindow = null;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable InventoryWindow apiModalWindow() {
        List<InventoryWindow> snapshot = List.copyOf(this.windows);
        for (int i = snapshot.size() - 1; i >= 0; i--) {
            InventoryWindow window = snapshot.get(i);
            if (this.externallyPresented() && (this.workspacePointerWindow != null ? window != this.workspacePointerWindow
                : !window.apiInstanceId.equals(this.workspaceTransferFirst) && !window.apiInstanceId.equals(this.workspaceTransferSecond))) continue;
            if (window.apiDefinition == null || window.persistentHidden || window.companionHidden || window.apiDisposed) continue;
            if (window.apiPopups != null && window.apiPopups.stream().anyMatch(DesktopPopup::modal)) return window;
            try {
                if (((DesktopWindowDefinition) window.apiDefinition).modal(
                    this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE))) return window;
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    window.debugName(), "modal", "Modal query failed", failure);
            }
        }
        return null;
    }

    private void enforceApiModal() {
        InventoryWindow modal = this.apiModalWindow();
        if (modal != this.apiLastModalWindow) {
            this.apiLastModalWindow = modal;
            this.clearTransientInteractionState("api-modal-change");
        }
        if (modal != null) {
            this.cameraControl = false;
            this.stopWorldAttack();
            this.stopWorldUse();
            if (this.windows.remove(modal)) this.windows.add(modal);
            this.setApiKeyboardFocus(modal);
        }
    }

    private List<DesktopBuiltinAttachment> builtinAttachments(InventoryWindow window) {
        return window.builtinAttachments.stream().filter(DesktopBuiltinAttachment::isolatesContent)
            .findFirst().map(List::of).orElse(window.builtinAttachments);
    }

    private boolean builtinOwnsPoint(InventoryWindow window, double x, double y) {
        if (window.builtinAttachments.isEmpty()) return false;
        DesktopWindowContext<AbstractContainerMenu, Void> context = this.apiContext(window, null, (int) x, (int) y);
        for (var attachment : this.builtinAttachments(window)) {
            if (attachment.slotAt((DesktopSlotContext<AbstractContainerMenu, Void>) context, x, y) != null
                    || (!attachment.replacesContent(context) && attachment.occludes(context, x, y))) return true;
        }
        return false;
    }

    private @Nullable InventoryWindow windowAt(double mouseX, double mouseY) {
        if (this.workspacePointerWindow != null) return this.workspacePointerWindow;
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null) return modal;
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (!window.persistentHidden && !window.companionHidden
                && (this.surfaceControlAt(window, mouseX, mouseY) != null
                    || window.contains(mouseX, mouseY) || this.apiExternalRegionContains(window, mouseX, mouseY))) {
                return window;
            }
        }

        return null;
    }

    private @Nullable SlotHit slotAt(double mouseX, double mouseY) {
        if (this.workspacePointerWindow != null) return this.workspacePointerWindow.slotAt(this, mouseX, mouseY);
        InventoryWindow modal = this.apiModalWindow();
        if (modal != null) return modal.slotAt(this, mouseX, mouseY);
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (!window.persistentHidden && !window.companionHidden) {
                SlotHit hit = window.slotAt(this, mouseX, mouseY);
                if (hit != null) {
                    return hit;
                }
            }
            if (!window.persistentHidden && !window.companionHidden
                && (window.contains(mouseX, mouseY)
                    || (!window.builtinAttachments.isEmpty() || window.apiDefinition instanceof DesktopWindowPresentation)
                        && this.apiExternalRegionOccludes(window, mouseX, mouseY))) {
                return null;
            }
        }

        return this.detachedHudSlotAt(mouseX, mouseY);
    }

    private @Nullable SlotHit inventoryHotbarSlotAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!this.usesInventoryWindowHotbar()) {
            return null;
        }

        AbstractContainerMenu playerMenu = this.playerMenu();
        int startX = inventoryHotbarX(window);
        int y = inventoryHotbarY(window);
        for (Slot slot : this.hotbarSlots()) {
            int x = startX + slot.getContainerSlot() * SLOT_SIZE;
            if (contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)) {
                return SlotHit.resolve(slot, x, y, playerMenu, DesktopPackets.PLAYER_MENU_SESSION);
            }
        }

        return null;
    }

    private @Nullable SlotHit creativeHotbarSlotAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!this.usesInventoryWindowHotbar()) {
            return null;
        }

        AbstractContainerMenu playerMenu = this.playerMenu();
        int startX = creativeHotbarX(window);
        int y = creativeHotbarY(window);
        for (Slot slot : this.hotbarSlots()) {
            int x = startX + slot.getContainerSlot() * SLOT_SIZE;
            if (contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)) {
                return SlotHit.resolve(slot, x, y, playerMenu, DesktopPackets.PLAYER_MENU_SESSION);
            }
        }

        return null;
    }

    private boolean characterShowsOffhand(InventoryWindow window) {
        return workspaceInventoryHud() || this.builtinAttachments(window).stream().anyMatch(a -> a.requestsBuiltinSlot(45));
    }

    private @Nullable SlotHit characterOffhandSlotAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!this.characterShowsOffhand(window)) {
            return null;
        }

        AbstractContainerMenu playerMenu = this.playerMenu();
        Slot slot = offhandSlot(playerMenu);
        int x = characterContentX(window) + CHARACTER_OFFHAND_X;
        int y = characterContentY(window) + CHARACTER_OFFHAND_Y;
        return slot != null && contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)
            ? SlotHit.resolve(slot, x, y, playerMenu, DesktopPackets.PLAYER_MENU_SESSION)
            : null;
    }

    private void renderWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY, float tickProgress) {
        if (window.persistentHidden || window.companionHidden || window.apiDisposed) {
            return;
        }

        boolean saltDecoration = window.apiSurface.mode() == DesktopSurfaceMode.SALT;

        int visibleHeight = window.height;
        TitleBarLayout titleLayout = this.titleBarLayout(window);
        CreativeModeTab selectedCreativeTab = window.kind == WindowKind.CREATIVE ? this.selectedCreativeTab(window) : null;
        List<CreativeTabLayout.Placement<CreativeModeTab>> visibleTabs = selectedCreativeTab == null
            ? List.of() : this.creativeTabsForPage(window);

        int previousGuiTint = currentGuiTint;



        try {
            if (selectedCreativeTab != null) {
                this.renderCreativeTabs(graphics, window, visibleTabs, selectedCreativeTab, false);
            }
            if (this.shouldRenderJeiIngredientTabs(window)) {
                RecipeBrowserAccess access = this.jeiAccess();
                this.renderJeiIngredientTabs(graphics, window, access, mouseX, mouseY, false);
            }
            if (this.shouldRenderJeiRecipeTabs(window)) {
                RecipeBrowserAccess access = this.jeiAccess();
                this.ensureJeiRecipeView(window);
                this.renderRecipeBrowserCategoryTabs(graphics, window, access, mouseX, mouseY, false);
            }

            {
                this.renderInternalApiBehindFrame(graphics, window, mouseX, mouseY);
            }
            if (window.apiDisposed) return;

            if (saltDecoration && window.apiDecoration == null) {
                {
                    this.renderSaltWindowFrame(graphics, window.x, window.y, window.width, visibleHeight, titleLayout.displayTitle());
                }

                if (this.shouldRenderJeiIngredientTabs(window)) {
                    this.renderJeiDefaultTabButton(graphics, window, mouseX, mouseY);
                }
                if (selectedCreativeTab != null) {
                    this.renderCreativeTabPageButtons(graphics, window, titleLayout, mouseX, mouseY);
                }
                if (selectedCreativeTab != null && this.isCreativeSearchTab(selectedCreativeTab)) {
                    this.renderCreativeSearchBox(graphics, window, titleLayout);
                }
                {
                    this.renderControls(graphics, window, titleLayout, mouseX, mouseY);
                }
            }

            if (saltDecoration && window.apiDecoration != null) {
                this.renderApiDecoration(graphics, window, titleLayout, mouseX, mouseY);
            }
            if (window.apiDisposed) return;

            switch (window.kind) {
                case INVENTORY -> this.renderInventoryWindow(graphics, window, mouseX, mouseY);
                case CLIENT_API -> this.renderApiWindow(graphics, window, mouseX, mouseY);
                case CONTAINER -> this.renderContainerWindow(graphics, window, mouseX, mouseY);
                case CHARACTER -> this.renderCharacterWindow(graphics, window, mouseX, mouseY);
                case CREATIVE -> this.renderCreativeWindow(graphics, window, mouseX, mouseY);
                case JEI -> this.renderJeiWindow(graphics, window, mouseX, mouseY);
                case RECIPE_BROWSER_VIEW -> this.renderRecipeBrowserViewWindow(graphics, window, mouseX, mouseY, tickProgress);
                case INSTRUCTIONS -> this.renderInstructionsWindow(graphics, window, mouseX, mouseY);
            }

            this.renderSurfaceControls(graphics, window, mouseX, mouseY);
            // Native decorations (including AE2) paint their header last. Keep
            // the modifier's Maximize icon above that native content as well.
            if (saltDecoration && window.apiDecoration != null && this.maximizeModifierHeld() && this.canMaximize(window)) {
                graphics.nextStratum();
                for (ControlRect rect : titleLayout.controls()) {
                    if (rect.control() == WindowControl.CLOSE)
                        this.renderControlButton(graphics, window, rect.control(), rect.x(), rect.y(), mouseX, mouseY);
                }
            }
            if (saltDecoration && window.apiDecoration == null) {
                this.renderResizeGrip(graphics, window, mouseX, mouseY);
            }
            if (selectedCreativeTab != null) {
                this.renderCreativeTabs(graphics, window, visibleTabs, selectedCreativeTab, true);
            }
            for (var attachment : this.builtinAttachments(window)) {
                // Entity previews and native items write depth. Flush and clear it before
                // the foreground contribution, so popup frames cannot be cut by the model.
                graphics.nextStratum();
                boolean pointerOwner = this.windowAt(mouseX, mouseY) == window && !this.attachedRecipeBookContains(window, mouseX, mouseY);
                attachment.render(this.apiContext(window, graphics, pointerOwner ? mouseX : Integer.MIN_VALUE, pointerOwner ? mouseY : Integer.MIN_VALUE));
            }
        } finally {
            currentGuiTint = previousGuiTint;

        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void renderInternalApiBehindFrame(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        int mouseX,
        int mouseY
    ) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        if (!(window.apiDefinition instanceof DesktopWindowPresentation internalDefinition)
           ) {
            return;
        }
        try {
            internalDefinition.renderBehindFrame(this.apiContext(window, graphics, mouseX, mouseY));
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "client internal api behind-frame render failed desktop={} window={} reason={}",
                this.desktopId,
                window.debugName(),
                exception.toString()
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void renderApiOverlay(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (window.apiDefinition == null || window.apiDisposed) return;
        try {
            ((DesktopWindowDefinition) window.apiDefinition).renderOverlay(this.apiContext(window, graphics, mouseX, mouseY));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "render-overlay", "Overlay callback failed", failure);
        }
    }

    private void renderLinkModeHighlight(GuiGraphicsExtractor graphics, InventoryWindow window) {
        if (!this.isLinkModeActive() || window.persistentHidden || this.linkKey(window) == null) {
            return;
        }

        int visibleHeight = window.height;
        if (this.isLinkOrigin(window)) {
            graphics.fill(window.x, window.y, window.x + window.width, window.y + visibleHeight, LINK_MODE_ORIGIN_FILL);
            graphics.outline(window.x - 1, window.y - 1, window.width + 2, visibleHeight + 2, LINK_MODE_ORIGIN_OUTLINE);
        } else if (this.isLinkedToLinkOrigin(window)) {
            graphics.fill(window.x, window.y, window.x + window.width, window.y + visibleHeight, LINK_MODE_LINKED_FILL);
        } else {
            graphics.fill(window.x, window.y, window.x + window.width, window.y + visibleHeight, LINK_MODE_TARGET_FILL);
        }
    }

    private void renderAttachedRecipeBook(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY, float tickProgress) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) {
            return;
        }

        this.updateRecipeBookPosition(window, recipeBook);
        recipeBook.render(graphics.unwrap(), mouseX, mouseY, tickProgress);
    }

    private @Nullable RecipeBookComponent visibleRecipeBook(InventoryWindow window) {
        if (window.persistentHidden || window.companionHidden || window.recipeBook == null || !window.recipeBook.isVisible()) {
            return null;
        }

        return window.recipeBook;
    }

    private @Nullable AbstractContainerMenu vanillaRecipeBookMenu(InventoryWindow window) {
        if (window.kind == WindowKind.CHARACTER) {
            AbstractContainerMenu menu = this.playerMenu();
            return menu instanceof RecipeBookMenu<?, ?> ? menu : null;
        }

        AbstractContainerMenu menu = window.containerMenu();
        if (menu instanceof CraftingMenu craftingMenu) {
            return craftingMenu;
        }
        // Explicitly supplied foreign recipe components also need desktop coordinates.
        if (window.apiDefinition != null && window.recipeBook != null && menu instanceof RecipeBookMenu<?, ?>) return menu;
        return menu instanceof AbstractFurnaceMenu furnaceMenu ? furnaceMenu : null;
    }

    private @Nullable RecipeBookComponent recipeBook(InventoryWindow window) {
        if (window.recipeBook == null) {
            window.recipeBook = this.createRecipeBook(window);
            if (window.recipeBook == null) {
                return null;
            }
            window.recipeBookSyntheticWidth = Integer.MIN_VALUE;
            window.recipeBookSyntheticHeight = Integer.MIN_VALUE;
        }
        return window.recipeBook;
    }

    private @Nullable RecipeBookComponent createRecipeBook(InventoryWindow window) {
        if (window.apiDefinition != null && window.containerMenu() != null) {
            RecipeBookComponent recipeBook = ((DesktopWindowDefinition) window.apiDefinition).createRecipeBook(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)
            );
            if (recipeBook != null) {
                return recipeBook;
            }
        }

        AbstractContainerMenu menu = this.vanillaRecipeBookMenu(window);
        if (menu instanceof RecipeBookMenu<?, ?>) {
            return new RecipeBookComponent();
        }
        if (menu instanceof AbstractFurnaceMenu furnaceMenu) {
            return createFurnaceRecipeBook(furnaceMenu);
        }
        return null;
    }

    private static RecipeBookComponent createFurnaceRecipeBook(AbstractFurnaceMenu menu) {
        if (menu instanceof SmokerMenu) {
            return new SmokingRecipeBookComponent();
        }
        if (menu instanceof BlastFurnaceMenu) {
            return new BlastingRecipeBookComponent();
        }
        return new SmeltingRecipeBookComponent();
    }

    private void updateRecipeBookPosition(InventoryWindow window, RecipeBookComponent recipeBook) {
        if (window.persistentHidden) {
            return;
        }
        RecipeBookPosition position = this.recipeBookPosition(window);
        int syntheticWidth = 2 * (position.x() + 86) + RECIPE_BOOK_WIDTH;
        int syntheticHeight = 2 * position.y() + RECIPE_BOOK_HEIGHT;
        if (window.recipeBookX != position.x()
            || window.recipeBookY != position.y()
            || window.recipeBookSyntheticWidth != syntheticWidth
            || window.recipeBookSyntheticHeight != syntheticHeight) {
            AbstractContainerMenu menu = this.vanillaRecipeBookMenu(window);
            if (menu instanceof RecipeBookMenu<?, ?> recipeMenu) {
                RecipeBookMenuScope.initialize(this.minecraft, recipeBook, syntheticWidth, syntheticHeight, recipeMenu);
            }
            window.recipeBookX = position.x();
            window.recipeBookY = position.y();
            window.recipeBookSyntheticWidth = syntheticWidth;
            window.recipeBookSyntheticHeight = syntheticHeight;
        }
    }

    private RecipeBookPosition recipeBookPosition(InventoryWindow window) {
        int left=window.x, right=window.x+window.width;
        int top=window.y, bottom=window.y+window.height;
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            left=Math.min(left,window.x+region.x());
            right=Math.max(right,window.x+region.x()+region.width());
            top=Math.min(top,window.y+region.y());
            bottom=Math.max(bottom,window.y+region.y()+region.height());
        }
        if (this.externallyPresented()) {
            // The external presentation fits the combined surface. Keep its attached guide on
            // a stable side rather than re-positioning it against the untransformed desktop.
            return new RecipeBookPosition(left - RECIPE_BOOK_WIDTH - RECIPE_BOOK_GAP, window.y);
        }
        List<RecipeBookPosition> candidates = List.of(
            new RecipeBookPosition(left - RECIPE_BOOK_WIDTH - RECIPE_BOOK_GAP, window.y),
            new RecipeBookPosition(right + RECIPE_BOOK_GAP + RECIPE_BOOK_TAB_LEFT_OVERHANG, window.y),
            new RecipeBookPosition(window.x + RECIPE_BOOK_TAB_LEFT_OVERHANG, top - RECIPE_BOOK_HEIGHT - RECIPE_BOOK_GAP),
            new RecipeBookPosition(window.x + RECIPE_BOOK_TAB_LEFT_OVERHANG, bottom + RECIPE_BOOK_GAP)
        );
        for (RecipeBookPosition candidate : candidates) {
            if (this.recipeBookFits(candidate)) {
                return candidate;
            }
        }

        return new RecipeBookPosition(
            clamp(
                left - RECIPE_BOOK_WIDTH - RECIPE_BOOK_GAP,
                RECIPE_BOOK_TAB_LEFT_OVERHANG,
                Math.max(RECIPE_BOOK_TAB_LEFT_OVERHANG, this.desktopWidth() - RECIPE_BOOK_WIDTH)
            ),
            clamp(window.y, 0, Math.max(0, this.desktopHeight() - RECIPE_BOOK_HEIGHT))
        );
    }

    private boolean recipeBookFits(RecipeBookPosition position) {
        return recipeBookBoundsX(position) >= 0
            && position.y() >= 0
            && recipeBookBoundsX(position) + recipeBookBoundsWidth() <= this.desktopWidth()
            && position.y() + RECIPE_BOOK_HEIGHT <= this.desktopHeight();
    }

    private static int recipeBookBoundsX(RecipeBookPosition position) {
        return position.x() - RECIPE_BOOK_TAB_LEFT_OVERHANG;
    }

    private static int recipeBookBoundsWidth() {
        return RECIPE_BOOK_TAB_LEFT_OVERHANG + RECIPE_BOOK_WIDTH;
    }

    private @Nullable InventoryWindow recipeBookWindowAt(double mouseX, double mouseY) {
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
            if (recipeBook == null) {
                continue;
            }

            this.updateRecipeBookPosition(window, recipeBook);
            if (this.attachedRecipeBookContains(window, mouseX, mouseY)) {
                return window;
            }
        }
        return null;
    }

    private boolean attachedRecipeBookContains(InventoryWindow window, double x, double y) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) return false;
        this.updateRecipeBookPosition(window, recipeBook);
        if (contains(x, y, window.recipeBookX - RECIPE_BOOK_TAB_LEFT_OVERHANG, window.recipeBookY,
                recipeBookBoundsWidth(), RECIPE_BOOK_HEIGHT) || recipeBook.isMouseOver(x, y)) return true;
        DesktopWindowBounds overlay = this.recipeBookOverlayBounds(window);
        if (overlay != null && contains(x, y, overlay.x(), overlay.y(), overlay.width(), overlay.height())) return true;
        return this.recipeBookControlBounds(window).stream()
            .anyMatch(bounds -> contains(x, y, bounds.x(), bounds.y(), bounds.width(), bounds.height()));
    }

    private @Nullable DesktopWindowBounds recipeBookOverlayBounds(InventoryWindow window) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) return null;
        RecipeBookComponentAccessor book = (RecipeBookComponentAccessor) recipeBook;
        var overlay = ((RecipeBookPageAccessor) book.salts_inventory_update$getRecipeBookPage()).salts_inventory_update$getOverlay();
        if (!overlay.isVisible()) return null;
        OverlayRecipeComponentAccessor accessor = (OverlayRecipeComponentAccessor) overlay;
        int count = accessor.salts_inventory_update$getRecipeButtons().size();
        // Native OverlayRecipeComponent draws 25px cells with an 8px total border;
        // its column cap changes from four to five when there are more than sixteen choices.
        int columns = count <= 16 ? 4 : 5;
        return new DesktopWindowBounds(accessor.salts_inventory_update$getX(), accessor.salts_inventory_update$getY(),
            Math.min(count, columns) * 25 + 8, rowsForSlots(count, columns) * 25 + 8);
    }

    private List<DesktopControllerTarget> workspaceControllerTargets(InventoryWindow window, List<DesktopSlotHit> slots) {
        List<DesktopControllerTarget> result = new ArrayList<>();
        int minX = slots.stream().mapToInt(DesktopSlotHit::x).min().orElse(window.x);
        int minY = slots.stream().mapToInt(DesktopSlotHit::y).min().orElse(window.y);
        AbstractContainerMenu menu = window.containerMenu();
        if (menu == null) menu = this.playerMenu();
        for (DesktopSlotHit slot : slots) {
            String group = "slots";
            WorkspaceControllerSlots.Cell cell = null;
            SlotHit physical = window.kind == WindowKind.CHARACTER
                ? window.slotAt(this, slot.x() + 8.0, slot.y() + 8.0) : null;
            if (physical != null && physical.sessionId() != DesktopPackets.PLAYER_MENU_SESSION) {
                // Embedded menus reuse native slot IDs. Their controller identities
                // must stay separate from the player's armor/crafting cells.
                group = "embedded:" + physical.sessionId();
                cell = new WorkspaceControllerSlots.Cell(slot.y() - window.y, slot.x() - window.x);
            } else if (window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CREATIVE) {
                group = slot.menuSlotId() >= 36 && slot.menuSlotId() <= 44 ? "hotbar" : "inventory-grid";
            } else if (window.kind == WindowKind.CHARACTER) {
                if (slot.menuSlotId() >= 5 && slot.menuSlotId() <= 8) {
                    group = "armor";
                    cell = new WorkspaceControllerSlots.Cell(slot.menuSlotId() - 5, 0);
                } else if (slot.menuSlotId() == OFFHAND_MENU_SLOT_FALLBACK) {
                    group = "offhand";
                    cell = new WorkspaceControllerSlots.Cell(0, 0);
                } else cell = WorkspaceControllerSlots.authored("InventoryMenu", slot.menuSlotId());
            } else if (menu != null && !(window.apiDefinition instanceof DesktopWindowPresentation)) {
                cell = WorkspaceControllerSlots.authored(menu.getClass().getSimpleName(), slot.menuSlotId());
            }
            int row = cell == null ? Math.floorDiv(slot.y() - minY + 8, SLOT_SIZE) : cell.row();
            int column = cell == null ? Math.floorDiv(slot.x() - minX + 8, SLOT_SIZE) : cell.column();
            result.add(new DesktopControllerTarget(group, row, column, slot.x(), slot.y(), SLOT_ITEM_SIZE, SLOT_ITEM_SIZE));
        }
        if (window.kind == WindowKind.CREATIVE) {
            for (var placement : this.creativeTabsForPage(window)) {
                CreativeTabRect rect = this.creativeTabRect(window, placement);
                result.add(new DesktopControllerTarget(rect.topRow() ? "creative-top-tabs" : "creative-bottom-tabs",
                    0, rect.column(), rect.x(), rect.y(), rect.width(), rect.height()));
            }
            int count = this.creativeVisibleItems(window).size();
            int first = clamp(window.creativeScrollRow, 0, this.creativeGridLayout(count).maxScrollRow()) * CREATIVE_GRID_COLUMNS;
            for (int i = 0; i < CREATIVE_GRID_ROWS * CREATIVE_GRID_COLUMNS && first + i < count; i++) {
                result.add(new DesktopControllerTarget("creative-catalog", i / CREATIVE_GRID_COLUMNS, i % CREATIVE_GRID_COLUMNS,
                    creativePanelX(window) + CREATIVE_GRID_X + i % CREATIVE_GRID_COLUMNS * SLOT_SIZE,
                    creativePanelY(window) + CREATIVE_GRID_Y + i / CREATIVE_GRID_COLUMNS * SLOT_SIZE, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE));
            }
        }
        for (DesktopWindowBounds control : this.workspaceControlBounds(window)) {
            String group = "controls";
            // API controls and virtual grids may use any spacing. Quantizing them to
            // 20px cells merges adjacent 18px entries and makes D-pad movement skip items.
            int row = window.apiDefinition != null || !window.builtinAttachments.isEmpty() || window.kind == WindowKind.JEI ? control.y() - window.y + control.height() / 2
                : Math.floorDiv(control.y() - window.y, 20);
            int column = window.apiDefinition != null || !window.builtinAttachments.isEmpty() || window.kind == WindowKind.JEI ? control.x() - window.x + control.width() / 2
                : Math.floorDiv(control.x() - window.x, 20);
            double x = control.x() + control.width() / 2.0;
            double y = control.y() + control.height() / 2.0;
            if (window.kind == WindowKind.JEI && this.jeiGridContains(window,x,y)) {
                group = "browser-catalog";
                row = (control.y()-this.jeiGridY(window))/SLOT_SIZE;
                column = (control.x()-this.jeiGridX(window))/SLOT_SIZE;
            } else if (menu instanceof StonecutterMenu && this.stonecutterRecipeGridContains(window, x, y)) {
                group = "stonecutter-recipes";
                row = (control.y() - stonecutterContentY(window) - STONECUTTER_RECIPE_GRID_Y) / STONECUTTER_RECIPE_BUTTON_HEIGHT;
                column = (control.x() - stonecutterContentX(window) - STONECUTTER_RECIPE_GRID_X) / STONECUTTER_RECIPE_BUTTON_WIDTH;
            } else if (menu instanceof LoomMenu && this.loomPatternGridContains(window, x, y)) {
                group = "loom-patterns";
                row = (control.y() - loomContentY(window) - LOOM_PATTERN_GRID_Y) / LOOM_PATTERN_BUTTON_SIZE;
                column = (control.x() - loomContentX(window) - LOOM_PATTERN_GRID_X) / LOOM_PATTERN_BUTTON_SIZE;
            } else if (menu instanceof DesktopMerchantAccess && this.merchantTradeRowsContain(window, x, y)) {
                group = "merchant-trades";
                row = (control.y() - merchantContentY(window) - MERCHANT_TRADE_LIST_Y) / MERCHANT_TRADE_ROW_HEIGHT;
                column = 0;
            } else if (menu instanceof EnchantmentMenu && this.enchantmentButtonAt(window, x, y) >= 0) {
                group = "enchantment-options";
                row = this.enchantmentButtonAt(window, x, y);
                column = 0;
            }
            result.add(new DesktopControllerTarget(group, row, column, control.x(), control.y(), control.width(), control.height()));
        }
        return List.copyOf(result);
    }

    /** Inspects the same native list geometry as controller scrolling without normalizing its state. */
    private boolean workspaceControllerScrollAvailable(InventoryWindow window, double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) return false;
        if (this.apiControllerScrollRegions(window).stream().anyMatch(region -> region.contains(x,y)
                && (region.canScrollUp() || region.canScrollDown()))) return true;
        if (window.kind == WindowKind.CREATIVE && this.creativeGridContains(window, x, y, false)) {
            CreativeModeTab selected = this.selectedCreativeTab(window, false);
            CreativeGridLayout layout = selected != null && this.isCreativeInventoryTab(selected)
                ? this.creativeInventoryGridLayout()
                : this.creativeGridLayout(this.creativeVisibleItems(window, false).size());
            return layout.maxScrollRow() > 0;
        }
        AbstractContainerMenu menu = window.containerMenu();
        if (menu instanceof DesktopMerchantAccess merchant && this.merchantTradeListContains(window, x, y))
            return merchantMaxScroll(merchant.desktopOffers()) > 0;
        if (menu instanceof StonecutterMenu stonecutter && this.stonecutterRecipeGridContains(window, x, y))
            return stonecutterMaxScroll(stonecutter) > 0;
        if (menu instanceof LoomMenu loom && this.shouldDisplayLoomPatterns(loom) && this.loomPatternGridContains(window, x, y))
            return loomMaxScroll(loom) > 0;
        if (this.isResizableStorageWindow(window) && !(window.apiDefinition instanceof DesktopWindowPresentation)) {
            SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
            return layout.maxScrollRow() > 0 && contains(x, y, window.contentX() - 1, window.contentY() - 1,
                layout.columns() * SLOT_SIZE, layout.visibleRows() * SLOT_SIZE);
        }
        // A custom mouseScrolled callback is an action, not a capability query.
        return window.kind == WindowKind.JEI && this.jeiGridContains(window, x, y)
            && this.jeiGridLayout(this.jeiVisibleEntries(window, false).size()).maxScrollRow() > 0;
    }

    /** A row step affects only the list under the pointer, never the player's selected hotbar slot. */
    private boolean workspaceControllerScroll(InventoryWindow window, double x, double y, int direction, boolean edgeOnly) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || direction == 0) return false;
        direction = Integer.signum(direction);
        for (var region : this.apiControllerScrollRegions(window)) {
            if (region.accepts(x, y, direction, edgeOnly)) return this.apiMouseScrolled(window, x, y, 0, -direction*region.nativeScrollStep());
        }
        if (window.kind == WindowKind.CREATIVE && this.creativeGridContains(window, x, y)) {
            CreativeModeTab selected = this.selectedCreativeTab(window);
            int top = creativePanelY(window) + (selected != null && this.isCreativeInventoryTab(selected) ? CREATIVE_INVENTORY_GRID_Y : CREATIVE_GRID_Y);
            int row = Math.floorDiv((int) y - top + 1, SLOT_SIZE);
            if (edgeOnly && !workspaceScrollEdge(row, CREATIVE_GRID_ROWS, direction)) return false;
            int old = window.creativeScrollRow;
            window.creativeScrollRow = clamp(old + direction, 0, this.creativeScrollLayout(window).maxScrollRow());
            this.rememberCreativeWindow(window);
            return old != window.creativeScrollRow;
        }
        if (window.containerMenu() instanceof DesktopMerchantAccess merchant && this.merchantTradeListContains(window, x, y)) {
            int row = Math.floorDiv((int) y - merchantContentY(window) - MERCHANT_TRADE_LIST_Y, MERCHANT_TRADE_ROW_HEIGHT);
            if (edgeOnly && !workspaceScrollEdge(row, MERCHANT_VISIBLE_TRADES, direction)) return false;
            int old = window.merchantScroll;
            window.merchantScroll = clamp(old + direction, 0, merchantMaxScroll(merchant.desktopOffers()));
            return old != window.merchantScroll;
        }
        if (window.containerMenu() instanceof StonecutterMenu stonecutter && this.stonecutterRecipeGridContains(window, x, y)) {
            int row = Math.floorDiv((int) y - stonecutterContentY(window) - STONECUTTER_RECIPE_GRID_Y, STONECUTTER_RECIPE_BUTTON_HEIGHT);
            if (edgeOnly && !workspaceScrollEdge(row, STONECUTTER_RECIPE_ROWS, direction)) return false;
            int old = window.stonecutterScroll;
            window.stonecutterScroll = clamp(old + direction, 0, stonecutterMaxScroll(stonecutter));
            return old != window.stonecutterScroll;
        }
        if (window.containerMenu() instanceof LoomMenu loom && this.shouldDisplayLoomPatterns(loom) && this.loomPatternGridContains(window, x, y)) {
            int row = Math.floorDiv((int) y - loomContentY(window) - LOOM_PATTERN_GRID_Y, LOOM_PATTERN_BUTTON_SIZE);
            if (edgeOnly && !workspaceScrollEdge(row, LOOM_PATTERN_ROWS, direction)) return false;
            int old = window.loomScroll;
            window.loomScroll = clamp(old + direction, 0, loomMaxScroll(loom));
            return old != window.loomScroll;
        }
        if (this.isResizableStorageWindow(window) && !(window.apiDefinition instanceof DesktopWindowPresentation)) {
            SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
            if (!contains(x, y, window.contentX() - 1, window.contentY() - 1,
                    layout.columns() * SLOT_SIZE, layout.visibleRows() * SLOT_SIZE)) return false;
            int row = Math.floorDiv((int) y - window.contentY() + 1, SLOT_SIZE);
            if (edgeOnly && !workspaceScrollEdge(row, layout.visibleRows(), direction)) return false;
            int old = window.scrollRow;
            window.scrollRow = clamp(old + direction, 0, layout.maxScrollRow());
            return old != window.scrollRow;
        }
        if (window.kind == WindowKind.JEI && this.jeiGridContains(window,x,y)) {
            int row=Math.floorDiv((int)y-this.jeiGridY(window)+1,SLOT_SIZE);
            if(edgeOnly && !workspaceScrollEdge(row,JEI_GRID_ROWS,direction)) return false;
            return this.scrollJeiWindow(window,-direction);
        }
        // API-supplied scroll panels retain their native handlers, but are still rate-limited to one row.
        if (!edgeOnly && this.apiMouseScrolled(window, x, y, 0, -direction)) return true;
        if (!edgeOnly && window.kind == WindowKind.JEI && this.jeiGridContains(window, x, y)) return this.scrollJeiWindow(window, -direction);
        return false;
    }

    private static boolean workspaceScrollEdge(int row, int rows, int direction) {
        return direction < 0 ? row == 0 : row == rows - 1;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<com.salts_inventory_update.api.client.desktop.DesktopScrollRegion> apiControllerScrollRegions(InventoryWindow window) {
        if (window.apiDefinition == null) return List.of();
        try {
            return List.copyOf(((DesktopWindowDefinition)window.apiDefinition).controllerScrollRegions(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "controllerScrollRegions", "Window navigation callback failed", failure);
            return List.of();
        }
    }

    private void workspaceCreativeHotbar(ItemStack source, boolean fullStack) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null
                || !this.minecraft.player.isCreative() || !this.isCreativeCatalogStackActionable(source)) return;
        // Match the catalog's ordinary pickup behavior: an occupied cursor is cleared by
        // this press, and a subsequent fresh press may grant the selected catalog item.
        if (!this.sharedCarried.isEmpty()) {
            this.setCreativeSharedCarried(ItemStack.EMPTY, "controller-catalog-clear");
            return;
        }
        Inventory inventory = com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player);
        int requested = fullStack ? source.getMaxStackSize() : 1;
        // Prefer compatible existing stacks, then empty slots. Never replace an unrelated occupied slot.
        for (int pass = 0; pass < 2 && requested > 0; pass++) {
            for (int i = 0; i < HOTBAR_SLOT_COUNT && requested > 0; i++) {
                if (DesktopItemSourceLocks.isInventorySlotLocked(this.minecraft.player, i)) continue;
                ItemStack present = inventory.getItem(i);
                if (pass == 0 ? present.isEmpty() || !ItemStack.isSameItemSameComponents(present, source) : !present.isEmpty()) continue;
                int capacity = source.getMaxStackSize() - present.getCount();
                int add = Math.min(requested, capacity);
                if (add <= 0) continue;
                ItemStack replacement = source.copyWithCount(present.getCount() + add);
                inventory.setItem(i, replacement);
                this.minecraft.gameMode.handleCreativeModeItemAdd(replacement, 36 + i);
                requested -= add;
            }
        }
        this.minecraft.player.inventoryMenu.broadcastChanges();
    }

    private boolean workspaceCreativeHotbarDeleteTarget(InventoryWindow window, @Nullable SlotHit hit) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null
                || !this.minecraft.player.isCreative() || window == null || window.kind != WindowKind.CREATIVE
                || hit == null || hit.sessionId() != DesktopPackets.PLAYER_MENU_SESSION
                || hit.menu() != this.playerMenu() || hit.slot().container != com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player)
                || hit.slot().getContainerSlot() < 0 || hit.slot().getContainerSlot() >= HOTBAR_SLOT_COUNT
                || hit.slotId() != 36 + hit.slot().getContainerSlot()
                || DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, hit.slot())) return false;
        CreativeModeTab selected = this.selectedCreativeTab(window, false);
        return selected != null && !this.isCreativeInventoryTab(selected);
    }

    private boolean workspaceDeleteCreativeHotbar(InventoryWindow window, SlotHit hit) {
        if (!this.workspaceCreativeHotbarDeleteTarget(window, hit)) return false;
        if (hit.slot().hasItem()) {
            hit.slot().set(ItemStack.EMPTY);
            hit.slot().setChanged();
            // Creative inventory edits use the same native, server-validated slot packet
            // as catalog grants. Only the exact player hotbar slot can reach this branch.
            this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, hit.slotId());
            this.minecraft.player.inventoryMenu.broadcastChanges();
        }
        return true;
    }

    private List<DesktopWindowBounds> workspaceControlBounds(InventoryWindow window) {
        List<DesktopWindowBounds> result = new ArrayList<>();
        RecipeBookButtonRect toggle = this.recipeBookButtonRect(window);
        if (toggle != null) result.add(new DesktopWindowBounds(toggle.x(), toggle.y(),
            RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT));
        InventoryIncreaseButtonRect increase = this.increaseInventoryButtonRect(window);
        if (increase != null) result.add(new DesktopWindowBounds(increase.x(), increase.y(), SLOT_SIZE, SLOT_SIZE));
        AbstractContainerMenu menu = window.containerMenu();
        if (window.kind == WindowKind.CREATIVE) {
            CreativeSearchRect search = this.creativeSearchRect(window);
            if (search != null) result.add(new DesktopWindowBounds(search.x(), search.y(), search.width(), search.height()));
            int maxPage = this.creativeTabLayout().maxPage();
            if (maxPage > 0) for (int direction : new int[] {-1, 1}) {
                if (!this.canChangeCreativeTabPage(window, direction, maxPage)) continue;
                CreativeTabPageButtonRect page = this.creativeTabPageButtonRect(window, this.titleBarLayout(window), direction);
                result.add(new DesktopWindowBounds(page.x(), page.y(), page.width(), page.height()));
            }
            CreativeModeTab selected = this.selectedCreativeTab(window);
            if (selected != null && this.isCreativeInventoryTab(selected)) result.add(new DesktopWindowBounds(
                creativePanelX(window) + CREATIVE_DELETE_SLOT_X, creativePanelY(window) + CREATIVE_DELETE_SLOT_Y, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE));
        }
        if (menu instanceof StonecutterMenu stonecutter) {
            for (int i = 0; i < STONECUTTER_VISIBLE_RECIPES && window.stonecutterScroll * STONECUTTER_RECIPE_COLUMNS + i < stonecutter.getRecipes().size(); i++) {
                result.add(new DesktopWindowBounds(stonecutterContentX(window) + STONECUTTER_RECIPE_GRID_X + i % STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_BUTTON_WIDTH,
                    stonecutterContentY(window) + STONECUTTER_RECIPE_GRID_Y + i / STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_BUTTON_HEIGHT,
                    STONECUTTER_RECIPE_BUTTON_WIDTH, STONECUTTER_RECIPE_BUTTON_HEIGHT));
            }
        } else if (menu instanceof LoomMenu loom && this.shouldDisplayLoomPatterns(loom)) {
            for (int i = 0; i < LOOM_VISIBLE_PATTERNS && window.loomScroll * LOOM_PATTERN_COLUMNS + i < loom.getSelectablePatterns().size(); i++) {
                result.add(new DesktopWindowBounds(loomContentX(window) + LOOM_PATTERN_GRID_X + i % LOOM_PATTERN_COLUMNS * LOOM_PATTERN_BUTTON_SIZE,
                    loomContentY(window) + LOOM_PATTERN_GRID_Y + i / LOOM_PATTERN_COLUMNS * LOOM_PATTERN_BUTTON_SIZE,
                    LOOM_PATTERN_BUTTON_SIZE, LOOM_PATTERN_BUTTON_SIZE));
            }
        } else if (menu instanceof DesktopMerchantAccess merchant) {
            for (int i = 0; i < MERCHANT_VISIBLE_TRADES && window.merchantScroll + i < merchant.desktopOffers().size(); i++) {
                result.add(new DesktopWindowBounds(merchantContentX(window) + MERCHANT_TRADE_LIST_X,
                    merchantContentY(window) + MERCHANT_TRADE_LIST_Y + i * MERCHANT_TRADE_ROW_HEIGHT, MERCHANT_TRADE_LIST_WIDTH, MERCHANT_TRADE_ROW_HEIGHT));
            }
        } else if (menu instanceof EnchantmentMenu enchantment) {
            for (int i = 0; i < 3; i++) if (enchantment.costs[i] > 0) result.add(new DesktopWindowBounds(
                enchantmentContentX(window) + ENCHANTMENT_BUTTON_X, enchantmentContentY(window) + ENCHANTMENT_BUTTON_Y + i * ENCHANTMENT_BUTTON_HEIGHT,
                ENCHANTMENT_BUTTON_WIDTH, ENCHANTMENT_BUTTON_HEIGHT));
        } else if (menu instanceof AnvilMenu) {
            result.add(new DesktopWindowBounds(anvilContentX(window) + ANVIL_TEXT_FIELD_X, anvilContentY(window) + ANVIL_TEXT_FIELD_Y,
                ANVIL_TEXT_FIELD_WIDTH, ANVIL_TEXT_FIELD_HEIGHT));
        } else if (menu instanceof BeaconMenu beacon) {
            int x = beaconContentX(window), y = beaconContentY(window);
            for (int tier = 0; tier < Math.min(3, Math.min(beacon.getLevels(), BeaconBlockEntity.BEACON_EFFECTS.size())); tier++) {
                List<Holder<MobEffect>> effects = BeaconBlockEntity.BEACON_EFFECTS.get(tier);
                int rowWidth = effects.size() * BEACON_BUTTON_SIZE + Math.max(0, effects.size() - 1) * BEACON_BUTTON_GAP;
                int rowX = x + BEACON_PRIMARY_BUTTON_BASE_X + (2 * BEACON_BUTTON_SIZE + BEACON_BUTTON_GAP - rowWidth) / 2;
                for (int i = 0; i < effects.size(); i++) result.add(new DesktopWindowBounds(rowX + i * BEACON_BUTTON_STEP_X,
                    y + BEACON_PRIMARY_BUTTON_BASE_Y + tier * BEACON_BUTTON_STEP_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE));
            }
            if (beacon.getLevels() >= 4) {
                result.add(new DesktopWindowBounds(x + BEACON_SECONDARY_BUTTON_X, y + BEACON_SECONDARY_BUTTON_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE));
                if (window.beaconPrimary != null) result.add(new DesktopWindowBounds(x + BEACON_UPGRADE_BUTTON_X,
                    y + BEACON_SECONDARY_BUTTON_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE));
            }
            if (this.canConfirmBeacon(beacon, window)) result.add(new DesktopWindowBounds(x + BEACON_CONFIRM_X,
                y + BEACON_CONFIRM_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE));
            result.add(new DesktopWindowBounds(x + BEACON_CANCEL_X, y + BEACON_CANCEL_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE));
        }
        result.addAll(this.recipeBookControlBounds(window));
        result.addAll(this.apiTextInputBounds(window));
        if (window.kind == WindowKind.JEI && this.jeiAccess().isAvailable()) result.addAll(this.workspaceRecipeBrowserControls(window));
        // Reuse the committed public surface, including native tabs and virtual/ghost slots.
        // These rectangles navigate the pointer only; the owning definition still handles
        // clicks, so a virtual entry can never become an ordinary inventory slot.
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            if (region.interactive() && region.width() > 0 && region.height() > 0
                    && (region.role() == DesktopHitRole.CONTROL || region.role() == DesktopHitRole.SLOT)) {
                result.add(new DesktopWindowBounds(window.x + region.x(), window.y + region.y(), region.width(), region.height()));
            }
        }
        return List.copyOf(new LinkedHashSet<>(result));
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    private List<DesktopWindowBounds> apiTextInputBounds(InventoryWindow window) {
        if(window.apiDefinition==null) return List.of();
        try {return List.copyOf(((DesktopWindowDefinition)window.apiDefinition).textInputBounds(this.apiContext(window,null,Integer.MIN_VALUE,Integer.MIN_VALUE)));}
        catch(RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,window.debugName(),"textInputBounds","Window editor geometry callback failed",failure);
            return List.of();
        }
    }

    /** Core owns these browser layouts; providers retain every recipe/virtual ingredient action. */
    private List<DesktopWindowBounds> workspaceRecipeBrowserControls(InventoryWindow window) {
        List<DesktopWindowBounds> result=new ArrayList<>();
        java.util.function.Consumer<JeiRecipeButtonRect> add=rect -> result.add(new DesktopWindowBounds(rect.x(),rect.y(),rect.width(),rect.height()));
        if(window.jeiMode==RecipeBrowserMode.INGREDIENTS) {
            var tabs=this.jeiAccess().tabs();
            int visible=this.jeiVisibleIngredientTabCount(window,tabs);
            for(int i=0;i<visible;i++) result.add(new DesktopWindowBounds(jeiRecipeTopTabsX(window)+i*(JEI_RECIPE_TAB_SIZE+JEI_RECIPE_TAB_GAP),
                jeiRecipeTopTabsY(window),JEI_RECIPE_TAB_SIZE,JEI_RECIPE_TAB_SIZE));
            result.add(new DesktopWindowBounds(this.jeiSearchX(window),this.jeiSearchY(window),this.jeiSearchWidth(window),JEI_SEARCH_HEIGHT));
            add.accept(this.jeiDefaultTabButtonRect(window));
            int count=this.jeiVisibleEntries(window,false).size(),first=window.jeiScrollRow*JEI_GRID_COLUMNS;
            for(int i=0;i<JEI_GRID_ROWS*JEI_GRID_COLUMNS && first+i<count;i++) result.add(new DesktopWindowBounds(
                this.jeiGridX(window)+i%JEI_GRID_COLUMNS*SLOT_SIZE,this.jeiGridY(window)+i/JEI_GRID_COLUMNS*SLOT_SIZE,SLOT_ITEM_SIZE,SLOT_ITEM_SIZE));
        } else {
            int count=Math.min(this.jeiRecipeTabsPerPage(window),window.jeiRecipeCategories.size()-window.jeiCategoryTabPage*this.jeiRecipeTabsPerPage(window));
            for(int i=0;i<count;i++) result.add(new DesktopWindowBounds(this.jeiRecipeTabsX(window)+i*(JEI_RECIPE_TAB_SIZE+JEI_RECIPE_TAB_GAP),
                this.jeiRecipeTabsY(window),JEI_RECIPE_TAB_SIZE,JEI_RECIPE_TAB_SIZE));
            for(JeiRecipeButton button:JeiRecipeButton.values()) {
                if((button==JeiRecipeButton.PREVIOUS_CATEGORY_TAB_PAGE || button==JeiRecipeButton.NEXT_CATEGORY_TAB_PAGE)
                        && !this.hasRecipeBrowserCategoryTabPages(window)) continue;
                add.accept(this.jeiRecipeButtonRect(window,button));
            }
            for(JeiRecipeOptionButton option:JeiRecipeOptionButton.values()) add.accept(this.jeiRecipeOptionButtonRect(window,option));
            var category=this.selectedRecipeBrowserCategory(window);
            if(category!=null) for(var placement:this.visibleJeiRecipePlacements(window,category)) {
                result.addAll(this.jeiAccess().recipeIngredientBounds(placement.recipe(),placement.x(),placement.y()));
                if(this.jeiAccess().canBookmarkRecipe(placement.recipe())) add.accept(this.jeiRecipeBookmarkButtonRect(placement));
                var transfer=this.jeiRecipeTransferTargetFor(this.jeiAccess(),placement.recipe());
                if(transfer!=null && this.jeiRecipeTransferAvailability(transfer).craftable()) add.accept(this.jeiRecipeTransferButtonRect(placement,transfer.plan()));
            }
        }
        return List.copyOf(result);
    }

    private List<DesktopWindowBounds> recipeBookControlBounds(InventoryWindow window) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) return List.of();
        this.updateRecipeBookPosition(window, recipeBook);
        RecipeBookComponentAccessor book = (RecipeBookComponentAccessor) recipeBook;
        RecipeBookPageAccessor page = (RecipeBookPageAccessor) book.salts_inventory_update$getRecipeBookPage();
        var overlay = page.salts_inventory_update$getOverlay();
        List<DesktopWindowBounds> result = new ArrayList<>();
        java.util.function.Consumer<AbstractWidget> collect = widget -> {
            if (widget != null && widget.visible && widget.active && widget.getWidth() > 0 && widget.getHeight() > 0) {
                result.add(new DesktopWindowBounds(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()));
            }
        };
        if (overlay.isVisible()) {
            // Vanilla consumes clicks inside an expanded choice panel before the underlying page.
            ((OverlayRecipeComponentAccessor) overlay).salts_inventory_update$getRecipeButtons().forEach(collect);
        } else {
            collect.accept(book.salts_inventory_update$getSearchBox());
            collect.accept(book.salts_inventory_update$getFilterButton());
            book.salts_inventory_update$getTabButtons().forEach(collect);
            page.salts_inventory_update$listButtons(collect);
            collect.accept(page.salts_inventory_update$getForwardButton());
            collect.accept(page.salts_inventory_update$getBackButton());
        }
        return List.copyOf(result);
    }

    private boolean recipeBookButtonContains(InventoryWindow window, double mouseX, double mouseY) {
        if (this.builtinOwnsPoint(window, mouseX, mouseY)) return false;
        RecipeBookButtonRect rect = this.recipeBookButtonRect(window);
        return rect != null && contains(mouseX, mouseY, rect.x(), rect.y(), RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT);
    }

    private @Nullable RecipeBookButtonRect recipeBookButtonRect(InventoryWindow window) {
        if (window.builtinAttachments.stream().anyMatch(DesktopBuiltinAttachment::isolatesContent)) return null;
        if (window.kind == WindowKind.CHARACTER) for (var attachment : this.builtinAttachments(window)) {
            var bounds = attachment.recipeBookButtonBounds(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            if (bounds.isPresent()) { var rect = (DesktopWindowBounds) bounds.get(); return new RecipeBookButtonRect(rect.x(), rect.y()); }
        }
        if (this.contextualRecipePresentation && this.externallyPresented()) return null;
        // Native hosts paint and route their own controls. A built-in toggle at
        // vanilla coordinates can otherwise steal clicks from a moved output.
        if (window.apiDefinition instanceof com.salts_inventory_update.client.automatic.AutomaticNativeWindow) return null;

        if (window.kind == WindowKind.CHARACTER && this.vanillaRecipeBookMenu(window) != null) {
            int contentX = characterContentX(window);
            int contentY = characterContentY(window);
            return new RecipeBookButtonRect(contentX + CHARACTER_RECIPE_BUTTON_X, contentY + CHARACTER_RECIPE_BUTTON_Y);
        }
        if (window.containerMenu() instanceof CraftingMenu) {
            int contentX = craftingTableContentX(window);
            int contentY = craftingTableContentY(window);
            return new RecipeBookButtonRect(contentX + CRAFTING_TABLE_RECIPE_BUTTON_X, contentY + CRAFTING_TABLE_RECIPE_BUTTON_Y);
        }
        if (window.containerMenu() instanceof AbstractFurnaceMenu) {
            int contentX = furnaceContentX(window);
            int contentY = furnaceContentY(window);
            return new RecipeBookButtonRect(contentX + FURNACE_RECIPE_BUTTON_X, contentY + FURNACE_RECIPE_BUTTON_Y);
        }
        return null;
    }

    private boolean toggleRecipeBook(InventoryWindow window) {
        // Lazy initialization can restore the player's saved open state. Toggle the
        // state displayed before initialization, so the first click always works.
        boolean shouldOpen = this.visibleRecipeBook(window) == null;
        RecipeBookComponent recipeBook = this.recipeBook(window);
        if (recipeBook == null) {
            return false;
        }
        this.updateRecipeBookPosition(window, recipeBook);
        if (recipeBook.isVisible() != shouldOpen) {
            recipeBook.toggleVisibility();
        }
        DesktopDebug.trace("client recipe book toggle desktop={} window={} visible={}", this.desktopId, window.debugName(), recipeBook.isVisible());
        return true;
    }

    private boolean recipeBookMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) {
            return false;
        }

        this.updateRecipeBookPosition(window, recipeBook);
        int previousTarget = this.recipePlacementSessionId;
        this.recipePlacementSessionId = window.sessionId();
        try {
            boolean consumed = recipeBook.mouseClicked(event.x(), event.y(), event.button());
            DesktopDebug.trace("client recipe book click desktop={} window={} button={} consumed={}", this.desktopId, window.debugName(), event.button(), consumed);
            return consumed;
        } finally {
            this.recipePlacementSessionId = previousTarget;
        }
    }

    private boolean recipeBookMouseDragged(InventoryWindow window, MouseButtonEvent event, double dx, double dy) {
        RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
        if (recipeBook == null) {
            return false;
        }

        this.updateRecipeBookPosition(window, recipeBook);
        return recipeBook.mouseDragged(event.x(), event.y(), event.button(), dx, dy);
    }

    private boolean handleRecipeBookKey(KeyEvent event) {
        InventoryWindow textWindow = this.activeRecipeBookSearchWindow();
        if (textWindow != null) {
            RecipeBookComponent recipeBook = textWindow.recipeBook;
            if (recipeBook != null) {
                recipeBook.keyPressed(event.key(), event.scancode(), event.modifiers());
            }
            return true;
        }

        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
            if (recipeBook != null && recipeBook.keyPressed(event.key(), event.scancode(), event.modifiers())) {
                return true;
            }
        }
        return false;
    }

    private boolean handleRecipeBookKeyRelease(KeyEvent event) {
        InventoryWindow textWindow = this.activeRecipeBookSearchWindow();
        if (textWindow != null) {
            RecipeBookComponent recipeBook = textWindow.recipeBook;
            if (recipeBook != null) {
                recipeBook.keyReleased(event.key(), event.scancode(), event.modifiers());
            }
            return true;
        }

        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
            if (recipeBook != null && recipeBook.keyReleased(event.key(), event.scancode(), event.modifiers())) {
                return true;
            }
        }
        return false;
    }

    private boolean handleRecipeBookChar(CharacterEvent event) {
        InventoryWindow textWindow = this.activeRecipeBookSearchWindow();
        if (textWindow != null) {
            RecipeBookComponent recipeBook = textWindow.recipeBook;
            return recipeBook != null && recipeBook.charTyped(event.codepoint(), event.modifiers());
        }

        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
            if (recipeBook != null && recipeBook.charTyped(event.codepoint(), event.modifiers())) {
                return true;
            }
        }
        return false;
    }

    private @Nullable InventoryWindow activeRecipeBookSearchWindow() {
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            RecipeBookComponent recipeBook = this.visibleRecipeBook(window);
            if (recipeBook == null) {
                continue;
            }

            EditBox searchBox = ((RecipeBookComponentAccessor) recipeBook).salts_inventory_update$getSearchBox();
            if (searchBox != null && searchBox.isFocused()) {
                return window;
            }
        }
        return null;
    }



    private int uiColor(int color) {
        return color;
    }

    private static float currentGuiAlpha() {
        return (currentGuiTint >>> 24) / 255.0F;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void renderApiDecoration(GuiGraphicsExtractor graphics, InventoryWindow window,
                                      TitleBarLayout layout, int mouseX, int mouseY) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        List<DesktopControlState> controls = new ArrayList<>();
        boolean active = this.windowAt(mouseX, mouseY) == window;
        InventoryWindow modal = this.apiModalWindow();
        for (ControlRect rect : layout.controls()) {
            boolean hovered = active && rect.contains(mouseX, mouseY);
            controls.add(new DesktopControlState(DesktopWindowControl.valueOf(rect.control().name()),
                new DesktopWindowBounds(rect.x(), rect.y(), rect.width(), rect.height()), hovered,
                hovered && this.pressedControlWindow == window && this.pressedControl == rect.control(),
                modal == null || modal == window, this.isControlActive(window, rect.control())));
        }
        if (this.canResizeWindow(window) && window.apiChrome.resizeGripSize() > 0) {
            int size = window.apiChrome.resizeGripSize();
            int x = window.x + window.width - size - 1, y = window.y + window.height - size - 1;
            controls.add(new DesktopControlState(DesktopWindowControl.RESIZE_GRIP,
                new DesktopWindowBounds(x, y, size, size), active && contains(mouseX, mouseY, x, y, size, size),
                this.resizingWindow == window, modal == null || modal == window, false));
        }
        try {
            window.apiDecoration.render(this.apiContext(window, graphics, mouseX, mouseY), List.copyOf(controls));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "decoration", "Decoration renderer failed", failure);
        }
    }

    private void renderControls(GuiGraphicsExtractor graphics, InventoryWindow window, TitleBarLayout layout, int mouseX, int mouseY) {
        for (ControlRect rect : layout.controls()) {
            this.renderControlButton(graphics, window, rect.control(), rect.x(), rect.y(), mouseX, mouseY);
        }
    }

    private void renderControlButton(GuiGraphicsExtractor graphics, InventoryWindow window, WindowControl control, int x, int y, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, x, y, CONTROL_SIZE, CONTROL_SIZE);
        boolean pressed = this.pressedControlWindow == window && this.pressedControl == control && hovered;
        boolean toggled = this.isControlActive(window, control);
        int row = pressed || toggled && control != WindowControl.LOCK ? 2 : hovered ? 1 : 0;
        blitWindowControl(graphics, x, y, controlTextureColumn(window, control), row, CONTROL_SIZE, CONTROL_SIZE);
    }

    // Keep these low-resolution glyphs distinct from panel artwork for GUI shader exclusions.
    private static void blitWindowControl(GuiGraphicsExtractor graphics, int x, int y, int column, int row,
                                          int width, int height) {
        graphics.unwrap().blit(WINDOW_CONTROLS_TEXTURE, x, y, width, height,
            (float) (column * CONTROL_SIZE), (float) (row * CONTROL_SIZE),
            CONTROL_SIZE, CONTROL_SIZE, CONTROL_TEXTURE_WIDTH, CONTROL_TEXTURE_HEIGHT);
    }

    private int controlTextureColumn(InventoryWindow window, WindowControl control) {
        return switch (control) {
            case SORT_WINDOWS -> this.isShiftHeld() ? FORCE_SORT_CONTROL_TEXTURE_COLUMN : SORT_CONTROL_TEXTURE_COLUMN;
            case SORT_INVENTORY -> INVENTORY_SORT_CONTROL_TEXTURE_COLUMN;
            case FOCUS -> 0;

            case CLOSE -> this.maximizeModifierHeld() && this.canMaximize(window) ? 12 : 2;
            case ELLIPSIS -> 3;
            case LINK -> LINK_CONTROL_TEXTURE_COLUMN;
            case LOCK -> window.locked ? 5 : 4;
            case PIN -> switch (window.pinMode) {
                case UNPINNED -> 6;
                case PINNED -> 7;

            };
        };
    }

    private TitleBarLayout titleBarLayout(InventoryWindow window) {
        Component titleBarTitle = this.titleBarTitle(window);
        List<WindowControl> fullControls = this.sortControls(window, this.fullTitleControls()).stream()
            .filter(control -> this.apiControlAllowed(window, control)).toList();
        boolean compact = window.apiChrome.titleLeftPadding() + TITLE_TO_CONTROLS_GAP + this.font.width(titleBarTitle)
            + window.apiChrome.controlsWidth(fullControls.size()) > window.width;
        List<WindowControl> controls = compact ? COMPACT_TITLE_CONTROLS.stream()
            .filter(control -> this.apiControlAllowed(window, control)).toList() : fullControls;
        int availableTitleWidth = Math.max(0, window.width - window.apiChrome.titleLeftPadding()
            - TITLE_TO_CONTROLS_GAP - window.apiChrome.controlsWidth(controls.size()));
        String title = this.truncatedTitle(titleBarTitle.getString(), availableTitleWidth);
        return new TitleBarLayout(title, this.controlRects(window, controls), compact);
    }

    private Component titleBarTitle(InventoryWindow window) {
        Component apiTitle = this.apiTitle(window);
        if (apiTitle != null) {
            return apiTitle;
        }

        AbstractContainerMenu menu = window.containerMenu();
        return menu == null ? window.title : this.vanillaTitleBarTitle(menu, window.title);
    }

    private Component vanillaTitleBarTitle(AbstractContainerMenu menu, Component fallback) {
        if (menu instanceof DesktopMerchantAccess) {
            // Its Trades caption shares a content heading line with name/level.
            return fallback;
        }
        if (menu instanceof SmithingMenu) {
            return Component.literal("Smithing");
        }
        if (menu instanceof GrindstoneMenu) {
            return Component.translatable("block.minecraft.grindstone");
        }
        if (menu instanceof StonecutterMenu) {
            return Component.translatable("block.minecraft.stonecutter");
        }
        if (menu instanceof LoomMenu) {
            return Component.translatable("block.minecraft.loom");
        }
        if (menu instanceof AnvilMenu) {
            return Component.translatable("block.minecraft.anvil");
        }
        if (menu instanceof CrafterMenu) {
            return Component.translatable("block.minecraft.crafter");
        }
        if (menu instanceof BeaconMenu) {
            return Component.translatable("block.minecraft.beacon");
        }
        if (menu instanceof BrewingStandMenu) {
            return Component.translatable("block.minecraft.brewing_stand");
        }
        if (menu instanceof CartographyTableMenu) {
            return Component.translatable("block.minecraft.cartography_table");
        }

        return fallback;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable Component apiTitle(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return null;
        if (window.apiDefinition == null) {
            return null;
        }

        try {
            return ((DesktopWindowDefinition) window.apiDefinition).title(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api title failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "title", "Window callback failed", exception);
            return null;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private DesktopWindowSize apiMinSize(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return DesktopWindowSize.of(Math.max(1, window.width), Math.max(1, window.height));
        if (window.apiDefinition == null) {
            return DesktopWindowSize.of(Math.max(1, window.width), Math.max(1, window.height));
        }

        try {
            return java.util.Objects.requireNonNull(((DesktopWindowDefinition) window.apiDefinition).minSize(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)), "minSize");
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api min size failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "min", "Window callback failed", exception);
            return DesktopWindowSize.of(Math.max(1, window.width), Math.max(1, window.height));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable DesktopWindowSize apiMaxSize(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return null;
        if (window.apiDefinition == null) return null;
        try {
            return ((DesktopWindowDefinition) window.apiDefinition).maxSize(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "maxSize", "Window size callback failed", failure);
            return DesktopWindowSize.of(Math.max(1, window.width), Math.max(1, window.height));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable DesktopResizePolicy apiResizePolicy(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return DesktopResizePolicy.FIXED;
        if (window.apiDefinition == null) {
            return null;
        }

        try {
            return ((DesktopWindowDefinition) window.apiDefinition).resizePolicy(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api resize policy failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "resize", "Window callback failed", exception);
            return DesktopResizePolicy.FIXED;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable DesktopWindowSize apiSnapSize(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return null;
        if (window.apiDefinition == null) {
            return null;
        }

        try {
            return ((DesktopWindowDefinition) window.apiDefinition).snapSize(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api snap size failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "snap", "Window callback failed", exception);
            return null;
        }
    }

    private static DesktopWorkspaceWindow.Kind attachmentKind(InventoryWindow window) {
        if (window.kind == WindowKind.CHARACTER) return DesktopWorkspaceWindow.Kind.CHARACTER;
        if (window.kind == WindowKind.INVENTORY || window.kind == WindowKind.CREATIVE)
            return DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY;
        if (window.kind == WindowKind.CONTAINER && window.session != null) {
            var menu = window.containerMenu();
            if (menu instanceof CraftingMenu && window.apiDefinition == null) return DesktopWorkspaceWindow.Kind.CRAFTING;
            if (menu != null && DesktopSortSlots.isStorage(menu)) return DesktopWorkspaceWindow.Kind.STORAGE;
        }
        return DesktopWorkspaceWindow.Kind.OTHER;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiOpened(InventoryWindow window) {
        this.enforceApiOptions(window);
        if (window.apiDisposed) return false;
        var kind = attachmentKind(window);
        if (window.builtinAttachments.isEmpty() && kind != DesktopWorkspaceWindow.Kind.OTHER) {
            var menu = kind == DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY || kind == DesktopWorkspaceWindow.Kind.CHARACTER
                ? this.playerMenu() : window.containerMenu();
            window.builtinAttachments = DesktopClientApi.createBuiltinAttachments(kind, menu);
            for (var attachment : window.builtinAttachments) {
                attachment.opened(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
                if (window.apiDisposed) return false;
            }
            if (!window.builtinAttachments.isEmpty()) this.clampWindowIntoDesktop(window);
        }
        if (window.apiDefinition == null) {
            return true;
        }

        try {
            ((DesktopWindowDefinition) window.apiDefinition).opened(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                if (!window.apiDisposed) this.notifyApiWindowState(window);
            }
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api opened failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "opened", "Window callback failed", exception);
        }
        return !window.apiDisposed;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiClosed(InventoryWindow window) {
        if (window.apiDisposed) return;
        // Invalidate the handle before any callbacks can re-enter the close path.
        window.apiDisposed = true;
        this.workspaceProtectedWindows.remove(window.apiInstanceId);
        if (this.workspaceLastPointerWindow == window) this.workspaceLastPointerWindow = null;
        if (this.workspacePointerWindow == window) this.workspacePointerWindow = null;
        this.clearPopupStateFor(window);
        if (this.movingWindow == window) this.movingWindow = null;
        if (this.resizingWindow == window) this.resizingWindow = null;
        if (this.mouseTweaksState != null && window.session != null) {
            this.mouseTweaksState.forgetSession(window.session.sessionId());
        }
        if (window.apiTasks != null) window.apiTasks.close();
        for (var child : List.copyOf(this.windows)) if (child.apiAttachment != null
            && child.apiAttachment.owner().equals(window.apiInstanceId)) this.closeWindow(child, "attachment-owner-closed", true);
        this.cancelApiPointerCapture(window);
        if (window == this.apiKeyboardFocusWindow) this.setApiKeyboardFocus(null);
        for (var attachment : window.builtinAttachments) {
            try {
                attachment.closed(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    attachment.getClass().getName(), "attachment-closed", "Attachment cleanup failed", failure);
            }
        }
        window.builtinAttachments = List.of();
        this.windows.remove(window);
        if (window.apiDefinition == null) {
            return;
        }

        this.notifyApiWindowState(window);
        window.apiClosedDelivered = true;
        try {
            ((DesktopWindowDefinition) window.apiDefinition).closed(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api closed failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "closed", "Window callback failed", exception);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiMoved(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        if (window.apiDefinition == null) {
            return;
        }

        try {
            this.notifyApiEnvironment(window);
            if (window.apiClosedDelivered || window.apiDisposed) return;
            ((DesktopWindowDefinition) window.apiDefinition).moved(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api moved failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "moved", "Window callback failed", exception);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiResized(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        if (window.apiDefinition == null) {
            return;
        }

        try {
            this.notifyApiEnvironment(window);
            if (window.apiClosedDelivered || window.apiDisposed) return;
            ((DesktopWindowDefinition) window.apiDefinition).resized(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api resized failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "resized", "Window callback failed", exception);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiFocusChanged(InventoryWindow window, boolean focused) {
        if (window.apiClosedDelivered || window.apiDisposed) return;
        if (window.apiDefinition == null) {
            return;
        }

        try {
            ((DesktopWindowDefinition) window.apiDefinition).focusChanged(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), focused);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api focusChanged failed desktop={} window={} focused={} reason={}", this.desktopId, window.debugName(), focused, exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "focusChanged", "Window callback failed", exception);
        }
    }





    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiTick(InventoryWindow window) {
        if (window.apiClosedDelivered || window.apiDisposed) return true;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            this.notifyApiEnvironment(window);
            if (window.apiDisposed || !this.windows.contains(window)) return true;
            ((DesktopWindowDefinition) window.apiDefinition).tick(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            if (!this.windows.contains(window)) return true;
            if (window.apiDefinition instanceof DesktopWindowPresentation internalDefinition) {
                DesktopWindowSize desired = internalDefinition.desiredWindowSize(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
                if (desired != null) {
                    this.applyInternalWindowSize(window, desired);
                }
                this.commitApiSurface(window);
                this.clampInternalWindowRegions(window);
            } else {
                this.commitApiSurface(window);
            }
            this.notifyApiWindowState(window);
            return true;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api tick failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "tick", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiAppendTooltip(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        for (var attachment : this.builtinAttachments(window)) if (attachment.appendTooltip(
            this.apiContext(window, graphics, mouseX, mouseY), mouseX, mouseY)) return true;
        if (window.apiClosedDelivered || window.apiDisposed) return false;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            return ((DesktopWindowDefinition) window.apiDefinition).appendTooltip(this.apiContext(window, graphics, mouseX, mouseY), mouseX, mouseY);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api tooltip failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "tooltip", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiUpdateTooltipState(
        InventoryWindow window,
        int mouseX,
        int mouseY,
        boolean active
    ) {
        if (!(window.apiDefinition instanceof DesktopWindowPresentation internalDefinition)
           ) {
            return;
        }

        try {
            internalDefinition.updateTooltipState(
                this.apiContext(window, null, mouseX, mouseY),
                mouseX,
                mouseY,
                active && !window.persistentHidden && !window.companionHidden
            );
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "client internal api tooltip state failed desktop={} window={} reason={}",
                this.desktopId,
                window.debugName(),
                exception.toString()
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<DesktopWindowRegion> apiExternalRegions(InventoryWindow window) {
        if (window.builtinAttachments.isEmpty()) return window.apiSurface.regions();
        List<DesktopWindowRegion> regions = new ArrayList<>(window.apiSurface.regions());
        for (var attachment : this.builtinAttachments(window))
            regions.addAll(attachment.regions(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)));
        return List.copyOf(regions);
    }

    private boolean apiExternalRegionContains(InventoryWindow window, double mouseX, double mouseY) {
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            if (region != null && region.interactive() && region.contains(window.x, window.y, mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    private boolean apiExternalRegionOccludes(InventoryWindow window, double mouseX, double mouseY) {
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            if (region != null
                && (region.visual() || region.interactive())
                && region.contains(window.x, window.y, mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasInternalExternalRegions(InventoryWindow window) {
        for (DesktopWindowRegion region : this.apiExternalRegions(window)) {
            if (region != null
                && region.constrainsWindow()
                && region.width() > 0
                && region.height() > 0) {
                return true;
            }
        }
        return false;
    }

    private void clampInternalWindowRegions(InventoryWindow window) {
        if (this.hasInternalExternalRegions(window)) {
            this.clampWindowIntoDesktop(window, 0);
        }
    }

    private void constrainResizedWindowIntoDesktop(InventoryWindow window, int minWidth, int minHeight) {
        if (window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP) {
            this.clampWindowIntoDesktop(window, 0);
            return;
        }
        if (!this.hasInternalExternalRegions(window)) {
            this.clampWindowIntoDesktop(window, 0);
            return;
        }

        for (int pass = 0; pass < 3; pass++) {
            WindowBounds bounds = this.visibleWindowBounds(window);
            int widthOverflow = Math.max(
                Math.max(0, bounds.width() - this.desktopWidth()),
                Math.max(0, bounds.right() - this.desktopWidth())
            );
            int heightOverflow = Math.max(
                Math.max(0, bounds.height() - this.desktopHeight()),
                Math.max(0, bounds.bottom() - this.desktopHeight())
            );
            if (widthOverflow == 0 && heightOverflow == 0) {
                break;
            }
            window.width = Math.max(minWidth, window.width - widthOverflow);
            window.height = Math.max(minHeight, window.height - heightOverflow);
        }
        this.clampWindowIntoDesktop(window, 0);
    }

    private void cancelApiInput(InventoryWindow window) {
        this.cancelApiInput(window, "author-layout-change");
    }

    private void cancelApiInput(InventoryWindow window, String reason) {
        window.apiInputRevision++;
        this.cancelApiPointerCapture(window);
        if (this.apiGestureOwner == window
            || this.apiGestureObservers != null && this.apiGestureObservers.contains(window))
            this.clearSlotInteractionState(reason);
        if (this.movingWindow == window) this.movingWindow = null;
        if (this.resizingWindow == window) this.resizingWindow = null;
    }

    private void captureApiPointer(InventoryWindow window, MouseButtonEvent event) {
        if (window.apiDisposed || window.apiPressCaptureRevision != window.apiInputRevision) return;
        if (this.apiPointerCaptureWindow != null) {
            this.cancelApiPointerCapture(this.apiPointerCaptureWindow);
        }
        this.apiPointerCaptureWindow = window;
        this.apiPointerCaptureButton = event.button();
        this.scrollingStorageWindow = null;
    }

    private boolean isApiPointerCaptureValid(InventoryWindow window) {
        return this.windows.contains(window)
            && !window.persistentHidden && !window.companionHidden
            && (window.apiDefinition != null || !window.builtinAttachments.isEmpty())
            && (this.apiModalWindow() == null || this.apiModalWindow() == window);
    }

    private void clearApiPointerCapture(@Nullable InventoryWindow window) {
        if (window == null || this.apiPointerCaptureWindow == window) {
            this.apiPointerCaptureWindow = null;
            this.apiPointerCaptureButton = -1;
        }
    }

    private void cancelApiPointerCapture(@Nullable InventoryWindow window) {
        if (this.apiPointerCaptureWindow == null
            || (window != null && this.apiPointerCaptureWindow != window)) {
            return;
        }

        InventoryWindow capturedWindow = this.apiPointerCaptureWindow;
        this.clearApiPointerCapture(capturedWindow);
        if (!capturedWindow.apiClosedDelivered) {
            this.apiCancelPointer(capturedWindow);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void apiCancelPointer(InventoryWindow window) {
        for (var attachment : this.builtinAttachments(window)) {
            try {
                attachment.cancelPointer(
                    this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
            } catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    attachment.getClass().getName(), "attachment-cancel", "Pointer cancellation failed", failure);
            }
        }
        if (!(window.apiDefinition instanceof DesktopWindowPresentation internalDefinition)
           ) {
            return;
        }
        try {
            internalDefinition.cancelPointer(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)
            );
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client internal api pointer cancel failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        window.apiPressCaptureRevision = window.apiInputRevision;
        for (var attachment : this.builtinAttachments(window)) if (attachment.mouseClicked(
            this.apiContext(window, null, (int) event.x(), (int) event.y()), event, doubleClick)) return true;
        if (window.apiClosedDelivered || window.apiDisposed) return false;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            window.apiPressCaptureRevision = window.apiInputRevision;
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).mouseClicked(this.apiContext(window, null, (int) event.x(), (int) event.y()), event, doubleClick);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api mouseClicked failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "mouseClicked", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiMouseReleased(InventoryWindow window, MouseButtonEvent event) {
        if (window.apiClosedDelivered || window.apiDisposed) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.mouseReleased(this.apiContext(window, null, (int) event.x(), (int) event.y()), event)) return true;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).mouseReleased(this.apiContext(window, null, (int) event.x(), (int) event.y()), event);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api mouseReleased failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "mouseReleased", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiMouseDragged(InventoryWindow window, MouseButtonEvent event, double dx, double dy) {
        if (window.apiClosedDelivered || window.apiDisposed) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.mouseDragged(this.apiContext(window, null, (int) event.x(), (int) event.y()), event, dx, dy)) return true;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).mouseDragged(this.apiContext(window, null, (int) event.x(), (int) event.y()), event, dx, dy);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api mouseDragged failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "mouseDragged", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiMouseScrolled(InventoryWindow window, double mouseX, double mouseY, double scrollX, double scrollY) {
        if (window.apiClosedDelivered || window.apiDisposed) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.mouseScrolled(this.apiContext(window, null, (int) mouseX, (int) mouseY), mouseX, mouseY, scrollX, scrollY)) return true;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).mouseScrolled(this.apiContext(window, null, (int) mouseX, (int) mouseY), mouseX, mouseY, scrollX, scrollY);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api mouseScrolled failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "mouseScrolled", "Window callback failed", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiKeyPressed(KeyEvent event) {
        InventoryWindow window = this.apiKeyboardFocusWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.companionHidden) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.keyPressed(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event)) return true;
        if (window.apiDefinition == null) return false;
        try {
            if (event != null && event.isEscape() && this.dismissApiEscape(window)) return true;
            if (event != null && event.key() == InputConstants.KEY_F10 && event.hasAltDown()
                && this.surfaceControlKeyboard(window, event)) return true;
            if (event != null && window.apiControlFocus != null) {
                if (this.surfaceControlKeyboard(window, event)) return true;
                if (event.key() == InputConstants.KEY_TAB) {
                    return ((DesktopWindowDefinition) window.apiDefinition).focusNext(
                        this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), !event.hasShiftDown());
                }
            }
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).keyPressed(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event);
            if (!handled && !window.apiDisposed && event != null && event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_TAB) {
                handled = ((DesktopWindowDefinition) window.apiDefinition).focusNext(
                    this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), !event.hasShiftDown());
            }
            if (!handled && !window.apiDisposed && event != null) handled = this.surfaceControlKeyboard(window, event);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "keyPressed", "Window input callback failed", failure);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiKeyReleased(KeyEvent event) {
        InventoryWindow window = this.apiKeyboardFocusWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.companionHidden) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.keyReleased(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event)) return true;
        if (window.apiDefinition == null) return false;
        try {
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).keyReleased(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "keyReleased", "Window input callback failed", failure);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiCharTyped(CharacterEvent event) {
        InventoryWindow window = this.apiKeyboardFocusWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.companionHidden) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.charTyped(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event)) return true;
        if (window.apiDefinition == null) return false;
        try {
            boolean handled = ((DesktopWindowDefinition) window.apiDefinition).charTyped(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), event);
            if (!window.apiDisposed) {
                this.commitApiSurface(window);
                this.notifyApiWindowState(window);
            }
            return handled;
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "charTyped", "Window input callback failed", failure);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean apiWantsTextInput() {
        InventoryWindow window = this.apiKeyboardFocusWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.companionHidden) return false;
        for (var attachment : this.builtinAttachments(window)) if (attachment.wantsTextInput(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE))) return true;
        if (window.apiDefinition == null) return false;
        try {
            return ((DesktopWindowDefinition) window.apiDefinition).wantsTextInput(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE));
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "wantsTextInput", "Window input callback failed", failure);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void applyCustomPayload(DesktopCustomPayload payload) {
        var embeddedSession = this.session(payload.sessionId());
        var embeddedHandler = embeddedSession == null ? null : DesktopClientApi.embeddedSessionHandler(embeddedSession.menu());
        if (embeddedHandler != null) {
            try { ((com.salts_inventory_update.api.client.desktop.DesktopEmbeddedSessionHandler) embeddedHandler)
                    .customPayload(embeddedSession.embeddedView(), payload.channel(), payload.data()); }
            catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    embeddedSession.sourceKey(), "embedded-payload", "Embedded session callback failed", failure);
            }
            return;
        }
        InventoryWindow window = this.windowForSession(payload.sessionId());
        if (window == null || window.apiDefinition == null) {
            DesktopDebug.trace("client custom payload dropped desktop={} session={} channel={} reason=no-api-window", this.desktopId, payload.sessionId(), payload.channel());
            return;
        }
        try {
            ((DesktopWindowDefinition) window.apiDefinition).customPayload(this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE), payload.channel(), payload.data());
        } catch (RuntimeException exception) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "custom", "Window callback failed", exception);
        }
    }

    public void applyGhostRecipe(DesktopGhostRecipePayload payload) {
        InventoryWindow window = this.windowForSession(payload.sessionId());
        if (window == null) {
            DesktopDebug.trace("client recipe ghost dropped desktop={} session={} reason=no-window", this.desktopId, payload.sessionId());
            return;
        }

        RecipeBookComponent recipeBook = window.recipeBook;
        if (recipeBook == null || !recipeBook.isVisible()) {
            DesktopDebug.trace("client recipe ghost dropped desktop={} session={} window={} reason=book-hidden", this.desktopId, payload.sessionId(), window.debugName());
            return;
        }

        if (this.minecraft == null || this.minecraft.level == null) {
            DesktopDebug.trace("client recipe ghost dropped desktop={} session={} reason=no-level", this.desktopId, payload.sessionId());
            return;
        }

        RecipeHolder<?> recipe = this.minecraft.level.getRecipeManager().byKey(payload.recipeId()).orElse(null);
        if (recipe == null) {
            DesktopDebug.trace("client recipe ghost dropped desktop={} session={} recipe={} reason=missing-recipe", this.desktopId, payload.sessionId(), payload.recipeId());
            return;
        }

        recipeBook.setupGhostRecipe(recipe, window.containerSlots());
        DesktopDebug.trace("client recipe ghost applied desktop={} session={} window={}", this.desktopId, payload.sessionId(), window.debugName());
    }



    private List<ControlRect> controlRects(InventoryWindow window, List<WindowControl> controls) {
        controls = controls.stream().filter(control -> this.apiControlAllowed(window, control)).toList();
        List<ControlRect> rects = new ArrayList<>();
        for (int i = 0; i < controls.size(); i++) {
            int fromRight = controls.size() - i;
            int x = window.x + window.width - fromRight * window.apiChrome.controlWidth()
                - fromRight * window.apiChrome.controlGap() - window.apiChrome.controlRightInset();
            rects.add(new ControlRect(controls.get(i), x, window.y + window.apiChrome.controlTopInset(),
                window.apiChrome.controlWidth(), window.apiChrome.controlHeight()));
        }

        return List.copyOf(rects);
    }

    private @Nullable WindowControl titleBarControlAt(InventoryWindow window, double mouseX, double mouseY) {
        var surfaceControl = this.surfaceControlAt(window, mouseX, mouseY);
        if (surfaceControl != null) return WindowControl.valueOf(surfaceControl.control().name());
        if (!window.isTopBar(mouseX, mouseY)) {
            return null;
        }

        return this.titleBarLayout(window).controlAt(mouseX, mouseY);
    }

    private DesktopWindowSize boundedApiSize(InventoryWindow window, DesktopWindowSize desired) {
        int minimumWidth = this.minResizableWidth(window), minimumHeight = this.minResizableHeight(window);
        DesktopWindowSize maximum = this.apiMaxSize(window);
        int width = Math.max(minimumWidth, desired.width()), height = Math.max(minimumHeight, desired.height());
        if (maximum != null) {
            width = Math.min(width, Math.max(minimumWidth, maximum.width()));
            height = Math.min(height, Math.max(minimumHeight, maximum.height()));
        }
        return DesktopWindowSize.of(width, height);
    }

    private void applyInternalWindowSize(InventoryWindow window, DesktopWindowSize desired) {
        if (window.apiDefinition != null) desired = this.boundedApiSize(window, desired);
        int maxWidth = Math.max(1, this.desktopWidth());
        int maxHeight = Math.max(1, this.desktopHeight());
        int requestedWidth = window.apiSurface.mode() == DesktopSurfaceMode.SALT
            ? Math.max(desired.width(), this.minimumTitleBarWidth(window.title)) : desired.width();
        int width = window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP
            ? requestedWidth : clamp(requestedWidth, 1, maxWidth);
        int height = window.apiSurface.viewportPolicy() != DesktopViewportPolicy.CLAMP
            ? desired.height() : clamp(desired.height(), 1, maxHeight);
        if (window.width == width && window.height == height) {
            return;
        }

        int oldWidth = window.width;
        int oldHeight = window.height;
        window.width = width;
        window.height = height;
        this.clampWindowIntoDesktop(window, 0);
        this.apiResized(window);
        DesktopDebug.trace(
            "client internal api resize desktop={} window={} old={}x{} new={}x{}",
            this.desktopId,
            window.debugName(),
            oldWidth,
            oldHeight,
            width,
            height
        );
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void applyInitialInternalWindowSize(InventoryWindow window) {
        if (!(window.apiDefinition instanceof DesktopWindowPresentation internalDefinition)
           ) {
            return;
        }

        try {
            DesktopWindowSize desired = internalDefinition.desiredWindowSize(
                this.apiContext(window, null, Integer.MIN_VALUE, Integer.MIN_VALUE)
            );
            if (desired != null) {
                this.applyInternalWindowSize(window, desired);
            }
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client initial internal api size failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
    }

    private @Nullable ControlHit windowControlAt(double mouseX, double mouseY) {
        ControlHit popupHit = this.popupControlAt(mouseX, mouseY);
        if (popupHit != null) {
            return popupHit;
        }
        if (this.popupContains(mouseX, mouseY)) {
            return null;
        }
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        WindowControl control = window == null ? null : this.titleBarControlAt(window, mouseX, mouseY);
        return control == null ? null : new ControlHit(window, control);
    }

    private void renderControlPopup(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        InventoryWindow window = this.popupWindow;
        if (window == null || !this.windows.contains(window)) {
            return;
        }

        PopupRect popupRect = this.popupRect(window);
        if (popupRect == null) {
            return;
        }

        renderNineSlice(graphics, WINDOW_TEXTURE, popupRect.x(), popupRect.y(), popupRect.width(), popupRect.height());
        for (ControlRect rect : this.popupControlRects(window, popupRect)) {
            this.renderControlButton(graphics, window, rect.control(), rect.x(), rect.y(), mouseX, mouseY);
        }
    }

    private @Nullable ControlHit popupControlAt(double mouseX, double mouseY) {
        InventoryWindow window = this.popupWindow;
        if (window == null || !this.windows.contains(window)) {
            return null;
        }

        WindowControl control = this.popupControlAt(window, mouseX, mouseY);
        return control == null ? null : new ControlHit(window, control);
    }

    private @Nullable WindowControl popupControlAt(InventoryWindow window, double mouseX, double mouseY) {
        if (this.popupWindow != window) {
            return null;
        }

        PopupRect popupRect = this.popupRect(window);
        if (popupRect == null) {
            return null;
        }

        for (ControlRect rect : this.popupControlRects(window, popupRect)) {
            if (rect.contains(mouseX, mouseY)) {
                return rect.control();
            }
        }

        return null;
    }

    private boolean popupContains(double mouseX, double mouseY) {
        InventoryWindow window = this.popupWindow;
        if (window == null) {
            return false;
        }

        PopupRect popupRect = this.popupRect(window);
        return popupRect != null && popupRect.contains(mouseX, mouseY);
    }

    private @Nullable PopupRect popupRect(InventoryWindow window) {
        // Management remains available even when the surface has no native title controls.
        ControlRect ellipsis = window.apiSurface.mode() == DesktopSurfaceMode.SALT
            ? this.titleBarLayout(window).controlRect(WindowControl.ELLIPSIS) : null;
        if (ellipsis == null && window.apiSurface.mode() == DesktopSurfaceMode.MOD_OWNED) {
            for (var control : window.apiSurfaceControls) {
                if (control.control() != DesktopWindowControl.ELLIPSIS) continue;
                var b = control.bounds();
                ellipsis = new ControlRect(WindowControl.ELLIPSIS, window.x + b.x(), window.y + b.y(), b.width(), b.height());
            }
        }
        List<WindowControl> controls = this.popupControls(window);
        int width = CONTROL_POPUP_PADDING * 2 + controls.size() * CONTROL_SIZE + Math.max(0, controls.size() - 1) * CONTROL_GAP;
        int height = CONTROL_POPUP_PADDING * 2 + CONTROL_SIZE;
        int anchorRight = ellipsis == null ? window.x + window.width : ellipsis.x() + ellipsis.width();
        int anchorBottom = ellipsis == null ? window.y + Math.min(window.height, CONTROL_SIZE)
            : ellipsis.y() + ellipsis.height();
        int x = clamp(anchorRight - width, 0, Math.max(0, this.desktopWidth() - width));
        int y = anchorBottom + 2;
        if (y + height > this.desktopHeight()) {
            y = Math.max(0, window.y - height - 2);
        }

        return new PopupRect(x, y, width, height);
    }

    private List<ControlRect> popupControlRects(InventoryWindow window, PopupRect popupRect) {
        List<ControlRect> rects = new ArrayList<>();
        int x = popupRect.x() + CONTROL_POPUP_PADDING;
        int y = popupRect.y() + CONTROL_POPUP_PADDING;
        for (WindowControl control : this.popupControls(window)) {
            rects.add(new ControlRect(control, x, y, CONTROL_SIZE, CONTROL_SIZE));
            x += CONTROL_SIZE + CONTROL_GAP;
        }

        return List.copyOf(rects);
    }

    private boolean isControlActive(InventoryWindow window, WindowControl control) {
        return switch (control) {
            case SORT_WINDOWS, SORT_INVENTORY -> false;
            case FOCUS -> window.focused;

            case ELLIPSIS -> this.popupWindow == window;
            case LINK -> this.isLinkOrigin(window);
            case PIN -> false;
            case LOCK -> false;
            case CLOSE -> false;
        };
    }

    private String truncatedTitle(String title, int availableWidth) {
        if (this.font.width(title) <= availableWidth) {
            return title;
        }

        String minimumTitle = minimumTitleText(title);
        if (this.font.width(minimumTitle) > availableWidth) {
            return minimumTitle;
        }

        String suffix = "...";
        for (int length = title.length(); length > 1; length--) {
            String candidate = title.substring(0, length) + suffix;
            if (this.font.width(candidate) <= availableWidth) {
                return candidate;
            }
        }

        return minimumTitle;
    }

    private void renderInventoryWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        List<Slot> inventorySlots = this.mainInventorySlots();
        SlotGridLayout layout = this.storageLayout(window, virtualSlotCount(inventorySlots.size()));
        window.scrollRow = clamp(window.scrollRow, 0, layout.maxScrollRow());
        this.renderCompactSlots(graphics, window, inventorySlots, layout, mouseX, mouseY);
        this.renderIncreaseInventoryButton(graphics, window, layout, mouseX, mouseY);
        this.renderScrollbar(graphics, window, layout);
        this.renderInventoryHotbar(graphics, window, mouseX, mouseY);
    }

    private void renderInventoryHotbar(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (!this.usesInventoryWindowHotbar()) {
            return;
        }

        int startX = inventoryHotbarX(window);
        int y = inventoryHotbarY(window);
        for (Slot slot : this.hotbarSlots()) {
            int x = startX + slot.getContainerSlot() * SLOT_SIZE;
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private void initializeCreativeWindow(InventoryWindow window) {
        CreativeTabLayout<CreativeModeTab> layout = this.creativeTabLayout();
        List<CreativeModeTab> tabs = layout.tabs();
        CreativeModeTab defaultTab = CreativeModeTabs.getDefaultTab();
        window.creativeSelectedTab = tabs.isEmpty() ? null : tabs.contains(defaultTab) ? defaultTab : tabs.get(0);
        window.creativeTabPage = layout.pageFor(window.creativeSelectedTab, 0);
        window.creativeScrollRow = 0;
        window.creativeSearch = "";
    }

    private void restoreCreativeWindow(InventoryWindow window) {
        if (window.kind != WindowKind.CREATIVE) {
            return;
        }

        CreativeTabLayout<CreativeModeTab> layout = this.creativeTabLayout();
        List<CreativeModeTab> tabs = layout.tabs();
        if (this.rememberedCreativeTab != null && tabs.contains(this.rememberedCreativeTab)) {
            window.creativeSelectedTab = this.rememberedCreativeTab;
        }
        window.creativeTabPage = layout.pageFor(window.creativeSelectedTab, 0);
        window.creativeSearch = this.rememberedCreativeSearch;
        this.clampCreativeScroll(window, this.rememberedCreativeScrollRow);
        DesktopDebug.trace(
            "client creative restore desktop={} window={} tab={} search='{}' scroll={}",
            this.desktopId,
            window.debugName(),
            window.creativeSelectedTab == null ? "none" : window.creativeSelectedTab.getDisplayName().getString(),
            window.creativeSearch,
            window.creativeScrollRow
        );
    }

    private void rememberCreativeWindow(InventoryWindow window) {
        if (window.kind != WindowKind.CREATIVE) {
            return;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab != null) {
            this.rememberedCreativeTab = selectedTab;
        }
        this.rememberedCreativeSearch = window.creativeSearch;
        this.rememberedCreativeScrollRow = window.creativeScrollRow;
        DesktopDebug.trace(
            "client creative remember desktop={} window={} tab={} search='{}' scroll={}",
            this.desktopId,
            window.debugName(),
            selectedTab == null ? "none" : selectedTab.getDisplayName().getString(),
            this.rememberedCreativeSearch,
            this.rememberedCreativeScrollRow
        );
    }

    private void clampCreativeScroll(InventoryWindow window, int preferredScrollRow) {
        CreativeGridLayout layout = this.creativeScrollLayout(window);
        window.creativeScrollRow = clamp(preferredScrollRow, 0, layout.maxScrollRow());
    }

    private void renderCreativeWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null) {
            graphics.text(this.font, "No creative tabs", window.contentX(), window.contentY(), this.uiColor(COLOR_MUTED_TEXT), false);
        } else if (this.isCreativeInventoryTab(selectedTab)) {
            this.renderCreativeInventoryTab(graphics, window, mouseX, mouseY);
        } else {
            this.renderCreativeCatalogTab(graphics, window, mouseX, mouseY);
        }
        this.renderCreativeHotbar(graphics, window, mouseX, mouseY);
    }

    private void renderCreativeHotbar(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (!this.usesInventoryWindowHotbar()) {
            return;
        }

        int startX = creativeHotbarX(window);
        int y = creativeHotbarY(window);
        for (Slot slot : this.hotbarSlots()) {
            int x = startX + slot.getContainerSlot() * SLOT_SIZE;
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private void renderCreativeTabs(GuiGraphicsExtractor graphics, InventoryWindow window,
        List<CreativeTabLayout.Placement<CreativeModeTab>> visibleTabs, CreativeModeTab selectedTab, boolean selectedOnly) {
        for (var placement : visibleTabs) {
            CreativeModeTab tab = placement.tab();
            boolean selected = tab == selectedTab;
            if (selected != selectedOnly) {
                continue;
            }

            CreativeTabRect rect = this.creativeTabRect(window, placement);
            ResourceLocation sprite = this.creativeTabSprite(rect, selected);
            this.blitSprite(graphics, sprite, rect.x(), rect.y(), CREATIVE_TAB_WIDTH, CREATIVE_TAB_HEIGHT);
            ItemStack icon = tab.getIconItem();
            int iconY = rect.topRow() ? rect.y() + CREATIVE_TAB_ICON_OFFSET_TOP : rect.y() + CREATIVE_TAB_ICON_OFFSET_BOTTOM;
            this.renderItemStack(graphics, icon, rect.x() + CREATIVE_TAB_ICON_OFFSET_X, iconY);
        }
    }

    private ResourceLocation creativeTabSprite(CreativeTabRect rect, boolean selected) {
        int column = rect.column();
        int spriteColumn = column == CREATIVE_TABS_PER_ROW - 1 ? CREATIVE_TABS_PER_ROW - 2 : column;
        int index = clamp(spriteColumn + 1, 1, CREATIVE_TABS_PER_ROW) - 1;
        boolean top = rect.topRow();
        if (top) {
            return selected ? CREATIVE_TOP_TAB_SELECTED_SPRITES[index] : CREATIVE_TOP_TAB_UNSELECTED_SPRITES[index];
        }

        return selected ? CREATIVE_BOTTOM_TAB_SELECTED_SPRITES[index] : CREATIVE_BOTTOM_TAB_UNSELECTED_SPRITES[index];
    }

    private void renderCreativeTabPageButtons(GuiGraphicsExtractor graphics, InventoryWindow window, TitleBarLayout titleLayout, int mouseX, int mouseY) {
        int maxPage = this.creativeTabLayout().maxPage();
        if (maxPage <= 0) return;

        this.renderCreativeTabPageButtonBackground(graphics, window, titleLayout);
        this.renderCreativeTabPageButton(graphics, window, titleLayout, maxPage, -1, mouseX, mouseY);
        this.renderCreativeTabPageButton(graphics, window, titleLayout, maxPage, 1, mouseX, mouseY);
    }

    private void renderCreativeTabPageButtonBackground(GuiGraphicsExtractor graphics, InventoryWindow window, TitleBarLayout titleLayout) {
        CreativeTabPageButtonRect previous = this.creativeTabPageButtonRect(window, titleLayout, -1);
        CreativeTabPageButtonRect next = this.creativeTabPageButtonRect(window, titleLayout, 1);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CREATIVE_BUTTONS_TEXTURE, previous.x(), previous.y(), 0, 12, previous.width(), previous.height(), 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CREATIVE_BUTTONS_TEXTURE, next.x(), next.y(), CREATIVE_TAB_PAGE_BUTTON_WIDTH, 12, next.width(), next.height(), 256, 256);
    }

    private void renderCreativeTabPageButton(GuiGraphicsExtractor graphics, InventoryWindow window, TitleBarLayout titleLayout, int maxPage, int direction, int mouseX, int mouseY) {
        CreativeTabPageButtonRect rect = this.creativeTabPageButtonRect(window, titleLayout, direction);
        boolean enabled = this.canChangeCreativeTabPage(window, direction, maxPage);
        boolean hovered = enabled && contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
        int u = (enabled && hovered ? 2 * CREATIVE_TAB_PAGE_BUTTON_WIDTH : 0)
            + (direction > 0 ? CREATIVE_TAB_PAGE_BUTTON_WIDTH : 0);
        int v = enabled ? 0 : 12;
        graphics.blit(RenderPipelines.GUI_TEXTURED, CREATIVE_BUTTONS_TEXTURE, rect.x(), rect.y(), u, v, rect.width(), rect.height(), 256, 256);
    }

    private @Nullable CreativeTabPageButtonHit creativeTabPageButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.CREATIVE || this.creativeTabLayout().maxPage() <= 0) {
            return null;
        }

        TitleBarLayout titleLayout = this.titleBarLayout(window);
        CreativeTabPageButtonRect previous = this.creativeTabPageButtonRect(window, titleLayout, -1);
        if (contains(mouseX, mouseY, previous.x(), previous.y(), previous.width(), previous.height())) {
            return new CreativeTabPageButtonHit(window, -1);
        }

        CreativeTabPageButtonRect next = this.creativeTabPageButtonRect(window, titleLayout, 1);
        return contains(mouseX, mouseY, next.x(), next.y(), next.width(), next.height())
            ? new CreativeTabPageButtonHit(window, 1)
            : null;
    }

    private CreativeTabPageButtonRect creativeTabPageButtonRect(InventoryWindow window, TitleBarLayout titleLayout, int direction) {
        int x = window.x + TITLE_LEFT_PADDING + this.font.width(titleLayout.displayTitle()) + CREATIVE_TAB_PAGE_BUTTON_TITLE_GAP;
        if (direction > 0) {
            x += CREATIVE_TAB_PAGE_BUTTON_WIDTH + CREATIVE_TAB_PAGE_BUTTON_GAP;
        }
        int y = window.y + (TOP_BAR_HEIGHT - CREATIVE_TAB_PAGE_BUTTON_HEIGHT) / 2 + CREATIVE_TAB_PAGE_BUTTON_Y_OFFSET;
        return new CreativeTabPageButtonRect(x, y, CREATIVE_TAB_PAGE_BUTTON_WIDTH, CREATIVE_TAB_PAGE_BUTTON_HEIGHT, direction);
    }

    private boolean canChangeCreativeTabPage(InventoryWindow window, int direction, int maxPage) {
        return direction < 0 ? window.creativeTabPage > 0 : window.creativeTabPage < maxPage;
    }

    private boolean changeCreativeTabPage(InventoryWindow window, int direction) {
        CreativeTabLayout<CreativeModeTab> layout = this.creativeTabLayout();
        int maxPage = layout.maxPage();
        int oldPage = layout.pageFor(window.creativeSelectedTab, window.creativeTabPage);
        window.creativeTabPage = layout.clamp(oldPage + direction);
        if (oldPage != window.creativeTabPage && (window.creativeSelectedTab == null || layout.pageable(window.creativeSelectedTab))) {
            this.selectCreativeTab(window, layout.firstPageable(window.creativeTabPage), false);
        }
        DesktopDebug.trace("client creative tab page desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldPage, window.creativeTabPage, maxPage);
        return oldPage != window.creativeTabPage;
    }

    private void renderCreativeSearchBox(GuiGraphicsExtractor graphics, InventoryWindow window, TitleBarLayout titleLayout) {
        CreativeSearchRect rect = this.creativeSearchRect(window, titleLayout);
        if (rect == null) {
            return;
        }

        int x = rect.x();
        int y = rect.y();
        int width = rect.width();
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x, y, 0, 0, 1, CREATIVE_SEARCH_HEIGHT, 1, CREATIVE_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x + 1, y, 1, 0, width - 2, CREATIVE_SEARCH_HEIGHT, 1, CREATIVE_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x + width - 1, y, 2, 0, 1, CREATIVE_SEARCH_HEIGHT, 1, CREATIVE_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);

        DesktopTextBoxState searchBox = window.creativeSearchBox;
        searchBox.text(window.creativeSearch);
        searchBox.focused(this.editingCreativeSearchWindow == window);
        int textColor = searchBox.focused() ? 0xFFFFFFFF : 0xFFE8E8E8;
        this.renderInlineTextBoxText(graphics, searchBox, x + 4, y + 2, width - 8, textColor);
    }

    private @Nullable CreativeSearchRect creativeSearchRect(InventoryWindow window) {
        return this.creativeSearchRect(window, this.titleBarLayout(window));
    }

    private @Nullable CreativeSearchRect creativeSearchRect(InventoryWindow window, TitleBarLayout titleLayout) {
        if (window.kind != WindowKind.CREATIVE) {
            return null;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null || !this.isCreativeSearchTab(selectedTab)) {
            return null;
        }

        int x = this.creativeTitleInlineRight(window, titleLayout) + CREATIVE_SEARCH_TITLE_GAP;
        int controlsLeft = window.x + window.width - CONTROL_RIGHT_EXTRA_INSET;
        for (ControlRect control : titleLayout.controls()) {
            controlsLeft = Math.min(controlsLeft, control.x());
        }

        int width = controlsLeft - CREATIVE_SEARCH_CONTROLS_GAP - x;
        if (width < CREATIVE_SEARCH_MIN_WIDTH) {
            return null;
        }

        return new CreativeSearchRect(x, window.y + 6, width, CREATIVE_SEARCH_HEIGHT);
    }

    private int creativeTitleInlineRight(InventoryWindow window, TitleBarLayout titleLayout) {
        int right = window.x + TITLE_LEFT_PADDING + this.font.width(titleLayout.displayTitle());
        if (this.creativeTabLayout().maxPage() <= 0) {
            return right;
        }

        CreativeTabPageButtonRect next = this.creativeTabPageButtonRect(window, titleLayout, 1);
        return next.x() + next.width();
    }

    private void renderCreativeInventoryTab(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        int gridX = creativePanelX(window) + CREATIVE_GRID_X;
        int gridY = creativePanelY(window) + CREATIVE_INVENTORY_GRID_Y;
        List<Slot> slots = this.mainInventorySlots();
        CreativeGridLayout layout = this.creativeInventoryGridLayout();
        window.creativeScrollRow = clamp(window.creativeScrollRow, 0, layout.maxScrollRow());
        int firstIndex = window.creativeScrollRow * CREATIVE_GRID_COLUMNS;
        int visibleSlotCount = CREATIVE_GRID_COLUMNS * CREATIVE_GRID_ROWS;
        for (int visibleIndex = 0; visibleIndex < visibleSlotCount; visibleIndex++) {
            int slotIndex = firstIndex + visibleIndex;
            if (slotIndex >= slots.size()) {
                break;
            }

            int x = gridX + visibleIndex % CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            int y = gridY + visibleIndex / CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            this.renderSlot(graphics, slots.get(slotIndex), x, y, mouseX, mouseY);
        }

        InventoryIncreaseButtonRect increaseRect = this.creativeIncreaseInventoryButtonRect(window);
        if (increaseRect != null) {
            this.renderIncreaseInventoryButtonAt(graphics, increaseRect, mouseX, mouseY);
        }

        int deleteX = creativePanelX(window) + CREATIVE_DELETE_SLOT_X;
        int deleteY = creativePanelY(window) + CREATIVE_DELETE_SLOT_Y;
        boolean hovered = contains(mouseX, mouseY, deleteX - 1, deleteY - 1, SLOT_SIZE, SLOT_SIZE);
        renderSlotBackground(graphics, deleteX, deleteY);
        if (hovered) {
            renderSlotHighlightBack(graphics, deleteX, deleteY);
        }
        graphics.centeredText(this.font, "x", deleteX + 8, deleteY + 4, this.uiColor(0xFFFF6060));
        if (hovered) {
            renderSlotHighlightFront(graphics, deleteX, deleteY);
        }
        this.renderCreativeInventoryScrollbar(graphics, window, layout);
    }

    private void renderCreativeCatalogTab(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        Collection<ItemStack> items = this.creativeVisibleItems(window);
        CreativeGridLayout layout = this.creativeGridLayout(items.size());
        window.creativeScrollRow = clamp(window.creativeScrollRow, 0, layout.maxScrollRow());
        int firstIndex = window.creativeScrollRow * CREATIVE_GRID_COLUMNS;
        int gridX = creativePanelX(window) + CREATIVE_GRID_X;
        int gridY = creativePanelY(window) + CREATIVE_GRID_Y;
        ItemStack[] visible = CreativeCatalog.copyViewport(items, firstIndex, CREATIVE_GRID_COLUMNS * CREATIVE_GRID_ROWS);
        for (int i = 0; i < visible.length; i++) {
            int x = gridX + i % CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            int y = gridY + i / CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            this.renderCreativeItemSlot(graphics, visible[i], x, y, mouseX, mouseY);
        }

        this.renderCreativeScrollbar(graphics, window, layout);
    }

    private void renderCreativeItemSlot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        renderSlotBackground(graphics, x, y);
        if (hovered) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (!stack.isEmpty()) {
            this.renderItemStack(graphics, stack, x, y);
        }
        if (this.searchOverlay != null) this.tintSearchSlot(graphics, stack, x, y);
        if (hovered) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private void renderCreativeScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, CreativeGridLayout layout) {
        int x = creativePanelX(window) + CREATIVE_SCROLLBAR_X;
        int y = creativePanelY(window) + CREATIVE_SCROLLBAR_Y;
        this.renderCreativeScrollbarBackground(graphics, x - 1, y, CREATIVE_SCROLLBAR_BACKGROUND_HEIGHT);
        ResourceLocation sprite = layout.scrollable() ? CREATIVE_SCROLLER_SPRITE : CREATIVE_SCROLLER_DISABLED_SPRITE;
        int offset = layout.maxScrollRow() == 0 ? 0 : Math.round((float) window.creativeScrollRow / (float) layout.maxScrollRow() * CREATIVE_SCROLLBAR_TRACK_HEIGHT);
        this.blitSprite(graphics, sprite, x, y + CREATIVE_SCROLLBAR_INSET + offset, CREATIVE_SCROLLBAR_WIDTH, CREATIVE_SCROLLBAR_HEIGHT);
    }

    private void renderCreativeInventoryScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, CreativeGridLayout layout) {
        int x = creativePanelX(window) + CREATIVE_INVENTORY_SCROLLBAR_X;
        int y = creativePanelY(window) + CREATIVE_INVENTORY_SCROLLBAR_Y;
        this.renderCreativeScrollbarBackground(graphics, x - 1, y, CREATIVE_INVENTORY_SCROLLBAR_BACKGROUND_HEIGHT);
        ResourceLocation sprite = layout.scrollable() ? CREATIVE_SCROLLER_SPRITE : CREATIVE_SCROLLER_DISABLED_SPRITE;
        int offset = layout.maxScrollRow() == 0 ? 0 : Math.round((float) window.creativeScrollRow / (float) layout.maxScrollRow() * CREATIVE_INVENTORY_SCROLLBAR_TRACK_HEIGHT);
        this.blitSprite(graphics, sprite, x, y + CREATIVE_SCROLLBAR_INSET + offset, CREATIVE_SCROLLBAR_WIDTH, CREATIVE_SCROLLBAR_HEIGHT);
    }

    private void renderCreativeScrollbarBackground(GuiGraphicsExtractor graphics, int x, int y, int height) {
        blitRegion(
            graphics,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE,
            x,
            y,
            0,
            0,
            CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
            1,
            CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
            1,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_WIDTH,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_HEIGHT
        );
        if (height > 2) {
            blitRegion(
                graphics,
                CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE,
                x,
                y + 1,
                0,
                1,
                CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
                height - 2,
                CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
                1,
                CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_WIDTH,
                CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_HEIGHT
            );
        }
        blitRegion(
            graphics,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE,
            x,
            y + height - 1,
            0,
            2,
            CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
            1,
            CREATIVE_SCROLLBAR_BACKGROUND_WIDTH,
            1,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_WIDTH,
            CREATIVE_SCROLLBAR_BACKGROUND_TEXTURE_HEIGHT
        );
    }

    private CreativeTabLayout<CreativeModeTab> creativeTabLayout() {
        return this.creativeTabLayout(true);
    }

    private CreativeTabLayout<CreativeModeTab> creativeTabLayout(boolean refreshContents) {
        if (refreshContents) this.refreshCreativeTabs();
        var registry = CreativeModeTabs.allTabs();
        if (this.cachedCreativeTabs == null || !this.cachedCreativeTabs.matches(registry, InventoryDesktopScreen::visibleCreativeTab)) {
            var visible = registry.stream().filter(InventoryDesktopScreen::visibleCreativeTab).toList();
            this.cachedCreativeTabs = new CreativeTabLayout<>(visible, this::creativeTabSpec);
        }
        return this.cachedCreativeTabs;
    }

    private static boolean visibleCreativeTab(CreativeModeTab tab) {
        return tab.getType() != CreativeModeTab.Type.CATEGORY || !tab.getDisplayItems().isEmpty();
    }

    private List<CreativeTabLayout.Placement<CreativeModeTab>> creativeTabsForPage(InventoryWindow window) {
        CreativeTabLayout<CreativeModeTab> layout = this.creativeTabLayout();
        window.creativeTabPage = layout.pageFor(window.creativeSelectedTab, window.creativeTabPage);
        return layout.page(window.creativeTabPage);
    }

    private CreativeTabLayout.Spec creativeTabSpec(CreativeModeTab tab) {
        Optional<ResourceKey<CreativeModeTab>> key = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab);
        boolean vanilla = key.isPresent() && "minecraft".equals(key.get().location().getNamespace());
        boolean pinned = this.isCreativeSearchTab(tab) || this.isCreativeInventoryTab(tab)
            || tab.getType() == CreativeModeTab.Type.HOTBAR || (key.isPresent() && key.get().equals(CreativeModeTabs.OP_BLOCKS));
        return new CreativeTabLayout.Spec(vanilla, pinned, tab.row() == CreativeModeTab.Row.TOP, tab.column());
    }

    private void refreshCreativeTabs() {
        if (this.minecraft == null || this.minecraft.level == null || this.minecraft.player == null) {
            return;
        }

        CreativeModeTabs.tryRebuildTabContents(
            this.minecraft.level.enabledFeatures(),
            this.minecraft.player.canUseGameMasterBlocks(),
            this.minecraft.level.registryAccess()
        );
    }

    private @Nullable CreativeModeTab selectedCreativeTab(InventoryWindow window) {
        return this.selectedCreativeTab(window, true);
    }

    private @Nullable CreativeModeTab selectedCreativeTab(InventoryWindow window, boolean synchronizeState) {
        CreativeTabLayout<CreativeModeTab> layout = this.creativeTabLayout(synchronizeState);
        List<CreativeModeTab> tabs = layout.tabs();
        if (tabs.isEmpty()) {
            if (synchronizeState) {
                window.creativeSelectedTab = null;
                window.creativeTabPage = 0;
                window.creativeScrollRow = 0;
                this.clearCreativeSearchFocus(window);
            }
            return null;
        }

        if (window.creativeSelectedTab == null || !tabs.contains(window.creativeSelectedTab)) {
            CreativeModeTab defaultTab = this.rememberedCreativeTab != null && tabs.contains(this.rememberedCreativeTab)
                ? this.rememberedCreativeTab
                : CreativeModeTabs.getDefaultTab();
            CreativeModeTab selected = tabs.contains(defaultTab) ? defaultTab : tabs.get(0);
            if (!synchronizeState) return selected;
            this.clearCreativeSearchFocus(window);
            window.creativeSelectedTab = selected;
            window.creativeTabPage = 0;
            window.creativeScrollRow = 0;
        }

        if (synchronizeState) {
            window.creativeTabPage = layout.pageFor(window.creativeSelectedTab, window.creativeTabPage);
        }
        return window.creativeSelectedTab;
    }

    private boolean isCreativeSearchTab(CreativeModeTab tab) {
        return tab.getType() == CreativeModeTab.Type.SEARCH;
    }

    private boolean isCreativeInventoryTab(CreativeModeTab tab) {
        return tab.getType() == CreativeModeTab.Type.INVENTORY;
    }

    /** Borrow the current catalog for this query only. Copy through CreativeCatalog before rendering or returning hits. */
    private Collection<ItemStack> creativeVisibleItems(InventoryWindow window) {
        return this.creativeVisibleItems(window, true);
    }

    private Collection<ItemStack> creativeVisibleItems(InventoryWindow window, boolean synchronizeState) {
        CreativeModeTab tab = this.selectedCreativeTab(window, synchronizeState);
        if (tab == null || this.isCreativeInventoryTab(tab)) {
            return List.of();
        }

        if (this.isCreativeSearchTab(tab)) {
            return this.creativeSearchItems(window);
        }

        if (tab.getType() == CreativeModeTab.Type.HOTBAR) {
            return this.creativeHotbarItems();
        }

        return tab.getDisplayItems();
    }

    private List<ItemStack> creativeHotbarItems() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return List.of();
        }

        List<ItemStack> items = new ArrayList<>(HOTBAR_SLOT_COUNT * HOTBAR_SLOT_COUNT);
        for (int hotbarIndex = 0; hotbarIndex < HOTBAR_SLOT_COUNT; hotbarIndex++) {
            Hotbar hotbar = this.minecraft.getHotbarManager().get(hotbarIndex);
            if (hotbar.isEmpty()) {
                for (int i = 0; i < HOTBAR_SLOT_COUNT; i++) {
                    if (i == hotbarIndex) {
                        ItemStack placeholder = new ItemStack(Items.PAPER);
                        placeholder.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
                        Component activator = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
                        Component target = this.minecraft.options.keyHotbarSlots[hotbarIndex].getTranslatedKeyMessage();
                        placeholder.set(DataComponents.ITEM_NAME, Component.translatable("inventory.hotbarInfo", activator, target));
                        items.add(placeholder);
                    } else {
                        items.add(ItemStack.EMPTY);
                    }
                }
            } else {
                items.addAll(hotbar.load(this.minecraft.level.registryAccess()));
            }
        }
        return items;
    }

    private Collection<ItemStack> creativeSearchItems(InventoryWindow window) {
        String query = window.creativeSearch.trim();
        if (query.isEmpty()) {
            CreativeModeTab searchTab = CreativeModeTabs.searchTab();
            return searchTab.getSearchTabDisplayItems();
        }

        String lowered = query.toLowerCase(java.util.Locale.ROOT);
        var connection = this.minecraft == null ? null : this.minecraft.getConnection();
        if (query.startsWith("#")) {
            return connection == null ? List.of() : connection.searchTrees().creativeTagSearch().search(lowered.substring(1));
        }

        Collection<ItemStack> results = connection == null ? List.of() : connection.searchTrees().creativeNameSearch().search(lowered);
        Collection<ItemStack> candidates = results.isEmpty() ? CreativeModeTabs.searchTab().getSearchTabDisplayItems() : results;
        List<ItemStack> filtered = new ArrayList<>();
        for (ItemStack stack : candidates) {
            if (this.creativeStackMatchesSearch(stack, lowered)) {
                filtered.add(stack);
            }
        }
        return filtered;
    }

    private boolean creativeStackMatchesSearch(ItemStack stack, String loweredQuery) {
        String name = stack.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String id = itemId == null ? stack.getItem().toString().toLowerCase(java.util.Locale.ROOT) : itemId.toString().toLowerCase(java.util.Locale.ROOT);
        return name.contains(loweredQuery) || id.contains(loweredQuery);
    }

    private CreativeGridLayout creativeGridLayout(int itemCount) {
        int totalRows = rowsForSlots(itemCount, CREATIVE_GRID_COLUMNS);
        return new CreativeGridLayout(totalRows, Math.max(0, totalRows - CREATIVE_GRID_ROWS), totalRows > CREATIVE_GRID_ROWS);
    }

    private CreativeGridLayout creativeInventoryGridLayout() {
        return this.creativeGridLayout(this.inventoryVirtualSlotCount());
    }

    private CreativeGridLayout creativeScrollLayout(InventoryWindow window) {
        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        return selectedTab != null && this.isCreativeInventoryTab(selectedTab)
            ? this.creativeInventoryGridLayout()
            : this.creativeGridLayout(this.creativeVisibleItems(window).size());
    }

    private boolean creativeMouseClicked(
        InventoryWindow window,
        MouseButtonEvent event,
        boolean doubleClick,
        @Nullable SlotKey previousClickedSlotKey
    ) {
        CreativeTabPageButtonHit pageHit = this.creativeTabPageButtonAt(window, event.x(), event.y());
        if (pageHit != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.changeCreativeTabPage(window, pageHit.direction());
            return true;
        }

        CreativeTabHit tabHit = this.creativeTabAt(window, event.x(), event.y());
        if (tabHit != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.selectCreativeTab(window, tabHit.tab(), window.builtinAttachments.stream()
                .noneMatch(DesktopBuiltinAttachment::manualCreativeSearchFocus));
            DesktopDebug.trace("client creative tab desktop={} window={} tab={}", this.desktopId, window.debugName(), tabHit.tab().getDisplayName().getString());
            return true;
        }

        SlotHit hotbarHit = this.creativeHotbarSlotAt(window, event.x(), event.y());
        if (hotbarHit != null) {
            this.handleSlotMouseClicked(hotbarHit, event, doubleClick, previousClickedSlotKey);
            return true;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null) {
            return true;
        }

        if (this.isCreativeSearchTab(selectedTab)) {
            boolean clear = event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && window.builtinAttachments.stream()
                .anyMatch(DesktopBuiltinAttachment::clearCreativeSearchOnRightClick);
            if (this.creativeSearchBoxContains(window, event.x(), event.y()) && (clear || event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT)) {
                if (clear) {
                    window.creativeSearch = "";
                    window.creativeScrollRow = 0;
                    this.rememberCreativeWindow(window);
                }
                this.editingCreativeSearchWindow = window;
                window.creativeSearchBox.text(window.creativeSearch);
                window.creativeSearchBox.focused(true);
                window.creativeSearchBox.moveToEnd(false);
                return true;
            }
            if (this.editingCreativeSearchWindow == window && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                window.creativeSearchBox.focused(false);
                this.editingCreativeSearchWindow = null;
            }
        }

        if (this.isCreativeInventoryTab(selectedTab) && this.creativeDeleteSlotContains(window, event.x(), event.y())) {
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT || event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                if (this.sharedCarried.isEmpty() && this.isShiftHeld()) {
                    this.clearCreativePlayerInventory();
                } else {
                    this.setCreativeSharedCarried(ItemStack.EMPTY, "delete-slot");
                }
            }
            return true;
        }

        if (this.isCreativeInventoryTab(selectedTab) && this.increaseInventoryButtonContains(window, event.x(), event.y())) {
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.sharedCarried.isEmpty()) {
                DesktopContainerClient.purchaseInventorySlot();
            }
            return true;
        }

        if (this.creativeScrollbarContains(window, event.x(), event.y())) {
            if (this.creativeScrollLayout(window).scrollable() && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.scrollingCreativeWindow = window;
                this.updateCreativeScrollFromMouse(window, event.y());
            }
            return true;
        }

        CreativeItemHit itemHit = this.creativeItemAt(window, event.x(), event.y());
        if (itemHit != null) {
            if (!this.isCreativeCatalogStackActionable(itemHit.stack())) {
                return true;
            }
            if (this.isCreativeCloneMouse(event)) {
                if (!this.sharedCarried.isEmpty()) {
                    this.setCreativeSharedCarried(ItemStack.EMPTY, "catalog-clone-clear");
                } else {
                    this.setCreativeSharedCarried(itemHit.stack().copyWithCount(itemHit.stack().getMaxStackSize()), "catalog-clone-mouse");
                }
                return true;
            }
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT || event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                if (!this.sharedCarried.isEmpty()) {
                    this.setCreativeSharedCarried(ItemStack.EMPTY, "catalog-clear");
                    return true;
                }

                ItemStack picked = itemHit.stack().copy();
                picked.setCount(this.isShiftHeld() ? Math.min(CREATIVE_PICKED_STACK_SIZE, picked.getMaxStackSize()) : 1);
                this.setCreativeSharedCarried(picked, "catalog-pick");
            }
            return true;
        }

        SlotHit slotHit = this.creativeInventorySlotAt(window, event.x(), event.y());
        if (slotHit != null) {
            this.handleSlotMouseClicked(slotHit, event, doubleClick, previousClickedSlotKey);
            return true;
        }

        return true;
    }

    private void selectCreativeTab(InventoryWindow window, CreativeModeTab tab, boolean focusSearch) {
        window.creativeSelectedTab = tab;
        window.creativeScrollRow = 0;
        window.creativeTabPage = this.creativeTabLayout().pageFor(tab, window.creativeTabPage);
        if (focusSearch && this.isCreativeSearchTab(tab)) {
            if (this.editingCreativeSearchWindow != null && this.editingCreativeSearchWindow != window) {
                this.clearCreativeSearchFocus(this.editingCreativeSearchWindow);
            }
            this.editingCreativeSearchWindow = window;
            window.creativeSearchBox.text(window.creativeSearch);
            window.creativeSearchBox.focused(true);
            window.creativeSearchBox.moveToEnd(false);
        } else {
            this.clearCreativeSearchFocus(window);
        }
        this.rememberCreativeWindow(window);
    }

    private void clearCreativeSearchFocus(InventoryWindow window) {
        if (this.editingCreativeSearchWindow == window) this.editingCreativeSearchWindow = null;
        window.creativeSearchBox.focused(false);
    }

    private boolean isCreativeCatalogStackActionable(ItemStack stack) {
        return !stack.isEmpty() && !stack.has(DataComponents.CREATIVE_SLOT_LOCK);
    }

    private boolean scrollCreativeWindow(InventoryWindow window, double scrollY) {
        if (scrollY == 0.0D) {
            return false;
        }

        CreativeGridLayout layout = this.creativeScrollLayout(window);
        if (!layout.scrollable()) {
            return false;
        }

        int oldScroll = window.creativeScrollRow;
        window.creativeScrollRow = clamp(window.creativeScrollRow + (scrollY < 0.0 ? 1 : -1), 0, layout.maxScrollRow());
        this.rememberCreativeWindow(window);
        DesktopDebug.trace("client creative scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.creativeScrollRow, layout.maxScrollRow());
        return true;
    }

    private void updateCreativeScrollFromMouse(InventoryWindow window, double mouseY) {
        CreativeGridLayout layout = this.creativeScrollLayout(window);
        if (!layout.scrollable()) {
            window.creativeScrollRow = 0;
            this.rememberCreativeWindow(window);
            return;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        boolean inventoryTab = selectedTab != null && this.isCreativeInventoryTab(selectedTab);
        int trackTop = creativePanelY(window) + (inventoryTab ? CREATIVE_INVENTORY_SCROLLBAR_Y : CREATIVE_SCROLLBAR_Y);
        int trackHeight = inventoryTab ? CREATIVE_INVENTORY_SCROLLBAR_TRACK_HEIGHT : CREATIVE_SCROLLBAR_TRACK_HEIGHT;
        double amount = (mouseY - trackTop - CREATIVE_SCROLLBAR_INSET - CREATIVE_SCROLLBAR_HEIGHT / 2.0D) / Math.max(1.0D, trackHeight);
        window.creativeScrollRow = clamp(Math.round((float) amount * layout.maxScrollRow()), 0, layout.maxScrollRow());
        this.rememberCreativeWindow(window);
    }

    private @Nullable SlotHit creativeInventorySlotAt(InventoryWindow window, double mouseX, double mouseY) {
        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null || !this.isCreativeInventoryTab(selectedTab)) {
            return null;
        }

        AbstractContainerMenu playerMenu = this.playerMenu();
        List<Slot> slots = this.mainInventorySlots();
        CreativeGridLayout layout = this.creativeInventoryGridLayout();
        window.creativeScrollRow = clamp(window.creativeScrollRow, 0, layout.maxScrollRow());
        int firstIndex = window.creativeScrollRow * CREATIVE_GRID_COLUMNS;
        int gridX = creativePanelX(window) + CREATIVE_GRID_X;
        int gridY = creativePanelY(window) + CREATIVE_INVENTORY_GRID_Y;
        int visibleSlotCount = CREATIVE_GRID_COLUMNS * CREATIVE_GRID_ROWS;
        for (int visibleIndex = 0; visibleIndex < visibleSlotCount; visibleIndex++) {
            int slotIndex = firstIndex + visibleIndex;
            if (slotIndex >= slots.size()) {
                break;
            }

            int x = gridX + visibleIndex % CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            int y = gridY + visibleIndex / CREATIVE_GRID_COLUMNS * SLOT_SIZE;
            if (contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)) {
                Slot slot = slots.get(slotIndex);
                return SlotHit.resolve(slot, x, y, playerMenu, DesktopPackets.PLAYER_MENU_SESSION);
            }
        }

        return null;
    }

    private @Nullable CreativeItemHit creativeItemAt(double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        return window == null ? null : this.creativeItemAt(window, mouseX, mouseY);
    }

    private @Nullable CreativeItemHit creativeItemAt(InventoryWindow window, double mouseX, double mouseY) {
        return this.creativeItemAt(window, mouseX, mouseY, true);
    }

    private @Nullable CreativeItemHit creativeItemAt(InventoryWindow window, double mouseX, double mouseY, boolean synchronizeState) {
        if (window.kind != WindowKind.CREATIVE || !this.creativeGridContains(window, mouseX, mouseY, synchronizeState)) {
            return null;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window, synchronizeState);
        if (selectedTab == null || this.isCreativeInventoryTab(selectedTab)) {
            return null;
        }

        int gridX = creativePanelX(window) + CREATIVE_GRID_X;
        int gridY = creativePanelY(window) + CREATIVE_GRID_Y;
        int column = ((int) mouseX - gridX + 1) / SLOT_SIZE;
        int row = ((int) mouseY - gridY + 1) / SLOT_SIZE;
        if (column < 0 || column >= CREATIVE_GRID_COLUMNS || row < 0 || row >= CREATIVE_GRID_ROWS) {
            return null;
        }

        Collection<ItemStack> items = this.creativeVisibleItems(window, synchronizeState);
        int scrollRow = clamp(selectedTab == window.creativeSelectedTab ? window.creativeScrollRow : 0,
            0, this.creativeGridLayout(items.size()).maxScrollRow());
        if (synchronizeState) window.creativeScrollRow = scrollRow;
        int index = scrollRow * CREATIVE_GRID_COLUMNS + row * CREATIVE_GRID_COLUMNS + column;
        if (index < 0 || index >= items.size()) {
            return null;
        }

        return new CreativeItemHit(window, CreativeCatalog.copyAt(items, index), gridX + column * SLOT_SIZE, gridY + row * SLOT_SIZE, index);
    }

    private @Nullable CreativeTabHit creativeTabAt(double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        return window == null ? null : this.creativeTabAt(window, mouseX, mouseY);
    }

    private @Nullable CreativeTabHit creativeTabAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.CREATIVE) {
            return null;
        }

        for (var placement : this.creativeTabsForPage(window)) {
            CreativeTabRect rect = this.creativeTabRect(window, placement);
            if (contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height())) {
                return new CreativeTabHit(window, placement.tab(), rect);
            }
        }

        return null;
    }

    private CreativeTabRect creativeTabRect(InventoryWindow window, CreativeTabLayout.Placement<CreativeModeTab> position) {
        boolean top = position.topRow();
        int column = position.column();
        int x = creativeContentX(window) + CREATIVE_TAB_X_OFFSET + column * CREATIVE_TAB_WIDTH;
        int y = top ? creativeTopTabsY(window) : creativeBottomTabsY(window);
        return new CreativeTabRect(x, y, CREATIVE_TAB_WIDTH, CREATIVE_TAB_HEIGHT, column, top);
    }

    private boolean creativeGridContains(InventoryWindow window, double mouseX, double mouseY) {
        return this.creativeGridContains(window, mouseX, mouseY, true);
    }

    private boolean creativeGridContains(InventoryWindow window, double mouseX, double mouseY, boolean synchronizeState) {
        CreativeModeTab selectedTab = this.selectedCreativeTab(window, synchronizeState);
        int gridY = selectedTab != null && this.isCreativeInventoryTab(selectedTab) ? CREATIVE_INVENTORY_GRID_Y : CREATIVE_GRID_Y;
        return window.kind == WindowKind.CREATIVE
            && contains(
                mouseX,
                mouseY,
                creativePanelX(window) + CREATIVE_GRID_X - 1,
                creativePanelY(window) + gridY - 1,
                CREATIVE_GRID_COLUMNS * SLOT_SIZE,
                CREATIVE_GRID_ROWS * SLOT_SIZE
            );
    }

    private boolean creativeSearchBoxContains(InventoryWindow window, double mouseX, double mouseY) {
        CreativeSearchRect rect = this.creativeSearchRect(window);
        return rect != null && contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
    }

    private boolean creativeScrollbarContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.CREATIVE) {
            return false;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        boolean inventoryTab = selectedTab != null && this.isCreativeInventoryTab(selectedTab);
        int scrollbarX = inventoryTab ? CREATIVE_INVENTORY_SCROLLBAR_X : CREATIVE_SCROLLBAR_X;
        int scrollbarY = inventoryTab ? CREATIVE_INVENTORY_SCROLLBAR_Y : CREATIVE_SCROLLBAR_Y;
        int scrollbarHeight = inventoryTab ? CREATIVE_INVENTORY_SCROLLBAR_BACKGROUND_HEIGHT : CREATIVE_SCROLLBAR_BACKGROUND_HEIGHT;
        return contains(mouseX, mouseY, creativePanelX(window) + scrollbarX - 1, creativePanelY(window) + scrollbarY, CREATIVE_SCROLLBAR_BACKGROUND_WIDTH, scrollbarHeight);
    }

    private boolean creativeDeleteSlotContains(InventoryWindow window, double mouseX, double mouseY) {
        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        return selectedTab != null
            && this.isCreativeInventoryTab(selectedTab)
            && contains(mouseX, mouseY, creativePanelX(window) + CREATIVE_DELETE_SLOT_X - 1, creativePanelY(window) + CREATIVE_DELETE_SLOT_Y - 1, SLOT_SIZE, SLOT_SIZE);
    }

    private boolean isCreativePlayerMenuSlot(SlotHit hit) {
        return this.minecraft != null
            && isCreativePlayer(this.minecraft)
            && hit.sessionId() == DesktopPackets.PLAYER_MENU_SESSION
            && hit.menu() == this.playerMenu()
            && hit.slotId() >= 9
            && hit.slotId() <= 45;
    }

    private int creativeSlotMaxStackSize(Slot slot, ItemStack stack) {
        return Math.min(slot.getMaxStackSize(stack), stack.getMaxStackSize());
    }

    private void clearCreativePlayerInventory() {
        if (this.minecraft == null || this.minecraft.gameMode == null || this.minecraft.player == null || !this.minecraft.player.hasInfiniteMaterials()) {
            return;
        }

        AbstractContainerMenu menu = this.playerMenu();
        int cleared = 0;
        for (int slotId = 0; slotId < menu.slots.size(); slotId++) {
            Slot slot = menu.slots.get(slotId);
            if (!this.isPlayerInventorySlot(slot) || !slot.hasItem()) {
                continue;
            }
            if (DesktopItemSourceLocks.isSlotLocked(this.minecraft.player, slot)) {
                continue;
            }

            slot.set(ItemStack.EMPTY);
            slot.setChanged();
            this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, slotId);
            cleared++;
        }

        this.setCreativeSharedCarried(ItemStack.EMPTY, "clear-inventory");
        DesktopDebug.trace("client creative clear inventory desktop={} cleared={}", this.desktopId, cleared);
    }

    private @Nullable InventoryWindow activeCreativeSearchWindow() {
        InventoryWindow window = this.editingCreativeSearchWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.kind != WindowKind.CREATIVE) {
            this.editingCreativeSearchWindow = null;
            return null;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null || !this.isCreativeSearchTab(selectedTab)) {
            this.editingCreativeSearchWindow = null;
            return null;
        }

        return window;
    }

    private boolean handleCreativeSearchKey(KeyEvent event) {
        InventoryWindow window = this.activeCreativeSearchWindow();
        if (window == null) {
            return false;
        }

        DesktopTextBoxState searchBox = window.creativeSearchBox;
        searchBox.text(window.creativeSearch);
        searchBox.focused(true);
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            searchBox.focused(false);
            this.editingCreativeSearchWindow = null;
            return true;
        }
        if (event.isEscape()) {
            if (!window.creativeSearch.isEmpty()) {
                window.creativeSearch = "";
                searchBox.text("");
                window.creativeScrollRow = 0;
                this.rememberCreativeWindow(window);
            } else {
                searchBox.focused(false);
                this.editingCreativeSearchWindow = null;
            }
            return true;
        }

        DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxKey(searchBox, event);
        if (result.changed()) {
            window.creativeSearch = searchBox.text();
            window.creativeScrollRow = 0;
            this.rememberCreativeWindow(window);
        }
        return result.consumed();
    }

    private boolean handleCreativeDropKey(KeyEvent event) {
        if (this.minecraft == null || this.minecraft.gameMode == null || !isCreativePlayer(this.minecraft) || this.sharedCarried.isEmpty()) {
            return false;
        }
        if (!this.minecraft.options.keyDrop.matches(event.key(), event.scancode())) {
            return false;
        }
        SlotHit hoveredSlot = this.hoveredSlotForKeyboardInput();
        if (hoveredSlot != null && hoveredSlot.slot().hasItem()) {
            return false;
        }

        ItemStack dropped = this.isControlHeld() ? this.sharedCarried.copy() : this.sharedCarried.copyWithCount(1);
        ItemStack remaining = this.sharedCarried.copy();
        remaining.shrink(dropped.getCount());
        this.minecraft.gameMode.handleCreativeModeItemDrop(dropped);
        this.setCreativeSharedCarried(remaining, "drop-key");
        return true;
    }

    private boolean isControlHeld() {
        return this.minecraft != null
            && (InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                || InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL));
    }

    private void renderInlineTextBoxText(GuiGraphicsExtractor graphics, DesktopTextBoxState state, int x, int y, int maxWidth, int color) {
        TextBoxVisibleRange visible = this.textBoxVisibleRange(state, maxWidth);
        String text = state.text();
        if (state.focused() && state.hasSelection()) {
            int selectionStart = Math.max(state.selectionStart(), visible.start());
            int selectionEnd = Math.min(state.selectionEnd(), visible.end());
            if (selectionStart < selectionEnd) {
                int selectionX = x + this.font.width(text.substring(visible.start(), selectionStart));
                int selectionWidth = Math.max(1, this.font.width(text.substring(selectionStart, selectionEnd)));
                graphics.fill(selectionX, y, selectionX + selectionWidth, y + 9, this.uiColor(0xAA2D5FBB));
            }
        }

        graphics.text(this.font, visible.text(), x, y, this.uiColor(color), false);
        if (state.focused() && (System.currentTimeMillis() / 300L) % 2L == 0L) {
            int cursor = Math.max(visible.start(), Math.min(state.cursor(), visible.end()));
            int cursorX = x + this.font.width(text.substring(visible.start(), cursor));
            graphics.fill(cursorX, y - 1, cursorX + 1, y + 9, this.uiColor(color));
        }
    }

    private TextBoxVisibleRange textBoxVisibleRange(DesktopTextBoxState state, int maxWidth) {
        String text = state.text();
        if (text.isEmpty() || maxWidth <= 0) {
            state.viewStart(state.cursor());
            return new TextBoxVisibleRange(state.cursor(), state.cursor(), "");
        }

        int cursor = state.cursor();
        int start = Math.min(state.viewStart(), text.length());
        if (start > cursor) {
            start = cursor;
        }
        start = clampTextIndex(text, start);

        while (start < cursor && this.font.width(text.substring(start, cursor)) > maxWidth) {
            start = nextTextIndex(text, start);
        }
        while (start > 0) {
            int previous = previousTextIndex(text, start);
            if (this.font.width(text.substring(previous, cursor)) > maxWidth) {
                break;
            }
            start = previous;
        }

        int end = start;
        while (end < text.length()) {
            int next = nextTextIndex(text, end);
            if (this.font.width(text.substring(start, next)) > maxWidth) {
                break;
            }
            end = next;
        }

        state.viewStart(start);
        return new TextBoxVisibleRange(start, end, text.substring(start, end));
    }

    private static int previousTextIndex(String text, int index) {
        return index <= 0 ? 0 : text.offsetByCodePoints(index, -1);
    }

    private static int nextTextIndex(String text, int index) {
        return index >= text.length() ? text.length() : text.offsetByCodePoints(index, 1);
    }

    private static int clampTextIndex(String text, int index) {
        int clamped = Math.max(0, Math.min(index, text.length()));
        if (clamped > 0 && clamped < text.length() && Character.isLowSurrogate(text.charAt(clamped))) {
            return clamped - 1;
        }
        return clamped;
    }

    private record TextBoxVisibleRange(int start, int end, String text) {
    }

    private RecipeBrowserAccess jeiAccess() {
        return RecipeBrowserBridge.access();
    }

    private void tickSearchOverlay() {
        for (var window : this.windows) {
            if (window.kind != WindowKind.JEI || window.persistentHidden || window.companionHidden) continue;
            var access = this.jeiAccess();
            this.updateSearchOverlay(access);
            if (this.searchOverlay != null) this.searchOverlay.tick(access.filterText());
            return;
        }
        this.updateSearchOverlay(null);
    }

    private void updateSearchOverlay(@Nullable RecipeBrowserAccess owner) {
        if (this.searchOverlayOwner == owner) return;
        if (this.searchOverlay != null) this.searchOverlay.closed();
        this.searchOverlayOwner = owner;
        this.searchOverlay = owner == null ? null : owner.openSearchOverlay();
    }

    private void tintSearchSlot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        int color = this.searchOverlay.slotColor(stack);
        if (color != 0) graphics.fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, color);
    }

    private void initializeJeiWindow(InventoryWindow window) {
        this.refreshJeiSelection(window, this.jeiAccess().tabs());
        this.clampJeiScroll(window);
        this.clearJeiRecipeView(window);
    }

    private boolean shouldRenderJeiIngredientTabs(InventoryWindow window) {
        return window.kind == WindowKind.JEI
            && window.jeiMode == RecipeBrowserMode.INGREDIENTS
            && this.jeiAccess().isAvailable();
    }

    private boolean shouldRenderJeiRecipeTabs(InventoryWindow window) {
        return window.kind == WindowKind.JEI
            && window.jeiMode != RecipeBrowserMode.INGREDIENTS
            && this.jeiAccess().isAvailable();
    }

    private void renderInstructionsWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        var layout = this.instructionsLayout(window.width);
        List<InstructionsPage> pages = layout.pages();
        window.instructionsPage = clamp(window.instructionsPage, 0, pages.size() - 1);
        InstructionsPage page = pages.get(window.instructionsPage);
        int desiredHeight = this.instructionsWindowHeight(layout);
        if (window.height != desiredHeight) {
            window.height = desiredHeight;
            this.clampWindowIntoDesktop(window);
        }
        int panelX = window.contentX();
        int panelY = window.contentY();
        int panelWidth = window.width - WINDOW_CONTENT_PADDING * 2;
        int panelHeight = window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2;
        renderOnePixelNineSlice(graphics, MODEL_DISPLAY_TEXTURE, panelX, panelY, panelWidth, panelHeight);

        int iconX = panelX + INSTRUCTIONS_INNER_PADDING;
        int iconY = panelY + INSTRUCTIONS_INNER_PADDING;
        this.renderInstructionsIcon(graphics, page, iconX, iconY);

        int textX = iconX + INSTRUCTIONS_ICON_SIZE + 10;
        int textY = iconY;
        String title = page.title();
        if (page.icon() == InstructionsPage.InstructionsIcon.CUSTOM) {
            title = this.font.plainSubstrByWidth(title, panelX + panelWidth - INSTRUCTIONS_INNER_PADDING - textX);
        }
        graphics.text(this.font, title, textX, textY, this.uiColor(COLOR_TEXT), false);
        graphics.fill(textX, textY + 13, panelX + panelWidth - INSTRUCTIONS_INNER_PADDING, textY + 14, this.uiColor(0xFF3F4652));

        int contentX = panelX + INSTRUCTIONS_INNER_PADDING;
        int contentWidth = layout.metrics().contentWidth();
        int contentTop = textY + 22;
        int contentBottom = this.instructionsPreviousButtonRect(window).y() - InstructionsBody.SECTION_GAP;
        int viewportHeight = Math.max(1, contentBottom - contentTop);
        var body = layout.bodies().get(window.instructionsPage);
        int contentHeight = body.height();
        int maxScroll = Math.max(0, contentHeight - viewportHeight);
        window.instructionsScroll = clamp(window.instructionsScroll, 0, maxScroll);

        graphics.enableScissor(contentX, contentTop, contentX + contentWidth, contentBottom);
        for (var row : body.rows()) {
            int y = contentTop + row.y() - window.instructionsScroll;
            if (y >= contentBottom) break;
            if (y + row.height() <= contentTop) continue;
            if (row.control() != null) {
                this.renderInstructionsControlIcon(graphics, row.control(), contentX + InstructionsBody.INDENT, y + 1);
            }
            for (var binding : row.bindings()) {
                this.renderInstructionsBindBox(graphics, binding.label(), contentX + binding.x(), y, binding.width());
            }
            if (row.ruleStart() < contentWidth) {
                graphics.fill(contentX + row.ruleStart(), y + 5, contentX + contentWidth, y + 6, this.uiColor(0xFF323946));
            }
            int textLineY = y + row.textOffset();
            int color = this.uiColor(row.heading() ? COLOR_TEXT : COLOR_MUTED_TEXT);
            for (var line : row.lines()) {
                graphics.text(this.font, line, contentX + row.textX(), textLineY, color, false);
                textLineY += InstructionsBody.LINE_HEIGHT;
            }
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int trackX = panelX + panelWidth - INSTRUCTIONS_INNER_PADDING - 4;
            int thumbHeight = Math.max(18, viewportHeight * viewportHeight / contentHeight);
            int thumbY = contentTop + (viewportHeight - thumbHeight) * window.instructionsScroll / maxScroll;
            graphics.fill(trackX, contentTop, trackX + 3, contentBottom, this.uiColor(0xFF323946));
            graphics.fill(trackX, thumbY, trackX + 3, thumbY + thumbHeight, this.uiColor(COLOR_MUTED_TEXT));
        }

        if (pages.size() > 1) {
            this.renderInstructionsNavButton(graphics, this.instructionsPreviousButtonRect(window), mouseX, mouseY, window.instructionsPage > 0);
            this.renderInstructionsNavButton(graphics, this.instructionsNextButtonRect(window), mouseX, mouseY, window.instructionsPage < pages.size() - 1);
            int indicatorY = panelY + panelHeight - INSTRUCTIONS_INNER_PADDING - INSTRUCTIONS_NAV_BUTTON_HEIGHT + 4;
            graphics.centeredText(this.font, (window.instructionsPage + 1) + " / " + pages.size(), panelX + panelWidth / 2, indicatorY, this.uiColor(COLOR_MUTED_TEXT));
        }
    }

    private boolean instructionsMouseClicked(InventoryWindow window, MouseButtonEvent event) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return true;
        }

        List<InstructionsPage> pages = this.instructionsLayout(window.width).pages();
        window.instructionsPage = clamp(window.instructionsPage, 0, pages.size() - 1);
        InstructionsNavButtonRect button = this.instructionsNavButtonAt(window, event.x(), event.y());
        if (button == null) {
            return true;
        }

        int nextPage = window.instructionsPage + button.direction();
        if (nextPage >= 0 && nextPage < pages.size()) {
            window.instructionsPage = nextPage;
            window.instructionsScroll = 0;
        }
        return true;
    }

    private boolean isRecipeBrowserInstalled() {
        return RecipeBrowserBridge.access().isAvailable();
    }

    private InstructionsPage.Layout instructionsLayout(int windowWidth) {
        this.guide.pages(this.isRecipeBrowserInstalled(), DesktopClientApi.helpPages());
        int width = windowWidth - WINDOW_CONTENT_PADDING * 2 - INSTRUCTIONS_INNER_PADDING * 2 - INSTRUCTIONS_SCROLLBAR_SPACE;
        return this.guide.layout(InstructionsPage.Metrics.current(width, this.font, apiResourceRevision), InstructionsBody::measure);
    }

    private int instructionsWindowHeight() {
        return this.instructionsWindowHeight(this.instructionsLayout(INSTRUCTIONS_WINDOW_WIDTH));
    }

    private int instructionsWindowHeight(InstructionsPage.Layout layout) {
        int panelHeight = INSTRUCTIONS_INNER_PADDING + 22 + layout.maximumHeight() + InstructionsBody.SECTION_GAP
            + INSTRUCTIONS_NAV_BUTTON_HEIGHT + INSTRUCTIONS_INNER_PADDING;
        int desiredHeight = TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + panelHeight;
        int maxHeight = Math.max(INSTRUCTIONS_WINDOW_HEIGHT, this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2);
        return clamp(desiredHeight, INSTRUCTIONS_WINDOW_HEIGHT, maxHeight);
    }

    private void scrollInstructionsWindow(InventoryWindow window, double scrollY) {
        if (scrollY == 0.0) return;
        var layout = this.instructionsLayout(window.width);
        int page = clamp(window.instructionsPage, 0, layout.pages().size() - 1);
        int contentTop = window.contentY() + INSTRUCTIONS_INNER_PADDING + 22;
        int contentBottom = this.instructionsPreviousButtonRect(window).y() - InstructionsBody.SECTION_GAP;
        int maxScroll = Math.max(0, layout.bodies().get(page).height() - Math.max(1, contentBottom - contentTop));
        window.instructionsScroll = clamp(window.instructionsScroll + (scrollY < 0.0 ? 24 : -24), 0, maxScroll);
    }

    private void renderInstructionsControlIcon(GuiGraphicsExtractor graphics, WindowControl control, int x, int y) {
        blitWindowControl(graphics, x, y, instructionsControlTextureColumn(control), 0, CONTROL_SIZE, CONTROL_SIZE);
    }

    private int instructionsControlTextureColumn(WindowControl control) {
        return switch (control) {
            case SORT_WINDOWS -> this.isShiftHeld() ? FORCE_SORT_CONTROL_TEXTURE_COLUMN : SORT_CONTROL_TEXTURE_COLUMN;
            case SORT_INVENTORY -> INVENTORY_SORT_CONTROL_TEXTURE_COLUMN;
            case FOCUS -> 0;

            case CLOSE -> 2;
            case ELLIPSIS -> 3;
            case LINK -> LINK_CONTROL_TEXTURE_COLUMN;
            case LOCK -> 5;
            case PIN -> 6;
        };
    }

    private void renderInstructionsBindBox(GuiGraphicsExtractor graphics, String bind, int x, int y, int width) {
        renderOnePixelNineSlice(graphics, MODEL_DISPLAY_TEXTURE, x, y, width, InstructionsBody.BIND_HEIGHT);
        graphics.centeredText(this.font, bind, x + width / 2, y + 3, this.uiColor(COLOR_TEXT));
    }

    private void renderInstructionsIcon(GuiGraphicsExtractor graphics, InstructionsPage page, int x, int y) {
        renderSlotBackground(graphics, x, y);
        switch (page.icon()) {
            case DESKTOP -> renderNineSlice(graphics, WINDOW_TEXTURE, x + 3, y + 3, 12, 12);
            case CONTROLS, BUTTONS, MORE_BUTTONS, SORT, SORT_SOURCES -> blitWindowControl(graphics, x + 3, y + 3, 0, 0, CONTROL_SIZE, CONTROL_SIZE);
            case ITEMS, INVENTORY -> blitRegion(graphics, SLOT_TEXTURE, x, y, 0, 0, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_TEXTURE_WIDTH, SLOT_TEXTURE_HEIGHT);
            case ARRANGE, SETTINGS_START, SETTINGS_LAYOUT, SETTINGS_PINS, SETTINGS_BEHAVIOR, SETTINGS_ADVANCED -> blitWindowControl(graphics, x + 3, y + 3, 6, 0, CONTROL_SIZE, CONTROL_SIZE);
            case JEI -> graphics.centeredText(this.font, "J", x + INSTRUCTIONS_ICON_SIZE / 2, y + 5, this.uiColor(COLOR_TEXT));
            case CUSTOM -> graphics.centeredText(this.font, this.font.plainSubstrByWidth(page.iconText(), INSTRUCTIONS_ICON_SIZE - 2),
                x + INSTRUCTIONS_ICON_SIZE / 2, y + 5, this.uiColor(COLOR_TEXT));
        }
    }

    private void renderInstructionsNavButton(GuiGraphicsExtractor graphics, InstructionsNavButtonRect rect, int mouseX, int mouseY, boolean enabled) {
        boolean hovered = enabled && contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
        ResourceLocation sprite = enabled ? hovered ? INSTRUCTIONS_BUTTON_HIGHLIGHTED_SPRITE : INSTRUCTIONS_BUTTON_SPRITE : INSTRUCTIONS_BUTTON_DISABLED_SPRITE;
        this.blitSprite(graphics, sprite, rect.x(), rect.y(), rect.width(), rect.height());
        graphics.centeredText(this.font, rect.direction() < 0 ? "Back" : "Next", rect.x() + rect.width() / 2, rect.y() + 6, this.uiColor(enabled ? COLOR_TEXT : COLOR_MUTED_TEXT));
    }

    private @Nullable InstructionsNavButtonRect instructionsNavButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        InstructionsNavButtonRect previous = this.instructionsPreviousButtonRect(window);
        if (contains(mouseX, mouseY, previous.x(), previous.y(), previous.width(), previous.height())) {
            return previous;
        }

        InstructionsNavButtonRect next = this.instructionsNextButtonRect(window);
        return contains(mouseX, mouseY, next.x(), next.y(), next.width(), next.height()) ? next : null;
    }

    private InstructionsNavButtonRect instructionsPreviousButtonRect(InventoryWindow window) {
        int x = window.contentX() + INSTRUCTIONS_INNER_PADDING;
        int y = window.contentY() + window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2 - INSTRUCTIONS_INNER_PADDING - INSTRUCTIONS_NAV_BUTTON_HEIGHT;
        return new InstructionsNavButtonRect(x, y, INSTRUCTIONS_NAV_BUTTON_WIDTH, INSTRUCTIONS_NAV_BUTTON_HEIGHT, -1);
    }

    private InstructionsNavButtonRect instructionsNextButtonRect(InventoryWindow window) {
        int x = window.contentX() + window.width - WINDOW_CONTENT_PADDING * 2 - INSTRUCTIONS_INNER_PADDING - INSTRUCTIONS_NAV_BUTTON_WIDTH;
        int y = window.contentY() + window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2 - INSTRUCTIONS_INNER_PADDING - INSTRUCTIONS_NAV_BUTTON_HEIGHT;
        return new InstructionsNavButtonRect(x, y, INSTRUCTIONS_NAV_BUTTON_WIDTH, INSTRUCTIONS_NAV_BUTTON_HEIGHT, 1);
    }

    private void renderJeiWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable()) {
            graphics.text(this.font, "Recipe browser is not available", window.contentX(), window.contentY(), this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        if (window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            this.renderJeiRecipeWindow(graphics, window, access, mouseX, mouseY);
            return;
        }

        List<RecipeBrowserTab> tabs = access.tabs();
        this.refreshJeiSelection(window, tabs);
        this.renderJeiIngredientTabs(graphics, window, access, mouseX, mouseY, true);
        this.renderJeiSearchBox(graphics, window, access);

        RecipeBrowserTab selectedTab = this.selectedJeiTab(window, tabs);
        if (selectedTab == null) {
            graphics.text(this.font, "No recipe browser tabs", window.contentX(), this.jeiGridY(window), this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        List<RecipeBrowserEntry> entries = access.filteredEntries(selectedTab);
        JeiGridLayout layout = this.jeiGridLayout(entries.size());
        window.jeiScrollRow = clamp(window.jeiScrollRow, 0, layout.maxScrollRow());
        int firstIndex = window.jeiScrollRow * JEI_GRID_COLUMNS;
        int gridX = this.jeiGridX(window);
        int gridY = this.jeiGridY(window);
        for (int row = 0; row < JEI_GRID_ROWS; row++) {
            for (int column = 0; column < JEI_GRID_COLUMNS; column++) {
                int index = firstIndex + row * JEI_GRID_COLUMNS + column;
                int x = gridX + column * SLOT_SIZE;
                int y = gridY + row * SLOT_SIZE;
                RecipeBrowserEntry entry = index >= 0 && index < entries.size() ? entries.get(index) : null;
                this.renderJeiEntrySlot(graphics, access, entry, x, y, mouseX, mouseY);
            }
        }

        if (entries.isEmpty()) {
            graphics.text(this.font, "No results", gridX + 4, gridY + 4, this.uiColor(COLOR_MUTED_TEXT), false);
        }
        this.renderJeiScrollbar(graphics, window, layout);
    }

    private void renderRecipeBrowserViewWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY, float tickProgress) {
        int x = window.contentX();
        int y = window.contentY();
        int width = Math.max(1, window.width - WINDOW_CONTENT_PADDING * 2);
        int height = Math.max(1, window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2);
        renderOnePixelNineSlice(graphics, WINDOW_BACKGROUND_DYNAMIC_TEXTURE, x - 1, y - 1, width + 2, height + 2);

        RecipeBrowserView view = window.recipeBrowserView;
        if (view == null) {
            graphics.text(this.font, "Recipe browser view is unavailable", x + 4, y + 4, this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        try {
            view.render(graphics, x, y, width, height, mouseX, mouseY, tickProgress);
        } catch (RuntimeException | LinkageError exception) {
            DesktopDebug.warn("client recipe browser view render failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            graphics.text(this.font, "Unable to render tree", x + 4, y + 4, this.uiColor(COLOR_MUTED_TEXT), false);
        }
    }

    private void renderJeiDefaultTabButton(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        JeiRecipeButtonRect rect = this.jeiDefaultTabButtonRect(window);
        boolean selectedDefault = !window.jeiDefaultTabUid.isEmpty() && window.jeiDefaultTabUid.equals(window.jeiSelectedTabUid);
        this.renderJeiIconButton(graphics, rect, mouseX, mouseY, JEI_RECIPE_BOOKMARK_TEXTURE, selectedDefault, JEI_DEFAULT_TAB_BUTTON_ICON_SIZE);
    }

    private void renderJeiSearchBox(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access) {
        int x = this.jeiSearchX(window);
        int y = this.jeiSearchY(window);
        int width = this.jeiSearchWidth(window);
        int border = this.searchOverlay == null ? 0 : this.searchOverlay.frameColor();
        if (border != 0) {
            int right = x + width, bottom = y + JEI_SEARCH_HEIGHT;
            graphics.fill(x - 1, y - 1, right + 1, y, border);
            graphics.fill(x - 1, bottom, right + 1, bottom + 1, border);
            graphics.fill(x - 1, y, x, bottom, border);
            graphics.fill(right, y, right + 1, bottom, border);
        }
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x, y, 0, 0, 1, JEI_SEARCH_HEIGHT, 1, JEI_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x + 1, y, 1, 0, width - 2, JEI_SEARCH_HEIGHT, 1, JEI_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);
        blitRegion(graphics, CREATIVE_SEARCH_BAR_TEXTURE, x + width - 1, y, 2, 0, 1, JEI_SEARCH_HEIGHT, 1, JEI_SEARCH_HEIGHT, CREATIVE_SEARCH_TEXTURE_WIDTH, CREATIVE_SEARCH_TEXTURE_HEIGHT);

        String query = access.filterText();
        boolean editing = this.editingJeiSearchWindow == window;
        boolean placeholder = query.isEmpty() && !editing;
        if (placeholder) {
            graphics.text(this.font, this.fitText("Search", width - 8), x + 4, y + 2, this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        DesktopTextBoxState searchBox = window.jeiSearchBox;
        searchBox.text(query);
        searchBox.focused(editing);
        this.renderInlineTextBoxText(graphics, searchBox, x + 4, y + 2, width - 8, editing ? 0xFFFFFFFF : 0xFFE8E8E8);
    }

    private void renderJeiIngredientTabs(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, int mouseX, int mouseY, boolean selectedOnly) {
        List<RecipeBrowserTab> tabs = access.tabs();
        if (tabs.isEmpty()) {
            return;
        }

        this.refreshJeiSelection(window, tabs);
        int visible = this.jeiVisibleIngredientTabCount(window, tabs);
        int x = jeiRecipeTopTabsX(window);
        int y = jeiRecipeTopTabsY(window);
        String selectedUid = window.jeiSelectedTabUid;
        for (int i = 0; i < visible; i++) {
            RecipeBrowserTab tab = tabs.get(i);
            boolean selected = tab.uid().equals(selectedUid);
            if (selected != selectedOnly) {
                x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
                continue;
            }
            boolean hovered = contains(mouseX, mouseY, x, y, JEI_RECIPE_TAB_SIZE, JEI_RECIPE_TAB_SIZE);
            this.renderRecipeBrowserTabFrame(graphics, x, y, selected);
            RecipeBrowserEntry icon = tab.icon();
            if (tab.kind() == RecipeBrowserTabKind.FAVORITES) {
                this.renderJeiTabIconTexture(graphics, JEI_BOOKMARK_BUTTON_ENABLED_TEXTURE, x + 4, y + 4);
            } else if (tab.kind() == RecipeBrowserTabKind.RECENT) {
                this.renderJeiTabIconTexture(graphics, JEI_HISTORY_BUTTON_ENABLED_TEXTURE, x + 4, y + 4);
            } else if (icon != null) {
                try {
                    access.renderTabIcon(graphics, tab, x + 4, y + 4);
                } catch (RuntimeException exception) {
                    DesktopDebug.warn("client JEI ingredient tab render failed desktop={} tab={} reason={}", this.desktopId, tab.uid(), exception.toString());
                }
            } else {
                String label = this.fitText(tab.title().getString(), JEI_RECIPE_TAB_SIZE - 6);
                graphics.centeredText(this.font, label, x + JEI_RECIPE_TAB_SIZE / 2, y + 8, this.uiColor(COLOR_MUTED_TEXT));
            }
            if (hovered && !selected) {
                graphics.fill(x + 2, y + 2, x + JEI_RECIPE_TAB_SIZE - 2, y + JEI_RECIPE_TAB_SIZE - 2, this.uiColor(0x22FFFFFF));
            }
            x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
        }
    }

    private void renderJeiEntrySlot(GuiGraphicsExtractor graphics, RecipeBrowserAccess access, @Nullable RecipeBrowserEntry entry, int x, int y, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        renderSlotBackground(graphics, x, y);
        if (hovered && entry != null) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (entry != null) {
            try {
                access.render(graphics, entry, x, y);
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI ingredient render failed desktop={} reason={}", this.desktopId, exception.toString());
            }
        }
        if (hovered && entry != null) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private void renderJeiScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, JeiGridLayout layout) {
        int x = this.jeiScrollbarX(window);
        int y = this.jeiScrollbarY(window);
        this.renderCreativeScrollbarBackground(graphics, x, y, JEI_SCROLLBAR_BACKGROUND_HEIGHT);
        ResourceLocation sprite = layout.scrollable() ? CREATIVE_SCROLLER_SPRITE : CREATIVE_SCROLLER_DISABLED_SPRITE;
        int offset = layout.maxScrollRow() == 0 ? 0 : Math.round((float) window.jeiScrollRow / (float) layout.maxScrollRow() * JEI_SCROLLBAR_TRACK_HEIGHT);
        this.blitSprite(graphics, sprite, x + SCROLLBAR_INSET, y + SCROLLBAR_INSET + offset, SCROLLBAR_THUMB_WIDTH, SCROLLBAR_THUMB_HEIGHT);
    }

    private void renderJeiRecipeScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserCategory category) {
        int maxScroll = this.jeiRecipeMaxScrollIndex(window, category);
        if (maxScroll <= 0) {
            return;
        }

        int x = this.jeiRecipeScrollbarX(window);
        int y = this.jeiRecipeScrollbarY(window);
        int height = this.jeiRecipeScrollbarHeight(window);
        this.renderCreativeScrollbarBackground(graphics, x, y, height);
        int offset = Math.round((float) this.jeiRecipeFirstIndex(window, category) / (float) maxScroll * this.jeiRecipeScrollbarTrackHeight(window));
        this.blitSprite(graphics, CREATIVE_SCROLLER_SPRITE, x + SCROLLBAR_INSET, y + SCROLLBAR_INSET + offset, SCROLLBAR_THUMB_WIDTH, SCROLLBAR_THUMB_HEIGHT);
    }

    private void renderJeiRecipeWindow(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, int mouseX, int mouseY) {
        this.ensureJeiRecipeView(window);
        int panelX = this.jeiRecipePanelX(window);
        int panelY = this.jeiRecipePanelY(window);

        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        this.renderJeiRecipeHeader(graphics, window, category, mouseX, mouseY);
        this.renderRecipeBrowserCategoryTabs(graphics, window, access, mouseX, mouseY, true);
        this.renderJeiRecipeHistoryButton(graphics, window, mouseX, mouseY);

        if (window.jeiFocusEntry == null || category == null) {
            graphics.text(this.font, "No recipes found", panelX + JEI_RECIPE_BORDER_PADDING, panelY + JEI_RECIPE_HEADER_HEIGHT + 12, this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        this.renderJeiRecipeStations(graphics, window, access, mouseX, mouseY);
        List<JeiRecipeLayoutPlacement> placements = this.visibleJeiRecipePlacements(window, category);
        if (placements.isEmpty()) {
            graphics.text(this.font, "No recipes found", this.jeiRecipeLayoutAreaX(window), this.jeiRecipeLayoutAreaY(window), this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        JeiRecipeLayoutPlacement hovered = null;
        for (JeiRecipeLayoutPlacement placement : placements) {
            try {
                access.tickRecipe(placement.recipe());
                access.renderRecipe(graphics, placement.recipe(), placement.x(), placement.y(), mouseX, mouseY);
                if (contains(mouseX, mouseY, placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                    hovered = placement;
                }
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI recipe render failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
                graphics.text(this.font, "Recipe render failed", placement.x(), placement.y(), this.uiColor(COLOR_MUTED_TEXT), false);
            }
        }

        this.renderJeiRecipeScrollbar(graphics, window, category);
        this.renderJeiRecipeOptionButtons(graphics, window, access, mouseX, mouseY);
        this.renderJeiRecipeTransferButtons(graphics, window, access, placements, mouseX, mouseY);
        this.renderJeiRecipeBookmarkButtons(graphics, window, access, placements, mouseX, mouseY);
        JeiRecipeTransferButtonHit transferHit = this.jeiRecipeTransferButtonAt(window, placements, mouseX, mouseY);
        if (transferHit != null && !transferHit.availability().missingInputIndexes().isEmpty()) {
            try {
                access.renderRecipeSlotHighlights(
                    graphics,
                    transferHit.placement().recipe(),
                    transferHit.placement().x(),
                    transferHit.placement().y(),
                    transferHit.availability().missingInputIndexes(),
                    JEI_RECIPE_MISSING_SLOT_COLOR
                );
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI recipe transfer highlight failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), transferHit.placement().index(), exception.toString());
            }
        }
        if (hovered != null) {
            try {
                access.renderRecipeOverlays(graphics, hovered.recipe(), hovered.x(), hovered.y(), mouseX, mouseY);
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI recipe overlay failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), hovered.index(), exception.toString());
            }
        }
    }

    private void renderRecipeBrowserCategoryTabs(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, int mouseX, int mouseY, boolean selectedOnly) {
        int tabsPerPage = this.jeiRecipeTabsPerPage(window);
        if (tabsPerPage <= 0 || window.jeiRecipeCategories.isEmpty()) {
            return;
        }

        int maxPage = this.jeiRecipeMaxCategoryTabPage(window);
        window.jeiCategoryTabPage = clamp(window.jeiCategoryTabPage, 0, maxPage);
        int start = window.jeiCategoryTabPage * tabsPerPage;
        int end = Math.min(window.jeiRecipeCategories.size(), start + tabsPerPage);
        int x = this.jeiRecipeTabsX(window);
        int y = this.jeiRecipeTabsY(window);
        for (int i = start; i < end; i++) {
            RecipeBrowserCategory category = window.jeiRecipeCategories.get(i);
            boolean selected = category.uid().equals(window.jeiSelectedRecipeCategoryUid);
            if (selected != selectedOnly) {
                x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
                continue;
            }
            boolean hovered = contains(mouseX, mouseY, x, y, JEI_RECIPE_TAB_SIZE, JEI_RECIPE_TAB_SIZE);
            this.renderRecipeBrowserTabFrame(graphics, x, y, selected);
            try {
                access.renderRecipeCategoryIcon(graphics, category, x + 4, y + 4);
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI recipe tab render failed desktop={} category={} reason={}", this.desktopId, category.uid(), exception.toString());
            }
            if (hovered && !selected) {
                graphics.fill(x + 2, y + 2, x + JEI_RECIPE_TAB_SIZE - 2, y + JEI_RECIPE_TAB_SIZE - 2, this.uiColor(0x22FFFFFF));
            }
            x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
        }
        if (selectedOnly) {
            this.renderRecipeBrowserCategoryTabPageButtons(graphics, window, mouseX, mouseY);
        }
    }

    private void renderRecipeBrowserCategoryTabPageButtons(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (!this.hasRecipeBrowserCategoryTabPages(window)) {
            return;
        }

        this.renderJeiRecipeButton(graphics, this.jeiPreviousCategoryTabPageButtonRect(window), mouseX, mouseY, JEI_ARROW_PREVIOUS_TEXTURE);
        this.renderJeiRecipeButton(graphics, this.jeiNextCategoryTabPageButtonRect(window), mouseX, mouseY, JEI_ARROW_NEXT_TEXTURE);
    }

    private void renderJeiRecipeHistoryButton(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        this.renderJeiRecipeButton(graphics, jeiRecipeHistoryButtonRect(window), mouseX, mouseY, this.isShiftHeld() ? JEI_ARROW_NEXT_TEXTURE : JEI_ARROW_PREVIOUS_TEXTURE);
    }

    private void renderJeiRecipeOptionButtons(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, int mouseX, int mouseY) {
        JeiRecipeButtonRect background = jeiRecipeOptionButtonBackgroundRect(window);
        renderJeiNineSlice(
            graphics,
            JEI_RECIPE_OPTIONS_TAB_TEXTURE,
            background.x(),
            background.y(),
            background.width(),
            background.height(),
            JEI_RECIPE_OPTION_TAB_WIDTH,
            JEI_RECIPE_OPTION_TAB_HEIGHT,
            JEI_RECIPE_OPTION_BUTTON_BORDER
        );
        this.renderJeiIconButton(
            graphics,
            this.jeiRecipeOptionButtonRect(window, JeiRecipeOptionButton.BOOKMARKED),
            mouseX,
            mouseY,
            JEI_BOOKMARKS_FIRST_TEXTURE,
            access.isRecipeSortStageEnabled(RecipeBrowserSortStage.BOOKMARKED)
        );
        this.renderJeiIconButton(
            graphics,
            this.jeiRecipeOptionButtonRect(window, JeiRecipeOptionButton.CRAFTABLE),
            mouseX,
            mouseY,
            JEI_CRAFTABLE_FIRST_TEXTURE,
            access.isRecipeSortStageEnabled(RecipeBrowserSortStage.CRAFTABLE)
        );
    }

    private void renderJeiRecipeHeader(GuiGraphicsExtractor graphics, InventoryWindow window, @Nullable RecipeBrowserCategory category, int mouseX, int mouseY) {
        Component title = category == null ? Component.literal(window.jeiMode == RecipeBrowserMode.USES ? "Uses" : "Recipes") : category.title();
        this.renderJeiRecipeNavigationRow(
            graphics,
            title.getString(),
            this.jeiPreviousCategoryButtonRect(window),
            this.jeiNextCategoryButtonRect(window),
            mouseX,
            mouseY
        );
    }

    private void renderJeiRecipeNavigationRow(GuiGraphicsExtractor graphics, String text, JeiRecipeButtonRect previous, JeiRecipeButtonRect next, int mouseX, int mouseY) {
        graphics.fill(previous.x() + previous.width(), previous.y(), next.x(), next.y() + next.height(), this.uiColor(0x30000000));
        int centerX = (previous.x() + next.x() + next.width()) / 2;
        int textY = previous.y() + Math.max(0, (previous.height() - this.font.lineHeight) / 2);
        graphics.centeredText(this.font, this.fitText(text, Math.max(0, next.x() - previous.x() - previous.width() - 6)), centerX, textY, this.uiColor(0xFFFFFFFF));
        this.renderJeiRecipeButton(graphics, previous, mouseX, mouseY, JEI_ARROW_PREVIOUS_TEXTURE);
        this.renderJeiRecipeButton(graphics, next, mouseX, mouseY, JEI_ARROW_NEXT_TEXTURE);
    }

    private void renderJeiRecipeButton(GuiGraphicsExtractor graphics, JeiRecipeButtonRect rect, int mouseX, int mouseY, ResourceLocation arrowTexture) {
        boolean hovered = contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
        this.renderRecipeBrowserButton(graphics, rect, hovered);
        int arrowX = rect.x() + (rect.width() - JEI_RECIPE_ARROW_WIDTH) / 2;
        int arrowY = rect.y() + (rect.height() - JEI_RECIPE_ARROW_HEIGHT) / 2;
        blitRegion(
            graphics,
            arrowTexture,
            arrowX,
            arrowY,
            0,
            0,
            JEI_RECIPE_ARROW_WIDTH,
            JEI_RECIPE_ARROW_HEIGHT,
            JEI_RECIPE_ARROW_WIDTH,
            JEI_RECIPE_ARROW_HEIGHT,
            JEI_RECIPE_ARROW_WIDTH,
            JEI_RECIPE_ARROW_HEIGHT
        );
    }

    private void renderJeiRecipeTransferButtons(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, List<JeiRecipeLayoutPlacement> placements, int mouseX, int mouseY) {
        for (JeiRecipeLayoutPlacement placement : placements) {
            JeiRecipeTransferTarget target = this.jeiRecipeTransferTargetFor(access, placement.recipe());
            if (target == null) {
                continue;
            }

            JeiRecipeTransferAvailability availability = this.jeiRecipeTransferAvailability(target);
            JeiRecipeButtonRect rect = this.jeiRecipeTransferButtonRect(placement, target.plan());
            this.renderJeiIconButton(
                graphics,
                rect,
                mouseX,
                mouseY,
                JEI_RECIPE_TRANSFER_TEXTURE,
                false,
                JEI_RECIPE_TRANSFER_BUTTON_ICON_SIZE
            );
            if (!availability.craftable()) {
                graphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), this.uiColor(0x44FF0000));
            }
        }
    }

    private void renderJeiRecipeBookmarkButtons(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, List<JeiRecipeLayoutPlacement> placements, int mouseX, int mouseY) {
        for (JeiRecipeLayoutPlacement placement : placements) {
            if (!access.canBookmarkRecipe(placement.recipe())) {
                continue;
            }
            this.renderJeiIconButton(
                graphics,
                this.jeiRecipeBookmarkButtonRect(placement),
                mouseX,
                mouseY,
                JEI_RECIPE_BOOKMARK_TEXTURE,
                access.isRecipeBookmarked(placement.recipe()),
                JEI_RECIPE_FAVORITE_BUTTON_ICON_SIZE
            );
        }
    }

    private void renderJeiIconButton(GuiGraphicsExtractor graphics, JeiRecipeButtonRect rect, int mouseX, int mouseY, ResourceLocation iconTexture, boolean pressed) {
        this.renderJeiIconButton(graphics, rect, mouseX, mouseY, iconTexture, pressed, 16);
    }

    private void renderJeiIconButton(GuiGraphicsExtractor graphics, JeiRecipeButtonRect rect, int mouseX, int mouseY, ResourceLocation iconTexture, boolean pressed, int iconSize) {
        boolean hovered = contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
        this.renderRecipeBrowserButton(graphics, rect, hovered);
        int iconX = rect.x() + (rect.width() - iconSize) / 2;
        int iconY = rect.y() + (rect.height() - iconSize) / 2;
        this.renderRecipeBrowserIcon(graphics, iconTexture, iconX, iconY, iconSize);
        if (pressed) {
            graphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), this.uiColor(0x1100FF00));
        }
    }

    private void renderJeiTabIconTexture(GuiGraphicsExtractor graphics, ResourceLocation texture, int x, int y) {
        this.renderRecipeBrowserIcon(graphics, texture, x, y, 16);
    }

    private void renderRecipeBrowserButton(GuiGraphicsExtractor graphics, JeiRecipeButtonRect rect, boolean hovered) {
        renderJeiNineSlice(
            graphics,
            hovered ? JEI_BUTTON_HIGHLIGHTED_TEXTURE : JEI_BUTTON_TEXTURE,
            rect.x(),
            rect.y(),
            rect.width(),
            rect.height(),
            JEI_BUTTON_TEXTURE_SIZE,
            JEI_BUTTON_TEXTURE_SIZE,
            JEI_BUTTON_TEXTURE_BORDER
        );
    }

    private void renderRecipeBrowserTabFrame(GuiGraphicsExtractor graphics, int x, int y, boolean selected) {
        blitRegion(
            graphics,
            selected ? JEI_TAB_SELECTED_TEXTURE : JEI_TAB_UNSELECTED_TEXTURE,
            x,
            y,
            0,
            0,
            JEI_RECIPE_TAB_SIZE,
            JEI_RECIPE_TAB_SIZE,
            JEI_RECIPE_TAB_SIZE,
            JEI_RECIPE_TAB_SIZE,
            JEI_RECIPE_TAB_SIZE,
            JEI_RECIPE_TAB_SIZE
        );
    }

    private void renderRecipeBrowserPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        renderJeiNineSlice(
            graphics,
            JEI_CATALYST_TAB_TEXTURE,
            x,
            y,
            width,
            height,
            JEI_RECIPE_STATION_TAB_SIZE,
            JEI_RECIPE_STATION_TAB_SIZE,
            JEI_RECIPE_STATION_TAB_BORDER_LEFT,
            JEI_RECIPE_STATION_TAB_BORDER_RIGHT,
            JEI_RECIPE_STATION_TAB_BORDER_TOP,
            JEI_RECIPE_STATION_TAB_BORDER_BOTTOM
        );
    }

    private void renderRecipeBrowserSlotFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        renderJeiNineSlice(
            graphics,
            JEI_CATALYST_SLOT_TEXTURE,
            x,
            y,
            width,
            height,
            JEI_RECIPE_STATION_SLOT_SIZE,
            JEI_RECIPE_STATION_SLOT_SIZE,
            JEI_RECIPE_STATION_SLOT_BORDER
        );
    }

    private void renderRecipeBrowserIcon(GuiGraphicsExtractor graphics, ResourceLocation texture, int x, int y, int size) {
        blitRegion(graphics, texture, x, y, 0, 0, size, size, 16, 16, 16, 16);
    }

    private String jeiRecipeButtonTooltip(JeiRecipeButton button) {
        if (button != JeiRecipeButton.HISTORY) {
            return button.tooltip();
        }
        if (this.isControlHeld()) {
            return "Back to item list";
        }
        return this.isShiftHeld() ? "Forward" : "Back";
    }

    private void renderJeiRecipeStations(GuiGraphicsExtractor graphics, InventoryWindow window, RecipeBrowserAccess access, int mouseX, int mouseY) {
        int visible = this.jeiVisibleStationCount(window);
        if (visible <= 0 || window.jeiStations.isEmpty()) {
            return;
        }

        window.jeiStationScroll = clamp(window.jeiStationScroll, 0, this.jeiMaxStationScroll(window));
        int x = this.jeiStationTabsX(window);
        int y = this.jeiStationTabsY(window);
        int end = Math.min(window.jeiStations.size(), window.jeiStationScroll + visible);
        int height = jeiRecipeStationTabsHeight(window);
        this.renderRecipeBrowserPanel(graphics, x, y, JEI_RECIPE_STATION_TAB_SIZE, height);
        for (int i = window.jeiStationScroll; i < end; i++) {
            RecipeBrowserEntry station = window.jeiStations.get(i);
            int slotY = this.jeiStationSlotY(window, i - window.jeiStationScroll);
            this.renderRecipeBrowserSlotFrame(graphics, x + JEI_RECIPE_STATION_PADDING, slotY, JEI_RECIPE_STATION_SLOT_SIZE, JEI_RECIPE_STATION_SLOT_SIZE);
            try {
                access.render(graphics, station, x + JEI_RECIPE_STATION_PADDING + 1, slotY + 1);
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI station render failed desktop={} reason={}", this.desktopId, exception.toString());
            }
            if (contains(mouseX, mouseY, x + JEI_RECIPE_STATION_PADDING, slotY, JEI_RECIPE_STATION_SLOT_SIZE, JEI_RECIPE_STATION_SLOT_SIZE)) {
                graphics.fill(x + JEI_RECIPE_STATION_PADDING, slotY, x + JEI_RECIPE_STATION_PADDING + JEI_RECIPE_STATION_SLOT_SIZE, slotY + JEI_RECIPE_STATION_SLOT_SIZE, this.uiColor(0x22FFFFFF));
            }
        }
    }

    private @Nullable RecipeBrowserTab selectedJeiTab(InventoryWindow window, List<RecipeBrowserTab> tabs) {
        return this.selectedJeiTab(window, tabs, true);
    }

    private @Nullable RecipeBrowserTab selectedJeiTab(InventoryWindow window, List<RecipeBrowserTab> tabs, boolean synchronizeState) {
        if (synchronizeState) this.refreshJeiSelection(window, tabs);
        for (RecipeBrowserTab tab : tabs) {
            if (tab.uid().equals(window.jeiSelectedTabUid)) {
                return tab;
            }
        }
        return !synchronizeState && !tabs.isEmpty() ? this.defaultJeiTab(window, tabs) : null;
    }

    private void refreshJeiSelection(InventoryWindow window, List<RecipeBrowserTab> tabs) {
        if (tabs.isEmpty()) {
            window.jeiSelectedTabUid = "";
            window.jeiScrollRow = 0;
            return;
        }

        for (RecipeBrowserTab tab : tabs) {
            if (tab.uid().equals(window.jeiSelectedTabUid)) {
                return;
            }
        }
        window.jeiSelectedTabUid = this.defaultJeiTab(window, tabs).uid();
        window.jeiScrollRow = 0;
    }

    private RecipeBrowserTab defaultJeiTab(InventoryWindow window, List<RecipeBrowserTab> tabs) {
        if (!window.jeiDefaultTabUid.isEmpty()) {
            for (RecipeBrowserTab tab : tabs) {
                if (tab.uid().equals(window.jeiDefaultTabUid)) {
                    return tab;
                }
            }
        }
        for (RecipeBrowserTab tab : tabs) {
            if (tab.kind() == RecipeBrowserTabKind.INGREDIENTS) {
                return tab;
            }
        }
        return tabs.get(0);
    }

    private void toggleJeiDefaultTab(InventoryWindow window) {
        if (window.jeiSelectedTabUid.isEmpty()) {
            return;
        }
        window.jeiDefaultTabUid = window.jeiSelectedTabUid.equals(window.jeiDefaultTabUid) ? "" : window.jeiSelectedTabUid;
        this.saveWindowState(window);
    }

    private int jeiVisibleIngredientTabCount(InventoryWindow window, List<RecipeBrowserTab> tabs) {
        if (tabs.isEmpty()) {
            return 0;
        }
        return Math.min(tabs.size(), jeiRecipeTopTabsPerPage(window));
    }

    private void clearJeiRecipeView(InventoryWindow window) {
        if (this.draggingJeiRecipeLayoutWindow == window) {
            this.clearJeiRecipeLayoutDrag();
        }
        window.jeiMode = RecipeBrowserMode.INGREDIENTS;
        window.jeiFocusEntry = null;
        window.jeiSelectedRecipeCategoryUid = "";
        window.jeiRecipePage = 0;
        window.jeiCategoryTabPage = 0;
        window.jeiStationScroll = 0;
        window.jeiRecipeCategories = List.of();
        window.jeiRecipeEntries = List.of();
        window.jeiStations = List.of();
        window.jeiBackHistory.clear();
        window.jeiForwardHistory.clear();
    }

    private void leaveJeiRecipeView(InventoryWindow window) {
        if (window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return;
        }
        this.clearJeiRecipeView(window);
        this.applyJeiWindowSize(window);
        DesktopDebug.trace("client JEI recipe back desktop={} window={}", this.desktopId, window.debugName());
    }

    private void enterJeiRecipeView(InventoryWindow window, RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        if (mode == RecipeBrowserMode.INGREDIENTS) {
            this.leaveJeiRecipeView(window);
            return;
        }

        window.jeiMode = mode;
        window.jeiFocusEntry = entry;
        window.jeiSelectedRecipeCategoryUid = "";
        window.jeiRecipePage = 0;
        window.jeiCategoryTabPage = 0;
        window.jeiStationScroll = 0;
        if (this.draggingJeiRecipeLayoutWindow == window) {
            this.clearJeiRecipeLayoutDrag();
        }
        this.rebuildJeiRecipeView(window);
        DesktopDebug.trace("client JEI recipe mode desktop={} window={} mode={} categories={} recipes={}", this.desktopId, window.debugName(), mode, window.jeiRecipeCategories.size(), window.jeiRecipeEntries.size());
    }

    private void navigateToJeiRecipeView(InventoryWindow window, RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        if (mode == RecipeBrowserMode.INGREDIENTS) {
            this.leaveJeiRecipeView(window);
            return;
        }

        JeiRecipeHistoryEntry current = this.currentJeiRecipeHistoryEntry(window);
        if (current != null) {
            window.jeiBackHistory.add(current);
        }
        window.jeiForwardHistory.clear();
        this.jeiAccess().addLookupHistory(entry);
        this.enterJeiRecipeView(window, entry, mode);
    }

    private void activateJeiRecipeHistoryButton(InventoryWindow window) {
        if (this.isControlHeld()) {
            this.leaveJeiRecipeView(window);
        } else if (this.isShiftHeld()) {
            this.navigateJeiRecipeHistoryForward(window);
        } else {
            this.navigateJeiRecipeHistoryBack(window);
        }
    }

    private void navigateJeiRecipeHistoryBack(InventoryWindow window) {
        JeiRecipeHistoryEntry current = this.currentJeiRecipeHistoryEntry(window);
        JeiRecipeHistoryEntry previous = popLast(window.jeiBackHistory);
        if (previous == null) {
            this.leaveJeiRecipeView(window);
            return;
        }

        if (current != null) {
            window.jeiForwardHistory.add(current);
        }
        this.enterJeiRecipeView(window, previous.entry(), previous.mode());
    }

    private void navigateJeiRecipeHistoryForward(InventoryWindow window) {
        JeiRecipeHistoryEntry current = this.currentJeiRecipeHistoryEntry(window);
        JeiRecipeHistoryEntry next = popLast(window.jeiForwardHistory);
        if (next == null) {
            return;
        }

        if (current != null) {
            window.jeiBackHistory.add(current);
        }
        this.enterJeiRecipeView(window, next.entry(), next.mode());
    }

    private @Nullable JeiRecipeHistoryEntry currentJeiRecipeHistoryEntry(InventoryWindow window) {
        return window.jeiMode == RecipeBrowserMode.INGREDIENTS || window.jeiFocusEntry == null ? null : new JeiRecipeHistoryEntry(window.jeiFocusEntry, window.jeiMode);
    }

    private static @Nullable JeiRecipeHistoryEntry popLast(List<JeiRecipeHistoryEntry> entries) {
        return entries.isEmpty() ? null : entries.remove(entries.size() - 1);
    }

    private void ensureJeiRecipeView(InventoryWindow window) {
        if (window.jeiMode == RecipeBrowserMode.INGREDIENTS || window.jeiFocusEntry == null) {
            return;
        }
        if (window.jeiRecipeCategories.isEmpty() && window.jeiRecipeEntries.isEmpty()) {
            this.rebuildJeiRecipeView(window);
        } else {
            this.refreshRecipeBrowserCategorySelection(window);
            this.clampJeiRecipePage(window);
            window.jeiStationScroll = clamp(window.jeiStationScroll, 0, this.jeiMaxStationScroll(window));
        }
    }

    private void rebuildJeiRecipeView(InventoryWindow window) {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable() || window.jeiFocusEntry == null || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            this.clearJeiRecipeView(window);
            this.applyJeiWindowSize(window);
            return;
        }

        window.jeiRecipeCategories = access.recipeCategories(window.jeiFocusEntry, window.jeiMode);
        this.refreshRecipeBrowserCategorySelection(window);
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            window.jeiRecipeEntries = List.of();
            window.jeiStations = List.of();
        } else {
            window.jeiRecipeEntries = access.recipes(window.jeiFocusEntry, window.jeiMode, category);
            window.jeiStations = access.craftingStations(category);
        }
        this.applyJeiWindowSize(window);
        this.clampJeiRecipePage(window);
        window.jeiStationScroll = clamp(window.jeiStationScroll, 0, this.jeiMaxStationScroll(window));
    }

    private @Nullable RecipeBrowserCategory selectedRecipeBrowserCategory(InventoryWindow window) {
        this.refreshRecipeBrowserCategorySelection(window);
        for (RecipeBrowserCategory category : window.jeiRecipeCategories) {
            if (category.uid().equals(window.jeiSelectedRecipeCategoryUid)) {
                return category;
            }
        }
        return null;
    }

    private void refreshRecipeBrowserCategorySelection(InventoryWindow window) {
        if (window.jeiRecipeCategories.isEmpty()) {
            window.jeiSelectedRecipeCategoryUid = "";
            window.jeiCategoryTabPage = 0;
            return;
        }

        for (int i = 0; i < window.jeiRecipeCategories.size(); i++) {
            RecipeBrowserCategory category = window.jeiRecipeCategories.get(i);
            if (category.uid().equals(window.jeiSelectedRecipeCategoryUid)) {
                this.ensureJeiSelectedCategoryTabVisible(window, i);
                return;
            }
        }

        window.jeiSelectedRecipeCategoryUid = window.jeiRecipeCategories.get(0).uid();
        window.jeiCategoryTabPage = 0;
    }

    private void selectRecipeBrowserCategory(InventoryWindow window, RecipeBrowserCategory category) {
        if (category.uid().equals(window.jeiSelectedRecipeCategoryUid)) {
            return;
        }
        window.jeiSelectedRecipeCategoryUid = category.uid();
        window.jeiRecipePage = 0;
        window.jeiStationScroll = 0;
        this.ensureJeiSelectedCategoryTabVisible(window, window.jeiRecipeCategories.indexOf(category));
        this.rebuildJeiRecipeView(window);
    }

    private void changeRecipeBrowserCategory(InventoryWindow window, int direction) {
        if (window.jeiRecipeCategories.isEmpty()) {
            return;
        }
        int index = this.selectedRecipeBrowserCategoryIndex(window);
        int next = clamp(index + direction, 0, window.jeiRecipeCategories.size() - 1);
        this.selectRecipeBrowserCategory(window, window.jeiRecipeCategories.get(next));
    }

    private void changeRecipeBrowserCategoryTabPage(InventoryWindow window, int direction) {
        int tabsPerPage = this.jeiRecipeTabsPerPage(window);
        if (tabsPerPage <= 0 || window.jeiRecipeCategories.isEmpty()) {
            return;
        }

        int nextPage = clamp(window.jeiCategoryTabPage + direction, 0, this.jeiRecipeMaxCategoryTabPage(window));
        if (nextPage == window.jeiCategoryTabPage) {
            return;
        }

        int categoryIndex = clamp(nextPage * tabsPerPage, 0, window.jeiRecipeCategories.size() - 1);
        window.jeiCategoryTabPage = nextPage;
        this.selectRecipeBrowserCategory(window, window.jeiRecipeCategories.get(categoryIndex));
    }

    private int selectedRecipeBrowserCategoryIndex(InventoryWindow window) {
        for (int i = 0; i < window.jeiRecipeCategories.size(); i++) {
            if (window.jeiRecipeCategories.get(i).uid().equals(window.jeiSelectedRecipeCategoryUid)) {
                return i;
            }
        }
        return 0;
    }

    private void ensureJeiSelectedCategoryTabVisible(InventoryWindow window, int categoryIndex) {
        int tabsPerPage = this.jeiRecipeTabsPerPage(window);
        if (tabsPerPage <= 0 || categoryIndex < 0) {
            window.jeiCategoryTabPage = 0;
            return;
        }
        window.jeiCategoryTabPage = clamp(categoryIndex / tabsPerPage, 0, this.jeiRecipeMaxCategoryTabPage(window));
    }

    private void applyJeiWindowSize(InventoryWindow window) {
        DesktopWindowSize size = this.jeiTargetWindowSize(window);
        window.width = size.width();
        window.height = size.height();
        int regularMaxHeight = this.jeiRegularMaxWindowHeight();
        this.clampWindowIntoDesktop(window, size.height() > regularMaxHeight ? 0 : WINDOW_PLACEMENT_MARGIN);
    }

    private DesktopWindowSize jeiTargetWindowSize(InventoryWindow window) {
        if (window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return DesktopWindowSize.of(JEI_WINDOW_WIDTH, JEI_WINDOW_HEIGHT);
        }

        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        int maxWidth = Math.max(JEI_WINDOW_WIDTH, this.desktopWidth() - WINDOW_PLACEMENT_MARGIN * 2);
        int regularMaxHeight = this.jeiRegularMaxWindowHeight();
        int stationHeight = jeiRecipeStationRequiredWindowHeight(window);
        int maxHeight = stationHeight > regularMaxHeight
            ? Math.max(JEI_RECIPE_MIN_HEIGHT, this.desktopHeight() - jeiRecipeTopTabProtrusion())
            : regularMaxHeight;
        int desiredWidth = JEI_WINDOW_WIDTH;
        int desiredHeight = JEI_RECIPE_MIN_HEIGHT;
        if (category != null) {
            int visibleRecipes = this.jeiTargetRecipePreviewCount(window, category, regularMaxHeight);
            int layoutAreaHeight = this.jeiRecipeLayoutAreaHeightFor(window, category, visibleRecipes);
            int panelHeight = JEI_RECIPE_HEADER_HEIGHT + JEI_RECIPE_NAV_BAR_PADDING + JEI_RECIPE_LIST_TOP_PADDING + JEI_RECIPE_BORDER_PADDING + layoutAreaHeight;
            desiredHeight = TOP_BAR_HEIGHT + WINDOW_CONTENT_PADDING * 2 + panelHeight;
        }
        desiredHeight = Math.max(desiredHeight, stationHeight);
        return DesktopWindowSize.of(clamp(desiredWidth, Math.min(JEI_WINDOW_WIDTH, maxWidth), maxWidth), clamp(desiredHeight, Math.min(JEI_RECIPE_MIN_HEIGHT, maxHeight), maxHeight));
    }

    private int jeiRegularMaxWindowHeight() {
        return Math.max(JEI_RECIPE_MIN_HEIGHT, this.desktopHeight() - WINDOW_PLACEMENT_MARGIN * 2 - jeiRecipeTopTabProtrusion());
    }

    private int jeiTargetRecipePreviewCount(InventoryWindow window, RecipeBrowserCategory category, int maxWindowHeight) {
        int recipeCount = Math.max(1, window.jeiRecipeEntries.size());
        int panelHeight = maxWindowHeight - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2;
        int availableLayoutHeight = Math.max(1, panelHeight - JEI_RECIPE_HEADER_HEIGHT - JEI_RECIPE_NAV_BAR_PADDING - JEI_RECIPE_LIST_TOP_PADDING - JEI_RECIPE_BORDER_PADDING);
        int recipeHeight = this.jeiRecipeLayoutHeight(window, category);
        int maxVisible = availableLayoutHeight <= recipeHeight + JEI_RECIPE_MIN_PADDING * 2
            ? 1
            : Math.max(1, (availableLayoutHeight - JEI_RECIPE_MIN_PADDING) / (recipeHeight + JEI_RECIPE_MIN_PADDING));
        return clamp(recipeCount, 1, maxVisible);
    }

    private int jeiRecipeLayoutAreaHeightFor(@Nullable InventoryWindow window, RecipeBrowserCategory category, int recipeCount) {
        int visible = Math.max(1, recipeCount);
        return visible * this.jeiRecipeLayoutHeight(window, category) + (visible + 1) * JEI_RECIPE_MIN_PADDING;
    }

    private int jeiRecipeLayoutHeight(@Nullable InventoryWindow window, @Nullable RecipeBrowserCategory category) {
        int fallback = category == null ? 1 : Math.max(1, category.height());
        if (window == null || window.jeiRecipeEntries.isEmpty()) {
            return fallback;
        }
        int height = fallback;
        for (RecipeBrowserRecipe entry : window.jeiRecipeEntries) {
            height = Math.max(height, Math.max(1, entry.height()));
        }
        return height;
    }

    private void clampJeiRecipePage(InventoryWindow window) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        window.jeiRecipePage = this.jeiRecipeFirstIndex(window, category);
    }

    private int jeiVisibleRecipeCount(InventoryWindow window, @Nullable RecipeBrowserCategory category) {
        if (category == null) {
            return 1;
        }
        int recipeHeight = this.jeiRecipeLayoutHeight(window, category);
        int availableHeight = Math.max(recipeHeight, this.jeiRecipeLayoutAreaHeight(window));
        int visible = availableHeight <= recipeHeight + JEI_RECIPE_MIN_PADDING * 2
            ? 1
            : Math.max(1, (availableHeight - JEI_RECIPE_MIN_PADDING) / (recipeHeight + JEI_RECIPE_MIN_PADDING));
        return clamp(Math.max(1, window.jeiRecipeEntries.size()), 1, visible);
    }

    private int jeiRecipeFirstIndex(InventoryWindow window, @Nullable RecipeBrowserCategory category) {
        return clamp(window.jeiRecipePage, 0, this.jeiRecipeMaxScrollIndex(window, category));
    }

    private int jeiRecipeMaxScrollIndex(InventoryWindow window, @Nullable RecipeBrowserCategory category) {
        if (window.jeiRecipeEntries.isEmpty()) {
            return 0;
        }
        int visible = this.jeiVisibleRecipeCount(window, category);
        return Math.max(0, window.jeiRecipeEntries.size() - Math.max(1, visible));
    }

    private List<JeiRecipeLayoutPlacement> visibleJeiRecipePlacements(InventoryWindow window, RecipeBrowserCategory category) {
        if (window.jeiRecipeEntries.isEmpty()) {
            return List.of();
        }

        int pageSize = this.jeiVisibleRecipeCount(window, category);
        int first = this.jeiRecipeFirstIndex(window, category);
        window.jeiRecipePage = first;
        int end = Math.min(window.jeiRecipeEntries.size(), first + pageSize);
        int visible = Math.max(1, end - first);
        int recipeHeight = this.jeiRecipeLayoutHeight(window, category);
        int availableHeight = Math.max(recipeHeight, this.jeiRecipeLayoutAreaHeight(window));
        int remainingHeight = Math.max(0, availableHeight - visible * recipeHeight);
        int spacing = this.jeiAccess().usesCompactRecipeSpacing(category)
            ? JEI_RECIPE_MIN_PADDING
            : Math.max(JEI_RECIPE_MIN_PADDING, remainingHeight / (visible + 1));
        int y = this.jeiRecipeLayoutAreaY(window) + spacing;
        List<JeiRecipeLayoutPlacement> placements = new ArrayList<>(visible);
        for (int i = first; i < end; i++) {
            RecipeBrowserRecipe recipe = window.jeiRecipeEntries.get(i);
            int recipeWidth = Math.max(1, recipe.width());
            int layoutX = this.jeiRecipeLayoutAreaX(window) + Math.max(0, (this.jeiRecipeLayoutAreaWidth(window) - recipeWidth - JEI_RECIPE_SIDE_BUTTON_RESERVED_WIDTH) / 2);
            int layoutY = y + Math.max(0, (recipeHeight - Math.max(1, recipe.height())) / 2);
            placements.add(new JeiRecipeLayoutPlacement(recipe, layoutX, layoutY, i));
            y += recipeHeight + spacing;
        }
        return placements;
    }

    private @Nullable JeiRecipeLayoutPlacement jeiRecipeLayoutPlacementAt(InventoryWindow window, double mouseX, double mouseY) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }
        for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
            if (contains(mouseX, mouseY, placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                return placement;
            }
        }
        return null;
    }

    private @Nullable JeiRecipeLayoutPlacement jeiRecipeLayoutPlacementFor(InventoryWindow window, RecipeBrowserRecipe recipe) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }
        for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
            if (placement.recipe() == recipe || placement.recipe().uid().equals(recipe.uid())) {
                return placement;
            }
        }
        return null;
    }

    private @Nullable JeiRecipeLayoutPlacement jeiRecipeBookmarkButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }
        RecipeBrowserAccess access = this.jeiAccess();
        for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
            if (!access.canBookmarkRecipe(placement.recipe())) {
                continue;
            }
            JeiRecipeButtonRect rect = this.jeiRecipeBookmarkButtonRect(placement);
            if (contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height())) {
                return placement;
            }
        }
        return null;
    }

    private @Nullable JeiRecipeTransferButtonHit jeiRecipeTransferButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }
        return this.jeiRecipeTransferButtonAt(window, this.visibleJeiRecipePlacements(window, category), mouseX, mouseY);
    }

    private @Nullable JeiRecipeTransferButtonHit jeiRecipeTransferButtonAt(InventoryWindow window, List<JeiRecipeLayoutPlacement> placements, double mouseX, double mouseY) {
        RecipeBrowserAccess access = this.jeiAccess();
        for (JeiRecipeLayoutPlacement placement : placements) {
            JeiRecipeTransferTarget target = this.jeiRecipeTransferTargetFor(access, placement.recipe());
            if (target == null) {
                continue;
            }
            JeiRecipeButtonRect rect = this.jeiRecipeTransferButtonRect(placement, target.plan());
            if (contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height())) {
                return new JeiRecipeTransferButtonHit(placement, target, this.jeiRecipeTransferAvailability(target));
            }
        }
        return null;
    }

    private @Nullable JeiRecipeTransferTarget jeiRecipeTransferTargetFor(RecipeBrowserAccess access, RecipeBrowserRecipe recipe) {
        InventoryWindow remembered = this.lastFocusedJeiTransferTargetWindow;
        if (this.windows.contains(remembered)) {
            JeiRecipeTransferTarget target = this.jeiRecipeTransferTargetFor(access, recipe, remembered);
            if (target != null) {
                return target;
            }
        }

        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow candidate = this.windows.get(i);
            if (candidate == remembered) {
                continue;
            }
            JeiRecipeTransferTarget target = this.jeiRecipeTransferTargetFor(access, recipe, candidate);
            if (target != null) {
                return target;
            }
        }
        this.logJeiTransferDiagnostic(
            "no-target|" + recipe.uid() + "|" + this.jeiTransferWindowsSummary(),
            "client no transfer target desktop={} recipe={} windows={} remembered={}",
            this.desktopId,
            recipe.uid(),
            this.jeiTransferWindowsSummary(),
            remembered == null ? "none" : this.jeiTransferWindowSummary(remembered)
        );
        return null;
    }

    private @Nullable JeiRecipeTransferTarget jeiRecipeTransferTargetFor(RecipeBrowserAccess access, RecipeBrowserRecipe recipe, @Nullable InventoryWindow candidate) {
        if (!this.isJeiTransferTargetCandidateWindow(candidate)) {
            return null;
        }

        AbstractContainerMenu menu = this.jeiTransferTargetMenu(candidate);
        if (menu == null) {
            this.logJeiTransferDiagnostic(
                "null-menu|" + recipe.uid() + "|" + this.jeiTransferWindowSummary(candidate),
                "client transfer candidate skipped reason=null-menu desktop={} recipe={} candidate={}",
                this.desktopId,
                recipe.uid(),
                this.jeiTransferWindowSummary(candidate)
            );
            return null;
        }

        try {
            RecipeBrowserTransferPlan plan = access.recipeTransferPlan(recipe, menu);
            if (plan == null) {
                this.logJeiTransferDiagnostic(
                    "plan-null|" + recipe.uid() + "|" + this.jeiTransferWindowSummary(candidate),
                    "client transfer candidate skipped reason=plan-null desktop={} recipe={} candidate={} menu={}",
                    this.desktopId,
                    recipe.uid(),
                    this.jeiTransferWindowSummary(candidate),
                    safeMenuKey(menu)
                );
                return null;
            }
            this.logJeiTransferDiagnostic(
                "target-ok|" + recipe.uid() + "|" + this.jeiTransferWindowSummary(candidate) + "|" + plan.requirements().size(),
                "client transfer target OK desktop={} recipe={} candidate={} session={} menu={} recipeSlots={} requirements={} button={}x{}+{},{}",
                this.desktopId,
                recipe.uid(),
                this.jeiTransferWindowSummary(candidate),
                this.jeiTransferTargetSessionId(candidate),
                safeMenuKey(menu),
                plan.recipeSlotIds(),
                plan.requirements().size(),
                plan.button().width(),
                plan.button().height(),
                plan.button().x(),
                plan.button().y()
            );
            return new JeiRecipeTransferTarget(this.jeiTransferTargetSessionId(candidate), menu, recipe, plan);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client JEI transfer target lookup failed desktop={} window={} reason={}", this.desktopId, candidate.debugName(), exception.toString());
            return null;
        }
    }

    private boolean isJeiTransferTargetCandidateWindow(@Nullable InventoryWindow window) {
        if (window == null || window.persistentHidden || window.kind == WindowKind.JEI) {
            return false;
        }
        if (window.kind == WindowKind.CHARACTER) {
            return true;
        }
        return window.kind == WindowKind.CONTAINER && window.session != null
            && (window.session.recipeTransferSupported()
                || this.jeiAccess() instanceof RecipeBrowserNativeTransfer provider
                    && provider.supportsNativeTransfer(window.containerMenu()));
    }

    private void logJeiTransferDiagnostic(String key, String message, Object... args) {
        if (!JEI_TRANSFER_DEBUG) {
            return;
        }

        long now = System.currentTimeMillis();
        if (key.equals(this.lastJeiTransferDiagnosticKey) && now - this.lastJeiTransferDiagnosticAt < 2_000L) {
            return;
        }
        this.lastJeiTransferDiagnosticKey = key;
        this.lastJeiTransferDiagnosticAt = now;
        DesktopDebug.warn("JEI_TRANSFER_DIAG " + message, args);
    }

    private String jeiTransferWindowsSummary() {
        if (this.windows.isEmpty()) {
            return "[]";
        }

        StringBuilder summary = new StringBuilder("[");
        for (int i = 0; i < this.windows.size(); i++) {
            if (i > 0) {
                summary.append(", ");
            }
            summary.append(this.jeiTransferWindowSummary(this.windows.get(i)));
        }
        summary.append(']');
        return summary.toString();
    }

    private String jeiTransferWindowSummary(@Nullable InventoryWindow window) {
        if (window == null) {
            return "none";
        }

        AbstractContainerMenu menu = window.containerMenu();
        return window.debugName()
            + "{kind="
            + window.kind
            + ",focused="
            + window.focused
            + ",session="
            + (window.session == null ? "none" : window.session.sessionId())
            + ",legacy="
            + (window.legacyMenu != null)
            + ",menu="
            + safeMenuKey(menu)
            + ",menuClass="
            + (menu == null ? "none" : menu.getClass().getName())
            + ",slots="
            + (menu == null ? 0 : menu.slots.size())
            + "}";
    }

    private @Nullable AbstractContainerMenu jeiTransferTargetMenu(InventoryWindow window) {
        if (window.kind == WindowKind.CHARACTER) {
            return this.playerMenu();
        }
        return window.containerMenu();
    }

    private int jeiTransferTargetSessionId(InventoryWindow window) {
        return window.kind == WindowKind.CHARACTER ? DesktopPackets.PLAYER_MENU_SESSION : window.sessionId();
    }

    private JeiRecipeTransferAvailability jeiRecipeTransferAvailability(JeiRecipeTransferTarget target) {
        var nativeAction = target.plan().nativeAction();
        if (nativeAction != null) return new JeiRecipeTransferAvailability(nativeAction.enabled(), List.of());
        List<Integer> missing = target.plan().missingInputIndexes(this.jeiTransferAvailableStacks(target));
        return new JeiRecipeTransferAvailability(missing.isEmpty(), missing);
    }

    private List<ItemStack> jeiTransferAvailableStacks(JeiRecipeTransferTarget target) {
        // Count a recipe slot exactly once even if another open menu exposes its backing storage.
        Set<PhysicalSlotKey> grid = new HashSet<>();
        List<ItemStack> stacks = new ArrayList<>();
        for (int slotId : target.plan().recipeSlotIds()) {
            if (slotId < 0 || slotId >= target.menu().slots.size()) continue;
            Slot slot = target.menu().slots.get(slotId);
            if (DesktopMenuBindings.isVirtualSlot(target.menu(), slot)
                || DesktopItemSourceLocks.isSlotLocked(this.player(), slot)) continue;
            if (grid.add(PhysicalSlotKey.of(target.menu(), slot)) && slot.hasItem()) stacks.add(slot.getItem());
        }
        for (Slot source : this.availableRecipeSlots(grid)) stacks.add(source.getItem());
        return stacks;
    }

    private boolean recipeBrowserViewMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        RecipeBrowserView view = window.recipeBrowserView;
        if (view == null || !this.recipeBrowserViewContentContains(window, event.x(), event.y())) {
            return true;
        }

        RecipeBrowserEntry entry = this.recipeBrowserViewEntryAt(window, event.x(), event.y());
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && entry != null) {
            this.navigateFromRecipeBrowserView(entry, RecipeBrowserMode.USES);
            return true;
        }

        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.draggingRecipeBrowserViewWindow = window;
            this.pressedRecipeBrowserViewEntry = entry;
            this.recipeBrowserViewPressX = event.x();
            this.recipeBrowserViewPressY = event.y();
            this.recipeBrowserViewDragged = false;
        }
        try {
            view.mouseClicked(event, doubleClick);
        } catch (RuntimeException | LinkageError exception) {
            this.clearRecipeBrowserViewDrag();
            DesktopDebug.warn("client recipe browser view click failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
        return true;
    }

    private boolean dragRecipeBrowserView(MouseButtonEvent event, double dragX, double dragY) {
        InventoryWindow window = this.draggingRecipeBrowserViewWindow;
        if (window == null) {
            return false;
        }
        RecipeBrowserView view = window.recipeBrowserView;
        if (!this.windows.contains(window) || window.persistentHidden || view == null) {
            this.clearRecipeBrowserViewDrag();
            return false;
        }

        double movedX = event.x() - this.recipeBrowserViewPressX;
        double movedY = event.y() - this.recipeBrowserViewPressY;
        if (!this.recipeBrowserViewDragged
            && movedX * movedX + movedY * movedY <= RECIPE_BROWSER_VIEW_CLICK_DRAG_THRESHOLD_SQUARED) {
            return true;
        }
        if (!this.recipeBrowserViewDragged) {
            this.recipeBrowserViewDragged = true;
        }

        try {
            view.mouseDragged(event, dragX, dragY);
        } catch (RuntimeException | LinkageError exception) {
            this.clearRecipeBrowserViewDrag();
            DesktopDebug.warn("client recipe browser view drag failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
        return true;
    }

    private boolean releaseRecipeBrowserViewDrag(MouseButtonEvent event) {
        InventoryWindow window = this.draggingRecipeBrowserViewWindow;
        if (window == null || event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return false;
        }
        RecipeBrowserEntry clickedEntry = this.pressedRecipeBrowserViewEntry;
        boolean dragged = this.recipeBrowserViewDragged;
        this.clearRecipeBrowserViewDrag();
        RecipeBrowserView view = window.recipeBrowserView;
        if (!this.windows.contains(window) || view == null) {
            return true;
        }

        try {
            view.mouseReleased(event);
        } catch (RuntimeException | LinkageError exception) {
            DesktopDebug.warn("client recipe browser view release failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
        if (!dragged && clickedEntry != null && this.recipeBrowserViewContentContains(window, event.x(), event.y())) {
            this.navigateFromRecipeBrowserView(clickedEntry, RecipeBrowserMode.RECIPES);
        }
        return true;
    }

    private void scrollRecipeBrowserView(InventoryWindow window, double mouseX, double mouseY, double scrollX, double scrollY) {
        RecipeBrowserView view = window.recipeBrowserView;
        if (view == null || !this.recipeBrowserViewContentContains(window, mouseX, mouseY)) {
            return;
        }

        try {
            view.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        } catch (RuntimeException | LinkageError exception) {
            DesktopDebug.warn("client recipe browser view scroll failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
        }
    }

    private boolean recipeBrowserViewContentContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            window.contentX(),
            window.contentY(),
            Math.max(1, window.width - WINDOW_CONTENT_PADDING * 2),
            Math.max(1, window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2)
        );
    }

    private @Nullable RecipeBrowserEntry recipeBrowserViewEntryAt(double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        return window == null ? null : this.recipeBrowserViewEntryAt(window, mouseX, mouseY);
    }

    private @Nullable RecipeBrowserEntry recipeBrowserViewEntryAt(InventoryWindow window, double mouseX, double mouseY) {
        RecipeBrowserView view = window.recipeBrowserView;
        if (window.kind != WindowKind.RECIPE_BROWSER_VIEW
            || window.persistentHidden
            || view == null
            || !this.recipeBrowserViewContentContains(window, mouseX, mouseY)) {
            return null;
        }
        try {
            return view.entryAt(mouseX, mouseY);
        } catch (RuntimeException | LinkageError exception) {
            DesktopDebug.warn("client recipe browser view entry hit failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            return null;
        }
    }

    private void navigateFromRecipeBrowserView(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        InventoryWindow recipeBrowserWindow = this.showJeiWindowForLookup();
        if (recipeBrowserWindow == null) {
            return;
        }
        this.navigateToJeiRecipeView(recipeBrowserWindow, entry, mode);
        this.bringToFront(recipeBrowserWindow);
        this.setFocusedWindow(recipeBrowserWindow);
        this.showIfNeeded(this.minecraft);
    }

    private void clearRecipeBrowserViewDrag() {
        this.draggingRecipeBrowserViewWindow = null;
        this.pressedRecipeBrowserViewEntry = null;
        this.recipeBrowserViewDragged = false;
    }

    private void sendJeiRecipeTransfer(JeiRecipeTransferTarget target, boolean maxTransfer) {
        var nativeAction = target.plan().nativeAction();
        if (nativeAction != null) {
            if (nativeAction.enabled()) nativeAction.transfer().accept(maxTransfer);
            return;
        }
        ResourceLocation recipeId = ResourceLocation.tryParse(target.recipe().recipeId());
        if (recipeId == null) {
            DesktopDebug.trace("client JEI transfer dropped recipe={} reason=missing-server-recipe-id", target.recipe().uid());
            return;
        }
        DesktopContainerClient.transferJeiRecipe(target.sessionId(), recipeId, maxTransfer);
    }

    private boolean jeiMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable()) {
            return true;
        }

        if (window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            return this.jeiRecipeMouseClicked(window, event, doubleClick);
        }

        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.jeiDefaultTabButtonContains(window, event.x(), event.y())) {
            this.toggleJeiDefaultTab(window);
            return true;
        }

        if (this.jeiSearchBoxContains(window, event.x(), event.y()) && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.editingJeiSearchWindow = window;
            this.updateSearchOverlay(this.jeiAccess());
            if (this.searchOverlay != null) this.searchOverlay.searchClicked();
            window.jeiSearchBox.text(this.jeiAccess().filterText());
            window.jeiSearchBox.focused(true);
            window.jeiSearchBox.moveToEnd(false);
            return true;
        }
        if (this.editingJeiSearchWindow == window && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            window.jeiSearchBox.focused(false);
            this.editingJeiSearchWindow = null;
        }

        JeiTabHit tabHit = this.jeiTabAt(window, event.x(), event.y());
        if (tabHit != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            window.jeiSelectedTabUid = tabHit.tab().uid();
            window.jeiScrollRow = 0;
            DesktopDebug.trace("client JEI tab desktop={} window={} tab={}", this.desktopId, window.debugName(), tabHit.tab().uid());
            return true;
        }

        if (this.jeiScrollbarContains(window, event.x(), event.y()) && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.scrollingJeiWindow = window;
            this.movingWindow = null;
            this.resizingWindow = null;
            this.clearJeiRecipeLayoutDrag();
            this.popupWindow = null;
            this.updateJeiScrollFromMouse(window, event.y());
            DesktopDebug.trace("client JEI scrollbar drag start desktop={} window={} scroll={}", this.desktopId, window.debugName(), window.jeiScrollRow);
            return true;
        }

        JeiEntryHit entryHit = this.jeiEntryAt(window, event.x(), event.y());
        if (entryHit != null) {
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.navigateToJeiRecipeView(window, entryHit.entry(), RecipeBrowserMode.RECIPES);
            } else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                this.navigateToJeiRecipeView(window, entryHit.entry(), RecipeBrowserMode.USES);
            }
            return true;
        }

        return true;
    }

    private boolean jeiRecipeMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (this.jeiRecipeScrollbarContains(window, event.x(), event.y())) {
                this.scrollingJeiWindow = window;
                this.movingWindow = null;
                this.resizingWindow = null;
                this.clearJeiRecipeLayoutDrag();
                this.popupWindow = null;
                this.updateJeiScrollFromMouse(window, event.y());
                DesktopDebug.trace("client JEI recipe scrollbar drag start desktop={} window={} scroll={}", this.desktopId, window.debugName(), window.jeiRecipePage);
                return true;
            }

            JeiRecipeOptionButton optionButton = this.jeiRecipeOptionButtonAt(window, event.x(), event.y());
            if (optionButton != null) {
                RecipeBrowserAccess access = this.jeiAccess();
                access.toggleRecipeSortStage(optionButton.stage());
                this.rebuildJeiRecipeView(window);
                return true;
            }

            JeiRecipeTransferButtonHit transferHit = this.jeiRecipeTransferButtonAt(window, event.x(), event.y());
            if (transferHit != null) {
                if (transferHit.availability().craftable()) {
                    this.sendJeiRecipeTransfer(transferHit.target(), this.isShiftHeld());
                }
                return true;
            }

            JeiRecipeLayoutPlacement bookmarkedPlacement = this.jeiRecipeBookmarkButtonAt(window, event.x(), event.y());
            if (bookmarkedPlacement != null) {
                this.jeiAccess().toggleRecipeBookmark(bookmarkedPlacement.recipe());
                this.rebuildJeiRecipeView(window);
                return true;
            }

            JeiRecipeButton button = this.jeiRecipeButtonAt(window, event.x(), event.y());
            if (button != null) {
                switch (button) {
                    case HISTORY -> this.activateJeiRecipeHistoryButton(window);
                    case PREVIOUS_CATEGORY -> this.changeRecipeBrowserCategory(window, -1);
                    case NEXT_CATEGORY -> this.changeRecipeBrowserCategory(window, 1);
                    case PREVIOUS_CATEGORY_TAB_PAGE -> this.changeRecipeBrowserCategoryTabPage(window, -1);
                    case NEXT_CATEGORY_TAB_PAGE -> this.changeRecipeBrowserCategoryTabPage(window, 1);
                }
                return true;
            }

            RecipeBrowserCategoryHit categoryHit = this.jeiRecipeCategoryAt(window, event.x(), event.y());
            if (categoryHit != null) {
                this.selectRecipeBrowserCategory(window, categoryHit.category());
                return true;
            }

            RecipeBrowserView expandedView = this.expandedRecipeBrowserViewAt(window, event.x(), event.y());
            if (expandedView != null) {
                this.addRecipeBrowserViewWindow(expandedView);
                return true;
            }
        }

        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category != null && (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT || event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
            for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
                if (!contains(event.x(), event.y(), placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                    continue;
                }
                try {
                    RecipeBrowserEntry hovered = this.jeiAccess().recipeIngredientAt(placement.recipe(), placement.x(), placement.y(), (int) event.x(), (int) event.y());
                    if (hovered != null) {
                        this.navigateToJeiRecipeView(window, hovered, event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT ? RecipeBrowserMode.RECIPES : RecipeBrowserMode.USES);
                        return true;
                    }
                } catch (RuntimeException exception) {
                    DesktopDebug.warn("client JEI recipe click failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
                }
            }
        }

        if (this.handleJeiRecipeLayoutMouseClicked(window, event, doubleClick)) {
            return true;
        }

        JeiStationHit stationHit = this.jeiStationAt(window, event.x(), event.y());
        if (stationHit != null) {
            if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.navigateToJeiRecipeView(window, stationHit.station(), RecipeBrowserMode.RECIPES);
            } else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                this.navigateToJeiRecipeView(window, stationHit.station(), RecipeBrowserMode.USES);
            }
            return true;
        }

        return true;
    }

    private @Nullable RecipeBrowserView expandedRecipeBrowserViewAt(InventoryWindow window, double mouseX, double mouseY) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category == null) {
            return null;
        }

        RecipeBrowserAccess access = this.jeiAccess();
        for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(window, category)) {
            if (!contains(mouseX, mouseY, placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                continue;
            }
            try {
                RecipeBrowserView view = access.expandedViewAt(placement.recipe(), placement.x(), placement.y(), mouseX, mouseY);
                if (view != null) {
                    return view;
                }
            } catch (RuntimeException | LinkageError exception) {
                DesktopDebug.warn("client recipe browser expand failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
                return null;
            }
        }
        return null;
    }

    private @Nullable InventoryWindow activeJeiSearchWindow() {
        InventoryWindow window = this.editingJeiSearchWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS || !this.jeiAccess().isAvailable()) {
            this.editingJeiSearchWindow = null;
            return null;
        }
        return window;
    }

    private boolean handleJeiSearchKey(KeyEvent event) {
        InventoryWindow window = this.activeJeiSearchWindow();
        if (window == null) {
            return false;
        }

        RecipeBrowserAccess access = this.jeiAccess();
        String text = access.filterText();
        DesktopTextBoxState searchBox = window.jeiSearchBox;
        searchBox.text(text);
        searchBox.focused(true);
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            searchBox.focused(false);
            this.editingJeiSearchWindow = null;
            return true;
        }
        if (event.isEscape()) {
            if (!text.isEmpty()) {
                this.setJeiSearchText(window, "");
                searchBox.text("");
            } else {
                searchBox.focused(false);
                this.editingJeiSearchWindow = null;
            }
            return true;
        }

        DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxKey(searchBox, event);
        if (result.changed()) {
            this.setJeiSearchText(window, searchBox.text());
        }
        return result.consumed();
    }

    private void setJeiSearchText(InventoryWindow window, String text) {
        this.jeiAccess().setFilterText(text);
        window.jeiScrollRow = 0;
    }

    private boolean scrollJeiWindow(InventoryWindow window, double scrollY) {
        if (scrollY == 0.0D) {
            return false;
        }

        List<RecipeBrowserEntry> entries = this.jeiVisibleEntries(window);
        JeiGridLayout layout = this.jeiGridLayout(entries.size());
        if (!layout.scrollable()) {
            return false;
        }

        int oldScroll = window.jeiScrollRow;
        window.jeiScrollRow = clamp(window.jeiScrollRow + (scrollY < 0.0 ? 1 : -1), 0, layout.maxScrollRow());
        DesktopDebug.trace("client JEI scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.jeiScrollRow, layout.maxScrollRow());
        return true;
    }

    private boolean scrollJeiRecipeWindow(InventoryWindow window, double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0.0D) {
            return false;
        }

        int maxStationScroll = this.jeiMaxStationScroll(window);
        if (maxStationScroll > 0 && this.jeiStationAreaContains(window, mouseX, mouseY)) {
            int oldScroll = window.jeiStationScroll;
            window.jeiStationScroll = clamp(window.jeiStationScroll + (scrollY < 0.0 ? 1 : -1), 0, maxStationScroll);
            DesktopDebug.trace("client JEI station scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.jeiStationScroll, maxStationScroll);
            return true;
        }

        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        if (category != null && this.jeiRecipeScrollAreaContains(window, mouseX, mouseY)) {
            if (this.handleJeiRecipeLayoutMouseScrolled(window, mouseX, mouseY, scrollX, scrollY)) {
                return true;
            }
            this.scrollJeiRecipeList(window, category, scrollY < 0.0 ? 1 : -1);
            return true;
        }

        return false;
    }

    private boolean handleJeiRecipeLayoutMouseScrolled(InventoryWindow window, double mouseX, double mouseY, double scrollX, double scrollY) {
        JeiRecipeLayoutPlacement placement = this.jeiRecipeLayoutPlacementAt(window, mouseX, mouseY);
        if (placement == null) {
            return false;
        }

        try {
            return this.jeiAccess().handleRecipeMouseScrolled(placement.recipe(), placement.x(), placement.y(), mouseX, mouseY, scrollX, scrollY);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client JEI recipe layout scroll failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
            return false;
        }
    }

    private boolean handleJeiRecipeLayoutMouseClicked(InventoryWindow window, MouseButtonEvent event, boolean doubleClick) {
        JeiRecipeLayoutPlacement placement = this.jeiRecipeLayoutPlacementAt(window, event.x(), event.y());
        if (placement == null) {
            return false;
        }

        try {
            if (this.jeiAccess().handleRecipeMouseClicked(placement.recipe(), placement.x(), placement.y(), event, doubleClick)) {
                this.draggingJeiRecipeLayoutWindow = window;
                this.draggingJeiRecipeLayoutEntry = placement.recipe();
                this.scrollingJeiWindow = null;
                return true;
            }
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client JEI recipe layout click failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
        }
        return false;
    }

    private boolean dragJeiRecipeLayout(MouseButtonEvent event, double dx, double dy) {
        InventoryWindow window = this.draggingJeiRecipeLayoutWindow;
        RecipeBrowserRecipe entry = this.draggingJeiRecipeLayoutEntry;
        if (window == null || entry == null || !this.windows.contains(window) || window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            this.clearJeiRecipeLayoutDrag();
            return false;
        }

        JeiRecipeLayoutPlacement placement = this.jeiRecipeLayoutPlacementFor(window, entry);
        if (placement == null) {
            this.clearJeiRecipeLayoutDrag();
            return false;
        }

        try {
            return this.jeiAccess().handleRecipeMouseDragged(placement.recipe(), placement.x(), placement.y(), event, dx, dy);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client JEI recipe layout drag failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
            this.clearJeiRecipeLayoutDrag();
            return false;
        }
    }

    private boolean releaseJeiRecipeLayoutDrag(MouseButtonEvent event) {
        InventoryWindow window = this.draggingJeiRecipeLayoutWindow;
        RecipeBrowserRecipe entry = this.draggingJeiRecipeLayoutEntry;
        if (window == null || entry == null) {
            return false;
        }

        JeiRecipeLayoutPlacement placement = this.jeiRecipeLayoutPlacementFor(window, entry);
        if (placement == null) {
            return true;
        }

        try {
            this.jeiAccess().handleRecipeMouseReleased(placement.recipe(), placement.x(), placement.y(), event);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client JEI recipe layout release failed desktop={} window={} index={} reason={}", this.desktopId, window.debugName(), placement.index(), exception.toString());
        }
        return true;
    }

    private void updateJeiScrollFromMouse(InventoryWindow window, double mouseY) {
        if (window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            this.updateJeiRecipeScrollFromMouse(window, mouseY);
            return;
        }

        List<RecipeBrowserEntry> entries = this.jeiVisibleEntries(window);
        JeiGridLayout layout = this.jeiGridLayout(entries.size());
        if (!layout.scrollable()) {
            window.jeiScrollRow = 0;
            return;
        }

        int trackTop = this.jeiScrollbarY(window);
        double amount = (mouseY - trackTop - SCROLLBAR_INSET - SCROLLBAR_THUMB_HEIGHT / 2.0D) / Math.max(1.0D, JEI_SCROLLBAR_TRACK_HEIGHT);
        window.jeiScrollRow = clamp(Math.round((float) amount * layout.maxScrollRow()), 0, layout.maxScrollRow());
    }

    private boolean scrollJeiRecipeList(InventoryWindow window, RecipeBrowserCategory category, int direction) {
        int maxScroll = this.jeiRecipeMaxScrollIndex(window, category);
        int oldScroll = window.jeiRecipePage;
        window.jeiRecipePage = clamp(window.jeiRecipePage + direction, 0, maxScroll);
        DesktopDebug.trace("client JEI recipe scroll desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.jeiRecipePage, maxScroll);
        return oldScroll != window.jeiRecipePage;
    }

    private void updateJeiRecipeScrollFromMouse(InventoryWindow window, double mouseY) {
        RecipeBrowserCategory category = this.selectedRecipeBrowserCategory(window);
        int maxScroll = this.jeiRecipeMaxScrollIndex(window, category);
        if (maxScroll <= 0) {
            window.jeiRecipePage = 0;
            return;
        }

        int trackTop = this.jeiRecipeScrollbarY(window);
        double amount = (mouseY - trackTop - SCROLLBAR_INSET - SCROLLBAR_THUMB_HEIGHT / 2.0D) / Math.max(1.0D, this.jeiRecipeScrollbarTrackHeight(window));
        window.jeiRecipePage = clamp(Math.round((float) amount * maxScroll), 0, maxScroll);
    }

    private void clampJeiScroll(InventoryWindow window) {
        if (window.kind != WindowKind.JEI) {
            return;
        }
        JeiGridLayout layout = this.jeiGridLayout(this.jeiVisibleEntries(window).size());
        window.jeiScrollRow = clamp(window.jeiScrollRow, 0, layout.maxScrollRow());
    }

    private List<RecipeBrowserEntry> jeiVisibleEntries(InventoryWindow window) {
        return this.jeiVisibleEntries(window, true);
    }

    private List<RecipeBrowserEntry> jeiVisibleEntries(InventoryWindow window, boolean synchronizeState) {
        RecipeBrowserAccess access = this.jeiAccess();
        if (!access.isAvailable() || window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            return List.of();
        }

        List<RecipeBrowserTab> tabs = access.tabs();
        RecipeBrowserTab selectedTab = this.selectedJeiTab(window, tabs, synchronizeState);
        return selectedTab == null ? List.of() : access.filteredEntries(selectedTab);
    }

    private JeiGridLayout jeiGridLayout(int itemCount) {
        int totalRows = rowsForSlots(itemCount, JEI_GRID_COLUMNS);
        return new JeiGridLayout(totalRows, Math.max(0, totalRows - JEI_GRID_ROWS), totalRows > JEI_GRID_ROWS);
    }

    private @Nullable JeiEntryHit jeiEntryAt(double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        return window == null ? null : this.jeiEntryAt(window, mouseX, mouseY);
    }

    private @Nullable JeiEntryHit jeiEntryAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS || !this.jeiGridContains(window, mouseX, mouseY)) {
            return null;
        }

        int gridX = this.jeiGridX(window);
        int gridY = this.jeiGridY(window);
        int column = ((int) mouseX - gridX + 1) / SLOT_SIZE;
        int row = ((int) mouseY - gridY + 1) / SLOT_SIZE;
        if (column < 0 || column >= JEI_GRID_COLUMNS || row < 0 || row >= JEI_GRID_ROWS) {
            return null;
        }

        List<RecipeBrowserEntry> entries = this.jeiVisibleEntries(window);
        window.jeiScrollRow = clamp(window.jeiScrollRow, 0, this.jeiGridLayout(entries.size()).maxScrollRow());
        int index = window.jeiScrollRow * JEI_GRID_COLUMNS + row * JEI_GRID_COLUMNS + column;
        if (index < 0 || index >= entries.size()) {
            return null;
        }

        return new JeiEntryHit(window, entries.get(index), gridX + column * SLOT_SIZE, gridY + row * SLOT_SIZE, index);
    }

    private @Nullable JeiTabHit jeiTabAt(double mouseX, double mouseY) {
        InventoryWindow window = this.windowAt(mouseX, mouseY);
        return window == null ? null : this.jeiTabAt(window, mouseX, mouseY);
    }

    private @Nullable JeiTabHit jeiTabAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS || !this.jeiAccess().isAvailable()) {
            return null;
        }

        List<RecipeBrowserTab> tabs = this.jeiAccess().tabs();
        int visible = this.jeiVisibleIngredientTabCount(window, tabs);
        int x = jeiRecipeTopTabsX(window);
        int y = jeiRecipeTopTabsY(window);
        for (int i = 0; i < visible; i++) {
            RecipeBrowserTab tab = tabs.get(i);
            if (contains(mouseX, mouseY, x, y, JEI_RECIPE_TAB_SIZE, JEI_RECIPE_TAB_SIZE)) {
                return new JeiTabHit(window, tab, x, y, JEI_RECIPE_TAB_SIZE);
            }
            x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
        }
        return null;
    }

    private boolean jeiGridContains(InventoryWindow window, double mouseX, double mouseY) {
        return window.kind == WindowKind.JEI
            && window.jeiMode == RecipeBrowserMode.INGREDIENTS
            && contains(mouseX, mouseY, this.jeiGridX(window) - 1, this.jeiGridY(window) - 1, JEI_GRID_COLUMNS * SLOT_SIZE, JEI_GRID_ROWS * SLOT_SIZE);
    }

    private boolean jeiListScrollAreaContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            return false;
        }
        int x = this.jeiGridX(window) - 1;
        int y = this.jeiGridY(window) - 1;
        int right = this.jeiScrollbarX(window) + SCROLLBAR_WIDTH;
        return contains(mouseX, mouseY, x, y, Math.max(1, right - x), JEI_SCROLLBAR_BACKGROUND_HEIGHT);
    }

    private boolean jeiSearchBoxContains(InventoryWindow window, double mouseX, double mouseY) {
        return window.kind == WindowKind.JEI
            && window.jeiMode == RecipeBrowserMode.INGREDIENTS
            && contains(mouseX, mouseY, this.jeiSearchX(window), this.jeiSearchY(window), this.jeiSearchWidth(window), JEI_SEARCH_HEIGHT);
    }

    private boolean jeiDefaultTabButtonContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            return false;
        }
        JeiRecipeButtonRect rect = this.jeiDefaultTabButtonRect(window);
        return contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height());
    }

    private @Nullable JeiRecipeOptionButton jeiRecipeOptionButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }
        for (JeiRecipeOptionButton button : JeiRecipeOptionButton.values()) {
            JeiRecipeButtonRect rect = this.jeiRecipeOptionButtonRect(window, button);
            if (contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height())) {
                return button;
            }
        }
        return null;
    }

    private boolean jeiScrollbarContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode != RecipeBrowserMode.INGREDIENTS) {
            return false;
        }

        JeiGridLayout layout = this.jeiGridLayout(this.jeiVisibleEntries(window).size());
        return layout.scrollable()
            && contains(mouseX, mouseY, this.jeiScrollbarX(window) - 2, this.jeiScrollbarY(window) - 2, SCROLLBAR_WIDTH + 4, JEI_SCROLLBAR_BACKGROUND_HEIGHT + 4);
    }

    private boolean jeiRecipeScrollAreaContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return false;
        }

        int x = this.jeiRecipeLayoutAreaX(window);
        int y = this.jeiRecipeLayoutAreaY(window);
        int width = this.jeiRecipePanelWidth(window) - JEI_RECIPE_BORDER_PADDING * 2;
        return contains(mouseX, mouseY, x, y, Math.max(1, width), this.jeiRecipeLayoutAreaHeight(window));
    }

    private boolean jeiRecipeScrollbarContains(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return false;
        }

        return this.jeiRecipeMaxScrollIndex(window, this.selectedRecipeBrowserCategory(window)) > 0
            && contains(mouseX, mouseY, this.jeiRecipeScrollbarX(window) - 2, this.jeiRecipeScrollbarY(window) - 2, SCROLLBAR_WIDTH + 4, this.jeiRecipeScrollbarHeight(window) + 4);
    }

    private @Nullable JeiRecipeButton jeiRecipeButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }
        for (JeiRecipeButton button : JeiRecipeButton.values()) {
            if ((button == JeiRecipeButton.PREVIOUS_CATEGORY_TAB_PAGE || button == JeiRecipeButton.NEXT_CATEGORY_TAB_PAGE) && !this.hasRecipeBrowserCategoryTabPages(window)) {
                continue;
            }
            JeiRecipeButtonRect rect = this.jeiRecipeButtonRect(window, button);
            if (contains(mouseX, mouseY, rect.x(), rect.y(), rect.width(), rect.height())) {
                return button;
            }
        }
        return null;
    }

    private JeiRecipeButtonRect jeiRecipeButtonRect(InventoryWindow window, JeiRecipeButton button) {
        return switch (button) {
            case HISTORY -> jeiRecipeHistoryButtonRect(window);
            case PREVIOUS_CATEGORY -> this.jeiPreviousCategoryButtonRect(window);
            case NEXT_CATEGORY -> this.jeiNextCategoryButtonRect(window);
            case PREVIOUS_CATEGORY_TAB_PAGE -> this.jeiPreviousCategoryTabPageButtonRect(window);
            case NEXT_CATEGORY_TAB_PAGE -> this.jeiNextCategoryTabPageButtonRect(window);
        };
    }

    private JeiRecipeButtonRect jeiPreviousCategoryButtonRect(InventoryWindow window) {
        return new JeiRecipeButtonRect(this.jeiRecipePanelX(window) + JEI_RECIPE_BORDER_PADDING, this.jeiRecipePanelY(window) + 4, JEI_RECIPE_BUTTON_SIZE, JEI_RECIPE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiNextCategoryButtonRect(InventoryWindow window) {
        return new JeiRecipeButtonRect(this.jeiRecipePanelX(window) + this.jeiRecipePanelWidth(window) - JEI_RECIPE_BORDER_PADDING - JEI_RECIPE_BUTTON_SIZE, this.jeiRecipePanelY(window) + 4, JEI_RECIPE_BUTTON_SIZE, JEI_RECIPE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiPreviousCategoryTabPageButtonRect(InventoryWindow window) {
        int x = window.x + window.width - JEI_RECIPE_TAB_PAGE_BUTTON_SIZE * 2 - JEI_RECIPE_TAB_PAGE_BUTTON_GAP;
        int y = jeiRecipeTopTabsY(window) + (JEI_RECIPE_TAB_SIZE - JEI_RECIPE_TAB_PAGE_BUTTON_SIZE) / 2;
        return new JeiRecipeButtonRect(x, y, JEI_RECIPE_TAB_PAGE_BUTTON_SIZE, JEI_RECIPE_TAB_PAGE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiNextCategoryTabPageButtonRect(InventoryWindow window) {
        JeiRecipeButtonRect previous = this.jeiPreviousCategoryTabPageButtonRect(window);
        return new JeiRecipeButtonRect(previous.x() + previous.width() + JEI_RECIPE_TAB_PAGE_BUTTON_GAP, previous.y(), JEI_RECIPE_TAB_PAGE_BUTTON_SIZE, JEI_RECIPE_TAB_PAGE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiRecipeBookmarkButtonRect(JeiRecipeLayoutPlacement placement) {
        JeiRecipeButtonRect transferRect = this.jeiRecipeSideButtonRect(placement, 0);
        int x = transferRect.x();
        int y = transferRect.y() - JEI_RECIPE_FAVORITE_BUTTON_SIZE - JEI_RECIPE_FAVORITE_BUTTON_GAP;
        return new JeiRecipeButtonRect(x, y, JEI_RECIPE_FAVORITE_BUTTON_SIZE, JEI_RECIPE_FAVORITE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiRecipeTransferButtonRect(JeiRecipeLayoutPlacement placement, RecipeBrowserTransferPlan plan) {
        return this.jeiRecipeSideButtonRect(placement, 0);
    }

    private JeiRecipeButtonRect jeiRecipeSideButtonRect(JeiRecipeLayoutPlacement placement, int indexFromBottom) {
        int x = placement.x() + Math.max(1, placement.recipe().width()) + JEI_RECIPE_FAVORITE_BUTTON_GAP;
        int y = placement.y()
            + Math.max(1, placement.recipe().height())
            - JEI_RECIPE_FAVORITE_BUTTON_SIZE
            - 4
            - indexFromBottom * (JEI_RECIPE_FAVORITE_BUTTON_SIZE + JEI_RECIPE_FAVORITE_BUTTON_GAP);
        return new JeiRecipeButtonRect(x, y, JEI_RECIPE_FAVORITE_BUTTON_SIZE, JEI_RECIPE_FAVORITE_BUTTON_SIZE);
    }

    private static JeiRecipeButtonRect jeiRecipeHistoryButtonRect(InventoryWindow window) {
        int x = jeiRecipeStationTabsX(window) + (JEI_RECIPE_STATION_TAB_SIZE - JEI_RECIPE_TAB_PAGE_BUTTON_SIZE) / 2 + 3;
        int y = jeiRecipeTopTabsY(window) + (JEI_RECIPE_TAB_SIZE - JEI_RECIPE_TAB_PAGE_BUTTON_SIZE) / 2 - 1;
        return new JeiRecipeButtonRect(x, y, JEI_RECIPE_TAB_PAGE_BUTTON_SIZE, JEI_RECIPE_TAB_PAGE_BUTTON_SIZE);
    }

    private JeiRecipeButtonRect jeiDefaultTabButtonRect(InventoryWindow window) {
        int x = window.x + TITLE_LEFT_PADDING + this.font.width(JEI_TITLE) + JEI_DEFAULT_TAB_BUTTON_GAP;
        int y = window.y + 4;
        return new JeiRecipeButtonRect(x, y, JEI_DEFAULT_TAB_BUTTON_SIZE, JEI_DEFAULT_TAB_BUTTON_SIZE);
    }

    private static JeiRecipeButtonRect jeiRecipeOptionButtonBackgroundRect(InventoryWindow window) {
        int width = JEI_RECIPE_OPTION_TAB_WIDTH;
        int height = JEI_RECIPE_OPTION_TAB_HEIGHT;
        int x = window.x - width + JEI_RECIPE_OPTION_TAB_OVERLAP;
        int y = window.y + window.height - height;
        return new JeiRecipeButtonRect(x, y, width, height);
    }

    private JeiRecipeButtonRect jeiRecipeOptionButtonRect(InventoryWindow window, JeiRecipeOptionButton button) {
        JeiRecipeButtonRect background = jeiRecipeOptionButtonBackgroundRect(window);
        int x = background.x() + JEI_RECIPE_OPTION_TAB_PADDING + JEI_RECIPE_OPTION_BUTTON_BORDER;
        int y = background.y() + JEI_RECIPE_OPTION_TAB_PADDING + JEI_RECIPE_OPTION_BUTTON_BORDER + button.ordinal() * JEI_RECIPE_OPTION_BUTTON_SIZE;
        return new JeiRecipeButtonRect(x, y, JEI_RECIPE_OPTION_BUTTON_SIZE, JEI_RECIPE_OPTION_BUTTON_SIZE);
    }

    private @Nullable RecipeBrowserCategoryHit jeiRecipeCategoryAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }

        int tabsPerPage = this.jeiRecipeTabsPerPage(window);
        if (tabsPerPage <= 0) {
            return null;
        }
        int start = window.jeiCategoryTabPage * tabsPerPage;
        int end = Math.min(window.jeiRecipeCategories.size(), start + tabsPerPage);
        int x = this.jeiRecipeTabsX(window);
        int y = this.jeiRecipeTabsY(window);
        for (int i = start; i < end; i++) {
            if (contains(mouseX, mouseY, x, y, JEI_RECIPE_TAB_SIZE, JEI_RECIPE_TAB_SIZE)) {
                return new RecipeBrowserCategoryHit(window.jeiRecipeCategories.get(i), x, y);
            }
            x += JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP;
        }
        return null;
    }

    private @Nullable JeiStationHit jeiStationAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.kind != WindowKind.JEI || window.jeiMode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }

        int visible = this.jeiVisibleStationCount(window);
        int end = Math.min(window.jeiStations.size(), window.jeiStationScroll + visible);
        int x = this.jeiStationTabsX(window);
        for (int i = window.jeiStationScroll; i < end; i++) {
            int slotY = this.jeiStationSlotY(window, i - window.jeiStationScroll);
            if (contains(mouseX, mouseY, x + JEI_RECIPE_STATION_PADDING, slotY, JEI_RECIPE_STATION_SLOT_SIZE, JEI_RECIPE_STATION_SLOT_SIZE)) {
                return new JeiStationHit(window.jeiStations.get(i), x, slotY);
            }
        }
        return null;
    }

    private boolean jeiStationAreaContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            this.jeiStationTabsX(window),
            this.jeiStationTabsY(window),
            JEI_RECIPE_STATION_TAB_SIZE,
            jeiRecipeStationTabsHeight(window)
        );
    }

    private int jeiRecipePanelX(InventoryWindow window) {
        return window.contentX();
    }

    private int jeiRecipePanelY(InventoryWindow window) {
        return window.contentY();
    }

    private int jeiRecipePanelWidth(InventoryWindow window) {
        return window.width - WINDOW_CONTENT_PADDING * 2;
    }

    private int jeiRecipePanelHeight(InventoryWindow window) {
        return window.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING * 2;
    }

    private int jeiRecipeTabsX(InventoryWindow window) {
        return jeiRecipeTopTabsX(window);
    }

    private int jeiRecipeTabsY(InventoryWindow window) {
        return jeiRecipeTopTabsY(window);
    }

    private int jeiRecipeTabsPerPage(InventoryWindow window) {
        return jeiRecipeTopTabsPerPage(window);
    }

    private int jeiRecipeMaxCategoryTabPage(InventoryWindow window) {
        int tabsPerPage = this.jeiRecipeTabsPerPage(window);
        return Math.max(0, rowsForSlots(window.jeiRecipeCategories.size(), tabsPerPage) - 1);
    }

    private boolean hasRecipeBrowserCategoryTabPages(InventoryWindow window) {
        return jeiRecipeHasCategoryTabPages(window);
    }

    private int jeiStationTabsX(InventoryWindow window) {
        return jeiRecipeStationTabsX(window);
    }

    private int jeiStationTabsY(InventoryWindow window) {
        return jeiRecipeStationTabsY(window);
    }

    private int jeiStationSlotY(InventoryWindow window, int visibleIndex) {
        return this.jeiStationTabsY(window) + JEI_RECIPE_STATION_PADDING + visibleIndex * (JEI_RECIPE_STATION_SLOT_SIZE + JEI_RECIPE_STATION_GAP);
    }

    private int jeiVisibleStationCount(InventoryWindow window) {
        return jeiRecipeVisibleStationCount(window);
    }

    private int jeiMaxStationScroll(InventoryWindow window) {
        return Math.max(0, window.jeiStations.size() - this.jeiVisibleStationCount(window));
    }

    private int jeiRecipeLayoutAreaX(InventoryWindow window) {
        return this.jeiRecipePanelX(window) + JEI_RECIPE_BORDER_PADDING;
    }

    private int jeiRecipeLayoutAreaY(InventoryWindow window) {
        return this.jeiRecipePanelY(window) + JEI_RECIPE_HEADER_HEIGHT + JEI_RECIPE_NAV_BAR_PADDING + JEI_RECIPE_LIST_TOP_PADDING;
    }

    private int jeiRecipeLayoutAreaWidth(InventoryWindow window) {
        int scrollbarReserve = this.jeiRecipeMaxScrollIndex(window, this.selectedRecipeBrowserCategory(window)) > 0 ? SCROLLBAR_WIDTH + JEI_RECIPE_SCROLLBAR_GAP : 0;
        return Math.max(1, this.jeiRecipePanelWidth(window) - JEI_RECIPE_BORDER_PADDING * 2 - scrollbarReserve);
    }

    private int jeiRecipeLayoutAreaHeight(InventoryWindow window) {
        return Math.max(1, this.jeiRecipePanelHeight(window) - JEI_RECIPE_HEADER_HEIGHT - JEI_RECIPE_BORDER_PADDING - JEI_RECIPE_NAV_BAR_PADDING - JEI_RECIPE_LIST_TOP_PADDING);
    }

    private int jeiRecipeScrollbarX(InventoryWindow window) {
        return this.jeiRecipePanelX(window) + this.jeiRecipePanelWidth(window) - JEI_RECIPE_BORDER_PADDING - SCROLLBAR_WIDTH;
    }

    private int jeiRecipeScrollbarY(InventoryWindow window) {
        return this.jeiRecipeLayoutAreaY(window);
    }

    private int jeiRecipeScrollbarHeight(InventoryWindow window) {
        return this.jeiRecipeLayoutAreaHeight(window);
    }

    private int jeiRecipeScrollbarTrackHeight(InventoryWindow window) {
        return Math.max(1, this.jeiRecipeScrollbarHeight(window) - SCROLLBAR_INSET * 2 - SCROLLBAR_THUMB_HEIGHT);
    }

    private int jeiSearchX(InventoryWindow window) {
        return window.contentX();
    }

    private int jeiSearchY(InventoryWindow window) {
        return window.contentY();
    }

    private int jeiSearchWidth(InventoryWindow window) {
        return window.width - WINDOW_CONTENT_PADDING * 2;
    }

    private int jeiGridX(InventoryWindow window) {
        return window.contentX();
    }

    private int jeiGridY(InventoryWindow window) {
        return window.contentY() + JEI_GRID_Y;
    }

    private int jeiScrollbarX(InventoryWindow window) {
        return this.jeiGridX(window) + JEI_GRID_COLUMNS * SLOT_SIZE + JEI_SCROLLBAR_GAP;
    }

    private int jeiScrollbarY(InventoryWindow window) {
        return this.jeiGridY(window) - 1;
    }

    private String fitText(String text, int maxWidth) {
        if (maxWidth <= 0) {
            return "";
        }
        if (this.font.width(text) <= maxWidth) {
            return text;
        }

        String suffix = "...";
        while (!text.isEmpty() && this.font.width(text + suffix) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text.isEmpty() ? "" : text + suffix;
    }

    private void renderContainerWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        List<Slot> slots = window.containerSlots();
        AbstractContainerMenu menu = window.containerMenu();
        int minX = window.containerMinSlotX();
        int minY = window.containerMinSlotY();
        DesktopDebug.detail(
            "client render container desktop={} window={} menu={} slots={} api={} resizable={} mouse={},{}",
            this.desktopId,
            window.debugName(),
            safeMenuKey(menu),
            slots.size(),
            definitionName(window.apiDefinition),
            this.isResizableStorageWindow(window),
            mouseX,
            mouseY
        );

        if (window.session != null && window.session.isMountSession()) {
            this.renderMountWindow(graphics, window, slots, menu, mouseX, mouseY);
            return;
        }

        if (this.renderApiWindow(graphics, window, mouseX, mouseY)) {
            return;
        }

        if (slots.isEmpty()) {
            graphics.text(this.font, "No item slots", window.contentX(), window.contentY(), this.uiColor(COLOR_MUTED_TEXT), false);
            return;
        }

        if (menu instanceof AbstractFurnaceMenu furnaceMenu) {
            this.renderFurnaceWindow(graphics, window, slots, furnaceMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof CraftingMenu craftingMenu) {
            this.renderCraftingTableWindow(graphics, window, craftingMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof AnvilMenu anvilMenu) {
            this.renderAnvilWindow(graphics, window, slots, anvilMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof CrafterMenu crafterMenu) {
            this.renderCrafterWindow(graphics, window, slots, crafterMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof BeaconMenu beaconMenu) {
            this.renderBeaconWindow(graphics, window, slots, beaconMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof BrewingStandMenu brewingMenu) {
            this.renderBrewingStandWindow(graphics, window, slots, brewingMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof CartographyTableMenu cartographyMenu) {
            this.renderCartographyTableWindow(graphics, window, slots, cartographyMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof SmithingMenu smithingMenu) {
            this.renderSmithingWindow(graphics, window, slots, smithingMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof GrindstoneMenu) {
            this.renderGrindstoneWindow(graphics, window, slots, mouseX, mouseY);
            return;
        }
        if (menu instanceof StonecutterMenu stonecutterMenu) {
            this.renderStonecutterWindow(graphics, window, slots, stonecutterMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof LoomMenu loomMenu) {
            this.renderLoomWindow(graphics, window, slots, loomMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof EnchantmentMenu enchantmentMenu) {
            this.renderEnchantmentWindow(graphics, window, slots, enchantmentMenu, mouseX, mouseY);
            return;
        }
        if (menu instanceof DesktopMerchantAccess merchantMenu) {
            this.renderMerchantWindow(graphics, window, slots, merchantMenu, mouseX, mouseY);
            return;
        }

        if (this.isResizableStorageWindow(window)) {
            SlotGridLayout layout = this.storageLayout(window, slots.size());
            this.clampStorageScroll(window);
            this.renderCompactSlots(graphics, window, slots, layout, mouseX, mouseY);
            this.renderScrollbar(graphics, window, layout);
            return;
        }

        for (Slot slot : slots) {
            int x = window.contentX() + slot.x - minX;
            int y = window.contentY() + slot.y - minY;
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean renderApiWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (window.apiClosedDelivered || window.apiDisposed) return true;
        if (window.apiDefinition == null) {
            return false;
        }

        try {
            DesktopDebug.detail(
                "client api render start desktop={} window={} menu={} definition={} mouse={},{}",
                this.desktopId,
                window.debugName(),
                safeMenuKey(window.containerMenu()),
                definitionName(window.apiDefinition),
                mouseX,
                mouseY
            );
            ((DesktopWindowDefinition) window.apiDefinition).render(this.apiContext(window, graphics, mouseX, mouseY));
            DesktopDebug.detail(
                "client api render end desktop={} window={} menu={} definition={}",
                this.desktopId,
                window.debugName(),
                safeMenuKey(window.containerMenu()),
                definitionName(window.apiDefinition)
            );
            return true;
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api render failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "render", "Window callback failed", exception);
            return false;
        }
    }

    private void renderMountWindow(GuiGraphicsExtractor graphics, InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, int mouseX, int mouseY) {
        DesktopContainerSession session = window.session;
        if (session == null) {
            return;
        }

        int contentX = window.contentX();
        int contentY = window.contentY();
        this.renderMountSlotIfPresent(graphics, slots, MOUNT_SADDLE_SLOT, contentX + MOUNT_EQUIPMENT_X, contentY + MOUNT_EQUIPMENT_Y, mouseX, mouseY);
        this.renderMountSlotIfPresent(graphics, slots, MOUNT_BODY_SLOT, contentX + MOUNT_EQUIPMENT_X, contentY + MOUNT_EQUIPMENT_Y + SLOT_SIZE, mouseX, mouseY);

        int modelX0 = contentX + MOUNT_MODEL_X;
        int modelY0 = contentY + MOUNT_MODEL_Y;
        int modelX1 = modelX0 + MOUNT_MODEL_WIDTH;
        int modelY1 = modelY0 + MOUNT_MODEL_HEIGHT;
        renderOnePixelNineSlice(graphics, MODEL_DISPLAY_TEXTURE, modelX0, modelY0, MOUNT_MODEL_WIDTH, MOUNT_MODEL_HEIGHT);
        LivingEntity mount = session.mountEntity(this.minecraft);
        if (mount != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics.unwrap(),
                modelX0,
                modelY0,
                modelX1,
                modelY1,
                MOUNT_MODEL_SCALE,
                MOUNT_MODEL_MOUSE_SCALE,
                mouseX,
                mouseY,
                mount
            );
        }

        int storageColumns = this.mountStorageColumns(session);
        for (int column = 0; column < storageColumns; column++) {
            for (int row = 0; row < MOUNT_STORAGE_ROWS; row++) {
                int slotIndex = MOUNT_STORAGE_START_SLOT + row * storageColumns + column;
                this.renderMountSlotIfPresent(
                    graphics,
                    slots,
                    slotIndex,
                    contentX + MOUNT_STORAGE_X + column * SLOT_SIZE,
                    contentY + MOUNT_STORAGE_Y + row * SLOT_SIZE,
                    mouseX,
                    mouseY
                );
            }
        }
    }

    private void renderMountSlotIfPresent(GuiGraphicsExtractor graphics, List<Slot> slots, int slotIndex, int x, int y, int mouseX, int mouseY) {
        Slot slot = mountSlot(slots, slotIndex);
        if (slot != null && slot.isActive()) {
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private static @Nullable Slot mountSlot(List<Slot> slots, int slotIndex) {
        return slotIndex >= 0 && slotIndex < slots.size() ? slots.get(slotIndex) : null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private @Nullable SlotHit apiSlotAt(InventoryWindow window, double mouseX, double mouseY) {
        if (window.apiClosedDelivered || window.apiDisposed) return null;
        if (window.apiDefinition == null || window.containerMenu() == null) {
            return null;
        }

        DesktopSlotHit apiHit;
        try {
            apiHit = ((DesktopWindowDefinition) window.apiDefinition).slotAt(this.apiContext(window, null, (int) mouseX, (int) mouseY), mouseX, mouseY);
        } catch (RuntimeException exception) {
            DesktopDebug.warn("client api slotAt failed desktop={} window={} reason={}", this.desktopId, window.debugName(), exception.toString());
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                window.debugName(), "slotAt", "Window callback failed", exception);
            return null;
        }
        if (apiHit == null) {
            return null;
        }

        AbstractContainerMenu menu = window.containerMenu();
        int slotId = apiHit.menuSlotId();
        Slot slot = DesktopMenuBindings.slot(menu, slotId);
        if (slot == null) {
            DesktopDebug.warn("client api slotAt ignored desktop={} window={} slot={} reason=out-of-range", this.desktopId, window.debugName(), slotId);
            return null;
        }

        return new SlotHit(slot, slotId, apiHit.x(), apiHit.y(), menu, window.sessionId());
    }

    private @Nullable SlotHit mountSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        SlotHit saddleHit = this.mountSlotHitAt(window, slots, menu, MOUNT_SADDLE_SLOT, window.contentX() + MOUNT_EQUIPMENT_X, window.contentY() + MOUNT_EQUIPMENT_Y, mouseX, mouseY);
        if (saddleHit != null) {
            return saddleHit;
        }

        SlotHit bodyHit = this.mountSlotHitAt(window, slots, menu, MOUNT_BODY_SLOT, window.contentX() + MOUNT_EQUIPMENT_X, window.contentY() + MOUNT_EQUIPMENT_Y + SLOT_SIZE, mouseX, mouseY);
        if (bodyHit != null) {
            return bodyHit;
        }

        if (window.session == null) {
            return null;
        }

        int storageColumns = this.mountStorageColumns(window.session);
        for (int column = 0; column < storageColumns; column++) {
            for (int row = 0; row < MOUNT_STORAGE_ROWS; row++) {
                int slotIndex = MOUNT_STORAGE_START_SLOT + row * storageColumns + column;
                SlotHit hit = this.mountSlotHitAt(
                    window,
                    slots,
                    menu,
                    slotIndex,
                    window.contentX() + MOUNT_STORAGE_X + column * SLOT_SIZE,
                    window.contentY() + MOUNT_STORAGE_Y + row * SLOT_SIZE,
                    mouseX,
                    mouseY
                );
                if (hit != null) {
                    return hit;
                }
            }
        }

        return null;
    }

    private @Nullable SlotHit mountSlotHitAt(
        InventoryWindow window,
        List<Slot> slots,
        AbstractContainerMenu menu,
        int slotIndex,
        int slotX,
        int slotY,
        double mouseX,
        double mouseY
    ) {
        Slot slot = mountSlot(slots, slotIndex);
        if (slot == null || !slot.isActive()) {
            return null;
        }
        if (!contains(mouseX, mouseY, slotX - 1, slotY - 1, SLOT_SIZE, SLOT_SIZE)) {
            return null;
        }

        return SlotHit.resolve(slot, slotX, slotY, menu, window.sessionId());
    }

    private void renderFurnaceWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        AbstractFurnaceMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = furnaceContentX(window);
        int contentY = furnaceContentY(window);

        this.renderFurnaceSlotIfPresent(graphics, slots, FURNACE_INPUT_SLOT, contentX + FURNACE_INPUT_X, contentY + FURNACE_INPUT_Y, mouseX, mouseY);
        this.renderFurnaceSlotIfPresent(graphics, slots, FURNACE_FUEL_SLOT, contentX + FURNACE_FUEL_X, contentY + FURNACE_FUEL_Y, mouseX, mouseY);
        this.renderFurnaceSlotIfPresent(graphics, slots, FURNACE_RESULT_SLOT, contentX + FURNACE_RESULT_X, contentY + FURNACE_RESULT_Y, mouseX, mouseY);

        int flameX = contentX + FURNACE_FLAME_X;
        int flameY = contentY + FURNACE_FLAME_Y;
        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            flameX,
            flameY,
            WIDGET_FLAME_EMPTY_X,
            WIDGET_FLAME_EMPTY_Y,
            WIDGET_FLAME_WIDTH,
            WIDGET_FLAME_HEIGHT,
            WIDGET_FLAME_WIDTH,
            WIDGET_FLAME_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );

        int flameFill = menu.isLit() ? Math.round(clampProgress(menu.getLitProgress()) * WIDGET_FLAME_HEIGHT) : 0;
        if (flameFill > 0) {
            int clippedY = WIDGET_FLAME_HEIGHT - flameFill;
            blitRegion(
                graphics,
                CONTAINER_WIDGETS_TEXTURE,
                flameX,
                flameY + clippedY,
                WIDGET_FLAME_FULL_X,
                WIDGET_FLAME_FULL_Y + clippedY,
                WIDGET_FLAME_WIDTH,
                flameFill,
                WIDGET_FLAME_WIDTH,
                flameFill,
                CONTAINER_WIDGETS_TEXTURE_WIDTH,
                CONTAINER_WIDGETS_TEXTURE_HEIGHT
            );
        }

        int arrowX = contentX + FURNACE_ARROW_X;
        int arrowY = contentY + FURNACE_ARROW_Y;
        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            arrowX,
            arrowY,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );

        int arrowFill = Math.round(clampProgress(menu.getBurnProgress()) * WIDGET_ARROW_WIDTH);
        if (arrowFill > 0) {
            blitRegion(
                graphics,
                CONTAINER_WIDGETS_TEXTURE,
                arrowX,
                arrowY,
                WIDGET_ARROW_FULL_X,
                WIDGET_ARROW_FULL_Y,
                arrowFill,
                WIDGET_ARROW_HEIGHT,
                arrowFill,
                WIDGET_ARROW_HEIGHT,
                CONTAINER_WIDGETS_TEXTURE_WIDTH,
                CONTAINER_WIDGETS_TEXTURE_HEIGHT
            );
        }

        this.renderRecipeBookButton(graphics, window, contentX + FURNACE_RECIPE_BUTTON_X, contentY + FURNACE_RECIPE_BUTTON_Y, mouseX, mouseY);
    }

    private void renderFurnaceSlotIfPresent(GuiGraphicsExtractor graphics, List<Slot> slots, int containerSlot, int x, int y, int mouseX, int mouseY) {
        Slot slot = furnaceSlot(slots, containerSlot);
        if (slot != null) {
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private void renderContainerSlotIfPresent(GuiGraphicsExtractor graphics, List<Slot> slots, int containerSlot, int x, int y, int mouseX, int mouseY) {
        Slot slot = containerSlot(slots, containerSlot);
        if (slot != null) {
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private void renderLargeContainerSlotIfPresent(GuiGraphicsExtractor graphics, List<Slot> slots, int containerSlot, int x, int y, int mouseX, int mouseY) {
        Slot slot = containerSlot(slots, containerSlot);
        if (slot == null) {
            return;
        }

        boolean hovered = contains(
            mouseX,
            mouseY,
            x + LARGE_SLOT_ITEM_OFFSET - 1,
            y + LARGE_SLOT_ITEM_OFFSET - 1,
            SLOT_SIZE,
            SLOT_SIZE
        );
        int itemX = x + LARGE_SLOT_ITEM_OFFSET;
        int itemY = y + LARGE_SLOT_ITEM_OFFSET;
        blitRegion(
            graphics,
            LARGE_SLOT_TEXTURE,
            x,
            y,
            0,
            0,
            LARGE_SLOT_TEXTURE_SIZE,
            LARGE_SLOT_TEXTURE_SIZE,
            LARGE_SLOT_TEXTURE_SIZE,
            LARGE_SLOT_TEXTURE_SIZE,
            LARGE_SLOT_TEXTURE_SIZE,
            LARGE_SLOT_TEXTURE_SIZE
        );
        if (hovered) {
            renderSlotHighlightBack(graphics, itemX, itemY);
        }
        if (slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), itemX, itemY, slot.index);
        }
        if (hovered) {
            renderSlotHighlightFront(graphics, itemX, itemY);
        }
    }

    private @Nullable SlotHit furnaceSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = furnaceContentX(window);
        int contentY = furnaceContentY(window);
        int[] containerSlots = {FURNACE_INPUT_SLOT, FURNACE_FUEL_SLOT, FURNACE_RESULT_SLOT};
        int[] slotXs = {contentX + FURNACE_INPUT_X, contentX + FURNACE_FUEL_X, contentX + FURNACE_RESULT_X};
        int[] slotYs = {contentY + FURNACE_INPUT_Y, contentY + FURNACE_FUEL_Y, contentY + FURNACE_RESULT_Y};

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = furnaceSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private void renderCraftingTableWindow(GuiGraphicsExtractor graphics, InventoryWindow window, CraftingMenu menu, int mouseX, int mouseY) {
        int contentX = craftingTableContentX(window);
        int contentY = craftingTableContentY(window);
        List<Slot> inputSlots = craftingTableInputSlots(menu);
        for (int row = 0; row < CRAFTING_TABLE_GRID_ROWS; row++) {
            for (int column = 0; column < CRAFTING_TABLE_GRID_COLUMNS; column++) {
                int slotIndex = row * CRAFTING_TABLE_GRID_COLUMNS + column;
                if (slotIndex >= inputSlots.size()) {
                    continue;
                }

                int x = contentX + CRAFTING_TABLE_GRID_X + column * SLOT_SIZE;
                int y = contentY + CRAFTING_TABLE_GRID_Y + row * SLOT_SIZE;
                this.renderSlot(graphics, inputSlots.get(slotIndex), x, y, mouseX, mouseY);
            }
        }

        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            contentX + CRAFTING_TABLE_ARROW_X,
            contentY + CRAFTING_TABLE_ARROW_Y,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );
        Slot resultSlot = craftingTableResultSlot(menu);
        if (resultSlot != null) {
            this.renderSlot(graphics, resultSlot, contentX + CRAFTING_TABLE_RESULT_X, contentY + CRAFTING_TABLE_RESULT_Y, mouseX, mouseY);
        }
        this.renderRecipeBookButton(graphics, window, contentX + CRAFTING_TABLE_RECIPE_BUTTON_X, contentY + CRAFTING_TABLE_RECIPE_BUTTON_Y, mouseX, mouseY);
    }

    private @Nullable SlotHit craftingTableSlotAt(InventoryWindow window, CraftingMenu menu, double mouseX, double mouseY) {
        int contentX = craftingTableContentX(window);
        int contentY = craftingTableContentY(window);
        List<Slot> inputSlots = craftingTableInputSlots(menu);
        for (int row = 0; row < CRAFTING_TABLE_GRID_ROWS; row++) {
            for (int column = 0; column < CRAFTING_TABLE_GRID_COLUMNS; column++) {
                int slotIndex = row * CRAFTING_TABLE_GRID_COLUMNS + column;
                if (slotIndex >= inputSlots.size()) {
                    continue;
                }

                int slotX = contentX + CRAFTING_TABLE_GRID_X + column * SLOT_SIZE;
                int slotY = contentY + CRAFTING_TABLE_GRID_Y + row * SLOT_SIZE;
                if (contains(mouseX, mouseY, slotX - 1, slotY - 1, SLOT_SIZE, SLOT_SIZE)) {
                    Slot slot = inputSlots.get(slotIndex);
                    return SlotHit.resolve(slot, slotX, slotY, menu, window.sessionId());
                }
            }
        }

        int resultX = contentX + CRAFTING_TABLE_RESULT_X;
        int resultY = contentY + CRAFTING_TABLE_RESULT_Y;
        if (contains(mouseX, mouseY, resultX - 1, resultY - 1, SLOT_SIZE, SLOT_SIZE)) {
            Slot slot = craftingTableResultSlot(menu);
            if (slot == null) {
                return null;
            }
            return SlotHit.resolve(slot, resultX, resultY, menu, window.sessionId());
        }

        return null;
    }

    private static List<Slot> craftingTableInputSlots(CraftingMenu menu) {
        int toIndex = Math.min(menu.slots.size(), 1 + CRAFTING_TABLE_GRID_ROWS * CRAFTING_TABLE_GRID_COLUMNS);
        if (toIndex <= 1) {
            return List.of();
        }
        return menu.slots.subList(1, toIndex);
    }

    private static @Nullable Slot craftingTableResultSlot(CraftingMenu menu) {
        int resultSlot = menu.getResultSlotIndex();
        return resultSlot >= 0 && resultSlot < menu.slots.size() ? menu.slots.get(resultSlot) : null;
    }

    private void renderAnvilWindow(GuiGraphicsExtractor graphics, InventoryWindow window, List<Slot> slots, AnvilMenu menu, int mouseX, int mouseY) {
        int contentX = anvilContentX(window);
        int contentY = anvilContentY(window);
        this.syncAnvilNameFromInput(window, menu);

        blitRegion(
            graphics,
            ANVIL_HAMMER_TEXTURE,
            contentX + ANVIL_HAMMER_X,
            contentY + ANVIL_HAMMER_Y,
            0,
            0,
            ANVIL_HAMMER_TEXTURE_SIZE,
            ANVIL_HAMMER_TEXTURE_SIZE,
            ANVIL_HAMMER_TEXTURE_SIZE,
            ANVIL_HAMMER_TEXTURE_SIZE,
            ANVIL_HAMMER_TEXTURE_SIZE,
            ANVIL_HAMMER_TEXTURE_SIZE
        );
        this.renderAnvilTextField(graphics, window, menu, contentX, contentY);
        this.renderContainerSlotIfPresent(graphics, slots, ANVIL_INPUT_SLOT, contentX + ANVIL_INPUT_SLOT_X, contentY + ANVIL_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, ANVIL_ADDITIONAL_SLOT, contentX + ANVIL_ADDITIONAL_SLOT_X, contentY + ANVIL_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, ANVIL_RESULT_SLOT, contentX + ANVIL_RESULT_SLOT_X, contentY + ANVIL_SLOT_Y, mouseX, mouseY);
        blitRegion(
            graphics,
            CARTOGRAPHY_PLUS_TEXTURE,
            contentX + ANVIL_PLUS_X,
            contentY + ANVIL_PLUS_Y,
            0,
            0,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE
        );
        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            contentX + ANVIL_ARROW_X,
            contentY + ANVIL_ARROW_Y,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );

        boolean hasInput = anvilSlotHasItem(slots, ANVIL_INPUT_SLOT);
        boolean hasAdditional = anvilSlotHasItem(slots, ANVIL_ADDITIONAL_SLOT);
        boolean hasResult = anvilSlotHasItem(slots, ANVIL_RESULT_SLOT);
        if ((hasInput || hasAdditional) && !hasResult) {
            this.blitSprite(graphics,
                ANVIL_ERROR_SPRITE,
                contentX + ANVIL_ERROR_X,
                contentY + ANVIL_ERROR_Y,
                ANVIL_ERROR_WIDTH,
                ANVIL_ERROR_HEIGHT
            );
        }

        this.renderAnvilCost(graphics, menu, slots, contentX, contentY);
    }

    private void renderAnvilTextField(GuiGraphicsExtractor graphics, InventoryWindow window, AnvilMenu menu, int contentX, int contentY) {
        boolean enabled = anvilInputSlot(menu).hasItem();
        this.blitSprite(graphics,
            enabled ? ANVIL_TEXT_FIELD_SPRITE : ANVIL_TEXT_FIELD_DISABLED_SPRITE,
            contentX + ANVIL_TEXT_FIELD_X,
            contentY + ANVIL_TEXT_FIELD_Y,
            ANVIL_TEXT_FIELD_WIDTH,
            ANVIL_TEXT_FIELD_HEIGHT
        );
        if (!enabled) {
            return;
        }

        DesktopTextBoxState nameBox = window.anvilNameBox;
        nameBox.text(window.anvilName);
        nameBox.focused(this.editingAnvilWindow == window);
        int textColor = nameBox.focused() ? 0xFFFFFFFF : 0xFFE8E8E8;
        this.renderInlineTextBoxText(graphics, nameBox, contentX + ANVIL_TEXT_X, contentY + ANVIL_TEXT_Y, ANVIL_TEXT_FIELD_WIDTH - 8, textColor);
    }

    private void renderAnvilCost(GuiGraphicsExtractor graphics, AnvilMenu menu, List<Slot> slots, int contentX, int contentY) {
        int cost = menu.getCost();
        if (cost <= 0 || !anvilSlotHasItem(slots, ANVIL_RESULT_SLOT)) {
            return;
        }

        LocalPlayer player = this.player();
        boolean tooExpensive = cost >= 40 && player != null && !player.hasInfiniteMaterials();
        Component label = tooExpensive
            ? Component.translatable("container.repair.expensive")
            : Component.translatable("container.repair.cost", cost);
        int color = tooExpensive ? 0xFFFF6060 : 0xFF80FF20;
        int x = contentX + ANVIL_INPUT_SLOT_X;
        int y = contentY + ANVIL_COST_Y;
        int width = this.font.width(label);
        graphics.fill(x - 2, y - 1, x + width + 2, y + 10, this.uiColor(0xCC3A3A3A));
        graphics.text(this.font, label, x, y, this.uiColor(color), false);
    }

    private @Nullable SlotHit anvilSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = anvilContentX(window);
        int contentY = anvilContentY(window);
        int[] containerSlots = {ANVIL_INPUT_SLOT, ANVIL_ADDITIONAL_SLOT, ANVIL_RESULT_SLOT};
        int[] slotXs = {contentX + ANVIL_INPUT_SLOT_X, contentX + ANVIL_ADDITIONAL_SLOT_X, contentX + ANVIL_RESULT_SLOT_X};
        int[] slotYs = {contentY + ANVIL_SLOT_Y, contentY + ANVIL_SLOT_Y, contentY + ANVIL_SLOT_Y};

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private boolean anvilTextFieldContains(InventoryWindow window, double mouseX, double mouseY) {
        return window.containerMenu() instanceof AnvilMenu
            && contains(
                mouseX,
                mouseY,
                anvilContentX(window) + ANVIL_TEXT_FIELD_X,
                anvilContentY(window) + ANVIL_TEXT_FIELD_Y,
                ANVIL_TEXT_FIELD_WIDTH,
                ANVIL_TEXT_FIELD_HEIGHT
            );
    }

    private void focusAnvilTextField(InventoryWindow window) {
        if (!(window.containerMenu() instanceof AnvilMenu anvilMenu)) {
            return;
        }

        this.syncAnvilNameFromInput(window, anvilMenu);
        if (!anvilInputSlot(anvilMenu).hasItem()) {
            this.editingAnvilWindow = null;
            return;
        }

        this.editingAnvilWindow = window;
        window.anvilNameBox.text(window.anvilName);
        window.anvilNameBox.focused(true);
        window.anvilNameBox.moveToEnd(false);
        window.anvilNameDirty = true;
        DesktopDebug.trace("client anvil focus desktop={} window={} name={}", this.desktopId, window.debugName(), window.anvilName);
    }

    private @Nullable InventoryWindow activeAnvilEditWindow() {
        InventoryWindow window = this.editingAnvilWindow;
        if (window == null || !this.windows.contains(window) || window.persistentHidden || !(window.containerMenu() instanceof AnvilMenu anvilMenu)) {
            this.editingAnvilWindow = null;
            return null;
        }

        if (!anvilInputSlot(anvilMenu).hasItem()) {
            this.editingAnvilWindow = null;
            return null;
        }

        return window;
    }

    private boolean handleAnvilEditKey(KeyEvent event) {
        InventoryWindow window = this.activeAnvilEditWindow();
        if (window == null) {
            return false;
        }

        DesktopTextBoxState nameBox = window.anvilNameBox;
        nameBox.text(window.anvilName);
        nameBox.focused(true);
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            nameBox.focused(false);
            this.editingAnvilWindow = null;
            return true;
        }
        if (event.isEscape()) {
            nameBox.focused(false);
            this.editingAnvilWindow = null;
            return true;
        }

        DesktopWidgets.TextEditResult result = DesktopWidgets.editTextBoxKey(nameBox, event, ANVIL_MAX_NAME_LENGTH);
        if (result.changed()) {
            window.anvilName = nameBox.text();
            this.submitAnvilName(window);
        }
        return result.consumed();
    }

    private void syncAnvilNameFromInput(InventoryWindow window, AnvilMenu menu) {
        ItemStack input = anvilInputSlot(menu).getItem();
        String inputName = input.isEmpty() ? "" : input.getHoverName().getString();
        if (input.isEmpty()) {
            window.anvilName = "";
            window.anvilLastInputName = "";
            window.anvilNameDirty = false;
            window.pendingAnvilName = null;
            if (this.editingAnvilWindow == window) {
                this.editingAnvilWindow = null;
            }
            return;
        }

        if (!window.anvilLastInputName.equals(inputName) && (this.editingAnvilWindow != window || !window.anvilNameDirty)) {
            window.anvilName = inputName;
            window.anvilNameDirty = false;
        }
        window.anvilLastInputName = inputName;
    }

    private void submitAnvilName(InventoryWindow window) {
        if (!(window.containerMenu() instanceof AnvilMenu anvilMenu)) {
            return;
        }

        String name = window.anvilName.length() > ANVIL_MAX_NAME_LENGTH
            ? window.anvilName.substring(0, ANVIL_MAX_NAME_LENGTH)
            : window.anvilName;
        window.anvilName = name;
        window.anvilNameDirty = true;
        DesktopDebug.trace("client anvil rename desktop={} session={} name={}", this.desktopId, window.sessionId(), name);
        if (window.session != null) {
            // Text input can outpace the single authenticated mutation lane. Retain only the
            // newest value and send it once the preceding mutation is acknowledged.
            window.pendingAnvilName = name;
            this.trySendPendingAnvilName(window);
            return;
        }

        anvilMenu.setItemName(name);
        if (this.minecraft != null
            && this.minecraft.getConnection() != null
            && window.legacyMenu == anvilMenu
            && this.minecraft.player != null
            && this.minecraft.player.containerMenu == anvilMenu) {
            this.minecraft.getConnection().send(new ServerboundRenameItemPacket(name));
        }
    }

    private void trySendPendingAnvilName(InventoryWindow window) {
        String pendingName = window.pendingAnvilName;
        if (pendingName == null
            || window.session == null
            || !(window.containerMenu() instanceof AnvilMenu anvilMenu)
            || !DesktopContainerClient.canDispatchOptimisticMutationNow()) {
            return;
        }
        if (!DesktopContainerClient.renameAnvil(window.session.sessionId(), pendingName)) {
            return;
        }
        // Only clear the value that was actually dispatched; a newer edit may have replaced it.
        if (pendingName.equals(window.pendingAnvilName)) {
            window.pendingAnvilName = null;
        }
        anvilMenu.setItemName(pendingName);
    }

    private static Slot anvilInputSlot(AnvilMenu menu) {
        return menu.getSlot(ANVIL_INPUT_SLOT);
    }

    private static boolean anvilSlotHasItem(List<Slot> slots, int containerSlot) {
        Slot slot = containerSlot(slots, containerSlot);
        return slot != null && slot.hasItem();
    }

    private void renderCrafterWindow(GuiGraphicsExtractor graphics, InventoryWindow window, List<Slot> slots, CrafterMenu menu, int mouseX, int mouseY) {
        int contentX = crafterContentX(window);
        int contentY = crafterContentY(window);
        for (int row = 0; row < CRAFTER_GRID_ROWS; row++) {
            for (int column = 0; column < CRAFTER_GRID_COLUMNS; column++) {
                int slotId = row * CRAFTER_GRID_COLUMNS + column;
                Slot slot = slotId < slots.size() ? slots.get(slotId) : null;
                if (slot == null) {
                    continue;
                }

                int x = contentX + CRAFTER_GRID_X + column * SLOT_SIZE;
                int y = contentY + CRAFTER_GRID_Y + row * SLOT_SIZE;
                this.renderCrafterInputSlot(graphics, menu, slot, x, y, mouseX, mouseY);
            }
        }

        ResourceLocation redstoneTexture = menu.isPowered() ? CRAFTER_POWERED_REDSTONE_TEXTURE : CRAFTER_UNPOWERED_REDSTONE_TEXTURE;
        blitRegion(
            graphics,
            redstoneTexture,
            contentX + CRAFTER_REDSTONE_X,
            contentY + CRAFTER_REDSTONE_Y,
            0,
            0,
            CRAFTER_REDSTONE_TEXTURE_SIZE,
            CRAFTER_REDSTONE_TEXTURE_SIZE,
            CRAFTER_REDSTONE_TEXTURE_SIZE,
            CRAFTER_REDSTONE_TEXTURE_SIZE,
            CRAFTER_REDSTONE_TEXTURE_SIZE,
            CRAFTER_REDSTONE_TEXTURE_SIZE
        );
        this.renderCrafterOutput(graphics, slots, contentX + CRAFTER_OUTPUT_X, contentY + CRAFTER_OUTPUT_Y, mouseX, mouseY);
    }

    private void renderCrafterInputSlot(GuiGraphicsExtractor graphics, CrafterMenu menu, Slot slot, int x, int y, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        ResourceLocation texture = menu.isSlotDisabled(slot.index) ? CRAFTER_DISABLED_SLOT_TEXTURE : CRAFTER_SLOT_TEXTURE;
        blitRegion(
            graphics,
            texture,
            x - 1,
            y - 1,
            0,
            0,
            CRAFTER_SLOT_TEXTURE_SIZE,
            CRAFTER_SLOT_TEXTURE_SIZE,
            CRAFTER_SLOT_TEXTURE_SIZE,
            CRAFTER_SLOT_TEXTURE_SIZE,
            CRAFTER_SLOT_TEXTURE_SIZE,
            CRAFTER_SLOT_TEXTURE_SIZE
        );
        if (hovered) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), x, y, slot.index);
        }
        if (this.searchOverlay != null) this.tintSearchSlot(graphics, slot.getItem(), x, y);
        if (hovered) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private void renderCrafterOutput(GuiGraphicsExtractor graphics, List<Slot> slots, int x, int y, int mouseX, int mouseY) {
        blitRegion(
            graphics,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE,
            x,
            y,
            0,
            0,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE,
            CRAFTER_OUTPUT_DISPLAY_TEXTURE_SIZE
        );
        Slot outputSlot = crafterOutputSlot(slots);
        if (outputSlot == null || !outputSlot.hasItem()) {
            return;
        }

        int itemX = x + CRAFTER_OUTPUT_ITEM_OFFSET;
        int itemY = y + CRAFTER_OUTPUT_ITEM_OFFSET;
        boolean hovered = contains(mouseX, mouseY, itemX - 1, itemY - 1, SLOT_SIZE, SLOT_SIZE);
        if (hovered) {
            renderSlotHighlightBack(graphics, itemX, itemY);
        }
        this.renderItemStack(graphics, outputSlot.getItem(), itemX, itemY, outputSlot.index);
        if (hovered) {
            renderSlotHighlightFront(graphics, itemX, itemY);
        }
    }

    private @Nullable SlotHit crafterSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = crafterContentX(window);
        int contentY = crafterContentY(window);
        for (int row = 0; row < CRAFTER_GRID_ROWS; row++) {
            for (int column = 0; column < CRAFTER_GRID_COLUMNS; column++) {
                int slotId = row * CRAFTER_GRID_COLUMNS + column;
                if (slotId >= slots.size()) {
                    continue;
                }

                int slotX = contentX + CRAFTER_GRID_X + column * SLOT_SIZE;
                int slotY = contentY + CRAFTER_GRID_Y + row * SLOT_SIZE;
                if (contains(mouseX, mouseY, slotX - 1, slotY - 1, SLOT_SIZE, SLOT_SIZE)) {
                    Slot slot = slots.get(slotId);
                    return SlotHit.resolve(slot, slotX, slotY, menu, window.sessionId());
                }
            }
        }

        return null;
    }

    private boolean crafterSlotStateClicked(InventoryWindow window, MouseButtonEvent event) {
        if (!(window.containerMenu() instanceof CrafterMenu crafterMenu) || this.minecraft == null || this.minecraft.player == null || this.minecraft.player.isSpectator()) {
            return false;
        }

        SlotHit hit = this.crafterSlotAt(window, window.containerSlots(), crafterMenu, event.x(), event.y());
        if (hit == null || hit.slotId() < 0 || hit.slotId() >= CRAFTER_INPUT_SLOT_COUNT || hit.slot().hasItem()) {
            return false;
        }

        boolean disabled = crafterMenu.isSlotDisabled(hit.slotId());
        if (!disabled && !this.sharedCarried.isEmpty()) {
            return false;
        }

        boolean enabled = disabled;
        DesktopDebug.trace("client crafter slot state desktop={} session={} slot={} enabled={}", this.desktopId, window.sessionId(), hit.slotId(), enabled);
        if (window.session != null) {
            if (DesktopContainerClient.clickButton(window.session.sessionId(), crafterSlotStateButtonId(hit.slotId(), enabled))) {
                crafterMenu.setSlotState(hit.slotId(), enabled);
            } else {
                DesktopDebug.warn("client crafter slot state dropped session={} slot={} enabled={} reason=packet-send-failed", window.session.sessionId(), hit.slotId(), enabled);
            }
            return true;
        }

        crafterMenu.setSlotState(hit.slotId(), enabled);
        if (this.minecraft.gameMode != null && window.legacyMenu == crafterMenu && this.minecraft.player.containerMenu == crafterMenu) {
            this.minecraft.gameMode.handleSlotStateChanged(hit.slotId(), crafterMenu.containerId, enabled);
        }
        return true;
    }

    private void renderBeaconWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        BeaconMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = beaconContentX(window);
        int contentY = beaconContentY(window);
        this.syncBeaconSelection(window, menu);
        blitRegion(
            graphics,
            BEACON_UI_TEXTURE,
            contentX,
            contentY,
            0,
            0,
            BEACON_UI_TEXTURE_WIDTH,
            BEACON_UI_TEXTURE_HEIGHT,
            BEACON_UI_TEXTURE_WIDTH,
            BEACON_UI_TEXTURE_HEIGHT,
            BEACON_UI_TEXTURE_WIDTH,
            BEACON_UI_TEXTURE_HEIGHT
        );

        this.renderCenteredBeaconLabel(graphics, Component.translatable("block.minecraft.beacon.primary"), contentX + BEACON_PRIMARY_LABEL_CENTER_X, contentY + BEACON_LABEL_Y);
        this.renderCenteredBeaconLabel(graphics, Component.translatable("block.minecraft.beacon.secondary"), contentX + BEACON_SECONDARY_LABEL_CENTER_X, contentY + BEACON_LABEL_Y);
        this.renderBeaconPowerButtons(graphics, window, menu, contentX, contentY, mouseX, mouseY);
        this.renderBeaconMaterials(graphics, contentX, contentY);
        this.renderContainerSlotIfPresent(graphics, slots, BEACON_PAYMENT_SLOT, contentX + BEACON_PAYMENT_SLOT_X, contentY + BEACON_PAYMENT_SLOT_Y, mouseX, mouseY);
        this.renderBeaconActionButton(
            graphics,
            BEACON_CONFIRM_SPRITE,
            contentX + BEACON_CONFIRM_X,
            contentY + BEACON_CONFIRM_Y,
            this.canConfirmBeacon(menu, window),
            contains(mouseX, mouseY, contentX + BEACON_CONFIRM_X, contentY + BEACON_CONFIRM_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)
        );
        this.renderBeaconActionButton(
            graphics,
            BEACON_CANCEL_SPRITE,
            contentX + BEACON_CANCEL_X,
            contentY + BEACON_CANCEL_Y,
            true,
            contains(mouseX, mouseY, contentX + BEACON_CANCEL_X, contentY + BEACON_CANCEL_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)
        );
    }

    private void renderCenteredBeaconLabel(GuiGraphicsExtractor graphics, Component label, int centerX, int y) {
        int x = centerX - this.font.width(label) / 2;
        graphics.text(this.font, label, x, y, this.uiColor(0xFFE8E8E8), false);
    }

    private void renderBeaconPowerButtons(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        BeaconMenu menu,
        int contentX,
        int contentY,
        int mouseX,
        int mouseY
    ) {
        int levels = menu.getLevels();
        for (int tier = 0; tier < Math.min(3, BeaconBlockEntity.BEACON_EFFECTS.size()); tier++) {
            List<Holder<MobEffect>> effects = BeaconBlockEntity.BEACON_EFFECTS.get(tier);
            int rowWidth = effects.size() * BEACON_BUTTON_SIZE + Math.max(0, effects.size() - 1) * BEACON_BUTTON_GAP;
            int rowX = contentX + BEACON_PRIMARY_BUTTON_BASE_X + (2 * BEACON_BUTTON_SIZE + BEACON_BUTTON_GAP - rowWidth) / 2;
            int rowY = contentY + BEACON_PRIMARY_BUTTON_BASE_Y + tier * BEACON_BUTTON_STEP_Y;
            for (int i = 0; i < effects.size(); i++) {
                Holder<MobEffect> effect = effects.get(i);
                int x = rowX + i * BEACON_BUTTON_STEP_X;
                this.renderBeaconPowerButton(
                    graphics,
                    effect,
                    x,
                    rowY,
                    tier < levels,
                    sameBeaconEffect(effect, window.beaconPrimary),
                    contains(mouseX, mouseY, x, rowY, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)
                );
            }
        }

        if (BeaconBlockEntity.BEACON_EFFECTS.size() > 3) {
            for (Holder<MobEffect> effect : BeaconBlockEntity.BEACON_EFFECTS.get(3)) {
                int x = contentX + BEACON_SECONDARY_BUTTON_X;
                int y = contentY + BEACON_SECONDARY_BUTTON_Y;
                this.renderBeaconPowerButton(
                    graphics,
                    effect,
                    x,
                    y,
                    this.canSelectBeaconSecondary(menu, window.beaconPrimary, effect),
                    sameBeaconEffect(effect, window.beaconSecondary),
                    contains(mouseX, mouseY, x, y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)
                );
            }
        }

        if (window.beaconPrimary != null) {
            int x = contentX + BEACON_UPGRADE_BUTTON_X;
            int y = contentY + BEACON_SECONDARY_BUTTON_Y;
            this.renderBeaconPowerButton(
                graphics,
                window.beaconPrimary,
                x,
                y,
                this.canSelectBeaconSecondary(menu, window.beaconPrimary, window.beaconPrimary),
                sameBeaconEffect(window.beaconPrimary, window.beaconSecondary),
                contains(mouseX, mouseY, x, y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)
            );
        }
    }

    private void renderBeaconPowerButton(
        GuiGraphicsExtractor graphics,
        Holder<MobEffect> effect,
        int x,
        int y,
        boolean enabled,
        boolean selected,
        boolean hovered
    ) {
        ResourceLocation buttonSprite = !enabled
            ? BEACON_BUTTON_DISABLED_SPRITE
            : selected ? BEACON_BUTTON_SELECTED_SPRITE : hovered ? BEACON_BUTTON_HIGHLIGHTED_SPRITE : BEACON_BUTTON_SPRITE;
        this.blitSprite(graphics, buttonSprite, x, y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE);
        if (this.minecraft != null) {
            TextureAtlasSprite effectSprite = this.minecraft.getMobEffectTextures().get(effect);
            this.blitSprite(graphics,
                effectSprite,
                x + BEACON_BUTTON_ICON_OFFSET,
                y + BEACON_BUTTON_ICON_OFFSET,
                BEACON_BUTTON_ICON_SIZE,
                BEACON_BUTTON_ICON_SIZE
            );
        }
    }

    private void renderBeaconActionButton(GuiGraphicsExtractor graphics, ResourceLocation icon, int x, int y, boolean enabled, boolean hovered) {
        ResourceLocation buttonSprite = !enabled ? BEACON_BUTTON_DISABLED_SPRITE : hovered ? BEACON_BUTTON_HIGHLIGHTED_SPRITE : BEACON_BUTTON_SPRITE;
        this.blitSprite(graphics, buttonSprite, x, y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE);
        this.blitSprite(graphics,
            icon,
            x + BEACON_BUTTON_ICON_OFFSET,
            y + BEACON_BUTTON_ICON_OFFSET,
            BEACON_BUTTON_ICON_SIZE,
            BEACON_BUTTON_ICON_SIZE
        );
    }

    private void renderBeaconMaterials(GuiGraphicsExtractor graphics, int contentX, int contentY) {
        ItemStack[] materials = {
            Items.NETHERITE_INGOT.getDefaultInstance(),
            Items.EMERALD.getDefaultInstance(),
            Items.DIAMOND.getDefaultInstance(),
            Items.GOLD_INGOT.getDefaultInstance(),
            Items.IRON_INGOT.getDefaultInstance()
        };
        for (int i = 0; i < materials.length && i < BEACON_MATERIALS_X.length; i++) {
            this.renderItemStack(graphics, materials[i], contentX + BEACON_MATERIALS_X[i], contentY + BEACON_MATERIALS_Y, i);
        }
    }

    private @Nullable SlotHit beaconSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int x = beaconContentX(window) + BEACON_PAYMENT_SLOT_X;
        int y = beaconContentY(window) + BEACON_PAYMENT_SLOT_Y;
        if (!contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)) {
            return null;
        }

        Slot slot = containerSlot(slots, BEACON_PAYMENT_SLOT);
        return slot == null ? null : SlotHit.resolve(slot, x, y, menu, window.sessionId());
    }

    private @Nullable BeaconButtonHit beaconButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!(window.containerMenu() instanceof BeaconMenu beaconMenu)) {
            return null;
        }

        int contentX = beaconContentX(window);
        int contentY = beaconContentY(window);
        this.syncBeaconSelection(window, beaconMenu);
        for (int tier = 0; tier < Math.min(3, BeaconBlockEntity.BEACON_EFFECTS.size()); tier++) {
            List<Holder<MobEffect>> effects = BeaconBlockEntity.BEACON_EFFECTS.get(tier);
            int rowWidth = effects.size() * BEACON_BUTTON_SIZE + Math.max(0, effects.size() - 1) * BEACON_BUTTON_GAP;
            int rowX = contentX + BEACON_PRIMARY_BUTTON_BASE_X + (2 * BEACON_BUTTON_SIZE + BEACON_BUTTON_GAP - rowWidth) / 2;
            int rowY = contentY + BEACON_PRIMARY_BUTTON_BASE_Y + tier * BEACON_BUTTON_STEP_Y;
            for (int i = 0; i < effects.size(); i++) {
                int x = rowX + i * BEACON_BUTTON_STEP_X;
                if (contains(mouseX, mouseY, x, rowY, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)) {
                    return new BeaconButtonHit(BeaconButtonKind.PRIMARY, effects.get(i));
                }
            }
        }

        if (BeaconBlockEntity.BEACON_EFFECTS.size() > 3) {
            for (Holder<MobEffect> effect : BeaconBlockEntity.BEACON_EFFECTS.get(3)) {
                int x = contentX + BEACON_SECONDARY_BUTTON_X;
                int y = contentY + BEACON_SECONDARY_BUTTON_Y;
                if (contains(mouseX, mouseY, x, y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)) {
                    return new BeaconButtonHit(BeaconButtonKind.SECONDARY, effect);
                }
            }
        }

        if (window.beaconPrimary != null
            && contains(mouseX, mouseY, contentX + BEACON_UPGRADE_BUTTON_X, contentY + BEACON_SECONDARY_BUTTON_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)) {
            return new BeaconButtonHit(BeaconButtonKind.UPGRADE, window.beaconPrimary);
        }

        if (contains(mouseX, mouseY, contentX + BEACON_CONFIRM_X, contentY + BEACON_CONFIRM_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)) {
            return new BeaconButtonHit(BeaconButtonKind.CONFIRM, null);
        }
        if (contains(mouseX, mouseY, contentX + BEACON_CANCEL_X, contentY + BEACON_CANCEL_Y, BEACON_BUTTON_SIZE, BEACON_BUTTON_SIZE)) {
            return new BeaconButtonHit(BeaconButtonKind.CANCEL, null);
        }

        return null;
    }

    private void syncBeaconSelection(InventoryWindow window, BeaconMenu menu) {
        Holder<MobEffect> menuPrimary = menu.getPrimaryEffect();
        Holder<MobEffect> menuSecondary = menu.getSecondaryEffect();
        if (!window.beaconSelectionDirty || sameBeaconEffect(window.beaconPrimary, menuPrimary) && sameBeaconEffect(window.beaconSecondary, menuSecondary)) {
            window.beaconPrimary = menuPrimary;
            window.beaconSecondary = menuSecondary;
            window.beaconSelectionDirty = false;
        }
    }

    private boolean canSelectBeaconPrimary(BeaconMenu menu, @Nullable Holder<MobEffect> effect) {
        if (effect == null) {
            return false;
        }

        int unlockedTiers = Math.min(menu.getLevels(), Math.min(3, BeaconBlockEntity.BEACON_EFFECTS.size()));
        for (int tier = 0; tier < unlockedTiers; tier++) {
            if (BeaconBlockEntity.BEACON_EFFECTS.get(tier).contains(effect)) {
                return true;
            }
        }
        return false;
    }

    private boolean canSelectBeaconSecondary(BeaconMenu menu, @Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary) {
        if (secondary == null) {
            return true;
        }
        if (menu.getLevels() < 4 || primary == null) {
            return false;
        }
        if (sameBeaconEffect(primary, secondary)) {
            return true;
        }
        return BeaconBlockEntity.BEACON_EFFECTS.size() > 3 && BeaconBlockEntity.BEACON_EFFECTS.get(3).contains(secondary);
    }

    private boolean canConfirmBeacon(BeaconMenu menu, InventoryWindow window) {
        return menu.hasPayment()
            && this.canSelectBeaconPrimary(menu, window.beaconPrimary)
            && this.canSelectBeaconSecondary(menu, window.beaconPrimary, window.beaconSecondary);
    }

    private static boolean sameBeaconEffect(@Nullable Holder<MobEffect> first, @Nullable Holder<MobEffect> second) {
        return first == second || first != null && first.equals(second);
    }

    private static int beaconButtonId(@Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary) {
        int primaryId = BeaconMenu.encodeEffect(primary) & BEACON_EFFECT_ID_MASK;
        int secondaryId = BeaconMenu.encodeEffect(secondary) & BEACON_EFFECT_ID_MASK;
        return primaryId | (secondaryId << BEACON_SECONDARY_EFFECT_SHIFT);
    }

    private static int beaconEffectId(@Nullable Holder<MobEffect> effect) {
        return BeaconMenu.encodeEffect(effect);
    }

    private void renderBrewingStandWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        BrewingStandMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = brewingContentX(window);
        int contentY = brewingContentY(window);
        blitRegion(
            graphics,
            BREWING_UI_SLOTS_TEXTURE,
            contentX,
            contentY,
            0,
            0,
            BREWING_UI_SLOTS_TEXTURE_WIDTH,
            BREWING_UI_SLOTS_TEXTURE_HEIGHT,
            BREWING_UI_SLOTS_TEXTURE_WIDTH,
            BREWING_UI_SLOTS_TEXTURE_HEIGHT,
            BREWING_UI_SLOTS_TEXTURE_WIDTH,
            BREWING_UI_SLOTS_TEXTURE_HEIGHT
        );
        this.renderBrewingWidgets(graphics, menu, contentX, contentY);
        this.renderBrewingSlotItem(graphics, slots, BREWING_FUEL_SLOT, contentX + BREWING_FUEL_SLOT_X, contentY + BREWING_FUEL_SLOT_Y, mouseX, mouseY);
        this.renderBrewingSlotItem(graphics, slots, BREWING_INGREDIENT_SLOT, contentX + BREWING_INGREDIENT_SLOT_X, contentY + BREWING_INGREDIENT_SLOT_Y, mouseX, mouseY);
        this.renderBrewingSlotItem(graphics, slots, BREWING_BOTTLE_0_SLOT, contentX + BREWING_BOTTLE_0_SLOT_X, contentY + BREWING_BOTTLE_0_SLOT_Y, mouseX, mouseY);
        this.renderBrewingSlotItem(graphics, slots, BREWING_BOTTLE_1_SLOT, contentX + BREWING_BOTTLE_1_SLOT_X, contentY + BREWING_BOTTLE_1_SLOT_Y, mouseX, mouseY);
        this.renderBrewingSlotItem(graphics, slots, BREWING_BOTTLE_2_SLOT, contentX + BREWING_BOTTLE_2_SLOT_X, contentY + BREWING_BOTTLE_2_SLOT_Y, mouseX, mouseY);
    }

    private void renderBrewingWidgets(GuiGraphicsExtractor graphics, BrewingStandMenu menu, int contentX, int contentY) {
        int fuelWidth = Mth.clamp((BREWING_FUEL_LENGTH_WIDTH * menu.getFuel() + 20 - 1) / 20, 0, BREWING_FUEL_LENGTH_WIDTH);
        if (fuelWidth > 0) {
            this.blitSprite(graphics,
                BREWING_FUEL_LENGTH_SPRITE,
                BREWING_FUEL_LENGTH_WIDTH,
                BREWING_FUEL_LENGTH_HEIGHT,
                0,
                0,
                contentX + BREWING_FUEL_LENGTH_X,
                contentY + BREWING_FUEL_LENGTH_Y,
                fuelWidth,
                BREWING_FUEL_LENGTH_HEIGHT
            );
        }

        int brewingTicks = menu.getBrewingTicks();
        if (brewingTicks <= 0) {
            return;
        }

        int progressHeight = (int) (BREWING_PROGRESS_HEIGHT * (1.0F - brewingTicks / 400.0F));
        if (progressHeight > 0) {
            this.blitSprite(graphics,
                BREWING_PROGRESS_SPRITE,
                BREWING_PROGRESS_WIDTH,
                BREWING_PROGRESS_HEIGHT,
                0,
                0,
                contentX + BREWING_PROGRESS_X,
                contentY + BREWING_PROGRESS_Y,
                BREWING_PROGRESS_WIDTH,
                progressHeight
            );
        }

        int bubbleLength = BREWING_BUBBLE_LENGTHS[brewingTicks / 2 % BREWING_BUBBLE_LENGTHS.length];
        if (bubbleLength > 0) {
            this.blitSprite(graphics,
                BREWING_BUBBLES_SPRITE,
                BREWING_BUBBLES_WIDTH,
                BREWING_BUBBLES_HEIGHT,
                0,
                BREWING_BUBBLES_HEIGHT - bubbleLength,
                contentX + BREWING_BUBBLES_X,
                contentY + BREWING_BUBBLES_BASE_Y - bubbleLength,
                BREWING_BUBBLES_WIDTH,
                bubbleLength
            );
        }
    }

    private void renderBrewingSlotItem(GuiGraphicsExtractor graphics, List<Slot> slots, int containerSlot, int x, int y, int mouseX, int mouseY) {
        Slot slot = containerSlot(slots, containerSlot);
        if (slot == null) {
            return;
        }

        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), x, y, slot.index);
        }
        if (this.searchOverlay != null) this.tintSearchSlot(graphics, slot.getItem(), x, y);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private @Nullable SlotHit brewingSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = brewingContentX(window);
        int contentY = brewingContentY(window);
        int[] containerSlots = {BREWING_FUEL_SLOT, BREWING_INGREDIENT_SLOT, BREWING_BOTTLE_0_SLOT, BREWING_BOTTLE_1_SLOT, BREWING_BOTTLE_2_SLOT};
        int[] slotXs = {
            contentX + BREWING_FUEL_SLOT_X,
            contentX + BREWING_INGREDIENT_SLOT_X,
            contentX + BREWING_BOTTLE_0_SLOT_X,
            contentX + BREWING_BOTTLE_1_SLOT_X,
            contentX + BREWING_BOTTLE_2_SLOT_X
        };
        int[] slotYs = {
            contentY + BREWING_FUEL_SLOT_Y,
            contentY + BREWING_INGREDIENT_SLOT_Y,
            contentY + BREWING_BOTTLE_0_SLOT_Y,
            contentY + BREWING_BOTTLE_1_SLOT_Y,
            contentY + BREWING_BOTTLE_2_SLOT_Y
        };

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private void renderCartographyTableWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        CartographyTableMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = cartographyContentX(window);
        int contentY = cartographyContentY(window);
        this.renderContainerSlotIfPresent(graphics, slots, CARTOGRAPHY_MAP_SLOT, contentX + CARTOGRAPHY_MAP_SLOT_X, contentY + CARTOGRAPHY_MAP_SLOT_Y, mouseX, mouseY);
        blitRegion(
            graphics,
            CARTOGRAPHY_PLUS_TEXTURE,
            contentX + CARTOGRAPHY_PLUS_X,
            contentY + CARTOGRAPHY_PLUS_Y,
            0,
            0,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE,
            CARTOGRAPHY_PLUS_TEXTURE_SIZE
        );
        this.renderContainerSlotIfPresent(graphics, slots, CARTOGRAPHY_ADDITIONAL_SLOT, contentX + CARTOGRAPHY_ADDITIONAL_SLOT_X, contentY + CARTOGRAPHY_ADDITIONAL_SLOT_Y, mouseX, mouseY);
        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            contentX + CARTOGRAPHY_ARROW_X,
            contentY + CARTOGRAPHY_ARROW_Y,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );

        CartographyPreview preview = this.cartographyPreview(menu);
        if (preview.error()) {
            this.blitSprite(graphics,
                CARTOGRAPHY_ERROR_SPRITE,
                contentX + CARTOGRAPHY_ERROR_X,
                contentY + CARTOGRAPHY_ERROR_Y,
                CARTOGRAPHY_ERROR_WIDTH,
                CARTOGRAPHY_ERROR_HEIGHT
            );
        }
        this.renderCartographyPreview(graphics, preview, contentX + CARTOGRAPHY_PREVIEW_X, contentY + CARTOGRAPHY_PREVIEW_Y);
        this.renderContainerSlotIfPresent(graphics, slots, CARTOGRAPHY_RESULT_SLOT, contentX + CARTOGRAPHY_RESULT_SLOT_X, contentY + CARTOGRAPHY_RESULT_SLOT_Y, mouseX, mouseY);
    }

    private CartographyPreview cartographyPreview(CartographyTableMenu menu) {
        ItemStack additional = menu.getSlot(CARTOGRAPHY_ADDITIONAL_SLOT).getItem();
        boolean emptyMap = additional.is(Items.MAP);
        boolean paper = additional.is(Items.PAPER);
        boolean glassPane = additional.is(Items.GLASS_PANE);
        ItemStack mapStack = menu.getSlot(CARTOGRAPHY_MAP_SLOT).getItem();
        MapId mapId = mapStack.get(DataComponents.MAP_ID);
        MapItemSavedData mapData = null;
        boolean error = false;
        if (mapId != null && this.minecraft != null && this.minecraft.level != null) {
            mapData = MapItem.getSavedData(mapId, this.minecraft.level);
            if (mapData != null) {
                if (mapData.locked && (paper || glassPane)) {
                    error = true;
                }
                if (paper && mapData.scale >= 4) {
                    error = true;
                }
            }
        }

        return new CartographyPreview(mapId, mapData, emptyMap, paper, glassPane, error);
    }

    private void renderCartographyPreview(GuiGraphicsExtractor graphics, CartographyPreview preview, int x, int y) {
        if (preview.paper() && !preview.error()) {
            this.blitSprite(graphics, CARTOGRAPHY_SCALED_MAP_SPRITE, x, y, CARTOGRAPHY_PREVIEW_SIZE, CARTOGRAPHY_PREVIEW_SIZE);
            this.renderCartographyMap(graphics, preview.mapId(), preview.mapData(), x + 18, y + 18, 0.226F);
            return;
        }

        if (preview.emptyMap()) {
            this.blitSprite(graphics, CARTOGRAPHY_DUPLICATED_MAP_SPRITE, x + 16, y, CARTOGRAPHY_DUPLICATED_WIDTH, CARTOGRAPHY_PREVIEW_SIZE);
            this.renderCartographyMap(graphics, preview.mapId(), preview.mapData(), x + 19, y + 3, 0.34F);
            graphics.nextStratum();
            this.blitSprite(graphics, CARTOGRAPHY_DUPLICATED_MAP_SPRITE, x, y + 16, CARTOGRAPHY_DUPLICATED_WIDTH, CARTOGRAPHY_PREVIEW_SIZE);
            this.renderCartographyMap(graphics, preview.mapId(), preview.mapData(), x + 3, y + 19, 0.34F);
            return;
        }

        this.blitSprite(graphics, CARTOGRAPHY_MAP_SPRITE, x, y, CARTOGRAPHY_PREVIEW_SIZE, CARTOGRAPHY_PREVIEW_SIZE);
        this.renderCartographyMap(graphics, preview.mapId(), preview.mapData(), x + 4, y + 4, 0.45F);
        if (preview.glassPane()) {
            this.blitSprite(graphics,
                CARTOGRAPHY_LOCKED_SPRITE,
                x + 51,
                y + 47,
                CARTOGRAPHY_LOCKED_WIDTH,
                CARTOGRAPHY_LOCKED_HEIGHT
            );
        }
    }

    private void renderCartographyMap(GuiGraphicsExtractor graphics, @Nullable MapId mapId, @Nullable MapItemSavedData mapData, int x, int y, float scale) {
        if (mapId == null || mapData == null || this.minecraft == null) {
            return;
        }

        graphics.fill(x, y, x + Math.round(128 * scale), y + Math.round(128 * scale), this.uiColor(0x44202020));
    }

    private @Nullable SlotHit cartographySlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = cartographyContentX(window);
        int contentY = cartographyContentY(window);
        int[] containerSlots = {CARTOGRAPHY_MAP_SLOT, CARTOGRAPHY_ADDITIONAL_SLOT, CARTOGRAPHY_RESULT_SLOT};
        int[] slotXs = {
            contentX + CARTOGRAPHY_MAP_SLOT_X,
            contentX + CARTOGRAPHY_ADDITIONAL_SLOT_X,
            contentX + CARTOGRAPHY_RESULT_SLOT_X
        };
        int[] slotYs = {
            contentY + CARTOGRAPHY_MAP_SLOT_Y,
            contentY + CARTOGRAPHY_ADDITIONAL_SLOT_Y,
            contentY + CARTOGRAPHY_RESULT_SLOT_Y
        };

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private void renderSmithingWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        SmithingMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = smithingContentX(window);
        int contentY = smithingContentY(window);
        SmithingWindowState state = window.smithingState();

        blitRegion(
            graphics,
            SMITHING_HAMMER_TEXTURE,
            contentX + SMITHING_HAMMER_X,
            contentY + SMITHING_HAMMER_Y,
            0,
            0,
            SMITHING_HAMMER_TEXTURE_WIDTH,
            SMITHING_HAMMER_TEXTURE_HEIGHT,
            SMITHING_HAMMER_TEXTURE_WIDTH,
            SMITHING_HAMMER_TEXTURE_HEIGHT,
            SMITHING_HAMMER_TEXTURE_WIDTH,
            SMITHING_HAMMER_TEXTURE_HEIGHT
        );
        graphics.text(this.font, Component.translatable("container.upgrade"), contentX + SMITHING_LABEL_X, contentY + SMITHING_LABEL_Y, this.uiColor(COLOR_WINDOW_TITLE), false);

        this.renderContainerSlotIfPresent(graphics, slots, SMITHING_TEMPLATE_SLOT, contentX + SMITHING_TEMPLATE_SLOT_X, contentY + SMITHING_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, SMITHING_BASE_SLOT, contentX + SMITHING_BASE_SLOT_X, contentY + SMITHING_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, SMITHING_ADDITION_SLOT, contentX + SMITHING_ADDITION_SLOT_X, contentY + SMITHING_SLOT_Y, mouseX, mouseY);
        state.renderSlotIcons(menu, graphics, this.minecraft.getTimer().getGameTimeDeltaPartialTick(false), contentX, contentY);
        this.renderSmithingArrow(graphics, contentX + SMITHING_ARROW_X, contentY + SMITHING_ARROW_Y);
        this.renderContainerSlotIfPresent(graphics, slots, SMITHING_RESULT_SLOT, contentX + SMITHING_RESULT_SLOT_X, contentY + SMITHING_SLOT_Y, mouseX, mouseY);
        this.renderSmithingPreview(graphics, state, menu, contentX, contentY);
    }

    private void renderSmithingArrow(GuiGraphicsExtractor graphics, int x, int y) {
        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            x,
            y,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );
    }

    private void renderSmithingPreview(GuiGraphicsExtractor graphics, SmithingWindowState state, SmithingMenu menu, int contentX, int contentY) {
        ItemStack result = menu.getSlot(SMITHING_RESULT_SLOT).getItem();
        state.updateArmorStandPreview(this.minecraft, result);
        ArmorStand armorStand = state.armorStandPreview(this.minecraft);
        if (armorStand == null) {
            renderItemStack(graphics, result, contentX + SMITHING_PREVIEW_LEFT + 16, contentY + SMITHING_PREVIEW_TOP + 24);
            return;
        }

        InventoryScreen.renderEntityInInventory(
            graphics.unwrap(),
            (float) (contentX + SMITHING_ARMOR_STAND_X),
            (float) (contentY + SMITHING_ARMOR_STAND_Y),
            SMITHING_ARMOR_STAND_SCALE,
            SMITHING_ARMOR_STAND_TRANSLATION,
            SMITHING_ARMOR_STAND_ANGLE,
            null,
            armorStand
        );
    }

    private @Nullable SlotHit smithingSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = smithingContentX(window);
        int contentY = smithingContentY(window);
        int[] containerSlots = {SMITHING_TEMPLATE_SLOT, SMITHING_BASE_SLOT, SMITHING_ADDITION_SLOT, SMITHING_RESULT_SLOT};
        int[] slotXs = {
            contentX + SMITHING_TEMPLATE_SLOT_X,
            contentX + SMITHING_BASE_SLOT_X,
            contentX + SMITHING_ADDITION_SLOT_X,
            contentX + SMITHING_RESULT_SLOT_X
        };
        int[] slotYs = {
            contentY + SMITHING_SLOT_Y,
            contentY + SMITHING_SLOT_Y,
            contentY + SMITHING_SLOT_Y,
            contentY + SMITHING_SLOT_Y
        };

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private void renderGrindstoneWindow(GuiGraphicsExtractor graphics, InventoryWindow window, List<Slot> slots, int mouseX, int mouseY) {
        int contentX = grindstoneContentX(window);
        int contentY = grindstoneContentY(window);
        blitRegion(
            graphics,
            GRINDSTONE_TEXTURE,
            contentX + GRINDSTONE_SPRITE_X,
            contentY + GRINDSTONE_SPRITE_Y,
            0,
            0,
            GRINDSTONE_TEXTURE_WIDTH,
            GRINDSTONE_TEXTURE_HEIGHT,
            GRINDSTONE_TEXTURE_WIDTH,
            GRINDSTONE_TEXTURE_HEIGHT,
            GRINDSTONE_TEXTURE_WIDTH,
            GRINDSTONE_TEXTURE_HEIGHT
        );
        this.renderContainerSlotIfPresent(graphics, slots, GRINDSTONE_INPUT_SLOT, contentX + GRINDSTONE_INPUT_SLOT_X, contentY + GRINDSTONE_INPUT_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, GRINDSTONE_ADDITIONAL_SLOT, contentX + GRINDSTONE_ADDITIONAL_SLOT_X, contentY + GRINDSTONE_ADDITIONAL_SLOT_Y, mouseX, mouseY);
        this.renderSmithingArrow(graphics, contentX + GRINDSTONE_ARROW_X, contentY + GRINDSTONE_ARROW_Y);
        this.renderContainerSlotIfPresent(graphics, slots, GRINDSTONE_RESULT_SLOT, contentX + GRINDSTONE_RESULT_SLOT_X, contentY + GRINDSTONE_RESULT_SLOT_Y, mouseX, mouseY);
    }

    private @Nullable SlotHit grindstoneSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = grindstoneContentX(window);
        int contentY = grindstoneContentY(window);
        int[] containerSlots = {GRINDSTONE_INPUT_SLOT, GRINDSTONE_ADDITIONAL_SLOT, GRINDSTONE_RESULT_SLOT};
        int[] slotXs = {
            contentX + GRINDSTONE_INPUT_SLOT_X,
            contentX + GRINDSTONE_ADDITIONAL_SLOT_X,
            contentX + GRINDSTONE_RESULT_SLOT_X
        };
        int[] slotYs = {
            contentY + GRINDSTONE_INPUT_SLOT_Y,
            contentY + GRINDSTONE_ADDITIONAL_SLOT_Y,
            contentY + GRINDSTONE_RESULT_SLOT_Y
        };

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private void renderStonecutterWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        StonecutterMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = stonecutterContentX(window);
        int contentY = stonecutterContentY(window);
        this.clampStonecutterState(window, menu);

        this.renderContainerSlotIfPresent(graphics, slots, STONECUTTER_INPUT_SLOT, contentX + STONECUTTER_INPUT_SLOT_X, contentY + STONECUTTER_INPUT_SLOT_Y, mouseX, mouseY);
        blitRegion(
            graphics,
            STONECUTTER_CONTAINER_TEXTURE,
            contentX + STONECUTTER_PANEL_X,
            contentY + STONECUTTER_PANEL_Y,
            0,
            0,
            STONECUTTER_CONTAINER_TEXTURE_WIDTH,
            STONECUTTER_CONTAINER_TEXTURE_HEIGHT,
            STONECUTTER_CONTAINER_TEXTURE_WIDTH,
            STONECUTTER_CONTAINER_TEXTURE_HEIGHT,
            STONECUTTER_CONTAINER_TEXTURE_WIDTH,
            STONECUTTER_CONTAINER_TEXTURE_HEIGHT
        );
        this.renderStonecutterRecipes(graphics, window, menu, contentX, contentY, mouseX, mouseY);
        this.renderStonecutterScrollbar(graphics, window, menu, contentX, contentY);
        this.renderLargeContainerSlotIfPresent(graphics, slots, STONECUTTER_RESULT_SLOT, contentX + STONECUTTER_RESULT_SLOT_X, contentY + STONECUTTER_RESULT_SLOT_Y, mouseX, mouseY);
    }

    private void renderStonecutterRecipes(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        StonecutterMenu menu,
        int contentX,
        int contentY,
        int mouseX,
        int mouseY
    ) {
        int recipeCount = menu.getNumRecipes();
        int selectedRecipe = menu.getSelectedRecipeIndex();
        int firstRecipe = window.stonecutterScroll * STONECUTTER_RECIPE_COLUMNS;
        int lastRecipe = Math.min(recipeCount, firstRecipe + STONECUTTER_VISIBLE_RECIPES);
        for (int recipeIndex = firstRecipe; recipeIndex < lastRecipe; recipeIndex++) {
            int visibleIndex = recipeIndex - firstRecipe;
            int x = contentX + STONECUTTER_RECIPE_GRID_X + visibleIndex % STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_BUTTON_WIDTH;
            int y = contentY + STONECUTTER_RECIPE_GRID_Y + visibleIndex / STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_BUTTON_HEIGHT;
            ResourceLocation sprite = recipeIndex == selectedRecipe
                ? STONECUTTER_RECIPE_SELECTED_SPRITE
                : contains(mouseX, mouseY, x, y, STONECUTTER_RECIPE_BUTTON_WIDTH, STONECUTTER_RECIPE_BUTTON_HEIGHT)
                    ? STONECUTTER_RECIPE_HIGHLIGHTED_SPRITE
                    : STONECUTTER_RECIPE_SPRITE;
            this.blitSprite(graphics, sprite, x, y, STONECUTTER_RECIPE_BUTTON_WIDTH, STONECUTTER_RECIPE_BUTTON_HEIGHT);

            ItemStack result = this.stonecutterRecipeStack(menu, recipeIndex);
            if (!result.isEmpty()) {
                this.renderItemStack(graphics, result, x, y + 1);
            }
        }
    }

    private void renderStonecutterScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, StonecutterMenu menu, int contentX, int contentY) {
        int maxScroll = stonecutterMaxScroll(menu);
        ResourceLocation sprite = maxScroll > 0 ? STONECUTTER_SCROLLER_SPRITE : STONECUTTER_SCROLLER_DISABLED_SPRITE;
        int thumbOffset = maxScroll <= 0 ? 0 : Math.round(STONECUTTER_SCROLLBAR_TRAVEL * (window.stonecutterScroll / (float) maxScroll));
        this.blitSprite(graphics,
            sprite,
            contentX + STONECUTTER_SCROLLBAR_X,
            contentY + STONECUTTER_SCROLLBAR_Y + thumbOffset,
            STONECUTTER_SCROLLBAR_WIDTH,
            STONECUTTER_SCROLLBAR_HEIGHT
        );
    }

    private @Nullable SlotHit stonecutterSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = stonecutterContentX(window);
        int contentY = stonecutterContentY(window);
        int inputX = contentX + STONECUTTER_INPUT_SLOT_X;
        int inputY = contentY + STONECUTTER_INPUT_SLOT_Y;
        if (contains(mouseX, mouseY, inputX - 1, inputY - 1, SLOT_SIZE, SLOT_SIZE)) {
            Slot slot = containerSlot(slots, STONECUTTER_INPUT_SLOT);
            if (slot != null) {
                return SlotHit.resolve(slot, inputX, inputY, menu, window.sessionId());
            }
        }

        int resultX = contentX + STONECUTTER_RESULT_SLOT_X + LARGE_SLOT_ITEM_OFFSET;
        int resultY = contentY + STONECUTTER_RESULT_SLOT_Y + LARGE_SLOT_ITEM_OFFSET;
        if (contains(mouseX, mouseY, resultX - 1, resultY - 1, SLOT_SIZE, SLOT_SIZE)) {
            Slot slot = containerSlot(slots, STONECUTTER_RESULT_SLOT);
            if (slot != null) {
                return SlotHit.resolve(slot, resultX, resultY, menu, window.sessionId());
            }
        }

        return null;
    }

    private int stonecutterRecipeAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!(window.containerMenu() instanceof StonecutterMenu stonecutterMenu) || !this.stonecutterRecipeGridContains(window, mouseX, mouseY)) {
            return -1;
        }

        this.clampStonecutterState(window, stonecutterMenu);
        int contentX = stonecutterContentX(window);
        int contentY = stonecutterContentY(window);
        int relativeX = (int) mouseX - contentX - STONECUTTER_RECIPE_GRID_X;
        int relativeY = (int) mouseY - contentY - STONECUTTER_RECIPE_GRID_Y;
        int column = relativeX / STONECUTTER_RECIPE_BUTTON_WIDTH;
        int row = relativeY / STONECUTTER_RECIPE_BUTTON_HEIGHT;
        int recipeIndex = window.stonecutterScroll * STONECUTTER_RECIPE_COLUMNS + row * STONECUTTER_RECIPE_COLUMNS + column;
        return recipeIndex >= 0 && recipeIndex < stonecutterMenu.getNumRecipes() ? recipeIndex : -1;
    }

    private boolean stonecutterRecipeGridContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            stonecutterContentX(window) + STONECUTTER_RECIPE_GRID_X,
            stonecutterContentY(window) + STONECUTTER_RECIPE_GRID_Y,
            STONECUTTER_RECIPE_COLUMNS * STONECUTTER_RECIPE_BUTTON_WIDTH,
            STONECUTTER_RECIPE_ROWS * STONECUTTER_RECIPE_BUTTON_HEIGHT
        );
    }

    private boolean stonecutterRecipePanelContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            stonecutterContentX(window) + STONECUTTER_PANEL_X,
            stonecutterContentY(window) + STONECUTTER_PANEL_Y,
            STONECUTTER_CONTAINER_TEXTURE_WIDTH,
            STONECUTTER_CONTAINER_TEXTURE_HEIGHT
        );
    }

    private void clampStonecutterState(InventoryWindow window, StonecutterMenu menu) {
        window.stonecutterScroll = clamp(window.stonecutterScroll, 0, stonecutterMaxScroll(menu));
    }

    private static int stonecutterMaxScroll(StonecutterMenu menu) {
        return Math.max(0, rowsForSlots(menu.getNumRecipes(), STONECUTTER_RECIPE_COLUMNS) - STONECUTTER_RECIPE_ROWS);
    }

    private ItemStack stonecutterRecipeStack(StonecutterMenu menu, int recipeIndex) {
        if (this.minecraft == null || this.minecraft.level == null || recipeIndex < 0 || recipeIndex >= menu.getNumRecipes()) {
            return ItemStack.EMPTY;
        }

        List<RecipeHolder<StonecutterRecipe>> recipes = menu.getRecipes();
        if (recipeIndex >= recipes.size()) {
            return ItemStack.EMPTY;
        }

        return recipes.get(recipeIndex).value().getResultItem(this.minecraft.level.registryAccess()).copy();
    }

    private void renderLoomWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        LoomMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = loomContentX(window);
        int contentY = loomContentY(window);
        this.clampLoomState(window, menu);

        blitRegion(
            graphics,
            LOOM_INPUTS_TEXTURE,
            contentX + LOOM_INPUTS_X,
            contentY + LOOM_INPUTS_Y,
            0,
            0,
            LOOM_INPUTS_TEXTURE_WIDTH,
            LOOM_INPUTS_TEXTURE_HEIGHT,
            LOOM_INPUTS_TEXTURE_WIDTH,
            LOOM_INPUTS_TEXTURE_HEIGHT,
            LOOM_INPUTS_TEXTURE_WIDTH,
            LOOM_INPUTS_TEXTURE_HEIGHT
        );
        this.renderLoomSlotIfPresent(graphics, slots, LOOM_BANNER_SLOT, contentX + LOOM_BANNER_SLOT_X, contentY + LOOM_BANNER_SLOT_Y, LOOM_BANNER_SLOT_SPRITE, mouseX, mouseY);
        this.renderLoomSlotIfPresent(graphics, slots, LOOM_DYE_SLOT, contentX + LOOM_DYE_SLOT_X, contentY + LOOM_DYE_SLOT_Y, LOOM_DYE_SLOT_SPRITE, mouseX, mouseY);
        this.renderLoomSlotIfPresent(graphics, slots, LOOM_PATTERN_SLOT, contentX + LOOM_PATTERN_SLOT_X, contentY + LOOM_PATTERN_SLOT_Y, LOOM_PATTERN_SLOT_SPRITE, mouseX, mouseY);

        blitRegion(
            graphics,
            LOOM_OPTIONS_TEXTURE,
            contentX + LOOM_OPTIONS_X,
            contentY + LOOM_OPTIONS_Y,
            0,
            0,
            LOOM_OPTIONS_TEXTURE_WIDTH,
            LOOM_OPTIONS_TEXTURE_HEIGHT,
            LOOM_OPTIONS_TEXTURE_WIDTH,
            LOOM_OPTIONS_TEXTURE_HEIGHT,
            LOOM_OPTIONS_TEXTURE_WIDTH,
            LOOM_OPTIONS_TEXTURE_HEIGHT
        );
        this.renderLoomPatterns(graphics, window, menu, contentX, contentY, mouseX, mouseY);
        this.renderLoomScrollbar(graphics, window, menu, contentX, contentY);

        this.renderLoomPreview(graphics, menu, contentX, contentY);
        this.renderLargeContainerSlotIfPresent(graphics, slots, LOOM_RESULT_SLOT, contentX + LOOM_RESULT_SLOT_X, contentY + LOOM_RESULT_SLOT_Y, mouseX, mouseY);
        if (this.loomHasMaxPatterns(menu)) {
            this.blitSprite(graphics,
                LOOM_ERROR_SPRITE,
                contentX + LOOM_RESULT_SLOT_X + LARGE_SLOT_ITEM_OFFSET - 5,
                contentY + LOOM_RESULT_SLOT_Y + LARGE_SLOT_ITEM_OFFSET - 5,
                26,
                26
            );
        }
    }

    private void renderLoomSlotIfPresent(
        GuiGraphicsExtractor graphics,
        List<Slot> slots,
        int containerSlot,
        int x,
        int y,
        ResourceLocation emptySprite,
        int mouseX,
        int mouseY
    ) {
        Slot slot = containerSlot(slots, containerSlot);
        if (slot == null) {
            return;
        }

        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        renderSlotBackground(graphics, x, y);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), x, y, slot.index);
        } else {
            this.blitSprite(graphics, emptySprite, x, y, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE);
        }
        if (this.searchOverlay != null) this.tintSearchSlot(graphics, slot.getItem(), x, y);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private void renderLoomPatterns(GuiGraphicsExtractor graphics, InventoryWindow window, LoomMenu menu, int contentX, int contentY, int mouseX, int mouseY) {
        if (!this.shouldDisplayLoomPatterns(menu)) {
            return;
        }

        List<Holder<BannerPattern>> patterns = menu.getSelectablePatterns();
        int selectedPattern = menu.getSelectedBannerPatternIndex();
        int firstPattern = window.loomScroll * LOOM_PATTERN_COLUMNS;
        int lastPattern = Math.min(patterns.size(), firstPattern + LOOM_VISIBLE_PATTERNS);
        for (int patternIndex = firstPattern; patternIndex < lastPattern; patternIndex++) {
            int visibleIndex = patternIndex - firstPattern;
            int x = contentX + LOOM_PATTERN_GRID_X + visibleIndex % LOOM_PATTERN_COLUMNS * LOOM_PATTERN_BUTTON_SIZE;
            int y = contentY + LOOM_PATTERN_GRID_Y + visibleIndex / LOOM_PATTERN_COLUMNS * LOOM_PATTERN_BUTTON_SIZE;
            boolean hovered = contains(mouseX, mouseY, x, y, LOOM_PATTERN_BUTTON_SIZE, LOOM_PATTERN_BUTTON_SIZE);
            ResourceLocation sprite = patternIndex == selectedPattern
                ? LOOM_PATTERN_SELECTED_SPRITE
                : hovered ? LOOM_PATTERN_HIGHLIGHTED_SPRITE : LOOM_PATTERN_SPRITE;
            this.blitSprite(graphics, sprite, x, y, LOOM_PATTERN_BUTTON_SIZE, LOOM_PATTERN_BUTTON_SIZE);
            this.renderLoomPatternIcon(graphics, patterns.get(patternIndex), x, y);
        }
    }

    private void renderLoomPatternIcon(GuiGraphicsExtractor graphics, Holder<BannerPattern> pattern, int x, int y) {
        TextureAtlasSprite sprite = graphics.getSprite(Sheets.getBannerMaterial(pattern));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 4.0F, y + 2.0F);
        float u0 = sprite.getU0();
        float u1 = u0 + (sprite.getU1() - sprite.getU0()) * 21.0F / 64.0F;
        float vDelta = sprite.getV1() - sprite.getV0();
        float v0 = sprite.getV0() + vDelta / 64.0F;
        float v1 = v0 + vDelta * 40.0F / 64.0F;
        graphics.fill(0, 0, 5, 10, DyeColor.GRAY.getTextureDiffuseColor());
        graphics.blit(sprite.atlasLocation(), 0, 0, 5, 10, u0, u1, v0, v1);
        graphics.pose().popMatrix();
    }

    private void renderLoomScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, LoomMenu menu, int contentX, int contentY) {
        int maxScroll = loomMaxScroll(menu);
        ResourceLocation sprite = maxScroll > 0 ? LOOM_SCROLLER_SPRITE : LOOM_SCROLLER_DISABLED_SPRITE;
        int thumbOffset = maxScroll <= 0 ? 0 : Math.round(LOOM_SCROLLBAR_TRAVEL * (window.loomScroll / (float) maxScroll));
        this.blitSprite(graphics,
            sprite,
            contentX + LOOM_SCROLLBAR_X,
            contentY + LOOM_SCROLLBAR_Y + thumbOffset,
            LOOM_SCROLLBAR_WIDTH,
            LOOM_SCROLLBAR_HEIGHT
        );
    }

    private void renderLoomPreview(GuiGraphicsExtractor graphics, LoomMenu menu, int contentX, int contentY) {
        int x = contentX + LOOM_PREVIEW_X;
        int y = contentY + LOOM_PREVIEW_Y;
        blitRegion(
            graphics,
            LOOM_PREVIEW_TEXTURE,
            x,
            y,
            0,
            0,
            LOOM_PREVIEW_TEXTURE_WIDTH,
            LOOM_PREVIEW_TEXTURE_HEIGHT,
            LOOM_PREVIEW_TEXTURE_WIDTH,
            LOOM_PREVIEW_TEXTURE_HEIGHT,
            LOOM_PREVIEW_TEXTURE_WIDTH,
            LOOM_PREVIEW_TEXTURE_HEIGHT
        );

        Slot resultSlot = containerSlot(menu.slots, LOOM_RESULT_SLOT);
        ItemStack result = resultSlot == null ? ItemStack.EMPTY : resultSlot.getItem();
        if (!result.isEmpty() && !this.loomHasMaxPatterns(menu) && result.getItem() instanceof BannerItem bannerItem) {
            BannerPatternLayers patterns = result.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
            graphics.bannerPattern(this.loomBannerFlagModel(), bannerItem.getColor(), patterns, x, y, x + LOOM_PREVIEW_TEXTURE_WIDTH, y + LOOM_PREVIEW_TEXTURE_HEIGHT);
        }
    }

    private @Nullable SlotHit loomSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = loomContentX(window);
        int contentY = loomContentY(window);
        int[] containerSlots = {LOOM_BANNER_SLOT, LOOM_DYE_SLOT, LOOM_PATTERN_SLOT};
        int[] slotXs = {
            contentX + LOOM_BANNER_SLOT_X,
            contentX + LOOM_DYE_SLOT_X,
            contentX + LOOM_PATTERN_SLOT_X
        };
        int[] slotYs = {
            contentY + LOOM_BANNER_SLOT_Y,
            contentY + LOOM_DYE_SLOT_Y,
            contentY + LOOM_PATTERN_SLOT_Y
        };

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        int resultX = contentX + LOOM_RESULT_SLOT_X + LARGE_SLOT_ITEM_OFFSET;
        int resultY = contentY + LOOM_RESULT_SLOT_Y + LARGE_SLOT_ITEM_OFFSET;
        if (contains(mouseX, mouseY, resultX - 1, resultY - 1, SLOT_SIZE, SLOT_SIZE)) {
            Slot slot = containerSlot(slots, LOOM_RESULT_SLOT);
            if (slot != null) {
                return SlotHit.resolve(slot, resultX, resultY, menu, window.sessionId());
            }
        }

        return null;
    }

    private int loomPatternAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!(window.containerMenu() instanceof LoomMenu loomMenu) || !this.shouldDisplayLoomPatterns(loomMenu) || !this.loomPatternGridContains(window, mouseX, mouseY)) {
            return -1;
        }

        this.clampLoomState(window, loomMenu);
        int contentX = loomContentX(window);
        int contentY = loomContentY(window);
        int relativeX = (int) mouseX - contentX - LOOM_PATTERN_GRID_X;
        int relativeY = (int) mouseY - contentY - LOOM_PATTERN_GRID_Y;
        int column = relativeX / LOOM_PATTERN_BUTTON_SIZE;
        int row = relativeY / LOOM_PATTERN_BUTTON_SIZE;
        int patternIndex = window.loomScroll * LOOM_PATTERN_COLUMNS + row * LOOM_PATTERN_COLUMNS + column;
        return patternIndex >= 0 && patternIndex < loomMenu.getSelectablePatterns().size() ? patternIndex : -1;
    }

    private boolean loomPatternGridContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            loomContentX(window) + LOOM_PATTERN_GRID_X,
            loomContentY(window) + LOOM_PATTERN_GRID_Y,
            LOOM_PATTERN_COLUMNS * LOOM_PATTERN_BUTTON_SIZE,
            LOOM_PATTERN_ROWS * LOOM_PATTERN_BUTTON_SIZE
        );
    }

    private boolean loomPatternPanelContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            loomContentX(window) + LOOM_OPTIONS_X,
            loomContentY(window) + LOOM_OPTIONS_Y,
            LOOM_OPTIONS_TEXTURE_WIDTH,
            LOOM_OPTIONS_TEXTURE_HEIGHT
        );
    }

    private void clampLoomState(InventoryWindow window, LoomMenu menu) {
        window.loomScroll = clamp(window.loomScroll, 0, loomMaxScroll(menu));
    }

    private boolean shouldDisplayLoomPatterns(LoomMenu menu) {
        return !menu.getBannerSlot().getItem().isEmpty()
            && !menu.getDyeSlot().getItem().isEmpty()
            && !this.loomHasMaxPatterns(menu)
            && !menu.getSelectablePatterns().isEmpty();
    }

    private boolean loomHasMaxPatterns(LoomMenu menu) {
        ItemStack banner = menu.getBannerSlot().getItem();
        if (banner.isEmpty()) {
            return false;
        }

        return banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size() >= 6;
    }

    private static int loomMaxScroll(LoomMenu menu) {
        return Math.max(0, rowsForSlots(menu.getSelectablePatterns().size(), LOOM_PATTERN_COLUMNS) - LOOM_PATTERN_ROWS);
    }

    private void renderEnchantmentWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        EnchantmentMenu menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = enchantmentContentX(window);
        int contentY = enchantmentContentY(window);

        this.renderEnchantmentSlotIfPresent(graphics, slots, ENCHANTMENT_ITEM_SLOT, contentX + ENCHANTMENT_ITEM_SLOT_X, contentY + ENCHANTMENT_ITEM_SLOT_Y, mouseX, mouseY);
        this.renderEnchantmentSlotIfPresent(graphics, slots, ENCHANTMENT_LAPIS_SLOT, contentX + ENCHANTMENT_LAPIS_SLOT_X, contentY + ENCHANTMENT_LAPIS_SLOT_Y, mouseX, mouseY);
        this.renderEnchantmentBook(graphics, window, contentX, contentY);

        EnchantmentNames.getInstance().initSeed(menu.getEnchantmentSeed());
        int lapisCount = menu.getGoldCount();
        for (int option = 0; option < 3; option++) {
            this.renderEnchantmentOption(graphics, menu, option, contentX, contentY, lapisCount, mouseX, mouseY);
        }
    }

    private void renderEnchantmentBook(GuiGraphicsExtractor graphics, InventoryWindow window, int contentX, int contentY) {
        BookModel bookModel = this.enchantmentBookModel();
        EnchantmentBookState state = window.enchantmentBookState();
        float partialTick = this.minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        int x0 = contentX + ENCHANTMENT_BOOK_X;
        int y0 = contentY + ENCHANTMENT_BOOK_Y;
        graphics.book(
            bookModel,
            ENCHANTING_BOOK_TEXTURE,
            40.0F,
            state.open(partialTick),
            state.flip(partialTick),
            x0,
            y0,
            x0 + ENCHANTMENT_BOOK_WIDTH,
            y0 + ENCHANTMENT_BOOK_HEIGHT
        );
    }

    private void renderEnchantmentOption(
        GuiGraphicsExtractor graphics,
        EnchantmentMenu menu,
        int option,
        int contentX,
        int contentY,
        int lapisCount,
        int mouseX,
        int mouseY
    ) {
        int x = contentX + ENCHANTMENT_BUTTON_X;
        int y = contentY + ENCHANTMENT_BUTTON_Y + ENCHANTMENT_BUTTON_HEIGHT * option;
        int cost = menu.costs[option];
        if (cost <= 0) {
            this.blitSprite(graphics, ENCHANTMENT_SLOT_DISABLED_SPRITE, x, y, ENCHANTMENT_BUTTON_WIDTH, ENCHANTMENT_BUTTON_HEIGHT);
            return;
        }

        String costText = Integer.toString(cost);
        int textWidth = 86 - this.font.width(costText);
        FormattedText randomName = EnchantmentNames.getInstance().getRandomName(this.font, textWidth);
        boolean selectable = this.canSelectEnchantment(menu, option);
        boolean hovered = contains(mouseX, mouseY, x, y, ENCHANTMENT_BUTTON_WIDTH, ENCHANTMENT_BUTTON_HEIGHT);
        int clueColor = -9937334;
        int costColor;
        if (!selectable) {
            this.blitSprite(graphics, ENCHANTMENT_SLOT_DISABLED_SPRITE, x, y, ENCHANTMENT_BUTTON_WIDTH, ENCHANTMENT_BUTTON_HEIGHT);
            this.blitSprite(graphics, ENCHANTMENT_LEVEL_DISABLED_SPRITES[option], x + 1, y + 1, 16, 16);
            graphics.textWithWordWrap(this.font, randomName, x + 20, y + 2, textWidth, this.uiColor(0xFF6E6855), false);
            costColor = -12550384;
        } else {
            this.blitSprite(graphics,
                hovered ? ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE : ENCHANTMENT_SLOT_SPRITE,
                x,
                y,
                ENCHANTMENT_BUTTON_WIDTH,
                ENCHANTMENT_BUTTON_HEIGHT
            );
            this.blitSprite(graphics, ENCHANTMENT_LEVEL_SPRITES[option], x + 1, y + 1, 16, 16);
            graphics.textWithWordWrap(this.font, randomName, x + 20, y + 2, textWidth, this.uiColor(hovered ? -128 : clueColor), false);
            costColor = -8323296;
        }

        graphics.text(this.font, costText, x + 20 + 86 - this.font.width(costText), y + 9, this.uiColor(costColor));
        if (hovered) {
            this.renderEnchantmentTooltip(graphics, menu, option, lapisCount, cost, mouseX, mouseY);
        }
    }

    private void renderEnchantmentTooltip(GuiGraphicsExtractor graphics, EnchantmentMenu menu, int option, int lapisCount, int cost, int mouseX, int mouseY) {
        if (this.minecraft.level == null || option < 0 || option >= menu.enchantClue.length || option >= menu.levelClue.length) {
            return;
        }

        int enchantmentId = menu.enchantClue[option];
        int enchantmentLevel = menu.levelClue[option];
        if (cost <= 0 || enchantmentLevel < 0) {
            return;
        }

        var enchantment = this.minecraft.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantmentId);
        if (enchantment.isEmpty()) {
            return;
        }

        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("container.enchant.clue", Enchantment.getFullname(enchantment.get(), enchantmentLevel)).withStyle(ChatFormatting.WHITE));
        LocalPlayer player = this.player();
        if (player != null && !player.hasInfiniteMaterials()) {
            int lapisCost = option + 1;
            tooltip.add(CommonComponents.EMPTY);
            if (player.experienceLevel < cost) {
                tooltip.add(Component.translatable("container.enchant.level.requirement", cost).withStyle(ChatFormatting.RED));
            } else {
                Component lapisText = lapisCost == 1
                    ? Component.translatable("container.enchant.lapis.one")
                    : Component.translatable("container.enchant.lapis.many", lapisCost);
                tooltip.add(lapisText.copy().withStyle(lapisCount >= lapisCost ? ChatFormatting.GRAY : ChatFormatting.RED));
                Component levelText = lapisCost == 1
                    ? Component.translatable("container.enchant.level.one")
                    : Component.translatable("container.enchant.level.many", lapisCost);
                tooltip.add(levelText.copy().withStyle(ChatFormatting.GRAY));
            }
        }

        graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
    }

    private void renderEnchantmentSlotIfPresent(GuiGraphicsExtractor graphics, List<Slot> slots, int containerSlot, int x, int y, int mouseX, int mouseY) {
        Slot slot = containerSlot(slots, containerSlot);
        if (slot != null) {
            this.renderSlot(graphics, slot, x, y, mouseX, mouseY);
        }
    }

    private @Nullable SlotHit enchantmentSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = enchantmentContentX(window);
        int contentY = enchantmentContentY(window);
        int[] containerSlots = {ENCHANTMENT_ITEM_SLOT, ENCHANTMENT_LAPIS_SLOT};
        int[] slotXs = {contentX + ENCHANTMENT_ITEM_SLOT_X, contentX + ENCHANTMENT_LAPIS_SLOT_X};
        int[] slotYs = {contentY + ENCHANTMENT_ITEM_SLOT_Y, contentY + ENCHANTMENT_LAPIS_SLOT_Y};

        for (int i = 0; i < containerSlots.length; i++) {
            if (!contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private int enchantmentButtonAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!(window.containerMenu() instanceof EnchantmentMenu)) {
            return -1;
        }

        int contentX = enchantmentContentX(window);
        int contentY = enchantmentContentY(window);
        int x = contentX + ENCHANTMENT_BUTTON_X;
        for (int option = 0; option < 3; option++) {
            int y = contentY + ENCHANTMENT_BUTTON_Y + ENCHANTMENT_BUTTON_HEIGHT * option;
            if (contains(mouseX, mouseY, x, y, ENCHANTMENT_BUTTON_WIDTH, ENCHANTMENT_BUTTON_HEIGHT)) {
                return option;
            }
        }

        return -1;
    }

    private void renderMerchantWindow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        List<Slot> slots,
        DesktopMerchantAccess menu,
        int mouseX,
        int mouseY
    ) {
        int contentX = merchantContentX(window);
        int contentY = merchantContentY(window);
        MerchantOffers offers = menu.desktopOffers();
        this.clampMerchantState(window, offers);

        Component caption = Component.translatable("merchant.trades");
        graphics.text(this.font, caption,
            contentX + MERCHANT_TRADE_LIST_X + (MERCHANT_TRADE_LIST_WIDTH - this.font.width(caption)) / 2,
            contentY + MERCHANT_DETAIL_LABEL_Y, this.uiColor(COLOR_WINDOW_TITLE), false);

        for (int row = 0; row < MERCHANT_VISIBLE_TRADES; row++) {
            int tradeIndex = window.merchantScroll + row;
            int rowX = contentX + MERCHANT_TRADE_LIST_X;
            int rowY = contentY + MERCHANT_TRADE_LIST_Y + row * MERCHANT_TRADE_ROW_HEIGHT;
            if (tradeIndex < offers.size()) {
                this.renderMerchantTradeRow(graphics, window, offers.get(tradeIndex), tradeIndex, rowX, rowY, mouseX, mouseY);
            } else {
                graphics.outline(rowX, rowY, MERCHANT_TRADE_LIST_WIDTH, MERCHANT_TRADE_ROW_HEIGHT - 1, this.uiColor(0x22000000));
            }
        }

        this.renderMerchantScrollbar(graphics, window, offers, contentX, contentY);
        int detailX = contentX + MERCHANT_DETAIL_OFFSET_X;
        int detailY = contentY + MERCHANT_DETAIL_OFFSET_Y;
        this.renderMerchantDetailLabel(graphics, window, menu, detailX, detailY);
        this.renderContainerSlotIfPresent(graphics, slots, MERCHANT_PAYMENT_1_SLOT, detailX + MERCHANT_PAYMENT_1_X, detailY + MERCHANT_SLOT_Y, mouseX, mouseY);
        this.renderContainerSlotIfPresent(graphics, slots, MERCHANT_PAYMENT_2_SLOT, detailX + MERCHANT_PAYMENT_2_X, detailY + MERCHANT_SLOT_Y, mouseX, mouseY);

        MerchantOffer selectedOffer = window.merchantSelectedTrade >= 0 && window.merchantSelectedTrade < offers.size() ? offers.get(window.merchantSelectedTrade) : null;
        this.renderMerchantSlotArrow(graphics, detailX + MERCHANT_TRADE_ARROW_X, detailY + MERCHANT_TRADE_ARROW_Y, selectedOffer != null && selectedOffer.isOutOfStock());
        this.renderLargeContainerSlotIfPresent(graphics, slots, MERCHANT_RESULT_SLOT,
            detailX + MERCHANT_RESULT_X - LARGE_SLOT_ITEM_OFFSET,
            detailY + MERCHANT_SLOT_Y - LARGE_SLOT_ITEM_OFFSET, mouseX, mouseY);
        this.renderMerchantProgress(graphics, menu, selectedOffer, detailX, detailY);
    }

    private void renderMerchantSlotArrow(GuiGraphicsExtractor graphics, int x, int y, boolean outOfStock) {
        if (outOfStock) {
            this.blitSprite(graphics,
                MERCHANT_OUT_OF_STOCK_SPRITE,
                x - 3,
                y - 2,
                MERCHANT_OUT_OF_STOCK_WIDTH,
                MERCHANT_OUT_OF_STOCK_HEIGHT
            );
            return;
        }

        blitRegion(
            graphics,
            CONTAINER_WIDGETS_TEXTURE,
            x,
            y,
            WIDGET_ARROW_EMPTY_X,
            WIDGET_ARROW_EMPTY_Y,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            WIDGET_ARROW_WIDTH,
            WIDGET_ARROW_HEIGHT,
            CONTAINER_WIDGETS_TEXTURE_WIDTH,
            CONTAINER_WIDGETS_TEXTURE_HEIGHT
        );
    }

    private void renderMerchantDetailLabel(GuiGraphicsExtractor graphics, InventoryWindow window, DesktopMerchantAccess menu, int contentX, int contentY) {
        int traderLevel = clamp(menu.desktopLevel(), 1, VillagerData.MAX_VILLAGER_LEVEL);
        Component level = Component.translatable("merchant.level." + traderLevel);
        Component customHeading = menu.desktopHeading();
        String label = customHeading == null ? window.title.getString() + " - " + level.getString() : customHeading.getString();
        int labelMaxWidth = MERCHANT_CONTENT_WIDTH - MERCHANT_PROGRESS_X;
        label = this.truncatedTitle(label, labelMaxWidth);
        int x = contentX + MERCHANT_PROGRESS_X + Math.max(0, (labelMaxWidth - this.font.width(label)) / 2) - 3;
        graphics.text(this.font, label, x, contentY + MERCHANT_DETAIL_LABEL_Y, this.uiColor(customHeading == null ? COLOR_WINDOW_TITLE : menu.desktopHeadingColor()), false);
    }

    private void renderMerchantTradeRow(
        GuiGraphicsExtractor graphics,
        InventoryWindow window,
        MerchantOffer offer,
        int tradeIndex,
        int rowX,
        int rowY,
        int mouseX,
        int mouseY
    ) {
        boolean hovered = contains(mouseX, mouseY, rowX, rowY, MERCHANT_TRADE_LIST_WIDTH, MERCHANT_TRADE_ROW_HEIGHT);
        boolean selected = tradeIndex == window.merchantSelectedTrade;
        // The same nine-sliced native button used by vanilla's 88x20 offers.
        // Keep the selection outline and red X visible even for exhausted rows.
        this.blitSprite(graphics, ResourceLocation.withDefaultNamespace(selected || hovered ? "widget/button_highlighted" : "widget/button"), rowX, rowY, MERCHANT_TRADE_LIST_WIDTH, MERCHANT_TRADE_ROW_HEIGHT);
        if (selected) graphics.outline(rowX, rowY, MERCHANT_TRADE_LIST_WIDTH, MERCHANT_TRADE_ROW_HEIGHT, this.uiColor(0xFFFFFFFF));

        ItemStack costA = offer.getCostA();
        ItemStack baseCostA = offer.getBaseCostA();
        this.renderMerchantOfferItem(graphics, costA, rowX + 5, rowY + 1);
        if (!ItemStack.matches(costA, baseCostA) || costA.getCount() != baseCostA.getCount()) {
            this.blitSprite(graphics, MERCHANT_DISCOUNT_STRIKETHROUGH_SPRITE, rowX + 12, rowY + 13, 9, 2);
        }

        ItemStack costB = offer.getCostB();
        if (!costB.isEmpty()) {
            this.renderMerchantOfferItem(graphics, costB, rowX + 35, rowY + 1);
        }

        this.blitSprite(graphics,
            offer.isOutOfStock() ? MERCHANT_TRADE_ARROW_OUT_OF_STOCK_SPRITE : MERCHANT_TRADE_ARROW_SPRITE,
            rowX + 55,
            rowY + 4,
            MERCHANT_TRADE_ARROW_WIDTH,
            MERCHANT_TRADE_ARROW_HEIGHT
        );
        this.renderMerchantOfferItem(graphics, offer.getResult(), rowX + 68, rowY + 1);

    }

    private void renderMerchantOfferItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }

        graphics.fakeItem(stack, x, y);
        graphics.itemDecorations(this.font, stack, x, y);
    }

    private void renderMerchantScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, MerchantOffers offers, int contentX, int contentY) {
        int x = contentX + MERCHANT_TRADE_SCROLLBAR_X;
        int y = contentY + MERCHANT_TRADE_LIST_Y;
        int height = MERCHANT_VISIBLE_TRADES * MERCHANT_TRADE_ROW_HEIGHT - 1;
        int maxScroll = merchantMaxScroll(offers);
        graphics.fill(x + 1, y, x + MERCHANT_TRADE_SCROLLBAR_WIDTH - 1, y + height, this.uiColor(0x33111111));
        ResourceLocation sprite = maxScroll > 0 ? MERCHANT_SCROLLBAR_SPRITE : MERCHANT_SCROLLBAR_DISABLED_SPRITE;
        int thumbHeight = 27;
        int thumbY = y + (maxScroll <= 0 ? 0 : (height - thumbHeight) * window.merchantScroll / maxScroll);
        this.blitSprite(graphics, sprite, x, thumbY, MERCHANT_TRADE_SCROLLBAR_WIDTH, thumbHeight);
    }

    private void renderMerchantProgress(GuiGraphicsExtractor graphics, DesktopMerchantAccess menu, @Nullable MerchantOffer selectedOffer, int contentX, int contentY) {
        int traderLevel = menu.desktopLevel();
        if (!menu.desktopShowProgress() || !VillagerData.canLevelUp(traderLevel)) {
            return;
        }

        int x = contentX + MERCHANT_PROGRESS_X;
        int y = contentY + MERCHANT_PROGRESS_Y;
        int minXp = VillagerData.getMinXpPerLevel(traderLevel);
        int maxXp = VillagerData.getMaxXpPerLevel(traderLevel);
        int xpRange = Math.max(1, maxXp - minXp);
        this.blitSprite(graphics, ResourceLocation.withDefaultNamespace("container/villager/experience_bar_background"), x, y, MERCHANT_PROGRESS_WIDTH, MERCHANT_PROGRESS_HEIGHT);
        if (menu.desktopXp() < minXp) return;
        float pixelsPerXp = 100.0F / xpRange;
        int currentWidth = clamp(Mth.floor((menu.desktopXp() - minXp) * pixelsPerXp), 0, 100);
        this.blitSprite(graphics, ResourceLocation.withDefaultNamespace("container/villager/experience_bar_current"), MERCHANT_PROGRESS_WIDTH, MERCHANT_PROGRESS_HEIGHT, 0, 0, x, y, currentWidth + 1, MERCHANT_PROGRESS_HEIGHT);
        // Vanilla reports a prospective XP delta only when valid payment makes
        // an actual result available. Merely selecting an offer is not a preview.
        int previewXp = selectedOffer == null || selectedOffer.isOutOfStock() ? 0 : menu.desktopFutureXp();
        int previewWidth = clamp(Mth.floor(previewXp * pixelsPerXp), 0, 100 - currentWidth);
        if (previewWidth > 0) {
            this.blitSprite(graphics, ResourceLocation.withDefaultNamespace("container/villager/experience_bar_result"), MERCHANT_PROGRESS_WIDTH, 3, 0, 0, x + currentWidth + 1, y + 1, previewWidth, 3);
        }
    }

    private @Nullable SlotHit merchantSlotAt(InventoryWindow window, List<Slot> slots, AbstractContainerMenu menu, double mouseX, double mouseY) {
        int contentX = merchantContentX(window) + MERCHANT_DETAIL_OFFSET_X;
        int contentY = merchantContentY(window) + MERCHANT_DETAIL_OFFSET_Y;
        int[] containerSlots = {MERCHANT_PAYMENT_1_SLOT, MERCHANT_PAYMENT_2_SLOT, MERCHANT_RESULT_SLOT};
        int[] slotXs = {contentX + MERCHANT_PAYMENT_1_X, contentX + MERCHANT_PAYMENT_2_X, contentX + MERCHANT_RESULT_X};
        int[] slotYs = {contentY + MERCHANT_SLOT_Y, contentY + MERCHANT_SLOT_Y, contentY + MERCHANT_SLOT_Y};

        for (int i = 0; i < containerSlots.length; i++) {
            int inset = containerSlots[i] == MERCHANT_RESULT_SLOT ? LARGE_SLOT_ITEM_OFFSET : 1;
            int size = containerSlots[i] == MERCHANT_RESULT_SLOT ? LARGE_SLOT_TEXTURE_SIZE : SLOT_SIZE;
            if (!contains(mouseX, mouseY, slotXs[i] - inset, slotYs[i] - inset, size, size)) {
                continue;
            }

            Slot slot = containerSlot(slots, containerSlots[i]);
            if (slot != null) {
                return SlotHit.resolve(slot, slotXs[i], slotYs[i], menu, window.sessionId());
            }
        }

        return null;
    }

    private int merchantTradeAt(InventoryWindow window, double mouseX, double mouseY) {
        if (!(window.containerMenu() instanceof DesktopMerchantAccess merchantMenu) || !this.merchantTradeRowsContain(window, mouseX, mouseY)) {
            return -1;
        }

        MerchantOffers offers = merchantMenu.desktopOffers();
        this.clampMerchantState(window, offers);
        int contentY = merchantContentY(window);
        int row = ((int) mouseY - contentY - MERCHANT_TRADE_LIST_Y) / MERCHANT_TRADE_ROW_HEIGHT;
        int tradeIndex = window.merchantScroll + row;
        return tradeIndex >= 0 && tradeIndex < offers.size() ? tradeIndex : -1;
    }

    private @Nullable MerchantOfferItemHit merchantOfferItemAt(double mouseX, double mouseY) {
        for (int i = this.windows.size() - 1; i >= 0; i--) {
            InventoryWindow window = this.windows.get(i);
            if (!(window.containerMenu() instanceof DesktopMerchantAccess merchantMenu) || !this.merchantTradeRowsContain(window, mouseX, mouseY)) {
                continue;
            }

            MerchantOffers offers = merchantMenu.desktopOffers();
            this.clampMerchantState(window, offers);
            int contentX = merchantContentX(window);
            int contentY = merchantContentY(window);
            int row = ((int) mouseY - contentY - MERCHANT_TRADE_LIST_Y) / MERCHANT_TRADE_ROW_HEIGHT;
            int tradeIndex = window.merchantScroll + row;
            if (tradeIndex < 0 || tradeIndex >= offers.size()) {
                continue;
            }

            MerchantOffer offer = offers.get(tradeIndex);
            int rowX = contentX + MERCHANT_TRADE_LIST_X;
            int rowY = contentY + MERCHANT_TRADE_LIST_Y + row * MERCHANT_TRADE_ROW_HEIGHT;
            if (contains(mouseX, mouseY, rowX + 5, rowY + 1, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE)) {
                return new MerchantOfferItemHit(offer.getCostA());
            }
            if (!offer.getCostB().isEmpty() && contains(mouseX, mouseY, rowX + 35, rowY + 1, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE)) {
                return new MerchantOfferItemHit(offer.getCostB());
            }
            if (contains(mouseX, mouseY, rowX + 68, rowY + 1, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE)) {
                return new MerchantOfferItemHit(offer.getResult());
            }
        }

        return null;
    }

    private boolean merchantTradeRowsContain(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            merchantContentX(window) + MERCHANT_TRADE_LIST_X,
            merchantContentY(window) + MERCHANT_TRADE_LIST_Y,
            MERCHANT_TRADE_LIST_WIDTH,
            MERCHANT_VISIBLE_TRADES * MERCHANT_TRADE_ROW_HEIGHT
        );
    }

    private boolean merchantTradeListContains(InventoryWindow window, double mouseX, double mouseY) {
        return contains(
            mouseX,
            mouseY,
            merchantContentX(window) + MERCHANT_TRADE_LIST_X,
            merchantContentY(window) + MERCHANT_TRADE_LIST_Y,
            MERCHANT_TRADE_SCROLLBAR_X + MERCHANT_TRADE_SCROLLBAR_WIDTH - MERCHANT_TRADE_LIST_X,
            MERCHANT_VISIBLE_TRADES * MERCHANT_TRADE_ROW_HEIGHT
        );
    }

    private void clampMerchantState(InventoryWindow window, MerchantOffers offers) {
        int maxScroll = merchantMaxScroll(offers);
        window.merchantScroll = clamp(window.merchantScroll, 0, maxScroll);
        if (offers.isEmpty()) {
            window.merchantSelectedTrade = -1;
        } else if (window.merchantSelectedTrade < 0 || window.merchantSelectedTrade >= offers.size()) {
            window.merchantSelectedTrade = 0;
        }
    }

    private static int merchantMaxScroll(MerchantOffers offers) {
        return Math.max(0, offers.size() - MERCHANT_VISIBLE_TRADES);
    }

    private boolean canSelectEnchantment(EnchantmentMenu menu, int option) {
        if (option < 0 || option >= menu.costs.length || menu.costs[option] <= 0) {
            return false;
        }

        LocalPlayer player = this.player();
        if (player == null) {
            return false;
        }
        if (player.hasInfiniteMaterials()) {
            return true;
        }

        return menu.getGoldCount() >= option + 1 && player.experienceLevel >= menu.costs[option];
    }

    private BookModel enchantmentBookModel() {
        if (this.enchantmentBookModel == null) {
            this.enchantmentBookModel = new BookModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.BOOK));
        }

        return this.enchantmentBookModel;
    }

    private BannerFlagModel loomBannerFlagModel() {
        if (this.loomBannerFlagModel == null) {
            this.loomBannerFlagModel = new BannerFlagModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.BANNER));
        }

        return this.loomBannerFlagModel;
    }

    private static int enchantmentContentX(InventoryWindow window) {
        return window.x + ENCHANTMENT_CONTENT_MARGIN;
    }

    private static int enchantmentContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + ENCHANTMENT_CONTENT_MARGIN;
    }

    private static int merchantContentX(InventoryWindow window) {
        return window.x + MERCHANT_CONTENT_MARGIN;
    }

    private static int merchantContentY(InventoryWindow window) {
        // Use the existing vertical margins for the shared native heading line.
        // Four complete 20px rows still fit in the unchanged window height.
        return window.y + TOP_BAR_HEIGHT;
    }

    private static int smithingContentX(InventoryWindow window) {
        return window.x + SMITHING_CONTENT_MARGIN;
    }

    private static int smithingContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + SMITHING_CONTENT_MARGIN;
    }

    private static int grindstoneContentX(InventoryWindow window) {
        return window.x + GRINDSTONE_CONTENT_MARGIN;
    }

    private static int grindstoneContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + GRINDSTONE_CONTENT_MARGIN;
    }

    private static int stonecutterContentX(InventoryWindow window) {
        return window.x + STONECUTTER_CONTENT_MARGIN;
    }

    private static int stonecutterContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + STONECUTTER_CONTENT_MARGIN;
    }

    private static int loomContentX(InventoryWindow window) {
        return window.x + LOOM_CONTENT_MARGIN;
    }

    private static int loomContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + LOOM_CONTENT_MARGIN;
    }

    private static int furnaceContentX(InventoryWindow window) {
        return window.x + FURNACE_CONTENT_MARGIN;
    }

    private static int furnaceContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + FURNACE_CONTENT_MARGIN;
    }

    private static int craftingTableContentX(InventoryWindow window) {
        return window.x + CRAFTING_TABLE_CONTENT_MARGIN;
    }

    private static int craftingTableContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + CRAFTING_TABLE_CONTENT_MARGIN;
    }

    private static int anvilContentX(InventoryWindow window) {
        return window.x + ANVIL_CONTENT_MARGIN;
    }

    private static int anvilContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + ANVIL_CONTENT_MARGIN;
    }

    private static int crafterContentX(InventoryWindow window) {
        return window.x + CRAFTER_CONTENT_MARGIN;
    }

    private static int crafterContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + CRAFTER_CONTENT_MARGIN;
    }

    private static int beaconContentX(InventoryWindow window) {
        return window.x + BEACON_CONTENT_MARGIN;
    }

    private static int beaconContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + BEACON_CONTENT_MARGIN;
    }

    private static int brewingContentX(InventoryWindow window) {
        return window.x + BREWING_CONTENT_MARGIN;
    }

    private static int brewingContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + BREWING_CONTENT_MARGIN;
    }

    private static int cartographyContentX(InventoryWindow window) {
        return window.x + CARTOGRAPHY_CONTENT_MARGIN;
    }

    private static int cartographyContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + CARTOGRAPHY_CONTENT_MARGIN;
    }

    private static int characterContentX(InventoryWindow window) {
        return window.x + CHARACTER_CONTENT_MARGIN;
    }

    private static int characterContentY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + CHARACTER_CONTENT_MARGIN;
    }

    private void renderCompactSlots(GuiGraphicsExtractor graphics, InventoryWindow window, List<Slot> slots, SlotGridLayout layout, int mouseX, int mouseY) {
        int end = layout.end(window.scrollRow, slots.size());
        for (int i = layout.first(window.scrollRow); i < end; i++) {
            this.renderSlot(graphics, slots.get(i), window.contentX() + layout.x(i),
                window.contentY() + layout.y(i, window.scrollRow), mouseX, mouseY);
        }
    }

    private void renderIncreaseInventoryButton(GuiGraphicsExtractor graphics, InventoryWindow window, SlotGridLayout layout, int mouseX, int mouseY) {
        InventoryIncreaseButtonRect rect = this.increaseInventoryButtonRect(window, layout);
        if (rect == null) {
            return;
        }

        this.renderIncreaseInventoryButtonAt(graphics, rect, mouseX, mouseY);
    }

    private void renderIncreaseInventoryButtonAt(GuiGraphicsExtractor graphics, InventoryIncreaseButtonRect rect, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, rect.x() - 1, rect.y() - 1, SLOT_SIZE, SLOT_SIZE);
        int sourceX = hovered ? INCREASE_INVENTORY_BUTTON_FRAME_SIZE : 0;
        blitRegion(
            graphics,
            INCREASE_INVENTORY_BUTTON_TEXTURE,
            rect.x() - 1,
            rect.y() - 1,
            sourceX,
            0,
            INCREASE_INVENTORY_BUTTON_FRAME_SIZE,
            INCREASE_INVENTORY_BUTTON_FRAME_SIZE,
            INCREASE_INVENTORY_BUTTON_FRAME_SIZE,
            INCREASE_INVENTORY_BUTTON_FRAME_SIZE,
            INCREASE_INVENTORY_BUTTON_TEXTURE_WIDTH,
            INCREASE_INVENTORY_BUTTON_TEXTURE_HEIGHT
        );

        LocalPlayer player = this.player();
        if (player != null && player.experienceLevel < InventoryExpansion.costForNextSlot(player)) {
            graphics.fill(rect.x() - 1, rect.y() - 1, rect.x() - 1 + SLOT_SIZE, rect.y() - 1 + SLOT_SIZE, this.uiColor(0x66000000));
        }
    }

    private @Nullable InventoryIncreaseButtonRect increaseInventoryButtonRect(InventoryWindow window) {
        if (!SaltsInventoryConfig.get().expandableInventory) {
            return null;
        }

        if (window.kind == WindowKind.INVENTORY) {
            return this.increaseInventoryButtonRect(window, this.storageLayout(window, this.inventoryVirtualSlotCount()));
        }

        if (window.kind == WindowKind.CREATIVE) {
            return this.creativeIncreaseInventoryButtonRect(window);
        }

        return null;
    }

    private @Nullable InventoryIncreaseButtonRect increaseInventoryButtonRect(InventoryWindow window, SlotGridLayout layout) {
        if (window.kind != WindowKind.INVENTORY || !SaltsInventoryConfig.get().expandableInventory) {
            return null;
        }

        int buttonIndex = layout.slotCount() - 1;
        window.scrollRow = clamp(window.scrollRow, 0, layout.maxScrollRow());
        int firstVisibleSlot = window.scrollRow * layout.columns();
        int visibleIndex = buttonIndex - firstVisibleSlot;
        if (visibleIndex < 0 || visibleIndex >= layout.visibleRows() * layout.columns()) {
            return null;
        }

        int column = visibleIndex % layout.columns();
        int row = visibleIndex / layout.columns();
        return new InventoryIncreaseButtonRect(window.contentX() + column * SLOT_SIZE, window.contentY() + row * SLOT_SIZE);
    }

    private @Nullable InventoryIncreaseButtonRect creativeIncreaseInventoryButtonRect(InventoryWindow window) {
        if (window.kind != WindowKind.CREATIVE || !SaltsInventoryConfig.get().expandableInventory) {
            return null;
        }

        CreativeModeTab selectedTab = this.selectedCreativeTab(window);
        if (selectedTab == null || !this.isCreativeInventoryTab(selectedTab)) {
            return null;
        }

        int buttonIndex = this.mainInventorySlotCount();
        CreativeGridLayout layout = this.creativeInventoryGridLayout();
        window.creativeScrollRow = clamp(window.creativeScrollRow, 0, layout.maxScrollRow());
        int visibleIndex = buttonIndex - window.creativeScrollRow * CREATIVE_GRID_COLUMNS;
        if (visibleIndex < 0 || visibleIndex >= CREATIVE_GRID_COLUMNS * CREATIVE_GRID_ROWS) {
            return null;
        }

        int column = visibleIndex % CREATIVE_GRID_COLUMNS;
        int row = visibleIndex / CREATIVE_GRID_COLUMNS;
        return new InventoryIncreaseButtonRect(
            creativePanelX(window) + CREATIVE_GRID_X + column * SLOT_SIZE,
            creativePanelY(window) + CREATIVE_INVENTORY_GRID_Y + row * SLOT_SIZE
        );
    }

    private boolean increaseInventoryButtonContains(InventoryWindow window, double mouseX, double mouseY) {
        InventoryIncreaseButtonRect rect = this.increaseInventoryButtonRect(window);
        return rect != null && contains(mouseX, mouseY, rect.x() - 1, rect.y() - 1, SLOT_SIZE, SLOT_SIZE);
    }

    private void renderScrollbar(GuiGraphicsExtractor graphics, InventoryWindow window, SlotGridLayout layout) {
        if (!layout.scrollable()) {
            return;
        }

        int maxScroll = layout.maxScrollRow();
        int x = this.storageScrollbarX(window);
        int y = this.storageScrollbarY(window);
        int height = this.storageScrollbarHeight(layout);
        this.renderCreativeScrollbarBackground(graphics, x, y, height);
        ResourceLocation sprite = maxScroll > 0 ? CREATIVE_SCROLLER_SPRITE : CREATIVE_SCROLLER_DISABLED_SPRITE;
        int offset = maxScroll == 0 ? 0 : Math.round((float) window.scrollRow / (float) maxScroll * this.storageScrollbarTrackHeight(layout));
        this.blitSprite(graphics, sprite, x + SCROLLBAR_INSET, y + SCROLLBAR_INSET + offset, SCROLLBAR_THUMB_WIDTH, SCROLLBAR_THUMB_HEIGHT);
    }

    private boolean storageScrollbarContains(InventoryWindow window, double mouseX, double mouseY) {
        if (!this.isResizableStorageWindow(window)) {
            return false;
        }

        SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
        return layout.scrollable()
            && contains(mouseX, mouseY, this.storageScrollbarX(window), this.storageScrollbarY(window), SCROLLBAR_WIDTH, this.storageScrollbarHeight(layout));
    }

    private void updateStorageScrollFromMouse(InventoryWindow window, double mouseY) {
        if (!this.isResizableStorageWindow(window)) {
            return;
        }

        SlotGridLayout layout = this.storageLayout(window, this.storageSlotCount(window));
        if (!layout.scrollable()) {
            window.scrollRow = 0;
            return;
        }

        int trackTop = this.storageScrollbarY(window);
        double amount = (mouseY - trackTop - SCROLLBAR_INSET - SCROLLBAR_THUMB_HEIGHT / 2.0D) / Math.max(1.0D, this.storageScrollbarTrackHeight(layout));
        int oldScroll = window.scrollRow;
        window.scrollRow = clamp(Math.round((float) amount * layout.maxScrollRow()), 0, layout.maxScrollRow());
        if (oldScroll != window.scrollRow) {
            DesktopDebug.trace("client storage scrollbar drag desktop={} window={} old={} new={} max={}", this.desktopId, window.debugName(), oldScroll, window.scrollRow, layout.maxScrollRow());
        }
    }

    private int storageScrollbarX(InventoryWindow window) {
        return window.x + window.width - WINDOW_CONTENT_PADDING - SCROLLBAR_WIDTH - SCROLLBAR_RIGHT_INSET - 1;
    }

    private int storageScrollbarY(InventoryWindow window) {
        return window.contentY() - 1;
    }

    private int storageScrollbarHeight(SlotGridLayout layout) {
        return layout.visibleRows() * SLOT_SIZE;
    }

    private int storageScrollbarTrackHeight(SlotGridLayout layout) {
        return Math.max(1, this.storageScrollbarHeight(layout) - SCROLLBAR_INSET * 2 - SCROLLBAR_THUMB_HEIGHT);
    }

    private void renderResizeGrip(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        if (!this.canResizeWindow(window)) {
            return;
        }

        int color = window.resizeGripAt(mouseX, mouseY) ? 0xFF111111 : 0x99111111;
        int right = window.x + window.width - 4;
        int bottom = window.y + window.height - 4;
        for (int i = 0; i < 3; i++) {
            int offset = i * 3;
            graphics.fill(right - offset - 1, bottom - 1, right, bottom, color);
            graphics.fill(right - 1, bottom - offset - 1, right, bottom, color);
        }
    }

    private void renderCharacterWindow(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        com.salts_inventory_update.api.client.desktop.DesktopRenderContext<AbstractContainerMenu, Void> builtinContext = this.apiContext(window, graphics, mouseX, mouseY);
        for (var attachment : this.builtinAttachments(window)) if (attachment.replacesContent(builtinContext)) {
            attachment.renderContent(builtinContext);
            var guide = this.recipeBookButtonRect(window);
            if (guide != null) this.renderRecipeBookButton(graphics, window, guide.x(), guide.y(), mouseX, mouseY);
            this.renderCharacterEffects(graphics, window);
            return;
        }
        AbstractContainerMenu menu = this.playerMenu();
        int contentX = characterContentX(window);
        int contentY = characterContentY(window);
        int armorX = contentX + CHARACTER_ARMOR_X;
        int armorY = contentY + CHARACTER_ARMOR_Y;
        for (int i = 0; i < 4; i++) {
            int index = 5 + i;
            if (index < menu.slots.size()) {
                this.renderSlot(graphics, menu.slots.get(index), armorX, armorY + i * SLOT_SIZE, mouseX, mouseY);
            }
        }
        if (this.characterShowsOffhand(window)) {
            Slot offhand = offhandSlot(menu);
            if (offhand != null) {
                this.renderSlot(
                    graphics,
                    offhand,
                    contentX + CHARACTER_OFFHAND_X,
                    contentY + CHARACTER_OFFHAND_Y,
                    mouseX,
                    mouseY
                );
            }
        }

        int modelX0 = contentX + CHARACTER_MODEL_X;
        int modelY0 = contentY + CHARACTER_MODEL_Y;
        int modelX1 = modelX0 + CHARACTER_MODEL_WIDTH;
        int modelY1 = modelY0 + CHARACTER_MODEL_HEIGHT;
        renderOnePixelNineSlice(graphics, MODEL_DISPLAY_TEXTURE, modelX0, modelY0, CHARACTER_MODEL_WIDTH, CHARACTER_MODEL_HEIGHT);
        if (this.minecraft.player != null) {
            int modelMouseX = this.externallyPresented() && mouseX == Integer.MIN_VALUE ? (modelX0 + modelX1) / 2 : mouseX;
            int modelMouseY = this.externallyPresented() && mouseY == Integer.MIN_VALUE ? (modelY0 + modelY1) / 2 : mouseY;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics.unwrap(), modelX0 + 1, modelY0 + 1,
                modelX1 - 1, modelY1 - 1, CHARACTER_MODEL_SCALE, 0.0625F, modelMouseX, modelMouseY, this.minecraft.player);
        }

        this.renderCharacterCraftingSlots(graphics, window, mouseX, mouseY);
        this.renderCharacterEffects(graphics, window);
    }

    private void renderCharacterEffects(GuiGraphicsExtractor graphics, InventoryWindow window) {
        if (window.builtinAttachments.stream().anyMatch(DesktopBuiltinAttachment::isolatesContent)) return;
        if (this.characterEffectsPresentation && this.externallyPresented()) return;
        Player player = this.minecraft.player;
        if (player == null || player.getActiveEffects().isEmpty()) {
            return;
        }

        int x = Math.min(window.x + window.width + CHARACTER_EFFECT_GAP, Math.max(0, this.desktopWidth() - CHARACTER_EFFECT_WIDTH - 2));
        int y = Math.max(2, window.y + TOP_BAR_HEIGHT);
        int maxRows = Math.max(1, (this.desktopHeight() - y - 2) / CHARACTER_EFFECT_HEIGHT);
        Collection<MobEffectInstance> effectCollection = player.getActiveEffects();
        List<MobEffectInstance> effects = new ArrayList<>(effectCollection);
        effects.sort(null);
        int visibleEffectRows = effects.size() > maxRows ? Math.max(0, maxRows - 1) : maxRows;
        int rendered = 0;
        for (MobEffectInstance effect : effects) {
            if (rendered >= visibleEffectRows) {
                break;
            }
            int rowY = y + rendered * CHARACTER_EFFECT_HEIGHT;
            this.blitSprite(graphics, INVENTORY_EFFECT_BACKGROUND_SPRITE, x, rowY, CHARACTER_EFFECT_WIDTH, CHARACTER_EFFECT_HEIGHT);
            TextureAtlasSprite effectSprite = this.minecraft.getMobEffectTextures().get(effect.getEffect());
            this.blitSprite(graphics, effectSprite, x + CHARACTER_EFFECT_ICON_X, rowY + CHARACTER_EFFECT_ICON_Y, CHARACTER_EFFECT_ICON_SIZE, CHARACTER_EFFECT_ICON_SIZE);
            graphics.text(this.font, Component.translatable(effect.getDescriptionId()), x + CHARACTER_EFFECT_TEXT_X, rowY + CHARACTER_EFFECT_NAME_Y, this.uiColor(CHARACTER_EFFECT_NAME_COLOR), false);
            graphics.text(this.font, effectDurationText(effect), x + CHARACTER_EFFECT_TEXT_X, rowY + CHARACTER_EFFECT_DURATION_Y, this.uiColor(CHARACTER_EFFECT_DURATION_COLOR), false);
            rendered++;
        }

        if (rendered < effects.size()) {
            int rowY = y + rendered * CHARACTER_EFFECT_HEIGHT;
            this.blitSprite(graphics, INVENTORY_EFFECT_BACKGROUND_SPRITE, x, rowY, CHARACTER_EFFECT_WIDTH, CHARACTER_EFFECT_HEIGHT);
            graphics.text(this.font, "+" + (effects.size() - rendered) + " more", x + 8, rowY + 8, this.uiColor(CHARACTER_EFFECT_NAME_COLOR), false);
        }
    }

    private void renderCharacterCraftingSlots(GuiGraphicsExtractor graphics, InventoryWindow window, int mouseX, int mouseY) {
        AbstractContainerMenu menu = this.playerMenu();
        int contentX = characterContentX(window);
        int contentY = characterContentY(window);
        int craftX = contentX + CHARACTER_CRAFT_X;
        int craftY = contentY + CHARACTER_CRAFT_Y;
        this.renderSlotIfPresent(graphics, menu, 1, craftX, craftY, mouseX, mouseY);
        this.renderSlotIfPresent(graphics, menu, 2, craftX + SLOT_SIZE, craftY, mouseX, mouseY);
        this.renderSlotIfPresent(graphics, menu, 3, craftX, craftY + SLOT_SIZE, mouseX, mouseY);
        this.renderSlotIfPresent(graphics, menu, 4, craftX + SLOT_SIZE, craftY + SLOT_SIZE, mouseX, mouseY);
        blitRegion(
            graphics,
            CHARACTER_CRAFT_ARROW_TEXTURE,
            contentX + CHARACTER_CRAFT_ARROW_X,
            contentY + CHARACTER_CRAFT_ARROW_Y,
            0,
            0,
            CHARACTER_CRAFT_ARROW_SIZE,
            CHARACTER_CRAFT_ARROW_SIZE,
            CHARACTER_CRAFT_ARROW_SIZE,
            CHARACTER_CRAFT_ARROW_SIZE,
            CHARACTER_CRAFT_ARROW_SIZE,
            CHARACTER_CRAFT_ARROW_SIZE
        );
        this.renderSlotIfPresent(graphics, menu, 0, contentX + CHARACTER_CRAFT_RESULT_X, contentY + CHARACTER_CRAFT_RESULT_Y, mouseX, mouseY);
        var guide = this.recipeBookButtonRect(window);
        if (guide != null) this.renderRecipeBookButton(graphics, window, guide.x(), guide.y(), mouseX, mouseY);
    }

    private void renderRecipeBookButton(GuiGraphicsExtractor graphics, InventoryWindow window, int x, int y, int mouseX, int mouseY) {
        if (this.contextualRecipePresentation && this.externallyPresented()) return;
        boolean hovered = contains(mouseX, mouseY, x, y, RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT);
        RecipeBookComponent recipeBook = window.recipeBook;
        boolean active = recipeBook != null && recipeBook.isVisible();
        ResourceLocation sprite = RecipeBookComponent.RECIPE_BUTTON_SPRITES.get(true, hovered || active);
        this.blitSprite(graphics, sprite, x, y, RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT);
    }

    private static String effectDurationText(MobEffectInstance effect) {
        if (effect.isInfiniteDuration()) {
            return "**:**";
        }

        int seconds = Math.max(0, effect.getDuration() / 20);
        return seconds / 60 + ":" + String.format("%02d", seconds % 60);
    }

    private void renderSlotIfPresent(GuiGraphicsExtractor graphics, AbstractContainerMenu menu, int slotIndex, int x, int y, int mouseX, int mouseY) {
        if (slotIndex < menu.slots.size()) {
            this.renderSlot(graphics, menu.slots.get(slotIndex), x, y, mouseX, mouseY);
        }
    }

    private void renderSlot(GuiGraphicsExtractor graphics, Slot slot, int x, int y, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
        DragSlotPreview dragPreview = this.dragSlotPreview(slot);
        if (hovered) {
            DesktopDebug.detail(
                "client render slot desktop={} slotIndex={} containerSlot={} x={} y={} active={} fake={} highlightable={} stack={} dragPreview={}",
                this.desktopId,
                slot.index,
                slot.getContainerSlot(),
                x,
                y,
                slot.isActive(),
                slot.isFake(),
                slot.isHighlightable(),
                slot.getItem(),
                dragPreview == null ? "none" : dragPreview.stack()
            );
        }
        renderSlotBackground(graphics, x, y);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightBack(graphics, x, y);
        }
        if (dragPreview != null) {
            graphics.fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, COLOR_DRAG_PREVIEW);
            this.renderItemStack(graphics, dragPreview.stack(), x, y, slot.index, dragPreview.countText());
        } else if (slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), x, y, slot.index);
        } else if (slot.getNoItemIcon() != null) {
            this.blitSprite(graphics, slot.getNoItemIcon(), x, y, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE);
        }
        if (this.searchOverlay != null) this.tintSearchSlot(graphics, slot.getItem(), x, y);
        if (hovered && slot.isHighlightable()) {
            renderSlotHighlightFront(graphics, x, y);
        }
    }

    private void renderItemStack(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }

        graphics.item(stack, x, y);
        graphics.itemDecorations(this.font, stack, x, y);

    }

    private void renderItemStack(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed) {
        this.renderItemStack(graphics, stack, x, y, seed, null);
    }

    private void renderItemStack(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed, @Nullable String countText) {
        if (stack.isEmpty()) {
            return;
        }

        graphics.item(stack, x, y, seed);
        if (countText == null) {
            graphics.itemDecorations(this.font, stack, x, y);
        } else {
            graphics.itemDecorations(this.font, stack, x, y, countText);
        }

    }



    private void blitSprite(GuiGraphicsExtractor graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, currentGuiAlpha());
    }

    private void blitSprite(GuiGraphicsExtractor graphics, Pair<ResourceLocation, ResourceLocation> sprite, int x, int y, int width, int height) {
        Minecraft minecraft = this.minecraft == null ? Minecraft.getInstance() : this.minecraft;
        TextureAtlasSprite atlasSprite = minecraft.getTextureAtlas(sprite.getFirst()).apply(sprite.getSecond());
        this.blitSprite(graphics, atlasSprite, x, y, width, height);
    }

    private void blitSprite(GuiGraphicsExtractor graphics, TextureAtlasSprite sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);

    }

    private void blitSprite(
        GuiGraphicsExtractor graphics,
        ResourceLocation sprite,
        int sourceWidth,
        int sourceHeight,
        int sourceX,
        int sourceY,
        int x,
        int y,
        int width,
        int height
    ) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, sourceWidth, sourceHeight, sourceX, sourceY, x, y, width, height);

    }

    private void extractHoveredTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        InventoryWindow hoveredWindow = this.windowAt(mouseX, mouseY);
        boolean tooltipEligible = this.sharedCarried.isEmpty();
        for (InventoryWindow window : List.copyOf(this.windows)) {
            this.apiUpdateTooltipState(window, mouseX, mouseY, tooltipEligible && window == hoveredWindow);
        }

        if (this.extractWindowControlTooltip(graphics, mouseX, mouseY)) {
            return;
        }

        InventoryWindow recipeBookWindow = this.recipeBookWindowAt(mouseX, mouseY);
        if (recipeBookWindow != null && (hoveredWindow == null || hoveredWindow == recipeBookWindow) && this.sharedCarried.isEmpty()) {
            RecipeBookComponent recipeBook = this.visibleRecipeBook(recipeBookWindow);
            if (recipeBook != null) {
                recipeBook.renderTooltip(graphics.unwrap(), recipeBookWindow.recipeBookX, recipeBookWindow.recipeBookY, mouseX, mouseY);
                return;
            }
        }

        if (hoveredWindow != null
            && hoveredWindow.kind == WindowKind.RECIPE_BROWSER_VIEW
            && this.sharedCarried.isEmpty()
            && this.recipeBrowserViewContentContains(hoveredWindow, mouseX, mouseY)) {
            RecipeBrowserView view = hoveredWindow.recipeBrowserView;
            if (view != null) {
                try {
                    List<Component> tooltip = view.tooltipAt(mouseX, mouseY);
                    if (!tooltip.isEmpty()) {
                        graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                        return;
                    }
                } catch (RuntimeException | LinkageError exception) {
                    DesktopDebug.warn("client recipe browser view tooltip failed desktop={} window={} reason={}", this.desktopId, hoveredWindow.debugName(), exception.toString());
                }
            }
        }

        if (hoveredWindow != null
            && this.sharedCarried.isEmpty()
            && (hoveredWindow.kind == WindowKind.INVENTORY || hoveredWindow.kind == WindowKind.CREATIVE)
            && this.increaseInventoryButtonContains(hoveredWindow, mouseX, mouseY)) {
            LocalPlayer player = this.player();
            if (player != null) {
                int cost = InventoryExpansion.costForNextSlot(player);
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(Component.translatable("tooltip.salts_inventory_update.inventory_slot.add"));
                tooltip.add(Component.translatable("tooltip.salts_inventory_update.inventory_slot.cost", cost)
                    .withStyle(player.experienceLevel >= cost ? ChatFormatting.GRAY : ChatFormatting.RED));
                tooltip.add(Component.translatable("tooltip.salts_inventory_update.inventory_slot.have", player.experienceLevel).withStyle(ChatFormatting.GRAY));
                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                return;
            }
        }

        if (this.sharedCarried.isEmpty() && hoveredWindow != null && this.apiAppendTooltip(graphics, hoveredWindow, mouseX, mouseY)) {
            return;
        }

        JeiEntryHit jeiEntryHit = this.jeiEntryAt(mouseX, mouseY);
        if (jeiEntryHit != null && this.sharedCarried.isEmpty()) {
            try {
                List<Component> tooltip = this.jeiAccess().tooltip(jeiEntryHit.entry());
                if (!tooltip.isEmpty()) {
                    graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                    return;
                }
            } catch (RuntimeException exception) {
                DesktopDebug.warn("client JEI tooltip failed desktop={} reason={}", this.desktopId, exception.toString());
            }
        }

        SlotHit hit = this.slotAt(mouseX, mouseY);
        if (hit != null && hit.slot().hasItem() && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, hit.slot().getItem(), mouseX, mouseY);
            return;
        }

        MerchantOfferItemHit offerHit = this.merchantOfferItemAt(mouseX, mouseY);
        if (offerHit != null && !offerHit.stack().isEmpty() && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, offerHit.stack(), mouseX, mouseY);
            return;
        }

        CreativeItemHit creativeItemHit = this.creativeItemAt(mouseX, mouseY);
        if (creativeItemHit != null && !creativeItemHit.stack().isEmpty() && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, creativeItemHit.stack(), mouseX, mouseY);
            return;
        }

        CreativeTabHit creativeTabHit = this.creativeTabAt(mouseX, mouseY);
        if (creativeTabHit != null && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, creativeTabHit.tab().getDisplayName(), mouseX, mouseY);
            return;
        }

        JeiTabHit jeiTabHit = this.jeiTabAt(mouseX, mouseY);
        if (jeiTabHit != null && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, jeiTabHit.tab().title(), mouseX, mouseY);
            return;
        }

        InventoryWindow jeiWindow = hoveredWindow != null && hoveredWindow.kind == WindowKind.JEI ? hoveredWindow : null;
        if (jeiWindow != null && jeiWindow.jeiMode == RecipeBrowserMode.INGREDIENTS && this.sharedCarried.isEmpty()) {
            if (this.jeiDefaultTabButtonContains(jeiWindow, mouseX, mouseY)) {
                boolean selectedDefault = !jeiWindow.jeiDefaultTabUid.isEmpty() && jeiWindow.jeiDefaultTabUid.equals(jeiWindow.jeiSelectedTabUid);
                graphics.setTooltipForNextFrame(this.font, Component.literal(selectedDefault ? "Clear default recipe browser tab" : "Set as default recipe browser tab"), mouseX, mouseY);
                return;
            }
        }
        if (jeiWindow != null && jeiWindow.jeiMode != RecipeBrowserMode.INGREDIENTS && this.sharedCarried.isEmpty()) {
            JeiRecipeOptionButton optionButton = this.jeiRecipeOptionButtonAt(jeiWindow, mouseX, mouseY);
            if (optionButton != null) {
                boolean enabled = this.jeiAccess().isRecipeSortStageEnabled(optionButton.stage());
                graphics.setTooltipForNextFrame(this.font, Component.literal(optionButton.tooltip(enabled)), mouseX, mouseY);
                return;
            }
            RecipeBrowserCategoryHit categoryHit = this.jeiRecipeCategoryAt(jeiWindow, mouseX, mouseY);
            if (categoryHit != null) {
                graphics.setTooltipForNextFrame(this.font, categoryHit.category().title(), mouseX, mouseY);
                return;
            }
            JeiStationHit stationHit = this.jeiStationAt(jeiWindow, mouseX, mouseY);
            if (stationHit != null) {
                try {
                    List<Component> tooltip = this.jeiAccess().tooltip(stationHit.station());
                    if (!tooltip.isEmpty()) {
                        graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                        return;
                    }
                } catch (RuntimeException exception) {
                    DesktopDebug.warn("client JEI station tooltip failed desktop={} reason={}", this.desktopId, exception.toString());
                }
            }
            JeiRecipeButton button = this.jeiRecipeButtonAt(jeiWindow, mouseX, mouseY);
            if (button != null) {
                graphics.setTooltipForNextFrame(this.font, Component.literal(this.jeiRecipeButtonTooltip(button)), mouseX, mouseY);
                return;
            }
            JeiRecipeTransferButtonHit transferHit = this.jeiRecipeTransferButtonAt(jeiWindow, mouseX, mouseY);
            if (transferHit != null) {
                var nativeAction = transferHit.target().plan().nativeAction();
                if (nativeAction != null) {
                    graphics.setComponentTooltipForNextFrame(this.font, nativeAction.tooltip().get(), mouseX, mouseY);
                    return;
                }
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(Component.literal("Move items"));
                if (!transferHit.availability().craftable()) {
                    tooltip.add(Component.literal("Missing ingredients").withStyle(ChatFormatting.RED));
                }
                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                return;
            }
            JeiRecipeLayoutPlacement bookmarkedPlacement = this.jeiRecipeBookmarkButtonAt(jeiWindow, mouseX, mouseY);
            if (bookmarkedPlacement != null) {
                Component tooltip = Component.literal(this.jeiAccess().isRecipeBookmarked(bookmarkedPlacement.recipe()) ? "Remove from favorites" : "Add to favorites");
                graphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                return;
            }
            for (JeiRecipeLayoutPlacement placement : this.visibleJeiRecipePlacements(jeiWindow, this.selectedRecipeBrowserCategory(jeiWindow))) {
                if (!contains(mouseX, mouseY, placement.x(), placement.y(), Math.max(1, placement.recipe().width()), Math.max(1, placement.recipe().height()))) {
                    continue;
                }
                try {
                    if (this.jeiAccess().renderRecipeTooltip(graphics, placement.recipe(), placement.x(), placement.y(), mouseX, mouseY)) {
                        return;
                    }
                } catch (RuntimeException | LinkageError exception) {
                    DesktopDebug.warn("client recipe browser widget tooltip failed desktop={} window={} index={} reason={}", this.desktopId, jeiWindow.debugName(), placement.index(), exception.toString());
                }
                break;
            }
        }

        InventoryWindow window = this.windowAt(mouseX, mouseY);
        if (window != null && window.kind == WindowKind.CREATIVE && this.creativeDeleteSlotContains(window, mouseX, mouseY) && this.sharedCarried.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, CREATIVE_DELETE_TOOLTIP, mouseX, mouseY);
        }
    }

    private void renderDesktopHotbarAffordances(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        DesktopHudLayout layout = this.detachedHudLayout();
        for (DesktopHudSlot geometry : layout.slots()) {
            if (!geometry.visible()) continue;
            Slot slot = this.detachedHudSlot(geometry);
            var transform = geometry.transform();
            var pose = graphics.pose();
            pose.pushMatrix();
            try {
                pose.translate((float) transform.x(), (float) transform.y());
                pose.scale((float) transform.scale(), (float) transform.scale());
                boolean offhand = geometry.kind() != DesktopHudSlot.Kind.HOTBAR;
                if (offhand) this.blitSprite(graphics, HOTBAR_OFFHAND_LEFT_SPRITE, -3, -4, 29, 24);
                if (slot != null) this.renderHotbarOverlaySlot(graphics, slot, 0, 0,
                    geometry.contains(mouseX, mouseY), offhand);
            } finally { pose.popMatrix(); }
        }
    }

    private void renderHotbarOverlaySlot(GuiGraphicsExtractor graphics, Slot slot, int x, int y, boolean hovered, boolean renderExistingWhenIdle) {
        DragSlotPreview dragPreview = this.dragSlotPreview(slot);
        if (hovered) {
            graphics.fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, COLOR_HOTBAR_HOVER);
        }
        if (dragPreview != null) {
            graphics.fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, COLOR_DRAG_PREVIEW);
            this.renderItemStack(graphics, dragPreview.stack(), x, y, slot.index, dragPreview.countText());
        } else if ((hovered || renderExistingWhenIdle) && slot.hasItem()) {
            this.renderItemStack(graphics, slot.getItem(), x, y, slot.index);
        }
    }

    private void renderDebugOverlay(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!DesktopDebug.enabled()) {
            return;
        }

        InventoryWindow focusedWindow = this.focusedWindow();
        SlotHit hoveredSlot = this.slotAt(mouseX, mouseY);
        InventoryWindow hoveredWindow = this.windowAt(mouseX, mouseY);
        int x = 6;
        int y = 6;
        graphics.fill(x - 3, y - 3, x + 230, y + 64, 0xAA080B10);
        graphics.text(this.font, "Desktop " + this.desktopId + " active=" + (this.minecraft != null && this.minecraft.screen == this), x, y, 0xFFFFD166, false);
        graphics.text(this.font, "windows=" + this.windows.size() + " sessions=" + this.sessions.size() + " hotbarOnly=" + this.hotbarOnly, x, y + 10, COLOR_TEXT, false);
        graphics.text(this.font, "focused=" + (focusedWindow == null ? "none" : focusedWindow.debugName()), x, y + 20, COLOR_TEXT, false);
        graphics.text(this.font, "hoverWindow=" + (hoveredWindow == null ? "none" : hoveredWindow.debugName()), x, y + 30, COLOR_TEXT, false);
        graphics.text(this.font, "hoverSlot=" + (hoveredSlot == null ? "none" : hoveredSlot.sessionId() + ":" + hoveredSlot.slotId()), x, y + 40, COLOR_TEXT, false);
        graphics.text(this.font, "carried=" + this.sharedCarried, x, y + 50, COLOR_TEXT, false);
    }

    private @Nullable InventoryWindow focusedWindow() {
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.focused && !window.persistentHidden && !window.companionHidden) {
                return window;
            }
        }
        return null;
    }

    private @Nullable SlotHit detachedHudSlotAt(double mouseX, double mouseY) {
        if (this.usesInventoryWindowHotbar()) return null;
        DesktopHudLayout layout = this.detachedHudLayout();
        for (int index = layout.slots().size() - 1; index >= 0; index--) {
            DesktopHudSlot geometry = layout.slots().get(index);
            if (!geometry.contains(mouseX, mouseY)) continue;
            Slot slot = this.detachedHudSlot(geometry);
            if (slot != null) return SlotHit.resolve(slot,
                geometry.transform().pixelX(0), geometry.transform().pixelY(0),
                this.playerMenu(), DesktopPackets.PLAYER_MENU_SESSION);
        }
        return null;
    }

    private @Nullable Slot detachedHudSlot(DesktopHudSlot geometry) {
        if (geometry.kind() == DesktopHudSlot.Kind.OFFHAND) return this.offhandSlot();
        if (geometry.kind() == DesktopHudSlot.Kind.PLAYER_INVENTORY) {
            var inventory = com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(this.minecraft.player);
            return this.playerMenu().slots.stream().filter(slot -> slot.container == inventory
                && slot.getContainerSlot() == geometry.index() && slot.isActive()).findFirst().orElse(null);
        }
        for (Slot slot : this.hotbarSlots()) {
            if (slot.getContainerSlot() == geometry.index()) return slot;
        }
        return null;
    }



    private @Nullable Slot offhandSlot() {
        return offhandSlot(this.playerMenu());
    }

    /** Shared native chrome for normal windows and host-owned decorative workspace panels. */
    private void renderSaltWindowFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, String title) {
        renderNineSlice(graphics, WINDOW_TEXTURE, x, y, width, height);
        if (!title.isEmpty()) graphics.text(this.font, this.truncatedTitle(title, Math.max(0, width - TITLE_LEFT_PADDING - 4)),
            x + TITLE_LEFT_PADDING, y + 5, this.uiColor(COLOR_WINDOW_TITLE), false);
    }

    private static void renderNineSlice(GuiGraphicsExtractor graphics, ResourceLocation texture, int x, int y, int width, int height) {
        int edge = Math.min(WINDOW_EDGE_SIZE, Math.min(width, height) / 2);
        if (edge <= 0) {
            return;
        }

        int centerWidth = Math.max(0, width - edge * 2);
        int centerHeight = Math.max(0, height - edge * 2);
        blitRegion(graphics, texture, x, y, 0, 0, edge, edge, edge, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        blitRegion(graphics, texture, x + edge + centerWidth, y, 6, 0, edge, edge, edge, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        blitRegion(graphics, texture, x, y + edge + centerHeight, 0, 6, edge, edge, edge, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        blitRegion(graphics, texture, x + edge + centerWidth, y + edge + centerHeight, 6, 6, edge, edge, edge, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);

        if (centerWidth > 0) {
            blitRegion(graphics, texture, x + edge, y, 5, 0, centerWidth, edge, 1, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
            blitRegion(graphics, texture, x + edge, y + edge + centerHeight, 5, 6, centerWidth, edge, 1, edge, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        }
        if (centerHeight > 0) {
            blitRegion(graphics, texture, x, y + edge, 0, 5, edge, centerHeight, edge, 1, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
            blitRegion(graphics, texture, x + edge + centerWidth, y + edge, 6, 5, edge, centerHeight, edge, 1, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        }
        if (centerWidth > 0 && centerHeight > 0) {
            blitRegion(graphics, texture, x + edge, y + edge, 5, 5, centerWidth, centerHeight, 1, 1, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
        }
    }

    private static void renderJeiNineSlice(GuiGraphicsExtractor graphics, ResourceLocation texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int border) {
        renderJeiNineSlice(graphics, texture, x, y, width, height, textureWidth, textureHeight, border, border, border, border);
    }

    private static void renderJeiNineSlice(
        GuiGraphicsExtractor graphics,
        ResourceLocation texture,
        int x,
        int y,
        int width,
        int height,
        int textureWidth,
        int textureHeight,
        int left,
        int right,
        int top,
        int bottom
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        left = Math.min(left, width / 2);
        right = Math.min(right, width - left);
        top = Math.min(top, height / 2);
        bottom = Math.min(bottom, height - top);
        int centerWidth = Math.max(0, width - left - right);
        int centerHeight = Math.max(0, height - top - bottom);
        int sourceCenterWidth = Math.max(1, textureWidth - left - right);
        int sourceCenterHeight = Math.max(1, textureHeight - top - bottom);

        blitRegion(graphics, texture, x, y, 0, 0, left, top, left, top, textureWidth, textureHeight);
        blitRegion(graphics, texture, x + left + centerWidth, y, textureWidth - right, 0, right, top, right, top, textureWidth, textureHeight);
        blitRegion(graphics, texture, x, y + top + centerHeight, 0, textureHeight - bottom, left, bottom, left, bottom, textureWidth, textureHeight);
        blitRegion(graphics, texture, x + left + centerWidth, y + top + centerHeight, textureWidth - right, textureHeight - bottom, right, bottom, right, bottom, textureWidth, textureHeight);

        if (centerWidth > 0) {
            blitRegion(graphics, texture, x + left, y, left, 0, centerWidth, top, sourceCenterWidth, top, textureWidth, textureHeight);
            blitRegion(graphics, texture, x + left, y + top + centerHeight, left, textureHeight - bottom, centerWidth, bottom, sourceCenterWidth, bottom, textureWidth, textureHeight);
        }
        if (centerHeight > 0) {
            blitRegion(graphics, texture, x, y + top, 0, top, left, centerHeight, left, sourceCenterHeight, textureWidth, textureHeight);
            blitRegion(graphics, texture, x + left + centerWidth, y + top, textureWidth - right, top, right, centerHeight, right, sourceCenterHeight, textureWidth, textureHeight);
        }
        if (centerWidth > 0 && centerHeight > 0) {
            blitRegion(graphics, texture, x + left, y + top, left, top, centerWidth, centerHeight, sourceCenterWidth, sourceCenterHeight, textureWidth, textureHeight);
        }
    }

    private static void renderOnePixelNineSlice(GuiGraphicsExtractor graphics, ResourceLocation texture, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int edge = Math.min(1, Math.min(width, height) / 2);
        if (edge <= 0) {
            blitRegion(graphics, texture, x, y, 1, 1, width, height, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
            return;
        }

        int centerWidth = Math.max(0, width - 2);
        int centerHeight = Math.max(0, height - 2);
        blitRegion(graphics, texture, x, y, 0, 0, 1, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        blitRegion(graphics, texture, x + width - 1, y, 2, 0, 1, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        blitRegion(graphics, texture, x, y + height - 1, 0, 2, 1, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        blitRegion(graphics, texture, x + width - 1, y + height - 1, 2, 2, 1, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);

        if (centerWidth > 0) {
            blitRegion(graphics, texture, x + 1, y, 1, 0, centerWidth, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
            blitRegion(graphics, texture, x + 1, y + height - 1, 1, 2, centerWidth, 1, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        }
        if (centerHeight > 0) {
            blitRegion(graphics, texture, x, y + 1, 0, 1, 1, centerHeight, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
            blitRegion(graphics, texture, x + width - 1, y + 1, 2, 1, 1, centerHeight, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        }
        if (centerWidth > 0 && centerHeight > 0) {
            blitRegion(graphics, texture, x + 1, y + 1, 1, 1, centerWidth, centerHeight, 1, 1, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE, ONE_PIXEL_NINE_SLICE_TEXTURE_SIZE);
        }
    }

    private static void renderSlotBackground(GuiGraphicsExtractor graphics, int x, int y) {
        blitRegion(
            graphics,
            SLOT_TEXTURE,
            x - 1,
            y - 1,
            0,
            0,
            SLOT_SIZE,
            SLOT_SIZE,
            SLOT_SIZE,
            SLOT_SIZE,
            SLOT_TEXTURE_WIDTH,
            SLOT_TEXTURE_HEIGHT
        );
    }

    private static void renderSlotHighlightBack(GuiGraphicsExtractor graphics, int x, int y) {
    }

    private static void renderSlotHighlightFront(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, 0x80FFFFFF);
    }

    static void blitRegion(
        GuiGraphicsExtractor graphics,
        ResourceLocation texture,
        int x,
        int y,
        int sourceX,
        int sourceY,
        int width,
        int height,
        int sourceWidth,
        int sourceHeight,
        int textureWidth,
        int textureHeight
    ) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            texture,
            x,
            y,
            sourceX,
            sourceY,
            width,
            height,
            sourceWidth,
            sourceHeight,
            textureWidth,
            textureHeight,
            currentGuiTint
        );
    }

    private static void renderCarried(GuiGraphicsExtractor graphics, ItemStack carried, int mouseX, int mouseY, Minecraft minecraft, @Nullable String countText) {
        if (!carried.isEmpty()) {
            graphics.nextStratum();
            graphics.item(carried, mouseX - 8, mouseY - 8);
            if (countText == null) {
                graphics.itemDecorations(minecraft.font, carried, mouseX - 8, mouseY - 8);
            } else {
                graphics.itemDecorations(minecraft.font, carried, mouseX - 8, mouseY - 8, countText);
            }
        }
    }

    private static @Nullable Slot offhandSlot(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.getContainerSlot() == OFFHAND_CONTAINER_SLOT) {
                return slot;
            }
        }

        if (OFFHAND_MENU_SLOT_FALLBACK < menu.slots.size()) {
            return menu.slots.get(OFFHAND_MENU_SLOT_FALLBACK);
        }

        return null;
    }

    private AbstractContainerMenu playerMenu() {
        LocalPlayer player = this.player();
        if (player == null) {
            throw new IllegalStateException("Inventory desktop has no active local player");
        }
        return player.inventoryMenu;
    }

    private @Nullable LocalPlayer player() {
        if (this.minecraft != null && this.minecraft.player != null) {
            return this.minecraft.player;
        }
        return this.owner;
    }

    private void syncSharedCarriedToMenus() {
        LocalPlayer player = this.player();
        if (player != null) {
            player.inventoryMenu.setCarried(this.sharedCarried.copy());
        }

        for (DesktopContainerSession session : this.sessions) {
            session.setCarried(this.sharedCarried);
        }

        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.legacyMenu != null) {
                window.legacyMenu.setCarried(this.sharedCarried.copy());
            }
        }
    }

    private DesktopHudLayout detachedHudLayout() {
        var viewport = Minecraft.getInstance().getWindow();
        return DesktopHudApi.resolve(new DesktopHudContext(viewport.getGuiScaledWidth(),
            viewport.getGuiScaledHeight(), viewport.getGuiScale()),
            DesktopHudLayout.standard(viewport.getGuiScaledWidth(), viewport.getGuiScaledHeight(), OFFHAND_HOTBAR_GAP));
    }

    private static int inventoryHotbarX(InventoryWindow window) {
        return window.x + (window.width - INVENTORY_HOTBAR_WIDTH) / 2;
    }

    private static int inventoryHotbarY(InventoryWindow window) {
        return window.y + window.height - WINDOW_CONTENT_PADDING - SLOT_SIZE;
    }

    private static int creativeHotbarX(InventoryWindow window) {
        return window.x + (window.width - INVENTORY_HOTBAR_WIDTH) / 2;
    }

    private static int creativeHotbarY(InventoryWindow window) {
        return window.y + window.height - CREATIVE_CONTENT_MARGIN - SLOT_SIZE;
    }





    private static int creativeContentX(InventoryWindow window) {
        return window.x + CREATIVE_CONTENT_MARGIN;
    }

    private static int jeiRecipeTopTabsX(InventoryWindow window) {
        return window.x + JEI_RECIPE_BORDER_PADDING;
    }

    private static int jeiRecipeTopTabsY(InventoryWindow window) {
        return window.y - JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TOP_TAB_FRAME_OVERLAP + JEI_RECIPE_TOP_TAB_Y_OFFSET;
    }

    private static int jeiRecipeTopTabProtrusion() {
        return JEI_RECIPE_TAB_SIZE - JEI_RECIPE_TOP_TAB_FRAME_OVERLAP - JEI_RECIPE_TOP_TAB_Y_OFFSET;
    }

    private static int jeiRecipeTopTabsPerPage(InventoryWindow window) {
        int available = Math.max(JEI_RECIPE_TAB_SIZE, window.width - JEI_RECIPE_BORDER_PADDING * 2);
        int fit = (available + JEI_RECIPE_TAB_GAP) / (JEI_RECIPE_TAB_SIZE + JEI_RECIPE_TAB_GAP);
        return clamp(fit, 1, JEI_RECIPE_MAX_TABS_PER_PAGE);
    }

    private static int jeiRecipeVisibleTopTabCount(InventoryWindow window) {
        if (window.jeiRecipeCategories.isEmpty()) {
            return 0;
        }

        int tabsPerPage = jeiRecipeTopTabsPerPage(window);
        int start = clamp(window.jeiCategoryTabPage, 0, Math.max(0, rowsForSlots(window.jeiRecipeCategories.size(), tabsPerPage) - 1)) * tabsPerPage;
        return Math.max(0, Math.min(window.jeiRecipeCategories.size() - start, tabsPerPage));
    }

    private static int jeiRecipeTopTabsWidth(InventoryWindow window) {
        int visible = jeiRecipeVisibleTopTabCount(window);
        return visible <= 0 ? 0 : visible * JEI_RECIPE_TAB_SIZE + (visible - 1) * JEI_RECIPE_TAB_GAP;
    }

    private static boolean jeiRecipeHasCategoryTabPages(InventoryWindow window) {
        return window.jeiRecipeCategories.size() > jeiRecipeTopTabsPerPage(window);
    }

    private static int jeiRecipeStationTabsX(InventoryWindow window) {
        return window.x - JEI_RECIPE_STATION_TAB_SIZE + JEI_RECIPE_STATION_TAB_FRAME_OVERLAP;
    }

    private static int jeiRecipeStationTabsY(InventoryWindow window) {
        return window.y;
    }

    private static int jeiRecipeVisibleStationCount(InventoryWindow window) {
        int available = window.y + window.height - JEI_RECIPE_OPTION_TAB_HEIGHT - jeiRecipeStationTabsY(window);
        return Math.max(0, (available - JEI_RECIPE_STATION_PADDING * 2 + JEI_RECIPE_STATION_GAP) / (JEI_RECIPE_STATION_SLOT_SIZE + JEI_RECIPE_STATION_GAP));
    }

    private static int jeiRecipeStationTabsHeight(InventoryWindow window) {
        int visible = Math.min(window.jeiStations.size(), jeiRecipeVisibleStationCount(window));
        return jeiRecipeStationTabsHeight(visible);
    }

    private static int jeiRecipeStationRequiredWindowHeight(InventoryWindow window) {
        return jeiRecipeStationTabsHeight(window.jeiStations.size()) + JEI_RECIPE_OPTION_TAB_HEIGHT;
    }

    private static int jeiRecipeStationTabsHeight(int stationCount) {
        return stationCount <= 0
            ? 0
            : JEI_RECIPE_STATION_PADDING * 2 + stationCount * JEI_RECIPE_STATION_SLOT_SIZE + (stationCount - 1) * JEI_RECIPE_STATION_GAP;
    }

    private static int creativeTopTabsY(InventoryWindow window) {
        return window.y - CREATIVE_TAB_HEIGHT + CREATIVE_TAB_FRAME_OVERLAP + CREATIVE_TOP_TAB_Y_OFFSET;
    }

    private static int creativePanelX(InventoryWindow window) {
        return creativeContentX(window);
    }

    private static int creativePanelY(InventoryWindow window) {
        return window.y + TOP_BAR_HEIGHT + CREATIVE_CONTENT_MARGIN;
    }

    private static int creativeBottomTabsY(InventoryWindow window) {
        return window.y + window.height - CREATIVE_TAB_FRAME_OVERLAP + CREATIVE_BOTTOM_TAB_Y_OFFSET;
    }

    private static ResourceLocation[] creativeTabSprites(String baseName) {
        ResourceLocation[] sprites = new ResourceLocation[CREATIVE_TABS_PER_ROW];
        for (int i = 0; i < sprites.length; i++) {
            sprites[i] = ResourceLocation.withDefaultNamespace("container/creative_inventory/" + baseName + "_" + (i + 1));
        }
        return sprites;
    }

    private static void slotClicked(AbstractContainerMenu menu, Slot slot, int button, ClickType input, Minecraft minecraft) {
        slotClicked(menu, menu.slots.indexOf(slot), button, input, minecraft);
    }

    private static void slotClicked(AbstractContainerMenu menu, int slotId, int button, ClickType input, Minecraft minecraft) {
        if (minecraft.gameMode != null && minecraft.player != null) {
            minecraft.gameMode.handleInventoryMouseClick(menu.containerId, slotId, button, input, minecraft.player);
        }
    }

    private static List<Slot> findContainerSlots(AbstractContainerMenu menu, Inventory playerInventory) {
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : DesktopMenuBindings.all(menu)) {
            if (!DesktopMenuBindings.isPlayerInventorySlot(menu, slot, playerInventory)) {
                slots.add(slot);
            }
        }

        return List.copyOf(slots);
    }

    private static int minSlotX(List<Slot> slots) {
        int min = Integer.MAX_VALUE;
        for (Slot slot : slots) {
            min = Math.min(min, slot.x);
        }

        return min == Integer.MAX_VALUE ? 0 : min;
    }

    private static int minSlotY(List<Slot> slots) {
        int min = Integer.MAX_VALUE;
        for (Slot slot : slots) {
            min = Math.min(min, slot.y);
        }

        return min == Integer.MAX_VALUE ? 0 : min;
    }

    private static int containerContentWidth(List<Slot> slots, int minSlotX) {
        int max = 0;
        for (Slot slot : slots) {
            max = Math.max(max, slot.x - minSlotX + SLOT_SIZE);
        }

        return max;
    }

    private static int containerContentHeight(List<Slot> slots, int minSlotY) {
        int max = 0;
        for (Slot slot : slots) {
            max = Math.max(max, slot.y - minSlotY + SLOT_SIZE);
        }

        return max;
    }

    private static @Nullable Slot furnaceSlot(List<Slot> slots, int containerSlot) {
        return containerSlot(slots, containerSlot);
    }

    private static @Nullable Slot containerSlot(List<Slot> slots, int containerSlot) {
        for (Slot slot : slots) {
            if (slot.getContainerSlot() == containerSlot) {
                return slot;
            }
        }

        return containerSlot >= 0 && containerSlot < slots.size() ? slots.get(containerSlot) : null;
    }

    private static @Nullable Slot crafterOutputSlot(List<Slot> slots) {
        return slots.size() > CRAFTER_INPUT_SLOT_COUNT ? slots.get(CRAFTER_INPUT_SLOT_COUNT) : null;
    }

    private static int crafterSlotStateButtonId(int slotId, boolean enabled) {
        return slotId | (enabled ? CRAFTER_SLOT_STATE_ENABLED_FLAG : 0);
    }

    private static float clampProgress(float progress) {
        return Math.max(0.0F, Math.min(1.0F, progress));
    }

    private static String compactCount(long count) {
        if (count <= 1) {
            return "";
        }
        if (count < 1000) {
            return Long.toString(count);
        }
        if (count < 1_000_000) {
            return count / 1000 + "k";
        }
        if (count < 1_000_000_000) {
            return count / 1_000_000 + "m";
        }
        return count / 1_000_000_000 + "b";
    }

    private static boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private enum WindowKind {
        INVENTORY,
        CONTAINER,
        CHARACTER,
        CREATIVE,
        JEI,
        CLIENT_API,
        RECIPE_BROWSER_VIEW,
        INSTRUCTIONS
    }

    private boolean extractWindowControlTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ControlHit hit = this.windowControlAt(mouseX, mouseY);
        if (!java.util.Objects.equals(hit, this.hoveredControlTooltip)) {
            this.hoveredControlTooltip = hit;
            this.hoveredControlTooltipStartedMs = hit == null ? 0L : System.currentTimeMillis();
            return hit != null;
        }
        if (hit == null) {
            return false;
        }
        if (System.currentTimeMillis() - this.hoveredControlTooltipStartedMs >= CONTROL_TOOLTIP_DELAY_MS) {
            if (hit.control() == WindowControl.SORT_WINDOWS) {
                Component tooltip = this.isShiftHeld()
                    ? Component.translatable("tooltip.salts_inventory_update.window_control.sort_windows.shift")
                    : hit.control().tooltip();
                graphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            } else {
                graphics.setTooltipForNextFrame(this.font, this.managementControlLabel(hit.window(), hit.control()), mouseX, mouseY);
            }
        }
        return true;
    }

    private void clearControlTooltipHover() {
        this.hoveredControlTooltip = null;
        this.hoveredControlTooltipStartedMs = 0L;
    }

    private enum WindowPlacement {
        TOP_LEFT,
        TOP_RIGHT,
        CENTER,
        BOTTOM_LEFT,
        CONTAINER
    }

    private enum JeiRecipeButton {
        HISTORY("Back"),
        PREVIOUS_CATEGORY("Previous category"),
        NEXT_CATEGORY("Next category"),
        PREVIOUS_CATEGORY_TAB_PAGE("Previous tab page"),
        NEXT_CATEGORY_TAB_PAGE("Next tab page");

        private final String tooltip;

        JeiRecipeButton(String tooltip) {
            this.tooltip = tooltip;
        }

        private String tooltip() {
            return this.tooltip;
        }
    }

    private enum JeiRecipeOptionButton {
        BOOKMARKED(RecipeBrowserSortStage.BOOKMARKED, "Show bookmarked recipes first", "Stop showing bookmarked recipes first"),
        CRAFTABLE(RecipeBrowserSortStage.CRAFTABLE, "Show craftable recipes first", "Stop showing craftable recipes first");

        private final RecipeBrowserSortStage stage;
        private final String disabledTooltip;
        private final String enabledTooltip;

        JeiRecipeOptionButton(RecipeBrowserSortStage stage, String disabledTooltip, String enabledTooltip) {
            this.stage = stage;
            this.disabledTooltip = disabledTooltip;
            this.enabledTooltip = enabledTooltip;
        }

        private RecipeBrowserSortStage stage() {
            return this.stage;
        }

        private String tooltip(boolean enabled) {
            return enabled ? this.enabledTooltip : this.disabledTooltip;
        }
    }

    private enum BeaconButtonKind {
        PRIMARY,
        SECONDARY,
        UPGRADE,
        CONFIRM,
        CANCEL
    }

    private MouseTweaksState mouseTweaksState;

    public void mouseTweaksBegin() {
        if (this.player() == null) return;
        if (this.mouseTweaksState == null) this.mouseTweaksState = new MouseTweaksState();
        this.mouseTweaksState.begin();
    }

    public void mouseTweaksEnd() {
        if (this.mouseTweaksState != null) this.mouseTweaksState.end();
    }

    public boolean mouseTweaksDisabled() {
        return !com.salts_inventory_update.SaltsInventoryRuntime.isEnabled() || this.cameraControl
            || this.player() == null || this.movingWindow != null || this.resizingWindow != null
            || this.apiPointerCaptureWindow != null || this.isLinkModeActive() || this.popupWindow != null;
    }

    public @Nullable Slot mouseTweaksSlotAt(double x, double y) {
        if (this.mouseTweaksDisabled()) return null;
        InventoryWindow book = this.recipeBookWindowAt(x, y);
        InventoryWindow hovered = this.windowAt(x, y);
        if (book != null && (hovered == null || hovered == book)) return null;
        SlotHit hit = this.slotAt(x, y);
        if (hit == null) return null;
        if (this.mouseTweaksState == null) this.mouseTweaksState = new MouseTweaksState();
        return this.mouseTweaksState.wrap(hit);
    }

    public List<Slot> mouseTweaksSlots() {
        if (this.mouseTweaksState == null || this.mouseTweaksDisabled()) return List.of();
        List<Slot> result = new ArrayList<>();
        Set<PhysicalSlotKey> seen = new HashSet<>();
        var workspace = this.workspaceAccess();
        // Use the same native/API hit geometry as rendering, including clipped and external slots.
        for (InventoryWindow window : List.copyOf(this.windows)) {
            if (window.persistentHidden || window.companionHidden
                    || window.containerMenu() == null && window.kind != WindowKind.CHARACTER) continue;
            for (DesktopSlotHit position : workspace.visibleSlots(window.apiInstanceId)) {
                SlotHit hit = window.slotAt(this, position.x() + 1, position.y() + 1);
                if (hit == null) continue;
                Slot front = this.mouseTweaksSlotAt(position.x() + 1, position.y() + 1);
                if (!(front instanceof MouseTweaksSlot visible) || !SlotKey.of(visible.hit).equals(SlotKey.of(hit))) continue;
                Slot proxy = this.mouseTweaksState.wrap(hit);
                if (this.mouseTweaksIgnored(proxy)) continue;
                if (seen.add(PhysicalSlotKey.of(hit.menu(), hit.slot()))) result.add(proxy);
            }
        }
        // Player storage remains the normal transfer partner when its desktop window is closed.
        AbstractContainerMenu playerMenu = this.playerMenu();
        for (int i = 0; i < DesktopMenuBindings.size(playerMenu); i++) {
            Slot slot = DesktopMenuBindings.slot(playerMenu, i);
            if (slot == null || !(i >= 9 && i <= 44 || InventoryExpansion.isExtraSlot(slot))) continue;
            Slot proxy = this.mouseTweaksState.wrap(new SlotHit(slot, i, slot.x,
                this.desktopHeight() + slot.y, playerMenu, DesktopPackets.PLAYER_MENU_SESSION));
            if (!this.mouseTweaksIgnored(proxy) && seen.add(PhysicalSlotKey.of(playerMenu, slot))) result.add(proxy);
        }
        return List.copyOf(result);
    }

    public boolean mouseTweaksIgnored(Slot slot) {
        if (!(slot instanceof MouseTweaksSlot proxy) || this.mouseTweaksDisabled()) return true;
        SlotHit hit = proxy.hit;
        InventoryWindow window = this.gestureWindow(hit);
        return window == null && hit.sessionId() != DesktopPackets.PLAYER_MENU_SESSION
            || window != null && (window.persistentHidden || window.companionHidden)
            || !hit.slot().isActive()
            || DesktopMenuBindings.isVirtualSlot(hit.menu(), hit.slot())
            || DesktopItemSourceLocks.isSlotLocked(this.player(), hit.slot());
    }

    public boolean mouseTweaksCraftingOutput(Slot slot) {
        if (!(slot instanceof MouseTweaksSlot proxy)) return false;
        return isCraftingResultSlot(proxy.hit)
            || proxy.hit.slot() instanceof net.minecraft.world.inventory.FurnaceResultSlot
            || proxy.hit.slot() instanceof net.minecraft.world.inventory.MerchantResultSlot
            || proxy.hit.slot().hasItem() && !proxy.hit.slot().mayPlace(proxy.hit.slot().getItem());
    }

    public boolean mouseTweaksDisableRightDrag() {
        if (this.mouseTweaksState == null) this.mouseTweaksState = new MouseTweaksState();
        boolean dragging = this.pendingSlotClick != null || this.dragDistribution != null;
        this.clearSlotInteractionState("mouse-tweaks-rmb");
        this.mouseTweaksState.skipRightRelease = true;
        return dragging;
    }

    public void mouseTweaksClick(Slot slot, int button, ClickType input) {
        if (!(slot instanceof MouseTweaksSlot proxy) || this.mouseTweaksIgnored(slot)) return;
        if (input != ClickType.PICKUP && input != ClickType.QUICK_MOVE) return;
        if (this.mouseTweaksState != null && this.mouseTweaksState.depth > 0) {
            if (this.mouseTweaksState.exhaustedOutput) return;
            // A wheel burst may outlast a recipe. Stop its remaining destination clicks
            // when no output was picked up, so they cannot pick up unrelated inventory items.
            if (input == ClickType.PICKUP && this.mouseTweaksCraftingOutput(slot)
                && slot.getItem().isEmpty() && this.sharedCarried.isEmpty()) {
                this.mouseTweaksState.exhaustedOutput = true;
                DesktopDebug.trace("client mouse-tweaks exhausted output session={} slot={}", proxy.hit.sessionId(), proxy.hit.slotId());
                return;
            }
        }
        SlotHit current = this.slotHit(SlotKey.of(proxy.hit));
        if (current == null || current.slot() != proxy.hit.slot()) return;
        this.slotClicked(current, button, input);
    }

    private void mouseTweaksCarried(ItemStack carried) {
        // Temporary input previews must not fire cursor synchronization/lifecycle callbacks.
        ItemStack live = this.player().containerMenu.getCarried();
        if (!live.isEmpty() && (carried.isEmpty() || ItemStack.isSameItemSameComponents(live, carried))) {
            // Upstream drag code retains this reference while placing the last carried item.
            live.setCount(carried.getCount());
        }
        if (this.mouseTweaksState != null) for (ItemStack retained : this.mouseTweaksState.inputCarried) {
            if (!retained.isEmpty() && (carried.isEmpty() || ItemStack.isSameItemSameComponents(retained, carried))) retained.setCount(carried.getCount());
        }
        this.sharedCarried = carried.copy();
        this.syncSharedCarriedToMenus();
    }

    private final class MouseTweaksSlot extends Slot {
        private final SlotHit hit;

        private MouseTweaksSlot(SlotHit hit) {
            super(InventoryExpansion.isExtraSlot(hit.slot())
                    || DesktopMenuBindings.isPlayerInventorySlot(hit.menu(), hit.slot(), com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(InventoryDesktopScreen.this.player()))
                        ? com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(InventoryDesktopScreen.this.player()) : hit.slot().container,
                InventoryExpansion.isExtraSlot(hit.slot()) ? InventoryExpansion.storageOrder(hit.slot())
                    : DesktopMenuBindings.physicalIndex(hit.menu(), hit.slot()), hit.x(), hit.y());
            this.hit = hit;
            this.index = hit.slotId();
        }

        @Override public ItemStack getItem() { return this.hit.slot().getItem(); }
        @Override public boolean mayPlace(ItemStack stack) { return this.hit.slot().mayPlace(stack); }
        @Override public boolean mayPickup(net.minecraft.world.entity.player.Player player) { return this.hit.slot().mayPickup(player); }
        @Override public int getMaxStackSize() { return this.hit.slot().getMaxStackSize(); }
        @Override public int getMaxStackSize(ItemStack stack) {
            // Mouse Tweaks asks for an empty target's capacity after selecting its destination.
            // Empty item components report a size of one on some game versions.
            return stack.isEmpty() ? this.hit.slot().getMaxStackSize() : this.hit.slot().getMaxStackSize(stack);
        }
        @Override public boolean isActive() { return this.hit.slot().isActive(); }
    }

    /** A temporary local view for synchronous input algorithms; only queued packets mutate the server. */
    private final class MouseTweaksState {
        private final java.util.Map<SlotKey, MouseTweaksSlot> slots = new LinkedHashMap<>();
        private final List<Runnable> actions = new ArrayList<>();
        private final java.util.Set<ItemStack> inputCarried = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        private MouseTweaksSnapshot authoritative;
        private MouseTweaksSnapshot future;
        private long discardEpoch;
        private int depth;
        private boolean dispatching;
        private boolean failed;
        private boolean skipRightRelease;
        private boolean exhaustedOutput;

        private Slot wrap(SlotHit hit) {
            SlotKey key = SlotKey.of(hit);
            MouseTweaksSlot cached = this.slots.get(key);
            if (cached == null || cached.hit.slot() != hit.slot() || cached.x != hit.x() || cached.y != hit.y()) {
                cached = new MouseTweaksSlot(hit);
                this.slots.put(key, cached);
            }
            return cached;
        }

        private void begin() {
            if (this.dispatching || this.depth++ != 0) return;
            this.exhaustedOutput = false;
            if (!DesktopContainerClient.canSendDesktopPackets()) {
                this.authoritative = null; this.future = null;
                return;
            }
            this.authoritative = new MouseTweaksSnapshot();
            this.actions.clear();
            this.failed = false;
            if (!DesktopContainerClient.hasPendingSlotMutations()
                || this.discardEpoch != DesktopContainerClient.slotMutationDiscardEpoch()) this.future = null;
            if (this.future != null) this.future.restore();
            this.inputCarried.clear();
            this.inputCarried.add(InventoryDesktopScreen.this.player().containerMenu.getCarried());
        }

        private boolean capture(SlotHit hit, int button, ClickType input) {
            if (this.dispatching || this.depth == 0 || this.authoritative == null || hit.sessionId() == LEGACY_MENU_SESSION) return false;
            if (input != ClickType.PICKUP && input != ClickType.QUICK_MOVE) return false;
            try {
                this.inputCarried.add(InventoryDesktopScreen.this.player().containerMenu.getCarried());
                hit.menu().setCarried(InventoryDesktopScreen.this.sharedCarried.copy());
                hit.menu().clicked(hit.slotId(), button, input, InventoryDesktopScreen.this.player());
                InventoryDesktopScreen.this.mouseTweaksCarried(hit.menu().getCarried());
                this.actions.add(() -> InventoryDesktopScreen.this.slotClicked(hit, button, input));
            } catch (RuntimeException error) {
                this.failed = true;
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    "core", "mouse-tweaks-preview", "Native menu click preview failed", error);
            }
            return true;
        }

        private void end() {
            if (this.dispatching || this.depth == 0 || --this.depth != 0) return;
            if (this.authoritative == null) return;
            MouseTweaksSnapshot next = this.failed ? null : new MouseTweaksSnapshot();
            if (next != null) next.retainChanges(this.authoritative);
            this.inputCarried.clear();
            this.authoritative.restore();
            this.authoritative = null;
            this.dispatching = true;
            try {
                if (!this.failed) for (Runnable action : List.copyOf(this.actions)) action.run();
            } finally {
                this.actions.clear();
                this.dispatching = false;
                this.future = DesktopContainerClient.hasPendingSlotMutations() ? next : null;
                this.discardEpoch = DesktopContainerClient.slotMutationDiscardEpoch();
            }
        }

        private void forgetSession(int sessionId) {
            this.slots.keySet().removeIf(key -> key.sessionId() == sessionId);
            this.future = null;
        }

        private void clear() {
            if (this.authoritative != null) this.authoritative.restore();
            this.authoritative = null; this.future = null; this.inputCarried.clear(); this.depth = 0;
            this.actions.clear(); this.slots.clear(); this.skipRightRelease = false;
        }
    }

    private final class MouseTweaksSnapshot {
        private final java.util.Map<net.minecraft.world.Container, java.util.Map<Integer, ItemStack>> containers = new java.util.IdentityHashMap<>();
        private final java.util.Map<net.minecraft.world.inventory.DataSlot, Integer> data = new java.util.IdentityHashMap<>();
        private boolean restoreExperience = true;
        private final ItemStack carried = InventoryDesktopScreen.this.sharedCarried.copy();
        private final int levels = InventoryDesktopScreen.this.player().experienceLevel;
        private final int experience = InventoryDesktopScreen.this.player().totalExperience;
        private final float progress = InventoryDesktopScreen.this.player().experienceProgress;

        private MouseTweaksSnapshot() {
            java.util.Set<AbstractContainerMenu> menus = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            menus.add(InventoryDesktopScreen.this.playerMenu());
            for (InventoryWindow window : List.copyOf(InventoryDesktopScreen.this.windows)) {
                if (window.containerMenu() != null) menus.add(window.containerMenu());
            }
            for (AbstractContainerMenu menu : menus) {
                for (Slot slot : DesktopMenuBindings.all(menu)) this.capture(slot.container);
                for (var value : ((com.salts_inventory_update.mixin.accessor.AbstractContainerMenuAccessor) menu).salts_inventory_update$getDataSlots()) {
                    this.data.put(value, value.get());
                }
            }
        }

        private void capture(net.minecraft.world.Container container) {
            if (this.containers.containsKey(container)) return;
            java.util.Map<Integer, ItemStack> contents = new LinkedHashMap<>();
            for (int i = 0; i < container.getContainerSize(); i++) contents.put(i, container.getItem(i).copy());
            this.containers.put(container, contents);
        }

        private void retainChanges(MouseTweaksSnapshot before) {
            // Keep pending predictions only: unrelated authoritative updates stay visible to input.
            this.containers.forEach((container, values) -> {
                var previous = before.containers.get(container);
                if (previous != null) values.entrySet().removeIf(entry -> previous.containsKey(entry.getKey()) && ItemStack.matches(entry.getValue(), previous.get(entry.getKey())));
            });
            this.data.entrySet().removeIf(entry -> entry.getValue().equals(before.data.get(entry.getKey())));
            this.restoreExperience = this.levels != before.levels || this.experience != before.experience || this.progress != before.progress;
        }

        private void restore() {
            // Inputs first; recomputing a recipe may replace its result while restoring inputs.
            for (int pass = 0; pass < 2; pass++) {
                for (var entry : this.containers.entrySet()) {
                    boolean result = entry.getKey() instanceof net.minecraft.world.inventory.ResultContainer;
                    if (result != (pass == 1)) continue;
                    for (var item : entry.getValue().entrySet()) {
                        int index = item.getKey();
                        if (index < entry.getKey().getContainerSize() && !ItemStack.matches(entry.getKey().getItem(index), item.getValue())) {
                            entry.getKey().setItem(index, item.getValue().copy());
                        }
                    }
                }
            }
            this.data.forEach(net.minecraft.world.inventory.DataSlot::set);
            var player = InventoryDesktopScreen.this.player();
            if (this.restoreExperience) {
                player.experienceLevel = this.levels; player.totalExperience = this.experience; player.experienceProgress = this.progress;
            }
            InventoryDesktopScreen.this.mouseTweaksCarried(this.carried);
        }
    }

    record SlotHit(Slot slot, int slotId, int x, int y, AbstractContainerMenu menu, int sessionId) {
        /** Physical menu order can differ from the slots exposed by an integration. */
        static @Nullable SlotHit resolve(Slot slot, int x, int y, AbstractContainerMenu menu, int sessionId) {
            int id = DesktopMenuBindings.indexOf(menu, slot);
            return id < 0 ? null : new SlotHit(slot, id, x, y, menu, sessionId);
        }
    }

    private record RecipeBookPosition(int x, int y) {
    }

    private record RecipeBookButtonRect(int x, int y) {
    }

    private record PendingSlotClick(SlotHit hit, int button, int quickCraftType) {
    }

    private record PendingPickupAll(SlotKey anchor, long queuedAtMs) {
    }

    private record PendingQuickMoveAll(SlotKey anchor, ItemStack stack, long queuedAtMs) {
        private PendingQuickMoveAll {
            stack = stack.copy();
        }
    }

    private record QuickMoveTarget(int kind, int sessionId) {
    }

    private record DragSlotPreview(ItemStack stack, @Nullable String countText) {
    }

    private record DragCarriedPreview(ItemStack stack, @Nullable String countText) {
    }

    private record SlotKey(int sessionId, int slotId) {
        private static SlotKey of(SlotHit hit) {
            return new SlotKey(hit.sessionId(), hit.slotId());
        }
    }

    private static final class DragDistribution {
        private final int button;
        private final int quickCraftType;
        private final LinkedHashMap<SlotKey, SlotHit> slots = new LinkedHashMap<>();

        private DragDistribution(int button, int quickCraftType) {
            this.button = button;
            this.quickCraftType = quickCraftType;
        }

        private int button() {
            return this.button;
        }

        private int quickCraftType() {
            return this.quickCraftType;
        }

        private void add(SlotHit hit) {
            SlotKey key = SlotKey.of(hit);
            if (this.slots.containsKey(key) || this.slots.size() < DesktopPackets.MAX_GESTURE_SLOTS) {
                this.slots.putIfAbsent(key, hit);
            }
        }

        private boolean contains(SlotHit hit) {
            return this.slots.containsKey(SlotKey.of(hit));
        }

        private @Nullable SlotHit hitFor(Slot slot) {
            for (SlotHit hit : this.slots.values()) {
                if (hit.slot() == slot) {
                    return hit;
                }
            }

            return null;
        }

        private int size() {
            return this.slots.size();
        }

        private List<SlotHit> slots() {
            return List.copyOf(this.slots.values());
        }
    }

    private record BeaconButtonHit(BeaconButtonKind kind, @Nullable Holder<MobEffect> effect) {
    }

    private record MerchantOfferItemHit(ItemStack stack) {
    }

    private record CreativeItemHit(InventoryWindow window, ItemStack stack, int x, int y, int index) {
    }

    private record CreativeTabHit(InventoryWindow window, CreativeModeTab tab, CreativeTabRect rect) {
    }

    private record JeiEntryHit(InventoryWindow window, RecipeBrowserEntry entry, int x, int y, int index) {
    }

    private record JeiTabHit(InventoryWindow window, RecipeBrowserTab tab, int x, int y, int width) {
    }

    private record RecipeBrowserCategoryHit(RecipeBrowserCategory category, int x, int y) {
    }

    private record JeiRecipeLayoutPlacement(RecipeBrowserRecipe recipe, int x, int y, int index) {
    }

    private record JeiRecipeTransferTarget(int sessionId, AbstractContainerMenu menu, RecipeBrowserRecipe recipe, RecipeBrowserTransferPlan plan) {
    }

    private record JeiRecipeTransferAvailability(boolean craftable, List<Integer> missingInputIndexes) {
        private JeiRecipeTransferAvailability {
            missingInputIndexes = List.copyOf(missingInputIndexes);
        }
    }

    private record JeiRecipeTransferButtonHit(JeiRecipeLayoutPlacement placement, JeiRecipeTransferTarget target, JeiRecipeTransferAvailability availability) {
    }


    private record JeiStationHit(RecipeBrowserEntry station, int x, int y) {
    }

    private record JeiRecipeButtonRect(int x, int y, int width, int height) {
    }

    private record InstructionsNavButtonRect(int x, int y, int width, int height, int direction) {
    }

    private record JeiRecipeHistoryEntry(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
    }

    private record CreativeTabRect(int x, int y, int width, int height, int column, boolean topRow) {
    }

    private record CreativeTabPageButtonHit(InventoryWindow window, int direction) {
    }

    private record CreativeTabPageButtonRect(int x, int y, int width, int height, int direction) {
    }

    private record CreativeSearchRect(int x, int y, int width, int height) {
    }

    private record CreativeGridLayout(int totalRows, int maxScrollRow, boolean scrollable) {
    }

    private record JeiGridLayout(int totalRows, int maxScrollRow, boolean scrollable) {
    }

    private record InventoryIncreaseButtonRect(int x, int y) {
    }

    private record CartographyPreview(
        @Nullable MapId mapId,
        @Nullable MapItemSavedData mapData,
        boolean emptyMap,
        boolean paper,
        boolean glassPane,
        boolean error
    ) {
    }

    private record StorageGridSize(int columns, int rows) {
    }

    private record WindowTransitionState(
        int x,
        int y,
        boolean locked,
        PinMode pinMode,
        boolean persistentHidden
    ) {
        private static WindowTransitionState capture(InventoryWindow window) {
            return new WindowTransitionState(window.x, window.y, window.locked, window.pinMode, window.persistentHidden);
        }

        private void apply(InventoryWindow window) {
            window.x = this.x;
            window.y = this.y;
            window.locked = this.locked;
            window.pinMode = this.pinMode;


            window.persistentHidden = this.persistentHidden;
        }
    }

    private record WindowPosition(int x, int y) {
    }

    private record WindowBounds(int x, int y, int width, int height) {
        private static WindowBounds fromEdges(int x, int y, int right, int bottom) {
            return new WindowBounds(x, y, Math.max(0, right - x), Math.max(0, bottom - y));
        }

        private int right() {
            return this.x + this.width;
        }

        private int bottom() {
            return this.y + this.height;
        }

        private boolean intersectsWithGap(WindowBounds other, int gap) {
            return this.x < other.right() + gap
                && this.right() + gap > other.x
                && this.y < other.bottom() + gap
                && this.bottom() + gap > other.y;
        }
    }

    private record TitleBarLayout(String displayTitle, List<ControlRect> controls, boolean compact) {
        private @Nullable WindowControl controlAt(double mouseX, double mouseY) {
            ControlRect rect = this.controlRectAt(mouseX, mouseY);
            return rect == null ? null : rect.control();
        }

        private @Nullable ControlRect controlRect(WindowControl control) {
            for (ControlRect rect : this.controls) {
                if (rect.control() == control) {
                    return rect;
                }
            }

            return null;
        }

        private @Nullable ControlRect controlRectAt(double mouseX, double mouseY) {
            for (ControlRect rect : this.controls) {
                if (rect.contains(mouseX, mouseY)) {
                    return rect;
                }
            }

            return null;
        }
    }

    private record ControlRect(WindowControl control, int x, int y, int width, int height) {
        private boolean contains(double mouseX, double mouseY) {
            return InventoryDesktopScreen.contains(mouseX, mouseY, this.x, this.y, this.width, this.height);
        }
    }

    private record PopupRect(int x, int y, int width, int height) {
        private boolean contains(double mouseX, double mouseY) {
            return InventoryDesktopScreen.contains(mouseX, mouseY, this.x, this.y, this.width, this.height);
        }
    }

    private record ControlHit(InventoryWindow window, WindowControl control) {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    /** Invalidates slot identities captured by a gesture before a native player-menu rebuild. */
    public static void playerMenuRebuilt() {
        var screen = current(Minecraft.getInstance());
        DesktopContainerClient.discardQueuedPlayerMenuMutations();
        if (screen != null) {
            screen.clearSlotInteractionState("player-menu-rebuilt");
            if (screen.mouseTweaksState != null) screen.mouseTweaksState.clear();
        }
    }

    private ApiContext apiContext(InventoryWindow window, @Nullable GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        return new ApiContext(window, graphics, mouseX, mouseY);
    }

    private final class ApiContext<T, S>
        implements DesktopRenderContext<T, S>, DesktopSlotContext<T, S>, DesktopInputContext<T, S>, DesktopNativeRenderContext {
        private final InventoryWindow window;
        private final @Nullable GuiGraphicsExtractor graphics;
        private final int mouseX;
        private final int mouseY;

        private final @Nullable DesktopWindowSurface candidateSurface;

        private ApiContext(InventoryWindow window, @Nullable GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            this(window, graphics, mouseX, mouseY, null);
        }

        private ApiContext(InventoryWindow window, @Nullable GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                           @Nullable DesktopWindowSurface candidateSurface) {
            this.window = window;
            this.graphics = graphics;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            this.candidateSurface = candidateSurface;
        }

        private boolean playerView() {
            return this.window.kind == WindowKind.CHARACTER || this.window.kind == WindowKind.INVENTORY
                || this.window.kind == WindowKind.CREATIVE;
        }

        private AbstractContainerMenu contextMenu() {
            return this.playerView() ? InventoryDesktopScreen.this.playerMenu() : this.window.containerMenu();
        }

        @Override public java.util.Optional<DesktopWindowBounds> builtinSlotBounds(int id) {
            for (var attachment : InventoryDesktopScreen.this.builtinAttachments(this.window)) {
                var bounds = attachment.builtinSlotBounds((com.salts_inventory_update.api.client.desktop.DesktopWindowContext) this, id);
                if (bounds.isPresent()) return bounds;
            }
            if (this.window.kind != WindowKind.CHARACTER) return java.util.Optional.empty();
            int x, y;
            if (id >= 5 && id <= 8) { x = CHARACTER_ARMOR_X; y = CHARACTER_ARMOR_Y + (id - 5) * SLOT_SIZE; }
            else if (id == 45 && InventoryDesktopScreen.this.characterShowsOffhand(this.window)) { x = CHARACTER_OFFHAND_X; y = CHARACTER_OFFHAND_Y; }
            else return java.util.Optional.empty();
            return java.util.Optional.of(new DesktopWindowBounds(this.contentX() + x, this.contentY() + y, 16, 16));
        }

        private GuiGraphicsExtractor graphics() {
            if (this.graphics == null) {
                throw new IllegalStateException("This desktop API context is not in a render pass");
            }
            return this.graphics;
        }

        @Override
        public GuiGraphicsExtractor rawGraphics() {
            return this.graphics();
        }

        private DesktopGestureSnapshot cachedGesture;
        @Override public DesktopGestureSnapshot gesture() {
            if (this.cachedGesture == null) this.cachedGesture = InventoryDesktopScreen.this.apiGestureSnapshot(this.window, this.mouseX, this.mouseY);
            return this.cachedGesture;
        }

        @Override public List<DesktopPopup> popups() { return this.window.apiPopups == null ? List.of() : this.window.apiPopups; }

        @Override public boolean pointerCaptured() {
            return InventoryDesktopScreen.this.apiPointerCaptureWindow == this.window && !this.window.apiDisposed;
        }

        @Override
        public net.minecraft.client.gui.GuiGraphics nativeGraphics() {
            return this.graphics().unwrap();
        }

        @Override
        public Minecraft minecraft() {
            return InventoryDesktopScreen.this.minecraft;
        }

        @Override
        public T model() {
            return (T) (this.window.kind == WindowKind.CLIENT_API ? this.window.apiModel : this.contextMenu());
        }

        @Override
        public boolean inventoryAvailable() {
            return this.window.kind != WindowKind.CLIENT_API && this.contextMenu() != null && !this.window.persistentHidden && !this.window.companionHidden
                && InventoryDesktopScreen.this.windows.contains(this.window);
        }

        @Override
        public DesktopWindowEnvironment environment() {
            return this.window.apiEnvironment == null ? InventoryDesktopScreen.this.currentApiEnvironment() : this.window.apiEnvironment;
        }

        @Override
        public DesktopWindowSurface surface() {
            if (this.candidateSurface != null) return this.candidateSurface;
            return this.window.kind == WindowKind.CHARACTER ? CHARACTER_API_SURFACE : this.window.apiSurface;
        }

        @Override public DesktopWindowTasks tasks() {
            if (this.window.apiTasks == null) {
                this.window.apiTasks = new DesktopWindowTasks(this.windowHandle());
                if (this.window.apiDisposed) this.window.apiTasks.close();
            }
            return this.window.apiTasks;
        }

        @Override
        public boolean visible() {
            return InventoryDesktopScreen.this.apiWindowState(this.window).visible();
        }

        @Override public boolean companion() { return InventoryDesktopScreen.this.isCompanion(this.window); }

        @Override public java.util.List<Integer> companionOwnerSessionIds() {
            return this.window.session == null ? List.of()
                : java.util.Arrays.stream(this.window.session.companionOwnerIds()).boxed().toList();
        }

        @Override
        public DesktopWindowHandle windowHandle() {
            return InventoryDesktopScreen.this.apiWindowHandle(this.window);
        }

        @Override
        public Component originalTitle() {
            return this.window.title;
        }

        @Override
        public int sessionId() {
            return this.playerView() ? DesktopPackets.PLAYER_MENU_SESSION : this.window.sessionId();
        }

        @Override
        public String sourceKey() {
            return this.window.apiViewKey != null ? this.window.apiViewKey : this.window.session == null ? "" : this.window.session.sourceKey();
        }

        @Override
        public S state() {
            return (S) this.window.apiState;
        }

        @Override
        public List<Slot> containerSlots() {
            return this.playerView() ? DesktopMenuBindings.all(this.contextMenu()) : this.window.containerSlots();
        }

        @Override
        public int windowX() {
            return this.window.x;
        }

        @Override
        public int windowY() {
            return this.window.y;
        }

        @Override
        public int windowWidth() {
            return this.window.width;
        }

        @Override
        public int windowHeight() {
            return this.window.height;
        }

        @Override
        public @Nullable DesktopCreativeGrid creativeGrid() {
            var tab = this.window.creativeSelectedTab;
            if (this.window.kind != WindowKind.CREATIVE || tab == null || tab.getType() != CreativeModeTab.Type.CATEGORY) {
                return null;
            }
            int max = creativeGridLayout(tab.getDisplayItems().size()).maxScrollRow();
            return new DesktopCreativeGrid(tab, creativePanelX(this.window) + CREATIVE_GRID_X,
                creativePanelY(this.window) + CREATIVE_GRID_Y, CREATIVE_GRID_COLUMNS, CREATIVE_GRID_ROWS,
                clamp(this.window.creativeScrollRow, 0, max), max);
        }

        @Override
        public boolean scrollCreativeGrid(CreativeModeTab tab, int firstRow) {
            var grid = this.creativeGrid();
            if (grid == null || tab != grid.tab() || !this.visible()) return false;
            this.window.creativeScrollRow = clamp(firstRow, 0, grid.maxScrollRow());
            return true;
        }

        @Override
        public int footerY() {
            return this.window.kind == WindowKind.CREATIVE ? creativeBottomTabsY(this.window) + CREATIVE_TAB_HEIGHT
                : this.window.y + this.window.height;
        }

        @Override
        public int contentX() {
            return this.window.kind == WindowKind.CHARACTER ? characterContentX(this.window) : this.window.x + this.surface().insets().left();
        }

        @Override
        public int contentY() {
            return this.window.kind == WindowKind.CHARACTER ? characterContentY(this.window) : this.window.y + this.surface().insets().top();
        }

        @Override
        public int contentWidth() {
            return this.surface().insets().contentWidth(this.window.width);
        }

        @Override
        public int contentHeight() {
            return this.surface().insets().contentHeight(this.window.height);
        }

        @Override
        public boolean focused() {
            return this.window.focused;
        }

        @Override
        public boolean keyboardFocused() {
            return this.window == InventoryDesktopScreen.this.apiKeyboardFocusWindow;
        }





        @Override
        public ItemStack carriedStack() {
            return this.inventoryAvailable() ? InventoryDesktopScreen.this.sharedCarried.copy() : ItemStack.EMPTY;
        }

        @Override
        public boolean recipeBookVisible() {
            return this.window.recipeBook != null && this.window.recipeBook.isVisible();
        }

        @Override
        public boolean refreshRecipeBook() {
            RecipeBookComponent recipeBook = this.window.recipeBook;
            if (recipeBook == null) {
                return false;
            }

            recipeBook.recipesUpdated();
            return true;
        }

        @Override
        public @Nullable Slot menuSlot(int menuSlotId) {
            AbstractContainerMenu menu = this.contextMenu();
            return menu == null ? null : DesktopMenuBindings.slot(menu, menuSlotId);
        }

        @Override
        public @Nullable Slot containerSlot(int containerSlotIndex) {
            List<Slot> slots = this.containerSlots();
            return containerSlotIndex >= 0 && containerSlotIndex < slots.size() ? slots.get(containerSlotIndex) : null;
        }

        @Override
        public int menuSlotId(Slot slot) {
            AbstractContainerMenu menu = this.contextMenu();
            return menu == null ? -1 : DesktopMenuBindings.indexOf(menu, slot);
        }

        @Override
        public int fontWidth(String text) {
            return InventoryDesktopScreen.this.font.width(text);
        }

        @Override
        public int fontWidth(Component text) {
            return InventoryDesktopScreen.this.font.width(text);
        }

        @Override
        public String trimToWidth(String text, int maxWidth) {
            if (InventoryDesktopScreen.this.font.width(text) <= maxWidth) {
                return text;
            }
            return InventoryDesktopScreen.this.font.plainSubstrByWidth(text, Math.max(0, maxWidth));
        }

        @Override
        public int mouseX() {
            return this.mouseX;
        }

        @Override
        public int mouseY() {
            return this.mouseY;
        }

        @Override
        public void fill(int x1, int y1, int x2, int y2, int color) {
            this.graphics().fill(x1, y1, x2, y2, InventoryDesktopScreen.this.uiColor(color));
        }

        @Override
        public void text(String text, int x, int y, int color, boolean shadow) {
            this.graphics().text(InventoryDesktopScreen.this.font, text, x, y, InventoryDesktopScreen.this.uiColor(color), shadow);
        }

        @Override
        public void scaledText(String text, int x, int y, int color, boolean shadow, float scale) {
            GuiGraphicsExtractor graphics = this.graphics();
            graphics.pose().pushMatrix();
            graphics.pose().scale(scale, scale);
            graphics.text(InventoryDesktopScreen.this.font, text, x, y, InventoryDesktopScreen.this.uiColor(color), shadow);
            graphics.pose().popMatrix();
        }

        @Override
        public void text(Component text, int x, int y, int color, boolean shadow) {
            this.graphics().text(InventoryDesktopScreen.this.font, text, x, y, InventoryDesktopScreen.this.uiColor(color), shadow);
        }

        @Override
        public void sprite(ResourceLocation sprite, int x, int y, int width, int height) {
            InventoryDesktopScreen.this.blitSprite(this.graphics(), sprite, x, y, width, height);
        }

        @Override
        public void sprite(ResourceLocation sprite, int sourceWidth, int sourceHeight, int sourceX, int sourceY, int x, int y, int width, int height) {
            InventoryDesktopScreen.this.blitSprite(this.graphics(), sprite, sourceWidth, sourceHeight, sourceX, sourceY, x, y, width, height);
        }

        @Override
        public void texture(ResourceLocation texture, int x, int y, int sourceX, int sourceY, int width, int height, int sourceWidth, int sourceHeight, int textureWidth, int textureHeight) {
            blitRegion(this.graphics(), texture, x, y, sourceX, sourceY, width, height, sourceWidth, sourceHeight, textureWidth, textureHeight);
        }

        @Override
        public void windowNineSlice(ResourceLocation texture, int x, int y, int width, int height) {
            renderNineSlice(this.graphics(), texture, x, y, width, height);
        }

        @Override
        public void onePixelNineSlice(ResourceLocation texture, int x, int y, int width, int height) {
            renderOnePixelNineSlice(this.graphics(), texture, x, y, width, height);
        }

        @Override
        public void item(ItemStack stack, int x, int y) {
            InventoryDesktopScreen.this.renderItemStack(this.graphics(), stack, x, y);
        }

        @Override
        public void item(ItemStack stack, int x, int y, int seed) {
            InventoryDesktopScreen.this.renderItemStack(this.graphics(), stack, x, y, seed);
        }

        @Override
        public void virtualItem(ItemStack stack, long count, int x, int y) {
            slotBackground(x, y);
            boolean hovered = contains(this.mouseX, this.mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
            if (hovered) {
                renderSlotHighlightBack(this.graphics(), x, y);
            }
            if (!stack.isEmpty()) {
                InventoryDesktopScreen.this.renderItemStack(this.graphics(), stack.copyWithCount(1), x, y);
                String countText = compactCount(count);
                if (!countText.isEmpty()) {
                    float scale = 0.5F;
                    float inverse = 1.0F / scale;
                    int textX = (int) (((float) x + 16.0F - InventoryDesktopScreen.this.font.width(countText) * scale) * inverse);
                    int textY = (int) (((float) y + 13.0F) * inverse);
                    scaledText(countText, textX, textY, count == 0 ? 0xFFFFFF00 : 0xFFFFFFFF, true, scale);
                }
            }
            if (InventoryDesktopScreen.this.searchOverlay != null) InventoryDesktopScreen.this.tintSearchSlot(this.graphics(), stack, x, y);
            if (hovered) {
                renderSlotHighlightFront(this.graphics(), x, y);
            }
        }

        @Override
        public void slot(int menuSlotId, int x, int y) {
            Slot slot = this.menuSlot(menuSlotId);
            if (slot != null) {
                InventoryDesktopScreen.this.renderSlot(this.graphics(), slot, x, y, this.mouseX, this.mouseY);
            }
        }

        @Override
        public void slot(Slot slot, int x, int y) {
            InventoryDesktopScreen.this.renderSlot(this.graphics(), slot, x, y, this.mouseX, this.mouseY);
        }

        @Override
        public void texturelessSlot(int menuSlotId, int x, int y) {
            Slot slot = this.menuSlot(menuSlotId);
            if (slot == null) {
                return;
            }

            boolean hovered = contains(this.mouseX, this.mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE);
            DragSlotPreview dragPreview = InventoryDesktopScreen.this.dragSlotPreview(slot);
            if (hovered) {
                DesktopDebug.detail(
                    "client api textureless slot render desktop={} window={} menu={} menuSlot={} containerSlot={} x={} y={} stack={} dragPreview={}",
                    InventoryDesktopScreen.this.desktopId,
                    this.window.debugName(),
                    safeMenuKey(this.contextMenu()),
                    menuSlotId,
                    slot.getContainerSlot(),
                    x,
                    y,
                    slot.getItem(),
                    dragPreview == null ? "none" : dragPreview.stack()
                );
            }
            if (hovered && slot.isHighlightable()) {
                renderSlotHighlightBack(this.graphics(), x, y);
            }
            if (dragPreview != null) {
                this.graphics().fill(x, y, x + SLOT_ITEM_SIZE, y + SLOT_ITEM_SIZE, COLOR_DRAG_PREVIEW);
                InventoryDesktopScreen.this.renderItemStack(this.graphics(), dragPreview.stack(), x, y, slot.index, dragPreview.countText());
            } else if (slot.hasItem()) {
                InventoryDesktopScreen.this.renderItemStack(this.graphics(), slot.getItem(), x, y, slot.index);
            } else if (slot.getNoItemIcon() != null) {
                InventoryDesktopScreen.this.blitSprite(this.graphics(), slot.getNoItemIcon(), x, y, SLOT_ITEM_SIZE, SLOT_ITEM_SIZE);
            }
            if (InventoryDesktopScreen.this.searchOverlay != null) InventoryDesktopScreen.this.tintSearchSlot(this.graphics(), slot.getItem(), x, y);
            if (hovered && slot.isHighlightable()) {
                renderSlotHighlightFront(this.graphics(), x, y);
            }
        }

        @Override
        public void slotBackground(int x, int y) {
            renderSlotBackground(this.graphics(), x, y);
        }

        @Override
        public void slotHighlight(int x, int y) {
            renderSlotHighlightBack(this.graphics(), x, y);
            renderSlotHighlightFront(this.graphics(), x, y);
        }

        @Override
        public void entityPreview(LivingEntity entity, int x0, int y0, int x1, int y1, int scale, float mouseScale) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(this.graphics().unwrap(), x0, y0, x1, y1, scale, mouseScale, this.mouseX, this.mouseY, entity);
        }

        @Override
        public void tooltip(ItemStack stack, int mouseX, int mouseY) {
            this.graphics().setTooltipForNextFrame(InventoryDesktopScreen.this.font, stack, mouseX, mouseY);
        }

        @Override
        public void tooltip(Component text, int mouseX, int mouseY) {
            this.graphics().setTooltipForNextFrame(InventoryDesktopScreen.this.font, text, mouseX, mouseY);
        }

        @Override
        public void tooltip(List<Component> lines, int mouseX, int mouseY) {
            this.graphics().setComponentTooltipForNextFrame(InventoryDesktopScreen.this.font, lines, mouseX, mouseY);
        }

        @Override
        public boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
            return InventoryDesktopScreen.contains(mouseX, mouseY, x, y, width, height);
        }

        @Override
        public @Nullable DesktopSlotHit menuSlotHit(int menuSlotId, int x, int y, double mouseX, double mouseY) {
            return this.menuSlot(menuSlotId) != null && InventoryDesktopScreen.contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)
                ? DesktopSlotHit.of(menuSlotId, x, y)
                : null;
        }

        @Override
        public @Nullable DesktopSlotHit containerSlotHit(int containerSlotIndex, int x, int y, double mouseX, double mouseY) {
            Slot slot = this.containerSlot(containerSlotIndex);
            int slotId = slot == null ? -1 : this.menuSlotId(slot);
            return slotId >= 0 && InventoryDesktopScreen.contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)
                ? DesktopSlotHit.of(slotId, x, y)
                : null;
        }

        @Override
        public boolean shiftDown() {
            return InventoryDesktopScreen.this.isShiftHeld();
        }

        @Override
        public boolean ctrlDown() {
            return InventoryDesktopScreen.this.isControlHeld();
        }

        @Override
        public boolean altDown() {
            return InventoryDesktopScreen.this.minecraft != null && WindowedInventoryClient.isAltDown(InventoryDesktopScreen.this.minecraft);
        }

        @Override
        public boolean mouseButtonDown(int button) {
            return InventoryDesktopScreen.this.minecraft != null
                && GLFW.glfwGetMouseButton(InventoryDesktopScreen.this.minecraft.getWindow().getWindow(), button) == GLFW.GLFW_PRESS;
        }

        @Override
        public boolean sendMenuButton(int buttonId) {
            return this.inventoryAvailable() && DesktopContainerClient.clickButton(this.sessionId(), buttonId);
        }

        @Override
        public boolean sendRename(String name) {
            return this.inventoryAvailable() && DesktopContainerClient.renameAnvil(this.sessionId(), name);
        }

        @Override
        public boolean clickSlot(int menuSlotId, int button, ClickType input) {
            Slot slot = this.menuSlot(menuSlotId);
            AbstractContainerMenu menu = this.contextMenu();
            if (slot == null || menu == null) {
                return false;
            }

            InventoryDesktopScreen.this.slotClicked(new SlotHit(slot, menuSlotId, slot.x, slot.y, menu, this.sessionId()), button, input);
            return true;
        }

        @Override
        public boolean quickMoveSlot(int menuSlotId) {
            Slot slot = this.menuSlot(menuSlotId);
            AbstractContainerMenu menu = this.contextMenu();
            if (slot == null || menu == null) {
                return false;
            }

            InventoryDesktopScreen.this.quickMoveSlot(new SlotHit(slot, menuSlotId, slot.x, slot.y, menu, this.sessionId()));
            return true;
        }

        @Override
        public boolean sendTransferPayload(int menuSlotId, ResourceLocation channel,
                java.util.function.Function<DesktopInputContext.TransferTarget, byte[]> payload) {
            var slot = this.menuSlot(menuSlotId);
            var menu = this.contextMenu();
            if (slot == null || menu == null || !this.inventoryAvailable() || !this.visible() || this.companion()
                    || !this.carriedStack().isEmpty() || !DesktopMenuBindings.allowsTargetedQuickMoveSource(menu, slot)) return false;
            var hit = new SlotHit(slot, menuSlotId, slot.x, slot.y, menu, this.sessionId());
            var target = InventoryDesktopScreen.this.quickMoveTarget(hit);
            int session = this.sessionId();
            DesktopInputContext.TransferTarget destination;
            if (target.kind() == DesktopPackets.QUICK_TARGET_SESSION) {
                if (session != DesktopPackets.PLAYER_MENU_SESSION) return false;
                var window = InventoryDesktopScreen.this.windowForSession(target.sessionId());
                if (window == null || window.apiDisposed || window.companionHidden || window.persistentHidden
                        || window.containerMenu() == null || !DesktopSortSlots.isStorage(window.containerMenu())) return false;
                destination = DesktopInputContext.TransferTarget.STORAGE;
                session = target.sessionId();
            } else {
                if (target.kind() != DesktopPackets.QUICK_TARGET_DEFAULT
                        && target.kind() != DesktopPackets.QUICK_TARGET_PLAYER_STORAGE
                        && target.kind() != DesktopPackets.QUICK_TARGET_HOTBAR) return false;
                if (session != DesktopPackets.PLAYER_MENU_SESSION && !DesktopSortSlots.isStorage(menu)) return false;
                destination = target.kind() == DesktopPackets.QUICK_TARGET_HOTBAR
                        || session == DesktopPackets.PLAYER_MENU_SESSION && slot.getContainerSlot() >= 9
                    ? DesktopInputContext.TransferTarget.HOTBAR : DesktopInputContext.TransferTarget.INVENTORY;
            }
            var data = payload.apply(destination);
            return data != null && DesktopContainerClient.sendCustomPayload(session, channel, data);
        }

        @Override
        public boolean toggleRecipeBook() {
            return this.inventoryAvailable() && InventoryDesktopScreen.this.toggleRecipeBook(this.window);
        }

        @Override
        public boolean setRecipeBookSearch(String search) {
            RecipeBookComponent recipeBook = this.window.recipeBook;
            if (recipeBook == null) {
                return false;
            }

            EditBox searchBox = ((RecipeBookComponentAccessor) recipeBook).salts_inventory_update$getSearchBox();
            if (searchBox != null) {
                searchBox.setValue(search);
            }
            recipeBook.recipesUpdated();
            return true;
        }

        @Override
        public boolean sendPayload(ResourceLocation channel, byte[] data) {
            if (this.window.kind == WindowKind.INVENTORY || this.window.kind == WindowKind.CREATIVE) {
                return this.visible() && !this.companion()
                    && DesktopContainerClient.sendCustomPayload(DesktopPackets.PLAYER_MENU_SESSION, channel, data);
            }
            return this.inventoryAvailable() && DesktopContainerClient.sendCustomPayload(this.sessionId(), channel, data);
        }

        @Override
        public <P> boolean sendPayload(ResourceLocation channel, P payload, StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
            if (!this.inventoryAvailable()) return false;
            LocalPlayer player = InventoryDesktopScreen.this.player();
            return player != null && this.sendPayload(channel, DesktopPayloadCodecs.encode(player.registryAccess(), codec, payload));
        }
    }

    private static final class FurnaceDesktopWindowDefinition implements DesktopWindowDefinition<AbstractFurnaceMenu, Void> {
        @Override
        public DesktopWindowSize defaultSize(DesktopWindowSetupContext<AbstractFurnaceMenu> context) {
            return DesktopWindowSize.of(context.defaultWindowWidth(), context.defaultWindowHeight());
        }

        @Override
        public void render(DesktopRenderContext<AbstractFurnaceMenu, Void> context) {
            AbstractFurnaceMenu menu = context.model();
            int contentX = context.windowX() + FURNACE_CONTENT_MARGIN;
            int contentY = context.windowY() + TOP_BAR_HEIGHT + FURNACE_CONTENT_MARGIN;
            this.renderSlot(context, FURNACE_INPUT_SLOT, contentX + FURNACE_INPUT_X, contentY + FURNACE_INPUT_Y);
            this.renderSlot(context, FURNACE_FUEL_SLOT, contentX + FURNACE_FUEL_X, contentY + FURNACE_FUEL_Y);
            this.renderSlot(context, FURNACE_RESULT_SLOT, contentX + FURNACE_RESULT_X, contentY + FURNACE_RESULT_Y);

            int flameX = contentX + FURNACE_FLAME_X;
            int flameY = contentY + FURNACE_FLAME_Y;
            context.texture(
                CONTAINER_WIDGETS_TEXTURE,
                flameX,
                flameY,
                WIDGET_FLAME_EMPTY_X,
                WIDGET_FLAME_EMPTY_Y,
                WIDGET_FLAME_WIDTH,
                WIDGET_FLAME_HEIGHT,
                WIDGET_FLAME_WIDTH,
                WIDGET_FLAME_HEIGHT,
                CONTAINER_WIDGETS_TEXTURE_WIDTH,
                CONTAINER_WIDGETS_TEXTURE_HEIGHT
            );

            int flameFill = menu.isLit() ? Math.round(clampProgress(menu.getLitProgress()) * WIDGET_FLAME_HEIGHT) : 0;
            if (flameFill > 0) {
                int clippedY = WIDGET_FLAME_HEIGHT - flameFill;
                context.texture(
                    CONTAINER_WIDGETS_TEXTURE,
                    flameX,
                    flameY + clippedY,
                    WIDGET_FLAME_FULL_X,
                    WIDGET_FLAME_FULL_Y + clippedY,
                    WIDGET_FLAME_WIDTH,
                    flameFill,
                    WIDGET_FLAME_WIDTH,
                    flameFill,
                    CONTAINER_WIDGETS_TEXTURE_WIDTH,
                    CONTAINER_WIDGETS_TEXTURE_HEIGHT
                );
            }

            int arrowX = contentX + FURNACE_ARROW_X;
            int arrowY = contentY + FURNACE_ARROW_Y;
            context.texture(
                CONTAINER_WIDGETS_TEXTURE,
                arrowX,
                arrowY,
                WIDGET_ARROW_EMPTY_X,
                WIDGET_ARROW_EMPTY_Y,
                WIDGET_ARROW_WIDTH,
                WIDGET_ARROW_HEIGHT,
                WIDGET_ARROW_WIDTH,
                WIDGET_ARROW_HEIGHT,
                CONTAINER_WIDGETS_TEXTURE_WIDTH,
                CONTAINER_WIDGETS_TEXTURE_HEIGHT
            );

            int arrowFill = Math.round(clampProgress(menu.getBurnProgress()) * WIDGET_ARROW_WIDTH);
            if (arrowFill > 0) {
                context.texture(
                    CONTAINER_WIDGETS_TEXTURE,
                    arrowX,
                    arrowY,
                    WIDGET_ARROW_FULL_X,
                    WIDGET_ARROW_FULL_Y,
                    arrowFill,
                    WIDGET_ARROW_HEIGHT,
                    arrowFill,
                    WIDGET_ARROW_HEIGHT,
                    CONTAINER_WIDGETS_TEXTURE_WIDTH,
                    CONTAINER_WIDGETS_TEXTURE_HEIGHT
                );
            }

            InventoryDesktopScreen desktop = current(Minecraft.getInstance());
            if (desktop == null || !desktop.contextualRecipePresentation || !desktop.externallyPresented()) {
                int buttonX = contentX + FURNACE_RECIPE_BUTTON_X;
                int buttonY = contentY + FURNACE_RECIPE_BUTTON_Y;
                boolean hovered = contains(context.mouseX(), context.mouseY(), buttonX, buttonY, RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT);
                ResourceLocation sprite = RecipeBookComponent.RECIPE_BUTTON_SPRITES.get(true, hovered || context.recipeBookVisible());
                context.sprite(sprite, buttonX, buttonY, RECIPE_BOOK_BUTTON_WIDTH, RECIPE_BOOK_BUTTON_HEIGHT);
            }
        }

        @Override
        public @Nullable RecipeBookComponent createRecipeBook(DesktopWindowContext<AbstractFurnaceMenu, Void> context) {
            return createFurnaceRecipeBook(context.model());
        }

        @Override
        public @Nullable DesktopSlotHit slotAt(DesktopSlotContext<AbstractFurnaceMenu, Void> context, double mouseX, double mouseY) {
            int contentX = context.windowX() + FURNACE_CONTENT_MARGIN;
            int contentY = context.windowY() + TOP_BAR_HEIGHT + FURNACE_CONTENT_MARGIN;
            DesktopSlotHit input = this.slotHit(context, FURNACE_INPUT_SLOT, contentX + FURNACE_INPUT_X, contentY + FURNACE_INPUT_Y, mouseX, mouseY);
            if (input != null) {
                return input;
            }
            DesktopSlotHit fuel = this.slotHit(context, FURNACE_FUEL_SLOT, contentX + FURNACE_FUEL_X, contentY + FURNACE_FUEL_Y, mouseX, mouseY);
            if (fuel != null) {
                return fuel;
            }
            return this.slotHit(context, FURNACE_RESULT_SLOT, contentX + FURNACE_RESULT_X, contentY + FURNACE_RESULT_Y, mouseX, mouseY);
        }

        private void renderSlot(DesktopRenderContext<AbstractFurnaceMenu, Void> context, int containerSlot, int x, int y) {
            Slot slot = containerSlot(context.containerSlots(), containerSlot);
            if (slot != null) {
                context.slot(slot, x, y);
            }
        }

        private @Nullable DesktopSlotHit slotHit(
            DesktopSlotContext<AbstractFurnaceMenu, Void> context,
            int containerSlot,
            int x,
            int y,
            double mouseX,
            double mouseY
        ) {
            Slot slot = containerSlot(context.containerSlots(), containerSlot);
            int slotId = slot == null ? -1 : context.menuSlotId(slot);
            return slotId >= 0 && context.contains(mouseX, mouseY, x - 1, y - 1, SLOT_SIZE, SLOT_SIZE)
                ? DesktopSlotHit.of(slotId, x, y)
                : null;
        }
    }

    private static final class SmithingWindowState {
        private final CyclingSlotBackground templateIcon = new CyclingSlotBackground(SMITHING_TEMPLATE_SLOT);
        private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(SMITHING_BASE_SLOT);
        private final CyclingSlotBackground additionIcon = new CyclingSlotBackground(SMITHING_ADDITION_SLOT);
        private @Nullable ArmorStand armorStandPreview;
        private ItemStack previewStack = ItemStack.EMPTY;

        private SmithingWindowState() {
        }

        private void tick(SmithingMenu menu) {
            this.templateIcon.tick(SMITHING_TEMPLATE_SPRITES);
            ItemStack templateStack = menu.getSlot(SMITHING_TEMPLATE_SLOT).getItem();
            if (templateStack.getItem() instanceof SmithingTemplateItem templateItem) {
                this.baseIcon.tick(templateItem.getBaseSlotEmptyIcons());
                this.additionIcon.tick(templateItem.getAdditionalSlotEmptyIcons());
            } else {
                this.baseIcon.tick(List.of());
                this.additionIcon.tick(List.of());
            }
        }

        private void renderSlotIcons(SmithingMenu menu, GuiGraphicsExtractor graphics, float partialTick, int leftPos, int topPos) {
            this.templateIcon.render(menu, graphics.unwrap(), partialTick, leftPos, topPos);
            this.baseIcon.render(menu, graphics.unwrap(), partialTick, leftPos, topPos);
            this.additionIcon.render(menu, graphics.unwrap(), partialTick, leftPos, topPos);
        }

        private @Nullable ArmorStand armorStandPreview(Minecraft minecraft) {
            if (this.armorStandPreview == null && minecraft.level != null) {
                ArmorStand armorStand = new ArmorStand(minecraft.level, 0.0D, 0.0D, 0.0D);
                armorStand.setNoBasePlate(true);
                armorStand.setShowArms(true);
                armorStand.setYRot(SMITHING_ARMOR_STAND_Y_ROT);
                armorStand.setXRot(25.0F);
                armorStand.setYBodyRot(armorStand.getYRot());
                armorStand.setYHeadRot(armorStand.getYRot());
                armorStand.yBodyRotO = armorStand.getYRot();
                armorStand.yHeadRotO = armorStand.getYRot();
                this.armorStandPreview = armorStand;
            }
            return this.armorStandPreview;
        }

        private void updateArmorStandPreview(Minecraft minecraft, ItemStack stack) {
            if (ItemStack.matches(this.previewStack, stack) && this.previewStack.getCount() == stack.getCount()) {
                return;
            }

            this.previewStack = stack.copy();
            ArmorStand armorStand = this.armorStandPreview(minecraft);
            if (armorStand == null) {
                return;
            }

            this.clearArmorStandPreview();
            if (stack.isEmpty()) {
                return;
            }

            ItemStack copy = stack.copy();
            if (stack.getItem() instanceof ArmorItem armorItem) {
                armorStand.setItemSlot(armorItem.getEquipmentSlot(), copy);
            } else {
                armorStand.setItemSlot(EquipmentSlot.OFFHAND, copy);
            }
        }

        private void clearArmorStandPreview() {
            ArmorStand armorStand = this.armorStandPreview;
            if (armorStand == null) {
                return;
            }

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                armorStand.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private static final class InventoryWindow {
        private final WindowKind kind;
        private final Component title;
        private int x;
        private int y;
        private int width;
        private int height;
        private int workspaceKeyboardHeight = -1;
        private final @Nullable DesktopContainerSession session;
        private final @Nullable AbstractContainerMenu legacyMenu;
        private @Nullable UUID mountedVehicleId;
        private final List<Slot> legacyContainerSlots;
        private final int legacyMinSlotX;
        private final int legacyMinSlotY;

        private boolean focused;
        private boolean persistentHidden;
        private boolean locked = !SaltsInventoryConfig.get().openUnlocked;
        private PinMode pinMode = PinMode.UNPINNED;

        private int scrollRow;
        private int merchantScroll;
        private int merchantSelectedTrade;
        private int stonecutterScroll;
        private int loomScroll;
        private @Nullable CreativeModeTab creativeSelectedTab;
        private int creativeTabPage;
        private int creativeScrollRow;
        private String creativeSearch = "";
        private final DesktopTextBoxState creativeSearchBox = new DesktopTextBoxState();
        private String jeiSelectedTabUid = "";
        private String jeiDefaultTabUid = "";
        private final DesktopTextBoxState jeiSearchBox = new DesktopTextBoxState();
        private int jeiScrollRow;
        private int instructionsPage;
        private int instructionsScroll;
        private RecipeBrowserMode jeiMode = RecipeBrowserMode.INGREDIENTS;
        private @Nullable RecipeBrowserEntry jeiFocusEntry;
        private String jeiSelectedRecipeCategoryUid = "";
        private int jeiRecipePage;
        private int jeiCategoryTabPage;
        private int jeiStationScroll;
        private List<RecipeBrowserCategory> jeiRecipeCategories = List.of();
        private List<RecipeBrowserRecipe> jeiRecipeEntries = List.of();
        private List<RecipeBrowserEntry> jeiStations = List.of();
        private final List<JeiRecipeHistoryEntry> jeiBackHistory = new ArrayList<>();
        private final List<JeiRecipeHistoryEntry> jeiForwardHistory = new ArrayList<>();
        private @Nullable RecipeBrowserView recipeBrowserView;
        private String anvilName = "";
        private final DesktopTextBoxState anvilNameBox = new DesktopTextBoxState();
        private String anvilLastInputName = "";
        private boolean anvilNameDirty;
        private @Nullable String pendingAnvilName;
        private @Nullable Holder<MobEffect> beaconPrimary;
        private @Nullable Holder<MobEffect> beaconSecondary;
        private boolean beaconSelectionDirty;
        private @Nullable EnchantmentBookState enchantmentBookState;
        private @Nullable SmithingWindowState smithingState;
        private @Nullable RecipeBookComponent recipeBook;
        private int recipeBookX;
        private int recipeBookY;
        private int recipeBookSyntheticWidth = Integer.MIN_VALUE;
        private int recipeBookSyntheticHeight = Integer.MIN_VALUE;
        private @Nullable DesktopWindowDefinition<?, ?> apiDefinition;
        private @Nullable DesktopWindowAttachment apiAttachment;
        private List<DesktopBuiltinAttachment> builtinAttachments = List.of();
        private @Nullable DesktopBuiltinAttachment exclusiveBuiltinAttachment;
        private @Nullable Object apiState;
        private @Nullable Object apiModel;
        private @Nullable String apiViewKey;
        private final UUID apiInstanceId = UUID.randomUUID();
        private @Nullable DesktopWindowHandle apiHandle;
        private volatile boolean apiDisposed;
        private boolean apiClosedDelivered;
        private DesktopWindowState apiLastState;
        private long apiInputRevision;
        private long apiPressCaptureRevision;
        private String apiUnavailableKey = "";
        private DesktopWindowEnvironment apiEnvironment;
        private DesktopWindowSize apiInitialSize;
        private List<DesktopPopup> apiPopups = List.of();
        private List<com.salts_inventory_update.api.client.desktop.DesktopSurfaceControl> apiSurfaceControls = List.of();
        private @Nullable DesktopWindowControl apiControlFocus;
        private boolean companionHidden;
        private DesktopWindowTasks apiTasks;
        private DesktopWindowSurface apiSurface = DesktopWindowSurface.SALT;
        private DesktopChromeMetrics apiChrome = DesktopChromeMetrics.SALT;
        private @Nullable DesktopWindowDecoration apiDecoration;

        private InventoryWindow(WindowKind kind, Component title, int x, int y, int width, int height) {
            this(kind, title, x, y, width, height, null, null, List.of(), 0, 0);
        }

        private InventoryWindow(WindowKind kind, Component title, int x, int y, int width, int height, @Nullable DesktopContainerSession session) {
            this(kind, title, x, y, width, height, session, null, List.of(), 0, 0);
        }

        private InventoryWindow(
            WindowKind kind,
            Component title,
            int x,
            int y,
            int width,
            int height,
            @Nullable DesktopContainerSession session,
            @Nullable AbstractContainerMenu legacyMenu,
            List<Slot> legacyContainerSlots,
            int legacyMinSlotX,
            int legacyMinSlotY
        ) {
            this.kind = kind;
            this.title = title;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.session = session;
            this.legacyMenu = legacyMenu;
            this.legacyContainerSlots = List.copyOf(legacyContainerSlots);
            this.legacyMinSlotX = legacyMinSlotX;
            this.legacyMinSlotY = legacyMinSlotY;
        }

        private String debugName() {
            String backing = this.session == null ? this.legacyMenu == null ? "local" : "legacy:" + this.legacyMenu.containerId : "session:" + this.session.sessionId();
            return this.kind + "/" + backing + "/" + this.title.getString();
        }

        private @Nullable String stateKey() {
            if (this.session != null && !this.session.sourceKey().isEmpty()) {
                String legacy = this.genericLegacyStateKey();
                if (legacy != null) return legacy + ":menu:" + BuiltInRegistries.MENU.getKey(safeMenuType(this.session.menu()));
                return "source:" + this.session.sourceKey();
            }
            if (this.session == null && this.legacyMenu == null) {
                return switch (this.kind) {
                    case INVENTORY -> "local:inventory";
                    case CREATIVE -> "local:creative";
                    case CHARACTER -> "local:character";
                    case JEI -> "local:jei";
                    case INSTRUCTIONS -> "local:instructions";
                    case CLIENT_API -> this.apiViewKey;
                    case CONTAINER, RECIPE_BROWSER_VIEW -> null;
                };
            }
            if (this.legacyMenu != null) {
                return "legacy:" + this.legacyMenu.getType() + ":" + this.title.getString();
            }
            return null;
        }

        private @Nullable String genericLegacyStateKey() {
            if (this.kind != WindowKind.CONTAINER || this.apiDefinition != null || this.session == null
                || this.session.sourceKey().isEmpty() || safeMenuType(this.session.menu()) == null) return null;
            return "source:" + this.session.sourceKey();
        }

        private int contentX() {
            return this.x + this.apiSurface.insets().left();
        }

        private int contentY() {
            return this.y + this.apiSurface.insets().top();
        }

        private boolean contains(double mouseX, double mouseY) {
            if (this.apiDefinition != null && this.apiSurface.mode() == DesktopSurfaceMode.MOD_OWNED) {
                return this.apiSurface.hitRole(this.x, this.y, this.width, this.height,
                    mouseX, mouseY) != DesktopHitRole.NONE;
            }
            int visibleHeight = this.height;
            if (InventoryDesktopScreen.contains(mouseX, mouseY, this.x, this.y, this.width, visibleHeight)) {
                return true;
            }

            if (this.kind != WindowKind.CREATIVE) {
                if (this.kind != WindowKind.JEI) {
                    return false;
                }

                int topTabsWidth = this.jeiMode == RecipeBrowserMode.INGREDIENTS
                    ? this.width - JEI_RECIPE_BORDER_PADDING * 2
                    : InventoryDesktopScreen.jeiRecipeTopTabsWidth(this);
                if (this.jeiMode != RecipeBrowserMode.INGREDIENTS && InventoryDesktopScreen.jeiRecipeHasCategoryTabPages(this)) {
                    topTabsWidth = Math.max(topTabsWidth, this.width - JEI_RECIPE_BORDER_PADDING);
                }
                if (topTabsWidth > 0
                    && InventoryDesktopScreen.contains(mouseX, mouseY, InventoryDesktopScreen.jeiRecipeTopTabsX(this), InventoryDesktopScreen.jeiRecipeTopTabsY(this), topTabsWidth, JEI_RECIPE_TAB_SIZE)) {
                    return true;
                }

                if (this.jeiMode == RecipeBrowserMode.INGREDIENTS) {
                    return false;
                }

                JeiRecipeButtonRect historyButton = InventoryDesktopScreen.jeiRecipeHistoryButtonRect(this);
                if (InventoryDesktopScreen.contains(mouseX, mouseY, historyButton.x(), historyButton.y(), historyButton.width(), historyButton.height())) {
                    return true;
                }

                JeiRecipeButtonRect optionButtons = InventoryDesktopScreen.jeiRecipeOptionButtonBackgroundRect(this);
                if (InventoryDesktopScreen.contains(mouseX, mouseY, optionButtons.x(), optionButtons.y(), optionButtons.width(), optionButtons.height())) {
                    return true;
                }

                int stationTabsHeight = InventoryDesktopScreen.jeiRecipeStationTabsHeight(this);
                return stationTabsHeight > 0
                    && InventoryDesktopScreen.contains(mouseX, mouseY, InventoryDesktopScreen.jeiRecipeStationTabsX(this), InventoryDesktopScreen.jeiRecipeStationTabsY(this), JEI_RECIPE_STATION_TAB_SIZE, stationTabsHeight);
            }

            int tabsX = InventoryDesktopScreen.creativeContentX(this) + CREATIVE_TAB_X_OFFSET;
            int tabsWidth = CREATIVE_TAB_WIDTH * CREATIVE_TABS_PER_ROW;
            return InventoryDesktopScreen.contains(mouseX, mouseY, tabsX, InventoryDesktopScreen.creativeTopTabsY(this), tabsWidth, CREATIVE_TAB_HEIGHT)
                || InventoryDesktopScreen.contains(mouseX, mouseY, tabsX, InventoryDesktopScreen.creativeBottomTabsY(this), tabsWidth, CREATIVE_TAB_HEIGHT);
        }

        private boolean isTopBar(double mouseX, double mouseY) {
            return this.apiSurface.mode() == DesktopSurfaceMode.SALT
                && InventoryDesktopScreen.contains(mouseX, mouseY, this.x, this.y, this.width, this.apiChrome.titleBarHeight());
        }

        private boolean resizeGripAt(double mouseX, double mouseY) {
            return this.apiSurface.mode() == DesktopSurfaceMode.SALT
                && InventoryDesktopScreen.contains(
                    mouseX,
                    mouseY,
                    this.x + this.width - this.apiChrome.resizeGripSize() - 1,
                    this.y + this.height - this.apiChrome.resizeGripSize() - 1,
                    this.apiChrome.resizeGripSize(),
                    this.apiChrome.resizeGripSize()
                );
        }

        private List<Slot> containerSlots() {
            if (this.session != null) {
                return this.session.containerSlots();
            }

            return this.legacyContainerSlots;
        }

        private int containerMinSlotX() {
            if (this.session != null) {
                return this.session.minSlotX();
            }

            return this.legacyMinSlotX;
        }

        private int containerMinSlotY() {
            if (this.session != null) {
                return this.session.minSlotY();
            }

            return this.legacyMinSlotY;
        }

        private @Nullable AbstractContainerMenu containerMenu() {
            if (this.session != null) {
                return this.session.menu();
            }

            return this.legacyMenu;
        }

        private int sessionId() {
            return this.kind == WindowKind.CLIENT_API ? Integer.MIN_VALUE : this.session == null ? LEGACY_MENU_SESSION : this.session.sessionId();
        }

        private EnchantmentBookState enchantmentBookState() {
            if (this.enchantmentBookState == null) {
                this.enchantmentBookState = new EnchantmentBookState();
            }

            return this.enchantmentBookState;
        }

        private SmithingWindowState smithingState() {
            if (this.smithingState == null) {
                this.smithingState = new SmithingWindowState();
            }

            return this.smithingState;
        }

        private @Nullable SlotHit gridSlotAt(SlotGridLayout layout, List<Slot> slots, AbstractContainerMenu menu,
                                             int sessionId, double mouseX, double mouseY) {
            this.scrollRow = clamp(this.scrollRow, 0, layout.maxScrollRow());
            int index = layout.indexAt(mouseX - this.contentX(), mouseY - this.contentY(), this.scrollRow, slots.size());
            if (index < 0) return null;
            Slot slot = slots.get(index);
            return SlotHit.resolve(slot, this.contentX() + layout.x(index),
                this.contentY() + layout.y(index, this.scrollRow), menu, sessionId);
        }

        private @Nullable SlotHit slotAt(InventoryDesktopScreen screen, double mouseX, double mouseY) {
            if (!this.builtinAttachments.isEmpty() && screen.attachedRecipeBookContains(this, mouseX, mouseY)) return null;
            var activeAttachments = screen.builtinAttachments(this);
            for (int i = activeAttachments.size() - 1; i >= 0; i--) {
                var attachment = activeAttachments.get(i);
                var context = screen.apiContext(this, null, (int) mouseX, (int) mouseY);
                var embedded = attachment.embeddedSlotAt(context, mouseX, mouseY);
                if (embedded != null) {
                    var owned = screen.session(embedded.sessionId());
                    if (owned != null && DesktopClientApi.embeddedSessionHandler(owned.menu()) != null) {
                        Slot nativeSlot = DesktopMenuBindings.slot(owned.menu(), embedded.hit().menuSlotId());
                        if (nativeSlot != null) return new SlotHit(nativeSlot, embedded.hit().menuSlotId(), embedded.hit().x(), embedded.hit().y(), owned.menu(), owned.sessionId());
                    }
                }
                DesktopSlotHit hit = attachment.slotAt(context, mouseX, mouseY);
                if (hit != null) {
                    AbstractContainerMenu menu = (AbstractContainerMenu) context.model();
                    Slot slot = DesktopMenuBindings.slot(menu, hit.menuSlotId());
                    if (slot != null) return new SlotHit(slot, hit.menuSlotId(), hit.x(), hit.y(), menu, context.sessionId());
                }
                if (attachment.occludes(context, mouseX, mouseY)) return null;
            }
            if (this.kind == WindowKind.INVENTORY) {
                List<Slot> slots = screen.mainInventorySlots();
                SlotGridLayout layout = screen.storageLayout(this, virtualSlotCount(slots.size()));
                SlotHit hit = this.gridSlotAt(layout, slots, screen.playerMenu(), DesktopPackets.PLAYER_MENU_SESSION, mouseX, mouseY);
                return hit != null ? hit : screen.inventoryHotbarSlotAt(this, mouseX, mouseY);
            } else if (this.kind == WindowKind.CONTAINER) {
                AbstractContainerMenu menu = this.containerMenu();
                if (menu == null) {
                    return null;
                }

                List<Slot> slots = this.containerSlots();
                if (this.session != null && this.session.isMountSession()) {
                    return screen.mountSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (this.apiDefinition != null) {
                    return screen.apiSlotAt(this, mouseX, mouseY);
                }
                if (menu instanceof AbstractFurnaceMenu) {
                    return screen.furnaceSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof CraftingMenu craftingMenu) {
                    return screen.craftingTableSlotAt(this, craftingMenu, mouseX, mouseY);
                }
                if (menu instanceof AnvilMenu) {
                    return screen.anvilSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof CrafterMenu) {
                    return screen.crafterSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof BeaconMenu) {
                    return screen.beaconSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof BrewingStandMenu) {
                    return screen.brewingSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof CartographyTableMenu) {
                    return screen.cartographySlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof SmithingMenu) {
                    return screen.smithingSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof GrindstoneMenu) {
                    return screen.grindstoneSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof StonecutterMenu) {
                    return screen.stonecutterSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof LoomMenu) {
                    return screen.loomSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof EnchantmentMenu) {
                    return screen.enchantmentSlotAt(this, slots, menu, mouseX, mouseY);
                }
                if (menu instanceof DesktopMerchantAccess) {
                    return screen.merchantSlotAt(this, slots, menu, mouseX, mouseY);
                }

                if (screen.isResizableStorageWindow(this)) {
                    return this.gridSlotAt(screen.storageLayout(this, slots.size()), slots, menu, this.sessionId(), mouseX, mouseY);
                }

                int minX = this.containerMinSlotX();
                int minY = this.containerMinSlotY();
                for (Slot slot : slots) {
                    int slotX = this.contentX() + slot.x - minX;
                    int slotY = this.contentY() + slot.y - minY;
                    if (InventoryDesktopScreen.contains(mouseX, mouseY, slotX - 1, slotY - 1, SLOT_SIZE, SLOT_SIZE)) {
                        return SlotHit.resolve(slot, slotX, slotY, menu, this.sessionId());
                    }
                }
            } else if (this.kind == WindowKind.CREATIVE) {
                SlotHit hotbarHit = screen.creativeHotbarSlotAt(this, mouseX, mouseY);
                return hotbarHit != null ? hotbarHit : screen.creativeInventorySlotAt(this, mouseX, mouseY);
            } else if (this.kind == WindowKind.CHARACTER) {
                AbstractContainerMenu playerMenu = screen.playerMenu();
                int contentX = characterContentX(this);
                int contentY = characterContentY(this);
                int armorX = contentX + CHARACTER_ARMOR_X;
                int armorY = contentY + CHARACTER_ARMOR_Y;
                for (int i = 0; i < 4; i++) {
                    int slotIndex = 5 + i;
                    int slotY = armorY + i * SLOT_SIZE;
                    if (slotIndex < playerMenu.slots.size()
                        && InventoryDesktopScreen.contains(mouseX, mouseY, armorX - 1, slotY - 1, SLOT_SIZE, SLOT_SIZE)) {
                        return new SlotHit(playerMenu.slots.get(slotIndex), slotIndex, armorX, slotY, playerMenu, DesktopPackets.PLAYER_MENU_SESSION);
                    }
                }

                SlotHit offhandHit = screen.characterOffhandSlotAt(this, mouseX, mouseY);
                if (offhandHit != null) {
                    return offhandHit;
                }

                int craftX = contentX + CHARACTER_CRAFT_X;
                int craftY = contentY + CHARACTER_CRAFT_Y;
                int[] slotIndexes = {1, 2, 3, 4, 0};
                int[] slotXs = {craftX, craftX + SLOT_SIZE, craftX, craftX + SLOT_SIZE, contentX + CHARACTER_CRAFT_RESULT_X};
                int[] slotYs = {craftY, craftY, craftY + SLOT_SIZE, craftY + SLOT_SIZE, contentY + CHARACTER_CRAFT_RESULT_Y};
                for (int i = 0; i < slotIndexes.length; i++) {
                    if (slotIndexes[i] < playerMenu.slots.size()
                        && InventoryDesktopScreen.contains(mouseX, mouseY, slotXs[i] - 1, slotYs[i] - 1, SLOT_SIZE, SLOT_SIZE)) {
                        return new SlotHit(playerMenu.slots.get(slotIndexes[i]), slotIndexes[i], slotXs[i], slotYs[i], playerMenu, DesktopPackets.PLAYER_MENU_SESSION);
                    }
                }
            }

            return null;
        }
    }
}
