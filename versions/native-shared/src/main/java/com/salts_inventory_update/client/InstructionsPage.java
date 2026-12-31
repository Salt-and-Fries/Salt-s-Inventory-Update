package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;

import com.salts_inventory_update.api.client.desktop.DesktopHelpPage;

/** Shared guide content. Resolve live key names at layout time, even for a cached page. */
record InstructionsPage(InstructionsIcon icon, String iconText, String title, List<InstructionsSection> sections) {
    enum InstructionsIcon {
        DESKTOP, CONTROLS, ITEMS, ARRANGE, BUTTONS, MORE_BUTTONS, SORT, SORT_SOURCES, INVENTORY,
        SETTINGS_START, SETTINGS_LAYOUT, SETTINGS_PINS, SETTINGS_BEHAVIOR, SETTINGS_ADVANCED, JEI, CUSTOM
    }

    private static final InstructionsPage DESKTOP = new InstructionsPage(InstructionsIcon.DESKTOP, "Welcome", List.of(
        InstructionsSection.text("Your inventory, as windows",
            "Inventory, crafting, and containers can stay open together as movable windows.",
            "Open several chests to move items between them without closing the desktop."),
        InstructionsSection.text("Start here",
            "Use Next to tour the controls and settings. Scroll longer pages for more details.",
            "Run /saltsinventory help to reopen this guide; /saltsinventory config opens settings.")
    ));
    private static final InstructionsPage CONTROLS = new InstructionsPage(InstructionsIcon.CONTROLS, "Open and close", List.of(
        InstructionsSection.binds("Current keys (rebind in Controls)",
            InstructionsLine.key(Metrics::inventoryKey, "Toggle the inventory window; while riding a storage entity, toggle its container with it."),
            InstructionsLine.key(Metrics::characterKey, "Toggle the Character window for armor, offhand, and crafting."),
            InstructionsLine.key(Metrics::browserKey, "Toggle the recipe browser window, if a browser is installed.")),
        InstructionsSection.binds("Leave the desktop",
            InstructionsLine.inventoryHold("Close all windows after the configured hold time."),
            InstructionsLine.bind("Esc", "Close the desktop."),
            InstructionsLine.mouseFocus("Switch between cursor and camera or hotbar control."))
    ));
    private static final InstructionsPage ITEMS = new InstructionsPage(InstructionsIcon.ITEMS, "Move items", List.of(
        InstructionsSection.text("Familiar slot controls",
            "Left-click picks up or places a stack; right-click handles half a stack or places one item.",
            "Drag left to divide a held stack; drag right to place one per slot. Double-click collects matching items across windows.",
            "Shift-click quick-moves items toward the focused window when it can receive them."),
        InstructionsSection.text("World and windows",
            "Interact with a block to open its container beside your other windows.",
            "Only visible, active windows accept normal item interactions.")
    ));
    private static final InstructionsPage ARRANGE = new InstructionsPage(InstructionsIcon.ARRANGE, "Arrange windows", List.of(
        InstructionsSection.text("Move and resize",
            "Unlock a window, then drag its title bar to move it.",
            "With Allow Resizing on, drag the bottom-right corner of a supported unlocked window.",
            "Window Snapping trims extra empty space when resizing ends."),
        InstructionsSection.text("Keep your layout",
            "Pin a window to remember its position. Lock it to prevent movement or resizing.",
            "Container windows can remain open together for sorting and crafting.")
    ));
    private static final InstructionsPage BUTTONS = new InstructionsPage(InstructionsIcon.BUTTONS, "Window buttons", List.of(
        InstructionsSection.binds("Title bar",
            InstructionsLine.control(WindowControl.FOCUS, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Focus a window with this button or double-click its empty background. Green corners show the current focus."
                : "Focus: target for eligible Shift-click transfers and force sorting."),
            InstructionsLine.control(WindowControl.PIN, "Pin: keep or release this window position."),
            InstructionsLine.control(WindowControl.LOCK, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Lock keeps the current position and size. Use More to reset a window."
                : "Lock: prevent dragging and resizing; may reset position and size."),
            InstructionsLine.control(WindowControl.ELLIPSIS, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Open More with F10. Move with Tab, arrows or the D-pad. Choose with Enter, Space or Confirm. Escape or Back exits."
                : "More Controls: find buttons that do not fit on the title bar."))
    ));
    private static final InstructionsPage MORE_BUTTONS = new InstructionsPage(InstructionsIcon.MORE_BUTTONS, "More window buttons", List.of(
        InstructionsSection.binds("Title bar or More Controls",
            InstructionsLine.control(WindowControl.LINK, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Click windows to add or remove them. Shift-click another group to merge. Choose Done at the top or press Esc to finish."
                : "Click Link, then a highlighted window, to open and close them together."),
            InstructionsLine.control(WindowControl.CLOSE, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Close also closes linked windows. Choose Maximize under More to open the original screen."
                : "Close: close this window and any linked windows. Hold the quick-move modifier to maximize a container in its original UI.")),
        InstructionsSection.text("Top screen tab", "Hover at the top center to reveal Close All. In the original container UI, use Return or tap Inventory to restore your windows. Hold Inventory in either view to close the workspace."),
        InstructionsSection.text("Mounted storage",
            "While riding a chest boat or another inventory entity, its window and your inventory open and close together.")
    ));
    private static final InstructionsPage SORT = new InstructionsPage(InstructionsIcon.SORT, "Sort into open containers", List.of(
        InstructionsSection.binds("The sort button",
            InstructionsLine.control(WindowControl.SORT_WINDOWS, com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Transfer into open storage, including your open Inventory. Hotbar and equipment stay out."
                : "Click to transfer items into other open storage windows."),
            InstructionsLine.control(WindowControl.SORT_INVENTORY, "Sort this inventory: merge matching stacks and group valuables, equipment, supplies and blocks. Bulk terrain goes last. Hotbar and equipment slots stay in place.")),
        InstructionsSection.text("Normal click",
            "Moves items only into storage already holding the same item type.",
            "Unmatched items and anything that does not fit stay in the source."),
        InstructionsSection.text("Hold Shift and click",
            "Tries exact items, then shared item tags, then focused storage, then empty storage windows.",
            "Full destinations are skipped; remaining items stay in the source.")
    ));
    private static final InstructionsPage SORT_SOURCES = new InstructionsPage(InstructionsIcon.SORT_SOURCES, "What sorting moves", List.of(
        InstructionsSection.text("Source slots",
            "Inventory sorting uses main inventory slots, not hotbar, armor, offhand, or crafting.",
            "A storage window sorts its own storage slots. Furnaces sort output only; brewing stands sort bottles, including during brewing."),
        InstructionsSection.text("Destinations",
            "Only other visible storage windows receive items.",
            com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Open Inventory can receive items after eligible storage. Processing windows cannot."
                : "The inventory and processing windows never receive sorted items.")
    ));
    private static final InstructionsPage INVENTORY = new InstructionsPage(InstructionsIcon.INVENTORY, "Inventory and hotbar", List.of(
        InstructionsSection.text("Character and hotbar",
            "The Character window holds armor, offhand, and personal crafting slots.",
            "Enable Return Hotbar to Inventory to place the hotbar below Inventory and Creative, and offhand in Character."),
        InstructionsSection.text("Extra slots",
            "Enable Expandable Inventory to show an add-slot button in Inventory or Creative.",
            "Spend the displayed XP level cost to buy a slot; turning the option off only hides the button.")
    ));
    private static final InstructionsPage SETTINGS_START = new InstructionsPage(InstructionsIcon.SETTINGS_START, "Settings: essentials", List.of(
        InstructionsSection.text("Open settings",
            "Use /saltsinventory config or the mod-list Config button. Scroll the settings page for more options."),
        InstructionsSection.text("Gameplay",
            "Enable the Mod: switch between Salt windows and vanilla inventory screens.",
            "Expandable Inventory: show the XP-priced add-slot control.",
            "Return Hotbar to Inventory: move hotbar below inventory and offhand into Character.",
            "Reset Defaults restores the settings shown on the config screen.")
    ));
    private static final InstructionsPage SETTINGS_LAYOUT = new InstructionsPage(InstructionsIcon.SETTINGS_LAYOUT, "Settings: layout", List.of(
        InstructionsSection.text("New windows",
            "Window Opening Style: choose Top Outside, Around the Inventory, or Vintage Story placement.",
            "Open Unlocked: new windows start movable unless a saved lock state exists."),
        InstructionsSection.text("Geometry",
            "Allow Resizing: resize supported unlocked windows.",
            "Enable Window Snapping: trim unused space after a resize.",
            com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                ? "Choose Reset under More to restore default position, size and scrolling. The pin and lock stay as they were."
                : "Reset Locked Windows: restore default position and size when locking.")
    ));
    private static final InstructionsPage SETTINGS_PINS = new InstructionsPage(InstructionsIcon.SETTINGS_PINS, "Settings: pins", List.of(
        InstructionsSection.text("Pin options", "Global Pins: share player and other non-block layouts across worlds; block containers keep local layouts."),
        InstructionsSection.text("Saved positions", "Pin keeps a window at its saved position.")
    ));
    private static final InstructionsPage SETTINGS_BEHAVIOR = new InstructionsPage(InstructionsIcon.SETTINGS_BEHAVIOR, "Settings: behavior", List.of(
        InstructionsSection.text("Opening and closing", "Persistent Windows: hide on Esc, then restore on the next opening. Close All or holding Inventory closes the workspace.", "Open Inventory When Containers Are Opened: show inventory alongside visible containers.", "Inventory Hold Close-All Time: set the hold duration; the top tab shows progress after one quarter of it.")
    ));
    private static final InstructionsPage SETTINGS_ADVANCED = new InstructionsPage(InstructionsIcon.SETTINGS_ADVANCED, "Settings: compatibility", List.of(
        InstructionsSection.text("Modded menus",
            "Force Containers as Windows: choose registered menu types that should use Salt windows.",
            "Use Clear Forced in that list to remove your overrides.",
            "Registered inventory integrations can open beside vanilla containers."),
        InstructionsSection.text("Troubleshooting",
            "Enable Detailed Console Logs adds verbose desktop and network diagnostics.",
            "Some features require Salt desktop support on the server.")
    ));
    private static final InstructionsPage JEI = new InstructionsPage(InstructionsIcon.JEI, "Recipe browser", List.of(
        InstructionsSection.binds("When a recipe browser provider is installed",
            RecipeShelves.ATTACHED_TO_WINDOWS
                ? InstructionsLine.text("Open either shelf with its edge tab. Drag the inner edge to resize it. Closing the last window hides the shelves and keeps their layout.")
                : InstructionsLine.key(Metrics::browserKey, "Toggle the browser window."),
            InstructionsLine.binds(List.of("R", "U"), "Default recipe and use keys. Check your browser controls for changes.")),
        InstructionsSection.text("Browse and craft",
            "Search ingredients, recipes, uses, favorites, and recent items.",
            "Move Items fills compatible Salt crafting windows when ingredients are available.")
    ));

    private static final List<InstructionsSection> CONTROLS_WITHOUT_JEI_SECTIONS = List.of(
        InstructionsSection.binds("Current keys (rebind in Controls)",
            InstructionsLine.key(Metrics::inventoryKey, "Toggle inventory; while riding storage, toggle its container with it."),
            InstructionsLine.key(Metrics::characterKey, "Toggle Character for armor, offhand, and crafting.")),
        InstructionsSection.binds("Leave the desktop",
            InstructionsLine.inventoryHold("Close all windows after the configured hold time."),
            InstructionsLine.bind("Esc", "Close the desktop."),
            InstructionsLine.mouseFocus("Switch between cursor and camera or hotbar control."))
    );

    private static final List<InstructionsPage> BUILT_INS = List.of(
        DESKTOP, CONTROLS, ITEMS, ARRANGE, BUTTONS, MORE_BUTTONS, SORT, SORT_SOURCES, INVENTORY,
        SETTINGS_START, SETTINGS_LAYOUT, SETTINGS_PINS, SETTINGS_BEHAVIOR, SETTINGS_ADVANCED
    );

    private InstructionsPage(InstructionsIcon icon, String title, List<InstructionsSection> sections) {
        this(icon, "", title, sections);
    }

    private InstructionsPage(DesktopHelpPage page) {
        this(InstructionsIcon.CUSTOM, page.iconText(), page.title(), page.sections().stream()
            .map(section -> new InstructionsSection(section.title(),
                section.lines().stream().map(InstructionsLine::text).toList()))
            .toList());
    }

    List<InstructionsSection> sections(boolean recipeBrowserInstalled) {
        return this == CONTROLS && (!recipeBrowserInstalled || RecipeShelves.ATTACHED_TO_WINDOWS)
            ? CONTROLS_WITHOUT_JEI_SECTIONS : this.sections;
    }

    record Metrics(int contentWidth, Font font, Language language, long resourceRevision,
                   String inventoryKey, String mouseFocusKey, String characterKey, String browserKey) {
        static Metrics current(int width, Font font, long revision) {
            return new Metrics(width, font, Language.getInstance(), revision,
                WindowedInventoryClient.inventoryKeyName(), WindowedInventoryClient.mouseFocusKeyName(),
                WindowedInventoryClient.characterWindowKey().getTranslatedKeyMessage().getString(),
                RecipeShelves.ATTACHED_TO_WINDOWS ? ""
                    : net.minecraft.network.chat.Component.keybind("key.salts_inventory_update.jei_window").getString());
        }
    }

    @FunctionalInterface
    interface PageMeasure {
        InstructionsBody measure(InstructionsPage page, Metrics metrics, boolean browserInstalled);
    }

    record Layout(Metrics metrics, List<InstructionsPage> pages,
                  List<InstructionsBody> bodies, int maximumHeight) { }

    /** A screen retains one immutable rendering of its current extension snapshot. */
    static final class Guide {
        private List<DesktopHelpPage> extensions = List.of();
        private boolean hasBrowser;
        private List<InstructionsPage> pages = BUILT_INS;
        private @Nullable Layout layout;

        List<InstructionsPage> pages(boolean browserInstalled, List<DesktopHelpPage> registered) {
            if (hasBrowser != browserInstalled || !extensions.equals(registered)) {
                List<InstructionsPage> updated = new ArrayList<>(BUILT_INS);
                if (browserInstalled) updated.add(JEI);
                for (DesktopHelpPage page : registered) updated.add(new InstructionsPage(page));
                pages = List.copyOf(updated);
                extensions = List.copyOf(registered);
                hasBrowser = browserInstalled;
                layout = null;
            }
            return pages;
        }

        Layout layout(Metrics metrics, PageMeasure measure) {
            if (layout == null || !metrics.equals(layout.metrics())) {
                var bodies = new ArrayList<InstructionsBody>(pages.size());
                int maximum = 0;
                for (InstructionsPage page : pages) {
                    var body = measure.measure(page, metrics, hasBrowser);
                    bodies.add(body);
                    maximum = Math.max(maximum, body.height());
                }
                layout = new Layout(metrics, pages, List.copyOf(bodies), maximum);
            }
            return layout;
        }
    }

    record InstructionsSection(String title, List<InstructionsLine> lines) {
        private static InstructionsSection text(String title, String... lines) {
            return new InstructionsSection(title, Arrays.stream(lines).map(InstructionsLine::text).toList());
        }

        private static InstructionsSection binds(String title, InstructionsLine... lines) {
            return new InstructionsSection(title, List.of(lines));
        }
    }

    record InstructionsLine(Function<Metrics, List<String>> bindings, @Nullable WindowControl control, String text) {
        private static InstructionsLine text(String text) {
            return new InstructionsLine(metrics -> List.of(), null, text);
        }

        private static InstructionsLine bind(String bind, String text) {
            return binds(List.of(bind), text);
        }

        private static InstructionsLine binds(List<String> binds, String text) {
            return new InstructionsLine(metrics -> binds, null, text);
        }

        private static InstructionsLine key(Function<Metrics, String> label, String text) {
            return new InstructionsLine(metrics -> List.of(label.apply(metrics)), null, text);
        }

        private static InstructionsLine inventoryHold(String text) {
            return key(metrics -> "Hold " + metrics.inventoryKey(), text);
        }

        private static InstructionsLine mouseFocus(String text) {
            return key(Metrics::mouseFocusKey, text);
        }

        private static InstructionsLine control(WindowControl control, String text) {
            return new InstructionsLine(metrics -> List.of(), control, text);
        }

        List<String> resolvedBinds(Metrics metrics) {
            return bindings.apply(metrics);
        }
    }
}
