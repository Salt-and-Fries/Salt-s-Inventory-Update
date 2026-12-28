import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import javax.imageio.ImageIO;

/**
 * Hosted framebuffer inspection. Retain the two original resolutions, mark missing
 * pairs and attach source receipts. A comparison never grants visual acceptance.
 */
class FrameReview {
    static final Path ROOT = Path.of("build/atm-review");
    static final Path REPORT = ROOT.resolve("report");

    public static void main(String[] args) throws IOException {
        var files = new TreeSet<String>();
        for (var group : new String[] {"native", "desktop"}) {
            try (var stream = Files.list(ROOT.resolve(group))) {
                stream.map(path -> path.getFileName().toString())
                        .filter(name -> name.endsWith(".png") && !name.equals("harness-glow.png")).forEach(files::add);
            }
        }
        var notes = new StringBuilder("frame,observation\n");
        var sheet = new Sheet();
        var overview = new Overview();
        var skills = files.contains("magica-obelisk.png") ? LegacySkills.load() : null;
        var missing = new java.util.ArrayList<String>();
        int count = 0;
        java.util.BitSet initialOptions = null;
        for (var file : files) {
            Path left = ROOT.resolve("native").resolve(file);
            Path right = ROOT.resolve("desktop").resolve(file);
            var label = file.substring(0, file.length() - 4);
            var create = createBody(label);
            boolean attachment = label.matches("pipe-md-(item|fluid)-(extractor|attractor|filter)");
            boolean solidifier = label.matches("mgu-(xp-gauge|xpsolidifier(-active)?|jelly)");
            boolean coffee = label.matches("aa-coffee-(stalled|brewing|done)");
            boolean water = label.matches("pipe-md-fluid-(sample|refilled)");
            boolean xyTank = label.matches("xy-(tank|filled|drained)");
            boolean foundry = label.matches("pm-(foundry|large|large-ready|tanks|priority)");
            boolean drawer = label.matches("drawer-(oak_1-reopened|armory_cabinet-(filter|scrolled|reopened))");
            boolean furnace = label.equals("ori-unpowered") || label.equals("ori-smelted");
            boolean transferLabel = label.matches("tl-(itemstack|fluidstack)-(insert|extract)-reopened");
            boolean industrial = label.matches("industrial-(soul_laser_base-(stored|returned)|latex_processing_unit-(filled|processed))");
            boolean sushi = label.matches("sushi-(cooler_box-combined|fermentation_barrel-filled|rice_cooker|roller-(weighted|reopened))");
            boolean mystical = label.matches("mystical-(infuser|crafter-(loaded|jei-preview)"
                    + "|(infusion_altarnator|awakening_altarnator|enchanternator)-loaded)");
            boolean catalog = label.startsWith("mcw") && label.endsWith("-search")
                    || label.equals("regions_unexplored-search") || label.equals("deeperdarker-search");
            boolean scoped = label.equals("baobab-filter");
            boolean fluxName = label.equals("fn-gargantuan_flux_storage");
            boolean chargingPort = label.equals("er-charging") || label.equals("er-ejected");
            boolean pipe = label.matches("pipe-(item|controls|route)|mi-(solar|bronze-fill|bronze-drain|reactor-filled|tank-filled)|mi-pipe-(item|fluid)(-configured|-reopen|-cleared)?");
            boolean laserPage = label.matches("laser-filter_(tag|nbt)(-(selected|next|removed|reopen))?");
            boolean shelf = label.matches("occnet-(listed|rows|tail)");
            boolean colony = label.matches("colony-((rack|grave|building|citizen)(-stored)?|variant|gate|piston|range"
                    + "|nile|hive|brewing|crafting|furnace|result|jei-(smelting|crafting|hay)-preview)");
            boolean ars = label.matches("ars-(listed|expanded|linked|overflow|seven|(deep|reset)(-tooltip)?|tail|installed"
                    + "|(binder|curio|caster|jar|carrier)-loaded|(repository|altar)(-stored)?)");
            boolean magica = label.startsWith("magica-");
            boolean relicHint = label.matches("relics-(hint|hold|remap)");
            boolean apoth = label.matches("apoth-((ender_)?(library|gem_case)(-.+)?|(vanilla|table|raven)-fuel)");
            boolean thaum = label.startsWith("thaum-");
            boolean assembler = label.equals("ae2-arcane_assembler");
            boolean arcane = label.matches("ae2-(arcane|wireless)-vis(-low|-craft)?");
            boolean bell = files.contains("bell-seal.png") && label.startsWith("bell-");
            boolean device = label.matches("gear-(pouch|harness|mirror)(-left)?(-used)?"
                    + "|construct-((turret|advanced|rail|block|pech)(-loaded)?|target-[0-3])");
            boolean jewelry = label.startsWith("jewelry-") && !label.matches("jewelry-(guide|page)");
            boolean astralPreview = label.matches("astral-(inventory|preview|return-preview|clear-preview)");
            boolean astral = label.startsWith("astral-") && !astralPreview && !label.matches("astral-(tome|paper)");
            boolean vest = label.startsWith("vest-");
            boolean aura = label.matches("aura-(crate|stock|eye|emptied)");
            boolean station = label.matches("spells-(anvil|forge|inscription)(-(preview|crafted|next|end|top))?");
            boolean boat = label.matches("boats-([a-z]+-)?(sneak|riding|return|second|second-return)")
                || label.matches("transmitter-(open|return)");
            boolean meter = label.startsWith("meter-");
            boolean pearlRules = label.equals("pearl-rules");
            boolean utilitarian = label.matches("utilitarian-(inventory|boosted|list|recovered)");
            boolean torch = label.startsWith("torch-") && !label.endsWith("-inventory");
            boolean room = label.matches("room-(guide|preview|isolated|upgrades)");
            boolean pylon = label.matches("pylon-(harvester|infusion|interdiction|expulsion|protection)(-(disabled|area|tool))?");
            boolean pocket = label.matches("pocket-([1-4](-(up|down|load|return))?|offhand|inspect|saved)");
            boolean starlight = label.matches("starlight-(crate|catalyst(-running)?|alloy(-(coolant|running|result))?|waxed|oxidized)");
            boolean coven = label.matches("cov-(wheel|distillery)-(processing|finished)");
            boolean dyson = label.matches("dyson-((ejector|receiver)-preview|working|launched|charged|sky)");
            boolean shellWheel = label.matches("shell-(cancel|depart|return)-wheel");
            boolean belt = label.matches("toolbelt-(storage|reopened|radial)");
            boolean requester = label.matches("ae2-request-(tail-disabled|tail-restored|return)");
            boolean moddedConduit = label.matches("eio-conduit-(heat|chemical)(-changed|-return|-filter)?");
            boolean miner = label.startsWith("etech-miner-");
            boolean options = label.matches("options-(mobs|search|drops|reopen|tiny)");
            boolean ioScene = label.equals("eio-control-io");
            boolean forgeFilters = files.contains("eio-entity_filter.png");
            boolean enderRows = forgeFilters
                    ? label.matches("eio-((advanced|basic)_item|basic_fluid|entity)_filter(-loaded)?")
                    : files.contains("eio-big_item_filter.png")
                        && label.matches("eio-(basic|advanced|big|big_advanced|limited)_(item|fluid|chemical|soul)_filter(-loaded)?");
            boolean frequency = label.matches("ender-(item|fluid)(-(personal-|team-)?(edit|reopen)|-handoff)?");
            boolean jeiTab = files.contains("tabs-profession.png") && label.startsWith("tabs-") && !label.equals("tabs-craft");
            boolean diagnostics = label.equals("script-errors") || label.equals("script-warnings");
            if (!Files.isRegularFile(left) || !Files.isRegularFile(right)) {
                if (diagnostics) missing.add(label + " is missing a report page");
                if (jeiTab && !(label.equals("tabs-grow") && Files.isRegularFile(right)
                        && Files.exists(REPORT.resolve("breeding-legacy.txt"))))
                    missing.add(label + " is missing its paired recipe capture");
                notes.append(label).append(Files.isRegularFile(left) ? ",original only\n" : ",desktop only\n");
                if (label.startsWith("particle-") || label.startsWith("shatter-") || label.startsWith("tiny-")
                        || options || catalog || scoped || attachment || solidifier || coffee || water || xyTank || foundry || drawer || furnace || transferLabel || industrial || sushi || mystical || pipe || fluxName || chargingPort || requester || frequency || enderRows || ioScene || miner || moddedConduit || label.startsWith("cloud-") || create != null || label.equals("crashed-ship")
                        || label.startsWith("energy-") || label.startsWith("collector-")
                        || label.startsWith("rf-") || refinedGrid(label) || belt || shellWheel || dyson || laserPage || label.startsWith("laser-node")
                        || shelf || colony || ars || magica || relicHint || jewelry || astral || astralPreview || vest || aura || station || boat || meter || pearlRules || utilitarian || torch || room || pylon || pocket || starlight || coven || label.startsWith("occnet-order")
                        || apoth || thaum || device || bell || arcane || assembler || label.startsWith("classic-request") || scriptEditor(label)
                        || label.matches("idnet-(focus|search|rename|delete)")
                        || label.startsWith("transmog-") || label.matches("overlays-(filter|off|disabled)")
                        || label.startsWith("ada-") || (label.startsWith("gis-") && !label.matches("gis-(face|reset)"))
                        || (label.startsWith("magnet-") && !label.equals("magnet-basic-pair")))
                    missing.add(label + " is missing its paired capture");
                continue;
            }
            var a = ImageIO.read(left.toFile());
            var b = ImageIO.read(right.toFile());
            if (a == null || b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight())
                throw new IOException("Incomparable captures for " + label);
            var observation = "paired";
            if (diagnostics) {
                int original = diagnosticInk(a, label), desktop = diagnosticInk(b, label);
                observation = "report text pixels " + original + " / " + desktop;
                if (original < 96 || desktop < 96) missing.add(label + " missing its colored message: " + observation);
            }
            if (jeiTab) observation = compareJeiTab(label, a, b, missing);
            if (label.startsWith("binder-")) observation = compareBinder(label, a, b);
            if (label.startsWith("particle-")) {
                boolean legacyPanel = label.equals("particle-screen") && files.contains("particle-pause.png");
                boolean expected = !legacyPanel && !label.equals("particle-expired");
                var original = diamondParticle(a);
                var desktop = diamondParticle(b);
                if (label.equals("particle-screen") && Files.exists(REPORT.resolve("shatter-missing-hook.txt"))) {
                    // This release only draws the HUD layer. The repaired screen must have the same sprite footprint.
                    var hud = diamondParticle(ImageIO.read(left.resolveSibling("particle-hud.png").toFile()));
                    if (!original.isEmpty() || hud.cardinality() < 80 || !hud.equals(desktop))
                        missing.add("Expected the missing Fabric screen particle to match the original HUD diamond");
                } else if (!original.equals(desktop) || (expected ? original.cardinality() < 80 : !original.isEmpty())) {
                    missing.add(label + " particle footprint or lifetime incorrect");
                }
                observation = "diamond pixels " + original.cardinality() + " / " + desktop.cardinality();
            }
            if (label.startsWith("shatter-")) {
                // The text caret blinks independently. Compare the field list and the two navigation buttons.
                int delta = differences(a, b, 0, 60, 1280, 500, 0, 0) + differences(a, b, 1208, 12, 68, 36, 0, 0);
                if (delta != 0) missing.add(label + " changed settings or navigation buttons");
                observation = "changed settings pixels " + delta;
            }
            if (label.startsWith("tiny-")) {
                int original = goldFace(a, label);
                int desktop = goldFace(b, label);
                if (Math.abs(original - desktop) > 3) missing.add(label + " preview opacity differs from native");
                observation = "gold face mean red minus blue " + original + " / " + desktop;
            }
            if (label.equals("editor-packs") || label.equals("editor-refresh")) {
                // The number of mod files in the gray description changes when SIU is present.
                // Compare the white title, list headings, actual pack names and bottom controls.
                var ink = packLabels(a);
                var actual = packLabels(b);
                observation = "pack selection ink " + ink.cardinality() + " / " + actual.cardinality();
                if (ink.cardinality() < 1000 || !ink.equals(actual)) missing.add(label + " changed pack labels or controls");
            }
            if (label.matches("editor-(widgets|scroll|discord|patreon)")) {
                if (Files.exists(REPORT.resolve("epherolib-file.txt"))) {
                    observation = compareEphero(label, a, b);
                } else if (!files.contains("editor-scroll.png")) {
                    // 1.20.1 already draws both icons correctly from its elements sheet.
                    int changed = differences(a, b, 596, 430, 10, 10, 0, 0)
                            + differences(a, b, 596, 478, 10, 10, 0, 0);
                    if (changed != 0) missing.add("EpheroLib legacy arrow pixels changed " + changed);
                    observation = "changed legacy arrows " + changed;
                }
                if (files.contains("editor-scroll.png")) {
                    int y = label.equals("editor-scroll") ? 396 : 378;
                    int diff = differences(a, b, 672, y, 24, 30, 0, 0);
                    if (diff != 0 || a.getRGB(672, y) == a.getRGB(694, y + 28))
                        missing.add(label + " changed or missing Cyclops thumb at " + y);
                    observation += " scrollbar y " + y + " changed pixels " + diff;
                }
            }
            if (options) {
                boolean drops = label.equals("options-drops");
                boolean fullWidth = drops || label.equals("options-tiny");
                var original = optionLabels(a, fullWidth);
                var desktop = optionLabels(b, fullWidth);
                observation = "option pixels " + original.cardinality() + " / " + desktop.cardinality();
                if (drops && Files.exists(REPORT.resolve("drops-title.txt"))) {
                    // Cloth's untranslated key is replaced with the mod name. Require the
                    // centered title and compare every other label in its original position.
                    observation += compareDropsTitle(a, b, original, desktop);
                }
                if (original.cardinality() < 300 || !original.equals(desktop))
                    missing.add(label + " changed labels, controls or coordinates");
                // Files are sorted. Both editors must show the same initial list before and after Escape.
                if (label.equals("options-mobs")) initialOptions = original;
                if (label.equals("options-reopen") && !original.equals(initialOptions))
                    missing.add("Reopening the editor did not restore the full mob list");
                if (label.equals("options-search") && (initialOptions == null
                        || original.cardinality() >= initialOptions.cardinality() * 3 / 4))
                    missing.add("Typing gelid did not narrow the visible mob list");
            }
            if (attachment) observation = compareAttachment(label, a, b, files.contains("pipe-md-fluid-upgrades.png"), missing);
            if (solidifier) observation = compareSolidifier(label, a, b, missing);
            if (coffee) observation = compareCoffee(label, a, b, missing);
            if (water) observation = compareWater(label, a, b, missing);
            if (miner) observation = compareMiner(label, a, b, missing);
            if (moddedConduit) observation = compareModdedConduit(label, a, b, missing);
            if (ioScene) observation = compareEnderScene(a, b, files.contains("eio-primitive_alloy_smelter.png"), missing);
            if (enderRows) observation = compareEnderRows(label, a, b, forgeFilters, missing);
            if (catalog || scoped) {
                var original = catalogLabel(a);
                var desktop = catalogLabel(b);
                observation = "blue category pixels " + original.cardinality() + " / " + desktop.cardinality();
                // Forge and NeoForge omit an owner with its own search box, even in global Search.
                boolean ownSearch = scoped || label.equals("regions_unexplored-search") && files.contains("baobab-filter.png");
                if ((ownSearch ? !original.isEmpty() : original.cardinality() <= 120) || !original.equals(desktop))
                    missing.add(label + " " + observation);
                if (ownSearch) observation += compareBaobabTitle(label, a, b, scoped, missing);
            }
            if (xyTank) observation = compareXyTank(label, a, b, missing);
            if (foundry) observation = compareFoundry(label, a, b, missing);
            if (drawer) observation = compareDrawers(label, a, b, missing);
            if (furnace) observation = compareOritechFurnace(label, a, b, files.contains("ori-history.png"), missing);
            if (transferLabel) observation = compareTransferLabel(label, a, b, missing);
            if (industrial) observation = compareIndustrial(label, a, b, missing);
            if (sushi) observation = compareSushi(label, a, b, missing);
            if (mystical) observation = compareMystical(label, a, b, missing);
            if (pipe) observation = comparePipe(label, a, b, missing);
            if (fluxName) observation = compareFluxName(a, b, missing);
            if (chargingPort) observation = compareChargingPort(label, a, b, missing);
            if (create != null) observation = compareCreate(label, create, a, b);
            if (label.startsWith("ada-") || label.startsWith("gis-")) observation = compareAstra(label, a, b);
            if (label.matches("transmog-(table|preview|used|reopen|strip|shift)")) observation = compareTransmog(a, b);
            if (label.startsWith("classic-request") && !label.equals("classic-request-amount"))
                observation = compareRequest(a, b);
            if (label.equals("crashed-ship")) observation = compareBrewer(a, b, missing);
            if (scriptEditor(label)) observation = compareScript(a, b);
            if (label.matches("idnet-(focus|search)")) observation = compareFocusedScript(a, b);
            if (label.matches("rf-tool-porter(-selected)?")) observation = comparePorter(a, b);
            if (requester) observation = compareRequester(label, a, b, missing);
            if (label.equals("cloud-red") || label.equals("cloud-red-gear"))
                observation = compareCloudGlass(label, a, b, missing);
            if (refinedGrid(label)) observation = compareRefinedGrid(label, a, b, missing);
            if (frequency) observation = compareFrequency(label, a, b, missing);
            if (label.equals("rf-modular_storage") || label.startsWith("rf-modular-")
                    || label.matches("rf-modular_storage-jei-(preview|cleared)"))
                observation = compareModularStorage(label, a, b, missing);
            if (label.equals("rf-machine_infuser") || label.startsWith("rf-infuser-")
                    || label.equals("rf-builder") || label.equals("rf-builder-loaded") || label.equals("rf-builder-return"))
                observation = compareShortMachine(a, b);
            if (label.equals("rf-controller") || label.startsWith("rf-controller-"))
                observation = compareController(a, b);
            if (label.equals("laser-node") || label.matches("laser-node-(east|north|installed|return|copy|paste)"))
                observation = compareNode(a, b);
            if (laserPage) observation = compareLaserPage(label, a, b, missing);
            if (shelf) observation = compareShelf(label, a, b, !files.contains("occnet-rows.png"), missing);
            if (colony) observation = compareColony(label, a, b, missing);
            if (ars) observation = compareArs(label, a, b, files.contains("ars-altar.png"), missing);
            if (magica) observation = compareMagica(label, a, b, skills, missing);
            if (relicHint) observation = compareResearchHint(label, a, b, missing);
            if (apoth) observation = compareApoth(label, a, b, missing);
            if (thaum) observation = compareThaum(label, a, b, missing);
            if (assembler) observation = compareAssemblerVis(a, b, missing);
            if (arcane) observation = compareArcaneVis(label, a, b, missing);
            if (device) observation = compareThaumDevice(label, a, b, missing);
            if (bell) observation = compareThaumBell(label, a, b, missing);
            if (jewelry) observation = compareJewelry(label, a, b, missing);
            if (astral) observation = compareAstral(label, a, b, missing);
            if (astralPreview) observation = compareAstralPreview(label, a, b, missing);
            if (vest || aura) observation = comparePortableStorage(label, a, b, missing);
            if (station) observation = compareSpellbooks(label, a, b, missing);
            if (boat) observation = compareBoat(label, a, b, missing);
            if (pearlRules) {
                int original = ruleText(a), desktop = ruleText(b);
                observation = "Gate Pearl rule text pixels=" + original + "/" + desktop;
                if (original < 300 || desktop != original) missing.add(label + " " + observation);
            }
            if (utilitarian) observation = compareUtilitarian(label, a, b, missing);
            if (meter) observation = compareMeter(label, a, b, files.contains("meter-monitor.png"), missing);
            if (torch) observation = compareTorch(label, a, b, missing);
            if (room) observation = compareRoom(label, a, b, files.contains("room-guide.png"), missing);
            if (pylon) observation = comparePylon(label, a, b, missing);
            if (pocket) observation = comparePocket(label, a, b, missing);
            if (starlight) observation = compareStarlight(label, a, b, missing);
            if (coven) observation = compareCoven(label, a, b, missing);
            if (dyson) observation = compareDyson(label, a, b);
            if (shellWheel) observation = compareShellPreview(label, a, b);
            if (belt) observation = compareBelt(label, a, b);
            if (label.matches("laser-node-(holder|removed|restored)")) observation = compareLaserHolder(label, a, b);
            if (label.matches("overlays-(filter|off)")) observation = compareOverlay(a, b);
            if (label.equals("overlays-disabled")) observation = comparePlayerGrid(label, a, b, missing);
            if (label.startsWith("collector-")) observation = compareCollector(label, a, b);
            if (label.startsWith("magnet-")) observation = compareMagnet(label, a, b,
                    files.contains("magnet-basic-filter.png"));
            boolean energy = label.startsWith("energy-");
            if (energy) {
                if (a.getWidth() != 1280 || a.getHeight() != 900)
                    throw new IOException("Energized Power requires the hosted scale-2 capture");
                if (label.startsWith("energy-book")) {
                    // Cover and page controls stay native. Exclude the world behind the rounded corners.
                    int diff = differences(a, b, 468, 14, 344, 420, 0, 0);
                    observation = diff + " of " + (344 * 420) + " page pixels differ";
                } else if (label.endsWith("-jei")) {
                    observation = "paired JEI screens (independent layouts)";
                } else {
                    observation = compareMachine(label, a, b, files.contains("energy-control-io.png"));
                }
            }
            if (label.equals("chisel-loaded") || label.equals("chisel-bricks") || label.equals("chisel-all")) {
                int nativeTop = searchTop(a), desktopTop = searchTop(b);
                int nativeBlocks = palette(a, nativeTop), desktopBlocks = palette(b, desktopTop);
                observation = "stone palette " + nativeBlocks + " / " + desktopBlocks
                        + itemOffset(a, b, nativeTop, desktopTop, label, missing);
                if (nativeBlocks < 24 || nativeBlocks != desktopBlocks)
                    missing.add(label + " missing visible choices: " + observation);
            }
            notes.append(label).append(',').append(observation).append('\n');
            sheet.add(label + "    " + observation, a, b,
                    energy && !label.startsWith("energy-book") && !label.contains("-jei"));
            if (a.getWidth() == 1280 && a.getHeight() == 900) overview.add(label, a, b);
            count++;
        }
        if (count == 0) throw new IOException("No corresponding frames");
        sheet.flush();
        overview.flush();
        Files.writeString(REPORT.resolve("frames.csv"), notes.toString());
        if (Files.exists(ROOT.resolve("tree-guide.png"))) checkTreeGuide();
        if (!missing.isEmpty()) throw new IOException(String.join(", ", missing));
        System.out.println("Paired " + count + " frames out of " + files.size() + " unique names");
    }

    // The stock guide fails to compile. Use the pack's own cover as the
    // reference in hotbar slot one, including after the model loader reruns.
    private static void checkTreeGuide() throws IOException {
        var cover = ImageIO.read(ROOT.resolve("tree-guide.png").toFile());
        if (cover == null || cover.getWidth() != 16 || cover.getHeight() != 16)
            throw new IOException("Unexpected Big Book of Trees cover");
        var scores = new StringBuilder("frame,similarity\n");
        for (String label : new String[]{"trees-guide-book", "trees-guide-tooltip", "inventory-after-resource-reload"}) {
            var frame = ImageIO.read(ROOT.resolve("desktop").resolve(label + ".png").toFile());
            if (frame == null || frame.getWidth() != 1280 || frame.getHeight() != 900)
                throw new IOException("Expected the scale-two ATM11 capture for " + label);
            // Cosine similarity preserves the spatial RGB pattern while allowing
            // each screen to dim the HUD. Ignore transparent parts of the sprite.
            double dot = 0, expected = 0, actual = 0;
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
                int texel = cover.getRGB(x / 2, y / 2);
                if (texel >>> 24 != 255) continue;
                int pixel = frame.getRGB(464 + x, 862 + y);
                for (int shift = 0; shift <= 16; shift += 8) {
                    int a = (texel >>> shift) & 255, b = (pixel >>> shift) & 255;
                    dot += a * b;
                    expected += a * a;
                    actual += b * b;
                }
            }
            double similarity = dot / Math.sqrt(expected * actual);
            if (!Double.isFinite(similarity) || similarity < 0.99)
                throw new IOException("Big Book of Trees cover mismatch in " + label + " similarity=" + similarity);
            scores.append(label).append(',').append(similarity).append('\n');
        }
        Files.writeString(REPORT.resolve("tree-guide.csv"), scores.toString());
    }

    // Each paired fixture places stone and has four full rows plus one choice.
    // Anchor to the right end of the black search field so detaching/moving the
    // player tray does not affect the probe. Empty wells have a tan background.
    static int searchTop(BufferedImage image) throws IOException {
        if (image.getWidth() != 1280 || image.getHeight() != 900)
            throw new IOException("The palette probe requires the hosted scale-2 capture");
        for (int y = 32; y < 450; y++) {
            if ((image.getRGB(642, y) & 0xffffff) == 0) continue;
            boolean field = true;
            for (int x = 512; x <= 636; x += 4)
                if ((image.getRGB(x, y) & 0xffffff) != 0) { field = false; break; }
            if (field) return y;
        }
        throw new IOException("Could not locate the Rechiseled search field");
    }

    // A delayed frame can still show the previous report after the list has
    // switched. Check the first message line below the controls, away from the clock.
    private static int diagnosticInk(BufferedImage image, String label) {
        boolean warning = label.equals("script-warnings");
        int ink = 0;
        for (int y = 40; y < Math.min(112, image.getHeight()); y++) {
            for (int x = 16; x < image.getWidth() / 3; x++) {
                int rgb = image.getRGB(x, y);
                int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                if (r > 205 && b < 135 && (warning ? g > 145 : g < 125)) ink++;
            }
        }
        return ink;
    }

    // Compare the inside of the 26-pixel input well independently from the moving
    // preview above it. Report the best translation of the item and count in GUI pixels.
    static String itemOffset(BufferedImage original, BufferedImage desktop, int originalTop, int desktopTop,
                             String label, java.util.Collection<String> missing) {
        int best = Integer.MAX_VALUE, dx = 0, dy = 0;
        for (int y = -2; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                int diff = 0;
                for (int j = 182; j < 222; j++)
                    for (int i = 746; i < 786; i++)
                        if (original.getRGB(i, originalTop + j) != desktop.getRGB(i + x * 2, desktopTop + j + y * 2))
                            diff++;
                if (diff < best) {
                    best = diff;
                    dx = x;
                    dy = y;
                }
            }
        }
        if (dx != 0 || dy != 0) missing.add(label + " input displaced by " + dx + "/" + dy + " GUI pixels");
        return " item offset " + dx + "/" + dy + " differing pixels " + best + "/1600";
    }

    static int palette(BufferedImage image, int y) {
        int tiles = 0;
        for (int cell = 0; cell < 25; cell++) {
            int cx = 418 + cell % 6 * 40, cy = y + 52 + cell / 6 * 44;
            int stone = 0;
            for (int row = cy - 12; row < cy + 12; row++)
                for (int col = cx - 12; col < cx + 12; col++) {
                    int rgb = image.getRGB(col, row);
                    int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (r > 25 && r < 188 && Math.abs(r - b) < 12 && Math.abs(g - b) < 12) stone++;
                }
            if (stone >= 180) tiles++;
        }
        return tiles;
    }

    // At scale 2 compare the working area of the original artwork (excluding
    // bevel, header, side controls and player area) under a rigid translation.
    // Report differences, including animation or hover, without assuming a cause.
    static String compareMachine(String label, BufferedImage a, BufferedImage b, boolean io) {
        String station = label.replaceFirst("-(?:cycle|pattern|jei-preview)$", "");
        if (label.startsWith("energy-control-pump-")) station = "energy-advanced_fluid_pump";
        else if (label.startsWith("energy-control-solidifier-")) station = "energy-stone_solidifier";
        else if (label.startsWith("energy-control-")) station = switch (label) {
            case "energy-control-match", "energy-control-extract", "energy-control-overflow" -> "energy-auto_crafter";
            case "energy-control-fill", "energy-control-drain" -> "energy-fluid_tank_small";
            case "energy-control-select-water", "energy-control-clear-water" -> "energy-creative_fluid_tank";
            default -> "energy-powered_furnace";
        };
        int height = switch (station) {
            case "energy-auto_crafter" -> 206;
            case "energy-advanced_auto_crafter" -> 224;
            case "energy-elite_auto_crafter" -> 242;
            case "energy-assembling_machine" -> 170;
            default -> 166;
        };
        boolean pump = station.equals("energy-advanced_fluid_pump");
        int width = switch (station) {
            case "energy-advanced_fluid_pump" -> 248;
            case "energy-fluid_pump", "energy-elite_charger", "energy-elite_uncharger",
                    "energy-elite_powered_furnace" -> 230;
            default -> 176;
        };
        int w = (width - 14) * 2, h = (height - 112) * 2, x = 640 - w / 2, top = 450 - height + 32;
        var art = a.getRGB(x, top, w, h, null, 0, w);
        if (pump) {
            // In SIU the lower two tanks continue the first row horizontally.
            var expanded = new int[(w + 72) * h];
            for (int j = 0; j < h; j++) {
                System.arraycopy(art, j * w, expanded, j * (w + 72), w);
            }
            a.getRGB(x + w - 72, top + h, 72, h, expanded, w, w + 72);
            art = expanded;
            w += 72;
        }
        // The recipe browser stays to the right after transfer. At the hosted
        // resolution the crafter and its inventory move 66 pixels to the left.
        int minX = label.endsWith("-jei-preview") ? -96 : pump ? -72 : -24;
        var shift = align(b, art, x, top, w, h, minX);
        int best = shift.pixels, dx = shift.dx, dy = shift.dy;
        String result = best + " of " + (w * h) + " body pixels differ at shift (" + dx + " " + dy + ")";
        if (station.equals("energy-powered_furnace")) {
            // Measure each icon inside its bevel relative to the aligned body,
            // without an independent search that would hide a detached button.
            int rail = 0;
            for (int button = 0; button < (io ? 4 : 3); button++)
                rail += differences(a, b, 422, 290 + button * 48, 36, 36, dx - 4, dy - 8);
            result += " rail=" + rail;
            if (label.equals("energy-control-io") || label.equals("energy-control-top")) {
                // The two-unit gutter puts this panel one GUI pixel lower.
                result += " sides=" + differences(a, b, 478, 428, 324, 160, dx, dy + 2);
            }
        }
        return result;
    }

    private record Shift(int pixels, int dx, int dy) {}

    private static Shift align(BufferedImage b, int[] art, int x, int top, int w, int h, int minX) {
        return align(b, art, x, top, w, h, minX, 24, 2, 450);
    }

    private static Shift align(BufferedImage b, int[] art, int x, int top, int w, int h, int minX, int maxX, int unit, int maxY) {
        int best = w * h + 1, dx = 0, dy = 0;
        var screen = b.getRGB(0, 0, b.getWidth(), b.getHeight(), null, 0, b.getWidth());
        for (int y = 20 * unit; y <= Math.min(maxY, b.getHeight() - h); y += unit) {
            for (int offset = minX; offset <= maxX; offset += unit) {
                int diff = 0;
                for (int j = 0; j < h && diff < best; j++) {
                    int pos = (y + j) * b.getWidth() + x + offset;
                    for (int i = 0; i < w; i++)
                        if (screen[pos + i] != art[j * w + i]) diff++;
                }
                if (diff < best) {
                    best = diff;
                    dx = offset;
                    dy = y - top;
                }
            }
        }
        return new Shift(best, dx, dy);
    }

    private record Body(int x, int y, int width, int height) {}

    // Scale-2 GUI coordinates. Exclude the desktop title and player window,
    // but keep the slots and controls together to expose local displacement.
    private static Body createBody(String label) {
        return switch (label) {
            case "fly-toolbox" -> new Body(231, 112, 178, 127);
            case "fly-cannon" -> new Body(204, 112, 200, 121);
            case "fly-table" -> new Body(204, 149, 201, 69);
            case "fly-frog", "fly-post" -> new Body(215, 130, 204, 81);
            case "fly-request" -> new Body(209, 127, 220, 103);
            case "fly-categories" -> new Body(226, 175, 188, 114);
            case "fly-stock" -> new Body(218, 23, 204, 418);
            case "fly-gauge" -> new Body(225, 143, 170, 71);
            case "fly-blueprint", "fly-controller" -> new Body(233, 129, 166, 93);
            case "fly-filter" -> new Body(204, 139, 201, 83);
            case "fly-attribute" -> new Body(190, 148, 228, 69);
            case "fly-package" -> new Body(202, 151, 205, 63);
            case "fly-schedule" -> new Body(207, 127, 222, 204);
            default -> null;
        };
    }

    private static String compareCreate(String label, Body body, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Create requires the hosted scale-2 capture");
        int x = body.x * 2, y = body.y * 2, w = body.width * 2, h = body.height * 2;
        // The full-height stock keeper opens to the right of the inventory.
        int origin = label.equals("fly-stock") ? 60 : 0;
        var shift = align(b, a.getRGB(x, y, w, h, null, 0, w), x + origin, y, w, h, origin == 0 ? -156 : -32);
        return "panel=" + shift.pixels + "/" + w * h + " shift (" + (shift.dx + origin) + " " + shift.dy + ")";
    }

    // Native GUI coordinates for each Ad Astra body, between the title and the
    // player inventory. Measure the entire group under a single translation.
    static String compareAstra(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ad Astra requires the hosted scale-2 capture");
        if (label.equals("ada-planets") || label.startsWith("ada-page-")) return "native planet navigation";
        if (label.equals("ada-radio") || label.equals("ada-volume")) return "native radio controls";
        if (label.equals("ada-flag")) return "native flag dialog";
        if (label.equals("gis-can")) return "oxygen and charge HUD=" + differences(a, b, 0, 50, 180, 166, 0, 0) + "/29880";
        if (label.equals("ada-suit")) return "oxygen HUD=" + differences(a, b, 10, 50, 124, 128, 0, 0) + "/15872";
        var body = switch (label) {
            case "ada-coal_generator", "ada-redstone", "ada-gear", "ada-face", "ada-reset" -> new Body(239, 146, 162, 79);
            case "ada-compressor", "ada-etrionic_blast_furnace" -> new Body(235, 140, 170, 86);
            case "ada-nasa_workbench", "gis-automation_nasa_workbench", "ada-preview", "ada-crafted" -> new Body(238, 129, 163, 114);
            case "ada-fuel_refinery", "ada-cryo_freezer", "ada-oxygen_loader" -> new Body(238, 149, 163, 74);
            case "ada-water_pump" -> new Body(238, 145, 163, 81);
            case "ada-solar_panel" -> new Body(238, 166, 163, 80);
            case "ada-oxygen_distributor" -> new Body(238, 180, 163, 73);
            case "ada-gravity_normalizer", "ada-gravity" -> new Body(235, 133, 170, 102);
            case "ada-rocket", "ada-lander" -> new Body(230, 154, 163, 64);
            case "ada-rover" -> new Body(230, 150, 163, 71);
            case "gis-fuel_loader", "gis-supplied" -> new Body(239, 150, 162, 68);
            case "gis-gravity_normalizer", "gis-length" -> new Body(239, 143, 162, 86);
            case "gis-rocket_sensor", "gis-invert", "gis-gear" -> new Body(239, 151, 162, 158);
            default -> throw new IOException("Missing Ad Astra comparison bounds for " + label);
        };
        int x = body.x * 2, y = body.y * 2, w = body.width * 2, h = body.height * 2;
        // The desktop auto-places short machines above the inventory and tall
        // ones beside it. Keep both candidates rigid so a detached cell is visible.
        var art = a.getRGB(x, y, w, h, null, 0, w);
        var above = align(b, art, x, y, w, h, -24);
        var beside = align(b, art, x + 372, y, w, h, -24);
        var shift = above.pixels <= beside.pixels ? above : new Shift(beside.pixels, beside.dx + 372, beside.dy);
        String report = "apparatus=" + shift.pixels + "/" + w * h + " shift (" + shift.dx + " " + shift.dy + ")";
        if (label.equals("ada-solar_panel"))
            report += " display=" + differences(a, b, 498, 222, 284, 68, shift.dx, shift.dy) + "/19312";
        // Follow the native glyphs through the same translation as the apparatus.
        // The 1.20.1 sensor has a separate low-contrast checkbox label.
        if (label.equals("gis-length") || label.equals("gis-gravity_normalizer"))
            report += " energy" + readout(a, b, 660, 458, 144, shift);
        if (label.equals("gis-invert") || label.equals("gis-rocket_sensor")) {
            report += " signal" + readout(a, b, 480, 596, 196, shift);
            report += " checkbox" + readout(a, b, 504, 562, 136, shift);
        }
        return report;
    }

    static String readout(BufferedImage a, BufferedImage b, int x, int y, int width, Shift shift) {
        int changed = 0, lightened = 0, before = 0, after = 0;
        for (int r = y; r < y + 16; r++) for (int c = x; c < x + width; c++) {
            int from = a.getRGB(c, r) & 0xffffff;
            int to = b.getRGB(c + shift.dx, r + shift.dy) & 0xffffff;
            if (from == to) continue;
            changed++;
            // Count the observed contrast change. Font rendering can round a channel
            // away from the requested color before the framebuffer is captured.
            if ((from >> 16) <= 64 && (from >> 8 & 255) <= 64 && (from & 255) <= 64
                    && (to >> 16) >= 192 && (to >> 8 & 255) >= 192 && (to & 255) >= 192) {
                if (lightened++ == 0) { before = from; after = to; }
            }
        }
        if (changed == 0) return " unchanged";
        return " lightened=" + lightened + "/" + changed
            + (lightened == 0 ? "" : " sampled #%06x to #%06x".formatted(before, after));
    }

    private static String compareJeiTab(String label, BufferedImage a, BufferedImage b, java.util.List<String> missing)
            throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("JEI add-on evidence requires the hosted scale-2 capture");
        if (label.equals("tabs-sent")) {
            // Input planks cycle independently. The arrow and crafting table result must not.
            int changed = differences(a, b, 128, 704, 120, 104, 0, 0);
            if (changed != 0 || recipeColors(b, 198, 734, 48, 48).size() < 8)
                missing.add("Missing or changed shared crafting result");
            return "chat arrow and output changed pixels " + changed;
        }
        // A chat click opens JEI outside the desktop, centered on both clients.
        boolean centered = label.equals("tabs-received");
        int letters = 0, changed = 0;
        for (int y = 142; y < 164; y++) for (int x = 488; x < 792; x++) {
            // Older font shaders shade white slightly. Require exact RGB equality at every
            // bright title pixel in either image, including the edges and any missing strokes.
            int original = a.getRGB(x, y) & 0xffffff;
            int desktop = (centered ? b.getRGB(x, y) : b.getRGB(x + 410, y - 26)) & 0xffffff;
            if (original >= 0xe00000) letters++;
            if ((original >= 0xe00000 || desktop >= 0xe00000) && original != desktop) changed++;
        }
        if (letters < 80 || changed != 0) missing.add(label + " category ink " + letters + " changed " + changed);
        // Poses, cycling inputs, and popup anchors vary. Require shared colored art in the recipe itself.
        var colors = recipeColors(a, 462, 204, 356, 160);
        colors.retainAll(centered ? recipeColors(b, 462, 204, 356, 160) : recipeColors(b, 852, 152, 354, 196));
        if (colors.size() < 3) missing.add(label + " missing original recipe art");
        return "title ink " + letters + " changed " + changed + " matching recipe colors " + colors.size();
    }

    private static java.util.Set<Integer> recipeColors(BufferedImage image, int x, int y, int w, int h) {
        var colors = new java.util.HashSet<Integer>();
        for (int v = y; v < y + h; v++) for (int u = x; u < x + w; u++) {
            int pixel = image.getRGB(u, v);
            int r = pixel >> 16 & 255, g = pixel >> 8 & 255, b = pixel & 255;
            if (Math.max(Math.abs(r - g), Math.abs(g - b)) >= 10) colors.add(pixel);
        }
        return colors;
    }

    private static String comparePlayerGrid(String label, BufferedImage a, BufferedImage b,
                                            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Expected a scale-2 inventory for " + label);
        var grid = align(b, a.getRGB(478, 450, 324, 108, null, 0, 324), 478, 450, 324, 108, -64);
        // At the centered pointer, vanilla hovers the fifth cell on row one.
        // The shorter desktop moves row two under that same point. Match the
        // two empty interiors by hover state, keeping borders and items fixed.
        boolean movedHover = grid.dx == -2 && grid.dy == -40 && grid.pixels == 2 * 32 * 32
                && differences(a, b, 624, 452, 32, 32, grid.dx, grid.dy) == 1024
                && differences(a, b, 624, 488, 32, 32, grid.dx, grid.dy) == 1024
                && differences(a, b, 624, 452, 32, 32, grid.dx, grid.dy + 36) == 0
                && differences(a, b, 624, 488, 32, 32, grid.dx, grid.dy - 36) == 0;
        if (grid.pixels != 0 && !movedHover) missing.add(label + " player grid " + grid
                + describeChange(a, b, 478, 450, 324, 108, grid.dx, grid.dy));
        return "grid=" + grid.pixels + "/34992 shift (" + grid.dx + " " + grid.dy + ")"
                + (movedHover ? " hover row 1 to 2, exact interiors" : "");
    }

    private static boolean brightTitlePixel(int pixel) {
        return (pixel & 255) > 240 && (pixel >> 8 & 255) > 240 && (pixel >> 16 & 255) > 240;
    }

    private static String compareAstralPreview(String label, BufferedImage a, BufferedImage b,
                                               java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Expected a scale-2 HUD for " + label);
        boolean inventory = label.equals("astral-inventory");
        boolean visible = !label.equals("astral-clear-preview");
        // Vanilla dims the world and HUD together under the inventory. Measure
        // the bar against the sky on each side instead of equating brightness.
        int original = 0, desktop = 0;
        for (int x = 460; x < 820; x++) {
            if ((a.getRGB(x, 28) & 255) < (inventory ? 40 : 110)) original++;
            if ((b.getRGB(x, 28) & 255) < 110) desktop++;
        }
        int expected = visible ? 360 : 0;
        if (original != expected || desktop != expected)
            missing.add(label + " expected " + expected + " bar pixels, saw " + original + "/" + desktop);
        String result = "bar=" + original + "/" + desktop;
        if (inventory) return result + " " + comparePlayerGrid(label, a, b, missing);
        // Only compare the opaque glyphs. The mod's sky particles move independently.
        int glyphs = 0, mismatch = 0;
        for (int y = 6; y < 22; y++) for (int x = 458; x < 822; x++) {
            boolean white = brightTitlePixel(a.getRGB(x, y));
            if (white) glyphs++;
            if (white != brightTitlePixel(b.getRGB(x, y))) mismatch++;
        }
        if (mismatch != 0 || (visible ? glyphs < 200 : glyphs != 0))
            missing.add(label + " title pixels=" + glyphs + " changed=" + mismatch);
        return result + " title pixels=" + glyphs + " changed=" + mismatch;
    }

    static String compareOverlay(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("More Overlays requires the hosted scale-2 capture");
        // Slots 9..35 move as one group when the restored browser makes space.
        var grid = align(b, a.getRGB(478, 450, 324, 108, null, 0, 324), 478, 450, 324, 108, -64);
        return "grid=" + grid.pixels + "/34992 shift (" + grid.dx + " " + grid.dy + ")"
            + " dirt=" + differences(a, b, 480, 452, 32, 32, grid.dx, grid.dy) + "/1024"
            + " table=" + differences(a, b, 516, 452, 32, 32, grid.dx, grid.dy) + "/1024";
    }

    static String compareTransmog(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Transmog requires the hosted scale-2 capture");
        // Charge meter and four slots, including the plus and arrow, as one rigid group.
        var shift = align(b, a.getRGB(484, 316, 304, 88, null, 0, 304), 484, 316, 304, 88, -24);
        return "table=" + shift.pixels + "/" + (304 * 88) + " shift (" + shift.dx + " " + shift.dy + ")";
    }

    static String compareRequest(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Classic Pipes requires the hosted scale-2 capture");
        // This terminal sits beside the player's workspace. Align the search
        // field so an intentionally changed page is measured independently.
        var search = align(b, a.getRGB(476, 266, 326, 28, null, 0, 326), 852, 266, 326, 28, -24);
        int dx = 376 + search.dx, dy = search.dy;
        return "search=" + search.pixels + "/" + 326 * 28
                + " controls=" + differences(a, b, 500, 622, 296, 36, dx, dy) + "/" + 296 * 36
                + " grid=" + differences(a, b, 478, 298, 324, 288, dx, dy) + "/" + 324 * 288
                + " page=" + differences(a, b, 526, 588, 228, 26, dx, dy) + "/" + 228 * 26
                + " shift (" + dx + " " + dy + ")";
    }

    private static String compareDropsTitle(BufferedImage a, BufferedImage b,
                                            java.util.BitSet original, java.util.BitSet desktop) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900) throw new IOException("Unexpected Cloth scale");
        int end = 1280 * 56;
        var key = original.get(0, end);
        var title = desktop.get(0, end);
        int left = 1280, right = 0;
        for (int px = title.nextSetBit(0); px >= 0; px = title.nextSetBit(px + 1)) {
            left = Math.min(left, px % 1280);
            right = Math.max(right, px % 1280);
        }
        if (title.cardinality() < 600 || key.cardinality() <= title.cardinality()
                || left != 524 || right != 753 || title.nextSetBit(0) / 1280 != 24)
            throw new IOException("Misplaced Cloth title, bounds " + left + ".." + right + " ink " + title.cardinality());
        original.clear(0, end);
        desktop.clear(0, end);
        int changes = differences(a, b, 148, 84, 992, 28, 0, 0)    // search
                + differences(a, b, 912, 144, 212, 26, 0, 0)       // radius
                + differences(a, b, 912, 190, 212, 28, 0, 0)       // Y-axis
                + differences(a, b, 256, 854, 370, 28, 0, 0)       // cancel
                + differences(a, b, 652, 854, 370, 28, 0, 0);      // save
        if (changes != 0) throw new IOException("Cloth control pixels changed " + changes);
        return " title " + key.cardinality() + " to " + title.cardinality() + " changed control pixels " + changes;
    }

    private static java.util.BitSet diamondParticle(BufferedImage frame) {
        var pixels = new java.util.BitSet(32 * 32);
        for (int y = 104; y < 136; y++) for (int x = 80; x < 112; x++) {
            int rgb = frame.getRGB(x, y);
            // Vignetting and clouds change the absolute brightness at the top left.
            // Keep the turquoise body and white glint, excluding the blue sky.
            int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
            if ((g - r > 52 && b - r > 25) || (r > 176 && g > 210 && b > 205))
                pixels.set((y - 104) * 32 + x - 80);
        }
        return pixels;
    }

    private static int goldFace(BufferedImage frame, String label) throws IOException {
        // The same stone backing is visible through a translucent block and
        // disappears after placement. Sample inside the front face, above the crosshair.
        int total = 0;
        for (int y = 300; y < 400; y++)
            for (int x = 550; x < 730; x++) {
                int rgb = frame.getRGB(x, y);
                total += (rgb >> 16 & 255) - (rgb & 255);
            }
        int mean = Math.round(total / 18000f);
        boolean correct = switch (label) {
            case "tiny-plain", "tiny-away" -> Math.abs(mean) < 5;
            case "tiny-ghost", "tiny-return" -> mean > 15 && mean < 80;
            case "tiny-place" -> mean >= 80;
            default -> throw new IOException("Unexpected preview state " + label);
        };
        if (!correct) throw new IOException(label + " wrong block preview color " + mean);
        return mean;
    }

    private static String compareBinder(String label, BufferedImage original, BufferedImage desktop) throws IOException {
        if (label.equals("binder-target") || label.equals("binder-tooltip-reset")) {
            // The desktop hotbar and the original inventory have different origins.
            // Anchor the lookup on the cyan instruction, then check the target
            // below it. Separate world spawns can give different coordinate digits.
            boolean linked = label.equals("binder-target");
            var a = binderTip(original, linked);
            var b = binderTip(desktop, linked);
            if (!a.equals(b)) throw new IOException(label + " changed tooltip glyphs " + a.cardinality() + "/" + b.cardinality());
            return "matched binder tooltip pixels " + a.cardinality() + " linked " + linked;
        }
        int tint = label.equals("binder-empty") ? 0xff5555 : 0xffff55;
        int ink = 0;
        for (int y = 742; y < 780; y++) {
            for (int x = 440; x < 840; x++) {
                boolean a = colorError(original.getRGB(x, y), tint) <= 7;
                boolean b = colorError(desktop.getRGB(x, y), tint) <= 7;
                if (a != b) throw new IOException(label + " action text differs at " + x + "/" + y);
                if (a) ink++;
            }
        }
        if (ink < 200) throw new IOException(label + " missing action message");
        return "matched action text pixels " + ink;
    }

    private static java.util.BitSet binderTip(BufferedImage frame, boolean linked) throws IOException {
        int left = frame.getWidth(), top = frame.getHeight();
        for (int y = 0; y < frame.getHeight(); y++) {
            for (int x = 0; x < frame.getWidth(); x++) {
                if (colorError(frame.getRGB(x, y), 0x55ffff) > 7) continue;
                left = Math.min(left, x);
                top = Math.min(top, y);
            }
        }
        if (left < 4 || left + 426 >= frame.getWidth() || top < 24 || top + 16 >= frame.getHeight())
            throw new IOException("Missing or clipped binder instructions at " + left + "/" + top);
        var ink = new java.util.BitSet();
        int target = 0;
        for (int y = -24; y < 36 && top + y < frame.getHeight(); y++) {
            for (int x = 0; x < 426; x++) {
                int color = frame.getRGB(left + x, top + y);
                if (y < 16) {
                    if (colorError(color, y < 0 ? 0xffffff : 0x55ffff) <= 7) ink.set((y + 24) * 426 + x);
                } else if (Math.min(colorError(color, 0xffff55), colorError(color, 0xffaa00)) <= 7) {
                    ink.set((y + 24) * 426 + x);
                    target++;
                }
            }
        }
        if (ink.cardinality() < 1000 || (linked ? target < 500 : target != 0))
            throw new IOException("Incorrect binder tip at " + left + "/" + top + " target ink " + target);
        return ink;
    }

    private static java.util.BitSet packLabels(BufferedImage frame) {
        var labels = new java.util.BitSet();
        for (int y = 0; y < frame.getHeight(); y++) {
            for (int x = 210; x < 1070; x++) {
                if ((frame.getRGB(x, y) & 0xf8f8f8) == 0xf8f8f8) labels.set(y * frame.getWidth() + x);
            }
        }
        return labels;
    }

    private static String compareEphero(String label, BufferedImage nativeFrame, BufferedImage desktop) throws IOException {
        int originalMissing = 0;
        int matched = 0;
        for (String sprite : new String[]{"disc_logo", "pat_logo", "arrow_up", "arrow_down"}) {
            boolean arrow = sprite.startsWith("arrow");
            boolean highlighted = sprite.equals("disc_logo") && label.equals("editor-discord")
                    || sprite.equals("pat_logo") && (label.equals("editor-patreon") || label.equals("editor-scroll"));
            int left = arrow ? 592 : 510;
            int top = switch (sprite) {
                case "disc_logo" -> 414;
                case "pat_logo" -> 458;
                case "arrow_up" -> 426;
                default -> 474;
            };
            var art = ImageIO.read(ROOT.resolve(sprite + (highlighted ? "_highlight" : "") + ".png").toFile());
            if (arrow) {
                var button = ImageIO.read(ROOT.resolve("small_button.png").toFile());
                var g = button.createGraphics();
                g.drawImage(art, 2, 2, null);
                g.dispose();
                art = button;
            }
            int missing = 0;
            for (int y = 0; y < art.getHeight() * 2; y++) {
                for (int x = 0; x < art.getWidth() * 2; x++) {
                    int expected = art.getRGB(x / 2, y / 2);
                    int actual = desktop.getRGB(left + x, top + y);
                    if (colorError(nativeFrame.getRGB(left + x, top + y), 0xf800f8) < 10) missing++;
                    if (colorError(actual, 0xf800f8) < 10) throw new IOException("Missing desktop texture " + sprite);
                    if ((expected >>> 24) != 255) continue;
                    if (colorError(expected, actual) > 1)
                        throw new IOException(label + " " + sprite + " at " + x + "/" + y + " expected "
                                + Integer.toHexString(expected) + " got " + Integer.toHexString(actual));
                    matched++;
                }
            }
            if (missing == 0) throw new IOException("Original sprite is no longer missing, review " + sprite);
            originalMissing += missing;
        }
        return "native missing pixels " + originalMissing + " matched publisher pixels " + matched;
    }

    private static java.util.BitSet optionLabels(BufferedImage frame, boolean fullWidth) {
        // Compare the solid foreground. The blurred world, hover description and YACL's
        // blinking search caret vary independently of the list in the left two thirds.
        int width = fullWidth ? frame.getWidth() : frame.getWidth() * 2 / 3;
        var labels = new java.util.BitSet();
        for (int y = 0; y < frame.getHeight(); y++) {
            for (int x = 0; x < width; x++) {
                int color = frame.getRGB(x, y) & 0xffffff;
                // Legacy font shaders darken solid white to near-white (see labelCount).
                // Keep the exact pixel positions, including the green and red toggle states.
                if ((color & 0xf8f8f8) == 0xf8f8f8 || (color & 0xf8f8f8) == 0x50f850
                        || (color & 0xf8f8f8) == 0xf85050)
                    labels.set(y * width + x);
            }
        }
        return labels;
    }

    private static boolean scriptEditor(String label) {
        return label.matches("idnet-(disk|created|edited|reopened|restored|renamed)");
    }

    static String compareScript(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Integrated Scripting requires the hosted scale-2 capture");
        // The file list keeps its full height beside the shorter editor.
        // Include the line-number gutter and first row in the editor crop.
        var tree = align(b, a.getRGB(392, 244, 144, 432, null, 0, 144), 392, 244, 144, 432, -24);
        var body = align(b, a.getRGB(544, 244, 338, 234, null, 0, 338), 544, 244, 338, 234, -24);
        return "tree=" + tree.pixels + "/" + 144 * 432 + " shift (" + tree.dx + " " + tree.dy + ")"
                + " editor=" + body.pixels + "/" + 338 * 234 + " shift (" + body.dx + " " + body.dy + ")"
                + " gutter=" + differences(a, b, 544, 246, 26, 230, body.dx, body.dy) + "/" + 26 * 230
                + " first line=" + differences(a, b, 572, 246, 300, 18, body.dx, body.dy) + "/" + 300 * 18;
    }

    static String compareFocusedScript(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Focused scripting requires the hosted scale-2 capture");
        // Match filename and editor corner independently of the selection. Keep
        // the entire Find bar within the frame for every candidate shift.
        var frame = align(b, a.getRGB(36, 16, 132, 24, null, 0, 132), 36, 16, 132, 24, -16, 40, 2, 66);
        return "header=" + frame.pixels + "/" + 132 * 24
                + " first line=" + differences(a, b, 38, 40, 132, 18, frame.dx, frame.dy) + "/" + 132 * 18
                + " selection=" + differences(a, b, 100, 40, 38, 18, frame.dx, frame.dy) + "/" + 38 * 18
                + " find=" + differences(a, b, 40, 826, 1200, 24, frame.dx, frame.dy) + "/" + 1200 * 24
                + " shift (" + frame.dx + " " + frame.dy + ")";
    }

    static String comparePorter(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Charged Porter requires the hosted scale-2 capture");
        // The two bound rows, including Set and Clear, stay on the publisher screen.
        return "destinations=" + differences(a, b, 310, 318, 660, 64, 0, 0) + "/" + 660 * 64;
    }

    private static String compareAttachment(String label, BufferedImage a, BufferedImage b, boolean recipes,
                                            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Modern Dynamics requires the hosted scale-2 capture");
        // Align once on three open and twelve disabled wells. The side rails are
        // anchored at the top of the content, twelve GUI units higher in the original.
        var grid = align(b, a.getRGB(550, 284, 180, 108, null, 0, 180), 550, 284, 180, 108, -4, 4, 2, 450);
        int buttons = differences(a, b, 568, 410, 144, 40, grid.dx, grid.dy);
        int limit = differences(a, b, 738, 334, 60, 54, grid.dx, grid.dy);
        int left = grid.dx - 2, top = grid.dy + 24;
        int rail = differences(a, b, 426, 264, 36, 144, left, top);
        int recipe = recipes ? differences(a, b, 430, 412, 28, 28, left, top) : 0;
        int tab = differences(a, b, 822, 260, 32, 32, grid.dx + 2, top);
        String result = "sample grid=" + grid.pixels + " settings=" + buttons + " limit=" + limit
                + " upgrades=" + rail + " recipe=" + (recipes ? recipe : "absent") + " folded tab=" + tab;
        if (buttons != 0) result += describeChange(a, b, 568, 410, 144, 40, grid.dx, grid.dy);
        if (grid.pixels + buttons + limit + rail + recipe + tab != 0)
            missing.add(label + " attachment artwork differs " + result);
        return result;
    }

    private static String compareSolidifier(String label, BufferedImage a, BufferedImage b,
                                            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("XP Solidifier requires the hosted scale-2 capture");
        // Forge rounds the 1/16 fill to 8 physical pixels. NeoForge draws 9.
        // Check the entire scale above it, then the animated XP band separately.
        var gauge = align(b, a.getRGB(478, 298, 28, 133, null, 0, 28), 478, 298, 28, 133, -4, 4, 2, 350);
        int change = waterDifference(a, b, gauge, 480, 432, 24, 8);
        int original = 0, captured = 0;
        for (int y = 431; y < 440; y++) for (int x = 480; x < 504; x++) {
            if (xpTint(a.getRGB(x, y))) original++;
            if (xpTint(b.getRGB(x + gauge.dx, y + gauge.dy))) captured++;
        }
        String result = "scale=" + gauge.pixels + " XP ink=" + original + "/" + captured + " mean channel change=" + change;
        boolean filled = !label.equals("mgu-jelly");
        if (gauge.pixels != 0 || change > 12 || (filled ? original < 180 || captured < 180 : original + captured != 0)
                || Math.abs(original - captured) > 12) missing.add(label + " " + result);
        return result;
    }

    private static boolean xpTint(int rgb) {
        return ((rgb >> 8) & 255) - (rgb & 255) > 48;
    }

    private static String compareCoffee(String label, BufferedImage a, BufferedImage b,
                                        java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Coffee Maker requires the hosted scale-2 capture");
        // The 4 B tank has 166 physical pixels of usable height. Its left edge
        // and bottom stay exposed even while the water tooltip is open.
        var tank = new Shift(0, 48, -128);
        // Compare both rails, excluding transparent corners that show the world.
        int frame = differences(a, b, 404, 280, 10, 170, tank.dx, tank.dy);
        int ink = 0;
        if (label.endsWith("-stalled")) {
            // The translucent tooltip covers the right rail at y=358..389.
            // Compare its text mask there and all exposed pixels of both rails.
            frame += differences(a, b, 446, 280, 10, 78, tank.dx, tank.dy)
                    + differences(a, b, 446, 390, 10, 60, tank.dx, tank.dy);
            for (int y = 364; y < 384; y++) for (int x = 450; x < 670; x++) {
                int source = a.getRGB(x, y);
                int target = b.getRGB(x + tank.dx, y + tank.dy);
                // Count the font's off-white as well as pure white, but require
                // every glyph pixel to match its exact original color.
                if ((source & 0xf8f8f8) == 0xf8f8f8) ink++;
                if (((source & 0xf8f8f8) == 0xf8f8f8 || (target & 0xf8f8f8) == 0xf8f8f8)
                        && source != target) frame++;
            }
            if (ink < 400) missing.add(label + " missing original tank tooltip");
        } else frame += differences(a, b, 446, 280, 10, 170, tank.dx, tank.dy);
        int height = label.endsWith("-done") ? 21 : 41;
        int change = waterDifference(a, b, tank, 414, 448 - height, 32, height);
        int originalRows = 0, capturedRows = 0;
        for (int y = 390; y < 448; y++) {
            if (coffeeWater(a, 414, y)) originalRows++;
            if (coffeeWater(b, 414 + tank.dx, y + tank.dy)) capturedRows++;
        }
        String result = "frame=" + frame + " tooltip ink=" + ink + " water rows=" + originalRows + "/" + capturedRows
                + " mean channel change=" + change;
        if (frame != 0 || Math.abs(originalRows - height) > 1 || capturedRows != originalRows || change > 12)
            missing.add(label + " " + result);
        return result;
    }

    private static boolean coffeeWater(BufferedImage image, int x, int y) {
        int blue = 0;
        for (int i = x; i < x + 32; i++) {
            int rgb = image.getRGB(i, y);
            if ((rgb & 255) > ((rgb >> 16) & 255) + 24) blue++;
        }
        return blue >= 24;
    }

    private static String compareWater(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Modern Dynamics requires the hosted scale-2 capture");
        // Anchor on the other four columns. Average the central 12x12 GUI pixels
        // to tolerate different animation frames without accepting washed-out water.
        var anchor = align(b, a.getRGB(586, 284, 144, 108, null, 0, 144), 586, 284, 144, 108, -4, 4, 2, 450);
        int delta = waterDifference(a, b, anchor, 556, 290, 24, 24);
        String result = "grid=" + anchor.pixels + " largest mean water channel change=" + delta;
        if (anchor.pixels != 0 || delta > 12) missing.add(label + " changed water sample " + result);
        return result;
    }

    // The category resolves Baobab Boat, global Search resolves Baobab Boat with Chest.
    // Require their complete white title masks even when no blue line should be present.
    private static String compareBaobabTitle(String label, BufferedImage a, BufferedImage b, boolean scoped,
                                             java.util.List<String> missing) {
        int ink = 0, changed = 0;
        for (int y = 342; y < 358; y++) {
            for (int x = 502; x < (scoped ? 626 : 734); x++) {
                boolean source = (a.getRGB(x, y) & 0xf8f8f8) == 0xf8f8f8;
                boolean target = (b.getRGB(x + 2, y + 28) & 0xf8f8f8) == 0xf8f8f8;
                if (source) ink++;
                if (source != target) changed++;
            }
        }
        String result = " title ink " + ink + " changed " + changed;
        if (ink < (scoped ? 300 : 600) || changed != 0) missing.add(label + result);
        return result;
    }

    // Both clients hover the first result at scale two. Compare the entire
    // category lettering independent of the window's position and backdrop.
    private static java.util.BitSet catalogLabel(BufferedImage frame) throws IOException {
        if (frame.getWidth() != 1280 || frame.getHeight() != 900)
            throw new IOException("Catalog comparison requires the hosted scale-2 capture");
        var glyphs = new java.util.BitSet();
        int first = -1;
        for (int y = 340; y < 454; y++) {
            for (int x = 490; x < 920; x++) {
                int color = frame.getRGB(x, y) & 0xffffff;
                if (color != 0x5555ff && color != 0x5454fc) continue;
                int index = y * frame.getWidth() + x;
                if (first < 0) first = index;
                glyphs.set(index - first);
            }
        }
        return glyphs;
    }

    private static String compareDrawers(String label, BufferedImage a, BufferedImage b,
                                         java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Functional Storage requires the hosted scale-2 capture");
        // Keep every cell and the entire scrollbar together. The search field moves
        // independently into its own row and has a blinking text cursor.
        boolean armory = label.startsWith("drawer-armory");
        int x = armory ? 478 : 482, y = armory ? 292 : 298;
        int width = armory ? 326 : 316, height = armory ? 144 : 142;
        var body = align(b, a.getRGB(x, y, width, height, null, 0, width), x, y, width, height, -24);
        String result = (armory ? "cabinet and scrollbar=" : "drawer and upgrade wells=") + body.pixels;
        if (body.pixels != 0)
            missing.add(label + " " + result + describeChange(a, b, x, y, width, height, body.dx, body.dy));
        return result;
    }

    private static String compareOritechFurnace(String label, BufferedImage a, BufferedImage b, boolean clipped,
                                                java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Oritech requires the hosted scale-2 capture");
        // Anchor both wells and the connecting arrow together. OritechLayout
        // keeps the energy bar on that face and puts Details two GUI pixels
        // further right to clear the replacement border.
        var tray = align(b, a.getRGB(574, 356, 158, 38, null, 0, 158), 574, 356, 158, 38, -140, 20, 2, 460);
        int energy = differences(a, b, 478, 330, 36, 112, tray.dx, tray.dy);
        int panel = differences(a, b, 816, 300, 150, 166, tray.dx + 4, tray.dy);
        verifyEnergyTies();
        int ties = energyTies(a.getSubimage(480, 332, 32, 108),
                b.getSubimage(480 + tray.dx, 332 + tray.dy, 32, 108), clipped);
        String report = "wells and arrow=" + tray.pixels + " energy=" + energy + " adjacent texel ties=" + ties
                + " Details=" + panel;
        if (tray.pixels != 0 || energy != ties || panel != 0)
            missing.add(label + " " + report + describeChange(a, b, 478, 330, 254, 112, tray.dx, tray.dy)
                    + describeChange(a, b, 816, 300, 150, 166, tray.dx + 4, tray.dy));
        return report;
    }

    // EnergyDisplayWidget samples a 24 x 96 strip at 32 x 108. Only y=4+9n
    // hits a texel edge. Accept a *whole* row from the other adjacent texel,
    // provided both neighbors match exactly. The empty strip has nonzero
    // green and blue, the charged strip is pure red, so a fill edge cannot
    // qualify. 1.21.1 rescales the charged part separately, 26.1.2 clips it.
    private static int energyTies(BufferedImage a, BufferedImage b, boolean clipped) {
        int ties = 0;
        for (int y = 4; y < 108; y += 9) {
            int changed = 0;
            boolean above = true, below = true;
            for (int x = 0; x < 32; x++) {
                int up = a.getRGB(x, y - 1), down = a.getRGB(x, y + 1);
                int first = a.getRGB(x, y), second = b.getRGB(x, y);
                if (up != b.getRGB(x, y - 1) || down != b.getRGB(x, y + 1)
                        || ((up & 0xffff) == 0) != ((down & 0xffff) == 0)
                        || (!clipped && (up & 0xffff) == 0)) {
                    above = below = false;
                    break;
                }
                above &= first == up && second == down;
                below &= first == down && second == up;
                if (first != second) changed++;
            }
            if (above || below) ties += changed;
        }
        return ties;
    }

    private static void verifyEnergyTies() throws IOException {
        var a = new BufferedImage(32, 108, BufferedImage.TYPE_INT_RGB);
        var b = new BufferedImage(32, 108, BufferedImage.TYPE_INT_RGB);
        int up = 0xff360b0b, down = 0xff2d0a0a;
        for (int x = 0; x < 32; x++) {
            a.setRGB(x, 3, up); b.setRGB(x, 3, up);
            a.setRGB(x, 4, up); b.setRGB(x, 4, down);
            a.setRGB(x, 5, down); b.setRGB(x, 5, down);
        }
        if (energyTies(a, b, true) != 32 || energyTies(b, a, false) != 32)
            throw new IOException("Rejected exact opposite Oritech energy texels");
        for (int wrong : new int[]{down + 1, 0, up}) {
            b.setRGB(16, 4, wrong);
            if (energyTies(a, b, true) != 0) throw new IOException("Accepted damaged Oritech energy row");
        }
        for (int x = 0; x < 32; x++) {
            b.setRGB(x, 4, 0xffc20000);
            a.setRGB(x, 5, 0xffc20000); b.setRGB(x, 5, 0xffc20000);
        }
        if (energyTies(a, b, true) != 0) throw new IOException("Accepted shifted Oritech fill boundary");
    }

    private static String compareTransferLabel(String label, BufferedImage a, BufferedImage b,
                                               java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Transfer Labels requires the hosted scale-2 capture");
        // Anchor the lower three rows, then compare the first row including both
        // side controls and the item sample. Only the water animation can vary.
        var body = align(b, a.getRGB(490, 342, 300, 108, null, 0, 300), 490, 342, 300, 108, -40, 40, 2, 450);
        boolean fluid = label.startsWith("tl-fluidstack-");
        int fixed = body.pixels + differences(a, b, 490, 306, 60, 36, body.dx, body.dy)
                + differences(a, b, 586, 306, 204, 36, body.dx, body.dy);
        int width = fluid ? 12 : 6;
        var original = labelCount(a, width, 0, 0);
        var desktop = labelCount(b, width, body.dx, body.dy);
        // In 0.2.0 the original count is transparent. Restrict the restored
        // glyph and shadow to the exact text rectangle, including on coal.
        if (!fluid) {
            fixed += differences(a, b, 550, 306, 36, 36, body.dx, body.dy);
            if (original.isEmpty()) fixed -= differences(a, b, 578, 332, 6, 8, body.dx, body.dy);
        }
        String result = "controls + filters + upgrades=" + fixed + " count ink=" + original + "/" + desktop;
        // The same font renders 1K and 3 on both releases. The visible
        // 1.21.1 native masks are the reference when the beta omits its ink.
        String expected = fluid ? "222624238224222222fa2000" : "72208c0a2700";
        if (!expected.equals(desktop) || (!original.isEmpty() && !original.equals(desktop)))
            missing.add(label + " missing or changed filter amount " + result);
        if (fixed != 0) missing.add(label + " " + result + describeChange(a, b, 490, 306, 300, 144, body.dx, body.dy));
        if (fluid) {
            int water = waterDifference(a, b, body, 552, 308, 32, 20);
            result += " animated water mean delta=" + water;
            if (water > 12) missing.add(label + " " + result + describeChange(a, b, 552, 308, 32, 20, body.dx, body.dy));
        }
        return result;
    }

    private static String labelCount(BufferedImage image, int width, int dx, int dy) {
        var mask = java.math.BigInteger.ZERO;
        for (int y = 332; y < 340; y++) for (int x = 584 - width; x < 584; x++) {
            int rgb = image.getRGB(x + dx, y + dy);
            mask = mask.shiftLeft(1);
            if ((rgb & 0xf8f8f8) == 0xf8f8f8) mask = mask.setBit(0);
        }
        return mask.signum() == 0 ? "" : mask.toString(16);
    }

    private static String compareIndustrial(String label, BufferedImage a, BufferedImage b,
                                            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Industrial Foregoing requires the hosted scale-2 capture");
        boolean laser = label.startsWith("industrial-soul");
        // Align the lens, arrow and entire soul gauge together. On the processor
        // use its arrow and nine outputs so changing fluid frames cannot shift the anchor.
        int x = laser ? 560 : 604, w = laser ? 234 : 176, h = laser ? 120 : 112;
        var body = align(b, a.getRGB(x, 306, w, h, null, 0, w), x, 306, w, h, -80, 40, 2, 450);
        int controls = differences(a, b, 480, 434, 320, 28, body.dx, body.dy);
        String result = "body=" + body.pixels + " controls=" + controls;
        if (body.pixels + controls != 0)
            missing.add(label + " " + result + describeChange(a, b, x, 306, w, h, body.dx, body.dy));
        if (!laser) {
            int tanks = differences(a, b, 484, 306, 112, 84, body.dx, body.dy);
            result += " energy and tank scales=" + tanks;
            if (tanks != 0) missing.add(label + " " + result + describeChange(a, b, 484, 306, 112, 84, body.dx, body.dy));
            if (label.endsWith("-filled")) {
                int water = waterDifference(a, b, body, 566, 402, 24, 10);
                result += " animated water mean delta=" + water;
                if (water > 12) missing.add(label + " " + result + describeChange(a, b, 566, 402, 24, 10, body.dx, body.dy));
            }
        }
        return result;
    }

    private static String compareSushi(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Sushi Go Crafting requires the hosted scale-2 capture");
        // The mat includes the changing slots, portions, spices and Craft. Its
        // food tabs get a separate origin when brought into the desktop shell.
        var body = switch (label) {
            case "sushi-cooler_box-combined" -> new Body(550, 304, 180, 144);
            case "sushi-rice_cooker" -> new Body(500, 320, 268, 116);
            case "sushi-fermentation_barrel-filled" -> new Body(520, 358, 40, 40);
            default -> new Body(478, 298, 324, 162);
        };
        int x = body.x, y = body.y, w = body.width, h = body.height;
        var anchor = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -40, 40, 2, 450);
        String result = "body=" + anchor.pixels;
        if (anchor.pixels != 0)
            missing.add(label + " " + result + describeChange(a, b, x, y, w, h, anchor.dx, anchor.dy));
        if (label.startsWith("sushi-roller-")) {
            // Ignore the transparent corners against the original world.
            var rail = align(b, a.getRGB(428, 290, 24, 24, null, 0, 24), 428, 290, 24, 24, -40, 40, 2, 450);
            int tabs = rail.pixels;
            for (int i = 1; i < 6; i++)
                tabs += differences(a, b, 428, 290 + i * 40, 24, 24, rail.dx, rail.dy);
            result += " food tabs=" + tabs;
            if (tabs != 0) missing.add(label + " " + result);
        } else if (label.equals("sushi-fermentation_barrel-filled")) {
            int output = differences(a, b, 620, 358, 140, 40, anchor.dx, anchor.dy);
            int water = waterDifference(a, b, anchor, 588, 378, 22, 12);
            result += " progress and output=" + output + " animated water mean delta=" + water;
            if (output != 0 || water > 12)
                missing.add(label + " " + result + describeChange(a, b, 588, 378, 22, 12, anchor.dx, anchor.dy));
        }
        return result;
    }

    private static String compareMystical(String label, BufferedImage a, BufferedImage b,
                                          java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Mystical Automation requires the hosted scale-2 capture");
        boolean infuser = label.equals("mystical-infuser"), enchanter = label.contains("enchanternator");
        boolean crafter = label.startsWith("mystical-crafter"), jei = label.endsWith("-jei-preview");
        int width = infuser ? 217 : enchanter ? 206 : crafter ? 176 : 196;
        int left = (640 - width) / 2 * 2, top = infuser || enchanter ? 256 : 232;
        var anchor = align(b, a.getRGB(left + 14, top + 34, 86, 156, null, 0, 86),
                left + 14, top + 34, 86, 156, -100, 40, 2, 450);
        int dx = anchor.dx, dy = anchor.dy;
        // Native JEI closes with the cursor highlighting the result, whereas
        // SIU retains the recipe window. Compare the result in the manual
        // pattern frame and all nine physical ingredient hints after JEI.
        int x = left + 2 * (infuser ? 62 : enchanter ? 56 : crafter ? 8 : 18);
        int y = top + 2 * (infuser ? 33 : enchanter ? 67 : 101);
        int w = infuser ? 292 : jei ? 320 : 32;
        int hints = differences(a, b, x, y, w, 32, dx, dy);
        int rx = left + 2 * (enchanter ? 178 : crafter ? 148 : 168);
        int ry = top + 2 * (enchanter ? 47 : crafter ? 48 : 49);
        int output = infuser || jei ? 0 : differences(a, b, rx, ry, 32, 32, dx, dy);
        int grid = jei ? differences(a, b, left + 110, top + 58, 108, 108, dx, dy) : 0;
        String note = "gauge and fuel=" + anchor.pixels + " ingredient hints=" + hints
                + (jei ? " JEI pattern=" + grid : infuser ? "" : " result=" + output);
        if (anchor.pixels + hints + output + grid != 0)
            missing.add(label + " " + note
                    + (hints == 0 ? "" : describeChange(a, b, x, y, w, 32, dx, dy))
                    + (output == 0 ? "" : describeChange(a, b, rx, ry, 32, 32, dx, dy)));
        return note;
    }

    private static String compareFoundry(String label, BufferedImage a, BufferedImage b,
                                         java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Productive Metalworks requires the hosted scale-2 capture");
        // The viewport moves its cells when scrolled. Compare the same scroll state
        // in both captures, including the thumb, fuel gauge and independent upgrade rail.
        var anchor = align(b, a.getRGB(550, 316, 226, 108, null, 0, 226),
                550, 316, 226, 108, -4, 4, 2, 450);
        int dx = anchor.dx, dy = anchor.dy;
        int upgrades = differences(a, b, 792, 298, 36, 144, dx, dy);
        int bezel = differences(a, b, 452, 316, 88, 2, dx, dy) + differences(a, b, 452, 422, 88, 2, dx, dy)
                + differences(a, b, 452, 318, 2, 104, dx, dy) + differences(a, b, 538, 318, 2, 104, dx, dy);
        boolean filled = label.equals("pm-tanks") || label.equals("pm-priority");
        int top = filled ? waterDifference(a, b, anchor, 454, 318, 84, 52)
                : differences(a, b, 454, 318, 84, 52, dx, dy);
        int bottom = filled ? waterDifference(a, b, anchor, 454, 370, 84, 52)
                : differences(a, b, 454, 370, 84, 52, dx, dy);
        String result = "viewport=" + anchor.pixels + " upgrades=" + upgrades + " tank bezel=" + bezel
                + (filled ? " mean channel changes=" : " empty well pixels=") + top + "/" + bottom;
        // Water stays on its original mean channel bound. Molten iron pulses
        // through 20 brightness levels, so validate each half independently
        // against every texel of a single real frame with the publisher's tint.
        boolean metalFirst = label.equals("pm-tanks");
        if (filled) {
            var sprite = ImageIO.read(ROOT.resolve("molten-metal.png").toFile());
            if (sprite == null || sprite.getWidth() != 16 || sprite.getHeight() != 320)
                throw new IOException("Expected the 16 x 320 molten metal animation");
            boolean legacy = switch (Files.readString(REPORT.resolve("metalworks-file.txt")).strip()) {
                case "8558526" -> true;
                case "9629687" -> false;
                default -> throw new IOException("Unknown Productive Metalworks rendering path");
            };
            int y = metalFirst ? 318 : 370;
            result += " iron frames=" + moltenFrame(label + " original", sprite, a, 454, y, legacy, missing)
                    + "/" + moltenFrame(label + " desktop", sprite, b, 454 + dx, y + dy, legacy, missing);
        }
        if (anchor.pixels + upgrades + bezel != 0 || (filled ? (metalFirst ? bottom : top) > 12 : top + bottom != 0))
            missing.add(label + " changed Productive Metalworks " + result
                    + describeChange(a, b, 550, 316, 226, 108, dx, dy)
                    + describeChange(a, b, 452, 316, 88, 108, dx, dy));
        return result;
    }

    private static int moltenFrame(String source, BufferedImage sprite, BufferedImage frame,
                                   int left, int top, boolean legacy, java.util.List<String> missing) {
        // Both MetalworksRegistrator builds register molten_iron as 0xffc49c6d.
        // ProductiveLib draws 16x16 tiles from bottom left at scale 2. For
        // the partial top tile, 0.2.0 trims UVs and 0.4.11 clips a full tile.
        int fewest = Integer.MAX_VALUE, closest = -1;
        String example = "";
        for (int index = 0; index < 20; ++index) {
            int changed = 0;
            String first = "";
            for (int y = 0; y < 52; ++y) {
                int row = y / 2;
                int sy = row >= 10 ? row - 10 : legacy ? row : row + 6;
                for (int x = 0; x < 84; ++x) {
                    int pixel = sprite.getRGB((x / 2) % 16, index * 16 + sy);
                    int expected = 0xff000000;
                    for (int shift = 0; shift <= 16; shift += 8) {
                        int value = (pixel >>> shift) & 255, tint = (0xffc49c6d >>> shift) & 255;
                        expected |= ((value * tint + 127) / 255) << shift;
                    }
                    int actual = frame.getRGB(left + x, top + y);
                    if (actual != expected && changed++ == 0)
                        first = " at (" + x + " " + y + ") expected " + Integer.toHexString(expected)
                                + " found " + Integer.toHexString(actual);
                }
            }
            if (changed == 0) return index;
            if (changed < fewest) {
                closest = index;
                fewest = changed;
                example = first;
            }
        }
        missing.add(source + " molten iron differs from nearest frame " + closest + " by " + fewest + " pixels" + example);
        return -1;
    }

    private static String compareXyTank(String label, BufferedImage a, BufferedImage b,
                                        java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("XyCraft requires the hosted scale-2 capture");
        String release = Files.readString(REPORT.resolve("xycraft-version.txt")).strip();
        // TankUI uses a 45 x 62 well on Forge and a 46 x 66 well on NeoForge.
        // Surrounding animated hexes move even between two empty native states.
        boolean forge = release.equals("0.6.22");
        int top = forge ? 280 : 276, width = forge ? 90 : 92, height = forge ? 124 : 132;
        boolean filled = label.equals("xy-filled");
        int staticHeight = filled ? 390 - top : height;
        var anchor = align(b, a.getRGB(594, top, width, staticHeight, null, 0, width),
                594, top, width, staticHeight, -4, 4, 2, 450);
        int dx = anchor.dx, dy = anchor.dy;
        int edges = 0;
        if (filled) {
            int bottom = top + height - 2;
            edges = differences(a, b, 594, 390, 2, bottom - 390, dx, dy)
                    + differences(a, b, 594 + width - 2, 390, 2, bottom - 390, dx, dy)
                    + differences(a, b, 594, bottom, width, 2, dx, dy);
        }
        int ties = 0;
        if (forge || release.equals("0.7.53")) {
            // TankWidget draws the marker before the frame, across the full
            // 45 GUI units. DrawableFluid starts one GUI unit inside a 46-wide
            // frame. The 4/16 short mark ends 22.5 pixels from either origin.
            int tip = (forge ? 594 : 596) + (45 * 2 * 4) / 16;
            for (int y = forge ? 296 : 294; y < top + staticHeight; y += 32)
                for (int row = y; row < y + 2; ++row)
                    if (xyMarkerTie(a, b, tip, row, dx, dy)) ++ties;
        }
        int delta = filled ? waterDifference(a, b, anchor, 614, 394, 60, 6)
                : differences(a, b, 614, 394, 60, 6, dx, dy);
        String result = "gauge=" + anchor.pixels + " edge=" + edges + " marker ties=" + ties
                + (filled ? " largest mean water channel change=" : " dry well pixels=") + delta;
        if (anchor.pixels != ties || edges != 0 || delta > (filled ? 12 : 0))
            missing.add(label + " changed XyCraft tank " + result
                    + describeChange(a, b, 594, top, width, staticHeight, dx, dy)
                    + describeChange(a, b, 614, 394, 60, 6, dx, dy));
        return result;
    }

    private static boolean xyMarkerTie(BufferedImage a, BufferedImage b, int x, int y, int dx, int dy) {
        int left = a.getRGB(x - 1, y), right = a.getRGB(x + 1, y);
        if (left != 0xff7f0000 || right != 0xff434343 || differences(a, b, x - 1, y, 3, 1, dx, dy) != 1)
            return false;
        int original = a.getRGB(x, y), actual = b.getRGB(x + dx, y + dy);
        return (original == left && actual == right) || (original == right && actual == left);
    }

    private static int waterDifference(BufferedImage a, BufferedImage b, Shift anchor,
                                       int left, int top, int width, int height) {
        int delta = 0;
        for (int shift : new int[]{0, 8, 16}) {
            int sum = 0;
            for (int y = top; y < top + height; ++y)
                for (int x = left; x < left + width; ++x)
                    sum += ((a.getRGB(x, y) >>> shift) & 255)
                            - ((b.getRGB(x + anchor.dx, y + anchor.dy) >>> shift) & 255);
            delta = Math.max(delta, Math.abs(sum) / (width * height));
        }
        return delta;
    }

    private static String compareIndustrialWater(String label, BufferedImage a, BufferedImage b,
                                                 java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900 || b.getWidth() != 1280 || b.getHeight() != 900)
            throw new IOException("MI fluid controls require the hosted scale-2 capture");
        // Check the full frame and every dry cell separately from animated water.
        // Reactor coolant sits one slot above the empty fuel position.
        if (label.equals("mi-reactor-filled"))
            return compareMachineWell(label, a, b, missing, 658, 352, 36, 72, 660, 354, 32, 32);
        if (label.equals("mi-tank-filled"))
            return compareMachineWell(label, a, b, missing, 604, 308, 92, 124, 620, 370, 60, 46);
        if (label.startsWith("mi-bronze-"))
            return compareMachineWell(label, a, b, missing, 622, 362, 36, 36, 624, 364, 32, 32);
        // Locate the pipe using the unchanged priority buttons, or the solar
        // panel using the second well and power indicator beside the water.
        boolean solar = label.equals("mi-solar");
        int x = solar ? 578 : 530, y = solar ? 348 : 380;
        int w = solar ? 164 : 192, h = solar ? 36 : 24;
        var body = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -450, 420, 2, 650);
        int left = solar ? 540 : 608, top = solar ? 350 : 336;
        boolean wet = solar || label.endsWith("-configured") || label.endsWith("-reopen");
        int delta = wet ? waterDifference(a, b, body, left, top, 32, 32)
                        : differences(a, b, left, top, 32, 32, body.dx, body.dy);
        String result = "MI controls=" + body.pixels + (wet ? " water mean change=" : " dry well=") + delta;
        if (body.pixels != 0 || delta > (wet ? 12 : 0))
            missing.add(label + " " + result + describeChange(a, b, left, top, 32, 32, body.dx, body.dy));
        return result;
    }

    private static String compareMachineWell(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing, int x, int y, int w, int h, int left, int top, int width, int height) {
        // The standalone well can move with the window. Use the complete outline
        // to locate it, then require the bezel, empty space and fill line to match.
        var body = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -440, 400, 2, 430);
        boolean dry = label.endsWith("-drain");
        int frame = body.pixels - (dry ? 0 : differences(a, b, left, top, width, height, body.dx, body.dy));
        int delta = dry ? 0 : waterDifference(a, b, body, left, top, width, height);
        String result = "MI well frame=" + frame + " water mean change=" + delta;
        if (frame != 0 || delta > 12)
            missing.add(label + " " + result + describeChange(a, b, x, y, w, h, body.dx, body.dy));
        return result;
    }

    private static String compareItemPipe(String label, BufferedImage a, BufferedImage b,
                                          java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900 || b.getWidth() != 1280 || b.getHeight() != 900)
            throw new IOException("MI item pipe requires the hosted scale-2 capture");
        // Locate the filter bank and mode buttons together. The pointer can still
        // highlight cell one after clearing. The other six columns are stationary.
        var panel = align(b, a.getRGB(494, 288, 306, 108, null, 0, 306), 494, 288, 306, 108, -460, 448, 2, 650);
        int grid = differences(a, b, 530, 288, 216, 108, panel.dx, panel.dy);
        // At the default English locale the stock warning starts after Blue Item Pipe.
        // SIU gives it its own line above the grid. Check the entire line, including
        // the blank area, so repeating a title suffix or dropping a glyph both fail.
        int changes = 0, ink = 0;
        int blank = a.getRGB(800, 264);
        for (int y = 0; y < 18; y++) for (int x = 0; x < 312; x++) {
            int expected = x < 160 ? a.getRGB(626 + x, 264 + y) : blank;
            if (expected != blank) ink++;
            // The face starts four units into the native image. The warning is
            // another four units into that face, at 464 + 2 * (4 + 4).
            if (b.getRGB(480 + panel.dx + x, 252 + panel.dy + y) != expected) changes++;
        }
        String result = "filter grid=" + grid + " warning ink=" + ink + " warning changes=" + changes;
        if (grid != 0 || changes != 0 || (ink > 0) != label.equals("mi-pipe-item"))
            missing.add(label + " MI filter artwork differs " + result);
        return result;
    }

    private static String compareChargingPort(String label, BufferedImage a, BufferedImage b,
                                              java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Reactor indicators require the hosted scale-2 capture");
        // Status leaves ZeroCore's title strip. Eject remains on the translated machine body.
        // Ignore the animated charging rings and the changing battery bar.
        int lamp = differences(a, b, 432, 300, 16, 16, 2, -80);
        int eject = differences(a, b, 768, 332, 32, 32, 0, -116);
        int center = a.getRGB(440, 308);
        int red = center >> 16 & 255, green = center >> 8 & 255, blue = center & 255;
        boolean yellow = green > blue;
        String note = "ZeroCore lamp=" + lamp + " eject=" + eject + " color=" + Integer.toHexString(center);
        if (red <= blue || yellow != label.equals("er-charging") || lamp != 0 || eject != 0)
            missing.add(label + " " + note);
        return note;
    }

    private static String compareFluxName(BufferedImage a, BufferedImage b, java.util.List<String> missing)
            throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Flux device names require the hosted scale-2 capture");
        // The empty field ends at x=785. Its translucent background shows the world, so compare
        // the publisher's opaque grey label and translated prefix independently of the scenery.
        int prefix = 0, changed = 0, tail = 0, originalOverflow = 0, overflow = 0;
        for (int y = 344; y < 360; y++) for (int x = 504; x < 806; x++) {
            // Both pinned renderers rasterize the requested 0xb2b2b2 glyphs at 0xb0b0b0.
            boolean raw = (a.getRGB(x, y) & 0xffffff) == 0xb0b0b0;
            boolean fitted = (b.getRGB(x, y) & 0xffffff) == 0xb0b0b0;
            if (x < 724) {
                if (x >= 564 && raw) prefix++;
                if (raw != fitted) changed++;
            } else if (x < 776) {
                if (fitted) tail++;
            } else if (x >= 788) {
                if (raw) originalOverflow++;
                if (fitted) overflow++;
            }
        }
        String note = "Flux hint prefix=" + prefix + " changed=" + changed + " tail=" + tail
                + " overflow=" + originalOverflow + "/" + overflow;
        if (prefix == 0 || changed != 0 || tail == 0 || originalOverflow == 0 || overflow != 0)
            missing.add("fn-gargantuan_flux_storage " + note);
        return note;
    }

    private static String comparePipe(String label, BufferedImage a, BufferedImage b,
                                      java.util.List<String> missing) throws IOException {
        if (label.startsWith("mi-pipe-item")) return compareItemPipe(label, a, b, missing);
        if (label.startsWith("mi-"))
            return compareIndustrialWater(label, a, b, missing);
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Pipez requires the hosted scale-2 capture");
        String result;
        int changed;
        if (label.equals("pipe-route")) {
            // The real barrel position depends on spawn. Keep the destination
            // well and controls, excluding the dynamic coordinate string.
            var fields = align(b, a.getRGB(478, 240, 324, 148, null, 0, 324), 478, 240, 324, 148, 0, 28, 2, 450);
            int well = differences(a, b, 478, 392, 36, 36, fields.dx, fields.dy);
            int modes = differences(a, b, 714, 390, 88, 40, fields.dx, fields.dy);
            int actions = differences(a, b, 514, 438, 252, 40, fields.dx, fields.dy);
            result = "fields=" + fields.pixels + " destination=" + well + " modes=" + modes + " actions=" + actions;
            changed = fields.pixels + well + modes + actions;
        } else {
            var panel = align(b, a.getRGB(478, 268, 324, 184, null, 0, 324), 478, 268, 324, 184, 0, 28, 2, 450);
            int tabs = 0, ties = 0;
            if (label.equals("pipe-controls")) {
                verifyPipeSampling();
                int file = Integer.parseInt(Files.readString(REPORT.resolve("pipez-file.txt")).strip());
                for (int i = 0; i < 3; ++i) {
                    // Selection moves the item icon two GUI units to the left.
                    int x = i == 0 ? 426 : 430, y = 272 + 50 * i, dx = panel.dx - 2;
                    int raw = differences(a, b, x, y, 32, 32, dx, panel.dy);
                    if (raw == 0) continue;
                    int sampled = pipeSamplingTies(file, i, a, b, x, y, dx, panel.dy);
                    if (raw != sampled)
                        missing.add(label + " tab " + i + describeChange(a, b, x, y, 32, 32, dx, panel.dy));
                    tabs += raw;
                    ties += sampled;
                }
            }
            result = "filter list and controls=" + panel.pixels + " type icons=" + tabs + " adjacent texel ties=" + ties;
            if (panel.pixels != 0) result += describeChange(a, b, 478, 268, 324, 184, panel.dx, panel.dy);
            changed = panel.pixels + tabs - ties;
        }
        if (changed != 0) missing.add(label + " pipe artwork differs " + result);
        return result;
    }

    // The rotated 6x6 pipe_core texture has a top-face texel boundary of
    // slope 1/2 at scale two. Only its two dark corners can select alternate
    // texels. Require the exact colours from opposite sides in BOTH renders.
    private static int pipeSamplingTies(int file, int tab, BufferedImage a, BufferedImage b,
                                        int x, int y, int dx, int dy) {
        if (file != 8351631 || (tab != 0 && tab != 1)) return 0;
        int ties = 0;
        for (int row : new int[]{4, 5, 8, 9}) {
            int px = x + 2 * row + 7, py = y + row;
            int left = a.getRGB(px, py), right = b.getRGB(px + dx, py + dy);
            if (left == right || (left >>> 24) != 255 || (right >>> 24) != 255) continue;
            // The candidate must be the only changed pixel in both axes.
            if (differences(a, b, px - 1, py, 3, 1, dx, dy) != 1
                    || differences(a, b, px, py - 1, 1, 3, dx, dy) != 1) continue;
            int north = a.getRGB(px, py - 1), east = a.getRGB(px + 1, py);
            int south = a.getRGB(px, py + 1), west = a.getRGB(px - 1, py);
            if ((north == left || east == left) && (south == right || west == right)
                    || (north == right || east == right) && (south == left || west == left)) ++ties;
        }
        return ties;
    }

    private static void verifyPipeSampling() throws IOException {
        var a = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        var b = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        int dark = 0xff22222c, light = 0xff606046;
        for (int y = 0; y < 32; ++y) for (int x = 0; x < 32; ++x) {
            int color = 2 * y - x < -7 ? dark : light;
            a.setRGB(x, y, color);
            b.setRGB(x, y, color);
        }
        b.setRGB(17, 5, dark);
        if (pipeSamplingTies(8351631, 0, a, b, 0, 0, 0, 0) != 1
                || pipeSamplingTies(8351631, 1, b, a, 0, 0, 0, 0) != 1
                || pipeSamplingTies(8351631, 2, a, b, 0, 0, 0, 0) != 0
                || pipeSamplingTies(4916633, 0, a, b, 0, 0, 0, 0) != 0)
            throw new IOException("Incorrect boundary sampling or release scope");
        for (int invalid : new int[]{0xff123456, 0}) {
            b.setRGB(17, 5, invalid);
            if (pipeSamplingTies(8351631, 0, a, b, 0, 0, 0, 0) != 0)
                throw new IOException("Invented or missing texel accepted");
        }
        for (int y = 0; y < 32; ++y) for (int x = 0; x < 32; ++x)
            b.setRGB(x, y, 2 * (y - 1) - x < -7 ? dark : light);
        if (pipeSamplingTies(8351631, 0, a, b, 0, 0, 0, 0) != 0)
            throw new IOException("Shifted texture boundary accepted");
    }

    private static String compareBrewer(BufferedImage a, BufferedImage b, java.util.List<String> missing)
            throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Nullscape brewing stand requires the hosted scale-2 capture");
        // The template puts a potion on the left. Align the complete apparatus once,
        // then check the empty blaze powder, central bottle and right bottle glyphs.
        var frame = align(b, a.getRGB(496, 314, 206, 120, null, 0, 206), 496, 314, 206, 120, 20, 60, 2, 450);
        int fuel = differences(a, b, 498, 318, 32, 32, frame.dx, frame.dy);
        int middle = differences(a, b, 622, 400, 32, 32, frame.dx, frame.dy);
        int right = differences(a, b, 668, 386, 32, 32, frame.dx, frame.dy);
        String result = "fuel=" + fuel + " middle=" + middle + " right=" + right + " of 1024 each";
        if (fuel + middle + right != 0) missing.add("crashed-ship slot hints differ " + result);
        return result;
    }

    private static String compareRequester(String label, BufferedImage a, BufferedImage b,
                                           java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("ME Requester requires the hosted scale-2 capture");
        // Both generations place the three request rows in the same rectangle. Include
        // the state buttons, sample, amount, batch, submit and status on a single offset.
        var rows = align(b, a.getRGB(458, 312, 322, 110, null, 0, 322), 458, 312, 322, 110, -32, 32, 2, 380);
        int rail = differences(a, b, 792, 310, 28, 116, rows.dx, rows.dy);
        String summary = "request rows=" + rows.pixels + "/35420 scroll=" + rail
                + "/3248 shift (" + rows.dx + " " + rows.dy + ")";
        if (rows.pixels != 0 || rail != 0) missing.add(label + " requester mismatch " + summary);
        return summary;
    }

    static String compareCloudGlass(String label, BufferedImage original, BufferedImage desktop,
                                    java.util.List<String> missing) throws IOException {
        // The 2.3.0 release has glass blocks but no camera layer. Compare the change
        // in each client separately so the vanilla menu shade can differ from SIU.
        boolean tint = !Files.readString(REPORT.resolve("cloudglass-version.txt")).trim().equals("2.3.0");
        String blue = label.replace("red", "blue") + ".png";
        int a = skyBalance(original) - skyBalance(ImageIO.read(ROOT.resolve("native").resolve(blue).toFile()));
        int b = skyBalance(desktop) - skyBalance(ImageIO.read(ROOT.resolve("desktop").resolve(blue).toFile()));
        if (tint ? a < 20 || b < 20 : Math.abs(a) > 10 || Math.abs(b) > 10)
            missing.add(label + " unexpected red to blue shift original=" + a + " desktop=" + b);
        return "camera red to blue shift original=" + a + " desktop=" + b;
    }

    static int skyBalance(BufferedImage frame) {
        int sum = 0;
        for (int y = 80; y < 112; y++) for (int x = 110; x < 142; x++) {
            int rgb = frame.getRGB(x, y);
            sum += ((rgb >> 16) & 255) - (rgb & 255);
        }
        return sum / (32 * 32);
    }

    static String compareFrequency(String label, BufferedImage a, BufferedImage b,
                                   java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("EnderDrives requires the hosted scale-2 capture");
        // The middle panel is an animated star field. Compare the actual
        // swatches and all six gold arrows over it, then the fixed controls.
        int panel = differences(a, b, 484, 354, 280, 20, 0, 0)
                + differences(a, b, 668, 514, 136, 28, 0, 0);
        // The frequency may have a blinking insertion caret after typing.
        // Cover the entire field on reopen, with the caret out of focus.
        if (label.endsWith("-reopen") || label.endsWith("-handoff"))
            panel += differences(a, b, 478, 516, 130, 24, 0, 0);
        int arrows = 0;
        for (int x : new int[]{540, 640, 740}) {
            panel += differences(a, b, x - 14, 416, 28, 56, 0, 0);
            for (int y : new int[]{386, 480}) {
                int ink = 0;
                for (int row = y; row < y + 22; row++) for (int col = x - 10; col < x + 10; col++) {
                    int source = a.getRGB(col, row), desktop = b.getRGB(col, row);
                    boolean gold = (source >> 16 & 255) > 224, other = (desktop >> 16 & 255) > 224;
                    if (gold) ink++;
                    if ((gold || other) && source != desktop) panel++;
                }
                if (ink < 32) missing.add(label + " missing selector arrow at " + x + " " + y);
                arrows += ink;
            }
        }
        String summary = "selector differences=" + panel + " arrow ink=" + arrows;
        if (panel != 0) missing.add(label + " changed frequency selector " + summary);
        return summary;
    }

    static boolean gridPreview(String label) {
        return label.matches("rs-preview-(list|tree|back|list-restored)") || label.equals("rs-job-ready");
    }

    static boolean cardPermissions(String label) {
        return label.matches("rs-(fallback_)?security_card-(edited|saved|reset|restored)");
    }

    // RS draws the 20x20 vanilla checkbox at 17 GUI units (34 physical
    // pixels). At offsets 8 and 25 the sample lies exactly on a texel
    // boundary: (8.5 or 25.5) * 20 / 34 = 5 or 15. Moving a window may
    // choose either texel. Require both samples to match the exact colors
    // of the neighboring non-tied reference texels, including at corners.
    private static int checkboxTies(BufferedImage a, BufferedImage b, int top, Shift shift) {
        int ties = 0;
        for (int y = 2; y < 32; y++) for (int x = 2; x < 32; x++) {
            int i = x == 8 || x == 25 ? 1 : 0, j = y == 8 || y == 25 ? 1 : 0;
            if (i + j == 0) continue;
            int left = 466 + x, row = top + y;
            int source = a.getRGB(left, row), desktop = b.getRGB(left + shift.dx, row + shift.dy);
            if (source == desktop) continue;
            boolean foundSource = false, foundDesktop = false;
            for (int dy = -j; dy <= j; dy += 2) for (int dx = -i; dx <= i; dx += 2) {
                int neighbor = a.getRGB(left + dx, row + dy);
                foundSource |= source == neighbor;
                foundDesktop |= desktop == neighbor;
            }
            if (foundSource && foundDesktop) ties++;
        }
        return ties;
    }

    static boolean refinedGrid(String label) {
        return label.matches("rs-grid-(search|clear|stow|wheel-send|wheel-take)")
                || label.matches("rs-pin-(automatic|remove|manual|clear)")
                || gridPreview(label) || cardPermissions(label)
                || label.matches("rs-alternative-(cancel|select|retain|clear|plain)")
                || label.matches("rs-classic-(crafting|pattern)_grid-(loaded|cleared)")
                || label.matches("rs-close-(none|(network|inventory)-(x|escape))")
                || label.matches("rs-radio-(deposit|offline|reconnect)")
                || label.matches("rs-flow-(stored|back|escape|details|forward)")
                || label.matches("rs-universal-(grid|crafting|monitor)")
                || label.matches("rs-type-(energy|soul|source|essentia)(-gauge)?");
    }

    static int woodPixels(BufferedImage image, int left, int top) {
        int count = 0;
        for (int y = top; y < top + 32; y++) for (int x = left; x < left + 32; x++) {
            int color = image.getRGB(x, y);
            int red = color >> 16 & 255, green = color >> 8 & 255, blue = color & 255;
            // Neither the gray panel nor the pink "missing" badge counts as oak.
            if (red > green && green > blue + 6) count++;
        }
        return count;
    }

    // The publisher pulses the next available pin at alpha 0.4 + 0.1 * sin(t).
    // Subtract the identical blank cell to its right. The exact silhouette
    // must remain, with one alpha ratio fitting every channel of every pixel.
    private static int pinPulse(BufferedImage a, BufferedImage b, Shift shift) {
        double low = 0.3 / 0.5, high = 0.5 / 0.3;
        int changed = 0;
        for (int y = 102; y < 134; y++) for (int x = 498; x < 530; x++) {
            int source = a.getRGB(x, y), target = b.getRGB(x + shift.dx, y + shift.dy);
            int background = a.getRGB(x + 36, y);
            if ((source == background) != (target == background)) return -1;
            if (source != target) changed++;
            for (int channel = 0; channel <= 16; channel += 8) {
                int base = (background >> channel) & 255;
                int original = ((source >> channel) & 255) - base;
                int desktop = ((target >> channel) & 255) - base;
                // Both blends round to 8-bit channels.
                if (original == 0) {
                    if (Math.abs(desktop) > 2) return -1;
                    continue;
                }
                double ratio = (double) desktop / original, rounding = 2.0 / Math.abs(original);
                low = Math.max(low, ratio - rounding);
                high = Math.min(high, ratio + rounding);
            }
        }
        return low <= high ? changed : -1;
    }

    static String compareRefinedGrid(String label, BufferedImage a, BufferedImage b,
                                     java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Refined Storage requires the hosted scale-2 capture");
        if (cardPermissions(label)) {
            // Native edit/reset keeps the previous caption until reopen. Use the
            // publisher's reopened state as the reference for both immediate and
            // reopened SIU labels. Anchor on all four untouched permissions.
            boolean edited = label.endsWith("-edited") || label.endsWith("-saved");
            String reopened = label.substring(0, label.lastIndexOf('-')) + (edited ? "-saved" : "-restored");
            var oracle = label.equals(reopened) ? a
                    : ImageIO.read(ROOT.resolve("native").resolve(reopened + ".png").toFile());
            var rows = align(b, oracle.getRGB(466, 178, 312, 142, null, 0, 312), 466, 178, 312, 142, -24, 24, 2, 250);
            int captions = differences(oracle, b, 502, 106, 192, 72, rows.dx, rows.dy);
            int checks = 0, ties = 0;
            for (int y = 106; y <= 286; y += 36) ties += checkboxTies(oracle, b, y, rows);
            for (int y : new int[]{106, 142}) {
                // Ignore the pointer-dependent focus outline. Require the two
                // changed markers independently so paired empty labels fail.
                checks += differences(oracle, b, 468, y + 2, 30, 30, rows.dx, rows.dy);
                int marker = 0;
                for (int yy = y; yy < y + 34; yy++) for (int x = 586; x < 640; x++)
                    if ((oracle.getRGB(x, yy) & 255) < 120) marker++;
                if (edited ? marker < 16 : marker != 0) missing.add(label + " wrong marker on row " + y + ": " + marker);
            }
            String summary = "reference=" + reopened + " unchanged=" + rows.pixels
                    + " captions=" + captions + " ticks=" + checks + " exact sampling ties=" + ties;
            if (rows.pixels + captions + checks != ties) {
                summary += " offset=(" + rows.dx + " " + rows.dy + ") unchanged"
                        + describeChange(oracle, b, 466, 178, 312, 142, rows.dx, rows.dy)
                        + " first tick" + describeChange(oracle, b, 468, 108, 30, 30, rows.dx, rows.dy)
                        + " second tick" + describeChange(oracle, b, 468, 144, 30, 30, rows.dx, rows.dy);
                missing.add(label + " changed card permissions " + summary);
            }
            return summary;
        }
        if (gridPreview(label)) {
            // This publisher-owned dialog is centered. Exclude the amount cursor and
            // the zoom animation. Keep every list cell, both tree nodes and the footer.
            int body = differences(a, b, 400, 394, 482, 242, 0, 0);
            int controls = differences(a, b, 400, 644, 480, 40, 0, 0);
            int output = differences(a, b, 690, 286, 52, 52, 0, 0);
            boolean list = !label.matches("rs-preview-(tree|back)");
            int planks = woodPixels(a, list ? 406 : 625, list ? 410 : 457);
            int log = woodPixels(a, list ? 554 : 625, list ? 410 : 539);
            String summary = "body=" + body + "/116644 actions=" + controls + "/19200 output=" + output
                    + "/2704 plank pixels=" + planks + " log pixels=" + log;
            if (body + controls + output != 0 || planks < 100 || log < 100)
                missing.add(label + " changed the Grid crafting preview " + summary);
            return summary;
        }
        if (label.startsWith("rs-alternative-")) {
            // The publisher centers this dialog on both loaders. Compare the amount, sand,
            // query before its blinking caret, checkbox, all three variants and action buttons.
            int changed = differences(a, b, 536, 322, 140, 24, 0, 0)
                    + differences(a, b, 690, 310, 52, 52, 0, 0)
                    + differences(a, b, 494, 442, 142, 16, 0, 0)
                    + differences(a, b, 466, 478, 18, 18, 0, 0)
                    + differences(a, b, 464, 504, 108, 36, 0, 0)
                    + differences(a, b, 460, 622, 358, 40, 0, 0);
            // The hover stripe behind the label follows the pointer. Its dark ink must match.
            int glyphs = 0, check = 0;
            for (int y = 478; y < 496; y++) for (int x = 490; x < 640; x++) {
                int ink = a.getRGB(x, y);
                if ((ink & 255) < 120) glyphs++;
                if (((ink & 255) < 120 || (b.getRGB(x, y) & 255) < 120) && ink != b.getRGB(x, y)) changed++;
            }
            // The one-pixel focus outline is white even on a cleared box. Its 68 pixels
            // are compared above. Count only the 19 tick pixels inside the outline.
            for (int y = 479; y < 495; y++) for (int x = 467; x < 483; x++)
                if ((a.getRGB(x, y) & 255) > 235) check++;
            String summary = "dialog differences=" + changed + " label ink=" + glyphs + " check ink=" + check;
            boolean selected = label.matches("rs-alternative-(cancel|select|retain)");
            if (changed != 0 || glyphs != 628 || check != (selected ? 19 : 0))
                missing.add(label + " changed Processing Pattern editor " + summary);
            return summary;
        }
        if (label.startsWith("rs-classic-")) {
            boolean pattern = label.startsWith("rs-classic-pattern");
            // The original Pattern Grid holds the pointer above storage cell one
            // after withdrawal. Use the other eight and the rail as a common anchor.
            int x = pattern ? 462 : 426, y = pattern ? 100 : 94, width = 786 - x;
            int top = pattern ? 504 : 534;
            var row = align(b, a.getRGB(x, y, width, 36, null, 0, width), x, y, width, 36, -24, 24, 2, 150);
            int matrix = differences(a, b, 462, top, 260, 108, row.dx, row.dy);
            int controls = pattern ? differences(a, b, 754, top, 36, 108, row.dx, row.dy)
                    + differences(a, b, 426, 616, 256, 26, row.dx, row.dy) : 0;
            int sample = differences(a, a, 464, top + 2, 32, 32, 36, 0);
            String summary = "storage=" + row.pixels + "/" + (width * 36) + " matrix and output=" + matrix
                    + "/28080 controls=" + controls + " sample pixels=" + sample
                    + " shift (" + row.dx + " " + row.dy + ")";
            if (row.pixels + matrix + controls != 0 || (label.endsWith("-loaded") ? sample < 400 : sample != 0))
                missing.add(label + " changed classic grid " + summary);
            return summary;
        }
        if (label.startsWith("rs-close-")) {
            // The first storage row and scrollbar establish the projection.
            // Keep the complete matrix, clear buttons, arrow and output in registration.
            var row = align(b, a.getRGB(460, 96, 360, 36, null, 0, 360), 460, 96, 360, 36, -24, 24, 2, 150);
            int matrix = differences(a, b, 496, 536, 260, 108, row.dx, row.dy);
            // Compare the original occupied cell to the empty cell beside it.
            // Identical empty windows cannot prove that the retained stack rendered.
            int stored = differences(a, a, 462, 98, 32, 32, 36, 0);
            int retained = differences(a, a, 498, 538, 32, 32, 36, 0);
            boolean network = label.startsWith("rs-close-network-");
            boolean keep = label.equals("rs-close-none");
            String summary = "storage=" + row.pixels + "/12960 matrix and output=" + matrix
                    + "/28080 stone pixels=" + stored + " stored " + retained + " retained"
                    + " shift (" + row.dx + " " + row.dy + ")";
            if (row.pixels + matrix != 0 || (network ? stored < 400 : stored != 0)
                    || (keep ? retained < 400 : retained != 0)) {
                missing.add(label + " wrong visible matrix destination " + summary);
            }
            return summary;
        }
        if (label.startsWith("rs-type-")) {
            // Align on all nine filter slots. The 50% gauge must keep the
            // publisher's position relative to the slots, even on hover.
            var slots = align(b, a.getRGB(478, 264, 324, 36, null, 0, 324), 478, 264, 324, 36, -24, 24, 2, 218);
            // The original tooltip covers the rightmost two pixels on hover.
            int width = label.endsWith("-gauge") ? 34 : 36;
            int gauge = differences(a, b, 622, 332, width, 144, slots.dx, slots.dy);
            int upper = 0, lower = 0;
            for (int y = 334; y < 474; y++) {
                int rgb = a.getRGB(640, y);
                int red = rgb >> 16 & 255;
                if ((rgb >> 8 & 255) > red + 32 && (rgb & 255) > red + 32) {
                    if (y < 404) upper++;
                    else lower++;
                }
            }
            String summary = "filter slots=" + slots.pixels + "/11664 gauge=" + gauge + "/" + width * 144
                    + " original fill upper=" + upper + "/70 lower=" + lower + "/70"
                    + " shift (" + slots.dx + " " + slots.dy + ")";
            if (upper != 0 || lower != 70 || slots.pixels + gauge != 0)
                missing.add(label + " changed provider storage " + summary);
            return summary;
        }
        if (label.startsWith("rs-radio-") || label.startsWith("rs-universal-")) {
            // Anchor the whole strip at the first of the three tabs. Comparing the
            // following two at fixed offsets catches a detached or clipped tab.
            boolean tasks = label.equals("rs-universal-monitor");
            int x = tasks ? 904 : 808;
            int y = tasks ? 534 : label.equals("rs-universal-crafting") ? 694 : 692;
            var tab = align(b, a.getRGB(x, y, 32, 32, null, 0, 32), x, y, 32, 32,
                    tasks ? 204 : 12, tasks ? 248 : 56, 2, 556);
            int crafting = differences(a, b, x, y + 52, 32, 32, tab.dx, tab.dy);
            int monitor = differences(a, b, x, y + 104, 32, 32, tab.dx, tab.dy);
            String summary = "tab changes per 1024 grid=" + tab.pixels + " crafting=" + crafting + " monitor=" + monitor
                    + " shift (" + tab.dx + " " + tab.dy + ")";
            if (tab.pixels + crafting + monitor != 0) missing.add(label + " changed Universal Grid strip " + summary);
            return summary;
        }
        if (label.matches("rs-flow-(stored|back|escape)")) {
            // A clipped row can remain clickable. Check the Stone tile and frame
            // pixel for pixel. The live rate can change between captures.
            var icon = align(b, a.getRGB(398, 256, 46, 50, null, 0, 46), 398, 256, 46, 50, -24, 24, 2, 146);
            int frame = differences(a, b, 444, 256, 104, 12, icon.dx, icon.dy)
                    + differences(a, b, 444, 296, 104, 10, icon.dx, icon.dy)
                    + differences(a, b, 544, 268, 4, 28, icon.dx, icon.dy);
            int before = 0, after = 0;
            for (int y = 268; y < 296; y++) for (int x = 444; x < 544; x++) {
                if ((a.getRGB(x, y) >> 8 & 255) > 235) before++;
                if ((b.getRGB(x + icon.dx, y + icon.dy) >> 8 & 255) > 235) after++;
            }
            String summary = "Stone=" + icon.pixels + "/2300 frame=" + frame + "/2400 rate ink="
                    + before + " original " + after + " SIU shift (" + icon.dx + " " + icon.dy + ")";
            if (icon.pixels + frame != 0 || before == 0 || after == 0)
                missing.add(label + " clipped Flow resource row " + summary);
            return summary;
        }
        if (label.startsWith("rs-flow-")) {
            // Exclude the animated chart and rate fields. The header contains
            // the entire Stone icon and name. Verify both against the fixed legend.
            var header = align(b, a.getRGB(400, 236, 128, 40, null, 0, 128), 400, 236, 128, 40, -24, 24, 2, 146);
            int legend = differences(a, b, 402, 506, 300, 28, header.dx, header.dy);
            // The 1.21.1 renderer uses fcfcfc/3e3e3e for white text and
            // shadow. The 26.1.2 renderer uses ffffff/3f3f3f for the same glyphs.
            int ink = 0, shadow = 0;
            for (int y = 248; y < 264; y++) for (int x = 452; x < 514; x++) {
                int rgb = a.getRGB(x, y) & 0xffffff;
                if (rgb == 0xfcfcfc || rgb == 0xffffff) ink++;
                if (rgb == 0x3e3e3e || rgb == 0x3f3f3f) shadow++;
            }
            String summary = "item and name=" + header.pixels + "/5120 legend=" + legend
                    + "/8400 original text pixels=" + ink + " shadow=" + shadow
                    + " shift (" + header.dx + " " + header.dy + ")";
            if (ink != 252 || shadow != 204 || header.pixels + legend != 0)
                missing.add(label + " changed Flow detail " + summary);
            return summary;
        }
        // The pointer is outside the network in these frames. Keep the first stack,
        // amount and scrollbar together with the other 134 cells when aligning.
        var body = align(b, a.getRGB(460, 100, 360, 540, null, 0, 360), 460, 100, 360, 540, -24, 24, 2, 140);
        int first = differences(a, b, 460, 100, 36, 36, body.dx, body.dy);
        // The attached buttons move two GUI units left and up relative to the grid.
        // Their transparent corners reveal different world backgrounds.
        int buttons = 0;
        for (int row = 0; row < 7; row++)
            buttons += differences(a, b, 408, 76 + row * 40, 32, 32, body.dx - 4, body.dy - 4);
        String summary = "cells and scroll=" + body.pixels + "/194400 shift (" + body.dx + " " + body.dy
                + ") first=" + first + "/1296 buttons=" + buttons + "/7168";
        int pulse = 0;
        if (label.startsWith("rs-pin-")) {
            // With a pin the first row holds its copy and storage starts one row
            // lower. Both become one visible stack again after each removal.
            boolean pinned = label.equals("rs-pin-automatic") || label.equals("rs-pin-manual");
            int top = woodPixels(a, 462, 102), next = woodPixels(a, 462, 138);
            int pin = differences(a, a, 498, 102, 32, 32, 36, 0);
            if (pinned) pulse = pinPulse(a, b, body);
            summary += " oak pixels=" + top + "/" + next + " pin pixels=" + pin + " animated=" + pulse;
            if (top < 100 || (pinned ? next < 100 || pin < 40 : next != 0 || pin != 0))
                missing.add(label + " unexpected Grid pin or stored stack " + summary);
        }
        if (body.pixels != pulse || buttons != 0) missing.add(label + " changed grid artwork " + summary);
        if (label.equals("rs-grid-search")) {
            // Ignore the blinking insertion caret at the end of the query.
            int query = differences(a, b, 636, 76, 74, 18, body.dx, body.dy);
            summary += " query=" + query + "/1332";
            if (query != 0) missing.add(label + " changed query lettering " + query);
        }
        return summary;
    }

    static String compareModularStorage(String label, BufferedImage a, BufferedImage b,
                                        java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Modular Storage requires the hosted scale-2 capture");
        // The bank moves to a side rail independent of both the virtual rows and crafting drawer.
        var rows = align(b, a.getRGB(394, 136, 492, 460, null, 0, 492), 352, 136, 492, 460, -24);
        var bank = align(b, a.getRGB(392, 610, 164, 150, null, 0, 164), 858, 610, 164, 150, -24);
        var drawer = align(b, a.getRGB(258, 140, 110, 398, null, 0, 110), 208, 140, 110, 398, -24);
        int card = differences(a, b, 394, 612, 32, 32, bank.dx + 466, bank.dy);
        if (label.equals("rf-modular-locked") && card != 0)
            missing.add(label + " lock mask differs on " + card + " of 1024 occupied card pixels");
        String count = "";
        if (label.equals("rf-modular-filtered")) {
            // The filtered top row holds exactly seven diamonds regardless of backing slot.
            // Include both the glyph and its shadow, aligned with the row, never independently.
            int changed = differences(a, b, 422, 154, 14, 16, rows.dx - 42, rows.dy);
            count = " count=" + changed + "/" + 14 * 16;
            if (changed != 0) missing.add(label + " diamond quantity differs over the item" + count);
        }
        return "rows=" + rows.pixels + "/" + 492 * 460 + " shift (" + (rows.dx - 42) + " " + rows.dy + ")"
                + " first row=" + differences(a, b, 398, 138, 452, 32, rows.dx - 42, rows.dy) + "/" + 452 * 32
                + count
                + " controls=" + bank.pixels + "/" + 164 * 150 + " shift (" + (bank.dx + 466) + " " + bank.dy + ")"
                + " card=" + card + "/" + 32 * 32
                + " crafting=" + drawer.pixels + "/" + 110 * 398 + " shift (" + (drawer.dx - 50) + " " + drawer.dy + ")";
    }

    static String compareShortMachine(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("RFTools requires the hosted scale-2 capture");
        // The 180 x 152 Infuser and Builder both start the player inventory
        // at y=69. Compare the whole 176 x 67 working area as a unit.
        var body = align(b, a.getRGB(464, 302, 352, 134, null, 0, 352), 464, 302, 352, 134, -24);
        return "machine=" + body.pixels + "/" + 352 * 134 + " shift (" + body.dx + " " + body.dy + ")";
    }

    static String compareController(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("XNet requires the hosted scale-2 capture");
        // XNet adds 80 units west of the original centered menu. SIU centers
        // the entire window including its 18-unit east rail, a 62-pixel shift.
        // Align both halves independently to observe any change at the gutter.
        var list = align(b, a.getRGB(234, 222, 326, 454, null, 0, 326), 296, 222, 326, 454, -24);
        var editor = align(b, a.getRGB(564, 222, 324, 296, null, 0, 324), 626, 222, 324, 296, -24);
        return "strip=" + list.pixels + "/" + 326 * 454 + " shift (" + (62 + list.dx) + " " + list.dy + ")"
                + " editor=" + editor.pixels + "/" + 324 * 296 + " shift (" + (62 + editor.dx) + " " + editor.dy + ")";
    }

    private static String compareCoven(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Witchery requires the hosted scale-2 capture");
        boolean wheel = label.startsWith("cov-wheel");
        int dx = wheel ? -2 : 0, dy = wheel ? -90 : -94;
        // The native hay bale and jar tooltips cover different input wells.
        // All output wells and the start of each progress path stay unobscured.
        int size = wheel ? 36 : 72;
        int outputs = differences(a, b, wheel ? 694 : 690, wheel ? 348 : 334, size, size, dx, dy);
        int x = wheel ? 588 : 598, y = wheel ? 372 : 364;
        int progress = differences(a, b, x, y, wheel ? 30 : 10, wheel ? 42 : 8, dx, dy);
        int expected = label.endsWith("-processing") ? 0xffffff : 0x8b8b8b;
        boolean active = (a.getRGB(wheel ? 612 : 600, wheel ? 400 : 366) & 0xffffff) == expected;
        String result = "outputs=" + outputs + "/" + size * size + " changed progress pixels=" + progress
                + " expected progress state=" + active;
        if (outputs != 0 || progress != 0 || !active) missing.add(label + " " + result);
        return result;
    }

    private static String compareStarlight(String label, BufferedImage a, BufferedImage b,
                                           java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Eternal Starlight requires the hosted scale-2 capture");
        boolean crate = label.equals("starlight-crate");
        boolean catalyst = label.startsWith("starlight-catalyst");
        boolean running = label.endsWith("-running");
        boolean result = label.endsWith("-result");
        Body art = crate ? new Body(478, 298, 324, 144) : catalyst ? new Body(478, 336, 324, 72)
                : new Body(482, 310, 282, 114);
        int dx = crate || catalyst ? 0 : 16;
        int dy = crate ? -106 : catalyst ? -72 : -88;
        int changed = differences(a, b, art.x, art.y, art.width, art.height, dx, dy);
        int fixed = changed;
        // The original title can descend below the top of the tall output well.
        // Its baseline is outside the ingredient grid, which starts at y=316.
        if (!crate && !catalyst) fixed -= differences(a, b, 482, 310, 220, 6, dx, dy);
        var details = new StringBuilder();
        if (running || result) {
            // The two clients do not tick in lockstep. Demand the same active art at
            // the same coordinates in each gauge, relative to the idle publisher image.
            var idle = ImageIO.read(ROOT.resolve("native").resolve(catalyst
                    ? "starlight-catalyst.png" : "starlight-alloy.png").toFile());
            var gauges = catalyst ? new Body[]{new Body(478, 336, 36, 36)}
                    : new Body[]{new Body(482, 356, 32, 30), new Body(634, 352, 32, 32), new Body(642, 316, 52, 36)};
            for (int i = 0; i < gauges.length; i++) {
                var gauge = gauges[i];
                int active = 0;
                for (int y = gauge.y; y < gauge.y + gauge.height; y++)
                    for (int x = gauge.x; x < gauge.x + gauge.width; x++) {
                        int source = a.getRGB(x, y);
                        if (source == b.getRGB(x + dx, y + dy) && source != idle.getRGB(x, y)) active++;
                    }
                fixed -= differences(a, b, gauge.x, gauge.y, gauge.width, gauge.height, dx, dy);
                details.append(" gauge").append(i).append(" shared active=").append(active);
                // The work arrow resets when the three ingots appear.
                if (active < 4 && !(result && i == 2)) missing.add(label + " no active gauge " + i);
            }
            // Secondary stacks roll random quantities. Their count shadow can
            // reach the lower right rim. Keep the complete main ingot result.
            if (result) for (int x : new int[]{694, 730}) {
                fixed -= differences(a, b, x, 390, 32, 32, dx, dy);
                fixed -= differences(a, b, x + 32, 406, 2, 18, dx, dy);
                fixed -= differences(a, b, x + 20, 422, 12, 2, dx, dy);
            }
        }
        String note = "shift (" + dx + " " + dy + ") raw differences=" + changed
                + " fixed differences=" + fixed + details;
        if (fixed != 0) missing.add(label + " " + note + describeChange(a, b, art.x, art.y, art.width, art.height, dx, dy));
        return note;
    }

    private static String comparePocket(String label, BufferedImage a, BufferedImage b,
                                        java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Pocket Storage requires the hosted scale-2 capture");
        // Include the top and bottom bevels, all count glyphs, the hover on the
        // seventh cell and the entire scroll rail. Only the title changes color.
        int cells = differences(a, b, 478, 304, 324, 152, 0, -124);
        // Operator inspection has no item source. Its first title control starts at desktop x=676.
        boolean inspection = label.equals("pocket-inspect");
        int end = inspection ? 680 : 752;
        int ink = 0, title = 0;
        for (int y = 282; y < 300; y++) {
            for (int x = 478; x < end; x++) {
                boolean source = (a.getRGB(x, y) & 255) < 100;
                if (source) ink++;
                if (source != ((b.getRGB(x - 4, y - 140) & 255) < 100)) title++;
            }
        }
        String result = "changed grid pixels=" + cells + "/49248 title=" + title + "/" + ink;
        if (cells != 0) result += differenceExtent(a, b, 478, 304, 324, 152, new Shift(cells, 0, -124));
        if (cells != 0 || (inspection ? ink != 224 : ink < 1000) || title != 0) missing.add(label + " " + result);
        return result;
    }

    private static String compareColony(String label, BufferedImage a, BufferedImage b,
                                        java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Colony requires the hosted scale-2 capture");
        String detail = "";
        int changed;
        if (label.equals("colony-nile") || label.equals("colony-hive")) {
            // BlockUI renders the author and title glyphs over the live world.
            changed = differences(a, b, 220, 490, 160, 160, 0, 0)
                    + differences(a, b, 226, 654, 158, 22, 0, 0)
                    + differences(a, b, 528, 224, label.endsWith("hive") ? 38 : 32, 16, 0, 0);
            int letters = 0, decoration = changed, partial = 0, peak = 0;
            for (int y = 350; y < 678; y++) for (int x = 350; x < 890; x++) {
                if (y > 424 && (x < (y < 650 ? 382 : 396) || y < 490)) continue;
                int rgb = a.getRGB(x, y);
                if ((rgb >> 16 & 255) < 220 || (rgb >> 8 & 255) < 220) continue;
                letters++;
                int other = b.getRGB(x, y);
                if (rgb == other) continue;
                // The small description is filtered onto live terrain. A
                // translucent edge can round differently by one channel level.
                // Keep every opaque sample and every other control exact.
                if (y >= 550 && y < 620 && rgb != 0xfffcfcfc && other != 0xfffcfcfc) {
                    partial++;
                    int delta = 0;
                    for (int bit = 0; bit < 24; bit += 8)
                        delta = Math.max(delta, Math.abs((rgb >>> bit & 255) - (other >>> bit & 255)));
                    peak = Math.max(peak, delta);
                    if (delta == 1) continue;
                }
                changed++;
            }
            if (letters < 2000) missing.add(label + " missing style title " + letters);
            detail = " style ink=" + letters + " icon, Select and filter=" + decoration
                    + " blended text=" + partial + " peak=" + peak;
        } else if (label.equals("colony-piston") || label.equals("colony-range")) {
            // Include both color selectors, Range, Speed and Confirm. Stop at
            // the end of the digit to leave out the native blinking caret.
            changed = differences(a, b, 600, 415, 160, 24, 0, 0) + differences(a, b, 600, 455, 160, 24, 0, 0)
                    + differences(a, b, 594, 492, 18, 84, 0, 0) + differences(a, b, 540, 586, 160, 22, 0, 0);
        } else if (label.equals("colony-gate") || label.equals("colony-variant")) {
            // The input fixture moves the cutter to clear the detached inventory.
            var shift = align(b, a.getRGB(510, 280, 36, 40, null, 0, 36), 510, 280, 36, 40, -392, 24, 2, 280);
            changed = differences(a, b, 410, 278, 456, 178, shift.dx, shift.dy);
            detail = " cutter " + shift;
        } else if (label.startsWith("colony-citizen")) {
            // The Forge portrait's duplicated floating name crosses the upper
            // right cell and helmet in the original. Compare the unobscured
            // parts and verify the empty corner from the adjacent cell.
            var shift = align(b, a.getRGB(408, 326, 288, 108, null, 0, 288), 408, 326, 288, 108, -24);
            int dx = shift.dx, dy = shift.dy;
            changed = shift.pixels + differences(a, b, 696, 362, 36, 72, dx, dy)
                    + differences(a, b, 660, 326, 36, 36, dx + 36, dy)
                    + differences(a, b, 838, 326, 36, 11, dx, dy)
                    + differences(a, b, 838, 351, 36, 119, dx, dy);
            // The nameplate covers y=337..350. Recover just those rows
            // from the clean armor slot background and the head silhouette
            // in the unobscured NeoForge menu. Retain both eyes and edges.
            int outline = a.getRGB(850, 334);
            for (int row = 337; row <= 350; row++) for (int col = 0; col < 36; col++) {
                int v = (row - 326) / 2, u = Math.min(col, 35 - col) / 2;
                boolean icon = v == 5 || v >= 11 ? u == 5 : u == 4 || v == 9 && (u == 6 || u == 7);
                int rgb = icon ? outline : a.getRGB(660 + col, row);
                if (b.getRGB(838 + col + dx, row + dy) != rgb) changed++;
            }
            int letters = 0;
            for (int y = 300; y < 316; y++) for (int x = 554; x < 762; x++) {
                boolean glyph = (a.getRGB(x, y) & 255) < 120;
                if (glyph) letters++;
                if (glyph != ((b.getRGB(x + dx - 146, y + dy - 4) & 255) < 120)) changed++;
            }
            if (letters < 500) missing.add(label + " missing citizen name " + letters);
            detail = " citizen " + shift + " name ink=" + letters;
        } else if (label.matches("colony-(rack|grave|building)(-stored)?")) {
            boolean grave = label.startsWith("colony-grave");
            int y = grave ? 262 : 316, h = grave ? 180 : 108;
            var shift = align(b, a.getRGB(478, y, 324, h, null, 0, 324), 478, y, 324, h, -24);
            changed = shift.pixels;
            if (grave) {
                // Native pointer highlights the fifth cell in the last row.
                changed += differences(a, b, 478, 442, 146, 36, shift.dx, shift.dy)
                        + differences(a, b, 656, 442, 146, 36, shift.dx, shift.dy);
            }
            detail = " stock " + shift;
        } else {
            boolean brew = label.equals("colony-brewing");
            // Sand and red sand both make glass. The recipe result, switch,
            // furnace controls and fuel area must still match the publisher.
            boolean smelt = label.equals("colony-jei-smelting-preview");
            int x = brew ? 496 : smelt ? 614 : label.equals("colony-furnace") ? 574 : 522;
            int width = (brew ? 702 : x == 522 ? 754 : 738) - x;
            var shift = align(b, a.getRGB(x, 316, width, 108, null, 0, width), x, 316, width, 108,
                    label.equals("colony-result") ? -408 : -110, 24, 2, 320);
            changed = shift.pixels;
            // The trailing y of Inventory reaches x=577 below the left
            // bottle. Only the middle bottle extends into the label band.
            if (brew) changed += differences(a, b, 578, 424, 124, 10, shift.dx, shift.dy);
            if (smelt) changed += differences(a, b, 574, 352, 40, 72, shift.dx, shift.dy);
            // Done is re-centered below the workspace after removing the hotbar.
            changed += differences(a, b, 466, 624, 300, 40, shift.dx + 24, shift.dy - (brew ? 180 : 184));
            detail = " lesson " + shift;
        }
        String result = "changed pixels=" + changed + detail;
        if (changed != 0) missing.add(label + " " + result);
        return result;
    }

    // The unbound scroll in player slot 10 and the recorded scroll in the nexus
    // share one interpolated sprite at the same game tick. The 19 atlas frames
    // change only these spans of visible texels (texture coordinates, scale 2).
    private static int animatedWarpPixels(BufferedImage a, BufferedImage b, int dx, int dy) {
        int[] start = {8, 7, 7, 8, 4, 3, 3, 6, 7, 7}, end = {12, 13, 14, 14, 14, 14, 9, 10, 10, 10};
        int animated = 0;
        for (int i = 0; i < start.length; i++)
            animated += differences(a, b, 588 + 2 * start[i], 322 + 2 * i, 2 * (end[i] - start[i]), 2, dx, dy);
        return animated;
    }

    // SpiritTransporterGui's SizedImageButton scales a 20x20 sprite to 18 GUI
    // units. Exactly seventeen texels have alpha 253. In the hosted pass these
    // combine with the light panel, while the original blit writes raw RGB.
    private static int filterButtonBlend(int x, int y, int source, int desktop) {
        int u = (2 * x + 1) * 20 / 72, v = (2 * y + 1) * 20 / 72;
        int rgb = switch (v) {
            case 5, 13 -> u == 7 ? 0x717171 : -1;
            case 9 -> u == 11 ? 0x717171 : -1;
            case 11 -> u == 13 ? 0x717171 : -1;
            case 12 -> u == 6 ? 0x717171 : -1;
            case 14 -> u == 4 ? 0x717171 : -1;
            case 15 -> u == 5 || u == 13 ? 0x717171 : -1;
            case 16 -> u == 15 ? 0x717171 : -1;
            case 19 -> u >= 11 && u <= 18 ? 0x030303 : -1;
            default -> -1;
        };
        return rgb != -1 && source == (0xff000000 | rgb) && desktop == source + 0x020202 ? 1 : 0;
    }

    // Native backgrounds leave the corners and the spaces around each health
    // pip transparent. Use the publisher's alpha channel, never a screenshot diff,
    // to identify every opaque texel, including the slots and their live content.
    private static String compareAssemblerVis(BufferedImage a, BufferedImage b, java.util.List<String> missing)
            throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Expected scale-2 Arcane Assembler captures");
        var shift = align(b, a.getRGB(480, 262, 180, 14, null, 0, 180), 480, 262, 180, 14, -240, 240, 2, 480);
        int body = differences(a, b, 472, 280, 324, 164, shift.dx, shift.dy)
                - differences(a, b, 682, 322, 100, 14, shift.dx, shift.dy);
        // Only the balance varies between world seeds. The publisher centers the entire line.
        int oldEnd = 0, newEnd = 0, original = 0, color = 0, digits = 0, previous = 0;
        for (int y = 322; y < 336; y++) for (int x = 682; x < 782; x++) {
            int left = a.getRGB(x, y) & 0xffffff;
            int right = b.getRGB(x + shift.dx, y + shift.dy) & 0xffffff;
            if (left != 0xcbccd4) {
                if (original != 0 && original != left) throw new IOException("Mixed original assembler label colors");
                original = left;
                oldEnd = Math.max(oldEnd, x);
                previous++;
            }
            if (right != 0xcbccd4) {
                if (color != 0 && color != right) throw new IOException("Mixed desktop assembler label colors");
                color = right;
                newEnd = Math.max(newEnd, x);
                digits++;
            }
        }
        if (oldEnd < 740 || newEnd < 740) throw new IOException("Missing assembler Vis balance");
        int suffix = 0, changed = 0;
        for (int y = 322; y < 336; y++) for (int offset = 0; offset < 43; offset++) {
            boolean before = (a.getRGB(oldEnd - offset, y) & 0xffffff) == original;
            boolean after = (b.getRGB(newEnd - offset + shift.dx, y + shift.dy) & 0xffffff) == color;
            if (before) suffix++;
            if (before != after) changed++;
        }
        double contrast = (luminance(0xcbccd4) + .05) / (luminance(color) + .05);
        String result = "title=" + shift.pixels + " body=" + body + " suffix=" + suffix + " changed=" + changed
                + " digits=" + (previous - suffix) + "/" + (digits - suffix)
                + " contrast=" + Math.round(contrast * 100) / 100.0;
        if (shift.pixels != 0 || body != 0 || changed != 0 || suffix < 75 || Math.min(previous, digits) - suffix < 8
                || !(original == 0x6d6deb && color == 0x293585 || original == 0x6e6eee && color == 0x293687)
                || contrast < 4.5) missing.add("Arcane Assembler balance or panel changed " + result);
        return result;
    }

    private static String compareArcaneVis(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900 || b.getWidth() != 1280 || b.getHeight() != 900)
            throw new IOException("Expected scale-2 Arcane Terminal captures for " + label);
        var shift = align(b, a.getRGB(460, 326, 168, 18, null, 0, 168), 460, 326, 168, 18, -240, 240, 2, 540);
        int grid = differences(a, b, 458, 350, 324, 136, shift.dx, shift.dy);

        boolean low = label.endsWith("-low"), crafted = label.endsWith("-craft");
        // The first 'a' in 'available' distinguishes legacy GUI lighting from full-bright text.
        int ink = a.getRGB(681, 344) & 0xffffff;
        boolean legacy = ink == (low ? 0xeb6d6d : 0x6d6deb);
        if (!legacy && ink != (low ? 0xee6e6e : 0x6e6eee)) throw new IOException(label + " missing original Vis label");
        int price = legacy ? 0xbefcfc : 0xc0ffff;
        int newPrice = legacy ? 0x144855 : 0x144956;
        int newInk = low ? (legacy ? 0x8c1b27 : 0x8e1b27) : (legacy ? 0x293585 : 0x293687);
        int error = 0, quote = 0, suffix = 0, oldDigits = 0, newDigits = 0;
        for (int y = 330; y < 350; ++y) for (int x = 646; x < 754; ++x) {
            int left = a.getRGB(x, y) & 0xffffff;
            int right = b.getRGB(x + shift.dx, y + shift.dy) & 0xffffff;
            if (y >= 342 && x < 680) {
                // Independent world seeds produce different aura balances.
                if (left == ink) oldDigits++;
                else if (left != 0xcbccd4) error++;
                if (right == newInk) newDigits++;
                else if (right != 0xcbccd4) error++;
            } else if (left == price && y < 342) {
                quote++;
                if (right != newPrice) error++;
            } else if (left == ink && y >= 342) {
                suffix++;
                if (right != newInk) error++;
            } else if (left != 0xcbccd4 || right != left) error++;
        }
        double panel = luminance(b.getRGB(650 + shift.dx, 332 + shift.dy)) + .05;
        double costRatio = panel / (luminance(newPrice) + .05), balanceRatio = panel / (luminance(newInk) + .05);
        String result = "title=" + shift.pixels + " grid=" + grid + " ink=" + error + " cost=" + quote
                + " suffix=" + suffix + " digits=" + oldDigits + "/" + newDigits
                + (crafted ? "" : " cost contrast=" + Math.round(costRatio * 100) / 100.0)
                + " balance contrast=" + Math.round(balanceRatio * 100) / 100.0;
        if (grid != 0 || shift.pixels != 0 || error != 0 || quote != (crafted ? 0 : 59)
                || suffix < 75 || oldDigits < 8 || newDigits < 8 || costRatio < 4.5 || balanceRatio < 4.5)
            missing.add(label + " unreadable or changed Arcane Terminal " + result);
        return result;
    }

    private static String compareThaumBell(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900 || b.getWidth() != 1280 || b.getHeight() != 900)
            throw new IOException("Expected scale-2 Golemancer's Bell captures for " + label);
        boolean seal = switch (label) {
            case "bell-seal", "bell-hover", "bell-priority", "bell-up", "bell-filter", "bell-ghost", "bell-clear" -> true;
            case "bell-stock", "bell-find", "bell-select" -> false;
            default -> throw new IOException("Unmapped Golemancer's Bell screen " + label);
        };
        var art = ImageIO.read(ROOT.resolve(seal ? "base.png" : "logistics.png").toFile());
        int x0 = seal ? 550 : 444, y0 = seal ? 258 : 254;
        var shift = align(b, a.getRGB(x0, y0, 48, 48, null, 0, 48), x0, y0, 48, 48, -96, 464, 2, 508);
        int changed = 0, area = 0, title = 0, tooltip = 0, lost = 0;
        int white = Files.readString(REPORT.resolve("thaumaturge-file.txt")).strip().equals("9815157")
                ? 0xfffcfcfc : 0xffffffff;
        int width = seal ? 160 : 215;
        boolean hover = label.equals("bell-hover");
        // Native Seal inventory overlaps the bottom of the artwork from y=504.
        int height = seal ? 151 : 215;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            if ((art.getRGB((seal ? 96 : 0) + x, y) >>> 24) != 255) continue;
            int px = (seal ? 480 : 424) + x * 2, py = (seal ? 202 : 234) + y * 2;
            if (seal) {
                // The original places Blacklist below the pointer. SIU puts it above.
                // The idle frame measures both covered regions without the tooltip.
                if (hover && px >= 656 && px < 754
                        && (py >= 462 && py < 494 || py >= 418 && py < 450)) continue;
            } else {
                // The stationary pointer highlights one empty logistics cell on the original screen.
                if (px >= 614 && px < 646 && py >= 424 && py < 456) continue;
                if (label.equals("bell-find") && px >= 760 && px < 772 && py >= 638 && py < 644) continue;
            }
            changed += differences(a, b, px, py, 2, 2, shift.dx, shift.dy);
            area += 4;
        }
        // "Priority/Locking" extends past the solid wax. Check every white glyph there too.
        if (seal) for (int y = 232; y < 252; ++y) for (int x = 550; x < 730; ++x) {
            boolean before = a.getRGB(x, y) == white;
            if (before) title++;
            if (before != (b.getRGB(x + shift.dx, y + shift.dy) == white)) lost++;
        }
        if (hover) for (int y = 468; y < 488; ++y) for (int x = 662; x < 748; ++x) {
            boolean before = a.getRGB(x, y) == white;
            if (before) tooltip++;
            if (before != (b.getRGB(x + shift.dx, y + shift.dy - 44) == white)) lost++;
        }
        String result = "opaque=" + changed + "/" + area + " shift (" + shift.dx + " " + shift.dy + ")"
                + (seal ? " lettering=" + lost + "/" + title + (hover ? "+" + tooltip : "") : "");
        if (area < (seal ? 50000 : 150000) || changed != 0 || lost != 0 || seal && title < 120 || hover && tooltip < 200)
            missing.add(label + " changed bell controls " + result);
        return result;
    }

    private static String compareThaumDevice(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Expected the scale-2 capture for " + label);
        String texture = switch (label.split("-")[1]) {
            case "pouch" -> "focuspouch";
            case "harness" -> "thaumostatic_harness";
            case "mirror" -> "handmirror";
            case "rail", "block" -> "arcanebore";
            case "turret" -> "turret_basic";
            case "advanced", "target" -> "turret_advanced";
            case "pech" -> "pech";
            default -> throw new IOException("Unexpected device " + label);
        };
        int top = label.startsWith("gear-") && !texture.equals("focuspouch") ? 284 : 218;
        var anchor = switch (texture) {
            case "focuspouch" -> new Body(31, 42, 119, 68);
            case "thaumostatic_harness" -> new Body(66, 14, 44, 52);
            case "handmirror" -> new Body(71, 16, 32, 34);
            case "turret_advanced" -> new Body(32, 19, 36, 36);
            case "pech" -> new Body(101, 16, 44, 42);
            default -> new Body(70, 19, 36, 36);
        };
        int x0 = 464 + anchor.x * 2, y0 = top + anchor.y * 2;
        var shift = align(b, a.getRGB(x0, y0, 48, 48, null, 0, 48), x0, y0, 48, 48, -96, 512, 2, 528);
        var art = ImageIO.read(ROOT.resolve(texture + ".png").toFile());
        int changed = 0, area = 0;
        int bottom = texture.equals("focuspouch") ? 111 : 76;
        for (int y = 0; y < bottom; ++y) for (int x = 0; x < 175; ++x) {
            if ((art.getRGB(x, y) >>> 24) != 255) continue;
            int px = 464 + x * 2, py = top + y * 2;
            changed += differences(a, b, px, py, 2, 2, shift.dx, shift.dy);
            area += 4;
        }
        // JarItemSpecialRenderer draws the interpolated block/animatedglow
        // sprite inside this 37-unit Potentia layer. Check the exact projected
        // silhouette and tint before accepting any differences in its phase.
        int glow = 0;
        int fill = 0;
        String phase = "";
        if (label.equals("gear-harness-left") || label.equals("gear-harness-used")) {
            boolean legacy = Files.readString(REPORT.resolve("thaumaturge-file.txt")).strip().equals("9815157");
            int[] half = legacy ? new int[] {2, 4, 6, 8, 8, 8, 6} : new int[] {1, 3, 6, 8, 8, 8, 5, 3, 1};
            var phases = ImageIO.read(ROOT.resolve("native/harness-glow.png").toFile());
            if (phases == null || phases.getWidth() != 16 || phases.getHeight() != 1280)
                throw new IOException("Expected 128 native harness samples");
            var referenceError = new int[128];
            var desktopError = new int[128];
            int peakBlue = 0;
            for (int row = 0; row < half.length; row++) {
                int y = (legacy ? 365 : 362) + row;
                for (int x = 638 - half[row]; x < 638 + half[row]; x++) {
                    int original = a.getRGB(x, y), desktop = b.getRGB(x + shift.dx, y + shift.dy);
                    if (!potentia(original) || !potentia(desktop))
                        throw new IOException(label + " changed jar fill at " + x + ", " + y
                                + " original=" + Integer.toHexString(original) + " desktop=" + Integer.toHexString(desktop)
                                + " shift=" + shift.dx + "/" + shift.dy);
                    for (int f = 0; f < 128; f++) {
                        int sample = phases.getRGB(x - 630, f * 10 + y - 362);
                        peakBlue = Math.max(peakBlue, sample & 255);
                        referenceError[f] = Math.max(referenceError[f], colorError(original, sample));
                        desktopError[f] = Math.max(desktopError[f], colorError(desktop, sample));
                    }
                    fill++;
                    if (original != desktop) glow++;
                }
            }
            // Require one common frame across the entire silhouette on each side.
            // Independent per-pixel minima would also accept a scrambled animation.
            int before = java.util.Arrays.stream(referenceError).min().orElseThrow();
            int after = java.util.Arrays.stream(desktopError).min().orElseThrow();
            var distinct = new java.util.HashSet<java.nio.IntBuffer>();
            for (int f = 0; f < 128; f++) {
                int[] frame = phases.getRGB(0, f * 10, 16, 10, null, 0, 16);
                distinct.add(java.nio.IntBuffer.wrap(frame));
            }
            phase = " phase error " + before + "/" + after + " original peak blue " + peakBlue
                    + " distinct samples " + distinct.size();
            if (distinct.size() < 2) missing.add("No native animation in " + label);
            if (before != 0 || after != 0) missing.add(label + phase);
        }
        String note = "opaque=" + changed + "/" + area + " shift (" + shift.dx + " " + shift.dy + ")"
                + (fill == 0 ? "" : " animated glow=" + glow + "/" + fill + phase);
        if (area < 4500 || changed != glow) missing.add(label + " " + note);
        if (texture.equals("turret_advanced")) {
            // Each checkbox and its full white localized label share the one
            // translated ammo-slot anchor. Only the backdrop intentionally differs.
            for (int i = 0; i < 4; i++) {
                int y = top + 26 + 28 * i;
                int box = differences(a, b, 644, y, 16, 16, shift.dx, shift.dy);
                if (box != 0) missing.add(label + " row=" + i + " shifted checkbox pixels=" + box);
                int ink = 0, delta = 0;
                for (int py = y; py < y + 16; ++py) for (int px = 668; px < 850; ++px) {
                    boolean white = luminance(a.getRGB(px, py)) > .85;
                    if (white) ink++;
                    if (white != (luminance(b.getRGB(px + shift.dx, py + shift.dy)) > .85)) delta++;
                }
                if (ink < 80 || delta != 0) missing.add(label + " row=" + i + " white label pixels=" + delta + "/" + ink);
                note += " target" + i + "=" + delta + "/" + ink;
            }
        }
        return note;
    }

    private static int colorError(int a, int b) {
        int red = Math.abs((a >> 16 & 255) - (b >> 16 & 255));
        int green = Math.abs((a >> 8 & 255) - (b >> 8 & 255));
        int blue = Math.abs((a & 255) - (b & 255));
        return Math.max(red, Math.max(green, blue));
    }

    private static boolean potentia(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        return r >= 30 && g - r >= 10 && g - r <= 45 && b - g >= 2 && b - g <= 20;
    }

    private static String compareThaum(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Thaumaturge requires the hosted scale-2 capture");
        boolean full = label.startsWith("thaum-draft") || label.equals("thaum-focal_manipulator");
        // Anchor each group only once. The full-screen editor must stay in place.
        Body[] parts = switch (label) {
            case "thaum-draft", "thaum-draft-return", "thaum-focal_manipulator" -> new Body[] {
                new Body(22, 22, 110, 436), new Body(178, 84, 216, 320),
                new Body(994, 82, 242, 300), new Body(226, 42, 66, 22)};
            case "thaum-spa", "thaum-spa-mix", "thaum-spa-return" ->
                new Body[] {new Body(582, 304, 116, 116)};
            case "thaum-smelter_basic", "thaum-smelter_thaumium", "thaum-smelter_void" ->
                new Body[] {new Body(570, 296, 140, 120)};
            case "thaum-potion_sprayer" -> new Body[] {new Body(518, 238, 244, 244)};
            case "thaum-void_siphon" -> new Body[] {new Body(614, 340, 52, 48)};
            case "thaum-arcane_grindstone" -> new Body[] {new Body(524, 314, 232, 112)};
            case "thaum-arcane_workbench", "thaum-arcane_workbench-preview" -> new Body[] {
                new Body(468, 236, 250, 246), new Body(748, 322, 76, 76), new Body(758, 404, 56, 56)};
            case "thaum-deconstruction_table" -> new Body[] {new Body(556, 300, 162, 120)};
            // The player starts with a random quantity of primal aspects.
            case "thaum-research_table" -> new Body[] {
                new Body(400, 204, 168, 70), new Body(404, 276, 158, 16),
                new Body(400, 434, 168, 84), new Body(570, 208, 308, 304)};
            case "thaum-aer-search", "thaum-ignis-search", "thaum-combine" -> new Body[] {
                new Body(400, 204, 168, 70), new Body(404, 276, 158, 16),
                new Body(400, 310, 168, 208), new Body(570, 208, 308, 304)};
            case "thaum-thaumatorium", "thaum-catalyst", "thaum-queued", "thaum-unqueued" ->
                new Body[] {new Body(532, 254, 216, 214)};
            case "thaum-golem_builder", "thaum-material-next", "thaum-material-back" ->
                new Body[] {new Body(448, 234, 384, 256)};
            default -> throw new IOException("Unmapped Thaumaturge station " + label);
        };
        var anchor = parts[0];
        var shift = full ? new Shift(0, 0, 0) : align(b,
                a.getRGB(anchor.x, anchor.y, 48, 44, null, 0, 48),
                anchor.x, anchor.y, 48, 44, -48, 460, 2, 518);
        boolean press = label.equals("thaum-golem_builder") || label.startsWith("thaum-material-");
        boolean workbench = label.startsWith("thaum-arcane_workbench");
        int delta = 0, area = 0, transparent = 0, animated = 0, sampled = 0;
        boolean legacy = Files.readString(REPORT.resolve("thaumaturge-file.txt")).strip().equals("9815157");
        boolean research = label.equals("thaum-research_table") || label.endsWith("-search") || label.equals("thaum-combine");
        String frames = "";
        if (press) {
            var sheet = ImageIO.read(ROOT.resolve("mind_clockwork.png").toFile());
            frames = " clockwork=" + clockworkFrame(sheet, a, 0, 0, legacy) + "/"
                    + clockworkFrame(sheet, b, shift.dx, shift.dy, legacy);
            animated = differences(a, b, 732, 364, 8, 8, shift.dx, shift.dy);
        }
        for (var part : parts) {
            if (part.x + part.width + shift.dx > b.getWidth() || part.y + part.height + shift.dy > b.getHeight())
                throw new IOException("Clipped " + label + " at " + shift);
            int changed = differences(a, b, part.x, part.y, part.width, part.height, shift.dx, shift.dy);
            int gaps = workbench && part != anchor ? workbenchGaps(part, a, b, shift) : 0;
            int ties = research ? AspectArt.tray(label, a, b, shift, part, legacy) : 0;
            transparent += gaps;
            sampled += ties;
            if (changed != gaps + animated + ties) missing.add(label + " " + part + " differs by " + changed + " at " + shift
                    + differenceExtent(a, b, part.x, part.y, part.width, part.height, shift));
            area += part.width * part.height;
            delta += changed;
        }
        String note = "work area=" + delta + "/" + area + " shift (" + shift.dx + " " + shift.dy + ")";
        if (press) note += frames + " animated=" + animated;
        if (research) note += " aspect ties=" + sampled;
        if (workbench) {
            note += " transparent=" + transparent;
            // Vis is world-dependent. The complete localized suffix must retain its
            // native size, position and outline against the desktop's dark backing.
            int changed = 0, ink = 0;
            for (int y = 306; y < 318; y++) for (int x = 774; x < 824; x++) {
                boolean nativeInk = visInk(a.getRGB(x, y));
                if (nativeInk) ink++;
                if (nativeInk != visInk(b.getRGB(x + shift.dx, y + shift.dy))) changed++;
            }
            double before = visContrast(a, 0, 0), after = visContrast(b, shift.dx, shift.dy);
            note += " vis=" + changed + "/" + ink + " contrast=" + Math.round(before * 100) / 100.0
                    + " to " + Math.round(after * 100) / 100.0;
            if (ink < 60 || changed != 0 || after < 4.0 || after <= before) missing.add(label + " " + note);
        }
        return note;
    }

    // The table scales the 32px glyphs to 30px in the legacy palette,
    // and to 36px or 48px in the combine tray. At exactly half a texel
    // both rasters may round differently. All non-tied samples stay exact.
    private record AspectArt(BufferedImage sprite, int tint) {
        static AspectArt load(String id) throws IOException {
            var art = ImageIO.read(ROOT.resolve(id + ".png").toFile());
            if (art == null || art.getWidth() != 32 || art.getHeight() != 32)
                throw new IOException("Unexpected aspect " + id);
            return new AspectArt(art, Integer.parseInt(Files.readString(ROOT.resolve(id + ".rgb"))));
        }

        static int tray(String label, BufferedImage a, BufferedImage b, Shift shift, Body body, boolean legacy)
                throws IOException {
            if (body.y == 276 && legacy) {
                var palette = ImageIO.read(ROOT.resolve("native/thaum-aer-search.png").toFile());
                var ids = label.equals("thaum-research_table")
                        ? new String[]{"aer", "aversio", "fabrico", "instrumentum", "motus"}
                        : new String[]{label.equals("thaum-aer-search") ? "aer" : "ignis"};
                int count = 0;
                for (int i = 0; i < ids.length; i++)
                    count += load(ids[i]).ties(a, b, shift, body, palette, 420 + 32 * i, 290, 30);
                return count;
            }
            if (body.y != 310 || label.equals("thaum-aer-search")) return 0;
            var empty = ImageIO.read(ROOT.resolve("native/thaum-research_table.png").toFile());
            int size = legacy ? 36 : 48;
            int ties = load("aer").ties(a, b, shift, body, empty, 426, 488, size);
            if (label.equals("thaum-combine")) ties += load("ignis").ties(a, b, shift, body, empty, 542, 488, size);
            return ties;
        }

        int ties(BufferedImage a, BufferedImage b, Shift shift, Body body, BufferedImage empty,
                 int cx, int cy, int size) throws IOException {
            int count = 0;
            boolean rejectsBlank = false, rejectsShift = false, rejectsDamage = false;
            for (int j = 0; j < size; j++) for (int i = 0; i < size; i++) {
                int x = cx + i - size / 2, y = cy + j - size / 2;
                if (x < body.x || x >= body.x + body.width || y < body.y || y >= body.y + body.height) continue;
                int original = a.getRGB(x, y), desktop = b.getRGB(x + shift.dx, y + shift.dy);
                int u = (2 * i + 1) * 16, v = (2 * j + 1) * 16;
                if (u % size != 0 && v % size != 0) continue;
                // Aer occupies the first palette cell in the control image.
                // Its empty wood and bevel continue below and beside the glyph.
                int backing = empty.getRGB(x, y);
                if (cy == 290 && x < 436) backing = y < 278 && x >= 406
                        ? empty.getRGB(440, y) : empty.getRGB(x, 314);
                if (!matches(original, backing, u, v, size) || !matches(desktop, backing, u, v, size))
                    throw new IOException("Aspect mismatch at " + x + "," + y + " source=" + u + "/" + v
                            + " RGB=" + Integer.toHexString(original) + "/" + Integer.toHexString(desktop)
                            + " backing=" + Integer.toHexString(backing));
                if (original != desktop) count++;
                rejectsBlank |= !matches(backing, backing, u, v, size);
                rejectsShift |= !matches(a.getRGB(x - 1, y), backing, u, v, size);
                rejectsDamage |= !matches(0xff00ff00, backing, u, v, size);
            }
            if (!rejectsBlank || !rejectsShift || !rejectsDamage)
                throw new IOException("Insufficient aspect sampling controls at " + cx + "," + cy);
            return count;
        }

        boolean matches(int color, int backing, int u, int v, int size) {
            for (int y = (v - 1) / size; y <= v / size; y++)
                for (int x = (u - 1) / size; x <= u / size; x++) {
                    int texel = sprite.getRGB(x, y);
                    if (composite(color, backing, texel)) return true;
                }
            return false;
        }

        boolean composite(int color, int backing, int texel) {
            int alpha = texel >>> 24;
            if (alpha == 0) return color == backing;
            for (int bit = 0; bit < 24; bit += 8) {
                double ink = (texel >> bit & 255) * (tint >> bit & 255) / 255.;
                double expected = (ink * alpha + (backing >> bit & 255) * (255 - alpha)) / 255.;
                // Shader tint and the two 8-bit blend products round separately.
                if (Math.abs((color >> bit & 255) - expected) > 1.5) return false;
            }
            return true;
        }
    }

    // Only the four narrow interruptions between the publisher's corner strips
    // show the world or window behind the output and wand sockets. The strips
    // and the complete socket interiors must still match.
    private static int workbenchGaps(Body part, BufferedImage a, BufferedImage b, Shift shift) throws IOException {
        int corner = part.width == 76 ? 18 : 16;
        int changed = 0;
        for (int j = 0; j < part.height; j++) for (int i = 0; i < part.width; i++) {
            int edgeX = Math.min(i, part.width - i - 1), edgeY = Math.min(j, part.height - j - 1);
            if (!(edgeX < 2 && edgeY >= corner || edgeY < 2 && edgeX >= corner)) continue;
            int x = part.x + i, y = part.y + j;
            int world = a.getRGB(x, y), chrome = b.getRGB(x + shift.dx, y + shift.dy);
            if (world != a.getRGB(736, y) || chrome != 0xffc6c6c6 || chrome != b.getRGB(736 + shift.dx, y + shift.dy))
                throw new IOException("Covered workbench opening at " + x + "," + y);
            if (world != chrome) changed++;
        }
        return changed;
    }

    // The clockwork mind glows at different phases. Match all opaque texels,
    // at 2x scale, against one complete frame from the exact published archive.
    private static int clockworkFrame(BufferedImage sheet, BufferedImage image, int dx, int dy, boolean legacy)
            throws IOException {
        if (sheet == null || sheet.getWidth() != 16 || sheet.getHeight() != 80)
            throw new IOException("Unexpected clockwork mind animation");
        frame: for (int index = 0; index < 5; index++) {
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
                int color = sheet.getRGB(x / 2, index * 16 + y / 2);
                if (color >>> 24 == 0) continue;
                if (legacy) {
                    // The 1.21.1 GUI item lighting multiplies each channel by 252/255.
                    int lit = 0xff000000;
                    for (int bit = 0; bit < 24; bit += 8)
                        lit |= ((color >> bit & 255) * 252 + 127) / 255 << bit;
                    color = lit;
                }
                if (image.getRGB(720 + dx + x, 354 + dy + y) != color) continue frame;
            }
            return index;
        }
        throw new IOException("Incomplete or shifted clockwork mind at " + (720 + dx) + "," + (354 + dy));
    }

    private static boolean visInk(int rgb) {
        return (rgb & 255) >= 230 && (rgb >> 8 & 255) <= 115 && (rgb >> 16 & 255) <= 115;
    }

    private static double visContrast(BufferedImage frame, int dx, int dy) {
        for (int y = 308; y < 316; y++) for (int x = 774; x < 820; x++) {
            int color = frame.getRGB(x + dx, y + dy);
            if (visInk(color)) return (luminance(color) + .05) / (luminance(frame.getRGB(x + dx, 306 + dy)) + .05);
        }
        return 0;
    }

    private static double luminance(int rgb) {
        return .2126 * linear(rgb >> 16) + .7152 * linear(rgb >> 8) + .0722 * linear(rgb);
    }

    private static double linear(int channel) {
        double value = (channel & 255) / 255.0;
        return value <= .04045 ? value / 12.92 : Math.pow((value + .055) / 1.055, 2.4);
    }

    private static String compareApoth(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Apotheosis requires the hosted scale-2 capture");
        if (label.endsWith("-fuel")) {
            // Both sockets, the live lapis count, the stat icons and all three labels.
            // Generated runes, rolling book and the native tooltip vary with the seed and cursor.
            var slots = align(b, a.getRGB(478, 344, 96, 112, null, 0, 96), 478, 344, 96, 112,
                    -420, 456, 2, 640);
            if (slots.pixels != 0) missing.add(label + " sockets and stats " + slots);
            return "sockets and stats " + slots;
        }
        // Locate the panel on its engraved corner, then keep the same translation for every control.
        boolean gem = label.contains("gem_case");
        // The empty case and the configured case show different gem lists.
        boolean configured = gem && (label.endsWith("-loaded") || label.endsWith("-selected"));
        var panel = align(b, a.getRGB(464, 220, 48, 40, null, 0, 48), 464, 220, 48, 40,
                gem ? -320 : -464, 464, 2, 614);
        int changed = 0, checked = 0, attachment = 0, animation = 0;
        int caret = label.endsWith("-empty") ? 534 : label.endsWith("-match") || label.contains("-level-") ? 558 : 496;
        // In the original Gem Case the cursor rests on an upgrade hammer. Its hover
        // covers the lower-right corner. Compare the full selector above the hammers.
        for (int y = 220; y < (gem ? 398 : 506); y++) for (int x = 464; x < 816; x++) {
            if (!gem) {
                // The blinking underline has a 1-GUI-pixel shadow. The purchased book has animated foil.
                if (y >= 266 && y < 270) {
                    int start = caret + (y < 268 ? 0 : 2);
                    if (x >= start && x < start + 10) continue;
                }
                if (label.contains("-level-") && x >= 748 && x < 780 && y >= 432 && y < 464) continue;
            }
            int original = a.getRGB(x, y), desktop = b.getRGB(x + panel.dx, y + panel.dy);
            if (original != desktop) {
                // The eight animated sprites use independent atlas clocks. Preserve
                // their complete silhouettes, including every cutout in the artwork.
                boolean animated = gem && x >= 506 && x < 718 && (x - 506) % 36 < 32
                    && (y >= 358 && y < 390 || x >= 650 && y >= 320 && y < 352);
                if (animated && (configured && x >= 614 && y >= 358 || gemInk(original) && gemInk(desktop))) animation++;
                else changed++;
            }
            checked++;
        }
        if (gem) {
            // The falling droplet and both fire effects also change shape. Require each
            // complete 16x16 silhouette to occur on the release's sprite sheet.
            if (configured) {
                requireGemSprite("blood_lord", 614, label, a, b, panel);
                requireGemSprite("inferno", 650, label, a, b, panel);
                requireGemSprite("molten_breach", 686, label, a, b, panel);
            }
            // Six upgrade wells attach outside the 7 GUI-pixel frame.
            for (int y = 252; y < 438; y++) for (int x = 334; x < 464; x++) {
                if (a.getRGB(x, y) != b.getRGB(x + panel.dx - 14, y + panel.dy)) attachment++;
            }
        }
        var note = "work area=" + changed + "/" + checked + " shift (" + panel.dx + " " + panel.dy + ")"
            + (gem ? " animated ink=" + animation + " material panel=" + attachment + "/24180" : "");
        if (changed != 0 || attachment != 0) missing.add(label + " " + note);
        return note;
    }

    private static boolean gemInk(int pixel) {
        return pixel != 0xff261812 && pixel != 0xff291a13;
    }

    private static void requireGemSprite(String name, int x, String label, BufferedImage a, BufferedImage b, Shift panel)
            throws IOException {
        var sheet = ImageIO.read(ROOT.resolve(name + ".png").toFile());
        if (sheet == null || sheet.getWidth() != 16 || sheet.getHeight() % 16 != 0)
            throw new IOException("Unexpected " + name + " sprite atlas");
        var shapes = new java.util.HashSet<java.util.BitSet>();
        for (int top = 0; top < sheet.getHeight(); top += 16) {
            var shape = new java.util.BitSet();
            for (int i = 0; i < 256; i++) if (sheet.getRGB(i % 16, top + i / 16) >>> 24 != 0) shape.set(i);
            shapes.add(shape);
        }
        for (var image : new BufferedImage[]{a, b}) {
            var shape = new java.util.BitSet();
            for (int i = 0; i < 256; i++) {
                int px = x + i % 16 * 2 + (image == b ? panel.dx : 0);
                int py = 358 + i / 16 * 2 + (image == b ? panel.dy : 0);
                boolean ink = gemInk(image.getRGB(px, py));
                if (ink) shape.set(i);
                for (int j = 1; j < 4; j++)
                    if (gemInk(image.getRGB(px + j % 2, py + j / 2)) != ink)
                        throw new IOException(label + " split " + name + " texel at " + px + "," + py);
            }
            if (!shapes.contains(shape)) throw new IOException(label + " " + name + " silhouette changed at "
                    + (image == a ? "original" : "desktop") + ", ink=" + shape.cardinality());
        }
    }

    private static String compareResearchHint(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Relics requires the hosted scale-2 capture");
        // Slot 10 moves by (-2, -40). The Jellyfish's name and frame animate,
        // but the equipment line and research shortcut use fixed text colors.
        String profile = Files.readString(REPORT.resolve("relic-profile.txt"));
        boolean goggles = profile.startsWith("relicgear-") || profile.startsWith("relicpack-");
        boolean literalShift = profile.equals("relicgear-1.20.1");
        boolean remapped = label.equals("relics-remap");
        int changed = 0, slot = 0, prompt = 0, rendered = 0;
        for (int y = 468; y < 524; y++) for (int x = 556; x < 864; x++) {
            if (y < 484 ? x >= 696 : y < 508) continue;
            int source = a.getRGB(x, y), desktop = b.getRGB(x - 2, y - 40);
            boolean ink = y < 484 ? source == 0xfffcfc54 || source == 0xfffca800 : source == 0xffa8a8a8;
            boolean copy = y < 484 ? desktop == 0xfffcfc54 || desktop == 0xfffca800 : desktop == 0xffa8a8a8;
            // RAR 0.5 always prints "[Shift]". Compare the unchanged prefix,
            // then require the same full desktop glyph counts as base Relics.
            if ((!literalShift || y < 508 || x < 608) && (ink || copy) && source != desktop) changed++;
            if (ink && y < 484) slot++;
            if (ink && y >= 508) prompt++;
            if (copy && y >= 508) rendered++;
        }
        // The fill advances between frames. Require a non-empty purple prefix
        // only during the held gesture, and the entire gray remainder on both.
        int bars = profile.endsWith("-1.20.1") ? 77 : 99;
        int original = researchProgress(a, 556, 554, bars), hosted = researchProgress(b, 554, 514, bars);
        boolean held = label.equals("relics-hold");
        String note = "slot ink=" + slot + " prompt ink=" + prompt + "/" + rendered + " changed=" + changed
            + " progress=" + original + "/" + hosted + " of " + bars;
        if (changed != 0 || slot != (goggles ? 428 : 588) || rendered != (remapped ? 852 : 1196)
                || prompt != (literalShift ? 1012 : rendered)
                || original < 0 || hosted < 0 || (original > 0) != held || (hosted > 0) != held)
            missing.add(label + " " + note);
        return note;
    }

    private static int researchProgress(BufferedImage image, int x, int y, int bars) {
        int active = 0;
        for (int i = 0; i < bars; i++) {
            int pixel = image.getRGB(x + i * 4, y);
            if (pixel == 0xff545454) continue;
            int blue = pixel & 255;
            if (active != i || blue <= ((pixel >> 16) & 255) || blue <= ((pixel >> 8) & 255)) return -1;
            active++;
        }
        return active < bars ? active : -1;
    }

    private static String compareMagica(String label, BufferedImage a, BufferedImage b, LegacySkills skills,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ars Magica requires the hosted scale-2 capture");
        Body area = switch (label) {
            // Omit the transparent corners of the cover, preserving both banks.
            case "magica-book", "magica-arcane", "magica-book-loaded", "magica-arcane-loaded" ->
                    new Body(416, 202, 440, 288);
            case "magica-runes", "magica-runes-loaded" -> new Body(470, 290, 340, 88);
            case "magica-rift", "magica-rift-loaded" -> new Body(478, 352, 324, 36);
            case "magica-obelisk", "magica-lit" -> new Body(620, 344, 36, 68);
            default -> new Body(420, skills != null ? 198 : 174, 440, 330);
        };
        int x = area.x, y = area.y, w = area.width, h = area.height;
        var shift = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -24);
        int changed = shift.pixels;
        // Compare right through the entered text. Only the six-unit blinking
        // underscore at the end of the current field is frame-dependent.
        if (label.equals("magica-name") || label.endsWith("-search") || label.endsWith("-placed")) {
            int caret = label.equals("magica-name") ? 580 : label.contains("self") ? 548 : 542;
            int row = y + (label.equals("magica-name") ? 204 : 136);
            changed -= differences(a, b, caret, row, 14, 4, shift.dx, shift.dy);
        }
        int ties = skills != null && h == 330 ? skills.ties(label, a, b, shift) : 0;
        String note = "changed pixels=" + changed + " skill texel ties=" + ties + " " + area + " " + shift;
        if (changed != ties) missing.add(label + " " + note);
        return note;
    }

    // Forge draws each 64-pixel skill at 16 GUI units, exactly 32 physical
    // pixels here. Every pixel center falls on a nearest-neighbor boundary.
    // The full scene and the smaller native capture use different projections.
    private record LegacySkills(java.util.Map<String, BufferedImage> icons, BufferedImage blankShape) {
        static LegacySkills load() throws IOException {
            var icons = new java.util.HashMap<String, BufferedImage>();
            String prefix = "assets/arsmagicalegacy/textures/icon/skill/";
            try (var archive = new java.util.zip.ZipFile(ROOT.resolve("legacy-skills.jar").toFile())) {
                for (var entries = archive.entries(); entries.hasMoreElements();) {
                    var entry = entries.nextElement();
                    String name = entry.getName();
                    if (!name.startsWith(prefix) || !name.endsWith(".png")) continue;
                    try (var stream = archive.getInputStream(entry)) {
                        var icon = ImageIO.read(stream);
                        if (icon == null || icon.getWidth() != 64 || icon.getHeight() != 64)
                            throw new IOException("Unexpected skill texture " + name);
                        icons.put(name.substring(prefix.length(), name.length() - 4), icon);
                    }
                }
            }
            if (!icons.containsKey("self") || !icons.containsKey("rift")) throw new IOException("Missing learned skill");
            verify(icons.get("self"));
            var empty = ImageIO.read(ROOT.resolve("native/magica-table.png").toFile());
            return new LegacySkills(icons, empty.getSubimage(464, 414, 32, 32));
        }

        int ties(String label, BufferedImage a, BufferedImage b, Shift shift) throws IOException {
            boolean all = label.matches("magica-(table|name|reopened)");
            int ties = 0;
            for (int i = 0; i < (all ? 24 : 1); i++) {
                String selected = all ? null : label.contains("self") ? "self" : "rift";
                ties += cell(a, b, shift, 512 + i % 8 * 32, 210 + i / 8 * 32, selected, null);
            }
            if (label.matches("magica-(self-placed|rift-search|rift-placed|reopened)"))
                ties += cell(a, b, shift, 464, 414, "self", blankShape);
            if (label.matches("magica-(rift-placed|reopened)"))
                ties += cell(a, b, shift, 512, 486, "rift", null);
            return ties;
        }

        int cell(BufferedImage a, BufferedImage b, Shift shift, int x, int y, String skill,
                BufferedImage background) throws IOException {
            int raw = differences(a, b, x, y, 32, 32, shift.dx, shift.dy);
            if (raw == 0) return 0;
            var nativeCell = a.getSubimage(x, y, 32, 32);
            var desktopCell = b.getSubimage(x + shift.dx, y + shift.dy, 32, 32);
            // Even when the source list is unfiltered, require one and the same
            // published sprite to explain every pixel in both captures.
            var candidates = skill == null ? icons.values() : java.util.List.of(icons.get(skill));
            for (var sprite : candidates) {
                if (matches(nativeCell, sprite, background) && matches(desktopCell, sprite, background)) return raw;
            }
            throw new IOException("Unmatched skill at " + x + " " + y + ", changed pixels=" + raw);
        }

        private static boolean matches(BufferedImage cell, BufferedImage sprite, BufferedImage background) {
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
                int expected = cell.getRGB(x, y);
                int empty = background == null ? 0xff939393 : background.getRGB(x, y);
                boolean found = false;
                for (int i = 0; i < 4 && !found; i++) {
                    int texel = sprite.getRGB(x * 2 + i % 2, y * 2 + i / 2);
                    found = expected == ((texel >>> 24) == 0 ? empty : texel);
                }
                if (!found) return false;
            }
            return true;
        }

        private static void verify(BufferedImage sprite) throws IOException {
            var sample = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            var shifted = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            var blank = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
                int source = sprite.getRGB(x * 2, y * 2);
                int color = source >>> 24 == 0 ? 0xff939393 : source;
                sample.setRGB(x, y, color);
                shifted.setRGB((x + 1) % 32, y, color);
                blank.setRGB(x, y, 0xff939393);
            }
            if (!matches(sample, sprite, null) || matches(shifted, sprite, null) || matches(blank, sprite, null))
                throw new IOException("Invalid Forge skill sampling control");
            sample.setRGB(12, 13, 0xff00ff00);
            if (matches(sample, sprite, null)) throw new IOException("Accepted a damaged Forge skill");
        }
    }

    private static String comparePortableStorage(String label, BufferedImage a, BufferedImage b,
                                                 java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Portable storage requires the hosted scale-2 capture");
        if (label.equals("vest-wheel") || label.equals("vest-next")) {
            // Native radial selector. Compare the page number and all three tooltip
            // lines without the translucent view of the world behind them.
            int page = 0, text = 0, changed = 0;
            for (int y = 424; y < 488; y++) for (int x = 622; x < 1136; x++) {
                int original = wheelInk(a.getRGB(x, y), x < 656);
                if (original != wheelInk(b.getRGB(x, y), x < 656)) changed++;
                if (original != 0) {
                    if (x < 656) page++;
                    else text++;
                }
            }
            String result = "wheel page ink=" + page + " help=" + text + " changed=" + changed;
            if (page < 20 || text < 4000 || changed != 0) missing.add(label + " " + result);
            return result;
        }
        boolean aura = label.startsWith("aura-");
        int rows = aura ? 3 : label.matches("vest-(template|filter)") ? 1 : 5;
        var numbered = java.util.regex.Pattern.compile("vest-(?:banks|filter)-([1-5])").matcher(label);
        if (numbered.lookingAt()) rows = Integer.parseInt(numbered.group(1));
        int top = 370 - 18 * rows, height = 36 * rows, desktop = 332 - height;
        int cells = 0, ink = 0, changed = 0;
        for (int y = 0; y < height; y++) for (int x = 478; x < 802; x++) {
            int original = a.getRGB(x, top + y), hosted = b.getRGB(x, desktop + y);
            // Only a five-row original puts the cursor inside the bottom row.
            // Both the highlighted empty well and the unhovered one must be exact.
            if (rows == 5 && x >= 624 && x < 656 && y >= 146 && y < 178) {
                if (original != 0xffc5c5c5 || hosted != 0xff8b8b8b) cells++;
            } else if (original != hosted) cells++;
        }
        // Nature's Aura adds a shadow to its italic channel name. Keep each
        // foreground glyph while allowing SIU to supply the title-bar color.
        int span = aura ? 260 : 160;
        for (int y = 0; y < 18; y++) for (int x = 0; x < span; x++) {
            int pixel = a.getRGB(480 + x, top - 22 + y);
            boolean source = aura ? pixel == 0xff3f3f3f : (pixel & 255) < 100;
            boolean target = (b.getRGB(474 + x, desktop - 38 + y) & 255) < 100;
            if (source) ink++;
            if (source != target) changed++;
        }
        String result = "changed grid=" + cells + "/" + (324 * height) + " title=" + changed + "/" + ink;
        if (cells != 0 || ink < (aura ? 900 : 180) || changed != 0) missing.add(label + " " + result);
        return result;
    }

    private static int wheelInk(int color, boolean page) {
        if (page) return color == 0xfffcfcfc ? color : 0;
        return color == 0xff545454 || color == 0xfffca800 ? color : 0;
    }

    private static String compareAstral(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Astral Sorcery requires the hosted scale-2 capture");
        boolean paper = label.equals("astral-pages");
        boolean stars = label.startsWith("astral-luminance") || label.startsWith("astral-radiance");
        // Keep both sets of relay sockets, the focus and output frames.
        // Six pixels on either side can include transparent corner cutouts.
        var area = paper ? new Body(470, 292, 340, 138)
                : stars || label.equals("astral-expanded") ? new Body(390, 194, 500, 330)
                : new Body(430, 234, 420, 250);
        int x = area.x, y = area.y, w = area.width, h = area.height;
        var shift = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -16, 16, 2, 368);
        int changed = shift.pixels, bevel = 0, nativeStars = 0, desktopStars = 0;
        if (!paper) {
            // The player's inventory covers most of the original bottom edge.
            // Compare the replacement to the unobscured strip at its left.
            for (int j = 0; j < 6; j++) for (int i = 0; i < w; i++)
                if (a.getRGB(x, y + h + 24 + j) != b.getRGB(x + shift.dx + i, y + shift.dy + h + j)) bevel++;
        }
        if (stars) {
            // Positions are seeded by the altar's world coordinates and the
            // brightness flickers. Both starfields must draw on black.
            changed -= differences(a, b, 724, 366, 124, 124, shift.dx, shift.dy);
            for (int j = 366; j < 490; j++) for (int i = 724; i < 848; i++) {
                if ((a.getRGB(i, j) & 0xffffff) != 0) nativeStars++;
                if ((b.getRGB(i + shift.dx, j + shift.dy) & 0xffffff) != 0) desktopStars++;
            }
        }
        String note = "work=" + changed + " bevel=" + bevel + " " + shift
                + (stars ? " star pixels=" + nativeStars + "/" + desktopStars : "");
        if (changed != 0 || bevel != 0 || stars && (nativeStars < 24 || desktopStars < 24
                || nativeStars > 4096 || desktopStars > 4096)) missing.add(label + " " + note);
        return note;
    }

    private static String compareJewelry(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Jewelcrafting requires the hosted scale-2 capture");
        // Include the entire felt, all sockets and the output. The attached rail
        // starts above the work surface and retains its native thumb and end stops.
        var work = align(b, a.getRGB(496, 308, 302, 122, null, 0, 302), 496, 308, 302, 122, -20, 60, 2, 420);
        int workDelta = work.pixels;
        // The native "g" descender reaches y=307. Verify that the whole
        // duplicate title area above the felt is clear inside the desktop.
        int panel = a.getRGB(496, 308);
        for (int row = 300; row < 308; row++) for (int col = 496; col < 798; col++)
            if (b.getRGB(col + work.dx, row + work.dy) != panel) workDelta++;
        if (label.equals("jewelry-change")) {
            // The original centered pointer hovers a Diamond in Inventory.
            // Check the felt under its tooltip against the other native frame
            // with this same four-socket pattern and all ingredients removed.
            var empty = ImageIO.read(ROOT.resolve("native/jewelry-completed.png").toFile());
            workDelta -= differences(a, b, 656, 418, 92, 12, work.dx, work.dy);
            workDelta += differences(empty, b, 656, 418, 92, 12, work.dx, work.dy);
        }
        int rail = differences(a, b, 412, 310, 54, 292, work.dx + 6, work.dy - 42);
        String note = "rail=" + rail + " workDelta=" + workDelta + " work=" + work;
        if (!label.matches("jewelry-(station|learned)")) {
            int x = 816, y = 284, left = x + work.dx + 2, top = y + work.dy - 24;
            int w = jewelryEdge(a, x, y, 1, 0), h = jewelryEdge(a, x, y, 0, 1);
            if (w < 100 || h < 120 || jewelryEdge(b, left, top, 1, 0) != w || jewelryEdge(b, left, top, 0, 1) != h)
                throw new IOException(label + " changed preview dimensions from " + w + "x" + h);
            int changed = 0, ink = 0, model = 0;
            boolean output = label.equals("jewelry-preview") || label.equals("jewelry-amulet");
            // The preview blends over scenery. Preserve bright glyph coordinates
            // and colors, allowing only the 1.21.1 model below the text to rotate.
            boolean rotating = output && h == (label.equals("jewelry-preview") ? 216 : 396);
            for (int j = 4; j < h - 4; j++) for (int i = 4; i < w - 4; i++) {
                int p = a.getRGB(x + i, y + j), q = b.getRGB(left + i, top + j);
                if (output && j >= h - 124 && (q >> 16 & 255) > (q & 255) + 48) model++;
                if (rotating && j >= h - 124) continue;
                if ((p & 0x808080) != 0) ink++;
                if (((p | q) & 0x808080) != 0 && p != q) changed++;
            }
            note += " preview=" + w + "x" + h + " ink=" + changed + "/" + ink + " gold=" + model;
            if (ink < 400 || changed != 0 || output && model < 100) missing.add(label + " " + note);
        }
        if (workDelta != 0 || rail != 0) missing.add(label + " " + note);
        return note;
    }

    // The two-pixel bronze line is brighter than the translucent outer bevel.
    private static int jewelryEdge(BufferedImage image, int x, int y, int dx, int dy) {
        int length = 2;
        while (length < 410) {
            int col = x + length * dx, row = y + length * dy;
            int bevel = image.getRGB(col, row) >> 16 & 255;
            int edge = image.getRGB(col + 2 * dy, row + 2 * dx) >> 16 & 255;
            if (edge < bevel + 14) break;
            length++;
        }
        return length + 2;
    }

    private static String compareSpellbooks(String label, BufferedImage a, BufferedImage b,
            java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Spell stations require the hosted scale-2 capture");
        boolean anvil = label.startsWith("spells-anvil"), inscription = label.startsWith("spells-inscription");
        var area = anvil ? new Body(470, 290, 340, 134) : inscription ? new Body(398, 312, 322, 118)
                : new Body(434, 312, 412, 116);
        int x = area.x, y = area.y, w = area.width, h = area.height;
        var shift = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -76);
        int changed = shift.pixels, page = 0;
        if (anvil) {
            // The title moves to desktop chrome. Keep every crystal pixel
            // beyond the native English label, especially the lower right tip.
            changed -= differences(a, b, 560, 332, 126, 20, shift.dx, shift.dy);
            int panel = a.getRGB(600, 360);
            for (int row = 332; row < 352; row++) for (int col = 560; col < 686; col++)
                if (b.getRGB(col + shift.dx, row + shift.dy) != panel) changed++;
        } else if (inscription) {
            // The top two pixels of Inventory belong to the detached window.
            changed -= differences(a, b, 398, 428, 116, 2, shift.dx, shift.dy);
            // The exterior page starts seven GUI units above the resized
            // body. Include its level, statistics, right edge and lower socket.
            page = differences(a, b, 736, 298, 160, 292, shift.dx, shift.dy - 14);
            changed += page;
        }
        String note = "changed pixels=" + changed + " " + shift + (inscription ? " parchment=" + page : "");
        if (changed != 0) missing.add(label + " " + note);
        return note;
    }

    private static String compareArs(String label, BufferedImage a, BufferedImage b, boolean neo,
                                     java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ars Nouveau requires the hosted scale-2 capture");
        // Avoid the native pointer over the last row, the binder's relocated
        // title, the animated spirit model and the terminal's blinking caret.
        boolean carrier = label.equals("ars-carrier-loaded");
        boolean largeBag = neo && label.equals("ars-caster-loaded");
        boolean repository = label.startsWith("ars-repository");
        boolean terminal = label.matches("ars-(listed|expanded|linked|overflow|seven|(deep|reset)(-tooltip)?|tail)");
        Body area = switch (label) {
            case "ars-installed" -> new Body(586, 316, 108, 108);
            case "ars-altar", "ars-altar-stored" -> new Body(478, 318, 324, 108);
            case "ars-repository", "ars-repository-stored" -> new Body(478, 264, 324, 180);
            case "ars-curio-loaded", "ars-caster-loaded" -> largeBag
                    ? new Body(480, 248, 320, 198) : new Body(480, neo ? 302 : 300, 320, 126);
            case "ars-binder-loaded" -> new Body(388, 266, 502, 270);
            case "ars-jar-loaded", "ars-carrier-loaded" -> new Body(766, carrier ? 336 : 390, 36, 36);
            case "ars-seven", "ars-deep-tooltip" -> new Body(462, 242, 324, 144);
            case "ars-deep", "ars-tail" -> new Body(462, 278, 324, 216);
            default -> new Body(462, 242, 324, 252);
        };
        int x = area.x, y = area.y, w = area.width, h = area.height;
        var shift = align(b, a.getRGB(x, y, w, h, null, 0, w), x, y, w, h, -24);
        int dx = shift.dx, dy = shift.dy, changed = shift.pixels, ink = 0;
        if (dy < -220) throw new IOException(label + " cannot align body with controls " + shift);
        String detail = "";
        if (label.equals("ars-installed")) {
            int original = differences(a, a, x, y, 36, 36, 514 - x, 450 - y);
            int desktop = differences(b, b, x + dx, y + dy, 36, 36, 512 - x - dx, 410 - y - dy);
            int animated = animatedWarpPixels(a, b, dx, dy);
            changed += original + desktop - animated;
            detail = " animated=" + animated + " same-frame scroll differences=" + original + "/" + desktop;
        } else if (repository || largeBag) {
            changed += differences(a, b, x, y + h, 624 - x, 36, dx, dy);
            changed += differences(a, b, 656, y + h, x + w - 656, 36, dx, dy);
        } else if (carrier || label.equals("ars-jar-loaded")) {
            if (carrier) {
                int raw = differences(a, b, 766, 396, 36, 36, dx, dy), blends = 0;
                for (int row = 0; row < 36; row++) for (int col = 0; col < 36; col++)
                    blends += filterButtonBlend(col, row, a.getRGB(766 + col, 396 + row),
                            b.getRGB(766 + col + dx, 396 + row + dy));
                changed += raw - blends;
                detail = " filter button differences=" + raw + " alpha-253 composites=" + blends;
            }
            for (int top : carrier ? new int[]{264, 330} : new int[]{318, 346}) {
                int paper = a.getRGB(592, top), glyphs = 0;
                for (int row = top; row < top + 18; row++) for (int col = 590; col < (carrier ? 754 : 790); col++) {
                    boolean glyph = a.getRGB(col, row) != paper;
                    int pixel = b.getRGB(col + dx, row + dy);
                    if (glyph) glyphs++;
                    if (glyph ? (pixel >> 16 & 255) > 100 || (pixel >> 8 & 255) > 70 || (pixel & 255) > 70
                            : pixel != paper) changed++;
                }
                if (glyphs < 200) missing.add(label + " missing label at " + top);
                ink += glyphs;
            }
        } else if (terminal) {
            // Keep all three toggles. Transparent rounded corners have a different scene behind them.
            for (int row = 230; row < 316; row++) for (int col = 414; col < 444; col++) {
                int rgb = a.getRGB(col, row);
                if ((rgb & 0xffffff) < 0xf00000 || (rgb & 255) < 230) continue;
                ink++;
                if (b.getRGB(col + dx, row + dy) != rgb) changed++;
            }
            if (ink < 200) missing.add(label + " missing terminal controls " + ink);
            if (label.equals("ars-seven") || label.equals("ars-deep")) {
                // 5.x uses a fixed rail. 4.x moves the thumb past the short rail.
                if (neo) changed += differences(a, b, 812, 246, 28, 96, dx, dy);
                else {
                    int thumb = label.equals("ars-seven") ? 244 : 468;
                    for (int row = thumb; row < thumb + 24; row++) for (int col = 812; col < 836; col++) {
                        int rgb = a.getRGB(col, row);
                        if ((rgb >> 16 & 255) > 200 && rgb != b.getRGB(col + dx, row + dy)) changed++;
                    }
                    // The unpressed portion of the long rail repeats the same original groove.
                    for (int offset = 0; offset < 144; offset += 48)
                        changed += differences(a, b, 810, 270, 32, 32, dx, dy + 70 + offset);
                }
            }
        }
        var result = "body=" + shift.pixels + "/" + w * h + " shift (" + dx + " " + dy
                + ") total changed=" + changed + " label pixels=" + ink + detail;
        if (shift.pixels > 0) result += differenceExtent(a, b, x, y, w, h, shift);
        if (changed > 0) missing.add(label + " " + result);
        return result;
    }

    private static boolean roomFrame(BufferedImage image, int x, int y) {
        // MachineRoomScreen paints 180/255 white over the blurred world. Bound
        // the hidden backdrop by nearby samples just outside this two-pixel edge.
        int actual = image.getRGB(x, y);
        int sx = x < 380 ? 377 : x >= 900 ? 902 : x;
        int sy = y < 210 ? 207 : y >= 730 ? 732 : y;
        for (int shift = 0; shift <= 16; shift += 8) {
            int low = 255, high = 0;
            for (int delta = -4; delta <= 4; delta++) {
                int world = image.getRGB(sx == x ? sx + delta : sx, sy == y ? sy + delta : sy);
                int channel = world >> shift & 255;
                low = Math.min(low, channel);
                high = Math.max(high, channel);
            }
            int value = actual >> shift & 255;
            if (value < 180 + 75 * low / 255 - 1 || value > 180 + (75 * high + 254) / 255 + 1) return false;
        }
        return true;
    }

    private static boolean roomBackdrop(int color) {
        // The second fill is (8,90,120) at 250/255 over the first fill,
        // whose channel values range from 180 to 255.
        int red = color >> 16 & 255, green = color >> 8 & 255, blue = color & 255;
        return red >= 11 && red <= 13 && green >= 91 && green <= 94 && blue >= 121 && blue <= 123;
    }

    private static String compareRoom(String label, BufferedImage a, BufferedImage b, boolean forge,
                                      java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Compact Machines requires the hosted scale-2 capture");
        int changed;
        String detail = "";
        if (label.equals("room-guide")) {
            changed = differences(a, b, 394, 500, 492, 400, 0, 0);
        } else if (label.equals("room-preview")) {
            // The random room code, surrounding world and hand differ between launches.
            // The tiny room itself has the same floor and a gold block beside the entry.
            if (forge) {
                changed = differences(a, b, 820, 630, 40, 44, 0, 0);
            } else {
                changed = 0;
                int edge = 0, backdrop = 0, model = 0;
                for (int y = 208; y < 732; y++) for (int x = 378; x < 902; x++) {
                    int original = a.getRGB(x, y), desktop = b.getRGB(x, y);
                    if (x < 380 || x >= 900 || y < 210 || y >= 730) {
                        if (original != desktop) edge++;
                        if (!roomFrame(a, x, y) || !roomFrame(b, x, y)) changed++;
                    } else if (roomBackdrop(original) && roomBackdrop(desktop)) {
                        if (original != desktop) backdrop++;
                    } else {
                        model++;
                        if (original != desktop) changed++;
                    }
                }
                detail = " raw frame delta=" + edge + " backdrop delta=" + backdrop + " model pixels=" + model;
                if (model < 15000) missing.add(label + " incomplete floor and marker " + model);
            }
            for (var frame : java.util.List.of(a, b)) {
                int marker = 0;
                for (int y = 280; y < 665; y++) for (int x = 450; x < 830; x++) {
                    int color = frame.getRGB(x, y);
                    if ((color >> 16 & 255) > 175 && (color >> 8 & 255) > 130 && (color & 255) < 110) marker++;
                }
                if (marker < 1000) missing.add(label + " missing gold marker " + marker);
            }
        } else {
            // The exterior Back arrow reserves twelve pixels at the left of the panel.
            int dx = label.equals("room-upgrades") ? 12 : 0;
            changed = differences(a, b, 478, 332, 324, 36, dx, -34)
                    + differences(a, b, 478, 308, 168, 20, dx, -34);
            if (dx != 0) {
                int arrow = 0;
                for (int y = 302; y < 326; y++) for (int x = 440; x < 456; x++) {
                    int pixel = a.getRGB(x, y) & 0xffffff;
                    if (pixel != 0 && pixel != 0xffffff && pixel != 0x8b8b8b && pixel != 0x373737) continue;
                    arrow++;
                    if (a.getRGB(x, y) != b.getRGB(x + dx, y - 34)) changed++;
                }
                if (arrow != 233) missing.add(label + " changed Back arrow " + arrow);
            }
        }
        if (changed != 0) missing.add(label + " changed pixels=" + changed + detail);
        return "changed pixels=" + changed + detail;
    }

    private static String compareTorch(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Torchmaster requires the hosted scale-2 capture");
        int changed = 0, ink = 0;
        if (label.matches("torch-(lantern|changed|restored)")) {
            changed = differences(a, b, 478, 396, 324, 128, 0, -188);
            for (int y = 374; y < 394; y++) for (int x = 534; x < 746; x++) {
                boolean source = (a.getRGB(x, y) & 255) < 100;
                if (source) ink++;
                if (source != ((b.getRGB(x - 64, y - 206) & 255) < 100)) changed++;
            }
        } else if (label.matches("torch-(megatorch|dreadlamp)-(show|tint|hide|volume)")) {
            // The animated barrier moves across the sky. Check its hue, independently of phase.
            boolean hidden = label.endsWith("-hide");
            for (var frame : java.util.List.of(a, b)) {
                int bands = 0;
                for (int y = 8; y < 86; y++) for (int x = 80; x < 1200; x++) {
                    int color = frame.getRGB(x, y);
                    int r = color >> 16 & 255, g = color >> 8 & 255, blue = color & 255;
                    if (label.endsWith("-show") ? g > blue + 20
                            : label.endsWith("-tint") ? r > g + 35 : r > blue + 25) bands++;
                }
                if (hidden ? bands != 0 : bands < 500) missing.add(label + " incorrect range color " + bands);
            }
            if (label.endsWith("-volume")) return "both range overlays visible";
            // The hosted renderer's text shader writes FCFCFC for white and CACACA for CCCCCC.
            for (int y = 754; y < 774; y++) for (int x = 220; x < 1060; x++) {
                boolean source = (a.getRGB(x, y) & 0xffffff) == 0xfcfcfc;
                if (source) ink++;
                if (source != ((b.getRGB(x, y) & 0xffffff) == 0xfcfcfc)) changed++;
            }
        } else {
            // The range editor keeps its original controls over an animated, blurred scene.
            int width = label.endsWith("-open") || label.endsWith("-disable") ? 400 : 440;
            changed = differences(a, b, 440, 440, width, 40, 0, 0) + differences(a, b, 442, 524, 400, 40, 0, 0);
            for (int top : new int[]{340, 390}) {
                int before = ink;
                for (int y = top; y < top + 18; y++) for (int x = 408; x < 872; x++) {
                    int color = top == 340 ? 0xfcfcfc : 0xcacaca;
                    boolean source = (a.getRGB(x, y) & 0xffffff) == color;
                    if (source) ink++;
                    if (source != ((b.getRGB(x, y) & 0xffffff) == color)) changed++;
                }
                if (ink - before < 500) missing.add(label + " missing caption at " + top);
            }
        }
        String result = "changed pixels=" + changed + " caption ink=" + ink;
        if (changed != 0 || ink < 500) missing.add(label + " " + result);
        return result;
    }

    private static String comparePylon(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Pylons requires the hosted scale-2 capture");
        // Compare every pixel of the owner's line (when present), instructions and all nine slots.
        // The native title moves four GUI units left and twenty up relative to the panel.
        var body = align(b, a.getRGB(478, 332, 324, 88, null, 0, 324), 478, 332, 324, 88, -8, 8, 2, 376);
        int changed = 0, title = 0, range = 0, work = 0;
        for (int y = 288; y < 308; y++) {
            for (int x = 478; x < 674; x++) {
                boolean source = (a.getRGB(x, y) & 255) < 100;
                boolean target = (b.getRGB(x + body.dx - 8, y + body.dy - 40) & 255) < 100;
                if (source) title++;
                if (source != target) changed++;
            }
        }
        // Focus can keep the last clicked button brighter in the original. Its lettering,
        // including any absent range on an Infusion Pylon, must still match in full.
        for (int y = 298; y < 322; y++) {
            for (int x = 700; x < 796; x++) {
                if (x >= 744 && x < 752) continue;
                boolean source = (a.getRGB(x, y) >> 8 & 255) > 224;
                boolean target = (b.getRGB(x + body.dx, y + body.dy) >> 8 & 255) > 224;
                if (source && x < 744) range++;
                if (source && x >= 752) work++;
                if (source != target) changed++;
            }
        }
        String result = "body=" + body.pixels + "/28512 changed ink=" + changed
                + " title=" + title + " range=" + range + " work=" + work;
        if (body.pixels != 0 || changed != 0 || title < 400 || work < 50
                || (label.startsWith("pylon-infusion") ? range != 0 : range < 50)) missing.add(label + " " + result);
        return result;
    }

    // Distinguish both the dark green Rule Changes label and bright green Enabled value
    // from the differently colored Key Rewards text on the collapsed tooltip.
    private static int ruleText(BufferedImage frame) {
        int label = 0, enabled = 0;
        for (int y = frame.getHeight() / 2; y < frame.getHeight(); y++) {
            for (int x = frame.getWidth() / 3; x < frame.getWidth(); x++) {
                int pixel = frame.getRGB(x, y);
                if (colorError(pixel, 0x00aa00) <= 7) label++;
                if (colorError(pixel, 0x55ff55) <= 7) enabled++;
            }
        }
        return enabled >= 100 ? label + enabled : 0;
    }

    private static String compareUtilitarian(String label, BufferedImage original, BufferedImage desktop,
                                               java.util.List<String> missing) {
        int before = utilitarianPixels(label, original);
        int after = utilitarianPixels(label, desktop);
        String result = "TPS tooltip or overflow pixels=" + before + "/" + after;
        if (label.equals("utilitarian-recovered") ? before != 0 || after != 0 : before < 100 || before != after)
            missing.add(label + " " + result);
        return result;
    }

    private static int utilitarianPixels(String label, BufferedImage image) {
        int w = image.getWidth(), h = image.getHeight();
        boolean tip = label.equals("utilitarian-inventory");
        boolean list = label.equals("utilitarian-list");
        int left = tip ? 0 : list ? w / 2 - 140 : w / 2 - 184;
        int right = tip ? w : list ? w / 2 + 140 : w / 2 - 16;
        int top = tip ? h / 2 : list ? 0 : h - 110;
        int bottom = tip ? h : list ? 52 : h - 60;
        int count = 0;
        for (int y = top; y < bottom; y++) for (int x = left; x < right; x++) {
            int rgb = image.getRGB(x, y) & 0xffffff;
            int r = rgb >> 16, g = rgb >> 8 & 255, b = rgb & 255;
            // Gold description glyphs, or amber overflow sprites in the scale-two HUD and tab list.
            // Legacy lightmap sampling darkens the font by a few levels. Keep the exact glyph count.
            if (tip ? colorError(rgb, 0xffaa00) <= 7 : r > 140 && g > 70 && r > g + 12 && g > b + 38) count++;
        }
        return count;
    }

    private static String compareMeter(String label, BufferedImage a, BufferedImage b, boolean modern,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Energy Meter requires the hosted scale-2 capture");
        if (label.equals("meter-monitor")) {
            // Upstream renders only the Inventory caption. SIU shows its existing WIP tooltip.
            int ink = 0;
            for (int y = 300; y < 316; y++) {
                for (int x = 548; x < 726; x++) if ((b.getRGB(x, y) & 255) >= 248) ink++;
            }
            if (ink < 400) missing.add(label + " missing status text");
            return "desktop status pixels=" + ink;
        }
        if (label.equals("meter-guide")) return "native GuideME page and return checked in both clients";

        int changed;
        int checkboxInk = 0;
        if (modern) {
            // A five-tick sampling interval can end between the two captures. The rate,
            // connection status and live graph are transient. The total must be stable.
            changed = differences(a, b, 386, 234, 180, 62, 0, -134)
                    + differences(a, b, 386, 326, 180, 54, 0, -134)
                    + differences(a, b, 386, 426, 180, 238, 0, -134);
            for (int x : new int[]{594, 646, 698})
                changed += differences(a, b, x, 202, 42, 32, 0, -134);
            int controlsHeight = label.matches("meter-(graph|pause)") ? 24 : 430;
            changed += differences(a, b, 574, 234, 320, controlsHeight, 0, -134);
            if (label.equals("meter-invert") || label.equals("meter-normal")) {
                boolean checked = label.equals("meter-invert");
                // Only the active 13x13 border and its inset 7x7 square change ink.
                // The disabled state on meter-redstone and all other pixels stay exact.
                int white = b.getRGB(616, 360) & 0xffffff;
                if ((white & 0xf8f8f8) != 0xf8f8f8) missing.add(label + " missing white settings border");
                for (int y = 0; y < 26; y++) for (int x = 0; x < 26; x++) {
                    int edge = Math.min(Math.min(x, 25 - x), Math.min(y, 25 - y));
                    if (edge < 2 || (checked && edge >= 6)) {
                        if ((a.getRGB(818 + x, 550 + y) & 0xffffff) == 0
                                && (b.getRGB(818 + x, 416 + y) & 0xffffff) == white) checkboxInk++;
                    }
                }
                if (checkboxInk != (checked ? 388 : 192)) missing.add(label + " wrong Invert ink " + checkboxInk);
                changed -= checkboxInk;
            }
        } else {
            // The Forge title moves into the frame. Compare the original side and setting buttons
            // inside their rounded edges and the complete 25 FE/t sample and status.
            changed = differences(a, b, 718, 326, 114, 114, 2, -246)
                    + differences(a, b, 460, 370, 234, 192, 2, -246);
            for (int y : new int[]{454, 498, 542})
                changed += differences(a, b, 720, y, 110, 30, 2, -246);
        }
        String result = "changed meter pixels=" + changed + (checkboxInk == 0 ? "" : " active ink=" + checkboxInk);
        if (changed != 0 && modern && differences(a, b, 574, 234, 320, 430, 0, -134) > 0)
            result += differenceExtent(a, b, 574, 234, 320, 430, new Shift(changed, 0, -134));
        if (changed != 0) missing.add(label + " " + result);
        return result;
    }

    private static String compareBoat(String label, BufferedImage a, BufferedImage b,
                                      java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Three-row storage requires the hosted scale-2 capture");
        // Keep all 27 wells together, including item counts in both corners.
        var grid = align(b, a.getRGB(478, 316, 324, 108, null, 0, 324), 478, 316, 324, 108, -24);
        // F&A 26.3 exposes raw entity keys past the right edge. Its matching
        // boat stack has a localized name. Require every tooltip glyph in
        // the desktop title, plus the same four pixels of trailing clearance.
        if (label.startsWith("boats-aurum-") || label.startsWith("boats-edelwood-")) {
            Path hover = ROOT.resolve("native").resolve(label.substring(0, label.lastIndexOf('-')) + "-item.png");
            if (Files.isRegularFile(hover)) {
                var item = ImageIO.read(hover.toFile());
                int span = label.startsWith("boats-aurum-") ? 218 : 248;
                int changed = 0, ink = 0, end = 0;
                for (int y = 0; y < 18; y++) {
                    for (int x = 0; x < span + 4; x++) {
                        boolean source = (item.getRGB(592 + x, 444 + y) & 0xf8f8f8) == 0xf8f8f8;
                        boolean target = (b.getRGB(476 + grid.dx + x, 280 + grid.dy + y) & 255) < 100;
                        if (source) {
                            ink++;
                            end = Math.max(end, x + 1);
                        }
                        if (source != target) changed++;
                    }
                }
                String result = "grid=" + grid.pixels + "/" + 324 * 108 + " shift (" + grid.dx + " " + grid.dy
                        + ") changed item title pixels=" + changed + "/" + ink + " tooltip span=" + end;
                if (grid.pixels != 0 || ink < 500 || end != span || changed != 0) missing.add(label + " " + result);
                return result;
            }
        }
        // Measure the entire native title independently of the hosted window.
        // Short titles leave space for more controls in the desktop title bar.
        int end = 480;
        for (int y = 294; y < 312; y++) {
            for (int x = 480; x < 804; x++) {
                if ((a.getRGB(x, y) & 255) < 100) end = Math.max(end, x + 1);
            }
        }
        int ink = 0, changed = 0;
        for (int y = 294; y < 312; y++) {
            for (int x = 480; x < end + 4; x++) {
                boolean source = (a.getRGB(x, y) & 255) < 100;
                boolean target = (b.getRGB(x + grid.dx - 4, y + grid.dy - 14) & 255) < 100;
                if (source) ink++;
                if (source != target) changed++;
            }
        }
        String result = "grid=" + grid.pixels + "/" + 324 * 108 + " shift (" + grid.dx + " " + grid.dy
                + ") changed title pixels=" + changed + "/" + ink + " native span=" + (end - 480);
        if (grid.pixels != 0 || ink < 50 || changed != 0) missing.add(label + " " + result);
        return result;
    }

    private static String compareShelf(String label, BufferedImage a, BufferedImage b, boolean fixed,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Occultism requires the hosted scale-2 capture");
        // Resizing adds one row, moving the centered toolbar and footer in opposite directions.
        int offset = fixed || label.endsWith("-listed") ? 0 : 18;
        int panel = a.getRGB(432, 210 - offset);
        boolean dark = (panel >> 16 & 255) > 80 && (panel & 255) > 60 && (panel >> 8 & 255) < 50;
        int x = dark ? 642 : 614, y = (dark ? 208 : fixed ? 204 : 212) - offset;
        var anchor = align(b, a.getRGB(x, y, 84, 20, null, 0, 84), x, y, 84, 20, -380, 380, 2, 500);
        // Legacy desktop text uses the publisher's intended dark ink. The upper
        // 1.21.1 label also moves a GUI pixel right to clear its adjacent X.
        // The legacy font shader renders #FFFFFF as #FCFCFC and #404040 as #3F3F3F.
        int white = dark ? 0xffffff : 0xfcfcfc;
        int ink = dark ? white : 0x3f3f3f;
        // On 1.21.1 a native "1008 / 1008" hover covers the first label
        // just after resize. Scrolling moves the pointer to the list without
        // changing stock, capacity, row count or the label's position.
        var upper = !dark && label.equals("occnet-rows")
                ? ImageIO.read(ROOT.resolve("native/occnet-tail.png").toFile()) : a;
        int changed = capacityGlyphs(upper, b, anchor, white, ink, fixed ? 650 : dark ? 686 : 626,
                (fixed ? 424 : dark ? 402 : 416) + offset, fixed ? 84 : 132, fixed || dark ? 0 : 2);
        if (!fixed) changed += capacityGlyphs(a, b, anchor, white, ink, dark ? 690 : 608,
                (dark ? 484 : 496) + offset, 142, 0);
        // Equal quantity ties have no stable item ordering. Intersect the original
        // glyphs to isolate '7' from the icon underneath, then verify each cell.
        int columns = dark ? 11 : 9, slots = columns * (offset == 0 ? 4 : 5);
        int occupied = dark && label.endsWith("-tail") ? 45 : slots;
        int startX = dark ? 470 : 458, startY = (dark ? 270 : fixed ? 266 : 274) - offset;
        long seven = -1L;
        for (int i = 0; i < occupied; i++)
            seven &= shelfInk(a, startX + 36 * (i % columns), startY + 36 * (i / columns), white);
        int misplaced = 0;
        for (int i = 0; i < slots; i++) {
            int px = startX + 36 * (i % columns), py = startY + 36 * (i / columns);
            if (((shelfInk(b, px + anchor.dx, py + anchor.dy, white) & seven) == seven) != (i < occupied)
                    || i >= occupied && (shelfInk(a, px, py, white) & seven) == seven) misplaced++;
        }
        var result = "shift (" + anchor.dx + " " + anchor.dy + ") toolbar=" + anchor.pixels
                + " changed label pixels=" + changed + " count ink=" + Long.bitCount(seven)
                + " misplaced counts=" + misplaced + "/" + slots;
        if (anchor.pixels != 0 || changed != 0 || Long.bitCount(seven) < 8 || misplaced != 0)
            missing.add(label + " changed actuator display " + result);
        return result;
    }

    private static int capacityGlyphs(BufferedImage a, BufferedImage b, Shift anchor, int white, int ink,
                                      int x, int y, int width, int shift) throws IOException {
        int count = 0, changed = 0;
        for (int py = y; py < y + 14; py++)
            for (int px = x; px < x + width; px++) {
                boolean original = (a.getRGB(px, py) & 0xffffff) == white;
                if (original) count++;
                if (original != ((b.getRGB(px + anchor.dx + shift, py + anchor.dy) & 0xffffff) == ink)) changed++;
            }
        if (count < 70) throw new IOException("Missing original Occultism capacity label at " + x + "/" + y);
        return changed;
    }

    private static long shelfInk(BufferedImage image, int x, int y, int white) {
        long bits = 0;
        for (int py = y; py < y + 9; py++)
            for (int px = x; px < x + 7; px++)
                bits = bits << 1 | ((image.getRGB(px, py) & 0xffffff) == white ? 1 : 0);
        return bits;
    }

    // Forge draws both lists at 0.75 scale. The first NeoForge build retains
    // this only for tags. At GUI scale 2 each font texel spans 1.5 pixels
    // from x=2*(220+7+12)=478. Only the middle column of each triplet
    // samples exactly between two texels. Both immediate neighbors must
    // agree in both images and supply the two observed colors.
    private static boolean laserTie(String version, boolean tag, BufferedImage a, BufferedImage b,
                                    int x, int y, Shift shift) {
        if (!(version.equals("1.6.8") || tag && version.equals("1.9.11"))
                || x < 478 || (x - 478) % 3 != 1) return false;
        int u = x + shift.dx, v = y + shift.dy;
        int left = a.getRGB(x - 1, y), right = a.getRGB(x + 1, y);
        if (left != b.getRGB(u - 1, v) || right != b.getRGB(u + 1, v)) return false;
        int dark = Math.min(left, right), light = Math.max(left, right);
        if (!(dark == 0xff3f3f3f && light == 0xff8d8d8d || dark == 0xff9f9f9f && light == 0xffc6c6c6))
            return false;
        int source = a.getRGB(x, y), desktop = b.getRGB(u, v);
        return source == left && desktop == right || source == right && desktop == left;
    }

    private static void verifyLaserSampling() throws IOException {
        var a = new BufferedImage(600, 1, BufferedImage.TYPE_INT_ARGB);
        var b = new BufferedImage(600, 1, BufferedImage.TYPE_INT_ARGB);
        int ink = 0xff3f3f3f, panel = 0xff8d8d8d;
        for (int x = 565; x <= 567; ++x) {
            a.setRGB(x, 0, x <= 566 ? ink : panel);
            b.setRGB(x, 0, x < 566 ? ink : panel);
        }
        var shift = new Shift(0, 0, 0);
        if (!laserTie("1.9.11", true, a, b, 566, 0, shift)
                || !laserTie("1.6.8", false, b, a, 566, 0, shift)
                || laserTie("1.9.11", false, a, b, 566, 0, shift)
                || laserTie("1.10.2", true, a, b, 566, 0, shift))
            throw new IOException("Wrong LaserIO font sampling scope");
        b.setRGB(566, 0, 0xff777777);
        if (laserTie("1.9.11", true, a, b, 566, 0, shift))
            throw new IOException("Changed glyph color accepted");
        b.setRGB(566, 0, panel);
        b.setRGB(565, 0, panel);
        if (laserTie("1.9.11", true, a, b, 566, 0, shift))
            throw new IOException("Shifted glyph accepted");
        a.setRGB(564, 0, ink);
        b.setRGB(564, 0, ink);
        a.setRGB(566, 0, panel);
        if (laserTie("1.6.8", true, a, b, 565, 0, shift))
            throw new IOException("Non-boundary glyph change accepted");
    }

    private static String compareLaserPage(String label, BufferedImage a, BufferedImage b, java.util.List<String> missing)
            throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("LaserIO requires the hosted scale-2 capture");
        // Only the page digits and slash stay constant under a moved pointer.
        // Use one translation for all 11 rows, excluding the cycling tag icons.
        var page = align(b, a.getRGB(584, 516, 54, 14, null, 0, 54), 584, 516, 54, 14, -410, 468, 2, 866);
        if (label.endsWith("_tag")) verifyLaserSampling();
        String version = Files.readString(REPORT.resolve("laserio-version.txt")).strip();
        boolean tag = label.contains("_tag");
        int x = tag ? 474 : 454;
        boolean opening = label.endsWith("_tag") || label.endsWith("_nbt");
        if (page.dy < -196 || page.dx + 850 > b.getWidth())
            throw new IOException(label + " clipped panel or sample");
        int rows = label.endsWith("-next") ? 1 : 11;
        int glyphs = 0, changed = 0, displaced = 0, ties = 0;
        var points = new StringBuilder();
        for (int row = 0; row < 11; ++row) {
            int top = 288 + 20 * row;
            // A translucent white hover covers both glyphs and background.
            // Compare the glyph mask relative to the empty tail of each row.
            int nativeGray = a.getRGB(756, top + 6) & 255;
            int desktopGray = b.getRGB(756 + page.dx, top + 6 + page.dy) & 255;
            int ink = 0;
            var expectedBounds = new java.awt.Rectangle(-1, -1, -1, -1);
            var actualBounds = new java.awt.Rectangle(-1, -1, -1, -1);
            for (int j = top; j < top + 16; ++j) for (int i = x; i < 752; ++i) {
                boolean expected = (a.getRGB(i, j) & 255) < nativeGray - 20;
                boolean actual = (b.getRGB(i + page.dx, j + page.dy) & 255) < desktopGray - 20;
                if (expected) {
                    expectedBounds.add(i, j);
                    ++ink;
                }
                if (actual) actualBounds.add(i, j);
                if (expected != actual) {
                    ++changed;
                    if (laserTie(version, tag, a, b, i, j, page)) ++ties;
                    else if (changed - ties <= 8)
                        points.append(expected ? " -" : " +").append(i).append('/').append(j);
                }
            }
            if (!expectedBounds.equals(actualBounds)) ++displaced;
            if (row < rows ? ink < 30 : ink != 0)
                throw new IOException(label + " unexpected original row " + row + " ink=" + ink);
            glyphs += ink;
        }
        // The sample is exterior, five GUI units farther out to clear SIU's border.
        // On first open verify its full bevel, the search box and each row's ink
        // bounds in place. At the native origin require exact scaled glyph masks too.
        int sample = differences(a, b, 792, 206, 36, 36, page.dx + 10, page.dy);
        int search = opening ? differences(a, b, 454, 246, 320, 30, page.dx, page.dy) : 0;
        String result = "page=" + page.pixels + " shift (" + page.dx + " " + page.dy
                + ") rows=" + rows + " displaced=" + displaced + " sample=" + sample + " search=" + search
                + " changed glyph pixels=" + changed + "/" + glyphs + " sampling ties=" + ties + points;
        if (page.pixels != 0 || displaced != 0 || sample != 0 || search != 0 || changed != ties
                || !opening && (page.dx != 0 || page.dy != 0)) missing.add(label + " " + result);
        return result;
    }

    private static String compareDyson(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Dyson requires the hosted scale-2 capture");
        if (label.equals("dyson-sky")) {
            // The half-built sphere covers the right half of the sun. Compare
            // the two sides within each view since clouds and shader phase vary.
            return "solar tint original=" + solarTint(a) + " desktop=" + solarTint(b);
        }
        if (label.endsWith("-preview")) {
            // Animation changes the grid phase. Sample the central footprint for
            // the valid placement tint, away from the controller in the hand.
            int original = hologram(a), desktop = hologram(b);
            if (original < 18000 || desktop < 18000)
                throw new IOException(label + " missing hologram " + original + "/" + desktop);
            return "cyan preview pixels=" + original + "/" + desktop;
        }
        // Both layouts center the same Titanium surface. Only the title and
        // player rows move independently. The launch progress bar animates.
        boolean receiver = label.equals("dyson-charged");
        int x = receiver ? 568 : 580;
        int text = differences(a, b, x, 306, 226, 118, 0, -134);
        int buttons = differences(a, b, 482, 434, 64, 28, 0, -134);
        int gauge = differences(a, b, receiver ? 502 : 516, 310, 36, 110, 0, -134);
        int slot = receiver ? 0 : differences(a, b, 474, 346, 40, 40, 0, -134);
        String message = "info=" + text + " buttons=" + buttons + " gauge=" + gauge + " input=" + slot;
        if (text + buttons + gauge + slot != 0) throw new IOException(label + " " + message);
        return message;
    }

    private static int solarTint(BufferedImage image) throws IOException {
        int tinted = 0;
        for (int y = 410; y < 490; y++) for (int x = 650; x < 680; x++) {
            int left = image.getRGB(1279 - x, y), right = image.getRGB(x, y);
            int red = right >> 16 & 255;
            if ((left >> 16 & 255) > red + 35 && (right >> 8 & 255) > red + 20) tinted++;
        }
        if (tinted < 600) throw new IOException("No half-built solar overlay, tinted samples=" + tinted);
        return tinted;
    }

    private static int hologram(BufferedImage image) {
        int cyan = 0;
        for (int y = 230; y < 430; y++) for (int x = 540; x < 740; x++) {
            int rgb = image.getRGB(x, y);
            int red = rgb >> 16 & 255;
            if ((rgb >> 8 & 255) > red + 90 && (rgb & 255) > red + 90) cyan++;
        }
        return cyan;
    }

    private static String compareShellPreview(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Player Shells requires the hosted scale-2 capture");
        // Only the destination inventory is opaque. The wheel itself blends with
        // moving clouds. Count the prismarine icon separately so two empty grids fail.
        int diff = differences(a, b, 241, 450, 162, 76, 0, 0);
        int crystal = 0;
        for (int y = 451; y < 467; y++) for (int x = 242; x < 258; x++) {
            int rgb = a.getRGB(x, y);
            int red = rgb >> 16 & 255, green = rgb >> 8 & 255, blue = rgb & 255;
            if (green > red + 15 && blue > red + 10) crystal++;
        }
        if (diff != 0 || (label.equals("shell-return-wheel") ? crystal < 8 : crystal != 0))
            throw new IOException(label + " crystal pixels=" + crystal + " destination differences=" + diff);
        return "destination inventory differences=" + diff + " crystal pixels=" + crystal;
    }

    private static boolean beltInk(int rgb) {
        // Older fonts render off-white. Only the selector label is bright in all three channels.
        return (rgb >> 16 & 255) >= 224 && (rgb >> 8 & 255) >= 224 && (rgb & 255) >= 224;
    }

    private static String compareBelt(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Tool Belt requires the hosted scale-2 capture");
        if (label.equals("toolbelt-radial")) {
            // Only SWAP is opaque. The translucent selector inherits the world and sky.
            int ink = 0, diff = 0;
            for (int y = 434; y < 464; y++) for (int x = 600; x < 680; x++) {
                int source = a.getRGB(x, y), actual = b.getRGB(x, y);
                if (beltInk(source)) ink++;
                if ((beltInk(source) || beltInk(actual)) && source != actual) diff++;
            }
            if (ink < 100 || diff != 0) throw new IOException(label + " SWAP ink=" + ink + " differences=" + diff);
            return "SWAP ink=" + ink + " differences=" + diff;
        }
        // The two centered tools retain their 18-unit slots including the full bevel.
        int diff = differences(a, b, 604, 354, 72, 36, 0, -58);
        for (int left : new int[]{606, 642}) {
            int tool = 0;
            int background = a.getRGB(left, 356);
            for (int y = 356; y < 388; y++) for (int x = left; x < left + 32; x++)
                if (a.getRGB(x, y) != background) tool++;
            if (diff != 0 || tool < 100) throw new IOException(label + " tool pixels=" + tool + " differences=" + diff);
        }
        return "two occupied cells shift (0 -58) differences=" + diff;
    }

    private static String compareLaserHolder(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("LaserIO requires the hosted scale-2 capture");
        // The fixture drags the node left. Anchor to the four columns beyond
        // the cursor, then measure the complete first column and stack numeral.
        var rail = align(b, a.getRGB(314, 330, 144, 108, null, 0, 144), 314, 330, 144, 108, -278, 24, 2, 420);
        int first = differences(a, b, 278, 330, 36, 108, rail.dx, rail.dy);
        int count = differences(a, b, 296, 348, 18, 18, rail.dx, rail.dy);
        String result = "attachment=" + rail.pixels + " shift (" + rail.dx + " " + rail.dy
                + ") first column=" + first + " stack count=" + count;
        if (rail.pixels != 0 || label.endsWith("-holder") && first != 0)
            throw new IOException(label + " " + result);
        return result;
    }

    static String compareNode(BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("LaserIO requires the hosted scale-2 capture");
        // The copied tool can cover one socket. Anchor the other controls
        // to the six tabs and face label, excluding the adjacent block preview.
        var tabs = align(b, a.getRGB(474, 278, 332, 50, null, 0, 332), 474, 278, 332, 50, -24);
        int dx = tabs.dx, dy = tabs.dy;
        return "tabs=" + tabs.pixels + "/" + 332 * 50 + " shift (" + dx + " " + dy + ")"
                + " grid=" + differences(a, b, 586, 330, 108, 108, dx, dy)
                + " settings=" + differences(a, b, 776, 320, 28, 28, dx, dy)
                + " overclocker=" + differences(a, b, 766, 422, 36, 36, dx, dy);
    }

    // 1280 physical pixels span 427 GUI units at scale 3. The extra column lost to
    // rounding moves across the controls when the window docks against the right edge.
    // Compare the center of each GUI unit to avoid reporting that as displaced artwork.
    private static BufferedImage scaleThreeSamples(BufferedImage frame) {
        var samples = new BufferedImage(427, 300, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < samples.getHeight(); y++) {
            for (int x = 0; x < samples.getWidth(); x++) {
                int center = (2 * x + 1) * frame.getWidth() / (2 * samples.getWidth());
                samples.setRGB(x, y, frame.getRGB(center, 3 * y + 1));
            }
        }
        return samples;
    }

    static String compareMagnet(String label, BufferedImage a, BufferedImage b, boolean basicFiltered) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Simple Magnets requires the hosted 1280 x 900 capture");
        boolean sampled = label.endsWith("-scale-3");
        if (sampled) {
            a = scaleThreeSamples(a);
            b = scaleThreeSamples(b);
        }
        // The swapped-settings profile puts the 224 x 206 filtered panel on the basic block.
        // The other coil uses a 170 x 82 panel. The held magnet is always 224 x 196.
        boolean held = label.startsWith("magnet-held");
        boolean filtered = held || label.startsWith("magnet-basic") == basicFiltered;
        int unit = sampled ? 1 : 2;
        int left = ((a.getWidth() / unit - (filtered ? 224 : 170)) / 2) * unit;
        int top = ((a.getHeight() / unit - (held ? 196 : filtered ? 206 : 82)) / 2) * unit;
        int x = left + 7 * unit, y = top + (held ? 21 : 23) * unit;
        int width = (held ? 210 : 111) * unit, height = (held ? 55 : 52) * unit;
        int[] controls = a.getRGB(x, y, width, height, null, 0, width);
        var shift = sampled ? align(b, controls, x, y, width, height, -left, a.getWidth() - left - 224,
                1, b.getHeight() - (held ? 77 : 85))
                : align(b, controls, x, y, width, height, label.endsWith("-filter") ? -380 : -24);
        int dx = shift.dx, dy = shift.dy;
        String result = shift.pixels + " of " + width * height + (sampled ? " GUI samples" : " control pixels")
                + " differ at shift (" + dx + " " + dy + ")";
        if (shift.pixels > 0) result += differenceExtent(a, b, x, y, width, height, shift);
        if (!held) result += " area=" + differences(a, b, left + 130 * unit, top + 46 * unit, 20 * unit, 20 * unit, dx, dy);
        if (filtered) {
            int row = top + (held ? 79 : 89) * unit;
            result += " grid=" + differences(a, b, x, row, 162 * unit, 18 * unit, dx, dy)
                    + " buttons=" + differences(a, b, left + 175 * unit, row - unit, 42 * unit, 20 * unit, dx, dy);
        }
        return result;
    }

    static String compareCollector(String label, BufferedImage a, BufferedImage b) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Item Collectors requires the hosted scale-2 capture");
        if (label.startsWith("collector-basic")) {
            // The 202 x 82 standalone widget stays centered. Ignore its rounded corners.
            return differences(a, b, 446, 376, 388, 148, 0, 0) + " of 57424 standalone pixels differ";
        }
        // The 224 x 206 filtered widget begins at (416,244). Align only the
        // range and arrows. Every other measurement uses that same offset,
        // including the view moved left to leave room for the inventory.
        var shift = align(b, a.getRGB(430, 292, 280, 102, null, 0, 280), 430, 292, 280, 102,
                label.endsWith("-filter") ? -380 : -24);
        int dx = shift.dx, dy = shift.dy;
        return shift.pixels + " of 28560 range pixels differ at shift (" + dx + " " + dy + ")"
                + (shift.pixels == 0 ? "" : differenceExtent(a, b, 430, 292, 280, 102, shift))
                + " area=" + differences(a, b, 736, 334, 40, 40, dx, dy)
                + " grid=" + differences(a, b, 430, 422, 324, 36, dx, dy)
                + " buttons=" + differences(a, b, 766, 420, 84, 40, dx, dy);
    }

    // Report coordinates within the aligned region so a one-channel rounding
    // difference can be distinguished from missing text or moved artwork.
    private static String differenceExtent(BufferedImage a, BufferedImage b, int x, int y, int w, int h, Shift shift) {
        int left = w, right = -1, top = h, bottom = -1, peak = 0;
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            int original = a.getRGB(x + i, y + j);
            int desktop = b.getRGB(x + i + shift.dx, y + j + shift.dy);
            if (original == desktop) continue;
            left = Math.min(left, i);
            top = Math.min(top, j);
            right = Math.max(right, i);
            bottom = Math.max(bottom, j);
            for (int channel = 0; channel < 32; channel += 8)
                peak = Math.max(peak, Math.abs(((original >>> channel) & 255) - ((desktop >>> channel) & 255)));
        }
        return " bounds=(" + left + " " + top + ")-(" + right + " " + bottom + ") peak=" + peak;
    }

    // Failed reviews may retain only the exception. Include enough information
    // to locate the affected glyph and distinguish a colour shift from clipping.
    private static String describeChange(BufferedImage a, BufferedImage b, int x, int y, int w, int h, int dx, int dy) {
        int minX = x + w, minY = y + h, maxX = -1, maxY = -1;
        int largest = -1, source = 0, result = 0;
        for (int j = y; j < y + h; ++j) {
            for (int i = x; i < x + w; ++i) {
                int first = a.getRGB(i, j), second = b.getRGB(i + dx, j + dy);
                if (first == second) continue;
                minX = Math.min(minX, i);
                maxX = Math.max(maxX, i);
                minY = Math.min(minY, j);
                maxY = Math.max(maxY, j);
                for (int shift = 0; shift <= 16; shift += 8) {
                    int delta = Math.abs(((first >>> shift) & 255) - ((second >>> shift) & 255));
                    if (largest >= delta) continue;
                    largest = delta;
                    source = first;
                    result = second;
                }
            }
        }
        if (largest < 0) return "";
        return " bounds=(" + minX + " " + minY + ")-(" + maxX + " " + maxY + ") max RGB change=" + largest
                + " " + Integer.toHexString(source) + " -> " + Integer.toHexString(result);
    }

    static int differences(BufferedImage a, BufferedImage b, int x, int y, int w, int h, int dx, int dy) {
        int diff = 0;
        for (int j = y; j < y + h; j++)
            for (int i = x; i < x + w; i++)
                if (a.getRGB(i, j) != b.getRGB(i + dx, j + dy)) diff++;
        return diff;
    }

    private static String compareMiner(String label, BufferedImage a, BufferedImage b,
                                       java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900 || b.getWidth() != 1280 || b.getHeight() != 900)
            throw new IOException("Expected scale-2 Void Miner captures for " + label);
        int panel, tabs, ties = 0;
        if (label.endsWith("-auto") || label.endsWith("-drops")) {
            // Full-size native dialog including the entire list and its scrollbar.
            panel = differences(a, b, 468, 286, 344, 326, 0, 0);
            tabs = differences(a, b, 440, 292, 24, 24, 0, 0);
        } else {
            // The machine keeps the dark well and gauges. Its two tabs move
            // together to the outside edge of the SIU frame below the title.
            var art = a.getRGB(480, 314, 320, 112, null, 0, 320);
            var shift = align(b, art, 480, 314, 320, 112, -24);
            panel = shift.pixels;
            int dx = shift.dx - 8, dy = shift.dy + 8;
            tabs = differences(a, b, 440, 318, 24, 24, dx, dy);
            var sheet = ImageIO.read(ROOT.resolve("vlib-symbols.png").toFile());
            var buttons = ImageIO.read(ROOT.resolve("vlib-buttons.png").toFile());
            for (int j = 0; j < 24; j++) for (int i = 0; i < 24; i++) {
                int original = a.getRGB(440 + i, 290 + j);
                int desktop = b.getRGB(440 + i + dx, 290 + j + dy);
                if (i < 6 || j < 6 || i >= 18 || j >= 18) {
                    if (original != desktop) tabs++;
                } else if (!constructionPixel(sheet, buttons, i - 6, j - 6, original)
                        || !constructionPixel(sheet, buttons, i - 6, j - 6, desktop)) {
                    if (tabs++ == 0) missing.add(label + " invalid construction sample " + i + " " + j
                            + " " + Integer.toHexString(original) + " " + Integer.toHexString(desktop));
                } else if (original != desktop) ties++;
            }
        }
        if (panel != 0 || tabs != 0) missing.add(label + " mismatches in panel=" + panel + " tabs=" + tabs);
        return "panel=" + panel + " tabs=" + tabs + " construction source ties=" + ties;
    }

    // The 12-unit SideMenuButton fits a 48x48 icon into 6 GUI units. At scale
    // two each sample center lies on a four-texel corner. Verify every pixel
    // of BOTH icons against the exact publisher sprite over its gray button.
    private static boolean constructionPixel(BufferedImage sheet, BufferedImage buttons, int i, int j, int pixel) {
        // GSB_VANILLA_MAIN_BUTTON_ENA is a 200x20 nine-slice at (0,176).
        // Four-unit borders, then a clipped repeat of the textured middle.
        int bx = 3 + i / 2, by = 3 + j / 2;
        int base = buttons.getRGB(bx < 8 ? bx : 196, 176 + (by < 8 ? by : 16));
        int u = 48 + i * 4 + 2, v = 48 + j * 4 + 2;
        for (int y = v - 1; y <= v; y++) for (int x = u - 1; x <= u; x++) {
            int texel = sheet.getRGB(x, y);
            // GuiUtils uses POSITION_TEX_COLOR without blending. Its fragment
            // shader discards alpha below 0.1. Captures store the visible RGB.
            int displayed = (texel >>> 24) < 26 ? base : (texel | 0xff000000);
            if (pixel == displayed) return true;
        }
        return false;
    }

    private static String compareModdedConduit(String label, BufferedImage a, BufferedImage b,
                                               java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ender IO requires the hosted scale-2 capture");
        int pixels;
        if (label.endsWith("-filter")) {
            // Nested filter inherits the connection window's top left, unlike the held editor.
            pixels = differences(a, b, 482, 356, 324, 36, -60, -236)
                    + differences(a, b, 772, 394, 32, 32, -60, -234)
                    + differences(a, b, 462, 310, 32, 32, -40, -150);
        } else {
            pixels = differences(a, b, 478, 268, 324, 196, -20, -142)
                    + differences(a, b, 852, 274, 24, 24, -16, -142);
        }
        String result = "connection control differences=" + pixels;
        if (pixels != 0) missing.add(label + " " + result + (label.endsWith("-filter") ? ""
                : describeChange(a, b, 478, 268, 324, 196, -20, -142)));
        return result;
    }

    private static String compareEnderScene(BufferedImage a, BufferedImage b, boolean forge,
                                             java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ender IO requires the hosted scale-2 capture");
        // The preview replaces the original inventory. Check its entire viewport,
        // including the translucent stone neighbor and the visibility control.
        int x = forge ? 474 : 478, y = forge ? 446 : 470;
        int w = forge ? 332 : 324, h = forge ? 160 : 174;
        int dy = 342 - y;
        int pixels = differences(a, b, x, y, w, h, 0, dy);
        String result = "IO preview changed pixels=" + pixels;
        if (pixels != 0) missing.add(result + describeChange(a, b, x, y, w, h, 0, dy));
        return result;
    }

    private static String compareEnderRows(String label, BufferedImage a, BufferedImage b, boolean forge,
                                           java.util.List<String> missing) throws IOException {
        if (a.getWidth() != 1280 || a.getHeight() != 900)
            throw new IOException("Ender IO requires the hosted scale-2 capture");
        int rows = label.startsWith("eio-big") ? 4 : label.startsWith("eio-basic") ? 1 : 2;
        // Forge 6.x uses five columns, fixed placement and two GUI units between rows.
        int top = forge ? 316 : 374 - 18 * rows;
        int height = forge ? (label.startsWith("eio-advanced") ? 76 : 36) : 36 * rows;
        int width = forge ? 144 : 288;
        // Locate the empty columns, then use that same displacement for the live sample.
        var grid = align(b, a.getRGB(518, top, width, height, null, 0, width),
                518, top, width, height, -4, -4, 2, 550);
        int dx = grid.dx, dy = grid.dy;
        int pixels = grid.pixels + differences(a, b, 482, top, 36, height, dx, dy);
        int water = 0;
        if (label.equals("eio-basic_fluid_filter-loaded")) {
            // Only the animated fluid inside the well may differ at capture time.
            pixels -= differences(a, b, 484, top + 2, 32, 32, dx, dy);
            water = waterDifference(a, b, grid, 484, top + 2, 32, 32);
        }
        int x = forge ? 676 : 698, y = forge ? 320 : top + height;
        int w = forge ? 32 : 108, h = forge ? 72 : 36;
        int ox = forge ? dx + 4 : dx, oy = forge ? dy - 2 : dy + 2;
        int options = differences(a, b, x, y, w, h, ox, oy);
        int back = forge ? differences(a, b, 462, 254, 32, 32, dx + 312, dy + 84)
                : differences(a, b, 462, top - 46, 32, 32, dx + 20, dy + height + 50);
        String result = "grid=" + pixels + " options=" + options + " back=" + back + " water mean change=" + water;
        if (pixels != 0) result += describeChange(a, b, 482, top, width + 36, height, dx, dy);
        if (options != 0) result += describeChange(a, b, x, y, w, h, ox, oy);
        if (pixels + options + back != 0 || water > 12) missing.add(label + " " + result);
        return result;
    }

    // One pixel per GUI unit. Cropping to a centered chest misses the top
    // title bar and removes the controls on wide or offset windows.
    static final class Overview {
        static final int ROW = 472, WIDTH = 1280, ROWS = 4;
        BufferedImage page;
        Graphics2D canvas;
        int used, number;

        void add(String label, BufferedImage a, BufferedImage b) throws IOException {
            if (page == null) {
                page = new BufferedImage(WIDTH, ROW * ROWS, BufferedImage.TYPE_INT_RGB);
                canvas = page.createGraphics();
                canvas.setColor(Color.WHITE);
                canvas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
            }
            int x = 0;
            int y = ROW * used;
            canvas.drawString("Original   " + label, 5, y + 16);
            canvas.drawString("SIU   " + label, WIDTH / 2 + 5, y + 16);
            for (var frame : new BufferedImage[] {a, b}) {
                canvas.drawImage(frame, x, y + 22, WIDTH / 2, ROW - 22, null);
                x += WIDTH / 2;
            }
            if (++used == ROWS) flush();
        }

        void flush() throws IOException {
            if (page == null) return;
            canvas.dispose();
            ImageIO.write(page.getSubimage(0, 0, page.getWidth(), ROW * used), "png",
                    REPORT.resolve("overview-%03d.png".formatted(++number)).toFile());
            page = null;
            used = 0;
        }
    }

    static final class Sheet {
        BufferedImage page;
        Graphics2D canvas;
        int used, number;

        void add(String text, BufferedImage a, BufferedImage b, boolean machine) throws IOException {
            // Contact sheets only focus the machine area. The source jobs retain
            // the full HUD, player inventory and any remote tooltips.
            boolean focus = machine && a.getWidth() == 1280 && a.getHeight() == 900;
            int x = focus ? 310 : 0;
            int y = focus ? 10 : 0;
            int w = a.getWidth() - x * 2;
            int h = focus ? 590 : a.getHeight();
            int row = h + 30;
            if (page != null && (page.getWidth() != w * 2 || used + row > page.getHeight())) flush();
            if (page == null) {
                page = new BufferedImage(w * 2, row * Math.max(1, 2600 / row), BufferedImage.TYPE_INT_RGB);
                canvas = page.createGraphics();
                canvas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
                canvas.setColor(Color.WHITE);
            }
            canvas.drawString("Original  |  SIU    " + text, 10, used + 21);
            canvas.drawImage(a.getSubimage(x, y, w, h), 0, used + 30, null);
            canvas.drawImage(b.getSubimage(x, y, w, h), w, used + 30, null);
            used += row;
        }

        void flush() throws IOException {
            if (page == null) return;
            canvas.dispose();
            ImageIO.write(page.getSubimage(0, 0, page.getWidth(), used), "png",
                    REPORT.resolve("pairs-%03d.png".formatted(++number)).toFile());
            page = null;
            used = 0;
        }
    }
}
