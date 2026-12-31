# Shared artwork and textures

**Edit production textures in `artwork/shared-resources/`.** One file is shared by every supported Minecraft version and loader of its mod. The old per-version texture copies have been removed.

| Mod | Editable texture folder |
| --- | --- |
| Core | `shared-resources/core/assets/salts_inventory_update/textures/` |
| Controlify | `shared-resources/controlify/assets/salts_inventory_controlify/textures/` |
| Compatibility | `shared-resources/compatibility/` — add extension-owned textures under `assets/<namespace>/textures/` |

For example, Core's window buttons are now edited in:

```
artwork/shared-resources/core/assets/salts_inventory_update/textures/gui/window_controls.png
```

Controlify's editable wheel sprites and their existing PDN original are together in:

```
artwork/shared-resources/controlify/assets/salts_inventory_controlify/textures/gui/contextual/wheel/
```

`textures/gui/desktop_top_tab.png` contains the dropdown's normal, hovered and pressed frames, stacked vertically at 96 × 32 pixels each.

For Minecraft 1.21.1, override these files under `assets/salts_inventory_update/textures/gui/` in a resource pack. Keep the original dimensions and transparency.

| File | Layout |
| --- | --- |
| `window_controls_management.png` | 154 × 33 pixels. Each 11 × 11 cell is a button. Rows are normal, hovered and pressed. The first twelve columns follow `window_controls_native_view.png`, including Sort this inventory (ascending bars) in the second column, followed by Maximize and Reset. |
| `window_focus_corners.png` | 32 × 8 pixels. Four 8 × 8 cells from left to right show the top left, top right, bottom left and bottom right corners. |

Other Minecraft versions still use `window_controls_native_view.png` with 13 columns and 3 rows of 11 × 11 pixel sprites.

The compact character window's crafting arrow has its own editable **16 × 16 pixel RGBA PNG**:

```
artwork/shared-resources/core/assets/salts_inventory_update/textures/gui/character_crafting_arrow.png
```

Keep its transparent background and 16 × 16 canvas. Every Core version and loader draws it at native GUI size between the character window's crafting grid and output, with two GUI pixels of clearance on each side. Other container arrows keep their existing atlas sprites. Edit the PNG directly; builds do not regenerate it.

Save the PNG, then run `./gradlew build` (Windows: `.\gradlew.bat build`) to rebuild all release JARs. Individual module builds work too; for example `:26.3:fabric:build` rebuilds only that Core target. Gradle tracks these resource folders as inputs, so editing a shared PNG invalidates the affected resource/JAR tasks automatically. Source JARs use the same resource inputs. You do not need to copy a file between versions or loaders.

Only the owning mod packages its shared folder. Core textures are not copied into Compatibility or Controlify. Public resource identifiers and atlas coordinates have not changed. Preserve the expected atlas size/layout when editing a sheet. `.pdn` files and the empty-folder marker are excluded from runtime resources; export a PNG after editing a PDN. Builds do not regenerate or overwrite manually edited artwork.

Compatibility currently uses the installed third-party mods' native textures. Those keep their native version-specific designs, including AE2's legacy and modern artwork. Salt-owned extension PNGs added later belong in the Compatibility folder above; common artwork does not force different upstream designs to become identical.

Editor references and generation originals remain outside the runtime resources: Core's `window_controls.pdn` is here, and Controlify's preserved generation originals remain in `controlify/versions/26.3/common/art-source/`. Its optional export tools now target the shared PNG folder. Do not run an export over manual PNG edits unless you intend to replace them. See [creative paging buttons](CREATIVE-BUTTONS.md) for their sheet layout and license.

Do not edit generated copies in `build/`, `dist/`, or the old version resource folders. Already installed or uploaded JARs change only after rebuilding and replacing them.

Builds run `verifySharedTextures` to prevent duplicate version-local texture sources. The focused audit is `python tools/verify-shared-textures.py --resources --jars`; run resource processing/builds before checking outputs. See [validation](../functional-tests/SHARED-TEXTURES-VALIDATION.md) for the executed scope.

## Recipe shelf controls

JEI, REI and EMI share SIU's shelf controls. Copy the PNGs you want to change from [Core's shelf folder](shared-resources/core/assets/salts_inventory_update/textures/gui/recipe_browser/shelves/) into the same path inside your resource pack.

```
pack.mcmeta
assets/salts_inventory_update/textures/gui/recipe_browser/shelves/
```

Use the [Minecraft version matching your installation](../docs/markdown/recipe-browser-shelves.md). For 1.20.1 use `"pack_format": 15` and for 1.21.1 use `"pack_format": 34`. For newer releases set `min_format` and `max_format` in the pack section. A pack covering the four newer SIU versions can use `"min_format": [75, 0], "max_format": [97, 1]`. See the exact formats below.

| Minecraft | 1.21.11 | 26.1.2 | 26.2 | 26.3 |
| --- | --- | --- | --- | --- |
| Resource format | 75.0 | 84.0 | 88.0 | 97.1 |

Keep filenames lowercase. For example, edit `tab_right_open.png` to change the button that **closes** the right shelf. The filename describes the current state. Its hover image is `tab_right_open_highlighted.png`. Both include the arrow and background. Omit files to keep their defaults.

| PNG names before the extension | Default pixels | When used |
| --- | --- | --- |
| `tab_left_open`, `tab_left_closed`, `tab_right_open`, `tab_right_closed` | 16 × 16 | Top tabs on the sides |
| `rail` | 5 × 1 | Stretches vertically along the inside edge of either side |
| `grip` | 5 × 24 | Three dots centered on top of the rail, at fixed size |
| `tab_top_closed`, `tab_bottom_closed` | 16 × 16 | Optional horizontal shelves when folded |
| `tab_top_open`, `tab_bottom_open` | 20 × 5 | Optional horizontal shelves while the edge is active |
| `rail_horizontal` | 1 × 5 | Stretches across the active horizontal edge |

Every entry except `rail_horizontal` has a separate `_highlighted` PNG. Tabs highlight on hover. The vertical rail and grip highlight together on hover and throughout a drag. Use transparent PNGs and keep the same aspect ratio at higher resolutions. Artwork fills the original hit area. The browser's own buttons, item grid and search field keep their own artwork.

Enable the pack in Minecraft's Resource Packs screen. After an edit, press **F3 + T** to reload the textures.

## Better Archeology identifying-table frame

Compatibility's 1.20.1 identifying table uses its own parchment frame:

```
artwork/shared-resources/compatibility/assets/salts_inventory_compat/textures/gui/better_archeology_window.png
```

This is an **11 x 11 RGBA nine-slice PNG**, using the public `windowNineSlice` contract: five-pixel corner regions with one stretchable middle row/column. Keep the center opaque. The same file is packaged for Fabric and Forge. The native table artwork and slots still come from Better Archeology; the fossil socket keeps its original gray styling. The frame was generated as a new parchment palette/style variant, then exported to the engine's exact sprite size. Rebuild Compatibility after edits.
